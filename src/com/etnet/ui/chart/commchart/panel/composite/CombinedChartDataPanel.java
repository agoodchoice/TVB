package com.etnet.ui.chart.commchart.panel.composite;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.awt.Paint;
import java.awt.Stroke;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.Timer;
import java.util.TimerTask;
import java.util.Vector;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.swing.ImageIcon;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.AxisSpace;
import org.jfree.chart.axis.DateTickUnit;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.event.ChartProgressEvent;
import org.jfree.chart.event.ChartProgressListener;
import org.jfree.chart.plot.DatasetRenderingOrder;
import org.jfree.chart.plot.ETCombinedDomainXYPlot;
import org.jfree.chart.plot.ETXYPlot;
import org.jfree.chart.plot.Marker;
import org.jfree.chart.plot.ValueMarker;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.EtXYAreaRenderer2;
import org.jfree.chart.renderer.xy.StandardXYItemRenderer;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.data.xy.DefaultHighLowDataset;
import org.jfree.ui.Layer;
import org.jfree.ui.RectangleInsets;

import com.etnet.client.IQClient;
import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.network.Sender;
import com.etnet.network.http.HTTPConnectController.ReqTypeOfChart;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainMap;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.ChartColorConfig;
import com.etnet.ui.chart.ETChartPanel;
import com.etnet.ui.chart.ETChartUtil;

import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.chart.TiParameterPanel;
import com.etnet.ui.chart.commchart.bean.ChartDataUtil;
import com.etnet.ui.chart.commchart.bean.ChartField;
import com.etnet.ui.chart.commchart.bean.ChartMainDataInfo;
import com.etnet.ui.chart.commchart.bean.MainChartDataAccess;
import com.etnet.ui.chart.commchart.common.IncludedTimeLine;
import com.etnet.ui.chart.commchart.panel.AbstractChartGUI;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.chart.commchart.panel.ITransMsgToOuterScreen;
import com.etnet.ui.chart.commchart.panel.UpdateChartScreen;
import com.etnet.ui.chart.commchart.panel.composite.action.ChartMouseListener;
import com.etnet.ui.chart.commchart.panel.composite.action.ChartMouseMotionListener;
import com.etnet.ui.chart.commchart.panel.composite.action.ChartMouseWheelListener;
import com.etnet.ui.chart.commchart.panel.composite.bean.EditorToolInfo;
import com.etnet.ui.chart.commchart.panel.composite.bean.TIDataAccess;
import com.etnet.ui.chart.commchart.panel.composite.components.CustomizationDateAxis;
import com.etnet.ui.chart.commchart.panel.composite.components.ETDateAxis;
import com.etnet.ui.chart.commchart.panel.composite.components.ETNumberAxis;
import com.etnet.ui.chart.commchart.panel.composite.components.dateAxisHandler.AbstractDateAxisHandler.Language;
import com.etnet.ui.chart.commchart.panel.composite.iface.IChartAction;
import com.etnet.ui.chart.drawtools.StyleBean;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.chart.resource.DataModel.ETChartPanelConfig;
import com.etnet.ui.cookie.CookieManager;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;

public class CombinedChartDataPanel extends AbstractChartGUI {

    private static final long serialVersionUID = 1L;
    protected MainChartDataAccess mainChartDataAccess;
    protected TIDataAccess tiDataAcess;
    protected boolean bInTask;
    protected boolean hasNewData = true;
    private Timer refreshTimer = new Timer();
    private TimerTask task;
    private Set<String> fieldSet = new HashSet<String>();
    private String code;
    protected String currentChartModel = "";
    private Map<Integer, List<String>> tiPositionInPlotMap = Collections
            .synchronizedMap(new HashMap<Integer, List<String>>());
    private Vector<String> requestCodeVector = new Vector<String>();
    private Vector<String> checkDataCodeVector = new Vector<String>();
    protected UpdateChartScreen updateChartScreen;
    protected ArrayList<String> mainTiList = new ArrayList<String>();
    protected ArrayList<String> secondTiList = new ArrayList<String>();
    private boolean isHaveNewData = false;
    protected boolean isNeedStop = true;
    protected int mouseOperationType = -1;
    private int currentInfoIndex = -1;
    protected Map<String, ChartData> codeToChartDataMap = new Hashtable<String, ChartData>();
    ETCombinedDomainXYPlot currentcombinedPlot;
    protected Map<String, Boolean> httpFlagMap = new HashMap<String, Boolean>();
    private Font lableFont;
    private ETChartPanelConfig chartPanelConfig;
    protected String currChartGridLines;
    protected boolean currChartGridSelectedState;
    protected ExecutorService threadPool = Executors.newCachedThreadPool();
    public boolean isTVB = false;
    //public boolean isTVB_V3 = false;

    private AxisSpace domainSpace = new AxisSpace();
    private Image bgLogoImageDark = null;
    private Image bgLogoImageStandard = null;
    private String shapeType;
    private IChartAction chartAction;
    private DataModel model;
    public static final float default_stroker_size = 1f;
    private EditorToolInfo edtiorToolInfo = new EditorToolInfo();
    
    private boolean isTodayOnly = false;
    private boolean isLargeFontOnRangeAxis = false;
    

	long refreshHttpForxDataTime = 1; 
    //private Stroke backupStroke = null;
	int axisOffset = Parameters.axisOffset; 
	boolean isAxisOffsetStatus = true;
	ITransMsgToOuterScreen outerScreen = null;
	public static final String daily_2_fid = StaticConst.DAILY_LAST2_FID;
	public static final String HttpCalcFlag = "HttpCalcFlag";
	
	public Double getSmaPrice(String tiName) {
		Double retVal = null;
		if(tiDataAcess != null) {
			retVal = tiDataAcess.getSmaPrice(tiName);
		}
		return retVal;
	}
	
    public void zoomRangAix(final int zoomStyle) {
    	currentcombinedPlot.zoomRangAix(zoomStyle);
    	refresh();
    }
    
	public void setAxisOffsetStatus(boolean isAxisOffsetStatus) {
		if(this.isAxisOffsetStatus != isAxisOffsetStatus) {
			this.isAxisOffsetStatus = isAxisOffsetStatus;
			this.updateAxisOffset();
			refresh();
		}
	}
	
    public void changeShortcutPara(boolean isTodayOnly, boolean isLargeFontOnRangeAxis) {
    	boolean isNeedFresh = true;
    	changeShortcutPara(isTodayOnly, isLargeFontOnRangeAxis, isNeedFresh);
    }
    
    public void changeShortcutPara(boolean isTodayOnly, boolean isLargeFontOnRangeAxis, boolean isNeedFresh) {
    	this.currentcombinedPlot.setLargeFontOnRangeAxis(isLargeFontOnRangeAxis);
    	if(this.isLargeFontOnRangeAxis != isLargeFontOnRangeAxis) {
    		this.isLargeFontOnRangeAxis = isLargeFontOnRangeAxis;
        	List list = this.currentcombinedPlot.getSubplots();
        	int n = 0;
        	if(list != null){
        		n = list.size();
        	}
        	
            for (int i = 0; i < n; i++) {
                XYPlot plot = (XYPlot) list.get(i);
                ValueAxis axis = plot.getRangeAxis();
                if(axis instanceof ETNumberAxis){
                	ETNumberAxis etAxis = (ETNumberAxis)axis;
                	etAxis.setLargeFont(isLargeFontOnRangeAxis);
                	// this.currentcombinedPlot.setFixedRangeVlue();
                }
            }

    		this.setFont();
    		this.invalidate();
    		if(isNeedFresh){
    			refresh();
    		}
    	}
    	
    	if(this.isTodayOnly != isTodayOnly) {
    		this.isTodayOnly = isTodayOnly;
    		if(isNeedFresh) {
    			this.changeTimeType(this.timeType);
    		}
    	}
    }

