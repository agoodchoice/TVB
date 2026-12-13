package com.etnet.processor.sortprocessor;

import java.util.Vector;

import com.etnet.listener.ListenerController;
import com.etnet.processor.Processor;

/**
 * @classname : SortProcessor.java
 * @author : Chris
 * @version :
 * @date : 2009-12-29
 */

public class SortProcessor extends Processor {

    ListenerController listenerController;

    @Override
    public void process(Vector<String> struct) {
        // TODO Auto-generated method stub
        if (struct.size() == 1)
            return;
        readHeader(struct);
        String codes = (String) struct.get(1);
        Vector<String> a_Codes = readLine(codes);
        listenerController.informSort(seqNo, a_Codes, listSize);
    }

    public void setListenerController(ListenerController listenerController) {
        this.listenerController = listenerController;
    }

}
