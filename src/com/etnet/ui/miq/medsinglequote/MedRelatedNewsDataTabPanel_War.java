package com.etnet.ui.miq.medsinglequote;

import info.clearthought.layout.TableLayout;

import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.newsstruct.NewsInfoList;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQBrokerQueue;
import com.etnet.ui.singlequote.BrokerQueuePanel;
import com.etnet.ui.singlequote.DataReminderPanel;

public class MedRelatedNewsDataTabPanel_War extends TabPanel {
    private BrokerQueuePanel brokerCodePanel;
    private DataReminderPanel dataReminderPanel;
    private MedAssitantDataPanel_War medAssitantDataPanel_War;
    private MedRelatedNewsPanel relatedNewsPanel;

    public void regFieldsToScreen(boolean bSubmit) {
        brokerCodePanel.regFieldsToScreen(bSubmit);
        medAssitantDataPanel_War.regFieldsToScreen(bSubmit);
        dataReminderPanel.regFieldsToScreen(bSubmit);
        relatedNewsPanel.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        brokerCodePanel.unRegFieldsToScreen(bSubmit);
        medAssitantDataPanel_War.unRegFieldsToScreen(bSubmit);
        dataReminderPanel.unRegFieldsToScreen(bSubmit);
        relatedNewsPanel.unRegFieldsToScreen(bSubmit);
    }

    public MedRelatedNewsDataTabPanel_War(Screen screen) {
        super(screen);
    }

    protected void createGUI() {
        brokerCodePanel = new BrokerQueuePanel(IQBrokerQueue.BROKER_CODE, screen);
        medAssitantDataPanel_War = new MedAssitantDataPanel_War(screen);
        dataReminderPanel = new DataReminderPanel(screen);
        relatedNewsPanel = new MedRelatedNewsPanel(screen);

        final double BH = 290;
        double[][] layoutSize = new double[][] { { TableLayout.FILL },
                { 155 / BH, 1, 40 / BH, 40 / BH, TableLayout.FILL } };
        this.setLayout(new TableLayout(layoutSize));
        this.add(brokerCodePanel, "0, 0");
        this.add(medAssitantDataPanel_War, "0, 2, 0, 3");
        // this.add(dataReminderPanel, "0, 3");
        this.add(relatedNewsPanel, "0, 4");
    }

    public void active() {
        if (!isActive()) {
            regFieldsToScreen(true);
            relatedNewsPanel.active();
            this.setActive(true);
        }
    }

    public void inactive() {
        if (isActive()) {
            unRegFieldsToScreen(true);
            relatedNewsPanel.inactive();
            this.clearData();
            this.setActive(false);
        }
    }

    public void update(DataStruct obj) {
        if ((obj != null) && (obj instanceof NewsInfoList)) {
            relatedNewsPanel.update(obj);
        }
    }

    public void changeSecCode() {
        relatedNewsPanel.changeSecCode(screen.getCode());
    }

    public void setColor() {
        this.setBackground(ResManager.getColor("GridLineColor"));
        brokerCodePanel.setColor();
        medAssitantDataPanel_War.setColor();
        dataReminderPanel.setColor();
        relatedNewsPanel.setColor();
    }

    public void setFont() {
        brokerCodePanel.setFont();
        medAssitantDataPanel_War.setFont();
        dataReminderPanel.setFont();
        relatedNewsPanel.setFont();
    }

    public void setText() {
        brokerCodePanel.setText();
        medAssitantDataPanel_War.setText();
        dataReminderPanel.setText();
        relatedNewsPanel.setText();
    }
}
