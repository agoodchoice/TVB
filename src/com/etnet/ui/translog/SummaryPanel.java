package com.etnet.ui.translog;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.IQClient;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.transstruct.TransQueue;
import com.etnet.storage.struct.fieldstruct.transstruct.TransSummary;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.RectBorder;
import com.etnet.ui.componets.ScalePanel;

/**
 * this panel display a table,which summarized data by the price
 * 
 * @author larry
 */
public class SummaryPanel extends JPanel {

    Screen screen;

    IQLabel row1lab1 = new IQLabel();
    IQLabel row1lab2 = new IQLabel();
    IQLabel row1lab3 = new IQLabel();
    IQLabel row1lab4 = new IQLabel();

    IQLabel row2lab1 = new IQLabel();
    IQLabel row2lab2 = new IQLabel();
    IQLabel row2lab3 = new IQLabel();
    IQLabel row2lab4 = new IQLabel();
    IQLabel row2lab5 = new IQLabel();
    IQLabel row2lab6 = new IQLabel();
    IQLabel row2lab7 = new IQLabel();
    IQLabel row2lab8 = new IQLabel();
    IQLabel row2lab9 = new IQLabel();
    IQLabel row2lab10 = new IQLabel();

    IQLabel row4lab1 = new IQLabel();
    IQLabel totalNumlab = new IQLabel();
    IQLabel totalRatiolab = new IQLabel();
    IQLabel autoMatchNumlab = new IQLabel();
    IQLabel autoMatchRatiolab = new IQLabel();
    IQLabel autoMatchRatioInalllab = new IQLabel();
    IQLabel manualNumlab = new IQLabel();
    IQLabel manualRatiolab = new IQLabel();
    IQLabel manualRatioInalllab = new IQLabel();
    IQLabel row4lab10 = new IQLabel();

    IQLabel row5lab1 = new IQLabel();
    IQLabel totalVWAPlab = new IQLabel();
    IQLabel autoMatchVWAPlab = new IQLabel();
    IQLabel manulMatchVWAPlab = new IQLabel();

    SummaryTablePanel summaryTablePanel = new SummaryTablePanel();

    private String currency = "";

    public SummaryTablePanel getSummaryTablePanel() {
        return summaryTablePanel;
    }

    public void setSummaryTablePanel(SummaryTablePanel summaryTablePanel) {
        this.summaryTablePanel = summaryTablePanel;
    }

    public SummaryPanel(Screen screen) {
        super();
        this.screen = screen;
        this.createGUI();
    }

