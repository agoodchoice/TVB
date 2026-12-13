package com.etnet.storage.structformatter.chartformatter;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import com.etnet.storage.struct.fieldstruct.chartstruct.ChartDataStruct4Warrant;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainMap4Warrant;
import com.etnet.storage.structformatter.FieldFormatter;
import com.etnet.ui.chart.ETChartUtil;

/**
 * Chart Formatter To process dayly, monthly chart
 * 
 * @classname : WarrantChartFormatter.java
 * @author : Rocky
 * @version :
 * @data : 2010-06-18
 */
public class WarrantChartFormatter extends FieldFormatter {// implements
    // ChartFormatter {

    private static WarrantChartFormatter chartFormatter;

    private WarrantChartFormatter() {

    }

    public static WarrantChartFormatter getInstance() {
        if (chartFormatter == null) {
            chartFormatter = new WarrantChartFormatter();
        }
        return chartFormatter;
    }

    public synchronized Object formatString(String value) {
        return null;
    }

    /**
     * From HS 1995-05-16 16:06:00,4.592,5.008,4.425,4.508,5308092 1995-05-17 16:06:00,4.425,4.842,4.258,4.758,3053401
     * return ChartMainMap4Warrant
     */
    public synchronized Object formatList(List<String> value) {
        List<String> chartList;
        if (value == null)
            return null;

        chartList = (List<String>) value;

        ChartMainMap4Warrant chartData = new ChartMainMap4Warrant();
        // ChartData chartData = (ChartData)
        // iqStorageController.getIQStorage(code).getFieldValueMap().get(field);
        //
        // if (chartData == null) {
        // chartData = new ChartData();
        // iqStorageController.getIQStorage(code).getFieldValueMap().put(field,
        // chartData);
        // }

        // ChartMainMap chartMainMap = chartData.getMainMap();
        // Set<String> refreshKeysSet = chartData.getRefreshKeySet();
        Long previousNo4Warr = null;
        Long currentNo4Warr = null;

        String stockCode = null;

        for (int i = 0; i < chartList.size(); i++) {
            ChartDataStruct4Warrant chartMainStruct = new ChartDataStruct4Warrant();

            String valueString = chartList.get(i);
            String[] values = valueString.split(",");
            if (values == null || values.length <= 1 || values[0] == "")
                return null;
            int indexofValue = 0;

            chartMainStruct.setStockCode(values[indexofValue++]);

            if (stockCode == null) {
                stockCode = chartMainStruct.getStockCode();
            }

            chartMainStruct.setDate(values[indexofValue++]);

            String dateString = values[indexofValue - 1];
            Date date = new Date(Long.parseLong(dateString));
            SimpleDateFormat format = ETChartUtil.getDateFormat_GMT8("yyyyMMdd");
            String realDate = format.format(date);
            // System.err.println("WarrantCharFormat Date=" + realDate);

            // refreshKeysSet.add(realDate);
            chartMainStruct.setDate(realDate);

            chartMainStruct.setAvgpricebuy(Double.valueOf(values[indexofValue++])); // 2
            chartMainStruct.setLpbuy(Long.valueOf(values[indexofValue++])); // 3
            chartMainStruct.setAvgpricesell(Double.valueOf(values[indexofValue++])); // 4
            chartMainStruct.setLpsell(Long.valueOf(values[indexofValue++])); // 5

            chartMainStruct.setOutstanding(Long.valueOf(values[indexofValue++])); // 6
            chartMainStruct.setOutstandingpercent(Double.valueOf(values[indexofValue++])); // 7

            chartMainStruct.setSharestraded(Long.valueOf(values[indexofValue++])); // 8
            chartMainStruct.setNoofwar(Long.valueOf(values[indexofValue++])); // 9
            chartMainStruct.setIv(Double.valueOf(values[indexofValue++])); // 0

            chartMainStruct.setHv20(Double.valueOf(values[indexofValue++])); // 1
            chartMainStruct.setRs19(Double.valueOf(values[indexofValue++])); // 2
            chartMainStruct.setRsi14(Double.valueOf(values[indexofValue++])); // 3

            chartMainStruct.setUnderlyhv(Double.valueOf(values[indexofValue++])); // 4
            chartMainStruct.setClose(Double.valueOf(values[indexofValue++])); // 5

            // Additional logic
            previousNo4Warr = currentNo4Warr;

            currentNo4Warr = chartMainStruct.getNoofwar();
            Long lpBuy = chartMainStruct.getLpbuy();
            Long lpSell = chartMainStruct.getLpsell();
            Long sharestraded = chartMainStruct.getSharestraded();

            // calculate others
            long others = sharestraded.longValue();
            chartMainStruct.setDraw(true);

            if (lpBuy != null && lpSell != null) {
                others = sharestraded.longValue() - lpBuy.longValue() - lpSell.longValue();
                chartMainStruct.setOthers4Common(others);
            }

            if (others < 0) {
                chartMainStruct.setDraw(false);
            }

            // calculate further Issues
            if (previousNo4Warr != null && currentNo4Warr != null
                    && currentNo4Warr.longValue() - previousNo4Warr.longValue() >= 1) {

                chartMainStruct.setFurtherSell(chartMainStruct.getLpsell());
                chartMainStruct.setFurtherBuy(chartMainStruct.getLpbuy());

                chartMainStruct.setOthers4Further(chartMainStruct.getOthers4Common());

                chartMainStruct.setLpsell(null);
                chartMainStruct.setLpbuy(null);
                chartMainStruct.setOthers4Common(null);
            }

            // 1 Int cwarcd
            // 2 Date cdate
            // 3 Double Cavgpricebuy
            // 4 Long Clpbuy LP sold/brought
            // 5 Double Cavgpricesell
            // 6 Long Clpsell LP sold/brought
            // 7 Long Coutstanding Outstanding Qty
            // 8 double coutstandingpercent % Outstanding Qty
            // 9 Long csharestraded Volume
            // 10 Long cnoofwar
            // 11 Double Civ % Implied Volatility
            // 12 Double Chv20
            // 13 Double Crs19
            // 14 Double Crsi14
            // 15 Double Cunderlyhv Underlying %H.V.
            // 16 Double cclose Close price
            if (sharestraded > 0) {
                chartData.addToMap(chartMainStruct.getDate(), chartMainStruct);
            }

            // System.out.println("sharestraded=" + sharestraded + ",lpBuy=" + lpBuy + ",lpSell=" + lpSell + ",others="
            // + others + ",realDate=" + realDate);
        }

        chartData.setStockStock(stockCode);
        return chartData;
    }

    public String getField() {
        // TODO Auto-generated method stub
        return null;
    }

}
