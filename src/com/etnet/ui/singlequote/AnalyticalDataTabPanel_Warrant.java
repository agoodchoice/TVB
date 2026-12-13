package com.etnet.ui.singlequote;

import java.awt.BorderLayout;

import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;

/**
 * This panel contains analytical data panel.
 * 
 * @author IQ team
 */
public class AnalyticalDataTabPanel_Warrant extends TabPanel {
    private AnalyticalDataPanel_Warrant analyticalDataPanel;

    public void regFieldsToScreen(boolean bSubmit) {
        analyticalDataPanel.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        analyticalDataPanel.unRegFieldsToScreen(bSubmit);
    }

    public AnalyticalDataTabPanel_Warrant(Screen screen) {
        super(screen);
    }

    protected void createGUI() {
        analyticalDataPanel = new AnalyticalDataPanel_Warrant();
        analyticalDataPanel.setScreen(this.screen);
        setLayout(new BorderLayout());
        this.add(analyticalDataPanel, BorderLayout.CENTER);
    }

    public void setColor() {
        analyticalDataPanel.setColor();
    }

    public void setFont() {
        analyticalDataPanel.setFont();
    }

    public void setText() {
        analyticalDataPanel.setText();
    }
}
