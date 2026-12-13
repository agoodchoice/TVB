package com.etnet.ui.ashare.multiquote.panel;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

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
import com.etnet.ui.chart.commchart.panel.GetChartLastTime;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.chart.commchart.panel.mini.CommonNoTIMiniChartPanel;
import com.etnet.ui.comm.HandCursorMouseListener;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.mutiquote.quote.special.SummaryDataPanel_M;
import com.etnet.ui.translog.Util;

public class AShareFiveMuniteChartPanel extends TabPanel implements GetChartLastTime {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private SummaryDataPanel_M summaryDataPanel_M;
    private CommonNoTIMiniChartPanel fiveMunitCompareChart;
    private JPanel chartNoticPanel;
    private IQLabel chart5LeftNotice;
    private IQLabel chart5RightNotice;
    private IQLabel timeLabel = new IQLabel();
    private IQLabel HeadLable1 = new IQLabel();
    private IQLabel HeadLable2 = new IQLabel();
    private IQLabel legendLable1 = new IQLabel();
    private IQLabel legendLable2 = new IQLabel();
    private JPanel mChartTitlePanel = new JPanel();
    private boolean isInit;

    private IQLabel prefixName = new IQLabel("SH");
    private String seCode = "";

    public AShareFiveMuniteChartPanel(Screen screen) {
        super(screen);
        reCreateGUI();
        initChartLinks();
    }

    public void reCreateGUI() {
        createFiveMuniteTopPanel();

        summaryDataPanel_M = new SummaryDataPanel_M(true);
        summaryDataPanel_M.setScreen(this.screen);

        fiveMunitCompareChart = new CommonNoTIMiniChartPanel(IChart.TIME_TYPE_5_MIN, IChart.SHAPE_TYPE_HIGH_LOW);
        fiveMunitCompareChart.setGetChartLastTime(this);

        final double BH = 260D;
        double[][] layoutSize = new double[][] { { TableLayoutConstants.FILL },
                { 36 / BH, (154 + 4) / BH, TableLayoutConstants.FILL } };
        this.setLayout(new TableLayout(layoutSize));
        this.add(mChartTitlePanel, "0,0");
        this.add(fiveMunitCompareChart, "0, 1");
        this.add(summaryDataPanel_M, "0, 2");
    }

