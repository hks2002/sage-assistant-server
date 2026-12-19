/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 09:44:23                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-14 09:51:37                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.handler.sa;

import com.da.sage.assistant.service.sa.DataQueryService;
import com.da.sage.assistant.serviceStatic.REQUEST;
import com.da.sage.assistant.serviceStatic.RESPONSE;

import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class DataQueryHandler {

  private DataQueryService ds = new DataQueryService();

  /**
   * Query available data source list.
   *
   * @param ctx Vert.x routing context (query string → params; writes JSON
   *            response)
   */
  public void source(RoutingContext ctx) {
    RESPONSE.responseArray(ctx, ds.getDataSource());
  }

  /**
   * Run a test query against a user data source.
   *
   * @param ctx Vert.x routing context (body → data info; writes JSON response)
   */
  public void test(RoutingContext ctx) {
    JsonObject dataInfo = ctx.body().asJsonObject();
    RESPONSE.responseObjectDataTotal(ctx, ds.test(dataInfo));
  }

  /**
   * Query data by path param db and data_code.
   *
   * @param ctx Vert.x routing context (path params + query string → params;
   *            writes JSON response)
   */
  public void query(RoutingContext ctx) {
    String db = ctx.pathParam("db");
    String dataCode = ctx.pathParam("data_code");
    JsonObject params = REQUEST.getQueryJson(ctx);

    RESPONSE.responseObjectDataTotal(ctx, ds.query(db, dataCode, params));
  }
}