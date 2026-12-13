package com.etnet.ui.translog;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.JPanel;
import javax.swing.JScrollPane;

import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.Top5TransMap;
import com.etnet.storage.struct.fieldstruct.Top5TransStruct;
import com.etnet.storage.struct.fieldstruct.transstruct.TransQueue;
import com.etnet.storage.struct.fieldstruct.transstruct.TransSummary;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.translog.screen.ShHkTranslogScreen;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.ChartPanel;
import com.etnet.ui.miq.ScreenViewType;

/**
 * draw the chart of summary data
 * 
 * @author Administrator
 */
public class TransChartPanel extends ChartPanel {

    JScrollPane jScrollPane1 = new JScrollPane();
    double ratio = 1.0;
    double xratio = 1.0;
    double yratio = 1.0;
    Screen screen;
    String currencyType = "";

    boolean isTop20Chart = false;

    JPanel chartPanel = new JPanel() {
        {
            this.setOpaque(false);
        }

        public void paint(Graphics g) {
            ratio = getRatio();
            xratio = getXratio();
            yratio = getYratio();
            int width = (int) (baseHeight * xratio);

            int height = baseHeight;
            if (dataList != null && dataList.size() > 0)
                height = (int) Math.rint(((1 + dataList.size()) * baseRowHeight + baseBottomSpace) * yratio);
            this.setPreferredSize(new Dimension(width, height));
            super.paint(g);
            corePaintComponent(g);
        }
    };

    int baseWidth = 576;
    int baseHeight = 417;
    int baseRowHeight = 19;
    int baseBottomSpace = 15;

    int baseUpdateStrx = 140;

