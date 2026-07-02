package com.example.dingcan.utils;

import java.text.DecimalFormat;

public class PriceFormatter {

    private static final DecimalFormat DF = new DecimalFormat("0.00");
    private static final DecimalFormat DF_INT = new DecimalFormat("0");

    /**
     * 格式化为 ¥12.90
     */
    public static String format(double price) {
        if (price == (long) price) {
            return "¥" + DF_INT.format(price);
        }
        return "¥" + DF.format(price);
    }

    private PriceFormatter() {}
}
