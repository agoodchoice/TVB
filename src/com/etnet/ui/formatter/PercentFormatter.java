package com.etnet.ui.formatter;

import com.etnet.ui.translog.Util;

public class PercentFormatter implements Formatter {
    private int decimalNum = 3;
    private int positiveNegativeSign = Util.NORMALNEGATIVESIGN;
    private boolean isPercentSign = true;

    public PercentFormatter(int decimalNum, int positiveNegativeSign, boolean isPercentSign) {
        this.decimalNum = decimalNum;
        this.positiveNegativeSign = positiveNegativeSign;
        this.isPercentSign = isPercentSign;
    }

    public String format(Object value) {
        String result = "";
        if (value != null) {
            result = Util.priceFormat((Double) value, decimalNum, positiveNegativeSign, false);
        }

        if ((isPercentSign) && (result != null) && (!result.trim().equals(""))) {
            result = result + "%";
        }

        return result;
    }
}
