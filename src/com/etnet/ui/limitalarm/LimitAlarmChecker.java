package com.etnet.ui.limitalarm;

import java.applet.Applet;
import java.applet.AudioClip;
import java.awt.AWTEvent;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.SwingUtilities;

import com.etnet.client.AccessRightController;
import com.etnet.commandcontroller.CommandController;
import com.etnet.network.Sender;
import com.etnet.storage.iqstorage.NewsStorage;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.TransQueueStruct;
import com.etnet.storage.struct.fieldstruct.TransStruct;
import com.etnet.storage.struct.newsstruct.NewsInfo;
import com.etnet.storage.struct.newsstruct.NewsInfoList;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.limitalarm.report.LimitAlarmReportScreen;
import com.etnet.ui.limitalarm.report.bean.LimitAlarmReport;
import com.etnet.ui.limitalarm.setup.bean.LimitAlarmConfig;
import com.etnet.ui.limitalarm.setup.bean.LimitAlarmSetupDataAccess;
import com.etnet.ui.mainwindowbar.envinfo.EnvInfoPanel;
import com.etnet.ui.mainwindowbar.indexbar.Componet.AHFTStatusScreen;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;

public class LimitAlarmChecker {

    LimitAlarmSetupDataAccess setupDataAcess;

    Screen limitDataReceiver = new LimitScreen(this);

    static class LimitScreen extends Screen {
        private LimitAlarmChecker checker;

        LimitScreen(LimitAlarmChecker checker) {
            this.checker = checker;
        }

        public void update(DataStruct dataStruct) {
            checker.update(dataStruct);
        }

        public void setColor() {
        }

        public void setFont() {
        }

        public void setText() {
        }
    };

    public LimitAlarmChecker(LimitAlarmSetupDataAccess setupDataAcess) {
        this.setupDataAcess = setupDataAcess;
        initAudioFile();
        initNewsMonitorScreen();
        // keyinit();
    }

    static int count = 1;

    private void keyinit() {
        AWTEventListener l = new AWTEventListener() {
            public void eventDispatched(AWTEvent event) {
                if (event instanceof KeyEvent) {
                    if (event.getID() != KeyEvent.KEY_RELEASED) {
                        return;
                    }
                    KeyEvent keyEvent = (KeyEvent) event;
                    // System.out.println("keyEvent.getKeyCode() : " + keyEvent.getKeyCode());
                    if (keyEvent.getKeyCode() == KeyEvent.VK_0) {
                        count++;
                        QuoteQueue queue = new QuoteQueue();
                        QuoteStruct struct = new QuoteStruct("5");
                        struct.put(ResManager.getFieldID("bid"), new Double(count));
                        struct.put(ResManager.getFieldID("ask"), new Double(count));
                        struct.put(ResManager.getFieldID("change"), new Double(count));
                        struct.put(ResManager.getFieldID("volume"), new Long(count));
                        queue.addStruct(struct);
                        update(queue);
                    }

                }
            }
        };
        Toolkit tk = Toolkit.getDefaultToolkit();
        tk.addAWTEventListener(l, AWTEvent.KEY_EVENT_MASK);
    }

    LimitAlarmReportScreen reportPanel;

    public LimitAlarmReportScreen getReportPanel() {
        return reportPanel;
    }

    public void setReportPanel(LimitAlarmReportScreen reportPanel) {
        this.reportPanel = reportPanel;
    }

    CommandController commandController;
    EnvInfoPanel envInfoScreen;

