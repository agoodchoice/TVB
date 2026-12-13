package com.etnet.ui.broker.analisisbybroker.bean;

import com.etnet.storage.struct.fieldstruct.brokerstruct.SpeBroStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.analisisbystock.bean.TransInfo;
import com.etnet.ui.translog.Util;

public class StockTransInfo {
    String stockCode;

    String stockName;

    TransInfo flowInfo = new TransInfo();

    public String getStockCode() {
        return stockCode;
    }

    public void setStockCode(String stockCode) {
        this.stockCode = stockCode;
    }

    public String getStockName() {
        return stockName;
    }

    public void setStockName(String stockName) {
        this.stockName = stockName;
    }

    public TransInfo getFlowInfo() {
        return flowInfo;
    }

    public void setFlowInfo(TransInfo flowInfo) {
        this.flowInfo = flowInfo;
    }

    public void update(SpeBroStruct struct) {
        if (stockName == null) {
            this.stockName = Util.getSecName(stockCode, ResManager.getLanguage());
        }
        flowInfo.update(struct);
    }
}
