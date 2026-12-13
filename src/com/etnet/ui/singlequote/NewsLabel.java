package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JLabel;

import com.etnet.ui.ResManager;

public class NewsLabel extends JLabel {
    protected String newsID;
    protected String newsHeadlineStr;
    protected String newsDateTimeStr;
    protected String newsType;
    protected Font newsHeadlineBaseFont;
    protected Font newsDateTimeBaseFont;
    protected Color newsHeadlineColor;
    protected Color newsDateTimeColor;
    protected Color pointColor;

    protected int frontGap = 5;
    protected int contentGap = 10;

    private boolean isSQ = false;

    public NewsLabel(boolean isSQ) {
        super();
        this.isSQ = isSQ;

    }

    public NewsLabel() {
        super();
    }

    public NewsLabel(String string) {
        super(string);
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (this.isSQ) {
            paintComponent4SQ(g);
            return;
        }
        int x = 0;
        int y = 0;
        double ratio = TableLayout.ratio;

        if (this.isOpaque()) {
            g.setColor(this.getBackground());
            g.fillRect(0, 0, this.getWidth(), this.getHeight());
        }

        Font f = new Font(newsHeadlineBaseFont.getName(), newsHeadlineBaseFont.getStyle(), (int) (newsHeadlineBaseFont
                .getSize() * ratio));
        FontMetrics fm = g.getFontMetrics(f);
        int ascent = fm.getAscent();
        int h = fm.getHeight();

        x = x + frontGap;
        y = (this.getHeight() - h) / 2 + ascent;

        g.setFont(f);
        g.setColor(newsHeadlineColor);
        g.drawString(newsHeadlineStr, x, y);
        int w = g.getFontMetrics().stringWidth(newsHeadlineStr);

        x = x + w + contentGap;
        f = new Font(newsDateTimeBaseFont.getName(), newsDateTimeBaseFont.getStyle(), (int) (newsDateTimeBaseFont
                .getSize() * ratio));
        g.setFont(f);
        g.setColor(newsDateTimeColor);
        g.drawString(newsDateTimeStr, x, y);
    }

    protected void paintComponent4SQ(Graphics g) {
        int currentX = 0;
        int currentY = 0;
        int row1Location = 0;
        int row2Location = 0;
        double ratio = TableLayout.ratio;

        int pointDiameter = (int) (7 * ratio);
        if (this.isOpaque()) {
            g.setColor(this.getBackground());
            g.fillRect(0, 0, this.getWidth(), this.getHeight());
        }

        Font f = new Font(newsHeadlineBaseFont.getName(), newsHeadlineBaseFont.getStyle(), (int) (newsHeadlineBaseFont
                .getSize() * ratio));
        FontMetrics fm = g.getFontMetrics(f);
        int ascent = fm.getAscent();
        int labelHeight = this.getHeight();
        int labelWidth = this.getWidth();
        int strHeight = fm.getHeight();
        int pointGap = (int) (f.getSize() * 1.1);
        int rightGap = (int) (pointGap / 2);

        int leftEdgePointX = (pointGap - pointDiameter) / 2;
        int upperEdgePointY = (int) ((labelHeight / 2.0) - pointDiameter) / 2;
        row2Location = 0;

        currentX = currentX + pointGap;
        row1Location = (labelHeight / 2 - strHeight) / 2 + ascent;
        row2Location = labelHeight / 2 + row1Location;
        currentY = row1Location;

        g.setColor(pointColor);
        if ((newsHeadlineStr != null) && (!newsHeadlineStr.equals(""))) {
            ((Graphics2D) g).fillOval(leftEdgePointX, upperEdgePointY, pointDiameter, pointDiameter);
        }

        g.setFont(f);
        g.setColor(newsHeadlineColor);
        String tempString = newsHeadlineStr;
        int e = g.getFontMetrics().stringWidth(tempString);
        if ((currentX + e + rightGap) < labelWidth) {
            g.drawString(tempString, currentX, currentY);
            currentX += g.getFontMetrics().stringWidth(tempString);
        } else {
            String row1Str = "";
            String row2Str = "";
            String temp = "";
            if (ResManager.getLanguage() == ResManager.ENG) {
                row2Str = tempString;
                // boolean remainSpace = true;
                // while (remainSpace) {
                // int tempNum = row2Str.indexOf(" ");
                // tempNum++;
                // temp = row2Str.substring(0, tempNum);
                //
                // if ((g.getFontMetrics().stringWidth(row1Str + temp) + pointGap + rightGap) > labelWidth) {
                // remainSpace = false;
                // }
                // if ((g.getFontMetrics().stringWidth(row1Str + temp) + pointGap + rightGap) < labelWidth) {
                // row1Str += row2Str.substring(0, tempNum);
                // row2Str = row2Str.substring(tempNum);
                // }
                // if (!row2Str.contains(" ")) {
                // remainSpace = false;
                // }
                // }
                int headerLength = row2Str.length();
                for (int i = 0; i < headerLength; i++) {
                    int tempNum = row2Str.indexOf(" ");
                    temp = row2Str.substring(0, ++tempNum);
                    if ((g.getFontMetrics().stringWidth(row1Str + temp) + pointGap + rightGap) >= labelWidth) {
                        break;
                    } else {
                        row1Str += row2Str.substring(0, tempNum);
                        row2Str = row2Str.substring(tempNum);
                    }
                    if (!row2Str.contains(" ")) {
                        break;
                    }
                }
                if ((row1Str.length() > 0) && (row1Str.lastIndexOf(" ") == row1Str.length() - 1)) {
                    row1Str = row1Str.substring(0, row1Str.length() - 1);
                }
            } else {
                int row1StrLength = (labelWidth - pointGap - rightGap) / f.getSize();
                row1Str = tempString.substring(0, row1StrLength);
                row2Str = tempString.substring(row1StrLength);

            }

            g.drawString(row1Str, currentX, currentY);
            currentY = row2Location;
            currentX = pointGap;
            g.drawString(row2Str, currentX, currentY);
            currentX += g.getFontMetrics().stringWidth(row2Str);

        }

        f = new Font(newsDateTimeBaseFont.getName(), newsDateTimeBaseFont.getStyle(), (int) (newsDateTimeBaseFont
                .getSize() * ratio));
        g.setFont(f);
        g.setColor(newsDateTimeColor);
        if (currentX != pointGap) {
            currentX += contentGap;
        }
        if (((currentX + g.getFontMetrics().stringWidth(newsDateTimeStr)) > labelWidth)) {
            if (currentY != row2Location) {
                currentY = row2Location;
                currentX = pointGap;
            }
            g.drawString(newsDateTimeStr, currentX, currentY);
        } else {
            g.drawString(newsDateTimeStr, currentX, currentY);
        }

    }

