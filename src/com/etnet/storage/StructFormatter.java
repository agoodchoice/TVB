package com.etnet.storage;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

import com.etnet.client.IQClient;
import com.etnet.client.Parameters;
import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.structformatter.AllDividendFormatter;
import com.etnet.storage.structformatter.BidAskFormatter;
import com.etnet.storage.structformatter.BidAskQtyFormatter;
import com.etnet.storage.structformatter.BidAskSummarryAShareFormatter;
import com.etnet.storage.structformatter.BidAskSummarryFormatter;
import com.etnet.storage.structformatter.BrokerFormatter;
import com.etnet.storage.structformatter.BuySellFormatter;
import com.etnet.storage.structformatter.DoubleFormatter;
import com.etnet.storage.structformatter.Formatter;
import com.etnet.storage.structformatter.FutureDepthFormatter;
import com.etnet.storage.structformatter.LongFormatter;
import com.etnet.storage.structformatter.MemoFormatter;
import com.etnet.storage.structformatter.OptionFormatter;
import com.etnet.storage.structformatter.PriceUDFormatter;
import com.etnet.storage.structformatter.StringFormatter;
import com.etnet.storage.structformatter.TransFormatter;
import com.etnet.storage.structformatter.TransQueueFormatter;
import com.etnet.storage.structformatter.TurnoverCBBCFormatter;
import com.etnet.storage.structformatter.TurnoverWarrFormatter;
import com.etnet.storage.structformatter.VcmTriggePeriodFormatter;
import com.etnet.storage.structformatter.VcmTriggerFomatter;
import com.etnet.storage.structformatter.calformatter.FluctuationFormatter;
import com.etnet.storage.structformatter.calformatter.LimitDownFormatter;
import com.etnet.storage.structformatter.calformatter.LimitUpFormatter;
import com.etnet.storage.structformatter.calformatter.OrderRatioAHFormatter;
import com.etnet.storage.structformatter.calformatter.OrderRatioFormatter;
import com.etnet.storage.structformatter.calformatter.TurnOverRateFormatter;
import com.etnet.storage.structformatter.chartformatter.D_ChartFormatter;
import com.etnet.storage.structformatter.chartformatter.M_ChartFormatter;
import com.etnet.storage.structformatter.chartformatter.S_ChartFormatter;
import com.etnet.storage.structformatter.chartformatter.WarrantChartFormatter;
import com.etnet.storage.structformatter.httpformatter.AnaFormatter;
import com.etnet.storage.structformatter.httpformatter.RegionFormatter;
import com.etnet.storage.structformatter.httpformatter.SpeBroFormatter;
import com.etnet.storage.structformatter.httpformatter.SpeFlowFormatter;
import com.etnet.storage.structformatter.httpformatter.SpeStkFormatter;
import com.etnet.storage.structformatter.httpformatter.Top5Formatter;

/**
 * It will format the struct to quoteStruct that the screen will use
 * 
 * @classname : StructFormatter.java
 * @author : Chris
 * @version :
 * @date : 2009-11-8
 */

public class StructFormatter {
    public final static String STRINGFORMATTER = "StringFormatter";
    public final static String DOUBLEFORMATTER = "DoubleFormatter";
    public final static String LONGFORMATTER = "LongFormatter";
    public final static String BIDASKSUMMARRYFORMATTER = "BidAskSummarryFormatter";
    public final static String BIDASKSUMMARRYASHAREFORMATTER = "BidAskSummarryAShareFormatter";
    public final static String TRANSQUEUEFORMATTER = "TransQueueFormatter";
    public final static String TRANSFORMATTER = "TransFormatter";
    public final static String BROKERFORMATTER = "BrokerFormatter";
    public final static String BIDASKFORMATTER = "BidAskFormatter";
    public final static String BUYSELLFORMATTER = "BuySellFormatter";
    public final static String TURNOVERCBBCFORMATTER = "TurnoverCBBCFormatter";
    public final static String TURNOVERWARRANTFORMATTER = "TurnoverWarrFormatter";
    public final static String PRICEUDFORMATTER = "PriceUDFormatter";
    public final static String MEMOFORMATTER = "MemoFormatter";
    public final static String BIDASKQTYFORMATTER = "BidAskQtyFormatter";
    public final static String FUTUREDEPTHFORMATTER = "FutureDepthFormatter";
    public final static String OPTIONFORMATTER = "OptionFormatter";

