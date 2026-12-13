package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainMap4Warrant;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.SingleChartPanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;

/**
 * This panel display Warrant chart data.
 * 
 * @author IQ team
 */
public class OutQtyLPChartPanel extends IQPanel {
    public SingleChartPanel singleChart;
    public SingleChartPanel singleChart1;
    public SingleChartPanel singleChart2;
    private String currenCode = "";
    private IQLabel oLable1;
    private IQLabel oLable2;
    private IQLabel oLable3;
    private IQLabel tLable1;
    private IQLabel tLable2;
    private IQLabel thLable1;
    private IQLabel thLable2;
    private IQLabel thLable4;
    IQLabel legendLable1 = new IQLabel();
    IQLabel legendLable2 = new IQLabel();
    IQLabel legendLable3 = new IQLabel();
    IQLabel legendLable2_1 = new IQLabel();
    IQLabel legendLable2_2 = new IQLabel();
    IQLabel legendLable3_1 = new IQLabel();
    IQLabel legendLable3_2 = new IQLabel();
    IQLabel legendLable3_3 = new IQLabel();
    IQLabel legendLable3_4 = new IQLabel();
    IQLabel legendLable3_5 = new IQLabel();
    IQLabel legendLable3_6 = new IQLabel();
    IQLabel legendLable3_7 = new IQLabel();

    public OutQtyLPChartPanel() {
        this.createGUI();
        this.mappingFieldToComponent();
    }

