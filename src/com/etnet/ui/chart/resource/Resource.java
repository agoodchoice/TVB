package com.etnet.ui.chart.resource;

import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Pattern;

import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.ChartColorConfig;
import com.etnet.ui.chart.ChartCookieHelper;

public class Resource {

    private static Map<String, String> uiText_Resource_EN = new HashMap<String, String>();
    private static Map<String, String> uiText_Resource_CN = new HashMap<String, String>();
    private static Map<String, String> uiText_Resource_TW = new HashMap<String, String>();
    private static DataModel defaultModel = new DataModel();

    private static Resource resource = new Resource();

    public static Resource getInstance() {
        if (resource == null) {
            resource = new Resource();
        }
        return resource;
    }

    private Resource() {
        loadUITextConfig();
        loadChartDefaultSetup();
    }

    public DataModel getDefaultModel() {
    	//if(defaultModel == null) 
    	{
    		loadChartDefaultSetup();
    	}
        return defaultModel;
    }

    private void loadChartDefaultSetup() {
        Properties properties = null;
        try {
            properties = readPropertiesFromFile("com/etnet/ui/chart/resource/ChartSet_Data_Default.properties");
        } catch (Exception e) {
            System.out.println("Error:" + e.getMessage());
            e.printStackTrace();
        }
        defaultModel.setGdata(properties.getProperty("Gdata", "fully_adjusted"));
        defaultModel.setGchart(Integer.parseInt(properties.getProperty("Gchart", "0")));
        defaultModel.setGchartStyle1(Integer.parseInt(properties.getProperty("GchartStyle1", "2")));
        defaultModel.setGmainTI1_1(Integer.parseInt(properties.getProperty("GmainStyle1_1", "2")));
        defaultModel.setGmainTI1_2(Integer.parseInt(properties.getProperty("GmainStyle1_2", "2")));
        defaultModel.setGmainTI1_3(Integer.parseInt(properties.getProperty("GmainStyle1_3", "2")));
        defaultModel.setGaddTI1_1(Integer.parseInt(properties.getProperty("GaddStyle1_1", "2")));
        defaultModel.setGaddTI1_2(Integer.parseInt(properties.getProperty("GaddStyle1_2", "2")));
        defaultModel.setGaddTI1_3(Integer.parseInt(properties.getProperty("GaddStyle1_3", "2")));
        defaultModel.setGaddTI1_4(Integer.parseInt(properties.getProperty("GaddStyle1_4", "2")));

        defaultModel.setGchartStyle2(Integer.parseInt(properties.getProperty("GchartStyle2", "2")));
        defaultModel.setGmainTI2_1(Integer.parseInt(properties.getProperty("GmainStyle2_1", "2")));
        defaultModel.setGmainTI2_2(Integer.parseInt(properties.getProperty("GmainStyle2_2", "2")));
        defaultModel.setGmainTI2_3(Integer.parseInt(properties.getProperty("GmainStyle2_3", "2")));
        defaultModel.setGaddTI2_1(Integer.parseInt(properties.getProperty("GaddStyle2_1", "2")));
        defaultModel.setGaddTI2_2(Integer.parseInt(properties.getProperty("GaddStyle2_2", "2")));
        defaultModel.setGaddTI2_3(Integer.parseInt(properties.getProperty("GaddStyle2_3", "2")));
        defaultModel.setGaddTI2_4(Integer.parseInt(properties.getProperty("GaddStyle2_4", "2")));

        defaultModel.setGchartStyle3(Integer.parseInt(properties.getProperty("GchartStyle3", "2")));
        defaultModel.setGmainTI3_1(Integer.parseInt(properties.getProperty("GmainStyle3_1", "2")));
        defaultModel.setGmainTI3_2(Integer.parseInt(properties.getProperty("GmainStyle3_2", "2")));
        defaultModel.setGmainTI3_3(Integer.parseInt(properties.getProperty("GmainStyle3_3", "2")));
        defaultModel.setGaddTI3_1(Integer.parseInt(properties.getProperty("GaddStyle3_1", "2")));
        defaultModel.setGaddTI3_2(Integer.parseInt(properties.getProperty("GaddStyle3_2", "2")));
        defaultModel.setGaddTI3_3(Integer.parseInt(properties.getProperty("GaddStyle3_3", "2")));
        defaultModel.setGaddTI3_4(Integer.parseInt(properties.getProperty("GaddStyle3_4", "2")));

        defaultModel.setGchartStyle4(Integer.parseInt(properties.getProperty("GchartStyle4", "2")));
        defaultModel.setGmainTI4_1(Integer.parseInt(properties.getProperty("GmainStyle4_1", "2")));
        defaultModel.setGmainTI4_2(Integer.parseInt(properties.getProperty("GmainStyle4_2", "2")));
        defaultModel.setGmainTI4_3(Integer.parseInt(properties.getProperty("GmainStyle4_3", "2")));
        defaultModel.setGaddTI4_1(Integer.parseInt(properties.getProperty("GaddStyle4_1", "2")));
        defaultModel.setGaddTI4_2(Integer.parseInt(properties.getProperty("GaddStyle4_2", "2")));
        defaultModel.setGaddTI4_3(Integer.parseInt(properties.getProperty("GaddStyle4_3", "2")));
        defaultModel.setGaddTI4_4(Integer.parseInt(properties.getProperty("GaddStyle4_4", "2")));

        defaultModel.setSmaMA(Integer.parseInt(properties.getProperty("SmaMA", "0")));
        defaultModel.setSma1(properties.getProperty("Sma1", "true").equals("true") ? true : false);
        defaultModel.setSma2(properties.getProperty("Sma2", "true").equals("true") ? true : false);
        defaultModel.setSma3(properties.getProperty("Sma3", "true").equals("true") ? true : false);
        defaultModel.setSma4(properties.getProperty("Sma4", "true").equals("true") ? true : false);
        defaultModel.setSma5(properties.getProperty("Sma5", "true").equals("true") ? true : false);
        
        defaultModel.setSmaMA1(properties.getProperty("SmaMA1", "10"));
        defaultModel.setSmaMA2(properties.getProperty("SmaMA2", "20"));
        defaultModel.setSmaMA3(properties.getProperty("SmaMA3", "50"));
        defaultModel.setSmaMA4(properties.getProperty("SmaMA4", "100"));
        defaultModel.setSmaMA5(properties.getProperty("SmaMA5", "250"));

        defaultModel.setBbintervals(properties.getProperty("Bbintervals", "20"));
        defaultModel.setBbstddev(properties.getProperty("Bbstddev", "2.00"));
        defaultModel.setBbwintervals(properties.getProperty("Bbwintervals", "20"));
        defaultModel.setBbwstddev(properties.getProperty("Bbwstddev", "2.00"));

        defaultModel.setSarAcc(properties.getProperty("SarAcc", "0.020"));
        defaultModel.setSarMaxAcc(properties.getProperty("SarMaxAcc", "0.20"));

        defaultModel.setEnvEMA(properties.getProperty("EnvEMA", "20"));
        defaultModel.setEnvEnvelopes(properties.getProperty("EnvEnvelopes", "5.00"));

        defaultModel.setDmiAddADXR(properties.getProperty("DmiAddADXR", "false").equals("true") ? true : false);
        defaultModel.setDmiIntervals(properties.getProperty("DmiIntervals", "14"));

        defaultModel.setMacd1(properties.getProperty("Macd1", "12"));
        defaultModel.setMacd2(properties.getProperty("Macd2", "26"));
        defaultModel.setMacdDiff(properties.getProperty("MacdDiff", "9"));

        defaultModel.setMtmIntervals(properties.getProperty("MtmIntervals", "10"));
        defaultModel.setRocIntervals(properties.getProperty("RocIntervals", "10"));
        defaultModel.setObvPrice(properties.getProperty("ObvPrice", "true").equals("true") ? true : false);

        defaultModel.setRsi1(properties.getProperty("Rsi1", "true").equals("true") ? true : false);
        defaultModel.setRsiAddSMA(properties.getProperty("RsiAddSMA", "true").equals("true") ? true : false);
        defaultModel.setRsiIntervals(properties.getProperty("RsiIntervals", "14"));
        defaultModel.setRsiSMA(properties.getProperty("RsiSMA", "5"));

        defaultModel.setRsi2(properties.getProperty("Rsi2", "false").equals("true") ? true : false);

        defaultModel.setRsiAddSMA2(properties.getProperty("RsiAddSMA2", "false").equals("true") ? true : false);
        defaultModel.setRsiIntervals2(properties.getProperty("RsiIntervals2", "9"));
        defaultModel.setRsiSMA2(properties.getProperty("RsiSMA2", "5"));

        defaultModel.setVolAddSMA(properties.getProperty("VolAddSMA", "true").equals("true") ? true : false);
        defaultModel.setVolSMA(properties.getProperty("VolSMA", "5"));

        defaultModel.setStcd(properties.getProperty("Stcd", "5"));
        defaultModel.setStck(properties.getProperty("Stck", "18"));
        defaultModel.setStcsd(properties.getProperty("Stcsd", "5"));
        defaultModel.setStcsk(properties.getProperty("Stcsk", "18"));
        // defaultModel.setStcType(properties.getProperty("StcType", "slow"));

        defaultModel.setWilliamAddSMA(properties.getProperty("WilliamAddSMA", "true").equals("true") ? true : false);
        defaultModel.setWilliamIntervals(properties.getProperty("WilliamIntervals", "15"));
        defaultModel.setWilliamSMA(properties.getProperty("WilliamSMA", "5"));

        defaultModel.setChartClose(properties.getProperty("ChartClose", "false").equals("true") ? true : false);
        defaultModel.setChartMax(properties.getProperty("ChartMax", "true").equals("true") ? true : false);
        defaultModel.setChartMin(properties.getProperty("ChartMin", "true").equals("true") ? true : false);
        defaultModel.setChartOpen(properties.getProperty("ChartOpen", "false").equals("true") ? true : false);
        defaultModel.setChartParalielLine(properties.getProperty("ChartParalielLine", "paralielTrandLine"));
        defaultModel.setChartState(properties.getProperty("ChartState", "enable"));
        defaultModel.setChartTreadLine(properties.getProperty("ChartTreadLine", "trandLine"));

        defaultModel.setLineTrend(properties.getProperty("LineTrend", "false").equals("true") ? true : false);
        defaultModel.setParallelSegment(properties.getProperty("ParallelSegment", "false").equals("true") ? true
                : false);

        defaultModel.setApproxStr(properties.getProperty("ApproximationStr", "31"));
        defaultModel.setBoldTILine(properties.getProperty("isBoldTILine", "false").equals("true") ? true
	                : false);
        
        defaultModel.setTv3ShowStyle(ResManager.getdefaultValue_TV3());
        
        configureChartColorConfigFromProperty(defaultModel.getDarkChartColorConfig(), "dark", properties);
        configureChartColorConfigFromProperty(defaultModel.getLightChartColorConfig(), "standard", properties);
    }

