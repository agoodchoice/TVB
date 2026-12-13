package com.etnet.ui.componets;

import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

import com.etnet.ui.ResManager;

public abstract class IQBar extends ChartLabel implements Refreshable {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    public static final int FLAT = 0;
    public static final int THREE_D = 1;
    private int fillStyle = FLAT;
    private Color fromColor = new Color(255, 255, 255);
    private GradientPaint gp;
    private List<Double> dataList = new ArrayList<Double>();;
    private List<Color> dataColorList = new ArrayList<Color>();
    private List<Color> tempDataColorList = new ArrayList<Color>();
    private List<String> textList = new ArrayList<String>();
    private List<Color> textColorList = new ArrayList<Color>();
    private List<Color> tempTextColorList = new ArrayList<Color>();
    private List<Integer> barRegionsWidthList = new ArrayList<Integer>();
    private List<Object> removeObject = new ArrayList<Object>();
    private int barHeight;
    private int barWidth;
    private Color borderColor;
    private Font textFont = new Font("Arial", Font.PLAIN, 15);
    private int tempX;
    private int tempY;
    private boolean isBidAskBar = false;
    private int gap;
    private int barFixedHeight = 0;
    private int barFixedWidth = 0;
    private double barHeighRatio = 0;
    private double barWidthRatio = 0;
    private List<Boolean> justList = new ArrayList<Boolean>();

    public void refresh(String fieldID, Object value, boolean isSnapshot) {
        refresh(fieldID, value);
    }

    public IQBar(boolean isBidAskBar) {
        this.isBidAskBar = isBidAskBar;
        this.setOpaque(false);
    }

    private Graphics2D configPaint(Graphics2D g2d, Color toColor) {
        if (fillStyle == IQBar.THREE_D) {
            Point startPoint = new Point(this.tempX, this.tempY);
            Point endPoint = new Point(this.tempX, this.tempY + this.barHeight / 2 + 1);
            gp = new GradientPaint(startPoint, fromColor, endPoint, toColor, false);
            g2d.setPaint(gp);
        } else {
            g2d.setColor(toColor);
        }
        return g2d;
    }

