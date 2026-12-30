/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-30 10:39:31                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-30 12:12:55                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.router;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.BiConsumer;

import com.da.sage.assistant.handler.RequestGuardHandler;
import com.da.sage.assistant.service.sa.MapperService;

import io.vertx.core.Future;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Route;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.impl.RouteImpl;
import io.vertx.ext.web.impl.RouterImpl;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class RouterHelper {
  private static final String API_PREFIX = "/sa-api/";
  private static final String DATA_QUERY_PREFIX = "data-query/";
  private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
  /**
   * Permissions are created by the server itself, 0 means "not created by a
   * user"
   */
  private static final int SYSTEM_CREATE_BY = 0;

  private RouterHelper() {
  }

  public static void print(Router root) {
    walk(root, "", (route, fullPath) -> {
      String path = route.getPath();

      // 只有“真正业务 route”才打印
      if (route.getSubRouter() == null && path != null) {
        var methods = route.methods();
        String methodStr = (methods == null || methods.isEmpty()) ? "[ALL]" : methods.toString();

        log.info("{} {}", String.format("%10s", methodStr), fullPath);
      }
    });
  }

  public static Future<Void> importPermissions(Router root) {
    List<JsonObject> routes = new ArrayList<>();
    for (JsonArray group : groupPermissions(root).values()) {
      for (int i = 0; i < group.size(); i++) {
        routes.add(group.getJsonObject(i));
      }
    }

    if (routes.isEmpty()) {
      return Future.succeededFuture();
    }

    return MapperService.query("PermissionMapper.permission", JsonObject.of("limit", Integer.MAX_VALUE))
        .compose(val -> {
          JsonArray data = val.getJsonArray("data");
          Set<String> existing = new LinkedHashSet<>();

          for (int i = 0; i < data.size(); i++) {
            existing.add(data.getJsonObject(i).getString("permission_code"));
          }

          List<JsonObject> missing = new ArrayList<>();
          for (JsonObject route : routes) {
            if (!existing.contains(route.getString("permission_code"))) {
              missing.add(route);
            }
          }

          if (missing.isEmpty()) {
            log.info("route permission import: {} routes, permission table is up to date", routes.size());
            return Future.<Void>succeededFuture();
          }

          String now = LocalDateTime.now().format(DATETIME_FMT);
          List<Future<Long>> inserts = new ArrayList<>();

          for (JsonObject route : missing) {
            JsonObject record = route.copy()
                .put("enable", 1)
                .put("create_at", now)
                .put("create_by", SYSTEM_CREATE_BY);

            inserts.add(MapperService.insert("PermissionMapper.permission", record));
          }

          return Future.all(inserts)
              .<Void>mapEmpty()
              .onSuccess(v -> log.info("route permission import: {} routes, {} permissions added: {}",
                  routes.size(), missing.size(),
                  missing.stream().map(r -> r.getString("permission_code")).toList()));
        });
  }

  public static List<String> collectPaths(Router root) {
    List<String> paths = new ArrayList<>();

    walk(root, "", (route, fullPath) -> {
      String path = route.getPath();

      if (route.getSubRouter() == null && path != null && !path.endsWith("/")) {
        paths.add(fullPath);
      }
    });

    return paths;
  }

  private static Map<String, JsonArray> groupPermissions(Router root) {
    Map<String, JsonArray> groups = new TreeMap<>();

    for (String path : collectPaths(root)) {
      if (!path.startsWith(API_PREFIX)) {
        continue;
      }

      String url = path.substring(API_PREFIX.length());

      // actions reachable without permission, they must not become a permission
      // row nobody would ever check
      if (url.isEmpty() || RequestGuardHandler.WHITELIST.contains(url)) {
        continue;
      }

      String group = group(url);
      groups.computeIfAbsent(group, key -> new JsonArray())
          .add(JsonObject.of(
              "group", group,
              "permission_code", shortCode(url),
              "permission_description", url));
    }

    return groups;
  }

  private static String group(String url) {
    int idx = url.indexOf('/');
    return idx < 0 ? url : url.substring(0, idx);
  }

  /**
   * @param url permission code, eg: {@code data-query/s/pn-by-like}
   * @return short form of the code, eg: {@code s-pn-by-like}
   */
  public static String shortCode(String url) {
    String shortCode = url.startsWith(DATA_QUERY_PREFIX)
        ? url.substring(DATA_QUERY_PREFIX.length())
        : url;

    // a path parameter cannot be expressed as a single permission code, the
    // guard compares the code with the concrete request path
    if (shortCode.startsWith("u/")) {
      return "u";
    }

    return shortCode.replace('/', '-');
  }

  private static void walk(Router router, String prefix, BiConsumer<RouteImpl, String> visitor) {
    if (!(router instanceof RouterImpl ri)) {
      return;
    }

    for (Route route : ri.getRoutes()) {
      if (!(route instanceof RouteImpl r)) {
        continue;
      }

      String path = r.getPath();
      String fullPath = prefix;

      if (path != null) {
        // in Vert.x 5 the trailing `*` is already stripped, `/sa-api/*` reads
        // as `/sa-api/`, so the prefix only has to be kept as it is
        if (path.equals("/*")) {
          fullPath = prefix;
        } else if (prefix.isEmpty()) {
          fullPath = path;
        } else {
          fullPath = prefix + path.substring(1);
        }
      }

      visitor.accept(r, fullPath);

      if (r.getSubRouter() != null) {
        walk(r.getSubRouter(), fullPath, visitor);
      }
    }
  }
}