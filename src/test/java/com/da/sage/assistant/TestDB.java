/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-20 22:09:38                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-20 22:52:32                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.da.sage.assistant.db.DB;
import com.da.sage.assistant.db.MybatisHelper;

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
public class TestDB {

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
  public void testDB1(Vertx vertx, VertxTestContext tc) throws Throwable {
    String sql = """
        SELECT SQL_CALC_FOUND_ROWS  * from user;
        SELECT FOUND_ROWS();
                    """;
    DB.selectBySql("sa", sql, JsonObject.of("p1", "AAAA"))
        .onSuccess(rs -> {
          log.info("{}", rs.encode());
          tc.completeNow();
        })
        .onFailure(e -> {
          tc.failNow(e);
        });
  }

  @Test
  public void testDB3(Vertx vertx, VertxTestContext tc) throws Throwable {
    String sql = """
        SELECT '${p1}' AS p1 ;
                    """;
    DB.selectBySql("sage", sql, JsonObject.of("p1", "AAAA"))
        .onSuccess(rs -> {
          log.info("{}", rs.encode());
          tc.completeNow();
        })
        .onFailure(e -> {
          tc.failNow(e);
        });
  }

}