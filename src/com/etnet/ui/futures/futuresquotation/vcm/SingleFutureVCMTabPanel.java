package com.etnet.ui.futures.futuresquotation.vcm;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.storage.struct.fieldstruct.VcmTriggePeriodStruct;
import com.etnet.storage.struct.fieldstruct.VcmTriggeStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.futures.futuresquotation.FuturesQuotationScreen;
import com.etnet.ui.futures.futuresquotation.bean.QuotationInfo;
import com.etnet.ui.translog.Util;

public class SingleFutureVCMTabPanel extends TabPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    protected JPanel headerPanel;
    protected IQLabel headerTitleLabel;
    public IQTable table;
    protected Font valueFont;
    protected Font wordFont;
    private Color titleBackground;
    private Color purpleColor;
    private Color evenRowBgColor;
    private Color oddRowBgColor;
    protected IQLabel nullLabel;
    protected JPanel nullPanel;
    private List<DataInfo> dataInfoList = new ArrayList<DataInfo>();
    private int decimalPoint = 0;
    private Color rowFgColor;
    private Boolean currHaveVCM;
    boolean isHaveVCM = false;
    private IQScrollPane scrollPanel;
    private JLabel scrollBarRightCorner;
    private  VCMTableModel tableModel = new VCMTableModel();

    public SingleFutureVCMTabPanel(Screen screen) {
        super(screen);
        initComponents();
        createGUI0();
    }

    private void initComponents() {
        headerPanel = new JPanel();
        headerTitleLabel = new IQLabel();
        headerTitleLabel.setHorizontalTextPosition(IQLabel.LEFT);
        initTable();
        nullPanel = new JPanel();
        nullLabel = new IQLabel();
    }

    protected void createGUI0() {

        headerPanel.setLayout(new TableLayout(new double[][] { { 3, TableLayout.FILL }, { TableLayout.FILL } }));
        headerPanel.add(headerTitleLabel, "1,0");

        nullPanel.setLayout(new TableLayout(new double[][] { { 5, TableLayout.FILL }, {TableLayout.FILL } }));
        nullPanel.add(nullLabel, "1,0");
        nullLabel.setHorizontalAlignment(SwingConstants.CENTER);
        nullLabel.setVerticalAlignment(SwingConstants.CENTER);

        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { 0.1, TableLayout.FILL } }));

        this.add(headerPanel, "0,0");

        doLayoutVCM(false);
    }

    private void initTable() {
        table = new IQTable();
        table.setModel(this.tableModel);
        table.setBaseRowHeight(20);
        table.setDefaultRenderer(Object.class, new VCMTableRenderer());
        table.setRowSelectionAllowed(false);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.getTableHeader().setResizingAllowed(false);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setDefaultRenderer(new VCMTableRenderer());
        scrollPanel = new IQScrollPane();
        scrollPanel.setRowHeader(null);
        scrollPanel.getViewport().add(table);
        scrollPanel.setBorder(BorderFactory.createEmptyBorder());
        scrollBarRightCorner = new JLabel();
        scrollBarRightCorner.setOpaque(true);
        this.scrollPanel.setCorner(IQScrollPane.UPPER_RIGHT_CORNER, scrollBarRightCorner);
        scrollPanel.setHorizontalScrollBarPolicy(IQScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPanel.setVerticalScrollBarPolicy(IQScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        setTableColumnWidth();
    }

    @Override
    public void clearData() {
        isHaveVCM = false;
        doLayoutVCM(false);
    }

    public void active() {
        if (!isActive()) {
            setActive(true);
        }
    }

    public void inactive() {
        if (isActive()) {
            setActive(false);
        }
    }

    public void doLayoutVCM(boolean isHaveVCM) {
        if (this.currHaveVCM != null && this.currHaveVCM == isHaveVCM) {
            return;
        }
        this.currHaveVCM = isHaveVCM;
        if (isHaveVCM) {
            this.remove(this.nullPanel);
            this.add(scrollPanel, "0,1");
        } else {
            this.remove(this.scrollPanel);
            this.add(this.nullPanel, "0,1");
        }
        this.revalidate();
        this.repaint();
    }

    class DataInfo {
        public DataInfo(VcmTriggePeriodStruct struct, String month) {
            super();
            this.struct = struct;
            this.month = month;
        }

        private VcmTriggePeriodStruct struct;
        private String month;
    }

    public List<String> getMonthList(boolean isTPlus1) {
        if (screen instanceof FuturesQuotationScreen) {
            FuturesQuotationScreen futuresQuotationScreen = (FuturesQuotationScreen) super.screen;
            return isTPlus1 ? futuresQuotationScreen.getAHFTDataAccess().getMonthCodeList() : futuresQuotationScreen
                    .getDataAccess().getMonthCodeList();
        }
        return new ArrayList<String>();
    }

    public QuotationInfo getData(boolean isTPlus1, int index) {
        if (screen instanceof FuturesQuotationScreen) {
            FuturesQuotationScreen futuresQuotationScreen = (FuturesQuotationScreen) super.screen;
            return isTPlus1 ? futuresQuotationScreen.getAHFTDataAccess().getData(index) : futuresQuotationScreen
                    .getDataAccess().getData(index);
        }
        return null;
    }

    public synchronized void handleVCMData(boolean isTPlus1, int dcimalPoint) {//[HSI.201604, HSI.201605, HSI.201606, HSI.201609]
        List<String> monthList = getMonthList(isTPlus1);
        this.dataInfoList.clear();
       	this.decimalPoint = dcimalPoint;
        
        for (int i = 0; i < monthList.size(); i++) {
            QuotationInfo info = this.getData(isTPlus1, i);
            if (info != null) {
                String VCMFlag = (String) info.getValue(ResManager.getFieldID("S_VCMIndicator"));
                if ("1".equals(VCMFlag)) {
                    isHaveVCM = true;
                }
                String month = Util.getMonthAbb(monthList.get(i).split("\\.")[1]);
                VcmTriggeStruct struct = (VcmTriggeStruct) info.getValue(ResManager.getFieldID("D_VcmTrigger"));
                if (struct != null) {
                    List<VcmTriggePeriodStruct> list = struct.getRecords();
                    for (int j = 0; j < list.size(); j++) {
                        this.dataInfoList.add(new DataInfo(list.get(j), month));
                    }
                }
            }
        }
        this.doLayoutVCM(isHaveVCM);
        ((AbstractTableModel) table.getModel()).fireTableDataChanged();
    }

    private class VCMTableModel extends AbstractTableModel {

        private static final long serialVersionUID = 1L;

		public VCMTableModel() {
        }

        public int getColumnCount() {
            return 6;
        }

        public int getRowCount() {
            if (dataInfoList.size() == 0) {
                return 1;
            }
            return dataInfoList.size();
        }

        @Override
        public String getColumnName(int column) {
            switch (column) {
            case 0:
                return " " + ResManager.getText("SingleQuoteScreen.FutureVCMTimePerion");
            case 1:
                return ResManager.getText("SingleQuoteScreen.FutureVCMMonth");
            case 2:
                return ResManager.getText("SingleQuoteScreen.VCMReferingPrice");
            case 3:
                return ResManager.getText("SingleQuoteScreen.VCMPriceUpper");
            case 4:
                return ResManager.getText("SingleQuoteScreen.VCMPriceLower");
            }
            return null;
        }

        public Object getValueAt(int rowIndex, int columnIndex) {
            synchronized (SingleFutureVCMTabPanel.this) {
                if (dataInfoList.size() > 0) {
                    DataInfo dataInfo = null;
                    if (rowIndex < dataInfoList.size()) {
                        dataInfo = dataInfoList.get(rowIndex);
                    }
                    if (dataInfo == null) {
                        return null;
                    }

                    switch (columnIndex) {
                    case 0:
                        return " " + dataInfo.struct.getStartTime() + " - " + dataInfo.struct.getEndTime();
                    case 1:
                        return dataInfo.month;
                    case 2:
                        return formatByDecimalPoint(dataInfo.struct.getRefPrice());
                    case 3:
                        return formatByDecimalPoint(dataInfo.struct.getUpperPrice());
                    case 4:
                        return formatByDecimalPoint(dataInfo.struct.getLowPrice());
                    }
                }
            }
            return null;
        }

        private String formatByDecimalPoint(String price) {
            String retVal = price;

            if (com.etnet.ui.formatter.Util.isDouble(price)) {
            	Double dValue  = Double.parseDouble(price);
            	retVal = Util.highAccuracyFormat(dValue, decimalPoint);
            }
            
            return retVal;
        }
    }

    private class VCMTableRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            if (table instanceof IQTable) {
                IQTable iqTable = (IQTable) table;
                double ratio = iqTable.getRatio();
                if (row == -1) {
                    Font newNameFont = new Font(wordFont.getName(), wordFont.getStyle(),
                            (int) (wordFont.getSize() * ratio));
                    this.setFont(newNameFont);
                } else if (row >= 0) {
                    Font newValueFont = new Font(valueFont.getName(), valueFont.getStyle(),
                            (int) (valueFont.getSize() * ratio));
                    this.setFont(newValueFont);
                }
                this.setForeground(rowFgColor);
                setValue(value);
                // if (row == 0 || row == table.getRowCount() - 1) {
                if (column == 0) {
                    this.setHorizontalAlignment(IQLabel.CENTER);
                } else {
                    this.setHorizontalAlignment(IQLabel.RIGHT);
                }
                if (row == -1) {
                    this.setBackground(purpleColor);
                } else {
                    if (row % 2 == 1) {
                        this.setBackground(evenRowBgColor);
                    } else {
                        this.setBackground(oddRowBgColor);
                    }
                }
                return this;
            }
            return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        }
    }

    protected void setTableColumnWidth() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                Util.setColumnWidth(table, new int[] { 80, 51, 50, 50, 50, 150 });
            }
        });
    }

    @Override
    public void setFont() {
        wordFont = ResManager.getFont("FuturesScreen.wordFont");
        valueFont = ResManager.getFont("FuturesScreen.numberFont");
        this.headerTitleLabel.setBaseFont(wordFont);
        this.nullLabel.setBaseFont(wordFont);
    }

    @Override
    public void setText() {
        this.headerTitleLabel.setText(ResManager.getText("SingleQuoteScreen.VCMTitleText"));
        this.headerTitleLabel.setToolTipText(ResManager.getText("FutureVCMTitleToolTips"));
        this.nullLabel.setText(ResManager.getText("SingleQuoteScreen.FutureNotVCM"));
        this.tableModel.fireTableRowsUpdated(-1, -1);
        setTableColumnWidth();
    }

    @Override
    public void setColor() {
        rowFgColor = ResManager.getColor("FuturesScreen.BidAskForceBar_TextColor");
        this.setBackground(ResManager.getColor("BackgroundColour"));
        titleBackground = ResManager.getColor("TitleBarBGColor");
        this.headerPanel.setBackground(titleBackground);
        this.nullPanel.setBackground(ResManager.getColor("BackgroundColour"));
        purpleColor = ResManager.getColor("FururesScreen.Header_BG");
        headerTitleLabel.setForeground(Color.white);
        this.headerTitleLabel.setIcon(ResManager.getIcon("FutureIconTip"));
        this.table.setBackground(ResManager.getColor("BackgroundColour"));
        this.scrollPanel.getViewport().setBackground(ResManager.getColor("BackgroundColour"));
        this.scrollBarRightCorner.setBackground(purpleColor);
        this.nullLabel.setForeground(rowFgColor);

        oddRowBgColor = ResManager.getColor("RowBGColor_1");
        evenRowBgColor = ResManager.getColor("RowBGColor_2");

    }

}
