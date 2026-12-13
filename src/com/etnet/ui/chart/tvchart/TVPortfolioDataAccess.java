package com.etnet.ui.chart.tvchart;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import javax.swing.Timer;

import com.etnet.client.AccessRightController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;

public class TVPortfolioDataAccess {

    private Screen screen;
    private List<TVBPortfolioDataInfo> dataInfoList = new LinkedList<TVBPortfolioDataInfo>();
    //private Map<String, TVBPortfolioDataInfo> codeToDataInfoMap = new HashMap<String, TVBPortfolioDataInfo>();
    private List<String> fieldList = new ArrayList<String>();
    private final String SAVA_CODE_LOCAl_PATH;
    private Timer flashTableTimer = new Timer(1000, new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            checkFlashTime();
        }
    });
    private TVPortfolioTableModel model;
    private long panelType;

    public TVPortfolioDataAccess(Screen screen, long panelType) {
        this.panelType = panelType;
        this.screen = screen;
        SAVA_CODE_LOCAl_PATH = new StringBuilder().append(TVDynamicTabController.TVB_SAVE_BASE_PATH)
                .append("portfolio").append(File.separator).append("profolio_").append(this.panelType)
                .append(".setting").toString();
        initField();
        initDataList();
    }

    private void initDataList() {
        dataInfoList.clear();
        for (int i = 0; i < TVPortfolioTableModel.MAX_ROW; i++) {
            dataInfoList.add(new TVBPortfolioDataInfo());
        }
    }

    protected synchronized void checkFlashTime() {
        for (int i = 0; i < dataInfoList.size(); i++) {
            TVBPortfolioDataInfo info = this.dataInfoList.get(i);
            long currentTime = System.currentTimeMillis();
            if (info.isFlash() && info.getFlashBeginTime() != null && currentTime - info.getFlashBeginTime() >= 2000) {
                info.clearFlash();
                model.fireTableCellUpdated(i, 2);
                model.fireTableCellUpdated(i, 3);
                model.fireTableCellUpdated(i, 4);
            }
        }
    }

    private void initField() {
        fieldList.add(ResManager.getFieldID("code"));
        fieldList.add(ResManager.getFieldID("nameTChi"));
        fieldList.add(ResManager.getFieldID("nameSChi"));
        fieldList.add(ResManager.getFieldID("nameEng"));
        fieldList.add(ResManager.getFieldID("nominal"));
        fieldList.add(ResManager.getFieldID("change"));
        fieldList.add(ResManager.getFieldID("perChange"));
    }

    @SuppressWarnings("unchecked")
    public void getDataFromServer() {
        try {
            List<Object> objList = TVFileUtil.getObjectsFromFile(SAVA_CODE_LOCAl_PATH);
            if (objList != null && objList.size() > 0) {
                List<String> codesList = (List<String>) objList.get(0);
                for (int i = 0; i < codesList.size(); i++) {
                	String code  =codesList.get(i);
                	if(code != null) {
                        if(code.startsWith("SH.") && !AccessRightController.getInstance().isHaveSHShareAccessRight()) {
                        	code = code.replaceAll("SH.", "");
                        }else if(code.startsWith("SZ.") && !AccessRightController.getInstance().isHaveSZShareAccessRight()) {
                        	code = code.replaceAll("SZ.", "");
                        }
                	}
                	addCode(code, i);
                }
            }
        } catch (IOException e) {
             e.printStackTrace();
        }
    }

    public synchronized void addCode(String code, int row) {
        TVBPortfolioDataInfo info = this.dataInfoList.get(row);
        info.setCode(code);
        if (!"".equals(code)) {
            this.sendRequest(code);
        }
    }

    public synchronized void removeCode(int row) {
        if (row < this.dataInfoList.size()) {
            String oldCode = this.dataInfoList.get(row).getCode();
            if (!containCode(oldCode)) {
                stopRequest(oldCode);
            }
            this.dataInfoList.get(row).clearData();
        }
    }

    public TVBPortfolioDataInfo getDataInfoAccordingToRowIndex(int row) {
        if (row < this.dataInfoList.size()) {
            return this.dataInfoList.get(row);
        }
        return null;
    }

    public int getDataCount() {
        return this.dataInfoList.size();
    }

    public void clearData() {
        if (flashTableTimer.isRunning()) {
            flashTableTimer.stop();
            clearFlashFlag();
        }
        for (int i = 0; i < this.dataInfoList.size(); i++) {
            this.dataInfoList.get(i).clearData();
        }
    }

    public void deleteCodeFile() {
        TVFileUtil.deletFile(this.SAVA_CODE_LOCAl_PATH);
    }

    public void update(DataStruct dataStruct) {
        if (dataStruct instanceof QuoteQueue) {
            if (ResManager.isUpdateIndicate() && !this.flashTableTimer.isRunning()) {
                flashTableTimer.start();
            } else if (!ResManager.isUpdateIndicate() && this.flashTableTimer.isRunning()) {
                flashTableTimer.stop();
                clearFlashFlag();
            }
            QuoteQueue value = (QuoteQueue) dataStruct;
            QuoteStruct quoteStruct = value.getStruct(0);
            String updateCode = quoteStruct.getCode();
            int decimal = 3;
            if (IndexFutureUtil.containDisplayCodeOrRealCode(updateCode)) {
                Integer tmpDecial = IndexFutureUtil.getFutureDecimal(updateCode);
                if (tmpDecial == null) {
                    tmpDecial = 2;
                }
                decimal = tmpDecial;
                updateCode = IndexFutureUtil.realCode2DisplayCode(updateCode);
            }
            for (int i = 0; i < this.dataInfoList.size(); i++) {
                TVBPortfolioDataInfo dataInfo = this.dataInfoList.get(i);
                if (updateCode.equals(dataInfo.getCode())) {
                    Map<String, Object> fieldValueMap = quoteStruct.getFieldValueMap();
                    Object temp = fieldValueMap.get(ResManager.getFieldID("code"));
                    if (temp != null && Util.validateCode(Util.getDisCode(temp.toString()))) {
                        dataInfo.setCode(temp.toString());
                    }

                    temp = fieldValueMap.get(ResManager.getFieldID("nameTChi"));
                    if (temp != null) {
                        dataInfo.setTcName((String) temp);
                    }

                    temp = fieldValueMap.get(ResManager.getFieldID("nameSChi"));
                    if (temp != null) {
                        dataInfo.setScName((String) temp);
                    }

                    temp = fieldValueMap.get(ResManager.getFieldID("nameEng"));
                    if (temp != null) {
                        dataInfo.setEnName((String) temp);
                    }

                    temp = fieldValueMap.get(ResManager.getFieldID("nominal"));
                    if (temp != null && !temp.toString().equals("")) {
                        if (ResManager.isUpdateIndicate() && this.flashTableTimer.isRunning()) {
                            String oldNominalStr = dataInfo.getNominal();
                            if (oldNominalStr != null) {
                                double oldNominalValue = Double.parseDouble(oldNominalStr.replaceAll(",", ""));
                                if ((Double) temp > oldNominalValue) {
                                    dataInfo.setUp(true);
                                    dataInfo.setFlash(true);
                                } else if ((Double) temp < oldNominalValue) {
                                    dataInfo.setUp(false);
                                    dataInfo.setFlash(true);
                                }
                            }
                        }
                        dataInfo.setNominal(Util.highAccuracyPercentFormat((Double) temp, decimal));
                    }

                    temp = fieldValueMap.get(ResManager.getFieldID("perChange"));
                    if (temp != null && !temp.toString().equals("")) {
                        dataInfo.setChangePercent(Util.highAccuracyPercentFormat((Double) temp / 100, 2, true, true));
                    }

                    temp = fieldValueMap.get(ResManager.getFieldID("change"));
                    if (temp != null && !temp.toString().equals("")) {
                        dataInfo.setChange(Util.highAccuracyPercentFormat((Double) temp / 100, 3, true, false));
                    }
                }
            }
        }
    }

    private void clearFlashFlag() {
        for (int i = 0; i < dataInfoList.size(); i++) {
            TVBPortfolioDataInfo info = this.dataInfoList.get(i);
            if (info.isFlash()) {
                info.clearFlash();
            }
        }
        this.model.fireTableDataChanged();
    }

    public void sendRequest(String code) {
        String realCode = code;
        if (IndexFutureUtil.containDisplayCodeOrRealCode(code)) {
            realCode = IndexFutureUtil.getIndexFutRealCode(IndexFutureUtil.displayCode2IndexFutStruct(code));
        }
        if (realCode == null || realCode.equals("")) {
            return;
        }
        this.screen.getCommandController().subscribeCode(realCode, this.fieldList, screen);
    }

    public void stopRequest(String oldCode) {
        if (oldCode == null || oldCode.equals("")) {
            return;
        }
        this.screen.getCommandController().unSubscribeCode(oldCode, this.fieldList, screen);
    }

    public boolean containCode(String code) {
        for (int i = 0; i < this.dataInfoList.size(); i++) {
            String tempCode = this.dataInfoList.get(i).getCode();
            if (tempCode != null && tempCode.equals(code)) {
                return true;
            }
        }
        return false;
    }

    public void changeCode(int row, String newCode) {
        if (row < this.dataInfoList.size()) {
            TVBPortfolioDataInfo info = this.dataInfoList.get(row);
            info.setCode(newCode);
        }
    }

    public void inactive() {
        for (int i = 0; i < this.dataInfoList.size(); i++) {
            if (!"".equals(this.dataInfoList.get(i).getCode())) {
                this.stopRequest(this.dataInfoList.get(i).getCode());
            }
        }
    }

    public boolean saveCodeToServer(int index, String newCode) {
        List<String> codesList = new LinkedList<String>();
        for (int i = 0; i < this.dataInfoList.size(); i++) {
            if (i == index) {
                codesList.add(newCode);
            } else {
                codesList.add(this.dataInfoList.get(i).getCode());
            }
        }
        return TVFileUtil.saveObjectToFile(codesList, SAVA_CODE_LOCAl_PATH, false);
    }

    public void setModel(TVPortfolioTableModel model) {
        this.model = model;
    }

    public int getFirstNullRow() {
        for (int i = 0; i < this.dataInfoList.size(); i++) {
            if (this.dataInfoList.get(i).getCode() == null || "".equals(this.dataInfoList.get(i))) {
                return i;
            }
        }
        return -1;
    }

}

