package com.etnet.ui.chart;

public class TVBCodeChangeBean {

    private String fullName;
    private IndexFutStruct istruct;

    public TVBCodeChangeBean(String fullName, IndexFutStruct istruct) {
        this.fullName = fullName;
        this.istruct = istruct;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public IndexFutStruct getIstruct() {
        return istruct;
    }

    public void setIstruct(IndexFutStruct istruct) {
        this.istruct = istruct;
    }

}
