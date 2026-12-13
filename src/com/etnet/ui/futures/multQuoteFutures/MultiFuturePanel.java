package com.etnet.ui.futures.multQuoteFutures;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Point;
import java.util.List;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JScrollPane;
import javax.swing.JViewport;

import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.futures.futuresquotation.bean.FuturesQuotationDataAccess;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.MutiQuoteScreen;
import com.etnet.ui.portfolio.defaultscreen.test.TestStruct;
import com.etnet.ui.translog.Util;

public class MultiFuturePanel extends InnerPanel {
    private static final long serialVersionUID = 1L;

    public MultiFuturePanel(MultiFutureScreen screen) {
        this.screen = screen;
        createGUI();
        setColor();
        setText();
        setFont();
    }

    private String code;
    TablePanel tablePanelA;
    TablePanel tablePanelB;

    MultiFutContextPanel contextPanel;
    TopPanel topPanel;
    IQLabel label = new IQLabel();
    IQScrollPane scrollPane = new IQScrollPane();
    FuturesQuotationDataAccess dataAccess = new FuturesQuotationDataAccess();

    TableLayout layout2;
    TableLayout layout3;

    public void createGUI() {
        double height = 0;
        MultiFutureScreen multiScreen = (MultiFutureScreen) screen;
        this.code = multiScreen.getCode();
        if (multiScreen.getViewType() == IQViewPort.VERTICAL_VIEW_PORT) {
            height = 590;
        } else {
            height = (590 - MutiQuoteScreen.getDividerSize()) / 2;
        }
        double[][] size = { { TableLayout.FILL }, { 40 / height, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));

        tablePanelA = new TablePanel(this, true);
        tablePanelB = new TablePanel(this, false);
        contextPanel = new MultiFutContextPanel();
        tablePanelA.setDataAccess(dataAccess);
        tablePanelB.setDataAccess(dataAccess);

        topPanel = new TopPanel(this);
        this.add(topPanel, "0,0");
        this.add(scrollPane, "0,1");

        double height2 = 300;
        double[][] size2 = { { TableLayout.FILL }, { 145 / height2, TableLayout.FILL } };
        double[][] size3 = { { TableLayout.FILL }, { 128 / height2, TableLayout.FILL } };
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
        contextPanel.add(tablePanelB, "0,1");

        label.setOpaque(true);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, label);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
    }

    public void repaintPanel() {
        // new test
        if (dataAccess != null && dataAccess.getMonthCodeList() != null) {
            if (dataAccess.getMonthCodeList().size() <= 4) {
                double height2 = 296;
                double[][] size2 = { { TableLayout.FILL }, { 148 / height2, TableLayout.FILL } };
                layout2 = new TableLayout(size2);
                contextPanel.setLayout(layout2);
                contextPanel.setPreferredSize(868, height2);
            } else {
                int monthListSize = dataAccess.getMonthCodeList().size();
                double height2 = (monthListSize - 4) * 38 + 296;
                double[][] size2 = { { TableLayout.FILL },
                        { (148 + 19 * (monthListSize - 4)) / height2, TableLayout.FILL } };
                layout2 = new TableLayout(size2);
                contextPanel.setLayout(layout2);
                contextPanel.setPreferredSize(868, height2);

            }
            tablePanelA.repaintPanel();
            tablePanelB.repaintPanel();
            contextPanel.add(tablePanelA, "0,0");
            contextPanel.add(tablePanelB, "0,1");
            contextPanel.revalidate();
            contextPanel.repaint();
            JViewport vp = scrollPane.getViewport();
            vp.setViewPosition(new Point(0, 0));
        }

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
                tablePanelA.setActive(true);
                tablePanelB.setActive(true);
                if (getTopPanel().isDataInitDone()) {
                    changeCode();
                }
            } else {
                tablePanelA.setActive(false);
                tablePanelB.setActive(false);
                getDataAccess().closeDataRequest(this.getScreen());
            }
        }

    }

    public void changeCode() {
        getDataAccess().closeDataRequest(this.getScreen());
        getDataAccess().setUnderlyingCode(getTopPanel().getCode());
        List<String> monthList = Util.getFutureMonth(getTopPanel().getCode());
        // Edited By Kenneth, For AHFT v6.9
        getDataAccess().setShowAHFT(Util.isAHFTIndex(getTopPanel().getCode()));
        // End Edited
        getDataAccess().setMonthList(monthList);
        repaintPanel();
        getDataAccess().requestData(this.getScreen());

        topPanel.setSelectedItem();
    }

    public void setCode(String code) {
        topPanel.setMutiSessionCode(code);
        this.code = code;
    }

    public String getCode() {
        return this.code;
    }

    public void setPosViewTarget(String posViewTarget) {
        topPanel.setPosViewTarget(posViewTarget);
    }

    public synchronized void update(DataStruct obj) {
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
                if (getDataAccess().isUpdatePanelA()) {
                    getTablePanelA().refresh();
                }
                if (getDataAccess().isUpdatePanelB()) {
                    getTablePanelB().refresh();
                }
            }
        }
    }

    public void clearData() {
    }

    public void regFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("FuturesScreen.Title_Text");
        this.setBackground(bgColor);
        contextPanel.setBackground(bgColor);

        tablePanelA.setColor();
        tablePanelB.setColor();
        topPanel.setColor();
    }

    public void setFont() {
        tablePanelA.setFont();
        tablePanelB.setFont();
        topPanel.setFont();
    }

    public void setText() {
        tablePanelA.setText();
        tablePanelB.setText();
        topPanel.setText();
    }

    public void unRegFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public TopPanel getTopPanel() {
        return topPanel;
    }

    public void setTopPanel(TopPanel topPanel) {
        this.topPanel = topPanel;
    }

    public TablePanel getTablePanelB() {
        return tablePanelB;
    }

    public void setTablePanelB(TablePanel tablePanelB) {
        this.tablePanelB = tablePanelB;
    }

    public TablePanel getTablePanelA() {
        return tablePanelA;
    }

    public void setTablePanelA(TablePanel tablePanelA) {
        this.tablePanelA = tablePanelA;
    }

    public FuturesQuotationDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(FuturesQuotationDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public void setDefaultFocus() {
        topPanel.getIndexComboBox().requestFocusInWindow();
    }

    public void destory() {
        this.screen = null;
        topPanel.destory();
        this.removeAll();
        this.tablePanelA = null;
        this.tablePanelB = null;
        this.topPanel = null;
    }

}
