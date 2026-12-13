package com.etnet.ui.componets;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import com.etnet.storage.struct.fieldstruct.TurnoverCBBCStruct;
import com.etnet.storage.struct.fieldstruct.TurnoverWarrStruct;

public class WarCBBCTurnoverBar extends IQBar {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private boolean isEmpty = true;
    private List<Double> ratioList = new ArrayList<Double>();
    private List<Color> colorList = new ArrayList<Color>();
    private List<String> textList = new ArrayList<String>();
    private List<Color> textColorList = new ArrayList<Color>();

    public WarCBBCTurnoverBar() {
        super(true);
        this.setFillStyle(IQBar.THREE_D);
    }

    public void refresh(String fieldID, Object value) {
        if (value != null) {
            this.setStruct(value);
            this.repaint();
        }
    }

    public void clearData() {
        this.setStruct(null);
        this.repaint();
    }

    public void setStruct(Object obj) {
        Double callPercent = 0D;
        Double putPercent = 0D;
        String callPercentText = "";
        String putPercentText = "";
        if (obj != null) {
            if (obj instanceof TurnoverWarrStruct) {
                TurnoverWarrStruct struct = (TurnoverWarrStruct) obj;
                callPercent = struct.getCallPercent();
                putPercent = struct.getPutPercent();
            } else if (obj instanceof TurnoverCBBCStruct) {
                TurnoverCBBCStruct struct = (TurnoverCBBCStruct) obj;
                callPercent = struct.getBullPercent();
                putPercent = struct.getBearPercent();
            }
            callPercentText = (int) (float) (callPercent * 100) + "%";
            putPercentText = (int) (float) (putPercent * 100) + "%";

            if ((callPercent + putPercent) > 0) {
                isEmpty = false;
            }
        } else {
            isEmpty = true;
        }
        this.setTexts(callPercentText, putPercentText);
        this.setRatios(callPercent, putPercent);
        super.setDataList(ratioList, textList);
    }

    public boolean isEmpty() {
        return isEmpty;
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
