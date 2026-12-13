package com.etnet.ui.chart.commchart.panel.composite.bean;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Stroke;
import java.awt.geom.GeneralPath;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.Vector;

import javax.swing.SwingUtilities;

import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.ETCombinedDomainXYPlot;
import org.jfree.chart.plot.ETXYPlot;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.StandardXYItemRenderer;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.Range;
import org.jfree.data.time.Day;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;
import org.jfree.data.xy.DefaultHighLowDataset;

import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartTIMap;
import com.etnet.storage.struct.fieldstruct.chartstruct.TILineMap;
import com.etnet.storage.struct.fieldstruct.chartstruct.tilinestruct.TiPointStruct;
import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.chart.commchart.bean.ChartDataUtil;
import com.etnet.ui.chart.commchart.common.NumberValueFormat;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.chart.commchart.panel.composite.CombinedChartDataPanel;
import com.etnet.ui.chart.commchart.panel.composite.components.renderer.MACDBarRenderer;
import com.etnet.ui.chart.commchart.panel.composite.components.renderer.MainTiVolBarRender;
import com.etnet.ui.chart.commchart.panel.composite.components.renderer.SecondTiVolBarRenderer;
import com.etnet.ui.chart.resource.DataModel;

public class TIDataAccess {
    private String timeType;
    private DefaultHighLowDataset dataset;
    private ETCombinedDomainXYPlot combinedPlot;
    private Map<Integer, List<String>> tiMap;
    private HashMap<String, TIDataAcessInfo> codeToTiTIDataAcessInfoMap = new HashMap<String, TIDataAcessInfo>();
    private Date filterDate;
    private String mainCode;
    private String chartModel;
    private TIDataAcessInfo dataAcessInfo;
    private boolean isTVB;
    private boolean isTVB_Mode3;
    private double ratio = 1;
    private SecondTiVolBarRenderer secondTiVolBarRenderer;
    private MACDBarRenderer MACDBarRenderer;
    private ColorConfig colorConfig;
    private DataModel dataModel;
    private static final Stroke thinStroke = new BasicStroke(1f);

    public TIDataAccess(ColorConfig colorConfig) {
    	this(colorConfig, false);
    }
    
    public TIDataAccess(ColorConfig colorConfig, boolean isTVB3_Mode) {
    	this.isTVB_Mode3 = isTVB3_Mode;
        this.colorConfig = colorConfig;
    }
     
	public Double getSmaPrice(String tiName) {
		Double retVal = null;
		
//		TIDataAcessInfo info = this.codeToTiTIDataAcessInfoMap.get(this.mainCode);

//		Double retVal2 = info.getSmaPrice(tiName);
		
		retVal = dataAcessInfo.getSmaPrice(tiName);
		
		
		
		return retVal;	
    }
	
    public void setChartModel(String chartModel) {
        this.chartModel = chartModel;
    }

    public void setCombinedPlot(ETCombinedDomainXYPlot combinedPlot) {
        this.combinedPlot = combinedPlot;
    }

    public void setTimeType(String timeType) {
        this.timeType = timeType;
    }

    public void setDataset(DefaultHighLowDataset dataset) {
        if (dataset != null) {
            this.dataset = dataset;
            if (secondTiVolBarRenderer != null) {
                secondTiVolBarRenderer.setDataset(dataset);
            }
        }
    }

    public void setRatio(double ratio) {
        this.ratio = ratio;
    }

