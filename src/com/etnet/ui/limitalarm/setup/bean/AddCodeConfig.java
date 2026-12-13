package com.etnet.ui.limitalarm.setup.bean;

public class AddCodeConfig {

    private int order;
    private String code;
    private String bid;
    private String ask;
    private String change;
    private String percentChange;
    private String volume;
    private String quantityLast;
    private String change2CallPrice;
    private String user;
    private String turnover;
    private String minLast;
    private String maxLast;

    public String getMinLast() {
        return minLast;
    }

    public void setMinLast(String minLast) {
        this.minLast = minLast;
    }

    public String getMaxLast() {
        return maxLast;
    }

    public void setMaxLast(String maxLast) {
        this.maxLast = maxLast;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getBid() {
        return bid;
    }

    public void setBid(String bid) {
        this.bid = bid;
    }

    public String getAsk() {
        return ask;
    }

    public void setAsk(String ask) {
        this.ask = ask;
    }

    public String getChange() {
        return change;
    }

    public void setChange(String change) {
        this.change = change;
    }

    public String getPercentChange() {
        return percentChange;
    }

    public void setPercentChange(String percentChange) {
        this.percentChange = percentChange;
    }

    public String getVolume() {
        return volume;
    }

    public void setVolume(String string) {
        this.volume = string;
    }

    public String getQuantityLast() {
        return quantityLast;
    }

    public void setQuantityLast(String quantityLast) {
        this.quantityLast = quantityLast;
    }

    public String getChange2CallPrice() {
        return change2CallPrice;
    }

    public void setChange2CallPrice(String change2CallPrice) {
        this.change2CallPrice = change2CallPrice;
    }

    public String getTurnover() {
        return turnover;
    }

    public void setTurnover(String turnover) {
        this.turnover = turnover;
    }

    public String toString() {
        return "AddCodeConfig: <" + order + "," + code + "," + bid + "," + ask + "," + change + "," + percentChange
                + "," + volume + "," + quantityLast + "," + change2CallPrice + "," + user + "," + turnover + ">";
    }
}
