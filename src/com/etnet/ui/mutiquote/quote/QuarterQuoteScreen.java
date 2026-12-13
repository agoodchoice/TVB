package com.etnet.ui.mutiquote.quote;

import info.clearthought.layout.TableLayout;

import javax.swing.JTextField;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.multiquote.panel.QuarterAShareQuotePanel;
import com.etnet.ui.comm.IQLayer;
import com.etnet.ui.miq.ScreenViewType;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.MutiQuoteScreen;
import com.etnet.ui.mutiquote.quote.special.QuarterQuoteHeaderPanel;
import com.etnet.ui.singlequote.CommonDataPanel;
import com.etnet.ui.translog.Util;

public class QuarterQuoteScreen extends PluginQuoteScreen {
    private int screenID;
    private QuarterHShareQuotePanel miniQuotePanel;
    private QuarterAShareQuotePanel shangHaiMiniQuotePanel;
    private IQLayer layer;
    private QuarterQuoteHeaderPanel headerPanel;

    public QuarterQuoteScreen(IQViewPortControlBar controlBar) {
        this.setScreenViewType(ScreenViewType.FIQ_MQ);
        this.controlBar = controlBar;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    public QuarterQuoteScreen(IQViewPortControlBar controlBar, IQViewPort viewPort) {
        this.setViewPort1(viewPort);
        this.setScreenViewType(ScreenViewType.FIQ_MQ);
        this.controlBar = controlBar;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    /**
     * Create GUI for this screen.
     */
    private void createGUI() {
        headerPanel = new QuarterQuoteHeaderPanel(this, controlBar);
        this.setHeaderPanel(headerPanel);
        setCdSearchJPanel(this.headerPanel.cdSearchJPanel);
        miniQuotePanel = new QuarterHShareQuotePanel(this);
        shangHaiMiniQuotePanel = new QuarterAShareQuotePanel(this);
        layer = new IQLayer();
        layer.addLayer("0", miniQuotePanel);
        layer.addLayer("1", shangHaiMiniQuotePanel);
        final double BH = MutiQuoteScreen.getViewPortSize(IQViewPort.QUARTER_VIEW_PORT).getHeight();
        double[][] size = { { TableLayout.FILL }, { 40 / BH, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(headerPanel, "0,0");
        this.add(layer, "0,1");
    }

    public void changeSecCode(String newCode) {
        if ((newCode == null) || (newCode.trim().equals(""))) {
            System.err.println("[" + this.getClass().getSimpleName() + "] invalid security code !");
            return;
        }
        newCode = Util.getDisCode(newCode);
        this.saveSecCode(Util.getDisCode(newCode));
        if (this.layer.getActivePanel() == shangHaiMiniQuotePanel) {
            boolean isAshare = StaticDataController.isAShareCode(Util.formatAShareCode(newCode));
            if (isAshare) {
                newCode = Util.formatAShareCode(newCode);
            } else {
                this.layer.switchLayer(0);
                headerPanel.setBackground(ResManager.getColor("TitleBarBGColor"));
                newCode = Util.codeTrim(newCode);
            }
        } else {
            boolean isAshare = StaticDataController.isAShareCode(newCode);
            if (isAshare) {
                this.layer.switchLayer(1);
                headerPanel.setBackground(ResManager.getColor("SHHongKong.HeaderColor"));
                newCode = Util.formatAShareCode(newCode);
            } else {
                newCode = Util.codeTrim(newCode);
            }
        }

        /* remove request */
        this.doRequest(false);
        codeToFieldPanelMap.clear();
        this.clearData();

        currHCode = newCode;
        headerPanel.changeSecCode(newCode);
        headerPanel.regFieldsToScreen(false);
        this.layer.getActivePanel().changeSecCode(newCode);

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
        headerPanel.setColor();
        layer.setColor();
        this.setBackground(ResManager.getColor("BigTabbedPanelBgColor"));
    }

    @Override
    public void setFont() {
        headerPanel.setFont();
        layer.setFont();
    }

    @Override
    public void setText() {
        layer.setText();
    }

    public JTextField getSecCodeInputTextField() {
        return headerPanel.getTextField();
    }

    public void setFocus() {
        headerPanel.getTextField().requestFocusInWindow();
    }

    public QuarterQuoteHeaderPanel getQuarterQuoteHeaderPanel() {
        return headerPanel;
    }

    public boolean isNeedSetDefaultFocus() {
        return true;
    }

    public void setLocked(boolean isLocked) {
    }

    public CommonDataPanel getCommonDataPanel() {
        if (this.layer.getActivePanel() == shangHaiMiniQuotePanel) {
            return ((QuarterAShareQuotePanel) this.layer.getActivePanel()).getCommonDataPanel();
        } else if (this.layer.getActivePanel() == miniQuotePanel) {
            return ((QuarterHShareQuotePanel) this.layer.getActivePanel()).getCommonDataPanel();
        }
        return null;
    }

    public int getScreenID() {
        return screenID;
    }

    public void closeOtherCodeSearchView(int id) {
    }

    @Override
    public void destroy() {
        this.miniQuotePanel.destroy();
        shangHaiMiniQuotePanel.destory();
        codeToFieldPanelMap.clear();
        mutiQuoteScreen = null;
        currHCode = null;
        currACode = null;
        currHCode = null;
        currUnderlyingCode = null;
        headerPanel.removeAll();
        headerPanel = null;
    }

    public JTextField getTextField() {
        return getQuarterQuoteHeaderPanel().getTextField();
    };
}
