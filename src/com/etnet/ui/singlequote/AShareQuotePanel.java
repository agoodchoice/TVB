package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;

import com.etnet.network.Sender;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.fieldstruct.LimitUDStruct;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.struct.fieldstruct.chartstruct.Sma4SinglQuotation;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.SingleChartPanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTranQueue;
import com.etnet.ui.componets.ImagePanel;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;
import com.etnet.ui.translog.Util;
import javax.swing.JLabel;


/**
 * This panel display A Share quote info.
 * 
 * @author IQ team
 */
public class AShareQuotePanel extends IQPanel {
    private JPanel leftPanel;
    private JPanel headPanel;
    private JPanel chartPanel;
    private IQLabel bidTitle;
    private IQLabel askTitle;
    private IQLabel bidPrice;
    private IQLabel askPrice;
    private IQTranQueue tranQueue;

    /* name-labels */
    private IQLabel lastPriceName;
    private IQLabel chgName;
    private IQLabel percentChgName;
    private JSeparator nameSplitLine_01;
    private IQLabel openName;
    private IQLabel highName;
    private IQLabel lowName;
    private IQLabel closeName;
    private IQLabel sharesName;
    private IQLabel turnoverName;
    private JSeparator nameSplitLine_02;
    private IQLabel PE_Name;
    private IQLabel percentYieldName;
    private IQLabel percentPremiumName;
    private IQLabel perPrem5DayName;
    private IQLabel upLimitName;
    private IQLabel downLimitName;
    private IQLabel avg_5_name;
    private IQLabel avg_10_name;
    private IQLabel avg_20_name;

    /* value-labels */
    private ExNominalLabel lastPriceValue;
    private IQLabel chgValue;
    private IQLabel percentChgValue;
    private JSeparator valueSplitLine_01;
    private IQLabel openValue;
    private IQLabel highValue;
    private IQLabel lowValue;
    private IQLabel closeValue;
    private IQLabel sharesValue;
    private IQLabel turnoverValue;
    private JSeparator valueSplitLine_02;
    private IQLabel PE_Value;
    private IQLabel percentYieldValue;
    private IQLabel percentPremiumValue;
    private IQLabel perPrem5DayValue;
    private IQLabel upLimitValue;
    private IQLabel downLimitValue;
    private IQLabel avg_5_Value;
    private IQLabel avg_10_Value;
    private IQLabel avg_20_Value;
    IQLabel hLegendLable;
    IQLabel aLegendLable;
    IQLabel premiumLegendLable;
    IQLabel hLable;
    IQLabel aLable;
    IQLabel pLable;
    IQLabel delayNoteLable;

    
    
    private JPanel rightPanel;
    private IQLabel titleLabel;
    private JPanel rightBottomPanel;
    private JSeparator vSplitLine;
    private JPanel nameLabelPanel;
    private JPanel valueLabelPanel;

    private Color valueBGColor = null;
    private Color priceUpColor = null;
    private Color priceDnColor = null;
    private Color unchangeColor = null;

    private String AShareCode = "";
    private Double last = null;
    private Double upLimit = null;
    private Double downLimit = null;

    SingleChartPanel singleChart = null;
    SingleChartPanel singleChart1 = null;
    private String currenAcode = "";
    private String currenHcode = "";

    private ImageIcon bidIcon = ResManager.getIcon(StaticConst.ICON_BID);
    private ImageIcon askIcon = ResManager.getIcon(StaticConst.ICON_ASK);

    private String RATE_CODE = "RMB";
    String delayAshareCode = null;
    String AshareCodebyAcessRight = null;

    protected Double hPrice = null;
    protected Double aPrice = null;
    protected Double ahratio = null;
    protected Double dsp = null;

    public void regFieldsToScreen(boolean bSubmit) {
    	this.mappingFieldToComponent();
        screen.regFields(screen.getRelatedACode(), this.getFieldIDs(), this, bSubmit);
        regFieldsPreminuDataToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        screen.unRegFields(screen.getRelatedACode(), this.getFieldIDs(), this, bSubmit);
        
        unregFieldsPreminuDataToScreen(bSubmit);
    }

    public void active() {
        this.sendHttpRequest();
        if(this.getRelatedACode() != null) {
        	regFieldsPreminuDataToScreen(true);
        }

    }

    public void reconnect() {
        // System.err.println("ASShareQuoatePnael... reconnect!!!!");
        this.inactive();
        this.active();
        // this.active();
        // this.sendHttpRequest();
    }

    public void changeSecCode(String newCode, String ACode) {
        if (singleChart != null && singleChart1 != null && newCode != "" && newCode != null && ACode != ""
                && ACode != null) {
            if (currenHcode != "") {
                singleChart.removeCode(currenHcode);
            }
            if (currenAcode != "") {
                singleChart.removeCode(currenAcode);
            }
            if (currenHcode != "" && currenAcode != "") {
                singleChart1.removeCode(currenHcode + "." + currenAcode);
            }
            
            singleChart.ClearData();
            singleChart1.ClearData();
            singleChart.addCode(newCode);
            singleChart.AddComparison(newCode, true);
            
            int dotIndex = ACode.indexOf(".");
            if(dotIndex < 0) {
            	dotIndex = 0;
            }
            
            singleChart.addCode(ACode.substring(dotIndex+1, ACode.length()));
            
            singleChart1.addCode(newCode + "." + ACode.substring(dotIndex+1, ACode.length()));
            
            singleChart1.AddComparison(newCode + "." + ACode.substring(dotIndex+1, ACode.length()), true);
            currenAcode = ACode.substring(dotIndex+1, ACode.length());
            currenHcode = newCode;
            this.sendHttpRequest();
            
            //tranQueue.setAhPanelFlag(ACode.startsWith("A.") &&  !DataLoadScreen.NOT_FREE_AH );
            tranQueue.setAhPanelFlag(ACode.startsWith("A."), ACode);
            this.changeLeftLayout(ACode.startsWith("A."));
            
        }
    }

    private void sendHttpRequest() {
        new Thread(new Runnable() {
            public void run() {
                screen.getCommandController().getPremiumData4Chart(screen.getCode(), screen);
            }
        }).start();
    }

