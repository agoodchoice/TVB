package com.etnet.ui.sector;

import static com.etnet.client.StaticConst.SCREENOPTION_NEWS_ETNETNEWS;
import static com.etnet.client.StaticConst.SCREENPARAM_OPTION;
import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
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
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.mainwindowbar.indexbar.Componet.DefaultScreen;
import com.etnet.ui.miq.ScreenViewType;
import com.etnet.ui.toprank.bean.StockDataAccess;
import com.etnet.ui.toprank.bean.StockInfo;
import com.etnet.ui.toprank.bean.StockInfoComparator;
import com.etnet.ui.translog.Util;

public class TopFiftySecPanel extends InnerPanel {
    // SectorScreen screen;
    // Font titleBarSmallFont = null;
    // Font titleBarBigFont = null;
    Font highlightFont = null;
    Font highlightFontAutoResize = null;
    Font comboBoxFont = null;
    Font wordFont = null;
    Font wordFontAutoResize = null;

    boolean isNeedSort = true;
    boolean isSnapshot = true;
    Set<Integer> rowSet = new TreeSet<Integer>();
    long previousTimeStamp = 0;
    long updatedTimes = 0;
    private java.util.Timer timer = new java.util.Timer();
    private java.util.TimerTask task = new java.util.TimerTask() {
        public void run() {
            updaterowsInTableWtihTimer();
        }
    };
    private boolean isNeedupdate = true;

    private boolean isUserAction = true;
    private boolean isActive = false;
    StockDataAccess dataAccess = new StockDataAccess();
    int seqNo = -1;
    private static final String REQ_ID = "6";
    int oldOrderIndex;
    String code;
    int start = 0;
    int recordNum = 50;
    private static final int defaultRecordNum = 50;
    int maxRecordNum = 50; // For 52 Hihg/low

    public static final int TYPE_STK_COMMON = 0;
    public static final int TYPE_STK_52W_HIGHT = 1;
    public static final int TYPE_STK_52W_LOW = 2;
    public static final int TYPE_WAR_CBBC = 3;
    private int colType = TopFiftySecPanel.TYPE_STK_COMMON;

    JPanel topPanel = new JPanel();
    IQComboBox cbbcTypeBox = new IQComboBox();
    IQComboBox warrantTypeBox = new IQComboBox();
    IQScrollPane scrollPane = new IQScrollPane();
    IQLabel cornerLabel = new IQLabel();
    IQTable dataTable = new IQTable();
    TopFiftyTableModel model = new TopFiftyTableModel(ScreenViewType.FIQ);
    TopFiftySecTableCellRender renderer = new TopFiftySecTableCellRender();

    int cbbcType = 0;
    int warrantType = 0;
    int orderIndex = 0;
    private List<String> filterStrList = new ArrayList<String>();
    private SortOrder sortOrder;
    static String[] sortDirArray = { "D", "A", "D", "D", "D", "D", "D" };
    static String[] sortFieldIdArray = new String[7];
    static String[] warrantTypeArray = { "", "CALL", "PUT","WAR_INL" };
    static String[] cbbcTypeArray = { "", "BULL", "BEAR" };
    static List<String> fieldIds = new ArrayList<String>();
    static List<String> fieldIds01 = new ArrayList<String>();
    static List<String> fieldIds02 = new ArrayList<String>();
    static List<String> fieldIds03 = new ArrayList<String>();
    static int[] reOrderArray = { StockInfoComparator.ORDERBY_STOCKCHANGEPERCENT,
            StockInfoComparator.ORDERBY_STOCKCHANGEPERCENT, StockInfoComparator.ORDERBY_TURNOVER,
            StockInfoComparator.ORDERBY_VOLUMN, StockInfoComparator.ORDERBY_NOOFTRANS,
            StockInfoComparator.ORDERBY_TURNOVER, StockInfoComparator.ORDERBY_TURNOVER };
    static boolean[] reOrderIsAsc = { false, true, false, false, false, false, false };
    static String securityTypeFieldId;

    private IQComboBox sortColComboBox_stk;
    private IQComboBox sortColComboBox_war;
    private IQComboBox sortColComboBox_cbbc;
    private JComboBox aliveColComboBox = null;
    private LinkLbListener linkLbListener = new LinkLbListener();
    private ComboBoxListener listener = new ComboBoxListener();
    private IQLabel stkLinkLb;
    private IQLabel warLinkLb;
    private IQLabel cbbcLinkLb;
    private IQLabel remarkLb; // Added by Rokcy

    private IQLabel splitLabel_01;
    private IQLabel splitLabel_02;
    private Color highLightFgColor;
    private Color linkFgColor;
    private static final int SEC_TYPE_STK = 0;
    private static final int SEC_TYPE_WAR = 1;
    private static final int SEC_TYPE_CBBC = 2;
    private int currSecType = SEC_TYPE_STK;
    private IQLabel currSelectedSecTypeLb;

    private Vector<String> sortBoxTxt_stk = new Vector<String>();
    private Vector<String> sortBoxTxt_war = new Vector<String>();
    private Vector<String> sortBoxTxt_cbbc = new Vector<String>();
    private Vector<String> typeBoxTxt_war = new Vector<String>();
    private Vector<String> typeBoxTxt_cbbc = new Vector<String>();

