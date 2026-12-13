package com.etnet.ui.miq.medfutures.dualfuture;

import info.clearthought.layout.TableLayout;

import java.awt.Color;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JScrollPane;

import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.miq.medfutures.futuresquotation.MedFutureTablePanel;
import com.etnet.ui.miq.medfutures.futuresquotation.MedFutureTopPanel;
import com.etnet.ui.miq.medfutures.futuresquotation.MedSingleFuturePanel;
import com.etnet.ui.portfolio.defaultscreen.test.TestStruct;

public class MedDualFutureSinglePanel extends MedSingleFuturePanel {

    private static final long serialVersionUID = 1L;

    public MedDualFutureSinglePanel(Screen screen) {
        super(screen);
    }

    public void createGUI() {
        // double height = 170d;
        double height = 150d;
        // double[][] size = { { TableLayout.FILL }, { 25, 243 } };
        // double[][] size = { { TableLayout.FILL }, { 25, 125/height } };
        double[][] size = { { TableLayout.FILL }, { 25, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));

        tablePanelA = new MedFutureTablePanel(this, true);
        contextPanel = new DualFutureContextPanel();
        tablePanelA.setDataAccess(dataAccess);
        topPanel = new MedFutureTopPanel(this);
        double height2 = 145d;
        double[][] size2 = { { TableLayout.FILL }, { TableLayout.FILL } };
        double[][] size3 = { { TableLayout.FILL }, { TableLayout.FILL } };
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

        contextPanel.setPreferredSize(620, 122);
        contextPanel.add(tablePanelA, "0,0");

        this.add(topPanel, "0,0");
        this.add(scrollPane, "0,1");

        scrollPane.getViewport().add(contextPanel);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, new JLabel());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
    }

    public void setFocus() {
        topPanel.setFocus();
    }

    public void repaintPanel() {
        if (dataAccess != null && dataAccess.getMonthCodeList() != null) {
            int monthListSize = dataAccess.getMonthCodeList().size();
            double wholeTablesHeight = 116;
            double tableAHeight;

            if (monthListSize < 4) {
                monthListSize = 4;
            }

            tableAHeight = (136 + (monthListSize - 4) * 15) * TableLayout.ratio;
            wholeTablesHeight = tableAHeight;

            double[][] wholeTablesSize = { { TableLayout.FILL }, { TableLayout.FILL } };

            layout3 = new TableLayout(wholeTablesSize);
            contextPanel.setLayout(layout3);
            contextPanel.setPreferredSize(620, wholeTablesHeight);
            if (monthListSize <= 5) {
                scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
            } else {
                scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            }

            scrollPane.getViewport().add(contextPanel);

            // if (dataAccess.getMonthCodeList().size() <= 4) {
            // double height2 = 130;
            // double[][] size3 = { { TableLayout.FILL }, { 128 / height2, TableLayout.FILL } };
            // layout3 = new TableLayout(size3);
            // contextPanel.setLayout(layout3);
            // contextPanel.setPreferredSize(620, height2 - 20);
            // scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
            // scrollPane.getViewport().add(contextPanel);
            //
            // } else if (dataAccess.getMonthCodeList().size() == 5) {
            // double width = 620;
            // double height2 = 148;
            // double[][] size3 = { { TableLayout.FILL }, { 145 / height2, TableLayout.FILL } };
            // layout3 = new TableLayout(size3);
            // contextPanel.setLayout(layout3);
            // // contextPanel.setPreferredSize(width,height2-20);
            // contextPanel.setPreferredSize(width, height2);
            // // contextPanel.add(tablePanelA, "0,0");
            // scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
            // scrollPane.getViewport().add(contextPanel);
            //
            // } else if (dataAccess.getMonthCodeList().size() == 6) {
            // double height2 = 162;
            // double[][] size3 = { { TableLayout.FILL }, { 160 / height2, TableLayout.FILL } };
            // layout3 = new TableLayout(size3);
            // contextPanel.setLayout(layout3);
            // contextPanel.setPreferredSize(620, height2 - 20);
            // scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            // scrollPane.getViewport().add(contextPanel);
            //
            // } else if (dataAccess.getMonthCodeList().size() == 7) { // CUS
            // double height2 = 177;
            // double[][] size4 = { { TableLayout.FILL }, { 175 / height2, TableLayout.FILL } };
            // layout4 = new TableLayout(size4);
            // contextPanel.setLayout(layout4);
            // contextPanel.setPreferredSize(620, height2 - 22);
            // scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            // scrollPane.getViewport().add(contextPanel);
            //
            // } else if (dataAccess.getMonthCodeList().size() >= 8) {
            // double height2 = 190;
            // double[][] size4 = { { TableLayout.FILL }, { 188 / height2, TableLayout.FILL } };
            // layout4 = new TableLayout(size4);
            // contextPanel.setLayout(layout4);
            // contextPanel.setPreferredSize(620, height2 - 22);
            // scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            // scrollPane.getViewport().add(contextPanel);
            // }

            tablePanelA.repaintPanel();
            contextPanel.add(tablePanelA, "0,0");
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
                if (getTopPanel().isDataInitDone()) {
                    changeCode();
                }
            } else {
                tablePanelA.setActive(false);
                getDataAccess().closeDataRequest(this.getScreen());
            }
        }

    }

    public void setColor() {
        Color bgColor = ResManager.getColor("FuturesScreen.Title_Text");
        this.setBackground(bgColor);
        contextPanel.setBackground(bgColor);

        tablePanelA.setColor();
        topPanel.setColor();
    }

    public void setFont() {
        tablePanelA.setFont();
        topPanel.setFont();
    }

    public void setShowHyperLink(boolean showHyperLink) {
        topPanel.setShowHyperLink(showHyperLink);
        if (!showHyperLink) {
            dataAccess.sign = 2010;
        }
    }

    public void setText() {
        tablePanelA.setText();
        topPanel.setText();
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
            } else if (obj instanceof QuoteQueue) {
                dataAccess.updateData((QuoteQueue) obj);
                if (getDataAccess().isUpdatePanelA()) {
                    getTablePanelA().refresh();
                }
            }
        }
    }

}
