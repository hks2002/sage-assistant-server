/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-25 18:11:15                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-25 18:11:16                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.handler;

import java.util.Set;

import com.da.sage.assistant.AppConfig;
import com.da.sage.assistant.router.RouterHelper;
import com.da.sage.assistant.serviceStatic.REQUEST;
import com.da.sage.assistant.serviceStatic.RESPONSE;
import com.da.sage.assistant.serviceStatic.TOKEN;
import com.da.sage.assistant.utils.Token;

import io.vertx.core.Vertx;
import io.vertx.core.http.Cookie;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.auth.User;
import io.vertx.ext.auth.authorization.Authorizations;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.handler.SessionHandler;
import io.vertx.ext.web.impl.UserContextImpl;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class RequestGuardHandler {
  private final String sessionCookieName;

  public static final Set<String> WHITELIST = Set.of(
      "heartbeat",
      "user/login",
      "user/logout",
      "user/permission-query",
      "server/info",
      "server/dependencies");

  public RequestGuardHandler(Vertx vertx, JsonObject sessionConfig) {
    this.sessionCookieName = sessionConfig.getString("cookieName", SessionHandler.DEFAULT_SESSION_COOKIE_NAME);
  }

  // guards each request with session and permission checks
  public void check(RoutingContext ctx) {
    String requestPath = ctx.normalizedPath();
    String requestAction = requestPath.substring(ctx.currentRoute().getPath().length());

    String ip = REQUEST.getTrueRemoteIp(ctx);
    ctx.put("ip", ip);

    log.debug("requestAction: {}, ip: {}", requestAction, ip);

    if (WHITELIST.contains(requestAction)) {
      ctx.next();
      return;
    }

    // every request which is not whitelisted above must carry a token, either
    // bound to the current session or stored in the database with its own expiry;
    // the token is normally sent as Bearer, Basic is accepted as well
    String token = Token.fromRequest(ctx);
    if (token == null) {
      log.debug("missing token, requestAction: {}, ip: {}", requestAction, ip);
      RESPONSE.unauthorized(ctx, "Missing token, expected: Authorization: Bearer <token>");
      return;
    }

    // an api token request carries no session cookie, do not create one for it
    Cookie sessionCookie = ctx.request().getCookie(sessionCookieName);

    // token bound to the current session: lifetime == session lifetime
    if (sessionCookie != null && Token.matchesSession(ctx.session(), token)) {
      User user = ctx.user();
      if (user == null) {
        RESPONSE.unauthorized(ctx, "Session expired or not logged in");
        return;
      }

      if (!hasPermission(requestAction, user)) {
        RESPONSE.unauthorized(ctx, "No permission of [" + requestAction + "]");
        return;
      }

      String userName = user.principal().getString("login_name");
      log.trace("user: {} cached in session", userName);

      ctx.next();
      return;
    }

    // api token stored in the database: bound to a user with its own long
    // expiry, independent of any Session
    TOKEN.authenticate(token).onComplete(ar -> {
      if (ar.failed()) {
        log.error("api token check failed, requestAction: {}, ip: {}", requestAction, ip, ar.cause());
        RESPONSE.internalError(ctx, "Token check failed");
        return;
      }

      User user = ar.result();
      if (user == null) {
        log.debug("invalid or expired token, requestAction: {}, ip: {}", requestAction, ip);
        RESPONSE.unauthorized(ctx, "Invalid or expired token");
        return;
      }

      // there is no Session behind an api token, expose the user to the handlers
      ((UserContextImpl) ctx.userContext()).setUser(user);

      if (!hasPermission(requestAction, user)) {
        RESPONSE.unauthorized(ctx, "No permission of [" + requestAction + "]");
        return;
      }

      ctx.next();
    });
  }

  // when permission management is switched off every authenticated user passes
  private boolean hasPermission(String requestAction, User user) {
    if (!AppConfig.config.getBoolean("permissionManage", true)) {
      return true;
    }

    Authorizations authz = user.authorizations();
    return authz.contains(RouterHelper.shortCode(requestAction));
  }
}