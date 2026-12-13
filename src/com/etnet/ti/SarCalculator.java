/**
 * 2010-May-19 Created by Rocky
 * 
 **/

package com.etnet.ti;

import java.util.ArrayList;
import java.util.List;

public class SarCalculator extends TiCalculator {
    public static SarParameter para = new SarParameter();

    private ArrayList[] resultData = new ArrayList[1];

    private String[] subTiName = { "Sar" };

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

    public static void setParameter(SarParameter para_in) {
        para = para_in;
    }

    public static SarParameter getParameter() {

        return para;
    }

    @Override
    public List[] GetTIdata() {
        if (para == null || oringalData == null || oringalData.getHighList() == null
                || oringalData.getLowList() == null
                || oringalData.getHighList().size() != oringalData.getLowList().size()) {
            return null;
        }

        para.RemovePara("Sar");
        para.setPara("Sar", "SAR:", "Sar");
        double fMax = para.getMaxSpeed();
        double fMin = para.getMinSpeed();
        List<Double> highList = oringalData.getHighList();
        List<Double> lowList = oringalData.getLowList();
        ArrayList<Double> sarList = new ArrayList<Double>();
        int listLen = highList.size();

        MultiCalculator.calculateSAR(fMax, fMin, highList, lowList, sarList, listLen);
        resultData[0] = sarList;

        return resultData;
    }

    public static class SarParameter extends TiParameter {
        double maxSpeed = 0.2f;
        double minSpeed = 0.02f;

        // int msa[] = null;// {5,10,15};

        public double getMaxSpeed() {
            return maxSpeed;
        }

        public void setMaxSpeed(double maxSpeed) {
            this.maxSpeed = maxSpeed;
        }

        public double getMinSpeed() {
            return minSpeed;
        }

        public void setMinSpeed(double minSpeed) {
            this.minSpeed = minSpeed;
        }
    }

}
