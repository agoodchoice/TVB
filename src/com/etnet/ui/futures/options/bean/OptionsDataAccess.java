package com.etnet.ui.futures.options.bean;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.OptionMap;
import com.etnet.storage.struct.fieldstruct.OptionStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.translog.Util;

public class OptionsDataAccess {
    static List<String> fieldidsNominal = new ArrayList<String>();
    static List<String> fieldidsFuture1 = new ArrayList<String>();
    static List<String> fieldidsFuture2 = new ArrayList<String>();
    static List<String> fieldidsTotal = new ArrayList<String>();
    static List<String> fieldIdsA = new ArrayList<String>();
    static List<String> fieldIdsB = new ArrayList<String>();
    static List<String> fieldIdsC = new ArrayList<String>();
    static List<String> fieldIdsD = new ArrayList<String>();
    static List<String> fieldIdsE = new ArrayList<String>();
    static List<String> fieldIdsF = new ArrayList<String>();
    static List<String> fieldIdsG = new ArrayList<String>();
    static List<String> fieldIdsH = new ArrayList<String>();
    static List<String>[] fieldIdArray = new List[] { fieldIdsA, fieldIdsB, fieldIdsC, fieldIdsD, fieldIdsE, fieldIdsF,
            fieldIdsG, fieldIdsH };
    static List<String> commonFieldids = new ArrayList<String>();

    static {
        ResManager rm = ResManager.getInstance();
        commonFieldids.add(rm.getFieldID("Option_ask"));
        commonFieldids.add(rm.getFieldID("Option_bid"));
        commonFieldids.add(rm.getFieldID("Option_FutureSingleQty"));

        fieldIdsA.add(rm.getFieldID("Option_Vol"));
        fieldIdsA.add(rm.getFieldID("Option_nominal"));
        fieldIdsA.add(rm.getFieldID("Option_FutureLastQty"));
        fieldIdsA.add(rm.getFieldID("Option_change"));
        fieldIdsA.add(rm.getFieldID("Option_LastIndicator"));

        fieldIdsB.add(rm.getFieldID("Option_Vol"));
        fieldIdsB.add(rm.getFieldID("Option_open"));
        fieldIdsB.add(rm.getFieldID("Option_high"));
        fieldIdsB.add(rm.getFieldID("Option_low"));

        fieldIdsC.add(rm.getFieldID("Option_Vol"));
        fieldIdsC.add(rm.getFieldID("Option_close"));
        fieldIdsC.add(rm.getFieldID("Option_nominal"));
        fieldIdsC.add(rm.getFieldID("Option_change"));
        fieldIdsC.add(rm.getFieldID("Option_LastIndicator"));

        fieldIdsD.add(rm.getFieldID("Option_FuturePrvVol"));
        fieldIdsD.add(rm.getFieldID("Option_FutureChgVol"));
        fieldIdsD.add(rm.getFieldID("Option_Vol"));

        fieldIdsE.add(rm.getFieldID("Option_FutureGOI"));
        fieldIdsE.add(rm.getFieldID("Option_FutureChgGOI"));

        fieldIdsF.add(rm.getFieldID("Option_FutureNOI"));
        fieldIdsF.add(rm.getFieldID("Option_FutureChgNOI"));

        fieldIdsG.add(rm.getFieldID("Option_Vol"));

        fieldidsNominal.add(ResManager.getFieldID("nominal"));
        fieldidsFuture1.add(ResManager.getFieldID("nominal"));
        fieldidsFuture2.add(ResManager.getFieldID("expiryDate"));

        fieldidsTotal.add(ResManager.getFieldID("Option_TtlVol"));
        fieldidsTotal.add(ResManager.getFieldID("Option_TtlPrvVol"));
        fieldidsTotal.add(ResManager.getFieldID("Option_TtlGOI"));
        fieldidsTotal.add(ResManager.getFieldID("Option_TtlNOI"));
        fieldidsTotal.add(ResManager.getFieldID("Option_TtlChgGOI"));
        fieldidsTotal.add(ResManager.getFieldID("Option_TtlChgNOI"));
    }

    private int mode;
    public final static int STANDARDMODE = 0;
    public final static int OPENHIGHLOWMODE = 1;
    public final static int PRVCLSMODE = 2;
    public final static int PRVVOLMODE = 3;
    public final static int GOIMODE = 4;
    public final static int NOIMODE = 5;
    public final static int ANALYSIS1MODE = 6;
    public final static int ANALYSIS2MODE = 7;

    List<OptionsInfo> dataList = new ArrayList<OptionsInfo>();
    AnalysisInfo analysisInfo = new AnalysisInfo();
    OptionsTotalInfo totalInfo = new OptionsTotalInfo();

    public OptionsTotalInfo getTotalInfo() {
        return totalInfo;
    }

    Map<Double, OptionsInfo> dataMap = new HashMap<Double, OptionsInfo>();
    String code;
    String month;
    String realCode;
    OptionsComparator comparator = new OptionsComparator();
    {
        comparator.setAsc(true);
    }

    public void requestData(Screen screen) {
        if (code != null && month != null) {
            screen.getCommandController().subscribeCode(realCode, fieldIdArray[mode], screen);
            screen.getCommandController().subscribeCode(realCode, commonFieldids, screen);
            // screen.getCommandController().subscribeCode(realCode.replace("_", ""), commonFieldids, screen);
            

            String underlyingCode = getUnderlyingCode();
            
            // System.out.println("----underlyingCode=" + underlyingCode);
            
            		
            if(underlyingCode != null ) { 
            	screen.getCommandController().subscribeCode(underlyingCode, fieldidsNominal, screen);
            }
            
            // System.out.println("subscibe  code:" + getUnderlyingCode() + "  fieldids:" + fieldidsNominal);

            screen.getCommandController().subscribeCode(realCode, fieldidsFuture2, screen);
            // System.out.println("subscibe  code:" + realCode + "  fieldids:" + fieldidsFuture2);
            List<String> monthList = Util.getOptionMonth(this.getCode());
            if (monthList.size() > 0) {
                screen.getCommandController().subscribeCode(code + "." + monthList.get(0), fieldidsFuture1, screen);
            }
            screen.getCommandController().subscribeCode(code + "_C", fieldidsTotal, screen);
            screen.getCommandController().subscribeCode(code + "_P", fieldidsTotal, screen);
            dataRequested = true;
        }
    }

