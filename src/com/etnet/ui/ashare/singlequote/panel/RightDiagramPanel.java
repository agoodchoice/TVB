package com.etnet.ui.ashare.singlequote.panel;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.chart.commchart.panel.mini.CommonNoTIMiniChartPanel;
import com.etnet.ui.chart.commchart.panel.mini.DecorateWithTIChartPanel;
import com.etnet.ui.comm.HandCursorMouseListener;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQLineLabel;
import com.etnet.ui.singlequote.SummaryDataPanel_Stock;
import com.etnet.ui.singlequote.TransactionChart;
import com.etnet.ui.translog.Util;

public class RightDiagramPanel extends IQPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private JPanel dChartTitlePanel = new JPanel();
    private TransactionChart top5TransChartPanel;
    private DecorateWithTIChartPanel dailyChart;
    private SummaryDataPanel_Stock summaryDataPanel_Stock;
    private CommonNoTIMiniChartPanel fiveMunitCompareChart;
    private IQLabel HeadLable = new IQLabel();
    private IQLabel prefixName = new IQLabel("SH");
    private IQLabel HeadLable1 = new IQLabel();
    private IQLabel HeadLable2 = new IQLabel();
    private IQLabel legendLable1 = new IQLineLabel();
    private IQLabel legendLable2 = new IQLineLabel();
    private JPanel mChartTitlePanel = new JPanel();
    private JPanel chartNoticPanel;
    private IQLabel chart5LeftNotice;
    private IQLabel chart5RightNotice;
    private IQLabel dailyTitleLabel;
    private String seCode = "";

    public RightDiagramPanel(Screen screen) {
        this.screen = screen;
        createGUI();
        initChartLinks();
    }

    private void initChartLinks() {
        linkToBigChart(fiveMunitCompareChart, "TIME_INTERVAL", "I5S2");
        linkToBigChart(dailyChart.getWithTIChartPanel(), "TIME_INTERVAL", "I100");
    }

    private void linkToBigChart(JComponent comp, final String chartTimeType, final String Field) {
        HandCursorMouseListener mouseAction = new HandCursorMouseListener() {
            public void mouseClicked(MouseEvent e) {
                String code = screen.getCode();
                if (code != null && !code.equals("")) {
                    Map<Object, Object> paramMap = IQController.getInstance().getParamMap(IQClient.CHART_ID);
                    paramMap.put(chartTimeType, Field);
                    paramMap.put(StaticConst.SCREENPARAM_CODE, code);
                    IQController.getInstance().userPressedMenuitem(IQClient.CHART_ID, paramMap);
                }
            }
        };
        int count = comp.getComponentCount();
        for (int i = 0; i < count; i++) {
            comp.getComponent(i).addMouseListener(mouseAction);
        }
    }

    private void createGUI() {
        createFiveMuniteTopPanel();
        createDailyChartTopPanel();

        top5TransChartPanel = new TransactionChart(this.screen);
        top5TransChartPanel.setSH_HongKong(true);

        fiveMunitCompareChart = new CommonNoTIMiniChartPanel(IChart.TIME_TYPE_5_MIN, IChart.SHAPE_TYPE_HIGH_LOW);

        dailyChart = new DecorateWithTIChartPanel(IChart.TIME_TYPE_DAILY, IChart.SHAPE_TYPE_CANDLESTICK, true);
        dailyChart.setTI("", "Vol");
        dailyChart.setDateTickUnitGap(5);
        dailyChart.addChartMouseMoveAction();
        // filter data by calendar days
        dailyChart.setFilterDataByCalDays(60);

        summaryDataPanel_Stock = new SummaryDataPanel_Stock(screen);

        final double BH = 550D;
        int titleHeight = 22;
        TableLayout tableLayout = new TableLayout(new double[][] { { TableLayout.FILL },
                { (titleHeight + 14) / BH, 120 / BH, titleHeight / BH, 170 / BH, 40 / BH, TableLayout.FILL } });
        this.setLayout(tableLayout);
        this.add(mChartTitlePanel, "0,0");
        this.add(fiveMunitCompareChart, "0,1");
        this.add(dChartTitlePanel, "0,2");
        this.add(dailyChart, "0,3");
        this.add(summaryDataPanel_Stock, "0,4");
        this.add(top5TransChartPanel, "0,5");
    }

    public void regFieldsToScreen(boolean bSubmit) {
        top5TransChartPanel.regFieldsToScreen(bSubmit);
        summaryDataPanel_Stock.regFieldsToScreen(bSubmit);
    }

    public void changeSecCode(String newCode) {
        regFieldsToScreen(false);
        top5TransChartPanel.active();
        summaryDataPanel_Stock.regFieldsToScreen(false);

        // Daily Chart
        List<String> codeList = new ArrayList<String>();
        codeList.add(newCode);
        dailyChart.changeSecCode(codeList);

        // 5-Minuter chart, which is compare chart
        List<String> compareCodeList = new ArrayList<String>();
        // compareCodeList.add("CSI.000010"); // SSE 180
        compareCodeList.add(newCode);
        fiveMunitCompareChart.changeSecCode(compareCodeList);
        HeadLable1.setText(Util.getDisCode(newCode));
        prefixName.setText(Util.getDisplayTypeWhenAShare(newCode));

        this.seCode = newCode;
        chart5LeftNotice.setText(Util.getDisCode(newCode));
    }

    private void createFiveMuniteTopPanel() {
        chartNoticPanel = new JPanel();
        chartNoticPanel.setLayout(new TableLayout(new double[][] { { 10, 0.15, TableLayout.FILL, 0.15, 10 },
                { TableLayout.FILL } }));
        chart5LeftNotice = new IQLabel();
        chart5RightNotice = new IQLabel();
        chart5RightNotice.setHorizontalAlignment(IQLabel.RIGHT);
        // chartNoticPanel.add(chart5LeftNotice, "1,0");
        // chartNoticPanel.add(chart5RightNotice, "3,0");

        mChartTitlePanel.setOpaque(true);
        Font font = new Font("", Font.BOLD, 13);
        Font titleBarSmallFont = ResManager.getFont("TitleBarSmallFont");
        HeadLable.setBaseFont(titleBarSmallFont);
        HeadLable1.setBaseFont(font);
        this.prefixName.setBaseFont(titleBarSmallFont);
        HeadLable2.setBaseFont(font);

        HeadLable.setVerticalAlignment(SwingConstants.CENTER);
        legendLable1.setVerticalAlignment(SwingConstants.CENTER);
        HeadLable1.setVerticalAlignment(SwingConstants.CENTER);
        // HeadLable1.setHorizontalAlignment(SwingConstants.CENTER);
        this.prefixName.setVerticalAlignment(SwingConstants.CENTER);
        // this.prefixName.setHorizontalAlignment(SwingConstants.RIGHT);
        legendLable2.setVerticalAlignment(SwingConstants.CENTER);
        HeadLable2.setVerticalAlignment(SwingConstants.CENTER);

        legendLable1.setOpaque(true);
        legendLable2.setOpaque(true);

        double nameRatio = 0.15;
        double lineRatio = 0.12;
        double namePrefixRatio = 0.05;
        double gap = 0.03;
        mChartTitlePanel.setLayout(new TableLayout(new double[][] {
                { 5, 0.17, TableLayout.FILL, lineRatio, gap, nameRatio, lineRatio, gap, namePrefixRatio, nameRatio,
                        0.05 }, { TableLayout.FILL, 1, TableLayout.FILL, 14 / 36.0 } }));
        mChartTitlePanel.add(HeadLable, "1, 0, 1, 2");
        mChartTitlePanel.add(legendLable1, "6, 1");

        mChartTitlePanel.add(prefixName, "8, 0, 8, 2");
        mChartTitlePanel.add(HeadLable1, "9, 0, 9, 2");
        // mChartTitlePanel.add(legendLable2, "6, 1");
        // mChartTitlePanel.add(HeadLable2, "8, 0, 8, 2");
        mChartTitlePanel.add(chartNoticPanel, "0, 3, 10, 3");
    }

    private void createDailyChartTopPanel() {
        dailyTitleLabel = new IQLabel();
        dChartTitlePanel.setLayout(new TableLayout(
                new double[][] { { 5, 0.35, TableLayout.FILL }, { TableLayout.FILL } }));
        dChartTitlePanel.add(dailyTitleLabel, "1,0");
    }

    @Override
    public void inactive() {
        dailyChart.stopRequest();
        fiveMunitCompareChart.stopRequest();
        top5TransChartPanel.inactive();
        summaryDataPanel_Stock.inactive();
    }

    public void updateField(String key, Object value) {
        if (key.equals(ResManager.getFieldID("Top5TranPrice"))) {
            top5TransChartPanel.refresh(key, value);
        }
    }

    @Override
    public void clearData() {
        inactive();
        top5TransChartPanel.clearData();
        dailyChart.clearData();
        fiveMunitCompareChart.clearChartData();
        summaryDataPanel_Stock.clearData();
    }

    public void setFont() {
        top5TransChartPanel.setFont();
        fiveMunitCompareChart.setFont();
        summaryDataPanel_Stock.setFont();
        Font titleBarSmallFont = ResManager.getFont("TitleBarSmallFont");
        // if (!this.screen.isBelongToFIQ())
		{
            Font font = new Font("", Font.BOLD, 14);
            HeadLable1.setBaseFont(font);
            prefixName.setBaseFont(titleBarSmallFont);
            HeadLable2.setBaseFont(font);
        }
        HeadLable.setBaseFont(titleBarSmallFont);
        dailyTitleLabel.setBaseFont(titleBarSmallFont);
        Font chartNoticeFont = ResManager.getFont("ChartScreen.CodeNoticeFont");
        chart5LeftNotice.setBaseFont(chartNoticeFont);
        chart5RightNotice.setBaseFont(chartNoticeFont);

        Font wordFont = new Font("", Font.BOLD, 13);
        dailyChart.setOHLCFont(titleBarSmallFont, wordFont, wordFont);
    }

    public void setColor() {
        Color tipFgColor = ResManager.getColor("SmallChart.Common.textColor");
        Color tipValFgColor = ResManager.getColor("BidTextColor");
        dailyChart.setOHLCForegroundColor(tipFgColor, tipValFgColor);
        fiveMunitCompareChart.setColor();
        fiveMunitCompareChart.setComparisonRowColors(new Color[] { ResManager.getColor("MiniChart.StockColor"),
                ResManager.getColor("MiniChart.SSEColor") });
        summaryDataPanel_Stock.setColor();
        Color titleBarBGColor = ResManager.getColor("TitleBarBGColor");
        this.setBackground(ResManager.getColor("SingleQuoteScreen.GridLineColor"));
        mChartTitlePanel.setBackground(titleBarBGColor);
        dChartTitlePanel.setBackground(titleBarBGColor);
        top5TransChartPanel.setColor();

        Color stockSeriesColour = ResManager.getColor("MiniChart.StockColor");
        Color hsiSeriesColour = ResManager.getColor("MiniChart.SSEColor");
        Color titleTextColor = ResManager.getColor("TitleTextColor");
        legendLable1.setBackground(stockSeriesColour);
        legendLable2.setBackground(hsiSeriesColour);
        chart5RightNotice.setForeground(ResManager.getColor("TextColor"));
        this.chart5LeftNotice.setForeground(ResManager.getColor("TextColor"));
        HeadLable.setForeground(titleTextColor);
        dailyTitleLabel.setForeground(titleTextColor);
        HeadLable1.setForeground(titleTextColor);
        this.prefixName.setForeground(titleTextColor);
        HeadLable2.setForeground(titleTextColor);
        chartNoticPanel.setBackground(ResManager.getColor("MainChartOuterColor"));
    }

    public void setText() {
        summaryDataPanel_Stock.setText();
        dailyChart.setOHLCTipText();
        fiveMunitCompareChart.setText();
        top5TransChartPanel.setText();
        prefixName.setText(Util.getDisplayTypeWhenAShare(this.seCode));

        HeadLable.setText(ResManager.getText("SingleQuoteScreen.fiveMinChartTxt"));
        dailyTitleLabel.setText(ResManager.getText("DailyMiniChartPanel.topPanel_title"));
        chart5RightNotice.setText("SSE 180");
        HeadLable2.setText("SSE 180");
    }
}
