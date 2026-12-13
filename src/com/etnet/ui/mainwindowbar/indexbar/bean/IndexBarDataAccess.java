package com.etnet.ui.mainwindowbar.indexbar.bean;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.etnet.client.IQClient;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.mainwindowbar.indexbar.childPanel.MarketTurnoverPanel;

public class IndexBarDataAccess {

    private Map<String, IndexInfo> dataMap = new HashMap<String, IndexInfo>();

    public IndexInfo getData(String code) {
        return dataMap.get(code);
    }

    boolean requestHsiDataDone = false;

    String hsiCode = StaticConst.HSICODE;
    String localIndexCode;
    String futureIndexCode;
    String futureUnderlyingCode;
    String localOrFutureIndexCode;
    String aoiCode = StaticConst.AOICODE;
    List<String> globalIndexCodeList;
    String mainCode = StaticConst.MAINCODE;

    static List<String> hsiFields = new ArrayList<String>();
    static List<String> localIndexFields = new ArrayList<String>();
    static List<String> futureIndexFields = new ArrayList<String>();
    static List<String> futureUnderlyingFields = new ArrayList<String>();
    static List<String> localOrFutureIndexFields = new ArrayList<String>();
    static List<String> aoiFields = new ArrayList<String>();
    static List<String> mainFields = new ArrayList<String>();
    static List<String> globalIndexFields = new ArrayList<String>();
    static {
        hsiFields.add(StaticConst.FIELDID_NOMINAL);
        hsiFields.add(StaticConst.FIELDID_CHANGE);
        hsiFields.add(StaticConst.FIELDID_PERCHANGE);

        localIndexFields.add(StaticConst.FIELDID_NOMINAL);
        localIndexFields.add(StaticConst.FIELDID_CHANGE);
        localIndexFields.add(StaticConst.FIELDID_PERCHANGE);

        futureIndexFields.add(StaticConst.FIELDID_NOMINAL);
        futureIndexFields.add(StaticConst.FIELDID_CHANGE);
        futureIndexFields.add(StaticConst.FIELDID_PERCHANGE);
        futureIndexFields.add(StaticConst.FIELDID_VOLUME);

        futureUnderlyingFields.add(StaticConst.FIELDID_NOMINAL);
        futureUnderlyingFields.add(StaticConst.FIELDID_CLOSE); // Added by Rocky for calculation of Premium before 9:20
        // AM

        localOrFutureIndexFields.add(StaticConst.FIELDID_NOMINAL);
        localOrFutureIndexFields.add(StaticConst.FIELDID_CHANGE);
        localOrFutureIndexFields.add(StaticConst.FIELDID_PERCHANGE);

        aoiFields.add(StaticConst.FIELDID_TURNOVER);
        aoiFields.add(StaticConst.FIELDID_PRICEUPDOWN);
        aoiFields.add(StaticConst.FIELDID_UNDERLYINGCBBCTURNOVER);
        aoiFields.add(StaticConst.FIELDID_UNDERLYINGWARTURNOVER);

        mainFields.add(StaticConst.FIELDID_SHORTSELL);
        mainFields.add(StaticConst.FIELDID_SHORTSELLPERCEN);
        //        mainFields.add(StaticConst.FIELDID_SHORTSELLDATE);

        globalIndexFields.add(StaticConst.FIELDID_NOMINAL);
        globalIndexFields.add(StaticConst.FIELDID_CHANGE);
    }

    Screen fixedDataScreen;
    Screen localIndexDataScreen;
    Screen futureIndexDataScreen;
    Screen localOrFutureIndexDataScreen;

    boolean requestFixedDataDone = false;

    public void requestFixedData() {
        if (!requestFixedDataDone) {
            if (hsiCode != null) {
                putDataIntoMap(hsiCode);
                fixedDataScreen.getCommandController().subscribeCode(hsiCode, hsiFields, fixedDataScreen);
            }
            if (aoiCode != null) {
                putDataIntoMap(aoiCode);
                fixedDataScreen.getCommandController().subscribeCode(aoiCode, aoiFields, fixedDataScreen);
            }
            if (mainCode != null) {
                putDataIntoMap(mainCode);
                fixedDataScreen.getCommandController().subscribeCode(mainCode, mainFields, fixedDataScreen);
            }
            if (globalIndexCodeList != null) {
                for (int i = 0; i < globalIndexCodeList.size(); i++) {
                    putDataIntoMap(globalIndexCodeList.get(i));
                }
                fixedDataScreen.getCommandController().subscribeCode(globalIndexCodeList, globalIndexFields,
                                                                     fixedDataScreen);
            }
            requestFixedDataDone = true;
        }
    }

