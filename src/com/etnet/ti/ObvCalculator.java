/**
 * 2010-May-19 Created by Rocky
 * 
 **/

package com.etnet.ti;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.etnet.storage.struct.fieldstruct.chartstruct.ChartTIMap;

public class ObvCalculator extends TiCalculator {
    public static ObvParameter para = new ObvParameter();

    private ArrayList[] resultData = new ArrayList[1];

    private String[] subTiName = { "Obv" };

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

    public static void setParameter(ObvParameter para_in) {
        para = para_in;
    }

    public static ObvParameter getParameter() {

        return para;
    }

    @Override
    public List[] GetTIdata() {
        // public static List<Double> calculateRSI(List<Double> closeDataList,double openPrice, int day) {
        if (para == null || oringalData == null || oringalData.getCloseList() == null
                || oringalData.getOpenList() == null) {
            return null;
        }
        String ss = "";
        if (para.getbWc())
            ss = "(Weighted)";
        else
            ss = "";

        para.RemovePara("Obv");
        para.setPara("Obv", "OBV" + ss, "Obv");
        boolean bWc = para.getbWc();

        List<Double> cList = oringalData.getCloseList();
        List<Double> hList = oringalData.getHighList();
        List<Double> lList = oringalData.getLowList();
        List<Long> vList = oringalData.getVolumeList();
        boolean isVol_1_mock = oringalData.isVol_1_mock();
        ArrayList<Double> obvList = new ArrayList<Double>();
        Map<String, ChartTIMap> wholeTiMap = oringalData.getTiMap();
        if (wholeTiMap != null && wholeTiMap.get("Obv") != null && wholeTiMap.get("Obv").getChartTiList() != null
                && wholeTiMap.get("Obv").getChartTiList().get("Obv") != null) {
            obvList.addAll(wholeTiMap.get("Obv").getChartTiList().get("Obv"));
        }
        boolean bRet = MultiCalculator.calculateObv(cList, hList, lList, vList, obvList, bWc);

        
        if (bRet && !oringalData.isVol_1_mock()) {
            resultData[0] = obvList;
        } else {
        	resultData[0] = new ArrayList<Double>();
        }
        
        return resultData;
    }

    public static class ObvParameter extends TiParameter {
        boolean bWc = true;

        public void setbWc(boolean bc) {
            this.bWc = bc;
        }

        public boolean getbWc() {
            return this.bWc;
        }
        // int msa[] = null;// {5,10,15};

    }

}
