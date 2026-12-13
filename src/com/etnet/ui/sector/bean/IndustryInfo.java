package com.etnet.ui.sector.bean;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.fieldstruct.BuySellBarStruct;
import com.etnet.storage.struct.fieldstruct.PriceUDStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.translog.Util;

public class IndustryInfo {
    private String industryCode;
    private Double avgChange; // Added by Rocky

    private String industryENName;
    private String industryTCName;
    private String industrySCName;
    private PriceUDStruct upDownStockNum;
    private Long turnover;
    private Double perOfMarket;
    private Long lastDayTurnover;
    private Double lastDayPerOfMarket;
    private BuySellBarStruct buySellRatio;

    private int noOfShHK;

    public Double getAvgChange() {
        return avgChange;
    }

    public void setAvgChange(Double avgChange) {
        this.avgChange = avgChange;
    }

    public String getIndustryCode() {
        return industryCode;
    }

    public void setIndustryCode(String industryCode) {
        this.industryCode = industryCode;
        if (StaticDataController.isAShareIndustryCode(industryCode)) {
            industryENName = StaticDataController.getAShareIndustryName(industryCode, ResManager.ENG);
            industrySCName = StaticDataController.getAShareIndustryName(industryCode, ResManager.SC);
            industryTCName = StaticDataController.getAShareIndustryName(industryCode, ResManager.TC);
        } else {
            industryENName = Util.getIndustryName(industryCode, ResManager.ENG);
            industrySCName = Util.getIndustryName(industryCode, ResManager.SC);
            industryTCName = Util.getIndustryName(industryCode, ResManager.TC);
        }
    }

    public String getIndustryName() {
        if (ResManager.getLanguage() == ResManager.TC) {
            return industryTCName;
        } else if (ResManager.getLanguage() == ResManager.SC) {
            return industrySCName;
        } else {
            return industryENName;
        }
    }

    public PriceUDStruct getUpDownStockNum() {
        return upDownStockNum;
    }

    public void setUpDownStockNum(PriceUDStruct upDownStockNum) {
        this.upDownStockNum = upDownStockNum;
    }

    public Long getTurnover() {
        return turnover;
    }

    public void setTurnover(Long turnover) {
        this.turnover = turnover;
    }

    public Double getPerOfMarket() {
        return perOfMarket;
    }

    public void setPerOfMarket(Double perOfMarket) {
        this.perOfMarket = perOfMarket;
    }

    public Long getLastDayTurnover() {
        return lastDayTurnover;
    }

    public void setLastDayTurnover(Long lastDayTurnover) {
        this.lastDayTurnover = lastDayTurnover;
    }

    public Double getLastDayPerOfMarket() {
        return lastDayPerOfMarket;
    }

    public void setLastDayPerOfMarket(Double lastDayPerOfMarket) {
        this.lastDayPerOfMarket = lastDayPerOfMarket;
    }

    public BuySellBarStruct getBuySellRatio() {
        return buySellRatio;
    }

    public void setBuySellRatio(BuySellBarStruct buySellRatio) {
        this.buySellRatio = buySellRatio;
    }

    public String getIndustryENName() {
        return industryENName;
    }

    public void setIndustryENName(String industryENName) {
        this.industryENName = industryENName;
    }

    public String getIndustryTCName() {
        return industryTCName;
    }

    public void setIndustryTCName(String industryTCName) {
        this.industryTCName = industryTCName;
    }

    public String getIndustrySCName() {
        return industrySCName;
    }

    public void setIndustrySCName(String industrySCName) {
        this.industrySCName = industrySCName;
    }

    public String toString() {
        return industryENName + "(" + avgChange + ")";
    }

    public int getNoOfShHK() {
        return noOfShHK;
    }

    public void setNoOfShHK(int noOfShHK) {
        this.noOfShHK = noOfShHK;
    }
}
