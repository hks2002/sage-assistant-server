/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 10:01:04                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-25 13:11:19                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.handler.sa;

import com.da.sage.assistant.service.sa.UserService;
import com.da.sage.assistant.serviceStatic.REQUEST;
import com.da.sage.assistant.serviceStatic.RESPONSE;
import com.da.sage.assistant.utils.Token;

import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.auth.User;
import io.vertx.ext.auth.authentication.UsernamePasswordCredentials;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.impl.UserContextImpl;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class UserHandler {
  /**
   * Authenticate user and start session.
   *
   * @param ctx Vert.x routing context (Authorization header → credentials; writes
   *            JSON response)
   */
  public void login(RoutingContext ctx) {
    User u = ctx.user();

    if (u == null) {
      UsernamePasswordCredentials credentials = REQUEST.getCredentials(ctx);
      if (credentials == null) {
        RESPONSE.unauthorized(ctx, "Missing Authorization: Basic credentials");
        return;
      }

      UserService userService = new UserService(ctx);

      userService.login(credentials)
          .onFailure(err -> {
            RESPONSE.unauthorized(ctx, err.getMessage());
          })
          .onSuccess(user -> {
            ctx.session().regenerateId();
            ((UserContextImpl) ctx.userContext()).setUser(user);

            JsonObject data = user.principal().copy();
            data.put("token", Token.fromSession(ctx.session()));
            RESPONSE.success(ctx, data);
          });

    } else {// session cached user, no need to check again
      log.debug("user: {} cached in session", u.principal());
      JsonObject data = u.principal().copy();
      data.put("token", Token.fromSession(ctx.session()));
      RESPONSE.success(ctx, data);
    }
  }

  /**
   * Log out current user: service layer destroys the Session.
   *
   * @param ctx Vert.x routing context (writes JSON response)
   */
  public void logout(RoutingContext ctx) {
    UserService userService = new UserService(ctx);
    userService.logout(ctx);
    RESPONSE.success(ctx, "Logout Success");
  }

  /**
   * Query user list by pagination.
   *
   * @param ctx Vert.x routing context (query string → params; writes JSON
   *            response)
   */
  public void query(RoutingContext ctx) {
    UserService userService = new UserService(ctx);
    JsonObject queryJson = REQUEST.getQueryJson(ctx);

    RESPONSE.responseObjectDataTotal(ctx, userService.query(queryJson));
  }

  /**
   * Create a new user.
   *
   * @param ctx Vert.x routing context (body → user info JSON; writes JSON
   *            response)
   */
  public void create(RoutingContext ctx) {
    User u = ctx.user();

    JsonObject userInfo = ctx.body().asJsonObject();
    userInfo.put("create_by", u.principal().getInteger("id"));

    UserService userService = new UserService(ctx);
    RESPONSE.responseCreate(ctx, userService.insert(userInfo));
  }

  /**
   * Update an existing user.
   *
   * @param ctx Vert.x routing context (body → user info JSON; writes JSON
   *            response)
   */
  public void update(RoutingContext ctx) {
    User u = ctx.user();

    JsonObject userInfo = ctx.body().asJsonObject();
    userInfo.put("update_by", u.principal().getInteger("id"));

    UserService userService = new UserService(ctx);
    RESPONSE.responseUpdate(ctx, userService.update(userInfo));
  }

  /**
   * Delete a user.
   *
   * @param ctx Vert.x routing context (query string → params; writes JSON
   *            response)
   */
  public void delete(RoutingContext ctx) {
    UserService userService = new UserService(ctx);

    RESPONSE.responseDelete(ctx, userService.delete(REQUEST.getQueryJson(ctx)));
  }

  /**
   * Get current user's permission codes.
   *
   * @param ctx Vert.x routing context (query string → params; writes JSON
   *            response)
   */
  public void permission(RoutingContext ctx) {
    UserService userService = new UserService(ctx);
    JsonObject queryJson = REQUEST.getQueryJson(ctx);

    userService.permissionQuery(queryJson)
        .onFailure(err -> {
          RESPONSE.failed(ctx, err.getMessage());
        })
        .onSuccess((val) -> {
          JsonArray permissions = val.getJsonArray("data");
          JsonArray permissionCodes = new JsonArray();
          permissions.forEach(permission -> {
            permissionCodes.add(((JsonObject) permission).getString("permission_code"));
          });
          RESPONSE.success(ctx, permissionCodes);
        });
  }

  /**
   * Query permission list by pagination.
   *
   * @param ctx Vert.x routing context (query string → params; writes JSON
   *            response)
   */
  public void permissionQuery(RoutingContext ctx) {
    UserService userService = new UserService(ctx);
    JsonObject queryJson = REQUEST.getQueryJson(ctx);
    RESPONSE.responseObjectDataTotal(ctx, userService.permissionQuery(queryJson));
  }

  /**
   * Assign permission to a user.
   *
   * @param ctx Vert.x routing context (body → assign payload; writes JSON
   *            response)
   */
  public void assignPermission(RoutingContext ctx) {
    UserService userService = new UserService(ctx);
    RESPONSE.responseAssign(ctx, userService.assignPermission(ctx.body().asJsonObject()));
  }

  /**
   * Unassign permission from a user.
   *
   * @param ctx Vert.x routing context (query string → params; writes JSON
   *            response)
   */
  public void unAssignPermission(RoutingContext ctx) {
    UserService userService = new UserService(ctx);
    JsonObject queryJson = REQUEST.getQueryJson(ctx);
    RESPONSE.responseUnAssign(ctx, userService.unAssignPermission(queryJson));
  }

  /**
   * Query role list by pagination.
   *
   * @param ctx Vert.x routing context (query string → params; writes JSON
   *            response)
   */
  public void roleQuery(RoutingContext ctx) {
    UserService userService = new UserService(ctx);
    JsonObject queryJson = REQUEST.getQueryJson(ctx);
    RESPONSE.responseObjectDataTotal(ctx, userService.roleQuery(queryJson));
  }

  /**
   * Assign a role to a user.
   *
   * @param ctx Vert.x routing context (body → assign payload; writes JSON
   *            response)
   */
  public void assignRole(RoutingContext ctx) {
    UserService userService = new UserService(ctx);
    RESPONSE.responseAssign(ctx, userService.assignRole(ctx.body().asJsonObject()));
  }

  /**
   * Unassign a role from a user.
   *
   * @param ctx Vert.x routing context (query string → params; writes JSON
   *            response)
   */
  public void unAssignRole(RoutingContext ctx) {
    UserService userService = new UserService(ctx);
    JsonObject queryJson = REQUEST.getQueryJson(ctx);
    RESPONSE.responseUnAssign(ctx, userService.unAssignRole(queryJson));
  }
}