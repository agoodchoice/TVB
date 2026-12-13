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

public class ChangeLabel4Index extends ChartLabel {
    Font baseNumberFont = new Font("Arial", Font.BOLD, 13);
    Font font;

    String changeStr;
    String perChangeStr;
    private boolean isAppliedNewColorStyle = false;

    public void setAppliedNewColorStyle(boolean isAppliedNewColorStyle) {
        this.isAppliedNewColorStyle = isAppliedNewColorStyle;
    }

    IQLabel changeLabel = new IQLabel();
    IQLabel perChangeLabel = new IQLabel();

    public ChangeLabel4Index() {
        double[][] size = { { 0.49, 0.002, 0.508 }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(changeLabel, "0,0");
        this.add(perChangeLabel, "2,0");
        changeLabel.setHorizontalAlignment(SwingConstants.LEFT);
        perChangeLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        setColor();
    }

    public void setRatio(double ratio) {
        super.setRatio(ratio);
        int fontSize = (int) Math.rint(baseNumberFont.getSize() * this.getRatio());
        font = new Font(baseNumberFont.getName(), baseNumberFont.getStyle(), fontSize);
        this.setFont(font);
    }

    public void clear() {
        this.setChangeStr(null);
        this.setPerChangeStr(null);
    }

    public void setChangeStr(String changeStr) {
        if (changeStr != null) {
            changeStr = changeStr.replace(",", "");
        }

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

    }

    public void setPerChangeStr(String perChangeStr) {
        this.perChangeStr = perChangeStr;
        if (perChangeStr != null) {
            try {
                String tempString = perChangeStr;
                tempString = tempString.replace("+", "");
                tempString = tempString.replace("-", "");
                tempString = tempString.replace("%", "");
                Double tempNum = Double.parseDouble(tempString);
                if (tempNum >= 10) {
                    perChangeLabel.setText("(" + perChangeStr);
                } else {
                    perChangeLabel.setText("(" + perChangeStr + ")");
                }
            } catch (NumberFormatException e) {
                perChangeLabel.setText(" (" + perChangeStr + ")");
            }
        } else {
            perChangeLabel.setText(perChangeStr);
        }
        return;
    }

    public Font getBaseFont() {
        return baseNumberFont;
    }

    public void setBaseFont(Font baseNumberFont) {
        this.baseNumberFont = baseNumberFont;
    }

    private Color whiteColor;

    public void setColor() {
        whiteColor = ResManager.getColor("IndexBarScreen.TextColor");
        // redColor = ResManager.getColor("Price_Up_Value");
        // greenColor = ResManager.getColor("Price_Down_Value");

        perChangeLabel.setForeground(whiteColor);
        changeLabel.setForeground(whiteColor);
        if (this.isAppliedNewColorStyle) {
            changeLabel.setFgColor(ResManager.getColor(StaticConst.COLOR_UP_SHARP), ResManager
                    .getColor(StaticConst.COLOR_DOWN_SHARP), ResManager.getColor("TextColor"));
            perChangeLabel.setFgColor(ResManager.getColor(StaticConst.COLOR_UP_SHARP), ResManager
                    .getColor(StaticConst.COLOR_DOWN_SHARP), ResManager.getColor("TextColor"));
        }
    }
}
