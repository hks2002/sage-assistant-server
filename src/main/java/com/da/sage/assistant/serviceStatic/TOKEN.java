package com.da.sage.assistant.serviceStatic;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.da.sage.assistant.db.DB;
import com.da.sage.assistant.service.sa.MapperService;
import com.da.sage.assistant.service.sa.UserService;
import com.da.sage.assistant.utils.Token;

import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.auth.User;
import io.vertx.ext.auth.authorization.Authorization;
import io.vertx.ext.auth.authorization.PermissionBasedAuthorization;
import lombok.extern.log4j.Log4j2;

/**
 * Api token, a long lived token bound to a given user and stored in the
 * {@code api_token} table, so its validity survives restarts and is bounded by
 * its own expiry instead of a Session. It is meant for system integration
 * (scripts, external systems, scheduled jobs) which never logs in.
 * <p>
 * Only the SHA-256 digest of the token is stored, the clear text value is
 * returned once at creation time and never again.
 */
@Log4j2
public class TOKEN {
  private static final String NS = "com.da.sage.assistant.mapper.sa";
  private static final String TARGET = "ApiTokenMapper.apiToken";

  private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  private static final int DEFAULT_TTL_DAYS = 365;
  private static final long PURGE_PERIOD = 3_600_000L;
  /**
   * `last_used_at` is written at most once per token per 5 minutes, so a busy
   * integration does not turn every request into an update
   */
  private static final long TOUCH_INTERVAL = 300_000L;

  private static final Map<Long, Long> LAST_TOUCHED = new ConcurrentHashMap<>();

  private TOKEN() {
  }

  /**
   * Start the periodic cleanup of expired tokens, so the table does not grow
   * forever.
   *
   * @param vertx Vert.x instance used to schedule the cleanup timer
   */
  public static void setup(Vertx vertx) {
    vertx.setPeriodic(PURGE_PERIOD, timerId -> purge());
  }

  /**
   * Create an api token for a given user.
   *
   * @param params {@code login_name} (required), {@code ttl_days} (default 365),
   *               {@code token_name}, {@code permissions} (action list, when null
   *               or empty the token inherits the permissions of its user),
   *               {@code create_by}
   * @return a future completed with the token, the clear text value is only
   *         returned here
   */
  public static Future<JsonObject> create(JsonObject params) {
    String loginName = params.getString("login_name");
    if (loginName == null || loginName.isBlank()) {
      return Future.failedFuture("login_name is required");
    }

    Integer requestedTtlDays = intValue(params, "ttl_days");
    int ttlDays = requestedTtlDays == null ? DEFAULT_TTL_DAYS : requestedTtlDays;
    if (ttlDays <= 0) {
      return Future.failedFuture("ttl_days must be positive");
    }

    String tokenName = params.getString("token_name", "api token");
    JsonArray permissions = params.getJsonArray("permissions");
    LocalDateTime expiresAt = LocalDateTime.now().plusDays(ttlDays);
    Integer createBy = intValue(params, "create_by");

    return MapperService.query("UserMapper.user", JsonObject.of("login_name", loginName))
        .compose(val -> {
          Integer total = val.getInteger("total");
          if (total == null || total == 0) {
            return Future.failedFuture("user " + loginName + " not exists in database");
          }

          String token = Token.newToken();
          JsonObject record = new JsonObject()
              .put("token_hash", Token.sha256Hex(token))
              .put("token_name", tokenName)
              .put("login_name", loginName)
              .put("expires_at", expiresAt.format(DATETIME_FMT))
              .put("create_by", createBy == null ? 0 : createBy);

          if (permissions != null && !permissions.isEmpty()) {
            record.put("permissions", permissions.encode());
          }

          return MapperService.insert(TARGET, record).map(id -> {
            log.info("api token created, id: {}, user: {}, expiresAt: {}", id, loginName, expiresAt);

            return new JsonObject()
                .put("id", id)
                .put("token", token)
                .put("token_name", tokenName)
                .put("login_name", loginName)
                .put("permissions", permissions)
                .put("expires_at", expiresAt.format(DATETIME_FMT))
                .put("ttl_days", ttlDays);
          });
        });
  }

  /**
   * Query api tokens, expired and revoked ones included, so the caller can tell
   * them apart through {@code expires_in} and {@code revoked}.
   *
   * @param params {@code id}, {@code login_name}, {@code q}, {@code revoked},
   *               {@code valid}, {@code sortBy}, {@code descending},
   *               {@code limit},
   *               {@code offset}
   * @return a future completed with `{"data": [...], "total": N}`
   */
  public static Future<JsonObject> query(JsonObject params) {
    Future<JsonArray> f1 = DB.selectBySqlId("sa", NS + "." + TARGET + "_Query", params);
    Future<JsonArray> f2 = DB.selectBySqlId("sa", NS + "." + TARGET + "_QueryCnt", params);

    return Future.all(f1, f2).map(val -> {
      JsonArray data = val.resultAt(0);
      JsonArray cnt = val.resultAt(1);
      return JsonObject.of("data", data, "total", cnt.getJsonObject(0).getInteger("total"));
    });
  }

