package com.etnet.ui.portfolio.defaultscreen.bean;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.fieldstruct.BidAskSummaryMap;
import com.etnet.storage.struct.fieldstruct.BidAskSummaryStruct;
import com.etnet.storage.struct.fieldstruct.LimitUDStruct;
import com.etnet.storage.struct.fieldstruct.VcmTriggePeriodStruct;
import com.etnet.storage.struct.fieldstruct.VcmTriggeStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.singlequote.HeaderPanel.EventReminderStruct;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.GeneralUtilities;

public class StockInfo {

    public static final String TO_QUOTE = "---toQuote---";
    private String code;
    private boolean selected;
    private int orderNo;

    protected Map<String, Object> fieldToValueMap = new HashMap<String, Object>();

    public static String AVERAGEPRICE = "U_AveragePrice";
    public static String HOLDINGSHARES = "U_HoldingShares";
    public static String COST = "U_Cost";
    public static String MARKETVALUE = "U_MarketValue";
    public static String PROFITLOSS = "U_ProfitLoss";
    public static String PROFITLOSSPER = "U_ProfitLossPer";
    public static String HANDINGFEE = "U_HandingFee";
    public static String TRANSDATE = "U_TransDate";
    public static String REMARKS = "U_Remarks";
    public static String BIDVOLUME = "bidVolume";
    public static String ASKVOLUME = "askVolume";

    public void setNullValue(String key) {
        fieldToValueMap.put(key, null);
        fieldToValueMap.put("show_" + key, null);
    }

    public void setValue(String key, Object value) {
        if (key != null && getFieldIds().contains(key) && value != null) {
            if (StaticConst.FIELDID_CODE.equals(key)) {
                ;
            } else if (StaticConst.FIELDID_PERCHANGE.equals(key)) {
                value = (Double) value / 100;
            } else if (StaticConst.FIELDID_NOMINAL.equals(key)) {
                Long u_volume = (Long) this.getValue("U_HoldingShares");
                if (u_volume != null) {
                    this.setValue("U_MarketValue", u_volume * (Double) value);
                }
            } else if ("U_AveragePrice".equals(key)) {
                Long u_volume = (Long) this.getValue("U_HoldingShares");
                if (u_volume != null) {
                    this.setValue("U_Cost", u_volume * (Double) value);
                }
            } else if ("U_HoldingShares".equals(key)) {
                Double u_averagePrice = (Double) this.getValue("U_AveragePrice");
                if (u_averagePrice != null) {
                    this.setValue("U_Cost", u_averagePrice * (Long) value);
                }
            } else if ("U_Cost".equals(key)) {
                Double u_marketValue = (Double) this.getValue("U_MarketValue");
                if (u_marketValue != null) {
                    Double profitLoss = u_marketValue - (Double) value - Util.todouble(this.getValue("U_HandingFee"));
                    this.setValue("U_ProfitLoss", profitLoss);
                    if ((Double) value != 0) {
                        this.setValue(StockInfo.PROFITLOSSPER, profitLoss / (Double) value);
                    }
                }
            } else if ("U_MarketValue".equals(key)) {
                Double u_cost = (Double) this.getValue("U_Cost");
                if (u_cost != null) {
                    Double profitLoss = (Double) value - u_cost - Util.todouble(this.getValue("U_HandingFee"));
                    this.setValue("U_ProfitLoss", profitLoss);
                    if (u_cost != 0)
                        this.setValue(StockInfo.PROFITLOSSPER, profitLoss / u_cost);
                }
            } else if (StaticConst.FIELDID_SUMMARYQUEUE.equals(key)) {
                Map<Integer, BidAskSummaryStruct> map = ((BidAskSummaryMap) value).getMap();
                BidAskSummaryStruct struct;
                for (Integer tempkey : map.keySet()) {
                    struct = map.get(tempkey);
                    if (struct != null && struct.getSpreadNo() == 0) {
                        String askVolume = struct.getAskVolume();
                        String bidVolume = struct.getBidVolume();
                        if (askVolume != null) {
                            this.setValue(ASKVOLUME, Util.parseFormatedNumber(askVolume));
                        }
                        if (bidVolume != null) {
                            this.setValue(BIDVOLUME, Util.parseFormatedNumber(bidVolume));
                        }
                    }
                }
            } else if (StaticConst.FIELDID_CURRENCY.equals(key)) {
                if (value != null) {
                    fieldToValueMap.put(StaticConst.FIELDID_CURRENCY, value);
                }
            }
            String formatMethod = getFormatMethodMap().get(key);
            setValue(key, value, formatMethod);
        }
    }

