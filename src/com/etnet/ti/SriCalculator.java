/**
 * 2010-May-19 Created by Rocky
 * 
 **/

package com.etnet.ti;

import java.util.ArrayList;
import java.util.List;

public class SriCalculator extends TiCalculator {
    public static SriParameter para = new SriParameter();

    private ArrayList[] resultData = new ArrayList[4];

    private String[] subTiName = { "Rsi", "RSma", "Rsi2", "RSma2" };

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

    public static void setParameter(SriParameter para_in) {
        para = para_in;
    }

    public static SriParameter getParameter() {

        return para;
    }

    @Override
    public List[] GetTIdata() {

        resultData[0] = null;
        resultData[1] = null;
        resultData[2] = null;
        resultData[3] = null;

        // public static List<Double> calculateRSI(List<Double> closeDataList,double openPrice, int day) {
        if (para == null || oringalData == null || oringalData.getCloseList() == null
                || oringalData.getOpenList() == null) {
            return null;
        }

        int day = para.getDay();
        boolean bShowSma = para.getShowSma();

        int smaDay = para.getSmaDay();
        para.RemovePara("Rsi");
        para.setPara("Rsi", para.day + " RSI", "Rsi");
        para.setPara("Rsi", smaDay + "-SMA", "RSma");

        List<Double> cList = oringalData.getCloseList();

        ArrayList<Double> rsiList = new ArrayList<Double>();
        ArrayList<Double> smaList = new ArrayList<Double>();
        boolean bRet = MultiCalculator.calculateRsi(cList, rsiList, smaList, bShowSma, day, smaDay);
        if (bRet) {
            resultData[0] = rsiList;
            resultData[1] = smaList;
        }

        // handle the second RSI line
        if (para.isShowRsi2()) {
            int day2 = para.getDay2();
            boolean bShowSma2 = para.getShowSma2();
            int smaDay2 = para.getSmaDay2();
            para.setPara("Rsi", " " + para.day2 + " RSI ", "Rsi2");
            para.setPara("Rsi", smaDay2 + "-SMA ", "RSma2");

            ArrayList<Double> rsiList2 = new ArrayList<Double>();
            ArrayList<Double> smaList2 = new ArrayList<Double>();
            boolean bRet2 = MultiCalculator.calculateRsi(cList, rsiList2, smaList2, bShowSma2, day2, smaDay2);
            if (bRet2) {
                resultData[2] = rsiList2;
                resultData[3] = smaList2;
            }
        }

        return resultData;
    }

    public static class SriParameter extends TiParameter {
        int day = 14;
        boolean bShowSma = true;
        int smaDay = 5;

        // the second parameter for the second RSI line

        boolean bShowRsi2 = false;

        int day2 = 9;
        boolean bShowSma2 = true;
        int smaDay2 = 5;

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

        public int getDay2() {
            return day2;
        }

        public void setDay2(int day2) {
            this.day2 = day2;
        }

        public void setShowSma2(boolean bShow) {
            this.bShowSma2 = bShow;
        }

        public boolean getShowSma2() {
            return this.bShowSma2;
        }

        public int getSmaDay2() {
            return smaDay2;
        }

        public void setSmaDay2(int smaDay2) {
            this.smaDay2 = smaDay2;
        }

        public boolean isShowRsi2() {
            return bShowRsi2;
        }

        public void setShowRsi2(boolean showRsi2) {
            bShowRsi2 = showRsi2;
        }

    }

}
