package com.etnet.ui.portfolio.summary;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;

import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.ChartLabel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.portfolio.CurrencyExchange;
import com.etnet.ui.portfolio.summary.bean.SummaryDataAccess;
import com.etnet.ui.portfolio.summary.bean.SummaryStockInfo;
import com.etnet.ui.translog.Util;
import com.etnet.utilities.SwingUtil;

public class TopTenChartPanel extends JPanel {
    public TopTenChartPanel() {
        setText();
        setColor();
        setFont();
        createGUI();
    }

    SummaryDataAccess dataAccess;

    Font titleFont;
    Font smallFont;
    Font numberFont;
    Font codeFont;
    Color bgColor;
    Color titleColor;
    Color fgColor;
    Color lineColor;
    Color redColor;
    Color greenColor;
    double autoResizeRatio = IQController.monitorRatio;
    double autoResizeRatio1=TableLayout.ratio;

    IQLabel titleLabel = new IQLabel();
    IQLabel profitLossLabel = new IQLabel();
    double width = 465;
    double height = 320;
    TopTenChartLabel topTenChartLabel = new TopTenChartLabel();
    TopTenValueChartLabel topTenValueChartLabel = new TopTenValueChartLabel();

    private int showMode = SHOWPERCENT;
    public static final int SHOWPERCENT = 0;
    public static final int SHOWPROFITLOSS = 1;
    private String top10PerProfitLossStock = "";
    private String profitlossPercent = "";
    private String top10ProfitLossStock = "";
    private String profitloss = "";

    public void setText() {
        top10PerProfitLossStock = ResManager.getText("PortfolioScreen.summary.top10PerProfitLossStock");
        profitlossPercent = ResManager.getText("PortfolioScreen.summary.profitossPercent");
        top10ProfitLossStock = ResManager.getText("PortfolioScreen.summary.top10ProfitLossStock");
        profitloss = ResManager.getText("PortfolioScreen.summary.profitoss");

        setShowMode(this.showMode);

    }

    public void setColor() {
        bgColor = ResManager.getColor("Background_colour");
        titleColor = ResManager.getColor("Text_Link");
        fgColor = ResManager.getColor("Text");

        lineColor = ResManager.getColor("Unselected_Tabs_BG");
        int upDwonStyle = ResManager.getUpDownStyle();
        if (upDwonStyle == 0) {
            redColor = ResManager.getColor("ProfitColor");
            greenColor = ResManager.getColor("LossColor");
        } else if (upDwonStyle == 1) {
            greenColor = ResManager.getColor("ProfitColor");
            redColor = ResManager.getColor("LossColor");
        }
        this.setBackground(bgColor);
        profitLossLabel.setForeground(fgColor);
        Color OverviewPanelBGColor = ResManager.getColor("OverviewPanelBGColor");

        titleLabel.setForeground(OverviewPanelBGColor);
    }

    public void setFont() {
        titleFont = ResManager.getFont("PortfolioScreen.summaryTitleText");
        smallFont = ResManager.getFont("PortfolioScreen.summaryChartText");
        numberFont = ResManager.getFont("PortfolioScreen.summaryChartNumber");
        codeFont = ResManager.getFont("PortfolioScreen.summaryChartCode",autoResizeRatio1);

        titleLabel.setBaseFont(titleFont);
        profitLossLabel.setBaseFont(smallFont);
    }

    public void createGUI() {
        double[][] size = { { 4 / width, 461 / width }, { 22 / height, 13 / height, 285 / height } };
        this.setLayout(new TableLayout(size));
        this.add(titleLabel, "1,0");
        this.add(profitLossLabel, "1,1");
        this.add(topTenChartLabel, "0,2,1,2");

        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);

