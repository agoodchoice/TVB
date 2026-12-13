package com.etnet.ui.chart.commchart.panel;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.AdjustmentEvent;
import java.awt.event.AdjustmentListener;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.geom.Rectangle2D;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import javax.swing.JScrollBar;
import javax.swing.SwingUtilities;

import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.AxisLocation;
import org.jfree.chart.axis.AxisSpace;
import org.jfree.chart.axis.AxisState;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.axis.DateTick;
import org.jfree.chart.axis.DateTickMarkPosition;
import org.jfree.chart.axis.DateTickUnit;
import org.jfree.chart.axis.DateTickUnitType;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.SegmentedTimeline;
import org.jfree.chart.plot.ETCombinedDomainXYPlot;
import org.jfree.chart.plot.ETXYPlot;
import org.jfree.chart.plot.Marker;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.ValueMarker;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.ETCandlestickRenderer;
import org.jfree.chart.renderer.xy.StandardXYItemRenderer;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.data.time.RegularTimePeriod;
import org.jfree.data.xy.DefaultHighLowDataset;
import org.jfree.data.xy.XYDataset;
import org.jfree.ui.Layer;
import org.jfree.ui.RectangleEdge;
import org.jfree.ui.TextAnchor;

import com.etnet.client.IQClient;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.chart.TiParameterPanel;
import com.etnet.ui.chart.commchart.bean.ChartDataUtil;
import com.etnet.ui.chart.commchart.bean.UtilParameter;
import com.etnet.ui.chart.commchart.common.ETChartVisibleRangeModel;
import com.etnet.ui.chart.commchart.common.IncludedTimeLine;
import com.etnet.ui.chart.commchart.common.NumberValueFormat;
import com.etnet.ui.chart.commchart.panel.composite.bean.ColorConfig;
import com.etnet.ui.chart.commchart.panel.composite.components.CustomizationDateAxis;
import com.etnet.ui.chart.commchart.panel.composite.components.ETChartPanel;

import com.etnet.ui.chart.commchart.panel.composite.components.ETDateAxis;
import com.etnet.ui.chart.commchart.panel.composite.components.ETNumberAxis;
import com.etnet.ui.comm.IQPanel;

public abstract class AbstractChartGUI extends IQPanel implements IChart, ResizeInterface {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    protected ETDateAxis domainAxisDate;
    protected ETChartVisibleRangeModel visibleRangeModel;
    protected DefaultHighLowDataset dataset;
    protected ETCombinedDomainXYPlot combinedPlot;
    protected ETChartPanel chartPanel;
    private JScrollBar scrollBar;
    protected Set<Marker> markerSet = new HashSet<Marker>();
    protected ETCandlestickRenderer cmbMainCandleRenderer = ETChartUtil.createCandlestickRenderer();
    protected XYItemRenderer cmbMainHighLowRenderer = ETChartUtil.createHighLowRenderer();
    protected XYItemRenderer cmbMainLineRenderer = new StandardXYItemRenderer();
    protected XYItemRenderer cmbMainAreaRenderer = ETChartUtil.createXYAreaRenderer(true, true);
	
    protected String timeType;
    protected ETNumberAxis rangeAxis;
    private XYPlot mainPlot;
    protected JFreeChart chart;
    protected double ratio = 1.0;
    protected double combinePlotGap = 14;
    protected double xRatio;
    protected double yRatio;
    protected Font newTickLabelFont;
    protected Font newLabelFont;
    private boolean isMiniChart;
    private int howManyScaleInScreen = 10;
    private boolean isDrawMarker = true;
    protected ColorConfig colorConfig = new ColorConfig();

    protected int filterChartDatabyCalDays = -1;

    
    public AbstractChartGUI(boolean isMiniChart) {
        this(isMiniChart, false);
    }
    
