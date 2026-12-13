package com.etnet.ui.monitorlist;

import com.etnet.ui.comm.Screen;

public class CodeAShareSearchListTablePanel extends CodeSearchListTablePanel {

    public CodeAShareSearchListTablePanel(Screen screen, CodeSearchJPanel parent) {
        super(screen, parent);
    }

    public CodeAShareSearchListTablePanel(int screenType, Screen screen, CodeSearchJPanel parent) {
        super(screenType, screen, parent);
    }

    public void active() {
        isASHarePanel = true;
        requestJTextFieldFocus(screen.getTextField());
        renderer.setASharePanel(isASHarePanel);
        setHighlightString(parent.getTempFilterStr());
        query(parent.getTempFilterStr(), null, "");
    }

}
