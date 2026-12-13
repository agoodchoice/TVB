package com.etnet.ui.componets;

import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JViewport;
import javax.swing.event.MouseInputListener;
import javax.swing.plaf.basic.BasicTableHeaderUI;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

import com.etnet.ui.monitorlist.TablePanel;
import com.etnet.ui.portfolio.defaultscreen.PortfolioTablePanel;

public class FixedColTableHeaderUI extends BasicTableHeaderUI {

    private static Cursor resizeCursor = Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR);

    private int fixedFrontCol = 2;
    private JPanel panel;

    /**
     * This inner class is marked &quot;public&quot; due to a compiler bug. This class should be treated as a
     * &quot;protected&quot; inner class. Instantiate it only within subclasses of BasicTableUI.
     */

    public class MouseInputHandler implements MouseInputListener {

        private int mouseXOffset;
        private Cursor otherCursor = resizeCursor;
        private boolean isSave;

        public void mouseClicked(MouseEvent e) {
        }

        private boolean canResize(TableColumn column) {
            return (column != null) && header.getResizingAllowed() && column.getResizable();
        }

        private TableColumn getResizingColumn(Point p) {
            return getResizingColumn(p, header.columnAtPoint(p));
        }

        private TableColumn getResizingColumn(Point p, int column) {
            if (column == -1) {
                return null;
            }
            Rectangle r = header.getHeaderRect(column);
            r.grow(-3, 0);
            if (r.contains(p)) {
                return null;
            }
            int midPoint = r.x + r.width / 2;
            int columnIndex;
            if (header.getComponentOrientation().isLeftToRight()) {
                columnIndex = (p.x < midPoint) ? column - 1 : column;
            } else {
                columnIndex = (p.x < midPoint) ? column : column - 1;
            }
            if (columnIndex == -1) {
                return null;
            }
            isSave = true;
            return header.getColumnModel().getColumn(columnIndex);
        }

        public void mousePressed(MouseEvent e) {
            header.setDraggedColumn(null);
            header.setResizingColumn(null);
            header.setDraggedDistance(0);

            Point p = e.getPoint();

            // First find which header cell was hit
            TableColumnModel columnModel = header.getColumnModel();
            int index = header.columnAtPoint(p);

            if (index != -1) {
                // The last 3 pixels + 3 pixels of next column are for resizing
                TableColumn resizingColumn = getResizingColumn(p, index);
                if (canResize(resizingColumn)) {
                    header.setResizingColumn(resizingColumn);
                    if (header.getComponentOrientation().isLeftToRight()) {
                        mouseXOffset = p.x - resizingColumn.getWidth();
                    } else {
                        mouseXOffset = p.x + resizingColumn.getWidth();
                    }
                } else if (header.getReorderingAllowed() && index >= getFixedFrontCol()) {
                    TableColumn hitColumn = columnModel.getColumn(index);
                    header.setDraggedColumn(hitColumn);
                    mouseXOffset = p.x;
                }
            }
        }

        private void swapCursor() {
            Cursor tmp = header.getCursor();
            header.setCursor(otherCursor);
            otherCursor = tmp;
        }

        public void mouseMoved(MouseEvent e) {
            if (panel instanceof PortfolioTablePanel) {
                if (canResize(getResizingColumn(e.getPoint()))) {
                    header.setCursor(otherCursor);
                } else if ((header.columnAtPoint(e.getPoint()) == 0) || (header.columnAtPoint(e.getPoint()) == 1)) {
                    header.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
                } else {
                    header.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                }
            } else if (panel instanceof TablePanel || panel instanceof com.etnet.ui.monitorlist.multi.TablePanel) {
                if (canResize(getResizingColumn(e.getPoint()))) {
                    header.setCursor(otherCursor);
                } else if (header.columnAtPoint(e.getPoint()) == 0) {
                    header.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
                } else {
                    header.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                }
            } else if (canResize(getResizingColumn(e.getPoint())) != (header.getCursor() == resizeCursor)) {
                swapCursor();
            }
        }

        public void mouseDragged(MouseEvent e) {
            int mouseX = e.getX();

            TableColumn resizingColumn = header.getResizingColumn();
            TableColumn draggedColumn = header.getDraggedColumn();

            boolean headerLeftToRight = header.getComponentOrientation().isLeftToRight();

            if (resizingColumn != null) {
                int oldWidth = resizingColumn.getWidth();
                int newWidth;
                if (headerLeftToRight) {
                    newWidth = mouseX - mouseXOffset;
                } else {
                    newWidth = mouseXOffset - mouseX;
                }
                resizingColumn.setWidth(newWidth);
                saveColumnWidthForTablePanel();
                Container container;
                if ((header.getParent() == null) || ((container = header.getParent().getParent()) == null)
                        || !(container instanceof JScrollPane)) {
                    return;
                }

                if (!container.getComponentOrientation().isLeftToRight() && !headerLeftToRight) {
                    JTable table = header.getTable();
                    if (table != null) {
                        JViewport viewport = ((JScrollPane) container).getViewport();
                        int viewportWidth = viewport.getWidth();
                        int diff = newWidth - oldWidth;
                        int newHeaderWidth = table.getWidth() + diff;

                        /* Resize a table */
                        Dimension tableSize = table.getSize();
                        tableSize.width += diff;
                        table.setSize(tableSize);

                        /*
                         * If this table is in AUTO_RESIZE_OFF mode and has a horizontal scrollbar, we need to update a
                         * view's position.
                         */
                        if ((newHeaderWidth >= viewportWidth) && (table.getAutoResizeMode() == JTable.AUTO_RESIZE_OFF)) {
                            Point p = viewport.getViewPosition();
                            p.x = Math.max(0, Math.min(newHeaderWidth - viewportWidth, p.x + diff));
                            viewport.setViewPosition(p);

                            /* Update the original X offset value. */
                            mouseXOffset += diff;
                        }
                    }
                }
            } else if (draggedColumn != null) {
                TableColumnModel cm = header.getColumnModel();
                int draggedDistance = mouseX - mouseXOffset;
                int direction = (draggedDistance < 0) ? -1 : 1;
                int columnIndex = viewIndexForColumn(draggedColumn);
                int newColumnIndex = columnIndex + (headerLeftToRight ? direction : -direction);
                if (columnIndex >= getFixedFrontCol() && newColumnIndex >= getFixedFrontCol()) {
                    if (0 <= newColumnIndex && newColumnIndex < cm.getColumnCount()) {
                        int width = cm.getColumn(newColumnIndex).getWidth();
                        if (Math.abs(draggedDistance) > (width / 2)) {
                            mouseXOffset = mouseXOffset + direction * width;
                            header.setDraggedDistance(draggedDistance - direction * width);
                            cm.moveColumn(columnIndex, newColumnIndex);
                            return;
                        }
                    }
                }
                setDraggedDistance(draggedDistance, columnIndex);
                saveColumnWidthForTablePanel();
            }
            isSave = true;
        }

        private void saveColumnWidthForTablePanel() {
            if (panel instanceof PortfolioTablePanel) {
                PortfolioTablePanel tempPanel = (PortfolioTablePanel) panel;
                tempPanel.reCalWidth();
            } else if (panel instanceof TablePanel) {
                TablePanel tempPanel = (TablePanel) panel;
                tempPanel.reCalWidth();
            } else if (panel instanceof com.etnet.ui.monitorlist.multi.TablePanel) {
            	com.etnet.ui.monitorlist.multi.TablePanel tempPanel = (com.etnet.ui.monitorlist.multi.TablePanel) panel;
                tempPanel.reCalWidth();
            }
        }

        public void mouseReleased(MouseEvent e) {
            Point p = e.getPoint();
            TableColumnModel columnModel = header.getColumnModel();
            int index = header.columnAtPoint(p);
            if (index != -1) {
                TableColumn hitColumn = columnModel.getColumn(index);
                header.setDraggedColumn(hitColumn);
            }
            setDraggedDistance(0, viewIndexForColumn(header.getDraggedColumn()));

            if (isSave) {
                if (panel instanceof TablePanel) {
                    ((TablePanel) panel).saveColList();
                } else if (panel instanceof com.etnet.ui.miq.medwarrcbbc.monitorlist.TablePanel) {
                    ((com.etnet.ui.miq.medwarrcbbc.monitorlist.TablePanel) panel).saveColList();
                } else if (panel instanceof com.etnet.ui.monitorlist.multi.TablePanel) {
                    ((com.etnet.ui.monitorlist.multi.TablePanel) panel).saveColList();
                }
                isSave = false;
            }
            header.setResizingColumn(null);
            header.setDraggedColumn(null);
        }

        public void mouseEntered(MouseEvent e) {
        }

        public void mouseExited(MouseEvent e) {
        }

        //
        // Protected & Private Methods
        //

        private void setDraggedDistance(int draggedDistance, int column) {
            header.setDraggedDistance(draggedDistance);
            if (column != -1) {
                header.getColumnModel().moveColumn(column, column);
            }
        }
    }

    //
    // Factory methods for the Listeners
    //

    public FixedColTableHeaderUI(JPanel tablePanel) {
        super();
        this.panel = tablePanel;
    }

    /**
     * Creates the mouse listener for the JTableHeader.
     */
    protected MouseInputListener createMouseInputListener() {
        return new MouseInputHandler();
    }

    private int viewIndexForColumn(TableColumn aColumn) {
        TableColumnModel cm = header.getColumnModel();
        for (int column = 0; column < cm.getColumnCount(); column++) {
            if (cm.getColumn(column) == aColumn) {
                return column;
            }
        }
        return -1;
    }

    public int getFixedFrontCol() {
        return fixedFrontCol;
    }

    public void setFixedFrontCol(int fixedFrontCol) {
        this.fixedFrontCol = fixedFrontCol;
    }

}