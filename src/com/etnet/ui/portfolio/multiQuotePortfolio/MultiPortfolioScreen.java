package com.etnet.ui.portfolio.multiQuotePortfolio;

import info.clearthought.layout.TableLayout;

import java.util.Map;
import java.util.Vector;

import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.AccessRightController;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.PluginScreen;
import com.etnet.ui.mutiquote.temp.PortfolioScreenBuilder;
import com.etnet.ui.translog.Util;

public class MultiPortfolioScreen extends PluginScreen {

    public MultiPortfolioScreen(Integer ID) {
        createGUI();
    }

    IQViewPortControlBar bar;
    int viewType;
    int position;
    String posViewTarget;// The target to recognize the panel in which position and with which viewtype.
    int portforlioCode = 1;

    public int getViewType() {
        return viewType;
    }

    public void setViewType(int viewType) {
        this.viewType = viewType;
    }

    public IQViewPortControlBar getBar() {
        return bar;
    }

    public void setBar(IQViewPortControlBar bar) {
        this.bar = bar;
    }

    // public MultiPortfolioScreen(IQViewPortControlBar bar, int viewType) {
    // this.bar = bar;
    // this.viewType = viewType;
    // createGUI();
    // }

    public MultiPortfolioScreen(IQViewPortControlBar bar, int position, int viewType) {
        this.bar = bar;
        this.position = position;
        this.viewType = viewType;
        // System.out.println("position : " + position + ", viewType : " + viewType);
        createGUI();
        setCdSearchJPanel(portfolioPanel.topPanel.cdSearchJPanel);
    }

    protected String constructTarget() {
        return String.valueOf(position) + String.valueOf(viewType);
    }

    // PortfolioTablePanel tablePanel = new PortfolioTablePanel(this);
    // PortfolioTopPanel topPanel = new PortfolioTopPanel(this);
    MultiPortfolioPanel portfolioPanel;
    // SummaryPanel summaryPanel = new SummaryPanel(this);
    InnerPanel activePanel;

    public void createGUI() {
        double[][] size = { { TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.posViewTarget = constructTarget();
        if (PortfolioScreenBuilder.mutiPortMap.get(posViewTarget) != null) {
            portforlioCode = Integer.valueOf(PortfolioScreenBuilder.mutiPortMap.get(posViewTarget));
            if (!AccessRightController.getInstance().isHaveAShareAccessRight()) {
                // if a share item, no a share right.change it to portfolio 1
                portforlioCode = portforlioCode == Util.getPortfolioAShareCode() ? 0 : portforlioCode;
            }
        }
        portfolioPanel = new MultiPortfolioPanel(this);
        this.add(portfolioPanel, "0,0");
        activePanel = portfolioPanel;

        portfolioPanel.setPosViewTarget(posViewTarget);
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            activePanel.setActive(isActive);
        }
    }

    public void update(DataStruct dataStruct) {
        try {
            activePanel.update(dataStruct);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void active(String code) {
        this.setActive(true);
    }

    public void active(Map<Object, Object> linkInfoMap) {
        if (!this.isActive()) {
            this.setActive(true);
        }

        this.isActive = true;
    }

    public void inactive() {
        this.setActive(false);
    }

    public static void main(String[] args) {
        // PortfolioScreen screen = new PortfolioScreen(null);
        // Util.testPanel(screen, 890, 593);
    }

    public void showSetupDialog() {
        portfolioPanel.showSetupDialog();
    }

    public void clearData() {
    }

    public void regFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public void setColor() {
        portfolioPanel.setColor();
        // summaryPanel.setColor();
    }

    public void setFont() {
        portfolioPanel.setFont();
        // summaryPanel.setFont();
    }

    public void setText() {
        portfolioPanel.setText();
        // summaryPanel.setText();
    }

    public int getPortfolioCode() {
        return this.portforlioCode;
    }

    public void unRegFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    // public SummaryPanel getSummaryPanel() {
    // return summaryPanel;
    // }

    // public void setSummaryPanel(SummaryPanel summaryPanel) {
    // this.summaryPanel = summaryPanel;
    // }

    public MultiPortfolioPanel getPortfolioPanel() {
        return portfolioPanel;
    }

    public void setPortfolioPanel(MultiPortfolioPanel portfolioPanel) {
        this.portfolioPanel = portfolioPanel;
    }

    public void changeSecCode(String newCode) {
    }

    public void destroy() {
        portfolioPanel.destory();
        this.removeAll();
        this.revalidate();
        this.repaint();
    }

    public IQTextField getSecCodeInputTextField() {
        return null;
    }

    public void setFocus() {
        super.setFocus();
        activePanel.setFocus();
    }

    public boolean isNeedSetDefaultFocus() {
        return true;
    }

    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_SUBTRANT:
            portfolioPanel.tablePanel.scrollPane.scroll(SwingConstants.VERTICAL, -1);
            break;
        case ScreenAction.KEY_ADD:
            portfolioPanel.tablePanel.scrollPane.scroll(SwingConstants.VERTICAL, 1);
            break;
        case ScreenAction.KEY_LEFT:
            portfolioPanel.tablePanel.scrollPane.scroll(SwingConstants.HORIZONTAL, -1);
            break;
        case ScreenAction.KEY_RIGHT:
            portfolioPanel.tablePanel.scrollPane.scroll(SwingConstants.HORIZONTAL, 1);
            break;
        default:
            break;
        }
    }

    public void reconnect() {
        this.setActive(false);
        this.setActive(true);
    }

    public JTextField getTextField() {
        return getPortfolioPanel().getTopPanel().getStockField();
    }

    public String getCode() {
        if (getPortfolioPanel().getTopPanel().getPortfolioCode() == Util.getPortfolioAShareCode()) {
            return StaticConst.DEFAULTCODE_SH;
        } else {
            return StaticConst.DEFAULTCODE_HK;
        }

    }
}