  /**
   * Revoke an api token before its expiry, the row is kept so the token can still
   * be traced in the list.
   *
   * @param params {@code id} (required), {@code update_by}
   * @return a future completed with the affected row count
   */
  public static Future<Long> revoke(JsonObject params) {
    Object id = params.getValue("id");
    if (id == null || id.toString().isBlank()) {
      return Future.failedFuture("id is required");
    }

    JsonObject record = new JsonObject().put("id", id).put("revoked", 1);
    Integer updateBy = intValue(params, "update_by");
    if (updateBy != null) {
      record.put("update_by", updateBy);
    }

    return MapperService.update(TARGET, record)
        .onSuccess(r -> {
          forgetTouched(id);
          log.info("api token revoked, id: {}", id);
        });
  }

  /**
   * Delete an api token, its credentials stop working immediately.
   *
   * @param params {@code id} (required)
   * @return a future completed with the affected row count
   */
  public static Future<Long> delete(JsonObject params) {
    Object id = params.getValue("id");
    if (id == null || id.toString().isBlank()) {
      return Future.failedFuture("id is required");
    }

    return MapperService.delete(TARGET, new JsonObject().put("id", id))
        .onSuccess(r -> {
          forgetTouched(id);
          log.info("api token deleted, id: {}", id);
        });
  }

  /**
   * Resolve the user behind an api token, used by the request guard.
   *
   * @param token token presented by the client
   * @return a future completed with the user and its permissions, or with
   *         {@code null} when the token is unknown, revoked or expired
   */
  public static Future<User> authenticate(String token) {
    return verify(token)
        .compose(record -> {
          if (record == null) {
            return Future.succeededFuture((User) null);
          }

          String loginName = record.getString("login_name");
          Long id = record.getLong("id");
          touch(id);

          return UserService.loadUser(loginName)
              .map(user -> {
                applyPermissions(user, record.getString("permissions"));
                log.debug("api token accepted, id: {}, user: {}", id, loginName);
                return user;
              })
              .otherwise(err -> {
                log.warn("api token rejected, id: {}, user: {}, reason: {}",
                    id, loginName, err.getMessage());
                return null;
              });
        });
  }

  /**
   * Look up a valid api token in the database, never cached so a revoked or
   * expired token stops working on the next request.
   *
   * @param token token presented by the client
   * @return a future completed with the token row, or {@code null} when no valid
   *         row matches
   */
  public static Future<JsonObject> verify(String token) {
    if (token == null || token.isEmpty()) {
      return Future.succeededFuture((JsonObject) null);
    }

    return DB.selectBySqlId("sa", NS + "." + TARGET + "_Verify",
        JsonObject.of("token_hash", Token.sha256Hex(token)))
        .map(data -> data.isEmpty() ? null : data.getJsonObject(0));
  }

  private static void applyPermissions(User user, String permissionsJson) {
    JsonArray permissions = parsePermissions(permissionsJson);
    if (permissions == null || permissions.isEmpty()) {
      // no explicit list: the token gets whatever the user itself is granted
      return;
    }

    Set<Authorization> authorizations = new HashSet<>();
    for (int i = 0; i < permissions.size(); i++) {
      authorizations.add(PermissionBasedAuthorization.create(permissions.getString(i)));
    }

    user.authorizations().clear();
    user.authorizations().put("sa", authorizations);
  }

  private static JsonArray parsePermissions(String permissionsJson) {
    if (permissionsJson == null || permissionsJson.isBlank()) {
      return null;
    }

    try {
      return new JsonArray(permissionsJson);
    } catch (Exception e) {
      log.warn("invalid permissions json, ignored: {}", permissionsJson);
      return null;
    }
  }

  private static Integer intValue(JsonObject params, String key) {
    Object value = params.getValue(key);
    if (value == null) {
      return null;
    }
    if (value instanceof Number number) {
      return number.intValue();
    }

    try {
      return Integer.valueOf(value.toString().trim());
    } catch (NumberFormatException e) {
      return null;
    }
  }

  private static void forgetTouched(Object id) {
    try {
      LAST_TOUCHED.remove(Long.valueOf(id.toString()));
    } catch (NumberFormatException e) {
      // not a numeric id, nothing to forget
    }
  }

  private static void touch(Long id) {
    if (id == null) {
      return;
    }

    long now = System.currentTimeMillis();
    Long lastTouched = LAST_TOUCHED.get(id);
    if (lastTouched != null && now - lastTouched < TOUCH_INTERVAL) {
      return;
    }

    LAST_TOUCHED.put(id, now);

    JsonObject record = new JsonObject()
        .put("id", id)
        .put("last_used_at", LocalDateTime.now().format(DATETIME_FMT));

    MapperService.update(TARGET, record).onFailure(err -> {
      // the token may have been deleted meanwhile, keep the next request silent
      LAST_TOUCHED.remove(id);
      log.debug("update last_used_at failed, token id: {}, reason: {}", id, err.getMessage());
    });
  }

  private static void purge() {
    DB.deleteBySqlId("sa", NS + "." + TARGET + "_Purge", new JsonObject())
        .onSuccess(r -> log.info("purged {} expired api token(s)", r))
        .onFailure(err -> log.debug("no expired api token to purge"));
  }
}