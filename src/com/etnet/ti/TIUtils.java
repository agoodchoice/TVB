package com.etnet.ti;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

// import com.etnet.chart.data.ChartOriginalData;

// import com.etnet.chart.StockInfoArray;

public class TIUtils {

    public static final int STOCK_OPENPRICE = 0;
    public static final int STOCK_HIGHPRICE = 1;
    public static final int STOCK_LOWPRICE = 2;
    public static final int STOCK_CLOSEPRICE = 3;
    public static final int STOCK_VOLUME = 4;
    public static final int STOCK_WCLOSEPRICE = 5;

    public static ArrayList<Double> getDMIData() {
        return null;
    }

    // 求RSI对应sma 数据时专用的函数
    public static List<Double> getRSIMAData(List<Double> closeDataList, List<Double> rsiData, int rsiSpan, int smaSpan) {
        int i;
        double fSum;
        List<Double> rsimaData = new ArrayList<Double>();
        // int calcDataSize = closeDataList.size() + 1;
        // beacuse of modifying RSIData.remove(RSIData.size-1)
        int calcDataSize = closeDataList.size();

        int iFirstValid = rsiSpan + smaSpan - 1;
        if (iFirstValid > rsiSpan && iFirstValid < calcDataSize) {

            for (i = 0; i < iFirstValid; i++) {
                rsimaData.add(rsiData.get(i));
            }

            for (i = iFirstValid; i < calcDataSize; i++) {
                fSum = getSumOfRSI2(i, smaSpan, rsiData);
                double t = fSum / (smaSpan);
                rsimaData.add(t);
            }
        } else {
            rsimaData = null;
        }
        return rsimaData;
    }

    private static double getSumOfRSI2(int i, int n, List<Double> rsiData) {
        double sum = 0;

        for (int j = i; j >= i - n + 1; j--) {
            if (j < 0) {
                break;
            }
            sum += rsiData.get(j);
        }
        return sum;
    }

    /**
     * return the TI(technology index) of SMALineData.
     * 
     * @param closeDataList
     * @param day
     * @return
     */
    public static List<Double> getSMADataList(List<Double> closeDataList, int day) {
        List<Double> smaDataList = new ArrayList<Double>();
        int clslen = closeDataList.size();
        if (day > 1) {
            if (clslen >= day - 1) {
                double sum = 0;
                for (int i = 0; i < day - 1; i++) {
                    sum += closeDataList.get(i);
                }
                for (int i = day - 1; i < clslen; i++) {
                    sum += closeDataList.get(i);
                    smaDataList.add(sum / day);
                    sum -= closeDataList.get(i - (day - 1));
                }
            }
            return smaDataList;
        }
        return null;
    }

    public static List<Double> getWillSMADataList(List<Double> closeDataList, int day) {
        List<Double> smaDataList = new ArrayList<Double>();
        int clslen = closeDataList.size();
        if (day > 1) {
            if (clslen >= day - 1) {
                double sum = 0;
                for (int i = 0; i < day - 1; i++) {
                    sum += closeDataList.get(i);
                }
                for (int i = day - 1; i < clslen; i++) {
                    sum += closeDataList.get(i);
                    smaDataList.add((sum / day));
                    sum -= closeDataList.get(i - (day - 1));
                }
            }
            return smaDataList;
        }
        return null;
    }

    // There only to test the stability of SMA.
    public static List<Double> getWillSMADataList2(List<Double> closeDataList, int day) {
        List<Double> smaDataList = new ArrayList<Double>();
        int clslen = closeDataList.size();

        if (day <= 1 || clslen < day) {
            return null;
        }

        double sum = 0;
        for (int i = 0; i < day - 1; i++) {
            sum += closeDataList.get(i);
        }

        for (int i = day - 1; i < clslen; i++) {
            sum += closeDataList.get(i);
            smaDataList.add((sum / day));
            sum -= closeDataList.get(i - (day - 1));
        }

        return smaDataList;
    }