    /**
     * init panel
     */
    public void createGUI() {
        double[][] size = { { 0.117, 0.126, 0.102, 0.125, 0.102, 0.102, 0.125, 0.102, 0.102, 16 },
                { 0.048, 0.048, 0.808, 0.048, 0.048 } };
        this.setLayout(new TableLayout(size));

        initText();

        row1lab1.setHorizontalAlignment(SwingConstants.CENTER);
        row1lab2.setHorizontalAlignment(SwingConstants.CENTER);
        row1lab3.setHorizontalAlignment(SwingConstants.CENTER);
        row1lab4.setHorizontalAlignment(SwingConstants.CENTER);

        row2lab1.setHorizontalAlignment(SwingConstants.RIGHT);
        row2lab2.setHorizontalAlignment(SwingConstants.RIGHT);
        row2lab3.setHorizontalAlignment(SwingConstants.RIGHT);
        row2lab4.setHorizontalAlignment(SwingConstants.RIGHT);
        row2lab5.setHorizontalAlignment(SwingConstants.RIGHT);
        row2lab6.setHorizontalAlignment(SwingConstants.RIGHT);
        row2lab7.setHorizontalAlignment(SwingConstants.RIGHT);
        row2lab8.setHorizontalAlignment(SwingConstants.RIGHT);
        row2lab9.setHorizontalAlignment(SwingConstants.RIGHT);

        this.add(row1lab1, "0,0");
        this.add(row1lab2, "1,0,2,0");
        this.add(row1lab3, "3,0,5,0");
        this.add(row1lab4, "6,0,9,0");

        this.add(row2lab1, "0,1");
        this.add(row2lab2, "1,1");
        this.add(row2lab3, "2,1");
        this.add(row2lab4, "3,1");
        this.add(row2lab5, "4,1");
        this.add(row2lab6, "5,1");
        this.add(row2lab7, "6,1");
        this.add(row2lab8, "7,1");
        this.add(row2lab9, "8,1");
        this.add(row2lab10, "9,1");

        row4lab1.setHorizontalAlignment(SwingConstants.RIGHT);
        totalNumlab.setHorizontalAlignment(SwingConstants.RIGHT);
        totalRatiolab.setHorizontalAlignment(SwingConstants.RIGHT);
        autoMatchNumlab.setHorizontalAlignment(SwingConstants.RIGHT);
        autoMatchRatiolab.setHorizontalAlignment(SwingConstants.RIGHT);
        autoMatchRatioInalllab.setHorizontalAlignment(SwingConstants.RIGHT);
        manualNumlab.setHorizontalAlignment(SwingConstants.RIGHT);
        manualRatiolab.setHorizontalAlignment(SwingConstants.RIGHT);
        manualRatioInalllab.setHorizontalAlignment(SwingConstants.RIGHT);

        row5lab1.setHorizontalAlignment(SwingConstants.RIGHT);
        totalVWAPlab.setHorizontalAlignment(SwingConstants.CENTER);
        autoMatchVWAPlab.setHorizontalAlignment(SwingConstants.CENTER);
        manulMatchVWAPlab.setHorizontalAlignment(SwingConstants.CENTER);

        this.add(row4lab1, "0,3");
        this.add(totalNumlab, "1,3");
        this.add(totalRatiolab, "2,3");
        this.add(autoMatchNumlab, "3,3");
        this.add(autoMatchRatiolab, "4,3");
        this.add(autoMatchRatioInalllab, "5,3");
        this.add(manualNumlab, "6,3");
        this.add(manualRatiolab, "7,3");
        this.add(manualRatioInalllab, "8,3");
        this.add(row4lab10, "9,3");

        this.add(row5lab1, "0,4");
        this.add(totalVWAPlab, "1,4,2,4");
        this.add(autoMatchVWAPlab, "3,4,5,4");
        this.add(manulMatchVWAPlab, "6,4,9,4");

        this.add(summaryTablePanel, "0,2,9,2");

        summaryTablePanel.setViewId(screen.getFunctionViewID());
    }

    private void initText() {
    }

    private void refresh(String currency) {
        row2lab1.setText(currency);
        row2lab1.revalidate();
        row2lab1.repaint();
    }

