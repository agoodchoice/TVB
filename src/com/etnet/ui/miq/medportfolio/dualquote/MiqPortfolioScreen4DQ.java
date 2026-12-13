package com.etnet.ui.miq.medportfolio.dualquote;

import info.clearthought.layout.TableLayout;

import java.util.Map;
import java.util.Vector;

import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.temp.PortfolioScreenBuilder;

public class MiqPortfolioScreen4DQ extends Screen {

    // public MiqPortfolioScreen4DQ(Integer ID) {
    // createGUI();
    // }

    public MiqPortfolioScreen4DQ(Screen screen) {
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

    public MiqPortfolioScreen4DQ(IQViewPortControlBar bar, int position, int viewType) {
        this.bar = bar;
        this.position = position;
        this.viewType = viewType;
        // System.out.println("position : " + position + ", viewType : " + viewType);
        createGUI();
    }

    protected String constructTarget() {
        return String.valueOf(position) + String.valueOf(viewType);
    }

    // PortfolioTablePanel tablePanel = new PortfolioTablePanel(this);
    // PortfolioTopPanel topPanel = new PortfolioTopPanel(this);
    MiqPortfolioPanel4DQ portfolioPanel;
    // SummaryPanel summaryPanel = new SummaryPanel(this);
    InnerPanel activePanel;

    public void createGUI() {
        double[][] size = { { TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.posViewTarget = constructTarget();
        if (PortfolioScreenBuilder.mutiPortMap.get(posViewTarget) != null) {
            portforlioCode = Integer.valueOf(PortfolioScreenBuilder.mutiPortMap.get(posViewTarget));
        }
        portfolioPanel = new MiqPortfolioPanel4DQ(this);
        this.add(portfolioPanel, "0,0");
        activePanel = portfolioPanel;

        // portfolioPanel.setPosViewTarget(posViewTarget);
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
        // Object option = linkInfoMap.get(StaticConst.SCREENPARAM_OPTION);
        // if (option == StaticConst.SCREENOPTION_PORTFOLIO_SUMMARY) {
        // if (activePanel == portfolioPanel) {
        // changePanel();
        // } else {
        // if (!this.isActive()) {
        // this.setActive(true);
        // }
        // }
        // } else {
        // // if (activePanel == summaryPanel) {
        // // changePanel();
        // // } else {
        if (!this.isActive()) {
            this.setActive(true);
        }
        // // }
        // }
        this.isActive = true;
    }

    // public void changePanel() {
    // if (activePanel == portfolioPanel) {
    // this.remove(portfolioPanel);
    // portfolioPanel.setActive(false);
    // this.add(summaryPanel, "0,0");
    // summaryPanel.setActive(true);
    // activePanel = summaryPanel;
    // Map map = IQController.getInstance().getOldParamMap(IQClient.PORTFOLIO_ID);
    // map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_PORTFOLIO_SUMMARY);
    // this.revalidate();
    // this.repaint();
    // } else {
    // this.remove(summaryPanel);
    // summaryPanel.setActive(false);
    // this.add(portfolioPanel, "0,0");
    // portfolioPanel.setActive(true);
    // activePanel = portfolioPanel;
    // Map map = IQController.getInstance().getOldParamMap(IQClient.PORTFOLIO_ID);
    // map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_PORTFOLIO_DEFAULTSCREEN);
    // this.revalidate();
    // this.repaint();
    // }
    // }

    // public static final int SHOW_PORTFOLIO = 0;
    // public static final int SHOW_SUMMARY = 1;

    // public void setShowView(int showMode) {
    // if (showMode == SHOW_PORTFOLIO) {
    // if (activePanel == summaryPanel) {
    // changePanel();
    // }
    // } else {
    // if (activePanel == portfolioPanel) {
    // changePanel();
    // }
    // }
    // }

    public void updateScreen() {
        // if (activePanel == portfolioPanel)
        portfolioPanel.updateScreen();
        // else {
        // summaryPanel.updateScreen();
        // }
    }

    public void inactive() {
        this.setActive(false);
    }

    public void reconnect() {
        this.setActive(false);
        this.setActive(true);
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

    public MiqPortfolioPanel4DQ getPortfolioPanel() {
        return portfolioPanel;
    }

    public void setPortfolioPanel(MiqPortfolioPanel4DQ portfolioPanel) {
        this.portfolioPanel = portfolioPanel;
    }

    public void changeSecCode(String newCode) {
    }

    public void destroy() {
    }

    public IQTextField getSecCodeInputTextField() {
        return null;
    }

    public void setFocus() {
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

    public MiqPortfolioTopPanel4DQ getTopPanel() {
        return portfolioPanel.topPanel;
    }

    public JTextField getTextField() {
        return getTopPanel().getStockField();
    }
}
