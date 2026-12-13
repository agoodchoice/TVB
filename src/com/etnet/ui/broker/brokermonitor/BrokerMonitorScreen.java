package com.etnet.ui.broker.brokermonitor;

import info.clearthought.layout.TableLayout;

import java.lang.reflect.InvocationTargetException;
import java.util.Map;
import java.util.Vector;

import javax.swing.SwingUtilities;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.StaticConst;
import com.etnet.commandcontroller.CommandController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.translog.Util;

public class BrokerMonitorScreen extends Screen {
    TopPanel topPanel = new TopPanel(this);
    int type = 2;

    public TopPanel getTopPanel() {
        return topPanel;
    }

    public void setTopPanel(TopPanel topPanel) {
        this.topPanel = topPanel;
    }

    BrokerMonitorDataPanel brokerMonitorDataPanel = new BrokerMonitorDataPanel(this);

    public BrokerMonitorDataPanel getBrokerMonitorDataPanel() {
        return brokerMonitorDataPanel;
    }

    public void setBrokerMonitorDataPanel(BrokerMonitorDataPanel brokerMonitorDataPanel) {
        this.brokerMonitorDataPanel = brokerMonitorDataPanel;
    }

    public BrokerMonitorScreen(Integer ID) {
        super(ID);
        screenType = StaticConst.SCREEN_TYPE_BROKER_MONITORING;
        setColor();
        setFont();
        setText();
        createGUI();
        setBrokerSearchJPanel(topPanel.brokerSearchJPanel);
    }

    public void createGUI() {
        double height = 593;
        double[][] size = { { TableLayout.FILL }, { 38 / height, 555 / height } };
        this.setLayout(new TableLayout(size));
        this.add(topPanel, "0,0");
        this.add(brokerMonitorDataPanel, "0,1");
        topPanel.setFocus(2);
    }

    public boolean isActive() {
        return isActive;
    }

    boolean isActive = false;

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                topPanel.dataInit();
                brokerMonitorDataPanel.setActive(true);
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        topPanel.setFocus(2);
                        // topPanel.restoreSession();
                    }
                });
            } else {
                topPanel.saveSession();
                brokerMonitorDataPanel.setActive(false);
                topPanel.clear();

            }
        }
    }

    public void update(DataStruct dataStruct) {
        try {
            brokerMonitorDataPanel.update(dataStruct);
        } catch (InterruptedException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        }
    }

    public void active(String brokerCode) {
        this.setActive(true);
        if (brokerCode != null && !brokerCode.equals("")) {
            topPanel.restoreIndustryIndexCodeSession();
            topPanel.queryBrokerCode(brokerCode);
        } else {
            topPanel.restoreSession();
        }
        // topPanel.setFocus(1);
        topPanel.setFocus(2);
    }

    public void active(Map<Object, Object> linkInfoMap) {
        String brokerCode = (String) linkInfoMap.get(StaticConst.SCREENPARAM_BROKERCODE);
        String brokerFirmCode = (String) linkInfoMap.get(StaticConst.SCREENPARAM_BROKEFIRMRCODE);
        if (brokerFirmCode != null && !brokerFirmCode.equals("")) {
            topPanel.setGroupFlag(true);
            active(brokerFirmCode);
        } else if (brokerCode != null && !brokerCode.equals("")) {
            topPanel.setGroupFlag(false);
            active(brokerCode);
        } else {
            active(brokerCode);
        }
        // if (code == null || code.equals(""))
        // code = StaticConst.DEFAULTCODE;

    }

    public void inactive() {
        this.setActive(false);
    }

    CommandController commandController;

    public CommandController getCommandController() {
        return commandController;
    }

    public void setCommandController(CommandController quoteCommandController) {
        this.commandController = quoteCommandController;
    }

    public void reConnect() {
        brokerMonitorDataPanel.dataAccess.clearData();
    }

    public void setSeqNo(int seqNo) {
        brokerMonitorDataPanel.setSeqNo(seqNo);
    }

    public void clearData() {
    }

    public void unRegFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public void regFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public static void main(String[] args) {
        Util.testPanel(new BrokerMonitorScreen(null), 890, 593);
    }

    public void setColor() {
        topPanel.setColor();
        brokerMonitorDataPanel.setColor();
    }

    public void setFont() {
        topPanel.setFont();
        brokerMonitorDataPanel.setFont();
    }

    public void setText() {
        topPanel.dataInitDone = false;
        // topPanel.dataInit();
        topPanel.setText();
        brokerMonitorDataPanel.setText();
    }

    @Override
    public void keyPressed(int key) {
        int typeTemp = 2;
        switch (key) {
        case ScreenAction.KEY_DIVIDE:
            // if (type == 1) {
            // typeTemp = 2;
            // } else

            if (type == 2) {
                typeTemp = 3;
            } else if (type == 3) {
                typeTemp = 2;
            } else {
                typeTemp = 2;
            }
            type = typeTemp;
            topPanel.setFocus(typeTemp);
            break;
        default:
            break;
        }
    }

    @Override
    public void setFocus() {
        super.setFocus();
        topPanel.setFocus(2);
    }
}
