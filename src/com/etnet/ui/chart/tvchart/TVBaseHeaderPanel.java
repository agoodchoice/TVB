package com.etnet.ui.chart.tvchart;

import java.awt.Color;
import java.awt.Font;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JLabel;
import javax.swing.JPanel;

import com.etnet.client.IQClient;
import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.chart.drawtools.ChartFileUtil;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;

public class TVBaseHeaderPanel extends IQPanel {
    private static final long serialVersionUID = 1L;
    public Font numFont;
    private List<String> fieldList;
    protected TVDataInfo dataInfo = new TVDataInfo();
    protected String code = "";
    public Color SHHeaderBgColor;
    public Color HKHeaderBgColor;
    public Color headerBgColor;
    protected IQLabel nominalLabel;
    protected IQLabel nominalLabel_pre;
    protected TVLabel codeLabel;
    protected IQLabel nameLabel;
    private Color upFgColor;
    private Color downFgColor;
    private Color textColor;
    private Color headerfgColor;
    protected boolean isHLState = true;
    private CodeType currCodeType = CodeType.STOCK;
    private ITVHeader headerInterface;
    private String displayCode;
    protected IQLabel changeLabel;
    protected IQLabel changePerLabel;
    protected JPanel changeLayoutPanel;
    public static String SINGLE_CHART = "SINGLE_CHART";
    public static String DUAL_CHART = "DUAL_CHART";
    private String headerType = SINGLE_CHART;

    public static boolean  isFristtimeWriteLog = true;
    
    public static String logfile = TVDynamicTabController.TVB_SAVE_BASE_PATH + "M_ChartFormatter.log2";
    
    
    private enum CodeType {
        STOCK, FUTURE, INDEX,FOREX
    }
    
    
    
    public static HashMap<String, Integer> deciMap_Forex = new HashMap<String, Integer>() {
    	{
    		put("FOREX.", 444);
    		put("FOREX.USD/HKD", 444);
    		put("FOREX.USD/CNY", 444);
    		put("FOREX.USD/CNH", 444);
    		put("FOREX.USD/JPY", 444);
    		put("FOREX.EUR/USD", 444);
    		put("FOREX.GBP/USD", 444);
    		put("FOREX.AUD/USD", 444);
    		put("FOREX.NZD/USD", 444);
    		put("FOREX.USD/CAD", 444);
    		put("FOREX.USD/CHF", 444);
    		put("FOREX.XAU/USD", 444);
    		put("FOREX.XPT/USD", 444);
    		put("FOREX.XAG/USD", 444);
    		put("FOREX.XPD/USD", 444);

    		put("!DJI", 222);
    		put("!SPX", 222);
    		put("PX1", 222);
    		put("DAX", 222);

    		put("DTRSYYC_USDT-1M", 332);
    		put("DTRSYYC_USDT-2Y", 332);
    		put("DTRSYYC_USDT-10Y", 332);
    		put("DTRSYYC_USDT-30Y", 332);
    	}
    };
    
    public static int getDecimal(String code) {
    	Integer deci = -1;
    	if(code.startsWith("FOREX.")) {
    		deci = 4;
    	}
    	return deci;
    }
    
    public static int getDecimal_Forex(String code) {
        boolean isForx = DataLoadScreen.isFOREX(code);
        Integer deci = 44;
        if(isForx) {
        	if(code != null && code.indexOf(".") >1) {
        		String preferCode = code.substring(0, code.indexOf("."));
        		Integer deci_temp = deciMap_Forex.get(preferCode);
            	if(deci_temp != null) {
            		deci = deci_temp;
            	}
        	}
        	
        	Integer deci_temp = deciMap_Forex.get(code);
        	if(deci_temp != null) {
        		deci = deci_temp;
        	}
        }
        
        return deci;
    }
    
    public void showAhPair(boolean isAhPair) {
    	
    }
    
    public TVBaseHeaderPanel(ITVHeader headerInterface, boolean isTV3_Mode) {
    	this.isTV_Mode3 = isTV3_Mode;
        this.headerInterface = headerInterface;
        this.screen = headerInterface.getScreen();
        initField();
        initBase();
        
    	String testchartlog = ResManager.getInstance().getSystemCfg("testchartlog");
    	if(testchartlog != null && testchartlog.length() > 0) {
    		logfile = TVDynamicTabController.TVB_SAVE_BASE_PATH + IQClient.USER + testchartlog+"_UI.log3";
    	}

    }
    
