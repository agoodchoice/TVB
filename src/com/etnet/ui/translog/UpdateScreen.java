package com.etnet.ui.translog;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.Vector;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.singlequote.HeaderPanel;

public class UpdateScreen extends Screen {
    private boolean isActive = false;
    HeaderPanel headerPanel;
    private Screen outterScreen;

    public void active(String code) {
        if (isActive) {
            return;
        }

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
            // codeToFieldPanelMap.clear();
            // changeSecCode(code);
        }
        isActive = true;

        this.setFocus();
    }

    public void inactive() {
        if (isActive == false) {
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
        isActive = false;
    }

    public void update(DataStruct dataStruct) {
        if (dataStruct instanceof QuoteQueue) {
            QuoteQueue quoteQueue = (QuoteQueue) dataStruct;
            QuoteStruct struct;
            for (int i = 0; i < quoteQueue.size(); i++) {
                struct = quoteQueue.getStruct(i);
                if (struct == null) {
                    continue;
                }

                String code = struct.getCode();

                Map<String, List<IQPanel>> fieldToPanelMap = null;
                fieldToPanelMap = codeToFieldPanelMap.get(code);
                if ((fieldToPanelMap == null) || (fieldToPanelMap.size() <= 0)) {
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

                    panelList = fieldToPanelMap.get(key);
                    if (panelList != null)
                        for (int j = 0; j < panelList.size(); j++) {
                            panel = (IQPanel) panelList.get(j);
                            if (panel != null) {
                                panel.refresh(key, value);
                            }
                        }
                }
            }
        }
    }

    String code;

    public void changeSecCode(String newCode) {
        outterScreen.changeSecCode(newCode);
        // testChangeCode();
    }

    Thread t;
    boolean threadKeeping = true;

    public void setThreadKeeping(boolean flag) {
        threadKeeping = flag;
    }

    public void testChangeCode() {
        final String[] testCode = { "1398", "1288", "5", "13", "39", "941", "16", "688", "175", "2823", "2628", "1211",
                "700", "883", "2600", "1109", "3988", "2388", "985" };
        if (t == null) {
            t = new Thread(new Runnable() {
                public void run() {
                    int temp = 0;
                    while (threadKeeping) {
                        try {
                            Thread.sleep(300);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        String code = testCode[temp];
                        outterScreen.changeSecCode(code);
                        // outterScreen.changeSecCode(Integer.toString(temp));
                        temp++;
                        if (temp == testCode.length)
                            temp = 0;
                    }
                }
            });
            t.start();
        }

    }

    public void changeCode(String newCode) {
        if ((newCode == null) || (newCode.trim().equals(""))) {
            System.err.println("[" + this.getClass().getSimpleName() + "] invalid security code !");
            return;
        }

        if (newCode.equalsIgnoreCase(code)) {
            // System.out.println("[" + this.getClass().getSimpleName() +
            // "] same security code !");
            // return;
        }

        if (StaticDataController.isAShareCode(newCode)) {
            code = Util.formatAShareCode(newCode);
            currIndustryCode = StaticDataController.getAShareIndustryCode(code);
        } else {
            code = newCode;
            currIndustryCode = StaticDataController.getIndustryCode(newCode);
        }

        /* remove request */
        Set<String> keySet = codeToFieldPanelMap.keySet();
        Iterator<String> iter = keySet.iterator();
        while (iter.hasNext()) {
            String code = (String) iter.next();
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

            commandController.unSubscribeCode(code, fieldVector, this);
        }
        codeToFieldPanelMap.clear();

        this.clearData();

        // register field id everytime may cause slowly of change code
        headerPanel.changeSecCode(code);
        headerPanel.regFieldsToScreen(false);

        /* add request */
        keySet = codeToFieldPanelMap.keySet();
        iter = keySet.iterator();
        while (iter.hasNext()) {
            String code = (String) iter.next();
            if ((code == null) || (code.trim().equalsIgnoreCase(""))) {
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

            commandController.subscribeCode(code, fieldVector, this);
        }

        // IQClient.getInstance().getIqController().setActiveSecCode(newCode);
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
            // remove request
            commandController.unSubscribeCode(code, needRemoveFieldVector, this);
        }
    }

    public HeaderPanel getHeaderPanel() {
        return headerPanel;
    }

    public void setHeaderPanel(HeaderPanel headerPanel) {
        this.headerPanel = headerPanel;
    }

    public String getCode() {
        return code;
    }

    private String currIndustryCode = "";

    public String getIndustryCode() {
        return currIndustryCode;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Screen getOutterScreen() {
        return outterScreen;
    }

    public void setOutterScreen(Screen outterScreen) {
        this.outterScreen = outterScreen;
    }
}