    public void setActive(boolean isActive) {
    	refreshHttpForxDataTime = 1;
        super.setActive(isActive);

	    if(DataLoadScreen.isFOREX(code)) {
	    	if(this.isActive) {
	    		//this.sendRequest();
	    	}
	    }
    }

    
    public CombinedChartDataPanel(IChartAction chartAction, ITransMsgToOuterScreen outerScreen, boolean isTV3_Mode) {
        super(false, isTV3_Mode);
        //this.isTV_Mode3 = isTV3_Mode;
        this.outerScreen = outerScreen;
        ((ETXYPlot) this.combinedPlot.getMainPlot()).setDrawValueAxisTip(true);
        this.chartAction = chartAction;
        codeToChartDataMap.clear();
        initData();
        initRefreshTimer();
        initChartPanelAction(outerScreen);
        
    	StyleBean style = StyleBean.getDrawCfg(ResManager.Animation_Time_Key, ResManager.DARK_COLOR_STYLE);
    	if(style != null) {
    		//style = new StyleBean(ResManager.Animation_Time_Key, animotionTime);
    		// setAnimotionTime(style.width);
    		int animotionTime = style.width;
    		ani1.setAniTime(animotionTime );
    	}
    }
    
    public CombinedChartDataPanel(IChartAction chartAction, ITransMsgToOuterScreen outerScreen) {
    	this(chartAction, outerScreen, false);
    }

    private void initChartPanelAction(ITransMsgToOuterScreen outerScreen) {
        super.removeOrigMouseListeners();
        ChartMouseListener mouseListener = new ChartMouseListener(this, outerScreen, this.isTV_Mode3);
        ChartMouseMotionListener mouseMotionListener = new ChartMouseMotionListener(this, outerScreen, this.isTV_Mode3); // outerScreen is in need
        ChartMouseWheelListener mouseWheelListener = new ChartMouseWheelListener(this);
        super.chartPanel.addMouseListener(mouseListener);
        super.chartPanel.addMouseWheelListener(mouseWheelListener);
        super.chartPanel.addMouseMotionListener(mouseMotionListener);
    }