    private void configureChartColorConfigFromProperty(ChartColorConfig config, String namePrefix, Properties properties) {
        config.setPlotGradientFromColor(getColor(properties.getProperty(namePrefix + "." + "PlotGradientFromColor")));
        config.setPlotGradientToColor(getColor(properties.getProperty(namePrefix + "." + "PlotGradientToColor")));
        config.setAppHeaderBGColor(getColor(properties.getProperty(namePrefix + "." + "AppHeaderBG")));
        config.setAppBodyBGColor(getColor(properties.getProperty(namePrefix + "." + "AppBodyBG")));
        config.setAppToolbarBGColor(getColor(properties.getProperty(namePrefix + "." + "AppToolbarBG")));
        config.setAppNormalTextColor(getColor(properties.getProperty(namePrefix + "." + "NormalTextColor")));
        config
                .setChartInfoValueTextColor(getColor(properties.getProperty(namePrefix + "."
                        + "ChartInfoValueTextColor")));
        config.setTabbedBtnBG(getColor(properties.getProperty(namePrefix + "." + "TabbedBtnBG")));
        config.setTabbedBtnTextColor(getColor(properties.getProperty(namePrefix + "." + "TabbedBtnTextColor")));
        config.setTabbedBtnSelectTextColor(getColor(properties.getProperty(namePrefix + "."
                + "TabbedBtnSelectedTextColor")));
        config.setChartBGColor(getColor(properties.getProperty(namePrefix + "." + "ChartBG")));
        config.setGridlineLevel1Color(getColor(properties.getProperty(namePrefix + "." + "1LevelGridlineColor")));
        config.setGridlineLevel2Color(getColor(properties.getProperty(namePrefix + "." + "2LevelGridlineColor")));
        config
                .setGridlineLevel2TextColor(getColor(properties.getProperty(namePrefix + "."
                        + "2LevelGridlineTextColor")));
        config.setValueCursorColor(getColor(properties.getProperty(namePrefix + "." + "ValueCursorColor")));
        config.setDrawerArrowLineColor(getColor(properties.getProperty(namePrefix + "." + "Drawer.ArrowLineColor")));
        config.setDrawerLineColor(getColor(properties.getProperty(namePrefix + "." + "Drawer.LineColor")));
        config.setDrawerParallelLineColor(getColor(properties
                .getProperty(namePrefix + "." + "Drawer.ParallelLineColor")));
        config.setDrawerLevelLineColor(getColor(properties.getProperty(namePrefix + "." + "Drawer.LevelLineColor")));
        config.setDrawerTextColor(getColor(properties.getProperty(namePrefix + "." + "Drawer.TextItem")));
        config.setDrawerTextBgColor(getColor(properties.getProperty(namePrefix + "." + "Drawer.TextBG")));
        config.setShapeCandleUpperColor(getColor(properties.getProperty(namePrefix + "." + "Shape.CandleUpperColor")));
        config.setShapeCandleLowerColor(getColor(properties.getProperty(namePrefix + "." + "Shape.CandleLowerColor")));
        config.setShapeHighLowColor(getColor(properties.getProperty(namePrefix + "." + "Shape.HighLowColor")));
        config.setShapeLineColor(getColor(properties.getProperty(namePrefix + "." + "Shape.LineColor")));
        config.setShapeAreaColor(getColor(properties.getProperty(namePrefix + "." + "Shape.HillColor")));
        config.setTiSMA1Color(getColor(properties.getProperty(namePrefix + "." + "sma.ColorSma1")));
        config.setTiSMA2Color(getColor(properties.getProperty(namePrefix + "." + "sma.ColorSma2")));
        config.setTiSMA3Color(getColor(properties.getProperty(namePrefix + "." + "sma.ColorSma3")));
        config.setTiSMA4Color(getColor(properties.getProperty(namePrefix + "." + "sma.ColorSma4")));
        config.setTiSMA5Color(getColor(properties.getProperty(namePrefix + "." + "sma.ColorSma5")));
        
        if("dark".equalsIgnoreCase(namePrefix)) { 
	        config.setTiSMA1Color(new Color(255,0,245));
	        config.setTiSMA2Color(new Color(20,216,237));
	        config.setTiSMA3Color(new Color(101,243,101));
	        config.setTiSMA4Color(new Color(255,177,60));
	        config.setTiSMA5Color(new Color(227,199,255));
        }
        
        config.setTiBBLowerColor(getColor(properties.getProperty(namePrefix + "." + "bb.ColorLower")));
        config.setTiBBMiddleColor(getColor(properties.getProperty(namePrefix + "." + "bb.ColorMiddle")));
        config.setTiBBUpperColor(getColor(properties.getProperty(namePrefix + "." + "bb.ColorUpper")));
        config.setTiENVLowerColor(getColor(properties.getProperty(namePrefix + "." + "env.ColorLower")));
        config.setTiENVMiddleColor(getColor(properties.getProperty(namePrefix + "." + "env.ColorMiddle")));
        config.setTiENVUpperColor(getColor(properties.getProperty(namePrefix + "." + "env.ColorUpper")));
        config.setTiDMIDiPColor(getColor(properties.getProperty(namePrefix + "." + "dmi.ColorDI+")));
        config.setTiDMIDiNColor(getColor(properties.getProperty(namePrefix + "." + "dmi.ColorDI-")));
        config.setTiDMIAdxColor(getColor(properties.getProperty(namePrefix + "." + "dmi.ColorADX")));
        config.setTiDMIAdxrColor(getColor(properties.getProperty(namePrefix + "." + "dmi.ColorADXR")));
        config.setTiDMIDmiColor(getColor(properties.getProperty(namePrefix + "." + "dmi.ColorDMI")));
        config.setTiMACD1Color(getColor(properties.getProperty(namePrefix + "." + "macd.ColorMACD1")));
        config.setTiMACD2Color(getColor(properties.getProperty(namePrefix + "." + "macd.ColorMACD2")));
        config.setTiMACDDiffColor(getColor(properties.getProperty(namePrefix + "." + "macd.ColorDiff")));
        config.setTiMACDAboveDiffColor(getColor(properties.getProperty(namePrefix + "." + "macd.ColorAboveDiff")));
        config.setTiMACDBelowDiffColor(getColor(properties.getProperty(namePrefix + "." + "macd.ColorBelowDiff")));
        config.setTiMACDMacdColor(getColor(properties.getProperty(namePrefix + "." + "macd.ColorMACD")));

        config.setTiRSIRsiColor(getColor(properties.getProperty(namePrefix + "." + "rsi.ColorRSI")));
        config.setTiRSISma5Color(getColor(properties.getProperty(namePrefix + "." + "rsi.ColorSMA5")));
        config.setTiRSIRsiColor2(getColor(properties.getProperty(namePrefix + "." + "rsi.ColorRSI2")));
        config.setTiRSISma5Color2(getColor(properties.getProperty(namePrefix + "." + "rsi.ColorSMA52")));

        config.setTiWILLIAMRColor(getColor(properties.getProperty(namePrefix + "." + "william.ColorWilliamR")));
        config.setTiWILLIAMSma5Color(getColor(properties.getProperty(namePrefix + "." + "william.ColorSMA5")));

        config.setTiSTCSdColor(getColor(properties.getProperty(namePrefix + "." + "stc.ColorSD")));
        config.setTiSTCSkColor(getColor(properties.getProperty(namePrefix + "." + "stc.ColorSK")));
        config.setTiSTCSdColor2(getColor(properties.getProperty(namePrefix + "." + "stc.ColorSD2")));
        config.setTiSTCSkColor2(getColor(properties.getProperty(namePrefix + "." + "stc.ColorSK2")));
        config.setTiSTCStcColor(getColor(properties.getProperty(namePrefix + "." + "stc.ColorSTC")));
        config.setTiVOLVolColor(getColor(properties.getProperty(namePrefix + "." + "vol.ColorVOL")));
        config.setTiVOLInMainColor(getColor(properties.getProperty(namePrefix + "." + "vol.ColorVOLInMain")));
        config.setTiVOLAvg5Color(getColor(properties.getProperty(namePrefix + "." + "vol.ColorAvg5")));
        config.setTiVOLUpColor(getColor(properties.getProperty(namePrefix + "." + "vol.ColorUp")));
        config.setTiVOLDownColor(getColor(properties.getProperty(namePrefix + "." + "vol.ColorDown")));
        config.setTiSARSarColor(getColor(properties.getProperty(namePrefix + "." + "sar.ColorSAR")));
        config.setTiOBVObvColor(getColor(properties.getProperty(namePrefix + "." + "obv.ColorOBV")));
        config.setTiMOMMomColor(getColor(properties.getProperty(namePrefix + "." + "mom.ColorMOM")));
        config.setTiROCRocColor(getColor(properties.getProperty(namePrefix + "." + "roc.ColorROC")));
        config.setTiBWBwColor(getColor(properties.getProperty(namePrefix + "." + "bw.ColorBw")));
        config.setTiPBPbColor(getColor(properties.getProperty(namePrefix + "." + "pb.ColorPb")));
        config.setTiMOMAvgColor(getColor(properties.getProperty(namePrefix + "." + "mom.ColorAvg")));
        config.setTiROCAvgColor(getColor(properties.getProperty(namePrefix + "." + "roc.ColorAvg")));

        config.setLineMainColor(getColor(properties.getProperty(namePrefix + "." + "compare.ColorMain")));
        config.setLineOneColor(getColor(properties.getProperty(namePrefix + "." + "compare.ColorOne")));
        config.setLineTwoColor(getColor(properties.getProperty(namePrefix + "." + "compare.ColorTwo")));
        config.setLineThreeColor(getColor(properties.getProperty(namePrefix + "." + "compare.ColorThree")));
        config.setLineFourColor(getColor(properties.getProperty(namePrefix + "." + "compare.ColorFour")));
        config.setLineFiveColor(getColor(properties.getProperty(namePrefix + "." + "compare.ColorFive")));
        config.setLegendBgColor(getColor(properties.getProperty(namePrefix + "." + "legendBgColor")));
    }