    boolean dataRequested = false;

    public void closeDataRequest(Screen screen) {
        clearData();
        if (code != null && month != null && dataRequested) {
            screen.getCommandController().unSubscribeCode(realCode, fieldIdArray[mode], screen);
            screen.getCommandController().unSubscribeCode(realCode, commonFieldids, screen);
            // System.out.println("unSubscibe  code:" + realCode + "  fieldids:" + fieldIdArray[mode]);
            
            // screen.getCommandController().unSubscribeCode(getUnderlyingCode(), fieldidsNominal, screen);
            
            String underlyingCode = getUnderlyingCode();
            
            // System.out.println("----underlyingCode=" + underlyingCode);
            
            		
            if( underlyingCode != null ){
            	screen.getCommandController().unSubscribeCode(underlyingCode, fieldidsNominal, screen);
            }
            
            // System.out.println("subscibe  code:" + getUnderlyingCode() + "  fieldids:" + fieldidsNominal);
            dataRequested = false;

            screen.getCommandController().unSubscribeCode(realCode, fieldidsFuture2, screen);
            List<String> monthList = Util.getOptionMonth(this.getCode());
            if (monthList.size() > 0) {
                screen.getCommandController().unSubscribeCode(code + "." + monthList.get(0), fieldidsFuture1, screen);
            }
            screen.getCommandController().unSubscribeCode(code + "_C", fieldidsTotal, screen);
            screen.getCommandController().unSubscribeCode(code + "_P", fieldidsTotal, screen);
        }
    }

    public void clearData() {
        nominalListIndex = -1;
        dataList.clear();
        dataMap.clear();
        analysisInfo.clear();
        totalInfo.clear();
    }

    public OptionsInfo getData(int row) {
        if (dataList != null && row < dataList.size())
            return dataList.get(row);
        return null;
    }

    public List getDataList() {
        return dataList;
    }

    public int getRowCount() {
        return dataList.size();
    }