    public final static String ANAFORMATTER = "AnaFormatter";
    public final static String REGIONFORMATTER = "RegionFormatter";
    public final static String SPEBROFORMATTER = "SpeBroFormatter";
    public final static String SPEFLOWFORMATTER = "SpeFlowFormatter";
    public final static String SPESTKFORMATTER = "SpeStkFormatter";
    public final static String TOP5FORMATTER = "Top5Formatter";

    /** Calculate Fields */
    public final static String LIMITUPFORMATTER = "LimitUpFormatter";
    public final static String LIMITDOWNFORMATTER = "LimitDownFormatter";
    public final static String FLUCTUATIONFORMATTER = "FluctuationFormatter";
    public final static String ORDERRATIOFORMATTER = "OrderRatioFormatter";
    public final static String ORDERRATIOAHFORMATTER = "OrderRatioAHFormatter";
    public final static String TURNOVERRATEFORMATTER = "TurnOverRateFormatter";
    /** Chart Fields */
    public final static String M_CHARTFORMATTER = "M_ChartFormatter";
    public final static String D_CHARTFORMATTER = "D_ChartFormatter";

    public final static String WARRANT_CHARTFORMATTER = "WarrantChartFormatter";
    public final static String S_CHARTFORMATTER = "S_ChartFormatter";
    public final static String S_VcmTriggerFomatter = "VcmTriggerFomatter";
    public final static String S_VcmTriggePeriodFormatter = "VcmTriggePeriodFormatter";
    public final static String S_AllDividendFormatter = "AllDividendFormatter";

    /** The map is for keep the relationship with fieldID and fommaters */
    public static Map<String, Formatter> fieldFormatMap = new HashMap();
    private static StructFormatter structFormatter;

    StringFormatter stringFormatter;
    DoubleFormatter doubleFormatter;
    LongFormatter longFormatter;
    BidAskFormatter bidAskFormatter;
    BuySellFormatter buySellFormatter;
    BidAskSummarryFormatter bidAskSummarryFormatter;
    BidAskSummarryAShareFormatter bidAskSummarryAShareFormatter;
    BrokerFormatter brokerFormatter;
    TransQueueFormatter transQueueFormatter;
    TransFormatter transFormatter;
    TurnoverCBBCFormatter turnoverCBBCFormatter;
    TurnoverWarrFormatter turnoverWarrFormatter;
    PriceUDFormatter priceUDFormatter;
    MemoFormatter memoFormatter;
    OptionFormatter optionFormatter;

    AnaFormatter anaFormatter;
    RegionFormatter regionFormatter;
    SpeBroFormatter speBroFormatter;
    SpeFlowFormatter speFlowFormatter;
    SpeStkFormatter speStkFormatter;
    D_ChartFormatter d_chartFormatter;
    M_ChartFormatter m_chartFormatter;
    WarrantChartFormatter warrantChartFormatter;
    S_ChartFormatter s_ChartFormatter;

    BidAskQtyFormatter bidAskQtyFormatter;
    FutureDepthFormatter futureDepthFormatter;
    Top5Formatter top5Formatter;

    /** Calculate formatter */
    LimitUpFormatter limitUpFormatter;
    LimitDownFormatter limitDownFormatter;
    FluctuationFormatter fluctuationFormatter;
    OrderRatioFormatter orderRatioFormatter;
    OrderRatioAHFormatter orderRatioAHFormatter;
    TurnOverRateFormatter turnOverRateFormatter;
    AllDividendFormatter allDividendFormatter;
    
    public static QuoteStruct formatStruct(String code, QuoteStruct quoteStruct) {
        quoteStruct.getCode();
        Map fieldValueM = quoteStruct.getFieldValueMap();
        Iterator iterator = fieldValueM.entrySet().iterator();
        for (int i = 0; iterator.hasNext(); i++) {
            Entry<String, Object> entry = (Entry) iterator.next();
            String field = entry.getKey();
            Object value = entry.getValue();
            Object valueO = null;
            Formatter structFormatter = fieldFormatMap.get(field);
            if (structFormatter != null) {
                try {
                    valueO = structFormatter.formatData(code, field, value);
                    // if(field.equalsIgnoreCase("458")){
                    //     System.err.println("\t code=" + code + "\t fieldID=" + field + "\t value=" + value);
                    // }
                    // if (valueO instanceof BidAskSummaryMap) {
                    // BidAskSummaryMap bidAskSummaryMap = (BidAskSummaryMap) valueO;
                    // bidAskSummaryMap.isSnapshort = quoteStruct.isSnapshort;
                    // }
                } catch (java.lang.NumberFormatException e) {
                    Parameters.printException(e.toString() + "\t code=" + code + "\t fieldID=" + field + "\t value="
                            + value);
                    // System.err.println("Wrong formatter, fieldID = " + field);
                    // e.printStackTrace();
                }
                // if (structFormatter.getField() != null) {
                // field = structFormatter.getField();
                // }
                try {
                    fieldValueM.put(field, valueO);
                } catch (java.lang.NullPointerException e) {
                    System.out.println("field" + field + ", value:" + value);
                    // e.printStackTrace();

                }
            }
        }

        return quoteStruct;
    }

