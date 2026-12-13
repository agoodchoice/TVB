package com.etnet.ui.mainwindowbar.newsbar;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;

import javax.swing.SwingConstants;

import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.ChartLabel;
import com.etnet.ui.componets.IQLabel;

public class NewChangeLabel extends ChartLabel {
    Font font;

    String changeStr;
    String perChangeStr;

    // URL upImageURL = this.getClass().getClassLoader().getResource("resource/images/ArrowUp.gif");
    // URL downImageURL = this.getClass().getClassLoader().getResource("resource/images/ArrowDn.gif");
    // ImageIcon upImage = new ImageIcon(upImageURL);
    // ImageIcon downImage = new ImageIcon(downImageURL);
    // ImageIcon baseImage;
    // ImageIcon image = new ImageIcon();
    // IQLabel imageLabel = new IQLabel();
    IQLabel changeLabel = new IQLabel();
    IQLabel perChangeLabel = new IQLabel();

    public NewChangeLabel() {
        setColor();
        double[][] size = { { 0.40, 0.60 }, { 0.02, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        // this.add(imageLabel, "0,0");
        this.add(changeLabel, "0,1");
        this.add(perChangeLabel, "1,1");
        // changeLabel.setIcon(image);
        // imageLabel.setIcon(image);
        // imageLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        changeLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        // changeLabel.setIconTextGap(2);
        // changeLabel.setHorizontalTextPosition(SwingConstants.RIGHT);
        perChangeLabel.setHorizontalAlignment(SwingConstants.LEFT);
    }

    public void setRatio(double ratio) {
        super.setRatio(ratio);
        int fontSize = (int) Math.rint(baseNumberFont.getSize() * this.getRatio());
        font = new Font(baseNumberFont.getName(), baseNumberFont.getStyle(), fontSize);
        this.setFont(font);
        // if (baseImage != null)
        // image.setImage(baseImage.getImage()
        // .getScaledInstance(Math.max((int) (baseImage.getIconWidth() * ratio), 1),
        // Math.max((int) (baseImage.getIconHeight() * ratio), 1), Image.SCALE_DEFAULT));
    }

    public void clear() {
        this.setChangeStr(null);
        this.setPerChangeStr(null);
    }

    public void setChangeStr(String changeStr) {
        this.changeStr = changeStr;
        Double change = null;
        if (changeStr != null)
            try {
                change = Double.parseDouble(changeStr);
            } catch (NumberFormatException e) {
            }
        if (change != null) {
            if (change > 0) {
                changeLabel.setForeground(redColor);
                perChangeLabel.setForeground(redColor);
                changeLabel.setText(changeStr);
                return;
            } else if (change < 0) {
                changeLabel.setForeground(greenColor);
                perChangeLabel.setForeground(greenColor);
                changeLabel.setText(changeStr);
                return;
            }
        }

        changeLabel.setForeground(whiteColor);
        perChangeLabel.setForeground(whiteColor);
        changeLabel.setText(changeStr);
    }

    public void setPerChangeStr(String perChangeStr) {
        this.perChangeStr = perChangeStr;
        if (perChangeStr != null)
            perChangeLabel.setText("(" + perChangeStr + ")");
        else
            perChangeLabel.setText(null);

        // Double perChange = null;
        // if (perChangeStr != null)
        // try {
        // perChange = Double.parseDouble(perChangeStr.substring(0, perChangeStr.length() - 1));
        // } catch (NumberFormatException e) {
        // }
        // if (perChange != null) {
        // if (perChange > 0) {
        // changeLabel.setForeground(redColor);
        // perChangeLabel.setForeground(redColor);
        // baseImage = upImage;
        // changeLabel.setIcon(image);
        // perChangeLabel.setText("(" + perChangeStr + ")");
        // return;
        // } else if (perChange < 0) {
        // changeLabel.setForeground(greenColor);
        // perChangeLabel.setForeground(greenColor);
        // baseImage = downImage;
        // changeLabel.setIcon(image);
        // perChangeLabel.setText("(" + perChangeStr + ")");
        // return;
        // }
        // }
        //
        // changeLabel.setForeground(whiteColor);
        // perChangeLabel.setForeground(whiteColor);
        // changeLabel.setIcon(null);
        // if (perChangeStr != null)
        // perChangeLabel.setText("(" + perChangeStr + ")");
        // else
        // perChangeLabel.setText(perChangeStr);
        // return;
    }

    // public ImageIcon getBaseImage() {
    // return baseImage;
    // }
    //
    // public void setBaseImage(ImageIcon baseImage) {
    // this.baseImage = baseImage;
    // }

    public Font getBaseFont() {
        return baseNumberFont;
    }

    public void setBaseFont(Font baseNumberFont) {
        this.baseNumberFont = baseNumberFont;
    }

    Color whiteColor;

    Color redColor;
    Color greenColor;

    public void setColor() {
        whiteColor = ResManager.getColor("Price_Ticker_Text");
        redColor = ResManager.getColor(StaticConst.COLOR_UP_SHARP);
        greenColor = ResManager.getColor(StaticConst.COLOR_DOWN_SHARP);
        this.setChangeStr(this.changeStr);
    }

    Font baseNumberFont;

    public void setFont() {
        baseNumberFont = ResManager.getFont("PriceTickerNumber");
    }
}
