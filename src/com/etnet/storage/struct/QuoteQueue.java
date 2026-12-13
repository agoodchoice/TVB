package com.etnet.storage.struct;

import java.util.ArrayList;
import java.util.List;

public class QuoteQueue implements DataStruct {

    private boolean isSnapShot = true;
    private boolean isHttpData = false;

    private List<QuoteStruct> quoteList = new ArrayList();

    public void addStruct(QuoteStruct quoteStruct) {
        quoteList.add(quoteStruct);
    }

    public List<QuoteStruct> getQueue() {
        return this.quoteList;
    }

    public QuoteStruct getStruct(int i) {
        return quoteList.get(i);
    }

    public int size() {
        return quoteList.size();
    }

    public boolean isSnapShot() {
        return this.isSnapShot;
    }

    public void setSnapShot(boolean isSnapShot) {
        this.isSnapShot = isSnapShot;
    }

    public boolean isHttpData() {
        return isHttpData;
    }

    public void setHttpData(boolean isHttpData) {
        this.isHttpData = isHttpData;
    }

}