    public void update(ChartData chartData) {
        this.updateSMA(chartData);
        this.singleChart.updateChart(chartData);
        this.singleChart1.updateChart(chartData);
    }

    public void updateSMA(ChartData chartData) {
        if (ResManager.getFieldID("AShare_SMA").equalsIgnoreCase(chartData.getFieldID())) {
            Sma4SinglQuotation sma = (Sma4SinglQuotation) chartData;
            // System.out.println("sma = " + sma);
            perPrem5DayValue.refresh(null, sma.getSma5Forpreminum());
            avg_5_Value.refresh(null, sma.getSma5ForAstock());
            avg_10_Value.refresh(null, sma.getSma10ForAstock());
            avg_20_Value.refresh(null, sma.getSma20ForAstock());
        }
    }

    public AShareQuotePanel(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
        // this.test();
    }

    private void createGUI() {
        leftPanel = createLeftPanel();
        changeLeftLayout(false);
        vSplitLine = new JSeparator(SwingConstants.VERTICAL);
        rightPanel = createRightPanel();
        rightBottomPanel = new JPanel(); 

        this.setLayout(new TableLayout(
                new double[][] { { TableLayout.FILL, 1, TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(leftPanel, "0, 0");
        this.add(vSplitLine, "1, 0");
        this.add(rightPanel, "2, 0");
    }

    private ImagePanel bidHeadPanel;
    private ImagePanel askHeadPanel;

    private JPanel createHeadPanel() {
        JPanel panel = new JPanel();
        bidTitle = new IQLabel();
        askTitle = new IQLabel();
        bidPrice = new IQLabel();
        askPrice = new IQLabel();

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        bidPrice.setFormatter(formatter);
        askPrice.setFormatter(formatter);

        bidTitle.setHorizontalAlignment(SwingConstants.LEFT);
        bidTitle.setVerticalAlignment(SwingConstants.CENTER);
        askTitle.setHorizontalAlignment(SwingConstants.RIGHT);
        askTitle.setVerticalAlignment(SwingConstants.CENTER);
        bidPrice.setHorizontalAlignment(SwingConstants.CENTER);
        askPrice.setHorizontalAlignment(SwingConstants.CENTER);

        bidHeadPanel = new ImagePanel(bidIcon);
        bidHeadPanel.setBaseSize(119, 55);
        bidHeadPanel.setLayout(new TableLayout(new double[][] { { 5, TableLayoutConstants.FILL },
                { 0.4, TableLayoutConstants.FILL } }));
        bidHeadPanel.add(bidTitle, "1, 0");
        bidHeadPanel.add(bidPrice, "0, 1, 1, 1");
        askHeadPanel = new ImagePanel(askIcon);
        askHeadPanel.setBaseSize(119, 55);
        askHeadPanel.setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL, 5 },
                { 0.4, TableLayoutConstants.FILL } }));
        askHeadPanel.add(askTitle, "0, 0");
        askHeadPanel.add(askPrice, "0, 1, 1, 1");
        panel
                .setLayout(new TableLayout(new double[][] { { TableLayout.FILL, TableLayout.FILL },
                        { TableLayout.FILL } }));
        panel.add(bidHeadPanel, "0, 0");
        panel.add(askHeadPanel, "1, 0");
        panel.setOpaque(false);
        return panel;
    }

    private JPanel createLeftPanel() {
        headPanel = createHeadPanel();
        tranQueue = new IQTranQueue(screen.getScreenViewType(), 6, 6, screen, true);

        singleChart = new SingleChartPanel("", null);
        singleChart.InitAHGui();
        singleChart.HideX();
        singleChart1 = new SingleChartPanel("", null);
        singleChart1.InitAHGui();
        singleChart1.changeToPer();

        hLable = new IQLabel();
        aLable = new IQLabel();
        pLable = new IQLabel();
        hLegendLable = new IQLabel();
        aLegendLable = new IQLabel();
        premiumLegendLable = new IQLabel();
        hLegendLable.setOpaque(true);
        aLegendLable.setOpaque(true);
        premiumLegendLable.setOpaque(true);

        
        
        hLegendLable.setVerticalAlignment(SwingConstants.CENTER);
        hLable.setVerticalAlignment(SwingConstants.CENTER);
        aLegendLable.setVerticalAlignment(SwingConstants.CENTER);
        aLable.setVerticalAlignment(SwingConstants.CENTER);
        premiumLegendLable.setVerticalAlignment(SwingConstants.CENTER);
        pLable.setVerticalAlignment(SwingConstants.CENTER);
        
        JPanel p = new JPanel();
        double n = 5.5D;
        p.setLayout(new TableLayout(new double[][] {
                { 5, 0.5 / n, 1.5 / n, 5, 0.5 / n, 1.5 / n, 5, 0.5 / n, 1.0 / n, 5 },
                { TableLayout.FILL, 3, TableLayout.FILL } }));
        p.add(hLegendLable, "1, 1");
        p.add(hLable, "2, 0, 2, 2");
        p.add(aLegendLable, "4, 1");
        p.add(aLable, "5, 0, 5, 2");
        p.add(premiumLegendLable, "7, 1");
        p.add(pLable, "8, 0, 8, 2");
        // p.setBackground(Color.WHITE);
        p.setOpaque(false);

        chartPanel = new JPanel(new TableLayout(new double[][] { { TableLayout.FILL }, { 0.45, 1, 0.45, 0.1 } }));
        chartPanel.add(singleChart, "0, 0");
        chartPanel.add(singleChart1, "0, 2");
        chartPanel.add(p, "0, 3");
        // chartPanel.setBackground(Color.WHITE);
        chartPanel.setOpaque(false);

        final double BH = 390d;
        TableLayout layout = new TableLayout(new double[][] { { TableLayout.FILL },
                { 50 / BH, 110 / BH, 0, TableLayout.FILL,  20 / BH } });
        JPanel panel = new JPanel(layout);
        panel.add(headPanel, "0, 0");
        panel.add(tranQueue, "0, 1");
        panel.add(chartPanel, "0, 3, 0, 4");
        //panel.add(delayNoteLable, "0, 4");
        return panel;
    }

