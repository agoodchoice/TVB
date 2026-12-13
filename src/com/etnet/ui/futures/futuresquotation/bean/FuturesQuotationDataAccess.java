package com.etnet.ui.futures.futuresquotation.bean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.etnet.client.StaticConst;
import com.etnet.commandcontroller.AlertCommand;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.futures.futuresquotation.FuturesQuotationScreen;
import com.etnet.ui.limitalarm.setup.bean.LimitAlarmConfig;
import com.etnet.ui.translog.Util;

public class FuturesQuotationDataAccess {
    public static boolean DEBUGMODE = false; // stephen debug, orig: false
    List<QuotationInfo> dataList = new ArrayList<QuotationInfo>();
    HashMap<String, QuotationInfo> dataMap = new HashMap<String, QuotationInfo>();
    protected List<String> monthCodeList;
    QuotationInfo underlyingInfo = new QuotationInfo();
    protected String currentMonth;
    protected String nextMonth;

    public final static String SEPARTOR = "-";

    public FuturesQuotationScreen screen;

    // private static Map<String, String> indexMap = new HashMap<String, String>();
    // static {
    // indexMap.clear();
    // indexMap.put("GLD", ResManager.getText("FuturesScreen.index.GLD"));
    // indexMap.put("HHI", ResManager.getText("FuturesScreen.index.HHI"));
    // indexMap.put("HSI", ResManager.getText("FuturesScreen.index.HSI"));
    // indexMap.put("MCH", ResManager.getText("FuturesScreen.index.MCH"));
    // indexMap.put("MHI", ResManager.getText("FuturesScreen.index.MHI"));
    // }

    // Edited By Kenneth, For AHFT v6.9
    private boolean isShowAHFT = false;

    // public QuotationInfo getDataForRef(String infoCode) {
    // try {
    // if (infoCode == null) {
    // return null;
    // }
    // String underlyingCode = infoCode.substring(0, infoCode.indexOf("."));
    // String monthCode = infoCode.substring(infoCode.indexOf("."));
    // String refCode = Util.getAHFTKeyByValue(underlyingCode);
    // refCode = refCode + monthCode;
    // return dataMapForRef.get(refCode);
    // } catch (Exception e) {
    // return null;
    // }
    //
    // }

    public void setShowAHFT(boolean showAHFT) {
        // listForRef.clear();
        this.isShowAHFT = showAHFT;
    }

    public boolean getShowAHFT() {
        // //System.err.println("FturQuoDataAccess:  Stephen: test pt 222*******");
        // //System.err.println("isShowAHFT in DataAccess="+this.isShowAHFT);
        return this.isShowAHFT;
    }

    // boolean listForRefSubscribed = false;

    // protected List<String> listForRef = new ArrayList<String>();
    // protected HashMap<String, QuotationInfo> dataMapForRef = new HashMap<String, QuotationInfo>();

    // static List<String> fieldsForRef;
    // static {
    // fieldsForRef = new ArrayList<String>(2);
    // fieldsForRef.add(ResManager.getFieldID("nominal"));
    // fieldsForRef.add(ResManager.getFieldID("FutureLastIndicator"));
    //
    // }

    // End Edited

    public static String getIndexNameByCode(String str) {
        if (str != null) {
            if (str.equals("GLD")) {
                return ResManager.getText("FuturesScreen.index.GLD");
            } else if (str.equals("HHI")) {
                return ResManager.getText("FuturesScreen.index.HHI");
            } else if (str.equals("HSI")) {
                return ResManager.getText("FuturesScreen.index.HSI");
            } else if (str.equals("MCH")) {
                return ResManager.getText("FuturesScreen.index.MCH");
            } else if (str.equals("MHI")) {
                return ResManager.getText("FuturesScreen.index.MHI");
            } else if (str.equals("VHS")) {
                return ResManager.getText("FuturesScreen.index.VHS");
            } else if (str.equals("CUS")) {
                return ResManager.getText("FuturesScreen.index.CUS");
            }
        }
        return "";
    }

