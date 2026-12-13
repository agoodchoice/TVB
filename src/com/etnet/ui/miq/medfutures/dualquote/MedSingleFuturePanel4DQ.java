package com.etnet.ui.miq.medfutures.dualquote;

import info.clearthought.layout.TableLayout;

import java.awt.Point;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JViewport;

import com.etnet.ui.comm.Screen;
import com.etnet.ui.miq.medfutures.futuresquotation.MedSingleFuturePanel;
import com.etnet.ui.translog.Util;

public class MedSingleFuturePanel4DQ extends MedSingleFuturePanel {

    public static int height = 25;
    public static int width = 610;

    private static final long serialVersionUID = 1L;

    public MedSingleFuturePanel4DQ(Screen screen) {
        super(screen);
    }

    public void createGUI() {
        final double BH = 310D / 2;

        double[][] size = { { TableLayout.FILL }, { 20 / BH, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));

        tablePanelA = new MedFutureTablePanel4DQ(this, true) {
            public void setTableColumnWidth() {
                // columnB = new int[] { 35, 38, 35, 35, 38, 55, 35, 35, 45, 45, 55, 40, 50 };// 13
                // columnB = new int[] { 35, 38, 35, 35, 38, 55, 35, 37, 43, 45, 55, 40, 50 };// 13
            	
                int adj = 3;
                columnB = new int[] { 33+ adj*4, 36-1, 35-1, 35-1, 38-1, 58-adj+3, 34, 39, 43, 44, 54-adj, 40, 50 };// 13
                Util.setColumnWidth(table, columnB);
                
            };
        };
        tablePanelB = new MedFutureTablePanel4DQ(this, false);
        contextPanel = new FutureContextPanel4DQ();
        tablePanelA.setDataAccess(dataAccess);
        tablePanelB.setDataAccess(dataAccess);

        topPanel = new MedFutureTopPanel4DQ(this);
        topPanel.setShowHyperLink(true);
        topPanel.setBorder(null);

        double height2 = 146;
        double[][] size2 = { { TableLayout.FILL }, { 145 / height2, TableLayout.FILL } };
        double[][] size3 = { { TableLayout.FILL }, { 128 / height2, TableLayout.FILL } };
        // double[][] size2 = { { TableLayout.FILL }, { TableLayout.FILL } };
        // double[][] size3 = { { TableLayout.FILL }, { TableLayout.FILL } };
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

        contextPanel.setPreferredSize(width, height2 - 20);
        contextPanel.add(tablePanelA, "0,0");
        contextPanel.revalidate();
        contextPanel.repaint();

        this.add(topPanel, "0,0");
        scrollPane.getViewport().add(contextPanel);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, new JLabel());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        
        this.add(scrollPane, "0,1");
    }

    public void repaintPanel() {
        if (dataAccess != null && dataAccess.getMonthCodeList() != null) {

            // if (dataAccess.getMonthCodeList().size() <= 4) {
            // double height2 = 130;
            // double[][] size3 = { { TableLayout.FILL }, { 128 / height2, TableLayout.FILL } };
            // layout3 = new TableLayout(size3);
            // contextPanel.setLayout(layout3);
            // contextPanel.setPreferredSize(width, height2 - 20);
            // scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
            //
            // } else if (dataAccess.getMonthCodeList().size() == 5) {
            // double height2 = 148;
            // double[][] size3 = { { TableLayout.FILL }, { 145 / height2, TableLayout.FILL } };
            // layout3 = new TableLayout(size3);
            // contextPanel.setLayout(layout3);
            // contextPanel.setPreferredSize(width, height2 - 20);
            // scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            //
            // } else if (dataAccess.getMonthCodeList().size() == 6) {
            // double height2 = 162;
            // double[][] size3 = { { TableLayout.FILL }, { 160 / height2, TableLayout.FILL } };
            // layout3 = new TableLayout(size3);
            // contextPanel.setLayout(layout3);
            // contextPanel.setPreferredSize(width, height2 - 20);
            // scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            //
            // } else if (dataAccess.getMonthCodeList().size() == 7) { // CUS
            // double height2 = 177;
            // double[][] size4 = { { TableLayout.FILL }, { 175 / height2, TableLayout.FILL } };
            // layout4 = new TableLayout(size4);
            // contextPanel.setLayout(layout4);
            // contextPanel.setPreferredSize(width, height2 - 20);
            // scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            //
            // } else if (dataAccess.getMonthCodeList().size() >= 8) {
            // double height2 = 192;
            // double[][] size4 = { { TableLayout.FILL }, { 190 / height2, TableLayout.FILL } };
            // layout4 = new TableLayout(size4);
            // contextPanel.setLayout(layout4);
            // contextPanel.setPreferredSize(width, height2 - 20);
            // scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            // }

            int monthListSize = dataAccess.getMonthCodeList().size();

            if (monthListSize < 4) {
                monthListSize = 4;
            }

            double height2 = 132 + (15 * (monthListSize - 4));
            double[][] size3 = { { TableLayout.FILL },
                    { (110 + (15 * (monthListSize - 4))) / height2, TableLayout.FILL } };
            layout3 = new TableLayout(size3);
            contextPanel.setLayout(layout3);
            contextPanel.setPreferredSize(width, height2);
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

            tablePanelA.repaintPanel();
            contextPanel.add(tablePanelA, "0,0");
            contextPanel.revalidate();
            contextPanel.repaint();
            scrollPane.getViewport().add(contextPanel);
            // set scrollPane to top position
            JViewport vp = scrollPane.getViewport();
            vp.setViewPosition(new Point(0, 0));

            // System.err.println("in MedSingleFuturePan4DQ, finish re-layout");

        }

    }

}
