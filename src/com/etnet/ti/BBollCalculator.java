/**
 * 2010-May-19 Created by Rocky
 * 
 **/

package com.etnet.ti;

import java.util.ArrayList;
import java.util.List;

public class BBollCalculator extends TiCalculator {
    public static BBollParameter para = new BBollParameter();

    private ArrayList[] resultData = new ArrayList[3];

    private String[] subTiName = { "Lower", "Middle", "Upper" };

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

    public static void setParameter(BBollParameter para_in) {
        para = para_in;
    }

    public static BBollParameter getParameter() {

        return para;
    }

    @Override
    public List[] GetTIdata() {
        if (para == null || oringalData == null || oringalData.getHighList() == null
                || oringalData.getLowList() == null
                || oringalData.getHighList().size() != oringalData.getLowList().size()) {
            return null;
        }
        para.RemovePara("BB");
        para.setPara("BB", "Upper BB:", "Upper");
        para.setPara("BB", "Middle BB:", "Middle");
        para.setPara("BB", "Lower BB:", "Lower");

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

        resultData[0] = lowerDataList;
        resultData[1] = middleDataList;
        resultData[2] = upperDataList;

        return resultData;
    }

    // public static void calculateBBoll(List<Double> highArray,List<Double> lowerArray,List<Double> closeArray, int
    // bollDays,
    // double noStdDev, List<Double> lowerDataList,List<Double> upperDataList,List<Double> middleDataList)

    public static class BBollParameter extends TiParameter {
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
