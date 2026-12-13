package com.etnet.ui.mutiquote.temp;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.text.DecimalFormat;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.plaf.basic.BasicComboBoxUI;

import com.etnet.client.IQClient;
import com.etnet.commandcontroller.CommandController;
import com.etnet.network.Sender;
import com.etnet.network.http.HTTPConnectController.ReqTypeOfChart;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.FieldStruct;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.structformatter.chartformatter.M_ChartFormatter;
import com.etnet.storage.structformatter.chartformatter.M_ChartFormatter.FurtureChart5Min;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.SingleChartPanel;
import com.etnet.ui.comm.Screen;

public class premChart extends JPanel {

    SingleChartPanel singleChart;
    SingleChartPanel singleChart1;
    JLabel legendLabel1;
    JLabel tipLabel1;
    Color color1 = new Color(0, 0, 255);
    JLabel legendLabel2;
    JLabel tipLabel2;
    Color color2 = new Color(255, 82, 82);
    JLabel legendLabel3;
    JLabel tipLabel3;
    Color color3 = new Color(10, 190, 50);
    private JComboBox chartInfoTypeComboBox;
    private Font comboxFont = new Font("Arial", Font.BOLD, 12);
    public premChart() {
        createGUI();
        fieldSet.add("I5S1");
    }

    Screen screen;

