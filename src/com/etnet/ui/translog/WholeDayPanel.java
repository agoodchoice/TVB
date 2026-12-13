package com.etnet.ui.translog;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;

import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.transstruct.TransQueue;
import com.etnet.storage.struct.fieldstruct.transstruct.TransRecord;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.RectBorder;
import com.etnet.ui.componets.ScalePanel;
import com.etnet.ui.miq.ScreenViewType;

/**
 * a part of screen
 * 
 * @author larry
 */
public class WholeDayPanel extends JPanel {
    IQLabel titleLabel = new IQLabel();
    IQLabel blockTradeSignLabel = new IQLabel();
    IQLabel blockTradeTextLabel = new IQLabel();
    IQLabel cornerLabel = new IQLabel();

    JTable wholeDayTable = new IQTable();
    InnerTableRenderer renderer = new InnerTableRenderer();
    WCTableModel tableModel = new WCTableModel();
    IQScrollPane scrollpane = new IQScrollPane();
    Screen screen;
    JPanel topPanel = new JPanel();

    private Font wordsFont = null;
    ImageIcon image = ResManager.getIcon(StaticConst.ICON_INFO);
    boolean isSzCode = false;

    public WholeDayPanel(Screen screen) {
        super();
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    /**
     * Receive data, update the interface
     * 
     * @param struct
     *            data object
     */
    public void refresh(QuoteStruct struct) {
        Map fieldValueMap = struct.getFieldValueMap();
        TransQueue queue = (TransQueue) fieldValueMap.get(ResManager.getFieldID("transQueue_1"));
        isSzCode = false;
        if (struct.getCode() != null && StaticDataController.isSZShareCode(struct.getCode())) {
            isSzCode = true;
        }
        if (queue != null) {
            List<TransRecord> dataList = queue.getFilteredRecords();
            tableModel.setDataList(dataList);
            tableModel.fireTableDataChanged();
        }
    }

    /**
     * Clear internal data
     */
    public void clearData() {
        tableModel.setDataList(null);
        tableModel.fireTableDataChanged();
    }

    /**
     * init panel
     */
    public void createGUI() {
        wholeDayTable.setModel(tableModel);
        wholeDayTable.setDefaultRenderer(Object.class, renderer);
        wholeDayTable.setRowSelectionAllowed(false);
        wholeDayTable.setShowGrid(false);
        wholeDayTable.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader th = wholeDayTable.getTableHeader();
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);
        th.setAlignmentX(SwingConstants.LEFT);
        th.setDefaultRenderer(renderer);
        setTableColumnWidth();

        scrollpane.getViewport().add(wholeDayTable, null);
        scrollpane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        cornerLabel.setOpaque(true);
        scrollpane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, cornerLabel);
        scrollpane.setBorder(BorderFactory.createEmptyBorder());

        int tableRowHeight = 0;
        double size[][] = null;

