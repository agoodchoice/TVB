package com.etnet.ui.broker.analisisbystock.bean;

import com.etnet.storage.struct.fieldstruct.brokerstruct.SpeStkStruct;
import com.etnet.ui.translog.Util;

public class BrokerTransInfo {

    String brokerCode;

    String brokerName;

    TransInfo flowInfo = new TransInfo();

    public TransInfo getFlowInfo() {
        return flowInfo;
    }

    public void setFlowInfo(TransInfo flowInfo) {
        this.flowInfo = flowInfo;
    }

    public String getBrokerName() {
        return brokerName;
    }

    public void setBrokerName(String brokerName) {
        this.brokerName = brokerName;
    }

    public String getBrokerCode() {
        return brokerCode;
    }

    public void setBrokerCode(String brokerCode) {
        this.brokerCode = brokerCode;
    }

    public void update(SpeStkStruct struct) {
        if (brokerName == null) {
            this.brokerName = Util.getBrokerName(brokerCode);
        }
        flowInfo.update(struct);
    }
}
