package com.etnet.ui.broker;

import java.lang.reflect.InvocationTargetException;

import com.etnet.storage.struct.DataStruct;

public abstract interface TablePanel {
    public void createGUI();

    public boolean isActive();

    public void dataInit();

    public void setActive(boolean isActive);

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException;
}
