package com.etnet.ui.formatter;

import com.etnet.ui.translog.Util;

public class NominalValue4SQFormatter implements Formatter {
    private int decimalNum = 3;
    private int positiveNegativeSign = Util.NORMALNEGATIVESIGN;
    private boolean isCommaSplit = true;
    int maxLen = 0;

    public NominalValue4SQFormatter(int decimalNum, int positiveNegativeSign, boolean isCommaSplit) {
        this.decimalNum = decimalNum;
        this.positiveNegativeSign = positiveNegativeSign;
        this.isCommaSplit = isCommaSplit;
    }

    public NominalValue4SQFormatter(int decimalNum, int positiveNegativeSign, boolean isCommaSplit,int maxLen) {
        this(decimalNum, positiveNegativeSign, isCommaSplit);
        this.maxLen = maxLen;
    }
    
    public String format(Object value) {
        if (value != null) {
            String format = "";
            try {
                if(value instanceof Double){
                    format = Util.priceFormat((Double) value, decimalNum, positiveNegativeSign, isCommaSplit);
                    if (((((Double) value) * 1000 % 10) == 0) && (((Double) value) >= 1000)) {
                        format = format.substring(0, format.length() - 1);
                    }
                }
                if(maxLen >0 && format.length() > maxLen){
                    format = Util.priceFormat((Double) value, decimalNum-1, positiveNegativeSign, isCommaSplit);
                }
            } catch (java.lang.ClassCastException e) {
                System.err.println(e);
            }
            return format;
        } else {
            return "";
        }
    }

}

