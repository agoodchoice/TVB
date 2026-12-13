package com.etnet.ui.ashare.multiquote.panel;

import info.clearthought.layout.TableLayout;

import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.singlequote.panel.LeftBottomPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.singlequote.TransactionChart;

public class AShareAssistantDataPanel extends TabPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private LeftBottomPanel dataPanel;
    private TransactionChart top5TransChartPanel;

    public AShareAssistantDataPanel(Screen screen) {
        super(screen);
        createGUI();
    }

    public void createGUI() {
        dataPanel = new LeftBottomPanel(this.screen);
        this.dataPanel.changeToMultiQuoteGUI();
        top5TransChartPanel = new TransactionChart(this.screen);
        top5TransChartPanel.changeToMultiQuoteGUI();
        top5TransChartPanel.setSH_HongKong(true);
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { 0.48, TableLayout.FILL } }));
        this.add(dataPanel, "0,0");
        this.add(top5TransChartPanel, "0,1");
    }

    public void active() {
        dataPanel.regFieldsToScreen(true);
        top5TransChartPanel.setActive(true);
        top5TransChartPanel.regFieldsToScreen(true);
        top5TransChartPanel.changeSecCode(this.screen.getCode());
    }

    public void changeSecCode(String newCode) {
        dataPanel.regFieldsToScreen(false);
        top5TransChartPanel.unRegFieldsToScreen(false);
        top5TransChartPanel.regFieldsToScreen(true);
        top5TransChartPanel.setActive(true);
        top5TransChartPanel.changeSecCode(newCode);
    }

    public void updateField(String key, Object value) {
        if (key.equals(ResManager.getFieldID("Top5TranPrice"))) {
            top5TransChartPanel.refresh(key, value);
        }
    }

    @Override
    public void clearData() {
        top5TransChartPanel.clearData();
        dataPanel.clearData();
    }

    @Override
    public void inactive() {
        top5TransChartPanel.inactive();
        top5TransChartPanel.unRegFieldsToScreen(true);
        dataPanel.unRegFieldsToScreen(true);
        this.clearData();
    }

    public void setFont() {
        top5TransChartPanel.setFont();
        dataPanel.setFont();
    }

    public void setColor() {
        top5TransChartPanel.setColor();
        dataPanel.setColor();
        dataPanel.setBackground(ResManager.getColor("BackgroundColour"));
    }

    public void setText() {
        top5TransChartPanel.setText();
        dataPanel.setText();
    }
}
