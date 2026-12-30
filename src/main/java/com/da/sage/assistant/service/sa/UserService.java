/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 10:11:38                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-25 12:49:26                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.service.sa;

import java.util.HashSet;
import java.util.Set;

import com.da.sage.assistant.AppConfig;
import com.da.sage.assistant.db.DB;
import com.da.sage.assistant.service.sage.DataQueryService;

import io.vertx.core.Future;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.auth.User;
import io.vertx.ext.auth.authentication.UsernamePasswordCredentials;
import io.vertx.ext.auth.authorization.Authorization;
import io.vertx.ext.auth.authorization.Authorizations;
import io.vertx.ext.auth.authorization.PermissionBasedAuthorization;
import io.vertx.ext.web.RoutingContext;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class UserService {
  private String ip = "unknown";
  private String adminPassword = AppConfig.config.getString("adminPassword");
  private final ADService adServices = new ADService();

  public UserService() {
  }

  public UserService(String fromIp) {
    this.ip = fromIp;
  }

  public UserService(RoutingContext context) {
    this.ip = context.get("ip").toString();
  }

  public void setupAdminPassword(String adminPassword) {
    this.adminPassword = adminPassword;
  }

  /**
   * login and return the user with permission
   */
  public Future<User> login(UsernamePasswordCredentials credentials) {
    String userName = credentials.getUsername();
    String password = credentials.getPassword();

    if (userName.equals("sa") && password.equals(adminPassword)) {
      return loginAdmin();
    } else {
      // for ldap users:
      return loginByLdap(userName, password);
    }
  }

  /**
   * login and return the admin with permission
   */
  private Future<User> loginAdmin() {
    // for buildIn admin
    LogService.addLog("LOGIN", ip, "sa", "SUCCESS", "Administrator");

    return MapperService.query("UserMapper.user", JsonObject.of("login_name", "sa"))
        .compose(val -> {
          JsonArray data = val.getJsonArray("data");
          Integer total = val.getInteger("total");

          if (total.equals(0)) {
            return Future.failedFuture("user sa not exists in database");
          } else if (total.equals(1)) {
            JsonObject userInfo = data.getJsonObject(0);
            // add the missing 'full_name'
            userInfo.put("full_name", userInfo.getString("first_name") + " " + userInfo.getString("last_name"));
            return setAdminPermission(User.create(userInfo));
          } else {
            // should never happened, login name is unique by database
            return Future.failedFuture("User name is not unique");
          }
        });
  }

  /**
   * login and return the user with permission
   */
  public Future<User> loginByLdap(String userName, String password) {
    return adServices.Authenticate(userName, password)
        .onFailure(err -> {
          LogService.addLog("LOGIN", ip, userName, "FAILED");
        })
        .compose(useInfo -> {
          LogService.addLog("LOGIN", ip, userName, "SUCCESS");

          User user = User.create(useInfo);
          Future<JsonObject> f1 = MapperService.query("UserMapper.user", JsonObject.of("login_name", userName));
          Future<JsonArray> f2 = getSageUser(user);

          return Future.all(f1, f2).compose(val -> {

            JsonObject d1 = val.resultAt(0);
            JsonArray d2 = val.resultAt(1);

            JsonArray data = d1.getJsonArray("data");
            Integer total = d1.getInteger("total");

            if (d2.size() > 0) {
              JsonObject item = d2.getJsonObject(0);
              user.principal().put("sage_code", item.getString("UserCode"));
              user.principal().put("sage_name", item.getString("UserName"));
            } else {
              user.principal().put("sage_code", "");
              user.principal().put("sage_name", "");
            }

            if (total.equals(0)) {
              return MapperService.insert("UserMapper.user", user.principal())
                  .compose(lastInsertId -> {
                    user.principal().put("id", lastInsertId);
                    return setUserPermission(user);
                  });
            } else if (total.equals(1)) {
              Integer userId = data.getJsonObject(0).getInteger("id");
              user.principal().put("id", userId);
              return setUserPermission(user);
            } else {
              // should never happened, login name is unique by database
              return Future.failedFuture("User name is not unique");
            }
          });
        });
  }

  /**
   * Log out current user by destroying the Session.
   * <p>
   * A Vert.x Session is the single container for everything attached to it —
   * UserContext (with
   * User + authorizations), attributes, etc. Destroying the session removes it
   * from the store
   * and invalidates the session cookie, so all attached state is gone with it. No
   * separate
   * {@code userContext().clear()} is needed.
   *
   * @param context Routing context holding the authenticated session
   */
  public void logout(RoutingContext context) {
    User user = context.user();
    String userName = user != null ? user.principal().getString("login_name") : null;

    if (context.session() != null) {
      context.session().destroy();
    }

    LogService.addLog("LOGOUT", ip, userName, "SUCCESS");
  }

  public static Future<User> loadUser(String loginName) {
    return MapperService.query("UserMapper.user", JsonObject.of("login_name", loginName))
        .compose(val -> {
          Integer total = val.getInteger("total");
          if (total == null || total == 0) {
            return Future.failedFuture("user " + loginName + " not exists in database");
          } else if (total > 1) {
            // should never happened, login name is unique by database
            return Future.failedFuture("User name is not unique");
          }

          JsonObject userInfo = val.getJsonArray("data").getJsonObject(0).copy();
          // add the missing 'full_name'
          userInfo.put("full_name", userInfo.getString("first_name") + " " + userInfo.getString("last_name"));
          User user = User.create(userInfo);

          return loginName.equals("sa") ? setAdminPermission(user) : setUserPermission(user);
        });
  }

  public Future<JsonObject> query(JsonObject info) {
    return MapperService.query("UserMapper.user", info);
  }

  public Future<Long> insert(JsonObject info) {
    return MapperService.insert("UserMapper.user", info);
  }

  public Future<Long> update(JsonObject info) {
    return MapperService.update("UserMapper.user", info);
  }

  public Future<Long> delete(JsonObject info) {
    return MapperService.delete("UserMapper.user", info);
  }

  public Future<Long> assignPermission(JsonObject permissionInfo) {
    return MapperService.insert("UserPermissionMapper.userPermission", permissionInfo);
  }

  public Future<JsonArray> assignPermissionBatch(JsonArray permissionInfo) {
    return DB.insertBySqlIdBatch("sa", "UserPermissionMapper.userPermission", permissionInfo);
  }

  public Future<Long> unAssignPermission(JsonObject permissionInfo) {
    return MapperService.delete("UserPermissionMapper.userPermission", permissionInfo);
  }

  private static Future<User> setAdminPermission(User user) {
    return MapperService.query("PermissionMapper.permission", JsonObject.of("limit", Integer.MAX_VALUE))
        .map(val -> {
          Set<Authorization> authorizations = new HashSet<>();
          JsonArray data = val.getJsonArray("data");

          for (int i = 0; i < data.size(); i++) {
            JsonObject item = data.getJsonObject(i);
            authorizations.add(PermissionBasedAuthorization.create(item.getString("permission_code")));
          }

          user.authorizations().put("sa", authorizations);
          return user;
        });
  }

  private static Future<User> setUserPermission(User user) {
    JsonObject userInfo = user.principal();
    String loginName = userInfo.getString("login_name");

    Future<JsonObject> f1 = MapperService.query("UserPermissionMapper.userPermission_permission",
        JsonObject.of("login_name", loginName, "limit", Integer.MAX_VALUE));
    Future<JsonObject> f2 = MapperService.query("UserPermissionMapper.userRolePermission",
        JsonObject.of("login_name", loginName, "limit", Integer.MAX_VALUE));

    return Future.all(f1, f2)
        .map(val -> {

          JsonObject d1 = val.resultAt(0);
          JsonObject d2 = val.resultAt(1);
          JsonArray data1 = d1.getJsonArray("data");
          JsonArray data2 = d2.getJsonArray("data");

          Set<Authorization> authorizations = new HashSet<>();

          for (int i = 0; i < data1.size(); i++) {
            JsonObject item = data1.getJsonObject(i);
            authorizations.add(PermissionBasedAuthorization.create(item.getString("permission_code")));
          }
          for (int i = 0; i < data2.size(); i++) {
            JsonObject item = data2.getJsonObject(i);
            authorizations.add(PermissionBasedAuthorization.create(item.getString("permission_code")));
          }

          user.authorizations().put("sa", authorizations);
          return user;
        });
  }

  private Future<JsonArray> getSageUser(User user) {
    JsonObject userInfo = user.principal();
    String email = userInfo.getString("email");
    DataQueryService sageDs = new DataQueryService();

    return sageDs.query(JsonObject.of("User", email), "CommonMapper.USERS");
  }

  public JsonArray getUserPermissions(User user) {
    Authorizations authz = user.authorizations();
    JsonArray permissions = new JsonArray();
    authz.forEach((providerId, authorization) -> {
      String permission = authorization.toJson().getString("permission");
      log.debug("permission:{}", permission);
      permissions.add(permission);
    });

    return permissions;
  }

  public Future<JsonObject> permissionQuery(JsonObject userInfo) {
    return MapperService.query("UserPermissionMapper.userPermission_permission", userInfo);
  }

  public Future<JsonObject> roleQuery(JsonObject userInfo) {
    return MapperService.query("UserRoleMapper.userRole_role", userInfo);
  }

  public Future<Long> assignRole(JsonObject roleInfo) {
    return MapperService.insert("UserRoleMapper.userRole", roleInfo);
  }

  public Future<Long> unAssignRole(JsonObject roleInfo) {
    return MapperService.delete("UserRoleMapper.userRole", roleInfo);
  }

}