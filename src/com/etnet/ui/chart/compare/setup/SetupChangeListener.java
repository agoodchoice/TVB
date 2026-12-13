package com.etnet.ui.chart.compare.setup;

import java.util.List;

import com.etnet.ui.chart.compare.bean.CodeInfo;
import com.etnet.ui.chart.compare.bean.DataTypeInfo;

public interface SetupChangeListener {

    public void stateChange(DataTypeInfo dataTypeInfo, List<CodeInfo> codeList);
}
