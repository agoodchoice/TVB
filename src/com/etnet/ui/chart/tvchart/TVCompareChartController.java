package com.etnet.ui.chart.tvchart;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.AxisLocation;
import org.jfree.chart.axis.AxisSpace;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.event.OverlayChangeListener;
import org.jfree.chart.panel.Overlay;
import org.jfree.chart.plot.ETCombinedDomainXYPlot;
import org.jfree.chart.plot.ETXYPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.PlotRenderingInfo;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.StandardXYItemRenderer;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.xy.DefaultHighLowDataset;
import org.jfree.text.TextUtilities;
import org.jfree.ui.RectangleEdge;
import org.jfree.ui.TextAnchor;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.chart.commchart.bean.ChartDataUtil;
import com.etnet.ui.chart.commchart.bean.ChartMainDataInfo;
import com.etnet.ui.chart.commchart.common.IncludedTimeLine;
import com.etnet.ui.chart.commchart.common.NumberValueFormat;
import com.etnet.ui.chart.commchart.panel.composite.CombinedChartDataPanel;
import com.etnet.ui.chart.commchart.panel.composite.components.CustomizationDateAxis;
import com.etnet.ui.chart.commchart.panel.composite.components.ETChartPanel;
import com.etnet.ui.chart.commchart.panel.composite.components.ETDateAxis;
import com.etnet.ui.chart.commchart.panel.composite.components.ETNumberAxis;
import com.etnet.ui.chart.commchart.panel.composite.iface.ICompareChart;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;
import com.etnet.utilities.SwingUtil;

public class TVCompareChartController implements ICompareChart {

    private ETCombinedDomainXYPlot comparisonPlot;
    private ETDateAxis domainAxisDate;
    private ETChartPanel chartPanel;
    private Stroke plotBorderStroke = new BasicStroke(1f);
    private String timeType;
    private CombinedChartDataPanel compositeChart;
    private JFreeChart chart;
    private Font LableFont;
    private double ratio = 1.0;
    private XYPlot topPlot;
    private XYPlot bottomPlot;
    private String secondCode;
    private PremChartOverlay chartOverlay;
    private Font nameFont;

    public void setTimeType(String timeType) {
        this.timeType = timeType;
        ((ETXYPlot) bottomPlot).setXAxisTipWithWeekDay(ChartDataUtil.isEqualDayTimeType(timeType) ? true : false);
    }

    public TVCompareChartController(ETDateAxis domainAxisDate, ETChartPanel chartPanel,
            CombinedChartDataPanel compositeChart) {
        super();
        this.domainAxisDate = domainAxisDate;
        this.chartPanel = chartPanel;
        this.compositeChart = compositeChart;
        createGUI();
    }

    private void createGUI() {
        topPlot = createXYPlot();
        bottomPlot = createXYPlot();

        comparisonPlot = new ETCombinedDomainXYPlot(this.domainAxisDate, false);
        comparisonPlot.addPlot(topPlot);
        comparisonPlot.addPlot(bottomPlot);
        comparisonPlot.setGap(3d);
        comparisonPlot.setMiddledDomainAxis(false);
        comparisonPlot.setDomainGridlinesVisible(true);
        comparisonPlot.setRangeGridlinesVisible(true);
        comparisonPlot.setOrientation(PlotOrientation.VERTICAL);
        comparisonPlot.setShareDomainCrosshair(true);
        comparisonPlot.setOutlineStroke(plotBorderStroke);
        comparisonPlot.setShowXAxisTip(true);
        AxisSpace domainSpace = new AxisSpace();
        domainSpace.setRight(58);
        domainSpace.setLeft(58);
        comparisonPlot.setFixedRangeAxisSpace(domainSpace);
        comparisonPlot.setBackgroundPaint(Color.red);
        comparisonPlot.setRangeAxisLocation(AxisLocation.BOTTOM_OR_RIGHT);

        chart = new JFreeChart(null, JFreeChart.DEFAULT_TITLE_FONT, comparisonPlot, false);
        chart.setNotify(false);
        chart.setBackgroundPaint(Color.white);
        this.chartPanel.setChart(chart);
        chartOverlay = new PremChartOverlay();
        chartPanel.addOverlay(chartOverlay);
        chartPanel.setBackground(null);
        this.chartPanel.revalidate();
    }

