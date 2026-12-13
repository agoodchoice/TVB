package com.etnet.commandcontroller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

import com.etnet.client.IQClient;
import com.etnet.client.StaticConst;
import com.etnet.listener.ListenerController;
import com.etnet.network.http.HTTPConnectController;
import com.etnet.network.http.HTTPConnectController.ReqTypeOfChart;
import com.etnet.storage.StructFormatter;
import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.FieldStruct;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainStruct;
import com.etnet.storage.struct.fieldstruct.chartstruct.Sma4SinglQuotation;
import com.etnet.storage.structformatter.chartformatter.ChartFormatter;
import com.etnet.storage.structformatter.chartformatter.grouping.GroupingController;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;

/**
 * @classname : ChartCommand.java
 * @author : chris
 * @version :
 * @data : 2010-3-30
 */
public class ChartCommand {

    private HTTPConnectController httpConnectController;
    private ListenerController listenerController;
    IQStorageController iqStorageController;

    /** The map is for couting the codeInTIMap */
    /** key:code field Screen TI */
    Map<String, Map<String, Map<Screen, Map<String, Integer>>>> codeInScreenTIMap = new ConcurrentHashMap<String, Map<String, Map<Screen, Map<String, Integer>>>>();
//    ArrayList<String> unitO= new ArrayList<String>();
//    
//    unitO.add("FOREX.XAU/USD");
//    
//    {
//		
//			add("FOREX.XAU/USD");
//			add("FOREX.XPT/USD");
//			add("FOREX.XAG/USD");
//			add("FOREX.XPD/USD");									
//		
//	}
    public void setIQStorageController(IQStorageController iqStorageController) {
        this.iqStorageController = iqStorageController;
    }

    public void sendGetData(String code, String field, Screen screen, ReqTypeOfChart reqTypeOfChart) {

    	IQClient.print_reconn_HTTPChart("--In sendGetData(),---code=" + code +"\t fid=" + field + "\t screen=" + screen +"\t reqTypeOfChart=" + reqTypeOfChart);
    	
        String urlString = "";
        String postString = "";
        String type = null;
        type = field.substring(1);
        FieldStruct fieldStruct = null;
        String tempCode = code;

        urlString = httpConnectController.CHARTURL;
        switch (reqTypeOfChart) {
        case Future:
            urlString = httpConnectController.CHARTURL4Future;
            postString = HTTPConnectController.MINTYPE;
            break;
        case Index_SZ:
        case Index_SH:	
        case Index:
            urlString = httpConnectController.CHARTURL4Index;
            postString = HTTPConnectController.MINTYPE;
            // if (GroupingController.getSecurityType(code) != GroupingController.INDEX_SH) {//David
            if (!GroupingController.is_SH_Index(code) && !GroupingController.is_SZ_Index(code)) {// Added by Rocky
                tempCode = code.substring(code.indexOf(".") + 1);
            }
            break;
        case Stock:
            urlString = httpConnectController.CHARTURL;
            postString = HTTPConnectController.MINTYPE;
            break;
        case Forex:
            urlString = httpConnectController.Forex_URL;
            postString = HTTPConnectController.Forex_URL_POST + HTTPConnectController.MINTYPE;
            if(DataLoadScreen.isFOREX(code)) {
                if (field.equalsIgnoreCase(StaticConst.DAILY_LAST2_FID)) {
                	postString = HTTPConnectController.Forex_URL_POST_2DAYS + HTTPConnectController.MINTYPE;
                }
            }
            break;            
        }

        // urlString = urlString.replaceAll(IQClient.httpIP , "http://202.62.215.31"); // 5 minuters, 15 minuters, Daily
        // //HSI/FHSI1

        String typeBit[] = field.split("_");
        if (typeBit.length > 1) {
            type = typeBit[1];
        }

        if (field.endsWith("TO")) {// Today Only... "5S1"
            postString = postString + type + httpConnectController.CODE + tempCode + HTTPConnectController.ONLY_TODAY;
            postString = postString.substring(1);
            fieldStruct = httpConnectController.sendGetData(code, field, urlString, postString, true);

        } else {
            postString = postString + type + httpConnectController.CODE + tempCode
                    + HTTPConnectController.NOT_ONLY_TODAY;
            postString = postString.substring(1);
            if (field.equalsIgnoreCase("CI_100_60D")) {
                postString += "&limit=59";
            }
            if(code.equalsIgnoreCase("FOREX.XAU/USD") || code.equalsIgnoreCase("FOREX.XPT/USD") 
            		|| code.equalsIgnoreCase("FOREX.XAG/USD") || code.equalsIgnoreCase("FOREX.XPD/USD")) {
            	postString += "&unit=O";
           }
            
			//if(unitO.contain(code)) {
			//	postString += "&unit=O";
			//}
			
            if(DataLoadScreen.isFOREX(code)) {
            	postString += "&dataType=hist_today";

            }
            fieldStruct = httpConnectController.sendGetData(code, field, urlString, postString, true);
        }

        QuoteStruct quoteStruct = new QuoteStruct(code);
        Map fieldValueMap = quoteStruct.getFieldValueMap();
        fieldValueMap.put(field, fieldStruct);
        quoteStruct.setFieldValueMap(fieldValueMap);
        listenerController.updateStorage(quoteStruct);
        QuoteQueue queue = new QuoteQueue();
        queue.addStruct(quoteStruct);
        queue.setHttpData(true);
        screen.update(queue);
        // listenerController.informQuote(quoteStruct);
    }

