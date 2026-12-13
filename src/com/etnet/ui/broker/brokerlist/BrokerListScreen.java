package com.etnet.ui.broker.brokerlist;

import info.clearthought.layout.TableLayout;

import java.util.Vector;

import javax.swing.SwingUtilities;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.StaticConst;
import com.etnet.commandcontroller.CommandController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.translog.Util;

public class BrokerListScreen extends Screen {
    TopPanel topPanel;

    public TopPanel getTopPanel() {
        return topPanel;
    }

    public void setTopPanel(TopPanel topPanel) {
        this.topPanel = topPanel;
    }

    BrokerListTablePanel brokerListTablePanel;

    public BrokerListScreen(Integer ID) {
        super(ID);
        screenType = StaticConst.SCREEN_TYPE_BROKER_LIST;
        createGUI();
        this.setFont();
        this.setColor();
        this.setText();
    }

    public void createGUI() {
        final double BW = 890D;
        final double BH = 590D;
        double h1 = 40D / BH;
        double h2 = TableLayout.FILL;
        int hSplitLineWidth = 1;

        double[][] size = { { TableLayout.FILL }, { h1, hSplitLineWidth, h2 } };
        this.setLayout(new TableLayout(size));
        topPanel = new TopPanel(this);
        brokerListTablePanel = new BrokerListTablePanel(this);
        brokerListTablePanel.setTopPanel(topPanel);
        this.add(topPanel, "0,0");
        this.add(brokerListTablePanel, "0,2");

    }

    public void query(String queryStr, int region, boolean groupFlag) {
        brokerListTablePanel.query(queryStr, region, groupFlag);
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
        brokerListTablePanel.setActive(isActive);
    }

    public void active(String code) {
        setActive(true);
    }

    public void update(DataStruct dataStruct) {
    }

    public void inactive() {
        setActive(false);
    }

    public void clearData() {
    }

    public void regFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public void unRegFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    CommandController commandController;

    public CommandController getCommandController() {
        return commandController;
    }

    public void setCommandController(CommandController quoteCommandController) {
        this.commandController = quoteCommandController;
    }

    public static void main(String[] args) {
        Util.testPanel(new BrokerListScreen(null), 890, 593);
    }

    @Override
    public void setColor() {
        topPanel.setColor();
        brokerListTablePanel.setColor();
    }

    @Override
    public void setFont() {
        topPanel.setFont();
        brokerListTablePanel.setFont();
    }

    @Override
    public void setText() {
        topPanel.setText();
        brokerListTablePanel.setText();
    }

    @Override
    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_ADD:
            keyCodeUp(false);
            break;
        case ScreenAction.KEY_SUBTRANT:
            keyCodeUp(true);
            break;
        default:
            break;
        }
    }

    @Override
    public void setFocus() {
        super.setFocus();
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                brokerListTablePanel.setFocus();
            }
        });
    }

    // Edited by Kenneth, For Broker List Screen HighLight
    public void keyCodeUp(boolean upOrDown) {
        brokerListTablePanel.keyCodeUp(upOrDown);
    }

    // End Edited
    public void linkToBrokerMonitoring() {
        brokerListTablePanel.linkToBrokerMonitoring();
    }

    public void setScrollBarToTop() {
        brokerListTablePanel.setScrollBarToTop();
    }
}