    @SuppressWarnings("serial")
    private XYPlot createXYPlot() {
        ETNumberAxis rangeAxis = new ETNumberAxis() {
            @SuppressWarnings("unchecked")
            protected List refreshTicksVertical(Graphics2D g2, Rectangle2D dataArea, RectangleEdge edge) {
                List list = super.refreshTicksVertical(g2, dataArea, edge);
                list.remove(list.size() - 1); // remove last one
                return list;
            }
        };
        rangeAxis.setAxisLineVisible(false);
        rangeAxis.setUpperMargin(0.02);
        rangeAxis.setTickLabelPaint(ResManager.getColor("MainChartCommonCoordinateColor"));
        rangeAxis.setAutoRangeIncludesZero(false);

        XYPlot compareMainPlot = new ETXYPlot(null, this.domainAxisDate, rangeAxis, new StandardXYItemRenderer() {
            private static final long serialVersionUID = 1L;

            public Paint getSeriesPaint(int series) {
                return ResManager.getColor("MainChartCommonCoordinateColor");
            }
        });
        ((ETXYPlot) compareMainPlot).setOrigPreferedImageLocation(10, 10, false);
        ((ETXYPlot) compareMainPlot).setOrigPreferedSize(720, 340, false);
        ((ETXYPlot) compareMainPlot).setDrawValueAxisTip(true);
        compareMainPlot.setRangeCrosshairLockedOnData(false);
        compareMainPlot.setRangeAxisLocation(AxisLocation.TOP_OR_RIGHT);
        compareMainPlot.setDomainGridlinePaint(ResManager.getColor("MainChartGridColor"));
        compareMainPlot.setRangeGridlinePaint(ResManager.getColor("MainChartGridColor"));
        compareMainPlot.setBackgroundPaint(ResManager.getColor("MainChartInnerColor"));
        return compareMainPlot;
    }

    public ETCombinedDomainXYPlot getComparisonPlot() {
        return comparisonPlot;
    }

    public void createDataset(Map<String, ChartMainDataInfo> codeToMainDataInfoMap) {
        if (codeToMainDataInfoMap == null || codeToMainDataInfoMap.size() > 2
                || comparisonPlot.getSubplots().size() != 2) {
            return;
        }
        TreeSet<Date> timeAxisSet = new TreeSet<Date>();
        Iterator<String> iterator = codeToMainDataInfoMap.keySet().iterator();
        while (iterator.hasNext()) {
            String key = iterator.next();
            DefaultHighLowDataset dataset = codeToMainDataInfoMap.get(key).getPriceDataset();
            for (int i = 0; i < dataset.getItemCount(0); i++) {
                timeAxisSet.add(dataset.getXDate(0, i));
            }
            if (key.equals(compositeChart.getCode())) {
                ((NumberAxis) comparisonPlot.getMainPlot().getRangeAxis())
                        .setNumberFormatOverride(getNumberValueFormat());
                ((NumberAxis) comparisonPlot.getMainPlot().getRangeAxis()).setTickLabelPaint(ResManager
                        .getColor("MainChartCommonCoordinateColor"));
                comparisonPlot.getMainPlot().getRenderer()
                        .setSeriesPaint(0, ResManager.getColor("MainChartCommonCoordinateColor"));
                comparisonPlot.getMainPlot().setDataset(0, dataset);
            } else {
                this.secondCode = key;
                ETXYPlot secondPlot = ((ETXYPlot) comparisonPlot.getSubplots().get(1));
                ((NumberAxis) secondPlot.getRangeAxis()).setNumberFormatOverride(getNumberValueFormat());
                ((NumberAxis) secondPlot.getRangeAxis()).setTickLabelPaint(ResManager
                        .getColor("MainChartCommonCoordinateColor"));
                secondPlot.getRenderer().setSeriesPaint(0, ResManager.getColor("MainChartCommonCoordinateColor"));
                secondPlot.setDataset(0, dataset);
            }
        }

        timeAxisSet.comparator();
        List<Date> existedTimeList = new ArrayList<Date>();
        existedTimeList.addAll(timeAxisSet);
        ((CustomizationDateAxis) domainAxisDate).setTimeList(existedTimeList);

        IncludedTimeLine timeline = ChartDataUtil.createIncludedTimeLine(this.timeType, existedTimeList);
        domainAxisDate.setTimeline(timeline);
        compositeChart.getVisibleRangeModel().setRealTotal(timeAxisSet.size());
        compositeChart.fireVisibleRangeChanged(false, this.comparisonPlot);
    }