    public static String getIndexNameByCode(String str, int lang) {
        if (str != null) {
            if (str.equals("GLD")) {
                return ResManager.getText("FuturesScreen.index.GLD", lang);
            } else if (str.equals("HHI")) {
                return ResManager.getText("FuturesScreen.index.HHI", lang);
            } else if (str.equals("HSI")) {
                return ResManager.getText("FuturesScreen.index.HSI", lang);
            } else if (str.equals("MCH")) {
                return ResManager.getText("FuturesScreen.index.MCH", lang);
            } else if (str.equals("MHI")) {
                return ResManager.getText("FuturesScreen.index.MHI", lang);
            } else if (str.equals("VHS")) {
                return ResManager.getText("FuturesScreen.index.VHS", lang);
            } else if (str.equals("CUS")) {
                return ResManager.getText("FuturesScreen.index.CUS", lang);
            }
        }
        return "";
    }

    protected List<String> monthList;

    public void printList(String ListName, List listObj) {
        if (listObj != null) {
            for (int i = 0; i < listObj.size(); i++) {
                System.out.println(ListName + "[" + i + "]: " + listObj.get(i).toString());
            }
        } else {
            System.out.println(ListName + " is null!!");
        }

    }

    public void setMonthList(List<String> monthList) {
        // This purpose of this function is put the monthList to the dataAccess
        // For Future subscrible the info
        monthCodeList = new ArrayList<String>(monthList.size());
        // For T Session,
        // For example, the underlyingInfo.getName is "HHI", "GLD"...
        // For T+1 Session,
        // The underlyingInfo.getName() is "HS1", "HH1"...
        // Exampl of MonthList:
        // monthList[0]: 201207
        // monthList[1]: 201208
        // monthList[2]: 201209
        // monthList[3]: 201212

        Collections.sort(monthList);
        this.monthList = monthList;
        if (underlyingInfo.getName() != null && !underlyingInfo.getName().equals("")) {
            for (int i = 0; i < monthList.size(); i++) {
                String code = underlyingInfo.getName() + "." + monthList.get(i);
                QuotationInfo info = new QuotationInfo();
                info.setCode(code);
                info.setName(Util.getMonthAbbWithYear(monthList.get(i)));
                monthCodeList.add(code);
                dataMap.put(code, info);
                dataList.add(info);
            }
            if (getShowAHFT()) {
                // listForRef = new ArrayList<String>(monthList.size());
                // tempString is used to remember the underlying code of T+1 session,
                // for example, if underlyInfo.getName() == "HS1", then tempString is "HSI"
                String tempString = Util.getAHFTKeyByValue(underlyingInfo.getName());
                // for (int i = 0; i < monthList.size(); i++) {
                // String codeForRef = Util.getAHFTKeyByValue(underlyingInfo.getName());
                // tempString = codeForRef;
                // if ((codeForRef == null) || (codeForRef.trim().equals(""))) {
                // listForRef.clear();
                // dataMapForRef.clear();
                // break;
                // }
                // String code = codeForRef + "." + monthList.get(i);
                // QuotationInfo info = new QuotationInfo();
                // info.setCode(code);
                // listForRef.add(code);
                // dataMapForRef.put(code, info);
                // }
                setUnderlyingCode(tempString);
            }
        }
    }

    public String getNextMonth() {
        return nextMonth;
    }

    public void setUnderlyingCode(String underlyingCode) {
        underlyingInfo = new QuotationInfo();
        if (underlyingCode != null) {
            String realCode = Util.getFutureUnderlying(underlyingCode);
            underlyingInfo.setName(underlyingCode);

            if (realCode != null) {
                if (com.etnet.ui.formatter.Util.isNumeric(realCode)) {
                    underlyingInfo.setCode(realCode);
                    underlyingInfo.setRealCode(realCode);
                } else if (realCode.equals("")) {
                    underlyingInfo.setCode(null);
                } else {
                    if (realCode.equals("HKL") || realCode.equals("GEM")) {
                        underlyingInfo.setCode("S&P." + realCode);
                    } else {
                        underlyingInfo.setCode("HSIS." + realCode);
                    }
                    underlyingInfo.setRealCode(realCode);
                }
            }
        }
    }

    

