package com.unnoy.util.db;

import java.lang.reflect.Field;
import java.sql.*;
import java.util.*;

/**
 * 数据库操作工具类，封装 JDBC 的连接管理、事务控制、查询与更新操作。
 *
 * <p>适用场景：轻量级数据库操作，不需要引入 ORM 框架时的快速开发。
 *
 * <p>设计原则：
 * <ul>
 *   <li>所有方法需要调用方传入 Connection，由调用方控制连接生命周期</li>
 *   <li>查询结果列名下划线自动转驼峰（create_time → createTime）</li>
 *   <li>参数使用 PreparedStatement 占位符 "?"，传入 Object 数组</li>
 * </ul>
 */
public final class DbUtil {

    private DbUtil() {
    }

    // ==================== 获取连接 ====================

    /**
     * 获取数据库连接。
     *
     * <p>应用场景：获取原始 JDBC 连接用于后续操作。
     *
     * @param url      数据库 URL，如 jdbc:mysql://localhost:3306/db
     * @param user     用户名
     * @param password 密码
     * @return 数据库连接
     */
    public static Connection getConnection(String url, String user, String password) throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * 获取数据库连接（指定驱动类）。
     *
     * @param driverClass 驱动类名，如 "com.mysql.cj.jdbc.Driver"
     */
    public static Connection getConnection(String url, String user, String password, String driverClass)
            throws SQLException {
        try {
            Class.forName(driverClass);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver class not found: " + driverClass, e);
        }
        return DriverManager.getConnection(url, user, password);
    }

    // ==================== 关闭 ====================

    /** 关闭连接。 */
    public static void close(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }

    /**
     * 依次关闭 ResultSet、Statement、Connection。
     *
     * <p>应用场景：在 finally 块中一次性释放资源。
     */
    public static void close(ResultSet rs, Statement stmt, Connection conn) {
        close(rs);
        close(stmt);
        close(conn);
    }

    private static void close(AutoCloseable resource) {
        if (resource != null) {
            try {
                resource.close();
            } catch (Exception ignored) {
            }
        }
    }

    // ==================== 事务 ====================

    /**
     * 开启事务（关闭自动提交）。
     */
    public static void beginTransaction(Connection conn) throws SQLException {
        if (conn != null) {
            conn.setAutoCommit(false);
        }
    }

    /** 提交事务。 */
    public static void commit(Connection conn) throws SQLException {
        if (conn != null) {
            conn.commit();
            conn.setAutoCommit(true);
        }
    }

    /** 回滚事务。 */
    public static void rollback(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }

    // ==================== 查询 ====================