    public NumberValueFormat getNumberValueFormat() {
        if (Util.validateCode(compositeChart.getCode())) {
            return new NumberValueFormat("#0.000");
        } else if (StaticDataController.isAShareCode(compositeChart.getCode())) {
            return new NumberValueFormat("#0.00");
        } else if (IndexFutureUtil.containDisplayCodeOrRealCode(compositeChart.getCode())) {
            Integer decial = IndexFutureUtil.getFutureDecimal(compositeChart.getCode());
            if (decial == null) {
                decial = 2;
            }
            String dec = "#0.";
            for (int i = 0; i < decial; i++) {
                dec = dec + "0";
            }
            return new NumberValueFormat(dec);
        }
        return new NumberValueFormat("#0.000");
    }

    public TimeSeries createTimeSeries(String seriesName, DefaultHighLowDataset dataset) {
        TimeSeries t1 = new TimeSeries(seriesName);
        if (dataset == null) {
            return t1;
        }
        ChartDataUtil.addOrUpdate(timeType, dataset, t1);
        return t1;
    }

    @SuppressWarnings("unchecked")
    public void clearData() {
        List plots = this.comparisonPlot.getSubplots();
        for (int i = 0; i < plots.size(); i++) {
            ETXYPlot subPlot = (ETXYPlot) plots.get(i);
            subPlot.setDomainCrosshairValue(0);
            subPlot.setRangeCrosshairValue(0);
        }

        for (int i = 0; i < this.comparisonPlot.getSubplots().size(); i++) {
            XYPlot subplot = (XYPlot) this.comparisonPlot.getSubplots().get(i);
            if (subplot != null) {
                for (int j = 0; j < subplot.getDatasetCount(); j++)
                    subplot.setDataset(j, null);
            }
        }
    }

    public void setCompareCode(String secondCode) {
        this.secondCode = secondCode;
    }

    public void setColor() {
        // chart.setBackgroundPaint(ResManager.getColor("MainChartChartPanelColor"));
        Color gridLineColor = ResManager.getColor("MainChartGridColor");
        for (int i = 0; i < this.comparisonPlot.getSubplots().size(); i++) {
            ETXYPlot subplot = (ETXYPlot) this.comparisonPlot.getSubplots().get(i);
            if (subplot != null) {
                subplot.setDomainGridlinePaint(gridLineColor);
                subplot.setRangeGridlinePaint(gridLineColor);
                subplot.setBackgroundPaint(ResManager.getColor("MainChartInnerColor"));
                subplot.setValueAxisHighBgColor(new Color(19, 191, 4));
                subplot.setValueAxisLowBgColor(new Color(252, 57, 67));
                subplot.setValueAxisLastBgColor(new Color(8, 159, 216));
                // subplot.setValueAxisHighFgColor(new Color());
                // subplot.setValueAxisLowFgColor(new Color());
                // subplot.setValueAxisLastFgColor(new Color());
            }
            if (subplot != null && subplot.getRangeAxis() != null) {
                subplot.getRangeAxis().setTickLabelPaint(ResManager.getColor("MainChartCommonCoordinateColor"));
            }
            if (subplot != null && subplot.getRangeAxis(1) != null) {
                subplot.getRangeAxis(1).setTickLabelPaint(ResManager.getColor("CompareChartLineColor"));
                subplot.getRenderer(1).setSeriesPaint(0, ResManager.getColor("CompareChartLineColor"));
            }
        }
    }

    public void setFont() {
        LableFont = new Font("", Font.PLAIN, 13);
        nameFont = new Font("", Font.PLAIN, 30);
        setRatio(this.ratio);
    }

    public void setRatio(double ratio) {
        this.ratio = ratio;
        comparisonPlot.setGap(3 * ratio);
        Font newFont = new Font(LableFont.getFamily(), LableFont.getStyle(), (int) Math.rint(LableFont.getSize()
                * ratio));
        topPlot.getDomainAxis().setTickLabelFont(newFont);
        for (int i = 0; i < this.comparisonPlot.getSubplots().size(); i++) {
            XYPlot subplot = (XYPlot) this.comparisonPlot.getSubplots().get(i);
            if (subplot != null && subplot.getRangeAxis() != null) {
            	
                subplot.getRangeAxis().setTickLabelFont(newFont);
                
                
                for (int j = 1; j < subplot.getRendererCount(); j++) {
                    BasicStroke stroke = new BasicStroke((float) (CombinedChartDataPanel.default_stroker_size * ratio));
                    subplot.getRenderer(j).setSeriesStroke(0, stroke);
                    subplot.getRenderer(j).setSeriesStroke(1, stroke);
                    subplot.getRenderer(j).setSeriesStroke(2, stroke);
                }
            }
        }
        if (this.comparisonPlot.getDomainAxis() != null) {
            this.comparisonPlot.getDomainAxis().setTickLabelFont(newFont);
        }
        compositeChart.fireVisibleRangeChanged(false, this.comparisonPlot);
    }

