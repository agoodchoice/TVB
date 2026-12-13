package com.etnet.ui.broker;

import info.clearthought.layout.TableLayout;

import java.lang.reflect.InvocationTargetException;
import java.util.Map;
import java.util.Vector;

import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.commandcontroller.CommandController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.broker.analisisbybroker.AnaBrokerTransPanel;
import com.etnet.ui.broker.analisisbystock.AnaStockTransPanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.translog.Util;

public class BrokerTransAnalysisScreen extends Screen {
    // int type = 2;
    static int anaType = 0; // ANABYINDUSTRY

    TopPanel topPanel = new TopPanel(this);
    InnerPanel activePanel;
    BrokerTransAnaTablePanel brokerTransAnaTablePanel = new BrokerTransAnaTablePanel(this);
    AnaStockTransPanel anaStockTransPanel = new AnaStockTransPanel(this);
    AnaBrokerTransPanel anaBrokerTransPanel = new AnaBrokerTransPanel(this);

    public InnerPanel getActivePanel() {
        return activePanel;
    }

    public void setActivePanel(InnerPanel activePanel) {
        this.activePanel = activePanel;
    }

    public BrokerTransAnalysisScreen(Integer ID) {
        super(ID);
        // keyinit();
        screenType = StaticConst.SCREEN_TYPE_BROKER_TRANS;
        setColor();
        setFont();
        setText();
        createGUI();
    }

    int showPanel = 0;

    public void createGUI() {
        double[][] size = { { TableLayout.FILL }, { 0.05, 0.95 } };
        this.setLayout(new TableLayout(size));
        this.add(topPanel, "0,0");
        this.add(brokerTransAnaTablePanel, "0,1");
        activePanel = brokerTransAnaTablePanel;
    }

    public static final int ANABYINDUSTRY = 0;
    public static final int ANABYSTOCK = 1;
    public static final int ANABYBROKER = 2;

    private int sessionPanel = -1;

    public void cleanPanel(int mode) {
        if (mode == ANABYINDUSTRY) {
            brokerTransAnaTablePanel.cleanPanel();
        } else if (mode == ANABYSTOCK) {
            anaStockTransPanel.cleanPanel();
        } else if (mode == ANABYBROKER) {
            anaBrokerTransPanel.cleanPanel();
        }
    }

    public void changePanel(int mode) {
        if (mode == ANABYINDUSTRY) {
            inActiveCurrentPanel();
            activePanel(brokerTransAnaTablePanel);
        } else if (mode == ANABYSTOCK) {
            inActiveCurrentPanel();
            InnerPanel currPanel = activePanel;
            activePanel(anaStockTransPanel);
            if (currPanel != anaStockTransPanel) {
                topPanel.restoreSessionForSecurity();
            }
        } else if (mode == ANABYBROKER) {
            inActiveCurrentPanel();
            InnerPanel currPanel = activePanel;
            activePanel(anaBrokerTransPanel);
            if (currPanel != anaBrokerTransPanel) {
                topPanel.restoreSessionForBroker();
            }

        }
        sessionPanel = mode;
        // topPanel.changeHeader(mode);
    }

    // by stephen, improve change broker workflow
    public void updateBrokerTransPanel() {
        activePanel(anaBrokerTransPanel); // need subscribe specific method
    }

    public int getAnaType() {
        return anaType;
    }

    public void activePanel(InnerPanel panel) {
        // InnerPanel preActivePanel= activePanel;

        this.add(panel, "0,1");
        activePanel = panel;
        activePanel.setActive(true); // send http request
        this.revalidate();
        this.repaint();

        if (panel instanceof AnaBrokerTransPanel) {
            anaType = ANABYBROKER;
        } else if (panel instanceof AnaStockTransPanel) {
            anaType = ANABYSTOCK;
        } else {
            if (panel instanceof BrokerTransAnaTablePanel
                    || "".equals(IQController.getScreenCode(IQClient.BROKER_TRANSACTION_ID))) {
                anaType = ANABYINDUSTRY;
            }
        }
        // SwingUtilities.invokeLater(new Runnable() {
        // public void run() {
        // if(activePanel != preActivePanel){
        // topPanel.changeHeader(anaType);
        // }
        // }
        // });
        // if(activePanel != preActivePanel){
        // topPanel.changeHeader(anaType);
        // }

    }

    public void inActiveCurrentPanel() {
        if (activePanel.getParent() == this)
            this.remove(activePanel);
        if (activePanel == anaStockTransPanel) {
            topPanel.storeSessionForSecurity();
        } else if (activePanel == anaBrokerTransPanel) {
            topPanel.storeSessionForBroker();
        }

        activePanel.setActive(false);
        this.revalidate();
        this.repaint();
    }

    public boolean isActive() {
        return isActive;
    }

