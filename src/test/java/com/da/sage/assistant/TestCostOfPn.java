/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-20 22:13:07                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-20 22:50:07                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.da.sage.assistant.db.DB;
import com.da.sage.assistant.db.MybatisHelper;
import com.da.sage.assistant.service.sage.CostProfitService;

import io.vertx.config.ConfigRetriever;
import io.vertx.config.ConfigRetrieverOptions;
import io.vertx.config.ConfigStoreOptions;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.junit5.VertxExtension;
import io.vertx.junit5.VertxTestContext;
import lombok.extern.log4j.Log4j2;

@Log4j2
@ExtendWith(VertxExtension.class)
public class TestCostOfPn {
  private static final String PN = "D71STA00005G02";
  private static final String LIMIT = "100";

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

  private static double[] totals(JsonArray rows) {
    double sales = 0, cost = 0, profit = 0;
    for (int i = 0; i < rows.size(); i++) {
      JsonObject row = rows.getJsonObject(i);
      sales += row.getDouble("SalesAmount", 0d);
      cost += row.getDouble("Cost", 0d);
      profit += row.getDouble("Profit", 0d);
    }
    return new double[] { sales, cost, profit };
  }

  /** Two-query Java-side merge. */
  @Test
  public void testCostOfPn(Vertx vertx, VertxTestContext tc) {
    JsonObject params = JsonObject.of("PN", PN, "limit", LIMIT);
    long start = System.nanoTime();
    CostProfitService cps = new CostProfitService();

    cps.queryCostProfit(params, "CostProfitMapper.SALES_ORDER_LINES_OF_PN")
        .onSuccess(rows -> {
          long elapsed = (System.nanoTime() - start) / 1_000_000;
          double[] t = totals(rows);
          log.info("[JAVA] PN={} rows={} elapsed={} ms sales={} cost={} profit={}",
              PN, rows.size(), elapsed, t[0], t[1], t[2]);
          if (!rows.isEmpty()) {
            log.info("[JAVA] first row keys={}", rows.getJsonObject(0).fieldNames());
          }
          tc.completeNow();
        })
        .onFailure(err -> {
          long elapsed = (System.nanoTime() - start) / 1_000_000;
          log.error("[JAVA] PN={} failed after {} ms", PN, elapsed, err);
          tc.failNow(err);
        });
  }
}