package com.etnet.ui.ashare.sector.panel;

import static com.etnet.client.StaticConst.SCREENOPTION_NEWS_ETNETNEWS;
import static com.etnet.client.StaticConst.SCREENPARAM_OPTION;
import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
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

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.SortStruct;
import com.etnet.storage.struct.sortedstruct.SortFieldInfo;
import com.etnet.storage.struct.sortedstruct.SortOrder;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.sector.screen.ShHkSectorScreen;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQAbstractTabPanel;
import com.etnet.ui.componets.IQDividLineTabbedPane;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.sector.SortHeaderTableRenderer;
import com.etnet.ui.sector.SortTableModel;
import com.etnet.ui.sector.SortTableRenderer;
import com.etnet.ui.sector.bean.StockDataAccess;
import com.etnet.ui.sector.bean.StockInfo;
import com.etnet.ui.sector.bean.StockInfoComparator;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.SectorConst;
import com.etnet.ui.util.SectorUtil;

public class RiskAlertBoardPanel extends InnerPanel {

    private Vector<String> fieldIds = new Vector<String>();
    private Vector<String> sortFieldIds = new Vector<String>();
    private IQScrollPane scrollPane = new IQScrollPane();
    private JScrollBar bar;
    private IQTable sortTable = new IQTable();
    private StockDataAccess dataAccess = new StockDataAccess();
    private SortTableModel model;
    private SortTableRenderer renderer;
    private SortHeaderTableRenderer headRenderer;
    public final static String RISK_ALERT_LIST = "risk_alert_list";
    private String sortTableType = RISK_ALERT_LIST;

    private static final String SORT_REQ_ID = "6";
    private String SORT_REQ_CODE = "9";
    // filter field =315, (1) ST, (2) *ST (3) S*ST (4) SST.
    private static final String FILTER_CONDITIONS_STR = "315=ST|315=*ST|315=S*ST|315=SST";

    private int seqNo = -1;
    private int cacheRecordNumber = 50;
    private List<String> filters = new ArrayList<String>();
    private boolean isNeedSort = true;
    private Set<Integer> rowSet = new TreeSet<Integer>();

    private long previousTimeStamp = 0;
    private long updatedTimes = 0;
    private boolean isNeedupdate = true;
    private java.util.Timer timer = new java.util.Timer();
    double autoResizeRatio = IQController.monitorRatio;
    private java.util.TimerTask task = new java.util.TimerTask() {
        public void run() {
            updaterowsInTableWtihTimer();
        }
    };

    private IQAbstractTabPanel tabPanel = new IQDividLineTabbedPane();
    private JPanel topPanel = new JPanel();

