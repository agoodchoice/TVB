package com.etnet.ui.securitylist;

import info.clearthought.layout.TableLayout;

import java.awt.Dimension;
import java.awt.Point;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.staticdata.StockInfo;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.securitylist.bean.SecurityDataAccess;
import com.etnet.ui.securitylist.bean.SecurityInfo;
import com.etnet.ui.securitylist.bean.SecurityInfoComparator;
import com.etnet.ui.translog.Util;

public class SecurityListTablePanel extends JPanel {
    SecurityListScreen screen;
    private String stockListType = "";

    // Edited by kenneth, For Security List highlight v6.9
    public void resetHighlight() {
        dataAccess.resetHighlight();
        model.fireTableDataChanged();
    }

    public void keyCodeUp(boolean upOrDown) {
        int noOfRow = getHeight() / securityTable.getRowHeight() - 1;
        JScrollBar jSB = scrollPane.getVerticalScrollBar();
        int startRow = jSB.getValue() / securityTable.getRowHeight();
        int endRow = startRow + noOfRow;
        int selectedRow = dataAccess.getHighlightRow();
        if (upOrDown) {
            dataAccess.codeUP();
            if ((selectedRow > endRow) || (selectedRow <= startRow)) {
                scrollPane.getVerticalScrollBar().setValue(dataAccess.getHighlightRow() * securityTable.getRowHeight());
            }
        } else {
            dataAccess.codeDown();
            if ((selectedRow >= endRow) || (selectedRow < startRow)) {
                scrollPane.getVerticalScrollBar().setValue(
                                                           (dataAccess.getHighlightRow() - (noOfRow))
                                                                   * securityTable.getRowHeight());
            }
        }
        repaint();
        revalidate();
        // securityListTablePanel.keyCodeUp(upOrDown);
    }

    // End Edited

    public SecurityListTablePanel(SecurityListScreen screen) {
        this.screen = screen;
        if (screen.getFunctionViewID() == IQClient.SECURITY_LIST_ID) {
            stockListType = SecurityListScreen.STOCK_LIST;
        } else {
            stockListType = SecurityListScreen.ASHARE_STOCK_LIST;
        }
        createGUI();
        dataInit();
    }

    IQTable securityTable = new IQTable(4, 30);
    IQScrollPane scrollPane = new IQScrollPane();

    SecurityListTableModel model = null;
    SecurityListTableCellRender renderer = new SecurityListTableCellRender();
    SecurityListTableHeaderRender headerRenderer = new SecurityListTableHeaderRender();
    SecurityDataAccess dataAccess = new SecurityDataAccess();

