package com.etnet.ui.chart.commchart.panel.mini;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.swing.JPanel;

import org.jfree.data.xy.DefaultHighLowDataset;

import com.etnet.ui.ResManager;
import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.chart.commchart.bean.ChartDataUtil;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.chart.commchart.panel.composite.OpenHighLowClosePanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.componets.IQLabel;

public class DecorateWithTIChartPanel extends IQPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private CommonWithTIChartPanel withTIChartPanel;
    private String defaultTimeType;
    private OpenHighLowClosePanel openHighLowClosePanel;
    private String shapeType;
    private boolean isShowOHLC;
    private JPanel headerPanel;
    private IQLabel timeLabel;
    private IQLabel titleLabel;
    private boolean isNeedBracket;

    public DecorateWithTIChartPanel(String defaultTimeType, String shapeType, boolean isShowOHLC) {
        this.defaultTimeType = defaultTimeType;
        this.shapeType = shapeType;
        this.isShowOHLC = isShowOHLC;
        createGUI();
        this.setFont();
        this.setColor();
        this.setText();
    }

    private void createGUI() {
        withTIChartPanel = new CommonWithTIChartPanel(defaultTimeType, shapeType, this);
        double ratio = 0.1;
        if (isShowOHLC) {
            headerPanel = createOpenHighLowClosePanel();
        } else {
            ratio = 0.07;
            headerPanel = createHeaderPanel();
            titleLabel.setText(getNameString(defaultTimeType));
        }

        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { ratio, TableLayout.FILL } }));
        this.add(headerPanel, "0,0");
        this.add(withTIChartPanel, "0,1");
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel
                .setLayout(new TableLayout(new double[][] { { 0.04, TableLayout.FILL, 0.25, 0.02 },
                        { TableLayout.FILL } }));
        timeLabel = new IQLabel();
        timeLabel.setHorizontalAlignment(IQLabel.LEFT);
        titleLabel = new IQLabel();
        titleLabel.setHorizontalAlignment(IQLabel.RIGHT);
        panel.add(timeLabel, "1,0");
        panel.add(titleLabel, "2,0");
        return panel;
    }

    public void setDateTickUnitGap(int dateTickGap) {
        withTIChartPanel.setDateTickUnitGap(dateTickGap);
    }

    public void setTitleNeedBracket(boolean isNeedBracket) {
        this.isNeedBracket = isNeedBracket;
        if (isNeedBracket) {
            titleLabel.setText("(" + getNameString(defaultTimeType) + ")");
        }
    }

    public void setChartLeftRightGap(int leftGap, int rightGap) {
        withTIChartPanel.setChartLeftRightGap(leftGap, rightGap);
    }

    private JPanel createOpenHighLowClosePanel() {
        openHighLowClosePanel = new OpenHighLowClosePanel(OpenHighLowClosePanel.SINGLE_CHART) {
            private static final long serialVersionUID = 1L;

            protected void setLayout() {
                // Modified this layout by Rocky for 4K-Monitor
            	double nameRatiao = 0.05;
                double valueRatiao = 0.13; // 0.13 <- 0.135
                double splitRatio = 0.01;
                double ajustRatio = 0.01;//Lo show ... on 4K, the rest 0.01 is reserved
                
                this.setLayout(new TableLayout(new double[][] {
                        { 1, 0.18, splitRatio, 0.06, valueRatiao, splitRatio, nameRatiao, valueRatiao, splitRatio,
                                nameRatiao + ajustRatio, valueRatiao, splitRatio, nameRatiao, valueRatiao, 0, 0 },
                        { TableLayout.FILL, 13 / 15d } }));
            } 

            public void setFont() {
                Font tipNameFont = ResManager.getFont("MiniChart.OHLCNameFont");
                Font tipValueFont = ResManager.getFont("MiniChart.OHLCValueFont");
                setFontForLabel(tipNameFont, tipValueFont);
            }
        };
        openHighLowClosePanel.setChartTimeTypeTitle("");
        openHighLowClosePanel.setStockFormat(new DecimalFormat("#0.000"));
        openHighLowClosePanel.setTimeType(defaultTimeType);
        return openHighLowClosePanel;
    }

    public CommonWithTIChartPanel getWithTIChartPanel() {
        return withTIChartPanel;
    }

    public void changeSecCode(List<String> codeList) {
        withTIChartPanel.changeSecCode(codeList);
        if (codeList.size() > 0) {
            openHighLowClosePanel.setCode(codeList.get(0));
        }
    }

    public void freshValue(DefaultHighLowDataset dataset, int index, String realyTime) {
        if (isShowOHLC) {
            openHighLowClosePanel.freshValue(dataset, index, realyTime);
        } else {
            refreshTimeLabel(dataset, index, realyTime);
        }
    }

    public void refreshTimeLabel(DefaultHighLowDataset dataset, int index, String realyTime) {
        if (dataset == null || dataset.getItemCount(0) <= 0) {
            this.clearData();
            return;
        }
        int itemCount = dataset.getItemCount(0);
        if (index < 0 || index >= itemCount) {
            index = itemCount - 1;
        }
        SimpleDateFormat timeFormat = ChartDataUtil.getOPHLDateFormat(defaultTimeType);
        if (index == itemCount - 1 && realyTime != null && !"".equals(realyTime)) {
            SimpleDateFormat sdf = ETChartUtil.getDateFormat_GMT8("yyyyMMddHHmm");
            Date date = null;
            Date dateOfData = new Date((long) dataset.getXValue(0, index));
            try {
                date = sdf.parse(realyTime);
            } catch (ParseException e) {
                date = new Date((long) dataset.getXValue(0, index));
            }
            if (date.getTime() <= dateOfData.getTime())
                timeLabel.setText(timeFormat.format(date));
            else {
                timeLabel.setText(timeFormat.format(dateOfData));
            }
        } else {
            timeLabel.setText(timeFormat.format(((DefaultHighLowDataset) dataset).getXDate(0, index)));
        }
    }

    public String getNameString(String timeType) {
        if (timeType.equals(IChart.TIME_TYPE_1_MIN)) {
            return ResManager.getText("1_MinChartTitleStr", ResManager.ENG);
        } else if (timeType.equals(IChart.TIME_TYPE_5_MIN)) {
            return ResManager.getText("5_MinChartTitleStr", ResManager.ENG);
        } else if (timeType.equals(IChart.TIME_TYPE_15_MIN)) {
            return ResManager.getText("15_MinChartTitleStr", ResManager.ENG);
        } else if (timeType.equals(IChart.TIME_TYPE_30_MIN)) {
            return ResManager.getText("30_MinChartTitleStr", ResManager.ENG);
        } else if (timeType.equals(IChart.TIME_TYPE_HOUR)) {
            return ResManager.getText("hourlyChartTitleStr", ResManager.ENG);
        } else if (timeType.equals(IChart.TIME_TYPE_DAILY)) {
            return ResManager.getText("dailyChartTitleStr", ResManager.ENG);
        } else if (timeType.equals(IChart.TIME_TYPE_WEEKLY)) {
            return ResManager.getText("weeklyChartTitleStr", ResManager.ENG);
        } else if (timeType.equals(IChart.TIME_TYPE_MONTHLY)) {
            return ResManager.getText("monthlyChartTitleStr", ResManager.ENG);
        }
        return "";
    }

    public void setText() {
        if (isShowOHLC) {
            openHighLowClosePanel.setText();
        } else {
            if (isNeedBracket) {
                titleLabel.setText("(" + getNameString(defaultTimeType) + ")");
            } else {
                titleLabel.setText(getNameString(defaultTimeType));
            }
        }
    }

    @Override
    public void clearData() {
        if (isShowOHLC) {
            openHighLowClosePanel.clearData();
        } else {
            timeLabel.setText("");
        }
        withTIChartPanel.clearChartData();
    }

    public void setTI(String mainTi, String secondTi) {
        withTIChartPanel.setTI(mainTi, secondTi, true);
    }

    public void stopRequest() {
        withTIChartPanel.stopRequest();
    }

    public void setFont() {
        if (isShowOHLC) {
            openHighLowClosePanel.setFont();
        } else {
            this.timeLabel.setBaseFont(ResManager.getFont("MiniChart.ChartTitleTimeFont"));
            titleLabel.setBaseFont(ResManager.getFont("MiniChart.ChartTitleChartTypeFont"));
        }
        withTIChartPanel.setFont();
    }

    public void setOHLCFont(Font timeFont, Font tipFont, Font tipValFont) {
        if (isShowOHLC) {
            openHighLowClosePanel.setFontForLabel(tipFont, tipValFont);
        }
        withTIChartPanel.setFont();
    }

    public void setOHLCForegroundColor(Color tipFgColor, Color tipValFgColor) {
        this.setBackground(ResManager.getColor("MainChartOuterColor"));
        if (isShowOHLC) {
            openHighLowClosePanel.setColor();
            openHighLowClosePanel.setColorForLabel(tipFgColor, tipValFgColor);
        }
        withTIChartPanel.setColor();
    }

    public void setOHLCTipText() {
        if (isShowOHLC) {
            openHighLowClosePanel.setOHLCTipText();
        }
    }

    public void setColor() {
        this.setBackground(ResManager.getColor("MainChartOuterColor"));
        withTIChartPanel.setColor();
        if (isShowOHLC) {
            openHighLowClosePanel.setColor();
        } else {
            timeLabel.setForeground(ResManager.getColor("TextColor"));
            titleLabel.setForeground(ResManager.getColor("TextColor"));
        }
    }

    public void setFilterDataByCalDays(int days) {
        withTIChartPanel.setFilterChartDatabyCalDays(days);
    }

    public Component getChartPanel() {
        return withTIChartPanel.getChartPanel();
    }

    public void setVolumnFormatKMB() {
        withTIChartPanel.getChartPanel().setVolumnFormatKMB();
    }

    public void addChartMouseMoveAction() {
        withTIChartPanel.addMouseMoveAction();
    }

}