    private void loadUITextConfig() {
        Properties properties = null;
        try {
            properties = readPropertiesFromFile("com/etnet/ui/chart/resource/ChartSet_TW.properties");
        } catch (Exception e) {
            System.out.println("Error:" + e.getMessage());
            e.printStackTrace();
        }
        Set<Object> keySet_TW = properties.keySet();
        for (Object key : keySet_TW) {
            uiText_Resource_TW.put((String) key, properties.getProperty((String) key));
        }

        try {
            properties = readPropertiesFromFile("com/etnet/ui/chart/resource/ChartSet_CN.properties");
        } catch (Exception e) {
            System.out.println("Error:" + e.getMessage());
            e.printStackTrace();
        }
        Set<Object> keySet_CN = properties.keySet();
        for (Object key : keySet_CN) {
            uiText_Resource_CN.put((String) key, properties.getProperty((String) key));
        }

        try {
            properties = readPropertiesFromFile("com/etnet/ui/chart/resource/ChartSet_EN.properties");
        } catch (Exception e) {
            System.out.println("Error:" + e.getMessage());
            e.printStackTrace();
        }
        Set<Object> keySet_EN = properties.keySet();
        for (Object key : keySet_EN) {
            uiText_Resource_EN.put((String) key, properties.getProperty((String) key));
        }
    }

    public static Properties readPropertiesFromFile(String propertiesFilePath) throws IOException {
        Properties properties = new Properties();
        InputStream in = Resource.class.getClassLoader().getResourceAsStream(propertiesFilePath);
        properties.load(in);
        try {
            in.close();
        } catch (IOException e) {
        }
        return properties;
    }

    private Color getColor(String colorStr) {
        int r = 0;
        int g = 0;
        int b = 0;
        if (colorStr != null) {
            String[] rgb = colorStr.split(",");
            if (rgb.length >= 3) {
                if (isInt(rgb[0])) {
                    r = Integer.parseInt(rgb[0]);
                }
                if (isInt(rgb[1])) {
                    g = Integer.parseInt(rgb[1]);
                }
                if (isInt(rgb[2])) {
                    b = Integer.parseInt(rgb[2]);
                }
            }
        }
        return new Color(r, g, b);
    }

    private boolean isInt(String str) {
        if (str != null && !str.equals("")) {
            Pattern pattern = Pattern.compile("^[-\\+]?[\\d]*$");
            return pattern.matcher(str).matches();
        }
        return false;
    }

    public String getResource(String obj) {
        if (ResManager.getLanguage() == ResManager.SC) {
            if (uiText_Resource_CN.containsKey(obj)) {
                return uiText_Resource_CN.get(obj);
            }
        } else if (ResManager.getLanguage() == ResManager.TC) {
            if (uiText_Resource_TW.containsKey(obj)) {
                return uiText_Resource_TW.get(obj);
            }
        } else if (ResManager.getLanguage() == ResManager.ENG) {
            if (uiText_Resource_EN.containsKey(obj)) {
                return uiText_Resource_EN.get(obj);
            }
        } else {
            if (uiText_Resource_TW.containsKey(obj)) {
                return uiText_Resource_TW.get(obj);
            }
        }
        return "";
    }

