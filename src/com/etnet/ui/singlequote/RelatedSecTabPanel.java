package com.etnet.ui.singlequote;

import java.awt.BorderLayout;

import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;

/**
 * This panel contains related securities data panel.
 * 
 * @author IQ team
 */
public class RelatedSecTabPanel extends TabPanel {
    // relate securities data panel
    private RelatedSecPanel relatedSecPanel;

    public void regFieldsToScreen(boolean bSubmit) {
        relatedSecPanel.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        relatedSecPanel.unRegFieldsToScreen(bSubmit);
    }

    public RelatedSecTabPanel(Screen screen) {
        super(screen);
    }

    public RelatedSecPanel getRelatedSecPanel() {
        return relatedSecPanel;
    }

    protected void createGUI() {
        relatedSecPanel = new RelatedSecPanel(screen);
        setLayout(new BorderLayout());
        this.add(relatedSecPanel, BorderLayout.CENTER);
    }

    @Override
    public void active() {
        if (!isActive()) {
            regFieldsToScreen(true);
            relatedSecPanel.active();
            this.setActive(true);
        }
    }

    @Override
    public void inactive() {
        if (isActive()) {
            unRegFieldsToScreen(true);
            this.clearData();
            relatedSecPanel.inactive();
            this.setActive(false);
        }
    }

    public void setColor() {
        relatedSecPanel.setColor();
    }

    public void setFont() {
        relatedSecPanel.setFont();
    }

    public void setText() {
        relatedSecPanel.setText();
    }

}