    public void changeLeftLayout(boolean ahFalg) {
    	// step 01: layout the left panel
//        final double BH = 390d;
//        
//        TableLayout layout = new TableLayout(new double[][] { { TableLayout.FILL },
//            { 50 / BH, 120 / BH, 5, TableLayout.FILL, 0 } });
//        
////        if(ahFalg) {
////        	layout = new TableLayout(new double[][] { { TableLayout.FILL },
////        			{ 50 / BH, 110 / BH, 0, TableLayout.FILL,  20 / BH } });
////        }
//        
//        
//        leftPanel.removeAll();
//        leftPanel.setLayout(layout);
//        leftPanel.add(headPanel, "0, 0");
//        leftPanel.add(tranQueue, "0, 1");
//        leftPanel.add(chartPanel, "0, 3");
        // leftPanel.add(delayNoteLable, "0, 4");

        // step 02: then layout the right panel. 
    	boolean isDislayDelayNote = ahFalg;
    	
        double[] rowSize = null;
        
        if(isDislayDelayNote) {
        	rowSize = new double[19];
        }else {
			rowSize = new double[20];
		}

        for (int i = 0; i < rowSize.length; i++) {
            if ((i == 3) || (i == 10)) {
                rowSize[i] = 2;
                continue;
            } else if (i == (rowSize.length - 1)) {
                rowSize[i] = TableLayout.FILL;
                continue;
            } else {
                rowSize[i] = 1.0 / (rowSize.length - 2);
            }
        }
        
        
        double[][] size = { { 5, TableLayout.FILL }, rowSize };
        
        TableLayout tableLayout = new TableLayout(size);
       
        
        
        if(rightPanel != null && nameLabelPanel != null && valueLabelPanel != null) {
        	rightPanel.removeAll();
        	
        	rightPanel.setLayout(new TableLayout(new double[][] { { TableLayout.FILL, TableLayout.FILL },
                //{ TableLayout.FILL, 18D / 19 } }));
        		{ TableLayout.FILL, 17D / 19, 1D / 19 } }));
        	
        	rightPanel.add(titleLabel, "0, 0, 1, 0");
        	rightBottomPanel.setLayout(tableLayout);

        	if(isDislayDelayNote) {
	        	rightPanel.add(nameLabelPanel, "0, 1 ");
	        	rightPanel.add(valueLabelPanel, "1, 1");
	        	rightPanel.add(delayNoteLable, "0, 2, 1, 2");
        	} else {
	        	rightPanel.add(nameLabelPanel, "0, 1,0 , 2");
	        	rightPanel.add(valueLabelPanel, "1, 1, 1, 2");
        	}
        	
	        nameLabelPanel.add(downLimitName, "1, 16");
	        nameLabelPanel.add(avg_5_name, "1, 17");
	        nameLabelPanel.add(avg_10_name, "1, 18");
	        nameLabelPanel.add(avg_20_name, "1, 19");

	        nameLabelPanel.setLayout(tableLayout);
	        valueLabelPanel.setLayout(tableLayout);
	
	        nameLabelPanel.add(lastPriceName, "1, 0");
	        nameLabelPanel.add(chgName, "1, 1");
	        nameLabelPanel.add(percentChgName, "1, 2");
	        nameLabelPanel.add(nameSplitLine_01, "0, 3, 1, 3");
	        nameLabelPanel.add(openName, "1, 4");
	        
	        nameLabelPanel.add(highName, "1, 5");
	        nameLabelPanel.add(lowName, "1, 6");
	        nameLabelPanel.add(closeName, "1, 7");
	        nameLabelPanel.add(sharesName, "1, 8");
	        nameLabelPanel.add(turnoverName, "1, 9");
	        
	        nameLabelPanel.add(nameSplitLine_02, "0, 10, 1, 10");
	        
	        nameLabelPanel.add(PE_Name, "1, 11");
	        nameLabelPanel.add(percentYieldName, "1, 12");
	        
	        if(isDislayDelayNote) {
		        //nameLabelPanel.add(percentPremiumName, "1, 13");
		        nameLabelPanel.add(perPrem5DayName, "1, 13");
		        nameLabelPanel.add(upLimitName, "1, 14");
		        
		        nameLabelPanel.add(downLimitName, "1, 15");
		        nameLabelPanel.add(avg_5_name, "1, 16");
		        nameLabelPanel.add(avg_10_name, "1, 17");
		        nameLabelPanel.add(avg_20_name, "1, 18");
	        }else {
		        nameLabelPanel.add(percentPremiumName, "1, 13");
		        nameLabelPanel.add(perPrem5DayName, "1, 14");
		        nameLabelPanel.add(upLimitName, "1, 15");
		        
		        nameLabelPanel.add(downLimitName, "1, 16");
		        nameLabelPanel.add(avg_5_name, "1, 17");
		        nameLabelPanel.add(avg_10_name, "1, 18");
		        nameLabelPanel.add(avg_20_name, "1, 19");
	        	
	        }
	        
	        valueLabelPanel.add(lastPriceValue, "1, 0");
	        valueLabelPanel.add(chgValue, "1, 1");
	        valueLabelPanel.add(percentChgValue, "1, 2");
	        valueLabelPanel.add(valueSplitLine_01, "0, 3, 1, 3");
	        valueLabelPanel.add(openValue, "1, 4");
	        valueLabelPanel.add(highValue, "1, 5");
	        valueLabelPanel.add(lowValue, "1, 6");
	        valueLabelPanel.add(closeValue, "1, 7");
	        valueLabelPanel.add(sharesValue, "1, 8");
	        valueLabelPanel.add(turnoverValue, "1, 9");
	        valueLabelPanel.add(valueSplitLine_02, "0, 10, 1, 10");
	        valueLabelPanel.add(PE_Value, "1, 11");
	        valueLabelPanel.add(percentYieldValue, "1, 12");
	        
	        if(isDislayDelayNote) {
		        // valueLabelPanel.add(percentPremiumValue, "1, 13");
		        valueLabelPanel.add(perPrem5DayValue, "1, 13");
		        valueLabelPanel.add(upLimitValue, "1, 14");
		        valueLabelPanel.add(downLimitValue, "1, 15");
		        valueLabelPanel.add(avg_5_Value, "1, 16");
		        valueLabelPanel.add(avg_10_Value, "1, 17");
		        valueLabelPanel.add(avg_20_Value, "1, 18");
	        }else{
		        valueLabelPanel.add(percentPremiumValue, "1, 13");
		        valueLabelPanel.add(perPrem5DayValue, "1, 14");
		        valueLabelPanel.add(upLimitValue, "1, 15");
		        valueLabelPanel.add(downLimitValue, "1, 16");
		        valueLabelPanel.add(avg_5_Value, "1, 17");
		        valueLabelPanel.add(avg_10_Value, "1, 18");
		        valueLabelPanel.add(avg_20_Value, "1, 19");
	        }
        }
    }
    
    
    private JPanel createRightPanel() {
        this.createNameLabels();
        this.createValueLabels();

        nameLabelPanel = new JPanel();
        valueLabelPanel = new JPanel();

        JPanel panel = new JPanel(new TableLayout(new double[][] { { TableLayout.FILL, TableLayout.FILL },
                { TableLayout.FILL, 18D / 19 } }));
        
        panel.add(titleLabel, "0, 0, 1, 0");
        
//        panel.add(nameLabelPanel, "0, 1");
//        panel.add(valueLabelPanel, "1, 1");
        


    	
        return panel;
    }

