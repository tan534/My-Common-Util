package com.unnoy.util.io;

import java.io.*;

/**
 * 流操作工具类，提供 InputStream 与字节数组/字符串的互转、流复制、安全关闭等操作。
 *
 * <p>适用场景：
 * <ul>
 *   <li>将 HTTP 响应的输入流读为字符串</li>
 *   <li>将字符串转为输入流用于文件上传或测试</li>
 *   <li>安全关闭多个流，避免嵌套 try-catch</li>
 * </ul>
 */
public final class StreamUtil {

    private static final int DEFAULT_BUFFER_SIZE = 8192;

    private StreamUtil() {
    }

    // ==================== InputStream → 字节数组/字符串 ====================

    /**
     * 将输入流读为字节数组。
     *
     * <p>应用场景：读取上传文件的字节内容用于后续处理。
     *
     * @param is 输入流
     * @return 字节数组，失败返回 null
     */
    public static byte[] toByteArray(InputStream is) {
        if (is == null) {
            return null;
        }
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[DEFAULT_BUFFER_SIZE];
            int len;
            while ((len = is.read(buffer)) != -1) {
                baos.write(buffer, 0, len);
            }
            return baos.toByteArray();
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * 将输入流读为字符串（UTF-8）。
     *
     * <p>应用场景：读取 HTTP 响应体内容。
     */
    public static String toString(InputStream is) {
        return toString(is, "UTF-8");
    }

    /**
     * 将输入流按指定编码读为字符串。
     *
     * @param is      输入流
     * @param charset 字符编码，如 "UTF-8"、"GBK"
     * @return 字符串内容，失败返回 null
     */
    public static String toString(InputStream is, String charset) {
        byte[] data = toByteArray(is);
        if (data == null) {
            return null;
        }
        try {
            return new String(data, charset);
        } catch (UnsupportedEncodingException e) {
            return null;
        }
    }

    // ==================== 字节数组/字符串 → InputStream ====================

    /**
     * 将字符串转为输入流（UTF-8）。
     *
     * <p>应用场景：将内存中的字符串以流的形式传给需要 InputStream 的方法。
     */
    public static InputStream toInputStream(String str) {
        if (str == null) {
            return null;
        }
        try {
            return new ByteArrayInputStream(str.getBytes("UTF-8"));
        } catch (UnsupportedEncodingException e) {
            return new ByteArrayInputStream(str.getBytes());
        }
    }

    /**
     * 将字节数组转为输入流。
     */
    public static InputStream toInputStream(byte[] data) {
        if (data == null) {
            return null;
        }
        return new ByteArrayInputStream(data);
    }

    // ==================== 流复制 ====================

    /**
     * 将输入流内容复制到输出流。
     *
     * <p>应用场景：下载远程文件写入本地输出流。
     *
     * @param in  输入流
     * @param out 输出流
     */
    public static void copy(InputStream in, OutputStream out) throws IOException {
        if (in == null || out == null) {
            return;
        }
        byte[] buffer = new byte[DEFAULT_BUFFER_SIZE];
        int len;
        while ((len = in.read(buffer)) != -1) {
            out.write(buffer, 0, len);
        }
        out.flush();
    }

    // ==================== 安全关闭 ====================

    /**
     * 安全关闭多个 Closeable，忽略 null 和关闭异常。
     *
     * <p>应用场景：finally 块中统一关闭所有资源，一行代码代替多层嵌套 try-catch。
     *
     * <pre>
     * StreamUtil.closeQuietly(conn, stmt, rs);
     * </pre>
     *
     * @param closeables 可变参数，可传入任意数量的 Closeable
     */
    public static void closeQuietly(AutoCloseable... closeables) {
        if (closeables == null) {
            return;
        }
        for (AutoCloseable c : closeables) {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception ignored) {
                }
            }
        }
    }
}
