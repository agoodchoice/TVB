package com.etnet.ui.componets;

public interface Refreshable {
    public void refresh(String fieldID, Object value);

    public void refresh(String fieldID, Object value, boolean isSnapshot);
}
