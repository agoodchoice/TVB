package com.etnet.ui.sector.bean;

import java.util.Map;

import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;

public class ADRPerformanceInfo {
    String adrCode;
    String ratio;
    Double closingPrice;
    Double perChange;
    Double premiumPrice;
    boolean updateADR = false;
    boolean isADRDataEmpty = true;

    public boolean isUpdateADR() {
        return updateADR;
    }

    public void setUpdateADR(boolean updateADR) {
        this.updateADR = updateADR;
    }

    public boolean isUpdateAShare() {
        return updateAShare;
    }

    public void setUpdateAShare(boolean updateAShare) {
        this.updateAShare = updateAShare;
    }

    boolean updateAShare = false;

    public String getAdrCode() {
        return adrCode;
    }

    public void setAdrCode(String adrCode) {
        this.adrCode = adrCode;
    }

    public String getRatio() {
        return ratio;
    }

    public void setRatio(String ratio) {
        this.ratio = ratio;
    }

    public Double getClosingPrice() {
        return closingPrice;
    }

    public void setClosingPrice(Double closingPrice) {
        this.closingPrice = closingPrice;
    }

    public Double getPerChange() {
        return perChange;
    }

    public void setPerChange(Double perChange) {
        this.perChange = perChange;
    }

    public Double getPremiumPrice() {
        return premiumPrice;
    }

    public void setPremiumPrice(Double premiumPrice) {
        this.premiumPrice = premiumPrice;
    }

    public boolean update(QuoteStruct struct) {
        Map<String, Object> map = struct.getFieldValueMap();
        Double closingPrice = (Double) map.get(ResManager.getFieldID("ADRCloseHKD"));
        if (closingPrice != null) {
            this.closingPrice = closingPrice;
            this.isADRDataEmpty = false;
            // System.err.println("code=" + struct.getCode() + "\t ADRCloseHKD=" + this.closingPrice);
        }
        Double perChange = (Double) map.get(ResManager.getFieldID("ADRPerChg"));
        if (perChange != null) {
            this.perChange = perChange / 100;
            this.isADRDataEmpty = false;
        }
        Double premiumPrice = (Double) map.get(ResManager.getFieldID("Premium"));
        if (premiumPrice != null) {
            // this.premiumPrice = premiumPrice;
            this.premiumPrice = premiumPrice / 100;
            this.isADRDataEmpty = false;
        }

        return this.isADRDataEmpty;
    }
}
