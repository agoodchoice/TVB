package com.etnet.ui.miq.medfutures.futuresquotation;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTabbedPane;
import com.etnet.ui.futures.futuresquotation.bean.FuturesQuotationDataAccess;
import com.etnet.ui.portfolio.defaultscreen.test.TestStruct;
import com.etnet.ui.translog.Util;

public class MedSingleFuturePanel extends InnerPanel {

    /**
     *
     */
    private static final long serialVersionUID = 1L;

    public String code;

    public MedFutureTablePanel tablePanelA;
    public MedFutureTablePanel tablePanelB;
    public FutureContextPanel contextPanel;

    public MedFutureTopPanel topPanel;
    public IQLabel label = new IQLabel();
    public IQScrollPane scrollPane = new IQScrollPane();
    public FuturesQuotationDataAccess dataAccess = new FuturesQuotationDataAccess();
    public TableLayout layout2;

    public TableLayout layout3;
    public TableLayout layout4;
    public TableLayout layout5;
    private IQTabbedPane smallTabbedPane = new IQTabbedPane();
    private List<TabPanel> smallEnableTabList = new ArrayList<TabPanel>();
    private String[] futureTabTxt = new String[3];
    private String[] VCMTxt = new String[3];

    public boolean isActive = false;

    private MedFutureVCMPanel futureVCMPanel;

    public MedSingleFuturePanel(Screen screen) {
        this.screen = screen;
        createGUI();
        setColor();
        setText();
        setFont();
    }

    public void changeCode() {
        getDataAccess().closeDataRequest(this.getScreen());
        clearData();
        getDataAccess().setUnderlyingCode(getTopPanel().getCode());
        List<String> monthList = Util.getFutureMonth(getTopPanel().getCode());
        // Edited By Kenneth, For AHFT v6.9
        getDataAccess().setShowAHFT(Util.isAHFTIndex(getTopPanel().getCode()));
        // End Edited
        getDataAccess().setMonthList(monthList);
        repaintPanel();
        getDataAccess().requestData(this.getScreen());
        if(tablePanelA != null) {
        	tablePanelA.setTableColumnWidth();
        }
        
        if(tablePanelB != null) {
        	tablePanelB.setTableColumnWidth();
        }
        if(topPanel  != null) {
        	topPanel.setLinkIcon();
		}
		
    }

    public void clearData() {
        smallTabbedPane.clearData();
        scrollPane.getVerticalScrollBar().setValue(0);
    }

