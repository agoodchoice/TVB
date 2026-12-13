package com.etnet.ui.comm;

import com.etnet.ui.componets.Refreshable;

public class RefreshableObj implements Refreshable {
    public void refresh(String fieldID, Object value) {
        // only for temp test
    }

    public void refresh(String fieldID, Object value, boolean isSnapshot) {
        refresh(fieldID, value);
    }
}
