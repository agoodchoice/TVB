package com.etnet.ti;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.etnet.storage.struct.fieldstruct.chartstruct.ChartTIMap;

public class MomCalculator extends TiCalculator {
    public static MomParameter para = new MomParameter();

    private ArrayList[] resultData = new ArrayList[2];

    private String[] subTiName = { "Mom", "mAvg" };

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

    public static void setParameter(MomParameter para_in) {
        para = para_in;
    }

    public static MomParameter getParameter() {

        return para;
    }

    @Override
    public List[] GetTIdata() {
        if (para == null || oringalData == null || oringalData.getCloseList() == null) {
            return null;
        }
        para.RemovePara("Mom");
        para.setPara("Mom", para.iDayInterval + " MOM", "Mom");
        List<Double> cList = oringalData.getCloseList();
        ArrayList<Double> closeList = new ArrayList<Double>();
        ArrayList<Double> zeroList = new ArrayList<Double>();
        Map<String, ChartTIMap> wholeTiMap = oringalData.getTiMap();
        if (wholeTiMap != null && wholeTiMap.get("Mom") != null && wholeTiMap.get("Mom").getChartTiList() != null
                && wholeTiMap.get("Mom").getChartTiList().get("Mom") != null
                && wholeTiMap.get("Mom").getChartTiList().get("mAvg") != null) {
            closeList.addAll(wholeTiMap.get("Mom").getChartTiList().get("Mom"));
            zeroList.addAll(wholeTiMap.get("Mom").getChartTiList().get("mAvg"));
        }
        boolean bRet = MultiCalculator.calculateMom(cList, closeList, zeroList, para.getDayInterval());
        if (bRet) {
            resultData[0] = closeList;
            resultData[1] = zeroList;
        }

        return resultData;
    }

    public static class MomParameter extends TiParameter {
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