    // Warrant
    public void getWarrantata4Chart(String hCode, Screen screen) {

        // String tmpFID = "I1000";
        String tmpFID = "CI_Warrant"; // Modified by Rocky
        String type = "100";
        // hCode = "20085";// 22456";

        // hCode = "1398"; // hard code
        // FieldStruct fieldStruct4H = httpConnectController.sendGetData(hCode, field, httpConnectController.CHARTURL
        // + type + httpConnectController.CODE + hCode + httpConnectController.LIMITof30);

        String urlString = httpConnectController.CHARTURL4Warrant;
        String postString = HTTPConnectController.WARCD + type + httpConnectController.CODE + hCode
                + httpConnectController.LIMITof30;
        postString = postString.substring(1);
        FieldStruct chardata4Warrant = httpConnectController.sendGetData4Warrant(hCode, tmpFID, urlString, postString,
                                                                                 true);

        // Step 5: inform the screen.
        QuoteStruct quoteStruct = new QuoteStruct(hCode);
        Map fieldValueMap = quoteStruct.getFieldValueMap();

        // ChartData premium4AH = new ChartData();

        fieldValueMap.put(ResManager.getFieldID("Data4Warrant"), chardata4Warrant);

        // ChartMainMap4Warrant chartData = new ChartMainMap4Warrant();

        // chartData.setFieldID(ResManager.getFieldID("Data4Warrant"));
        // fieldValueMap.put(chartData.getFieldID(), chartData);

        // fieldValueMap.put("data4H", data4H);
        // fieldValueMap.put("data4A", data4A);

        QuoteQueue quoteQueue = new QuoteQueue();
        quoteQueue.addStruct(quoteStruct);
        quoteQueue.setHttpData(true);
        screen.update(quoteQueue);
    }

    // public double getLastRMBRate() {
    // String urlString = httpConnectController.CHARTURL4Index;
    // String postString = "minType=103" + httpConnectController.AHCurrencyRateOf60;
    // FieldStruct tempStruct = httpConnectController.getRMBCurrRate(urlString, postString);
    // ChartData tempChartData = (ChartData) tempStruct;
    // Iterator it = tempChartData.getMainMap().getMap().keySet().iterator();
    // String lastDay = null;
    // while (it.hasNext()) {
    // lastDay = (String) (it.next());
    // }
    // return tempChartData.getMainMap().getStruct(lastDay).getClose().doubleValue();
    // }

