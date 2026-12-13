package com.etnet.ui.limitalarm.report.bean;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.limitalarm.AlarmReportAddedListener;
import com.etnet.ui.limitalarm.report.ReadedChangeListener;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;

public class LimitAlarmReportDataAccess {

    private static int defaultListSize = 1000;
    private LimitAlarmReportList limitAlarmReportList = new LimitAlarmReportList(defaultListSize);
    private LimitAlarmReportList showLimitAlarmReportList = limitAlarmReportList;
    private LimitAlarmReportList tempLimitAlarmList = new LimitAlarmReportList(defaultListSize);

    public int getRowCount() {
        return showLimitAlarmReportList.size();
    }

    public synchronized LimitAlarmReport getData(int rowIndex) {
        if (rowIndex < showLimitAlarmReportList.size()) {
            return showLimitAlarmReportList.get(rowIndex);
        }
        return null;
    }

    public synchronized void addReport(LimitAlarmReport report) {
        boolean hasActiveListener = false;
        limitAlarmReportList.add(report);
        if (isFiltering && filterRules(report, this.filterString)) {
            this.showLimitAlarmReportList.add(report);
        }
        for (int i = 0; i < alarmAddedListenerList.size(); i++) {
            alarmAddedListenerList.get(i).reportAdded(report);
            if (alarmAddedListenerList.get(i).isActive()) {
                hasActiveListener = true;
            }
        }
        if (hasActiveListener) {
            setUnread(false);
        } else {
            setUnread(true);
        }
    }

    boolean hasUnread = false;

    public void setUnread(boolean hasUnread) {
        if (this.hasUnread == hasUnread) {
            return;
        }
        this.hasUnread = hasUnread;
        for (int i = 0; i < readedChangeListenerList.size(); i++) {
            readedChangeListenerList.get(i).readed_changed(hasUnread);
        }
    }

    public boolean hasUnread() {
        return hasUnread;
    }

    ArrayList<ReadedChangeListener> readedChangeListenerList = new ArrayList<ReadedChangeListener>();

    public void addReadedChangeListener(ReadedChangeListener readedChangeListener) {
        this.readedChangeListenerList.add(readedChangeListener);
    }

    ArrayList<AlarmReportAddedListener> alarmAddedListenerList = new ArrayList<AlarmReportAddedListener>();
    private boolean isFiltering;
    private String filterString;

    public void addAlarmAddedListener(AlarmReportAddedListener alarmAddedListener) {
        alarmAddedListenerList.add(alarmAddedListener);
    }

    private static class LimitAlarmReportList {
        private int maxSize;
        private List<LimitAlarmReport> list = new LinkedList<LimitAlarmReport>();

        public LimitAlarmReportList(int maxSize) {
            this.maxSize = maxSize;
        }

        public void add(LimitAlarmReport info) {
            if (list.size() < maxSize) {
                list.add(info);
                return;
            }
            list.remove(0);
            list.add(info);
        }

        public synchronized LimitAlarmReport get(int i) {
            return list.get(list.size() - 1 - i);
        }

        public int size() {
            return list.size();
        }

        public List<LimitAlarmReport> getList() {
            return list;
        }

        public synchronized void clear() {
            list.clear();
        }
    }

    public synchronized void showAllReportData() {
        isFiltering = false;
        filterString = "";
        this.showLimitAlarmReportList = this.limitAlarmReportList;
    }

    public synchronized void filterData(String text) {
        if (filterString != null && filterString.equals(text)) {
            return;
        }
        isFiltering = true;
        filterString = text;
        tempLimitAlarmList.clear();
        this.showLimitAlarmReportList = this.tempLimitAlarmList;
        for (int i = 0; i < limitAlarmReportList.size(); i++) {
            LimitAlarmReport report = limitAlarmReportList.getList().get(i);
            if (filterRules(report, text)) {
                this.showLimitAlarmReportList.add(report);
            }
        }
    }

    private boolean filterRules(LimitAlarmReport report, String filter) {
        boolean result = false;
        if (Util.validateCode(filter)) {
            String code = filter;
            if (!StaticDataController.isAShareCode(filter)) {
                code = Util.codeTrim(filter);
            }
            if (code.equals(report.getCode())) {
                result = true;
            }
        } else if (IndexFutureUtil.containDisplayCodeOrRealCode(report.getCode())) {
            if (report.getCode().equals(filter.toUpperCase())) {
                result = true;
            }
        } else {
            if (report.getCode().indexOf(filter.toUpperCase()) > -1) {
                result = true;
            }
        }
        return result;
    }

    public synchronized void clearRecords(String text) {
        filterString = "";
        tempLimitAlarmList.clear();
        this.showLimitAlarmReportList = this.tempLimitAlarmList;
        LimitAlarmReportList limitAlarmReportListTemp = new LimitAlarmReportList(defaultListSize);
        for (int i = 0; i < limitAlarmReportList.size(); i++) {
            LimitAlarmReport report = limitAlarmReportList.getList().get(i);
            if (!filterRules(report, text)) {
                this.showLimitAlarmReportList.add(report);
                limitAlarmReportListTemp.add(report);
            }
        }
        limitAlarmReportList = limitAlarmReportListTemp;
    }

    public synchronized void clearAllRecords() {
        showLimitAlarmReportList.clear();
        limitAlarmReportList.clear();
        tempLimitAlarmList.clear();
    }
}
