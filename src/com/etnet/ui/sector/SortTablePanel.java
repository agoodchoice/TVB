package com.etnet.ui.sector;

import static com.etnet.client.StaticConst.SCREENOPTION_NEWS_ETNETNEWS;
import static com.etnet.client.StaticConst.SCREENPARAM_OPTION;
import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Dimension;
import java.awt.Point;
import java.awt.event.AdjustmentEvent;
import java.awt.event.AdjustmentListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.Vector;

import javax.swing.BoundedRangeModel;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.SortStruct;
import com.etnet.storage.struct.sortedstruct.SortFieldInfo;
import com.etnet.storage.struct.sortedstruct.SortOrder;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.sector.bean.StockDataAccess;
import com.etnet.ui.sector.bean.StockInfo;
import com.etnet.ui.sector.bean.StockInfoComparator;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.SectorUtil;

/**
 * 2010-05-05 Rockyo, To Improve Jtable performance 2010-05-27 Rockyo, Fixed a bug. when data-sort happens in the table
 * the whole table should be updated.
 */

public class SortTablePanel extends JPanel {

    Vector<String> fieldIds = new Vector<String>();
    Vector<String> sortFieldIds = new Vector<String>();
    public IQScrollPane sortTablePane = new IQScrollPane();
    IQTable sortTable = new IQTable();
    StockDataAccess dataAccess = new StockDataAccess();
    JScrollBar bar;
    SortTableModel model;
    SortTableRenderer renderer;
    SortHeaderTableRenderer headRenderer;

    boolean isNeedSort = true;
    Set<Integer> rowSet = new TreeSet<Integer>();

    boolean isNeedUPdatedinSwing = true;
    long previousTimeStamp = 0;
    long updatedTimes = 0;
    private boolean isNeedupdate = true;

    private boolean isFilterEnabled = false;
    private List<String> filters = new ArrayList<String>();
    double autoResizeRatio = IQController.monitorRatio;

    private String sortTableType = "";
    private java.util.Timer timer = new java.util.Timer();
    private java.util.TimerTask task = new java.util.TimerTask() {
        public void run() {
            updaterowsInTableWtihTimer();
        }
    };

    private IndustryConstituentsPanel industryConstituentsPanel;

    public SortTablePanel(String type, IndustryConstituentsPanel industryConstituentsPanel) {
        this(type);
        this.industryConstituentsPanel = industryConstituentsPanel;
    }

