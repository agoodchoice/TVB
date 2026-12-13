package com.etnet.storage.struct;

import java.util.List;
import java.util.Vector;

/**
 * @classname : SortStruct.java
 * @author : Chris
 * @version :
 * @date : 2009-12-24
 */

public class SortStruct implements DataStruct {

    private int seqNo;
    private int listSize;
    List<String> codeList = new Vector();

    public void setCodeList(List<String> codeList) {
        this.codeList = codeList;
    }

    public List<String> getList() {
        return this.codeList;
    }

    public int getSeqNo() {
        return seqNo;
    }

    public void setSeqNo(int seqNo) {
        this.seqNo = seqNo;
    }

    public int size() {
        if (codeList == null)
            return 0;
        else
            return codeList.size();
    }

    public void setListSize(int listSize) {
        this.listSize = listSize;
    }

    public int getListSize() {
        return this.listSize;
    }
}
