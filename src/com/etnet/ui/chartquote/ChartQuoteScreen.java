package com.etnet.ui.chartquote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.event.KeyEvent;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.multiquote.panel.ChartQuoteShStockPanel;
import com.etnet.ui.comm.IQLayer;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.miq.ScreenViewType;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.quote.PluginQuoteScreen;
import com.etnet.ui.singlequote.InlineWarrantPopup;
import com.etnet.ui.translog.Util;

public class ChartQuoteScreen extends PluginQuoteScreen {

    ChartQuoteHeaderPanel headerPanel;

    private String currHCode = "";
    private String currACode = "";
    private String currUnderlyingCode = "";
    private String currIndustryCode = "";
    protected IQLayer layer;
    protected ChartQuoteHkStockPanel hkStkChartQuotePanel;
    protected ChartQuoteShStockPanel shStkChartQuotePanel;

    private static ChartQuoteScreen chartQuoteScreen;

    public static ChartQuoteScreen getInstance() {
        if (chartQuoteScreen == null) {
            chartQuoteScreen = new ChartQuoteScreen(null);
        }
        return chartQuoteScreen;
    }

    private ChartQuoteScreen(IQViewPortControlBar controlBar) {
        this.setScreenViewType(ScreenViewType.FIQ_MQ_CHART);
        this.createGUI();
        setCdSearchJPanel(headerPanel.cdSearchJPanel);
        this.setColor();
        this.setFont();
        this.setText();
        this.setScreenViewType(ScreenViewType.FIQ_MQ_CHART);
    }

    /**
     * Change security code.
     * 
     * @param newCode
     */
    public void changeSecCode(String newCode) {
        if ((newCode == null) || (newCode.trim().equals(""))) {
            System.err.println("[" + this.getClass().getSimpleName() + "] invalid security code !");
            return;
        }

        boolean isAshare = StaticDataController.isAShareCode(newCode);
        if (isAshare) {
            if (this.layer.getActivePanel() != shStkChartQuotePanel) {
                this.layer.switchLayer(1);
                headerPanel.setBackground(ResManager.getColor("SHHongKong.HeaderColor"));
            }
            this.saveSecCode(newCode);
            newCode = Util.formatAShareCode(newCode);
        } else {
            if (this.layer.getActivePanel() != hkStkChartQuotePanel) {
                this.layer.switchLayer(0);
                headerPanel.setBackground(ResManager.getColor("TitleBarBGColor"));
            }
            newCode = Util.codeTrim(newCode);
            this.saveSecCode(newCode);
        }

        /* remove request */
        this.doRequest(false);
        codeToFieldPanelMap.clear();

        int newSecType = Util.getSecType(newCode);
        newSecType = (newSecType == DataLoadScreen.SEC_TYPE_NONE) ? DataLoadScreen.SEC_TYPE_STOCK : newSecType;

        boolean newHasAShare = false;
        currACode = null;
        currIndustryCode = null;

        if (newSecType == DataLoadScreen.SEC_TYPE_STOCK) {
            currIndustryCode = StaticDataController.getIndustryCode(newCode);
            currACode = StaticDataController.getAShareCode(newCode);
            if ((currACode != null) && (!currACode.trim().equals(""))) {
                newHasAShare = true;
            }
        } else if ((newSecType == DataLoadScreen.SEC_TYPE_WARR) || (newSecType == DataLoadScreen.SEC_TYPE_CBBC)) {
            currUnderlyingCode = StaticDataController.getUnderlyingCode(newCode);
        }
        if (isAshare) {
            currIndustryCode = StaticDataController.getAShareIndustryCode(newCode);
        }

        this.clearData();

        currHCode = newCode;
        headerPanel.changeSecCode(newCode);
        headerPanel.regFieldsToScreen(false);

        layer.getActivePanel().changeSecCode(newCode);
        /* add request */
        this.doRequest(true);
        headerPanel.addHistory(Util.getDisCode(newCode));
        InlineWarrantPopup.getInstance().setVisible(false);
    }

