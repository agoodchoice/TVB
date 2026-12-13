package com.etnet.ui.portfolio.defaultscreen;

import info.clearthought.layout.TableLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.JComponent;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.portfolio.CurrencyExchange;
import com.etnet.ui.portfolio.summary.SummaryPanel;
import com.etnet.ui.translog.Util;

public class PortfolioScreen extends Screen {

    public PortfolioScreen(Integer ID) {
        super(ID);
        // keyinit();
        createGUI();
        setCdSearchJPanel(getPortfolioPanel().getTopPanel().cdSearchJPanel);
        CurrencyExchange currencyExchange = CurrencyExchange.getInstance();
    }

    // PortfolioTablePanel tablePanel = new PortfolioTablePanel(this);
    // PortfolioTopPanel topPanel = new PortfolioTopPanel(this);
    PortfolioPanel portfolioPanel = new PortfolioPanel(this);
    SummaryPanel summaryPanel = new SummaryPanel(this);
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
            } else if (activePanel == summaryPanel) {
                focusComponets = focusSummary;
            }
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

    /**
     * when system reconnect to Steam Server, we need to send the Only HTTP request to HTTP Server. SS request has been
     * done in Data process layer.
     */
    public void reconnect() {
        this.setActive(false);
        this.setActive(true);
        // System.err.println("reconnect in Portfio Screen");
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
            if (activePanel == summaryPanel) {
                changePanel();
            } else {
                if (!this.isActive()) {
                    this.setActive(true);
                }
            }
            screenType = StaticConst.SCREEN_TYPE_PORTFOLIO;
        }
        // IQClient.PARENT_FRAME.setFocusTraversalPolicy(policy);
        this.isActive = true;

    }

    public void changePanel() {
        if (activePanel == portfolioPanel) {
            this.remove(portfolioPanel);
            portfolioPanel.setActive(false);
            this.add(summaryPanel, "0,0");
            summaryPanel.setActive(true);
            screenType = StaticConst.SCREEN_TYPE_PERFORMANCE_SUMMARY;
            activePanel = summaryPanel;
            Map map = IQController.getInstance().getOldParamMap(IQClient.PORTFOLIO_ID);
            map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_PORTFOLIO_SUMMARY);
            this.revalidate();
            this.repaint();
            summaryPanel.requestFocus();
            focusComponets = focusSummary;
        } else {
            this.remove(summaryPanel);
            summaryPanel.setActive(false);
            this.add(portfolioPanel, "0,0");
            portfolioPanel.setActive(true);
            screenType = StaticConst.SCREEN_TYPE_PORTFOLIO;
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
            if (activePanel == summaryPanel) {
                changePanel();
            }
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
            summaryPanel.updateScreen();
        }
    }

    public void printTable() {
        if (activePanel == portfolioPanel) {
            portfolioPanel.printTable();
        }
    }

    public void inactive() {
        // IQClient.PARENT_FRAME.setFocusTraversalPolicy(null);
        this.setActive(false);
    }

    public static void main(String[] args) {
        PortfolioScreen screen = new PortfolioScreen(null);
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
        summaryPanel.setColor();
    }

    public void setFont() {
        portfolioPanel.setFont();
        summaryPanel.setFont();
    }

    public void setText() {
        portfolioPanel.setText();
        summaryPanel.setText();
    }

    public void unRegFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public SummaryPanel getSummaryPanel() {
        return summaryPanel;
    }

    public void setSummaryPanel(SummaryPanel summaryPanel) {
        this.summaryPanel = summaryPanel;
    }

    public PortfolioPanel getPortfolioPanel() {
        return portfolioPanel;
    }

    public void setPortfolioPanel(PortfolioPanel portfolioPanel) {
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
        case ScreenAction.KEY_DECIMAL:
            changePanel();
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    setFocus();
                }
            });
            break;
        default:
            break;
        }
    }

    // int index = 0;
    //
    // private void changeFocusCom() {
    // focusComponets.get(index).requestFocusInWindow();
    // if (index == focusComponets.size() - 1) {
    // index = 0;
    // } else {
    // index++;
    // }
    // }
    //
    // private void constructFocus() {
    // focusPortfolio.add(portfolioPanel.topPanel.stockField);
    // focusPortfolio.add(portfolioPanel.topPanel.portfolioComboBox);
    // focusPortfolio.add(portfolioPanel.topPanel.summaryButton);
    // focusPortfolio.add(portfolioPanel.topPanel.setupButton);
    // focusSummary.add(summaryPanel.changePanelButton);
    // focusSummary.add(summaryPanel.setupButton);
    //
    // // portfolioPanel.setRequestFocusEnabled(false);
    // // portfolioPanel.topPanel.stockField.setRequestFocusEnabled(true);
    // // portfolioPanel.topPanel.portfolioComboBox.setRequestFocusEnabled(true);
    // // portfolioPanel.topPanel.summaryButton.setRequestFocusEnabled(true);
    // // portfolioPanel.topPanel.setupButton.setRequestFocusEnabled(true);
    // //
    // // summaryPanel.setRequestFocusEnabled(false);
    // // summaryPanel.changePanelButton.setRequestFocusEnabled(true);
    // // summaryPanel.setupButton.setRequestFocusEnabled(true);
    // }

    // FocusTraversalPolicy policy = new FocusTraversalPolicy() {
    // public Component getFirstComponent(Container focusCycleRoot) {
    // return (Component) focusComponets.get(0);
    // }
    //
    // public Component getLastComponent(Container focusCycleRoot) {
    // return (Component) focusComponets.get(focusComponets.size() - 1);
    // }
    //
    // public Component getComponentAfter(Container focusCycleRoot, Component aComponent) {
    // int index = focusComponets.indexOf(aComponent);
    //
    // return (Component) focusComponets.get((index + 1) % focusComponets.size());
    // }
    //
    // public Component getComponentBefore(Container focusCycleRoot, Component aComponent) {
    // int index = focusComponets.indexOf(aComponent);
    // return (Component) focusComponets.get((index - 1 + focusComponets.size()) % focusComponets.size());
    // }
    //
    // public Component getDefaultComponent(Container focusCycleRoot) {
    // return (Component) focusComponets.get(0);
    // }
    // };

    @Override
    public void setFocus() {
        super.setFocus();
        if (activePanel == summaryPanel) {
            summaryPanel.setFocusable(true);
            summaryPanel.requestFocusInWindow();
        } else if (activePanel == portfolioPanel) {

            portfolioPanel.topPanel.portfolioComboBox.requestFocusInWindow();
            focusIndex = 1;
        }
    }

    // private void keyinit() {
    // AWTEventListener l = new AWTEventListener() {
    // public void eventDispatched(AWTEvent event) {
    // if (event instanceof MouseEvent) {
    // if (event.getID() != MouseEvent.MOUSE_PRESSED) {
    // return;
    // }
    // // handle mouse click code search table
    // if (getPortfolioPanel().getTopPanel().cdSearchJPanel.isShowing()) {
    // Component source = ((Component) ((MouseEvent) event).getSource());
    // boolean isSearchPanel = false;
    // while (source != null) {
    // source = source.getParent();
    // if (source instanceof CodeSearchJPanel) {
    // isSearchPanel = true;
    // break;
    // }
    // }
    // double x = ((MouseEvent) event).getX();
    // double y = ((MouseEvent) event).getY();
    // if (isSearchPanel
    // && getPortfolioPanel().getTopPanel().cdSearchJPanel.contains((int) x, (int) y)) {
    // return;
    // }
    // getPortfolioPanel().getTopPanel().setCodeSearchVisible(false);
    // }
    //
    // // if (getPortfolioPanel().getTopPanel().cdSearchJPanel.contains(((MouseEvent) event).getX(),
    // // ((MouseEvent) event).getY())) {
    // // return;
    // // }
    // //
    // // getPortfolioPanel().getTopPanel().setCodeSearchVisible(false);
    // }
    // }
    // };
    // Toolkit tk = Toolkit.getDefaultToolkit();
    // tk.addAWTEventListener(l, AWTEvent.MOUSE_EVENT_MASK);
    // }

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
