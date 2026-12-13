package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import org.jfree.chart.axis.AxisLocation;
import org.jfree.chart.axis.AxisSpace;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.renderer.xy.StandardXYItemRenderer;
import org.jfree.chart.renderer.xy.XYAreaRenderer;
import org.jfree.ui.RectangleInsets;
import org.jfree.util.UnitType;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.SingleChartPanel;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.chart.commchart.panel.mini.CommonNoTIMiniChartPanel;
import com.etnet.ui.chart.commchart.panel.mini.FutureMiniChartPanel;
import com.etnet.ui.chart.commchart.panel.mini.builder.FutureMiniChartBuilder;
import com.etnet.ui.comm.HandCursorMouseListener;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQLineLabel;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.Formatter;

/**
 * This panel display 5-Minute Chart of security.
 * 
 * @author IQ team
 */
public class FiveMinChartPanel4SQ extends IQPanel {
    private CommonNoTIMiniChartPanel fiveMunitCompareChart;
    private FutureMiniChartPanel futureChart;
    boolean isFutureChartActive = false;
    
//    public SingleChartPanel singleChart;
//    public SingleChartPanel singleChart1;
    IQLabel HeadLable = new IQLabel();
    IQLabel HeadLable1 = new IQLabel();
    IQLabel HeadLable2 = new IQLabel();
    IQLabel HeadLable3 = new IQLabel();
    
    IQLabel legendLable1 = new IQLineLabel();    
    IQLabel legendLable2 = new IQLineLabel();
    IQLabel legendLable3 = new IQLineLabel();
    
    JPanel topPanel = new JPanel();
    private Font titleBarSmallFont;
    

    public FiveMinChartPanel4SQ() {
        this.createGUI();
        this.setColor();
        initChartLinks();
    }

    private void initChartLinks() {
        linkToBigChart(fiveMunitCompareChart, "TIME_INTERVAL", "I5S2", null);
        //linkToBigChart(dailyChart.getWithTIChartPanel(), "TIME_INTERVAL", "I100");
        linkToBigChart(futureChart, "TIME_INTERVAL", "I5S2","HSIS.HSI"); //String code = "HSIS.HSI";
    }
    
