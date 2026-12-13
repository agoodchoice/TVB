package com.etnet.ui.formatter;

import java.text.ParseException;
import java.text.SimpleDateFormat;

public class DateFormatter implements Formatter {
    private SimpleDateFormat srcDateFormat = new SimpleDateFormat("MM/dd/yyyy");
    private SimpleDateFormat desDateFormat = new SimpleDateFormat("dd/MM/yyyy");

    public String format(Object value) {
        String result = "";
        if (value != null) {
            try {
                result = desDateFormat.format(srcDateFormat.parse(value.toString()));
            } catch (ParseException e) {
                result = "";
                e.printStackTrace();
            }
        }
        return result;
    }
}
