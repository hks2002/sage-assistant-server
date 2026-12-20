package com.da.sage.assistant.router.subRouter;

import com.da.sage.assistant.handler.sa.ChartHandler;

import io.vertx.core.Vertx;
import io.vertx.ext.web.Router;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class ChartRouter {
  public static Router create(Vertx vertx) {
    Router router = Router.router(vertx);
    ChartHandler chartHandler = new ChartHandler();

    router.get("/query").handler(chartHandler::query);
    router.post("/create").handler(chartHandler::create);
    router.put("/update").handler(chartHandler::update);
    router.delete("/delete").handler(chartHandler::delete);

    return router;
  }

}
