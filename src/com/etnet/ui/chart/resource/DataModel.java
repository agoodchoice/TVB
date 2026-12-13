package com.etnet.ui.chart.resource;

import java.awt.Color;
import java.io.Serializable;

import com.etnet.ti.SriCalculator.SriParameter;
import com.etnet.ti.StcCalculator.StcParameter;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.ChartColorConfig;

/**
 * @Note: When you get/set color from/to this class object, you must set standard and dark color config before.
 * @author Shine
 */
public class DataModel implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    // General Setup Background colour /
    // private Color gbgColor;
    private String gdata;
    private int gchart;
    private int gchartStyle1;
    private int gchartStyle2;
    private int gchartStyle3;
    private int gchartStyle4;
    private int gmainTI1_1;
    private int gmainTI1_2;
    private int gmainTI1_3;
    private int gaddTI1_1;
    private int gaddTI1_2;
    private int gaddTI1_3;
    private int gaddTI1_4;
    private int gmainTI2_1;
    private int gmainTI2_2;
    private int gmainTI2_3;
    private int gaddTI2_1;
    private int gaddTI2_2;
    private int gaddTI2_3;
    private int gaddTI2_4;
    private int gmainTI3_1;
    private int gmainTI3_2;
    private int gmainTI3_3;
    private int gaddTI3_1;
    private int gaddTI3_2;
    private int gaddTI3_3;
    private int gaddTI3_4;
    private int gmainTI4_1;
    private int gmainTI4_2;
    private int gmainTI4_3;
    private int gaddTI4_1;
    private int gaddTI4_2;
    private int gaddTI4_3;
    private int gaddTI4_4;
    private int smaMA;
    private String smaMA1;
    private String smaMA2;
    private String smaMA3;
    private String smaMA4;
    private String smaMA5;
    private boolean sma1;
    private boolean sma2;
    private boolean sma3;
    private boolean sma4;
    private boolean sma5;
    private String bbintervals;
    private String bbstddev;
    private String bbwintervals;
    private String bbwstddev;

    private String sarAcc;
    private String sarMaxAcc;
    private String envEMA;
    private String envEnvelopes;
    private String dmiIntervals;
    private boolean dmiAddADXR;

    private String macd1;
    private String macd2;
    private String macdDiff;
    private String mtmIntervals;
    private String rocIntervals;
    private boolean obvPrice;

    private String rsiIntervals;
    private String rsiIntervals2;// Added
    private boolean rsiAddSMA;

    private boolean rsiAddSMA2;// added for check box of RSI2 SMA
    private String rsiSMA;
    private String rsiSMA2;// Added

    private boolean rsi1;// Added for check box 1 of RSI
    private boolean rsi2;// Added for check box 2 of RSI

    private String stck;
    private String stcd;
    private String stcsk;
    private String stcsd;
    // private String stcType;
    private String williamIntervals;
    private boolean williamAddSMA;
    private String williamSMA;
    private String chartState;
    private boolean chartOpen;
    private boolean chartMax;
    private boolean chartClose;
    private boolean chartMin;
    private String chartTreadLine;
    private String chartParalielLine;
    private boolean volAddSMA;
    private String volSMA;

    public static final int COLOR_THEME_APP = 0;
    public static final int COLOR_THEME_LIGHT = 1;
    public static final int COLOR_THEME_DARK = 2;
    private int chartColorTheme = COLOR_THEME_APP;
    private ChartColorConfig standardConfig = new ChartColorConfig();
    private ChartColorConfig darkConfig = new ChartColorConfig();

    // Enhancement---start
    private boolean attachOpenChk;
    private boolean attachCloseChk;
    private boolean attachHeighChk;
    private boolean attachLowChk;

    private boolean lineTrend;
    private boolean parallelSegment;
    private String approxStr;

    //Added by Rocky 
    private boolean isTodayOnly_4TVB = false;
	private boolean isLargeFontOnRangeAxis_4TVB = false;
	private Boolean isBoldTILine = null;
	public static Boolean isBoldTILineByCheckBox = null;
	
    private Color plotGradientFromColor;
    private Color plotGradientToColor;
    
    private int tv3ShowStyle = 0;
    
    public int getTv3ShowStyle() {
		return tv3ShowStyle;
	}

	public void setTv3ShowStyle(int tv3ShowStyle) {
		this.tv3ShowStyle = tv3ShowStyle;
	}
    public Boolean isBoldTILine() {
    	if(isBoldTILineByCheckBox != null) {
    		return isBoldTILineByCheckBox;
    	}
    	return isBoldTILine;
	}

	public void setBoldTILine(boolean isBoldTILine) {
		this.isBoldTILine = isBoldTILine;
	}
	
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

    public boolean isTodayOnly_4TVB() {
		return isTodayOnly_4TVB;
	}

	public void setTodayOnly_4TVB(boolean isTodayOnly_4TVB) {
		this.isTodayOnly_4TVB = isTodayOnly_4TVB;
	}

	public boolean isLargeFontOnRangeAxis_4TVB() {
		return isLargeFontOnRangeAxis_4TVB;
	}

	public void setLargeFontOnRangeAxis_4TVB(boolean isLargeFontOnRangeAxis_4TVB) {
		this.isLargeFontOnRangeAxis_4TVB = isLargeFontOnRangeAxis_4TVB;
	}



    public boolean isAttachOpenChk() {
        return attachOpenChk;
    }

    public void setAttachOpenChk(boolean attachOpenChk) {
        this.attachOpenChk = attachOpenChk;
    }

    public boolean isAttachCloseChk() {
        return attachCloseChk;
    }

    public void setAttachCloseChk(boolean attachCloseChk) {
        this.attachCloseChk = attachCloseChk;
    }

    public boolean isAttachHeighChk() {
        return attachHeighChk;
    }

    public void setAttachHeighChk(boolean attachHeighChk) {
        this.attachHeighChk = attachHeighChk;
    }

    public boolean isAttachLowChk() {
        return attachLowChk;
    }

    public void setAttachLowChk(boolean attachLowChk) {
        this.attachLowChk = attachLowChk;
    }

    public boolean isLineTrend() {
        return lineTrend;
    }

    public void setLineTrend(boolean lineTrend) {
        this.lineTrend = lineTrend;
    }

    public boolean isParallelSegment() {
        return parallelSegment;
    }

    public void setParallelSegment(boolean parallelSegment) {
        this.parallelSegment = parallelSegment;
    }

    public String getApproxStr() {
        return approxStr;
    }

    public void setApproxStr(String approxStr) {
        this.approxStr = approxStr;
    }

    // Enhancement---end

    public void setChartColorTheme(int chartColorTheme) {
        this.chartColorTheme = chartColorTheme;
    }

    public boolean isChartColorTheme(int chartColorTheme) {
        return this.chartColorTheme == chartColorTheme;
    }

    public int getChartColorTheme() {
        return this.chartColorTheme;
    }

    public ChartColorConfig getCurrentColorConfig() {
        if (isChartColorTheme(COLOR_THEME_APP) && ResManager.getColor() == ResManager.DARK_COLOR_STYLE) {
            return darkConfig;
        }
        if (isChartColorTheme(COLOR_THEME_DARK)) {
            return darkConfig;
        }
        return standardConfig;
    }

    public ChartColorConfig getLightChartColorConfig() {
        return standardConfig;
    }

    public ChartColorConfig getDarkChartColorConfig() {
        return darkConfig;
    }

    public boolean isObvPrice() {
        return obvPrice;
    }

    public void setObvPrice(boolean obvPrice) {
        this.obvPrice = obvPrice;
    }

    // TODO must remove;
    public Color getGbgColor() {
        return getCurrentColorConfig().getChartBGColor();// gbgColor;
    }

    // TODO must remove;
    public void setGbgColor(Color gbgColor) {
        getCurrentColorConfig().setChartBGColor(gbgColor);// this.gbgColor = gbgColor;
    }

    public String getGdata() {
        return gdata;
    }

    public void setGdata(String gdata) {
        this.gdata = gdata;
    }

    public int getGchart() {
        return gchart;
    }

    public void setGchart(int gchart) {
        this.gchart = gchart;
    }

    public int getGchartStyle1() {
        return gchartStyle1;
    }

    public void setGchartStyle1(int gchartStyle) {
        this.gchartStyle1 = gchartStyle;
    }

    public int getGchartStyle2() {
        return gchartStyle2;
    }

    public void setGchartStyle2(int gchartStyle2) {
        this.gchartStyle2 = gchartStyle2;
    }

    public int getGchartStyle3() {
        return gchartStyle3;
    }

    public void setGchartStyle3(int gchartStyle3) {
        this.gchartStyle3 = gchartStyle3;
    }

    public int getGmainTI1_1() {
        return gmainTI1_1;
    }

    public void setGmainTI1_1(int gmainStyle1) {
        this.gmainTI1_1 = gmainStyle1;
    }

    public int getGmainTI1_2() {
        return gmainTI1_2;
    }

    public void setGmainTI1_2(int gmainStyle2) {
        this.gmainTI1_2 = gmainStyle2;
    }

    public int getGmainTI1_3() {
        return gmainTI1_3;
    }

    public void setGmainTI1_3(int gmainStyle3) {
        this.gmainTI1_3 = gmainStyle3;
    }

    public int getGaddTI1_1() {
        return gaddTI1_1;
    }

    public void setGaddTI1_1(int gaddStyle1) {
        this.gaddTI1_1 = gaddStyle1;
    }

    public int getGaddTI1_2() {
        return gaddTI1_2;
    }

    public void setGaddTI1_2(int gaddStyle2) {
        this.gaddTI1_2 = gaddStyle2;
    }

    public int getGaddTI1_3() {
        return gaddTI1_3;
    }

    public void setGaddTI1_3(int gaddStyle3) {
        this.gaddTI1_3 = gaddStyle3;
    }

    public int getGaddTI1_4() {
        return gaddTI1_4;
    }

    public void setGaddTI1_4(int gaddStyle4) {
        this.gaddTI1_4 = gaddStyle4;
    }

    public int getGmainTI2_1() {
        return gmainTI2_1;
    }

    public void setGmainTI2_1(int gmainStyle2_1) {
        this.gmainTI2_1 = gmainStyle2_1;
    }

    public int getGmainTI2_2() {
        return gmainTI2_2;
    }

    public void setGmainTI2_2(int gmainStyle2_2) {
        this.gmainTI2_2 = gmainStyle2_2;
    }

    public int getGmainTI2_3() {
        return gmainTI2_3;
    }

    public void setGmainTI2_3(int gmainStyle2_3) {
        this.gmainTI2_3 = gmainStyle2_3;
    }

    public int getGaddTI2_1() {
        return gaddTI2_1;
    }

    public void setGaddTI2_1(int gaddStyle2_1) {
        this.gaddTI2_1 = gaddStyle2_1;
    }

    public int getGaddTI2_2() {
        return gaddTI2_2;
    }

    public void setGaddTI2_2(int gaddStyle2_2) {
        this.gaddTI2_2 = gaddStyle2_2;
    }

    public int getGaddTI2_3() {
        return gaddTI2_3;
    }

    public void setGaddTI2_3(int gaddStyle2_3) {
        this.gaddTI2_3 = gaddStyle2_3;
    }

    public int getGaddTI2_4() {
        return gaddTI2_4;
    }

    public void setGaddTI2_4(int gaddStyle2_4) {
        this.gaddTI2_4 = gaddStyle2_4;
    }

    public int getGmainTI3_1() {
        return gmainTI3_1;
    }

    public void setGmainTI3_1(int gmainStyle3_1) {
        this.gmainTI3_1 = gmainStyle3_1;
    }

    public int getGmainTI3_2() {
        return gmainTI3_2;
    }

    public void setGmainTI3_2(int gmainStyle3_2) {
        this.gmainTI3_2 = gmainStyle3_2;
    }

    public int getGmainTI3_3() {
        return gmainTI3_3;
    }

    public void setGmainTI3_3(int gmainStyle3_3) {
        this.gmainTI3_3 = gmainStyle3_3;
    }

    public int getGaddTI3_1() {
        return gaddTI3_1;
    }

    public void setGaddTI3_1(int gaddStyle3_1) {
        this.gaddTI3_1 = gaddStyle3_1;
    }

    public int getGaddTI3_2() {
        return gaddTI3_2;
    }

    public void setGaddTI3_2(int gaddStyle3_2) {
        this.gaddTI3_2 = gaddStyle3_2;
    }

    public int getGaddTI3_3() {
        return gaddTI3_3;
    }

    public void setGaddTI3_3(int gaddStyle3_3) {
        this.gaddTI3_3 = gaddStyle3_3;
    }

    public int getGaddTI3_4() {
        return gaddTI3_4;
    }

    public void setGaddTI3_4(int gaddStyle3_4) {
        this.gaddTI3_4 = gaddStyle3_4;
    }

    public int getGchartStyle4() {
        return gchartStyle4;
    }

    public void setGchartStyle4(int gchartStyle4) {
        this.gchartStyle4 = gchartStyle4;
    }

    public int getGmainTI4_1() {
        return gmainTI4_1;
    }

    public void setGmainTI4_1(int gmainTI4_1) {
        this.gmainTI4_1 = gmainTI4_1;
    }

    public int getGmainTI4_2() {
        return gmainTI4_2;
    }

    public void setGmainTI4_2(int gmainTI4_2) {
        this.gmainTI4_2 = gmainTI4_2;
    }

    public int getGmainTI4_3() {
        return gmainTI4_3;
    }

    public void setGmainTI4_3(int gmainTI4_3) {
        this.gmainTI4_3 = gmainTI4_3;
    }

    public int getGaddTI4_1() {
        return gaddTI4_1;
    }

    public void setGaddTI4_1(int gaddTI4_1) {
        this.gaddTI4_1 = gaddTI4_1;
    }

    public int getGaddTI4_2() {
        return gaddTI4_2;
    }

    public void setGaddTI4_2(int gaddTI4_2) {
        this.gaddTI4_2 = gaddTI4_2;
    }

    public int getGaddTI4_3() {
        return gaddTI4_3;
    }

    public void setGaddTI4_3(int gaddTI4_3) {
        this.gaddTI4_3 = gaddTI4_3;
    }

    public int getGaddTI4_4() {
        return gaddTI4_4;
    }

    public void setGaddTI4_4(int gaddTI4_4) {
        this.gaddTI4_4 = gaddTI4_4;
    }

    public int getSmaMA() {
        return smaMA;
    }

    public void setSmaMA(int smaMA) {
        this.smaMA = smaMA;
    }

    public Color getSmaColor1() {
        return getCurrentColorConfig().getTiSMA1Color();// return smaColor1;
    }

    public void setSmaColor1(Color smaColor1) {
        getCurrentColorConfig().setTiSMA1Color(smaColor1);// this.smaColor1 = smaColor1;
    }

    public Color getSmaColor2() {
        return getCurrentColorConfig().getTiSMA2Color();// return smaColor2;
    }

    public void setSmaColor2(Color smaColor2) {
        getCurrentColorConfig().setTiSMA2Color(smaColor2);// this.smaColor2 = smaColor2;
    }

    public Color getSmaColor3() {
        return getCurrentColorConfig().getTiSMA3Color();// return smaColor3;
    }

    public void setSmaColor3(Color smaColor3) {
        getCurrentColorConfig().setTiSMA3Color(smaColor3);// this.smaColor3 = smaColor3;
    }

    public Color getSmaColor4() {
        return getCurrentColorConfig().getTiSMA4Color();// return smaColor4;
    }

    public void setSmaColor4(Color smaColor4) {
        getCurrentColorConfig().setTiSMA4Color(smaColor4);// this.smaColor4 = smaColor4;
    }

    public Color getSmaColor5() {
        return getCurrentColorConfig().getTiSMA5Color();// return smaColor5;
    }

    public void setSmaColor5(Color smaColor5) {
        getCurrentColorConfig().setTiSMA5Color(smaColor5);// this.smaColor5 = smaColor5;
    }

    public Color getSmaline1() {
        return null;// return smaline1;
    }

    public void setSmaline1(Color smaline1) {
        // this.smaline1 = smaline1;
    }

    public Color getSmaline2() {
        return null;// return smaline2;
    }

    public void setSmaline2(Color smaline2) {
        // this.smaline2 = smaline2;
    }

    public Color getSmaline3() {
        return null;// return smaline3;
    }

    public void setSmaline3(Color smaline3) {
        // this.smaline3 = smaline3;
    }

    public Color getSmaline4() {
        return null;// return smaline4;
    }

    public void setSmaline4(Color smaline4) {
        // this.smaline4 = smaline4;
    }

    public Color getSmaline5() {
        return null;// return smaline5;
    }

    public void setSmaline5(Color smaline5) {
        // this.smaline5 = smaline5;
    }

    public String getSmaMA1() {
        return smaMA1;
    }

    public void setSmaMA1(String smaMA1) {
        this.smaMA1 = smaMA1;
    }

    public String getSmaMA2() {
        return smaMA2;
    }

    public void setSmaMA2(String smaMA2) {
        this.smaMA2 = smaMA2;
    }

    public String getSmaMA3() {
        return smaMA3;
    }

    public void setSmaMA3(String smaMA3) {
        this.smaMA3 = smaMA3;
    }

    public String getSmaMA4() {
        return smaMA4;
    }

    public void setSmaMA4(String smaMA4) {
        this.smaMA4 = smaMA4;
    }

    public String getSmaMA5() {
        return smaMA5;
    }

    public void setSmaMA5(String smaMA5) {
        this.smaMA5 = smaMA5;
    }

    public boolean isSma1() {
        return sma1;
    }

    public void setSma1(boolean sma1) {
        this.sma1 = sma1;
    }

    public boolean isSma2() {
        return sma2;
    }

    public void setSma2(boolean sma2) {
        this.sma2 = sma2;
    }

    public boolean isSma3() {
        return sma3;
    }

    public void setSma3(boolean sma3) {
        this.sma3 = sma3;
    }

    public boolean isSma4() {
        return sma4;
    }

    public void setSma4(boolean sma4) {
        this.sma4 = sma4;
    }

    public boolean isSma5() {
        return sma5;
    }

    public void setSma5(boolean sma5) {
        this.sma5 = sma5;
    }

    public String getBbintervals() {
        return bbintervals;
    }

    public void setBbintervals(String bbintervals) {
        this.bbintervals = bbintervals;
    }

    public String getBbstddev() {
        return bbstddev;
    }

    public void setBbstddev(String bbstddev) {
        this.bbstddev = bbstddev;
    }

    public String getBbwintervals() {
        return bbwintervals;
    }

    public void setBbwintervals(String bbwintervals) {
        this.bbwintervals = bbwintervals;
    }

    public String getBbwstddev() {
        return bbwstddev;
    }

    public void setBbwstddev(String bbwstddev) {
        this.bbwstddev = bbwstddev;
    }

    public String getSarAcc() {
        return sarAcc;
    }

    public void setSarAcc(String sarAcc) {
        this.sarAcc = sarAcc;
    }

    public String getSarMaxAcc() {
        return sarMaxAcc;
    }

    public void setSarMaxAcc(String sarMaxAcc) {
        this.sarMaxAcc = sarMaxAcc;
    }

    public String getEnvEMA() {
        return envEMA;
    }

    public void setEnvEMA(String envEMA) {
        this.envEMA = envEMA;
    }

    public String getEnvEnvelopes() {
        return envEnvelopes;
    }

    public void setEnvEnvelopes(String envEnvelopes) {
        this.envEnvelopes = envEnvelopes;
    }

    public String getDmiIntervals() {
        return dmiIntervals;
    }

    public void setDmiIntervals(String dmiIntervals) {
        this.dmiIntervals = dmiIntervals;
    }

    public boolean isDmiAddADXR() {
        return dmiAddADXR;
    }

    public void setDmiAddADXR(boolean dmiAddADXR) {
        this.dmiAddADXR = dmiAddADXR;
    }

    public String getMacd1() {
        return macd1;
    }

    public void setMacd1(String macd1) {
        this.macd1 = macd1;
    }

    public String getMacd2() {
        return macd2;
    }

    public void setMacd2(String macd2) {
        this.macd2 = macd2;
    }

    public String getMacdDiff() {
        return macdDiff;
    }

    public void setMacdDiff(String macdDiff) {
        this.macdDiff = macdDiff;
    }

    public String getMtmIntervals() {
        return mtmIntervals;
    }

    public void setMtmIntervals(String mtmIntervals) {
        this.mtmIntervals = mtmIntervals;
    }

    public String getRocIntervals() {
        return rocIntervals;
    }

    public void setRocIntervals(String rocIntervals) {
        this.rocIntervals = rocIntervals;
    }

    public String getRsiIntervals() {
        return rsiIntervals;
    }

    public void setRsiIntervals(String rsiIntervals) {
        this.rsiIntervals = rsiIntervals;
    }

    public boolean isRsiAddSMA() {
        return rsiAddSMA;
    }

    public void setRsiAddSMA(boolean rsiAddSMA) {
        this.rsiAddSMA = rsiAddSMA;
    }

    public String getRsiSMA() {
        return rsiSMA;
    }

    public void setRsiSMA(String rsiSMA) {
        this.rsiSMA = rsiSMA;
    }

    public String getStck() {
        return stck;
    }

    public void setStck(String stck) {
        this.stck = stck;
    }

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public String getStcsk() {
        return stcsk;
    }

    public void setStcsk(String stcsk) {
        this.stcsk = stcsk;
    }

    public String getStcsd() {
        return stcsd;
    }

    public void setStcsd(String stcsd) {
        this.stcsd = stcsd;
    }

    // public String getStcType() {
    // return stcType;
    // }
    //
    // public void setStcType(String stcType) {
    // this.stcType = stcType;
    // }

    public String getWilliamIntervals() {
        return williamIntervals;
    }

    public void setWilliamIntervals(String williamIntervals) {
        this.williamIntervals = williamIntervals;
    }

    public boolean isWilliamAddSMA() {
        return williamAddSMA;
    }

    public void setWilliamAddSMA(boolean williamAddSMA) {
        this.williamAddSMA = williamAddSMA;
    }

    public String getWilliamSMA() {
        return williamSMA;
    }

    public void setWilliamSMA(String williamSMA) {
        this.williamSMA = williamSMA;
    }

    public Color getColorSun() {
        return getCurrentColorConfig().getShapeCandleUpperColor();// return colorSun;
    }

    public void setColorSun(Color colorSun) {
        getCurrentColorConfig().setShapeCandleUpperColor(colorSun);// this.colorSun = colorSun;
    }

    public Color getColorShade() {
        return getCurrentColorConfig().getShapeCandleLowerColor();// return colorShade;
    }

    public void setColorShade(Color colorShade) {
        getCurrentColorConfig().setShapeCandleLowerColor(colorShade);// this.colorShade = colorShade;
    }

    public Color getColorStick() {
        return getCurrentColorConfig().getShapeHighLowColor();// return colorStick;
    }

    public void setColorStick(Color colorStick) {
        getCurrentColorConfig().setShapeHighLowColor(colorStick);// this.colorStick = colorStick;
    }

    public Color getColorLineChart() {
        return getCurrentColorConfig().getDrawerLineColor();// return colorLineChart;
    }

    public void setColorLineChart(Color colorLineChart) {
        getCurrentColorConfig().setDrawerLineColor(colorLineChart);// this.colorLineChart = colorLineChart;
    }

    public Color getColorHill() {
        return getCurrentColorConfig().getShapeAreaColor();// return colorHill;
    }

    public void setColorHill(Color colorHill) {
        getCurrentColorConfig().setShapeAreaColor(colorHill);// this.colorHill = colorHill;
    }

    public Color getColorLine() {
        return getCurrentColorConfig().getShapeLineColor();// return colorLine;
    }

    public void setColorLine(Color colorLine) {
        getCurrentColorConfig().setShapeLineColor(colorLine);// this.colorLine = colorLine;
    }

    public Color getColorParallel() {
        return getCurrentColorConfig().getDrawerParallelLineColor();// return colorParallel;
    }

    public void setColorParallel(Color colorParallel) {
        getCurrentColorConfig().setDrawerParallelLineColor(colorParallel);// this.colorParallel = colorParallel;
    }

    public Color getColorLevel() {
        return getCurrentColorConfig().getDrawerLevelLineColor();// return drawerLevelLineColor;
    }

    public void setColorLevel(Color colorLevel) {
        getCurrentColorConfig().setDrawerLevelLineColor(colorLevel);// this.drawerLevelLineColor = drawerLevelLineColor;
    }

    public Color getColorArrow() {
        return getCurrentColorConfig().getDrawerArrowLineColor();// return colorArrow;
    }

    public void setColorArrow(Color colorArrow) {
        getCurrentColorConfig().setDrawerArrowLineColor(colorArrow);// this.colorArrow = colorArrow;
    }

    public Color getColorTextItem() {
        return getCurrentColorConfig().getDrawerTextColor();// return colorTextItem;
    }

    public void setColorTextItem(Color colorTextItem) {
        getCurrentColorConfig().setDrawerTextColor(colorTextItem);// this.colorTextItem = colorTextItem;
    }

    public Color getColorTextBG() {
        return getCurrentColorConfig().getDrawerTextBgColor();// return colorTextBG;
    }

    public void setColorTextBG(Color colorTextBG) {
        getCurrentColorConfig().setDrawerTextBgColor(colorTextBG);// this.colorTextBG = colorTextBG;
    }

    public Color getColorLineMain() {
        return getCurrentColorConfig().getLineMainColor();
        // return colorLineMain;
    }

    public void setColorLineMain(Color colorLineMain) {
        getCurrentColorConfig().setLineMainColor(colorLineMain);
        // this.colorLineMain = colorLineMain;
    }

    public Color getColorLineOne() {
        return getCurrentColorConfig().getLineOneColor();
        // return colorLineOne;
    }

    public void setColorLineOne(Color colorLineOne) {
        getCurrentColorConfig().setLineOneColor(colorLineOne);
        // this.colorLineOne = colorLineOne;
    }

    public Color getColorLineTwo() {
        return getCurrentColorConfig().getLineTwoColor();
        // return colorLineTwo;
    }

    public void setColorLineTwo(Color colorLineTwo) {
        getCurrentColorConfig().setLineTwoColor(colorLineTwo);
        // this.colorLineTwo = colorLineTwo;
    }

    public Color getColorLineThree() {
        return getCurrentColorConfig().getLineThreeColor();
        // return colorLineThree;
    }

    public void setColorLineThree(Color colorLineThree) {
        getCurrentColorConfig().setLineThreeColor(colorLineThree);
        // this.colorLineThree = colorLineThree;
    }

    public Color getColorLineFour() {
        return getCurrentColorConfig().getLineFourColor();
        // return colorLineFour;
    }

    public void setColorLineFour(Color colorLineFour) {
        getCurrentColorConfig().setLineFourColor(colorLineFour);
        // this.colorLineFour = colorLineFour;
    }

    public Color getColorLineFive() {
        return getCurrentColorConfig().getLineFiveColor();
        // return colorLineFive;
    }

    public void setColorLineFive(Color colorLineFive) {
        getCurrentColorConfig().setLineFiveColor(colorLineFive);
        // this.colorLineFive = colorLineFive;
    }

    public String getChartState() {
        return chartState;
    }

    public void setChartState(String chartState) {
        this.chartState = chartState;
    }

    public boolean isChartOpen() {
        return chartOpen;
    }

    public void setChartOpen(boolean chartOpen) {
        this.chartOpen = chartOpen;
    }

    public boolean isChartMax() {
        return chartMax;
    }

    public void setChartMax(boolean chartMax) {
        this.chartMax = chartMax;
    }

    public boolean isChartClose() {
        return chartClose;
    }

    public void setChartClose(boolean chartClose) {
        this.chartClose = chartClose;
    }

    public boolean isChartMin() {
        return chartMin;
    }

    public void setChartMin(boolean chartMin) {
        this.chartMin = chartMin;
    }

    public String getChartTreadLine() {
        return chartTreadLine;
    }

    public void setChartTreadLine(String chartTreadLine) {
        this.chartTreadLine = chartTreadLine;
    }

    public String getChartParalielLine() {
        return chartParalielLine;
    }

    public void setChartParalielLine(String chartParalielLine) {
        this.chartParalielLine = chartParalielLine;
    }

    public boolean isVolAddSMA() {
        return volAddSMA;
    }

    public void setVolAddSMA(boolean rsiAddSMA) {
        this.volAddSMA = rsiAddSMA;
    }

    public String getVolSMA() {
        return volSMA;
    }

    public void setVolSMA(String rsiSMA) {
        this.volSMA = rsiSMA;
    }

    public ETChartPanelConfig getChartPanelConfig1() {
        return getChartPanelConfig1(this);
    }

    public String getRsiIntervals2() {
        return this.rsiIntervals2;
    }

    public void setRsiIntervals2(String rsiIntervals2) {
        this.rsiIntervals2 = rsiIntervals2;
    }

    public boolean isRsiAddSMA2() {
        return rsiAddSMA2;
    }

    public void setRsiAddSMA2(boolean rsiAddSMA2) {
        this.rsiAddSMA2 = rsiAddSMA2;
    }

    public String getRsiSMA2() {
        return rsiSMA2;
    }

    public void setRsiSMA2(String rsiSMA2) {
        this.rsiSMA2 = rsiSMA2;
    }

    public boolean getRsi1() {
        return rsi1;
    }

    public void setRsi1(boolean rsi1) {
        this.rsi1 = rsi1;
    }

    public boolean getRsi2() {
        return rsi2;
    }

    public void setRsi2(boolean rsi2) {
        this.rsi2 = rsi2;
    }

    public boolean compareToTiPara(SriParameter para) {
        if (para == null) {
            return false;
        }
        // Check the first RSI parameter
        if (para.getDay() != Integer.parseInt(this.getRsiIntervals())
                || para.getSmaDay() != Integer.parseInt(this.getRsiSMA()) || para.getShowSma() != this.isRsiAddSMA()) {
            return false;
        }
        // Check the second RSI para
        if (para.getDay2() != Integer.parseInt(this.getRsiIntervals2())
                || para.getSmaDay2() != Integer.parseInt(this.getRsiSMA2())
                || para.getShowSma2() != this.isRsiAddSMA2()) {
            return false;
        }

        if (para.isShowRsi2() != this.getRsi2()) {
            return false;
        }

        return true;
    }

    public void setTiPara(SriParameter para) {

        para.setDay(Integer.parseInt(this.getRsiIntervals()));
        para.setSmaDay(Integer.parseInt(this.getRsiSMA()));
        para.setShowSma(this.isRsiAddSMA());

        para.setShowRsi2(this.getRsi2());
        para.setDay2(Integer.parseInt(this.getRsiIntervals2()));
        para.setSmaDay2(Integer.parseInt(this.getRsiSMA2()));
        para.setShowSma2(this.isRsiAddSMA2());
    }

    public boolean compareToTiPara(StcParameter para) {
        if (para == null) {
            return false;
        }

        if (para.getDDay() != Integer.parseInt(this.getStcd()) || para.getKDay() != Integer.parseInt(this.getStck())
                || para.getpDDay() != Integer.parseInt(this.getStcsd())
                || para.getpKDay() != Integer.parseInt(this.getStcsk())) {
            return false;
        }

        return true;
    }

    public void setTiPara(StcParameter para, int StcType) {
        if (para == null) {
            return;
        }

        para.setDDay(Integer.parseInt(this.getStcd()));
        para.setKDay(Integer.parseInt(this.getStck()));
        para.setpDDay(Integer.parseInt(this.getStcsd()));
        para.setpKDay(Integer.parseInt(this.getStcsk()));
        para.setType(StcType);

    }

    public static ETChartPanelConfig getChartPanelConfig1(DataModel model) {
        ETChartPanelConfig config = new ETChartPanelConfig();
        config.setChartStyle(model.getGchartStyle1());
        config.setMainTI1(model.getGmainTI1_1());
        config.setMainTI2(model.getGmainTI1_2());
        config.setMainTI3(model.getGmainTI1_3());
        config.setAddTI1(model.getGaddTI1_1());
        config.setAddTI2(model.getGaddTI1_2());
        config.setAddTI3(model.getGaddTI1_3());
        config.setAddTI4(model.getGaddTI1_4());
        return config;
    }

    public void setChartPanelConfig1(ETChartPanelConfig config) {
        if (config == null) {
            return;
        }
        this.setGchartStyle1(config.getChartStyle());
        this.setGmainTI1_1(config.getMainTI1());
        this.setGmainTI1_2(config.getMainTI2());
        this.setGmainTI1_3(config.getMainTI3());
        this.setGaddTI1_1(config.getAddTI1());
        this.setGaddTI1_2(config.getAddTI2());
        this.setGaddTI1_3(config.getAddTI3());
        this.setGaddTI1_4(config.getAddTI4());
    }

    public ETChartPanelConfig getChartPanelConfig2() {
        return getChartPanelConfig2(this);
    }

    public static ETChartPanelConfig getChartPanelConfig2(DataModel model) {
        ETChartPanelConfig config = new ETChartPanelConfig();
        config.setChartStyle(model.getGchartStyle2());
        config.setMainTI1(model.getGmainTI2_1());
        config.setMainTI2(model.getGmainTI2_2());
        config.setMainTI3(model.getGmainTI2_3());
        config.setAddTI1(model.getGaddTI2_1());
        config.setAddTI2(model.getGaddTI2_2());
        config.setAddTI3(model.getGaddTI2_3());
        config.setAddTI4(model.getGaddTI2_4());
        return config;
    }

    public void setChartPanelConfig2(ETChartPanelConfig config) {
        if (config == null) {
            return;
        }
        this.setGchartStyle2(config.getChartStyle());
        this.setGmainTI2_1(config.getMainTI1());
        this.setGmainTI2_2(config.getMainTI2());
        this.setGmainTI2_3(config.getMainTI3());
        this.setGaddTI2_1(config.getAddTI1());
        this.setGaddTI2_2(config.getAddTI2());
        this.setGaddTI2_3(config.getAddTI3());
        this.setGaddTI2_4(config.getAddTI4());
    }

    public ETChartPanelConfig getChartPanelConfig3() {
        return getChartPanelConfig3(this);
    }

    public static ETChartPanelConfig getChartPanelConfig3(DataModel model) {
        ETChartPanelConfig config = new ETChartPanelConfig();
        config.setChartStyle(model.getGchartStyle3());
        config.setMainTI1(model.getGmainTI3_1());
        config.setMainTI2(model.getGmainTI3_2());
        config.setMainTI3(model.getGmainTI3_3());
        config.setAddTI1(model.getGaddTI3_1());
        config.setAddTI2(model.getGaddTI3_2());
        config.setAddTI3(model.getGaddTI3_3());
        config.setAddTI4(model.getGaddTI3_4());
        return config;
    }

    public void setChartPanelConfig3(ETChartPanelConfig config) {
        if (config == null) {
            return;
        }
        this.setGchartStyle3(config.getChartStyle());
        this.setGmainTI3_1(config.getMainTI1());
        this.setGmainTI3_2(config.getMainTI2());
        this.setGmainTI3_3(config.getMainTI3());
        this.setGaddTI3_1(config.getAddTI1());
        this.setGaddTI3_2(config.getAddTI2());
        this.setGaddTI3_3(config.getAddTI3());
        this.setGaddTI3_4(config.getAddTI4());
    }

    public ETChartPanelConfig getChartPanelConfig4() {
        return getChartPanelConfig4(this);
    }

    public static ETChartPanelConfig getChartPanelConfig4(DataModel model) {
        ETChartPanelConfig config = new ETChartPanelConfig();
        config.setChartStyle(model.getGchartStyle4());
        config.setMainTI1(model.getGmainTI4_1());
        config.setMainTI2(model.getGmainTI4_2());
        config.setMainTI3(model.getGmainTI4_3());
        config.setAddTI1(model.getGaddTI4_1());
        config.setAddTI2(model.getGaddTI4_2());
        config.setAddTI3(model.getGaddTI4_3());
        config.setAddTI4(model.getGaddTI4_4());
        return config;
    }

    public void setChartPanelConfig4(ETChartPanelConfig config) {
        if (config == null) {
            return;
        }
        this.setGchartStyle4(config.getChartStyle());
        this.setGmainTI4_1(config.getMainTI1());
        this.setGmainTI4_2(config.getMainTI2());
        this.setGmainTI4_3(config.getMainTI3());
        this.setGaddTI4_1(config.getAddTI1());
        this.setGaddTI4_2(config.getAddTI2());
        this.setGaddTI4_3(config.getAddTI3());
        this.setGaddTI4_4(config.getAddTI4());
    }

    public static class ETChartPanelConfig implements Serializable {
        /**
         * 
         */
        private static final long serialVersionUID = 1L;
        private int chartStyle = -1;
        private int mainTI1;
        private int mainTI2;
        private int mainTI3;
        private int addTI1;
        private int addTI2;
        private int addTI3;
        private int addTI4;

        public int getChartStyle() {
            return chartStyle;
        }

        public void setChartStyle(int chartStyle) {
            this.chartStyle = chartStyle;
        }

        public int getMainTI1() {
            return mainTI1;
        }

        public void setMainTI1(int mainTI1) {
            this.mainTI1 = mainTI1;
        }

        public int getMainTI2() {
            return mainTI2;
        }

        public void setMainTI2(int mainTI2) {
            this.mainTI2 = mainTI2;
        }

        public int getMainTI3() {
            return mainTI3;
        }

        public void setMainTI3(int mainTI3) {
            this.mainTI3 = mainTI3;
        }

        public int getAddTI1() {
//        	System.err.println("  this.addTI1=" + this.addTI1);
//        	try{
//        		throw new java.net.BindException();
//        	}catch(Exception e) {
//        		e.printStackTrace();
//        	}
//        	
            return this.addTI1;
        }

        public void setAddTI1(int addTI1) {
//        	System.err.println("  addTI1=" + addTI1);
//        	try{
//        		throw new java.net.BindException();
//        	}catch(Exception e) {
//        		e.printStackTrace();
//        	}
        	
            this.addTI1 = addTI1;
        }

        public int getAddTI2() {
            return addTI2;
        }

        public void setAddTI2(int addTI2) {
            this.addTI2 = addTI2;
        }

        public int getAddTI3() {
            return addTI3;
        }

        public void setAddTI3(int addTI3) {
            this.addTI3 = addTI3;
        }

        public int getAddTI4() {
            return addTI4;
        }

        public void setAddTI4(int addTI4) {
            this.addTI4 = addTI4;
        }

        public String toString() {
            return new StringBuffer().append("Chart config: ").append(this.getChartStyle()).append(", ")
                    .append(this.mainTI1).append(",").append(this.mainTI2).append(",").append(this.mainTI3).append(",")
                    .append(this.addTI1).append(",").append(this.addTI2).append(",").append(this.addTI3).append(",")
                    .append(this.addTI4).append(",").toString();
        }
    }

}
