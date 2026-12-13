package com.etnet.ui.miq.medportfolio.defaultscreen;

import info.clearthought.layout.TableLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.JComponent;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.translog.Util;

public class MiqPortfolioScreen extends Screen {

    public MiqPortfolioScreen(Integer ID) {
        super(ID);
        createGUI();
    }

    MedPortfolioPanel portfolioPanel = new MedPortfolioPanel(this);
    // SummaryPanel summaryPanel = new SummaryPanel(this);
    InnerPanel activePanel;

    List<JComponent> focusComponets;
    List<JComponent> focusPortfolio = new ArrayList<JComponent>();
    List<JComponent> focusSummary = new ArrayList<JComponent>();

    public InnerPanel getActivePanel() {
        return activePanel;
    }

    public void createGUI() {
        double[][] size = { { TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(portfolioPanel, "0,0");
        activePanel = portfolioPanel;
        // constructFocus();

    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            activePanel.setActive(isActive);
            if (activePanel == portfolioPanel) {
                focusComponets = focusPortfolio;
            }
            // else if (activePanel == summaryPanel) {
            // focusComponets = focusSummary;
            // }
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
        Object option = linkInfoMap.get(StaticConst.SCREENPARAM_OPTION);
        if (option == StaticConst.SCREENOPTION_PORTFOLIO_SUMMARY) {
            if (activePanel == portfolioPanel) {
                changePanel();
            } else {
                if (!this.isActive()) {
                    this.setActive(true);
                }
            }
            screenType = StaticConst.SCREEN_TYPE_PERFORMANCE_SUMMARY;
        } else {
            // if (activePanel == summaryPanel) {
            // changePanel();
            // } else {
            // if (!this.isActive()) {
            // this.setActive(true);
            // }
            // }
            if (!this.isActive()) {
                this.setActive(true);
            }
            screenType = StaticConst.SCREEN_TYPE_PORTFOLIO;
        }
        this.isActive = true;

    }

    @Override
    public boolean isBelongToFIQ() {
        return false;
    }

    public void changePanel() {
        if (activePanel == portfolioPanel) {
            this.remove(portfolioPanel);
            portfolioPanel.setActive(false);
            // this.add(summaryPanel, "0,0");
            // summaryPanel.setActive(true);
            // activePanel = summaryPanel;
            Map map = IQController.getInstance().getOldParamMap(IQClient.PORTFOLIO_ID);
            map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_PORTFOLIO_SUMMARY);
            this.revalidate();
            this.repaint();
            focusComponets = focusSummary;
        } else {
            // this.remove(summaryPanel);
            // summaryPanel.setActive(false);
            this.add(portfolioPanel, "0,0");
            portfolioPanel.setActive(true);
            activePanel = portfolioPanel;
            Map map = IQController.getInstance().getOldParamMap(IQClient.PORTFOLIO_ID);
            map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_PORTFOLIO_DEFAULTSCREEN);
            this.revalidate();
            this.repaint();
            focusComponets = focusPortfolio;
        }
    }

    public static final int SHOW_PORTFOLIO = 0;
    public static final int SHOW_SUMMARY = 1;

    public void setShowView(int showMode) {
        if (showMode == SHOW_PORTFOLIO) {
            // if (activePanel == summaryPanel) {
            // changePanel();
            // }
        } else {
            if (activePanel == portfolioPanel) {
                changePanel();
            }
        }
    }

    public void updateScreen() {
        if (activePanel == portfolioPanel)
            portfolioPanel.updateScreen();
        else {
            // summaryPanel.updateScreen();
        }
    }

    /**
     * when system reconnect to Steam Server, we need to send the Only HTTP request to HTTP Server. SS request has been
     * done in Data process layer.
     */
    public void reconnect() {
        this.setActive(false);
        this.setActive(true);
    }

    public void inactive() {
        this.setActive(false);
    }

    public static void main(String[] args) {
        MiqPortfolioScreen screen = new MiqPortfolioScreen(null);
        Util.testPanel(screen, 890, 593);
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

    public void unRegFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    // public SummaryPanel getSummaryPanel() {
    // return summaryPanel;
    // }

    // public void setSummaryPanel(SummaryPanel summaryPanel) {
    // this.summaryPanel = summaryPanel;
    // }

    public MedPortfolioPanel getPortfolioPanel() {
        return portfolioPanel;
    }

    public void setPortfolioPanel(MedPortfolioPanel portfolioPanel) {
        this.portfolioPanel = portfolioPanel;
    }

    int focusIndex = 0;

    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_DIVIDE:
            if (focusIndex == 0) {
                focusIndex = 1;
                portfolioPanel.topPanel.portfolioComboBox.requestFocusInWindow();
            } else {
                focusIndex = 0;
                portfolioPanel.topPanel.stockField.requestFocusInWindow();
            }
            break;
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

    @Override
    public void setFocus() {
        // if (activePanel == summaryPanel) {
        // summaryPanel.setFocusable(true);
        // summaryPanel.requestFocusInWindow();
        // } else if (activePanel == portfolioPanel) {
        //
        // portfolioPanel.topPanel.portfolioComboBox.requestFocusInWindow();
        // focusIndex = 1;
        // }
        // if (activePanel == summaryPanel) {
        // summaryPanel.setFocusable(true);
        // summaryPanel.requestFocusInWindow();
        // } else
        if (activePanel == portfolioPanel) {
            portfolioPanel.topPanel.portfolioComboBox.requestFocusInWindow();
            focusIndex = 1;
        }
    }

    public MedPortfolioTopPanel getTopPanel() {
        return portfolioPanel.topPanel;
    }

    public JTextField getTextField() {
        return getTopPanel().getStockField();
    }
}
