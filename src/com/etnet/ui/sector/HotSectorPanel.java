package com.etnet.ui.sector;

import static com.etnet.client.StaticConst.SCREENOPTION_NEWS_ETNETNEWS;
import static com.etnet.client.StaticConst.SCREENPARAM_OPTION;
import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.Vector;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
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
import com.etnet.storage.struct.fieldstruct.FieldInfoList;
import com.etnet.storage.struct.fieldstruct.FieldInfoStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.sector.bean.HotSectorStockInfo;
import com.etnet.ui.sector.bean.StockDataAccess;
import com.etnet.ui.sector.bean.StockInfo;
import com.etnet.ui.sector.bean.StockInfoComparator;
import com.etnet.ui.translog.Util;

public class HotSectorPanel extends InnerPanel {
    private static final long serialVersionUID = 1L;
    private Vector<String> fieldIds = new Vector<String>();
    private Vector<String> sortFieldIds = new Vector<String>();
    private IQScrollPane scrollPane = new IQScrollPane();
    private IQTable sortTable = new IQTable();
    private StockDataAccess dataAccess = new StockDataAccess(1);
    private SortTableModel model;
    private SortTableRenderer renderer;
    private SortHeaderTableRenderer headRenderer;
    public final static String HOTSECTOR_LIST = "hotsector_list";
    private String sortTableType = HOTSECTOR_LIST;
    private boolean isNeedSort = true;
    private Set<Integer> rowSet = new TreeSet<Integer>();

    private IQComboBox hotItemCbb;
    private Map<String, HotSectorStockInfo> stockInfoMap = new HashMap<String, HotSectorStockInfo>();
    private Vector<String> engBoxTxtVector = new Vector<String>();
    private Vector<String> tcBoxTxtVector = new Vector<String>();
    private Vector<String> scBoxTxtVector = new Vector<String>();
    private boolean isUserAction = true;
    private static final String CODE_STR = "81";
    private static final String FIELD_STR = "108";
    private JPanel topPanel;
    private JTableHeader th;

    private long previousTimeStamp = 0;
    private long updatedTimes = 0;
    private boolean isNeedupdate = true;
    private java.util.Timer timer = new java.util.Timer();
    boolean isSendCode = false;
    double autoResizeRatio = IQController.monitorRatio;

    private java.util.TimerTask task = new java.util.TimerTask() {
        public void run() {
            updaterowsInTableWtihTimer();
        }
    };

