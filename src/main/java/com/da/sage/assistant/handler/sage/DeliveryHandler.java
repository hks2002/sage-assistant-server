/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 09:55:43                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-18 00:54:36                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.handler.sage;

import io.vertx.ext.web.RoutingContext;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class DeliveryHandler extends DataQueryHandler {
  public void deliveryLineDetails(RoutingContext ctx) {
    queryArray(ctx, "DeliveryMapper.DELIVERY_LINE_DETAILS");
  }

  public void deliveryLineDetailsCnt(RoutingContext ctx) {
    queryArray(ctx, "DeliveryMapper.DELIVERY_LINE_DETAILS_CNT");
  }

  public void deliveryLineAmountSum(RoutingContext ctx) {
    querySum(ctx, "DeliveryMapper.DELIVERY_LINE_AMOUNT_BY_TARGET");
  }

  public void deliveryLineCountSum(RoutingContext ctx) {
    querySum(ctx, "DeliveryMapper.DELIVERY_LINE_COUNT_BY_TARGET");
  }

  public void deliveryLineAmountTopN(RoutingContext ctx) {
    queryTopN(ctx, "DeliveryMapper.DELIVERY_LINE_AMOUNT_BY_TARGET");
  }

  public void deliveryLineCountTopN(RoutingContext ctx) {
    queryTopN(ctx, "DeliveryMapper.DELIVERY_LINE_COUNT_BY_TARGET");
  }

  public void packLineDetails(RoutingContext ctx) {
    queryArray(ctx, "DeliveryMapper.PACK_LINE_DETAILS");
  }

  public void packLineDetailsCnt(RoutingContext ctx) {
    queryArray(ctx, "DeliveryMapper.PACK_LINE_DETAILS_CNT");
  }

  public void packLineCountSum(RoutingContext ctx) {
    querySum(ctx, "DeliveryMapper.PACK_LINE_COUNT_BY_TARGET");
  }

  public void packLineCountTopN(RoutingContext ctx) {
    queryTopN(ctx, "DeliveryMapper.PACK_LINE_COUNT_BY_TARGET");
  }
}