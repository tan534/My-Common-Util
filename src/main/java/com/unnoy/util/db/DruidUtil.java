package com.unnoy.util.db;

import com.alibaba.druid.pool.DruidDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Druid 连接池工具类，封装 DruidDataSource 的创建和关闭。
 *
 * <p>适用场景：在需要数据库连接池管理的项目中使用，替代原始的 DriverManager。
 *
 * <p>注意：本类标记 druid 依赖为 optional，不使用数据库功能的项目不会因缺少 druid 而报错。
 *
 * <pre>
 * DataSource ds = DruidUtil.createDataSource("jdbc:mysql://localhost:3306/db", "root", "pass");
 * Connection conn = DruidUtil.getConnection(ds);
 * // ... do work
 * DruidUtil.close(ds);
 * </pre>
 */
public final class DruidUtil {

    private DruidUtil() {
    }

    // ==================== 默认配置值 ====================
    private static final int DEFAULT_INITIAL_SIZE = 5;
    private static final int DEFAULT_MAX_ACTIVE = 20;
    private static final int DEFAULT_MIN_IDLE = 5;
    private static final long DEFAULT_MAX_WAIT = 60000L;

    /**
     * 创建 Druid 数据源。
     *
     * <p>应用场景：应用启动时创建连接池，全局共用。
     *
     * @param url      数据库 URL
     * @param username 用户名
     * @param password 密码
     * @return DruidDataSource 实例
     */
    public static DataSource createDataSource(String url, String username, String password) {
        DruidDataSource ds = new DruidDataSource();
        ds.setUrl(url);
        ds.setUsername(username);
        ds.setPassword(password);
        ds.setInitialSize(DEFAULT_INITIAL_SIZE);
        ds.setMaxActive(DEFAULT_MAX_ACTIVE);
        ds.setMinIdle(DEFAULT_MIN_IDLE);
        ds.setMaxWait(DEFAULT_MAX_WAIT);
        // 连接校验
        ds.setTestWhileIdle(true);
        ds.setTestOnBorrow(false);
        ds.setTestOnReturn(false);
        ds.setValidationQuery("SELECT 1");
        return ds;
    }

    /**
     * 从 Properties 配置创建数据源。
     *
     * <p>应用场景：从配置文件读取数据库参数后创建连接池。
     *
     * <pre>
     * Properties props = new Properties();
     * props.setProperty("url", "jdbc:mysql://localhost:3306/db");
     * props.setProperty("username", "root");
     * props.setProperty("password", "pass");
     * DataSource ds = DruidUtil.createDataSource(props);
     * </pre>
     *
     * @param props 必须包含 url、username、password；
     *              可选 initialSize、maxActive、minIdle、maxWait
     */
    public static DataSource createDataSource(Properties props) {
        String url = props.getProperty("url");
        String username = props.getProperty("username");
        String password = props.getProperty("password");
        if (url == null) {
            throw new IllegalArgumentException("url is required");
        }
        DruidDataSource ds = new DruidDataSource();
        ds.setUrl(url);
        ds.setUsername(username);
        ds.setPassword(password);

        String initialSize = props.getProperty("initialSize");
        if (initialSize != null) {
            ds.setInitialSize(Integer.parseInt(initialSize));
        } else {
            ds.setInitialSize(DEFAULT_INITIAL_SIZE);
        }
        String maxActive = props.getProperty("maxActive");
        if (maxActive != null) {
            ds.setMaxActive(Integer.parseInt(maxActive));
        } else {
            ds.setMaxActive(DEFAULT_MAX_ACTIVE);
        }
        String minIdle = props.getProperty("minIdle");
        if (minIdle != null) {
            ds.setMinIdle(Integer.parseInt(minIdle));
        } else {
            ds.setMinIdle(DEFAULT_MIN_IDLE);
        }
        String maxWait = props.getProperty("maxWait");
        if (maxWait != null) {
            ds.setMaxWait(Long.parseLong(maxWait));
        } else {
            ds.setMaxWait(DEFAULT_MAX_WAIT);
        }

        ds.setTestWhileIdle(true);
        ds.setTestOnBorrow(false);
        ds.setTestOnReturn(false);
        ds.setValidationQuery("SELECT 1");
        return ds;
    }

    /**
     * 从数据源获取连接。
     */
    public static Connection getConnection(DataSource ds) throws SQLException {
        if (ds == null) {
            throw new SQLException("DataSource is null");
        }
        return ds.getConnection();
    }

    /**
     * 关闭数据源（释放连接池资源）。
     *
     * <p>应用场景：应用关闭时释放连接池。
     */
    public static void close(DataSource ds) {
        if (ds instanceof DruidDataSource) {
            ((DruidDataSource) ds).close();
        }
    }
}
