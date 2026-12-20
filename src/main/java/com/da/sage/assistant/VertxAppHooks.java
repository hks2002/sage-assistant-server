/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 10:08:36                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-21 00:44:58                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant;

import com.da.sage.assistant.db.DB;
import com.da.sage.assistant.service.sage.CommonDataService;
import com.da.sage.assistant.service.sage.CurrencyService;
import com.da.sage.assistant.serviceStatic.FS;

import io.vertx.config.ConfigRetriever;
import io.vertx.config.ConfigRetrieverOptions;
import io.vertx.config.ConfigStoreOptions;
import io.vertx.core.Vertx;
import io.vertx.core.VertxBuilder;
import io.vertx.core.VertxOptions;
import io.vertx.core.json.JsonObject;
import io.vertx.launcher.application.HookContext;
import io.vertx.launcher.application.VertxApplicationHooks;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class VertxAppHooks implements VertxApplicationHooks {

  @Override
  public JsonObject afterVertxOptionsParsed(JsonObject options) {
    log.debug("afterVertxOptionsParsed:\n{}", options != null ? options.encodePrettily() : null);
    return options;
  }

  @Override
  public JsonObject afterDeploymentOptionsParsed(JsonObject options) {
    log.debug("afterDeploymentOptionsParsed:\n{}", options != null ? options.encodePrettily() : null);
    return options;
  }

  @Override
  public JsonObject afterConfigParsed(JsonObject config) {
    log.debug("afterConfigParsed:\n{}", config != null ? config.encodePrettily() : null);
    return config;
  }

  @Override
  public void beforeStartingVertx(HookContext ctx) {
    log.debug("BeforeStartingVertx");
    JacksonConfig.setup();
  }

  @Override
  public VertxBuilder createVertxBuilder(VertxOptions options) {
    log.debug("createVertxBuilder: VertxOptions\n{}", options != null ? options.toJson().encodePrettily() : null);

    return Vertx.builder().with(options);
  }

  @Override
  public void afterVertxStarted(HookContext ctx) {
    log.debug("afterVertxStarted");
    FS.setup(ctx.vertx());
  }

  @Override
  public void beforeDeployingVerticle(HookContext ctx) {
    log.debug("beforeDeployingVerticle");
    Vertx vertx = ctx.vertx();

    ConfigRetrieverOptions options = new ConfigRetrieverOptions()
        .setIncludeDefaultStores(true)
        .addStore(new ConfigStoreOptions()
            .setType("file")
            .setConfig(JsonObject.of("path", getConfPath())));
    ConfigRetriever retriever = ConfigRetriever.create(vertx, options);

    JsonObject config = retriever.getConfig().await();
    JsonObject configOri = ctx.deploymentOptions().getConfig();

    JsonObject finalConfig = configOri == null
        ? new JsonObject()
        : configOri.copy();

    // config 中的同名字段覆盖 configOri
    finalConfig.mergeIn(config, true);

    ctx.deploymentOptions().setConfig(finalConfig);
    AppConfig.setup(finalConfig);
    AppConfig.printConfig();

    DB.setupDB(vertx, finalConfig);
    CurrencyService.initHistoryRate();
    CommonDataService.initCommonData();
    // MybatisHelper.updateMapperSQL();
  }

  @Override
  public void afterVerticleDeployed(HookContext ctx) {
    log.debug("afterVertxStarted");
  }

  @Override
  public void afterFailureToStartVertx(HookContext ctx, Throwable t) {
    log.error("{}", t.getMessage());
  }

  @Override
  public void afterFailureToDeployVerticle(HookContext ctx, Throwable t) {
    log.error("{}", t.getMessage());
    ctx.vertx().close();
  }

  private static String getConfPath() {
    String[] args = VertxApp.appArgs;
    if (args == null) {
      return null;
    }
    for (String arg : args) {
      if (arg.startsWith("--conf=")) {
        return arg.substring("--conf=".length());
      }
      if (arg.startsWith("-conf=")) {
        return arg.substring("-conf=".length());
      }
    }
    return null;
  }

}