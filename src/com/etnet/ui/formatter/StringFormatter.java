package com.etnet.ui.formatter;

public class StringFormatter implements Formatter {
    public String format(Object value) {
        if (value == null) {
            return "";
        } else {
            return value.toString();
        }
    }
}
