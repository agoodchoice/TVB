package com.etnet.ui.componets;

import java.awt.Font;
import java.util.Vector;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableModel;

public class IQTable extends JTable {
    Font baseFont = null;
    int baseRowHeight = -1;
    double ratio = 1.0;
    double xratio = 1.0;
    double yratio = 1.0;

    // int[] baseColWidth;
    // boolean needAutoResize = false;

    public double getXratio() {
        return xratio;
    }

    public void setXratio(double xratio) {
        this.xratio = xratio;
    }

    public double getYratio() {
        return yratio;
    }

    public void setYratio(double yratio) {
        this.yratio = yratio;
    }

    public void setBaseRowHeight(int rowHeight) {
        baseRowHeight = rowHeight;
    }

    public int getBaseRowHeight() {
        return baseRowHeight;
    }

    int baseHeaderHeight = -1;
    private int showNum;

    public int getBaseHeaderHeight() {
        return baseHeaderHeight;
    }

    public void setBaseHeaderHeight(int rowHeight) {
        this.baseHeaderHeight = rowHeight;
    }

    public void setRowHeight(int rowHeight) {
        if (baseRowHeight == -1)
            baseRowHeight = rowHeight;
        super.setRowHeight(rowHeight);
    }
    
    public void setShowRowNumInScreen(int showNum){
        this.showNum = showNum;
    }

    public int getShowNumInScreen() {
        return showNum;
    }

    public void setFont(Font font) {
        if (baseFont == null)
            baseFont = font;
        super.setFont(font);
    }

    public Font getBaseFont() {
        return baseFont;
    }

    public void setBaseFont(Font baseFont) {
        this.baseFont = baseFont;
        this.setFocusable(false);
    }

    public IQTable() {
        super();
    }

    public IQTable(int numRows, int numColumns) {
        super(numRows, numColumns);
    }

    public IQTable(Object[][] rowData, Object[] columnNames) {
        super(rowData, columnNames);
    }

    public IQTable(TableModel dm, TableColumnModel cm, ListSelectionModel sm) {
        super(dm, cm, sm);
    }

    public IQTable(TableModel dm, TableColumnModel cm) {
        super(dm, cm);
    }

    public IQTable(TableModel dm) {
        super(dm);
    }

    public IQTable(Vector rowData, Vector columnNames) {
        super(rowData, columnNames);
    }

    public void setRatio(double ratio) {
        this.ratio = ratio;
    }

    public double getRatio() {
        return ratio;
    }

    // public boolean getNeedAotuResize() {
    // return needAutoResize;
    // }
    //
    // public void setNeedAutoResize(boolean needAutoResize) {
    // this.needAutoResize = needAutoResize;
    // }
    //
    // public void setBaseColWidth(int[] colWidth) {
    // baseColWidth = colWidth;
    // }
    //
    // public int[] getBaseColWidth() {
    // return baseColWidth;
    // }
}
