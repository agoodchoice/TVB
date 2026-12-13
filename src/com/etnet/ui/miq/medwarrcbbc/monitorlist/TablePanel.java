package com.etnet.ui.miq.medwarrcbbc.monitorlist;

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
import java.util.ArrayList;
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
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.SortStruct;
import com.etnet.storage.struct.sortedstruct.SortFieldInfo;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.FixedColTableHeaderUI;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.monitorlist.bean.DataAccess;
import com.etnet.ui.monitorlist.bean.Session;
import com.etnet.ui.translog.Util;

public class TablePanel extends JPanel {
    private IQScrollPane scrollPanel;
    private IQTable dataTable;
    private TableModel model;
    private TableRenderer tableBodyRenderer;
    private TableHeaderRenderer tableHeadRenderer = new TableHeaderRenderer();
    private DataAccess dataAccess;
    private MedMonitorListScreen screen;
    private List<String> fieldIdList = new ArrayList<String>();
    private boolean isWarrant = true;
    private boolean isStarMode = false;

    private FilterPanel filterPanel;
    private ContentPanel contentPanel;
    private HeaderPanel headerPanel;

    private boolean isNeedSort = true;
    private Set<Integer> rowSet = new TreeSet<Integer>();
    private Integer colDataMask = 0x1FF;
    private Integer colDataMask_V2 = 0xFFF;
    private int[] marginWidths;
    private int[] fiqColWidths;
    int cacheRecordNumber = 50;
    protected static final int MARGIN_WIDTH = 3;
    protected static final int MIN_COLWIDTH = 40;
    protected int zoomIndex = 2;
    
    private int[] warrColumnWidths_bak = new int[] { 61, 105, 56, 52, 69, 68, 56, 55, 55, 85, 64, 83, 65, 65, 57, 77, 95,
            75, 55, 65, 45, 45 };
    
    private int[] warrColumnWidths_big = new int[] { 71, 125, 76, 62, 80, 78, 77, 54, 54, 95, 82, 93, 71, 82, 88, 88, 110,
            77, 72, 85,    85, 110,65,85,85,140,140,85,     65, 60 };

    private int[] warrColumnWidths = new int[]     { 61, 105, 56, 52, 69, 68, 56, 55, 55, 85, 64, 83, 65, 65, 57, 77, 95,
            75, 55, 65,       65+15, 110,55+10+10+10,65,65, 69+20+20,69+20+20,  65,      45, 45 };

    
    private int[] cbbcColumnWidths = new int[] { 61, 105, 56, 52, 69, 68, 57, 46, 56, 85, 64, 83, 61, 72, 90, 67, 62,
            75, 55, 50 };

    public void frefreshTable() {
    	if(model != null){
    		model.fireTableDataChanged();
    	}
    }
    
    public TablePanel(Screen screen, boolean isWarrant) {
        this.screen = (MedMonitorListScreen) screen;
        this.isWarrant = isWarrant;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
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
        this.fieldIdList.add(ResManager.getFieldID("Called"));
        
        //add on  2019-08-27 for inline Warrant  
		this.fieldIdList.add(ResManager.getFieldID("D_PotentialReturn"));

		this.fieldIdList.add(ResManager.getFieldID("D_isInTheRange"));
		this.fieldIdList.add(ResManager.getFieldID("D_StrikeDistanceRate"));
								        	
		this.fieldIdList.add(ResManager.getFieldID("D_LowerStrikeDistanceRate"));
		this.fieldIdList.add(ResManager.getFieldID("D_UpperStrikeDistanceRate"));
		
		this.fieldIdList.add(ResManager.getFieldID("D_LowerStrikeDistance"));
		this.fieldIdList.add(ResManager.getFieldID("D_UpperStrikeDistance"));
		
		this.fieldIdList.add(ResManager.getFieldID("D_UpperStrikePrice"));
		this.fieldIdList.add(ResManager.getFieldID("D_LowerStrikePrice"));
		this.fieldIdList.add(ResManager.getFieldID("D_StrikeWidth"));

    }

