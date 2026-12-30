/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 09:55:50                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-24 01:58:24                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.router.subRouter;

import com.da.sage.assistant.handler.sa.ApiTokenHandler;

import io.vertx.core.Vertx;
import io.vertx.ext.web.Router;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class TokenRouter {
  public static Router create(Vertx vertx) {
    Router router = Router.router(vertx);
    ApiTokenHandler apiTokenHandler = new ApiTokenHandler();

    router.get("/query").handler(apiTokenHandler::query);
    router.post("/create").handler(apiTokenHandler::create);
    router.post("/revoke").handler(apiTokenHandler::revoke);
    router.delete("/delete").handler(apiTokenHandler::delete);

    return router;
  }

}