        if (screen.getScreenViewType() == ScreenViewType.MIQ) {
            tableRowHeight = 17;
            size = new double[][] { { 1, TableLayout.FILL }, { 20D / 310, TableLayout.FILL } };

            /* top title panel */
            {
                final double BW = 255;
                double[][] topSize = { { 5 / BW, TableLayout.FILL, 10 / BW, 80 / BW, 7 }, { TableLayout.FILL } };
                topPanel.setLayout(new TableLayout(topSize));
                topPanel.add(titleLabel, "1,0");
                topPanel.add(blockTradeSignLabel, "2,0");
                topPanel.add(blockTradeTextLabel, "3,0");
                titleLabel.setPreString(" ");
                blockTradeSignLabel.setEndString(" ");
                titleLabel.setHorizontalAlignment(SwingConstants.LEFT);
                blockTradeTextLabel.setIconTextGap(3);
                blockTradeTextLabel.setHorizontalTextPosition(SwingConstants.LEFT);
                blockTradeSignLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            }
        } else {
            tableRowHeight = 19;
            size = new double[][] { { 1, TableLayout.FILL }, { 0.05, TableLayout.FILL } };

            {
                double width = 353;
                double[][] topSize = {
                        { 157 / width, 15 / width, 40 / width, 32 / width, 23 / width, 89 / width, 7 / width },
                        { TableLayout.FILL } };
                topPanel.setLayout(new TableLayout(topSize));
                topPanel.add(titleLabel, "0,0");
                topPanel.add(blockTradeSignLabel, "4,0");
                topPanel.add(blockTradeTextLabel, "5,0");
                titleLabel.setPreString(" ");
                blockTradeSignLabel.setEndString(" ");
                titleLabel.setHorizontalAlignment(SwingConstants.LEFT);
                blockTradeTextLabel.setIconTextGap(3);
                blockTradeTextLabel.setHorizontalTextPosition(SwingConstants.LEFT);
                blockTradeSignLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            }
        }
        blockTradeTextLabel.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                blockTradeTextLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }

            public void mouseExited(MouseEvent e) {
                blockTradeTextLabel.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });
        wholeDayTable.setRowHeight(tableRowHeight);
        this.setLayout(new TableLayout(size));
        this.add(topPanel, "1,0");
        this.add(scrollpane, "1,1");
    }

    private class WCTableModel extends AbstractTableModel {
        final String[] columnNames_CH = new String[6];
        List<TransRecord> dataList;

        public List<TransRecord> getDataList() {
            return dataList;
        }

        public void setDataList(List<TransRecord> dataList) {
            this.dataList = dataList;
        }

        Object[][] data = null;

        public int getColumnCount() {
            return 6;
        }

        public int getRowCount() {
            if (dataList != null && dataList.size() != 0)
                return dataList.size();
            else
                return 20;
        }

        public String getColumnName(int i) {
            return columnNames_CH[i];
        }

        public Object getValueAt(int rowIndex, int columnIndex) {
            if (dataList != null) {
                if (rowIndex >= 0 && rowIndex < dataList.size() && columnIndex >= 0 && columnIndex < 6) {
                    TransRecord record = dataList.get(dataList.size() - rowIndex - 1);
                    if (record != null) {
                        switch (columnIndex) {
                        case 0:
                            if (isSzCode) {
                                blockTradeSignLabel.setVisible(false);
                                blockTradeTextLabel.setVisible(false);
                                return null;
                            } else {
                                blockTradeSignLabel.setVisible(true);
                                blockTradeTextLabel.setVisible(true);
                                if (Util.isBlockTrade(record.getTurnover())) {
                                    return blockTradeSign;
                                } else {
                                    return null;
                                }
                            }
                        case 1:
                            return (record.getTime() + " " + record.getTransType());
                        case 2:
                            return record.getBidAskFlg();
                        case 3:
                            return Util.bigNumVolumeFormat(record.getVolume());
                        case 4:
                            return Util.priceFormatSpe(record.getPrice());
                        case 5:
                            if (screen.getScreenViewType() == ScreenViewType.MIQ) {
                                String formatTurnover = Util.priceFormatSpe(record.getTurnover());
                                return formatTurnover.substring(0, formatTurnover.length() - 4);
                            } else {
                                return Util.priceFormatSpe(record.getTurnover());
                            }
                        }
                    }
                }
                return null;
            } else {
                return null;
            }
        }

        void setText() {
            columnNames_CH[0] = " ";
            columnNames_CH[1] = ResManager.getText("TranslogScreen.Time");
            columnNames_CH[2] = ResManager.getText("TranslogScreen.BAFlag");
            columnNames_CH[3] = ResManager.getText("TranslogScreen.Share");
            columnNames_CH[4] = ResManager.getText("TranslogScreen.TranPrice");
            columnNames_CH[5] = ResManager.getText("TranslogScreen.Turnover");

            this.fireTableRowsUpdated(-1, -1);
            setTableColumnWidth();
        }
    }

    class InnerTableRenderer extends DefaultTableCellRenderer {
        private Color oddBgColor = null;
        private Color evenBgColor = null;
        private Color headerFgColor = null;
        private Color headerBgColor = null;
        private Color normalTextColor = null;
        private Color bidTextColor = null;
        private Color askTextColor = null;
        private Color blockTradeColor;
        private Font font;
        private Font headerFont = null;
        private Font headerEnFont;
        Font timeFont;
        Font typeFont;
        Font volumeFont;
        Font priceFont;
        Font turnoverFont;
        Font blockTradeFont;

        InnerTableRenderer() {
            this.setColor();
        }

        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            if (row == -1) {
                if (column != 2)
                    font = headerFont;
                else
                    font = headerEnFont;
            } else {
                switch (column) {
                case 0:
                    font = blockTradeFont;
                    break;
                case 1:
                    font = timeFont;
                    break;
                case 2:
                    font = typeFont;
                    break;
                case 3:
                    font = volumeFont;
                    break;
                case 4:
                    font = priceFont;
                    break;
                case 5:
                    font = turnoverFont;
                    break;
                }
            }
            if (table instanceof IQTable) {
                IQTable t = (IQTable) table;
                font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
            }
            this.setFont(font);

            if (row < 0) {
                this.setBackground(headerBgColor);
                this.setForeground(headerFgColor);
            } else {
                if ((tableModel.getRowCount() - 1 - row) / 5 % 2 == 0) {
                    this.setBackground(oddBgColor);
                } else {
                    this.setBackground(evenBgColor);
                }
                if (column != 0)
                    this.setForeground(normalTextColor);
                else
                    this.setForeground(blockTradeColor);
            }
            if (column != 0) {
                if (tableModel != null && tableModel.getDataList() != null) {
                    List<TransRecord> datalist = tableModel.getDataList();
                    if (row >= 0 && row < datalist.size()) {
                        TransRecord tr = datalist.get(datalist.size() - row - 1);
                        if (tr != null) {
                            if (tr.getBidAskFlg().equals("A")) {
                                this.setForeground(bidTextColor);
                            } else if (tr.getBidAskFlg().equals("B")) {
                                this.setForeground(askTextColor);
                            }
                        }
                    }
                }
            }

            if (column == 1) {
                setHorizontalAlignment(SwingConstants.LEFT);
            } else if (column == 2) {
                setHorizontalAlignment(SwingConstants.CENTER);
            } else if (column == 5) {
                setHorizontalAlignment(SwingConstants.RIGHT);
            } else {
                setHorizontalAlignment(SwingConstants.RIGHT);
            }

            setOpaque(true);
            setValue(value);

            return this;
        }

        void setColor() {
            oddBgColor = ResManager.getColor("Row_BG1");
            evenBgColor = ResManager.getColor("Row_BG2");
            headerFgColor = ResManager.getColor("Text");
            headerBgColor = ResManager.getColor("Background_colour");
            normalTextColor = ResManager.getColor("BidAskForceBar_TextColor");
            bidTextColor = ResManager.getColor("Bid_Text");
            askTextColor = ResManager.getColor("Ask_Text");
            blockTradeColor = ResManager.getColor("TransactionSummary.blockTradeSign");
        }

        void setFont() {
            headerFont = ResManager.getFont("TranslogScreen.WholeDayTableTitle");
            headerEnFont = ResManager.getFont("TranslogScreen.WholeDayTableTitleEn");
            switch (screen.getScreenViewType()) {
            case MIQ: {
                timeFont = ResManager.getFont("MiqTranSummaryScreen.WholeDayTime");
                typeFont = ResManager.getFont("MiqTranSummaryScreen.WholeDayType");
                volumeFont = ResManager.getFont("MiqTranSummaryScreen.WholeDayVolume");
                priceFont = ResManager.getFont("MiqTranSummaryScreen.WholeDayPrice");
                turnoverFont = ResManager.getFont("MiqTranSummaryScreen.WholeDayTurnover");
                blockTradeFont = ResManager.getFont("MiqTranSummaryScreen.BlockTradeFont");
                break;
            }
            default: {
                timeFont = ResManager.getFont("TranslogScreen.WholeDayTime");
                typeFont = ResManager.getFont("TranslogScreen.WholeDayType");
                volumeFont = ResManager.getFont("TranslogScreen.WholeDayVolume");
                priceFont = ResManager.getFont("TranslogScreen.WholeDayPrice");
                turnoverFont = ResManager.getFont("TranslogScreen.WholeDayTurnover");
                blockTradeFont = ResManager.getFont("TranslogScreen.BlockTradeFont");
                break;
            }
            }
        }
    }

    // test method
    public static void main(String[] args) {
        JFrame f = new JFrame();
        Container c = f.getContentPane();
        double size[][] = { { TableLayout.FILL }, { TableLayout.FILL } };
        c.setLayout(new TableLayout(size));
        JPanel j1 = new ScalePanel();
        c.add(j1, "0,0");

        j1.setLayout(new TableLayout(size));
        j1.add(new WholeDayPanel(null), "0,0");

        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setSize(new Dimension(380 + 8, 416 + 35));
        f.setVisible(true);
    }

    /**
     * collect fieldid of interfaces, put it into fieldSet, this method will be called by screen
     * 
     * @param fieldSet
     */
    public void addField(Set<String> fieldSet) {
        if (fieldSet != null) {
            fieldSet.add(ResManager.getFieldID("transQueue_1"));
        }
    }

    public void setColor() {
        Color color1 = ResManager.getColor("Background_colour");
        Color color2 = ResManager.getColor("Whole_Table_Header");
        Color textColor = ResManager.getColor("Text");
        Color blockTradeColor = ResManager.getColor("TransactionSummary.blockTradeSign");

        blockTradeSignLabel.setForeground(blockTradeColor);
        blockTradeTextLabel.setForeground(textColor);
        scrollpane.getViewport().setBackground(color1);
        cornerLabel.setBackground(color1);
        titleLabel.setForeground(textColor);
        topPanel.setBackground(color2);

        renderer.setColor();
        image = ResManager.getIcon(StaticConst.ICON_INFO);
        blockTradeTextLabel.setIcon(image);
        Color speColor = ResManager.getColor("Tran_Table_Border");
        this.setBorder(new RectBorder(speColor, 1, true, false, false, false));
    }

    public void setFont() {
        Font blockTradeFont = null;
        switch (screen.getScreenViewType()) {
        case MIQ: {
            wordsFont = ResManager.getFont("MiqTranSummaryScreen.WholeDayTitle");
            blockTradeFont = ResManager.getFont("MiqTranSummaryScreen.BlockTradeFont");
            break;
        }
        default: {
            wordsFont = ResManager.getFont("TranslogScreen.TapTitle");
            blockTradeFont = ResManager.getFont("TranslogScreen.BlockTradeFont");
            break;
        }
        }

        blockTradeSignLabel.setBaseFont(blockTradeFont);
        blockTradeTextLabel.setBaseFont(wordsFont);
        titleLabel.setBaseFont(wordsFont);
        renderer.setFont();
    }

    String blockTradeSign;

    public void setText() {
        titleLabel.setText(ResManager.getText("TranslogScreen.SingleTranRecord"));
        blockTradeSign = ResManager.getText("TranslogScreen.BlockTradeSign");
        blockTradeSignLabel.setText(blockTradeSign);
        blockTradeTextLabel.setText(ResManager.getText("TranslogScreen.BlockTrade1"));
        blockTradeTextLabel.setToolTipText(ResManager.getText("TranslogScreen.BlockTradeTooltip"));
        tableModel.setText();
    }

    private void setTableColumnWidth() {
        switch (screen.getScreenViewType()) {
        case MIQ: {
            TableColumnModel colModel = wholeDayTable.getColumnModel();
            colModel.getColumn(0).setMinWidth(5);
            Util.setColumnWidth(wholeDayTable, new int[] { 9, 71, 22, 50 + 10, 65, 86 });
            break;
        }

        default: {
            Util.setColumnWidth(wholeDayTable, new int[] { 10, 77, 25, 75, 75, 140 });
            break;
        }
        }
    }
}
