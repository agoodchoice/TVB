package com.etnet.storage.struct.fieldstruct.transstruct;

/**
 * It's a record that has been formatted.
 * 
 * @classname : TransSummary.java
 * @author : Chris
 * @version :
 * @date : 2009-12-11
 */

public class TransSummary implements Comparable {

    private Integer price;
    private Long allVolume = Long.valueOf(0);
    private Long autoMatchVolume = Long.valueOf(0);
    private Long manualMatchVolume = Long.valueOf(0);
    private Double ratioInAll = Double.valueOf(0.0);
    private Double autoMatchRadio = Double.valueOf(0.0);
    private Double autoMatchRatioInAll = Double.valueOf(0.0);
    private Double manualMatchRatio = Double.valueOf(0.0);
    private Double manualMatchRatioInAll = Double.valueOf(0.0);

    public Long getAllVolume() {
        return allVolume;
    }

    public Double getAutoMatchRadio() {
        return autoMatchRadio;
    }

    public Double getAutoMatchRatioInAll() {
        return autoMatchRatioInAll;
    }

    public Long getAutoMatchVolume() {
        return autoMatchVolume;
    }

    public Double getManualMatchRatio() {
        return manualMatchRatio;
    }

    public Double getManualMatchRatioInAll() {
        return manualMatchRatioInAll;
    }

    public Long getManualMatchVolume() {
        return manualMatchVolume;
    }

    public Integer getPrice() {
        return price;
    }

    public Double getRatioInAll() {
        return ratioInAll;
    }

    public void setAllVolume(Long allVolume) {
        this.allVolume = allVolume;
    }

    public void setAutoMatchRadio(Double autoMatchRadio) {
        this.autoMatchRadio = autoMatchRadio;
    }

    public void setAutoMatchRatioInAll(Double autoMatchRatioInAll) {
        this.autoMatchRatioInAll = autoMatchRatioInAll;
    }

    public void setAutoMatchVolume(Long autoMatchVolume) {
        this.autoMatchVolume = autoMatchVolume;
    }

    public void setManualMatchRatio(Double manualMatchRatio) {
        this.manualMatchRatio = manualMatchRatio;
    }

    public void setManualMatchRatioInAll(Double manualMatchRatioInAll) {
        this.manualMatchRatioInAll = manualMatchRatioInAll;
    }

    public void setManualMatchVolume(Long manualMatchVolume) {
        this.manualMatchVolume = manualMatchVolume;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public void setRatioInAll(Double ratioInAll) {
        this.ratioInAll = ratioInAll;
    }

    public void updateAllVolume(Long volume) {
        if (allVolume == null)
            allVolume = Long.valueOf(0);
        allVolume += volume;
    }

    public void updateAutoMatchVolume(Long autoVol) {
        if (autoMatchVolume == null)
            autoMatchVolume = Long.valueOf(0);
        autoMatchVolume += autoVol;
    }

    public void updateManualMatchVolume(Long manualVol) {
        if (manualMatchVolume == null)
            manualMatchVolume = Long.valueOf(0);
        manualMatchVolume += manualVol;
    }

    public void clean() {
        price = 0;
        allVolume = null;
        autoMatchVolume = null;
        manualMatchVolume = null;
        ratioInAll = null;
        autoMatchRadio = null;
        autoMatchRatioInAll = null;
        manualMatchRatio = null;
        manualMatchRatioInAll = null;
    }

    public int compareTo(Object o) {
        // return this.getAllVolume().compareTo(((TransSummary) o).getAllVolume());
        int retVal = this.getAutoMatchVolume().compareTo(((TransSummary) o).getAutoMatchVolume());
        if (retVal == 0) {
            retVal = this.getPrice().compareTo(((TransSummary) o).getPrice());
        }

        return retVal;
    }
}