    public void setValue(String key, Object value, String formatMethod) {
        fieldToValueMap.put(key, value);
        if (formatMethod != null) {
            Object newValue = value;
            if (formatMethod.equals("formatCode")) {
                newValue = Util.formatCode(Util.getDisCode((String) value));
            } else if (formatMethod.equals("priceFormat,3")) {
                if (value instanceof LimitUDStruct) {
                    newValue = Util.priceFormat(((LimitUDStruct) value).getLimPrice(), 3);
                } else {
                    newValue = Util.priceFormat((Double) value, 3);
                }
            } else if (formatMethod.equals("priceFormat,2")) {
                newValue = Util.priceFormat((Double) value, 2);
            } else if (formatMethod.equals("priceFormat,1")) {
                newValue = Util.priceFormat((Double) value, 1);
            } else if (formatMethod.equals("priceFormat,0")) {
                newValue = Util.priceFormat((Double) value, 0);
            } else if (formatMethod.equals("priceFormatEx,3")) {
                newValue = Util.priceFormat((Double) value, 3, Util.NORMALNEGATIVESIGN, false);
            } else if (formatMethod.equals("priceFormatEx,2")) {
                newValue = Util.priceFormat((Double) value, 2, Util.NORMALNEGATIVESIGN, false);
            } else if (formatMethod.equals("priceFormatEx,1")) {
                newValue = Util.priceFormat((Double) value, 1, Util.NORMALNEGATIVESIGN, false);
            } else if (formatMethod.equals("priceFormatEx,0")) {
                newValue = Util.priceFormat((Double) value, 0, Util.NORMALNEGATIVESIGN, false);
            } else if (formatMethod.equals("priceFormatWithOutSign,3")) {
                newValue = Util.priceFormat((Double) value, 3, Util.NONEGATIVESIGN, true);
            } else if (formatMethod.equals("priceFormatWithOutSign,2")) {
                newValue = Util.priceFormat((Double) value, 2, Util.NONEGATIVESIGN, true);
            } else if (formatMethod.equals("priceFormatWithOutSign,1")) {
                newValue = Util.priceFormat((Double) value, 1, Util.NONEGATIVESIGN, true);
            } else if (formatMethod.equals("priceFormatWithOutSign,0")) {
                newValue = Util.priceFormat((Double) value, 0, Util.NONEGATIVESIGN, true);
            } else if (formatMethod.equals("priceFormatWithSign,3")) {
                newValue = Util.priceFormat((Double) value, 3, Util.WITHNEGATIVESIGN, true);
            } else if (formatMethod.equals("priceFormatWithSign,2")) {
                newValue = Util.priceFormat((Double) value, 2, Util.WITHNEGATIVESIGN, true);
            } else if (formatMethod.equals("priceFormatWithSign,1")) {
                newValue = Util.priceFormat((Double) value, 1, Util.WITHNEGATIVESIGN, true);
            } else if (formatMethod.equals("priceFormatWithSign,0")) {
                newValue = Util.priceFormat((Double) value, 0, Util.WITHNEGATIVESIGN, true);
            } else if (formatMethod.equals("priceFormatWithSignNoComma,3")) {
                newValue = Util.priceFormat((Double) value, 3, Util.WITHNEGATIVESIGN, false);
            } else if (formatMethod.equals("priceFormatWithSignNoComma,2")) {
                newValue = Util.priceFormat((Double) value, 2, Util.WITHNEGATIVESIGN, false);
            } else if (formatMethod.equals("priceFormatWithSignNoComma,1")) {
                newValue = Util.priceFormat((Double) value, 1, Util.WITHNEGATIVESIGN, false);
            } else if (formatMethod.equals("priceFormatWithSignNoComma,0")) {
                newValue = Util.priceFormat((Double) value, 0, Util.WITHNEGATIVESIGN, false);
            } else if (formatMethod.equals("percentFormat,3")) {
                newValue = Util.percentFormat((Double) value, 3, false, false);
            } else if (formatMethod.equals("percentFormat,2")) {
                newValue = Util.percentFormat((Double) value, 2, false, false);
            } else if (formatMethod.equals("percentFormatEx,3")) {
                newValue = Util.percentFormat((Double) value, 3, true, false);
            } else if (formatMethod.equals("percentFormatEx,2")) {
                newValue = Util.percentFormat((Double) value, 2, true, false);
            } else if (formatMethod.equals("percentFormatWithSign,3")) {
                newValue = Util.percentFormat((Double) value, 3, false, true);
            } else if (formatMethod.equals("percentFormatWithSign,2")) {
                newValue = Util.percentFormat((Double) value, 2, false, true);
            } else if (formatMethod.equals("percentFormatWithSignEx,3")) {
                newValue = Util.percentFormat((Double) value, 3, true, true);
            } else if (formatMethod.equals("percentFormatWithSignEx,2")) {
                newValue = Util.percentFormat((Double) value, 2, true, true);
            } else if (formatMethod.equals("bigNumVolumeFormat")) {
                if (value instanceof Double)
                    newValue = Util.bigNumVolumeFormat(Util.toLong((Double) value));
                else if (value instanceof Long)
                    newValue = Util.bigNumVolumeFormat((Long) value);
            } else if (formatMethod.equals("+bigNumVolumeFormat")) {
                if (value instanceof Double) {
                    newValue = Util.plusBigNumVolumeFormat(Util.toLong((Double) value));
                } else if (value instanceof Long) {
                    newValue = Util.plusBigNumVolumeFormat((Long) value);
                }
            } else if (formatMethod.equals("bigNumVolumeFormatEx")) {
                if (value instanceof Double) {
                    newValue = Util.bigNumVolumeFormatEx(Util.toLong((Double) value));
                } else if (value instanceof Long) {
                    newValue = Util.bigNumVolumeFormatEx((Long) value);
                }
            } else if (formatMethod.equals("toLong")) {
                newValue = Util.toString(value);
            } else if (formatMethod.equals("eventReminder")) {
                String valueText = "";
                String dayText = "";
                String eventText = "";
                String[] contents = ((String) value).split("\\|");
                if ((contents != null) && (contents.length == 3)) {
                    Integer day = Integer.valueOf(contents[0]);
                    int type = Integer.valueOf(contents[1]);
                    if ((day == null) && (type <= 0)) {
                        eventText = "";
                    }
                    switch (type) {
                    case EventReminderStruct.SUSPEND_DATA: {
                        eventText = ResManager.getText("SingleQuoteScreen.Stk_Suspend_Event");
                        break;
                    }
                    case EventReminderStruct.EX_DATE: {
                        eventText = ResManager.getText("SingleQuoteScreen.ExDate_Event");
                        break;
                    }
                    case EventReminderStruct.RESULT_DATE: {
                        if (day == 0) {
                            eventText = ResManager.getText("SingleQuoteScreen.ResultsAnno_Event");
                        } else {
                            eventText = ResManager.getText("SingleQuoteScreen.ResultsAnno_Event2");
                        }
                        break;
                    }
                    case EventReminderStruct.DIVIDEND_DATE: {
                        eventText = ResManager.getText("SingleQuoteScreen.DividendAnno_Event");
                        break;
                    }
                    case EventReminderStruct.PAYABLE_DATE: {
                        eventText = ResManager.getText("SingleQuoteScreen.Payable_Event");
                        break;
                    }
                    default:
                        break;
                    }

                    if (day != null) {
                        if (day >= 2) {
                            dayText = ResManager.getText("SingleQuoteScreen.TranDay_Event");
                            if (ResManager.getLanguage() == ResManager.ENG) {
                                dayText = " " + dayText + " ";
                            }
                            dayText = day + dayText;
                        } else if (day == 1) {
                            dayText = ResManager.getText("SingleQuoteScreen.NextTranDay_Event");
                        } else if (day == 0) {
                            dayText = ResManager.getText("SingleQuoteScreen.Today_Event");
                        } else if (day < 0) {
                            dayText = ResManager.getText("SingleQuoteScreen.Last_Event");
                        }

                    }
                    if (ResManager.getLanguage() == ResManager.ENG) {
                        dayText = dayText + " ";
                    }

                    if (type == EventReminderStruct.EX_DATE || type == EventReminderStruct.RESULT_DATE
                            || type == EventReminderStruct.DIVIDEND_DATE || type == EventReminderStruct.PAYABLE_DATE) {
                        valueText = "(" + dayText + eventText + ")";

                    }
                }
                newValue = valueText;
            } else if (formatMethod.equals("availableTradingDay")) {
                newValue = (Long) value;
            } else if (formatMethod.equals("lastTradingDate")) {
                newValue = (String) value;
            } else if (formatMethod.equals("suspendReminder")) {
                newValue = (String) value;
            } else if (formatMethod.equals(StaticConst.FIELDID_VCM_TRIGGER)) {
            	if(value instanceof VcmTriggeStruct){
                    VcmTriggeStruct struct = (VcmTriggeStruct) value;
                    if (struct.isVCMIndicator()) {
                    	newValue = "VCM";
                    } else{
                    	newValue = "";
                    }
                }
            }
            fieldToValueMap.put("show_" + key, newValue);
        } else {
            fieldToValueMap.put("show_" + key, value);
        }
    }

