package com.etnet.ui.futures.futuresquotation;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.StaticConst;
import com.etnet.commandcontroller.CommandController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTabbedPane;
import com.etnet.ui.futures.futuresquotation.AHFT.AHFTFuturesQuotationDataAccess;
import com.etnet.ui.futures.futuresquotation.AHFT.AHFTQuotationPanel;
import com.etnet.ui.futures.futuresquotation.bean.FuturesQuotationDataAccess;
import com.etnet.ui.futures.futuresquotation.vcm.SingleFutureVCMTabPanel;
import com.etnet.ui.mainwindowbar.indexbar.Componet.AHFTStatusScreen;
import com.etnet.ui.translog.Util;

public class FuturesQuotationScreen extends Screen {
    private TopPanel topPanel = new TopPanel(this, true);
    private FuturesQuotationPanel panelA = new FuturesQuotationPanel(this, true);
    private FuturesQuotationPanel panelB = new FuturesQuotationPanel(this, false);

    JPanel centerpJPanel = new JPanel();
    JPanel buttomPanel = new JPanel();
    FuturesQuotationDataAccess dataAccess = new FuturesQuotationDataAccess();
    AHFTFuturesQuotationDataAccess AHFTDataAccess = new AHFTFuturesQuotationDataAccess();
    private AHFTQuotationPanel AHFTPanel = new AHFTQuotationPanel(this, true);
    private boolean AHFTSession = false;
    private boolean defaultAHFTOption = false;// default Option
    private boolean AHFTInit = true;
    private boolean isAHFTStatus = false;
    private List<TabPanel> smallEnableTabList = new ArrayList<TabPanel>();

    private IQTabbedPane smallTabbedPane = new IQTabbedPane();
    private FutureChartPanel futureChartPanel = new FutureChartPanel(this);
    private IQScrollPane scrollPane = new IQScrollPane();

    TableLayout wholeScreenLayout;
    TableLayout centerpJPanelLayout;
    TableLayout buttomPanelLayout;
    TableLayout wholePanelButtomLayout;
    private String[] chartTabTxt = new String[3];
    private String[] VCMTxt = new String[3];
    private SingleFutureVCMTabPanel singleFutureVCMTabPanel;
    private ChartTabPanel chartTabPanel = null;

    private JPanel wholePanelButtom = new JPanel() {
        double width = 0;
        double hegiht = 0;

        public Dimension getPreferredSize() {
            double temp = width;
            if (scrollPane.getVerticalScrollBar().isVisible()) {
                temp -= scrollPane.getVerticalScrollBar().getWidth();
            }
            return new Dimension((int) (temp * TableLayout.xRatio), (int) (hegiht * TableLayout.yRatio));
        }

        public void setPreferredSize(Dimension d) {
            this.width = d.getWidth();
            this.hegiht = d.getHeight();
        }
    };

    public void setShowAHFT(boolean isShown) {
        buttomPanel.removeAll();
        futureChartPanel.inactive();

        boolean isShowAHFT = false;
        String AHFTCode = "";// Util.getAHFTCode(getTopPanel().getCode());

        if (getAHFTAvailable()) {
            this.setAHFTSession(isShown);
            if (getAHFTSession()) {
                isShowAHFT = true;
            }
        }

        if (Util.isAHFTIndex(getTopPanel().getCode())) {
            this.getDataAccess().closeDataRequest(this);
            AHFTCode = Util.getAHFTKeyByValue(getTopPanel().getCode());
            if (isShowAHFT) {
                this.getDataAccess().setUnderlyingCode(AHFTCode);
                List<String> monthList = Util.getFutureMonth(AHFTCode);
                this.getDataAccess().setMonthList(monthList);
                this.getDataAccess().requestData(this);
                buttomPanel.add(centerpJPanel, "0,0");
            } else {
                buttomPanel.add(smallTabbedPane, "0,0");
                futureChartPanel.active();
            }
            this.getAHFTDataAccess().requestData(this);
        } else {
            this.getAHFTDataAccess().closeDataRequest(this);
            AHFTCode = Util.getAHFTCode(getTopPanel().getCode());
            if (isShowAHFT) {
                AHFTDataAccess.setUnderlyingCode(AHFTCode);
                List<String> monthList = Util.getFutureMonth(AHFTCode);
                AHFTDataAccess.setMonthList(monthList);
                AHFTDataAccess.requestData(this);
                buttomPanel.add(AHFTPanel, "0,0");

            } else {
                buttomPanel.add(smallTabbedPane, "0,0");
                futureChartPanel.active();
            }
            this.getDataAccess().requestData(this);

        }

        this.repaintPanel();
    }