    public AbstractChartGUI(boolean isMiniChart, boolean isTV3_Mode) {
    	this.isTV_Mode3 = isTV3_Mode;
    	if(this.isTV_Mode3) {
    		cmbMainAreaRenderer = ETChartUtil.createXYAreaRenderer2(true, true);
    		colorConfig.setTVB_Mode3(isTV3_Mode);
    	}
        this.isMiniChart = isMiniChart;
        createGUI();
        this.repaintChart();
    }


    public List refreshTicksHorizontal(){
    	
    	if(this.dataset == null){
    		return null;
    	}
    	
        ArrayList result = new ArrayList();
    	
    	// Date date =this.dataset.getXDate();
    	Date dateStart = this.dataset.getXDate(0, 0);
    	int total = dataset.getItemCount(0);
        SimpleDateFormat timeFormat = new SimpleDateFormat("dd/MM");
        for (int i = total - 1; i >= 0; i -= 5) {
        	Date date = this.dataset.getXDate(0, i);
            result.add(new DateTick(date, timeFormat.format(date), TextAnchor.TOP_CENTER, TextAnchor.CENTER, 0.0));
        }
        
        if (total == 30) {
        	Date date = this.dataset.getXDate(0, 0);
            result.add(new DateTick(date, timeFormat.format(date), TextAnchor.TOP_CENTER, TextAnchor.CENTER, 0.0));
        }
    	
    	return result.size() > 0 ? result: null;
    }
    
    public void createGUI() {
        SegmentedTimeline timeline = new SegmentedTimeline(SegmentedTimeline.DAY_SEGMENT_SIZE, 1, 0);
        visibleRangeModel = new ETChartVisibleRangeModel(11, 144, 4);
        
        domainAxisDate = new CustomizationDateAxis(visibleRangeModel, null, IQClient.timeZone_GMT8, Locale.getDefault(), this.isTV_Mode3) {
        	public List refreshTicks(Graphics2D g2, AxisState state, Rectangle2D dataArea, RectangleEdge edge) {
        		List list = null;
        		if(filterChartDatabyCalDays > 0){
        			List list_temp = AbstractChartGUI.this.refreshTicksHorizontal();
        			if(list_temp != null && list_temp.size() > 0){
        				list = list_temp;
        			}
        		}
        		
        		if(list == null){
        			list = super.refreshTicks(g2, state, dataArea, edge);
        		}
        		
        		return list;
        	}
        };
        
        this.domainAxisDate.setTimeline(timeline);
        domainAxisDate.setDataset(dataset);
        domainAxisDate.setDateFormatOverride(ETChartUtil.getDateFormat_GMT8("dd/MM"));
        initDomainAxisCoordinate();

        rangeAxis = new ETNumberAxis();
        rangeAxis.setAutoRangeIncludesZero(false);
        mainPlot = ETChartUtil.createCandlestickPlot(dataset, domainAxisDate, rangeAxis);
        ((ETXYPlot) mainPlot).setOrigPreferedImageLocation(25, 10, false);
        ((ETXYPlot) mainPlot).setOrigPreferedSize(715, 284, false);
        ((ETXYPlot) mainPlot).setBackgroundLogoImage(ResManager.getIcon("ChartScreenLogo").getImage());
        mainPlot.setRangeAxisLocation(AxisLocation.TOP_OR_RIGHT);

        if (isMiniChart) {
            combinedPlot = new ETCombinedDomainXYPlot(domainAxisDate, false);
        } else {
            combinedPlot = new ETCombinedDomainXYPlot(domainAxisDate, true);
        }
        combinedPlot.setGap(combinePlotGap);
        combinedPlot.setDomainGridlinesVisible(true);
        combinedPlot.setRangeGridlinesVisible(true);
        combinedPlot.add(mainPlot);
        combinedPlot.setOrientation(PlotOrientation.VERTICAL);
        combinedPlot.setBackgroundPaint(null);
        combinedPlot.setWeight(10);
        AxisSpace domainSpace = new AxisSpace();
        domainSpace.setLeft(6);
        domainSpace.setRight(55);
        this.combinedPlot.setFixedRangeAxisSpace(domainSpace);
        domainSpace = new AxisSpace();
        domainSpace.setBottom(6);
        combinedPlot.setFixedDomainAxisSpace(domainSpace);

        chart = new JFreeChart("", JFreeChart.DEFAULT_TITLE_FONT, this.combinedPlot, false);
        chart.getTitle().setFont(new Font("Arial", Font.PLAIN, 8));
        chart.setNotify(false);

        chartPanel = new ETChartPanel(chart, this.isTV_Mode3());
        chartPanel.setColorConfig(this.colorConfig);
        chartPanel.setRangeZoomable(false);
        chartPanel.setMaximumDrawWidth(20480);
        chartPanel.setMaximumDrawHeight(15360);
        chartPanel.setMinimumDrawWidth(10);
        chartPanel.setMinimumDrawHeight(1);
        chartPanel.setBackground(null);

        scrollBar = new JScrollBar();
        scrollBar.setModel(this.visibleRangeModel.getScrollBarModel());
        scrollBar.setOrientation(JScrollBar.HORIZONTAL);
        scrollBar.setUnitIncrement(1);
        scrollBar.addAdjustmentListener(new AdjustmentListener() {
            public void adjustmentValueChanged(AdjustmentEvent e) {
                if (!visibleRangeModel.isSetByProgram()) {
                    visibleRangeModel.scrolledScrollBar();
                }
            }
        });
        if (this.isMiniChart) {
            info.clearthought.layout.TableLayout tableLayout = new info.clearthought.layout.TableLayout(new double[][] {
                    { TableLayout.FILL }, { TableLayout.FILL } });
            this.setLayout(tableLayout);
        } else {
            com.etnet.ui.layout.TableLayout tableLayout = new com.etnet.ui.layout.TableLayout(new double[][] {
                    { TableLayout.FILL }, { TableLayout.FILL } });
            this.setLayout(tableLayout);
        }
        this.add(chartPanel, "0,0");
        this.repaintChart();
    }

