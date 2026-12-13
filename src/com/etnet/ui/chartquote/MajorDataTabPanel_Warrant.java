package com.etnet.ui.chartquote;

import java.awt.BorderLayout;

import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;

/**
 * This panel contains analytical data panel.
 * 
 * @author IQ team
 */
public class MajorDataTabPanel_Warrant extends TabPanel {
    private MajorDataPanel_Warrant majorDataPanel;

    public void inactive() {
    	super.inactive();
    	majorDataPanel.inactive();
    }
    
    public void regFieldsToScreen(boolean bSubmit) {
        majorDataPanel.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        majorDataPanel.unRegFieldsToScreen(bSubmit);
    }

    public MajorDataTabPanel_Warrant(Screen screen) {
        super(screen);
    }

    public void changeSecCode() {
    	String newCode = this.screen.getCode();
    	majorDataPanel.changeSecCode(newCode);
    }
    
    protected void createGUI() {
        majorDataPanel = new MajorDataPanel_Warrant(screen);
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
