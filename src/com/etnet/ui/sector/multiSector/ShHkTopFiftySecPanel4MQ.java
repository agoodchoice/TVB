package com.etnet.ui.sector.multiSector;

import static com.etnet.client.StaticConst.SCREENOPTION_NEWS_ETNETNEWS;
import static com.etnet.client.StaticConst.SCREENPARAM_OPTION;
import info.clearthought.layout.TableLayout;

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

import javax.swing.BorderFactory;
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
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.SortStruct;
import com.etnet.storage.struct.sortedstruct.SortFieldInfo;
import com.etnet.storage.struct.sortedstruct.SortOrder;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.sector.panel.AShareTopFiftySecPanel;
import com.etnet.ui.ashare.sector.screen.ShHkSectorScreen;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQAbstractTabPanel;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQDividLineTabbedPane;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQLabel_Extend;
import com.etnet.ui.componets.IQLegend;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.mainwindowbar.indexbar.Componet.DefaultScreen;
import com.etnet.ui.miq.ScreenViewType;
import com.etnet.ui.miq.dualquote.MiqDQScreen;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.MutiQuoteScreen;
import com.etnet.ui.mutiquote.temp.ShHkTopRankScreenBuilder;

import com.etnet.ui.sector.TopFiftyTableModel;
import com.etnet.ui.toprank.bean.StockDataAccess;
import com.etnet.ui.toprank.bean.StockInfo;
import com.etnet.ui.toprank.bean.StockInfoComparator;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.SectorConst;

public class ShHkTopFiftySecPanel4MQ extends InnerPanel {
    int viewType;
    int position;

    Font titleBarSmallFont = null;

    boolean isNeedSort = true;
    Set<Integer> rowSet = new TreeSet<Integer>();
    long previousTimeStamp = 0;
    long updatedTimes = 0;
    private boolean isNeedupdate = true;
    private boolean isSnapshot = true;

    private boolean isUserAction = true;
    private boolean isActive = false;
    StockDataAccess dataAccess = new StockDataAccess();
    int seqNo = -1;
    private static final String REQ_ID = "6";
    int oldOrderIndex;
    String code = "9";
    int start = 0;
    int recordNum = 50;
    private static final int defaultRecordNum = 50;
    int maxRecordNum = 50;
    private int cacheRecordNumber = 50;
    private JScrollBar bar = null;

    JPanel topPanel = new JPanel();
    IQScrollPane scrollPane = new IQScrollPane();

    IQLabel cornerLabel = new IQLabel();
    IQTable dataTable;
    TopFiftyTableModel model = new TopFiftyTableModel(ScreenViewType.FIQ_MQ);
    TopFiftySecTableCellRender4MQ renderer = new TopFiftySecTableCellRender4MQ();

    int orderIndex = 0;
    static String[] sortDirArray = { "D", "A", "D", "D", "D", "D", "D", "A", "A" };
    static String[] sortFieldIdArray = new String[9];
    static List<String> fieldIds = new ArrayList<String>();
    static List<String> fieldIds01 = new ArrayList<String>();
    static int[] reOrderArray = { StockInfoComparator.ORDERBY_STOCKCHANGEPERCENT,
            StockInfoComparator.ORDERBY_STOCKCHANGEPERCENT, StockInfoComparator.ORDERBY_TURNOVER,
            StockInfoComparator.ORDERBY_VOLUMN, StockInfoComparator.ORDERBY_NOOFTRANS,
            StockInfoComparator.ORDERBY_TURNOVER, StockInfoComparator.ORDERBY_TURNOVER,
            StockInfoComparator.ORDERBY_TURNOVER, StockInfoComparator.ORDERBY_TURNOVER };
    static boolean[] reOrderIsAsc = { false, true, false, false, false, false, false, false, true };
    static String securityTypeFieldId;

    private IQComboBox sortColComboBox_stk;
    private ComboBoxListener listener = new ComboBoxListener();

    private Vector<String> sortBoxTxt_stk = new Vector<String>();
    private String[] topSession = new String[3];
    private IQAbstractTabPanel tabPanel = new IQDividLineTabbedPane();
    
    private IQLabel_Extend remark;
  
