package com.da.sage.assistant;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.da.sage.assistant.db.DB;
import com.da.sage.assistant.db.MybatisHelper;
import com.da.sage.assistant.service.sage.CurrencyService;
import com.da.sage.assistant.serviceStatic.FS;

import io.vertx.core.Vertx;
import io.vertx.junit5.VertxExtension;
import io.vertx.junit5.VertxTestContext;
import lombok.extern.log4j.Log4j2;

@Log4j2
@ExtendWith(VertxExtension.class)
public class TestCurrency {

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
  public void initHistoryRate(Vertx vertx, VertxTestContext tc) throws Throwable {
    CurrencyService.initHistoryRate()
        .onSuccess(rate -> {
          tc.completeNow();
        }).onFailure(e -> {
          tc.failNow(e);
        });
  }

  @Test
  public void getDateRate(Vertx vertx, VertxTestContext tc) throws Throwable {
    CurrencyService.getDateRate("RMB", "USD", "2024-08-05")
        .onSuccess(rate -> {
          log.info("{}", rate);
          tc.completeNow();
        }).onFailure(e -> {
          tc.failNow(e);
        });
  }

  @Test
  public void getAvgRate(Vertx vertx, VertxTestContext tc) throws Throwable {
    CurrencyService.getAvgRate("RMB", "USD", "2024-08-05")
        .onSuccess(rate -> {
          log.info("{}", rate);
          tc.completeNow();
        }).onFailure(e -> {
          tc.failNow(e);
        });

  }

  @Test
  public void getDateRateByUSD(Vertx vertx, VertxTestContext tc) throws Throwable {
    CurrencyService.getDateRateByUSD("RMB", "USD", "2024-08-05")
        .onSuccess(rate -> {
          log.info("{}", rate);
          tc.completeNow();
        }).onFailure(e -> {
          tc.failNow(e);
        });
  }

  @Test
  public void invalidKey(Vertx vertx, VertxTestContext tc) throws Throwable {
    CurrencyService.getRate("RMB_USD_2024-08-05")
        .onSuccess(rate -> {
          log.info("{}", rate);
          Assertions.assertEquals(0.0f, rate);
          tc.completeNow();
        }).onFailure(e -> {
          tc.failNow(e);
        });

  }

  @Test
  public void validKey(Vertx vertx, VertxTestContext tc) throws Throwable {
    CurrencyService.getRate("RMBUSD2024-08-05").onSuccess(rate -> {
      log.info("{}", rate);
      tc.completeNow();
    }).onFailure(e -> {
      tc.failNow(e);
    });

  }

}