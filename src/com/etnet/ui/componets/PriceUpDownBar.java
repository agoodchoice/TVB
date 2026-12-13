package com.etnet.ui.componets;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import com.etnet.storage.struct.fieldstruct.PriceUDStruct;

public class PriceUpDownBar extends IQBar {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private Integer upNum;
    private Integer unchangeNum;
    private Integer downNum;
    private int total;

    private double upRatio;
    private double unchangeRatio;
    private double downRatio;
    private List<Double> ratioList = new ArrayList<Double>();
    private List<Color> colorList = new ArrayList<Color>();
    private List<String> textList = new ArrayList<String>();
    private List<Color> textColorList = new ArrayList<Color>();

    public PriceUpDownBar() {
        super(false);
    }

    public void refresh(String fieldID, Object value) {
        if (value != null) {
            this.setStruct((PriceUDStruct) value);
            this.repaint();
        }
    }

    public void setStruct(PriceUDStruct struct) {
        if (struct != null) {
            upNum = struct.getUp().intValue();
            unchangeNum = struct.getNo().intValue();
            downNum = struct.getDown().intValue();
        } else {
            upNum = 0;
            unchangeNum = 0;
            downNum = 0;
        }
        this.calculate();
        this.setTexts(upNum.toString(), unchangeNum.toString(), downNum.toString());
        this.setRatios(upRatio, unchangeRatio, downRatio);
        super.setDataList(ratioList, textList);
    }

    private void calculate() {
        if (upNum != null && unchangeNum != null && downNum != null) {
            total = upNum + unchangeNum + downNum;
            if (total != 0) {
                upRatio = (double) upNum / total;
                unchangeRatio = (double) unchangeNum / total;
                downRatio = (double) downNum / total;
            } else {
                upRatio = 0D;
                unchangeRatio = 0D;
                downRatio = 0D;
            }
        }
    }

    public void setRatios(Double upRatio, Double unchangeRatio, Double downRatio) {
        ratioList.clear();
        ratioList.add(upRatio);
        ratioList.add(unchangeRatio);
        ratioList.add(downRatio);
    }

    public void setColors(Color upBgColor, Color unchangeBgColor, Color downBgColor, Color textFgColor) {
        colorList.clear();
        colorList.add(upBgColor);
        colorList.add(unchangeBgColor);
        colorList.add(downBgColor);
        super.setDataColorList(colorList);
        textColorList.clear();
        textColorList.add(textFgColor);
        super.setTextColorList(textColorList);
        this.repaint();
    }

    public void setTexts(String upText, String unchangeText, String downText) {
        textList.clear();
        textList.add(upText);
        textList.add(unchangeText);
        textList.add(downText);
    }
}