    /**
     * 执行查询，返回 List&lt;Map&lt;String, Object&gt;&gt;，列名作 key。
     *
     * <p>应用场景：快速查询数据库表，动态处理结果。
     *
     * <pre>
     * List&lt;Map&lt;String, Object&gt;&gt; list = DbUtil.query(conn,
     *         "SELECT * FROM users WHERE age &gt; ?", 18);
     * </pre>
     *
     * @param conn   数据库连接
     * @param sql    SQL 语句，用 ? 表示参数
     * @param params 参数值（与 ? 一一对应）
     * @return 查询结果列表
     */
    public static List<Map<String, Object>> query(Connection conn, String sql, Object... params)
            throws SQLException {
        List<Map<String, Object>> result = new ArrayList<>();
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            stmt = conn.prepareStatement(sql);
            setParams(stmt, params);
            rs = stmt.executeQuery();
            ResultSetMetaData meta = rs.getMetaData();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= meta.getColumnCount(); i++) {
                    String colName = underscoreToCamel(meta.getColumnLabel(i));
                    row.put(colName, rs.getObject(i));
                }
                result.add(row);
            }
        } finally {
            close(rs, stmt, null);
        }
        return result;
    }

    /**
     * 查询单行结果，不存在返回 null。
     */
    public static Map<String, Object> queryOne(Connection conn, String sql, Object... params)
            throws SQLException {
        List<Map<String, Object>> list = query(conn, sql, params);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 查询结果映射为 Bean 列表，列名下划线自动转驼峰匹配字段。
     *
     * <p>应用场景：将查询结果直接映射为 Java 对象列表。
     *
     * <pre>
     * List&lt;User&gt; users = DbUtil.queryBeans(conn, "SELECT * FROM users", User.class);
     * </pre>
     */
    public static <T> List<T> queryBeans(Connection conn, String sql, Class<T> clazz, Object... params)
            throws SQLException {
        List<Map<String, Object>> rows = query(conn, sql, params);
        List<T> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            result.add(mapToBean(row, clazz));
        }
        return result;
    }

    /**
     * 查询单个 Bean，不存在返回 null。
     */
    public static <T> T queryBean(Connection conn, String sql, Class<T> clazz, Object... params)
            throws SQLException {
        Map<String, Object> row = queryOne(conn, sql, params);
        return row != null ? mapToBean(row, clazz) : null;
    }

    /**
     * 执行 COUNT 查询返回总记录数。
     *
     * <pre>
     * long count = DbUtil.queryCount(conn, "SELECT COUNT(*) FROM users WHERE status = ?", 1);
     * </pre>
     */
    public static long queryCount(Connection conn, String sql, Object... params) throws SQLException {
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            stmt = conn.prepareStatement(sql);
            setParams(stmt, params);
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0;
        } finally {
            close(rs, stmt, null);
        }
    }

    // ==================== 更新 ====================

    /**
     * 执行 INSERT/UPDATE/DELETE 语句，返回影响行数。
     *
     * @param conn   数据库连接
     * @param sql    SQL 语句
     * @param params 参数值
     * @return 影响的行数
     */
    public static int execute(Connection conn, String sql, Object... params) throws SQLException {
        PreparedStatement stmt = null;
        try {
            stmt = conn.prepareStatement(sql);
            setParams(stmt, params);
            return stmt.executeUpdate();
        } finally {
            close(null, stmt, null);
        }
    }

    /**
     * 批量执行同一条 SQL（如批量插入）。
     *
     * <p>应用场景：批量插入数据，每批 500 条。
     *
     * @param paramsList 每行参数列表
     * @return 影响行数数组
     */
    public static int[] batchExecute(Connection conn, String sql, List<Object[]> paramsList)
            throws SQLException {
        PreparedStatement stmt = null;
        try {
            stmt = conn.prepareStatement(sql);
            for (Object[] params : paramsList) {
                setParams(stmt, params);
                stmt.addBatch();
            }
            return stmt.executeBatch();
        } finally {
            close(null, stmt, null);
        }
    }

    /**
     * 执行 INSERT 并返回自增主键值。
     *
     * <p>应用场景：插入数据后立即获取生成的 ID。
     *
     * @return 自增主键值，获取失败返回 -1
     */
    public static long insertAndReturnKey(Connection conn, String sql, Object... params) throws SQLException {
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            setParams(stmt, params);
            stmt.executeUpdate();
            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getLong(1);
            }
            return -1;
        } finally {
            close(rs, stmt, null);
        }
    }

    // ==================== 内部方法 ====================

    private static void setParams(PreparedStatement stmt, Object... params) throws SQLException {
        if (params != null) {
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
        }
    }

    /**
     * 下划线转驼峰：user_name → userName
     */
    static String underscoreToCamel(String name) {
        if (name == null || !name.contains("_")) {
            return name;
        }
        StringBuilder sb = new StringBuilder();
        boolean upperNext = false;
        for (char c : name.toCharArray()) {
            if (c == '_') {
                upperNext = true;
            } else if (upperNext) {
                sb.append(Character.toUpperCase(c));
                upperNext = false;
            } else {
                sb.append(Character.toLowerCase(c));
            }
        }
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    private static <T> T mapToBean(Map<String, Object> map, Class<T> clazz) {
        try {
            T bean = clazz.newInstance();
            for (Field field : clazz.getDeclaredFields()) {
                Object value = map.get(field.getName());
                if (value != null) {
                    field.setAccessible(true);
                    // 简单类型转换
                    if (field.getType() == Long.class || field.getType() == long.class) {
                        value = ((Number) value).longValue();
                    } else if (field.getType() == Integer.class || field.getType() == int.class) {
                        value = ((Number) value).intValue();
                    } else if (field.getType() == Double.class || field.getType() == double.class) {
                        value = ((Number) value).doubleValue();
                    }
                    field.set(bean, value);
                }
            }
            return bean;
        } catch (Exception e) {
            return null;
        }
    }
}
