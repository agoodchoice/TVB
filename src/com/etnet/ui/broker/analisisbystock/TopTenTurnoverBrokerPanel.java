package com.etnet.ui.broker.analisisbystock;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.lang.reflect.InvocationTargetException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.BrokerTransAnalysisScreen;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.broker.analisisbystock.bean.BrokerTransDataAccess;
import com.etnet.ui.broker.analisisbystock.bean.BrokerTransInfo;
import com.etnet.ui.broker.analisisbystock.bean.RegionTurnoverDataAccess;
import com.etnet.ui.broker.chart.HistogramChart;
import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.mainwindowbar.envinfo.UpdatableClock;
import com.etnet.ui.translog.Util;

public class TopTenTurnoverBrokerPanel extends InnerPanel {
    private BrokerTransAnalysisScreen screen;
    private IQLabel noteTextLabel;
    private IQLabel timeLabel;

    private static final SimpleDateFormat timeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    public TopTenTurnoverBrokerPanel(BrokerTransAnalysisScreen screen, IQLabel noteTextLabel, IQLabel timeLabel) {
        this.screen = screen;
        this.noteTextLabel = noteTextLabel;
        this.timeLabel = timeLabel;
        dataInit();
        createGUI();
    }

    HistogramChart toptenbrokerChart = new HistogramChart();
    HistogramChart regionChart = new HistogramChart();
    IQLabel toptenLabel = new IQLabel();
    IQTable brokerTable = new IQTable(11, 3);
    BrokerTransTableModel model = new BrokerTransTableModel();
    BrokerTransTableCellRender renderer = new BrokerTransTableCellRender();
    BrokerTransDataAccess dataAccess = new BrokerTransDataAccess();
    RegionTurnoverDataAccess regionDataAccess = new RegionTurnoverDataAccess();

    Color cnRegion;
    Color hkRegion;
    Color twRegion;
    Color usRegion;
    Color euRegion;
    Color otherRegion;

    public void dataInit() {
        model.setDataAccess(dataAccess);
        renderer.setDataAccess(dataAccess);
        dataAccess.setFieldID(fieldID);
        regionDataAccess.setFieldID(regionFieldID);
    }

    public void createGUI() {
        // double width = 890d;
        double width = 900d;
        double height = 530d;
        double[][] size = { { 9 / width, 433 / width, 6 / width, 431 / width, 11 / width },
                { 9 / height, 19 / height, 161 / height, 53 / height, 8 / height, 20 / height, 260 / height } };
        this.setLayout(new TableLayout(size));
        this.add(toptenbrokerChart, "1,1,1,3");
        this.add(regionChart, "3,2");

        this.add(toptenLabel, "1,5");

        toptenLabel.setHorizontalAlignment(SwingConstants.LEFT);

        this.add(brokerTable, "0,6,4,6");
        brokerTable.setBaseRowHeight(23);
        brokerTable.setModel(model);
        brokerTable.setDefaultRenderer(Object.class, renderer);
        brokerTable.setRowSelectionAllowed(false);
        brokerTable.setShowGrid(false);
        brokerTable.setIntercellSpacing(new Dimension(0, 0));
        setTableColumnWidth();

        toptenbrokerChart.setBaseEndBlankX(10);

        setBrokerChart();
        setRegionChart();
    }

    private void setBrokerChart() {
        ;
    }

    private void setRegionChart() {
        regionChart.setBaseEndBlankX(60);
        regionChart.setBaseTitleToRowTitleX(20);
    }

    private void setBrokerChartData() {
        int rowCount = dataAccess.getDataList().size();
        toptenbrokerChart.setRowCount(rowCount);
        List<String> titleList = new ArrayList<String>();
        double[] percents = new double[rowCount];
        double total = 0;
        Color[] colors = new Color[10];
        for (int i = 0; i < rowCount; i++) {
            BrokerTransInfo info = dataAccess.getData(i);
            if (info.getBrokerName() != null && !info.getBrokerName().equals(""))
                titleList.add(info.getBrokerName());
            else
                titleList.add("");
            percents[i] = Util.todouble(info.getFlowInfo().getTurnover());
            total = total + percents[i];

            String bCode = info.getBrokerCode();
            colors[i] = getRegionColor(Util.getGroupedRegion(bCode));
        }
        // set colors
        toptenbrokerChart.setColors(colors);
        // info.
        toptenbrokerChart.setRowTitle(titleList);
        for (int i = 0; i < rowCount; i++) {
            percents[i] = percents[i] / total;
        }
        toptenbrokerChart.setPercents(percents);
        toptenbrokerChart.check();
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

    private void setRegionChartData() {
        int rowCount = regionDataAccess.getRegionCount();
        regionChart.setRowCount(rowCount);
        List<String> titleList = new ArrayList<String>();
        double[] percents = new double[rowCount];
        double total = 0;
        for (int i = 0; i < rowCount; i++) {
            Double turnover = regionDataAccess.getData(i);
            String regionName = regionDataAccess.getRegionName(i);
            if (regionName != null)
                titleList.add(regionDataAccess.getRegionName(i));
            percents[i] = Util.todouble(turnover);
            total = total + percents[i];
        }
        regionChart.setRowTitle(titleList);
        for (int i = 0; i < rowCount; i++) {
            percents[i] = percents[i] / total;
        }
        regionChart.setPercents(percents);
        regionChart.check();
    }

    public void setTableColumnWidth() {
        // Util.setColumnWidth(brokerTable, new int[] { 1, 20, 155, 60, 80, 74, 74, 81, 83, 75, 84, 84, 11 });
        Util.setColumnWidth(brokerTable, new int[] { 30, 290, 80, 80, 60, 80, 80, 95, 80, 80, 85 });
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    String fieldID = "B2";
    String regionFieldID = "B8";
    Thread initThread;

    public void reconnect() {
        // System.err.println("in TopTenTurnoverBrokerPanel, reconnect is called!!!");
        setActive(false);
        setActive(true);
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                setTableColumnWidth();
                if (initThread == null) {
                    Thread t = new Thread(new Runnable() {
                        public void run() {
                            queryData();
                            initThread = null;
                        }
                    });
                    initThread = t;
                    t.start();
                }
            }
        }
    }