    public void clearData() {
        dataMap.clear();
        dataList.clear();

        noOfTransactionCount = null;
        volumeCount = null;
        GoiCount = null;
        GoiChangeCount = null;
        NoiCount = null;
        NoiChangeCount = null;
        volumePreCount = null;
        volumeChgCount = null;
    }

    static List<String> fieldIdsA;
    static List<String> fieldIdsB;
    static List<String> AHFTfieldIdsB;
    static List<String> underLyingFieldIdsA;
    static List<String> underLyingFieldIdsB;
    static String easFieldId;
    static HashMap<String, Integer> fieldIdsAMap;
    static HashMap<String, Integer> fieldIdsBMap;
    static {
        fieldIdsA = new ArrayList<String>();
        fieldIdsB = new ArrayList<String>();
        AHFTfieldIdsB = new ArrayList<String>();
        underLyingFieldIdsA = new ArrayList<String>();
        underLyingFieldIdsB = new ArrayList<String>();

        fieldIdsA.add(ResManager.getFieldID("FutureSingleQty"));
        fieldIdsA.add(ResManager.getFieldID("ask"));
        fieldIdsA.add(ResManager.getFieldID("bid"));
        fieldIdsA.add(ResManager.getFieldID("nominal"));
        fieldIdsA.add(ResManager.getFieldID("FutureLastQty"));
        fieldIdsA.add(ResManager.getFieldID("change"));
        fieldIdsA.add(ResManager.getFieldID("perChange"));
        fieldIdsA.add(ResManager.getFieldID("Premium"));
        fieldIdsA.add(StaticConst.FIELDID_VOLUME);
        fieldIdsA.add(ResManager.getFieldID("noOfTransaction"));
        fieldIdsA.add(ResManager.getFieldID("FutureLastIndicator"));
        fieldIdsA.add(StaticConst.FIELDID_TURNOVER);
        // add in version7.8
        fieldIdsA.add(ResManager.getFieldID("D_VcmTrigger"));
        fieldIdsA.add(ResManager.getFieldID("S_VCMIndicator"));

        fieldIdsB.add(ResManager.getFieldID("close"));
        fieldIdsB.add(ResManager.getFieldID("open"));
        fieldIdsB.add(ResManager.getFieldID("high"));
        fieldIdsB.add(ResManager.getFieldID("low"));
        fieldIdsB.add(ResManager.getFieldID("FuturePrvVol"));
        fieldIdsB.add(ResManager.getFieldID("FutureChgVol"));
        fieldIdsB.add(ResManager.getFieldID("FutureGOI"));
        fieldIdsB.add(ResManager.getFieldID("FutureChgGOI"));
        fieldIdsB.add(ResManager.getFieldID("FutureNOI"));
        fieldIdsB.add(ResManager.getFieldID("FutureChgNOI"));

        fieldIdsB.add(ResManager.getFieldID("SLHigh"));
        fieldIdsB.add(ResManager.getFieldID("SLLow"));
        fieldIdsB.add(ResManager.getFieldID("expiryDate"));

        // Edited By Kenneth, For AHFT v6.9
        AHFTfieldIdsB.add(ResManager.getFieldID("open"));
        AHFTfieldIdsB.add(ResManager.getFieldID("high"));
        AHFTfieldIdsB.add(ResManager.getFieldID("low"));
        // End Edited

        underLyingFieldIdsA.add(ResManager.getFieldID("ask"));
        underLyingFieldIdsA.add(ResManager.getFieldID("bid"));
        underLyingFieldIdsA.add(StaticConst.FIELDID_VOLUME);
        underLyingFieldIdsA.add(ResManager.getFieldID("noOfTransaction"));

        underLyingFieldIdsA.add(ResManager.getFieldID("nominal"));
        underLyingFieldIdsA.add(ResManager.getFieldID("change"));
        underLyingFieldIdsA.add(ResManager.getFieldID("perChange"));
        underLyingFieldIdsA.add(StaticConst.FIELDID_TURNOVER);

        underLyingFieldIdsB.add(ResManager.getFieldID("close"));
        underLyingFieldIdsB.add(ResManager.getFieldID("open"));
        underLyingFieldIdsB.add(ResManager.getFieldID("high"));
        underLyingFieldIdsB.add(ResManager.getFieldID("low"));

        easFieldId = ResManager.getFieldID("FutureEAS");
        fieldIdsAMap = new HashMap();
        fieldIdsBMap = new HashMap();
        for (int i = 0; i < fieldIdsA.size(); i++)
            fieldIdsAMap.put(fieldIdsA.get(i), i);
        for (int i = 0; i < fieldIdsB.size(); i++)
            fieldIdsBMap.put(fieldIdsB.get(i), i);
    }

