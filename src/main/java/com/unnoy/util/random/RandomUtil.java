package com.unnoy.util.random;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 随机数工具类，提供 UUID 生成、随机数字/字母字符串、范围随机数、列表随机取元素等操作。
 *
 * <p>适用场景：生成验证码、临时ID、随机盐值、抽奖等。
 *
 * <p>设计原则：使用 ThreadLocalRandom 避免并发环境下的锁竞争。
 */
public final class RandomUtil {

    private static final String NUMBERS = "0123456789";
    private static final String ALPHAS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String ALPHA_NUM = NUMBERS + ALPHAS;

    private RandomUtil() {
    }

    // ==================== UUID ====================

    /**
     * 生成不带横线的32位 UUID。
     *
     * <p>应用场景：生成唯一主键或临时文件名。
     */
    public static String uuid() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 生成带横线的36位 UUID。
     *
     * <p>应用场景：标准 UUID 格式场景。
     */
    public static String uuid36() {
        return UUID.randomUUID().toString();
    }

    // ==================== 随机字符串 ====================

    /**
     * 生成纯数字随机字符串。
     *
     * <p>应用场景：生成6位短信验证码。
     */
    public static String randomNumeric(int length) {
        return randomString(length, NUMBERS);
    }

    /**
     * 生成纯字母随机字符串。
     */
    public static String randomAlpha(int length) {
        return randomString(length, ALPHAS);
    }

    /**
     * 生成字母数字混合随机字符串。
     *
     * <p>应用场景：生成随机盐值、临时 token。
     */
    public static String randomAlphanumeric(int length) {
        return randomString(length, ALPHA_NUM);
    }

    private static String randomString(int length, String source) {
        if (length <= 0) {
            return "";
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        StringBuilder sb = new StringBuilder(length);
        int srcLen = source.length();
        for (int i = 0; i < length; i++) {
            sb.append(source.charAt(random.nextInt(srcLen)));
        }
        return sb.toString();
    }

    // ==================== 随机数 ====================

    /**
     * 生成 [min, max] 范围内的随机整数。
     *
     * <p>应用场景：随机延迟时间（毫秒）、随机选择序号。
     */
    public static int randomInt(int min, int max) {
        if (min > max) {
            int tmp = min;
            min = max;
            max = tmp;
        }
        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }

    /**
     * 生成 [min, max] 范围内的随机长整数。
     */
    public static long randomLong(long min, long max) {
        if (min > max) {
            long tmp = min;
            min = max;
            max = tmp;
        }
        return ThreadLocalRandom.current().nextLong(min, max + 1);
    }

    /**
     * 生成 [0, bound) 范围内的随机整数。
     */
    public static int randomInt(int bound) {
        return ThreadLocalRandom.current().nextInt(bound);
    }

    // ==================== 随机选取 ====================

    /**
     * 从列表中随机选取一个元素。
     *
     * <p>应用场景：随机推荐、随机展示广告、抽奖。
     *
     * @param list 待选列表
     * @return 随机选中的元素，列表为空或 null 返回 null
     */
    public static <T> T randomElement(List<T> list) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        return list.get(ThreadLocalRandom.current().nextInt(list.size()));
    }
}