    private boolean isScrollbarListenerEnable = false;
    private int cacheRecordNumber = 50;
    private JScrollBar bar = null;

    double autoResizeRatio = IQController.monitorRatio;

    
    static {
        sortFieldIdArray[0] = ResManager.getFieldID("perChange");
        sortFieldIdArray[1] = ResManager.getFieldID("perChange");
        // sortFieldIdArray[2] = ResManager.getFieldID("turnover");
        sortFieldIdArray[2] = ResManager.getFieldID("Turnover_Sort4Top50");
        sortFieldIdArray[3] = ResManager.getFieldID("volume");
        sortFieldIdArray[4] = ResManager.getFieldID("noOfTransaction");
        sortFieldIdArray[5] = ResManager.getFieldID("52WeekNHigh");
        sortFieldIdArray[6] = ResManager.getFieldID("52WeekNLow");
        securityTypeFieldId = ResManager.getFieldID("secType");

        /* Warrant/CBBC, Stock field ID list */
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
        // add on 2011-6-3, to get CBBC called or not
        fieldIds01.add(ResManager.getFieldID("Called"));
        fieldIds01.add(ResManager.getFieldID("currency"));
        fieldIds01.add(ResManager.getFieldID("Turnover_Sort4Top50"));

        /* Stock field ID list, include "high" field */
        fieldIds02.add(ResManager.getFieldID("code"));
        fieldIds02.add(ResManager.getFieldID("nameTChi"));
        fieldIds02.add(ResManager.getFieldID("nameSChi"));
        fieldIds02.add(ResManager.getFieldID("nameEng"));
        fieldIds02.add(ResManager.getFieldID("nominal"));
        fieldIds02.add(ResManager.getFieldID("change"));
        fieldIds02.add(ResManager.getFieldID("perChange"));
        fieldIds02.add(ResManager.getFieldID("high"));
        fieldIds02.add(ResManager.getFieldID("turnover"));
        fieldIds02.add(ResManager.getFieldID("volume"));
        fieldIds02.add(ResManager.getFieldID("noOfTransaction"));
        fieldIds02.add(ResManager.getFieldID("currency"));
        fieldIds01.add(ResManager.getFieldID("Turnover_Sort4Top50"));

        /* Stock field ID list, include "low" field */
        fieldIds03.add(ResManager.getFieldID("code"));
        fieldIds03.add(ResManager.getFieldID("nameTChi"));
        fieldIds03.add(ResManager.getFieldID("nameSChi"));
        fieldIds03.add(ResManager.getFieldID("nameEng"));
        fieldIds03.add(ResManager.getFieldID("nominal"));
        fieldIds03.add(ResManager.getFieldID("change"));
        fieldIds03.add(ResManager.getFieldID("perChange"));
        fieldIds03.add(ResManager.getFieldID("low"));
        fieldIds03.add(ResManager.getFieldID("turnover"));
        fieldIds03.add(ResManager.getFieldID("volume"));
        fieldIds03.add(ResManager.getFieldID("noOfTransaction"));
        fieldIds03.add(ResManager.getFieldID("currency"));
        fieldIds01.add(ResManager.getFieldID("Turnover_Sort4Top50"));

        fieldIds = fieldIds01;
    }

