package com.etnet.ui.futures.options.bean;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.fieldstruct.OptionStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.translog.Util;

public class OptionsInfo {

    // private String code;
    private Double strike;
    private boolean flag = false;
    // private String month;

    protected Map<String, Object> fieldToValueMap = new HashMap<String, Object>();

    public void updateValue(Float futurePrice, Float expiryDay, boolean isAllUpdate, boolean isStork) {
        if (flag || isAllUpdate) {
            Object putBid = this.getValue("OPTIONPUT" + Option_bid);
            Object putAsk = this.getValue("OPTIONPUT" + Option_ask);
            Object strikeObj = this.getValue("OPTION_STRIKE");
            Object callBid = this.getValue("OPTIONCALL" + Option_bid);
            Object callAsk = this.getValue("OPTIONCALL" + Option_ask);
            if (putAsk != null && putBid != null && strikeObj != null && futurePrice != null) {
                if (expiryDay != null && StaticDataController.getRiskFree() != null) {
                    double putIV = OptionsCalculator.calculateIV(Float.parseFloat(strikeObj.toString()), 'P', Float
                            .parseFloat(putBid.toString()), Float.parseFloat(putAsk.toString()), futurePrice,
                                                                 expiryDay, Double.parseDouble(StaticDataController
                                                                         .getRiskFree())); // 34.0
                    double putDelta = OptionsCalculator.calculateDelta(Float.parseFloat(strikeObj.toString()), 'P',
                                                                       futurePrice, expiryDay, putIV);

                    // System.out.println("begin=====");
                    // System.out.println(Float.parseFloat(strikeObj.toString()));
                    // System.out.println(Float.parseFloat(putBid.toString()));
                    // System.out.println(Float.parseFloat(putAsk.toString()));
                    // System.out.println(Float.parseFloat(futurePrice.toString()));
                    // System.out.println(Float.parseFloat(expiryDay.toString()));
                    // System.out.println(StaticDataController.getRiskFree());
                    // System.out.println("end=====");
                    String putIVStr = OptionsCalculator.formatIV(putIV);
                    if (!putIVStr.equals("")) {
                        valueFormat("OPTIONPUT", "I.V.", putIVStr);
                        if ((putDelta < 1 && putDelta > 0) || (putDelta < 0 && putDelta > -1)) {
                            valueFormat("OPTIONPUT", "Delta", com.etnet.ui.formatter.Util
                                    .formatSign(com.etnet.ui.formatter.Util.formatDecimal(putDelta, 3)));
                        }
                    } else {
                        valueFormat("OPTIONPUT", "I.V.", "");
                        valueFormat("OPTIONPUT", "Delta", "");
                    }
                }
                double putTV = OptionsCalculator.calculateTV(Float.parseFloat(strikeObj.toString()), 'P', Float
                        .parseFloat(putBid.toString()), Float.parseFloat(putAsk.toString()), futurePrice);
                double putPreTV = OptionsCalculator.calculatePercentTV(Float.parseFloat(strikeObj.toString()), Float
                        .parseFloat(putBid.toString()), Float.parseFloat(putAsk.toString()), putTV);

                if (isStork) {
                    if (Math.round(putTV * 100) != 0) {
                        valueFormat("OPTIONPUT", "T.V.", Math.round(putTV * 100));
                        if (Math.round(putPreTV) != 0) {
                            valueFormat("OPTIONPUT", "%T.V.", Math.round(putPreTV));
                        } else {
                            valueFormat("OPTIONPUT", "%T.V.", 0);
                        }
                    } else {
                        valueFormat("OPTIONPUT", "T.V.", "");
                        valueFormat("OPTIONPUT", "%T.V.", "");
                    }
                } else {
                    if (Math.round(putTV) != 0) {
                        valueFormat("OPTIONPUT", "T.V.", Math.round(putTV));
                        if (Math.round(putPreTV) != 0) {
                            valueFormat("OPTIONPUT", "%T.V.", Math.round(putPreTV));
                        } else {
                            valueFormat("OPTIONPUT", "%T.V.", 0);
                        }
                    } else {
                        valueFormat("OPTIONPUT", "T.V.", "");
                        valueFormat("OPTIONPUT", "%T.V.", "");
                    }
                }

                if (Float.parseFloat(putAsk.toString()) <= 0 || Float.parseFloat(putBid.toString()) <= 0) {
                    // valueFormat("OPTIONPUT", "I.V.", "");
                    // valueFormat("OPTIONPUT", "Delta", "");
                    valueFormat("OPTIONPUT", "T.V.", "");
                    valueFormat("OPTIONPUT", "%T.V.", "");
                }
            }
            if (callAsk != null && callBid != null && strikeObj != null && futurePrice != null) {
                if (expiryDay != null && StaticDataController.getRiskFree() != null) {
                    double callIV = OptionsCalculator.calculateIV(Float.parseFloat(strikeObj.toString()), 'C', Float
                            .parseFloat(callBid.toString()), Float.parseFloat(callAsk.toString()), futurePrice,
                                                                  expiryDay, Double.parseDouble(StaticDataController
                                                                          .getRiskFree())); // 34.0

                    double callDelta = OptionsCalculator.calculateDelta(Float.parseFloat(strikeObj.toString()), 'C',
                                                                        futurePrice, expiryDay, callIV);

                    String callIVStr = OptionsCalculator.formatIV(callIV);
                    if (!callIVStr.equals("")) {
                        valueFormat("OPTIONCALL", "I.V.", callIVStr);
                        if ((callDelta < 1 && callDelta > 0) || (callDelta < 0 && callDelta > -1)) {
                            valueFormat("OPTIONCALL", "Delta", com.etnet.ui.formatter.Util
                                    .formatSign(com.etnet.ui.formatter.Util.formatDecimal(callDelta, 3)));
                        }
                    } else {
                        valueFormat("OPTIONCALL", "I.V.", "");
                        valueFormat("OPTIONCALL", "Delta", "");
                    }
                }
                double callTV = OptionsCalculator.calculateTV(Float.parseFloat(strikeObj.toString()), 'C', Float
                        .parseFloat(callBid.toString()), Float.parseFloat(callAsk.toString()), futurePrice);
                double callPreTV = OptionsCalculator.calculatePercentTV(Float.parseFloat(strikeObj.toString()), Float
                        .parseFloat(callBid.toString()), Float.parseFloat(callAsk.toString()), callTV);
                // System.out.println("begin=====");
                // System.out.println(Float.parseFloat(strikeObj.toString()));
                // System.out.println(Float.parseFloat(callBid.toString()));
                // System.out.println(Float.parseFloat(callAsk.toString()));
                // System.out.println(Float.parseFloat(futurePrice.toString()));
                // System.out.println(Float.parseFloat(expiryDay.toString()));
                // System.out.println(StaticDataController.getRiskFree());
                // System.out.println("end=====");

                if (isStork) {
                    if (Math.round(callTV * 100) != 0) {
                        valueFormat("OPTIONCALL", "T.V.", Math.round(callTV * 100));
                        if (Math.round(callPreTV) != 0) {
                            valueFormat("OPTIONCALL", "%T.V.", Math.round(callPreTV));
                        } else {
                            valueFormat("OPTIONCALL", "%T.V.", 0);
                        }
                    } else {
                        valueFormat("OPTIONCALL", "T.V.", "");
                        valueFormat("OPTIONCALL", "%T.V.", "");
                    }
                } else {
                    if (Math.round(callTV) != 0) {
                        valueFormat("OPTIONCALL", "T.V.", Math.round(callTV));
                        if (Math.round(callPreTV) != 0) {
                            valueFormat("OPTIONCALL", "%T.V.", Math.round(callPreTV));
                        } else {
                            valueFormat("OPTIONCALL", "%T.V.", 0);
                        }
                    } else {
                        valueFormat("OPTIONCALL", "T.V.", "");
                        valueFormat("OPTIONCALL", "%T.V.", "");
                    }
                }

                if (Float.parseFloat(callAsk.toString()) <= 0 || Float.parseFloat(callAsk.toString()) <= 0) {
                    valueFormat("OPTIONCALL", "T.V.", "");
                    valueFormat("OPTIONCALL", "%T.V.", "");
                }
            }
        }
        flag = false;
    }

