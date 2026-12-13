package com.etnet.ui.portfolio.defaultscreen;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.lang.reflect.InvocationTargetException;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.LookAndFeel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.JTable.PrintMode;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.portfoliostruct.PortStockInfo;
import com.etnet.storage.struct.portfoliostruct.Portfolio;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.ChartPanel;
import com.etnet.ui.componets.FixedColTableHeaderUI;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.ResizeTable;
import com.etnet.ui.portfolio.defaultscreen.PortfolioPanel.UpdateType;
import com.etnet.ui.portfolio.defaultscreen.bean.PortfolioDataAccess;
import com.etnet.ui.portfolio.defaultscreen.bean.StockInfo;
import com.etnet.ui.portfolio.defaultscreen.test.TestStruct;
import com.etnet.ui.portfolio.summary.bean.PortfolioInfo;
import com.etnet.ui.translog.Util;

public class PortfolioTablePanel extends ChartPanel {
    PortfolioPanel outterPanel;
    private IQComboBox portfolioComboBox;
    private int[] marginWidths;
    private IQLabel moneyTypeNoticeLabel;
    protected static final int MARGIN_WIDTH = 3;
    List<String> orderList = new ArrayList<String>();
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
    String insertValidCode_HK;
    String insertValidCode_SH;
    JTextField stockField;
    String portfolioName;
    String portfolioUpdateTimeName;
    String confirmChange;
    String confirmDeleteStr;
    String noSelectedSec;
    String confirmMoveStr;
    String secExistsStr;
    String secExistsReplaceStr;
    String moveSucStr;
    String moveFailStr;
    boolean isActive = false;

    PortfolioDataAccess dataAccess;
    int dragRowIndex = -2;
    boolean mouseDownFlag = false;
    int oldPortfolioCode = -1;

    JPanel bottomPanel = new JPanel();
    ResizeTable table = new ResizeTable();
    JTableHeader th = table.getTableHeader();
    IQScrollPane scrollPane = new IQScrollPane();
    IQLabel totalCostTextLabel = new IQLabel();
    IQLabel totalCostLabel = new IQLabel();
    IQLabel totalMarketValueTextLabel = new IQLabel();
    IQLabel totalMarketValueLabel = new IQLabel();
    IQLabel profitLossTextLabel = new IQLabel();
    IQLabel profitLossLabel = new IQLabel();
    IQLabel profitossPercentTextLabel = new IQLabel();
    IQLabel profitossPercentLabel = new IQLabel();

    PortfolioTableHeaderRenderer headerRenderer = new PortfolioTableHeaderRenderer();
    PortfolioTableRenderer renderer = new PortfolioTableRenderer();
    PortfolioTableModel model;// = new PortfolioTableModel(outterPanel);
    DefaultCellEditor editor;
    IQLabel label = new IQLabel();
    int adjustFontSize = 0;
    double[] tblColWidth = { 1, 0.9, 1, 1.2, 1.65, 1.9, 2.2 };
    double[] tblRowHeight = { 1, 0.8, 1, 1.1, 1.45, 1.8, 2.0 };
    double[] bottomColWidth = { 1, 0.8, 1, 1.03, 1.08, 1.2, 1.4 };
    int[] tempNoAutoAjustColumns;

    public static final int STANDARD_TABLE_ROW_HEIGHT = 19;
    public static final int STANDARD_TABLE_HEAD_HEIGHT = 22;

    int index = 2;
    double height = 555d;
    double width = 890d;
    boolean needAutoResize = false;
    int savedFontSize = -1;

    private boolean calledByActive = true;
    private boolean isAutoAdjust = true;
    private String BOCExistStr;
    private String insertValidCode_SZ;
    private String insertValidCode_AShare;

    public PortfolioTablePanel(PortfolioPanel outterPanel) {
        this.outterPanel = outterPanel;
        model = new PortfolioTableModel(outterPanel);
        this.setDataAccess(new PortfolioDataAccess());
        outterPanel.getTopPanel().readCookie_Fontsize();
        savedFontSize = outterPanel.getTopPanel().getSavedFontSize();

        // System.err.println("savedFontSize="+savedFontSize);
        moneyTypeNoticeLabel = new IQLabel();
        moneyTypeNoticeLabel.setHorizontalAlignment(IQLabel.RIGHT);

        if (savedFontSize == -1) {
            initGUIComponents();
            createAutoResizeGUI();
            setAutoTableColumnRowLength();
        } else {
            initGUIComponents();
            createFixSizeGUI();
            adjustFontSize = savedFontSize;

            // System.err.println("font_index="+outterPanel.getTopPanel().getAdjustFontIndex());

            setZoomTableColumnRowLength(outterPanel.getTopPanel().getAdjustFontIndex());
        }

        setText();
        setColor();
        setFont();
    }

    public void createAutoResizeGUI() {
        needAutoResize = true;
        table.setNeedAutoResize(true);
        this.removeAll();
        double[][] size = { { TableLayout.FILL }, { 529 / height, 26 / height } };
        this.setLayout(new TableLayout(size));
        this.add(scrollPane, "0,0");
        this.add(bottomPanel, "0,1");

        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        th.setResizingAllowed(true);

        createBottomPanelGUI();

        headerRenderer.setAutoResize(true);
        renderer.setAutoResize(true);
        isAutoAdjust = true;

    }

