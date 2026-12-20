/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 10:08:51                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-20 23:45:05                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant;

import io.vertx.core.json.JsonObject;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class AppConfig {

  static public volatile JsonObject config = null;

  public static void setup(JsonObject config) {
    AppConfig.config = config;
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