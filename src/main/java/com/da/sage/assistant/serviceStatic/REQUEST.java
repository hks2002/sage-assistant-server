/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 10:10:25                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-14 10:10:25                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.serviceStatic;

import java.nio.charset.StandardCharsets;

import com.da.sage.assistant.utils.Token;

import io.vertx.core.http.HttpHeaders;
import io.vertx.core.http.HttpServerRequest;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.auth.User;
import io.vertx.ext.auth.authentication.UsernamePasswordCredentials;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.impl.Utils;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class REQUEST {

  private static final String[] IP_HEADERS = {
      "X-Forwarded-For",
      "Proxy-Client-IP",
      "WL-Proxy-Client-IP",
      "X-Real-IP",
      "HTTP_CLIENT_IP",
      "HTTP_X_FORWARDED_FOR"
  };

  public static String getTrueRemoteIp(RoutingContext ctx) {
    HttpServerRequest request = ctx.request();

    for (String header : IP_HEADERS) {
      String ip = request.getHeader(header);
      if (ip != null && ip.length() > 0) {
        if ("X-Forwarded-For".equalsIgnoreCase(header) && ip.contains(",")) {
          ip = ip.split(",")[0].trim();
        }
        return ip.trim();
      }
    }

    return request.connection().remoteAddress(true).hostAddress();
  }

  /**
   * Read {@code Basic} credentials from the {@code Authorization} header. The
   * scheme is checked first, so a {@code Bearer} token is never decoded as
   * credentials by mistake.
   *
   * @param ctx Vert.x routing context
   * @return the credentials, or null when the request does not carry a valid
   *         Basic header
   */
  public static UsernamePasswordCredentials getCredentials(RoutingContext ctx) {
    String authorization = ctx.request().getHeader(HttpHeaders.AUTHORIZATION);
    if (authorization == null) {
      return null;
    }

    authorization = authorization.trim();
    if (!authorization.regionMatches(true, 0, Token.BASIC_PREFIX, 0, Token.BASIC_PREFIX.length())) {
      return null;
    }

    String decoded;
    try {
      decoded = new String(
          Utils.base64Decode(authorization.substring(Token.BASIC_PREFIX.length()).trim()),
          StandardCharsets.UTF_8);
    } catch (RuntimeException e) {
      log.debug("invalid Basic credentials: {}", e.getMessage());
      return null;
    }

    String userName;
    String password;
    int colonIdx = decoded.indexOf(":");
    if (colonIdx != -1) {
      userName = decoded.substring(0, colonIdx);
      password = decoded.substring(colonIdx + 1);
    } else {
      userName = decoded;
      password = null;
    }

    return new UsernamePasswordCredentials(userName, password);
  }

  public static String getLoginName(RoutingContext ctx) {
    User user = ctx.user();
    String loginName = user == null ? null : user.principal().getString("login_name");
    return loginName;
  }

  public static Integer getUserId(RoutingContext ctx) {
    User user = ctx.user();
    Integer id = user == null ? -1 : user.principal().getInteger("id");
    return id;
  }

  public static JsonObject getQueryJson(RoutingContext ctx) {
    JsonObject json = new JsonObject();
    ctx.queryParams().forEach(entry -> json.put(entry.getKey(), entry.getValue()));
    return json;
  }

  public static boolean isFileUpload(RoutingContext ctx) {
    String contentType = ctx.request().getHeader("Content-Type");

    if (contentType == null || !contentType.startsWith("multipart/form-data")) {
      return false;
    }
    return true;
  }
}