    @Override
    protected synchronized void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (this.dataList == null || this.dataList.size() < 1) {
            return;
        }
        Graphics2D g2d = (Graphics2D) g;
        int fontSize = (int) Math.rint(this.textFont.getSize() * this.getRatio());
        Font textFont = new Font(this.textFont.getName(), this.textFont.getStyle(), fontSize);
        g2d.setFont(textFont);
        configBarParameter();
        calculateRegionWidth(g2d, this.barWidth);
        if (this.barRegionsWidthList.size() <= 0) {
            return;
        }
        int beginX = (int) (Math.rint((this.getWidth() - this.barWidth) / 2));
        int beginY = (int) (Math.rint((this.getHeight() - this.barHeight) / 2));
        tempX = beginX;
        tempY = beginY;
        if (isBidAskBar) {
            drawBidAskBar(g2d, beginX, beginY);
        } else {
            drawCommonBar(g2d, beginX, beginY);
        }
        if (this.borderColor != null) {
            g2d.setColor(borderColor);
            g2d.drawRect(tempX, tempY, this.barWidth - 1, this.barHeight);
        }
    }

    private void drawCommonBar(Graphics2D g2d, int beginX, int beginY) {
        int totalLength = 0;
        for (int i = 0; i < this.barRegionsWidthList.size(); i++) {
            int barSectorWidth = this.barRegionsWidthList.get(i);
            totalLength = totalLength + barSectorWidth;
            if (i == this.barRegionsWidthList.size() - 1) {
                // let last bar fill the total width completely
                int addtionalLength = this.barWidth - totalLength;
                barSectorWidth = barSectorWidth + addtionalLength;
            }
            // draw bar
            g2d = configPaint(g2d, this.dataColorList.get(i));
            g2d.fillRect(beginX, beginY, barSectorWidth, this.barHeight);
            // draw text
            String text = this.textList.get(i);
            g2d.setColor(this.textColorList.get(i));
            int strX = (int) Math.rint(beginX + barSectorWidth / 2.0 - g2d.getFontMetrics().stringWidth(text) / 2.0);
            int strY = (int) Math.rint(beginY + this.barHeight / 2.0 - g2d.getFontMetrics().getHeight() / 2.0
                    + g2d.getFontMetrics().getAscent());
            g2d.drawString(text, strX, strY);
            beginX = beginX + barSectorWidth;
        }
    }

    private void drawBidAskBar(Graphics2D g2d, int beginX, int beginY) {
        gap = (int) Math.rint(this.getRatio() * 3);
        int totalLength = 0;
        for (int i = 0; i < this.barRegionsWidthList.size(); i++) {
            int barSectorWidth = this.barRegionsWidthList.get(i);
            totalLength = totalLength + barSectorWidth;
            if (i == this.barRegionsWidthList.size() - 1) {
                // let last bar fill the total width completely
                int addtionalLength = this.barWidth - totalLength;
                barSectorWidth = barSectorWidth + addtionalLength;
            }
            // draw bar
            g2d = configPaint(g2d, this.dataColorList.get(i));
            g2d.fillRect(beginX, beginY, barSectorWidth, this.barHeight);
            beginX = beginX + barSectorWidth;
        }
        // draw text
        if (this.textList.size() == 2) {
            for (int i = 0; i < this.textList.size(); i++) {
                String text = this.textList.get(i);
                g2d.setColor(this.textColorList.get(i));
                int strY = (int) Math.rint(beginY + this.barHeight / 2.0 - g2d.getFontMetrics().getHeight() / 2.0
                        + g2d.getFontMetrics().getAscent());
                if (i == 0) {
                    g2d.drawString(text, this.tempX + gap, strY);
                } else {
                    g2d.drawString(text, this.tempX + this.barWidth - g2d.getFontMetrics().stringWidth(text) - gap,
                                   strY);
                }
            }
        }
    }

    private void configBarParameter() {
        // compute high
        if (this.barHeighRatio > 0) {
            this.barHeight = (int) Math.rint(this.getHeight() * this.barHeighRatio);
        } else if (this.barFixedHeight > 0 && this.barFixedHeight < this.getHeight()) {
            this.barHeight = (int) Math.rint(this.getYratio() * this.barFixedHeight);
        } else {
            this.barHeight = this.getHeight();
        }
        // compute width
        if (this.barWidthRatio > 0) {
            this.barWidth = (int) Math.rint(this.getWidth() * this.barWidthRatio);
        } else if (this.barFixedWidth > 0 && this.barFixedWidth < this.getWidth()) {
            this.barWidth = (int) Math.rint(this.getXratio() * this.barFixedWidth);
        } else {
            this.barWidth = this.getWidth();
        }
        // adjust fill color
        if (this.dataList.size() > this.dataColorList.size()) {
            int count = this.dataList.size() - this.dataColorList.size();
            for (int i = 0; i < count; i++) {
                this.dataColorList.add(Color.BLUE);
            }
        }
        if (this.dataList.size() > this.textColorList.size()) {
            int count = this.dataList.size() - this.textColorList.size();
            for (int i = 0; i < count; i++) {
                if (this.textColorList.size() > 0) {
                    this.textColorList.add(this.textColorList.get(0));
                } else {
                    this.textColorList.add(ResManager.getColor("TextColor"));
                }
            }
        }
    }

    private void calculateRegionWidth(Graphics2D g2d, int totalBarWidth) {
        barRegionsWidthList.clear();
        int w = 0;
        boolean isJust = false;
        removeObject.clear();
        justList.clear();
        double noJustTotalRatio = 0;
        int justLaterTotalWidth = 0;
        for (int i = 0; i < this.dataList.size(); i++) {
            w = (int) Math.rint(dataList.get(i) * totalBarWidth);
            if (dataList.get(i) > 0) {
                if (!isBidAskBar) {
                    int minWidth = getTextNeedMinWidth(g2d, this.textList.get(i));
                    if (w < minWidth) {
                        isJust = true;
                        w = minWidth;
                        justList.add(true);
                    } else {
                        noJustTotalRatio = noJustTotalRatio + dataList.get(i);
                        justList.add(false);
                    }
                    justLaterTotalWidth = justLaterTotalWidth + w;
                }
                barRegionsWidthList.add(w);
            } else {
                if (!this.isBidAskBar) {
                    removeObject.add(this.textList.get(i));
                    removeObject.add(this.textColorList.get(i));
                }
                removeObject.add(this.dataColorList.get(i));
                removeObject.add(dataList.get(i));
            }
        }
        for (Object obj : removeObject) {
            if (textList.contains(obj)) {
                textList.remove(obj);
            } else if (textColorList.contains(obj)) {
                textColorList.remove(obj);
            } else if (dataColorList.contains(obj)) {
                dataColorList.remove(obj);
            } else if (dataList.contains(obj)) {
                dataList.remove(obj);
            }
        }
        if (isJust) {
            adjustEachBarWidth(g2d, noJustTotalRatio, justLaterTotalWidth);
        }
    }

    private int getTextNeedMinWidth(Graphics2D g2d, String text) {
        return g2d.getFontMetrics().stringWidth(text) + 4;
    }

    private void adjustEachBarWidth(Graphics2D g2d, double noJustTotalRatio, int justLaterTotalWidth) {
        int addtionalLength = 0;
        if (barWidth < justLaterTotalWidth) {
            addtionalLength = justLaterTotalWidth - barWidth;
            for (int i = 0; i < justList.size(); i++) {
                if (!justList.get(i)) { // The no adjusted bar
                    int needDecrementWidth = (int) Math.rint(dataList.get(i) / noJustTotalRatio * addtionalLength);
                    barRegionsWidthList.set(i, barRegionsWidthList.get(i) - needDecrementWidth);
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    private List<Color> copyColorArrayList(List<Color> list) {
        ArrayList<Color> colorList = (ArrayList<Color>) list;
        return (List<Color>) colorList.clone();
    }

    public synchronized void clearData() {
        dataList.clear();
        barRegionsWidthList.clear();
        this.repaint();
    }

    public void setFillStyle(int fillStyle) {
        this.fillStyle = fillStyle;
    }

    @SuppressWarnings("unchecked")
    public synchronized void setDataList(List<Double> dataList, List<String> textList) {
        ArrayList<Double> tempDataList = (ArrayList<Double>) dataList;
        ArrayList<String> tempTextList = (ArrayList<String>) textList;
        this.dataList = (List<Double>) tempDataList.clone();
        this.textList = (List<String>) tempTextList.clone();
        this.dataColorList = this.copyColorArrayList(this.tempDataColorList);
        this.textColorList = this.copyColorArrayList(this.tempTextColorList);
        this.repaint();
    }

    public void setDataColorList(List<Color> dataColorList) {
        this.tempDataColorList = dataColorList;
        this.dataColorList = this.copyColorArrayList(dataColorList);
    }

    public void setTextColorList(List<Color> textColorList) {
        this.tempTextColorList = textColorList;
        this.textColorList = this.copyColorArrayList(this.textColorList);
    }

    public void setBarHeight(int height) {
        this.barFixedHeight = height;
    }

    public void setBarHeightRatio(double height) {
        this.barHeighRatio = height;
    }

    public void setBarWidth(int width) {
        this.barFixedWidth = width;
    }

    public void setBarWidthRatio(double width) {
        this.barWidthRatio = width;
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
    }

    public void setBaseFont(Font font) {
        this.textFont = font;
    }
}