    public void setEndDummyItemCount(int endDummyItemCount) {
        this.visibleRangeModel.setEndDummyItemCount(endDummyItemCount);
    }

    public void setPreferedVisibleCount(int preferedVisibleCount) {
        this.visibleRangeModel.setPreferedVisibleCount(preferedVisibleCount);
    }

    private void initDomainAxisCoordinate() {
        Date startDate = new Date();
        Date endDate = ETChartUtil.getDateAfterWithoutWeekend(startDate, this.visibleRangeModel
                .getPreferedVisibleCount());
        RegularTimePeriod start = ETChartUtil.convertDateToTimePeriod(startDate);
        RegularTimePeriod end = ETChartUtil.convertDateToTimePeriod(endDate);
        this.domainAxisDate.setRange(start.getStart(), end.getStart());
    }

    public synchronized void fireVisibleRangeChanged(boolean isUpdate, ETCombinedDomainXYPlot combinedPlot) {
        if (this.dataset == null || this.dataset.getItemCount(0) < 1) {
            domainAxisDate.setRange(1, 2);
            return;
        }
        setRangeProperties(isUpdate, combinedPlot);
        int visibleStart = visibleRangeModel.getVisibleStart();
        int visibleEnd = visibleRangeModel.getVisibleEnd();
        int realtotalEnd = dataset.getItemCount(0) - 1;

        SegmentedTimeline timeline = (SegmentedTimeline) domainAxisDate.getTimeline();
        int endDummyCount = 0;
        Date visibleStartValue = this.dataset.getXDate(0, visibleStart);
        Date visibleEndValue = null;
        if (visibleEnd <= realtotalEnd) {
            visibleEndValue = this.dataset.getXDate(0, visibleEnd);
        } else {
            visibleEndValue = this.dataset.getXDate(0, realtotalEnd);
            endDummyCount = visibleEnd - realtotalEnd;
        }

        long startValue = (long) domainAxisDate.getRange().getLowerBound();
        long endValue = (long) domainAxisDate.getRange().getUpperBound();

        UtilParameter para = new UtilParameter();
        para.setChartPanel(chartPanel);
        para.setEndDummyCount(endDummyCount);
        para.setTimeline(timeline);
        para.setVisibleEndValue(visibleEndValue);
        para.setVisibleStartValue(visibleStartValue);
        startValue = ChartDataUtil.createStartValue(this.timeType, para);
        endValue = ChartDataUtil.createEndValue(this.timeType, para);

        if (startValue == 0 || endValue == 0) {
            return;
        }
        domainAxisDate.setRange(startValue, endValue);
        if (combinedPlot.getMainPlot().getRangeAxis(20) != null) {
            combinedPlot.getMainPlot().getRangeAxis(20).configure();
        }
        repaintChart();
    }

