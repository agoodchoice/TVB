package com.etnet.ui.sector.bean;

import java.util.Map;

import com.etnet.client.StaticConst;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.translog.Util;

public class AShareStockInfo {
    String realCode;
    String showCode;
    Double nominal;
    Double upLimitPrice;
    Double downLimitPrice;
    
    Double perChange;
    Long turnover;
    Double premiumPrice;
    int limitCase;

    public Double getUpLimitPrice() {
        return upLimitPrice;
    }

    public void setUpLimitPrice(Double upLimitPrice) {
        this.upLimitPrice = upLimitPrice;
    }

    public Double getDownLimitPrice() {
        return downLimitPrice;
    }

    public void setDownLimitPrice(Double downLimitPrice) {
        this.downLimitPrice = downLimitPrice;
    }

    public String getRealCode() {
        return realCode;
    }

    public void setRealCode(String realCode) {
        this.realCode = realCode;
    }

    public String getShowCode() {
        return showCode;
    }

    public void setShowCode(String showCode) {
        this.showCode = showCode;
    }

    public Double getNominal() {
        return nominal;
    }

    public void setNominal(Double nominal) {
        this.nominal = nominal;
    }

    public Double getPerChange() {
        return perChange;
    }

    public void setPerChange(Double perChange) {
        this.perChange = perChange;
    }

    public Long getTurnover() {
        return turnover;
    }

    public void setTurnover(Long turnover) {
        this.turnover = turnover;
    }

    public Double getPremiumPrice() {
        return premiumPrice;
    }

    public void setPremiumPrice(Double premiumPrice) {
        this.premiumPrice = premiumPrice;
    }

    public int getLimitCase() {
        return limitCase;
    }

    public void setLimitCase(int limitCase) {
        this.limitCase = limitCase;
    }

    public static final int UPLIMITCASE = 1;
    public static final int DOWNLIMITCASE = -1;
    public static final int NORMALCASE = 0;

    public boolean update(QuoteStruct struct) {
    	boolean isNominalChanged = false;
        Map<String, Object> map = struct.getFieldValueMap();
        Double nominal = (Double) map.get(ResManager.getFieldID("nominal"));
        if (nominal != null) {
            this.nominal = nominal;
            isNominalChanged = true;
        }
        Double perChange = (Double) map.get(ResManager.getFieldID("perChange"));
        if (perChange != null) {
            this.perChange = perChange / 100;
        }
        Long turnover = (Long) map.get(ResManager.getFieldID("turnover"));
        if (turnover != null) {
            this.turnover = turnover;
        }
        Double premiumPrice = (Double) map.get(ResManager.getFieldID("Premium"));
        if (premiumPrice != null) {
            this.premiumPrice = premiumPrice / 100;
        }
        Double aShareUpLimit = (Double) map.get(StaticConst.FIELDID_ASHARE_UPLIMIT);
        Double aShareDownLimit = (Double) map.get(StaticConst.FIELDID_ASHARE_DOWNLIMIT);
        if (aShareUpLimit != null) {
            try {
                upLimitPrice = Double.valueOf(Util.priceFormat(aShareUpLimit, 2, Util.NORMALNEGATIVESIGN, false));
            } catch (NumberFormatException e) {
                upLimitPrice = null;
            }
        }
        if (aShareDownLimit != null) {
            // downLimitPrice = aShareDownLimitStruct.getLimPrice();
            try {
                downLimitPrice = Double.valueOf(Util.priceFormat(aShareDownLimit, 2, Util.NORMALNEGATIVESIGN, false));
            } catch (NumberFormatException e) {
                downLimitPrice = null;
            }
        }

        // if (this.nominal != null && this.upLimitPrice != null && this.nominal >= this.upLimitPrice)
        // this.limitCase = UPLIMITCASE;
        // else if (this.nominal != null && this.downLimitPrice != null && this.nominal <= this.downLimitPrice)
        // this.limitCase = DOWNLIMITCASE;
        // else
        // this.limitCase = NORMALCASE;
        if (this.nominal != null && this.upLimitPrice != null && (this.nominal + 0.0001) >= this.upLimitPrice)
            this.limitCase = UPLIMITCASE;
        else if (this.nominal != null && this.downLimitPrice != null && this.nominal <= (this.downLimitPrice) + 0.0001)
            this.limitCase = DOWNLIMITCASE;
        else
            this.limitCase = NORMALCASE;
        
        return isNominalChanged;
    }

}