    public TVBaseHeaderPanel(ITVHeader headerInterface) {
    	this(headerInterface, false);
    }

    public void addField(String field) {
        if (field != null) {
            fieldList.add(field);
        }
    }
    
    public void changeLayoutForHighLow() {
        
    }

    public void setlayoutForHighLow(boolean isShowHighLow) {
    	
    }
    
    public void setHeaderType(String headerType) {
        this.headerType = headerType;
    }

    protected void initField() {
        fieldList = new ArrayList<String>();
        fieldList.add(ResManager.getFieldID("code"));
        fieldList.add(ResManager.getFieldID("nameTChi"));
        fieldList.add(ResManager.getFieldID("nameSChi"));
        fieldList.add(ResManager.getFieldID("nameEng"));
        fieldList.add(ResManager.getFieldID("nominal"));
        fieldList.add(ResManager.getFieldID("change"));
        fieldList.add(ResManager.getFieldID("perChange"));
        fieldList.add(ResManager.getFieldID("prefixGBName"));
    }

    public void requestTableData(String code, int codeType) { // only use to request data for header
        if (code.equals("")) {
            return;
        }
        
        this.clearData();
        this.currCodeType = codeType == 0 ? CodeType.STOCK : (codeType == 2 ? CodeType.INDEX : CodeType.FUTURE);
        if (StaticDataController.isAShareCode(code)) {
            this.code = Util.formatAShareCode(code);
        } else {
            this.code = code;
        }
        if (IndexFutureUtil.containDisplayCodeOrRealCode(Util.getDisCode(code))) {
            this.displayCode = IndexFutureUtil.realCode2DisplayCode(code);
            IndexFutStruct struct = IndexFutureUtil.displayCode2IndexFutStruct(displayCode);
            if (struct != null) {
                this.codeLabel.setText(displayCode);
                this.nameLabel.setText(struct.getName());
            }
        } else {
            this.displayCode = Util.formatCode(code);
            this.dataInfo.setCode(code);
        }
        screen.getCommandController().subscribeCode(this.code, fieldList, screen);
        
        // System.err.println("~~code="+ this.code +", fid=" + fieldList +",screen=" + screen.getClass().getSimpleName());
        
        
        this.setActive(true);
    }

    public void inactive() {
        screen.getCommandController().unSubscribeCode(code, fieldList, screen);
        this.setActive(false);
    }

    private void initBase() {
        initComponent();
    }

    protected void setHeaderColor(JPanel headerPanel, String code) {
    	if(!this.isTV_Mode3 ){
	        if (StaticDataController.isAShareCode(code)) {
	            headerPanel.setBackground(SHHeaderBgColor);
	        } else {
	            headerPanel.setBackground(HKHeaderBgColor);
	        }
    	}
    }

    public void noCanChangeCodeModel(boolean onCan) {
        nameLabel.setToolTipText(null);
    }

    private void initComponent() {
        nominalLabel = new IQLabel();
        nominalLabel_pre = new IQLabel();
        nominalLabel.setHorizontalAlignment(IQLabel.CENTER);
        nameLabel = new IQLabel() {
            private static final long serialVersionUID = 1L;

            @Override
            public void setFont(Font font) {
                String text = this.getText();
                if (text != null && !text.equals("")) {
                    Font chiFont = font;
                    // add by Kiki, If the string is too long, reduce the font size
                    for (int i = font.getSize(); i > 0; i--) {
                        chiFont = new Font(font.getFamily(), font.getStyle(), i);
                        int stringTotalWidth = this.getGraphics().getFontMetrics(chiFont).stringWidth(text);
                        if (stringTotalWidth < nameLabel.getWidth()) {
                            break;
                        }
                    }
                    super.setFont(chiFont);
                }
            }
        };
        codeLabel = new TVLabel();
        codeLabel.setHorizontalAlignment(IQLabel.CENTER);
        nameLabel.setHorizontalAlignment(IQLabel.CENTER);

        changeLabel = new IQLabel();
        changePerLabel = new IQLabel();

        changeLabel.setHorizontalAlignment(IQLabel.CENTER);
        changePerLabel.setHorizontalAlignment(IQLabel.CENTER);

        changeLayoutPanel = new JPanel();
    }