    private void createNameLabels() {
        lastPriceName = new IQLabel();
        chgName = new IQLabel();
        percentChgName = new IQLabel();
        nameSplitLine_01 = new JSeparator();
        openName = new IQLabel();
        highName = new IQLabel();
        lowName = new IQLabel();
        closeName = new IQLabel();
        sharesName = new IQLabel();
        turnoverName = new IQLabel();
        nameSplitLine_02 = new JSeparator();
        PE_Name = new IQLabel();
        percentYieldName = new IQLabel();
        percentPremiumName = new IQLabel();
        perPrem5DayName = new IQLabel();
        upLimitName = new IQLabel();
        downLimitName = new IQLabel();
        avg_5_name = new IQLabel();
        avg_10_name = new IQLabel();
        avg_20_name = new IQLabel();
        
        delayNoteLable = new IQLabel();

    }

    private void createValueLabels() {
        titleLabel = new IQLabel() {
            @Override
            public void refresh(String fieldID, Object value) {
                AShareCode = formatter.format(value);
                String delayFlag = " ";
				String fullAShareCode = AShareCode;
                if ((AShareCode != null) && (!AShareCode.trim().equalsIgnoreCase(""))) {
                    int pos = AShareCode.indexOf(".");
                    if (pos >= 0) {
                        if(AShareCode.startsWith("A.")){
                        	delayFlag = "*";
                        }
                        AShareCode = AShareCode.substring(pos + 1);
                    }
                }
                this.setText(Util.getAShareTypeStr(fullAShareCode) + " " + AShareCode + delayFlag);
            }
        };
        titleLabel.setOpaque(true);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        delayNoteLable.setVerticalAlignment(SwingConstants.CENTER);
        delayNoteLable.setHorizontalAlignment(SwingConstants.LEFT);

        
        titleLabel.addMouseListener(new MouseAdapter() {
            public void mouseReleased(MouseEvent e) {
                Integer screenID = IQClient.SH_ASHARES_QUOTE_ID;
                Map<Object, Object> linkInfoMap = IQController.putCode(screenID, Util.getDisCode(AShareCode));
                if (AccessRightController.getInstance().isHaveSHShareAccessRight()
                        && StaticDataController.isSHShareCode(AShareCode)) {
                    IQController.getInstance().userPressedMenuitem(screenID, linkInfoMap);
                } else if (AccessRightController.getInstance().isHaveSZShareAccessRight()
                        && StaticDataController.isSZShareCode(AShareCode)) {
                    IQController.getInstance().userPressedMenuitem(screenID, linkInfoMap);
                }
            }

            public void mouseEntered(MouseEvent e) {
                if (AccessRightController.getInstance().isHaveSHShareAccessRight()
                        && StaticDataController.isSHShareCode(AShareCode)) {
                    titleLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                } else if (AccessRightController.getInstance().isHaveSZShareAccessRight()
                        && StaticDataController.isSZShareCode(AShareCode)) {
                    titleLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                }
            }

            public void mouseExited(MouseEvent e) {
                titleLabel.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
            }
        });

        lastPriceValue = new ExNominalLabel(false) {
            @Override
            public void refresh(String fieldID, Object value, boolean isSnapshot) {
                super.refresh(fieldID, value, isSnapshot);
                if (value != null) {
                    last = (Double) value;
                    if (last != null) {
                        if ((upLimit != null) && ((last + 0.0001) >= upLimit)) {
                            upLimitValue.setBackground(priceUpColor);
                            upLimitValue.setForeground(Color.WHITE);
                            downLimitValue.setBackground(valueBGColor);
                            downLimitValue.setForeground(unchangeColor);
                            this.setUpDownLimit(true, false);
                            return;
                        } else if ((downLimit != null) && (last <= (downLimit + 0.0001))) {
                            upLimitValue.setBackground(valueBGColor);
                            upLimitValue.setForeground(unchangeColor);
                            downLimitValue.setBackground(priceDnColor);
                            downLimitValue.setForeground(Color.WHITE);
                            this.setUpDownLimit(false, true);
                            return;
                        } else {
                            this.setUpDownLimit(false, false);
                        }
                    }
                }
                
                checkPriceLimit();
            }
        };
        if (Parameters.isNewColorStyle) {
            lastPriceValue.setImageLabelStyle(Parameters.nominalChgColor);
            lastPriceValue.setAppliedNewColorStyle(true);
        }
        chgValue = new IQLabel("9999");
        chgValue = new IQLabel("9999") {
            @Override
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                lastPriceValue.setChange((Double) value);
                if (Parameters.isNewColorStyle) {
                    this.setChange((Double) value, Parameters.nominalChgColor);
                    percentChgValue.setChange((Double) value, Parameters.nominalChgColor);
                }
            }
        };
        percentChgValue = new IQLabel("9999");
        valueSplitLine_01 = new JSeparator();
        openValue = new IQLabel("9999");
        highValue = new IQLabel("9999");
        lowValue = new IQLabel("9999");
        closeValue = new IQLabel("9999");
        sharesValue = new IQLabel("9999");
        turnoverValue = new IQLabel("9999");
        valueSplitLine_02 = new JSeparator();
        PE_Value = new IQLabel("9999");
        percentYieldValue = new IQLabel("9999");
        percentPremiumValue = new IQLabel("9999");
        perPrem5DayValue = new IQLabel("9999");
        upLimitValue = new IQLabel("9999/9999") {
            @Override
            public void refresh(String fieldID, Object value) {
            	if (value != null && !(value instanceof LimitUDStruct)){
            		if(value instanceof Double) {
            			LimitUDStruct struct = new LimitUDStruct();
            			Double limPrice= (Double)value;
            			struct.setLimPrice(limPrice);
            			value = struct;
            		}
            	}
            	
                if (value != null && value instanceof LimitUDStruct) {
                    LimitUDStruct struct = (LimitUDStruct) value;
                    String str = formatter.format(struct.getLimPrice());
                    this.setText(str);
                    try {
                        upLimit = Double.valueOf(str);
                    } catch (NumberFormatException e) {
                        upLimit = null;
                    }

                    if ((upLimit != null) && (last != null) && ((last + 0.0001) >= upLimit)) {
                        upLimitValue.setBackground(priceUpColor);
                        upLimitValue.setForeground(Color.WHITE);
                        lastPriceValue.setUpLimit(true);
                        lastPriceValue.setChange(lastPriceValue.getChange());
                        return;
                    }
                }
            }
        };
        downLimitValue = new IQLabel("9999/9999") {
            @Override
            public void refresh(String fieldID, Object value) {
            	if (value != null && !(value instanceof LimitUDStruct)){
            		if(value instanceof Double) {
                        
            			LimitUDStruct struct = new LimitUDStruct();
            			Double limPrice= (Double)value;
            			struct.setLimPrice(limPrice);
            			value = struct;
            		}
            	}
            	if (value != null && value instanceof LimitUDStruct) {
                    LimitUDStruct struct = (LimitUDStruct) value;
                    
                    String str = formatter.format(struct.getLimPrice());
                    this.setText(str);
                    try {
                        downLimit = Double.valueOf(str);
                    } catch (NumberFormatException e) {
                        downLimit = null;
                    }

                    if ((downLimit != null) && (last != null) && (last <= (downLimit + 0.0001))) {
                        downLimitValue.setBackground(priceDnColor);
                        downLimitValue.setForeground(Color.WHITE);
                        lastPriceValue.setDownLimit(true);
                        lastPriceValue.setChange(lastPriceValue.getChange());
                        return;
                    }
                }
            }
        };

        
        upLimitValue.setOpaque(true);
        downLimitValue.setOpaque(true);

