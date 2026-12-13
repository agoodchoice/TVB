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

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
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
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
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

public class AHSharePanel extends InnerPanel {
    boolean isNeedSort = true;
    Set<Integer> rowSet = new TreeSet<Integer>();
    private static final String RATE_CODE = "RMB";
    private static final String RATE_FIELD_ID = ResManager.getFieldID("Rate");
    private List<String> rateIdList = new ArrayList<String>();

    Color bgColor = null;
    Font bolderFont = null;
    Font plainFont = null;
    Font numberFont = null;
    JPanel topPanel = new JPanel();
    IQLabel hkStockTextLabel = new IQLabel();
    IQLabel aStockTextLabel = new IQLabel();
    IQLabel rateTextLabel = new IQLabel();
    IQLabel rateLabel = new IQLabel();
    
    IQLabel delayNoteLable = new IQLabel();
    
    public IQScrollPane scrollPane = new IQScrollPane();
    IQTable ahShareTable = new IQTable();
    AHShareTableModel model = new AHShareTableModel();
    AHSareTableHeaderCellRender headerRenderer = new AHSareTableHeaderCellRender();
    AHSareTableCellRender renderer = new AHSareTableCellRender();
    AHShareDataAccess dataAccess = new AHShareDataAccess();

    double autoResizeRatio = IQController.monitorRatio;

    public AHSharePanel(Screen screen) {
        createGUI();
        dataInit();
        this.screen = screen;
    }

