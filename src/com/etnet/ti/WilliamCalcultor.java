/**
 * 2010-May-19 Created by Rocky
 * 
 **/

package com.etnet.ti;

import java.util.ArrayList;
import java.util.List;

public class WilliamCalcultor extends TiCalculator {
    public static WillianParameter para = new WillianParameter();
    private ArrayList<Double> TiData[] = new ArrayList[2];

    private String[] subTiName = { "Will", "WSma" };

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

    public static WillianParameter getPara() {
        return para;
    }

    public static void setPara(WillianParameter para_in) {
        para = para_in;
    }

    // Only one array will be returned.
    @Override
    public ArrayList[] GetTIdata() {
        if (para == null || oringalData == null || oringalData.getHighList() == null
                || oringalData.getLowList() == null
                || oringalData.getHighList().size() != oringalData.getLowList().size()) {
            return null;
        }

        int n_diff = para.getN_diff();
        int smaDay = para.getSmaDay();
        boolean bShowSma = para.getShowSma();
        para.RemovePara("Will");
        para.setPara("Will", para.n_diff + " Williams' %R:", "Will");
        para.setPara("Will", smaDay + "-SMA:", "WSma");

        List<Double> highList = oringalData.getHighList();
        List<Double> lowList = oringalData.getLowList();

        List<Double> clsList = oringalData.getCloseList();

        ArrayList<Double> willList = new ArrayList<Double>();
        ArrayList<Double> smaList = new ArrayList<Double>();

        boolean bRet = MultiCalculator.calculateWilliam(highList, lowList, clsList, willList, smaList, n_diff, smaDay,
                                                        bShowSma);
        if (bRet) {
            TiData[0] = willList;
            if (para.getShowSma())
                TiData[1] = smaList;
            else
                TiData[1] = null;
        }

        return TiData;
    }

    public static class WillianParameter extends TiParameter {
        private int n_diff = 14;
        private int smaDay = 5;
        private boolean bShowSma = true;

        public int getN_diff() {
            return n_diff;
        }

        public void setN_diff(int nDiff) {
            n_diff = nDiff;
        }

        public int getSmaDay() {
            return this.smaDay;
        }

        public void setSmaDay(int day) {
            this.smaDay = day;
        }

        public boolean getShowSma() {
            return this.bShowSma;
        }

        public void setShowSma(boolean bShow) {
            this.bShowSma = bShow;
        }

    }
}
