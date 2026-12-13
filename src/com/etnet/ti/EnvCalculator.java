package com.etnet.ti;

import java.util.ArrayList;
import java.util.List;

public class EnvCalculator extends TiCalculator {
    public static EnvParameter para = new EnvParameter();

    private ArrayList[] resultData = new ArrayList[3];

    private String[] subTiName = { "Upper BB", "Middle BB", "Lower BB" };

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

    public static void setParameter(EnvParameter para_in) {
        para = para_in;
    }

    public static EnvParameter getParameter() {

        return para;
    }

    @Override
    public List[] GetTIdata() {
        if (para == null || oringalData == null || oringalData.getHighList() == null
                || oringalData.getLowList() == null || oringalData.getCloseList() == null) {
            return null;
        }
        para.RemovePara("Env");
        para.setPara("Env", "Envelopes ", "");
        para.setPara("Env", "Upper BB:", "Upper BB");
        para.setPara("Env", "Middle BB:", "Middle BB");
        para.setPara("Env", "Lower BB:", "Lower BB");
        List<Double> cList = oringalData.getCloseList();
        ArrayList<Double> pUpperList = new ArrayList<Double>();
        ArrayList<Double> pMiddileList = new ArrayList<Double>();
        ArrayList<Double> pLowerList = new ArrayList<Double>();

        int iEma = para.getEma();
        double iEnv = para.getEnv();

        boolean bRet = MultiCalculator.calculateEnv(cList, pUpperList, pMiddileList, pLowerList, iEma, iEnv);
        if (bRet) {
            resultData[0] = pUpperList;
            resultData[1] = pMiddileList;
            resultData[2] = pLowerList;
        }

        return resultData;
    }

    public static class EnvParameter extends TiParameter {
        int iEma = 20;
        double iEnv = 5;

        // int msa[] = null;// {5,10,15};

        public int getEma() {
            return this.iEma;
        }

        public double getEnv() {
            return this.iEnv;
        }

        public void setEma(int iEma) {
            this.iEma = iEma;
        }

        public void setEnv(double iEnv) {
            this.iEnv = iEnv;
        }

    }

}