    public void unRequestFixedData() {
        if (requestFixedDataDone) {
            if (hsiCode != null) {
                fixedDataScreen.getCommandController().unSubscribeCode(hsiCode, hsiFields, fixedDataScreen);
            }
            if (aoiCode != null) {
                fixedDataScreen.getCommandController().unSubscribeCode(aoiCode, aoiFields, fixedDataScreen);
            }
            if (mainCode != null) {
                fixedDataScreen.getCommandController().unSubscribeCode(mainCode, mainFields, fixedDataScreen);
            }
            if (globalIndexCodeList != null) {
                fixedDataScreen.getCommandController().unSubscribeCode(globalIndexCodeList, globalIndexFields,
                                                                       fixedDataScreen);
            }
            requestFixedDataDone = false;
        }
    }

    public void putDataIntoMap(String code) {
        synchronized (dataMap) {
            if (!dataMap.containsKey(code)) {
                IndexInfo info = new IndexInfo();
                if (isFutureCode(code)) {
                    info = new FutureIndexInfo();
                }
                info.setCode(code);
                dataMap.put(code, info);
            }
        }
    }

    public void putDataIntoMap(String code, IndexInfo info) {
        synchronized (dataMap) {
            if (!dataMap.containsKey(code)) {
                info.setCode(code);
                dataMap.put(code, info);
            }
        }
    }

    boolean requestLocalIndexDataDone = false;

    public void requestLocalIndexData() {
        if (!requestLocalIndexDataDone && localIndexCode != null) {
            putDataIntoMap(localIndexCode);
            localIndexDataScreen.getCommandController().subscribeCode(localIndexCode, localIndexFields,
                                                                      localIndexDataScreen);
            requestLocalIndexDataDone = true;
        }
    }

    public void unRequestLocalIndexData() {
        if (requestLocalIndexDataDone) {
            if (localIndexCode != null) {
                localIndexDataScreen.getCommandController().unSubscribeCode(localIndexCode, localIndexFields,
                                                                            localIndexDataScreen);
            }
            requestLocalIndexDataDone = false;
        }
    }

    boolean requestFutureIndexDataDone = false;

    public void requestFutureIndexData() {
        if (!requestFutureIndexDataDone && futureIndexCode != null && !futureIndexCode.equals("")
                && futureIndexDataScreen != null) {
            putDataIntoMap(futureIndexCode, new FutureIndexInfo());
            putDataIntoMap(futureUnderlyingCode);

            futureIndexDataScreen.getCommandController().subscribeCode(futureIndexCode, futureIndexFields,
                                                                       futureIndexDataScreen);
            if (oldFutureUnderlyingCode != null) {
                futureIndexDataScreen.getCommandController().subscribeCode(futureUnderlyingCode,
                                                                           futureUnderlyingFields,
                                                                           futureIndexDataScreen);
            }
            requestFutureIndexDataDone = true;
        }
    }

    public void unRequestFutureIndexData() {
        if (requestFutureIndexDataDone && futureIndexDataScreen != null) {
            if (futureIndexCode != null) {
                futureIndexDataScreen.getCommandController().unSubscribeCode(futureIndexCode, futureIndexFields,
                                                                             futureIndexDataScreen);
                if (oldFutureUnderlyingCode != null) {
                    futureIndexDataScreen.getCommandController().unSubscribeCode(oldFutureUnderlyingCode,
                                                                                 futureUnderlyingFields,
                                                                                 futureIndexDataScreen);
                }
            }
            requestFutureIndexDataDone = false;
        }
    }

    boolean requestLocalOrFutureIndexDone = false;

    public void requestLocalOrFutureIndexData() {
        if (!requestLocalOrFutureIndexDone && localOrFutureIndexCode != null) {
            putDataIntoMap(localOrFutureIndexCode);
            localOrFutureIndexDataScreen.getCommandController().subscribeCode(localOrFutureIndexCode,
                                                                              localOrFutureIndexFields,
                                                                              localOrFutureIndexDataScreen);
            requestLocalOrFutureIndexDone = true;
        }
    }

    public void unRequestLocalOrFutureIndexData() {
        if (requestLocalOrFutureIndexDone) {
            if (localOrFutureIndexCode != null) {
                localOrFutureIndexDataScreen.getCommandController().unSubscribeCode(localOrFutureIndexCode,
                                                                                    localOrFutureIndexFields,
                                                                                    localOrFutureIndexDataScreen);
            }
            requestLocalOrFutureIndexDone = false;
        }
    }

    public void closeConnection() {
        unRequestFixedData();
        unRequestLocalIndexData();
        unRequestFutureIndexData();
        unRequestLocalOrFutureIndexData();
        clear();
    }

    public void updateData(QuoteQueue queue) {
        for (int i = 0; i < queue.size(); i++) {
            QuoteStruct struct = queue.getStruct(i);
            updateData(struct);
        }
    }