    protected void fireRangeChanged(Date newChartVisibleStart, Date newChartVisibleEnd) {
        if (newChartVisibleStart == null || newChartVisibleEnd == null)
            return;
        RegularTimePeriod start = ETChartUtil.convertDateToDayTime(newChartVisibleStart);

        RegularTimePeriod end = ETChartUtil.convertDateToDayTime(newChartVisibleEnd);
        if (start == null || end == null)
            return;
        if (start.getFirstMillisecond() >= end.getFirstMillisecond())
            return;
        this.domainAxisDate.setRange(start.getStart(), end.getStart());
    }

    public JScrollBar getScrollBar() {
        return scrollBar;
    }

    public void setHowManyScaleInScreen(int howManyScaleInScreen) {
        this.howManyScaleInScreen = howManyScaleInScreen;
    }

    protected void setRangeProperties(boolean isUpdate, ETCombinedDomainXYPlot combinedPlot) {
        int visibleCount = visibleRangeModel.getVisibleCount();
        ETXYPlot mainplot = (ETXYPlot) combinedPlot.getSubplots().get(0);
        mainplot.clearDomainMarkers();

        if (this.dataset == null || visibleCount < visibleRangeModel.getMinimumVisibleCount()) {
            repaintChart();
            return;
        }
        int howManyCandleShowAScale = visibleCount / howManyScaleInScreen;
        howManyCandleShowAScale = (int) (howManyCandleShowAScale / this.ratio);
        howManyCandleShowAScale = howManyCandleShowAScale < 1 ? 1 : howManyCandleShowAScale;
        IncludedTimeLine timeline = (IncludedTimeLine) domainAxisDate.getTimeline();
        DateTickUnit dateTickUnit = ChartDataUtil.createDateTickUnit(this.timeType, timeline, howManyCandleShowAScale);
        domainAxisDate.setTickUnit(dateTickUnit);
        if (isDrawMarker) {
            int totalCount = this.dataset.getItemCount(0);
            if (totalCount <= 0) {
                return;
            }
            Font oldFont = ResManager.getFont("TVBChartYearFont");
            Font newFont = new Font(oldFont.getFamily(), oldFont.getStyle(), (int) (oldFont.getSize() * this.ratio));
            long tempLastDate = (long) this.dataset.getXValue(0, 0);
            for (int i = 0; i < totalCount; i++) {
                long curDate = (long) this.dataset.getXValue(0, i);
                boolean result = ChartDataUtil.isSameTimeQuantumByTimeType(timeType, curDate, tempLastDate);
                tempLastDate = curDate;
                if (!result) {
                    double millis = ChartDataUtil.getMillis(this.timeType, this.dataset, i);
                    ValueMarker originalEnd = ChartDataUtil.createValueMarker(this.timeType, curDate, newFont, millis);
                    mainplot.addDomainMarker(0, originalEnd, Layer.BACKGROUND, false);
                }
            }
        }
    }

    public boolean isDrawMarker() {
        return isDrawMarker;
    }