    /**
     * Create GUI for this screen.
     */
    private void createGUI() {
        headerPanel = new ChartQuoteHeaderPanel(this, false);
        this.add(headerPanel, "0, 0, 1, 0");
        this.setHeaderPanel(headerPanel);
        hkStkChartQuotePanel = new ChartQuoteHkStockPanel(this);
        shStkChartQuotePanel = new ChartQuoteShStockPanel(this);
        layer = new IQLayer();
        layer.addLayer("0", hkStkChartQuotePanel);
        layer.addLayer("1", shStkChartQuotePanel);

        final double BH = 590D;
        final double headerPanelWidth = 40 / BH;

        double[][] mainLayoutSize = { { TableLayout.FILL }, { headerPanelWidth, TableLayout.FILL } };
        this.setLayout(new TableLayout(mainLayoutSize));
        this.add(headerPanel, "0, 0");
        this.add(layer, "0, 1");

    }

    public void active(String code) {
        if (isActive()) {
            return;
        }

        if (code == null) {
            code = currHCode;
        }

        if (code == null || code.trim().equals("")) {
            code = StaticConst.DEFAULTCODE_HK;
        }

        code = Util.codeTrim(code);
        hkStkChartQuotePanel.getChartPanel().setCommandController(commandController);
        shStkChartQuotePanel.getChartPanel().setCommandController(commandController);
        codeToFieldPanelMap.clear();
        this.changeSecCode(code);

        this.setActive(true);
        this.setFocus();

    }

    public void inactive() {
        if (isActive()) {
            hkStkChartQuotePanel.getChartPanel().inactive();
            shStkChartQuotePanel.getChartPanel().inactive();
            this.doRequest(false);
            this.clearData();
            this.setActive(false);
        }
    }

