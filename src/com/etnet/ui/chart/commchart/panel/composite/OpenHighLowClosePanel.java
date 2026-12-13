package com.etnet.ui.chart.commchart.panel.composite;

import java.awt.Color;
import java.awt.Font;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.TimeZone;

import org.jfree.data.xy.DefaultHighLowDataset;

import com.etnet.client.IQClient;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.structformatter.chartformatter.grouping.GroupingController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.chart.commchart.bean.ChartDataUtil;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.layout.TableLayout;
import com.etnet.ui.util.IndexFutureUtil;

public class OpenHighLowClosePanel extends IQPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    protected IQLabel chartInfoChartTypeLabel = new IQLabel();
    private IQLabel chartInfoTimeLabel = new IQLabel();
    protected IQLabel chartInfoOTipLabel = new IQLabel();
    private IQLabel chartInfoOLabel = new IQLabel();
    protected IQLabel chartInfoCTipLabel = new IQLabel();
    private IQLabel chartInfoCLabel = new IQLabel();
    protected IQLabel chartInfoHTipLabel = new IQLabel();
    private IQLabel chartInfoHLabel = new IQLabel();
    protected IQLabel chartInfoLTipLabel = new IQLabel();
    private IQLabel chartInfoLLabel = new IQLabel();
    private DateFormat timeFormat;
    
    private DecimalFormat forexFormat = new DecimalFormat("#0.0000");
    private DecimalFormat stockFormat = new DecimalFormat("#0.000");
    private DecimalFormat twoDecimalFormat = new DecimalFormat("#0.00");
    private DecimalFormat futureFormat = new DecimalFormat("#0");
    private String currentCode;
    private String timeTitleKey;
    String timeType = null;
    
    public static String SINGLE_CHART = "singleChart";
    public static String DUAL_CHART = "singleChart";
    private String headerType = SINGLE_CHART;
    int showStyle = 0;
    public OpenHighLowClosePanel(boolean isTV_Mode3, String headerType) {
		this.isTV_Mode3 = isTV_Mode3;
		this.headerType = headerType;
        createGUI();
        this.setOpaque(false);
        this.setColor();
    }

    public OpenHighLowClosePanel(String headerType) {
      this(false, headerType);
    }
    private void createGUI() {
        chartInfoChartTypeLabel.setHorizontalAlignment(IQLabel.RIGHT);
        chartInfoTimeLabel.setHorizontalAlignment(IQLabel.CENTER);
        chartInfoOLabel.setHorizontalAlignment(IQLabel.LEFT);
        chartInfoHLabel.setHorizontalAlignment(IQLabel.LEFT);
        chartInfoLLabel.setHorizontalAlignment(IQLabel.LEFT);
        chartInfoCLabel.setHorizontalAlignment(IQLabel.LEFT);

        chartInfoChartTypeLabel.setText("Daily");
        chartInfoTimeLabel.setText("");

        this.setLayout();
        this.add(chartInfoTimeLabel, "1, 1");
        this.add(chartInfoOTipLabel, "3, 1");
        this.add(chartInfoOLabel, "4, 1");
        this.add(chartInfoHTipLabel, "6, 1");
        this.add(chartInfoHLabel, "7, 1");
        this.add(chartInfoLTipLabel, "9, 1");
        this.add(chartInfoLLabel, "10, 1");
        this.add(chartInfoCTipLabel, "12, 1");
        this.add(chartInfoCLabel, "13, 1");
        this.add(chartInfoChartTypeLabel, "0, 1");
        
        if(this.isTV_Mode3) {
        	setVisible_OHLC_Time();
        }
    }

    public void setShowStyle(int showStyle) {
    	this.showStyle = showStyle;
    	// openHighLowClosePanel.setShowStyle(showStyle);
    	boolean isVisible = ((this.showStyle & ResManager.TV3_SHOW_OHLC) != 0);
    	setVisible_OHLC_Time();
    }

    
    public void setVisible_OHLC_Time() {
        if(this.isTV_Mode3) {
        	boolean isVisible = ((this.showStyle & ResManager.TV3_SHOW_OHLC) != 0);
        	
            chartInfoOTipLabel.setVisible(isVisible);
            chartInfoOLabel.setVisible(isVisible);
            
            chartInfoCTipLabel.setVisible(isVisible);
            chartInfoCLabel.setVisible(isVisible);
            
            chartInfoHTipLabel.setVisible(isVisible);
            chartInfoHLabel.setVisible(isVisible);
            
            chartInfoLTipLabel.setVisible(isVisible);
            chartInfoLLabel.setVisible(isVisible);
            
            isVisible = ((this.showStyle & ResManager.TV3_SHOW_TIME) != 0);
            
            chartInfoTimeLabel.setVisible(isVisible);
        }
    	
    }
    
    protected void setLayout() {
        double nameRatiao = 0.035;
        double valueRatiao = 0.08;
        double splitRatio = 0.01;
        this.setLayout(new TableLayout(new double[][] {
                { 0.06, 0.17, splitRatio, nameRatiao, valueRatiao, splitRatio, nameRatiao, valueRatiao, splitRatio,
                        nameRatiao, valueRatiao, splitRatio, nameRatiao, valueRatiao, TableLayout.FILL, 0.13 },
                { TableLayout.FILL, 14 / 15d } }));
    }

    public void changeLayout(double chartTypeRatio, double timeRatio, double nameRatiao, double valueRatiao) {
        double splitRatio = 0.02;
        this.setLayout(new TableLayout(new double[][] {
                { chartTypeRatio, timeRatio, splitRatio, nameRatiao, valueRatiao, splitRatio, nameRatiao, valueRatiao,
                        splitRatio, nameRatiao, valueRatiao, splitRatio, nameRatiao, valueRatiao, TableLayout.FILL,
                        0.13 }, { TableLayout.FILL, 14 / 15d } }));
        this.removeAll();
        this.add(chartInfoTimeLabel, "1, 1");
        this.add(chartInfoOTipLabel, "3, 1");
        this.add(chartInfoOLabel, "4, 1");
        this.add(chartInfoHTipLabel, "6, 1");
        this.add(chartInfoHLabel, "7, 1");
        this.add(chartInfoLTipLabel, "9, 1");
        this.add(chartInfoLLabel, "10, 1");
        this.add(chartInfoCTipLabel, "12, 1");
        this.add(chartInfoCLabel, "13, 1");
        this.add(chartInfoChartTypeLabel, "0, 1");
        this.revalidate();
        this.repaint();
    }

    @Override
    public void clearData() {
        chartInfoTimeLabel.setText("");
        chartInfoOLabel.setText("");
        chartInfoHLabel.setText("");
        chartInfoLLabel.setText("");
        chartInfoCLabel.setText("");
    }

    public void freshValue(DefaultHighLowDataset dataset, int index, String realyTime) {
    	long realyTime_long = 0;
    	freshValue( dataset, index, realyTime, realyTime_long);
    }
    
    public void freshValue(DefaultHighLowDataset dataset, int index, String realyTime, long realyTime_long) {
        if (dataset == null || dataset.getItemCount(0) <= 0 || this.currentCode == null) {
            this.clearData();
            return;
        }
        int itemCount = dataset.getItemCount(0);

        if (index < 0 || index >= itemCount) {
            index = itemCount - 1;
        }
        
        // System.err.println("realyTime=" + realyTime);
        if (index == itemCount - 1 && realyTime != null && !"".equals(realyTime)) {
            SimpleDateFormat sdf = ETChartUtil.getDateFormat_GMT8("yyyyMMddHHmm");
            boolean daily_mode = false;
	    	if(IChart.TIME_TYPE_DAILY.equalsIgnoreCase(timeType)
	    			|| IChart.TIME_TYPE_WEEKLY.equalsIgnoreCase(timeType)
	    			|| IChart.TIME_TYPE_MONTHLY.equalsIgnoreCase(timeType)) {
	    		daily_mode = true;
	    	}
	    	
            TimeZone zone = ETChartUtil.getTimeZone(currentCode, daily_mode);
            sdf.setTimeZone(zone);
            
            String gmt_label = "";
            if(zone == IQClient.timeZone_GMT0) {
            	// gmt_label = " (GMT-0)";
            }
            
//			if(DataLoadScreen.isFOREX(this.currentCode)) {
//				sdf = ETChartUtil.getDateFormat_GMT0("yyyyMMddHHmm");
//			}
            
            Date date = null;
            Long dateOfData_long =  (long) dataset.getXValue(0, index);  //Data in dataset is wrong. 
            Date dateOfData = new Date(dateOfData_long);
            try {
            	if(realyTime_long > 0) {
            		date = new Date(realyTime_long);
            	} else {
            		date = sdf.parse(realyTime);
            	}
            } catch (ParseException e) {
                date = new Date((long) dataset.getXValue(0, index));
            }
            

            timeFormat.setTimeZone(zone);
            if (date.getTime() <= dateOfData.getTime()) {
                chartInfoTimeLabel.setText(timeFormat.format(date) + gmt_label);
            } else {
                chartInfoTimeLabel.setText(timeFormat.format(dateOfData) + gmt_label);
            }
        } else {
            chartInfoTimeLabel.setText(timeFormat.format(((DefaultHighLowDataset) dataset).getXDate(0, index)));
        }
        
        if (this.currentCode.startsWith(GroupingController.FOREX_FLAG)) {
            chartInfoOLabel
                    .setText(forexFormat.format(ETChartUtil.roundNumber(dataset.getOpenValue(0, index), 4)));
            chartInfoHLabel
                    .setText(forexFormat.format(ETChartUtil.roundNumber(dataset.getHighValue(0, index), 4)));
            chartInfoLLabel.setText(forexFormat.format(ETChartUtil.roundNumber(dataset.getLowValue(0, index), 4)));
            chartInfoCLabel.setText(forexFormat
                    .format(ETChartUtil.roundNumber(dataset.getCloseValue(0, index), 4)));
        } else  if (StaticDataController.isAShareCode(this.currentCode)) {
            chartInfoOLabel
                    .setText(twoDecimalFormat.format(ETChartUtil.roundNumber(dataset.getOpenValue(0, index), 2)));
            chartInfoHLabel
                    .setText(twoDecimalFormat.format(ETChartUtil.roundNumber(dataset.getHighValue(0, index), 2)));
            chartInfoLLabel.setText(twoDecimalFormat.format(ETChartUtil.roundNumber(dataset.getLowValue(0, index), 2)));
            chartInfoCLabel.setText(twoDecimalFormat
                    .format(ETChartUtil.roundNumber(dataset.getCloseValue(0, index), 2)));
        } else if (IndexFutureUtil.containDisplayCodeOrRealCode(this.currentCode)) {
            String displayCode = IndexFutureUtil.realCode2DisplayCode(this.currentCode);
            displayCode = displayCode == null ? this.currentCode : displayCode;
            if (displayCode.startsWith("F")) {
                chartInfoOLabel
                        .setText(futureFormat.format(ETChartUtil.roundNumber(dataset.getOpenValue(0, index), 2)));
                chartInfoHLabel
                        .setText(futureFormat.format(ETChartUtil.roundNumber(dataset.getHighValue(0, index), 2)));
                chartInfoLLabel.setText(futureFormat.format(ETChartUtil.roundNumber(dataset.getLowValue(0, index), 2)));
                chartInfoCLabel.setText(futureFormat
                        .format(ETChartUtil.roundNumber(dataset.getCloseValue(0, index), 2)));
            } else {
                chartInfoOLabel.setText(twoDecimalFormat.format(ETChartUtil.roundNumber(dataset.getOpenValue(0, index),
                                                                                        2)));
                chartInfoHLabel.setText(twoDecimalFormat.format(ETChartUtil.roundNumber(dataset.getHighValue(0, index),
                                                                                        2)));
                chartInfoLLabel.setText(twoDecimalFormat.format(ETChartUtil.roundNumber(dataset.getLowValue(0, index),
                                                                                        2)));
                chartInfoCLabel.setText(twoDecimalFormat.format(ETChartUtil
                        .roundNumber(dataset.getCloseValue(0, index), 2)));
            }
        } else {
            chartInfoOLabel.setText(stockFormat.format(ETChartUtil.roundNumber(dataset.getOpenValue(0, index), 3)));
            chartInfoHLabel.setText(stockFormat.format(ETChartUtil.roundNumber(dataset.getHighValue(0, index), 3)));
            chartInfoLLabel.setText(stockFormat.format(ETChartUtil.roundNumber(dataset.getLowValue(0, index), 3)));
            chartInfoCLabel.setText(stockFormat.format(ETChartUtil.roundNumber(dataset.getCloseValue(0, index), 3)));
        }
    }

    public void setStockFormat(DecimalFormat stockFormat) {
        this.stockFormat = stockFormat;
    }

    public void setTimeType(String timeType) {
    	this.timeType = timeType;
    	
    	// System.err.println("---- this.timeType=" + this.timeType);
    	
        timeFormat = ChartDataUtil.getOPHLDateFormat(timeType);
    }

    public void setColor() {
	if(!this.isTV_Mode3) {
	    Color tipFgColor = ResManager.getColor("ChartTextColor");
        Color tipValFgColor = ResManager.getColor("ChartValueTextColor");
        setColorForLabel(tipFgColor, tipValFgColor);

        } else {

        Color tipFgColor = ResManager.getColor("ChartTextColor_TV3");

        Color tipValFgColor = ResManager.getColor("ChartValueTextColor_TV3"); 
        setColorForLabel(tipFgColor, tipValFgColor);
        
        Color outsideColor =  ResManager.getColor("MainChartOuterColor_TV3");
        this.setBackground(outsideColor);
        this.setOpaque(true);
		}
        

    }

    public void setColorForLabel(Color tipFgColor, Color tipValFgColor) {
        chartInfoTimeLabel.setForeground(tipFgColor);
        chartInfoOTipLabel.setForeground(tipFgColor);
        chartInfoHTipLabel.setForeground(tipFgColor);
        chartInfoLTipLabel.setForeground(tipFgColor);
        chartInfoCTipLabel.setForeground(tipFgColor);
        chartInfoChartTypeLabel.setForeground(tipFgColor);
        chartInfoOLabel.setForeground(tipValFgColor);
        chartInfoHLabel.setForeground(tipValFgColor);
        chartInfoLLabel.setForeground(tipValFgColor);
        chartInfoCLabel.setForeground(tipValFgColor);
    }

    public void setOHLCTipText() {
        chartInfoOTipLabel.setText("Op:");
        chartInfoHTipLabel.setText("Hi:");
        chartInfoLTipLabel.setText("Lo:");
        chartInfoCTipLabel.setText("Cl:");
    }

    public void setText() {
    	
        chartInfoOTipLabel.setText(ResManager.getText("OpenStr"));
        chartInfoHTipLabel.setText(ResManager.getText("HighStr"));
        chartInfoLTipLabel.setText(ResManager.getText("LowStr"));
        chartInfoCTipLabel.setText(ResManager.getText("CloseStr"));
        if (this.timeTitleKey != null) {
            setChartTimeTypeTitle(this.timeTitleKey);
        }
    }

    public void setFont() {
        Font tipNameFont = ResManager.getFont("ChartScreen.OHLCNameFont");
        Font tipValueFont = ResManager.getFont("ChartScreen.OHLCValueFont");
        setFontForLabel(tipNameFont, tipValueFont);
    }

    public void setFontForLabel(Font nameFont, Font valueFont) {
        chartInfoChartTypeLabel.setBaseFont(nameFont);
        chartInfoTimeLabel.setBaseFont(valueFont);
        chartInfoOTipLabel.setBaseFont(nameFont);
        chartInfoHTipLabel.setBaseFont(nameFont);
        chartInfoLTipLabel.setBaseFont(nameFont);
        chartInfoCTipLabel.setBaseFont(nameFont);
        chartInfoOLabel.setBaseFont(valueFont);
        chartInfoHLabel.setBaseFont(valueFont);
        chartInfoLLabel.setBaseFont(valueFont);
        chartInfoCLabel.setBaseFont(valueFont);
    }

    public void setChartTimeTypeTitle(String timeTitleKey) {
        this.timeTitleKey = timeTitleKey;
        chartInfoChartTypeLabel.setText(ResManager.getText(timeTitleKey));
    }

    public void setColor(Color normalTextColor, Color valueColor, Color bgColor) {
        setColorForLabel(normalTextColor, valueColor);
        if (bgColor != null) {
            this.setOpaque(true);
            this.setBackground(bgColor);
        }
    }

    public void setCode(String currentCode) {
        this.currentCode = currentCode;
    	if(timeType != null) {
	    	timeFormat = ChartDataUtil.getOPHLDateFormat(timeType);
	    	// timeFormat.setTimeZone(IQClient.timeZone_GMT8);
	    	//Arraylist<String> daily_list = new ArrayList<String>();
	    	boolean daily_mode = false;
	    	if(IChart.TIME_TYPE_DAILY.equalsIgnoreCase(timeType)
	    			|| IChart.TIME_TYPE_WEEKLY.equalsIgnoreCase(timeType)
	    			|| IChart.TIME_TYPE_MONTHLY.equalsIgnoreCase(timeType)) {
	    		daily_mode = true;
	    	}
	    	TimeZone zone = ETChartUtil.getTimeZone(currentCode, daily_mode);
	    	
	    	// System.err.println("..~~~~~~~~~~~~~SetCode.. zone=" + zone);
	    	
	    	timeFormat.setTimeZone(zone);
    	}
    }
}