    public void valueFormat(String preStr, String key, Object value) {
        ;
    }

    // public static String FIELDID_CODE;
    // public static String FIELDID_ASK;
    // public static String FIELDID_BID;
    // public static String FIELDID_NAMETCHI;
    // public static String FIELDID_NAMEENG;
    // public static String FIELDID_NOMINAL;
    // public static String FIELDID_CHANGE;
    // public static String FIELDID_PERCHANGE;
    // public static String FIELDID_TURNOVER;
    // public static String FIELDID_NOOFTRANSACTION;
    // public static String FIELDID_VOLUME;
    //
    // public static String FIELDID_CLOSE;
    // public static String FIELDID_OPEN;
    // public static String FIELDID_HIGH;
    // public static String FIELDID_LOW;

    public static Map<String, String> formatMethodMap = new HashMap<String, String>();

    public static Set<String> fieldIds = new HashSet<String>();

    private Map<String, String> ashareStkEventReminder = new HashMap<String, String>();
    {
        // FIELDID_CODE = StaticConst.FIELDID_CODE;
        // FIELDID_ASK = StaticConst.FIELDID_ASK;
        // FIELDID_BID = StaticConst.FIELDID_BID;
        // FIELDID_NAMETCHI = StaticConst.FIELDID_NAMETCHI;
        // FIELDID_NAMEENG = StaticConst.FIELDID_NAMEENG;
        // FIELDID_NOMINAL = StaticConst.FIELDID_NOMINAL;
        // FIELDID_CHANGE = StaticConst.FIELDID_CHANGE;
        // FIELDID_PERCHANGE = StaticConst.FIELDID_PERCHANGE;
        // FIELDID_TURNOVER = StaticConst.FIELDID_TURNOVER;
        // FIELDID_NOOFTRANSACTION = StaticConst.FIELDID_NOOFTRANSACTION;
        // FIELDID_VOLUME = StaticConst.FIELDID_VOLUME;
        //
        // FIELDID_CLOSE = StaticConst.FIELDID_CLOSE;
        // FIELDID_OPEN = StaticConst.FIELDID_OPEN;
        // FIELDID_HIGH = StaticConst.FIELDID_HIGH;
        // FIELDID_LOW = StaticConst.FIELDID_LOW;

        fieldIds.add(StaticConst.FIELDID_CODE);
        fieldIds.add(StaticConst.FIELDID_ASK);
        fieldIds.add(StaticConst.FIELDID_BID);
        fieldIds.add(StaticConst.FIELDID_NAMETCHI);
        fieldIds.add(StaticConst.FIELDID_NAMEENG);
        fieldIds.add(StaticConst.FIELDID_NAMESCHI);
        fieldIds.add(StaticConst.FIELDID_NOMINAL);
        fieldIds.add(StaticConst.FIELDID_CHANGE);
        fieldIds.add(StaticConst.FIELDID_PERCHANGE);
        fieldIds.add(StaticConst.FIELDID_TURNOVER);
        fieldIds.add(StaticConst.FIELDID_NOOFTRANSACTION);
        fieldIds.add(StaticConst.FIELDID_VOLUME);
        fieldIds.add(StaticConst.FIELDID_CLOSE);
        fieldIds.add(StaticConst.FIELDID_OPEN);
        fieldIds.add(StaticConst.FIELDID_HIGH);
        fieldIds.add(StaticConst.FIELDID_LOW);
        fieldIds.add(StockInfo.BIDVOLUME);
        fieldIds.add(StockInfo.ASKVOLUME);
        fieldIds.add(StaticConst.FIELDID_SUMMARYQUEUE);
        fieldIds.add(StaticConst.FIELDID_52WKHIGH);
        fieldIds.add(StaticConst.FIELDID_52WKLOW);
        fieldIds.add(StaticConst.FIELDID_EVENTREMINDER);
        fieldIds.add(StaticConst.FIELDID_AVAILABLETRADINGDAY);
        fieldIds.add(StaticConst.FIELDID_LASTTRADINGDATE);
        fieldIds.add(StaticConst.FIELDID_SUSPENDREMINDER);
        fieldIds.add(StaticConst.FIELDID_VCM_TRIGGER);
        
        fieldIds.add(StaticConst.FIELDID_PREFIXGBNAME);
        fieldIds.add(StaticConst.FIELDID_CURRENCY);
        fieldIds.add(StaticConst.FIELDID_ASHARE_UPLIMIT);
        fieldIds.add(StaticConst.FIELDID_ASHARE_DOWNLIMIT);

        fieldIds.add("U_AveragePrice");
        fieldIds.add("U_HoldingShares");
        fieldIds.add("U_Cost");
        fieldIds.add("U_MarketValue");
        fieldIds.add("U_ProfitLoss");
        fieldIds.add(StockInfo.PROFITLOSSPER);
        fieldIds.add("U_HandingFee");
        fieldIds.add("U_TransDate");
        fieldIds.add("U_Remarks");

        formatMethodMap.put(StaticConst.FIELDID_CODE, "formatCode");
        formatMethodMap.put(StaticConst.FIELDID_ASK, "priceFormat,3");
        formatMethodMap.put(StaticConst.FIELDID_BID, "priceFormat,3");
        formatMethodMap.put(StaticConst.FIELDID_NAMETCHI, null);
        formatMethodMap.put(StaticConst.FIELDID_NAMEENG, null);
        formatMethodMap.put(StaticConst.FIELDID_NOMINAL, "priceFormat,3");
        formatMethodMap.put(StaticConst.FIELDID_CHANGE, "priceFormatWithSignNoComma,3");
        formatMethodMap.put(StaticConst.FIELDID_PERCHANGE, "percentFormatEx,3");
        formatMethodMap.put(StaticConst.FIELDID_TURNOVER, "bigNumVolumeFormat");
        formatMethodMap.put(StaticConst.FIELDID_NOOFTRANSACTION, "bigNumVolumeFormat");
        formatMethodMap.put(StaticConst.FIELDID_VOLUME, "bigNumVolumeFormat");
        formatMethodMap.put(StaticConst.FIELDID_CLOSE, "priceFormat,3");
        formatMethodMap.put(StaticConst.FIELDID_OPEN, "priceFormat,3");
        formatMethodMap.put(StaticConst.FIELDID_HIGH, "priceFormat,3");
        formatMethodMap.put(StaticConst.FIELDID_LOW, "priceFormat,3");
        formatMethodMap.put(StaticConst.FIELDID_UPLIMIT, "priceFormat,3");
        formatMethodMap.put(StaticConst.FIELDID_DOWNLIMIT, "priceFormat,3");
        formatMethodMap.put(StaticConst.FIELDID_EVENTREMINDER, "eventReminder");
        formatMethodMap.put(StaticConst.FIELDID_AVAILABLETRADINGDAY, "availableTradingDay");
        formatMethodMap.put(StaticConst.FIELDID_LASTTRADINGDATE, "lastTradingDate");
        formatMethodMap.put(StaticConst.FIELDID_SUSPENDREMINDER, "suspendReminder");
        formatMethodMap.put(StaticConst.FIELDID_VCM_TRIGGER, StaticConst.FIELDID_VCM_TRIGGER);
        formatMethodMap.put(StaticConst.FIELDID_PREFIXGBNAME, "prefixGBName");

        formatMethodMap.put("U_AveragePrice", "priceFormat,3");
        formatMethodMap.put("U_HoldingShares", "bigNumVolumeFormat");
        formatMethodMap.put("U_Cost", "bigNumVolumeFormat");
        formatMethodMap.put("U_MarketValue", "bigNumVolumeFormat");
        formatMethodMap.put("U_ProfitLoss", "bigNumVolumeFormat");
        formatMethodMap.put(StockInfo.PROFITLOSSPER, "percentFormatEx,2");
        formatMethodMap.put("U_HandingFee", "priceFormat,3");
        formatMethodMap.put("U_TransDate", null);
        formatMethodMap.put("U_Remarks", null);
        formatMethodMap.put(StockInfo.BIDVOLUME, "bigNumVolumeFormatEx");
        formatMethodMap.put(StockInfo.ASKVOLUME, "bigNumVolumeFormatEx");

        ashareStkEventReminder.put("N", "AShare_EventRemainder_N");
        ashareStkEventReminder.put("XR", "AShare_EventRemainder_XR");
        ashareStkEventReminder.put("XD", "AShare_EventRemainder_XD");
        ashareStkEventReminder.put("DR", "AShare_EventRemainder_DR");
        ashareStkEventReminder.put("PT", "AShare_EventRemainder_PT");
        ashareStkEventReminder.put("S*ST", "AShare_EventRemainder_S_ST");
        ashareStkEventReminder.put("SST", "AShare_EventRemainder_SST");
        ashareStkEventReminder.put("*ST", "AShare_EventRemainder__ST");
        ashareStkEventReminder.put("ST", "AShare_EventRemainder_ST");
        ashareStkEventReminder.put("S", "AShare_EventRemainder_S");
        ashareStkEventReminder.put("NST", "AShare_EventRemainder_NST");
    }