    public static StructFormatter getInstance() {
        if (structFormatter == null) {
            structFormatter = new StructFormatter();
        }
        return structFormatter;
    }

    /** Init formatters */
    public void initFormatter() {

        Map<String, Formatter> formatMap = new HashMap<String, Formatter>();
        stringFormatter = StringFormatter.getInstance();
        formatMap.put(this.STRINGFORMATTER, stringFormatter);
        doubleFormatter = DoubleFormatter.getInstance();
        formatMap.put(this.DOUBLEFORMATTER, doubleFormatter);
        longFormatter = LongFormatter.getInstance();
        formatMap.put(this.LONGFORMATTER, longFormatter);
        bidAskFormatter = BidAskFormatter.getInstance();
        formatMap.put(this.BIDASKFORMATTER, bidAskFormatter);
        buySellFormatter = BuySellFormatter.getInstance();
        formatMap.put(this.BUYSELLFORMATTER, buySellFormatter);
        bidAskSummarryFormatter = BidAskSummarryFormatter.getInstance();
        formatMap.put(this.BIDASKSUMMARRYFORMATTER, bidAskSummarryFormatter);
        bidAskSummarryAShareFormatter = BidAskSummarryAShareFormatter.getInstance();
        formatMap.put(this.BIDASKSUMMARRYASHAREFORMATTER, bidAskSummarryAShareFormatter);
        brokerFormatter = BrokerFormatter.getInstance();
        formatMap.put(this.BROKERFORMATTER, brokerFormatter);
        transQueueFormatter = TransQueueFormatter.getInstance();
        formatMap.put(this.TRANSQUEUEFORMATTER, transQueueFormatter);
        transFormatter = TransFormatter.getInstance();
        formatMap.put(this.TRANSFORMATTER, transFormatter);
        turnoverCBBCFormatter = TurnoverCBBCFormatter.getInstance();
        formatMap.put(this.TURNOVERCBBCFORMATTER, turnoverCBBCFormatter);
        turnoverWarrFormatter = TurnoverWarrFormatter.getInstance();
        formatMap.put(this.TURNOVERWARRANTFORMATTER, turnoverWarrFormatter);
        priceUDFormatter = PriceUDFormatter.getInstance();
        formatMap.put(this.PRICEUDFORMATTER, priceUDFormatter);
        memoFormatter = MemoFormatter.getInstance();
        formatMap.put(this.MEMOFORMATTER, memoFormatter);
        anaFormatter = AnaFormatter.getInstance();
        formatMap.put(this.ANAFORMATTER, anaFormatter);
        regionFormatter = RegionFormatter.getInstance();
        formatMap.put(this.REGIONFORMATTER, regionFormatter);
        speBroFormatter = SpeBroFormatter.getInstance();
        formatMap.put(this.SPEBROFORMATTER, speBroFormatter);
        speFlowFormatter = SpeFlowFormatter.getInstance();
        formatMap.put(this.SPEFLOWFORMATTER, speFlowFormatter);
        speStkFormatter = SpeStkFormatter.getInstance();
        formatMap.put(this.SPESTKFORMATTER, speStkFormatter);
        d_chartFormatter = D_ChartFormatter.getInstance();
        formatMap.put(this.D_CHARTFORMATTER, d_chartFormatter);
        m_chartFormatter = M_ChartFormatter.getInstance();

        formatMap.put(this.M_CHARTFORMATTER, m_chartFormatter);
        bidAskQtyFormatter = BidAskQtyFormatter.getInstance();
        formatMap.put(this.BIDASKQTYFORMATTER, bidAskQtyFormatter);
        futureDepthFormatter = FutureDepthFormatter.getInstance();
        formatMap.put(FUTUREDEPTHFORMATTER, futureDepthFormatter);
        top5Formatter = Top5Formatter.getInstance();
        formatMap.put(TOP5FORMATTER, top5Formatter);
        optionFormatter = OptionFormatter.getInstance();
        formatMap.put(OPTIONFORMATTER, optionFormatter);
        limitUpFormatter = LimitUpFormatter.getInstanc();
        formatMap.put(LIMITUPFORMATTER, limitUpFormatter);
        limitDownFormatter = LimitDownFormatter.getInstanc();
        formatMap.put(LIMITDOWNFORMATTER, limitDownFormatter);
        formatMap.put(LIMITDOWNFORMATTER, limitDownFormatter);
        fluctuationFormatter = FluctuationFormatter.getInstanc();
        formatMap.put(FLUCTUATIONFORMATTER, fluctuationFormatter);
        orderRatioFormatter = OrderRatioFormatter.getInstanc();
        formatMap.put(ORDERRATIOFORMATTER, orderRatioFormatter);
        orderRatioAHFormatter = OrderRatioAHFormatter.getInstanc();
        formatMap.put(ORDERRATIOAHFORMATTER, orderRatioAHFormatter);
        turnOverRateFormatter = TurnOverRateFormatter.getInstanc();
        formatMap.put(TURNOVERRATEFORMATTER, turnOverRateFormatter);

        warrantChartFormatter = warrantChartFormatter.getInstance();
        formatMap.put(WARRANT_CHARTFORMATTER, warrantChartFormatter);

        s_ChartFormatter = s_ChartFormatter.getInstance();
        formatMap.put(S_CHARTFORMATTER, s_ChartFormatter);
        
        VcmTriggerFomatter vcmTriggerFomatter = VcmTriggerFomatter.getInstance();
        formatMap.put(S_VcmTriggerFomatter, vcmTriggerFomatter);

        VcmTriggePeriodFormatter vcmTriggePeriodFormatter = VcmTriggePeriodFormatter.getInstance();
        formatMap.put(S_VcmTriggePeriodFormatter, vcmTriggePeriodFormatter);
        
        allDividendFormatter = AllDividendFormatter.getInstance();
        formatMap.put(S_AllDividendFormatter, allDividendFormatter);
        
        
        Iterator<Entry<String, String[]>> iterator = IQClient.formatterMap.entrySet().iterator();
        for (int i = 0; iterator.hasNext(); i++) {
            Entry<String, String[]> entry = iterator.next();
            String key = entry.getKey();
            Formatter formatter = formatMap.get(key);
            String[] value = entry.getValue();
            for (int j = 0; j < value.length; j++) {
                String filed = value[j];
                
//                System.err.println("--- in initFormatter .... filed=" + filed  + ", formatter="
//                		+ formatter.getClass().getSimpleName());
                
                fieldFormatMap.put(filed, formatter);

            }
        }
    }

