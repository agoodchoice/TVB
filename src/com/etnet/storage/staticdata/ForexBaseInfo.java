package com.etnet.storage.staticdata;

public class ForexBaseInfo {
    String level;
    String code;
    String enName;
    String tcName;
    String scName;

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getEnName() {
        return enName;
    }

    public void setEnName(String enName) {
        this.enName = enName;
    }

    public String getTcName() {
        return tcName;
    }

    public void setTcName(String tcName) {
        this.tcName = tcName;
    }

    public String getScName() {
        return scName;
    }

    public void setScName(String scName) {
        this.scName = scName;
    }

    public String toString() {
        String str = "";
        str = str + "level = " + this.getLevel();
        str = str + ", code = " + this.getCode();
        str = str + ", enName = " + this.getEnName();
        str = str + ", tcName = " + this.getTcName();
        str = str + ", scName = " + this.getScName();
        return str;
    }
}