    public void changeInputLayout(boolean toInput) {
        changeLayoutPanel.revalidate();
        changeLayoutPanel.repaint();
    }

    public void changeSelectedCode(String newcode, IndexFutStruct istruct) {
        screen.getCommandController().unSubscribeCode(code, fieldList, screen);
        this.clearData();
        // request data for header
        this.requestTableData(newcode, istruct.getType());
        // request data for chart
        headerInterface.changeCode(newcode, istruct.getType(), istruct.getmonth());
    }

    public boolean isInputState() {
        return false;
    }

    public boolean isHLState() {
        return isHLState;
    }

    public void changeSecCode(String newCode) { // this method is called only by the class of TVBInputTextPanel
        if (Util.validateCode(newCode)) {
            screen.getCommandController().unSubscribeCode(code, fieldList, screen);
            this.clearData();
            this.requestTableData(newCode, 0); // 0 is stock
            headerInterface.changeCode(newCode, 0, 0);
        } else if (IndexFutureUtil.containDisplayCodeOrRealCode(newCode)) {
            IndexFutStruct struct = IndexFutureUtil.displayCode2IndexFutStruct(newCode);
            String realCode = IndexFutureUtil.getIndexFutRealCode(struct);
            if (realCode != null) {
                changeSelectedCode(realCode, struct);
            }
        }
    }

    public void setColor() {
        SHHeaderBgColor = ResManager.getColor("TVB.ASHeaderBgColor");
        HKHeaderBgColor = ResManager.getColor("TVB.HKHeaderBgColor");
        headerfgColor = ResManager.getColor("TVB_HeaderFgColor");
        
        upFgColor = ResManager.getColor(StaticConst.TVB_COLOR_UP);
        downFgColor = ResManager.getColor(StaticConst.TVB_COLOR_DOWN);
        
        if(this.isTV_Mode3) {
	        if(headerType.equals(SINGLE_CHART)) {
	            upFgColor = ResManager.getColor(StaticConst.TVB_COLOR_UP, ResManager.DARK_COLOR_STYLE);
	            downFgColor = ResManager.getColor(StaticConst.TVB_COLOR_DOWN, ResManager.DARK_COLOR_STYLE);
	        } else if(headerType.equals(DUAL_CHART)) {
	            upFgColor = ResManager.getColor(StaticConst.TVB_COLOR_UP, ResManager.SOFT_COLOR_STYLE);
	            downFgColor = ResManager.getColor(StaticConst.TVB_COLOR_DOWN, ResManager.SOFT_COLOR_STYLE);
	        }
        }
        
        textColor = ResManager.getColor("TVB_TextBlackColor");
        changeLayoutPanel.setBackground(ResManager.getColor("TVB_TableRowColor"));
        codeLabel.setForeground(headerfgColor);
        nameLabel.setForeground(headerfgColor);
        // Color textColor = ResManager.getColor("TVB_TextBlackColor");
        nominalLabel.setForeground(textColor);
        this.setBackground(ResManager.getColor("TVB_TableRowColor"));
        setLabelFgColor(dataInfo.getChange(), this.changeLabel);
        setLabelFgColor(dataInfo.getChangePer(), this.changePerLabel);
    }

    public void setText() {
        changeNameCodeText();
    }

    private void changeNameCodeText() {
        if (dataInfo.getName() != null && !dataInfo.getName().equals("")) {
            nameLabel.setText(dataInfo.getEventReminder() + dataInfo.getName());
        } else if (IndexFutureUtil.containDisplayCodeOrRealCode(displayCode)) {
            IndexFutStruct struct = IndexFutureUtil.displayCode2IndexFutStruct(displayCode);
            if (struct != null) {
                this.nameLabel.setText(struct.getName());
            }
        }
    }

    public void setFont() {
        Font chiFont = ResManager.getFont("TVBTableHeaderFont");
        Font numFont = ResManager.getFont("TVBTableNumFont");
        
        
        nominalLabel.setBaseFont(numFont);
        nameLabel.setBaseFont(chiFont);
        this.changeLabel.setBaseFont(numFont);
        this.changePerLabel.setBaseFont(numFont);

        this.codeLabel.setCodeTypeFont(chiFont);
        this.codeLabel.setTextFont(numFont);
    }

