/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 10:00:58                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-14 10:00:58                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.handler.sa;

import com.da.sage.assistant.service.sa.RoleService;
import com.da.sage.assistant.serviceStatic.REQUEST;
import com.da.sage.assistant.serviceStatic.RESPONSE;

import io.vertx.core.json.JsonObject;
import io.vertx.ext.auth.User;
import io.vertx.ext.web.RoutingContext;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class RoleHandler {

  private RoleService roleService = new RoleService();

  /**
   * Query role list by pagination.
   *
   * @param ctx Vert.x routing context (query string → params; writes JSON
   *            response)
   */
  public void query(RoutingContext ctx) {
    JsonObject queryJson = REQUEST.getQueryJson(ctx);

    RESPONSE.responseObjectDataTotal(ctx, roleService.query(queryJson));
  }

  /**
   * Create a new role.
   *
   * @param ctx Vert.x routing context (body → role info JSON; writes JSON
   *            response)
   */
  public void create(RoutingContext ctx) {
    User u = ctx.user();
    Integer userId = u.principal().getInteger("id");

    JsonObject roleInfo = ctx.body().asJsonObject();
    roleInfo.put("create_by", userId);

    RESPONSE.responseCreate(ctx, roleService.insert(roleInfo));
  }

  /**
   * Update an existing role.
   *
   * @param ctx Vert.x routing context (body → role info JSON; writes JSON
   *            response)
   */
  public void update(RoutingContext ctx) {
    Integer userId = ctx.user().principal().getInteger("id");
    JsonObject roleInfo = ctx.body().asJsonObject();
    roleInfo.put("update_by", userId);

    RESPONSE.responseUpdate(ctx, roleService.update(roleInfo));
  }

  /**
   * Delete a role.
   *
   * @param ctx Vert.x routing context (query string → params; writes JSON
   *            response)
   */
  public void delete(RoutingContext ctx) {
    RESPONSE.responseDelete(ctx, roleService.delete(REQUEST.getQueryJson(ctx)));
  }

  /**
   * Query permission list for role binding.
   *
   * @param ctx Vert.x routing context (query string → params; writes JSON
   *            response)
   */
  public void permissionQuery(RoutingContext ctx) {
    JsonObject queryJson = REQUEST.getQueryJson(ctx);

    RESPONSE.responseObjectDataTotal(ctx, roleService.permissionQuery(queryJson));
  }

  /**
   * Assign permission to a role.
   *
   * @param ctx Vert.x routing context (body → assign payload; writes JSON
   *            response)
   */
  public void assignPermission(RoutingContext ctx) {
    RESPONSE.responseAssign(ctx, roleService.assignPermission(ctx.body().asJsonObject()));
  }

  /**
   * Unassign permission from a role.
   *
   * @param ctx Vert.x routing context (query string → params; writes JSON
   *            response)
   */
  public void unAssignPermission(RoutingContext ctx) {
    RESPONSE.responseUnAssign(ctx, roleService.unAssignPermission(REQUEST.getQueryJson(ctx)));
  }

  /**
   * Query user list assigned to a role.
   *
   * @param ctx Vert.x routing context (query string → params; writes JSON
   *            response)
   */
  public void userQuery(RoutingContext ctx) {
    JsonObject queryJson = REQUEST.getQueryJson(ctx);

    RESPONSE.responseObjectDataTotal(ctx, roleService.userQuery(queryJson));
  }

  /**
   * Assign a user to a role.
   *
   * @param ctx Vert.x routing context (body → assign payload; writes JSON
   *            response)
   */
  public void assignUser(RoutingContext ctx) {
    RESPONSE.responseAssign(ctx, roleService.assignUser(ctx.body().asJsonObject()));
  }

  /**
   * Unassign a user from a role.
   *
   * @param ctx Vert.x routing context (query string → params; writes JSON
   *            response)
   */
  public void unAssignUser(RoutingContext ctx) {
    RESPONSE.responseUnAssign(ctx, roleService.unAssignUser(REQUEST.getQueryJson(ctx)));
  }
}
