package com.etnet.ui.sector.bean;

import java.util.List;

import com.etnet.storage.struct.QuoteQueue;

abstract public class DataAccess<T> {

    public abstract void clearData();

    public abstract List getDataList();

    public abstract int getOrder();

    public abstract void setOrder(int order);

    public abstract boolean isAsc();

    public abstract void setAsc(boolean isAsc);

    public abstract T getData(int row);

    public abstract void updateData(QuoteQueue queue);

    public abstract void reOrder();
}
