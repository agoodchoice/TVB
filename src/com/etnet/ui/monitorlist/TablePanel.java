package com.etnet.ui.monitorlist;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.event.AdjustmentEvent;
import java.awt.event.AdjustmentListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.Thread.UncaughtExceptionHandler;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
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
import com.etnet.client.Parameters;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.SortStruct;
import com.etnet.storage.struct.sortedstruct.SortFieldInfo;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.ChartPanel;
import com.etnet.ui.componets.FixedColTableHeaderUI;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.ResizeTable;
import com.etnet.ui.futures.futuresquotation.FuturesQuotationPanel;
import com.etnet.ui.limitalarm.arlertwindow.LimitAlarmAddWindow;
import com.etnet.ui.monitorlist.bean.DataAccess;
import com.etnet.ui.monitorlist.bean.Session;
import com.etnet.ui.translog.Util;

public class TablePanel extends ChartPanel {
    private IQScrollPane scrollPanel;
    private ResizeTable dataTable;
    private TableModel model;
    private TableRenderer tableBodyRenderer;
    private TableHeaderRenderer tableHeadRenderer = new TableHeaderRenderer();
    private DataAccess dataAccess;
    private MonitorListScreen screen;
    private List<String> fieldIdList = new ArrayList<String>();
    private boolean isWarrant = true;
    private boolean isStarMode = false;

    private FilterPanel filterPanel;
    private ContentPanel contentPanel;
    private HeaderPanel headerPanel;
    private UnderlyingInfoPanel underlyingInfoPanel;
    private JTableHeader th;

    private boolean isNeedSort = true;
    private Set<Integer> rowSet = new TreeSet<Integer>();
    private Integer colDataMask = 0x1FF;
    private Integer colDataMask_V2 = 0xFFF;

    private int[] marginWidths;
    private int[] miqColWidths;
    int cacheRecordNumber = 50;
    
    private boolean needAutoResize = true;
    protected static final int MARGIN_WIDTH = 3;
    //protected static final int MIN_COLWIDTH = 50;
    protected static final int MIN_ZOOM_COLWIDTH = 30;

    
//    private int[] warrColumnWidths = new int[] { 71, 125, 76, 62, 89, 78, 77, 56, 56, 95, 74, 93, 71, 82, 88, 88, 110,
//            77, 72, 85, 65, 60 };
    private int[] warrColumnWidths = new int[] { 71, 125, 76, 62, 80, 78, 77, 54, 54, 95, 82, 93, 71, 82, 88, 88, 110,
            77, 72, 85,    110, 85,65+50,85,85,160,160,85,  65, 60 };

    private int[] cbbcColumnWidths = new int[] { 71, 125, 76, 62, 80, 78, 77, 54, 54, 95, 95, 93, 71, 82, 110, 77, 72,
            85, 65, 60 };
    
    protected int zoomIndex = 2;
    double[] zoomSizeArray = new double[] { 0.69, 0.72, 0.95, 1.2, 1.25 };
    