    public static void storeModelToCookie(DataModel model) {
        ChartCookieHelper.setValue(StaticConst.COOKIE_CHART_SCREEN, parseChartDataModelToString(model));
    }

    public static DataModel getConfigFromCookie(DataModel defaultModel) {
        String dataModelStr = ChartCookieHelper.getString(StaticConst.COOKIE_CHART_SCREEN);
        return parseStringToChartDataModel(dataModelStr, defaultModel);
    }

    public static DataModel getTVConfig(DataModel defaultModel) {
        String dataModelStr = ChartCookieHelper.getString(StaticConst.COOKIE_CHART_SCREEN);
        Map<String, String> keyStrValueMap = ChartCookieHelper.convertStrToStrMap(dataModelStr, "@", "_2");
        if (keyStrValueMap == null) {
            keyStrValueMap = new HashMap<String, String>();
        }
        return mergeCookiesAndDefaultConfig(defaultModel, keyStrValueMap);
    }

    public static String parseChartDataModelToString(DataModel model) {
        Map<String, String> result = new HashMap<String, String>();
        result.put("Gdata", ChartCookieHelper.parseString(model.getGdata()));
        result.put("Gchart", ChartCookieHelper.parseString(model.getGchart()));

        result.put("TIS1", parseChartConfigToString(model.getChartPanelConfig1()));
        result.put("TIS2", parseChartConfigToString(model.getChartPanelConfig2()));
        result.put("TIS3", parseChartConfigToString(model.getChartPanelConfig3()));
        result.put("TIS4", parseChartConfigToString(model.getChartPanelConfig4()));

        result.put("SmaMA", ChartCookieHelper.parseString(model.getSmaMA()));
        result.put("Sma1", ChartCookieHelper.parseString(model.isSma1()));
        result.put("Sma2", ChartCookieHelper.parseString(model.isSma2()));
        result.put("Sma3", ChartCookieHelper.parseString(model.isSma3()));
        result.put("Sma4", ChartCookieHelper.parseString(model.isSma4()));
        result.put("Sma5", ChartCookieHelper.parseString(model.isSma5()));
        result.put("SmaMA1", ChartCookieHelper.parseString(model.getSmaMA1()));
        result.put("SmaMA2", ChartCookieHelper.parseString(model.getSmaMA2()));
        result.put("SmaMA3", ChartCookieHelper.parseString(model.getSmaMA3()));
        result.put("SmaMA4", ChartCookieHelper.parseString(model.getSmaMA4()));
        result.put("SmaMA5", ChartCookieHelper.parseString(model.getSmaMA5()));

        result.put("Bbintervals", ChartCookieHelper.parseString(model.getBbintervals()));
        result.put("Bbstddev", ChartCookieHelper.parseString(model.getBbstddev()));
        result.put("Bbwintervals", ChartCookieHelper.parseString(model.getBbwintervals()));
        result.put("Bbwstddev", ChartCookieHelper.parseString(model.getBbwstddev()));

        result.put("SarAcc", ChartCookieHelper.parseString(model.getSarAcc()));
        result.put("SarMaxAcc", ChartCookieHelper.parseString(model.getSarMaxAcc()));

        result.put("EnvEMA", ChartCookieHelper.parseString(model.getEnvEMA()));
        result.put("EnvEnvelopes", ChartCookieHelper.parseString(model.getEnvEnvelopes()));

        result.put("DmiAddADXR", ChartCookieHelper.parseString(model.isDmiAddADXR()));
        result.put("DmiIntervals", ChartCookieHelper.parseString(model.getDmiIntervals()));

        result.put("Macd1", ChartCookieHelper.parseString(model.getMacd1()));
        result.put("Macd2", ChartCookieHelper.parseString(model.getMacd2()));
        result.put("MacdDiff", ChartCookieHelper.parseString(model.getMacdDiff()));

        result.put("MtmIntervals", ChartCookieHelper.parseString(model.getMtmIntervals()));
        result.put("RocIntervals", ChartCookieHelper.parseString(model.getRocIntervals()));
        result.put("ObvPrice", ChartCookieHelper.parseString(model.isObvPrice()));

        result.put("Rsi1", ChartCookieHelper.parseString(model.getRsi1()));
        result.put("RsiAddSMA", ChartCookieHelper.parseString(model.isRsiAddSMA()));
        result.put("RsiIntervals", ChartCookieHelper.parseString(model.getRsiIntervals()));
        result.put("RsiSMA", ChartCookieHelper.parseString(model.getRsiSMA()));


        result.put("Rsi2", ChartCookieHelper.parseString(model.getRsi2()));
        result.put("RsiAddSMA2", ChartCookieHelper.parseString(model.isRsiAddSMA2()));
        result.put("RsiIntervals2", ChartCookieHelper.parseString(model.getRsiIntervals2()));
        result.put("RsiSMA2", ChartCookieHelper.parseString(model.getRsiSMA2()));


        result.put("Stcd", ChartCookieHelper.parseString(model.getStcd()));
        result.put("Stck", ChartCookieHelper.parseString(model.getStck()));
        result.put("Stcsd", ChartCookieHelper.parseString(model.getStcsd()));
        result.put("Stcsk", ChartCookieHelper.parseString(model.getStcsk()));
        // result.put("StcType", ChartCookieHelper.parseString(model.getStcType()));

        result.put("WlmAddSMA", ChartCookieHelper.parseString(model.isWilliamAddSMA()));
        result.put("WlmIntervals", ChartCookieHelper.parseString(model.getWilliamIntervals()));
        result.put("WlmSMA", ChartCookieHelper.parseString(model.getWilliamSMA()));

        result.put("VolAddSMA", ChartCookieHelper.parseString(model.isVolAddSMA()));
        result.put("VolSMA", ChartCookieHelper.parseString(model.getVolSMA()));

        result.put("DrAC", ChartCookieHelper.parseString(model.isChartClose()));
        result.put("DrAH", ChartCookieHelper.parseString(model.isChartMax()));
        result.put("DrAL", ChartCookieHelper.parseString(model.isChartMin()));
        result.put("DrAO", ChartCookieHelper.parseString(model.isChartOpen()));
        result.put("DrPl", ChartCookieHelper.parseString(model.getChartParalielLine()));
        result.put("ChartState", ChartCookieHelper.parseString(model.getChartState()));
        result.put("DrTl", ChartCookieHelper.parseString(model.getChartTreadLine()));

        result.put("ThmU", ChartCookieHelper.parseString(model.getChartColorTheme()));
        result.put("ThmL", parseChartColorConfigToString(model.getLightChartColorConfig()));
        result.put("ThmD", parseChartColorConfigToString(model.getDarkChartColorConfig()));

        result.put("lineTS", ChartCookieHelper.parseString(model.isLineTrend()));
        result.put("parallelST", ChartCookieHelper.parseString(model.isParallelSegment()));
        result.put("chartApprox", ChartCookieHelper.parseString(model.getApproxStr()));

        result.put("TodayOnly_4TVB", ChartCookieHelper.parseString(model.isTodayOnly_4TVB()));
        result.put("LargeFontOnRangeAxis_4TVB", ChartCookieHelper.parseString(model.isLargeFontOnRangeAxis_4TVB()));

        result.put("isBoldTILine", ChartCookieHelper.parseString(model.isBoldTILine()));
        result.put("TV3_ShowStyle", ChartCookieHelper.parseString(model.getTv3ShowStyle()));
        
        return ChartCookieHelper.convertStrMapToStr(result, "@", "_2");
    }

    public static DataModel parseStringToChartDataModel(String str, DataModel defaultModel) {
        Map<String, String> keyStrValueMap = ChartCookieHelper.convertStrToStrMap(str, "@", "_2");
        if (keyStrValueMap == null) {
            return defaultModel;
        }
        DataModel result = mergeCookiesAndDefaultConfig(defaultModel, keyStrValueMap);
        return result;
    }

