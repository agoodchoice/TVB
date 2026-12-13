package com.etnet.ui.sector;

import static com.etnet.client.StaticConst.SCREENOPTION_NEWS_ETNETNEWS;
import static com.etnet.client.StaticConst.SCREENPARAM_OPTION;
import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.sector.bean.AHShareDataAccess;
import com.etnet.ui.sector.bean.AHShareStockInfoComparator;
import com.etnet.ui.sector.bean.HShareStockInfo;
import com.etnet.ui.translog.Util;

public class ADRPerformancePanel extends InnerPanel {
    private static final long serialVersionUID = 1L;
    private static final String RATE_CODE = "USD";
    private static final String RATE_FIELD_ID = ResManager.getFieldID("Rate");
    private List<String> rateIdList = new ArrayList<String>();

    boolean isNeedSort = true;
    boolean isADRDataEmpty = true;
    Set<Integer> rowSet = new TreeSet<Integer>();

    Color bgColor = null;
    Font bolderFont = null;
    Font plainFont = null;
    Font numberFont = null;
    JPanel topPanel = new JPanel();
    IQLabel hkStockTextLabel = new IQLabel();
    IQLabel aStockTextLabel = new IQLabel();
    IQLabel rateTextLabel = new IQLabel();
    IQLabel rateLabel = new IQLabel();

    IQScrollPane scrollPane = new IQScrollPane();
    IQTable ahShareTable = new IQTable();
    AHShareTableModel model = new AHShareTableModel();
    AHSareTableHeaderCellRender headerRenderer = new AHSareTableHeaderCellRender();
    ADRPerformanceTableCellRender renderer = new ADRPerformanceTableCellRender();
    AHShareDataAccess dataAccess = new AHShareDataAccess();
    private JPanel jplSstock = new JPanel();
    double autoResizeRatio = IQController.monitorRatio;

    public ADRPerformancePanel(Screen screen, JPanel topPanel) {
        this.screen = screen;
        this.topPanel = topPanel;
        createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        dataInit();
    }

    public void createGUI() {
        double[][] size = { { UnResizableTableLayout.FILL }, { 22 * autoResizeRatio, UnResizableTableLayout.FILL } };
        //        double[][] size = { { UnResizableTableLayout.FILL }, { 22, UnResizableTableLayout.FILL } };
        this.setLayout(new UnResizableTableLayout(size));
        double w = 780d;
        double[][] stockSize = {
                { 410 * autoResizeRatio, 300 * autoResizeRatio, 130 * autoResizeRatio, 65 * autoResizeRatio },
                { UnResizableTableLayout.FILL } };
        //        double[][] stockSize = { { 410 / w, UnResizableTableLayout.FILL, 100 / w, 65 / w },
        //                { UnResizableTableLayout.FILL } };
        jplSstock.setLayout(new UnResizableTableLayout(stockSize));
        hkStockTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        aStockTextLabel.setHorizontalAlignment(SwingConstants.CENTER);

        jplSstock.add(hkStockTextLabel, "0,0");
        jplSstock.add(aStockTextLabel, "1,0");

        rateTextLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        rateLabel.setHorizontalAlignment(SwingConstants.CENTER);
//        topPanel.add(rateTextLabel, "4,1");
//        topPanel.add(rateLabel, "5,1");
        
        topPanel.add(rateTextLabel, "5,1,6,1");
        topPanel.add(rateLabel, "7,1");

        scrollPane.getViewport().add(ahShareTable);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, new JLabel());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        ahShareTable.setModel(model);

        ahShareTable.setRowHeight((int) (22 * autoResizeRatio));
        //        ahShareTable.setRowHeight(22);
        ahShareTable.setDefaultRenderer(Object.class, renderer);
        ahShareTable.setRowSelectionAllowed(false);
        ahShareTable.setShowGrid(false);
        ahShareTable.setIntercellSpacing(new Dimension(0, 0));

        ahShareTable.setBaseHeaderHeight((int) (35 * autoResizeRatio));
        //        ahShareTable.setBaseHeaderHeight(35);
        ahShareTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        setTableColumnWidth();

