/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-30 16:20:00                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-30 16:20:00                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.handler;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.da.sage.assistant.serviceStatic.RESPONSE;

import io.vertx.core.Vertx;
import io.vertx.core.http.Cookie;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.Session;
import io.vertx.ext.web.handler.SessionHandler;
import io.vertx.ext.web.sstore.SessionStore;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class HeartBeatHandler {
  private static final int HEARTBEATS_PER_TIMEOUT = 10;
  private static final long MIN_HEARTBEAT_INTERVAL = 10000;

  private final SessionStore sessionStore;
  private final String sessionCookieName;
  private final long sessionTimeout;
  private final long heartbeatTimeout;
  private final long heartbeatInterval;

  /**
   * Last heartbeat timestamp per session; heartbeats never write to the Session,
   * so it lives in memory
   */
  private final Map<String, Long> lastHeartbeats = new ConcurrentHashMap<>();

  public HeartBeatHandler(SessionStore sessionStore, JsonObject sessionConfig) {
    this.sessionStore = sessionStore;
    this.sessionCookieName = sessionConfig.getString("cookieName", SessionHandler.DEFAULT_SESSION_COOKIE_NAME);
    this.sessionTimeout = sessionConfig.getLong("sessionTimeout", SessionHandler.DEFAULT_SESSION_TIMEOUT);

    // the presence timeout must be shorter than the idle timeout, otherwise the
    // idle check always fires first and the heartbeat check never detects a
    // vanished client, clamp it so a misconfiguration cannot silently disable it
    long configuredHeartbeatTimeout = sessionConfig.getLong("heartbeatTimeout", this.sessionTimeout);
    this.heartbeatTimeout = Math.min(configuredHeartbeatTimeout, this.sessionTimeout);
    if (this.heartbeatTimeout != configuredHeartbeatTimeout) {
      log.warn("heartbeatTimeout {}ms exceeds sessionTimeout {}ms, clamped",
          configuredHeartbeatTimeout, this.sessionTimeout);
    }

    // the probe interval is a server decision, the client only repeats what it is
    // told, so both sides can never drift apart
    this.heartbeatInterval = Math.max(MIN_HEARTBEAT_INTERVAL, this.heartbeatTimeout / HEARTBEATS_PER_TIMEOUT);
  }

  // must be registered before the SessionHandler, a probe never renews the
  // session
  public void heartbeat(RoutingContext ctx) {
    Cookie cookie = ctx.request().getCookie(sessionCookieName);
    String sessionId = cookie == null ? null : cookie.getValue();

    if (sessionId == null) {
      heartbeatResult(ctx, "SESSION_NOT_FOUND", null);
      return;
    }

    sessionStore.get(sessionId).onComplete(ar -> {
      Session session = ar.succeeded() ? ar.result() : null;

      if (session == null || session.isDestroyed()) {
        lastHeartbeats.remove(sessionId);
        heartbeatResult(ctx, "SESSION_NOT_FOUND", null);
        return;
      }

      long now = System.currentTimeMillis();
      long timeout = session.timeout() > 0 ? session.timeout() : sessionTimeout;
      Long lastHeartbeatAt = lastHeartbeats.get(sessionId);
      long previous = lastHeartbeatAt == null ? session.lastAccessed() : lastHeartbeatAt;
      long gap = now - previous;

      if (gap > heartbeatTimeout) {
        log.warn("heartbeat timeout, session: {}, gap: {}ms > {}ms", sessionId, gap, heartbeatTimeout);
        deleteSession(sessionId);
        heartbeatResult(ctx, "SESSION_HEARTBEAT_TIMEOUT", new JsonObject()
            .put("heartbeatGap", gap)
            .put("heartbeatTimeout", heartbeatTimeout));
        return;
      }

      long expiresIn = session.lastAccessed() + timeout - now;
      if (expiresIn <= 0) {
        log.warn("session expired, session: {}", sessionId);
        deleteSession(sessionId);
        heartbeatResult(ctx, "SESSION_EXPIRED", new JsonObject()
            .put("lastAccessed", session.lastAccessed())
            .put("timeout", timeout)
            .put("expiresIn", 0));
        return;
      }

      lastHeartbeats.put(sessionId, now);

      heartbeatResult(ctx, "ALIVE", new JsonObject()
          .put("lastAccessed", session.lastAccessed())
          .put("lastHeartbeatAt", now)
          .put("heartbeatGap", gap)
          .put("heartbeatTimeout", heartbeatTimeout)
          .put("heartbeatInterval", heartbeatInterval)
          .put("timeout", timeout)
          .put("expiresIn", expiresIn));
    });
  }

  // always 200, the session state is told by data.sessionAlive and data.status
  private void heartbeatResult(RoutingContext ctx, String status, JsonObject detail) {
    JsonObject data = new JsonObject()
        .put("sessionAlive", "ALIVE".equals(status))
        .put("status", status)
        .put("serverTime", System.currentTimeMillis());

    if (detail != null) {
      data.mergeIn(detail);
    }

    RESPONSE.success(ctx, data);
  }

  // only drops heartbeat records whose session is gone from the SessionStore, so
  // the map does not grow forever while gap detection of alive sessions keeps
  // working
  public void startCleanup(Vertx vertx) {
    long period = Math.max(sessionTimeout, heartbeatTimeout);

    vertx.setPeriodic(period, timerId -> {
      long now = System.currentTimeMillis();
      lastHeartbeats.forEach((sessionId, at) -> {
        if (now - at > period) {
          sessionStore.get(sessionId).onComplete(ar -> {
            if (!ar.succeeded() || ar.result() == null) {
              lastHeartbeats.remove(sessionId);
            }
          });
        }
      });
    });
  }

  private void deleteSession(String sessionId) {
    lastHeartbeats.remove(sessionId);
    sessionStore.delete(sessionId)
        .onFailure(err -> log.warn("failed to delete expired session: {}", sessionId, err));
  }
}