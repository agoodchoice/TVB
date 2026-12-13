package com.etnet.ui.sector;

import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.Vector;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;

import com.etnet.client.IQController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.sector.bean.IndustryDataAccess;
import com.etnet.ui.sector.bean.IndustryInfo;
import com.etnet.ui.sector.bean.IndustryInfoComparator;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.SectorUtil;

public class IndustryTablePanel extends JPanel {

    Vector<String> fieldIds = new Vector<String>();
    OutterPanel outterPanel;
    public IQScrollPane sortTablePane = new IQScrollPane();
    IQTable industryTable = new IQTable();
    IndustryTableHeaderCellRenderer headerRenderer;
    IndustryDataAccess dataAccess = new IndustryDataAccess();

    IndustryTableModel model; // do no need to

    IndustryTableCellRender renderer = new IndustryTableCellRender(); // need to

    // add one type falg for Top 5
    public static final int CommonType = 0;
    public static final int Top5DownChangeType = 1;
    public static final int Top5UpChangeType = 2;
    private int tableType = 0;

    private String industryConsType = IndustryConstituentsPanel.INDUSTRY_CONSTITUENT;
    private Set<Integer> rowSet = new TreeSet<Integer>();
    private boolean isNeedSort = true;
    double autoResizeRatio = IQController.monitorRatio;

    public IndustryTablePanel(int tableType, String industrytype) {
        this.industryConsType = industrytype;
        this.tableType = tableType;

        if (fieldIds.size() == 0) {
            InitFID();
        }

        createGUI();
        dataInit();

        industryTable.setModel(model);
        industryTable.setDefaultRenderer(Object.class, renderer);
        if (this.tableType == Top5UpChangeType) {
            sortTablePane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        } else if (this.tableType == Top5DownChangeType) {
            sortTablePane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        }
    }

    public IndustryDataAccess setDataAccess() {
        return this.dataAccess;
    }