    public void getDTDCData4Chart(String mainCode, String dtdcCode, String dtdcCurrency, Screen screen) {
        if ((mainCode == null) || (dtdcCode == null)) {
            return;
        }
        if (!(dtdcCurrency.equals("CNY") || dtdcCurrency.equals("HKD"))) {
            return;
        }
        // if(dtdcCurrency.equals("CNY")){
        // String tempString = mainCode;
        // mainCode = dtdcCode;
        // dtdcCode = tempString;
        // }
        // String field = "I100";
        String Ffield = "CI_100_DTDC";
        String indexField = "103";
        final double Zero4Double = 0.0001;

        String type = "100";// field.substring(1); // type = 100;

        // Sma4SinglQuotation sma = new Sma4SinglQuotation();

        // Step1: Get the AH currency Rate data. it may have stored in memory.
        // //The same format for you.
        String currCode = "RMB";
        String urlString = httpConnectController.CHARTURL4Index;
        String postString = HTTPConnectController.MINTYPE;

        boolean isNeedHttpReq4Rate = true;
        QuoteStruct storage = iqStorageController.getIQStorage(currCode);
        Map fieldValueMap = storage.getFieldValueMap();
        FieldStruct fieldStruct4CurrRate = (FieldStruct) fieldValueMap.get(Ffield);

        if (fieldStruct4CurrRate != null && fieldStruct4CurrRate instanceof ChartData) {
            ChartData date4CurrRate = (ChartData) fieldStruct4CurrRate;
            if (date4CurrRate.getMainMap().getMap().size() >= 1) {
                isNeedHttpReq4Rate = false;
            }
        }

        if (isNeedHttpReq4Rate) {
            postString = postString + indexField + httpConnectController.AHCurrencyRateOf60;
            postString = postString.substring(1);
            fieldStruct4CurrRate = httpConnectController.sendGetData(currCode, Ffield, urlString, postString, true);
            QuoteStruct quoteStruct = new QuoteStruct(currCode);
            fieldValueMap = quoteStruct.getFieldValueMap();
            fieldValueMap.put(Ffield, fieldStruct4CurrRate);
            quoteStruct.setFieldValueMap(fieldValueMap);
            listenerController.updateStorage(quoteStruct);
        }

        // Step 2: get the mainCode stock data
        String url4HString = httpConnectController.CHARTURL;
        String post4HString = HTTPConnectController.MINTYPE + type + httpConnectController.CODE + mainCode
                + httpConnectController.LIMITof30;
        post4HString = post4HString.substring(1);
        FieldStruct fieldStruct4H = httpConnectController
                .sendGetData(mainCode, Ffield, url4HString, post4HString, true);

        // Step 3: Get the DTDC stock data
        String url4AString = httpConnectController.CHARTURL;
        String post4AString = HTTPConnectController.MINTYPE + type + httpConnectController.CODE + dtdcCode
                + httpConnectController.AH_TRUE + httpConnectController.LIMITof30;
        post4AString = post4AString.substring(1);
        post4HString = post4HString.replaceAll(mainCode, dtdcCode);
        FieldStruct fieldStruct4A = httpConnectController
                .sendGetData(dtdcCode, Ffield, url4HString, post4HString, true);

        // Step 4 : calculate the Premium
        if (fieldStruct4CurrRate instanceof ChartData && fieldStruct4H instanceof ChartData
                && fieldStruct4A instanceof ChartData) {
            ChartData date4CurrRate = (ChartData) fieldStruct4CurrRate;
            ChartData data4H = (ChartData) fieldStruct4H; // For mainCode share line
            ChartData data4A = (ChartData) fieldStruct4A; // For dtdc share Line
            ChartData premium4AH = new ChartData(); // For mainCode/dtdc-Preminum line

            // Step 4.1 to combine the two Sets of data4H.map.KeySet and
            Set<String> dateSet4H = data4H.getMainMap().getMap().keySet();
            Set<String> dateSet4A = data4A.getMainMap().getMap().keySet();
            Set<String> dateSet4CurrRate = date4CurrRate.getMainMap().getMap().keySet();
            TreeSet<String> dateSet4Common = new TreeSet();
            dateSet4Common.addAll(dateSet4H);
            dateSet4Common.addAll(dateSet4A);
            Iterator dateIt = dateSet4Common.iterator();

            String previousDateInCommon = null;
            while (dateIt.hasNext()) {
                String currDate = (String) dateIt.next();
                if (dateSet4H.contains(currDate) && dateSet4A.contains(currDate) && dateSet4CurrRate.contains(currDate)) {
                    Double price4A = data4A.getMainMap().getStruct(currDate).getClose();
                    Double price4H = data4H.getMainMap().getStruct(currDate).getClose();
                    Double H2ACurrExRate = date4CurrRate.getMainMap().getStruct(currDate).getClose();
                    if (price4A != null && price4H != null && H2ACurrExRate != null
                            && price4H.doubleValue() > Zero4Double) {
                        previousDateInCommon = currDate;
                        break;
                    } else {
                        dateSet4H.remove(currDate);
                        dateSet4A.remove(currDate);
                    }
                } else {
                    dateSet4H.remove(currDate);
                    dateSet4A.remove(currDate);
                }
            }

            // Step 4.3 to begin to calculate premium and the same time, adjust
            // the data4H and data4A slightly.
            // To handle the first date
            if (previousDateInCommon != null) {
                Double price4A = data4A.getMainMap().getStruct(previousDateInCommon).getClose();
                Double price4H = data4H.getMainMap().getStruct(previousDateInCommon).getClose();
                Double H2ACurrExRate = date4CurrRate.getMainMap().getStruct(previousDateInCommon).getClose();
                Double premium = null;

                if (price4A != null && price4H != null && H2ACurrExRate != null && price4H.doubleValue() > Zero4Double) {
                    if (dtdcCurrency.equals("CNY")) {
                        premium = (price4H.doubleValue() * H2ACurrExRate.doubleValue() - price4A.doubleValue())
                                / price4A.doubleValue();
                    } else if (dtdcCurrency.equals("HKD")) {
                        premium = (price4H.doubleValue() / H2ACurrExRate.doubleValue() - price4A.doubleValue())
                                / price4A.doubleValue();
                    }

                    premium4AH.getMainMap().addToMap(previousDateInCommon, premium);
                    premium4AH.getRefreshKeySet().add(previousDateInCommon);
                }

                previousDateInCommon = null;
                boolean isFirstLoop = true;
                while (dateIt.hasNext()) {
                    String currDate = (String) dateIt.next();
                    price4A = data4A.getClosePrice(currDate);
                    ChartMainStruct chartMainStruct = null;
                    if (price4A == null && previousDateInCommon != null && data4A.getMainMap() != null
                            && data4A.getMainMap().getStruct(previousDateInCommon) != null) {
                        chartMainStruct = data4A.getMainMap().getStruct(previousDateInCommon).copy();
                        chartMainStruct.setDate(currDate);
                        data4A.getMainMap().addToMap(currDate, chartMainStruct);

                        price4A = chartMainStruct.getClose();
                    }

                    price4H = data4H.getClosePrice(currDate);
                    if (isFirstLoop && price4H == null) {
                        isFirstLoop = false;
                        // if the first data is null, get previous data to fill up the first data
                        String laskKey = data4H.getMainMap().getMap().lastKey();
                        if (laskKey != null) {
                            chartMainStruct = data4H.getMainMap().getStruct(laskKey).copy();
                            if (chartMainStruct != null) {
                                chartMainStruct.setDate(currDate);
                                data4H.getMainMap().addToMap(currDate, chartMainStruct);
                                price4H = chartMainStruct.getClose();
                            }
                        }
                    }
                    if (previousDateInCommon != null && (price4H == null || price4H.doubleValue() <= Zero4Double)) {
                        // price4A =
                        // data4A.getMainMap().getStruct(previousDateInCommon).getClose();

                        if (data4H.getMainMap() != null && data4H.getMainMap().getStruct(previousDateInCommon) != null) {
                            chartMainStruct = data4H.getMainMap().getStruct(previousDateInCommon).copy();
                            if (chartMainStruct != null) {
                                chartMainStruct.setDate(currDate);
                                data4H.getMainMap().addToMap(currDate, chartMainStruct);

                                price4H = chartMainStruct.getClose();
                            }
                        }
                    }

                    H2ACurrExRate = date4CurrRate.getClosePrice(currDate);
                    if (H2ACurrExRate == null && previousDateInCommon != null
                            && date4CurrRate.getMainMap().getStruct(previousDateInCommon) != null) {
                        H2ACurrExRate = date4CurrRate.getMainMap().getStruct(previousDateInCommon).getClose();
                    }

                    if (price4A != null && price4H != null && H2ACurrExRate != null
                            && price4H.doubleValue() > Zero4Double) {
                        if (dtdcCurrency.equals("CNY")) {
                            premium = (price4H.doubleValue() * H2ACurrExRate.doubleValue() - price4A.doubleValue())
                                    / price4A.doubleValue();
                        } else if (dtdcCurrency.equals("HKD")) {
                            premium = (price4H.doubleValue() / H2ACurrExRate.doubleValue() - price4A.doubleValue())
                                    / price4A.doubleValue();
                        }
                        premium4AH.getMainMap().addToMap(currDate, premium);
                        premium4AH.getRefreshKeySet().add(currDate);
                    }
                    previousDateInCommon = currDate;
                }
            } else {
                data4H.getMainMap().getMap().clear();
                data4A.getMainMap().getMap().clear();
            }

            QuoteStruct quoteStruct = new QuoteStruct(mainCode);
            fieldValueMap = quoteStruct.getFieldValueMap();

            premium4AH.setStockStock(mainCode + "." + dtdcCode);
            if (dtdcCurrency.equals("HKD")) {
                data4H.setStockStock(mainCode);
                data4A.setStockStock(dtdcCode);
            } else if (dtdcCurrency.equals("CNY")) {
                data4H.setStockStock(dtdcCode);
                data4A.setStockStock(mainCode);
            }

            premium4AH.setFieldID(ResManager.getFieldID("Premium4AH"));
            data4H.setFieldID(ResManager.getFieldID("Data4H"));
            data4A.setFieldID(ResManager.getFieldID("Data4A"));

            fieldValueMap.put(premium4AH.getFieldID(), premium4AH);
            fieldValueMap.put(data4H.getFieldID(), data4H);
            fieldValueMap.put(data4A.getFieldID(), data4A);

            Double premium4FiveDays = getMSA(premium4AH, 5);
            if (premium4FiveDays != null) {
                premium4FiveDays = premium4FiveDays.doubleValue() * 100;
            }

            // Step 7: inform the screen.
            QuoteQueue quoteQueue = new QuoteQueue();
            quoteQueue.addStruct(quoteStruct);
            quoteQueue.setHttpData(true);
            screen.update(quoteQueue);
        }

    }

