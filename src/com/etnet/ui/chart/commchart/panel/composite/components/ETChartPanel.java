package com.etnet.ui.chart.commchart.panel.composite.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.text.DecimalFormat;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.annotations.BaseXYAnnotation;
import org.jfree.chart.annotations.XYTextAnnotation;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.plot.ETCombinedDomainXYPlot;
import org.jfree.chart.plot.Marker;
import org.jfree.chart.plot.PlotRenderingInfo;
import org.jfree.chart.plot.ValueMarker;
import org.jfree.chart.plot.XYPlot;
import org.jfree.data.time.RegularTimePeriod;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;
import org.jfree.data.xy.DefaultHighLowDataset;
import org.jfree.data.xy.XYDataset;
import org.jfree.text.TextUtilities;
import org.jfree.ui.Layer;
import org.jfree.ui.RectangleEdge;

import com.etnet.ti.TiCalculator;
import com.etnet.ti.TiChandler;
import com.etnet.ti.TiParameter;
import com.etnet.ti.DmiCalculator.DmiParameter;
import com.etnet.ti.SriCalculator.SriParameter;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.ArrowLineAnnotation;
import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.chart.ETLineAnnotation;
import com.etnet.ui.chart.EllipseAnnotation;
import com.etnet.ui.chart.LevelLineAnnotation;
import com.etnet.ui.chart.ParallelLineAnnotation;
import com.etnet.ui.chart.commchart.bean.ChartDataUtil;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.chart.commchart.panel.ResizeInterface;
import com.etnet.ui.chart.commchart.panel.composite.CombinedToolMenuPanel;
import com.etnet.ui.chart.commchart.panel.composite.action.ChartMouseListener;
import com.etnet.ui.chart.commchart.panel.composite.bean.ColorConfig;
import com.etnet.ui.chart.commchart.panel.composite.bean.TIDataAccess;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.util.Formatter;
import com.etnet.utilities.SwingUtil;

public class ETChartPanel extends ChartPanel implements ResizeInterface {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private static Rectangle2D ctrlPoint;
    private XYDataset dataset;
    private ValueAxis domainAxisDate;
    private ETCombinedDomainXYPlot combinedPlot;
    private DecimalFormat nf = new DecimalFormat("#0.000");
    private DecimalFormat nf1 = new DecimalFormat("#0.00000");
    private DecimalFormat nf4 = new DecimalFormat("##,###");
    private Paint normalTextColor;
    private Map<Integer, List<String>> index2TIsMap = Collections.synchronizedMap(new HashMap<Integer, List<String>>());
    private double verticalAxisTraceValue = 0;
    private int mouseOperationType = -1;
    private TIDataAccess tiDataAcess;
    private int currentIndex = -1;
    private boolean isNeedDrawTi = true;
    private Font plotTipFont;
    private boolean isNeedKMBFormat;
    private double ratio = 1.0;
    private Color selectorLineColor = Color.BLUE;
    private DataModel dataModel;
    private BaseXYAnnotation currOperationAnnotation;
    private Object[] plotAndAreaUnderMouse;
    private boolean isHighlight;
    public static final float[] dashArray = new float[] { 10.0f, 10.0f };
    private BasicStroke highlighStoke = new BasicStroke(4f);
    public static final Stroke dashHighlighStroke = new BasicStroke(5f, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER,
            10.0f, dashArray, 0.0f);
    private boolean moveStartPoint;
    private boolean moveParallelSecond;
    private boolean moveEndPoint;
    private double leftsideOffset = 0.0d;
    private Rectangle2D zoomArea;
    private Color zoomAreaFillColor = new Color(0, 0, 128, 128);
    private Color zoomAreaDrawColor = new Color(0, 0, 128);
    private ColorConfig colorConfig;
    private LevelLineAnnotation levelLineViewAnnotation;
    protected boolean isTV_Mode3 = false;
    private Stroke backupStroke = null;
    private int adjust_RSI = 0;
    
