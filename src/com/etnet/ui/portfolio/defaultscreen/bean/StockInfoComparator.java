package com.etnet.ui.portfolio.defaultscreen.bean;

import java.util.Comparator;
import java.util.Set;

import com.etnet.client.StaticConst;
import com.etnet.ui.portfolio.CurrencyExchange;
import com.etnet.ui.toprank.bean.AbstractComparator;
import com.etnet.ui.translog.Util;

public class StockInfoComparator extends AbstractComparator implements Comparator<StockInfo> {

    String order;
    private boolean isFromSummary;

    public static String FIELDID_CODE;
    public static String FIELDID_ASK;
    public static String FIELDID_BID;
    public static String FIELDID_NAMETCHI;
    public static String FIELDID_NAMEENG;
    public static String FIELDID_NOMINAL;
    public static String FIELDID_CHANGE;
    public static String FIELDID_PERCHANGE;
    public static String FIELDID_TURNOVER;
    public static String FIELDID_NOOFTRANSACTION;
    public static String FIELDID_VOLUME;

    public static String FIELDID_CLOSE;
    public static String FIELDID_OPEN;
    public static String FIELDID_HIGH;
    public static String FIELDID_LOW;

    // private String field1 = "U_AveragePrice";
    // private String field2 = "U_HoldingShares";
    // private String field3 = "U_Cost";
    // private String field4 = "U_MarketValue";
    // private String field5 = "U_ProfitLoss";
    // private String field6 = StockInfo.PROFITLOSSPER;
    CurrencyExchange currencyExchange = CurrencyExchange.getInstance();
    private Set<String> existColumnField;

    public StockInfoComparator() {

    }

    public int compare(StockInfo o1, StockInfo o2) {
        if (o1 == null || o2 == null)
            return 0;
        if (o1.getFieldIds().contains(order) && (existColumnField == null || existColumnField.contains(order))) {
            Object value1 = o1.getValue(order);
            Object value2 = o2.getValue(order);
            if (value1 == null && value2 == null)
                return 0;
            Class c = null;
            if (value1 != null)
                c = value1.getClass();
            else
                c = value2.getClass();
            if (StaticConst.FIELDID_CODE.equals(order)) {
                value1 = Util.formatAShareCode(value1.toString());
                value2 = Util.formatAShareCode(value2.toString());
                return compareCode((String) value1, (String) value2);
            } else if (order.equals("U_ProfitLoss") && isFromSummary) {
                String code1 = o1.getCode();
                Double v1 = (Double) value1;
                String currency1 = (String) o1.getValue(StaticConst.FIELDID_CURRENCY);
                if (currency1 != null) {
                    currency1 = currency1.substring(0, 3);
                    if (!currency1.equals(CurrencyExchange.HKD)) {
                        v1 = currencyExchange.exchange(currency1, v1, false);
                    }
                }
                String code2 = o2.getCode();
                Double v2 = (Double) value2;
                String currency2 = (String) o2.getValue(StaticConst.FIELDID_CURRENCY);
                if (currency2 != null) {

                    currency2 = currency2.substring(0, 3);
                    if (!currency2.equals(CurrencyExchange.HKD)) {
                        v2 = currencyExchange.exchange(currency2, v2, false);
                    }
                }

                return compareDouble(v1, v2);
            } else if (StaticConst.FIELDID_NAMEENG.equals(order) || StaticConst.FIELDID_NAMETCHI.equals(order)) {
                return compareNameEx((String) value1, (String) value2);
            } else if (c.equals(Double.class)) {
                return compareDouble((Double) value1, (Double) value2);
            } else if (c.equals(Long.class)) {
                return compareLong((Long) value1, (Long) value2);
            } else if (c.equals(Integer.class)) {
                return compareInt((Integer) value1, (Integer) value2);
            }
        }
        return 0;
    }

    public void clearData() {
        currencyExchange.inactive();
    }

    public String getOrder() {
        return order;
    }

    public void setOrder(String order) {
        this.order = order;
    }

    public void setFromSummary(boolean isFromSummary) {
        this.isFromSummary = isFromSummary;
    }

    public void setExistColumnField(Set<String> existColumnField) {
        this.existColumnField = existColumnField;
    }

}