    public void getPremiumData4Chart(String hCode, Screen screen) {
        if (hCode == null) {
            return;
        }

        // String field = "I100";
        String field = "CI_100_Daily";

        String Ffield = "I1002";
        String indexField = "103";
        final double Zero4Double = 0.0001;
        String type = field.split("_")[1];

        Sma4SinglQuotation sma = new Sma4SinglQuotation();

        // Step1: Get the AH currency Rate data. it may have stored in memory.
        // //The same format for you.
        String currCode = "RMB";
        String urlString = httpConnectController.CHARTURL4Index;
        String postString = HTTPConnectController.MINTYPE;

        boolean isNeedHttpReq4Rate = true;
        QuoteStruct storage = iqStorageController.getIQStorage(currCode);
        Map fieldValueMap = storage.getFieldValueMap();
        FieldStruct fieldStruct4CurrRate = (FieldStruct) fieldValueMap.get(field);

        if (fieldStruct4CurrRate != null && fieldStruct4CurrRate instanceof ChartData) {
            ChartData date4CurrRate = (ChartData) fieldStruct4CurrRate;
            if (date4CurrRate.getMainMap().getMap().size() >= 1) {
                isNeedHttpReq4Rate = false;
            }
        }

        if (isNeedHttpReq4Rate) {
            // //http://202.62.215.32/HttpServer/TransServer/servlet/IndexServlet?minType=103&code=RMB&limit=60&isToday=0&uid=Chris_192.168.1.95&token=%C2%94%C3%BC%C3%9A%C3%98%C2%8C%1E%C3%97%C3%98(F%C2%89%C3%A4%C3%BFAz[p%C3%81TK%C2%92%3EyT%1A%C3%A5%1B%3D%C3%98%C2%99lD

            postString = postString + indexField + httpConnectController.AHCurrencyRateOf60;
            postString = postString.substring(1);
            fieldStruct4CurrRate = httpConnectController.sendGetData(currCode, field, urlString, postString, true);
            QuoteStruct quoteStruct = new QuoteStruct(currCode);
            fieldValueMap = quoteStruct.getFieldValueMap();
            fieldValueMap.put(Ffield, fieldStruct4CurrRate);
            quoteStruct.setFieldValueMap(fieldValueMap);
            listenerController.updateStorage(quoteStruct);
        }

        // Step 2: get the H stock data
        String url4HString = httpConnectController.CHARTURL;
        String post4HString = HTTPConnectController.MINTYPE + type + httpConnectController.CODE + hCode
                + httpConnectController.LIMITof30;
        post4HString = post4HString.substring(1);
        FieldStruct fieldStruct4H = httpConnectController.sendGetData(hCode, field, url4HString, post4HString, true);

        // Step 3: Get the A stock data
        String aCode = StaticDataController.getAShareCode(hCode);

        if (aCode != null) {
            int beginIndex = aCode.indexOf('.');
            if (beginIndex >= 0) {
                aCode = aCode.substring(beginIndex + 1);
            }
        }

        if (aCode == null || aCode.length() == 0) {
            return;
        }

        String url4AString = httpConnectController.CHARTURL;
        String post4AString = HTTPConnectController.MINTYPE + type + httpConnectController.CODE + aCode
                + httpConnectController.AH_TRUE + httpConnectController.LIMITof30;
        post4AString = post4AString.substring(1);
        FieldStruct fieldStruct4A = httpConnectController.sendGetData(aCode, field, url4AString, post4AString, true);
        // Step 4 : calculate the Premium
        // Bassed on H-stock, to cal the Premiun
        if (fieldStruct4CurrRate instanceof ChartData && fieldStruct4H instanceof ChartData
                && fieldStruct4A instanceof ChartData) {
            ChartData date4CurrRate = (ChartData) fieldStruct4CurrRate;
            ChartData data4H = (ChartData) fieldStruct4H; // For H-share line
            ChartData data4A = (ChartData) fieldStruct4A; // For A-share Line
            ChartData premium4AH = new ChartData(); // For AH-Preminum line

            sma.setSma5ForAstock(getMSA(data4A, 5));
            sma.setSma10ForAstock(getMSA(data4A, 10));
            sma.setSma20ForAstock(getMSA(data4A, 20));

            // Step 4.1 to combine the two Sets of data4H.map.KeySet and
            // data4A.map.KeySet into treeSet.
            Set<String> dateSet4H = data4H.getMainMap().getMap().keySet();
            Set<String> dateSet4A = data4A.getMainMap().getMap().keySet();
            Set<String> dateSet4CurrRate = date4CurrRate.getMainMap().getMap().keySet();
            TreeSet<String> dateSet4Common = new TreeSet();
            dateSet4Common.addAll(dateSet4H);
            dateSet4Common.addAll(dateSet4A);

            // Step 4.2 to define the first date in the above two KeySet, and
            // then define the first date in
            // date4CurrRate, dateSet4H and dateSet4A
            Iterator dateIt = dateSet4Common.iterator();

            // String firstDateInCommon = null;
            String previousDateInCommon = null;
            while (dateIt.hasNext()) {
                String currDate = (String) dateIt.next();
                // if(previousDateInCommon == null){
                if (dateSet4H.contains(currDate) && dateSet4A.contains(currDate) && dateSet4CurrRate.contains(currDate)) {
                    // firstDateInCommon = currDate;
                    Double price4A = data4A.getMainMap().getStruct(currDate).getClose();
                    Double price4H = data4H.getMainMap().getStruct(currDate).getClose();
                    Double H2ACurrExRate = date4CurrRate.getMainMap().getStruct(currDate).getClose();
                    if (price4A != null && price4H != null && H2ACurrExRate != null
                            && price4H.doubleValue() > Zero4Double) {
                        previousDateInCommon = currDate;
                        break;
                    } else {
                        dateSet4H.remove(currDate);
                        dateSet4A.remove(currDate);
                    }
                } else {
                    dateSet4H.remove(currDate);
                    dateSet4A.remove(currDate);
                }
                // }
            }
            // Step 4.3 to begin to calculate premium and the same time, adjust
            // the data4H and data4A slightly.
            // To handle the first date
            if (previousDateInCommon != null) {
                Double price4A = data4A.getMainMap().getStruct(previousDateInCommon).getClose();
                Double price4H = data4H.getMainMap().getStruct(previousDateInCommon).getClose();
                Double H2ACurrExRate = date4CurrRate.getMainMap().getStruct(previousDateInCommon).getClose();
                Double premium = null;

                if (price4A != null && price4H != null && H2ACurrExRate != null && price4H.doubleValue() > Zero4Double) {
                    premium = (price4A.doubleValue() * H2ACurrExRate.doubleValue() - price4H.doubleValue())
                            / price4H.doubleValue();
                    premium4AH.getMainMap().addToMap(previousDateInCommon, premium);
                    premium4AH.getRefreshKeySet().add(previousDateInCommon);
                }

                // To handle the rest of date

                previousDateInCommon = null;
                while (dateIt.hasNext()) {
                    String currDate = (String) dateIt.next();
                    price4A = data4A.getClosePrice(currDate);
                    ChartMainStruct chartMainStruct = null;
                    if (price4A == null && previousDateInCommon != null && data4A.getMainMap() != null
                            && data4A.getMainMap().getStruct(previousDateInCommon) != null) {
                        // price4A =
                        // data4A.getMainMap().getStruct(previousDateInCommon).getClose();
                        chartMainStruct = data4A.getMainMap().getStruct(previousDateInCommon).copy();
                        chartMainStruct.setDate(currDate);
                        data4A.getMainMap().addToMap(currDate, chartMainStruct);

                        price4A = chartMainStruct.getClose();
                    }


                    price4H = data4H.getClosePrice(currDate);
                    if (previousDateInCommon != null && (price4H == null || price4H.doubleValue() <= Zero4Double)) {
                        // price4A =
                        // data4A.getMainMap().getStruct(previousDateInCommon).getClose();
                        // if (data4H.getMainMap() != null){ //Previous code
                        // Fixed by Rocky on 2013-07-16. for HK stock holiday
                        if (data4H.getMainMap() != null && data4H.getMainMap().getStruct(previousDateInCommon) != null) {
                            chartMainStruct = data4H.getMainMap().getStruct(previousDateInCommon).copy();// Error
                            if (chartMainStruct != null) {
                                chartMainStruct.setDate(currDate);
                                data4H.getMainMap().addToMap(currDate, chartMainStruct);

                                price4H = chartMainStruct.getClose();
                            }
                        }
                    }

                    H2ACurrExRate = date4CurrRate.getClosePrice(currDate);
                    if (H2ACurrExRate == null && previousDateInCommon != null && date4CurrRate.getMainMap() != null
                            && date4CurrRate.getMainMap().getStruct(previousDateInCommon) != null) {
                        H2ACurrExRate = date4CurrRate.getMainMap().getStruct(previousDateInCommon).getClose();
                    }

                    if (price4A != null && price4H != null && H2ACurrExRate != null
                            && price4H.doubleValue() > Zero4Double) {
                        premium = (price4A.doubleValue() * H2ACurrExRate.doubleValue() - price4H.doubleValue())
                                / price4H.doubleValue();
                        premium4AH.getMainMap().addToMap(currDate, premium);
                        premium4AH.getRefreshKeySet().add(currDate);
                    }
                    previousDateInCommon = currDate;
                }
            } else {
                data4H.getMainMap().getMap().clear();
                data4A.getMainMap().getMap().clear();
            }

            // 5day premium
            // 5 average price
            // 10 average price
            // 20 average price
            // Step 6: Calculate the other additional FID
            // Step 6.1 5-MSA-premium ;MSA5-Pre

            // strArray1 = (String[])set.toArray(new String[0]);
            // String[] strArray1 = (String[])list.toArray(new String[110]);
            // strArray1 = (String[])set.toArray(new String[0]);
            // strArray2 = (String[])set.toArray(new String[set.size()]);

            // MSA5-Pre

            QuoteStruct quoteStruct = new QuoteStruct(hCode);
            fieldValueMap = quoteStruct.getFieldValueMap();

            premium4AH.setStockStock(hCode + "." + aCode);
            data4H.setStockStock(hCode);
            data4A.setStockStock(aCode);

            premium4AH.setFieldID(ResManager.getFieldID("Premium4AH"));
            data4H.setFieldID(ResManager.getFieldID("Data4H"));
            data4A.setFieldID(ResManager.getFieldID("Data4A"));

            fieldValueMap.put(premium4AH.getFieldID(), premium4AH);
            fieldValueMap.put(data4H.getFieldID(), data4H);
            fieldValueMap.put(data4A.getFieldID(), data4A);

            Double premium4FiveDays = getMSA(premium4AH, 5);
            if (premium4FiveDays != null) {
                premium4FiveDays = premium4FiveDays.doubleValue() * 100;
            }
            sma.setSma5Forpreminum(premium4FiveDays);

            // String fid = ResManager.getFieldID("AShare_SMA");
            sma.setStockStock(hCode);
            sma.setFieldID(ResManager.getFieldID("AShare_SMA"));
            fieldValueMap.put(sma.getFieldID(), sma);

            // fieldValueMap.put(ResManager.getFieldID("AShare_SMA"), getMSA(premium4AH, 5));
            // fieldValueMap.put("MSA5-A", getMSA(data4A, 5));
            // fieldValueMap.put("MSA10-A", getMSA(data4A, 10));
            // fieldValueMap.put("MSA20-A", getMSA(data4A, 20));

            // Step 7: inform the screen.
            QuoteQueue quoteQueue = new QuoteQueue();
            quoteQueue.addStruct(quoteStruct);
            quoteQueue.setHttpData(true);
            screen.update(quoteQueue);
        }
    }

