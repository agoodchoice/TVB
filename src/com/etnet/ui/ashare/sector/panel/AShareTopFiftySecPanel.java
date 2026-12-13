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
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.Vector;

import javax.swing.BoundedRangeModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.network.Sender;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.SortStruct;
import com.etnet.storage.struct.sortedstruct.SortFieldInfo;
import com.etnet.storage.struct.sortedstruct.SortOrder;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.sector.screen.ShHkSectorScreen;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQAbstractTabPanel;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQDividLineTabbedPane;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQLegend;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.mainwindowbar.indexbar.Componet.DefaultScreen;
import com.etnet.ui.miq.ScreenViewType;
import com.etnet.ui.sector.TopFiftySecTableCellRender;
import com.etnet.ui.sector.TopFiftyTableModel;
import com.etnet.ui.toprank.bean.StockDataAccess;
import com.etnet.ui.toprank.bean.StockInfo;
import com.etnet.ui.toprank.bean.StockInfoComparator;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.SectorConst;

public class AShareTopFiftySecPanel extends InnerPanel {
    private IQComboBox sortItemCb;
    private JPanel topPanel = new JPanel();
    public IQScrollPane scrollPane = new IQScrollPane();
    private IQTable dataTable = new IQTable();
    private TopFiftyTableModel model = new TopFiftyTableModel(ScreenViewType.FIQ);
    private TopFiftySecTableCellRender renderer = new TopFiftySecTableCellRender();
    private IQLabel cornerLabel = new IQLabel();

    private ComboBoxListener listener = new ComboBoxListener();

    private boolean isNeedSort = true;
    private boolean isSnapshot = true;
    private boolean isNeedupdate = true;
    private boolean isUserAction = true;
    private boolean isActive = false;
    private StockDataAccess dataAccess = new StockDataAccess();
    private int oldOrderIndex;
    private int seqNo = -1;
    private static final String REQ_ID = "6";
    private String code = "9";
    private int start = 0;
    private int recordNum = 50;
    private static final int defaultRecordNum = 50;
    private int maxRecordNum = 50;
    public static final int TYPE_ASHARE_STK_52W_HIGHT = 10;
    public static final int TYPE_ASHARE_STK_52W_LOW = 20;
    public static final int TYPE_ASHARE_STK_UP_LIMIT = 30;
    public static final int TYPE_ASHARE_STK_DOWN_LIMIT = 40;
    public static final int TYPE_ASHARE = 4;
    private int colType = AShareTopFiftySecPanel.TYPE_ASHARE;

    private int orderIndex = 0;
    static String[] sortDirArray = { "D", "A", "D", "D", "D", "D", "D", "A", "A" };
    static String[] sortFieldIdArray = new String[9];
    static List<String> fieldIds = new ArrayList<String>();
    static int[] reOrderArray = { StockInfoComparator.ORDERBY_STOCKCHANGEPERCENT,
            StockInfoComparator.ORDERBY_STOCKCHANGEPERCENT, StockInfoComparator.ORDERBY_TURNOVER,
            StockInfoComparator.ORDERBY_VOLUMN, StockInfoComparator.ORDERBY_NOOFTRANS,
            StockInfoComparator.ORDERBY_TURNOVER, StockInfoComparator.ORDERBY_TURNOVER,
            StockInfoComparator.ORDERBY_CODE, StockInfoComparator.ORDERBY_CODE };
    static boolean[] reOrderIsAsc = { false, true, false, false, false, false, false, false, true };
    static String securityTypeFieldId;

    private JScrollBar bar = null;

    private Vector<String> sortBoxTxt_stk = new Vector<String>();

    private long previousTimeStamp = 0;
    private long updatedTimes = 0;
    private java.util.Timer timer = new java.util.Timer();
    private java.util.TimerTask task = new java.util.TimerTask() {
        public void run() {
            updaterowsInTableWtihTimer();
        }
    };

    private int cacheRecordNumber = 50;
    private List<String> ashareSectorFieldIds = new ArrayList<String>();

    //    private IQLegend shhkTypeCLegend;
    //    private IQLegend shhkTypeELegend;
    private IQLabel shhkTypeCLegend;
    private IQLabel shhkTypeELegend;