    public AHFTFuturesQuotationDataAccess getAHFTDataAccess() {
        return AHFTDataAccess;
    }

    public FuturesQuotationScreen(Integer ID) {
        super(ID);
        // keyinit();
        screenType = StaticConst.SCREEN_TYPE_FUTURES;
        createGUI();
        // setCdSearchJPanel(getTopPanel().cdSearchJPanel);
        this.setColor();
        this.setFont();
        this.setText();
    }

    public FuturesQuotationScreen() {
    }

    public void createGUI() {
        double totalHeight = 588;
        double wholePanelButtomHeight = 550;
        double centerHeight = 288;
        double buttomHeight = 257;
        double subHeight = 141;

        double[][] wholeSize = { { TableLayout.FILL }, { 38 / totalHeight, TableLayout.FILL } };
        double[][] wholePanelButtomSize = { { TableLayout.FILL },
                { centerHeight / wholePanelButtomHeight, TableLayout.FILL, buttomHeight / wholePanelButtomHeight } };
        double[][] centerSize = { { TableLayout.FILL },
                { subHeight / centerHeight, TableLayout.FILL, subHeight / centerHeight } };
        double[][] buttomSize = { { TableLayout.FILL }, { TableLayout.FILL } };

        wholeScreenLayout = new TableLayout(wholeSize);
        wholePanelButtomLayout = new TableLayout(wholePanelButtomSize);
        centerpJPanelLayout = new TableLayout(centerSize);
        buttomPanelLayout = new TableLayout(buttomSize);

        wholePanelButtom.setPreferredSize(new Dimension(889, (int) wholePanelButtomHeight));

        this.setLayout(wholeScreenLayout);
        wholePanelButtom.setLayout(wholePanelButtomLayout);
        centerpJPanel.setLayout(centerpJPanelLayout);
        buttomPanel.setLayout(buttomPanelLayout);

        // add scroll pane
        this.add(scrollPane, "0,1");
        scrollPane.getViewport().add(wholePanelButtom);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, new IQLabel());
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        wholePanelButtom.add(centerpJPanel, "0,0");
        wholePanelButtom.add(buttomPanel, "0,2");

        this.add(topPanel, "0,0");
        // this.add(wholePanelButtom, "0,1");
        this.add(scrollPane, "0,1");

        for (int i = 0; i < 3; i++) {
            chartTabTxt[i] = ResManager.getText("SingleQuoteScreen.FutureRealTimeChart", i);
            VCMTxt[i] = ResManager.getText("SingleQuoteScreen.VCMSimpleText", i);
        }
        chartTabPanel = new ChartTabPanel(this);
        singleFutureVCMTabPanel = new SingleFutureVCMTabPanel(this);
        smallTabbedPane.addTab(chartTabPanel, chartTabTxt);
        smallTabbedPane.addTab(singleFutureVCMTabPanel, VCMTxt);
        smallTabbedPane.setDivideRatio(0.1);

        smallEnableTabList.add(chartTabPanel);
        smallEnableTabList.add(singleFutureVCMTabPanel);

        smallTabbedPane.setEnableTabList(smallEnableTabList);
        smallTabbedPane.setCurrSelectedTab(chartTabPanel);

        centerpJPanel.add(panelA, "0,0");
        centerpJPanel.add(panelB, "0,2");

        buttomPanel.add(AHFTPanel, "0,0");