    @Override
    public void clearData() {
        this.dataInfo.clearData();
        this.changeLabel.setText("");
        this.changePerLabel.setText("");
        this.codeLabel.setText("");
        this.nameLabel.setText("");
        this.nominalLabel.setText("");
        this.nominalLabel_pre.setText("");
    }

    public void calc_change(QuoteStruct quoteStruct) {
    	if(DataLoadScreen.isFOREX(this.code)) {
    		String last_text = this.nominalLabel.getText();
    		String last_pre_text = this.nominalLabel_pre.getText();
    		if(last_text != null && last_pre_text != null 
    				&& last_text.length() > 0 && last_pre_text.length() > 0) {
    			last_text = last_text.replace(",", "");
    			last_pre_text = last_pre_text.replace(",", "");
    			
	    		double last_double = Double.parseDouble(last_text);
	    		double last_pre_double = Double.parseDouble(last_pre_text);
	    		double change = last_double - last_pre_double;
	    		double change_percent = 0;
	    		if(last_pre_double != 0) {
	    			change_percent = (last_double - last_pre_double) / last_pre_double * 100;
	    		}
	    		
	    		Map<String, Object> fieldValueMap = quoteStruct.getFieldValueMap();
	    		fieldValueMap.put(ResManager.getFieldID("change"), change);
	    		fieldValueMap.put(ResManager.getFieldID("perChange"), change_percent);
	    		
	    		
	    		int deci = getDecimal_Forex(code);
				String change_str =  Util.highAccuracyPercentFormat(change, (deci / 100) % 10);
				
				String change_precent_str =  Util.highAccuracyPercentFormat(change_percent, deci % 10);
				
	        	String last_str = last_text;
	        	String pre_last_str = last_pre_text;
	        	
				Date date = new Date();
				SimpleDateFormat sfd4Minuter_GMT8 = ETChartUtil.getDateFormat_GMT8("yyyyMdd-HH:mm:ss");
				String data_string = sfd4Minuter_GMT8.format(date);
				
				String logSting = data_string + "," + code + "," +  pre_last_str +   "," +  last_str  
						+  "," + change_str  + "," + change_precent_str;
				if(Parameters.isTestForxPrevLastPrice) {
					if(isFristtimeWriteLog ) {
						isFristtimeWriteLog = false;
						String logSting2 = "local time, code,  prev close, last, chg, %chg";
						ChartFileUtil.saveStringLog(logfile, logSting2, true);
					}
					ChartFileUtil.saveStringLog(logfile, logSting, true);
					// System.err.println(logSting);
				}
    		}
    	}
    }
    
