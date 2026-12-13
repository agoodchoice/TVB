package com.etnet.ui.chart.compare;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.Rectangle;

import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicTableHeaderUI;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

public class CompareTableHeaderUI extends BasicTableHeaderUI {

    private CompareTableCellRenderer tableCellRenderer;

    public CompareTableHeaderUI(CompareTableCellRenderer tableCellRenderer) {
        this.tableCellRenderer = tableCellRenderer;
    }

    public void paint(Graphics g, JComponent c) {
        if (header.getColumnModel().getColumnCount() <= 0) {
            return;
        }
        boolean ltr = header.getComponentOrientation().isLeftToRight();
        Rectangle clip = g.getClipBounds();
        Point left = clip.getLocation();
        Point right = new Point(clip.x + clip.width - 1, clip.y);
        TableColumnModel cm = header.getColumnModel();
        int cMin = header.columnAtPoint(ltr ? left : right);
        int cMax = header.columnAtPoint(ltr ? right : left);
        if (cMin == -1) {
            cMin = 0;
        }
        if (cMax == -1) {
            cMax = cm.getColumnCount() - 1;
        }

        TableColumn draggedColumn = header.getDraggedColumn();
        int columnWidth;
        Rectangle cellRect = header.getHeaderRect(ltr ? cMin : cMax);
        TableColumn aColumn;
        if (ltr) {
            for (int column = cMin; column <= cMax; column++) {
                if (column == 0 || column == 1 || column == 2) {
                    aColumn = cm.getColumn(column);
                    columnWidth = aColumn.getWidth();
                    if (aColumn != draggedColumn) {
                        paintCombineCell(g, ltr, cm, 0, 2);
                    }
                    cellRect.x += columnWidth;
                    continue;
                }
                aColumn = cm.getColumn(column);
                columnWidth = aColumn.getWidth();
                cellRect.width = columnWidth;
                if (aColumn != draggedColumn) {
                    paintCell(g, cellRect, column);
                }
                cellRect.x += columnWidth;
            }
        } else {
            for (int column = cMax; column >= cMin; column--) {
                aColumn = cm.getColumn(column);
                columnWidth = aColumn.getWidth();
                cellRect.width = columnWidth;
                if (aColumn != draggedColumn) {
                    paintCell(g, cellRect, column);
                }
                cellRect.x += columnWidth;
            }
        }
        rendererPane.removeAll();
    }

    private void paintCombineCell(Graphics g, boolean ltr, TableColumnModel cm, int from, int to) {
        Rectangle cellRect = header.getHeaderRect(ltr ? from : to);
        int width = 0;
        for (int i = from; i <= to; i++) {
            width = width + cm.getColumn(i).getWidth();
        }
        paintCell(g, new Rectangle(cellRect.x, cellRect.y, width, cellRect.height), to);
    }

    private void paintCell(Graphics g, Rectangle cellRect, int columnIndex) {
        TableColumn aColumn = header.getColumnModel().getColumn(columnIndex);
        TableCellRenderer renderer = aColumn.getHeaderRenderer();
        if (renderer == null) {
            renderer = tableCellRenderer;
        }
        Component component = renderer.getTableCellRendererComponent(header.getTable(), header.getTable().getModel()
                .getColumnName(columnIndex), false, false, -1, columnIndex);
        rendererPane
                .paintComponent(g, component, header, cellRect.x, cellRect.y, cellRect.width, cellRect.height, true);
    }
}