    private static DataModel mergeCookiesAndDefaultConfig(DataModel defaultModel, Map<String, String> keyStrValueMap) {
        DataModel result = new DataModel();
        result.setTv3ShowStyle(defaultModel.getTv3ShowStyle());
        result.setGdata(ChartCookieHelper.getString("Gdata", keyStrValueMap, defaultModel.getGdata()));
        result.setGchart(ChartCookieHelper.getInt("Gchart", keyStrValueMap, defaultModel.getGchart()));

        String chartConfig1Str = ChartCookieHelper.getString("TIS1", keyStrValueMap, null);
        if (ChartCookieHelper.isEmpty(chartConfig1Str)) {
            result.setChartPanelConfig1(defaultModel.getChartPanelConfig1());
        } else {
            result.setChartPanelConfig1(parseStringToChartConfig(chartConfig1Str));
        }
        String chartConfig2Str = ChartCookieHelper.getString("TIS2", keyStrValueMap, null);
        if (ChartCookieHelper.isEmpty(chartConfig2Str)) {
            result.setChartPanelConfig2(defaultModel.getChartPanelConfig2());
        } else {
            result.setChartPanelConfig2(parseStringToChartConfig(chartConfig2Str));
        }
        String chartConfig3Str = ChartCookieHelper.getString("TIS3", keyStrValueMap, null);
        if (ChartCookieHelper.isEmpty(chartConfig3Str)) {
            result.setChartPanelConfig3(((DataModel) defaultModel).getChartPanelConfig3());
        } else {
            result.setChartPanelConfig3(parseStringToChartConfig(chartConfig3Str));
        }
        String chartConfig4Str = ChartCookieHelper.getString("TIS4", keyStrValueMap, null);
        if (ChartCookieHelper.isEmpty(chartConfig4Str)) {
            result.setChartPanelConfig4(((DataModel) defaultModel).getChartPanelConfig4());
        } else {
            result.setChartPanelConfig4(parseStringToChartConfig(chartConfig4Str));
        }

        result.setSmaMA(ChartCookieHelper.getInt("SmaMA", keyStrValueMap, defaultModel.getSmaMA()));
        result.setSma1(ChartCookieHelper.getBoolean("Sma1", keyStrValueMap, defaultModel.isSma1()));
        result.setSma2(ChartCookieHelper.getBoolean("Sma2", keyStrValueMap, defaultModel.isSma2()));
        result.setSma3(ChartCookieHelper.getBoolean("Sma3", keyStrValueMap, defaultModel.isSma3()));
        result.setSma4(ChartCookieHelper.getBoolean("Sma4", keyStrValueMap, defaultModel.isSma4()));
        result.setSma5(ChartCookieHelper.getBoolean("Sma5", keyStrValueMap, defaultModel.isSma5()));
        result.setSmaMA1(ChartCookieHelper.getString("SmaMA1", keyStrValueMap, defaultModel.getSmaMA1()));
        result.setSmaMA2(ChartCookieHelper.getString("SmaMA2", keyStrValueMap, defaultModel.getSmaMA2()));
        result.setSmaMA3(ChartCookieHelper.getString("SmaMA3", keyStrValueMap, defaultModel.getSmaMA3()));
        result.setSmaMA4(ChartCookieHelper.getString("SmaMA4", keyStrValueMap, defaultModel.getSmaMA4()));
        result.setSmaMA5(ChartCookieHelper.getString("SmaMA5", keyStrValueMap, defaultModel.getSmaMA5()));

        result
                .setBbintervals(ChartCookieHelper.getString("Bbintervals", keyStrValueMap, defaultModel
                        .getBbintervals()));
        result.setBbstddev(ChartCookieHelper.getString("Bbstddev", keyStrValueMap, defaultModel.getBbstddev()));
        result.setBbwintervals(ChartCookieHelper.getString("Bbwintervals", keyStrValueMap, defaultModel
                .getBbwintervals()));
        result.setBbwstddev(ChartCookieHelper.getString("Bbwstddev", keyStrValueMap, defaultModel.getBbwstddev()));

        result.setSarAcc(ChartCookieHelper.getString("SarAcc", keyStrValueMap, defaultModel.getSarAcc()));
        result.setSarMaxAcc(ChartCookieHelper.getString("SarMaxAcc", keyStrValueMap, defaultModel.getSarMaxAcc()));

        result.setEnvEMA(ChartCookieHelper.getString("EnvEMA", keyStrValueMap, defaultModel.getEnvEMA()));
        result.setEnvEnvelopes(ChartCookieHelper.getString("EnvEnvelopes", keyStrValueMap, defaultModel
                .getEnvEnvelopes()));

        result.setDmiAddADXR(ChartCookieHelper.getBoolean("DmiAddADXR", keyStrValueMap, defaultModel.isDmiAddADXR()));
        result.setDmiIntervals(ChartCookieHelper.getString("DmiIntervals", keyStrValueMap, defaultModel
                .getDmiIntervals()));

        result.setMacd1(ChartCookieHelper.getString("Macd1", keyStrValueMap, defaultModel.getMacd1()));
        result.setMacd2(ChartCookieHelper.getString("Macd2", keyStrValueMap, defaultModel.getMacd2()));
        result.setMacdDiff(ChartCookieHelper.getString("MacdDiff", keyStrValueMap, defaultModel.getMacdDiff()));

        result.setMtmIntervals(ChartCookieHelper.getString("MtmIntervals", keyStrValueMap, defaultModel
                .getMtmIntervals()));
        result.setRocIntervals(ChartCookieHelper.getString("RocIntervals", keyStrValueMap, defaultModel
                .getRocIntervals()));
        result.setObvPrice(ChartCookieHelper.getBoolean("ObvPrice", keyStrValueMap, defaultModel.isObvPrice()));

        result.setRsi1(ChartCookieHelper.getBoolean("Rsi1", keyStrValueMap, defaultModel.getRsi1()));
        result.setRsiAddSMA(ChartCookieHelper.getBoolean("RsiAddSMA", keyStrValueMap, defaultModel.isRsiAddSMA()));
        result.setRsiIntervals(ChartCookieHelper.getString("RsiIntervals", keyStrValueMap, defaultModel
                .getRsiIntervals()));
        result.setRsiSMA(ChartCookieHelper.getString("RsiSMA", keyStrValueMap, defaultModel.getRsiSMA()));

        result.setRsi2(ChartCookieHelper.getBoolean("Rsi2", keyStrValueMap, defaultModel.getRsi2()));
        result.setRsiAddSMA2(ChartCookieHelper.getBoolean("RsiAddSMA2", keyStrValueMap, defaultModel.isRsiAddSMA2()));
        result.setRsiIntervals2(ChartCookieHelper.getString("RsiIntervals2", keyStrValueMap, defaultModel
                .getRsiIntervals2()));
        result.setRsiSMA2(ChartCookieHelper.getString("RsiSMA2", keyStrValueMap, defaultModel.getRsiSMA2()));


        result.setStcd(ChartCookieHelper.getString("Stcd", keyStrValueMap, defaultModel.getStcd()));
        result.setStck(ChartCookieHelper.getString("Stck", keyStrValueMap, defaultModel.getStck()));
        result.setStcsd(ChartCookieHelper.getString("Stcsd", keyStrValueMap, defaultModel.getStcsd()));
        result.setStcsk(ChartCookieHelper.getString("Stcsk", keyStrValueMap, defaultModel.getStcsk()));
        // result.setStcType(ChartCookieHelper.getString("StcType", keyStrValueMap, defaultModel.getStcType()));

        result.setWilliamAddSMA(ChartCookieHelper.getBoolean("WlmAddSMA", keyStrValueMap, defaultModel
                .isWilliamAddSMA()));
        result.setWilliamIntervals(ChartCookieHelper.getString("WlmIntervals", keyStrValueMap, defaultModel
                .getWilliamIntervals()));
        result.setWilliamSMA(ChartCookieHelper.getString("WlmSMA", keyStrValueMap, defaultModel.getWilliamSMA()));

        result.setVolAddSMA(ChartCookieHelper.getBoolean("VolAddSMA", keyStrValueMap, defaultModel.isVolAddSMA()));
        result.setVolSMA(ChartCookieHelper.getString("VolSMA", keyStrValueMap, defaultModel.getVolSMA()));

        result.setChartClose(ChartCookieHelper.getBoolean("DrAC", keyStrValueMap, defaultModel.isChartClose()));
        result.setChartMax(ChartCookieHelper.getBoolean("DrAH", keyStrValueMap, defaultModel.isChartMax()));
        result.setChartMin(ChartCookieHelper.getBoolean("DrAL", keyStrValueMap, defaultModel.isChartMin()));
        result.setChartOpen(ChartCookieHelper.getBoolean("DrAO", keyStrValueMap, defaultModel.isChartOpen()));
        result.setChartParalielLine(ChartCookieHelper.getString("DrPl", keyStrValueMap, defaultModel
                .getChartParalielLine()));
        result.setChartState(ChartCookieHelper.getString("ChartState", keyStrValueMap, defaultModel.getChartState()));
        result.setChartTreadLine(ChartCookieHelper.getString("DrTl", keyStrValueMap, defaultModel.getChartTreadLine()));

        result.setChartColorTheme(ChartCookieHelper.getInt("ThmU", keyStrValueMap, defaultModel.getChartColorTheme()));
        result.getLightChartColorConfig().setValue(
                                                   parseStringToChartColorConfig(ChartCookieHelper
                                                           .getString("ThmL", keyStrValueMap, null), defaultModel
                                                           .getLightChartColorConfig()));
        result.getDarkChartColorConfig().setValue(
                                                  parseStringToChartColorConfig(ChartCookieHelper
                                                          .getString("ThmD", keyStrValueMap, null), defaultModel
                                                          .getDarkChartColorConfig()));

        result.setLineTrend(ChartCookieHelper.getBoolean("lineTS", keyStrValueMap, defaultModel.isLineTrend()));
        result.setParallelSegment(ChartCookieHelper.getBoolean("parallelST", keyStrValueMap, defaultModel
                .isParallelSegment()));
        result.setApproxStr(ChartCookieHelper.getString("chartApprox", keyStrValueMap, defaultModel.getApproxStr()));
        
        result.setLargeFontOnRangeAxis_4TVB(ChartCookieHelper.getBoolean("LargeFontOnRangeAxis_4TVB", keyStrValueMap, defaultModel.isLargeFontOnRangeAxis_4TVB()));
        result.setTodayOnly_4TVB(ChartCookieHelper.getBoolean("TodayOnly_4TVB", keyStrValueMap, defaultModel.isTodayOnly_4TVB()));

//        result.setLineTrend(ChartCookieHelper.getBoolean("isBoldTILine", keyStrValueMap, defaultModel.isBoldTILine()));
        
        result.setBoldTILine(ChartCookieHelper.getBoolean("isBoldTILine", keyStrValueMap, defaultModel.isBoldTILine()));
        result.setTv3ShowStyle(ChartCookieHelper.getInt("TV3_ShowStyle", keyStrValueMap, defaultModel.getTv3ShowStyle()));
        
        
        
        return result;
    }

