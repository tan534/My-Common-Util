package com.unnoy.util.collection;

import java.util.*;

/**
 * 集合操作工具类，提供判空、交集/并集/差集、分块/分页、排序等常用集合操作。
 *
 * <p>适用场景：日常开发中对 List/Map 的便捷操作。
 *
 * <p>设计原则：所有方法对 null 安全，传 null 视为空集合处理。
 */
public final class CollectionUtil {

    private CollectionUtil() {
    }

    // ==================== 判空 ====================

    /** 判断集合是否为 null 或空 */
    public static boolean isEmpty(Collection<?> coll) {
        return coll == null || coll.isEmpty();
    }

    /** 判断集合是否非 null 且非空 */
    public static boolean isNotEmpty(Collection<?> coll) {
        return !isEmpty(coll);
    }

    /** 判断 Map 是否为 null 或空 */
    public static boolean isEmpty(Map<?, ?> map) {
        return map == null || map.isEmpty();
    }

    /** 判断 Map 是否非 null 且非空 */
    public static boolean isNotEmpty(Map<?, ?> map) {
        return !isEmpty(map);
    }

    // ==================== 集合运算 ====================

    /**
     * 求两个集合的交集。
     *
     * <p>应用场景：找出两个用户组重叠的成员。
     */
    public static <T> List<T> intersection(List<T> a, List<T> b) {
        if (isEmpty(a) || isEmpty(b)) {
            return new ArrayList<>();
        }
        Set<T> set = new HashSet<>(a);
        List<T> result = new ArrayList<>();
        for (T item : b) {
            if (set.contains(item)) {
                result.add(item);
                set.remove(item); // 避免重复项
            }
        }
        return result;
    }

    /**
     * 求两个集合的并集（去重）。
     */
    public static <T> List<T> union(List<T> a, List<T> b) {
        Set<T> set = new LinkedHashSet<>();
        if (isNotEmpty(a)) set.addAll(a);
        if (isNotEmpty(b)) set.addAll(b);
        return new ArrayList<>(set);
    }

    /**
     * 求差集（a - b），返回在 a 中但不在 b 中的元素。
     *
     * <p>应用场景：找出已删除的ID列表（全量 - 当前有效）。
     */
    public static <T> List<T> subtract(List<T> a, List<T> b) {
        if (isEmpty(a)) {
            return new ArrayList<>();
        }
        Set<T> bSet = new HashSet<>();
        if (isNotEmpty(b)) {
            bSet.addAll(b);
        }
        List<T> result = new ArrayList<>();
        for (T item : a) {
            if (!bSet.contains(item)) {
                result.add(item);
            }
        }
        return result;
    }

    // ==================== 分块/分页 ====================

    /**
     * 将大列表分成若干小列表，每块指定大小。
     *
     * <p>应用场景：批量插入数据库时，每500条一批。
     *
     * @param list 源列表
     * @param size 每块大小
     * @return 分块后的列表
     */
    public static <T> List<List<T>> partition(List<T> list, int size) {
        if (isEmpty(list) || size <= 0) {
            return new ArrayList<>();
        }
        List<List<T>> result = new ArrayList<>();
        for (int i = 0; i < list.size(); i += size) {
            int end = Math.min(i + size, list.size());
            result.add(new ArrayList<>(list.subList(i, end)));
        }
        return result;
    }

    /**
     * 对列表进行分页，返回指定页码的数据。
     *
     * <p>应用场景：内存中的分页查询，pageNo 从 1 开始。
     *
     * @param list     源列表
     * @param pageNo   页码（1-based）
     * @param pageSize 每页条数
     * @return 分页数据，页码无效返回空列表
     */
    public static <T> List<T> page(List<T> list, int pageNo, int pageSize) {
        if (isEmpty(list) || pageNo < 1 || pageSize < 1) {
            return new ArrayList<>();
        }
        int start = (pageNo - 1) * pageSize;
        if (start >= list.size()) {
            return new ArrayList<>();
        }
        int end = Math.min(start + pageSize, list.size());
        return new ArrayList<>(list.subList(start, end));
    }

    // ==================== 排序 ====================

    /**
     * 对列表进行排序。
     *
     * @param list       可排序的列表
     * @param comparator 比较器
     */
    public static <T> void sort(List<T> list, Comparator<T> comparator) {
        if (isNotEmpty(list) && comparator != null) {
            list.sort(comparator);
        }
    }
}