    private void createGUI() {
        singleChart = new SingleChartPanel("", null);
        singleChart.InitWarrantGui();
        singleChart.SetColor(0, Color.RED);
        singleChart.SetType(0);
        singleChart.HideX();
        singleChart.setPlotBottomSpace(5);

        singleChart1 = new SingleChartPanel("", null);
        singleChart1.InitWarrantGui();
        singleChart1.SetColor(0, Color.RED);
        singleChart1.SetType(1);
        singleChart1.HideX();
        singleChart1.setPlotBottomSpace(5);

        singleChart2 = new SingleChartPanel("", null);
        singleChart2.InitWarrantGui();
        singleChart2.SetColor(0, Color.RED);
        singleChart2.SetType(2);

        JLabel topChartLabel = new JLabel("Top Chart", SwingConstants.CENTER);
        JLabel centerChartLabel = new JLabel("Center Chart", SwingConstants.CENTER);
        JLabel bottomChartLabel = new JLabel("Bottom Chart", SwingConstants.CENTER);
        topChartLabel.setOpaque(true);
        bottomChartLabel.setOpaque(true);
        centerChartLabel.setOpaque(true);
        topChartLabel.setBackground(Color.RED);
        centerChartLabel.setBackground(Color.GREEN);
        bottomChartLabel.setBackground(Color.BLUE);

        oLable1 = new IQLabel();
        oLable2 = new IQLabel();
        oLable3 = new IQLabel();
        tLable1 = new IQLabel();
        tLable2 = new IQLabel();
        thLable1 = new IQLabel();
        thLable2 = new IQLabel();
        thLable4 = new IQLabel();
        legendLable1.setOpaque(true);
        legendLable2.setOpaque(true);
        legendLable3.setOpaque(true);
        legendLable2_1.setOpaque(true);
        legendLable2_2.setOpaque(true);
        legendLable3_1.setOpaque(true);
        legendLable3_2.setOpaque(true);
        legendLable3_3.setOpaque(true);
        legendLable3_4.setOpaque(true);
        legendLable3_5.setOpaque(true);
        legendLable3_6.setOpaque(true);
        legendLable3_7.setOpaque(true);

        oLable1.setVerticalAlignment(SwingConstants.CENTER);
        oLable2.setVerticalAlignment(SwingConstants.CENTER);
        oLable3.setVerticalAlignment(SwingConstants.CENTER);
        tLable1.setVerticalAlignment(SwingConstants.CENTER);
        tLable2.setVerticalAlignment(SwingConstants.CENTER);
        thLable1.setVerticalAlignment(SwingConstants.CENTER);
        thLable2.setVerticalAlignment(SwingConstants.CENTER);
        thLable4.setVerticalAlignment(SwingConstants.CENTER);

        p1 = new JPanel();
        p2 = new JPanel();
        p3 = new JPanel();
        // p1.setBackground(Color.WHITE);
        // p2.setBackground(Color.WHITE);
        // p3.setBackground(Color.WHITE);
        p1.setOpaque(false);
        p2.setOpaque(false);
        p3.setOpaque(false);

        double n1 = 3.0D;
        p1LayoutForCBBC = new double[][] { { 0.5 / n1, 0.09 / n1, 0.9 / n1, 0.09 / n1, 0.9 / n1, TableLayout.FILL },
                { TableLayout.FILL, 3, TableLayout.FILL } };
        p1LayoutForWar = new double[][] {
                { 0.5 / n1, 0.09 / n1, 0.675 / n1, 0.09 / n1, 0.675 / n1, 0.09 / n1, 0.675 / n1, TableLayout.FILL },
                { TableLayout.FILL, 3, TableLayout.FILL } };
        // p1.setLayout(new TableLayout(new double[][] {
        // // { 0.5 / n1, 0.09 / n1, 0.675 / n1, 0.09 / n1, 0.675 / n1, 0.09 / n1, 0.675 / n1, TableLayout.FILL },
        // { 0.5 / n1, 0.09 / n1, 0.9 / n1, 0.09 / n1, 0.9 / n1, TableLayout.FILL },
        // { TableLayout.FILL, 3, TableLayout.FILL } }));
        p1.setLayout(new TableLayout(p1LayoutForCBBC));
        // p1.add(legendLable1, "1, 1");
        // p1.add(oLable1, "2, 0, 2, 2");
        p1.add(legendLable2, "1, 1");
        p1.add(oLable2, "2, 0, 2, 2");
        p1.add(legendLable3, "3, 1");
        p1.add(oLable3, "4, 0, 4, 2");

        double n3 = 3.0D;
        p2.setLayout(new TableLayout(new double[][] {
                { 0.5 / n3, 0.09 / n3, 0.9 / n3, 0.09 / n3, 0.9 / n3, TableLayout.FILL },
                { TableLayout.FILL, 3, TableLayout.FILL } }));
        p2.add(legendLable2_2, "1, 1");
        p2.add(tLable2, "2, 0, 2, 2");
        p2.add(legendLable2_1, "3, 1");
        p2.add(tLable1, "4, 0, 4, 2");

        double n2 = 3.0D;
        // p3.setLayout(new TableLayout(new double[][] { { 0.5 / n2, 0.1 / n2,
        // 0.9 / n2, 0.05 / n2, 0.05 / n2, 0.9 / n2, 0.05 / n2, 0.05 / n2, 0.5 /
        // n2, 0.05 / n2, 0.05 / n2, 1.3 / n2, TableLayout.FILL }, {
        // TableLayout.FILL, 2, TableLayout.FILL } }));
        p3
                .setLayout(new TableLayout(new double[][] {
                        { 0.5 / n2, 0.09 / n2, 0.48 / n2, 0.09 / n2, 0.09 / n2, 0.09 / n2, 0.6 / n2, 0.3 / n2,
                                0.09 / n2, 0.09 / n2, 0.09 / n2, 0.9 / n2, TableLayout.FILL },
                        { TableLayout.FILL, 3, TableLayout.FILL } }));
        p3.add(legendLable3_1, "1, 1");
        p3.add(thLable1, "2, 0, 2, 2");
        p3.add(legendLable3_2, "3, 1");
        p3.add(legendLable3_3, "4, 1");
        p3.add(legendLable3_4, "5, 1");
        p3.add(thLable2, "6, 0, 7, 2");
        p3.add(legendLable3_6, "8, 1");
        p3.add(legendLable3_7, "9, 1");
        p3.add(legendLable3_5, "10, 1");
        p3.add(thLable4, "11, 0, 11, 2");

        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL },
                { TableLayout.FILL, 0.03, TableLayout.FILL, 0.03, TableLayout.FILL, 0.03 } }));
        this.add(singleChart, "0, 0");
        this.add(p1, "0, 1");
        this.add(singleChart1, "0, 2");
        this.add(p2, "0, 3");
        this.add(singleChart2, "0, 4");
        this.add(p3, "0, 5");
        this.setBackground(Color.WHITE);
    }

    JPanel p1;
    JPanel p2;
    JPanel p3;

    public void update(ChartData chartData) {
        // System.out.println("update OutQtyLPChartPanel");
        // update OutQtyLPChart data in here
        if (chartData instanceof ChartMainMap4Warrant) {
            singleChart.updateWarrantChart(chartData);
            singleChart1.updateWarrantChart(chartData);
            singleChart2.updateWarrantChart(chartData);
        }
    }

    public void changeSecCode(String newCode) {
        if (currenCode != "") {
            singleChart.removeCode(currenCode);
            singleChart1.removeCode(currenCode);
            singleChart2.removeCode(currenCode);
        }
        singleChart.ClearData();
        singleChart1.ClearData();
        singleChart2.ClearData();
        singleChart.addCode(newCode);
        singleChart1.addCode(newCode);
        singleChart2.addCode(newCode);
        if (DataLoadScreen.getSecType(newCode) == DataLoadScreen.SEC_TYPE_CBBC) {
            // double n1 = 3.0D;
            // p1.setLayout(new TableLayout(new double[][] {
            // // { 0.5 / n1, 0.09 / n1, 0.675 / n1, 0.09 / n1, 0.675 / n1, 0.09 / n1, 0.675 / n1, TableLayout.FILL
            // // },
            // { 0.5 / n1, 0.09 / n1, 0.9 / n1, 0.09 / n1, 0.9 / n1, TableLayout.FILL },
            // { TableLayout.FILL, 3, TableLayout.FILL } }));
            p1.setLayout(new TableLayout(p1LayoutForCBBC));
            // p1.add(legendLable1, "1, 1");
            // p1.add(oLable1, "2, 0, 2, 2");
            p1.add(legendLable2, "1, 1");
            p1.add(oLable2, "2, 0, 2, 2");
            p1.add(legendLable3, "3, 1");
            p1.add(oLable3, "4, 0, 4, 2");
            singleChart.setSeriesVisible(0, 0, false);
        } else {
            // double n1 = 3.0D;
            // p1.setLayout(new TableLayout(
            // new double[][] {
            // { 0.5 / n1, 0.09 / n1, 0.675 / n1, 0.09 / n1, 0.675 / n1, 0.09 / n1, 0.675 / n1,
            // TableLayout.FILL },
            //
            // { TableLayout.FILL, 3, TableLayout.FILL } }));
        	Integer type = DataLoadScreen.getWarrantType(newCode);
        	p1.removeAll();
        	if(type == DataLoadScreen.SEC_TYPE_WAR_INL) {
	            //p1.setLayout(new TableLayout(p1LayoutForWar));
        		p1.setLayout(new TableLayout(p1LayoutForCBBC));
                p1.add(legendLable2, "1, 1");
                p1.add(oLable2, "2, 0, 2, 2");
                p1.add(legendLable3, "3, 1");
                p1.add(oLable3, "4, 0, 4, 2");
                singleChart.setSeriesVisible(0, 0, false);
        	}else{
	            p1.setLayout(new TableLayout(p1LayoutForWar));
	            p1.add(legendLable1, "1, 1");
	            p1.add(oLable1, "2, 0, 2, 2");
	            p1.add(legendLable2, "3, 1");
	            p1.add(oLable2, "4, 0, 4, 2");
	            p1.add(legendLable3, "5, 1");
	            p1.add(oLable3, "6, 0, 6, 2");
	            singleChart.setSeriesVisible(0, 0, true);
        	}

        }
        currenCode = newCode;
        this.sendHttpRequest();
        
        setText();
    }

    private void sendHttpRequest() {
        new Thread(new Runnable() {
            public void run() {
                screen.getCommandController().getWarrantata4Chart(screen.getCode(), screen);
            }
        }).start();
    }

    @Override
    public void clearData() {
        // TODO Auto-generated method stub
    }

    private String trimAixName(String text, String code) {
    	String returnString = text;
        if(code != null){
            int type = DataLoadScreen.getWarrantType(code);
            if (type == DataLoadScreen.SEC_TYPE_WAR_INL) {
            	String[] split = text.split("/");
            	if(split!= null && split.length >1  ){
            		returnString = split[1];
            	}
            	split = text.split("-");
            	if(split!= null && split.length >1  ){
            		returnString = split[1];
            	}
            }
        }
        return returnString;
    }

    public void setText() {
        oLable1.setText(ResManager.getText("SingleQuoteScreen.SmallChart.Warrant_Legend_IV"));
        oLable2.setText(ResManager.getText("SingleQuoteScreen.SmallChart.Warrant_Legend_HV"));
        oLable3.setText(ResManager.getText("SingleQuoteScreen.SmallChart.Warrant_Legend_Close"));
        tLable1.setText(ResManager.getText("SingleQuoteScreen.SmallChart.Warrant_Legend_PercentQty"));
        tLable2.setText(ResManager.getText("SingleQuoteScreen.SmallChart.Warrant_Legend_Qty"));
        thLable1.setText(ResManager.getText("SingleQuoteScreen.SmallChart.Warrant_Legend_Volume"));
        thLable2.setText(ResManager.getText("SingleQuoteScreen.SmallChart.Warrant_Legend_LP"));
        thLable4.setText(ResManager.getText("SingleQuoteScreen.SmallChart.Warrant_Legend_FutherIssue"));
        singleChart.setTextForWarrant();
        singleChart1.setTextForWarrant();
        singleChart2.setTextForWarrant();
    }

    public void setFont() {
        Font chartLegendFont = ResManager.getFont("SmallChartLegendFont");
        oLable1.setBaseFont(chartLegendFont);
        oLable2.setBaseFont(chartLegendFont);
        oLable3.setBaseFont(chartLegendFont);
        tLable1.setBaseFont(chartLegendFont);
        tLable2.setBaseFont(chartLegendFont);
        thLable1.setBaseFont(chartLegendFont);
        thLable2.setBaseFont(chartLegendFont);
        thLable4.setBaseFont(chartLegendFont);
    }

    public void setColor() {
        Color backgroundColour = ResManager.getColor("BackgroundColour");
        this.setBackground(backgroundColour);
        singleChart.setColor();
        singleChart1.setColor();
        singleChart2.setColor();

        Color IVColor = ResManager.getColor("SmallChart.Warrant.IVColor");
        Color HVColor = ResManager.getColor("SmallChart.Warrant.HVColor");
        Color closeColor = ResManager.getColor("SmallChart.Warrant.closeColor");
        legendLable1.setBackground(IVColor);
        legendLable2.setBackground(HVColor);
        legendLable3.setBackground(closeColor);
        singleChart.setSeriesColor4WarrantIVHV(IVColor, HVColor, closeColor);
        Color qtyColor = ResManager.getColor("SmallChart.Warrant.qtyColor");
        Color percentQtyColor = ResManager.getColor("SmallChart.Warrant.percentQtyColor");
        legendLable2_1.setBackground(percentQtyColor);
        legendLable2_2.setBackground(qtyColor);
        singleChart1.setSeriesColor4WarrantQty(qtyColor, percentQtyColor);
        Color volumeColor = ResManager.getColor("SmallChart.Warrant.volumeColor");
        Color soldColor = ResManager.getColor("SmallChart.Warrant.soldColor");
        Color boughtColor = ResManager.getColor("SmallChart.Warrant.boughtColor");
        Color othersColor = ResManager.getColor("SmallChart.Warrant.othersColor");
        Color fSoldColor = ResManager.getColor("SmallChart.Warrant.fSoldColor");
        Color fBoughtColor = ResManager.getColor("SmallChart.Warrant.fBoughtColor");
        Color fOthersColor = ResManager.getColor("SmallChart.Warrant.fOthersColor");
        legendLable3_1.setBackground(volumeColor);
        legendLable3_2.setBackground(soldColor);
        legendLable3_3.setBackground(boughtColor);
        legendLable3_4.setBackground(othersColor);
        legendLable3_5.setBackground(fOthersColor);
        legendLable3_6.setBackground(fSoldColor);
        legendLable3_7.setBackground(fBoughtColor);
        singleChart2.setSeriesColor4Volume(volumeColor);
        singleChart2.setSeriesColor4WarrantLP(soldColor, boughtColor, othersColor);
        singleChart2.setSeriesColor4WarrantLPFurther(fSoldColor, fBoughtColor, fOthersColor);

        Color commonTextColor = ResManager.getColor("SmallChart.Common.textColor");
        oLable1.setForeground(commonTextColor);
        oLable2.setForeground(commonTextColor);
        oLable3.setForeground(commonTextColor);
        tLable1.setForeground(commonTextColor);
        tLable2.setForeground(commonTextColor);
        thLable1.setForeground(commonTextColor);
        thLable2.setForeground(commonTextColor);
        thLable4.setForeground(commonTextColor);
    }

    @Override
    public void setScreen(Screen screen) {
        super.setScreen(screen);
        if (!screen.isBelongToFIQ()) {
            singleChart.setMaxUnitCount(3);
            singleChart1.setMaxUnitCount(3);
            singleChart2.setMaxUnitCount(3);
            relayoutForMIQ();
        }
    }

    double[][] p1LayoutForCBBC;
    double[][] p1LayoutForWar;

    private void relayoutForMIQ() {
        final double width = 264d;
        p1LayoutForCBBC = new double[][] {
                { 25 / width, 8 / width, 100 / width, 8 / width, 100 / width, TableLayout.FILL },
                { TableLayout.FILL, 3, TableLayout.FILL } };
        p1LayoutForWar = new double[][] {
                { 25 / width, 8 / width, 80 / width, 8 / width, 75 / width, 8 / width, 50 / width, TableLayout.FILL },
                { TableLayout.FILL, 3, TableLayout.FILL } };
        if (DataLoadScreen.getSecType(currenCode) == DataLoadScreen.SEC_TYPE_CBBC
                || (currenCode == null || currenCode.trim().length() == 0)) {
            p1.setLayout(new TableLayout(p1LayoutForCBBC));
            p1.add(legendLable2, "1, 1");
            p1.add(oLable2, "2, 0, 2, 2");
            p1.add(legendLable3, "3, 1");
            p1.add(oLable3, "4, 0, 4, 2");
            singleChart.setSeriesVisible(0, 0, false);
        } else {
            p1.setLayout(new TableLayout(p1LayoutForWar));
            p1.add(legendLable1, "1, 1");
            p1.add(oLable1, "2, 0, 2, 2");
            p1.add(legendLable2, "3, 1");
            p1.add(oLable2, "4, 0, 4, 2");
            p1.add(legendLable3, "5, 1");
            p1.add(oLable3, "6, 0, 6, 2");
            singleChart.setSeriesVisible(0, 0, true);
        }

        p2.setLayout(new TableLayout(new double[][] {
                { 25 / width, 8 / width, 100 / width, 8 / width, 100 / width, TableLayout.FILL },
                { TableLayout.FILL, 3, TableLayout.FILL } }));
        p2.add(legendLable2_2, "1, 1");
        p2.add(tLable2, "2, 0, 2, 2");
        p2.add(legendLable2_1, "3, 1");
        p2.add(tLable1, "4, 0, 4, 2");

        p3.setLayout(new TableLayout(
                new double[][] {
                        { 18 / width, 8 / width, 35 / width, 8 / width, 8 / width, 8 / width, 96 / width, 0, 8 / width,
                                8 / width, 8 / width, 85 / width, TableLayout.FILL },
                        { TableLayout.FILL, 3, TableLayout.FILL } }));
        p3.add(legendLable3_1, "1, 1");
        p3.add(thLable1, "2, 0, 2, 2");
        p3.add(legendLable3_2, "3, 1");
        p3.add(legendLable3_3, "4, 1");
        p3.add(legendLable3_4, "5, 1");
        p3.add(thLable2, "6, 0, 7, 2");
        p3.add(legendLable3_6, "8, 1");
        p3.add(legendLable3_7, "9, 1");
        p3.add(legendLable3_5, "10, 1");
        p3.add(thLable4, "11, 0, 11, 2");

        {
            singleChart.setScreen(screen);
            singleChart1.setScreen(screen);
            singleChart2.setScreen(screen);
        }
    }
}
