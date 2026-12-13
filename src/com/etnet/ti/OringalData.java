/**
 * 2010-May-19 Created by Rocky
 * 
 **/
package com.etnet.ti;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.etnet.storage.struct.fieldstruct.chartstruct.ChartTIMap;

public class OringalData {

    private List<String> dateList = null;

    private List<Double> openList = null;
    private List<Double> highList = null;
    private List<Double> lowList = null;
    private List<Double> closeList = null;

    private List<Long> volumeList = null;

    // At present, the following two membe variables are ignored.

    private List<Double> turnover = null;
    private Set<String> refreshKeys = null;
    private Map<String, ChartTIMap> tiMap = null;
    private boolean Vol_1_mock = false;

    public boolean isVol_1_mock() {
		return Vol_1_mock;
	}

	public void setVol_1_mock(boolean vol_1_mock) {
		Vol_1_mock = vol_1_mock;
	}

    public Map<String, ChartTIMap> getTiMap() {
        return tiMap;
    }

    public void setTiMap(Map<String, ChartTIMap> tiMap) {
        this.tiMap = tiMap;
    }

    public List<Double> getHighList() {
        return highList;
    }

    public void setHighList(List<Double> highList) {
        this.highList = highList;
    }

    public List<Double> getLowList() {
        return lowList;
    }

    public void setLowList(List<Double> lowList) {
        this.lowList = lowList;
    }

    public List<Double> getCloseList() {
        return closeList;
    }

    public void setCloseList(List<Double> closeList) {
        this.closeList = closeList;
    }

    public void setDate(List<String> dateList) {
        this.dateList = dateList;
    }

    public List<String> getDateList() {
        return dateList;
    }

    public List<Double> getOpenList() {
        return openList;
    }

    public void setOpenList(List<Double> openList) {
        this.openList = openList;
    }

    public List<Long> getVolumeList() {
        return volumeList;
    }

    public void setVolumeList(List<Long> volumeList) {
        this.volumeList = volumeList;
    }

    public List<Double> getTurnover() {
        return turnover;
    }

    public void setTurnover(List<Double> turnover) {
        this.turnover = turnover;
    }

}
