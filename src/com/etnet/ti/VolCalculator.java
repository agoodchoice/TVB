package com.etnet.ti;

import java.util.ArrayList;
import java.util.List;

public class VolCalculator extends TiCalculator {
    public static VolParameter para = new VolParameter();

    private ArrayList[] resultData = new ArrayList[2];

    private String[] subTiName = { "Vol", "VAvg" };

    // Override.
    @Override
    public String[] getSubTiName() {
        String subTiNameTemp[] = para.getSubTiName();
        if (subTiNameTemp != null && subTiNameTemp.length > 0) {
            subTiName = subTiNameTemp;
        }

        return subTiName;
    }

    // Override
    @Override
    public TiParameter getBasicPara() {
        return para;
    }

    public static void setParameter(VolParameter para_in) {
        para = para_in;
    }

    public static VolParameter getParameter() {

        return para;
    }

    @Override
    public List[] GetTIdata() {
        if (para == null || oringalData == null || oringalData.getVolumeList() == null) {
            return null;
        }
        para.RemovePara("Vol");
        int day = para.getDay();
        boolean bShowSma = para.getShowSma();
        int smaDay = para.getSmaDay();
        para.setPara("Vol", "Vol:", "Vol");
        para.setPara("Vol", smaDay + "-SMA", "VAvg");
        List<Long> volList = oringalData.getVolumeList();
        ArrayList<Double> volumeList = new ArrayList<Double>();
        ArrayList<Double> avgList = new ArrayList<Double>();

        // Map<String, ChartTIMap> wholeTiMap = oringalData.getTiMap();
        // if (wholeTiMap != null && wholeTiMap.get("Vol") != null && wholeTiMap.get("Vol").getChartTiList() != null
        // && wholeTiMap.get("Vol").getChartTiList().get("Vol") != null
        // && wholeTiMap.get("Vol").getChartTiList().get("VAvg") != null) {
        // volumeList.addAll(wholeTiMap.get("Vol").getChartTiList().get("Vol"));
        // avgList.addAll(wholeTiMap.get("Vol").getChartTiList().get("VAvg"));
        // }
        boolean bRet = MultiCalculator.calculateVol(volList, volumeList, avgList, bShowSma, day, smaDay);

        resultData[0] = new ArrayList<Double>();
        resultData[1] = new ArrayList<Double>();        
        if(!oringalData.isVol_1_mock()) {
	        resultData[0] = volumeList;
	        if (bRet) {
	            resultData[1] = avgList;
	        }
        }
        // System.err.println("VolumeList Size:"+volumeList.size());
        // if(wholeTiMap!=null && wholeTiMap.get("Vol")!=null)
        // {
        // Map<String, List<Double>> chartTiList = new HashMap<String, List<Double>>();
        // chartTiList.put("Vol", volumeList);
        // chartTiList.put("VAvg", avgList);
        // wholeTiMap.get("Vol").setChartTiList(chartTiList);
        // }

        return resultData;
    }

    public static class VolParameter extends TiParameter {
        int day = 14;
        boolean bShowSma = true;
        int smaDay = 5;

        public void setDay(int day) {
            this.day = day;
        }

        public int getDay() {
            return this.day;
        }

        public void setSmaDay(int smaday) {
            this.smaDay = smaday;
        }

        public int getSmaDay() {
            return this.smaDay;
        }

        public void setShowSma(boolean bShow) {
            this.bShowSma = bShow;
        }

        public boolean getShowSma() {
            return this.bShowSma;
        }
    }

}
