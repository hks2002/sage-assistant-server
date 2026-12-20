/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-20 22:12:42                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-20 22:50:06                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.da.sage.assistant.db.DB;
import com.da.sage.assistant.db.DBQueryCache;
import com.da.sage.assistant.db.MybatisHelper;

import io.vertx.config.ConfigRetriever;
import io.vertx.config.ConfigRetrieverOptions;
import io.vertx.config.ConfigStoreOptions;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.junit5.VertxExtension;
import io.vertx.junit5.VertxTestContext;
import lombok.extern.log4j.Log4j2;

@Log4j2
@ExtendWith(VertxExtension.class)
public class TestDBCache {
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
  public void test0(Vertx vertx, VertxTestContext tc) throws Throwable {
    DB.selectBySqlId("sa", "user_Query", new JsonObject())
        .onFailure(err -> {
          log.error("{}", err.getMessage());
          tc.failNow(err);
        })
        .onSuccess(s -> {
          log.info("{}", s.encode());
          tc.completeNow();
        });
  }

  @Test
  public void test1(Vertx vertx, VertxTestContext tc) throws Throwable {
    String key = "sa" + "|" + "user_Query" + "|" + "{}";
    Future<JsonArray> f1 = DBQueryCache.get(key);

    f1.onFailure(err -> {
      log.error("{}", err.getMessage());
      tc.failNow(err);
    }).onSuccess(s -> {
      log.info("{}", s.encode());

      tc.completeNow();
    });

  }

  @Test
  public void test2(Vertx vertx, VertxTestContext tc) throws Throwable {
    String key = "sa" + "|" + "user_Query" + "|" + "{}";
    Future<JsonArray> f1 = DBQueryCache.get(key);

    f1.onFailure(err -> {
      log.error("{}", err.getMessage());
      tc.failNow(err);
    }).onSuccess(s -> {
      log.info("{}", s.encode());
    }).andThen(ar -> {
      // now the second query should be from cache, without the sql log
      Future<JsonArray> f2 = DBQueryCache.get(key);
      f2.onFailure(err -> {
        log.error("{}", err.getMessage());
        tc.failNow(err);
      }).onSuccess(s -> {
        log.info("{}", s.encode());
        tc.completeNow();
      });
    });
  }

  @Test
  public void test3(Vertx vertx, VertxTestContext tc) throws Throwable {
    String key = "sa" + "|" + "user_Query" + "|" + "{}";
    Future<JsonArray> f1 = DBQueryCache.get(key);

    f1.onFailure(err -> {
      log.error("{}", err.getMessage());
      tc.failNow(err);
    }).onSuccess(s -> {
      log.info("{}", s.encode());

      tc.completeNow();
    });
  }

  @Test
  public void test4(Vertx vertx, VertxTestContext tc) throws Throwable {
    String key = "sa" + "|" + "user_Query" + "|" + "{}";
    Future<JsonArray> f1 = DBQueryCache.get(key);

    f1.onFailure(err -> {
      log.error("{}", err.getMessage());
      tc.failNow(err);
    }).onSuccess(s -> {
      log.info("{}", s.encode());
    }).andThen(ar -> {
      // now the second query should be from cache, without the sql log
      Future<JsonArray> f2 = DBQueryCache.get(key);

      f2.onFailure(err -> {
        log.error("{}", err.getMessage());
        tc.failNow(err);
      }).onSuccess(s -> {
        log.info("{}", s.encode());

        tc.completeNow();
      });
    });
  }

  @Test
  public void test5(Vertx vertx, VertxTestContext tc) throws Throwable {
    String key = "sa" + "|" + "user_Query" + "|" + "{}";
    Future<JsonArray> f1 = DBQueryCache.get(key);

    f1.onFailure(err -> {
      log.error("{}", err.getMessage());
      tc.failNow(err);
    }).onSuccess(s -> {
      log.info("{}", s.encode());
    }).andThen(ar -> {

      DBQueryCache.invalidateByKey("sa" + "|" + "user_Query");
      Future<JsonArray> f2 = DBQueryCache.get(key);

      f2.onFailure(err -> {
        log.error("{}", err.getMessage());
        tc.failNow(err);
      }).onSuccess(s -> {
        log.info("{}", s.encode());

        tc.completeNow();
      });
    });
  }
}