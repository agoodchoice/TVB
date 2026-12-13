package com.etnet.ui.broker.analisisbybroker;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.etnet.client.IQController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.BrokerTransAnalysisScreen;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.broker.analisisbybroker.bean.StockTransInfo;
import com.etnet.ui.broker.analisisbybroker.bean.StockTransStockDataAccess;
import com.etnet.ui.broker.analisisbybroker.bean.StockTransWarrDataAccess;
import com.etnet.ui.broker.chart.HistogramChart;
import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQLabel_Extend;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.mainwindowbar.envinfo.UpdatableClock;
import com.etnet.ui.translog.Util;

public class TopTenTurnoverStockPanel extends InnerPanel {
    private final BrokerTransAnalysisScreen screen;
    private final IQLabel noteTextLabel;
    private final IQLabel timeLabel;
    private String brokerCode;

    private final LinkLbListener linkLbListener = new LinkLbListener();

    public static final int TYPE_STK = 0;
    public static final int TYPE_WAR_CBBC = 1;

    private static final SimpleDateFormat timeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    double autoResizeRatio = IQController.monitorRatio;

    public TopTenTurnoverStockPanel(BrokerTransAnalysisScreen screen, IQLabel noteTextLabel, IQLabel timeLabel) {
        this.screen = screen;
        this.noteTextLabel = noteTextLabel;
        this.timeLabel = timeLabel;
        dataInit();
        createGUI();
    }

    HistogramChart toptenStockChart = new HistogramChart();
    HistogramChart toptenWarrChart = new HistogramChart();
    JPanel labelsPan = new JPanel();
    IQLabel toptenStockLabel = new IQLabel_Extend();
    IQLabel toptenWarrLabel = new IQLabel_Extend();
    IQLabel seperatorLabel = new IQLabel_Extend();
    IQLabel currSelectedTypeLabel;
    IQTable stockTable = new IQTable();
    StockTransTableModel model = new StockTransTableModel();
    StockTransTableCellRender renderer = new StockTransTableCellRender();
    StockTransStockDataAccess stockDataAccess = new StockTransStockDataAccess();
    StockTransWarrDataAccess warrDataAccess = new StockTransWarrDataAccess();

    Color highLightFgColor;
    Color linkFgColor;
    Font highlightFont = null;
    Font titleFont = null;
    Font titleFont2 =null;

    Color cnRegion;
    Color hkRegion;
    Color twRegion;
    Color usRegion;
    Color euRegion;
    Color otherRegion;

    Color stockCharColor = null;
    Color warrCharColor = null;

    public void dataInit() {
        model.setDataAccess(stockDataAccess);
        renderer.setDataAccess(stockDataAccess);
        stockDataAccess.setFieldID(fieldID);
        warrDataAccess.setFieldID(fieldID);
    }

    public void createGUI() {
        double width = 900d;
        double height = 530d;
        double[][] size = { { 9 / width, 433 / width, 6 / width, 433 / width, 9 / width },
                { 9 / height, 19 / height, 161 / height, 53 / height, 8 / height, 20 / height, 260 / height } };

        this.setLayout(new TableLayout(size));
        this.add(toptenStockChart, "1,1,1,3");
        this.add(toptenWarrChart, "3,1,3,3");
        this.add(labelsPan, "1,5");

        //labelsPan.setLayout(new FlowLayout(FlowLayout.LEFT, 3, 1));
        
        double[][] labelsPan_size = {{TableLayout.PREFERRED, TableLayout.PREFERRED, TableLayout.PREFERRED},
        							{TableLayout.FILL}};
        
        labelsPan.setLayout(new TableLayout(labelsPan_size));
        labelsPan.add(toptenStockLabel, "0, 0");
        labelsPan.add(seperatorLabel, "1, 0");
        labelsPan.add(toptenWarrLabel, "2, 0");

        toptenStockLabel.addMouseListener(linkLbListener);
        toptenWarrLabel.addMouseListener(linkLbListener);

        toptenStockLabel.setHorizontalAlignment(SwingConstants.LEFT);
        toptenWarrLabel.setHorizontalAlignment(SwingConstants.LEFT);
        
        toptenStockLabel.setVerticalAlignment(SwingConstants.CENTER);
        toptenWarrLabel.setVerticalAlignment(SwingConstants.CENTER);
        
        seperatorLabel.setVerticalAlignment(SwingConstants.CENTER);
        seperatorLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        currSelectedTypeLabel = toptenStockLabel;

        this.add(stockTable, "0,6,4,6");
        stockTable.setBaseRowHeight(23);
        stockTable.setModel(model);
        stockTable.setDefaultRenderer(Object.class, renderer);
        stockTable.setRowSelectionAllowed(false);
        stockTable.setShowGrid(false);
        stockTable.setIntercellSpacing(new Dimension(0, 0));
        // stockTable.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1,
        // shadowColor));
        // stockTable.setBorder(Util.createTitleBarBorder());
        setTableColumnWidth();

        toptenStockChart.setBaseEndBlankX(10);
        toptenWarrChart.setBaseEndBlankX(10);
    }

