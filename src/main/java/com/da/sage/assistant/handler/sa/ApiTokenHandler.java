package com.da.sage.assistant.handler.sa;

import com.da.sage.assistant.serviceStatic.REQUEST;
import com.da.sage.assistant.serviceStatic.RESPONSE;
import com.da.sage.assistant.serviceStatic.TOKEN;

import io.vertx.core.json.JsonObject;
import io.vertx.ext.auth.User;
import io.vertx.ext.web.RoutingContext;
import lombok.extern.log4j.Log4j2;

/**
 * Api token management: issue, list, revoke and delete long lived tokens bound
 * to
 * a user, used by system integration instead of a Session.
 */
@Log4j2
public class ApiTokenHandler {

  /**
   * Create an api token, the clear text token is returned once and never again.
   *
   * @param ctx Vert.x routing context (body → token info JSON; writes JSON
   *            response)
   */
  public void create(RoutingContext ctx) {
    User u = ctx.user();
    JsonObject tokenInfo = ctx.body().asJsonObject();

    if (tokenInfo == null) {
      RESPONSE.badRequest(ctx, "Missing request body");
      return;
    }

    if (u != null) {
      tokenInfo.put("create_by", u.principal().getInteger("id"));
    }

    RESPONSE.responseObject(ctx, TOKEN.create(tokenInfo));
  }

  /**
   * Query api token list by pagination.
   *
   * @param ctx Vert.x routing context (query string → params; writes JSON
   *            response)
   */
  public void query(RoutingContext ctx) {
    RESPONSE.responseObjectDataTotal(ctx, TOKEN.query(REQUEST.getQueryJson(ctx)));
  }

  /**
   * Revoke an api token, the row is kept so it can still be traced.
   *
   * @param ctx Vert.x routing context (body → token id JSON; writes JSON
   *            response)
   */
  public void revoke(RoutingContext ctx) {
    User u = ctx.user();
    JsonObject tokenInfo = ctx.body().asJsonObject();

    if (tokenInfo == null) {
      tokenInfo = REQUEST.getQueryJson(ctx);
    }

    if (u != null) {
      tokenInfo.put("update_by", u.principal().getInteger("id"));
    }

    RESPONSE.responseUpdate(ctx, TOKEN.revoke(tokenInfo));
  }

  /**
   * Delete an api token, its credentials stop working immediately.
   *
   * @param ctx Vert.x routing context (query string → params; writes JSON
   *            response)
   */
  public void delete(RoutingContext ctx) {
    RESPONSE.responseDelete(ctx, TOKEN.delete(REQUEST.getQueryJson(ctx)));
  }
}