    public void createGUI() {
        model = new SecurityListTableModel(stockListType);
        double[][] size = { { TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(scrollPane, "0,0");

        scrollPane.getViewport().add(securityTable);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, new JLabel());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        securityTable.setModel(model);
        securityTable.setBaseRowHeight(25);
        securityTable.setDefaultRenderer(Object.class, renderer);
        // securityTable.setRowSelectionAllowed(false);
        securityTable.setShowGrid(false);
        securityTable.setIntercellSpacing(new Dimension(0, 0));
        securityTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    JTable sortTable = (JTable) e.getSource();
                    int row = sortTable.rowAtPoint(new Point(e.getX(), e.getY()));
                    Point p = new Point(e.getX(), e.getY());
                    int columnIndex = sortTable.columnAtPoint(p);
                    if (columnIndex == 0 || columnIndex == 1 || columnIndex == 2 || row >= 0) {
                        SecurityInfo info = dataAccess.getData(row);
                        if (info != null) {
                            Integer screenID = 0;
                            if (stockListType.equals(SecurityListScreen.ASHARE_STOCK_LIST)) {
                                screenID = IQClient.SH_ASHARES_QUOTE_ID;
                            } else {
                                screenID = IQClient.SINGLE_QUOTE_ID;
                            }
                            IQClient.getInstance().getIqController()
                                    .userPressedMenuitem(screenID, IQController.putCode(screenID, info.getCode()));
                        }
                    }
                } else {
                    dataAccess.doMouseClick(((JTable) e.getSource()).rowAtPoint(new Point(e.getX(), e.getY())));
                    repaint();
                    revalidate();

                }
            }
        });
        // Added By Kenneth, For Security List Highlight, v6.9
        securityTable.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                case KeyEvent.VK_UP:
                    keyCodeUp(true);
                    break;
                case KeyEvent.VK_LEFT:
                    keyCodeUp(true);
                    break;
                case KeyEvent.VK_DOWN:
                    keyCodeUp(false);
                    break;
                case KeyEvent.VK_RIGHT:
                    keyCodeUp(false);
                    break;
                case KeyEvent.VK_ENTER:
                    linkToSingleQuotion();
                    break;
                default:
                    break;
                }
            }
        });
        // End Added
        setTableColumnWidth();

        JTableHeader th = securityTable.getTableHeader();
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(headerRenderer);
        th.addMouseListener(new SortColumnListener(securityTable));
    }

    private void setTableColumnWidth() {
        Util.setColumnWidth(securityTable, new int[] { 94, 280, 215, 281 });
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setTableFocusable(boolean isFocusable) {
        securityTable.setFocusable(isFocusable);
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                query();
                setScrollBarToTop();
            } else {
                dataAccess.clearData();
            }
        }
    }

    private void update(List<SecurityInfo> dataList) {
        if (dataList != null) {
            dataAccess.updateData(dataList);
            model.setDataRow(dataAccess.getDataList().size());
            dataAccess.reOrder();
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    model.fireTableDataChanged();
                    model.fireTableRowsUpdated(-1, -1);
                    setTableColumnWidth();
                }
            });
        } else {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    model.fireTableDataChanged();
                }
            });
        }
    }

    public void query() {
        Thread t = new Thread(new Runnable() {
            public void run() {
                query(screen.getTopPanel().getQueryStr(), screen.getTopPanel().getFilterTypeList(), screen
                        .getTopPanel().getIndustryCode(), screen.getTopPanel().getTabPanel().getSelectedIndex());
            }
        });
        t.start();
    }

    public void query(String filterStr, List<Integer> filterTypeList, String industryCode, int selectIndex) {
        List<SecurityInfo> resultList = new ArrayList<SecurityInfo>();
        boolean isNeedFilterIndustry = filterTypeList == null ? false : filterTypeList
                .contains(DataLoadScreen.SEC_TYPE_STOCK);

        Map<String, StockInfo> allSecMap = null;
        if (stockListType.equals(SecurityListScreen.STOCK_LIST)) {
            allSecMap = StaticDataController.getStockInfoMap();
        } else {
            if (selectIndex == 1) {
                allSecMap = StaticDataController.getSZShareStockInfoMap();
            } else {
                allSecMap = StaticDataController.getSHShareStockInfoMap();
            }
        }
        Iterator<String> codes = allSecMap.keySet().iterator();
        while (codes.hasNext()) {
            String code = codes.next();
            StockInfo stockInfo = allSecMap.get(code);
            String tempCode = Util.getDisCode(code);
            if (fitFilterStr(tempCode, stockInfo, filterStr) && fitFilterSecType(stockInfo, filterTypeList)) {
                if (isNeedFilterIndustry) {
                    if (fitFilterIndustryCode(stockInfo, industryCode, code)) {
                        resultList.add(getSecurityInfo(code, stockInfo));
                    }
                } else {
                    resultList.add(getSecurityInfo(code, stockInfo));
                }
            }
        }
        update(resultList);
        resetHighlight();
    }

    private boolean fitFilterStr(String code, StockInfo stockInfo, String filterStr) {
        if (filterStr == null || filterStr.equals("")) {
            return true;
        }
        // code is integer, need convert to 5 digit String
        // Edit by Stephen
        return (Util.formatCode(code).contains(filterStr)
                || (stockInfo.getEnName() == null ? false : stockInfo.getEnName().contains(filterStr))
                || (stockInfo.getScName() == null ? false : stockInfo.getScName().contains(filterStr)) || (stockInfo
                .getTcName() == null ? false : stockInfo.getTcName().contains(filterStr)));
    }

    private boolean fitFilterSecType(StockInfo stockInfo, List<Integer> filterTypeList) {
        if (filterTypeList == null) {
            return true;
        }
        if (filterTypeList.size() == 0) {
            return false;
        }
        return filterTypeList.contains(stockInfo.getType());
    }

    private boolean fitFilterIndustryCode(StockInfo stockInfo, String filterIndustryCode, String code) {
        if (!isStockType(stockInfo.getType())) {
            return true;
        }
        if (filterIndustryCode == null || filterIndustryCode.equals("")) {
            return true;
        }
        String industryCode = stockInfo.getIndustryCode();
        if (industryCode == null) {
            industryCode = StaticDataController.getAShareIndustryCode(code);
        }
        return filterIndustryCode.equals(industryCode);
    }

    public void dataInit() {
        model.setDataAccess(dataAccess);
        headerRenderer.setDataAccess(dataAccess);
        renderer.setDataAccess(dataAccess);
    }

    private SecurityInfo getSecurityInfo(String code, StockInfo stockInfo) {
        SecurityInfo result = new SecurityInfo();
        result.setCode(code);
        if (stockListType.equals(SecurityListScreen.STOCK_LIST)) {
            result.setIndustryCode(stockInfo.getIndustryCode());
        } else {
            result.setIndustryCode(StaticDataController.getAShareIndustryCode(code));
        }
        return result;
    }

    private boolean isStockType(int type) {
        return screen.getTopPanel().isStockType(type);
    }

    public static void main(String[] args) {
        Util.testPanel(new SecurityListTablePanel(null), 890, 555);
    }

    public void linkToSingleQuotion() {
        int row = securityTable.getSelectedRow();
        if (row >= 0) {
            SecurityInfo info = dataAccess.getData(row);
            if (info != null) {
                Integer screenID = 0;
                if (stockListType.equals(SecurityListScreen.ASHARE_STOCK_LIST)) {
                    screenID = IQClient.SH_ASHARES_QUOTE_ID;
                } else {
                    screenID = IQClient.SINGLE_QUOTE_ID;
                }
                IQClient.getInstance().getIqController().userPressedMenuitem(
                                                                             screenID,
                                                                             IQController.putCode(screenID, info
                                                                                     .getCode()));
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
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    doMouseClick(columnModelIndex);
                    m_table.getTableHeader().repaint();
                }
            });
        }
    }

    private void doMouseClick(int columnIndex) {
        int oldOrder = dataAccess.getOrder();
        int newOrder = -1;
        switch (columnIndex) {
        case 0:
            newOrder = SecurityInfoComparator.ORDERBY_CODE;
            break;
        case 1:
            newOrder = SecurityInfoComparator.ORDERBY_ENNAME;
            break;
        case 2:
            newOrder = SecurityInfoComparator.ORDERBY_SCNAME;
            break;
        case 3:
            newOrder = SecurityInfoComparator.ORDERBY_INDUSTRY;
            break;
        }

        if (newOrder != -1) {
            if (newOrder == oldOrder) {
                dataAccess.setAsc(!dataAccess.isAsc());
            } else {
                dataAccess.setOrder(newOrder);
                dataAccess.setAsc(true);
            }
            dataAccess.reOrder();
            model.fireTableDataChanged();
        }
    }

    public void setColor() {
        renderer.setColor();
        headerRenderer.setColor();
    }

    public void setFont() {
        renderer.setFont();
        headerRenderer.setFont();
    }

    public void setText() {
        model.setText();
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                model.fireTableDataChanged();
            }
        });
    }

    public void setScrollBarToTop() {
        scrollPane.getVerticalScrollBar().setValue(0);
    }

    public IQScrollPane getScrollPane() {
        return scrollPane;
    }
}