    public TablePanel(Screen screen, boolean isWarrant) {
        this.screen = (MonitorListScreen) screen;

        this.isWarrant = isWarrant;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    public void frefreshTable() {
    	if(model != null){
    		model.fireTableDataChanged();
    	}
    }
    
    public List<String> getFieldIdList() {
        return fieldIdList;
    }

    public void setFieldIdList(List<String> fieldIdList) {
        // this.fieldIdList = fieldIdList;

        this.fieldIdList = new ArrayList<String>();
        this.fieldIdList.addAll(fieldIdList);

        this.fieldIdList.remove(HeaderPanel.ISSUER_SHORT_NAME);
        this.fieldIdList.remove(HeaderPanel.SEC_NAME);

        this.fieldIdList.add(ResManager.getFieldID("IssuerShortEnName"));
        this.fieldIdList.add(ResManager.getFieldID("IssuerShortScName"));
        this.fieldIdList.add(ResManager.getFieldID("IssuerShortTcName"));

        this.fieldIdList.add(ResManager.getFieldID("nameTChi"));
        this.fieldIdList.add(ResManager.getFieldID("nameSChi"));
        this.fieldIdList.add(ResManager.getFieldID("nameEng"));

        // add on 2010-12-1, to get CBBC called or not
        if (!isWarrant) {
        	this.fieldIdList.add(ResManager.getFieldID("Called"));
        }else {
//			this.fieldIdList.add(ResManager.getFieldID("SingleQuoteScreen.PotentialReturn"));
//
//			this.fieldIdList.add(ResManager.getFieldID("SingleQuoteScreen.InoutofRange"));
//			this.fieldIdList.add(ResManager.getFieldID("SingleQuoteScreen.DistanceToStrike"));
									        	
			this.fieldIdList.add(ResManager.getFieldID("D_LowerStrikeDistance"));
			this.fieldIdList.add(ResManager.getFieldID("D_UpperStrikeDistance"));
        }
    }

    private void createGUI() {
       // System.err.println("enter full createGUI()");
        dataAccess = new DataAccess();
        tableBodyRenderer = new TableRenderer();
        model = new TableModel();

        dataAccess.setWarrant(isWarrant);
        tableBodyRenderer.setDataAccess(dataAccess);
        tableHeadRenderer.setDataAccess(dataAccess);
        model.setDataAccess(dataAccess);

        dataTable = new ResizeTable();
        dataTable.setNeedAutoResize(true);
               
        //bug fix for resize 
        //dataTable.setXratio(TableLayout.xRatio);
        dataTable.setRatio(TableLayout.ratio);

        dataTable.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int column = dataTable.columnAtPoint(e.getPoint());
                if (column == 0) {
                    dataTable.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                } else {
                    dataTable.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
                }
            }

        });
        dataTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = dataTable.rowAtPoint(e.getPoint());
                Object obj = dataTable.getModel().getValueAt(row, 0);
                if (obj != null) {
                    String code = obj.toString();
                    if (e.getClickCount() >= 2) {
                        IQController.getInstance().userPressedMenuitem(
                                                                       IQClient.SINGLE_QUOTE_ID,
                                                                       IQController.putCode(IQClient.SINGLE_QUOTE_ID,
                                                                                            code));
                    }
                }
            }

            public void mousePressed(MouseEvent e) {
                int row = dataTable.rowAtPoint(e.getPoint());
                int col = dataTable.columnAtPoint(e.getPoint());
                Object obj = dataTable.getModel().getValueAt(row, 0);
                if (obj != null) {
                    String codeStr = Util.codeTrim(obj.toString());
                    if (col == 0) {
                        boolean hasRemoved = false;
                        int type = contentPanel.isWarrant() ? DataLoadScreen.SEC_TYPE_WARR
                                : DataLoadScreen.SEC_TYPE_CBBC;
                        if (Session.getFocusSecCode(type).contains(codeStr)) {
                            Session.removeFocusSecCode(codeStr, type);
                            hasRemoved = true;
                        } else {
                            Session.addFocusSecCode(codeStr, type);
                        }

                        if (isStarMode && hasRemoved) {
                            filterStar();
                        } else {
                            model.fireTableCellUpdated(row, 0);
                        }
                    }

                    // selected code
                    int preRow = dataAccess.getDataIndex(dataAccess.getCbbcWarCode());
                    dataAccess.setCbbcWarCode(codeStr);
                    model.fireTableRowsUpdated(row, row);
                    if (preRow >= 0) {
                        model.fireTableRowsUpdated(preRow, preRow);
                    }
                }
            }
        });

        dataTable.setModel(model);
        dataTable.setDefaultRenderer(Object.class, tableBodyRenderer);
        dataTable.setBaseRowHeight(19);
        dataTable.setBaseHeaderHeight(22);
        dataTable.setShowGrid(false);
        dataTable.setIntercellSpacing(new Dimension(0, 0));

        dataTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        dataTable.setRowSelectionAllowed(true);
        dataTable.setSelectionBackground(Color.ORANGE);

        initCol();

        th = dataTable.getTableHeader();
        th.setDefaultRenderer(tableHeadRenderer);
        th.setResizingAllowed(true);
        th.setReorderingAllowed(true);
        
        FixedColTableHeaderUI headerUI = new FixedColTableHeaderUI(this);
        headerUI.setFixedFrontCol(1); // column 0 need fixed
        th.setUI(headerUI);
        th.addMouseListener(new SortColumnListener(dataTable));

        scrollPanel = new IQScrollPane();
        scrollPanel.setCorner(JScrollPane.UPPER_RIGHT_CORNER, new JLabel());
        scrollPanel.getViewport().add(dataTable);
        scrollPanel.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        final JScrollBar bar = scrollPanel.getVerticalScrollBar();
        bar.addAdjustmentListener(new AdjustmentListener() {
            public void adjustmentValueChanged(AdjustmentEvent e) {
                if (isStarMode) {
                    return;
                }

                final int startIndex = Math.round((float) model.getRowCount() * e.getValue() / bar.getMaximum());
                BoundedRangeModel barModel = bar.getModel();
                final int endIndex = Math.round((float) model.getRowCount() * (e.getValue() + barModel.getExtent())
                        / bar.getMaximum()) - 1;
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        rollbar(startIndex, endIndex);
                    }
                });
            }
        });

        double[][] layoutSize = { { TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(layoutSize));
        this.add(scrollPanel, "0, 0");
    }

    public void initCol() {
        boolean isValidConfig = true;
        int colCount = model.getColumnCount();
        int[] colWidths = new int[colCount];
        miqColWidths = new int[colCount];
        int[] colIndex = new int[colCount];

        // int[] oldCols = { 0, 2, 1, 5, 3, 4, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19 };
        ArrayList<Integer> colList = loadColumnList();
        //ArrayList<Integer> colList_Test3 = new ArrayList<Integer>();
        
        if (colList == null || colList.size() != colCount) {
            isValidConfig = false;
        }
        
        for (int i = 0; i < colCount && isValidConfig; i++) {
        	if (Parameters.WARRCBBC_SAVE_VERSION.equalsIgnoreCase(Parameters.warrantCbbc_save_version)){
	            colWidths[i] = colList.get(i) & colDataMask_V2;
	            miqColWidths[i] = (colList.get(i) >> 12) & colDataMask_V2;
	            colIndex[i] = (colList.get(i) >> 24) & colDataMask_V2;
        	} else {
	            colWidths[i] = colList.get(i) & colDataMask;
	            miqColWidths[i] = (colList.get(i) >> 9) & colDataMask;
	            colIndex[i] = (colList.get(i) >> 18) & colDataMask;
        	}
            //colList_Test3.add(colWidths[i]);
            
            if (colIndex[i] >= colCount) {
                isValidConfig = false;
            }
            if (zoomIndex == 2) {
            	if (colWidths[i] < MIN_ZOOM_COLWIDTH) {
            		if (isWarrant) {
            			colWidths[i] = warrColumnWidths[i]; 
            		} else {
            			colWidths[i] = cbbcColumnWidths[i];
            		}
            	}            	
            } else {
            	if (colWidths[i] < MIN_ZOOM_COLWIDTH) {
            		if (isWarrant) {
                        colWidths[i] = MIN_ZOOM_COLWIDTH;
            		} else {
                        colWidths[i] = MIN_ZOOM_COLWIDTH;
            		}
            	}  
            }
        }

        if (isValidConfig) {
            for (int i = 0; i < colCount; i++) {
                dataTable.getColumnModel().moveColumn(dataTable.convertColumnIndexToView(colIndex[i]), i);
            }
            
            dataTable.setBaseColWidth(colWidths);
            //setColumnWidth(colWidths);
            
            //Do resize font size, row height setting using saved zoomIndex
            
            if(contentPanel != null){
                contentPanel.zoomIndex = zoomIndex;  //must notice parent zoomIndex
            }

            if(underlyingInfoPanel != null){
                underlyingInfoPanel.adjustZoomButtonVisible(zoomIndex);
            }

            dataTable.setBaseRowHeight((int)Math.rint((19 * zoomSizeArray[zoomIndex])));
            dataTable.setBaseHeaderHeight((int)Math.rint((22 * zoomSizeArray[zoomIndex])));

            //setZoomFont(zoomIndex);  //need test if need here as MQ don't set here

        } else {
            // when no local file, default no press A- or A+, zoomIndex is default value
            zoomIndex = 2;
//            if (isWarrant) {
//                dataTable.setBaseColWidth(warrColumnWidths);
//            } else {
//                dataTable.setBaseColWidth(cbbcColumnWidths);
//            }
            // setColumnWidth(colWidths);
            setDefaultColWidths();
        }
        //model.fireTableDataChanged();
        //dataTable.revalidate();
        //dataTable.repaint();
		this.invalidate();
        
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                setFont();
                repaint();
            }
        });
    }

    public void setDefaultColWidths() {
        if (isWarrant) {
            // setColumnWidth(warrColumnWidths);
            dataTable.setBaseColWidth(warrColumnWidths);
        } else {
            // setColumnWidth(cbbcColumnWidths);
            dataTable.setBaseColWidth(cbbcColumnWidths);
        }
    }

    // This function is called by mouse drag-drop Event to adjust the width of the Table column.
    public void reCalWidth() {
        
        int[] columnWidths = Util.getColumnWidth(dataTable);
        int[] newColumnWidths = new int[columnWidths.length];

        for (int i = 0; i < columnWidths.length; i++) {
            newColumnWidths[i] = (int) Math.ceil(columnWidths[i] / dataTable.getRatio());
        }

        dataTable.setBaseColWidth(newColumnWidths);
        
        //found changed column width & store to default setting Array: warrColumnWidths
        int[]  colWidths = dataTable.getBaseColWidth();
        if(colWidths!= null) {
            double resizeWidth = 0d;
            int resizeWidthInt = 0;
            double zoomFactor  = getZoomFactor(zoomIndex);
            //System.err.println("FullIQ reCalWidth(), reCalWidthed colWidths="+Arrays.toString(colWidths));
            //System.err.println("reCalWidthed, zoomIndex="+zoomIndex);
            for(int i=0; i< colWidths.length; i++){
                if (isWarrant) {
                    resizeWidth = warrColumnWidths[i]; 
                } else {
                    resizeWidth = cbbcColumnWidths[i];
                }
                
                for (int j=0; j< Math.abs(2-zoomIndex); j++) {
                    resizeWidth = resizeWidth * zoomFactor;
                    if (resizeWidth < MIN_ZOOM_COLWIDTH) {
                        resizeWidth = MIN_ZOOM_COLWIDTH;
                    }
                }
                
                resizeWidthInt = (int)Math.round(resizeWidth);
                if (colWidths[i] != resizeWidthInt) {
                    //System.err.println("in reCalWidth, width differ's Index order="+i);
                    resizeWidth = colWidths[i];
                    
                    for (int j=0; j<Math.abs(2-zoomIndex); j++) {
                        resizeWidth = resizeWidth / zoomFactor;
                        if (resizeWidth < MIN_ZOOM_COLWIDTH) {
                            resizeWidth = MIN_ZOOM_COLWIDTH;
                        }
                    }
                    if (isWarrant) {
                        warrColumnWidths[i] = (int)Math.round(resizeWidth);
                    } else {
                        cbbcColumnWidths[i] = (int)Math.round(resizeWidth);
                    }
                    // cannot setWidth as mouse drag& drop action has interrupt if setWidth called
                    //int realColumnWidth = (int)Math.round((resizeWidth * dataTable.getRatio())); 
                    //dataTable.getColumnModel().getColumn(i).setWidth(realColumnWidth);
                }
            }
        }
        //System.err.println("FullIQ, after reCalWidth, warr col_width = "+Arrays.toString(warrColumnWidths));
        //saveColList();  //don't do save here, as mouseReleased action has called saveColList() once
        //reCalMargin();  //no use. marked by Rocky
    }