    public static String parseChartConfigToString(DataModel.ETChartPanelConfig chartConfig) {
        Map<String, String> result = new HashMap<String, String>();
        result.put("s", ChartCookieHelper.parseString(chartConfig.getChartStyle()));
        result.put("m1", ChartCookieHelper.parseString(chartConfig.getMainTI1()));
        result.put("m2", ChartCookieHelper.parseString(chartConfig.getMainTI2()));
        result.put("m3", ChartCookieHelper.parseString(chartConfig.getMainTI3()));
        result.put("a1", ChartCookieHelper.parseString(chartConfig.getAddTI1()));
        result.put("a2", ChartCookieHelper.parseString(chartConfig.getAddTI2()));
        result.put("a3", ChartCookieHelper.parseString(chartConfig.getAddTI3()));
        result.put("a4", ChartCookieHelper.parseString(chartConfig.getAddTI4()));
        return ChartCookieHelper.convertStrMapToStr(result, "@", "_3");
    }

    public static DataModel.ETChartPanelConfig parseStringToChartConfig(String str) {
        Map<String, String> keyStrValueMap = ChartCookieHelper.convertStrToStrMap(str, "@", "_3");
        DataModel.ETChartPanelConfig result = new DataModel.ETChartPanelConfig();
        Integer value = ChartCookieHelper.parseInteger(keyStrValueMap.get("s"));
        if (value != null) {
            result.setChartStyle(value);
        }
        value = ChartCookieHelper.parseInteger(keyStrValueMap.get("m1"));
        if (value != null) {
            result.setMainTI1(value);
        }
        value = ChartCookieHelper.parseInteger(keyStrValueMap.get("m2"));
        if (value != null) {
            result.setMainTI2(value);
        }
        value = ChartCookieHelper.parseInteger(keyStrValueMap.get("m3"));
        if (value != null) {
            result.setMainTI3(value);
        }
        value = ChartCookieHelper.parseInteger(keyStrValueMap.get("a1"));
        if (value != null) {
            result.setAddTI1(value);
        }
        value = ChartCookieHelper.parseInteger(keyStrValueMap.get("a2"));
        if (value != null) {
            result.setAddTI2(value);
        }
        value = ChartCookieHelper.parseInteger(keyStrValueMap.get("a3"));
        if (value != null) {
            result.setAddTI3(value);
        }
        value = ChartCookieHelper.parseInteger(keyStrValueMap.get("a4"));
        if (value != null) {
            result.setAddTI4(value);
        }
        return result;
    }

