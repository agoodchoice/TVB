package com.etnet.storage.struct.portfoliostruct;

public class PortStockInfo {
    private Integer post;
    private String stock;
    private String volume;
    private String avgPrice;
    private String handingFee;
    private String transDate;
    private String remarks;
    private String orderno;
    private String oldOrderNo;

    public String getOrderno() {
        return orderno;
    }

    public void setOrderno(String orderno) {
        this.orderno = orderno;
    }

    public Integer getPost() {
        return post;
    }

    public void setPost(Integer post) {
        this.post = post;
    }

    public String getStock() {
        return stock;
    }

    public void setStock(String stock) {
        this.stock = stock;
    }

    public String getVolume() {
        return volume;
    }

    public void setVolume(String volume) {
        this.volume = volume;
    }

    public String getAvgPrice() {
        return avgPrice;
    }

    public void setAvgPrice(String avgPrice) {
        this.avgPrice = avgPrice;
    }

    public String getHandingFee() {
        return handingFee;
    }

    public void setHandingFee(String handingFee) {
        this.handingFee = handingFee;
    }

    public String getTransDate() {
        return transDate;
    }

    public void setTransDate(String transDate) {
        this.transDate = transDate;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getOldOrderNo() {
        return oldOrderNo;
    }

    public void setOldOrderNo(String oldOrderNo) {
        this.oldOrderNo = oldOrderNo;
    }

    public String toString() {
        return "PortStockInfo: <PortfoCode=" + post + ", Stock=" + stock + ", Vol=" + volume + ", avgPrice=" + avgPrice
                + ", handleFee=" + handingFee + ", transDate=" + transDate + ", remarks=" + remarks + ", orderno="
                + orderno + ", oldOrderNo=" + oldOrderNo + ">";
    }

}
