package com.etnet.ui.mutiquote.quote.special;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.newsstruct.NewsInfoList;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQBrokerQueue;
import com.etnet.ui.singlequote.BrokerQueuePanel;
import com.etnet.ui.singlequote.RelatedNewsPanel;

/**
 * This panel contain 2 type data: Broker Code, Stock assistant data.
 * 
 * @author IQ team
 */
public class BrokerCodeTabPanel_M extends TabPanel {
    private BrokerQueuePanel brokerCodePanel;
    private RelatedNewsPanel newsPanel;

    public BrokerCodeTabPanel_M(Screen screen) {
        super(screen);
    }

    protected void createGUI() {
        brokerCodePanel = new BrokerQueuePanel(IQBrokerQueue.BROKER_CODE, screen);
        newsPanel = new RelatedNewsPanel(screen, true);

        final double BH = 260D;
        this.setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL },
                { (190 + 4) / BH, 1, TableLayoutConstants.FILL } }));

        this.add(brokerCodePanel, "0, 0");
        this.add(newsPanel, "0, 2");
    }

    public void regFieldsToScreen(boolean bSubmit) {
        brokerCodePanel.regFieldsToScreen(bSubmit);
        newsPanel.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        brokerCodePanel.unRegFieldsToScreen(bSubmit);
        newsPanel.unRegFieldsToScreen(bSubmit);
    }

    public void active() {
        if (!isActive()) {
            regFieldsToScreen(true);
            newsPanel.active();
            this.setActive(true);
        }
    }

    public void inactive() {
        if (isActive()) {
            unRegFieldsToScreen(true);
            newsPanel.inactive();
            this.clearData();
            this.setActive(false);
        }
    }

    public void update(DataStruct obj) {
        if ((obj != null) && (obj instanceof NewsInfoList)) {
            newsPanel.update(obj);
        }
    }

    public void setColor() {
        this.setBackground(ResManager.getColor("ValueBGColor"));
        brokerCodePanel.setColor();
        newsPanel.setColor();
    }

    public void setFont() {
        brokerCodePanel.setFont();
        newsPanel.setFont();
    }

    public void setText() {
        brokerCodePanel.setText();
        newsPanel.setText();
    }

    public void changeSecCode() {
        newsPanel.changeSecCode(screen.getCode());
    }
}