    public static String parseChartColorConfigToString(ChartColorConfig chartColorConfig) {
        Map<String, String> result = new HashMap<String, String>();
        // result.put("AppHBG", ChartCookieHelper.parseString(chartColorConfig.getAppHeaderBGColor()));
        // result.put("AppBBG", ChartCookieHelper.parseString(chartColorConfig.getAppBodyBGColor()));
        // result.put("AppTbBG", ChartCookieHelper.parseString(chartColorConfig.getAppToolbarBGColor()));
        // result.put("AppNT", ChartCookieHelper.parseString(chartColorConfig.getAppNormalTextColor()));
        // result.put("TbdBtnBG", ChartCookieHelper.parseString(chartColorConfig.getTabbedBtnBG()));
        // result.put("TbdBtnT", ChartCookieHelper.parseString(chartColorConfig.getTabbedBtnTextColor()));
        // result.put("TbdBtnST", ChartCookieHelper.parseString(chartColorConfig.getTabbedBtnSelectTextColor()));
        result.put("CBG", ChartCookieHelper.parseString(chartColorConfig.getChartBGColor()));
        // result.put("CIVTxt", ChartCookieHelper.parseString(chartColorConfig.getChartInfoValueTextColor()));
        // result.put("Gl1", ChartCookieHelper.parseString(chartColorConfig.getGridlineLevel1Color()));
        // result.put("Gl2", ChartCookieHelper.parseString(chartColorConfig.getGridlineLevel2Color()));
        result.put("SpClU", ChartCookieHelper.parseString(chartColorConfig.getShapeCandleUpperColor()));
        result.put("SpClL", ChartCookieHelper.parseString(chartColorConfig.getShapeCandleLowerColor()));
        result.put("SpHl", ChartCookieHelper.parseString(chartColorConfig.getShapeHighLowColor()));
        result.put("SpL", ChartCookieHelper.parseString(chartColorConfig.getShapeLineColor()));
        result.put("SpA", ChartCookieHelper.parseString(chartColorConfig.getShapeAreaColor()));
        result.put("DrTxt", ChartCookieHelper.parseString(chartColorConfig.getDrawerTextColor()));
        result.put("DrTxtBg", ChartCookieHelper.parseString(chartColorConfig.getDrawerTextBgColor()));
        result.put("DrL", ChartCookieHelper.parseString(chartColorConfig.getDrawerLineColor()));
        result.put("DrAL", ChartCookieHelper.parseString(chartColorConfig.getDrawerArrowLineColor()));
        result.put("DrPL", ChartCookieHelper.parseString(chartColorConfig.getDrawerParallelLineColor()));
        result.put("DrHO", ChartCookieHelper.parseString(chartColorConfig.getDrawerLevelLineColor()));

        result.put("TSMA1", ChartCookieHelper.parseString(chartColorConfig.getTiSMA1Color()));
        result.put("TSMA2", ChartCookieHelper.parseString(chartColorConfig.getTiSMA2Color()));
        result.put("TSMA3", ChartCookieHelper.parseString(chartColorConfig.getTiSMA3Color()));
        result.put("TSMA4", ChartCookieHelper.parseString(chartColorConfig.getTiSMA4Color()));
        result.put("TSMA5", ChartCookieHelper.parseString(chartColorConfig.getTiSMA5Color()));
        result.put("TBBU", ChartCookieHelper.parseString(chartColorConfig.getTiBBUpperColor()));
        result.put("TBBM", ChartCookieHelper.parseString(chartColorConfig.getTiBBMiddleColor()));
        result.put("TBBL", ChartCookieHelper.parseString(chartColorConfig.getTiBBLowerColor()));
        result.put("TENVU", ChartCookieHelper.parseString(chartColorConfig.getTiENVUpperColor()));
        result.put("TENVM", ChartCookieHelper.parseString(chartColorConfig.getTiENVMiddleColor()));
        result.put("TENVL", ChartCookieHelper.parseString(chartColorConfig.getTiENVLowerColor()));
        result.put("TDMIDiP", ChartCookieHelper.parseString(chartColorConfig.getTiDMIDiPColor()));
        result.put("TDMIDiN", ChartCookieHelper.parseString(chartColorConfig.getTiDMIDiNColor()));
        result.put("TDMIAdx", ChartCookieHelper.parseString(chartColorConfig.getTiDMIAdxColor()));
        result.put("TDMIAdxr", ChartCookieHelper.parseString(chartColorConfig.getTiDMIAdxrColor()));
        result.put("TDMI", ChartCookieHelper.parseString(chartColorConfig.getTiDMIDmiColor()));
        result.put("TMACD1", ChartCookieHelper.parseString(chartColorConfig.getTiMACD1Color()));
        result.put("TMACD2", ChartCookieHelper.parseString(chartColorConfig.getTiMACD2Color()));
        result.put("TMACDD", ChartCookieHelper.parseString(chartColorConfig.getTiMACDDiffColor()));
        result.put("TMACDAD", ChartCookieHelper.parseString(chartColorConfig.getTiMACDAboveDiffColor()));
        result.put("TMACDBD", ChartCookieHelper.parseString(chartColorConfig.getTiMACDBelowDiffColor()));
        result.put("TMACD", ChartCookieHelper.parseString(chartColorConfig.getTiMACDMacdColor()));

        result.put("TRSI", ChartCookieHelper.parseString(chartColorConfig.getTiRSIRsiColor()));
        result.put("TRSISma5", ChartCookieHelper.parseString(chartColorConfig.getTiRSISma5Color()));
        result.put("TRSI2", ChartCookieHelper.parseString(chartColorConfig.getTiRSIRsiColor2()));
        result.put("TRSISma52", ChartCookieHelper.parseString(chartColorConfig.getTiRSISma5Color2()));

        result.put("TWLMR", ChartCookieHelper.parseString(chartColorConfig.getTiWILLIAMRColor()));
        result.put("TWLMSma5", ChartCookieHelper.parseString(chartColorConfig.getTiWILLIAMSma5Color()));

        result.put("TSTCSk", ChartCookieHelper.parseString(chartColorConfig.getTiSTCSkColor()));
        result.put("TSTCSd", ChartCookieHelper.parseString(chartColorConfig.getTiSTCSdColor()));
        result.put("TSTCSk2", ChartCookieHelper.parseString(chartColorConfig.getTiSTCSkColor2()));
        result.put("TSTCSd2", ChartCookieHelper.parseString(chartColorConfig.getTiSTCSdColor2()));
        result.put("TSTCstc", ChartCookieHelper.parseString(chartColorConfig.getTiSTCstcColor()));

        // result.put("TVOLU", ChartCookieHelper.parseString(chartColorConfig.getTiVOLUpColor()));
        // result.put("TVOLD", ChartCookieHelper.parseString(chartColorConfig.getTiVOLDownColor()));
        result.put("TVOLAvg5", ChartCookieHelper.parseString(chartColorConfig.getTiVOLAvg5Color()));
        result.put("TVOLInMain", ChartCookieHelper.parseString(chartColorConfig.getTiVOLInMainColor()));
        result.put("TSARSar", ChartCookieHelper.parseString(chartColorConfig.getTiSARSarColor()));
        result.put("TOBV", ChartCookieHelper.parseString(chartColorConfig.getTiOBVObvColor()));
        result.put("TMOM", ChartCookieHelper.parseString(chartColorConfig.getTiMOMMomColor()));
        result.put("TMOMAvg", ChartCookieHelper.parseString(chartColorConfig.getTiMOMAvgColor()));
        result.put("TROC", ChartCookieHelper.parseString(chartColorConfig.getTiROCRocColor()));
        result.put("TROCAvg", ChartCookieHelper.parseString(chartColorConfig.getTiROCAvgColor()));
        result.put("TBW", ChartCookieHelper.parseString(chartColorConfig.getTiBWBwColor()));
        result.put("TPB", ChartCookieHelper.parseString(chartColorConfig.getTiPBPbColor()));
        
        result.put("BgF", ChartCookieHelper.parseString(chartColorConfig.getPlotGradientFromColor()));
        result.put("BgT", ChartCookieHelper.parseString(chartColorConfig.getPlotGradientToColor()));
        
        return ChartCookieHelper.convertStrMapToStr(result, "@", "_3");
    }

