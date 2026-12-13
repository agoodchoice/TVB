package com.etnet.ui.sector;

import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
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

import javax.swing.BoundedRangeModel;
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
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.SortStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.sector.bean.EtfDataAccess;
import com.etnet.ui.sector.bean.EtfStockInfo;
import com.etnet.ui.sector.etf.ETFHeaderTableRenderer;
import com.etnet.ui.sector.etf.ETFTableModel;
import com.etnet.ui.sector.etf.ETFTableRenderer;
import com.etnet.ui.sector.etf.EtfStockInfoComparator;
import com.etnet.ui.translog.Util;

public class ETFPanel extends InnerPanel {
    private static final long serialVersionUID = 1L;
    private List<String> fieldIds = new ArrayList<String>();
    private List<String> sortFieldIds = new ArrayList<String>();
    private IQScrollPane scrollPane = new IQScrollPane();
    private JScrollBar bar;
    private IQTable sortTable = new IQTable();
    private EtfDataAccess dataAccess = new EtfDataAccess();
    private ETFTableModel model;
    private ETFTableRenderer renderer;
    private ETFHeaderTableRenderer headRenderer;

    private boolean isNeedSort = true;
    private Set<Integer> rowSet = new TreeSet<Integer>();
    private JTableHeader th;

    private long previousTimeStamp = 0;
    private long updatedTimes = 0;
    private boolean isNeedupdate = true;

    private IQButton etfBtn = new IQButton();

    private java.util.Timer timer = new java.util.Timer();
    private java.util.TimerTask task = new java.util.TimerTask() {
        public void run() {
            updaterowsInTableWtihTimer();
        }
    };

    private static final String SORT_REQ_ID = "6";
    private String SORT_REQ_CODE = "4";

    private int seqNo = -1;
    private int cacheRecordNumber = 50;

    private JPanel topPanel;
    private JPanel tempJpl = new JPanel();
    double autoResizeRatio = IQController.monitorRatio;