    private void linkToBigChart(JComponent comp, final String chartTimeType, final String Field, final String carryCode) {
        HandCursorMouseListener mouseAction = new HandCursorMouseListener() {
            public void mouseClicked(MouseEvent e) {
                String code = screen.getCode();
                if(carryCode != null){
                	code = carryCode;
                }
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
    
    public void changeMargin(){
    	double top = 6d * IQController.embedIQRatio;
    	double left = 5.0;
    	double bottom = 8d;
    	double right= 6.0;
    	
    	//RectangleInsets insets = new RectangleInsets(UnitType.RELATIVE, top, left, bottom, right);
    	RectangleInsets insets = new RectangleInsets(UnitType.ABSOLUTE, top, left, bottom, right);
    	
    	fiveMunitCompareChart.getCombinedPlot().setInsets(insets);
    	futureChart.getCombinedPlot().setInsets(insets);
    }
    
    private void createGUI() {
    	//createDailyChartTopPanel();
        // JPanel panel = new JPanel();
    	
        XYAreaRenderer render = new XYAreaRenderer(XYAreaRenderer.AREA, null, null);
        render.setOutline(true);
        
//        singleChart = new SingleChartPanel("", null, render, AxisLocation.BOTTOM_OR_RIGHT);
//        singleChart.setSQScreen(true);
//
//        singleChart.InitFiveGui();
//
//        Component component[] = singleChart.getComponents();
//        for (int counter = 0; counter < component.length; counter++) {
//            Component c = component[counter];
//            c.addMouseListener(new HandCursorMouseListener() {
//                public void mouseClicked(MouseEvent e) {
//                    String code = screen.getCode();
//                    Map<Object, Object> paramMap = IQController.getInstance().getParamMap(IQClient.CHART_ID);
//                    paramMap.put("TIME_INTERVAL", "I5S2");
//                    paramMap.put(StaticConst.SCREENPARAM_CODE, code);
//                    IQController.getInstance().userPressedMenuitem(IQClient.CHART_ID, paramMap);
//                }
//            });
//        }
        
        
//        singleChart1 = new SingleChartPanel("", null, new StandardXYItemRenderer(), AxisLocation.BOTTOM_OR_RIGHT);
//        singleChart1.InitFiveGui();
//        singleChart1.setSQScreen(true);
//        component = singleChart1.getComponents();
//        for (int counter = 0; counter < component.length; counter++) {
//            Component c = component[counter];
//            c.addMouseListener(new HandCursorMouseListener() {
//                public void mouseClicked(MouseEvent e) {
//                    String code = "HSIS.HSI";
//                    Map<Object, Object> paramMap = IQController.getInstance().getParamMap(IQClient.CHART_ID);
//                    paramMap.put("TIME_INTERVAL", "I5S2");
//                    paramMap.put(StaticConst.SCREENPARAM_CODE, code);
//                    IQController.getInstance().userPressedMenuitem(IQClient.CHART_ID, paramMap);
//                }
//            });
//        }
//        DecimalFormat df1 = new DecimalFormat("0");
//        singleChart1.SetDisMode(df1);

        HeadLable2.setText("HSI");
        HeadLable3.setText("FHSI");
        legendLable1.setOpaque(true);
        legendLable2.setOpaque(true);
        legendLable3.setOpaque(true);

        Font font = new Font("", Font.BOLD, 13);
        HeadLable.setBaseFont(titleBarSmallFont);
        HeadLable1.setBaseFont(font);
        HeadLable2.setBaseFont(font);
        HeadLable3.setBaseFont(font);

        HeadLable.setVerticalAlignment(SwingConstants.CENTER);
        legendLable1.setVerticalAlignment(SwingConstants.CENTER);
        HeadLable1.setVerticalAlignment(SwingConstants.CENTER);
        legendLable2.setVerticalAlignment(SwingConstants.CENTER);
        HeadLable2.setVerticalAlignment(SwingConstants.CENTER);
        legendLable3.setVerticalAlignment(SwingConstants.CENTER);
        HeadLable3.setVerticalAlignment(SwingConstants.CENTER);

        double n = 10.0D;
        topPanel.setLayout(new TableLayout(new double[][] {
                { 5, 2.3 / n, 10, 1 / n, 10, 1.2 / n, 10, 1 / n, 10, 1 / n, 10, 1 / n, 10, TableLayout.FILL, 5 },
                { TableLayout.FILL, 1, TableLayout.FILL } }));
        topPanel.add(HeadLable, "1, 0, 1, 2");
        topPanel.add(legendLable1, "3, 1");
        topPanel.add(HeadLable1, "5, 0, 5, 2");
        topPanel.add(legendLable2, "7, 1");
        topPanel.add(HeadLable2, "9, 0, 9, 2");
        if (getFutureRight()) {
            topPanel.add(legendLable3, "11, 1");
            topPanel.add(HeadLable3, "13, 0, 13, 2");
        }
        
        futureChart = new FutureMiniChartBuilder().buildSimpleFutureChart();
        fiveMunitCompareChart = new CommonNoTIMiniChartPanel(IChart.TIME_TYPE_5_MIN, IChart.SHAPE_TYPE_AREA);
        // panel.setOpaque(false);
        
        fiveMunitCompareChart.setChartLeftRightGap(0, 0);//orginal=6,40
        futureChart.setChartLeftRightGap(0, 0);//orginal=8,30--> left adjust =2,
		changeMargin();
//        
//        fiveMunitCompareChart.setChartTopBottomGap(10, 16);
//        futureChart.setChartTopBottomGap(10, 16);
        


        topPanel.setOpaque(true);
        final double wholePanelHeight = 155d;

        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL, 2, TableLayout.FILL },
                { 22d / wholePanelHeight, TableLayout.FILL } }));
        // panel.setBackground(Color.BLUE);
        this.add(topPanel, "0,0,2,0");
        this.add(fiveMunitCompareChart, "0,1");
        this.add(futureChart, "2,1");
    }

    public void changeSecCode(String newCode) {
    	
        HeadLable1.setText(Util.formatCode(newCode));
        List<String> compareCodeList = new ArrayList<String>();
        compareCodeList.add(newCode);
        fiveMunitCompareChart.changeSecCode(compareCodeList);
        
        this.sendFutureRequest();
        
        // System.err.println("----legendLable1.font--="  + legendLable1.getFont()
        // +"\t text =" + legendLable1.getText());
        
        // changeMargin();
    }
    
    public void sendFutureRequest() {
    	if (!isFutureChartActive) {
    		isFutureChartActive = true;
	        List<String> codeList = new ArrayList<String>();
	        List<String> monthList = StaticDataController.getFutureMonth("HSI");
	        if (monthList != null) {
	            Collections.sort(monthList);
	            codeList.add("HSI." + monthList.get(0));
	        }
	        codeList.add("HSIS.HSI");
	        futureChart.changeSecCode(codeList);
    	}
    }
    
    @Override
    public void active() {
    	this.sendFutureRequest();
        this.changeSecCode(screen.getCode()); //Stock chart.
    }
    
    @Override
    public void inactive() {
    	if (isFutureChartActive) {
	    	isFutureChartActive = false;
	        futureChart.stopRequest();
    	}
        
        fiveMunitCompareChart.stopRequest();
    }

    public void refresh(DataStruct obj) {
        if (obj == null)
            return;

//        singleChart.refresh(obj);
//        singleChart1.refresh(obj);
    }

    @Override
    public void clearData() {
    	// fiveMunitCompareChart.clearChartData();
    }

    private boolean getFutureRight() {
        return IQClient.getInstance().getAccessRightController().hasFutureDisRight();
    }

    public void setColor() {
        Color backgroundColour = ResManager.getColor("BackgroundColour");
        Color titleBarBGColor = ResManager.getColor("TitleBarBGColor");
        Color titleTextColor = ResManager.getColor("TitleTextColor");

        Color colorConfig = ResManager.getColor("SingleChartPanel.fivPlot.chartColor");
        Color stockSeriesColour = new Color(colorConfig.getRed(), colorConfig.getGreen(), colorConfig.getBlue(), 192);

        Color chartPanelBgColor = ResManager.getColor("DailyMiniChartPanel.BgColor");

        Color hsiSeriesColour = ResManager.getColor("SmallChart.5_Min.HSISeriesColor");

        Color fhsiSeriesColour = ResManager.getColor("SmallChart.5_Min.FHSISeriesColor");
        topPanel.setBackground(titleBarBGColor);
        this.setBackground(backgroundColour);
        
        
        legendLable1.setBackground(stockSeriesColour);

        // singleChart1.SetColor(0, hsiSeriesColour);
        legendLable2.setBackground(hsiSeriesColour);

        // singleChart1.SetColor(1, fhsiSeriesColour);
        legendLable3.setBackground(fhsiSeriesColour);
        
        // singleChart1.setSeriesColor4HSIAndFHSI(hsiSeriesColour, fhsiSeriesColour);

        HeadLable.setForeground(titleTextColor);
        HeadLable1.setForeground(titleTextColor);
        HeadLable2.setForeground(titleTextColor);
        HeadLable3.setForeground(titleTextColor);
        // singleChart.setBackground(chartPanelBgColor);
        // singleChart1.setBackground(chartPanelBgColor);
        this.setBackground(chartPanelBgColor);

        // Stock Chart        
        fiveMunitCompareChart.setColor();
        fiveMunitCompareChart.setComparisonRowColors(new Color[] { stockSeriesColour,
                ResManager.getColor("MiniChart.SSEColor") });

        // Future Chart 
        futureChart.setColor();
        futureChart.setMiniFutureChartColor(fhsiSeriesColour, hsiSeriesColour);
        
    }

    public void SetText(String code) {
        HeadLable1.setText(Formatter.format5DigitCode(code));
        fiveMunitCompareChart.setText();
    }

    public void setText() {
        futureChart.setText();
        HeadLable.setText(ResManager.getText("SingleQuoteScreen.fiveMinChartTxt"));
    }

    public void setFont() {
        futureChart.setFont();
        fiveMunitCompareChart.setFont();
        
        titleBarSmallFont = ResManager.getFont("TitleBarSmallFont");
        HeadLable.setBaseFont(titleBarSmallFont);
        if (!this.screen.isBelongToFIQ()) {
        	
            // Font font = new Font("", Font.BOLD, 11);
            Font font = ResManager.getFont("TableNumberFont");
            HeadLable1.setBaseFont(font);
            HeadLable2.setBaseFont(font);
            HeadLable3.setBaseFont(font);
        }
    }

    @Override
    public void setScreen(Screen screen) {
        super.setScreen(screen);
        if (!this.screen.isBelongToFIQ()) {
//            singleChart.setScreen(screen);
//            singleChart1.setScreen(screen);
            relayoutForMIQ();
        }
    }

    private void relayoutForMIQ() {
        JPanel panel = new JPanel();
        double n = 10.0D;
        panel.setLayout(new TableLayout(new double[][] {
                { 5, 3 / n, 10, 0.8 / n, 10, 2 / n, 10, 0.8 / n, 10, 1 / n, 10, 0.8 / n, 10, TableLayout.FILL, 5 },
                { TableLayout.FILL, 1, TableLayout.FILL } }));
        panel.add(HeadLable, "1, 0, 1, 2");
        panel.add(legendLable1, "3, 1");
        panel.add(HeadLable1, "5, 0, 5, 2");
        panel.add(legendLable2, "7, 1");
        panel.add(HeadLable2, "9, 0, 9, 2");
        if (getFutureRight()) {
            panel.add(legendLable3, "11, 1");
            panel.add(HeadLable3, "13, 0, 13, 2");
        }
        panel.setOpaque(false);

        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL, 2, TableLayout.FILL },
                { 1.0 / 8, TableLayout.FILL } }));
        this.add(panel, "0,0,2,0");
        
//      this.add(singleChart, "0,1");
//      this.add(singleChart1, "2,1");
        
    }
    
}

