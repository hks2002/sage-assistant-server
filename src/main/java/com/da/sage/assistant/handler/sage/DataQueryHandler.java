/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 09:55:43                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-17 15:53:04                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.handler.sage;

import com.da.sage.assistant.service.sage.CostProfitService;
import com.da.sage.assistant.service.sage.DataQueryService;
import com.da.sage.assistant.service.sage.DataQuerySumService;
import com.da.sage.assistant.service.sage.DataQueryTopService;
import com.da.sage.assistant.serviceStatic.REQUEST;
import com.da.sage.assistant.serviceStatic.RESPONSE;

import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class DataQueryHandler {
  private final DataQueryService dqs = new DataQueryService();
  private final CostProfitService cps = new CostProfitService();
  private final DataQuerySumService sumDqs = new DataQuerySumService();
  private final DataQueryTopService topDqs = new DataQueryTopService();

  public void queryArray(RoutingContext ctx, String sqlId) {
    RESPONSE.responseArray(ctx, dqs.query(REQUEST.getQueryJson(ctx), sqlId));
  }

  public void queryArray(RoutingContext ctx, String sqlId, String currencyDate) {
    JsonObject params = REQUEST.getQueryJson(ctx);
    params.put("CurrencyDate", currencyDate);
    RESPONSE.responseArray(ctx, dqs.query(params, sqlId));
  }

  public void querySum(RoutingContext ctx, String sqlId) {
    RESPONSE.responseArray(ctx, sumDqs.querySum(REQUEST.getQueryJson(ctx), sqlId));
  }

  public void querySum(RoutingContext ctx, String sqlId, String currencyDate) {
    JsonObject params = REQUEST.getQueryJson(ctx);
    params.put("CurrencyDate", currencyDate);
    RESPONSE.responseArray(ctx, sumDqs.querySum(params, sqlId));
  }

  public void queryTopN(RoutingContext ctx, String sqlId) {
    RESPONSE.responseArray(ctx, topDqs.queryTopN(REQUEST.getQueryJson(ctx), sqlId));
  }

  public void queryTopN(RoutingContext ctx, String sqlId, String currencyDate) {
    JsonObject params = REQUEST.getQueryJson(ctx);
    params.put("CurrencyDate", currencyDate);
    RESPONSE.responseArray(ctx, topDqs.queryTopN(params, sqlId));
  }

  public void queryCostProfit(RoutingContext ctx, String sqlId) {
    JsonObject params = REQUEST.getQueryJson(ctx);
    RESPONSE.responseArray(ctx, cps.queryCostProfit(params, sqlId));
  }

}