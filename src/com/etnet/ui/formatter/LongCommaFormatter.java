package com.etnet.ui.formatter;

import java.text.NumberFormat;

public class LongCommaFormatter implements Formatter {
    public String format(Object value) {
        if (value != null) {
            return NumberFormat.getNumberInstance().format((Long) value);
        } else {
            return "";
        }
    }
}