    public void initData() {
        chartPanel.getChart().setTitle(" ");
        updateChartScreen = new UpdateChartScreen(this);
        mainChartDataAccess = new MainChartDataAccess(this);
        tiDataAcess = new TIDataAccess(colorConfig, this.isTV_Mode3);
        currentcombinedPlot = super.combinedPlot;
        chartPanel.setDataAccess(tiDataAcess);
        tiDataAcess.setCombinedPlot(combinedPlot);
        ((ETXYPlot) this.combinedPlot.getMainPlot()).setYPostion(12);
        ((ETXYPlot) this.combinedPlot.getMainPlot()).setLogoFixScaleRatio(1.3);
        super.visibleRangeModel.getScrollBarModel().addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent e) {
                fireVisibleRangeChanged(false, currentcombinedPlot);
            }
        });
    }

    
    public synchronized void refreshHttpForxData() { 
		if (this.code == null) {
	        return;
	    }
    
	    if(DataLoadScreen.isFOREX(code)){
	    	if(this.isActive) {

	    		refreshHttpForxDataTime += 1;
	    	}
	    	
	    	if(refreshHttpForxDataTime % 30 == 0) {
	    		this.sendRequest();
	    		
	    	}
	    }
    }
    
    private void initRefreshTimer() {
        task = new TimerTask() {
            public void run() {
            	refreshHttpForxData();
            	
                if (isHaveNewData && !isNeedStop) {
                    isHaveNewData = false;
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                        	refresh();
                        }
                    });
                    
                }
            }
        };
        this.refreshTimer.schedule(this.task, 1000, 1000);
    }

    public EditorToolInfo getEdtiorToolInfo() {
    	return edtiorToolInfo;
        // return edtiorToolInfo.copy();
    }

    public void setEdtiorToolInfo(EditorToolInfo edtiorToolInfo) {
        this.edtiorToolInfo = edtiorToolInfo;
    }

    
    public synchronized void refresh() {
        this.mainChartDataAccess.createMainDataset(this.codeToChartDataMap);
        this.tiDataAcess.createTiDataset(this.codeToChartDataMap, this.code);
        super.repaintChart();
        
        
        if(DataLoadScreen.isFOREX(code)) {
        	hasNewData = true;	
        }
         
    }

    public void setDataset(Map<String, ChartMainDataInfo> codeToMainDataInfoMap) {
        if (this.requestCodeVector.size() == 0) {
            return;
        }
        ChartMainDataInfo dataInfo = codeToMainDataInfoMap.get(this.requestCodeVector.get(0));
        if (dataInfo == null) {
            return;
        }
        Double maxValue = dataInfo.getDatasetMax();
        this.dataset = dataInfo.getPriceDataset();
        this.tiDataAcess.setDataset(this.dataset);
        this.chartPanel.setDataset(this.dataset);
        this.domainAxisDate.setDataset(this.dataset);
        this.combinedPlot.getMainPlot().setDataset(this.dataset);
        
        String code = this.requestCodeVector.get(0);
        setNumberAxisFormat((NumberAxis) this.combinedPlot.getMainPlot().getRangeAxis(), maxValue, code);
        
        //TimeZone zone = ETChartUtil.getTimeZone(code);
        
        
        
        
    	boolean daily_mode = false;
    	if(IChart.TIME_TYPE_DAILY.equalsIgnoreCase(timeType)
    			|| IChart.TIME_TYPE_WEEKLY.equalsIgnoreCase(timeType)
    			|| IChart.TIME_TYPE_MONTHLY.equalsIgnoreCase(timeType)) {
    		daily_mode = true;
    	}
    	TimeZone zone = ETChartUtil.getTimeZone(code, daily_mode);
    	
    	
        ((CustomizationDateAxis) this.domainAxisDate).setTimeZone(zone);
        ((ETXYPlot) this.combinedPlot.getMainPlot()).setTimeZone(zone);

        if (dataInfo.getUpdateFlag()) {
            if (this.mouseOperationType == CombinedToolMenuPanel.RECORD_SELECTOR
                    || this.mouseOperationType == CombinedToolMenuPanel.VALUE_CURSOR) {
                this.refreshChartInfo(this.currentInfoIndex);
            } else {
                this.refreshChartInfo(-1);
            }
            return;
        }
        
        int totalItemCount = 0;
        if (this.dataset != null) {
            totalItemCount = this.dataset.getItemCount(0);
            DefaultHighLowDataset hlDataset = (DefaultHighLowDataset) this.dataset;
            List<Date> existedTimeList = new ArrayList<Date>(totalItemCount);
            for (int i = 0; i < totalItemCount; i++) {
            	Date date = hlDataset.getXDate(0, i);

                existedTimeList.add(date);
            }
            
            ((CustomizationDateAxis) this.domainAxisDate).setTimeList(existedTimeList);
            
            
            IncludedTimeLine timeline = ChartDataUtil.createIncludedTimeLine(this.timeType, existedTimeList);
            DateTickUnit dateTickUnit = ChartDataUtil.createDateTickUnit(this.timeType, timeline, 10);
            super.domainAxisDate.setTimeline(timeline);
            if (totalItemCount <= super.visibleRangeModel.getMinimumVisibleCount()) {
                super.domainAxisDate.setTickUnit(dateTickUnit);
                fireVisibleRangeChanged(dataInfo.getUpdateFlag(), super.combinedPlot);
            }
            super.visibleRangeModel.setRealTotal(this.dataset.getItemCount(0));
        }
        if (this.mouseOperationType == CombinedToolMenuPanel.RECORD_SELECTOR) {
            this.refreshChartInfo(this.currentInfoIndex);
        } else {
            this.refreshChartInfo(-1);
        }
    }

    public void active() {
    	if(DataLoadScreen.isFOREX(code)) {
    		sendRequest();
    		refreshHttpForxDataTime = 1;
    	}
    }
    
    public void sendRequest() {
        if (this.code == null) {
            return;
        }
        this.isNeedStop = false;
        sendRequestForMainChart();
        sendTiRequest();
    }

    private Object[] getFieldByCodeType(String code) {
    	// code.startsWith("FOREX.")  || IChart.forexList.contains(code)
        Object fid[] = new Object[2];
        if (Util.validateCode(code) || StaticDataController.isAShareCode(code)) {
            fid[0] = ChartField.getCompositeChartField(timeType, IChart.CHART_TYPE_STOCK, isTodayOnly);
            fid[1] = ReqTypeOfChart.Stock;
        } else if (IndexFutureUtil.containDisplayCodeOrRealCode(code) || DataLoadScreen.isFOREX(code)) {
            IndexFutStruct struct = IndexFutureUtil.displayCode2IndexFutStruct(IndexFutureUtil
                    .realCode2DisplayCode(code));
            if (DataLoadScreen.isFOREX(code)) {
                fid[0] = ChartField.getCompositeChartField(timeType, IChart.CHART_TYPE_STOCK, isTodayOnly);
                fid[1] = ReqTypeOfChart.Forex;
            } else if (struct != null &&  (struct.getType() == 1 || struct.getType() == 3)) {
                fid[0] = ChartField.getCompositeChartField(timeType, IChart.CHART_TYPE_FUTURE, isTodayOnly);
                fid[1] = ReqTypeOfChart.Future;
            } else {
                fid[0] = ChartField.getCompositeChartField(timeType, IChart.CHART_TYPE_INDEX, isTodayOnly);
                fid[1] = ReqTypeOfChart.Index;
            }
        }
        return fid;
    }

    private void clearMianTi(XYPlot subplot) {
        for (int j = 1; j < subplot.getDatasetCount(); j++) {
            subplot.setDataset(j, null);
        }
        this.repaintChart();
    }

    private void clearSecondTi() {
        for (int i = 1; i < this.currentcombinedPlot.getSubplots().size(); i++) {
            XYPlot subplot = (XYPlot) this.currentcombinedPlot.getSubplots().get(i);
            if (subplot != null) {
                for (int j = 0; j < subplot.getDatasetCount(); j++) {
                    subplot.setDataset(j, null);
                }
            }
        }
        this.repaintChart();
    }

    private void stopTiRequest(String oldCode, List<String> oldTiList, boolean isMainTi, boolean isClearTi) {
        if (oldCode == null || oldCode.equals("")) {
            return;
        }
        if (oldTiList != null && oldTiList.size() > 0 && this.timeType != null) {
            String field = (String) getFieldByCodeType(oldCode)[0];
            if (field != null) {
                IQClient.commandController.unsubscribeTI(oldCode, field, oldTiList, updateChartScreen);
            } else {
                System.err.println(oldCode + " can't get related field!");
                return;
            }
            if (!isClearTi) {
                return;
            }
            if (isMainTi) {
                this.clearMianTi(this.currentcombinedPlot.getMainPlot());
                if (IChart.CHART_MODEL_TVB_COMPARE.equals(this.currentChartModel)
                        && this.currentcombinedPlot.getSubplots().size() == 2) {
                    this.clearMianTi((XYPlot) this.currentcombinedPlot.getSubplots().get(1));
                }
            } else {
                this.clearSecondTi();
            }
        }
    }

    private synchronized void sendTiRequest(String newCode, final List<String> newTiList) {
        if (newCode == null || newCode.equals("")) {
            return;
        }
        final String field = (String) getFieldByCodeType(newCode)[0];
        if (field == null) {
            System.err.println(newCode + "can't get field");
            return;
        }
        if (newTiList.size() > 0) {
            IQClient.commandController.subscribeTI(newCode, field, newTiList, updateChartScreen);
        }
    }

    private synchronized void sendRequestForMainChart() {
        fieldSet.clear();
        if (requestCodeVector != null && requestCodeVector.size() > 0) {
            final Vector<String> codeVector = new Vector<String>();
            final Vector<String> fidVector = new Vector<String>();
            final Vector<String> fidVector_2Days = new Vector<String>();
            // when network very slow, submit request too many. update data need to check current field
            for (int i = 0; i < requestCodeVector.size(); i++) {
                Object[] obj = getFieldByCodeType(requestCodeVector.get(i));
                String fid = (String) obj[0];
                if (fid != null) {
                    fieldSet.add(fid);
                }
            }

            Thread t = new Thread(new Runnable() {
                public void run() {
                    for (int i = 0; i < requestCodeVector.size(); i++) {
                        if (requestCodeVector.get(i).equals("")) {
                            continue;
                        }
                        codeVector.add(requestCodeVector.get(i));
                        Object[] obj = getFieldByCodeType(requestCodeVector.get(i));
                        String fid = (String) obj[0];
                        ReqTypeOfChart reqTypeOfChart = (ReqTypeOfChart) obj[1];
                        if (fid != null && reqTypeOfChart != null) {
                            fieldSet.add(fid);
                            fidVector.add(fid);
                            boolean forceSendHttpRequest = false;
                            if(code != null) {
	                            if(DataLoadScreen.isFOREX(code)){
	                            	forceSendHttpRequest = true;
	                            	fieldSet.add(daily_2_fid);
	                            	fidVector_2Days.add(daily_2_fid);
	                            }
                            }
							
							if(fidVector_2Days.size() > 0) {
	                            IQClient.commandController.subscribeChart(codeVector, fidVector_2Days, updateChartScreen,
	                                    reqTypeOfChart, Sender.COMMAND_ADD_BOTH, forceSendHttpRequest);							
							}
							
                            IQClient.commandController.subscribeChart(codeVector, fidVector, updateChartScreen,
                                                                      reqTypeOfChart, Sender.COMMAND_ADD_BOTH, forceSendHttpRequest);
                            

                            
                        } else {
                            System.err.println(requestCodeVector.get(i) + " can't get related field!");
                        }
                        codeVector.clear();
                        fidVector.clear();
                    }
                }
            });
            t.start();
        }
    }

    public void stopSendRequest() {
        if (requestCodeVector == null || this.fieldSet == null || requestCodeVector.size() == 0) {
            return;
        }
        isNeedStop = true;
        IQClient.commandController.unsubscribeChart(requestCodeVector, new Vector<String>(this.fieldSet),
                                                    updateChartScreen);
        this.stopTiRequest();
    }

    // default value = 1s
    public static final DrawRangeAnimotion ani1 = new DrawRangeAnimotion(0, 0.999, 1000);
    
    public static void setAnimotionTime(int animotionTime) {

    	ani1.setAniTime(animotionTime );
    	
    	StyleBean style = StyleBean.getDrawCfg(ResManager.Animation_Time_Key, ResManager.DARK_COLOR_STYLE);
    	if(style == null) {
    		style = new StyleBean(ResManager.Animation_Time_Key, animotionTime);
    	}
    	style.width = animotionTime;
    	// StyleBean.saveSteyle(style);
    }
    
	public static EtXYAreaRenderer2 getRenderer2(JFreeChart chart) {
		EtXYAreaRenderer2 renderer = null; 
		ETCombinedDomainXYPlot plot = (ETCombinedDomainXYPlot) chart.getPlot();
		plot.setBackgroundPaint(new Color(15,40,88));
		XYItemRenderer xYItemRenderer = plot.getMainPlot().getRenderer();
		if(xYItemRenderer instanceof EtXYAreaRenderer2){
			renderer = (EtXYAreaRenderer2) plot.getMainPlot().getRenderer();
		}
		return renderer;
	}

	public synchronized void calculateChange() {
		
        if (this.requestCodeVector.size() == 0 || this.codeToChartDataMap.get(this.requestCodeVector.get(0)) == null) {
            return;
        }
	
		if (codeToChartDataMap.size() > 1) {
			
			// System.err.println("----this.requestCodeVector.get(0)= " + this.requestCodeVector.get(0)
			// 	+ ", this.fieldSet=" + this.fieldSet);
			
//			ChartData chartData_normal = this.codeToChartDataMap.get(this.requestCodeVector.get(0));
			ChartData chartData_2days = this.codeToChartDataMap.get(this.requestCodeVector.get(0) + "_" + daily_2_fid);
			// D_ChartFormatter.isDailyChart（）
			
//			if(chartData_normal != null){
//				String[] latestTwoDate_normal  = chartData_normal.getLatestTwoDate();
//				if(latestTwoDate_normal != null) {
//					String lastone = latestTwoDate_normal[0];
//					Double last = chartData_normal.getMainMap().getStruct(latestTwoDate_normal[1]).getClose();
//					
//				}
//			}


					
			if(chartData_2days != null) {
//				String[] latestTwoDate_normal  = chartData_normal.getLatestTwoDate();
				
				
				String[] latestTwoDate_2days  = chartData_2days.getLatestTwoDate();
				
				if( latestTwoDate_2days != null) {
//					ChartMainMap chartMainMap_normal =  chartData_normal.getMainMap();
//					ChartMainMap chartMainMap_2days =  chartData_2days.getMainMap();
					//ChartMainStruct
					
					Double last = chartData_2days.getMainMap().getStruct(latestTwoDate_2days[1]).getClose();
					Double pre_last = null;
					if(chartData_2days.getMainMap().getStruct(latestTwoDate_2days[0]) != null) {
						pre_last = chartData_2days.getMainMap().getStruct(latestTwoDate_2days[0]).getClose();
					}
					
					
					Double change = null;
					Double change_precent = null;
					if(last != null && pre_last != null) {
						change = last - pre_last;
						if(pre_last != 0.0d) {
							change_precent = change / pre_last;
						}
					}
					
					QuoteStruct quoteStruct = new QuoteStruct(code);
					QuoteQueue quoteQueue = new QuoteQueue();
					String code = this.requestCodeVector.get(0);
					if(last != null && pre_last != null ) {
						String fid = "";
						Double value = null;
						boolean isSnapshot = true;
				        
				        Map<String, Object> fieldValueMap = quoteStruct.getFieldValueMap();
				        fieldValueMap.put(ResManager.getFieldID("D_Close"), pre_last);
						fieldValueMap.put(ResManager.getFieldID("QOD_Nominal"), last);
						fieldValueMap.put(StaticConst.DAILY_LAST2_FID, Boolean.TRUE);
						
						if(change != null) {
							fieldValueMap.put(ResManager.getFieldID("QOD_Change"), change);
						}
						if(change_precent != null) {
							fieldValueMap.put(ResManager.getFieldID("QOD_%Change"), change_precent * 100);
						}
					}
					
					chartAction.synQuoteDatawithChart(quoteStruct);
				}
			}
			
			
		}
	}
	
	public void update(final ChartData chartData) {
		
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
            	update_inSwingThread(chartData);
            }
        });
	}
	
	public void printlast2Close(ChartData chartData) {
		String[] latestTwoDate_normal  = chartData.getLatestTwoDate();
		if(latestTwoDate_normal != null) {
			String last_pre = latestTwoDate_normal[0];
			String last = latestTwoDate_normal[1];
			
			Double last_pre_price = chartData.getMainMap().getStruct(last_pre).getClose();
			
			Double last_price = chartData.getMainMap().getStruct(last).getClose();
			
			System.err.println("last_pre = " + last_pre + ", last_pre_price=" + last_pre_price
					+ ", last=" + last +", last_price=" + last_price);
		}

	}
    public void update_inSwingThread(ChartData chartData) {
    
        if (checkDataCodeVector.contains(chartData.getStockStock())) {
        	String fid = chartData.getFieldID();

            if (codeToChartDataMap.size() == 0) {
            	if(daily_2_fid.equalsIgnoreCase(fid)) {
            		codeToChartDataMap.put(chartData.getStockStock() + "_" + fid, chartData);
            	} else {
            		codeToChartDataMap.put(chartData.getStockStock(), chartData);
            	}
                // chartPanel.getChart().setBackgroundPaint(Color.lightGray);
                //chartPanel.getChart().setBackgroundPaint(new Color(15,40,88));
                // chartPanel.getChart().setBackgroundPaint(Color.RED);
                this.refresh();
                super.repaintChart();
                if(chartData.IsCurrentUpdateFromHTTP()) {
                	if(getRenderer2(chartPanel.getChart()) != null) { 
                		startAnimotion(chartPanel.getChart(), ani1);
                	}
                }
            } else {
            	if(daily_2_fid.equalsIgnoreCase(fid)) {
            		codeToChartDataMap.put(chartData.getStockStock() + "_" + fid, chartData);
            	} else {
            		codeToChartDataMap.put(chartData.getStockStock() , chartData);
            	}
            	
                if (chartData.getStockStock().equals(requestCodeVector.get(0))) {
                }
                isHaveNewData = true;
            }
            
            if(DataLoadScreen.isFOREX(chartData.getStockStock())) {
            	 calculateChange();
            }
            
        }
    }
    
    public synchronized void refreshAnimotion() {
    	if(getRenderer2(chartPanel.getChart()) != null) {
            this.refresh();
            super.repaintChart();
    		startAnimotion(chartPanel.getChart(), ani1);
    	}
    }
    
	public void startAnimotion(final JFreeChart chart, final DrawRangeAnimotion ani1) {
		ani1.reset();
		chart.addProgressListener(new ChartProgressListener() {
			public void chartProgress(ChartProgressEvent event) {
				long curTime = System.currentTimeMillis();
				chart.setNotify(false);
				ani1.update(chart, curTime);
				chart.setNotify(true);
				if (ani1.isFinished(chart, curTime)) {
					chart.removeProgressListener(this);
				}
			}
		});
		ani1.update(chart, System.currentTimeMillis());
	}
	
	static interface IChartAnimotion {
		void update(JFreeChart chart, long curTime);
		boolean isFinished(JFreeChart chart, long curTime);
		void reset();
	}
	
	static class DrawRangeAnimotion implements IChartAnimotion {
		long beginTime = -1;
		double[] aniRange;
		long aniTime;
		
		public void setAniTime(long aniTime) {
			this.aniTime = aniTime;
		}
		
		public DrawRangeAnimotion(double startCnt, double endCnt, long time) {
			this.aniRange = new double[]{startCnt, endCnt};
			this.aniTime = time;
		}

		
		public void update(JFreeChart chart, long curTime) {
			if (beginTime > 0 && isFinished(chart, curTime)) {
				return;
			}
			
			XYPlot plot = (XYPlot) chart.getPlot();
			EtXYAreaRenderer2 renderer = getRenderer2(chart); //(EtXYAreaRenderer2) plot.getRenderer();
			if(renderer != null) {
				if (beginTime < 0) {
					beginTime = curTime;
					renderer.setRenderRange(new double[]{aniRange[0], aniRange[0]});
				} else {
					double[] r = renderer.getRenderRange();
					if (r != null && r[1] > aniRange[1]) {
						renderer.setRenderRange(null);
						return;
					} else {
						r[1] = aniRange[0] + (aniRange[1] - aniRange[0]) / aniTime * (curTime - beginTime);
						renderer.setRenderRange(r);
					}
				}
			}
		}
		
		public void reset() {
			beginTime = -1;
		}
		
		public boolean isFinished(JFreeChart chart, long curTime) {
			boolean retVal  = true;
			XYPlot plot = (XYPlot) chart.getPlot();
			EtXYAreaRenderer2 renderer = getRenderer2(chart);// (EtXYAreaRenderer2) plot.getRenderer();
			if(renderer != null) {
				retVal = renderer.getRenderRange() == null;
			}
			return retVal;
		}
	}
	
    public synchronized void clearData() {
    	refreshHttpForxDataTime = 1;
    	
        if (code == null || code == "") {
            return;
        }
        httpFlagMap.clear();
        super.clearData();
        this.dataset = null;
        codeToChartDataMap.clear();
        refreshChartInfo(-1);
        this.currentInfoIndex = -1;
        visibleRangeModel.clearProperties();
        this.tiDataAcess.cleardata();
        this.mainChartDataAccess.cleardata();
        for (int i = 0; i < this.combinedPlot.getSubplots().size(); i++) {
            XYPlot subplot = (XYPlot) this.combinedPlot.getSubplots().get(i);
            if (subplot != null) {
                subplot.clearAnnotations();
            }
        }
		// fix the bug: forx will clearData every 15s.  when we change code or type, then we setFxiRange = false.
        // this.currentcombinedPlot.setFixedRange(false);
        super.repaintChart();
    }

    public synchronized void changeTimeType(String timeType) {
        this.stopSendRequest();
        this.mainChartDataAccess.cleardata();
        this.clearData();
        this.currentcombinedPlot.setFixedRange(false);
        initDataAccordingToTimeType(timeType);
        this.sendRequest();
        
        outerScreen.setChartTimeType(timeType);
    }

    private void initShortCutPanelAccordingToTimeType(String timeType) {
    	boolean isTodayOnly = !ChartDataUtil.isEqualDayTimeType(timeType);
   	
    	//boolean isLargeFontOnRangeAxis = this.isLargeFontOnRangeAxis;
    	boolean isNeedFresh = false;
    	changeShortcutPara(isTodayOnly, isLargeFontOnRangeAxis, isNeedFresh);
    }
    
    private void initDataAccordingToTimeType(String timeType) {
        this.timeType = timeType;
        ((ETXYPlot) this.combinedPlot.getMainPlot())
                .setXAxisTipWithWeekDay(ChartDataUtil.isEqualDayTimeType(timeType) ? true : false);
        
//        if(DataLoadScreen.isFOREX(code)) {
//        	((ETXYPlot) this.combinedPlot.getMainPlot()).setXAxisTipWithWeekDay(false);	
//        }

        this.mainChartDataAccess.setTimeType(timeType);
        this.tiDataAcess.setTimeType(timeType);
        
        DateFormat format = ChartDataUtil.getDomainAxisDateDateFormat(timeType);
        // TimeZone tz = ETChartUtil.getTimeZone("UKX");
        // format.setTimeZone(tz);
        // this.domainAxisDate.setTimeZone(tz);
        this.domainAxisDate.setDateFormatOverride(format);
        
        ((CustomizationDateAxis) this.domainAxisDate).setChartTime(timeType);
    }

    public synchronized void changeSecCode(String code) {
    	this.refreshHttpForxDataTime = 1;
    	
        this.visibleRangeModel.getPreferedVisibleCount();
        this.stopSendRequest();
        this.clearData();
        this.currentcombinedPlot.setFixedRange(false);
        this.clearCodeList();
        this.code = code;
        httpFlagMap.put(code, false);

        this.addSendRequestCode(code);
         
        this.sendRequest();
    }

    protected void addSendRequestCode(String code) {
        this.requestCodeVector.add(code);
        this.checkDataCodeVector.add(code);
    }

    public void clearCodeList() {
        this.requestCodeVector.clear();
        this.checkDataCodeVector.clear();
    }

    public void inactive() {
    	super.inactive();
    	// super.setActive(false);
        this.stopSendRequest();
        this.clearData();
    }

    public Set<String> getFieldSet() {
        return this.fieldSet;
    }

    public synchronized void changeTI(List<String> mainTiList, List<String> secondTiList) {
        stopTiRequest();
        this.tiDataAcess.cleardata();
        this.mainTiList.clear();
        this.secondTiList.clear();
        this.mainTiList.addAll(mainTiList);
        this.secondTiList.addAll(secondTiList);
        setTI(true);
        sendTiRequest();
        // do not remove this line, because we can add or remove one TI( or subTI plot). 
        setAxisOffset(this.axisOffset);
    }
    
    private void setTI(boolean isNewTICombinedPlot) {
        if (!IChart.CHART_MODEL_TVB_COMPARE.equals(this.currentChartModel) && isNewTICombinedPlot) {
            Color gridLine2Color = model.getCurrentColorConfig().getGridlineLevel2Color();
            Color normalTextColor = model.getCurrentColorConfig().getAppNormalTextColor();
            Color bgColor = model.getCurrentColorConfig().getChartBGColor();
            super.setTiToCombinedPlot(this.currentcombinedPlot, this.secondTiList, normalTextColor, bgColor,
                                      gridLine2Color);
        }
        this.tiPositionInPlotMap.clear();
        this.tiPositionInPlotMap.put(0, mainTiList);
        for (int i = 0; i < secondTiList.size(); i++) {
            ArrayList<String> list = new ArrayList<String>();
            list.add(secondTiList.get(i));
            this.tiPositionInPlotMap.put(1 + i, list);
        }
        this.tiDataAcess.setTiMap(tiPositionInPlotMap);
        this.chartPanel.setIndex2TIsMap(tiPositionInPlotMap);
    }

    public String getShapeType() {
        return shapeType;
    }

    public void changeChartShapeType(String shapeType) {
        this.shapeType = shapeType;
        changeChartRenderer(shapeType, this.currentcombinedPlot.getMainPlot());
        super.repaintChart();
        this.setRatio(ratio, xRatio, yRatio);
    }

    private void changeChartRenderer(String shapeType, XYPlot plot) {
        if (shapeType.equalsIgnoreCase(IChart.SHAPE_TYPE_CANDLESTICK)) {
            plot.setRenderer(cmbMainCandleRenderer);
            updateDataModelChartShapeType(2);
        } else if (shapeType.equalsIgnoreCase(IChart.SHAPE_TYPE_HIGH_LOW)) {
            plot.setRenderer(cmbMainHighLowRenderer);
            updateDataModelChartShapeType(1);
        } else if (shapeType.equalsIgnoreCase(IChart.SHAPE_TYPE_LINE)) {
            if (this.isTVB) {
                BasicStroke stroke = new BasicStroke((float) (default_stroker_size * ratio));
                cmbMainLineRenderer.setSeriesStroke(0, stroke);
            }
            plot.setRenderer(cmbMainLineRenderer);
            updateDataModelChartShapeType(3);
        } else if (shapeType.equalsIgnoreCase(IChart.SHAPE_TYPE_AREA)) {
            plot.setDatasetRenderingOrder(DatasetRenderingOrder.FORWARD);
            plot.setRenderer(cmbMainAreaRenderer);
            updateDataModelChartShapeType(0);
        }
    }

    private void updateDataModelChartShapeType(int type) {
        if (this.model != null) {
            this.model.setGchartStyle1(type);
        }
    }

    public void sendTiRequest() {
        if (IChart.CHART_MODEL_TVB_COMPARE.equals(currentChartModel)) {
            for (int i = 0; i < requestCodeVector.size(); i++) {
                sendTiRequest(requestCodeVector.get(i), mainTiList);
            }
        } else {
            sendTiRequest(code, mainTiList);
            sendTiRequest(code, secondTiList);
        }
    }

    public void stopTiRequest() {
        for (int i = 0; i < this.requestCodeVector.size(); i++) {
            stopTiRequest(this.requestCodeVector.get(i), this.mainTiList, true, true);
            stopTiRequest(this.requestCodeVector.get(i), this.secondTiList, false, true);
        }
    }

    @SuppressWarnings("unchecked")
    public void changeAllPlotShapeType(String shapeType) {
        List plots = this.currentcombinedPlot.getSubplots();
        for (int i = 0; i < plots.size(); i++) {
            changeChartRenderer(shapeType, (XYPlot) plots.get(i));
            super.repaintChart();
        }
    }

    public void zoomChart(double zoomRange) {
        visibleRangeModel.zoomVisibleRange(zoomRange);
    }

    public String getTimeType() {
        return timeType;
    }

    public Vector<String> getCheckDataAllCodeVector() {
        return this.checkDataCodeVector;
    }

    public void refreshChartInfo(int i) {
        if (this.requestCodeVector.size() == 0 || this.codeToChartDataMap.get(this.requestCodeVector.get(0)) == null) {
            return;
        }
        ChartData chartData = this.codeToChartDataMap.get(this.requestCodeVector.get(0));
        chartAction.refreshOHLCValue(dataset, i, chartData.getRealtime4LastRecord(), chartData.realtime4LastRecord_long);
        
        if (dataset != null && i < this.dataset.getItemCount(0) && i >= 0) {
            double verticalAxisTraceValue = this.dataset.getXValue(0, i);
            chartPanel.setVerticalAxisTraceValue(verticalAxisTraceValue, i);
        } else if (dataset != null) {
            int itemCount = dataset.getItemCount(0);
            double verticalAxisTraceValue = this.dataset.getXValue(0, itemCount - 1);
            chartPanel.setVerticalAxisTraceValue(verticalAxisTraceValue, i);
        }
        if (currentInfoIndex != i) {
            this.chartPanel.repaint();
        }
        currentInfoIndex = i;
    }

    public int getMouseOperationType() {
        return mouseOperationType;
    }