    public void update(QuoteStruct quoteStruct) {
        if (Util.getDisCode(quoteStruct.getCode()).equals(Util.getDisCode(this.code))) {
            Map<String, Object> fieldValueMap = quoteStruct.getFieldValueMap();
            
           // System.err.println("--in update()-- fieldValueMap=" + fieldValueMap.keySet());
            
            
            Object temp = fieldValueMap.get(ResManager.getFieldID("code"));
            if (temp != null && Util.validateCode(Util.getDisCode(temp.toString()))) {
                this.dataInfo.setCode(temp.toString());
            }

            temp = fieldValueMap.get(ResManager.getFieldID("nameTChi"));
            if (temp != null) {
                this.dataInfo.setTcName((String) temp);
            }

            temp = fieldValueMap.get(ResManager.getFieldID("nameSChi"));
            if (temp != null) {
                this.dataInfo.setScName((String) temp);
            }

            temp = fieldValueMap.get(ResManager.getFieldID("nameEng"));
            if (temp != null) {
                this.dataInfo.setEnName((String) temp);
            }

            int deci = getDecimal();
            temp = fieldValueMap.get(ResManager.getFieldID("nominal"));
            if (temp != null && !temp.toString().equals("")) {
                this.dataInfo.setLast((Double) temp);
                if(DataLoadScreen.isFOREX(this.code)) {
                	deci = (getDecimal_Forex(this.code) / 100) % 10;
                }
                this.nominalLabel.setText(Util.highAccuracyPercentFormat(dataInfo.getLast(), deci));
            }

            temp = fieldValueMap.get(ResManager.getFieldID("D_Close")); // pre_last
            if (temp != null && !temp.toString().equals("")) {
                this.dataInfo.setLast((Double) temp);
                
                if(DataLoadScreen.isFOREX(this.code)) {
                	deci = (getDecimal_Forex(this.code) / 100) % 10;
                }
                
                this.nominalLabel_pre.setText(Util.highAccuracyPercentFormat(dataInfo.getLast(), deci));
            }
            
            if(DataLoadScreen.isFOREX(this.code)) {
            	this.calc_change(quoteStruct);
            }
            
            temp = fieldValueMap.get(ResManager.getFieldID("change"));
            if (temp != null && !temp.toString().equals("")) {
                this.dataInfo.setChange((Double) temp);
                if (headerType.equals(DUAL_CHART) && Math.abs(this.dataInfo.getChange()) >= 1000) {
                    deci = 1;
                } else if (this.currCodeType != CodeType.STOCK) {
                    deci = 2;
                }
                
                if(DataLoadScreen.isFOREX(this.code)) {
                	deci = (getDecimal_Forex(this.code) / 10) % 10;
                }
                
                this.changeLabel.setText(Util.highAccuracyPercentFormat(dataInfo.getChange() / 100, deci, true, false));
                setLabelFgColor(dataInfo.getChange(), this.changeLabel);
            }

 
            temp = fieldValueMap.get(ResManager.getFieldID("perChange"));
            if (temp != null && !temp.toString().equals("")) {
                this.dataInfo.setChangePer((Double) temp);
                deci = 2;
                if (this.currCodeType != CodeType.STOCK || Math.abs(dataInfo.getChangePer()) >= 10) {
                    deci = 2;
                    if (headerType.equals(DUAL_CHART) && Math.abs(this.dataInfo.getChangePer()) >= 100) {
                        deci = 1;
                    }
                }

                
                if(DataLoadScreen.isFOREX(this.code)) {
                	deci = getDecimal_Forex(this.code) % 10;
                }

              //  System.err.println("~~---dataInfo.getChangePer()=" + dataInfo.getChangePer()*100 + ",deci=" + deci);
                
                // deci = 4;	
                this.changePerLabel.setText(Util.highAccuracyPercentFormat(dataInfo.getChangePer() / 100, deci, true,
                                                                           true));
                setLabelFgColor(dataInfo.getChangePer(), this.changePerLabel);
            }

            temp = fieldValueMap.get(ResManager.getFieldID("prefixGBName"));
            if (temp != null) {
                this.dataInfo.setEventReminder((String) temp);
            }

            if (dataInfo.getCode() != null && !dataInfo.getCode().equals("")) {
                this.codeLabel.setText(Util.formatCode(Util.getDisCode(dataInfo.getCode())));
            }

            if (dataInfo.getName() != null && !dataInfo.getName().equals("")) {
                nameLabel.setText(dataInfo.getEventReminder() + dataInfo.getName());
            }
        }
    }

    protected int getDecimal() throws NumberFormatException {
        int deci = 3;
        if (this.code != null && this.code.startsWith("FOREX.")) {
            deci = 4;
        } else if (StaticDataController.isAShareCode(this.code) || this.currCodeType == CodeType.INDEX) {
            deci = 2;
        } else if (this.currCodeType == CodeType.FUTURE) {
            int index = this.code.lastIndexOf(".");
            String tempCode = this.code;
            if (index > 0) {
                tempCode = this.code.substring(0, index);
            }
            String tempDeci = StaticDataController.getDeci(tempCode);
            if (com.etnet.ui.formatter.Util.isInteger(tempDeci)) {
                deci = Integer.parseInt(tempDeci);
            }
        }
        return deci;
    }

    private void setLabelFgColor(Double value, JLabel label) {
        if (value != null) {
            if (value.doubleValue() > 0) {
                label.setForeground(upFgColor);
            } else if (value.doubleValue() < 0) {
                label.setForeground(downFgColor);
            } else {
                label.setForeground(textColor);
                if(this.isTV_Mode3 ) {
                	if(headerType.equals(DUAL_CHART)) {
                		label.setForeground(textColor);
                	} else {
                		label.setForeground(Color.white);
                	}
                }
            }
        } else {
            label.setForeground(textColor);
            // label.setForeground(headerfgColor);
            if(this.isTV_Mode3) {
            	label.setForeground(Color.white);
            }

        }
    }

    public void destory() {
        this.headerInterface = null;
        this.screen = null;
    }
}
