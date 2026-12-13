package com.etnet.ui.chart.compare.bean;

public class CodeInfo {

    private String code;
    private int type = -1;
    private int futureMonth = -1;
    private boolean isDisplay = true;
    private String currency = "";

    public CodeInfo() {
        super();
    }

    public CodeInfo(String code, Integer type, int futureMonth) {
        this.code = code;
        this.type = type;
        this.futureMonth = futureMonth;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getFutureMonth() {
        return futureMonth;
    }

    public void setFutureMonth(int futureMonth) {
        this.futureMonth = futureMonth;
    }

    public boolean isDisplay() {
        return isDisplay;
    }

    public void setDisplay(boolean isDisplay) {
        this.isDisplay = isDisplay;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((code == null) ? 0 : code.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        CodeInfo other = (CodeInfo) obj;
        if (code == null) {
            if (other.code != null)
                return false;
        } else if (!code.equals(other.code))
            return false;
        return true;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void clerData() {
        code = null;
        type = -1;
        futureMonth = -1;
        isDisplay = true;
    }
    
    @Override
    public String toString() {
        return "code=" + this.code + ", type=" + this.type + ", future month=" + this.futureMonth;
    }
}
