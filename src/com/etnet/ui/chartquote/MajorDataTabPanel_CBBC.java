package com.etnet.ui.chartquote;

import java.awt.BorderLayout;

import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;

public class MajorDataTabPanel_CBBC extends TabPanel {
    private MajorDataPanel_CBBC majorDataPanel;

    public void regFieldsToScreen(boolean bSubmit) {
        majorDataPanel.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        majorDataPanel.unRegFieldsToScreen(bSubmit);
    }

    public MajorDataTabPanel_CBBC(Screen screen) {
        super(screen);
    }

    protected void createGUI() {
        majorDataPanel = new MajorDataPanel_CBBC(screen);
        setLayout(new BorderLayout());
        this.add(majorDataPanel, BorderLayout.CENTER);
    }

    public void setColor() {
        majorDataPanel.setColor();
    }

    public void setFont() {
        majorDataPanel.setFont();
    }

    public void setText() {
        majorDataPanel.setText();
    }
}
