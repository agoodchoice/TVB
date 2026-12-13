package com.etnet.ui.ashare.translog.screen;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.singlequote.HeaderPanel;
import com.etnet.ui.translog.FilterPanel;
import com.etnet.ui.translog.SummaryPanel;
import com.etnet.ui.translog.TransChartPanel;
import com.etnet.ui.translog.TranslogBaseScreen;
import com.etnet.ui.translog.UpdateScreen;
import com.etnet.ui.translog.Util;
import com.etnet.ui.translog.WholeDayPanel;

/**
 * shhk transaction screen
 */
public class ShHkTranslogScreen extends TranslogBaseScreen {

    private String currSimpleACode = "600000";
    private Set<String> fieldSet = new HashSet<String>();
    private String transCode;

    public ShHkTranslogScreen(Integer ID) {
        super(ID);
        screenType = StaticConst.SCREEN_TYPE_ASHARE_TRANSACTION;
        this.createGUI();
        setCdSearchJPanel(getHeaderPanel().cdSearchJPanel);
        this.setColor();
        this.setFont();
        this.setText();
    }

    /**
     * init panel
     */
    public void createGUI() {
        updateScreen = new UpdateScreen();
        headerPanel = new HeaderPanel(updateScreen, true, true);
        filterPanel = new FilterPanel(this);
        dataPanel1 = new JPanel();
        divPanel = new JPanel();
        wholeDayPanel = new WholeDayPanel(this);
        summaryPanel = new SummaryPanel(this);
        transChartPanel = new TransChartPanel(this);
        top20PriceChart = new TransChartPanel(this, isTop20Chart);
        layoutComponent();
        refreshTop20(15 * 1000);
    }

    public void refreshTop20(int delay) {

        timer = new Timer(delay, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        getCommandController().subscribeTop20(Util.formatAShareCode(currSimpleACode),
                                                              ResManager.getFieldID("Top5TranPrice"),
                                                              ShHkTranslogScreen.this);
                    }
                });
            }
        });
        timer.start();

    }

    private void sendHttpRequest(final String code) {
        new Thread(new Runnable() {
            public void run() {
                //screen.getCommandController().getWarrantata4Chart(screen.getCode(), screen);
                IQController.getInstance().userPressedMenuitem(IQClient.TRANSACTION_ID,
                        IQController.putCode(IQClient.TRANSACTION_ID, code));

            }
        }).start();
    }

    
    public void changeCode(final String newCode) {
        if ((newCode == null || newCode.equals(""))) {
            return;
        }
        String code = Util.formatAShareCode(newCode);
        if (!StaticDataController.isAShareCode(code)) {
        	sendHttpRequest(code);
//            IQController.getInstance().userPressedMenuitem(IQClient.TRANSACTION_ID,
//                                                           IQController.putCode(IQClient.TRANSACTION_ID, code));
            return;
        }
        clearData();
        updateScreen.changeCode(code);
        filterPanel.addField(this.fieldSet);
        wholeDayPanel.addField(this.fieldSet);
        summaryPanel.addField(this.fieldSet);
        transChartPanel.addField(this.fieldSet);
        
        getCommandController()
                .subscribeTop20(Util.formatAShareCode(code), ResManager.getFieldID("Top5TranPrice"), this);
        
        
        quoteCommandController.subscribeQuoteTrans(Util.formatAShareCode(code), new Vector<String>(fieldSet), this);
        transCode = code;
        currSimpleACode = code;
        headerPanel.addHistory(Util.getDisCode(code));
        restartTimer();
    }

    /**
     * when system reconnect to Steam Server, we need to send the Only HTTP request to HTTP Server. SS request has been
     * done in Data process layer.
     */
    public void reconnect() {

        quoteCommandController.unSubscribeCode(Util.formatAShareCode(currSimpleACode), new Vector<String>(fieldSet),
                                               ShHkTranslogScreen.this);
        quoteCommandController.subscribeQuoteTrans(Util.formatAShareCode(currSimpleACode),
                                                   new Vector<String>(fieldSet), ShHkTranslogScreen.this);

    }

    public HeaderPanel getHeaderPanel() {
        return headerPanel;
    }

    @Override
    public String getCodeForController() {
        return transCode;
    }

    @Override
    public boolean isFromAHScreen() {
        return true;
    }

    @Override
    public boolean needTransCode() {
        return true;
    }

    public void changeSecCode(String code) {
        changeCode(code);
    }

    /**
     * this method will unsubscribe fieldid of the screen
     */
    public void clearData() {
        if (fieldSet != null && fieldSet.size() > 0) {
            quoteCommandController.unSubscribeCode(Util.formatAShareCode(currSimpleACode), new Vector(fieldSet), this);
        }

        fieldSet = new HashSet();
        headerPanel.clearData();
        filterPanel.clearData();
        wholeDayPanel.clearData();
        summaryPanel.clearData();
        transChartPanel.clearData();
        top20PriceChart.clearData();

        this.currSimpleACode = "";
        this.currentTransQueue = null;
    }

    public void active(String code) {
        if (updateScreen.getCommandController() == null)
            updateScreen.setCommandController(this.getCommandController());
        if (!isActive()) {
            changeCode(code);
            updateScreen.active(code);
            this.setFocus();
            setActive(true);
        }
    }

    public void active(Map<Object, Object> linkInfoMap) {
        String code = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
        if (code == null || !StaticDataController.isAShareCode(code)) {
            if (updateScreen.getCode() == null || updateScreen.getCode().equals("")) {
                if (AccessRightController.getInstance().isHaveSHShareAccessRight()) {
                    code = StaticConst.DEFAULTCODE_SH;
                    currSimpleACode = StaticConst.DEFAULTCODE_SH;
                } else if (AccessRightController.getInstance().isHaveSZShareAccessRight()) {
                    code = StaticConst.DEFAULTCODE_SZ;
                    currSimpleACode = StaticConst.DEFAULTCODE_SZ;
                }
            } else {
                code = updateScreen.getCode();
            }
        }
        active(code);
    }

    /**
     * set the screen state to be inactive
     */
    public void inactive() {
        clearData();
        setActive(false);
        filterPanel.resetFilter();
        filterPanel.changeTape(0);
        updateScreen.inactive();
        if (timer.isRunning()) {
            timer.stop();
        }
    }

    @Override
    public void setColor() {
        super.setColor();
        headerPanel.setColor();
        Color headPanelBgColor = ResManager.getColor("AShareTitleBarBGColor");
        headerPanel.setBackground(headPanelBgColor);
    }

    public void setFocus() {
        super.setFocus();
        headerPanel.setFocus();
    }

    public JTextField getTextField() {
        return headerPanel.getTextField();
    }
}
