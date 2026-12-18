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
