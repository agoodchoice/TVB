package com.etnet.ui.futures.futurespricedepth.bean;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.etnet.client.Parameters;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.FutureDepthMap;
import com.etnet.storage.struct.fieldstruct.FutureDepthStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.futures.futuresquotation.bean.FuturesQuotationDataAccess;

public class DepthDataAccess extends FuturesQuotationDataAccess {

    boolean needUnderBorder = false;

    // Edited By Kenneth, For AHFT v6.9
    private boolean showAHFT = false;

    public boolean getShowAHFT() {
        // System.err.println("Stephen: DepthDataAccess: test pt 222*******");
        // System.err.println("DepthDataAccess: isShowAHFT in DataAccess="+this.showAHFT);
        return this.showAHFT;
    }

    public void setShowAHFT(boolean showAHFT) {
        this.showAHFT = showAHFT;
    }

    // End Edited

    public boolean getNeedUnderBorder() {
        return needUnderBorder;
    }

    public void setNeedUnderBorder(boolean needUnderBorder) {
        this.needUnderBorder = needUnderBorder;
    }

    final static String futureDepthFieldid;
    static {
        ResManager rm = ResManager.getInstance();
        futureDepthFieldid = rm.getFieldID("FutureQueue");
    }

    boolean futureDepthSubscribed = false;

    public void requestCurrentMonth(Screen screen) {
        if (currentMonth != null && !currentMonth.equals("") && !futureDepthSubscribed) {
            screen.getCommandController().subscribeCode(currentMonth, futureDepthFieldid, screen);
            futureDepthSubscribed = true;

            if (DEBUGMODE) {
                System.err.println("subscribe in DepthDataAccess, " + "currentMonth:" + currentMonth
                        + "  futureDepthFieldid:" + futureDepthFieldid);
            }

            String curmonth = currentMonth.substring(currentMonth.indexOf(".") + 1);
            int index = monthList.indexOf(curmonth);
            if (index == monthList.size() - 1) {
                nextMonth = null;
            } else {
                nextMonth = monthList.get(index + 1);
            }
        }
    }

    int currentMonthIndex = 0;

    public int getCurrentMonthIndex() {
        return currentMonthIndex;
    }

    public void closeFutureDepthRequest(Screen screen) {
        if (futureDepthSubscribed && currentMonth != null && !currentMonth.equals("")) {
            List<String> tempList = new ArrayList<String>();
            tempList.add(futureDepthFieldid);
            screen.getCommandController().unSubscribeCode(currentMonth, tempList, screen);

            if (DEBUGMODE) {
                System.err.println("unsubscribe in DepthDataAccess, " + "currentMonth:" + currentMonth
                        + "  futureDepthFieldid:" + futureDepthFieldid);
            }
            futureDepthSubscribed = false;
            depthDataList.clear();
            depthDataUpdated = false;
        }
    }

    public void updateData(QuoteQueue queue) {
        for (int i = 0; i < queue.size(); i++) {
            QuoteStruct struct = queue.getStruct(i);
            updateData(struct);
            if (struct.getFieldValueMap().containsKey(futureDepthFieldid)) {
                updateDepthData(struct);
            }
        }
    }

    List<DepthInfo> depthDataList = new ArrayList<DepthInfo>();

    private boolean depthDataUpdated = false;

    public void updateDepthData(QuoteStruct struct) {
        String code = struct.getCode();
        if (currentMonth.equals(code)) {
            Map<String, Object> map = struct.getFieldValueMap();
            depthDataUpdated = true;
            FutureDepthMap value = (FutureDepthMap) map.get(futureDepthFieldid);
            if (value != null) {
                if (depthDataList.size() < 9) {
                    depthDataList.add(null);
                    depthDataList.add(null);
                    depthDataList.add(null);
                    depthDataList.add(null);
                    depthDataList.add(null);
                    depthDataList.add(null);
                    depthDataList.add(null);
                    depthDataList.add(null);
                    depthDataList.add(null);
                }
                for (int i = 1; i < 10; i++) {
                    FutureDepthStruct depthStruct = value.getStruct(Integer.toString(i));
                    if (depthStruct != null) {
                        DepthInfo info = depthDataList.get(i - 1);
                        if (info == null)
                            info = new DepthInfo();
                        info.update(depthStruct);
                        depthDataList.set(i - 1, info);
                    }
                }
                if (Parameters.isTestModel) {
                    for (int i = 5; i < 10; i++) {
                        DepthInfo tempInfo = new DepthInfo();
                        tempInfo.setAskPrice(i + "");
                        tempInfo.setAskQty(i + "");
                        tempInfo.setBidPrice(i + "");
                        tempInfo.setBidQty(i + "");
                        tempInfo.setAskPrice(i + "");
                        depthDataList.set(i - 1, tempInfo);
                    }
                }
            }
        }
    }

    public DepthInfo getDepthData(int row) {
        if (depthDataList != null && row < depthDataList.size())
            return depthDataList.get(row);
        return null;
    }

    public String getCurrentMonth() {
        return currentMonth;
    }

    public void setCurrentMonth(String currentMonth, Screen screen) {
        closeFutureDepthRequest(screen);
        if (currentMonth != null && !currentMonth.equals("")) {
            // this.currentMonth = this.getUnderlyingInfo().getName() + "." + currentMonth;
            // List<String> monthList = this.getMonthCodeList();
            // for (int i = 0; i < monthList.size(); i++) {
            // if (this.currentMonth.equals(monthList.get(i))) {
            // currentMonthIndex = i;
            // break;
            // }
            // }
            // this.currentMonth = this.getUnderlyingInfo().getName() + "." + currentMonth;
            List<String> monthList = this.getMonthCodeList();
            for (int i = 0; i < monthList.size(); i++) {
                if (monthList.get(i).contains(currentMonth)) {
                    currentMonthIndex = i;
                    break;
                }
            }
            this.currentMonth = monthCodeList.get(currentMonthIndex);
        } else {
            currentMonthIndex = 0;
        }
    }

    public boolean isDepthDataUpdated() {
        return depthDataUpdated;
    }

    public void setDepthDataUpdated(boolean depthDataUpdated) {
        this.depthDataUpdated = depthDataUpdated;
    }
}
