package com.etnet.ui.portfolio.multiQuotePortfolio;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Observable;
import java.util.Observer;

import javax.swing.BorderFactory;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQController;
import com.etnet.client.Parameters;
import com.etnet.commandcontroller.CommandController;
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
import com.etnet.ui.mutiquote.MutiQuoteScreen;
import com.etnet.ui.portfolio.defaultscreen.PortfolioTableHeaderRenderer;
import com.etnet.ui.portfolio.defaultscreen.PortfolioTableModel;
import com.etnet.ui.portfolio.defaultscreen.PortfolioTablePanel;
import com.etnet.ui.portfolio.defaultscreen.PortfolioTableRenderer;
import com.etnet.ui.portfolio.defaultscreen.PortfolioPanel.UpdateType;
import com.etnet.ui.portfolio.defaultscreen.bean.PortfolioDataAccess;
import com.etnet.ui.portfolio.defaultscreen.bean.StockInfo;
import com.etnet.ui.portfolio.defaultscreen.test.TestStruct;
import com.etnet.ui.translog.Util;

public class TablePanel extends ChartPanel implements Observer {
    MultiPortfolioPanel outterPanel;
    protected static final int MARGIN_WIDTH = 3;
    int oldPortfolioCode = -1;

    PortfolioDataAccess dataAccess;

    ResizeTable table = new ResizeTable();
    IQScrollPane scrollPane = new IQScrollPane();

    PortfolioTableHeaderRenderer headerRenderer = new PortfolioTableHeaderRenderer();
    PortfolioTableRenderer renderer = new PortfolioTableRenderer();
    PortfolioTableModel model;// = new PortfolioTableModel(outterPanel);

    IQLabel label = new IQLabel();
    private int[] marginWidths;

    public TablePanel(MultiPortfolioPanel outterPanel) {
        this.outterPanel = outterPanel;
        model = new PortfolioTableModel(outterPanel);
        this.setDataAccess(new PortfolioDataAccess());
        setText();
        setColor();
        setFont();
        createGUI();
    }