    private void setStockChartData() {
        int rowCount = stockDataAccess.getDataList().size();
        // System.out.println("top10TurnoverStock count="+rowCount);
        toptenStockChart.setRowCount(rowCount);

        List<String> titleList = new ArrayList<String>();
        double[] percents = new double[rowCount];
        double total = 0;
        for (int i = 0; i < rowCount; i++) {
            StockTransInfo info = stockDataAccess.getData(i);
            titleList.add(info.getStockName());
            percents[i] = Util.todouble(info.getFlowInfo().getTurnover());
            total = total + percents[i];
        }
        // set colors
        Color[] colors = new Color[10];

        // Color color = getRegionColor(Util.getGroupedRegion(brokerCode));
        // Color color = new Color(140,200,50);

        for (int i = 0; i < colors.length; i++) {
            colors[i] = this.stockCharColor;
        }
        toptenStockChart.setColors(colors);
        // end of set colors

        toptenStockChart.setRowTitle(titleList);

        for (int i = 0; i < rowCount; i++) {
            percents[i] = percents[i] / total;
        }
        toptenStockChart.setPercents(percents);
        toptenStockChart.check();
    }

    private void setWarrChartData() {
        int rowCount = warrDataAccess.getDataList().size();
        toptenWarrChart.setRowCount(rowCount);
        List<String> titleList = new ArrayList<String>();
        double[] percents = new double[rowCount];
        double total = 0;
        for (int i = 0; i < rowCount; i++) {
            StockTransInfo info = warrDataAccess.getData(i);
            // if (!isStock(info.getFlowInfo().getType())) {
            titleList.add(info.getStockName());
            // percents[warCount] =
            // Util.todouble(info.getFlowInfo().getTurnover());
            // total = total + percents[warCount];
            percents[i] = Util.todouble(info.getFlowInfo().getTurnover());
            total = total + percents[i];
            // warCount++;
            // }
        }
        // set colors
        Color[] colors = new Color[10];
        // Color color = getRegionColor(Util.getGroupedRegion(brokerCode));
        // Color color = new Color(255,200,50);
        for (int i = 0; i < colors.length; i++) {
            colors[i] = this.warrCharColor;
        }
        toptenWarrChart.setColors(colors);
        // end of set colors

        toptenWarrChart.setRowTitle(titleList);
        for (int i = 0; i < rowCount; i++) {
            percents[i] = percents[i] / total;
        }

        toptenWarrChart.setPercents(percents);
        toptenWarrChart.check();
    }

    public static boolean isStock(String stockType) {
        String nonStockDefType = "WAR,CBBC";

        if (stockType == null)
            return true;

        return nonStockDefType.indexOf(stockType) == -1;
    }

    public void changeSecType(IQLabel lb) {
        int secType = 0;
        if (lb != currSelectedTypeLabel) {
            // set color
            currSelectedTypeLabel.setForeground(linkFgColor);
            currSelectedTypeLabel.setBaseFont(titleFont);
            currSelectedTypeLabel = lb;
            currSelectedTypeLabel.setBaseFont(highlightFont);
            currSelectedTypeLabel.setForeground(highLightFgColor);

            if (currSelectedTypeLabel == toptenStockLabel) {
                secType = TYPE_STK;
                model.setDataAccess(stockDataAccess);
                renderer.setDataAccess(stockDataAccess);
                model.fireTableStructureChanged();
                model.fireTableDataChanged();
                setTableColumnWidth();

            } else if (currSelectedTypeLabel == toptenWarrLabel) {
                // System.out.println("Enter war dataacess setting!");
                secType = TYPE_WAR_CBBC;
                model.setDataAccess(warrDataAccess);
                renderer.setDataAccess(warrDataAccess);
                model.fireTableStructureChanged();
                model.fireTableDataChanged();
                setTableColumnWidth();
            }
        }
    }