    private void refresh(TransQueue queue) {
        if (queue != null) {
            List<TransSummary> list = queue.getFilteredSummarys();
            this.getSummaryTablePanel().getSummaryModel().setDataList(list);
            this.getSummaryTablePanel().getSummaryModel().fireTableDataChanged();

            if (queue.getAllRecords().size() != 0) {
                TransSummary totalSummary = queue.getFilteredTotalSummary();

                Long totalNum = totalSummary.getAllVolume();
                Integer totalVWAP = queue.getFilteredVWAP();
                Double totalRatio = totalSummary.getRatioInAll();

                totalNumlab.setText(Util.bigNumVolumeFormat(totalNum));
                totalRatiolab.setText(Util.percentFormatSpe(totalRatio) + " ");
                totalVWAPlab.setText(Util.priceFormatSpe(totalVWAP));

                if (screen instanceof TranslogScreen) {
                    Long autoMatchNum = totalSummary.getAutoMatchVolume();
                    Long manualNum = totalSummary.getManualMatchVolume();
                    Double autoMatchRatio = totalSummary.getAutoMatchRadio();
                    Double manualRatio = totalSummary.getManualMatchRatio();
                    if (autoMatchNum == null)
                        autoMatchRatio = null;
                    else if (autoMatchNum == 0)
                        autoMatchRatio = 0d;

                    if (manualNum == null)
                        manualRatio = null;
                    else if (manualNum == 0)
                        manualRatio = 0d;

                    Double autoMatchRatioInall = totalSummary.getAutoMatchRatioInAll();
                    Double manualRatioInall = totalSummary.getManualMatchRatioInAll();

                    Integer autoMatchVWAP = queue.getAutoFilteredVWAP();
                    Integer manulMatchVWAP = queue.getManualFilteredVWAP();

                    autoMatchNumlab.setText(Util.bigNumVolumeFormat(Util.tolong(autoMatchNum)));
                    autoMatchRatiolab.setText(Util.percentFormatSpe(Util.todouble(autoMatchRatio)));
                    autoMatchRatioInalllab.setText(Util.percentFormatSpe(Util.todouble(autoMatchRatioInall)) + " ");
                    manualNumlab.setText(Util.bigNumVolumeFormat(Util.tolong(manualNum)));
                    manualRatiolab.setText(Util.percentFormatSpe(Util.todouble(manualRatio)));
                    manualRatioInalllab.setText(Util.percentFormatSpe(Util.todouble(manualRatioInall)) + " ");

                    autoMatchVWAPlab.setText(Util.priceFormatSpe(autoMatchVWAP));
                    manulMatchVWAPlab.setText(Util.priceFormatSpe(manulMatchVWAP));
                }
            } else {
                totalNumlab.setText(null);
                totalRatiolab.setText(null);
                autoMatchNumlab.setText(null);
                autoMatchRatiolab.setText(null);
                autoMatchRatioInalllab.setText(null);
                manualNumlab.setText(null);
                manualRatiolab.setText(null);
                manualRatioInalllab.setText(null);

                totalVWAPlab.setText(null);
                autoMatchVWAPlab.setText(null);
                manulMatchVWAPlab.setText(null);
            }
        }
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
        String currencyType_temp = (String) fieldValueMap.get(ResManager.getFieldID("currency"));
        if (currencyType_temp != null) {
            if (currencyType_temp.length() >= 3) {
                String currencyType = " " + currencyType_temp.substring(0, 3) + " ";
                this.refresh(currencyType);
            }
        }

        if (queue != null) {
            refresh(queue);
        }
    }