    public void setDrawMarker(boolean isDrawMarker) {
        this.isDrawMarker = isDrawMarker;
    }

    public void setCombinePlotGap(double combinePlotGap) {
        this.combinePlotGap = combinePlotGap;
    }

    public void setTiToCombinedPlot(ETCombinedDomainXYPlot combinedPlot, List<String> tiList, Color tickLabelColor,
            Color bgColor, Color gridColor) {
        List<NumberAxis> numberAxis = new ArrayList<NumberAxis>();
        for (int i = 0; i < tiList.size(); i++) {
            NumberAxis rangeAxis = ChartDataUtil.createTIRangeAxis(TiParameterPanel.secondTiIdMap.get(tiList.get(i)));
            numberAxis.add(rangeAxis);
            if(rangeAxis instanceof ETNumberAxis){
            	((ETNumberAxis) rangeAxis).setLargeFont(combinedPlot.isLargeFontOnRangeAxis());
            }
        }
        addCombinedPlots(combinedPlot, numberAxis, tickLabelColor, bgColor, gridColor);
    }

    private void addCombinedPlots(ETCombinedDomainXYPlot combinedPlot, List<NumberAxis> numberAxisList,
            Color tickLabelColor, Color bgColor, Color gridColor) {
        List<XYPlot> plotList = new ArrayList<XYPlot>();
        for (int i = 0; i < numberAxisList.size(); i++) {
            XYDataset lineDataset1 = null;
            NumberAxis rangeAxis = numberAxisList.get(i);
            rangeAxis.setTickLabelPaint(tickLabelColor);
            Font lableFont = ResManager.getFont("ChartScreen.ChartContentFont");
            Font newFont = new Font(lableFont.getFamily(), lableFont.getStyle(), (int) Math.rint(lableFont.getSize()
                    * ratio));
            rangeAxis.setTickLabelFont(newFont);
            XYPlot subplot2 = ETChartUtil.createETLinePlot(lineDataset1, domainAxisDate, rangeAxis);
            subplot2.setBackgroundPaint(bgColor);
            subplot2.setRangeAxisLocation(AxisLocation.BOTTOM_OR_RIGHT);
            subplot2.setDomainGridlinesVisible(combinedPlot.isDomainGridlinesVisible());
            subplot2.setRangeGridlinesVisible(combinedPlot.isRangeGridlinesVisible());
            subplot2.setDomainGridlinePaint(gridColor);
            subplot2.setRangeGridlinePaint(gridColor);
            plotList.add(subplot2);
        }
        combinedPlot.replacePlot(plotList, 1, 4); // 4 is ti max number
        this.repaintChart();
    }

    public void setCombinedPlotNum(int num, boolean isMiddledDomainAxis, boolean isAverageDivid, Color tickLabelColor,
            Color bgColor, Color gridColor) {
        if (num < 0) {
            num = 0;
        }
        combinedPlot.setMiddledDomainAxis(isMiddledDomainAxis);
        List<NumberAxis> numberAxis = new ArrayList<NumberAxis>();
        for (int i = 0; i < num - 1; i++) {
            NumberAxis rangeAxis = new ETNumberAxis();
            numberAxis.add(rangeAxis);
        }
        addCombinedPlots(combinedPlot, numberAxis, tickLabelColor, bgColor, gridColor);
        if (isAverageDivid) {
            combinedPlot.getMainPlot().setWeight(1);
        }
    }

