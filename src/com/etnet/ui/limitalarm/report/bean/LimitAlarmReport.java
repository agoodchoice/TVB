package com.etnet.ui.limitalarm.report.bean;

import java.util.Date;

import com.etnet.ui.ResManager;

public class LimitAlarmReport {

    public static final int Alarm_Type_Bid = 0;
    public static final int Alarm_Type_Ask = 1;
    public static final int Alarm_Type_Change = 2;
    public static final int Alarm_Type_Change_Percent = 3;
    public static final int Alarm_Type_Volume = 4;
    public static final int Alarm_Type_Quantity_Last = 5;
    public static final int Alarm_Type_Change_Call_Price = 6;
    public static final int Alarm_Type_Turnover = 7;
    public static final int Alarm_Type_MaxLast = 8;
    public static final int Alarm_Type_MinLast = 9;

    private Date time;
    private String code;
    private int alarmTypeID;
    private Double price;
    private Long volume;
    private Double change;
    private Double percentChange;
    private Long quantityLast;
    private String transType;
    private Double change2CallPrice;
    private Long turnover;
    private Double minLast;
    private Double maxLast;

    public Double getMinLast() {
        return minLast;
    }

    public void setMinLast(Double minLast) {
        this.minLast = minLast;
    }

    public Double getMaxLast() {
        return maxLast;
    }

    public void setMaxLast(Double maxLast) {
        this.maxLast = maxLast;
    }

    public Long getTurnover() {
        return turnover;
    }

    public void setTurnover(Long turnover) {
        this.turnover = turnover;
    }

    public Date getTime() {
        return time;
    }

    public void setTime(Date time) {
        this.time = time;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public int getAlarmTypeID() {
        return alarmTypeID;
    }

    public String getAlarmTypeStringValue() {
        switch (alarmTypeID) {
        case Alarm_Type_Bid:
            return Type_Bid_Name;
        case Alarm_Type_Ask:
            return Type_Ask_Name;
        case Alarm_Type_Change:
            return Type_Change_Name;
        case Alarm_Type_Change_Percent:
            return Type_Change_Percent_Name;
        case Alarm_Type_Volume:
            return Type_Volume_Name;
        case Alarm_Type_Turnover:
            return Type_Turnover_Name;
        case Alarm_Type_Quantity_Last:
            return Type_Quantity_Last_Name;
        case Alarm_Type_Change_Call_Price:
            return Type_Change_Call_Price_Name;
        case Alarm_Type_MaxLast:
            return Type_Max_Last_Name;
        case Alarm_Type_MinLast:
            return Type_Min_Last_Name;
        }
        return "";
    }

    public void setAlarmTypeID(int alarmTypeID) {
        this.alarmTypeID = alarmTypeID;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Long getVolume() {
        return volume;
    }

    public void setVolume(Long volume) {
        this.volume = volume;
    }

    public Double getChange() {
        return change;
    }

    public void setChange(Double change) {
        this.change = change;
    }

    public Double getPercentChange() {
        return percentChange;
    }

    public void setPercentChange(Double percentChange) {
        this.percentChange = percentChange;
    }

    public Long getQuantityLast() {
        return quantityLast;
    }

    public void setQuantityLast(Long quantityLast) {
        this.quantityLast = quantityLast;
    }

    public String getTransType() {
        return transType;
    }

    public void setTransType(String transType) {
        this.transType = transType;
    }

    public Double getChange2CallPrice() {
        return change2CallPrice / 100.0d;
    }

    public void setChange2CallPrice(Double change2CallPrice) {
        this.change2CallPrice = change2CallPrice;
    }

    public String toString() {
        return "Report: <" + code + ", " + getAlarmTypeStringValue() + ", " + price + ", " + volume + ", "
                + this.quantityLast + ", " + change2CallPrice + ">";
    }

    private static String Type_Bid_Name;
    private static String Type_Ask_Name;
    private static String Type_Change_Name;
    private static String Type_Change_Percent_Name;
    private static String Type_Volume_Name;
    private static String Type_Turnover_Name;
    private static String Type_Quantity_Last_Name;
    private static String Type_Change_Call_Price_Name;
    private static String Type_Max_Last_Name;
    private static String Type_Min_Last_Name;

    public static void setText() {
        Type_Bid_Name = ResManager.getText("LimitAlarm.report_typeBid");
        Type_Ask_Name = ResManager.getText("LimitAlarm.report_typeAsk");
        Type_Change_Name = ResManager.getText("LimitAlarm.report_typeChg");
        Type_Change_Percent_Name = ResManager.getText("LimitAlarm.report_typePctChg");
        Type_Volume_Name = ResManager.getText("LimitAlarm.report_typeVolume");
        Type_Quantity_Last_Name = ResManager.getText("LimitAlarm.report_typeTransQuantity");
        Type_Change_Call_Price_Name = ResManager.getText("LimitAlarm.report_typeCallPriceChg");
        Type_Turnover_Name = ResManager.getText("LimitAlarm.report_typeTurnover");
        Type_Max_Last_Name = ResManager.getText("LimitAlarm.setup_tableMaxLast");
        Type_Min_Last_Name = ResManager.getText("LimitAlarm.setup_tableMinLast");
    }
}
