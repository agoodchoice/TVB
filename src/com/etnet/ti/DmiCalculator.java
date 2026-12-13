package com.etnet.ti;

import java.util.ArrayList;
import java.util.List;

public class DmiCalculator extends TiCalculator {
    public static DmiParameter para = new DmiParameter();

    private ArrayList[] resultData = new ArrayList[4];

    private String[] subTiName = { "+DI", "-DI", "ADX", "ADXR" };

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

    public static void setParameter(DmiParameter para_in) {
        para = para_in;
    }

    public static DmiParameter getParameter() {

        return para;
    }

    @Override
    public List[] GetTIdata() {
        if (para == null || oringalData == null || oringalData.getHighList() == null
                || oringalData.getLowList() == null || oringalData.getCloseList() == null) {
            return null;
        }
        para.RemovePara("Dmi");
        para.setPara("Dmi", "+DI:", "+DI");
        para.setPara("Dmi", "-DI:", "-DI");
        para.setPara("Dmi", "ADX:", "ADX");
        if (para.getShowADXR())
            para.setPara("Dmi", "ADXR:", "ADXR");
        para.setPara("Dmi", para.iDMIDay + " DMI", "");
        List<Double> cList = oringalData.getCloseList();
        List<Double> hList = oringalData.getHighList();
        List<Double> lList = oringalData.getLowList();
        ArrayList<Double> pPosDI14List = new ArrayList<Double>();
        ArrayList<Double> pNegDI14List = new ArrayList<Double>();
        ArrayList<Double> pADXList = new ArrayList<Double>();
        ArrayList<Double> pADXRList = new ArrayList<Double>();

        MultiCalculator.calculateDmi(cList, hList, lList, pPosDI14List, pNegDI14List, pADXList, pADXRList, para
                .getDayInterval());
        resultData[0] = pPosDI14List;
        resultData[1] = pNegDI14List;
        resultData[2] = pADXList;
        if (para.getShowADXR())
            resultData[3] = pADXRList;
        else
            resultData[3] = null;

        return resultData;
    }

    public static class DmiParameter extends TiParameter {
        int iDMIDay = 14;
        boolean bShowADXR = false;

        // int msa[] = null;// {5,10,15};

        public int getDayInterval() {
            return iDMIDay;
        }

        public void setDayInterval(int iDayInterval) {
            this.iDMIDay = iDayInterval;
        }

        public boolean getShowADXR() {
            return bShowADXR;
        }

        public void setShowADXR(boolean bShow) {
            this.bShowADXR = bShow;
        }
    }

}
