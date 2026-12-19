/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 09:55:43                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-14 12:26:35                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.handler.sage;

import io.vertx.ext.web.RoutingContext;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class PurchaseHandler extends DataQueryHandler {

  public void purchaseOrder(RoutingContext ctx) {
    queryArray(ctx, "PurchaseOrderMapper.PURCHASE_ORDER_OF_PN", "PurchaseDate");
  }

  public void purchaseReceive(RoutingContext ctx) {
    queryArray(ctx, "PurchaseOrderMapper.PURCHASE_RECEIVE_OF_PN");
  }

  public void purchaseOrderLineDetails(RoutingContext ctx) {
    queryArray(ctx, "PurchaseOrderMapper.PURCHASE_ORDER_LINE_DETAILS");
  }

  public void purchaseOrderLineDetailsCnt(RoutingContext ctx) {
    queryArray(ctx, "PurchaseOrderMapper.PURCHASE_ORDER_LINE_DETAILS_CNT");
  }

  public void purchaseOrderLineOTD(RoutingContext ctx) {
    queryArray(ctx, "PurchaseOrderMapper.PURCHASE_ORDER_LINE_OTD_BY_TARGET");
  }

  public void purchaseOrderLineDOD(RoutingContext ctx) {
    queryArray(ctx, "PurchaseOrderMapper.PURCHASE_ORDER_LINE_DOD");
  }

  public void purchaseOrderLineAmountSum(RoutingContext ctx) {
    querySum(ctx, "PurchaseOrderMapper.PURCHASE_ORDER_LINE_AMOUNT");
  }

  public void purchaseOrderLineCountSum(RoutingContext ctx) {
    querySum(ctx, "PurchaseOrderMapper.PURCHASE_ORDER_LINE_COUNT");
  }

  public void purchaseOrderLineAmountTopN(RoutingContext ctx) {
    queryTopN(ctx, "PurchaseOrderMapper.PURCHASE_ORDER_LINE_AMOUNT");
  }

  public void purchaseOrderLineCountTopN(RoutingContext ctx) {
    queryTopN(ctx, "PurchaseOrderMapper.PURCHASE_ORDER_LINE_COUNT");
  }
}