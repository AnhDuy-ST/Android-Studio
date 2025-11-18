package com.example.newapp;

import java.text.DecimalFormat;

public class NumberFormatter {

    private static final DecimalFormat ONE_DECIMAL_PLACE_FORMAT = new DecimalFormat("#.0");

    public static String format(long number) {
        if (number < 1000) {
            return String.valueOf(number);
        }
        if (number < 1_000_000) {
            double result = (double) number / 1000;
            return ONE_DECIMAL_PLACE_FORMAT.format(result) + "K";
        }
        if (number < 1_000_000_000) {
            double result = (double) number / 1_000_000;
            return ONE_DECIMAL_PLACE_FORMAT.format(result) + "M";
        }
        // For numbers larger than a billion
        double result = (double) number / 1_000_000_000;
        return ONE_DECIMAL_PLACE_FORMAT.format(result) + "B";
    }
}