        avg_5_Value = new IQLabel("9999/9999");
        avg_10_Value = new IQLabel("9999/9999");
        avg_20_Value = new IQLabel("9999/9999");

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);
        titleLabel.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        lastPriceValue.setFormatter(formatter);
        openValue.setFormatter(formatter);
        highValue.setFormatter(formatter);
        lowValue.setFormatter(formatter);
        closeValue.setFormatter(formatter);
        PE_Value.setFormatter(formatter);
        avg_5_Value.setFormatter(formatter);
        avg_10_Value.setFormatter(formatter);
        avg_20_Value.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_2_DECIMAL_NONCOMMA);
        upLimitValue.setFormatter(formatter);
        downLimitValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_WITH_PN_SIGN);
        chgValue.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PNP_SIGN);
        percentChgValue.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_P_SIGN);
        percentYieldValue.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PN_SIGN);
        percentPremiumValue.setFormatter(formatter);
        perPrem5DayValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);
        sharesValue.setFormatter(formatter);
        turnoverValue.setFormatter(formatter);
    }

    public void checkPriceLimit() {
        if ((downLimit != null) && (last != null) && (last <= (downLimit + 0.0001))) {
            downLimitValue.setBackground(priceDnColor);
            downLimitValue.setForeground(Color.WHITE);
            lastPriceValue.setDownLimit(true);
            lastPriceValue.setChange(lastPriceValue.getChange());
            return;
        }
         
        if ((upLimit != null) && (last != null) && ((last + 0.0001) >= upLimit)) {
            upLimitValue.setBackground(priceUpColor);
            upLimitValue.setForeground(Color.WHITE);
            lastPriceValue.setUpLimit(true);
            lastPriceValue.setChange(lastPriceValue.getChange());
            return;
        }
    }
    @Override
    public void clearData() {
        bidPrice.setText("");
        askPrice.setText("");
        tranQueue.clearData();

        titleLabel.setText("");

        // lastPriceValue.setText("");
        lastPriceValue.clearData();
        chgValue.setText("");
        percentChgValue.setText("");
        openValue.setText("");
        highValue.setText("");
        lowValue.setText("");
        closeValue.setText("");
        sharesValue.setText("");
        turnoverValue.setText("");
        PE_Value.setText("");
        percentYieldValue.setText("");
        percentPremiumValue.setText("");
        perPrem5DayValue.setText("");
        upLimitValue.setText("");
        downLimitValue.setText("");
        avg_5_Value.setText("");
        avg_10_Value.setText("");
        avg_20_Value.setText("");

        last = null;
        upLimit = null;
        downLimit = null;
        upLimitValue.setBackground(valueBGColor);
        upLimitValue.setForeground(unchangeColor);
        downLimitValue.setBackground(valueBGColor);
        downLimitValue.setForeground(unchangeColor);

        hPrice = null;
        aPrice = null;
        ahratio = null;
        this.dsp = null;

    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.clear();
        fieldToComponentMap.put(ResManager.getFieldID("bid"), bidPrice);
        fieldToComponentMap.put(ResManager.getFieldID("ask"), askPrice);
        fieldToComponentMap.put(ResManager.getFieldID("transQueue"), tranQueue);
        fieldToComponentMap.put(ResManager.getFieldID("code"), titleLabel);
        fieldToComponentMap.put(ResManager.getFieldID("nominal"), lastPriceValue);
        fieldToComponentMap.put(ResManager.getFieldID("change"), chgValue);
        fieldToComponentMap.put(ResManager.getFieldID("perChange"), percentChgValue);
        fieldToComponentMap.put(ResManager.getFieldID("open"), openValue);
        fieldToComponentMap.put(ResManager.getFieldID("high"), highValue);
        fieldToComponentMap.put(ResManager.getFieldID("low"), lowValue);
        fieldToComponentMap.put(ResManager.getFieldID("close"), closeValue);
        fieldToComponentMap.put(ResManager.getFieldID("volume"), sharesValue);
        fieldToComponentMap.put(ResManager.getFieldID("turnover"), turnoverValue);
        fieldToComponentMap.put(ResManager.getFieldID("PERatio"), PE_Value);
//      fieldToComponentMap.put(ResManager.getFieldID("perYield"), percentYieldValue);
//      fieldToComponentMap.put(ResManager.getFieldID("Premium"), percentPremiumValue);
        
        fieldToComponentMap.put(ResManager.getFieldID("UpLimit"), upLimitValue);
        fieldToComponentMap.put(ResManager.getFieldID("DownLimit"), downLimitValue);
        
        fieldToComponentMap.put(ResManager.getFieldID("D_UpLimitPrice"), upLimitValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_DownLimitPrice"), downLimitValue);
        //#D_UpLimitPrice=325
        //#D_DownLimitPrice=326
        		
        fieldVector.addAll(fieldToComponentMap.keySet());
    }


	String getDelayACode() {
		String relatedACode = screen.getRelatedACode();
    	this.delayAshareCode = Util.getDelayAshareCode(relatedACode);
		return this.delayAshareCode;
	}
	
    String getRelatedACode() {
    	String relatedACode = screen.getRelatedACode();
    	this.AshareCodebyAcessRight = relatedACode;
    	this.delayAshareCode = Util.getDelayAshareCode(relatedACode);
    	return relatedACode;
    }

    public void refresh(String fieldID, Object value, boolean isSnapshot) {
    	
    }
    public void refresh(String code,  String fieldID, Object value, boolean isSnapshot) {
    	if(code != null && code.equals(this.screen.getRelatedACode())) {
    		super.refresh(fieldID,  value,  isSnapshot);
    	}
       	
        	if(code != null && fieldID != null && value != null) {
        		if(code.equals(this.getRelatedACode()) &&  fieldID.equals(ResManager.getFieldID("nominal"))) {
        			if(value instanceof Double) {
        				aPrice = (Double)value;
        			}
        		} else if(code.equals(this.screen.getCode()) &&  fieldID.equals(ResManager.getFieldID("nominal"))) {
        			if(value instanceof Double) {
        				hPrice = (Double)value;
        			}
        		} else if(code.equals(RATE_CODE) &&  fieldID.equals(ResManager.getFieldID("Rate"))) {
        			if(value instanceof String) {
        				String ratio_str = (String)value;
        				if(ratio_str.indexOf("|") > 0) {
        					String ratio_str_1 =ratio_str.split("\\|")[0];
        					if(Util.isNumber(ratio_str_1)){
        						ahratio = Double.parseDouble(ratio_str_1);
        					}
        				}
        			}
        		} else if(code.equals(this.getDelayACode()) && fieldID.equals(ResManager.getFieldID("DPS"))) {
        			if(value instanceof Double) {
        				this.dsp = (Double)value;
        			}
        		}
        	}
        	
        	if(this.dsp != null && this.aPrice != null && this.aPrice != 0.00) {
        		Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_P_SIGN);
        		String text = formatter.format(this.dsp / this.aPrice * 100);
        		this.percentYieldValue.setText(text);
        	}
        	
        	Double premium =  Util.calcPremium(hPrice, aPrice, ahratio);
        	if(premium != null){
        		Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PN_SIGN);
        		premium = premium * 100;
        		String text = formatter.format(premium);
        		this.percentPremiumValue.setText(text);
        	}
    }

    public void regFieldsPreminuDataToScreen(boolean bSubmit){
    	
    	Screen  subSribeScreen = this.screen;
    	//this.getDelayACode();
        if (this.getRelatedACode() != null && !this.getRelatedACode().equals("")) {
        	Vector<String> fidList = new Vector<String>();
            fidList.add(ResManager.getFieldID("nominal"));
            subSribeScreen.regFields(screen.getRelatedACode(), fidList, this, bSubmit);
        }
        
        if (screen.getCode() != null && !screen.getCode().equals("")) {
        	Vector<String> fidList = new Vector<String>();
            fidList.add(ResManager.getFieldID("nominal"));
            screen.regFields(screen.getCode(), fidList, this, bSubmit);
        }
        
        if(this.getDelayACode() != null) {  //FIELDID_DPS
        	Vector<String> fidList = new Vector<String>();
            fidList.add(ResManager.getFieldID("DPS"));
            screen.regFields(this.getDelayACode(), fidList, this, bSubmit);
        }
        
        if (!RATE_CODE.equals("")) {
        	Vector<String> fidList = new Vector<String>();
            fidList.add(ResManager.getFieldID("Rate"));
            screen.regFields(RATE_CODE, fidList, this, bSubmit);
        }
    	
        
    }
    
    public void unregFieldsPreminuDataToScreen(boolean bSubmit){
    	
    	Screen  subSribeScreen = this.screen;
    	
        if (this.getRelatedACode() != null && !this.getRelatedACode().equals("")) {
        	Vector<String> fidList = new Vector<String>();
            fidList.add(ResManager.getFieldID("nominal"));
            subSribeScreen.unRegFields(screen.getRelatedACode(), fidList, this, bSubmit);
        }
        
        if (screen.getCode() != null && !screen.getCode().equals("")) {
        	Vector<String> fidList = new Vector<String>();
            fidList.add(ResManager.getFieldID("nominal"));
            screen.unRegFields(screen.getCode(), fidList, this, bSubmit);
        }
        
        if(this.getDelayACode() != null) {  //FIELDID_DPS
        	Vector<String> fidList = new Vector<String>();
            fidList.add(ResManager.getFieldID("DPS"));
            screen.unRegFields(this.getDelayACode(), fidList, this, bSubmit);
        }
        
        if (!RATE_CODE.equals("")) {
        	Vector<String> fidList = new Vector<String>();
            fidList.add(ResManager.getFieldID("Rate"));
            screen.unRegFields(RATE_CODE, fidList, this, bSubmit);
        }
    }
    

    public void setColor() {
        Color backgroundColour = ResManager.getColor("BackgroundColour");
        Color captionBGColor = ResManager.getColor("CaptionBGColor");
        valueBGColor = ResManager.getColor("ValueBGColor");
        Color textColor = ResManager.getColor("ColNameColor");
        Color gridLineColor = ResManager.getColor("GridLineColor");
        Color bidTextColor = ResManager.getColor("BidTextColor");
        Color askTextColor = ResManager.getColor("AskTextColor");
        Color blockTradeFgColor = ResManager.getColor("BlockTradeFgColor");
        Color tranQueueHighlightFgColor = ResManager.getColor("TranQueueHighlightFgColor");
        Color titleTextColor = ResManager.getColor("TitleTextColor");
        Color borderColor = ResManager.getColor("Border");
        Color bidPriceFgColor = ResManager.getColor("SingleQuoteScreen.BidPriceFgColor");
        Color askPriceFgColor = ResManager.getColor("SingleQuoteScreen.AskPriceFgColor");

        priceUpColor = ResManager.getColor(StaticConst.COLOR_UP);
        priceDnColor = ResManager.getColor(StaticConst.COLOR_DOWN);
        unchangeColor = ResManager.getColor("TextColor");

        this.setBackground(backgroundColour);
        this.setBorder(BorderFactory.createLineBorder(borderColor, 2));

        leftPanel.setOpaque(false);
        rightPanel.setOpaque(false);

        rightBottomPanel.setOpaque(false);
        rightBottomPanel.setBackground(captionBGColor);
        
        nameLabelPanel.setBackground(captionBGColor);
        valueLabelPanel.setBackground(valueBGColor);

        vSplitLine.setForeground(gridLineColor);
        nameSplitLine_01.setForeground(gridLineColor);
        nameSplitLine_02.setForeground(gridLineColor);
        valueSplitLine_01.setForeground(gridLineColor);
        valueSplitLine_02.setForeground(gridLineColor);

        vSplitLine.setBackground(captionBGColor);
        nameSplitLine_01.setBackground(captionBGColor);
        nameSplitLine_02.setBackground(captionBGColor);
        valueSplitLine_01.setBackground(valueBGColor);
        valueSplitLine_02.setBackground(valueBGColor);

        bidTitle.setForeground(unchangeColor);
        askTitle.setForeground(unchangeColor);
        bidPrice.setForeground(bidPriceFgColor);
        askPrice.setForeground(askPriceFgColor);
        tranQueue.setColors(askTextColor, bidTextColor, textColor, blockTradeFgColor, tranQueueHighlightFgColor);
        titleLabel.setBackground(borderColor);
        titleLabel.setForeground(titleTextColor);

        lastPriceName.setForeground(textColor);
        chgName.setForeground(textColor);
        percentChgName.setForeground(textColor);
        openName.setForeground(textColor);
        highName.setForeground(textColor);
        lowName.setForeground(textColor);
        closeName.setForeground(textColor);
        sharesName.setForeground(textColor);
        turnoverName.setForeground(textColor);
        PE_Name.setForeground(textColor);
        percentYieldName.setForeground(textColor);
        percentPremiumName.setForeground(textColor);
        perPrem5DayName.setForeground(textColor);
        upLimitName.setForeground(textColor);
        downLimitName.setForeground(textColor);
        avg_5_name.setForeground(textColor);
        avg_10_name.setForeground(textColor);
        avg_20_name.setForeground(textColor);

        // lastPriceValue.setForeground(textColor);
        lastPriceValue.setColor();

        chgValue.setForeground(textColor);
        if (Parameters.isNewColorStyle) {
            chgValue.setColor();
            percentChgValue.setColor();
        }
        percentChgValue.setForeground(textColor);
        openValue.setForeground(textColor);
        highValue.setForeground(textColor);
        lowValue.setForeground(textColor);
        closeValue.setForeground(textColor);
        sharesValue.setForeground(textColor);
        turnoverValue.setForeground(textColor);
        PE_Value.setForeground(textColor);
        percentYieldValue.setForeground(textColor);
        percentPremiumValue.setForeground(textColor);
        perPrem5DayValue.setForeground(textColor);
        upLimitValue.setForeground(textColor);
        downLimitValue.setForeground(textColor);
        avg_5_Value.setForeground(textColor);
        avg_10_Value.setForeground(textColor);
        avg_20_Value.setForeground(textColor);

        upLimitValue.setBackground(valueBGColor);
        downLimitValue.setBackground(valueBGColor);

        bidHeadPanel.setBackground(backgroundColour);
        askHeadPanel.setBackground(backgroundColour);

        singleChart.setColor();
        singleChart1.setColor();
        Color commonTextColor = ResManager.getColor("SmallChart.Common.textColor");
        hLable.setForeground(commonTextColor);
        aLable.setForeground(commonTextColor);
        pLable.setForeground(commonTextColor);

        Color aShareColor = ResManager.getColor("SmallChart.AHShare.AShareColor");
        Color hShareColor = ResManager.getColor("SmallChart.AHShare.HShareColor");
        singleChart.setSeriesColor4AH(aShareColor, hShareColor);
        hLegendLable.setBackground(aShareColor);
        aLegendLable.setBackground(hShareColor);

        Color PremiumColor = ResManager.getColor("SmallChart.AHShare.PremiumColor");
        singleChart1.SetColor(0, PremiumColor);
        premiumLegendLable.setBackground(PremiumColor);

        this.delayNoteLable.setForeground(commonTextColor);
        this.delayNoteLable.setBackground(backgroundColour);
        
        this.delayNoteLable.setOpaque(true);
        // this.delayNoteLable.setBackground(Color.RED);
        
        this.setIcon();
    }

    private void setIcon() {
        bidIcon = ResManager.getIcon(StaticConst.ICON_BID);
        askIcon = ResManager.getIcon(StaticConst.ICON_ASK);
        bidHeadPanel.setIcon(bidIcon);
        askHeadPanel.setIcon(askIcon);
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("FieldNameFont");
        Font valueFont = ResManager.getFont("FieldValueFont");
        Font bidAskNameFont = ResManager.getFont("BidAskNameFont");
        Font bidAskValueBigFont = ResManager.getFont("BidAskValueBigFont");
        Font tranQueueFont = ResManager.getFont("TranQueueFont");
        Font blockTradeSignFont = ResManager.getFont("BlockTradeSignFont");
        Font chartLengendFont = ResManager.getFont("SmallChartLegendFont");

        bidTitle.setBaseFont(bidAskNameFont);
        askTitle.setBaseFont(bidAskNameFont);
        bidPrice.setBaseFont(bidAskValueBigFont);
        askPrice.setBaseFont(bidAskValueBigFont);
        tranQueue.setFonts(tranQueueFont, blockTradeSignFont);

        /* set font for name-label */
        lastPriceName.setBaseFont(nameFont);
        chgName.setBaseFont(nameFont);
        percentChgName.setBaseFont(nameFont);
        openName.setBaseFont(nameFont);
        highName.setBaseFont(nameFont);
        lowName.setBaseFont(nameFont);
        closeName.setBaseFont(nameFont);
        sharesName.setBaseFont(nameFont);
        turnoverName.setBaseFont(nameFont);
        PE_Name.setBaseFont(nameFont);
        percentYieldName.setBaseFont(nameFont);
        percentPremiumName.setBaseFont(nameFont);
        perPrem5DayName.setBaseFont(nameFont);
        upLimitName.setBaseFont(nameFont);
        downLimitName.setBaseFont(nameFont);
        avg_5_name.setBaseFont(nameFont);
        avg_10_name.setBaseFont(nameFont);
        avg_20_name.setBaseFont(nameFont);

        /* set font for value-label */
        titleLabel.setBaseFont(nameFont);
        lastPriceValue.setBaseFont(valueFont);
        // Font nominalValueBigFont = ResManager.getFont("NominalValueBigFont");
        // lastPriceValue.setBaseFont(nominalValueBigFont);
        chgValue.setBaseFont(valueFont);
        percentChgValue.setBaseFont(valueFont);
        openValue.setBaseFont(valueFont);
        highValue.setBaseFont(valueFont);
        lowValue.setBaseFont(valueFont);
        closeValue.setBaseFont(valueFont);
        sharesValue.setBaseFont(valueFont);
        turnoverValue.setBaseFont(valueFont);
        PE_Value.setBaseFont(valueFont);
        percentYieldValue.setBaseFont(valueFont);
        percentPremiumValue.setBaseFont(valueFont);
        perPrem5DayValue.setBaseFont(valueFont);
        upLimitValue.setBaseFont(valueFont);
        downLimitValue.setBaseFont(valueFont);
        avg_5_Value.setBaseFont(valueFont);
        avg_10_Value.setBaseFont(valueFont);
        avg_20_Value.setBaseFont(valueFont);
        hLable.setBaseFont(chartLengendFont);
        aLable.setBaseFont(chartLengendFont);
        pLable.setBaseFont(chartLengendFont);
        
        this.delayNoteLable.setBaseFont(ResManager.getFont("FieldInforFont"));// FieldInforFont
    }

    public void setText() {
        bidTitle.setText(ResManager.getText("SingleQuoteScreen.bidTitle"));
        askTitle.setText(ResManager.getText("SingleQuoteScreen.askTitle"));

        tranQueue.setText();
        titleLabel.setText(Util.getAShareTypeStr("A." + AShareCode) + " " + AShareCode);

        lastPriceName.setText(ResManager.getText("SingleQuoteScreen.lastPriceName"));
        chgName.setText(ResManager.getText("SingleQuoteScreen.chgName"));
        percentChgName.setText(ResManager.getText("SingleQuoteScreen.percentChgName"));
        openName.setText(ResManager.getText("SingleQuoteScreen.openName"));
        highName.setText(ResManager.getText("SingleQuoteScreen.highName"));
        lowName.setText(ResManager.getText("SingleQuoteScreen.lowName"));
        closeName.setText(ResManager.getText("SingleQuoteScreen.closeName"));
        sharesName.setText(ResManager.getText("SingleQuoteScreen.sharesName"));
        turnoverName.setText(ResManager.getText("SingleQuoteScreen.turnoverName"));
        PE_Name.setText(ResManager.getText("SingleQuoteScreen.PE_Name"));
        percentYieldName.setText(ResManager.getText("SingleQuoteScreen.percentYieldName"));
        percentPremiumName.setText(ResManager.getText("SingleQuoteScreen.percentPremiumName_AH"));
        perPrem5DayName.setText(ResManager.getText("SingleQuoteScreen.perPrem5DayName"));
        upLimitName.setText(ResManager.getText("SingleQuoteScreen.upLimitName"));
        downLimitName.setText(ResManager.getText("SingleQuoteScreen.downLimitName"));
        avg_5_name.setText(ResManager.getText("SingleQuoteScreen.avg_5_name"));
        avg_10_name.setText(ResManager.getText("SingleQuoteScreen.avg_10_name"));
        avg_20_name.setText(ResManager.getText("SingleQuoteScreen.avg_20_name"));
        hLable.setText(ResManager.getText("SingleQuoteScreen.chart_legend_HShare"));
        aLable.setText(ResManager.getText("SingleQuoteScreen.chart_legend_AShare"));
        pLable.setText(ResManager.getText("SingleQuoteScreen.chart_legend_Premium"));

        delayNoteLable.setText(" " + ResManager.getText("SingleQuoteScreen.DelayNote"));
        
        singleChart1.setTextForAH();
    }
     
}
