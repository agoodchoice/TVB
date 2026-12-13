package com.etnet.ui.chart.commchart.panel.composite.bean;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChartTiProcessor {

    public static final int MAIN_TI_SMA = 1;
    public static final int MAIN_TI_BB = 2;

    public static final int SECOND_TI_VOL = 3;
    public static final int SECOND_TI_RSI = 4;
    public static final int SECOND_TI_MACD = 5;
    public static final int SECOND_TI_DMI = 6;
    public static final int SECOND_TI_STC = 7;

    private static Map<String, Integer> nameToID = new HashMap<String, Integer>();
    private static Map<Integer, String> IDToName = new HashMap<Integer, String>();
    static {
        nameToID.put("Vol", SECOND_TI_VOL);
        nameToID.put("Rsi", SECOND_TI_RSI);
        nameToID.put("Macd", SECOND_TI_MACD);
        nameToID.put("Dmi", SECOND_TI_DMI);
        nameToID.put("Stc2", SECOND_TI_STC);

        IDToName.put(1, "Sma");
        IDToName.put(2, "BB");
        IDToName.put(3, "Vol");
        IDToName.put(4, "Rsi");
        IDToName.put(5, "Macd");
        IDToName.put(6, "Dmi");
        IDToName.put(7, "Stc2");
    }

    public static Integer getSecondTiID(String name) {
        return nameToID.get(name);
    }

    public static String getTiString(int id) {
        return IDToName.get(id);
    }

    public static boolean[] changeTiString(int id, List<String> mainTiList, List<String> secondTiList,
            boolean isChangeFirstTI) {
        String tiString = IDToName.get(id);
        if (tiString == null) {
            return new boolean[] { false, false };
        }
        boolean isChangeMianTi = false;
        boolean isChangeSecontTi = false;
        if (id < 3 && id > 0) {
            if (!mainTiList.contains(tiString)) {
                mainTiList.clear();
                mainTiList.add(tiString);
                isChangeMianTi = true;
            }
        } else if (id > 2) {
            int index = secondTiList.indexOf(tiString);
            if (isChangeFirstTI) {
                if (index == -1) {
                    isChangeSecontTi = true;
                    secondTiList.set(0, tiString);
                } else if (index != 0) {
                    isChangeSecontTi = true;
                    secondTiList.remove(tiString);
                    secondTiList.add(0, tiString);
                } else {
                    isChangeSecontTi = false;
                }
            } else {
                if (index == -1) {
                    isChangeSecontTi = true;
                    secondTiList.set(1, tiString);
                } else if (index != 1) {
                    isChangeSecontTi = true;
                    String tempTi = secondTiList.get(0);
                    secondTiList.remove(tempTi);
                    secondTiList.add(tempTi);
                } else {
                    isChangeSecontTi = false;
                }
            }
        }
        boolean result[] = { isChangeMianTi, isChangeSecontTi };
        return result;
    }
}
