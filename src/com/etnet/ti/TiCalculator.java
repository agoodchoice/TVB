/**
 * 2010-May-19 Created by Rocky
 * 
 **/

package com.etnet.ti;

import java.util.List;

import com.etnet.storage.struct.fieldstruct.chartstruct.ChartTIMap;
import com.etnet.storage.struct.fieldstruct.chartstruct.TILineMap;
import com.etnet.storage.struct.fieldstruct.chartstruct.tilinestruct.TiPointStruct;

public abstract class TiCalculator {
    public abstract String[] getSubTiName();

    public abstract TiParameter getBasicPara();

    public abstract List[] GetTIdata();

    public OringalData oringalData = null;

    private boolean bAllupdate = true; // NOT Only update the last one record.

    public OringalData getOringalData() {
        return oringalData;
    }

    public void setOringalData(OringalData oringalData) {
        this.oringalData = oringalData;
    }

    public ChartTIMap Format() {
        // Step 1: get the original TI date.
        List<Double> TiData[] = GetTIdata();
        TiParameter para = getBasicPara();
        String subTiName[] = getSubTiName();

        // Step 2: put TI data into Map according to Storage format.
        // Update multiple Lines for a certain TI; there may be more one Line for one TI
        // HashMap<String, HashMap<Date,Double>> itMap4All = new HashMap<String, HashMap<Date,Double>>(); //OK

        // Key, RSI-1, RSi-2
        // Map<String, ChartTIMap> tiMap= new HashMap<String, ChartTIMap>();

        ChartTIMap tiMap = new ChartTIMap();

        // Update multiple points,One point for one sub TI
        // HashMap<String, HashMap<Date,Double>> itMap4Update = new HashMap<String, HashMap<Date,Double>>(); //OK

        List<String> dateList = oringalData.getDateList();

        int lenOfTi = 0;
        if (TiData != null) {
            lenOfTi = TiData.length;
        }
        if (subTiName != null) {
            if (lenOfTi > subTiName.length) {
                lenOfTi = subTiName.length;
            }
        } else {
            lenOfTi = 0;
        }

        for (int i = 0; i < lenOfTi; i++) {
            List TiList = TiData[i];
            String subTiNametemp = subTiName[i];
            HandleOneLine(TiList, dateList, tiMap, subTiNametemp, bAllupdate);
        }

        // Step 3: hand sma TI.
        // int sma[] = para.getSma();
        // String smaName[] = para.getSmaName();
        //
        // List Ti1List = null;
        // if (TiData != null && TiData.length > 0 && TiData[0] != null) {
        // Ti1List = TiData[0];
        // }
        //
        // HandleSMA(Ti1List, dateList, tiMap, sma, smaName, bAllupdate);

        return tiMap;

    }

    // HashMap<String, TILineMap>(
    private static void HandleOneLine(List<Double> TiList, List<String> dateList, ChartTIMap tiMap, String subTiName,
            boolean bAllupdate) {
        // HashMap<String,Double> oneLine = new HashMap<String,Double>(); //For on line of TI
        // Map<String, TILineMap> oneLine = new HashMap<String, TILineMap>();
        // HashMap<String,Double> onePoint = new HashMap<String,Double>(); //For last one Point of one line

        TILineMap oneLine = new TILineMap(); // Key :Date

        int dateIndex = -1;
        if (dateList != null) {
            dateIndex = dateList.size() - 1;
        }

        if (TiList != null && dateIndex >= 0) {
            // if(TiList.size() > 1)
            // {
            // onePoint.put(dateList.get(dateIndex) ,TiList.get(TiList.size()-1));
            // }

            int m = 0;
            for (int j = TiList.size() - 1, i = dateList.size() - 1; j >= 0 && i >= 0; j--, i--) {

                TiPointStruct yValue = new TiPointStruct();
                yValue.setValue(TiList.get(j));
                oneLine.getTiLineMap().put(dateList.get(i), yValue);
                m++;
            }
        }

        if (oneLine.getTiLineMap().size() >= 1) {
            // timap.getChartTiMap().put(subTiName, oneLine);
            tiMap.getChartTiMap().put(subTiName, oneLine);
        } else {
            tiMap.getChartTiMap().put(subTiName, null);
        }
        if (TiList != null)
            tiMap.getChartTiList().put(subTiName, TiList);

        // if(onePoint.size() >1)
        // {
        // itMap4Update.put(subTiName , onePoint);
        // }
        // else
        // {
        // itMap4Update.put(subTiName , null);
        // }

    }

    private static void HandleSMA(List TiList, List<String> dateList, ChartTIMap tiMap, int sma[], String smaName[],
            boolean bAllupdate) {

        int lenOfSma = 0;

        if (sma != null) {
            lenOfSma = sma.length;
        }

        if (smaName != null) {
            if (lenOfSma > smaName.length) {
                lenOfSma = smaName.length;
            }
        } else {
            lenOfSma = 0;
        }

        if (lenOfSma > 0 && TiList != null) {
            // please only use Ti1List, sma to do the below calculation.
            for (int k = 0; k < lenOfSma; k++) {
                List smaResultList = MultiCalculator.getSMADataList(TiList, sma[k]);

                String subTiName = smaName[k];
                HandleOneLine(TiList, dateList, tiMap, subTiName, bAllupdate);
            }
        }

    }

}
