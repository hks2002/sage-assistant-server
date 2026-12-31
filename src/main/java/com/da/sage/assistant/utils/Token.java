package com.da.sage.assistant.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

import io.vertx.core.http.HttpHeaders;
import io.vertx.core.http.HttpMethod;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.Session;

/**
 * Token based request authentication.
 * <p>
 * Two kinds of tokens are supported:
 * <ul>
 * <li>session token: a random value created at login and kept inside the
 * Session, so its lifetime is exactly the Session lifetime, and it is
 * invalidated as soon as the Session is destroyed or expires;</li>
 * <li>api token: issued for a given user with its own (usually long) expiry and
 * stored in the database, see {@code api_token} table and
 * {@code ApiTokenService}, e.g. for system integration which never logs in.
 * Its lifetime is independent of any Session.</li>
 * </ul>
 * The token is carried by the standard {@code Authorization} header, normally
 * as
 * {@code Bearer <token>}; {@code Basic <token>} is accepted as well, and a
 * {@code GET} request may pass it as the {@code token} query parameter, see
 * {@link #fromRequest(RoutingContext)}. Login uses the same header with
 * {@code Basic base64(user:pass)}, so the scheme tells credentials and token
 * apart.
 */
public final class Token {

  public static final String SESSION_KEY = "__token";

  public static final String BASIC_PREFIX = "Basic ";
  public static final String BEARER_PREFIX = "Bearer ";
  public static final String QUERY_PARAM = "token";
  private static final int TOKEN_BYTES = 32;
  private static final String SHA_256 = "SHA-256";

  private static final SecureRandom RANDOM = new SecureRandom();
  private static final HexFormat HEX = HexFormat.of();

  private Token() {
  }

  /**
   * @return a new 256 bit random token, URL safe encoded
   */
  public static String newToken() {
    byte[] bytes = new byte[TOKEN_BYTES];
    RANDOM.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }

  /**
   * Digest of a token. The database only keeps this digest, so a leaked
   * {@code api_token} table cannot be replayed as valid credentials.
   *
   * @param token token value in clear text
   * @return lower case hex encoded SHA-256 digest
   */
  public static String sha256Hex(String token) {
    try {
      MessageDigest digest = MessageDigest.getInstance(SHA_256);
      return HEX.formatHex(digest.digest(token.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException(SHA_256 + " not available", e);
    }
  }

  /**
   * Get the token bound to the given session, creating and storing it in the
   * Session on first call (login), so the token can be handed back to the client
   * again, e.g. after a page reload.
   *
   * @param session current session, may be null
   * @return the session bound token, or null when there is no session
   */
  public static String fromSession(Session session) {
    if (session == null) {
      return null;
    }

    Object stored = session.get(SESSION_KEY);
    if (stored instanceof String token && !token.isEmpty()) {
      return token;
    }

    String token = newToken();
    session.put(SESSION_KEY, token);
    return token;
  }

  /**
   * Check whether the presented token is the token bound to the given session.
   *
   * @param session current session, may be null
   * @param token   token presented by the client, may be null
   * @return true when the token belongs to this session
   */
  public static boolean matchesSession(Session session, String token) {
    if (session == null || token == null) {
      return false;
    }

    Object stored = session.get(SESSION_KEY);
    if (!(stored instanceof String storedToken) || storedToken.isEmpty()) {
      return false;
    }

    return MessageDigest.isEqual(
        storedToken.getBytes(StandardCharsets.UTF_8),
        token.getBytes(StandardCharsets.UTF_8));
  }

  /**
   * Read the token presented by the client from the {@code Authorization} header,
   * accepting both {@code Bearer <token>} and {@code Basic <token>}.
   * <p>
   * {@code Bearer} is the normal carrier; {@code Basic} is accepted so a simple
   * HTTP client which can only set Basic credentials can still pass a token. The
   * value is used verbatim, it is not base64 decoded: at login {@code Basic}
   * carries {@code base64(user:pass)} and that path never reaches this method.
   * <p>
   * A {@code GET} request may carry the token as the {@code token} query
   * parameter instead, for clients which cannot set a header, e.g. a browser
   * opening a download or preview link directly. The header always wins when
   * both are present.
   *
   * @param ctx Vert.x routing context
   * @return the token, or null when the request carries no recognizable scheme
   */
  public static String fromRequest(RoutingContext ctx) {
    String token = fromHeader(ctx);

    // only GET falls back to the query string: the token in a URL may be logged
    // or kept in history, so it must not be the way a mutating request passes it
    if (token == null && ctx.request().method() == HttpMethod.GET) {
      token = ctx.request().getParam(QUERY_PARAM);
    }

    if (token == null) {
      return null;
    }

    token = token.trim();
    return token.isEmpty() ? null : token;
  }

  private static String fromHeader(RoutingContext ctx) {
    String authorization = ctx.request().getHeader(HttpHeaders.AUTHORIZATION);
    if (authorization == null) {
      return null;
    }

    authorization = authorization.trim();

    if (authorization.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
      return authorization.substring(BEARER_PREFIX.length()).trim();
    }

    if (authorization.regionMatches(true, 0, BASIC_PREFIX, 0, BASIC_PREFIX.length())) {
      return authorization.substring(BASIC_PREFIX.length()).trim();
    }

    return null;
  }
}