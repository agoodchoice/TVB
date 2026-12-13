package com.etnet.ui.singlequote.casvcm;

import java.awt.Color;
import java.awt.Font;
import java.util.HashMap;

import javax.swing.JPanel;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.staticdata.StockInfo;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.RefreshableObj;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQLabel_Extend;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;

import info.clearthought.layout.TableLayout;

public class CASPanel extends IQPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    protected IQLabel titleLabel_CAS;
    protected IQLabel referPriceName_CAS;
    protected IQLabel referPriceValue_CAS;
    protected IQLabel priceUpperName_CAS;
    protected IQLabel priceUpperValue_CAS;
    protected IQLabel priceLowerName_CAS;
    protected IQLabel priceLowerValue_CAS;
    
    protected IQLabel flagValue_CAS;
    protected IQLabel flagName_CAS;
    
    protected IQLabel bidAskDirection_Value_CAS;
    protected IQLabel buySellDiffCount_Name_CAS;
    
    protected IQLabel_Extend buySellDiffCount_Value_CAS;
    protected JPanel buySellDiffCount_Panel_CAS;
    protected JPanel titlePanel_CAS = null;
    protected JPanel panel_CAS = null;

//--------------------------------------------------------------------------
    protected IQLabel titleLabel_POS;
    protected IQLabel referPriceName_POS;
    protected IQLabel referPriceValue_POS;
    protected IQLabel priceUpperName_POS;
    protected IQLabel priceUpperValue_POS;
    protected IQLabel priceLowerName_POS;
    protected IQLabel priceLowerValue_POS;
    
    protected IQLabel flagValue_POS;
    protected IQLabel flagName_POS;
    
    protected IQLabel bidAskDirection_Value_POS;
    protected IQLabel buySellDiffCount_Name_POS;
    
    protected IQLabel_Extend buySellDiffCount_Value_POS;
    protected JPanel buySellDiffCount_Panel_POS;
    protected JPanel titlePanel_POS = null;
    protected JPanel panel_POS = null; 
    
    double D_POSBidPriceUpperLimit = 0;
    double D_POSBidPriceLowerLimit = 0;
    double D_POSAskPriceUpperLimit = 0;
    double D_POSAskPriceLowerLimit = 0;
