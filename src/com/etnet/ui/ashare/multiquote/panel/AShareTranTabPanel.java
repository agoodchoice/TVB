package com.etnet.ui.ashare.multiquote.panel;

import info.clearthought.layout.TableLayout;

import java.awt.Color;

import javax.swing.JPanel;

import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.singlequote.panel.LeftBottomPanel;
import com.etnet.ui.chartquote.TranPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;

public class AShareTranTabPanel extends TabPanel {
    TranPanel transactionPanel;

    private static final long serialVersionUID = 1L;
    private JPanel splitLine;
    private LeftBottomPanel quequeFieldPanel;

    public AShareTranTabPanel(Screen screen) {
        super(screen);
    }

    protected void createGUI() {
        /* TransactionPanel */
        transactionPanel = new TranPanel(this.screen, 7);
        quequeFieldPanel = new LeftBottomPanel(this.screen);
        splitLine = new JPanel();

        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { 0.46, 1, TableLayout.FILL } }));
        this.add(transactionPanel, "0,0");
        this.add(splitLine, "0,1");
        this.add(quequeFieldPanel, "0,2");
    }

    public void setFont() {
        transactionPanel.setFont();
        quequeFieldPanel.setFont();
    }

    public void setText() {
        transactionPanel.setText();
        quequeFieldPanel.setText();
    }

    public void setColor() {
        if (splitLine != null) {
            Color gridLineColor = ResManager.getColor("GridLineColor");
            splitLine.setBackground(gridLineColor);
        }
        transactionPanel.setColor();
        quequeFieldPanel.setColor();
        quequeFieldPanel.setNameLabelPanelColor(ResManager.getColor("ValueBGColor"));
    }

    public void regFieldsToScreen(boolean bSubmit) {
        transactionPanel.regFieldsToScreen(bSubmit);
        quequeFieldPanel.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        transactionPanel.unRegFieldsToScreen(bSubmit);
        quequeFieldPanel.unRegFieldsToScreen(bSubmit);
    }

}