    public RiskAlertBoardPanel(Screen screen) {
        this.screen = screen;
        initFieldIds();
        createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    public void createGUI() {

        model = new SortTableModel(sortTableType);
        renderer = new SortTableRenderer(sortTableType);
        headRenderer = new SortHeaderTableRenderer(sortTableType);

        tabPanel.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                changeStockTabType();
                ((ShHkSectorScreen) screen).getPanelMapType()
                        .put(RiskAlertBoardPanel.this, tabPanel.getSelectedIndex());
            }
        });
        tabPanel.setAlign(IQAbstractTabPanel.RIGHT_ALIGNMENT);

        double width = 780d;
        double topHeight = 33d;
        double[][] topPanelSize = { { UnResizableTableLayout.FILL, 1 * autoResizeRatio },
                { 5 * autoResizeRatio, UnResizableTableLayout.FILL, 5 * autoResizeRatio } };
        //        double[][] topPanelSize = { { UnResizableTableLayout.FILL, 1 / width },
        //                { 5 / topHeight, UnResizableTableLayout.FILL, 5 / topHeight } };
        topPanel.setLayout(new UnResizableTableLayout(topPanelSize));
        topPanel.add(tabPanel, "0, 1");

        double[][] size = { { UnResizableTableLayout.FILL }, { 28 * autoResizeRatio, UnResizableTableLayout.FILL } };
        this.setLayout(new UnResizableTableLayout(size));
        this.add(topPanel, "0,0");
        this.add(scrollPane, "0,1");
        renderer.setDataAccess(dataAccess);
        model.setDataAccess(dataAccess);
        headRenderer.setDataAccess(dataAccess);

        scrollPane.getViewport().add(sortTable);
        sortTable.setModel(model);
        sortTable.setRowHeight((int) (22 * autoResizeRatio));
        //        sortTable.setRowHeight(22);
        sortTable.setDefaultRenderer(Object.class, renderer);
        sortTable.setRowSelectionAllowed(false);
        sortTable.setShowGrid(false);
        sortTable.setIntercellSpacing(new Dimension(0, 0));

        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, new JLabel());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        sortTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        JTableHeader th = sortTable.getTableHeader();
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(headRenderer);
        th.addMouseListener(new SortColumnListener(sortTable));

        bar = scrollPane.getVerticalScrollBar();
        bar.addAdjustmentListener(new AdjustmentListener() {
            public void adjustmentValueChanged(AdjustmentEvent e) {
                int startIndex = Math.round((float) model.getRowCount() * e.getValue() / bar.getMaximum());
                BoundedRangeModel barModel = bar.getModel();
                int endIndex = Math.round((float) model.getRowCount() * (e.getValue() + barModel.getExtent())
                        / bar.getMaximum()) - 1;
                rollbar(startIndex, endIndex);
            }
        });
        sortTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                Point p = new Point(e.getX(), e.getY());
                int columnIndex = sortTable.columnAtPoint(p);
                int row = sortTable.getSelectedRow();
                StockInfo info = dataAccess.getData(row);
                if (info != null) {
                    if (columnIndex == 10) {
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
                                IQController.getInstance()
                                        .userPressedMenuitem(
                                                             IQClient.SH_ASHARES_COMP_INFO_ID,
                                                             IQController.putCode(IQClient.SH_ASHARES_COMP_INFO_ID,
                                                                                  Util.getDisCode(info.getCode())));
                            }
                            return;
                        }
                    }

                    if (e.getClickCount() == 2) {
                        int col = sortTable.getSelectedColumn();
                        if (col == 0 || col == 1) {
                            IQController iqcController = IQController.getInstance();
                            int iqMode = iqcController.getIQMode();
                            int funcId;

                            if (iqMode == IQClient.FIQ_MODE) {
                                funcId = IQClient.SH_ASHARES_QUOTE_ID;
                            } else {
                                funcId = IQClient.MED_SINGLE_QUOTE_ID;
                            }
                            IQClient.getInstance().getIqController().userPressedMenuitem(
                                                                                         funcId,
                                                                                         IQController
                                                                                                 .putCode(funcId, info
                                                                                                         .getCode()));
                            return;
                        }
                    }
                    String code = info.getCode();
                    if (code.equals(dataAccess.getHighlightCode())) {
                        dataAccess.setHighlightCode(null);
                    } else
                        dataAccess.setHighlightCode(code);
                    model.fireTableDataChanged();
                }
            }
        });
        setTableColumnWidth();
    }

    public void changeTypeShOrSz() {
        if ((!AccessRightController.getInstance().isHaveSHShareAccessRight() && AccessRightController.getInstance()
                .isHaveSZShareAccessRight())
                || (AccessRightController.getInstance().isHaveSHShareAccessRight() && !AccessRightController
                        .getInstance().isHaveSZShareAccessRight())) {
            return;
        }
        tabPanel.setSelectedIndex((tabPanel.getSelectedIndex() + 1) % 2);
        changeStockTabType();
        ((ShHkSectorScreen) screen).getPanelMapType().put(RiskAlertBoardPanel.this, tabPanel.getSelectedIndex());
    }

    private void changeStockTabType() {
        dataAccess.setHighlightCode(null);
        List<String> codeList = new ArrayList<String>();
        List<StockInfo> dataList = dataAccess.getDataList();
        for (StockInfo item : dataList) {
            codeList.add(item.getCode());
        }
        if (codeList != null && codeList.size() > 0) {
            screen.getCommandController().unSubscribeCode(codeList, fieldIds, screen);
        }
        this.clearData();
        if (seqNo != -1) {
            String fieId = sortFieldIds.get(dataAccess.getOrder());
            if (dataAccess.getOrder() == StockInfoComparator.ORDERBY_NAME) {
                fieId = ResManager.getFieldID("prefixGBName");
            }
            screen.getCommandController().unSubscribeCodeSorting(SORT_REQ_ID, seqNo, fieId, screen);
            seqNo = -1;
        }
        cacheRecordNumber = 50;
        bar.setValue(0);

        SortOrder sortOrder = new SortOrder();
        if (dataAccess.getOrder() == StockInfoComparator.ORDERBY_NAME) {
            sortOrder.addOrder(new SortFieldInfo(ResManager.getFieldID("prefixGBName"), getAscStr()));
            sortOrder.addOrder(new SortFieldInfo(sortFieldIds.get(dataAccess.getOrder()), getAscStr()));
        } else {
            sortOrder.addOrder(new SortFieldInfo(sortFieldIds.get(dataAccess.getOrder()), getAscStr()));
        }
        if (tabPanel.getSelectedIndex() == SectorConst.TAB_SZ_STOCK) {
            SORT_REQ_CODE = "11";
            SectorUtil.getInstance().setTableColumnLength(0, sortTable);

        } else {
            SORT_REQ_CODE = "9";
            SectorUtil.getInstance().setTableColumnLength((int) (118 * autoResizeRatio), sortTable);
        }
        seqNo = screen.getCommandController().subscribeCodeSorting(SORT_REQ_ID, -1, SORT_REQ_CODE, sortOrder, filters,
                                                                   0, cacheRecordNumber, screen);
        model.fireTableDataChanged();
    }

    private void rollbar(final int startIndex, final int endIndex) {
        if (endIndex > (dataAccess.getStartIndex() + cacheRecordNumber - 1) || startIndex < dataAccess.getStartIndex()) {
            if (seqNo != -1 && dataAccess.getDataList().size() != 0) {
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        int newstartIndex = startIndex - 20;
                        if (newstartIndex < 0)
                            newstartIndex = 0;
                        cacheRecordNumber = endIndex - startIndex + 40;
                        SortOrder sortOrder = new SortOrder();
                        if (dataAccess.getOrder() == StockInfoComparator.ORDERBY_NAME) {
                            sortOrder.addOrder(new SortFieldInfo(ResManager.getFieldID("prefixGBName"), getAscStr()));
                            sortOrder.addOrder(new SortFieldInfo(sortFieldIds.get(dataAccess.getOrder()), getAscStr()));
                        } else {
                            sortOrder.addOrder(new SortFieldInfo(sortFieldIds.get(dataAccess.getOrder()), getAscStr()));
                        }

                        if (tabPanel.getSelectedIndex() == SectorConst.TAB_SZ_STOCK) {
                            SORT_REQ_CODE = "11";
                        } else {
                            SORT_REQ_CODE = "9";
                        }
                        seqNo = screen.getCommandController().subscribeCodeSorting(SORT_REQ_ID, seqNo, SORT_REQ_CODE,
                                                                                   sortOrder, filters, newstartIndex,
                                                                                   cacheRecordNumber, screen);
                        dataAccess.setStartIndex(newstartIndex);

                    }
                });
            }
        }
    }

    private void initFieldIds() {
        fieldIds.clear();
        fieldIds.add(ResManager.getFieldID("code"));
        fieldIds.add(ResManager.getFieldID("nameEng"));
        fieldIds.add(ResManager.getFieldID("nameSChi"));
        fieldIds.add(ResManager.getFieldID("nameTChi"));
        fieldIds.add(ResManager.getFieldID("nominal"));
        fieldIds.add(ResManager.getFieldID("change"));
        fieldIds.add(ResManager.getFieldID("perChange"));
        fieldIds.add(ResManager.getFieldID("buySellTurnoverRatioBar"));
        fieldIds.add(ResManager.getFieldID("stockConnect"));
        fieldIds.add(ResManager.getFieldID("turnover"));
        fieldIds.add(ResManager.getFieldID("high"));
        fieldIds.add(ResManager.getFieldID("low"));
        fieldIds.add(ResManager.getFieldID("PERatio"));
        fieldIds.add(ResManager.getFieldID("prefixGBName"));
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

        filters.clear();
        filters.add(FILTER_CONDITIONS_STR);
    }

    private void setTableColumnWidth() {
        if (tabPanel.getSelectedIndex() == SectorConst.TAB_SZ_STOCK) {
            Util.setColumnWidthbyRatio(sortTable, new int[] { 75, 142, 75, 65, 75, 0, 75, 75, 75, 75, 75, 69 },
                                       autoResizeRatio);
            //            Util.setColumnWidth(sortTable, new int[] { 75, 142, 75, 65, 75, 0, 75, 75, 75, 75, 75, 69 });
        } else {
            Util.setColumnWidthbyRatio(sortTable, new int[] { 75, 142, 75, 65, 75, 118, 75, 75, 75, 75, 75, 69 },
                                       autoResizeRatio);
            //            Util.setColumnWidth(sortTable, new int[] { 75, 142, 75, 65, 75, 118, 75, 75, 75, 75, 75, 69 });
        }
    }

    public synchronized void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        if (obj instanceof SortStruct) {
            final SortStruct struct = (SortStruct) obj;
            List<String> codeList = struct.getList();
            int seqIndata = struct.getSeqNo();
            final int dataRow = struct.getListSize();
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
                    updatedTimes += 1;
                    if (isNeedupdate == true) {
                        timer.schedule(task, 0, 600);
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
                screen.getCommandController().unSubscribeCode(removeList, fieldIds, screen);

            }
            if (addList != null && addList.size() > 0) {
                screen.getCommandController().subscribeCode(addList, fieldIds, screen);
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
                }
            }
        });

    }

    public void updaterowsInTableWtihTimer() {
        boolean isneedRunTask = false;
        synchronized (dataAccess) {
            long currentTimeStamp = System.currentTimeMillis();
            long escaptedTime = currentTimeStamp - previousTimeStamp;

            if (escaptedTime > 500 && updatedTimes > 0 && rowSet.size() > 0) {
                isneedRunTask = true;
                previousTimeStamp = currentTimeStamp;
                updatedTimes = 0;
            }
        }

        if (isneedRunTask == true) {
            updaterowsInTable(true);
        }
    }

    public void clearData() {
        cacheRecordNumber = 50;
        dataAccess.clearData();
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                changeStockTabType();
            } else {
                dataAccess.setHighlightCode(null);
                List<String>[] codeList = dataAccess.changeCodeList(new ArrayList());
                if (codeList != null && codeList[0].size() > 0) {
                    screen.getCommandController().unSubscribeCode(codeList[0], fieldIds, screen);
                }
                this.clearData();
                if (seqNo != -1) {
                    String fieId = sortFieldIds.get(dataAccess.getOrder());
                    if (dataAccess.getOrder() == StockInfoComparator.ORDERBY_NAME) {
                        fieId = ResManager.getFieldID("prefixGBName");
                    }
                    screen.getCommandController().unSubscribeCodeSorting(SORT_REQ_ID, seqNo, fieId, screen);
                    seqNo = -1;
                }
                cacheRecordNumber = 50;
                bar.setValue(0);
            }
        }
    }

    private String getAscStr() {
        if (dataAccess.isAsc())
            return "A";
        else
            return "D";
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
            return;
        case 6:
            newOrder = StockInfoComparator.ORDERBY_TURNOVER;
            break;
        case 7:
            newOrder = StockInfoComparator.ORDERBY_HIGHNOMINAL;
            break;
        case 8:
            newAsc = true;
            newOrder = StockInfoComparator.ORDERBY_LOWNOMINAL;
            break;
        case 9:
            newOrder = StockInfoComparator.ORDERBY_PERATIO;
            break;
        case 10:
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
                String fieldId = sortFieldIds.get(oldOrder);
                if (oldOrder == StockInfoComparator.ORDERBY_NAME) {
                    fieldId = ResManager.getFieldID("prefixGBName");
                }
                screen.getCommandController().unSubscribeCodeSorting(SORT_REQ_ID, seqNo, fieldId, screen);
                seqNo = -1;

                List<String>[] codeList = dataAccess.changeCodeList(new ArrayList());
                if (codeList[0] != null && codeList[0].size() > 0) {
                    screen.getCommandController().unSubscribeCode(codeList[0], fieldIds, screen);
                }
            }

            SortOrder sortOrder = new SortOrder();
            if (newOrder == StockInfoComparator.ORDERBY_NAME) {
                sortOrder.addOrder(new SortFieldInfo(ResManager.getFieldID("prefixGBName"), getAscStr()));
            }
            sortOrder.addOrder(new SortFieldInfo(sortFieldIds.get(dataAccess.getOrder()), getAscStr()));
            if (tabPanel.getSelectedIndex() == SectorConst.TAB_SZ_STOCK) {
                SORT_REQ_CODE = "11";
            } else {
                SORT_REQ_CODE = "9";
            }
            seqNo = screen.getCommandController().subscribeCodeSorting(SORT_REQ_ID, -1, SORT_REQ_CODE, sortOrder,
                                                                       filters, 0, cacheRecordNumber, screen);
            dataAccess.setStartIndex(0);
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    bar.setValue(0);
                    model.fireTableRowsUpdated(-1, -1);
                    setTableColumnWidth();
                    if (tabPanel.getSelectedIndex() == SectorConst.TAB_SZ_STOCK) {
                        SectorUtil.getInstance().setTableColumnLength(0, sortTable);
                    } else {
                        SectorUtil.getInstance().setTableColumnLength((int)(118*autoResizeRatio), sortTable);
                    }
                }
            });
        }
    }

    public void setColor() {
        Color topFiftyHeadBGColor = ResManager.getColor("topFiftyHeadBGColor");
        topPanel.setBackground(topFiftyHeadBGColor);

        renderer.setColor();
        headRenderer.setColor();
        scrollPane.getViewport().setBackground(ResManager.getColor("BackgroundColour"));
        this.setBackground(ResManager.getColor("topFiftyHeadBGColor"));
        if (dataAccess.getDataList().size() > 0)
            model.fireTableDataChanged();
        sortTable.getTableHeader().setBackground(ResManager.getColor("BackgroundColour"));

        tabPanel.setColor();

        Color selectColor = ResManager.getColor("TextColor");
        Color linkFgColor = ResManager.getColor("LinkWithoutSearchColor");
        tabPanel.setBackground(null);
        tabPanel.setTabSelectedTextColor(selectColor);
        tabPanel.setTabUnSelectedTextColor(linkFgColor);
        tabPanel.setLineColor(selectColor);
    }

    public void setFont() {
        renderer.setFont();
        headRenderer.setFont();

        tabPanel.setFont();
        Font panelHighlightFont = ResManager
                .getFont("ShHkSectorScreen.SH_HK_OverviewSelectedTypeFont", autoResizeRatio);
        tabPanel.setTabSelectedTextFont(panelHighlightFont);
        Font wordFont = ResManager.getFont("ShHkSectorScreen.SH_HK_OverviewFont", autoResizeRatio);
        tabPanel.setFont(wordFont);
    }

    public void setText() {
        model.setText();
        renderer.setText();
        setTableColumnWidth();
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
        boolean oldActive = this.isActive;
        if (this.isActive)
            this.setActive(false);
        if (oldActive)
            this.setActive(true);

        // SH stock and SZ stock Tab
        tabPanel.clearData();
        tabPanel.addTab(ResManager.getText("SectorScreen.SH_Stock"));
        tabPanel.addTab(ResManager.getText("SectorScreen.SZ_Stock"));
        if (!AccessRightController.getInstance().isHaveSHShareAccessRight()) {
            tabPanel.setDisableIndex(0);
        }
        if (!AccessRightController.getInstance().isHaveSZShareAccessRight()) {
            tabPanel.setDisableIndex(1);
        }
    }

    public StockDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(StockDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public SortTableModel getModel() {
        return model;
    }

    public void setModel(SortTableModel model) {
        this.model = model;
    }

    public IQScrollPane getScrollPane() {
        return scrollPane;
    }

    public IQAbstractTabPanel getTabPanel() {
        return tabPanel;
    }

}