    // get RSI chart data
    public static List<Double> getRSIDataList(List<Double> closeDataList, double openPrice, int day) {
        int size = closeDataList.size() + 1;
        double[] rsiUpData = new double[size];
        double[] rsiDnData = new double[size];

        // 取得RSI 计算公式的Postive和Negative得值
        calcUpDnValue(rsiUpData, rsiDnData, closeDataList, openPrice);

        int i;
        int rsiTimeSpan = day; // 14
        int iFirstValid = rsiTimeSpan;

        double fUpSum, fDnSum;
        double fMidVal = 50.0f;
        double fZero = 0.00001f;
        ArrayList<Double> rsiDatalist = new ArrayList<Double>();

        if (iFirstValid < size) {
            for (i = 0; i < iFirstValid; i++) {
                rsiDatalist.add(fMidVal);
            }
            i = iFirstValid;
            fUpSum = getSum(rsiUpData, i - rsiTimeSpan + 1, i);
            fDnSum = getSum(rsiDnData, i - rsiTimeSpan + 1, i);
            // System.out.println("[new ChartRSI ::] fUpSum["+i+"]  =" + fUpSum+"  and  fDnSum["+i+"] =" + fDnSum);
            if (Math.abs(fUpSum + fDnSum) < fZero) // Both are ZERO
            {
                rsiDatalist.set(i, fMidVal);
            } else {
                double rsi = fMidVal + (fUpSum - fDnSum) / (fUpSum + fDnSum) * 50.0f;
                rsiDatalist.add(rsi);
            }
            // System.out.println("[new ChartRSI ::] RSIData[" +i +"] =" + rsiDatalist.get(i));
            for (i = iFirstValid + 1; i < size; i++) {
                fUpSum = rsiUpData[i] + fUpSum / (rsiTimeSpan) * (rsiTimeSpan - 1);
                fDnSum = rsiDnData[i] + fDnSum / (rsiTimeSpan) * (rsiTimeSpan - 1);
                // System.out.println("[new ChartRSI ::] fUpSum["+i+"]  =" + fUpSum+"  and  fDnSum["+i+"] =" + fDnSum);
                if (Math.abs(fUpSum + fDnSum) < fZero) // Both are ZERO
                {
                    rsiDatalist.add(fMidVal);
                } else {
                    double rsi = fMidVal + (fUpSum - fDnSum) / (fUpSum + fDnSum) * 50.0f;
                    rsiDatalist.add(rsi);
                }
                // System.out.println("[new ChartRSI ::] RSIData[" +i +"] =" + rsiDatalist.get(i));
            }
            // System.out.println("[new ChartRSI ::] RSIData =\n" + rsiDatalist.toString());
            return rsiDatalist;
        }
        return null;
    }

    /**
     * @param rsiUpData
     * @param rsiDnData
     * @param closeDataList
     */
    public static void calcUpDnValue(double[] rsiUpData, double[] rsiDnData, List<Double> closeDataList,
            double openPrice) {
        double fDiff = 0;
        double fZero = 0.00001f;
        int size = closeDataList.size() + 1;

        rsiUpData[0] = 0;
        rsiDnData[0] = 0;

        double[] closePrices = listToArray(closeDataList);

        // risUpdata[0],rsiDnData[0] i 只取不到0，故需另外赋值
        // getClosePrice(double[] closePrices, int iDate, double openPrice) {
        for (int i = 1; i < size; i++) {
            fDiff = getClosePrice(closePrices, i + 1, openPrice) - getClosePrice(closePrices, i, openPrice);
            // fDiff = closeDataList.get(i) - closeDataList.get(i - 1);
            // System.out.println("=====>> fDiff=" + fDiff);
            if (fDiff > fZero) {
                rsiUpData[i] = fDiff;
                rsiDnData[i] = 0;
            } else if (fDiff < -fZero) {
                rsiUpData[i] = 0;
                rsiDnData[i] = -fDiff;
            } else {
                rsiUpData[i] = 0;
                rsiDnData[i] = 0;
            }
        }
    }

    public static double getClosePrice(double[] closePrices, int iDate, double openPrice) {
        double price = 0.0f;
        if (closePrices == null || closePrices.length < iDate) {
            return 0.0f;
        }
        if (iDate <= 0) {
            return openPrice;
        }
        price = closePrices[iDate - 1];
        return price;
    }