        static {
        sortFieldIdArray[0] = ResManager.getFieldID("perChange");
        sortFieldIdArray[1] = ResManager.getFieldID("perChange");
        sortFieldIdArray[2] = ResManager.getFieldID("turnover");
        sortFieldIdArray[3] = ResManager.getFieldID("volume");
        sortFieldIdArray[4] = ResManager.getFieldID("noOfTransaction");
        sortFieldIdArray[5] = ResManager.getFieldID("52WeekNHigh");
        sortFieldIdArray[6] = ResManager.getFieldID("52WeekNLow");
        sortFieldIdArray[7] = ResManager.getFieldID("code");
        sortFieldIdArray[8] = ResManager.getFieldID("code");
       // securityTypeFieldId = ResManager.getFieldID("secType");

        fieldIds01.add(ResManager.getFieldID("code"));
        fieldIds01.add(ResManager.getFieldID("nameTChi"));
        fieldIds01.add(ResManager.getFieldID("nameSChi"));
        fieldIds01.add(ResManager.getFieldID("nameEng"));
        fieldIds01.add(ResManager.getFieldID("nominal"));
        fieldIds01.add(ResManager.getFieldID("change"));
        fieldIds01.add(ResManager.getFieldID("perChange"));
        fieldIds01.add(ResManager.getFieldID("turnover"));
        fieldIds01.add(ResManager.getFieldID("volume"));
        fieldIds01.add(ResManager.getFieldID("noOfTransaction"));
        fieldIds01.add(ResManager.getFieldID("stockConnect"));
        fieldIds01.add(ResManager.getFieldID("currency"));
        fieldIds01.add(ResManager.getFieldID("Turnover_Sort4Top50"));
        
        fieldIds01.add(ResManager.getFieldID("S_SZ_ProfInvestor"));
        
        fieldIds = fieldIds01;
        
    }

