/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 09:55:43                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-14 12:10:03                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.handler.sage;

import io.vertx.ext.web.RoutingContext;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class StockHandler extends DataQueryHandler {

  public void pnStockInfo(RoutingContext ctx) {
    queryArray(ctx, "StockMapper.STOCK_INFO");
  }

  public void stockHistory(RoutingContext ctx) {
    queryArray(ctx, "StockMapper.STOCK_HISTORY");
  }

  public void stockHistoryCnt(RoutingContext ctx) {
    queryArray(ctx, "StockMapper.STOCK_HISTORY_CNT");
  }

  public void stockSummary(RoutingContext ctx) {
    queryArray(ctx, "StockMapper.STOCK_SUMMARY");
  }
}