    private Double getMSA(ChartData chardata, int day) {
        Set<String> dateSet4Pre = chardata.getMainMap().getMap().keySet();
        String date[] = (String[]) dateSet4Pre.toArray(new String[dateSet4Pre.size()]);

        Double msa = 0.00;
        double result = 0.00;

        if (date.length >= day && day > 0) {
            for (int i = date.length - 1; i >= date.length - day; i--) {
                result += chardata.getMainMap().getStruct(date[i]).getClose().doubleValue();
            }
            result = result / day;
            msa = new Double(result);
        } else
            return null;

        return msa;
    }

    public synchronized void subscribeTi(String code, String field, List<String> tiNames, Screen screen,
            ReqTypeOfChart reqTypeOfChart) {

        field = CommandController.convertToNewChartField(field, reqTypeOfChart);

        ChartFormatter formatter = (ChartFormatter) StructFormatter.fieldFormatMap.get(field);
        Map<String, Map<Screen, Map<String, Integer>>> codeMap = codeInScreenTIMap.get(code);
        if (codeMap == null) {
            codeMap = new HashMap<String, Map<Screen, Map<String, Integer>>>();
            codeInScreenTIMap.put(code, codeMap);
        }

        Map<Screen, Map<String, Integer>> screenMap = codeMap.get(field);
        if (screenMap == null) {
            screenMap = new HashMap<Screen, Map<String, Integer>>();
            codeMap.put(field, screenMap);
        }
        Map<String, Integer> TiToNumMap = screenMap.get(screen);
        if (TiToNumMap == null) {
            TiToNumMap = new HashMap<String, Integer>();
            screenMap.put(screen, TiToNumMap);
        }
        for (int i = 0; i < tiNames.size(); i++) {
            int num = 1;
            if (TiToNumMap.get(tiNames.get(i)) == null) {
                TiToNumMap.put(tiNames.get(i), num);
            } else {
                num = TiToNumMap.get(tiNames.get(i)) + 1;
                TiToNumMap.put(tiNames.get(i), num);
            }
        }

        List<String> tis = new ArrayList<String>();
        Iterator<Screen> iterator = screenMap.keySet().iterator();
        for (int i = 0; iterator.hasNext(); i++) {
            Screen screenKey = iterator.next();
            Map<String, Integer> TiMap = screenMap.get(screenKey);
            Iterator<String> iterator1 = TiMap.keySet().iterator();
            for (int j = 0; iterator1.hasNext(); j++) {
                String tiname = iterator1.next();
                tis.add(tiname);
            }
        }

        Map<String, List<String>> codeTIMap = CommandController.codeInTIMap.get(code);
        if (codeTIMap == null) {
            codeTIMap = new HashMap<String, List<String>>();
            CommandController.codeInTIMap.put(code, codeTIMap);
        }
        codeTIMap.put(field, tis);
        ChartData chartData = formatter.setTI(code, field, tis);
        QuoteStruct quoteStruct = new QuoteStruct(code);
        Map fieldValueMap = quoteStruct.getFieldValueMap();
        fieldValueMap.put(field, chartData);
        quoteStruct.setFieldValueMap(fieldValueMap);

        QuoteQueue quoteQueue = new QuoteQueue();
        quoteQueue.addStruct(quoteStruct);
        quoteQueue.setHttpData(true);
        screen.update(quoteQueue);
    }

