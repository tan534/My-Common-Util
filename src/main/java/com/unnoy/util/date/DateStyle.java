package com.unnoy.util.date;

/**
 * 日期格式枚举，定义常用的日期时间格式字符串。
 *
 * <p>适用场景：
 * <ul>
 *   <li>配合 {@link DateUtil} 使用，指定日期解析/格式化的格式</li>
 *   <li>自动识别日期字符串时，按精度从高到低遍历匹配</li>
 * </ul>
 *
 * <p>枚举顺序按格式精度从高到低排列，{@code isShowOnly} 标记的格式仅用于展示，不参与自动识别。
 */
public enum DateStyle {

    YYYY_MM_DD_HH_MM_SS_SSS("yyyy-MM-dd HH:mm:ss.SSS", false),
    YYYY_MM_DD_HH_MM_SS("yyyy-MM-dd HH:mm:ss", false),
    YYYYMMDDHHMMSS("yyyyMMddHHmmss", false),
    YYYY_MM_DD("yyyy-MM-dd", false),
    YYYY_M_D("yyyy-M-d", false),
    YYYYMMDD("yyyyMMdd", false),
    HH_MM_SS("HH:mm:ss", false),
    HHMMSS("HHmmss", false),
    YYYY_MM("yyyy-MM", false),
    YYYYMM("yyyyMM", false),
    // 仅展示用的格式，不参与自动识别
    YYYY("yyyy", true);

    private final String value;
    private final boolean showOnly;

    DateStyle(String value, boolean showOnly) {
        this.value = value;
        this.showOnly = showOnly;
    }

    /**
     * 获取日期格式字符串，如 "yyyy-MM-dd"
     */
    public String getValue() {
        return value;
    }

    /**
     * 是否为仅展示格式（不参与自动识别）
     */
    public boolean isShowOnly() {
        return showOnly;
    }
}
