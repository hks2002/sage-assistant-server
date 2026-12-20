/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-20 20:16:16                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-20 23:55:39                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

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
public class TestConfig {

  @Test
  void testWithDefaultStore(Vertx vertx, VertxTestContext tc) throws Throwable {

    ConfigRetrieverOptions options = new ConfigRetrieverOptions()
        .setIncludeDefaultStores(true)
        .addStore(new ConfigStoreOptions()
            .setType("file")
            .setConfig(JsonObject.of("path", "src/main/resources/conf/config-dev.json")));
    ConfigRetriever retriever = ConfigRetriever.create(vertx, options);

    retriever.getConfig()
        .onSuccess(retrievedConfig -> {
          // Retriever 配置作为基础；-conf 中的同名字段优先
          JsonObject finalConfig = retrievedConfig.copy();
          log.info("config: {}", finalConfig.encodePrettily());
          tc.completeNow();
        })
        .onFailure(err -> {
          tc.failNow(err);
        });

  }

  @Test
  void testWithoutDefaultStore(Vertx vertx, VertxTestContext tc) throws Throwable {

    ConfigRetrieverOptions options = new ConfigRetrieverOptions()
        .setIncludeDefaultStores(false)
        .addStore(new ConfigStoreOptions()
            .setType("file")
            .setConfig(new JsonObject()
                .put("path", "src/main/resources/conf/config-dev.json")));
    ConfigRetriever retriever = ConfigRetriever.create(vertx, options);

    retriever.getConfig()
        .onSuccess(retrievedConfig -> {
          // Retriever 配置作为基础；-conf 中的同名字段优先
          JsonObject finalConfig = retrievedConfig.copy();
          log.info("config: {}", finalConfig.encodePrettily());
          tc.completeNow();
        })
        .onFailure(err -> {
          tc.failNow(err);
        });

  }

  @Test
  void testStoreSize(Vertx vertx, VertxTestContext tc) throws Throwable {

    ConfigRetrieverOptions options = new ConfigRetrieverOptions()
        .setIncludeDefaultStores(true)
        .addStore(new ConfigStoreOptions()
            .setType("file")
            .setConfig(new JsonObject()
                .put("path", "src/main/resources/conf/config-dev.json")));

    int size = options.getStores().size();
    log.info("size:{}", size);
    ConfigRetriever retriever = ConfigRetriever.create(vertx, options);

    retriever.getConfig()
        .onSuccess(retrievedConfig -> {
          // Retriever 配置作为基础；-conf 中的同名字段优先
          JsonObject finalConfig = retrievedConfig.copy();
          log.info("config: {}", finalConfig.encodePrettily());
          tc.completeNow();
        })
        .onFailure(err -> {
          tc.failNow(err);
        });

  }
}