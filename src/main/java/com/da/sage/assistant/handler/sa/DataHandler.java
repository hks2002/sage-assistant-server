/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 10:00:44                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-14 10:00:44                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.handler.sa;

import com.da.sage.assistant.service.sa.DataService;
import com.da.sage.assistant.serviceStatic.REQUEST;
import com.da.sage.assistant.serviceStatic.RESPONSE;

import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class DataHandler {
  private DataService dataService = new DataService();

  /**
   * Query user data list by pagination.
   *
   * @param ctx Vert.x routing context (query string → params; writes JSON
   *            response)
   */
  public void query(RoutingContext ctx) {
    JsonObject queryJson = REQUEST.getQueryJson(ctx);
    RESPONSE.responseObjectDataTotal(ctx, dataService.query(queryJson));
  }

  /**
   * Create a new user data record.
   *
   * @param ctx Vert.x routing context (body → data info JSON; writes JSON
   *            response)
   */
  public void create(RoutingContext ctx) {
    Integer userId = ctx.user().principal().getInteger("id");
    JsonObject dataInfo = ctx.body().asJsonObject();

    dataInfo.put("create_by", userId);
    dataInfo.put("owner_id", userId);

    RESPONSE.responseCreate(ctx, dataService.insert(dataInfo));
  }

  /**
   * Update an existing user data record (owner or admin only).
   *
   * @param ctx Vert.x routing context (body → data info JSON; writes JSON
   *            response)
   */
  public void update(RoutingContext ctx) {
    Integer userId = ctx.user().principal().getInteger("id");
    String userName = ctx.user().principal().getString("login_name");
    JsonObject dataInfo = ctx.body().asJsonObject();
    Integer ownerId = dataInfo.getInteger("owner_id");

    if (!userName.equals("sa") && !userId.equals(ownerId)) {
      RESPONSE.forbidden(ctx, "You are not the owner of this data");
      return;
    }
    dataInfo.put("update_by", userId);

    RESPONSE.responseUpdate(ctx, dataService.update(dataInfo));
  }

  /**
   * Delete a user data record (owner or admin only).
   *
   * @param ctx Vert.x routing context (query string → params; writes JSON
   *            response)
   */
  public void delete(RoutingContext ctx) {
    Integer userId = ctx.user().principal().getInteger("id");
    String userName = ctx.user().principal().getString("login_name");
    JsonObject dataInfo = REQUEST.getQueryJson(ctx);
    Integer ownerId = Integer.valueOf(dataInfo.getString("owner_id"));

    if (!userName.equals("sa") && !userId.equals(ownerId)) {
      RESPONSE.forbidden(ctx, "You are not the owner of this data");
      return;
    }

    RESPONSE.responseDelete(ctx, dataService.delete(dataInfo));
  }

}
