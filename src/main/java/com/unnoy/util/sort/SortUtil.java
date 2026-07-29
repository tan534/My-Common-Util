package com.unnoy.util.sort;

import java.util.List;

/**
 * 排序与查找工具类，提供经典排序算法和二分查找的实现。
 *
 * <p>适用场景：
 * <ul>
 *   <li>学习和理解经典算法</li>
 *   <li>在不能直接使用 Collections.sort() 的场景下使用（如需要特定排序策略）</li>
 * </ul>
 *
 * <p>注意：日常开发中优先使用 Java 标准库的 {@link java.util.Collections#sort}，
 * 本类的排序方法主要供学习和特殊场景使用。
 */
public final class SortUtil {

    private SortUtil() {
    }

    // ==================== 冒泡排序 ====================

    /**
     * 冒泡排序（升序）。
     *
     * <p>应用场景：小数据量排序，或学习排序算法时的参考实现。
     *
     * @param arr 待排序数组
     */
    public static void bubbleSort(int[] arr) {
        if (arr == null || arr.length < 2) {
            return;
        }
        int n = arr.length;
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                if (arr[j] > arr[j + 1]) {
                    swap(arr, j, j + 1);
                    swapped = true;
                }
            }
            if (!swapped) {
                break; // 已有序，提前退出
            }
        }
    }

    // ==================== 快速排序 ====================

    /**
     * 快速排序（升序）。
     *
     * <p>应用场景：需要稳定、高效的通用排序，不依赖第三方库。
     *
     * @param arr   待排序数组
     * @param left  起始索引
     * @param right 结束索引
     */
    public static void quickSort(int[] arr, int left, int right) {
        if (arr == null || left >= right) {
            return;
        }
        int pivot = partition(arr, left, right);
        quickSort(arr, left, pivot - 1);
        quickSort(arr, pivot + 1, right);
    }

    /**
     * 快速排序（升序），适用于实现了 Comparable 接口的对象列表。
     *
     * @param list 可排序的列表
     */
    public static <T extends Comparable<T>> void quickSort(List<T> list) {
        if (list == null || list.size() < 2) {
            return;
        }
        quickSortList(list, 0, list.size() - 1);
    }

    private static <T extends Comparable<T>> void quickSortList(List<T> list, int left, int right) {
        if (left >= right) {
            return;
        }
        int pivot = partitionList(list, left, right);
        quickSortList(list, left, pivot - 1);
        quickSortList(list, pivot + 1, right);
    }

    private static int partition(int[] arr, int left, int right) {
        int pivot = arr[right];
        int i = left - 1;
        for (int j = left; j < right; j++) {
            if (arr[j] <= pivot) {
                i++;
                swap(arr, i, j);
            }
        }
        swap(arr, i + 1, right);
        return i + 1;
    }

    private static <T extends Comparable<T>> int partitionList(List<T> list, int left, int right) {
        T pivot = list.get(right);
        int i = left - 1;
        for (int j = left; j < right; j++) {
            if (list.get(j).compareTo(pivot) <= 0) {
                i++;
                swapList(list, i, j);
            }
        }
        swapList(list, i + 1, right);
        return i + 1;
    }

    private static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    private static <T> void swapList(List<T> list, int i, int j) {
        T temp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, temp);
    }

    // ==================== 二分查找 ====================

    /**
     * 二分查找（要求数组已排序）。
     *
     * <p>应用场景：在已排序的数组中快速定位元素。
     *
     * @param arr    已排序的数组（升序）
     * @param target 目标值
     * @return 目标值的索引，未找到返回 -1
     */
    public static int binarySearch(int[] arr, int target) {
        if (arr == null || arr.length == 0) {
            return -1;
        }
        int left = 0, right = arr.length - 1;
        while (left <= right) {
            int mid = left + (right - left) / 2;
            if (arr[mid] == target) {
                return mid;
            } else if (arr[mid] < target) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }
        return -1;
    }
}
