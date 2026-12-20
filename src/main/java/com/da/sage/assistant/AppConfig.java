/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 10:08:51                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-14 10:08:52                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant;

import io.vertx.config.ConfigRetriever;
import io.vertx.config.ConfigRetrieverOptions;
import io.vertx.config.ConfigStoreOptions;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class AppConfig {

  static public volatile JsonObject config = null;

  public static void setup(JsonObject config) {
    AppConfig.config = config;
  }

  public static Future<JsonObject> setupPeriod(Vertx vertx, String configPath, int scanPeriod) {
    ConfigStoreOptions storeOptions = new ConfigStoreOptions()
        .setOptional(true)
        .setType("file").setFormat("json")
        .setConfig(JsonObject.of("path", configPath));

    ConfigRetrieverOptions retrieveOptions = new ConfigRetrieverOptions()
        .addStore(storeOptions)
        .setScanPeriod(scanPeriod);

    ConfigRetriever cfgRetriever = ConfigRetriever.create(vertx, retrieveOptions);
    cfgRetriever.listen(change -> {
      JsonObject newConf = change.getNewConfiguration();
      if (newConf.equals(AppConfig.config)) {
        return;
      }
      setup(newConf);
    });

    // The first time to load the config
    Future<JsonObject> configFuture = cfgRetriever.getConfig();
    configFuture.onSuccess(f -> {
      setup(f);
    });

    return configFuture;
  }

  public static void printConfig() {
    if (AppConfig.config == null) {
      log.info("Config is not loaded yet");
      return;
    }
    String safeStr = AppConfig.config
        .encodePrettily()
        .replaceAll("(\\\"password\\\" : \\\").*(\\\",)", "$1******$2");
    log.info("Current Config: \n{}", safeStr);
  }

}