package com.etnet.ui.portfolio.defaultscreen.test;

import java.util.List;

import com.etnet.storage.struct.DataStruct;

public class TestStruct implements DataStruct {

    List<String> codeList;

    public List<String> getCodeList() {
        return codeList;
    }

    public void setCodeList(List<String> codeList) {
        this.codeList = codeList;
    }
}