    public synchronized void unsubscribeTi(String code, String field, List<String> tiNames, Screen screen) {
        ChartFormatter formatter = (ChartFormatter) StructFormatter.fieldFormatMap.get(field);

        // Map<String, Map<String, Map<Screen, Map<String, Integer>>>> codeInScreenTIMap
        Map<String, Map<Screen, Map<String, Integer>>> fidMap = codeInScreenTIMap.get(code);

        if (fidMap == null) {
            return;
        }
        // codeInScreenTIMap.get(code).get(field).put(screen, tiNames);
        Map<Screen, Map<String, Integer>> screenMap = fidMap.get(field);
        if (screenMap == null) {
            return;
        }

        Map<String, Integer> TiMap = screenMap.get(screen);
        if (TiMap == null) {
            return;
        }

        for (int i = 0; i < tiNames.size(); i++) {
            if (TiMap.get(tiNames.get(i)) == null)
                continue;
            int num = TiMap.get(tiNames.get(i));
            if (num <= 1) {
                TiMap.remove(tiNames.get(i));
            } else {
                num--;
                TiMap.put(tiNames.get(i), num);
            }
        }
        if (TiMap.size() == 0) {
            screenMap.remove(screen);
            if (screenMap.size() == 0) {
                fidMap.remove(field);
                if (fidMap.size() == 0) {
                    codeInScreenTIMap.remove(code);
                }
            }
        }
        List<String> tis = new ArrayList<String>();

        Iterator<String> iterator1 = TiMap.keySet().iterator();
        for (int j = 0; iterator1.hasNext(); j++) {
            String tiname = iterator1.next();
            tis.add(tiname);
        }

        formatter.setTI(code, field, tis);

        // for(int i =0; i< tis.size(); i++){
        //
        // }

        // Iterator<Screen> iterator = screenMap.keySet().iterator();
        // for (int i = 0; iterator.hasNext(); i++) {
        // Screen screenKey = iterator.next();
        // List<String> valueList = screenMap.get(screen);
        // if (valueList != null) {
        // tis.removeAll(valueList);
        // }
        // }
        // CommandController.codeInTIMap.get(code).put(field, tis);
        // ChartData chartData = formatter.setTI(code, field, tis);
        // QuoteStruct quoteStruct = new QuoteStruct(code);
        // Map fieldValueMap = quoteStruct.getFieldValueMap();
        // fieldValueMap.put(field, chartData);
        // quoteStruct.setFieldValueMap(fieldValueMap);
        // QuoteQueue quoteQueue = new QuoteQueue();
        // quoteQueue.addStruct(quoteStruct);
        // screen.update(quoteQueue);
    }

    public void setHTTPConnectController(HTTPConnectController httpConnectController) {
        this.httpConnectController = httpConnectController;
    }

    public void setListenController(ListenerController listenerController) {
        this.listenerController = listenerController;
    }

    public Map<String, Map<String, Map<Screen, Map<String, Integer>>>> getCodeInScreenTIMap() {
        return codeInScreenTIMap;
    }

    public static void printScreenTIMap() {

        Set codeSet = IQClient.commandController.getChartCommand().getCodeInScreenTIMap().keySet();
        System.out.println("*****____TI=" + IQClient.commandController.getChartCommand().getCodeInScreenTIMap());
    }
}
