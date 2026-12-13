package com.etnet.ui.sector.bean;

import com.etnet.storage.struct.fieldstruct.BuySellBarStruct;
import com.etnet.ui.ResManager;

public class StockInfo {
	private static final String profInvtorFlag = "P";
    private String code;
    private String enName;
    private String scName;
    private String tcName;
    private String stockName;
    private Double nominal;
    private Double stockChange;
    private Double stockChangePercent;
    private BuySellBarStruct barStruct;
    private Long turnover;
    private Double highNominal;
    private Double lowNominal;
    private Double wkHigh52;
    private Double wkLow52;
    private Long marketCap;
    private Double peRatio;

    private String stockConnectShType;
    private String eventReminder;
    private String profInvtor = "";

    private String stockConnectSzType = "";
    
    public String getStockConnectSZType() {
		return stockConnectSzType;
	}

	public void setStockConnectSZType(String stockConnectSzType) {
	   this. stockConnectSzType = stockConnectSzType;
	}

    public boolean IsProfInvtor() {
		return profInvtorFlag.equalsIgnoreCase(this.profInvtor);
	}

	public void setProfInvtor(String profInvtor) {
		this.profInvtor = profInvtor;
	}

	public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        String name = null;
        int lang = ResManager.getLanguage();
        if (lang == ResManager.TC) {
            name = this.getTcName();
            if ((name == null) || ((name.trim().equalsIgnoreCase("")))) {
                name = this.getEnName();
            }
        } else if (lang == ResManager.SC) {
            name = this.getScName();
            if ((name == null) || ((name.trim().equalsIgnoreCase("")))) {
                name = this.getEnName();
            }
        } else if (lang == ResManager.ENG) {
            name = this.getEnName();
        }

        if (name == null) {
            name = "";
        }
        return name;
    }

    public boolean is52WkHigh() {
        if ((highNominal != null) && (wkHigh52 != null) && (highNominal > wkHigh52)) {
            return true;
        }
        return false;
    }

    public boolean is52WkLow() {
        if ((lowNominal != null) && (wkLow52 != null) && (lowNominal < wkLow52)) {
            return true;
        }
        return false;
    }

    public String getEnName() {
        return enName;
    }

    public void setEnName(String enName) {
        this.enName = enName;
    }

    public String getScName() {
        return scName;
    }

    public void setScName(String scName) {
        this.scName = scName;
    }

    public String getTcName() {
        return tcName;
    }

    public void setTcName(String tcName) {
        this.tcName = tcName;
    }

    public String getStockName() {
        return stockName;
    }

    public void setStockName(String stockName) {
        this.stockName = stockName;
    }

    public Double getNominal() {
        return nominal;
    }

    public void setNominal(Double nominal) {
        this.nominal = nominal;
    }

    public Double getStockChange() {
        return stockChange;
    }

    public void setStockChange(Double stockChange) {
        this.stockChange = stockChange;
    }

    public Double getStockChangePercent() {
        return stockChangePercent;
    }

    public void setStockChangePercent(Double stockChangePercent) {
        this.stockChangePercent = stockChangePercent;
    }

    public BuySellBarStruct getBarStruct() {
        return barStruct;
    }

    public void setBarStruct(BuySellBarStruct barStruct) {
        this.barStruct = barStruct;
    }

    public Long getTurnover() {
        return turnover;
    }

    public void setTurnover(Long turnover) {
        this.turnover = turnover;
    }

    public Double getHighNominal() {
        return highNominal;
    }

    public void setHighNominal(Double highNominal) {
        this.highNominal = highNominal;
    }

    public Double getLowNominal() {
        return lowNominal;
    }

    public void setLowNominal(Double lowNominal) {
        this.lowNominal = lowNominal;
    }

    public Double getWkHigh52() {
        return wkHigh52;
    }

    public void setWkHigh52(Double wkHigh52) {
        this.wkHigh52 = wkHigh52;
    }

    public Double getWkLow52() {
        return wkLow52;
    }

    public void setWkLow52(Double wkLow52) {
        this.wkLow52 = wkLow52;
    }

    public Long getMarketCap() {
        return marketCap;
    }

    public void setMarketCap(Long marketCap) {
        this.marketCap = marketCap;
    }

    public Double getPeRatio() {
        return peRatio;
    }

    public void setPeRatio(Double peRatio) {
        this.peRatio = peRatio;
    }

    public String getStockConnectSHType() {
        return stockConnectShType;
    }

    public void setStockConnectSHType(String stockConnectShType) {
        this.stockConnectShType = stockConnectShType;
    }

    public String getEventReminder() {
        return eventReminder;
    }

    public void setEventReminder(String eventReminder) {
        this.eventReminder = eventReminder;
    }

}
