/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 09:55:43                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-23 12:57:41                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.handler.sage;

import io.vertx.ext.web.RoutingContext;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class SageDevHandler extends DataQueryHandler {

  public void tables(RoutingContext ctx) {
    queryArray(ctx, "SageDevMapper.TABLES");
  }

  public void tablesCnt(RoutingContext ctx) {
    queryArray(ctx, "SageDevMapper.TABLES_CNT");
  }

  public void tableFields(RoutingContext ctx) {
    queryArray(ctx, "SageDevMapper.TABLE_FIELDS");
  }

  public void tableFieldsCnt(RoutingContext ctx) {
    queryArray(ctx, "SageDevMapper.TABLE_FIELDS_CNT");
  }

  public void tableIndexes(RoutingContext ctx) {
    queryArray(ctx, "SageDevMapper.INDEXES");
  }

  public void tableIndexesCnt(RoutingContext ctx) {
    queryArray(ctx, "SageDevMapper.INDEXES_CNT");
  }

  public void menus(RoutingContext ctx) {
    queryArray(ctx, "SageDevMapper.MENUS");
  }

  public void menusCnt(RoutingContext ctx) {
    queryArray(ctx, "SageDevMapper.MENUS_CNT");
  }
}