package com.etnet.ui.mainwindowbar.indexbar;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;

import javax.swing.SwingConstants;

import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.ChartLabel;
import com.etnet.ui.componets.IQLabel;

public class ChangeLabelFHSI extends ChartLabel {
    Font baseNumberFont = new Font("Arial", Font.BOLD, 13);
    Font font;

    String changeStr;
    String perChangeStr;
    private boolean isAppliedNewColorStyle = false;

    public void setApplayNewColorStyle(boolean isAppliedNewColorStyle) {
        this.isAppliedNewColorStyle = isAppliedNewColorStyle;
    }

    // URL upImageURL = this.getClass().getClassLoader().getResource("resource/images/ArrowUp.gif");
    // URL downImageURL = this.getClass().getClassLoader().getResource("resource/images/ArrowDn.gif");
    // ImageIcon upImage = new ImageIcon(upImageURL);
    // ImageIcon downImage = new ImageIcon(downImageURL);
    // ImageIcon baseImage;
    // ImageIcon image = new ImageIcon();
    // IQLabel imageLabel = new IQLabel();
    IQLabel changeLabel = new IQLabel();
    IQLabel perChangeLabel = new IQLabel();

    public ChangeLabelFHSI() {
        // double[][] size = { { 0.43, 0.57 }, { TableLayout.FILL } };
        // double[][] size = { { 0.36, 0.64 }, { TableLayout.FILL } };
        double[][] size = { { 0.42, 0.58 }, { TableLayout.FILL } };
        // double[][] size = { { 0.40, 0.60 }, { TableLayout.FILL } };

        this.setLayout(new TableLayout(size));
        // this.add(imageLabel, "0,0");
        this.add(changeLabel, "0,0");
        this.add(perChangeLabel, "1,0");
        // imageLabel.setIcon(image);
        // imageLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        changeLabel.setHorizontalAlignment(SwingConstants.LEFT);
        perChangeLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        setColor();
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
        changeLabel.setText(changeStr);
        Double change = null;

        if (changeStr != null) {
            try {
                change = Double.parseDouble(changeStr);
            } catch (NumberFormatException e) {

            }
            if (change != null) {
                if (this.isAppliedNewColorStyle) {
                    changeLabel.setChange(change, Parameters.nominalChgColor);
                    perChangeLabel.setChange(change, Parameters.nominalChgColor);
                }
            }
        }
        return;
        // Double change = null;
        // if (changeStr != null)
        // try {
        // change = Double.parseDouble(changeStr);
        // } catch (NumberFormatException e) {
        // }
        // if (change != null) {
        // if (change > 0) {
        // changeLabel.setForeground(redColor);
        // perChangeLabel.setForeground(redColor);
        // // baseImage = upImage;
        // // imageLabel.setIcon(image);
        // changeLabel.setText(changeStr);
        // return;
        // } else if (change < 0) {
        // changeStr = changeStr.substring(1);
        // changeLabel.setForeground(greenColor);
        // perChangeLabel.setForeground(greenColor);
        // // baseImage = downImage;
        // // imageLabel.setIcon(image);
        // return;
        // }
        // }
        //
        // changeLabel.setForeground(whiteColor);
        // perChangeLabel.setForeground(whiteColor);
        // imageLabel.setIcon(null);
        // changeLabel.setText(changeStr);
        // return;
    }

    public void setPerChangeStr(String perChangeStr) {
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
        // imageLabel.setIcon(image);
        // perChangeLabel.setText("(" + perChangeStr + ")");
        // return;
        // } else if (perChange < 0) {
        // changeLabel.setForeground(greenColor);
        // perChangeLabel.setForeground(greenColor);
        // baseImage = downImage;
        // imageLabel.setIcon(image);
        // perChangeLabel.setText("(" + perChangeStr + ")");
        // return;
        // }
        // }
        //
        // changeLabel.setForeground(whiteColor);
        // perChangeLabel.setForeground(whiteColor);
        // imageLabel.setIcon(null);
        if (perChangeStr != null)
            perChangeLabel.setText("(" + perChangeStr + ")");
        else
            perChangeLabel.setText(perChangeStr);
        return;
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

    private Color whiteColor;

    // private Color redColor;
    // private Color greenColor;

    public void setColor() {
        whiteColor = ResManager.getColor("IndexBarScreen.TextColor");
        // redColor = ResManager.getColor("Price_Up_Value");
        // greenColor = ResManager.getColor("Price_Down_Value");

        changeLabel.setForeground(whiteColor);
        perChangeLabel.setForeground(whiteColor);
        if (this.isAppliedNewColorStyle) {
            changeLabel.setFgColor(ResManager.getColor(StaticConst.COLOR_UP_SHARP), ResManager
                    .getColor(StaticConst.COLOR_DOWN_SHARP), ResManager.getColor("TextColor"));
            perChangeLabel.setFgColor(ResManager.getColor(StaticConst.COLOR_UP_SHARP), ResManager
                    .getColor(StaticConst.COLOR_DOWN_SHARP), ResManager.getColor("TextColor"));
        }
    }
}
