package com.etnet.ui.singlequote;

import java.awt.BorderLayout;

import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;

/**
 * This panel contains analytical data panel.
 * 
 * @author IQ team
 */
public class AnalyticalDataTabPanel_Stock extends TabPanel {
    private AnalyticalDataPanel_Stock analyticalDataPanel;

    public void  clearRequest4MinitScreen(){
        analyticalDataPanel.clearRequest4MinitScreen();
    }
    
    public void  sendRequest4MinitScreen(){
        analyticalDataPanel.sendRequest4MinitScreen();
    }
    
    public void regFieldsToScreen(boolean bSubmit) {
        analyticalDataPanel.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        analyticalDataPanel.unRegFieldsToScreen(bSubmit);
    }

    public AnalyticalDataTabPanel_Stock(Screen screen) {
        super(screen);
    }

    protected void createGUI() {
        analyticalDataPanel = new AnalyticalDataPanel_Stock(this.screen);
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
