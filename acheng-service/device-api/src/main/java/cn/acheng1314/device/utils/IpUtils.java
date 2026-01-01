package cn.acheng1314.device.utils;

import javax.servlet.http.HttpServletRequest;

/**
 * 获取ip地址工具类
 */
public class IpUtils {
    /**
     * @return
     */
    public static String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");

        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip.trim().contains(",")) {
            String[] ips = ip.split(",");
            ip = ips[0];
        }
        return ip;
    }
}
