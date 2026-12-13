package com.etnet.ui.futures.multQuoteFutures;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.List;

import javax.swing.JTable;
import javax.swing.SwingUtilities;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.componets.ChartPanel;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.futures.futuresquotation.QuotationTableCellRenderer;
import com.etnet.ui.futures.futuresquotation.QuotationTableModel;
import com.etnet.ui.futures.futuresquotation.bean.FuturesQuotationDataAccess;
import com.etnet.ui.limitalarm.arlertwindow.LimitAlarmAddWindow;
import com.etnet.ui.limitalarm.setup.LimitAlarmSetupPanel;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.FutureUtilities;
import com.etnet.ui.util.IndexFutureUtil;

public class TablePanel extends ChartPanel {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    MultiFuturePanel outterPanel;

    public TablePanel(MultiFuturePanel outterPanel, boolean showAOrBTable) {
        this.outterPanel = outterPanel;
        setShowAOrBTable(showAOrBTable);
        createGUI();
        setText();
        setColor();
        setFont();
    }

    private IQTable table = new IQTable();
    private QuotationTableCellRenderer renderer = new QuotationTableCellRenderer();
    private QuotationTableModel model;
    private FuturesQuotationDataAccess dataAccess;

    private boolean showAOrBTable = true;

    public boolean isShowAOrBTable() {
        return showAOrBTable;
    }

    private void setShowAOrBTable(boolean showAOrBTable) {
        this.showAOrBTable = showAOrBTable;
        renderer.setShowAOrBTable(showAOrBTable);
        renderer.setMultiFuturePanel(outterPanel);
        model = new QuotationTableModel(showAOrBTable);
        model.setMultiFuturePanel(outterPanel);
    }

    public void createGUI() {
        double[][] size = { { TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(table, "0,0");

        table.setModel(model);
        table.setDefaultRenderer(Object.class, renderer);
        table.setRowHeight(19);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setRowSelectionAllowed(false);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        setTableColumnWidth();

        LimitAlarmAddWindow.getChangeListner().addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                model.fireTableDataChanged();
            }
        });

        LimitAlarmSetupPanel.getInstance().getChangeListner().addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                model.fireTableDataChanged();
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                JTable sortTable = (JTable) e.getSource();
                Point p = new Point(e.getX(), e.getY());
                int row = sortTable.rowAtPoint(p);
                int column = sortTable.columnAtPoint(p);
                Point locationOnScreen = sortTable.getLocationOnScreen();
                String displayCode = "";
                if (showAOrBTable && row == 1 && (column == 2 || column == 3)) {
                    // add by silva
                    if (FutureUtilities.isShowLimitAlarm(outterPanel.getTopPanel().getCode())) {
                        int x = locationOnScreen.x;
                        int y = locationOnScreen.y;
                        Frame frame = IQPanel.findParentFrame(TablePanel.this);
                        if (column == 2) {
                            LimitAlarmAddWindow.setTitleTpe(LimitAlarmAddWindow.TYPE_BID);
                        } else if (column == 3) {
                            LimitAlarmAddWindow.setTitleTpe(LimitAlarmAddWindow.TYPE_ASK);
                        }

                        List<String> monthList = Util.getFutureMonth(outterPanel.getTopPanel().getCode());
                        if (monthList.size() > 0) {
                            displayCode = IndexFutureUtil.realCode2DisplayCode(outterPanel.getTopPanel().getCode()
                                    + "." + monthList.get(0));
                        } else {
                            displayCode = "F" + outterPanel.getTopPanel().getCode() + "1";
                        }
                        // precision
                        int decpt = 0;
                        String deci = StaticDataController.getDeci(outterPanel.getTopPanel().getCode());

                        if (com.etnet.ui.formatter.Util.isInteger(deci)) {
                            decpt = Integer.parseInt(deci);
                        }
                        LimitAlarmAddWindow.setDecpt(decpt);
                        LimitAlarmAddWindow.setIsDecpt(true);
                        LimitAlarmAddWindow.showFuture(frame, displayCode,
                                                       x + (int) Math.rint(200 * TableLayout.ratio), y + 2
                                                               * table.getRowHeight(), 320, 320, table);
                    }
                }
            }
        });

    }

    public void repaintPanel() {
        double[][] size = { { TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(table, "0,0");
        setTableColumnWidth();
        this.revalidate();
        this.repaint();
    }

    private void setTableColumnWidth() {
        int adj = 3;
        int adj_month = 15;
        int adj2 = 5;
        if (showAOrBTable) {
            int[] columnA = new int[] { 46 + adj_month, 62, 53, 51, 62, 100, 50, 68, 73, 64, 76, 79, 84 };
            Util.setColumnWidth(table, columnA);
        } else {
            int[] columnB = new int[] { 46 + adj_month, 62 + adj*2, 53, 51, 62, 85-adj2, 55, 67, 58, 84-adj2*2, 55+adj2, 84-adj2*2, 55, 92 };
            Util.setColumnWidth(table, columnB);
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

            } else {
                dataAccess.closeDataRequest(outterPanel.getScreen());
            }
        }
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        ;
    }

    public FuturesQuotationDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(FuturesQuotationDataAccess dataAccess) {
        this.dataAccess = dataAccess;
        model.setDataAccess(dataAccess);
        renderer.setDataAccess(dataAccess);
    }

    public void refresh() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                model.fireTableDataChanged();
            }
        });
    }

    public void setFont() {
        renderer.setFont();
    }

    public void setText() {
        model.setText();
        model.fireTableRowsUpdated(0, 0);
        setTableColumnWidth();
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("FuturesScreen.Title_Text");
        table.setBackground(bgColor);
        renderer.setColor();
    }
}
