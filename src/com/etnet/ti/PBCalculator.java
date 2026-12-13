package com.etnet.ti;

import java.util.ArrayList;
import java.util.List;

public class PBCalculator extends TiCalculator {
    public static PBParameter para = new PBParameter();

    private ArrayList[] resultData = new ArrayList[1];

    private String[] subTiName = { "%B" };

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

    public static void setParameter(PBParameter para_in) {
        para = para_in;
    }

    public static PBParameter getParameter() {

        return para;
    }

    @Override
    public List[] GetTIdata() {
        if (para == null || oringalData == null || oringalData.getHighList() == null
                || oringalData.getLowList() == null
                || oringalData.getHighList().size() != oringalData.getLowList().size()) {
            return null;
        }
        para.RemovePara("PB");
        para.setPara("PB", "%B:", "%B");
        int bollDays = para.bollDays;
        double noStdDev = para.noStdDev;

        List<Double> highArray = oringalData.getHighList();
        List<Double> lowerArray = oringalData.getLowList();
        List<Double> closeArray = oringalData.getCloseList();

        // ArrayList<Double> BBollList = new ArrayList<Double>();

        ArrayList<Double> lowerDataList = new ArrayList<Double>();
        ArrayList<Double> upperDataList = new ArrayList<Double>();
        ArrayList<Double> middleDataList = new ArrayList<Double>();
        ArrayList<Double> pcbList = new ArrayList<Double>();
        ArrayList<Double> pcbLandList = new ArrayList<Double>();

        // MultiCalculator.calculateBBoll(highArray, lowerArray, closeArray, bollDays, noStdDev, lowerDataList,
        // upperDataList, middleDataList);
        MultiCalculator.calculateBB(highArray, lowerArray, closeArray, bollDays, noStdDev, lowerDataList,
                                    upperDataList, pcbList, pcbLandList, middleDataList);
        resultData[0] = pcbList;

        return resultData;
    }

    // public static void calculateBBoll(List<Double> highArray,List<Double> lowerArray,List<Double> closeArray, int
    // bollDays,
    // double noStdDev, List<Double> lowerDataList,List<Double> upperDataList,List<Double> middleDataList)

    public static class PBParameter extends TiParameter {
        int bollDays = 20;
        double noStdDev = 2.0d;

        public int getBollDays() {
            return bollDays;
        }

        public void setBollDays(int bollDays) {
            this.bollDays = bollDays;
        }

        public double getNoStdDev() {
            return noStdDev;
        }

        public void setNoStdDev(double noStdDev) {
            this.noStdDev = noStdDev;
        }
    }

}
