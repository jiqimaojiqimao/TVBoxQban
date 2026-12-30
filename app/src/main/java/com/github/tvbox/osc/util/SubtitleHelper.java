package com.github.tvbox.osc.util;

import android.app.Activity;

import com.orhanobut.hawk.Hawk;

/**
 * @author xuameng
 * @date :2026/12/09 新增字幕移动
 * @description:
 */

public class SubtitleHelper {

    // xuameng 字幕颜色色板（全局唯一来源：PlayFragment.subtitleColors 直接引用本数组，不再另存一份）
    public static final int[] TEXT_STYLE_COLORS = {
            0xFFFFFFFF, // 白色
            0xFF02F8E1, // 青色
            0xFFFFD700, // 黄色
            0xFFFF69B4, // 亮粉色（调亮点）
            0xFF00FF7F, // 亮绿色
            0xFF4169E1, // 亮蓝色
            0xFFFF4500, // 橙红色（调亮的橙红色）
            0xFFDA70D6, // 亮紫色
            0xFF00CED1, // 亮青色
            0xFFEE82EE  // 亮紫色
    };

    // xuameng 字幕默认值（弹窗“默认”按钮恢复用）
    public static final int DEFAULT_TEXT_STYLE = 1;    // 默认颜色索引（青色，与 getTextStyle 兜底值一致）
    public static final int DEFAULT_TEXT_SIZE = 28;    // 默认字号（与 PlayFragment 的 PGS 基准字号同值）
    public static final int DEFAULT_TEXT_OFFSET = 0;   // 默认字幕上下位置

    // xuameng 是否由用户主动选过颜色：只有 true 时才让 EXO 内置字幕(SSA/ASS、PGS)按该颜色覆盖
    private static final String KEY_TEXT_STYLE_OVERRIDDEN = "subtitle_text_style_overridden";

    public static boolean isTextStyleOverridden() {
        return Hawk.get(KEY_TEXT_STYLE_OVERRIDDEN, false);
    }

    public static void setTextStyleOverridden(boolean overridden) {
        Hawk.put(KEY_TEXT_STYLE_OVERRIDDEN, overridden);
    }

    /** xuameng 当前持久化颜色索引对应的颜色值，越界时回退默认色 */
    public static int getTextStyleColor() {
        int style = getTextStyle();
        if (style < 0 || style >= TEXT_STYLE_COLORS.length) {
            style = DEFAULT_TEXT_STYLE;
        }
        return TEXT_STYLE_COLORS[style];
    }

    public static int getSubtitleTextAutoSize(Activity activity) {
        double screenSqrt = ScreenUtils.getSqrt(activity);
        int subtitleTextSize = 16;
        if (screenSqrt > 7.0 && screenSqrt <= 13.0) {
            subtitleTextSize = 24;
        } else if (screenSqrt > 13.0 && screenSqrt <= 50.0) {
            subtitleTextSize = 36;
        } else if (screenSqrt > 50.0) {
            subtitleTextSize = 46;
        }
        return subtitleTextSize;
    }

    public static int getTextSize(Activity activity) {
        int autoSize = getSubtitleTextAutoSize(activity);
        int subtitleConfigSize = Hawk.get(HawkConfig.SUBTITLE_TEXT_SIZE, autoSize);
        return subtitleConfigSize;
    }

    public static void setTextSize(int size) {
        Hawk.put(HawkConfig.SUBTITLE_TEXT_SIZE, size);
    }

    public static int getTimeDelay() {
        int subtitleConfigTimeDelay = Hawk.get(HawkConfig.SUBTITLE_TIME_DELAY, 0);
        return subtitleConfigTimeDelay;
    }

    public static void setTimeDelay(int delay) {
        Hawk.put(HawkConfig.SUBTITLE_TIME_DELAY, delay);
    }

    public static void setTextStyle(int style) {  //xuameng 存储字幕颜色信息
        Hawk.put(HawkConfig.SUBTITLE_TEXT_STYLE, style);
    }

    public static int getTextStyle() {
        return Hawk.get(HawkConfig.SUBTITLE_TEXT_STYLE, 1); //xuameng 获取字幕颜色信息 默认样式为1（0xFF02F8E1, // 青色）
    }

    public static void setTextOffset(int offset) {  //xuameng 存储字幕上下偏移位置 正数=上移 负数=下移
        Hawk.put(HawkConfig.SUBTITLE_TEXT_OFFSET, offset);
    }

    public static int getTextOffset() {
        return Hawk.get(HawkConfig.SUBTITLE_TEXT_OFFSET, 0); //xuameng 获取字幕上下偏移位置 默认0 不偏移
    }

}
