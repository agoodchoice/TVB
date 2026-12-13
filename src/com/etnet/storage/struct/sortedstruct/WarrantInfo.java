package com.etnet.storage.struct.sortedstruct;

import java.util.HashMap;
import java.util.Map;

import com.etnet.ui.ResManager;

public class WarrantInfo implements SortedStruct {
    private String code;
    private String name;
    private Double nominal;
    private Double chg;
    private Double percentChg;
    private Long turnover;
    private Long noOfTran;
    private Double bid;
    private Double ask;
    private Double strikePrice;
    private Double percentPrem;
    private Double IV;
    private Double EGratio;
    private Double moneyness;
    private Integer availableTrDay;

    private S_String s_Code;

    private S_String s_Name;
    private S_Double s_Nominal;
    private S_Double s_Chg;
    private S_Double s_PercentChg;
    private S_Long s_Turnover;
    private S_Long s_NoOfTran;
    private S_Double s_Bid;
    private S_Double s_Ask;
    private S_Double s_StrikePrice;
    private S_Double s_PercentPrem;
    private S_Double s_IV;
    private S_Double s_EGratio;
    private S_Double s_Moneyness;
    private S_Integer s_AvailableTrDay;

    /** The map is for mapping the relationship of fieldIDs and the datastruct in this struct */
    Map<Object, MyComparable> fieldMap;

    public WarrantInfo() {
        initSortObject();
    }
    
    public String toString() {
    	return this.s_Code.getValue() + "--" +  this.s_Turnover;
    }
    
    private void initSortObject() {
        fieldMap = new HashMap();
        ResManager resManger = ResManager.getInstance();
        String fieldID = null;
        fieldID = resManger.getFieldID("code");
        s_Code = new S_String();
        fieldMap.put(fieldID, s_Code);
        fieldID = resManger.getFieldID("nameTChi");
        s_Name = new S_String();
        fieldMap.put(fieldID, s_Name);
        fieldID = resManger.getFieldID("nominal");
        s_Nominal = new S_Double();
        fieldMap.put(fieldID, s_Nominal);
        fieldID = resManger.getFieldID("change");
        s_Chg = new S_Double();
        fieldMap.put(fieldID, s_Chg);
        fieldID = resManger.getFieldID("perChange");
        s_PercentChg = new S_Double();
        fieldMap.put(fieldID, s_PercentChg);
        fieldID = resManger.getFieldID("turnover");
        s_Turnover = new S_Long();
        fieldMap.put(fieldID, s_Turnover);
        fieldID = resManger.getFieldID("noOfTransaction");
        s_NoOfTran = new S_Long();
        fieldMap.put(fieldID, s_NoOfTran);
        fieldID = resManger.getFieldID("bid");
        s_Bid = new S_Double();
        fieldMap.put(fieldID, s_Bid);
        fieldID = resManger.getFieldID("ask");
        s_Ask = new S_Double();
        fieldMap.put(fieldID, s_Ask);
        fieldID = resManger.getFieldID("exercsePrice");
        s_StrikePrice = new S_Double();
        fieldMap.put(fieldID, s_StrikePrice);
        fieldID = resManger.getFieldID("perPremium");
        s_PercentPrem = new S_Double();
        fieldMap.put(fieldID, s_PercentPrem);
        fieldID = resManger.getFieldID("perIV");
        s_IV = new S_Double();
        fieldMap.put(fieldID, s_IV);
        fieldID = resManger.getFieldID("effectiveGearingRatio");
        s_EGratio = new S_Double();
        fieldMap.put(fieldID, s_EGratio);
        fieldID = resManger.getFieldID("nameTChi");
        s_Moneyness = new S_Double(fieldID);
        fieldMap.put(fieldID, s_Moneyness);
        fieldID = resManger.getFieldID("availableTradingDay");
        s_AvailableTrDay = new S_Integer();
        fieldMap.put(fieldID, s_AvailableTrDay);
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
        this.s_Code.setValue(code);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.s_Name.setValue(name);
    }

    public Double getNominal() {
        return nominal;
    }

    public void setNominal(Double nominal) {
        this.nominal = nominal;
        this.s_Nominal.setValue(nominal);
    }

    public Double getChg() {
        return chg;
    }

    public void setChg(Double chg) {
        this.chg = chg;
        this.s_Chg.setValue(chg);
    }

    public Double getPercentChg() {
        return percentChg;
    }

    public void setPercentChg(Double percentChg) {
        this.percentChg = percentChg;
        this.s_PercentChg.setValue(percentChg);
    }

    public Long getTurnover() {
        return turnover;
    }

    public void setTurnover(Long turnover) {
        this.turnover = turnover;
        this.s_Turnover.setValue(turnover);
    }

    public Long getNoOfTran() {
        return noOfTran;
    }

    public void setNoOfTran(Long noOfTran) {
        this.noOfTran = noOfTran;
        this.s_NoOfTran.setValue(noOfTran);
    }

    public Double getBid() {
        return bid;
    }

    public void setBid(Double bid) {
        this.bid = bid;
        this.s_Bid.setValue(bid);
    }

    public Double getAsk() {
        return ask;
    }

    public void setAsk(Double ask) {
        this.ask = ask;
        this.s_Ask.setValue(ask);
    }

    public Double getStrikePrice() {
        return strikePrice;
    }

    public void setStrikePrice(Double strikePrice) {
        this.strikePrice = strikePrice;
        this.s_StrikePrice.setValue(strikePrice);
    }

    public Double getPercentPrem() {
        return percentPrem;
    }

    public void setPercentPrem(Double percentPrem) {
        this.percentPrem = percentPrem;
        this.s_PercentPrem.setValue(percentPrem);
    }

    public Double getIV() {
        return IV;
    }

    public void setIV(Double iv) {
        this.IV = iv;
        this.s_IV.setValue(iv);
    }

    public Double getEGratio() {
        return EGratio;
    }

    public void setEGratio(Double gratio) {
        this.EGratio = gratio;
        this.s_EGratio.setValue(EGratio);
    }

    public Double getMoneyness() {
        return moneyness;
    }

    public void setMoneyness(Double moneyness) {
        this.moneyness = moneyness;
        this.s_Moneyness.setValue(moneyness);
    }

    public Integer getAvailableTrDay() {
        return availableTrDay;
    }

    public void setAvailableTrDay(Integer availableTrDay) {
        this.availableTrDay = availableTrDay;
        this.s_AvailableTrDay.setValue(availableTrDay);
    }

    public Map getFieldMap() {
        return this.fieldMap;
    }

    public MyComparable getData(String fieldID) {
        return fieldMap.get(fieldID);
    }

    public boolean isNull(String fieldID) {
        Object boj = fieldMap.get(fieldID);
        return boj == null;
    }
}