    private void createGUI() {
        JPanel headerPanel = createHeaderPanel();
        singleChart = new SingleChartPanel("", null);
        singleChart.InitFutureGui();
        singleChart.SetColor(0, new Color(0, 0, 255));
        DecimalFormat df = new DecimalFormat("0");
        singleChart.SetDisMode(df);
        singleChart.SetFutureType(0);
        singleChart1 = new SingleChartPanel("", null);
        singleChart1.InitFutureGui();
        singleChart1.SetColor(0, new Color(255, 82, 82));
        singleChart1.SetColor(1, new Color(10, 190, 50));
        DecimalFormat df1 = new DecimalFormat("0");
        singleChart1.SetDisMode(df1);
        singleChart1.SetFutureType(1);
        Font font = new Font("", Font.PLAIN, 14);
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL },
                { 8, 14, 2, 140 / 236d, TableLayout.FILL, 80 / 236d, 10 / 236d } }));
        this.add(headerPanel, "0, 1");
        if (getFutureRight()) {
            this.add(singleChart, "0, 3");
            this.add(singleChart1, "0, 5");
        } else {
            this.add(singleChart, "0, 3, 0, 5");
        }
    }

    public static final int TimeType_5_Min = 0;
    public static final int TimeType_Daily = 1;
    private int timeType = 0;

    public boolean isTimeType(int timeType) {
        return this.timeType == timeType;
    }

    boolean duringSyn2View = false;

    public void setTimeType(int timeType, boolean sys2View) {
        if (duringSyn2View) {
            return;
        }
        if (isTimeType(timeType)) {
            return;
        }
        this.timeType = timeType;
        if (sys2View) {
            duringSyn2View = true;
            chartInfoTypeComboBox.setSelectedIndex(timeType);
            duringSyn2View = false;
        }
        String indexcode = "HSIS.HSI";
        String futurecode = "HSI";
        String currentmonth;
        String nextmonth;
        List<String> monthList = StaticDataController.getFutureMonth("HSI");
        if (monthList != null) {
            Collections.sort(monthList);
            currentmonth = monthList.get(0);
            if (this.timeType == 0)
                currentmonth = monthList.get(0);
            else
                currentmonth = monthList.get(1);
            changeCodeAndMonth(indexcode, futurecode, currentmonth, true);
        }
    }

    public JComboBox createTimeSelectComboBox() {
        JComboBox result = new JComboBox();
        result.setFocusable(false);
        result.setUI(new BasicComboBoxUI());
        result.addItem("5-Min(Spot Month)");
        result.addItem("5-Min(Next Month)");
        result.setSelectedIndex(0);
        result.setFont(this.comboxFont);
        result.addItemListener(new ItemListener() {

            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    Object selectedItem = e.getItem();
                    if ("5-Min(Spot Month)".equals(selectedItem)) {
                        setTimeType(TimeType_5_Min, false);
                        tipLabel2.setText(fHsiTipStr + "1");
                        return;
                    }
                    if ("5-Min(Next Month)".equals(selectedItem)) {
                        setTimeType(TimeType_Daily, false);
                        tipLabel2.setText(fHsiTipStr + "2");
                        return;
                    }
                }
            }

        });
        return result;
    }

    protected JPanel createHeaderPanel() {
        chartInfoTypeComboBox = createTimeSelectComboBox();
        legendLabel1 = new JLabel();
        legendLabel1.setBackground(color1);
        legendLabel1.setOpaque(true);
        tipLabel1 = new JLabel(" 恒生指数");
        legendLabel2 = new JLabel();
        legendLabel2.setBackground(color2);
        legendLabel2.setOpaque(true);
        tipLabel2 = new JLabel(" 恒生指数期货");
        legendLabel3 = new JLabel();
        legendLabel3.setBackground(color3);
        legendLabel3.setOpaque(true);
        tipLabel3 = new JLabel(" 溢价");

        JPanel result = new JPanel(
                new TableLayout(new double[][] { { 20, 140, 20, 12, 65, 12, 85, 12, 45, TableLayout.FILL },
                        { 1 / 5d, 1 / 5d, 1 / 5d, 1 / 5d, 5 / 1d } }));
        result.setOpaque(false);
        result.add(tipLabel1, "4, 0, 4, 4");
        if (getFutureRight()) {
            result.add(legendLabel1, "3, 3");
            result.add(chartInfoTypeComboBox, "1, 0, 1, 4");
            result.add(legendLabel2, "5, 3");
            result.add(tipLabel2, "6, 0, 6, 4");
            result.add(legendLabel3, "7, 3");
            result.add(tipLabel3, "8, 0, 8, 4");
        }
        return result;
    }

    private boolean getFutureRight() {
        return IQClient.getInstance().getAccessRightController().hasFutureDisRight();
    }

    String code;
    String fucode;
    String Month;

    private Set<String> codeSet1 = new HashSet<String>();
    private Set<String> codeSet2 = new HashSet<String>();
    private Set<String> fieldSet = new HashSet<String>();

    public void changeCodeAndMonth(String code, String fucode, String Month, boolean bSendIndex) {
        RemoveCodeAndMonth(this.code, this.fucode, this.Month);
        if (code == null || code.equals("") || fucode == null || fucode.equals(""))
            return;
        this.code = code;
        this.fucode = fucode;
        this.Month = Month;
        codeSet1.clear();
        codeSet1.add(code);
        singleChart.addCode(code);
        singleChart1.addCode(code);
        if (bSendIndex) {
            Thread t1 = new Thread(new Runnable() {
                public void run() {
                    screen.getCommandController().subscribeChart(new Vector<String>(codeSet1),
                                                                 new Vector<String>(fieldSet), screen,
                                                                 ReqTypeOfChart.Index, Sender.COMMAND_ADD_BOTH);
                }
            });
            t1.start();
        }

        codeSet2.clear();
        codeSet2.add(fucode + "." + Month);
        singleChart.addCode(fucode + "." + Month);
        singleChart1.addCode(fucode + "." + Month);
        Thread t2 = new Thread(new Runnable() {
            public void run() {
                screen.getCommandController().subscribeChart(new Vector<String>(codeSet2),
                                                             new Vector<String>(fieldSet), screen,
                                                             ReqTypeOfChart.Future, Sender.COMMAND_ADD_BOTH);
            }
        });
        t2.start();

    }

    public void inacive() {
        screen.getCommandController().unsubscribeChart(new Vector<String>(codeSet1), new Vector<String>(fieldSet),
                                                       screen);
        screen.getCommandController().unsubscribeChart(new Vector<String>(codeSet2), new Vector<String>(fieldSet),
                                                       screen);
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (this.isActive != isActive) {
            this.isActive = isActive;
            if (isActive) {
                changeCodeAndMonth(this.code, this.fucode, this.Month, true);
            } else {
                if (code != null && Month != null) {
                    RemoveCodeAndMonth(this.code, this.fucode, this.Month);
                    // TODO unSubscribe something;
                }
            }
        }
    }

    public void update(DataStruct obj) {
        // TODO;
        if (obj instanceof QuoteQueue) {
            QuoteQueue value = (QuoteQueue) obj;

            for (int t = 0; t < value.size(); t++) {
                QuoteStruct quoteStruct = value.getStruct(t);
                String quoteCode = quoteStruct.getCode();
                ReqTypeOfChart chartType = CommandController.getChartType(quoteCode);
                final String chartField = "I5S1";
                String dataField = CommandController.convertToNewChartField(chartField, chartType);

                // FieldStruct fieldStruct = (FieldStruct) value.getStruct(t).getFieldValueMap().get("I5S1");
                FieldStruct fieldStruct = (FieldStruct) quoteStruct.getFieldValueMap().get(dataField);
                if (fieldStruct instanceof ChartData) {
                    String fcode = this.fucode + "." + this.Month;
                    if (fcode.equalsIgnoreCase(((ChartData) fieldStruct).getStockStock())
                            || this.code.equalsIgnoreCase(((ChartData) fieldStruct).getStockStock())) {
                        Map<String, FurtureChart5Min> dataMap;
                        dataMap = M_ChartFormatter.getFurtureChart5Min(this.code, fcode);
                        singleChart.updateFuture(dataMap);
                        singleChart1.updateFuture(dataMap);
                    }
                }
            }
        }
    }

    public Screen getScreen() {
        return screen;
    }

    public void setScreen(Screen screen) {
        this.screen = screen;
    }

    public void RemoveCodeAndMonth(String code, String fucode, String Month) {
        if (code != null && Month != null) {
            codeSet1.add(code);
            singleChart.removeCode(code);
            singleChart1.removeCode(code);
            singleChart.removeCode(fucode + "." + Month);
            singleChart1.removeCode(fucode + "." + Month);
            screen.getCommandController().unsubscribeChart(new Vector<String>(codeSet1), new Vector<String>(fieldSet),
                                                           screen);
            codeSet1.clear();
            codeSet1.add(fucode.substring(fucode.indexOf('.') + 1) + "." + Month);
            screen.getCommandController().unsubscribeChart(new Vector<String>(codeSet1), new Vector<String>(fieldSet),
                                                           screen);
            codeSet1.clear();
            codeSet2.clear();
            singleChart.ClearData();
            singleChart1.ClearData();
        }
    }

    public void setColor() {
        Color backgroundColour = ResManager.getColor("SmallChart.MultiQuote.background");
        this.setBackground(backgroundColour);
        singleChart.setColor();
        singleChart1.setColor();
        singleChart.setBackground(backgroundColour);
        singleChart1.setBackground(backgroundColour);
        Color chartBackgroundColour = ResManager.getColor("SmallChart.MultiQuote.premChartBackground");
        singleChart.setChartBackground(chartBackgroundColour);
        singleChart1.setChartBackground(chartBackgroundColour);

        Color hsiSeriesColour = ResManager.getColor("SmallChart.5_Min.HSISeriesColor");
        Color fhsiSeriesColour = ResManager.getColor("SmallChart.5_Min.FHSISeriesColor");

        legendLabel1.setBackground(hsiSeriesColour);
        legendLabel2.setBackground(fhsiSeriesColour);
        singleChart.setSeriesColor4Future(hsiSeriesColour, fhsiSeriesColour);

        Color premiumSeriesColour = ResManager.getColor("SmallChart.AHShare.PremiumColor");
        singleChart1.SetColor(0, premiumSeriesColour);
        legendLabel3.setBackground(premiumSeriesColour);

        Color commonTextColor = ResManager.getColor("SmallChart.Common.textColor");
        tipLabel1.setForeground(commonTextColor);
        tipLabel2.setForeground(commonTextColor);
        tipLabel3.setForeground(commonTextColor);
    }

    String fHsiTipStr = "FHSI";

    public void setText() {
        tipLabel1.setText(ResManager.getText("MultiQuote.ChartHorizontal.HsiText"));
        fHsiTipStr = ResManager.getText("MultiQuote.ChartHorizontal.FHsiText");
        tipLabel2.setText(fHsiTipStr + (chartInfoTypeComboBox.getSelectedIndex() + 1));
        tipLabel3.setText(ResManager.getText("MultiQuote.ChartHorizontal.PremiumText"));
    }

    public void setFont() {
        Font font = ResManager.getFont("SmallChart.multiQuote.premChartLegendFont");
        tipLabel1.setFont(font);
        tipLabel2.setFont(font);
        tipLabel3.setFont(font);
    }
}
