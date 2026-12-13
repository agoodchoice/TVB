package com.etnet.ui.chart;

import java.awt.Color;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChartColorConfig implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private Color appHeaderBGColor;
    private Color appBodyBGColor;
    private Color appToolbarBGColor;
    private Color appNormalTextColor;
    private Color chartInfoValueTextColor;
    private Color tabbedBtnBG;
    private Color tabbedBtnTextColor;
    private Color tabbedBtnSelectTextColor;
    private Color chartBGColor;
    private Color gridlineLevel1Color;
    private Color gridlineLevel2Color;
    private Color gridlineLevel2TextColor;
    private Color valueCursorColor;
    private Color drawerArrowLineColor;
    private Color drawerLineColor;
    private Color drawerParallelLineColor;
    private Color drawerLevelLineColor;
    private Color drawerTextColor;
    private Color drawerTextBgColor;

    private Color shapeCandleUpperColor;
    private Color shapeCandleLowerColor;
    private Color shapeHighLowColor;
    private Color shapeLineColor;
    private Color shapeAreaColor;
    
    private Color tiSMA1Color;
    private Color tiSMA2Color;
    private Color tiSMA3Color;
    private Color tiSMA4Color;
    private Color tiSMA5Color;
    private Color tiBBUpperColor;
    private Color tiBBMiddleColor;
    private Color tiBBLowerColor;
    private Color tiENVUpperColor;
    private Color tiENVMiddleColor;
    private Color tiENVLowerColor;
    private Color tiDMIDiPColor;
    private Color tiDMIDiNColor;
    private Color tiDMIAdxColor;
    private Color tiDMIAdxrColor;
    private Color tiDMIDmiColor;
    private Color tiMACD1Color;
    private Color tiMACD2Color;
    private Color tiMACDDiffColor;
    private Color tiMACDAboveDiffColor;
    private Color tiMACDBelowDiffColor;
    private Color tiMACDMacdColor;
    private Color tiRSIRsiColor;
    private Color tiRSIRsiColor2;// added
    private Color tiRSISma5Color;
    private Color tiRSISma5Color2;// added
    private Color tiWILLIAMRColor;
    private Color tiWILLIAMSma5Color;

    private Color tiSTCSkColor;
    private Color tiSTCSdColor;

    private Color tiSTCSkColor2;
    private Color tiSTCSdColor2;

    private Color tiSTCstcColor;
    private Color tiVOLUpColor;
    private Color tiVOLDownColor;
    private Color tiVOLVolColor;
    private Color tiVOLInMainColor;
    private Color tiVOLAvg5Color;
    private Color tiSARSarColor;
    private Color tiOBVObvColor;
    private Color tiMOMMomColor;
    private Color tiROCRocColor;

    private Color lineMainColor;
    private Color lineOneColor;
    private Color lineTwoColor;
    private Color lineThreeColor;
    private Color lineFourColor;
    private Color lineFiveColor;
    private Color plotGradientFromColor;
    private Color plotGradientToColor;
    
    private Color legendBgColor;

    
    public Color getPlotGradientFromColor() {
        return plotGradientFromColor;
    }

    public void setPlotGradientFromColor(Color plotGradientFromColor) {
        this.plotGradientFromColor = plotGradientFromColor;
    }

    public Color getPlotGradientToColor() {
        return plotGradientToColor;
    }

    public void setPlotGradientToColor(Color plotGradientToColor) {
        this.plotGradientToColor = plotGradientToColor;
    }

    public Color getAppHeaderBGColor() {
        return appHeaderBGColor;
    }

    public void setAppHeaderBGColor(Color appHeaderBGColor) {
        this.appHeaderBGColor = appHeaderBGColor;
    }

    public Color getAppBodyBGColor() {
        return appBodyBGColor;
    }

    public void setAppBodyBGColor(Color appBodyBGColor) {
        this.appBodyBGColor = appBodyBGColor;
    }

    public Color getAppToolbarBGColor() {
        return appToolbarBGColor;
    }

    public void setAppToolbarBGColor(Color appToolbarBGColor) {
        this.appToolbarBGColor = appToolbarBGColor;
    }

    public Color getAppNormalTextColor() {
        return appNormalTextColor;
    }

    public void setAppNormalTextColor(Color appNormalTextColor) {
        this.appNormalTextColor = appNormalTextColor;
    }

    public Color getChartInfoValueTextColor() {
        return chartInfoValueTextColor;
    }

    public void setChartInfoValueTextColor(Color chartInfoValueTextColor) {
        this.chartInfoValueTextColor = chartInfoValueTextColor;
    }

    public Color getTabbedBtnBG() {
        return tabbedBtnBG;
    }

    public void setTabbedBtnBG(Color tabbedBtnBG) {
        this.tabbedBtnBG = tabbedBtnBG;
    }

    public Color getTabbedBtnTextColor() {
        return tabbedBtnTextColor;
    }

    public void setTabbedBtnTextColor(Color tabbedBtnTextColor) {
        this.tabbedBtnTextColor = tabbedBtnTextColor;
    }

    public Color getTabbedBtnSelectTextColor() {
        return tabbedBtnSelectTextColor;
    }

    public void setTabbedBtnSelectTextColor(Color tabbedBtnSelectTextColor) {
        this.tabbedBtnSelectTextColor = tabbedBtnSelectTextColor;
    }

    public Color getChartBGColor() {
        return chartBGColor;
    }

    public void setChartBGColor(Color chartBGColor) {
        this.chartBGColor = chartBGColor;
    }

    public Color getGridlineLevel1Color() {
        return gridlineLevel1Color;
    }

    public void setGridlineLevel1Color(Color gridlineLevel1Color) {
        this.gridlineLevel1Color = gridlineLevel1Color;
    }

    public Color getGridlineLevel2Color() {
        return gridlineLevel2Color;
    }

    public void setGridlineLevel2Color(Color gridlineLevel2Color) {
        this.gridlineLevel2Color = gridlineLevel2Color;
    }

    public Color getGridlineLevel2TextColor() {
        return gridlineLevel2TextColor;
    }

    public void setGridlineLevel2TextColor(Color gridlineLevel2TextColor) {
        this.gridlineLevel2TextColor = gridlineLevel2TextColor;
    }

    public Color getValueCursorColor() {
        return valueCursorColor;
    }

    public void setValueCursorColor(Color valueCursorColor) {
        this.valueCursorColor = valueCursorColor;
    }

    public List<Color> getCompareLineColorList() {
        List<Color> colorList = new ArrayList<Color>();
        colorList.add(this.getLineMainColor());
        colorList.add(this.getLineOneColor());
        colorList.add(this.getLineTwoColor());
        colorList.add(this.getLineThreeColor());
        colorList.add(this.getLineFourColor());
        colorList.add(this.getLineFiveColor());
        return colorList;
    }

    public Color getDrawerArrowLineColor() {
        return drawerArrowLineColor;
    }

    public void setDrawerArrowLineColor(Color drawerArrowLineColor) {
        this.drawerArrowLineColor = drawerArrowLineColor;
    }

    public Color getDrawerLineColor() {
        return drawerLineColor;
    }

    public void setDrawerLineColor(Color drawerLineColor) {
        this.drawerLineColor = drawerLineColor;
    }

    public Color getDrawerParallelLineColor() {
        return drawerParallelLineColor;
    }

    public void setDrawerParallelLineColor(Color drawerParallelLineColor) {
        this.drawerParallelLineColor = drawerParallelLineColor;
    }

    public Color getDrawerLevelLineColor() {
        return drawerLevelLineColor;
    }

    public void setDrawerLevelLineColor(Color drawerLevelLineColor) {
        this.drawerLevelLineColor = drawerLevelLineColor;
    }

    public Color getDrawerTextColor() {
        return drawerTextColor;
    }

    public void setDrawerTextColor(Color drawerTextColor) {
        this.drawerTextColor = drawerTextColor;
    }

    public Color getDrawerTextBgColor() {
        return drawerTextBgColor;
    }

    public void setDrawerTextBgColor(Color drawerTextBgColor) {
        this.drawerTextBgColor = drawerTextBgColor;
    }

    public Color getShapeCandleUpperColor() {
        return shapeCandleUpperColor;
    }

    public void setShapeCandleUpperColor(Color shapeCandleUpperColor) {
        this.shapeCandleUpperColor = shapeCandleUpperColor;
    }

    public Color getShapeCandleLowerColor() {
        return shapeCandleLowerColor;
    }

    public void setShapeCandleLowerColor(Color shapeCandleLowerColor) {
        this.shapeCandleLowerColor = shapeCandleLowerColor;
    }

    public Color getShapeHighLowColor() {
        return shapeHighLowColor;
    }

    public void setShapeHighLowColor(Color shapeHighLowColor) {
        this.shapeHighLowColor = shapeHighLowColor;
    }

    public Color getShapeLineColor() {
        return shapeLineColor;
    }

    public void setShapeLineColor(Color shapeLineColor) {
        this.shapeLineColor = shapeLineColor;
    }

    public Color getShapeAreaColor() {
        return shapeAreaColor;
    }

    public void setShapeAreaColor(Color shapeAreaColor) {
        this.shapeAreaColor = shapeAreaColor;
    }

    public Color getTiSMA1Color() {
        return tiSMA1Color;
    }

    public void setTiSMA1Color(Color sma1Color) {
        this.tiSMA1Color = sma1Color;
    }

    public Color getTiSMA2Color() {
        return tiSMA2Color;
    }

    public void setTiSMA2Color(Color sma2Color) {
        this.tiSMA2Color = sma2Color;
    }

    public Color getTiSMA3Color() {
        return tiSMA3Color;
    }

    public void setTiSMA3Color(Color sma3Color) {
        this.tiSMA3Color = sma3Color;
    }

    public Color getTiSMA4Color() {
        return tiSMA4Color;
    }

    public void setTiSMA4Color(Color sma4Color) {
        this.tiSMA4Color = sma4Color;
    }

    public Color getTiSMA5Color() {
        return tiSMA5Color;
    }

    public void setTiSMA5Color(Color sma5Color) {
        this.tiSMA5Color = sma5Color;
    }

    public Color getTiBBUpperColor() {
        return tiBBUpperColor;
    }

    public void setTiBBUpperColor(Color tiBBUpperColor) {
        this.tiBBUpperColor = tiBBUpperColor;
    }

    public Color getTiBBMiddleColor() {
        return tiBBMiddleColor;
    }

    public void setTiBBMiddleColor(Color tiBBMiddleColor) {
        this.tiBBMiddleColor = tiBBMiddleColor;
    }

    public Color getTiBBLowerColor() {
        return tiBBLowerColor;
    }

    public void setTiBBLowerColor(Color tiBBLowerColor) {
        this.tiBBLowerColor = tiBBLowerColor;
    }

    public Color getTiENVUpperColor() {
        return tiENVUpperColor;
    }

    public void setTiENVUpperColor(Color tiENVUpperColor) {
        this.tiENVUpperColor = tiENVUpperColor;
    }

    public Color getTiENVMiddleColor() {
        return tiENVMiddleColor;
    }

    public void setTiENVMiddleColor(Color tiENVMiddleColor) {
        this.tiENVMiddleColor = tiENVMiddleColor;
    }

    public Color getTiENVLowerColor() {
        return tiENVLowerColor;
    }

    public void setTiENVLowerColor(Color tiENVLowerColor) {
        this.tiENVLowerColor = tiENVLowerColor;
    }

    public Color getTiDMIDiPColor() {
        return tiDMIDiPColor;
    }

    public void setTiDMIDiPColor(Color tiDMIDiPColor) {
        this.tiDMIDiPColor = tiDMIDiPColor;
    }

    public Color getTiDMIDiNColor() {
        return tiDMIDiNColor;
    }

    public void setTiDMIDiNColor(Color tiDMIDiNColor) {
        this.tiDMIDiNColor = tiDMIDiNColor;
    }

    public Color getTiDMIAdxColor() {
        return tiDMIAdxColor;
    }

    public void setTiDMIAdxColor(Color tiDMIAdxColor) {
        this.tiDMIAdxColor = tiDMIAdxColor;
    }

    public Color getTiDMIAdxrColor() {
        return tiDMIAdxrColor;
    }

    public void setTiDMIAdxrColor(Color tiDMIAdxrColor) {
        this.tiDMIAdxrColor = tiDMIAdxrColor;
    }

    public Color getTiDMIDmiColor() {
        return tiDMIDmiColor;
    }

    public void setTiDMIDmiColor(Color tiDMIDmiColor) {
        this.tiDMIDmiColor = tiDMIDmiColor;
    }

    public Color getTiMACD1Color() {
        return tiMACD1Color;
    }

    public void setTiMACD1Color(Color tiMACD1Color) {
        this.tiMACD1Color = tiMACD1Color;
    }

    public Color getTiMACD2Color() {
        return tiMACD2Color;
    }

    public void setTiMACD2Color(Color tiMACD2Color) {
        this.tiMACD2Color = tiMACD2Color;
    }

    public Color getTiMACDDiffColor() {
        return tiMACDDiffColor;
    }

    public void setTiMACDDiffColor(Color tiMACDDiffColor) {
        this.tiMACDDiffColor = tiMACDDiffColor;
    }

    public Color getTiMACDAboveDiffColor() {
        return tiMACDAboveDiffColor;
    }

    public void setTiMACDAboveDiffColor(Color tiMACDAboveDiffColor) {
        this.tiMACDAboveDiffColor = tiMACDAboveDiffColor;
    }

    public Color getTiMACDBelowDiffColor() {
        return tiMACDBelowDiffColor;
    }

    public void setTiMACDBelowDiffColor(Color tiMACDBelowDiffColor) {
        this.tiMACDBelowDiffColor = tiMACDBelowDiffColor;
    }

    public Color getTiMACDMacdColor() {
        return tiMACDMacdColor;
    }

    public void setTiMACDMacdColor(Color tiMACDMacdColor) {
        this.tiMACDMacdColor = tiMACDMacdColor;
    }

    public Color getTiRSIRsiColor() {
        return tiRSIRsiColor;
    }

    public void setTiRSIRsiColor(Color tiRSIRsiColor) {
        this.tiRSIRsiColor = tiRSIRsiColor;
    }

    public Color getTiRSISma5Color() {
        return tiRSISma5Color;
    }

    public void setTiRSISma5Color(Color tiRSISma5Color) {
        this.tiRSISma5Color = tiRSISma5Color;
    }

    public Color getTiWILLIAMRColor() {
        return tiWILLIAMRColor;
    }

    public void setTiWILLIAMRColor(Color tiWILLIAMRColor) {
        this.tiWILLIAMRColor = tiWILLIAMRColor;
    }

    public Color getTiWILLIAMSma5Color() {
        return tiWILLIAMSma5Color;
    }

    public void setTiWILLIAMSma5Color(Color tiWILLIAMSma5Color) {
        this.tiWILLIAMSma5Color = tiWILLIAMSma5Color;
    }

    public Color getTiSTCSkColor() {
        return tiSTCSkColor;
    }

    public void setTiSTCSkColor(Color tiSTCSkColor) {
        this.tiSTCSkColor = tiSTCSkColor;
    }

    public Color getTiSTCSdColor() {
        return tiSTCSdColor;
    }

    public void setTiSTCSdColor(Color tiSTCSdColor) {
        this.tiSTCSdColor = tiSTCSdColor;
    }

    public Color getTiSTCstcColor() {
        return tiSTCstcColor;
    }

    public void setTiSTCStcColor(Color tiSTCstcColor) {
        this.tiSTCstcColor = tiSTCstcColor;
    }

    public Color getTiSTCSkColor2() {
        return tiSTCSkColor2;
    }

    public void setTiSTCSkColor2(Color tiSTCSkColor2) {
        this.tiSTCSkColor2 = tiSTCSkColor2;
    }

    public Color getTiSTCSdColor2() {
        return tiSTCSdColor2;
    }

    public void setTiSTCSdColor2(Color tiSTCSdColor2) {
        this.tiSTCSdColor2 = tiSTCSdColor2;
    }

    public Color getTiVOLUpColor() {
        return tiVOLUpColor;
    }

    public void setTiVOLUpColor(Color tiVOLUpColor) {
        this.tiVOLUpColor = tiVOLUpColor;
    }

    public Color getTiVOLDownColor() {
        return tiVOLDownColor;
    }

    public void setTiVOLDownColor(Color tiVOLDownColor) {
        this.tiVOLDownColor = tiVOLDownColor;
    }

    public Color getTiVOLVolColor() {
        return tiVOLVolColor;
    }

    public void setTiVOLVolColor(Color tiVOLVolColor) {
        this.tiVOLVolColor = tiVOLVolColor;
    }

    public Color getTiVOLInMainColor() {
        return tiVOLInMainColor;
    }

    public void setTiVOLInMainColor(Color tiVOLInMainColor) {
        this.tiVOLInMainColor = tiVOLInMainColor;
    }

    public Color getTiVOLAvg5Color() {
        return tiVOLAvg5Color;
    }

    public void setTiVOLAvg5Color(Color tiVOLAvg5Color) {
        this.tiVOLAvg5Color = tiVOLAvg5Color;
    }

    public Color getTiSARSarColor() {
        return tiSARSarColor;
    }

    public void setTiSARSarColor(Color tiSARSarColor) {
        this.tiSARSarColor = tiSARSarColor;
    }

    public Color getTiOBVObvColor() {
        return tiOBVObvColor;
    }

    public void setTiOBVObvColor(Color tiOBVObvColor) {
        this.tiOBVObvColor = tiOBVObvColor;
    }

    public Color getTiMOMMomColor() {
        return tiMOMMomColor;
    }

    public void setTiMOMMomColor(Color tiMOMMomColor) {
        this.tiMOMMomColor = tiMOMMomColor;
    }

    public Color getTiROCRocColor() {
        return tiROCRocColor;
    }

    public void setTiROCRocColor(Color tiROCRocColor) {
        this.tiROCRocColor = tiROCRocColor;
    }

    public Color getTiRSIRsiColor2() {
        return tiRSIRsiColor2;
    }

    public void setTiRSIRsiColor2(Color tiRSIRsiColor2) {
        this.tiRSIRsiColor2 = tiRSIRsiColor2;
    }

    public Color getTiRSISma5Color2() {
        return tiRSISma5Color2;
    }

    public void setTiRSISma5Color2(Color tiRSISma5Color2) {
        this.tiRSISma5Color2 = tiRSISma5Color2;
    }

    public Map<String, Map<String, Color>> toTISeriesColorMap() {
        Map<String, Map<String, Color>> tiLineColorMap = new HashMap<String, Map<String, Color>>();
        Map<String, Color> lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("BB", lineColorMap);
        lineColorMap.put("UPPER", this.getTiBBUpperColor());
        lineColorMap.put("MIDDLE", this.getTiBBMiddleColor());
        lineColorMap.put("LOWER", this.getTiBBLowerColor());
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("SMA", lineColorMap);
        lineColorMap.put("SMA1", this.getTiSMA1Color());
        lineColorMap.put("SMA2", this.getTiSMA2Color());
        lineColorMap.put("SMA3", this.getTiSMA3Color());
        lineColorMap.put("SMA4", this.getTiSMA4Color());
        lineColorMap.put("SMA5", this.getTiSMA5Color());
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("DMI", lineColorMap);
        lineColorMap.put("DMI", this.getTiDMIDmiColor());
        lineColorMap.put("ADX", this.getTiDMIAdxColor());
        lineColorMap.put("ADXR", this.getTiDMIAdxrColor());
        lineColorMap.put("+DI", this.getTiDMIDiPColor());
        lineColorMap.put("-DI", this.getTiDMIDiNColor());
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("MACD", lineColorMap);
        lineColorMap.put("MACD1", this.getTiMACD1Color());
        lineColorMap.put("MACD2", this.getTiMACD2Color());
        lineColorMap.put("MABOVE", this.getTiMACDAboveDiffColor());
        lineColorMap.put("MBELOW", this.getTiMACDBelowDiffColor());
        lineColorMap.put("DIFF", this.getTiMACDDiffColor());
        lineColorMap.put("ZERO", this.getTiMACDDiffColor());
        lineColorMap.put("MACD", this.getTiMACDMacdColor());
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("OBV", lineColorMap);
        lineColorMap.put("OBV", this.getTiOBVObvColor());
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("RSI", lineColorMap);
        lineColorMap.put("RSI", this.getTiRSIRsiColor());
        lineColorMap.put("RSI2", this.getTiRSIRsiColor2());
        lineColorMap.put("RSMA", this.getTiRSISma5Color());
        lineColorMap.put("RSMA2", this.getTiRSISma5Color2());
        lineColorMap = new HashMap<String, Color>();

        tiLineColorMap.put("STC", lineColorMap);
        lineColorMap.put("STC", this.getTiSTCstcColor());
        lineColorMap.put("%K", this.getTiSTCSkColor());
        lineColorMap.put("%D", this.getTiSTCSdColor());

        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("STC2", lineColorMap);
        lineColorMap.put("%SK", this.getTiSTCSkColor2());
        lineColorMap.put("%SD", this.getTiSTCSdColor2());
        // lineColorMap.put("%K", this.getTiSTCSkColor2());
        // lineColorMap.put("%D", this.getTiSTCSdColor2());

        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("VOL", lineColorMap);
        lineColorMap.put("VOL", this.getTiVOLVolColor());
        lineColorMap.put("VAVG", this.getTiVOLAvg5Color());
        lineColorMap.put("VUP", this.getTiVOLUpColor());
        lineColorMap.put("VDOWN", this.getTiVOLDownColor());
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("BW", lineColorMap);
        lineColorMap.put("BW", this.getTiBWBwColor());
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("PB", lineColorMap);
        lineColorMap.put("%B", this.getTiPBPbColor());
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("ENV", lineColorMap);
        lineColorMap.put("UPPER BB", this.getTiENVUpperColor());
        lineColorMap.put("LOWER BB", this.getTiENVLowerColor());
        lineColorMap.put("MIDDLE BB", this.getTiENVMiddleColor());
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("MOM", lineColorMap);
        lineColorMap.put("MOM", this.getTiMOMMomColor());
        lineColorMap.put("MAVG", this.getTiMOMAvgColor());
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("ROC", lineColorMap);
        lineColorMap.put("ROC", this.getTiROCRocColor());
        lineColorMap.put("RAVG", getTiROCAvgColor());
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("WILL", lineColorMap);
        lineColorMap.put("WILL", this.getTiWILLIAMRColor());
        lineColorMap.put("WSMA", this.getTiWILLIAMSma5Color());
        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("SAR", lineColorMap);
        lineColorMap.put("SAR", this.getTiSARSarColor());
        return tiLineColorMap;
    }

    private Color tiBWBwColor;
    private Color tiPBPbColor;
    private Color tiMOMAvgColor;
    private Color tiROCAvgColor;

    public Color getTiBWBwColor() {
        return tiBWBwColor;
    }

    public void setTiBWBwColor(Color tiBWBwColor) {
        this.tiBWBwColor = tiBWBwColor;
    }

    public Color getTiPBPbColor() {
        return tiPBPbColor;
    }

    public void setTiPBPbColor(Color tiPBPbColor) {
        this.tiPBPbColor = tiPBPbColor;
    }

    public Color getTiMOMAvgColor() {
        return tiMOMAvgColor;
    }

    public void setTiMOMAvgColor(Color tiMOMAvgColor) {
        this.tiMOMAvgColor = tiMOMAvgColor;
    }

    public Color getTiROCAvgColor() {
        return tiROCAvgColor;
    }

    public void setTiROCAvgColor(Color tiROCAvgColor) {
        this.tiROCAvgColor = tiROCAvgColor;
    }

    public void setTiSTCstcColor(Color tiSTCstcColor) {
        this.tiSTCstcColor = tiSTCstcColor;
    }

    public Color getLineMainColor() {
        return lineMainColor;
    }

    public void setLineMainColor(Color lineMainColor) {
        this.lineMainColor = lineMainColor;
    }

    public Color getLineOneColor() {
        return lineOneColor;
    }

    public void setLineOneColor(Color lineOneColor) {
        this.lineOneColor = lineOneColor;
    }

    public Color getLineTwoColor() {
        return lineTwoColor;
    }

    public void setLineTwoColor(Color lineTwoColor) {
        this.lineTwoColor = lineTwoColor;
    }

    public Color getLineThreeColor() {
        return lineThreeColor;
    }

    public void setLineThreeColor(Color lineThreeColor) {
        this.lineThreeColor = lineThreeColor;
    }

    public Color getLineFourColor() {
        return lineFourColor;
    }

    public void setLineFourColor(Color lineFourColor) {
        this.lineFourColor = lineFourColor;
    }

    public Color getLineFiveColor() {
        return lineFiveColor;
    }

    public void setLineFiveColor(Color lineFiveColor) {
        this.lineFiveColor = lineFiveColor;
    }

    public void setValue(ChartColorConfig value) {
        this.appHeaderBGColor = value.appHeaderBGColor;
        this.appBodyBGColor = value.appBodyBGColor;
        this.appToolbarBGColor = value.appToolbarBGColor;
        this.appNormalTextColor = value.appNormalTextColor;
        this.chartInfoValueTextColor = value.chartInfoValueTextColor;
        this.tabbedBtnBG = value.tabbedBtnBG;
        this.tabbedBtnTextColor = value.tabbedBtnTextColor;
        this.tabbedBtnSelectTextColor = value.tabbedBtnSelectTextColor;
        this.chartBGColor = value.chartBGColor;
        this.gridlineLevel1Color = value.gridlineLevel1Color;
        this.gridlineLevel2Color = value.gridlineLevel2Color;
        this.gridlineLevel2TextColor = value.gridlineLevel2TextColor;
        this.valueCursorColor = value.valueCursorColor;
        this.drawerArrowLineColor = value.drawerArrowLineColor;
        this.drawerLineColor = value.drawerLineColor;
        this.drawerParallelLineColor = value.drawerParallelLineColor;
        this.drawerLevelLineColor = value.drawerLevelLineColor;
        this.drawerTextColor = value.drawerTextColor;
        this.drawerTextBgColor = value.drawerTextBgColor;
        this.plotGradientFromColor = value.plotGradientFromColor;
        this.plotGradientToColor = value.plotGradientToColor;

        this.shapeCandleUpperColor = value.shapeCandleUpperColor;
        this.shapeCandleLowerColor = value.shapeCandleLowerColor;
        this.shapeHighLowColor = value.shapeHighLowColor;
        this.shapeLineColor = value.shapeLineColor;
        this.shapeAreaColor = value.shapeAreaColor;

        this.tiSMA1Color = value.tiSMA1Color;
        this.tiSMA2Color = value.tiSMA2Color;
        this.tiSMA3Color = value.tiSMA3Color;
        this.tiSMA4Color = value.tiSMA4Color;
        this.tiSMA5Color = value.tiSMA5Color;
        this.tiBBUpperColor = value.tiBBUpperColor;
        this.tiBBMiddleColor = value.tiBBMiddleColor;
        this.tiBBLowerColor = value.tiBBLowerColor;
        this.tiENVUpperColor = value.tiENVUpperColor;
        this.tiENVMiddleColor = value.tiENVMiddleColor;
        this.tiENVLowerColor = value.tiENVLowerColor;
        this.tiDMIDiPColor = value.tiDMIDiPColor;
        this.tiDMIDiNColor = value.tiDMIDiNColor;
        this.tiDMIAdxColor = value.tiDMIAdxColor;
        this.tiDMIAdxrColor = value.tiDMIAdxrColor;
        this.tiDMIDmiColor = value.tiDMIDmiColor;
        this.tiMACD1Color = value.tiMACD1Color;
        this.tiMACD2Color = value.tiMACD2Color;
        this.tiMACDDiffColor = value.tiMACDDiffColor;
        this.tiMACDAboveDiffColor = value.tiMACDAboveDiffColor;
        this.tiMACDBelowDiffColor = value.tiMACDBelowDiffColor;
        this.tiMACDMacdColor = value.tiMACDMacdColor;
        this.tiRSIRsiColor = value.tiRSIRsiColor;
        this.tiRSIRsiColor2 = value.tiRSIRsiColor2;
        this.tiRSISma5Color = value.tiRSISma5Color;
        this.tiRSISma5Color2 = value.tiRSISma5Color2;
        this.tiWILLIAMRColor = value.tiWILLIAMRColor;
        this.tiWILLIAMSma5Color = value.tiWILLIAMSma5Color;

        this.tiSTCSkColor = value.tiSTCSkColor;
        this.tiSTCSdColor = value.tiSTCSdColor;
        this.tiSTCSkColor2 = value.tiSTCSkColor2;
        this.tiSTCSdColor2 = value.tiSTCSdColor2;

        this.tiSTCstcColor = value.tiSTCstcColor;
        this.tiVOLUpColor = value.tiVOLUpColor;
        this.tiVOLDownColor = value.tiVOLDownColor;
        this.tiVOLVolColor = value.tiVOLVolColor;
        this.tiVOLAvg5Color = value.tiVOLAvg5Color;
        this.tiVOLInMainColor = value.tiVOLInMainColor;
        this.tiSARSarColor = value.tiSARSarColor;
        this.tiOBVObvColor = value.tiOBVObvColor;
        this.tiMOMMomColor = value.tiMOMMomColor;
        this.tiROCRocColor = value.tiROCRocColor;
        this.tiBWBwColor = value.tiBWBwColor;
        this.tiPBPbColor = value.tiPBPbColor;
        this.tiMOMAvgColor = value.tiMOMAvgColor;
        this.tiROCAvgColor = value.tiROCAvgColor;

        this.lineMainColor = value.lineMainColor;
        this.lineOneColor = value.lineOneColor;
        this.lineTwoColor = value.lineTwoColor;
        this.lineThreeColor = value.lineThreeColor;
        this.lineFourColor = value.lineFourColor;
        this.lineFiveColor = value.lineFiveColor;
        this.legendBgColor = value.legendBgColor;
        
    }

    public Color getLegendBgColor() {
        return legendBgColor;
    }

    public void setLegendBgColor(Color legendBgColor) {
        this.legendBgColor = legendBgColor;
    }
}
