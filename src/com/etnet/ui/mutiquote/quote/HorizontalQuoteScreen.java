package com.etnet.ui.mutiquote.quote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.multiquote.panel.HorizontalAShareQuotePanel;
import com.etnet.ui.comm.IQLayer;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.miq.ScreenViewType;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.MutiQuoteScreen;
import com.etnet.ui.mutiquote.quote.special.HorizontalQuoteHeaderPanel;
import com.etnet.ui.singlequote.HeaderPanel;
import com.etnet.ui.translog.Util;

public class HorizontalQuoteScreen extends PluginQuoteScreen {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    protected HeaderPanel headerPanel;
    private String currHCode = "";
    private String currACode = "";
    private String currUnderlyingCode = "";
    private String currIndustryCode = "";
    protected IQLayer layer;
    protected HorizontalHShareQuotePanel hShareQuotePanel;
    protected HorizontalAShareQuotePanel aShareQuotePanel;

    public HorizontalQuoteScreen(IQViewPortControlBar controlBar) {
        this.controlBar = controlBar;
        this.setScreenViewType(ScreenViewType.FIQ_MQ);
        this.createGUI();
        setCdSearchJPanel(headerPanel.cdSearchJPanel);
        this.setColor();
        this.setFont();
        this.setText();
    }

    public HorizontalQuoteScreen(IQViewPortControlBar controlBar, IQViewPort viewPort) {
        this.setViewPort1(viewPort);
        this.controlBar = controlBar;
        this.setScreenViewType(ScreenViewType.FIQ_MQ);
        this.createGUI();
        setCdSearchJPanel(headerPanel.cdSearchJPanel);
        this.setColor();
        this.setFont();
        this.setText();
    }