    public FuturesQuotationDataAccess() {
    }

    public void requestData(Screen screen) {
        requestTableAData(screen);
        requestTableBData(screen);
        // //System.err.println("Stephen: test pt *******");
        // if (this.getShowAHFT())
        // requestRefData(screen);

        // //System.err.println("Stephen: test pt 3333*******");
    }

    boolean tableADataSubscribed = false;

    // public void requestRefData(Screen screen) {
    // if (listForRef != null && listForRef.size() > 0) {
    // screen.getCommandController().subscribeCode(new ArrayList(listForRef), new ArrayList(fieldsForRef), screen);
    // listForRefSubscribed = true;
    //
    // if (DEBUGMODE) {
    // System.out.println("Ref subscribe");
    // System.out.println("Ref monthCodeList:" + listForRef + " fieldIdsRef:" + fieldsForRef);
    // System.out.println("Ref subscribe");
    // System.out.println("Ref MonthCodeList.get(0)" + listForRef.get(0));
    // }
    // }
    // }

    // public void closeRefDataRequest(Screen screen) {
    // if (listForRefSubscribed && listForRef != null && listForRef.size() > 0) {
    // try {
    // screen.getCommandController().unSubscribeCode(listForRef, fieldsForRef, screen);
    // listForRefSubscribed = false;
    //
    // if (DEBUGMODE) {
    // System.out.println("Ref unSubscribe");
    // System.out.println("Ref MonthCodeList:" + listForRef + " fieldIdsRef:" + fieldsForRef);
    // System.out.println("Ref unSubscribe");
    // System.out.println("Ref MonthCodeList.get(0)" + listForRef.get(0));
    // }
    // } catch (Exception e) {
    // // System.err.println("closeRefDataRequest Exception (listForRef==null)?" + (listForRef == null));
    // // System.err.println("closeRefDataRequest Exception (fieldsForRef==null)?" + (fieldsForRef == null));
    // // System.err.println("closeRefDataRequest Exception screen: " + (screen == null));
    // }
    //
    // }
    //
    // }

    public void requestTableAData(Screen screen) {
        if (monthCodeList != null && monthCodeList.size() > 0) {
            screen.getCommandController().subscribeCode(new ArrayList(monthCodeList), new ArrayList(fieldIdsA), screen);
            tableADataSubscribed = true;
            if (DEBUGMODE) {
                System.out.println("subscribe");
                System.out.println("monthCodeList:" + monthCodeList + " fieldIdsA:" + fieldIdsA);
            }
        }
        if (underlyingInfo.getCode() != null) {
            screen.getCommandController().subscribeCode(underlyingInfo.getCode(), new ArrayList(underLyingFieldIdsA),
                                                        screen);
            if (DEBUGMODE) {
                System.out.println("subscribe");
                System.out.println("underlyingInfo.getCode():" + underlyingInfo.getCode() + " underLyingFieldIdsA:"
                        + underLyingFieldIdsA);
            }
            underlyingDataASubscribed = true;
        }
    }

    boolean tableBDataSubscribed = false;
    boolean underlyingDataASubscribed = false;
    boolean underlyingDataBSubscribed = false;