    /**
     * Clear internal data
     */
    public void clearData() {
        refresh(new TransQueue());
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
        j1.add(new SummaryPanel(null), "0,0");

        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setSize(new Dimension(576 + 8, 415 + 35));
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
        Color speColor = ResManager.getColor("Tran_Table_Border");
        // Color titleColor = ResManager.getColor("Tran_Table__Header");
        Color fgColor = ResManager.getColor("Text");
        Color bgColor = ResManager.getColor("Tran_Table__Header");

        this.setBackground(bgColor);

        row1lab1.setBorder(new RectBorder(speColor, 1, false, true, false, true));
        row1lab2.setBorder(new RectBorder(speColor, 1, false, true, false, true));
        if (screen instanceof TranslogScreen) {
            row1lab3.setBorder(new RectBorder(speColor, 1, false, true, false, true));
            row1lab4.setBorder(new RectBorder(speColor, 1, false, true, false, true));
            row2lab6.setBorder(new RectBorder(speColor, 1, false, true, false, false));

            autoMatchRatioInalllab.setBorder(new RectBorder(speColor, 1, false, true, false, false));
            autoMatchVWAPlab.setBorder(new RectBorder(speColor, 1, false, true, true, false));
            manulMatchVWAPlab.setBorder(new RectBorder(speColor, 1, false, true, true, false));
        }

        row2lab1.setBorder(new RectBorder(speColor, 1, false, true, false, false));
        row2lab3.setBorder(new RectBorder(speColor, 1, false, true, false, false));
        row2lab10.setBorder(new RectBorder(speColor, 1, false, true, false, false));

        row4lab1.setBorder(new RectBorder(speColor, 1, false, true, false, false));
        totalRatiolab.setBorder(new RectBorder(speColor, 1, false, true, false, false));
        row4lab10.setBorder(new RectBorder(speColor, 1, false, true, false, false));

        row5lab1.setBorder(new RectBorder(speColor, 1, false, true, true, false));
        totalVWAPlab.setBorder(new RectBorder(speColor, 1, false, true, true, false));

        summaryTablePanel.setColor();

        row1lab1.setForeground(fgColor);
        row1lab2.setForeground(fgColor);
        row1lab3.setForeground(fgColor);
        row1lab4.setForeground(fgColor);

        row2lab1.setForeground(fgColor);
        row2lab2.setForeground(fgColor);
        row2lab3.setForeground(fgColor);
        row2lab4.setForeground(fgColor);
        row2lab5.setForeground(fgColor);
        row2lab6.setForeground(fgColor);
        row2lab7.setForeground(fgColor);
        row2lab8.setForeground(fgColor);
        row2lab9.setForeground(fgColor);

        row4lab1.setForeground(fgColor);
        row5lab1.setForeground(fgColor);

        totalNumlab.setForeground(fgColor);
        totalRatiolab.setForeground(fgColor);
        autoMatchNumlab.setForeground(fgColor);
        autoMatchRatiolab.setForeground(fgColor);
        autoMatchRatioInalllab.setForeground(fgColor);
        manualNumlab.setForeground(fgColor);
        manualRatiolab.setForeground(fgColor);
        manualRatioInalllab.setForeground(fgColor);
        row4lab10.setForeground(fgColor);

        row5lab1.setForeground(fgColor);
        totalVWAPlab.setForeground(fgColor);
        autoMatchVWAPlab.setForeground(fgColor);
        manulMatchVWAPlab.setForeground(fgColor);
    }

    public void setFont() {
        Font baseFont = ResManager.getFont("TranslogScreen.SummaryText");
        Font dialogFont = ResManager.getFont("TranslogScreen.SummaryNumber");
        Font enFont = ResManager.getFont("TranslogScreen.SummaryEn");

        row4lab1.setBaseFont(baseFont);
        totalNumlab.setBaseFont(dialogFont);
        totalRatiolab.setBaseFont(dialogFont);
        autoMatchNumlab.setBaseFont(dialogFont);
        autoMatchRatiolab.setBaseFont(dialogFont);
        autoMatchRatioInalllab.setBaseFont(dialogFont);
        manualNumlab.setBaseFont(dialogFont);
        manualRatiolab.setBaseFont(dialogFont);
        manualRatioInalllab.setBaseFont(dialogFont);

        row1lab1.setBaseFont(baseFont);
        row1lab2.setBaseFont(baseFont);
        row1lab3.setBaseFont(baseFont);
        row1lab4.setBaseFont(baseFont);

        row2lab1.setBaseFont(enFont);
        row2lab2.setBaseFont(baseFont);
        row2lab3.setBaseFont(baseFont);
        row2lab4.setBaseFont(baseFont);
        row2lab5.setBaseFont(baseFont);
        row2lab6.setBaseFont(baseFont);
        row2lab7.setBaseFont(baseFont);
        row2lab8.setBaseFont(baseFont);
        row2lab9.setBaseFont(baseFont);

        row5lab1.setBaseFont(enFont);
        totalVWAPlab.setBaseFont(dialogFont);
        autoMatchVWAPlab.setBaseFont(dialogFont);
        manulMatchVWAPlab.setBaseFont(dialogFont);

        summaryTablePanel.setFont();
    }

