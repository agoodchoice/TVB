package com.etnet.ui.limitalarm.setup.bean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.etnet.commandcontroller.AlertCommand;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.limitalarm.LimitAlarmChecker;
import com.etnet.ui.limitalarm.setup.LimitAlarmSetupTabelModel;
import com.etnet.ui.limitalarm.setup.bean.LimitAlarmConfig.CodeConfig;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;

public class LimitAlarmSetupDataAccess {
    LimitAlarmConfig origConfig;
    List<LimitAlarmConfig.CodeConfig> viewDataList = new ArrayList<LimitAlarmConfig.CodeConfig>(50);
    Map<String, LimitAlarmConfig.CodeConfig> dataMap = new HashMap<String, LimitAlarmConfig.CodeConfig>();
    boolean isPopup = true;
    boolean isSound = true;

    public LimitAlarmSetupDataAccess() {
        origConfig = new LimitAlarmConfig();
        this.resetCodeConfig();
        this.resetOtherConfig();
    }

    public void clearData() {
        viewDataList.clear();
        dataMap.clear();
        lastTimeViewDataListSize = -1;
    }

    public void addStock(String newCode) {
        if (checkAddItem(newCode)) {
            CodeConfig info = new LimitAlarmConfig.CodeConfig();
            info.setCode(newCode);
            viewDataList.add(info);
        }
    }

    public void addIndexFuture(IndexFutStruct istruct) {
        String newcode = IndexFutureUtil.getIndexFutRealCode(istruct);
        if (checkIndexFutAddItem(newcode, istruct.getHSCode())) {
            CodeConfig info = new LimitAlarmConfig.CodeConfig();
            // fix bug 13331, if HSCode is real code , change it to display code.
            String displayCode = istruct.getHSCode();
            if (IndexFutureUtil.realCode2DisplayCode(displayCode) != null) {
                displayCode = IndexFutureUtil.realCode2DisplayCode(istruct.getHSCode());
            }
            info.setCode(newcode);
            viewDataList.add(info);
        }
    }

    public Map<String, List<String>> getCode2ChangeFieldsMap() {
        return code2ChangeFieldsMap;
    }

    private boolean checkIndexFutAddItem(String readCode, String displayCode) {
        if (this.isViewExisted(readCode)) {
            String msg = ResManager.getText("LimitAlarm.setup_tableWarnCodeAlreadyExisted");
            LimitAlarmSetupTabelModel.showMessage(msg.replaceAll("@Sec Code@", displayCode));
            return false;
        }
        if (!IndexFutureUtil.containDisplayCodeOrRealCode(displayCode)) {
            LimitAlarmSetupTabelModel.showMessage(ResManager.getText("LimitAlarm.setup_tableWarnInvalidCode"));
            return false;
        }
        if (viewDataList.size() >= LimitAlarmSetupTabelModel.MAX_ROW) {
            LimitAlarmSetupTabelModel.showMessage(ResManager.getText("LimitAlarm.setup_tableMaxRow")
                    .replaceAll("{num}", String.valueOf(LimitAlarmSetupTabelModel.MAX_ROW)));
            return false;
        }
        return true;
    }

    private boolean checkAddItem(String newCode) {
        if (!Util.validateCode(newCode)) {
            LimitAlarmSetupTabelModel.showMessage(ResManager.getText("LimitAlarm.setup_tableWarnInvalidCode"));
            return false;
        }
        newCode = Util.formatAShareCode(newCode);
        if (this.isViewExisted(newCode)) {
            String msg = ResManager.getText("LimitAlarm.setup_tableWarnCodeAlreadyExisted");
            LimitAlarmSetupTabelModel.showMessage(msg.replaceAll("@Sec Code@", newCode));
            return false;
        }
        if (!StaticDataController.isValidSecCode(newCode) && !StaticDataController.isAShareCode(newCode)) {
            LimitAlarmSetupTabelModel.showMessage(ResManager.getText("LimitAlarm.setup_tableWarnInvalidCode"));
            return false;
        }
        if (viewDataList.size() >= LimitAlarmSetupTabelModel.MAX_ROW) {
            LimitAlarmSetupTabelModel.showMessage(ResManager.getText("LimitAlarm.setup_tableMaxRow")
                    .replaceAll("{num}", String.valueOf(LimitAlarmSetupTabelModel.MAX_ROW)));
            return false;
        }
        return true;
    }

    public LimitAlarmConfig.CodeConfig getViewRowValue(int row) {
        if (viewDataList != null && row < viewDataList.size()) {
            return viewDataList.get(row);
        }
        return null;
    }

