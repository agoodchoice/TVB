package com.etnet.ui.limitalarm;

import com.etnet.ui.chart.IndexFutStruct;

public interface LimitAlarmComboBoxUpdate {

    void addStock(String code, boolean isCallByPinYin);

    void addIndexFuture(IndexFutStruct info);

    void textFieldRemoveUpdate(String text);

    void texFieldInsertUpdate(String text);

}
