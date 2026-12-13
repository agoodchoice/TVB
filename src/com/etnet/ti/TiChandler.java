/**
 * 2010-May-19 Created by Rocky
 * 
 **/

package com.etnet.ti;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainMap;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainStruct;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartTIMap;

public class TiChandler {
    // public static TiCalculator will = new WilliamCalcultor();
    // public static TiCalculator Sar = new SarCalculator();
    // public static SmaCalculator sma = new SmaCalculator();

    // private static Calculator calla = new Calculator(0, "will", new WilliamCalcultor());

    private static Calculator[] cals = { new Calculator(0, "Will", new WilliamCalcultor()),
            new Calculator(1, "Sar", new SarCalculator()), new Calculator(2, "Sma", new SmaCalculator()),
            new Calculator(3, "Rsi", new SriCalculator()), new Calculator(4, "BB", new BBollCalculator()),
            new Calculator(5, "Vol", new VolCalculator()), new Calculator(6, "Obv", new ObvCalculator()),
            new Calculator(7, "Roc", new RocCalculator()), new Calculator(8, "Mom", new MomCalculator()),
            new Calculator(9, "Dmi", new DmiCalculator()), new Calculator(10, "Stc", new StcCalculator(1)),
            new Calculator(11, "Macd", new MacdCalculator()), new Calculator(12, "Env", new EnvCalculator()),
            new Calculator(13, "BW", new BWCalculator()), new Calculator(14, "PB", new PBCalculator()),
            new Calculator(15, "Stc2", new StcCalculator(0)),// added for the STC2, slow STC
    };

    private static long lTime = 0;