//    public void reCalMargin() {
//        double ratio = dataTable.getRatio();
//        int[] columnWidths = dataTable.getBaseColWidth();
//        if (columnWidths == null) {
//            return;
//        }
//        marginWidths = new int[columnWidths.length];
//        for (int i = 0; i < columnWidths.length; i++) {
//            if (i == 0) {
//                marginWidths[i] = (int) (columnWidths[i] * ratio);
//            } else {
//                marginWidths[i] = marginWidths[i - 1] + (int) (columnWidths[i] * ratio);
//            }
//        }
//    }

    public void saveColList() {
        ArrayList<Integer> colList = new ArrayList<Integer>();
        //int[] baseColWidth  = dataTable.getBaseColWidth();
        
        for (int j = 0; j < dataTable.getColumnCount(); j++) {
            int miqColWidth = 0;
            int modelIndex = dataTable.getColumnModel().getColumn(j).getModelIndex();
            if (miqColWidths != null && j < miqColWidths.length) {
                miqColWidth = miqColWidths[dataTable.convertColumnIndexToView(modelIndex)];
            }

            colList.add((modelIndex << 24) + (miqColWidth << 12)  + (int)Math.rint((dataTable.getColumnModel().getColumn(j).getWidth() / dataTable.getRatio())));
            // colList.add((modelIndex << 18) + (miqColWidth << 9)  + (int)Math.rint((dataTable.getColumnModel().getColumn(j).getWidth() / dataTable.getRatio())));
        }
        
        String separator = System.getProperty("file.separator");
        String userProfileFilePath = System.getProperty("user.home") + separator + "IQ";
        String filePath = "";
        if (dataAccess.isWarrant()) {
            filePath = userProfileFilePath + separator + "warrantOrder.setting";
        } else {
            filePath = userProfileFilePath + separator + "cbbcOrder.setting";
        }

        ObjectOutputStream out = null;
        try {

            File file = new File(filePath);
            if (!file.exists()) {
                String folderPath = filePath.substring(0, filePath.lastIndexOf(File.separator));
                File folderFile = new File(folderPath);
                if (!folderFile.exists()) {
                    folderFile.mkdirs();
                }
                // file.createNewFile();
            }
            out = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(file)));
            out.writeObject(colList);
            String versionStr = Parameters.WARRCBBC_SAVE_VERSION;
            out.writeObject(versionStr);
            
            //write zoom index
            out.writeObject(Integer.toString(zoomIndex));
            
			out.flush();
            out.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (out != null) {
                try {
                	out.flush();
                    out.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public ArrayList<Integer> loadColumnList() {
        String separator = System.getProperty("file.separator");
        String userProfileFilePath = System.getProperty("user.home") + separator + "IQ";
        String filePath = "";
        if (dataAccess.isWarrant()) {
            filePath = userProfileFilePath + separator + "warrantOrder.setting";
        } else {
            filePath = userProfileFilePath + separator + "cbbcOrder.setting";
        }
        File file = new File(filePath);
        if (!file.exists()) {
            return null;
        }
        ArrayList<Integer> tempList = null;
        ObjectInputStream ois = null;
        try {
            ois = new ObjectInputStream(new FileInputStream(filePath));
            tempList = (ArrayList<Integer>) ois.readObject();
            
            String versionStr = (String) ois.readObject();
            Parameters.warrantCbbc_save_version = versionStr;
//            if ((versionStr == null) || (!versionStr.equals(Parameters.WARRCBBC_SAVE_VERSION))) {
//                tempList.clear();
//            }
            
            // load zoom index
			try {
	            Object temp = ois.readObject();
	            if (temp != null) {
	                zoomIndex = Integer.parseInt((String)temp);
	                // System.err.println("---------------in FIQ, read....zoomIndex=" + zoomIndex);
	            }
			}catch (Exception e) {
				zoomIndex = 2;
				System.err.println("There are Previous version of setting");
			}
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (ois != null) {
                try {
                    ois.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return tempList;
    }

    private void rollbar(int startIndex, int endIndex) {
        if (endIndex > (dataAccess.getStartIndex() + cacheRecordNumber - 1) || startIndex < dataAccess.getStartIndex()) {
            if (dataAccess.getDataList().size() != 0) {
                int newstartIndex = startIndex - 30;
                if (newstartIndex < 0)
                    newstartIndex = 0;
                cacheRecordNumber = endIndex - startIndex + 60;
                contentPanel.setStart(newstartIndex);
                contentPanel.setRecordNum(cacheRecordNumber);
                contentPanel.sendScrollRequest();
                dataAccess.setStartIndex(newstartIndex);
            }
        }
    }

    public void setColumnWidth(int[] colWidths) {
        if (isWarrant) {
            Util.setColumnWidth(dataTable, colWidths);
        } else {
            Util.setColumnWidth(dataTable, colWidths);
        }
    }

    public void update(DataStruct dataStruct) {
        if (dataStruct instanceof SortStruct) {
            if (!isStarMode) {
                this.updateSort((SortStruct) dataStruct);
            }
        } else if (dataStruct instanceof QuoteQueue) {
            this.updateQuoteQueue((QuoteQueue) dataStruct);
        }
    }

    public void updateSort(SortStruct struct) {
        final List<String> codeList = struct.getList();
        if (codeList != null) {
           // System.out.println("---> code list = " + codeList);
            final int total = struct.getListSize();
            List<String>[] codeArray = dataAccess.changeCodeList(codeList);
            if (codeArray != null) {
                final List<String> removeList = codeArray[0];
                final List<String> addList = codeArray[1];

                if ((removeList != null) && (removeList.size() > 0)) {
                    screen.getCommandController().unSubscribeCode(removeList, fieldIdList, screen);
                }

                if ((addList != null) && (addList.size() > 0)) {
                    screen.getCommandController().subscribeCode(addList, fieldIdList, screen);
                }

                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        if (codeList.equals(addList)) {
                            filterPanel.setSearchResult(total);
                        }
                        model.setAllStork(total);
                        model.fireTableDataChanged();
                    }
                });
            }
        }
    }

    public void clearCodeList() {
        List<String>[] codeArray = dataAccess.changeCodeList(new ArrayList<String>());
        if (codeArray != null) {
            List<String> removeList = codeArray[0];
            List<String> addList = codeArray[1];

            if ((removeList != null) && (removeList.size() > 0)) {
                screen.getCommandController().unSubscribeCode(removeList, fieldIdList, screen);
            }
            if ((addList != null) && (addList.size() > 0)) {
                screen.getCommandController().subscribeCode(addList, fieldIdList, screen);
            }

            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    model.setAllStork(0);
                    model.fireTableDataChanged();
                    filterPanel.setSearchResult(0);
                }
            });
        }
    }

    public void updateQuoteQueue(QuoteQueue queue) {
        synchronized (dataAccess) {
            isNeedSort = dataAccess.updateData(queue, rowSet);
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
                                // System.err.println("Update rowInTable     =" + rowInTable + " getDataRow =" +
                                // model.getRowCount());
                            }
                        }
                    }
                    rowSet.clear();
                }
            }
        });
    }

    public DataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(DataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public FilterPanel getFilterPanel() {
        return filterPanel;
    }

    public IQScrollPane getScrollPanel() {
        return scrollPanel;
    }

    public void setScrollPanel(IQScrollPane scrollPanel) {
        this.scrollPanel = scrollPanel;
    }

    public void setFilterPanel(FilterPanel filterPanel) {
        this.filterPanel = filterPanel;
    }

    public ContentPanel getWarPanel() {
        return contentPanel;
    }

    public void setWarPanel(ContentPanel warPanel) {
        this.contentPanel = warPanel;
        dataAccess.setSortOrder(warPanel.getSortOrder());
    }
    
    public void setUnderLyingPan(UnderlyingInfoPanel underlyingInfoPanel) {
        this.underlyingInfoPanel = underlyingInfoPanel;
    }
    
    public boolean isWarrant() {
        return isWarrant;
    }

    public void setWarrant(boolean isWarrant) {
        dataAccess.setWarrant(isWarrant);
        this.isWarrant = isWarrant;
    }

    public boolean isStarMode() {
        return isStarMode;
    }

    public void setStarMode(boolean isStarMode) {
        this.isStarMode = isStarMode;
        if (isStarMode) {
            dataAccess.setStartIndex(0);
            filterStar();
        }
    }

    public void filterStar() {
        int type = contentPanel.isWarrant() ? DataLoadScreen.SEC_TYPE_WARR : DataLoadScreen.SEC_TYPE_CBBC;
        Set<String> focusSecCode = Session.getFocusSecCode(type);
        final int total = focusSecCode.size();
        final List<String> codeList = new ArrayList<String>();
        codeList.addAll(focusSecCode);
        List<String>[] codeArray = dataAccess.changeCodeList(codeList);
        if (codeArray != null) {
            final List<String> removeList = codeArray[0];
            final List<String> addList = codeArray[1];

            screen.getCommandController().unSubscribeCode(removeList, fieldIdList, screen);
            screen.getCommandController().subscribeCode(addList, fieldIdList, screen);

            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    model.setAllStork(total);
                    filterPanel.setSearchResult(total);
                    model.fireTableDataChanged();
                }
            });
        }
    }

    public HeaderPanel getHeaderPanel() {
        return headerPanel;
    }

    public void setHeaderPanel(HeaderPanel headerPanel) {
        this.headerPanel = headerPanel;
    }

    public void changeSortColumn(int sortColumnIdx) {
        String sortType = contentPanel.getSortOrder().get(0).getOrder();
        tableHeadRenderer.setSortType(sortType);
        tableHeadRenderer.setSortColumnIdx(sortColumnIdx);
        // model.fireTableRowsUpdated(-1, -1);
        // this.setColumnWidth();
    }

    public void setColor() {
        tableHeadRenderer.setColor();
        
        dataTable.getTableHeader().setBackground(ResManager.getColor("BackgroundColour"));
        tableBodyRenderer.setColor();
        scrollPanel.getViewport().setBackground(ResManager.getColor("BackgroundColour"));
        
        

    }

    public void setFont() {
        
        setZoomFont(zoomIndex);
        
//        Font tableNameFont = ResManager.getFont("TableNameFont_Warr");
//        Font tableHeaderFont = ResManager.getFont("TableHeaderNameFont_Warr");
//        Font tableValueFont = ResManager.getFont("TableValueFont");
//        tableHeadRenderer.setFonts(tableHeaderFont);
//        tableBodyRenderer.setFonts(tableNameFont, tableValueFont);
//        
//        // for initcol() A-+ zoom index
//        if (zoomIndex != 2)
//            setZoomFont(zoomIndex);
        
    }
    
    public void setZoomFont(int index) {
        Font tableNameFont = ResManager.getFont("TableNameFont_Warr", zoomSizeArray[index]);
        Font tableValueFont = ResManager.getFont("TableValueFont", zoomSizeArray[index]);
        
        tableHeadRenderer.setFonts(tableNameFont);
        tableBodyRenderer.setFonts(tableNameFont, tableValueFont);
    }

    public void setText() {
        model.setText();
        // this.setColumnWidth();
    }
    
    public void setZoomIndex(int zoomIndex) {
        this.zoomIndex = zoomIndex;
    }
    
    public void setZoomInOut(final int fontIndex) {
               
        this.setZoomWidth4Table(fontIndex);
        
        dataTable.setBaseRowHeight((int)Math.rint((19 * zoomSizeArray[fontIndex] )));
        dataTable.setBaseHeaderHeight((int)Math.rint((22 * zoomSizeArray[fontIndex])));
        
        //this.invalidate();
        this.revalidate();
        
		SwingUtilities.invokeLater(new Runnable() {
		    public void run() {
		    	setZoomFont(fontIndex); //OK.
		    	repaint();
		    }
		});
		    	
        // this.repaint();
        //Store A-A+ index and column width
        // saveColList();
        zoomIndex = fontIndex;
    }
    
    public void setZoomWidth4Table(int index) {
        int[]  colWidths = dataTable.getBaseColWidth();
        if(colWidths!= null) {
            int[] colWidths_Resize = new int[colWidths.length] ;
            double resizeWidth = 0d;
            double zoomFactor = getZoomFactor(index);
            //System.err.println("FullIQ, Zoom Index = "+index);
            //System.err.println("FullIQ, colWidths before zoom = "+Arrays.toString(colWidths));
            
            for(int i=0; i< colWidths.length; i++){             
                if (isWarrant) {
                    resizeWidth = warrColumnWidths[i]; 
                } else {
                    resizeWidth = cbbcColumnWidths[i];
                }
                
                for (int j=0; j< Math.abs(2-index); j++) {
                    resizeWidth = resizeWidth * zoomFactor;
                    if (resizeWidth < MIN_ZOOM_COLWIDTH) {
                        resizeWidth = MIN_ZOOM_COLWIDTH;
                    }
                }
                colWidths_Resize[i] = (int)Math.round(resizeWidth);
                
                //below setWidth is must in order to save a correct local file settings
                int realColumnWidth = (int)Math.round((resizeWidth * dataTable.getRatio())); 
                dataTable.getColumnModel().getColumn(i).setWidth(realColumnWidth);
            }
            //System.err.println("FullIQ, colWidths after zoom = "+Arrays.toString(colWidths_Resize));
            //System.err.println("=======================================================================================");
            dataTable.setBaseColWidth(colWidths_Resize);
        }
    }
    
    public double getZoomFactor(int index) {
        double zoomFactor  = 1.0d;
        if (index > 2) {
            zoomFactor = 1.25d;  //1.265d; //1.125
        } else if (index == 2){
            zoomFactor = 1.0d; //1.125
        } else {
            zoomFactor = 1.0d / 1.25d;
        }
        return zoomFactor;
    }

    class SortColumnListener extends MouseAdapter {
        protected JTable m_table;

        public SortColumnListener(JTable table) {
            m_table = table;
        }

        public void mouseClicked(MouseEvent e) {
            TableColumnModel colModel = m_table.getColumnModel();
            final int columnIdx = colModel.getColumnIndexAtX(e.getX());
            int index = m_table.convertColumnIndexToModel(columnIdx);
            int[] colWidths = new int[m_table.getColumnCount()];
            
            for (int i = 0; i < m_table.getColumnCount(); i++) {
                // System.out.println("[WarrantPanel] row = " + i + ", getWidth = " + colModel.getColumn(i).getWidth());
                // System.out.println("[WarrantPanel] row = " + i + ", getPreferredWidth = " +
                // colModel.getColumn(i).getPreferredWidth());
                colWidths[i] = colModel.getColumn(i).getPreferredWidth();
            }

            int oldColumnIdx = tableHeadRenderer.getSortColumnIdx();
            if (index == oldColumnIdx) {
                String newSortType = tableHeadRenderer.getSortType().equalsIgnoreCase(SortFieldInfo.SORT_ASC) ? SortFieldInfo.SORT_DES
                        : SortFieldInfo.SORT_ASC;
                tableHeadRenderer.setSortType(newSortType);

                SortFieldInfo sfi = contentPanel.getSortOrder().getOrder(0);
                sfi.setOrder(newSortType);

                if (isStarMode) {
                    dataAccess.sortData();
                } else {
                    contentPanel.sendSortRequest();
                }
            } else {
                String sortType = headerPanel.setSort(index);
                tableHeadRenderer.setSortColumnIdx(index);
                tableHeadRenderer.setSortType(sortType);
            }

            // model.fireTableRowsUpdated(-1, -1);
            // setColumnWidth();
            // setColumnWidth(colWidths);
            m_table.getTableHeader().repaint();
        }
    }

}
