package com.etnet.ui.futures.futurespricedepth;

import info.clearthought.layout.TableLayout;

import java.awt.Dimension;
import java.lang.reflect.InvocationTargetException;

import javax.swing.SwingUtilities;

import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.futures.futurespricedepth.bean.DepthDataAccess;
import com.etnet.ui.translog.Util;

public class EasPanel extends InnerPanel {
    Screen screen;

    public EasPanel(Screen screen) {
        createGUI();
        this.setFont();
        this.setText();
        this.setColor();
    }

    private IQTable table = new IQTable();
    private EasTabelCellRenderer renderer = new EasTabelCellRenderer();
    private EasTableModel model = new EasTableModel();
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
        double height = 138;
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
    }

    private void setTableColumnWidth() {
        int adj = 9+5+6;
        int adj2 = -14-2;
        int adj3 = 5; 
        // Util.setColumnWidth(table, new int[] { 46, 65, 57, 54, 59, 85, 49, 63, 50, 81, 56, 85, 54, 86 });
        // Util.setColumnWidth(table, new int[] { 52, 60, 57, 54, 59, 84, 49, 63, 50, 81, 56, 85, 54, 86 });
        // Util.setColumnWidth(table, new int[] { 52, 62, 53, 52, 62, 75, 55, 70, 55, 80, 55, 80, 55, 86 });
        if ((dataAccess != null) && (dataAccess.getShowAHFT())) {
            Util.setColumnWidth(table, new int[] { 52 - adj2, 62 + adj, 53, 51, 62, 95, 55, 70, 60, 95, 55, 95, 55,
                    86 - adj3+20 });
        } else {
            Util.setColumnWidth(table, new int[] { 52 - adj2, 45 + adj, 53, 51, 62, 95, 55, 70, 60, 95, 55, 95, 55,
                    86 - adj3+20 });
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

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        ;
    }

    public static void main(String[] args) {
        EasPanel panel = new EasPanel(null);
        panel.setDataAccess(new DepthDataAccess());
        Util.testPanel(panel, 890, 138);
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
        model.fireTableRowsUpdated(-1, -1);
        setTableColumnWidth();
    }

    public void setColor() {
        table.setBackground(ResManager.getColor("FuturesScreen.Title_Text"));
        renderer.setColor();
    }
}
