package com.etnet.ui.miq.medportfolio.dualquote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.JCheckBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

import com.etnet.client.IQController;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.portfoliostruct.PortStockInfo;
import com.etnet.storage.struct.portfoliostruct.Portfolio;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.ChartPanel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.ResizeTable;
import com.etnet.ui.miq.dualquote.MiqDQScreen;
import com.etnet.ui.miq.medportfolio.defaultscreen.MedPortfolioTableHeaderRenderer;
import com.etnet.ui.miq.medportfolio.defaultscreen.MedPortfolioTableModel;
import com.etnet.ui.miq.medportfolio.defaultscreen.MedPortfolioTableRenderer;
import com.etnet.ui.portfolio.defaultscreen.bean.PortfolioDataAccess;
import com.etnet.ui.portfolio.defaultscreen.bean.StockInfo;
import com.etnet.ui.portfolio.defaultscreen.test.TestStruct;
import com.etnet.ui.portfolio.summary.bean.PortfolioInfo;
import com.etnet.ui.translog.Util;

public class MiqPortfolioTablePanel4DQ extends ChartPanel {
    MiqPortfolioPanel4DQ outterPanel;

    public MiqPortfolioTablePanel4DQ(MiqPortfolioPanel4DQ outterPanel) {
        this.outterPanel = outterPanel;
        model = new MedPortfolioTableModel(outterPanel);
        this.setDataAccess(new PortfolioDataAccess());
        createGUI();
        setText();
        setColor();
        setFont();
    }

    PortfolioDataAccess dataAccess;

    JPanel bottomPanel = new JPanel();
    ResizeTable table = new ResizeTable();
    IQScrollPane scrollPane = new IQScrollPane();
    IQLabel totalCostTextLabel = new IQLabel();
    IQLabel totalCostLabel = new IQLabel();
    IQLabel totalMarketValueTextLabel = new IQLabel();
    IQLabel totalMarketValueLabel = new IQLabel();
    IQLabel profitLossTextLabel = new IQLabel();
    IQLabel profitLossLabel = new IQLabel();
    IQLabel profitossPercentTextLabel = new IQLabel();
    IQLabel profitossPercentLabel = new IQLabel();
    double[] tblColWidth = { 1, 0.95, 1, 1.35, 1.6, 1.8 };

    MedPortfolioTableHeaderRenderer headerRenderer = new MedPortfolioTableHeaderRenderer();
    MedPortfolioTableRenderer renderer = new MedPortfolioTableRenderer();
    MedPortfolioTableModel model;// = new MedPortfolioTableModel(outterPanel);
    DefaultCellEditor editor;
    IQLabel label = new IQLabel();

