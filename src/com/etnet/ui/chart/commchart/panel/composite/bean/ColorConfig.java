package com.etnet.ui.chart.commchart.panel.composite.bean;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

import com.etnet.ui.ResManager;

public class ColorConfig {

    private Map<String, Color> lineColorMap = new HashMap<String, Color>();
    private boolean isTVB_Mode3 = false;
    
    public boolean isTVB_Mode3() {
    	return this.isTVB_Mode3;
    }
    
    public void setTVB_Mode3(boolean isTVB_Mode3) {
    	this.isTVB_Mode3 = isTVB_Mode3;
    	//this.initColor();
        if(this.isTVB_Mode3) {
	        lineColorMap.put("VUP", ResManager.getColor("ChartTi_VOL_Upper_Color_TV3"));
	        lineColorMap.put("VDOWN", ResManager.getColor("ChartTi_VOL_Down_Color_TV3"));
        } else {
	        lineColorMap.put("VUP", ResManager.getColor("ChartTi_VOL_Upper_Color"));
	        lineColorMap.put("VDOWN", ResManager.getColor("ChartTi_VOL_Down_Color"));
        }

//        lineColorMap.put("VUP", ResManager.getColor("ChartTi_VOL_Upper_Color"));
//        lineColorMap.put("VDOWN", ResManager.getColor("ChartTi_VOL_Down_Color"));

        
    }
    
    private Map<String, Map<String, Color>> tiLineColorMap = new HashMap<String, Map<String, Color>>();
    {
        initColor();
    }

    public void setTiLineColorMap(Map<String, Map<String, Color>> tiLineColorMap) {
        this.tiLineColorMap = tiLineColorMap;
    }

    private Color[] defaultLineColors = new Color[] { Color.blue, Color.red, Color.green, Color.orange, Color.black,
            Color.cyan, Color.magenta, Color.yellow };
    private Color mainChartVolColor = Color.gray;

    public void initColor() {
        tiLineColorMap.clear();
        tiLineColorMap.put("BB", lineColorMap);
        lineColorMap.put("UPPER", ResManager.getColor("ChartTi_BB_Upper_Color"));
        lineColorMap.put("MIDDLE", ResManager.getColor("ChartTi_BB_Middle_Color"));
        lineColorMap.put("LOWER", ResManager.getColor("ChartTi_BB_Lower_Color"));

        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("SMA", lineColorMap);
        lineColorMap.put("SMA1", ResManager.getColor("ChartTi_SMA1_Color"));
        lineColorMap.put("SMA2", ResManager.getColor("ChartTi_SMA2_Color"));
        lineColorMap.put("SMA3", ResManager.getColor("ChartTi_SMA3_Color"));
        lineColorMap.put("SMA4", ResManager.getColor("ChartTi_SMA4_Color"));

        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("DMI", lineColorMap);
        lineColorMap.put("ADX", ResManager.getColor("ChartTi_DMI_ADX_Color"));
        lineColorMap.put("+DI", ResManager.getColor("ChartTi_DMI_+DL_Color"));
        lineColorMap.put("-DI", ResManager.getColor("ChartTi_DMI_-DL_Color"));

        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("MACD", lineColorMap);
        lineColorMap.put("ZERO", ResManager.getColor("ChartTi_MACD_ZeroLine_Color"));
        lineColorMap.put("MACD1", ResManager.getColor("ChartTi_MACD1_Color"));
        lineColorMap.put("MACD2", ResManager.getColor("ChartTi_MACD2_Color"));
        lineColorMap.put("MABOVE", ResManager.getColor("ChartTi_MACD_Over_Color"));
        lineColorMap.put("MBELOW", ResManager.getColor("ChartTi_MACD_Below_Color"));
        lineColorMap.put("DIFF", ResManager.getColor("ChartTi_MACD_Diff_Color"));

        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("RSI", lineColorMap);
        lineColorMap.put("RSI", ResManager.getColor("ChartTi_RSI_Color"));
        lineColorMap.put("RSMA", ResManager.getColor("ChartTi_RSI_SMA_Color"));
        lineColorMap.put("RSI2", new Color(255, 153, 0));
        lineColorMap.put("RSMA2", new Color(102, 153, 0));

        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("STC2", lineColorMap);
        lineColorMap.put("%SK", ResManager.getColor("ChartTi_STC_SK_Color"));
        lineColorMap.put("%SD", ResManager.getColor("ChartTi_STC_SD_Color"));

        lineColorMap = new HashMap<String, Color>();
        tiLineColorMap.put("VOL", lineColorMap);
        lineColorMap.put("VOL", ResManager.getColor("ChartTi_VOL_Color"));
        lineColorMap.put("VAVG", ResManager.getColor("ChartTi_VOL_5SMA_Color"));
        
        lineColorMap.put("VUP", ResManager.getColor("ChartTi_VOL_Upper_Color"));
        lineColorMap.put("VDOWN", ResManager.getColor("ChartTi_VOL_Down_Color"));
        

    }

    public Color getMainVolColor() {
        return mainChartVolColor;
    }

    public void setMainChartVolColor(Color mainChartVolColor) {
        this.mainChartVolColor = mainChartVolColor;
    }

    public Color getColor(String tiName, String lineName) {
        Map<String, Color> lineColorMap = tiLineColorMap.get(tiName.toUpperCase());
        if (lineColorMap == null) {
            lineColorMap = new HashMap<String, Color>();
            tiLineColorMap.put(tiName, lineColorMap);
        }
        if (!lineColorMap.containsKey(lineName.toUpperCase())) {
            lineColorMap.put(lineName.toUpperCase(), defaultLineColors[lineColorMap.size()]);
        }
        return lineColorMap.get(lineName.toUpperCase());
    }
}
