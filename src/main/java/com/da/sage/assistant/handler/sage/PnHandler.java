/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 09:55:43                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-14 12:10:31                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.handler.sage;

import io.vertx.ext.web.RoutingContext;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class PnHandler extends DataQueryHandler {

  public void pnFindByLike(RoutingContext ctx) {
    queryArray(ctx, "PnMapper.PN_FIND_BY_LIKE");
  }

  public void pnIndustrialization(RoutingContext ctx) {
    queryArray(ctx, "PnMapper.PN_INDUSTRIALIZATION");
  }

  public void pnAllPnInRoot(RoutingContext ctx) {
    queryArray(ctx, "PnMapper.PN_ALL_IN_ROOT");
  }

  public void pnOptionPN(RoutingContext ctx) {
    queryArray(ctx, "PnMapper.PN_OPTION_PN");
  }

  public void pnOptionPNShort(RoutingContext ctx) {
    queryArray(ctx, "PnMapper.PN_OPTION_PN_SHORT");
  }

  public void pnGroup1(RoutingContext ctx) {
    queryArray(ctx, "PnMapper.PN_GROUP1");
  }

  public void pnGroup2(RoutingContext ctx) {
    queryArray(ctx, "PnMapper.PN_GROUP2");
  }

  public void pnGroup3(RoutingContext ctx) {
    queryArray(ctx, "PnMapper.PN_GROUP3");
  }

  public void pnProgram(RoutingContext ctx) {
    queryArray(ctx, "PnMapper.PN_PROGRAM");
  }

  public void pnFamily(RoutingContext ctx) {
    queryArray(ctx, "PnMapper.PN_FAMILY");
  }

}