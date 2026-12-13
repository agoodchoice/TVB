package com.etnet.ui.componets;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import com.etnet.storage.struct.fieldstruct.BuySellBarStruct;

public class BuySellForceBar extends IQBar {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private List<Double> ratioList = new ArrayList<Double>();
    private List<Color> colorList = new ArrayList<Color>();
    private List<String> textList = new ArrayList<String>();
    private List<Color> textColorList = new ArrayList<Color>();

    public BuySellForceBar() {
        super(true);
        super.setFillStyle(IQBar.THREE_D);
    }

    public void refresh(String fieldID, Object value) {
        if (value != null) {
            this.setStruct((BuySellBarStruct) value);
            this.repaint();
        }
    }

    public void setStruct(BuySellBarStruct struct) {
        Double bidPercent = 0D;
        Double askPercent = 0D;
        Double askAMPercent = 0D;
        Double askPMPercent = 0D;
        Double bidPMpercent = 0D;
        Double bidAMPercent = 0D;
        String askPercentText = "";
        String bidPercentText = "";
        if (struct != null) {
            askPercent = struct.getAskPer();
            bidPercent = struct.getBidPer();

            askAMPercent = struct.getAskAMPer();
            askPMPercent = struct.getAskPMPer();
            bidPMpercent = struct.getBidPMPer();
            bidAMPercent = struct.getBidAMPer();

            askAMPercent = askAMPercent * askPercent;
            askPMPercent = askPMPercent * askPercent;
            bidPMpercent = bidPMpercent * bidPercent;
            bidAMPercent = bidAMPercent * bidPercent;

            askPercentText = (int) (float) (askPercent * 100) + "%";
            bidPercentText = (int) (float) (bidPercent * 100) + "%";

        }
        setTexts(askPercentText, bidPercentText);
        setRatios(askAMPercent, askPMPercent, bidPMpercent, bidAMPercent);
        super.setDataList(ratioList, textList);
    }

    public void setRatios(Double askAMRatio, Double askPMRatio, Double bidPMRatio, Double bidAMRatio) {
        ratioList.clear();
        ratioList.add(askAMRatio);
        ratioList.add(askPMRatio);
        ratioList.add(bidPMRatio);
        ratioList.add(bidAMRatio);
    }

    public void setColors(Color askAMBgColor, Color askPMBgColor, Color bidPMBgColor, Color bidAMBgColor,
            Color textFgColor) {
        colorList.clear();
        colorList.add(askAMBgColor);
        colorList.add(askPMBgColor);
        colorList.add(bidPMBgColor);
        colorList.add(bidAMBgColor);
        super.setDataColorList(this.colorList);
        textColorList.clear();
        textColorList.add(textFgColor);
        super.setTextColorList(textColorList);
    }

    public void setTexts(String sellPercentText, String buyPercentText) {
        textList.clear();
        textList.add(sellPercentText);
        textList.add(buyPercentText);
    }
}