    public void setValue(String key, OptionStruct struct) {
        if (key != null && fieldIds.contains(key) && struct != null) {
            valueFormat("OPTIONCALL", key, struct.getCallValue());
            valueFormat("OPTIONPUT", key, struct.getPutValue());
            if (Option_FutureSingleQty.equals(key)) {
                String[] strArray = parseFutureSingleQty(struct.getCallValue());
                if (strArray[1] != null) {
                    valueFormat("OPTIONCALL", "TD_BIDQTY", strArray[1]);
                }
                if (strArray[0] != null) {
                    valueFormat("OPTIONCALL", "TD_ASKQTY", strArray[0]);
                }
                strArray = parseFutureSingleQty(struct.getPutValue());
                if (strArray[1] != null) {
                    valueFormat("OPTIONPUT", "TD_BIDQTY", strArray[1]);
                }
                if (strArray[0] != null) {
                    valueFormat("OPTIONPUT", "TD_ASKQTY", strArray[0]);
                }
            } else if (Option_FutureGOI.equals(key) || Option_FutureChgGOI.equals(key)) {
                String callGoi = (String) this.getValue("OPTIONCALL" + Option_FutureGOI);
                String callGoiChg = (String) this.getValue("OPTIONCALL" + Option_FutureChgGOI);
                if (callGoiChg != null && callGoi != null) {
                    valueFormat("OPTIONCALL", "TD_PRVGOI", Long.parseLong(callGoi) - Long.parseLong(callGoiChg));
                }
                String putGoi = (String) this.getValue("OPTIONPUT" + Option_FutureGOI);
                String putGoiChg = (String) this.getValue("OPTIONPUT" + Option_FutureChgGOI);
                if (putGoiChg != null && putGoi != null) {
                    valueFormat("OPTIONPUT", "TD_PRVGOI", Long.parseLong(putGoi) - Long.parseLong(putGoiChg));
                }
            } else if (Option_FutureNOI.equals(key) || Option_FutureChgNOI.equals(key)) {
                String callNoi = (String) this.getValue("OPTIONCALL" + Option_FutureNOI);
                String callNoiChg = (String) this.getValue("OPTIONCALL" + Option_FutureChgNOI);
                if (callNoiChg != null && callNoi != null) {
                    valueFormat("OPTIONCALL", "TD_PRVNOI", Long.parseLong(callNoi) - Long.parseLong(callNoiChg));
                }
                String putNoi = (String) this.getValue("OPTIONPUT" + Option_FutureNOI);
                String putNoiChg = (String) this.getValue("OPTIONPUT" + Option_FutureChgNOI);
                if (putNoiChg != null && putNoi != null) {
                    valueFormat("OPTIONPUT", "TD_PRVNOI", Long.parseLong(putNoi) - Long.parseLong(putNoiChg));
                }
            }
            if (key.equals(Option_ask) || key.equals(Option_bid) || key.equals(strike)) {
                Object putBid = this.getValue("OPTIONPUT" + Option_bid);
                Object putAsk = this.getValue("OPTIONPUT" + Option_ask);
                Object strikeObj = this.getValue("OPTION_STRIKE");
                Object callBid = this.getValue("OPTIONCALL" + Option_bid);
                Object callAsk = this.getValue("OPTIONCALL" + Option_ask);
                if (putAsk != null && putBid != null && strikeObj != null) {
                    flag = true;
                }
                if (callAsk != null && callBid != null && strikeObj != null) {
                    flag = true;
                }
            }
        }
    }

