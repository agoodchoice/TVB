package com.etnet.ui.miq.dualquote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.miq.medsinglequote.MedTransactionChart;
import com.etnet.ui.singlequote.TransactionChart;

public class TranChartTabPanel_DQH extends TabPanel {
    private MedTransactionChart transactionChartPanel;

    public void regFieldsToScreen(boolean bSubmit) {
        transactionChartPanel.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        transactionChartPanel.unRegFieldsToScreen(bSubmit);
    }

    public TranChartTabPanel_DQH(Screen screen) {
        super(screen);
    }

    protected void createGUI() {
        transactionChartPanel = new MedTransactionChart(screen);
        setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL }, { TableLayoutConstants.FILL } }));
        this.add(transactionChartPanel, "0, 0");
        transactionChartPanel.setScaleRatio(0.88, 1);
        this.setColor();
    }

    public TransactionChart getTransactionChartPanel() {
        return transactionChartPanel;
    }

    public void setColor() {
        transactionChartPanel.setColor();
    }

    public void setFont() {
        transactionChartPanel.setFont();
    }

    public void setText() {
        transactionChartPanel.setText();
    }

    public void changeSecCode() {
        if (isActive()) {
            transactionChartPanel.changeSecCode(screen.getCode());
        }
    }

    public void active() {
        if (!isActive()) {
            regFieldsToScreen(true);
            transactionChartPanel.active();
            this.setActive(true);
        }
    }

    public void inactive() {
        if (isActive()) {
            unRegFieldsToScreen(true);
            transactionChartPanel.inactive();
            this.clearData();
            this.setActive(false);
        }
    }

    @Override
    public void setActive(boolean isActive) {
        super.setActive(isActive);
        transactionChartPanel.setActive(isActive);
    }
}
