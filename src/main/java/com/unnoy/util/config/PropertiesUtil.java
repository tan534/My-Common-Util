package com.unnoy.util.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * .properties 配置文件读取工具类，提供从 classpath 加载配置、读取字符串/整数/布尔值的方法。
 *
 * <p>适用场景：读取 JDBC 配置、应用参数、开关项等。
 *
 * <p>使用示例：
 * <pre>
 * Properties props = PropertiesUtil.load("config/app.properties");
 * String dbUrl = PropertiesUtil.getString(props, "db.url", "localhost");
 * int maxPool = PropertiesUtil.getInt(props, "db.maxPool", 10);
 * boolean debug = PropertiesUtil.getBoolean(props, "app.debug", false);
 * </pre>
 */
public final class PropertiesUtil {

    private PropertiesUtil() {
    }

    /**
     * 从 classpath 加载 .properties 文件。
     *
     * <p>应用场景：在应用初始化时读取配置文件。
     *
     * @param filePath classpath 相对路径，如 "config/db.properties"
     * @return Properties 对象，加载失败返回空的 Properties
     */
    public static Properties load(String filePath) {
        Properties props = new Properties();
        if (filePath == null) {
            return props;
        }
        try (InputStream is = PropertiesUtil.class.getClassLoader().getResourceAsStream(filePath)) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException ignored) {
        }
        return props;
    }

    /**
     * 读取字符串配置项。
     *
     * @param props        Properties 对象
     * @param key          配置键
     * @param defaultValue 默认值
     * @return 配置值
     */
    public static String getString(Properties props, String key, String defaultValue) {
        if (props == null || key == null) {
            return defaultValue;
        }
        return props.getProperty(key, defaultValue);
    }

    /**
     * 读取整数配置项。
     *
     * <p>应用场景：读取连接池大小、线程数等数值配置。
     */
    public static int getInt(Properties props, String key, int defaultValue) {
        if (props == null || key == null) {
            return defaultValue;
        }
        String value = props.getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * 读取布尔配置项。
     *
     * <p>应用场景：读取功能开关配置。
     * "true"（忽略大小写）或 "1" 返回 true。
     *
     * @return 配置值，无法解析返回 defaultValue
     */
    public static boolean getBoolean(Properties props, String key, boolean defaultValue) {
        if (props == null || key == null) {
            return defaultValue;
        }
        String value = props.getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        String lower = value.trim().toLowerCase();
        if ("true".equals(lower) || "1".equals(lower)) {
            return true;
        }
        if ("false".equals(lower) || "0".equals(lower)) {
            return false;
        }
        return defaultValue;
    }
}