class TVBPortfolioDataInfo {
    private String code;
    private String tcName;
    private String scName;
    private String enName;
    private String change;
    private String changePercent;
    private String nominal;
    private String oldNominal;
    private boolean isFlash;
    private boolean isUp;
    private Long flashBeginTime;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        if (ResManager.getLanguage() == ResManager.TC && !"".equals(this.tcName)) {
            return this.tcName;
        } else if (ResManager.getLanguage() == ResManager.SC && !"".equals(this.scName)) {
            return this.scName;
        }
        return this.enName;
    }

    public String getChangePercent() {
        return changePercent;
    }

    public void setChangePercent(String changePercent) {
        this.changePercent = changePercent;
    }

    public String getOldNominal() {
        return oldNominal;
    }

    public void setOldNominal(String oldNominal) {
        this.oldNominal = oldNominal;
    }

    public String getNominal() {
        return nominal;
    }

    public Long getFlashBeginTime() {
        return flashBeginTime;
    }

    public void clearFlash() {
        this.isFlash = false;
        this.isUp = false;
        this.flashBeginTime = null;
    }

    public void setFlashBeginTime(Long flashBeginTime) {
        this.flashBeginTime = flashBeginTime;
    }

    public void setNominal(String nominal) {
        this.nominal = nominal;
    }

    public boolean isFlash() {
        return isFlash;
    }

    public void setFlash(boolean isFlash) {
        this.isFlash = isFlash;
    }

    public boolean isUp() {
        return isUp;
    }

    public void setUp(boolean isUp) {
        this.isUp = isUp;
    }

    public String getTcName() {
        return tcName;
    }

    public void setTcName(String tcName) {
        this.tcName = tcName;
    }

    public String getChange() {
        return change;
    }

    public void setChange(String change) {
        this.change = change;
    }

    public String getScName() {
        return scName;
    }

    public void setScName(String scName) {
        this.scName = scName;
    }

    public String getEnName() {
        return enName;
    }

    public void setEnName(String enName) {
        this.enName = enName;
    }

    public void clearData() {
        this.code = null;
        this.tcName = null;
        this.scName = null;
        this.enName = null;
        this.changePercent = null;
        this.nominal = null;
        this.change = null;
        this.oldNominal = null;
    }

}
