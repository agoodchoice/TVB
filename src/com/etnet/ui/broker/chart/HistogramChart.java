package com.etnet.ui.broker.chart;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;

import com.etnet.ui.ResManager;
import com.etnet.ui.componets.ChartLabel;
import com.etnet.ui.translog.Util;

public class HistogramChart extends ChartLabel {
    public HistogramChart() {
        createGUI();
    }

    public void createGUI() {
        this.setOpaque(true);
    }

    Color[] colors;
    Color lineColor = Color.BLACK;

    public void setColor() {
        lineColor = ResManager.getColor("TextColor");
    }

    public Color[] getColors() {
        return colors;
    }

    public void setColors(Color[] colors) {
        this.colors = colors;
    }

    Font titleFont;

    public Font getTitleFont() {
        return titleFont;
    }

    public void setTitleFont(Font titleFont) {
        this.titleFont = titleFont;
    }

    Font rowTitleFont;

    public Font getRowTitleFont() {
        return rowTitleFont;
    }

    public void setRowTitleFont(Font rowTitleFont) {
        this.rowTitleFont = rowTitleFont;
    }

    Color titleColor;

    public Color getTitleColor() {
        return titleColor;
    }

    public void setTitleColor(Color titleColor) {
        this.titleColor = titleColor;
    }

    Color rowTitleColor;

    public Color getRowTitleColor() {
        return rowTitleColor;
    }

    public void setRowTitleColor(Color rowTitleColor) {
        this.rowTitleColor = rowTitleColor;
    }

    // private void setFonts() {
    // titleFont = new Font("新體明細", Font.BOLD, 13);
    // rowTitleFont = new Font("新體明細", Font.PLAIN, 13);
    // }

    // private void setColors() {
    // colors = new Color[10];
    // colors[0] = new Color(255, 0, 0);
    // colors[1] = new Color(51, 153, 204);
    // colors[2] = new Color(51, 102, 0);
    // colors[3] = new Color(255, 0, 0);
    // colors[4] = new Color(51, 153, 204);
    // colors[5] = new Color(51, 102, 0);
    // colors[6] = new Color(255, 0, 0);
    // colors[7] = new Color(51, 153, 204);
    // colors[8] = new Color(51, 102, 0);
    // colors[9] = new Color(255, 0, 0);
    // titleColor = new Color(51, 153, 204);
    // rowTitleColor = Color.BLACK;
    // }

    List<String> rowTitle = new ArrayList<String>();
    double[] percents;

    String chartTitle;
    int rowCount;

    public void check() {
        if (percents == null || rowTitle == null) {
            dataReady = false;
        }
        if (percents.length != rowCount || rowTitle.size() != rowCount || colors.length < rowCount) {
            dataReady = false;
        }
        double temp = 0;
        for (int i = 0; i < percents.length; i++) {
            temp = temp + percents[i];
        }
        temp = temp - 1;
        if (temp < 0.01 && temp > -0.01)
            dataReady = true;
        else
            dataReady = false;
    }

    public double[] getPercents() {
        return percents;
    }

    public void setPercents(double[] percents) {
        this.percents = percents;
    }

    public List<String> getRowTitle() {
        return rowTitle;
    }

    public void setRowTitle(List<String> rowTitle) {
        this.rowTitle = rowTitle;
    }

    public String getChartTitle() {
        return chartTitle;
    }

    public void setChartTitle(String chartTitle) {
        this.chartTitle = chartTitle;
    }

    public int getRowCount() {
        return rowCount;
    }

    public void setRowCount(int rowCount) {
        this.rowCount = rowCount;
    }

    int baseForeBlankX = 10;

    public int getBaseForeBlankX() {
        return baseForeBlankX;
    }

    public void setBaseForeBlankX(int baseForeBlankX) {
        this.baseForeBlankX = baseForeBlankX;
    }

    public int getBaseTopBlankY() {
        return baseTopBlankY;
    }

    public void setBaseTopBlankY(int baseTopBlankY) {
        this.baseTopBlankY = baseTopBlankY;
    }

    public int getBaseUnderChartTitleBlankY() {
        return baseUnderChartTitleBlankY;
    }

    public void setBaseUnderChartTitleBlankY(int baseUnderChartTitleBlankY) {
        this.baseUnderChartTitleBlankY = baseUnderChartTitleBlankY;
    }

    public int getBaseRowTitleBlankX() {
        return baseRowTitleBlankX;
    }

    public void setBaseRowTitleBlankX(int baseRowTitleBlankX) {
        this.baseRowTitleBlankX = baseRowTitleBlankX;
    }

    public int getBaseRowHeightY() {
        return baseRowHeightY;
    }

    public void setBaseRowHeightY(int baseRowHeightY) {
        this.baseRowHeightY = baseRowHeightY;
    }

    public int getBaseBarHeightY() {
        return baseBarHeightY;
    }

    public void setBaseBarHeightY(int baseBarHeightY) {
        this.baseBarHeightY = baseBarHeightY;
    }

    public int getBaseWidth() {
        return baseWidth;
    }

    public void setBaseWidth(int baseWidth) {
        this.baseWidth = baseWidth;
    }

    public int getBaseHeight() {
        return baseHeight;
    }

    public void setBaseHeight(int baseHeight) {
        this.baseHeight = baseHeight;
    }

    int baseTopBlankY = 20;
    int baseUnderChartTitleBlankY = 14;
    int baseRowTitleBlankX = 6;
    int baseEndBlankX = 10;
    int baseTitleToRowTitleX = 0;