    private void createTIDataset(Map<String, ChartTIMap> tisDataMap, String code) {
        if (tisDataMap == null || tisDataMap.keySet().size() == 0)
            return;
        if (tiMap.size() <= 0)
            return;
        dataAcessInfo = this.codeToTiTIDataAcessInfoMap.get(code);
        if (dataAcessInfo == null) {
            dataAcessInfo = new TIDataAcessInfo();
            dataAcessInfo.setCode(code);
            this.codeToTiTIDataAcessInfoMap.put(code, dataAcessInfo);
        }
        boolean isInitTi = false;
        synchronized (tisDataMap) {
            Iterator<String> tiNames = tisDataMap.keySet().iterator();
            while (tiNames.hasNext()) {
                String tiName = tiNames.next();
                ChartTIMap tiLinesData = tisDataMap.get(tiName);
                if (tiLinesData == null)
                    continue;
                Map<String, TILineMap> tiLineMap = tiLinesData.getChartTiMap();
                if (tiLineMap == null || tiLineMap.keySet().size() == 0)
                    continue;
                TimeSeriesCollection dataset = dataAcessInfo.getTiDatasetMap().get(tiName);
                if (dataset == null) {
                    dataset = new TimeSeriesCollection();
                    dataAcessInfo.getTiDatasetMap().put(tiName, dataset);
                    createTimeSeriesCollectionData(dataset, tiLineMap, tiName);
                    isInitTi = true;
                } else {
                    boolean initFlag = updateTimeSeriesCollectionData(dataset, tiLineMap, tiName);
                    if (initFlag) {
                        isInitTi = true;
                    }
                }
            }
        }
        
        if(DataLoadScreen.isFOREX(code)) {
        	isInitTi = true;
        }
        
        if (dataAcessInfo.getTiDatasetMap().size() > 0 && isInitTi ) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    initTi(dataAcessInfo);
                }
            });
        }
    }

    private void initTi(TIDataAcessInfo dataAcessInfo) {
        Set<Integer> indexSet = tiMap.keySet();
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
            List<String> tiList = tiMap.get(tiPlotOrder);
            int order = 0;
            for (int i = 0; i < tiList.size(); i++) {
                String tiName = tiList.get(i);
                if (dataAcessInfo.getTiDatasetMap().get(tiName) != null) {
                    XYPlot subplot = (XYPlot) this.combinedPlot.getSubplots().get(tiPlotOrder);
                    if (subplot != null) {
                        if (IChart.CHART_MODEL_TVB_COMPARE.equals(this.chartModel)) {
                            if (tiPlotOrder == 0) {
                                if (this.mainCode != null && dataAcessInfo.getCode().equals(this.mainCode)) {
                                    handleMainTi(tiName, this.combinedPlot.getMainPlot(), order, dataAcessInfo
                                            .getTiDatasetMap());
                                } else if (this.combinedPlot.getSubplots().size() > 1) {
                                    handleMainTi(tiName, (XYPlot) this.combinedPlot.getSubplots().get(1), order,
                                                 dataAcessInfo.getTiDatasetMap());
                                }
                            }
                        } else {
                            if (tiPlotOrder == 0) { // if is main ti
                                handleMainTi(tiName, subplot, order, dataAcessInfo.getTiDatasetMap());
                            } else if (this.mainCode != null && dataAcessInfo.getCode().equals(this.mainCode)) { // is
                                // second ti
                                handleSecondTi(tiName, subplot, order, dataAcessInfo.getTiDatasetMap());
                            }
                        }
                        order++;
                    }
                }
            }
        }
    }

    private boolean updateTimeSeriesCollectionData(TimeSeriesCollection dataset, Map<String, TILineMap> tiLineMap,
            String tiName) {
        boolean isInitTi = false;
        Iterator<String> tiLineNames = tiLineMap.keySet().iterator();
        while (tiLineNames.hasNext()) {
            String tiLineName = "";
            try {
                tiLineName = tiLineNames.next();
            } catch (Exception e) {
                break;
            }
            if (tiLineMap.get(tiLineName) == null || !ChartDataUtil.isVisibleTiLine(tiLineName, this.dataModel)) {
                continue;
            }
            Map<String, TiPointStruct> tiLinePointMap = tiLineMap.get(tiLineName).getTiLineMap();
            if (tiLinePointMap == null || tiLinePointMap.keySet().size() == 0) {
                continue;
            }
            if (this.filterDate != null) {
                tiLinePointMap = filterDataByDate(tiLinePointMap);
            }
            try {
                updateTimeSeries(dataset, tiLineName, tiLinePointMap, tiName);
            } catch (Exception e) {
                createNewTimeSeries(dataset, tiLineName, tiLinePointMap, tiName, dataset.getSeries(tiLineName));
                isInitTi = true;
            }
        }
        return isInitTi;
    }

    private void updateTimeSeries(TimeSeriesCollection dataset, String tiLineName,
            Map<String, TiPointStruct> tiLinePointMap, String tiName) {
        TimeSeries sLine = dataset.getSeries(tiLineName);
        if (sLine != null && this.dataset != null && sLine.getItemCount() > 0
                && dataAcessInfo.getTiDataCountMap().get(tiLineName) != null) {
            int oldseriessize = dataAcessInfo.getTiDataCountMap().get(tiLineName);
            int revsize = tiLinePointMap.size();
            List<String> tempSet = new Vector<String>(tiLinePointMap.keySet());
            String lastDate = tempSet.get(tempSet.size() - 1);
            if (revsize == oldseriessize) {
                if (checkIfSameWithChartLastCandle(lastDate, sLine)) {
                    updateLastOneLine(revsize - 1, tiLinePointMap, sLine); // update last one
                    return;
                }
            } else if (revsize - oldseriessize == 1) {
                String lastSecondDate = tempSet.get(tempSet.size() - 2);
                if (checkIfSameWithChartLastCandle(lastSecondDate, sLine)) {
                    dataAcessInfo.getTiDataCountMap().put(tiLineName, revsize);
                    updateLastOneLine(oldseriessize - 1, tiLinePointMap, sLine);
                    TiPointStruct struct = tiLinePointMap.get(lastDate);
                    ChartDataUtil.addLine(timeType, sLine, struct, lastDate);
                    Double max = dataAcessInfo.getTiMaxValueMap().get(tiName);
                    if (max == null || Math.abs(struct.getValue()) > max) {
                        dataAcessInfo.getTiMaxValueMap().put(tiName, struct.getValue());
                    }
                    return;
                }
            }
        }
        throw new IllegalArgumentException("need to create new data!");
    }

    private boolean checkIfSameWithChartLastCandle(String lastDate, TimeSeries sLine) {
        long lastTimeInSeries = sLine.getTimePeriod(sLine.getItemCount() - 1).getFirstMillisecond();
        long lastTimeInUpdate = ChartDataUtil.stringToDay(timeType, lastDate).getFirstMillisecond();
        if (lastTimeInSeries == lastTimeInUpdate) {
            return true;
        }
        return false;
    }

    private void createNewTimeSeries(TimeSeriesCollection dataset, String tiLineName,
            Map<String, TiPointStruct> tiLinePointMap, String tiName, TimeSeries sLine) {
        TimeSeries newTimeSeries = createTimeSeries(tiLineName, tiLinePointMap, tiName);
        if (newTimeSeries != null) {
            if (sLine != null) {
                dataset.removeSeries(sLine);
            }
            dataset.addSeries(newTimeSeries);
        }
    }

    private void updateLastOneLine(int prevIndex, Map<String, TiPointStruct> tiLinePointMap, TimeSeries sLine) {
        List<String> tempSet = new Vector<String>(tiLinePointMap.keySet());
        String prevDate = tempSet.get(prevIndex);
        TiPointStruct struct = tiLinePointMap.get(prevDate);
        if (struct != null && struct.getValue() != null) {
            if (struct.getValue() != sLine.getValue(sLine.getItemCount() - 1)) {
                sLine.update(sLine.getItemCount() - 1, struct.getValue());
            }
        }
    }

    private void createTimeSeriesCollectionData(TimeSeriesCollection dataset, Map<String, TILineMap> tiLineMap,
            String tiName) {
        Iterator<String> tiLineNames = tiLineMap.keySet().iterator();
        while (tiLineNames.hasNext()) {
            String tiLineName = "";
            try {
                tiLineName = tiLineNames.next();
            } catch (Exception e) {
                break;
            }
            if (tiLineMap.get(tiLineName) == null || !ChartDataUtil.isVisibleTiLine(tiLineName, this.dataModel)) {
                continue;
            }
            Map<String, TiPointStruct> tiLinePointMap = tiLineMap.get(tiLineName).getTiLineMap();
            if (tiLinePointMap == null || tiLinePointMap.keySet().size() == 0) {
                continue;
            }
            if (this.filterDate != null) {
                tiLinePointMap = filterDataByDate(tiLinePointMap);
            }
            if (dataset != null && dataset.getSeries(tiLineName) != null) // delete old series
                dataset.removeSeries(dataset.getSeries(tiLineName));
            TimeSeries timeSeries = createTimeSeries(tiLineName, tiLinePointMap, tiName);
            if (timeSeries != null) {
                dataset.addSeries(timeSeries);
            }
        }
    }

    private void handleSecondTi(String tiName, XYPlot subplot, int i, HashMap<String, TimeSeriesCollection> tiDatasetMap) {
        if (!(subplot.getRenderer(i) instanceof StandardXYItemRenderer)) {
            subplot.setRenderer(i, new StandardXYItemRenderer());
            subplot.getRangeAxis().setUpperMargin(0.35);
        }
        subplot.setDataset(i, tiDatasetMap.get(tiName));

        for (int n = 0; n < tiDatasetMap.get(tiName).getSeriesCount(); n++) {
            subplot.getRenderer(i).setSeriesPaint(
                                                  n,
                                                  colorConfig.getColor(tiName, tiDatasetMap.get(tiName).getSeries(n)
                                                          .getKey().toString()));
            if ("Vol".equals(tiName) && "Vol".equals(tiDatasetMap.get(tiName).getSeries(n).getKey().toString())) {
                subplot.getRenderer(i).setSeriesVisible(n, false);
                TimeSeriesCollection dataset = new TimeSeriesCollection();
                dataset.addSeries(tiDatasetMap.get(tiName).getSeries(n));
                subplot.setDataset(10, dataset);

                if (!(subplot.getRenderer(10) instanceof SecondTiVolBarRenderer)) {
                    secondTiVolBarRenderer = new SecondTiVolBarRenderer();
                    secondTiVolBarRenderer.setMaxBarWidth(52);
                    secondTiVolBarRenderer.setDrawBarOutline(true);
                    secondTiVolBarRenderer.setMargin(0.4);
                    secondTiVolBarRenderer.setColorConfig(this.colorConfig);
                    secondTiVolBarRenderer.setDataset(TIDataAccess.this.dataset);
                    subplot.setRenderer(10, secondTiVolBarRenderer);
                } else {
                    ((SecondTiVolBarRenderer) subplot.getRenderer(10)).setDataset(TIDataAccess.this.dataset);
                }
            } else if ("Macd".equals(tiName)
                    && "Diff".equals(tiDatasetMap.get(tiName).getSeries(n).getKey().toString())) {
                subplot.getRenderer(i).setSeriesVisible(n, false);
                final TimeSeriesCollection dataset = new TimeSeriesCollection();
                dataset.addSeries(tiDatasetMap.get(tiName).getSeries(n));
                if (!(subplot.getRenderer(i + 1) instanceof MACDBarRenderer)) {
                    MACDBarRenderer = new MACDBarRenderer();
                    MACDBarRenderer.setColorConfig(this.colorConfig);
                    MACDBarRenderer.setMaxBarWidth(52);
                    MACDBarRenderer.setDrawBarOutline(true);
                    MACDBarRenderer.setMargin(0.4);
                    subplot.setRenderer(i + 1, MACDBarRenderer);
                }
                MACDBarRenderer.setSeries(dataset);

                NumberAxis rangeAxis = new NumberAxis() {
                    private static final long serialVersionUID = 1L;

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
                subplot.setDataset(i + 1, dataset);
                subplot.setRangeAxis(i + 1, rangeAxis);
                subplot.mapDatasetToRangeAxis(i + 1, i + 1);
            } else if ("Macd".equals(tiName)
                    && "Zero".equals(tiDatasetMap.get(tiName).getSeries(n).getKey().toString())) {
                TimeSeriesCollection dataset = new TimeSeriesCollection();
                dataset.addSeries(tiDatasetMap.get(tiName).getSeries(n));
                if (!(subplot.getRenderer(i + 2) instanceof StandardXYItemRenderer)) {
                    subplot.setRenderer(i + 2, new StandardXYItemRenderer());
                }
                subplot.setDataset(i + 2, dataset);
                subplot.mapDatasetToRangeAxis(i + 2, i + 1);
                subplot.getRenderer(i + 2).setSeriesPaint(0, colorConfig.getColor("Macd", "Zero"));
            }
            if (isTVB) {
                BasicStroke stroker = new BasicStroke((float) (CombinedChartDataPanel.default_stroker_size * ratio));
                subplot.getRenderer(i).setSeriesStroke(n, stroker);
            } else {
                subplot.getRenderer(i).setSeriesStroke(n, thinStroke);
            }

            if ("Avg".equals(tiDatasetMap.get(tiName).getSeries(n).getKey().toString())) {
                subplot.getRenderer(i).setSeriesPaint(n, new Color(0, 128, 0));
            }
        }
        if (dataAcessInfo.getTiMaxValueMap().get(tiName) != null) {
            if ("Vol".equals(tiName) || "Obv".equals(tiName)) {
                double maxValue = dataAcessInfo.getTiMaxValueMap().get(tiName);
                setNumberAxisFormat((NumberAxis) subplot.getRangeAxis(), maxValue);
            }
        }
    }

    private void handleMainTi(String tiName, XYPlot subplot, int i, HashMap<String, TimeSeriesCollection> tiDatasetMap) {
    	
    	// System.err.println("~~~~~~~~~~~in handleMainTi(), tiName=" + tiName);
    	
        if ("Sar".equals(tiName)) {
            if (!(subplot.getRenderer(1 + i) instanceof XYLineAndShapeRenderer)) {
                XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer(false, true);
                GeneralPath crossLine = new GeneralPath();
                crossLine.moveTo(-1, 0);
                crossLine.lineTo(1, 0);
                crossLine.moveTo(0, -1);
                crossLine.lineTo(0, 1);
                crossLine.closePath();
                renderer.setSeriesShape(0, crossLine);
                subplot.setRenderer(1 + i, renderer);
            }
            subplot.setDataset(1 + i, tiDatasetMap.get(tiName));
        } else if ("Vol".equals(tiName) && tiDatasetMap.get(tiName).getSeries("Vol") != null) {
            subplot.setRenderer(1 + i, new StandardXYItemRenderer());
            subplot.setDataset(1 + i, null);

            NumberAxis rangeAxis1 = new NumberAxis();
            rangeAxis1.setUpperMargin(4);
            rangeAxis1.setVisible(false);

            subplot.setRangeAxis(20, rangeAxis1);
            TimeSeriesCollection volDataset = new TimeSeriesCollection();
            volDataset.addSeries(tiDatasetMap.get(tiName).getSeries("Vol"));
            subplot.setDataset(20, volDataset);
            subplot.mapDatasetToRangeAxis(20, 20);

            if (!(subplot.getRenderer(20) instanceof MainTiVolBarRender)) {
                MainTiVolBarRender renderer = new MainTiVolBarRender();
                renderer.setMaxBarWidth(52);
                renderer.setDrawBarOutline(true);
                renderer.setMargin(0.4);
                subplot.setRenderer(20, renderer);
                renderer.setColorConfig(colorConfig);
            }
        } else {
            if (!(subplot.getRenderer(i + 1) instanceof StandardXYItemRenderer)) {
            	StandardXYItemRenderer newRenderer = new StandardXYItemRenderer();
            	
//            	float[] dash6 = {60.0f, 20.0f, 16.0f,  20.0f,};
//                float width = (float) (CombinedChartDataPanel.default_stroker_size * ratio);
//                BasicStroke stroke = new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, dash6, 0.0f);
//            	// newRenderer.setStroke(stroke);
            	
            	
                if("Sma".equals(tiName) && this.isTVB_Mode3) {
                    ETChartUtil.setDashLine_TV3(newRenderer, ratio);
                    //g2.setStroke(dashed2);
//                    for (int k = 0; k < 10; k++) {
//                        //subplot.getRenderer(j).setSeriesStroke(k, stroke);
//                    	newRenderer.setSeriesStroke(k,stroke);
//                    	newRenderer.setStroke(stroke);
//                    	newRenderer.setDrawSeriesLineAsPath(true);
//                    }
                }

            	subplot.setRenderer(1 + i, newRenderer);
                //subplot.setRenderer(1 + i, new StandardXYItemRenderer());
            }
            subplot.setDataset(1 + i, tiDatasetMap.get(tiName));
        }

        for (int n = 0; n < tiDatasetMap.get(tiName).getSeriesCount(); n++) {
        	String  key  = tiDatasetMap.get(tiName).getSeries(n).getKey().toString();
        	Color clr = colorConfig.getColor(tiName.toUpperCase(), tiDatasetMap.get(tiName)
                    .getSeries(n).getKey().toString().toUpperCase());
        	
            subplot.getRenderer(1 + i).setSeriesPaint(n,clr);
            
            if (!"Sar".equals(tiName)) {
                if (isTVB) {
                    BasicStroke stroker = new BasicStroke((float) (CombinedChartDataPanel.default_stroker_size * ratio));
                    subplot.getRenderer(i + 1).setSeriesStroke(n, stroker);
                } else {
                    subplot.getRenderer(i + 1).setSeriesStroke(n, thinStroke);
                }
            }
            
        	
          	if("Sma".equals(tiName) && this.isTVB_Mode3) {
          		XYItemRenderer render = subplot.getRenderer(i + 1);
          		if(render instanceof StandardXYItemRenderer) {
          			StandardXYItemRenderer newRenderer = (StandardXYItemRenderer) render;
          			ETChartUtil.setDashLine_TV3(newRenderer, ratio);	
          		}
          	} 
        }
    }

    private TimeSeries createTimeSeries(String tiLineName, Map<String, TiPointStruct> tiLinePointMap, String tiName) {
        dataAcessInfo.getTiDataCountMap().put(tiLineName, tiLinePointMap.size());
        Double maxV = 0.0;
        Map<Day, Double> resultMap = new HashMap<Day, Double>();
        Map<Date, Double> resultMap1 = new HashMap<Date, Double>();
        Iterator<String> dates = tiLinePointMap.keySet().iterator();
        while (dates.hasNext()) {
            String date = "";
            try {
                date = dates.next();
            } catch (Exception e) {
                return null;
            }
            TiPointStruct struct = tiLinePointMap.get(date);
            if (struct == null || struct.getValue() == null)
                continue;
            if (Math.abs(struct.getValue()) > maxV) {
                maxV = struct.getValue();
            }
            ChartDataUtil.putDataForDayMap(timeType, resultMap, struct, date);
            ChartDataUtil.putDataForDataMap(timeType, resultMap1, struct, date);
        }
        Double max = dataAcessInfo.getTiMaxValueMap().get(tiName);
        if (max == null || maxV > max) {
            dataAcessInfo.getTiMaxValueMap().put(tiName, maxV);
        }
        return ChartDataUtil.createTimeSeries(timeType, tiLineName, resultMap, resultMap1);
    }

    private void setNumberAxisFormat(NumberAxis axis, double maxValue) {
        NumberFormat format = null;
        maxValue = Math.abs(maxValue);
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

    public void setTiMap(Map<Integer, List<String>> tiMap) {
        this.tiMap = tiMap;
    }

    public synchronized void cleardata() {
        this.codeToTiTIDataAcessInfoMap.clear();
    }

    public HashMap<String, TimeSeriesCollection> getTiDatasetMap() {
        if (codeToTiTIDataAcessInfoMap.get(this.mainCode) != null) {
            return codeToTiTIDataAcessInfoMap.get(this.mainCode).getTiDatasetMap();
        }
        return null;
    }

    private TreeMap<String, TiPointStruct> filterDataByDate(Map<String, TiPointStruct> map) {
        TreeMap<String, TiPointStruct> filterLaterMap = new TreeMap<String, TiPointStruct>();
        Iterator<String> dates = map.keySet().iterator();
        SimpleDateFormat sdf = ChartDataUtil.getDateFormat(timeType);
        while (dates.hasNext()) {
            String date = dates.next();
            try {
                if (sdf.parse(date).compareTo(filterDate) < 0) {
                    continue;
                } else {
                    filterLaterMap.put(date, map.get(date));
                }
            } catch (ParseException e) {
                continue;
            }
        }
        return filterLaterMap;
    }

    @SuppressWarnings("unchecked")
    public void refreshSeriesColor() {
        List<ETXYPlot> plotList = this.combinedPlot.getSubplots();
        for (int plotIndex = 0; plotIndex < plotList.size(); plotIndex++) {
            ETXYPlot plot = plotList.get(plotIndex);
            if (this.tiMap == null) {
                return;
            }
            List<String> tiList = this.tiMap.get(plotIndex);
            if (tiList == null) {
                continue;
            }
            for (int tiIndex = 0; tiIndex < tiList.size(); tiIndex++) {
                String tiName = tiList.get(tiIndex);
                if (this.codeToTiTIDataAcessInfoMap.get(this.mainCode) == null) {
                    continue;
                }
                TimeSeriesCollection dataset = this.codeToTiTIDataAcessInfoMap.get(this.mainCode).getTiDatasetMap()
                        .get(tiName);
                if (dataset == null) {
                    continue;
                }
                XYItemRenderer renderer = plot.getRendererForDataset(dataset);
                if (renderer == null)
                    continue;
                for (int seriesIndex = 0; seriesIndex < dataset.getSeriesCount(); seriesIndex++) {
                    Color paint = colorConfig.getColor(tiName, String.valueOf(dataset.getSeries(seriesIndex).getKey()));
                    if (paint != null) {
                        renderer.setSeriesPaint(seriesIndex, paint);
                    }
                }
            }
        }
    }

    public synchronized void createTiDataset(Map<String, ChartData> codeToChartDataMap, String mainCode) {
        this.mainCode = mainCode;
        Iterator<String> iterator = codeToChartDataMap.keySet().iterator();
        while (iterator.hasNext()) {
            String code = iterator.next();
            Map<String, ChartTIMap> chartTIMap = codeToChartDataMap.get(code).getWholeTiMap();
            if (chartTIMap != null) {
                createTIDataset(chartTIMap, code);
            }
        }
    }

    public void setTVB(boolean isTVB) {
        this.isTVB = isTVB;
    }

    
    public void setDataModel(DataModel dataModel) {
        this.dataModel = dataModel;
    }

}
