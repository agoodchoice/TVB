package com.etnet.ui.chartquote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;

import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;

public class TranTabPanel_Warrant extends TabPanel {
    private TranPanel transactionPanel;
    private AnalyticalDataPanel_Warrant analyticalDataPanel;

    public void regFieldsToScreen(boolean bSubmit) {
        transactionPanel.regFieldsToScreen(bSubmit);
        analyticalDataPanel.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        transactionPanel.unRegFieldsToScreen(bSubmit);
        analyticalDataPanel.unRegFieldsToScreen(bSubmit);
    }

    public TranTabPanel_Warrant(Screen screen) {
        super(screen);
    }

    public void changeSecCode() {
    	String newCode = this.screen.getCode();
    	analyticalDataPanel.changeSecCode(newCode);
    }
    
    protected void createGUI() {
        transactionPanel = new TranPanel(screen, 6);
        analyticalDataPanel = new AnalyticalDataPanel_Warrant(screen);
        this.setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL },
                { TableLayoutConstants.FILL, 1, 8D / 14 } }));
        this.add(transactionPanel, "0, 0");
        this.add(analyticalDataPanel, "0, 2");
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("BigTabbedPanelBgColor");
        this.setBackground(bgColor);
        transactionPanel.setColor();
        analyticalDataPanel.setColor();
    }

    public void setFont() {
        transactionPanel.setFont();
        analyticalDataPanel.setFont();
    }

    public void setText() {
        transactionPanel.setText();
        analyticalDataPanel.setText();
    }
}