    public static String[] parseFutureSingleQty(String str) {
        if (str == null) {
            return new String[2];
        } else {
            String[] strArray = str.split("\\|");
            if (strArray.length == 2)
                return new String[] { strArray[0], strArray[1] };
            else
                return new String[2];
        }
    }

    public Object getValue(String key) {
        return fieldToValueMap.get(key);
    }

    public void valueFormat(String callPut, String key, Object value) {
        String newValue = "";
        if ("OPTION_STRIKE".equals(key)) {
            newValue = Util.formatNominal1((Double) value);
            // } else if ("TD_BIDQTY".equals(key) || "TD_ASKQTY".equals(key) || Option_FutureLastQty.equals(key)) {
            // newValue = Util.formatQuantity((String) value, 1);
            // } else if((Option_ask.equals(key)||Option_bid.equals(key))&&value==null) {
        } else if (value == null) {
            // fieldToValueMap.put(callPut + key, value);
            return;
        } else {
            fieldToValueMap.put(callPut + key, value);
            return;
        }
        fieldToValueMap.put(callPut + key, newValue);
    }

    // private String askVolume;
    // private String bidVolume;

    static String Option_FutureSingleQty;
    static String Option_FutureLastQty;
    static String Option_Vol;
    static String Option_ask;
    static String Option_bid;
    static String Option_nominal;
    static String Option_change;
    static String Option_close;
    static String Option_open;
    static String Option_high;
    static String Option_low;
    static String Option_FuturePrvVol;
    static String Option_FutureChgVol;
    static String Option_FutureGOI;
    static String Option_FutureChgGOI;
    static String Option_FutureNOI;
    static String Option_FutureChgNOI;
    static String Option_expiryDate;

