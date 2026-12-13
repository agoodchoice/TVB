package com.etnet.ui.portfolio.summary.bean;

public class PortfolioInfo {
    Integer code;
    String name;
    Double totalMarketValue = 0d;
    Double profitLoss = 0d;
    Double perProfitLoss = 0d;
    Double totalCost = 0d;
    Double totalHandFee = 0d;

    public Double getTotalHandFee() {
        return totalHandFee;
    }

    public void setTotalHandFee(Double totalHandFee) {
        this.totalHandFee = totalHandFee;
    }

    public void clear() {
        totalMarketValue = 0d;
        profitLoss = 0d;
        perProfitLoss = 0d;
        totalCost = 0d;
        totalHandFee = 0d;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getTotalMarketValue() {
        return totalMarketValue;
    }

    public void setTotalMarketValue(Double totalMarketValue) {
        this.totalMarketValue = totalMarketValue;
    }

    public Double getProfitLoss() {
        return profitLoss;
    }

    public void setProfitLoss(Double profitLoss) {
        this.profitLoss = profitLoss;
    }

    public Double getPerProfitLoss() {
        return perProfitLoss;
    }

    public void setPerProfitLoss(Double perProfitLoss) {
        this.perProfitLoss = perProfitLoss;
    }

    public Double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(Double totalCost) {
        this.totalCost = totalCost;
    }
}
