package com.etnet.storage.struct.fieldstruct.chartstruct;

import org.jfree.data.xy.OHLCDataset;

/**
 * @classname : ChartComparison.java
 * @author : Roger Shu
 * @version :
 * @date : 2010-6-1
 */

public class ChartComparison {

    private boolean bAh = false;
    private String code;
    private String name;
    private OHLCDataset dataset;
    private OHLCDataset pricedataset;
    private int type = 0;
    private String field = "I100";
    private String futcode = "";

    public void setFutcode(String futcode) {
        this.futcode = futcode;
    }

    public String getFutcode() {
        return this.futcode;
    }

    public void setField(String field) {
        this.field = field;
    }

    public String getField() {
        return this.field;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getType() {
        return this.type;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return this.code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDataset(OHLCDataset dataset) {
        this.dataset = dataset;
    }

    public void setpriceDataset(OHLCDataset dataset) {
        this.pricedataset = dataset;
    }

    public OHLCDataset getDataset() {
        return this.dataset;
    }

    public OHLCDataset getpriceDataset() {
        return this.pricedataset;
    }

    public void setAh(boolean bAh) {
        this.bAh = bAh;
    }

    public boolean getAh() {
        return bAh;
    }
}
