package com.etnet.ui.portfolio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.etnet.commandcontroller.CommandController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.translog.Util;

public class CurrencyExchange extends Screen {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private final String RATE_FIELD_ID = ResManager.getFieldID("Rate");
    private static List<String> allExchangeType = new ArrayList<String>();
    private Map<Object, Double> exchangeRatioMap = new HashMap<Object, Double>();
    public static final String RMB_TO_HKD = "RMB";
    public static final String HKD = "HKD";

    private boolean isUser = false;
    static {
        allExchangeType.add("RMB");
        allExchangeType.add("CNY");
        allExchangeType.add("USD");
        allExchangeType.add("JPY");
        allExchangeType.add("EUR");
        allExchangeType.add("GBP");
        allExchangeType.add("CHF");
        allExchangeType.add("CAD");
        allExchangeType.add("AUD");
        allExchangeType.add("NZD");
        allExchangeType.add("SGD");
        allExchangeType.add("HKD");
    }

    private static CurrencyExchange currencyExchange = new CurrencyExchange();

    public static CurrencyExchange getInstance() {
        return currencyExchange;
    }

    private CurrencyExchange() {
        for (String code : allExchangeType) {
            CommandController.getInstance().subscribeCode(code, RATE_FIELD_ID, this);
        }
        isUser = true;
    }

    public Double exchange(String exchangeType, Double value, boolean isReverseExchange) {
        if (value == null) {
            return null;
        }
        if (!allExchangeType.contains(exchangeType)) {
            System.err.println("The type of " + exchangeType
                    + " not support exchange, please handle it in the class of CurrencyExchange");
        }
        if (!isUser) {
            isUser = true;
            sendRequest();
        }
        if (exchangeType.equals("CNY")) {
            exchangeType = "RMB";
        }
        Double exchangeRatio = exchangeRatioMap.get(exchangeType);
        if (exchangeType.equals("JPY")) { // /JPY(3) need * 1000
            exchangeRatio *= 1000;
        }
        if (exchangeRatio == null) {
            return value;
        }
        if (isReverseExchange) {
            return value / exchangeRatio.doubleValue();
        }
        return value * exchangeRatio.doubleValue();
    }

    private void sendRequest() {
        for (String code : allExchangeType) {
            CommandController.getInstance().subscribeCode(code, RATE_FIELD_ID, this);
        }
    }

    @Override
    public synchronized void update(DataStruct dataStruct) {
        if (dataStruct != null && dataStruct instanceof QuoteQueue) {
            QuoteQueue queue = (QuoteQueue) dataStruct;
            QuoteStruct struct = null;
            for (int i = 0; i < queue.size(); i++) {
                struct = queue.getStruct(i);
                final String txt = (String) struct.getFieldValueMap().get(RATE_FIELD_ID);
                Double rate = Util.parseRate_Chris(txt);
                if (rate != null) {
                    exchangeRatioMap.put(struct.getCode(), rate);
                }
            }
        }
    }

    public void inactive() {
        List<String> fid = new ArrayList<String>();
        fid.add(RATE_FIELD_ID);
        for (String code : allExchangeType) {
            CommandController.getInstance().unSubscribeCode(code, fid, this);
        }
        this.isUser = false;
    }
}
