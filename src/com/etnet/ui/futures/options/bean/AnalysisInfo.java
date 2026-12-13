package com.etnet.ui.futures.options.bean;

public class AnalysisInfo {

    private boolean flag = false;
    private Float futurePrice;
    private Float expiryDay;

    public boolean isFlag() {
        return flag;
    }

    public void setFlag(boolean flag) {
        this.flag = flag;
    }

    public Float getFuturePrice() {
        return futurePrice;
    }

    public void setFuturePrice(Float futurePrice) {
        this.futurePrice = futurePrice;
    }

    public Float getExpiryDay() {
        return expiryDay;
    }

    public void setExpiryDay(Float expiryDay) {
        this.expiryDay = expiryDay;
    }

    public void clear() {
        flag = false;
        futurePrice = null;
        expiryDay = null;
    }
}