    private boolean isShow_TI_name_mainChart = false; 
    private boolean isShow_TI_value_mainChart = true;
    
    private boolean isShow_TI_name_subChart = false; 
    private boolean isShow_TI_value_subChart = true;

    
    private static HashMap<String, String> subTiNameMap= new HashMap<String, String>(){
    	{
    		put("Obv",	"Chart.TiSelect_AddedOBV_TV3");
    		put("Dmi",	"Chart.TiSelect_AddedDMI_TV3");
    		put("Macd",	"Chart.TiSelect_AddedMACD_TV3");
    		put("Mom",	"Chart.TiSelect_AddedMTM_TV3");

    		put("Roc",	"Chart.TiSelect_AddedROC_TV3");
    		put("Rsi",	"Chart.TiSelect_AddedRSI_TV3");
    		put("Stc",	"Chart.TiSelect_AddedSTC_TV3");
    		put("Stc2",	"Chart.TiSelect_AddedSTC2_TV3");

    		put("Vol",	"Chart.TiSelect_AddedVOL_TV3");
    		put("VOL",	"Chart.TiSelect_MainVOL_TV3");
    		put("ENV",	"Chart.TiSelect_MainENV_TV3");
    		put("SAR",	"Chart.TiSelect_MainSAR_TV3");
    		put("BB",	"Chart.TiSelect_MainBB_TV3");
    		put("BW",	"Chart.TiSelect_MainBW_TV3");
    		put("PB",	"Chart.TiSelect_MainPB_TV3");
    		put("Will", "Chart.TiSelect_AddedWilliam_TV3");
    	}
    	
    };

    public static String getSubTiName(String subTiName, int lang) {
    	String text = subTiNameMap.get(subTiName);

    	if(text != null) {
    		text = ResManager.getText(text, lang);

    	}
    	

    	
    	return text;
    }
    
    public void setNeedDrawTi(boolean isNeedDrawTi) {
        this.isNeedDrawTi = isNeedDrawTi;
    }

    public void setVolumnFormatKMB() {
        this.isNeedKMBFormat = true;
    }

    public ETChartPanel(JFreeChart chart, boolean isTV_Mode3) {
        super(chart, isTV_Mode3);
        this.isTV_Mode3 = isTV_Mode3;
        if(this.isTV_Mode3){
        	this.adjust_RSI = 3;
        }
        initCombinePlotAndDomainAxis();
    }

    
    public ETChartPanel(JFreeChart chart) {
        super(chart);
        initCombinePlotAndDomainAxis();
    }

    private void initCombinePlotAndDomainAxis() {
        if (super.getChart().getPlot() instanceof ETCombinedDomainXYPlot) {
            combinedPlot = (ETCombinedDomainXYPlot) super.getChart().getPlot();
            domainAxisDate = combinedPlot.getDomainAxis();
        }
    }

