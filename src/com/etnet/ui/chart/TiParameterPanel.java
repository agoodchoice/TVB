package com.etnet.ui.chart;

import java.util.HashMap;
import java.util.Map;

import com.etnet.ui.comm.IQPanel;

public class TiParameterPanel extends IQPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    public static final int MainTI_SMA = 1;
    public static final int MainTI_BB = 2;
    public static final int MainTI_PecnteBB = 6;
    public static final int MainTI_SAR = 3;
    public static final int MainTI_ENV = 4;
    public static final int MainTI_VOL = 5;
    public static final int MainTI_TUR = 7;

    public static final int AddedTI_DMI = 1;
    public static final int AddedTI_MACD = 2;
    public static final int AddedTI_MTM = 3;
    public static final int AddedTI_OBV = 4;
    public static final int AddedTI_ROC = 5;
    public static final int AddedTI_RSI = 6;
    public static final int AddedTI_STC = 7;
    public static final int AddedTI_STC2 = 8;
    public static final int AddedTI_VOL = 9;
    public static final int AddedTI_William = 10;
    public static final int AddedTI_BW = 11;
    public static final int AddedTI_PB = 12;
    public static final int AddedTI_TUR = 13;
    public static Map<Integer, String> mainTiStringMap = new HashMap<Integer, String>();
    public static Map<Integer, String> secondTiStringMap = new HashMap<Integer, String>();
    public static Map<String, Integer> mainTiIdMap = new HashMap<String, Integer>();
    public static Map<String, Integer> secondTiIdMap = new HashMap<String, Integer>();

    static {
        mainTiStringMap.put(MainTI_SMA, "Sma");
        mainTiStringMap.put(MainTI_BB, "BB");
        mainTiStringMap.put(MainTI_SAR, "Sar");
        mainTiStringMap.put(MainTI_ENV, "Env");
        mainTiStringMap.put(MainTI_VOL, "Vol");
        mainTiStringMap.put(MainTI_PecnteBB, "pbb");
        mainTiStringMap.put(MainTI_TUR, "tur");

        secondTiStringMap.put(AddedTI_DMI, "Dmi");
        secondTiStringMap.put(AddedTI_MACD, "Macd");
        secondTiStringMap.put(AddedTI_MTM, "Mom");
        secondTiStringMap.put(AddedTI_OBV, "Obv");
        secondTiStringMap.put(AddedTI_ROC, "Roc");
        secondTiStringMap.put(AddedTI_RSI, "Rsi");
        secondTiStringMap.put(AddedTI_STC, "Stc");
        secondTiStringMap.put(AddedTI_STC2, "Stc2");
        secondTiStringMap.put(AddedTI_VOL, "Vol");
        secondTiStringMap.put(AddedTI_William, "Will");
        secondTiStringMap.put(AddedTI_BW, "BW");
        secondTiStringMap.put(AddedTI_PB, "PB");
        secondTiStringMap.put(AddedTI_TUR, "tur");

        mainTiIdMap.put("Sma", MainTI_SMA);
        mainTiIdMap.put("BB", MainTI_BB);
        mainTiIdMap.put("Sar", MainTI_SAR);
        mainTiIdMap.put("Env", MainTI_ENV);
        mainTiIdMap.put("Vol", MainTI_VOL);
        mainTiIdMap.put("pbb", MainTI_PecnteBB);
        mainTiIdMap.put("tur", MainTI_TUR);

        secondTiIdMap.put("Dmi", AddedTI_DMI);
        secondTiIdMap.put("Macd", AddedTI_MACD);
        secondTiIdMap.put("Mom", AddedTI_MTM);
        secondTiIdMap.put("Obv", AddedTI_OBV);
        secondTiIdMap.put("Roc", AddedTI_ROC);
        secondTiIdMap.put("Rsi", AddedTI_RSI);
        secondTiIdMap.put("Stc", AddedTI_STC);
        secondTiIdMap.put("Stc2", AddedTI_STC2);
        secondTiIdMap.put("Vol", AddedTI_VOL);
        secondTiIdMap.put("Will", AddedTI_William);
        secondTiIdMap.put("BW", AddedTI_BW);
        secondTiIdMap.put("PB", AddedTI_PB);
        secondTiIdMap.put("tur", AddedTI_TUR);
    }

    @Override
    public void clearData() {
        // TODO Auto-generated method stub

    }
}
