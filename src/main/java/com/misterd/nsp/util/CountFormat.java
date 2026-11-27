package com.misterd.nsp.util;

public final class CountFormat {
    private static final String[] UNITS = {"K", "M", "B", "T"};

    private CountFormat() {
    }

    public static String items(long count) {
        return compact(count);
    }

    public static String fluid(long millibuckets) {
        if (millibuckets < 1000) {
            return millibuckets + "mB";
        }
        return compact(millibuckets / 1000) + "B";
    }

    private static String compact(long value) {
        if (value < 1000) {
            return Long.toString(value);
        }
        double scaled = value;
        int unit = -1;
        while (scaled >= 1000 && unit < UNITS.length - 1) {
            scaled /= 1000;
            unit++;
        }
        String number = scaled >= 100 ? String.format("%.0f", Math.floor(scaled)) : String.format("%.1f", Math.floor(scaled * 10) / 10);
        if (number.endsWith(".0")) {
            number = number.substring(0, number.length() - 2);
        }
        return number + UNITS[unit];
    }
}