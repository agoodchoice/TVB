package com.etnet.ui.componets;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import com.etnet.storage.struct.fieldstruct.BidAskBarStruct;

public class BidAskForceBar extends IQBar {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private List<Double> ratioList = new ArrayList<Double>();
    private List<Color> colorList = new ArrayList<Color>();
    private List<String> textList = new ArrayList<String>();
    private List<Color> textColorList = new ArrayList<Color>();

    public BidAskForceBar() {
        super(true);
        super.setFillStyle(IQBar.THREE_D);
    }

    public void refresh(String fieldID, Object value) {
        if (value != null) {
            this.setStruct((BidAskBarStruct) value);
            this.repaint();
        }
    }

    public void setStruct(BidAskBarStruct struct) {
        Double bidPercent = 0D;
        Double askPercent = 0D;
        String bidPercentText = "";
        String askPercentText = "";
        if (struct != null) {
            bidPercent = struct.getBidPer();
            askPercent = struct.getAskPer();
            bidPercentText = (int) (float) (bidPercent * 100) + "%";
            askPercentText = (int) (float) (askPercent * 100) + "%";
        }
        setTexts(bidPercentText, askPercentText);
        setRatios(bidPercent, askPercent);
        super.setDataList(ratioList, textList);
    }

    public void setRatios(Double bidRatio, Double askRatio) {
        ratioList.clear();
        ratioList.add(bidRatio);
        ratioList.add(askRatio);
    }

    public void setColors(Color bidBgColor, Color askBgColor, Color textFgColor) {
        colorList.clear();
        colorList.add(bidBgColor);
        colorList.add(askBgColor);
        super.setDataColorList(colorList);
        textColorList.clear();
        textColorList.add(textFgColor);
        super.setTextColorList(textColorList);
    }

    public void setTexts(String bidPercentText, String askPercentText) {
        textList.clear();
        textList.add(bidPercentText);
        textList.add(askPercentText);
    }
}
