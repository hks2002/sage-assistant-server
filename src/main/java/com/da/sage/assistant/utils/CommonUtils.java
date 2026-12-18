/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 10:09:37                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-14 10:09:38                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.utils;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.URI;
import java.net.URISyntaxException;

import lombok.extern.log4j.Log4j2;

@Log4j2
public class CommonUtils {

  public static String normalizePath(String path) {
    try {
      URI uri = new URI(path);
      return uri.normalize().getPath();
    } catch (URISyntaxException e) {
      return null;
    }
  }

  /**
   * 获取服务器本机 IP（跳过 127.0.0.1 / 虚拟网卡）
   */
  public static String getServerIp() {
    try {
      InetAddress local = InetAddress.getLocalHost();
      if (!local.isLoopbackAddress()) {
        return local.getHostAddress();
      }
      // 兜底：遍历网卡找第一个非回环 IPv4
      java.util.Enumeration<NetworkInterface> nets = NetworkInterface.getNetworkInterfaces();
      while (nets.hasMoreElements()) {
        NetworkInterface ni = nets.nextElement();
        if (!ni.isUp() || ni.isLoopback() || ni.isVirtual())
          continue;
        java.util.Enumeration<InetAddress> addrs = ni.getInetAddresses();
        while (addrs.hasMoreElements()) {
          InetAddress addr = addrs.nextElement();
          if (!addr.isLoopbackAddress() && addr.getHostAddress().indexOf(':') < 0) {
            return addr.getHostAddress();
          }
        }
      }
    } catch (Exception e) {
      log.warn("getServerIp failed: {}", e.getMessage());
    }
    return "127.0.0.1";
  }

}