    public void clearData() {
        dataAccess.clearData();
        regionDataAccess.clearData();
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                model.fireTableDataChanged();
                toptenbrokerChart.repaint();
                regionChart.repaint();
            }
        });
        setBrokerChartData();
        setRegionChartData();
    }

    public void queryData() {
        if ("".equals(screen.getTopPanel().getStockCodeStr())) {
            clearData();
            return;
        }
        queryData(screen.getTopPanel().getDateStr(), screen.getTopPanel().getStockCodeStr());
    }

    public void queryData(String date, String code) {
        dataAccess.clearData();
        regionDataAccess.clearData();
        dataAccess.setCode(code);
        regionDataAccess.setCode(code);
        screen.getCommandController().subscribeBroker(fieldID, code, date, screen);
        screen.getCommandController().subscribeBroker(regionFieldID, code, date, screen);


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
        if (this.isActive()) {
            if (obj != null) {
                if (obj instanceof QuoteQueue) {
                    dataAccess.updateData((QuoteQueue) obj);
                    regionDataAccess.updateData((QuoteQueue) obj);
                    setBrokerChartData();
                    setRegionChartData();
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            model.fireTableDataChanged();
                            toptenbrokerChart.repaint();
                            regionChart.repaint();
                        }
                    });
                }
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
        Util.testPanel(new TopTenTurnoverBrokerPanel(null, null, null), 890, 530);
    }

    public void setColor() {
        Color titleColor = ResManager.getColor("BrokerTrans_BarColor1");
        Color bgColor = ResManager.getColor("Broker_OddRowBgColor");
        Color shadowColor = ResManager.getColor("ShadowColor");
        Color textColor = ResManager.getColor("TextColor");
        cnRegion = new Color(255, 0, 0);
        hkRegion = new Color(51, 153, 204);
        twRegion = new Color(51, 102, 0);
        usRegion = new Color(255, 204, 51);
        euRegion = new Color(153, 0, 51);
        otherRegion = new Color(134, 134, 134);

        Color[] colors = new Color[10];
        colors[0] = new Color(255, 0, 0);
        colors[1] = new Color(51, 153, 204);
        colors[2] = new Color(51, 102, 0);
        colors[3] = new Color(255, 0, 0);
        colors[4] = new Color(51, 153, 204);
        colors[5] = new Color(51, 102, 0);
        colors[6] = new Color(255, 0, 0);
        colors[7] = new Color(51, 153, 204);
        colors[8] = new Color(51, 102, 0);
        colors[9] = new Color(255, 0, 0);
        // toptenbrokerChart.setColors(colors);
        toptenbrokerChart.setTitleColor(titleColor);
        toptenbrokerChart.setRowTitleColor(textColor);
        toptenbrokerChart.setBackground(bgColor);

        toptenbrokerChart.setBorder(BorderFactory.createLineBorder(shadowColor));
        toptenbrokerChart.setColor();
        this.setBackground(bgColor);
        toptenLabel.setForeground(titleColor);
        brokerTable.setBackground(bgColor);

        Color[] newColors = new Color[6];
        newColors[0] = new Color(255, 0, 0);
        newColors[1] = new Color(51, 153, 204);
        newColors[2] = new Color(51, 102, 0);
        newColors[3] = new Color(255, 204, 51);
        newColors[4] = new Color(153, 0, 51);
        newColors[5] = new Color(134, 134, 134);
        regionChart.setColors(newColors);
        regionChart.setTitleColor(titleColor);
        regionChart.setRowTitleColor(textColor);
        regionChart.setBackground(bgColor);
        regionChart.setBorder(BorderFactory.createLineBorder(shadowColor));
        regionChart.setColor();
        renderer.setColor();
    }

    public void setFont() {
        Font titleFont = ResManager.getFont("BrokerTransScreen.chartTitle");
        Font rowTitleFont = ResManager.getFont("BrokerTransScreen.TableHeaderNameFont");

        regionChart.setTitleFont(titleFont);
        regionChart.setRowTitleFont(rowTitleFont);
        toptenLabel.setBaseFont(titleFont);

        toptenbrokerChart.setTitleFont(titleFont);
        toptenbrokerChart.setRowTitleFont(rowTitleFont);
        renderer.setFont();
    }

    public void setText() {
        toptenLabel.setText(ResManager.getText("BrokerTransScreen.stock.turnover.tenturnover"));
        toptenbrokerChart.setChartTitle(ResManager.getText("BrokerTransScreen.stock.turnover.tenturnover"));
        regionChart.setChartTitle(ResManager.getText("BrokerTransScreen.regionChart"));
        regionDataAccess.setText();
        model.setText();
    }
}
