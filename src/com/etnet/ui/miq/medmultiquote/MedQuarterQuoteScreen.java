package com.etnet.ui.miq.medmultiquote;

import info.clearthought.layout.TableLayout;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.Vector;

import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.miq.ScreenViewType;
import com.etnet.ui.singlequote.BidAskSummaryPanel;
import com.etnet.ui.singlequote.TransactionPanel;
import com.etnet.ui.translog.Util;

public class MedQuarterQuoteScreen extends Screen {
    protected String currHCode = "";
    private MedQuarterQuoteHeaderPanel headerPanel;
    private MedMQCommonDataPanel commonDataPanel;
    private BidAskSummaryPanel bidAskSummaryPanel;
    private TransactionPanel transactionPanel;

    private Integer viewPortPosition = MiqMQScreen.LEFT_TOP;
    private MiqMQScreen miqMQScreen;

    public MedQuarterQuoteScreen(MiqMQScreen miqMQScreen, Integer viewPortPosition) {
        this.miqMQScreen = miqMQScreen;
        this.viewPortPosition = viewPortPosition;
        this.setScreenViewType(ScreenViewType.MIQ_MQ);
        this.createGUI();
        setCdSearchJPanel(headerPanel.cdSearchJPanel);
        this.setColor();
        this.setFont();
        this.setText();
    }