    public void requestTableBData(Screen screen) {
        if (monthCodeList != null && monthCodeList.size() > 0) {
            // if (getShowAHFT()) {
            // screen.getCommandController().subscribeCode(new ArrayList(monthCodeList), new ArrayList(AHFTfieldIdsB),
            // screen);
            // } else {
            screen.getCommandController().subscribeCode(new ArrayList(monthCodeList), new ArrayList(fieldIdsB), screen);
            // }

            screen.getCommandController().subscribeCode(monthCodeList.get(0), easFieldId, screen);
            tableBDataSubscribed = true;
            if (DEBUGMODE) {
                System.out.println("subscribe");
                System.out.println("monthCodeList:" + monthCodeList + " fieldIdsB:" + fieldIdsB);
                System.out.println("subscribe");
                System.out.println("monthCodeList.get(0)" + monthCodeList.get(0) + " easFieldId:" + easFieldId);
            }
        }
        if (underlyingInfo.getCode() != null) {
            screen.getCommandController().subscribeCode(underlyingInfo.getCode(), new ArrayList(underLyingFieldIdsB),
                                                        screen);
            if (DEBUGMODE) {
                System.out.println("subscribe");
                System.out.println("underlyingInfo.getCode():" + underlyingInfo.getCode() + " underLyingFieldIdsB:"
                        + underLyingFieldIdsB);
            }
            underlyingDataBSubscribed = true;
        }
    }

    public LimitAlarmConfig.CodeConfig getCodeConfig(String code) {
        if (codeConfigList == null) {
            codeConfigList = AlertCommand.getAlarmCodeConfig();
        }
        if (codeConfigList != null) {
            for (LimitAlarmConfig.CodeConfig codeConfig : codeConfigList) {
                if (code.equals(codeConfig.getCode())) {
                    return cloneSetupInfo(codeConfig);
                }
            }
        }
        return null;
    }

    List<LimitAlarmConfig.CodeConfig> codeConfigList = null;

    public void refreshCodeConfigData() {
        codeConfigList = AlertCommand.getAlarmCodeConfig();
    }

    private LimitAlarmConfig.CodeConfig cloneSetupInfo(LimitAlarmConfig.CodeConfig setupInfo) {
        LimitAlarmConfig.CodeConfig result = new LimitAlarmConfig.CodeConfig();
        result.setOrder(setupInfo.getOrder());
        result.setCode(setupInfo.getCode());
        result.setBid(setupInfo.getBid());
        result.setAsk(setupInfo.getAsk());
        result.setChange(setupInfo.getChange());
        result.setPercentChange(setupInfo.getPercentChange());
        result.setVolume(setupInfo.getVolume());
        result.setTurnover(setupInfo.getTurnover());
        result.setQuantityLast(setupInfo.getQuantityLast());
        result.setChange2CallPrice(setupInfo.getChange2CallPrice());
        result.setMaxLast(setupInfo.getMaxLast());
        result.setMinLast(setupInfo.getMinLast());
        return result;
    }

    public void closeDataRequest(Screen screen) {
        clearData();
        // closeRefDataRequest(screen);
        if (tableADataSubscribed && monthCodeList != null && monthCodeList.size() > 0) {
            screen.getCommandController().unSubscribeCode(monthCodeList, fieldIdsA, screen);
            if (DEBUGMODE) {
                System.out.println("unsubscribe");
                System.out.println("monthCodeList:" + monthCodeList + " fieldIdsA:" + fieldIdsA);
            }
            tableADataSubscribed = false;
        }
        if (underlyingDataASubscribed && underlyingInfo.getCode() != null) {
            screen.getCommandController().unSubscribeCode(underlyingInfo.getCode(), underLyingFieldIdsA, screen);
            underlyingDataASubscribed = false;
            if (DEBUGMODE) {
                System.out.println("unsubscribe");
                System.out.println("underlyingInfo.getCode():" + underlyingInfo.getCode() + " underLyingFieldIdsA:"
                        + underLyingFieldIdsA);
            }
        }
        if (tableBDataSubscribed && monthCodeList != null && monthCodeList.size() > 0) {
            screen.getCommandController().unSubscribeCode(monthCodeList, fieldIdsB, screen);
            if (DEBUGMODE) {
                System.out.println("unsubscribe");
                System.out.println("monthCodeList:" + monthCodeList + " fieldIdsB:" + fieldIdsB);
            }
            tableBDataSubscribed = false;
            List<String> fieldIdTempList = new ArrayList<String>(1);
            fieldIdTempList.add(easFieldId);
            screen.getCommandController().unSubscribeCode(monthCodeList.get(0), fieldIdTempList, screen);
            if (DEBUGMODE) {
                System.out.println("unsubscribe");
                System.out.println("monthCodeList.get(0)" + monthCodeList.get(0) + " easFieldId:" + easFieldId);
            }
        }
        if (underlyingDataBSubscribed && underlyingInfo.getCode() != null) {
            screen.getCommandController().unSubscribeCode(underlyingInfo.getCode(), underLyingFieldIdsB, screen);
            if (DEBUGMODE) {
                System.out.println("unsubscribe");
                System.out.println("underlyingInfo.getCode():" + underlyingInfo.getCode() + "underLyingFieldIdsB:"
                        + underLyingFieldIdsB);
            }
            underlyingDataBSubscribed = false;
        }
    }

