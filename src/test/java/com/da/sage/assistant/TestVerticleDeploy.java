package com.da.sage.assistant;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.da.sage.assistant.db.DB;
import com.da.sage.assistant.db.MybatisHelper;
import com.da.sage.assistant.serviceStatic.FS;

import io.vertx.core.Vertx;
import io.vertx.junit5.VertxExtension;
import io.vertx.junit5.VertxTestContext;
import lombok.extern.log4j.Log4j2;

@Log4j2
@ExtendWith(VertxExtension.class)
public class TestVerticleDeploy {
  @BeforeAll
  public static void setup(Vertx vertx, VertxTestContext tc) throws Throwable {
    log.info("Test Setup...");
    FS.setup(vertx);

    AppConfig.setupPeriod(vertx, "src/main/resources/config-dev.json", 1000)
        .onComplete(ar -> {
          DB.setupDB();
          MybatisHelper.setupMybatis();
          tc.completeNow();
        });
  }

  @Test
  void verticleDeploy(Vertx vertx, VertxTestContext tc) throws Throwable {
    log.info("App config: {}", AppConfig.config.encodePrettily());
    tc.completeNow();
  }
}