    public void updateData(QuoteStruct struct) {
        synchronized (dataMap) {
            String code = struct.getCode();
            if (dataMap.containsKey(code)) {
                IndexInfo info = dataMap.get(code);

                info.clearChangedField();
                Map<String, Object> map = struct.getFieldValueMap();
                Set<Map.Entry<String, Object>> set = map.entrySet();
                Iterator<Map.Entry<String, Object>> it = set.iterator();
                while (it.hasNext()) {
                    Map.Entry<String, Object> entry = it.next();
                    String fieldID = entry.getKey();
                    Object value = entry.getValue();
                    if (value != null) {
                        info.setValue(fieldID, value);
                    }
                }
            }
        }
    }

    public void clear() {
        synchronized (dataMap) {
            dataMap.clear();
        }
    }

    public String getLocalIndexCode() {
        return localIndexCode;
    }

    public void setLocalIndexCode(String localIndexCode) {
        if (localIndexCode != null) {
            unRequestLocalIndexData();
        }
        this.localIndexCode = localIndexCode;
        requestLocalIndexData();
    }

    public String getFutureIndexCode() {
        return futureIndexCode;
    }

    public void setFutureIndexCode(String futureIndexCode) {
        if (futureIndexCode != null) {
            unRequestFutureIndexData();
        }
        this.futureIndexCode = futureIndexCode;
        requestFutureIndexData();
    }

    public List<String> getGlobalIndexCodeList() {
        return globalIndexCodeList;
    }

    public void setGlobalIndexCodeList(List<String> globalIndexCodeList) {
        this.globalIndexCodeList = globalIndexCodeList;
    }

    public String getLocalOrFutureIndexCode() {
        return localOrFutureIndexCode;
    }

    public void setLocalOrFutureIndexCode(String localOrFutureIndexCode) {
        if (localOrFutureIndexCode != null) {
            unRequestLocalOrFutureIndexData();
        }
        this.localOrFutureIndexCode = localOrFutureIndexCode;
        requestLocalOrFutureIndexData();
    }

    public Screen getFixedDataScreen() {
        return fixedDataScreen;
    }

    public void setFixedDataScreen(Screen fixedDataScreen) {
        this.fixedDataScreen = fixedDataScreen;
    }

    public Screen getFutureIndexDataScreen() {
        return futureIndexDataScreen;
    }

    public void setFutureIndexDataScreen(Screen futureIndexDataScreen) {
        this.futureIndexDataScreen = futureIndexDataScreen;
    }

    public Screen getLocalIndexDataScreen() {
        return localIndexDataScreen;
    }

    public void setLocalIndexDataScreen(Screen localIndexDataScreen) {
        this.localIndexDataScreen = localIndexDataScreen;
    }

    public Screen getLocalOrFutureIndexDataScreen() {
        return localOrFutureIndexDataScreen;
    }

    public void setLocalOrFutureIndexDataScreen(Screen localOrFutureIndexDataScreen) {
        this.localOrFutureIndexDataScreen = localOrFutureIndexDataScreen;
    }

    public String getHsiCode() {
        return hsiCode;
    }

    public String getAoiCode() {
        return aoiCode;
    }

    public String getMainCode() {
        return mainCode;
    }

    public String getFutureUnderlyingCode() {
        return futureUnderlyingCode;
    }

    String oldFutureUnderlyingCode;

    public void setFutureUnderlyingCode(String futureUnderlyingCode) {
        if (oldFutureUnderlyingCode == null) {
            oldFutureUnderlyingCode = futureUnderlyingCode;
        } else {
            oldFutureUnderlyingCode = this.futureUnderlyingCode;
        }
        this.futureUnderlyingCode = futureUnderlyingCode;
    }

    public boolean isFutureCode(String code) {
        if (futureCodeList == null) {
            return false;
        }
        for (String combCode : futureCodeList) {
            if (combCode.contains(code)) {
                return true;
            }
        }
        return false;
    }

    private List<String> futureCodeList;

    public void setFutureCodeList(List<String> futureCodeList) {
        this.futureCodeList = futureCodeList;
    }

    private MarketTurnoverPanel shortSellMTPanel;

    public void setShortSellMarkPanel(MarketTurnoverPanel shortSellMTPanel) {
        this.shortSellMTPanel = shortSellMTPanel;
    }

    public int needHalfDayFlag(Object value) {
        int retType = 0;

        try {
            String valueStr = value.toString();
            if (valueStr.length() > 11) {
                SimpleDateFormat shortSellDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                Date shortSellDate = shortSellDateFormat.parse(valueStr);

                SimpleDateFormat tradingDayFormat = new SimpleDateFormat("yyyyMMdd");
                Date tradingDate = tradingDayFormat.parse(StaticDataController.getToday_HK());

                if (shortSellDate.before(tradingDate)) {
                    retType = 1;
                } else {
                    Calendar shortSellCal = Calendar.getInstance(IQClient.timeZone_GMT8);
                    shortSellCal.setTime(shortSellDate);

                    if (shortSellCal.get(GregorianCalendar.HOUR_OF_DAY) < 15) {
                        retType = 2;
                    } else {
                        retType = 3;
                    }
                }
            }
        } catch (ParseException e) {
            return retType;
        }
        return retType;
    }
}
