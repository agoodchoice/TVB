package com.etnet.ui.sector.multiSector;

import static com.etnet.client.StaticConst.SCREENOPTION_NEWS_ETNETNEWS;
import static com.etnet.client.StaticConst.SCREENOPTION_SECTOR_INDUSTRY;
import static com.etnet.client.StaticConst.SCREENPARAM_OPTION;
import info.clearthought.layout.TableLayout;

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
import com.etnet.ui.miq.dualquote.MiqDQScreen;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.MutiQuoteScreen;
import com.etnet.ui.mutiquote.temp.TopRankScreenBuilder;
import com.etnet.ui.sector.SectorScreen;
import com.etnet.ui.sector.TopFiftySecPanel;
import com.etnet.ui.sector.TopFiftyTableModel;
import com.etnet.ui.toprank.bean.StockDataAccess;
import com.etnet.ui.toprank.bean.StockInfo;
import com.etnet.ui.toprank.bean.StockInfoComparator;
import com.etnet.ui.translog.Util;

public class TopFiftySecPanel4MQ extends InnerPanel {
    int viewType;
    int position;

    Font titleBarSmallFont = null;
    Font titleBarBigFont = null;
    Font highlightFont = null;
    Font headerPanelNormalTextFont;
    
    List<String> filterStrList = new ArrayList<String>();
    SortOrder sortOrder;
    
    boolean isNeedSort = true;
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
    private boolean isSnapshot = true;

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
    int maxRecordNum = 50;
    private int cacheRecordNumber = 50;
    private JScrollBar bar = null;

    static final int TYPE_STK_COMMON = 0;
    static final int TYPE_STK_52W_HIGHT = 1;
    static final int TYPE_STK_52W_LOW = 2;
    static final int TYPE_WAR_CBBC = 3;
    private int colType = TopFiftySecPanel4MQ.TYPE_STK_COMMON;

    JPanel topPanel = new JPanel();
    IQComboBox cbbcTypeBox = new IQComboBox();
    IQComboBox warrantTypeBox = new IQComboBox();
    IQScrollPane scrollPane = new IQScrollPane();

    IQLabel cornerLabel = new IQLabel();
    IQTable dataTable;
    TopFiftyTableModel model = new TopFiftyTableModel(ScreenViewType.FIQ_MQ);
    TopFiftySecTableCellRender4MQ renderer = new TopFiftySecTableCellRender4MQ();

    int cbbcType = 0;
    int warrantType = 0;
    int orderIndex = 0;
    static String[] sortDirArray = { "D", "A", "D", "D", "D", "D", "D" };
    static String[] sortFieldIdArray = new String[7];
    // static String[] warrantTypeArray = { "", "CALL", "PUT" };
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
    private LinkLbListener linkLbListener = new LinkLbListener();
    private ComboBoxListener listener = new ComboBoxListener();
    private IQLabel stkLinkLb;
    private IQLabel warLinkLb;
    private IQLabel cbbcLinkLb;
    private IQLabel splitLabel_01;
    private IQLabel splitLabel_02;
    private Color highLightFgColor;
    private Color linkFgColor;
    private Color spliterColor;
    private static final int SEC_TYPE_STK = 0;
    private static final int SEC_TYPE_WAR = 1;
    private static final int SEC_TYPE_CBBC = 2;
    private int currSecType = SEC_TYPE_STK;
    private IQLabel currSelectedSecTypeLb;

    private IQLabel callLb;
    private IQLabel callLegend;
    private IQLabel putLb;
    private IQLabel putLegend;
    private IQLabel bullLb;
    private IQLabel bullLegend;
    private IQLabel bearLb;
    private IQLabel bearLegend;
    private IQLabel calledLb;
    private IQLabel calledLegend;

    private Vector<String> sortBoxTxt_stk = new Vector<String>();
    private Vector<String> sortBoxTxt_war = new Vector<String>();
    private Vector<String> sortBoxTxt_cbbc = new Vector<String>();
    private Vector<String> typeBoxTxt_war = new Vector<String>();
    private Vector<String> typeBoxTxt_cbbc = new Vector<String>();
    private String[] topSession = new String[3];