    public void InitFID() {
        fieldIds.add(ResManager.getFieldID("code"));
        fieldIds.add(ResManager.getFieldID("AvgPerChange"));
        fieldIds.add(ResManager.getFieldID("PriceUpDown"));
        fieldIds.add(ResManager.getFieldID("IndustryTurnover"));
        fieldIds.add(ResManager.getFieldID("IndustryBuySellTurnoverRatioBar"));
        if (industryConsType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT)) {
            fieldIds.add(ResManager.getFieldID("IndustryPerMT"));
            fieldIds.add(ResManager.getFieldID("PreviousDayTurnover"));
            fieldIds.add(ResManager.getFieldID("PerPreviousDayTurnoverOfMT"));

        }
    }

    public IndustryDataAccess getDataAccess() {
        return dataAccess;
    }

    public OutterPanel getOutterPanel() {
        return outterPanel;
    }

    public void setOutterPanel(OutterPanel outterPanel) {
        this.outterPanel = outterPanel;
    }

    public void createGUI() {
        model = new IndustryTableModel(industryConsType);
        model.setDataType(tableType);
        renderer = new IndustryTableCellRender(industryConsType);
        headerRenderer = new IndustryTableHeaderCellRenderer(industryConsType);

        if (industryConsType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)) {
            dataAccess.setNeedInitNoOfShHk(true);
        }

        double[][] size = { { UnResizableTableLayout.FILL }, { UnResizableTableLayout.FILL } };
        this.setLayout(new UnResizableTableLayout(size));
        sortTablePane.getViewport().add(industryTable, null);
        sortTablePane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, new JLabel());
        sortTablePane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        industryTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {

                // handle single-click event to event
                int row = industryTable.getSelectedRow();
                int col = industryTable.getSelectedColumn();

                IndustryInfo info = dataAccess.getData(row);
                if (info != null) {
                    String code = info.getIndustryCode();
                    if (code.equals(dataAccess.getHighlightCode())) {
                        dataAccess.setHighlightCode(null);
                    } else {
                        dataAccess.setHighlightCode(code);
                    }
                    model.fireTableDataChanged();
                }

                // handle double click event to link to some place
                if (e.getClickCount() == 2) {

                    if (col == 0) {
                        String industryName = (String) industryTable.getModel().getValueAt(row, 0);
                        industryName = industryName.trim();
                        if ((outterPanel != null) && (outterPanel instanceof IndustryConstituentsPanel)) {
                            ((IndustryConstituentsPanel) outterPanel).changeSelectedIndustry(industryName);
                        }
                    }
                }
            }
        });

        // industryTable.setRowHeight(19);
        industryTable.setRowHeight((int) (22 * autoResizeRatio));
        industryTable.setModel(model);
        industryTable.setDefaultRenderer(Object.class, renderer);
        industryTable.setRowSelectionAllowed(false);
        industryTable.setShowGrid(false);
        industryTable.setIntercellSpacing(new Dimension(0, 0));
        industryTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        sortTablePane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        setTableColumnWidth();

        JTableHeader th = industryTable.getTableHeader();
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);

        headerRenderer.setTop5(tableType != CommonType);
        th.setDefaultRenderer(headerRenderer);
        th.addMouseListener(new SortColumnListener(industryTable));

        this.add(sortTablePane, "0,0");
    }

    private void setTableColumnWidth() {
        if (industryConsType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)) {
            if (isSzStock) {
                Util.setColumnWidthbyRatio(industryTable, new int[] { 268, 82, 124, 74, 120, 0 }, autoResizeRatio);
                SectorUtil.getInstance().setTableColumnLength(0, industryTable, autoResizeRatio);
                //                Util.setColumnWidth(industryTable, new int[] { 268, 82, 124, 74, 120, 0 });
                //                SectorUtil.getInstance().setTableColumnLength(0, industryTable);
            } else {
                Util.setColumnWidthbyRatio(industryTable, new int[] { 268, 82, 124, 74, 120, 118 }, autoResizeRatio);
                SectorUtil.getInstance().setTableColumnLength(118, industryTable, autoResizeRatio);

                //                Util.setColumnWidth(industryTable, new int[] { 268, 82, 124, 74, 120, 118 });
                //                SectorUtil.getInstance().setTableColumnLength(118, industryTable);
            }
        } else if (industryConsType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT) && tableType == CommonType) {
            Util.setColumnWidthbyRatio(industryTable, new int[] { 150, 82, 124, 74, 71, 98, 71, 117 }, autoResizeRatio);
            //            Util.setColumnWidth(industryTable, new int[] { 150, 82, 124, 74, 71, 98, 71, 117 });
        } else {
            Util.setColumnWidthbyRatio(industryTable, new int[] { 160, 70, 152, 72, 60, 90, 65, 117 }, autoResizeRatio);
            //            Util.setColumnWidth(industryTable, new int[] { 160, 70, 152, 72, 60, 90, 65, 117 });
        }
    }

    private void dataInit() {
        model.setDataAccess(dataAccess);
        headerRenderer.setDataAccess(dataAccess);
        renderer.setDataAccess(dataAccess);
    }

    public synchronized void update(final DataStruct obj) throws InterruptedException, InvocationTargetException {
        if (obj instanceof QuoteQueue) {
            QuoteQueue queue = (QuoteQueue) obj;
            synchronized (dataAccess) {
                isNeedSort = dataAccess.updateData(queue, rowSet);
            }
            if (isNeedSort && dataAccess.generalSort.isChangedIndex) {
                int firstRow = dataAccess.generalSort.minChangedIndex;
                int lastRow = dataAccess.generalSort.maxChangedIndex;
                model.fireTableRowsInserted(firstRow, lastRow);
            } else {
                Iterator it = rowSet.iterator();
                for (; it.hasNext();) {
                    Integer rowInArray = (Integer) it.next();
                    if (rowInArray != null) {
                        int rowInTable = rowInArray.intValue();
                        model.fireTableRowsUpdated(rowInTable, rowInTable);
                    }
                }
            }
            rowSet.clear();
        }
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    List<String> industryCodeList;

    public void setIndustryCodeList(List<String> industryCodeList) {
        this.industryCodeList = industryCodeList;
        if (industryCodeList != null) {
            model.setIndustryNum(industryCodeList.size());
        }
    }

    private boolean isSzStock = false;

    public void setSzStock(boolean isSzStock) {
        this.isSzStock = isSzStock;
    }

    List<String> szIndustryCodeList;

    public void setSzIndustryCodeList(List<String> szIndustryCodeList) {
        this.szIndustryCodeList = szIndustryCodeList;
        if (szIndustryCodeList != null) {
            model.setSzIndustryNum(szIndustryCodeList.size());
        }
    }

    public void setActive() {
        List<String>[] codeList = null;
        if (isSzStock) {
            codeList = dataAccess.changeCodeList(szIndustryCodeList);
        } else {
            codeList = dataAccess.changeCodeList(industryCodeList);
        }
        this.model.changeColomnName(isSzStock);
        this.model.fireTableStructureChanged();
        this.setTableColumnWidth();

        outterPanel.getScreen().getCommandController().subscribeCode(codeList[1], fieldIds, outterPanel.getScreen());

        if (industryConsType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)) {
            if (dataAccess.getOrder() == IndustryInfoComparator.ORDERBY_NUMOFSHHK) {
                dataAccess.reOrder();
            }
        }
    }

    public void setActive(boolean isActive, boolean selectSzStock) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                List<String>[] codeList = null;
                if (selectSzStock) {
                    codeList = dataAccess.changeCodeList(szIndustryCodeList);
                } else {
                    codeList = dataAccess.changeCodeList(industryCodeList);
                }
                this.model.changeColomnName(selectSzStock);
                this.model.fireTableStructureChanged();
                this.setTableColumnWidth();
                if (industryConsType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)) {
                    if (selectSzStock) {
                        this.isSzStock = selectSzStock;
                        SectorUtil.getInstance().setTableColumnLength(0, industryTable);
                    } else {
                        this.isSzStock = selectSzStock;
                        SectorUtil.getInstance().setTableColumnLength(118, industryTable);
                        SectorUtil.getInstance().setTableColumnLength((int) (118 * autoResizeRatio), industryTable);
                    }
                }
                outterPanel.getScreen().getCommandController().subscribeCode(codeList[1], fieldIds,
                                                                             outterPanel.getScreen());

                if (industryConsType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)) {
                    if (dataAccess.getOrder() == IndustryInfoComparator.ORDERBY_NUMOFSHHK) {
                        dataAccess.reOrder();
                    }
                }
            } else {
                List<String>[] codeList = dataAccess.changeCodeList(new ArrayList());
                if (codeList != null && codeList[0].size() > 0) {
                    outterPanel.getScreen().getCommandController().unSubscribeCode(codeList[0], fieldIds,
                                                                                   outterPanel.getScreen());
                }

                dataAccess.clean();
            }
        }
    }

    public void cleanDataByFirstIn() {
        List<String>[] codeList = dataAccess.changeCodeList(new ArrayList());
        if (codeList != null && codeList[0].size() > 0) {
            outterPanel.getScreen().getCommandController().unSubscribeCode(codeList[0], fieldIds,
                                                                           outterPanel.getScreen());
        }

        dataAccess.clean();
    }

    class SortColumnListener extends MouseAdapter {
        protected JTable m_table;

        public SortColumnListener(JTable table) {
            m_table = table;
        }

        public void mouseClicked(MouseEvent e) {
            if (tableType != CommonType) {
                return;
            }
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

    private void doMouseClick(int columnIndex) {
        int oldOrder = dataAccess.getOrder();
        int newOrder = -1;
        boolean newAsc = false;

        if (columnIndex == 2 || columnIndex == 7
                || (columnIndex == 5 && industryConsType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE))) {
            return;
        } else if (columnIndex == 0) {
            newOrder = IndustryInfoComparator.ORDERBY_INDUSTRYNAME;
            newAsc = true;
        } else if (columnIndex == 1) {
            newOrder = IndustryInfoComparator.ORDERBY_AVGCHG;
        } else if (columnIndex == 3) {
            newOrder = IndustryInfoComparator.ORDERBY_TURNOVER;
        } else if (columnIndex == 4) {
            if (industryConsType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)) {
                newOrder = IndustryInfoComparator.ORDERBY_NUMOFSHHK;
            } else {
                newOrder = IndustryInfoComparator.ORDERBY_PEROFMARKET;
            }
        } else if (columnIndex == 5) {
            newOrder = IndustryInfoComparator.ORDERBY_LASTDAYTURNOVER;
        } else if (columnIndex == 6) {
            newOrder = IndustryInfoComparator.ORDERBY_LASTDAYPEROFMARKET;
        }

        if (newOrder != -1) {
            if (newOrder == oldOrder) {

                dataAccess.setAsc(!dataAccess.isAsc());

            } else {
                dataAccess.setOrder(newOrder);
                dataAccess.setAsc(newAsc);
            }
            dataAccess.reOrder();
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    model.fireTableDataChanged();
                    model.fireTableRowsUpdated(-1, -1);
                    setTableColumnWidth();
                    // List<IndustryInfo> list = dataAccess.getDataList();
                    // for (int i = 0; i < list.size(); i++) {
                    // String s = list.get(i).getIndustryName();
                    // System.out.println("v1: " + (int) s.charAt(0) + "  " + s);
                    // }
                }
            });
        }
    }

    public void setColor() {
        headerRenderer.setColor();
        renderer.setColor();
        sortTablePane.getViewport().setBackground(ResManager.getColor("BackgroundColour"));
        if (dataAccess.getDataList().size() > 0)
            model.fireTableDataChanged();

        industryTable.getTableHeader().setBackground(ResManager.getColor("BackgroundColour"));

    }

    public void setFont() {
        headerRenderer.setFont();
        renderer.setFont();
    }

    public void setText() {
        dataAccess.reOrder();
        model.setText();
        setTableColumnWidth();
    }
}