    public synchronized void paintComponent(Graphics g) {
        try {
            super.paintComponent(g);
            initCombinePlotAndDomainAxis();
            if (isNeedDrawTi) {
                drawSubTiTitle(this, g);
            }
            drawSubPlotMarker(g);
            drawTempAnnotation((Graphics2D) g.create());
            this.drawLevelView((Graphics2D) g.create());
            this.drawZoomArea((Graphics2D) g.create());
            if (mouseOperationType == IChart.RECORD_SELECTOR) {
                drawRecordSelectorLine(g);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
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
        g2.setColor(selectorLineColor);
        Line2D line = new Line2D.Double();
        PlotRenderingInfo plotRenderingInfo = getChartRenderingInfo().getPlotInfo();
        for (int i = 0; i < plotRenderingInfo.getSubplotCount(); i++) {
            Rectangle2D area = plotRenderingInfo.getSubplotInfo(i).getDataArea();
            line.setLine(value2d, area.getMinY(), value2d, area.getMaxY());
            g2.setClip(area);
            g2.draw(line);
        }
        g2.setPaintMode();
    }

    protected void drawZoomArea(Graphics2D g2) {
        if (this.mouseOperationType == CombinedToolMenuPanel.DRAGGED_ZOOM_IN_SELECTED && zoomArea != null) {
            g2.setPaint(zoomAreaDrawColor);
            g2.draw(zoomArea);
            g2.setPaint(zoomAreaFillColor);
            g2.fill(zoomArea);
            g2.setPaintMode();
            g2.dispose();
        }

    }

    private void drawTempAnnotation(Graphics2D g2) {
        if (currOperationAnnotation == null || this.plotAndAreaUnderMouse == null) {
            return;
        }
        XYPlot curEditPlot = (XYPlot) plotAndAreaUnderMouse[0];
        Rectangle2D dataArea = (Rectangle2D) plotAndAreaUnderMouse[1];
        List plots = this.combinedPlot.getSubplots();
        PlotRenderingInfo plotRenderingInfo = this.getChartRenderingInfo().getPlotInfo();
        g2.setClip(dataArea);
        if (this.isHighlight) {
            highlightAnnotation(g2, curEditPlot, dataArea);
        }
        if (!(currOperationAnnotation instanceof XYTextAnnotation)) {
            currOperationAnnotation.draw(g2, curEditPlot, dataArea, curEditPlot.getDomainAxis(), curEditPlot
                    .getRangeAxis(), 0, plotRenderingInfo);
            setRefreshBuffer(true);
        }
        g2.dispose();
    }

    private void highlightAnnotation(Graphics2D g2, XYPlot curEditPlot, Rectangle2D dataArea) {
        ValueAxis domainAxis = curEditPlot.getDomainAxis();
        ValueAxis rangeAxis = curEditPlot.getRangeAxis();
        RectangleEdge domainAxisEdge = curEditPlot.getDomainAxisEdge();
        RectangleEdge rangeAxisEdge = curEditPlot.getRangeAxisEdge();
        double x1 = domainAxis.valueToJava2D(currOperationAnnotation.getX1(), dataArea, domainAxisEdge);
        double y1 = rangeAxis.valueToJava2D(currOperationAnnotation.getY1(), dataArea, rangeAxisEdge);
        double x2 = domainAxis.valueToJava2D(currOperationAnnotation.getX2(), dataArea, domainAxisEdge);
        double y2 = rangeAxis.valueToJava2D(currOperationAnnotation.getY2(), dataArea, rangeAxisEdge);
        this.backupStroke = currOperationAnnotation.getStroke();
        
        if (currOperationAnnotation instanceof ParallelLineAnnotation) {
        	currOperationAnnotation.setStroke(highlighStoke);
            ParallelLineAnnotation annotation = ((ParallelLineAnnotation) currOperationAnnotation);
            double x3 = x1 + annotation.getXOffset();
            double y3 = y1 + annotation.getYOffset();
            double x4 = x2 + annotation.getXOffset();
            double y4 = y2 + annotation.getYOffset();
            g2.setPaint(dataModel.getColorParallel());
            g2.fill(getCtrPoint((int) Math.round(x1), (int) Math.round(y1)));
            g2.fill(getCtrPoint((int) Math.round(x2), (int) Math.round(y2)));
            g2.fill(getCtrPoint((int) Math.round(x3), (int) Math.round(y3)));
            g2.fill(getCtrPoint((int) Math.round(x4), (int) Math.round(y4)));
        } else if (currOperationAnnotation instanceof XYTextAnnotation) {
        	currOperationAnnotation.setStroke(highlighStoke);
            Font tmpOldFont = g2.getFont();
            XYTextAnnotation anno = (XYTextAnnotation) currOperationAnnotation;
            if(anno.getText() != null && anno.getText().length() > 0) {
	            g2.setFont(anno.getFont());
	            Shape hotspot = TextUtilities.calculateRotatedStringBounds(anno.getText(), g2, (float) x1, (float) y1, anno
	                    .getTextAnchor(), anno.getRotationAngle(), anno.getRotationAnchor());
	            if (anno.getBackgroundPaint() != null && hotspot != null) {
	                g2.setPaint(anno.getBackgroundPaint());
	                g2.fill(hotspot);
	            }
	            g2.setPaint(anno.getPaint());
	            TextUtilities.drawRotatedString(anno.getText(), g2, (float) x1, (float) y1, anno.getTextAnchor(), anno
	                    .getRotationAngle(), anno.getRotationAnchor());
	            g2.setPaint(Color.black);
	            g2.draw(hotspot);
	            g2.setFont(tmpOldFont);
            }
        } else {
        	

        	
            if (currOperationAnnotation instanceof ETLineAnnotation) {
            	currOperationAnnotation.setStroke(highlighStoke);
                g2.setPaint(dataModel.getColorLineChart());
            } else if (currOperationAnnotation instanceof ArrowLineAnnotation) {
            	currOperationAnnotation.setStroke(highlighStoke);
                g2.setPaint(dataModel.getColorArrow());
            } else if (currOperationAnnotation instanceof LevelLineAnnotation) {
                ((LevelLineAnnotation) currOperationAnnotation).setHightStroke(dashHighlighStroke);
                g2.setPaint(dataModel.getColorLevel());
            } else if (currOperationAnnotation instanceof EllipseAnnotation) {
            	EllipseAnnotation  anno = ((EllipseAnnotation) currOperationAnnotation);
            	Paint pnt = anno.getPaint();
            	if(pnt instanceof Color) {
            		Color clr  = (Color) pnt;
            		anno.setPaint(new Color(clr.getRed(), clr.getGreen(), clr.getBlue(), 198));
            	}
            	//anno.setHightStroke(dashHighlighStroke);
                g2.setPaint(anno.getPaint());
            }
            
            
           // g2.setColor(Color.green);
            
            g2.fill(getCtrPoint((int) Math.round(x1), (int) Math.round(y1)));
            g2.fill(getCtrPoint((int) Math.round(x2), (int) Math.round(y2)));
        }
    }

    public static Rectangle2D getCtrPoint(int x, int y) {
        if (ctrlPoint == null) {
            ctrlPoint = new Rectangle2D.Double(x - 4, y - 4, 8, 8);
            return ctrlPoint;
        }
        ctrlPoint.setRect(x - 4, y - 4, 8, 8);
        return ctrlPoint;
    }

    private Object[] getMainPlotAndArea() {
        PlotRenderingInfo plotRenderingInfo = this.getChartRenderingInfo().getPlotInfo();
        Object[] result = new Object[2];

        if (this.combinedPlot.getSubplots().size() <= 0)
            return null;
        result[0] = this.combinedPlot.getSubplots().get(0);
        result[1] = plotRenderingInfo.getSubplotInfo(0).getDataArea();
        return result;
    }

    public void setTV_showStyle(boolean isShow_TI_name_subChart, boolean isShow_TI_value_subChart,
    		boolean isShow_TI_name_mainChart, boolean isShow_TI_value_mainChart) {
    	this.isShow_TI_name_subChart = isShow_TI_name_subChart;
    	this.isShow_TI_value_subChart = isShow_TI_value_subChart;
    	
    	this.isShow_TI_name_mainChart = isShow_TI_name_mainChart;
    	this.isShow_TI_value_mainChart = isShow_TI_value_mainChart;

    }
    
    protected void drawSubTiTitle(ChartPanel chartPanel, Graphics g) {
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

        Graphics2D g2 = (Graphics2D) g.create();
        PlotRenderingInfo plotRenderingInfo = chartPanel.getChartRenderingInfo().getPlotInfo();
        int cound = this.combinedPlot.getSubplots().size();
        for (int i = 0; i < cound; i++) {
            List<String> tiList = index2TIsMap.get(i);// get TiList in plot (normal only the first plot have
            if (tiList == null) {
                continue;
            }
            if (i > plotRenderingInfo.getSubplotCount() - 1) {
                continue;
            }
            Rectangle2D area = plotRenderingInfo.getSubplotInfo(i).getDataArea();
            int xLocation = (int) area.getX();
            for (int tiIndex = 0; tiIndex < tiList.size(); tiIndex++) {
                String tiName = tiList.get(tiIndex);// Ti name
                if (tiDataAcess.getTiDatasetMap() == null) {
                    continue;
                }
                TimeSeriesCollection timeSeriesCollection = tiDataAcess.getTiDatasetMap().get(tiName);
                TiCalculator cal = TiChandler.getCalculator(tiName);
                if (cal == null) {
                    continue;
                }
                TiParameter para = cal.getBasicPara();
                if (para == null || para.getTitle(tiName) == null) {
                    continue;
                }
                List<String> titles = para.getTitle(tiName); // get all title for ti
				if(this.isTV_Mode3 && i > 0) {
	                if(tiList.size() > 0){
	                    String tiName1 = tiList.get(0);
		                    String subitName = this.getSubTiName(tiName1, ResManager.getLanguage());

	                    if(subitName != null) {
	                            // draw Chinese Name.   Paint color = normalTextColor;
	                        
	                        g2.setPaint(normalTextColor);
	                        g2.setPaint(Color.WHITE);
	                        Font subTIFont = ResManager.getFont("TVChart.SubTIFont", ResManager.TC);
	                        Font subTIFont_ratio = new Font(subTIFont.getFamily(), subTIFont.getStyle(),
	                        		(int) Math.rint((subTIFont.getSize()-15) * this.ratio));
	                        g2.setFont(subTIFont_ratio);
	
		                        	// SriParameter rsi = (SriParameter) para;
									if(isShow_TI_name_subChart) {
			                        	String text = subitName;
			                        	SwingUtil.drawString(g2, text, xLocation, (int) area.getY() - (int) Math.floor(6 * ratio));
			                            xLocation = xLocation
			                                    + (int) (TextUtilities.getTextBounds(text, g2, g2.getFontMetrics()).getWidth())
			                                    + (int) Math.rint(5 * this.ratio);
									}
									if(!isShow_TI_value_subChart) {
										continue;
									}
	//	                        	SwingUtil.drawString(g2, subitName, xLocation, (int) area.getY() - (int) Math.floor(6 * ratio));
	//	                        	continue;
	//	                        }
		                        
	                    }
	                  }
				}
				
				if(this.isTV_Mode3 && i == 0) {
					if(!isShow_TI_value_mainChart) {
						continue;
					}
				}
				
                for (int titleIndex = 0; titles!= null && titleIndex < titles.size(); titleIndex++) {
                    String title = titles.get(titleIndex);
                    String valueStr = "";
                    if (title == null) {
                        continue;
                    }
                    String lineName = para.getLineName(title);
                    if (!ChartDataUtil.isVisibleTiLine(lineName, this.dataModel)) {
                        continue;
                    }
                    // find value and format to value string
                    if (curDate != null && timeSeriesCollection != null) {
                        TimeSeries series = timeSeriesCollection.getSeries(lineName);
                        if (series != null && series.getItemCount() > 0) {
                            int currentIndex = getIndexInSeries(curDate, tiName, series);
                            if (currentIndex != -1 && currentIndex < series.getItemCount()
                                    && series.getDataItem(currentIndex).getValue() != null) {
                                if ("Vol".equals(tiName) || "Obv".equals(tiName)) {
                                    long valued = series.getDataItem(currentIndex).getValue().longValue();
                                    if (isNeedKMBFormat) {
                                        valueStr = Formatter.getNumberOfShareDisplay(valued);
                                    } else {
                                        valueStr = nf4.format(valued);
                                    }
                                } else if ("Macd".equals(tiName)) {
                                    valueStr = nf1.format(ETChartUtil.roundNumber(series.getDataItem(currentIndex)
                                            .getValue().doubleValue(), 5));
                                } else {
                                    valueStr = nf.format(ETChartUtil.roundNumber(series.getDataItem(currentIndex)
                                            .getValue().doubleValue(), 3));
                                }
                            }
                        }
                    }
                    Paint color = normalTextColor;
                    if (lineName != null && lineName.trim().length() != 0) {
                        if ("".equals(valueStr)) {
                            continue;
                        }
                        color = colorConfig.getColor(tiName, lineName);
                    }
                    g2.setPaint(color);
                    Font font = new Font(plotTipFont.getFamily(), plotTipFont.getStyle(), (int) Math.rint(plotTipFont
                            .getSize()
                            * this.ratio));
                    g2.setFont(font);

                    if ("BW".equalsIgnoreCase(tiName)) {
                        valueStr = valueStr + "%";
                    }
                    title = title.replaceAll("\\s+$", "");// right trim
                    String text = "";
                    if (title.contains(":")) {
                        text = title + " " + valueStr;
                    } else {
                        text = title + ": " + valueStr;
                    }
                    

                    if (g2.getFont().getSize() > 15) {
                        if (i == 0) {
                            SwingUtil.drawString(g2, text, xLocation, (int) area.getY() - (int) Math.floor(4 * ratio) - adjust_RSI);
                        } else {
                            SwingUtil.drawString(g2, text, xLocation, (int) area.getY() - (int) Math.floor(2 * ratio)- adjust_RSI);
                        }
                    } else {
                        if (i == 0) {
                            g2.drawString(text, xLocation, (int) area.getY() - (int) Math.floor(4 * ratio));
                        } else {
                            g2.drawString(text, xLocation, (int) area.getY() - (int) Math.floor(2 * ratio));
                        }
                    }
                    xLocation = xLocation
                            + (int) (TextUtilities.getTextBounds(text, g2, g2.getFontMetrics()).getWidth())
                            + (int) Math.rint(5 * this.ratio);
                    if ("Vol".equals(tiName) && i == 0) {
                        break;
                    }
//                    if(this.isTV_Mode3 && titleIndex == 0) {
//                    	break;

                }
                if ("DMI".equalsIgnoreCase(tiName)) {
                    g2.setColor(this.dataModel.getCurrentColorConfig().getAppNormalTextColor());
                    DmiParameter dmi = (DmiParameter) para;
                    g2.drawString(dmi.getDayInterval() + " DMI", xLocation, (int) area.getY() - 2);
                } else if ("Stc2".equalsIgnoreCase(tiName) && this.dataModel != null) {
                    g2.setColor(this.dataModel.getCurrentColorConfig().getAppNormalTextColor());
                    SwingUtil.drawString(g2, "STC-Slow", xLocation, (int) area.getY() - 2);
                } else if ("Stc".equalsIgnoreCase(tiName) && this.dataModel != null) {
                    g2.setColor(this.dataModel.getCurrentColorConfig().getAppNormalTextColor());
                    SwingUtil.drawString(g2, "STC-Fast", xLocation, (int) area.getY() - 2);
                }
            }
        }
    }

    private int getIndexInSeries(Date curDate, String tiName, TimeSeries series) {
        if (series == null) {
            return -1;
        }
        return indexOfTimeInSeries(curDate, series);
    }

    public void setSelectorLineColor(Color selectorLineColor) {
        this.selectorLineColor = selectorLineColor;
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

    protected void drawSubPlotMarker(Graphics g) throws Exception {
        if (this.dataset == null || this.dataset.getItemCount(0) == 0) {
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
            PlotRenderingInfo plotRenderInfo = this.getChartRenderingInfo().getPlotInfo();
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

    public void setVerticalAxisTraceValue(double verticalAxisTraceValue, int index) {
        this.verticalAxisTraceValue = verticalAxisTraceValue;
        this.currentIndex = index;
    }

    public int getCurrentIndex() {
        return currentIndex;
    }

    public void setMouseOperationType(int type) {
        mouseOperationType = type;
    }

    public void setDataAccess(TIDataAccess tiDataAcess) {
        this.tiDataAcess = tiDataAcess;
    }

    public void setDataset(DefaultHighLowDataset dataset) {
        this.dataset = dataset;
    }

    public void setIndex2TIsMap(Map<Integer, List<String>> index2TIsMap) {
        this.index2TIsMap = index2TIsMap;
    }

    public void setFont() {
        plotTipFont = ResManager.getFont("ChartScreen.IndexTextFont");
    }

    public void setRatio(double ratio, double xRatio, double yRatio) {
        this.ratio = ratio;
    }

    public DataModel getDataModel() {
        return this.dataModel;
    }

    public void setDataModel(DataModel model) {
        this.dataModel = model;
    }

    public void setCurrOperationAnnotation(BaseXYAnnotation annotation) {
        this.currOperationAnnotation = annotation;
    }

    public BaseXYAnnotation getCurrOperationAnnotation() {
        return currOperationAnnotation;
    }

    public void clearAnnotationParameter() {
        if (currOperationAnnotation != null) {
            
            if(currOperationAnnotation instanceof LevelLineAnnotation) {

            	
            		((LevelLineAnnotation) currOperationAnnotation).setHightStroke(null);
            		//this.backupStroke = null;
            	
            } else if (currOperationAnnotation instanceof EllipseAnnotation) {

        	
	        } else {
	            	currOperationAnnotation.setStroke(ChartMouseListener.annotationStroke);	
	        }
        }
        currOperationAnnotation = null;
        this.plotAndAreaUnderMouse = null;
        this.isHighlight = false;
        this.moveStartPoint = false;
        this.moveEndPoint = false;
        this.moveParallelSecond = false;
        this.zoomArea = null;
        this.leftsideOffset = 0.0f;
        this.repaint();
    }

    public void setPlotAndAreaUnderMouse(Object[] plotAndAreaUnderMouse) {
        this.plotAndAreaUnderMouse = plotAndAreaUnderMouse;
    }

    public Object[] getPlotAndAreaUnderMouse() {
        return plotAndAreaUnderMouse;
    }

    public void setHighlight(boolean isHighlight) {
        this.isHighlight = isHighlight;
    }

    public void setMoveStartPoint(boolean moveStartPoint) {
        this.moveStartPoint = moveStartPoint;
    }

    public void setMoveParallelSecond(boolean moveParallelSecond) {
        this.moveParallelSecond = moveParallelSecond;
    }

    public void setLeftsideOffset(double leftsideOffset) {
    	this.leftsideOffset = leftsideOffset;
    }
    public double getLeftsideOffset() {
    	return this.leftsideOffset;
    }
    public void setMoveEndPoint(boolean moveEndPoint) {
        this.moveEndPoint = moveEndPoint;
    }

    public boolean isMoveStartPoint() {
        return moveStartPoint;
    }

    public boolean isMoveParallelSecond() {
        return moveParallelSecond;
    }

    public boolean isMoveEndPoint() {
        return moveEndPoint;
    }

    public void setZoomArea(Rectangle2D zoomArea) {
        this.zoomArea = zoomArea;
    }

    public void setColorConfig(ColorConfig colorConfig) {
        this.colorConfig = colorConfig;
    }

    public void drawLevelView(Graphics2D g2) {
        if (levelLineViewAnnotation == null || plotAndAreaUnderMouse == null) {
            return;
        }
        XYPlot curEditPlot = (XYPlot) plotAndAreaUnderMouse[0];
        Rectangle2D dataArea = (Rectangle2D) plotAndAreaUnderMouse[1];
        List plots = this.combinedPlot.getSubplots();
        PlotRenderingInfo plotRenderingInfo = this.getChartRenderingInfo().getPlotInfo();
        levelLineViewAnnotation.draw(g2, curEditPlot, dataArea, curEditPlot.getDomainAxis(),
                                     curEditPlot.getRangeAxis(), 0, plotRenderingInfo);
        g2.dispose();
    }

    public void setLevelLineView(LevelLineAnnotation annotation2) {
        this.levelLineViewAnnotation = annotation2;
        this.repaint();
    }
}