    public static double getHighPrice(double[] highPrices, int iDate, double openPrice) {

        double price = 0.0f;
        if (iDate <= 0) {
            return openPrice;
        }
        price = highPrices[iDate - 1];
        return price;
    }

    public static Double getMaxPrice(List dataPrices) {
        double price = (Double) dataPrices.get(0);
        for (int i = 1; i < dataPrices.size(); i++) {
            double tempPrices = (Double) dataPrices.get(i);
            if (price < tempPrices) {
                price = tempPrices;
            }
        }
        return price;
    }

    public static Double getMinPrice(List dataPrices) {
        double price = (Double) dataPrices.get(0);
        for (int i = 1; i < dataPrices.size(); i++) {
            double tempPrices = (Double) dataPrices.get(i);
            if (price > tempPrices) {
                price = tempPrices;
            }
        }
        return price;
    }

    public static double getLowPrice(double[] lowPrices, int iDate, double openPrice) {
        double price = 0.0f;
        if (iDate <= 0) {
            return openPrice;
        }
        price = lowPrices[iDate - 1];
        return price;
    }

    public static double getSum(double[] dArray, int iStart, int iEnd) {
        double dResult = 0;
        int iTrueStart = Math.min(iStart, iEnd);
        int iTrueEnd = Math.max(iStart, iEnd);

        if (iTrueStart >= dArray.length || iTrueEnd < 0) {
            return 0;
        } else {
            iTrueStart = Math.max(iTrueStart, 0);
            iTrueEnd = Math.min(iTrueEnd, dArray.length - 1);
            for (int i = iTrueStart; i <= iTrueEnd; i++) {
                dResult += dArray[i];
            }
        }
        return dResult;
    }

    public static double[] getStockValue(OringalData chartOriginalData, int n, String codeType) {
        double array[] = null;

        switch (n) {
        case STOCK_OPENPRICE:
            array = listToArray(chartOriginalData.getOpenList());// .getOpenDataList()); // objData.openPrice;
            break;

        case STOCK_HIGHPRICE:
            array = listToArray(chartOriginalData.getHighList());// .getHighDataList()); // objData.highPrice;
            break;

        case STOCK_LOWPRICE:
            array = listToArray(chartOriginalData.getLowList());// .getLowDataList()); // objData.lowPrice;
            break;

        case STOCK_CLOSEPRICE:
            array = listToArray(chartOriginalData.getCloseList());// .getCloseDataList()); // objData.closePrice;
            break;

        case STOCK_VOLUME:
            if (codeType.equals("STOCK")) {
                array = listToArray2(chartOriginalData.getVolumeList());// .getVolumeDataList()); // objData.volume;
            } else if (codeType.equals("INDEX")) {
                array = listToArray(chartOriginalData.getTurnover());// .getTurnoverDataList());
            } else {
                //
            }
            break;

        case STOCK_WCLOSEPRICE:
            int len = chartOriginalData.getOpenList().size();
            array = new double[len]; // [objData.openPrice.length];
            for (int i = 0; i < len; i++) {
                // array[i] = (objData.closePrice[i] * 2 + objData.highPrice[i]
                // + objData.lowPrice[i]) / 4;
                array[i] = (chartOriginalData.getCloseList().get(i) * 2 + chartOriginalData.getHighList().get(i) + chartOriginalData
                        .getLowList().get(i)) / 4;
            }
            break;

        default:
            break;
        }

        return array;
    }

    public static double[] getStockPowerAvg(double[] array, double iPow, int n) {

        double[] avg = new double[array.length];

        if (n > 1) {
            if (array.length >= n - 1) {
                double sum = 0;

                for (int i = 0; i < n - 1; i++) {
                    sum += Math.pow(array[i], iPow) / n;
                }
                for (int i = n - 1; i < array.length; i++) {
                    sum += Math.pow(array[i], iPow) / n;

                    /*
                     * double sum = 0d; for (int j = i - n + 1; j <= i; j++) { sum += (Math.pow(array[j], iPow)) / n; }
                     */
                    avg[i] = sum;
                    sum -= Math.pow(array[i - n + 1], iPow) / n;
                }
            }
        }
        return avg;
    }

