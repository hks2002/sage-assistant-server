/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 09:55:43                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-23 12:33:03                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.handler.sage;

import io.vertx.ext.web.RoutingContext;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class CommonHandler extends DataQueryHandler {
  public void allSites(RoutingContext ctx) {
    queryArray(ctx, "CommonMapper.ALL_SITES");
  }

  public void representativeFindByLike(RoutingContext ctx) {
    queryArray(ctx, "CommonMapper.REPRESENTATIVE_FIND_BY_LIKE");
  }

  public void buyerFindByLike(RoutingContext ctx) {
    queryArray(ctx, "CommonMapper.BUYER_FIND_BY_LIKE");
  }

  public void accountantByLike(RoutingContext ctx) {
    queryArray(ctx, "CommonMapper.T_ACCOUNTANT_FIND_BY_LIKE");
  }

  public void developerFindByLike(RoutingContext ctx) {
    queryArray(ctx, "CommonMapper.T_DEVELOPER_FIND_BY_LIKE");
  }

  public void soFindByLike(RoutingContext ctx) {
    queryArray(ctx, "CommonMapper.SO_FIND_BY_LIKE");
  }

  public void projectFindByLike(RoutingContext ctx) {
    queryArray(ctx, "CommonMapper.PROJECT_FIND_BY_LIKE");
  }

  public void logisticsOperatorFindByLike(RoutingContext ctx) {
    queryArray(ctx, "CommonMapper.LOGISTICS_OPERATOR_FIND_BY_LIKE");
  }
}