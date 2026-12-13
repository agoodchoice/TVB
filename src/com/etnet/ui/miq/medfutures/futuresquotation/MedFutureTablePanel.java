package com.etnet.ui.miq.medfutures.futuresquotation;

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
import com.etnet.ui.futures.futuresquotation.QuotationTableModel;
import com.etnet.ui.futures.futuresquotation.bean.FuturesQuotationDataAccess;
import com.etnet.ui.limitalarm.arlertwindow.LimitAlarmAddWindow;
import com.etnet.ui.limitalarm.setup.LimitAlarmSetupPanel;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.FutureUtilities;
import com.etnet.ui.util.IndexFutureUtil;

public class MedFutureTablePanel extends ChartPanel {
    private static final long serialVersionUID = 1L;
    MedSingleFuturePanel outterPanel;

    public IQTable table = new IQTable();

    public MedTableCellRenderer renderer = new MedTableCellRenderer();
    public QuotationTableModel model;

    public FuturesQuotationDataAccess dataAccess;
    public boolean showAOrBTable = true;

    public static int[] columnA;

    public static int[] columnB;

    public static int[] getColumnASize() {
        return columnA;
    }

    public static int[] getColumnBSize() {
        return columnB;
    }

    boolean isActive = false;

    public MedFutureTablePanel(MedSingleFuturePanel outterPanel, boolean showAOrBTable) {
        this.outterPanel = outterPanel;
        setShowAOrBTable(showAOrBTable);
        createGUI();
        setText();
        setColor();
        setFont();
    }

    public void createGUI() {
        double[][] size = { { TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(table, "0,0");

        table.setModel(model);
        table.setDefaultRenderer(Object.class, renderer);
        table.setRowHeight(15);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setRowSelectionAllowed(false);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        setTableColumnWidth();

        tableActionListener();

    }

    public void tableActionListener() {
        LimitAlarmAddWindow.getChangeListner().addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dataAccess.refreshCodeConfigData();
                model.fireTableDataChanged();
            }
        });

        LimitAlarmSetupPanel.getInstance().getChangeListner().addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dataAccess.refreshCodeConfigData();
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
                    String code = outterPanel.getTopPanel().getCode();
                    if (FutureUtilities.isShowLimitAlarm(code)) {
                        int x = locationOnScreen.x;
                        int y = locationOnScreen.y;
                        Frame frame = IQPanel.findParentFrame(MedFutureTablePanel.this);
                        if (column == 2) {
                            LimitAlarmAddWindow.setTitleTpe(LimitAlarmAddWindow.TYPE_BID);
                        } else if (column == 3) {
                            LimitAlarmAddWindow.setTitleTpe(LimitAlarmAddWindow.TYPE_ASK);
                        }

                        List<String> monthList = Util.getFutureMonth(code);
                        if (monthList.size() > 0) {
                            displayCode = IndexFutureUtil.realCode2DisplayCode(code + "." + monthList.get(0));
                        } else {
                            displayCode = "F" + code + "1";
                        }

                        // precision
                        int decpt = 0;
                        String deci = StaticDataController.getDeci(code);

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

    public FuturesQuotationDataAccess getDataAccess() {
        return dataAccess;
    }

    public boolean isActive() {
        return isActive;
    }

    public boolean isShowAOrBTable() {
        return showAOrBTable;
    }

    public void refresh() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                model.fireTableDataChanged();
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

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
            } else {
                dataAccess.closeDataRequest(outterPanel.getScreen());
            }
        }
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("FuturesScreen.Title_Text");
        table.setBackground(bgColor);
        renderer.setColor();
    }

    public void setDataAccess(FuturesQuotationDataAccess dataAccess) {
        this.dataAccess = dataAccess;
        dataAccess.refreshCodeConfigData();
        model.setDataAccess(dataAccess);
        renderer.setDataAccess(dataAccess);
    }

    public void setFont() {
        renderer.setFont();
    }

    private void setShowAOrBTable(boolean showAOrBTable) {
        this.showAOrBTable = showAOrBTable;
        renderer.setShowAOrBTable(showAOrBTable);
        model = new QuotationTableModel(showAOrBTable);
        model.setMedSingleFuturePanel(outterPanel);
    }

    public void setTableColumnWidth() {
        int adj2 = 5;
        int adj1 = 15;
        if (showAOrBTable) {
            columnA = new int[] { 30 + adj1, 35, 35, 35, 35, 58, 33, 38, 43, 43, 52, 50, 50 };// 13
            Util.setColumnWidth(table, columnA);
        } else {
            columnB = new int[] { 33 + adj1, 46 + adj2, 38, 38, 42, 58, 39, 50, 40, 55, 40, 55, 35, 60 };// 14
            Util.setColumnWidth(table, columnB);
        }
    }

    public void setTableColumnWidth(int[]column) {
    	Util.setColumnWidth(table, column);
    }
    
    public void setText() {
        model.setText();
        model.fireTableRowsUpdated(0, 0);
        setTableColumnWidth();
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {

    }

    public void openVCM(boolean b) {
        this.renderer.openVCM(b);
    }
}
