package com.example.dingcan.utils;

/**
 * 图片/表情工具类 — 统一 emoji 映射逻辑
 */
public class ImageUtils {

    public static String guessFoodEmoji(String name) {
        if (name == null) return "🍽";
        if (name.contains("鸡")) return "🍗";
        if (name.contains("牛")) return "🥩";
        if (name.contains("鱼")) return "🐟";
        if (name.contains("虾")) return "🦐";
        if (name.contains("猪")) return "🥓";
        if (name.contains("面") || name.contains("粉")) return "🍜";
        if (name.contains("堡")) return "🍔";
        if (name.contains("茶") || name.contains("饮") || name.contains("奶")) return "🧋";
        if (name.contains("饭")) return "🍚";
        if (name.contains("寿司") || name.contains("便当")) return "🍱";
        if (name.contains("汤")) return "🥣";
        if (name.contains("翅") || name.contains("薯")) return "🍟";
        if (name.contains("菜") || name.contains("蔬")) return "🥬";
        return "🍽";
    }

    private ImageUtils() {}
}
