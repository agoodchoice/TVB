package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.fieldstruct.DividendListStruct;
import com.etnet.storage.struct.fieldstruct.DividendStruct;
import com.etnet.storage.struct.fieldstruct.FieldStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.HandCursorLabelMouseListener;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.menubar.IQSeparator;
import com.etnet.ui.miq.ScreenViewType;
import com.etnet.ui.translog.Util;
import com.etnet.utilities.StringUtil;

/**
 * This panel display data reminder of security.
 * 
 * @author IQ team
 */
public class DataReminderPanel extends IQPanel {
    private static final int TYPE_DIVIDEND = 0;
    private static final int TYPE_DISCLOSURE = 1;
    private static final int TYPE_FUND = 2;
    private Map<JComponent, Integer> typeMap = new HashMap<JComponent, Integer>();
    TabPanel parentPanel = null;
    
    Font dataReminderFont = null;
    Color captionBGColor = ResManager.getColor("CaptionBGColor");
    Color textColor = ResManager.getColor("ColNameColor");
    Color textDivLinkColor = ResManager.getColor("TextDivLinkColor");

    private IQLabel dividendTitleLabel = null;
    private ArrayList<IQLabel> dividendContent_01 = null;
    private ArrayList<IQLabel> dividendContent_02 = null;
    private ArrayList<IQLabel> dividendContent_03 = null;

    private IQLabel upTitleLabel;
    private IQLabel upContent_01;
    private IQLabel upContent_02;

    
    private IQLabel downTitleLabel;
    private IQLabel downContent_01;
    private IQLabel downContent_02;

    private IQLabel dataLabel;
    //private DividendAnnoStruct diviAnnoStruct = new DividendAnnoStruct();
    private DividendListStruct dividendListStruct = null;
    private DisclosureInterestsStruct discInterStruct = null;// new DisclosureInterestsStruct();
    private FundRaisingStruct fundRaisingStruct = null;// new FundRaisingStruct();

    private SimpleDateFormat srcDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S"); // 2009-11-30 00:00:00.0
    private SimpleDateFormat desDateFormat = new SimpleDateFormat("dd/MM/yyyy");
    private ImageIcon imageIcon = ResManager.getIcon(StaticConst.ICON_LINK_ARROW_02);

    // private static final String BLANK_LONG = "   ";
    // private static final String BLANK_SHORT = "  ";
    private static String BLANK_LONG = "   ";
    private static String BLANK_SHORT = "  ";
    private static String BLANK_SHORT_MED = " ";
    private String dividendText = "";
    private String dividendFromTo = "";
    private String ExDateText = "";
    private String PayableDateText = "";
    private String DisclosureText = "";
    private String FundText = "";
    private String FundRaisedText = "";
    private String FundPriceText = "";
    private String FundPurposeText = "";
    private String nonDataStr = "";

    public void setParentPanel(TabPanel parentPanel) {
    	this.parentPanel = parentPanel;
    }
    
    private MouseListener mouseMonitor = new HandCursorLabelMouseListener(true) {
        @Override
        public void mouseClicked(MouseEvent e) {
            if (!isEmpty(e)) {

                Integer type = typeMap.get(e.getSource());
                if (type != null) {
                    if (type == TYPE_DIVIDEND) {
                        String key = StaticConst.URL_CI_DIVIDEND;
                        String[] params = { screen.getCode() };
                        IQController.openWebLink(key, params);
                    } else if (type == TYPE_DISCLOSURE) {
                        String key = StaticConst.URL_CI_SDI;
                        String[] params = { screen.getCode() };
                        IQController.openWebLink(key, params);
                    } else if (type == TYPE_FUND) {
                        String key = StaticConst.URL_CI_FUND_RAISING;
                        String[] params = { screen.getCode() };
                        IQController.openWebLink(key, params);
                    }
                }
            }
        }
    };