    private void initChartLinks() {
        linkToBigChart(fiveMunitCompareChart, "TIME_INTERVAL", "I5S2");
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

    public void active() {
        summaryDataPanel_M.regFieldsToScreen(true);
        sendRqFor5Chart(screen.getCode());
    }

    public void destory() {
        this.screen = null;
        this.removeAll();
        summaryDataPanel_M.setScreen(null);
        mChartTitlePanel = null;
        fiveMunitCompareChart.destory();
        fiveMunitCompareChart = null;
        summaryDataPanel_M = null;
    }

    private void sendRqFor5Chart(String newCode) {
        List<String> compareCodeList = new ArrayList<String>();
        compareCodeList.add(newCode);
        fiveMunitCompareChart.changeSecCode(compareCodeList);
        HeadLable1.setText(Util.getDisCode(newCode));
        prefixName.setText(Util.getDisplayTypeWhenAShare(newCode));
        this.seCode = newCode;
    }

    public void inactive() {
        fiveMunitCompareChart.stopRequest();
        fiveMunitCompareChart.clearChartData();
        summaryDataPanel_M.unRegFieldsToScreen(true);
        this.clearData();
    }

    private void createFiveMuniteTopPanel() {
        chartNoticPanel = new JPanel();
        chartNoticPanel.setLayout(new TableLayout(new double[][] { { 10, 0.15, TableLayout.FILL, 0.15, 10 },
                { TableLayout.FILL } }));
        chart5LeftNotice = new IQLabel();
        chart5RightNotice = new IQLabel();
        chart5RightNotice.setHorizontalAlignment(IQLabel.RIGHT);
        chartNoticPanel.add(chart5LeftNotice, "1,0");
        chartNoticPanel.add(chart5RightNotice, "3,0");

        mChartTitlePanel.setOpaque(true);
        Font font = new Font("", Font.BOLD, 13);
        Font titleBarSmallFont = ResManager.getFont("TitleBarSmallFont");
        timeLabel.setBaseFont(titleBarSmallFont);
        HeadLable1.setBaseFont(font);
        HeadLable2.setBaseFont(font);

        this.prefixName.setBaseFont(titleBarSmallFont);
        timeLabel.setVerticalAlignment(SwingConstants.CENTER);
        legendLable1.setVerticalAlignment(SwingConstants.CENTER);
        HeadLable1.setVerticalAlignment(SwingConstants.CENTER);
        legendLable2.setVerticalAlignment(SwingConstants.CENTER);
        HeadLable2.setVerticalAlignment(SwingConstants.CENTER);

        legendLable1.setOpaque(true);
        legendLable2.setOpaque(true);

        double nameRatio = 0.15;
        double lineRatio = 0.12;
        double gap = 0.03;
        double namePrefixRatio = 0.05;
        mChartTitlePanel.setLayout(new TableLayout(new double[][] {
                { 5, 0.15, TableLayout.FILL, lineRatio, gap, namePrefixRatio, nameRatio, lineRatio, gap, nameRatio,
                        0.05 }, { TableLayout.FILL, 1, TableLayout.FILL, 14 / 36.0 } }));
        mChartTitlePanel.add(timeLabel, "1, 0, 1, 2");
        mChartTitlePanel.add(legendLable1, "3, 1");

        mChartTitlePanel.add(this.prefixName, "5, 0, 5, 2");

        mChartTitlePanel.add(HeadLable1, "6, 0, 6, 2");
        mChartTitlePanel.add(legendLable2, "7, 1");
        mChartTitlePanel.add(HeadLable2, "9, 0, 9, 2");
        mChartTitlePanel.add(chartNoticPanel, "0, 3, 10, 3");
    }

    public void refreshTime(String realTime) {
        if (!isInit && realTime != null && realTime.length() >= 8) {
            isInit = true;
            String showTime = realTime.substring(6, 8) + "/" + realTime.substring(4, 6) + "/"
                    + realTime.substring(0, 4);
            this.timeLabel.setText(showTime);
        }
    }

    @Override
    public void clearData() {
        summaryDataPanel_M.clearData();
        fiveMunitCompareChart.clearChartData();
        isInit = false;
        this.timeLabel.setText("");
    }

    public void changeSecCode(String newCode) {
        summaryDataPanel_M.regFieldsToScreen(false);
        sendRqFor5Chart(newCode);
    }

    public void setColor() {
        summaryDataPanel_M.setColor();

        fiveMunitCompareChart.setColor();
        fiveMunitCompareChart.setChartOuterColor(ResManager.getColor("BackgroundColour"));
        fiveMunitCompareChart.setComparisonRowColors(new Color[] { ResManager.getColor("MiniChart.StockColor"),
                ResManager.getColor("MiniChart.SSEColor") });
        Color titleBarBGColor = ResManager.getColor("BackgroundColour");
        this.setBackground(ResManager.getColor("SingleQuoteScreen.GridLineColor"));
        mChartTitlePanel.setBackground(titleBarBGColor);

        Color stockSeriesColour = ResManager.getColor("MiniChart.StockColor");
        Color hsiSeriesColour = ResManager.getColor("MiniChart.SSEColor");
        Color titleTextColor = ResManager.getColor("TextColor");
        legendLable1.setBackground(stockSeriesColour);
        legendLable2.setBackground(ResManager.getColor("BackgroundColour"));
        timeLabel.setForeground(titleTextColor);
        HeadLable1.setForeground(titleTextColor);
        prefixName.setForeground(titleTextColor);
        // HeadLable2.setForeground(titleTextColor);
        chart5RightNotice.setForeground(titleTextColor);
        this.chart5LeftNotice.setForeground(titleTextColor);
        chartNoticPanel.setBackground(ResManager.getColor("BackgroundColour"));
    }

    public void setFont() {
        summaryDataPanel_M.setFont();
        fiveMunitCompareChart.setFont();
        Font chartNoticeFont = ResManager.getFont("ChartScreen.CodeNoticeFont");
        chart5LeftNotice.setBaseFont(chartNoticeFont);
        chart5RightNotice.setBaseFont(chartNoticeFont);
        HeadLable1.setBaseFont(chartNoticeFont);
        HeadLable2.setBaseFont(chartNoticeFont);
        timeLabel.setBaseFont(chartNoticeFont);

        Font titleBarSmallFont = ResManager.getFont("TitleBarSmallFont");
        this.prefixName.setBaseFont(titleBarSmallFont);
    }

    public void setText() {
        summaryDataPanel_M.setText();
        fiveMunitCompareChart.setText();
        prefixName.setText(Util.getDisplayTypeWhenAShare(this.seCode));
    }
}