    public QuotationInfo getData(int row) {
        if (dataList != null && row < dataList.size())
            return dataList.get(row);
        return null;
    }

    public List getDataList() {
        return dataList;
    }

    public void updateData(QuoteQueue queue) {
        for (int i = 0; i < queue.size(); i++) {
            QuoteStruct struct = queue.getStruct(i);
            updateData(struct);
        }
    }

    boolean updatePanelA;
    boolean updatePanelB;

    public int sign;

    public void updateInfo(Object obj, String fieldId, Object value) throws Exception {
        QuotationInfo info = (QuotationInfo) obj;
        if (fieldIdsAMap.containsKey(fieldId)) {
            updatePanelA = true;
            if (fieldId.equals(ResManager.getFieldID("code"))) {
            } else {
                info.setValue(fieldId, value);
            }
            // switch (fieldIdsAMap.get(fieldId)) {
            // case 0:
            // info.setBidAskVolume((BidAskQtyStruct) value);
            // break;
            // case 1:
            // info.setAskPrice((Double) value);
            // break;
            // case 2:
            // info.setBidPrice((Double) value);
            // break;
            // case 3:
            // info.setNominal((Double) value);
            // break;
            // case 4:
            // info.setNominalVolume((String) value);
            // break;
            // case 5:
            // info.setChange((Double) value);
            // break;
            // case 6:
            // info.setPerChange((Double) value);
            // break;
            // case 7:
            // info.setPremium((Double) value);
            // break;
            // case 8:
            // info.setTurnover((Long) value);
            // break;
            // case 9:
            // info.setVolume((Long) value);
            // break;
            // }
        } else if (fieldIdsBMap.containsKey(fieldId) || easFieldId.equals(fieldId)) {
            updatePanelB = true;
            if (fieldId.equals(ResManager.getFieldID("code"))) {
            } else {
                info.setValue(fieldId, value);
            }
            // if (easFieldId.equals(fieldId)) {
            // info.setEas((String) value);
            // } else {
            // switch (fieldIdsBMap.get(fieldId)) {
            // case 0:
            // info.setClose((Double) value);
            // break;
            // case 1:
            // info.setOpen((Double) value);
            // break;
            // case 2:
            // info.setHigh((Double) value);
            // break;
            // case 3:
            // info.setLow((Double) value);
            // break;
            // case 4:
            // info.setLastDayVolume((String) value);
            // break;
            // case 5:
            // info.setLastDayChange((String) value);
            // break;
            // case 6:
            // info.setGoi((Long) value);
            // break;
            // case 7:
            // info.setGoiChange((Long) value);
            // break;
            // case 8:
            // info.setNoi((Long) value);
            // break;
            // case 9:
            // info.setNoiChange((Long) value);
            // break;
            // }
            // }
        }
        if (fieldId.equals(ResManager.getFieldID("noOfTransaction"))) {
            Long count = 0l;
            for (int i = 0; i < dataList.size(); i++) {
                Long turnover = (Long) dataList.get(i).getValue(ResManager.getFieldID("noOfTransaction"));
                if (turnover != null)
                    count = count + turnover;
            }
            this.setNoOfTransactionCount(count);
        } else if (fieldId.equals(ResManager.getFieldID("volume"))) {
            Long count = 0l;
            for (int i = 0; i < dataList.size(); i++) {
                Long volume = (Long) dataList.get(i).getValue(ResManager.getFieldID("volume"));
                if (volume != null)
                    count = count + volume;
            }
            this.setVolumeCount(count);
        } else if (fieldId.equals(ResManager.getFieldID("FutureGOI"))) {
            Long count = 0l;
            for (int i = 0; i < dataList.size(); i++) {
                Long goi = (Long) dataList.get(i).getValue(ResManager.getFieldID("FutureGOI"));
                if (goi != null)
                    count = count + goi;
            }
            this.setGoiCount(count);
        } else if (fieldId.equals(ResManager.getFieldID("FutureChgGOI"))) {
            Long count = 0l;
            for (int i = 0; i < dataList.size(); i++) {
                Long goiChange = (Long) dataList.get(i).getValue(ResManager.getFieldID("FutureChgGOI"));
                if (goiChange != null)
                    count = count + goiChange;
            }
            this.setGoiChangeCount(count);
        } else if (fieldId.equals(ResManager.getFieldID("FutureNOI"))) {
            Long count = 0l;
            for (int i = 0; i < dataList.size(); i++) {
                Long noi = (Long) dataList.get(i).getValue(ResManager.getFieldID("FutureNOI"));
                if (noi != null)
                    count = count + noi;
            }
            this.setNoiCount(count);
        } else if (fieldId.equals(ResManager.getFieldID("FutureChgNOI"))) {
            Long count = 0l;
            for (int i = 0; i < dataList.size(); i++) {
                Long noiChange = (Long) dataList.get(i).getValue(ResManager.getFieldID("FutureChgNOI"));
                if (noiChange != null)
                    count = count + noiChange;
            }
            this.setNoiChangeCount(count);
        } else if (fieldId.equals(ResManager.getFieldID("FuturePrvVol"))) {
            Long count = 0l;
            for (int i = 0; i < dataList.size(); i++) {
                Object prvVolobj = dataList.get(i).getValue(ResManager.getFieldID("FuturePrvVol"));
                if (prvVolobj != null && com.etnet.ui.formatter.Util.isNumeric(prvVolobj.toString())) {
                    Long prvVol = Long.parseLong(prvVolobj.toString());
                    if (prvVol != null)
                        count = count + prvVol;
                }
            }
            this.setVolumePreCount(count);
        } else if (fieldId.equals(ResManager.getFieldID("FutureChgVol"))) {
            Long count = 0l;
            for (int i = 0; i < dataList.size(); i++) {
                Object prvVolobj = dataList.get(i).getValue(ResManager.getFieldID("FutureChgVol"));
                if (prvVolobj != null && com.etnet.ui.formatter.Util.isNumeric(prvVolobj.toString())) {
                    Long prvVol = Long.parseLong(prvVolobj.toString());
                    if (prvVol != null)
                        count = count + prvVol;
                }
            }
            this.setVolumeChgCount(count);
        }

    }