        JTableHeader th = ahShareTable.getTableHeader();
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(headerRenderer);
        th.addMouseListener(new SortColumnListener(ahShareTable));

        ahShareTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                JTable sortTable = (JTable) e.getSource();
                int row = sortTable.getSelectedRow();
                Point p = new Point(e.getX(), e.getY());
                int columnIndex = sortTable.columnAtPoint(p);
                HShareStockInfo info = dataAccess.getData(row);
                if (info != null) {
                    if (columnIndex == 7) {
                        TableColumn column = sortTable.getColumn(sortTable.getColumnName(columnIndex));
                        int selectedColumnWidth = column.getWidth();
                        TableColumnModel colModel = sortTable.getColumnModel();
                        int countWidth = 0;
                        for (int i = 0; i < colModel.getColumnCount(); i++) {
                            int columnWidth = colModel.getColumn(i).getWidth();
                            if (i < columnIndex) {
                                countWidth += columnWidth;
                            } else
                                break;
                        }
                        double ratio = (p.getX() - countWidth) / selectedColumnWidth;
                        int imageIndex = renderer.getClickedImage(ratio);
                        if (imageIndex != -1) {
                            if (imageIndex == 0) {
                                Map map = IQController.putCode(IQClient.NEWS_ID, info.getStockCode());
                                map.put(SCREENPARAM_OPTION, SCREENOPTION_NEWS_ETNETNEWS);
                                IQController.getInstance().userPressedMenuitem(IQClient.NEWS_ID, map);
                            } else if (imageIndex == 1) {
                                IQController.getInstance().userPressedMenuitem(
                                                                               IQClient.CHART_ID,
                                                                               IQController
                                                                                       .putCode(IQClient.CHART_ID, info
                                                                                               .getStockCode()));
                            } else if (imageIndex == 2) {
                                IQController.getInstance()
                                        .userPressedMenuitem(
                                                             IQClient.COMPANY_INFO_ID,
                                                             IQController.putCode(IQClient.COMPANY_INFO_ID, info
                                                                     .getStockCode()));
                            }
                            return;
                        }
                    }

                    if (e.getClickCount() == 2) {
                        int col = ahShareTable.getSelectedColumn();
                        if (col == 0 || col == 1) {
                            IQController iqcController = IQController.getInstance();
                            int iqMode = iqcController.getIQMode();
                            int funcId;

                            if (iqMode == IQClient.FIQ_MODE) {
                                funcId = IQClient.SINGLE_QUOTE_ID;
                            } else {
                                funcId = IQClient.MED_SINGLE_QUOTE_ID;
                            }
                            IQClient.getInstance().getIqController()
                                    .userPressedMenuitem(funcId, IQController.putCode(funcId, info.getStockCode()));
                            return;
                        }
                    }

                    String code = info.getStockCode();
                    if (code.equals(dataAccess.getHighlightCode())) {
                        dataAccess.setHighlightCode(null);
                    } else
                        dataAccess.setHighlightCode(code);
                    model.fireTableDataChanged();
                }
            }
        });

        /* only use for adjust layout */
        this.add(jplSstock, "0,0");
        this.add(scrollPane, "0,1");
    }

    private void setTableColumnWidth() {
        Util.setColumnWidthbyRatio(ahShareTable, new int[] { 151, 58, 100, 99, 100, 100, 104, 70 }, autoResizeRatio);
        //        Util.setColumnWidth(ahShareTable, new int[] { 151, 58, 100, 99, 100, 100, 104, 70 });
    }

    ArrayList<String> fieldIds = new ArrayList<String>();
    List<String> codeList;

    public void dataInit() {
        dataAccess.setADRData(true);
        model.setDataAccess(dataAccess);
        headerRenderer.setDataAccess(dataAccess);
        renderer.setDataAccess(dataAccess);
        fieldIds.add(ResManager.getFieldID("code"));
        fieldIds.add(ResManager.getFieldID("nameEng"));
        fieldIds.add(ResManager.getFieldID("nameSChi"));
        fieldIds.add(ResManager.getFieldID("nameTChi"));
        fieldIds.add(ResManager.getFieldID("nominal"));
        fieldIds.add(ResManager.getFieldID("perChange"));

        fieldIds.add(ResManager.getFieldID("ADRCloseHKD"));
        fieldIds.add(ResManager.getFieldID("ADRPerChg"));
        fieldIds.add(ResManager.getFieldID("Premium"));
        rateIdList.add(RATE_FIELD_ID);
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    private void initCodeList() {
        codeList = Util.getADRCode();
        model.setAllstockNum(codeList.size());
    }

    public synchronized void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                if (codeList == null) {
                    initCodeList();
                }
                dataAccess.changeCodeList(codeList);
                screen.getCommandController().subscribeCode(codeList, fieldIds, screen);
                screen.getCommandController().subscribeCode(RATE_CODE, RATE_FIELD_ID, screen);
            } else {
                dataAccess.setHighlightCode(null);
                dataAccess.changeCodeList(new ArrayList<String>());
                screen.getCommandController().unSubscribeCode(codeList, fieldIds, screen);
                screen.getCommandController().unSubscribeCode(RATE_CODE, rateIdList, screen);
                dataAccess.CleanData();
            }
        }
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        if (obj != null) {
            if (obj instanceof QuoteQueue) {
                updateRate(obj);

                QuoteQueue queue = (QuoteQueue) obj;

                synchronized (dataAccess) {
                    isNeedSort = dataAccess.updateData(queue, rowSet);
                    boolean isADRDataEmpty_temp = dataAccess.isADRDataEmpty();
                    // System.err.println("isADRDataEmpty=" + this.dataAccess.isADRDataEmpty());

                    String ADR_NoTrading = "";
                    String ADR_USA = ResManager.getText("SectorScreen.ADR_USA");

                    if (!isADRDataEmpty_temp) {
                        this.isADRDataEmpty = isADRDataEmpty_temp;
                    }

                    if (isADRDataEmpty) { // Rocky, empty.
                        ADR_NoTrading = ResManager.getText("SectorScreen.ADR.NO_US_Trading_Day");
                    }

                    aStockTextLabel.setText(ADR_USA + ADR_NoTrading);
                }

                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        synchronized (dataAccess) {
                            if (isNeedSort && dataAccess.generalSort.isChangedIndex) {
                                int firstRow = dataAccess.getStartIndex() + dataAccess.generalSort.minChangedIndex;
                                int lastRow = dataAccess.getStartIndex() + dataAccess.generalSort.maxChangedIndex;
                                model.fireTableRowsInserted(firstRow, lastRow);
                                // System.err.println("Sort from =" + firstRow + ",To=" + lastRow);

                            } else {
                                Iterator it = rowSet.iterator();
                                for (; it.hasNext();) {
                                    Integer rowInArray = (Integer) it.next();
                                    if (rowInArray != null) {
                                        int rowInTable = rowInArray.intValue() + dataAccess.getStartIndex();
                                        model.fireTableRowsUpdated(rowInTable, rowInTable);
                                        // System.err.println("Update rowInTable     =" + rowInTable +" getDataRow =" +
                                        // model.getDataRow() );
                                    }
                                }
                            }
                            rowSet.clear();
                        }
                    }
                });
            }
        }
    }

    private synchronized void updateRate(DataStruct obj) {
        if (obj instanceof QuoteQueue) {
            QuoteQueue queue = (QuoteQueue) obj;
            QuoteStruct struct = null;
            String code = null;
            for (int i = 0; i < queue.size(); i++) {
                struct = queue.getStruct(i);
                code = struct.getCode();
                if (code.equals(RATE_CODE)) {
                    final String txt = (String) struct.getFieldValueMap().get(RATE_FIELD_ID);
                    Double rate = Util.parseRate_Chris(txt);
                    if (rate != null) {
                        rateLabel.setText(Util.priceFormat(1 / rate, 4));
                    }
                }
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

    private synchronized void doMouseClick(int columnIndex) {
        int oldOrder = dataAccess.getOrder();
        int newOrder = -1;
        boolean newAsc = false;
        switch (columnIndex) {
        case 0:
            newAsc = true;
            newOrder = AHShareStockInfoComparator.ORDERBY_NAME;
            break;
        case 1:
            newOrder = AHShareStockInfoComparator.ORDERBY_STOCKCODE;
            newAsc = true;
            break;
        case 2:
            newOrder = AHShareStockInfoComparator.ORDERBY_NOMINAL;// modified by shawn.
            break;
        case 3:
            newOrder = AHShareStockInfoComparator.ORDERBY_CHANGEPERCENT;
            break;
        case 4:
            newOrder = AHShareStockInfoComparator.ORDERBY_ADRCLOSINGPRICE;
            break;
        case 5:
            newOrder = AHShareStockInfoComparator.ORDERBY_ADRCHANGEPERCENT;
            break;
        case 6:
            newOrder = AHShareStockInfoComparator.ORDERBY_ADRPREMIUMPRICE;
            break;
        case 7:
            return;
        }
        if (newOrder != -1) {
            if (newOrder == oldOrder) {
                dataAccess.setAsc(!dataAccess.isAsc());
            } else {
                dataAccess.setOrder(newOrder);
                dataAccess.setAsc(newAsc);
            }
            dataAccess.reOrder();
        }
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                model.fireTableRowsUpdated(-1, -1);
                setTableColumnWidth();
                model.fireTableDataChanged();
            }
        });
    }

    public void setColor() {
        topPanel.setBackground(ResManager.getColor("topFiftyHeadBGColor"));
        jplSstock.setBackground(ResManager.getColor("RowBGColor_1"));

        hkStockTextLabel.setForeground(ResManager.getColor("hkStockTextLabelColor"));
        aStockTextLabel.setForeground(ResManager.getColor("aStockTextLabelColor"));
        rateTextLabel.setForeground(ResManager.getColor("rateTextLabelColor"));
        rateLabel.setForeground(ResManager.getColor("rateLabelColor"));

        headerRenderer.setColor();
        renderer.setColor();
        scrollPane.getViewport().setBackground(ResManager.getColor("BackgroundColour"));
        if (dataAccess.getDataList().size() > 0)
            model.fireTableDataChanged();

        ahShareTable.getTableHeader().setBackground(ResManager.getColor("BackgroundColour"));
    }

    public void setFont() {
        bolderFont = ResManager.getFont("SectorScreen.ADRPerformancePanel.bolderFont", autoResizeRatio);
        plainFont = ResManager.getFont("SectorScreen.ADRPerformancePanel.plainFont", autoResizeRatio);
        numberFont = ResManager.getFont("SectorScreen.ADRPerformancePanel.numberFont", autoResizeRatio);

        hkStockTextLabel.setFont(bolderFont);
        aStockTextLabel.setFont(bolderFont);

        rateTextLabel.setFont(plainFont);
        rateLabel.setFont(numberFont);

        headerRenderer.setFont();
        renderer.setFont();
    }

    public void setText() {
        hkStockTextLabel.setText(ResManager.getText("SectorScreen.HKStock"));
        rateTextLabel.setText(ResManager.getText("SectorScreen.HKD2USDRatio"));

        headerRenderer.setText();
        model.setText();
        setTableColumnWidth();

        String ADR_NoTrading = "";
        String ADR_USA = ResManager.getText("SectorScreen.ADR_USA");

        if (this.isADRDataEmpty) {
            ADR_NoTrading = ResManager.getText("SectorScreen.ADR.NO_US_Trading_Day");
        }
        aStockTextLabel.setText(ADR_USA + ADR_NoTrading);
        // System.err.println("isADRDataEmpty in setText =" + this.dataAccess.isADRDataEmpty());
    }

    public void setRateLabelVisible(boolean aFlag) {
        rateTextLabel.setVisible(aFlag);
        rateLabel.setVisible(aFlag);
    }
}