    public void updateData(QuoteQueue queue) {

        // setCall_GOI(0l);
        // setCall_NOI(0l);
        // setCall_PreGOI(0l);
        // setCall_PreNOI(0l);
        // setCall_PreVol(0l);
        // setCall_Vol(0l);
        // setPut_GOI(0l);
        // setPut_NOI(0l);
        // setPut_PreGOI(0l);
        // setPut_preNOI(0l);
        // setPut_PreVol(0l);
        // setPut_Vol(0l);
        //
        // setCall_TotalVol(0L);
        // setCall_TotalPreVol(0L);
        // setCall_TotalGOI(0l);
        // setCall_TotalPreGOI(0l);
        // setCall_TotalNOI(0l);
        // setCall_TotalPreNOI(0l);
        // setPut_TotalVol(0L);
        // setPut_TotalPreVol(0L);
        // setPut_TotalGOI(0l);
        // setPut_TotalPreGOI(0l);
        // setPut_TotalNOI(0l);
        // setPut_TotalPreNOI(0l);
        //
        // setCall_TotalValChg(0l);
        // setCall_TotalGoiChg(0l);
        // setCall_TotalNoiChg(0l);
        // setPut_TotalValChg(0l);
        // setPut_TotalGoiChg(0l);
        // setPut_TotalNoiChg(0l);
        // setUnderlyingNominal(0);
        // setNominalListIndex(0);

        int count = 0;
        for (int i = 0; i < queue.size(); i++) {
            QuoteStruct struct = queue.getStruct(i);
            count += updateData(struct);
            updateTotalData(struct);
        }
        boolean isStork = false;
        String underlyingCode = Util.getOptionUnderlying(getCode());
        if (underlyingCode == null || underlyingCode.length() < 1) {

        } else if (com.etnet.ui.formatter.Util.isNumeric(underlyingCode)) {
            isStork = true;
        }
        if (dataList != null) {
            for (int i = 0; i < dataList.size(); i++) {
                OptionsInfo info = dataList.get(i);
                // String call_val = (String) dataList.get(i).getValue("OPTIONCALL" +
                // ResManager.getFieldID("Option_Vol"));
                // if (call_val != null && com.etnet.ui.formatter.Util.isDouble(call_val)) {
                // if (getCall_Vol() < Long.parseLong(call_val)) {
                // setCall_Vol(Long.parseLong(call_val));
                // }
                // setCall_TotalVol(getCall_TotalVol() + Long.parseLong(call_val));
                // }
                // String put_val = (String) dataList.get(i).getValue("OPTIONPUT" +
                // ResManager.getFieldID("Option_Vol"));
                // if (put_val != null && com.etnet.ui.formatter.Util.isDouble(put_val)) {
                // if (getPut_Vol() < Long.parseLong(put_val)) {
                // setPut_Vol(Long.parseLong(put_val));
                // }
                // setPut_TotalVol(getPut_TotalVol() + Long.parseLong(put_val));
                // }
                // String call_PreVal = (String) dataList.get(i)
                // .getValue("OPTIONCALL" + ResManager.getFieldID("Option_FuturePrvVol"));
                // if (call_PreVal != null && com.etnet.ui.formatter.Util.isDouble(call_PreVal)) {
                // if (getCall_PreVol() < Long.parseLong(call_PreVal)) {
                // setCall_PreVol(Long.parseLong(call_PreVal));
                // }
                // setCall_TotalPreVol(getCall_TotalPreVol() + Long.parseLong(call_PreVal));
                // }
                // String put_PreVal = (String) dataList.get(i)
                // .getValue("OPTIONPUT" + ResManager.getFieldID("Option_FuturePrvVol"));
                // if (put_PreVal != null && com.etnet.ui.formatter.Util.isDouble(put_PreVal)) {
                // if (getPut_PreVol() < Long.parseLong(put_PreVal)) {
                // setPut_PreVol(Long.parseLong(put_PreVal));
                // }
                // setPut_TotalPreVol(getPut_TotalPreVol() + Long.parseLong(put_PreVal));
                // }
                // String call_GOI = (String) dataList.get(i)
                // .getValue("OPTIONCALL" + ResManager.getFieldID("Option_FutureGOI"));
                // if (call_GOI != null && com.etnet.ui.formatter.Util.isDouble(call_GOI)) {
                // if (getCall_GOI() < Long.parseLong(call_GOI)) {
                // setCall_GOI(Long.parseLong(call_GOI));
                // }
                // setCall_TotalGOI(getCall_TotalGOI() + Long.parseLong(call_GOI));
                // }
                //
                // String put_GOI = (String) dataList.get(i).getValue(
                // "OPTIONPUT"
                // + ResManager.getFieldID("Option_FutureGOI"));
                // if (put_GOI != null && com.etnet.ui.formatter.Util.isDouble(put_GOI)) {
                // if (getPut_GOI() < Long.parseLong(put_GOI)) {
                // setPut_GOI(Long.parseLong(put_GOI));
                // }
                // setPut_TotalGOI(getPut_TotalGOI() + Long.parseLong(put_GOI));
                // }
                // Long call_PreGOI = (Long) dataList.get(i).getValue("OPTIONCALLTD_PRVGOI");
                // if (call_PreGOI != null) {
                // if (getCall_PreGOI() < call_PreGOI) {
                // setCall_PreGOI(call_PreGOI);
                // }
                // setCall_TotalPreGOI(getCall_TotalPreGOI() + call_PreGOI);
                // }
                // Long put_PreGOI = (Long) dataList.get(i).getValue("OPTIONPUTTD_PRVGOI");
                // if (put_PreGOI != null) {
                // if (getPut_PreGOI() < put_PreGOI) {
                // setPut_PreGOI(put_PreGOI);
                // }
                // setPut_TotalPreGOI(getPut_TotalPreGOI() + put_PreGOI);
                // }
                // String call_NOI = (String) dataList.get(i)
                // .getValue("OPTIONCALL" + ResManager.getFieldID("Option_FutureNOI"));
                // if (call_NOI != null && com.etnet.ui.formatter.Util.isDouble(call_NOI)) {
                // if (getCall_NOI() < Long.parseLong(call_NOI)) {
                // setCall_NOI(Long.parseLong(call_NOI));
                // }
                // setCall_TotalNOI(getCall_TotalNOI() + Long.parseLong(call_NOI));
                // }
                // String put_NOI = (String) dataList.get(i).getValue(
                // "OPTIONPUT"
                // + ResManager.getFieldID("Option_FutureNOI"));
                // if (put_NOI != null && com.etnet.ui.formatter.Util.isDouble(put_NOI)) {
                // if (getPut_NOI() < Long.parseLong(put_NOI)) {
                // setPut_NOI(Long.parseLong(put_NOI));
                // }
                // setPut_TotalNOI(getPut_TotalNOI() + Long.parseLong(put_NOI));
                // }
                // Long call_PreNOI = (Long) dataList.get(i).getValue("OPTIONCALLTD_PRVNOI");
                // if (call_PreNOI != null) {
                // if (getCall_PreNOI() < call_PreNOI) {
                // setCall_PreNOI(call_PreNOI);
                // }
                // setCall_TotalPreNOI(getCall_TotalPreNOI() + call_PreNOI);
                // }
                // Long put_PreNOI = (Long) dataList.get(i).getValue("OPTIONPUTTD_PRVNOI");
                // if (put_PreNOI != null) {
                // if (getPut_preNOI() < put_PreNOI) {
                // setPut_preNOI(put_PreNOI);
                // }
                // setPut_TotalPreNOI(getPut_TotalPreNOI() + put_PreNOI);
                // }
                // String call_GoiChg = (String) dataList.get(i)
                // .getValue("OPTIONCALL" + ResManager.getFieldID("Option_FutureChgGOI"));
                // if (call_GoiChg != null && com.etnet.ui.formatter.Util.isDouble(call_GoiChg)) {
                // setCall_TotalGoiChg(getCall_TotalGoiChg() + Long.parseLong(call_GoiChg));
                // }
                // String put_GoiChg = (String) dataList.get(i)
                // .getValue("OPTIONPUT" + ResManager.getFieldID("Option_FutureChgGOI"));
                // if (put_GoiChg != null && com.etnet.ui.formatter.Util.isDouble(put_GoiChg)) {
                // setPut_TotalGoiChg(getPut_TotalGoiChg() + Long.parseLong(put_GoiChg));
                // }
                // String call_ValChg = (String) dataList.get(i)
                // .getValue("OPTIONCALL" + ResManager.getFieldID("Option_FutureChgVol"));
                // if (call_ValChg != null && com.etnet.ui.formatter.Util.isDouble(call_ValChg)) {
                // setCall_TotalValChg(getCall_TotalValChg() + Long.parseLong(call_ValChg));
                // }
                // String put_ValChg = (String) dataList.get(i)
                // .getValue("OPTIONPUT" + ResManager.getFieldID("Option_FutureChgVol"));
                // if (put_ValChg != null && com.etnet.ui.formatter.Util.isDouble(put_ValChg)) {
                // setPut_TotalValChg(getPut_TotalValChg() + Long.parseLong(put_ValChg));
                // }
                // String call_NoiChg = (String) dataList.get(i)
                // .getValue("OPTIONCALL" + ResManager.getFieldID("Option_FutureChgNOI"));
                // if (call_NoiChg != null && com.etnet.ui.formatter.Util.isDouble(call_NoiChg)) {
                // setCall_TotalNoiChg(getCall_TotalNoiChg() + Long.parseLong(call_NoiChg));
                // }
                // String put_NoiChg = (String) dataList.get(i)
                // .getValue("OPTIONPUT" + ResManager.getFieldID("Option_FutureChgNOI"));
                // if (put_NoiChg != null && com.etnet.ui.formatter.Util.isDouble(put_NoiChg)) {
                // setPut_TotalNoiChg(getPut_TotalNoiChg() + Long.parseLong(put_NoiChg));
                // }
                // System.out.println("futurePrice:"+analysisInfo.getFuturePrice());
                // System.out.println("ExpiryDay:"+analysisInfo.getExpiryDay());
                // System.out.println("isFlag:"+analysisInfo.isFlag());
                // System.out.println("isStork:"+isStork);

                if (mode == ANALYSIS1MODE || mode == ANALYSIS2MODE) {
                    info.updateValue(analysisInfo.getFuturePrice(), analysisInfo.getExpiryDay(), analysisInfo.isFlag(),
                                     isStork);
                }
            }
        }
        if (count > 0) {
            sortDataList();
        }
    }