    public LimitAlarmConfig.CodeConfig getCodeConfig(String code) {
        LimitAlarmConfig.CodeConfig config = dataMap.get(code);
        if (config == null) {
            return null;
        }
        return cloneSetupInfo(config);
    }

    public List<LimitAlarmConfig.CodeConfig> getViewConfigList() {
        return viewDataList;
    }

    public void setLimitAlarmCodeConfig(List<LimitAlarmConfig.CodeConfig> codeConfigList) {
        // this.origConfig.setConfigList(codeConfigList);
        // clearData();
        // LimitAlarmConfig.CodeConfig codeConfig;
        // int j = 0;
        // for (int i = 0; i < 50; i++)
        // {
        // if (j < codeConfigList.size() && i == codeConfigList.get(j).getOrder())
        // {
        // codeConfig = cloneSetupInfo(codeConfigList.get(j));
        // this.dataMap.put(codeConfig.getCode(), codeConfig);
        // j++;
        // }
        // else
        // {
        // codeConfig = new LimitAlarmConfig.CodeConfig();
        // }
        // codeConfig.setOrder(i);
        // this.viewDataList.add(codeConfig);
        // }

        this.origConfig.setConfigList(codeConfigList);
        this.clearData();
        if (codeConfigList != null) {
            LimitAlarmConfig.CodeConfig tempCodeConfig = null;
            for (LimitAlarmConfig.CodeConfig codeConfig : codeConfigList) {
                tempCodeConfig = cloneSetupInfo(codeConfig);
                this.dataMap.put(tempCodeConfig.getCode(), tempCodeConfig);
                this.viewDataList.add(tempCodeConfig);
            }
        }
    }

    public void resetCodeConfig() {
        setLimitAlarmCodeConfig(AlertCommand.getAlarmCodeConfig());

        if (this.alarmChecker != null) {
            this.alarmChecker.subscribeConfigCode();
        }
    }

    public void resetOtherConfig() {
        boolean[] popupAndSound = AlertCommand.getAlarmPopupAndSound();
        if (popupAndSound != null) {
            this.origConfig.setPopup(popupAndSound[0]);
            this.origConfig.setSound(popupAndSound[1]);
        }
        this.isPopup = this.origConfig.isPopup();
        this.isSound = this.origConfig.isSound();
    }

    public LimitAlarmConfig getOrigConfig() {
        return this.origConfig;
    }

