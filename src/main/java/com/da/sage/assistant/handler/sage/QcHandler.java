/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 09:55:43                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-14 12:28:30                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.handler.sage;

import io.vertx.ext.web.RoutingContext;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class QcHandler extends DataQueryHandler {
  public void ncCategory(RoutingContext ctx) {
    queryArray(ctx, "QcMapper.NC_CATEGORY");
  }

  public void ncType(RoutingContext ctx) {
    queryArray(ctx, "QcMapper.NC_TYPE");
  }

  public void ncQC(RoutingContext ctx) {
    queryArray(ctx, "CommonMapper.QC_FIND_BY_LIKE");
  }

  public void ncLineDetails(RoutingContext ctx) {
    queryArray(ctx, "QcMapper.NC_LINE_DETAILS");
  }

  public void ncLineDetailsCnt(RoutingContext ctx) {
    queryArray(ctx, "QcMapper.NC_LINE_DETAILS_CNT");
  }

  public void ncYieldByTarget(RoutingContext ctx) {
    queryArray(ctx, "QcMapper.NC_YIELD_BY_TARGET");
  }

  public void ncLineCountSum(RoutingContext ctx) {
    querySum(ctx, "QcMapper.NC_LINE_COUNT_BY_TARGET");
  }

  public void ncLineCountTopN(RoutingContext ctx) {
    queryTopN(ctx, "QcMapper.NC_LINE_COUNT_BY_TARGET");
  }
}