    public synchronized static void TiHnaler(boolean bClear, ChartData chartData4Storage, Set<String> tiNamesSet) {
        // Step 1: retrieve mainChat from chartData4Storage
        // if(chartData4Screen == null)
        // {
        // chartData4Screen = new ChartData();
        // }
        //		 

        ChartMainMap data4MainChart = chartData4Storage.getMainMap();
        // chartData4Screen.setMainMap(data4ChartMain);

        // Step2: cover the original data from one format to another

        boolean bHigh = true;
        boolean bLow = true;
        boolean bClose = true;
        boolean bVolume = true;

        OringalData originalData = new OringalData();
        Set dataSet = data4MainChart.getMap().keySet();
        Iterator dateIt = dataSet.iterator();

        originalData = new OringalData();
        List<String> dateList = new ArrayList<String>();
        List<Double> openList = new ArrayList<Double>();
        List<Double> highList = new ArrayList<Double>();
        List<Double> lowList = new ArrayList<Double>();
        List<Double> closeList = new ArrayList<Double>();
        List<Long> volumeList = new ArrayList<Long>();

        originalData.setHighList(highList);
        originalData.setLowList(lowList);
        originalData.setOpenList(openList);
        originalData.setCloseList(closeList);
        originalData.setVolumeList(volumeList);
        originalData.setDate(dateList);
        
        originalData.setVol_1_mock(chartData4Storage.isVol_1_mock());
        
        int type = DataLoadScreen.getTypeFromCode(chartData4Storage.getStockStock()); // 2: index
        // System.out.println(chartData4Storage.getStockStock() +"\t " + type);
        while (dateIt.hasNext()) {
            String date = (String) dateIt.next();

            ChartMainStruct oneData = data4MainChart.getMap().get(date);
            if (type == 2) {
                if ((oneData.getHigh() != 0d && oneData.getLow() != 0d && oneData.getOpen() != 0d && oneData.getClose() != 0d)
                        || oneData.getVolume() != 0d) {
                    dateList.add(date);

                    highList.add(oneData.getHigh());
                    lowList.add(oneData.getLow());
                    openList.add(oneData.getOpen());
                    closeList.add(oneData.getClose());
                    volumeList.add(oneData.getVolume());
                }
            } else {
                if (oneData.getHigh() != 0d && oneData.getLow() != 0d && oneData.getOpen() != 0d
                        && oneData.getClose() != 0d && oneData.getVolume() != 0d) {
                    dateList.add(date);

                    highList.add(oneData.getHigh());
                    lowList.add(oneData.getLow());
                    openList.add(oneData.getOpen());
                    closeList.add(oneData.getClose());
                    volumeList.add(oneData.getVolume());
                }
            }
        }

        // originalData.setDate(data4ChartMain.get)

        // Step 3: Get the TiDate. It could be map later. There is only 3 TIs at present.
        Iterator it = tiNamesSet.iterator();
        Map<String, ChartTIMap> wholeTiMap = chartData4Storage.getWholeTiMap();
        if (bClear)
            wholeTiMap.clear();
        while (it.hasNext()) {
            String tiName = (String) it.next();

            TiCalculator cal = getCalculator(tiName);
            if (cal != null) {
                if (!bHigh && !bLow && !bClose && !bVolume) {
                    wholeTiMap.get(tiName).setIsUpdate(false);
                    continue;
                }
                if ("Vol".equalsIgnoreCase(tiName) && !bVolume) {
                    wholeTiMap.get(tiName).setIsUpdate(false);
                    continue;
                }
                if ("Roc".equalsIgnoreCase(tiName) && !bClose) {
                    wholeTiMap.get(tiName).setIsUpdate(false);
                    continue;
                }
                if ("Sma".equalsIgnoreCase(tiName) && !bClose) {
                    wholeTiMap.get(tiName).setIsUpdate(false);
                    continue;
                }
                if ("Sar".equalsIgnoreCase(tiName) && !bHigh && !bLow) {
                    wholeTiMap.get(tiName).setIsUpdate(false);
                    continue;
                }
                if ("Will".equalsIgnoreCase(tiName) && !bClose && !bHigh && !bLow) {
                    wholeTiMap.get(tiName).setIsUpdate(false);
                    continue;
                }
                if ("Stc".equalsIgnoreCase(tiName) && !bClose && !bHigh && !bLow) {
                    // System.err.println("Stc ......in TIChandler");
                    wholeTiMap.get(tiName).setIsUpdate(false);
                    continue;
                }
                if ("Stc2".equalsIgnoreCase(tiName) && !bClose && !bHigh && !bLow) {
                    // System.err.println("Stc2 ......in TIChandler");
                    wholeTiMap.get(tiName).setIsUpdate(false);
                    continue;
                }

                if ("Rsi".equalsIgnoreCase(tiName) && !bClose) {
                    wholeTiMap.get(tiName).setIsUpdate(false);
                    continue;
                }
                if ("PB".equalsIgnoreCase(tiName) && !bClose && !bHigh && !bLow) {
                    wholeTiMap.get(tiName).setIsUpdate(false);
                    continue;
                }
                if ("BW".equalsIgnoreCase(tiName) && !bClose && !bHigh && !bLow) {
                    wholeTiMap.get(tiName).setIsUpdate(false);
                    continue;
                }
                if ("BB".equalsIgnoreCase(tiName) && !bClose && !bHigh && !bLow) {
                    wholeTiMap.get(tiName).setIsUpdate(false);
                    continue;
                }
                if ("Mom".equalsIgnoreCase(tiName) && !bClose) {
                    wholeTiMap.get(tiName).setIsUpdate(false);
                    continue;
                }
                if ("Macd".equalsIgnoreCase(tiName) && !bClose && !bHigh && !bLow) {
                    wholeTiMap.get(tiName).setIsUpdate(false);
                    continue;
                }
                if ("Env".equalsIgnoreCase(tiName) && !bClose) {
                    wholeTiMap.get(tiName).setIsUpdate(false);
                    continue;
                }
                if ("Dmi".equalsIgnoreCase(tiName) && !bClose && !bHigh && !bLow) {
                    wholeTiMap.get(tiName).setIsUpdate(false);
                    continue;
                }
                originalData.setTiMap(wholeTiMap);
                cal.setOringalData(originalData);
                ChartTIMap tiMap = cal.Format();
                tiMap.setIsUpdate(true);
                wholeTiMap.put(tiName, tiMap);
            } else {
                wholeTiMap.put(tiName, null);
            }
        }

        return;
    }

    public static long getTime() {
        return lTime;
    }

    public static void setTime(long time) {
        lTime = time;
    }

    public static TiCalculator getCalculator(String tiName) {
        if (tiName == null) {
            return null;
        }

        TiCalculator cal = null;

        for (int i = 0; i < cals.length; i++) {
            if (tiName.equalsIgnoreCase(cals[i].tiName)) {
                cal = cals[i].cal;
                break;
            }
        }

        return cal;
    }

    private static class Calculator {
        public int index = 0;
        public String tiName = null;
        public TiCalculator cal = null;

        public Calculator(int index, String tiName, TiCalculator cal) {
            this.index = index;
            this.tiName = tiName;
            this.cal = cal;
        }
    }
}
