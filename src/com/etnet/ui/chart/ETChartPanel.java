package com.etnet.ui.chart;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Paint;
import java.awt.Point;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.AdjustmentEvent;
import java.awt.event.AdjustmentListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollBar;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.plaf.basic.BasicComboBoxUI;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.annotations.AbstractXYAnnotation;
import org.jfree.chart.annotations.XYLineAnnotation;
import org.jfree.chart.annotations.XYTextAnnotation;
import org.jfree.chart.axis.AxisLocation;
import org.jfree.chart.axis.AxisSpace;
import org.jfree.chart.axis.AxisState;
import org.jfree.chart.axis.DateTick;
import org.jfree.chart.axis.DateTickUnit;
import org.jfree.chart.axis.DateTickUnitType;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.NumberTick;
import org.jfree.chart.axis.NumberTickUnit;
import org.jfree.chart.axis.SegmentedTimeline;
import org.jfree.chart.axis.Tick;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.entity.ChartEntity;
import org.jfree.chart.entity.EntityCollection;
import org.jfree.chart.entity.XYAnnotationEntity;
import org.jfree.chart.plot.ETCombinedDomainXYPlot;
import org.jfree.chart.plot.ETXYPlot;
import org.jfree.chart.plot.Marker;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.PlotRenderingInfo;
import org.jfree.chart.plot.ValueMarker;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.plot.component.ButtonEntity;
import org.jfree.chart.plot.component.ChartButton;
import org.jfree.chart.renderer.xy.CandlestickRenderer;
import org.jfree.chart.renderer.xy.ETXYBarRenderer;
import org.jfree.chart.renderer.xy.StandardXYItemRenderer;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.Range;
import org.jfree.data.general.DatasetUtilities;
import org.jfree.data.time.Day;
import org.jfree.data.time.Millisecond;
import org.jfree.data.time.RegularTimePeriod;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;
import org.jfree.data.time.TimeSeriesDataItem;
import org.jfree.data.xy.DefaultHighLowDataset;
import org.jfree.data.xy.OHLCDataset;
import org.jfree.data.xy.XYDataset;
import org.jfree.date.DateUtilities;
import org.jfree.text.TextUtilities;
import org.jfree.ui.Layer;
import org.jfree.ui.RectangleAnchor;
import org.jfree.ui.RectangleEdge;
import org.jfree.ui.RectangleInsets;
import org.jfree.ui.TextAnchor;
import org.jfree.util.ObjectUtilities;
import org.jfree.util.ShapeUtilities;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.commandcontroller.CommandController;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartComparison;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainMap;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainStruct;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartTIMap;
import com.etnet.storage.struct.fieldstruct.chartstruct.TILineMap;
import com.etnet.storage.struct.fieldstruct.chartstruct.tilinestruct.TiPointStruct;
import com.etnet.storage.structformatter.chartformatter.grouping.GroupingController;
import com.etnet.ti.TiCalculator;
import com.etnet.ti.TiChandler;
import com.etnet.ti.TiParameter;
import com.etnet.ti.BBollCalculator.BBollParameter;
import com.etnet.ti.BWCalculator.BWParameter;
import com.etnet.ti.DmiCalculator.DmiParameter;
import com.etnet.ti.EnvCalculator.EnvParameter;
import com.etnet.ti.MacdCalculator.MacdParameter;
import com.etnet.ti.MomCalculator.MomParameter;
import com.etnet.ti.ObvCalculator.ObvParameter;
import com.etnet.ti.PBCalculator.PBParameter;
import com.etnet.ti.RocCalculator.RocParameter;
import com.etnet.ti.SarCalculator.SarParameter;
import com.etnet.ti.SmaCalculator.MaParameter;
import com.etnet.ti.SriCalculator.SriParameter;
import com.etnet.ti.StcCalculator.StcParameter;
import com.etnet.ti.VolCalculator.VolParameter;
import com.etnet.ti.WilliamCalcultor.WillianParameter;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.commchart.panel.ResizeInterface;
import com.etnet.ui.chart.commchart.panel.composite.components.CustomizationDateAxis;
import com.etnet.ui.chart.compare.IQCompareChartController;
import com.etnet.ui.chart.compare.IQCompareChartController.ChartModel;
import com.etnet.ui.chart.drawtools.FloatTextEditor;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.chart.resource.SystemProperty;
import com.etnet.ui.chart.util.OHLCLockDataFinder;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.cookie.CookieManager;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.PrintUtilities;

public class ETChartPanel extends JPanel implements ActionListener, KeyListener, ResizeInterface {

    private static final long serialVersionUID = 1L;

    boolean hasNewData = false;

    private String title;
    private ChartPanel chartPanel;
    private ETCombinedDomainXYPlot combinedPlot = null;
    private CustomizationDateAxis domainAxisDate;
    private XYPlot emptyPlot = new XYPlot();
    private XYPlot comparisonPlot = null;
    JPanel topToolPane;
    JPanel chartInfoPane = new JPanel();
    JPanel bodyPane = new JPanel();
    JLabel chartInfoChartTypeLabel = new JLabel();
    JComboBox chartInfoTypeComboBox = null;
    JLabel chartInfoTimeLabel = new JLabel();
    JLabel chartInfoOTipLabel = new JLabel();
    JLabel chartInfoOLabel = new JLabel();
    JLabel chartInfoCTipLabel = new JLabel();
    JLabel chartInfoCLabel = new JLabel();
    JLabel chartInfoHTipLabel = new JLabel();
    JLabel chartInfoHLabel = new JLabel();
    JLabel chartInfoLTipLabel = new JLabel();
    JLabel chartInfoLLabel = new JLabel();
    static SimpleDateFormat timeFormat = getDateFormat("dd/MM/yyyy HH:mm");
    static SimpleDateFormat dateFormat = getDateFormat("dd/MM/yyyy");
    SimpleDateFormat curTimeFormat = timeFormat;
    DecimalFormat nf = new DecimalFormat("#0.000");
    DecimalFormat nf1 = new DecimalFormat("#0.00000");
    DecimalFormat nf2 = new DecimalFormat("#0.00");
    DecimalFormat nf3 = new DecimalFormat("#0");
    DecimalFormat nf4 = new DecimalFormat("##,###");
    DecimalFormat dateNumberFormat = new DecimalFormat("#00");
    Map<String, String> tiLineNameLastTrandionTime = new HashMap<String, String>();

    ButtonGroup operateBtnGroup = new ButtonGroup();
    ButtonGroup timeTypeBtnGroup = new ButtonGroup();
    ButtonGroup styleBtnGroup = new ButtonGroup();

    private MouseListener[] origMouseListeners;
    private MouseAdapter mouseListener;
    private MouseMotionListener[] origMouseMotionListeners;

    private DefaultHighLowDataset dataset;
    private DefaultHighLowDataset datasetForRefreshTiColor;

    public static final String TYPE_1_MIN = "1 minute chart";
    public static final String TYPE_3_MIN = "3 minute chart";
    public static final String TYPE_5_MIN = "5 minute chart";
    public static final String TYPE_10_MIN = "10 minute chart";
    public static final String TYPE_15_MIN = "15 minute chart";
    public static final String TYPE_30_MIN = "30 minute chart";
    public static final String TYPE_60_MIN = "60 minute chart";
    public static final String TYPE_DAILY = "daily chart";
    public static final String TYPE_WEEKLY = "weekly chart";
    public static final String TYPE_MONTHLY = "monthly chart";
    public static final String TYPE_TICK = "Tick chart";
    private String chartType;

    public static final String CANDLESTICK_RENDERER = "candlestick renderer";
    public static final String HIGH_LOW_RENDERER = "high low renderer";
    public static final String LINE_RENDERER = "line renderer";
    public static final String AREA_RENDERER = "area renderer";
    private String chartRendererType;

    public static final String NORMAL_MODE = "normal mode";
    public static final String COMPARISON_MODE = "comparison mode";
    private String chartMode = NORMAL_MODE;

    private Set<Marker> MarkerSet = new HashSet<Marker>();
    /* key: plot order; Value: the ti names in the plot */
    Map<Integer, List<String>> index2TIsMap;
    List<ChartComparison> ComparisonList = new ArrayList<ChartComparison>(5);
    public IQChartScreen parent;
    private int currentSel = -1;
    int[] fib_retra = { -1, -1, -1, -1 };
    double[] fib_para = { 0.236, 0.382, 0.5, 0.618, 0.764 };
    double[] fib_value = { -1, -1, -1, -1, -1 };
    double fib_xstart = 0.0;
    double fib_ystart = 0.0;
    double fib_yend = 0.0;
    double[] fib_para_proje = { 0.618, 1, 1.236, 1.382, 1.618 };
    int[] fib_proje = { -1, -1, -1 };
    double[] fib_proje_value = { -1, -1, -1 };
    int proje_order = 0;
    double fib_proje_xstart = 0.0;
    private Set<XYLineAnnotation> RetraLineAnnSet = new HashSet<XYLineAnnotation>();
    private Set<XYLineAnnotation> ProjeLineAnnSet = new HashSet<XYLineAnnotation>();
    ArrayList Projepoints = new ArrayList();
    ArrayList Retrapoints = new ArrayList();
    int[] fib_arcs_xpoint = { -1, -1, -1 };
    int[] fib_arcs_ypoint = { -1, -1, -1 };
    double[] fib_arcs_xvalue = { -1, -1 };
    double[] fib_arcs_yvalue = { -1, -1 };
    XYLineAnnotation arcs_ann = null;
    double[] fib_para_arcs = { 0.236, 0.382, 0.5, 0.618, 0.764 };
    int[] fib_arcs_drawxpoint = { -1, -1, -1 };
    int[] fib_arcs_drawypoint = { -1, -1, -1 };
    int[] fib_arcs_size = { -1, -1, -1 };
    double[] fib_fans_xvalue = { -1, -1 };
    double[] fib_fans_yvalue = { -1, -1 };
    XYLineAnnotation fans_ann = null;
    double[] fib_para_fans = { 0.236, 0.382, 0.5, 0.618, 0.764 };
    int fib_time = -1;
    private Set<Marker> TimeMarkerSet = new HashSet<Marker>();
    boolean bUpArc = true;
    private Set<XYLineAnnotation> FansLineAnnSet = new HashSet<XYLineAnnotation>();
    public boolean bUseMap = false;

    // MainJFrame frame = new MainJFrame();
    DataModel dataModel4ChartConfig;
    public int codetype = 0;// 0--stock,1--future,2--index,3-future nextmonth
    private Double maxValue = 0.0;
    public Set<String> currenCodeSet = new HashSet<String>();
    public String currentCode = "";
    public Set<String> fieldSet = Collections.synchronizedSet(new HashSet<String>());
    public String field = "I100";
    public List<String> AddTiList = new ArrayList<String>(4);
    public List<String> MainTiList = new ArrayList<String>(3);
    public List<String> backupMainTiList = new ArrayList<String>(3);
    Map<String, TimeSeriesCollection> Tidatamap = Collections
            .synchronizedMap(new HashMap<String, TimeSeriesCollection>());
    Map<String, Double> mapValue = Collections.synchronizedMap(new HashMap<String, Double>());
    Map<String, Integer> mapToCount = Collections.synchronizedMap(new HashMap<String, Integer>());
    String realyTime = "";
    volatile boolean isDuringUpdate = false;
    volatile boolean isNeedUpdate = false;
    boolean isFirstUpdate = true;
    boolean bInTask = false;
    public List<Date> ComTimeList = new ArrayList<Date>();
    public String FutureRealCode = "";
    public boolean bContinue = false;// control whether timer continue;
    final double zoomOutRange = 1.0d + 0.25d;// for zoomVisibleRange function
    final double zoomInRange = 1.0d / zoomOutRange;

    private Image bgLogoImageDark = null;// getImageIcon("resource/images/dark/Chart_logo.gif").getImage();
    private Image bgLogoImageStandard = null;// getImageIcon("resource/images/chart/Chart_logo.gif").getImage();

    private String dateNotMatchesMessage = ResManager.getText("chart.Date_not_matches");// maybe not used
    private String datePastMessage = ResManager.getText("chart.Date_between");// maybe not used
    private String enddate_before_startDateMessage = ResManager.getText("chart.Enddate_before_startDate");
    private String timeComparisonTip = ResManager.getText("chart.TimeComparisonTip");
    private Font cnFont = ResManager.getFont("EtChartPanel.cnFont");
    private String typeComparisonTip = ResManager.getText("chart.typeComparisonTip");
    private String comparisonPercentageBtnTip = ResManager.getText("chart.comparisonPercentageBtnTip");
    private String comparisonPriceBtnTip = ResManager.getText("chart.comparisonPriceBtnTip");
    private ChartData chartData = null;
    
    Font chartTitleFont =  new Font("Arial", Font.PLAIN, (int)(8 * IQController.monitorRatio));
    
    
    Line2D line = new Line2D.Float(0, 0, 0, 0);

    private static final Stroke annotationStroke = new BasicStroke(1f);
    // private static final Stroke thinStroke = new BasicStroke(1f);  // Change by Rocky 
    
//    private static final Stroke thinStroke4TiLine = new BasicStroke(Float.parseFloat(ResManager.getText("thinStroke4TiLine",  ResManager.ENG)));
//    private static final Stroke thickStroke4TiLine = new BasicStroke(Float.parseFloat(ResManager.getText("thickStroke4TiLine", ResManager.ENG)));

    private static final Stroke thinStroke4TiLine = new BasicStroke(0.9f);
    private static final Stroke thickStroke4TiLine = new BasicStroke(1.2f);
    
    private static Stroke stroke4TiLine = thinStroke4TiLine;
    
	private static final Stroke TVBStroke = new BasicStroke(Float.parseFloat(ResManager.getText("TVB_Stroker")));
    private static final int parallel2DGap = 8;

    private Rectangle2D zoomArea;
    private boolean isDuringDraw = false;
    private XYPlot curEditPlot;
    Rectangle2D drawArea;
    private AbstractXYAnnotation pointAnnotation;
    private boolean moveStartPoint = false;
    private boolean moveEndPoint = false;
    private boolean moveParallelSecond = false;
    private int x1, y1, x2, y2, offsetX, offsetY, moveX, moveY;
    private boolean isHighlight;
    private int drawType = 0;// 0->line, 1->trendLine, 2->para line, 3->textbox;

	public void setThickStroke4TiLine(Boolean isThickStroke4TiLine) {
		//ETChartPanel.thinStroke4TiLine = thinStroke4TiLine;
		this.chartPanel.getChart().setNotify(false);
		
		if(isThickStroke4TiLine != null && isThickStroke4TiLine) {
			ETChartPanel.stroke4TiLine = ETChartPanel.thickStroke4TiLine;
			// ETChartPanel.stroke4TiLine = new BasicStroke(1.2f);
		}else {
			ETChartPanel.stroke4TiLine = ETChartPanel.thinStroke4TiLine;
		}
		
		if(isThickStroke4TiLine!= null ) {
			SystemProperty.getDefaultModel().setBoldTILine(isThickStroke4TiLine);
		}
		
		this.chartPanel.getChart().setNotify(true);
	}
	
    ActionListener timerAction = new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            if (hasNewData && !bInTask) {
                hasNewData = false;
                bInTask = true;
                try {
                    refresh();
                } catch (Exception exception) {
                    bInTask = false;
                }
                bInTask = false;
            }
        }
    };
    private javax.swing.Timer timer = new javax.swing.Timer(1000, timerAction);

    public void stopTimer() {
        if (timer.isRunning()) {
            timer.stop();
        }
    }

    public synchronized void refresh() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                refresh_AWT_Thread();
            }
        });
    }

    public void refresh_AWT_Thread() {
        if (this.isChartMode(COMPARISON_MODE))
            return;
        if (parent == null || parent.iqStorageController == null)
            return;
        ChartData chartTiData = this.chartData;
        if (chartTiData == null) {
            if (this.compareChartController.isThisModel(ChartModel.COMPARE)) {
                this.compareChartController.refreshData();
            }
            return;
        }
        if (chartTiData.getDisTI() || this.dataset == null || this.dataset.getItemCount(0) <= 0) {
            boolean notify = this.combinedPlot.isNotify();
            this.combinedPlot.setNotify(false);
            Map<String, ChartTIMap> chartTIMap = chartTiData.getWholeTiMap();
            ChartMainMap chartMainMap = chartTiData.getMainMap();
            if (this.compareChartController.isThisModel(ChartModel.COMPARE)) {
                this.compareChartController.refreshData();
                if (Util.getDisCode(chartTiData.getStockStock()).equals(Util.getDisCode(this.getCurrentCode()))) {
                    this.datasetForRefreshTiColor = this.compareChartController.getMainCodeOriginDataset();
                    createTIDataset(chartTIMap);
                }
            } else {
                createDataset4OHLCFromScreen(chartMainMap, chartTiData.getRealtime4LastRecord());
                this.datasetForRefreshTiColor = this.dataset;
                createTIDataset(chartTIMap);
            }
            this.combinedPlot.setNotify(true);
            // remove this line to fixed 3 tabs cann't update at the same time, in the same chart time type
            // chartTiData.setDisTI(false);
        }

        // this.isFirstUpdate = true;
        this.bInTask = false;
    }

    // init a default view
    public ETChartPanel(String title, IQChartScreen parent, DefaultHighLowDataset dataset) {
        setColor();
        index2TIsMap = Collections.synchronizedMap(new HashMap<Integer, List<String>>());
        this.title = title;
        this.dataset = dataset;
        this.parent = parent;

        viewType = IQChartScreen.VIEW_TYPE_NORMAL;
        if (this.parent != null) {
            viewType = this.parent.getViewType();
            if (isViewType(IQChartScreen.VIEW_TYPE_CHART_QUOTE)) {
                visibleRangeModel = new ETChartVisibleRangeModel(10, 125, 3);
            } else if (isViewType(IQChartScreen.VIEW_TYPE_HALF_VERTICAL)) {
                visibleRangeModel = new ETChartVisibleRangeModel(10, 85, 3);
            }
        }
        
        initGui(); //Rocky
        moreInit(); //Rocky
        
        
        this.initTVBDoubleAction();
        if (isViewType(IQChartScreen.VIEW_TYPE_NORMAL)) {
            this.initCompareChart();
        }
        this.setDataset(dataset, false);
        setChartType(TYPE_DAILY);
        setBackgroundLogoImage();
    }

    private void initCompareChart() {
        // compare chart;
        compareChartController = new IQCompareChartController(this, this.combinedPlot, this.parent);
    }

    public void destory() {
        this.parent = null;
        this.removeAll();
    }

    private int viewType;

    private TableLayout thisLayout;

    protected boolean isTVBModel = false;

    private IQCompareChartController compareChartController;

    private Font ohlcFont = new Font("Arial", Font.PLAIN, (int)(13*IQController.monitorRatio));
    //private static Font comboxFont = new Font("Arial", Font.BOLD, 12);
    private static Font comboxFont = ResManager.getFont("ChartScreen.comboxFont");
    

    public void setOhlcFont(Font ohlcFont) {
        this.ohlcFont = ohlcFont;
    }

    public boolean isViewType(int chartViewType) {
        return this.viewType == chartViewType;
    }

    public  double[] getNewColumnWidth(double[] baseColumnWidth, double ratio) {
        double[] newColumnWidth = new double[baseColumnWidth.length];
        
        for (int i = 0; i < baseColumnWidth.length; i++) {
        	if ( baseColumnWidth[i] > 20 ) {
        		newColumnWidth[i] = (int) (baseColumnWidth[i] * ratio);
        	} else {
        		newColumnWidth[i] = baseColumnWidth[i];
        	}
        }
        
        return newColumnWidth;

    }

    public void setTitleFont(){
    	
	    	if(this.chartPanel!= null && this.chartPanel.getChart()!= null){
		    	this.chartPanel.getChart().getTitle().setFont(new Font("Arial", Font.PLAIN, (int)(8 * IQController.monitorRatio))); // here not real set font, it used to keep space for

		    	if(isViewType(IQChartScreen.VIEW_TYPE_NORMAL)){
			    	double leftPadding  = 5 * IQController.monitorRatio;
			    	this.chartPanel.getChart().setPadding(new RectangleInsets(0.0, leftPadding, 0.0, 0.0));
		    	}
		    	
	    	}
	    	
    }
    
    private void initGui() {

    	if(isViewType(IQChartScreen.VIEW_TYPE_NORMAL)){
	        this.plotTipFont = new Font("Arial", Font.PLAIN, (int)(12 * IQController.monitorRatio));
	        this.tiTipFont = new Font("", Font.PLAIN, (int)(11 * IQController.monitorRatio));
    	}
    	
        this.domainAxisDate = new CustomizationDateAxis(null, IQClient.timeZone_GMT8, Locale.getDefault()) {
            public List refreshTicks(Graphics2D g2, AxisState state, Rectangle2D dataArea, RectangleEdge edge) {
                if (!isChartType(TYPE_TICK)) {
                    return super.refreshTicks(g2, state, dataArea, edge);
                }
                List result = super.refreshTicks(g2, state, dataArea, edge);
                if (result != null && existedTimeList != null && existedTimeList.size() > 0) {
                    Date firstTickDate = existedTimeList.get(0);
                    if (!getRange().contains(firstTickDate.getTime())) {
                        return result;
                    }
                    String firstTickLabel;
                    DateFormat formatter = getDateFormatOverride();
                    if (formatter != null) {
                        firstTickLabel = formatter.format(firstTickDate);
                    } else {
                        firstTickLabel = super.getTickUnit().dateToString(firstTickDate);
                    }
                    if (RectangleEdge.isTopOrBottom(edge)) {
                        TextAnchor anchor = null;
                        TextAnchor rotationAnchor = null;
                        double angle = 0.0;
                        if (isVerticalTickLabels()) {
                            anchor = TextAnchor.CENTER_RIGHT;
                            rotationAnchor = TextAnchor.CENTER_RIGHT;
                            if (edge == RectangleEdge.TOP) {
                                angle = Math.PI / 2.0;
                            } else {
                                angle = -Math.PI / 2.0;
                            }
                        } else {
                            if (edge == RectangleEdge.TOP) {
                                anchor = TextAnchor.BOTTOM_CENTER;
                                rotationAnchor = TextAnchor.BOTTOM_CENTER;
                            } else {
                                anchor = TextAnchor.TOP_CENTER;
                                rotationAnchor = TextAnchor.TOP_CENTER;
                            }
                        }

                        Tick firstTick = new DateTick(firstTickDate, firstTickLabel, anchor, rotationAnchor, angle);
                        result.add(0, firstTick);
                    } else if (RectangleEdge.isLeftOrRight(edge)) {
                        TextAnchor anchor = null;
                        TextAnchor rotationAnchor = null;
                        double angle = 0.0;
                        if (isVerticalTickLabels()) {
                            anchor = TextAnchor.BOTTOM_CENTER;
                            rotationAnchor = TextAnchor.BOTTOM_CENTER;
                            if (edge == RectangleEdge.LEFT) {
                                angle = -Math.PI / 2.0;
                            } else {
                                angle = Math.PI / 2.0;
                            }
                        } else {
                            if (edge == RectangleEdge.LEFT) {
                                anchor = TextAnchor.CENTER_RIGHT;
                                rotationAnchor = TextAnchor.CENTER_RIGHT;
                            } else {
                                anchor = TextAnchor.CENTER_LEFT;
                                rotationAnchor = TextAnchor.CENTER_LEFT;
                            }
                        }

                        Tick firstTick = new DateTick(firstTickDate, firstTickLabel, anchor, rotationAnchor, angle);
                        result.add(0, firstTick);
                    }
                }
                return result;
            }

            protected Date nextStandardDate(Date date, DateTickUnit unit) {
                if (isChartType(TYPE_TICK)) {
                    return super.nextStandardDate(date, unit);
                }
                if (existedTimeList == null || existedTimeList.size() == 0) {
                    return super.nextStandardDate(date, unit);
                } else {
                    return existedTimeList.get(0);
                }
            }
        };
        SegmentedTimeline timeline = new SegmentedTimeline(SegmentedTimeline.DAY_SEGMENT_SIZE, 1, 0);
        this.domainAxisDate.setTimeline(timeline);
        
//        this.domainAxisDate.setUpperMargin(0.3);
//        this.domainAxisDate.setLowerMargin(0.3);
        
        
        // init mainPlot
        Date startDate = new Date();
        Date endDate = ETChartUtil.getDateAfterWithoutWeekend(startDate, this.visibleRangeModel
                .getPreferedVisibleCount());
        RegularTimePeriod start = ETChartUtil.convertDateToTimePeriod(startDate);
        RegularTimePeriod end = ETChartUtil.convertDateToTimePeriod(endDate);

        this.domainAxisDate.setRange(start.getStart(), end.getStart());
        
       
        
        FixableUnitNumberAxis rangeAxis = new FixableUnitNumberAxis();
        rangeAxis.setAutoRangeIncludesZero(false);
        XYPlot mainPlot = ETChartUtil.createCandlestickPlot(dataset, domainAxisDate, rangeAxis);
        ((ETXYPlot) mainPlot).setOrigPreferedImageLocation(10, 10, false);
        ((ETXYPlot) mainPlot).setOrigPreferedSize(720, 340, false);
        ((ETXYPlot) mainPlot).setYPostion(30);
        mainPlot.setRangeAxisLocation(AxisLocation.TOP_OR_RIGHT);
        updateChartInfo(-1);
        mainPlot.setDomainGridlinePaint(gridLineColor);
        mainPlot.setRangeGridlinePaint(gridLineColor);

        // create chart
        this.combinedPlot = new ETCombinedDomainXYPlot(domainAxisDate);
        //this.combinedPlot.setGap(18d);
		//Dynamically calculate the height of subTitle
        this.combinedPlot.setGap(Util.getFontHeight(this.tiTipFont)); 
        //enlarge 4K Mon Ti Y-Axis distance from bottom edge
        if (IQController.monitorRatio > 1) {
            RectangleInsets inset = this.combinedPlot.getInsets();
            this.combinedPlot.setInsets(new RectangleInsets(inset.getTop(),inset.getLeft(),inset.getBottom()*2,inset.getRight()));
        } 
        
        this.combinedPlot.setDomainGridlinesVisible(true);
        this.combinedPlot.setRangeGridlinesVisible(true);
        this.combinedPlot.add(mainPlot);
        this.combinedPlot.setOrientation(PlotOrientation.VERTICAL);
        this.combinedPlot.setMinPlotHeight(43);

        AxisSpace domainSpace = new AxisSpace();
        domainSpace.setLeft(6);
        domainSpace.setRight(55);
        this.combinedPlot.setFixedRangeAxisSpace(domainSpace);

        JFreeChart chart = new JFreeChart("  ", JFreeChart.DEFAULT_TITLE_FONT, this.combinedPlot, false);// empty title
        chart.getTitle().setFont(chartTitleFont);
        // draw main plot info
        this.chartPanel = new ChartPanel(chart) {
            private static final long serialVersionUID = 1L;
            volatile boolean isDuringRepaint = false;
            volatile boolean isNeedRepaint = false;

            public void paintComponent(Graphics g) {
                if (isDuringRepaint) {
                    isNeedRepaint = true;
                    return;
                }
                isDuringRepaint = true;
                try {
                    super.paintComponent(g);
                    drawSubTiTitle(this, g);
                    drawSubPlotMarker(g);
                    if (StaticDataController.isAShareCode(currentCode)
                            && (isViewType(IQChartScreen.VIEW_TYPE_CHART_QUOTE) || isViewType(IQChartScreen.VIEW_TYPE_NORMAL))) {
                        drawAShareNotice(g, "(Unadjusted)", true);
                    }
                    if (compareChartController != null && compareChartController.isLeftShowUnadusted()) {
                        drawAShareNotice(g, "(Unadjusted)", false);
                    }
                    if (ETChartPanel.this.buttonRecordSelect != null
                            && ETChartPanel.this.buttonRecordSelect.isSelected()) {
                        drawRecordSelectorLine(g);
                    }
                    drawZoomArea((Graphics2D) g);
                    drawTmpAnnotation((Graphics2D) g.create());

                    Graphics2D g2 = (Graphics2D) g.create();
                    Iterator i = Projepoints.iterator();
                    while (i.hasNext()) {
                        Point p = (Point) i.next();
                        g2.setColor(Color.red);
                        g2.fillOval((int) p.x, (int) p.y, 5, 5);
                    }
                    Iterator i1 = Retrapoints.iterator();
                    while (i1.hasNext()) {
                        Point p = (Point) i1.next();
                        g2.setColor(Color.red);
                        g2.fillOval((int) p.x, (int) p.y, 5, 5);
                    }
                    if (fib_arcs_size[0] != -1) {
                        int endp = -180;
                        if (!bUpArc)
                            endp = 180;
                        g2.drawArc(fib_arcs_drawxpoint[0], fib_arcs_drawypoint[0], fib_arcs_size[0] * 2,
                                   fib_arcs_size[0] * 2, 0, endp);
                        g2.drawArc(fib_arcs_drawxpoint[1], fib_arcs_drawypoint[1], fib_arcs_size[1] * 2,
                                   fib_arcs_size[1] * 2, 0, endp);
                        g2.drawArc(fib_arcs_drawxpoint[2], fib_arcs_drawypoint[2], fib_arcs_size[2] * 2,
                                   fib_arcs_size[2] * 2, 0, endp);

                    }
                } catch (Exception e) {
                     System.err.println("draw.... catch exception");
                }
                isDuringRepaint = false;
                if (isNeedRepaint) {
                    isNeedRepaint = false;
                    repaint();
                }
            } //end of paintComponent.

            public void repaint() {
                if (isDuringRepaint) {
                    isNeedRepaint = true;
                    return;
                }
                super.repaint();
            }

            private void drawRecordSelectorLine(Graphics g) {
                if (!domainAxisDate.getRange().contains(verticalAxisTraceValue)) {
                    return;
                }
                Object[] mainPlotAndArea = getMainPlotAndArea();
                XYPlot mainPlot = (XYPlot) mainPlotAndArea[0];
                Rectangle2D mainPlotArea = (Rectangle2D) mainPlotAndArea[1];
                double value2d = domainAxisDate.valueToJava2D(verticalAxisTraceValue, mainPlotArea, mainPlot
                        .getDomainAxisEdge());
                value2d = Math.rint(value2d);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setXORMode(Color.orange);
                Line2D line = new Line2D.Double();
                setTitleFont();
                if (isChartMode(NORMAL_MODE)) {
                	
                    PlotRenderingInfo plotRenderingInfo = getChartRenderingInfo().getPlotInfo();
                    for (int i = 0; i < plotRenderingInfo.getSubplotCount(); i++) {
                        Rectangle2D area = plotRenderingInfo.getSubplotInfo(i).getDataArea();
                        line.setLine(value2d, area.getMinY(), value2d, area.getMaxY());
                        g2.setClip(area);
                        g2.draw(line);
                    }
                } else if (isChartMode(COMPARISON_MODE)) {
                    line.setLine(value2d, mainPlotArea.getMinY(), value2d, mainPlotArea.getMaxY());
                    g2.setClip(mainPlotArea);
                    g2.draw(line);
                }

                g2.setPaintMode();
            }
        };
        
        this.setTitleFont();
        
        RectangleInsets tmpPaddding = chart.getPadding();
        chart.setPadding(new RectangleInsets(tmpPaddding.getTop(), tmpPaddding.getLeft(), tmpPaddding.getBottom() + 2,
                tmpPaddding.getLeft()));
        this.chartPanel.setRangeZoomable(false);
        this.chartPanel.setMaximumDrawWidth(20480);
        this.chartPanel.setMaximumDrawHeight(15360);
        this.chartPanel.setMinimumDrawWidth(10);
        this.chartPanel.setMinimumDrawHeight(1);
        chart.setBackgroundPaint(null);
        this.combinedPlot.setBackgroundPaint(null);
        this.chartPanel.setBackground(null);

        this.setCurrentOperate(DEFAULT_STATE);

        topToolPane = createTopToolPane();

        Font TipFont = ohlcFont;
        if (!this.isViewType(IQChartScreen.VIEW_TYPE_NORMAL)) {
            TipFont = new Font("Arial", Font.PLAIN, 11);
        }
        chartInfoChartTypeLabel.setFont(TipFont);
        chartInfoTimeLabel.setFont(TipFont);
        chartInfoOTipLabel.setFont(TipFont);
        chartInfoHTipLabel.setFont(TipFont);
        chartInfoLTipLabel.setFont(TipFont);
        chartInfoCTipLabel.setFont(TipFont);
        chartInfoOLabel.setFont(TipFont);
        chartInfoHLabel.setFont(TipFont);
        chartInfoLLabel.setFont(TipFont);
        chartInfoCLabel.setFont(TipFont);

        chartInfoChartTypeLabel.setText("Daily Chart");
        chartInfoTimeLabel.setText("");
        chartInfoOTipLabel.setText("Op:");
        chartInfoHTipLabel.setText("Hi:");
        chartInfoLTipLabel.setText("Lo:");
        chartInfoCTipLabel.setText("Cl:");
        
        if (this.isViewType(IQChartScreen.VIEW_TYPE_NORMAL)) {
        	
//        	double[][] layout = new double[][] {
//                { 10, 50, 8, 105, 8, 23, 55, 10, 23, 55, 10, 23, 55, 10, 23, 55, TableLayout.FILL },
//                { TableLayout.FILL, 13 / 15d } };

        	double[][] layout = new double[][] {
                { 20, 50, 8, TableLayout.PREFERRED, 10, 23, 55, 10, 23, 55, 10, 23, 55, 10, 23, 55, TableLayout.FILL },
                { TableLayout.FILL, 13 / 15d } };

            layout[0] = this.getNewColumnWidth(layout[0], IQController.monitorRatio);
                
            chartInfoPane.setLayout(new TableLayout(layout));
            
        } else {//Type =4 ....
        	double[][] layout = new double[][] {
                { 15, 50, 8, 90, 8, 17, 45, 10, 15, 45, 10, 15, 45, 10, 15, 45, TableLayout.FILL },
                { TableLayout.FILL, 13 / 15d } };
                
            // layout[0] = this.getNewColumnWidth(layout[0], TableLayout.ratio);
            //layout[0][1] = 80;
            
            chartInfoPane.setLayout(new TableLayout(layout));
        }
        if (isViewType(IQChartScreen.VIEW_TYPE_QUARTER)) {
            chartInfoTypeComboBox = new JComboBox();
            chartInfoTypeComboBox.setFont(this.comboxFont); //Added by Rocky
            chartInfoTypeComboBox.setFocusable(false);
            BasicComboBoxUI plainComboBoxUi = new BasicComboBoxUI();
            chartInfoTypeComboBox.setUI(plainComboBoxUi);
            chartInfoTypeComboBox.addItem("5-Min");
            chartInfoTypeComboBox.addItem("Daily");
            chartInfoTypeComboBox.setSelectedIndex(0);
            chartInfoTypeComboBox.addItemListener(new ItemListener() {

                public void itemStateChanged(ItemEvent e) {
                    if (e.getStateChange() == ItemEvent.SELECTED) {
                        Object selectedItem = e.getItem();
                        if ("5-Min".equals(selectedItem)) {
                            if (isChartType(TYPE_5_MIN)) {
                                return;
                            }
                            if (currentCode != "" && currentCode != null)
                                cleardata();
                            setChartType(TYPE_5_MIN);
                            parent.ChangeChartType("I5S2");
                            return;
                        }
                        if ("Daily".equals(selectedItem)) {
                            if (isChartType(TYPE_DAILY)) {
                                return;
                            }
                            if (currentCode != "" && currentCode != null)
                                cleardata();
                            setChartType(TYPE_DAILY);
                            parent.ChangeChartType("I100");
                            return;
                        }
                    }
                }

            });
            chartInfoPane.add(chartInfoTypeComboBox, "1, 1");
        } else {
            chartInfoPane.add(chartInfoChartTypeLabel, "1, 1");
        }
        chartInfoPane.add(chartInfoTimeLabel, "3, 1");
        chartInfoPane.add(chartInfoOTipLabel, "5, 1");
        chartInfoPane.add(chartInfoOLabel, "6, 1");
        chartInfoPane.add(chartInfoHTipLabel, "8, 1");
        chartInfoPane.add(chartInfoHLabel, "9, 1");
        chartInfoPane.add(chartInfoLTipLabel, "11, 1");
        chartInfoPane.add(chartInfoLLabel, "12, 1");
        chartInfoPane.add(chartInfoCTipLabel, "14, 1");
        chartInfoPane.add(chartInfoCLabel, "15, 1");

        envInfoLabel = new JLabel() {
            public void paintComponent(Graphics g) {
                drawEvnInfo((Graphics2D) g);
            }
        };
        
        chartInfoPane.add(envInfoLabel, "16, 1");

//        chartInfoPane.setBackground(Color.RED);
//        chartInfoPane.setOpaque(false);
        
        
//        chartInfoTimeLabel.setBackground(Color.RED);
//        chartInfoTimeLabel.setOpaque(true);
        
        
        tableLayout = new TableLayout(new double[][] { { TableLayout.FILL }, { 15 * IQController.monitorRatio, TableLayout.FILL } });
        
        if (!this.isViewType(IQChartScreen.VIEW_TYPE_NORMAL)) {
        	tableLayout = new TableLayout(new double[][] { { TableLayout.FILL }, { 15, TableLayout.FILL } });
        }
        
        bodyPane.setLayout(tableLayout);
        bodyPane.setBackground(null);
        bodyPane.add(chartInfoPane, "0, 0");
        bodyPane.add(chartPanel, "0, 1");

        thisLayout = new TableLayout(new double[][] { { TableLayout.FILL }, { 2 / 615d, 28 / 615d, TableLayout.FILL } });
        if (isViewType(IQChartScreen.VIEW_TYPE_CHART_QUOTE)) {
            thisLayout.setRow(0, 0);
            thisLayout.setRow(1, 28 / 550d);
        }
        this.setLayout(thisLayout);
        if (isViewType(IQChartScreen.VIEW_TYPE_QUARTER)) {
            thisLayout.setRow(0, 0);
            thisLayout.setRow(1, 0);
        } else {
            this.add(topToolPane, "0, 1");
        }
        this.add(bodyPane, "0, 2");

        chartInfoPane.setOpaque(false);

        this.displayCandlestickChart();
        this.setBackground(null);
        initScrollBar();
    }

    private void initTVBDoubleAction() {
        this.chartPanel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && isTVBModel) {
                    changeToTVBModel(false);
                }
            }
        });
    }

    private void setColor() {
        this.setBackgroundLogoImage();
        if (this.compareChartController != null) {
            this.compareChartController.setColor();
        }
    }

    public void changeToTVBModel(final boolean isChangeTVB) {
        if (this.compareChartController != null && this.compareChartController.isThisModel(ChartModel.COMPARE)) {
            return;
        }
        this.isTVBModel = isChangeTVB;
        this.setBackgroundLogoImage();
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                changeStroker(isChangeTVB);
                setRangeProperties(existedTimeList);
            }
        });
        this.parent.changeToTVBModel(isChangeTVB);
        // change layout
        if (isChangeTVB) {
            thisLayout.setRow(1, 0); // hide top tool panel
        } else {
            thisLayout.setRow(1, 28 / 615d);
        }
        this.revalidate();
        this.repaint();
    }

    private void changeStroker(boolean isChangeTVB) {
        if (isChangeTVB) {
            setStandardXYItemRendererStroker(TVBStroke);
            this.cmbMainLineRenderer.setSeriesStroke(0, TVBStroke);
        } else {
            setStandardXYItemRendererStroker(ETChartPanel.stroke4TiLine);
            //this.cmbMainLineRenderer.setSeriesStroke(0, ETChartPanel.thickStroke4TiLine);
            this.cmbMainLineRenderer.setSeriesStroke(0, ETChartPanel.thinStroke4TiLine);
        }
    }

    private void setStandardXYItemRendererStroker(Stroke stroker) {
        List<XYPlot> xyPlot = this.combinedPlot.getSubplots();
        for (XYPlot plot : xyPlot) {
            int redererCount = plot.getRendererCount();
            for (int i = 0; i < redererCount; i++) {
                if (plot.getRenderer(i) instanceof StandardXYItemRenderer) {
                    for (int y = 0; y < plot.getDatasetCount(); y++) {
                        if (plot.getDataset(y) != null) {
                            for (int j = 0; j < plot.getDataset(y).getSeriesCount(); j++) {
                                plot.getRenderer(i).setSeriesStroke(j, stroker);
                            }
                        }
                    }
                }
            }
        }
    }

    protected void drawZoomArea(Graphics2D g2) {
        if (isOperate(DRAGGED_ZOOM_IN_SELECTED) && zoomArea != null) {
            g2.setPaint(zoomAreaDrawColor);
            g2.draw(zoomArea);
            g2.setPaint(zoomAreaFillColor);
            g2.fill(zoomArea);
            g2.setPaintMode();
        }

    }

    public String getTitle() {
        return title;
    }

    Color zoomAreaFillColor = new Color(0, 0, 128, 128);
    Color zoomAreaDrawColor = new Color(0, 0, 128);

    Font plotTipFont = new Font("Arial", Font.PLAIN, 12);
    Font tiTipFont = new Font("", Font.PLAIN, 13);
    Color gridLineColor = new Color(205, 205, 205);
    Color valueCursorColor = new Color(0, 0, 255);
    JLabel envInfoLabel;

    public void setPlotTipFont(Font plotTipFont) {
        this.plotTipFont = plotTipFont;
    }

    protected void drawSubTiTitle(ChartPanel chartPanel, Graphics g) {
        if (isChartMode(COMPARISON_MODE)) {
            return;
        }
        if (this.existedTimeList == null || this.existedTimeList.size() == 0) {
            return;
        }
        int currentIndex = currentSel;
        if (currentIndex < 0 || currentIndex >= existedTimeList.size()) {
            currentIndex = existedTimeList.size() - 1;
        }
        Date curDate = null;
        if (currentIndex != -1) {
            curDate = existedTimeList.get(currentIndex);
        }

        Graphics2D g2 = (Graphics2D) g.create();
        PlotRenderingInfo plotRenderingInfo = chartPanel.getChartRenderingInfo().getPlotInfo();
        int cound = this.combinedPlot.getSubplots().size();
        for (int i = 0; i < cound; i++) {
            List<String> tiList = index2TIsMap.get(i);// get TiList in plot (normal only the first plot have
            // multi tis)
            if (tiList == null) {
                continue;
            }
            Rectangle2D area = plotRenderingInfo.getSubplotInfo(i).getDataArea();
            int xLocation = (int) area.getX();
            this.envInfoLabel.repaint();
            for (int tiIndex = 0; tiIndex < tiList.size(); tiIndex++) {
                String tiName = tiList.get(tiIndex);// Ti name
                if (tiName.equals("Env")) {
                    continue;
                }
                TimeSeriesCollection timeSeriesCollection = Tidatamap.get(tiName);
                TiCalculator cal = TiChandler.getCalculator(tiName);
                if (cal == null) {
                    // System.out.println("not get cal <" + tiName + ">");
                    continue;
                }
                TiParameter para = cal.getBasicPara();

                if (para == null || para.getTitle(tiName) == null) {
                    // System.out.println("not get para <" + tiName + ">");
                    continue;
                }

                if (this.compareChartController != null && this.compareChartController.isThisModel(ChartModel.COMPARE)
                        && this.compareChartController.isMainCodeNotNull()) {
                    String displayCode = IQCompareChartController.getDisplayCode(this.getCurrentCode());
                    if (!"".equals(displayCode)) {
                        StringBuffer sb = new StringBuffer().append("(");
                        sb.append(Util.getDisplayTypeWhenAShare(displayCode));
                        sb.append(displayCode).append(")");
                        g2.setFont(tiTipFont);
                        g2.setColor(this.dataModel4ChartConfig.getCurrentColorConfig().getAppNormalTextColor());
                        String text = sb.toString();
                        g2.drawString(text, xLocation, (int) area.getY() - 2);
                        xLocation = xLocation
                                + (int) (TextUtilities.getTextBounds(text, g2, g2.getFontMetrics()).getWidth()) + 3;
                    }
                }
                List<String> titles = para.getTitle(tiName); // get all title for ti
                for (int titleIndex = 0; titleIndex < titles.size(); titleIndex++) {
                    String title = titles.get(titleIndex);
                    String valueStr = "";
                    if (title == null) {
                        // System.out.println("not get title<" + titleIndex + ">");
                        continue;
                    }
                    String lineName = para.getLineName(title);
                    // find value and format to value string
                    if (curDate != null && timeSeriesCollection != null && lineName != null) {
                        TimeSeries series = timeSeriesCollection.getSeries(lineName);
                        if (series != null && series.getItemCount() > 0) {
                            // currentIndex = indexOfTimeInSeries(curDate, series);
                            currentIndex = getIndexInSeries(curDate, tiName, series);
                            if (currentIndex != -1 && currentIndex < series.getItemCount()
                                    && series.getDataItem(currentIndex).getValue() != null) {
                                if ("Vol".equals(tiName) || "Obv".equals(tiName)) {
                                    long valued = series.getDataItem(currentIndex).getValue().longValue();
                                    valueStr = nf4.format(valued);
                                } else if ("Macd".equals(tiName)) {
                                    valueStr = nf1.format(ETChartUtil.roundNumber(series.getDataItem(currentIndex)
                                            .getValue().doubleValue(), 5));
                                } else {
                                    valueStr = nf.format(ETChartUtil.roundNumber(series.getDataItem(currentIndex)
                                            .getValue().doubleValue(), 3));
                                }
                            }
                        } else {
                            // System.out.println("not get line " + lineName + " for title " + title + " of ti " +
                            // tiName + " from " + timeSeriesCollection.toString());
                        }
                    } else {
                    }
                    Paint color = normalTextColor;
                    if (!SystemProperty.isShowTiName) {
                        if ("".equals(valueStr)) {
                            continue;
                        }
                    }
                    color = getColor(tiName, lineName);
                    g2.setPaint(color);
                    g2.setFont(plotTipFont);
                    if ("BW".equals(tiName)) {
                        valueStr = valueStr + "%";
                    }

                    title = title.replaceAll("\\s+$", "");// right trim
                    String text = title + " " + valueStr;

                    g2.drawString(text, xLocation, (int) area.getY() - 2);

                    xLocation = xLocation
                            + (int) (TextUtilities.getTextBounds(text, g2, g2.getFontMetrics()).getWidth()) + 4;
                    if ("Vol".equals(tiName) && i == 0) {
                        break;
                    }
                }
            }
        }
        needReFindTiIndex = false;
    }

    private void drawAShareNotice(Graphics g, String text, boolean isRightAlign) {
        g.setColor(ResManager.getColor("TextColor"));
        g.setFont(this.plotTipFont);
        int textLength = g.getFontMetrics().stringWidth(text);
        PlotRenderingInfo plotRenderingInfo = chartPanel.getChartRenderingInfo().getPlotInfo();
        Rectangle2D mainPlotArea = plotRenderingInfo.getSubplotInfo(0).getDataArea();
        int x = 0;
        if (isRightAlign) {
            x = (int) (this.chartPanel.getWidth() - textLength);
        }
        int y = (int) (mainPlotArea.getY() + mainPlotArea.getHeight() + g.getFontMetrics().getHeight());
        g.drawString(text, x, y);
    }

    private void drawEvnInfo(Graphics2D g2) {
        String tiName = "Env";
        List<String> tiList = index2TIsMap.get(0);
        if (tiList == null || !tiList.contains(tiName)) {
            return;
        }
        TiCalculator cal = TiChandler.getCalculator(tiName);
        if (cal == null) {
            return;
        }
        TiParameter para = cal.getBasicPara();
        if (para == null || para.getTitle(tiName) == null) {
            return;
        }
        List<String> titles = para.getTitle(tiName);

        int currentIndex = currentSel;
        if (this.dataset != null && this.dataset.getItemCount(0) > 0) {
            if (currentIndex < 0 || currentIndex >= this.dataset.getItemCount(0)) {
                currentIndex = this.dataset.getItemCount(0) - 1;
            }
        } else {
            currentIndex = -1;
        }
        Date curDate = null;
        if (currentIndex != -1) {
            curDate = ((DefaultHighLowDataset) this.dataset).getXDate(0, currentIndex);
        }

        int xLocation = 5;
        TimeSeriesCollection timeSeriesCollection = Tidatamap.get(tiName);
        for (int titleIndex = 0; titleIndex < titles.size(); titleIndex++) {
            String title = titles.get(titleIndex);
            String valueStr = "";
            if (title == null) {
                continue;
            }
            String lineName = para.getLineName(title);
            // find value and format to value string
            if (curDate != null && timeSeriesCollection != null && lineName != null) {
                TimeSeries series = timeSeriesCollection.getSeries(lineName);
                if (series != null && series.getItemCount() > 0) {
                    currentIndex = indexOfTimeInSeries(curDate, series);// getIndexInSeries(curDate, tiName, series);
                    if (currentIndex != -1 && currentIndex < series.getItemCount()
                            && series.getDataItem(currentIndex).getValue() != null) {
                        valueStr = nf.format(ETChartUtil.roundNumber(series.getDataItem(currentIndex).getValue()
                                .doubleValue(), 3));
                    }
                } else {
                }
            } else {
            }
            Paint color = normalTextColor;
            if (lineName != null && lineName.trim().length() != 0) {
                if ("".equals(valueStr)) {
                    continue;
                }
                color = getColor(tiName, lineName);
            }
            g2.setPaint(color);
            g2.setFont(plotTipFont);
            String text = title + " " + valueStr;
            g2.drawString(text, xLocation, (int)(10*IQController.monitorRatio + 0.5 ));
            xLocation = xLocation + (int) (TextUtilities.getTextBounds(text, g2, g2.getFontMetrics()).getWidth()) + 4;
        }
    }

    Map<String, Integer> tiSeriesIndexMap = new HashMap<String, Integer>();
    private boolean needReFindTiIndex = false;

    private int getIndexInSeries(Date curDate, String tiName, TimeSeries series) {
        if (series == null || series.getKey() == null || "".equals(series.getKey())) {
            return -1;
        }
        String key = buildTiSeriesKey(tiName, series.getKey().toString());
        if (!needReFindTiIndex && tiSeriesIndexMap.containsKey(key)) {
            return tiSeriesIndexMap.get(key).intValue();
        }
        int index = indexOfTimeInSeries(curDate, series);
        tiSeriesIndexMap.put(key, index);
        return index;
    }

    private String buildTiSeriesKey(String tiName, String seriesName) {
        return tiName + " -> " + seriesName;
    }

    protected void drawSubPlotMarker(Graphics g) throws Exception {
        if (this.existedTimeList == null || this.existedTimeList.size() == 0) {
            return;
        }
        XYPlot mainPlot = (XYPlot) this.combinedPlot.getSubplots().get(0);
        Marker[] markerArray = null;
        if (mainPlot.getDomainMarkers(Layer.BACKGROUND) != null) {
            try {
                markerArray = (Marker[]) mainPlot.getDomainMarkers(Layer.BACKGROUND).toArray(new Marker[0]);
            } catch (Exception e) {
                return;
            }
        }
        if (markerArray != null && markerArray.length != 0) {
            PlotRenderingInfo plotRenderInfo = this.chartPanel.getChartRenderingInfo().getPlotInfo();
            if (plotRenderInfo == null || plotRenderInfo.getSubplotCount() <= 0)
                return;
            Graphics2D g2 = (Graphics2D) g.create();
            Line2D line = new Line2D.Float(0, 0, 0, 0);

            for (int j = 0; j < markerArray.length; j++) {
                ValueMarker marker = (ValueMarker) markerArray[j];
                if (marker == null) {
                    continue;
                }
                if (!domainAxisDate.getRange().contains(marker.getValue())) {
                    continue;
                }
                double value2d = domainAxisDate.valueToJava2D(marker.getValue(), plotRenderInfo.getSubplotInfo(0)
                        .getDataArea(), mainPlot.getDomainAxisEdge());
                g2.setStroke(marker.getStroke());
                g2.setPaint(marker.getPaint());
                for (int i = 1; i < plotRenderInfo.getSubplotCount(); i++) {
                    Rectangle2D area = plotRenderInfo.getSubplotInfo(i).getDataArea();
                    line.setLine(value2d, area.getMinY(), value2d, area.getMaxY());
                    g2.draw(line);
                }
            }
        }
    }

    private TableLayout tableLayout;

    Map<String, Map<String, Color>> tiLineColorMap = new HashMap<String, Map<String, Color>>();

    private void moreInit() {
        mouseListener = new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                chartMousePressed(e);
            }

            public void mouseReleased(MouseEvent e) {
                chartMouseReleased(e);
            }

            public void mouseClicked(MouseEvent e) {
                chartMouseClicked(e);
            }
        };

        MouseMotionListener mouseMotionListener = new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                chartMouseDragged(e);
            }

            public void mouseMoved(MouseEvent e) {
                chartMouseMoved(e);
            }
        };
        origMouseListeners = (MouseListener[]) this.chartPanel.getListeners(MouseListener.class);
        for (int i = 0; i < origMouseListeners.length; i++) {
            this.chartPanel.removeMouseListener(origMouseListeners[i]);
        }
        origMouseMotionListeners = this.chartPanel.getMouseMotionListeners();
        for (int i = 0; i < origMouseMotionListeners.length; i++) {
            this.chartPanel.removeMouseMotionListener(origMouseMotionListeners[i]);
        }
        this.chartPanel.addMouseListener(mouseListener);
        this.chartPanel.addMouseWheelListener(new MouseWheelListener() {

            public void mouseWheelMoved(MouseWheelEvent e) {
                ETChartPanel.this.visibleRangeModel.moveVisibleRange(e.getWheelRotation());
            }
        });
        this.chartPanel.addMouseMotionListener(mouseMotionListener);

        this.dataModel4ChartConfig = SystemProperty.getDefaultModel();
        cmbMainCandleRenderer.setUpPaint(dataModel4ChartConfig.getColorSun());
        cmbMainCandleRenderer.setDownPaint(dataModel4ChartConfig.getColorShade());
        cmbMainHighLowRenderer.setSeriesPaint(0, dataModel4ChartConfig.getColorStick());
        cmbMainLineRenderer.setSeriesPaint(0, dataModel4ChartConfig.getColorLine());
        Color hillColor = dataModel4ChartConfig.getColorHill();
        cmbMainAreaRenderer.setSeriesPaint(0, new Color(hillColor.getRed(), hillColor.getGreen(), hillColor.getBlue(),
                128));
        cmbMainAreaRenderer.setSeriesOutlinePaint(0, hillColor);
        initTiLineColorMap();
        this.visibleRangeModel.getScrollBarModel().addChangeListener(new ChangeListener() {

            public void stateChanged(ChangeEvent e) {
                fireVisibleRangeChanged(existedTimeList);
            }
        });

        if (this.isChartMode(NORMAL_MODE)) {
            // additionalTisShortcutManagerInstance = new AdditionalTIsShortcutManager(chartPanel, this);
            ChartLayoutAdjustManager.registerChartPanel(chartPanel);
        }
    }

    public OHLCDataset getDataset() {
        return dataset;
    }

    Font LableFont = new Font("Arial", Font.PLAIN, 11);

    private List<Date> existedTimeList = new ArrayList<Date>();

    public synchronized void setDataset(DefaultHighLowDataset dataset, boolean isupdate) {
        this.dataset = dataset;
        if (isChartMode(NORMAL_MODE)) {
            for (int i = 0; i < this.combinedPlot.getSubplots().size(); i++) {
                XYPlot subplot = (XYPlot) this.combinedPlot.getSubplots().get(i);
                if (subplot != null && subplot.getRangeAxis() != null)
                    subplot.getRangeAxis().setTickLabelFont(LableFont);
            }
            if (this.combinedPlot.getDomainAxis() != null) {
                this.combinedPlot.getDomainAxis().setTickLabelFont(LableFont);
            }

            this.chartPanel.getChart().setNotify(false);
            this.combinedPlot.getMainPlot().setDataset(dataset);
            {
                double maxValue = ((NumberAxis) this.combinedPlot.getMainPlot().getRangeAxis()).getRange()
                        .getUpperBound();
                maxValue = Math.max(maxValue, this.maxValue);
                setNumberAxisFormat((NumberAxis) this.combinedPlot.getMainPlot().getRangeAxis(), maxValue);
            }
            if (isupdate) {
                this.chartPanel.getChart().setNotify(true);
                if (this.isSelectedRecordFixed)
                    updateChartInfo(currentSel);
                else
                    updateChartInfo(-1);
                return;
            }
        }
        if (dataset != null) {
            if (this.compareChartController == null || this.compareChartController.isThisModel(ChartModel.NORMAL)) {
                int totalItemCount = dataset.getItemCount(0);
                DefaultHighLowDataset hlDataset = (DefaultHighLowDataset) this.dataset;
                List<Date> existedTimeList = new ArrayList<Date>(totalItemCount);
                for (int i = 0; i < totalItemCount; i++) {
                    existedTimeList.add(hlDataset.getXDate(0, i));
                }
                configDomainAxis(dataset, existedTimeList, false);
            }
        }
        this.chartPanel.getChart().setNotify(true);
        if (this.isSelectedRecordFixed)
            updateChartInfo(currentSel);
        else
            updateChartInfo(-1);
        configFont();
    }

    public void configDomainAxis(DefaultHighLowDataset dataset, List<Date> existedTimeList, boolean isNeedFireDraw) {
        this.dataset = dataset;
        this.existedTimeList = existedTimeList;
        int totalItemCount = existedTimeList.size();
        if (this.isChartType(TYPE_TICK)) {
            SegmentedTimeline ticktimeline = new SegmentedTimeline(1, totalItemCount, 0);
            DateTickUnit dateTickUnit = new DateTickUnit(DateTickUnitType.MINUTE, 1);
            this.domainAxisDate.setTimeline(ticktimeline);
            this.domainAxisDate.setTickUnit(dateTickUnit);
        } else {
            IncludedTimeLine timeline = null;
            DateTickUnit dateTickUnit = null;
            if (this.isChartType(TYPE_DAILY) || this.isChartType(TYPE_WEEKLY) || this.isChartType(TYPE_MONTHLY)) {
                timeline = new IncludedTimeLine(SegmentedTimeline.DAY_SEGMENT_SIZE, SegmentedTimeline
                        .firstMondayAfter1900(), existedTimeList);
                dateTickUnit = timeline.createDateTickUnit(DateTickUnitType.DAY, 10);
            } else if (this.isChartType(TYPE_1_MIN) || this.isChartType(TYPE_5_MIN) || this.isChartType(TYPE_15_MIN)
                    || this.isChartType(TYPE_30_MIN) || this.isChartType(TYPE_60_MIN)) {
                timeline = new IncludedTimeLine(SegmentedTimeline.MINUTE_SEGMENT_SIZE, SegmentedTimeline
                        .firstMondayAfter1900(), existedTimeList);
                dateTickUnit = timeline.createDateTickUnit(DateTickUnitType.MINUTE, 10);
            } else {
                timeline = new IncludedTimeLine(SegmentedTimeline.DAY_SEGMENT_SIZE, SegmentedTimeline
                        .firstMondayAfter1900(), existedTimeList);
                dateTickUnit = timeline.createDateTickUnit(DateTickUnitType.DAY, 10);
            }
            this.domainAxisDate.setTimeline(timeline);
            this.visibleRangeModel.setRealTotal(existedTimeList.size());
            if (totalItemCount <= this.visibleRangeModel.getMinimumVisibleCount()) {
                this.domainAxisDate.setTickUnit(dateTickUnit);
                fireVisibleRangeChanged(existedTimeList);
            }
        }
        if (isNeedFireDraw) {
            if (this.isSelectedRecordFixed)
                updateChartInfo(currentSel);
            else
                updateChartInfo(-1);
        }
    }

    public void clearVisibleRangeModel() {
        this.visibleRangeModel.clearProperties();
    }

    public ETCombinedDomainXYPlot getCombinedPlot() {
        return combinedPlot;
    }

    /**
     * @param codeType
     *            value: 0--stock,1--future,2--index,3-future nextmonth
     * @return whether the tick-type changed
     */
    public void DisableDailyGroupButtons() {
        int tempType = this.codetype;

        setCodeType(3);

        this.codetype = tempType;
    }

    public boolean setCodeType(int codeType) {
        if (isViewType(IQChartScreen.VIEW_TYPE_HALF_VERTICAL)) {
            return false;
        }
        // this is added by Rocky. because of need of carefulness to realize the
        // difference.
        this.codetype = codeType;
        if (this.compareChartController != null && this.compareChartController.isThisModel(ChartModel.COMPARE)) {
            return false;
        }
        setCompareButtomStatus(codeType);
        switch (codeType) {
        case 0:
        case 2: {
            Enumeration<AbstractButton> buttonEnum = timeTypeBtnGroup.getElements();
            AbstractButton button = buttonEnum.nextElement();
            boolean isNeedReselect = button.isSelected();
            button.setEnabled(false);
            int i = 0;
            while (buttonEnum.hasMoreElements() && i < 5) {
                buttonEnum.nextElement().setEnabled(true);
                i++;
            }
            if (isNeedReselect) {
                button = buttonEnum.nextElement();
                button.setEnabled(true);
                button.setSelected(true);
                this.setChartType(TYPE_DAILY);
                parent.ChangeChartType("I100");
            }
            while (buttonEnum.hasMoreElements()) {
                buttonEnum.nextElement().setEnabled(true);
            }
            return isNeedReselect;
        }
        case 1: {
            Enumeration<AbstractButton> buttonEnum = timeTypeBtnGroup.getElements();
            while (buttonEnum.hasMoreElements()) {
                buttonEnum.nextElement().setEnabled(true);
            }
            return false;
        }
        case 3: {
            Enumeration<AbstractButton> buttonEnum = timeTypeBtnGroup.getElements();
            boolean isNeedReselect = false;
            int i = 0;
            AbstractButton button = buttonEnum.nextElement();
            if (button.isSelected()) {
                isNeedReselect = true;
            }
            button.setEnabled(false);
            i++;
            while (i < 6) {
                button = buttonEnum.nextElement();
                button.setEnabled(true);
                i++;
            }
            while (buttonEnum.hasMoreElements()) {
                button = buttonEnum.nextElement();
                if (button.isSelected()) {
                    isNeedReselect = true;
                }
                button.setEnabled(false);
            }
            if (isNeedReselect) {
                buttonEnum = timeTypeBtnGroup.getElements();
                i = 0;
                while (i < 5) {
                    buttonEnum.nextElement();
                    i++;
                }
                buttonEnum.nextElement().setSelected(true);
                this.setChartType(TYPE_60_MIN);
                parent.ChangeChartType("I60");
            }
            return isNeedReselect;
        }
        }
        return false;
    }

    private void setCompareButtomStatus(int codeType) {
        if (codeType == 3) {
            this.compateChartButton.setEnabled(false);
        } else {
            this.compateChartButton.setEnabled(true);
        }
    }

    public void setChartType(String chartType) {
        if (chartType == null) {
            throw new IllegalArgumentException("chart type can not be null");
        }
        if (chartType.equals(this.chartType)) {
            return;
        }
        if (this.compareChartController != null && this.compareChartController.isThisModel(ChartModel.COMPARE)) {
            this.compareChartController.setChartTimeType(chartType);
        }
        this.chartType = chartType;
        this.combinedPlot.getMainPlot().clearAnnotations();

        // this.setCurrentOperate(DEFAULT_STATE);// Note: it will do no thing when it is DEFAULT_STATE before
        this.verticalAxisTraceValue = -1;
        this.updateChartInfo(-1);
        this.isSelectedRecordFixed = false;
        if (this.domainAxisDate == null)
            return;
        if (this.isChartType(TYPE_DAILY) || this.isChartType(TYPE_WEEKLY) || this.isChartType(TYPE_MONTHLY)) {
            this.domainAxisDate.setDateFormatOverride(getDateFormat("dd/MM"));
            curTimeFormat = dateFormat;
            updateChartInfo(currentSel);
            if (!buttonChartCompare.isEnabled()) {
                buttonChartCompare.setEnabled(true);
            }
        } else if (this.isChartType(TYPE_1_MIN) || this.isChartType(TYPE_5_MIN) || this.isChartType(TYPE_15_MIN)
                || this.isChartType(TYPE_30_MIN) || this.isChartType(TYPE_60_MIN) || this.isChartType(TYPE_TICK)) {
            this.domainAxisDate.setDateFormatOverride(getDateFormat("HH:mm"));
            curTimeFormat = timeFormat;
            updateChartInfo(currentSel);
            if (buttonChartCompare.isEnabled()) {
                buttonChartCompare.setEnabled(false);
            }
        }
        chartInfoChartTypeLabel.setText(getChartTypeStr());
    }

    private String getChartTypeStr() {
        if (this.isChartType(TYPE_TICK)) {
            return "Tick";
        }
        if (this.isChartType(TYPE_1_MIN)) {
            return "1-Min";
        }
        if (this.isChartType(TYPE_5_MIN)) {
            return "5-Min";
        }
        if (this.isChartType(TYPE_15_MIN)) {
            return "15-Min";
        }
        if (this.isChartType(TYPE_30_MIN)) {
            return "30-Min";
        }
        if (this.isChartType(TYPE_60_MIN)) {
            return "Hourly";
        }
        if (this.isChartType(TYPE_DAILY)) {
            return "Daily";
        }
        if (this.isChartType(TYPE_WEEKLY)) {
            return "Weekly";
        }
        if (this.isChartType(TYPE_MONTHLY)) {
            return "Monthly";
        }
        return "";
    }

    public boolean isChartType(String chartType) {
        return this.chartType.equals(chartType);
    }

    public boolean isChartRendererType(String chartRendererType) {
        return this.chartRendererType.equals(chartRendererType);
    }

    public void setChartMode(String chartMode) {
        if (chartMode == null) {
            throw new IllegalArgumentException("chart mode can not be null");
        }
        if (chartMode.equals(this.chartMode)) {
            return;
        }
        String oldCode = this.currentCode;
        String oldName = this.codeName;
        String oldfield = "";
        String futcode = "";
        OHLCDataset oldDataset = this.dataset;
        int type = 0;
        // clean old resource
        if (isChartMode(NORMAL_MODE)) {
            bodyPane.remove(chartInfoPane);
            comparisonPlot = null;
            comparisonDateRangeTipLabel = null;
            comparisonStartDateField = null;
            comparisonEndDateField = null;
            comparisonInfoTable = null;
            comparisonCtrlAndInfoPane = null;
            cleardata();
        } else if (isChartMode(COMPARISON_MODE)) {
            if (ComparisonList.size() > 0) {
                oldCode = ComparisonList.get(0).getCode();
                oldName = ComparisonList.get(0).getName();
                oldDataset = ComparisonList.get(0).getDataset();
                type = ComparisonList.get(0).getType();
                oldfield = ComparisonList.get(0).getField();
                futcode = ComparisonList.get(0).getFutcode();
            }

            ComparisonList.clear();
            for (int i = 0; i < ComparisonList.size(); i++) {
                ComparisonList.get(i).setDataset(null);
            }
            for (int i = 0; i < comparisonPlot.getDatasetCount(); i++) {
                comparisonPlot.setDataset(i, null);
            }
            ComTimeList.clear();

            bodyPane.remove(comparisonCtrlAndInfoPane);
        }
        // layout new view
        this.chartMode = chartMode;
        // set up status
        if (isChartMode(NORMAL_MODE)) {
            this.chartPanel.setChart(new JFreeChart("   ", JFreeChart.DEFAULT_TITLE_FONT, combinedPlot, false));
            this.chartPanel.getChart().setBackgroundPaint(null);
			this.chartPanel.getChart().getTitle().setFont(chartTitleFont);// here not real set font,
            // it used to keep space for
            setCodeAndName(oldCode, oldName);
            this.currentCode = "";
            this.currenCodeSet.clear();
            this.currenCodeSet.add(oldCode);
            this.field = oldfield;
            this.fieldSet.clear();
            this.fieldSet.add(oldfield);
            this.dataset = null;
            parent.currenstockInfoPanel.secCode = "";
            parent.currenstockInfoPanel.clearData();
            if (type == 1 || type == 3)// future
            {
                parent.currenstockInfoPanel.ChangeFutCode(futcode);
            } else {
                parent.changeCode(oldCode, type, parent.FutureMonth);
            }
            // setDataset(oldDataset, false);
            tableLayout.setRow(0, 15);
            bodyPane.add(chartInfoPane, "0, 0");
            bodyPane.revalidate();
            bodyPane.repaint();
            setToolBarButtonState();
        } else if (isChartMode(COMPARISON_MODE)) {
            // initial layout for comparison
        	this.setTitleFont();
            initComparisonChartView();
            this.SetComparison(oldCode, oldName, oldDataset, this.codetype, this.field, FutureRealCode);
            if (oldDataset == null) {
                this.parent.changeComparisonCode(oldCode, "", this.codetype, parent.FutureMonth);
            }
            setToolBarButtonState();
        }
    }

    public void clearValueSelector() {
        this.isSelectedRecordFixed = false;
    }

    public boolean isChartMode(String chartMode) {
        return this.chartMode.equals(chartMode);
    }

    public void updateChartInfo(int i) {
        if (isChartMode(COMPARISON_MODE)) {
            refreshChartComparisonInfo(i);
            return;
        } else if (this.compareChartController != null && this.compareChartController.isThisModel(ChartModel.COMPARE)) {
            this.compareChartController.updateTableData(i);
        }
        Font TipFont = this.plotTipFont;
        chartInfoOLabel.setFont(TipFont);
        chartInfoHLabel.setFont(TipFont);
        chartInfoLLabel.setFont(TipFont);
        chartInfoCLabel.setFont(TipFont);
        if (this.existedTimeList == null || existedTimeList.size() <= 0 || this.dataset == null
                || this.dataset.getItemCount(0) <= 0) {
            currentSel = i;
            chartInfoTimeLabel.setText("");
            chartInfoOLabel.setText("");
            chartInfoHLabel.setText("");
            chartInfoLLabel.setText("");
            chartInfoCLabel.setText("");
            this.verticalAxisTraceValue = -1;
            return;
        }
        int oldSel = currentSel;
        int itemCount = this.existedTimeList.size();
        if (i >= 0 && i < itemCount) {
            currentSel = i;
        } else {
            i = itemCount - 1;
            currentSel = i;
        }
        if (oldSel != currentSel) {
            needReFindTiIndex = true;
            this.chartPanel.repaint();
        }
        if (i == itemCount - 1 && this.realyTime != null && !"".equals(this.realyTime)) {
            SimpleDateFormat sdf = getDateFormat("yyyyMMddHHmm");
            Date date = null;
            Date dateOfData = existedTimeList.get(i);
            try {
                date = sdf.parse(this.realyTime);
            } catch (ParseException e) {
                date = existedTimeList.get(i);
            }
            if (date.getTime() <= dateOfData.getTime())
                chartInfoTimeLabel.setText(curTimeFormat.format(date));
            else
                chartInfoTimeLabel.setText(curTimeFormat.format(dateOfData));
        } else {
            chartInfoTimeLabel.setText(curTimeFormat.format(existedTimeList.get(i)));
        }
        if (this.compareChartController == null || this.compareChartController.isThisModel(ChartModel.NORMAL)
                && dataset != null && i < this.dataset.getItemCount(0)) {
            if (this.codetype == 0)// stock
            {
                chartInfoOLabel.setText(nf.format(ETChartUtil.roundNumber(this.dataset.getOpenValue(0, i), 3)));
                chartInfoHLabel.setText(nf.format(ETChartUtil.roundNumber(this.dataset.getHighValue(0, i), 3)));
                chartInfoLLabel.setText(nf.format(ETChartUtil.roundNumber(this.dataset.getLowValue(0, i), 3)));
                chartInfoCLabel.setText(nf.format(ETChartUtil.roundNumber(this.dataset.getCloseValue(0, i), 3)));
            } else if (this.codetype == 2)// index
            {
                chartInfoOLabel.setText(nf2.format(ETChartUtil.roundNumber(this.dataset.getOpenValue(0, i), 2)));
                chartInfoHLabel.setText(nf2.format(ETChartUtil.roundNumber(this.dataset.getHighValue(0, i), 2)));
                chartInfoLLabel.setText(nf2.format(ETChartUtil.roundNumber(this.dataset.getLowValue(0, i), 2)));
                chartInfoCLabel.setText(nf2.format(ETChartUtil.roundNumber(this.dataset.getCloseValue(0, i), 2)));
            } else {
                int decpt = 0;
                String code = currentCode;
                int index = currentCode.lastIndexOf(".");

                if (index > 0) {
                    code = currentCode.substring(0, index);
                }

                String deci = StaticDataController.getDeci(code);
                if (com.etnet.ui.formatter.Util.isInteger(deci)) {
                    decpt = Integer.parseInt(deci);
                }
                String openVaule = com.etnet.ui.formatter.Util.formatDecimal(ETChartUtil.roundNumber(this.dataset
                        .getOpenValue(0, i), decpt), decpt);
                String highVaule = com.etnet.ui.formatter.Util.formatDecimal(ETChartUtil.roundNumber(this.dataset
                        .getHighValue(0, i), decpt), decpt);
                String lowVaule = com.etnet.ui.formatter.Util.formatDecimal(ETChartUtil.roundNumber(this.dataset
                        .getLowValue(0, i), decpt), decpt);
                String closeVaule = com.etnet.ui.formatter.Util.formatDecimal(ETChartUtil.roundNumber(this.dataset
                        .getCloseValue(0, i), decpt), decpt);
                chartInfoOLabel.setText(openVaule);
                chartInfoHLabel.setText(highVaule);
                chartInfoLLabel.setText(lowVaule);
                chartInfoCLabel.setText(closeVaule);
            }
        }
        if (this.buttonRecordSelect.isSelected() && !this.isSelectedRecordFixed) {
            this.verticalAxisTraceValue = this.existedTimeList.get(i).getTime();
        }
    }

    IQButton buttonSetup = new IQButton();
    IQButton buttonTechnicalAnalyze = new IQButton();
    IQToggleButton buttonChartCompare = new IQToggleButton();
    AbstractButton buttonZoomInDragged;
    AbstractButton buttonRecordSelect;
    AbstractButton buttonValueCursor;
    AbstractButton buttonBothGridLines;
    AbstractButton buttonHorizontalGridLines;
    AbstractButton buttonVerticalGridLines;
    AbstractButton buttonHandDragged;
    JToggleButton buttonZoomIn;
    JToggleButton buttonZoomOut;
    private IQButton TVBModelButton;
    JToggleButton buttonCandlestickChart;
    JToggleButton buttonHighLowChart;
    JToggleButton buttonLineChart;
    JToggleButton buttonAreaChart;
    private IQButton compateChartButton;

    JToggleButton buttonPrinte;
    JToggleButton buttonExportToPicture;

    private JPanel createTopToolPane() {
        buttonSetup.setActionCommand("SETUP");
        buttonSetup.addActionListener(this);

        buttonZoomIn = createToggleIconButton("resource/images/chart/zoomin_on.gif",
                                              "resource/images/chart/zoomin_off.gif", ResManager
                                                      .getText("ChartPanel.Zoom.In"), "ZOOM_IN", this);
        buttonZoomOut = createToggleIconButton("resource/images/chart/zoomout_on.gif",
                                               "resource/images/chart/zoomout_off.gif", ResManager
                                                       .getText("ChartPanel.Zoom.Out"), "ZOOM_OUT", this);
        buttonZoomInDragged = createToggleIconButton("resource/images/chart/chart_zoom_in_dragged_off.gif",
                                                     "resource/images/chart/chart_zoom_in_dragged_on.gif", ResManager
                                                             .getText("ChartPanel.Zoom.Box"), "ZOOM_IN_DRAGGED", this);

        buttonRecordSelect = createToggleIconButton("resource/images/chart/op_recordselect_on.gif",
                                                    "resource/images/chart/op_recordselect_off.gif", ResManager
                                                            .getText("ChartPanel.Record"), "RECORD_SELECTOR", this);
        buttonValueCursor = createToggleIconButton("resource/images/chart/op_cursor_on.gif",
                                                   "resource/images/chart/op_cursor_off.gif", ResManager
                                                           .getText("ChartPanel.Cursor"), "VALUE_CURSOR", this);
        buttonHandDragged = createToggleIconButton("resource/images/chart/chart_hand_off.gif",
                                                   "resource/images/chart/chart_hand_on.gif", ResManager
                                                           .getText("ChartPanel.Hand"), "HAND_DRAGGED", this);
        buttonHandDragged.setSelected(true);

        JPanel timePeriodSelectPane = createTimePeriodSelectPane();

        buttonCandlestickChart = createToggleIconButton("resource/images/chart/style_candlestick_on.gif",
                                                        "resource/images/chart/style_candlestick_off.gif", ResManager
                                                                .getText("ChartPanel.Candlesticks"),
                                                        "CANDLESTICK_CHART", this);
        buttonHighLowChart = createToggleIconButton("resource/images/chart/style_highlow_on.gif",
                                                    "resource/images/chart/style_highlow_off.gif", ResManager
                                                            .getText("ChartPanel.Bar"), "HIGHLOW_CHART", this);
        buttonLineChart = createToggleIconButton("resource/images/chart/style_line_on.gif",
                                                 "resource/images/chart/style_line_off.gif", ResManager
                                                         .getText("ChartPanel.Line"), "LINE_CHART", this);
        buttonAreaChart = createToggleIconButton("resource/images/chart/style_area_on.gif",
                                                 "resource/images/chart/style_area_off.gif", ResManager
                                                         .getText("ChartPanel.Area"), "AREA_CHART", this);

        styleBtnGroup.add(buttonCandlestickChart);
        styleBtnGroup.add(buttonHighLowChart);
        styleBtnGroup.add(buttonLineChart);
        styleBtnGroup.add(buttonAreaChart);
        buttonCandlestickChart.setSelected(true);

        buttonBothGridLines = createToggleIconButton("resource/images/chart/grid_both_on.gif",
                                                     "resource/images/chart/grid_both_off.gif", ResManager
                                                             .getText("ChartPanel.Grid.Lines"), "GRID_LINES", this);
        buttonHorizontalGridLines = createToggleIconButton("resource/images/chart/grid_horizontal_on.gif",
                                                           "resource/images/chart/grid_horizontal_off.gif", ResManager
                                                                   .getText("ChartPanel.Horizontal.Lines"),
                                                           "HORIZONTAL_GRID_LINES", this);
        buttonVerticalGridLines = createToggleIconButton("resource/images/chart/grid_vertical_on.gif",
                                                         "resource/images/chart/grid_vertical_off.gif", ResManager
                                                                 .getText("ChartPanel.Vertical.Lines"),
                                                         "VERTICAL_GRID_LINES", this);
        buttonBothGridLines.setSelected(true);

        // if TVB user, we do not need # line. Modified by Rocky in V7.6
        if (AccessRightController.getInstance().isTVB_Mode()) {
            buttonBothGridLines.doClick();
        }

        buttonTechnicalAnalyze.setActionCommand("TECHNICAL_ANALYZE");
        buttonTechnicalAnalyze.addActionListener(this);

        buttonChartCompare.setActionCommand("CHART_COMPARE");
        buttonChartCompare.addActionListener(this);

        buttonSetup.setFocusable(false);
        buttonTechnicalAnalyze.setFocusable(false);
        buttonChartCompare.setFocusable(false);

        Insets zeroMargin = new Insets(0, 0, 0, 0);
        buttonSetup.setMargin(zeroMargin);
        buttonTechnicalAnalyze.setMargin(zeroMargin);
        buttonChartCompare.setMargin(zeroMargin);

        buttonPrinte = createToggleIconButton("resource/images/chart/chart_print_on.gif",
                                              "resource/images/chart/chart_print_off.gif", ResManager
                                                      .getText("ChartPanel.Print"), "PRINTE_CHART", this);

        buttonExportToPicture = createToggleIconButton("resource/images/chart/Export_icon.gif",
                                                       "resource/images/chart/Export_icon_press.gif", ResManager
                                                               .getText("ChartPanel.Export.Chart"),
                                                       "EXPOERT_CHART_TO_PICTURE", this);
        double bigBtnWidth1 = 105 / 1024D;
        double bigBtnWidth = 82 / 1024D;
        double btnWidth = 21 / 1024D;
        double hg = 2 / 1024D;
        double hs = 12 / 1024D;
        double gap = 3 / 1024D;
        if (isViewType(IQChartScreen.VIEW_TYPE_CHART_QUOTE)) {
            bigBtnWidth1 = 107 / 827D;
            bigBtnWidth = 82 / 827D;
            btnWidth = 21 / 827D;
            hg = 2 / 827D;
            hs = 12 / 827D;
        } else if (isViewType(IQChartScreen.VIEW_TYPE_HALF_VERTICAL)) {
            bigBtnWidth1 = 50 / 563D;
            bigBtnWidth = 75 / 563D;
            btnWidth = 21 / 563D;
            hg = 2 / 563D;
            hs = 10 / 563D;
        }
//        TableLayout topToolPaneLayout = new TableLayout(new double[][] {
//                { 0, bigBtnWidth, hg, btnWidth, hg, btnWidth, hg, btnWidth, hg, btnWidth, hs + 5 * hg, btnWidth, hg,
//                        btnWidth, hs, btnWidth - 5 * hg, hg, btnWidth, hg, btnWidth, hg, btnWidth, hg, btnWidth, hg,
//                        btnWidth, hg, btnWidth, hg, btnWidth, hg, btnWidth, hs, btnWidth, hg, btnWidth, hg, btnWidth,
//                        hg, btnWidth, hs, btnWidth, hg, btnWidth, hg, btnWidth, hs, btnWidth, hg, btnWidth, hs,
//                        bigBtnWidth1, gap, 110 / 1024D, gap, 105 / 1024D, TableLayout.FILL },
//                { 3 / 28d, 22 / 28d, 3 / 28d } });
        
        // to fix MQ Ti, Setup Button auto resize
        JPanel buttonPanel = null;
        if (isViewType(IQChartScreen.VIEW_TYPE_CHART_QUOTE) || isViewType(IQChartScreen.VIEW_TYPE_HALF_VERTICAL)) {
            info.clearthought.layout.TableLayout topToolPaneLayout = new info.clearthought.layout.TableLayout(new double[][] {
                    { 0, bigBtnWidth, hg, btnWidth, hg, btnWidth, hg, btnWidth, hg, btnWidth, hs + 5 * hg, btnWidth, hg,
                            btnWidth, hs, btnWidth - 5 * hg, hg, btnWidth, hg, btnWidth, hg, btnWidth, hg, btnWidth, hg,
                            btnWidth, hg, btnWidth, hg, btnWidth, hg, btnWidth, hs, btnWidth, hg, btnWidth, hg, btnWidth,
                            hg, btnWidth, hs, btnWidth, hg, btnWidth, hg, btnWidth, hs, btnWidth, hg, btnWidth, hs,
                            bigBtnWidth1, gap, 110 / 1024D, gap, 105 / 1024D, info.clearthought.layout.TableLayout.FILL },
                    { 3 / 28d, 22 / 28d, 3 / 28d } });
            buttonPanel = new JPanel(topToolPaneLayout);
            buttonPanel.setBackground(new Color(200, 220, 250));
            buttonPanel.add(buttonHandDragged, "3, 1");
            buttonPanel.add(buttonRecordSelect, "5, 1");
            buttonPanel.add(buttonValueCursor, "7, 1");
            buttonPanel.add(buttonZoomInDragged, "9, 1");
            buttonPanel.add(buttonZoomIn, "11, 1");
            buttonPanel.add(buttonZoomOut, "13, 1");

            buttonPanel.add(buttonCandlestickChart, "33, 1");
            buttonPanel.add(buttonHighLowChart, "35, 1");
            buttonPanel.add(buttonLineChart, "37, 1");
            buttonPanel.add(buttonAreaChart, "39, 1");

            buttonPanel.add(buttonBothGridLines, "41, 1");
            buttonPanel.add(buttonHorizontalGridLines, "43, 1");
            buttonPanel.add(buttonVerticalGridLines, "45, 1");

            TVBModelButton = new IQButton();
            TVBModelButton.setFocusPainted(false);
            TVBModelButton.setActionCommand("TVB_MODEL");
            TVBModelButton.setMargin(zeroMargin);
            TVBModelButton.addActionListener(this);

            compateChartButton = new IQButton();
            compateChartButton.setFocusPainted(false);
            compateChartButton.setActionCommand("IQ_COMPARE_MODEL");
            compateChartButton.setMargin(zeroMargin);
            compateChartButton.addActionListener(this);

            buttonPanel.add(buttonTechnicalAnalyze, "51, 1");
            if (isViewType(IQChartScreen.VIEW_TYPE_CHART_QUOTE)) {
                buttonPanel.add(timePeriodSelectPane, "17, 1, 31, 1");
                topToolPaneLayout.setColumn(1, 0);

                topToolPaneLayout.setColumn(49, 0);
                topToolPaneLayout.setColumn(50, 0);
                topToolPaneLayout.setColumn(47, 0);
                
                buttonPanel.add(buttonSetup, "53, 1");

            } else if (isViewType(IQChartScreen.VIEW_TYPE_HALF_VERTICAL)) {
                topToolPaneLayout.setColumn(10, hs);
                topToolPaneLayout.setColumn(14, hs);
                topToolPaneLayout.setColumn(32, hs);
                topToolPaneLayout.setColumn(48, hs);
                topToolPaneLayout.setColumn(46, 0);
                topToolPaneLayout.setColumn(47, 0);
                topToolPaneLayout.setColumn(49, 0);
                topToolPaneLayout.setColumn(50, 0);
                topToolPaneLayout.setColumn(51, bigBtnWidth);
                topToolPaneLayout.setColumn(1, bigBtnWidth);
                buttonPanel.add(timePeriodSelectPane, "1, 1");
                for (int i = 14; i <= 31; i++) {
                    topToolPaneLayout.setColumn(i, 0);
                }
                buttonPanel.add(buttonSetup, "53, 1");
            }
        } else {
            TableLayout topToolPaneLayout = new TableLayout(new double[][] {
                    { 0, bigBtnWidth, hg, btnWidth, hg, btnWidth, hg, btnWidth, hg, btnWidth, hs + 5 * hg, btnWidth, hg,
                            btnWidth, hs, btnWidth - 5 * hg, hg, btnWidth, hg, btnWidth, hg, btnWidth, hg, btnWidth, hg,
                            btnWidth, hg, btnWidth, hg, btnWidth, hg, btnWidth, hs, btnWidth, hg, btnWidth, hg, btnWidth,
                            hg, btnWidth, hs, btnWidth, hg, btnWidth, hg, btnWidth, hs, btnWidth, hg, btnWidth, hs,
                            bigBtnWidth1, gap, 110 / 1024D, gap, 105 / 1024D, TableLayout.FILL },
                    { 3 / 28d, 22 / 28d, 3 / 28d } });
            buttonPanel = new JPanel(topToolPaneLayout);
            buttonPanel.setBackground(new Color(200, 220, 250));
            buttonPanel.add(buttonHandDragged, "3, 1");
            buttonPanel.add(buttonRecordSelect, "5, 1");
            buttonPanel.add(buttonValueCursor, "7, 1");
            buttonPanel.add(buttonZoomInDragged, "9, 1");
            buttonPanel.add(buttonZoomIn, "11, 1");
            buttonPanel.add(buttonZoomOut, "13, 1");

            buttonPanel.add(buttonCandlestickChart, "33, 1");
            buttonPanel.add(buttonHighLowChart, "35, 1");
            buttonPanel.add(buttonLineChart, "37, 1");
            buttonPanel.add(buttonAreaChart, "39, 1");

            buttonPanel.add(buttonBothGridLines, "41, 1");
            buttonPanel.add(buttonHorizontalGridLines, "43, 1");
            buttonPanel.add(buttonVerticalGridLines, "45, 1");

            TVBModelButton = new IQButton();
            TVBModelButton.setFocusPainted(false);
            TVBModelButton.setActionCommand("TVB_MODEL");
            TVBModelButton.setMargin(zeroMargin);
            TVBModelButton.addActionListener(this);

            compateChartButton = new IQButton();
            compateChartButton.setFocusPainted(false);
            compateChartButton.setActionCommand("IQ_COMPARE_MODEL");
            compateChartButton.setMargin(zeroMargin);
            compateChartButton.addActionListener(this);

            buttonPanel.add(buttonTechnicalAnalyze, "51, 1");
            if (isViewType(IQChartScreen.VIEW_TYPE_NORMAL)) {
                // change layout by Rocky for export Picture Button.
                buttonPanel.add(buttonExportToPicture, "47, 1");
                buttonPanel.add(buttonPrinte, "49, 1");
                // end of change of layout by Rocky for export Picture Button.
                buttonPanel.add(timePeriodSelectPane, "17, 1, 31, 1");
                buttonPanel.add(buttonSetup, "1, 1");
                if (AccessRightController.getInstance().isTVB_Mode()) {
                    buttonPanel.add(TVBModelButton, "55, 1");
                }
                buttonPanel.add(compateChartButton, "53, 1");
            }
        }
//        JPanel buttonPanel = new JPanel(topToolPaneLayout);
//        buttonPanel.setBackground(new Color(200, 220, 250));
//        buttonPanel.add(buttonHandDragged, "3, 1");
//        buttonPanel.add(buttonRecordSelect, "5, 1");
//        buttonPanel.add(buttonValueCursor, "7, 1");
//        buttonPanel.add(buttonZoomInDragged, "9, 1");
//        buttonPanel.add(buttonZoomIn, "11, 1");
//        buttonPanel.add(buttonZoomOut, "13, 1");
//
//        buttonPanel.add(buttonCandlestickChart, "33, 1");
//        buttonPanel.add(buttonHighLowChart, "35, 1");
//        buttonPanel.add(buttonLineChart, "37, 1");
//        buttonPanel.add(buttonAreaChart, "39, 1");
//
//        buttonPanel.add(buttonBothGridLines, "41, 1");
//        buttonPanel.add(buttonHorizontalGridLines, "43, 1");
//        buttonPanel.add(buttonVerticalGridLines, "45, 1");
//
//        TVBModelButton = new IQButton();
//        TVBModelButton.setFocusPainted(false);
//        TVBModelButton.setActionCommand("TVB_MODEL");
//        TVBModelButton.setMargin(zeroMargin);
//        TVBModelButton.addActionListener(this);
//
//        compateChartButton = new IQButton();
//        compateChartButton.setFocusPainted(false);
//        compateChartButton.setActionCommand("IQ_COMPARE_MODEL");
//        compateChartButton.setMargin(zeroMargin);
//        compateChartButton.addActionListener(this);
//
//        buttonPanel.add(buttonTechnicalAnalyze, "51, 1");
//        if (isViewType(IQChartScreen.VIEW_TYPE_NORMAL)) {
//            // change layout by Rocky for export Picture Button.
//            buttonPanel.add(buttonExportToPicture, "47, 1");
//            buttonPanel.add(buttonPrinte, "49, 1");
//            // end of change of layout by Rocky for export Picture Button.
//            buttonPanel.add(timePeriodSelectPane, "17, 1, 31, 1");
//            buttonPanel.add(buttonSetup, "1, 1");
//            if (AccessRightController.getInstance().isTVB_Mode()) {
//                buttonPanel.add(TVBModelButton, "55, 1");
//            }
//            buttonPanel.add(compateChartButton, "53, 1");
//        } else if (isViewType(IQChartScreen.VIEW_TYPE_CHART_QUOTE)) {
//            buttonPanel.add(timePeriodSelectPane, "17, 1, 31, 1");
//            topToolPaneLayout.setColumn(1, 0);
//
//            topToolPaneLayout.setColumn(49, 0);
//            topToolPaneLayout.setColumn(50, 0);
//            topToolPaneLayout.setColumn(47, 0);
//            
//            buttonPanel.add(buttonSetup, "53, 1");
//
//        } else if (isViewType(IQChartScreen.VIEW_TYPE_HALF_VERTICAL)) {
//            topToolPaneLayout.setColumn(10, hs);
//            topToolPaneLayout.setColumn(14, hs);
//            topToolPaneLayout.setColumn(32, hs);
//            topToolPaneLayout.setColumn(48, hs);
//            topToolPaneLayout.setColumn(46, 0);
//            topToolPaneLayout.setColumn(47, 0);
//            topToolPaneLayout.setColumn(49, 0);
//            topToolPaneLayout.setColumn(50, 0);
//            topToolPaneLayout.setColumn(51, bigBtnWidth);
//            topToolPaneLayout.setColumn(1, bigBtnWidth);
//            buttonPanel.add(timePeriodSelectPane, "1, 1");
//            for (int i = 14; i <= 31; i++) {
//                topToolPaneLayout.setColumn(i, 0);
//            }
//            buttonPanel.add(buttonSetup, "53, 1");
//        }
        return buttonPanel;
    }

    JToggleButton button1Min;
    JToggleButton button5Min;
    JToggleButton button15Min;
    JToggleButton button30Min;
    JToggleButton buttonHour;
    JToggleButton buttonDaily;
    JToggleButton buttonWeekly;
    JToggleButton buttonMonthly;
    IQComboBox timePeriodComboBox;

    private JPanel createTimePeriodSelectPane() {
        if (isViewType(IQChartScreen.VIEW_TYPE_HALF_VERTICAL)) {
            final Vector<String> items = new Vector<String>(8);
            items.add("1 Min");
            items.add("5 Min");
            items.add("15 Min");
            items.add("30 Min");
            items.add("60 Min");
            items.add("Daily");
            items.add("Weekly");
            items.add("Monthly");
            timePeriodComboBox = new IQComboBox(items);
            timePeriodComboBox.setSelectedIndex(5);
            
            timePeriodComboBox.addItemListener(new ItemListener() {

                public void itemStateChanged(ItemEvent e) {
                    if (e.getStateChange() == ItemEvent.SELECTED) {
                        Object selectedItem = e.getItem();
                        if (items.get(0).equals(selectedItem)) {
                            if (isChartType(TYPE_1_MIN)) {
                                return;
                            }
                            if (currentCode != "" && currentCode != null)
                                cleardata();
                            setChartType(TYPE_1_MIN);
                            parent.ChangeChartType("I1");
                            return;
                        }
                        if (items.get(1).equals(selectedItem)) {
                            if (isChartType(TYPE_5_MIN)) {
                                return;
                            }
                            if (currentCode != "" && currentCode != null)
                                cleardata();
                            setChartType(TYPE_5_MIN);
                            parent.ChangeChartType("I5S2");
                            return;
                        }
                        if (items.get(2).equals(selectedItem)) {
                            if (isChartType(TYPE_15_MIN)) {
                                return;
                            }
                            if (currentCode != "" && currentCode != null)
                                cleardata();
                            setChartType(TYPE_15_MIN);
                            parent.ChangeChartType("I15");
                            return;
                        }
                        if (items.get(3).equals(selectedItem)) {
                            if (isChartType(TYPE_30_MIN)) {
                                return;
                            }
                            if (currentCode != "" && currentCode != null)
                                cleardata();
                            setChartType(TYPE_30_MIN);
                            parent.ChangeChartType("I30");
                            return;
                        }
                        if (items.get(4).equals(selectedItem)) {
                            if (isChartType(TYPE_60_MIN)) {
                                return;
                            }
                            if (currentCode != "" && currentCode != null)
                                cleardata();
                            setChartType(TYPE_60_MIN);
                            parent.ChangeChartType("I60");
                            return;
                        }
                        if (items.get(5).equals(selectedItem)) {
                            if (isChartType(TYPE_DAILY)) {
                                return;
                            }
                            if (currentCode != "" && currentCode != null)
                                cleardata();
                            setChartType(TYPE_DAILY);
                            parent.ChangeChartType("I100");
                            return;
                        }
                        if (items.get(6).equals(selectedItem)) {
                            if (isChartType(TYPE_WEEKLY)) {
                                return;
                            }
                            if (currentCode != "" && currentCode != null)
                                cleardata();
                            setChartType(TYPE_WEEKLY);
                            parent.ChangeChartType("I101");
                            return;
                        }
                        if (items.get(7).equals(selectedItem)) {
                            if (isChartType(TYPE_MONTHLY)) {
                                return;
                            }
                            if (currentCode != "" && currentCode != null)
                                cleardata();
                            setChartType(TYPE_MONTHLY);
                            parent.ChangeChartType("I102");
                            return;
                        }
                    }
                };
            });

            //JPanel result = new JPanel(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
            JPanel result = new JPanel(new info.clearthought.layout.TableLayout(
                    new double[][] { { info.clearthought.layout.TableLayout.FILL }, { info.clearthought.layout.TableLayout.FILL } }));
            result.add(timePeriodComboBox, "0, 0");
            return result;
        }
        JToggleButton buttonEnter = createToggleIconButton("resource/images/chart/enter_on.gif",
                                                           "resource/images/chart/enter_off.gif", null, "ENTER_TICK",
                                                           this);

        button1Min = createToggleIconButton("resource/images/chart/tick_1m_on.gif",
                                            "resource/images/chart/tick_1m_off.gif", ResManager
                                                    .getText("ChartPanel.1.min"), "TICK_1MINUTE", this);
        button5Min = createToggleIconButton("resource/images/chart/tick_5m_on.gif",
                                            "resource/images/chart/tick_5m_off.gif", ResManager
                                                    .getText("ChartPanel.5.min"), "TICK_5MINUTE", this);
        button15Min = createToggleIconButton("resource/images/chart/tick_15m_on.gif",
                                             "resource/images/chart/tick_15m_off.gif", ResManager
                                                     .getText("ChartPanel.15.min"), "TICK_15MINUTE", this);
        button30Min = createToggleIconButton("resource/images/chart/tick_30m_on.gif",
                                             "resource/images/chart/tick_30m_off.gif", ResManager
                                                     .getText("ChartPanel.30.min"), "TICK_30MINUTE", this);
        buttonHour = createToggleIconButton("resource/images/chart/tick_hour_on.gif",
                                            "resource/images/chart/tick_hour_off.gif", ResManager
                                                    .getText("ChartPanel.Hourly"), "TICK_60MINUTE", this);
        buttonDaily = createToggleIconButton("resource/images/chart/tick_day_on.gif",
                                             "resource/images/chart/tick_day_off.gif", ResManager
                                                     .getText("ChartPanel.Daily"), "TICK_DAILY", this);
        buttonWeekly = createToggleIconButton("resource/images/chart/tick_week_on.gif",
                                              "resource/images/chart/tick_week_off.gif", ResManager
                                                      .getText("ChartPanel.Weekly"), "TICK_WEEKLY", this);
        buttonMonthly = createToggleIconButton("resource/images/chart/tick_month_on.gif",
                                               "resource/images/chart/tick_month_off.gif", ResManager
                                                       .getText("ChartPanel.Monthly"), "TICK_MONTHLY", this);

        timeTypeBtnGroup.add(buttonEnter);
        timeTypeBtnGroup.add(button1Min);
        timeTypeBtnGroup.add(button5Min);
        timeTypeBtnGroup.add(button15Min);
        timeTypeBtnGroup.add(button30Min);
        timeTypeBtnGroup.add(buttonHour);
        timeTypeBtnGroup.add(buttonDaily);
        timeTypeBtnGroup.add(buttonWeekly);
        timeTypeBtnGroup.add(buttonMonthly);
        buttonDaily.setSelected(true);
        double btnWidth = 21 / 182D;
        double hg = 2 / 182D;
        JPanel result = new JPanel(new TableLayout(new double[][] {
                { 0, 0, btnWidth, hg, btnWidth, hg, btnWidth, hg, btnWidth, hg, btnWidth, hg, btnWidth, hg, btnWidth,
                        hg, btnWidth }, { TableLayout.FILL } }));
        result.add(button1Min, "2, 0");
        result.add(button5Min, "4, 0");
        result.add(button15Min, "6, 0");
        result.add(button30Min, "8, 0");
        result.add(buttonHour, "10, 0");
        result.add(buttonDaily, "12, 0");
        result.add(buttonWeekly, "14, 0");
        result.add(buttonMonthly, "16, 0");
        result.setOpaque(false);
        return result;
    }

    private JToggleButton createToggleIconButton(String normalIconPath, String selectedIconPath, String tooltip,
            String command, ActionListener l) {
        JToggleButton button = new JToggleButton(getImageIcon(normalIconPath));
        button.setUI(ScaleIconButtonUI.getDefaultUI());
        if (selectedIconPath != null) {
            button.setSelectedIcon(getImageIcon(selectedIconPath));
        }
        if (command != null) {
            button.setActionCommand(command);
        }
        if (tooltip != null) {
            button.setToolTipText(tooltip);
        }
        if (l != null) {
            button.addActionListener(l);
        }
        button.setMargin(zeroMargins);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setFocusable(false);
        return button;
    }

    static Map<String, ImageIcon> iconMap = new HashMap<String, ImageIcon>();

    public static ImageIcon getImageIcon(String iconPath) {
        ImageIcon result = iconMap.get(iconPath);
        if (result == null) {
            result = new ImageIcon(ETChartPanel.class.getClassLoader().getResource(iconPath));
            iconMap.put(iconPath, result);
        }
        return result;
    }

    private void initComparisonChartView() {
        initComparisonCtrlAndInfoPane();
        tableLayout.setRow(0, TableLayout.PREFERRED);
        bodyPane.add(comparisonCtrlAndInfoPane, "0, 0");

        NumberAxis rangeAxis = new NumberAxis();
        rangeAxis.setTickLabelPaint(normalTextColor);
        rangeAxis.setAutoRangeIncludesZero(false);
        rangeAxis.setAutoRange(true);
        comparisonPlot = new ETXYPlot(null, this.domainAxisDate, rangeAxis, new StandardXYItemRenderer() {
            public Paint getSeriesPaint(int series) {
                return getComparisonSeriesColor(series);
            }
        });
        comparisonPlot.setBackgroundPaint(chartBackground);
        comparisonPlot.setRangeCrosshairLockedOnData(false);
        comparisonPlot.setRangeAxisLocation(AxisLocation.BOTTOM_OR_RIGHT);
        AxisSpace domainSpace = new AxisSpace();
        domainSpace.setLeft(6);
        domainSpace.setRight(55);
        comparisonPlot.setFixedRangeAxisSpace(domainSpace);

        this.chartPanel.setChart(new JFreeChart(this.title, JFreeChart.DEFAULT_TITLE_FONT, comparisonPlot, false));
        this.setTitleFont();
        this.chartPanel.getChart().setBackgroundPaint(null);
        bodyPane.validate();
    }

    public void setToolBarButtonState() {
        if (this.compareChartController == null || this.compareChartController.isThisModel(ChartModel.NORMAL)) {
            int i = 0;
            Enumeration<AbstractButton> timeBtns = timeTypeBtnGroup.getElements();
            while (timeBtns.hasMoreElements()) {
                if (i >= 6) {
                    break;
                }
                timeBtns.nextElement().setEnabled(true);
            }
            Enumeration<AbstractButton> styleBtns = styleBtnGroup.getElements();
            while (styleBtns.hasMoreElements()) {
                styleBtns.nextElement().setEnabled(true);
            }
            buttonBothGridLines.setEnabled(true);
            buttonVerticalGridLines.setEnabled(true);
            buttonHorizontalGridLines.setEnabled(true);
            if (buttonChartCompare.isSelected()) {
                buttonChartCompare.setSelected(false);
            }
            this.displayCandlestickChart();
            return;
        }
        if (this.compareChartController != null && this.compareChartController.isThisModel(ChartModel.COMPARE)) {
            int i = 0;
            Enumeration<AbstractButton> timeBtns = timeTypeBtnGroup.getElements();
            while (timeBtns.hasMoreElements()) {
                if (i >= 6) {
                    break;
                }
                timeBtns.nextElement().setEnabled(false);
                i++;
            }
            Enumeration<AbstractButton> styleBtns = styleBtnGroup.getElements();
            while (styleBtns.hasMoreElements()) {
                styleBtns.nextElement().setEnabled(false);
            }
            buttonBothGridLines.setEnabled(false);
            buttonVerticalGridLines.setEnabled(false);
            buttonHorizontalGridLines.setEnabled(false);
            this.displayLineChart();
        }
    }

    private void initComparisonCtrlAndInfoPane() {
        comparisonDateRangeTipLabel = new JLabel(timeComparisonTip);
        comparisonDateRangeTipLabel.setFont(cnFont);
        comparisonStartDateField = new JTextField();
        comparisonEndDateField = new JTextField();
        comparisonStartDateField.setBorder(null);
        comparisonEndDateField.setBorder(null);
        comparisonStartDateField.setBackground(null);
        comparisonEndDateField.setBackground(null);
        comparisonStartDateField.setFocusable(false);
        comparisonEndDateField.setFocusable(false);
        comparisonStartDateField.setForeground(Color.BLUE);
        comparisonEndDateField.setForeground(Color.BLUE);
        comparisonStartDateField.setActionCommand("COMPARISON_START_DATE");
        comparisonEndDateField.setActionCommand("COMPARISON_END_DATE");
        comparisonActionListener = new ActionListener() {

            public void actionPerformed(ActionEvent e) {
                String actionCommand = e.getActionCommand();
                if ("COMPARISON_START_DATE".equals(actionCommand) || "COMPARISON_END_DATE".equals(actionCommand)) {
                    String startDateStr = comparisonStartDateField.getText();
                    String endDateStr = comparisonEndDateField.getText();
                    if (!startDateStr.matches("\\d{2}/\\d{2}/\\d{4}")) {
                        isPopupMsg = true;
                        Util.showMessageDialog(ETChartPanel.this, dateNotMatchesMessage);
                        comparisonStartDateField.requestFocusInWindow();
                        isPopupMsg = false;
                        return;
                    }
                    if (!endDateStr.matches("\\d{2}/\\d{2}/\\d{4}")) {
                        isPopupMsg = true;
                        Util.showMessageDialog(ETChartPanel.this, dateNotMatchesMessage);
                        comparisonEndDateField.requestFocusInWindow();
                        isPopupMsg = false;
                        return;
                    }
                    Date startDate = null;
                    Date endDate = null;
                    try {
                        startDate = curTimeFormat.parse(startDateStr);
                    } catch (ParseException e1) {
                        isPopupMsg = true;
                        Util.showMessageDialog(ETChartPanel.this, dateNotMatchesMessage);
                        comparisonStartDateField.requestFocusInWindow();
                        isPopupMsg = false;
                        return;
                    }
                    try {
                        endDate = curTimeFormat.parse(endDateStr);
                    } catch (ParseException e1) {
                        isPopupMsg = true;
                        Util.showMessageDialog(ETChartPanel.this, dateNotMatchesMessage);
                        comparisonEndDateField.requestFocusInWindow();
                        isPopupMsg = false;
                        return;
                    }
                    if (startDate.before(ComTimeList.get(0)) || endDate.after(ComTimeList.get(ComTimeList.size() - 1))) {
                        isPopupMsg = true;
                        String temp = datePastMessage;
                        temp = temp.replace("startDate", curTimeFormat.format(ComTimeList.get(0)));
                        temp = temp.replace("endDate", curTimeFormat.format(ComTimeList.get(ComTimeList.size() - 1)));
                        Util.showMessageDialog(ETChartPanel.this, temp);
                        ((JTextField) e.getSource()).requestFocusInWindow();
                        isPopupMsg = false;
                        return;
                    }
                    if (startDate.after(endDate) || ETChartUtil.isSameDate(startDate, endDate, 0)) {
                        isPopupMsg = true;
                        Util.showMessageDialog(ETChartPanel.this, enddate_before_startDateMessage);
                        ((JTextField) e.getSource()).requestFocusInWindow();
                        isPopupMsg = false;
                        return;
                    }
                    comparisonStartDateField.setFocusable(false);
                    comparisonEndDateField.setFocusable(false);
                    comparisonStartDateField.setBackground(null);
                    comparisonEndDateField.setBackground(null);
                    if (parent != null) {
                        parent.setFocus();
                    }
                    processComparisonDateRangeChanged(startDate, endDate);
                    return;
                }
                if ("COMPARISON_TYPE_PERCENT".equals(actionCommand)) {
                    parent.setFocus();
                    setComparisonType(true);
                    return;
                }
                if ("COMPARISON_TYPE_PRICE".equals(actionCommand)) {
                    parent.setFocus();
                    setComparisonType(false);
                    return;
                }
            }
        };
        comparisonStartDateField.addActionListener(comparisonActionListener);
        comparisonEndDateField.addActionListener(comparisonActionListener);
        MouseAdapter dateRangeMouselistener = new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                if (e.getSource() instanceof JTextField) {
                    shouldDefaultFocus = false;
                    JTextField editor = (JTextField) e.getSource();
                    editor.setFocusable(true);
                    editor.requestFocusInWindow();
                }
            }
        };
        comparisonStartDateField.addMouseListener(dateRangeMouselistener);
        comparisonEndDateField.addMouseListener(dateRangeMouselistener);
        FocusListener comparisonDateRangeFocusLilstener = new FocusListener() {

            public void focusGained(FocusEvent e) {
                if (e.getSource() instanceof JTextField) {
                    JTextField editor = (JTextField) e.getSource();
                    editor.setBackground(Color.green);
                    shouldDefaultFocus = true;
                }
            }

            public void focusLost(FocusEvent e) {
                if (e.getSource() instanceof JTextField) {
                    if (isPopupMsg) {
                        return;
                    }
                    JTextField editor = (JTextField) e.getSource();
                    editor.setBackground(null);
                    editor.setFocusable(false);
                    if (editor == comparisonStartDateField) {
                        comparisonStartDateField.setText(curTimeFormat.format(startDate));
                    } else if (editor == comparisonEndDateField) {
                        comparisonEndDateField.setText(curTimeFormat.format(endDate));
                    }
                }
            }
        };
        comparisonStartDateField.addFocusListener(comparisonDateRangeFocusLilstener);
        comparisonEndDateField.addFocusListener(comparisonDateRangeFocusLilstener);
        JLabel separetor1 = new JLabel("-");

        JLabel comparisonTypeTipLabel = new JLabel(typeComparisonTip);
        comparisonTypeTipLabel.setFont(cnFont);
        JButton comparisonTypePctBtn = createNoBorderTextButton(comparisonPercentageBtnTip, "COMPARISON_TYPE_PERCENT",
                                                                comparisonActionListener);
        comparisonTypePctBtn.setFont(cnFont);
        JSeparator separetor2 = new JSeparator(JSeparator.VERTICAL);
        separetor2.setForeground(Color.black);
        JButton comparisonTypePriceBtn = createNoBorderTextButton(comparisonPriceBtnTip, "COMPARISON_TYPE_PRICE",
                                                                  comparisonActionListener);
        comparisonTypePriceBtn.setFont(cnFont);

        JPanel comparisonCtrlPane = new JPanel(new TableLayout(new double[][] {
                { 50, 65, 5, 65, 25, 30, 49, 1, 30, TableLayout.FILL }, { TableLayout.FILL } }));
        comparisonCtrlPane.add(comparisonDateRangeTipLabel, "0, 0");
        comparisonCtrlPane.add(comparisonStartDateField, "1, 0");
        comparisonCtrlPane.add(separetor1, "2, 0, LEFT, CENTER");
        comparisonCtrlPane.add(comparisonEndDateField, "3, 0");
        comparisonCtrlPane.add(comparisonTypeTipLabel, "5, 0");
        comparisonCtrlPane.add(comparisonTypePctBtn, "6, 0");
        comparisonCtrlPane.add(separetor2, "7, 0");
        comparisonCtrlPane.add(comparisonTypePriceBtn, "8, 0");

        comparisonInfoTable = new ChartComparisonInfoTable(null) {
            private static final long serialVersionUID = 1L;

            Color headerColor = new Color(140, 140, 140);

            public Color getCellForeground(int row, int column) {
                if (row == -1) {
                    return headerColor;
                }
                if (column == 2 || column == 3) {
                    if (row != -1) {
                        return getComparisonSeriesColor(row);
                    }
                }
                return super.getCellForeground(row, column);
            }
        };
        comparisonInfoTable.setCloseIcon(getImageIcon("resource/images/chart/plot_remove.gif"));
        comparisonInfoTable.setEditIcon(getImageIcon("resource/images/chart/plot_edit.gif"));
        comparisonInfoTable.setValueFont(cnFont);
        comparisonInfoTable.setHeaderFont(cnFont);
        Util.setColumnWidth(comparisonInfoTable, ChartComparisonInfoTable.widths);
        JPanel comparisonCodeInfoPane = new JPanel(new TableLayout(new double[][] { { 610, TableLayout.FILL },
                { 20, TableLayout.PREFERRED } }));
        comparisonCodeInfoPane.add(comparisonInfoTable.getTableHeader(), "0, 0, LEFT, BOTTOM");
        comparisonCodeInfoPane.add(comparisonInfoTable, "0, 1, LEFT, TOP");
        comparisonCodeInfoPane.setBorder(BorderFactory.createLineBorder(new Color(140, 140, 140), 1));

        ChartComparisonInfoTable.CellValueChangedListener comparisonInfoEditListener = new ChartComparisonInfoTable.CellValueChangedListener() {

            public void cellValueChanged(int row, int column, Object oldValue, Object newValue) {
                parent.setFocus();
                processComparisonCodeChanged(row, (String) oldValue, (String) newValue);
            }

            public void rowRemoved(int row, Object oldRowValue) {
                parent.setFocus();
                if (oldRowValue instanceof ComparisonCodeInfo) {
                    processComparisonCodeRemoved(row, ((ComparisonCodeInfo) oldRowValue).getCode());
                }
            }

            public void cellEditCanceled() {
                if (shouldDefaultFocus) {
                    parent.setFocus();
                }
            }

        };
        comparisonInfoTable.addCellValueChangedListener(comparisonInfoEditListener);

        comparisonCtrlAndInfoPane = new JPanel(new TableLayout(new double[][] { { 15, TableLayout.FILL, 65 },
                { 4, 14, 4, TableLayout.PREFERRED, 1 } }));
        this.comparisonCtrlAndInfoPane.add(comparisonCtrlPane, "1, 1");
        this.comparisonCtrlAndInfoPane.add(comparisonCodeInfoPane, "1, 3");
    }

    ChartComparisonInfoTable comparisonInfoTable;
    JPanel comparisonCtrlAndInfoPane;
    JLabel comparisonDateRangeTipLabel;
    JTextField comparisonStartDateField;
    JTextField comparisonEndDateField;
    ActionListener comparisonActionListener;
    ArrayList<JButton> comparisonRelatedCodeButtonList = new ArrayList<JButton>(10);
    Date startDate;
    Date endDate;
    boolean shouldDefaultFocus = true;
    boolean isPopupMsg = false;

    public boolean isShouldDefaultFocus(MouseEvent e) {
        if (isChartMode(COMPARISON_MODE)) {
            if (e.getSource() == comparisonStartDateField || e.getSource() == comparisonEndDateField
                    || e.getSource() == comparisonInfoTable
                    || e.getSource() == comparisonInfoTable.getEditorComponent() || isPopupMsg) {
                return false;
            }
        }
        return true;
    }

    protected void processComparisonCodeRemoved(int row, String oldCode) {
        for (int i = 0; i < ComparisonList.size(); i++) {
            ChartComparison t1 = ComparisonList.get(i);
            if (t1.getCode().equals(oldCode)) {
                if (i == ComparisonList.size() - 1) {
                    currentCode = "";
                    parent.currenstockInfoPanel.clearData();
                }
                ComparisonList.remove(i);
                break;
            }
        }
        reMakeComparison();
    }

    protected void processComparisonCodeChanged(int row, String oldCode, String newCode) {
        for (int i = 0; i < ComparisonList.size(); i++) {
            ChartComparison t1 = ComparisonList.get(i);
            if (t1.getCode().equals(newCode)) {
                return;
            }
        }
        for (int i = 0; i < ComparisonList.size(); i++) {
            ChartComparison t1 = ComparisonList.get(i);
            if (t1.getCode().equals(oldCode)) {
                t1.setCode(newCode);
                t1.setType(0);
                t1.setDataset(null);
                t1.setName(null);
                ComparisonList.set(i, t1);
                break;
            }
        }
        this.parent.changeComparisonCode(newCode, oldCode, 0, 0);
    }

    private void processComparisonDateRangeChanged(Date startDate, Date endDate) {
        this.startDate = startDate;
        this.endDate = endDate;
        refreshChartComparison();
    }

    boolean isTypePercentage = false;

    protected void setComparisonType(boolean isTypePercentage) {
        if (this.isTypePercentage == isTypePercentage) {
            return;
        }
        this.isTypePercentage = isTypePercentage;
        reMakeComparison();
    }

    public boolean IsPercent() {
        return this.isTypePercentage;
    }

    protected Color getComparisonSeriesColor(int index) {
        if (index == 0) {
            return Color.red;
        } else if (index == 1) {
            return Color.green;
        } else if (index == 2) {
            return Color.blue;
        } else if (index == 3) {
            return Color.orange;
        }
        return Color.cyan;
    }

    public synchronized void refreshChartComparison() {
        if (!isChartMode(COMPARISON_MODE)) {
            return;
        }
        // TODO update range info
        // update comparison info
        final List<ComparisonCodeInfo> comparisonInfoList = new ArrayList<ComparisonCodeInfo>();
        // update chart view
        // the data can be group to 2 group by condition,
        // if have two group, it will have tow axis.
        final TimeSeriesCollection aSeriesGroup = new TimeSeriesCollection();
        final TimeSeriesCollection bSeriesGroup = new TimeSeriesCollection();

        int startIndex = 0;
        int endIndex = ComTimeList.size() - 1;
        if (startDate != null && endDate != null) {
            startIndex = Collections.binarySearch(ComTimeList, startDate);
            endIndex = Collections.binarySearch(ComTimeList, endDate);
            if (startIndex < 0) {
                startIndex = -startIndex - 1;
            }
            if (endIndex < 0) {
                endIndex = -endIndex - 1;
            }
        }
        int dummyCount = endIndex - startIndex + 1;

        double[] dummyArray = new double[1];
        setDataset(new DummyRangeOHLCDataset(new DefaultHighLowDataset("NONE", ComTimeList.toArray(new Date[0]),
                dummyArray, dummyArray, dummyArray, dummyArray, dummyArray), startIndex, dummyCount), true);

        int size = ComparisonList.size();
        for (int i = 0; i < size; i++) {
            ComparisonCodeInfo info = null;
            if (IsPercent()) {

                if (ComparisonList.get(i).getDataset() == null || ComparisonList.get(i).getpriceDataset() == null
                        || ComparisonList.get(i).getDataset().getItemCount(0) == 0
                        || ComparisonList.get(i).getpriceDataset().getItemCount(0) == 0) {
                    info = getComparisonInfo(new Object[] { ComparisonList.get(i).getCode(),
                            ComparisonList.get(i).getName(), null, null, null, null, null, null, null });
                    continue;
                }
                if (ComparisonList.get(i).getDataset().getItemCount(0) != ComTimeList.size()) {
                    break;
                }
                // System.out.println("refresh comparison code:"+ComparisonList.get(i).getCode());
                info = getComparisonInfo(getComparisonDataInfo(ComparisonList.get(i), startIndex, endIndex));
                comparisonInfoList.add(info);
                aSeriesGroup.addSeries(ETChartUtil
                        .createTimeSeries((ComparisonList.get(i).getCode() != null ? ComparisonList.get(i).getCode()
                                : String.valueOf(i)), new DummyRangeOHLCDataset((DefaultHighLowDataset) ComparisonList
                                .get(i).getDataset(), startIndex, dummyCount)));
            } else {
                if (i > 1)
                    break;
                if (ComparisonList.get(i).getDataset() == null
                        || ComparisonList.get(i).getDataset().getItemCount(0) == 0) {
                    info = getComparisonInfo(new Object[] { ComparisonList.get(i).getCode(),
                            ComparisonList.get(i).getName(), null, null, null, null, null, null, null });
                    continue;
                }
                if (ComparisonList.get(i).getDataset().getItemCount(0) != ComTimeList.size()) {
                    break;
                }
                // System.out.println("refresh comparison code:"+ComparisonList.get(i).getCode());
                info = getComparisonInfo(getComparisonDataInfo(ComparisonList.get(i), startIndex, endIndex));
                comparisonInfoList.add(info);

                if (i == 0) {
                    aSeriesGroup
                            .addSeries(ETChartUtil
                                    .createTimeSeries((ComparisonList.get(i).getCode() != null ? ComparisonList.get(i)
                                            .getCode() : String.valueOf(i)), new DummyRangeOHLCDataset(
                                            (DefaultHighLowDataset) ComparisonList.get(i).getDataset(), startIndex,
                                            dummyCount)));
                } else {
                    bSeriesGroup
                            .addSeries(ETChartUtil
                                    .createTimeSeries((ComparisonList.get(i).getCode() != null ? ComparisonList.get(i)
                                            .getCode() : String.valueOf(i)), new DummyRangeOHLCDataset(
                                            (DefaultHighLowDataset) ComparisonList.get(i).getDataset(), startIndex,
                                            dummyCount)));
                }
            }
        }

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                comparisonInfoTable.setDataList(comparisonInfoList);
                // display comparison chart
                if (IsPercent()) {
                    ((NumberAxis) comparisonPlot.getRangeAxis()).setNumberFormatOverride(NumberFormat
                            .getPercentInstance());
                    comparisonPlot.setDataset(0, aSeriesGroup);
                    comparisonPlot.setRangeAxis(1, null);
                    comparisonPlot.getFixedRangeAxisSpace().setLeft(6);
                } else {
                    if (aSeriesGroup.getSeriesCount() > 0) {
                        comparisonPlot.setDataset(0, aSeriesGroup);
                        ((NumberAxis) comparisonPlot.getRangeAxis()).setNumberFormatOverride(NumberFormat
                                .getNumberInstance());
                        comparisonPlot.setDataset(0, aSeriesGroup);
                    }
                    if (bSeriesGroup.getSeriesCount() > 0) {
                        comparisonPlot.setDataset(1, bSeriesGroup);
                        NumberAxis rangeAxis = new NumberAxis();
                        rangeAxis.setAutoRangeIncludesZero(false);
                        comparisonPlot.setRangeAxis(1, rangeAxis);
                        StandardXYItemRenderer renderer1 = new StandardXYItemRenderer();
                        renderer1.setSeriesPaint(0, getComparisonSeriesColor(1));
                        comparisonPlot.setRenderer(1, renderer1);
                        comparisonPlot.mapDatasetToRangeAxis(1, 1);
                        comparisonPlot.getFixedRangeAxisSpace().setLeft(50);
                    } else {
                        comparisonPlot.setRangeAxis(1, null);
                        comparisonPlot.getFixedRangeAxisSpace().setLeft(6);
                    }
                }
            }
        });

    }

    public void refreshChartComparisonInfo(int index) {
        if (this.dataset == null || this.dataset.getItemCount(0) <= 0) {
            currentSel = index;
            comparisonInfoTable.setDataList(null);
            return;
        }
        int itemCount = this.dataset.getItemCount(0);
        if (index >= 0 && index < itemCount) {
            currentSel = index;
        } else {
            currentSel = itemCount - 1;
        }
        final List<ComparisonCodeInfo> comparisonInfoList = comparisonInfoTable.getDataList();
        int size = ComparisonList.size();
        if (comparisonInfoList == null) {
            return;
        }
        for (int i = 0; i < size; i++) {
            if (i >= comparisonInfoList.size()) {
                break;
            }
            if (ComparisonList.get(i).getDataset() == null || ComparisonList.get(i).getpriceDataset() == null
                    || ComparisonList.get(i).getDataset().getItemCount(0) == 0
                    || ComparisonList.get(i).getpriceDataset().getItemCount(0) == 0) {
                continue;
            }
            ComparisonCodeInfo info = comparisonInfoList.get(i);
            if (IsPercent()) {
                // check the maximum and minimum value is already set
                if (info.getHighPrice() == null || info.getLowPrice() == null) {
                    // not: try to find
                    DummyRangeOHLCDataset dummyDataset = (DummyRangeOHLCDataset) this.dataset;
                    int startIndex = dummyDataset.getDummyRangeStart();
                    int endIndex = dummyDataset.getDummyRangeStart() + this.dataset.getItemCount(0) - 1;
                    info = getComparisonInfo(getComparisonDataInfo(ComparisonList.get(i), startIndex, endIndex));
                    comparisonInfoList.set(i, info);
                } else {
                    // find current cel price, accumulate change, and percentage value.
                    DefaultHighLowDataset dataset = (DefaultHighLowDataset) ComparisonList.get(i).getpriceDataset();
                    double nowPrice = dataset.getCloseValue(0, currentSel);
                    double accumulateChg = nowPrice - dataset.getCloseValue(0, 0);
                    double accumulateChgPercent = accumulateChg / dataset.getCloseValue(0, 0);
                    info.setCurPrice(nowPrice);
                    info.setChange(accumulateChg);
                    info.setPercentChange(accumulateChgPercent);
                }
            } else {
                if (i > 1)
                    break;
                if (info.getHighPrice() == null || info.getLowPrice() == null) {
                    DummyRangeOHLCDataset dummyDataset = (DummyRangeOHLCDataset) this.dataset;
                    int startIndex = dummyDataset.getDummyRangeStart();
                    int endIndex = dummyDataset.getDummyRangeStart() + this.dataset.getItemCount(0) - 1;
                    info = getComparisonInfo(getComparisonDataInfo(ComparisonList.get(i), startIndex, endIndex));
                    comparisonInfoList.set(i, info);
                } else {
                    DefaultHighLowDataset dataset = (DefaultHighLowDataset) ComparisonList.get(i).getpriceDataset();
                    if (currentSel >= dataset.getItemCount(0))
                        continue;
                    double nowPrice = dataset.getCloseValue(0, currentSel);
                    double accumulateChg = nowPrice - dataset.getCloseValue(0, 0);
                    double accumulateChgPercent = accumulateChg / dataset.getCloseValue(0, 0);
                    info.setCurPrice(nowPrice);
                    info.setChange(accumulateChg);
                    info.setPercentChange(accumulateChgPercent);
                }
            }
        }
        comparisonInfoTable.refreshData();
    }

    private static final Insets zeroMargins = new Insets(0, 0, 0, 0);

    private JButton createTextButton(String text, String commandAction, ActionListener listener) {
        JButton btn = new JButton(text);
        btn.setMargin(zeroMargins);
        btn.setVerticalTextPosition(JButton.CENTER);
        btn.setHorizontalTextPosition(JButton.CENTER);
        btn.setFocusPainted(false);
        btn.setActionCommand(commandAction);
        if (listener != null) {
            btn.addActionListener(listener);
        }
        return btn;
    }

    private JButton createNoBorderTextButton(String text, String commandAction, ActionListener listener) {
        JButton btn = createTextButton(text, commandAction, listener);
        btn.setBorder(null);
        btn.setContentAreaFilled(false); // avoid paint button background
        btn.setFocusable(false);
        return btn;
    }

    private Object[] getComparisonDataInfo(ChartComparison chartComparison, int startIndex, int endIndex) {
        DefaultHighLowDataset dataset = null;
        dataset = (DefaultHighLowDataset) chartComparison.getpriceDataset();
        if (dataset == null)
            return null;
        int itemCount = dataset.getItemCount(0);
        if (endIndex > itemCount - 1) {
            throw new IllegalArgumentException("index out of the dataset bound");
        }
        double nowPrice = dataset.getCloseValue(0, endIndex);
        double accumulateChg = nowPrice - dataset.getCloseValue(0, 0);
        double accumulateChgPercent = accumulateChg / dataset.getCloseValue(0, 0);
        Date highDate = ((DefaultHighLowDataset) dataset).getXDate(0, 0);
        double highest = dataset.getCloseValue(0, 0);
        Date lowDate = ((DefaultHighLowDataset) dataset).getXDate(0, 0);
        double lowest = dataset.getCloseValue(0, 0);
        for (int i = startIndex; i <= endIndex; i++) {
            double value = dataset.getCloseValue(0, i);
            if (highest < value) {
                highest = value;
                highDate = ((DefaultHighLowDataset) dataset).getXDate(0, i);
            }
            if (lowest > value) {
                lowest = value;
                lowDate = ((DefaultHighLowDataset) dataset).getXDate(0, i);
            }
        }
        return new Object[] { chartComparison.getCode(), chartComparison.getName(), nowPrice, accumulateChg,
                accumulateChgPercent, highest, highDate, lowest, lowDate };
    }

    public ComparisonCodeInfo getComparisonInfo(Object[] values) {
        if (values == null)
            return null;
        ComparisonCodeInfo result = new ComparisonCodeInfo();
        result.setCode((String) values[0]);
        result.setName((String) values[1]);
        result.setCurPrice((Double) values[2]);
        result.setChange((Double) values[3]);
        result.setPercentChange((Double) values[4]);
        result.setHighPrice((Double) values[5]);
        result.setHighDate((Date) values[6]);
        result.setLowPrice((Double) values[7]);
        result.setLowDate((Date) values[8]);
        return result;
    }

    public void addPlot(XYPlot subplot) {
        if (this.combinedPlot.getSubplots().contains(emptyPlot)) {
            this.combinedPlot.remove(emptyPlot);
        }
        this.combinedPlot.add(subplot);
    }

    private int closeTimeIndexInDataset(long time) {
        Date date = new Date(time);
        int result = indexOfDayInDataset(date, this.existedTimeList);
        if (result == -1) {
            if (existedTimeList.size() > 0 && existedTimeList.get(0).getTime() > date.getTime()) {
                return 0;
            }
            return existedTimeList.size() - 1;
        }
        return result;
    }

    /**
     * find record index in dataset
     * 
     * @param date
     * @return when TYPE_TICK, return the closest record index other, return the index of date, not found return -1
     */
    private int indexOfDayInDataset(Date date, List<Date> existedTimeList) {
        int i = 0;
        if (this.isChartType(TYPE_DAILY) || this.isChartType(TYPE_WEEKLY) || this.isChartType(TYPE_MONTHLY)) {
            while (i < existedTimeList.size()) {
                if (ETChartUtil.isSameDay(existedTimeList.get(i), date))
                    return i;
                i++;
            }
        } else if (this.isChartType(TYPE_TICK)) {
            long findTime = date.getTime();
            while (i < existedTimeList.size()) {
                if (existedTimeList.get(i).getTime() > findTime) {
                    if (i == 0) {
                        return 0;
                    } else if (existedTimeList.get(i).getTime() - findTime >= findTime
                            - existedTimeList.get(i - 1).getTime()) {
                        return i - 1;
                    } else {
                        return i;
                    }
                }
                i++;
            }
            return existedTimeList.size() - 1;
        } else {
            while (i < existedTimeList.size()) {
                if (ETChartUtil.isSameDate(existedTimeList.get(i), date, 0))
                    return i;
                i++;
            }
        }
        return -1;
    }

    private int indexOfTimeInSeries(Date curDate, TimeSeries series) {

        int i = 0;
        long findTime = curDate.getTime();
        while (i < series.getItemCount()) {
            RegularTimePeriod tmpPeriod = series.getDataItem(i).getPeriod();
            if (findTime >= tmpPeriod.getStart().getTime() && findTime <= tmpPeriod.getEnd().getTime()) {
                return i;
            }
            i++;
        }
        return -1;
    }

    public void processPlotButtonClicked(ChartButton button) {
        Object parent = button.getParent();
        if (!(parent instanceof XYPlot)) {
            return;
        }
        XYPlot subplot = (XYPlot) parent;
        int i = this.combinedPlot.getSubplots().indexOf(subplot);
        int indexInAddedTi = i - 1;// curIndex in addedTiList is i - 1
        if (i < 0) {
            return;
        }
        if (ETXYPlot.EDIT_PLOT_ACTION.equals(button.getAction())) {
            return;
        }
        if (ETXYPlot.UP_PLOT_ACTION.equals(button.getAction())) {
            this.combinedPlot.moveUpPlot(subplot);
            if (i > 1) {
                List<String> curTiList = index2TIsMap.get(i);
                index2TIsMap.put(i, index2TIsMap.get(i - 1));
                index2TIsMap.put(i - 1, curTiList);
                Integer curValue = this.addedTiList.get(indexInAddedTi);
                this.addedTiList.set(indexInAddedTi, this.addedTiList.get(indexInAddedTi - 1));
                this.addedTiList.set(indexInAddedTi - 1, curValue);
            }
            if (this.chartPanelConfig != null) {
                this.chartPanelConfig.setAddTI1(0);
                this.chartPanelConfig.setAddTI2(0);
                this.chartPanelConfig.setAddTI3(0);
                this.chartPanelConfig.setAddTI4(0);
                for (int j = 0; j < this.addedTiList.size(); j++) {
                    if (j == 0)
                        this.chartPanelConfig.setAddTI1(this.addedTiList.get(j));
                    if (j == 1)
                        this.chartPanelConfig.setAddTI2(this.addedTiList.get(j));
                    if (j == 2)
                        this.chartPanelConfig.setAddTI3(this.addedTiList.get(j));
                    if (j == 3)
                        this.chartPanelConfig.setAddTI4(this.addedTiList.get(j));
                }
            }
            return;
        }
        if (ETXYPlot.DOWN_PLOT_ACTION.equals(button.getAction())) {
            this.combinedPlot.moveDownPlot(subplot);
            if (i < this.combinedPlot.getSubplots().size() - 1) {
                List<String> curTiList = index2TIsMap.get(i);
                index2TIsMap.put(i, index2TIsMap.get(i + 1));
                index2TIsMap.put(i + 1, curTiList);
                Integer curValue = this.addedTiList.get(indexInAddedTi);
                this.addedTiList.set(indexInAddedTi, this.addedTiList.get(indexInAddedTi + 1));
                this.addedTiList.set(indexInAddedTi + 1, curValue);
            }
            if (this.chartPanelConfig != null) {
                this.chartPanelConfig.setAddTI1(0);
                this.chartPanelConfig.setAddTI2(0);
                this.chartPanelConfig.setAddTI3(0);
                this.chartPanelConfig.setAddTI4(0);
                for (int j = 0; j < this.addedTiList.size(); j++) {
                    if (j == 0)
                        this.chartPanelConfig.setAddTI1(this.addedTiList.get(j));
                    if (j == 1)
                        this.chartPanelConfig.setAddTI2(this.addedTiList.get(j));
                    if (j == 2)
                        this.chartPanelConfig.setAddTI3(this.addedTiList.get(j));
                    if (j == 3)
                        this.chartPanelConfig.setAddTI4(this.addedTiList.get(j));
                }
            }
            return;
        }
        if (ETXYPlot.CLOSE_PLOT_ACTION.equals(button.getAction())) {
            this.combinedPlot.remove(subplot);
            List<Integer> newAddedTiList = new ArrayList<Integer>(this.addedTiList);
            newAddedTiList.remove(indexInAddedTi);
            if (this.chartPanelConfig != null) {
                this.chartPanelConfig.setAddTI1(0);
                this.chartPanelConfig.setAddTI2(0);
                this.chartPanelConfig.setAddTI3(0);
                this.chartPanelConfig.setAddTI4(0);
                for (int j = 0; j < newAddedTiList.size(); j++) {
                    if (this.chartPanelConfig != null) {
                        if (j == 0)
                            this.chartPanelConfig.setAddTI1(newAddedTiList.get(j));
                        if (j == 1)
                            this.chartPanelConfig.setAddTI2(newAddedTiList.get(j));
                        if (j == 2)
                            this.chartPanelConfig.setAddTI3(newAddedTiList.get(j));
                        if (j == 3)
                            this.chartPanelConfig.setAddTI4(newAddedTiList.get(j));
                    }
                }
            }
            this.parent.syncChartPanelConfig(this, this.getChartConfig());
            resetChartLayout();
            return;
        }
    }

    private double verticalAxisTraceValue;

    public void processMousePressAndDrag(MouseEvent e) {
        if (this.existedTimeList == null || existedTimeList.size() <= 0) {
            return;
        }
        draggedAfterPress = true;

        Object[] mainPlotAndArea = getMainPlotAndArea();
        XYPlot mainPlot = (XYPlot) mainPlotAndArea[0];
        Rectangle2D mainPlotArea = (Rectangle2D) mainPlotAndArea[1];
        ValueAxis domainAxis = mainPlot.getDomainAxis();
        ValueAxis yAxis = mainPlot.getRangeAxis();
        RectangleEdge domainAxisEdge = mainPlot.getDomainAxisEdge();
        RectangleEdge numAxisEdge = mainPlot.getRangeAxisEdge();
        if (isChartMode(NORMAL_MODE)) {
            domainAxis = this.combinedPlot.getDomainAxis();
            domainAxisEdge = this.combinedPlot.getDomainAxisEdge();
        }

        switch (this.currentOperate) {
        case FIBONACCCI_TIME_SELECTED: {
            if (!mainPlotArea.contains(e.getPoint())) {
                return;
            }
            Point2D point2D = chartPanel.translateScreenToJava2D(new Point(e.getX(), e.getY()));
            double curX = domainAxis.java2DToValue(point2D.getX(), mainPlotArea, domainAxisEdge);
            long l = (long) curX;
            int i = closeTimeIndexInDataset(l);
            if (i != -1) {
                ETXYPlot mainplot = (ETXYPlot) this.combinedPlot.getSubplots().get(0);
                List<Marker> tempSet = new Vector<Marker>(TimeMarkerSet);
                mainplot.removeDomainMarkers(tempSet);
                fib_time = i;
                CalcFobiTime();
            }
            return;
        }
        case FIBONACCCI_FANS_SELECTED: {
            if (!mainPlotArea.contains(e.getPoint())) {
                return;
            }
            Point2D point2D = chartPanel.translateScreenToJava2D(new Point(e.getX(), e.getY()));
            double curX = domainAxis.java2DToValue(point2D.getX(), mainPlotArea, domainAxisEdge);
            double curY = yAxis.java2DToValue(point2D.getY(), mainPlotArea, numAxisEdge);
            long l = (long) curX;
            int i = closeTimeIndexInDataset(l);
            if (i != -1) {
                if (fib_fans_xvalue[0] != -1 && fib_fans_xvalue[1] != -1) {
                    fib_fans_xvalue[0] = -1;
                    fib_fans_yvalue[0] = -1;
                    fib_fans_xvalue[1] = -1;
                    fib_fans_yvalue[1] = -1;
                    XYPlot mainplot = (XYPlot) this.combinedPlot.getSubplots().get(0);
                    if (fans_ann != null)
                        mainplot.removeAnnotation(fans_ann);
                    int j = 0;
                    List<XYLineAnnotation> tempSet = new Vector<XYLineAnnotation>(FansLineAnnSet);
                    for (j = 0; j < FansLineAnnSet.size(); j++) {
                        mainplot.removeAnnotation(tempSet.get(j));
                    }

                }
                if (fib_fans_xvalue[0] == -1) {
                    if (this.panLast == null) {
                        fib_fans_xvalue[0] = -1;
                        fib_fans_yvalue[0] = -1;
                        fib_fans_xvalue[1] = -1;
                        fib_fans_yvalue[1] = -1;
                        XYPlot mainplot = (XYPlot) this.combinedPlot.getSubplots().get(0);
                        if (fans_ann != null)
                            mainplot.removeAnnotation(fans_ann);
                        int j = 0;
                        List<XYLineAnnotation> tempSet = new Vector<XYLineAnnotation>(FansLineAnnSet);
                        for (j = 0; j < FansLineAnnSet.size(); j++) {
                            mainplot.removeAnnotation(tempSet.get(j));
                        }
                        return;
                    }
                    line.setLine(this.panLast, e.getPoint());
                    clearDirtyDraw();
                    Graphics2D g2 = (Graphics2D) this.chartPanel.getGraphics();
                    g2.setClip(drawArea);
                    g2.setStroke(annotationStroke);
                    g2.draw(line);
                    g2.setPaintMode();
                    g2.dispose();
                    fib_fans_xvalue[0] = curX;
                    fib_fans_yvalue[0] = curY;
                    isDuringDraw = true;
                } else if (fib_fans_xvalue[1] == -1) {
                    fib_fans_xvalue[1] = curX;
                    fib_fans_yvalue[1] = curY;
                    CalcFobiFans();
                    this.panLast = null;
                }
            }
            return;
        }
        case FIBONACCCI_ARCS_SELECTED: {
            if (!mainPlotArea.contains(e.getPoint())) {
                return;
            }
            Point2D point2D = chartPanel.translateScreenToJava2D(new Point(e.getX(), e.getY()));
            double curX = domainAxis.java2DToValue(point2D.getX(), mainPlotArea, domainAxisEdge);
            double curY = yAxis.java2DToValue(point2D.getY(), mainPlotArea, numAxisEdge);
            long l = (long) curX;
            int i = closeTimeIndexInDataset(l);
            if (i != -1) {
                if (fib_arcs_xvalue[0] != -1 && fib_arcs_xvalue[1] != -1) {
                    fib_arcs_xvalue[0] = -1;
                    fib_arcs_yvalue[0] = -1;
                    fib_arcs_xvalue[1] = -1;
                    fib_arcs_yvalue[1] = -1;
                    fib_arcs_xpoint[0] = -1;
                    fib_arcs_ypoint[0] = -1;
                    fib_arcs_xpoint[1] = -1;
                    fib_arcs_ypoint[1] = -1;
                    XYPlot mainplot = (XYPlot) this.combinedPlot.getSubplots().get(0);
                    if (arcs_ann != null)
                        mainplot.removeAnnotation(arcs_ann);
                    this.repaint();

                }
                if (fib_arcs_xvalue[0] == -1) {
                    if (this.panLast == null) {
                        fib_arcs_xvalue[0] = -1;
                        fib_arcs_yvalue[0] = -1;
                        fib_arcs_xvalue[1] = -1;
                        fib_arcs_yvalue[1] = -1;
                        fib_arcs_xpoint[0] = -1;
                        fib_arcs_ypoint[0] = -1;
                        fib_arcs_xpoint[1] = -1;
                        fib_arcs_ypoint[1] = -1;
                        XYPlot mainplot = (XYPlot) this.combinedPlot.getSubplots().get(0);
                        if (arcs_ann != null)
                            mainplot.removeAnnotation(arcs_ann);
                        return;
                    }
                    line.setLine(this.panLast, e.getPoint());
                    clearDirtyDraw();
                    Graphics2D g2 = (Graphics2D) this.chartPanel.getGraphics();
                    g2.setClip(drawArea);
                    g2.setStroke(annotationStroke);
                    g2.draw(line);
                    g2.setPaintMode();
                    g2.dispose();
                    fib_arcs_xvalue[0] = curX;
                    fib_arcs_yvalue[0] = curY;
                    fib_arcs_xpoint[0] = e.getX();
                    fib_arcs_ypoint[0] = e.getY();
                    isDuringDraw = true;
                } else if (fib_arcs_xvalue[1] == -1) {
                    fib_arcs_xvalue[1] = curX;
                    fib_arcs_yvalue[1] = curY;
                    fib_arcs_xpoint[1] = e.getX();
                    fib_arcs_ypoint[1] = e.getY();
                    CalcFobiArcs();
                    this.panLast = null;
                }
            }
            return;
        }
        case FIBONACCCI_PROJE_SELECTED: {
            if (!mainPlotArea.contains(e.getPoint())) {
                return;
            }
            Point2D point2D = chartPanel.translateScreenToJava2D(new Point(e.getX(), e.getY()));
            double curX = domainAxis.java2DToValue(point2D.getX(), mainPlotArea, domainAxisEdge);
            double curY = yAxis.java2DToValue(point2D.getY(), mainPlotArea, numAxisEdge);
            long l = (long) curX;
            int i = closeTimeIndexInDataset(l);
            if (i != -1) {
                if (proje_order >= 3) {
                    proje_order = 0;
                    fib_proje_xstart = 0;
                    fib_proje[0] = -1;
                    fib_proje[1] = -1;
                    fib_proje[2] = -1;
                    fib_proje_value[0] = -1;
                    fib_proje_value[1] = -1;
                    fib_proje_value[2] = -1;
                    int j = 0;
                    XYPlot mainplot = (XYPlot) this.combinedPlot.getSubplots().get(0);
                    List<XYLineAnnotation> tempSet = new Vector<XYLineAnnotation>(ProjeLineAnnSet);
                    for (j = 0; j < ProjeLineAnnSet.size(); j++) {
                        mainplot.removeAnnotation(tempSet.get(j));
                    }
                    Projepoints.clear();
                }
                if (proje_order == 0)
                    fib_proje_xstart = curX;
                if (proje_order == 2) {
                    if (fib_proje[1] > fib_proje[0] && curY > fib_proje[1])
                        return;
                    if (fib_proje[1] < fib_proje[0] && curY < fib_proje[1])
                        return;
                }
                fib_proje[proje_order] = i;
                fib_proje_value[proje_order] = curY;
                this.addPoint(new Point(e.getX(), e.getY()));
                this.repaint();
                if (proje_order >= 2)
                    CalcFobiProje();
                proje_order++;
            }
            return;
        }
        case FIBONACCCI_RETRA_SELECTED: {
            if (!mainPlotArea.contains(e.getPoint())) {
                return;
            }
            Point2D point2D = chartPanel.translateScreenToJava2D(new Point(e.getX(), e.getY()));
            double curX = domainAxis.java2DToValue(point2D.getX(), mainPlotArea, domainAxisEdge);
            double curY = yAxis.java2DToValue(point2D.getY(), mainPlotArea, numAxisEdge);
            long l = (long) curX;
            int i = closeTimeIndexInDataset(l);
            if (i != -1) {
                if (fib_retra[0] != -1 && fib_retra[1] != -1) {
                    fib_retra[0] = -1;
                    fib_retra[1] = -1;
                    fib_xstart = -1;
                    fib_ystart = -1;
                    int j = 0;
                    XYPlot mainplot = (XYPlot) this.combinedPlot.getSubplots().get(0);
                    List<XYLineAnnotation> tempSet = new Vector<XYLineAnnotation>(RetraLineAnnSet);
                    for (j = 0; j < RetraLineAnnSet.size(); j++) {
                        mainplot.removeAnnotation(tempSet.get(j));
                    }
                    Retrapoints.clear();
                }
                if (fib_retra[0] == -1) {
                    fib_retra[0] = i;
                    fib_xstart = curX;
                    fib_ystart = curY;
                    Retrapoints.add(e.getPoint());
                    this.repaint();
                } else if (i >= fib_retra[0]) {
                    fib_retra[1] = i;
                    fib_yend = curY;
                    Retrapoints.add(e.getPoint());
                    this.repaint();
                    CalcFobi();
                } else
                    return;
            }
            return;
        }
        case RECORD_SELECTOR_SELECTED: {
            Rectangle2D chartPlotArea = this.chartPanel.getChartRenderingInfo().getPlotInfo().getDataArea();
            if (!chartPlotArea.contains(e.getPoint())) {
                return;
            }

            int dummyY = (int) (mainPlotArea.getMinY() + mainPlotArea.getHeight() / 2);

            // get domain value
            Point2D point2D = chartPanel.translateScreenToJava2D(new Point(e.getX(), dummyY));
            double curX = domainAxis.java2DToValue(point2D.getX(), mainPlotArea, domainAxisEdge);

            long l = (long) curX;
            // find record

            int i = 0;
            i = closeTimeIndexInDataset(l);
            this.updateChartInfo(i);
            this.isSelectedRecordFixed = true;

            if (existedTimeList != null && i < existedTimeList.size() && i >= 0)
                verticalAxisTraceValue = existedTimeList.get(i).getTime();
            clearDirtyDraw();
            return;
        }
        case VALUE_CURSOR_SELECTED: {

            Object[] plotAndArea = getPlotAndAreaUnderPoint(e.getPoint());
            if (plotAndArea == null) {
                return;
            }
            if (!(plotAndArea[0] instanceof ETXYPlot)) {
                return;
            }
            ETXYPlot plot = (ETXYPlot) plotAndArea[0];
            Rectangle2D plotArea = (Rectangle2D) plotAndArea[1];
            if (!plotArea.contains(e.getPoint())) {
                return;
            }
            plot.setRangeCrosshairLabelVisible(true);
            if (isChartMode(NORMAL_MODE)) {
                for (int m = 0; m < this.combinedPlot.getSubplots().size(); m++) {
                    ETXYPlot anPlot = (ETXYPlot) this.combinedPlot.getSubplots().get(m);
                    if (anPlot != plot) {
                        anPlot.setRangeCrosshairVisible(false);
                        anPlot.setRangeCrosshairLabelVisible(false);
                    } else {
                        anPlot.setRangeCrosshairVisible(true);
                        anPlot.setRangeCrosshairLabelVisible(true);
                        anPlot.setDomainCrosshairVisible(false);
                    }

                    if (m == 0) {
                        anPlot.setDomainCrosshairVisible(true);
                    }
                }
            }
            Point2D point2D = chartPanel.translateScreenToJava2D(new Point(e.getX(), e.getY()));
            double curX = domainAxis.java2DToValue(point2D.getX(), plotArea, domainAxisEdge);
            long l = (long) curX;
            int i = 0;
            i = closeTimeIndexInDataset(l);
            if (isChartMode(COMPARISON_MODE)) {
                this.updateChartInfo(i);
            } else {
                if (i != -1) {
                    this.updateChartInfo(i);
                    this.isSelectedRecordFixed = true;
                }
                this.combinedPlot.getMainPlot().setDomainCrosshairValue(curX);
            }
            this.chartPanel.mouseClicked(e);
            return;
        }
        case DRAGGED_ZOOM_IN_SELECTED: {
            int x1 = this.panLast.x;
            int x2 = e.getPoint().x;
            x2 = (int) Math.min(x2, mainPlotArea.getMaxX());
            if (x2 <= x1) {
                return;
            }
            if (!mainPlotArea.contains(panLast)) {
                return;
            }
            zoomArea = new Rectangle2D.Double(x1, mainPlotArea.getMinY(), x2 - x1, mainPlotArea.getHeight());
            clearDirtyDraw();
            return;
        }
        case DEFAULT_STATE: {
            if (this.panLast == null) {
                this.panLast = e.getPoint();
                return;
            }
            Point2D oldPoint2D = chartPanel.translateScreenToJava2D(this.panLast);
            double oldDomainAxisValue = domainAxis.java2DToValue(oldPoint2D.getX(), mainPlotArea, domainAxisEdge);
            Point2D nowPoint2D = chartPanel.translateScreenToJava2D(e.getPoint());
            double nowDomainAxisValue = domainAxis.java2DToValue(nowPoint2D.getX(), mainPlotArea, domainAxisEdge);
            int dragStartIndex = closeTimeIndexInDataset((long) oldDomainAxisValue);
            int dragEndIndex = closeTimeIndexInDataset((long) nowDomainAxisValue);
            this.visibleRangeModel.moveVisibleRange(dragStartIndex - dragEndIndex);
            this.panLast = e.getPoint();
            return;
        }
        }

        // ----- mouse pressed -----------------
        if (e.getPoint().equals(this.panLast)) {
            Object[] plotAndAreaUnderMouse = getPlotAndAreaUnderPoint(e.getPoint());
            if (plotAndAreaUnderMouse == null || plotAndAreaUnderMouse[0] == this.combinedPlot) {
                return;
            }

            this.curEditPlot = (XYPlot) plotAndAreaUnderMouse[0];
            drawArea = (Rectangle2D) plotAndAreaUnderMouse[1];

            ValueAxis rangeAxis = this.curEditPlot.getRangeAxis();
            RectangleEdge rangeAxisEdge = this.curEditPlot.getRangeAxisEdge();
            if (isOperate(EDIT_POINT_SELECTED)) {
                // check is press on annotation.
                ChartEntity chartEntity = getChartEntityUnderPoint(e.getPoint());
                if (!(chartEntity instanceof XYAnnotationEntity)) {
                    isDuringDraw = false;
                    return;
                }
                XYAnnotationEntity annotationEntity = (XYAnnotationEntity) chartEntity;
                // find annotation
                this.pointAnnotation = findAnnotationByEntity(this.curEditPlot, annotationEntity);
                this.curEditPlot.removeAnnotation(this.pointAnnotation);

                // keep pointInfo for annotation
                if (pointAnnotation instanceof ETLineAnnotation) {
                    ETLineAnnotation annotation = (ETLineAnnotation) pointAnnotation;
                    drawType = 0;
                    x1 = (int) domainAxis.valueToJava2D(annotation.getX1(), drawArea, domainAxisEdge);
                    y1 = (int) rangeAxis.valueToJava2D(annotation.getY1(), drawArea, rangeAxisEdge);
                    x2 = (int) domainAxis.valueToJava2D(annotation.getX2(), drawArea, domainAxisEdge);
                    y2 = (int) rangeAxis.valueToJava2D(annotation.getY2(), drawArea, rangeAxisEdge);
                } else if (pointAnnotation instanceof ArrowLineAnnotation) {
                    ArrowLineAnnotation annotation = (ArrowLineAnnotation) pointAnnotation;
                    drawType = 1;
                    x1 = (int) domainAxis.valueToJava2D(annotation.getX1(), drawArea, domainAxisEdge);
                    y1 = (int) rangeAxis.valueToJava2D(annotation.getY1(), drawArea, rangeAxisEdge);
                    x2 = (int) domainAxis.valueToJava2D(annotation.getX2(), drawArea, domainAxisEdge);
                    y2 = (int) rangeAxis.valueToJava2D(annotation.getY2(), drawArea, rangeAxisEdge);
                } else if (pointAnnotation instanceof ParallelLineAnnotation) {
                    ParallelLineAnnotation annotation = (ParallelLineAnnotation) pointAnnotation;
                    drawType = 2;
                    x1 = (int) domainAxis.valueToJava2D(annotation.getX1(), drawArea, domainAxisEdge);
                    y1 = (int) rangeAxis.valueToJava2D(annotation.getY1(), drawArea, rangeAxisEdge);
                    x2 = (int) domainAxis.valueToJava2D(annotation.getX2(), drawArea, domainAxisEdge);
                    y2 = (int) rangeAxis.valueToJava2D(annotation.getY2(), drawArea, rangeAxisEdge);
                    int x3 = (int) domainAxis.valueToJava2D(annotation.getX1() + annotation.getXOffset(), drawArea,
                                                            domainAxisEdge);
                    int y3 = (int) rangeAxis.valueToJava2D(annotation.getY1() + annotation.getYOffset(), drawArea,
                                                           rangeAxisEdge);
                    offsetX = x3 - x1;
                    offsetY = y3 - y1;
                    this.moveParallelSecond = false;
                    if (getCtrPoint(x1 + offsetX, y1 + offsetY).contains(e.getPoint())) {
                        this.moveStartPoint = true;
                        this.moveParallelSecond = true;
                    } else if (getCtrPoint(x2 + offsetX, y2 + offsetY).contains(e.getPoint())) {
                        this.moveEndPoint = true;
                        this.moveParallelSecond = true;
                    } else if (ShapeUtilities.createLineRegion(
                                                               new Line2D.Float(x1 + offsetX, y1 + offsetY, x2
                                                                       + offsetX, y2 + offsetY), 3.0f)
                            .contains(e.getPoint())) {
                        this.moveStartPoint = true;
                        this.moveEndPoint = true;
                        this.moveParallelSecond = true;
                    }
                } else if (pointAnnotation instanceof XYTextAnnotation) {
                    XYTextAnnotation annotation = (XYTextAnnotation) pointAnnotation;
                    drawType = 3;
                    x1 = (int) domainAxis.valueToJava2D(annotation.getX1(), drawArea, domainAxisEdge);
                    y1 = (int) rangeAxis.valueToJava2D(annotation.getY1(), drawArea, rangeAxisEdge);
                } else {
                    return;
                }

                if (drawType != 2 || !this.moveParallelSecond) {
                    if (getCtrPoint(x1, y1).contains(e.getPoint())) {
                        this.moveStartPoint = true;
                    } else if (getCtrPoint(x2, y2).contains(e.getPoint())) {
                        this.moveEndPoint = true;
                    } else {
                        this.moveStartPoint = true;
                        this.moveEndPoint = true;
                    }
                }
                isHighlight = true;
                isDuringDraw = true;
                return;
            }

            // if (pointAnnotation instanceof ArrowLineAnnotation) {
            // double[] adsorbPoint = getKlineAdsorbPoint4Config(this.panLast, curEditPlot, drawArea, domainAxis,
            // domainAxisEdge);
            // x1 = (int) adsorbPoint[0];
            // y1 = (int) adsorbPoint[1];
            // } else {
            // x1 = this.panLast.x;
            // y1 = this.panLast.y;
            // }
            double[] adsorbPoint = getKlineAdsorbPoint4Config(this.panLast, curEditPlot, drawArea, domainAxis,
                                                              domainAxisEdge);
            x1 = (int) adsorbPoint[0];
            y1 = (int) adsorbPoint[1];
            isDuringDraw = true;

            return;
        }

        // ------ mouse dragged -----------------------------------
        if (!isDuringDraw) {
            return;
        }

        double[] adsorbPoint = getKlineAdsorbPoint4Config(e.getPoint(), mainPlot, drawArea, domainAxis, domainAxisEdge);
        int mouseX = (int) adsorbPoint[0];
        int mouseY = (int) adsorbPoint[1];

        switch (this.currentOperate) {
        case EDIT_POINT_SELECTED: {
            moveX = mouseX - this.panLast.x;
            moveY = mouseY - this.panLast.y;
            clearDirtyDraw();
            return;
        }
        case EDIT_DRAW_LINE_SELECTED: {
            drawType = 0;
            x2 = mouseX;
            y2 = mouseY;
            clearDirtyDraw();
            return;
        }
        case EDIT_TREND_LINE_SELECTED: {

            // double[] adsorbPoint = getKlineAdsorbPoint4Config(e.getPoint(), mainPlot, drawArea, domainAxis,
            // domainAxisEdge);
            // int mouseX = (int) adsorbPoint[0];
            // int mouseY = (int) adsorbPoint[1];
            drawType = 1;
            // x2 = e.getPoint().x;
            // y2 = e.getPoint().y;
            x2 = mouseX;
            y2 = mouseY;
            clearDirtyDraw();
            return;
        }
        case EDIT_PARALLEL_LINE_SELECTED: {
            drawType = 2;
            isHighlight = true;
            x2 = mouseX;
            y2 = mouseY;
            double[] pleOffset = calDefaultParallelOffset(x1, y1, x2, y2, parallel2DGap);
            offsetX = (int) pleOffset[0];
            offsetY = (int) pleOffset[1];
            clearDirtyDraw();
            return;
        }
        }
    }

    private double[] getKlineAdsorbPoint4Config(Point point, XYPlot plot, Rectangle2D plotArea, ValueAxis domainAxis,
            RectangleEdge domainAxisEdge) {
        XYPlot mainplot = (XYPlot) this.combinedPlot.getSubplots().get(0);
        boolean[] approximationConfig = getApproximationConfig();
        if (plot != mainplot || approximationConfig == null || !approximationConfig[0] || isChartMode(COMPARISON_MODE)) {
            return new double[] { point.x, point.y };
        }
        return OHLCLockDataFinder.getInstance().find(point, plotArea, dataset, domainAxis, domainAxisEdge,
                                                     plot.getRangeAxis(), plot.getRangeAxisEdge(),
                                                     approximationConfig[1], approximationConfig[2],
                                                     approximationConfig[3], approximationConfig[4]);
    }

    private boolean[] getApproximationConfig() {
        boolean isOn = false;
        boolean open = false;
        boolean close = false;
        boolean high = false;
        boolean low = false;
        if (dataModel4ChartConfig.getApproxStr() == null) {
            return null;
        }
        String approxStr = dataModel4ChartConfig.getApproxStr();
        String binaryString = Integer.toBinaryString(Integer.valueOf(approxStr));
        char[] charArray = binaryString.toCharArray();
        if (charArray == null || charArray.length != 5) {
            return null;
        }

        if (charArray[0] == '1') {
            isOn = true;
        }

        if (charArray[1] == '1') {
            open = true;
        }

        if (charArray[2] == '1') {
            high = true;
        }

        if (charArray[3] == '1') {
            low = true;
        }

        if (charArray[4] == '1') {
            close = true;
        }
        return new boolean[] { isOn, open, high, low, close };
    }


    private void drawTmpAnnotation(Graphics2D g2) {
        if (!isDuringDraw) {
            return;
        }
        int x1, y1, x2, y2, offsetX, offsetY;
        x1 = this.x1;
        y1 = this.y1;
        x2 = this.x2;
        y2 = this.y2;
        offsetX = this.offsetX;
        offsetY = this.offsetY;
        if (drawType == 3) {
            XYTextAnnotation anno = (XYTextAnnotation) pointAnnotation;
            g2.setFont(anno.getFont());
            Shape hotspot = TextUtilities.calculateRotatedStringBounds(anno.getText(), g2, x1 + moveX, y1 + moveY, anno
                    .getTextAnchor(), anno.getRotationAngle(), anno.getRotationAnchor());
            if (anno.getBackgroundPaint() != null) {
                g2.setPaint(anno.getBackgroundPaint());
                g2.fill(hotspot);
            }
            g2.setPaint(anno.getPaint());
            TextUtilities.drawRotatedString(anno.getText(), g2, x1 + moveX, y1 + moveY, anno.getTextAnchor(), anno
                    .getRotationAngle(), anno.getRotationAnchor());
            if (isHighlight) {
                g2.setPaint(Color.black);
                g2.draw(hotspot);
            }
            return;
        }
        if (isOperate(EDIT_POINT_SELECTED)) {
            if (this.drawType == 2 && this.moveParallelSecond) {
                if (this.moveStartPoint && this.moveEndPoint) {
                    offsetX += moveX;
                    offsetY += moveY;
                } else if (this.moveStartPoint) {
                    x1 += moveX;
                    y1 += moveY;
                } else if (this.moveEndPoint) {
                    x2 += moveX;
                    y2 += moveY;
                }
            } else {
                if (this.moveStartPoint) {
                    x1 += moveX;
                    y1 += moveY;
                }
                if (this.moveEndPoint) {
                    x2 += moveX;
                    y2 += moveY;
                }
                if (this.moveStartPoint && this.moveEndPoint) {
                    offsetX -= moveX;
                    offsetY -= moveY;
                }
            }
        }
        g2.setStroke(annotationStroke);
        g2.clip(drawArea);
        switch (drawType) {
        case 0: {
            g2.setPaint(dataModel4ChartConfig.getColorLineChart());
            boolean isLineTrend = false;
            if (pointAnnotation == null) {
                isLineTrend = dataModel4ChartConfig.isLineTrend();
            } else if (pointAnnotation instanceof ETLineAnnotation) {
                ETLineAnnotation tempETLineAnno = (ETLineAnnotation) pointAnnotation;
                isLineTrend = tempETLineAnno.isLineTrend();
            }
            if (isLineTrend) {
                float xAddFactor = x2 - x1;
                float yAddFactor = y2 - y1;
                if (xAddFactor != 0) {
                    if (x1 < x2) {
                        while (x1 > drawArea.getMinX()) {
                            x1 -= xAddFactor;
                            y1 -= yAddFactor;
                        }
                        while (x2 < drawArea.getMaxX()) {
                            x2 += xAddFactor;
                            y2 += yAddFactor;
                        }
                    } else {
                        while (x1 < drawArea.getMaxX()) {
                            x1 -= xAddFactor;
                            y1 -= yAddFactor;
                        }
                        while (x2 > drawArea.getMinX()) {
                            x2 += xAddFactor;
                            y2 += yAddFactor;
                        }
                    }
                } else {
                    if (y1 < y2) {
                        y1 = (int) drawArea.getMinY();
                        y2 = (int) drawArea.getMaxY();
                    } else {
                        y1 = (int) drawArea.getMinY();
                        y2 = (int) drawArea.getMaxY();
                    }
                }
            }

            g2.drawLine(x1, y1, x2, y2);
            if (isHighlight) {
                g2.fill(getCtrPoint(x1, y1));
                g2.fill(getCtrPoint(x2, y2));
            }
            return;
        }
        case 1: {
            g2.setPaint(dataModel4ChartConfig.getColorArrow());
            Shape arrow = createArrow(x1, y1, x2, y2);
            g2.drawLine(x1, y1, x2, y2);
            g2.fill(arrow);
            if (isHighlight) {
                g2.fill(getCtrPoint(x1, y1));
                g2.fill(getCtrPoint(x2, y2));
            }
            return;
        }
        case 2: {
            int lx1 = x1;
            int ly1 = y1;
            int lx2 = x2;
            int ly2 = y2;
            int lx3 = x1 + offsetX;
            int ly3 = y1 + offsetY;
            int lx4 = x2 + offsetX;
            int ly4 = y2 + offsetY;
            boolean isParallelSegment = false;
            if (pointAnnotation == null) {
                isParallelSegment = dataModel4ChartConfig.isParallelSegment();
            } else if (pointAnnotation instanceof ParallelLineAnnotation) {
                ParallelLineAnnotation tempParallelLineAnno = (ParallelLineAnnotation) pointAnnotation;
                isParallelSegment = tempParallelLineAnno.isParallelSegment();
            }
            if (!isParallelSegment) {
                int xAddFactor = x2 - x1;
                int yAddFactor = y2 - y1;
                if (xAddFactor != 0) {
                    if (lx1 < lx2) {
                        while (lx1 > drawArea.getMinX() || lx3 > drawArea.getMinX()) {
                            lx1 -= xAddFactor;
                            ly1 -= yAddFactor;
                            lx3 -= xAddFactor;
                            ly3 -= yAddFactor;
                        }
                        while (lx2 < drawArea.getMaxX() || lx4 < drawArea.getMaxX()) {
                            lx2 += xAddFactor;
                            ly2 += yAddFactor;
                            lx4 += xAddFactor;
                            ly4 += yAddFactor;
                        }
                    } else {
                        while (lx1 < drawArea.getMaxX() || lx3 < drawArea.getMaxX()) {
                            lx1 -= xAddFactor;
                            ly1 -= yAddFactor;
                            lx3 -= xAddFactor;
                            ly3 -= yAddFactor;
                        }
                        while (lx2 > drawArea.getMinX() || lx4 > drawArea.getMinX()) {
                            lx2 += xAddFactor;
                            ly2 += yAddFactor;
                            lx4 += xAddFactor;
                            ly4 += yAddFactor;
                        }
                    }
                }
            }

            g2.setPaint(dataModel4ChartConfig.getColorParallel());
            g2.drawLine(lx1, ly1, lx2, ly2);
            g2.drawLine(lx3, ly3, lx4, ly4);
            if (isHighlight) {
                g2.fill(getCtrPoint(x1, y1));
                g2.fill(getCtrPoint(x2, y2));
                g2.fill(getCtrPoint(x1 + offsetX, y1 + offsetY));
                g2.fill(getCtrPoint(x2 + offsetX, y2 + offsetY));
            }
            return;
        }
        }
    }

    private static Rectangle2D ctrlPoint;// not use straightly, must access by getCtrlPoint(x, y);

    private static Rectangle2D getCtrPoint(int x, int y) {
        if (ctrlPoint == null) {
            ctrlPoint = new Rectangle2D.Double(x - 2, y - 2, 5, 5);
            return ctrlPoint;
        }
        ctrlPoint.setRect(x - 2, y - 2, 5, 5);
        return ctrlPoint;
    }

    private void clearDirtyDraw() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                chartPanel.paintImmediately(0, 0, chartPanel.getWidth(), chartPanel.getHeight());
            }
        });
    }

    public void clearTempDrawValue() {
        isDuringDraw = false;
        moveStartPoint = false;
        moveEndPoint = false;
        moveParallelSecond = false;
        panLast = null;
        drawArea = null;
        pointAnnotation = null;
        this.curEditPlot = null;
        isHighlight = false;
        x1 = y1 = x2 = y2 = offsetX = offsetY = moveX = moveY = 0;
        drawType = -1;
    }

    public static final int DEFAULT_STATE = 0;
    public static final int EDIT_POINT_SELECTED = 1;
    public static final int EDIT_TEXTBOX_SELECTED = 2;
    public static final int EDIT_DRAW_LINE_SELECTED = 3;
    public static final int EDIT_TREND_LINE_SELECTED = 4;
    public static final int EDIT_PARALLEL_LINE_SELECTED = 5;
    public static final int EDIT_DELETE_LAST_SELECTED = 6;
    public static final int RECORD_SELECTOR_SELECTED = 7;
    public static final int VALUE_CURSOR_SELECTED = 8;
    public static final int FIBONACCCI_SELECTED = 9;
    public static final int FIBONACCCI_RETRA_SELECTED = 10;
    public static final int FIBONACCCI_PROJE_SELECTED = 11;
    public static final int FIBONACCCI_ARCS_SELECTED = 12;
    public static final int FIBONACCCI_FANS_SELECTED = 13;
    public static final int FIBONACCCI_TIME_SELECTED = 14;
    public static final int DRAGGED_ZOOM_IN_SELECTED = 15;

    private int currentOperate = DEFAULT_STATE;

    public void clearAnnotations() {
        int answer = Util.showYesNoOptionDialog(this, tipForClearAnnotations);
        if (answer == JOptionPane.YES_OPTION) {
            if (isChartMode(COMPARISON_MODE)) {
                this.comparisonPlot.clearAnnotations();
            } else if (isChartMode(NORMAL_MODE)) {
                this.combinedPlot.clearAnnotations();
            }
        }
    }

    public boolean isOperate(int operate) {
        return this.currentOperate == operate;
    }

    public void setCurrentOperate(int operate) {
        if (isOperate(operate)) {
            return;
        }
        this.chartPanel.getChart().setNotify(false);
        int oldEditOparete = this.currentOperate;

        ETXYPlot mainPlot = (ETXYPlot) this.combinedPlot.getMainPlot();
        if (isChartMode(COMPARISON_MODE)) {
            mainPlot = (ETXYPlot) this.comparisonPlot;
        }
        // clear old setting
        switch (oldEditOparete) {
        case VALUE_CURSOR_SELECTED: {
            this.buttonValueCursor.setSelected(false);
            if (isChartMode(NORMAL_MODE)) {
                List plots = this.combinedPlot.getSubplots();
                for (int i = 0; i < plots.size(); i++) {
                    ETXYPlot subPlot = (ETXYPlot) plots.get(i);
                    subPlot.setRangeCrosshairLabelVisible(false);
                    subPlot.setDomainCrosshairVisible(false);
                    subPlot.setRangeCrosshairVisible(false);
                }
                this.combinedPlot.setShareDomainCrosshair(false);
            } else if (isChartMode(COMPARISON_MODE)) {
                mainPlot.setRangeCrosshairLabelVisible(false);
                mainPlot.setDomainCrosshairVisible(false);
                mainPlot.setRangeCrosshairVisible(false);
            }
            updateChartInfo(-1);
            break;
        }
        case RECORD_SELECTOR_SELECTED: {
            this.buttonRecordSelect.setSelected(false);
            this.chartPanel.setHorizontalAxisTrace(false);
            updateChartInfo(-1);
            break;
        }
        case DRAGGED_ZOOM_IN_SELECTED: {
            this.buttonZoomInDragged.setSelected(false);
            break;
        }
        case DEFAULT_STATE: {
            this.buttonHandDragged.setSelected(false);
            break;
        }
        default: {

        }
        }

        // set new setting
        switch (operate) {
        case DEFAULT_STATE: {
            this.verticalAxisTraceValue = -1;
            this.isSelectedRecordFixed = false;

            this.buttonHandDragged.setSelected(true);// May not click btn to this state
            this.parent.setEditButtonEnable(true);

            updateChartInfo(-1);
            this.chartPanel.getChart().setNotify(true);// force to redraw the chart
            break;
        }
        case VALUE_CURSOR_SELECTED: {
            mainPlot.setRangeCrosshairLabelVisible(true);
            mainPlot.setDomainCrosshairVisible(true);
            mainPlot.setRangeCrosshairVisible(true);
            if (isChartMode(NORMAL_MODE)) {
                this.combinedPlot.setShareDomainCrosshair(true);
            }
            this.parent.setEditButtonEnable(false);
            break;
        }
        case RECORD_SELECTOR_SELECTED: {
            this.chartPanel.setHorizontalAxisTrace(true);
            this.updateChartInfo(-1);
            if (this.existedTimeList != null && this.existedTimeList.size() > 0) {
                verticalAxisTraceValue = existedTimeList.get(this.existedTimeList.size() - 1).getTime();
                this.isSelectedRecordFixed = true;
            }
            clearDirtyDraw();
            this.parent.setEditButtonEnable(false);
            break;
        }
        case DRAGGED_ZOOM_IN_SELECTED: {
            this.parent.setEditButtonEnable(false);
        }
        default: {
            isDuringDraw = false;
        }
        }
        this.chartPanel.getChart().setNotify(true);
        this.currentOperate = operate;
    }

    private static final int MOVE_STEP_COUNT = 1;
    private static final int MIN_VISIBLE_UNIT_COUNT = 10;

    public void keyPressed(int keyCode) {
        if (existedTimeList == null || this.existedTimeList.size() == 0) {
            return;
        }
        if (keyCode == KeyEvent.VK_LEFT) {
            if (isOperate(RECORD_SELECTOR_SELECTED)) {
                int newSel = currentSel - 1;
                if (newSel < 0)
                    newSel = 0;
                verticalAxisTraceValue = existedTimeList.get(newSel).getTime();
                this.updateChartInfo(newSel);
                this.isSelectedRecordFixed = true;
                if (newSel < this.visibleRangeModel.getVisibleStart()
                        || newSel > this.visibleRangeModel.getVisibleEnd()) {
                    this.visibleRangeModel.moveVisibleRange(newSel - this.visibleRangeModel.getVisibleStart());
                } else {
                    clearDirtyDraw();
                }
            } else {
                this.visibleRangeModel.moveVisibleRange(-1);
            }
            return;
        }
        if (keyCode == KeyEvent.VK_RIGHT) {
            if (isOperate(RECORD_SELECTOR_SELECTED)) {
                int newSel = currentSel + 1;
                if (newSel >= existedTimeList.size())
                    newSel = existedTimeList.size() - 1;
                verticalAxisTraceValue = existedTimeList.get(newSel).getTime();
                this.updateChartInfo(newSel);
                this.isSelectedRecordFixed = true;
                if (newSel < this.visibleRangeModel.getVisibleStart()
                        || newSel > this.visibleRangeModel.getVisibleEnd()) {
                    this.visibleRangeModel.moveVisibleRange(newSel - this.visibleRangeModel.getVisibleEnd());
                } else {
                    clearDirtyDraw();
                }
            } else {
                this.visibleRangeModel.moveVisibleRange(1);
            }
            return;
        }
        if ((keyCode == KeyEvent.VK_UP) || (keyCode == KeyEvent.VK_SUBTRACT)) {
            this.visibleRangeModel.zoomVisibleRange(this.zoomOutRange);
            return;
        }
        if ((keyCode == KeyEvent.VK_DOWN) || (keyCode == KeyEvent.VK_ADD)) {
            this.visibleRangeModel.zoomVisibleRange(this.zoomInRange);
            return;
        }
    }

    public void keyPressed(KeyEvent e) {
        keyPressed(e.getKeyCode());
    }

    public void keyReleased(KeyEvent e) {
    }

    public void keyTyped(KeyEvent e) {
    }

    public void chartMousePressed(MouseEvent e) {
        if (isOperate(EDIT_TEXTBOX_SELECTED) || isOperate(EDIT_DELETE_LAST_SELECTED)) {
            return;
        }
        Rectangle2D screenDataArea = this.chartPanel.getScreenDataArea(e.getX(), e.getY());
        if (screenDataArea != null && screenDataArea.contains(e.getPoint())) {
            switch (this.currentOperate) {
            case DEFAULT_STATE: {
                chartPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                break;
            }
            case EDIT_DRAW_LINE_SELECTED: {
                chartPanel.setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
                break;
            }
            case EDIT_TREND_LINE_SELECTED: {
                chartPanel.setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
                break;
            }
            case EDIT_PARALLEL_LINE_SELECTED: {
                chartPanel.setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
                break;
            }
            }
        }
        this.panLast = e.getPoint();
        processMousePressAndDrag(e);
    }

    private boolean draggedAfterPress = false;

    public void chartMouseReleased(MouseEvent e) {
        chartPanel.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
        if (isOperate(DRAGGED_ZOOM_IN_SELECTED)) {
            if (this.existedTimeList == null) {
                return;
            }
            this.zoomArea = null;
            Object[] mainPlotAndArea = getMainPlotAndArea();
            Rectangle2D mainDataArea = (Rectangle2D) mainPlotAndArea[1];
            int prevDx = this.panLast.x;
            if (!mainDataArea.contains(panLast)) {
                clearDirtyDraw();
                return;
            }
            int curDx = e.getPoint().x;
            curDx = (int) Math.min(curDx, mainDataArea.getMaxX());
            if (curDx <= prevDx) {
                clearDirtyDraw();
                return;
            }
            ValueAxis domainAxis = this.combinedPlot.getDomainAxis();
            RectangleEdge domainAxisEdge = this.combinedPlot.getMainPlot().getDomainAxisEdge();
            Point2D point2D = chartPanel.translateScreenToJava2D(new Point(prevDx, e.getY()));
            double preX = domainAxis.java2DToValue(point2D.getX(), mainDataArea, domainAxisEdge);
            point2D = chartPanel.translateScreenToJava2D(new Point(curDx, e.getY()));
            double curX = domainAxis.java2DToValue(point2D.getX(), mainDataArea, domainAxisEdge);
            int preIndex = closeTimeIndexInDataset((long) preX);
            int curIndex = closeTimeIndexInDataset((long) curX);
            if (curIndex - preIndex <= MIN_VISIBLE_UNIT_COUNT) {
                clearDirtyDraw();
                return;
            }
            this.visibleRangeModel.moveVisibleRange(preIndex + 1, curIndex);
            return;
        }
        if (!isDuringDraw) {
            panLast = null;
            return;
        }
        if (isOperate(FIBONACCCI_ARCS_SELECTED) || isOperate(FIBONACCCI_FANS_SELECTED))
            return;

        int mouseX = e.getPoint().x;
        int mouseY = e.getPoint().y;
        if (!moveStartPoint || !moveEndPoint) {
            ValueAxis domainAxis = this.combinedPlot.getDomainAxis();
            RectangleEdge domainAxisEdge = this.combinedPlot.getMainPlot().getDomainAxisEdge();
            double[] adsorbPoint = getKlineAdsorbPoint4Config(e.getPoint(), curEditPlot, drawArea, domainAxis,
                                                              domainAxisEdge);
            mouseX = (int) adsorbPoint[0];
            mouseY = (int) adsorbPoint[1];
        }

        if (isOperate(EDIT_POINT_SELECTED)) {
            moveX = e.getPoint().x - this.panLast.x;
            moveY = e.getPoint().y - this.panLast.y;
            if (this.drawType == 2 && this.moveParallelSecond) {
                if (this.moveStartPoint && this.moveEndPoint) {
                    offsetX += moveX;
                    offsetY += moveY;
                } else if (this.moveStartPoint) {
                    x1 += moveX;
                    y1 += moveY;
                } else if (this.moveEndPoint) {
                    x2 += moveX;
                    y2 += moveY;
                }
            } else {
                if (drawType == 1) {
                    moveX = mouseX - this.panLast.x;
                    moveY = mouseY - this.panLast.y;
                }

                if (this.moveStartPoint) {
                    x1 += moveX;
                    y1 += moveY;
                }
                if (this.moveEndPoint) {
                    x2 += moveX;
                    y2 += moveY;
                }
                if (this.moveStartPoint && this.moveEndPoint) {
                    offsetX -= moveX;
                    offsetY -= moveY;
                }
            }
        } else {
            // x2 = e.getPoint().x;
            // y2 = e.getPoint().y;
            x2 = mouseX;
            y2 = mouseY;
        }

        // Check draw shape all in draw area
        double[] pleOffset = null;
        boolean invalidParallel = false;
        if (isOperate(EDIT_PARALLEL_LINE_SELECTED)) {
            pleOffset = calDefaultParallelOffset(this.panLast.getX(), this.panLast.getY(), (float) e.getX(), (float) e
                    .getY(), parallel2DGap);
            double tempX = e.getPoint().getX() + pleOffset[0];
            double tempY = e.getPoint().getY() + pleOffset[1];
            boolean p1Ok = drawArea.contains(tempX, tempY);
            tempX = this.panLast.getX() + pleOffset[0];
            tempY = this.panLast.getY() + pleOffset[1];
            boolean p2Ok = drawArea.contains(tempX, tempY);
            invalidParallel = !(p1Ok && p2Ok);
        }

        boolean invalidPointMove = false;
        if (isOperate(EDIT_POINT_SELECTED)) {
            boolean isDragParallelLine = pointAnnotation instanceof ParallelLineAnnotation;
            if (isDragParallelLine) {
                if (!drawArea.contains(x1 + offsetX, y1 + offsetY) || !drawArea.contains(x2 + offsetX, y2 + offsetY)) {
                    invalidPointMove = true;
                }
            }

            if (!drawArea.contains(x1, y1) || !drawArea.contains(x2, y2)) {
                invalidPointMove = true;
            }
        }
        // invalid condition
        if (this.panLast == null || drawArea == null || e.getPoint() == null || this.curEditPlot == null)
            return;

        ValueAxis domainAxis = this.curEditPlot.getDomainAxis();
        RectangleEdge domainAxisEdge = this.curEditPlot.getDomainAxisEdge();
        ValueAxis rangeAxis = this.curEditPlot.getRangeAxis();
        RectangleEdge rangeAxisEdge = this.curEditPlot.getRangeAxisEdge();
        if (isChartMode(NORMAL_MODE)) {
            domainAxis = this.combinedPlot.getDomainAxis();
            domainAxisEdge = this.combinedPlot.getDomainAxisEdge();
        }

        // Point2D point2D = chartPanel.translateScreenToJava2D(e.getPoint());
        // double curX = domainAxis.java2DToValue(point2D.getX(), drawArea, domainAxisEdge);
        // double curY = rangeAxis.java2DToValue(point2D.getY(), drawArea, rangeAxisEdge);

        double curX = domainAxis.java2DToValue(mouseX, drawArea, domainAxisEdge);
        double curY = rangeAxis.java2DToValue(mouseY, drawArea, rangeAxisEdge);

        double lastAxisValueX = domainAxis.java2DToValue(x1, drawArea, domainAxisEdge);
        double lastAxisValueY = rangeAxis.java2DToValue(y1, drawArea, rangeAxisEdge);

        switch (this.currentOperate) {
        case EDIT_POINT_SELECTED: {
            Point2D point2D1 = chartPanel.translateScreenToJava2D(new Point((int) x1, (int) y1));
            double point1XValue = domainAxis.java2DToValue(point2D1.getX(), drawArea, domainAxisEdge);
            double point1YValue = rangeAxis.java2DToValue(point2D1.getY(), drawArea, rangeAxisEdge);
            Point2D point2D2 = chartPanel.translateScreenToJava2D(new Point((int) x2, (int) y2));
            double point2XValue = domainAxis.java2DToValue(point2D2.getX(), drawArea, domainAxisEdge);
            double point2YValue = rangeAxis.java2DToValue(point2D2.getY(), drawArea, rangeAxisEdge);
            if (pointAnnotation instanceof ETLineAnnotation) {
                ETLineAnnotation tempPointAnnotation = (ETLineAnnotation) pointAnnotation;
                AbstractXYAnnotation annotation = new ETLineAnnotation(point1XValue, point1YValue, point2XValue,
                        point2YValue, annotationStroke, dataModel4ChartConfig.getColorLineChart(), tempPointAnnotation.isLineTrend());
                annotation.setURL(this.curEditPlot + " XYLine: (" + point1XValue + ", " + point1YValue + ","
                        + point2XValue + "," + point2YValue + ")");
                this.curEditPlot.addAnnotation(annotation);
            } else if (pointAnnotation instanceof ArrowLineAnnotation) {
                AbstractXYAnnotation annotation = new ArrowLineAnnotation(point1XValue, point1YValue, point2XValue,
                        point2YValue, annotationStroke, dataModel4ChartConfig.getColorArrow());
                annotation.setURL(this.curEditPlot + " ArrowLine: (" + point1XValue + ", " + point1YValue + ","
                        + point2XValue + "," + point2YValue + ")");
                this.curEditPlot.addAnnotation(annotation);
            } else if (pointAnnotation instanceof ParallelLineAnnotation) {
                ParallelLineAnnotation tempPointAnnotation = (ParallelLineAnnotation) pointAnnotation;
                Point2D point2D3 = chartPanel.translateScreenToJava2D(new Point(x1 + offsetX, y1 + offsetY));
                double point3XValue = domainAxis.java2DToValue(point2D3.getX(), drawArea, domainAxisEdge);
                double point3YValue = rangeAxis.java2DToValue(point2D3.getY(), drawArea, rangeAxisEdge);
                ParallelLineAnnotation annotation = new ParallelLineAnnotation(point1XValue, point1YValue,
                        point2XValue, point2YValue, point3XValue - point1XValue, point3YValue - point1YValue,
                        annotationStroke, dataModel4ChartConfig.getColorParallel(), tempPointAnnotation.isParallelSegment());
                annotation.setURL(this.curEditPlot + " Parallel Line: (" + point1XValue + ", " + point1YValue + ","
                        + point2XValue + "," + point2YValue + ", " + (point3XValue - point1XValue) + ", "
                        + (point3YValue - point1YValue) + ")");
                this.curEditPlot.addAnnotation(annotation);
            } else if (pointAnnotation instanceof XYTextAnnotation) {
                double point3XValue = domainAxis.java2DToValue(x1, drawArea, domainAxisEdge);
                double point3YValue = rangeAxis.java2DToValue(y1, drawArea, rangeAxisEdge);
                ((XYTextAnnotation) pointAnnotation).setX1(point3XValue);
                ((XYTextAnnotation) pointAnnotation).setY1(point3YValue);
                pointAnnotation.setURL("XYText: (" + point3XValue + ", " + point3YValue + ") :"
                        + ((XYTextAnnotation) pointAnnotation).getText());
                this.curEditPlot.addAnnotation(pointAnnotation);
            }
            break;
        }
        case EDIT_DRAW_LINE_SELECTED: {
            AbstractXYAnnotation annotation = new ETLineAnnotation(lastAxisValueX, lastAxisValueY, curX, curY,
                    annotationStroke, dataModel4ChartConfig.getColorLineChart(), dataModel4ChartConfig.isLineTrend());
            annotation.setURL(this.curEditPlot + " XYLine: (" + lastAxisValueX + ", " + lastAxisValueY + "," + curX
                    + "," + curY + ")");
            this.curEditPlot.addAnnotation(annotation);
            break;// must clear temp value
        }
        case EDIT_TREND_LINE_SELECTED: {
            // AbstractXYAnnotation annotation = new ArrowLineAnnotation(lastAxisValueX, lastAxisValueY, curX, curY,
            // annotationStroke, model.getColorArrow());
            // annotation.setURL(this.curEditPlot + " ArrowLine: (" + lastAxisValueX + ", " + lastAxisValueY + "," +
            // curX
            // + "," + curY + ")");
            // this.curEditPlot.addAnnotation(annotation);
            // break;// must clear temp value
            //            

            boolean isReleaseNotSamePress = draggedAfterPress && (!e.getPoint().equals(this.panLast));
            draggedAfterPress = false;
            if (!isReleaseNotSamePress) {
                clearDirtyDraw();
                return;
            }
            AbstractXYAnnotation arrowLineAnnotation = new ArrowLineAnnotation(lastAxisValueX, lastAxisValueY, curX,
                    curY, annotationStroke, dataModel4ChartConfig.getColorArrow());
            arrowLineAnnotation.setURL(this.curEditPlot + " ArrowLine: (" + lastAxisValueX + ", " + lastAxisValueY
                    + "," + curX + "," + curY + ")");
            this.curEditPlot.addAnnotation(arrowLineAnnotation);
            // parent.addEdit(arrowLineAnnotation, curEditPlotIndex);
            break;// must clear temp value

        }
        case EDIT_PARALLEL_LINE_SELECTED: {
            double x3 = x1 + pleOffset[0];
            double y3 = y1 + pleOffset[1];
            Point2D tempPoint2D = chartPanel.translateScreenToJava2D(new Point((int) x3, (int) y3));
            double tempPointXValue = domainAxis.java2DToValue(tempPoint2D.getX(), drawArea, domainAxisEdge);
            double tempPointYValue = rangeAxis.java2DToValue(tempPoint2D.getY(), drawArea, rangeAxisEdge);
            ParallelLineAnnotation annotation = new ParallelLineAnnotation(lastAxisValueX, lastAxisValueY, curX, curY,
                    tempPointXValue - lastAxisValueX, tempPointYValue - lastAxisValueY, annotationStroke, dataModel4ChartConfig
                            .getColorParallel(), dataModel4ChartConfig.isParallelSegment());
            annotation.setURL(this.curEditPlot + " Parallel Line: (" + lastAxisValueX + ", " + lastAxisValueY + ", "
                    + curX + ", " + curY + ", " + (tempPointXValue - lastAxisValueX) + ", "
                    + (tempPointYValue - lastAxisValueY) + ")");
            this.curEditPlot.addAnnotation(annotation);
            break;// must clear temp value
        }
        }
        clearTempDrawValue();
    }

    boolean isAddedText = false;

    public void chartMouseClicked(MouseEvent event) {
        if (existedTimeList == null) {
            return;
        }
        if (isOperate(DRAGGED_ZOOM_IN_SELECTED)) {
            if (event.getClickCount() == 2) {
                this.visibleRangeModel.setVisibleLengthToPref();
            }
        }
        ChartEntity entity = getChartEntityUnderPoint(event.getPoint());

        // process click button on chart
        if (entity instanceof ButtonEntity) {
            ButtonEntity buttonEntity = (ButtonEntity) entity;
            Object parent = buttonEntity.getButton().getParent();
            if (parent instanceof XYPlot) {
                processPlotButtonClicked(buttonEntity.getButton());
            }
            return;
        }

        int x = event.getX();
        int y = event.getY();

        Object[] plotAndAreaUnderMouse = getPlotAndAreaUnderPoint(event.getPoint());
        if (plotAndAreaUnderMouse == null || plotAndAreaUnderMouse[0] == this.combinedPlot) {
            return;
        }
        final XYPlot subplot = (XYPlot) plotAndAreaUnderMouse[0];

        // ------------- process delete annotation
        if (isOperate(EDIT_DELETE_LAST_SELECTED)) {
            if (entity instanceof XYAnnotationEntity) {
                AbstractXYAnnotation annotation = findAnnotationByEntity(subplot, (XYAnnotationEntity) entity);
                if (annotation != null) {
                    subplot.removeAnnotation(annotation);
                }
            }
            return;
        }

        // -------------- process draw text annotation
        if (this.isOperate(EDIT_TEXTBOX_SELECTED)) {
            if (!AccessRightController.getInstance().isTVB_Mode() && viewType == IQChartScreen.VIEW_TYPE_NORMAL) {
                Rectangle2D dataArea = (Rectangle2D) plotAndAreaUnderMouse[1];
                ValueAxis domainAxis = subplot.getDomainAxis();
                RectangleEdge domainAxisEdge = subplot.getDomainAxisEdge();
                ValueAxis rangeAxis = subplot.getRangeAxis();
                RectangleEdge rangeAxisEdge = subplot.getRangeAxisEdge();
                if (isChartMode(NORMAL_MODE)) {
                    domainAxis = this.combinedPlot.getDomainAxis();
                    domainAxisEdge = this.combinedPlot.getDomainAxisEdge();
                }

                Point2D point2D = chartPanel.translateScreenToJava2D(new Point(x, y));
                final double curX = domainAxis.java2DToValue(point2D.getX(), dataArea, domainAxisEdge);
                final double curY = rangeAxis.java2DToValue(point2D.getY(), dataArea, rangeAxisEdge);
                isAddedText = false;

                final JPopupMenu popup = new JPopupMenu();
                final JTextField textField = new JTextField(8);
                popup.add(textField, "1, 1");
                popup.show(this.chartPanel, x, y);
                textField.setForeground(dataModel4ChartConfig.getColorTextItem());
                textField.setBackground(dataModel4ChartConfig.getColorTextBG());
                textField.requestFocusInWindow();
                isAddedText = false;

                textField.addFocusListener(new FocusAdapter() {
                    public void focusLost(FocusEvent e) {
                        if (isAddedText || textField.getText() == null || textField.getText().trim().equals("")) {
                            return;
                        }
                        isAddedText = true;
                        XYTextAnnotation annotation = new XYTextAnnotation(textField.getText(), curX, curY);
                        annotation.setTextAnchor(TextAnchor.TOP_LEFT);
                        annotation.setPaint(dataModel4ChartConfig.getColorTextItem());
                        annotation.setBackgroundPaint(dataModel4ChartConfig.getColorTextBG());
                        annotation.setURL(subplot + " XYText: (" + curX + ", " + curY + ") :" + textField.getText());
                        subplot.addAnnotation(annotation);
                        popup.setVisible(false);
                    }
                });
                textField.addActionListener(new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        if (isAddedText || textField.getText() == null || textField.getText().trim().equals("")) {
                            return;
                        }
                        isAddedText = true;
                        XYTextAnnotation annotation = new XYTextAnnotation(textField.getText(), curX, curY);
                        annotation.setTextAnchor(TextAnchor.TOP_LEFT);
                        annotation.setPaint(dataModel4ChartConfig.getColorTextItem());
                        annotation.setBackgroundPaint(dataModel4ChartConfig.getColorTextBG());
                        annotation.setURL("XYText: (" + curX + ", " + curY + ") :" + textField.getText());
                        subplot.addAnnotation(annotation);
                        popup.setVisible(false);
                    }
                });
            } else {
                buildTVBTextAnnotation(subplot, plotAndAreaUnderMouse[1], event);
            }
        }
    }

    private void buildTVBTextAnnotation(final XYPlot subplot, final Object plotAndAreaUnderMouse, final MouseEvent event) {
        Rectangle2D dataArea = (Rectangle2D) plotAndAreaUnderMouse;
        ValueAxis domainAxis = subplot.getDomainAxis();
        RectangleEdge domainAxisEdge = subplot.getDomainAxisEdge();
        ValueAxis rangeAxis = subplot.getRangeAxis();
        RectangleEdge rangeAxisEdge = subplot.getRangeAxisEdge();
        if (isChartMode(NORMAL_MODE)) {
            domainAxis = this.combinedPlot.getDomainAxis();
            domainAxisEdge = this.combinedPlot.getDomainAxisEdge();
        }

        Point2D point2D = chartPanel.translateScreenToJava2D(new Point(event.getX(), event.getY()));
        final double curX = domainAxis.java2DToValue(point2D.getX(), dataArea, domainAxisEdge);
        final double curY = rangeAxis.java2DToValue(point2D.getY(), dataArea, rangeAxisEdge);
        isAddedText = false;
        PropertyChangeListener textEditListener = new PropertyChangeListener() {

            public void propertyChange(PropertyChangeEvent evt) {
                if ("HIDE".equals(evt.getOldValue())) {
                    return;
                }
                FloatTextEditor editor = FloatTextEditor.getInstance();
                String text = editor.getText();
                if (text != null && text.trim().length() > 0) {
                    isAddedText = true;
                    Color c = editor.getTextForeground();
                    Color bg = editor.getTextBackground();
                    Font font = editor.getTextFont();
                    XYTextAnnotation annotation = new XYTextAnnotation(text, curX, curY);
                    annotation.setFont(font);
                    annotation.setTextAnchor(TextAnchor.TOP_LEFT);
                    annotation.setPaint(c);
                    annotation.setBackgroundPaint(bg);
                    annotation.setURL(subplot + " XYText: (" + curX + ", " + curY + ") :" + text);
                    subplot.addAnnotation(annotation);
                    editor.hideEditor();
                }
            }
        };
        FloatTextEditor.getInstance().setRange(dataArea);
        FloatTextEditor.getInstance().saveLastTextIfNotEmpty();
        FloatTextEditor.getInstance().showEditor(this.chartPanel, event.getX(), event.getY(), textEditListener);
    }

    private Point panLast;

    public void chartMouseDragged(MouseEvent e) {
        processMousePressAndDrag(e);
    }

    public void chartMouseMoved(MouseEvent e) {
        if (isOperate(VALUE_CURSOR_SELECTED)) {
            if (this.existedTimeList == null || this.existedTimeList.size() == 0) {
                return;
            }
            Object[] plotAndArea = getPlotAndAreaUnderPoint(e.getPoint());
            if (plotAndArea == null) {
                return;
            }
            if (!(plotAndArea[0] instanceof ETXYPlot)) {
                return;
            }
            ETXYPlot plot = (ETXYPlot) plotAndArea[0];
            Rectangle2D plotArea = (Rectangle2D) plotAndArea[1];
            ValueAxis domainAxis = plot.getDomainAxis();
            RectangleEdge domainAxisEdge = plot.getDomainAxisEdge();
            if (!plotArea.contains(e.getPoint())) {
                return;
            }
            Point2D point2D = chartPanel.translateScreenToJava2D(new Point(e.getX(), e.getY()));
            double curX = domainAxis.java2DToValue(point2D.getX(), plotArea, domainAxisEdge);
            long l = (long) curX;
            int i = 0;
            i = closeTimeIndexInDataset(l);
            if (i < existedTimeList.size() - 1) {
                double nextX = domainAxis.valueToJava2D(existedTimeList.get(i + 1).getTime(), plotArea, domainAxisEdge);
                double preX = domainAxis.valueToJava2D(existedTimeList.get(i).getTime(), plotArea, domainAxisEdge);
                if (nextX - e.getX() < e.getX() - preX) {
                    i = i + 1;
                }
            }
            if (isChartMode(COMPARISON_MODE)) {
                this.updateChartInfo(i);
            } else {
                if (i != -1) {
                    this.updateChartInfo(i);
                    this.isSelectedRecordFixed = true;
                }
            }
            return;
        }
        if (isOperate(FIBONACCCI_ARCS_SELECTED) || isOperate(FIBONACCCI_FANS_SELECTED)) {
            if (this.panLast == null)
                return;
            line.setLine(this.panLast, e.getPoint());
            clearDirtyDraw();
            Graphics2D g2 = (Graphics2D) this.chartPanel.getGraphics();
            g2.setClip(drawArea);
            g2.setStroke(annotationStroke);
            g2.draw(line);
            g2.setPaintMode();
            g2.dispose();
            return;
        }
        if (!isOperate(EDIT_POINT_SELECTED) && !isOperate(EDIT_DELETE_LAST_SELECTED)) {
            return;
        }
        clearDirtyDraw();
        ChartEntity chartEntity = getChartEntityUnderPoint(e.getPoint());
        if (!(chartEntity instanceof XYAnnotationEntity)) {
            clearTempDrawValue();
        } else {
            Object[] plotAndAreaUnderMouse = getPlotAndAreaUnderPoint(e.getPoint());
            if (plotAndAreaUnderMouse == null || plotAndAreaUnderMouse[0] == this.combinedPlot) {
                return;
            }

            XYPlot subplot = (XYPlot) plotAndAreaUnderMouse[0];
            drawArea = (Rectangle2D) plotAndAreaUnderMouse[1];
            Object[] mainPlotAndArea = getMainPlotAndArea();
            XYPlot mainPlot = (XYPlot) mainPlotAndArea[0];
            ValueAxis domainAxis = mainPlot.getDomainAxis();
            RectangleEdge domainAxisEdge = mainPlot.getDomainAxisEdge();
            ValueAxis rangeAxis = subplot.getRangeAxis();
            RectangleEdge rangeAxisEdge = subplot.getRangeAxisEdge();

            XYAnnotationEntity annotationEntity = (XYAnnotationEntity) chartEntity;
            // find annotation
            pointAnnotation = findAnnotationByEntity(subplot, annotationEntity);
            if (pointAnnotation instanceof ETLineAnnotation) {
                ETLineAnnotation annotation = (ETLineAnnotation) pointAnnotation;
                drawType = 0;
                x1 = (int) domainAxis.valueToJava2D(annotation.getX1(), drawArea, domainAxisEdge);
                y1 = (int) rangeAxis.valueToJava2D(annotation.getY1(), drawArea, rangeAxisEdge);
                x2 = (int) domainAxis.valueToJava2D(annotation.getX2(), drawArea, domainAxisEdge);
                y2 = (int) rangeAxis.valueToJava2D(annotation.getY2(), drawArea, rangeAxisEdge);
            } else if (pointAnnotation instanceof ArrowLineAnnotation) {
                ArrowLineAnnotation annotation = (ArrowLineAnnotation) pointAnnotation;
                drawType = 1;
                x1 = (int) domainAxis.valueToJava2D(annotation.getX1(), drawArea, domainAxisEdge);
                y1 = (int) rangeAxis.valueToJava2D(annotation.getY1(), drawArea, rangeAxisEdge);
                x2 = (int) domainAxis.valueToJava2D(annotation.getX2(), drawArea, domainAxisEdge);
                y2 = (int) rangeAxis.valueToJava2D(annotation.getY2(), drawArea, rangeAxisEdge);
            } else if (pointAnnotation instanceof ParallelLineAnnotation) {
                ParallelLineAnnotation annotation = (ParallelLineAnnotation) pointAnnotation;
                drawType = 2;
                x1 = (int) domainAxis.valueToJava2D(annotation.getX1(), drawArea, domainAxisEdge);
                y1 = (int) rangeAxis.valueToJava2D(annotation.getY1(), drawArea, rangeAxisEdge);
                x2 = (int) domainAxis.valueToJava2D(annotation.getX2(), drawArea, domainAxisEdge);
                y2 = (int) rangeAxis.valueToJava2D(annotation.getY2(), drawArea, rangeAxisEdge);
                int x3 = (int) domainAxis.valueToJava2D(annotation.getX1() + annotation.getXOffset(), drawArea,
                                                        domainAxisEdge);
                int y3 = (int) rangeAxis.valueToJava2D(annotation.getY1() + annotation.getYOffset(), drawArea,
                                                       rangeAxisEdge);
                offsetX = x3 - x1;
                offsetY = y3 - y1;
            }
            isHighlight = true;
            isDuringDraw = true;
        }
        return;
    }

    private ChartEntity getChartEntityUnderPoint(Point point) {
        Insets insets = chartPanel.getInsets();
        double x = (point.getX() - insets.left) / chartPanel.getScaleX();
        double y = (point.getY() - insets.top) / chartPanel.getScaleY();
        EntityCollection entities = this.chartPanel.getChartRenderingInfo().getEntityCollection();
        if (entities != null) {
            return entities.getEntity(x, y);
        }
        return null;
    }

    private Object[] getPlotAndAreaUnderPoint(Point point) {
        PlotRenderingInfo plotRenderingInfo = this.chartPanel.getChartRenderingInfo().getPlotInfo();
        if (!plotRenderingInfo.getDataArea().contains(point)) {
            return null;
        }
        Object[] result = new Object[2];
        if (isChartMode(COMPARISON_MODE)) {
            result[0] = this.comparisonPlot;
            result[1] = plotRenderingInfo.getDataArea();
            return result;
        } else if (isChartMode(NORMAL_MODE)) {
            int subPlotIndex = plotRenderingInfo.getSubplotIndex(point);
            if (subPlotIndex == -1) {
                result[0] = this.combinedPlot;
                result[1] = plotRenderingInfo.getDataArea();
                return result;
            }
            result[0] = this.combinedPlot.getSubplots().get(subPlotIndex);
            result[1] = plotRenderingInfo.getSubplotInfo(subPlotIndex).getDataArea();
            return result;
        }
        return null;
    }

    private Object[] getMainPlotAndArea() {
        PlotRenderingInfo plotRenderingInfo = this.chartPanel.getChartRenderingInfo().getPlotInfo();
        Object[] result = new Object[2];
        if (isChartMode(COMPARISON_MODE)) {
            result[0] = this.comparisonPlot;
            result[1] = plotRenderingInfo.getDataArea();
            return result;
        } else if (isChartMode(NORMAL_MODE)) {
            if (this.combinedPlot.getSubplots().size() <= 0)
                return null;
            result[0] = this.combinedPlot.getSubplots().get(0);
            result[1] = plotRenderingInfo.getSubplotInfo(0).getDataArea();
            return result;
        }
        return null;
    }

    public void actionPerformed(ActionEvent e) {
     	this.setTitleFont();
        if ("TECHNICAL_ANALYZE".equals(e.getActionCommand())) {
            if (isChartMode(COMPARISON_MODE)) {
                return;
            }
            AbstractButton btn = (AbstractButton) e.getSource();
            Point location = btn.getLocation();
            Component btnParent = btn.getParent();

            if (technicalAnalyserSelectPane.isShowing()) {
                return;
            } else {
                technicalAnalyserSelectPane.setBounds(0, 0, 360, 300);
                technicalAnalyserSelectPane.show(mainTiList, addedTiList, btnParent, (int) location.getX()
                        - ((int) technicalAnalyserSelectPane.getPreferredSize().getWidth() - btn.getWidth()),
                                                 (int) location.getY() + btn.getHeight(), tiOkClickListener);
            }
            return;
        } else if ("CHART_COMPARE".equals(e.getActionCommand())) {
            AbstractButton btn = (AbstractButton) e.getSource();
            if (btn.isSelected()) {
                this.setChartMode(COMPARISON_MODE);
            } else {
                this.setChartMode(NORMAL_MODE);
            }
        } else if ("CANDLESTICK_CHART".equals(e.getActionCommand())) {
            if (isChartMode(COMPARISON_MODE)) {
                return;
            }
            if (isChartRendererType(CANDLESTICK_RENDERER)) {
                return;
            }
            this.displayCandlestickChart();
            return;
        } else if ("HIGHLOW_CHART".equals(e.getActionCommand())) {
            if (isChartMode(COMPARISON_MODE)) {
                return;
            }
            if (isChartRendererType(HIGH_LOW_RENDERER)) {
                return;
            }
            this.displayHighLowChart();
            return;
        } else if ("LINE_CHART".equals(e.getActionCommand())) {
            if (isChartMode(COMPARISON_MODE)) {
                return;
            }
            if (isChartRendererType(LINE_RENDERER)) {
                return;
            }
            this.displayLineChart();
            return;
        } else if ("AREA_CHART".equals(e.getActionCommand())) {
            if (isChartMode(COMPARISON_MODE)) {
                return;
            }
            if (isChartRendererType(AREA_RENDERER)) {
                return;
            }
            this.displayAreaChart();
            return;
        } else if ("RECORD_SELECTOR".equals(e.getActionCommand())) {
            AbstractButton btn = (AbstractButton) e.getSource();
            if (btn.isSelected()) {
                this.setCurrentOperate(ETChartPanel.RECORD_SELECTOR_SELECTED);
            } else {
                this.setCurrentOperate(ETChartPanel.DEFAULT_STATE);
            }
            return;
        } else if ("VALUE_CURSOR".equals(e.getActionCommand())) {
            AbstractButton btn = (AbstractButton) e.getSource();
            if (btn.isSelected()) {
                this.setCurrentOperate(ETChartPanel.VALUE_CURSOR_SELECTED);
            } else {
                this.setCurrentOperate(ETChartPanel.DEFAULT_STATE);
            }
            return;
        } else if ("ZOOM_OUT".equals(e.getActionCommand())) {
            AbstractButton btn = (AbstractButton) e.getSource();
            btn.setSelected(false);
            this.visibleRangeModel.zoomVisibleRange(this.zoomOutRange);// Changed by Rocky
            return;
        } else if ("ZOOM_IN".equals(e.getActionCommand())) {
            AbstractButton btn = (AbstractButton) e.getSource();
            btn.setSelected(false);
            this.visibleRangeModel.zoomVisibleRange(this.zoomInRange);// Changed by Rocky
            return;
        } else if ("ZOOM_IN_DRAGGED".equals(e.getActionCommand())) {
            AbstractButton btn = (AbstractButton) e.getSource();
            if (btn.isSelected()) {
                this.setCurrentOperate(DRAGGED_ZOOM_IN_SELECTED);
            } else {
                this.setCurrentOperate(ETChartPanel.DEFAULT_STATE);
            }
            return;
        } else if ("HAND_DRAGGED".equals(e.getActionCommand())) {
            AbstractButton btn = (AbstractButton) e.getSource();
            btn.setSelected(true);
            this.setCurrentOperate(ETChartPanel.DEFAULT_STATE);
            return;
        } else if ("GRID_LINES".equals(e.getActionCommand())) {
            AbstractButton btn = (AbstractButton) e.getSource();
            if (btn.isSelected()) {
                this.combinedPlot.setDomainGridlinesVisible(true);
                this.combinedPlot.setRangeGridlinesVisible(true);
                buttonHorizontalGridLines.setSelected(false);
                buttonVerticalGridLines.setSelected(false);
            } else {
                this.combinedPlot.setDomainGridlinesVisible(false);
                this.combinedPlot.setRangeGridlinesVisible(false);
            }
        } else if ("VERTICAL_GRID_LINES".equals(e.getActionCommand())) {
            AbstractButton btn = (AbstractButton) e.getSource();
            if (btn.isSelected()) {
                buttonBothGridLines.setSelected(false);
                buttonHorizontalGridLines.setSelected(false);
                this.combinedPlot.setDomainGridlinesVisible(true);
                this.combinedPlot.setRangeGridlinesVisible(false);
            } else {
                this.combinedPlot.setDomainGridlinesVisible(false);
                this.combinedPlot.setRangeGridlinesVisible(false);
            }
        } else if ("HORIZONTAL_GRID_LINES".equals(e.getActionCommand())) {
            AbstractButton btn = (AbstractButton) e.getSource();
            if (btn.isSelected()) {
                buttonBothGridLines.setSelected(false);
                buttonVerticalGridLines.setSelected(false);
                this.combinedPlot.setDomainGridlinesVisible(false);
                this.combinedPlot.setRangeGridlinesVisible(true);
            } else {
                this.combinedPlot.setDomainGridlinesVisible(false);
                this.combinedPlot.setRangeGridlinesVisible(false);
            }
        } else if ("FIBONACCCI_RATIO".equals(e.getActionCommand())) {
            AbstractButton btn = (AbstractButton) e.getSource();
            btn.setSelected(false);
            Point location = btn.getLocation();
            Component btnParent = btn.getParent();
            JPopupMenu popupMenu = new JPopupMenu();
            JCheckBox f_retra = new JCheckBox("Fibonacci Retracements");
            f_retra.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent event) {
                    setCurrentOperate(ETChartPanel.FIBONACCCI_RETRA_SELECTED);
                }
            });
            JCheckBox f_proje = new JCheckBox("Fibonacci Projection");
            f_proje.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent event) {
                    setCurrentOperate(ETChartPanel.FIBONACCCI_PROJE_SELECTED);
                }
            });
            JCheckBox f_arcs = new JCheckBox("Fibonacci Arcs");
            f_arcs.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent event) {
                    setCurrentOperate(ETChartPanel.FIBONACCCI_ARCS_SELECTED);
                }
            });
            JCheckBox f_fans = new JCheckBox("Fibonacci Fans");
            f_fans.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent event) {
                    setCurrentOperate(ETChartPanel.FIBONACCCI_FANS_SELECTED);
                }
            });
            JCheckBox f_time = new JCheckBox("Fibonacci TimeZone");
            f_time.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent event) {
                    setCurrentOperate(ETChartPanel.FIBONACCCI_TIME_SELECTED);
                }
            });
            JButton f_clear = new JButton("Clear All");
            f_clear.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent event) {
                    ETXYPlot mainplot = (ETXYPlot) combinedPlot.getSubplots().get(0);
                    List<Marker> tempSet = new Vector<Marker>(TimeMarkerSet);
                    mainplot.removeDomainMarkers(tempSet);

                    proje_order = 0;
                    fib_proje_xstart = 0;
                    fib_proje[0] = -1;
                    fib_proje[1] = -1;
                    fib_proje[2] = -1;
                    fib_proje_value[0] = -1;
                    fib_proje_value[1] = -1;
                    fib_proje_value[2] = -1;
                    int j = 0;
                    XYPlot mainplot1 = (XYPlot) combinedPlot.getSubplots().get(0);
                    List<XYLineAnnotation> tempSet1 = new Vector<XYLineAnnotation>(ProjeLineAnnSet);
                    for (j = 0; j < ProjeLineAnnSet.size(); j++) {
                        mainplot1.removeAnnotation(tempSet1.get(j));
                    }
                    Projepoints.clear();

                    fib_arcs_xvalue[0] = -1;
                    fib_arcs_yvalue[0] = -1;
                    fib_arcs_xvalue[1] = -1;
                    fib_arcs_yvalue[1] = -1;
                    fib_arcs_xpoint[0] = -1;
                    fib_arcs_ypoint[0] = -1;
                    fib_arcs_xpoint[1] = -1;
                    fib_arcs_ypoint[1] = -1;
                    if (arcs_ann != null)
                        mainplot1.removeAnnotation(arcs_ann);
                    chartPanel.repaint();

                    fib_fans_xvalue[0] = -1;
                    fib_fans_yvalue[0] = -1;
                    fib_fans_xvalue[1] = -1;
                    fib_fans_yvalue[1] = -1;

                    if (fans_ann != null)
                        mainplot1.removeAnnotation(fans_ann);
                    List<XYLineAnnotation> tempSet2 = new Vector<XYLineAnnotation>(FansLineAnnSet);
                    for (j = 0; j < FansLineAnnSet.size(); j++) {
                        mainplot1.removeAnnotation(tempSet2.get(j));
                    }
                    setCurrentOperate(ETChartPanel.DEFAULT_STATE);

                }
            });
            popupMenu.add(f_retra);
            popupMenu.add(f_proje);
            popupMenu.add(f_arcs);
            popupMenu.add(f_fans);
            popupMenu.add(f_time);
            popupMenu.add(f_clear);
            if (popupMenu.isVisible()) {
                popupMenu.setVisible(false);
                return;
            } else {
                popupMenu.show(btnParent, (int) location.getX()
                        - ((int) popupMenu.getPreferredSize().getWidth() - btn.getWidth()), (int) location.getY()
                        + btn.getHeight());
                return;
            }
        } else if ("TICK_1MINUTE".equals(e.getActionCommand())) {
            if (isChartType(TYPE_1_MIN)) {
                return;
            }
            if (this.currentCode != "" && this.currentCode != null)
                cleardata();
            setChartType(TYPE_1_MIN);
            parent.ChangeChartType("I1");
        } else if ("TICK_DAILY".equals(e.getActionCommand())) {
            if (isChartType(TYPE_DAILY)) {
                return;
            }
            if (this.currentCode != "" && this.currentCode != null)
                cleardata();
            setChartType(TYPE_DAILY);
            if (isChartMode(ETChartPanel.COMPARISON_MODE)) {
                // ComparisonList.clear();
                for (int i = 0; i < ComparisonList.size(); i++) {
                    ChartComparison t1 = ComparisonList.get(i);
                    t1.setDataset(null);
                    t1.setpriceDataset(null);
                    ComparisonList.set(i, t1);
                }

                for (int i = 0; i < comparisonPlot.getDatasetCount(); i++) {
                    comparisonPlot.setDataset(i, null);
                }
                ComTimeList.clear();
                for (int i = 0; i < ComparisonList.size(); i++) {
                    parent.ChangeComparisonChartType(ComparisonList.get(i).getField(), "I100", ComparisonList.get(i)
                            .getCode(), ComparisonList.get(i).getType());
                }
            } else
                parent.ChangeChartType("I100");

        } else if ("TICK_5MINUTE".equals(e.getActionCommand())) {
            if (isChartType(TYPE_5_MIN)) {
                return;
            }
            if (this.currentCode != "" && this.currentCode != null)
                cleardata();
            setChartType(TYPE_5_MIN);
            parent.ChangeChartType("I5S2");
        } else if ("TICK_15MINUTE".equals(e.getActionCommand())) {
            if (isChartType(TYPE_15_MIN)) {
                return;
            }
            if (this.currentCode != "" && this.currentCode != null)
                cleardata();
            setChartType(TYPE_15_MIN);
            parent.ChangeChartType("I15");
        } else if ("TICK_30MINUTE".equals(e.getActionCommand())) {
            if (isChartType(TYPE_30_MIN)) {
                return;
            }
            if (this.currentCode != "" && this.currentCode != null)
                cleardata();
            setChartType(TYPE_30_MIN);
            parent.ChangeChartType("I30");
        } else if ("TICK_60MINUTE".equals(e.getActionCommand())) {
            if (isChartType(TYPE_60_MIN)) {
                return;
            }
            if (this.currentCode != "" && this.currentCode != null)
                cleardata();
            setChartType(TYPE_60_MIN);
            parent.ChangeChartType("I60");
        } else if ("TICK_WEEKLY".equals(e.getActionCommand())) {
            if (isChartType(TYPE_WEEKLY)) {
                return;
            }
            if (this.currentCode != "" && this.currentCode != null)
                cleardata();
            setChartType(TYPE_WEEKLY);
            if (isChartMode(ETChartPanel.COMPARISON_MODE)) {
                for (int i = 0; i < ComparisonList.size(); i++) {
                    ChartComparison t1 = ComparisonList.get(i);
                    t1.setDataset(null);
                    t1.setpriceDataset(null);
                    ComparisonList.set(i, t1);
                }

                for (int i = 0; i < comparisonPlot.getDatasetCount(); i++) {
                    comparisonPlot.setDataset(i, null);
                }
                ComTimeList.clear();
                for (int i = 0; i < ComparisonList.size(); i++) {
                    parent.ChangeComparisonChartType(ComparisonList.get(i).getField(), "I101", ComparisonList.get(i)
                            .getCode(), ComparisonList.get(i).getType());
                }
            } else
                parent.ChangeChartType("I101");
        } else if ("TICK_MONTHLY".equals(e.getActionCommand())) {
            if (isChartType(TYPE_MONTHLY)) {
                return;
            }
            if (this.currentCode != "" && this.currentCode != null)
                cleardata();
            setChartType(TYPE_MONTHLY);
            if (isChartMode(ETChartPanel.COMPARISON_MODE)) {
                for (int i = 0; i < ComparisonList.size(); i++) {
                    ChartComparison t1 = ComparisonList.get(i);
                    t1.setDataset(null);
                    t1.setpriceDataset(null);
                    ComparisonList.set(i, t1);
                }

                for (int i = 0; i < comparisonPlot.getDatasetCount(); i++) {
                    comparisonPlot.setDataset(i, null);
                }
                ComTimeList.clear();
                for (int i = 0; i < ComparisonList.size(); i++) {
                    parent.ChangeComparisonChartType(ComparisonList.get(i).getField(), "I102", ComparisonList.get(i)
                            .getCode(), ComparisonList.get(i).getType());
                }
            } else
                parent.ChangeChartType("I102");
        } else if ("SETUP".equals(e.getActionCommand())) {
            parent.popupSetupPanel();
        } else if ("ENTER_TICK".equals(e.getActionCommand())) {
            if (isChartType(TYPE_TICK)) {
                return;
            }
            if (this.currentCode == "" || this.currentCode == null) {
                setChartType(TYPE_TICK);
                parent.ChangeChartType("I1001");
                return;
            }
            if (this.codetype == 1)// future
            {
                cleardata();
                XYPlot mainplot = (XYPlot) this.combinedPlot.getSubplots().get(0);
                for (int i = 0; i < mainplot.getDatasetCount(); i++) {
                    mainplot.setDataset(i, null);
                }
                this.setDataset(null, false);
                setChartType(TYPE_TICK);
                parent.ChangeChartType("I1001");
            }
        } else if ("PRINTE_CHART".equals(e.getActionCommand())) {
            PrintUtilities.printComponent(this.parent.getFrame());
            ((AbstractButton) e.getSource()).setSelected(false);
        } else if ("TVB_MODEL".equals(e.getActionCommand())) {
            this.clearCompareChart();
            this.changeToTVBModel(true);
        } else if ("EXPOERT_CHART_TO_PICTURE".equals(e.getActionCommand())) {
            ETChartUtil.exportChartFile(this.parent.getFrame().getContentPane());
            ((AbstractButton) e.getSource()).setSelected(false);
        } else if ("IQ_COMPARE_MODEL".equals(e.getActionCommand())) {
        	//cmparechartController marked by Rocky
        	this.setTitleFont();
        	
            this.compareChartController.changChartModel(bodyPane, this.chartInfoPane, tableLayout,
                                                        this.compateChartButton);
            
            if (this.compareChartController.isThisModel(ChartModel.COMPARE)) {
                domainAxisDate.setLeftAdjust(10);
            } else {
                domainAxisDate.setLeftAdjust(0);
            }
            this.parent.setFocus();
        }

    }

    public ChartPanel getChartPanel() {
        return chartPanel;
    }

    private boolean isSelectedRecordFixed = false;
    ETChartVisibleRangeModel visibleRangeModel = new ETChartVisibleRangeModel(11, 144, 4);

    private PopupTiSelectionPane technicalAnalyserSelectPane = new PopupTiSelectionPane();
    List<Integer> backupMainTiNoList = new ArrayList<Integer>();
    List<Integer> mainTiList = new ArrayList<Integer>();
    List<Integer> addedTiList = new ArrayList<Integer>();

    private JPopupMenu technicalAnalyserSelectPopupMenu;
    PopupTiSelectionPane.LabelClickListener tiOkClickListener = new PopupTiSelectionPane.LabelClickListener() {

        public void labelClicked() {
            processTiSelectedSuccess();
        }

    };

    private void processTiSelectedSuccess() {
        List<Integer> mainTiList = technicalAnalyserSelectPane.getSelectedMainTIs();
        List<Integer> addedTiList = technicalAnalyserSelectPane.getSelectedAddedTIs();

        List<Integer> correctOrderMainTiList = new ArrayList<Integer>(this.mainTiList);
        for (int i = 0; i < correctOrderMainTiList.size(); i++) {
            if (!mainTiList.contains(correctOrderMainTiList.get(i))) {
                correctOrderMainTiList.remove(i);
                i--;
            }
        }
        for (int i = 0; i < mainTiList.size(); i++) {
            if (!correctOrderMainTiList.contains(mainTiList.get(i))) {
                correctOrderMainTiList.add(mainTiList.get(i));
            }
        }
        List<Integer> correctOrderAddedTiList = new ArrayList<Integer>(this.addedTiList);
        for (int i = 0; i < correctOrderAddedTiList.size(); i++) {
            if (!addedTiList.contains(correctOrderAddedTiList.get(i))) {
                correctOrderAddedTiList.remove(i);
                i--;
            }
        }
        for (int i = 0; i < addedTiList.size(); i++) {
            if (!correctOrderAddedTiList.contains(addedTiList.get(i))) {
                correctOrderAddedTiList.add(addedTiList.get(i));
            }
        }
        if (this.chartPanelConfig != null) {
            this.chartPanelConfig.setAddTI1(0);
            this.chartPanelConfig.setAddTI2(0);
            this.chartPanelConfig.setAddTI3(0);
            this.chartPanelConfig.setAddTI4(0);
            this.chartPanelConfig.setMainTI1(0);
            this.chartPanelConfig.setMainTI2(0);
            this.chartPanelConfig.setMainTI3(0);
            for (int i = 0; i < correctOrderMainTiList.size(); i++) {
                if (i == 0)
                    this.chartPanelConfig.setMainTI1(correctOrderMainTiList.get(i));
                if (i == 1)
                    this.chartPanelConfig.setMainTI2(correctOrderMainTiList.get(i));
                if (i == 2)
                    this.chartPanelConfig.setMainTI3(correctOrderMainTiList.get(i));
            }
            for (int i = 0; i < correctOrderAddedTiList.size(); i++) {
                if (i == 0)
                    this.chartPanelConfig.setAddTI1(correctOrderAddedTiList.get(i));
                if (i == 1)
                    this.chartPanelConfig.setAddTI2(correctOrderAddedTiList.get(i));
                if (i == 2)
                    this.chartPanelConfig.setAddTI3(correctOrderAddedTiList.get(i));
                if (i == 3)
                    this.chartPanelConfig.setAddTI4(correctOrderAddedTiList.get(i));
            }
        }
        this.parent.syncChartPanelConfig(this, getChartConfig());
        resetChartLayout();
    }

    private void resetChartLayout() {
        if (this.parent != null) {
            ETChartPanel chartPane1 = parent.getChartPane1();
            resetPanelDefaultSize(chartPane1);
            ETChartPanel chartPane2 = parent.getChartPane2();
            resetPanelDefaultSize(chartPane2);
            ETChartPanel chartPane3 = parent.getChartPane3();
            resetPanelDefaultSize(chartPane3);
        }
    }

    private void resetPanelDefaultSize(ETChartPanel chartPane) {
        if (chartPane == null) {
            return;
        }
        try {
            ETCombinedDomainXYPlot basePlot = (ETCombinedDomainXYPlot) chartPane.getChartPanel().getChart().getXYPlot();
            for (int i = 0; i < basePlot.getSubplots().size(); i++) {
                XYPlot item = (XYPlot) basePlot.getSubplots().get(i);
                item.setWeight(1);
            }
            basePlot.configPlotWeight();
        } catch (Exception e) {
            return;
        }
    }

    public void setTiSelected(List<Integer> mainTiList, List<Integer> addedTiList) {
        boolean isChanged = false;

        if (!this.mainTiList.equals(mainTiList)
                && (this.compareChartController == null || this.compareChartController.isThisModel(ChartModel.NORMAL))) {
            isChanged = true;
            this.mainTiList = mainTiList;
        }
        if (!this.addedTiList.equals(addedTiList)) {
            isChanged = true;
            this.addedTiList = addedTiList;
        }
        List<XYPlot> plotList = new ArrayList<XYPlot>(addedTiList.size());
        for (int i = 0; i < this.addedTiList.size(); i++) {
            XYDataset lineDataset1 = null;
            NumberAxis rangeAxis = createTIRangeAxis(this.addedTiList.get(i));
            rangeAxis.setTickLabelFont(this.plotTipFont);
            if (normalTextColor != null) {
                rangeAxis.setTickLabelPaint(normalTextColor);
            }
            XYPlot subplot2 = ETChartUtil.createETLinePlot(lineDataset1, domainAxisDate, rangeAxis);
            if (dataModel4ChartConfig != null) {
                subplot2.setBackgroundPaint(dataModel4ChartConfig.getCurrentColorConfig().getChartBGColor());
            }
            subplot2.setRangeAxisLocation(AxisLocation.BOTTOM_OR_RIGHT);

            subplot2.setDomainGridlinesVisible(this.combinedPlot.isDomainGridlinesVisible());
            subplot2.setRangeGridlinesVisible(this.combinedPlot.isRangeGridlinesVisible());
            subplot2.setDomainGridlinePaint(gridLineColor);
            subplot2.setRangeGridlinePaint(gridLineColor);
            plotList.add(subplot2);
        }
        if (isChanged) {
            XYPlot mainplot = (XYPlot) this.combinedPlot.getSubplots().get(0);
            for (int i = 1; i < mainplot.getDatasetCount(); i++) {
                mainplot.setDataset(i, null);
            }
            this.combinedPlot.replacePlot(plotList, 1, 4);
            this.parent.AddTiSelect(this, this.mainTiList, this.addedTiList);
        }
    }

    public NumberAxis createTIRangeAxis(int tiID) {
        switch (tiID) {
        case PopupTiSelectionPane.AddedTI_VOL: {
            NumberAxis axis = new NumberAxis() {
                public void configure() {
                    super.configure();
                    setRange(new Range(0, getUpperBound()), false, false);
                }
            };
            return axis;
        }
        case PopupTiSelectionPane.AddedTI_RSI:
        case PopupTiSelectionPane.AddedTI_STC2:
        case PopupTiSelectionPane.AddedTI_STC: {
            FixedLabelNumberAxis axis = new FixedLabelNumberAxis() {
                protected void autoAdjustRange() {
                    super.autoAdjustRange();
                    Range range = getRange();
                    double lower = range.getLowerBound();
                    double upper = range.getUpperBound();
                    setRange(new Range(Math.min(0, lower), Math.max(upper, 100)), false, false);
                }
            };
            axis.setLabelValueList(new ArrayList<Double>() {
                {
                    add(0d);
                    add(20d);
                    add(50d);
                    add(80d);
                    add(100d);
                }
            });
            return axis;
        }
        case PopupTiSelectionPane.AddedTI_MTM: {
            NumberAxis axis = new NumberAxis() {
                public List refreshTicks(Graphics2D g2, AxisState state, Rectangle2D dataArea, RectangleEdge edge) {
                    List result = super.refreshTicks(g2, state, dataArea, edge);
                    Tick tick = new NumberTick(100, "100", TextAnchor.CENTER_LEFT, TextAnchor.CENTER_LEFT, 0);
                    result.add(tick);
                    return result;
                }
            };
            return axis;
        }
        case PopupTiSelectionPane.AddedTI_William: {
            NumberAxis axis = new NumberAxis();
            axis.setAutoRange(false);
            axis.setRange(-110, 30);
            axis.setTickUnit(new NumberTickUnit(50));
            return axis;
        }
        case PopupTiSelectionPane.AddedTI_PB: {
            NumberAxis axis = new NumberAxis();
            axis.setTickUnit(new NumberTickUnit(50));
            return axis;
        }
        case PopupTiSelectionPane.AddedTI_MACD: {
            NumberAxis rangeAxis = new NumberAxis() {
                public void configure() {
                    super.configure();
                    double lower = getLowerBound();
                    double upper = getUpperBound();
                    double newUpper = Math.max(Math.abs(lower), Math.abs(upper));
                    setRange(new Range(-newUpper, newUpper), false, false);
                }
            };
            rangeAxis.setUpperMargin(0.35);
            return rangeAxis;
        }
        case PopupTiSelectionPane.AddedTI_ROC: {
            FixableUnitNumberAxis rangeAxis = new FixableUnitNumberAxis() {
                public void configure() {
                    super.configure();
                    double upper = getUpperBound();
                    if (upper > 0) {
                        setRange(new Range(Math.min(0, getLowerBound()), getUpperBound()), false, false);
                    } else {
                        setRange(new Range(getLowerBound(), 0), false, false);
                    }
                }
            };
            rangeAxis.setFixedUnitCount(2);
            return rangeAxis;
        }
        }
        FixableUnitNumberAxis rangeAxis = new FixableUnitNumberAxis();
        rangeAxis.setFixedUnitCount(2);
        return rangeAxis;
    }

    CandlestickRenderer cmbMainCandleRenderer = ETChartUtil.createCandlestickRenderer();
    XYItemRenderer cmbMainHighLowRenderer = ETChartUtil.createHighLowRenderer();
    XYItemRenderer cmbMainLineRenderer = new StandardXYItemRenderer();
    XYItemRenderer cmbMainAreaRenderer = ETChartUtil.createXYAreaRenderer(true, true);

    public void displayCandlestickChart() {
        this.chartRendererType = CANDLESTICK_RENDERER;
        this.combinedPlot.getMainPlot().setRenderer(cmbMainCandleRenderer);
        styleBtnGroup.getElements().nextElement().setSelected(true);
        if (this.chartPanelConfig != null && this.chartPanelConfig.getChartStyle() != 2) {
            this.chartPanelConfig.setChartStyle(2);
            this.parent.syncChartPanelConfig(this, chartPanelConfig);// use this method must note to avoid recycle
        }
    }

    public void displayHighLowChart() {
        this.chartRendererType = HIGH_LOW_RENDERER;
        this.combinedPlot.getMainPlot().setRenderer(cmbMainHighLowRenderer);
        Enumeration<AbstractButton> buttonEnum = styleBtnGroup.getElements();
        buttonEnum.nextElement();
        buttonEnum.nextElement().setSelected(true);
        if (this.chartPanelConfig != null && this.chartPanelConfig.getChartStyle() != 1) {
            this.chartPanelConfig.setChartStyle(1);
            this.parent.syncChartPanelConfig(this, chartPanelConfig);// use this method must note to avoid recycle
        }
    }

    public void displayLineChart() {
        this.chartRendererType = LINE_RENDERER;
        this.combinedPlot.getMainPlot().setRenderer(cmbMainLineRenderer);
        Enumeration<AbstractButton> buttonEnum = styleBtnGroup.getElements();
        buttonEnum.nextElement();
        buttonEnum.nextElement();
        buttonEnum.nextElement().setSelected(true);
        if (this.chartPanelConfig != null && this.chartPanelConfig.getChartStyle() != 3) {
            this.chartPanelConfig.setChartStyle(3);
            this.parent.syncChartPanelConfig(this, chartPanelConfig);// use this method must note to avoid recycle
        }
    }

    public void displayAreaChart() {
        this.chartRendererType = AREA_RENDERER;
        this.combinedPlot.getMainPlot().setRenderer(cmbMainAreaRenderer);
        Enumeration<AbstractButton> buttonEnum = styleBtnGroup.getElements();
        buttonEnum.nextElement();
        buttonEnum.nextElement();
        buttonEnum.nextElement();
        buttonEnum.nextElement().setSelected(true);
        if (this.chartPanelConfig != null && this.chartPanelConfig.getChartStyle() != 0) {
            this.chartPanelConfig.setChartStyle(0);
            this.parent.syncChartPanelConfig(this, chartPanelConfig);// use this method must note to avoid recycle
        }
    }

    private static AbstractXYAnnotation findAnnotationByEntity(XYPlot plot, XYAnnotationEntity entity) {
        AbstractXYAnnotation annotation = null;
        Iterator annotations = plot.getAnnotations().iterator();
        while (annotations.hasNext()) {
            annotation = (AbstractXYAnnotation) annotations.next();
            if (ObjectUtilities.equal(entity.getToolTipText(), annotation.getToolTipText())
                    && ObjectUtilities.equal(entity.getURLText(), annotation.getURL())) {
                return annotation;
            }
        }
        return null;
    }

    private static double[] calDefaultParallelOffset(double x1, double y1, double x2, double y2, double paralleGap) {
        double[] result = new double[2];
        double xlength = x2 - x1;
        double ylength = y2 - y1;
        double lineLength = Math.sqrt(xlength * xlength + ylength * ylength);
        double sinValue = ylength / lineLength;
        double cosValue = xlength / lineLength;
        result[0] = -paralleGap * sinValue;
        result[1] = paralleGap * cosValue;
        return result;
    }

    private static GeneralPath createArrow(double x1, double y1, double x2, double y2) {
        double L = 4;
        double H = 10;
        double awrad = Math.atan(L / H);
        double arraow_len = Math.sqrt(L * L + H * H);
        double[] arrXY_1 = rotateVec((float) (x2 - x1), (float) (y2 - y1), awrad, true, arraow_len);
        double[] arrXY_2 = rotateVec((float) (x2 - x1), (float) (y2 - y1), -awrad, true, arraow_len);

        float arrowLeftX = (float) (x2 - arrXY_1[0]);
        float arrowLeftY = (float) (y2 - arrXY_1[1]);
        float arrowRightX = (float) (x2 - arrXY_2[0]);
        float arrowRightY = (float) (y2 - arrXY_2[1]);

        GeneralPath arrow = new GeneralPath();
        arrow.moveTo((float) x2, (float) y2);
        arrow.lineTo((float) arrowLeftX, (float) arrowLeftY);
        arrow.lineTo((float) arrowRightX, (float) arrowRightY);
        arrow.moveTo((float) x2, (float) y2);
        arrow.closePath();
        return arrow;
    }

    /**
     * used to calculate the arrow point
     * 
     * @param f
     * @param g
     * @param ang
     * @param isChgLen
     * @param newLen
     * @return
     */
    private static double[] rotateVec(float f, float g, double ang, boolean isChgLen, double newLen) {
        // 矢量旋转函数，参数含义分别是x分量、y分量、旋转角、是否改变长度、新长度
        double mathstr[] = new double[2];
        double vx = f * Math.cos(ang) - g * Math.sin(ang);
        double vy = f * Math.sin(ang) + g * Math.cos(ang);
        if (isChgLen) {
            double d = Math.sqrt(vx * vx + vy * vy);
            vx = vx / d * newLen;
            vy = vy / d * newLen;
            mathstr[0] = vx;
            mathstr[1] = vy;
        }
        return mathstr;
    }

    private synchronized void setRangeProperties(List<Date> existedTimeList) {
    	
        int visibleCount = this.visibleRangeModel.getVisibleCount();
        if (isChartMode(COMPARISON_MODE)) {
            int DisSize = visibleCount / 10;
            if (DisSize <= 0)
                DisSize = 1;
            DateTickUnit dateTickUnit = null;
            if (this.isChartType(TYPE_TICK)) {
                dateTickUnit = new DateTickUnit(DateTickUnitType.MINUTE, 1);
            } else {
                IncludedTimeLine timeline = (IncludedTimeLine) this.domainAxisDate.getTimeline();
                if (this.isChartType(TYPE_DAILY) || this.isChartType(TYPE_WEEKLY) || this.isChartType(TYPE_MONTHLY)) {
                    dateTickUnit = timeline.createDateTickUnit(DateTickUnitType.DAY, DisSize);
                } else if (this.isChartType(TYPE_1_MIN) || this.isChartType(TYPE_5_MIN)
                        || this.isChartType(TYPE_15_MIN) || this.isChartType(TYPE_30_MIN)
                        || this.isChartType(TYPE_60_MIN)) {
                    dateTickUnit = timeline.createDateTickUnit(DateTickUnitType.MINUTE, DisSize);
                } else {
                    dateTickUnit = timeline.createDateTickUnit(DateTickUnitType.DAY, DisSize);
                }
            }
            this.domainAxisDate.setTickUnit(dateTickUnit);
            return;
        }
        int i = 0;
        ETXYPlot mainplot = (ETXYPlot) this.combinedPlot.getSubplots().get(0);
        List<Marker> tempSet = new Vector<Marker>(MarkerSet);
        mainplot.removeDomainMarkers(tempSet);
        MarkerSet.clear();

        if (existedTimeList == null || visibleCount < this.visibleRangeModel.getMinimumVisibleCount()) {
            this.chartPanel.getChart().setNotify(true);
            return;
        }
        int prefCount = 10;
        int DisSize = visibleCount / prefCount;
        if (DisSize <= 0) {
            DisSize = 1;
        } else if (DisSize == 1) {
            if (isViewType(IQChartScreen.VIEW_TYPE_HALF_VERTICAL) || isViewType(IQChartScreen.VIEW_TYPE_QUARTER)) {
                if (visibleCount / 2 > 5) {
                    DisSize = 2;
                }
            }
        }
        DateTickUnit dateTickUnit = null;
        if (this.isChartType(TYPE_TICK)) {
            dateTickUnit = new DateTickUnit(DateTickUnitType.MINUTE, 1);
        } else {
            IncludedTimeLine timeline = (IncludedTimeLine) this.domainAxisDate.getTimeline();
            if (this.isChartType(TYPE_DAILY) || this.isChartType(TYPE_WEEKLY) || this.isChartType(TYPE_MONTHLY)) {
                dateTickUnit = timeline.createDateTickUnit(DateTickUnitType.DAY, DisSize);
            } else if (this.isChartType(TYPE_1_MIN) || this.isChartType(TYPE_5_MIN) || this.isChartType(TYPE_15_MIN)
                    || this.isChartType(TYPE_30_MIN) || this.isChartType(TYPE_60_MIN)) {
                dateTickUnit = timeline.createDateTickUnit(DateTickUnitType.MINUTE, DisSize);
            } else {
                dateTickUnit = timeline.createDateTickUnit(DateTickUnitType.DAY, DisSize);
            }
        }
        this.domainAxisDate.setTickUnit(dateTickUnit);
        if (this.isChartType(TYPE_TICK)) {// prostick chart not need add Y axis
            return;
        }
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeZone(IQClient.timeZone_GMT8);
        long oldDate = 0;
        int oldYear = 0;
        int totalCount = existedTimeList.size();
        if (totalCount <= 0) {
            return;
        }
        int nGap = 0;
        if (visibleCount >= 1000)
            nGap = 4;// 3 month * 22 day = 66　data
        else if (visibleCount >= 500)
            nGap = 3;// 2 month * 22 day = 44　data
        else if (visibleCount > 240)
            nGap = 2;// 1 month * 22 day = 22　data
        else
            nGap = 1;

        if (this.isChartType(TYPE_WEEKLY)) {
            if (visibleCount >= 1000)
                nGap = 32;// 16month * 4 wk = 64 data
            else if (visibleCount >= 500)
                nGap = 24;// 12 month * 4 wk = 48　data
            else if (visibleCount > 240)
                nGap = 12;// 6 month * 4 wk = 24　data
            else
                // (visibleCount > 120)
                nGap = 6;// 3 month * 4 wk = 24　data
        } else if (this.isChartType(TYPE_5_MIN)) {
            nGap = 0;
        }


        int nCirl = 0;
        int drawEndPointX = 0;
        for (i = 0; i < totalCount; i++) {
            if (isNeedUpdate) {
                return;
            }
            calendar.setTime(existedTimeList.get(i));
            long nDate = 0;
            if (this.isChartType(TYPE_DAILY)) {
                nDate = calendar.get(Calendar.YEAR) * 100 + calendar.get(Calendar.MONTH) + 1;
            } else if (this.isChartType(TYPE_WEEKLY)) {
                nDate = calendar.get(Calendar.YEAR) * 100 + calendar.get(Calendar.MONTH) + 1;
            } else if (this.isChartType(TYPE_MONTHLY)) {
                nDate = calendar.get(Calendar.YEAR);
            } else if (this.isChartType(TYPE_1_MIN)) {
                nDate = (calendar.get(Calendar.MONTH) + 1) * 10000 + calendar.get(Calendar.DAY_OF_MONTH) * 100
                        + calendar.get(Calendar.HOUR_OF_DAY);
            } else if (this.isChartType(TYPE_5_MIN) || this.isChartType(TYPE_15_MIN)) {
                nDate = (calendar.get(Calendar.MONTH) + 1) * 100 + calendar.get(Calendar.DAY_OF_MONTH);
            } else if (this.isChartType(TYPE_30_MIN)) {
                nDate = calendar.get(Calendar.YEAR) * 10000 + (calendar.get(Calendar.MONTH) + 1) * 100
                        + calendar.get(Calendar.WEEK_OF_MONTH);
            } else if (this.isChartType(TYPE_60_MIN)) {
                if (nGap == 0)
                    nGap = 1;
                nDate = calendar.get(Calendar.YEAR) * 10000 + (calendar.get(Calendar.MONTH) + 1) * 100
                        + calendar.get(Calendar.WEEK_OF_MONTH);
            } else {
                nDate = calendar.get(Calendar.YEAR) * 100 + calendar.get(Calendar.MONTH) + 1;
            }
            int nYear = calendar.get(Calendar.YEAR);
            if (nDate != oldDate && nCirl >= nGap) {
                double millis = 0;
                if (this.isChartType(TYPE_DAILY) || this.isChartType(TYPE_WEEKLY) || this.isChartType(TYPE_MONTHLY)) {
                    RegularTimePeriod start = ETChartUtil.convertDateToTimePeriod(existedTimeList.get(i));
                    millis = start.getFirstMillisecond();
                } else if (this.isChartType(TYPE_1_MIN) || this.isChartType(TYPE_5_MIN)
                        || this.isChartType(TYPE_15_MIN) || this.isChartType(TYPE_30_MIN)
                        || this.isChartType(TYPE_60_MIN)) {
                    millis = existedTimeList.get(i).getTime();
                } else {
                    RegularTimePeriod start = ETChartUtil.convertDateToTimePeriod(existedTimeList.get(i));
                    millis = start.getFirstMillisecond();
                }
                ValueMarker originalEnd = new ValueMarker(millis);
                originalEnd.setPaint(this.dataModel4ChartConfig.getCurrentColorConfig().getGridlineLevel2Color());
                originalEnd.setLabelPaint(this.dataModel4ChartConfig.getCurrentColorConfig().getGridlineLevel2TextColor());
                if (this.isChartType(TYPE_DAILY) || this.isChartType(TYPE_WEEKLY)) {
                    if (this.isTVBModel) {
                        int month = calendar.get(Calendar.MONTH) + 1;
                        originalEnd.setLabel(Util.getEnglisMouth(month) + " " + calendar.get(Calendar.YEAR));
                    } else {
                        int month = calendar.get(Calendar.MONTH) + 1;
                        if (nYear != oldYear) {
                            originalEnd.setLabel(dateNumberFormat.format(month) + "/" + calendar.get(Calendar.YEAR));
                            oldYear = nYear;
                        } else
                            originalEnd.setLabel("" + dateNumberFormat.format(month));
                    }
                } else if (this.isChartType(TYPE_MONTHLY)) {
                    originalEnd.setLabel(calendar.get(Calendar.YEAR) + "");
                } else if (this.isChartType(TYPE_1_MIN)) {
                    int month = calendar.get(Calendar.MONTH) + 1;
                    originalEnd.setLabel(dateNumberFormat.format(calendar.get(Calendar.DAY_OF_MONTH)) + "/"
                            + dateNumberFormat.format(month));
                } else if (this.isChartType(TYPE_5_MIN) || this.isChartType(TYPE_15_MIN)) {
                    int month = calendar.get(Calendar.MONTH) + 1;
                    originalEnd.setLabel(dateNumberFormat.format(calendar.get(Calendar.DAY_OF_MONTH)) + "/"
                            + dateNumberFormat.format(month));
                } else if (this.isChartType(TYPE_30_MIN) || this.isChartType(TYPE_60_MIN)) {
                    int month = calendar.get(Calendar.MONTH) + 1;
                    originalEnd.setLabel(dateNumberFormat.format(calendar.get(Calendar.DAY_OF_MONTH)) + "/"
                            + dateNumberFormat.format(month));
                } else {
                    int month = calendar.get(Calendar.MONTH) + 1;
                    originalEnd.setLabel(dateNumberFormat.format(month) + "/" + calendar.get(Calendar.YEAR));
                }
                
                if (this.isTVBModel) {
                    Font oldFont = ResManager.getFont("TVBChartYearFont");
                    originalEnd.setLabelFont(new Font(oldFont.getFamily(), oldFont.getStyle(),
                            (int) (oldFont.getSize() * TableLayout.ratio)));
                } else {
                	 originalEnd.setLabelFont(this.plotTipFont); //Added by Rocky
                }
                
                originalEnd.setLabelAnchor(RectangleAnchor.TOP);
                originalEnd.setLabelTextAnchor(TextAnchor.TOP_CENTER);
                if (this.isTVBModel) {
                    if (checkTextOverflow(drawEndPointX, originalEnd)) {
                        FontMetrics fontMetrice = chartPanel.getGraphics().getFontMetrics(originalEnd.getLabelFont());
                        drawEndPointX = (int) getValueX(originalEnd.getValue())
                                + fontMetrice.stringWidth(originalEnd.getLabel());
                        MarkerSet.add(originalEnd);
                        mainplot.addDomainMarker(originalEnd, Layer.BACKGROUND);
                    }
                } else {
                    MarkerSet.add(originalEnd);
                    mainplot.addDomainMarker(originalEnd, Layer.BACKGROUND);
                }
                
                oldDate = nDate;
                nCirl = 0;
            } else if (nDate != oldDate) {
                oldDate = nDate;
                nCirl++;
            }
        }
        
        
    }

    private boolean checkTextOverflow(int drawStartPointX, ValueMarker originalEnd) {
        int currX = (int) getValueX(originalEnd.getValue());
        if (currX > drawStartPointX + 20) {
            return true;
        }
        return false;
    }

    private double getValueX(double value) {
        RectangleEdge domainAxisEdge = this.combinedPlot.getDomainAxisEdge();
        PlotRenderingInfo plotRenderingInfo = this.chartPanel.getChartRenderingInfo().getPlotInfo();
        Rectangle2D dataArea = plotRenderingInfo.getSubplotInfo(0).getDataArea();
        double v = this.combinedPlot.getDomainAxis().valueToJava2D(value, dataArea, domainAxisEdge);
        return v;
    }

    private void fireVisibleRangeChanged(List<Date> existedTimeList) {
        // if dataset is empty, should display empty
        if (existedTimeList == null || existedTimeList.size() < 1) {
            domainAxisDate.setRange(1, 2);
            return;
        }

        this.chartPanel.getChart().setNotify(false);
        // config domain axis range
        setRangeProperties(existedTimeList);
        {
            int visibleStart = this.visibleRangeModel.getVisibleStart();
            int visibleEnd = this.visibleRangeModel.getVisibleEnd();
            int realtotalEnd = existedTimeList.size() - 1;

            SegmentedTimeline timeline = (SegmentedTimeline) this.domainAxisDate.getTimeline();
            long unitValueLength = timeline.getSegmentSize();
            if (this.isChartType(TYPE_TICK)) {
                unitValueLength *= 5000;
            }

            int endDummyCount = 0;
            Date visibleStartValue = existedTimeList.get(visibleStart);
            Date visibleEndValue = null;
            if (visibleEnd <= realtotalEnd) {
                visibleEndValue = existedTimeList.get(visibleEnd);
            } else {
                visibleEndValue = existedTimeList.get(realtotalEnd);
                endDummyCount = visibleEnd - realtotalEnd;
            }

            long startValue = (long) this.domainAxisDate.getRange().getLowerBound();
            long endValue = (long) this.domainAxisDate.getRange().getUpperBound();
            if (this.isChartType(TYPE_DAILY) || this.isChartType(TYPE_WEEKLY) || this.isChartType(TYPE_MONTHLY)) {
                long start = ETChartUtil.convertDateToTimePeriod(visibleStartValue).getStart().getTime();
                long end = ETChartUtil.convertDateToTimePeriod(visibleEndValue).getEnd().getTime();
                startValue = timeline.toMillisecond(timeline.toTimelineValue(start) - (long) (0.5 * unitValueLength));
                endValue = timeline.toMillisecond(timeline.toTimelineValue(end)
                        + (long) ((endDummyCount - 0.2) * unitValueLength));
            } else if (this.isChartType(TYPE_1_MIN) || this.isChartType(TYPE_5_MIN) || this.isChartType(TYPE_15_MIN)
                    || this.isChartType(TYPE_30_MIN) || this.isChartType(TYPE_60_MIN)) {
                RegularTimePeriod startCovert = ETChartUtil.convertDateToDayTime(visibleStartValue);
                RegularTimePeriod endCovert = ETChartUtil.convertDateToDayTime(visibleEndValue);
                if (startCovert == null || endCovert == null) {
                    this.chartPanel.getChart().setNotify(true);
                    return;
                }
                long start = startCovert.getStart().getTime();
                long end = endCovert.getEnd().getTime();
                startValue = timeline.toMillisecond(timeline.toTimelineValue(start) - (long) (0.5 * unitValueLength));
                endValue = timeline.toMillisecond(timeline.toTimelineValue(end)
                        + (long) ((endDummyCount - 0.2) * unitValueLength));
            } else if (this.isChartType(TYPE_TICK)) {
                long start = visibleStartValue.getTime();
                long end = visibleEndValue.getTime();
                startValue = timeline.toMillisecond(timeline.toTimelineValue(start) - (long) (0.5 * unitValueLength));
                endValue = timeline.toMillisecond(timeline.toTimelineValue(end)
                        + (long) ((endDummyCount - 0.2) * unitValueLength));
            } else {
                long start = ETChartUtil.convertDateToTimePeriod(visibleStartValue).getStart().getTime();
                long end = ETChartUtil.convertDateToTimePeriod(visibleEndValue).getEnd().getTime();
                startValue = timeline.toMillisecond(timeline.toTimelineValue(start) - (long) (0.5 * unitValueLength));
                endValue = timeline.toMillisecond(timeline.toTimelineValue(end)
                        + (long) ((endDummyCount - 0.2) * unitValueLength));
            }
            domainAxisDate.setRange(startValue, endValue);
            if (this.compareChartController != null && this.compareChartController.isThisModel(ChartModel.COMPARE)) {
                for (int i = 0; i < this.combinedPlot.getMainPlot().getRangeAxisCount(); i++) {
                    if (combinedPlot.getMainPlot().getRangeAxis(i) != null) {
                        combinedPlot.getMainPlot().getRangeAxis(i).configure();
                    }
                }
            } else if (isChartMode(COMPARISON_MODE)) {
                for (int i = 0; i < comparisonPlot.getRangeAxisCount(); i++) {
                    if (comparisonPlot.getRangeAxis(i) != null) {
                        comparisonPlot.getRangeAxis(i).configure();
                    }
                }
            } else {
                if (combinedPlot.getMainPlot().getRangeAxis(20) != null) {
                    combinedPlot.getMainPlot().getRangeAxis(20).configure();
                }
            }
        }
        this.chartPanel.getChart().setNotify(true);
    }

    private JScrollBar scrollBar;

    private void initScrollBar() {
        this.scrollBar = new JScrollBar();
        this.scrollBar.setModel(this.visibleRangeModel.getScrollBarModel());
        this.scrollBar.setOrientation(JScrollBar.HORIZONTAL);
        this.scrollBar.setUnitIncrement(MOVE_STEP_COUNT);
        this.scrollBar.addAdjustmentListener(new AdjustmentListener() {
            public void adjustmentValueChanged(AdjustmentEvent e) {
                if (!visibleRangeModel.isSetByProgram()) {
                    visibleRangeModel.scrolledScrollBar();
                }
            }
        });
    }

    public JScrollBar getScrollBar() {
        return scrollBar;
    }

    public void createDataset4OHLCFromScreen(ChartMainMap chartMainMap, String realTime) {

        if (realTime == null || realTime.length() == 0) {
            return;
        }

        this.realyTime = realTime;

        if (chartMainMap == null || chartMainMap.size() <= 0)
            return;
        Map<String, ChartMainStruct> itemsTimeValueMap = chartMainMap.getMap();
        if (itemsTimeValueMap == null || itemsTimeValueMap.keySet().size() == 0)
            return;
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeZone(IQClient.timeZone_GMT8);
        SimpleDateFormat sdf;
        if (this.isChartType(TYPE_DAILY) || this.isChartType(TYPE_WEEKLY) || this.isChartType(TYPE_MONTHLY))
            sdf = getDateFormat("yyyyMMdd");
        else if (this.isChartType(TYPE_1_MIN) || this.isChartType(TYPE_5_MIN) || this.isChartType(TYPE_15_MIN)
                || this.isChartType(TYPE_30_MIN) || this.isChartType(TYPE_60_MIN))
            sdf = getDateFormat("yyyyMMddHHmm");
        else if (this.isChartType(TYPE_TICK))
            sdf = getDateFormat("yyyyMMddHHmm");
        else
            sdf = getDateFormat("yyyyMMdd");


        maxValue = 0.0;
        if (dataset != null && !parent.isViewType(IQChartScreen.VIEW_TYPE_QUARTER)) {
            boolean bupdate = false;
            int totalItemCount = dataset.getItemCount(0);
            List<String> timeStrList = new Vector<String>(itemsTimeValueMap.keySet());
            if (totalItemCount == chartMainMap.size())// just update last record
            {
                if (totalItemCount > 1) {
                    ChartMainStruct itemValue = itemsTimeValueMap.get(timeStrList.get(totalItemCount - 2));
                    if (itemValue == null || itemValue.getHigh() == null || itemValue.getOpen() == null
                            || itemValue.getLow() == null)
                        return;
                    if (itemValue.getOpen() == 0.0 || itemValue.getHigh() == 0.0 || itemValue.getLow() == 0.0
                            || itemValue.getClose() == 0.0)
                        return;

                    bupdate = true;
                    Date dateLast = null;
                    Date oldDate = null;
                    oldDate = ((DefaultHighLowDataset) dataset).getXDate(0, totalItemCount - 2);

                    if (this.isChartType(TYPE_TICK)) {
                        dateLast = new Date(Long.parseLong(timeStrList.get(totalItemCount - 2)));
                        ((DefaultHighLowDataset) dataset).update(0, totalItemCount - 2, dateLast, itemValue.getClose(),
                                                                 itemValue.getClose(), itemValue.getClose(), itemValue
                                                                         .getClose(), itemValue.getVolume());
                    } else {
                        try {
                            calendar.setTime(sdf.parse(timeStrList.get(totalItemCount - 2)));
                        } catch (Exception e) {
                            return;
                        }

                        if (this.isChartType(TYPE_DAILY) || this.isChartType(TYPE_WEEKLY)
                                || this.isChartType(TYPE_MONTHLY)) {
                            dateLast = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar
                                    .get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH));
                        } else if (this.isChartType(TYPE_1_MIN) || this.isChartType(TYPE_5_MIN)
                                || this.isChartType(TYPE_15_MIN) || this.isChartType(TYPE_30_MIN)
                                || this.isChartType(TYPE_60_MIN)) {
                            dateLast = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar
                                    .get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH), calendar
                                    .get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE));

                        } else {
                            dateLast = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar
                                    .get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH));
                        }
                        ((DefaultHighLowDataset) dataset).update(0, totalItemCount - 2, dateLast, itemValue.getHigh(),
                                                                 itemValue.getLow(), itemValue.getClose(), itemValue
                                                                         .getOpen(), itemValue.getVolume());
                    }
                    if (oldDate != dateLast)
                        bupdate = false;
                    if (itemValue.getClose() > maxValue) {
                        maxValue = itemValue.getClose();
                    }
                    this.setDataset(dataset, bupdate);
                }

                ChartMainStruct itemValue = itemsTimeValueMap.get(timeStrList.get(totalItemCount - 1));
                if (itemValue == null || itemValue.getHigh() == null || itemValue.getOpen() == null
                        || itemValue.getLow() == null)
                    return;
                if (itemValue.getOpen() == 0.0 || itemValue.getHigh() == 0.0 || itemValue.getLow() == 0.0
                        || itemValue.getClose() == 0.0)
                    return;

                bupdate = true;
                Date dateLast = null;
                Date oldDate = null;
                oldDate = ((DefaultHighLowDataset) dataset).getXDate(0, totalItemCount - 1);

                if (this.isChartType(TYPE_TICK)) {
                    dateLast = new Date(Long.parseLong(timeStrList.get(totalItemCount - 1)));
                    ((DefaultHighLowDataset) dataset).update(0, totalItemCount - 1, dateLast, itemValue.getClose(),
                                                             itemValue.getClose(), itemValue.getClose(), itemValue
                                                                     .getClose(), itemValue.getVolume());
                } else {
                    try {
                        calendar.setTime(sdf.parse(timeStrList.get(totalItemCount - 1)));
                    } catch (Exception e) {
                        return;
                    }

                    if (this.isChartType(TYPE_DAILY) || this.isChartType(TYPE_WEEKLY) || this.isChartType(TYPE_MONTHLY)) {
                        dateLast = DateUtilities.createDate(calendar.get(Calendar.YEAR),
                                                            calendar.get(Calendar.MONTH) + 1, calendar
                                                                    .get(Calendar.DAY_OF_MONTH));
                    } else if (this.isChartType(TYPE_1_MIN) || this.isChartType(TYPE_5_MIN)
                            || this.isChartType(TYPE_15_MIN) || this.isChartType(TYPE_30_MIN)
                            || this.isChartType(TYPE_60_MIN)) {
                        dateLast = DateUtilities.createDate(calendar.get(Calendar.YEAR),
                                                            calendar.get(Calendar.MONTH) + 1, calendar
                                                                    .get(Calendar.DAY_OF_MONTH), calendar
                                                                    .get(Calendar.HOUR_OF_DAY), calendar
                                                                    .get(Calendar.MINUTE));

                    } else {
                        dateLast = DateUtilities.createDate(calendar.get(Calendar.YEAR),
                                                            calendar.get(Calendar.MONTH) + 1, calendar
                                                                    .get(Calendar.DAY_OF_MONTH));
                    }
                    ((DefaultHighLowDataset) dataset).update(0, totalItemCount - 1, dateLast, itemValue.getHigh(),
                                                             itemValue.getLow(), itemValue.getClose(), itemValue
                                                                     .getOpen(), itemValue.getVolume());
                }
                if (oldDate != dateLast)
                    bupdate = false;
                if (itemValue.getClose() > maxValue) {
                    maxValue = itemValue.getClose();
                }
                this.setDataset(dataset, bupdate);
                return;
            } else if (totalItemCount - chartMainMap.size() == 1) {
                if (totalItemCount > 1) {
                    ChartMainStruct itemValue = itemsTimeValueMap.get(timeStrList.get(totalItemCount - 2));
                    if (itemValue == null || itemValue.getHigh() == null || itemValue.getOpen() == null
                            || itemValue.getLow() == null)
                        return;
                    if (itemValue.getOpen() == 0.0 || itemValue.getHigh() == 0.0 || itemValue.getLow() == 0.0
                            || itemValue.getClose() == 0.0)
                        return;

                    bupdate = true;
                    Date dateLast = null;
                    Date oldDate = null;
                    oldDate = ((DefaultHighLowDataset) dataset).getXDate(0, totalItemCount - 2);

                    if (this.isChartType(TYPE_TICK)) {
                        dateLast = new Date(Long.parseLong(timeStrList.get(totalItemCount - 2)));
                        ((DefaultHighLowDataset) dataset).update(0, totalItemCount - 2, dateLast, itemValue.getClose(),
                                                                 itemValue.getClose(), itemValue.getClose(), itemValue
                                                                         .getClose(), itemValue.getVolume());
                    } else {
                        try {
                            calendar.setTime(sdf.parse(timeStrList.get(totalItemCount - 2)));
                        } catch (Exception e) {
                            return;
                        }

                        if (this.isChartType(TYPE_DAILY) || this.isChartType(TYPE_WEEKLY)
                                || this.isChartType(TYPE_MONTHLY)) {
                            dateLast = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar
                                    .get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH));
                        } else if (this.isChartType(TYPE_1_MIN) || this.isChartType(TYPE_5_MIN)
                                || this.isChartType(TYPE_15_MIN) || this.isChartType(TYPE_30_MIN)
                                || this.isChartType(TYPE_60_MIN)) {
                            dateLast = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar
                                    .get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH), calendar
                                    .get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE));

                        } else {
                            dateLast = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar
                                    .get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH));
                        }
                        ((DefaultHighLowDataset) dataset).update(0, totalItemCount - 2, dateLast, itemValue.getHigh(),
                                                                 itemValue.getLow(), itemValue.getClose(), itemValue
                                                                         .getOpen(), itemValue.getVolume());
                    }
                    if (oldDate != dateLast)
                        bupdate = false;
                    if (itemValue.getClose() > maxValue) {
                        maxValue = itemValue.getClose();
                    }
                    this.setDataset(dataset, bupdate);
                }
                int count = chartMainMap.size() - totalItemCount;
                for (int i = count; i > 0; i--) {
                    String timeStr = timeStrList.get(chartMainMap.size() - i);
                    ChartMainStruct itemValue = itemsTimeValueMap.get(timeStr);
                    if (itemValue == null)
                        continue;
                    if (itemValue.getOpen() == 0.0 || itemValue.getHigh() == 0.0 || itemValue.getLow() == 0.0
                            || itemValue.getClose() == 0.0)
                        continue;

                    Date dateLast;
                    if (this.isChartType(TYPE_TICK)) {
                        dateLast = new Date(Long.parseLong(timeStr));
                        ((DefaultHighLowDataset) dataset).Add(0, dateLast, itemValue.getClose(), itemValue.getClose(),
                                                              itemValue.getClose(), itemValue.getClose(), itemValue
                                                                      .getVolume());
                    } else {
                        try {
                            calendar.setTime(sdf.parse(timeStr));
                        } catch (Exception e) {
                            return;
                        }

                        if (this.isChartType(TYPE_DAILY) || this.isChartType(TYPE_WEEKLY)
                                || this.isChartType(TYPE_MONTHLY)) {
                            dateLast = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar
                                    .get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH));
                            ((DefaultHighLowDataset) dataset).Add(0, dateLast, itemValue.getHigh(), itemValue.getLow(),
                                                                  itemValue.getClose(), itemValue.getOpen(), itemValue
                                                                          .getVolume());
                        } else if (this.isChartType(TYPE_1_MIN) || this.isChartType(TYPE_5_MIN)
                                || this.isChartType(TYPE_15_MIN) || this.isChartType(TYPE_30_MIN)
                                || this.isChartType(TYPE_60_MIN)) {
                            dateLast = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar
                                    .get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH), calendar
                                    .get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE));
                            ((DefaultHighLowDataset) dataset).Add(0, dateLast, itemValue.getHigh(), itemValue.getLow(),
                                                                  itemValue.getClose(), itemValue.getOpen(), itemValue
                                                                          .getVolume());
                        } else {
                            dateLast = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar
                                    .get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH));
                            ((DefaultHighLowDataset) dataset).Add(0, dateLast, itemValue.getHigh(), itemValue.getLow(),
                                                                  itemValue.getClose(), itemValue.getOpen(), itemValue
                                                                          .getVolume());
                        }
                    }

                    if (itemValue.getClose() > maxValue) {
                        maxValue = itemValue.getClose();
                    }
                }
                this.setDataset(dataset, bupdate);
                return;
            }
        }

        String date = "";
        ArrayList<Double> adList = new ArrayList<Double>();
        ArrayList<Double> ad1List = new ArrayList<Double>();
        ArrayList<Double> ad2List = new ArrayList<Double>();
        ArrayList<Double> ad3List = new ArrayList<Double>();
        ArrayList<Double> ad4List = new ArrayList<Double>();
        ArrayList<Date> adateList = new ArrayList<Date>();

        String dateOfQu = "";
        Iterator<String> datesOfQuarter = itemsTimeValueMap.keySet().iterator();

        List<Date> tempDateList = new ArrayList<Date>();
        Date startDate = null;
        Date endDate = null;
        if (parent.isViewType(IQChartScreen.VIEW_TYPE_QUARTER)) {
            for (int i = 0; datesOfQuarter.hasNext(); i++) {
                try {
                    dateOfQu = datesOfQuarter.next();
                    calendar.setTime(sdf.parse(dateOfQu));
                } catch (Exception e) {
                    return;
                }

                Calendar tempcalendar = Calendar.getInstance();
                tempcalendar.setTimeZone(IQClient.timeZone_GMT8);
                tempcalendar.clear();
                if (this.isChartType(TYPE_5_MIN)) {
                    tempcalendar.set(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar
                            .get(Calendar.DAY_OF_MONTH));
                } else
                    tempcalendar.set(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar
                            .get(Calendar.DAY_OF_MONTH));

                if (tempDateList.indexOf(tempcalendar.getTime()) == -1)
                    tempDateList.add(tempcalendar.getTime());
            }
            if (tempDateList.size() <= 0)
                return;
            if (this.isChartType(TYPE_DAILY)) {
                endDate = tempDateList.get(tempDateList.size() - 1);
                Calendar tempcalendar1 = Calendar.getInstance();
                tempcalendar1.setTime(endDate);
                tempcalendar1.add(Calendar.MONTH, -3);

                startDate = tempcalendar1.getTime();
            } else if (this.isChartType(TYPE_5_MIN)) {
                if (tempDateList.size() < 2)
                    startDate = tempDateList.get(tempDateList.size() - 1);
                else
                    startDate = tempDateList.get(tempDateList.size() - 2);
                endDate = tempDateList.get(tempDateList.size() - 1);
            }
            if (startDate == null || endDate == null)
                return;
        }

        Iterator<String> dates = itemsTimeValueMap.keySet().iterator();
        for (int i = 0; dates.hasNext(); i++) {
            ChartMainStruct itemValue = null;

            if (this.isChartType(TYPE_TICK)) {
                try {
                    date = dates.next();
                    itemValue = itemsTimeValueMap.get(date);
                } catch (Exception e) {
                    return;
                }
                if (itemValue == null || itemValue.getHigh() == null || itemValue.getLow() == null
                        || itemValue.getOpen() == null || itemValue.getClose() == null)
                    continue;
                if (itemValue.getOpen() == 0.0 || itemValue.getHigh() == 0.0 || itemValue.getLow() == 0.0
                        || itemValue.getClose() == 0.0)
                    continue;
                adateList.add(new Date(Long.parseLong(date)));
                adList.add(itemValue.getClose());
                ad1List.add(itemValue.getClose());
                ad2List.add(itemValue.getClose());
                ad3List.add(itemValue.getClose());
                ad4List.add(Double.parseDouble(itemValue.getVolume().toString()));
            } else {
                try {
                    date = dates.next();
                    itemValue = itemsTimeValueMap.get(date);
                    calendar.setTime(sdf.parse(date));
                } catch (Exception e) {
                    return;
                }
                if (parent.isViewType(IQChartScreen.VIEW_TYPE_QUARTER)) {
                    Date tempGetDate = calendar.getTime();

                    if (tempGetDate.getTime() <= startDate.getTime()/* || tempGetDate.getTime()>endDate.getTime() */)
                        continue;
                }
                if (itemValue == null || itemValue.getHigh() == null || itemValue.getLow() == null
                        || itemValue.getOpen() == null || itemValue.getClose() == null)
                    continue;
                if (this.codetype != 2 || GroupingController.is_SH_Index(this.currentCode)
                        || GroupingController.is_SZ_Index(this.currentCode)) {// index
                    if (itemValue.getOpen() == 0.0 || itemValue.getHigh() == 0.0 || itemValue.getLow() == 0.0
                            || itemValue.getClose() == 0.0)
                        continue;
                }
                if (this.isChartType(TYPE_DAILY) || this.isChartType(TYPE_WEEKLY) || this.isChartType(TYPE_MONTHLY)) {
                    adateList.add(DateUtilities.createDate(calendar.get(Calendar.YEAR),
                                                           calendar.get(Calendar.MONTH) + 1, calendar
                                                                   .get(Calendar.DAY_OF_MONTH)));
                } else if (this.isChartType(TYPE_1_MIN) || this.isChartType(TYPE_5_MIN)
                        || this.isChartType(TYPE_15_MIN) || this.isChartType(TYPE_30_MIN)
                        || this.isChartType(TYPE_60_MIN)) {
                    adateList.add(DateUtilities.createDate(calendar.get(Calendar.YEAR),
                                                           calendar.get(Calendar.MONTH) + 1, calendar
                                                                   .get(Calendar.DAY_OF_MONTH), calendar
                                                                   .get(Calendar.HOUR_OF_DAY), calendar
                                                                   .get(Calendar.MINUTE)));
                } else {
                    adateList.add(DateUtilities.createDate(calendar.get(Calendar.YEAR),
                                                           calendar.get(Calendar.MONTH) + 1, calendar
                                                                   .get(Calendar.DAY_OF_MONTH)));
                }
                adList.add(itemValue.getHigh());
                ad1List.add(itemValue.getLow());
                ad2List.add(itemValue.getOpen());
                ad3List.add(itemValue.getClose());
                ad4List.add(Double.parseDouble(itemValue.getVolume().toString()));
            }

            if (itemValue.getClose() > maxValue) {
                maxValue = itemValue.getClose();
            }
        }

        int disSize = adList.size();
        if (disSize <= 0)
            return;
        double ad[] = new double[disSize];
        double ad1[] = new double[disSize];
        double ad2[] = new double[disSize];
        double ad3[] = new double[disSize];
        double ad4[] = new double[disSize];
        java.util.Date adate[] = new java.util.Date[disSize];
        for (int i = 0; i < disSize; i++) {
            ad[i] = adList.get(i);
            ad1[i] = ad1List.get(i);
            ad2[i] = ad2List.get(i);
            ad3[i] = ad3List.get(i);
            ad4[i] = ad4List.get(i);
            adate[i] = adateList.get(i);
        }
        DefaultHighLowDataset ohlcDateSet = new DefaultHighLowDataset("Series 1", adate, ad, ad1, ad2, ad3, ad4);
        this.setDataset(ohlcDateSet, false);
        return;

    }

    public void initTiLineColorMap() {
        Map<String, Color> lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("BB", lineColorMap);
        lineColorMap.put("Upper", new Color(0, 0, 153));
        lineColorMap.put("Middle", new Color(255, 0, 0));
        lineColorMap.put("Lower", new Color(0, 0, 153));
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("Sma", lineColorMap);
        lineColorMap.put("Sma1", new Color(255, 0, 0));
        lineColorMap.put("Sma2", new Color(0, 0, 255));
        lineColorMap.put("Sma3", new Color(0, 128, 0));
        lineColorMap.put("Sma4", new Color(153, 0, 153));
        lineColorMap.put("Sma5", new Color(102, 51, 0));
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("Dmi", lineColorMap);
        lineColorMap.put("ADX", new Color(255, 153, 0));
        lineColorMap.put("ADXR", new Color(0, 128, 0));
        lineColorMap.put("+DI", new Color(0, 0, 255));
        lineColorMap.put("-DI", new Color(119, 119, 119));
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("Macd", lineColorMap);
        lineColorMap.put("MACD1", new Color(255, 0, 0));
        lineColorMap.put("MACD2", new Color(0, 0, 153));
        lineColorMap.put("Diff", new Color(0, 0, 0));
        lineColorMap.put("Zero", new Color(0, 0, 0));
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("Obv", lineColorMap);
        lineColorMap.put("Obv", new Color(0, 0, 153));
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("Rsi", lineColorMap);
        lineColorMap.put("Rsi", new Color(255, 0, 0));
        lineColorMap.put("RSma", new Color(0, 128, 0));
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("Stc", lineColorMap);
        lineColorMap.put("%K", new Color(255, 0, 0));
        lineColorMap.put("%D", new Color(0, 0, 153));
        lineColorMap.put("%SK", new Color(255, 0, 0));
        lineColorMap.put("%SD", new Color(0, 0, 153));

        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("Vol", lineColorMap);
        lineColorMap.put("Vol", new Color(255, 0, 0));
        lineColorMap.put("VAvg", new Color(0, 128, 0));
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("BW", lineColorMap);
        lineColorMap.put("BW", new Color(0, 0, 128));
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("PB", lineColorMap);
        lineColorMap.put("%B", new Color(255, 128, 0));
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("Env", lineColorMap);
        lineColorMap.put("Upper BB", new Color(128, 128, 128));
        lineColorMap.put("Lower BB", new Color(128, 128, 128));
        lineColorMap.put("Middle BB", new Color(128, 128, 128));
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("Mom", lineColorMap);
        lineColorMap.put("Mom", new Color(255, 153, 0));
        lineColorMap.put("mAvg", new Color(0, 0, 0));
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("Roc", lineColorMap);
        lineColorMap.put("Roc", new Color(0, 0, 128));
        lineColorMap.put("RAvg", new Color(0, 0, 0));
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("Will", lineColorMap);
        lineColorMap.put("Will", new Color(255, 0, 0));
        lineColorMap.put("WSma", new Color(0, 128, 0));
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("Sar", lineColorMap);
        lineColorMap.put("Sar", new Color(0, 0, 0));
    }

    Color[] defaultLineColors = new Color[] { Color.blue, Color.red, Color.green, Color.orange, Color.black,
            Color.cyan, Color.magenta, Color.yellow };

    public Color getColor(String tiName, String lineName) {
        Map<String, Color> lineColorMap = tiLineColorMap.get(tiName.toUpperCase());
        if (lineColorMap == null) {
            lineColorMap = new HashMap<String, Color>();
            tiLineColorMap.put(tiName, lineColorMap);
        }
        if (!lineColorMap.containsKey(lineName.toUpperCase())) {
            // System.out.println("not get color: " + tiName + " -> " + lineName);
            lineColorMap.put(lineName.toUpperCase(), defaultLineColors[lineColorMap.size()]);
        }
        return lineColorMap.get(lineName.toUpperCase());
    }

    public void createTIDataset(Map<String, ChartTIMap> tisDataMap) {
        if (tisDataMap == null || tisDataMap.keySet().size() == 0)
            return;

        if (index2TIsMap.size() <= 0)
            return;

        Map<Integer, List<String>> tindex2TIsMap = new HashMap<Integer, List<String>>();
        tindex2TIsMap.putAll(index2TIsMap);
        SimpleDateFormat sdf;
        if (this.isChartType(TYPE_DAILY) || this.isChartType(TYPE_WEEKLY) || this.isChartType(TYPE_MONTHLY))
            sdf = getDateFormat("yyyyMMdd");
        else if (this.isChartType(TYPE_1_MIN) || this.isChartType(TYPE_5_MIN) || this.isChartType(TYPE_15_MIN)
                || this.isChartType(TYPE_30_MIN) || this.isChartType(TYPE_60_MIN))
            sdf = getDateFormat("yyyyMMddHHmm");
        else if (this.isChartType(TYPE_TICK))
            sdf = getDateFormat("yyyyMMddHHmm");
        else
            sdf = getDateFormat("yyyyMMdd");

        Map<String, TimeSeriesCollection> tiDatasetMap = new HashMap<String, TimeSeriesCollection>();
        tiDatasetMap.putAll(Tidatamap);

        Map<String, Double> tiMaxValueMap = new HashMap<String, Double>();
        tiMaxValueMap.putAll(mapValue);

        Map<String, Integer> tiCountMap = new HashMap<String, Integer>();
        tiCountMap.putAll(mapToCount);

        Iterator<String> tiNames = tisDataMap.keySet().iterator();
        boolean bQuit = true;
        while (tiNames.hasNext()) {
            String tiName = "";
            try {
                tiName = tiNames.next();
            } catch (Exception e) {
                return;
            }
            ChartTIMap tiLinesData = tisDataMap.get(tiName);
            if (tiLinesData == null)
                continue;

            Map<String, TILineMap> tiLineMap = tiLinesData.getChartTiMap();
            if (tiLineMap == null || tiLineMap.keySet().size() == 0)
                continue;

            TimeSeriesCollection dataset = tiDatasetMap.get(tiName);
            if (dataset == null)
                dataset = new TimeSeriesCollection();
            // System.out.println("itName : " + itName);

            double allMax = 0.0;
            if (tiMaxValueMap.get(tiName) != null)
                allMax = tiMaxValueMap.get(tiName);
            Iterator<String> tiLineNames = tiLineMap.keySet().iterator();
            while (tiLineNames.hasNext()) {
                String tiLineName = "";
                try {
                    tiLineName = tiLineNames.next();
                } catch (Exception e) {
                    break;
                }
                // System.out.println("itSubName : " + itSubName);
                if (tiLineMap.get(tiLineName) == null)
                    continue;

                Map<String, TiPointStruct> tiLinePointMap = tiLineMap.get(tiLineName).getTiLineMap();
                if (tiLinePointMap == null || tiLinePointMap.keySet().size() == 0) {
                    continue;
                }

                Double maxV = 0.0;
                String lastTradionTime;
                if (tiDatasetMap.get(tiName) != null)// have received history data,get broadcast data now
                {
                    TimeSeries sLine = tiDatasetMap.get(tiName).getSeries(tiLineName);

                    // System.out.println("TiName : " + tiName+"\t TiLineName:"+tiLineName);
                    if (sLine != null && dataset != null && sLine.getItemCount() > 0 && tiCountMap != null) {
                        int oldseriessize = sLine.getItemCount();
                        int oldsize = tiCountMap.get(tiLineName);
                        int revsize = tiLinePointMap.size();

                        if (this.isViewType(IQChartScreen.VIEW_TYPE_QUARTER) || revsize == 0 || revsize < oldsize) {
                            // System.out.println("need remake ti data and ti map");
                        } else {
                            List<String> tempSet = new Vector<String>(tiLinePointMap.keySet());
                            lastTradionTime = tiLineNameLastTrandionTime.get(tiLineName);
                            // System.out.println("lastTradionTime="+lastTradionTime);
                            if (revsize == oldsize && lastTradionTime.equals(tempSet.get(tempSet.size() - 1))) {
                                // may need update prev data
                                if (oldsize > 1 && oldseriessize > 1) {
                                    int prevIndex = oldsize - 2;
                                    String prevDate = tempSet.get(prevIndex);
                                    TiPointStruct struct = tiLinePointMap.get(prevDate);
                                    if (struct != null && struct.getValue() != null) {
                                        if (struct.getValue() != sLine.getValue(oldseriessize - 2)) {
                                            sLine.update(oldseriessize - 2, struct.getValue());
                                        }
                                    }
                                }

                                String date = tempSet.get(revsize - 1);

                                TiPointStruct struct = tiLinePointMap.get(date);
                                if (struct == null || struct.getValue() == null)
                                    continue;
                                if (struct.getValue() == sLine.getValue(oldseriessize - 1))// same data not need update
                                    continue;
                                sLine.update(oldseriessize - 1, struct.getValue());
                                continue;
                            } else if (revsize - oldsize == 1) {
                                tiCountMap.put(tiLineName, revsize);

                                if (oldsize > 0 && oldseriessize > 0) {
                                    int prevIndex = oldsize - 1;
                                    String prevDate = tempSet.get(prevIndex);
                                    TiPointStruct struct = tiLinePointMap.get(prevDate);
                                    if (struct != null && struct.getValue() != null) {
                                        if (struct.getValue() != sLine.getValue(oldseriessize - 1)) {
                                            sLine.update(oldseriessize - 1, struct.getValue());
                                        }
                                    }
                                }

                                String date = tempSet.get(revsize - 1);

                                TiPointStruct struct = tiLinePointMap.get(date);
                                if (struct == null || struct.getValue() == null)
                                    continue;
                                Calendar calendar = Calendar.getInstance();
                                calendar.setTimeZone(IQClient.timeZone_GMT8);
                                try {
                                    // System.out.println("simple format:" + sdf.format(sdf.parse(date)));
                                    calendar.setTimeInMillis(sdf.parse(date).getTime());
                                } catch (Exception e) {
                                    // e.printStackTrace();
                                    continue;
                                }
                                int year = calendar.get(Calendar.YEAR);
                                if (!this.isChartType(TYPE_TICK)) {
                                    if ((year < 1900) || (year > 9999)) {
                                        continue;
                                    }
                                }

                                if (allMax < struct.getValue())
                                    allMax = struct.getValue();
                                int month = calendar.get(Calendar.MONTH) + 1;
                                int day = calendar.get(Calendar.DAY_OF_MONTH);
                                try {
                                    if (this.isChartType(TYPE_DAILY) || this.isChartType(TYPE_WEEKLY)
                                            || this.isChartType(TYPE_MONTHLY)) {
                                        sLine.add(new Day(day, month, year), struct.getValue());
                                    } else if (this.isChartType(TYPE_1_MIN) || this.isChartType(TYPE_5_MIN)
                                            || this.isChartType(TYPE_15_MIN) || this.isChartType(TYPE_30_MIN)
                                            || this.isChartType(TYPE_60_MIN)) {
                                        Date tempDate = DateUtilities.createDate(year, month, day, calendar
                                                .get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE));
                                        sLine.add(ETChartUtil.convertDateToDayTime(tempDate), struct.getValue());
                                    } else if (this.isChartType(TYPE_TICK)) {
                                        Date tempDate = new Date(Long.parseLong(date));
                                        RegularTimePeriod dp = new Millisecond(tempDate);
                                        sLine.add(dp, struct.getValue());
                                    } else {
                                        sLine.add(new Day(day, month, year), struct.getValue());
                                    }
                                } catch (Exception e) {
                                    continue;
                                }
                                needReFindTiIndex = true;
                                tiLineNameLastTrandionTime.put(tiLineName, tempSet.get(tempSet.size() - 1));
                                continue;
                            }
                        }
                    }
                }

                bQuit = false;
                if (dataset != null && dataset.getSeries(tiLineName) != null)// delete old series
                    dataset.removeSeries(dataset.getSeries(tiLineName));

                Map<Day, Double> resultMap = new HashMap<Day, Double>();
                Map<Date, Double> resultMap1 = new HashMap<Date, Double>();

                // build line series
                Set<String> keySet = tiLinePointMap.keySet();
                Iterator<String> dates = keySet.iterator();
                tiLineNameLastTrandionTime.put(tiLineName, (String) keySet.toArray()[keySet.size() - 1]);
                tiCountMap.put(tiLineName, tiLinePointMap.keySet().size());
                while (dates.hasNext()) {
                    String date = "";
                    try {
                        date = dates.next();
                    } catch (Exception e) {
                        mapToCount.clear();
                        mapValue.clear();
                        Tidatamap.clear();
                        mapToCount.putAll(tiCountMap);
                        mapValue.putAll(tiMaxValueMap);
                        Tidatamap.putAll(tiDatasetMap);

                        return;
                    }
                    TiPointStruct struct = tiLinePointMap.get(date);
                    if (struct == null || struct.getValue() == null)
                        continue;
                    if (struct.getValue() > maxV) {
                        maxV = struct.getValue();
                    }

                    Calendar calendar = Calendar.getInstance();
                    calendar.setTimeZone(IQClient.timeZone_GMT8);
                    try {
                        // System.out.println("simple format:" + sdf.format(sdf.parse(date)));
                        calendar.setTimeInMillis(sdf.parse(date).getTime());
                    } catch (Exception e) {
                        continue;
                    }

                    int year = calendar.get(Calendar.YEAR);
                    if (!this.isChartType(TYPE_TICK)) {
                        if ((year < 1900) || (year > 9999)) {
                            continue;
                        }
                    }
                    int month = calendar.get(Calendar.MONTH) + 1;
                    int day = calendar.get(Calendar.DAY_OF_MONTH);
                    if (this.isChartType(TYPE_DAILY) || this.isChartType(TYPE_WEEKLY) || this.isChartType(TYPE_MONTHLY)) {
                        resultMap.put(new Day(day, month, year), struct.getValue());
                    } else if (this.isChartType(TYPE_1_MIN) || this.isChartType(TYPE_5_MIN)
                            || this.isChartType(TYPE_15_MIN) || this.isChartType(TYPE_30_MIN)
                            || this.isChartType(TYPE_60_MIN)) {
                        Date tempDate = DateUtilities.createDate(year, month, day, calendar.get(Calendar.HOUR_OF_DAY),
                                                                 calendar.get(Calendar.MINUTE));
                        resultMap1.put(tempDate, struct.getValue());
                    } else if (this.isChartType(TYPE_TICK)) {
                        Date tempDate = new Date(Long.parseLong(date));
                        resultMap1.put(tempDate, struct.getValue());
                    } else {
                        resultMap.put(new Day(day, month, year), struct.getValue());
                    }
                }
                if (maxV > allMax) {
                    allMax = maxV;
                }
                TimeSeries t1;
                if (this.isChartType(TYPE_DAILY) || this.isChartType(TYPE_WEEKLY) || this.isChartType(TYPE_MONTHLY)) {
                    t1 = ETChartUtil.createTimeSeries(tiLineName, resultMap);
                } else if (this.isChartType(TYPE_1_MIN) || this.isChartType(TYPE_5_MIN)
                        || this.isChartType(TYPE_15_MIN) || this.isChartType(TYPE_30_MIN)
                        || this.isChartType(TYPE_60_MIN)) {
                    t1 = ETChartUtil.createSingleTimeSeries(tiLineName, resultMap1);
                } else if (this.isChartType(TYPE_TICK)) {
                    t1 = ETChartUtil.createTickTimeSeries(tiLineName, resultMap1);
                } else {
                    t1 = ETChartUtil.createTimeSeries(tiLineName, resultMap);
                }

                dataset.addSeries(t1);
            }

            tiDatasetMap.put(tiName, dataset);
            tiMaxValueMap.put(tiName, allMax);
        }
        if (bQuit) {
            mapToCount.clear();
            mapValue.clear();
            Tidatamap.clear();
            mapToCount.putAll(tiCountMap);
            mapValue.putAll(tiMaxValueMap);
            Tidatamap.putAll(tiDatasetMap);

            return;
        }

        Set<Integer> indexSet = tindex2TIsMap.keySet();
        Iterator<Integer> indexes = indexSet.iterator();
        while (indexes.hasNext()) {
            int tiPlotOrder = 0;
            try {
                tiPlotOrder = indexes.next();
            } catch (Exception e) {
                continue;
            }
            if (this.combinedPlot.getSubplots().size() <= tiPlotOrder)
                continue;
            List<String> tiList = tindex2TIsMap.get(tiPlotOrder);
            int iOrder = 0;
            for (int i = 0; i < tiList.size(); i++) {
                String tiname = tiList.get(i);
                if (tiDatasetMap.get(tiname) != null) {

                    XYPlot subplot = (XYPlot) this.combinedPlot.getSubplots().get(tiPlotOrder);
                    if (subplot != null) {
                        if (tiPlotOrder == 0) {
                            if ("Sar".equals(tiname)) {
                                XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer(false, true);
                                GeneralPath crossLine = new GeneralPath();
                                crossLine.moveTo(-1, 0);
                                crossLine.lineTo(1, 0);
                                crossLine.moveTo(0, -1);
                                crossLine.lineTo(0, 1);
                                crossLine.closePath();
                                renderer.setSeriesShape(0, crossLine);
                                subplot.setRenderer(1 + iOrder, renderer);
                                subplot.setDataset(1 + iOrder, tiDatasetMap.get(tiname));
                            } else if ("Vol".equals(tiname)) {
                                subplot.setRenderer(1 + iOrder, new StandardXYItemRenderer());
                                subplot.setDataset(1 + iOrder, null);

                                NumberAxis rangeAxis1 = new NumberAxis();
                                rangeAxis1.setUpperMargin(4);
                                rangeAxis1.setVisible(false);

                                subplot.setRangeAxis(20, rangeAxis1);
                                TimeSeriesCollection volDataset = new TimeSeriesCollection();
                                volDataset.addSeries(tiDatasetMap.get(tiname).getSeries("Vol"));

                                if (isViewType(IQChartScreen.VIEW_TYPE_QUARTER) && datasetForRefreshTiColor != null) {
                                    int mainDatasetItemCount = datasetForRefreshTiColor.getItemCount(0);
                                    TimeSeriesCollection newVolDataset = buildTailDataset(volDataset,
                                                                                          mainDatasetItemCount);
                                    // tiDatasetMap.put(tiname, newVolDataset);
                                    subplot.setDataset(20, newVolDataset);
                                } else {
                                    subplot.setDataset(20, volDataset);
                                }
                                subplot.mapDatasetToRangeAxis(20, 20);

                                ETXYBarRenderer renderer = new ETXYBarRenderer() {
                                    // Color lowerColor = new Color(169, 169, 169);

                                    public Paint getItemPaint(int row, int column) {
                                        // return lowerColor;
                                        return dataModel4ChartConfig.getCurrentColorConfig().getTiVOLInMainColor();
                                    }

                                    public Paint getItemOutlinePaint(int row, int column) {
                                        // return lowerColor;
                                        return dataModel4ChartConfig.getCurrentColorConfig().getTiVOLInMainColor();
                                    }
                                };
                                renderer.setMaxBarWidth(52);
                                renderer.setDrawBarOutline(true);
                                renderer.setMargin(0.4);
                                subplot.setRenderer(20, renderer);
                            } else {
                                subplot.setRenderer(1 + iOrder, new StandardXYItemRenderer());
                                subplot.setDataset(1 + iOrder, tiDatasetMap.get(tiname));
                            }

                            for (int n = 0; n < tiDatasetMap.get(tiname).getSeriesCount(); n++) {
                                subplot.getRenderer(1 + iOrder).setSeriesPaint(
                                                                               n,
                                                                               getColor(tiname, tiDatasetMap
                                                                                       .get(tiname).getSeries(n)
                                                                                       .getKey().toString()));
                                if (!"Sar".equals(tiname)) {
                                    if (this.isTVBModel) {
                                        subplot.getRenderer(1 + iOrder).setSeriesStroke(n, TVBStroke);
                                    } else {
                                        subplot.getRenderer(1 + iOrder).setSeriesStroke(n, stroke4TiLine);
                                    }
                                }
                            }
                        } else {
                            subplot.setRenderer(iOrder, new StandardXYItemRenderer());
                            subplot.setDataset(iOrder, tiDatasetMap.get(tiname));
                            for (int n = 0; n < tiDatasetMap.get(tiname).getSeriesCount(); n++) {
                                subplot.getRenderer(iOrder).setSeriesPaint(
                                                                           n,
                                                                           getColor(tiname, tiDatasetMap.get(tiname)
                                                                                   .getSeries(n).getKey().toString()));
                                if ("Vol".equals(tiname)
                                        && "Vol".equals(tiDatasetMap.get(tiname).getSeries(n).getKey().toString())) {
                                    subplot.getRenderer(iOrder).setSeriesVisible(n, false);
                                    TimeSeriesCollection dataset = new TimeSeriesCollection();
                                    dataset.addSeries(tiDatasetMap.get(tiname).getSeries(n));
                                    subplot.setDataset(10, dataset);
                                    ETXYBarRenderer renderer = new ETXYBarRenderer() {

                                        public Paint getItemPaint(int row, int column) {
                                            if (datasetForRefreshTiColor != null
                                                    && datasetForRefreshTiColor.getItemCount(0) > column) {
                                                if (datasetForRefreshTiColor.getCloseValue(0, column) >= datasetForRefreshTiColor
                                                        .getOpenValue(0, column)) {
                                                    return getColor("Vol", "VUP");
                                                }
                                            }
                                            return getColor("Vol", "VDOWN");
                                        }

                                        public Paint getItemOutlinePaint(int row, int column) {
                                            if (datasetForRefreshTiColor != null
                                                    && datasetForRefreshTiColor.getItemCount(0) > column) {
                                                if (datasetForRefreshTiColor.getCloseValue(0, column) >= datasetForRefreshTiColor
                                                        .getOpenValue(0, column)) {
                                                    return getColor("Vol", "VUP");
                                                }
                                            }
                                            return getColor("Vol", "VDOWN");
                                        }
                                    };
                                    renderer.setMaxBarWidth(52);
                                    renderer.setDrawBarOutline(true);
                                    renderer.setMargin(0.4);
                                    subplot.setRenderer(10, renderer);
                                } else if ("Macd".equals(tiname)
                                        && "Diff".equals(tiDatasetMap.get(tiname).getSeries(n).getKey().toString())) {
                                    subplot.getRenderer(iOrder).setSeriesVisible(n, false);
                                    final TimeSeriesCollection dataset = new TimeSeriesCollection();
                                    dataset.addSeries(tiDatasetMap.get(tiname).getSeries(n));
                                    ETXYBarRenderer renderer = new ETXYBarRenderer() {
                                        // we replace this method for: make sure axis stable(configure by all items)
                                        protected Range findRangeBounds(XYDataset dataset, boolean includeInterval) {
                                            if (dataset == null) {
                                                return null;
                                            }
                                            if (getDataBoundsIncludesVisibleSeriesOnly()) {
                                                List<Comparable<?>> visibleSeriesKeys = new ArrayList<Comparable<?>>();
                                                int seriesCount = dataset.getSeriesCount();
                                                for (int s = 0; s < seriesCount; s++) {
                                                    if (isSeriesVisible(s)) {
                                                        visibleSeriesKeys.add(dataset.getSeriesKey(s));
                                                    }
                                                }
                                                Range xRange = new Range(Double.NEGATIVE_INFINITY,
                                                        Double.POSITIVE_INFINITY);
                                                return DatasetUtilities.findRangeBounds(dataset, visibleSeriesKeys,
                                                                                        xRange, includeInterval);
                                            } else {
                                                return DatasetUtilities.findRangeBounds(dataset, includeInterval);
                                            }
                                        }

                                        public Paint getItemPaint(int row, int column) {
                                            if (dataset.getSeries(row).getValue(column).doubleValue() > 0) {
                                                if (datasetForRefreshTiColor.getCloseValue(0, column) >= datasetForRefreshTiColor
                                                        .getOpenValue(0, column)) {
                                                }
                                                return getColor("MACD", "MABOVE");
                                            }
                                            return getColor("MACD", "MBELOW");
                                        }

                                        public Paint getItemOutlinePaint(int row, int column) {
                                            if (dataset.getSeries(row).getValue(column).doubleValue() > 0) {
                                                if (datasetForRefreshTiColor.getCloseValue(0, column) >= datasetForRefreshTiColor
                                                        .getOpenValue(0, column)) {
                                                }
                                                return getColor("MACD", "MABOVE");
                                            }
                                            return getColor("MACD", "MBELOW");
                                        }

                                    };
                                    renderer.setMaxBarWidth(52);
                                    renderer.setDrawBarOutline(true);
                                    renderer.setMargin(0.4);
                                    NumberAxis rangeAxis = new NumberAxis() {
                                        public void configure() {
                                            super.configure();
                                            double lower = getLowerBound();
                                            double upper = getUpperBound();
                                            double newUpper = Math.max(Math.abs(lower), Math.abs(upper));
                                            setRange(new Range(-newUpper, newUpper), false, false);
                                        }
                                    };
                                    rangeAxis.setVisible(false);
                                    rangeAxis.setUpperMargin(0.35);
                                    subplot.setDataset(9, dataset);
                                    subplot.setRenderer(9, renderer);
                                    subplot.setRangeAxis(9, rangeAxis);
                                    subplot.mapDatasetToRangeAxis(9, 9);
                                } else if ("Macd".equals(tiname)
                                        && "Zero".equals(tiDatasetMap.get(tiname).getSeries(n).getKey().toString())) {
                                    TimeSeriesCollection dataset = new TimeSeriesCollection();
                                    dataset.addSeries(tiDatasetMap.get(tiname).getSeries(n));
                                    subplot.setRenderer(8, new StandardXYItemRenderer());
                                    subplot.setDataset(8, dataset);
                                    subplot.mapDatasetToRangeAxis(8, 9);
                                    subplot.getRenderer(8).setSeriesPaint(0, getColor("Macd", "Zero"));
                                }
                                if ("Avg".equals(tiDatasetMap.get(tiname).getSeries(n).getKey().toString())) {
                                    subplot.getRenderer(iOrder).setSeriesPaint(n, new Color(0, 128, 0));
                                }
                                if (this.isTVBModel) {
                                    subplot.getRenderer(iOrder).setSeriesStroke(n, TVBStroke);
                                } else {
                                    subplot.getRenderer(iOrder).setSeriesStroke(n, stroke4TiLine);
                                }
                            }
                            subplot.getRangeAxis().setUpperMargin(0.35);
                            if (tiMaxValueMap.get(tiname) != null) {
                                if ("Vol".equals(tiname) || "Obv".equals(tiname)) {
                                    double maxValue = tiMaxValueMap.get(tiname);
                                    setNumberAxisFormat((NumberAxis) subplot.getRangeAxis(), maxValue);
                                }
                            }
                        }
                        iOrder++;
                    }
                }
            }
        }
        mapToCount.clear();
        mapValue.clear();
        Tidatamap.clear();
        mapToCount.putAll(tiCountMap);
        mapValue.putAll(tiMaxValueMap);
        needReFindTiIndex = true;
        Tidatamap.putAll(tiDatasetMap);
    }

    private TimeSeriesCollection buildTailDataset(TimeSeriesCollection oldVolDataset, int newDatasetItemCount) {
        TimeSeriesCollection dataset = new TimeSeriesCollection();
        for (int i = 0; i < oldVolDataset.getSeriesCount(); i++) {
            TimeSeries oldSeries = oldVolDataset.getSeries(i);
            if (oldSeries != null) {
                int oldCount = oldSeries.getItemCount();
                TimeSeries newSeries = new TimeSeries(oldSeries.getKey());
                for (int j = 0; j < newDatasetItemCount; j++) {
                    int oldIndex = oldCount - newDatasetItemCount + j;
                    if (oldIndex < 0 || oldIndex > oldCount) {
                        break;
                    }
                    TimeSeriesDataItem oldDataItem = oldSeries.getDataItem(oldIndex);
                    newSeries.add(oldDataItem.getPeriod(), oldDataItem.getValue());
                }
                dataset.addSeries(newSeries);
            }
        }
        return dataset;
    }

    public static SimpleDateFormat getDateFormat(String pattern) {
        return ETChartUtil.getDateFormat_GMT8(pattern);
    }

    private void setNumberAxisFormat(NumberAxis axis, double maxValue) {
        NumberFormat format = null;
        if (maxValue < 100) {
            format = new NumberValueFormat("#0.000");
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
        if (format != null) {
            axis.setNumberFormatOverride(format);
        }
    }

    public void SetTi(int index, String tiname) {
        List<String> tiList = index2TIsMap.get(index);
        if (tiList == null) {
            tiList = new ArrayList<String>();
            index2TIsMap.put(index, tiList);
        }
        boolean bFind = false;
        for (int i = 0; i < tiList.size(); i++) {
            if (tiname.equalsIgnoreCase(tiList.get(i))) {
                bFind = true;
                break;
            }
        }
        if (!bFind)
            tiList.add(tiname);
    }

    public synchronized void reMakeComparison() {
        Date startDate = null;
        Date endDate = null;
        for (int i = 0; i < ComparisonList.size(); i++) {
            ChartComparison t1 = ComparisonList.get(i);
            DefaultHighLowDataset hlDataset = (DefaultHighLowDataset) t1.getDataset();
            if (hlDataset == null)
                continue;
            int totalItemCount = hlDataset.getItemCount(0);
            if (totalItemCount <= 1) {
                continue;
            }

            Date tempstartDate = hlDataset.getXDate(0, 0);
            Date tempendDate = hlDataset.getXDate(0, totalItemCount - 1);
            // System.out.println("startDate:"+tempstartDate+"\t endDate:"+tempendDate);
            if (i == 0) {
                startDate = tempstartDate;
                endDate = tempendDate;
            } else {
                if (startDate == null)
                    startDate = tempstartDate;
                if (endDate == null)
                    endDate = tempendDate;
                if (startDate.getTime() < tempstartDate.getTime())
                    startDate = tempstartDate;
                if (endDate.getTime() > tempendDate.getTime())
                    endDate = tempendDate;
            }

            for (int m = 0; m < totalItemCount; m++) {
                if (hlDataset.getXDate(0, m).getTime() >= startDate.getTime()
                        && hlDataset.getXDate(0, m).getTime() <= endDate.getTime()) {
                    int nindex = ComTimeList.indexOf(hlDataset.getXDate(0, m));
                    if (nindex == -1) {
                        int npos = 0;
                        for (int j = 1; j < ComTimeList.size() - 1; j++) {
                            if (hlDataset.getXDate(0, m).getTime() > ComTimeList.get(j - 1).getTime()
                                    && hlDataset.getXDate(0, m).getTime() < ComTimeList.get(j).getTime()) {
                                npos = j;
                                break;
                            }
                        }
                        if (npos > 0)
                            ComTimeList.add(npos, hlDataset.getXDate(0, m));
                        else
                            ComTimeList.add(hlDataset.getXDate(0, m));
                    }
                }
            }
        }
        Collections.sort(ComTimeList);
        // System.out.println("startDate:"+startDate+"\t endDate:"+endDate);
        if (startDate == null || endDate == null) {
            refreshChartComparison();
            return;
        }
        this.startDate = startDate;
        this.endDate = endDate;
        comparisonStartDateField.setText(curTimeFormat.format(startDate));
        comparisonEndDateField.setText(curTimeFormat.format(endDate));

        if (startDate.getTime() >= endDate.getTime()) {
            refreshChartComparison();
            return;
        }

        for (int j = 0; j < ComparisonList.size(); j++) {

            Calendar calendar = Calendar.getInstance();
            calendar.setTimeZone(IQClient.timeZone_GMT8);
            java.util.Date adate[] = new java.util.Date[ComTimeList.size()];

            double ad[] = new double[ComTimeList.size()];
            double ad1[] = new double[ComTimeList.size()];
            double ad2[] = new double[ComTimeList.size()];
            double ad3[] = new double[ComTimeList.size()];
            double ad4[] = new double[ComTimeList.size()];

            double adprice[] = new double[ComTimeList.size()];
            double adprice1[] = new double[ComTimeList.size()];
            double adprice2[] = new double[ComTimeList.size()];
            double adprice3[] = new double[ComTimeList.size()];
            double adprice4[] = new double[ComTimeList.size()];
            ChartComparison t1 = ComparisonList.get(j);
            DefaultHighLowDataset hlDataset = null;
            if (IsPercent())
                hlDataset = (DefaultHighLowDataset) t1.getpriceDataset();
            else
                hlDataset = (DefaultHighLowDataset) t1.getpriceDataset();
            if (hlDataset == null || hlDataset.getItemCount(0) <= 1)
                continue;
            double firstClose = 0.0;

            for (int i = 0; i < ComTimeList.size(); i++) {
                int npos = 0;
                boolean bFind = false;
                for (int m = 0; m < hlDataset.getItemCount(0); m++) {

                    if (ComTimeList.get(i).getTime() == hlDataset.getXDate(0, m).getTime()) {
                        npos = m;
                        bFind = true;
                        break;
                    }
                }
                if (i == 0) {
                    firstClose = hlDataset.getCloseValue(0, npos);
                    // System.out.println("code:"+t1.getCode()+"\t firstClose:"+firstClose);
                }
                adate[i] = ComTimeList.get(i);

                if (!bFind && i > 1) {
                    ad[i] = ad[i - 1];
                    ad1[i] = ad1[i - 1];
                    ad2[i] = ad2[i - 1];
                    ad3[i] = ad3[i - 1];
                    ad4[i] = ad4[i - 1];

                    adprice[i] = adprice[i - 1];
                    adprice1[i] = adprice1[i - 1];
                    adprice2[i] = adprice2[i - 1];
                    adprice3[i] = adprice3[i - 1];
                    adprice4[i] = adprice4[i - 1];
                } else {
                    if (IsPercent()) {
                        ad[i] = (hlDataset.getHighValue(0, npos) - firstClose) / firstClose;
                        ad1[i] = (hlDataset.getLowValue(0, npos) - firstClose) / firstClose;
                        ad2[i] = (hlDataset.getOpenValue(0, npos) - firstClose) / firstClose;
                        ad3[i] = (hlDataset.getCloseValue(0, npos) - firstClose) / firstClose;
                        // System.out.println("percent:"+ad3[i]);
                    } else {
                        ad[i] = hlDataset.getHighValue(0, npos);
                        ad1[i] = hlDataset.getLowValue(0, npos);
                        ad2[i] = hlDataset.getOpenValue(0, npos);
                        ad3[i] = hlDataset.getCloseValue(0, npos);
                    }
                    ad4[i] = hlDataset.getVolumeValue(0, npos);

                    adprice[i] = hlDataset.getHighValue(0, npos);
                    adprice1[i] = hlDataset.getLowValue(0, npos);
                    adprice2[i] = hlDataset.getOpenValue(0, npos);
                    adprice3[i] = hlDataset.getCloseValue(0, npos);
                    adprice4[i] = hlDataset.getVolumeValue(0, npos);
                }

            }
            OHLCDataset tempdataset = new DefaultHighLowDataset(t1.getCode(), adate, ad, ad1, ad2, ad3, ad4);

            OHLCDataset pricedataset = new DefaultHighLowDataset(t1.getCode(), adate, adprice, adprice1, adprice2,
                    adprice3, adprice4);
            t1.setpriceDataset(pricedataset);
            t1.setDataset(tempdataset);
            ComparisonList.set(j, t1);
        }
        refreshChartComparison();
    }

    public synchronized void SetComparison(String code, String name, OHLCDataset dataset, int type, String field,
            String futcode) {
        if (code == null || code.length() == 0) {
            return;
        }

        boolean bHave = false;
        ChartComparison temp = new ChartComparison();
        for (int i = 0; i < ComparisonList.size(); i++) {
            ChartComparison t1 = ComparisonList.get(i);
            if (t1.getCode().equals(code)) {
                if (!name.equals(""))
                    t1.setName(name);
                if (dataset != null) {
                    t1.setDataset(dataset);
                    t1.setpriceDataset(dataset);
                }
                if (type != -1)
                    t1.setType(type);
                if (field != null && !field.equalsIgnoreCase(""))
                    t1.setField(field);
                if (type == 1 || type == 3)// future
                {
                    if (futcode != null && !futcode.equalsIgnoreCase(""))
                        t1.setFutcode(futcode);
                }
                bHave = true;
                ComparisonList.set(i, t1);
                break;
            }
        }
        if (!bHave) {
            if (!name.equals(""))
                temp.setName(name);
            if (dataset != null) {
                temp.setDataset(dataset);
                temp.setpriceDataset(dataset);
            }
            temp.setCode(code);
            if (type != -1)
                temp.setType(type);
            if (field != null && !field.equalsIgnoreCase(""))
                temp.setField(field);
            if (type == 1 || type == 3)// future
            {
                if (futcode != null && !futcode.equalsIgnoreCase(""))
                    temp.setFutcode(futcode);
            }
            ComparisonList.add(temp);
        }
        if (dataset == null) {
            return;
        }
        reMakeComparison();
    }

    public synchronized OHLCDataset createComparisonDataset(String field, String code, ChartMainMap chartMainMap) {
        for (int i = 0; i < ComparisonList.size(); i++) {
            ChartComparison t1 = ComparisonList.get(i);
            if (t1.getCode().equals(code)) {
                if (!field.equalsIgnoreCase(t1.getField())) {

                    return null;
                }
                if (t1.getDataset() != null && t1.getDataset().getItemCount(0) > 1) {

                    return null;
                }
            }
        }
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeZone(IQClient.timeZone_GMT8);
        java.util.Date adate[] = new java.util.Date[chartMainMap.size()];

        double ad[] = new double[chartMainMap.size()];
        double ad1[] = new double[chartMainMap.size()];
        double ad2[] = new double[chartMainMap.size()];
        double ad3[] = new double[chartMainMap.size()];
        double ad4[] = new double[chartMainMap.size()];
        Map<String, ChartMainStruct> map = chartMainMap.getMap();
        Iterator<String> dates = map.keySet().iterator();

        int i = 0;
        for (i = 0; dates.hasNext(); i++) {
            String date = "";
            try {
                date = dates.next();
            } catch (Exception e) {
                return null;
            }
            // System.out.println("Date:"+date);
            ChartMainStruct struct = map.get(date);

            SimpleDateFormat sdf = getDateFormat("yyyyMMdd");
            try {
                calendar.setTime(sdf.parse(date));
            } catch (Exception e) {
                return null;
            }
            adate[i] = DateUtilities.createDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, calendar
                    .get(Calendar.DAY_OF_MONTH));
            ad[i] = struct.getHigh();
            ad1[i] = struct.getLow();
            ad2[i] = struct.getOpen();
            ad3[i] = struct.getClose();
            ad4[i] = struct.getVolume();
        }

        OHLCDataset dataset = new DefaultHighLowDataset("Series 1", adate, ad, ad1, ad2, ad3, ad4);
        return dataset;

    }

    private String code, codeName;

    public void setCodeAndName(String code, String codeName) {
        this.code = code;
        this.codeName = codeName;

    }

    public void CalcFobi() {
        if (fib_retra[0] < 0 || fib_retra[1] < 0)
            return;
        if (this.dataset == null) {
            return;
        }
        int itemCount = this.dataset.getItemCount(0);
        if (itemCount <= 0)
            return;
        double minvalue = Math.min(fib_ystart, fib_yend);
        double maxvalue = Math.max(fib_ystart, fib_yend);

        fib_value[0] = minvalue + (maxvalue - minvalue) * fib_para[0];
        fib_value[1] = minvalue + (maxvalue - minvalue) * fib_para[1];
        fib_value[2] = minvalue + (maxvalue - minvalue) * fib_para[2];
        fib_value[3] = minvalue + (maxvalue - minvalue) * fib_para[3];
        fib_value[4] = minvalue + (maxvalue - minvalue) * fib_para[4];
        XYPlot mainplot = (XYPlot) this.combinedPlot.getSubplots().get(0);
        double x2 = this.dataset.getXValue(0, itemCount - 1);

        XYLineAnnotation a2 = new XYLineAnnotation(this.fib_xstart, fib_value[1], x2, fib_value[1], new BasicStroke(
                1.0f), Color.black);
        XYLineAnnotation a3 = new XYLineAnnotation(this.fib_xstart, fib_value[2], x2, fib_value[2], new BasicStroke(
                1.0f), Color.black);
        XYLineAnnotation a4 = new XYLineAnnotation(this.fib_xstart, fib_value[3], x2, fib_value[3], new BasicStroke(
                1.0f), Color.black);
        XYLineAnnotation a6 = new XYLineAnnotation(this.fib_xstart, fib_ystart, x2, fib_ystart, new BasicStroke(1.0f),
                Color.black);
        XYLineAnnotation a7 = new XYLineAnnotation(this.fib_xstart, fib_yend, x2, fib_yend, new BasicStroke(1.0f),
                Color.black);
        XYTextAnnotation annotation1 = new XYTextAnnotation("", x2, fib_value[0]);
        annotation1.setFont(new Font("SansSerif", Font.BOLD, 9));
        annotation1.setRotationAngle(1 / Math.PI);
        boolean notify = mainplot.isNotify();
        mainplot.setNotify(false);
        mainplot.addAnnotation(annotation1);
        mainplot.addAnnotation(a2);
        mainplot.addAnnotation(a3);
        mainplot.addAnnotation(a4);
        mainplot.addAnnotation(a6);
        mainplot.addAnnotation(a7);
        mainplot.setNotify(true);
        RetraLineAnnSet.add(a2);
        RetraLineAnnSet.add(a3);
        RetraLineAnnSet.add(a4);
        RetraLineAnnSet.add(a6);
        RetraLineAnnSet.add(a7);
    }

    public void cleardata() {
        if (currentCode == null || currentCode == "")
            return;
        stopTimer();
        boolean notify = this.combinedPlot.isNotify();
        clearOperateValue();
        this.combinedPlot.setNotify(false);
        for (int i = 0; i < this.combinedPlot.getSubplots().size(); i++) {
            XYPlot subplot = (XYPlot) this.combinedPlot.getSubplots().get(i);
            if (subplot != null) {
                if (i != 0) {
                    subplot.clearAnnotations();
                }
                for (int j = 0; j < subplot.getDatasetCount(); j++)
                    subplot.setDataset(j, null);
            }
        }
        if (this.existedTimeList != null) {
            this.existedTimeList.clear();
        }
        this.combinedPlot.getDomainAxis().setRange(0, 1);
        this.combinedPlot.setNotify(true);
        setDataset(null, false);
        MarkerSet.clear();

        verticalAxisTraceValue = -1;
        currentSel = -1;
        updateChartInfo(currentSel);
        Tidatamap.clear();
        mapValue.clear();
        mapToCount.clear();
        visibleRangeModel.clearProperties();
        this.isFirstUpdate = true;
        this.combinedPlot.getMainPlot().clearDomainMarkers();
        tiLineNameLastTrandionTime.clear();
        this.chartData = null;
    }

    public void recreateTiData() {
        Tidatamap.clear();
        mapValue.clear();
        mapToCount.clear();
        if (chartData != null && this.compareChartController != null
                && Util.getDisCode(chartData.getStockStock()).equals(Util.getDisCode(this.getCurrentCode()))) {
            datasetForRefreshTiColor = this.compareChartController.getMainCodeOriginDataset();
            this.createTIDataset(chartData.getWholeTiMap());
        }
    }

    public void CalcFobiProje() {
        if (fib_proje[0] < 0 || fib_proje[1] < 0 || fib_proje[2] < 0)
            return;
        if (this.dataset == null) {
            return;
        }
        int itemCount = this.dataset.getItemCount(0);
        if (itemCount <= 0)
            return;
        double maxvalue = Math.max(fib_proje_value[0], fib_proje_value[1]);
        maxvalue = Math.max(maxvalue, fib_proje_value[2]);
        double minvalue = Math.min(fib_proje_value[0], fib_proje_value[1]);
        minvalue = Math.min(minvalue, fib_proje_value[2]);
        double midvalue = 0.0;
        if (fib_proje_value[0] > minvalue && fib_proje_value[0] < maxvalue)
            midvalue = fib_proje_value[0];
        else if (fib_proje_value[1] > minvalue && fib_proje_value[1] < maxvalue)
            midvalue = fib_proje_value[1];
        else
            midvalue = fib_proje_value[2];
        double p1 = midvalue - (maxvalue - minvalue) * fib_para_proje[0];
        double p2 = midvalue - (maxvalue - minvalue) * fib_para_proje[1];
        double p3 = midvalue - (maxvalue - minvalue) * fib_para_proje[2];
        double p4 = midvalue - (maxvalue - minvalue) * fib_para_proje[3];
        double p5 = midvalue - (maxvalue - minvalue) * fib_para_proje[4];

        XYPlot mainplot = (XYPlot) this.combinedPlot.getSubplots().get(0);
        double x2 = this.dataset.getXValue(0, itemCount - 1);

        XYLineAnnotation a1 = new XYLineAnnotation(this.fib_proje_xstart, p1, x2, p1, new BasicStroke(1.0f),
                Color.black);
        XYLineAnnotation a2 = new XYLineAnnotation(this.fib_proje_xstart, p2, x2, p2, new BasicStroke(1.0f),
                Color.black);
        XYLineAnnotation a5 = new XYLineAnnotation(this.fib_proje_xstart, p5, x2, p5, new BasicStroke(1.0f),
                Color.black);
        mainplot.addAnnotation(a1);
        mainplot.addAnnotation(a2);
        mainplot.addAnnotation(a5);

        ProjeLineAnnSet.add(a1);
        ProjeLineAnnSet.add(a2);
        ProjeLineAnnSet.add(a5);
    }

    public void addPoint(Point p) {
        Projepoints.add(p);
    }

    public void CalcFobiArcs() {
        if (fib_arcs_xvalue[0] < 0 || fib_arcs_xvalue[1] < 0)
            return;
        if (this.dataset == null) {
            return;
        }
        int itemCount = this.dataset.getItemCount(0);
        if (itemCount <= 0)
            return;
        XYPlot mainplot = (XYPlot) this.combinedPlot.getSubplots().get(0);
        arcs_ann = new XYLineAnnotation(this.fib_arcs_xvalue[0], this.fib_arcs_yvalue[0], this.fib_arcs_xvalue[1],
                this.fib_arcs_yvalue[1], new BasicStroke(1.0f), Color.black);
        mainplot.addAnnotation(arcs_ann);
        double nLength = Math.sqrt((fib_arcs_xpoint[1] - fib_arcs_xpoint[0])
                * (fib_arcs_xpoint[1] - fib_arcs_xpoint[0]) + (fib_arcs_ypoint[1] - fib_arcs_ypoint[0])
                * (fib_arcs_ypoint[1] - fib_arcs_ypoint[0]));

        if (fib_arcs_ypoint[1] < fib_arcs_ypoint[0])
            bUpArc = true;
        else
            bUpArc = false;

        fib_arcs_size[0] = (int) (nLength * fib_para_arcs[1]);
        fib_arcs_drawxpoint[0] = fib_arcs_xpoint[1] - fib_arcs_size[0];
        fib_arcs_drawypoint[0] = fib_arcs_ypoint[1] - fib_arcs_size[0];
        fib_arcs_size[1] = (int) (nLength * fib_para_arcs[2]);
        fib_arcs_drawxpoint[1] = fib_arcs_xpoint[1] - fib_arcs_size[1];
        fib_arcs_drawypoint[1] = fib_arcs_ypoint[1] - fib_arcs_size[1];
        fib_arcs_size[2] = (int) (nLength * fib_para_arcs[3]);
        fib_arcs_drawxpoint[2] = fib_arcs_xpoint[1] - fib_arcs_size[2];
        fib_arcs_drawypoint[2] = fib_arcs_ypoint[1] - fib_arcs_size[2];
        this.repaint();
    }

    public void CalcFobiFans() {
        if (fib_fans_xvalue[0] < 0 || fib_fans_xvalue[1] < 0)
            return;
        if (this.dataset == null) {
            return;
        }
        int itemCount = this.dataset.getItemCount(0);
        if (itemCount <= 0)
            return;
        XYPlot mainplot = (XYPlot) this.combinedPlot.getSubplots().get(0);
        fans_ann = new XYLineAnnotation(this.fib_fans_xvalue[0], this.fib_fans_yvalue[0], this.fib_fans_xvalue[1],
                this.fib_fans_yvalue[1], new BasicStroke(1.0f), Color.black);
        mainplot.addAnnotation(fans_ann);
        double p2 = fib_fans_yvalue[0] + (fib_fans_yvalue[1] - fib_fans_yvalue[0]) * fib_para_fans[1];
        double p3 = fib_fans_yvalue[0] + (fib_fans_yvalue[1] - fib_fans_yvalue[0]) * fib_para_fans[2];
        double p4 = fib_fans_yvalue[0] + (fib_fans_yvalue[1] - fib_fans_yvalue[0]) * fib_para_fans[3];
        XYLineAnnotation a2 = new XYLineAnnotation(this.fib_fans_xvalue[0], this.fib_fans_yvalue[0],
                this.fib_fans_xvalue[1], p2, new BasicStroke(1.0f), Color.black);
        XYLineAnnotation a3 = new XYLineAnnotation(this.fib_fans_xvalue[0], this.fib_fans_yvalue[0],
                this.fib_fans_xvalue[1], p3, new BasicStroke(1.0f), Color.black);
        XYLineAnnotation a4 = new XYLineAnnotation(this.fib_fans_xvalue[0], this.fib_fans_yvalue[0],
                this.fib_fans_xvalue[1], p4, new BasicStroke(1.0f), Color.black);
        mainplot.addAnnotation(a2);
        mainplot.addAnnotation(a3);
        mainplot.addAnnotation(a4);

        FansLineAnnSet.add(a2);
        FansLineAnnSet.add(a3);
        FansLineAnnSet.add(a4);
    }

    public void CalcFobiTime() {
        if (fib_time < 0)
            return;
        if (this.dataset == null) {
            return;
        }
        int itemCount = this.dataset.getItemCount(0);
        if (itemCount <= 0)
            return;
        int tempPtNo = fib_time;
        int preNum = 0;
        int endNum = 1;
        int TempNum;
        XYPlot mainplot = (XYPlot) this.combinedPlot.getSubplots().get(0);
        boolean notify = mainplot.isNotify();
        mainplot.setNotify(false);
        while (tempPtNo <= itemCount - 1) {
            double millis = this.dataset.getXValue(0, tempPtNo);
            Marker originalEnd = new ValueMarker(millis);
            
            TimeMarkerSet.add(originalEnd);
            mainplot.addDomainMarker(originalEnd);
            tempPtNo += endNum;
            TempNum = preNum;
            preNum = endNum;
            endNum += TempNum;
        }
        mainplot.setNotify(true);
    }

    public boolean CheckTiinMainList(int type) {
        if (mainTiList.contains(type))
            return true;
        return false;
    }

    public boolean CheckTiinAddList(int type) {
        if (addedTiList.contains(type))
            return true;
        return false;
    }

    public void setModel(DataModel timodel) {
        boolean bNeedNotify = false;
        DataModel oldModel = this.dataModel4ChartConfig;
        this.dataModel4ChartConfig = timodel;
        TiCalculator cal = null;
        cal = TiChandler.getCalculator("Vol");
        if (cal != null) {
            boolean bInList = CheckTiinAddList(PopupTiSelectionPane.AddedTI_VOL);
            boolean bInList1 = CheckTiinAddList(PopupTiSelectionPane.MainTI_VOL);
            VolParameter para = (VolParameter) cal.getBasicPara();
            if (para.getSmaDay() != Integer.parseInt(dataModel4ChartConfig.getVolSMA())) {
                if (bInList || bInList1) {
                    bNeedNotify = true;

                }
                this.parent.TiParaList.add("Vol");
            } else if (bInList && this.parent.TiParaList.contains("Vol"))
                bNeedNotify = true;
            para.setShowSma(dataModel4ChartConfig.isVolAddSMA());
            para.setSmaDay(Integer.parseInt(dataModel4ChartConfig.getVolSMA()));
        }

        cal = TiChandler.getCalculator("Sma");
        if (cal != null) {
            boolean bInList = CheckTiinMainList(PopupTiSelectionPane.MainTI_SMA);
            MaParameter para = (MaParameter) cal.getBasicPara();
            if (para.getType() != dataModel4ChartConfig.getSmaMA() || para.getDay1() != Integer.parseInt(dataModel4ChartConfig.getSmaMA1())
                    || para.getDay2() != Integer.parseInt(dataModel4ChartConfig.getSmaMA2())
                    || para.getDay3() != Integer.parseInt(dataModel4ChartConfig.getSmaMA3())
                    || para.getDay4() != Integer.parseInt(dataModel4ChartConfig.getSmaMA4())
                    || para.getDay5() != Integer.parseInt(dataModel4ChartConfig.getSmaMA5()) || oldModel.isSma1() != dataModel4ChartConfig.isSma1()
                    || oldModel.isSma2() != dataModel4ChartConfig.isSma2() || oldModel.isSma3() != dataModel4ChartConfig.isSma3()
                    || oldModel.isSma4() != dataModel4ChartConfig.isSma4() || oldModel.isSma5() != dataModel4ChartConfig.isSma5()) {
                if (bInList) {
                    bNeedNotify = true;
                }
                this.parent.TiParaList.add("Sma");
            } else if (bInList && this.parent.TiParaList.contains("Sma"))
                bNeedNotify = true;
            para.setType(dataModel4ChartConfig.getSmaMA());
            para.setSma1(dataModel4ChartConfig.isSma1());
            para.setSma2(dataModel4ChartConfig.isSma2());
            para.setSma3(dataModel4ChartConfig.isSma3());
            para.setSma4(dataModel4ChartConfig.isSma4());
            para.setSma5(dataModel4ChartConfig.isSma5());
            para.setDay1(Integer.parseInt(dataModel4ChartConfig.getSmaMA1()));
            para.setDay2(Integer.parseInt(dataModel4ChartConfig.getSmaMA2()));
            para.setDay3(Integer.parseInt(dataModel4ChartConfig.getSmaMA3()));
            para.setDay4(Integer.parseInt(dataModel4ChartConfig.getSmaMA4()));
            para.setDay5(Integer.parseInt(dataModel4ChartConfig.getSmaMA5()));
        }
        
        cal = TiChandler.getCalculator("BB");
        if (cal != null) {
            boolean bInList = CheckTiinMainList(PopupTiSelectionPane.MainTI_BB);
            BBollParameter para = (BBollParameter) cal.getBasicPara();
            if (para.getBollDays() != Integer.parseInt(dataModel4ChartConfig.getBbintervals())
                    || para.getNoStdDev() != Double.parseDouble(dataModel4ChartConfig.getBbstddev())) {
                if (bInList) {
                    bNeedNotify = true;

                }
                this.parent.TiParaList.add("BB");
            } else if (bInList && this.parent.TiParaList.contains("BB"))
                bNeedNotify = true;
            para.setBollDays(Integer.parseInt(dataModel4ChartConfig.getBbintervals()));
            para.setNoStdDev(Double.parseDouble(dataModel4ChartConfig.getBbstddev()));
        }
        cal = TiChandler.getCalculator("Sar");
        if (cal != null) {
            boolean bInList = CheckTiinMainList(PopupTiSelectionPane.MainTI_SAR);
            SarParameter para = (SarParameter) cal.getBasicPara();
            if (para.getMaxSpeed() != Double.parseDouble(dataModel4ChartConfig.getSarMaxAcc())
                    || para.getMinSpeed() != Double.parseDouble(dataModel4ChartConfig.getSarAcc())) {
                if (bInList) {
                    bNeedNotify = true;

                }
                this.parent.TiParaList.add("Sar");
            } else if (bInList && this.parent.TiParaList.contains("Sar"))
                bNeedNotify = true;
            para.setMaxSpeed(Double.parseDouble(dataModel4ChartConfig.getSarMaxAcc()));
            para.setMinSpeed(Double.parseDouble(dataModel4ChartConfig.getSarAcc()));
        }
        cal = TiChandler.getCalculator("Dmi");
        if (cal != null) {
            boolean bInList = CheckTiinAddList(PopupTiSelectionPane.AddedTI_DMI);
            DmiParameter para = (DmiParameter) cal.getBasicPara();
            if (para.getDayInterval() != Integer.parseInt(dataModel4ChartConfig.getDmiIntervals())
                    || para.getShowADXR() != dataModel4ChartConfig.isDmiAddADXR()) {
                if (bInList) {
                    bNeedNotify = true;

                }
                this.parent.TiParaList.add("Dmi");
            } else if (bInList && this.parent.TiParaList.contains("Dmi"))
                bNeedNotify = true;
            para.setDayInterval(Integer.parseInt(dataModel4ChartConfig.getDmiIntervals()));
            para.setShowADXR(dataModel4ChartConfig.isDmiAddADXR());
        }
        cal = TiChandler.getCalculator("Env");
        if (cal != null) {
            boolean bInList = CheckTiinMainList(PopupTiSelectionPane.MainTI_ENV);
            EnvParameter para = (EnvParameter) cal.getBasicPara();
            if (para.getEma() != Integer.parseInt(dataModel4ChartConfig.getEnvEMA())
                    || para.getEnv() != Double.parseDouble(dataModel4ChartConfig.getEnvEnvelopes())) {
                if (bInList) {
                    bNeedNotify = true;

                }
                this.parent.TiParaList.add("Env");
            } else if (bInList && this.parent.TiParaList.contains("Env"))
                bNeedNotify = true;
            para.setEma(Integer.parseInt(dataModel4ChartConfig.getEnvEMA()));
            para.setEnv(Double.parseDouble(dataModel4ChartConfig.getEnvEnvelopes()));
        }
        cal = TiChandler.getCalculator("Macd");
        if (cal != null) {
            boolean bInList = CheckTiinAddList(PopupTiSelectionPane.AddedTI_MACD);
            MacdParameter para = (MacdParameter) cal.getBasicPara();
            if (para.getDiff() != Integer.parseInt(dataModel4ChartConfig.getMacdDiff())
                    || para.getMacd1() != Integer.parseInt(dataModel4ChartConfig.getMacd1())
                    || para.getMacd2() != Integer.parseInt(dataModel4ChartConfig.getMacd2())) {
                if (bInList) {
                    bNeedNotify = true;

                }
                this.parent.TiParaList.add("Macd");
            } else if (bInList && this.parent.TiParaList.contains("Macd"))
                bNeedNotify = true;
            para.setDiff(Integer.parseInt(dataModel4ChartConfig.getMacdDiff()));
            para.setMacd1(Integer.parseInt(dataModel4ChartConfig.getMacd1()));
            para.setMacd2(Integer.parseInt(dataModel4ChartConfig.getMacd2()));
        }
        cal = TiChandler.getCalculator("Mom");
        if (cal != null) {
            boolean bInList = CheckTiinAddList(PopupTiSelectionPane.AddedTI_MTM);
            MomParameter para = (MomParameter) cal.getBasicPara();
            if (para.getDayInterval() != Integer.parseInt(dataModel4ChartConfig.getMtmIntervals())) {
                if (bInList) {
                    bNeedNotify = true;

                }
                this.parent.TiParaList.add("Mom");
            } else if (bInList && this.parent.TiParaList.contains("Mom"))
                bNeedNotify = true;
            para.setDayInterval(Integer.parseInt(dataModel4ChartConfig.getMtmIntervals()));
        }
        cal = TiChandler.getCalculator("Roc");
        if (cal != null) {
            boolean bInList = CheckTiinAddList(PopupTiSelectionPane.AddedTI_ROC);
            RocParameter para = (RocParameter) cal.getBasicPara();
            if (para.getDayInterval() != Integer.parseInt(dataModel4ChartConfig.getRocIntervals())) {
                if (bInList) {
                    bNeedNotify = true;

                }
                this.parent.TiParaList.add("Roc");
            } else if (bInList && this.parent.TiParaList.contains("Roc"))
                bNeedNotify = true;
            para.setDayInterval(Integer.parseInt(dataModel4ChartConfig.getRocIntervals()));
        }
        cal = TiChandler.getCalculator("Obv");
        if (cal != null) {
            boolean bInList = CheckTiinAddList(PopupTiSelectionPane.AddedTI_OBV);
            ObvParameter para = (ObvParameter) cal.getBasicPara();
            if (para.getbWc() != dataModel4ChartConfig.isObvPrice()) {
                if (bInList) {
                    bNeedNotify = true;

                }
                this.parent.TiParaList.add("Obv");
            } else if (bInList && this.parent.TiParaList.contains("Obv"))
                bNeedNotify = true;
            para.setbWc(dataModel4ChartConfig.isObvPrice());
            // para.setbWc();
        }

        cal = TiChandler.getCalculator("Rsi");

        if (cal != null) {// to undestand the logic later. a little confused
            boolean bInList = CheckTiinAddList(PopupTiSelectionPane.AddedTI_RSI);
            SriParameter para = (SriParameter) cal.getBasicPara();
            boolean bParaDiff = dataModel4ChartConfig.compareToTiPara(para);

            if (bParaDiff) {
                if (bInList) {
                    bNeedNotify = true;
                }
                this.parent.TiParaList.add("Rsi");
            } else if (bInList && this.parent.TiParaList.contains("Rsi")) {
                bNeedNotify = true;
            }

            dataModel4ChartConfig.setTiPara(para);
        }

        // draw the first/fast STC subplot
        cal = TiChandler.getCalculator("Stc");
        if (cal != null) {
            boolean bInList = CheckTiinAddList(PopupTiSelectionPane.AddedTI_STC);
            StcParameter para = (StcParameter) cal.getBasicPara();
            boolean bParaDiff = dataModel4ChartConfig.compareToTiPara(para);

            if (bParaDiff) {
                if (bInList) {
                    bNeedNotify = true;

                }
                this.parent.TiParaList.add("Stc");
            } else if (bInList && this.parent.TiParaList.contains("Stc")) {
                bNeedNotify = true;
            }


            dataModel4ChartConfig.setTiPara(para, 1);// StcType =1 --> fast. Other --> slow
        }

        // draw the second/Slow STC subplot
        cal = TiChandler.getCalculator("Stc2");
        if (cal != null) {
            boolean bInList = CheckTiinAddList(PopupTiSelectionPane.AddedTI_STC2);
            StcParameter para = (StcParameter) cal.getBasicPara();
            boolean bParaDiff = dataModel4ChartConfig.compareToTiPara(para);

            if (bParaDiff) {
                if (bInList) {
                    bNeedNotify = true;
                }

                this.parent.TiParaList.add("Stc2");
            } else if (bInList && this.parent.TiParaList.contains("Stc2")) {
                bNeedNotify = true;
            }

            dataModel4ChartConfig.setTiPara(para, 0);
        }
        cal = TiChandler.getCalculator("Will");
        if (cal != null) {
            boolean bInList = CheckTiinAddList(PopupTiSelectionPane.AddedTI_William);
            WillianParameter para = (WillianParameter) cal.getBasicPara();
            if (para.getN_diff() != Integer.parseInt(dataModel4ChartConfig.getWilliamIntervals())
                    || para.getSmaDay() != Integer.parseInt(dataModel4ChartConfig.getWilliamSMA())
                    || para.getShowSma() != dataModel4ChartConfig.isWilliamAddSMA()) {
                if (bInList) {
                    bNeedNotify = true;

                }
                this.parent.TiParaList.add("Will");
            } else if (bInList && this.parent.TiParaList.contains("Will"))
                bNeedNotify = true;
            para.setN_diff(Integer.parseInt(dataModel4ChartConfig.getWilliamIntervals()));
            para.setSmaDay(Integer.parseInt(dataModel4ChartConfig.getWilliamSMA()));
            para.setShowSma(dataModel4ChartConfig.isWilliamAddSMA());
        }
        cal = TiChandler.getCalculator("BW");
        if (cal != null) {
            boolean bInList = CheckTiinAddList(PopupTiSelectionPane.AddedTI_BW);
            BWParameter para = (BWParameter) cal.getBasicPara();
            if (para.getBollDays() != Integer.parseInt(dataModel4ChartConfig.getBbintervals())
                    || para.getNoStdDev() != Double.parseDouble(dataModel4ChartConfig.getBbstddev())) {
                if (bInList) {
                    bNeedNotify = true;

                }
                this.parent.TiParaList.add("BW");
            } else if (bInList && this.parent.TiParaList.contains("BW"))
                bNeedNotify = true;
            para.setBollDays(Integer.parseInt(dataModel4ChartConfig.getBbintervals()));
            para.setNoStdDev(Double.parseDouble(dataModel4ChartConfig.getBbstddev()));
        }
        cal = TiChandler.getCalculator("PB");
        if (cal != null) {
            boolean bInList = CheckTiinAddList(PopupTiSelectionPane.AddedTI_PB);
            PBParameter para = (PBParameter) cal.getBasicPara();
            if (para.getBollDays() != Integer.parseInt(dataModel4ChartConfig.getBbintervals())
                    || para.getNoStdDev() != Double.parseDouble(dataModel4ChartConfig.getBbstddev())) {
                if (bInList) {
                    bNeedNotify = true;

                }
                this.parent.TiParaList.add("PB");
            } else if (bInList && this.parent.TiParaList.contains("PB"))
                bNeedNotify = true;
            para.setBollDays(Integer.parseInt(dataModel4ChartConfig.getBbintervals()));
            para.setNoStdDev(Double.parseDouble(dataModel4ChartConfig.getBbstddev()));
        }
        /**
         * Note: There are many ETChartPanel instance, but only one TIPara, so can't judge update by check diff
         */
        bNeedNotify = true;
        if (bNeedNotify) {
            XYPlot mainplot = (XYPlot) this.combinedPlot.getSubplots().get(0);
            for (int i = 1; i < mainplot.getDatasetCount(); i++) {
                mainplot.setDataset(i, null);
            }
            this.combinedPlot.setNotify(false);
            for (int i = 1; i < this.combinedPlot.getSubplots().size(); i++) {
                XYPlot subplot = (XYPlot) this.combinedPlot.getSubplots().get(i);
                if (subplot != null) {
                    for (int j = 0; j < subplot.getDatasetCount(); j++)
                        subplot.setDataset(j, null);
                }
            }
            this.combinedPlot.setNotify(true);
            this.parent.AddTiSelect(this, this.mainTiList, this.addedTiList);
        }
        refreshForNewColorConfig();
        if (this.compareChartController != null) {
            this.compareChartController.refreshNewColor();
        }
    }

    @SuppressWarnings("unchecked")
    public void configFont() {
        this.combinedPlot.getDomainAxis().setTickLabelFont(this.plotTipFont);
        List<XYPlot> plotList = this.combinedPlot.getSubplots();
        for (int i = 0; i < plotList.size(); i++) {
            XYPlot plot = plotList.get(i);
            if (plot != null && plot.getRangeAxis() != null) {
                int count = plot.getRangeAxisCount();
                for (int j = 0; j < count; j++) {
                    if (plot.getRangeAxis(j) != null) {
                        plot.getRangeAxis(j).setTickLabelFont(this.plotTipFont);
                    }
                }
            }
        }
    }

    DataModel.ETChartPanelConfig chartPanelConfig;

    public DataModel.ETChartPanelConfig getChartConfig() {
        return chartPanelConfig;
    }

    public void setChartConfig(DataModel.ETChartPanelConfig chartPanelConfig) {
        this.chartPanelConfig = chartPanelConfig;
        if (this.compareChartController == null || compareChartController.isThisModel(ChartModel.NORMAL)) {
            if (chartPanelConfig.getChartStyle() == 0) {
                displayAreaChart();
            } else if (chartPanelConfig.getChartStyle() == 1) {
                displayHighLowChart();
            } else if (chartPanelConfig.getChartStyle() == 2) {
                displayCandlestickChart();
            } else if (chartPanelConfig.getChartStyle() == 3) {
                displayLineChart();
            }
        }
        List<Integer> mainTiList = new ArrayList<Integer>();
        List<Integer> addTiList = new ArrayList<Integer>();
        if (chartPanelConfig.getMainTI1() != 0) {
            mainTiList.add(chartPanelConfig.getMainTI1());
        }
        if (chartPanelConfig.getMainTI2() != 0 && !mainTiList.contains(chartPanelConfig.getMainTI2())) {
            mainTiList.add(chartPanelConfig.getMainTI2());
        }
        if (chartPanelConfig.getMainTI3() != 0 && !mainTiList.contains(chartPanelConfig.getMainTI3())) {
            mainTiList.add(chartPanelConfig.getMainTI3());
        }
        if (chartPanelConfig.getAddTI1() != 0) {
            addTiList.add(chartPanelConfig.getAddTI1());
        }
        if (chartPanelConfig.getAddTI2() != 0 && !addTiList.contains(chartPanelConfig.getAddTI2())) {
            addTiList.add(chartPanelConfig.getAddTI2());
        }
        if (chartPanelConfig.getAddTI3() != 0 && !addTiList.contains(chartPanelConfig.getAddTI3())) {
            addTiList.add(chartPanelConfig.getAddTI3());
        }
        if (chartPanelConfig.getAddTI4() != 0 && !addTiList.contains(chartPanelConfig.getAddTI4())) {
            addTiList.add(chartPanelConfig.getAddTI4());
        }
        setTiSelected(mainTiList, addTiList);
    }

    Color chartBackground;
    Color normalTextColor;

    public void refreshForNewColorConfig() {
        ChartColorConfig chartColorConfig = dataModel4ChartConfig.getCurrentColorConfig();
        topToolPane.setBackground(chartColorConfig.getAppToolbarBGColor());

        Color OHLCValueColor = chartColorConfig.getChartInfoValueTextColor();
        chartInfoOLabel.setForeground(OHLCValueColor);
        chartInfoLLabel.setForeground(OHLCValueColor);
        chartInfoHLabel.setForeground(OHLCValueColor);
        chartInfoCLabel.setForeground(OHLCValueColor);

        normalTextColor = chartColorConfig.getAppNormalTextColor();
        chartInfoOTipLabel.setForeground(normalTextColor);
        chartInfoLTipLabel.setForeground(normalTextColor);
        chartInfoHTipLabel.setForeground(normalTextColor);
        chartInfoCTipLabel.setForeground(normalTextColor);
        chartInfoTimeLabel.setForeground(normalTextColor);
        chartInfoChartTypeLabel.setForeground(normalTextColor);
        
        this.setThickStroke4TiLine(dataModel4ChartConfig.isBoldTILine());
        
        this.chartPanel.getChart().setNotify(false);

        Color gridLine2Color = this.dataModel4ChartConfig.getCurrentColorConfig().getGridlineLevel2Color();
        Iterator<Marker> markers = this.MarkerSet.iterator();
        while (markers.hasNext()) {
            Marker marker = markers.next();
            marker.setPaint(gridLine2Color);
            marker.setLabelPaint(this.dataModel4ChartConfig.getCurrentColorConfig().getGridlineLevel2TextColor());
        }

        chartBackground = chartColorConfig.getChartBGColor();
        gridLineColor = chartColorConfig.getGridlineLevel1Color();
        valueCursorColor = chartColorConfig.getValueCursorColor();
        domainAxisDate.setTickLabelPaint(normalTextColor);
        if (gridLineColor != null) {
            if (isChartMode(NORMAL_MODE)) {
                List<XYPlot> plots = combinedPlot.getSubplots();
                for (int i = 0; i < plots.size(); i++) {
                    plots.get(i).setBackgroundPaint(chartBackground);
                    plots.get(i).getRangeAxis().setTickLabelPaint(normalTextColor);
                    plots.get(i).setDomainGridlinePaint(gridLineColor);
                    plots.get(i).setRangeGridlinePaint(gridLineColor);
                    plots.get(i).setDomainCrosshairPaint(valueCursorColor);
                    plots.get(i).setRangeCrosshairPaint(valueCursorColor);
                }
            } else if (this.comparisonPlot != null) {
                this.comparisonPlot.setBackgroundPaint(chartBackground);
                this.comparisonPlot.setDomainGridlinePaint(gridLineColor);
                this.comparisonPlot.setRangeGridlinePaint(gridLineColor);
                this.comparisonPlot.setDomainCrosshairPaint(valueCursorColor);
                this.comparisonPlot.setRangeCrosshairPaint(valueCursorColor);
                this.comparisonPlot.getRangeAxis().setTickLabelPaint(normalTextColor);
                if (this.comparisonPlot.getRangeAxis(1) != null) {
                    this.comparisonPlot.getRangeAxis(1).setTickLabelPaint(normalTextColor);
                }
            }
        }

        this.cmbMainCandleRenderer.setUpPaint(chartColorConfig.getShapeCandleUpperColor());
        this.cmbMainCandleRenderer.setDownPaint(chartColorConfig.getShapeCandleLowerColor());
        this.cmbMainHighLowRenderer.setSeriesPaint(0, chartColorConfig.getShapeHighLowColor());
        this.cmbMainLineRenderer.setSeriesPaint(0, chartColorConfig.getShapeLineColor());
        Color hillColor = chartColorConfig.getShapeAreaColor();
        cmbMainAreaRenderer.setSeriesPaint(0, new Color(hillColor.getRed(), hillColor.getGreen(), hillColor.getBlue(),
                128));
        cmbMainAreaRenderer.setSeriesOutlinePaint(0, hillColor);

        tiLineColorMap = chartColorConfig.toTISeriesColorMap();
        refreshSeriesColor();

        this.chartPanel.getChart().setNotify(true);

        technicalAnalyserSelectPane.setColor();
        Font TVBDefaultFont = ResManager.getFont("TVB_DefaultDrawFont");
        FloatTextEditor.getInstance().setTextStyle(this.dataModel4ChartConfig.getColorTextItem(), dataModel4ChartConfig.getColorTextBG(),
                                                   TVBDefaultFont);
    }

    public void refreshSeriesColor() {
        List<ETXYPlot> plotList = this.combinedPlot.getSubplots();
        for (int plotIndex = 0; plotIndex < plotList.size(); plotIndex++) {
            ETXYPlot plot = plotList.get(plotIndex);
            List<String> tiList = index2TIsMap.get(plotIndex);
            if (tiList == null) {
                continue;
            }
            for (int tiIndex = 0; tiIndex < tiList.size(); tiIndex++) {
                String tiName = tiList.get(tiIndex);
                TimeSeriesCollection dataset = Tidatamap.get(tiName);
                if (dataset == null) {
                    continue;
                }
                XYItemRenderer renderer = plot.getRendererForDataset(dataset);
                if (renderer == null)
                    continue;
                for (int seriesIndex = 0; seriesIndex < dataset.getSeriesCount(); seriesIndex++) {
                    Color paint = getColor(tiName, String.valueOf(dataset.getSeries(seriesIndex).getKey()));
                    if (paint != null) {
                        renderer.setSeriesPaint(seriesIndex, paint);
                    }
                }
            }
        }
    }

    public void setFont() {
        Font chartInfoFont = this.ohlcFont;
        Font buttonFont = ResManager.getFont("ChartScreen.buttonTipFont");
        
        if(chartInfoTypeComboBox != null){
        	chartInfoTypeComboBox.setFont(this.comboxFont);
        }
        
        chartInfoTimeLabel.setFont(chartInfoFont);
        chartInfoOTipLabel.setFont(chartInfoFont);
        chartInfoOLabel.setFont(chartInfoFont);
        chartInfoCTipLabel.setFont(chartInfoFont);
        chartInfoCLabel.setFont(chartInfoFont);
        chartInfoHTipLabel.setFont(chartInfoFont);
        chartInfoHLabel.setFont(chartInfoFont);
        chartInfoLTipLabel.setFont(chartInfoFont);
        chartInfoLLabel.setFont(chartInfoFont);
        
//        if (isViewType(IQChartScreen.VIEW_TYPE_CHART_QUOTE) || isViewType(IQChartScreen.VIEW_TYPE_HALF_VERTICAL)
//                || isViewType(IQChartScreen.VIEW_TYPE_CHART_QUOTE)) {
//            buttonTechnicalAnalyze.setBaseFont(ResManager.getFont("ChartScreen.buttonTipFont", IQController.embedIQRatio));
//            buttonSetup.setBaseFont(ResManager.getFont("ChartScreen.buttonTipFont", IQController.embedIQRatio));
//        } else {
            buttonTechnicalAnalyze.setBaseFont(buttonFont);
            buttonSetup.setBaseFont(buttonFont);
//        }
        
        
        buttonChartCompare.setBaseFont(buttonFont);
        chartInfoLLabel.setPreferredSize(new Dimension(60, 12));
        technicalAnalyserSelectPane.setFont();
        cnFont = ResManager.getFont("EtChartPanel.cnFont");
        TVBModelButton.setBaseFont(buttonFont);
        this.compateChartButton.setBaseFont(buttonFont);
        if (this.compareChartController != null) {
            this.compareChartController.setFont();
        }
        if(timePeriodComboBox != null){
            timePeriodComboBox.setBaseFont(comboxFont);  //Added by stephen
        }
    }

    String tipForClearAnnotations = "Remove all annotations?";

    public void setText() {
        buttonSetup.setText(ResManager.getText("chart.SetupBtnTip"));
        buttonTechnicalAnalyze.setText(ResManager.getText("chart.TiBtnTip"));
        buttonChartCompare.setText(ResManager.getText("chart.ChartComparisonBtnTip"));
        tipForClearAnnotations = ResManager.getText("chart.Edit_ClearAnnotationsTip");
        TVBModelButton.setText(ResManager.getText("TVB_Model_Button"));
        technicalAnalyserSelectPane.setText();
        dateNotMatchesMessage = ResManager.getText("chart.Date_not_matches");
        datePastMessage = ResManager.getText("chart.Date_between");
        enddate_before_startDateMessage = ResManager.getText("chart.Enddate_before_startDate");
        timeComparisonTip = ResManager.getText("chart.TimeComparisonTip");
        typeComparisonTip = ResManager.getText("chart.typeComparisonTip");
        comparisonPercentageBtnTip = ResManager.getText("chart.comparisonPercentageBtnTip");
        comparisonPriceBtnTip = ResManager.getText("chart.comparisonPriceBtnTip");

        buttonZoomInDragged.setToolTipText(ResManager.getText("ChartPanel.Zoom.Box"));
        buttonRecordSelect.setToolTipText(ResManager.getText("ChartPanel.Record"));
        buttonValueCursor.setToolTipText(ResManager.getText("ChartPanel.Cursor"));
        buttonBothGridLines.setToolTipText(ResManager.getText("ChartPanel.Grid.Lines"));
        buttonHorizontalGridLines.setToolTipText(ResManager.getText("ChartPanel.Horizontal.Lines"));
        buttonVerticalGridLines.setToolTipText(ResManager.getText("ChartPanel.Vertical.Lines"));
        buttonHandDragged.setToolTipText(ResManager.getText("ChartPanel.Hand"));
        buttonZoomIn.setToolTipText(ResManager.getText("ChartPanel.Zoom.In"));
        buttonZoomOut.setToolTipText(ResManager.getText("ChartPanel.Zoom.Out"));

        if (!isViewType(IQChartScreen.VIEW_TYPE_HALF_VERTICAL)) {
            button1Min.setToolTipText(ResManager.getText("ChartPanel.1.min"));
            button5Min.setToolTipText(ResManager.getText("ChartPanel.5.min"));
            button15Min.setToolTipText(ResManager.getText("ChartPanel.15.min"));
            button30Min.setToolTipText(ResManager.getText("ChartPanel.30.min"));
            buttonHour.setToolTipText(ResManager.getText("ChartPanel.Hourly"));
            buttonDaily.setToolTipText(ResManager.getText("ChartPanel.Daily"));
            buttonWeekly.setToolTipText(ResManager.getText("ChartPanel.Weekly"));
            buttonMonthly.setToolTipText(ResManager.getText("ChartPanel.Monthly"));
        }

        buttonCandlestickChart.setToolTipText(ResManager.getText("ChartPanel.Candlesticks"));
        buttonHighLowChart.setToolTipText(ResManager.getText("ChartPanel.Bar"));
        buttonLineChart.setToolTipText(ResManager.getText("ChartPanel.Line"));
        buttonAreaChart.setToolTipText(ResManager.getText("ChartPanel.Area"));

        buttonPrinte.setToolTipText(ResManager.getText("ChartPanel.Print"));
        buttonExportToPicture.setToolTipText(ResManager.getText("ChartPanel.Export.Chart"));
        if (this.compareChartController != null) {
            this.compareChartController.setText();
            if (compareChartController.isThisModel(ChartModel.COMPARE)) {
                this.compateChartButton.setText(ResManager.getText("CompareChart.closeCompareMode"));
            } else {
                this.compateChartButton.setText(ResManager.getText("CompareChart.openCompareMode"));
            }
        } else {
            this.compateChartButton.setText(ResManager.getText("CompareChart.openCompareMode"));
        }
    }

    public void addCode(String code) {
        currenCodeSet.add(code);
    }

    public void removeCode(String code) {
        currenCodeSet.remove(code);
    }

    public void setCurrentCode(String newCode) {
        if (this.currentCode != newCode) {
            this.combinedPlot.getMainPlot().clearAnnotations();
            this.currentCode = newCode;
            // this.setCurrentOperate(DEFAULT_STATE);// Note: it will do no thing when it is DEFAULT_STATE before
        }
    }

    public void clearOperateValue() {
        this.currentSel = -1;
        this.verticalAxisTraceValue = -1;
        this.isSelectedRecordFixed = false;

        if (isChartMode(NORMAL_MODE)) {
            List plots = this.combinedPlot.getSubplots();
            for (int i = 0; i < plots.size(); i++) {
                ETXYPlot subPlot = (ETXYPlot) plots.get(i);
                subPlot.setDomainCrosshairValue(0);
                subPlot.setRangeCrosshairValue(0);
                if (isOperate(VALUE_CURSOR_SELECTED)) {
                    if (i == 0) {
                        subPlot.setDomainCrosshairVisible(true);
                        subPlot.setRangeCrosshairVisible(true);
                        subPlot.setRangeCrosshairLabelVisible(true);
                    } else {
                        subPlot.setDomainCrosshairVisible(false);
                        subPlot.setRangeCrosshairVisible(false);
                        subPlot.setRangeCrosshairLabelVisible(false);
                    }
                }
            }
        } else if (isChartMode(COMPARISON_MODE)) {
            this.comparisonPlot.setDomainCrosshairValue(0);
            this.comparisonPlot.setRangeCrosshairValue(0);
        }
    }

    public String getCurrentCode() {
        return this.currentCode;
    }

    public boolean isChartEditable() {
        return !isOperate(VALUE_CURSOR_SELECTED) && !isOperate(RECORD_SELECTOR_SELECTED)
                && !isOperate(DRAGGED_ZOOM_IN_SELECTED);
    }

    public void setTimeIntervalBtnSelected(int btnIndex) {
        Enumeration<AbstractButton> buttonEnum = timeTypeBtnGroup.getElements();
        int i = 0;
        while (buttonEnum.hasMoreElements()) {
            AbstractButton button = buttonEnum.nextElement();
            if (i == 0) {
                button.setEnabled(false);
            } else {
                button.setEnabled(true);
            }
            if (i == btnIndex) {
                button.setSelected(true);
            } else {
                button.setSelected(false);
            }
            i++;
        }
    }

    public synchronized void Update(ChartData chartData) {
        if (Util.getDisCode(chartData.getStockStock()).equals(Util.getDisCode(this.getCurrentCode()))) {
            this.chartData = chartData;
        }
        if (isFirstUpdate == true && this.chartData != null) {
            isFirstUpdate = false;
            boolean notify = this.combinedPlot.isNotify();
            this.combinedPlot.setNotify(false);
            Map<String, ChartTIMap> chartTIMap = this.chartData.getWholeTiMap();
            ChartMainMap chartMainMap = this.chartData.getMainMap();
            if (this.compareChartController != null && this.compareChartController.isThisModel(ChartModel.COMPARE)) {
                this.compareChartController.createCodeToDataMapping(this.chartData, true);
                this.datasetForRefreshTiColor = this.compareChartController.getMainCodeOriginDataset();
                createTIDataset(chartTIMap);
            } else {
                createDataset4OHLCFromScreen(chartMainMap, chartData.getRealtime4LastRecord());
                this.datasetForRefreshTiColor = this.dataset;
                createTIDataset(chartTIMap);
            }
            this.combinedPlot.setNotify(true);
            // timer.schedule(task, 1000, 1000);
            if (!timer.isRunning()) {
                timer.start();
            }
            return;
        }
        if (this.compareChartController != null && this.compareChartController.isThisModel(ChartModel.COMPARE)) {
            if (!timer.isRunning()) {
                timer.start();
            }
            this.compareChartController.createCodeToDataMapping(chartData, false);
        }
        hasNewData = true;
    }

    public void RealyUpdate(ChartData chartData) {


        boolean notify = this.combinedPlot.isNotify();
        this.combinedPlot.setNotify(false);
        Map<String, ChartTIMap> chartTIMap = chartData.getWholeTiMap();
        ChartMainMap chartMainMap = chartData.getMainMap();
        createDataset4OHLCFromScreen(chartMainMap, chartData.getRealtime4LastRecord());
        datasetForRefreshTiColor = this.dataset;
        createTIDataset(chartTIMap);
        this.combinedPlot.setNotify(true);
    }

    public void CreateData() {
    }

    public boolean IsinComparison(String code, String field) {
        for (int i = 0; i < ComparisonList.size(); i++) {
            if (code.equalsIgnoreCase(ComparisonList.get(i).getCode())) {
                if (field == null || field.equalsIgnoreCase(ComparisonList.get(i).getField()))
                    return true;
            }
        }
        return false;
    }

    public void setField(String fid) {
        this.field = fid;
    }

    public void setContinue(boolean bCon) {
        this.bContinue = bCon;
    }

    public void setBackgroundLogoImage() {
        if (this.isTVBModel) {
            bgLogoImageDark = getImageIcon("resource/images/chart/chart_TV_dark.gif").getImage();
            bgLogoImageStandard = getImageIcon("resource/images/chart/chart_TV_standard.gif").getImage();
        } else {
            bgLogoImageDark = getImageIcon("resource/images/dark/Chart_logo.gif").getImage();
            bgLogoImageStandard = getImageIcon("resource/images/chart/Chart_logo.gif").getImage();
        }

        if (this.combinedPlot != null) {
            if (this.isTVBModel) {
				((ETXYPlot) this.combinedPlot.getMainPlot()).setLogoDynmicScaleRatio(CookieManager.getScaleRation4TV1());
            	((ETXYPlot) this.combinedPlot.getMainPlot()).setLogoFixScaleRatio(1.3);
                ((ETXYPlot) this.combinedPlot.getMainPlot()).setOrigPreferedSize(1806, 365, false);
            } else {
                ((ETXYPlot) this.combinedPlot.getMainPlot()).setLogoFixScaleRatio(1.0);
                ((ETXYPlot) this.combinedPlot.getMainPlot()).setLogoDynmicScaleRatio(1.0);
                ((ETXYPlot) this.combinedPlot.getMainPlot()).setOrigPreferedSize(723, 330, false);
            }

            if (this.dataModel4ChartConfig.isChartColorTheme(DataModel.COLOR_THEME_APP)) {
                if (ResManager.getColor() == ResManager.DARK_COLOR_STYLE) {
                    ((ETXYPlot) this.combinedPlot.getMainPlot()).setBackgroundLogoImage(bgLogoImageDark);
                } else {
                    ((ETXYPlot) this.combinedPlot.getMainPlot()).setBackgroundLogoImage(bgLogoImageStandard);
                }
            } else if (this.dataModel4ChartConfig.isChartColorTheme(DataModel.COLOR_THEME_DARK)) {
                ((ETXYPlot) this.combinedPlot.getMainPlot()).setBackgroundLogoImage(bgLogoImageDark);
            } else {
                ((ETXYPlot) this.combinedPlot.getMainPlot()).setBackgroundLogoImage(bgLogoImageStandard);
            }
        }
    }

    public void setRatio(double ratio, double xRatio, double yRatio) {
   
        Font oldFont = ResManager.getFont("TVBChartYearFont");
        Font newFont = new Font(oldFont.getFamily(), oldFont.getStyle(), (int) (oldFont.getSize() * TableLayout.ratio));
        for (int i = 0; i < MarkerSet.size(); i++) {
            Iterator<Marker> it = MarkerSet.iterator();
            while (it.hasNext()) {
                Marker originalEnd = it.next();
                if (this.isTVBModel) {
                	originalEnd.setLabelFont(newFont);
                }else{
                	//originalEnd.setLabelFont(newFont);
                	originalEnd.setLabelFont(this.plotTipFont);
                }
                
            }
        }
    }

    public void setEnableMainTiForCompareChart(boolean b) {
        if (b) {
            for (int i = 0; i < backupMainTiNoList.size(); i++) {
                if (i == 0)
                    this.chartPanelConfig.setMainTI1(backupMainTiNoList.get(i));
                if (i == 1)
                    this.chartPanelConfig.setMainTI2(backupMainTiNoList.get(i));
                if (i == 2)
                    this.chartPanelConfig.setMainTI3(backupMainTiNoList.get(i));
            }
            this.parent.syncChartPanelConfig(this, getChartConfig());
        } else {
            this.backupMainTiNoList.clear();
            this.backupMainTiNoList.addAll(this.mainTiList);
            this.mainTiList.clear();
            this.MainTiList.clear();
            this.index2TIsMap.remove(0);
        }
        this.technicalAnalyserSelectPane.setEnableMainTi(b);
    }

    public IQCompareChartController getCompareChartController() {
        return compareChartController;
    }

    public String changeToDailyChartIfMinChart() {
        if (this.isChartType(TYPE_DAILY) || this.isChartType(TYPE_WEEKLY) || this.isChartType(TYPE_MONTHLY)) {
            return this.chartType;
        }
        this.buttonDaily.setSelected(true);
        cleardata();
        setChartType(TYPE_DAILY);
        parent.ChangeChartType("I100");
        return this.chartType;
    }

    public DataModel getDataModel() {
        return this.dataModel4ChartConfig;
    }

    public void stopRequest() {
        if (MainTiList.size() > 0)
            CommandController.getInstance().unsubscribeTI(currentCode, field, MainTiList, this.parent);
        if (AddTiList.size() > 0)
            CommandController.getInstance().unsubscribeTI(currentCode, field, AddTiList, parent);
        CommandController.getInstance().unsubscribeChart(new Vector<String>(currenCodeSet),
                                                         new Vector<String>(fieldSet), this.parent);
    }

    public void clearCompareChart() {
        if (this.compareChartController != null && this.compareChartController.isThisModel(ChartModel.COMPARE)) {
            this.compareChartController.changChartModel(bodyPane, this.chartInfoPane, tableLayout,
                                                        this.compateChartButton);
        }
    }

    public void clearCurrCode() {
        this.currentCode = "";
        this.currenCodeSet.clear();
    }

    public void initScrollBarLocation() {
        this.scrollBar.setValue(this.scrollBar.getMaximum());
    }
}
