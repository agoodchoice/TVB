package com.etnet.ti;

import java.util.ArrayList;
import java.util.List;

public class MacdCalculator extends TiCalculator {
    public static MacdParameter para = new MacdParameter();

    private ArrayList[] resultData = new ArrayList[4];

    private String[] subTiName = { "MACD1", "MACD2", "Diff", "Zero" };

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

    public static void setParameter(MacdParameter para_in) {
        para = para_in;
    }

    public static MacdParameter getParameter() {

        return para;
    }

    @Override
    public List[] GetTIdata() {
        if (para == null || oringalData == null || oringalData.getHighList() == null
                || oringalData.getLowList() == null || oringalData.getCloseList() == null) {
            return null;
        }
        para.RemovePara("Macd");
        para.setPara("Macd", "MACD1:", "MACD1");
        para.setPara("Macd", "MACD2:", "MACD2");
        para.setPara("Macd", "Diff:", "Diff");
        para.setPara("Macd", para.iMacd1 + "&" + para.iMacd2 + "/" + para.iDiff + " MACD", "");
        List<Double> cList = oringalData.getCloseList();
        List<Double> hList = oringalData.getHighList();
        List<Double> lList = oringalData.getLowList();
        ArrayList<Double> pMacd1List = new ArrayList<Double>();
        ArrayList<Double> pMacd2List = new ArrayList<Double>();
        ArrayList<Double> pDiffList = new ArrayList<Double>();
        ArrayList<Double> pZeroList = new ArrayList<Double>();

        int iMacd1 = para.getMacd1();
        int iMacd2 = para.getMacd2();
        int iDiff = para.getDiff();
        // Map<String, ChartTIMap> wholeTiMap = oringalData.getTiMap();
        // if(wholeTiMap!=null && wholeTiMap.get("Macd")!=null && wholeTiMap.get("Macd").getChartTiList()!=null
        // && wholeTiMap.get("Macd").getChartTiList().get("MACD1")!=null
        // && wholeTiMap.get("Macd").getChartTiList().get("MACD2")!=null
        // && wholeTiMap.get("Macd").getChartTiList().get("Diff")!=null
        // && wholeTiMap.get("Macd").getChartTiList().get("Zero")!=null)
        // {
        // pMacd1List.addAll(wholeTiMap.get("Macd").getChartTiList().get("MACD1"));
        // pMacd2List.addAll(wholeTiMap.get("Macd").getChartTiList().get("MACD2"));
        // pDiffList.addAll(wholeTiMap.get("Macd").getChartTiList().get("Diff"));
        // pZeroList.addAll(wholeTiMap.get("Macd").getChartTiList().get("Zero"));
        // }
        boolean bRet = MultiCalculator.calculateMacd(cList, pMacd1List, pMacd2List, pDiffList, pZeroList, iMacd1,
                                                     iMacd2, iDiff);
        // MultiCalculator.calculateDmi(cList, hList, lList, pPosDI14List, pNegDI14List, pADXList, pADXRList,
        // para.getDayInterval());
        if (bRet) {
            resultData[0] = pMacd1List;
            resultData[1] = pMacd2List;
            resultData[2] = pDiffList;
            resultData[3] = pZeroList;
        }

        return resultData;
    }

    public static class MacdParameter extends TiParameter {
        int iMacd1 = 12;
        int iMacd2 = 26;
        int iDiff = 9;

        // int msa[] = null;// {5,10,15};

        public int getMacd1() {
            return this.iMacd1;
        }

        public int getMacd2() {
            return this.iMacd2;
        }

        public int getDiff() {
            return this.iDiff;
        }

        public void setMacd1(int iMacd) {
            this.iMacd1 = iMacd;
        }

        public void setMacd2(int iMacd) {
            this.iMacd2 = iMacd;
        }

        public void setDiff(int diff) {
            this.iDiff = diff;
        }
    }

}