    public ETFPanel(Screen screen, JPanel topPanel) {
        this.screen = screen;
        this.topPanel = topPanel;
        initFieldIds();
        createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    public void createGUI() {
        model = new ETFTableModel();
        renderer = new ETFTableRenderer();
        headRenderer = new ETFHeaderTableRenderer();

        double[][] size = { { UnResizableTableLayout.FILL }, { UnResizableTableLayout.FILL } };
        this.setLayout(new UnResizableTableLayout(size));
        renderer.setDataAccess(dataAccess);
        model.setDataAccess(dataAccess);
        headRenderer.setDataAccess(dataAccess);

        //        double[][] tempSize = { { 0.43, UnResizableTableLayout.FILL, 5 }, { UnResizableTableLayout.FILL } };
        double[][] tempSize = { { 0.43, UnResizableTableLayout.FILL, 5 * autoResizeRatio },
                { UnResizableTableLayout.FILL } };

        tempJpl.setLayout(new UnResizableTableLayout(tempSize));
        tempJpl.add(etfBtn, "1,0");
        
//        topPanel.add(tempJpl, "4,1,5,1");
        topPanel.add(tempJpl, "5,1,7,1");
//        topPanel.add(tempJpl, "5,1,6,1");


        scrollPane.getViewport().add(sortTable);
        sortTable.setModel(model);
        sortTable.setRowHeight((int) (22 * autoResizeRatio));
        //        sortTable.setRowHeight(22);
        sortTable.setDefaultRenderer(Object.class, renderer);
        sortTable.setRowSelectionAllowed(false);
        sortTable.setShowGrid(false);
        sortTable.setIntercellSpacing(new Dimension(0, 0));

        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, new JLabel());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        sortTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        th = sortTable.getTableHeader();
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
                int row = sortTable.getSelectedRow();
                EtfStockInfo info = dataAccess.getData(row);
                if (info != null) {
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
        etfBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                openNetEtf();
            }
        });
        setTableColumnWidth();
        this.add(scrollPane, "0,0");
    }

    private void openNetEtf() {
        Integer funcViewID = IQClient.ETF_ID;
        if (funcViewID != null) {
            Object screenOption = StaticConst.SCREENOPTION_SECTOR_ETF;

            Map map = IQController.putOption(funcViewID, screenOption);
            map.put(StaticConst.SCREENPARAM_FROMTYPE, StaticConst.FROMTYPE_SHARE_MKT);

            IQController.getInstance().userPressedMenuitem(funcViewID, map);
        }
    }

    private synchronized void rollbar(final int startIndex, final int endIndex) {
        if (endIndex > (dataAccess.getStartIndex() + cacheRecordNumber - 1) || startIndex < dataAccess.getStartIndex()) {
            if (seqNo != -1 && dataAccess.getDataList().size() != 0) {
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        int newstartIndex = (startIndex - 20 < 0) ? 0 : (startIndex - 20);
                        cacheRecordNumber = endIndex - startIndex + 40;

                        String fieldId = sortFieldIds.get(dataAccess.getOrder());
                        seqNo = screen.getCommandController().subscribeCodeSorting(SORT_REQ_ID, -1, SORT_REQ_CODE,
                                                                                   fieldId, getAscStr(), newstartIndex,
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

        fieldIds.add(ResManager.getFieldID("Etf_Nav"));
        fieldIds.add(ResManager.getFieldID("Etf_Prem"));

        fieldIds.add(ResManager.getFieldID("En_UnderlyAsset"));
        fieldIds.add(ResManager.getFieldID("En_Asset"));
        fieldIds.add(ResManager.getFieldID("Sc_UnderlyAsset"));
        fieldIds.add(ResManager.getFieldID("Sc_Asset"));
        fieldIds.add(ResManager.getFieldID("Tc_UnderlyAsset"));
        fieldIds.add(ResManager.getFieldID("Tc_Asset"));

        sortFieldIds.clear();
        sortFieldIds.add(ResManager.getFieldID("code"));
        if (ResManager.getLanguage() == ResManager.ENG) {
            sortFieldIds.add(StaticConst.FIELDID_NAMEENG);
        } else if (ResManager.getLanguage() == ResManager.SC) {
            sortFieldIds.add(StaticConst.FIELDID_NAMESCHI);
        } else if (ResManager.getLanguage() == ResManager.TC) {
            sortFieldIds.add(StaticConst.FIELDID_NAMETCHI);
        }
        sortFieldIds.add(ResManager.getFieldID("nominal"));
        sortFieldIds.add(ResManager.getFieldID("change"));
        sortFieldIds.add(ResManager.getFieldID("perChange"));

        sortFieldIds.add(ResManager.getFieldID("Etf_Nav"));
        sortFieldIds.add(ResManager.getFieldID("Etf_Prem"));

        if (ResManager.getLanguage() == ResManager.ENG) {
            sortFieldIds.add(ResManager.getFieldID("En_UnderlyAsset"));
            sortFieldIds.add(ResManager.getFieldID("En_Asset"));
        } else if (ResManager.getLanguage() == ResManager.SC) {
            sortFieldIds.add(ResManager.getFieldID("Sc_UnderlyAsset"));
            sortFieldIds.add(ResManager.getFieldID("Sc_Asset"));
        } else if (ResManager.getLanguage() == ResManager.TC) {
            sortFieldIds.add(ResManager.getFieldID("Tc_UnderlyAsset"));
            sortFieldIds.add(ResManager.getFieldID("Tc_Asset"));
        }

    }

    private void setTableColumnWidth() {
        Util.setColumnWidthbyRatio(sortTable, new int[] { 75, 142, 80, 65, 75, 105, 75, 270, 190 }, autoResizeRatio);
        //        Util.setColumnWidth(sortTable, new int[] { 75, 142, 80, 65, 75, 105, 75, 270, 190 });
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

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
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
        } else if (obj instanceof QuoteQueue) {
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
                bar.setValue(0);

                List<String>[] codeList = dataAccess.changeCodeList(new ArrayList<String>());
                if (codeList != null && codeList.length == 2 && codeList[0].size() != 0) {
                    screen.getCommandController().unSubscribeCode(codeList[0], fieldIds, screen);
                }
                if (seqNo != -1) {
                    String fieId = sortFieldIds.get(dataAccess.getOrder());
                    screen.getCommandController().unSubscribeCodeSorting(SORT_REQ_ID, seqNo, fieId, screen);
                    seqNo = -1;
                }

            }
        }
    }

    private void changeStockTabType() {
        dataAccess.setHighlightCode(null);
        cacheRecordNumber = 50;
        bar.setValue(0);

        String fieldId = sortFieldIds.get(dataAccess.getOrder());
        seqNo = screen.getCommandController().subscribeCodeSorting(SORT_REQ_ID, -1, SORT_REQ_CODE, fieldId,
                                                                   getAscStr(), 0, cacheRecordNumber, screen);

        model.fireTableDataChanged();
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

    private synchronized void doMouseClick(int columnIndex) {
        int oldOrder = dataAccess.getOrder();
        int newOrder = -1;
        boolean newAsc = false;
        switch (columnIndex) {
        case 0:
            newAsc = true;
            newOrder = EtfStockInfoComparator.ORDERBY_CODE;
            break;
        case 1:
            newAsc = true;
            newOrder = EtfStockInfoComparator.ORDERBY_NAME;
            break;
        case 2:
            newOrder = EtfStockInfoComparator.ORDERBY_NOMINAL;
            break;
        case 3:
            newOrder = EtfStockInfoComparator.ORDERBY_STOCKCHANGE;
            break;
        case 4:
            newOrder = EtfStockInfoComparator.ORDERBY_STOCKCHANGEPERCENT;
            break;
        case 5:
            newOrder = EtfStockInfoComparator.ORDERBY_NAV;
            break;
        case 6:
            newOrder = EtfStockInfoComparator.ORDERBY_PREM;
            break;
        case 7:
            newAsc = true;
            newOrder = EtfStockInfoComparator.ORDERBY_UNDERLYASSET;
            break;
        case 8:
            newAsc = true;
            newOrder = EtfStockInfoComparator.ORDERBY_ASSET;
            break;
        default:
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
                screen.getCommandController().unSubscribeCodeSorting(SORT_REQ_ID, seqNo, fieldId, screen);
                seqNo = -1;

                List<String>[] codeList = dataAccess.changeCodeList(new ArrayList());
                if (codeList[0] != null && codeList[0].size() > 0) {
                    screen.getCommandController().unSubscribeCode(codeList[0], fieldIds, screen);
                }
            }

            String fieldId = sortFieldIds.get(newOrder);
            seqNo = screen.getCommandController().subscribeCodeSorting(SORT_REQ_ID, -1, SORT_REQ_CODE, fieldId,
                                                                       getAscStr(), 0, cacheRecordNumber, screen);

            dataAccess.setStartIndex(0);
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    bar.setValue(0);
                    model.fireTableRowsUpdated(-1, -1);
                    setTableColumnWidth();
                }
            });
        }

    }

    public void setColor() {
        Color topFiftyHeadBGColor = ResManager.getColor("topFiftyHeadBGColor");
        topPanel.setBackground(topFiftyHeadBGColor);

        tempJpl.setBackground(topFiftyHeadBGColor);
        Color buttonFgColor = ResManager.getColor("Sector.ButtonFgColor");
        Color buttonColor = ResManager.getColor("ButtonColor");
        etfBtn.setBackground(buttonColor);
        etfBtn.setForeground(buttonFgColor);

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

        Font linkBtn = ResManager.getFont("SectorScreen.IndustryConstituentsPanel.highlightFont", autoResizeRatio);
        etfBtn.setFont(linkBtn);
    }

    public void setText() {
        etfBtn.setText(ResManager.getText("EtfPanel.OnlineEtf"));

        model.setText();
        // renderer.setText();
        setTableColumnWidth();
        sortFieldIds.clear();
        sortFieldIds.add(ResManager.getFieldID("code"));
        if (ResManager.getLanguage() == ResManager.ENG) {
            sortFieldIds.add(StaticConst.FIELDID_NAMEENG);
        } else if (ResManager.getLanguage() == ResManager.SC) {
            sortFieldIds.add(StaticConst.FIELDID_NAMESCHI);
        } else if (ResManager.getLanguage() == ResManager.TC) {
            sortFieldIds.add(StaticConst.FIELDID_NAMETCHI);
        }
        sortFieldIds.add(ResManager.getFieldID("nominal"));
        sortFieldIds.add(ResManager.getFieldID("change"));
        sortFieldIds.add(ResManager.getFieldID("perChange"));

        sortFieldIds.add(ResManager.getFieldID("Etf_Nav"));
        sortFieldIds.add(ResManager.getFieldID("Etf_Prem"));

        if (ResManager.getLanguage() == ResManager.ENG) {
            sortFieldIds.add(ResManager.getFieldID("En_UnderlyAsset"));
            sortFieldIds.add(ResManager.getFieldID("En_Asset"));
        } else if (ResManager.getLanguage() == ResManager.SC) {
            sortFieldIds.add(ResManager.getFieldID("Sc_UnderlyAsset"));
            sortFieldIds.add(ResManager.getFieldID("Sc_Asset"));
        } else if (ResManager.getLanguage() == ResManager.TC) {
            sortFieldIds.add(ResManager.getFieldID("Tc_UnderlyAsset"));
            sortFieldIds.add(ResManager.getFieldID("Tc_Asset"));
        }

        boolean oldActive = this.isActive;
        if (this.isActive) {
            this.setActive(false);
        }
        if (oldActive) {
            this.setActive(true);
        }

    }

    public EtfDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(EtfDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public ETFTableModel getModel() {
        return model;
    }

    public void setModel(ETFTableModel model) {
        this.model = model;
    }

    public IQScrollPane getScrollPane() {
        return scrollPane;
    }

    public void setEtfBtnVisible(boolean aFlag) {
        tempJpl.setVisible(aFlag);
    }
}