        panelA.setDataAccess(dataAccess);
        panelB.setDataAccess(dataAccess);
        // AHFTDataAccess.setShowAHFT(true);
        AHFTPanel.setDataAccess(AHFTDataAccess);
    }

    public void active(String code) {
        this.setActive(true);
        AHFTStatusProvider.active("HSI");
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                getTopPanel().dataInit();
                AHFTStatusProvider.active("HSI");
                if (getTopPanel().isDataInitDone()) {
                    changeCode();
                    if (defaultAHFTOption) {
                        if (AHFTInit) {
                            if (getTopPanel().changeAHFTButtonState(defaultAHFTOption)) {
                                AHFTInit = false;
                            }
                        } else {
                            getTopPanel().changeAHFTButtonState(getAHFTSession());
                        }
                    }
                }
            } else {
                getDataAccess().closeDataRequest(this);
                AHFTStatusProvider.inactive();
                getAHFTDataAccess().closeDataRequest(this);
                futureChartPanel.inactive();
            }
        }
    }

    public void repaintPanel() {
        // centerpJPanel.setLayout(buttomPanelLayout);
        // if (dataAccess != null && dataAccess.getUnderlyingInfo() != null) {
        // Object code = dataAccess.getUnderlyingInfo().getCode();
        // if (code != null && !code.toString().equals("")) {
        // if (com.etnet.ui.formatter.Util.isNumeric(code.toString())) {
        // centerpJPanel.setLayout(centerpJPanelLayout);
        // }
        // }

        if (dataAccess != null && dataAccess.getMonthCodeList() != null) {
            int monthListSize = dataAccess.getMonthCodeList().size();
            int AHFTmonthListSize = 0;
            if ((AHFTDataAccess != null) && (AHFTDataAccess.getMonthCodeList() != null)) {
                AHFTmonthListSize = AHFTDataAccess.getMonthCodeList().size();
            }
            if (monthListSize < 4) {
                monthListSize = 4;
            }
            if (AHFTmonthListSize < 4) {
                AHFTmonthListSize = 4;
            }

            // changeLayout(monthListSize);
            boolean isAHFTUnderlying = Util.isAHFTIndex(getTopPanel().getCode());
            boolean isStockUnderlying = com.etnet.ui.formatter.Util.isNumeric(Util.getFutureUnderlying(getTopPanel()
                    .getCode()));
            double wholePanelButtomHeight;// = 550;
            double centerHeight;
            double buttomHeight;
            double subHeight;

            // centerHeight = 288 + (monthListSize - 4) * 40;
            // buttomHeight = 257 + (monthListSize - 4) * 40;
            if (isStockUnderlying) {
                centerHeight = (272 + (monthListSize - 4) * 2 * 20);
                buttomHeight = (257 + (AHFTmonthListSize - 4) * 2 * 20);
                if (!((this.getAHFTAvailable()) && (this.getAHFTSession()))) {
                    if (isAHFTUnderlying) {
                        centerHeight = 236d;
                    } else {
                        buttomHeight = 236d;
                    }
                }
                wholePanelButtomHeight = centerHeight + buttomHeight;
                subHeight = (136 + (monthListSize - 4) * 20);
            } else {
                centerHeight = (288 + (monthListSize - 4) * 2 * 20);
                buttomHeight = (257 + (AHFTmonthListSize - 4) * 2 * 20);
                if (!((this.getAHFTAvailable()) && (this.getAHFTSession()))) {
                    if (isAHFTUnderlying) {
                        centerHeight = 257d;
                    } else {
                        buttomHeight = 257d;
                    }
                }
                wholePanelButtomHeight = centerHeight + buttomHeight + 5;
                subHeight = (141 + (monthListSize - 4) * 20);
                if (wholePanelButtomHeight < 550) {
                    wholePanelButtomHeight = 550;
                }
            }

            double[][] wholePanelButtomSize = { { TableLayout.FILL },
                    { centerHeight / wholePanelButtomHeight, TableLayout.FILL, buttomHeight / wholePanelButtomHeight } };
            double[][] wholePanelButtomAHFTSize = { { TableLayout.FILL },
                    { buttomHeight / wholePanelButtomHeight, TableLayout.FILL, centerHeight / wholePanelButtomHeight } };

            double[][] centerSize = { { TableLayout.FILL },
                    { subHeight / centerHeight, TableLayout.FILL, subHeight / centerHeight } };
            double[][] buttomSize = { { TableLayout.FILL }, { TableLayout.FILL } };

            centerpJPanelLayout = new TableLayout(centerSize);
            buttomPanelLayout = new TableLayout(buttomSize);
            centerpJPanel.setLayout(centerpJPanelLayout);
            centerpJPanel.add(panelA, "0,0");
            centerpJPanel.add(panelB, "0,2");

            buttomPanel.setLayout(buttomPanelLayout);

            buttomPanel.removeAll();

            if (isAHFTUnderlying) {
                wholePanelButtomLayout = new TableLayout(wholePanelButtomAHFTSize);
                wholePanelButtom.setLayout(wholePanelButtomLayout);
                if ((this.getAHFTAvailable()) && (this.getAHFTSession())) {
                    buttomPanel.add(centerpJPanel, "0,0");
                } else {
                    buttomPanel.add(smallTabbedPane, "0,0");
                }
                wholePanelButtom.add(AHFTPanel, "0,0");
                wholePanelButtom.add(buttomPanel, "0,2");

            } else {
                wholePanelButtomLayout = new TableLayout(wholePanelButtomSize);
                wholePanelButtom.setLayout(wholePanelButtomLayout);
                if ((this.getAHFTAvailable()) && (this.getAHFTSession())) {
                    buttomPanel.add(AHFTPanel, "0,0");
                } else {
                    buttomPanel.add(smallTabbedPane, "0,0");
                }
                wholePanelButtom.add(centerpJPanel, "0,0");
                wholePanelButtom.add(buttomPanel, "0,2");
            }
            panelA.repaintPanel();
            panelB.repaintPanel();
            centerpJPanel.revalidate();
            centerpJPanel.repaint();
            AHFTPanel.repaintPanel();
            buttomPanel.revalidate();
            buttomPanel.repaint();
            wholePanelButtom.revalidate();
            wholePanelButtom.repaint();

            wholePanelButtom.setPreferredSize(new Dimension(889, (int) wholePanelButtomHeight));
            // if (monthListSize > 4) {
            // wholePanelButtom.setPreferredSize(new Dimension(872, (int) wholePanelButtomHeight));
            // } else {
            // wholePanelButtom.setPreferredSize(new Dimension(889, (int) wholePanelButtomHeight));
            // }
        }

    }

    public void changeCode() {
        // if(getDataAccess() == null) return;
        if (!getTopPanel().isDataInitDone())
            return;

        getDataAccess().closeDataRequest(this);
        getAHFTDataAccess().closeDataRequest(this);
        this.clearData();

        List<String> monthList = Util.getFutureMonth(getTopPanel().getCode());
        if (Util.isAHFTIndex(getTopPanel().getCode())) {
            String topPanelCode = getTopPanel().getCode();
            String anotherCode = Util.getAHFTKeyByValue(topPanelCode);

            getAHFTDataAccess().setUnderlyingCode(topPanelCode);
            getAHFTDataAccess().setMonthList(monthList);

            getDataAccess().setUnderlyingCode(anotherCode);
            getDataAccess().setMonthList(monthList);

            getAHFTDataAccess().requestData(this);
        } else {
            String topPanelCode = getTopPanel().getCode();
            String anotherCode = Util.getAHFTCode(topPanelCode);

            getDataAccess().setUnderlyingCode(topPanelCode);
            getDataAccess().setMonthList(monthList);

            getAHFTDataAccess().setUnderlyingCode(anotherCode);
            getAHFTDataAccess().setMonthList(monthList);
            getDataAccess().requestData(this);
        }
        // dataAccess.setShowAHFT(Util.isAHFTIndex(getTopPanel().getCode()));
        repaintPanel();
        // if (monthList.size() >= 2) {
        // QuotationInfo underlyinfo = getDataAccess().getUnderlyingInfo();
        // if (underlyinfo != null) {
        // // underlyinfo.getName()
        // futureChartLeft
        // .changeCodeAndMonth(underlyinfo.getCode(), underlyinfo.getName(), monthList.get(0), true);
        // futureChartRight.changeCodeAndMonth(underlyinfo.getCode(), underlyinfo.getName(), monthList.get(1),
        // false);
        // }
        // }
        boolean rs = topPanel.setSelectedItem();
        // if ("".equals(topPanel.getTextField().getText()))
        // topPanel.setScollSelectedItem();
        getTopPanel().changeAHFTButtonAvailable();
        getTopPanel().changeAHFTButtonState(getAHFTSession());

        this.scrollPane.getVerticalScrollBar().setValue(0);
        if (!rs) {
            this.futureChartPanel.changeSecCode(this.getCode());
        }
    }

    CommandController commandController;

    public CommandController getCommandController() {
        return commandController;
    }

    public void inactive() {
        this.setActive(false);
        this.futureChartPanel.inactive();
        // this.futureChartLeft.setActive(false);
        // this.futureChartRight.setActive(false);
    }

    public void regFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public synchronized void update(final DataStruct dataStruct) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                update_AWT(dataStruct);
            }
        });
    }

    public synchronized void update_AWT(DataStruct dataStruct) {

        if (dataStruct != null && dataStruct instanceof QuoteQueue) {
            QuoteQueue queue = (QuoteQueue) dataStruct;

            getDataAccess().updateData(queue);
            if (singleFutureVCMTabPanel != null) {
                boolean isTPlus1 = Util.isAHFTIndex(getTopPanel().getCode());

                int decpt = 0;

                if (isTPlus1) {
                    decpt = getAHFTDataAccess().getDcimalPoint();
                } else {
                    decpt = getDataAccess().getDcimalPoint();
                }
                singleFutureVCMTabPanel.handleVCMData(isTPlus1, decpt);
            }
            if (getDataAccess().isUpdatePanelA()) {
                getPanelA().refresh();
            }
            if (getDataAccess().isUpdatePanelB()) {
                getPanelB().refresh();
            }
            getAHFTDataAccess().updateData(queue);
            if (getAHFTPanel() != null)
                getAHFTPanel().refresh();
        }
        // futureChartLeft.update(dataStruct);
        // futureChartRight.update(dataStruct);
    }

    public void setCommandController(CommandController quoteCommandController) {
        this.commandController = quoteCommandController;
        AHFTStatusProvider.setCommandController(quoteCommandController);
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("FuturesScreen.Title_Text");
        this.setBackground(bgColor);
        wholePanelButtom.setBackground(bgColor);
        centerpJPanel.setBackground(bgColor);
        this.buttomPanel.setBackground(bgColor);
        this.topPanel.setColor();
        panelA.setColor();
        panelB.setColor();
        AHFTPanel.setColor();
        futureChartPanel.setColor();

        Color tabBG = ResManager.getColor("TabBG");// ,ResManager.STANDARD_COLOR_STYLE);
        if (ResManager.getColor() == ResManager.SOFT_COLOR_STYLE) {
            tabBG = ResManager.getColor("TabBG", ResManager.STANDARD_COLOR_STYLE);
        }

        Color highlightLine = ResManager.getColor("HighlightLine");
        Color selectedTabsText = ResManager.getColor("SelectedTabsText");
        Color selectedTabsBG = ResManager.getColor("SelectedTabsBG");
        // Color selectedShadowTo = ResManager.getColor("SelectedShadowTo");
        Color selectedTabsBorder = ResManager.getColor("SelectedTabsBorder");
        Color unselectedTabsText = ResManager.getColor("UnselectedTabsText");
        Color unselectedTabsBG = ResManager.getColor("UnselectedTabsBG");
        Color unselectedShadowTo = ResManager.getColor("UnselectedShadowTo");
        Color unselectedTabsBorder = ResManager.getColor("UnselectedTabsBorder");

        smallTabbedPane.setColors(tabBG, highlightLine, unselectedTabsBG, unselectedTabsText, unselectedTabsBorder,
                                  selectedTabsBG, selectedTabsText, selectedTabsBorder, unselectedShadowTo);
        smallTabbedPane.setColor();

    }

    public void setFont() {
        topPanel.setFont();
        panelA.setFont();
        panelB.setFont();
        AHFTPanel.setFont();
        futureChartPanel.setFont();

        smallTabbedPane.setBaseFont(ResManager.getFont("TabFont"));
        smallTabbedPane.setFont();
    }

    public void setText() {
        topPanel.setText();
        panelA.setText();
        panelB.setText();
        AHFTPanel.setText();
        futureChartPanel.setText();

        smallTabbedPane.setLanguage(ResManager.getLanguage());
        smallTabbedPane.setText();
    }

    public void unRegFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public void clearData() {
        smallTabbedPane.clearData();
        futureChartPanel.clearData();
    }

    public static void main(String[] args) {
        FuturesQuotationScreen panel = new FuturesQuotationScreen(null);
        panel.setActive(true);
        Util.testPanel(panel, 890, 593);
    }

    public TopPanel getTopPanel() {
        return topPanel;
    }

    public FuturesQuotationPanel getPanelA() {
        return panelA;
    }

    public void setPanelA(FuturesQuotationPanel panelA) {
        this.panelA = panelA;
    }

    public FuturesQuotationPanel getPanelB() {
        return panelB;
    }

    public void setPanelB(FuturesQuotationPanel panelB) {
        this.panelB = panelB;
    }

    public FuturesQuotationDataAccess getDataAccess() {
        return dataAccess;
    }

    // public void setDataAccess(FuturesQuotationDataAccess dataAccess) {
    // this.dataAccess = dataAccess;
    // }

    @Override
    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_DIVIDE:
            TabPanel tab = smallTabbedPane.getCurrSelectedTab();
            if (tab == singleFutureVCMTabPanel) {
                if (chartTabPanel != null) {
                    smallTabbedPane.setCurrSelectedTab(chartTabPanel);
                }
            } else if (singleFutureVCMTabPanel != null) {
                smallTabbedPane.setCurrSelectedTab(singleFutureVCMTabPanel);
            }
            break;
        default:
            break;
        }

    }

    @Override
    public void setFocus() {
        topPanel.getFocus();
    }

    public String getCode() {
        return getTopPanel() == null ? null : getTopPanel().getCode();
    }

    public void updateChart() {
    }

    AHFTStatusScreen AHFTStatusProvider = new AHFTStatusScreen() {
        public void AHFTStatusChanged(int AHFTStatus) {
            FuturesQuotationScreen.this.changeAfhtStatus();
            FuturesQuotationScreen.this.setAHFTStatus(AHFTStatus);
        }
    };

    public void changeAfhtStatus() {
        AHFTPanel.changeAfhtStatus();
        panelA.setText();
        panelB.setText();
    }

    public boolean getAHFTSession() {
        return this.AHFTSession;
    }

    public void setAHFTSession(boolean AHFTSession) {
        this.AHFTSession = AHFTSession;
    }

    public boolean getAHFTAvailable() {
        String AHFTCode = Util.getAHFTCode(getTopPanel().getCode());
        if ((AHFTCode != null) && (!AHFTCode.trim().equals(""))) {
            return true;
        }
        if (Util.isAHFTIndex(getTopPanel().getCode())) {
            return true;
        }
        return false;

        // if ((AHFTCode == null) || (AHFTCode.trim().equals(""))) {
        // return false;
        // }
        // int monthListSize = dataAccess.getMonthCodeList().size();
        // if (monthListSize >= 5)
        // return false;
        // return true;

    }

    public AHFTQuotationPanel getAHFTPanel() {
        return AHFTPanel;
    }

    public boolean isAHFTStatus() {
        return isAHFTStatus;
    }

    public void setAHFTStatus(int isAHFTStatus) {
        if (isAHFTStatus == 0) {
            this.isAHFTStatus = false;
        } else if (isAHFTStatus == 1) {
            this.isAHFTStatus = true;
        }
        futureChartPanel.setShowTPlus1(this.isAHFTStatus);
        this.updateChart();
    }

    public void setScrollPage(boolean isAdd) {
        if (isAdd) {
            scrollPane.scroll(SwingConstants.VERTICAL, 1);
        } else {
            scrollPane.scroll(SwingConstants.VERTICAL, -1);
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
    // if (getTopPanel().cdSearchJPanel.isShowing()) {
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
    // if (isSearchPanel && getTopPanel().cdSearchJPanel.contains((int) x, (int) y)) {
    // return;
    // }
    // getTopPanel().setCodeSearchVisible(false);
    // }
    //
    // // if (getTopPanel().cdSearchJPanel.contains(((MouseEvent) event).getX(), ((MouseEvent)
    // // event).getY())) {
    // // return;
    // // }
    // // getTopPanel().setCodeSearchVisible(false);
    // }
    // }
    // };
    // Toolkit tk = Toolkit.getDefaultToolkit();
    // tk.addAWTEventListener(l, AWTEvent.MOUSE_EVENT_MASK);
    // }
    public JTextField getTextField() {
        return getTopPanel().getTextField();
    };

    private class ChartTabPanel extends TabPanel {
        private static final long serialVersionUID = 1L;

        public ChartTabPanel(Screen screen) {
            super(screen);
        }

        @Override
        protected void createGUI() {
            double[][] panelSize = { { TableLayout.FILL }, { TableLayout.FILL } };
            this.setLayout(new TableLayout(panelSize));
            this.add(futureChartPanel, "0,0");
        }

        public Vector<String> getFieldIDs() {
            return fieldVector;
        }

        @Override
        public void clearData() {
        }

        @Override
        public void setColor() {
            futureChartPanel.setColor();
        }

        @Override
        public void setText() {
            futureChartPanel.setText();
        }

        @Override
        public void setFont() {
            futureChartPanel.setFont();
        }
    }

}