    public void updateData(QuoteStruct struct) {
        if (struct != null) {
            String code = struct.getCode();
            if (code.equals(underlyingInfo.getCode())) {
                Map<String, Object> map = struct.getFieldValueMap();
                Set<Map.Entry<String, Object>> set = map.entrySet();
                Iterator<Map.Entry<String, Object>> it = set.iterator();
                while (it.hasNext()) {
                    Map.Entry<String, Object> entry = it.next();
                    String fieldID = entry.getKey();
                    Object value = entry.getValue();
                    try {

                        updateInfo(underlyingInfo, fieldID, value);
                    } catch (Exception e) {
                        // TODO: handle exception
                    }
                }
            } else {
                if (dataMap.containsKey(code)) {
                    QuotationInfo info = dataMap.get(code);
                    Map<String, Object> map = struct.getFieldValueMap();
                    Set<Map.Entry<String, Object>> set = map.entrySet();
                    Iterator<Map.Entry<String, Object>> it = set.iterator();
                    while (it.hasNext()) {
                        Map.Entry<String, Object> entry = it.next();
                        String fieldID = entry.getKey();
                        Object value = entry.getValue();
                        try {
                            updateInfo(info, fieldID, value);
                        } catch (Exception e) {
                        }
                    }
                }
                // if (this.getShowAHFT()) {
                //
                // if (dataMapForRef.containsKey(code)) {
                // // System.out.println("code: " + code);
                // QuotationInfo refInfo = dataMapForRef.get(code);
                // Map<String, Object> map = struct.getFieldValueMap();
                // Set<Map.Entry<String, Object>> set = map.entrySet();
                // Iterator<Map.Entry<String, Object>> it = set.iterator();
                // while (it.hasNext()) {
                // Map.Entry<String, Object> entry = it.next();
                // String fieldID = entry.getKey();
                // Object value = entry.getValue();
                // // if(fieldID.equals(ResManager.getFieldID("nominal"))){
                // // if(value!=null)
                // // System.out.println("value1:"+ value.toString());
                // // }
                // try {
                // updateInfo(refInfo, fieldID, value);
                // } catch (Exception e) {
                // }
                // }
                // }
                // }
            }
        }
    }