    public Object getValue(String key) {
        if (fieldToValueMap.get(key) instanceof LimitUDStruct) {
            return ((LimitUDStruct) fieldToValueMap.get(key)).getLimPrice();
        } else {
            return fieldToValueMap.get(key);
        }
    }

    public Object getShowValue(String key) {
        return fieldToValueMap.get("show_" + key);
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
        setValue(StaticConst.FIELDID_CODE, code);
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public int getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(int orderNo) {
        this.orderNo = orderNo;
    }

    public Set<String> getFieldIds() {
        return fieldIds;
    }

    public static void setFieldIds(Set<String> fieldIds) {
        StockInfo.fieldIds = fieldIds;
    }

    public Map<String, String> getFormatMethodMap() {
        return formatMethodMap;
    }

    public boolean is52WkHigh() {
        Double highNominal = (Double) this.getValue(StaticConst.FIELDID_HIGH);
        Double wkHigh52 = (Double) this.getValue(StaticConst.FIELDID_52WKHIGH);
        if ((highNominal != null) && (wkHigh52 != null) && (highNominal > wkHigh52)) {
            return true;
        }
        return false;
    }

    public boolean is52WkLow() {
        Double lowNominal = (Double) this.getValue(StaticConst.FIELDID_LOW);
        Double wkLow52 = (Double) this.getValue(StaticConst.FIELDID_52WKLOW);
        if ((lowNominal != null) && (wkLow52 != null) && (lowNominal < wkLow52)) {
            return true;
        }
        return false;
    }

    public String getEventReminderMessage() {
        String result = "";
        String eventMessage_HK = (String) this.getShowValue(StaticConst.FIELDID_EVENTREMINDER);
        String eventMessage_SH = (String) this.getShowValue(StaticConst.FIELDID_PREFIXGBNAME);
        Long warrCBBCavailableTradingDay = (Long) this.getShowValue(StaticConst.FIELDID_AVAILABLETRADINGDAY); // only
        // for
        // Warrrnat/CBBC
        String code = (String) this.getValue(StaticConst.FIELDID_CODE);
        int secType = Util.getSecType(code);
        boolean isStock = (secType == DataLoadScreen.SEC_TYPE_STOCK);
        boolean isAShare = StaticDataController.isAShareCode(code);
        boolean isSuspend = this.isSuspendStock();
        boolean isVCM_Trigger = this.isVCM_Trigger();
        
        if (isStock) {
            if (isSuspend) {
                result = ResManager.getText("SingleQuoteScreen.Stk_Suspend_Event");
            }else if (isVCM_Trigger) {
                result = "" + ResManager.getText("SingleQuoteScreen.Stk_VCM_Event");
//                if(ResManager.getLanguage() == ResManager.ENG){
//                	result += " ";
//                }
            }else if (!isAShare && eventMessage_HK != null) {
                result = eventMessage_HK;
            } else if (isAShare && eventMessage_SH != null) {
                result = ResManager.getText(ashareStkEventReminder.get(eventMessage_SH));
            }
        } else {
            if (warrCBBCavailableTradingDay != null) {
                String lastTradingDate = (String) this.getShowValue(StaticConst.FIELDID_LASTTRADINGDATE);
                boolean isExpired = GeneralUtilities.isWarrCBBCEventReminderExpired(lastTradingDate);
                if (!isExpired) {
                    if ((warrCBBCavailableTradingDay.intValue() < 5) && warrCBBCavailableTradingDay.intValue() >= 0) {
                        eventMessage_HK = GeneralUtilities.getWarrCBBCEventReminderMessage(warrCBBCavailableTradingDay
                                .intValue());
                        result = eventMessage_HK;
                    }
                }
            }
        }
        return result;
    }

    public boolean isSuspendStock() {
        boolean result = false;
        String suspendReminder = (String) this.getShowValue(StaticConst.FIELDID_SUSPENDREMINDER);
        String code = (String) this.getValue(StaticConst.FIELDID_CODE);
        int secType = Util.getSecType(code);
        boolean isStock = (secType == DataLoadScreen.SEC_TYPE_STOCK);
        if (suspendReminder != null) {
            try {
                int tempValue = Integer.parseInt(suspendReminder);
                if ((tempValue == 1) && (isStock)) {
                    result = true;
                }
            } catch (NumberFormatException ne) {
                result = false;
            }
        }
        return result;

    }

    public boolean isVCM_Trigger() {
        String vcm = (String) this.getShowValue(StaticConst.FIELDID_VCM_TRIGGER);
        return vcm!= null && vcm.length() > 0;
    }
    
    public String getWebLinkKey() {
        String key = null;// highLight
        Object tempObj = this.getValue(StaticConst.FIELDID_EVENTREMINDER);
        int suspendStatus = 0;
        boolean isSuspendER = false;
        boolean isExpireER = false;

        String code = (String) this.getValue(StaticConst.FIELDID_CODE);
        int secType = Util.getSecType(code);
        boolean isStock = (secType == DataLoadScreen.SEC_TYPE_STOCK);
        boolean isAShare = StaticDataController.isAShareCode(code);
        if (isStock) {
            if (this.getValue(StaticConst.FIELDID_SUSPENDREMINDER) != null) {
                suspendStatus = Integer.parseInt((String) this.getValue(StaticConst.FIELDID_SUSPENDREMINDER));
            }
            if (suspendStatus == 1) {
                isSuspendER = true;
            } else {
                isSuspendER = false;
            }
        } else {
            String lastTradingDate = (String) this.getShowValue(StaticConst.FIELDID_LASTTRADINGDATE);
            Long warrCBBCavailableTradingDay = (Long) this.getShowValue(StaticConst.FIELDID_AVAILABLETRADINGDAY);

            boolean isExpired = GeneralUtilities.isWarrCBBCEventReminderExpired(lastTradingDate);

            if (!isExpired) {
                if ((warrCBBCavailableTradingDay.intValue() < 5) && warrCBBCavailableTradingDay.intValue() >= 0) {
                    isExpireER = true;
                } else {
                    isExpireER = false;
                }
            }
        }
        if ((isSuspendER || isExpireER  || this.isVCM_Trigger())
                || (isAShare && this.getEventReminderMessage() != null && !"".equals(this.getEventReminderMessage()))) {
            key = StockInfo.TO_QUOTE; // link to SQ or multi-Q top
        } else {
            if (tempObj != null) {
                String[] tempArray = null;
                tempArray = ((String) tempObj).split("\\|");
                if ((tempArray != null) && (tempArray.length == 3)) {
                    int type = Integer.valueOf(tempArray[1]);
                    if (type == EventReminderStruct.EX_DATE) {
                        key = StaticConst.URL_CI_DIVIDEND;
                    } else if (type == EventReminderStruct.PAYABLE_DATE) {
                        key = StaticConst.URL_CI_DIVIDEND;
                    } else if (type == EventReminderStruct.DIVIDEND_DATE) {
                        key = StaticConst.URL_CI_DIVIDEND;
                    } else if (type == EventReminderStruct.RESULT_DATE) {
                        key = StaticConst.URL_CI_EVENT_REMINDER;
                    }
                }
            }
        }
        return key;
    }
}