    public void setText() {
        row1lab1.setText(ResManager.getText("TranslogScreen.TranPrice_2"));
        row1lab2.setText(ResManager.getText("TranslogScreen.All"));
        if (screen instanceof TranslogScreen) {
            row1lab3.setText(ResManager.getText("TranslogScreen.AutoMatchTitle"));
            row1lab4.setText(ResManager.getText("TranslogScreen.NonAutoMatch"));

            row2lab4.setText(ResManager.getText("TranslogScreen.TranShare") + " ");
            row2lab5.setText(ResManager.getText("TranslogScreen.Percent") + " ");
            row2lab6.setText(ResManager.getText("TranslogScreen.PercentOfAll") + " ");
            row2lab7.setText(ResManager.getText("TranslogScreen.TranShare") + " ");
            row2lab8.setText(ResManager.getText("TranslogScreen.Percent") + " ");
            row2lab9.setText(ResManager.getText("TranslogScreen.PercentOfAll") + " ");
        }

        row2lab1.setText(currency);
        row2lab2.setText(ResManager.getText("TranslogScreen.TranShare") + " ");
        row2lab3.setText(ResManager.getText("TranslogScreen.Percent") + " ");

        row4lab1.setText(ResManager.getText("TranslogScreen.Total") + " ");
        row5lab1.setText(ResManager.getText("TranslogScreen.AvgPrice") + " ");
    }
}

class SummaryTablePanel extends JPanel {
    IQTable jtWholeDay = new IQTable();
    SummaryTableRenderer renderer = new SummaryTableRenderer();
    JScrollPane scrollPane = new IQScrollPane();

    private SummaryTableModel summaryModel = new SummaryTableModel();

    public SummaryTableModel getSummaryModel() {
        return summaryModel;
    }

    public void setSummaryModel(SummaryTableModel summaryModel) {
        this.summaryModel = summaryModel;
    }

    public SummaryTablePanel() {
        super();
        this.createGUI();
    }

    /**
     * init panel
     */
    public void createGUI() {
        double[][] size = { { TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        jtWholeDay.setModel(summaryModel);

        summaryModel.setTable(jtWholeDay);
        summaryModel.setScrollPanel(scrollPane);

        jtWholeDay.setShowGrid(true);
        jtWholeDay.setRowHeight(20);
        jtWholeDay.setRowSelectionAllowed(false);
        jtWholeDay.setAutoCreateColumnsFromModel(false);
        jtWholeDay.setDefaultRenderer(String.class, renderer);
        jtWholeDay.setIntercellSpacing(new Dimension(0, 0));
        Util.setColumnWidth(jtWholeDay, new int[] { 117, 127, 102, 125, 102, 101, 125, 102, 101 });
        jtWholeDay.setTableHeader(null);

        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getViewport().add(jtWholeDay, null);

        this.add(scrollPane, "0,0");
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("ValueBgColor");
        Color speColor = ResManager.getColor("Tran_Table_Border");

        scrollPane.getViewport().setBackground(bgColor);
        jtWholeDay.setGridColor(bgColor);
        renderer.setColor();

        scrollPane.setBorder(new RectBorder(speColor, 1, false, true, false, false));
    }

    public void setFont() {
        renderer.setFont();
    }

    public void setViewId(Integer viewId) {
        summaryModel.setViewId(viewId);
        renderer.setViewId(viewId);
    }
}

class SummaryTableRenderer extends DefaultTableCellRenderer {
    Font defaultFont = null;
    Color bgColor = null;
    Color fgColor = null;
    Color speColor = null;
    private Integer funviewId = IQClient.TRANSACTION_ID;

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        Font font = defaultFont;
        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(defaultFont.getName(), defaultFont.getStyle(), (int) (defaultFont.getSize() * t.getRatio()));
        }
        this.setFont(font);
        if (column == 1 || column == 3 || (column == 6 && funviewId.intValue() == IQClient.TRANSACTION_ID)) {
            setBorder(new RectBorder(speColor, 1, true, false, false, false));
        } else
            setBorder(new RectBorder(speColor, 1, false, false, false, false));
        setBackground(bgColor);
        setForeground(fgColor);
        setOpaque(true);
        setValue(value);
        this.setHorizontalAlignment(SwingConstants.RIGHT);
        return this;
    }

