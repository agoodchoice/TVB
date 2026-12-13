package com.etnet.storage.struct.brokermonitorstruct;

import java.util.List;

import com.etnet.ui.comm.Screen;

/**
 * @classname : BrokerInfo.java
 * @author : chris
 * @version :
 * @data : 2010-4-6
 */
public class BrokerInfo {

    private String type;
    private String indexCode;
    private String totalSize;
    private List<String> brokerCodes;
    private Screen screen;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getIndexCode() {
        return indexCode;
    }

    public void setIndexCode(String indexCode) {
        this.indexCode = indexCode;
    }

    public String getTotalSize() {
        return totalSize;
    }

    public void setTotalSize(String totalSize) {
        this.totalSize = totalSize;
    }

    public List<String> getBrokerCodes() {
        return brokerCodes;
    }

    public void setBrokerCodes(List<String> brokerCodes) {
        this.brokerCodes = brokerCodes;
    }

    public Screen getScreen() {
        return screen;
    }

    public void setScreen(Screen screen) {
        this.screen = screen;
    }

}