//---------------------------------------------------------------------------    
    
    protected RefreshableObj  CAS_POSTriggerRefreshObj;
    
    
    private JPanel replacePanel;
    private boolean bPOS_Status = false;
    private boolean bCAS_Status = false;
    private String stockCode = "";
    private boolean isTwoValue = true; 
    
    private boolean bCAS_N_Status = false;
    private boolean bPOS_N_Status = false;
    
    public boolean isCAS() {
    	boolean retVal = false;
    	StockInfo stockInfo = StaticDataController.getStockInfoMap().get(stockCode);
    	if(stockInfo != null) {
    		retVal = stockInfo.isCAS();
    	}
    	
    	return  retVal;
    	
    }

    public boolean isPOS() {
    	boolean retVal = false;
    	StockInfo stockInfo = StaticDataController.getStockInfoMap().get(stockCode);
    	if(stockInfo != null) {
    		retVal = stockInfo.isPOS();
    	}
    	
    	return  retVal;
    }

    
    public CASPanel(Screen screen) {
        this.screen = screen;
        
        initComponents();
        this.mappingFieldToComponent();
        createGUI();
    }

    public void changeSecCode(String newCode) {
    	clearData();
    	stockCode = newCode;
    	createGUI();
    }
    
    protected void createGUI() {

    	StockInfo stockInfo = StaticDataController.getStockInfoMap().get(stockCode);
    	
    	if(stockInfo != null) {
    		if(stockInfo.isPOS()) {
    			createGUI_POS();		
    		} else if(stockInfo.isCAS()) {
    			createGUI_CAS();		
    		}
    	}
    }
    
    protected void createGUI_POS() {
    	this.isTwoValue = true;
    	createGUI_POS(!this.isTwoValue);
    }
    
    protected void createGUI_POS(boolean isTwoValue) {
    	
    	if(this.isTwoValue == isTwoValue) {
    		return;
    	}
    	
    	this.isTwoValue = isTwoValue;
    	
        int gap = 3;
        int textWidth = 123 + 20 + 20;
        double totalWidth = 404d;

        //Step 00:
        this.removeAll();
        
    	// Step01: 
        this.setLayout(new TableLayout(new double[][] { { 1,TableLayout.FILL }, { 1.0/6, TableLayout.FILL } }));
        this.add(titlePanel_POS, "0,0, 1,0");
        this.add(panel_POS,"1,1");
        // Step 02:
        titlePanel_POS.setLayout(new TableLayout(new double[][] { { gap, TableLayout.FILL }, { TableLayout.FILL } }));
        titlePanel_POS.add(titleLabel_POS, "1,0");
        
        // Step 03:
        panel_POS.setLayout(new TableLayout(new double[][] { { gap, textWidth / totalWidth, TableLayout.FILL, gap, }, 
        	{ TableLayout.FILL,TableLayout.FILL,
        		TableLayout.FILL, TableLayout.FILL, TableLayout.FILL,} }));
        
        buySellDiffCount_Panel_POS.setLayout(new TableLayout(new double[][] { { TableLayout.FILL, TableLayout.PREFERRED }, { TableLayout.FILL } }));
        buySellDiffCount_Panel_POS.add(bidAskDirection_Value_POS, "0,0");
        buySellDiffCount_Panel_POS.add(buySellDiffCount_Value_POS, "1,0");
        
        panel_POS.setOpaque(false);
        
        
        
        int row = 0;
        panel_POS.add(flagName_POS, "0," + row + ",1," + row);
        panel_POS.add(flagValue_POS, "2," + row + ",3," + row);
        
        row += 1;
        panel_POS.add(referPriceName_POS, "1," + row);
        panel_POS.add(referPriceValue_POS, "2," + row);
        
        if(!isTwoValue) {
	        row += 1;
	        panel_POS.add(priceUpperName_POS, "1," + row);
	        panel_POS.add(priceUpperValue_POS, "2," + row);
	
	        row += 1;
	        panel_POS.add(priceLowerName_POS, "1," + row);
	        panel_POS.add(priceLowerValue_POS, "2," + row );
        } else {
	        row += 1;
	        panel_POS.add(priceLowerName_POS, "1," + row);
	        panel_POS.add(priceLowerValue_POS, "2," + row );
	
	        row += 1;
	        panel_POS.add(priceUpperName_POS, "1," + row);
	        panel_POS.add(priceUpperValue_POS, "2," + row);
        }
        
        row += 1;
        panel_POS.add(buySellDiffCount_Name_POS, "1," + row);
        
        panel_POS.add(buySellDiffCount_Panel_POS, "2," + row);
    
    }
    
    protected void createGUI_CAS() {
        int gap = 3;
        int textWidth = 123 + 20 + 20;
        double totalWidth = 404d;

        //Step 00:
        this.removeAll();

        //Step 01:
        titlePanel_CAS.setLayout(new TableLayout(new double[][] { { gap, TableLayout.FILL }, { TableLayout.FILL } }));
        titlePanel_CAS.add(titleLabel_CAS, "1,0");
        
        //Step 02:
        panel_CAS.setLayout(new TableLayout(new double[][] { { gap, textWidth / totalWidth, TableLayout.FILL, gap, }, 
        	{ TableLayout.FILL,TableLayout.FILL,
        		TableLayout.FILL, TableLayout.FILL, TableLayout.FILL,} }));
        
        buySellDiffCount_Panel_CAS.setLayout(new TableLayout(new double[][] { { TableLayout.FILL, TableLayout.PREFERRED }, { TableLayout.FILL } }));
        buySellDiffCount_Panel_CAS.add(bidAskDirection_Value_CAS, "0,0");
        buySellDiffCount_Panel_CAS.add(buySellDiffCount_Value_CAS, "1,0");
        
        panel_CAS.setOpaque(false);
        
        int row = 0;
        panel_CAS.add(flagName_CAS, "0," + row + ",1," + row);
        panel_CAS.add(flagValue_CAS, "2," + row + ",3," + row);
        
        row += 1;
        panel_CAS.add(referPriceName_CAS, "1," + row);
        panel_CAS.add(referPriceValue_CAS, "2," + row);
        
        row += 1;
        panel_CAS.add(priceUpperName_CAS, "1," + row);
        panel_CAS.add(priceUpperValue_CAS, "2," + row);

        row += 1;

        panel_CAS.add(priceLowerName_CAS, "1," + row);
        panel_CAS.add(priceLowerValue_CAS, "2," + row );
        row += 1;
        panel_CAS.add(buySellDiffCount_Name_CAS, "1," + row);
        
        panel_CAS.add(buySellDiffCount_Panel_CAS, "2," + row);
        
        
    	// Step03: 
        this.setLayout(new TableLayout(new double[][] { { 1,TableLayout.FILL }, { 1.0/6, TableLayout.FILL } }));
        this.add(titlePanel_CAS, "0,0, 1,0");
        this.add(panel_CAS,"1,1");

    }

    
    public void doLayout(JPanel replacePanel) {
    	
        if (replacePanel != null) {
        	
        	this.removeAll();
        	
            this.setLayout(new TableLayout(new double[][] { { 1,TableLayout.FILL }, { 1.0/6, TableLayout.FILL } }));
            this.add(titlePanel_CAS, "0,0, 1,0");

        	this.add(titlePanel_CAS,  "0,0, 1,0");
            this.add(replacePanel, "1,1");
            this.replacePanel = replacePanel;

        } else {

              this.createGUI();
            
        }
        

        
        this.revalidate();
        this.repaint();
    }

    
    protected void initComponents() {
    	initComponents_CAS();
    	initComponents_POS();
    }
    
    private void swapPOSNaneValue() {

    }
    
    private void setUpdownLimit_POS() {
    	// System.err.println("--setUpdownLimit_POS()- isPOS()=" + isPOS()  +"\t isCAS()=" + this.isCAS() +"\t code=" + stockCode );
    	boolean isTwoValue = false;
    	
    	if(isPOS() && bPOS_Status ) {
	    	Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
	    	
	    	String posBidVal = "";
	    	if(D_POSBidPriceUpperLimit > 0 &&  D_POSBidPriceLowerLimit > 0) {
	    		posBidVal = formatter.format(D_POSBidPriceLowerLimit) + " ~ " + formatter.format(D_POSBidPriceUpperLimit);
	    		this.priceLowerName_POS.setText(ResManager.getText("SingleQuoteScreen.CASPriceLower2"));
	    		priceLowerValue_POS.setText(posBidVal);
	    		isTwoValue = true;
	    	} else if(D_POSBidPriceUpperLimit > 0 ) {
	    		posBidVal = formatter.format(D_POSBidPriceUpperLimit);
	    		// this.priceLowerName_POS.setText(ResManager.getText("SingleQuoteScreen.CASPriceLower"));
	    		this.priceLowerName_POS.setText(ResManager.getText("SingleQuoteScreen.CASPriceLower2"));
	    		priceLowerValue_POS.setText( " ~ " + posBidVal );
	    		isTwoValue = true;
	    	} else if(D_POSBidPriceLowerLimit > 0 ) {
	    		posBidVal = formatter.format(D_POSBidPriceLowerLimit);
	    		this.priceLowerName_POS.setText(ResManager.getText("SingleQuoteScreen.CASPriceLower"));
	    		priceLowerValue_POS.setText(posBidVal);
	    		swapPOSNaneValue();
	    	} else {
	    		this.priceLowerName_POS.setText(ResManager.getText("SingleQuoteScreen.CASPriceLower"));
	    		priceLowerValue_POS.setText("");
	    	}
	    	
	    	String posAskVal = "";
	    	if(D_POSAskPriceUpperLimit > 0 &&  D_POSAskPriceLowerLimit > 0) {
	    		posAskVal = formatter.format(D_POSAskPriceLowerLimit) + " ~ " + formatter.format(D_POSAskPriceUpperLimit);
	    		this.priceUpperName_POS.setText(ResManager.getText("SingleQuoteScreen.CASPriceUpper2"));
	    		priceUpperValue_POS.setText(posAskVal);
	    		isTwoValue = true;
	    	} else if(D_POSAskPriceUpperLimit > 0 ) {
	    		posAskVal = formatter.format(D_POSAskPriceUpperLimit);
	    		this.priceUpperName_POS.setText(ResManager.getText("SingleQuoteScreen.CASPriceUpper"));
	    		priceUpperValue_POS.setText(posAskVal);
	    	} else if(D_POSAskPriceLowerLimit > 0 ) { // clear is a solution. no such a case. 
	    		posAskVal = formatter.format(D_POSAskPriceLowerLimit);
	    		// this.priceUpperName_POS.setText(ResManager.getText("SingleQuoteScreen.CASPriceUpper"));
	    		this.priceUpperName_POS.setText(ResManager.getText("SingleQuoteScreen.CASPriceUpper2"));
	    		priceUpperValue_POS.setText( posAskVal + " ~ ");
	    		isTwoValue = true;
	    	} else {
	    		this.priceUpperName_POS.setText(ResManager.getText("SingleQuoteScreen.CASPriceUpper"));
	    		priceUpperValue_POS.setText("");
	    	}
	    	
	    	
	    	if(this.isPOS()) {
	    		this.createGUI_POS(isTwoValue);
	    	}
	    	
    	} else {
    		this.priceLowerValue_POS.setText("");
    		this.priceLowerName_POS.setText(ResManager.getText("SingleQuoteScreen.CASPriceLower"));
    		
    		this.priceUpperValue_POS.setText("");
    		this.priceUpperName_POS.setText(ResManager.getText("SingleQuoteScreen.CASPriceUpper"));
    		this.referPriceValue_POS.setText("");
    		isTwoValue = false;
    		if(this.isPOS()) {
    			this.createGUI_POS(isTwoValue);
    		}
    	}
    	
    	
    }
    
    protected void initComponents_POS() {

    	panel_POS = new JPanel();
        titlePanel_POS = new JPanel();

        buySellDiffCount_Panel_POS = new JPanel();
        // buySellDiffCount_Panel_POS.setOpaque(false);
        titleLabel_POS = new IQLabel();
        
        titleLabel_POS.setHorizontalTextPosition(IQLabel.LEFT);

        referPriceName_POS = new IQLabel();
        referPriceValue_POS = new IQLabel();
        priceUpperName_POS = new IQLabel();
        
        priceLowerName_POS = new IQLabel();
        
        flagName_POS = new IQLabel();
        
        flagValue_POS = new IQLabel();

        bidAskDirection_Value_POS = new IQLabel() {
            private static final long serialVersionUID = 1L;

            @Override
            public void refresh(String fieldID, Object value, boolean bool) {
            	if(!isPOS()) {
            		 return;
            	}
            	
                if (ResManager.getFieldID("D_CASDirection").equals(fieldID) && value != null) {
                	Color valueFgColor = ResManager.getColor("ColNameColor");
                	bPOS_N_Status = false;
                    if ("N".equalsIgnoreCase(value.toString())) {
                        bidAskDirection_Value_POS.setText(ResManager.getText("SingleQuoteScreen.CASBuyEqualSell"));
                        bPOS_N_Status = true;
                    } else if ("B".equalsIgnoreCase(value.toString())) {
                        bidAskDirection_Value_POS.setText(ResManager.getText("SingleQuoteScreen.CAS_Buy") + " ");
                        valueFgColor = ResManager.getColor("Buy_POS");
                        
                    } else if ("S".equalsIgnoreCase(value.toString())) {
                        bidAskDirection_Value_POS.setText(ResManager.getText("SingleQuoteScreen.CAS_Sell") + " ");
                        valueFgColor = ResManager.getColor("Sell_POS");
                        
                    } else if (" ".equals(value)) {
                        bidAskDirection_Value_POS.setText(" ");
                    } else {
                        bidAskDirection_Value_POS.setText(" ");
                    }
                    
                    bidAskDirection_Value_POS.setForeground(valueFgColor);
                    buySellDiffCount_Value_POS.setForeground(valueFgColor);
                    
                    // buySellDiffCount_Value_POS.setVisible(!bPOS_N_Status);
                    if(bPOS_N_Status) {
                    	buySellDiffCount_Value_POS.setText("");
                    }
                    
                }
            }
        };
        
        buySellDiffCount_Name_POS = new IQLabel();
        
        priceLowerValue_POS = new IQLabel() {
            public void refresh(String fieldID, Object value, boolean bool) {
           	 // value = 1234567.999d;	
               if (value != null) {
                   if (value instanceof Double) {
                   	
                       double rValue = (Double) value;
                       
                       if (ResManager.getFieldID("D_POSBidPriceUpperLimit").equals(fieldID)) {
                    	   D_POSBidPriceUpperLimit = rValue;
                       } else if (ResManager.getFieldID("D_POSBidPriceLowerLimit").equals(fieldID)) {
                    	   D_POSBidPriceLowerLimit = rValue;
                       }
                       
                       setUpdownLimit_POS();
                   } else if (value instanceof String) {
                  	  String rValue = (String) value;
	                  if(rValue == null || rValue.length() == 0) {
	                       if (ResManager.getFieldID("D_POSBidPriceUpperLimit").equals(fieldID)) {
	                    	   D_POSBidPriceUpperLimit = 0.00d;
	                       } else if (ResManager.getFieldID("D_POSBidPriceLowerLimit").equals(fieldID)) {
	                    	   D_POSBidPriceLowerLimit = 0.00d;
	                       }
	                  }
                    }
                   
                   setUpdownLimit_POS();
               }
            }
            
        };
        
        priceUpperValue_POS = new IQLabel() {
            public void refresh(String fieldID, Object value, boolean bool) {
              	 // value = 1234567.999d;	

            	
                  if (value != null) {
                      if (value instanceof Double) {
                      	
                          double rValue = (Double) value;
                            
                          if (ResManager.getFieldID("D_POSAskPriceUpperLimit").equals(fieldID)) {
                       	   	D_POSAskPriceUpperLimit = rValue;
                          } else if (ResManager.getFieldID("D_POSAskPriceLowerLimit").equals(fieldID)) {
                       	   	D_POSAskPriceLowerLimit = rValue;
                          }
                          
                          setUpdownLimit_POS();
                      } else if (value instanceof String) {
                    	  String rValue = (String) value;
                          if(rValue == null || rValue.length() == 0) {
	                          if (ResManager.getFieldID("D_POSAskPriceUpperLimit").equals(fieldID)) {
	                       	   	D_POSAskPriceUpperLimit = 0.00d;
	                          } else if (ResManager.getFieldID("D_POSAskPriceLowerLimit").equals(fieldID)) {
	                       	   	D_POSAskPriceLowerLimit = 0.00d;
	                          }
                          }
                          
                          setUpdownLimit_POS();
                    	  
                      }
                  }
               }
         };

        buySellDiffCount_Value_POS = new IQLabel_Extend() {
            private static final long serialVersionUID = 1L;
            private Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);

            @Override
            public void refresh(String fieldID, Object value, boolean bool) {
            	 // value = 1234567.999d;	
            	if(!isPOS()) {
           		 	return;
            	}
            	
                if (value != null) {
                    if (value instanceof Double) {
                    	
                        double rValue = (Double) value;
                        
                        if (rValue > 0 ) {
                            this.setText(formatter.format(value));
                           
                        } else {
                            this.setText("");
                            // bidAskDirection_Value_POS.setText(ResManager.getText("SingleQuoteScreen.CASNotApplicable"));
                        }

                        
                    } else if ("".equals(value)) {
                        this.setText("");
                    }
                }
                
               // buySellDiffCount_Value_POS.refresh(fieldID, value, bool);
            }
        };

        
        this.CAS_POSTriggerRefreshObj = new RefreshableObj() {

            @Override
            public void refresh(String fieldID, Object value) {
            	
            	
                if (ResManager.getFieldID("D_POSStatus").equals(fieldID)) {
                	if(!isPOS()) {
               		 return;
                	}
                	
                    if ("0".equals(value)) {
                        bPOS_Status = false;
                        
                    } else if ("1".equals(value)) {
                    	bPOS_Status = true;
                    } else {
                    	bPOS_Status = true;    // true is reasonable by HK  exchange
                    }
                    
                    changeLayout();
                    setUpdownLimit_POS();
                } else if (ResManager.getFieldID("D_CASStatus").equals(fieldID)) {
                	if(!isCAS()) {
                  		 return;
                   	}

                    if ("0".equals(value)) { // show it .
                        bCAS_Status = true;
                    } else if ("1".equals(value)) {
                    	bCAS_Status = true;
                    } else {
                    	bCAS_Status = false;    // false is reasonable
                    }
                    
                    changeLayout();
                }
            }
        };
        
        flagValue_POS.setHorizontalAlignment(IQLabel.CENTER);
        
        this.referPriceValue_POS.setHorizontalAlignment(IQLabel.RIGHT);
        this.priceUpperValue_POS.setHorizontalAlignment(IQLabel.RIGHT);
        this.priceLowerValue_POS.setHorizontalAlignment(IQLabel.RIGHT);
        this.bidAskDirection_Value_POS.setHorizontalAlignment(IQLabel.RIGHT);
        this.buySellDiffCount_Value_POS.setHorizontalAlignment(IQLabel.RIGHT);

        Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        this.referPriceValue_POS.setFormatter(formatter);
        
        
        this.priceUpperValue_POS.setFormatter(formatter);
        this.priceLowerValue_POS.setFormatter(formatter);
    }
    
    protected void initComponents_CAS() {
    	panel_CAS = new JPanel();
        titlePanel_CAS = new JPanel();

        buySellDiffCount_Panel_CAS = new JPanel();
        // buySellDiffCount_Panel_CAS.setOpaque(false);
        titleLabel_CAS = new IQLabel();
        
        titleLabel_CAS.setHorizontalTextPosition(IQLabel.LEFT);

        referPriceName_CAS = new IQLabel();
        referPriceValue_CAS = new IQLabel();
        priceUpperName_CAS = new IQLabel();
        priceUpperValue_CAS = new IQLabel();
        priceLowerName_CAS = new IQLabel();
        priceLowerValue_CAS = new IQLabel();

        flagName_CAS = new IQLabel();

        
        flagValue_CAS = new IQLabel();

        
        
        
        
        bidAskDirection_Value_CAS = new IQLabel() {
            private static final long serialVersionUID = 1L;

            @Override
            public void refresh(String fieldID, Object value, boolean bool) {
            	bidAskDirection_Value_POS.refresh(fieldID, value, bool);
            	 //value ="B";
            	if(!isCAS()) {
             		 return;
              	}

                if (ResManager.getFieldID("D_CASDirection").equals(fieldID) && value != null) {
                	Color valueFgColor = ResManager.getColor("ColNameColor");
                	bCAS_N_Status = false; 
                    if ("N".equalsIgnoreCase(value.toString())) {
                        bidAskDirection_Value_CAS.setText(ResManager.getText("SingleQuoteScreen.CASBuyEqualSell"));
                        
                        bCAS_N_Status = true; 
                    } else if ("B".equalsIgnoreCase(value.toString())) {
                        bidAskDirection_Value_CAS.setText(ResManager.getText("SingleQuoteScreen.CAS_Buy") + " ");
                        valueFgColor = ResManager.getColor("Buy_POS");
                    } else if ("S".equalsIgnoreCase(value.toString())) {
                        bidAskDirection_Value_CAS.setText(ResManager.getText("SingleQuoteScreen.CAS_Sell") + " ");
                        valueFgColor = ResManager.getColor("Sell_POS");
                    } else if (" ".equals(value)) {
                        bidAskDirection_Value_CAS.setText(" ");
                        
                    } else {
                        bidAskDirection_Value_CAS.setText(" ");
                        
                    }
                    
                    bidAskDirection_Value_CAS.setForeground(valueFgColor);
                    buySellDiffCount_Value_CAS.setForeground(valueFgColor);
                    
                    if(bCAS_N_Status) {
                    	buySellDiffCount_Value_CAS.setText("");
                    }
                    // buySellDiffCount_Value_CAS.setText("");
                }
                
                
            }
        };
        
        buySellDiffCount_Name_CAS = new IQLabel();
        buySellDiffCount_Value_CAS = new IQLabel_Extend() {
            private static final long serialVersionUID = 1L;
            private Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);

            @Override
            public void refresh(String fieldID, Object value, boolean bool) {
            	 // value = 1234567.999d;	
            	buySellDiffCount_Value_POS.refresh(fieldID, value, bool);
                if (value != null) {
                	if(!isCAS()) {
                 		 return;
                  	}

                    if (value instanceof Double) {
                    	
                        double rValue = (Double) value;
                        if (rValue > 0) {
                            this.setText(formatter.format(value));
                        } else {
                            this.setText("");
                            // bidAskDirection_Value_CAS.setText(ResManager.getText("SingleQuoteScreen.CASNotApplicable"));
                        }
                        
                        // System.err.println("====value=" + value +"\t text=" + this.getText());
                        
                    } else if ("".equals(value)) {
                        this.setText("");
                    }
                }
                
                
            }
        };

        
        this.CAS_POSTriggerRefreshObj = new RefreshableObj() {

            @Override
            public void refresh(String fieldID, Object value) {
            	
            	


                if (ResManager.getFieldID("D_POSStatus").equals(fieldID)) {
                	if(!isPOS()) {
                		 return;
                 	}
                    if ("0".equals(value)) {
                        bPOS_Status = false;
                        
                    } else if ("1".equals(value)) {
                    	bPOS_Status = true;
                    } else {
                    	bPOS_Status = false;    // false is reasonable
                    }
                    changeLayout();
                } else if (ResManager.getFieldID("D_CASStatus").equals(fieldID)) {
                	if(!isCAS()) {
               		 return;
                	}
                	
                    if ("0".equals(value)) {
                        bCAS_Status = false;
                        
                    } else if ("1".equals(value)) {
                    	bCAS_Status = true;
                        
                    } else {
                    	bCAS_Status = false;    // false is reasonable
                    }
                    changeLayout();
                }
                
            }
            
        };
        
        flagValue_CAS.setHorizontalAlignment(IQLabel.CENTER);
        
        this.referPriceValue_CAS.setHorizontalAlignment(IQLabel.RIGHT);
        this.priceUpperValue_CAS.setHorizontalAlignment(IQLabel.RIGHT);
        this.priceLowerValue_CAS.setHorizontalAlignment(IQLabel.RIGHT);
        this.bidAskDirection_Value_CAS.setHorizontalAlignment(IQLabel.RIGHT);
        this.buySellDiffCount_Value_CAS.setHorizontalAlignment(IQLabel.RIGHT);

        Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        this.referPriceValue_CAS.setFormatter(formatter);
        this.priceUpperValue_CAS.setFormatter(formatter);
        this.priceLowerValue_CAS.setFormatter(formatter);
    }

    public void changeLayout() {
    	
    	if(this.bCAS_Status) {
    		this.flagValue_CAS.setText(ResManager.getText("SingleQuoteScreen.CAS_Flag"));
    		if(this.isCAS()) {
    			this.createGUI_CAS();
    		}
    	} else if(this.bPOS_Status) {
    		this.flagValue_POS.setText(ResManager.getText("SingleQuoteScreen.POS_Flag"));
    		if(this.isPOS()) {
    			this.createGUI_POS();
    		}
    	}
    	
    	
    }
    

    @Override
    public void clearData() {
    	
        this.referPriceValue_CAS.setText("");
        this.priceUpperValue_CAS.setText("");
        this.priceLowerValue_CAS.setText("");
        
        this.bidAskDirection_Value_CAS.setText("");
        this.buySellDiffCount_Value_CAS.setText("");
        
        this.referPriceValue_POS.setText("");
        
        this.priceUpperValue_POS.setText("");
        this.priceLowerValue_POS.setText("");
        
        this.bidAskDirection_Value_POS.setText("");
        this.buySellDiffCount_Value_POS.setText("");
        
        D_POSBidPriceUpperLimit = 0;
        D_POSBidPriceLowerLimit = 0;
        D_POSAskPriceUpperLimit = 0;
        D_POSAskPriceLowerLimit = 0;
        
        bPOS_Status = false;
        bCAS_Status = false;
        stockCode = "";
        
        bCAS_N_Status = false;
        bPOS_N_Status = false;
        
    }

    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }
        
        fieldToComponentMap.put(ResManager.getFieldID("D_POSRefPrc"), this.referPriceValue_POS);
        
        fieldToComponentMap.put(ResManager.getFieldID("D_POSBidPriceUpperLimit"), this.priceLowerValue_POS);
        fieldToComponentMap.put(ResManager.getFieldID("D_POSBidPriceLowerLimit"), this.priceLowerValue_POS);

        fieldToComponentMap.put(ResManager.getFieldID("D_POSAskPriceUpperLimit"), this.priceUpperValue_POS);
        fieldToComponentMap.put(ResManager.getFieldID("D_POSAskPriceLowerLimit"), this.priceUpperValue_POS);

        
        fieldToComponentMap.put(ResManager.getFieldID("D_CASDirection"), this.bidAskDirection_Value_POS);
        fieldToComponentMap.put(ResManager.getFieldID("D_CASBalanceQTY"), this.buySellDiffCount_Value_POS);

        
        fieldToComponentMap.put(ResManager.getFieldID("D_CASRefPrice"), this.referPriceValue_CAS);
        fieldToComponentMap.put(ResManager.getFieldID("D_IEPRefPriceUpLimit"), this.priceUpperValue_CAS);
        fieldToComponentMap.put(ResManager.getFieldID("D_IEPRefPriceLowLimit"), this.priceLowerValue_CAS);
        fieldToComponentMap.put(ResManager.getFieldID("D_CASDirection"), this.bidAskDirection_Value_CAS);
        fieldToComponentMap.put(ResManager.getFieldID("D_CASBalanceQTY"), this.buySellDiffCount_Value_CAS);
        
        fieldToComponentMap.put(ResManager.getFieldID("D_CASStatus"), this.CAS_POSTriggerRefreshObj);
        fieldToComponentMap.put(ResManager.getFieldID("D_POSStatus"), this.CAS_POSTriggerRefreshObj);
        
        fieldVector.addAll(fieldToComponentMap.keySet());
        
        
    }

    public void regFieldsToScreen(boolean bSubmit, Screen screen) {

    	this.changeSecCode(this.screen.getCode());
        screen.regFields(this.screen.getCode(), this.getFieldIDs(), this, bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        screen.unRegFields(this.screen.getCode(), this.getFieldIDs(), this, bSubmit);
        this.clearData();
    }

    public void active() {
    	regFieldsToScreen(true, this.screen);
        setText();
        this.setColor();
        createGUI();
    }

    public void inactive() {
        unRegFieldsToScreen(true);
    }

    public void reconnect() {
        this.inactive();
        this.active();
    }

    public void setText() {
    	this.flagName_CAS.setText("");
    	this.flagValue_CAS.setText(ResManager.getText("SingleQuoteScreen.CAS_Flag"));
        this.referPriceName_CAS.setText(ResManager.getText("SingleQuoteScreen.CASRefering"));
        
        this.priceUpperName_CAS.setText(ResManager.getText("SingleQuoteScreen.CASPriceUpper"));
        this.priceLowerName_CAS.setText(ResManager.getText("SingleQuoteScreen.CASPriceLower"));
    	
        this.buySellDiffCount_Name_CAS.setText(ResManager.getText("SingleQuoteScreen.CASNotBalance"));
        
        
        this.titleLabel_CAS.setText(ResManager.getText("SingleQuoteScreen.CASTitleText"));
        this.titleLabel_CAS.setToolTipText(ResManager.getText("QuoteCASToolTips"));
//---------------------
    	this.flagName_POS.setText("");
    	this.flagValue_POS.setText(ResManager.getText("SingleQuoteScreen.POS_Flag"));

        this.referPriceName_POS.setText(ResManager.getText("SingleQuoteScreen.CASRefering"));
        
        this.priceUpperName_POS.setText(ResManager.getText("SingleQuoteScreen.CASPriceUpper"));
        this.priceLowerName_POS.setText(ResManager.getText("SingleQuoteScreen.CASPriceLower"));
    	
        this.buySellDiffCount_Name_POS.setText(ResManager.getText("SingleQuoteScreen.CASNotBalance"));
        
        this.titleLabel_POS.setText(ResManager.getText("SingleQuoteScreen.CASTitleText"));
        this.titleLabel_POS.setToolTipText(ResManager.getText("QuoteCASToolTips"));
        
    }

    public void setNameLabeBackground(Color color) {
        this.referPriceName_CAS.setOpaque(true);
        this.priceUpperName_CAS.setOpaque(true);
        this.priceLowerName_CAS.setOpaque(true);

        this.buySellDiffCount_Name_CAS.setOpaque(true);
        
        this.referPriceName_CAS.setBackground(color);
        this.priceUpperName_CAS.setBackground(color);
        this.priceLowerName_CAS.setBackground(color);

        this.buySellDiffCount_Name_CAS.setBackground(color);
        
        this.flagValue_CAS.setOpaque(true);
        this.flagValue_CAS.setBackground(color);
        
        this.flagName_CAS.setOpaque(true);
        this.flagName_CAS.setBackground(color);
        
//------------------------------------------------------
        this.referPriceName_POS.setOpaque(true);
        this.priceUpperName_POS.setOpaque(true);
        this.priceLowerName_POS.setOpaque(true);

        this.buySellDiffCount_Name_POS.setOpaque(true);
        
        this.referPriceName_POS.setBackground(color);
        this.priceUpperName_POS.setBackground(color);
        this.priceLowerName_POS.setBackground(color);

        this.buySellDiffCount_Name_POS.setBackground(color);
        
        this.flagValue_POS.setOpaque(true);
        this.flagValue_POS.setBackground(color);
        
        this.flagName_POS.setOpaque(true);
        this.flagName_POS.setBackground(color);        
    }
    
    public void setColor() {
        this.titleLabel_CAS.setForeground(ResManager.getColor("TitleTextColor"));
        this.titlePanel_CAS.setBackground(ResManager.getColor("TitleBarBGColor"));
        this.titleLabel_CAS.setIcon(ResManager.getIcon("FutureIconTip"));

        Color nameFgColor = ResManager.getColor("ColNameColor");
        Color valueFgColor = ResManager.getColor("ColNameColor");

        this.referPriceName_CAS.setForeground(nameFgColor);
        this.priceUpperName_CAS.setForeground(nameFgColor);
        this.priceLowerName_CAS.setForeground(nameFgColor);

        this.buySellDiffCount_Name_CAS.setForeground(nameFgColor);

        this.flagValue_CAS.setForeground(valueFgColor);
        this.flagName_CAS.setForeground(nameFgColor);

        this.flagName_CAS.setForeground(nameFgColor);
        
        this.referPriceValue_CAS.setForeground(valueFgColor);
        this.priceUpperValue_CAS.setForeground(valueFgColor);
        this.priceLowerValue_CAS.setForeground(valueFgColor);
        this.bidAskDirection_Value_CAS.setForeground(nameFgColor);
        this.buySellDiffCount_Value_CAS.setForeground(valueFgColor);
        
        this.setBackground(ResManager.getColor("BackgroundColour"));
        this.setNameLabeBackground(ResManager.getColor("CaptionBGColor"));
        
        buySellDiffCount_Panel_CAS.setBackground(ResManager.getColor("BackgroundColour"));
        
        
//--------------------------------------------------------------

        this.titleLabel_POS.setForeground(ResManager.getColor("TitleTextColor"));
        this.titlePanel_POS.setBackground(ResManager.getColor("TitleBarBGColor"));
        this.titleLabel_POS.setIcon(ResManager.getIcon("FutureIconTip"));

        this.referPriceName_POS.setForeground(nameFgColor);
        this.priceUpperName_POS.setForeground(nameFgColor);
        this.priceLowerName_POS.setForeground(nameFgColor);

        this.buySellDiffCount_Name_POS.setForeground(nameFgColor);

        this.flagValue_POS.setForeground(ResManager.getColor("nameFgColor"));

        
        this.flagName_POS.setForeground(ResManager.getColor("nameFgColor"));

        this.flagName_POS.setForeground(ResManager.getColor("ColNameColor"));
        
        this.referPriceValue_POS.setForeground(valueFgColor);
        this.priceUpperValue_POS.setForeground(valueFgColor);
        this.priceLowerValue_POS.setForeground(valueFgColor);
        this.bidAskDirection_Value_POS.setForeground(nameFgColor);
        this.buySellDiffCount_Value_POS.setForeground(valueFgColor);
        
        flagValue_POS.setForeground(valueFgColor);
        flagName_POS.setForeground(valueFgColor);
        
        this.setBackground(ResManager.getColor("BackgroundColour"));
        this.setNameLabeBackground(ResManager.getColor("CaptionBGColor"));
        
        buySellDiffCount_Panel_POS.setBackground(ResManager.getColor("BackgroundColour"));
    }

    public void setFont() {

    	Font directionNameFont = ResManager.getFont("FieldTitleFont");
        Font nameFont = ResManager.getFont("FieldNameFont");
        Font valueFont = ResManager.getFont("FieldValueFont");
        
        titleLabel_CAS.setBaseFont(ResManager.getFont("TitleBarSmallFont"));
        titleLabel_POS.setBaseFont(ResManager.getFont("TitleBarSmallFont"));
        
        setFont(nameFont, valueFont, directionNameFont);
    }

    public void setFont(Font nameFont, Font valueFont, Font directionValueFont) {
        this.referPriceName_CAS.setBaseFont(nameFont);
        this.priceUpperName_CAS.setBaseFont(nameFont);
        this.priceLowerName_CAS.setBaseFont(nameFont);

        this.buySellDiffCount_Name_CAS.setBaseFont(nameFont);

        this.flagValue_CAS.setBaseFont(nameFont);

        this.referPriceValue_CAS.setBaseFont(valueFont);
        this.priceUpperValue_CAS.setBaseFont(valueFont);
        this.priceLowerValue_CAS.setBaseFont(valueFont);
        this.bidAskDirection_Value_CAS.setBaseFont(directionValueFont);
        this.buySellDiffCount_Value_CAS.setBaseFont(valueFont);

//---------------------
        this.referPriceName_POS.setBaseFont(nameFont);
        this.priceUpperName_POS.setBaseFont(nameFont);
        this.priceLowerName_POS.setBaseFont(nameFont);

        this.buySellDiffCount_Name_POS.setBaseFont(nameFont);

        this.flagValue_POS.setBaseFont(nameFont);

        this.referPriceValue_POS.setBaseFont(valueFont);
        this.priceUpperValue_POS.setBaseFont(valueFont);
        this.priceLowerValue_POS.setBaseFont(valueFont);
        
        this.bidAskDirection_Value_POS.setBaseFont(directionValueFont);
        
        this.buySellDiffCount_Value_POS.setBaseFont(valueFont);
        
    }

}