    public void createGUI() {

        double[][] size = { { TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(scrollPane, "0,0");

        scrollPane.getViewport().add(table);
        label.setOpaque(true);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, label);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        table.setModel(model);
        table.setDefaultRenderer(Object.class, renderer);
        table.setRowHeight(19);
        table.setBaseHeaderHeight(22);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setRowSelectionAllowed(true);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setNeedAutoResize(true);

        JTableHeader th = table.getTableHeader();
        th.setResizingAllowed(true);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(headerRenderer);
        th.addMouseListener(new SortColumnListener(table));

        // JCheckBox checkBox = new JCheckBox();
        // editor = new DefaultCellEditor(checkBox);
        // checkBox.setHorizontalAlignment(SwingConstants.CENTER);
        // regEditor();

        setTableColumnWidth();

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                JTable sortTable = (JTable) e.getSource();
                int row = sortTable.getSelectedRow();
                Point p = new Point(e.getX(), e.getY());
                int columnIndex = sortTable.columnAtPoint(p);
                if (e.getClickCount() == 2) {
                    if (row >= 0 && row < dataAccess.getRowCount()) {
                        StockInfo info = dataAccess.getData(row);
                        if (info != null) {
                            String key = info.getWebLinkKey();
                            if (key == null || info.equals(key)) {
                                MutiQuoteScreen.getMainControlPluginScreen().changeSecCode(info.getCode());
                            } else if ((dataAccess.getColumnRealName(table.convertColumnIndexToModel(columnIndex)) != null)
                                    && !(dataAccess.getColumnRealName(table.convertColumnIndexToModel(columnIndex))
                                            .equals("eventReminder"))) {
                                MutiQuoteScreen.getMainControlPluginScreen().changeSecCode(info.getCode());
                            }
                        }
                    }
                } else if (e.getClickCount() == 1 && row >= 0) {
                    if (row < dataAccess.getRowCount()) {
                        int oldSelectedRow = dataAccess.getSelectedRow();
                        if (oldSelectedRow == row) {
                            dataAccess.setSelectedRow(-1);
                        } else {
                            dataAccess.setSelectedRow(row);
                        }
                        if (oldSelectedRow >= 0) {
                            model.fireTableRowsUpdated(oldSelectedRow, oldSelectedRow);
                            model.fireTableRowsUpdated(row, row);
                        } else {
                            model.fireTableRowsUpdated(row, row);
                        }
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
                                    MutiQuoteScreen.getMainControlPluginScreen().changeSecCode(info.getCode());
                                } else {
                                    String[] params = { info.getCode() };
                                    IQController.openWebLink(key, params);
                                }
                            }
                        }
                    }
                }
            }
        });

        th.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                reCalWidth();
            }

            public void mouseMoved(MouseEvent e) {
                JTableHeader header = (JTableHeader) e.getSource();
                Point p = new Point(e.getX(), e.getY());
                int columnIndex = header.columnAtPoint(p);
                boolean isHand = true;
                if (columnIndex == -1) {
                    header.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
                    return;
                }
                reCalWidth();
                for (int i = 0; i < marginWidths.length; i++) {
                    if (e.getX() > (marginWidths[i] - MARGIN_WIDTH) && e.getX() <= (marginWidths[i] + MARGIN_WIDTH)) {
                        isHand = false;
                        break;
                    }
                }
                if (isHand) {
                    if ((header.columnAtPoint(p) == 0) || (header.columnAtPoint(p) == 1)) {
                        header.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
                    } else {
                        header.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    }
                } else {
                    header.setCursor(Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR));
                }
            }
        });
    }

    public void reCalWidth() {
        double ratio = table.getRatio();
        int[] columnWidths = Util.getColumnWidth(table);
        int[] newColumnWidths = new int[columnWidths.length];
        int[] columnsWidth = new int[columnWidths.length];

        for (int i = 0; i < columnWidths.length; i++) {
            newColumnWidths[i] = (int) Math.ceil((columnWidths[i] / ratio));
            columnsWidth[i] = (int) Math.ceil((columnWidths[i] / ratio));
        }
        table.setBaseColWidth(newColumnWidths);
        reCalMargin();
    }

    public void reCalMargin() {
        int[] columnWidths = table.getBaseColWidth();
        if (columnWidths == null) {
            return;
        }
        marginWidths = new int[columnWidths.length];
        for (int i = 0; i < columnWidths.length; i++) {
            if (i == 0) {
                marginWidths[i] = (int) (columnWidths[i] * table.getRatio());
            } else {
                marginWidths[i] = marginWidths[i - 1] + (int) (columnWidths[i] * table.getRatio());
            }
        }
    }

    public static void main(String[] args) {
        Util.testPanel(new PortfolioTablePanel(null), 890, 555);
    }

    private void setTableColumnWidth() {
        if (dataAccess != null) {
            int[] baseWidths = dataAccess.getColumnsWidth();
            table.setBaseColWidth(baseWidths);
            this.revalidate();
            this.repaint();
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
            CommandController commandController = CommandController.getInstance();
            if (isActive) {
                commandController.addObserver(this);
                // setTableColumnWidth();
                // screen.changePortfolio();
                // dataAccess.requestData(screen);
            } else {
                commandController.deleteObserver(this);
                dataAccess.closeDataRequest(outterPanel);
                dataAccess.clearData();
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
                ;
                dataAccess.updateData((QuoteQueue) obj);
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        model.fireTableDataChanged();
                        // setBottomSummary();
                    }
                });
            }
        }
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

    public void updateScreen_AWT_Thread(final int portfolioCode, final Map<Integer, Portfolio> map,
            final UpdateType type) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                updateScreenAfterDataRetrivedFromDB(portfolioCode, map, type);
            }
        });
    }

    public void updateScreenAfterDataRetrivedFromDB(final int portfolioCode, final Map<Integer, Portfolio> map,
            UpdateType type) {
        // Function 1: set column
        if (type.contain(UpdateType.COLUMN)) {
            updateClomnWidthFromDB(portfolioCode, map, type);
        }

        // Function 2: to retrieve Records from DB, and then send Quotation to SS
        if (type.contain(UpdateType.RECORD) || type.contain(UpdateType.COLUMN)) {
            updateRecordFromDB(portfolioCode, map, type);
        }

    }

    public void updateClomnWidthFromDB(final int portfolioCode, final Map<Integer, Portfolio> map, UpdateType type) {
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

        dataAccess.setColumnListMulti(columnList);
        model.fireTableRowsUpdated(-1, -1);
        if (type.contain(UpdateType.COLUMN)) {
            setTableColumnWidth();
        } else {// no use for below code.
            int[] columnWidths = Util.getColumnWidth(table);
            Util.setColumnWidth(table, columnWidths);
        }

        // oldPortfolioCode = portfolioCode;
        // dataAccess.requestPortfolio(portfolioCode, outterPanel);

        scrollPane.getVerticalScrollBar().setValue(scrollPane.getVerticalScrollBar().getMinimum());
        model.fireTableDataChanged();
    }

    public void updateRecordFromDB(final int portfolioCode, final Map<Integer, Portfolio> map, UpdateType type) {
        oldPortfolioCode = portfolioCode;
        dataAccess.requestPortfolio(portfolioCode, outterPanel);
        model.fireTableDataChanged();

    }

    public void changePortfolio(final int portfolioCode, final UpdateType type) {
        dataAccess.closeDataRequest(outterPanel);
        dataAccess.clearData();

        Thread t = new Thread(new Runnable() {
            public void run() {
                final Map<Integer, Portfolio> map;
                if (Parameters.isBOC) {
                    map = outterPanel.getCommandController().getPortForliosBOC(portfolioCode);
                } else {
                    map = outterPanel.getCommandController().getPortForlios(portfolioCode);
                }
                if (map != null) {
                    updateScreen_AWT_Thread(portfolioCode, map, type);
                }
            }
        });
        t.start();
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
                // outterPanel.getTopPanel().resetOrderLabel();
                // regEditor();
            }
        });
        // }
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

    // public void changeMode() {
    // if (dataAccess.getDataMode() == PortfolioDataAccess.UNORDERMODE) {
    // changeMode(PortfolioDataAccess.NEWORDERMODE);
    // } else {
    // changeMode(PortfolioDataAccess.UNORDERMODE);
    // }
    // }

    // public void changeMode(int newMode) {
    // if (dataAccess != null) {
    // dataAccess.setDataMode(newMode);
    // // int[] columnWidths = Util.getColumnWidth(table);
    // model.fireTableCellUpdated(-1, 0);
    // // Util.setColumnWidth(table, columnWidths);
    // setTableColumnWidth();
    // if (newMode == PortfolioDataAccess.NEWORDERMODE) {
    // // removeEditor();
    // outterPanel.getTopPanel().setAddable(false);
    // } else {
    // // regEditor();
    // outterPanel.getTopPanel().setAddable(true);
    // }
    // model.fireTableDataChanged();
    // }
    // }

    private String secCodeStr;
    private String existStr;
    // private String confirmAddStr;
    // private String confirmTitle;
    // private String addSucStr;
    private String addFailStr;
    private String maxNumStr;
    // private String changeOrderStr;
    // private String changeFailStr;
    // private String delSucStr;
    // private String delFailStr;
    private String insertValidCode_HK;
    private String insertValidCode_SH;
    private String BOCExistStr;
    private String insertValidCode_SZ;
    private String insertValidCode_AShare;

    public void addStock(String stockCode, int portfolioCode) {
        stockCode = Util.getDisCode(stockCode);
        if (portfolioCode != Util.getPortfolioAShareCode()) {
            stockCode = Util.codeTrim(stockCode);
            if (!StaticDataController.isValidSecCode(stockCode) || StaticDataController.isAShareCode(stockCode)) {
                Util.showMessageDialog(this, insertValidCode_HK);
                return;
            }
        } else {
            stockCode = Util.formatAShareCode(Util.formatAShareCodeAddZero(stockCode));
            if (!StaticDataController.isAShareCode(stockCode) || !Util.checkCodeIfHaveRightToRequest(stockCode)) {
                String showText = "";
                if (AccessRightController.getInstance().isHaveAShareAllAccessRight()) {
                    showText = insertValidCode_AShare;
                } else if (AccessRightController.getInstance().isHaveSHShareAccessRight()) {
                    showText = insertValidCode_SH;
                } else if (AccessRightController.getInstance().isHaveSZShareAccessRight()) {
                    showText = insertValidCode_SZ;
                }
                Util.showMessageDialog(this, showText);
                return;
            }
        }
        if (dataAccess.getCodeList().contains(stockCode)) {
            String showMsg = "";
            if (Parameters.isBOC) {
                showMsg = BOCExistStr;
            } else {
                showMsg = secCodeStr + " " + Util.getDisCode(stockCode) + " " + existStr;
            }
            Util.showMessageDialog(this, showMsg);
            return;
        }
        if (dataAccess.getCodeList().size() >= dataAccess.MAXNUM) {
            Util.showMessageDialog(this, maxNumStr);
            return;
        }
        PortStockInfo info = new PortStockInfo();
        info.setStock(stockCode);

        info.setPost(portfolioCode);
        boolean actionSuccessed = false;
        if (Parameters.isBOC) {
            actionSuccessed = outterPanel.getCommandController().addStocksBOC(info);
        } else {
            actionSuccessed = outterPanel.getCommandController().addStocks(info);
        }
        model.fireTableDataChanged();
        if (actionSuccessed) {
            dataAccess.addStock(info, outterPanel);
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    if (dataAccess.getDataMode() == PortfolioDataAccess.DB_ORDER_MODE) {
                        int codeTotalNum = dataAccess.getCodeList().size();
                        int eachRowHeight = table.getRowHeight();
                        int totalHeight = codeTotalNum * eachRowHeight;
                        JScrollBar bar = scrollPane.getVerticalScrollBar();
                        int value = totalHeight - bar.getVisibleRect().height;
                        bar.setValue(value = value > 0 ? value : 0);
                    }
                }
            });
        } else {
            Util.showMessageDialog(this, addFailStr);
        }
    }

    public void setColor() {
        // Color bottomPanelColor = ResManager.getColor("PortfolioBottomColor");
        // Color foregroundColor = ResManager.getColor("Text");
        Color bgColor = ResManager.getColor("Row_BG2");

        label.setBackground(ResManager.getColor("Colume_Title_BG"));
        scrollPane.getViewport().setBackground(bgColor);
        table.getTableHeader().setBackground(bgColor);

        // totalCostTextLabel.setForeground(foregroundColor);
        // totalCostLabel.setForeground(foregroundColor);
        // totalMarketValueTextLabel.setForeground(foregroundColor);
        // totalMarketValueLabel.setForeground(foregroundColor);
        // profitLossTextLabel.setForeground(foregroundColor);
        // profitLossLabel.setForeground(foregroundColor);
        // profitossPercentTextLabel.setForeground(foregroundColor);
        // profitossPercentLabel.setForeground(foregroundColor);
        //
        // bottomPanel.setBackground(bottomPanelColor);
        renderer.setColor();
        headerRenderer.setColor();
    }

    public void setFont() {
        // Font textFont = ResManager.getFont("PortfolioScreen.bottomoText");
        // Font totalNumberFont = ResManager.getFont("PortfolioScreen.totalNumber");

        // totalCostTextLabel.setBaseFont(textFont);
        // totalCostLabel.setBaseFont(totalNumberFont);
        // totalMarketValueTextLabel.setBaseFont(textFont);
        // totalMarketValueLabel.setBaseFont(totalNumberFont);
        // profitLossTextLabel.setBaseFont(textFont);
        // profitLossLabel.setBaseFont(totalNumberFont);
        // profitossPercentTextLabel.setBaseFont(textFont);
        // profitossPercentLabel.setBaseFont(totalNumberFont);
        renderer.setFont();
        headerRenderer.setFont();
    }

    public void setText() {
        secCodeStr = ResManager.getText("PortfolioScreen.secCode");
        existStr = ResManager.getText("PortfolioScreen.exist");
        BOCExistStr = ResManager.getText("PortfolioScreen.BOCexist");
        // confirmAddStr = ResManager.getText("PortfolioScreen.confirmAdd");
        // confirmTitle = ResManager.getText("PortfolioScreen.confirmTitle");
        // addSucStr = ResManager.getText("PortfolioScreen.addSuc");
        addFailStr = ResManager.getText("PortfolioScreen.addFail");
        maxNumStr = ResManager.getText("PortfolioScreen.maxNum");
        // changeOrderStr = ResManager.getText("PortfolioScreen.changeOrder");
        // changeFailStr = ResManager.getText("PortfolioScreen.changeFail");
        // delSucStr = ResManager.getText("PortfolioScreen.delSuc");
        // delFailStr = ResManager.getText("PortfolioScreen.delFail");
        insertValidCode_HK = ResManager.getText("PortfolioScreen.insertValidHKCode");
        insertValidCode_SH = ResManager.getText("PortfolioScreen.insertValidSHCode");

        insertValidCode_SZ = ResManager.getText("PortfolioScreen.insertValidSZCode");
        insertValidCode_AShare = ResManager.getText("PortfolioScreen.insertValidAShareCode");

        // confirmDeleteStr = ResManager.getText("PortfolioScreen.confirmDelete");
        // noSelectedSec = ResManager.getText("PortfolioScreen.noSelectedSec");
        // confirmMoveStr = ResManager.getText("PortfolioScreen.confirmMove");
        // secExistsStr = ResManager.getText("PortfolioScreen.secExists");
        // secExistsReplaceStr = ResManager.getText("PortfolioScreen.secExistsReplace");
        // portfolioFullStr = ResManager.getText("PortfolioScreen.portfolioFull");
        // moveSucStr = ResManager.getText("PortfolioScreen.moveSuc");
        // moveFailStr = ResManager.getText("PortfolioScreen.moveFail");
        // confirmChange = ResManager.getText("PortfolioScreen.confirmChange");

        // totalCostTextLabel.setText(ResManager.getText("PortfolioScreen.totalCost"));
        // totalMarketValueTextLabel.setText(ResManager.getText("PortfolioScreen.totalMarketValue"));
        // profitLossTextLabel.setText(ResManager.getText("PortfolioScreen.profitLoss"));
        // profitossPercentTextLabel.setText(ResManager.getText("PortfolioScreen.profitossPercent"));

        renderer.setText();
        dataAccess.setText();
        headerRenderer.repaint();
    }

    public void update(Observable o, Object arg) {
        // List<String> codeList = new ArrayList<String>();
        // List<PortStockInfo> stockList = screen.getCommandController().getAllStocks(portCode);
        // for (int i = 0; i < stockList.size(); i++) {
        // String stockCode = stockList.get(i).getStock();
        // codeList.add(stockCode);
        // }
        // SortStruct struct = new SortStruct();
        // struct.setCodeList(codeList);
        // screen.update(struct);
        // changePortfolio(oldPortfolioCode);
    }

    public void fireChangeTableHeaderCheckBox() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                table.getTableHeader().repaint();
                // regEditor();
            }
        });
    }
}