    public static ChartColorConfig parseStringToChartColorConfig(String str, ChartColorConfig defaultConfig) {
        Map<String, String> keyStrValueMap = ChartCookieHelper.convertStrToStrMap(str, "@", "_3");
        if (keyStrValueMap == null) {
            return defaultConfig;
        }
        ChartColorConfig result = new ChartColorConfig();
        result.setValue(defaultConfig);
        Color color = null;
        // color = ChartCookieHelper.parseColor(keyStrValueMap.get("AppHBG"));
        // result.setAppHeaderBGColor(color != null ? color : defaultConfig.getAppHeaderBGColor());
        // color = ChartCookieHelper.parseColor(keyStrValueMap.get("AppBBG"));
        // result.setAppBodyBGColor(color != null ? color : defaultConfig.getAppBodyBGColor());
        // color = ChartCookieHelper.parseColor(keyStrValueMap.get("AppTbBG"));
        // result.setAppToolbarBGColor(color != null ? color : defaultConfig.getAppToolbarBGColor());
        // color = ChartCookieHelper.parseColor(keyStrValueMap.get("AppNT"));
        // result.setAppNormalTextColor(color != null ? color : defaultConfig.getAppNormalTextColor());
        // color = ChartCookieHelper.parseColor(keyStrValueMap.get("TbdBtnBG"));
        // result.setTabbedBtnBG(color != null ? color : defaultConfig.getTabbedBtnBG());
        // color = ChartCookieHelper.parseColor(keyStrValueMap.get("TbdBtnT"));
        // result.setTabbedBtnTextColor(color != null ? color : defaultConfig.getTabbedBtnTextColor());
        // color = ChartCookieHelper.parseColor(keyStrValueMap.get("TbdBtnST"));
        // result.setTabbedBtnSelectTextColor(color != null ? color : defaultConfig.getTabbedBtnSelectTextColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("CBG"));
        result.setChartBGColor(color != null ? color : defaultConfig.getChartBGColor());
        // color = ChartCookieHelper.parseColor(keyStrValueMap.get("CIVTxt"));
        // result.setChartInfoValueTextColor(color != null ? color : defaultConfig.getChartInfoValueTextColor());
        // color = ChartCookieHelper.parseColor(keyStrValueMap.get("Gl1"));
        // result.setGridlineLevel1Color(color != null ? color : defaultConfig.getGridlineLevel1Color());
        // color = ChartCookieHelper.parseColor(keyStrValueMap.get("Gl2"));
        // result.setGridlineLevel2Color(color != null ? color : defaultConfig.getGridlineLevel2Color());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("SpClU"));
        result.setShapeCandleUpperColor(color != null ? color : defaultConfig.getShapeCandleUpperColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("SpClL"));
        result.setShapeCandleLowerColor(color != null ? color : defaultConfig.getShapeCandleLowerColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("SpHl"));
        result.setShapeHighLowColor(color != null ? color : defaultConfig.getShapeHighLowColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("SpL"));
        result.setShapeLineColor(color != null ? color : defaultConfig.getShapeLineColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("SpA"));
        result.setShapeAreaColor(color != null ? color : defaultConfig.getShapeAreaColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("DrTxt"));
        result.setDrawerTextColor(color != null ? color : defaultConfig.getDrawerTextColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("DrTxtBg"));
        result.setDrawerTextBgColor(color != null ? color : defaultConfig.getDrawerTextBgColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("DrL"));
        result.setDrawerLineColor(color != null ? color : defaultConfig.getDrawerLineColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("DrAL"));
        result.setDrawerArrowLineColor(color != null ? color : defaultConfig.getDrawerArrowLineColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("DrPL"));
        result.setDrawerParallelLineColor(color != null ? color : defaultConfig.getDrawerParallelLineColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("DrHO"));
        result.setDrawerLevelLineColor(color != null ? color : defaultConfig.getDrawerLevelLineColor());

        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TSMA1"));
        result.setTiSMA1Color(color != null ? color : defaultConfig.getTiSMA1Color());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TSMA2"));
        result.setTiSMA2Color(color != null ? color : defaultConfig.getTiSMA2Color());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TSMA3"));
        result.setTiSMA3Color(color != null ? color : defaultConfig.getTiSMA3Color());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TSMA4"));
        result.setTiSMA4Color(color != null ? color : defaultConfig.getTiSMA4Color());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TSMA5"));
        result.setTiSMA5Color(color != null ? color : defaultConfig.getTiSMA5Color());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TBBU"));
        result.setTiBBUpperColor(color != null ? color : defaultConfig.getTiBBUpperColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TBBM"));
        result.setTiBBMiddleColor(color != null ? color : defaultConfig.getTiBBMiddleColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TBBL"));
        result.setTiBBLowerColor(color != null ? color : defaultConfig.getTiBBLowerColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TENVU"));
        result.setTiENVUpperColor(color != null ? color : defaultConfig.getTiENVUpperColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TENVM"));
        result.setTiENVMiddleColor(color != null ? color : defaultConfig.getTiENVMiddleColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TENVL"));
        result.setTiENVLowerColor(color != null ? color : defaultConfig.getTiENVLowerColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TDMIDiP"));
        result.setTiDMIDiPColor(color != null ? color : defaultConfig.getTiDMIDiPColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TDMIDiN"));
        result.setTiDMIDiNColor(color != null ? color : defaultConfig.getTiDMIDiNColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TDMIAdx"));
        result.setTiDMIAdxColor(color != null ? color : defaultConfig.getTiDMIAdxColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TDMIAdxr"));
        result.setTiDMIAdxrColor(color != null ? color : defaultConfig.getTiDMIAdxrColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TDMI"));
        result.setTiDMIDmiColor(color != null ? color : defaultConfig.getTiDMIDmiColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TMACD1"));
        result.setTiMACD1Color(color != null ? color : defaultConfig.getTiMACD1Color());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TMACD2"));
        result.setTiMACD2Color(color != null ? color : defaultConfig.getTiMACD2Color());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TMACDD"));
        result.setTiMACDDiffColor(color != null ? color : defaultConfig.getTiMACDDiffColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TMACDAD"));
        result.setTiMACDAboveDiffColor(color != null ? color : defaultConfig.getTiMACDAboveDiffColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TMACDBD"));
        result.setTiMACDBelowDiffColor(color != null ? color : defaultConfig.getTiMACDBelowDiffColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TMACD"));
        result.setTiMACDMacdColor(color != null ? color : defaultConfig.getTiMACDMacdColor());

        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TRSI"));
        result.setTiRSIRsiColor(color != null ? color : defaultConfig.getTiRSIRsiColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TRSISma5"));
        result.setTiRSISma5Color(color != null ? color : defaultConfig.getTiRSISma5Color());

        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TRSI2"));
        result.setTiRSIRsiColor2(color != null ? color : defaultConfig.getTiRSIRsiColor2());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TRSISma52"));
        result.setTiRSISma5Color2(color != null ? color : defaultConfig.getTiRSISma5Color2());

        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TWLMR"));
        result.setTiWILLIAMRColor(color != null ? color : defaultConfig.getTiWILLIAMRColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TWLMSma5"));
        result.setTiWILLIAMSma5Color(color != null ? color : defaultConfig.getTiWILLIAMSma5Color());

        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TSTCSk"));
        result.setTiSTCSkColor(color != null ? color : defaultConfig.getTiSTCSkColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TSTCSd"));
        result.setTiSTCSdColor(color != null ? color : defaultConfig.getTiSTCSdColor());

        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TSTCSk2"));
        result.setTiSTCSkColor2(color != null ? color : defaultConfig.getTiSTCSkColor2());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TSTCSd2"));
        result.setTiSTCSdColor2(color != null ? color : defaultConfig.getTiSTCSdColor2());

        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TSTCstc"));
        result.setTiSTCstcColor(color != null ? color : defaultConfig.getTiSTCstcColor());
        // color = ChartCookieHelper.parseColor(keyStrValueMap.get("TVOLU"));
        // result.setTiVOLUpColor(color != null ? color : defaultConfig.getTiVOLUpColor());
        // color = ChartCookieHelper.parseColor(keyStrValueMap.get("TVOLD"));
        // result.setTiVOLDownColor(color != null ? color : defaultConfig.getTiVOLDownColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TVOLAvg5"));
        result.setTiVOLAvg5Color(color != null ? color : defaultConfig.getTiVOLAvg5Color());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TVOLInMain"));
        result.setTiVOLInMainColor(color != null ? color : defaultConfig.getTiVOLInMainColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TSARSar"));
        result.setTiSARSarColor(color != null ? color : defaultConfig.getTiSARSarColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TOBV"));
        result.setTiOBVObvColor(color != null ? color : defaultConfig.getTiOBVObvColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TMOM"));
        result.setTiMOMMomColor(color != null ? color : defaultConfig.getTiMOMMomColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TMOMAvg"));
        result.setTiMOMAvgColor(color != null ? color : defaultConfig.getTiMOMAvgColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TROC"));
        result.setTiROCRocColor(color != null ? color : defaultConfig.getTiROCRocColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TROCAvg"));
        result.setTiROCAvgColor(color != null ? color : defaultConfig.getTiROCAvgColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TBW"));
        result.setTiBWBwColor(color != null ? color : defaultConfig.getTiBWBwColor());
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("TPB"));
        result.setTiPBPbColor(color != null ? color : defaultConfig.getTiPBPbColor());
        
        color = ChartCookieHelper.parseColor(keyStrValueMap.get("BgF"));
        result.setPlotGradientFromColor(color != null ? color : defaultConfig.getPlotGradientFromColor());

        color = ChartCookieHelper.parseColor(keyStrValueMap.get("BgT"));
        result.setPlotGradientToColor(color != null ? color : defaultConfig.getPlotGradientToColor());
        
        return result;
    }

}