    static {
        sortFieldIdArray[0] = ResManager.getFieldID("perChange");
        sortFieldIdArray[1] = ResManager.getFieldID("perChange");
        sortFieldIdArray[2] = ResManager.getFieldID("turnover");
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
        // add on 2011-3-4, to get CBBC called or not
        fieldIds01.add(ResManager.getFieldID("Called"));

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

        fieldIds = fieldIds01;
    }

    public TopFiftySecPanel4MQ(SectorScreen screen) {
        super();
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    public TopFiftySecPanel4MQ(MultiSectorScreen screen) {
        super();
        this.screen = screen;
        if (screen.getTopSessinString() != null) {
            topSession = screen.getTopSessinString().split("#");
        } else {
            topSession = new String[] { "0", "stock", "0" };
        }
        this.createGUI();
    }

    public void setSessionStation() {
        if (topSession[1].equals("stock")) {
            changeTypeInFifty(stkLinkLb);
            if (Integer.parseInt(topSession[0]) > sortColComboBox_stk.getItemCount() - 1) {
                sortColComboBox_stk.setSelectedIndex(0);
            } else {
                sortColComboBox_stk.setSelectedIndex(Integer.parseInt(topSession[0]));
            }
        } else if (topSession[1].equals("warrant")) {
            changeTypeInFifty(warLinkLb);
            sortColComboBox_war.setSelectedIndex(Integer.parseInt(topSession[0]));
            warrantTypeBox.setSelectedIndex(Integer.parseInt(topSession[2]));
        } else if (topSession[1].equals("cbbc")) {
            changeTypeInFifty(cbbcLinkLb);
            sortColComboBox_cbbc.setSelectedIndex(Integer.parseInt(topSession[0]));
            cbbcTypeBox.setSelectedIndex(Integer.parseInt(topSession[2]));
        }
    }

    private void dataInit() {
        model.setDataAccess(dataAccess);
        renderer.setDataAccess(dataAccess);
        this.changeTableStructure(TopFiftySecPanel4MQ.TYPE_STK_COMMON);
    }

    public void createGUI() {
        dataTable = this.createIQTable();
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

        labList.add(stkLinkLb);
        labList.add(warLinkLb);
        labList.add(cbbcLinkLb);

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

        callLb = new IQLabel();
        callLegend = new IQLabel();
        putLb = new IQLabel();
        putLegend = new IQLabel();
        bullLb = new IQLabel();
        bullLegend = new IQLabel();
        bearLb = new IQLabel();
        bearLegend = new IQLabel();
        calledLb = new IQLabel();
        calledLegend = new IQLabel();

        callLegend.setOpaque(true);
        putLegend.setOpaque(true);
        bullLegend.setOpaque(true);
        bearLegend.setOpaque(true);
        calledLegend.setOpaque(true);

        callLegend.setVisible(false);
        putLegend.setVisible(false);
        bullLegend.setVisible(false);
        bearLegend.setVisible(false);
        calledLegend.setVisible(false);

        callLb.setHorizontalAlignment(SwingConstants.CENTER);
        putLb.setHorizontalAlignment(SwingConstants.CENTER);
        bullLb.setHorizontalAlignment(SwingConstants.CENTER);
        bearLb.setHorizontalAlignment(SwingConstants.CENTER);
        calledLb.setHorizontalAlignment(SwingConstants.CENTER);

        callLb.setVisible(false);
        putLb.setVisible(false);
        bullLb.setVisible(false);
        bearLb.setVisible(false);
        calledLb.setVisible(false);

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
                    if (renderer.getSecType() == TopFiftySecPanel4MQ.TYPE_STK_COMMON && columnIndex == 10) {
                        tempFlag = true;
                    } else if ((renderer.getSecType() == TopFiftySecPanel4MQ.TYPE_STK_52W_HIGHT || renderer
                            .getSecType() == TopFiftySecPanel4MQ.TYPE_STK_52W_LOW)
                            && columnIndex == 11) {
                        tempFlag = true;
                    } else if (renderer.getSecType() == TopFiftySecPanel4MQ.TYPE_WAR_CBBC && columnIndex == 9) {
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
                        if (renderer.getSecType() == TopFiftySecPanel4MQ.TYPE_WAR_CBBC) {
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
                        Map map = IQController.putCode(IQClient.SECTOR_ID, info.getCode());
                        map.put(SCREENPARAM_OPTION, SCREENOPTION_SECTOR_INDUSTRY);
                        int col = dataTable.getSelectedColumn();
                        boolean col9Click = (col == 9)
                                && renderer.getSecType() != TopFiftySecPanel4MQ.TYPE_STK_52W_HIGHT
                                && renderer.getSecType() != TopFiftySecPanel4MQ.TYPE_STK_52W_LOW; // colum = 9 and Style
                        boolean col10Click = (col == 10 && renderer.getSecType() == TopFiftySecPanel4MQ.TYPE_STK_52W_HIGHT)
                                || (col == 10 && renderer.getSecType() == TopFiftySecPanel4MQ.TYPE_STK_52W_LOW);
                        if ((col9Click || col10Click)) {
                            String industryName9Col = (String) dataTable.getModel().getValueAt(row, col);
                            industryName9Col = industryName9Col.trim();
                            if (!industryName9Col.equals("")) {
                                String industryCode = Util.getCodeIndustry(info.getCode());
                                // if not have this industry ,not link to industry screen
                                if (industryCode == null || industryCode.trim().equals("")) {
                                    return;
                                }
                                IQController.getInstance().userPressedMenuitem(IQClient.SECTOR_ID, map);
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
        cbbcTypeBox.addItemListener(listener);
        warrantTypeBox.addItemListener(listener);

        setTableColumnWidth();
        this.layoutGUI();

        // To handle scroll Event. added by Rocky
        bar = scrollPane.getVerticalScrollBar();

        bar.addAdjustmentListener(new AdjustmentListener() {
            public void adjustmentValueChanged(AdjustmentEvent e) {
                if (orderIndex == 5 || orderIndex == 6) {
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
                                seqNo = screen.getCommandController().subscribeCodeSorting(REQ_ID, seqNo, Sender.COMMAND_ADD_BOTH,
                                        code, sortOrder, filterStrList, start,
                                        recordNum, screen);                            	
                            }

                            dataAccess.setStartIndex(newstartIndex);
                            model.fireTableDataChanged();
                        }
                    });
                }
            }
        }
    }

    private synchronized void changeTableStructure(int secType) {
        model.setSecType(secType);
        renderer.setSecType(secType);
        model.fireTableStructureChanged();
        setTableColumnWidth();
    }

    private synchronized void changeFieldId(int secType) {
        switch (secType) {
        case TopFiftySecPanel4MQ.TYPE_STK_COMMON: {
            fieldIds = fieldIds01;
            break;
        }
        case TopFiftySecPanel4MQ.TYPE_STK_52W_HIGHT: {
            fieldIds = fieldIds02;
            break;
        }
        case TopFiftySecPanel4MQ.TYPE_STK_52W_LOW: {
            fieldIds = fieldIds03;
            break;
        }
        case TopFiftySecPanel4MQ.TYPE_WAR_CBBC: {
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
                    // The way of fireTableDataChanged will update all the rows.
                }

                if (isSnapshot) {
                    model.fireTableDataChanged();
                }

                rowSet.clear();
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
        highLightFgColor = ResManager.getColor("MultiTop50Screen.highLightFgColor");
        linkFgColor = ResManager.getColor("MultiTop50Screen.linkFgColor");
        spliterColor = ResManager.getColor("MultiTop50Screen.spliterColor");

        stkLinkLb.setForeground(linkFgColor);
        warLinkLb.setForeground(linkFgColor);
        cbbcLinkLb.setForeground(linkFgColor);
        splitLabel_01.setForeground(spliterColor);
        splitLabel_02.setForeground(spliterColor);

        Color bgColor = ResManager.getColor("Title_Bar_BG");
        topPanel.setBackground(bgColor);

        currSelectedSecTypeLb.setForeground(highLightFgColor);

        cornerLabel.setBackground(ResManager.getColor("RowBGColor_1"));
        scrollPane.getViewport().setBackground(ResManager.getColor("BackgroundColour"));
        renderer.setColor();
        if (dataAccess.getDataList().size() > 0)
            model.fireTableDataChanged();

        dataTable.getTableHeader().setBackground(ResManager.getColor("BackgroundColour"));

        Color callBullCodeBgColor = ResManager.getColor("CallBullCodeBgColor");
        Color putBearCodeBgColor = ResManager.getColor("PutBearCodeBgColor");
        Color calledCBBCCodeBgColor = ResManager.getColor("CalledCBBCCodeBgColor");

        callLb.setForeground(calledCBBCCodeBgColor);
        putLb.setForeground(calledCBBCCodeBgColor);
        bullLb.setForeground(calledCBBCCodeBgColor);
        bearLb.setForeground(calledCBBCCodeBgColor);
        calledLb.setForeground(calledCBBCCodeBgColor);

        callLegend.setBackground(callBullCodeBgColor);
        bullLegend.setBackground(callBullCodeBgColor);
        putLegend.setBackground(putBearCodeBgColor);
        bearLegend.setBackground(putBearCodeBgColor);
        calledLegend.setBackground(calledCBBCCodeBgColor);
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
    }

    private void setFont_FIQ() {

        titleBarBigFont = ResManager.getFont("TitleBarBigFont");
        titleBarSmallFont = ResManager.getFont("TitleBarSmallFont");
        highlightFont = ResManager.getFont("FilterNameHighlightFont");
        headerPanelNormalTextFont = titleBarSmallFont;
        sortColComboBox_stk.setBaseFont(titleBarSmallFont);
        sortColComboBox_war.setBaseFont(titleBarSmallFont);
        sortColComboBox_cbbc.setBaseFont(titleBarSmallFont);

        stkLinkLb.setBaseFont(titleBarSmallFont);
        warLinkLb.setBaseFont(titleBarSmallFont);
        cbbcLinkLb.setBaseFont(titleBarSmallFont);
        splitLabel_01.setBaseFont(titleBarSmallFont);
        splitLabel_02.setBaseFont(titleBarSmallFont);
        cbbcTypeBox.setBaseFont(titleBarSmallFont);
        warrantTypeBox.setBaseFont(titleBarSmallFont);
        currSelectedSecTypeLb.setBaseFont(highlightFont);

        callLb.setBaseFont(titleBarSmallFont);
        putLb.setBaseFont(titleBarSmallFont);
        bullLb.setBaseFont(titleBarSmallFont);
        bearLb.setBaseFont(titleBarSmallFont);
        calledLb.setBaseFont(titleBarSmallFont);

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

        callLb.setText(ResManager.getText("IQ.Call"));
        putLb.setText(ResManager.getText("IQ.Put"));
        bullLb.setText(ResManager.getText("IQ.Bull"));
        bearLb.setText(ResManager.getText("IQ.Bear"));
        calledLb.setText(ResManager.getText("TopRanking.HasCalled"));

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
        if (screen instanceof MultiSectorScreen) {
            setSessionStation();
        }
    }

    public void setDefaultFocuse() {
        switch (currSecType) {
        case TopFiftySecPanel4MQ.SEC_TYPE_STK:
            boolean isfocus = sortColComboBox_stk.requestFocusInWindow();
            if (!isfocus || !sortColComboBox_stk.isFocusable()) {
                sortColComboBox_stk.requestFocus();
            }
            break;
        case TopFiftySecPanel4MQ.SEC_TYPE_WAR:
            boolean isfocus1 = sortColComboBox_war.requestFocusInWindow();
            if (!isfocus1 || !sortColComboBox_war.isFocusable()) {
                sortColComboBox_war.requestFocus();
            }
            break;
        case TopFiftySecPanel4MQ.SEC_TYPE_CBBC:
            boolean isfocus2 = sortColComboBox_cbbc.requestFocusInWindow();
            if (!isfocus2 || !sortColComboBox_cbbc.isFocusable()) {
                sortColComboBox_cbbc.requestFocus();
            }
            break;

        default:
            break;
        }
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
        case TopFiftySecPanel4MQ.TYPE_STK_52W_LOW: {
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

        int adjust = 10;
        int adjust2 = 15;
        int add_ext = 20;

        switch (secType) {
        case TopFiftySecPanel4MQ.TYPE_STK_COMMON: {
            // Rocky: default Total width = 890 ;
            Util.setColumnWidth(dataTable, this.getNewColumnWidth(dataTable, new int[] { 30 + adjust, 45 + adjust, 135, 60 + adjust, 50 + adjust + 2,
                    62 + adjust2 + 18, 65 + add_ext, 64 + add_ext, 55 + add_ext - 3, 150, 54 + add_ext }));
            break;
        }
        case TopFiftySecPanel4MQ.TYPE_STK_52W_HIGHT:
        case TopFiftySecPanel4MQ.TYPE_STK_52W_LOW: {
          //Util.setColumnWidth(dataTable, warrColumnWidths);
            Util.setColumnWidth(dataTable, this.getNewColumnWidth(dataTable,new int[] { 30 + adjust + 8, 45 + adjust, 135, 60 + adjust, 50 + adjust + 2,
                    62 + adjust2 + 18, 65 + add_ext, 65 + add_ext, 64 + add_ext, 55 + add_ext - 3, 150, 54 + add_ext }));
            break;
        }
        case TopFiftySecPanel4MQ.TYPE_WAR_CBBC: {
            Util.setColumnWidth(dataTable, this.getNewColumnWidth(dataTable,new int[] { 30 + adjust, 45 + adjust, 145, 60, 75, 80, 85, 85, 75, 80 }));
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

    /**
     * Ugly code
     */
    protected synchronized void filterChanged() {
        if (isActive) {
            dataAccess.setStartIndex(0);
            bar.setValue(0);
            boolean filterEnabled = false;
            if (currSecType == TopFiftySecPanel4MQ.SEC_TYPE_STK) {
                code = "1";
            } else if (currSecType == TopFiftySecPanel4MQ.SEC_TYPE_WAR) {
                code = "3";
//                if (warrantType != 0)
//                    filterEnabled = true;
            } else if (currSecType == TopFiftySecPanel4MQ.SEC_TYPE_CBBC) {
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
            
            filterStrList = new ArrayList<String>();
            		
            if (!filterEnabled) {
                if (orderIndex == 0) {
                    filterStrList.add(sortFieldIdArray[0] + ">0");  // 36 --> change FID
                } else if (orderIndex == 1) {
                    filterStrList.add(sortFieldIdArray[1] + "<0");   //Change FID
                }else if (orderIndex <= 4) {
	   				filterStrList.add(StaticConst.FIELDID_TURNOVER + ">0");
				}
                
                if (currSecType == SEC_TYPE_WAR) {
                	if (warrantType != 0) {
                		filterStrList.add(securityTypeFieldId + "=" + warrantTypeArray[warrantType]);
                	}
                } else if (currSecType == SEC_TYPE_CBBC) {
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

    private synchronized void changeCBBCType(int index) {
        cbbcType = index;
        filterChanged();
    }

    private synchronized void changeWarrantType(int index) {
        warrantType = index;
        filterChanged();
    }

    private synchronized void changeOrderType(int index) {
        if (currSecType == TopFiftySecPanel4MQ.SEC_TYPE_STK) {
            if (index == 5) {
                colType = TopFiftySecPanel4MQ.TYPE_STK_52W_HIGHT;
            } else if (index == 6) {
                colType = TopFiftySecPanel4MQ.TYPE_STK_52W_LOW;
            } else {
                colType = TopFiftySecPanel4MQ.TYPE_STK_COMMON;
            }
        } else if ((currSecType == TopFiftySecPanel4MQ.SEC_TYPE_WAR)
                || (currSecType == TopFiftySecPanel4MQ.SEC_TYPE_CBBC)) {
            colType = TopFiftySecPanel4MQ.TYPE_WAR_CBBC;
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
                    if ((box == sortColComboBox_stk) || (box == sortColComboBox_war) || (box == sortColComboBox_cbbc)) {
                        changeOrderType(idx);
                        topSession[0] = String.valueOf(idx);
                    } else if (box.equals(cbbcTypeBox)) {
                        changeCBBCType(idx);
                        topSession[2] = String.valueOf(idx);
                    } else if (box.equals(warrantTypeBox)) {
                        topSession[2] = String.valueOf(idx);
                        changeWarrantType(idx);
                    }
                    saveSessionForMutiQ();
                }
            }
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
            if (lb != currSelectedSecTypeLb) {
                // remove component
                if (currSelectedSecTypeLb == stkLinkLb) {
                    topPanel.remove(sortColComboBox_stk);
                } else if (currSelectedSecTypeLb == warLinkLb) {
                    topPanel.remove(sortColComboBox_war);
                    topPanel.remove(warrantTypeBox);

                    topPanel.remove(callLegend);
                    topPanel.remove(callLb);
                    topPanel.remove(putLegend);
                    topPanel.remove(putLb);
                } else if (currSelectedSecTypeLb == cbbcLinkLb) {
                    topPanel.remove(sortColComboBox_cbbc);
                    topPanel.remove(cbbcTypeBox);

                    topPanel.remove(bullLegend);
                    topPanel.remove(bullLb);
                    topPanel.remove(bearLegend);
                    topPanel.remove(bearLb);
                    topPanel.remove(calledLegend);
                    topPanel.remove(calledLb);
                }

                // set color
                currSelectedSecTypeLb.setForeground(linkFgColor);

                currSelectedSecTypeLb.setBaseFont(headerPanelNormalTextFont);

                currSelectedSecTypeLb = lb;

                currSelectedSecTypeLb.setBaseFont(highlightFont);

                currSelectedSecTypeLb.setForeground(highLightFgColor);

                if (lb == stkLinkLb) {
                    currSecType = TopFiftySecPanel4MQ.SEC_TYPE_STK;
                    orderIndex = sortColComboBox_stk.getSelectedIndex();
                    if (orderIndex == 5) {
                        colType = TopFiftySecPanel4MQ.TYPE_STK_52W_HIGHT;
                    } else if (orderIndex == 6) {
                        colType = TopFiftySecPanel4MQ.TYPE_STK_52W_LOW;
                    } else {
                        colType = TopFiftySecPanel4MQ.TYPE_STK_COMMON;
                    }
                    topPanel.add(sortColComboBox_stk, "1, 1, 1, 3");
                    topSession[0] = String.valueOf(orderIndex);
                    topSession[1] = "stock";
                } else if (lb == warLinkLb) {
                    orderIndex = sortColComboBox_war.getSelectedIndex();
                    currSecType = TopFiftySecPanel4MQ.SEC_TYPE_WAR;
                    colType = TopFiftySecPanel4MQ.TYPE_WAR_CBBC;
                    topPanel.add(sortColComboBox_war, "1, 1, 1, 3");
                    
                    topPanel.add(warrantTypeBox, "9, 1, 9, 3");
                    
                    topSession[0] = String.valueOf(orderIndex);
                    topSession[1] = "warrant";
                    topSession[2] = String.valueOf(warrantTypeBox.getSelectedIndex());
                } else if (lb == cbbcLinkLb) {
                    orderIndex = sortColComboBox_cbbc.getSelectedIndex();
                    currSecType = TopFiftySecPanel4MQ.SEC_TYPE_CBBC;
                    colType = TopFiftySecPanel4MQ.TYPE_WAR_CBBC;
                    topPanel.add(sortColComboBox_cbbc, "1, 1, 1, 3");
                    topPanel.add(cbbcTypeBox, "9, 1, 9, 3");
                    topSession[0] = String.valueOf(orderIndex);
                    topSession[1] = "cbbc";
                    topSession[2] = String.valueOf(cbbcTypeBox.getSelectedIndex());
                }
                saveSessionForMutiQ();
                changeTableStructure(colType);
                topPanel.revalidate();
                topPanel.repaint();
                filterChanged();
            }
        }
    }

    public void saveSessionForMutiQ() {
        if (screen instanceof MultiSectorScreen) {
            TopRankScreenBuilder.mutiPortMap.put(posViewTarget, topSession[0] + "#" + topSession[1] + "#"
                    + topSession[2]);
        }
    }

    /** The index for the label in the topfiftypanel */
    int topFiftyIndex = 0;
    List<IQLabel> labList = new ArrayList<IQLabel>();

    public synchronized void changeTypeInFifty() {
        if (topFiftyIndex == 2) {
            topFiftyIndex = 0;
        } else {
            topFiftyIndex++;
        }
        IQLabel label = labList.get(topFiftyIndex);
        changeTypeInFifty(label);
    }

    public synchronized void changeTypeInFifty(IQLabel lb) {
        IQComboBox aliveColComboBox = null;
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
            currSelectedSecTypeLb.setBaseFont(titleBarSmallFont);
            currSelectedSecTypeLb = lb;
            currSelectedSecTypeLb.setBaseFont(highlightFont);
            currSelectedSecTypeLb.setForeground(highLightFgColor);

            if (lb == stkLinkLb) {
                currSecType = TopFiftySecPanel4MQ.SEC_TYPE_STK;
                orderIndex = sortColComboBox_stk.getSelectedIndex();
                if (orderIndex == 5) {
                    colType = TopFiftySecPanel.TYPE_STK_52W_HIGHT;
                } else if (orderIndex == 6) {
                    colType = TopFiftySecPanel.TYPE_STK_52W_LOW;
                } else {
                    colType = TopFiftySecPanel.TYPE_STK_COMMON;
                }
                topPanel.add(sortColComboBox_stk, "1, 1, 1, 3");
                aliveColComboBox = sortColComboBox_stk;
            } else if (lb == warLinkLb) {
                orderIndex = sortColComboBox_war.getSelectedIndex();
                currSecType = TopFiftySecPanel4MQ.SEC_TYPE_WAR;
                colType = TopFiftySecPanel.TYPE_WAR_CBBC;
                topPanel.add(sortColComboBox_war, "1, 1, 1, 3");
                topPanel.add(warrantTypeBox, "9, 1, 9, 3");
                aliveColComboBox = sortColComboBox_war;
            } else if (lb == cbbcLinkLb) {
                orderIndex = sortColComboBox_cbbc.getSelectedIndex();
                currSecType = TopFiftySecPanel4MQ.SEC_TYPE_CBBC;
                colType = TopFiftySecPanel.TYPE_WAR_CBBC;
                topPanel.add(sortColComboBox_cbbc, "1, 1, 1, 3");
                topPanel.add(cbbcTypeBox, "9, 1, 9, 3");
                aliveColComboBox = sortColComboBox_cbbc;
            }

            changeTableStructure(colType);
            aliveColComboBox.requestFocusInWindow();
            topPanel.revalidate();
            topPanel.repaint();
            filterChanged();
        }
    }

    /********************************** MIQ **********************************/
    public TopFiftySecPanel4MQ(Screen screen) {
        super();
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    private int[] miqBaseTableColumnWidth_stk_common = new int[] { 23, 44, 110, 52, 46, 57, 62, 61, 53, 110, 54 };
    private int[] miqBaseTableColumnWidth_stk_52w_hl = new int[] { 23 + 3, 44, 110, 65, 46, 57, 50, 62, 61, 53, 110, 54 };
    private int[] miqBaseTableColumnWidth_war_cbbc = new int[] { 23, 44, 110, 52, 46, 57, 62, 55, 53, 60 };
    private String posViewTarget;

    
    public static int[] getNewColumnWidth(IQTable table, int[] baseColumnWidth) {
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

        // added by Rocky
        MultiSectorScreen multiScreen = (MultiSectorScreen) screen;// do not need to class-cast

        if (multiScreen.getViewType() == IQViewPort.VERTICAL_VIEW_PORT) {
            height = 590;

        } else {
            height = (590 - MutiQuoteScreen.getDividerSize()) / 2;
        }

        if (multiScreen.getViewType() == IQViewPort.HORIZONTAL_VIEW_PORT) {
            width = 890;
        } else {
            width = (890 - MutiQuoteScreen.getDividerSize()) / 2;
        }

        // ending of add by Rocky
        double[][] size = { { TableLayout.FILL }, { 40 / height, TableLayout.FILL } };
        double[][] topPanelSize = {
                { 4 / width, 195 / width, 3 / width, 40 / width, 8 / width, 54 / width, 8 / width, 47 / width,
                        3 / width, (60+10) / width, TableLayout.FILL, 0, 0, 0, 0, 0, 0,
                        MutiQuoteScreen.getControllBarWidth() },
                { 5 / topHeight, 5 / topHeight, TableLayout.FILL, 5 / topHeight, 8 / topHeight } };

        topPanel.setLayout(new TableLayout(topPanelSize));
        topPanel.setBorder(Util.createTitleBarBorder());

        topPanel.add(sortColComboBox_stk, "1, 1, 1, 3");
        topPanel.add(stkLinkLb, "3, 1, 3, 3");
        topPanel.add(splitLabel_01, "4, 1, 4, 3");
        topPanel.add(warLinkLb, "5, 1, 5, 3");
        topPanel.add(splitLabel_02, "6, 1, 6, 3");
        topPanel.add(cbbcLinkLb, "7, 1, 7, 3");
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
        topPanel.add(stkLinkLb, "3, 1, 3, 3");
        topPanel.add(splitLabel_01, "4, 1, 4, 3");
        topPanel.add(warLinkLb, "5, 1, 5, 3");
        topPanel.add(splitLabel_02, "6, 1, 6, 3");
        topPanel.add(cbbcLinkLb, "7, 1, 7, 3");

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
        topPanel.add(stkLinkLb, "3, 1, 3, 3");
        topPanel.add(splitLabel_01, "4, 1, 4, 3");
        topPanel.add(warLinkLb, "5, 1, 5, 3");
        topPanel.add(splitLabel_02, "6, 1, 6, 3");
        topPanel.add(cbbcLinkLb, "7, 1, 7, 3");

        dataTable.setBaseRowHeight(17);

        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { 20 / BH, TableLayout.FILL } }));
        this.add(topPanel, "0,0");
        this.add(scrollPane, "0,1");
    }

    public void setFont_MIQ() {
        titleBarSmallFont = ResManager.getFont("MiqTopRankingScreen.TitleBarNormalFont");
        highlightFont = ResManager.getFont("MiqHeaderPanel.BoldTextFont");

        sortColComboBox_stk.setBaseFont(titleBarSmallFont);
        sortColComboBox_war.setBaseFont(titleBarSmallFont);
        sortColComboBox_cbbc.setBaseFont(titleBarSmallFont);

        headerPanelNormalTextFont = ResManager.getFont("MiqHeaderPanel.NormalTextFont");

        stkLinkLb.setBaseFont(headerPanelNormalTextFont);
        warLinkLb.setBaseFont(headerPanelNormalTextFont);
        cbbcLinkLb.setBaseFont(headerPanelNormalTextFont);
        splitLabel_01.setBaseFont(titleBarSmallFont);
        splitLabel_02.setBaseFont(titleBarSmallFont);
        cbbcTypeBox.setBaseFont(titleBarSmallFont);
        warrantTypeBox.setBaseFont(titleBarSmallFont);
        currSelectedSecTypeLb.setBaseFont(highlightFont);

        callLb.setBaseFont(titleBarSmallFont);
        putLb.setBaseFont(titleBarSmallFont);
        bullLb.setBaseFont(titleBarSmallFont);
        bearLb.setBaseFont(titleBarSmallFont);
        calledLb.setBaseFont(titleBarSmallFont);

        renderer.setFont_MIQ();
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
            // IQClient.getInstance().getIqController().userPressedMenuitem(IQClient.MED_SINGLE_QUOTE_ID,
            // IQController.putCode(IQClient.MED_SINGLE_QUOTE_ID, code));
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
