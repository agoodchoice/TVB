package com.etnet.ui.util;

public class Converter {
    public static double stringToDouble(String value) {
        if ((value == null) || (value.trim().equals(""))) {
            return 0.0;
        } else {
            double d;
            try {
                d = Double.parseDouble(value);
            } catch (NumberFormatException e) {
                e.printStackTrace();
                d = 0.0;
            }
            return d;
        }
    }
}
