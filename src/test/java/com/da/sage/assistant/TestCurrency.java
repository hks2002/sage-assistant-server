/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-20 22:13:38                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-20 22:13:38                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.da.sage.assistant.db.DB;
import com.da.sage.assistant.db.MybatisHelper;
import com.da.sage.assistant.service.sage.CurrencyService;

import io.vertx.config.ConfigRetriever;
import io.vertx.config.ConfigRetrieverOptions;
import io.vertx.config.ConfigStoreOptions;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.junit5.VertxExtension;
import io.vertx.junit5.VertxTestContext;
import lombok.extern.log4j.Log4j2;

@Log4j2
@ExtendWith(VertxExtension.class)
public class TestCurrency {

  @BeforeAll
  public static void setup(Vertx vertx, VertxTestContext tc) throws Throwable {
    log.info("Test Setup...");
    ConfigRetrieverOptions options = new ConfigRetrieverOptions()
        .addStore(new ConfigStoreOptions()
            .setType("file")
            .setConfig(new JsonObject()
                .put("path", "src/main/resources/conf/config-dev.json")));

    ConfigRetriever retriever = ConfigRetriever.create(vertx, options);
    JsonObject config = retriever.getConfig().await();
    DB.setupDB(vertx, config);
    MybatisHelper.setupMybatis();

    tc.completeNow();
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