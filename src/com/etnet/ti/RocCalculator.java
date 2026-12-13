package com.etnet.ti;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.etnet.storage.struct.fieldstruct.chartstruct.ChartTIMap;

public class RocCalculator extends TiCalculator {
    public static RocParameter para = new RocParameter();

    private ArrayList[] resultData = new ArrayList[2];

    private String[] subTiName = { "Roc", "RAvg" };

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

    public static void setParameter(RocParameter para_in) {
        para = para_in;
    }

    public static RocParameter getParameter() {

        return para;
    }

    @Override
    public List[] GetTIdata() {
        if (para == null || oringalData == null || oringalData.getCloseList() == null) {
            return null;
        }
        para.RemovePara("Roc");
        para.setPara("Roc", para.iDayInterval + " ROC", "Roc");
        List<Double> cList = oringalData.getCloseList();
        ArrayList<Double> closeList = new ArrayList<Double>();
        ArrayList<Double> zeroList = new ArrayList<Double>();
        Map<String, ChartTIMap> wholeTiMap = oringalData.getTiMap();
        if (wholeTiMap != null && wholeTiMap.get("Roc") != null && wholeTiMap.get("Roc").getChartTiList() != null
                && wholeTiMap.get("Roc").getChartTiList().get("Roc") != null
                && wholeTiMap.get("Roc").getChartTiList().get("RAvg") != null) {
            closeList.addAll(wholeTiMap.get("Roc").getChartTiList().get("Roc"));
            zeroList.addAll(wholeTiMap.get("Roc").getChartTiList().get("RAvg"));
        }
        MultiCalculator.calculateRoc(cList, closeList, zeroList, para.getDayInterval());
        resultData[0] = closeList;
        resultData[1] = zeroList;

        return resultData;
    }

    public static class RocParameter extends TiParameter {
        int iDayInterval = 10;

        // int msa[] = null;// {5,10,15};

        public int getDayInterval() {
            return iDayInterval;
        }

        public void setDayInterval(int iDayInterval) {
            this.iDayInterval = iDayInterval;
        }
    }

}
