package com.etnet.ui.formatter;

import com.etnet.ui.translog.Util;

public class FormatterFactory {
    private static StringFormatter stringFormatter = new StringFormatter();
    private static LongCommaFormatter longCommaFormatter = new LongCommaFormatter();
    private static LongWithUnitFormatter longWithUnitFormatter = new LongWithUnitFormatter();
    private static DoubleCommaFormatter doubleCommaFormatter = new DoubleCommaFormatter();
    private static DateFormatter dateFormatter = new DateFormatter();

    private static PriceFormatter price1Formatter = new PriceFormatter(1, Util.NORMALNEGATIVESIGN, true);
    private static PriceFormatter price2Formatter = new PriceFormatter(2, Util.NORMALNEGATIVESIGN, true);
    private static PriceFormatter price2NonCommaFormatter = new PriceFormatter(2, Util.NORMALNEGATIVESIGN, false);
    private static PriceFormatter highAccuracy2NonCommaFormatter;
    static {
        highAccuracy2NonCommaFormatter = new PriceFormatter(2, Util.NORMALNEGATIVESIGN, false);
        highAccuracy2NonCommaFormatter.setHighAcurracy(true);
    }
    private static PriceFormatter price3Formatter = new PriceFormatter(3, Util.NORMALNEGATIVESIGN, true);
    private static PriceFormatter price3NonCommaFormatter = new PriceFormatter(3, Util.NORMALNEGATIVESIGN, false);
    private static PriceFormatter price4Formatter = new PriceFormatter(4, Util.NORMALNEGATIVESIGN, true);
    private static PriceFormatter priceFormatterWithPNSign = new PriceFormatter(3, Util.WITHNEGATIVESIGN, true);

    private static PercentFormatter PERCENT_FORMATTER = new PercentFormatter(3, Util.NORMALNEGATIVESIGN, false);
    private static PercentFormatter PERCENT_WITH_P_SIGN_FORMATTER = new PercentFormatter(3, Util.NORMALNEGATIVESIGN,
            true);
    private static PercentFormatter PERCENT_WITH_PN_SIGN_FORMATTER = new PercentFormatter(3, Util.WITHNEGATIVESIGN,
            false);
    private static PercentFormatter PERCENT_WITH_PNP_SIGN_FORMATTER = new PercentFormatter(3, Util.WITHNEGATIVESIGN,
            true);
    private static PercentFormatter PERCENT_2_PNP_SIGN_FORMATTER = new PercentFormatter(2, Util.WITHNEGATIVESIGN, true);

    private static NominalValue4SQFormatter nominal4SQFormatter = new NominalValue4SQFormatter(3,
                                                                                               Util.NORMALNEGATIVESIGN, false);

    private static NominalValue4SQFormatter nominal4SQFormatter_LongCut = new NominalValue4SQFormatter(3,
                                                                                                    Util.NORMALNEGATIVESIGN, false,7);

    
    public static final int STRING_NORMAL = 0;
    public static final int LONG_COMMA = 1;
    public static final int LONG_WITH_UNIT = 2;
    public static final int DOUBLE_COMMA = 3;
    public static final int DATE_DDMMYY = 4;

    public static final int PRICE_3_DECIMAL = 5;
    public static final int PRICE_3_WITH_PN_SIGN = 6;

    public static final int PERCENT_3_WITHOUT_SIGN = 7;
    public static final int PERCENT_3_WITH_P_SIGN = 8;
    public static final int PERCENT_3_WITH_PN_SIGN = 9;
    public static final int PERCENT_3_WITH_PNP_SIGN = 10;
    public static final int PERCENT_2_WITH_PNP_SIGN = 11;
    public static final int PRICE_4_DECIMAL = 12;
    public static final int PRICE_3_DECIMAL_NONCOMMA = 13;
    public static final int PRICE_2_DECIMAL = 14;
    public static final int PRICE_1_DECIMAL = 15;
    public static final int NOMINAL4SQ = 16;
    public static final int PRICE_2_DECIMAL_NONCOMMA = 17;
    public static final int PRICE_2_DECIMAL_NONCOMMA_HIGHACCURACY = 18;
    
    public static final int PRICE_2_OR_3_DECIMAL_MAXLEN7 = 19;
    
    public static Formatter getFormatter(int type) {
        Formatter formatter = null;
        switch (type) {
        case STRING_NORMAL:
            formatter = stringFormatter;
            break;
        case LONG_COMMA:
            formatter = longCommaFormatter;
            break;
        case LONG_WITH_UNIT:
            formatter = longWithUnitFormatter;
            break;
        case DOUBLE_COMMA:
            formatter = doubleCommaFormatter;
            break;
        case DATE_DDMMYY:
            formatter = dateFormatter;
            break;
        case PRICE_3_DECIMAL:
            formatter = price3Formatter;
            break;
        case PRICE_3_WITH_PN_SIGN:
            formatter = priceFormatterWithPNSign;
            break;
        case PERCENT_3_WITHOUT_SIGN:
            formatter = PERCENT_FORMATTER;
            break;
        case PERCENT_3_WITH_P_SIGN:
            formatter = PERCENT_WITH_P_SIGN_FORMATTER;
            break;
        case PERCENT_3_WITH_PN_SIGN:
            formatter = PERCENT_WITH_PN_SIGN_FORMATTER;
            break;
        case PERCENT_3_WITH_PNP_SIGN:
            formatter = PERCENT_WITH_PNP_SIGN_FORMATTER;
            break;
        case PERCENT_2_WITH_PNP_SIGN:
            formatter = PERCENT_2_PNP_SIGN_FORMATTER;
            break;
        case PRICE_4_DECIMAL:
            formatter = price4Formatter;
            break;
        case PRICE_3_DECIMAL_NONCOMMA:
            formatter = price3NonCommaFormatter;
            break;
        case PRICE_2_DECIMAL:
            formatter = price2Formatter;
            break;
        case PRICE_2_DECIMAL_NONCOMMA:
            formatter = price2NonCommaFormatter;
            break;
        case PRICE_2_DECIMAL_NONCOMMA_HIGHACCURACY:
            formatter = highAccuracy2NonCommaFormatter;
            break;
        case PRICE_1_DECIMAL:
            formatter = price1Formatter;
            break;
        case NOMINAL4SQ:
            formatter = nominal4SQFormatter;
            break;
        case PRICE_2_OR_3_DECIMAL_MAXLEN7:            
            formatter = nominal4SQFormatter_LongCut;
            break;
        default:
            System.err.println("[" + FormatterFactory.class.getSimpleName() + "] err format type = " + type);
            formatter = stringFormatter;
            break;
        }

        return formatter;
    }
}
