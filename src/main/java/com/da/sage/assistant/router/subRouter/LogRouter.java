/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 09:55:50                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-24 01:58:24                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.router.subRouter;

import com.da.sage.assistant.handler.sa.LogHandler;

import io.vertx.core.Vertx;
import io.vertx.ext.web.Router;

public class LogRouter {
  public static Router create(Vertx vertx) {
    Router router = Router.router(vertx);
    LogHandler logHandler = new LogHandler();

    router.get("/query").handler(logHandler::query);

    return router;
  }
}
