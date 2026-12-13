package com.etnet.ui.formatter;

import com.etnet.ui.translog.Util;

public class LongWithUnitFormatter implements Formatter {
    public String format(Object value) {
        String result = "";
        if (value == null) {
            return "";
        }

        if (value instanceof Long) {
            return Util.bigNumVolumeFormatEx((Long) value);
        } else if (value instanceof Double) {
            return Util.bigNumVolumeFormatEx(((Double) value).longValue());
        } else {
            System.err.println("[" + this.getClass().getSimpleName() + "] format exception !");
            return "";
        }

        // Long l = (Long) value;
        // double data = (double) l;
        //
        // String unitWan[] = { "M", "\u4E07", "\u842C" };
        // String unitYi[] = { "B", "\u4EBF", "\u5104" };
        // int idx = 0;
        // int language = ResManager.getLanguage();
        //
        // if (language == ResManager.ENG)
        // {
        // idx = 0;
        // }
        // else if (language == ResManager.SC)
        // {
        // idx = 1;
        // }
        // else if (language == ResManager.TC)
        // {
        // idx = 2;
        // }
        // else
        // {
        // System.err.println("[" + this.getClass().getSimpleName() +
        // "] Can not get unit for the data, because of error language !");
        // }
        //
        // if (language == ResManager.ENG)
        // {
        // if (data > 999999999)
        // {
        // double newint = (double) data / 1000000000;
        // result = Util.formatDecimal(newint, 3);
        // if (result.length() > 7)
        // result = Util.formatDecimal(newint, 2);
        // result += unitYi[idx];
        // }
        // else if (data > 999999)
        // {
        // double newint = (double) data / 1000000;
        // result = Util.formatDecimal(newint, 3);
        // if (result.length() > 7)
        // result = Util.formatDecimal(newint, 2);
        // result += unitWan[idx];
        // }
        // else
        // result = Util.formatDecimal(data, 0);
        // }
        // else
        // {
        // if (data > 99999999)
        // {
        // double newint = (double) data / 100000000;
        // result = Util.formatDecimal(newint, 3);
        // result += unitYi[idx];
        // }
        // else if (data > 9999)
        // {
        // double newint = (double) data / 10000;
        // result = Util.formatDecimal(newint, 3);
        // result += unitWan[idx];
        // }
        // else
        // result = Util.formatDecimal(data, 0);
        // }
        //
        // return result;
    }
}
