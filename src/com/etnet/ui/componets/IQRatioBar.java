package com.etnet.ui.componets;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Point;

import javax.swing.JPanel;

public class IQRatioBar extends JPanel {
    public static final int FLAT = 0;
    public static final int ThREE_D = 1;
    private int bgDisplayStyle = FLAT;

    public static final int CENTER = 0;
    public static final int JUSTIFY = 1;
    private int textDisplayStyle = CENTER;

    private int totalRegions = 0;
    private double[] ratioValueArray = new double[] { 0.1, 0.2, 0.3, 0.4 };
    private Color[] bgColorArray = new Color[] { Color.RED, Color.GREEN, Color.BLUE, Color.YELLOW };
    private String[] textValueArray = new String[] { "54", "101", "190", "189" };

    private Color fromColor = Color.GRAY;
    // private Color toColor = Color.CYAN;
    private Point startPoint;
    private Point endPoint;
    private GradientPaint gp;

    String leftText = "64%";
    String rightText = "36%";
    private int leftGap = 2;
    private int rightGap = 2;
    private Color textColor = Color.BLACK;
    private Font font = null;// new Font("", Font.PLAIN, 14);
    private Font baseFont = new Font("Arial", Font.PLAIN, 14);

    int baseWidth = -1;
    int baseHeight = -1;
    // int baseFontSize = -1;
    double xRatio = 1.0;
    double yRatio = 1.0;
    double ratio = 1.0;

    public IQRatioBar() {
        this(0);
    }

    public IQRatioBar(int totalRegions) {
        this.totalRegions = totalRegions;
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (totalRegions <= 0) {
            return;
        }

        Insets insets;
        if (getBorder() != null) {
            insets = this.getInsets();
        } else {
            insets = new Insets(0, 0, 0, 0);
        }

        int barWidth = getWidth() - (insets.left + insets.right);
        int barHeight = getHeight() - (insets.top + insets.bottom);

        if ((barWidth <= 0) || (barHeight <= 0)) {
            return;
        }

        double total = 0.0D;
        for (int i = 0; i < ratioValueArray.length; i++) {
            total = total + ratioValueArray[i];
        }
        if (total <= 0.0D) {
            g.setColor(this.getBackground());
            g.fillRect(0, 0, this.getWidth(), this.getHeight());
            return;
        }

        Graphics2D g2d = (Graphics2D) g;
        if (bgDisplayStyle == IQRatioBar.ThREE_D) {
            // g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            startPoint = new Point(insets.left, insets.top);
            endPoint = new Point(insets.left, insets.top + barHeight / 2);
            fromColor = new Color(255, 255, 255);
        }

        int x = 0;
        int y = 0;
        int w = 0;
        y = insets.top;
        x = insets.left;

        /* fill background for every reigion */
        for (int i = 0; i < totalRegions; i++) {
            if (i == (totalRegions - 1)) {
                // w = barWidth - x;
                w = barWidth - x + insets.left; // modified on 2010-2-10
            } else {
                w = (int) (ratioValueArray[i] * barWidth);
            }

            if (bgDisplayStyle == IQRatioBar.ThREE_D) {
                gp = new GradientPaint(startPoint, fromColor, endPoint, bgColorArray[i], false);
                g2d.setPaint(gp);
            } else {
                g2d.setColor(bgColorArray[i]);
            }
            g2d.fillRect(x, y, w, barHeight);
            x = x + w;
        }

        g2d.setColor(textColor);
        g2d.setFont(font);
        FontMetrics fm = g2d.getFontMetrics();
        int strWidth = 0;

        x = 0;
        y = 0;
        w = 0;

        y = insets.top + fm.getAscent() + (barHeight - fm.getHeight()) / 2;

        /* draw text for every region */
        if (textDisplayStyle == JUSTIFY) {
            strWidth = fm.stringWidth(leftText);
            x = insets.left + leftGap;
            g2d.drawString(leftText, x, y);

            strWidth = fm.stringWidth(rightText);
            x = barWidth - strWidth - rightGap + insets.left;
            g2d.drawString(rightText, x, y);
        } else if (textDisplayStyle == CENTER) {
            x = insets.left;
            for (int i = 0; i < totalRegions; i++) {
                if ((textValueArray[i] == null) || (textValueArray[i].trim().length() <= 0)) {
                    continue;
                }

                if (i == (totalRegions - 1)) {
                    w = barWidth - x;
                } else {
                    w = (int) (ratioValueArray[i] * barWidth);
                }

                // add on 2010-4-30
                if (w <= 0) {
                    continue;
                }

                // System.out.println("w[" + i + "]= " + w);
                strWidth = fm.stringWidth(textValueArray[i]);
                // System.out.println("strWidth[" + i + "]= " + strWidth);

                int temp = (w - strWidth) / 2;
                // System.out.println("temp[" + i + "]= " + temp);
                if (temp >= 0) {
                    x = x + temp;
                }

                // System.out.println("x[" + i + "]= " + x);
                g2d.drawString(textValueArray[i], x, y);
                x = x + w - temp;
            }
        }
    }

    private void scaleFont(double ratio) {
        font = new Font(baseFont.getName(), baseFont.getStyle(), (int) (baseFont.getSize() * ratio));
        // setFont(f);
    }

    public void setBackgroundDisplayStyle(int backgroundDisplayStyle) {
        this.bgDisplayStyle = backgroundDisplayStyle;
    }

    public void setBgColorArray(Color[] bgColorArray) {
        this.bgColorArray = bgColorArray;
    }

    @Override
    public void setBounds(int x, int y, int width, int height) {
        if (((baseWidth == -1) || (baseHeight == -1)) && ((width > 0) && (height > 0))) {
            baseWidth = width;
            baseHeight = height;
        }

        if ((width > 0) || (height >= 0)) {
            xRatio = (double) width / baseWidth;
            yRatio = (double) height / baseHeight;
            ratio = xRatio < yRatio ? xRatio : yRatio;
        }

        scaleFont(ratio);
        super.setBounds(x, y, width, height);
    }

    public void setBaseFont(Font font) {
        baseFont = font;
    }

    public void setFromColor(Color fromColor) {
        this.fromColor = fromColor;
    }

    public void setLeftGap(int leftGap) {
        this.leftGap = leftGap;
    }

    public void setLeftText(String leftText) {
        this.leftText = leftText;
    }

    public void setRatioValueArray(double[] ratioValueArray) {
        this.ratioValueArray = ratioValueArray;
    }

    public void setRightGap(int rightGap) {
        this.rightGap = rightGap;
    }

    public void setRightText(String rightText) {
        this.rightText = rightText;
    }

    public void setTextColor(Color textColor) {
        this.textColor = textColor;
    }

    public void setTextDisplayStyle(int textDisplayStyle) {
        this.textDisplayStyle = textDisplayStyle;
    }

    public void setTextValueArray(String[] textValueArray) {
        this.textValueArray = textValueArray;
    }

    public void setTotalRegions(int totalRegions) {
        this.totalRegions = totalRegions;
    }

    public void clearData() {
        this.leftText = "";
        this.rightText = "";
        for (int i = 0; i < textValueArray.length; i++) {
            textValueArray[i] = "";
        }
        for (int i = 0; i < ratioValueArray.length; i++) {
            ratioValueArray[i] = 0.0D;
        }
        this.repaint();
    }

    public Color getTextColor() {
        return textColor;
    }
}
