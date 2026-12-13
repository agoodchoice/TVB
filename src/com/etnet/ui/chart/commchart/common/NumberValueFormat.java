package com.etnet.ui.chart.commchart.common;

import java.text.DecimalFormat;
import java.text.FieldPosition;
import java.text.NumberFormat;
import java.text.ParsePosition;

public class NumberValueFormat extends NumberFormat {
    private static final char PATTERN_K = 'K';
    private static final char PATTERN_M = 'M';
    private static final char PATTERN_B = 'B';

    private DecimalFormat internalFormater;
    private String suffix = null;
    private int divisor = 1;

    public NumberValueFormat(String pattern) {
        if (pattern.endsWith("" + PATTERN_K)) {
            divisor = 1000;
            suffix = "" + PATTERN_K;
            internalFormater = new DecimalFormat(pattern.substring(0, pattern.length() - 1));
        } else if (pattern.endsWith("" + PATTERN_M)) {
            divisor = 1000000;
            suffix = "" + PATTERN_M;
            internalFormater = new DecimalFormat(pattern.substring(0, pattern.length() - 1));
        } else if (pattern.endsWith("" + PATTERN_B)) {
            divisor = 1000000000;
            suffix = "" + PATTERN_B;
            internalFormater = new DecimalFormat(pattern.substring(0, pattern.length() - 1));
        } else {
            internalFormater = new DecimalFormat(pattern);
        }
    }

    @Override
    public StringBuffer format(double number, StringBuffer toAppendTo, FieldPosition pos) {
        if (suffix == null) {
            return internalFormater.format(number / divisor, toAppendTo, pos);
        }
        return internalFormater.format(number / divisor, toAppendTo, pos).append(suffix);
    }

    @Override
    public StringBuffer format(long number, StringBuffer toAppendTo, FieldPosition pos) {
        return format((double) number, toAppendTo, pos);
    }

    @Override
    public Number parse(String source, ParsePosition parsePosition) {
        if (source.endsWith(suffix)) {
            Number internalValue = internalFormater.parse(source.substring(0, source.length() - 1), parsePosition);
            if (internalValue == null) {
                return null;
            } else if (internalValue instanceof Long) {
                return new Long((long) internalValue.doubleValue() * divisor);
            } else {
                return new Double(internalValue.doubleValue() * divisor);
            }
        } else {
            return internalFormater.parse(source, parsePosition);
        }
    }

}
