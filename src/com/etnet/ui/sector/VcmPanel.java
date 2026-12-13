package com.etnet.ui.sector;

import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.AdjustmentEvent;
import java.awt.event.AdjustmentListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import javax.swing.BoundedRangeModel;
import javax.swing.JLabel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.staticdata.StockInfo;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.SortStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.sector.bean.VcmDataAccess;
import com.etnet.ui.sector.bean.VcmDataAccess.VcmRecordStruct;
import com.etnet.ui.translog.Util;

public class VcmPanel extends InnerPanel {
    boolean isActive = false;
    
    private List<String> fieldIds = new ArrayList<String>();
    private List<String> sortFieldIds = new ArrayList<String>();
    private IQScrollPane scrollPane = new IQScrollPane();
    private JScrollBar bar;
    
    private IQTable sortTable = new IQTable();
    private VcmDataAccess dataAccess = new VcmDataAccess();
    private VcmTableModel model;
    private VcmTableRenderer renderer;
    private VcmHeaderTableRenderer headRenderer;

    private boolean isNeedSort = true;
    private Set<Integer> rowSet = new TreeSet<Integer>();
    private JTableHeader th;

    private long previousTimeStamp = 0;
    private long updatedTimes = 0;
    private boolean isNeedupdate = true;


    private static final String SORT_REQ_ID = "6";
    private final String SORT_REQ_CODE = "1";
    private final String SORT_REQ_SORT_FID = "431";
    
    private int seqNo = -1;
    private int cacheRecordNumber = 50;
    double autoResizeRatio = IQController.monitorRatio;
    protected String stockCode = "";

    //    private IQButton etfBtn = new IQButton();

    public VcmPanel(Screen screen) {
        this.screen = screen;
//        this.topPanel = topPanel;
        initFieldIds();
        createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }
    
    private void initFieldIds() {
        fieldIds.clear();
        fieldIds.add(ResManager.getFieldID("code"));
        
        fieldIds.add(ResManager.getFieldID("nameSChi"));
        fieldIds.add(ResManager.getFieldID("nameTChi"));
        fieldIds.add(ResManager.getFieldID("S_NameEng"));
        fieldIds.add(ResManager.getFieldID("D_VcmTriggerPeriod"));        

//        sortFieldIds.clear();
//        sortFieldIds.add(ResManager.getFieldID("code"));
//        if (ResManager.getLanguage() == ResManager.ENG) {
//            sortFieldIds.add(StaticConst.FIELDID_NAMEENG);
//        } else if (ResManager.getLanguage() == ResManager.SC) {
//            sortFieldIds.add(StaticConst.FIELDID_NAMESCHI);
//        } else if (ResManager.getLanguage() == ResManager.TC) {
//            sortFieldIds.add(StaticConst.FIELDID_NAMETCHI);
//        }
//        
//        sortFieldIds.add(ResManager.getFieldID("nominal"));
//        sortFieldIds.add(ResManager.getFieldID("change"));
//        sortFieldIds.add(ResManager.getFieldID("perChange"));
//
//        sortFieldIds.add(ResManager.getFieldID("Etf_Nav"));
//        sortFieldIds.add(ResManager.getFieldID("Etf_Prem"));
//
//        if (ResManager.getLanguage() == ResManager.ENG) {
//            sortFieldIds.add(ResManager.getFieldID("En_UnderlyAsset"));
//            sortFieldIds.add(ResManager.getFieldID("En_Asset"));
//        } else if (ResManager.getLanguage() == ResManager.SC) {
//            sortFieldIds.add(ResManager.getFieldID("Sc_UnderlyAsset"));
//            sortFieldIds.add(ResManager.getFieldID("Sc_Asset"));
//        } else if (ResManager.getLanguage() == ResManager.TC) {
//            sortFieldIds.add(ResManager.getFieldID("Tc_UnderlyAsset"));
//            sortFieldIds.add(ResManager.getFieldID("Tc_Asset"));
//        }

    }