    public TopFiftySecPanel(Screen screen) {
        super();
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    private void dataInit() {
        model.setDataAccess(dataAccess);
        renderer.setDataAccess(dataAccess);
        this.changeTableStructure(TopFiftySecPanel.TYPE_STK_COMMON);
    }

    public void createGUI() {
        dataInit();

        sortColComboBox_stk = new IQComboBox();
        sortColComboBox_war = new IQComboBox();
        sortColComboBox_cbbc = new IQComboBox();
        sortColComboBox_stk.addItemListener(listener);
        sortColComboBox_war.addItemListener(listener);
        sortColComboBox_cbbc.addItemListener(listener);
        stkLinkLb = new IQLabel();
        warLinkLb = new IQLabel();
        cbbcLinkLb = new IQLabel();
        this.remarkLb = new IQLabel(" Remark: Sorted by Turnover in HKD");
        this.remarkLb.setHorizontalAlignment(SwingConstants.CENTER);

        labList.add(stkLinkLb);
        labList.add(warLinkLb);
        labList.add(cbbcLinkLb);
        // InputMap inputMap = this.getInputMap(WHEN_IN_FOCUSED_WINDOW);
        // inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_SUBTRACT, 0), "scrollUp");
        // inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ADD, 0), "scrollDown");
        // ActionMap actionMap = this.getActionMap();
        // actionMap.put("scrollUp", scrollPane.getUpAction());
        // actionMap.put("scrollDown", scrollPane.getDownAction());

        stkLinkLb.setHorizontalAlignment(SwingConstants.CENTER);
        warLinkLb.setHorizontalAlignment(SwingConstants.CENTER);
        cbbcLinkLb.setHorizontalAlignment(SwingConstants.CENTER);
        stkLinkLb.addMouseListener(linkLbListener);
        warLinkLb.addMouseListener(linkLbListener);
        cbbcLinkLb.addMouseListener(linkLbListener);
        currSelectedSecTypeLb = stkLinkLb;

        splitLabel_01 = new IQLabel();
        splitLabel_02 = new IQLabel();
        splitLabel_01.setHorizontalAlignment(SwingConstants.CENTER);
        splitLabel_02.setHorizontalAlignment(SwingConstants.CENTER);

        double width = 780d;
        double height = 590d;
        //double topHeight = 33d;
        //  autoResizeRatio =1;
        double topHeight = 33d * autoResizeRatio;

        double[][] topPanelSize = {
                { (int) (5 * autoResizeRatio), (int) (240 * autoResizeRatio), (int) (50 * autoResizeRatio),
                        (int) (45 * autoResizeRatio), (int) (8 * autoResizeRatio), (int) (60 * autoResizeRatio),
                        (int) (8 * autoResizeRatio), (int) (55 * autoResizeRatio), (int) (10 * autoResizeRatio),
                        (int) (80 * autoResizeRatio), UnResizableTableLayout.FILL, (int) (5 * autoResizeRatio) },

                { 5 * autoResizeRatio, UnResizableTableLayout.FILL, 5 * autoResizeRatio } };

        //double[][] size = { { UnResizableTableLayout.FILL }, { 33, UnResizableTableLayout.FILL } };
        double[][] size = { { UnResizableTableLayout.FILL }, { topHeight, UnResizableTableLayout.FILL } };

        //        double[][] topPanelSize = {
        //                { 5 / width, 240 / width, 50 / width, 40 / width, 8 / width, 55 / width, 8 / width, 50 / width,
        //                        10 / width, 60 / width, UnResizableTableLayout.FILL, 5 / width },
        //                        
        //                { 5 / 33d, UnResizableTableLayout.FILL, 5 / 33d } };

        topPanel.setLayout(new UnResizableTableLayout(topPanelSize));

        //        double[][] size = { { TableLayout.FILL }, { topHeight, TableLayout.FILL } };
        //        double[][] topPanelSize = {
        //                { 5 / width, 240 / width, 50 / width, 40 / width, 8 / width, 55 / width, 8 / width, 50 / width,
        //                        10 / width, 60 / width, TableLayout.FILL, 5 / width },
        //                { 5 / 33d, TableLayout.FILL, 5 / 33d } };
        //        topPanel.setLayout(new TableLayout(topPanelSize));
        topPanel.add(sortColComboBox_stk, "1, 1");

        topPanel.add(stkLinkLb, "3, 1");
        topPanel.add(splitLabel_01, "4, 1");
        topPanel.add(warLinkLb, "5, 1");
        topPanel.add(splitLabel_02, "6, 1");
        topPanel.add(cbbcLinkLb, "7, 1");
        topPanel.add(this.remarkLb, "10, 1");
        this.remarkLb.setVisible(false);

        dataTable.setRowHeight((int) (22 * autoResizeRatio));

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
                    if (renderer.getSecType() == TopFiftySecPanel.TYPE_STK_COMMON && columnIndex == 11) {
                        tempFlag = true;
                    } else if ((renderer.getSecType() == TopFiftySecPanel.TYPE_STK_52W_HIGHT || renderer.getSecType() == TopFiftySecPanel.TYPE_STK_52W_LOW)
                            && columnIndex == 12) {
                        tempFlag = true;
                    } else if (renderer.getSecType() == TopFiftySecPanel.TYPE_WAR_CBBC && columnIndex == 10) {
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
                        if (renderer.getSecType() == TopFiftySecPanel.TYPE_WAR_CBBC) {
                            imageIndex = renderer.getWarCbbcClickedImage(ratio);
                        } else {
                            imageIndex = renderer.getStockClickedImage(ratio);
                        }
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
                                                             IQClient.COMPANY_INFO_ID,
                                                             IQController.putCode(IQClient.COMPANY_INFO_ID, info
                                                                     .getCode()));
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
                                funcId = IQClient.SINGLE_QUOTE_ID;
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
                        if ((col == 10 && renderer.getSecType() == TopFiftySecPanel.TYPE_STK_COMMON)) {
                            String industryName = (String) dataTable.getModel().getValueAt(row, 10);
                            if (industryName != null) {
                                industryName = industryName.trim();
                                ((SectorScreen) screen).changToIndConstituentsWithSpecIndustry(industryName);
                            }
                        } else if ((col == 11 && renderer.getSecType() == TopFiftySecPanel.TYPE_STK_52W_HIGHT)
                                || (col == 11 && renderer.getSecType() == TopFiftySecPanel.TYPE_STK_52W_LOW)) {
                            String industryName = (String) dataTable.getModel().getValueAt(row, 11);
                            if (industryName != null) {
                                industryName = industryName.trim();
                                ((SectorScreen) screen).changToIndConstituentsWithSpecIndustry(industryName);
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

        /* only use for adjust layout */
        // th.setResizingAllowed(true);
        // dataTable.setShowGrid(false);
        // dataTable.setIntercellSpacing(new Dimension(1, 1));
        // dataTable.setBackground(Color.RED);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(renderer);

        scrollPane.getViewport().add(dataTable, null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        cornerLabel.setOpaque(true);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, cornerLabel);
        // scrollPane.setBorder(BorderFactory.createEmptyBorder());
        cbbcTypeBox.addItemListener(listener);
        warrantTypeBox.addItemListener(listener);

        setTableColumnWidth();

        this.setLayout(new UnResizableTableLayout(size));
        this.add(topPanel, "0,0");
        this.add(scrollPane, "0,1");
        sortColComboBox_stk.requestFocusInWindow();

        // sortColComboBox_stk.requestFocus();

        // To handle scroll Event. added by Rocky
        bar = scrollPane.getVerticalScrollBar();

        bar.addAdjustmentListener(new AdjustmentListener() {
            public void adjustmentValueChanged(AdjustmentEvent e) {
                // if (outterPanel.isActive()) {
                int secType = model.getSecType();
                if (secType == TopFiftySecPanel.TYPE_STK_52W_HIGHT || secType == TopFiftySecPanel.TYPE_STK_52W_LOW) {
                    int startIndex = Math.round((float) model.getRowCount() * e.getValue() / bar.getMaximum());

                    BoundedRangeModel barModel = bar.getModel();

                    int endIndex = Math.round((float) model.getRowCount() * (e.getValue() + barModel.getExtent())
                            / bar.getMaximum()) - 1;

                    rollbar(startIndex, endIndex);
                }
                // }
            }
        });

    }

    private synchronized void rollbar(final int startIndex, final int endIndex) {

        if (endIndex > (dataAccess.getStartIndex() + cacheRecordNumber - 1) || startIndex < dataAccess.getStartIndex()) {
            if (seqNo != -1 && dataAccess.getDataList().size() != 0) {
//                SwingUtilities.invokeLater(new Runnable() {
//                    public void run() {
                        int newstartIndex = startIndex - 20;
                        if (newstartIndex < 0)
                            newstartIndex = 0;
                        cacheRecordNumber = endIndex - startIndex + 40;
                        int secType = model.getSecType();

                        // if (orderIndex == 5 || orderIndex == 6) {// only handle 52week high or low
                        if (secType == TopFiftySecPanel.TYPE_STK_52W_HIGHT
                                || secType == TopFiftySecPanel.TYPE_STK_52W_LOW) {
//                          SwingUtilities.invokeLater(new Runnable() {
//                          public void run() {
                        	
                            seqNo = screen.getCommandController().subscribeCodeSorting(REQ_ID, seqNo, Sender.COMMAND_ADD_BOTH,
                                    code, sortOrder, filterStrList, start,
                                    recordNum, screen);
//                          }
//                          });   

                        }

                        dataAccess.setStartIndex(newstartIndex);
                        model.fireTableDataChanged();
//                    }
//                });
            }
        }
    }

    private void changeTableStructure(int secType) {
        // this.changeFieldId(secType);
        model.setSecType(secType);
        renderer.setSecType(secType);
        model.fireTableStructureChanged();
        setTableColumnWidth();
    }

    private void changeFieldId(int secType) {

        switch (secType) {
        case TopFiftySecPanel.TYPE_STK_COMMON: {
            fieldIds = fieldIds01;
            break;
        }
        case TopFiftySecPanel.TYPE_STK_52W_HIGHT: {
            fieldIds = fieldIds02;
            break;
        }
        case TopFiftySecPanel.TYPE_STK_52W_LOW: {
            fieldIds = fieldIds03;
            break;
        }
        case TopFiftySecPanel.TYPE_WAR_CBBC: {
            fieldIds = fieldIds01;
            break;
        }
        default: {
            fieldIds = fieldIds01;
            break;
        }
        }
    }

    private synchronized void clearTableData(List<String> codeList) {
        if (codeList != null) {
            List<String>[] codeArray = dataAccess.changeCodeList(codeList);
            if (codeArray != null && codeArray.length == 2) {
                List<String> removeList = codeArray[0];
                List<String> addList = codeArray[1];
                if (removeList.size() > 0) {
                    // System.err.println("removeList=" + removeList);
                    // System.err.println("fieldIds=" + fieldIds);
                    screen.getCommandController().unSubscribeCode(removeList, fieldIds, screen);
                }
                if (addList.size() > 0) {
                    // System.err.println("addList=" + addList);
                    // System.err.println("fieldIds=" + fieldIds);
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
                                    case TopFiftySecPanel.TYPE_STK_52W_HIGHT:
                                    case TopFiftySecPanel.TYPE_STK_52W_LOW: {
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
        List<String> list = new ArrayList();
        list.add(StaticConst.FIELDID_TURNOVER);
        screen.getCommandController().unSubscribeCode(StaticConst.AOICODE, list, aoiScreen);
        aoiTurnover = null;
    }

    public void setColor() {
        highLightFgColor = ResManager.getColor("TextColor");
        linkFgColor = ResManager.getColor("LinkWithoutSearchColor");
        Color textColor = ResManager.getColor("TextColor");
        // Color summaryBGColor = ResManager.getColor("SummaryBGColor");

        // Color topFiftyHeadBGColor = ResManager.getColor("TopFiftySelectedTabsBGColor");
        Color topFiftyHeadBGColor = ResManager.getColor("topFiftyHeadBGColor");

        // sortColComboBox_stk.setForeground(textColor);
        //
        // sortColComboBox_stk.setBackground(summaryBGColor);
        //
        // sortColComboBox_war.setForeground(textColor);
        // sortColComboBox_cbbc.setForeground(textColor);
        stkLinkLb.setForeground(linkFgColor);
        warLinkLb.setForeground(linkFgColor);
        cbbcLinkLb.setForeground(linkFgColor);
        splitLabel_01.setForeground(textColor);
        splitLabel_02.setForeground(textColor);
        // cbbcTypeBox.setForeground(textColor);
        // warrantTypeBox.setForeground(textColor);

        topPanel.setBackground(topFiftyHeadBGColor);

        currSelectedSecTypeLb.setForeground(highLightFgColor);

        this.remarkLb.setForeground(highLightFgColor);// Added by Rocky

        cornerLabel.setBackground(ResManager.getColor("RowBGColor_1"));
        scrollPane.getViewport().setBackground(ResManager.getColor("BackgroundColour"));
        renderer.setColor();

        model.fireTableStructureChanged();

        if (dataAccess.getDataList().size() > 0)
            model.fireTableDataChanged();

        dataTable.getTableHeader().setBackground(ResManager.getColor("BackgroundColour"));
        this.setTableColumnWidth();
        // dataTable.repaint();
    }

    public void setFont() {
        // titleBarBigFont = ResManager.getFont("TitleBarBigFont");
        // titleBarSmallFont = ResManager.getFont("TitleBarSmallFont");
        highlightFont = ResManager.getFont("SectorScreen.TopFiftySecPanel.FilterNameHighlightFont", autoResizeRatio);

        //comboBoxFont = ResManager.getFont("SectorScreen.comboBoxFont",autoResizeRatio);

        comboBoxFont = ResManager.getFont("SectorScreen.comboBoxFont", autoResizeRatio);
        wordFont = ResManager.getFont("SectorScreen.TopFiftySecPanel.wordFont", autoResizeRatio);

        sortColComboBox_stk.setFont(comboBoxFont);
        sortColComboBox_war.setFont(comboBoxFont);
        sortColComboBox_cbbc.setFont(comboBoxFont);

        stkLinkLb.setFont(wordFont);
        warLinkLb.setFont(wordFont);
        cbbcLinkLb.setFont(wordFont);
        splitLabel_01.setFont(wordFont);
        splitLabel_02.setFont(wordFont);
        cbbcTypeBox.setFont(comboBoxFont);
        warrantTypeBox.setFont(comboBoxFont);
        currSelectedSecTypeLb.setFont(highlightFont);

        this.remarkLb.setFont(wordFont);// Added by Rocky

        renderer.setFont();
    }

    public void setText() {
        String top50Txt = ResManager.getText("SectorScreen.Top50");
        String stkTxt = ResManager.getText("SectorScreen.Stock");
        String warTxt = ResManager.getText("SectorScreen.Warrant");
        String cbbcTxt = ResManager.getText("SectorScreen.CBBC");
        String splitTxt = ResManager.getText("SectorScreen.split");

        stkLinkLb.setText(stkTxt);
        warLinkLb.setText(warTxt);
        cbbcLinkLb.setText(cbbcTxt);
        splitLabel_01.setText(splitTxt);
        splitLabel_02.setText(splitTxt);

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
        sortColComboBox_stk.setModel(new DefaultComboBoxModel(sortBoxTxt_stk));
        isUserAction = false;
        sortColComboBox_stk.setSelectedIndex(selectedIdx);
        isUserAction = true;

        // Warrant Sort ComboBox
        selectedIdx = sortColComboBox_war.getSelectedIndex();
        selectedIdx = (selectedIdx < 0) ? 0 : selectedIdx;
        sortBoxTxt_war.clear();
        sortBoxTxt_war.add(top50Txt + blankStr + ResManager.getText("SectorScreen.MostUp") + blankStr + warTxt);
        sortBoxTxt_war.add(top50Txt + blankStr + ResManager.getText("SectorScreen.MostDown") + blankStr + warTxt);
        sortBoxTxt_war.add(top50Txt + blankStr + ResManager.getText("SectorScreen.Turnover") + blankStr + warTxt);
        sortBoxTxt_war.add(top50Txt + blankStr + ResManager.getText("SectorScreen.TranUnits") + blankStr + warTxt);
        sortBoxTxt_war.add(top50Txt + blankStr + ResManager.getText("SectorScreen.NumberOfTran") + blankStr + warTxt);
        sortColComboBox_war.setModel(new DefaultComboBoxModel(sortBoxTxt_war));
        isUserAction = false;
        sortColComboBox_war.setSelectedIndex(selectedIdx);
        isUserAction = true;

        // CBBC Sort ComboBox
        selectedIdx = sortColComboBox_cbbc.getSelectedIndex();
        selectedIdx = (selectedIdx < 0) ? 0 : selectedIdx;
        sortBoxTxt_cbbc.clear();
        sortBoxTxt_cbbc.add(top50Txt + blankStr + ResManager.getText("SectorScreen.MostUp") + blankStr + cbbcTxt);
        sortBoxTxt_cbbc.add(top50Txt + blankStr + ResManager.getText("SectorScreen.MostDown") + blankStr + cbbcTxt);
        sortBoxTxt_cbbc.add(top50Txt + blankStr + ResManager.getText("SectorScreen.Turnover") + blankStr + cbbcTxt);
        sortBoxTxt_cbbc.add(top50Txt + blankStr + ResManager.getText("SectorScreen.TranUnits") + blankStr + cbbcTxt);
        sortBoxTxt_cbbc.add(top50Txt + blankStr + ResManager.getText("SectorScreen.NumberOfTran") + blankStr + cbbcTxt);
        sortColComboBox_cbbc.setModel(new DefaultComboBoxModel(sortBoxTxt_cbbc));
        isUserAction = false;
        sortColComboBox_cbbc.setSelectedIndex(selectedIdx);
        isUserAction = true;

        // Warrant Type ComboBox
        selectedIdx = warrantTypeBox.getSelectedIndex();
        selectedIdx = (selectedIdx < 0) ? 0 : selectedIdx;
        typeBoxTxt_war.clear();
        typeBoxTxt_war.add(ResManager.getText("SectorScreen.All"));
        typeBoxTxt_war.add(ResManager.getText("SectorScreen.Call"));
        typeBoxTxt_war.add(ResManager.getText("SectorScreen.Put"));
        typeBoxTxt_war.add(ResManager.getText("IQ.Inline"));
        
        warrantTypeBox.setModel(new DefaultComboBoxModel(typeBoxTxt_war));
        
        isUserAction = false;
        warrantTypeBox.setSelectedIndex(selectedIdx);
        isUserAction = true;

        // CBBC Type ComboBox
        selectedIdx = cbbcTypeBox.getSelectedIndex();
        selectedIdx = (selectedIdx < 0) ? 0 : selectedIdx;
        typeBoxTxt_cbbc.clear();
        typeBoxTxt_cbbc.add(ResManager.getText("SectorScreen.All"));
        typeBoxTxt_cbbc.add(ResManager.getText("SectorScreen.Bull"));
        typeBoxTxt_cbbc.add(ResManager.getText("SectorScreen.Bear"));
        cbbcTypeBox.setModel(new DefaultComboBoxModel(typeBoxTxt_cbbc));
        isUserAction = false;
        cbbcTypeBox.setSelectedIndex(selectedIdx);
        isUserAction = true;

        model.setText();
        this.setTableColumnWidth();

        this.remarkLb.setText(ResManager.getText("SectorScreen.Remark4Turnover"));
    }

    private void setTableColumnWidth() {
        int secType = model.getSecType();
        switch (secType) {
        case TopFiftySecPanel.TYPE_STK_COMMON: {
            // Util.setColumnWidth(dataTable, new int[] { 25, 45, 135, 60, 50, 62, 65, 64, 55, 150, 54 });
            Util.setColumnWidthbyRatio(dataTable, new int[] { 24, 55, 135, 75, 60, 81, 80, 80, 43, 68, 150, 62 },
                                       autoResizeRatio);
            break;
        }
        case TopFiftySecPanel.TYPE_STK_52W_HIGHT:
        case TopFiftySecPanel.TYPE_STK_52W_LOW: {
            // Util.setColumnWidth(dataTable, new int[] { 25, 45, 135, 80, 50, 62, 60, 65, 64, 55, 150, 54 });
            Util.setColumnWidthbyRatio(dataTable, new int[] { 35, 55, 135, 80, 55, 76, 70, 81, 40, 77, 68, 150, 62 },
                                       autoResizeRatio);
            break;
        }
        case TopFiftySecPanel.TYPE_WAR_CBBC: {
            // Util.setColumnWidth(dataTable, new int[] { 25, 45, 145, 60, 75, 80, 85, 85, 75, 80 });
            Util.setColumnWidthbyRatio(dataTable, new int[] { 24, 55, 145, 60, 77, 86, 85, 85, 40, 75, 80 },
                                       autoResizeRatio);
            break;
        }
        }
    }

    public boolean isActive() {
        return isActive;
    }

    public synchronized void setActive(boolean isActive) {
        this.invalidate();
        this.repaint();
        this.invalidate();

        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                subscribeAOITurnover();
                filterChanged();
                // System.err.println("Top 50 , set focus");

                sortColComboBox_stk.requestFocusInWindow();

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
            //
        }
    }

    /**
     * Ugly code
     */
    protected synchronized void filterChanged() {
        if (isActive) {
            boolean filterEnabled = false;
            if (currSecType == TopFiftySecPanel.SEC_TYPE_STK) {
                code = "1";
            } else if (currSecType == TopFiftySecPanel.SEC_TYPE_WAR) {
                code = "3";
//                 if (warrantType != 0) 
//                   filterEnabled = true;
            } else if (currSecType == TopFiftySecPanel.SEC_TYPE_CBBC) {
                code = "2";
//                if (cbbcType != 0)
//                    filterEnabled = true;
            }

            if (seqNo != -1) {
                screen.getCommandController().unSubscribeCodeSorting(REQ_ID, seqNo, sortFieldIdArray[oldOrderIndex],
                                                                     screen);
                seqNo = -1;

                this.clearTableData(new ArrayList<String>());
                this.changeFieldId(colType);
            }
            int selectedIndex = orderIndex;
            recordNum = this.setRecordNum(selectedIndex);
            dataAccess.setOrder(reOrderArray[orderIndex]);
            dataAccess.setAsc(reOrderIsAsc[orderIndex]);

            dataAccess.setStartIndex(0);
            bar.setValue(0);

            if (!filterEnabled) {
            		
                    filterStrList = new ArrayList<String>();
                    
                    //System.err.println();
                    //if (currSecType == TopFiftySecPanel.SEC_TYPE_STK) 
                    {
	                    if (orderIndex == 0) {
	                        filterStrList.add(sortFieldIdArray[0] + ">0");  // 36 --> change FID
	                    } else if (orderIndex == 1) {
	                        filterStrList.add(sortFieldIdArray[1] + "<0");   //Change FID
	                    } else if (orderIndex == 2) {
	                        filterStrList.add(sortFieldIdArray[2] + ">0"); 
	                    } else if (orderIndex <= 4) {
							filterStrList.add(StaticConst.FIELDID_TURNOVER + ">0"); 
						}
						
	                    if (currSecType == TopFiftySecPanel.SEC_TYPE_WAR) {
	                    	if (warrantType != 0) {
	                    		filterStrList.add(securityTypeFieldId + "=" + warrantTypeArray[warrantType]);
	                    	}
	                    } else if (currSecType == TopFiftySecPanel.SEC_TYPE_CBBC) {
	                    	if (cbbcType != 0) {
	                    		filterStrList.add(securityTypeFieldId + "=" + cbbcTypeArray[cbbcType]);
	                    	}
	                    }
	                    
	                sortOrder = new SortOrder();
                    SortFieldInfo fieldInfo = new SortFieldInfo(sortFieldIdArray[orderIndex], sortDirArray[orderIndex]);
                    
                    sortOrder.addOrder(fieldInfo);
                    seqNo = screen.getCommandController().subscribeCodeSorting(REQ_ID, seqNo, Sender.COMMAND_ADD_BOTH,
                                                                               code, sortOrder, filterStrList, start,
                                                                               recordNum, screen);
                }

            }
            oldOrderIndex = orderIndex;
            // dataAccess.setShowBlankData();
            recordNum = defaultRecordNum;
            model.fireTableDataChanged();
        }
    }

    private void changeCBBCType(int index) {
        cbbcType = index;
        filterChanged();
    }

    private void changeWarrantType(int index) {
        warrantType = index;
        filterChanged();
    }

    private void changeOrderType(int index) {

        if (currSecType == TopFiftySecPanel.SEC_TYPE_STK) {
            if (index == 5) {

                colType = TopFiftySecPanel.TYPE_STK_52W_HIGHT;

            } else if (index == 6) {

                colType = TopFiftySecPanel.TYPE_STK_52W_LOW;
            } else {
                colType = TopFiftySecPanel.TYPE_STK_COMMON;
            }
        } else if ((currSecType == TopFiftySecPanel.SEC_TYPE_WAR) || (currSecType == TopFiftySecPanel.SEC_TYPE_CBBC)) {
            colType = TopFiftySecPanel.TYPE_WAR_CBBC;
        }
        changeTableStructure(colType);

        orderIndex = index;
        filterChanged();
    }

    // added by Rocky to control whether to show "Sorted by Turnover in HKD"
    private void showTurnoverRemark() {

        if (aliveColComboBox != null) {
            orderIndex = aliveColComboBox.getSelectedIndex();
            String itemText = (String) aliveColComboBox.getItemAt(orderIndex);

            String TurnvoerText = ResManager.getText("SectorScreen.Turnover");
            // int idx2 = itemText.indexOf(TurnvoerText);

            if (itemText.indexOf(TurnvoerText) >= 0) {
                remarkLb.setVisible(true);
            } else {
                remarkLb.setVisible(false);
            }

            // System.err.println("showTurnoverRemark is useful!!!");
        }
        // else {
        // System.err.println("showTurnoverRemark on use!!!!");
        // }
    }

    private class ComboBoxListener implements ItemListener {
        public void itemStateChanged(ItemEvent e) {
            // System.err.println("itemStateChanged happend!====");
            if (e.getStateChange() == ItemEvent.SELECTED) {
                JComboBox box = (JComboBox) e.getSource();
                int idx = box.getSelectedIndex();

                // String itemText = (String)e.getItem();
                // String itemText2 = (String)box.getItemAt(idx);
                //                
                // //added by Rocky to control whether to show "Sorted by Turnover in HKD"
                // String TurnvoerText = ResManager.getText("SectorScreen.Turnover");
                // int idx2 =itemText.indexOf(TurnvoerText);
                // System.err.println("itemText=" + itemText + "\t itemText2=" + itemText2 + "\t idx2=" + idx2 );
                // // System.err.println("idx=" + idx);
                //                
                // if(itemText.indexOf(TurnvoerText)>=0){
                // remarkLb.setVisible(true);
                // }else{
                // remarkLb.setVisible(false);
                // }

                if (isUserAction) {
                    if ((box == sortColComboBox_stk) || (box == sortColComboBox_war) || (box == sortColComboBox_cbbc)) {
                        changeOrderType(idx);
                        aliveColComboBox = box;
                    } else if (box.equals(cbbcTypeBox)) {
                        changeCBBCType(idx);
                    } else if (box.equals(warrantTypeBox)) {
                        changeWarrantType(idx);
                    }
                }
            }
            // added by Rocky to control whether to show "Sorted by Turnover in HKD"
            showTurnoverRemark();
        }
    }

    private class LinkLbListener extends MouseAdapter {
        @Override
        public void mouseEntered(MouseEvent e) {
            IQLabel lb = (IQLabel) e.getSource();
            if (lb != currSelectedSecTypeLb) {
                lb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        }

        @Override
        public void mouseExited(MouseEvent e) {
            IQLabel lb = (IQLabel) e.getSource();
            lb.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
        }

        @Override
        public void mouseClicked(MouseEvent e) {
            IQLabel lb = (IQLabel) e.getSource();
            changeTypeInFifty(lb);
        }

    }

    /** The index for the label in the topfiftypanel */
    int topFiftyIndex = 0;
    List<IQLabel> labList = new ArrayList<IQLabel>();

    public void changeTypeInFifty() {
        if (topFiftyIndex == 2) {
            topFiftyIndex = 0;
        } else {
            topFiftyIndex++;
        }
        IQLabel label = labList.get(topFiftyIndex);
        changeTypeInFifty(label);
    }

    public void changeTypeInFifty(IQLabel lb) {

        if (lb != currSelectedSecTypeLb) {
            // remove component
            if (currSelectedSecTypeLb == stkLinkLb) {
                topPanel.remove(sortColComboBox_stk);
            } else if (currSelectedSecTypeLb == warLinkLb) {
                topPanel.remove(sortColComboBox_war);
                topPanel.remove(warrantTypeBox);
            } else if (currSelectedSecTypeLb == cbbcLinkLb) {
                topPanel.remove(sortColComboBox_cbbc);
                topPanel.remove(cbbcTypeBox);
            }

            // set color
            currSelectedSecTypeLb.setForeground(linkFgColor);
            currSelectedSecTypeLb.setFont(wordFont);
            currSelectedSecTypeLb = lb;
            currSelectedSecTypeLb.setFont(highlightFont);
            currSelectedSecTypeLb.setForeground(highLightFgColor);

            if (lb == stkLinkLb) {
                currSecType = TopFiftySecPanel.SEC_TYPE_STK;
                orderIndex = sortColComboBox_stk.getSelectedIndex();
                if (orderIndex == 5) {
                    colType = TopFiftySecPanel.TYPE_STK_52W_HIGHT;
                } else if (orderIndex == 6) {
                    colType = TopFiftySecPanel.TYPE_STK_52W_LOW;
                } else {
                    colType = TopFiftySecPanel.TYPE_STK_COMMON;
                }
                topPanel.add(sortColComboBox_stk, "1, 1");
                aliveColComboBox = sortColComboBox_stk;

            } else if (lb == warLinkLb) {
                orderIndex = sortColComboBox_war.getSelectedIndex();
                currSecType = TopFiftySecPanel.SEC_TYPE_WAR;
                colType = TopFiftySecPanel.TYPE_WAR_CBBC;
                topPanel.add(sortColComboBox_war, "1, 1");
                topPanel.add(warrantTypeBox, "9, 1");
                aliveColComboBox = sortColComboBox_war;
            } else if (lb == cbbcLinkLb) {
                orderIndex = sortColComboBox_cbbc.getSelectedIndex();
                currSecType = TopFiftySecPanel.SEC_TYPE_CBBC;
                colType = TopFiftySecPanel.TYPE_WAR_CBBC;
                topPanel.add(sortColComboBox_cbbc, "1, 1");
                topPanel.add(cbbcTypeBox, "9, 1");
                aliveColComboBox = sortColComboBox_cbbc;
            }

            changeTableStructure(colType);
            aliveColComboBox.requestFocusInWindow();
            topPanel.revalidate();
            topPanel.repaint();
            filterChanged();

            // Added logic Turnover remark logic below by Rokcy
            orderIndex = aliveColComboBox.getSelectedIndex();
            String itemText = (String) aliveColComboBox.getItemAt(orderIndex);

            String TurnvoerText = ResManager.getText("SectorScreen.Turnover");
            int idx2 = itemText.indexOf(TurnvoerText);

            if (itemText.indexOf(TurnvoerText) >= 0) {
                remarkLb.setVisible(true);
            } else {
                remarkLb.setVisible(false);
            }

        }
    }

    public void setFocus() {

        if (currSecType == TopFiftySecPanel.SEC_TYPE_STK) {
            sortColComboBox_stk.requestFocus();
        } else if (currSecType == TopFiftySecPanel.SEC_TYPE_WAR) {
            sortColComboBox_war.requestFocus();
        } else if (currSecType == TopFiftySecPanel.SEC_TYPE_CBBC) {
            sortColComboBox_cbbc.requestFocus();
        }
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

}
