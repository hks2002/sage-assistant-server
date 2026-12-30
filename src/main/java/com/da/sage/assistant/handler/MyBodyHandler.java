package com.da.sage.assistant.handler;

import io.vertx.core.Handler;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.handler.BodyHandler;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class MyBodyHandler implements Handler<RoutingContext> {
  private final BodyHandler delegate;

  private MyBodyHandler(BodyHandler delegate) {
    this.delegate = delegate;
  }

  public static MyBodyHandler create(JsonObject appConfig) {
    JsonObject cfg = appConfig == null
        ? new JsonObject()
        : appConfig.getJsonObject("upload", new JsonObject());

    long bodyLimit = cfg.getLong("bodyLimit", -1L);
    boolean deleteUploadedFilesOnEnd = cfg.getBoolean("deleteUploadedFilesOnEnd", true);

    BodyHandler delegate = BodyHandler.create()
        .setDeleteUploadedFilesOnEnd(deleteUploadedFilesOnEnd)
        .setBodyLimit(bodyLimit);

    log.info("body handler created, bodyLimit: {}, deleteUploadedFilesOnEnd: {}",
        bodyLimit, deleteUploadedFilesOnEnd);

    return new MyBodyHandler(delegate);
  }

  @Override
  public void handle(RoutingContext ctx) {
    delegate.handle(ctx);
  }
}