    static Set<String> fieldIds = new HashSet<String>();
    {
        ResManager rm = ResManager.getInstance();
        fieldIds.add(Option_FutureSingleQty = rm.getFieldID("Option_FutureSingleQty"));
        fieldIds.add(Option_FutureLastQty = rm.getFieldID("Option_FutureLastQty"));
        fieldIds.add(Option_Vol = rm.getFieldID("Option_Vol"));
        fieldIds.add(Option_ask = rm.getFieldID("Option_ask"));
        fieldIds.add(Option_bid = rm.getFieldID("Option_bid"));
        fieldIds.add(Option_nominal = rm.getFieldID("Option_nominal"));
        fieldIds.add(Option_change = rm.getFieldID("Option_change"));
        fieldIds.add(Option_close = rm.getFieldID("Option_close"));

        fieldIds.add(Option_open = rm.getFieldID("Option_open"));
        fieldIds.add(Option_high = rm.getFieldID("Option_high"));
        fieldIds.add(Option_low = rm.getFieldID("Option_low"));

        fieldIds.add(Option_FuturePrvVol = rm.getFieldID("Option_FuturePrvVol"));
        fieldIds.add(Option_FutureChgVol = rm.getFieldID("Option_FutureChgVol"));
        fieldIds.add(Option_FutureGOI = rm.getFieldID("Option_FutureGOI"));
        fieldIds.add(Option_FutureChgGOI = rm.getFieldID("Option_FutureChgGOI"));
        fieldIds.add(Option_FutureNOI = rm.getFieldID("Option_FutureNOI"));
        fieldIds.add(Option_FutureChgNOI = rm.getFieldID("Option_FutureChgNOI"));
        fieldIds.add(rm.getFieldID("Option_LastIndicator"));
        fieldIds.add(Option_expiryDate = rm.getFieldID("expiryDate"));
    }

    public Double getStrike() {
        return strike;
    }

    public void setStrike(Double strike) {
        this.strike = strike;
        valueFormat("", "OPTION_STRIKE", strike);
    }

    // public String getCode() {
    // return code;
    // }
    //
    // public void setCode(String code) {
    // this.code = code;
    // }

    // public String getMonth() {
    // return month;
    // }
    //
    // public void setMonth(String month) {
    // this.month = month;
    // }

    // public String getAskVolume() {
    // return askVolume;
    // }
    //
    // public void setAskVolume(String askVolume) {
    // this.askVolume = askVolume;
    // }
    //
    // public String getBidVolume() {
    // return bidVolume;
    // }
    //
    // public void setBidVolume(String bidVolume) {
    // this.bidVolume = bidVolume;
    // }
}