    boolean isActive = false;

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                activePanel.setActive(true);
                topPanel.dataInit();

            } else {
                activePanel.setActive(false);
            }
        }
    }

    public void active(Map<Object, Object> linkInfoMap) {
        // String code = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
        // //System.err.println("In BrokerTransAnalysisScreen, linkInfoMap stored screen code ="+code);
        // // String brokerCode
        // topPanel.dataInit();
        //        
        // if (code == null || code.equals("")) {
        // changePanel(ANABYINDUSTRY);
        // topPanel.changeHeader(ANABYINDUSTRY);
        // topPanel.setStockCodeStr("");
        // } else {
        // topPanel.setStockCodeStr(code);
        // topPanel.stockAna();
        // }
        String code = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
        Object obj = linkInfoMap.get(StaticConst.SCREENPARAM_OPTION);
        // System.err.println("In BrokerTransAnalysisScreen, linkInfoMap stored screen code ="+code);

        topPanel.dataInit();

        if (obj != StaticConst.SCREENOPTION_BROKER_STOCK_TRANS) {
            // System.out.println("session: "+ sessionPanel);
            if (sessionPanel == -1) {
                changePanel(ANABYINDUSTRY);
                topPanel.changeHeader(ANABYINDUSTRY);
                topPanel.setStockCodeStr("");
            } else {
                // System.out.println("ll");
                changePanel(sessionPanel);
                topPanel.changeHeader(sessionPanel);
                topPanel.setStockCodeStr("");
                topPanel.setSessionForSecurityToStockCodeStr();
                if (sessionPanel == 1) {
                    topPanel.restoreSessionForSecurity();
                } else if (sessionPanel == 2) {
                    topPanel.restoreSessionForBroker();
                }
            }
        } else {
            topPanel.setStockCodeStr(code);
            topPanel.storeSessionForSecurity();
            topPanel.stockAna();
        }

    }

    public static void main(String[] args) {
        Util.testPanel(new BrokerTransAnalysisScreen(null), 890, 593);
    }

    public void update(DataStruct obj) {
        try {
            activePanel.update(obj);
        } catch (InterruptedException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        }
    }

    public void active(String code) {
        this.setActive(true);
    }

    CommandController commandController;

    public CommandController getCommandController() {
        return commandController;
    }

    public void setCommandController(CommandController quoteCommandController) {
        this.commandController = quoteCommandController;
    }

    public void inactive() {
        if (topPanel != null) {
            topPanel.storeSession();
        }
        this.setActive(false);
    }

    public void clearData() {
    }

    public void regFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public void unRegFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public void setColor() {
        topPanel.setColor();
        brokerTransAnaTablePanel.setColor();
        anaStockTransPanel.setColor();
        anaBrokerTransPanel.setColor();
    }

    public void setFont() {
        super.setFocus();
        topPanel.setFont();
        brokerTransAnaTablePanel.setFont();
        anaStockTransPanel.setFont();
        anaBrokerTransPanel.setFont();
    }

    public void setText() {
        topPanel.setText();
        topPanel.dataInitDone = false;
        brokerTransAnaTablePanel.setText();
        anaStockTransPanel.setText();
        anaBrokerTransPanel.setText();
    }

    @Override
    public void keyPressed(int key) {
        int tempType = 1;
        switch (key) {
        case ScreenAction.KEY_DIVIDE:
            // System.err.println("dividPressed--> KEY_DIVIDE in BrokerTransAnaScreen!!!!");
            int totalTape = 3;

            anaType = (++anaType) % totalTape;
            // if (anaType == 0) {
            // anaType = 1;
            // } else if (anaType == 1) {
            // anaType = 2;
            // } else if (anaType == 2) {
            // anaType = 0;
            // } else {
            // anaType = 0;
            // }

            dividPressed();

            break;
        case ScreenAction.KEY_ADD:
            if (getAnaType() == ANABYINDUSTRY) {
                brokerTransAnaTablePanel.scrollPane.scroll(SwingConstants.VERTICAL, 1);
            }
            break;
        case ScreenAction.KEY_SUBTRANT:
            if (getAnaType() == ANABYINDUSTRY) {
                brokerTransAnaTablePanel.scrollPane.scroll(SwingConstants.VERTICAL, -1);
            }
            break;
        case ScreenAction.KEY_DECIMAL:
            // System.out.println("KEY_DECIMAL pressed in BrokerTransAnaScreen");
            int dateIndex = topPanel.getDateComboBox().getSelectedIndex();
            dateIndex = (++dateIndex) % 5;
            String dateStr = unFormatDateStr(topPanel.getDateComboBox().getItemAt(dateIndex).toString());
            topPanel.getDateComboBox().setSelectedIndex(dateIndex);

            String brokerNameStr = topPanel.getBrokerTextField().getText();
            // System.out.println("In BrokerTrnasAnalysisScreen,brokerNameStr1="+brokerNameStr
            // );

            String brokerCode = "";
            if (getActivePanel() == anaBrokerTransPanel && !"".equals(brokerNameStr)) {
                brokerCode = topPanel.getBrokerCodeStr();
                // System.out.println("In BrokerTrnasAnalysisScreen,brokerNameStr2="+brokerNameStr
                // );
            }
            getActivePanel().changeDate(dateStr);

            if (getActivePanel() == anaBrokerTransPanel && !"".equals(brokerCode)) {
                topPanel.setBrokerSearchDone(true);
                topPanel.setDecimalPressed(true);
            } else {
                topPanel.setDecimalPressed(false);
            }

            break;
        default:
            break;
        }
    }

    private String unFormatDateStr(String date) {
        String[] strs = date.split("/");
        String newDateStr = strs[2] + strs[1] + strs[0];
        return newDateStr;
    }

    @Override
    public void setFocus() {
        topPanel.setFocus(anaType);
    }

    public void dividPressed() {
        // topPanel.setUserAction(true);
        topPanel.changeHeader(anaType);
        changePanel(anaType);
    }

    public TopPanel getTopPanel() {
        return topPanel;
    }

    public void setTopPanel(TopPanel topPanel) {
        this.topPanel = topPanel;
    }

    public boolean needTransCode() {
        return true;
    }

    public JTextField getTextField() {
        return getTopPanel().getSecuritiesTextField();
    };
}
