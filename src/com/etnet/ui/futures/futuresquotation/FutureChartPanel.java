package com.etnet.ui.futures.futuresquotation;

import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.chart.commchart.panel.mini.FutureMiniChartPanel;
import com.etnet.ui.chart.commchart.panel.mini.builder.FutureMiniChartBuilder;
import com.etnet.ui.chart.commchart.panel.mini.builder.IFutureMiniChartWrapper;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.translog.Util;

import info.clearthought.layout.TableLayout;

public class FutureChartPanel extends IQPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private SingleFutureChartPanel leftChart;
    private SingleFutureChartPanel rightChart;

    public FutureChartPanel(Screen futureScreen) {
        super.screen = futureScreen;
        creatGUI();
    }

    private void creatGUI() {
        leftChart = new SingleFutureChartPanel(this.screen, IChart.TIME_TYPE_5_MIN);
        rightChart = new SingleFutureChartPanel(this.screen, IChart.TIME_TYPE_5_MIN);
        this.setLayout(new TableLayout(new double[][] { { 0.5, TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(leftChart, "0,0");
        this.add(rightChart, "1,0");
    }

    public void setShowTPlus1(boolean isShowPlus1) {
        leftChart.setShowTPlus1(isShowPlus1);
        rightChart.setShowTPlus1(isShowPlus1);
    }

    @Override
    public void clearData() {
        leftChart.stopRequest();
        leftChart.clearData();
        rightChart.stopRequest();
        rightChart.clearData();
    }

    public void active(String code) {
        String underlyingRealCode = Util.getFutureUnderlying(code);
        if (!com.etnet.ui.formatter.Util.isNumeric(underlyingRealCode)) {
            underlyingRealCode = "HSIS." + underlyingRealCode;
        }
        boolean isAHFTFuture = false;
        if (Util.isAHFTIndex(code)) {
            isAHFTFuture = true;
        }
        leftChart.setTPlus1(isAHFTFuture);
        rightChart.setTPlus1(isAHFTFuture);
        this.clearData();
        List<String> leftChartCodeList = new ArrayList<String>();
        List<String> rightChartCodeList = new ArrayList<String>();
        List<String> monthList = Util.getFutureMonth(code);
        if (monthList.size() > 2) {
            leftChartCodeList.add(code + "." + monthList.get(0));
            rightChartCodeList.add(code + "." + monthList.get(1));

            leftChartCodeList.add(underlyingRealCode);
            rightChartCodeList.add(underlyingRealCode);

            leftChart.changeSecCode(leftChartCodeList);
            rightChart.changeSecCode(rightChartCodeList);
        }
    }

    public void active() {
        active(screen.getCode());
    }

    public void inactive() {
        this.clearData();
    }

    public void changeSecCode(String newCode) {
        active(newCode);
    }

    public void setColor() {
        leftChart.setColor();
        rightChart.setColor();
    }

    public void setText() {
        leftChart.setText();
        rightChart.setText();
    }

    public void setFont() {
        leftChart.setFont();
        rightChart.setFont();
    }

    public class SingleFutureChartPanel extends IQPanel implements IFutureMiniChartWrapper {

        private static final long serialVersionUID = 1L;
        private FutureMiniChartPanel futureChartPanel;
        private JPanel headerPanel;
        private IQLabel lastNameLabel;
        private IQLabel lastValueLabel;
        private IQLabel underlyingNameLabel;
        private IQLabel underLyingValueLabel;
        private IQLabel timeLabel;
        private IQLabel titleLabel;
        private IQLabel volNameLabel;
        private IQLabel volValueLabel;
        private String defaultTimeType;

        public SingleFutureChartPanel(final Screen screen, String defaultTimeType) {
            this.screen = screen;
            this.defaultTimeType = defaultTimeType;
            FutureMiniChartBuilder futureChartBuilder = new FutureMiniChartBuilder();
            futureChartBuilder.setChartTimeType(defaultTimeType);
            futureChartBuilder.setfutureMiniChartWrapper(this);
            futureChartPanel = futureChartBuilder.buildFullFutureChart();
            createGUI();
        }

        public void changeSecCode(List<String> codeList) {
            if (codeList.size() > 1) {
                futureChartPanel.changeSecCode(codeList);
                String time = codeList.get(0).split("\\.")[1];
                String month = time.substring(time.length() - 2, time.length());
                titleLabel.setText("(" + Util.getMonthAbb(month) + "/" + getChartName(this.defaultTimeType) + ")");
                String underlyingCode = codeList.get(1);
                if (underlyingCode.indexOf(".") > 0) {
                    String underlyingSimpleCode = underlyingCode.split("\\.")[1];
                    underlyingNameLabel.setText("null".equals(underlyingSimpleCode.trim()) ? "--"
                            : underlyingSimpleCode);
                } else if (Util.validateCode(codeList.get(1))) {
                    underlyingNameLabel.setText(Util.formatCode(underlyingCode));
                } else {
                    underlyingNameLabel.setText(underlyingCode);
                }
            }
        }

        private void createGUI() {
            headerPanel = createHeaderPanel();
            this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { 0.08, TableLayout.FILL } }));
            this.add(headerPanel, "0,0");
            this.add(futureChartPanel, "0,1");
        }

        private JPanel createHeaderPanel() {
            lastNameLabel = new IQLabel();
            lastValueLabel = new IQLabel();
            underlyingNameLabel = new IQLabel();
            underLyingValueLabel = new IQLabel();
            volNameLabel = new IQLabel();
            volValueLabel = new IQLabel();
            timeLabel = new IQLabel();
            titleLabel = new IQLabel();

            volValueLabel.setHorizontalAlignment(IQLabel.LEFT);
            underlyingNameLabel.setHorizontalAlignment(IQLabel.CENTER);
            titleLabel.setHorizontalAlignment(IQLabel.CENTER);

            JPanel panel = new JPanel();
            panel.setOpaque(false);
            panel.setLayout(new TableLayout(new double[][] {
                    { 16, TableLayout.FILL, 0.09, 0.1, 0.09, 0.1, 0.08, 0.08, 0.2 }, { TableLayout.FILL } }));
            panel.add(timeLabel, "1,0");
            panel.add(lastNameLabel, "2,0");
            panel.add(lastValueLabel, "3,0");
            panel.add(underlyingNameLabel, "4,0");
            panel.add(underLyingValueLabel, "5,0");
            panel.add(volNameLabel, "6,0");
            panel.add(volValueLabel, "7,0");
            panel.add(titleLabel, "8,0");
            return panel;
        }

        private String valueFormat(double value, int decial) {
            if (screen.getCode() != null && decial == -1) {
                String deci = StaticDataController.getDeci(screen.getCode());
                if (com.etnet.ui.formatter.Util.isInteger(deci)) {
                    int decpt = Integer.parseInt(deci);
                    return Util.highAccuracyFormat((Double) value, decpt);
                }
            }
            return Util.highAccuracyFormat(value, decial);
        }

        public void clearData() {
            titleLabel.setText("");
            clearLabel();
            futureChartPanel.clean();
        }

        private void clearLabel() {
            lastValueLabel.setText("");
            underLyingValueLabel.setText("");
            volValueLabel.setText("");
            timeLabel.setText("");
        }

        public void setColor() {
            Color futureChartColor = ResManager.getColor("FutureFiveMinuteChart.futureColor");
            Color underlyingChartColor = ResManager.getColor("FutureFiveMinuteChart.underlyingColor");
            Color textColor = ResManager.getColor("ChartTextColor");

            this.setBackground(ResManager.getColor("MainChartOuterColor"));
            futureChartPanel.setColor();
            futureChartPanel.setVolumColor(ResManager.getColor("FutureFiveMinuteChart.volumeColor"));
            futureChartPanel.setMiniFutureChartColor(futureChartColor, underlyingChartColor);
            lastNameLabel.setForeground(textColor);
            underlyingNameLabel.setForeground(textColor);
            titleLabel.setForeground(textColor);
            timeLabel.setForeground(textColor);
            volValueLabel.setForeground(ResManager.getColor("BidTextColor"));
            volNameLabel.setForeground(textColor);
            underLyingValueLabel.setForeground(underlyingChartColor);
            lastValueLabel.setForeground(futureChartColor);
        }

        public void setFont() {
            Font wordFont = ResManager.getFont("MiniChart.FutureChartLabelFont");
            Font valueFont = ResManager.getFont("MiniChart.FutureChartValueFont");
            Font dateFont = ResManager.getFont("MiniChart.FutureChartInstrFont");
            Font titleFont = ResManager.getFont("MiniChart.FutureChartTitleFont");
            titleLabel.setBaseFont(titleFont);
            lastNameLabel.setBaseFont(wordFont);
            underlyingNameLabel.setBaseFont(wordFont);
            lastValueLabel.setBaseFont(valueFont);
            underLyingValueLabel.setBaseFont(valueFont);
            volValueLabel.setBaseFont(valueFont);
            lastValueLabel.setBaseFont(valueFont);
            timeLabel.setBaseFont(dateFont);
            volNameLabel.setBaseFont(wordFont);
            futureChartPanel.setFont();
        }

        public void setText() {
            futureChartPanel.setText();
            lastNameLabel.setText(ResManager.getText("FutureChartLast"));
            volNameLabel.setText(ResManager.getText("FutureChartVol"));
        }

        public String getChartName(String timeType) {
            if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_1_MIN)) {
                return "1-Min";
            } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_5_MIN)) {
                return "5-Min";
            } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_15_MIN)) {
                return "15-Min";
            } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_30_MIN)) {
                return "30-Min";
            } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_HOUR)) {
                return "Hourly";
            } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_DAILY)) {
                return "Daily";
            }
            return "";
        }

        public void stopRequest() {
            futureChartPanel.stopRequest();
        }

        public void setTPlus1(boolean isAHFTFuture) {
            futureChartPanel.setTPlus1(isAHFTFuture);
        }

        public void setShowTPlus1(boolean isShowTPlus1) {
            this.futureChartPanel.setShowTPlus1(isShowTPlus1);
        }

        
        public void refreshValue(ValueType valueType, Object value) {
            switch (valueType) {
            case LAST:
                this.lastValueLabel.setText(valueFormat((Double) value, -1));
                break;
            case UNDERLYING:
                this.underLyingValueLabel.setText(valueFormat((Double) value, -1));
                break;
            case TIME:
                this.timeLabel.setText(value.toString());
                break;
            case VOL:
                this.volValueLabel.setText(valueFormat((Long) value, 0));
                break;
            default:
                break;
            }
        }

        
        public void setChartPanel(FutureMiniChartPanel chartPanel) {
        }

        
        
        public void clearValue() {
            clearLabel();
        }
    }
}