    public HotSectorPanel(Screen screen, JPanel topPanel) {
        this.screen = screen;
        this.topPanel = topPanel;
        initFieldIds();
        createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    private int oldItemIndex = 0;

    public void createGUI() {
        hotItemCbb = new IQComboBox();
        hotItemCbb.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    if (isUserAction) {
                        changeHotStockType();
                        oldItemIndex = hotItemCbb.getSelectedIndex();
                    }
                }
            }
        });
        
        topPanel.add(hotItemCbb, "4,1,5,1");

        model = new SortTableModel(sortTableType);
        renderer = new SortTableRenderer(sortTableType);
        headRenderer = new SortHeaderTableRenderer(sortTableType);

        double[][] size = { { UnResizableTableLayout.FILL }, { UnResizableTableLayout.FILL } };
        this.setLayout(new UnResizableTableLayout(size));
        this.add(scrollPane, "0,0");
        renderer.setDataAccess(dataAccess);
        model.setDataAccess(dataAccess);
        headRenderer.setDataAccess(dataAccess);

        scrollPane.getViewport().add(sortTable);
        sortTable.setModel(model);
        //        sortTable.setRowHeight(22);
        sortTable.setRowHeight((int) (22 * autoResizeRatio));
        sortTable.setDefaultRenderer(Object.class, renderer);
        sortTable.setRowSelectionAllowed(false);
        sortTable.setShowGrid(false);
        sortTable.setIntercellSpacing(new Dimension(0, 0));

        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, new JLabel());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        sortTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        th = sortTable.getTableHeader();
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(headRenderer);
        th.addMouseListener(new SortColumnListener(sortTable));

        sortTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                Point p = new Point(e.getX(), e.getY());
                int columnIndex = sortTable.columnAtPoint(p);
                int row = sortTable.getSelectedRow();
                StockInfo info = dataAccess.getData(row);
                if (info != null) {
                    if (columnIndex == 11) {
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
                                                             IQClient.COMPANY_INFO_ID,
                                                             IQController.putCode(IQClient.COMPANY_INFO_ID, Util
                                                                     .getDisCode(info.getCode())));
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
        hotItemCbb.requestFocusInWindow();
    }

    private void changeHotStockType() {
        String oldKey = String.valueOf(oldItemIndex);
        HotSectorStockInfo oldHotSector = stockInfoMap.get(oldKey);

        if (oldHotSector.getCodeList() != null && oldHotSector.getCodeList().size() > 0) {
            screen.getCommandController().unSubscribeCode(oldHotSector.getCodeList(), fieldIds, screen);
        }

        String key = String.valueOf(hotItemCbb.getSelectedIndex());
        HotSectorStockInfo hotSectorStockInfo = stockInfoMap.get(key);
        dataAccess.clearData();
        dataAccess.changeCodeList(hotSectorStockInfo.getCodeList());
        screen.getCommandController().subscribeCode(hotSectorStockInfo.getCodeList(), fieldIds, screen);
    }

    private void changeStockTabType() {
        dataAccess.setHighlightCode(null);
        this.clearData();
        screen.getCommandController().subscribeCode(CODE_STR, FIELD_STR, screen, Sender.COMMAND_ADD_BOTH);
        isSendCode = true;
        model.fireTableDataChanged();
        hotItemCbb.requestFocusInWindow();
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
        fieldIds.add(ResManager.getFieldID("52WkHigh"));
        fieldIds.add(ResManager.getFieldID("52WkLow"));
        fieldIds.add(ResManager.getFieldID("marketCap"));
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
    }

    private void setTableColumnWidth() {
        //        Util.setColumnWidth(sortTable, new int[] { 75, 142, 75, 65, 75, 118, 75, 75, 75, 75, 75, 69 });
        Util.setColumnWidthbyRatio(sortTable, new int[] { 75, 142, 75, 65, 75, 118, 75, 75, 75, 75, 75, 69 },
                                   autoResizeRatio);
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        if (obj instanceof QuoteQueue) {
            QuoteQueue queue = (QuoteQueue) obj;
            final boolean isSnapshot = queue.isSnapShot();
            if (queue.size() < 1) {
                return;
            }
            
            synchronized (dataAccess) {
                boolean isFID108Data = false;
                String code = queue.getStruct(0).getCode();
                
                if (CODE_STR.equals(code)) {
                    Map<String, Object> fieldValueMap = queue.getStruct(0).getFieldValueMap();
                    if (fieldValueMap.get(FIELD_STR) != null && fieldValueMap.get(FIELD_STR) instanceof FieldInfoList) {
                        isFID108Data = true;
                        FieldInfoList infoObj = (FieldInfoList) fieldValueMap.get(FIELD_STR);
                        if (infoObj.size() > 0) {
                            FieldInfoStruct struct = infoObj.getStruct(0);
                            int defaultIndex = analyseResultStr(struct.getValue());
                            if (stockInfoMap.size() > 0) {
                                sendCodeCommondToServer(defaultIndex);
                                setHotItemCbbText(defaultIndex);
                            }
                        }
                    }
                } 
                
                
                if(!isFID108Data) {
                    //If sort by code, we need to manually sort when snapshot is coming, because code  list in dataAccess is not retrieved from  NSS.
                    if(dataAccess.sortType == 0 && isSnapshot){ 
                        dataAccess.hotStockSort();
                    } 
                    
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
    }

    private void sendCodeCommondToServer(final int defaultIndex) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                HotSectorStockInfo hotSectorStockInfo = stockInfoMap.get(defaultIndex + "");
                if (hotSectorStockInfo == null) {
                    return;
                }
                dataAccess.clearData();
                model.setDataRow(hotSectorStockInfo.getCodeList().size());
                dataAccess.changeCodeList(hotSectorStockInfo.getCodeList());
                screen.getCommandController().subscribeCode(hotSectorStockInfo.getCodeList(), fieldIds, screen);
            }
        });
    }

    private int analyseResultStr(String resultStr) {
        int defaultIndex = 0;
        if (resultStr == null || "".equals(resultStr)) {
            return defaultIndex;
        }
        String[] split = resultStr.split("\\|");
        if (split == null || split.length == 0) {
            return defaultIndex;
        }
        // old select item eng name
        int selectedIdx = hotItemCbb.getSelectedIndex();
        selectedIdx = (selectedIdx < 0) ? 0 : selectedIdx;
        String oldEngName = "";
        if (stockInfoMap.get(selectedIdx + "") != null) {
            HotSectorStockInfo oldHotSector = stockInfoMap.get(selectedIdx + "");
            oldEngName = oldHotSector.getEngName();
        }

        String item = "";
        String[] split2 = null;
        String codeStr = "";
        HotSectorStockInfo hotSectorStockInfo = null;
        List<String> codeList = null;
        String[] split3 = null;
        stockInfoMap.clear();
        engBoxTxtVector.clear();
        tcBoxTxtVector.clear();
        scBoxTxtVector.clear();

        int dataIndex = 0;
        for (int i = 0; i < split.length; i++) {
            item = split[i];
            if (item == null || "".equals(item)) {
                continue;
            }
            split2 = item.trim().split(",");
            if (split2 != null && split2.length == 5) {
                hotSectorStockInfo = new HotSectorStockInfo();
                codeList = new ArrayList<String>();
                hotSectorStockInfo.setId(String.valueOf(dataIndex));
                hotSectorStockInfo.setEngName(split2[1]);
                hotSectorStockInfo.setTcName(split2[2]);
                hotSectorStockInfo.setScName(split2[3]);
                codeStr = split2[4];
                split3 = codeStr.split(" ");
                for (int j = 0; j < split3.length; j++) {
                    if (split3[j] != null && !"".equals(split3[j])) {
                        codeList.add(split3[j]);
                    }
                }
                hotSectorStockInfo.setCodeList(codeList);
                stockInfoMap.put(String.valueOf(dataIndex), hotSectorStockInfo);
                engBoxTxtVector.add(split2[1]);
                tcBoxTxtVector.add(split2[2]);
                scBoxTxtVector.add(split2[3]);
                if (split2[1].equals(oldEngName)) {
                    defaultIndex = Integer.valueOf(String.valueOf(dataIndex));
                }
                dataIndex++;
            }
        }
        return defaultIndex;
    }

    private boolean isFirstIn = true;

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
                        if (isFirstIn) {
                            setSortCol(StockInfoComparator.ORDERBY_STOCKCHANGEPERCENT);
                            th.repaint();
                        }
                        isFirstIn = false;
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
                String oldKey = String.valueOf(oldItemIndex);
                HotSectorStockInfo oldHotSector = stockInfoMap.get(oldKey);

                if (isSendCode) {
                    List<String> fieldIdList = new ArrayList<String>();
                    fieldIdList.add(FIELD_STR);
                    screen.getCommandController().unSubscribeCode(CODE_STR, fieldIdList, screen);
                    isSendCode = false;
                }

                if (oldHotSector != null && oldHotSector.getCodeList() != null && oldHotSector.getCodeList().size() > 0) {
                    screen.getCommandController().unSubscribeCode(oldHotSector.getCodeList(), fieldIds, screen);
                }
                this.clearData();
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

    private int sortCol = 1;

    public void setSortCol(int sortCol) {
        if (this.sortCol == sortCol) {
            dataAccess.changeSortAD(sortCol);
        } else {
            this.sortCol = sortCol;
            dataAccess.sortType = sortCol;
        }
        dataAccess.hotStockSort();
        model.fireTableDataChanged();
    }

    private synchronized void doMouseClick(int columnIndex) {
        if (columnIndex != 5 && columnIndex != 11) {
            setSortCol(getOrderNumByCol(columnIndex));
            th.repaint();
            model.fireTableDataChanged();
        }
    }

    private int getOrderNumByCol(int columnIndex) {
        int newOrder = 0;
        switch (columnIndex) {
        case 0:
            newOrder = StockInfoComparator.ORDERBY_CODE;
            break;
        case 1:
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
        case 6:
            newOrder = StockInfoComparator.ORDERBY_TURNOVER;
            break;
        case 7:
            newOrder = StockInfoComparator.ORDERBY_HIGHNOMINAL;
            break;
        case 8:
            newOrder = StockInfoComparator.ORDERBY_LOWNOMINAL;
            break;
        case 9:
            newOrder = StockInfoComparator.ORDERBY_MARKETCAP;
            break;
        case 10:
            newOrder = StockInfoComparator.ORDERBY_PERATIO;
            break;
        default:
            break;
        }
        return newOrder;
    }

    public void setColor() {
        renderer.setColor();
        headRenderer.setColor();
        scrollPane.getViewport().setBackground(ResManager.getColor("BackgroundColour"));
        this.setBackground(ResManager.getColor("topFiftyHeadBGColor"));
        if (dataAccess.getDataList().size() > 0)
            model.fireTableDataChanged();
        sortTable.getTableHeader().setBackground(ResManager.getColor("BackgroundColour"));

    }

    public void setFont() {
        renderer.setFont();
        headRenderer.setFont();

        Font comboBoxFont = ResManager.getFont("SectorScreen.comboBoxFont", autoResizeRatio);
        hotItemCbb.setFont(comboBoxFont);
    }

    public void setText() {
        int selectedIdx = hotItemCbb.getSelectedIndex();
        selectedIdx = (selectedIdx < 0) ? 0 : selectedIdx;
        setHotItemCbbText(selectedIdx);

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
        if (this.isActive) {
            this.setActive(false);
        }
        if (oldActive) {
            this.setActive(true);
        }
    }

    private void setHotItemCbbText(int defaultIndex) {
        if (ResManager.getLanguage() == ResManager.ENG) {
            hotItemCbb.setModel(new DefaultComboBoxModel(engBoxTxtVector));
        } else if (ResManager.getLanguage() == ResManager.TC) {
            hotItemCbb.setModel(new DefaultComboBoxModel(tcBoxTxtVector));
        } else if (ResManager.getLanguage() == ResManager.SC) {
            hotItemCbb.setModel(new DefaultComboBoxModel(scBoxTxtVector));
        }

        if (hotItemCbb.getItemCount() < 1) {
            return;
        }
        isUserAction = false;
        hotItemCbb.setSelectedIndex(defaultIndex);
        isUserAction = true;

        hotItemCbb.setMaximumRowCount(hotItemCbb.getModel().getSize());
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

    public void setComboBoxVisible(boolean aFlag) {
        hotItemCbb.setVisible(aFlag);
    }

    @Override
    public void setFocus() {
        hotItemCbb.requestFocus();
    }
}
