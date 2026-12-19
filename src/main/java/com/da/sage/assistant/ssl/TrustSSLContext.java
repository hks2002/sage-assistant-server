/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 10:09:46                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-14 10:09:47                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.ssl;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;

public class TrustSSLContext {
  public static SSLContext getTrustSSLContext() {
    try {
      TrustManager[] trustManagers = { new MyTrustManager() };
      SSLContext sc = SSLContext.getInstance("TLS");
      sc.init(null, trustManagers, new java.security.SecureRandom());
      return sc;
    } catch (Exception e) {
      throw new RuntimeException("Failed to create SSLContext", e);
    }
  }
}
