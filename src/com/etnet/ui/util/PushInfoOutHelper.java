package com.etnet.ui.util;

import java.text.DecimalFormat;

import com.etnet.client.IQClient;
import com.etnet.ui.jsUtil.JSHandler;

public abstract class PushInfoOutHelper {

    private static final String pushOrderInfoJS = "placeOrder";

    // public static void pushTransInfoOut(String _code, String _type, String _price, String _vol) {
    public static void pushTransInfoOut(String _code, String _type, String _price, String _vol, String _lotSize,
            String _market) {
        // if (ResManager.getInstance().getSystemCfg("toggleKey").equals("enablekey")) {
        // return;
        // }

        _price = _price.trim();
        if (_price.length() == 0) {
            _price = "0";
        }

        _vol = _vol.trim();
        if (_vol.length() == 0) {
            _vol = "0";
        }

        if (!"SZA".equalsIgnoreCase(_market)) {
            try {
                double codeValue = new DecimalFormat("#").parse(_code).intValue();
                _code = new DecimalFormat("00000").format(codeValue);
            } catch (Exception nfe) {
                System.out.println("Code is not number: " + nfe.getMessage());
                return;
            }
        }
        // Price value must multi with 1K
        try {
            double priceValue = new DecimalFormat("#,###.#").parse(_price).doubleValue();
            // _price = (long) (priceValue * 1000) + ""; //fix bug: 65.100 --> 65099
            _price = String.valueOf(Math.round(priceValue * 1000d));
        } catch (Exception nfe) {
            System.out.println("NumberFormatException: " + nfe.getMessage());
            return;
        }

        // vol must parse K and M or B
        if (_vol.endsWith("B") || _vol.endsWith("M") || _vol.endsWith("K")) {
            String volStringValue = _vol.substring(0, _vol.length() - 1).trim();
            String suffix = _vol.substring(_vol.length() - 1);
            try {
                double volValue = new DecimalFormat("#.#").parse(volStringValue).doubleValue();
                if (suffix.equals("B")) {
                    _vol = String.valueOf(Math.round(volValue * 1000000000d));
                } else if (suffix.equals("M")) {
                    _vol = String.valueOf(Math.round(volValue * 1000000d));
                } else if (suffix.equals("K")) {
                    _vol = String.valueOf(Math.round(volValue * 1000d));
                }
            } catch (Exception nfe) {
                System.out.println("NumberFormatException: " + nfe.getMessage());
                return;
            }
        }

        if (_vol.trim().length() == 0 || _vol.indexOf("-") >= 0) {
            _vol = "0";
        }

        if (_price.trim().length() == 0 || _price.indexOf("-") >= 0) {
            _price = "0";
        }

        final String code = _code;
        final String type = _type;
        final String price = _price;
        final String vol = _vol;
        // final String vol = unitAlign(_vol); // changed by Rocky, to make Unit Align, eg: 12345 to 12000
        final String lotSize = _lotSize;
        final String market = _market;


        if (IQClient.getInstance().enableBringBrokerPrice().equals("false")) {
            return;
        }

        // price = unitAlign(price);

        Runnable task = new Runnable() {
            public void run() {
                try {
                    // JSHandler.callJS(IQClient.getInstance(), pushOrderInfoJS, new String[] { code, type, price, vol
                    // });
                    // update to pass more parameter: lot size
                    // if(IQClient.getInstance().needLotsize()){
                    //                        
                    // }
                    if (IQClient.getInstance().needLotsize()) {
                        JSHandler.callJS(IQClient.getInstance(), pushOrderInfoJS, new String[] { code, type, price,
                                vol, lotSize, market });
                    } else {
                        String lotsize_NoNeed = "";
                        JSHandler.callJS(IQClient.getInstance(), pushOrderInfoJS, new String[] { code, type, price,
                                vol, lotsize_NoNeed, market });
                    }
                } catch (Exception e) {
                    System.err.println("Exception: " + e.getMessage());
                }
            }
        };
        new Thread(task).start();
    }
}
