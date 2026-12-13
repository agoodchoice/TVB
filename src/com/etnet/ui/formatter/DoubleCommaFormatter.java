package com.etnet.ui.formatter;

import java.text.NumberFormat;

public class DoubleCommaFormatter implements Formatter {
    public String format(Object value) {
        if (value != null) {
            return NumberFormat.getNumberInstance().format((Double) value);
        } else {
            return "";
        }
    }
}