    public void setTableColumnWidth() {

        // * for(int n=0; n<5; n++) { // System.out.println("width" + n + ": " +
        // * stockTable.getColumnModel().getColumn(n).getWidth()); }

        // Util.setColumnWidth(stockTable, new int[] { 1, 20, 155, 60, 80, 74, 74, 81, 83, 75, 84, 84, 11 });
        Util.setColumnWidth(stockTable, new int[] { 25, 85, 150, 80, 80, 60, 80, 80, 95, 80, 80, 85 });

        // * for(int n=0; n<5; n++) { // System.out.println("width" + n + ": " +
        // * stockTable.getColumnModel().getColumn(n).getWidth()); }

    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    // String fieldID = "B5"; //B5 for V6.7
    String fieldID = "B9"; // B9 for V6.8, Seperate Warrant and Stock for Top10 of Broker Trans

    public void reconnect() {
        System.err.println("in TopTenTurnoverStockPanel, reconnect is called!!!");
        setActive(false);
        setActive(true);

    }

    public void setActive(boolean isActive) {
        this.revalidate();
        this.repaint();

        // if (isActive != this.isActive)
        {
            this.isActive = isActive;
            if (isActive) {
                setTableColumnWidth();
                Thread t = new Thread(new Runnable() {
                    public void run() {
                        queryData();
                    }
                });
                t.start();
            }
        }
    }

    public void clearData() {
        stockDataAccess.clearData();
        warrDataAccess.clearData();
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                model.fireTableDataChanged();
                toptenStockChart.repaint();
                toptenWarrChart.repaint();
            }
        });
        setStockChartData();
        setWarrChartData();
    }

    public void queryData() {
        brokerCode = screen.getTopPanel().getBrokerCodeStr();

        if ("".equals(brokerCode)) {
            clearData();
            return;
        }

        // String brokerName = Util.getBrokerName(brokerCode);
        // System.out.println("Broker firm code in queryData = "+brokerCode+" & Broker Name 1= "+brokerName);
        queryData(screen.getTopPanel().getDateStr(), brokerCode);
        // add
        // System.out.println("Broker firm code in queryData = "+brokerCode+" & Broker Name 2= "+Util.getBrokerName(brokerCode));
        // if (!"".equals(brokerName) && !brokerName.equals(ResManager.getText("BrokerTransScreen.BrokerPreString"))) {
        // screen.getTopPanel().getBrokerTextField().setText(brokerName);
        // }
    }

    public void queryData(String date, String code) {
        stockDataAccess.clearData();
        warrDataAccess.clearData();
        stockDataAccess.setCode(code);
        warrDataAccess.setCode(code);
        screen.getCommandController().subscribeBroker(fieldID, code, date, screen);

        // Date curDate = UpdatableClock.getClockDateTime();
        // String timeStr = timeFormat.format((Date) curDate);
        // timeLabel.setText(timeStr);
        long currentTimeMill = UpdatableClock.getTime();
        Date curDate = new Date(currentTimeMill);
        SimpleDateFormat format = ETChartUtil.getDateFormat_GMT8("yyyy-MM-dd HH:mm");
        String timeStr = format.format(curDate);
        timeLabel.setText(timeStr);
    }

    public void changeDate(String date) {
        queryData();
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        if (this.isActive())
            if (obj != null) {
                if (obj instanceof QuoteQueue) {
                    stockDataAccess.updateData((QuoteQueue) obj);
                    warrDataAccess.updateData((QuoteQueue) obj);
                    setStockChartData();
                    setWarrChartData();
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            model.fireTableDataChanged();
                            toptenStockChart.repaint();
                            toptenWarrChart.repaint();
                        }
                    });
                }
            }
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                long time = UpdatableClock.getTime();
                if (time == 0) {
                    timeLabel.setText(null);
                } else {
                    long currentTimeMill = UpdatableClock.getTime();
                    Date date = new Date(currentTimeMill);
                    SimpleDateFormat format = ETChartUtil.getDateFormat_GMT8("yyyy-MM-dd HH:mm");
                    String timeStr = format.format(date);
                    timeLabel.setText(timeStr);
                }
            }
        });
    }

    public static void main(String[] args) {
        Util.testPanel(new TopTenTurnoverStockPanel(null, null, null), 890, 530);
    }

    public void setColor() {
        Color titleColor = ResManager.getColor("BrokerTrans_BarColor1");
        Color bgColor = ResManager.getColor("Broker_OddRowBgColor");
        Color shadowColor = ResManager.getColor("ShadowColor");
        Color textColor = ResManager.getColor("TextColor");
        highLightFgColor = ResManager.getColor("TextColor");
        // linkFgColor = ResManager.getColor("LinkWithoutSearchColor");
        linkFgColor = ResManager.getColor("BrokerTrans_BarColor1");

        cnRegion = ResManager.getColor("BrokerTrans_cnRegionColor");
        hkRegion = ResManager.getColor("BrokerTrans_hkRegionColor");
        twRegion = ResManager.getColor("BrokerTrans_twRegionColor");
        usRegion = ResManager.getColor("BrokerTrans_usRegionColor");
        euRegion = ResManager.getColor("BrokerTrans_euRegionColor");
        otherRegion = ResManager.getColor("BrokerTrans_otherRegionColor");
        stockCharColor = ResManager.getColor("BrokerTrans_stockCharColor");
        warrCharColor = ResManager.getColor("BrokerTrans_warrCharColor");

        toptenStockLabel.setForeground(highLightFgColor);
        toptenWarrLabel.setForeground(linkFgColor);

        stockTable.setBackground(bgColor);
        this.setBackground(bgColor);

        labelsPan.setBackground(bgColor);

        // Color[] colors = new Color[10];
        // colors[0] = new Color(255, 0, 0);
        // colors[1] = new Color(51, 153, 204);
        // colors[2] = new Color(51, 102, 0);
        // colors[3] = new Color(255, 0, 0);
        // colors[4] = new Color(51, 153, 204);
        // colors[5] = new Color(51, 102, 0);
        // colors[6] = new Color(255, 0, 0);
        // colors[7] = new Color(51, 153, 204);
        // colors[8] = new Color(51, 102, 0);
        // colors[9] = new Color(255, 0, 0);
        // for (int i=0; i< colors.length; i++) {
        // colors[i] = color;
        // }
        // toptenStockChart.setColors(colors);
        toptenStockChart.setTitleColor(titleColor);
        toptenStockChart.setRowTitleColor(textColor);
        toptenStockChart.setBackground(bgColor);
        toptenStockChart.setBorder(BorderFactory.createLineBorder(shadowColor));
        toptenStockChart.setColor();
        toptenWarrChart.setTitleColor(titleColor);
        toptenWarrChart.setRowTitleColor(textColor);
        toptenWarrChart.setBackground(bgColor);
        toptenWarrChart.setBorder(BorderFactory.createLineBorder(shadowColor));
        toptenWarrChart.setColor();
        renderer.setColor();
    }

    public void setFont() {
        titleFont = ResManager.getFont("BrokerTransScreen.chartTitle");
        titleFont2=ResManager.getFont("BrokerTransScreen.chartTitle");
        Font rowTitleFont = ResManager.getFont("BrokerTransScreen.TableHeaderNameFont");
        highlightFont = ResManager.getFont("FilterNameHighlightFont");

        toptenStockChart.setTitleFont(titleFont);
        toptenStockChart.setRowTitleFont(rowTitleFont);
        toptenWarrChart.setTitleFont(titleFont);
        toptenWarrChart.setRowTitleFont(rowTitleFont);

//        toptenStockLabel.setBaseFont(highlightFont);
//        toptenWarrLabel.setBaseFont(titleFont);
        
//        toptenStockLabel.setFont(highlightFont);
//        toptenWarrLabel.setFont(titleFont2);
        
        toptenStockLabel.setBaseFont(highlightFont);
        toptenWarrLabel.setBaseFont(titleFont2);
        
        seperatorLabel.setFont(titleFont);

        renderer.setFont();
    }

    public void setText() {
        toptenStockLabel.setText(ResManager.getText("BrokerTransScreen.broker.turnover.tenstockturnover"));
        toptenWarrLabel.setText(ResManager.getText("BrokerTransScreen.broker.turnover.tenwarrentturnover"));
        seperatorLabel.setText(" | ");
        toptenStockChart.setChartTitle(ResManager.getText("BrokerTransScreen.broker.turnover.tenstockturnover"));
        toptenWarrChart.setChartTitle(ResManager.getText("BrokerTransScreen.broker.turnover.tenwarrentturnover"));
        model.setText();
    }

    private Color getRegionColor(String regionName) {
        if (regionName != null)
            if (regionName.equals("EU")) {
                return euRegion;
            } else if (regionName.equals("CN")) {
                return cnRegion;
            } else if (regionName.equals("US")) {
                return usRegion;
            } else if (regionName.equals("HK")) {
                return hkRegion;
            } else if (regionName.equals("TW")) {
                return twRegion;
            } else {
                return otherRegion;
            }
        return otherRegion;
    }

    private class LinkLbListener extends MouseAdapter {
        @Override
        public void mouseEntered(MouseEvent e) {
            IQLabel lb = (IQLabel) e.getSource();
            if (lb != currSelectedTypeLabel) {
                lb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        }

        @Override
        public void mouseExited(MouseEvent e) {
            IQLabel lb = (IQLabel) e.getSource();
            lb.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
        }

        @Override
        public void mouseClicked(MouseEvent e) {
            IQLabel lb = (IQLabel) e.getSource();
            changeSecType(lb);
        }

    }
}