    public void sortDataList() {
        Collections.sort(dataList, comparator);
        if (dataList != null) {
            for (int i = 0; i < dataList.size(); i++) {
                Object obj = dataList.get(i).getValue("OPTION_STRIKE");
                if (obj != null && com.etnet.ui.formatter.Util.isNumeric(obj.toString())) {
                    if (Double.parseDouble(obj.toString()) > getUnderlyingNominal()) {
                        setNominalListIndex(i);
                        break;
                    }
                }
            }
        }
    }

    public void updateTotalData(QuoteStruct struct) {
        if (realCode != null && realCode.equals(struct.getCode())) {
            Map<String, Object> map = struct.getFieldValueMap();

            if (map.containsKey(ResManager.getFieldID("Option_Vol"))) {
                setCall_Vol(0l);
                setPut_Vol(0l);
                setCall_TotalVol(0L);
                setPut_TotalVol(0L);

                if (dataList != null) {
                    for (int i = 0; i < dataList.size(); i++) {
                        OptionsInfo info = dataList.get(i);
                        String call_val = (String) dataList.get(i).getValue(
                                                                            "OPTIONCALL"
                                                                                    + ResManager
                                                                                            .getFieldID("Option_Vol"));
                        if (call_val != null && com.etnet.ui.formatter.Util.isDouble(call_val)) {
                            if (getCall_Vol() < Long.parseLong(call_val)) {
                                setCall_Vol(Long.parseLong(call_val));
                            }
                            setCall_TotalVol(getCall_TotalVol() + Long.parseLong(call_val));
                        }
                        String put_val = (String) dataList.get(i).getValue(
                                                                           "OPTIONPUT"
                                                                                   + ResManager
                                                                                           .getFieldID("Option_Vol"));
                        if (put_val != null && com.etnet.ui.formatter.Util.isDouble(put_val)) {
                            if (getPut_Vol() < Long.parseLong(put_val)) {
                                setPut_Vol(Long.parseLong(put_val));
                            }
                            setPut_TotalVol(getPut_TotalVol() + Long.parseLong(put_val));
                        }
                    }
                }
            }
            if (map.containsKey(ResManager.getFieldID("Option_FuturePrvVol"))) {
                setCall_PreVol(0l);
                setPut_PreVol(0l);
                setPut_TotalPreVol(0L);
                setCall_TotalPreVol(0L);
                if (dataList != null) {
                    for (int i = 0; i < dataList.size(); i++) {
                        OptionsInfo info = dataList.get(i);
                        String call_PreVal = (String) dataList.get(i)
                                .getValue("OPTIONCALL" + ResManager.getFieldID("Option_FuturePrvVol"));
                        if (call_PreVal != null && com.etnet.ui.formatter.Util.isDouble(call_PreVal)) {
                            if (getCall_PreVol() < Long.parseLong(call_PreVal)) {
                                setCall_PreVol(Long.parseLong(call_PreVal));
                            }
                            setCall_TotalPreVol(getCall_TotalPreVol() + Long.parseLong(call_PreVal));
                        }
                        String put_PreVal = (String) dataList.get(i)
                                .getValue("OPTIONPUT" + ResManager.getFieldID("Option_FuturePrvVol"));
                        if (put_PreVal != null && com.etnet.ui.formatter.Util.isDouble(put_PreVal)) {
                            if (getPut_PreVol() < Long.parseLong(put_PreVal)) {
                                setPut_PreVol(Long.parseLong(put_PreVal));
                            }
                            setPut_TotalPreVol(getPut_TotalPreVol() + Long.parseLong(put_PreVal));
                        }
                    }
                }
            }
            if (map.containsKey(ResManager.getFieldID("Option_FutureGOI"))) {
                setCall_GOI(0l);
                setPut_GOI(0l);
                setCall_TotalGOI(0l);
                setPut_TotalGOI(0l);

                setCall_PreGOI(0l);
                setPut_PreGOI(0l);
                setCall_TotalPreGOI(0l);
                setPut_TotalPreGOI(0l);

                if (dataList != null) {
                    for (int i = 0; i < dataList.size(); i++) {
                        OptionsInfo info = dataList.get(i);
                        String call_GOI = (String) dataList.get(i)
                                .getValue("OPTIONCALL" + ResManager.getFieldID("Option_FutureGOI"));
                        if (call_GOI != null && com.etnet.ui.formatter.Util.isDouble(call_GOI)) {
                            if (getCall_GOI() < Long.parseLong(call_GOI)) {
                                setCall_GOI(Long.parseLong(call_GOI));
                            }
                            setCall_TotalGOI(getCall_TotalGOI() + Long.parseLong(call_GOI));
                        }

                        String put_GOI = (String) dataList.get(i)
                                .getValue("OPTIONPUT" + ResManager.getFieldID("Option_FutureGOI"));
                        if (put_GOI != null && com.etnet.ui.formatter.Util.isDouble(put_GOI)) {
                            if (getPut_GOI() < Long.parseLong(put_GOI)) {
                                setPut_GOI(Long.parseLong(put_GOI));
                            }
                            setPut_TotalGOI(getPut_TotalGOI() + Long.parseLong(put_GOI));
                        }

                        Long call_PreGOI = (Long) dataList.get(i).getValue("OPTIONCALLTD_PRVGOI");
                        if (call_PreGOI != null) {
                            if (getCall_PreGOI() < call_PreGOI) {
                                setCall_PreGOI(call_PreGOI);
                            }
                            setCall_TotalPreGOI(getCall_TotalPreGOI() + call_PreGOI);
                        }
                        Long put_PreGOI = (Long) dataList.get(i).getValue("OPTIONPUTTD_PRVGOI");
                        if (put_PreGOI != null) {
                            if (getPut_PreGOI() < put_PreGOI) {
                                setPut_PreGOI(put_PreGOI);
                            }
                            setPut_TotalPreGOI(getPut_TotalPreGOI() + put_PreGOI);
                        }
                    }
                }
            }
            if (map.containsKey(ResManager.getFieldID("Option_FutureNOI"))) {
                setCall_NOI(0l);
                setPut_NOI(0l);
                setCall_TotalNOI(0l);
                setPut_TotalNOI(0l);

                setCall_PreNOI(0l);
                setPut_preNOI(0l);
                setCall_TotalPreNOI(0l);
                setPut_TotalPreNOI(0l);

                if (dataList != null) {
                    for (int i = 0; i < dataList.size(); i++) {
                        OptionsInfo info = dataList.get(i);
                        String call_NOI = (String) dataList.get(i)
                                .getValue("OPTIONCALL" + ResManager.getFieldID("Option_FutureNOI"));
                        if (call_NOI != null && com.etnet.ui.formatter.Util.isDouble(call_NOI)) {
                            if (getCall_NOI() < Long.parseLong(call_NOI)) {
                                setCall_NOI(Long.parseLong(call_NOI));
                            }
                            setCall_TotalNOI(getCall_TotalNOI() + Long.parseLong(call_NOI));
                        }
                        String put_NOI = (String) dataList.get(i)
                                .getValue("OPTIONPUT" + ResManager.getFieldID("Option_FutureNOI"));
                        if (put_NOI != null && com.etnet.ui.formatter.Util.isDouble(put_NOI)) {
                            if (getPut_NOI() < Long.parseLong(put_NOI)) {
                                setPut_NOI(Long.parseLong(put_NOI));
                            }
                            setPut_TotalNOI(getPut_TotalNOI() + Long.parseLong(put_NOI));
                        }

                        Long call_PreNOI = (Long) dataList.get(i).getValue("OPTIONCALLTD_PRVNOI");
                        if (call_PreNOI != null) {
                            if (getCall_PreNOI() < call_PreNOI) {
                                setCall_PreNOI(call_PreNOI);
                            }
                            setCall_TotalPreNOI(getCall_TotalPreNOI() + call_PreNOI);
                        }
                        Long put_PreNOI = (Long) dataList.get(i).getValue("OPTIONPUTTD_PRVNOI");
                        if (put_PreNOI != null) {
                            if (getPut_preNOI() < put_PreNOI) {
                                setPut_preNOI(put_PreNOI);
                            }
                            setPut_TotalPreNOI(getPut_TotalPreNOI() + put_PreNOI);
                        }
                    }
                }
            }
            if (map.containsKey(ResManager.getFieldID("Option_FutureChgGOI"))) {
                setCall_TotalGoiChg(0l);
                setPut_TotalGoiChg(0l);
                if (dataList != null) {
                    for (int i = 0; i < dataList.size(); i++) {
                        OptionsInfo info = dataList.get(i);
                        String call_GoiChg = (String) dataList.get(i)
                                .getValue("OPTIONCALL" + ResManager.getFieldID("Option_FutureChgGOI"));
                        if (call_GoiChg != null && com.etnet.ui.formatter.Util.isDouble(call_GoiChg)) {
                            setCall_TotalGoiChg(getCall_TotalGoiChg() + Long.parseLong(call_GoiChg));
                        }
                        String put_GoiChg = (String) dataList.get(i)
                                .getValue("OPTIONPUT" + ResManager.getFieldID("Option_FutureChgGOI"));
                        if (put_GoiChg != null && com.etnet.ui.formatter.Util.isDouble(put_GoiChg)) {
                            setPut_TotalGoiChg(getPut_TotalGoiChg() + Long.parseLong(put_GoiChg));
                        }
                    }
                }
            }
            if (map.containsKey(ResManager.getFieldID("Option_FutureChgVol"))) {
                setCall_TotalValChg(0l);
                setPut_TotalValChg(0l);

                if (dataList != null) {
                    for (int i = 0; i < dataList.size(); i++) {
                        OptionsInfo info = dataList.get(i);
                        String call_ValChg = (String) dataList.get(i)
                                .getValue("OPTIONCALL" + ResManager.getFieldID("Option_FutureChgVol"));
                        if (call_ValChg != null && com.etnet.ui.formatter.Util.isDouble(call_ValChg)) {
                            setCall_TotalValChg(getCall_TotalValChg() + Long.parseLong(call_ValChg));
                        }
                        String put_ValChg = (String) dataList.get(i)
                                .getValue("OPTIONPUT" + ResManager.getFieldID("Option_FutureChgVol"));
                        if (put_ValChg != null && com.etnet.ui.formatter.Util.isDouble(put_ValChg)) {
                            setPut_TotalValChg(getPut_TotalValChg() + Long.parseLong(put_ValChg));
                        }
                    }
                }
            }
            if (map.containsKey(ResManager.getFieldID("Option_FutureChgNOI"))) {
                setCall_TotalNoiChg(0l);
                setPut_TotalNoiChg(0l);

                if (dataList != null) {
                    for (int i = 0; i < dataList.size(); i++) {
                        OptionsInfo info = dataList.get(i);
                        String call_NoiChg = (String) dataList.get(i)
                                .getValue("OPTIONCALL" + ResManager.getFieldID("Option_FutureChgNOI"));
                        if (call_NoiChg != null && com.etnet.ui.formatter.Util.isDouble(call_NoiChg)) {
                            setCall_TotalNoiChg(getCall_TotalNoiChg() + Long.parseLong(call_NoiChg));
                        }
                        String put_NoiChg = (String) dataList.get(i)
                                .getValue("OPTIONPUT" + ResManager.getFieldID("Option_FutureChgNOI"));
                        if (put_NoiChg != null && com.etnet.ui.formatter.Util.isDouble(put_NoiChg)) {
                            setPut_TotalNoiChg(getPut_TotalNoiChg() + Long.parseLong(put_NoiChg));
                        }
                    }
                }
            }
        }

    }