    public void createGUI() {
        
        double[][] size = { { UnResizableTableLayout.FILL }, { 22 * autoResizeRatio, UnResizableTableLayout.FILL, 18 * autoResizeRatio } };
        //        double[][] size = { { UnResizableTableLayout.FILL }, { 22, UnResizableTableLayout.FILL } };
        this.setLayout(new UnResizableTableLayout(size));
        {
            double w = 780d;
            double[][] topSize = {
                    { 310 * autoResizeRatio, 182* autoResizeRatio,67* autoResizeRatio, UnResizableTableLayout.FILL,100 * autoResizeRatio, 65 * autoResizeRatio },
                    { UnResizableTableLayout.FILL } };
            //            double[][] topSize = { { 310 / w, UnResizableTableLayout.FILL, 200 / w, 65 / w },
            //                    { UnResizableTableLayout.FILL } };
            topPanel.setLayout(new UnResizableTableLayout(topSize));
            hkStockTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
            aStockTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
            
            
            
//            aStockTextLabel.setBorder(BorderFactory.createLineBorder(Color.RED));
            
            rateTextLabel.setHorizontalAlignment(SwingConstants.RIGHT);
//            rateTextLabel.setBorder(BorderFactory.createLineBorder(Color.RED));
            rateLabel.setHorizontalAlignment(SwingConstants.CENTER);
            

            topPanel.add(hkStockTextLabel, "0,0");
            topPanel.add(aStockTextLabel, "2,0");
            topPanel.add(rateTextLabel, "4,0");
            topPanel.add(rateLabel, "5,0");
        }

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

        //        ahShareTable.setBaseHeaderHeight(35);
        ahShareTable.setBaseHeaderHeight((int) (35 * autoResizeRatio));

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
                TableColumnModel colModel = sortTable.getColumnModel();
                HShareStockInfo info = dataAccess.getData(row);
                if (info != null) {
                	//TableColumnModel colModel = ahShareTable.getColumnModel();
                	int lastColIndex = colModel.getColumnCount();

                    //if (columnIndex == 10) {
                    if (columnIndex == lastColIndex - 1) {
                        TableColumn column = sortTable.getColumn(sortTable.getColumnName(columnIndex));
                        int selectedColumnWidth = column.getWidth();
                        // TableColumnModel colModel = sortTable.getColumnModel();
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
                            int iqMode = IQController.getInstance().getIQMode();
                            int funcId;

                            if (iqMode == IQClient.FIQ_MODE) {
                                funcId = IQClient.SINGLE_QUOTE_ID;
                            } else {
                                funcId = IQClient.MED_SINGLE_QUOTE_ID;
                            }
                            IQClient.getInstance().getIqController()
                                    .userPressedMenuitem(funcId, IQController.putCode(funcId, info.getStockCode()));
                        }
                        if (col == 5) {
                            int iqMode = IQController.getInstance().getIQMode();
                            int funcId;

                            if (iqMode == IQClient.FIQ_MODE) {
                                funcId = IQClient.SH_ASHARES_QUOTE_ID;
                            } else {
                                funcId = IQClient.MED_SINGLE_QUOTE_ID;
                            }
                            boolean isHaveSh = AccessRightController.getInstance().isHaveSHShareAccessRight();
                            boolean isHaveSz = AccessRightController.getInstance().isHaveSZShareAccessRight();
                            String stockCode = info.getAShareInfo().getShowCode();
                            boolean shShareCode = StaticDataController.isSHShareCode(stockCode);
                            boolean szSareCode = StaticDataController.isSZShareCode(stockCode);
                            if ((shShareCode && isHaveSh) || (szSareCode && isHaveSz)) {
                                IQClient.getInstance().getIqController()
                                        .userPressedMenuitem(funcId, IQController.putCode(funcId, stockCode));
                            }
                        }

                        return;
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

        
        delayNoteLable.setHorizontalAlignment(SwingConstants.LEFT);
        delayNoteLable.setVerticalAlignment(SwingConstants.CENTER);

        
    	if((!AccessRightController.getInstance().isHaveSZShareAccessRight() ||
    			!AccessRightController.getInstance().isHaveSHShareAccessRight())) {
	        this.add(topPanel, "0,0");
	        this.add(scrollPane, "0,1");
	        this.add(delayNoteLable, "0,2");
    	}else {
	        this.add(topPanel, "0,0");
	        this.add(scrollPane, "0,1,0,2");
	        //this.add(delayNoteLable, "0,2");
    		
    	}
        
        
    }

    private void setTableColumnWidth() {

        
        //        Util.setColumnWidth(ahShareTable, new int[] { 141, 58, 64, 71, 77, 80, 75, 77, 77, 78, 63 });
       // DataLoadScreen.NOT_FREE_AH = true;
    	if((!AccessRightController.getInstance().isHaveSZShareAccessRight() ||
    			!AccessRightController.getInstance().isHaveSHShareAccessRight())) {
    		
            Util.setColumnWidthbyRatio(ahShareTable, new int[] { 141, 58, 64, 71, 77, 80, 75, 77, 77, 78, 65 },
                    autoResizeRatio);
    	    		
    	            TableColumnModel colModel = ahShareTable.getColumnModel();
    	            
    	            if(colModel != null && colModel.getColumnCount() > 9) {
    	            	TableColumn tc = colModel.getColumn(9) ; 
    	            	colModel.removeColumn(tc);
    	            }
    	            
    	}else {
		        Util.setColumnWidthbyRatio(ahShareTable, new int[] { 141, 58, 64, 71, 77, 80, 75, 77, 77, 78, 63 },
                                   autoResizeRatio);
		}
		
    }

    ArrayList<String> fieldIds = new ArrayList<String>();
    ArrayList<String> ashareFieldIds = new ArrayList<String>();
    List<String> codeList;
    List<String> ashareCodeList;

    public void dataInit() {
        dataAccess.setAShareData(true);
        model.setDataAccess(dataAccess);
        headerRenderer.setDataAccess(dataAccess);
        renderer.setDataAccess(dataAccess);
        fieldIds.add(ResManager.getFieldID("code"));
        fieldIds.add(ResManager.getFieldID("nameEng"));
        fieldIds.add(ResManager.getFieldID("nameSChi"));
        fieldIds.add(ResManager.getFieldID("nameTChi"));
        fieldIds.add(ResManager.getFieldID("nominal"));
        fieldIds.add(ResManager.getFieldID("perChange"));
        fieldIds.add(ResManager.getFieldID("turnover"));
        ashareFieldIds.add(ResManager.getFieldID("nominal"));
        ashareFieldIds.add(ResManager.getFieldID("perChange"));
        ashareFieldIds.add(ResManager.getFieldID("turnover"));
        ashareFieldIds.add(ResManager.getFieldID("Premium"));
        ashareFieldIds.add(StaticConst.FIELDID_ASHARE_UPLIMIT);
        ashareFieldIds.add(StaticConst.FIELDID_ASHARE_DOWNLIMIT);

        rateIdList.add(RATE_FIELD_ID);
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    private void initCodeList() {
        codeList = Util.getAHShareCode();
        ashareCodeList = new ArrayList<String>();
        model.setAllstockNum(codeList.size());
        for (String code : codeList) {
            ashareCodeList.add(Util.getAShareCode(code));
        }
    }

    public synchronized void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                Thread t = new Thread(new Runnable() {
                    public void run() {
                        if (codeList == null) {
                            initCodeList();
                        }
                        dataAccess.changeCodeList(codeList);
                        screen.getCommandController().subscribeCode(codeList, fieldIds, screen);
                        screen.getCommandController().subscribeCode(ashareCodeList, ashareFieldIds, screen);
                        screen.getCommandController().subscribeCode(RATE_CODE, RATE_FIELD_ID, screen);
                    }
                });
                t.start();
            } else {
                dataAccess.setHighlightCode(null);
                dataAccess.changeCodeList(new ArrayList<String>());
                screen.getCommandController().unSubscribeCode(codeList, fieldIds, screen);
                screen.getCommandController().unSubscribeCode(ashareCodeList, ashareFieldIds, screen);
                screen.getCommandController().unSubscribeCode(RATE_CODE, rateIdList, screen);
            }
        }
    }

    public synchronized void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        if (obj != null) {
            if (obj instanceof QuoteQueue) {
                final QuoteQueue queue = (QuoteQueue) obj;
                this.updateRate(obj);

                synchronized (dataAccess) {
                    isNeedSort = dataAccess.updateData(queue, rowSet);
                }
                SwingUtilities.invokeLater(new Runnable() {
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
                                        model.fireTableRowsUpdated(0, 0);
                                    }
                                }
                            }
                            rowSet.clear();
                        }// end of synchronized
                        if (queue.isSnapShot()) {
                            model.fireTableDataChanged();
                        }
                    }
                });
            }
        }
    }

    public synchronized void updateRate(DataStruct obj) {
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
                        dataAccess.setAhRatio(rate);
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
        //TableColumnModel colModel = m_table.getColumnModel();
        TableColumnModel colModel = ahShareTable.getColumnModel(); 
    	int lastColIndex = colModel.getColumnCount();

        if (columnIndex == lastColIndex - 1) {
        	return;
        }
        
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
            newOrder = AHShareStockInfoComparator.ORDERBY_NOMINAL;
            break;
        case 3:
            newOrder = AHShareStockInfoComparator.ORDERBY_CHANGEPERCENT;
            break;
        case 4:
            newOrder = AHShareStockInfoComparator.ORDERBY_TURNOVER;
            break;
        case 5:
            newAsc = true;
            newOrder = AHShareStockInfoComparator.ORDERBY_ASHARECODE;
            break;
        case 6:
            newOrder = AHShareStockInfoComparator.ORDERBY_ASHARENOMINAL;
            break;
        case 7:
            newOrder = AHShareStockInfoComparator.ORDERBY_ASHARECHANGEPERCENT;
            break;
        case 8:
            newOrder = AHShareStockInfoComparator.ORDERBY_ASHARETURNOVER;
            break;
        case 9:
            newOrder = AHShareStockInfoComparator.ORDERBY_ASHAREPREMIUMPRICE;
            break;
        case 10:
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

        hkStockTextLabel.setForeground(ResManager.getColor("hkStockTextLabelColor"));
        aStockTextLabel.setForeground(ResManager.getColor("aStockTextLabelColor"));
        rateTextLabel.setForeground(ResManager.getColor("rateTextLabelColor"));
        rateLabel.setForeground(ResManager.getColor("rateLabelColor"));

        delayNoteLable.setBackground(ResManager.getColor("BackgroundColour"));
        delayNoteLable.setOpaque(true);
        delayNoteLable.setForeground(ResManager.getColor("rateTextLabelColor"));
        
        headerRenderer.setColor();
        renderer.setColor();
        scrollPane.getViewport().setBackground(ResManager.getColor("BackgroundColour"));
        if (dataAccess.getDataList().size() > 0)
            model.fireTableDataChanged();

        ahShareTable.getTableHeader().setBackground(ResManager.getColor("BackgroundColour"));
    }

    public void setFont() {
        bolderFont = ResManager.getFont("SectorScreen.AHSharePanel.bolderFont", autoResizeRatio);
        plainFont = ResManager.getFont("SectorScreen.AHSharePanel.plainFont", autoResizeRatio);
        numberFont = ResManager.getFont("SectorScreen.AHSharePanel.numberFont", autoResizeRatio);

        hkStockTextLabel.setFont(bolderFont);
        aStockTextLabel.setFont(bolderFont);
        rateTextLabel.setFont(plainFont);
        
       
        this.delayNoteLable.setFont(ResManager.getFont("FieldInforFont"));
        
        rateLabel.setFont(numberFont);

        headerRenderer.setFont();
        renderer.setFont();
    }

    public void setText() {
        hkStockTextLabel.setText(ResManager.getText("SectorScreen.HShare"));
        aStockTextLabel.setText(ResManager.getText("SectorScreen.AShare"));
        rateTextLabel.setText(ResManager.getText("SectorScreen.HKD2RMBRatio"));
        

        delayNoteLable.setText("  " +  ResManager.getText("MktOverviewScreen.GlobalIndexNote"));
        
        headerRenderer.setText();
        model.setText();
        setTableColumnWidth();
    }
}