    /**
     * Create GUI for this screen.
     */
    protected void createGUI() {
        headerPanel = new HorizontalQuoteHeaderPanel(this, this.controlBar);
        this.setHeaderPanel(headerPanel);
        hShareQuotePanel = new HorizontalHShareQuotePanel(this);
        aShareQuotePanel = new HorizontalAShareQuotePanel(this);
        layer = new IQLayer();
        layer.addLayer("0", hShareQuotePanel);
        layer.addLayer("1", aShareQuotePanel);

        final double BH = (590D - MutiQuoteScreen.getDividerSize()) / 2;
        double[][] size = { { TableLayout.FILL }, { 40 / BH, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(headerPanel, "0, 0");
        this.add(layer, "0, 1");
    }

    @Override
    public void inactive() {
        if (isActive()) {
            /* remove request */
            this.doRequest(false);
            if (layer.getActivePanel() == hShareQuotePanel) {
                hShareQuotePanel.inactive();
            } else if (layer.getActivePanel() == aShareQuotePanel) {
                aShareQuotePanel.inactive();
            }
            this.clearData();
            this.setActive(false);
        }
    }

    public void reconnect() {
        if (isActive()) {
            if (layer.getActivePanel() == hShareQuotePanel) {
                hShareQuotePanel.reconnect();
            }
        }
    }

    @Override
    public void update(DataStruct obj) {
        final DataStruct dataStruct = obj;
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                if (!isActive()) {
                    return;
                }
                if (layer.getActivePanel() == hShareQuotePanel) {
                    hShareQuotePanel.update(dataStruct);
                }
                QuoteQueue quoteQueue = null;
                boolean isSnapshort = false;
                if (dataStruct instanceof QuoteQueue) {
                    quoteQueue = (QuoteQueue) dataStruct;
                    isSnapshort = quoteQueue.isSnapShot();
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

                    if (codeToFieldPanelMap == null) {
                        return;
                    }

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
                        if (layer.getActivePanel() == aShareQuotePanel) {
                            aShareQuotePanel.update(key, value);
                        }
                        panelList = fieldToPanelMap.get(key);
                        if ((panelList == null) || (panelList.size() <= 0)) {
                            continue;
                        } else {
                            for (int j = 0; j < panelList.size(); j++) {
                                panel = (IQPanel) panelList.get(j);
                                if (panel != null) {
                                    panel.refresh(key, value, isSnapshort);
                                }
                            }
                        }
                    }
                }
            }
        });

    }

    public void changeSecCode(String newCode) {
        if ((newCode == null) || (newCode.trim().equals(""))) {
            System.err.println("[" + this.getClass().getSimpleName() + "] invalid security code !");
            return;
        }

        boolean isAshare = StaticDataController.isAShareCode(newCode);
        if (isAshare) {
            if (this.layer.getActivePanel() != aShareQuotePanel) {
                this.layer.switchLayer(1);
                headerPanel.setBackground(ResManager.getColor("SHHongKong.HeaderColor"));
            }
            this.saveSecCode(newCode);
            newCode = Util.formatAShareCode(newCode);
        } else {
            if (this.layer.getActivePanel() != hShareQuotePanel) {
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

        currACode = null;
        currIndustryCode = null;

        if (newSecType == DataLoadScreen.SEC_TYPE_STOCK) {
            if (StaticDataController.isAShareCode(newCode)) {
                currIndustryCode = StaticDataController.getAShareIndustryCode(newCode);
            } else {
                currIndustryCode = StaticDataController.getIndustryCode(newCode);
            }
            currACode = StaticDataController.getAShareCode(newCode);
        } else if ((newSecType == DataLoadScreen.SEC_TYPE_WARR) || (newSecType == DataLoadScreen.SEC_TYPE_CBBC)) {
            currUnderlyingCode = StaticDataController.getUnderlyingCode(newCode);
        }
        this.clearData();
        headerPanel.changeSecCode(newCode);
        currHCode = newCode;
        // register field id
        headerPanel.regFieldsToScreen(false);
        layer.getActivePanel().changeSecCode(newCode);
        /* add request */
        this.doRequest(true);

        if (isMainControlScr()) {
            this.getMutiQuoteScreen().changeLockedSecCode(newCode);
        }
    }

    @Override
    public void clearData() {
        headerPanel.clearData();
        layer.clearData();
    }

    @Override
    public void setColor() {
        Color bgColor = ResManager.getColor("BigTabbedPanelBgColor");
        this.setBackground(bgColor);
        layer.setColor();
    }

    @Override
    public void setFont() {
        headerPanel.setFont();
        layer.setFont();
    }

    @Override
    public void setText() {
        headerPanel.setText();
        layer.setText();
    }

    @Override
    public JTextField getSecCodeInputTextField() {
        return headerPanel.getTextField();
    }

    public void setFocus() {
        headerPanel.getTextField().requestFocusInWindow();
    }

    @Override
    public void keyPressed(int key) {
        if (layer.getActivePanel() == this.hShareQuotePanel) {
            hShareQuotePanel.keyPressed(key);
        } else if (layer.getActivePanel() == this.aShareQuotePanel) {
            aShareQuotePanel.keyPressed(key);
        }
    }

    public boolean isNeedSetDefaultFocus() {
        return true;
    }

    public void setLocked(boolean isLocked) {
    }

    public void destroy() {
        headerPanel.setScreen(null);
        headerPanel.cdSearchJPanel.destory();
        codeToFieldPanelMap.clear();
        codeToFieldPanelMap = null;
        commandController = null;
        mutiQuoteScreen = null;
        currHCode = null;
        currACode = null;
        currHCode = null;
        currUnderlyingCode = null;
        headerPanel.removeAll();
        headerPanel = null;
        hShareQuotePanel.destroy();
        this.aShareQuotePanel.destory();
    }

    public HeaderPanel getHorizontalQuoteHeaderPanel() {
        return headerPanel;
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

    public HeaderPanel getHeaderPanel() {
        return headerPanel;
    }

    public JTextField getTextField() {
        return getHorizontalQuoteHeaderPanel().getTextField();
    };
}