    private void createGUI() {
        headerPanel = new MedQuarterQuoteHeaderPanel(this);
        commonDataPanel = new MedMQCommonDataPanel(this);
        bidAskSummaryPanel = new BidAskSummaryPanel(this);
        bidAskSummaryPanel.setLimitAlarmDialogWidth(230);
        bidAskSummaryPanel.setLimitAlarmDialogWidth(260);
        transactionPanel = new TransactionPanel(this, 3, 3, false, false);

        final double BW = (580 - MiqMQScreen.DIVIDER_SIZE) / 2.0;
        final double BH = (310 - MiqMQScreen.DIVIDER_SIZE) / 2.0;
        double[][] size = { { TableLayout.FILL, 1, 150 / BW }, { 20 / BH, 90 / BH, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(headerPanel, "0, 0, 2, 0");
        this.add(commonDataPanel, "0, 1, 0, 2");
        this.add(bidAskSummaryPanel, "2, 1");
        this.add(transactionPanel, "2, 2");
    }

    public void changeSecCode(String newCode) {
        if ((newCode == null) || (newCode.trim().equals(""))) {
            System.err.println("[" + this.getClass().getSimpleName() + "] invalid security code !");
            return;
        }

        newCode = Util.codeTrim(newCode);
        if (newCode.equalsIgnoreCase(currHCode)) {
            // System.out.println("[" + this.getClass().getSimpleName() +
            // "] same security code !");
            // return;
        }

        // System.out.println("\n[" + this.getClass().getSimpleName() + "]" + " change to new sec code = [" + newCode +
        // "]");

        /* remove request */
        this.doRequest(false);
        codeToFieldPanelMap.clear();

        this.clearData();
        headerPanel.changeSecCode(newCode);
        currHCode = newCode;

        // register field id
        headerPanel.regFieldsToScreen(false);
        commonDataPanel.regFieldsToScreen(false);
        bidAskSummaryPanel.regFieldsToScreen(false);
        transactionPanel.regFieldsToScreen(false);

        /* add request */
        this.doRequest(true);
        headerPanel.addHistory(newCode);
        this.saveSecCode(currHCode);
    }

    private void saveSecCode(String code) {
        miqMQScreen.getCookieObj().setCode(this.getViewPortPosition(), code);
    }

    @Override
    public void update(DataStruct obj) {
        final DataStruct dataStruct = obj;
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                QuoteQueue quoteQueue = null;
                boolean isSnapshort = false;
                if (dataStruct instanceof QuoteQueue) {
                    quoteQueue = (QuoteQueue) dataStruct;
                    isSnapshort = quoteQueue.isSnapShot();
                } else {
                    System.err.println("err data struct ! ");
                    return;
                }

                if (quoteQueue == null) {
                    return;
                }

                QuoteStruct struct = null;
                for (int i = 0; i < quoteQueue.size(); i++) {
                    struct = quoteQueue.getStruct(i);
                    if (struct == null) {
                        continue;
                    }

                    String code = struct.getCode();
                    Map<String, List<IQPanel>> fieldToPanelMap = null;

                    if (codeToFieldPanelMap == null) {
                        return;
                    }

                    fieldToPanelMap = codeToFieldPanelMap.get(code);
                    if ((fieldToPanelMap == null) || (fieldToPanelMap.size() <= 0)) {
                        // System.out.println("××× Ignore data, code = " + code);
                        return;
                    }

                    Map<String, Object> fieldToValueMap = struct.getFieldValueMap();
                    Set set = fieldToValueMap.entrySet();
                    Iterator iter = set.iterator();

                    Map.Entry<String, Object> entry = null;
                    String key = null;
                    Object value = null;
                    List<IQPanel> panelList = null;
                    IQPanel panel = null;

                    while (iter.hasNext()) {
                        entry = (Map.Entry) iter.next();
                        key = entry.getKey();
                        value = entry.getValue();

                        List<String> testLst = new ArrayList<String>();
                        // 按盘价


                        // testLst.add("34");
                        // testLst.add("36");
                        // testLst.add("40");
                        if (testLst.contains(key)) {
                            System.out.println("[update] code = " + code + ", fieldID = " + key + ", value = " + value);
                        }

                        panelList = fieldToPanelMap.get(key);
                        if ((panelList == null) || (panelList.size() <= 0)) {
                            // System.out.println("[update] fieldID = " + key + ", value = " + value);
                            continue;
                        } else {
                            for (int j = 0; j < panelList.size(); j++) {
                                panel = (IQPanel) panelList.get(j);
                                if (panel != null) {
                                    panel.refresh(key, value, isSnapshort);
                                }
                            }
                        }
                    }
                }
            }
        });
    }

    @Override
    public void active(String code) {
        if (isActive()) {
            return;
        }
        this.setActive(true);
        if ((code == null) || (code.trim().equals(""))) {
            headerPanel.addHistory(currHCode);
            Set<String> keySet = codeToFieldPanelMap.keySet();
            Iterator<String> iter = keySet.iterator();
            while (iter.hasNext()) {
                String cd = iter.next();
                Map<String, List<IQPanel>> fieldToPanelMap = codeToFieldPanelMap.get(cd);
                Vector<String> fieldVector = new Vector<String>(fieldToPanelMap.keySet());
                commandController.subscribeCode(cd, fieldVector, this);
            }
            headerPanel.refreshEventWhenAShare_DTDC_ETF_CAS_POS(code == null ? this.currHCode : code);
        } else {
            codeToFieldPanelMap.clear();
            changeSecCode(code);
        }
        // this.setActive(true);
        this.setFocus();
    }

    @Override
    public void inactive() {
        if (!isActive()) {
            return;
        }

        Set<String> keySet = codeToFieldPanelMap.keySet();
        Iterator<String> iter = keySet.iterator();
        while (iter.hasNext()) {
            String code = iter.next();
            Map<String, List<IQPanel>> fieldToPanelMap = codeToFieldPanelMap.get(code);
            Vector<String> fieldVector = new Vector<String>(fieldToPanelMap.keySet());
            commandController.unSubscribeCode(code, fieldVector, this);
        }
        this.clearData();
        this.setActive(false);
    }

    protected void doRequest(boolean isAddRequest) {
        if ((codeToFieldPanelMap != null) && (codeToFieldPanelMap.size() > 0)) {
            Set<String> keySet = codeToFieldPanelMap.keySet();
            Iterator<String> iter = keySet.iterator();
            while (iter.hasNext()) {
                String code = iter.next();
                if ((code == null) || (code.trim().equals(""))) {
                    continue;
                }

                Map<String, List<IQPanel>> fieldToPanelMap = codeToFieldPanelMap.get(code);
                if ((fieldToPanelMap == null) || (fieldToPanelMap.size() <= 0)) {
                    continue;
                }

                Vector<String> fieldVector = new Vector<String>(fieldToPanelMap.keySet());
                if ((fieldVector == null) || (fieldVector.size() <= 0)) {
                    continue;
                }

                if (isAddRequest) {
                    commandController.subscribeCode(code, fieldVector, this);
                } else {
                    commandController.unSubscribeCode(code, fieldVector, this);
                }
            }
        }
    }

    public void regFields(String code, Vector<String> fieldVector, IQPanel panel, boolean needProcess) {

        if ((code == null) || (code.trim().equals(""))) {
            // System.err.println("Sec Code  err !");
            return;
        }
        if ((fieldVector == null) || (fieldVector.size() <= 0) || (panel == null)) {
            return;
        }

        Map<String, List<IQPanel>> fieldToPanelMap = codeToFieldPanelMap.get(code);
        if (fieldToPanelMap == null) {
            fieldToPanelMap = new TreeMap<String, List<IQPanel>>();
            codeToFieldPanelMap.put(code, fieldToPanelMap);
        }

        String fieldID = null;
        List<IQPanel> panelList = null;
        Vector<String> needAddFieldVector = new Vector<String>();
        for (int i = 0; i < fieldVector.size(); i++) {
            fieldID = fieldVector.get(i);
            panelList = fieldToPanelMap.get(fieldID);
            if (panelList == null) {
                panelList = new ArrayList<IQPanel>();
                fieldToPanelMap.put(fieldID, panelList);
            }
            panelList.add(panel);
            needAddFieldVector.add(fieldID);
        }

        if ((needProcess) && (needAddFieldVector.size() > 0)) {
            commandController.subscribeCode(code, needAddFieldVector, this);
        }
    }

    public void unRegFields(String code, Vector<String> fieldVector, IQPanel panel, boolean needProcess) {

        if ((code == null) || (code.equals(""))) {
            // System.out.println("[font-end] [unRegfields] code = null/empty !");
            return;
        }

        if ((fieldVector == null) || (fieldVector.size() <= 0) || (panel == null)) {
            return;
        }

        Map<String, List<IQPanel>> fieldToPanelMap = codeToFieldPanelMap.get(code);
        if (fieldToPanelMap == null) {
            fieldToPanelMap = new TreeMap<String, List<IQPanel>>();
            codeToFieldPanelMap.put(code, fieldToPanelMap);
        }

        String fieldID = null;
        List<IQPanel> panelList = null;
        Vector<String> needRemoveFieldVector = new Vector<String>();
        for (int i = 0; i < fieldVector.size(); i++) {
            fieldID = fieldVector.get(i);
            panelList = fieldToPanelMap.get(fieldID);

            if (panelList == null) {
                continue;
            }

            if (panelList.contains(panel)) {
                panelList.remove(panel);
                if (panelList.size() <= 0) {
                    fieldToPanelMap.remove(fieldID);
                    needRemoveFieldVector.add(fieldID);
                }
            }
        }
        if (fieldToPanelMap.size() <= 0)
            codeToFieldPanelMap.remove(code);

        if ((needProcess) && (needRemoveFieldVector.size() > 0)) {
            commandController.unSubscribeCode(code, needRemoveFieldVector, this);
        }
    }

    public String getCode() {
        return currHCode;
    }

    public MedQuarterQuoteHeaderPanel getTopPanel() {
        return headerPanel;
    }

    @Override
    public void clearData() {
        headerPanel.clearData();
        commonDataPanel.clearData();
        bidAskSummaryPanel.clearData();
        transactionPanel.clearData();
    }

    @Override
    public void setColor() {
        headerPanel.setColor();
        commonDataPanel.setColor();
        bidAskSummaryPanel.setColor();
        transactionPanel.setColor();
        this.setBackground(ResManager.getColor("BigTabbedPanelBgColor"));
    }

    @Override
    public void setFont() {
        headerPanel.setFont();
        commonDataPanel.setFont();
        bidAskSummaryPanel.setFont();
        transactionPanel.setFont();
    }

    @Override
    public void setText() {
        headerPanel.setText(); // Newly add line,
        commonDataPanel.setText();
        bidAskSummaryPanel.setText();
        transactionPanel.setText();
    }

    public void setFocus() {
        headerPanel.getTextField().requestFocusInWindow();
        boolean isFocus = headerPanel.getTextField().requestFocusInWindow();
        if (!isFocus || !headerPanel.getTextField().isFocusable()) {
            headerPanel.getTextField().requestFocus();
        }
    }

    public boolean isNeedSetDefaultFocus() {
        return true;
    }

    public Integer getViewPortPosition() {
        return viewPortPosition;
    }

    public void setViewPortPosition(Integer viewPortPosition) {
        this.viewPortPosition = viewPortPosition;
    }

    public JTextField getTextField() {
        return getTopPanel().getTextField();
    };
}