    protected boolean isEmpty() {
        return isNewsHeadlineEmpty() && isNewsDateTimeEmpty();
    }

    private boolean isNewsHeadlineEmpty() {
        return (newsHeadlineStr == null) || (newsHeadlineStr.trim().equals(""));
    }

    private boolean isNewsDateTimeEmpty() {
        return (newsDateTimeStr == null) || (newsDateTimeStr.trim().equals(""));
    }

    public String getNewsID() {
        return newsID;
    }

    public void setNewsID(String newsID) {
        this.newsID = newsID;
    }

    public String getNewsHeadlineStr() {
        return newsHeadlineStr;
    }

    public void setNewsHeadlineStr(String newsHeadlineStr) {
        this.newsHeadlineStr = newsHeadlineStr;
    }

    public String getNewsDateTimeStr() {
        return newsDateTimeStr;
    }

    public void setNewsDateTimeStr(String newsDateTimeStr) {
        this.newsDateTimeStr = newsDateTimeStr;
    }

    public String getNewsType() {
        return newsType;
    }

    public void setNewsType(String newsType) {
        this.newsType = newsType;
    }

    public Font getNewsHeadlineBaseFont() {
        return newsHeadlineBaseFont;
    }

    public void setNewsHeadlineBaseFont(Font newsHeadlineBaseFont) {
        this.newsHeadlineBaseFont = newsHeadlineBaseFont;
    }

    public Font getNewsDateTimeBaseFont() {
        return newsDateTimeBaseFont;
    }

    public void setNewsDateTimeBaseFont(Font newsDateTimeBaseFont) {
        this.newsDateTimeBaseFont = newsDateTimeBaseFont;
    }

    public Color getNewsHeadlineColor() {
        return newsHeadlineColor;
    }

    public void setNewsHeadlineColor(Color newsHeadlineColor) {
        this.newsHeadlineColor = newsHeadlineColor;
    }

    public Color getNewsDateTimeColor() {
        return newsDateTimeColor;
    }

    public void setNewsDateTimeColor(Color newsDateTimeColor) {
        this.newsDateTimeColor = newsDateTimeColor;
    }

    public int getFrontGap() {
        return frontGap;
    }

    public void setFrontGap(int frontGap) {
        this.frontGap = frontGap;
    }

    public int getContentGap() {
        return contentGap;
    }

    public void setContentGap(int contentGap) {
        this.contentGap = contentGap;
    }

    public Color getPointColor() {
        return pointColor;
    }

    public void setPointColor(Color pointColor) {
        this.pointColor = pointColor;
    }
}