    public void setColor() {
        bgColor = ResManager.getColor("Background_colour");
        fgColor = ResManager.getColor("Text");
        speColor = ResManager.getColor("Tran_Table_Border");
    }

    public void setFont() {
        defaultFont = ResManager.getFont("TranslogScreen.SummaryNumber");
    }

    public void setViewId(Integer viewId) {
        this.funviewId = viewId;
    }
}

class SummaryTableModel extends AbstractTableModel {

    List<TransSummary> dataList;

    JTable table = null;
    JScrollPane scrollPanel = null;
    private Integer viewId = IQClient.TRANSACTION_ID;

    public SummaryTableModel() {
    }

    public SummaryTableModel(Integer viewId) {
        this.viewId = viewId;
    }

    public void setScrollPanel(JScrollPane scrollPanel) {
        this.scrollPanel = scrollPanel;
    }

    public void setTable(JTable table) {
        this.table = table;
    }

    public List<TransSummary> getDataList() {
        return dataList;
    }

    public void setDataList(List<TransSummary> dataList) {
        this.dataList = dataList;
    }

    public int getColumnCount() {
        return 9;
    }

    public int getRowCount() {
        if ((table != null) && (scrollPanel != null)) {
            int totalHeight = scrollPanel.getVisibleRect().height;
            int rowHeight = table.getRowHeight();
            int rows = (totalHeight % rowHeight == 0) ? (totalHeight / rowHeight) : (totalHeight / rowHeight + 1);

            if (dataList != null && dataList.size() > rows) {
                scrollPanel.getVerticalScrollBar().setEnabled(true);
                return dataList.size();
            } else {
                scrollPanel.getVerticalScrollBar().setEnabled(false);
                return rows;
            }
        } else {
            return 0;
        }
    }

    public Class getColumnClass(int c) {
        return String.class;
    }

    public Object getValueAt(int rowIndex, int columnIndex) {
        if (columnIndex >= 3 && viewId == IQClient.SH_ASHARES_TRANS_ID) {
            return "";
        }
        if (dataList != null && rowIndex < dataList.size()) {
            TransSummary summary = dataList.get(rowIndex);
            if (summary != null)
                switch (columnIndex) {
                case 0:
                    String showStr = Util.priceFormatSpe(summary.getPrice());
                    if (showStr != null)
                        showStr = showStr + " ";
                    return showStr;
                case 1:
                    return Util.bigNumVolumeFormat(summary.getAllVolume());
                case 2:
                    showStr = Util.percentFormatSpe(summary.getRatioInAll());
                    if (showStr != null)
                        showStr = showStr + " ";
                    return showStr;
                case 3:
                    return Util.bigNumVolumeFormat(summary.getAutoMatchVolume());
                case 4:
                    return Util.percentFormatSpe(summary.getAutoMatchRadio());
                case 5:
                    showStr = Util.percentFormatSpe(summary.getAutoMatchRatioInAll());
                    if (showStr != null)
                        showStr = showStr + " ";
                    return showStr;
                case 6:
                    return Util.bigNumVolumeFormat(summary.getManualMatchVolume());
                case 7:
                    return Util.percentFormatSpe(summary.getManualMatchRatio());
                case 8:
                    showStr = Util.percentFormatSpe(summary.getManualMatchRatioInAll());
                    if (showStr != null)
                        showStr = showStr + " ";
                    return showStr;
                }
        }
        return "";
    }

    public void setViewId(Integer viewId) {
        this.viewId = viewId;
    }

}
