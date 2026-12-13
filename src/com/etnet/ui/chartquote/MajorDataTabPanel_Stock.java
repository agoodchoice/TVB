package com.etnet.ui.chartquote;

import java.awt.BorderLayout;

import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;

/**
 * This panel contains analytical data panel.
 * 
 * @author IQ team
 */
public class MajorDataTabPanel_Stock extends TabPanel {
    private MajorDataPanel_Stock majorDataPanel;

    public void regFieldsToScreen(boolean bSubmit) {
        majorDataPanel.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        majorDataPanel.unRegFieldsToScreen(bSubmit);
    }

    public MajorDataTabPanel_Stock(Screen screen) {
        super(screen);
    }

    protected void createGUI() {
        majorDataPanel = new MajorDataPanel_Stock(screen);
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