    public TransChartPanel(Screen screen) {
        this.screen = screen;
        this.initParameter();
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    public TransChartPanel(Screen screen, boolean isTop20Chart) {
        this(screen);
        this.isTop20Chart = isTop20Chart;
    }

    private void initParameter() {
        switch (screen.getScreenViewType()) {
        case MIQ: {
            int adj = 20;
            baseWidth = 576 - adj;
            baseHeight = 417;
            baseRowHeight = 15;
            baseBottomSpace = 15;

            baseUpdateStrx = 100;
            baseBox1x = 82;
            baseBox2x = 142;
            baseBox3x = 213;
            baseBox4x = 226;
            blackBoxDis = 2;
            baseBoxy = 5;
            baseBoxwidth = 10;

            baseTitleSpaceX = 2;
            baseTitle1x = 2;
            baseTitley = 15;

            baseMaxLength = 150;
            defaultTotalLength = 450;

            baseIndexStrx = 2;
            baseIndexStry = 30;
            baseLinex = 50;
            baseLinestarty = 20;
            baseLineendy = 16;
            baseBarX = 55;
            baseFirstbarY = 21;
            baseBarHeight = 10;
            baseAutoNumStrX = 60;
            baseAutoNumStrY = 30;
            baseCharWidth = 5;
            baseWordspaceWidth = 6;
            if (ResManager.getLanguage() == ResManager.ENG) {
                baseBox2x = 142 - adj;
                baseBox3x = 213 - adj - 5;
                baseBox4x = 226 - adj - 5;
            }
            break;
        }
        default: {
            baseWidth = 576;
            baseHeight = 417;
            baseRowHeight = 19;
            baseBottomSpace = 15;

            baseUpdateStrx = 140;

            baseBox1x = 260;
            baseBox2x = 330;
            baseBox3x = 410;
            baseBox4x = 428;
            blackBoxDis = 2;
            baseBoxy = 7;
            baseBoxwidth = 13;

            baseTitleSpaceX = 3;
            baseTitle1x = 7;
            baseTitley = 18;

            baseMaxLength = 330;
            defaultTotalLength = 900;

            baseIndexStrx = 10;
            baseIndexStry = 38;
            baseLinex = 65;
            baseLinestarty = 27;
            baseLineendy = 16;
            baseBarX = 71;
            baseFirstbarY = 27;
            baseBarHeight = 12;
            baseAutoNumStrX = 75;
            baseAutoNumStrY = 38;
            baseCharWidth = 6;
            baseWordspaceWidth = 10;
            break;
        }
        }
    }

    Font wordsFont = null;
    Font numFont = null;
    Color autoMatchColor = null;
    Color manualMatchColor = null;
    Color autoMatchActiveColor = null;
    Color manualMatchActiveColor = null;
    Color manualMatchTextColor = null;
    Color autoMatchTextColor = null;
    Color titleNameColor = null;
    String transPrice = null;
    String str1 = null;
    String str2 = null;
    String str3 = null;

    String updateStr = "";

    List<TransSummary> dataList;
    List<Top5TransStruct> dataList_Ashare = new ArrayList<Top5TransStruct>();
    int mostActiveAutoMatchPrice;
    int mostActiveManualMatchPrice;

    int mostActivePrice;

    int baseBox1x = 260;
    int baseBox2x = 330;
    int baseBox3x = 410;
    int baseBox4x = 428;
    int blackBoxDis = 2;
    int baseBoxy = 7;
    int baseBoxwidth = 13;

    int baseTitleSpaceX = 3;
    int baseTitle1x = 7;
    int baseTitley = 18;

    int baseMaxLength = 330;
    int defaultTotalLength = 900;
    boolean doubleAutoMatchMostActivePrice = false;

    int baseIndexStrx;
    int baseIndexStry;
    int baseLinex;
    int baseLinestarty;
    int baseLineendy;
    int baseBarX;
    int baseFirstbarY;
    int baseBarHeight;
    int baseAutoNumStrX;
    int baseAutoNumStrY;
    int baseCharWidth;
    int baseWordspaceWidth;

    private void corePaintComponent(Graphics g) {
        int blackbox1x = (int) Math.rint((baseBox1x + blackBoxDis) * xratio);
        int blackbox2x = (int) Math.rint((baseBox2x + blackBoxDis) * xratio);
        int blackbox3x = (int) Math.rint((baseBox3x + blackBoxDis) * xratio);
        int blackbox4x = (int) Math.rint((baseBox4x + blackBoxDis) * xratio);
        int blackboxy = (int) Math.rint((baseBoxy + blackBoxDis) * yratio);

        int updateStrx = (int) Math.rint(baseUpdateStrx * xratio);
        int box1x = (int) Math.rint(baseBox1x * xratio);
        int box2x = (int) Math.rint(baseBox2x * xratio);
        int box3x = (int) Math.rint(baseBox3x * xratio);
        int box4x = (int) Math.rint(baseBox4x * xratio);
        int boxy = (int) Math.rint(baseBoxy * yratio);
        int boxwidth = (int) Math.rint(baseBoxwidth * ratio);

        int title1x = (int) Math.rint(baseTitle1x * xratio);
        int title2x = (int) Math.rint((baseBox1x + baseBoxwidth + blackBoxDis + baseTitleSpaceX) * xratio);
        int title3x = (int) Math.rint((baseBox2x + baseBoxwidth + blackBoxDis + baseTitleSpaceX) * xratio);
        int title4x = (int) Math.rint((baseBox4x + baseBoxwidth + blackBoxDis + baseTitleSpaceX) * xratio);
        int titley = (int) Math.rint(baseTitley * yratio);

        int wordsSize = (int) Math.rint(wordsFont.getSize() * ratio);
        int numSize = (int) Math.rint(numFont.getSize() * ratio);
        Font newwordsFont = new Font(wordsFont.getFontName(), wordsFont.getStyle(), wordsSize);
        Font newnumFont = new Font(numFont.getFontName(), numFont.getStyle(), numSize);

        g.setColor(titleNameColor);
        g.setFont(newwordsFont);

        g.drawString(transPrice + " " + currencyType, title1x, titley);
        g.drawString(updateStr, updateStrx, titley);
        boolean isAShare = false;
        if (screen instanceof ShHkTranslogScreen) {
            isAShare = true;
        } else {
            g.drawString(str1, title2x, titley);
            g.drawString(str2, title3x, titley);
            g.drawString(str3, title4x, titley);

            g.fillRect(blackbox1x, blackboxy, boxwidth, boxwidth);
            g.fillRect(blackbox2x, blackboxy, boxwidth, boxwidth);
            g.fillRect(blackbox3x, blackboxy, boxwidth, boxwidth);
            g.fillRect(blackbox4x, blackboxy, boxwidth, boxwidth);

            g.setColor(autoMatchColor);
            g.fillRect(box1x, boxy, boxwidth, boxwidth);
            g.setColor(manualMatchColor);
            g.fillRect(box2x, boxy, boxwidth, boxwidth);
            g.setColor(autoMatchActiveColor);
            g.fillRect(box3x, boxy, boxwidth, boxwidth);
            g.setColor(manualMatchActiveColor);
            g.fillRect(box4x, boxy, boxwidth, boxwidth);
        }

        g.setFont(newnumFont);
        g.setColor(titleNameColor);

        if (isAShare) {
            paintAShareTop20(g);
        } else {
            paintHKTop20(g);
        }

    }

    private void paintAShareTop20(Graphics g) {
        if (dataList_Ashare != null && dataList_Ashare.size() != 0) {
            long totalNum = 0;
            int indexStrx = (int) Math.rint(baseIndexStrx * xratio);
            int indexStry = (int) Math.rint(baseIndexStry * yratio);
            int lineheight = (int) Math.rint(baseRowHeight * yratio);

            int linex = (int) Math.rint(baseLinex * xratio);
            int linestarty = (int) Math.rint(baseLinestarty * yratio);
            int lineendy = (int) Math.rint(baseLineendy * yratio + dataList_Ashare.size() * lineheight);

            g.drawLine(linex, linestarty, linex, lineendy);
            for (int i = 0; i < dataList_Ashare.size(); i++) {
                double price = dataList_Ashare.get(i).getPrice();
                g.drawString(Util.priceFormat(price, 3), indexStrx, indexStry + lineheight * i);
            }

            for (int i = 0; i < dataList_Ashare.size(); i++) {
                totalNum = totalNum + Util.tolong(dataList_Ashare.get(i).getAutoVolume());
            }

            double[] autopercents = new double[dataList_Ashare.size()];

            for (int i = 0; i < dataList_Ashare.size(); i++) {
                autopercents[i] = Util.tolong(dataList_Ashare.get(i).getAutoVolume()) / (double) totalNum;
            }

            // The length of the sum of all the bar
            int totalLenth = defaultTotalLength;
            int maxLength = (int) Math.rint(totalLenth * xratio);
            int barX = (int) Math.rint(baseBarX * xratio);
            int firstbarY = (int) Math.rint(baseFirstbarY * yratio);
            int barHeight = (int) Math.rint(baseBarHeight * yratio);
            int[] barWidths = new int[dataList_Ashare.size()];
            int maxWidth = 0;
            for (int i = 0; i < barWidths.length; i++) {
                if (autopercents[i] > 0) {
                    barWidths[i] = (int) (maxLength * autopercents[i]);
                    if (barWidths[i] == 0) {
                        barWidths[i] = 1;
                    }
                    maxWidth = maxWidth > barWidths[i] ? maxWidth : barWidths[i];
                }
            }
            if (maxWidth > getWidth() - barX - 60 * ratio) {
                for (int i = 0; i < barWidths.length; i++) {
                    barWidths[i] = (int) ((double) barWidths[i] / 1.4d);
                    if (barWidths[i] <= 0) {
                        barWidths[i] = 1;
                    }
                }
            }
            for (int i = 0; i < dataList_Ashare.size(); i++) {
                g.setColor(autoMatchActiveColor);

                String autoNumStr = Util.bigNumVolumeFormat(dataList_Ashare.get(i).getAutoVolume());
                int txtLength = g.getFontMetrics().stringWidth(autoNumStr);
                int x = (int) Math.rint(baseAutoNumStrX * xratio) + barWidths[i];
                if (x + txtLength > getWidth()) {
                    barWidths[i] = getWidth() - barX - txtLength - (int) (30 * xratio);
                }

                int y = (int) Math.rint(baseAutoNumStrY * yratio) + i * lineheight;
                int barLength = (int) (barWidths[i] * 0.9d);
                if (barLength == 0) {
                    barLength = 1;
                }
                g.fillRect(barX, firstbarY + i * lineheight, barLength, barHeight);
                g.setColor(autoMatchTextColor);
                x = (int) Math.rint(baseAutoNumStrX * xratio) + barLength;
                g.drawString(autoNumStr, x, y);
            }
        }
    }

    private void paintHKTop20(Graphics g) {
        if (dataList != null && dataList.size() != 0) {
            long totalNum = 0;
            int indexStrx = (int) Math.rint(baseIndexStrx * xratio);
            int indexStry = (int) Math.rint(baseIndexStry * yratio);
            int lineheight = (int) Math.rint(baseRowHeight * yratio);

            int linex = (int) Math.rint(baseLinex * xratio);
            int linestarty = (int) Math.rint(baseLinestarty * yratio);
            int lineendy = (int) Math.rint(baseLineendy * yratio + dataList.size() * lineheight);

            int automostactiveindex = -1;

            int manualmostactiveindex = -1;

            int mostactiveindex = -1;

            g.drawLine(linex, linestarty, linex, lineendy);
            for (int i = 0; i < dataList.size(); i++) {
                int price = dataList.get(i).getPrice();
                if (price == mostActiveAutoMatchPrice)
                    automostactiveindex = i;
                if (price == mostActiveManualMatchPrice)
                    manualmostactiveindex = i;
                if (price == mostActivePrice)
                    mostactiveindex = i;
                g.drawString(Util.priceFormatSpe(price), indexStrx, indexStry + lineheight * i);
            }

            double[] autopercents = new double[dataList.size()];
            double[] manualpercents = new double[dataList.size()];

            for (int i = 0; i < dataList.size(); i++) {
                totalNum = totalNum + Util.tolong(dataList.get(i).getAutoMatchVolume())
                        + Util.tolong(dataList.get(i).getManualMatchVolume());
            }
            for (int i = 0; i < dataList.size(); i++) {
                autopercents[i] = Util.tolong(dataList.get(i).getAutoMatchVolume()) / (double) totalNum;
                manualpercents[i] = Util.tolong(dataList.get(i).getManualMatchVolume()) / (double) totalNum;
            }

            // The length of the sum of all the bar
            int totalLenth = defaultTotalLength;
            if (mostactiveindex != -1 && mostactiveindex < autopercents.length) {
                double mostactivepercent = autopercents[mostactiveindex] + manualpercents[mostactiveindex];
                // to ensure the maximum color bar's length is not more than 350px
                totalLenth = (int) Math.rint(baseMaxLength / mostactivepercent);
            }
            int maxLength = (int) Math.rint(totalLenth * xratio);
            int barX = (int) Math.rint(baseBarX * xratio);
            int firstbarY = (int) Math.rint(baseFirstbarY * yratio);
            int barHeight = (int) Math.rint(baseBarHeight * yratio);

            for (int i = 0; i < dataList.size(); i++) {
                if (i == automostactiveindex && !this.isDoubleAutoMatchMostActivePrice()) {
                    g.setColor(autoMatchActiveColor);
                } else
                    g.setColor(autoMatchColor);
                int autolength = 0;
                if (autopercents[i] > 0) {
                    autolength = (int) (maxLength * autopercents[i] * 0.9);
                    if (autolength == 0)
                        autolength = 1;
                }
                g.fillRect(barX, firstbarY + i * lineheight, autolength, barHeight);

                if (i == manualmostactiveindex) {
                    g.setColor(manualMatchActiveColor);
                } else
                    g.setColor(manualMatchColor);

                int manuallength = 0;
                if (manualpercents[i] > 0) {
                    manuallength = (int) (maxLength * manualpercents[i] * 0.9);
                    if (manuallength == 0)
                        manuallength = 1;
                }
                g.fillRect(barX + autolength, firstbarY + i * lineheight, manuallength, barHeight);

                int x = (int) Math.rint(baseAutoNumStrX * xratio) + autolength + manuallength;
                int y = (int) Math.rint(baseAutoNumStrY * yratio) + i * lineheight;
                int charWidth = (int) Math.rint(baseCharWidth * ratio);
                int wordspaceWidth = (int) Math.rint(baseWordspaceWidth * ratio);

                String autoNumStr = Util.bigNumVolumeFormat(dataList.get(i).getAutoMatchVolume());
                String manualNumStr = Util.bigNumVolumeFormat(dataList.get(i).getManualMatchVolume());
                g.setColor(autoMatchTextColor);
                g.drawString(autoNumStr, x, y);
                g.setColor(manualMatchTextColor);
                g.drawString(manualNumStr, x + autoNumStr.length() * charWidth + wordspaceWidth, y);
            }
        }
    }

    /**
     * init panel
     */
    public void createGUI() {
        double size[][] = { { TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));

        jScrollPane1.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        jScrollPane1.setBorder(null);
        jScrollPane1.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane1.getViewport().add(chartPanel, null);

        this.setPreferredSize(new Dimension(baseWidth, baseHeight));
        chartPanel.setOpaque(true);

        this.add(jScrollPane1, "0,0");
        this.setOpaque(true);
    }

    public void refresh(TransQueue queue) {
        if (queue != null) {
            List<TransSummary> list = queue.getTop20();
            int autoMatchMostActivePrice = Util.toint(queue.getTop20AutoMatchMostActivePrice());
            int manualMatchMostActivePrice = Util.toint(queue.getTop20ManualMatchMostActivePrice());
            int mostActivePrice = Util.toint(queue.getTop20MostActivePrice());

            this.setDataList(list);
            this.setMostActiveAutoMatchPrice(autoMatchMostActivePrice);
            this.setMostActiveManualMatchPrice(manualMatchMostActivePrice);
            this.setMostActivePrice(mostActivePrice);
            this.setDoubleAutoMatchMostActivePrice(queue.isDoubleAutoMatchMostActivePrice());
            this.setMostActiveManualMatchPrice(manualMatchMostActivePrice);
            this.validate();
            this.repaint();
            int width = (int) Math.rint(baseWidth * xratio);

            int height = (int) Math.rint(baseHeight * yratio);
            if (dataList != null && dataList.size() > 0) {
                int newHeight = (int) Math.rint(((1 + dataList.size()) * baseRowHeight + baseBottomSpace) * yratio);
                if (newHeight > height)
                    height = newHeight;
            }
            chartPanel.setSize(new Dimension(width, height));
        }
    }

    public void refresh(Top5TransMap topVal) {
        if (topVal != null) {
            dataList_Ashare.clear();
            Map<Double, Top5TransStruct> map = topVal.getMap();
            Top5TransStruct struct = null;
            for (Double key : map.keySet()) {
                struct = map.get(key);
                dataList_Ashare.add(struct);
            }
            this.validate();
            this.repaint();
            int width = (int) Math.rint(baseWidth * xratio);

            int height = (int) Math.rint(baseHeight * yratio);
            if (dataList_Ashare != null && dataList_Ashare.size() > 0) {
                int newHeight = (int) Math.rint(((1 + dataList_Ashare.size()) * baseRowHeight + baseBottomSpace)
                        * yratio);
                if (newHeight > height)
                    height = newHeight;
            }
            chartPanel.setSize(new Dimension(width, height));
        }
    }

    public void refresh(String currencyType) {
        if (currencyType != null) {
            if (currencyType.length() > 5) {
                this.currencyType = " " + currencyType;
            } else if (currencyType.length() >= 3) {
                this.currencyType = " " + currencyType.substring(0, 3);
            }

            this.validate();
            this.repaint();
        }
    }

    public void refresh(QuoteStruct struct) {
        Map fieldValueMap = struct.getFieldValueMap();

        String currencyType_temp = (String) fieldValueMap.get(ResManager.getFieldID("currency"));
        if (currencyType_temp != null && currencyType_temp.length() >= 3) {
            this.currencyType = " " + currencyType_temp.substring(0, 3);
            this.validate();
            this.repaint();
        }

        TransQueue queue = (TransQueue) fieldValueMap.get(ResManager.getFieldID("transQueue_1"));
        if (queue != null) {
            List<TransSummary> list = queue.getFilteredSummarys();
            int autoMatchMostActivePrice = Util.toint(queue.getFilteredAutoMatchMostActivePrice());
            int manualMatchMostActivePrice = Util.toint(queue.getFilteredManualMatchMostActivePrice());
            int mostActivePrice = Util.toint(queue.getFilteredMostActivePrice());

            this.setDataList(list);
            this.setMostActiveAutoMatchPrice(autoMatchMostActivePrice);
            this.setMostActiveManualMatchPrice(manualMatchMostActivePrice);
            this.setMostActivePrice(mostActivePrice);
            this.validate();
            this.repaint();
            int width = (int) Math.rint(baseWidth * xratio);

            int height = (int) Math.rint(baseHeight * yratio);
            if (dataList != null && dataList.size() > 0) {
                int newHeight = (int) Math.rint(((1 + dataList.size()) * baseRowHeight + baseBottomSpace) * yratio);
                if (newHeight > height)
                    height = newHeight;
            }
            chartPanel.setSize(new Dimension(width, height));
        }

    }

    /**
     * Clear internal data
     */
    public void clearData() {
        dataList_Ashare.clear();
        this.setDataList(null);
        this.repaint();
    }

    public List<TransSummary> getDataList() {
        return dataList;
    }

    public void setDataList(List<TransSummary> dataList) {
        this.dataList = dataList;
    }

    public int getMostActiveAutoMatchPrice() {
        return mostActiveAutoMatchPrice;
    }

    public void setMostActiveAutoMatchPrice(int mostActiveAutoMatchPrice) {
        this.mostActiveAutoMatchPrice = mostActiveAutoMatchPrice;
    }

    public int getMostActiveManualMatchPrice() {
        return mostActiveManualMatchPrice;
    }

    public void setMostActiveManualMatchPrice(int mostActiveManualMatchPrice) {
        this.mostActiveManualMatchPrice = mostActiveManualMatchPrice;
    }

    public int getMostActivePrice() {
        return mostActivePrice;
    }

    public void setMostActivePrice(int mostActivePrice) {
        this.mostActivePrice = mostActivePrice;
    }

    /**
     * collect fieldid of interfaces, put it into fieldSet, this method will be called by screen
     * 
     * @param fieldSet
     */
    public void addField(Set<String> fieldSet) {
        if (fieldSet != null) {
            ResManager.getFieldID("buySellTurnoverRatioBar");
            fieldSet.add(ResManager.getFieldID("transQueue_1"));
            fieldSet.add(ResManager.getFieldID("currency"));// ResManager.getFieldID("currency")
        }
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("Background_colour");
        titleNameColor = ResManager.getColor("Text");
        autoMatchColor = ResManager.getColor("AMS_Others");
        manualMatchColor = ResManager.getColor("Non-AMS_Others");
        manualMatchTextColor = ResManager.getColor("Non-AMS_Text");
        autoMatchTextColor = ResManager.getColor("AMS_Text");
        autoMatchActiveColor = ResManager.getColor("AMS_Most_Active");
        manualMatchActiveColor = ResManager.getColor("Non-AMS_Most_Active");

        this.setBackground(bgColor);
        jScrollPane1.setBackground(bgColor);
        chartPanel.setBackground(bgColor);
    }

    public void setFont() {
        switch (screen.getScreenViewType()) {
        case MIQ: {
            setFont_MIQ();
            break;
        }
        default: {
            setFont_FIQ();
            break;
        }
        }
    }

    private void setFont_MIQ() {
        wordsFont = ResManager.getFont("MiqTranSummaryScreen.SummaryText");
        numFont = ResManager.getFont("MiqTranSummaryScreen.SummaryNumber");
    }

    private void setFont_FIQ() {
        wordsFont = ResManager.getFont("TranslogScreen.SummaryText");
        numFont = ResManager.getFont("TranslogScreen.SummaryNumber");
    }

    public void setText() {
        transPrice = ResManager.getText("TranslogScreen.TranPriceTitle");
        if (screen.getScreenViewType() == ScreenViewType.MIQ) {
            transPrice = ResManager.getText("MiqTransSummaryScreen.TranPriceTitle");
        }
        str1 = ResManager.getText("TranslogScreen.AutoMatchTitle");
        str2 = ResManager.getText("TranslogScreen.ManualMatchTitle");
        str3 = ResManager.getText("TranslogScreen.MostActiveTitle");

        if (this.isTop20Chart) {
            updateStr = ResManager.getText("TranslogScreen.UpdateEvery15Sec");// "Update every 15 sec";
        } else {
            updateStr = "";
        }

        initParameter();
    }

    public boolean isDoubleAutoMatchMostActivePrice() {
        return doubleAutoMatchMostActivePrice;
    }

    public void setDoubleAutoMatchMostActivePrice(boolean doubleAutoMatchMostActivePrice) {
        this.doubleAutoMatchMostActivePrice = doubleAutoMatchMostActivePrice;
    }
}
