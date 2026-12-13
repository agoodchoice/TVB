package com.etnet.storage.struct.fieldstruct;

import com.etnet.ui.ResManager;

//import com.etnet.client.bean.LangType;

public class DividendStruct {
    private String exDate;
    private String bookClosedFromDate;
    private String bookClosedToDate;
    private String payableDate;
    private String tcParticular;
    private String scParticular;
    private String enParticular;

    public String getExDate() {
        return exDate;
    }

    public void setExDate(String exDate) {
        this.exDate = exDate;
    }

    public String getBookClosedFromDate() {
        return bookClosedFromDate;
    }

    public void setBookClosedFromDate(String bookClosedFromDate) {
        this.bookClosedFromDate = bookClosedFromDate;
    }

    public String getBookClosedToDate() {
        return bookClosedToDate;
    }

    public void setBookClosedToDate(String bookClosedToDate) {
        this.bookClosedToDate = bookClosedToDate;
    }

    public String getPayableDate() {
        return payableDate;
    }

    public void setPayableDate(String payableDate) {
        this.payableDate = payableDate;
    }

    public String getTcParticular() {
        return tcParticular;
    }

    public void setTcParticular(String tcParticular) {
        this.tcParticular = tcParticular;
    }

    public String getScParticular() {
        return scParticular;
    }

    public void setScParticular(String scParticular) {
        this.scParticular = scParticular;
    }

    public String getEnParticular() {
        return enParticular;
    }

    public void setEnParticular(String enPparticular) {
        this.enParticular = enPparticular;
    }

    public String getParticular(int lang) {
        String value = null;
        if (lang == ResManager.ENG) {
            return this.getEnParticular();
        } else if (lang == ResManager.SC) {
            value = this.getScParticular();
            return ((value != null) && (!value.trim().equals(""))) ? (value) : (this.getEnParticular());
        } else if (lang == ResManager.TC) {
            value = this.getTcParticular();
            return ((value != null) && (!value.trim().equals(""))) ? value : (this.getEnParticular());
        }
        return "";
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("exDate=" + exDate);
        sb.append(", ");
        sb.append("bookClosedFromDate=" + bookClosedFromDate);
        sb.append(", ");
        sb.append("bookClosedToDate=" + bookClosedToDate);
        sb.append(", ");
        sb.append("payableDate=" + payableDate);
        sb.append(", ");
        sb.append("tcParticular=" + tcParticular);
        sb.append(", ");
        sb.append("scParticular=" + scParticular);
        sb.append(", ");
        sb.append("enPparticular=" + enParticular);
        return sb.toString();
    }
}
