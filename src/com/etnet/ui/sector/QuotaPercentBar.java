package com.etnet.ui.sector;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import com.etnet.ui.componets.IQBar;

public class QuotaPercentBar extends IQBar {

    private List<Color> colorList = new ArrayList<Color>();
    private List<Color> textColorList = new ArrayList<Color>();
    private List<Double> percentDataList = new ArrayList<Double>();
    private List<String> percentTextList = new ArrayList<String>();

    public QuotaPercentBar(boolean isBidAskBar) {
        super(isBidAskBar);
        // TODO Auto-generated constructor stub
    }

    public void refresh(String fieldID, Object value) {
        // TODO Auto-generated method stub

    }

    public void setColors(Color balanceBgColor, Color otherBgColor, Color textFgColor) {
        colorList.clear();
        colorList.add(balanceBgColor);
        colorList.add(otherBgColor);
        super.setDataColorList(colorList);
        textColorList.clear();
        textColorList.add(textFgColor);
        super.setTextColorList(textColorList);
    }

    public void setPercentBarValue(Double percent) {
        percentDataList.clear();
        percentTextList.clear();
        percentDataList.add(percent);
        percentDataList.add((1 - percent) < 0 ? 0 : (1 - percent));
        // When Northern/Southern percent is (0,1], we should show 1% completely, add by Kiki
        if (percent < 0.01d && percent > 0.0d) {
            percent = 0.01d;
        } else if (percent < 1.00d && percent > 0.99d) {
            percent = 0.99d;
        }
        String percentText = Math.round((float) (percent * 100)) + "%";
        percentTextList.add(percentText);
        percentTextList.add("");
        super.setDataList(percentDataList, percentTextList);
    }
}
