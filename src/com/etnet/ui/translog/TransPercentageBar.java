package com.etnet.ui.translog;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;

import javax.swing.JFrame;
import javax.swing.JPanel;

import com.etnet.ui.componets.ChartLabel;
import com.etnet.ui.componets.ScalePanel;

/**
 * this class draw a bar to show the percentages;
 * 
 * @author larry
 */
public class TransPercentageBar extends ChartLabel {
    public TransPercentageBar() {
        super();
        this.createGUI();
    }

    // int[] allDayPercent={32,21,18,29};
    // int[] blockTradePercent={22,11,38,39};
    double[] percents;

    /**
     * init panel
     */
    public void createGUI() {
        this.setOpaque(true);
    }

    Font baseFont = new Font("Arial", Font.BOLD, 12);

    public Font getBaseFont() {
        return baseFont;
    }

    public void setBaseFont(Font baseFont) {
        this.baseFont = baseFont;
    }

    int basestartx = 3;
    int basestarty = 3;
    int barLength;

    int barWidth = 14;
    Color[] barColors = { new Color(200, 240, 250), new Color(127, 197, 222), new Color(253, 165, 198),
            new Color(255, 202, 222) };

    public Color[] getBarColors() {
        return barColors;
    }

    public void setBarColors(Color[] barColors) {
        this.barColors = barColors;
    }

    int[] percentages = new int[4];

    public void paint(Graphics g) {
        barLength = this.getWidth() - 5;
        super.paint(g);
        double xratio = this.getXratio();
        double yratio = this.getYratio();

        int startx = (int) (basestartx * xratio);
        int starty = (int) (basestarty * yratio);
        int[] length = new int[4];
        int newBarWidth = (int) Math.rint(barWidth * yratio) - 1;
        if (percents != null && percents.length == 4) {
            for (int i = 0; i < percents.length; i++) {
                length[i] = (int) Math.rint(percents[i] * barLength);
                if (percents[i] > 0 && length[i] == 0)
                    length[i] = 1;
                if (length[i] > 0) {
                    g.setColor(barColors[i]);
                    g.fillRect(startx, starty, length[i], newBarWidth);
                }
                startx = startx + length[i];
            }

            int fontSize = (int) Math.rint(baseFont.getSize() * this.getRatio());
            Font font = new Font(baseFont.getName(), baseFont.getStyle(), fontSize);
            g.setFont(font);
            g.setColor(Color.BLACK);
            startx = (int) (basestartx * xratio);

            int askRatio = (int) Math.rint((percents[0] + percents[1]) * 100);
            int bidRatio = (int) Math.rint((percents[2] + percents[3]) * 100);
            int bary = starty + newBarWidth / 2 + fontSize / 2 - 1;
            int barx;
            // if (bidRatio == 100) {
            // barx = barLength - fontSize * 3;
            // } else {
            // barx = barLength - fontSize * 2;
            // }
            int str2LengthInPixel = g.getFontMetrics().stringWidth(Integer.toString(bidRatio) + "%");
            barx = barLength - str2LengthInPixel - 1;

            if (askRatio > 0 || bidRatio > 0) {
                g.drawString(Integer.toString(askRatio) + "%", startx + 2, bary);
                g.drawString(Integer.toString(bidRatio) + "%", barx + 2, bary);
            }

            // for (int i = 0; i < percents.length; i++) {
            // percentages[i]=(int) Math.rint(percents[i]*100);
            // if(percentages[i]>0){
            // int barx=startx+length[i]/2-fontSize;
            // if(barx<0)
            // barx=0;
            // int bary=starty+newBarWidth/2+fontSize/2;
            // g.drawString(Integer.toString(percentages[i])+"%", barx, bary);
            // }
            // startx = startx + length[i];
            // }
        }
    }

    // test method
    public static void main(String[] args) {
        JFrame f = new JFrame();
        Container c = f.getContentPane();
        double size[][] = { { TableLayout.FILL }, { TableLayout.FILL } };
        c.setLayout(new TableLayout(size));
        JPanel j1 = new ScalePanel();
        c.add(j1, "0,0");

        j1.setLayout(new TableLayout(size));
        j1.add(new TransPercentageBar(), "0,0");

        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setSize(new Dimension(205 + 8, 20 + 30));
        f.setVisible(true);
    }

    public double[] getPercents() {
        return percents;
    }

    public void setPercents(double[] percents) {
        this.percents = percents;
    }

}