    public void createFixSizeGUI() {
        needAutoResize = false;
        table.setNeedAutoResize(false);
        this.removeAll();
        double[][] size = { { UnResizableTableLayout.FILL }, { 529 / height, 26 / height } };
        this.setLayout(new UnResizableTableLayout(size));
        this.add(scrollPane, "0,0");
        this.add(bottomPanel, "0,1");

        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        th.setResizingAllowed(true);

        createBottomPanelGUI();

        headerRenderer.setAutoResize(false);
        renderer.setAutoResize(false);
        isAutoAdjust = false;

    }

    public void createBottomPanelGUI() {
        bottomPanel.removeAll();
        double[][] size1 = {
                { 79 / width, 103 / width, 79 / width, 106 / width, 79 / width, 102 / width, 75 / width, 75 / width,
                        187 / width, 5 / width }, { TableLayout.FILL } };
        bottomPanel.setLayout(new TableLayout(size1));

        bottomPanel.add(totalCostTextLabel, "0,0");
        bottomPanel.add(totalCostLabel, "1,0");
        bottomPanel.add(totalMarketValueTextLabel, "2,0");
        bottomPanel.add(totalMarketValueLabel, "3,0");
        bottomPanel.add(profitLossTextLabel, "4,0");
        bottomPanel.add(profitLossLabel, "5,0");
        bottomPanel.add(profitossPercentTextLabel, "6,0");
        bottomPanel.add(profitossPercentLabel, "7,0");
        bottomPanel.add(moneyTypeNoticeLabel, "8,0");
    }

    public void initGUIComponents() {

        scrollPane.getViewport().add(table);
        label.setOpaque(true);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, label);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        table.setModel(model);
        table.setDefaultRenderer(Object.class, renderer);
        table.setRowHeight(STANDARD_TABLE_ROW_HEIGHT);
        table.setBaseHeaderHeight(STANDARD_TABLE_HEAD_HEIGHT);
        // table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        // table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setRowSelectionAllowed(true);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        th = table.getTableHeader();

        th.setReorderingAllowed(true);
        FixedColTableHeaderUI headerUI = new FixedColTableHeaderUI(this);
        headerUI.setFixedFrontCol(2);// column 0 and column 1 need fixed
        th.setUI(headerUI);

        th.setDefaultRenderer(headerRenderer);
        th.addMouseListener(new SortColumnListener(table));

