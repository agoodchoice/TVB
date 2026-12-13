package com.etnet.ui.miq.medsinglequote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.util.Map;

import javax.swing.JPanel;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.HandCursorMouseListener;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.singlequote.TransactionChart;
import com.etnet.ui.translog.Util;

public class MedTransactionChart extends TransactionChart {
    public MedTransactionChart(Screen screen) {
        super(screen);
    }

    public void createGUI() {
        titleLabel = new IQLabel();
        titlePanel = new JPanel(new TableLayout(new double[][] { { 2, TableLayout.FILL }, { TableLayout.FILL } }));
        titlePanel.add(titleLabel, "1, 0");

        final double BH = 120D;
        double size[][] = { { TableLayout.FILL }, { 18 / BH, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(titlePanel, "0,0");
        this.add(chartPanel, "0,1");
        titlePanel.addMouseListener(new HandCursorMouseListener() {
            public void mouseClicked(MouseEvent e) {
                String code = screen.getCode();
                Map<Object, Object> paramMap = IQController.getInstance().getParamMap(IQClient.MED_TRANSACTION_ID);
                paramMap.put(StaticConst.SCREENPARAM_CODE, code);
                IQController.getInstance().userPressedMenuitem(IQClient.MED_TRANSACTION_ID, paramMap);
            }
        });
        chartPanel.addMouseListener(new HandCursorMouseListener() {
            public void mouseClicked(MouseEvent e) {
                String code = screen.getCode();
                Map<Object, Object> paramMap = IQController.getInstance().getParamMap(IQClient.MED_TRANSACTION_ID);
                paramMap.put(StaticConst.SCREENPARAM_CODE, code);
                IQController.getInstance().userPressedMenuitem(IQClient.MED_TRANSACTION_ID, paramMap);
            }
        });
        this.setOpaque(true);
    }

    protected void paintChart(Graphics g) {
        int tranPriceTitleX = (int) Math.rint(2 * xratio);
        int tranVolumeTitleX = (int) Math.rint(92 * xratio);
        int titley = (int) Math.rint(11 * yratio);

        // int box1x = (int) Math.rint(133 * xratio);
        // int blackbox1x = (int) Math.rint(135 * xratio);
        // int AMSTitleX = (int) Math.rint(148 * xratio);
        //
        // int box2x = (int) Math.rint(193 * xratio);
        // int blackbox2x = (int) Math.rint(195 * xratio);
        // int nonAMSTitleX = (int) Math.rint(208 * xratio);
        int box1x = (int) Math.rint(118 * xratio);
        int blackbox1x = (int) Math.rint(120 * xratio);
        int AMSTitleX = (int) Math.rint(133 * xratio);

        int box2x = (int) Math.rint(183 * xratio);
        int blackbox2x = (int) Math.rint(185 * xratio);
        int nonAMSTitleX = (int) Math.rint(198 * xratio);

        int boxy = (int) Math.rint(2 * yratio);
        int blackboxy = (int) Math.rint(4 * yratio);
        int boxwidth = (int) Math.rint(10 * ratio);

        int wordsSize = (int) Math.rint(wordsFont.getSize() * ratio);
        int numSize = (int) Math.rint(numFont.getSize() * ratio);
        Font newwordsFont = new Font(wordsFont.getFontName(), wordsFont.getStyle(), wordsSize);
        Font newnumFont = new Font(numFont.getFontName(), numFont.getStyle(), numSize);

        /* draw title background */
        int titleHeight = (int) Math.rint(18 * ratio);
        int titleWidth = (int) this.getSize().getWidth();
        g.setColor(titleBgColor);
        g.fillRect(0, 0, titleWidth, titleHeight);

        g.setColor(textColor);
        g.setFont(newwordsFont);

        g.drawString(transPriceTitle + this.currency, tranPriceTitleX, titley);
        // g.drawString(transVolumeTitle, tranVolumeTitleX, titley);
        g.drawString(AMSTitle, AMSTitleX, titley);
        g.drawString(nonAMSTitle, nonAMSTitleX, titley);

        g.fillRect(blackbox1x, blackboxy, boxwidth, boxwidth);
        g.fillRect(blackbox2x, blackboxy, boxwidth, boxwidth);

        g.setColor(AMSColor);
        g.fillRect(box1x, boxy, boxwidth, boxwidth);
        g.setColor(nonAMSColor);
        g.fillRect(box2x, boxy, boxwidth, boxwidth);

        g.setFont(newnumFont);
        g.setColor(titleNameColor);
        if (dataList != null && dataList.size() != 0) {
            /* draw price text */
            int priceStrWidth = 0;
            int priceStrMaxWidth = 0;
            String priceStr = "";
            int priceStrX = 2;
            int gap = 5;
            int indexStrx = (int) Math.rint(2 * xratio);
            int indexStry = (int) Math.rint(30 * yratio);
            int lineheight = (int) Math.rint(16 * yratio);
            for (int i = 0; i < dataList.size(); i++) {
                double price = dataList.get(i).getPrice();

                priceStr = Util.priceFormat(price, 3);
                g.drawString(priceStr, indexStrx, indexStry + lineheight * i);
                priceStrWidth = g.getFontMetrics().stringWidth(priceStr);
                priceStrMaxWidth = Math.max(priceStrMaxWidth, priceStrWidth);
            }

            /* draw vertical line */
            int linex = priceStrX + priceStrMaxWidth + gap;
            int linestarty = (int) Math.rint(19 * yratio);
            int lineendy = (int) Math.rint(19 * yratio + dataList.size() * lineheight);
            g.drawLine(linex, linestarty, linex, lineendy);

            double[] autopercents = new double[dataList.size()];
            double[] manualpercents = new double[dataList.size()];

            long maxVolume = 0;
            long tempVolume = 0;
            for (int i = 0; i < dataList.size(); i++) {
                tempVolume = Util.tolong(dataList.get(i).getAutoVolume())
                        + Util.tolong(dataList.get(i).getNAutoVolume());
                if (maxVolume < tempVolume) {
                    maxVolume = tempVolume;
                }
            }
            for (int i = 0; i < dataList.size(); i++) {
                autopercents[i] = Util.tolong(dataList.get(i).getAutoVolume()) / (double) maxVolume;
                manualpercents[i] = Util.tolong(dataList.get(i).getNAutoVolume()) / (double) maxVolume;
            }

            // The length of the sum of all the bar
            int totalLenth = 90;
            int maxLength = (int) Math.rint(totalLenth * xratio);
            int barX = linex + gap;
            int firstbarY = (int) Math.rint(22 * yratio);
            int barHeight = (int) Math.rint(10 * yratio);

            for (int i = 0; i < dataList.size(); i++) {
                /* draw AMS */
                g.setColor(AMSColor);
                int autolength = 0;
                if (autopercents[i] > 0) {
                    autolength = (int) (maxLength * autopercents[i]);
                    if (autolength == 0)
                        autolength = 1;
                }
                g.fillRect(barX, firstbarY + i * lineheight, autolength, barHeight);

                /* draw nonAMS */
                g.setColor(nonAMSColor);
                int manuallength = 0;
                if (manualpercents[i] > 0) {
                    manuallength = (int) (maxLength * manualpercents[i]);
                    if (manuallength == 0) {
                        manuallength = 1;
                    }
                }
                g.fillRect(barX + autolength, firstbarY + i * lineheight, manuallength, barHeight);

                /* draw transact volume text */
                int x = barX + autolength + manuallength + gap;
                int y = (int) Math.rint(30 * yratio) + i * lineheight;
                int charWidth = (int) Math.rint(5 * ratio);
                int wordspaceWidth = (int) Math.rint(7 * ratio);
                String autoNumStr = Util.volumeFormat(dataList.get(i).getAutoVolume());
                String manualNumStr = Util.volumeFormat(dataList.get(i).getNAutoVolume());
                g.setColor(AMSColor);
                g.drawString(autoNumStr, x, y);
                g.setColor(nonAMSColor);
                g.drawString(manualNumStr, x + autoNumStr.length() * charWidth + wordspaceWidth, y);
            }
        }
    }

    public void setColor() {
        Color backgroundColour = ResManager.getColor("BackgroundColour");

        titleNameColor = ResManager.getColor("ColNameColor");
        // titleBgColor = ResManager.getColor("Legend_Title_BG");
        titleBgColor = backgroundColour;
        Color titleBarBgColor = ResManager.getColor("Legend_Title_BG");
        textColor = ResManager.getColor("TextColor");
        AMSColor = ResManager.getColor("AMS_Most_Active");
        nonAMSColor = ResManager.getColor("Non-AMS_Most_Active");

        this.setBackground(backgroundColour);
        chartPanel.setBackground(backgroundColour);
        titleLabel.setForeground(textColor);
        titlePanel.setBackground(titleBarBgColor);
    }

    public void setFont() {
        Font titleBarSmallFont = ResManager.getFont("MedSingleQuoteScreen.TitleBarSmallFont");
        wordsFont = ResManager.getFont("MedSingleQuoteScreen.Top5TranNameFont");
        numFont = ResManager.getFont("MedSingleQuoteScreen.Top5TranValueFont");
        titleLabel.setBaseFont(titleBarSmallFont);
    }
}