    private IQLabel splitLbl1;
    private IQLabel shhkTypeCElbl;
    private JPanel legendPnl;
    
    private IQLabel remark;
    
    private final double width_legend = 145d;

    private UnResizableTableLayout legendPanelLayout = null;
    
    private IQAbstractTabPanel tabPanel = new IQDividLineTabbedPane();
    double autoResizeRatio = IQController.getInstance().monitorRatio;
    private Set<Integer> rowSet = new TreeSet<Integer>();

    public AShareTopFiftySecPanel(Screen screen) {
        super();
        this.screen = screen;
        initFieldIds();
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    private void dataInit() {
        model.setDataAccess(dataAccess);
        renderer.setDataAccess(dataAccess);
        this.changeTableStructure(AShareTopFiftySecPanel.TYPE_ASHARE);

    }

    public void createGUI() {
        dataInit();
        sortItemCb = new IQComboBox();
        sortItemCb.addItemListener(listener);

        shhkTypeCLegend = new IQLabel();
        shhkTypeELegend = new IQLabel();
        shhkTypeCLegend.setHorizontalAlignment(SwingConstants.RIGHT);
        shhkTypeCElbl = new IQLabel();
        splitLbl1 = new IQLabel();
        splitLbl1.setHorizontalAlignment(SwingConstants.CENTER);
        legendPnl = new JPanel();
        
        remark=new IQLabel();
        remark.setHorizontalAlignment(SwingConstants.RIGHT);
        

        double[][] legendPnlSize = {
                { 0, 13 * autoResizeRatio, 10 * autoResizeRatio, 13 * autoResizeRatio, 4 * autoResizeRatio,
                        UnResizableTableLayout.FILL }, { UnResizableTableLayout.FILL,7 *autoResizeRatio } };

        
        legendPanelLayout = new UnResizableTableLayout(legendPnlSize);
        
        legendPnl.setLayout(legendPanelLayout);
        layoutLegendPanel();

        tabPanel.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                filterChanged();
                ((ShHkSectorScreen) screen).getPanelMapType().put(AShareTopFiftySecPanel.this,
                                                                  tabPanel.getSelectedIndex());
            }
        });

        double width = 780d;
        double topHeight = 33d;
        double[][] size = { { UnResizableTableLayout.FILL }, { 33 * autoResizeRatio, UnResizableTableLayout.FILL } };
        //        double[][] size = { { UnResizableTableLayout.FILL }, { 33, UnResizableTableLayout.FILL } };
        double[][] topPanelSize = {
                { 5 * autoResizeRatio, 180 * autoResizeRatio, 5 * autoResizeRatio, 150 * autoResizeRatio,
                        UnResizableTableLayout.FILL, 240 * autoResizeRatio, 20 * autoResizeRatio,148 * autoResizeRatio,8*autoResizeRatio },
                { 5 * autoResizeRatio, UnResizableTableLayout.FILL, 5 * autoResizeRatio } };
        //        double[][] topPanelSize = {
        //                { 5 / width, 180 / width, 5 / width, 150 / width, UnResizableTableLayout.FILL, 230 / width, 1 / width },
        //                { 5 / topHeight, UnResizableTableLayout.FILL, 5 / topHeight } };        
        topPanel.setLayout(new UnResizableTableLayout(topPanelSize));
        topPanel.add(sortItemCb, "1, 1");
        topPanel.add(tabPanel, "3, 1");
        
        topPanel.add(remark,"5,1");
        
        topPanel.add(legendPnl, "7, 1");
        dataTable.setRowHeight((int) (22 * autoResizeRatio));
