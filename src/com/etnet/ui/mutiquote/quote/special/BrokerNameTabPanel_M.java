package com.etnet.ui.mutiquote.quote.special;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQBrokerQueue;
import com.etnet.ui.singlequote.BrokerQueuePanel;

public class BrokerNameTabPanel_M extends TabPanel {
    private BrokerQueuePanel brokerNamePanel;

    public void regFieldsToScreen(boolean bSubmit) {
        brokerNamePanel.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        brokerNamePanel.unRegFieldsToScreen(bSubmit);
    }

    public BrokerNameTabPanel_M(Screen screen) {
        super(screen);
    }

    protected void createGUI() {
        brokerNamePanel = new BrokerQueuePanel(IQBrokerQueue.BROKER_NAME, screen);
        this
                .setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL },
                        { TableLayoutConstants.FILL } }));
        this.add(brokerNamePanel, "0, 0");
    }

    public void setColor() {
        brokerNamePanel.setColor();
    }

    public void setFont() {
        brokerNamePanel.setFont();
    }

    public void setText() {
        brokerNamePanel.setText();
    }
}
