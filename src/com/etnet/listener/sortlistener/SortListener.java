package com.etnet.listener.sortlistener;

import java.util.List;
import java.util.Map;

import com.etnet.storage.struct.SortStruct;
import com.etnet.ui.comm.Screen;

public class SortListener {

    private static SortListener sortListener;

    Map<String, Screen> seqScreenMap;

    private SortListener() {

    }

    public static SortListener getInstance() {
        if (sortListener == null) {
            sortListener = new SortListener();
        }
        return sortListener;
    }

    public void inform(String seqNo, List<String> codes, String listSize) {
        Screen screen = seqScreenMap.get(seqNo);
        SortStruct sortStruct = new SortStruct();
        sortStruct.setCodeList(codes);
        sortStruct.setSeqNo(Integer.parseInt(seqNo));
        sortStruct.setListSize(Integer.parseInt(listSize));
        if (screen != null) {
            screen.update(sortStruct);
        }
    }

    public void setSeqScreenMap(Map<String, Screen> seqScreenMap) {
        this.seqScreenMap = seqScreenMap;
    }
}