    public void createGUI() {
        double height = 300 / 2;
        double width = 600;
        // double[][] size = { { TableLayout.FILL }, { TableLayout.FILL, 15 / height} };
        double[][] size = { { TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(scrollPane, "0,0");
        // this.add(bottomPanel, "0,1");

        scrollPane.getViewport().add(table);
        label.setOpaque(true);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, label);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setMaximum(50);

        table.setModel(model);
        table.setDefaultRenderer(Object.class, renderer);
        table.setRowHeight(15);
        table.setBaseHeaderHeight(20);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setRowSelectionAllowed(true);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader th = table.getTableHeader();
        th.setResizingAllowed(true);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(headerRenderer);
        th.addMouseListener(new SortColumnListener(table));
        th.addMouseMotionListener(new MouseMotionAdapter() {

            @Override
            public void mouseDragged(MouseEvent e) {
                reCalWidth();
            }
        });

        JCheckBox checkBox = new JCheckBox();
        editor = new DefaultCellEditor(checkBox);
        checkBox.setHorizontalAlignment(SwingConstants.CENTER);
        regEditor();

        setTableColumnWidth();
        table.requestFocusInWindow();
        table.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (dataAccess.getDataMode() == PortfolioDataAccess.NEW_ORDER_MODE) {
                    if (e.getKeyCode() == 38) {
                        doUpAction();
                    } else if (e.getKeyCode() == 40) {
                        doDownAction();
                    } else if (e.getKeyCode() == 10) {
                        confirmChangeOrder();
                    }
                } else {
                    if (e.getKeyCode() == 127) {
                        model.fireTableDataChanged();
                        outterPanel.deleteStock();
                    }
                }
            }
        });

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (dataAccess.getDataMode() == PortfolioDataAccess.NEW_ORDER_MODE) {
                    JTable sortTable = (JTable) e.getSource();
                    int row = sortTable.getSelectedRow();
                    Point p = new Point(e.getX(), e.getY());
                    int columnIndex = sortTable.columnAtPoint(p);
                    if (row >= 0 && row < dataAccess.getRowCount()) {
                        int oldRow = dataAccess.setSelectedRow(row);
                        if (row != -1) {
                            model.fireTableRowsUpdated(row, row);
                        }
                        if (oldRow != -1) {
                            model.fireTableRowsUpdated(oldRow, oldRow);
                        }
                    }
                    mouseDownFlag = false;
                    if (row >= 0 && columnIndex == 0 && columnIndex < dataAccess.getRowCount()) {
                        TableColumn column = sortTable.getColumn(sortTable.getColumnName(columnIndex));
                        int selectedColumnWidth = column.getWidth();
                        double ratio = p.getX() / selectedColumnWidth;
                        int imageIndex = renderer.getClickedImage(ratio);
                        if (imageIndex == 0) {
                            doUpAction();
                        } else if (imageIndex == 1) {
                            doDownAction();
                        }
                    }
                } else {
                    if (e.getClickCount() > 1) {
                        JTable sortTable = (JTable) e.getSource();
                        int row = sortTable.getSelectedRow();
                        Point p = new Point(e.getX(), e.getY());
                        int columnIndex = sortTable.columnAtPoint(p);
                        if (row >= 0 && row < dataAccess.getRowCount()) {
                            StockInfo info = dataAccess.getData(row);
                            if (info != null) {
                                if (columnIndex > 0) {
                                    String key = info.getWebLinkKey();
                                    if (key == null || info.TO_QUOTE.equals(key)) {
                                        MiqDQScreen.getInstance().getFixScreen().changeSecCode(info.getCode());
                                    } else if ((dataAccess.getColumnRealName(table
                                            .convertColumnIndexToModel(columnIndex)) != null)
                                            && !(dataAccess.getColumnRealName(table
                                                    .convertColumnIndexToModel(columnIndex)).equals("eventReminder"))) {
                                        MiqDQScreen.getInstance().getFixScreen().changeSecCode(info.getCode());
                                    }
                                }
                            }
                        }
                    } else {
                        JTable sortTable = (JTable) e.getSource();
                        int row = sortTable.getSelectedRow();
                        Point p = new Point(e.getX(), e.getY());
                        int columnIndex = sortTable.columnAtPoint(p);
                        if (row < dataAccess.getRowCount() && columnIndex > 0) {
                            int oldSelectedRow = dataAccess.getSelectedRow();
                            if (oldSelectedRow == row) {
                                dataAccess.setSelectedRow(-1);
                            } else {
                                dataAccess.setSelectedRow(row);
                            }
                            if (oldSelectedRow != -1)
                                model.fireTableRowsUpdated(oldSelectedRow, oldSelectedRow);
                            if (row != -1)
                                model.fireTableRowsUpdated(row, row);
                        }
                        if ((dataAccess != null)
                                && (dataAccess.getColumnRealName(table.convertColumnIndexToModel(columnIndex)) != null)
                                && (dataAccess.getColumnRealName(table.convertColumnIndexToModel(columnIndex))
                                        .equals("eventReminder"))) {
                            if (row != -1) {
                                StockInfo info = dataAccess.getData(row);
                                if (info != null) {
                                    String key = info.getWebLinkKey();
                                    if (key == null) {
                                        return;
                                    } else if (key.equals(info.TO_QUOTE)) {
                                        MiqDQScreen.getInstance().getFixScreen().changeSecCode(info.getCode());
                                    } else {
                                        String[] params = { info.getCode() };
                                        IQController.openWebLink(key, params);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        });

        table.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                if (dataAccess.getDataMode() == PortfolioDataAccess.NEW_ORDER_MODE) {
                    Point p = e.getPoint();
                    int newDragRowIndex = table.rowAtPoint(p);
                    if (dragRowIndex != -2) {
                        if (newDragRowIndex > -1 && newDragRowIndex < dataAccess.getRowCount()) {
                            if (dragRowIndex != newDragRowIndex && newDragRowIndex != -1 && dragRowIndex != -1) {
                                int oldSelectRow = dataAccess.getSelectedRow();

                                if (!mouseDownFlag) {
                                } else {
                                    if (newDragRowIndex - dragRowIndex < 2)
                                        dataAccess.swapStock(newDragRowIndex, dragRowIndex);
                                }
                                dataAccess.setSelectedRow(newDragRowIndex);
                                model.fireTableRowsUpdated(newDragRowIndex, newDragRowIndex);
                                model.fireTableRowsUpdated(dragRowIndex, dragRowIndex);
                                if (oldSelectRow != dragRowIndex)
                                    model.fireTableRowsUpdated(oldSelectRow, oldSelectRow);
                                dragRowIndex = newDragRowIndex;
                            }
                        }
                    } else {
                        dragRowIndex = newDragRowIndex;
                    }
                    mouseDownFlag = true;
                }
            }

            public void mouseMoved(MouseEvent e) {
                if (mouseDownFlag) {
                    mouseDownFlag = false;
                }
            }

        });

        {
            double[][] size1 = {
                    { 75 / width, 53 / width, 40 / width, 60 / width, 65 / width, 53 / width, 100 / width, 100 / width,
                            67 / width }, { TableLayout.FILL } };
            bottomPanel.setLayout(new TableLayout(size1));

            bottomPanel.add(totalCostTextLabel, "0,0");
            bottomPanel.add(totalCostLabel, "1,0");
            bottomPanel.add(totalMarketValueTextLabel, "2,0");
            bottomPanel.add(totalMarketValueLabel, "3,0");
            bottomPanel.add(profitLossTextLabel, "4,0");
            bottomPanel.add(profitLossLabel, "5,0");
            bottomPanel.add(profitossPercentTextLabel, "6,0");
            bottomPanel.add(profitossPercentLabel, "7,0");

            totalCostTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
            totalCostLabel.setHorizontalAlignment(SwingConstants.LEFT);
            totalMarketValueTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
            totalMarketValueLabel.setHorizontalAlignment(SwingConstants.LEFT);
            profitLossTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
            profitLossLabel.setHorizontalAlignment(SwingConstants.LEFT);
            profitossPercentTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
            profitossPercentLabel.setHorizontalAlignment(SwingConstants.LEFT);

            totalCostLabel.setPreString("  ");
            totalMarketValueLabel.setPreString("  ");
            profitLossLabel.setPreString("  ");
            profitossPercentLabel.setPreString("  ");
        }
    }

    public void reCalWidth() {
        double ratio = table.getRatio();
        int[] columnWidths = Util.getColumnWidth(table);
        int[] newColumnWidths = new int[columnWidths.length];

        for (int i = 0; i < columnWidths.length; i++) {
            newColumnWidths[i] = (int) Math.ceil((columnWidths[i] / ratio));
        }

        table.setBaseColWidth(newColumnWidths);
    }

    int dragRowIndex = -2;
    boolean mouseDownFlag = false;

    public void regEditor() {
        TableColumn tableColumn = table.getColumnModel().getColumn(0);
        tableColumn.setCellEditor(editor);
    }

    public void removeEditor() {
        TableColumn tableColumn = table.getColumnModel().getColumn(0);
        tableColumn.setCellEditor(null);
    }

    private void doDownAction() {
        int row = dataAccess.getSelectedRow();
        if (row + 1 < dataAccess.getCodeList().size() && row < dataAccess.getRowCount()) {
            dataAccess.swapStock(row, row + 1);
            dataAccess.setSelectedRow(row + 1);
            model.fireTableRowsUpdated(row, row);
            model.fireTableRowsUpdated(row + 1, row + 1);
        }
    }

    private void doUpAction() {
        int row = dataAccess.getSelectedRow();
        if (row - 1 >= 0 && row < dataAccess.getRowCount()) {
            dataAccess.swapStock(row, row - 1);
            dataAccess.setSelectedRow(row - 1);
            model.fireTableRowsUpdated(row, row);
            model.fireTableRowsUpdated(row - 1, row - 1);
        }
    }

    public static void main(String[] args) {
        Util.testPanel(new MiqPortfolioTablePanel4DQ(null), 890, 555);
    }

    private void setTableColumnWidth() {
        if (dataAccess != null) {
            int[] baseWidths = table.getBaseColWidth();
            if (baseWidths == null || baseWidths.length < dataAccess.getMedColumnsWidth().length) {
                baseWidths = dataAccess.getMedColumnsWidth();
            }
            setColumnWith(baseWidths);
        }
    }

    private void setColumnWith(int[] baseWidths) {
        int[] newWidths = baseWidths.clone();
        int[] tempBase = baseWidths.clone();
        for (int i = 0; i < newWidths.length; i++) {
            newWidths[i] = (int) Math.rint(newWidths[i] * this.getXratio());
        }
        int[] originalWidths = dataAccess.getMedColumnsWidth();
        newWidths[0] = (int) Math.rint(originalWidths[0] * this.getXratio() * tblColWidth[2]);
        tempBase[0] = (int) Math.rint(originalWidths[0] * tblColWidth[2]);
        table.setBaseColWidth(tempBase);
        Util.setColumnWidth(table, newWidths);
    }

    private void setTableNotDraggedBaseWidth() {
        if (dataAccess != null) {
            int[] baseWidths = dataAccess.getMedColumnsWidth();
            setColumnWith(baseWidths);
        }
    }

    // public void setXratio(double xratio) {
    // super.setXratio(xratio);
    // setTableColumnWidth();
    // }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                setTableColumnWidth();
                // System.err.println("scroll bar to 1");
                scrollPane.getVerticalScrollBar().setValue(1);
                scrollPane.getHorizontalScrollBar().setValue(1);
                // screen.changePortfolio();
                // dataAccess.requestData(screen);
            } else {
                dataAccess.closeDataRequest(outterPanel);

                scrollPane.getVerticalScrollBar().setValue(1);
                scrollPane.getHorizontalScrollBar().setValue(1);
            }
        }
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        if (obj != null) {
            if (obj instanceof TestStruct) {
                TestStruct struct = (TestStruct) obj;
                List<String> codeList = struct.getCodeList();
                dataAccess.closeDataRequest(outterPanel);
                dataAccess.setCodeList(codeList);
                dataAccess.requestData(outterPanel);
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        model.fireTableDataChanged();
                    }
                });
            } else if (obj instanceof QuoteQueue) {
                dataAccess.updateData((QuoteQueue) obj);
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        model.fireTableDataChanged();
                        setBottomSummary();
                        table.getTableHeader().repaint();
                    }
                });
            }
        }
    }

    public void setBottomSummary() {
        PortfolioInfo info = dataAccess.getPortfolioInfo();
        totalCostLabel.setText(Util.bigNumVolumeFormat(Util.toLong(info.getTotalCost())));
        totalMarketValueLabel.setText(Util.bigNumVolumeFormat(Util.toLong(info.getTotalMarketValue())));
        profitLossLabel.setText(Util.plusBigNumVolumeFormat(Util.toLong(info.getProfitLoss())));
        profitossPercentLabel.setText(Util.percentFormat((Double) info.getPerProfitLoss(), 2, true, true));
    }

    public void clear() {
        totalCostLabel.setText(null);
        totalMarketValueLabel.setText(null);
        profitLossLabel.setText(null);
        profitossPercentLabel.setText(null);
    }

    public void update(List<PortStockInfo> list) {
        dataAccess.setStockList(list);
        dataAccess.requestData(outterPanel);
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                model.fireTableDataChanged();
            }
        });
    }

    int oldPortfolioCode = -1;

    public void changePortfolio(final int portfolioCode, final boolean isChangeComboBox) {
        if (isChangeComboBox) {
            System.out.println();
        }
        Thread t = new Thread(new Runnable() {
            public void run() {
                dataAccess.closeDataRequest(outterPanel);
                dataAccess.clearData();
                Map<Integer, Portfolio> map = outterPanel.getCommandController().getPortForlios(portfolioCode);
                Portfolio portfolioInfo = map.get(portfolioCode);
                List<Integer> columnList = new ArrayList<Integer>();
                if (portfolioInfo != null && portfolioInfo.getPortFields() != null) {
                    List<String> list = portfolioInfo.getPortFields();
                    for (int i = 0; i < list.size(); i++) {
                        String columnField = list.get(i);
                        if (columnField != null && !columnField.trim().equals(""))
                            columnList.add(Integer.parseInt(columnField));
                    }
                }

                // System.out.println("columnList:" + columnList);
                dataAccess.setColumnList(columnList);
                if (isChangeComboBox) {
                    setTableNotDraggedBaseWidth();
                }
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        // int[] columnWidths = Util.getColumnWidth(table);
                        model.fireTableRowsUpdated(-1, -1);
                        regEditor();
                    }
                });
                oldPortfolioCode = portfolioCode;
                dataAccess.requestPortfolio(portfolioCode, outterPanel);
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        setTableColumnWidth();
                        model.fireTableDataChanged();
                        clear();
                    }
                });
            }
        });
        t.start();
    }

    public void confirmChangeOrder() {
        if (dataAccess.getRowCount() > 0) {
            // int option = Util.showYesNoOptionDialog(PortfolioTablePanel.this, confirmChange, confirmTitle,
            // JOptionPane.YES_NO_OPTION);
            int option = Util.showYesNoOptionDialog(MiqPortfolioTablePanel4DQ.this, confirmChange);
            if (option == JOptionPane.YES_OPTION) {
                changeStockOrder(outterPanel.getTopPanel().getPortfolioCode());
                changeMode(PortfolioDataAccess.DB_ORDER_MODE);
            }
        } else {
            changeMode(PortfolioDataAccess.DB_ORDER_MODE);
        }
    }

    class SortColumnListener extends MouseAdapter {
        protected JTable m_table;

        public SortColumnListener(JTable table) {
            m_table = table;
        }

        public void mouseClicked(MouseEvent e) {
            TableColumnModel colModel = m_table.getColumnModel();
            final int columnModelIndex = colModel.getColumnIndexAtX(e.getX());
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    doMouseClick(columnModelIndex);
                }
            });
            m_table.getTableHeader().repaint();
        }
    }

    private void doMouseClick(int columnIndex) {
        table.requestFocusInWindow();
        if (dataAccess.getColumnRealName(columnIndex).equals("eventReminder")) {
            return;
        }
        if (columnIndex == 0) {
            if (dataAccess.getDataMode() != PortfolioDataAccess.NEW_ORDER_MODE) {
                if (dataAccess.isAllSelected())
                    dataAccess.setAllSelected(false);
                else
                    dataAccess.setAllSelected(true);
                for (int i = 0; i < dataAccess.getCodeList().size(); i++) {
                    model.setValueAt(dataAccess.isAllSelected(), i, 0);
                }
            } else {
                confirmChangeOrder();
            }
            // else {
            // changeMode(PortfolioDataAccess.UNORDERMODE);
            // }
        } else if (dataAccess.getDataMode() != PortfolioDataAccess.NEW_ORDER_MODE) {
            String oldOrder = dataAccess.getOrder();
            String newOrder = dataAccess.getShowFieldId_Ex(columnIndex);

            if (newOrder != null) {
                dataAccess.setDataMode(PortfolioDataAccess.SHOW_ORDER_MODE);
                if (newOrder == oldOrder) {
                    dataAccess.setAsc(!dataAccess.isAsc());
                } else {
                    dataAccess.setOrder(newOrder);
                    dataAccess.setAsc(true);
                }
                dataAccess.setOrderColumn(columnIndex);
                dataAccess.reOrder();
            } else {
                dataAccess.setOrderColumn(-1);
            }
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    int[] columnWidths = Util.getColumnWidth(table);
                    model.fireTableRowsUpdated(-1, -1);
                    // setTableColumnWidth();
                    Util.setColumnWidth(table, columnWidths);
                    model.fireTableDataChanged();
                    // outterPanel.getTopPanel().resetOrderLabel();.
                    outterPanel.getTopPanel().resetOrderLabel();
                    regEditor();
                }
            });
        }
    }

    public PortfolioDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(PortfolioDataAccess dataAccess) {
        this.dataAccess = dataAccess;
        model.setDataAccess(dataAccess);
        renderer.setDataAccess(dataAccess);
        headerRenderer.setDataAccess(dataAccess);
    }

    public void changeMode() {
        if (dataAccess.getDataMode() == PortfolioDataAccess.DB_ORDER_MODE) {
            changeMode(PortfolioDataAccess.NEW_ORDER_MODE);
        } else {
            changeMode(PortfolioDataAccess.DB_ORDER_MODE);
        }
    }

    public void changeMode(int newMode) {
        if (dataAccess != null) {
            dataAccess.setDataMode(newMode);
            // int[] columnWidths = Util.getColumnWidth(table);
            model.fireTableCellUpdated(-1, 0);
            // Util.setColumnWidth(table, columnWidths);
            setTableColumnWidth();
            if (newMode == PortfolioDataAccess.NEW_ORDER_MODE) {
                removeEditor();
                outterPanel.getTopPanel().setAddable(false);
            } else {
                regEditor();
                outterPanel.getTopPanel().setAddable(true);
            }
            model.fireTableDataChanged();
        }
    }

    String secCodeStr;
    String existStr;
    String confirmAddStr;
    String confirmTitle;
    String addSucStr;
    String addFailStr;
    String maxNumStr;
    String changeOrderStr;
    String changeFailStr;
    String delSucStr;
    String delFailStr;
    String insertValidCode;

    public void addStock(String stockCode, int portfolioCode) {
        if (Util.validateCode(stockCode)) {
            stockCode = Util.codeTrim(stockCode);
            if (StaticDataController.isValidSecCode(stockCode) && !isAhareCode(stockCode)) {
                if (dataAccess.getCodeList().contains(stockCode)) {
                    if (ResManager.getLanguage() == ResManager.ENG) {
                        Util.showMessageDialog(this, secCodeStr + stockCode + " " + existStr);
                    } else {
                        Util.showMessageDialog(this, secCodeStr + stockCode + existStr);
                    }
                    return;
                }
                if (dataAccess.getCodeList().size() >= dataAccess.MAXNUM) {
                    Util.showMessageDialog(this, maxNumStr);
                    return;
                }
                // int option = JOptionPane
                // .showConfirmDialog(this, confirmAddStr, confirmTitle, JOptionPane.YES_NO_OPTION);
                // if (option == JOptionPane.YES_OPTION) {
                PortStockInfo info = new PortStockInfo();
                info.setStock(stockCode);
                info.setPost(portfolioCode);
                boolean actionSuccessed = outterPanel.getCommandController().addStocks(info);
                model.fireTableDataChanged();
                if (actionSuccessed) {
                    dataAccess.addStock(info, outterPanel);
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            // model.fireTableDataChanged();
                            if (dataAccess.getDataMode() == PortfolioDataAccess.DB_ORDER_MODE) {
                                JScrollBar bar = scrollPane.getVerticalScrollBar();

                                // dataAccess.getRowCount();
                                bar.setValue(bar.getMaximum());
                                // System.err.println("size=" + dataAccess.getCodeList().size());
                                // System.err.println("maxsize=" + bar.getMaximum());
                                // System.err.println("minsize=" + bar.getMinimum());

                                // if (dataAccess.getCodeList().size() < 8) {
                                // bar.setValue(1);
                                // } else {
                                // // scrollPane.gettdummyRow
                                // // table.setd
                                // // bar.setValue(bar.getMaximum());
                                // // bar.getCursor();
                                // bar.setValue(dataAccess.getCodeList().size() * 15 - 15 * 6);
                                // // System.err.println("getCursor=" + bar.getl);
                                // }

                                // bar.setValue( dataAccess.getRowCount()*15);
                            }
                        }
                    });
                } else {
                    Util.showMessageDialog(this, addFailStr);
                }
                // }
                return;
            }
        }
        Util.showMessageDialog(this, insertValidCode);
    }

    String confirmChange;

    public void changeStockOrder(final int portfolioCode) {
        Thread t = new Thread(new Runnable() {
            public void run() {
                boolean actionSuccessed = dataAccess.changeStockOrder(outterPanel, portfolioCode);
                if (actionSuccessed) {
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            model.fireTableDataChanged();
                        }
                    });
                    // Util.showMessageDialog(PortfolioTablePanel.this, changeOrderStr);
                } else {
                    Util.showMessageDialog(MiqPortfolioTablePanel4DQ.this, changeFailStr);
                }
            }
        });
        t.start();
    }

    public void deleteStock(int portfolioCode) {
        if (dataAccess.getDataMode() != PortfolioDataAccess.NEW_ORDER_MODE) {
            int checkFlag = dataAccess.removeStockCheck(portfolioCode, outterPanel);
            if (checkFlag == 1) {
                Util.showMessageDialog(this, noSelectedSec);
                return;
            }
            // if (dataAccess.getDataMode() != PortfolioDataAccess.NEWORDERMODE) {
            int option = Util.showYesNoOptionDialog(this, confirmDeleteStr);
            if (option != JOptionPane.YES_OPTION)
                return;
            boolean actionSuccessed = dataAccess.removeStock(portfolioCode, outterPanel);
            if (actionSuccessed) {
                dataAccess.setAllSelected(false);
                dataAccess.caculate();
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        // int[] columnWidths = Util.getColumnWidth(table);
                        model.fireTableCellUpdated(-1, 0);
                        // Util.setColumnWidth(table, columnWidths);
                        setTableColumnWidth();
                        model.fireTableDataChanged();
                        regEditor();
                        setBottomSummary();
                    }
                });
                // Util.showMessageDialog(PortfolioTablePanel.this, delSucStr);
            } else {
                Util.showMessageDialog(MiqPortfolioTablePanel4DQ.this, delFailStr);
            }
            // }
        }
    }

    public void moveStocks(int portfolioCode, int newPortfolioCode) {
        if (dataAccess.getDataMode() != PortfolioDataAccess.NEW_ORDER_MODE) {
            int checkFlag = dataAccess.moveStocksCheck(portfolioCode, newPortfolioCode, outterPanel);
            if (checkFlag == 0) {
                String showStr = confirmMoveStr + " "
                        + outterPanel.getTopPanel().getPortfolioNameList().get(newPortfolioCode - 1) + "?";
                int option = Util.showYesNoOptionDialog(this, showStr);
                if (option == JOptionPane.YES_OPTION) {
                    moveStocks(portfolioCode, newPortfolioCode, outterPanel);
                } else
                    return;
            } else if (checkFlag == 1) {
                String showStr = secExistsStr + " "
                        + outterPanel.getTopPanel().getPortfolioNameList().get(newPortfolioCode - 1)
                        + secExistsReplaceStr;
                int option = Util.showYesNoOptionDialog(this, showStr);
                if (option == JOptionPane.YES_OPTION) {
                    moveStocks(portfolioCode, newPortfolioCode, outterPanel);
                } else
                    return;
            } else if (checkFlag == 2) {
                Util.showMessageDialog(this, noSelectedSec);
            } else if (checkFlag == 3) {
                Util.showMessageDialog(this, maxNumStr);
            }
        }
    }

    String confirmDeleteStr;
    String noSelectedSec;
    String confirmMoveStr;
    String secExistsStr;
    String secExistsReplaceStr;
    String moveSucStr;
    String moveFailStr;

    // public void moveStocks(int portfolioCode, int newPortfolioCode, MedPortfolioPanel screen) {
    // boolean actionSuccessed = dataAccess.moveStocks(portfolioCode, newPortfolioCode, screen);
    // if (actionSuccessed) {
    // dataAccess.setAllSelected(false);
    // dataAccess.caculate();
    // // int[] columnWidths = Util.getColumnWidth(table);
    // model.fireTableCellUpdated(-1, 0);
    // // Util.setColumnWidth(table, columnWidths);
    // setTableColumnWidth();
    // regEditor();
    // SwingUtilities.invokeLater(new Runnable() {
    // public void run() {
    // model.fireTableDataChanged();
    // setBottomSummary();
    // }
    // });
    // } else
    // Util.showMessageDialog(this, moveFailStr);
    // }

    public void moveStocks(int portfolioCode, int newPortfolioCode, MiqPortfolioPanel4DQ screen) {
        boolean actionSuccessed = dataAccess.moveStocks(portfolioCode, newPortfolioCode, screen);
        if (actionSuccessed) {
            dataAccess.setAllSelected(false);
            dataAccess.caculate();
            // int[] columnWidths = Util.getColumnWidth(table);
            table.getTableHeader().repaint();
            // Util.setColumnWidth(table, columnWidths);
            setTableColumnWidth();
            regEditor();
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    model.fireTableDataChanged();
                    setBottomSummary();
                }
            });
        } else
            Util.showMessageDialog(this, moveFailStr);
    }

    public void setColor() {
        Color bottomPanelColor = ResManager.getColor("PortfolioBottomColor");
        Color foregroundColor = ResManager.getColor("PortfolioScreen.TextOnBottomFgColor");

        Color bgColor = ResManager.getColor("Row_BG2");

        label.setBackground(ResManager.getColor("Colume_Title_BG"));
        scrollPane.getViewport().setBackground(bgColor);
        table.getTableHeader().setBackground(bgColor);

        totalCostTextLabel.setForeground(foregroundColor);
        totalCostLabel.setForeground(foregroundColor);
        totalMarketValueTextLabel.setForeground(foregroundColor);
        totalMarketValueLabel.setForeground(foregroundColor);
        profitLossTextLabel.setForeground(foregroundColor);
        profitLossLabel.setForeground(foregroundColor);
        profitossPercentTextLabel.setForeground(foregroundColor);
        profitossPercentLabel.setForeground(foregroundColor);

        bottomPanel.setBackground(bottomPanelColor);
        renderer.setColor();
        headerRenderer.setColor();
    }

    public void setFont() {
        Font textFont = ResManager.getFont("MiqPortfolioScreen.BottomPanel.TextFont");
        Font totalNumberFont = ResManager.getFont("MiqPortfolioScreen.BottomPanel.TotalNumberFont");
        totalCostTextLabel.setBaseFont(textFont);
        totalCostLabel.setBaseFont(totalNumberFont);
        totalMarketValueTextLabel.setBaseFont(textFont);
        totalMarketValueLabel.setBaseFont(totalNumberFont);
        profitLossTextLabel.setBaseFont(textFont);
        profitLossLabel.setBaseFont(totalNumberFont);
        profitossPercentTextLabel.setBaseFont(textFont);
        profitossPercentLabel.setBaseFont(totalNumberFont);
        renderer.setFont();
        headerRenderer.setFont();

        // by stephen
        // model.fireTableStructureChanged();
        // table.revalidate();
        // table.repaint();
    }

    public void setText() {
        secCodeStr = ResManager.getText("PortfolioScreen.secCode");
        existStr = ResManager.getText("PortfolioScreen.exist");
        confirmAddStr = ResManager.getText("PortfolioScreen.confirmAdd");
        confirmTitle = ResManager.getText("PortfolioScreen.confirmTitle");
        addSucStr = ResManager.getText("PortfolioScreen.addSuc");
        addFailStr = ResManager.getText("PortfolioScreen.addFail");
        maxNumStr = ResManager.getText("PortfolioScreen.maxNum");
        changeOrderStr = ResManager.getText("PortfolioScreen.changeOrder");

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                // outterPanel.getTopPanel().resetOrderLabel();
            }
        });

        changeFailStr = ResManager.getText("PortfolioScreen.changeFail");
        delSucStr = ResManager.getText("PortfolioScreen.delSuc");
        delFailStr = ResManager.getText("PortfolioScreen.delFail");
        insertValidCode = ResManager.getText("PortfolioScreen.insertValidHKCode");

        confirmDeleteStr = ResManager.getText("PortfolioScreen.confirmDelete");
        noSelectedSec = ResManager.getText("PortfolioScreen.noSelectedSec");
        confirmMoveStr = ResManager.getText("PortfolioScreen.confirmMove");
        secExistsStr = ResManager.getText("PortfolioScreen.secExists");
        secExistsReplaceStr = ResManager.getText("PortfolioScreen.secExistsReplace");
        // portfolioFullStr = ResManager.getText("PortfolioScreen.portfolioFull");
        moveSucStr = ResManager.getText("PortfolioScreen.moveSuc");
        moveFailStr = ResManager.getText("PortfolioScreen.moveFail");
        confirmChange = ResManager.getText("PortfolioScreen.confirmChange");

        totalCostTextLabel.setText(ResManager.getText("PortfolioScreen.totalCost"));
        totalMarketValueTextLabel.setText(ResManager.getText("PortfolioScreen.totalMarketValue"));
        profitLossTextLabel.setText(ResManager.getText("PortfolioScreen.profitLoss"));
        profitossPercentTextLabel.setText(ResManager.getText("PortfolioScreen.profitossPercent"));

        dataAccess.setText();
        headerRenderer.repaint();
    }

    private boolean isAhareCode(String code) {
        if (code.startsWith("6") && code.length() == 6 || code.startsWith("SH")) {
            return true;
        }
        return false;
    }

    public void fireChangeTableHeaderCheckBox() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                table.getTableHeader().repaint();
                regEditor();
            }
        });
    }

    // public void printTable() {
    // System.out.println("print table");
    //
    // String header = "Portfolio" + oldPortfolioCode + "\n  Print Time : "
    // + new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
    //
    // MessageFormat headerFormat = new MessageFormat(header);
    // MessageFormat footerFormat = new MessageFormat("ETNet");
    // PrintMode mode = getPrintMode(table.getColumnCount());
    //
    // // table.getSimpleTable();
    // Printable pable = table.getPrintable(mode, headerFormat, footerFormat);
    // PrinterJob printJob = PrinterJob.getPrinterJob();
    // PageFormat pageFormat = printJob.defaultPage();
    //
    // pageFormat.setOrientation(PageFormat.LANDSCAPE);
    // printJob.setPrintable(pable, pageFormat);
    // if (printJob.printDialog())
    // try {
    //
    // ((MedPortfolioTableModel) table.getModel()).removeDummyRow();
    // printJob.print();
    // ((MedPortfolioTableModel) table.getModel()).addDummyRow();
    // } catch (PrinterException pe) {
    // System.out.println("Error printing: " + pe);
    // }
    // }

    // private PrintMode getPrintMode(int tableColumn) {
    // // if(tableColumn < 9){
    // // return JTable.PrintMode.NORMAL;
    // // } else {
    // return JTable.PrintMode.FIT_WIDTH;
    // // }
    // }
}