    class PremChartOverlay implements Overlay {

        public void addChangeListener(OverlayChangeListener listener) {
        }

        public void paintOverlay(Graphics2D g2, ChartPanel chartPanel) {
            Font newFont = new Font(nameFont.getFamily(), nameFont.getStyle(), (int) Math.rint(nameFont.getSize()
                    * ratio));
            g2.setFont(newFont);
            PlotRenderingInfo plotRenderingInfo = chartPanel.getChartRenderingInfo().getPlotInfo();
            drawChartNameTip(g2, plotRenderingInfo, 0, compositeChart.getCode(), chartPanel);
            drawChartNameTip(g2, plotRenderingInfo, 1, secondCode, chartPanel);
        }

        private void drawChartNameTip(Graphics2D g2, PlotRenderingInfo plotRenderingInfo, int index, String code,
                ChartPanel chartPanel) {
            String name = null;
            if (IndexFutureUtil.containDisplayCodeOrRealCode(code)) {
                IndexFutStruct struct = IndexFutureUtil.displayCode2IndexFutStruct(IndexFutureUtil
                        .realCode2DisplayCode(code));
                if (struct != null) {
                    name = struct.getName().replace("(", "").replace(")", "");
                } else {
                    name = code;
                }
            } else if (code != null) {
                name = Util.getSecName(code);
            }
            if (null != name && name.length() > 0 && index < plotRenderingInfo.getSubplotCount()) {
                Rectangle2D area = plotRenderingInfo.getSubplotInfo(index).getDataArea();
                g2.setColor(ResManager.getColor("TextColor"));
                if (ResManager.getLanguage() != ResManager.ENG) {
                    int nameWith = g2.getFontMetrics().getHeight() * name.length();
                    int fontSize = g2.getFont().getSize();
                    Font adjustFont = g2.getFont();
                    int maxHeight = (int) (area.getHeight() - 3 * ratio);
                    while (nameWith > maxHeight && fontSize > 0) {
                        fontSize--;
                        adjustFont = new Font(g2.getFont().getFamily(), g2.getFont().getStyle(), fontSize);
                        nameWith = g2.getFontMetrics(adjustFont).getHeight() * name.length();
                    }
                    g2.setFont(adjustFont);
                    int fontHeight = (g2.getFontMetrics().getHeight()) * name.length();
                    int x = (int) (area.getX() - g2.getFontMetrics().stringWidth(String.valueOf(name.charAt(0))) - 20);
                    int y = (int) (area.getY() + area.getHeight() / 2.0 - fontHeight / 2.0)
                            + g2.getFontMetrics().getAscent();
                    for (int i = 0; i < name.length(); i++) {
                        SwingUtil.drawString2D(g2, String.valueOf(name.charAt(i)), x, y);
                        y = y + g2.getFontMetrics().getHeight();
                    }
                } else {
                    int nameWith = g2.getFontMetrics().stringWidth(name);
                    int fontSize = g2.getFont().getSize();
                    Font adjustFont = g2.getFont();
                    int maxHeight = (int) (area.getHeight() - 8 * ratio);
                    while (nameWith > maxHeight && fontSize > 0) {
                        fontSize--;
                        adjustFont = new Font(g2.getFont().getFamily(), g2.getFont().getStyle(), fontSize);
                        nameWith = g2.getFontMetrics(adjustFont).stringWidth(name);
                    }
                    g2.setFont(adjustFont);
                    int y = (int) (area.getY() + area.getHeight() / 2.0);
                    int x = (int) (area.getX() - g2.getFontMetrics().stringWidth(String.valueOf(name.charAt(0))) - 20);
                    Object oldRendering = g2.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    TextUtilities.drawRotatedString(name, g2, x, y, TextAnchor.CENTER, -1.57, TextAnchor.CENTER);
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldRendering);
                }
            }
        }

        public void removeChangeListener(OverlayChangeListener listener) {

        }

    }

    public void removeOverlay() {
        chartPanel.removeOverlay(this.chartOverlay);
    }
}