    public int updateData(QuoteStruct struct) {
        int count = 0;

        String futurePriceCode = null;
        List<String> monthList = Util.getOptionMonth(this.getCode());
        if (monthList.size() > 0) {
            futurePriceCode = code + "." + monthList.get(0);
        }

        if (realCode != null && realCode.equals(struct.getCode())) {
            Map<String, Object> map = struct.getFieldValueMap();
            Set<Map.Entry<String, Object>> set = map.entrySet();
            Iterator<Map.Entry<String, Object>> it = set.iterator();
            while (it.hasNext()) {
                Map.Entry<String, Object> entry = it.next();

                String fieldID = entry.getKey();
                Object value = entry.getValue();
                if (value != null && value instanceof OptionMap) {
                    OptionMap optionMap = (OptionMap) value;
                    Map<Double, OptionStruct> valueMap = optionMap.getMap();
                    Set<Map.Entry<Double, OptionStruct>> valueSet = valueMap.entrySet();
                    Iterator<Map.Entry<Double, OptionStruct>> valueIt = valueSet.iterator();
                    while (valueIt.hasNext()) {
                        Map.Entry<Double, OptionStruct> structEntry = valueIt.next();
                        Double strike = structEntry.getKey();
                        OptionStruct optionStruct = structEntry.getValue();
                        if (strike != null) {
                            OptionsInfo info;

                            if (dataMap.containsKey(strike)) {
                                info = dataMap.get(strike);
                            } else {
                                info = new OptionsInfo();
                                info.setStrike(strike);
                                dataList.add(info);
                                dataMap.put(strike, info);
                                count++;
                            }
                            info.setValue(fieldID, optionStruct);
                        }
                    }
                } else if (value != null && value instanceof String) {
                    if (fieldID.equals(ResManager.getFieldID("expiryDate"))) {
                        com.etnet.ui.formatter.Util.formatDate(value, "MM/dd/yyyy", "dd/MM/yyyy");
                        if (value != null && !value.toString().equals("")) {
                            SimpleDateFormat df = new SimpleDateFormat("MM/dd/yyyy");
                            Calendar calendar = Calendar.getInstance();
                            int year = calendar.get(Calendar.YEAR);
                            int month = calendar.get(Calendar.MONTH);
                            int date = calendar.get(Calendar.DATE);
                            calendar.clear();
                            calendar.set(year, month, date, 0, 0, 0);
                            Date d1;
                            try {
                                d1 = df.parse(value.toString());
                                long time1 = d1.getTime();
                                analysisInfo.setExpiryDay((time1 - calendar.getTimeInMillis())
                                        / (1000 * 60 * 60 * 24.0f));
                                analysisInfo.setFlag(true);
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }
            }
        } else if (getUnderlyingCode() != null && getUnderlyingCode().equals(struct.getCode())) {
            Map<String, Object> map = struct.getFieldValueMap();
            Set<Map.Entry<String, Object>> set = map.entrySet();
            Iterator<Map.Entry<String, Object>> it = set.iterator();
            while (it.hasNext()) {
                Map.Entry<String, Object> entry = it.next();
                String fieldID = entry.getKey();
                Object value = entry.getValue();
                if (fieldID.equals(ResManager.getFieldID("nominal"))) {
                    if (value != null && com.etnet.ui.formatter.Util.isNumeric(value.toString()))
                        setUnderlyingNominal(Double.parseDouble(value.toString()));
                }
            }
            sortDataList();
        } else if (futurePriceCode != null && futurePriceCode.replace("_", "").equals(struct.getCode())) {
            Map<String, Object> map = struct.getFieldValueMap();
            Set<Map.Entry<String, Object>> set = map.entrySet();
            Iterator<Map.Entry<String, Object>> it = set.iterator();
            while (it.hasNext()) {
                Map.Entry<String, Object> entry = it.next();
                String fieldID = entry.getKey();
                Object value = entry.getValue();
                if (fieldID.equals(ResManager.getFieldID("nominal"))) {
                    if (value != null && com.etnet.ui.formatter.Util.isNumeric(value.toString())) {
                        analysisInfo.setFuturePrice(Float.parseFloat(value.toString()));
                        analysisInfo.setFlag(true);
                    }
                }
            }
        } else if (code != null && (code + "_C").equals(struct.getCode())) {
            Map<String, Object> map = struct.getFieldValueMap();
            Set<Map.Entry<String, Object>> set = map.entrySet();
            Iterator<Map.Entry<String, Object>> it = set.iterator();
            while (it.hasNext()) {
                Map.Entry<String, Object> entry = it.next();
                String fieldID = entry.getKey();
                Object value = entry.getValue();
                if (value != null && value instanceof String) {
                    if (fieldID.equals(ResManager.getFieldID("Option_TtlVol"))) {
                        totalInfo.setTtlVol_C(Long.parseLong(value.toString()));
                    } else if (fieldID.equals(ResManager.getFieldID("Option_TtlPrvVol"))) {
                        totalInfo.setTtlPrvVol_C(Long.parseLong(value.toString()));
                    } else if (fieldID.equals(ResManager.getFieldID("Option_TtlGOI"))) {
                        totalInfo.setTtlGOI_C(Long.parseLong(value.toString()));
                    } else if (fieldID.equals(ResManager.getFieldID("Option_TtlNOI"))) {
                        totalInfo.setTtlNOI_C(Long.parseLong(value.toString()));
                    } else if (fieldID.equals(ResManager.getFieldID("Option_TtlChgGOI"))) {
                        totalInfo.setTtlChgGOI_C(Long.parseLong(value.toString()));
                    } else if (fieldID.equals(ResManager.getFieldID("Option_TtlChgNOI"))) {
                        totalInfo.setTtlChgNOI_C(Long.parseLong(value.toString()));
                    }
                }
            }
        } else if (code != null && (code + "_P").equals(struct.getCode())) {
            Map<String, Object> map = struct.getFieldValueMap();
            Set<Map.Entry<String, Object>> set = map.entrySet();
            Iterator<Map.Entry<String, Object>> it = set.iterator();
            while (it.hasNext()) {
                Map.Entry<String, Object> entry = it.next();
                String fieldID = entry.getKey();
                Object value = entry.getValue();
                if (value != null && value instanceof String) {
                    if (fieldID.equals(ResManager.getFieldID("Option_TtlVol"))) {
                        totalInfo.setTtlVol_P(Long.parseLong(value.toString()));
                    } else if (fieldID.equals(ResManager.getFieldID("Option_TtlPrvVol"))) {
                        totalInfo.setTtlPrvVol_P(Long.parseLong(value.toString()));
                    } else if (fieldID.equals(ResManager.getFieldID("Option_TtlGOI"))) {
                        totalInfo.setTtlGOI_P(Long.parseLong(value.toString()));
                    } else if (fieldID.equals(ResManager.getFieldID("Option_TtlNOI"))) {
                        totalInfo.setTtlNOI_P(Long.parseLong(value.toString()));
                    } else if (fieldID.equals(ResManager.getFieldID("Option_TtlChgGOI"))) {
                        totalInfo.setTtlChgGOI_P(Long.parseLong(value.toString()));
                    } else if (fieldID.equals(ResManager.getFieldID("Option_TtlChgNOI"))) {
                        totalInfo.setTtlChgNOI_P(Long.parseLong(value.toString()));
                    }
                }
            }
        }
        return count;
    }

    private double underlyingNominal = 0;
    private int nominalListIndex = -1;

    public int getNominalListIndex() {
        return nominalListIndex;
    }

    public void setNominalListIndex(int nominalListIndex) {
        this.nominalListIndex = nominalListIndex;
    }

    public double getUnderlyingNominal() {
        return underlyingNominal;
    }

    public void setUnderlyingNominal(double underlyingNominal) {
        this.underlyingNominal = underlyingNominal;
    }

    public String getUnderlyingCode() {
        if (getCode() != null) {
            String optionCode = Util.getOptionUnderlying(getCode());
            if (optionCode != null) {
                if (optionCode.equals("")) {
                } else if (com.etnet.ui.formatter.Util.isNumeric(optionCode)) {
                    return optionCode;
                } else {
                    if (optionCode.equals("HKL") || optionCode.equals("GEM")) {
                        return "S&P." + optionCode;
                    }
                    return "HSIS." + optionCode;
                }
            }
        }
        return null;
    }

    public int getMode() {
        return mode;
    }

    public void setMode(int mode) {
        this.mode = mode;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
        if (code != null && month != null) {
            realCode = code + "." + month + "_";
        }
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
        if (code != null && month != null) {
            realCode = code + "." + month + "_";
        }
    }

    private Long call_Vol = 0l;
    private Long put_Vol = 0l;
    private Long call_PreVol = 0l;
    private Long put_PreVol = 0l;
    private Long call_GOI = 0l;
    private Long put_GOI = 0l;
    private Long call_PreGOI = 0l;
    private Long put_PreGOI = 0l;
    private Long call_NOI = 0l;
    private Long put_NOI = 0l;
    private Long call_PreNOI = 0l;
    private Long put_preNOI = 0l;

    private Long put_TotalVol = 0L;
    private Long call_TotalVol = 0L;
    private Long put_TotalPreVol = 0L;
    private Long call_TotalPreVol = 0L;
    private Long put_TotalPreGOI = 0l;
    private Long call_TotalPreGOI = 0l;
    private Long put_TotalGOI = 0l;
    private Long call_TotalGOI = 0l;
    private Long put_TotalPreNOI = 0l;
    private Long call_TotalPreNOI = 0l;
    private Long put_TotalNOI = 0l;
    private Long call_TotalNOI = 0l;

    private Long call_TotalValChg = 0l;
    private Long put_TotalValChg = 0l;
    private Long call_TotalGoiChg = 0l;
    private Long put_TotalGoiChg = 0l;
    private Long call_TotalNoiChg = 0l;
    private Long put_TotalNoiChg = 0l;

    public Long getCall_TotalValChg() {
        return call_TotalValChg;
    }

    public void setCall_TotalValChg(Long callTotalValChg) {
        call_TotalValChg = callTotalValChg;
    }

    public Long getPut_TotalValChg() {
        return put_TotalValChg;
    }

    public void setPut_TotalValChg(Long putTotalValChg) {
        put_TotalValChg = putTotalValChg;
    }

    public Long getCall_TotalGoiChg() {
        return call_TotalGoiChg;
    }

    public void setCall_TotalGoiChg(Long callTotalGoiChg) {
        call_TotalGoiChg = callTotalGoiChg;
    }

    public Long getPut_TotalGoiChg() {
        return put_TotalGoiChg;
    }

    public void setPut_TotalGoiChg(Long putTotalGoiChg) {
        put_TotalGoiChg = putTotalGoiChg;
    }

    public Long getCall_TotalNoiChg() {
        return call_TotalNoiChg;
    }

    public void setCall_TotalNoiChg(Long callTotalNoiChg) {
        call_TotalNoiChg = callTotalNoiChg;
    }

    public Long getPut_TotalNoiChg() {
        return put_TotalNoiChg;
    }

    public void setPut_TotalNoiChg(Long putTotalNoiChg) {
        put_TotalNoiChg = putTotalNoiChg;
    }

    public Long getPut_TotalPreGOI() {
        return put_TotalPreGOI;
    }

    public void setPut_TotalPreGOI(Long putTotalPreGOI) {
        put_TotalPreGOI = putTotalPreGOI;
    }

    public Long getCall_TotalPreGOI() {
        return call_TotalPreGOI;
    }

    public void setCall_TotalPreGOI(Long callTotalPreGOI) {
        call_TotalPreGOI = callTotalPreGOI;
    }

    public Long getPut_TotalGOI() {
        return put_TotalGOI;
    }

    public void setPut_TotalGOI(Long putTotalGOI) {
        put_TotalGOI = putTotalGOI;
    }

    public Long getCall_TotalGOI() {
        return call_TotalGOI;
    }

    public void setCall_TotalGOI(Long callTotalGOI) {
        call_TotalGOI = callTotalGOI;
    }

    public Long getPut_TotalPreNOI() {
        return put_TotalPreNOI;
    }

    public void setPut_TotalPreNOI(Long putTotalPreNOI) {
        put_TotalPreNOI = putTotalPreNOI;
    }

    public Long getCall_TotalPreNOI() {
        return call_TotalPreNOI;
    }

    public void setCall_TotalPreNOI(Long callTotalPreNOI) {
        call_TotalPreNOI = callTotalPreNOI;
    }

    public Long getPut_TotalNOI() {
        return put_TotalNOI;
    }

    public void setPut_TotalNOI(Long putTotalNOI) {
        put_TotalNOI = putTotalNOI;
    }

    public Long getCall_TotalNOI() {
        return call_TotalNOI;
    }

    public void setCall_TotalNOI(Long callTotalNOI) {
        call_TotalNOI = callTotalNOI;
    }

    public Long getPut_TotalPreVol() {
        return put_TotalPreVol;
    }

    public void setPut_TotalPreVol(Long putTotalPreVol) {
        put_TotalPreVol = putTotalPreVol;
    }

    public Long getCall_TotalPreVol() {
        return call_TotalPreVol;
    }

    public void setCall_TotalPreVol(Long callTotalPreVol) {
        call_TotalPreVol = callTotalPreVol;
    }

    public Long getCall_TotalVol() {
        return call_TotalVol;
    }

    public void setCall_TotalVol(Long callTotalVol) {
        call_TotalVol = callTotalVol;
    }

    public Long getPut_TotalVol() {
        return put_TotalVol;
    }

    public void setPut_TotalVol(Long putTotalVol) {
        put_TotalVol = putTotalVol;
    }

    public Long getCall_Vol() {
        return call_Vol;
    }

    public void setCall_Vol(Long callVol) {
        call_Vol = callVol;
    }

    public Long getPut_Vol() {
        return put_Vol;
    }

    public void setPut_Vol(Long putVol) {
        put_Vol = putVol;
    }

    public Long getCall_PreVol() {
        return call_PreVol;
    }

    public void setCall_PreVol(Long callPreVol) {
        call_PreVol = callPreVol;
    }

    public Long getPut_PreVol() {
        return put_PreVol;
    }

    public void setPut_PreVol(Long putPreVol) {
        put_PreVol = putPreVol;
    }

    public Long getCall_GOI() {
        return call_GOI;
    }

    public void setCall_GOI(Long callGOI) {
        call_GOI = callGOI;
    }

    public Long getPut_GOI() {
        return put_GOI;
    }

    public void setPut_GOI(Long putGOI) {
        put_GOI = putGOI;
    }

    public Long getCall_PreGOI() {
        return call_PreGOI;
    }

    public void setCall_PreGOI(Long callPreGOI) {
        call_PreGOI = callPreGOI;
    }

    public Long getPut_PreGOI() {
        return put_PreGOI;
    }

    public void setPut_PreGOI(Long putPreGOI) {
        put_PreGOI = putPreGOI;
    }

    public Long getCall_NOI() {
        return call_NOI;
    }

    public void setCall_NOI(Long callNOI) {
        call_NOI = callNOI;
    }

    public Long getPut_NOI() {
        return put_NOI;
    }

    public void setPut_NOI(Long putNOI) {
        put_NOI = putNOI;
    }

    public Long getCall_PreNOI() {
        return call_PreNOI;
    }

    public void setCall_PreNOI(Long callPreNOI) {
        call_PreNOI = callPreNOI;
    }

    public Long getPut_preNOI() {
        return put_preNOI;
    }

    public void setPut_preNOI(Long putPreNOI) {
        put_preNOI = putPreNOI;
    }

}
