package com.etnet.ui.futures.futurespricedepth;

import info.clearthought.layout.TableLayout;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;
import java.lang.reflect.InvocationTargetException;

import javax.swing.SwingUtilities;

import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.futures.futurespricedepth.bean.DepthDataAccess;
import com.etnet.ui.translog.Util;

public class DepthPanel extends InnerPanel {
    Screen screen;

    public DepthPanel(Screen screen) {
        this.screen = screen;
        createGUI();
        this.setFont();
        this.setColor();
        this.setText();
    }

    private IQTable table = new IQTable();
    private DepthTableCellRenderer renderer = new DepthTableCellRenderer();
    private DepthTableModel model = new DepthTableModel();

    private DepthDataAccess dataAccess;

    public DepthDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(DepthDataAccess dataAccess) {
        this.dataAccess = dataAccess;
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
        table.setBaseRowHeight(23);
        table.setDefaultRenderer(Object.class, renderer);
        table.setRowSelectionAllowed(false);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        setTableColumnWidth();
        table.addMouseMotionListener(new MouseMotionListener() {

            public void mouseMoved(MouseEvent e) {
                Point p = new Point(e.getX(), e.getY());
                int row = table.rowAtPoint(p);
                int clumun = table.columnAtPoint(p);
                if (clumun == 0 && row > 1) {
                    if (model.getRowPos(row) != 0) {
                        int index = model.getDataIndex(row);
                        if (index != dataAccess.getCurrentMonthIndex()) {
                            table.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                            return;
                        }
                    }
                }
                table.setCursor(Cursor.getDefaultCursor());
            }

            public void mouseDragged(MouseEvent e) {
            }
        });
        table.addMouseListener(new MouseAdapter() {
            // @Override
            // public void mouseClicked(MouseEvent e) {
            // if (table.getSelectedColumn() == 0 && table.getSelectedRow() > 1) {
            // if (model.getRowPos(table.getSelectedRow()) != 0) {
            // int index = model.getDataIndex(table.getSelectedRow());
            // if (index != dataAccess.getCurrentMonthIndex()) {
            // DepthPanel.this.firePropertyChange("ChangeMonthClick", table.getSelectedRow(), index);
            // }
            // }
            // }
            // }

            @Override
            public void mousePressed(MouseEvent e) {
                if (table.getSelectedColumn() == 0 && table.getSelectedRow() > 1) {
                    if (model.getRowPos(table.getSelectedRow()) != 0) {
                        int index = model.getDataIndex(table.getSelectedRow());
                        if (index != dataAccess.getCurrentMonthIndex()) {
                            DepthPanel.this.firePropertyChange("ChangeMonthClick", table.getSelectedRow(), index);
                        }
                    }
                }
            }

        });
    }

    private void setTableColumnWidth() {
        // Util.setColumnWidth(table, new int[] { 46, 62, 53, 51, 62, 78, 62, 68, 73, 64, 76, 79, 116 });
        // Util.setColumnWidth(table, new int[] { 52, 62, 53, 51, 62, 78, 60, 64, 73, 64, 76, 79, 116 });
        int adj =12 + 12 + 12;
        Util.setColumnWidth(table, new int[] { 52+ adj, 62, 53, 51, 62, 100, 50, 68, 73, 64, 76, 79, 100 });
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

    public static void main(String[] args) {
        DepthPanel panel = new DepthPanel(null);
        panel.setDataAccess(new DepthDataAccess());
        Util.testPanel(panel, 890, 161);
    }

    public void refresh() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                // totalNoOfTransaction.setText(Util.toString(getDataAccess().getNoOfTransactionCount()));
                // tatoalVol.setText(Util.toString(getDataAccess().getVolumeCount()));
                model.fireTableDataChanged();
            }
        });
    }

    public void setFont() {
        renderer.setFont();
    }

    public void setText() {
        // totalTextLabelA.setText(ResManager.getText("FuturesScreen.totalText"));
        model.setText();
        model.fireTableRowsUpdated(-1, -1);
        setTableColumnWidth();
    }

    public void setColor() {
        table.setBackground(ResManager.getColor("FuturesScreen.Title_Text"));
        renderer.setColor();
    }

}
