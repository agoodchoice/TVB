package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQBrokerQueue;

/**
 * This panel contain 2 type data: Broker Code, transaction char.
 * 
 * @author IQ team
 */
public class TurnoverAnalysisTabPanel extends TabPanel {
    private BrokerQueuePanel brokerCodePanel;
    private TransactionChart transactionChartPanel;

    public void regFieldsToScreen(boolean bSubmit) {
        brokerCodePanel.regFieldsToScreen(bSubmit);
        transactionChartPanel.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        brokerCodePanel.unRegFieldsToScreen(bSubmit);
        transactionChartPanel.unRegFieldsToScreen(bSubmit);
    }

    public TurnoverAnalysisTabPanel(Screen screen) {
        super(screen);
    }

    protected void createGUI() {
        brokerCodePanel = new BrokerQueuePanel(IQBrokerQueue.BROKER_CODE, screen);
        transactionChartPanel = new TransactionChart(screen);

        final double BH = 395d;
        double[][] layoutSize = new double[][] { { TableLayoutConstants.FILL },
                { 200 / BH, 1, TableLayoutConstants.FILL } };
        setLayout(new TableLayout(layoutSize));

        this.add(brokerCodePanel, "0, 0");
        this.add(transactionChartPanel, "0, 2");
    }

    public TransactionChart getTransactionChartPanel() {
        return transactionChartPanel;
    }

    @Override
    public void active() {
        if (!isActive()) {
            regFieldsToScreen(true);
            transactionChartPanel.active();
            this.setActive(true);
        }
    }

    @Override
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
        // transactionChartPanel.setActive(true);

        super.setActive(isActive);
        transactionChartPanel.setActive(isActive);
    }

    public void setColor() {
        brokerCodePanel.setColor();
        transactionChartPanel.setColor();
    }

    public void setFont() {
        brokerCodePanel.setFont();
        transactionChartPanel.setFont();
    }

    public void setText() {
        brokerCodePanel.setText();
        transactionChartPanel.setText();
    }
}
