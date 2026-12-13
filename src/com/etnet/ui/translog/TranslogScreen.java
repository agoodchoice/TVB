package com.etnet.ui.translog;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import javax.swing.JPanel;
import javax.swing.JTextField;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.singlequote.HeaderPanel;

/**
 * transaction screen
 * 
 * @author larry
 */
public class TranslogScreen extends TranslogBaseScreen {

    private String currHCode = "";
    private Set<String> fieldSet = new HashSet<String>();

    public TranslogScreen(Integer ID) {
        super(ID);
        screenType = StaticConst.SCREEN_TYPE_TRANSACTION;
        this.createGUI();
        setCdSearchJPanel(getHeaderPanel().cdSearchJPanel);
        this.setColor();
        this.setFont();
        this.setText();
    }

    public void createGUI() {
        updateScreen = new UpdateScreen();
        headerPanel = new HeaderPanel(updateScreen, true);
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
        if (code == null || StaticDataController.isAShareCode(code)) {
            if (updateScreen.getCode() == null || updateScreen.getCode().equals("")) {
                code = StaticConst.DEFAULTCODE_HK;
            } else {
                code = updateScreen.getCode();
            }
        }
        active(code);
    }

    /**
     * to show another stock data,if the stock code is same with current,the change action will not happen
     * 
     * @param code
     */
    public void changeCode(final String code) {
        if ((code == null || code.equals(""))) {
            return;
        }
        if (StaticDataController.isAShareCode(code)) {
            IQController.getInstance().userPressedMenuitem(
                                                           IQClient.SH_ASHARES_TRANS_ID,
                                                           IQController.putCode(IQClient.SH_ASHARES_TRANS_ID, Util
                                                                   .formatAShareCode(code)));
            return;
        }

        clearData();
        updateScreen.changeCode(code);
        filterPanel.addField(this.fieldSet);
        wholeDayPanel.addField(this.fieldSet);
        summaryPanel.addField(this.fieldSet);
        transChartPanel.addField(this.fieldSet);

        Thread t = new Thread(new Runnable() {
            public void run() {
                quoteCommandController.subscribeCodeTrans(code, new Vector<String>(fieldSet), TranslogScreen.this);
            }
        });
        t.start();
        restartTimer();
        currHCode = code;
        headerPanel.addHistory(code);
    }

    /**
     * when system reconnect to Steam Server, we need to send the Only HTTP request to HTTP Server. SS request has been
     * done in Data process layer.
     */
    public void reconnect() {

        quoteCommandController.unSubscribeCode(currHCode, new Vector<String>(fieldSet), TranslogScreen.this);

        quoteCommandController.subscribeCodeTrans(currHCode, new Vector<String>(fieldSet), TranslogScreen.this);

    }

    @Override
    public String getCodeForController() {
        return currHCode;
    }

    public void changeSecCode(String code) {
        changeCode(code);
    }

    public void clearData() {
        if (fieldSet != null && fieldSet.size() > 0) {
            quoteCommandController.unSubscribeCode(currHCode, new Vector(fieldSet), this);
        }

        fieldSet = new HashSet();
        headerPanel.clearData();
        filterPanel.clearData();
        wholeDayPanel.clearData();
        summaryPanel.clearData();
        transChartPanel.clearData();
        top20PriceChart.clearData();

        this.currHCode = "";
        this.currentTransQueue = null;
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

    static boolean DEBUGMODE = false;

    public void setFocus() {
        super.setFocus();
        headerPanel.setFocus();
    }

    public JTextField getTextField() {
        return getHeaderPanel().getTextField();
    }
}