    public DataReminderPanel(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    private void createGUI() {
    	dividendTitleLabel = new IQLabel();
    	
        upTitleLabel = new IQLabel();
        upContent_01 = new IQLabel();
        upContent_02 = new IQLabel();

        downTitleLabel = new IQLabel();
        downContent_01 = new IQLabel();
        downContent_02 = new IQLabel();

        dividendTitleLabel.addMouseListener(mouseMonitor);
        
        upTitleLabel.addMouseListener(mouseMonitor);
        downTitleLabel.addMouseListener(mouseMonitor);

        dividendTitleLabel.setIcon(imageIcon);
        upTitleLabel.setForeground(textDivLinkColor);
        dividendTitleLabel.setForeground(textDivLinkColor);
        
        upTitleLabel.setIcon(imageIcon);
        downTitleLabel.setIcon(imageIcon);

        dataLabel = new IQLabel() {
            @Override
            public void refresh(String fieldID, Object value) {
                if(value != null && (value instanceof DividendListStruct)) {
                	DividendListStruct structs = (DividendListStruct)value;
                	DataReminderPanel.this.dividendListStruct = structs;
                	refreshData();
                	DataReminderPanel.this.layoutGUI();
                	return;
                }
                
                String[] contentStr = null;
                if (value != null ) {
                    try {
                        contentStr = StringUtil.buildCsvArray((String) value);
                    } catch (Exception e) {
                        contentStr = null;
                        e.printStackTrace();
                    }
                }

                if (contentStr != null) {
                    if (fieldID.equals(ResManager.getFieldID("DisclosureofInterests"))) {
                        if (contentStr.length == 4) {
                        	discInterStruct = new DisclosureInterestsStruct();
                            discInterStruct.setDate(parseDate(contentStr[0]));
                            discInterStruct.setEnDirectorName(contentStr[1].replace("&amp;", "&"));
                            discInterStruct.setTcDirectorName(contentStr[2].replace("&amp;", "&"));
                            discInterStruct.setScDirectorName(contentStr[3].replace("&amp;", "&"));
                            discInterStruct.setEmpty(false);
                        } else {
                            System.err.println("Disclosure Interests CSV data err !");
                        }
                        
                        refreshData();
                        DataReminderPanel.this.layoutGUI();

                    } else if (fieldID.equals(ResManager.getFieldID("FundRaising"))) {
                        if (contentStr.length == 8) {
                        	fundRaisingStruct = new FundRaisingStruct();
                            fundRaisingStruct.setDate(parseDate(contentStr[0]));
                            fundRaisingStruct.setTcPurpose(contentStr[1]);
                            fundRaisingStruct.setScPurpose(contentStr[2]);
                            fundRaisingStruct.setEnPurpose(contentStr[3]);
                            fundRaisingStruct.setPriceCurrency(contentStr[4]);

                            Double price = null;
                            try {
                                price = Double.parseDouble(contentStr[5]);
                            } catch (NumberFormatException e) {
                                price = null;
                            }
                            fundRaisingStruct.setPrice(Util.priceFormatForMarketView(price, 3, Util.NONEGATIVESIGN,
                                                                                     true));

                            fundRaisingStruct.setRaisedCurrency(contentStr[6]);

                            Long raised = null;
                            try {
                                raised = Long.parseLong(contentStr[7]);
                            } catch (NumberFormatException e) {
                                raised = null;
                            }
                            fundRaisingStruct.setRaised(Util.bigNumVolumeFormat(raised));

                            fundRaisingStruct.setEmpty(false);
                        } else {
                            System.err.println("Fund Raising CSV data err !");
                        }
                        
                        refreshData();
                        DataReminderPanel.this.layoutGUI();

                    }

                }
            }
        };

        this.layoutGUI();
    }

    protected void layoutGUI() {
        switch (screen.getScreenViewType()) {
        case MIQ_DQ:
        {
        	if(this.parentPanel != null) {
        		layoutDQ();
        	}
            break;
        }
        case MIQ: {
        	if(this.parentPanel != null) {
        		layoutMIQ();
        	}
            break;
        }
        default: {
        	if(this.parentPanel != null) {
        		layoutFIQ();
        	}
            break;
        }
        }
    }

    
    private void layoutDQ() {
    	int totalLines = 0;
    	double lineHeight = 17.5d;
    	int spliteAmount = 0;
    	if(this.dividendListStruct != null) {
    		totalLines += this.dividendListStruct.size() * 2 ;
    		spliteAmount += this.dividendListStruct.size();
    	}
    	    	
    	if(this.discInterStruct != null) {
    		totalLines += 1 * 2;
    		spliteAmount += 1;
    	}

    	if(this.fundRaisingStruct != null) {
    		totalLines += 1 * 2;
    		spliteAmount += 1;
    	}
    	
    	ArrayList<JSeparator> splitLines = new ArrayList<JSeparator>();
    	for(int i = 0; i < spliteAmount; i++) {
    		JSeparator valueSplitLine = new JSeparator(SwingConstants.HORIZONTAL);
    		Color gridLineColor = ResManager.getColor("GridLineColor");
    		valueSplitLine.setForeground(gridLineColor);
    		splitLines.add(valueSplitLine);
    	}
    	
    	if(totalLines < 2) {
    		totalLines = 2;
    	}
    	
    	double[] linesLayout = new double[totalLines  + spliteAmount];
    	
    	int layoutIndex = 0;
    	if(this.dividendListStruct != null) {
	    	while(layoutIndex < this.dividendListStruct.size() * 3) {
	    		linesLayout[layoutIndex++] = TableLayout.FILL;
	    		linesLayout[layoutIndex++] = TableLayout.FILL;
	    		// linesLayout[layoutIndex++] = TableLayout.FILL;
	    		linesLayout[layoutIndex++] = 1;
	    	}
    	}
    	
    	if(this.discInterStruct != null ) {
    		linesLayout[layoutIndex++] = TableLayout.FILL;
    		linesLayout[layoutIndex++] = TableLayout.FILL;
    		linesLayout[layoutIndex++] = 1;
    	}
    	
    	if(this.fundRaisingStruct != null ) {
    		linesLayout[layoutIndex++] = TableLayout.FILL;
    		linesLayout[layoutIndex++] = TableLayout.FILL;
    		linesLayout[layoutIndex++] = 1;
    	}
    	
    	linesLayout[linesLayout.length -1] = 0.00d;
    	
        final double BW = 265D;
        // double width = 265D;
        
        this.removeAll();
        
        if(ResManager.getLanguage()== ResManager.ENG) {
            this.setLayout(new TableLayout(new double[][] { { 1, 33 / BW, TableLayout.FILL },
            	linesLayout }));
        }else {
            this.setLayout(new TableLayout(new double[][] { { 1, 39 / BW, TableLayout.FILL },
            	linesLayout }));
        }
        
        if(this.parentPanel != null) {
        	this.parentPanel.invalidate();
        	this.parentPanel.repaint();
        }
        
        int autoVerticalLayoutIndex = 0;
        int seperateIndex4Layout = 0;
        if(this.dividendListStruct != null){
	        for(int index=0; index < this.dividendListStruct.size(); index++ ) {
	        	
	        	if(index==0) {
	        		this.add(this.dividendTitleLabel, "1, " + autoVerticalLayoutIndex);
	        	}
	        	
	        	this.add(this.dividendContent_01.get(index), "2, " + autoVerticalLayoutIndex++);
	        	this.add(this.dividendContent_02.get(index), "2, " + autoVerticalLayoutIndex++);
	
	        	if(index != this.dividendListStruct.size() - 1) {
	        		this.add(splitLines.get(seperateIndex4Layout++), "2, " + autoVerticalLayoutIndex++ );
	        	}else if (this.discInterStruct != null || this.fundRaisingStruct != null) {
	        		this.add(splitLines.get(seperateIndex4Layout++), "1, " + autoVerticalLayoutIndex +  ",2, " + autoVerticalLayoutIndex++ );
	        	}
	        	
	        }
        }
        
        if(this.fundRaisingStruct != null ) {
        	this.add(this.downTitleLabel, "1, " + autoVerticalLayoutIndex);
        	this.add(downContent_01, "2, " + autoVerticalLayoutIndex++);
        	this.add(downContent_02, "2, " + autoVerticalLayoutIndex++);
        	
        	if (this.discInterStruct != null) {
         		this.add(splitLines.get(seperateIndex4Layout++), "1, " + autoVerticalLayoutIndex +  ",2, " + autoVerticalLayoutIndex++ );
         	}

        }

        if(this.discInterStruct != null ) {
	        this.add(upTitleLabel, "1, " + autoVerticalLayoutIndex);
	        this.add(upContent_01, "2, " + autoVerticalLayoutIndex++);
	    }
        
    	if(this.parentPanel != null) {
    		
    		double remindeHeight = totalLines * lineHeight + spliteAmount-1;
    		if(totalLines <= 2 ) {
    			remindeHeight =37 - 10;
    		}
    		
    		this.parentPanel.changeHeight(remindeHeight);
    	}


    }
    
    private void layoutMIQ() {
    	// Step 01: calculate the parent container height
    	// double totalHeight = 0.00d;
    	int totalLines = 0;
    	double lineHeight = 17.5d;
    	lineHeight = 19.5d;
    	//lineHeight = 20d;
    	int spliteAmount = 0;
    	if(this.dividendListStruct != null) {
    		// totalHeight += this.dividendListStruct.size() * lineHieght;
    		// totalLines += this.dividendListStruct.size() * 3 ;
    		totalLines += this.dividendListStruct.size() * 2 ;
    		spliteAmount += this.dividendListStruct.size();
    	}
    	    	
    	if(this.discInterStruct != null) {
    		// totalHeight += lineHieght;  
    		totalLines += 1 * 2;
    		spliteAmount += 1;
    	}

    	if(this.fundRaisingStruct != null) {
    		// totalHeight += lineHieght;
    		totalLines += 1 * 2;
    		spliteAmount += 1;
    	}
    	
    	//SpliteLine separators[] = new  SpliteLine[spliteAmount];
    	ArrayList<JSeparator> splitLines = new ArrayList<JSeparator>();
    	//valueSplitLine.setForeground(gridLineColor);
    	//Color gridLineColor = ResManager.getColor("GridLineColor");
    	for(int i = 0; i < spliteAmount; i++) {
    		JSeparator valueSplitLine = new JSeparator(SwingConstants.HORIZONTAL);
    		Color gridLineColor = ResManager.getColor("GridLineColor");
    		//gridLineColor = Color.RED;
    		valueSplitLine.setForeground(gridLineColor);
    		splitLines.add(valueSplitLine);
    	}
    	
    	if(totalLines < 2) {
    		totalLines = 2;
    	}
    	
    	double[] linesLayout = new double[totalLines  + spliteAmount];
    	
    	int layoutIndex = 0;
    	//while(layoutIndex < this.dividendListStruct.size() * 4) {
    	while(this.dividendListStruct != null && layoutIndex < this.dividendListStruct.size() * 3) {
    		linesLayout[layoutIndex++] = TableLayout.FILL;
    		linesLayout[layoutIndex++] = TableLayout.FILL;
    		// linesLayout[layoutIndex++] = TableLayout.FILL;
    		linesLayout[layoutIndex++] = 1;
    	}
    	
    	if(this.fundRaisingStruct != null ) {
    		linesLayout[layoutIndex++] = TableLayout.FILL;
    		linesLayout[layoutIndex++] = TableLayout.FILL;
    		linesLayout[layoutIndex++] = 1;
    	}
    	
    	if(this.discInterStruct != null ) {
    		linesLayout[layoutIndex++] = TableLayout.FILL;
    		linesLayout[layoutIndex++] = TableLayout.FILL;
    		linesLayout[layoutIndex++] = 1;
    	}
    	
    	linesLayout[linesLayout.length -1] = 0.00d;
    	
        final double BW = 265D;
        // double width = 265D;
        
        this.removeAll();
        
        if(ResManager.getLanguage()== ResManager.ENG) {
            this.setLayout(new TableLayout(new double[][] { { 1, 33 / BW, TableLayout.FILL },
            	linesLayout }));
        }else {
            this.setLayout(new TableLayout(new double[][] { { 1, 43 / BW, TableLayout.FILL },
            	linesLayout }));
        }
        
        int autoVerticalLayoutIndex = 0;
        int seperateIndex4Layout = 0;
        
        if(this.dividendListStruct != null) {
	        for(int index=0; index < this.dividendListStruct.size(); index++ ) {
	        	if(index==0) {
	        		this.add(this.dividendTitleLabel, "1, " + autoVerticalLayoutIndex);
	        	}
	        	
	        	this.add(this.dividendContent_01.get(index), "2, " + autoVerticalLayoutIndex++);
	        	this.add(this.dividendContent_02.get(index), "2, " + autoVerticalLayoutIndex++);
	        	//this.add(this.dividendContent_03.get(index), "2, " + autoVerticalLayoutIndex++);
	
	        	if(index != this.dividendListStruct.size() - 1) {
	        		this.add(splitLines.get(seperateIndex4Layout++), "2, " + autoVerticalLayoutIndex++ );
	        	}else if (this.discInterStruct != null || this.fundRaisingStruct != null) {
	        		this.add(splitLines.get(seperateIndex4Layout++), "1, " + autoVerticalLayoutIndex +  ",2, " + autoVerticalLayoutIndex++ );
	        	}
	        }
        }
        
        if(this.fundRaisingStruct != null ) {
        	this.add(this.downTitleLabel, "1, " + autoVerticalLayoutIndex);
        	this.add(downContent_01, "2, " + autoVerticalLayoutIndex++);
        	this.add(downContent_02, "2, " + autoVerticalLayoutIndex++);
        	
        	if (this.discInterStruct != null) {
         		this.add(splitLines.get(seperateIndex4Layout++), "1, " + autoVerticalLayoutIndex +  ",2, " + autoVerticalLayoutIndex++ );
         	}

        }

        if(this.discInterStruct != null ) {
	        this.add(upTitleLabel, "1, " + autoVerticalLayoutIndex);
	        this.add(upContent_01, "2, " + autoVerticalLayoutIndex++);
	        //this.add(upContent_02, "2, " + autoVerticalLayoutIndex++);
	    }
        
    	if(this.parentPanel != null) {
    		
    		double remindeHeight = totalLines * lineHeight + spliteAmount-1;
    		if(totalLines <= 2 ){
    			remindeHeight =37;
    		}
    		
    		this.parentPanel.changeHeight(remindeHeight);
    		
    	}

    }

    private void layoutFIQ() {
    	// Step 01: calculate the parent container height
    	// double totalHeight = 0.00d;
    	int totalLines = 0;
    	double lineHeight = 17.5d;
    	//lineHeight = 20d;
    	int spliteAmount = 0;
    	if(this.dividendListStruct != null) {
    		// totalHeight += this.dividendListStruct.size() * lineHieght;
    		totalLines += this.dividendListStruct.size() * 3 ;
    		spliteAmount += this.dividendListStruct.size();
    	}
    	    	
    	if(this.discInterStruct != null) {
    		// totalHeight += lineHieght;  
    		totalLines += 1 * 2;
    		spliteAmount += 1;
    	}

    	if(this.fundRaisingStruct != null) {
    		// totalHeight += lineHieght;
    		totalLines += 1 * 2;
    		spliteAmount += 1;
    	}
    	
    	//SpliteLine separators[] = new  SpliteLine[spliteAmount];
    	//SwingConstants.HORIZONTAL
    	ArrayList<JSeparator> splitLines = new ArrayList<JSeparator>();
    	//valueSplitLine.setForeground(gridLineColor);
    	//Color gridLineColor = ResManager.getColor("GridLineColor");
    	for(int i = 0; i < spliteAmount; i++) {
    		JSeparator valueSplitLine = new JSeparator(SwingConstants.HORIZONTAL);
    		Color gridLineColor = ResManager.getColor("GridLineColor");
    		//gridLineColor = Color.RED;
    		valueSplitLine.setForeground(gridLineColor);
    		splitLines.add(valueSplitLine);
    	}
    	
    	if(totalLines < 3) {
    		totalLines = 3;
    	}
    	

    	
    	double[] linesLayout = new double[totalLines  + spliteAmount];
    	
    	int layoutIndex = 0;
    	if( this.dividendListStruct != null) {
	    	while(layoutIndex < this.dividendListStruct.size() * 4) {
	    		linesLayout[layoutIndex++] = TableLayout.FILL;
	    		linesLayout[layoutIndex++] = TableLayout.FILL;
	    		linesLayout[layoutIndex++] = TableLayout.FILL;
	    		linesLayout[layoutIndex++] = 1;
	    	}
    	}
    	
    	if(this.fundRaisingStruct != null ) {
    		linesLayout[layoutIndex++] = TableLayout.FILL;
    		linesLayout[layoutIndex++] = TableLayout.FILL;
    		linesLayout[layoutIndex++] = 1;
    	}
    	
    	if(this.discInterStruct != null ) {
    		linesLayout[layoutIndex++] = TableLayout.FILL;
    		linesLayout[layoutIndex++] = TableLayout.FILL;
    		linesLayout[layoutIndex++] = 1;
    	}
    	
    	linesLayout[linesLayout.length -1] = 0.00d;
    	
        final double BW = 410D;
        
        this.removeAll();
        this.setLayout(new TableLayout(new double[][] { { 5, 70 / BW, TableLayout.FILL },
        	linesLayout }));
        
        int autoVerticalLayoutIndex = 0;
        int seperateIndex4Layout = 0;
        if( this.dividendListStruct != null) {
	        for(int index=0; index < this.dividendListStruct.size(); index++ ) {
	        	if(index==0){
	        		this.add(this.dividendTitleLabel, "1, " + autoVerticalLayoutIndex);
	        	}
	        	
	        	this.add(this.dividendContent_01.get(index), "2, " + autoVerticalLayoutIndex++ );
	        	this.add(this.dividendContent_02.get(index), "2, " + autoVerticalLayoutIndex++ );
	        	this.add(this.dividendContent_03.get(index), "2, " + autoVerticalLayoutIndex++ );
	
	        	if(index != this.dividendListStruct.size() - 1) {
	        		this.add(splitLines.get(seperateIndex4Layout++), "2, " + autoVerticalLayoutIndex++ );
	        	} else if (this.discInterStruct != null || this.fundRaisingStruct != null) {
	        		this.add(splitLines.get(seperateIndex4Layout++), "1, " + autoVerticalLayoutIndex +  ",2, " + autoVerticalLayoutIndex++ );
	        	}
	        }
        }
        
        if(this.fundRaisingStruct != null ) {
        	this.add(this.downTitleLabel, "1, " + autoVerticalLayoutIndex);
        	this.add(downContent_01, "2, " + autoVerticalLayoutIndex++);
        	this.add(downContent_02, "2, " + autoVerticalLayoutIndex++);
        	if (this.discInterStruct != null) {
         		this.add(splitLines.get(seperateIndex4Layout++), "1, " + autoVerticalLayoutIndex +  ",2, " + autoVerticalLayoutIndex++ );
         	}
        }

        if(this.discInterStruct != null ) {
	        this.add(upTitleLabel, "1, " + autoVerticalLayoutIndex);
	        this.add(upContent_01, "2, " + autoVerticalLayoutIndex++);
	    }

        if(this.parentPanel != null) {
        	this.parentPanel.invalidate();
        	this.parentPanel.repaint();
        }
        
    	if(this.parentPanel != null) {
    		if(totalLines <=3) {
    			// System.err.println("---FIQ-----totalLines * lineHeight=" + totalLines * lineHeight);
    			this.parentPanel.changeHeight(totalLines * lineHeight -10); // 52.5 - 10
    		}else {
    			this.parentPanel.changeHeight(totalLines * lineHeight );
    		}
    	}
    	
    }

    protected void refreshData(DividendListStruct structsList) {
    	int showDataSize  =  structsList.size();
    	if(dividendContent_01 != null) {
    		dividendContent_01.clear();
    	}else {
    		dividendContent_01 = new ArrayList<IQLabel>(showDataSize);	
    	}

    	if(dividendContent_02 != null) {
    		dividendContent_02.clear();
    	}else {
    		dividendContent_02 = new ArrayList<IQLabel>(showDataSize);	
    	}

    	if(dividendContent_03 != null) {
    		dividendContent_03.clear();
    	}else {
    		dividendContent_03 = new ArrayList<IQLabel>(showDataSize);	
    	}
    	
//    	dataReminderFont = ResManager.getFont("DataReminderFont");
//        // dataReminderFont = ResManager.getFont("WarCBBCTurnoverSummaryNameFont");
//    	if(screen.getScreenViewType() == ScreenViewType.MIQ ) { 
//    		dataReminderFont = ResManager.getFont("DataReminderFont_MIQ");
//    		
//    	} else if(screen.getScreenViewType() == ScreenViewType.MIQ_DQ ) {
//    		dataReminderFont = ResManager.getFont("MedSingleQuoteScreen.DataReminderFont");
//    	}
    	
    	
    	this.setFont();
    	this.setText();
    	this.setColor();
    	
        this.dividendTitleLabel.setText(this.dividendText);
        this.dividendTitleLabel.setFont(this.dataReminderFont);
        this.dividendTitleLabel.setIcon(imageIcon);
        this.dividendTitleLabel.setForeground(textDivLinkColor);
        this.dividendTitleLabel.setBackground(captionBGColor);
        
        
        typeMap.put(this.dividendTitleLabel, DataReminderPanel.TYPE_DIVIDEND);
        
        
        
    	for(int index = 0; index < showDataSize; index++ ) {
            DividendStruct structs = structsList.get(index);
            IQLabel lable_01 = new IQLabel();
            lable_01.setFont(this.dataReminderFont);
            lable_01.setForeground(textColor);
            lable_01.setBackground(captionBGColor);
            
            
            lable_01.setText(structs.getParticular(ResManager.getLanguage()));
            dividendContent_01.add(lable_01);
            
            if (screen.isBelongToFIQ()) {
            	IQLabel lable_02 = new IQLabel();
            	lable_02.setFont(this.dataReminderFont);
            	lable_02.setForeground(textColor);
            	lable_02.setBackground(captionBGColor);
            	
            	lable_02.setText(ExDateText + BLANK_SHORT + structs.getExDate() + BLANK_LONG
                        + PayableDateText + BLANK_SHORT + structs.getPayableDate());
            	dividendContent_02.add(lable_02);
            } else {
            	IQLabel lable_02 = new IQLabel();
            	lable_02.setFont(this.dataReminderFont);
            	lable_02.setForeground(textColor);
            	lable_02.setBackground(captionBGColor);
            	String txt = ExDateText + structs.getExDate() + BLANK_SHORT_MED + PayableDateText
                        + structs.getPayableDate();
            	
            	lable_02.setText(txt);
            	dividendContent_02.add(lable_02);
            }
            
           // String dividendString =  
            IQLabel lable_03 = new IQLabel();
           if(structs.getBookClosedToDate() != null && structs.getBookClosedToDate().length() > 0){
	            lable_03.setText(dividendFromTo + BLANK_SHORT + structs.getBookClosedFromDate() 
	            			 +  structs.getBookClosedToDate());
           } else {
        	   lable_03.setText(dividendFromTo + BLANK_SHORT + structs.getBookClosedFromDate()); 
           }
            
            lable_03.setFont(this.dataReminderFont);
            lable_03.setForeground(textColor);
            lable_03.setBackground(captionBGColor);
            
            dividendContent_03.add(lable_03);


    	}
    }
    
    private void refreshData() {
        typeMap.clear();

        if (this.dividendListStruct != null) {
            refreshData(this.dividendListStruct);
        }
        
        if (this.discInterStruct != null) {
            upTitleLabel.setText(DisclosureText);
            upTitleLabel.setIcon(imageIcon);
            upContent_01.setText(discInterStruct.getDate() + BLANK_LONG
                    + discInterStruct.getDirectorName(ResManager.getLanguage()));
            typeMap.put(upTitleLabel, DataReminderPanel.TYPE_DISCLOSURE);
        }
        
        if (this.fundRaisingStruct!= null) {
            downTitleLabel.setText(FundText);
            downTitleLabel.setIcon(imageIcon);
            
            if (screen.isBelongToFIQ()) {
	            downContent_01.setText(fundRaisingStruct.getDate() + BLANK_LONG + FundRaisedText + BLANK_SHORT
	                    + fundRaisingStruct.getRaisedCurrency() + BLANK_SHORT + fundRaisingStruct.getRaised());
            
	            downContent_02.setText(FundPriceText + BLANK_SHORT + fundRaisingStruct.getPriceCurrency()
                    + BLANK_SHORT + fundRaisingStruct.getPrice() + BLANK_LONG + FundPurposeText + BLANK_SHORT
                    + fundRaisingStruct.getPurpose(ResManager.getLanguage()));
            }else {
	            downContent_01.setText(fundRaisingStruct.getDate() + BLANK_SHORT_MED + FundRaisedText + ""
	                    + fundRaisingStruct.getRaisedCurrency() + BLANK_SHORT_MED + fundRaisingStruct.getRaised());
            
	            downContent_02.setText(FundPriceText + "" + fundRaisingStruct.getPriceCurrency()
                    + BLANK_SHORT_MED + fundRaisingStruct.getPrice() + BLANK_SHORT_MED + FundPurposeText + BLANK_SHORT_MED
                    + fundRaisingStruct.getPurpose(ResManager.getLanguage()));
            	
            }
            typeMap.put(downTitleLabel, DataReminderPanel.TYPE_FUND);
        }
        
        
    }

    public String parseDate(String dataStr) {
        String date = "";
        if ((dataStr != null) && (!dataStr.trim().equals(""))) {
            try {
                date = desDateFormat.format(srcDateFormat.parse(dataStr));
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        return date;
    }

    public void setColor() {
        captionBGColor = ResManager.getColor("CaptionBGColor");
        textColor = ResManager.getColor("ColNameColor");
        textDivLinkColor = ResManager.getColor("TextDivLinkColor");

        this.setBackground(captionBGColor);
        upTitleLabel.setForeground(textDivLinkColor);
        upContent_01.setForeground(textColor);
        upContent_02.setForeground(textColor);

		upContent_01.setBackground(captionBGColor);
		upContent_02.setBackground(captionBGColor);
        upTitleLabel.setBackground(captionBGColor);

        
        downTitleLabel.setForeground(textDivLinkColor);
        downContent_01.setForeground(textColor);
        downContent_02.setForeground(textColor);
		downContent_01.setBackground(captionBGColor);
		downContent_02.setBackground(captionBGColor);
        downTitleLabel.setBackground(captionBGColor);
		
        this.dividendTitleLabel.setForeground(textDivLinkColor);

        if(dividendContent_01 != null && dividendContent_02 != null && dividendContent_03 != null) {
	        for(int index =0; index < dividendContent_01.size(); index++) {
	        	IQLabel label = dividendContent_01.get(index);
	        	label.setForeground(textColor);
	        	label.setBackground(captionBGColor);
	        }
	
	        for(int index =0; index < dividendContent_02.size(); index++) {
	        	IQLabel label = dividendContent_02.get(index);
	        	label.setForeground(textColor);
	        	label.setBackground(captionBGColor);
	        }
	
	        for(int index =0; index < dividendContent_03.size(); index++) {
	        	IQLabel label = dividendContent_03.get(index);
	        	label.setForeground(textColor);
	        	label.setBackground(captionBGColor);
	        }
        }
        
        this.setIcon();
    }

    private void setIcon() {
        imageIcon = ResManager.getIcon(StaticConst.ICON_LINK_ARROW_02);
        if (screen.isBelongToFIQ()) {
        } else {
            imageIcon = null;
        }
    }

    public void setFont() {
        
        switch (screen.getScreenViewType()) {
	        case MIQ_DQ:
	            dataReminderFont = ResManager.getFont("MedMutiSingleQuoteScreen.DataReminderFont");
	            break;
	        case MIQ: {
	            dataReminderFont = ResManager.getFont("MedSingleQuoteScreen.DataReminderFont");
	            break;
	        }
	        default: {
	            dataReminderFont = ResManager.getFont("DataReminderFont");
	            break;
	        }
        }

        // dataReminderFont = ResManager.getFont("DataReminderFont");
        
        upTitleLabel.setBaseFont(dataReminderFont);
        upContent_01.setBaseFont(dataReminderFont);
        upContent_02.setBaseFont(dataReminderFont);

        downTitleLabel.setBaseFont(dataReminderFont);
        downContent_01.setBaseFont(dataReminderFont);
        downContent_02.setBaseFont(dataReminderFont);
        
        this.dividendTitleLabel.setBaseFont(dataReminderFont);
    }

    public void setText() {
        dividendText = ResManager.getText("SingleQuoteScreen.Dividend");
        
        dividendFromTo = ResManager.getText("SQ.BookCloseData");
        
        ExDateText = ResManager.getText("SingleQuoteScreen.ExDate");
        
        if (screen.isBelongToFIQ()) {
            PayableDateText = ResManager.getText("SingleQuoteScreen.PayableDate");
        } else {
            PayableDateText = ResManager.getText("MedSingleQuoteScreen.PayableDate");
            ExDateText = ResManager.getText("MedSingleQuoteScreen.ExDate");
            dividendText = ResManager.getText("MedSingleQuoteScreen.Dividend");
        }
        DisclosureText = ResManager.getText("SingleQuoteScreen.Disclosure");
        FundText = ResManager.getText("SingleQuoteScreen.Fund");
        FundRaisedText = ResManager.getText("SingleQuoteScreen.FundRaised");
        FundPriceText = ResManager.getText("SingleQuoteScreen.FundPrice");
        FundPurposeText = ResManager.getText("SingleQuoteScreen.FundPurpose");
        nonDataStr = ResManager.getText("SingleQuoteScreen.NonData");
        if (screen.isBelongToFIQ()) {
        } else {
            dividendText = ResManager.getText("MedSingleQuoteScreen.Dividend");
        }
        
        this.dividendTitleLabel.setText(dividendText);
    }

    @Override
    public void clearData() {
    	
        upTitleLabel.setIcon(null);
        upTitleLabel.setText("");
        upContent_01.setText("");
        upContent_02.setText("");
        
        downTitleLabel.setIcon(null);
        downTitleLabel.setText("");
        downContent_01.setText("");
        downContent_02.setText("");

        this.dividendTitleLabel.setText("");
        this.dividendTitleLabel.setIcon(null); 
        
        
        this.removeAll();
        typeMap.clear();
        
        if(this.dividendListStruct != null) {
        	this.dividendListStruct.clear();
        }
        
        this.discInterStruct = null;
        this.fundRaisingStruct = null;
        
        
    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }
        fieldToComponentMap.clear();

//        fieldToComponentMap.put("224", dataLabel);
//        fieldToComponentMap.put("458", dataLabel);
        
        fieldToComponentMap.put(ResManager.getFieldID("DividendAnnouncement"), dataLabel);
        fieldToComponentMap.put(ResManager.getFieldID("DisclosureofInterests"), dataLabel);
        fieldToComponentMap.put(ResManager.getFieldID("FundRaising"), dataLabel);
        
        this.fieldVector.addAll(fieldToComponentMap.keySet());
    }

    class DividendAnnoStruct implements FieldStruct {
        private String enParticular;
        private String scParticular;
        private String tcParticular;
        private String exDate;
        private String payableDate;
        private boolean isEmpty = true;

        public void clearData() {
            enParticular = "";
            scParticular = "";
            tcParticular = "";
            exDate = "";
            payableDate = "";
            isEmpty = true;
        }

        public String getParticular(int lang) {
            // switch (lang)
            // {
            // case ResManager.ENG:
            // return this.getEnParticular();
            // case ResManager.SC:
            // return this.getScParticular();
            // case ResManager.TC:
            // return this.getTcParticular();
            // default:
            // return "";
            // }

            String value = null;
            switch (lang) {
            case ResManager.ENG:
                return this.getEnParticular();
            case ResManager.SC:
                value = this.getScParticular();
                return ((value != null) && (!value.trim().equals(""))) ? (value) : (this.getEnParticular());
            case ResManager.TC:
                value = this.getTcParticular();
                return ((value != null) && (!value.trim().equals(""))) ? value : (this.getEnParticular());
            default:
                return "";
            }
        }

        public String getEnParticular() {
            return enParticular;
        }

        public void setEnParticular(String enParticular) {
            this.enParticular = enParticular;
        }

        public String getScParticular() {
            return scParticular;
        }

        public void setScParticular(String scParticular) {
            this.scParticular = scParticular;
        }

        public String getTcParticular() {
            return tcParticular;
        }

        public void setTcParticular(String tcParticular) {
            this.tcParticular = tcParticular;
        }

        public String getExDate() {
            return exDate;
        }

        public void setExDate(String exDate) {
            this.exDate = exDate;
        }

        public String getPayableDate() {
            return payableDate;
        }

        public void setPayableDate(String payableDate) {
            this.payableDate = payableDate;
        }

        public boolean isEmpty() {
            return isEmpty;
        }

        public void setEmpty(boolean isEmpty) {
            this.isEmpty = isEmpty;
        }
    }

    class DisclosureInterestsStruct implements FieldStruct {
        private String date;
        private String enDirectorName;
        private String scDirectorName;
        private String tcDirectorName;
        private boolean isEmpty = true;

        public void clearData() {
            date = "";
            enDirectorName = "";
            scDirectorName = "";
            tcDirectorName = "";
            isEmpty = true;
        }

        public String getDirectorName(int lang) {
            // switch (lang)
            // {
            // case ResManager.ENG:
            // return this.getEnDirectorName();
            // case ResManager.SC:
            // return this.getScDirectorName();
            // case ResManager.TC:
            // return this.getTcDirectorName();
            // default:
            // return "";
            // }

            String value = null;
            switch (lang) {
            case ResManager.ENG:
                return this.getEnDirectorName();
            case ResManager.SC:
                value = this.getScDirectorName();
                return ((value != null) && (!value.trim().equals(""))) ? (value) : (this.getEnDirectorName());
            case ResManager.TC:
                value = this.getTcDirectorName();
                return ((value != null) && (!value.trim().equals(""))) ? value : (this.getEnDirectorName());
            default:
                return "";
            }
        }

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public String getEnDirectorName() {
            return enDirectorName;
        }

        public void setEnDirectorName(String enDirectorName) {
            this.enDirectorName = enDirectorName;
        }

        public String getScDirectorName() {
            return scDirectorName;
        }

        public void setScDirectorName(String scDirectorName) {
            this.scDirectorName = scDirectorName;
        }

        public String getTcDirectorName() {
            return tcDirectorName;
        }

        public void setTcDirectorName(String tcDirectorName) {
            this.tcDirectorName = tcDirectorName;
        }

        public boolean isEmpty() {
            return isEmpty;
        }

        public void setEmpty(boolean isEmpty) {
            this.isEmpty = isEmpty;
        }
    }

    class FundRaisingStruct implements FieldStruct {
        private String date;
        private String raised;
        private String raisedCurrency;
        private String price;
        private String priceCurrency;
        private String enPurpose;
        private String scPurpose;
        private String tcPurpose;
        private boolean isEmpty = true;

        public void clearData() {
            date = "";
            raised = "";
            raisedCurrency = "";
            price = "";
            priceCurrency = "";
            enPurpose = "";
            scPurpose = "";
            tcPurpose = "";
            isEmpty = true;
        }

        public String getPurpose(int lang) {
            // switch (lang)
            // {
            // case ResManager.ENG:
            // return this.getEnPurpose();
            // case ResManager.SC:
            // return this.getScPurpose();
            // case ResManager.TC:
            // return this.getTcPurpose();
            // default:
            // return "";
            // }

            String value = null;
            switch (lang) {
            case ResManager.ENG:
                return this.getEnPurpose();
            case ResManager.SC:
                value = this.getScPurpose();
                return ((value != null) && (!value.trim().equals(""))) ? (value) : (this.getEnPurpose());
            case ResManager.TC:
                value = this.getTcPurpose();
                return ((value != null) && (!value.trim().equals(""))) ? value : (this.getEnPurpose());
            default:
                return "";
            }
        }

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public String getRaised() {
            return raised;
        }

        public void setRaised(String raised) {
            this.raised = raised;
        }

        public String getRaisedCurrency() {
            return raisedCurrency;
        }

        public void setRaisedCurrency(String raisedCurrency) {
            this.raisedCurrency = raisedCurrency;
        }

        public String getPrice() {
            return price;
        }

        public void setPrice(String price) {
            this.price = price;
        }

        public String getPriceCurrency() {
            return priceCurrency;
        }

        public void setPriceCurrency(String priceCurrency) {
            this.priceCurrency = priceCurrency;
        }

        public String getEnPurpose() {
            return enPurpose;
        }

        public void setEnPurpose(String enPurpose) {
            this.enPurpose = enPurpose;
        }

        public String getScPurpose() {
            return scPurpose;
        }

        public void setScPurpose(String scPurpose) {
            this.scPurpose = scPurpose;
        }

        public String getTcPurpose() {
            return tcPurpose;
        }

        public void setTcPurpose(String tcPurpose) {
            this.tcPurpose = tcPurpose;
        }

        public boolean isEmpty() {
            return isEmpty;
        }

        public void setEmpty(boolean isEmpty) {
            this.isEmpty = isEmpty;
        }
    }
}