    public void setCommandController(CommandController commandController) {
        this.commandController = commandController;
        newAHFTStatusProvider.setCommandController(commandController);
        newAHFTStatusProvider.active("HSI");

        int waitIndexBarComplete = 0;
        if (DataLoadScreen.loadComplete) {
            waitIndexBarComplete = 3000;
        } else {
            waitIndexBarComplete = 30000;
        }

        final int waitTimeFinal = waitIndexBarComplete;
        Thread t = new Thread(new Runnable() {
            public void run() {
                try {
                    Thread.sleep(waitTimeFinal);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                subscribeConfigCode();
                // System.err.println("subscribeConfigCode() is called in LimitAlarm checker.");
                // dataInit_inSwingThread();
            }
        });
        t.start();
    }

    public void setEnvInfoScreen(EnvInfoPanel containerScreen) {
        this.envInfoScreen = containerScreen;
    }

    private Map<String, List<String>> codeFieldsMap = new HashMap<String, List<String>>();

    public void subscribeConfigCode() {
        if (commandController != null && setupDataAcess != null) {
            Map<String, LimitAlarmConfig.CodeConfig> map = setupDataAcess.getDataMap();
            Iterator<String> oldCodes = codeFieldsMap.keySet().iterator();
            List<String> removeCodes = new ArrayList<String>();
            while (oldCodes.hasNext()) {
                String code = oldCodes.next();
                if (!map.containsKey(code)) {
                    commandController.unSubscribeCode(code, codeFieldsMap.get(code), limitDataReceiver);
                    removeCodes.add(code);
                }
            }
            for (int i = 0; i < removeCodes.size(); i++) {
                codeFieldsMap.remove(removeCodes.get(i));
            }

            Iterator<String> codes = map.keySet().iterator();
            while (codes.hasNext()) {
                String code = codes.next();
                if (code == null) {
                    continue;
                }
                if (!AccessRightController.getInstance().isHaveAShareAccessRight()) {
                    code = Util.getDisCode(code);
                }
                if (codeFieldsMap.containsKey(code)) {
                    List<String> addFieldList = getAddSubscribeField(map.get(code), codeFieldsMap.get(code));
                    List<String> delFieldList = getDelSubscribeField(map.get(code), codeFieldsMap.get(code));
                    codeFieldsMap.get(code).addAll(addFieldList);
                    codeFieldsMap.get(code).removeAll(delFieldList);
                    if (this.setupDataAcess.getCode2ChangeFieldsMap().get(code) != null) {
                        addFieldList.addAll(this.setupDataAcess.getCode2ChangeFieldsMap().get(code));
                        delFieldList.addAll(this.setupDataAcess.getCode2ChangeFieldsMap().get(code));
                    }
                    if (delFieldList.size() > 0) {
                        commandController.unSubscribeCode(code, delFieldList, limitDataReceiver);
                    }
                    if (addFieldList.size() > 0) {
                        sendRequest(code, addFieldList);
                    }
                } else {
                    if (map.get(code) != null) {
                        List<String> fieldList = getSubscribeField(map.get(code));
                        codeFieldsMap.put(code, fieldList);
                        if (fieldList.size() > 0) {
                            sendRequest(code, fieldList);
                        }
                    }
                }
            }
        }
    }

    private void sendRequest(String code, List<String> addFieldList) {
        if (code == null) {
            return;
        }
        if (IndexFutureUtil.containDisplayCodeOrRealCode(code)) {
            code = IndexFutureUtil.getIndexFutRealCode(IndexFutureUtil.displayCode2IndexFutStruct(code));
        }
        if (!code.equals("") && Util.checkCodeIfHaveRightToRequest(code)) {
            commandController.subscribeCode(code, addFieldList, limitDataReceiver, Sender.COMMAND_ADD_BOTH);
        }
    }

    public List<String> getSubscribeField(LimitAlarmConfig.CodeConfig codeConfig) {
        List<String> fieldsList = new ArrayList<String>();
        boolean subscribeValue = false;
        if (codeConfig.getBid() != null) {
            fieldsList.add(ResManager.getFieldID("bid"));
            subscribeValue = true;
        }
        if (codeConfig.getAsk() != null) {
            fieldsList.add(ResManager.getFieldID("ask"));
            subscribeValue = true;
        }
        if (codeConfig.getChange() != null) {
            fieldsList.add(ResManager.getFieldID("change"));
            subscribeValue = true;
        }
        if (codeConfig.getPercentChange() != null) {
            fieldsList.add(ResManager.getFieldID("perChange"));
            subscribeValue = true;
        }

        if (codeConfig.getVolume() != null) {
            fieldsList.add(ResManager.getFieldID("volume"));
            subscribeValue = true;
        }
        if (codeConfig.getTurnover() != null) {
            fieldsList.add(ResManager.getFieldID("turnover"));
        }
        if (codeConfig.getQuantityLast() != null) {
            fieldsList.add(ResManager.getFieldID("transQueue"));
            subscribeValue = true;
        }
        if (codeConfig.getChange2CallPrice() != null) {
            fieldsList.add(ResManager.getFieldID("PerChgToCallPrice"));
            subscribeValue = true;
        }
        if (codeConfig.getMaxLast() != null && !fieldsList.contains(ResManager.getFieldID("nominal"))) {
            fieldsList.add(ResManager.getFieldID("nominal"));
            subscribeValue = true;
        }
        if (codeConfig.getMinLast() != null && !fieldsList.contains(ResManager.getFieldID("nominal"))) {
            fieldsList.add(ResManager.getFieldID("nominal"));
            subscribeValue = true;
        }

        if (subscribeValue) {
            fieldsList.add(ResManager.getFieldID("code"));
        }
        if ((codeConfig.getChange() != null || codeConfig.getPercentChange() != null)
                && !fieldsList.contains(ResManager.getFieldID("nominal"))) {
            fieldsList.add("34");
        }
        return fieldsList;
    }

    public List<String> getAddSubscribeField(LimitAlarmConfig.CodeConfig codeConfig, List<String> origList) {
        List<String> fieldsList = new ArrayList<String>();
        if (codeConfig.getBid() != null && !origList.contains(ResManager.getFieldID("bid"))) {
            fieldsList.add(ResManager.getFieldID("bid"));
        }
        if (codeConfig.getAsk() != null && !origList.contains(ResManager.getFieldID("ask"))) {
            fieldsList.add(ResManager.getFieldID("ask"));
        }
        if (codeConfig.getChange() != null && !origList.contains(ResManager.getFieldID("change"))) {
            fieldsList.add(ResManager.getFieldID("change"));
        }
        if (codeConfig.getPercentChange() != null && !origList.contains(ResManager.getFieldID("perChange"))) {
            fieldsList.add(ResManager.getFieldID("perChange"));
        }
        if (codeConfig.getVolume() != null && !origList.contains(ResManager.getFieldID("volume"))) {
            fieldsList.add(ResManager.getFieldID("volume"));
        }
        if (codeConfig.getTurnover() != null && !origList.contains(ResManager.getFieldID("turnover"))) {
            fieldsList.add(ResManager.getFieldID("turnover"));
        }
        if (codeConfig.getQuantityLast() != null && !origList.contains(ResManager.getFieldID("transQueue"))) {
            fieldsList.add(ResManager.getFieldID("transQueue"));
        }
        if (codeConfig.getChange2CallPrice() != null && !origList.contains(ResManager.getFieldID("PerChgToCallPrice"))) {
            fieldsList.add(ResManager.getFieldID("PerChgToCallPrice"));
        }
        if (codeConfig.getMaxLast() != null && !origList.contains(ResManager.getFieldID("nominal"))) {
            fieldsList.add(ResManager.getFieldID("nominal"));
        }
        if (codeConfig.getMinLast() != null && !origList.contains(ResManager.getFieldID("nominal"))) {
            fieldsList.add(ResManager.getFieldID("nominal"));
        }
        if ((codeConfig.getChange() != null || codeConfig.getPercentChange() != null) && !origList.contains("34")) {
            fieldsList.add("34");
        }
        return fieldsList;
    }

    public List<String> getDelSubscribeField(LimitAlarmConfig.CodeConfig codeConfig, List<String> origList) {
        List<String> fieldsList = new ArrayList<String>();
        if (codeConfig.getBid() == null && origList.contains(ResManager.getFieldID("bid"))) {
            fieldsList.add(ResManager.getFieldID("bid"));
        }
        if (codeConfig.getAsk() == null && origList.contains(ResManager.getFieldID("ask"))) {
            fieldsList.add(ResManager.getFieldID("ask"));
        }
        if (codeConfig.getChange() == null && origList.contains(ResManager.getFieldID("change"))) {
            fieldsList.add(ResManager.getFieldID("change"));
        }
        if (codeConfig.getPercentChange() == null && origList.contains(ResManager.getFieldID("perChange"))) {
            fieldsList.add(ResManager.getFieldID("perChange"));
        }
        if (codeConfig.getVolume() == null && origList.contains(ResManager.getFieldID("volume"))) {
            fieldsList.add(ResManager.getFieldID("volume"));
        }
        if (codeConfig.getTurnover() == null && origList.contains(ResManager.getFieldID("turnover"))) {
            fieldsList.add(ResManager.getFieldID("turnover"));
        }
        if (codeConfig.getQuantityLast() == null && origList.contains(ResManager.getFieldID("transQueue"))) {
            fieldsList.add(ResManager.getFieldID("transQueue"));
        }
        if (codeConfig.getChange2CallPrice() == null && origList.contains(ResManager.getFieldID("PerChgToCallPrice"))) {
            fieldsList.add(ResManager.getFieldID("PerChgToCallPrice"));
        }
        if (codeConfig.getMaxLast() == null && origList.contains(ResManager.getFieldID("nominal"))) {
            fieldsList.add(ResManager.getFieldID("nominal"));
        }
        if (codeConfig.getMinLast() == null && origList.contains(ResManager.getFieldID("nominal"))) {
            fieldsList.add(ResManager.getFieldID("nominal"));
        }
        if (codeConfig.getChange() == null && codeConfig.getPercentChange() == null && codeConfig.getMaxLast() == null
                && codeConfig.getMinLast() == null && origList.contains("34")) {
            fieldsList.add("34");
        }
        return fieldsList;
    }

    public void update(DataStruct obj) {
        if (obj instanceof QuoteQueue) {
            QuoteQueue value = (QuoteQueue) obj;
            LimitAlarmConfig.CodeConfig ssData = new LimitAlarmConfig.CodeConfig();

            QuoteStruct struct = null;
            for (int i = 0; i < value.size(); i++) {
                struct = value.getStruct(i);

                if (!isRightShowTOrT1(struct.getCode())) {
                    return;
                }

                // Map<String, Object> map2 = value.getStruct(i).getFieldValueMap();
                Map<String, Object> map2 = struct.getFieldValueMap();
                String transType = null;
                double transPrice = 0;

                if (isDouble(map2.get(ResManager.getFieldID("bid"))))
                    ssData.setBid((Double) map2.get(ResManager.getFieldID("bid")));

                if (isDouble(map2.get(ResManager.getFieldID("ask"))))
                    ssData.setAsk((Double) map2.get(ResManager.getFieldID("ask")));

                if (isDouble(map2.get(ResManager.getFieldID("change")))) {
                    ssData.setChange((Double) map2.get(ResManager.getFieldID("change")));
                }

                if (isDouble(map2.get(ResManager.getFieldID("perChange"))))
                    ssData.setPercentChange((Double) map2.get(ResManager.getFieldID("perChange")));

                if (map2.get(ResManager.getFieldID("volume")) != null)
                    ssData.setVolume((Long) map2.get(ResManager.getFieldID("volume")));

                if (map2.get(ResManager.getFieldID("turnover")) != null)
                    ssData.setTurnover((Long) map2.get(ResManager.getFieldID("turnover")));

                if (isDouble(map2.get(ResManager.getFieldID("nominal")))) {
                    ssData.setMaxLast((Double) map2.get(ResManager.getFieldID("nominal")));
                    ssData.setMinLast((Double) map2.get(ResManager.getFieldID("nominal")));
                }

                if (map2.get(ResManager.getFieldID("transQueue")) != null) {
                    TransQueueStruct queue = (TransQueueStruct) map2.get(ResManager.getFieldID("transQueue"));
                    if (queue != null) {
                        Vector<TransStruct> list4TransStruct = queue.getTransQueueStruct();
                        if (list4TransStruct != null && list4TransStruct.size() >= 1) {
                            TransStruct transStruct = list4TransStruct.get(0);
                            ssData.setQuantityLast(transStruct.getVolume());
                            transType = transStruct.getTransType();
                            transPrice = transStruct.getPrice();
                        }
                    }
                }

                if (map2.get(ResManager.getFieldID("PerChgToCallPrice")) != null)
                    ssData.setChange2CallPrice((Double) map2.get(ResManager.getFieldID("PerChgToCallPrice")));

                // if (map2.get(ResManager.getFieldID("code")) != null)
                // a.setCode((String) map2.get(ResManager.getFieldID("code")));
                if (struct.getCode() != null) {
                    String displayCode = IndexFutureUtil.realCode2DisplayCode(struct.getCode());
                    // if code is future or index real code, change real code to display code.
                    if (displayCode != null) {
                        ssData.setCode(displayCode);
                    } else {
                        ssData.setCode(struct.getCode());
                    }
                }

                // checkAlarm(a, transType, transPrice, (Double) map2.get("34")); // this old line is from IQ6.8.1
                // Production
                // // where "34" is ResManager.getFieldID("nominal"));
                // it never use in checkAlarm, so pass "null" work success
                // checkAlarm(a, transType, transPrice, null); below is tidy up method, as the method only call from
                // here ONLY
                checkAlarm(ssData, transType, transPrice);
            }
        }
    }

    private boolean isDouble(Object object) {
        if (object instanceof Double) {
            return true;
        }
        return false;
    }

    private boolean isRightShowTOrT1(String realCode) {
        int index = -1;
        if (!StaticDataController.isAShareCode(realCode) && (index = realCode.indexOf(".")) > -1
                && Util.validateCode(realCode.substring(index + 1))) {
            String code = realCode.substring(0, index);
            if (AHFTStatusScreen.isAhftStatus() && !Util.isAHFTIndex(code)) {
                return false;
            } else if (!AHFTStatusScreen.isAhftStatus() && Util.isAHFTIndex(code)) {
                return false;
            }
            return true;
        }
        return true;
    }

    // public void checkAlarm(LimitAlarmConfig.CodeConfig value, String transType, double transPrice, Double
    // marketPrice) {
    // the marketPrice has never used in below method, so should delete
    public void checkAlarm(LimitAlarmConfig.CodeConfig value, String transType, double transPrice) {
        LimitAlarmConfig.CodeConfig config = this.setupDataAcess.getCodeConfig(value.getCode());
        if (config == null) {
            return;
        }
        Date time = envInfoScreen.getTime();
        if (config.getBid() != null && value.getBid() != null && value.getBid() > 0
                && value.getBid().doubleValue() <= config.getBid().doubleValue()) {
            LimitAlarmReport report = new LimitAlarmReport();
            report.setTime(time);
            report.setCode(Util.getDisCode(value.getCode()));
            report.setAlarmTypeID(LimitAlarmReport.Alarm_Type_Bid);
            report.setPrice(value.getBid());
            reportPanel.addReport(report);
            emitBeep();
            popupAlarmWindow(report);
        }
        if (config.getAsk() != null && value.getAsk() != null && value.getAsk() > 0
                && value.getAsk().doubleValue() >= config.getAsk().doubleValue()) {
            LimitAlarmReport report = new LimitAlarmReport();
            report.setTime(time);
            report.setCode(Util.getDisCode(value.getCode()));
            report.setAlarmTypeID(LimitAlarmReport.Alarm_Type_Ask);
            report.setPrice(value.getAsk());
            reportPanel.addReport(report);
            emitBeep();
            popupAlarmWindow(report);
        }
        if (config.getChange() != null && value.getChange() != null && fitChange(config.getChange(), value.getChange())) {
            LimitAlarmReport report = new LimitAlarmReport();
            report.setTime(time);
            report.setCode(Util.getDisCode(value.getCode()));
            report.setAlarmTypeID(LimitAlarmReport.Alarm_Type_Change);
            report.setChange(value.getChange());
            reportPanel.addReport(report);
            emitBeep();
            popupAlarmWindow(report);
        }
        if (config.getPercentChange() != null && value.getPercentChange() != null
                && fitChange(config.getPercentChange(), value.getPercentChange())) {
            LimitAlarmReport report = new LimitAlarmReport();
            report.setTime(time);
            report.setCode(Util.getDisCode(value.getCode()));
            report.setAlarmTypeID(LimitAlarmReport.Alarm_Type_Change_Percent);
            report.setPercentChange(value.getPercentChange());
            reportPanel.addReport(report);
            emitBeep();
            popupAlarmWindow(report);
        }
        if (config.getVolume() != null && value.getVolume() != null
                && value.getVolume().doubleValue() >= config.getVolume().doubleValue()) {
            LimitAlarmReport report = new LimitAlarmReport();
            report.setTime(time);
            report.setCode(Util.getDisCode(value.getCode()));
            report.setAlarmTypeID(LimitAlarmReport.Alarm_Type_Volume);
            report.setVolume(value.getVolume());
            reportPanel.addReport(report);
            emitBeep();
            popupAlarmWindow(report);
        }
        if (config.getTurnover() != null && value.getTurnover() != null
                && value.getTurnover().doubleValue() >= config.getTurnover().doubleValue()) {
            LimitAlarmReport report = new LimitAlarmReport();
            report.setTime(time);
            report.setCode(Util.getDisCode(value.getCode()));
            report.setAlarmTypeID(LimitAlarmReport.Alarm_Type_Turnover);
            report.setTurnover(value.getTurnover());
            reportPanel.addReport(report);
            emitBeep();
            popupAlarmWindow(report);
        }
        if (config.getQuantityLast() != null && value.getQuantityLast() != null
                && value.getQuantityLast() >= config.getQuantityLast()) {
            LimitAlarmReport report = new LimitAlarmReport();
            report.setTime(time);
            report.setCode(Util.getDisCode(value.getCode()));
            report.setAlarmTypeID(LimitAlarmReport.Alarm_Type_Quantity_Last);
            report.setPrice(transPrice);
            report.setQuantityLast(value.getQuantityLast());
            report.setTransType(transType);
            reportPanel.addReport(report);
            emitBeep();
            popupAlarmWindow(report);
        }
        if (config.getChange2CallPrice() != null && value.getChange2CallPrice() != null
                && fitChangeCP(config.getChange2CallPrice(), value.getChange2CallPrice())) {
            LimitAlarmReport report = new LimitAlarmReport();
            report.setTime(time);
            report.setCode(Util.getDisCode(value.getCode()));
            report.setAlarmTypeID(LimitAlarmReport.Alarm_Type_Change_Call_Price);
            report.setChange2CallPrice(value.getChange2CallPrice());
            reportPanel.addReport(report);
            emitBeep();
            popupAlarmWindow(report);
        }
        if (config.getMaxLast() != null && value.getMaxLast() != null && value.getMaxLast() > 0
                && value.getMaxLast().doubleValue() <= config.getMaxLast().doubleValue()) {
            LimitAlarmReport report = new LimitAlarmReport();
            report.setTime(time);
            report.setCode(Util.getDisCode(value.getCode()));
            report.setAlarmTypeID(LimitAlarmReport.Alarm_Type_MaxLast);
            report.setMaxLast(value.getMaxLast());
            reportPanel.addReport(report);
            emitBeep();
            popupAlarmWindow(report);
        }
        if (config.getMinLast() != null && value.getMinLast() != null && value.getMinLast() > 0
                && value.getMinLast().doubleValue() >= config.getMinLast().doubleValue()) {
            LimitAlarmReport report = new LimitAlarmReport();
            report.setTime(time);
            report.setCode(Util.getDisCode(value.getCode()));
            report.setAlarmTypeID(LimitAlarmReport.Alarm_Type_MinLast);
            report.setMinLast(value.getMinLast());
            reportPanel.addReport(report);
            emitBeep();
            popupAlarmWindow(report);
        }
        return;
    }

    public boolean fitChangeCP(double config, double value) {
        config = Math.abs(config);
        if (-config <= value && value <= config) {
            return true;
        }
        return false;
    }

    AHFTStatusScreen newAHFTStatusProvider = new AHFTStatusScreen() {
        private static final long serialVersionUID = 1L;

        public void AHFTStatusChanged(int AHFTStatus) {
        }
    };

    public boolean fitChange(double config, double value) {
        if (config < 0 && value <= config) {
            return true;
        }
        if (config > 0 && value >= config) {
            return true;
        }
        return false;
    }

    public void popupAlarmWindow(LimitAlarmReport report) {
        if (setupDataAcess.isPopup()) {
            AlarmWindowManager.popup(this.envInfoScreen, report);
        }
    }

    private AudioClip beepAudio = null;

    private void initAudioFile() {
        java.net.URL url = getClass().getClassLoader().getResource("resource/audio/beep.wav");
        if (url == null) {
            return;
        }
        beepAudio = Applet.newAudioClip(url);
    }

    public void emitBeep() {
        if (setupDataAcess.isSound() && this.beepAudio != null) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    beepAudio.play();
                }
            });
        }
    }

    private Screen newsMonitorScreen;

    public Screen getNewsMonitorScreen() {
        return newsMonitorScreen;
    }

    public void initNewsMonitorScreen() {
        newsMonitorScreen = new Screen() {
            public void active(String code) {
            }

            public void inactive() {
            }

            public void setColor() {
            }

            public void setFont() {
            }

            public void setText() {
            }

            public void update(DataStruct dataStruct) {
                if (dataStruct instanceof NewsInfoList) {
                    NewsInfoList list = (NewsInfoList) dataStruct;
                    List<NewsInfo> infoList = list.getList();
                    int type = NewsStorage.NEWS_STATE_ADD;
                    NewsInfo newsInfo = null;
                    for (int i = 0; i < infoList.size(); i++) {
                        newsInfo = infoList.get(i);
                        type = newsInfo.getNewsState();
                        switch (type) {
                        case NewsStorage.NEWS_STATE_ADD: {
                            break;
                        }
                        default:
                            break;
                        }
                    }
                    // AlarmWindowManager.popup(containerScreen, newsInfo);
                }
            }
        };
    }

    public void setColor() {
        AlarmWindowManager.setColor();
    }

    public void setFont() {
        AlarmWindowManager.setFont();
    }

    public void setText() {
        AlarmWindowManager.setText();
    }

    public static void main(String[] args) {
        // JWindow window = new JWindow();
        Frame frame = new Frame();
        frame.setPreferredSize(new Dimension(300, 300));
        frame.setVisible(true);

    }
}