    @Override
    public void update(DataStruct obj) {
        final DataStruct dataStruct = obj;
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                QuoteQueue quoteQueue = null;
                boolean isSnapshot = false;
                if (dataStruct instanceof QuoteQueue) {
                    quoteQueue = (QuoteQueue) dataStruct;
                    isSnapshot = quoteQueue.isSnapShot();
                } else {
                    System.err.println("err data struct ! ");
                    return;
                }

                if (quoteQueue == null) {
                    return;
                }
                QuoteStruct struct = null;
                for (int i = 0; i < quoteQueue.size(); i++) {
                    struct = quoteQueue.getStruct(i);
                    if (struct == null) {
                        continue;
                    }

                    String code = struct.getCode();
                    Map<String, List<IQPanel>> fieldToPanelMap = null;
                    fieldToPanelMap = codeToFieldPanelMap.get(code);
                    if ((fieldToPanelMap == null) || (fieldToPanelMap.size() <= 0)) {
                        return;
                    }

                    Map<String, Object> fieldToValueMap = struct.getFieldValueMap();
                    Set set = fieldToValueMap.entrySet();
                    Iterator iter = set.iterator();

                    Map.Entry<String, Object> entry = null;
                    String key = null;
                    Object value = null;
                    List<IQPanel> panelList = null;
                    IQPanel panel = null;

                    while (iter.hasNext()) {
                        entry = (Map.Entry) iter.next();
                        key = entry.getKey();
                        value = entry.getValue();
                        panelList = fieldToPanelMap.get(key);
                        if ((panelList == null) || (panelList.size() <= 0)) {
                            continue;
                        } else {
                            for (int j = 0; j < panelList.size(); j++) {
                                panel = (IQPanel) panelList.get(j);
                                if (panel != null) {
                                    panel.refresh(key, value, isSnapshot);
                                }
                            }
                        }
                    }
                }
            }
        });
    }

    @Override
    public void clearData() {
        headerPanel.clearData();
        layer.getActivePanel().clearData();
    }

    public String getIndustryCode() {
        return currIndustryCode;
    }

    public String getUnderlyingCode() {
        return currUnderlyingCode;
    }

    public String getRelatedACode() {
        return currACode;
    }

    public String getCode() {
        return currHCode;
    }

    /**
     * Set color for screen
     */
    public void setColor() {
        Color backgroundColour = ResManager.getColor("BigTabbedPanelBgColor");
        hkStkChartQuotePanel.setBackground(backgroundColour);
        shStkChartQuotePanel.setBackground(backgroundColour);
        layer.setColor();
        hkStkChartQuotePanel.setColor();
        shStkChartQuotePanel.setColor();
    }

    public void setFont() {
        headerPanel.setFont();
        hkStkChartQuotePanel.setFont();
        shStkChartQuotePanel.setFont();
    }

    public void setText() {
        headerPanel.setText();
        hkStkChartQuotePanel.setText();
        shStkChartQuotePanel.setText();
    }

    public void windowDeIconified() {
        this.setFocus();
    }

    public void setFocus() {
        headerPanel.setFocus();
    }

    public void keyAction(int key) {
        switch (key) {
        case KeyEvent.VK_DELETE: {
            if (layer.getActivePanel() == this.hkStkChartQuotePanel) {
                hkStkChartQuotePanel.keyAction(key);
            } else if (layer.getActivePanel() == this.shStkChartQuotePanel) {
                shStkChartQuotePanel.keyAction(key);
            }
            break;
        }
        case KeyEvent.VK_ADD:
        case KeyEvent.VK_SUBTRACT:
        case KeyEvent.VK_UP:
        case KeyEvent.VK_DOWN:
        case KeyEvent.VK_LEFT:
        case KeyEvent.VK_RIGHT: {
            if (layer.getActivePanel() == this.hkStkChartQuotePanel) {
                hkStkChartQuotePanel.getChartPanel().keyPressed(key);
            } else if (layer.getActivePanel() == this.shStkChartQuotePanel) {
                shStkChartQuotePanel.getChartPanel().keyPressed(key);
            }
            break;
        }
        default:
            break;
        }
    }

    @Override
    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_DECIMAL: {
            if (layer.getActivePanel() == this.hkStkChartQuotePanel) {
                hkStkChartQuotePanel.keyPressed(key);
            } else if (layer.getActivePanel() == this.shStkChartQuotePanel) {
                shStkChartQuotePanel.keyPressed(key);
            }
            break;
        }
        case KeyEvent.VK_ADD:
        case KeyEvent.VK_SUBTRACT:
        case ScreenAction.KEY_UP:
        case ScreenAction.KEY_DOWN:
        case ScreenAction.KEY_LEFT:
        case ScreenAction.KEY_RIGHT: {
            if (layer.getActivePanel() == this.hkStkChartQuotePanel) {
                hkStkChartQuotePanel.getChartPanel().keyPressed(key);
            } else if (layer.getActivePanel() == this.shStkChartQuotePanel) {
                shStkChartQuotePanel.getChartPanel().keyPressed(key);
            }
            break;
        }
        default:
            break;
        }
    }

    public TabPanel getNextTabPanel(List<TabPanel> enableList, TabPanel currTabPanel) {
        TabPanel nextTabPanel = null;
        if ((enableList != null) && (enableList.size() > 0) && (currTabPanel != null)) {
            int i = enableList.indexOf(currTabPanel);
            int max = enableList.size();
            nextTabPanel = enableList.get((++i) % max);
        }
        return nextTabPanel;
    }

    @Override
    public void destroy() {
        // do nothing here, because of this class only have one instance.
    }

    @Override
    public JTextField getSecCodeInputTextField() {
        return headerPanel.getTextField();
    }

    public ChartQuoteHeaderPanel getHeaderPanel() {
        return headerPanel;
    }

    @Override
    public JTextField getTextField() {
        return getHeaderPanel().getTextField();
    }
}
