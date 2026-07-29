package com.unnoy.util.json;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * JSON 处理工具类，基于 fastjson2，提供对象与JSON字符串互转、JSON取值、Map/Bean互转等操作。
 *
 * <p>适用场景：
 * <ul>
 *   <li>REST API 请求/响应中的 JSON 序列化与反序列化</li>
 *   <li>配置文件（.json）的读取与解析</li>
 *   <li>日志中 JSON 数据的格式化输出</li>
 * </ul>
 *
 * <p>设计原则：
 * <ul>
 *   <li>所有取值方法内部捕获异常返回安全默认值，不抛异常</li>
 *   <li>不直接暴露 fastjson2 的类型，后续切换 JSON 库只需修改本类</li>
 * </ul>
 */
public final class JsonUtil {

    private JsonUtil() {
    }

    // ==================== 对象 → JSON字符串 ====================

    /**
     * 将 Java 对象序列化为 JSON 字符串。
     *
     * <p>应用场景：构造 API 请求体、将对象存储到数据库 JSON 字段。
     *
     * @param obj Java 对象
     * @return JSON 字符串，obj 为 null 时返回 null
     */
    public static String toJson(Object obj) {
        if (obj == null) {
            return null;
        }
        return JSON.toJSONString(obj);
    }

    /**
     * 将 Java 对象序列化为格式化的 JSON 字符串（带缩进）。
     *
     * <p>应用场景：调试时查看 JSON 结构、日志输出。
     */
    public static String toPrettyJson(Object obj) {
        if (obj == null) {
            return null;
        }
        return JSON.toJSONString(obj, com.alibaba.fastjson2.JSONWriter.Feature.PrettyFormat);
    }

    // ==================== JSON字符串 → 对象 ====================

    /**
     * 将 JSON 字符串反序列化为 Java 对象。
     *
     * <p>应用场景：解析 API 响应、读取 JSON 配置文件。
     *
     * @param json  JSON 字符串
     * @param clazz 目标类型
     * @return 反序列化对象，失败返回 null
     */
    public static <T> T toBean(String json, Class<T> clazz) {
        if (json == null || clazz == null) {
            return null;
        }
        try {
            return JSON.parseObject(json, clazz);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 将 JSON 数组字符串反序列化为对象列表。
     *
     * <p>应用场景：解析返回数组的 API。
     *
     * @param json  JSON 数组字符串
     * @param clazz 列表元素类型
     * @return 对象列表，失败返回空列表
     */
    public static <T> List<T> toList(String json, Class<T> clazz) {
        if (json == null || clazz == null) {
            return new ArrayList<>();
        }
        try {
            return JSON.parseArray(json, clazz);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    // ==================== JSON ↔ Map/List ====================

    /**
     * 将 JSON 字符串转为 Map。
     *
     * <p>应用场景：处理不确定结构的 JSON 数据、动态读取配置项。
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> toMap(String json) {
        if (json == null) {
            return null;
        }
        try {
            return JSON.parseObject(json, Map.class);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 将 JSON 数组字符串转为 Object 列表。
     */
    @SuppressWarnings("unchecked")
    public static List<Object> toList(String json) {
        if (json == null) {
            return new ArrayList<>();
        }
        try {
            return JSON.parseObject(json, List.class);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    // ==================== JSON 取值（安全返回默认值） ====================

    /**
     * 从 JSON 字符串中获取指定 key 的字符串值。
     *
     * <p>应用场景：快速取 JSON 中某个字段，不关心类型转换异常。
     *
     * @param json JSON 字符串
     * @param key  字段名
     * @return 字段值，失败返回 ""
     */
    public static String getString(String json, String key) {
        try {
            JSONObject obj = JSON.parseObject(json);
            String value = obj.getString(key);
            return value != null ? value : "";
        } catch (Exception e) {
            return "";
        }
    }

    /** 从 JSON 字符串中获取 int 值，失败返回 0。 */
    public static int getInt(String json, String key) {
        try {
            return JSON.parseObject(json).getIntValue(key);
        } catch (Exception e) {
            return 0;
        }
    }

    /** 从 JSON 字符串中获取 long 值，失败返回 0L。 */
    public static long getLong(String json, String key) {
        try {
            return JSON.parseObject(json).getLongValue(key);
        } catch (Exception e) {
            return 0L;
        }
    }

    /** 从 JSON 字符串中获取 double 值，失败返回 0.0。 */
    public static double getDouble(String json, String key) {
        try {
            return JSON.parseObject(json).getDoubleValue(key);
        } catch (Exception e) {
            return 0.0;
        }
    }

    /** 从 JSON 字符串中获取 boolean 值，失败返回 false。 */
    public static boolean getBoolean(String json, String key) {
        try {
            return JSON.parseObject(json).getBooleanValue(key);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 从 JSON 字符串中获取嵌套对象。
     *
     * <p>应用场景：取 JSON 中嵌套的复杂对象，如 "user.address" JsonPath。
     *
     * @param json  JSON 字符串
     * @param key   字段名或 JsonPath
     * @param clazz 目标类型
     * @return 嵌套对象，失败返回 null
     */
    public static <T> T getObject(String json, String key, Class<T> clazz) {
        if (json == null || key == null || clazz == null) {
            return null;
        }
        try {
            JSONObject obj = JSON.parseObject(json);
            return obj.getObject(key, clazz);
        } catch (Exception e) {
            return null;
        }
    }

    // ==================== Map ↔ Bean ====================

    /**
     * 将 Map 转为 Java Bean。
     *
     * <p>应用场景：将数据库查询结果的 Map 映射到领域对象。
     */
    public static <T> T mapToBean(Map<String, Object> map, Class<T> clazz) {
        if (map == null || clazz == null) {
            return null;
        }
        try {
            return JSON.parseObject(JSON.toJSONString(map), clazz);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 将 Java Bean 转为 Map。
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> beanToMap(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            return JSON.parseObject(JSON.toJSONString(obj), Map.class);
        } catch (Exception e) {
            return null;
        }
    }

    // ==================== 判断 ====================

    /**
     * 判断字符串是否为合法的 JSON。
     *
     * <p>应用场景：接收第三方回调时校验 body 是否为 JSON 格式。
     */
    public static boolean isValidJson(String str) {
        if (str == null || str.trim().isEmpty()) {
            return false;
        }
        try {
            JSON.parse(str);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 判断字符串是否为 JSON 数组格式。
     */
    public static boolean isJsonArray(String str) {
        try {
            JSON.parse(str);
            return str.trim().startsWith("[");
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 判断字符串是否为 JSON 对象格式。
     */
    public static boolean isJsonObject(String str) {
        try {
            JSON.parse(str);
            return str.trim().startsWith("{");
        } catch (Exception e) {
            return false;
        }
    }
}