    public String getEasPrice() {
        if (dataList.size() > 0 && dataList.get(0) != null) {
            QuotationInfo infoUnderly = this.getUnderlyingInfo();
            int decpt = 0;
            if (infoUnderly != null) {
                String deci = StaticDataController.getDeci(infoUnderly.getName());
                if (com.etnet.ui.formatter.Util.isInteger(deci)) {
                    decpt = Integer.parseInt(deci);
                }
            }

            String futureEAS = (String) dataList.get(0).getValue(ResManager.getFieldID("FutureEAS"));
            if (futureEAS != null) {
                if (com.etnet.ui.formatter.Util.isNumeric(futureEAS) && Double.parseDouble(futureEAS.toString()) <= 0) {
                    return "";
                } else {
                    return com.etnet.ui.formatter.Util.formatDecimal(Double.parseDouble(futureEAS), decpt);
                }
            } else {
                return "";
            }
        }
        return "";
    }

    private Long noOfTransactionCount;
    private Long volumeCount;
    private Long GoiCount;
    private Long GoiChangeCount;
    private Long NoiCount;
    private Long NoiChangeCount;
    private Long volumePreCount;
    private Long volumeChgCount;

    public Long getVolumePreCount() {
        return volumePreCount;
    }

    public void setVolumePreCount(Long volumePreCount) {
        this.volumePreCount = volumePreCount;
    }

    public Long getVolumeChgCount() {
        return volumeChgCount;
    }

    public void setVolumeChgCount(Long volumeChgCount) {
        this.volumeChgCount = volumeChgCount;
    }

    public QuotationInfo getUnderlyingInfo() {
        return underlyingInfo;
    }

    public int getDcimalPoint(){
		int decpt = 0;
        QuotationInfo infoUnderly = this.getUnderlyingInfo();
        if (infoUnderly != null) {
            String deci = StaticDataController.getDeci(infoUnderly.getName());

            if (com.etnet.ui.formatter.Util.isInteger(deci)) {
                decpt = Integer.parseInt(deci);
            }
        }
    	
        return decpt;
    }
    
    public boolean isUpdatePanelA() {
        return updatePanelA;
    }

    public boolean isUpdatePanelB() {
        return updatePanelB;
    }

    public Long getNoOfTransactionCount() {
        return noOfTransactionCount;
    }

    public void setNoOfTransactionCount(Long noOfTransactionCount) {
        this.noOfTransactionCount = noOfTransactionCount;
    }

    public Long getVolumeCount() {
        return volumeCount;
    }

    public void setVolumeCount(Long volumeCount) {
        this.volumeCount = volumeCount;
    }

    public Long getGoiCount() {
        return GoiCount;
    }

    public void setGoiCount(Long goiCount) {
        GoiCount = goiCount;
    }

    public Long getGoiChangeCount() {
        return GoiChangeCount;
    }

    public void setGoiChangeCount(Long goiChangeCount) {
        GoiChangeCount = goiChangeCount;
    }

    public Long getNoiCount() {
        return NoiCount;
    }

    public void setNoiCount(Long noiCount) {
        NoiCount = noiCount;
    }

    public Long getNoiChangeCount() {
        return NoiChangeCount;
    }

    public void setNoiChangeCount(Long noiChangeCount) {
        NoiChangeCount = noiChangeCount;
    }

    public List<String> getMonthCodeList() {
        return monthCodeList;
    }

    public void setMonthCodeList(List<String> monthCodeList) {
        this.monthCodeList = monthCodeList;
    }
}
