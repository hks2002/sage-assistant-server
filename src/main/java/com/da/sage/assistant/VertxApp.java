/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 10:08:40                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-14 10:08:40                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import io.vertx.launcher.application.VertxApplication;
import io.vertx.launcher.application.VertxApplicationHooks;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class VertxApp {
  static public volatile String[] appArgs = null;

  public static void main(String[] args) {

    List<String> list = new ArrayList<>();
    list.add("com.da.sage.assistant.WebServerVerticle");
    list.addAll(Arrays.asList(args));
    appArgs = list.toArray(new String[0]);

    log.info("Starting VertxApplication with args: {}", list);

    VertxApplicationHooks hooks = new VertxAppHooks();
    VertxApplication app = new VertxApplication(appArgs, hooks);
    app.launch();
  }
}