    public LimitAlarmConfig.CodeConfig cloneSetupInfo(LimitAlarmConfig.CodeConfig setupInfo) {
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

    public boolean isViewExisted(String code) {
        for (int i = 0; i < this.viewDataList.size(); i++) {
            if (code.equals(this.viewDataList.get(i).getCode())) {
                return true;
            }
        }
        return false;
    }

    public void modiCodeConfig(LimitAlarmConfig.CodeConfig info) {
        if (info.getCode() == null) {
            return;
        }
    }

    public void removeCodeConfig(LimitAlarmConfig.CodeConfig info) {
        info.setCode(null);
        info.setBid(null);
        info.setAsk(null);
        info.setChange(null);
        info.setPercentChange(null);
        info.setTurnover(null);
        info.setVolume(null);
        info.setQuantityLast(null);
        info.setChange2CallPrice(null);
        info.setMaxLast(null);
        info.setMinLast(null);

        if (info != null) {
            viewDataList.remove(info);
        }
    }

    public boolean storeConfig() {
        boolean storeCodeConfig = storeCodeConfig();
        boolean storeOtherConfig = storePopupAndSound();
        if (storeCodeConfig) {
            resetCodeConfig();
            code2ChangeFieldsMap.clear();
        }
        if (storeOtherConfig) {
            resetOtherConfig();
        }
        return storeCodeConfig && storeOtherConfig;
    }

    public boolean isHaveDataChange() {
        List<AddCodeConfig> updateList = getUpdatedCodeConfigList();
        List<Integer> delOrderList = getDelOrderList();
        if (updateList.size() > 0 || delOrderList.size() > 0 || this.origConfig.isPopup() != isPopup
                || this.origConfig.isSound() != isSound) {
            return true;
        }
        return false;
    }

    public boolean storeCodeConfig() {
        boolean updateCodeConfig = false;
        List<AddCodeConfig> updateList = getUpdatedCodeConfigList();
        if (updateList.size() > 0) {
            updateCodeConfig = AlertCommand.updateAlarmCodeConfig(updateList);
        } else {
            updateCodeConfig = true; // not need to change update
        }
        boolean delCodeConfig = false;
        List<Integer> delOrderList = getDelOrderList();
        if (delOrderList.size() > 0) {
            delCodeConfig = AlertCommand.delAlarmCodeConfig(joinOrder(delOrderList));
        } else {
            delCodeConfig = true; // not data to delete
        }
        return updateCodeConfig && delCodeConfig;
    }

    public boolean storePopupAndSound() {
        Boolean[] needUpdate = new Boolean[2];
        if (this.origConfig.isPopup() == isPopup && this.origConfig.isSound() == isSound) {
            return true;
        }
        needUpdate[0] = isPopup;
        needUpdate[1] = isSound;
        return AlertCommand.updateAlarmPopupAndSound(needUpdate);
    }

    LimitAlarmConfig.CodeConfig emptyConfig = new LimitAlarmConfig.CodeConfig();
    private Map<String, List<String>> code2ChangeFieldsMap = new HashMap<String, List<String>>();
    private int lastTimeViewDataListSize = -1;

    List<AddCodeConfig> getUpdatedCodeConfigList() {
        // List<AddCodeConfig> resultList = new ArrayList<AddCodeConfig>();
        // int j = 0;
        // AddCodeConfig addConfig = null;
        // for (int i = 0; i < this.viewDataList.size(); i++)
        // {
        // if (this.viewDataList.get(i).getCode() == null)
        // {
        // removeCodeConfig(this.viewDataList.get(i));
        // continue;
        // }
        // else if (j < this.origConfig.getConfigList().size() && i ==
        // this.origConfig.getConfigList().get(j).getOrder())
        // {
        // addConfig = getCodeConfigChange(this.origConfig.getConfigList().get(j), this.viewDataList.get(i));
        // if (addConfig != null)
        // {
        // resultList.add(addConfig);
        // }
        //
        // j++;
        // }
        // else
        // {
        // addConfig = getCodeConfigChange(emptyConfig, this.viewDataList.get(i));
        // resultList.add(addConfig);
        // }
        // }
        // return resultList;

        List<AddCodeConfig> resultList = new ArrayList<AddCodeConfig>();
        AddCodeConfig addConfig = null;
        code2ChangeFieldsMap.clear();
        for (int i = 0; i < this.viewDataList.size(); i++) {
            if (i < origConfig.getConfigList().size()) {
                addConfig = getCodeConfigChange(this.origConfig.getConfigList().get(i), this.viewDataList.get(i));
            } else {
                addConfig = getCodeConfigChange(emptyConfig, this.viewDataList.get(i));
            }
            if (addConfig != null) {
                addConfig.setOrder(i);
                resultList.add(addConfig);
            }
        }
        return resultList;
    }

    List<Integer> getDelOrderList() {
        // List<Integer> removeOrderList = new ArrayList<Integer>();
        // for (int i = 0; i < this.origConfig.getConfigList().size(); i++)
        // {
        // if (this.viewDataList.get(this.origConfig.getConfigList().get(i).getOrder()).getCode() == null)
        // {
        // removeOrderList.add(this.origConfig.getConfigList().get(i).getOrder());
        // }
        // }
        // return removeOrderList;

        List<Integer> removeOrderList = new ArrayList<Integer>();
        if (origConfig.getConfigList().size() > viewDataList.size()) {
            for (int i = viewDataList.size(); i < this.origConfig.getConfigList().size(); i++) {
                removeOrderList.add(i);
            }
        }
        return removeOrderList;
    }

    private String joinOrder(List<Integer> list) {
        String str = "";
        for (int i = 0; i < list.size(); i++) {
            if (i == 0) {
                str += (list.get(i).toString());
            } else {
                str += ("," + list.get(i).toString());
            }
        }
        return str;
    }

    public AddCodeConfig getCodeConfigChange(LimitAlarmConfig.CodeConfig orig, LimitAlarmConfig.CodeConfig now) {
        boolean isChanged = false;
        AddCodeConfig result = new AddCodeConfig();
        List<String> changeField = new ArrayList<String>();
        result.setOrder(now.getOrder());
        if (!equalsStr(orig.getCode(), now.getCode())) {
            result.setCode(now.getCode());
            isChanged = true;
        }

        if (!equalsDouble(orig.getBid(), now.getBid())) {
            result.setBid(now.getBid() == null ? "" : now.getBid().toString());
            if (now.getBid() != null) {
                changeField.add(ResManager.getFieldID("bid"));
            }
            isChanged = true;
        }
        if (!equalsDouble(orig.getAsk(), now.getAsk())) {
            result.setAsk(now.getAsk() == null ? "" : now.getAsk().toString());
            if (now.getAsk() != null) {
                changeField.add(ResManager.getFieldID("ask"));
            }
            isChanged = true;
        }
        if (!equalsDouble(orig.getChange(), now.getChange())) {
            result.setChange(now.getChange() == null ? "" : now.getChange().toString());
            if (now.getChange() != null) {
                changeField.add(ResManager.getFieldID("change"));
            }
            isChanged = true;
        }
        if (!equalsDouble(orig.getPercentChange(), now.getPercentChange())) {
            result.setPercentChange(now.getPercentChange() == null ? "" : now.getPercentChange().toString());
            if (now.getPercentChange() != null) {
                changeField.add(ResManager.getFieldID("perChange"));
            }
            isChanged = true;
        }
        if (!equalsLong(orig.getVolume(), now.getVolume())) {
            result.setVolume(now.getVolume() == null ? "" : now.getVolume().toString());
            if (now.getVolume() != null) {
                changeField.add(ResManager.getFieldID("volume"));
            }
            isChanged = true;
        }
        if (!equalsLong(orig.getTurnover(), now.getTurnover())) {
            result.setTurnover(now.getTurnover() == null ? "" : now.getTurnover().toString());
            if (now.getTurnover() != null) {
                changeField.add(ResManager.getFieldID("turnover"));
            }
            isChanged = true;
        }
        if (!equalsLong(orig.getQuantityLast(), now.getQuantityLast())) {
            result.setQuantityLast(now.getQuantityLast() == null ? "" : now.getQuantityLast().toString());
            if (now.getQuantityLast() != null) {
                changeField.add(ResManager.getFieldID("transQueue"));
            }
            isChanged = true;
        }
        if (!equalsDouble(orig.getChange2CallPrice(), now.getChange2CallPrice())) {
            result.setChange2CallPrice(now.getChange2CallPrice() == null ? "" : now.getChange2CallPrice().toString());
            if (now.getChange2CallPrice() != null) {
                changeField.add(ResManager.getFieldID("PerChgToCallPrice"));
            }
            isChanged = true;
        }
        if (!equalsDouble(orig.getMaxLast(), now.getMaxLast())) {
            result.setMaxLast(now.getMaxLast() == null ? "" : now.getMaxLast().toString());
            if (now.getMaxLast() != null) {
                changeField.add(ResManager.getFieldID("nominal"));
            }
            isChanged = true;
        }
        if (!equalsDouble(orig.getMinLast(), now.getMinLast())) {
            result.setMinLast(now.getMinLast() == null ? "" : now.getMinLast().toString());
            if (!changeField.contains(ResManager.getFieldID("nominal"))) {
                if (now.getMinLast() != null) {
                    changeField.add(ResManager.getFieldID("nominal"));
                }
            }
            isChanged = true;
        }
        code2ChangeFieldsMap.put(orig.getCode(), changeField);
        if (isChanged) {
            return result;
        }
        return null;
    }

    public boolean isSound() {
        if (this.origConfig != null) {
            return this.origConfig.isSound();
        }
        return this.isSound;
    }

    public void setSound(boolean isSound) {
        this.isSound = isSound;
    }

    public boolean isPopup() {
        if (this.origConfig != null) {
            return this.origConfig.isPopup();
        }
        return this.isPopup;
    }

    public void setPopup(boolean isPopup) {
        this.isPopup = isPopup;
    }

    public boolean equalsStr(String str1, String str2) {
        if (str1 == null) {
            return str2 == null;
        }
        return str1.equals(str2);
    }

    public boolean equalsDouble(Double d1, Double d2) {
        if (d1 == null) {
            return d2 == null;
        }
        if (d2 == null) {
            return false;
        }
        return d1.doubleValue() == d2.doubleValue();
    }

    public boolean equalsLong(Long d1, Long d2) {
        if (d1 == null) {
            return d2 == null;
        }
        if (d2 == null) {
            return false;
        }
        return d1.doubleValue() == d2.doubleValue();
    }

    public int getRowCount() {
        return viewDataList.size();
    }

    public Map<String, LimitAlarmConfig.CodeConfig> getDataMap() {
        return dataMap;
    }

    LimitAlarmChecker alarmChecker;

    public void setDataUser(LimitAlarmChecker alarmChecker) {
        this.alarmChecker = alarmChecker;
    }

}
