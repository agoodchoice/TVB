package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.util.Map;
import java.util.Vector;

import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.SingleChartPanel;
import com.etnet.ui.comm.HandCursorMouseListener;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.util.Formatter;

/**
 * This panel display 5-Minute Chart of security.
 * 
 * @author IQ team
 */
public class FiveMinChartPanel extends IQPanel {
    public SingleChartPanel singleChart;
    public SingleChartPanel singleChart1;
    IQLabel HeadLable = new IQLabel();
    IQLabel HeadLable1 = new IQLabel();
    IQLabel HeadLable2 = new IQLabel();
    IQLabel HeadLable3 = new IQLabel();
    IQLabel legendLable1 = new IQLabel("——");
    IQLabel legendLable2 = new IQLabel("——");
    IQLabel legendLable3 = new IQLabel("——");

    public FiveMinChartPanel() {
        this.createGUI();
    }

    private void createGUI() {
        JPanel panel = new JPanel();

        singleChart = new SingleChartPanel("", null);
        singleChart.InitFiveGui();

        Component component[] = singleChart.getComponents();
        for (int counter = 0; counter < component.length; counter++) {
            Component c = component[counter];
            c.addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    String code = screen.getCode();
                    Map<Object, Object> paramMap = IQController.getInstance().getParamMap(IQClient.CHART_ID);
                    paramMap.put("TIME_INTERVAL", "I5S2");
                    paramMap.put(StaticConst.SCREENPARAM_CODE, code);
                    IQController.getInstance().userPressedMenuitem(IQClient.CHART_ID, paramMap);
                }
            });
        }
        singleChart1 = new SingleChartPanel("", null);
        singleChart1.InitFiveGui();
        component = singleChart1.getComponents();
        for (int counter = 0; counter < component.length; counter++) {
            Component c = component[counter];
            c.addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    String code = "HSIS.HSI";
                    Map<Object, Object> paramMap = IQController.getInstance().getParamMap(IQClient.CHART_ID);
                    paramMap.put("TIME_INTERVAL", "I5S2");
                    paramMap.put(StaticConst.SCREENPARAM_CODE, code);
                    IQController.getInstance().userPressedMenuitem(IQClient.CHART_ID, paramMap);
                }
            });
        }
        DecimalFormat df1 = new DecimalFormat("0");
        singleChart1.SetDisMode(df1);

        Vector<String> tradeDay = StaticDataController.getTradingDay();
        if (tradeDay != null && tradeDay.size() > 6) {
            String endTradeDay = tradeDay.get(tradeDay.size() - 6);
            if (endTradeDay.length() == 8) {
                String year = endTradeDay.substring(0, 4);
                String month = endTradeDay.substring(4, 6);
                String day = endTradeDay.substring(6, 8);
                HeadLable.setText(day + "/" + month + "/" + year);
            }
        }

        HeadLable2.setText("HSI");
        HeadLable3.setText("FHSI");
        legendLable1.setOpaque(true);
        legendLable2.setOpaque(true);
        legendLable3.setOpaque(true);

        Font font = new Font("", Font.BOLD, 13);
        HeadLable.setBaseFont(font);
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
        panel.setLayout(new TableLayout(new double[][] {
                { 5, 2.3 / n, 10, 1 / n, 10, 1.2 / n, 10, 1 / n, 10, 1 / n, 10, 1 / n, 10, TableLayout.FILL, 5 },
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
        this.add(singleChart, "0,1");
        this.add(singleChart1, "2,1");
    }

    public void refresh(DataStruct obj) {
        if (obj == null)
            return;

        singleChart.refresh(obj);
        singleChart1.refresh(obj);
    }

    @Override
    public void clearData() {
    }

    private boolean getFutureRight() {
        return IQClient.getInstance().getAccessRightController().hasFutureDisRight();
    }

    public void setColor() {
        Color backgroundColour = ResManager.getColor("BackgroundColour");
        this.setBackground(backgroundColour);
        singleChart.setColor();
        singleChart1.setColor();

        Color stockSeriesColour = ResManager.getColor("SmallChart.5_Min.StockSeriesColor");
        singleChart.SetColor(0, stockSeriesColour);
        legendLable1.setBackground(stockSeriesColour);

        Color hsiSeriesColour = ResManager.getColor("SmallChart.5_Min.HSISeriesColor");
        // singleChart1.SetColor(0, hsiSeriesColour);
        legendLable2.setBackground(hsiSeriesColour);

        Color fhsiSeriesColour = ResManager.getColor("SmallChart.5_Min.FHSISeriesColor");
        // singleChart1.SetColor(1, fhsiSeriesColour);
        legendLable3.setBackground(fhsiSeriesColour);
        singleChart1.setSeriesColor4HSIAndFHSI(hsiSeriesColour, fhsiSeriesColour);

        Color commonTextColor = ResManager.getColor("SmallChart.Common.textColor");
        HeadLable.setForeground(commonTextColor);
        HeadLable1.setForeground(commonTextColor);
        HeadLable2.setForeground(commonTextColor);
        HeadLable3.setForeground(commonTextColor);
    }

    public void SetText(String code) {
        // HeadLable1.setText(code);
        HeadLable1.setText(Formatter.format5DigitCode(code));
    }

    public void setFont() {
        if (!this.screen.isBelongToFIQ()) {
            Font font = new Font("", Font.BOLD, 11);
            HeadLable.setBaseFont(font);
            HeadLable1.setBaseFont(font);
            HeadLable2.setBaseFont(font);
            HeadLable3.setBaseFont(font);
        }
    }

    @Override
    public void setScreen(Screen screen) {
        super.setScreen(screen);
        if (!this.screen.isBelongToFIQ()) {
            singleChart.setScreen(screen);
            singleChart1.setScreen(screen);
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
        this.add(singleChart, "0,1");
        this.add(singleChart1, "2,1");
    }
}