    public int getBaseTitleToRowTitleX() {
        return baseTitleToRowTitleX;
    }

    public void setBaseTitleToRowTitleX(int baseTitleToRowTitleX) {
        this.baseTitleToRowTitleX = baseTitleToRowTitleX;
    }

    int baseRowHeightY = 19;
    int baseBarHeightY = 10;
    Font font;
    int fontSize;
    int baseWidth = 430;
    int baseHeight = 231;

    public int getBaseEndBlankX() {
        return baseEndBlankX;
    }

    public void setBaseEndBlankX(int baseEndBlankX) {
        this.baseEndBlankX = baseEndBlankX;
    }

    boolean dataReady = false;

    public void paint(Graphics g) {
        super.paint(g);
        // super.paintBorder(g);

        if (dataReady) {
            int foreBlankX = (int) Math.rint(baseForeBlankX * getXratio());
            int topBlankY = (int) Math.rint(baseTopBlankY * getYratio());
            int underChartTitleBlankY = (int) Math.rint(baseUnderChartTitleBlankY * getYratio());
            int rowTitleBlankX = (int) Math.rint(baseRowTitleBlankX * getXratio());
            int titleToRowTitleX = (int) Math.rint(baseTitleToRowTitleX * getXratio());
            int endBlankX = (int) Math.rint(baseEndBlankX * getXratio());
            int rowHeightY = (int) Math.rint(baseRowHeightY * getYratio());
            int barHeightY = (int) Math.rint(baseBarHeightY * getYratio());
            int width = this.getWidth();

            int startX = foreBlankX;
            int startY = topBlankY;

            fontSize = (int) Math.rint(titleFont.getSize() * this.getRatio());
            font = new Font(titleFont.getName(), titleFont.getStyle(), fontSize);
            g.setFont(font);
            g.setColor(titleColor);
            g.drawString(chartTitle, startX, startY);

            fontSize = (int) Math.rint(rowTitleFont.getSize() * this.getRatio());
            font = new Font(rowTitleFont.getName(), rowTitleFont.getStyle(), fontSize);
            g.setFont(font);

            foreBlankX = foreBlankX + titleToRowTitleX;
            int maxLength = getStringMaxLength(g);
            FontMetrics fm = g.getFontMetrics();
            g.setColor(rowTitleColor);
            for (int i = 0; i < rowCount; i++) {
                String name = rowTitle.get(i);
                if (name == null)
                    name = "";
                int stringLength = fm.stringWidth(name);
                startX = foreBlankX + maxLength - stringLength;
                startY = topBlankY + underChartTitleBlankY + fm.getAscent() / 2 + rowHeightY * i;
                g.drawString(name, startX, startY);
            }

            int maxBarLenth = width - rowTitleBlankX - foreBlankX - maxLength - endBlankX;
            double maxPercent = getMaxPercent();
            for (int i = 0; i < rowCount; i++) {
                int barLenth = (int) Math.rint((percents[i] / maxPercent) * maxBarLenth);
                startX = foreBlankX + maxLength + rowTitleBlankX;
                startY = topBlankY + underChartTitleBlankY + rowHeightY * i;
                g.setColor(colors[i]);
                if (percents[i] != 0) {
                    g.fillRect(startX, startY, barLenth, barHeightY);
                    g.setColor(lineColor);
                    g.drawRect(startX, startY, barLenth, barHeightY);
                }
            }

            startX = foreBlankX + maxLength + rowTitleBlankX;
            startY = topBlankY + underChartTitleBlankY;
            int endY = startY + rowHeightY * (rowCount - 1) + barHeightY;
            g.setColor(lineColor);
            g.drawLine(startX, startY, startX, endY);
        }
    }

    private double getMaxPercent() {
        double temp = 0;
        for (int i = 0; i < rowCount; i++) {
            if (temp < percents[i]) {
                temp = percents[i];
            }
        }
        return temp;
    }

    private int getStringMaxLength(Graphics g) {
        FontMetrics fm = g.getFontMetrics();
        int maxLength = 0;
        for (int i = 0; i < rowCount; i++) {
            String name = rowTitle.get(i);
            if (name == null)
                name = "";
            int stringLength = fm.stringWidth(name);
            if (maxLength < stringLength) {
                maxLength = stringLength;
            }
        }
        return maxLength;
    }

    public int getRowLength() {
        return 0;
    }

    public static void main(String[] args) {
        HistogramChart chart = new HistogramChart();
        chart.setRowCount(10);
        chart.setChartTitle("10 大成交券商");
        List<String> rowTitle = new ArrayList<String>();
        rowTitle.add("中國國際金融");
        rowTitle.add("Morgan Stanley HK Sec");
        rowTitle.add("1");
        rowTitle.add("23");
        rowTitle.add("345");
        rowTitle.add("4678");
        rowTitle.add("58775");
        rowTitle.add("635345");
        rowTitle.add("7123123");
        rowTitle.add("sc中文");
        chart.setRowTitle(rowTitle);

        chart.setBackground(Color.WHITE);
        chart.setBorder(BorderFactory.createLineBorder(Color.BLACK));

        chart.setPercents(new double[] { 0.2, 0.05, 0.2, 0.05, 0.2, 0.1, 0.05, 0.05, 0.05, 0.05 });
        // chart
        // chart.setBackground(Color.RED);
        Util.testPanel(chart, 430, 231);
    }
}