    private void createGUI() {
        dataAccess = new DataAccess();
        tableBodyRenderer = new TableRenderer();
        model = new TableModel();

        dataAccess.setWarrant(isWarrant);
        tableBodyRenderer.setDataAccess(dataAccess);
        tableHeadRenderer.setDataAccess(dataAccess);
        model.setDataAccess(dataAccess);

        dataTable = new IQTable();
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
                int col = dataTable.columnAtPoint(e.getPoint());
                Object obj = dataTable.getModel().getValueAt(row, 0);
                if (obj != null) {
                    String code = obj.toString();
                    if (e.getClickCount() >= 2) {
                        IQController.getInstance().userPressedMenuitem(
                                                                       IQClient.MED_SINGLE_QUOTE_ID,
                                                                       IQController
                                                                               .putCode(IQClient.MED_SINGLE_QUOTE_ID,
                                                                                        code));
                    }
                }
            }

            public void mousePressed(MouseEvent e) {
                int row = dataTable.rowAtPoint(e.getPoint());
                int col = dataTable.columnAtPoint(e.getPoint());
                Object obj = dataTable.getModel().getValueAt(row, 0);
                if (obj != null) {
                    String code = obj.toString();
                    String codeStr = Util.codeTrim(code);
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
        dataTable.setRowHeight(15);
        dataTable.setBaseHeaderHeight(16);
        dataTable.setShowGrid(false);
        dataTable.setIntercellSpacing(new Dimension(0, 0));

        dataTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        dataTable.setRowSelectionAllowed(true);
        dataTable.setSelectionBackground(Color.ORANGE);

        initCol();

        JTableHeader th = dataTable.getTableHeader();
        th.setDefaultRenderer(tableHeadRenderer);

        th.setResizingAllowed(true);
        th.setReorderingAllowed(true);
        th.addMouseListener(new SortColumnListener(dataTable));

        th.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseMoved(MouseEvent e) {
                JTableHeader header = (JTableHeader) e.getSource();
                Point p = new Point(e.getX(), e.getY());
                int columnIndex = header.columnAtPoint(p);
                boolean isHand = true;
                if (columnIndex == -1) {
                    header.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
                    return;
                }

                marginWidths = new int[dataTable.getColumnCount()];
                for (int i = 0; i < dataTable.getColumnCount(); i++) {
                    if (i == 0) {
                        marginWidths[i] = (int) (dataTable.getColumnModel().getColumn(i).getWidth() * 1);
                    } else {
                        marginWidths[i] = marginWidths[i - 1]
                                + (int) (dataTable.getColumnModel().getColumn(i).getWidth() * 1);
                    }
                }

                if (marginWidths == null) {
                    return;
                }
                for (int i = 0; i < marginWidths.length; i++) {
                    if (e.getX() > (marginWidths[i] - MARGIN_WIDTH) && e.getX() <= (marginWidths[i] + MARGIN_WIDTH)) {
                        isHand = false;
                        break;
                    }
                }
                if (isHand) {
                    if (header.columnAtPoint(p) == 0) {
                        header.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
                    } else {
                        header.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    }
                } else {
                    header.setCursor(Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR));
                }
            }
        });

        FixedColTableHeaderUI headerUI = new FixedColTableHeaderUI(this);
        headerUI.setFixedFrontCol(1); // column 0 need fixed

        th.setUI(headerUI);

        // only for test
        // dataTable.setShowGrid(true);
        // dataTable.setIntercellSpacing(new Dimension(1, 1));
        // th.setResizingAllowed(true);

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
        fiqColWidths = new int[colCount];
        int[] colIndex = new int[colCount];

        // int[] oldCols = { 0, 2, 1, 5, 3, 4, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19 };
        ArrayList<Integer> colList = loadColumnList();
        if (colList == null || colList.size() != colCount) {
            isValidConfig = false;
        }

        for (int i = 0; i < colCount && isValidConfig; i++) {
        	if(Parameters.WARRCBBC_SAVE_VERSION.equalsIgnoreCase(Parameters.warrantCbbc_save_version)){
                fiqColWidths[i] = colList.get(i) & colDataMask_V2;
                colWidths[i] = (colList.get(i) >> 12) & colDataMask_V2;
                colIndex[i] = (colList.get(i) >> 24) & colDataMask_V2;
        	}else{
                fiqColWidths[i] = colList.get(i) & colDataMask;
                colWidths[i] = (colList.get(i) >> 9) & colDataMask;
                colIndex[i] = (colList.get(i) >> 18) & colDataMask;
        	}

            if (colIndex[i] >= colCount) {
                isValidConfig = false;
            }
            if (colWidths[i] <= MIN_COLWIDTH) {
                if (isWarrant) {
                    colWidths[i] = warrColumnWidths[colIndex[i]];
                } else {
                    colWidths[i] = cbbcColumnWidths[colIndex[i]];
                }
            }
        }

        if (isValidConfig) {
            for (int i = 0; i < colCount; i++) {
                dataTable.getColumnModel().moveColumn(dataTable.convertColumnIndexToView(colIndex[i]), i);
            }
            setColumnWidth(colWidths);

        } else {
            setDefaultColWidths();
        }

        //model.fireTableDataChanged();
        //dataTable.revalidate();
        //dataTable.repaint();

		this.invalidate();
        this.repaint();
    }

    public void saveColList() {
        ArrayList<Integer> colList = new ArrayList<Integer>();
        for (int j = 0; j < dataTable.getColumnCount(); j++) {
            int fiqColWidth = 0;
            int modelIndex = dataTable.getColumnModel().getColumn(j).getModelIndex();
            if (fiqColWidths != null && j < fiqColWidths.length) {
                fiqColWidth = fiqColWidths[dataTable.convertColumnIndexToView(modelIndex)];
            }
            colList.add((modelIndex << 24) + (dataTable.getColumnModel().getColumn(j).getWidth() << 12) + fiqColWidth);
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
//            
            // load zoom index
			try {
	            Object temp = ois.readObject();
	            if (temp != null) {
	                zoomIndex = Integer.parseInt((String)temp);
	            }
			}catch (Exception e) {
				zoomIndex = 2;
				System.err.println("The Previous version of settting");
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

    public void setDefaultColWidths() {
        if (isWarrant) {
            setColumnWidth(warrColumnWidths);
        } else {
            setColumnWidth(cbbcColumnWidths);
        }
    }

    public void setColumnWidth(int[] colWidths) {
        if (isWarrant) {
            Util.setColumnWidth(dataTable, colWidths);
        } else {
            Util.setColumnWidth(dataTable, colWidths);
        }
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
        // System.out.println("_________update");
        // dataAccess.updateData(queue);
        // SwingUtilities.invokeLater(new Runnable()
        // {
        // public void run()
        // {
        // model.fireTableDataChanged();
        // }
        // });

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
                                // System.err.println("Update rowInTable =" + rowInTable + " getDataRow =" +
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
        Font tableNameFont = ResManager.getFont("MedTableNameFont_Warr");
        Font tableHeaderFont = ResManager.getFont("MedTableHeaderNameFont_Warr");
        Font tableValueFont = ResManager.getFont("MedTableValueFont");

        Font memoNameFont = ResManager.getFont("MiqMemoScreen.TableNameFont");
        Font memoValueFont = ResManager.getFont("MiqMemoScreen.TableValueFont");
        tableHeadRenderer.setFonts(tableHeaderFont);
        tableBodyRenderer.setFonts(memoNameFont, memoValueFont);
    }

    public void setText() {
        model.setText();
        // this.setColumnWidth();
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
            int[] colWidths = new int[dataTable.getColumnCount()];
            for (int i = 0; i < dataTable.getColumnCount(); i++) {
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
            setColumnWidth(colWidths);
        }
    }
}