//                dataTable.setRowHeight(22);

        dataTable.setModel(model);

        dataTable.setDefaultRenderer(Object.class, renderer);
        dataTable.setRowSelectionAllowed(false);
        dataTable.setShowGrid(false);
        dataTable.setIntercellSpacing(new Dimension(0, 0));
        dataTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        dataTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                JTable sortTable = (JTable) e.getSource();
                Point p = new Point(e.getX(), e.getY());
                int columnIndex = sortTable.columnAtPoint(p);
                int row = dataTable.getSelectedRow();
                StockInfo info = dataAccess.getData(row);
                if (info != null) {
                    boolean tempFlag = false;
                    if ((renderer.getSecType() == AShareTopFiftySecPanel.TYPE_ASHARE
                            || renderer.getSecType() == AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_HIGHT
                            || renderer.getSecType() == AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_LOW
                            || renderer.getSecType() == AShareTopFiftySecPanel.TYPE_ASHARE_STK_UP_LIMIT || renderer
                            .getSecType() == AShareTopFiftySecPanel.TYPE_ASHARE_STK_DOWN_LIMIT)
                            && columnIndex == 12) {
                        tempFlag = true;
                    }
                    if (tempFlag) {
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
                        int imageIndex = -1;
                        imageIndex = renderer.getStockClickedImage(ratio);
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
                        int col = dataTable.getSelectedColumn();
                        if (col == 1 || col == 2) {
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
                        if ((col == 10 && (renderer.getSecType() == AShareTopFiftySecPanel.TYPE_ASHARE
                                || renderer.getSecType() == AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_HIGHT
                                || renderer.getSecType() == AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_LOW
                                || renderer.getSecType() == AShareTopFiftySecPanel.TYPE_ASHARE_STK_UP_LIMIT || renderer
                                .getSecType() == AShareTopFiftySecPanel.TYPE_ASHARE_STK_DOWN_LIMIT))) {
                            String industryName = (String) dataTable.getModel().getValueAt(row, col);
                            if (industryName != null) {
                                industryName = industryName.trim();
                                ((ShHkSectorScreen) screen)
                                        .changToIndConstituentsWithSpecIndustry(industryName, tabPanel
                                                .getSelectedIndex());
                            }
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

        JTableHeader th = dataTable.getTableHeader();
        th.setResizingAllowed(false);

        th.setReorderingAllowed(false);
        th.setDefaultRenderer(renderer);

        scrollPane.getViewport().add(dataTable, null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        cornerLabel.setOpaque(true);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, cornerLabel);

        this.setLayout(new UnResizableTableLayout(size));
        this.add(topPanel, "0,0");
        this.add(scrollPane, "0,1");
        sortItemCb.requestFocusInWindow();

        bar = scrollPane.getVerticalScrollBar();

        bar.addAdjustmentListener(new AdjustmentListener() {
            public void adjustmentValueChanged(AdjustmentEvent e) {
                int secType = model.getSecType();
                if (secType == AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_HIGHT
                        || secType == AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_LOW
                        || secType == AShareTopFiftySecPanel.TYPE_ASHARE_STK_UP_LIMIT
                        || secType == AShareTopFiftySecPanel.TYPE_ASHARE_STK_DOWN_LIMIT) {
                    int startIndex = Math.round((float) model.getRowCount() * e.getValue() / bar.getMaximum());
                    BoundedRangeModel barModel = bar.getModel();
                    int endIndex = Math.round((float) model.getRowCount() * (e.getValue() + barModel.getExtent())
                            / bar.getMaximum()) - 1;
                    if (tabPanel.getSelectedIndex() == SectorConst.TAB_SZ_STOCK) {
                        code = "11";
                    } else {
                        code = "9";
                    }
                    rollbar(startIndex, endIndex);
                }
            }
        });

    }

    private synchronized void rollbar(final int startIndex, final int endIndex) {
        if (endIndex > (dataAccess.getStartIndex() + cacheRecordNumber - 1) || startIndex < dataAccess.getStartIndex()) {
            if (seqNo != -1 && dataAccess.getDataList().size() != 0) {
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        int newstartIndex = startIndex - 20;
                        if (newstartIndex < 0)
                            newstartIndex = 0;
                        cacheRecordNumber = endIndex - startIndex + 40;
                        int secType = model.getSecType();

                        if (secType == AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_HIGHT
                                || secType == AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_LOW) {
                            seqNo = screen.getCommandController().subscribeCodeSorting(REQ_ID, seqNo, code,
                                                                                       sortFieldIdArray[orderIndex],
                                                                                       sortDirArray[orderIndex],
                                                                                       newstartIndex,
                                                                                       cacheRecordNumber, screen);
                        } else if (secType == AShareTopFiftySecPanel.TYPE_ASHARE_STK_UP_LIMIT
                                || secType == AShareTopFiftySecPanel.TYPE_ASHARE_STK_DOWN_LIMIT) {

                            List<String> filterStrList = new ArrayList<String>();
                            if (orderIndex == 7) {
                                filterStrList.add("327=1");
                            } else {
                                filterStrList.add("327=2");
                            }
                            SortOrder sortOrder = new SortOrder();
                            SortFieldInfo fieldInfo = new SortFieldInfo(sortFieldIdArray[orderIndex],
                                    sortDirArray[orderIndex]);
                            sortOrder.addOrder(fieldInfo);
                            seqNo = screen.getCommandController().subscribeCodeSorting(REQ_ID, seqNo,
                                                                                       Sender.COMMAND_ADD_BOTH, code,
                                                                                       sortOrder, filterStrList,
                                                                                       newstartIndex,
                                                                                       cacheRecordNumber, screen);
                            
                        }
                        dataAccess.setStartIndex(newstartIndex);
                        model.fireTableDataChanged();
                    }
                });
            }
        }
    }

    private void changeTableStructure(int secType) {
        model.setSecType(secType);
        renderer.setSecType(secType);
        model.fireTableStructureChanged();
        setTableColumnWidth();
    }

    private synchronized void clearTableData(List<String> codeList) {
        if (codeList != null) {
            List<String>[] codeArray = dataAccess.changeCodeList(codeList);
            if (codeArray != null && codeArray.length == 2) {
                List<String> removeList = codeArray[0];
                List<String> addList = codeArray[1];
                if (removeList.size() > 0) {
                    screen.getCommandController().unSubscribeCode(removeList, fieldIds, screen);
                }
                if (addList.size() > 0) {
                    screen.getCommandController().subscribeCode(addList, fieldIds, screen);
                }
                if (addList.size() == 0 || removeList.size() == 0)
                    dataAccess.reOrder();
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        model.fireTableDataChanged();
                    }
                });
            }
        }
    }

    private void layoutLegendPanel() {
        legendPnl.removeAll();
        legendPnl.add(shhkTypeCLegend, "1,0");
        legendPnl.add(splitLbl1, "2,0,2,1");
        legendPnl.add(shhkTypeELegend, "3,0");
        legendPnl.add(shhkTypeCElbl, "5,0,5,1");
    }

    public synchronized void inactive() {
        isActive = false;
        List<String>[] codeList = dataAccess.changeCodeList(new ArrayList<String>());
        if (codeList != null && codeList.length == 2 && codeList[0].size() != 0) {
            screen.getCommandController().unSubscribeCode(codeList[0], fieldIds, screen);
        }
        if (seqNo != -1) {
            screen.getCommandController()
                    .unSubscribeCodeSorting(REQ_ID, seqNo, sortFieldIdArray[oldOrderIndex], screen);
            seqNo = -1;
        }
        unSubscribeAOITurnover();
    }

    public synchronized void update(DataStruct obj) {
        if (obj != null) {
            if (obj instanceof SortStruct) {
                SortStruct struct = (SortStruct) obj;
                int seqNoFromServer = struct.getSeqNo();

                if (seqNoFromServer != this.seqNo) {
                    return;
                }

                final List<String> codeList = struct.getList();
                final int codeListSize = codeList.size();
                this.cacheRecordNumber = codeListSize;
                final int totalRecordinServer = struct.getListSize();
                if (aoiTurnover != null && aoiTurnover != 0) {
                    if (codeList != null) {
                        List<String>[] codeArray = dataAccess.changeCodeList(codeList);
                        if (codeArray != null && codeArray.length == 2) {
                            List<String> removeList = codeArray[0];
                            List<String> addList = codeArray[1];
                            if (removeList.size() > 0) {
                                screen.getCommandController().unSubscribeCode(removeList, fieldIds, screen);
                            }
                            if (addList.size() > 0) {
                                screen.getCommandController().subscribeCode(addList, fieldIds, screen);
                            }
                            if (addList.size() == 0 || removeList.size() == 0)
                                dataAccess.reOrder();

                            SwingUtilities.invokeLater(new Runnable() {
                                public void run() {
                                    int secType = model.getSecType();
                                    switch (secType) {
                                    case AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_HIGHT:
                                    case AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_LOW:
                                    case AShareTopFiftySecPanel.TYPE_ASHARE_STK_UP_LIMIT:
                                    case AShareTopFiftySecPanel.TYPE_ASHARE_STK_DOWN_LIMIT: {
                                        if (model.getTotalRowCount() != totalRecordinServer) {
                                            model.setTotalRowCount(totalRecordinServer); // Added for Rollbar
                                            model.fireTableDataChanged();
                                        }
                                        break;
                                    }
                                    default: {
                                        if (model.getTotalRowCount() != codeListSize) {
                                            model.setTotalRowCount(codeListSize);
                                            model.fireTableDataChanged();
                                        }
                                        break;
                                    }
                                    }
                                }
                            });
                        }
                    }
                }
            }
            if (obj instanceof QuoteQueue) {

                QuoteQueue queue = (QuoteQueue) obj;
                this.isSnapshot = queue.isSnapShot();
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

                updaterowsInTable();

            }
        }
    }

    Long aoiTurnover;
    Screen aoiScreen = new DefaultScreen() {
        public void update(DataStruct dataStruct) {
            if (dataStruct != null) {
                QuoteQueue queue = (QuoteQueue) dataStruct;
                if (queue.size() >= 1) {
                    for (int i = 0; i < queue.size(); i++) {
                        QuoteStruct struct = queue.getStruct(i);
                        if (struct != null && StaticConst.AOICODE.equals(struct.getCode())) {
                            aoiTurnover = (Long) struct.getFieldValueMap().get(StaticConst.FIELDID_TURNOVER);
                        }
                    }
                }
            }
        }
    };

    public void updaterowsInTableWtihTimer() {
        boolean isneedRunTask = false;
        synchronized (dataAccess) {

            long currentTimeStamp = System.currentTimeMillis();
            long escaptedTime = currentTimeStamp - previousTimeStamp;
            // to fix bugID=13833
            if (escaptedTime > 500 && updatedTimes > 0 && rowSet.size() > 0) {

                isneedRunTask = true;

                previousTimeStamp = currentTimeStamp;
                updatedTimes = 0;
            }
        }

        if (isneedRunTask == true) {
            updaterowsInTable();
        }
    }

    private class MyRunnable implements Runnable {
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
                rowSet.clear();
                if (isSnapshot) {
                    model.fireTableDataChanged();
                }
            }// end of synchronized
        }
    }

    MyRunnable myRunnable = new MyRunnable();

    public void updaterowsInTable() {
        SwingUtilities.invokeLater(myRunnable);
    }

    public synchronized void subscribeAOITurnover() {
        screen.getCommandController().subscribeCode(StaticConst.AOICODE, StaticConst.FIELDID_TURNOVER, aoiScreen);
    }

    public synchronized void unSubscribeAOITurnover() {
        List<String> list = new ArrayList<String>();
        list.add(StaticConst.FIELDID_TURNOVER);
        screen.getCommandController().unSubscribeCode(StaticConst.AOICODE, list, aoiScreen);
        aoiTurnover = null;
    }

    public void setColor() {
        Color topFiftyHeadBGColor = ResManager.getColor("topFiftyHeadBGColor");
        topPanel.setBackground(topFiftyHeadBGColor);

        cornerLabel.setBackground(ResManager.getColor("RowBGColor_1"));
        scrollPane.getViewport().setBackground(ResManager.getColor("BackgroundColour"));
        renderer.setColor();

        model.fireTableStructureChanged();

        if (dataAccess.getDataList().size() > 0)
            model.fireTableDataChanged();

        dataTable.getTableHeader().setBackground(ResManager.getColor("BackgroundColour"));
        setTableColumnWidth();
        Color textColor = ResManager.getColor("TextColor");
        Color connectStkTypeCFgColor = ResManager.getColor("ShHkSectorScreen.connectTypeCFgColor");
        Color connectStkTypeEFgColor = ResManager.getColor("ShHkSectorScreen.connectTypeEFgColor");
        //        shhkTypeCLegend.setColors(connectStkTypeCFgColor, textColor);
        //        shhkTypeELegend.setColors(connectStkTypeEFgColor, textColor);
        shhkTypeCLegend.setForeground(Color.RED);
        shhkTypeELegend.setForeground(Color.black);
        shhkTypeCElbl.setForeground(textColor);
        splitLbl1.setForeground(textColor);
        remark.setForeground(textColor);
        
        legendPnl.setBackground(topFiftyHeadBGColor);

        Color linkFgColor = ResManager.getColor("LinkWithoutSearchColor");
        tabPanel.setBackground(null);
        tabPanel.setTabSelectedTextColor(textColor);
        tabPanel.setTabUnSelectedTextColor(linkFgColor);
        tabPanel.setLineColor(textColor);
    }

    public void setFont() {
        Font comboBoxFont = ResManager.getFont("SectorScreen.comboBoxFont", autoResizeRatio);
        sortItemCb.setFont(comboBoxFont);
        renderer.setFont();

        Font legendFont = ResManager.getFont("ShHkSectorScreen.LegendStockType", autoResizeRatio);
        shhkTypeCElbl.setFont(legendFont);
        splitLbl1.setFont(legendFont);
        remark.setFont(ResManager.getFont("ShHkSectorScreen.QuotaInfor", autoResizeRatio));

        tabPanel.setFont();
        Font panelHighlightFont = ResManager
                .getFont("ShHkSectorScreen.SH_HK_OverviewSelectedTypeFont", autoResizeRatio);
        tabPanel.setTabSelectedTextFont(panelHighlightFont);
        Font wordFont = ResManager.getFont("ShHkSectorScreen.SH_HK_OverviewFont", autoResizeRatio);
        tabPanel.setFont(wordFont);

        Font boxSyboleFont = ResManager.getFont("SectorScreen.boxSybole", autoResizeRatio*1.2);
        shhkTypeCLegend.setFont(boxSyboleFont);
        shhkTypeELegend.setFont(boxSyboleFont);
    }

    public void setText() {
        String top50Txt = ResManager.getText("SectorScreen.Top50");
        String stkTxt = ResManager.getText("SectorScreen.Stock");

        String blankStr = "";
        if (ResManager.getLanguage() == ResManager.ENG) {
            blankStr = " ";
        }

        int selectedIdx = -1;

        selectedIdx = sortItemCb.getSelectedIndex();
        selectedIdx = (selectedIdx < 0) ? 0 : selectedIdx;
        sortBoxTxt_stk.clear();
        sortBoxTxt_stk.add(top50Txt + blankStr + ResManager.getText("SectorScreen.MostUp") + blankStr + stkTxt);
        sortBoxTxt_stk.add(top50Txt + blankStr + ResManager.getText("SectorScreen.MostDown") + blankStr + stkTxt);
        sortBoxTxt_stk.add(top50Txt + blankStr + ResManager.getText("SectorScreen.Turnover") + blankStr + stkTxt);
        sortBoxTxt_stk.add(top50Txt + blankStr + ResManager.getText("SectorScreen.TranShares") + blankStr + stkTxt);
        sortBoxTxt_stk.add(top50Txt + blankStr + ResManager.getText("SectorScreen.NumberOfTran") + blankStr + stkTxt);
        sortBoxTxt_stk.add(ResManager.getText("SectorScreen.High_52W") + blankStr + stkTxt);
        sortBoxTxt_stk.add(ResManager.getText("SectorScreen.Low_52W") + blankStr + stkTxt);
        sortBoxTxt_stk.add(ResManager.getText("SectorScreen.upLimit") + blankStr + stkTxt);
        sortBoxTxt_stk.add(ResManager.getText("SectorScreen.downLimit") + blankStr + stkTxt);

        sortItemCb.setModel(new DefaultComboBoxModel(sortBoxTxt_stk));
        isUserAction = false;
        sortItemCb.setSelectedIndex(selectedIdx);
        isUserAction = true;

        sortItemCb.setMaximumRowCount(sortItemCb.getModel().getSize());

        model.setText();
        renderer.setText();
        setTableColumnWidth();

        if (tabPanel.getSelectedIndex() == SectorConst.TAB_SZ_STOCK) {
            shhkTypeCElbl.setText(ResManager.getText("ShHkSectorScreen.StockType_SZShare_Comment"));
            shhkTypeCLegend.setText(ResManager.getText("SectorScreen.boxSybole"));
            shhkTypeELegend.setText(ResManager.getText("SectorScreen.boxSybole"));
        } else {
            shhkTypeCElbl.setText(ResManager.getText("ShHkSectorScreen.StockType_AShare_Comment"));
            shhkTypeCLegend.setText(ResManager.getText("SectorScreen.boxSybole"));
            shhkTypeELegend.setText(ResManager.getText("SectorScreen.boxSybole"));
        }

        splitLbl1.setText("/");
        
        remark.setText(ResManager.getText("SingleQuoteScreen.ToolTip_LimitedProfessional"));
        
        
        layoutLegendPanel();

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

    private void setTableColumnWidth() {
        //        Util.setColumnWidth(dataTable, new int[] { 40, 70, 142, 65, 75, 81, 80, 80, 80, 70, 251, 43, 62 });
        Util.setColumnWidthbyRatio(dataTable, new int[] { 40, 70, 142, 75, 75, 81, 80, 80, 80, 70, 251, 43, 62 },
                                   autoResizeRatio);
    }

    public boolean isActive() {
        return isActive;
    }

    public synchronized void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                subscribeAOITurnover();
                filterChanged();
                sortItemCb.requestFocusInWindow();
            } else {
                dataAccess.setHighlightCode(null);
                unSubscribeAOITurnover();
                List<String>[] codeList = dataAccess.changeCodeList(new ArrayList<String>());
                if (codeList != null && codeList.length == 2 && codeList[0].size() != 0) {
                    screen.getCommandController().unSubscribeCode(codeList[0], ashareSectorFieldIds, screen);
                }
                if (seqNo != -1) {
                    screen.getCommandController().unSubscribeCodeSorting(REQ_ID, seqNo,
                                                                         sortFieldIdArray[oldOrderIndex], screen);
                    seqNo = -1;
                }
            }
        }
    }

    public void changeTypeShOrSz() {
        if ((!AccessRightController.getInstance().isHaveSHShareAccessRight() && AccessRightController.getInstance()
                .isHaveSZShareAccessRight())
                || (AccessRightController.getInstance().isHaveSHShareAccessRight() && !AccessRightController
                        .getInstance().isHaveSZShareAccessRight())) {
            return;
        }
        tabPanel.setSelectedIndex((tabPanel.getSelectedIndex() + 1) % 2);
        filterChanged();
        ((ShHkSectorScreen) screen).getPanelMapType().put(AShareTopFiftySecPanel.this, tabPanel.getSelectedIndex());
    }

    protected synchronized void filterChanged() {
        if (isActive) {
            if (seqNo != -1) {
                screen.getCommandController().unSubscribeCodeSorting(REQ_ID, seqNo, sortFieldIdArray[oldOrderIndex],
                                                                     screen);
                seqNo = -1;
                this.clearTableData(new ArrayList<String>());
            }
            int selectedIndex = orderIndex;
            recordNum = this.setRecordNum(selectedIndex);
            dataAccess.setOrder(reOrderArray[orderIndex]);
            dataAccess.setAsc(reOrderIsAsc[orderIndex]);

            dataAccess.setStartIndex(0);
            bar.setValue(0);

            if (tabPanel.getSelectedIndex() == SectorConst.TAB_SZ_STOCK) {
                remark.setVisible(true);
                
                code = "11";
                shhkTypeCElbl.setText(ResManager.getText("ShHkSectorScreen.StockType_SZShare_Comment"));
            } else {
                code = "9";
                remark.setVisible(false);
                shhkTypeCElbl.setText(ResManager.getText("ShHkSectorScreen.StockType_AShare_Comment"));
            }
            if (orderIndex == 0 || orderIndex == 1 || orderIndex == 7 || orderIndex == 8) {
                List<String> filterStrList = new ArrayList<String>();
                if (orderIndex == 0) {
                    filterStrList.add("36>0");
                } else if (orderIndex == 1) {
                    filterStrList.add("36<0");
                } else if (orderIndex == 7) {
                    filterStrList.add("327=1");
                } else {
                    filterStrList.add("327=2");
                }
                SortOrder sortOrder = new SortOrder();
                SortFieldInfo fieldInfo = new SortFieldInfo(sortFieldIdArray[orderIndex], sortDirArray[orderIndex]);
                sortOrder.addOrder(fieldInfo);
                seqNo = screen.getCommandController().subscribeCodeSorting(REQ_ID, seqNo, Sender.COMMAND_ADD_BOTH,
                                                                           code, sortOrder, filterStrList, start,
                                                                           recordNum, screen);
            } else {
                seqNo = screen.getCommandController().subscribeCodeSorting(REQ_ID, -1, code,
                                                                           sortFieldIdArray[orderIndex],
                                                                           sortDirArray[orderIndex], start, recordNum,
                                                                           screen);
            }
            oldOrderIndex = orderIndex;
            recordNum = defaultRecordNum;
            model.fireTableDataChanged();
        }
    }

    private void initFieldIds() {
        sortFieldIdArray[0] = ResManager.getFieldID("perChange");
        sortFieldIdArray[1] = ResManager.getFieldID("perChange");
        sortFieldIdArray[2] = ResManager.getFieldID("turnover");
        sortFieldIdArray[3] = ResManager.getFieldID("volume");
        sortFieldIdArray[4] = ResManager.getFieldID("noOfTransaction");
        sortFieldIdArray[5] = ResManager.getFieldID("52WeekNHigh");
        sortFieldIdArray[6] = ResManager.getFieldID("52WeekNLow");
        sortFieldIdArray[7] = ResManager.getFieldID("code");
        sortFieldIdArray[8] = ResManager.getFieldID("code");

        securityTypeFieldId = ResManager.getFieldID("secType");

        ashareSectorFieldIds.add(ResManager.getFieldID("code"));
        ashareSectorFieldIds.add(ResManager.getFieldID("nameTChi"));
        ashareSectorFieldIds.add(ResManager.getFieldID("nameSChi"));
        ashareSectorFieldIds.add(ResManager.getFieldID("nameEng"));
        ashareSectorFieldIds.add(ResManager.getFieldID("nominal"));
        ashareSectorFieldIds.add(ResManager.getFieldID("change"));
        ashareSectorFieldIds.add(ResManager.getFieldID("perChange"));
        ashareSectorFieldIds.add(ResManager.getFieldID("turnover"));
        ashareSectorFieldIds.add(ResManager.getFieldID("volume"));
        ashareSectorFieldIds.add(ResManager.getFieldID("noOfTransaction"));
        ashareSectorFieldIds.add(ResManager.getFieldID("stockConnect"));
        ashareSectorFieldIds.add(ResManager.getFieldID("S_SZ_ProfInvestor"));
        ashareSectorFieldIds.add(ResManager.getFieldID("currency"));
        ashareSectorFieldIds.add(ResManager.getFieldID("turnover"));
        ashareSectorFieldIds.add(ResManager.getFieldID("prefixGBName"));
        fieldIds = ashareSectorFieldIds;

    }

    private void changeOrderType(int index) {
        if (index == 5) {
            colType = AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_HIGHT;
        } else if (index == 6) {
            colType = AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_LOW;
        } else if (index == 7) {
            colType = AShareTopFiftySecPanel.TYPE_ASHARE_STK_UP_LIMIT;
        } else if (index == 8) {
            colType = AShareTopFiftySecPanel.TYPE_ASHARE_STK_DOWN_LIMIT;
        } else {
            colType = AShareTopFiftySecPanel.TYPE_ASHARE;
        }
        changeTableStructure(colType);
        orderIndex = index;
        filterChanged();
    }

    private class ComboBoxListener implements ItemListener {
        public void itemStateChanged(ItemEvent e) {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                JComboBox box = (JComboBox) e.getSource();
                int idx = box.getSelectedIndex();
                if (isUserAction) {
                    changeOrderType(idx);
                }
            }
        }
    }

    public void setFocus() {
        sortItemCb.requestFocus();
    }

    private int setRecordNum(int selecteIndex) {
        int returnValue = 0;
        if (selecteIndex == 5 || selecteIndex == 6) {
            returnValue = this.maxRecordNum;
        } else {
            returnValue = this.recordNum;
        }
        return returnValue;
    }

    public IQAbstractTabPanel getTabPanel() {
        return tabPanel;
    }

}