//    public void updateRangeAxisAccrodingLevelLine() {
//    	updateRangeAxisAccrodingLevelLine(this.combinedPlot);
//    }
    
    public void updateRangeAxisAccrodingLevelLine() {
    	final ETCombinedDomainXYPlot subplot = this.combinedPlot;
    	ValueAxis rangeAxis = subplot.getRangeAxis();
    	if(rangeAxis instanceof NumberAxis) { // ETNumberAxis
    		NumberAxis axis = (NumberAxis) rangeAxis;
    		axis.configure();
    	}
    	
    	if(subplot instanceof ETCombinedDomainXYPlot) {
    		ETCombinedDomainXYPlot plot = (ETCombinedDomainXYPlot)subplot;
    		plot.setFixedRangeVlue();
    	}
    }
    
    public void setMouseOperationType(int type) {
        this.mouseOperationType = type;
        if (type == CombinedToolMenuPanel.EDITOR_CLEAR_ALL) {
            this.combinedPlot.clearAnnotations();
        	//ETCombinedDomainXYPlot plot = chartDataPanel.getCombinedPlot();
        	updateRangeAxisAccrodingLevelLine();
        }
        this.chartPanel.setMouseOperationType(type);
        clearOldOperation(this.currentcombinedPlot);
        refreshChartInfo(-1);
        if (type == CombinedToolMenuPanel.RECORD_SELECTOR) {
            this.chartPanel.setHorizontalAxisTrace(true);
        }
        super.repaintChart();
    }

    public void setCode(String code) {
        this.code = code;
        this.clearCodeList();
        this.addSendRequestCode(code);
    }

    public String getCode() {
        return code;
    }

    public ETCombinedDomainXYPlot getCombinedPlot() {
        return this.currentcombinedPlot;
    }

    public Map<String, Boolean> getHttpFlagMap() {
        return httpFlagMap;
    }

    public Vector<String> getToSendRequsetCodeVector() {
        return this.requestCodeVector;
    }

    public void moveUpPlot(int i) {
        int indexInAddedTi = i - 1;
        if (i > 1) {
            List<String> curTiList = tiPositionInPlotMap.get(i);
            tiPositionInPlotMap.put(i, tiPositionInPlotMap.get(i - 1));
            tiPositionInPlotMap.put(i - 1, curTiList);
            String curValue = this.secondTiList.get(indexInAddedTi);
            this.secondTiList.set(indexInAddedTi, this.secondTiList.get(indexInAddedTi - 1));
            this.secondTiList.set(indexInAddedTi - 1, curValue);
            chartAction.moveTiUp(indexInAddedTi);
        }
        plotChangeUpadeDataModel();
    }

    public void moveDownPlot(int i) {
        int indexInAddedTi = i - 1;
        if (i < this.combinedPlot.getSubplots().size() - 1) {
            List<String> curTiList = tiPositionInPlotMap.get(i);
            tiPositionInPlotMap.put(i, tiPositionInPlotMap.get(i + 1));
            tiPositionInPlotMap.put(i + 1, curTiList);
            String curValue = this.secondTiList.get(indexInAddedTi);
            this.secondTiList.set(indexInAddedTi, this.secondTiList.get(indexInAddedTi + 1));
            this.secondTiList.set(indexInAddedTi + 1, curValue);
            chartAction.moveTiDown(indexInAddedTi);
        }
        plotChangeUpadeDataModel();
    }

    public void removePlot(int i) {
        int indexInAddedTi = i - 1;
        String ti = secondTiList.remove(indexInAddedTi);
        if (ti != null) {
            this.chartAction.removeSecondTiByName(ti);
            setTI(false);
            ArrayList<String> removeTiList = new ArrayList<String>();
            removeTiList.add(ti);
            this.stopTiRequest(this.getCode(), removeTiList, false, false);
            clearTiAnnotation();
        }
    }

    @SuppressWarnings("unchecked")
    private void clearTiAnnotation() {
        List<XYPlot> list = this.combinedPlot.getSubplots();
        for (int i = 1; i < list.size(); i++) {
            list.get(i).clearAnnotations();
        }
        super.repaintChart();
    }

    private void plotChangeUpadeDataModel() {
        if (this.chartPanelConfig != null) {
            this.chartPanelConfig.setAddTI1(0);
            this.chartPanelConfig.setAddTI2(0);
            this.chartPanelConfig.setAddTI3(0);
            this.chartPanelConfig.setAddTI4(0);
            for (int j = 0; j < this.secondTiList.size(); j++) {
                if (j == 0)
                    this.chartPanelConfig.setAddTI1(TiParameterPanel.secondTiIdMap.get(this.secondTiList.get(j)));
                if (j == 1)
                    this.chartPanelConfig.setAddTI2(TiParameterPanel.secondTiIdMap.get(this.secondTiList.get(j)));
                if (j == 2)
                    this.chartPanelConfig.setAddTI3(TiParameterPanel.secondTiIdMap.get(this.secondTiList.get(j)));
                if (j == 3)
                    this.chartPanelConfig.setAddTI4(TiParameterPanel.secondTiIdMap.get(this.secondTiList.get(j)));
            }
        }
    }


    
    public void setTVB(boolean isTVB) {
        this.isTVB = isTVB;
        this.tiDataAcess.setTVB(isTVB);
        super.setDrawMarker(false);
        ((CustomizationDateAxis) super.domainAxisDate).openCustomization(true);
        this.combinedPlot.setShowXAxisTip(true);
        this.combinedPlot.setResizePlotOpIcon(true);
        ((ETXYPlot) combinedPlot.getMainPlot()).setOrigPreferedSize(1805, 537, false);
        super.setEndDummyItemCount(1);
        
       // setBackgroundLogoImage();
    }

    public void setBackgroundLogoImage() {
        bgLogoImageDark = getImageIcon("resource/images/chart/chart_TV_dark.gif").getImage();
        bgLogoImageStandard = getImageIcon("resource/images/chart/chart_TV_standard.gif").getImage();
        
        ETXYPlot plot = (ETXYPlot) super.combinedPlot.getMainPlot();
        
        if(this.isTVB) {
        	((ETXYPlot) this.combinedPlot.getMainPlot()).setLogoDynmicScaleRatio(CookieManager.getScaleRation4TV2());
        } 
		
        if (this.model.isChartColorTheme(DataModel.COLOR_THEME_APP)) {
            if (ResManager.getColor() == ResManager.DARK_COLOR_STYLE) {
                plot.setBackgroundLogoImage(bgLogoImageDark);
            } else {
                plot.setBackgroundLogoImage(bgLogoImageStandard);
            }
        } else if (this.model.isChartColorTheme(DataModel.COLOR_THEME_DARK)) {
            plot.setBackgroundLogoImage(bgLogoImageDark);
        } else {
            plot.setBackgroundLogoImage(bgLogoImageStandard);
        }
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

    protected void changeChartGridLine(String chartGridLines, boolean isSelected) {
        this.currChartGridLines = chartGridLines;
        this.currChartGridSelectedState = isSelected;
        if (!isSelected) {
            this.currentcombinedPlot.setDomainGridlinesVisible(false);
            this.currentcombinedPlot.setRangeGridlinesVisible(false);
            super.repaintChart();
            return;
        }
        if (IChart.CHART_GRID_LINES.equals(chartGridLines)) {
            this.currentcombinedPlot.setDomainGridlinesVisible(true);
            this.currentcombinedPlot.setRangeGridlinesVisible(true);
        } else if (IChart.CHART_HORIZONTAL_GRID_LINES.equals(chartGridLines)) {
            this.currentcombinedPlot.setDomainGridlinesVisible(false);
            this.currentcombinedPlot.setRangeGridlinesVisible(true);
        } else if (IChart.CHART_VERTICAL_GRID_LINES.equals(chartGridLines)) {
            this.currentcombinedPlot.setDomainGridlinesVisible(true);
            this.currentcombinedPlot.setRangeGridlinesVisible(false);
        }
        super.repaintChart();
    }

    public void setVisibleLengthToPref() {
        this.visibleRangeModel.setVisibleLengthToPref();
    }

    public void moveVisibleRange(int start, int end) {
        this.visibleRangeModel.moveVisibleRange(start, end);
    }

    public void moveVisibleRange(int wheelRotation) {
        this.visibleRangeModel.moveVisibleRange(wheelRotation);
    }


    public void setAxisOffset(int axisOffset) {
    	this.axisOffset = axisOffset;
    	updateAxisOffset();
    }
    
    public int getAxisOffset() {
    	return (int)(this.axisOffset* this.ratio + 0.5);
    	
    }
    
    private void updateAxisOffset() {
    	int axisOffset_final = this.axisOffset;
    	if(!this.isAxisOffsetStatus){
    		axisOffset_final = Parameters.axisOffset_none; 
    	}
        List<XYPlot> plots = combinedPlot.getSubplots();
        for (int i = 0; i < plots.size(); i++) {
			if(isTV_Mode3 ) { //* ratio
                plots.get(i).setAxisOffset(new RectangleInsets(0, 0, 0, axisOffset_final * this.ratio));
            }
        }
    }
    
    public void setCrosshairColor() {
    	List<XYPlot> plots = combinedPlot.getSubplots();
	    XYPlot firstPlot = plots.get(0);
	    Paint main_paint = firstPlot.getRangeCrosshairPaint();
	    
        for (int i = 1; i < plots.size(); i++) {
			if(isTV_Mode3 ) { //* ratio
				XYPlot subplot = plots.get(i);
				subplot.setRangeCrosshairPaint(main_paint);
                // ((ETXYPlot) this.combinedPlot.getMainPlot()).setAxisOffset(new RectangleInsets(0, 0, 0, Parameters.axisOffset));
            }
        }
    }
    
    public void synTV_showStyle(boolean isShow_TI_name_mainChart) {
    	if(this.model != null) {
    		int showStyle = this.model.getTv3ShowStyle();
    		if(isShow_TI_name_mainChart) {
    			showStyle= showStyle | ResManager.TV3_MAIN_TI_NAME;
    		} else {
    			showStyle= showStyle & (~ResManager.TV3_MAIN_TI_NAME);
    		}
    		
    		this.model.setTv3ShowStyle(showStyle);
    		//boolean isShow_TI_name_mainChart = ((showStyle & ResManager.TV3_MAIN_TI_NAME) != 0);
    	}
    }
    @SuppressWarnings("unchecked")
    public void configChartColor(DataModel model, ETChartPanelConfig chartPanelConfig) {
        this.model = model;
        // int colorTheme = model.getChartColorTheme();
        
        this.chartPanelConfig = chartPanelConfig;
        this.chartPanel.setDataModel(model);
        this.tiDataAcess.setDataModel(model);
        Color gridLine2Color = model.getCurrentColorConfig().getGridlineLevel2Color();
        Collection markersList = this.currentcombinedPlot.getMainPlot().getDomainMarkers(Layer.BACKGROUND);
        if (markersList != null) {
            Iterator<ValueMarker> markers = markersList.iterator();
            while (markers.hasNext()) {
                Marker marker = markers.next();
                marker.setPaint(gridLine2Color);
                marker.setLabelPaint(model.getCurrentColorConfig().getGridlineLevel2TextColor());
            }
        }

        ChartColorConfig chartColorConfig = model.getCurrentColorConfig();
        Color chartBackground = chartColorConfig.getChartBGColor();
        Color gridLineColor = chartColorConfig.getGridlineLevel1Color();
        Color valueCursorColor = chartColorConfig.getValueCursorColor();
        Color normalTextColor = chartColorConfig.getAppNormalTextColor();
        
        domainAxisDate.setTickLabelPaint(normalTextColor);
        
        chart.setBackgroundPaint(chartColorConfig.getAppBodyBGColor());
        
        
        
		if(!isTV_Mode3 ) {
			((ETXYPlot) combinedPlot.getMainPlot()).setValueAxisHighBgColor(new Color(19, 191, 4));
		    ((ETXYPlot) combinedPlot.getMainPlot()).setValueAxisLowBgColor(new Color(252, 57, 67));
        	((ETXYPlot) combinedPlot.getMainPlot()).setValueAxisLastBgColor(new Color(8, 159, 216));
        	
        	((ETXYPlot) combinedPlot.getMainPlot()).setTV_Mode3(this.isTV_Mode3);
		} else {
	        ((ETXYPlot) combinedPlot.getMainPlot()).setValueAxisHighBgColor(new Color(101,243,101));
	        ((ETXYPlot) combinedPlot.getMainPlot()).setValueAxisLowBgColor(new Color(255,70,70));
	        ((ETXYPlot) combinedPlot.getMainPlot()).setValueAxisLastBgColor(new Color(20,216,237));
	        
	        ((ETXYPlot) combinedPlot.getMainPlot()).setTV_Mode3(this.isTV_Mode3);
	        
	        int showStyle = this.model.getTv3ShowStyle();
	        
//			show_yaxis_Hi_mainChart_ChkBox.setSelected((showStyle & ResManager.TV3_HIGH_PRICE) != 0);
//			show_yaxis_Lo_mainChart_ChkBox.setSelected((showStyle & ResManager.TV3_LOW_PRICE) != 0);
//			show_yaxis_Cl_mainChart_ChkBox.setSelected((showStyle & ResManager.TV3_LAST_PRICE) != 0);

	        boolean isTV_drawHigh = ((showStyle & ResManager.TV3_HIGH_PRICE) != 0);
	        boolean isTV_drawLow = ((showStyle & ResManager.TV3_LOW_PRICE) != 0);
	        boolean isTV_drawClose = ((showStyle & ResManager.TV3_LAST_PRICE) != 0);
	        
	        ((ETXYPlot) combinedPlot.getMainPlot()).setTV_showStyle(isTV_drawHigh, isTV_drawLow, isTV_drawClose);
	        
	        boolean isShow_TI_name_subChart = ((showStyle & ResManager.TV3_SUB_TI_NAME) != 0);
	        boolean isShow_TI_value_subChart = ((showStyle & ResManager.TV3_SUB_TI_VALUE) != 0);
	        boolean isShow_TI_name_mainChart = ((showStyle & ResManager.TV3_MAIN_TI_NAME) != 0);
	        boolean isShow_TI_value_mainChart = ((showStyle & ResManager.TV3_MAIN_TI_VALUE) != 0);
	        		
	        super.chartPanel.setTV_showStyle(isShow_TI_name_subChart, isShow_TI_value_subChart, 
	        		isShow_TI_name_mainChart, isShow_TI_value_mainChart);
	        
	        this.outerScreen.setTV_showStyle(isShow_TI_name_mainChart);

//	        setTV_showStyle(boolean isShow_TI_name_subChart, boolean isShow_TI_value_subChart,
//	        		boolean isShow_TI_name_mainChart, boolean isShow_TI_value_mainChart) 

//	        Font valueAxisFont = ResManager.getFont("TVChart.MALegendFont", ResManager.ENG);
//	        valueAxisFont = new Font(valueAxisFont.getName(), valueAxisFont.getStyle(), valueAxisFont.getSize()+15);
//	        ((ETXYPlot) combinedPlot.getMainPlot()).setValueAxisFont(valueAxisFont);
        
	        // chart.setBackgroundPaint(Color.RED);
	        chartAction.setShowStyle(showStyle);
	        chart.setBackgroundPaint(new Color(10,30,48));
		}
		
//        combinedPlot.setBackgroundPaint(Color.RED);
       // ((ETXYPlot) combinedPlot.getMainPlot()).setBackgroundPaint(Color.RED);
       // gridLineColor = Color.RED;
       // valueCursorColor = Color.RED;
        if (gridLineColor != null) {
            List<XYPlot> plots = combinedPlot.getSubplots();
            for (int i = 0; i < plots.size(); i++) {
				if(!isTV_Mode3 ) {
	                plots.get(i).setBackgroundPaint(chartBackground);
	            } else {    
	                plots.get(i).setBackgroundPaint(new Color(17,39,64));
	            }
				
                plots.get(i).getRangeAxis().setTickLabelPaint(normalTextColor);
                plots.get(i).setDomainGridlinePaint(gridLineColor);
                plots.get(i).setRangeGridlinePaint(gridLineColor);
                
                
                plots.get(i).setDomainCrosshairPaint(valueCursorColor);
                plots.get(i).setRangeCrosshairPaint(valueCursorColor);
				if(isTV_Mode3 ) {                
                	// plots.get(i).setOutlinePaint(new Color(167,167,167));
                	plots.get(i).setOutlinePaint(new Color(127,127,127));
				}
            }
        }
        
        this.cmbMainCandleRenderer.setUpPaint(chartColorConfig.getShapeCandleUpperColor());
        this.cmbMainCandleRenderer.setDownPaint(chartColorConfig.getShapeCandleLowerColor());
        if(isTV_Mode3 ) {   
	        this.cmbMainCandleRenderer.setUpPaint(new Color(255,0,61));
	        this.cmbMainCandleRenderer.setDownPaint(new Color(75,255,244)); 
	        
	        this.cmbMainCandleRenderer.setUpPaint(new Color(255,255,0));
	        this.cmbMainCandleRenderer.setDownPaint(new Color(255,255,0));
        }
        this.cmbMainHighLowRenderer.setSeriesPaint(0, chartColorConfig.getShapeHighLowColor());
        this.cmbMainLineRenderer.setSeriesPaint(0, chartColorConfig.getShapeLineColor());
        Color hillColor = chartColorConfig.getShapeAreaColor();
        cmbMainAreaRenderer.setSeriesPaint(0, new Color(hillColor.getRed(), hillColor.getGreen(), hillColor.getBlue(),
                128));
        cmbMainAreaRenderer.setSeriesOutlinePaint(0, hillColor);
        colorConfig.setTiLineColorMap(chartColorConfig.toTISeriesColorMap());
        colorConfig.setMainChartVolColor(chartColorConfig.getTiVOLInMainColor());

        this.tiDataAcess.refreshSeriesColor();
        
        if (this.isTVB) {
            if (super.combinedPlot.getMainPlot() instanceof ETXYPlot) {
                ETXYPlot plot = (ETXYPlot) super.combinedPlot.getMainPlot();
                plot.setGradientPaintBackground(true, chartColorConfig.getPlotGradientFromColor(), chartColorConfig
                        .getPlotGradientToColor());

                setBackgroundLogoImage();
            }
        }
		
       if (isTV_Mode3) {
            if (super.combinedPlot.getMainPlot() instanceof ETXYPlot) {
                ETXYPlot plot = (ETXYPlot) super.combinedPlot.getMainPlot();
                plot.setGradientPaintBackground(true, chartColorConfig.getPlotGradientFromColor(), chartColorConfig
                        .getPlotGradientToColor());
	            // plot.setGradientPaintBackground(true, new Color(11,30,53),new Color( 37,66,99));
                setBackgroundLogoImage();
            }
        }
		
        this.repaintChart();
    }

    public void setRatio(double ratio, double xRatio, double yRatio) {
        super.setRatio(ratio, xRatio, yRatio);
        setAxisOffset(this.axisOffset);
        
        chart.setPadding(new RectangleInsets(0, 1, 0, 1));
        if (IChart.CHART_MODEL_TVB_COMPARE.equals(this.currentChartModel)) {
            currentcombinedPlot.setInsets(new RectangleInsets(4, 8, 4, 8));
            domainSpace.setLeft(58 * ratio);
        } else {
            currentcombinedPlot.setInsets(new RectangleInsets(10 * ratio, 8, 4, 8 * ratio));
            domainSpace.setLeft(6);
        }
        domainSpace.setRight(50 * ratio);
        this.currentcombinedPlot.setFixedRangeAxisSpace(domainSpace);
        
		if (!isTV_Mode3) {
			this.currentcombinedPlot.setGap(Math.ceil(combinePlotGap * ratio));
        } else {
        	this.currentcombinedPlot.setGap(Math.ceil(combinePlotGap * ratio) *2 );  //Modify by Rocky
        }
		
        this.setFont();
        
        this.tiDataAcess.setRatio(ratio);
        
        if (isTVB) {
            cmbMainCandleRenderer.setSeriesStroke(0, new BasicStroke((float) (default_stroker_size * ratio)));
            for (int i = 0; i < this.currentcombinedPlot.getSubplots().size(); i++) {
                XYPlot subplot = (XYPlot) this.currentcombinedPlot.getSubplots().get(i);
                if (subplot != null) {
                    for (int j = 0; j < subplot.getRendererCount(); j++) {
                        BasicStroke stroke = new BasicStroke((float) (default_stroker_size * ratio));
                        if (subplot.getRenderer(j) instanceof StandardXYItemRenderer) {
                            for (int k = 0; k < 10; k++) {
                                subplot.getRenderer(j).setSeriesStroke(k, stroke);
                            }
                            
                            StandardXYItemRenderer renderer = (StandardXYItemRenderer)subplot.getRenderer(j);
                            if(renderer.getDrawSeriesLineAsPath()) {
                            	ETChartUtil.setDashLine_TV3(renderer, ratio);
                            }
                        }
                    }
                }
            }
            super.repaintChart();
        }
        
        
    }

    public void setText() {
        if (ResManager.getLanguage() == ResManager.TC || ResManager.getLanguage() == ResManager.SC) {
            ((CustomizationDateAxis) super.domainAxisDate).setMonthShowLanguage(Language.CH);
        } else {
            ((CustomizationDateAxis) super.domainAxisDate).setMonthShowLanguage(Language.EN);
        }
        super.repaintChart();
    }

    public void setColor() {
        super.setColor();
    }

    
    public void setFont() {
        super.setFont();
       
        lableFont = ResManager.getFont("ChartScreen.ChartContentFont");
        Font secondFont = lableFont;
        
        Font tickLabelFont_Y = lableFont;
        Font tickLabelFont_X = lableFont;
        
//        lableFont = ResManager.getFont("ChartScreen.ChartContentFont");
//        Font secondFont = lableFon
        if (this.isTVB) {
            lableFont = ResManager.getFont("TVBXAxisFisrtRowFont");
            tickLabelFont_X = lableFont;

            if(this.isLargeFontOnRangeAxis) {

            	tickLabelFont_Y = ResManager.getFont("TVBXAxisFisrtRowLargeFont");
            }
            // secondFont = ResManager.getFont("TVBXAxisClosePriceFont", ResManager.ENG);
            
            secondFont = ResManager.getFont("TVBXAxisFisrtSecondFont");   
        }
        
        if(this.isTV_Mode3) {
            ValueAxis yAxis = this.combinedPlot.getRangeAxis();
            XYPlot subplot = (XYPlot) this.combinedPlot.getSubplots().get(0);
            if(subplot != null) {
            	yAxis = subplot.getRangeAxis();
            }
            // this.combinedPlot.getSubplots().get(0);
            // ValueAxis xAxis = this.combinedPlot.getDomainAxis();
           
            if (yAxis != null) {
            	Font closePriceFont = ResManager.getFont("TVBXAxisClosePriceFont", ResManager.ENG);
            	// closePriceFont = new Font(font.getFamily(), font.getStyle(), i);
            	// closePriceFont = new Font(tickLabelFont_Y.getFamily(), tickLabelFont_Y.getStyle(), (int)(tickLabelFont_Y.getSize() * 1.2));
            	closePriceFont = new Font(closePriceFont.getFamily(), closePriceFont.getStyle(), (int)(closePriceFont.getSize() * 1.2));
            	
            	yAxis.setClosePriceFont(closePriceFont);
            }
        }
        // resizeFont(lableFont, lableFont, secondFont);
        //resizeFont(Font tickLabelFont, Font lableFont, Font dateXFont, Font dateYFont)
        //protected void resizeFont(Font tickLabelFont, Font lableFont, Font dateXFont, Font dateYFont)
        resizeFont(tickLabelFont_X, lableFont, secondFont,tickLabelFont_Y);

    }
	
	
	
    public void destory() {
        this.threadPool.shutdownNow();
        this.refreshTimer.cancel();
        this.refreshTimer = null;
        task = null;
    }
}
