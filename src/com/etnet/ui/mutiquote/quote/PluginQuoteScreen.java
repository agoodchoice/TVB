package com.etnet.ui.mutiquote.quote;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.Vector;

import javax.swing.SwingUtilities;

import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.PluginScreen;

public abstract class PluginQuoteScreen extends PluginScreen {
    protected String currHCode = "";
    protected String currACode = "";
    protected String currUnderlyingCode = "";
    protected String currIndustryCode = "";

    public String getIndustryCode() {
        return currIndustryCode;
    }

    public String getUnderlyingCode() {
        return currUnderlyingCode;
    }

    public String getRelatedACode() {
        return currACode;
    }

    public String getCode() {
        return currHCode;
    }

    @Override
    public void active(String code) {
        if (isActive()) {
            return;
        }
        this.setActive(true);
        if ((code == null) || (code.trim().equals(""))) {
            Set<String> keySet = codeToFieldPanelMap.keySet();
            Iterator<String> iter = keySet.iterator();
            while (iter.hasNext()) {
                String cd = iter.next();
                Map<String, List<IQPanel>> fieldToPanelMap = codeToFieldPanelMap.get(cd);
                Vector<String> fieldVector = new Vector<String>(fieldToPanelMap.keySet());
                commandController.subscribeCode(cd, fieldVector, this);
            }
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

                        // if(value == null) // TODO
                        // {
                        // return;
                        // }

                        List<String> testLst = new ArrayList<String>();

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

    public IQViewPort getViewPort() {
        return viewPort;
    }

    public void setViewPort(IQViewPort viewPort) {
        this.viewPort = viewPort;
    }
}
