package com.etnet.ui.formatter;

import com.etnet.ui.translog.Util;

public class PriceFormatter implements Formatter {
    private int decimalNum = 3;
    private int positiveNegativeSign = Util.NORMALNEGATIVESIGN;
    private boolean isCommaSplit = true;
    private boolean isHighAcurracy = false;

    public PriceFormatter(int decimalNum, int positiveNegativeSign, boolean isCommaSplit) {
        this.decimalNum = decimalNum;
        this.positiveNegativeSign = positiveNegativeSign;
        this.isCommaSplit = isCommaSplit;
    }

    public String format(Object value) {
        if (value != null) {
            String format = "";
            try {
                if (isHighAcurracy) {
                    format = Util.highAccuracyFormat((Double) value, decimalNum, positiveNegativeSign, isCommaSplit);
                } else {
                    format = Util.priceFormat((Double) value, decimalNum, positiveNegativeSign, isCommaSplit);
                }
            } catch (java.lang.ClassCastException e) {

            }
            return format;
        } else {
            return "";
        }
    }

    public void setHighAcurracy(boolean isHighAcurracy) {
        this.isHighAcurracy = isHighAcurracy;
    }

    // private int noOfDecimal = 0;
    // private boolean isPercent = false;
    // private String pattern = "";
    // private DecimalFormat decimalformat;
    //
    // PriceFormatter()
    // {
    // this(0, false);
    // }
    //
    // PriceFormatter(int noOfDecimal)
    // {
    // this(noOfDecimal, false);
    // }
    //
    // PriceFormatter(boolean isPercent)
    // {
    // this(0, isPercent);
    // }
    //
    // PriceFormatter(int noOfDecimal, boolean isPercent)
    // {
    // if (noOfDecimal < 0)
    // {
    // this.noOfDecimal = 0;
    // }
    // this.noOfDecimal = noOfDecimal;
    // this.isPercent = isPercent;
    //
    // switch (noOfDecimal)
    // {
    // case 1:
    // pattern = "###0.0";
    // break;
    // case 2:
    // pattern = "###0.00";
    // break;
    // case 3:
    // pattern = "###0.000";
    // break;
    // case 4:
    // pattern = "###0.0000";
    // break;
    // case 8:
    // pattern = "###0.00000000";
    // break;
    // default:
    // pattern = "###0.000";
    // break;
    // }
    // decimalformat = new DecimalFormat(pattern);
    // }
    //
    // public String format(Object value)
    // {
    // String result = "";
    // if (value == null)
    // {
    // result = "";
    // }
    //
    // if (value instanceof Double)
    // {
    // Double d = (Double) value;
    //
    // if (d.isInfinite())
    // {
    // result = "";
    // }
    //
    // if (noOfDecimal == 0)
    // {
    // result = String.valueOf(Math.round(d));
    // }
    // else
    // {
    // result = decimalformat.format(d);
    // }
    // }
    //
    // if (isPercent)
    // {
    // result = result + "%";
    // }
    //
    // return result;
    // }
}