        // th.addMouseMotionListener(new MouseMotionAdapter() {
        //
        // @Override
        // public void mouseDragged(MouseEvent e) {
        // reCalWidth();
        // }
        //
        // public void mouseMoved(MouseEvent e) {
        // JTableHeader header = (JTableHeader) e.getSource();
        // Point p = new Point(e.getX(), e.getY());
        // int columnIndex = header.columnAtPoint(p);
        // boolean isHand = true;
        //
        // if (columnIndex == -1) {
        // header.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
        // return;
        // }
        //
        // // if (marginWidths == null) {
        // reCalWidth();
        // // }
        // for (int i = 0; i < marginWidths.length; i++) {
        // if (e.getX() > (marginWidths[i] - MARGIN_WIDTH) && e.getX() <= (marginWidths[i] + MARGIN_WIDTH)) {
        // isHand = false;
        // break;
        // }
        // }
        // if (isHand) {
        // if ((header.columnAtPoint(p) == 0) || (header.columnAtPoint(p) == 1)) {
        // header.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
        // } else {
        // header.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // }
        // } else {
        // header.setCursor(Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR));
        // }
        //
        // }
        // });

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
                        confirmChangeOrder(UpdateType.ALL);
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
                    IQTable sortTable = (IQTable) e.getSource();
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
                    IQTable sortTable = (IQTable) e.getSource();
                    int row = sortTable.getSelectedRow();
                    Point p = new Point(e.getX(), e.getY());
                    int columnIndex = sortTable.columnAtPoint(p);
                    if (e.getClickCount() > 1) {
                        if (row >= 0 && row < dataAccess.getRowCount()) {
                            StockInfo info = dataAccess.getData(row);
                            if (info != null) {
                                if (columnIndex > 0) {
                                    String key = info.getWebLinkKey();
                                    if (key == null || info.TO_QUOTE.equals(key)) {

                                    	if (StaticDataController.isAShareCode(info.getCode())) {
                                            IQClient.getInstance().getIqController()
                                                    .userPressedMenuitem(
                                                                         IQClient.SH_ASHARES_QUOTE_ID,
                                                                         IQController
                                                                                 .putCode(IQClient.SH_ASHARES_QUOTE_ID,
                                                                                          info.getCode()));
                                        } else {
                                        	Map<Object, Object> linkInfoMap = IQController.putCode(IQClient.SINGLE_QUOTE_ID, info.getCode());
                                        	if(info.isVCM_Trigger()){//Added by Rocky for VCM Event
                                        		linkInfoMap.put(StaticConst.CHANGE_TO_VCM_TAB, Boolean.TRUE);
                                        	}
                                            IQClient.getInstance().getIqController()
                                                    .userPressedMenuitem(IQClient.SINGLE_QUOTE_ID, linkInfoMap);
                                        }
                                    } else if ((dataAccess.getColumnRealName(table
                                            .convertColumnIndexToModel(columnIndex)) != null)
                                            && !(dataAccess.getColumnRealName(table
                                                    .convertColumnIndexToModel(columnIndex)).equals("eventReminder"))) {
                                        if (StaticDataController.isAShareCode(info.getCode())) {
                                            IQClient.getInstance().getIqController()
                                                    .userPressedMenuitem(
                                                                         IQClient.SH_ASHARES_QUOTE_ID,
                                                                         IQController
                                                                                 .putCode(IQClient.SH_ASHARES_QUOTE_ID,
                                                                                          info.getCode()));
                                        } else {
                                            IQClient.getInstance().getIqController()
                                                    .userPressedMenuitem(
                                                                         IQClient.SINGLE_QUOTE_ID,
                                                                         IQController.putCode(IQClient.SINGLE_QUOTE_ID,
                                                                                              info.getCode()));
                                        }
                                    }
                                }
                            }
                        }
                    } else {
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
                                        if (StaticDataController.isAShareCode(info.getCode())) {
                                            IQClient.getInstance().getIqController()
                                                    .userPressedMenuitem(
                                                                         IQClient.SH_ASHARES_QUOTE_ID,
                                                                         IQController
                                                                                 .putCode(IQClient.SH_ASHARES_QUOTE_ID,
                                                                                          info.getCode()));
                                        } else {
                                        	Map<Object, Object> linkInfoMap = IQController.putCode(IQClient.SINGLE_QUOTE_ID, info.getCode());
                                        	if(info.isVCM_Trigger()){//Added by Rocky for VCM Event
                                        		linkInfoMap.put(StaticConst.CHANGE_TO_VCM_TAB, Boolean.TRUE);
                                        	}
                                            IQClient.getInstance().getIqController()
                                                    .userPressedMenuitem(IQClient.SINGLE_QUOTE_ID, linkInfoMap);
                                            
                                        }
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
                                if (oldSelectRow != dragRowIndex && oldSelectRow > -1)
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

        totalCostTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        totalCostLabel.setHorizontalAlignment(SwingConstants.LEFT);
        totalMarketValueTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        totalMarketValueLabel.setHorizontalAlignment(SwingConstants.LEFT);
        profitLossTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        profitLossLabel.setHorizontalAlignment(SwingConstants.LEFT);
        profitossPercentTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        profitossPercentLabel.setHorizontalAlignment(SwingConstants.LEFT);
    }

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
        Util.testPanel(new PortfolioTablePanel(null), 890, 555);
    }

    private void setTableColumnWidth() {
        if (dataAccess != null) {
            int[] baseWidths = dataAccess.getColumnsWidth();
            int[] newWidths = baseWidths.clone();
            for (int i = 0; i < newWidths.length; i++) {
                newWidths[i] = (int) Math.rint(newWidths[i] * this.getXratio());
            }
            table.setBaseColWidth(newWidths);
            Util.setColumnWidth(table, newWidths);
        }
    }

    public void setZoomTableColumnRowLength(int index) {
        if (dataAccess != null) {
            int[] baseWidths = dataAccess.getColumnsWidth();
            int[] newWidths = baseWidths.clone();
            this.index = index;

            for (int i = 0; i < newWidths.length; i++) {
                newWidths[i] = (int) Math.rint(newWidths[i] * tblColWidth[index]);
            }

            // set table column width
            table.setBaseColWidth(baseWidths);
            Util.setColumnWidth(table, newWidths);

            // set table header height and set table row height
            table.setBaseHeaderHeight((int) Math.rint(STANDARD_TABLE_HEAD_HEIGHT * tblRowHeight[index]));
            table.setBaseRowHeight((int) Math.rint(STANDARD_TABLE_ROW_HEIGHT * tblRowHeight[index]));
            this.revalidate();
        }
    }

    public void setAutoTableColumnRowLength() {
        if (dataAccess != null) {
            setTableColumnWidth();
            table.setBaseHeaderHeight(STANDARD_TABLE_HEAD_HEIGHT);
            table.setBaseRowHeight(STANDARD_TABLE_ROW_HEIGHT);
        }
    }

    public void setZoomPanelWidth(int index) {
        // double[][] size1 = {
        // { 79 / width, 103 / width, 79 / width, 106 / width, 79 / width, 102 / width, 75 / width,
        // 100 / width, TableLayout.FILL }, { TableLayout.FILL } };
        // bottomPanel.setLayout(new UnResizableTableLayout(size1));
        double[][] size1 = {
                { 79d * bottomColWidth[index] / width, 103d * bottomColWidth[index] / width,
                        70d * bottomColWidth[index] / width, 106d * bottomColWidth[index] / width,
                        79d * bottomColWidth[index] / width, 90d * bottomColWidth[index] / width,
                        75d * bottomColWidth[index] / width, 109d * bottomColWidth[index] / width,
                        UnResizableTableLayout.FILL }, { UnResizableTableLayout.FILL } };

        bottomPanel.setLayout(new UnResizableTableLayout(size1));

        if (index == 5) {
            double[][] size2 = {
                    { 92d * bottomColWidth[index] / width, 83d * bottomColWidth[index] / width,
                            60d * bottomColWidth[index] / width, 83d * bottomColWidth[index] / width,
                            88d * bottomColWidth[index] / width, 90d * bottomColWidth[index] / width,
                            98d * bottomColWidth[index] / width, 108d * bottomColWidth[index] / width,
                            UnResizableTableLayout.FILL }, { UnResizableTableLayout.FILL } };
            bottomPanel.setLayout(new UnResizableTableLayout(size2));
        }

        if (index == 6) {
            double[][] size3 = {
                    { 102d * bottomColWidth[index] / width, 83d * bottomColWidth[index] / width,
                            62d * bottomColWidth[index] / width, 83d * bottomColWidth[index] / width,
                            88d * bottomColWidth[index] / width, 90d * bottomColWidth[index] / width,
                            108d * bottomColWidth[index] / width, 100d * bottomColWidth[index] / width,
                            UnResizableTableLayout.FILL }, { UnResizableTableLayout.FILL } };
            bottomPanel.setLayout(new UnResizableTableLayout(size3));
        }

        if (index == 7) {
            double[][] size4 = {
                    { 102d * bottomColWidth[index] / width, 63d * bottomColWidth[index] / width,
                            56d * bottomColWidth[index] / width, 83d * bottomColWidth[index] / width,
                            85d * bottomColWidth[index] / width, 80d * bottomColWidth[index] / width,
                            100d * bottomColWidth[index] / width, 100d * bottomColWidth[index] / width,
                            UnResizableTableLayout.FILL, 5 }, { UnResizableTableLayout.FILL } };
            bottomPanel.setLayout(new UnResizableTableLayout(size4));
        }

        bottomPanel.removeAll();

        bottomPanel.add(totalCostTextLabel, "0,0");
        bottomPanel.add(totalCostLabel, "1,0");
        bottomPanel.add(totalMarketValueTextLabel, "2,0");
        bottomPanel.add(totalMarketValueLabel, "3,0");
        bottomPanel.add(profitLossTextLabel, "4,0");
        bottomPanel.add(profitLossLabel, "5,0");
        bottomPanel.add(profitossPercentTextLabel, "6,0");
        bottomPanel.add(profitossPercentLabel, "7,0");
        bottomPanel.add(moneyTypeNoticeLabel, "8,0");

        bottomPanel.validate();
        bottomPanel.repaint();
    }

    // public void setXratio(double xratio) {
    // super.setXratio(xratio);
    // setTableColumnWidth();
    // }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                // setTableColumnWidth();
                // screen.changePortfolio();
                // dataAccess.requestData(screen);
            } else {
                dataAccess.closeDataRequest(outterPanel);
                calledByActive = false;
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
                model.fireTableDataChanged();
                table.getTableHeader().repaint();
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        setBottomSummary();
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

    public void update(final List<PortStockInfo> list) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                dataAccess.setStockList(list);
                dataAccess.requestData(outterPanel);
                model.fireTableDataChanged();
            }
        });
    }

    public void updateClomnWidthFromDB(final int portfolioCode, final Map<Integer, Portfolio> map, UpdateType type) {
        Portfolio portfolioInfo = map.get(portfolioCode);
        final List<Integer> columnList = new ArrayList<Integer>();
        if (portfolioInfo != null && portfolioInfo.getPortFields() != null) {
            List<String> list = portfolioInfo.getPortFields();
            for (int i = 0; i < list.size(); i++) {
                String columnField = list.get(i);
                if (columnField != null && !columnField.trim().equals(""))
                    columnList.add(Integer.parseInt(columnField));
            }
        }

        final int oldListSize = dataAccess.getColumnList().size();
        dataAccess.setColumnList(columnList);

        if (calledByActive || oldListSize != (columnList.size() + 2)) { // "+2" add column0 checkBox, column1 code
            setTableColumnWidth();
        }

        int[] columnWidths = Util.getColumnWidth(table);
        model.fireTableRowsUpdated(-1, -1);
        // because fireTableRowsUpdated will change columnWidth to base
        Util.setColumnWidth(table, columnWidths);

        // update dynamic detect if selected auto/fix font size value
        if (outterPanel.getTopPanel().getAdjustFontIndex() != -1) {
            // if (!isAutoAdjust)
            // calledByActive = true;
            if (calledByActive || oldListSize != (columnList.size() + 2)) {
                setZoomTableColumnRowLength(outterPanel.getTopPanel().getAdjustFontIndex());
            }
            calledByActive = true;
        }
        regEditor();
    }

    public void updateRecordFromDB(final int portfolioCode, final Map<Integer, Portfolio> map, UpdateType type) {
        oldPortfolioCode = portfolioCode;
        dataAccess.requestPortfolio(portfolioCode, outterPanel);
        model.fireTableDataChanged();
        clear();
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

        if (portfolioCode == Util.getPortfolioAShareCode()) {
            moneyTypeNoticeLabel.setText(ResManager.getText("PortfolioScreen.MoneyTypeNotice_RMB"));
        } else {
            moneyTypeNoticeLabel.setText(ResManager.getText("PortfolioScreen.MoneyTypeNotice"));
        }

    }

    public void updateScreen_AWT_Thread(final int portfolioCode, final Map<Integer, Portfolio> map,
            final UpdateType type) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                updateScreenAfterDataRetrivedFromDB(portfolioCode, map, type);
            }
        });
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

    public void confirmChangeOrder(UpdateType type) {
        if (dataAccess.getRowCount() > 0) {
            // int option = Util.showYesNoOptionDialog(PortfolioTablePanel.this, confirmChange, confirmTitle,
            // JOptionPane.YES_NO_OPTION);
            int option = Util.showYesNoOptionDialog(PortfolioTablePanel.this, confirmChange);
            if (option == JOptionPane.YES_OPTION) {
                changeStockOrder(outterPanel.getTopPanel().getPortfolioCode());
                changeMode(PortfolioDataAccess.DB_ORDER_MODE);
            }
        } else {
            changeMode(PortfolioDataAccess.DB_ORDER_MODE);
        }
        outterPanel.getTopPanel().resetOrderLabel();
    }

    public void reCalWidth() {
        double ratio = table.getRatio();
        int[] columnWidths = Util.getColumnWidth(table);
        int[] newColumnWidths = new int[columnWidths.length];
        int[] columnsWidth = new int[columnWidths.length];

        if (!this.isAutoAdjust) {
            tempNoAutoAjustColumns = columnWidths;
        }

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

    class SortColumnListener extends MouseAdapter {
        protected JTable m_table;

        public SortColumnListener(JTable table) {
            m_table = table;
        }

        public void mouseClicked(MouseEvent e) {
            TableColumnModel colModel = m_table.getColumnModel();
            final int columnModelIndex = colModel.getColumnIndexAtX(e.getX());
            // SwingUtilities.invokeLater(new Runnable() {
            // public void run() {

            doMouseClick(columnModelIndex);

            // }
            // });
            m_table.getTableHeader().repaint();
        }

        public void mouseReleased(MouseEvent e) {
            List<String> tempOrderList = new ArrayList<String>();
            tempOrderList.clear();
            for (int i = 2; i < table.getColumnCount(); i++) {
                tempOrderList.add(model.getColumnCode(table.convertColumnIndexToModel(i)));
            }
            if (!tempOrderList.equals(orderList)) {
                orderList.clear();
                orderList.addAll(tempOrderList);
                new Thread(new Runnable() {
                    public void run() {
                        PortfolioTablePanel.this.outterPanel.saveColumnOrder(orderList);
                    }
                }).start();
            }

        }
    }

    private void doMouseClick(int columnIndex) {
        table.requestFocusInWindow();
        columnIndex = table.convertColumnIndexToModel(columnIndex);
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
                confirmChangeOrder(UpdateType.ALL);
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
                    // model.fireTableRowsUpdated(-1, -1);
                    // setTableColumnWidth();
                    Util.setColumnWidth(table, columnWidths);
                    model.fireTableDataChanged();
                    outterPanel.getTopPanel().resetOrderLabel();
                    regEditor();
                }
            });
        }
    }

    public void fireChangeTableHeaderCheckBox() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                table.getTableHeader().repaint();
                regEditor();
            }
        });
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
            table.getTableHeader().repaint();
        }
        this.revalidate();
    }

    public void changeMode(int newMode) {

        if (dataAccess != null) {
            dataAccess.setDataMode(newMode);
            // model.fireTableCellUpdated(-1, 0); // -1 means all rows, 0 means the first column; added by Rocky
            if (!this.isAutoAdjust) {
                int[] baseWidths = dataAccess.getColumnsWidth();
                int[] newWidths = baseWidths.clone();
                int firstColumnWith = newWidths[0];
                if (this.tempNoAutoAjustColumns != null) {
                    newWidths = tempNoAutoAjustColumns;
                    newWidths[0] = (int) Math.rint(firstColumnWith * tblColWidth[index]);
                } else {
                    for (int i = 0; i < newWidths.length; i++) {
                        newWidths[i] = (int) Math.rint(newWidths[i] * tblColWidth[index]);
                    }
                }
                // set table column width
                table.setBaseColWidth(baseWidths);
                Util.setColumnWidth(table, newWidths);
            } else {
                int[] baseWidths = table.getBaseColWidth(); // It is Base Column Width after drag&drop
                int[] originalWidths = dataAccess.getColumnsWidth();
                //baseWidths[0] = (int) Math.rint(originalWidths[0] * this.getXratio() * tblColWidth[index]);
                // fix "Save" display ... in under 4K ratio using normal display  
                baseWidths[0] = (int) Math.rint(originalWidths[0] * tblColWidth[index]);
                
                //baseWidths[0] = (int) Math.rint(originalWidths[0] * this.getXratio() * tblColWidth[index] * IQController.embedIQRatio);
                table.setBaseColWidth(baseWidths);
                Util.setColumnWidth(table, baseWidths);
            }
            if (newMode == PortfolioDataAccess.NEW_ORDER_MODE) {
                removeEditor();
                outterPanel.getTopPanel().setAddable(false);
            } else {
                regEditor();
                outterPanel.getTopPanel().setAddable(true);
            }

            this.revalidate();
            model.fireTableDataChanged();
        }
    }

    private void setReorderColumnWidth() {
        if (dataAccess != null) {
            int[] baseWidths = dataAccess.getColumnsWidth();
            int[] newWidths = baseWidths.clone();
            for (int i = 0; i < newWidths.length; i++) {
                newWidths[i] = (int) Math.rint(newWidths[i] * tblColWidth[index]);
            }
            table.setBaseColWidth(newWidths);
            Util.setColumnWidth(table, newWidths);
        }
    }

    public void setStockField(JTextField stockField) {
        this.stockField = stockField;
    }

    public void addStock(String stockCode, int portfolioCode) {
        stockCode = Util.getDisCode(stockCode);
        if (portfolioCode != Util.getPortfolioAShareCode()) {
            stockCode = Util.codeTrim(stockCode);
            if (!StaticDataController.isValidSecCode(stockCode) || StaticDataController.isAShareCode(stockCode)) {
                Util.showMessageDialog(this, insertValidCode_HK);
                stockField.requestFocus();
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
                stockField.requestFocus();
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
            stockField.requestFocus();
            return;
        }
        if (dataAccess.getCodeList().size() >= dataAccess.MAXNUM) {
            Util.showMessageDialog(this, maxNumStr);
            stockField.requestFocus();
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
            stockField.requestFocus();
        }
    }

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
                    Util.showMessageDialog(PortfolioTablePanel.this, changeFailStr);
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
                fireChangeTableHeaderCheckBox();
                dataAccess.caculate();
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        model.fireTableDataChanged();
                        PortfolioTablePanel.this.revalidate();
                        regEditor();
                        setBottomSummary();
                    }
                });

            } else {
                Util.showMessageDialog(PortfolioTablePanel.this, delFailStr);
            }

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

    public void moveStocks(int portfolioCode, int newPortfolioCode, PortfolioPanel screen) {
        boolean actionSuccessed = dataAccess.moveStocks(portfolioCode, newPortfolioCode, screen);
        if (actionSuccessed) {
            dataAccess.setAllSelected(false);
            dataAccess.caculate();
            // int[] columnWidths = Util.getColumnWidth(table);
            // Util.setColumnWidth(table, columnWidths);
            // if (needAutoResize) {
            // setTableColumnWidth();
            // } else {
            // setReorderColumnWidth();
            // }
            // model.fireTableCellUpdated(-1, 0);
            // this.revalidate();
            // regEditor();
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    model.fireTableDataChanged();
                    PortfolioTablePanel.this.revalidate();
                    regEditor();
                    setBottomSummary();
                }
            });
            table.getTableHeader().repaint();
            // outterPanel.getTopPanel().dataInit();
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
        moneyTypeNoticeLabel.setForeground(foregroundColor);

        bottomPanel.setBackground(bottomPanelColor);
        renderer.setColor();
        headerRenderer.setColor();
    }

    public void setFont() {
        Font textFont = ResManager.getFont("PortfolioScreen.bottomoText");
        Font totalNumberFont = ResManager.getFont("PortfolioScreen.totalNumber");

        // table.setBaseFont(null);
        totalCostTextLabel.setBaseFont(textFont);
        totalCostLabel.setBaseFont(totalNumberFont);
        totalMarketValueTextLabel.setBaseFont(textFont);
        totalMarketValueLabel.setBaseFont(totalNumberFont);
        profitLossTextLabel.setBaseFont(textFont);
        profitLossLabel.setBaseFont(totalNumberFont);
        profitossPercentTextLabel.setBaseFont(textFont);
        profitossPercentLabel.setBaseFont(totalNumberFont);
        if (needAutoResize) {
            headerRenderer.setFont();
            renderer.setFont();
        } else {
            setZoomFont(adjustFontSize);
        }
        moneyTypeNoticeLabel.setBaseFont(textFont);
        // model.fireTableStructureChanged();
        table.revalidate();
        table.repaint();
    }

    // public void setZoomFont(int index) {
    public void setZoomFont(int adjustFontSize) {
        // this.index = index;
        Font textFont = ResManager.getFont("PortfolioScreen.bottomoText");
        Font totalNumberFont = ResManager.getFont("PortfolioScreen.totalNumber");
        // this.setFont();
        // contentJta.setPreferredSize(new Dimension(42 * chi[index] + 23, (20 + 1) * lines));
        // contentJta.setPreferredSize(new Dimension(new Dimension(42 * chiTxt[index] + 23, 100)));
        // contentJta.invalidate();
        // textFont = new Font(textFont.getName(), textFont.getStyle(), chiTxt[index]);
        textFont = new Font(textFont.getName(), textFont.getStyle(), adjustFontSize);
        // totalNumberFont = new Font(totalNumberFont.getName(), totalNumberFont.getStyle(), chiTxt[index]);
        totalNumberFont = new Font(totalNumberFont.getName(), totalNumberFont.getStyle(), adjustFontSize);

        // table.setBaseFont(null);

        // totalCostTextLabel.setFont(textFont);
        // totalCostLabel.setFont(totalNumberFont);
        // totalMarketValueTextLabel.setFont(textFont);
        // totalMarketValueLabel.setFont(totalNumberFont);
        // profitLossTextLabel.setFont(textFont);
        // profitLossLabel.setFont(totalNumberFont);
        // profitossPercentTextLabel.setFont(textFont);
        // profitossPercentLabel.setFont(totalNumberFont);

        // renderer.setZoomFont(chiTxt[index]);
        // headerRenderer.setZoomFont(chiTxt[index]);
        this.adjustFontSize = adjustFontSize;
        renderer.setZoomFont(adjustFontSize);
        headerRenderer.setZoomFont(adjustFontSize);
        // renderer.repaint();
        // headerRenderer.repaint();
        // table.getTableHeader().repaint();
        // table.repaint();
    }

    public void setText() {
        secCodeStr = ResManager.getText("PortfolioScreen.secCode");
        existStr = ResManager.getText("PortfolioScreen.exist");
        BOCExistStr = ResManager.getText("PortfolioScreen.BOCexist");
        confirmAddStr = ResManager.getText("PortfolioScreen.confirmAdd");
        confirmTitle = ResManager.getText("PortfolioScreen.confirmTitle");
        addSucStr = ResManager.getText("PortfolioScreen.addSuc");
        addFailStr = ResManager.getText("PortfolioScreen.addFail");
        maxNumStr = ResManager.getText("PortfolioScreen.maxNum");
        changeOrderStr = ResManager.getText("PortfolioScreen.changeOrder");
        portfolioName = ResManager.getText("PortfolioScreen.exportCSV.portfolioName");
        portfolioUpdateTimeName = ResManager.getText("PortfolioScreen.exportCSV.updatedTimeName");

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                outterPanel.getTopPanel().resetOrderLabel();
            }
        });

        changeFailStr = ResManager.getText("PortfolioScreen.changeFail");
        delSucStr = ResManager.getText("PortfolioScreen.delSuc");
        delFailStr = ResManager.getText("PortfolioScreen.delFail");
        insertValidCode_HK = ResManager.getText("PortfolioScreen.insertValidHKCode");
        insertValidCode_SH = ResManager.getText("PortfolioScreen.insertValidSHCode");
        insertValidCode_SZ = ResManager.getText("PortfolioScreen.insertValidSZCode");
        insertValidCode_AShare = ResManager.getText("PortfolioScreen.insertValidAShareCode");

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

        moneyTypeNoticeLabel.setText(ResManager.getText("PortfolioScreen.MoneyTypeNotice"));

        dataAccess.setText();
        // add by silva 2015-06-30 for fix bug 13659
        refreshTableColumnName();
        headerRenderer.repaint();
        renderer.setText();
    }

    public void refreshTableColumnName() {
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderValue(this.model.getColumnName(i));
        }
    }

    public void printTable() {
        // System.out.println("print table");

        String header = portfolioComboBox.getSelectedItem().toString();
        String footer = "ETNet - Print Time : " + new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());

        MessageFormat headerFormat = new MessageFormat(header);
        MessageFormat footerFormat = new MessageFormat(footer);
        PrintMode mode = getPrintMode(table.getColumnCount());

        // table.getSimpleTable();
        Printable pable = new IQTablePrintable(table, mode, headerFormat, footerFormat);
        PrinterJob printJob = PrinterJob.getPrinterJob();
        PageFormat pageFormat = printJob.defaultPage();

        pageFormat.setOrientation(PageFormat.LANDSCAPE);
        printJob.setPrintable(pable, pageFormat);
        if (printJob.printDialog())
            try {

                ((PortfolioTableModel) table.getModel()).removeDummyRow();
                printJob.print();
                ((PortfolioTableModel) table.getModel()).addDummyRow();
            } catch (PrinterException pe) {
                System.out.println("Error printing: " + pe);
            }
    }

    private PrintMode getPrintMode(int tableColumn) {
        // if(tableColumn < 9){
        // return JTable.PrintMode.NORMAL;
        // } else {
        return JTable.PrintMode.FIT_WIDTH;
        // }
    }

    public PortfolioTableRenderer getPortfolioTableRenderer() {
        return renderer;
    }

    public PortfolioTableHeaderRenderer getPortfolioTableHeaderRenderer() {
        return headerRenderer;
    }

    public void setPortfolioComboBox(IQComboBox portfolioComboBox) {
        this.portfolioComboBox = portfolioComboBox;
    }

    public void exportCSV() {
        FileOutputStream fileOutput = null;
        BufferedWriter outputWriter = null;
        try {
            model.fireTableDataChanged();
            String path = portfolioComboBox.getSelectedItem().toString() + ".csv";
            String encodeStr = "UTF-8";
            String defaultFilePath = System.getProperty("user.home");

            JFileChooser chooser = new JFileChooser(new File(defaultFilePath)) {
                @Override
                public void approveSelection() {
                    String pathName = getSelectedFile().getAbsoluteFile().getPath();
                    File f = new File(pathName);
                    if (f.exists()) {
                        for (int i = 1; i < 100; i++) {
                            f = new File(pathName.substring(0, pathName.lastIndexOf(".csv")) + "(" + i + ")"
                                    + pathName.substring(pathName.lastIndexOf(".csv")));
                            if (!(f.exists())) {
                                break;
                            }
                        }
                    }
                    this.setSelectedFile(f);
                    super.approveSelection();
                }
            };
            chooser.setAcceptAllFileFilterUsed(true);
            chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
            LookAndFeel tempLookAndFeel = UIManager.getLookAndFeel();
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            chooser.updateUI();
            UIManager.setLookAndFeel(tempLookAndFeel);
            // chooser.addChoosableFileFilter(new FileNameExtensionFilter("CSV FILES", "csv"));
            chooser.setSelectedFile(new File(path));

            int option = chooser.showSaveDialog(this);
            if (option != JFileChooser.APPROVE_OPTION) {
                return;
            }
            path = chooser.getSelectedFile().getAbsolutePath();
            // System.out.println("path:"+path);
            // path += ".csv";
            fileOutput = new FileOutputStream(path, false);
            byte[] BOM_UTF8 = { (byte) 0xEF, (byte) 0xBB, (byte) 0xBF };
            fileOutput.write(BOM_UTF8);
            outputWriter = new BufferedWriter(new OutputStreamWriter(fileOutput, encodeStr));

            outputWriter.write(portfolioName);
            outputWriter.newLine();

            outputWriter.write(portfolioComboBox.getSelectedItem().toString());
            outputWriter.newLine();

            SimpleDateFormat sdf = new SimpleDateFormat("dd/M/yyyy HH:mm");
            Date currDate = new Date();
            outputWriter.write(portfolioUpdateTimeName + "," + sdf.format(currDate));
            outputWriter.newLine();

            // Output Bottom Panel
            String bottomString = "";
            bottomString += totalCostTextLabel.getText() + ",";
            bottomString += totalCostLabel.getText().replace(",", "") + ",";
            bottomString += ",";
            bottomString += totalMarketValueTextLabel.getText() + ",";
            bottomString += totalMarketValueLabel.getText().replace(",", "") + ",";
            bottomString += ",";
            bottomString += profitLossTextLabel.getText() + ",";
            bottomString += "=\"" + profitLossLabel.getText().replace(",", "") + "\"" + ",";
            bottomString += ",";
            bottomString += profitossPercentTextLabel.getText() + ",";
            bottomString += "=\"" + profitossPercentLabel.getText() + "\"";
            // System.out.println("bottomString:"+bottomString);
            outputWriter.write(bottomString);
            outputWriter.newLine();

            // Write File
            String firstRowString = "";
            for (int i = 1; i < table.getColumnCount(); i++) {
                String tempValue = table.getColumnName(i);
                if (tempValue == null) {
                    tempValue = "";
                }
                firstRowString += tempValue;
                if (i < table.getColumnCount() - 1) {
                    firstRowString += ",";
                }
            }
            // System.out.println("firstRowString:"+firstRowString);
            outputWriter.write(firstRowString);
            outputWriter.newLine();

            int row = 0;
            while (table.getValueAt(row, 1) != null) {
                String rowString = "";
                for (int i = 1; i < table.getColumnCount(); i++) {
                    Object value = table.getValueAt(row, i);
                    String tempValue = "";
                    if (value != null) {
                        tempValue = value.toString();
                    }
                    String columnRealName = dataAccess.getColumnRealName(table.convertColumnIndexToModel(i));
                    if (columnRealName != null) {
                        if (columnRealName.equals("eventReminder")) {
                            StockInfo info = dataAccess.getData(row);
                            if (info != null) {
                                String eventMessage = info.getEventReminderMessage();
                                if ((eventMessage != null) && (!eventMessage.equals(""))) {
                                    tempValue = eventMessage;
                                }
                            }

                        } else if (columnRealName.equals("profitloss")) {
                            tempValue = tempValue.replace(",", "");
                            if (!tempValue.equals("") && !tempValue.contains("-")) {
                                tempValue = "+" + tempValue;
                            }
                        } else if (columnRealName.equals("code")) {
                            if (StaticDataController.isAShareCode(tempValue)) {
                                tempValue = Util.getDisplayTypeWhenAShare(tempValue) + tempValue;
                            }
                        }
                        if (tempValue != null) {
                            tempValue = tempValue.replace("(", "");
                            tempValue = tempValue.replace(")", "");
                            tempValue = tempValue.replace(" ", "");
                            tempValue = tempValue.replace(",", "");
                        }
                    }
                    rowString += "=\"" + tempValue + "\"";
                    if (i < table.getColumnCount() - 1) {
                        rowString += ",";
                    }
                }
                // System.out.println("rowString:"+rowString);
                outputWriter.write(rowString);
                outputWriter.newLine();
                row++;
            }

        } catch (IOException e) {
            // XXX Auto-generated catch block
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            // XXX Auto-generated catch block
            e.printStackTrace();
        } catch (InstantiationException e) {
            // XXX Auto-generated catch block
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            // XXX Auto-generated catch block
            e.printStackTrace();
        } catch (UnsupportedLookAndFeelException e) {
            // XXX Auto-generated catch block
            e.printStackTrace();
        } finally {
            try {
                if (outputWriter != null) {
                    outputWriter.close();
                }
                if (fileOutput != null) {
                    fileOutput.close();
                }
            } catch (IOException e) {
                // XXX Auto-generated catch block
                e.printStackTrace();
            }

        }
    }

    public void clearTempTableColumnWidth() {
        this.tempNoAutoAjustColumns = null;
    }
}
