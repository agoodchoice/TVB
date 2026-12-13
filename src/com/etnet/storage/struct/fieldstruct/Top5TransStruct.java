package com.etnet.storage.struct.fieldstruct;

/**
 * @classname : Top5TransStruct.java
 * @author : chris
 * @version :
 * @data : 2010-4-29
 */
public class Top5TransStruct {

    private Double price;
    private Long autoVolume;
    private Long nAutoVolume;

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Long getAutoVolume() {
        return autoVolume;
    }

    public void setAutoVolume(Long autoVolume) {
        this.autoVolume = autoVolume;
    }

    public Long getNAutoVolume() {
        return nAutoVolume;
    }

    public void setNAutoVolume(Long autoVolume) {
        nAutoVolume = autoVolume;
    }

}
