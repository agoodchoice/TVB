package com.etnet.ui.futures.futuresquotation;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.JTable;
import javax.swing.SwingUtilities;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.futures.futuresquotation.bean.FuturesQuotationDataAccess;
import com.etnet.ui.limitalarm.arlertwindow.LimitAlarmAddWindow;
import com.etnet.ui.limitalarm.setup.LimitAlarmSetupPanel;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.FutureUtilities;
import com.etnet.ui.util.IndexFutureUtil;

public class SingleFuturesQuotationPanel extends FuturesQuotationPanel {
    Screen screen;
    SingleFuturesTopPanel topPanel;

    public SingleFuturesQuotationPanel(Screen screen, boolean showAOrBTable, SingleFuturesTopPanel topPanel) {
        super();
        this.screen = screen;
        this.topPanel = topPanel;
        setShowAOrBTable(showAOrBTable);
        createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    private IQTable table = new IQTable();
    private DualQuotationTableCellRenderer renderer = new DualQuotationTableCellRenderer();
    private DualQuotationTableModel model;
    private FuturesQuotationDataAccess dataAccess;

    public FuturesQuotationDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(FuturesQuotationDataAccess dataAccess) {
        this.dataAccess = dataAccess;
        model.setDataAccess(dataAccess);
        renderer.setDataAccess(dataAccess);
    }

    private boolean showAOrBTable = true;

    public boolean isShowAOrBTable() {
        return showAOrBTable;
    }

    private void setShowAOrBTable(boolean showAOrBTable) {
        this.showAOrBTable = showAOrBTable;
        renderer.setShowAOrBTable(showAOrBTable);
        renderer.setTopPanel(topPanel);
        model = new DualQuotationTableModel(showAOrBTable);
        model.setTopPanel(topPanel);
    }

    public void createGUI() {
        double[][] size = { { TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));

        this.add(table, "0,0");

        table.setModel(model);
        table.setBaseRowHeight(18);
        table.setDefaultRenderer(Object.class, renderer);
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
                    if (FutureUtilities.isShowLimitAlarm(topPanel.getCode())) {
                        int x = locationOnScreen.x;
                        int y = locationOnScreen.y;
                        Frame frame = IQPanel.findParentFrame(SingleFuturesQuotationPanel.this);
                        if (column == 2) {
                            LimitAlarmAddWindow.setTitleTpe(LimitAlarmAddWindow.TYPE_BID);
                        } else if (column == 3) {
                            LimitAlarmAddWindow.setTitleTpe(LimitAlarmAddWindow.TYPE_ASK);
                        }

                        List<String> monthList = Util.getFutureMonth(topPanel.getCode());
                        if (monthList.size() > 0) {
                            displayCode = IndexFutureUtil.realCode2DisplayCode(topPanel.getCode() + "."
                                    + monthList.get(0));
                        } else {
                            displayCode = "F" + screen.getCode() + "1";
                        }
                        // precision
                        int decpt = 0;
                        String deci = StaticDataController.getDeci(topPanel.getCode());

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

    private void setTableColumnWidth() {
        int adj = 12;
        if (showAOrBTable) {
            Util.setColumnWidth(table, new int[] { 46 + adj, 62, 53, 51, 62, 97, 52, 68, 73, 64, 76, 79, 106 });
        } else {
            Util.setColumnWidth(table, new int[] { 46 + adj, 62, 53, 51, 62, 85, 55, 70, 65, 85, 55, 85, 55, 92 });
        }
    }

    private boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
        }
    }

    // public static void main(String[] args) {
    // SingleFuturesQuotationPanel panel = new SingleFuturesQuotationPanel(null, false);
    // panel.setDataAccess(new FuturesQuotationDataAccess());
    // Util.testPanel(panel, 890, 119);
    // }

    public synchronized void refresh() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                model.fireTableDataChanged();
            }
        });
    }

    public void setFont() {
        super.setFont();
        renderer.setFont();
    }

    public void setText() {
        model.setText();
        model.fireTableRowsUpdated(-1, -1);
        setTableColumnWidth();
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("FuturesScreen.Title_Text");
        table.setBackground(bgColor);
        super.setColor();
        renderer.setColor();
    }

}
