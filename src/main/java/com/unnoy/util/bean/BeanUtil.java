package com.unnoy.util.bean;

import org.apache.commons.lang3.reflect.FieldUtils;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Java Bean 属性工具类，提供对象属性拷贝、Map 与 Bean 互转、单个属性读写等操作。
 *
 * <p>适用场景：
 * <ul>
 *   <li>DTO 与 Entity 之间的属性拷贝</li>
 *   <li>将数据库查询的 Map 映射到领域对象</li>
 *   <li>动态设置或获取 Bean 属性值</li>
 * </ul>
 *
 * <p>依赖 commons-lang3 的反射工具。
 */
public final class BeanUtil {

    private BeanUtil() {
    }

    /**
     * 将源对象的属性拷贝到目标对象（浅拷贝）。
     *
     * <p>应用场景：将前端传来的 DTO 复制到数据库 Entity 中。
     * 只复制同名的、类型兼容的属性，源对象为 null 的属性不覆盖目标对象。
     *
     * <pre>
     * UserDto dto = ...;
     * UserEntity entity = new UserEntity();
     * BeanUtil.copyProperties(dto, entity);
     * </pre>
     *
     * @param source 源对象
     * @param target 目标对象
     */
    public static void copyProperties(Object source, Object target) {
        if (source == null || target == null) {
            return;
        }
        Field[] sourceFields = FieldUtils.getAllFields(source.getClass());
        for (Field sf : sourceFields) {
            try {
                sf.setAccessible(true);
                Object value = sf.get(source);
                if (value == null) {
                    continue; // 跳过 null 值，保留目标对象中的原有值
                }
                Field tf = FieldUtils.getField(target.getClass(), sf.getName(), true);
                if (tf != null && tf.getType().isAssignableFrom(sf.getType())) {
                    tf.setAccessible(true);
                    tf.set(target, value);
                }
            } catch (Exception ignored) {
            }
        }
    }

    /**
     * 拷贝属性并返回一个新的目标对象。
     *
     * <pre>
     * UserDto dto = BeanUtil.copyProperties(entity, UserDto.class);
     * </pre>
     *
     * @param source      源对象
     * @param targetClass 目标类型（必须有无参构造）
     * @return 新创建的目标对象
     */
    public static <T> T copyProperties(Object source, Class<T> targetClass) {
        if (source == null || targetClass == null) {
            return null;
        }
        try {
            T target = targetClass.newInstance();
            copyProperties(source, target);
            return target;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 将 Bean 转为 Map，属性名作 key，属性值作 value。
     *
     * <p>应用场景：将对象转为 Map 后存入 Redis Hash。
     */
    public static Map<String, Object> toMap(Object bean) {
        Map<String, Object> map = new HashMap<>();
        if (bean == null) {
            return map;
        }
        Field[] fields = FieldUtils.getAllFields(bean.getClass());
        for (Field f : fields) {
            try {
                f.setAccessible(true);
                map.put(f.getName(), f.get(bean));
            } catch (Exception ignored) {
            }
        }
        return map;
    }

    /**
     * 将 Map 转为 Bean，key 与属性名一一对应。
     *
     * <p>应用场景：将 Redis Hash 数据还原为对象。
     *
     * @param map   属性映射
     * @param clazz 目标类型
     * @return Bean 实例
     */
    public static <T> T toBean(Map<String, Object> map, Class<T> clazz) {
        if (map == null || clazz == null) {
            return null;
        }
        try {
            T bean = clazz.newInstance();
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                setProperty(bean, entry.getKey(), entry.getValue());
            }
            return bean;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 动态设置 Bean 的单个属性值。
     *
     * <p>应用场景：反射设置字段，如根据配置动态注入参数。
     *
     * @param bean      目标对象
     * @param fieldName 属性名
     * @param value     属性值
     */
    public static void setProperty(Object bean, String fieldName, Object value) {
        if (bean == null || fieldName == null) {
            return;
        }
        try {
            Field field = FieldUtils.getField(bean.getClass(), fieldName, true);
            if (field != null) {
                field.setAccessible(true);
                field.set(bean, value);
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * 动态获取 Bean 的单个属性值。
     *
     * <p>应用场景：反射读取字段，如提取多个不同类型对象中的同名属性。
     *
     * @param bean      目标对象
     * @param fieldName 属性名
     * @return 属性值，获取失败返回 null
     */
    public static Object getProperty(Object bean, String fieldName) {
        if (bean == null || fieldName == null) {
            return null;
        }
        try {
            Field field = FieldUtils.getField(bean.getClass(), fieldName, true);
            if (field != null) {
                field.setAccessible(true);
                return field.get(bean);
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
