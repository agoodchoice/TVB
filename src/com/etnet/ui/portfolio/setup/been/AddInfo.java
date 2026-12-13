package com.etnet.ui.portfolio.setup.been;

public class AddInfo {
    String code;
    Long volume;
    Double price;
    Double handFee;
    String transDate;
    boolean buyOrSell;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Long getVolume() {
        return volume;
    }

    public void setVolume(Long volume) {
        this.volume = volume;
    }

    public Double getHandFee() {
        return handFee;
    }

    public void setHandFee(Double handFee) {
        this.handFee = handFee;
    }

    public String getTransDate() {
        return transDate;
    }

    public void setTransDate(String transDate) {
        this.transDate = transDate;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public boolean isBuyOrSell() {
        return buyOrSell;
    }

    public void setBuyOrSell(boolean buyOrSell) {
        this.buyOrSell = buyOrSell;
    }
}
