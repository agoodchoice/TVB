package com.etnet.storage.struct.portfoliostruct;

import java.util.ArrayList;
import java.util.List;

public class Portfolio {
    private Integer portCode;
    private String portName;
    private List<String> portFields = new ArrayList<String>();

    public Integer getPortCode() {
        return portCode;
    }

    public void setPortCode(Integer portCode) {
        this.portCode = portCode;
    }

    public String getPortName() {
        return portName;
    }

    public void setPortName(String portName) {
        this.portName = portName;
    }

    public List<String> getPortFields() {
        return portFields;
    }

    public void setPortFields(List<String> portFields) {
        this.portFields = portFields;
    }

}