    private void setTableColumnWidth() {
        //Util.setColumnWidth(sortTable, new int[] { 75, 142, 75, 65, 75, 105, 75, 270, 190 });
        Util.setColumnWidthbyRatio(sortTable, new int[] { 142, 75, 142, 75, 85, 85, 207 }, autoResizeRatio);
        //        Util.setColumnWidth(sortTable, new int[] { 142, 75, 142, 75, 85, 85,207});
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
                System.err.println("addList=" + addList + "\t fieldIds=" + fieldIds + "\t screen="
                        + screen.getClass().getSimpleName());
                screen.getCommandController().subscribeCode(addList, fieldIds, screen);
            }
            
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    synchronized (dataAccess) {
                       // model.setDataRow(dataRow);
                        model.fireTableDataChanged();
                    }
                }
            });
        }
    }

    public void clearData() {
        dataAccess.clearData();
    }
    

    
    private synchronized void rollbar(final int startIndex, final int endIndex) {
        if (endIndex > (dataAccess.getStartIndex() + cacheRecordNumber - 1) || startIndex < dataAccess.getStartIndex()) {
            if (seqNo != -1 && dataAccess.getDataList().size() != 0) {
//                SwingUtilities.invokeLater(new Runnable() {
//                    public void run() {
                        int newstartIndex = (startIndex - 20 < 0) ? 0 : (startIndex - 20);
                        cacheRecordNumber = endIndex - startIndex + 40;

                        String sortFieldId = SORT_REQ_SORT_FID;
                       // String sortOrder = sortOrder;
                        String sortOrder = dataAccess.getSortOrder();
                        seqNo = screen.getCommandController().subscribeCodeSorting(SORT_REQ_ID, -1, SORT_REQ_CODE,
                                                                                   sortFieldId, sortOrder, newstartIndex,
                                                                                   cacheRecordNumber, screen);
                        dataAccess.setStartIndex(newstartIndex);
                   // }
//                });
            }
        }
    }
    
    @Override
    public void createGUI() {
        model = new VcmTableModel();
        renderer = new VcmTableRenderer();
        headRenderer = new VcmHeaderTableRenderer();

        double[][] size = { { UnResizableTableLayout.FILL }, { UnResizableTableLayout.FILL } };
        this.setLayout(new UnResizableTableLayout(size));
        renderer.setDataAccess(dataAccess);
        model.setDataAccess(dataAccess);
        headRenderer.setDataAccess(dataAccess);

        double[][] tempSize = { { 0.45, UnResizableTableLayout.FILL }, { UnResizableTableLayout.FILL } };

//        tempJpl.setLayout(new UnResizableTableLayout(tempSize));
//        tempJpl.add(etfBtn, "1,0");
//        topPanel.add(tempJpl, "4,1,5,1");

        scrollPane.getViewport().add(sortTable);
        sortTable.setModel(model);
        //        sortTable.setRowHeight(22);
        sortTable.setRowHeight((int) (22 * autoResizeRatio));
        sortTable.setDefaultRenderer(Object.class, renderer);
        sortTable.setRowSelectionAllowed(false);
        sortTable.setShowGrid(false);
        sortTable.setIntercellSpacing(new Dimension(0, 0));

        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, new JLabel());
        sortTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        //scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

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
                VcmRecordStruct info = dataAccess.getData(row);
                if (info != null) {
                    if (e.getClickCount() == 2) {
//                        int col = sortTable.getSelectedColumn();
                        //if (col == 2 || col == 1) 
//                        {
                            IQController iqcController = IQController.getInstance();
                            int iqMode = iqcController.getIQMode();
                            int funcId;

                            if (iqMode == IQClient.FIQ_MODE) {
                                funcId = IQClient.SINGLE_QUOTE_ID;
                            } else {
                                funcId = IQClient.MED_SINGLE_QUOTE_ID;
                            }
                            
                            Map<Object, Object> linkInfoMap = IQController.putCode(funcId, info.getDisplayCode());
                            linkInfoMap.put(StaticConst.CHANGE_TO_VCM_TAB, Boolean.TRUE);
                            
                            IQClient.getInstance().getIqController().userPressedMenuitem(
                                                                                         funcId,
                                                                                         linkInfoMap);
                            return;
//                        }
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
        
//        etfBtn.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                openNetEtf();
//            }
//        });
        
        setTableColumnWidth();
        this.add(scrollPane, "0,0");

    }
    
    

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                SendSortRequest();
                //We should send sort request to NSS
            } else {
                dataAccess.setHighlightCode(null);
                bar.setValue(0);

                List<String>[] codeList = dataAccess.changeCodeList(new ArrayList<String>());
                if (codeList != null && codeList.length == 2 && codeList[0].size() != 0) {
                    screen.getCommandController().unSubscribeCode(codeList[0], fieldIds, screen);
                }
                if (seqNo != -1) {
                    String sortFieId = SORT_REQ_SORT_FID;
                    screen.getCommandController().unSubscribeCodeSorting(SORT_REQ_ID, seqNo, sortFieId, screen);
                    seqNo = -1;
                }

            }
        }
    }

    private void SendSortRequest() {
        dataAccess.setHighlightCode(null);
        cacheRecordNumber = 50;
        bar.setValue(0);

        String fieldId = SORT_REQ_SORT_FID;
        String sortOrder = dataAccess.getSortOrder();
        seqNo = screen.getCommandController().subscribeCodeSorting(SORT_REQ_ID, -1, SORT_REQ_CODE, fieldId,
                                                                   sortOrder, 0, cacheRecordNumber, screen);

        model.fireTableDataChanged();
    }

    @Override
    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        // TODO Auto-generated method stub
        if (obj instanceof SortStruct) {
            final SortStruct struct = (SortStruct) obj;
            //List<String> codeList = struct.getList();
            List<String> codeList = struct.getList();
            List<String> addList_Eligible_VCM = new ArrayList();
            
            for(String serverCode :codeList ) {
            	String code_temp = serverCode;
            	if(serverCode.indexOf("_") >= 0) {
            		code_temp = serverCode.substring(0, serverCode.indexOf("_"));
            	}
            	
        		StockInfo stockInfo = StaticDataController.getStockInfoMap().get(code_temp);
            	if(stockInfo != null) {
            		boolean isEligible_VCM = stockInfo.isVCM();
            		if(isEligible_VCM) {
            			addList_Eligible_VCM.add(serverCode);
            		}
            	}
            }
            
            codeList = addList_Eligible_VCM;
            
            
            
            final int codeListSize = codeList.size();
            this.cacheRecordNumber = codeListSize;
            final int totalRecordinServer = struct.getListSize();
            
            int seqIndata = struct.getSeqNo();
            final int dataRow = struct.getListSize();
            if (seqIndata != this.seqNo) {
                return;
            }
            if (codeList != null) {
               // requestData(codeList, dataRow);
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
                    
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            
                            if (model.getRowCount() != totalRecordinServer) {
                                model.setDataRow(totalRecordinServer); // Added for Rollbar
                                model.fireTableDataChanged();
                            }
                            
                        }
                    });
                }
            
            }
        } else if (obj instanceof QuoteQueue) {
            QuoteQueue queue = (QuoteQueue) obj;
            final boolean isSnapshot = queue.isSnapShot();
            if (queue.size() < 1) {
                return;
            }
            
            //isNeedSort = dataAccess.updateData(queue, rowSet);
            //model.fireTableRowsUpdated(-1, -1);
            dataAccess.updateData(queue);
            model.fireTableDataChanged();
            
            //updaterowsInTable(isSnapshot);
        }
    }

    public void setColor() {
        
//        Color topFiftyHeadBGColor = ResManager.getColor("topFiftyHeadBGColor");
//        topPanel.setBackground(topFiftyHeadBGColor);
//        tempJpl.setBackground(topFiftyHeadBGColor);
        
//        Color buttonFgColor = ResManager.getColor("Sector.ButtonFgColor");
//        Color buttonColor = ResManager.getColor("ButtonColor");
//        etfBtn.setBackground(buttonColor);
//        etfBtn.setForeground(buttonFgColor);

        renderer.setColor();
        headRenderer.setColor();
        scrollPane.getViewport().setBackground(ResManager.getColor("BackgroundColour"));
        this.setBackground(ResManager.getColor("topFiftyHeadBGColor"));
        //if (dataAccess.getDataList().size() > 0)
        model.fireTableDataChanged();
        sortTable.getTableHeader().setBackground(ResManager.getColor("BackgroundColour"));
        
        this.setTableColumnWidth();
    }

    public void setFont() {
        renderer.setFont();
        headRenderer.setFont();

        Font linkBtn = ResManager.getFont("SectorScreen.IndustryConstituentsPanel.highlightFont", autoResizeRatio);
        //etfBtn.setFont(linkBtn);
    }

    public void setHighlightCode(String highlightCode ){
        dataAccess.setHighlightCode(highlightCode);
    }
    
    public void setText() {
        model.setText();
        // renderer.setText();
        setTableColumnWidth();

    }

    public VcmDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(VcmDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }
    
    public VcmTableModel getModel() {
        return model;
    }

    public void setModel(VcmTableModel model) {
        this.model = model;
    }

    public IQScrollPane getScrollPane() {
        return scrollPane;
    }

 
    private synchronized void doMouseClick(int columnIndex) {
//        int newOrder = -1;
//        boolean newAsc = false;
//        switch (columnIndex) {
//        case 0:
//            newAsc = true;
//            newOrder = EtfStockInfoComparator.ORDERBY_CODE;
//            break;
//        case 1:
//            newAsc = true;
//            newOrder = EtfStockInfoComparator.ORDERBY_NAME;
//            break;
//        case 2:
//            newOrder = EtfStockInfoComparator.ORDERBY_NOMINAL;
//            break;
//        case 3:
//            newOrder = EtfStockInfoComparator.ORDERBY_STOCKCHANGE;
//            break;
//        case 4:
//            newOrder = EtfStockInfoComparator.ORDERBY_STOCKCHANGEPERCENT;
//            break;
//        case 5:
//            newOrder = EtfStockInfoComparator.ORDERBY_NAV;
//            break;
//        case 6:
//            newOrder = EtfStockInfoComparator.ORDERBY_PREM;
//            break;
//        case 7:
//            newAsc = true;
//            newOrder = EtfStockInfoComparator.ORDERBY_UNDERLYASSET;
//            break;
//        case 8:
//            newAsc = true;
//            newOrder = EtfStockInfoComparator.ORDERBY_ASSET;
//            break;
//        default:
//            break;
//        }
          
//        if (newOrder != -1) {
//            if (newOrder == oldOrder) {
//                dataAccess.setAsc(!dataAccess.isAsc());
//            } else {
//                dataAccess.setOrder(newOrder);
//                dataAccess.setAsc(newAsc);
//            }
//            if (seqNo != -1) {
//                String fieldId = sortFieldIds.get(oldOrder);
//                screen.getCommandController().unSubscribeCodeSorting(SORT_REQ_ID, seqNo, fieldId, screen);
//                seqNo = -1;
//
//                List<String>[] codeList = dataAccess.changeCodeList(new ArrayList());
//                if (codeList[0] != null && codeList[0].size() > 0) {
//                    screen.getCommandController().unSubscribeCode(codeList[0], fieldIds, screen);
//                }
//            }
//
//            String fieldId = sortFieldIds.get(newOrder);
//            seqNo = screen.getCommandController().subscribeCodeSorting(SORT_REQ_ID, -1, SORT_REQ_CODE, fieldId,
//                                                                       getAscStr(), 0, cacheRecordNumber, screen);
//
//            dataAccess.setStartIndex(0);
//            SwingUtilities.invokeLater(new Runnable() {
//                public void run() {
//                    bar.setValue(0);
//                    model.fireTableRowsUpdated(-1, -1);
//                    setTableColumnWidth();
//                }
//            });
//        }
          if(columnIndex ==0){
              dataAccess.reverseSortOrder();
              dataAccess.setStartIndex(0);
              SendSortRequest();
              
              model.fireTableRowsUpdated(-1, -1);
              bar.setValue(0);
              setTableColumnWidth();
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
}
