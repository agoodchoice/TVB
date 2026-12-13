package com.etnet.ui.miq.dualquote;

import info.clearthought.layout.TableLayout;

import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQBrokerQueue;
import com.etnet.ui.singlequote.BrokerQueuePanel;

public class BrokerCodeTabPanel_DQH extends TabPanel {
    private BrokerQueuePanel brokerCodePanel;

    public void regFieldsToScreen(boolean bSubmit) {
        brokerCodePanel.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        brokerCodePanel.unRegFieldsToScreen(bSubmit);
    }

    public BrokerCodeTabPanel_DQH(Screen screen) {
        super(screen);
    }

    protected void createGUI() {
        brokerCodePanel = new BrokerQueuePanel(IQBrokerQueue.BROKER_CODE, screen);

        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(brokerCodePanel, "0, 0");
    }

    public void setColor() {
        this.setBackground(ResManager.getColor("GridLineColor"));
        brokerCodePanel.setColor();
    }

    public void setFont() {
        brokerCodePanel.setFont();
    }

    public void setText() {
        brokerCodePanel.setText();
    }
}