    public static double[] getStockAvg(double[] array, int n) {
        double[] avg = new double[array.length];
        if (n > 1) {
            if (array.length >= n - 1) {
                double sum = 0;

                for (int i = 0; i < n - 1; i++) {
                    sum += array[i];
                }
                for (int i = n - 1; i < array.length; i++) {
                    sum += array[i];
                    avg[i] = sum / n;
                    sum -= array[i - n + 1];
                }
            }
        }
        return avg;
    }

    public static double min(double[] dArray, int iStart, int iEnd) {
        double dResult = 0;

        int iTrueStart = Math.min(iStart, iEnd);
        int iTrueEnd = Math.max(iStart, iEnd);

        if (iTrueStart >= dArray.length || iTrueEnd < 0) {
            return 0;
        } else {
            iTrueStart = Math.max(iTrueStart, 0);
            iTrueEnd = Math.min(iTrueEnd, dArray.length - 1);
            dResult = dArray[iTrueStart];
            for (int i = iTrueStart + 1; i <= iTrueEnd; i++) {
                if (dResult > dArray[i]) {
                    dResult = dArray[i];
                }
            }
        }
        return dResult;
    }

    public static double max(double[] dArray, int iStart, int iEnd) {
        double dResult = 0;

        int iTrueStart = Math.min(iStart, iEnd);
        int iTrueEnd = Math.max(iStart, iEnd);

        if (iTrueStart >= dArray.length || iTrueEnd < 0) {
            return 0;
        } else {
            iTrueStart = Math.max(iTrueStart, 0);
            iTrueEnd = Math.min(iTrueEnd, dArray.length - 1);
            dResult = dArray[iTrueStart];
            for (int i = iTrueStart + 1; i <= iTrueEnd; i++) {
                if (dResult < dArray[i]) {
                    dResult = dArray[i];
                }
            }
        }
        return dResult;
    }

    public static double[] listToArray(List<Double> arrayList) {
        if (arrayList != null) {
            double array[] = new double[arrayList.size()];
            for (int i = 0; i < arrayList.size(); i++) {
                array[i] = arrayList.get(i);
            }
            return array;
        }
        return null;
    }

    public static double[] listToArray2(List<Long> arrayList) {
        if (arrayList != null) {
            double array[] = new double[arrayList.size()];
            for (int i = 0; i < arrayList.size(); i++) {
                array[i] = arrayList.get(i);
            }
            return array;
        }
        return null;
    }

    public static ArrayList<Double> arrayToList(double[] doubleArray) {
        ArrayList<Double> array = null;
        if (doubleArray != null) {
            array = new ArrayList<Double>();
            for (int i = 0; i < doubleArray.length; i++) {
                array.add(doubleArray[i]);
            }
        }
        return array;
    }

    public static void arrayToList(double[] doubleArray, List<Double> list4Array) {
        // ArrayList<Double> array = null;
        if (doubleArray != null && list4Array != null) {
            // array = new ArrayList<Double>();
            for (int i = 0; i < doubleArray.length; i++) {
                list4Array.add(doubleArray[i]);
            }
        }
        // return array;
    }

    public static double[] getStockEMA(double[] array, int n) {
        double[] EMAValue = new double[array.length];

        if (n > 1) {
            if (array.length >= 1) {
                EMAValue[0] = array[0];
                for (int i = 1; i < array.length; i++) {
                    EMAValue[i] = ((double) (n - 1) / (double) (n + 1)) * EMAValue[i - 1]
                            + ((double) 2 / (double) (n + 1)) * array[i];
                }
            }
        } else {
            for (int i = 0; i < array.length; i++) {
                EMAValue[i] = array[i];
            }
        }

        return EMAValue;
    }

    public static double getWilla(double high, double low, double close) {
        double willPrices = (high - close) / (high - low) * (-100.00d);
        return willPrices;
    }

    public static double dataFormat(double data) {
        DecimalFormat r = new DecimalFormat();
        r.applyPattern("#0.000");// 保留小数位数，不足会补零
        return new Double(r.format(data)).doubleValue();
    }

    public static void ListCopy(List dest, List src) {
        for (int i = 0; i < src.size(); i++) {
            dest.add(src.get(i));
        }
    }
}