    public ShHkTopFiftySecPanel4MQ(ShHkSectorScreen screen) {
        super();
        // this.screen = screen;
        
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    public ShHkTopFiftySecPanel4MQ(MultiShHkSectorScreen screen) {
        super();
        
        this.screen = screen;
        if (screen.getTopSessinString() != null) {
            topSession = screen.getTopSessinString().split("#");
        } else {
            topSession = new String[] { "0", "SH", "0" };
        }
        this.createGUI();
    }

    public void setSessionStation() {

        if (topSession[1].equals("SH")) {
        	tabPanel.setSelectedIndex(SectorConst.TAB_SH_STOCK);
        } else if (topSession[1].equals("SZ")) {
        	tabPanel.setSelectedIndex(SectorConst.TAB_SZ_STOCK);
        }
        
    	if(Integer.parseInt(topSession[0]) < sortColComboBox_stk.getItemCount()){
    		sortColComboBox_stk.setSelectedIndex(Integer.parseInt(topSession[0]));
    	}
    }

    private void dataInit() {


        model.setDataAccess(dataAccess);
        renderer.setDataAccess(dataAccess);
        this.changeTableStructure(AShareTopFiftySecPanel.TYPE_ASHARE);
    }
    
    public void createGUI() {
        
        remark=new IQLabel_Extend();
        remark.setHorizontalAlignment(SwingConstants.RIGHT);

        
        dataTable = this.createIQTable();
        dataInit();

        tabPanel.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                filterChanged();
            }
        });

        sortColComboBox_stk = new IQComboBox();
        sortColComboBox_stk.addItemListener(listener);

        dataTable.setRowHeight(22);
        dataTable.setModel(model);
        dataTable.setDefaultRenderer(Object.class, renderer);
        dataTable.setRowSelectionAllowed(false);
        dataTable.setShowGrid(false);
        dataTable.setIntercellSpacing(new Dimension(0, 0));
        dataTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        // add on 2010-07-26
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
                                                                                  info.getCode()));
                            }
                            return;
                        }
                    }

                    if (e.getClickCount() == 2) {
                        int col = dataTable.getSelectedColumn();
                        boolean col10Click = (col == 10 && (renderer.getSecType() == AShareTopFiftySecPanel.TYPE_ASHARE
                                || renderer.getSecType() == AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_HIGHT
                                || renderer.getSecType() == AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_LOW
                                || renderer.getSecType() == AShareTopFiftySecPanel.TYPE_ASHARE_STK_UP_LIMIT || renderer
                                .getSecType() == AShareTopFiftySecPanel.TYPE_ASHARE_STK_DOWN_LIMIT));
                        if (col10Click) {
                            String industryName = (String) dataTable.getModel().getValueAt(row, col);
                            if (industryName != null) {
                                Integer functionViewId = IQClient.SECTOR_ID;
                                Object option = StaticConst.SCREENOPTION_SECTOR_INDUSTRY;
                                if (StaticDataController.isAShareCode(info.getCode())) {
                                    functionViewId = IQClient.SH_ASHARES_SECTORE_ID;
                                    if (StaticDataController.isSHShareCode(info.getCode())) {
                                        option = StaticConst.SCREENOPTION_SH_SHARE_SECTOR_INDUSTRY;
                                    } else if (StaticDataController.isSZShareCode(info.getCode())) {
                                        option = StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_INDUSTRY;
                                    }
                                }
                                Map map = IQController.putCode(functionViewId, info.getCode());
                                map.put(StaticConst.SCREENPARAM_OPTION, option);
                                IQController.getInstance().userPressedMenuitem(functionViewId, map);
                            }
                        }
                        if (col == 1 || col == 2) {
                            if (info != null) {
                                forward(info.getCode());
                            }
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

        JTableHeader th = dataTable.getTableHeader();
        th.setResizingAllowed(false);

        th.setReorderingAllowed(false);
        th.setDefaultRenderer(renderer);

        scrollPane.getViewport().add(dataTable);

        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        cornerLabel.setOpaque(true);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, cornerLabel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        setTableColumnWidth();
        this.layoutGUI();

        // To handle scroll Event. added by Rocky
        bar = scrollPane.getVerticalScrollBar();

        bar.addAdjustmentListener(new AdjustmentListener() {
            public void adjustmentValueChanged(AdjustmentEvent e) {
                if (orderIndex == 5 || orderIndex == 6 || orderIndex == 7 || orderIndex == 8) {
                    int startIndex = Math.round((float) model.getRowCount() * e.getValue() / bar.getMaximum());

                    BoundedRangeModel barModel = bar.getModel();

                    int endIndex = Math.round((float) model.getRowCount() * (e.getValue() + barModel.getExtent())
                            / bar.getMaximum()) - 1;

                    rollbar(startIndex, endIndex);

                }
            }
        });

    }

    private synchronized void rollbar(final int startIndex, final int endIndex) {
        synchronized (dataAccess) {
            if (endIndex > (dataAccess.getStartIndex() + cacheRecordNumber - 1)
                    || startIndex < dataAccess.getStartIndex()) {
                if (seqNo != -1 && dataAccess.getDataList().size() != 0) {
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            int newstartIndex = startIndex - 20;
                            if (newstartIndex < 0)
                                newstartIndex = 0;
                            cacheRecordNumber = endIndex - startIndex + 40;

                            if (orderIndex == 5 || orderIndex == 6) {// only handle 52week high or low
                                seqNo = screen.getCommandController()
                                        .subscribeCodeSorting(REQ_ID, seqNo, code, sortFieldIdArray[orderIndex],
                                                              sortDirArray[orderIndex], newstartIndex,
                                                              cacheRecordNumber, screen);
                            }
                            if (orderIndex == 7 || orderIndex == 8) {
                                 List<String> filterStrList = new ArrayList<String>();
                                if (orderIndex == 7) {
                                    // 327=1 is upLimit
                                    filterStrList.add("327=1");
                                } else {
                                    // 327=2 is downLimit
                                    filterStrList.add("327=2");
                                }
								
                                SortOrder sortOrder = new SortOrder();
                                SortFieldInfo fieldInfo = new SortFieldInfo(sortFieldIdArray[orderIndex],
                                        sortDirArray[orderIndex]);
                                sortOrder.addOrder(fieldInfo);
                                seqNo = screen.getCommandController().subscribeCodeSorting(REQ_ID, seqNo,
                                                                                           Sender.COMMAND_ADD_SNAPSHOT,
                                                                                           code, sortOrder,
                                                                                           filterStrList,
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
    }

    private synchronized void changeTableStructure(int colType) {
        model.setSecType(colType);
        renderer.setSecType(colType);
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
                final int totalRecordinServer = struct.getListSize();
                this.cacheRecordNumber = codeListSize;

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

                        if (isNeedupdate == true) {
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

            if (escaptedTime > 500 && updatedTimes > 1 && rowSet.size() > 1) {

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
                    // model.fireTableDataChanged();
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
                    // The way of fireTableDataChanged will update all the rows.
                }

                if (isSnapshot) {
                    // model.fireTableRowsUpdated(-1, -1);
                    model.fireTableDataChanged();
                }

                rowSet.clear();
            }// end of synchronized

        }

    }

    MyRunnable myRunnable = new MyRunnable();
    private int colType;

    public void updaterowsInTable() {
        SwingUtilities.invokeLater(myRunnable);
    }

    public synchronized void subscribeAOITurnover() {
        screen.getCommandController().subscribeCode(StaticConst.AOICODE, StaticConst.FIELDID_TURNOVER, aoiScreen);
    }

    public synchronized void unSubscribeAOITurnover() {
        List<String> list = new ArrayList();
        list.add(StaticConst.FIELDID_TURNOVER);
        screen.getCommandController().unSubscribeCode(StaticConst.AOICODE, list, aoiScreen);
        aoiTurnover = null;
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("AShareTitleBarBGColor");
        topPanel.setBackground(bgColor);
        
        cornerLabel.setBackground(ResManager.getColor("RowBGColor_1"));
        scrollPane.getViewport().setBackground(ResManager.getColor("BackgroundColour"));
        renderer.setColor();
        if (dataAccess.getDataList().size() > 0)
            model.fireTableDataChanged();

        dataTable.getTableHeader().setBackground(ResManager.getColor("BackgroundColour"));

        tabPanel.setBackground(null);
        tabPanel.setTabSelectedTextColor(Color.YELLOW);
        tabPanel.setTabUnSelectedTextColor(Color.WHITE);
        tabPanel.setLineColor(Color.white);
        
        remark.setForeground(Color.WHITE);
       
    }

    public void setFont() {
        ScreenViewType type = screen.getScreenViewType();
        switch (type) {
        case MIQ_DQ:
        case MIQ: {
            this.setFont_MIQ();
            break;
        }
        default: {
            this.setFont_FIQ();
            break;
        }
        }

        tabPanel.setFont();
        tabPanel.setTabSelectedTextFont(ResManager.getFont("ShHkSectorScreen.SH_HK_OverviewSelectedTypeFont"));
        tabPanel.setBaseFont(ResManager.getFont("ShHkSectorScreen.SH_HK_OverviewFont"));
        remark.setFont(ResManager.getFont("ShHkSectorScreen.QuotaInfor"));
    }

    private void setFont_FIQ() {
        titleBarSmallFont = ResManager.getFont("TitleBarSmallFont");
        sortColComboBox_stk.setBaseFont(titleBarSmallFont);

        renderer.setFont();

    }

    public void setText() {
        String top50Txt = ResManager.getText("SectorScreen.Top50");
        String stkTxt = ResManager.getText("SectorScreen.Stock");

        String blankStr = "";
        if (ResManager.getLanguage() == ResManager.ENG) {
            blankStr = " ";
        }

        int selectedIdx = -1;

        // Stock Sort ComboBox
        selectedIdx = sortColComboBox_stk.getSelectedIndex();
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
        sortColComboBox_stk.setModel(new DefaultComboBoxModel(sortBoxTxt_stk));
        isUserAction = false;
        sortColComboBox_stk.setSelectedIndex(selectedIdx);
        isUserAction = true;
        sortColComboBox_stk.setMaximumRowCount(sortColComboBox_stk.getModel().getSize());
        
        remark.setText(ResManager.getText("SingleQuoteScreen.ToolTip_LimitedProfessional"));

        // Warrant Sort ComboBox
        selectedIdx = (selectedIdx < 0) ? 0 : selectedIdx;

        model.setText();
        renderer.setText();
        this.setTableColumnWidth();
        if (screen instanceof MultiShHkSectorScreen) {
            setSessionStation();
        }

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

    public void setDefaultFocuse() {
        sortColComboBox_stk.requestFocusInWindow();
    }

    private void setTableColumnWidth() {
        ScreenViewType type = screen.getScreenViewType();
        switch (type) {
        case MIQ_DQ:
        case MIQ: {
            this.setTableColumnWidth_MIQ();
            break;
        }
        default: {
            this.setTableColumnWidth_FIQ_MQ();
            break;
        }
        }
    }

    private void setTableColumnWidth_MIQ() {
        int secType = model.getSecType();
        switch (secType) {
        case TopFiftySecPanel4MQ.TYPE_STK_COMMON: {
            Util.setColumnWidth(dataTable, this.getNewColumnWidth(dataTable, miqBaseTableColumnWidth_stk_common));
            break;
        }
        case TopFiftySecPanel4MQ.TYPE_STK_52W_HIGHT:
        case TopFiftySecPanel4MQ.TYPE_STK_52W_LOW:
        case AShareTopFiftySecPanel.TYPE_ASHARE_STK_UP_LIMIT:
        case AShareTopFiftySecPanel.TYPE_ASHARE_STK_DOWN_LIMIT: {
            Util.setColumnWidth(dataTable, this.getNewColumnWidth(dataTable, miqBaseTableColumnWidth_stk_52w_hl));
            break;
        }
        case TopFiftySecPanel4MQ.TYPE_WAR_CBBC: {
            Util.setColumnWidth(dataTable, this.getNewColumnWidth(dataTable, miqBaseTableColumnWidth_war_cbbc));
            break;
        }
        }

    }

    private void setTableColumnWidth_FIQ_MQ() {
        int secType = model.getSecType();

        switch (secType) {
        case AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_HIGHT:
        case AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_LOW:
        case AShareTopFiftySecPanel.TYPE_ASHARE_STK_UP_LIMIT:
        case AShareTopFiftySecPanel.TYPE_ASHARE_STK_DOWN_LIMIT:
        case AShareTopFiftySecPanel.TYPE_ASHARE: {
            // Rocky: default Total width = 890 ;
            // 24, 70, 142, 65, 75, 81, 80, 80, 80, 75, 251, 43, 62
            int adjust = 8;
//            Util.setColumnWidth(dataTable,  this.getNewColumnWidth(dataTable,new int[] { 30 + adjust, 60 + adjust, 125, 65 + adjust, 75 + adjust,
//                    81 + adjust, 80 + adjust, 80 + adjust, 80 + adjust, 90 + adjust, 251 + adjust, 43 + adjust,
//                    62 + adjust }));
            Util.setColumnWidth(dataTable,  this.getNewColumnWidth(dataTable,new int[] { 24, 50 + adjust, 135, 70 , 62,
                    95, 85, 84, 72, 90 + adjust, 251 + adjust, 43 + adjust,
                    62 + adjust }));
            break;
        }
        }
    }

    public boolean isActive() {
        return isActive;
    }

    public synchronized void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                subscribeAOITurnover();
                // judge right
                if (!(AccessRightController.getInstance().isHaveSHShareAccessRight() && AccessRightController
                        .getInstance().isHaveSZShareAccessRight())) {
                    if (!AccessRightController.getInstance().isHaveSHShareAccessRight()
                            && AccessRightController.getInstance().isHaveSZShareAccessRight()) {
                        tabPanel.setSelectedIndex(1);
                    } else if (!AccessRightController.getInstance().isHaveSZShareAccessRight()
                            && AccessRightController.getInstance().isHaveSHShareAccessRight()) {
                        tabPanel.setSelectedIndex(0);
                    }
                }
                filterChanged();
            } else {
                dataAccess.setHighlightCode(null);
                unSubscribeAOITurnover();
                List<String>[] codeList = dataAccess.changeCodeList(new ArrayList<String>());
                if (codeList != null && codeList.length == 2 && codeList[0].size() != 0) {
                    screen.getCommandController().unSubscribeCode(codeList[0], fieldIds, screen);
                }
                if (seqNo != -1) {
                    screen.getCommandController().unSubscribeCodeSorting(REQ_ID, seqNo,
                                                                         sortFieldIdArray[oldOrderIndex], screen);
                    seqNo = -1;
                }
            }
        }
    }

    private void showSzRemak(){
        
        remark.setVisible(false);
        MultiShHkSectorScreen multiScreen = (MultiShHkSectorScreen) screen;
        if (tabPanel.getSelectedIndex() == SectorConst.TAB_SZ_STOCK) {
            if (multiScreen.getViewType() == IQViewPort.HORIZONTAL_VIEW_PORT) {
                remark.setVisible(true);    
            }
        }
    }
    
    /**
     * Ugly code
     */
    protected synchronized void filterChanged() {
        
        this.showSzRemak();
        
        if (tabPanel.getSelectedIndex() == SectorConst.TAB_SZ_STOCK) {
        	topSession[1] = "SZ";
        }else{
        	topSession[1] = "SH";
        }
        
        this.saveSessionForMutiQ();
        
        if (isActive) {
            dataAccess.setStartIndex(0);
            bar.setValue(0);
            boolean filterEnabled = false;
            if (tabPanel.getSelectedIndex() == SectorConst.TAB_SZ_STOCK) {
                code = "11";
            } else {
                code = "9";
            }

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

            if (orderIndex == 7 || orderIndex == 8) {
                List<String> filterStrList = new ArrayList<String>();
                if (orderIndex == 7) {
                    filterStrList.add("327=1");
                    // filterStrList.add(sortFieldIdArray[0] + ">0"); 
                } else {
                    filterStrList.add("327=2");
                    // filterStrList.add(sortFieldIdArray[0] + "<0");
                }
                SortOrder sortOrder = new SortOrder();
                SortFieldInfo fieldInfo = new SortFieldInfo(sortFieldIdArray[orderIndex], sortDirArray[orderIndex]);
                sortOrder.addOrder(fieldInfo);
                seqNo = screen.getCommandController().subscribeCodeSorting(REQ_ID, seqNo, Sender.COMMAND_ADD_SNAPSHOT,
                                                                           code, sortOrder, filterStrList, start,
                                                                           recordNum, screen);
            }

            else {
                if (!filterEnabled) {
                    seqNo = screen.getCommandController().subscribeCodeSorting(REQ_ID, -1, code,
                                                                               sortFieldIdArray[orderIndex],
                                                                               sortDirArray[orderIndex], start,
                                                                               recordNum, screen);
                } else {
                    SortOrder sortOrder = new SortOrder();
                    sortOrder.addOrder(new SortFieldInfo(sortFieldIdArray[orderIndex], sortDirArray[orderIndex]));
                    List<String> filters = new ArrayList<String>();
					if (orderIndex == 0) {
						filters.add(sortFieldIdArray[0] + ">0");  // 36 --> change FID
                    } else if (orderIndex == 1) {
                    	filters.add(sortFieldIdArray[1] + "<0");   //Change FID
                    }else if (orderIndex <= 4) {
                    	filters.add(StaticConst.FIELDID_TURNOVER + ">0"); 
					}
                    seqNo = screen.getCommandController().subscribeCodeSorting(REQ_ID, -1, code, sortOrder, filters,
                                                                               start, recordNum, screen);
                    
                }
            }
            
            oldOrderIndex = orderIndex;
            Runnable runnable = new Runnable() {
                public void run() {
                    scrollPane.getVerticalScrollBar().setValue(scrollPane.getVerticalScrollBar().getMinimum());
                }
            };
            SwingUtilities.invokeLater(runnable);
            recordNum = defaultRecordNum;
            model.fireTableDataChanged();
        }
    }

    private synchronized void changeOrderType(int index) {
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
                    if ((box == sortColComboBox_stk)) {
                        changeOrderType(idx);
                        topSession[0] = String.valueOf(idx);
                    }
                    saveSessionForMutiQ();
                }
            }
        }
    }

    public void saveSessionForMutiQ() {
        if (screen instanceof MultiShHkSectorScreen) {
        	ShHkTopRankScreenBuilder.mutiPortMap.put(posViewTarget, topSession[0] + "#" + topSession[1] + "#"
                    + topSession[2]);
        }
        
        
    }

    /** The index for the label in the topfiftypanel */
    int topFiftyIndex = 0;
    List<IQLabel> labList = new ArrayList<IQLabel>();

    public synchronized void changeTypeInFifty() {
        if ((!AccessRightController.getInstance().isHaveSHShareAccessRight() && AccessRightController.getInstance()
                .isHaveSZShareAccessRight())
                || (AccessRightController.getInstance().isHaveSHShareAccessRight() && !AccessRightController
                        .getInstance().isHaveSZShareAccessRight())) {
            return;
        }
        tabPanel.setSelectedIndex((tabPanel.getSelectedIndex() + 1) % 2);
        filterChanged();
    }

    /********************************** MIQ **********************************/
    public ShHkTopFiftySecPanel4MQ(Screen screen) {
        super();
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    // 24, 70, 142, 65, 75, 81, 80, 80, 80, 75, 251, 43, 62
    private int[] miqBaseTableColumnWidth_stk_common = new int[] { 23, 44, 110, 52, 46, 57, 62, 61, 53, 110, 54 };
    private int[] miqBaseTableColumnWidth_stk_52w_hl = new int[] { 23 + 3, 44, 110, 65, 46, 57, 50, 62, 61, 53, 110, 54 };
    private int[] miqBaseTableColumnWidth_war_cbbc = new int[] { 23, 44, 110, 52, 46, 57, 62, 55, 53, 60 };
    private String posViewTarget;

    private int[] getNewColumnWidth(IQTable table, int[] baseColumnWidth) {
        int[] newColumnWidth = new int[baseColumnWidth.length];
        for (int i = 0; i < baseColumnWidth.length; i++) {
            newColumnWidth[i] = (int) (baseColumnWidth[i] * table.getXratio());
        }
        return newColumnWidth;
    }

    private IQTable createIQTable() {
        IQTable table = null;
        ScreenViewType type = screen.getScreenViewType();
        switch (type) {
        case MIQ:
        case MIQ_DQ: {
            table = new IQTable() {
                @Override
                public void setXratio(double xratio) {
                    super.setXratio(xratio);
                    setTableColumnWidth();
                }
            };
            break;
        }
        default: {
            table = new IQTable() {
                @Override
                public void setXratio(double xratio) {
                    super.setXratio(xratio);
                    setTableColumnWidth();
                }
            };
            break;
        }
        }
        return table;
    }

    private void layoutGUI() {
        ScreenViewType type = screen.getScreenViewType();
        switch (type) {
        case MIQ: {
            this.layoutGUI_MIQ();
            break;
        }
        case MIQ_DQ: {
            this.layoutGUI_MIQ_DQ();
            break;
        }
        default: {
            this.layoutGUI_FIQ_MQ();
            break;
        }
        }
    }
    
    private void layoutGUI_FIQ_MQ() {
        double width = 780d;
        double height = 590d;
        double topHeight = 40d;
        double remarkWidth = 0.0d;
        
        this.showSzRemak();
        
        //remark.setVisible(false);
        remark.setText("");
        // added by Rocky
        MultiShHkSectorScreen multiScreen = (MultiShHkSectorScreen) screen;// do not need to class-cast

        if (multiScreen.getViewType() == IQViewPort.VERTICAL_VIEW_PORT) {
            height = 590;

        } else {
            height = (590 - MutiQuoteScreen.getDividerSize()) / 2;
        }

        if (multiScreen.getViewType() == IQViewPort.HORIZONTAL_VIEW_PORT) {
            width = 890;
            //remark.setVisible(true);
            remarkWidth =260;
            this.setText();
        } else {
            width = (890 - MutiQuoteScreen.getDividerSize()) / 2;
        }
        // ending of add by Rocky

        double[][] size = { { TableLayout.FILL }, { 40 / height, TableLayout.FILL } };

        double[][] topPanelSize = {
                { 4 / width, 195 / width, 11 / width, 190 / width, 8 / width, 8 / width, 8 / width, 8 / width,
                        3 / width, 8 / width, TableLayout.FILL, 0, 0, 0, 0, remarkWidth / width,8, MutiQuoteScreen.getControllBarWidth() },
                { 5 / topHeight, 5 / topHeight, TableLayout.FILL, 5 / topHeight, 8 / topHeight } };

        topPanel.setLayout(new TableLayout(topPanelSize));
        topPanel.setBorder(Util.createTitleBarBorder());

        topPanel.add(sortColComboBox_stk, "1, 1, 1, 3");
        
        topPanel.add(tabPanel, "3, 1, 1, 3");
        topPanel.add(remark, "15,1,15,3"); 
        
        topPanel.add(multiScreen.getBar(), "17, 1, 17, 3");

        this.setLayout(new TableLayout(size));
        this.add(topPanel, "0,0"); // head part. combox part,
        this.add(scrollPane, "0,1");// Table part
    }

    private void layoutGUI_MIQ() {
        final double BW = 580D;
        final double BH = 310D;
        final double TITLE_BAR_HEIGHT = 20D;

        double[][] topPanelSize = {
                { 2, 155 / BW, 3 / BW, 40 / BW, 8 / BW, 54 / BW, 8 / BW, 47 / BW, 3 / BW, 60 / BW, TableLayout.FILL,
                        8 / BW, 30 / BW, 8 / BW, 30 / BW, 8 / BW, 40 / BW },
                { 1 / TITLE_BAR_HEIGHT, 3 / TITLE_BAR_HEIGHT, TableLayout.FILL, 3 / TITLE_BAR_HEIGHT,
                        1 / TITLE_BAR_HEIGHT } };
        topPanel.setLayout(new TableLayout(topPanelSize));
        topPanel.add(sortColComboBox_stk, "1, 1, 1, 3");

        dataTable.setBaseRowHeight(16);

        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { 20 / BH, TableLayout.FILL } }));
        this.add(topPanel, "0,0");
        this.add(scrollPane, "0,1");
    }

    private void layoutGUI_MIQ_DQ() {
        final double BW = 560D;
        final double BH = 310D / 2;
        final double TITLE_BAR_HEIGHT = 20D;

        double[][] topPanelSize = {
                { 2, 155 / BW, 3 / BW, 40 / BW, 8 / BW, 54 / BW, 8 / BW, 47 / BW, 3 / BW, 60 / BW, TableLayout.FILL,
                        8 / BW, 30 / BW, 8 / BW, 30 / BW, 8 / BW, 40 / BW },
                { 1 / TITLE_BAR_HEIGHT, 3 / TITLE_BAR_HEIGHT, TableLayout.FILL, 3 / TITLE_BAR_HEIGHT,
                        1 / TITLE_BAR_HEIGHT } };
        topPanel.setLayout(new TableLayout(topPanelSize));
        topPanel.add(sortColComboBox_stk, "1, 1, 1, 3");

        dataTable.setBaseRowHeight(17);

        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { 20 / BH, TableLayout.FILL } }));
        this.add(topPanel, "0,0");
        this.add(scrollPane, "0,1");
    }

    public void setFont_MIQ() {
        titleBarSmallFont = ResManager.getFont("MiqTopRankingScreen.TitleBarNormalFont");
        sortColComboBox_stk.setBaseFont(titleBarSmallFont);
    }

    private void forward(String code) {
        ScreenViewType type = screen.getScreenViewType();
        switch (type) {
        case MIQ: {
            IQClient.getInstance().getIqController().userPressedMenuitem(
                                                                         IQClient.MED_SINGLE_QUOTE_ID,
                                                                         IQController
                                                                                 .putCode(IQClient.MED_SINGLE_QUOTE_ID,
                                                                                          code));
            break;
        }
        case MIQ_DQ: {
            MiqDQScreen.getInstance().getFixScreen().changeSecCode(code);
            break;
        }
        default: {
            MutiQuoteScreen.getMainControlPluginScreen().changeSecCode(code);
            break;
        }
        }
    }

    /********************************** MIQ **********************************/
    private int setRecordNum(int selecteIndex) {
        int returnValue = 0;
        if (selecteIndex == 5 || selecteIndex == 6) {
            returnValue = this.maxRecordNum;
        } else {
            returnValue = this.recordNum;
        }
        return returnValue;
    }

    public void setPosViewTarget(String posViewTarget) {
        this.posViewTarget = posViewTarget;
       }

    public void destory() {
        this.screen = null;
        this.removeAll();
    }

}