    public void createGUI() {
        double[][] size = { { TableLayout.FILL }, { 25, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));

        tablePanelA = new MedFutureTablePanel(this, true);
        tablePanelA.openVCM(true);
        tablePanelB = new MedFutureTablePanel(this, false);
        contextPanel = new FutureContextPanel();
        tablePanelA.setDataAccess(dataAccess);
        tablePanelB.setDataAccess(dataAccess);

        for (int i = 0; i < 3; i++) {
            futureTabTxt[i] = ResManager.getText("SingleQuoteScreen.FutureHelpData", i);
            VCMTxt[i] = ResManager.getText("SingleQuoteScreen.VCMSimpleText", i);
        }
        futureVCMPanel = new MedFutureVCMPanel(this.screen, this);
        ChartTabPanel futureTabPanel = new ChartTabPanel(this.screen);
        smallTabbedPane.addTab(futureTabPanel, futureTabTxt);
        smallTabbedPane.addTab(futureVCMPanel, VCMTxt);
        smallTabbedPane.setDivideRatio(0.15);

        smallEnableTabList.add(futureTabPanel);
        smallEnableTabList.add(futureVCMPanel);

        smallTabbedPane.setEnableTabList(smallEnableTabList);
        smallTabbedPane.setCurrSelectedTab(futureTabPanel);

        topPanel = new MedFutureTopPanel(this);
        topPanel.setShowHyperLink(true);
        
        this.add(topPanel, "0,0");
        this.add(scrollPane, "0,1");
        double height = 288d;
        double[][] size2 = { { TableLayout.FILL, 42 / 620d }, { 108 / height, 2 / height, 138 / height } };
        double[][] size3 = { { TableLayout.FILL, 42 / 620d }, { 114 / height, 2 / height, 172 / height } };
        layout2 = new TableLayout(size2);
        layout3 = new TableLayout(size3);

        contextPanel.setLayout(layout3);
        if (dataAccess != null && dataAccess.getUnderlyingInfo() != null) {
            Object code = dataAccess.getUnderlyingInfo().getCode();
            if (code != null && code.toString().equals("")) {
                if (com.etnet.ui.formatter.Util.isNumeric(code.toString())) {
                    contextPanel.setLayout(layout2);
                }
            }
        }
        scrollPane.getViewport().add(contextPanel);
        contextPanel.add(tablePanelA, "0,0");
        contextPanel.add(smallTabbedPane, "0,2, 1, 2");

        label.setOpaque(true);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, label);
        // scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
    }

    private class ChartTabPanel extends TabPanel {
        private static final long serialVersionUID = 1L;

        public ChartTabPanel(Screen screen) {
            super(screen);
        }

        @Override
        protected void createGUI() {
            double[][] panelSize = { { TableLayout.FILL }, { TableLayout.FILL } };
            this.setLayout(new TableLayout(panelSize));
            this.add(tablePanelB, "0,0");
        }

        public Vector<String> getFieldIDs() {
            return fieldVector;
        }

        @Override
        public void setColor() {
            tablePanelB.setColor();
        }

        @Override
        public void setText() {
        	
            tablePanelB.setText();
        }

        @Override
        public void setFont() {
            tablePanelB.setFont();
        }

    }

    public String getCode() {
        return this.code;
    }

    public FuturesQuotationDataAccess getDataAccess() {
        return dataAccess;
    }

    public MedFutureTablePanel getTablePanelA() {
        return tablePanelA;
    }

    public MedFutureTablePanel getTablePanelB() {
        return tablePanelB;
    }

    public MedFutureTopPanel getTopPanel() {
        return topPanel;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setFocus() {
        topPanel.setFocus();
    }

    public void regFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public void repaintPanel() {
        // contextPanel.setLayout(layout3);
        // if (dataAccess != null && dataAccess.getUnderlyingInfo() != null) {
        // Object code = dataAccess.getUnderlyingInfo().getCode();
        // if (code != null && !code.toString().equals("")) {
        // if (com.etnet.ui.formatter.Util.isNumeric(code.toString())) {
        // contextPanel.setLayout(layout2);
        // }
        // }
        // }

        if (dataAccess != null && dataAccess.getMonthCodeList() != null) {

            // System.err.println("in MedSingleFutPan, dataAccess.getMonthCodeList().size()="
            // + dataAccess.getMonthCodeList().size());

            // if (dataAccess.getMonthCodeList().size() <= 4) {
            // double height = 248d;
            // double[][] size2 = { { TableLayout.FILL, 42 / 620d }, { 108 / height, 2 / height, 138 / height } };
            // // double[][] size3 = { { TableLayout.FILL, 42 / 620d }, { 114 / height, 2 / height, 172 / height } };
            // layout2 = new TableLayout(size2);
            // contextPanel.setLayout(layout2);
            // contextPanel.setPreferredSize(620, height - 10);
            // // contextPanel.add(tablePanelA, "0,0");
            // // contextPanel.add(tablePanelB, "0,2, 1, 2");
            // scrollPane.getViewport().add(contextPanel);
            //
            // } else if (dataAccess.getMonthCodeList().size() == 5) {
            // // double height = 294d;
            // double height = 284d;
            // // double[][] size3 = { { TableLayout.FILL, 42 / 620d }, { 120 / height, 2 / height, 172 / height } };
            // double[][] size3 = { { TableLayout.FILL, 42 / 620d }, { 126 / height, 2 / height, 156 / height } };
            // layout3 = new TableLayout(size3);
            // contextPanel.setLayout(layout3);
            // contextPanel.setPreferredSize(620, height - 20);
            // // contextPanel.add(tablePanelA, "0,0");
            // // contextPanel.add(tablePanelB, "0,2, 1, 2");
            // scrollPane.getViewport().add(contextPanel);
            //
            // } else if (dataAccess.getMonthCodeList().size() == 6) {
            // double height = 304d;
            // double[][] size4 = { { TableLayout.FILL, 42 / 620d }, { 140 / height, 2 / height, 162 / height } };
            // layout4 = new TableLayout(size4);
            // contextPanel.setLayout(layout4);
            // contextPanel.setPreferredSize(620, height - 10);
            // // contextPanel.add(tablePanelA, "0,0");
            // // contextPanel.add(tablePanelB, "0,2, 1, 2");
            // scrollPane.getViewport().add(contextPanel);
            //
            // } else if (dataAccess.getMonthCodeList().size() == 7) { // CUS
            // double height = 340d;
            // double[][] size5 = { { TableLayout.FILL, 42 / 620d }, { 158 / height, 2 / height, 180 / height } };
            // layout5 = new TableLayout(size5);
            // contextPanel.setLayout(layout5);
            // contextPanel.setPreferredSize(620, height - 10);
            // // contextPanel.add(tablePanelA, "0,0");
            // // contextPanel.add(tablePanelB, "0,2, 1, 2");
            // scrollPane.getViewport().add(contextPanel);
            // } else if (dataAccess.getMonthCodeList().size() >= 8) {
            // double height = 372d;
            // double[][] size5 = { { TableLayout.FILL, 42 / 620d }, { 174 / height, 2 / height, 196 / height } };
            // layout5 = new TableLayout(size5);
            // contextPanel.setLayout(layout5);
            // contextPanel.setPreferredSize(620, height - 10);
            // // contextPanel.add(tablePanelA, "0,0");
            // // contextPanel.add(tablePanelB, "0,2, 1, 2");
            // scrollPane.getViewport().add(contextPanel);
            // }

            int monthListSize = dataAccess.getMonthCodeList().size();
            if (monthListSize < 4) {
                monthListSize = 4;
            }

//            double height = (238 + ((monthListSize - 4) * 30)) * 1.0;
//            double[][] size2 = {
//                    { TableLayout.FILL, 42 / 620d },
//                    { (108 + ((monthListSize - 4) * 15)) / height, 2 / height,
//                            (128 + ((monthListSize - 4) * 15)) / height } };
            
            double height = (238 + ((monthListSize - 4) * 35)) * 1.0;
            double[][] size2 = {
                    { TableLayout.FILL, 42 / 620d },
                    { (108 + ((monthListSize - 4) * 15)) / height, 2 / height,
                           // (188 + ((monthListSize - 4) * 15)) / height } };
                    	 (138 + ((monthListSize - 4) * 15)) / height } };

            layout2 = new TableLayout(size2);
            contextPanel.setLayout(layout2);
            contextPanel.setPreferredSize(620, height);
            tablePanelA.repaintPanel();
            tablePanelB.repaintPanel();
            // contextPanel.removeAll();
            contextPanel.add(tablePanelA, "0,0");
            contextPanel.add(smallTabbedPane, "0,2,1,2");
            contextPanel.revalidate();
            contextPanel.repaint();

        }

    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                getTopPanel().dataInit();
                tablePanelA.setActive(true);
                tablePanelB.setActive(true);
                if (getTopPanel().isDataInitDone()) {
                    changeCode();
                }
                setFocus();
            } else {
                tablePanelA.setActive(false);
                tablePanelB.setActive(false);
                getDataAccess().closeDataRequest(this.getScreen());
            }
        }

    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("FuturesScreen.Title_Text");
        this.setBackground(bgColor);
        contextPanel.setBackground(bgColor);

        tablePanelA.setColor();
        topPanel.setColor();
        if (futureVCMPanel != null) {
            futureVCMPanel.setColor();
        }
        Color tabBG = ResManager.getColor("MiqFutureVCMTabBgColor");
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

    public void setDataAccess(FuturesQuotationDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public void setDefaultFocus() {
        topPanel.getIndexComboBox().requestFocusInWindow();
    }

    public void setFont() {
        tablePanelA.setFont();
        topPanel.setFont();
        if (futureVCMPanel != null) {
            futureVCMPanel.setFont();
        }
        smallTabbedPane.setBaseFont(ResManager.getFont("MedSingleQuoteScreen.TabTitleFont"));
        smallTabbedPane.setFont();
    }

    public void setPosViewTarget(String posViewTarget) {
        topPanel.setPosViewTarget(posViewTarget);
    }

    public void setTablePanelA(MedFutureTablePanel tablePanelA) {
        this.tablePanelA = tablePanelA;
    }

    public void setTablePanelB(MedFutureTablePanel tablePanelB) {
        this.tablePanelB = tablePanelB;
    }

    public void setText() {
        tablePanelA.setText();
        topPanel.setText();
        if (futureVCMPanel != null) {
            futureVCMPanel.setText();
        }
        smallTabbedPane.setLanguage(ResManager.getLanguage());
        smallTabbedPane.setText();
    }

    public void setTopPanel(MedFutureTopPanel topPanel) {
        this.topPanel = topPanel;
    }

    public void unRegFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public synchronized void update(final DataStruct obj) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                update_AWT(obj);
            }
        });
    }
    
    public void update_AWT(DataStruct obj) {
        if (obj != null) {
            if (obj instanceof TestStruct) {
                TestStruct struct = (TestStruct) obj;
                dataAccess.closeDataRequest(this.getScreen());
                dataAccess.setMonthCodeList(struct.getCodeList());
                dataAccess.requestData(this.getScreen());
                if (getDataAccess().isUpdatePanelA()) {
                    getTablePanelA().refresh();
                }
                if (getDataAccess().isUpdatePanelB()) {
                    getTablePanelB().refresh();
                }
            } else if (obj instanceof QuoteQueue) {
                dataAccess.updateData((QuoteQueue) obj);
                if (futureVCMPanel != null) {
                	boolean isTPlus1 = false;
                	int decpt= getDataAccess().getDcimalPoint(); 
                    futureVCMPanel.handleVCMData(isTPlus1, decpt);
                }
                if (getDataAccess().isUpdatePanelA()) {
                    getTablePanelA().refresh();
                }
                if (getDataAccess().isUpdatePanelB()) {
                    getTablePanelB().refresh();
                }
            }
        }
    }

}
