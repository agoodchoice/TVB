/**
 * 2010-May-19 Created by Rocky
 * 
 **/

package com.etnet.ti;

import java.util.ArrayList;
import java.util.List;

public class SmaCalculator extends TiCalculator {

    public static MaParameter para = new MaParameter();

    private List<Double> TiData[] = new ArrayList[5];

    public static String[] subTiName = { "Sma1", "Sma2", "Sma3", "Sma4", "Sma5" };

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

    // Override
    @Override
    public List[] GetTIdata() {
        for (int i = 0; i < TiData.length; i++) {
            TiData[i] = null;
        }
        if (para == null || oringalData == null || oringalData.getCloseList() == null) {
            return null;
        }
        para.RemovePara("Sma");
        if (para.getType() == 0)// sma
        {
            para.setPara("Sma", para.iDay1 + "-SMA", "Sma1");
            para.setPara("Sma", para.iDay2 + "-SMA", "Sma2");
            para.setPara("Sma", para.iDay3 + "-SMA", "Sma3");
            para.setPara("Sma", para.iDay4 + "-SMA", "Sma4");
            para.setPara("Sma", para.iDay5 + "-SMA", "Sma5");
        } else if (para.getType() == 1)// ema
        {
            para.setPara("Sma", para.iDay1 + "-EMA", "Sma1");
            para.setPara("Sma", para.iDay2 + "-EMA", "Sma2");
            para.setPara("Sma", para.iDay3 + "-EMA", "Sma3");
            para.setPara("Sma", para.iDay4 + "-EMA", "Sma4");
            para.setPara("Sma", para.iDay5 + "-EMA", "Sma5");
        } else if (para.getType() == 2)// wma
        {
            para.setPara("Sma", para.iDay1 + "-WMA", "Sma1");
            para.setPara("Sma", para.iDay2 + "-WMA", "Sma2");
            para.setPara("Sma", para.iDay3 + "-WMA", "Sma3");
            para.setPara("Sma", para.iDay4 + "-WMA", "Sma4");
            para.setPara("Sma", para.iDay5 + "-WMA", "Sma5");
        }

        List<Double> cList = oringalData.getCloseList();
        ArrayList<Double> pLine1 = new ArrayList<Double>();
        ArrayList<Double> pLine2 = new ArrayList<Double>();
        ArrayList<Double> pLine3 = new ArrayList<Double>();
        ArrayList<Double> pLine4 = new ArrayList<Double>();
        ArrayList<Double> pLine5 = new ArrayList<Double>();
        int iDay1 = para.getDay1();
        int iDay2 = para.getDay2();
        int iDay3 = para.getDay3();
        int iDay4 = para.getDay4();
        int iDay5 = para.getDay5();
        int type = para.getType();
        boolean bSma1 = para.getSma1();
        boolean bSma2 = para.getSma2();
        boolean bSma3 = para.getSma3();
        boolean bSma4 = para.getSma4();
        boolean bSma5 = para.getSma5();
        boolean bRet = MultiCalculator.calculateMA(cList, pLine1, pLine2, pLine3, pLine4, pLine5, iDay1, iDay2, iDay3,
                                                   iDay4, iDay5, type, bSma1, bSma2, bSma3, bSma4, bSma5);
        if (bRet) {
            TiData[0] = pLine1;
            TiData[1] = pLine2;
            TiData[2] = pLine3;
            TiData[3] = pLine4;
            TiData[4] = pLine5;
        }
        return TiData;
    }

    public static void setParameter(MaParameter para_in) {
        para = para_in;
    }

    public static MaParameter getParameter() {

        return para;
    }

    public static class MaParameter extends TiParameter {
        int iDay1 = 10;
        int iDay2 = 20;
        int iDay3 = 50;
        int iDay4 = 100;
        int iDay5 = 250;
        int type = 0;// 0--sma,1--ema,2--wma
        boolean bSma1 = true;
        boolean bSma2 = true;
        boolean bSma3 = true;
        boolean bSma4 = true;
        boolean bSma5 = false;

        // int msa[] = null;// {5,10,15};

        public boolean getSma1() {
            return this.bSma1;
        }

        public boolean getSma2() {
            return this.bSma2;
        }

        public boolean getSma3() {
            return this.bSma3;
        }

        public boolean getSma4() {
            return this.bSma4;
        }

        public boolean getSma5() {
            return this.bSma5;
        }

        public int getDay1() {
            return this.iDay1;
        }

        public int getDay2() {
            return this.iDay2;
        }

        public int getDay3() {
            return this.iDay3;
        }

        public int getDay4() {
            return this.iDay4;
        }

        public int getDay5() {
            return this.iDay5;
        }

        public void setSma1(boolean bSma) {
            this.bSma1 = bSma;
        }

        public void setSma2(boolean bSma) {
            this.bSma2 = bSma;
        }

        public void setSma3(boolean bSma) {
            this.bSma3 = bSma;
        }

        public void setSma4(boolean bSma) {
            this.bSma4 = bSma;
        }

        public void setSma5(boolean bSma) {
            this.bSma5 = bSma;
        }

        public void setDay1(int iDay) {
            this.iDay1 = iDay;
        }

        public void setDay2(int iDay) {
            this.iDay2 = iDay;
        }

        public void setDay3(int iDay) {
            this.iDay3 = iDay;
        }

        public void setDay4(int iDay) {
            this.iDay4 = iDay;
        }

        public void setDay5(int iDay) {
            this.iDay5 = iDay;
        }

        public int getType() {
            return this.type;
        }

        public void setType(int type) {
            this.type = type;
        }
    }
}
