/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-20 20:43:43                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-30 11:39:32                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.router;

import com.da.sage.assistant.handler.HeartBeatHandler;
import com.da.sage.assistant.handler.MyBodyHandler;
import com.da.sage.assistant.handler.MySessionHandler;
import com.da.sage.assistant.handler.RequestGuardHandler;
import com.da.sage.assistant.router.subRouter.ChartRouter;
import com.da.sage.assistant.router.subRouter.DataQueryRouter;
import com.da.sage.assistant.router.subRouter.DataRouter;
import com.da.sage.assistant.router.subRouter.LogRouter;
import com.da.sage.assistant.router.subRouter.RoleRouter;
import com.da.sage.assistant.router.subRouter.ServerRouter;
import com.da.sage.assistant.router.subRouter.TokenRouter;
import com.da.sage.assistant.router.subRouter.UserRouter;

import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class RootRouter {
  public static Router create(Vertx vertx, JsonObject config) {
    MySessionHandler sessionHandler = MySessionHandler.create(vertx, config);
    MyBodyHandler bodyHandler = MyBodyHandler.create(config);

    HeartBeatHandler heartBeatHandler = new HeartBeatHandler(
        sessionHandler.sessionStore(), sessionHandler.sessionConfig());
    heartBeatHandler.startCleanup(vertx);

    RequestGuardHandler guardHandler = new RequestGuardHandler(vertx, sessionHandler.sessionConfig());

    Router api = Router.router(vertx);

    // The heartbeat route must be registered before the SessionHandler
    api.route("/sa-api/heartbeat").handler(heartBeatHandler::heartbeat);

    api.route().handler(sessionHandler);
    api.route().handler(bodyHandler);

    api.route("/sa-api/*").handler(guardHandler::check);
    api.route("/sa-api/token/*").subRouter(TokenRouter.create(vertx));
    api.route("/sa-api/server/*").subRouter(ServerRouter.create(vertx));
    api.route("/sa-api/log/*").subRouter(LogRouter.create(vertx));
    api.route("/sa-api/user/*").subRouter(UserRouter.create(vertx));
    api.route("/sa-api/role/*").subRouter(RoleRouter.create(vertx));
    api.route("/sa-api/data/*").subRouter(DataRouter.create(vertx));
    api.route("/sa-api/chart/*").subRouter(ChartRouter.create(vertx));
    api.route("/sa-api/data-query/*").subRouter(DataQueryRouter.create(vertx));

    RouterHelper.print(api);
    RouterHelper.importPermissions(api);

    return api;
  }

}