    private StructFormatter() {
        initFormatter();
    }

    public void setIQStorageController(IQStorageController iqStorageController) {
        transFormatter.setIQStorageController(iqStorageController);
        d_chartFormatter.setIQStorageController(iqStorageController);
        transQueueFormatter.setIQStorageController(iqStorageController);
        bidAskSummarryFormatter.setIQStorageController(iqStorageController);
        bidAskSummarryAShareFormatter.setIQStorageController(iqStorageController);
        brokerFormatter.setIQStorageController(iqStorageController);

        stringFormatter.setIQStorageController(iqStorageController);
        doubleFormatter.setIQStorageController(iqStorageController);
        longFormatter.setIQStorageController(iqStorageController);
        bidAskFormatter.setIQStorageController(iqStorageController);
        buySellFormatter.setIQStorageController(iqStorageController);
        bidAskSummarryFormatter.setIQStorageController(iqStorageController);
        brokerFormatter.setIQStorageController(iqStorageController);
        transQueueFormatter.setIQStorageController(iqStorageController);
        transFormatter.setIQStorageController(iqStorageController);
        turnoverCBBCFormatter.setIQStorageController(iqStorageController);
        turnoverWarrFormatter.setIQStorageController(iqStorageController);
        priceUDFormatter.setIQStorageController(iqStorageController);
        memoFormatter.setIQStorageController(iqStorageController);
        d_chartFormatter.setIQStorageController(iqStorageController);
        m_chartFormatter.setIQStorageController(iqStorageController);
        s_ChartFormatter.setIQStorageController(iqStorageController);

        bidAskQtyFormatter.setIQStorageController(iqStorageController);
        futureDepthFormatter.setIQStorageController(iqStorageController);
        optionFormatter.setIQStorageController(iqStorageController);
        orderRatioFormatter.setIQStorageController(iqStorageController);
        orderRatioAHFormatter.setIQStorageController(iqStorageController);
        limitUpFormatter.setIQStorageController(iqStorageController);
        limitDownFormatter.setIQStorageController(iqStorageController);
        turnOverRateFormatter.setIQStorageController(iqStorageController);
        
        allDividendFormatter.setIQStorageController(iqStorageController);
    }

}
