/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 09:55:43                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-23 12:44:45                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.handler.sage;

import io.vertx.ext.web.RoutingContext;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class FinanceHandler extends DataQueryHandler {

  public void accountEntry(RoutingContext ctx) {
    queryArray(ctx, "FinanceMapper.ACCOUNT_ENTRY");
  }

  public void accountEntryCnt(RoutingContext ctx) {
    queryArray(ctx, "FinanceMapper.ACCOUNT_ENTRY_CNT");
  }
}