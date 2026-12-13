package com.etnet.ui.broker.brokerlist.bean;

import com.etnet.storage.staticdata.BrokerSrchStruct;

public class BrokerInfo {

    private String code;
    private String engName;
    private String chiName;
    private String scName;
    private int region = -1;
    private String regionName;

    public String getRegionName() {
        return regionName;
    }

    public void setRegionName(String regionName) {
        this.regionName = regionName;
    }

    public int getRegion() {
        return region;
    }

    public void setRegion(int region) {
        this.region = region;
    }

    public static final int ORDERBY_CODE = 0;
    public static final int ORDERBY_ENGNAME = 1;
    public static final int ORDERBY_CHINAME = 2;
    public static final int ORDERBY_REGION = 3;
    public static final int ORDERBY_SCNAME = 4;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getEngName() {
        return engName;
    }

    public void setEngName(String engName) {
        this.engName = engName;
    }

    public String getChiName() {
        return chiName;
    }

    public void setChiName(String chiName) {
        this.chiName = chiName;
    }

    public String getScName() {
        return scName;
    }

    public void setScName(String scName) {
        this.scName = scName;
    }

    public void update(BrokerSrchStruct struct) {
        String engName = struct.getEngName();
        if (engName != null) {
            this.engName = engName;
        }

        String chiName = struct.getTcName();
        if (chiName != null) {
            this.chiName = chiName;
        }

        String scName = struct.getScName();
        if (scName != null) {
            this.scName = scName;
        }

        // String region = struct.getRegion();
        // if (region != null) {
        // this.region = region;
        // }
    }
}