        profitLossLabel.setHorizontalAlignment(SwingConstants.LEFT);
    }

    public static void main(String[] args) {
        TopTenChartPanel panel = new TopTenChartPanel();
        Util.testPanel(panel, 475, 320);
    }

    public SummaryDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(SummaryDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public void refresh() {
        this.repaint();
    }

    public void setShowModeAndProfit(int showMode, int profitOrLoss) {
        setShowMode(showMode);
    }

    public int getShowMode() {
        return showMode;
    }

    public void setShowMode(int showMode) {
        this.showMode = showMode;

        if (showMode == SHOWPERCENT) {
            titleLabel.setText(top10PerProfitLossStock);
            profitLossLabel.setText(profitlossPercent);
            this.remove(topTenValueChartLabel);
            this.add(topTenChartLabel, "0,2,1,2");

        } else {
            titleLabel.setText(top10ProfitLossStock);
            profitLossLabel.setText(profitloss);
            this.remove(topTenChartLabel);
            this.add(topTenValueChartLabel, "0,2,1,2");
        }
        this.revalidate();
        this.repaint();
    }

    class TopTenChartLabel extends ChartLabel {

        public TopTenChartLabel() {
        }

        private int totalX;
        private int totalY;

        private int startBlankY;
        private int endBlankY;
        private int halfChartAreaY;
        private int stockCodeAndBarSpaceY;

        private double upUnitPercent;
        private double downUnitPercent;
        private double upTotal;
        private double downTotal;
        private int upGridLineNum;
        private int upGridHeight;
        private int downGridLineNum;
        private int downGridHeight;
        private int upTotalY;
        private int downTotalY;
        private int upPercentNum;
        private int downPercentNum;

        private int startX = 37;
        private int blankBetweenPercentAndYaxisX = 3;
        private int firstBarBlankX = 13;
        private int barWidth = 24;
        private int barSpacingX = 17;
        private int endBlankX = 12;
        private int xLineLength = totalX - startX - endBlankX;

        private int base_startX = 47;
        private int base_blankBetweenPercentAndYaxisX = 3;
        private int base_firstBarBlankX = 9;
        private int base_barWidth = 23;
        private int base_barSpacingX = 18;
        private int base_endBlankX = 12;

        private int base_totalX = 465;
        private int base_totalY = 265;

        private int base_startBlankY = 7;
        private int base_endBlankY = 20;

        final double[] maxValueArray = new double[] { 0.05, 0.1, 0.12, 0.15, 0.18, 0.2, 0.3, 0.4, 0.5, 0.6, 0.8, 1.0,
                1.2, 1.5, 1.8, 2.0, 3.0, 4.0, 5.0, 6.0, 8.0, 10.0, 12.0, 15.0, 18.0, 20.0, 30.0, 40.0, 50.0, 60.0,
                80.0, 100.0, 120.0, 150.0, 180.0, 200, 300, 400, 500, 600, 800, 1000, 1200, 1500, 1800 };
        final double[] unitValueArray = new double[] { 0.01, 0.02, 0.02, 0.03, 0.03, 0.04, 0.05, 0.05, 0.1, 0.1, 0.2,
                0.2, 0.2, 0.3, 0.3, 0.4, 0.5, 1.0, 1.0, 1.0, 2.0, 2.0, 2.0, 3.0, 3.0, 4.0, 5.0, 10, 10, 10, 20, 20, 20,
                30, 30, 40, 50, 50, 100, 100, 100, 200, 200, 200, 300, 300 };

        public double[] getMaxValueAndUnitValue(double value) {
            double[] retArray = { 1.0, 0.2 };
            if (value <= 0)
                return retArray;
            for (int i = 0; i < maxValueArray.length; i++) {
                if (value > maxValueArray[i]) {
                    i++;
                } else {
                    retArray[0] = maxValueArray[i];
                    retArray[1] = unitValueArray[i];
                    return retArray;
                }
            }
            retArray[0] = maxValueArray[maxValueArray.length - 1];
            retArray[1] = unitValueArray[maxValueArray.length - 1];
            return retArray;
        }

        public void paint(Graphics g) {
        	
            super.paint(g);
            
            autoResizeRatio1=TableLayout.ratio;
            codeFont = ResManager.getFont("PortfolioScreen.summaryChartCode",autoResizeRatio1);
            
            upUnitPercent = 0.2;
            downUnitPercent = 0.2;
            upTotal = 1.0;
            downTotal = 1.0;

            if (dataAccess != null) {
                SummaryStockInfo info = dataAccess.getTopData(0, TopTenPanel.PROFIT, TopTenPanel.SHOWPERCENT);
                if (info != null) {
                    double maxPercent = (Double) info.getValue(SummaryStockInfo.PROFITLOSSPER);
                    double[] tempArray = getMaxValueAndUnitValue(maxPercent);
                    upTotal = tempArray[0];
                    upUnitPercent = tempArray[1];
                }
                info = dataAccess.getTopData(0, TopTenPanel.LOSS, TopTenPanel.SHOWPERCENT);
                if (info != null) {
                    double maxPercent = -(Double) info.getValue(SummaryStockInfo.PROFITLOSSPER);
                    double[] tempArray = getMaxValueAndUnitValue(maxPercent);
                    downTotal = tempArray[0];
                    downUnitPercent = tempArray[1];
                }
            }

            startX = (int) Math.rint(base_startX * this.getXratio());
            blankBetweenPercentAndYaxisX = (int) Math.rint(base_blankBetweenPercentAndYaxisX * this.getXratio());
            firstBarBlankX = (int) Math.rint(base_firstBarBlankX * this.getXratio());
            barWidth = (int) Math.rint(base_barWidth * this.getXratio());
            barSpacingX = (int) Math.rint(base_barSpacingX * this.getXratio());
            endBlankX = (int) Math.rint(base_endBlankX * this.getXratio());

            totalX = (int) Math.rint(base_totalX * this.getXratio());
            totalY = (int) Math.rint(base_totalY * this.getYratio());

            startBlankY = (int) Math.rint(base_startBlankY * this.getYratio());
            endBlankY = (int) Math.rint(base_endBlankY * this.getYratio());

            halfChartAreaY = (totalY - startBlankY - endBlankY) / 2;
            upGridLineNum = (int) (upTotal / upUnitPercent);
            upGridHeight = halfChartAreaY / upGridLineNum;
            downGridLineNum = (int) (downTotal / downUnitPercent);
            downGridHeight = halfChartAreaY / downGridLineNum;
            upTotalY = upGridLineNum * upGridHeight;
            downTotalY = downGridLineNum * downGridHeight;
            upPercentNum = (int) (upUnitPercent * 100);
            downPercentNum = (int) (downUnitPercent * 100);
            xLineLength = totalX - startX - endBlankX;

            int fontSize = (int) Math.rint(numberFont.getSize() * this.getRatio());
            Font font = new Font(numberFont.getName(), numberFont.getStyle(), fontSize);

            g.setColor(lineColor);
            int zeroX = startX;
            int zeroY = startBlankY + halfChartAreaY;
            int axisLineEndX = zeroX + xLineLength;
            // draw Y axis
            g.drawLine(zeroX, zeroY - upTotalY, zeroX, zeroY + downTotalY);
            // draw X axis
            g.drawLine(zeroX, zeroY, axisLineEndX, zeroY);
            g.drawLine(axisLineEndX, zeroY - upTotalY, axisLineEndX, zeroY + downTotalY);

            // draw grid line
            for (int i = 1; i <= upGridLineNum; i++) {
                int lineY = zeroY - i * upGridHeight;
                g.drawLine(zeroX, lineY, axisLineEndX, lineY);
            }
            for (int i = 1; i <= downGridLineNum; i++) {
                int lineY = zeroY + i * downGridHeight;
                g.drawLine(zeroX, lineY, axisLineEndX, lineY);
            }

            // draw percent
            g.setFont(font);
            g.setColor(fgColor);
            FontMetrics fm = g.getFontMetrics();
            int zeroPercent = 0;
            int percentEndX = zeroX - blankBetweenPercentAndYaxisX;
            String numStr = Integer.toString(zeroPercent);
            int stringLength = fm.stringWidth(numStr);
            g.drawString(numStr, percentEndX - stringLength, zeroY + fm.getAscent() / 2);
            for (int i = 1; i <= upGridLineNum; i++) {
                int lineY = zeroY - i * upGridHeight;
                numStr = Integer.toString(i * upPercentNum);
                stringLength = fm.stringWidth(numStr);
                g.drawString(numStr, percentEndX - stringLength, lineY + fm.getAscent() / 2);
            }
            for (int i = 1; i <= downGridLineNum; i++) {
                int lineY = zeroY + i * downGridHeight;
                numStr = Integer.toString(-i * downPercentNum);
                stringLength = fm.stringWidth(numStr);
                g.drawString(numStr, percentEndX - stringLength, lineY + fm.getAscent() / 2);
            }

            // draw bar
            int barStartX = startX + firstBarBlankX - barWidth - barSpacingX;
            int barStartY = 0;
            int barHeight = 0;
            double percent = 0d;
            if (dataAccess != null) {
                for (int i = 0; i < 10; i++) {
                    g.setColor(redColor);
                    SummaryStockInfo info = dataAccess.getTopData(i, TopTenPanel.PROFIT, TopTenPanel.SHOWPERCENT);
                    barStartX = barStartX + barWidth + barSpacingX;
                    if (info != null) {
                        percent = (Double) info.getValue(SummaryStockInfo.PROFITLOSSPER);
                        barHeight = (int) (percent / upUnitPercent * upGridHeight);
                        if (percent != 0 && barHeight < 2)
                            barHeight = 2;
                        barStartY = zeroY - barHeight;
                        g.fillRect(barStartX, barStartY, barWidth, barHeight);
                        g.setFont(codeFont);
                        // draw stock code
                        String code = (String) info.getShowValue(StaticConst.FIELDID_CODE);
                        int codeY = barStartY - stockCodeAndBarSpaceY;
                        stringLength = fm.stringWidth(code);
                        int codeX = barStartX + barWidth / 2 - stringLength / 2 + 3;
                        // draw a rectangle
                        g.setColor(bgColor);
                        g.fillRect(codeX - 1, codeY - fm.getAscent(), stringLength + 2, fm.getAscent() + 1);
                        g.setColor(fgColor);
                        if (StaticDataController.isSZShareCode(code)) {
                            g.setColor(bgColor);
                            g.fillRect(codeX - 1, codeY - fm.getHeight() - fm.getDescent() - 3, stringLength + 2, fm
                                    .getHeight()
                                    + fm.getDescent() + 3);
                            int x = barStartX + barWidth / 2 - g.getFontMetrics().stringWidth("SZ") / 2;
                            g.setColor(fgColor);
                            SwingUtil.drawString(g, "SZ", x, codeY - g.getFontMetrics().getHeight() + 2);
                        }
                        g.drawString(code, codeX, codeY);
                    }

                    g.setColor(greenColor);
                    info = dataAccess.getTopData(i, TopTenPanel.LOSS, TopTenPanel.SHOWPERCENT);
                    if (info != null) {
                        percent = -(Double) info.getValue(SummaryStockInfo.PROFITLOSSPER);
                        barHeight = (int) (percent / downUnitPercent * downGridHeight);
                        if (percent != 0 && barHeight < 2)
                            barHeight = 2;
                        barStartY = zeroY;
                        g.fillRect(barStartX, barStartY, barWidth, barHeight);
                        g.setFont(codeFont);
                        String code = (String) info.getShowValue(StaticConst.FIELDID_CODE);
                        int codeY = barStartY + barHeight + stockCodeAndBarSpaceY + fm.getAscent() - 1;
                        stringLength = fm.stringWidth(code);
                        int codeX = barStartX + barWidth / 2 - stringLength / 2 + 3;
                        g.setColor(bgColor);
                        g.fillRect(codeX - 1, codeY - fm.getAscent(), stringLength + 2, fm.getAscent() + 1);
                        g.setColor(fgColor);
                        if (StaticDataController.isSZShareCode(code)) {
                            g.setColor(bgColor);
                            g.fillRect(codeX - 1, codeY - fm.getAscent(), stringLength + 2, 2 * fm.getHeight()
                                    - fm.getDescent());
                            int x = barStartX + barWidth / 2 - g.getFontMetrics().stringWidth("SZ") / 2;
                            g.setColor(fgColor);
                            SwingUtil.drawString(g, "SZ", x, codeY);
                            codeY += g.getFontMetrics().getHeight() - 2;
                        }
                        g.drawString(code, codeX, codeY);
                        
                        
                    }
                }
            }
        }
    }

    class TopTenValueChartLabel extends ChartLabel {
        public TopTenValueChartLabel() {
        }

        private int totalX;
        private int totalY;

        private int startBlankY;
        private int endBlankY;
        private int halfChartAreaY;
        private int stockCodeAndBarSpaceY;

        private double upUnitPercent;
        private double downUnitPercent;
        private double upTotal;
        private double downTotal;
        private int upGridLineNum;
        private int upGridHeight;
        private int downGridLineNum;
        private int downGridHeight;
        private int upTotalY;
        private int downTotalY;
        private int upPercentNum;
        private int downPercentNum;

        private int startX = 37;
        private int blankBetweenPercentAndYaxisX = 3;
        private int firstBarBlankX = 13;
        private int barWidth = 24;
        private int barSpacingX = 17;
        private int endBlankX = 12;
        private int xLineLength = totalX - startX - endBlankX;

        private int base_startX = 47;
        private int base_blankBetweenPercentAndYaxisX = 3;
        private int base_firstBarBlankX = 9;
        private int base_barWidth = 23;
        private int base_barSpacingX = 18;
        private int base_endBlankX = 12;

        private int base_totalX = 465;
        private int base_totalY = 265;

        private int base_startBlankY = 17;
        private int base_endBlankY = 20;

        final double[] maxValueArray = new double[] { 5.0, 10.0, 12.0, 15.0, 18.0, 20.0, 30.0, 40.0, 50.0, 60.0, 80.0,
                100.0, 120.0, 150.0, 180.0, 200.0, 300.0, 400.0, 500.0, 600.0, 800.0, 1000.0, 1200.0, 1500.0, 1800.0,
                2000.0, 3000.0, 4000.0, 5000.0, 6000.0, 8000.0, 10000.0, 12000.0, 15000.0, 18000.0, 20000.0, 30000.0,
                40000.0, 50000.0, 60000.0, 80000.0, 100000.0, 120000.0, 150000.0, 180000.0, 200000.0, 300000.0,
                400000.0, 500000.0, 600000.0, 800000.0, 1000000.0, 1200000.0, 1500000.0, 1800000.0, 2000000.0,
                3000000.0, 4000000.0, 5000000.0, 6000000.0, 8000000.0, 10000000.0, 12000000.0, 15000000.0, 18000000.0,
                20000000.0, 30000000.0, 40000000.0, 50000000.0, 60000000.0, 80000000.0, 100000000.0, 120000000.0,
                150000000.0, 180000000.0, 200000000.0, 300000000.0, 400000000.0, 500000000.0, 600000000.0, 800000000.0,
                1000000000.0 };

        final double[] unitValueArray = new double[] { 1, 2, 2, 3, 3, 4, 5, 5, 10, 10, 20, 20, 20, 30, 30, 40, 50, 50,
                100, 100, 200, 200, 200, 300, 300, 400, 500, 500, 1000, 1000, 2000, 2000, 2000, 3000, 3000, 4000, 5000,
                5000, 10000, 10000, 20000, 20000, 20000, 30000, 30000, 40000, 50000, 50000, 100000, 100000, 200000,
                200000, 200000, 300000, 300000, 400000, 500000, 500000, 1000000, 1000000, 2000000, 2000000, 2000000,
                3000000, 3000000, 4000000, 5000000, 5000000, 10000000, 10000000, 20000000, 20000000, 20000000,
                30000000, 30000000, 40000000, 50000000, 50000000, 100000000, 100000000, 200000000, 200000000 };

        public double[] getMaxValueAndUnitValue(double value) {
            double[] retArray = { 100, 20 };
            if (value <= 0)
                return retArray;
            for (int i = 0; i < maxValueArray.length; i++) {
                if (value > maxValueArray[i]) {
                    i++;
                } else {
                    retArray[0] = maxValueArray[i];
                    retArray[1] = unitValueArray[i];
                    return retArray;
                }

            }
            retArray[0] = maxValueArray[maxValueArray.length - 1];
            retArray[1] = unitValueArray[maxValueArray.length - 1];
            return retArray;

        }

        CurrencyExchange currencyExchange = CurrencyExchange.getInstance();

        public void paint(Graphics g) {
            super.paint(g);
            upUnitPercent = 20;
            downUnitPercent = 20;
            upTotal = 100;
            downTotal = 100;

            if (dataAccess != null) {
                SummaryStockInfo info = dataAccess.getTopData(0, TopTenPanel.PROFIT, TopTenPanel.SHOWPROFITLOSS);
                if (info != null) {
                    String code = info.getCode();
                    double maxValue = (Double) info.getValue(SummaryStockInfo.PROFITLOSS);
                    String currency = (String) info.getValue(StaticConst.FIELDID_CURRENCY);
                    if (currency != null) {
                        currency = currency.substring(0, 3);
                        if (!currency.equals(CurrencyExchange.HKD)) {
                            maxValue = currencyExchange.exchange(currency, maxValue, false);
                        }
                    }
                    double[] tempArray = getMaxValueAndUnitValue(maxValue);
                    upTotal = tempArray[0];
                    upUnitPercent = tempArray[1];
                }
                info = dataAccess.getTopData(0, TopTenPanel.LOSS, TopTenPanel.SHOWPROFITLOSS);
                if (info != null) {
                    String code = info.getCode();
                    double maxValue = -(Double) info.getValue(SummaryStockInfo.PROFITLOSS);
                    if (StaticDataController.isAShareCode(code)) {
                        maxValue = currencyExchange.exchange(CurrencyExchange.RMB_TO_HKD, maxValue, false);
                    }
                    double[] tempArray = getMaxValueAndUnitValue(maxValue);
                    downTotal = tempArray[0];
                    downUnitPercent = tempArray[1];
                }
            }

            startX = (int) Math.rint(base_startX * this.getXratio());
            blankBetweenPercentAndYaxisX = (int) Math.rint(base_blankBetweenPercentAndYaxisX * this.getXratio());
            firstBarBlankX = (int) Math.rint(base_firstBarBlankX * this.getXratio());
            barWidth = (int) Math.rint(base_barWidth * this.getXratio());
            barSpacingX = (int) Math.rint(base_barSpacingX * this.getXratio());
            endBlankX = (int) Math.rint(base_endBlankX * this.getXratio());

            totalX = (int) Math.rint(base_totalX * this.getXratio());
            totalY = (int) Math.rint(base_totalY * this.getYratio());

            startBlankY = (int) Math.rint(base_startBlankY * this.getYratio());
            endBlankY = (int) Math.rint(base_endBlankY * this.getYratio());

            halfChartAreaY = (totalY - startBlankY - endBlankY) / 2;
            upGridLineNum = (int) (upTotal / upUnitPercent);
            upGridHeight = halfChartAreaY / upGridLineNum;
            downGridLineNum = (int) (downTotal / downUnitPercent);
            downGridHeight = halfChartAreaY / downGridLineNum;
            upTotalY = upGridLineNum * upGridHeight;
            downTotalY = downGridLineNum * downGridHeight;
            upPercentNum = (int) (upUnitPercent);
            downPercentNum = (int) (downUnitPercent);
            xLineLength = totalX - startX - endBlankX;

            int fontSize = (int) Math.rint(numberFont.getSize() * this.getRatio());
            Font font = new Font(numberFont.getName(), numberFont.getStyle(), fontSize);

            g.setColor(lineColor);
            int zeroX = startX;
            int zeroY = startBlankY + halfChartAreaY;
            int axisLineEndX = zeroX + xLineLength;
            // draw Y axis
            g.drawLine(zeroX, zeroY - upTotalY, zeroX, zeroY + downTotalY);
            // draw X axis
            g.drawLine(zeroX, zeroY, axisLineEndX, zeroY);
            g.drawLine(axisLineEndX, zeroY - upTotalY, axisLineEndX, zeroY + downTotalY);

            // draw grid line
            for (int i = 1; i <= upGridLineNum; i++) {
                int lineY = zeroY - i * upGridHeight;
                g.drawLine(zeroX, lineY, axisLineEndX, lineY);
            }
            for (int i = 1; i <= downGridLineNum; i++) {
                int lineY = zeroY + i * downGridHeight;
                g.drawLine(zeroX, lineY, axisLineEndX, lineY);
            }

            // draw percent
            g.setFont(font);
            g.setColor(fgColor);
            FontMetrics fm = g.getFontMetrics();
            int zeroPercent = 0;
            int percentEndX = zeroX - blankBetweenPercentAndYaxisX;
            String numStr = Integer.toString(zeroPercent);
            int stringLength = fm.stringWidth(numStr);
            g.drawString(numStr, percentEndX - stringLength, zeroY + fm.getAscent() / 2);
            for (int i = 1; i <= upGridLineNum; i++) {
                int lineY = zeroY - i * upGridHeight;
                double number = (i * upPercentNum);
                if (number > 999999999) {
                    number = number / 1000000000;
                    if (number >= 10) {
                        numStr = Integer.toString((int) number) + "B";
                    } else {
                        numStr = Double.toString(number) + "B";
                    }
                } else if (number > 999999) {
                    number = number / 1000000;
                    if (number >= 10) {
                        numStr = Integer.toString((int) number) + "M";
                    } else {
                        numStr = Double.toString(number) + "M";
                    }
                } else if (number > 999) {
                    number = number / 1000;
                    if (number >= 10) {
                        numStr = Integer.toString((int) number) + "K";
                    } else {
                        numStr = Double.toString(number) + "K";
                    }
                } else {
                    if (number >= 10) {
                        numStr = Integer.toString((int) number);
                    } else {
                        numStr = Double.toString(number);
                    }
                }

                stringLength = fm.stringWidth(numStr);
                g.drawString(numStr, percentEndX - stringLength, lineY + fm.getAscent() / 2);
            }
            for (int i = 1; i <= downGridLineNum; i++) {
                int lineY = zeroY + i * downGridHeight;
                double number = (-i * downPercentNum);

                if (number < -999999999) {
                    number = number / 1000000000;
                    if (number <= -10) {
                        numStr = Integer.toString((int) number) + "B";
                    } else {
                        numStr = Double.toString(number) + "B";
                    }
                } else if (number < -999999) {
                    number = number / 1000000;
                    if (number <= -10) {
                        numStr = Integer.toString((int) number) + "M";
                    } else {
                        numStr = Double.toString(number) + "M";
                    }
                } else if (number < -999) {
                    number = number / 1000;
                    if (number <= -10) {
                        numStr = Integer.toString((int) number) + "K";
                    } else {
                        numStr = Double.toString(number) + "K";
                    }
                } else {
                    if (number <= -10) {
                        numStr = Integer.toString((int) number);
                    } else {
                        numStr = Double.toString(number);
                    }
                }
                stringLength = fm.stringWidth(numStr);
                g.drawString(numStr, percentEndX - stringLength, lineY + fm.getAscent() / 2);
            }

            // draw bar
            int barStartX = startX + firstBarBlankX - barWidth - barSpacingX;
            int barStartY = 0;
            int barHeight = 0;
            double percent = 0d;
            if (dataAccess != null) {
                for (int i = 0; i < 10; i++) {
                    g.setColor(redColor);
                    SummaryStockInfo info = dataAccess.getTopData(i, TopTenPanel.PROFIT, TopTenPanel.SHOWPROFITLOSS);
                    barStartX = barStartX + barWidth + barSpacingX;
                    if (info != null) {
                        percent = (Double) info.getValue(SummaryStockInfo.PROFITLOSS);
                        String code1 = info.getCode();
                        if (StaticDataController.isAShareCode(code1)) {
                            percent = currencyExchange.exchange(CurrencyExchange.RMB_TO_HKD, percent, false);
                        }

                        barHeight = (int) (percent / upUnitPercent * upGridHeight);
                        if (percent != 0 && barHeight < 2)
                            barHeight = 2;
                        barStartY = zeroY - barHeight;
                        g.fillRect(barStartX, barStartY, barWidth, barHeight);
                        g.setFont(codeFont);
                        // draw stock code
                        String code = (String) info.getShowValue(StaticConst.FIELDID_CODE);
                        int codeY = barStartY - stockCodeAndBarSpaceY;
                        stringLength = fm.stringWidth(code);
                        int codeX = barStartX + barWidth / 2 - stringLength / 2;
                        // draw a rectangle
                        g.setColor(bgColor);
                        g.fillRect(codeX - 1, codeY - fm.getAscent(), stringLength + 2, fm.getAscent() + 1);
                        if (StaticDataController.isSZShareCode(code)) {
                            g.setColor(bgColor);
                            g.fillRect(codeX - 1, codeY - fm.getHeight() - fm.getDescent() - 3, stringLength + 2, fm
                                    .getHeight()
                                    + fm.getDescent() + 3);
                            int x = barStartX + barWidth / 2 - g.getFontMetrics().stringWidth("SZ") / 2;
                            g.setColor(fgColor);
                            SwingUtil.drawString(g, "SZ", x, codeY - g.getFontMetrics().getHeight() + 2);
                        }
                        g.setColor(fgColor);
                        g.drawString(code, codeX, codeY);
                    }

                    g.setColor(greenColor);
                    info = dataAccess.getTopData(i, TopTenPanel.LOSS, TopTenPanel.SHOWPROFITLOSS);
                    if (info != null) {
                        percent = (Double) info.getValue(SummaryStockInfo.PROFITLOSS);
                        String code1 = info.getCode();
                        if (StaticDataController.isAShareCode(code1)) {
                            percent = currencyExchange.exchange(CurrencyExchange.RMB_TO_HKD, percent, false);
                        }
                        percent = -percent;
                        barHeight = (int) (percent / downUnitPercent * downGridHeight);
                        if (percent != 0 && barHeight < 2)
                            barHeight = 2;
                        barStartY = zeroY;
                        g.fillRect(barStartX, barStartY, barWidth, barHeight);
                        g.setFont(codeFont);
                        String code = (String) info.getShowValue(StaticConst.FIELDID_CODE);
                        int codeY = barStartY + barHeight + stockCodeAndBarSpaceY + fm.getAscent() - 1;
                        stringLength = fm.stringWidth(code);
                        int codeX = barStartX + barWidth / 2 - stringLength / 2;
                        g.setColor(bgColor);
                        g.fillRect(codeX - 1, codeY - fm.getAscent(), stringLength + 2, fm.getAscent() + 1);
                        g.setColor(fgColor);
                        if (StaticDataController.isSZShareCode(code)) {
                            g.setColor(bgColor);
                            g.fillRect(codeX - 1, codeY - fm.getAscent(), stringLength + 2, 2 * fm.getHeight()
                                    - fm.getDescent());
                            int x = barStartX + barWidth / 2 - g.getFontMetrics().stringWidth("SZ") / 2;
                            g.setColor(fgColor);
                            SwingUtil.drawString(g, "SZ", x, codeY);
                            codeY += g.getFontMetrics().getHeight() - 2;
                        }
                        g.drawString(code, codeX, codeY);
                    }
                }
            }
        }

    }

}
