package com.da.sage.assistant.handler;

import java.util.Locale;

import io.vertx.core.Handler;
import io.vertx.core.Vertx;
import io.vertx.core.http.CookieSameSite;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.handler.SessionHandler;
import io.vertx.ext.web.sstore.LocalSessionStore;
import io.vertx.ext.web.sstore.SessionStore;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class MySessionHandler implements Handler<RoutingContext> {
  private final SessionStore sessionStore;
  private final SessionHandler delegate;
  private final JsonObject sessionConfig;

  private MySessionHandler(SessionStore sessionStore, SessionHandler delegate, JsonObject sessionConfig) {
    this.sessionStore = sessionStore;
    this.delegate = delegate;
    this.sessionConfig = sessionConfig;
  }

  /**
   * Create a session handler backed by a local in-memory session store. The
   * {@code session} node is read from the given application config, so callers do
   * not
   * have to extract it themselves.
   *
   * @param vertx     Vert.x instance used to create the session store
   * @param appConfig the whole application config, may be null
   * @return the configured session handler
   */
  public static MySessionHandler create(Vertx vertx, JsonObject appConfig) {
    JsonObject cfg = appConfig == null
        ? new JsonObject()
        : appConfig.getJsonObject("session", new JsonObject());

    String cookieName = cfg.getString("cookieName", SessionHandler.DEFAULT_SESSION_COOKIE_NAME);
    long timeout = cfg.getLong("sessionTimeout", SessionHandler.DEFAULT_SESSION_TIMEOUT);

    SessionStore sessionStore = LocalSessionStore.create(vertx);
    SessionHandler delegate = SessionHandler.create(sessionStore);
    delegate
        .setSessionTimeout(timeout)
        .setSessionCookieName(cookieName)
        .setSessionCookiePath(cfg.getString("cookiePath", "/"))
        .setCookieHttpOnlyFlag(cfg.getBoolean("cookieHttpOnly", true))
        .setCookieSecureFlag(cfg.getBoolean("cookieSecure", false));

    String sameSite = cfg.getString("cookieSameSite");
    if (sameSite != null && !sameSite.isBlank()) {
      try {
        delegate.setCookieSameSite(CookieSameSite.valueOf(sameSite.toUpperCase(Locale.ROOT)));
      } catch (IllegalArgumentException e) {
        log.warn("Invalid session.cookieSameSite [{}], ignored", sameSite);
      }
    }

    Long maxAge = cfg.getLong("cookieMaxAge");
    if (maxAge != null) {
      delegate.setCookieMaxAge(maxAge);
    }

    log.info("session handler created, timeout: {}ms, cookieName: {}, cookiePath: {}",
        timeout, cookieName, cfg.getString("cookiePath", "/"));

    return new MySessionHandler(sessionStore, delegate, cfg);
  }

  /**
   * @return the session store backing this handler, so that other components such
   *         as the heartbeat probe can read sessions without triggering a renewal
   */
  public SessionStore sessionStore() {
    return sessionStore;
  }

  /**
   * @return the {@code session} config node actually used by this handler
   */
  public JsonObject sessionConfig() {
    return sessionConfig;
  }

  @Override
  public void handle(RoutingContext ctx) {
    delegate.handle(ctx);
  }
}