    public void repaintChart() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                chartPanel.getChart().setNotify(true);
                chartPanel.getChart().setNotify(false);
            }
        });
    }

    protected void removeOrigMouseListeners() {
        MouseListener[] origMouseListeners = (MouseListener[]) this.chartPanel.getListeners(MouseListener.class);
        for (int i = 0; i < origMouseListeners.length; i++) {
            this.chartPanel.removeMouseListener(origMouseListeners[i]);
        }
        MouseMotionListener[] origMouseMotionListeners = this.chartPanel.getMouseMotionListeners();
        for (int i = 0; i < origMouseMotionListeners.length; i++) {
            this.chartPanel.removeMouseMotionListener(origMouseMotionListeners[i]);
        }
    }

    public ETChartVisibleRangeModel getVisibleRangeModel() {
        return visibleRangeModel;
    }

    public ETChartPanel getChartPanel() {
        return chartPanel;
    }

    public DefaultHighLowDataset getDataset() {
        return dataset;
    }

    protected void setNumberAxisFormat(NumberAxis axis, double maxValue, String code) {
        NumberFormat format = format(maxValue, code);
        if (format != null) {
            axis.setNumberFormatOverride(format);
        }
    }

    protected NumberFormat format(double maxValue, String code) {
        NumberFormat format = null;
        if(code.startsWith("FOREX.")) {
        	format = new NumberValueFormat("#0.0000");
        } else {
            format = format(maxValue);
        }
        
        return format;
    }
    
    protected void setNumberAxisFormat(NumberAxis axis, double maxValue) {
        NumberFormat format = format(maxValue);
        if (format != null) {
            axis.setNumberFormatOverride(format);
        }
    }
    
    protected NumberFormat format(double maxValue) {
        NumberFormat format = null;
        if (maxValue < 10) {
            format = new NumberValueFormat("#0.000");
        } else if (maxValue < 100) {
            format = new NumberValueFormat("#0.00");
        } else if (maxValue < 1000) {
            format = new NumberValueFormat("#0.00");
        } else if (maxValue < 1000000) {
            format = new NumberValueFormat("#0");
        } else if (maxValue < 1000000000) {
            format = new NumberValueFormat("#0K");
        } else if (maxValue < 1000000000000.0) {
            format = new NumberValueFormat("#0M");
        } else {
            format = new NumberValueFormat("#0B");
        }
        return format;
    }
    @SuppressWarnings("unchecked")
    protected void clearOldOperation(ETCombinedDomainXYPlot combinedPlot) {
        List plots = combinedPlot.getSubplots();
        for (int i = 0; i < plots.size(); i++) {
            ETXYPlot subPlot = (ETXYPlot) plots.get(i);
            subPlot.setRangeCrosshairLabelVisible(false);
            subPlot.setDomainCrosshairVisible(false);
            subPlot.setRangeCrosshairVisible(false);
            subPlot.setDomainCrosshairValue(-1);
        }
        combinedPlot.setShareDomainCrosshair(false);
        this.chartPanel.setHorizontalAxisTrace(false);
        this.chartPanel.setLevelLineView(null);
        this.repaintChart();
    }

    @SuppressWarnings("unchecked")
    public synchronized void clearData() {
        ETXYPlot mainplot = (ETXYPlot) combinedPlot.getSubplots().get(0);
        mainplot.clearDomainMarkers();

        List plots = this.combinedPlot.getSubplots();
        for (int i = 0; i < plots.size(); i++) {
            ETXYPlot subPlot = (ETXYPlot) plots.get(i);
            subPlot.setDomainCrosshairValue(0);
            subPlot.setRangeCrosshairValue(0);
        }

        for (int i = 0; i < this.combinedPlot.getSubplots().size(); i++) {
            XYPlot subplot = (XYPlot) this.combinedPlot.getSubplots().get(i);
            if (subplot != null) {
                for (int j = 0; j < subplot.getDatasetCount(); j++)
                    subplot.setDataset(j, null);
            }
        }
        ((CustomizationDateAxis) this.domainAxisDate).clear();
        this.repaintChart();
    }

    public void setChartBackground(Color color) {
        chartPanel.setBackground(color);
    }

    public void setColor() {
    }

    public void setFont() {
        chartPanel.setFont();
    }

    public void setRatio(double ratio, double xRatio, double yRatio) {
        if (ratio == this.ratio && this.xRatio == xRatio && this.yRatio == yRatio) {
            return;
        }
        this.ratio = ratio;
        this.xRatio = xRatio;
        this.yRatio = yRatio;
        combinedPlot.setGap(combinePlotGap * ratio);
        combinedPlot.setRatio(ratio, xRatio, yRatio);
    }

    protected void resizeFont(Font tickLabelFont, Font lableFont, Font dateXFont) {
        newTickLabelFont = new Font(tickLabelFont.getFamily(), tickLabelFont.getStyle(), (int) Math.rint(tickLabelFont
                .getSize()
                * ratio));
        Font secondRowFont = new Font(dateXFont.getName(), dateXFont.getStyle(), (int) Math.rint(ratio
                * dateXFont.getSize()));
        newLabelFont = new Font(lableFont.getFamily(), lableFont.getStyle(), (int) Math.rint(lableFont.getSize()
                * ratio));
        for (int i = 0; i < this.combinedPlot.getSubplots().size(); i++) {
            XYPlot subplot = (XYPlot) this.combinedPlot.getSubplots().get(i);
            if (subplot != null) {
                int rangeAxisCount = subplot.getRangeAxisCount();
                for (int j = 0; j < rangeAxisCount; j++) {
                    if (subplot.getRangeAxis(j) != null) {
                        subplot.getRangeAxis(j).setTickLabelFont(newTickLabelFont);
                        subplot.getRangeAxis(j).setLabelFont(newLabelFont);
                    }
                }
            }
        }
        if (this.combinedPlot.getDomainAxis() != null) {
            this.combinedPlot.getDomainAxis().setTickLabelFont(newTickLabelFont);
            ((CustomizationDateAxis) this.domainAxisDate).setYearFont(secondRowFont);
        }
    }

    protected void resizeFont(Font tickLabelFont_X, Font lableFont, Font secondFont, Font tickLabelFont_Y) {

    	
        Font newTickLabelFont_Y = new Font(tickLabelFont_Y.getFamily(), tickLabelFont_Y.getStyle(), (int) Math.rint(tickLabelFont_Y
                .getSize() * ratio));
        
        Font newTickLabelFont_X = new Font(tickLabelFont_X.getFamily(), tickLabelFont_X.getStyle(), (int) Math.rint(tickLabelFont_X
                .getSize() * ratio));
        
        Font secondRowFont = new Font(secondFont.getName(), secondFont.getStyle(), (int) Math.rint(ratio
                * secondFont.getSize()));
        
        newLabelFont = new Font(lableFont.getFamily(), lableFont.getStyle(), (int) Math.rint(lableFont.getSize()
                * ratio));
        
    	Font closePriceFont = new Font(newTickLabelFont_Y.getFamily(), Font.BOLD, (int)(newTickLabelFont_Y.getSize() * 1.2));
    	
    	//yAxis.setClosePriceFont(closePriceFont);
        for (int i = 0; i < this.combinedPlot.getSubplots().size(); i++) {
            XYPlot subplot = (XYPlot) this.combinedPlot.getSubplots().get(i);
            if (subplot != null) {
                int rangeAxisCount = subplot.getRangeAxisCount();
                for (int j = 0; j < rangeAxisCount; j++) {
                    if (subplot.getRangeAxis(j) != null) {
                        subplot.getRangeAxis(j).setTickLabelFont(newTickLabelFont_Y);
                        subplot.getRangeAxis(j).setLabelFont(newLabelFont);
                        if(j == 0) {  // main Plot
                        	subplot.getRangeAxis(j).setClosePriceFont(closePriceFont);
                        }
                    }
                }
            }
        }
        
        if (this.combinedPlot.getDomainAxis() != null) {
            this.combinedPlot.getDomainAxis().setTickLabelFont(newTickLabelFont_X);
            ((CustomizationDateAxis) this.domainAxisDate).setYearFont(secondRowFont);
        }
    }
}
