/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 09:55:43                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-17 15:53:35                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.handler.sage;

import io.vertx.ext.web.RoutingContext;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class SalesHandler extends DataQueryHandler {
  public void salesQuote(RoutingContext ctx) {
    queryArray(ctx, "SalesQuoteMapper.SALES_QUOTE_OF_PN", "QuoteDate");
  }

  public void salesOrder(RoutingContext ctx) {
    queryArray(ctx, "SalesOrderMapper.SALES_ORDER_OF_PN", "OrderDate");
  }

  public void salesDelivery(RoutingContext ctx) {
    queryArray(ctx, "SalesOrderMapper.SALES_DELIVERY_OF_PN");
  }

  public void salesOrderLineDetails(RoutingContext ctx) {
    queryArray(ctx, "SalesOrderMapper.SALES_ORDER_LINE_DETAILS");
  }

  public void salesOrderLineDetailsCnt(RoutingContext ctx) {
    queryArray(ctx, "SalesOrderMapper.SALES_ORDER_LINE_DETAILS_CNT");
  }

  public void salesOrderLineOTD(RoutingContext ctx) {
    queryArray(ctx, "SalesOrderMapper.SALES_ORDER_LINE_OTD_BY_TARGET");
  }

  public void salesOrderLineDOD(RoutingContext ctx) {
    queryArray(ctx, "SalesOrderMapper.SALES_ORDER_LINE_DOD");
  }

  public void salesOrderLineAmountSum(RoutingContext ctx) {
    querySum(ctx, "SalesOrderMapper.SALES_ORDER_LINE_AMOUNT_BY_TARGET");
  }

  public void salesOrderLineCountSum(RoutingContext ctx) {
    querySum(ctx, "SalesOrderMapper.SALES_ORDER_LINE_COUNT_BY_TARGET");
  }

  public void salesOrderLineAmountTopN(RoutingContext ctx) {
    queryTopN(ctx, "SalesOrderMapper.SALES_ORDER_LINE_AMOUNT_BY_TARGET");
  }

  public void salesOrderLineCountTopN(RoutingContext ctx) {
    queryTopN(ctx, "SalesOrderMapper.SALES_ORDER_LINE_COUNT_BY_TARGET");
  }

  public void salesOrderCost(RoutingContext ctx) {
    queryCostProfit(ctx, "CostProfitMapper.SALES_ORDER_LINES_OF_PN");
  }

  public void projectProfit(RoutingContext ctx) {
    queryCostProfit(ctx, "CostProfitMapper.SALES_ORDER_LINES_OF_PROJECT");
  }

  public void projectProfitCnt(RoutingContext ctx) {
    queryArray(ctx, "CostProfitMapper.SALES_ORDER_LINES_OF_PROJECT_CNT");
  }
}