    public SortTablePanel(String type) {
        sortTableType = type;
        fieldIds.add(ResManager.getFieldID("code"));
        fieldIds.add(ResManager.getFieldID("nameEng"));
        fieldIds.add(ResManager.getFieldID("nameSChi"));
        fieldIds.add(ResManager.getFieldID("nameTChi"));
        fieldIds.add(ResManager.getFieldID("nominal"));
        fieldIds.add(ResManager.getFieldID("change"));
        fieldIds.add(ResManager.getFieldID("perChange"));
        fieldIds.add(ResManager.getFieldID("buySellTurnoverRatioBar"));
        fieldIds.add(ResManager.getFieldID("high"));
        fieldIds.add(ResManager.getFieldID("low"));
        fieldIds.add(ResManager.getFieldID("turnover"));
        if (type.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE)) {
            fieldIds.add(ResManager.getFieldID("PERatio"));
            fieldIds.add(ResManager.getFieldID("prefixGBName"));
        } else if (type.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)) {
            fieldIds.add(ResManager.getFieldID("stockConnect"));
            fieldIds.add(ResManager.getFieldID("S_SZ_ProfInvestor"));
            
            
            fieldIds.add(ResManager.getFieldID("PERatio"));
            fieldIds.add(ResManager.getFieldID("prefixGBName"));
        } else {
            fieldIds.add(ResManager.getFieldID("52WkHigh"));
            fieldIds.add(ResManager.getFieldID("52WkLow"));
            fieldIds.add(ResManager.getFieldID("marketCap"));
            fieldIds.add(ResManager.getFieldID("PERatio"));
        }
        createGUI();

        if (filters.size() == 0) {
            if (sortTableType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)) {
                // 319 is the stock connect type.only C,E or Empty,It needs C or E types
                filters.add("319=E|319=C");
            } else {
                filters.add("1 @ cs");// filter condition is provided by SS side for China Stock.
            }
        }
    }

    public void createGUI() {

        model = new SortTableModel(sortTableType);
        renderer = new SortTableRenderer(sortTableType);
        headRenderer = new SortHeaderTableRenderer(sortTableType);

        double[][] size = { { UnResizableTableLayout.FILL }, { UnResizableTableLayout.FILL } };
        this.setLayout(new UnResizableTableLayout(size));
        this.add(sortTablePane, "0,0");
        renderer.setDataAccess(dataAccess);
        model.setDataAccess(dataAccess);
        headRenderer.setDataAccess(dataAccess);

        sortTablePane.getViewport().add(sortTable);
        sortTable.setModel(model);

        //        sortTable.setRowHeight(22);
        sortTable.setRowHeight((int) (22 * autoResizeRatio));
        sortTable.setDefaultRenderer(Object.class, renderer);
        sortTable.setRowSelectionAllowed(false);
        sortTable.setShowGrid(false);
        sortTable.setIntercellSpacing(new Dimension(0, 0));

        sortTablePane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, new JLabel());
        sortTablePane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        sortTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        sortTablePane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        JTableHeader th = sortTable.getTableHeader();
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(headRenderer);
        th.addMouseListener(new SortColumnListener(sortTable));

        /* only use for adjust layout */
        // th.setResizingAllowed(true);
        // sortTable.setShowGrid(false);
        // sortTable.setIntercellSpacing(new Dimension(1, 1));
        // sortTable.setBackground(Color.RED);
        bar = sortTablePane.getVerticalScrollBar();
        bar.addAdjustmentListener(new AdjustmentListener() {
            public void adjustmentValueChanged(AdjustmentEvent e) {
                if (outterPanel.isActive()) {
                    int startIndex = Math.round((float) model.getRowCount() * e.getValue() / bar.getMaximum());
                    BoundedRangeModel barModel = bar.getModel();
                    int endIndex = Math.round((float) model.getRowCount() * (e.getValue() + barModel.getExtent())
                            / bar.getMaximum()) - 1;
                    rollbar(startIndex, endIndex);
                }
            }
        });
        sortTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                Point p = new Point(e.getX(), e.getY());
                int columnIndex = sortTable.columnAtPoint(p);
                int row = sortTable.getSelectedRow();
                StockInfo info = dataAccess.getData(row);
                if (info != null) {
                    if (columnIndex == 11
                            || (columnIndex == 9 && sortTableType
                                    .equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE))) {
                        TableColumn column = sortTable.getColumn(sortTable.getColumnName(columnIndex));
                        int selectedColumnWidth = column.getWidth();
                        TableColumnModel colModel = sortTable.getColumnModel();
                        int countWidth = 0;
                        for (int i = 0; i < colModel.getColumnCount(); i++) {
                            int columnWidth = colModel.getColumn(i).getWidth();
                            if (i < columnIndex)
                                countWidth += columnWidth;
                        }
                        double ratio = (p.getX() - countWidth) / selectedColumnWidth;
                        int imageIndex = renderer.getClickedImage(ratio);
                        if (imageIndex != -1) {
                            if (imageIndex == 0) {
                                Map map = IQController.putCode(IQClient.NEWS_ID, info.getCode());
                                map.put(SCREENPARAM_OPTION, SCREENOPTION_NEWS_ETNETNEWS);
                                IQController.getInstance().userPressedMenuitem(IQClient.NEWS_ID, map);
                            } else if (imageIndex == 1) {
                                IQController.getInstance().userPressedMenuitem(
                                                                               IQClient.CHART_ID,
                                                                               IQController.putCode(IQClient.CHART_ID,
                                                                                                    info.getCode()));
                            } else if (imageIndex == 2) {
                                Integer funcId;
                                String code = info.getCode();
                                if (sortTableType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)
                                        || (sortTableType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE))) {
                                    funcId = IQClient.SH_ASHARES_COMP_INFO_ID;
                                    code = Util.getDisCode(code);
                                } else {
                                    funcId = IQClient.COMPANY_INFO_ID;
                                }
                                IQController.getInstance().userPressedMenuitem(funcId,
                                                                               IQController.putCode(funcId, code));
                            }
                            return;
                        }
                    }

                    if (e.getClickCount() == 2) {
                        int col = sortTable.getSelectedColumn();
                        if (col == 0 || col == 1) {
                            // if (info != null) {
                            IQController iqcController = IQController.getInstance();
                            int iqMode = iqcController.getIQMode();
                            Integer funcId;

                            if (iqMode == IQClient.FIQ_MODE) {
                                if (sortTableType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)
                                        || (sortTableType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE))) {
                                    funcId = IQClient.SH_ASHARES_QUOTE_ID;
                                } else {
                                    funcId = IQClient.SINGLE_QUOTE_ID;
                                }
                            } else {
                                funcId = IQClient.MED_SINGLE_QUOTE_ID;
                            }
                            IQClient.getInstance().getIqController().userPressedMenuitem(
                                                                                         funcId,
                                                                                         IQController
                                                                                                 .putCode(funcId, info
                                                                                                         .getCode()));
                            // }
                            return;
                        }
                    }
                    // if (info != null) {
                    String code = info.getCode();
                    if (code.equals(dataAccess.getHighlightCode())) {
                        dataAccess.setHighlightCode(null);
                    } else
                        dataAccess.setHighlightCode(code);
                    model.fireTableDataChanged();
                    // }
                }
            }
        });

        setTableColumnWidth();
    }

    private void setTableColumnWidth() {
        if (sortTableType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE)) {
            Util.setColumnWidthbyRatio(sortTable, new int[] { 70, 123, 75, 65, 75, 75, 75, 75, 85, 69 },
                                       autoResizeRatio);

            //            Util.setColumnWidth(sortTable, new int[] { 70, 123, 75, 65, 75, 75, 75, 75, 85, 69 });
        } else if (sortTableType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)) {
            Util.setColumnWidthbyRatio(sortTable, new int[] { 70, 115, 75, 65, 75, 120, 75, 70, 75, 75, 85, 64 },
                                       autoResizeRatio);

            //            Util.setColumnWidth(sortTable, new int[] { 70, 115, 75, 65, 75, 118, 75, 70, 75, 75, 85, 64 });
        } else {
            Util.setColumnWidthbyRatio(sortTable, new int[] { 50, 145, 75, 65, 75, 120, 75, 75, 75, 75, 85, 64 },
                                       autoResizeRatio);
            //            Util.setColumnWidth(sortTable, new int[] { 50, 145, 75, 65, 75, 118, 75, 75, 75, 75, 85, 64 });
        }
    }

    OutterPanel outterPanel;

    public OutterPanel getOutterPanel() {
        return outterPanel;
    }

    public void setOutterPanel(OutterPanel outterPanel) {
        this.outterPanel = outterPanel;
    }

    int seqNo = -1;
    int cacheRecordNumber = 50;

    public int getCacheRecordNumber() {
        return cacheRecordNumber;
    }

    public void setCacheRecordNumber(int cacheRecordNumber) {
        this.cacheRecordNumber = cacheRecordNumber;
    }

    public void setCacheRecordDefaultNumber() {
        this.cacheRecordNumber = 50;
    }

    String queryStr;
    String reqNo;

    public String getReqNo() {
        return reqNo;
    }

    public void setReqNo(String reqNo) {
        this.reqNo = reqNo;
    }

    private void rollbar(final int startIndex, final int endIndex) {
        if (endIndex > (dataAccess.getStartIndex() + cacheRecordNumber - 1) || startIndex < dataAccess.getStartIndex()) {
            if (seqNo != -1 && dataAccess.getDataList().size() != 0) {
                int newstartIndex = startIndex - 20;
                if (newstartIndex < 0)
                    newstartIndex = 0;

                cacheRecordNumber = endIndex - startIndex + 40;

                if (cacheRecordNumber > 100) {
                    cacheRecordNumber = 100;
                }
                List<String> tempFilter;
                SortOrder sortOrder = new SortOrder();
                
                if (dataAccess.getOrder() == StockInfoComparator.ORDERBY_NAME
                        && (sortTableType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE) || sortTableType
                                .equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE))) {
                    sortOrder.addOrder(new SortFieldInfo(ResManager.getFieldID("prefixGBName"), getAscStr()));
                }
                
                sortOrder.addOrder(new SortFieldInfo(getSortFieldId(dataAccess.getOrder()), getAscStr()));
                
                if (dataAccess.getOrder() == StockInfoComparator.ORDERBY_STOCKCONNECTTYPE
                        && sortTableType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)) {
                    sortOrder.addOrder(new SortFieldInfo(ResManager.getFieldID("S_SZ_ProfInvestor"), getAscStr()));
                }
                
                if (!isFilterEnabled) {
                    tempFilter = new ArrayList<String>();
                } else {
                    tempFilter = filters;
                }
                
                
                seqNo = outterPanel.getScreen().getCommandController().subscribeCodeSorting(reqNo, seqNo, queryStr,
                                                                                            sortOrder, tempFilter,
                                                                                            newstartIndex,
                                                                                            cacheRecordNumber,
                                                                                            outterPanel.getScreen());

                dataAccess.setStartIndex(newstartIndex);
            }
        }
    }

    // To improve the performance, try to update rows in the table as less as possible.
    public synchronized void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        if (obj instanceof SortStruct) {
            // System.err.println("SortTablePanel-->SortStruct");
            final SortStruct struct = (SortStruct) obj;
            List<String> codeList = struct.getList();
            int seqIndata = struct.getSeqNo();
            final int dataRow = struct.getListSize();
            // System.err.println("update....seqIndata=" + seqIndata + "\t seqNo=" + seqNo);

            if (seqIndata != this.seqNo) {
                return;
            }

            if (codeList != null) {
                requestData(codeList, dataRow);
            }
        }
        if (obj instanceof QuoteQueue) {
            QuoteQueue queue = (QuoteQueue) obj;
            final boolean isSnapshot = queue.isSnapShot();
            if (queue.size() < 1) {
                return;
            }
            synchronized (dataAccess) {
                isNeedSort = dataAccess.updateData(queue, rowSet);
                long currentTimeStamp = System.currentTimeMillis();
                long escaptedTime = currentTimeStamp - previousTimeStamp;
                if (escaptedTime < 500) {
                    // task.cancel();
                    updatedTimes += 1;
                    if (isNeedupdate) {
                        // System.err.println("  timer.schedule");
                        timer.schedule(task, 0, 600);
                        // timer.cancel();
                        isNeedupdate = false;
                    }

                    if (rowSet.size() < 15) {
                        return;
                    }

                    updatedTimes = 0;
                    previousTimeStamp = currentTimeStamp;

                } else {
                    updatedTimes = 0;
                    previousTimeStamp = currentTimeStamp;

                }
                if (rowSet.size() < 1) {
                    return;
                }
            }
            updaterowsInTable(isSnapshot);
        }
    }

    private void requestData(List<String> codeList, final int dataRow) {
        List<String>[] codeArray = dataAccess.changeCodeList(codeList);
        if (codeArray != null) {
            List<String> removeList = codeArray[0];
            List<String> addList = codeArray[1];
            if (removeList != null && removeList.size() > 0) {
                outterPanel.getScreen().getCommandController().unSubscribeCode(removeList, fieldIds,
                                                                               outterPanel.getScreen());

            }
            if (addList != null && addList.size() > 0) {
                outterPanel.getScreen().getCommandController()
                        .subscribeCode(addList, fieldIds, outterPanel.getScreen());
            }

            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    synchronized (dataAccess) {
                        model.setDataRow(dataRow);
                        model.fireTableDataChanged();
                    }
                }
            });
        }
    }

    public void updaterowsInTable(final boolean isSnapshot) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                synchronized (dataAccess) {
                    if (isNeedSort && dataAccess.generalSort.isChangedIndex) {
                        int firstRow = dataAccess.getStartIndex() + dataAccess.generalSort.minChangedIndex;
                        int lastRow = dataAccess.getStartIndex() + dataAccess.generalSort.maxChangedIndex;
                        model.fireTableRowsInserted(firstRow, lastRow);
                    } else {
                        Iterator it = rowSet.iterator();
                        for (; it.hasNext();) {
                            Integer rowInArray = (Integer) it.next();
                            if (rowInArray != null) {
                                int rowInTable = rowInArray.intValue() + dataAccess.getStartIndex();
                                model.fireTableRowsUpdated(rowInTable, rowInTable);
                            }
                        }
                    }
                    if (isSnapshot) {
                        model.fireTableDataChanged();
                    }
                    rowSet.clear();
                    isNeedUPdatedinSwing = true;
                }
            }
        });

    }

    public void updaterowsInTableWtihTimer() {
        boolean isneedRunTask = false;
        synchronized (dataAccess) {

            long currentTimeStamp = System.currentTimeMillis();
            long escaptedTime = currentTimeStamp - previousTimeStamp;

            // System.err.println("escaptedTime in Sector =" + escaptedTime +"\t rowSet.size()=" + rowSet.size() +
            // "\tupdatedTimes=" + updatedTimes);
            // to fix bugID=13833
            if (escaptedTime > 500 && updatedTimes > 0 && rowSet.size() > 0) {

                isneedRunTask = true;

                previousTimeStamp = currentTimeStamp;
                updatedTimes = 0;
            }
        }

        if (isneedRunTask == true) {
            // System.err.println("invoke updaterowsInTable in Timer ");
            updaterowsInTable(true);
        }
    }

    public void clearData() {
        dataAccess.clearData();
        bar.setValue(0);
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                setCacheRecordDefaultNumber();
                List<String> tempFilter;
                SortOrder sortOrder = new SortOrder();
                if (dataAccess.getOrder() == StockInfoComparator.ORDERBY_NAME
                        && (sortTableType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE) || sortTableType
                                .equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE))) {
                    sortOrder.addOrder(new SortFieldInfo(ResManager.getFieldID("prefixGBName"), getAscStr()));
                }
                
                sortOrder.addOrder(new SortFieldInfo(getSortFieldId(dataAccess.getOrder()), getAscStr()));
                
                if (dataAccess.getOrder() == StockInfoComparator.ORDERBY_STOCKCONNECTTYPE
                        && sortTableType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)) {
                    sortOrder.addOrder(new SortFieldInfo(ResManager.getFieldID("S_SZ_ProfInvestor"), getAscStr()));
                }
                
                if (!isFilterEnabled) {
                    tempFilter = new ArrayList<String>();
                } else {
                    tempFilter = filters;
                }
                seqNo = outterPanel.getScreen().getCommandController().subscribeCodeSorting(reqNo, -1, queryStr,
                                                                                            sortOrder, tempFilter, 0,
                                                                                            cacheRecordNumber,
                                                                                            outterPanel.getScreen());
                bar.setValue(0);
            } else {
                // bar.setValue(0);
                // bar.setMaximum(0);
                dataAccess.setHighlightCode(null);
                List<String>[] codeList = dataAccess.changeCodeList(new ArrayList());

                if (codeList != null && codeList[0].size() > 0) {
                    outterPanel.getScreen().getCommandController().unSubscribeCode(codeList[0], fieldIds,
                                                                                   outterPanel.getScreen());
                }

                // step2: to unsubscribe the Sort request
                if (seqNo != -1) {
                    String fieldId = getSortFieldId(dataAccess.getOrder());
                    if (dataAccess.getOrder() == StockInfoComparator.ORDERBY_NAME
                            && (sortTableType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE) || sortTableType
                                    .equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE))) {
                        fieldId = ResManager.getFieldID("prefixGBName");
                    }
                    outterPanel.getScreen().getCommandController().unSubscribeCodeSorting(reqNo, seqNo, fieldId,
                                                                                          outterPanel.getScreen());
                    seqNo = -1;
                }
                this.clearData();
            }
        }
    }

    private String getAscStr() {
        if (dataAccess.isAsc())
            return "A";
        else
            return "D";
    }

    public int getAllStockNo() {
        return model.getDataRow();
    }

    public void setAllStockNo(int allStockNo) {
        model.setDataRow(allStockNo);
    }

    private String getSortFieldId(int order) {
        return sortFieldIds.get(order);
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

    public void setOrder(int order) {
        dataAccess.setOrder(order);
    }

    public void setAsc(boolean isAsc) {
        dataAccess.setAsc(isAsc);
    }

    private synchronized void doMouseClick(int columnIndex) {
        int oldOrder = dataAccess.getOrder();
        int newOrder = -1;
        String sortTableType = SortTablePanel.this.getSortTableType();
        boolean newAsc = false;
        switch (columnIndex) {
        case 0:
            newAsc = true;
            newOrder = StockInfoComparator.ORDERBY_CODE;
            break;
        case 1:
            newAsc = true;
            newOrder = StockInfoComparator.ORDERBY_NAME;
            break;
        case 2:
            newOrder = StockInfoComparator.ORDERBY_NOMINAL;
            break;
        case 3:
            newOrder = StockInfoComparator.ORDERBY_STOCKCHANGE;
            break;
        case 4:
            newOrder = StockInfoComparator.ORDERBY_STOCKCHANGEPERCENT;
            break;
        case 5:
            if (sortTableType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE)) {
                newOrder = StockInfoComparator.ORDERBY_TURNOVER;
                break;
            } else {
                return;
            }
        case 6:
            if (sortTableType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE)) {
                newOrder = StockInfoComparator.ORDERBY_HIGHNOMINAL;
                break;
            } else {
                newOrder = StockInfoComparator.ORDERBY_TURNOVER;
                break;
            }
        case 7:
            if (sortTableType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE)) {
                newAsc = true;
                newOrder = StockInfoComparator.ORDERBY_LOWNOMINAL;
                break;
            } else if (sortTableType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)) {
                newOrder = StockInfoComparator.ORDERBY_STOCKCONNECTTYPE;
                break;
            } else {
                newOrder = StockInfoComparator.ORDERBY_HIGHNOMINAL;
                break;
            }
        case 8:
            if (sortTableType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE)) {
                newOrder = StockInfoComparator.ORDERBY_PERATIO;
                break;
            } else if (sortTableType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)) {
                newOrder = StockInfoComparator.ORDERBY_HIGHNOMINAL;
                break;
            } else {
                newAsc = true;
                newOrder = StockInfoComparator.ORDERBY_LOWNOMINAL;
                break;
            }
        case 9:
            if (sortTableType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE)) {
                return;
            } else if (sortTableType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)) {
                newOrder = StockInfoComparator.ORDERBY_LOWNOMINAL;
                break;
            } else {
                newOrder = StockInfoComparator.ORDERBY_MARKETCAP;
                break;
            }
        case 10:
            newOrder = StockInfoComparator.ORDERBY_PERATIO;
            break;
        case 11:
            break;
        }
        if (newOrder != -1) {
            if (newOrder == oldOrder) {
                dataAccess.setAsc(!dataAccess.isAsc());
            } else {
                dataAccess.setOrder(newOrder);
                dataAccess.setAsc(newAsc);
            }
            if (seqNo != -1) {
                String field = sortFieldIds.get(oldOrder);
                if (oldOrder == StockInfoComparator.ORDERBY_NAME
                        && (sortTableType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE) || sortTableType
                                .equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE))) {
                    field = ResManager.getFieldID("prefixGBName");
                }
                outterPanel.getScreen().getCommandController().unSubscribeCodeSorting(reqNo, seqNo, field,
                                                                                      outterPanel.getScreen());
                seqNo = -1;

                List<String>[] codeList = dataAccess.changeCodeList(new ArrayList());
                if (codeList[0] != null && codeList[0].size() > 0) {
                    outterPanel.getScreen().getCommandController().unSubscribeCode(codeList[0], fieldIds,
                                                                                   outterPanel.getScreen());
                }
            }

            SortOrder sortOrder = new SortOrder();
            List<String> tempFileter = null;
            if (newOrder == StockInfoComparator.ORDERBY_NAME
                    && (sortTableType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE) || sortTableType
                            .equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE))) {
                sortOrder.addOrder(new SortFieldInfo(ResManager.getFieldID("prefixGBName"), getAscStr()));
            }
            
            sortOrder.addOrder(new SortFieldInfo(getSortFieldId(dataAccess.getOrder()), getAscStr()));
            
            if (dataAccess.getOrder() == StockInfoComparator.ORDERBY_STOCKCONNECTTYPE
                    && sortTableType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)) {
                sortOrder.addOrder(new SortFieldInfo(ResManager.getFieldID("S_SZ_ProfInvestor"), getAscStr()));
            }
            
            
            if (!isFilterEnabled) {
                tempFileter = new ArrayList<String>();

            } else {
                tempFileter = filters;

            }
            seqNo = outterPanel.getScreen().getCommandController().subscribeCodeSorting(reqNo, -1, queryStr, sortOrder,
                                                                                        tempFileter, 0,
                                                                                        cacheRecordNumber,
                                                                                        outterPanel.getScreen());

            dataAccess.setStartIndex(0);
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    bar.setValue(0);
                    model.fireTableRowsUpdated(-1, -1);
                    setTableColumnWidth();
                    if (!SortTablePanel.this.getSortTableType()
                            .equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE)) {
                        setTableColumnLength((int) (118 * autoResizeRatio));
                        //                        setTableColumjnLength(118);
                        if (industryConstituentsPanel != null
                                && SortTablePanel.this.getSortTableType()
                                        .equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)) {
                            if (industryConstituentsPanel.currSelectedSecTypeLb == industryConstituentsPanel.allSzStockLinkLb
                                    || industryConstituentsPanel.currSelectedSecTypeLb == industryConstituentsPanel.szHkStockLinkLb) {
                                setTableColumnLength(0);
                            }
                        }
                    }

                }
            });
        }
    }

    public void setQueryStr(String queryStr) {
        this.queryStr = queryStr;
    }

    public void setColor() {
        renderer.setColor();
        headRenderer.setColor();
        sortTablePane.getViewport().setBackground(ResManager.getColor("BackgroundColour"));
        if (dataAccess.getDataList().size() > 0)
            model.fireTableDataChanged();

        sortTable.getTableHeader().setBackground(ResManager.getColor("BackgroundColour"));
    }

    public void setFont() {
        renderer.setFont();
        headRenderer.setFont();
    }

    public void setText() {
        model.setText();
        renderer.setText();
        setTableColumnWidth();
        boolean oldActive = this.isActive;
        if (this.isActive)
            this.setActive(false);
        sortFieldIds.clear();
        sortFieldIds.add(ResManager.getFieldID("code"));
        sortFieldIds.add(ResManager.getFieldID("nominal"));
        sortFieldIds.add(ResManager.getFieldID("change"));
        sortFieldIds.add(ResManager.getFieldID("perChange"));
        sortFieldIds.add(ResManager.getFieldID("turnover"));
        sortFieldIds.add(ResManager.getFieldID("high"));
        sortFieldIds.add(ResManager.getFieldID("low"));
        sortFieldIds.add(ResManager.getFieldID("marketCap"));
        sortFieldIds.add(ResManager.getFieldID("PERatio"));
        if (ResManager.getLanguage() == ResManager.ENG) {
            sortFieldIds.add(StaticConst.FIELDID_NAMEENG);
        } else if (ResManager.getLanguage() == ResManager.SC) {
            sortFieldIds.add(StaticConst.FIELDID_NAMESCHI);
        } else if (ResManager.getLanguage() == ResManager.TC) {
            sortFieldIds.add(StaticConst.FIELDID_NAMETCHI);
        }
        sortFieldIds.add(ResManager.getFieldID("stockConnect"));
        
        

        if (oldActive)
            this.setActive(true);
    }

    public void setHighlightCode(String highlightCode) {
        if ((dataAccess != null)) {
            dataAccess.setHighlightCode(highlightCode);
        }
    }

    public StockDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(StockDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public boolean isFilterEnabled() {
        return isFilterEnabled;
    }

    public void setFilterEnabled(boolean isFilterEnabled) {
        this.isFilterEnabled = isFilterEnabled;
    }

    public SortTableModel getModel() {
        return model;
    }

    public void setModel(SortTableModel model) {
        this.model = model;
    }

    public String getSortTableType() {
        return sortTableType;
    }

    public void setTableColumnLength(int length) {
        SectorUtil.getInstance().setTableColumnLength(length, sortTable);
    }

}
