package com.etnet.ui.futures.futuresquotation.AHFT;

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
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.futures.futuresquotation.FuturesQuotationPanel;
import com.etnet.ui.futures.futuresquotation.FuturesQuotationScreen;
import com.etnet.ui.futures.futuresquotation.bean.QuotationInfo;
import com.etnet.ui.limitalarm.arlertwindow.LimitAlarmAddWindow;
import com.etnet.ui.limitalarm.setup.LimitAlarmSetupPanel;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.FutureUtilities;
import com.etnet.ui.util.IndexFutureUtil;

public class AHFTQuotationPanel extends FuturesQuotationPanel {
    FuturesQuotationScreen screen;
    private boolean showAOrBTable = true;

    public AHFTQuotationPanel(FuturesQuotationScreen screen, boolean showAOrBTable) {
        super();
        this.screen = screen;
        this.showAOrBTable = showAOrBTable;
        model = new AHFTQuotationTableModel();
        createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    private IQTable table = new IQTable();
    private AHFTQuotationTableCellRenderer renderer = new AHFTQuotationTableCellRenderer();
    private AHFTQuotationTableModel model;

    public void setDataAccess(AHFTFuturesQuotationDataAccess dataAccess) {
        model.setDataAccess(dataAccess);
        renderer.setDataAccess(dataAccess);
    }

    public void repaintPanel() {
        double[][] size = { { TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(table, "0,0");
        setTableColumnWidth();
    }

    public void createGUI() {
        double[][] size = { { TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));

        this.add(table, "0,0");

        table.setModel(model);
        table.setBaseRowHeight(19);
        table.setDefaultRenderer(Object.class, renderer);
        table.setRowSelectionAllowed(true);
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
                    QuotationInfo infoUnderly = model.getDataAccess().getUnderlyingInfo();
                    String code = screen.getTopPanel().getCode();
                    if (FutureUtilities.isShowLimitAlarm(code)) {
                        int x = locationOnScreen.x;
                        int y = locationOnScreen.y;
                        Frame frame = IQPanel.findParentFrame(AHFTQuotationPanel.this);
                        if (column == 2) {
                            LimitAlarmAddWindow.setTitleTpe(LimitAlarmAddWindow.TYPE_BID);
                        } else if (column == 3) {
                            LimitAlarmAddWindow.setTitleTpe(LimitAlarmAddWindow.TYPE_ASK);
                        }
                        List<String> monthList = Util.getFutureMonth(code);
                        String tmpCode = code;
                        if (monthList.size() > 0) {
                            if (!Util.isAHFTIndex(code)) {
                                tmpCode = Util.getAHFTCode(code);
                            }
                            displayCode = IndexFutureUtil.realCode2DisplayCode(tmpCode + "." + monthList.get(0));
                        } else {
                            displayCode = "F" + screen.getCode() + "1";
                        }

                        // precision
                        int decpt = 0;
                        String deci = StaticDataController.getDeci(infoUnderly.getName());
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
        int adj2 = 3;
        int adj1 = 16;
        Util.setColumnWidth(table, new int[] { 46 + adj1, 62 + adj2*2, 53, 51, 62, 98, 52, 68, 73, 64, 76, 79, 106-adj2*2 });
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

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        ;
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

    public void changeAfhtStatus() {
        refresh();
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("FuturesScreen.Title_Text");
        table.setBackground(bgColor);
        super.setColor();
        renderer.setColor();
    }

}
