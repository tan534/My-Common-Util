package com.unnoy.util.net;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.UnknownHostException;
import java.util.Enumeration;

/**
 * IP 地址工具类，提供本机IP获取、IP格式校验、IP与long互转等操作。
 *
 * <p>适用场景：获取服务部署IP、日志记录来源IP、IP白名单校验。
 */
public final class IPUtil {

    private IPUtil() {
    }

    /**
     * 获取本机内网 IPv4 地址。
     *
     * <p>应用场景：服务注册时上报本机IP、日志记录。
     * 遍历所有网络接口，返回第一个非回环、已启用的 IPv4 地址。
     *
     * @return 本机IP字符串，获取失败返回 "127.0.0.1"
     */
    public static String getLocalIp() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (ni.isLoopback() || !ni.isUp()) {
                    continue;
                }
                Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr instanceof Inet4Address) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (Exception e) {
            // fall through
        }
        return "127.0.0.1";
    }

    /**
     * 获取本机主机名。
     *
     * @return 主机名，获取失败返回 "localhost"
     */
    public static String getLocalHostName() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            return "localhost";
        }
    }

    /**
     * 判断IP是否属于内网地址。
     *
     * <p>应用场景：安全审计、区分内外网请求。
     * 内网范围包括 10.x.x.x、172.16.x.x-172.31.x.x、192.168.x.x、127.x.x.x。
     *
     * @param ip IP地址
     * @return true 表示内网IP
     */
    public static boolean isInternalIp(String ip) {
        if (!isValidIp(ip)) {
            return false;
        }
        long ipLong = ipToLong(ip);
        return (ipLong >= ipToLong("10.0.0.0") && ipLong <= ipToLong("10.255.255.255"))
                || (ipLong >= ipToLong("172.16.0.0") && ipLong <= ipToLong("172.31.255.255"))
                || (ipLong >= ipToLong("192.168.0.0") && ipLong <= ipToLong("192.168.255.255"))
                || (ipLong >= ipToLong("127.0.0.0") && ipLong <= ipToLong("127.255.255.255"));
    }

    /**
     * 校验字符串是否为合法的 IPv4 地址格式。
     *
     * <p>应用场景：用户输入的IP地址格式校验。
     */
    public static boolean isValidIp(String ip) {
        if (ip == null || ip.isEmpty()) {
            return false;
        }
        String[] parts = ip.split("\\.");
        if (parts.length != 4) {
            return false;
        }
        for (String part : parts) {
            try {
                int value = Integer.parseInt(part);
                if (value < 0 || value > 255) {
                    return false;
                }
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return true;
    }

    /**
     * 将 IPv4 地址转为 long 值。
     *
     * <p>应用场景：IP范围判断、IP排序。
     *
     * @param ip IP地址字符串
     * @return long表示，格式错误返回 0
     */
    public static long ipToLong(String ip) {
        if (!isValidIp(ip)) {
            return 0;
        }
        String[] parts = ip.split("\\.");
        return (Long.parseLong(parts[0]) << 24)
                + (Long.parseLong(parts[1]) << 16)
                + (Long.parseLong(parts[2]) << 8)
                + Long.parseLong(parts[3]);
    }

    /**
     * 将 long 值转回 IPv4 地址字符串。
     *
     * @param ipLong long值
     * @return IP地址字符串
     */
    public static String longToIp(long ipLong) {
        return ((ipLong >> 24) & 0xFF) + "."
                + ((ipLong >> 16) & 0xFF) + "."
                + ((ipLong >> 8) & 0xFF) + "."
                + (ipLong & 0xFF);
    }
}
