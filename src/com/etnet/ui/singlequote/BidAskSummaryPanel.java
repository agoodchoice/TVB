package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Image;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.util.HashMap;

import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.staticdata.StockInfo;
import com.etnet.storage.struct.fieldstruct.VcmTriggePeriodStruct;
import com.etnet.storage.struct.fieldstruct.VcmTriggeStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.singlequote.screen.ShHkQuoteScreen;
import com.etnet.ui.comm.AbstractControlPanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.RefreshableObj;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.BidAskForceBar;
import com.etnet.ui.componets.ChartLabel;
import com.etnet.ui.componets.IQBidAskSummaryQueue;
import com.etnet.ui.componets.IQImageLabel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQLabel4FontFactor;
import com.etnet.ui.componets.ImagePanel;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;
import com.etnet.ui.limitalarm.arlertwindow.LimitAlarmAddWindow;
import com.etnet.ui.limitalarm.setup.LimitAlarmSetupPanel;
import com.etnet.ui.limitalarm.setup.bean.LimitAlarmConfig;
import com.etnet.ui.miq.ScreenViewType;
import com.etnet.ui.miq.medsinglequote.MedSingleQuoteScreen;
import com.etnet.ui.translog.Util;

/**
 * This panel contains bid & ask info.
 * 
 * @author IQ team
 */
public class BidAskSummaryPanel extends IQPanel {
    private BidAskForceBar bidAskForceBar;
    private JPanel headPanel;
    private ImagePanel bidHeadPanel;
    private ImagePanel askHeadPanel;
    protected IQBidAskSummaryQueue bidAskSummaryQueue;
    private IQBidAskSummaryQueue bidAskSummaryQueue_ext;
    private AbstractControlPanel outsideControlPanel = null;

    private IQImageLabel bidTitle;
    private IQImageLabel askTitle;
     
    private IQLabel bidPrice;
    private IQLabel askPrice;
    private RefreshableObj typeRefreshableObj;
    private RefreshableObj calledRefreshableObj;
    private RefreshableObj lotSizeRefreshableObj;

    private ImageIcon bidBgImageIcon = ResManager.getIcon(StaticConst.ICON_BID);
    private ImageIcon askBgImageIcon = ResManager.getIcon(StaticConst.ICON_ASK);
    private ImageIcon disableBidAskBgImageIcon = ResManager.getIcon(StaticConst.ICON_DISABLE_BID_ASK);
    private ImageIcon leftAlarmIcon = ResManager.getIcon(StaticConst.ICON_ALARM_BID);
    private ImageIcon rightAlarmIcon = ResManager.getIcon(StaticConst.ICON_ALARM_ASK);
    ImageIcon Imagebid = new ImageIcon();
    ImageIcon Imageask = new ImageIcon();
    
    private AlertListener altListener = new AlertListener();
    private boolean hasCalled = true;

    private int limitAlarmDialogWidth = 320;
    private int limitAlarmDialogHeight = 320;

    private boolean isOpenModel = true;

    private IQLabel controlBtn;
    private ImageIcon expandIcon = ResManager.getIcon(StaticConst.ICON_EXPAND);
    private ImageIcon unexpandIcon = ResManager.getIcon(StaticConst.ICON_UNEXPAND);

    private JPanel ashareIndicationPanel;
    private IQLabel4FontFactor bidPriceIndiLabel;
    private IQLabel4FontFactor bidVolumnIndiLabel;
    private IQLabel4FontFactor askPriceIndiLabel;
    private IQLabel4FontFactor askVolumnIndiLabel;

    private IQLabel limitAlarmBidPrice;
    private IQLabel limitAlarmAskPrice;
    private ActionListener limitAlarmAddWindowListener;
    private ActionListener limitAlarmSetupListener;
    private boolean isTriggerCASOrVCM;
    
    protected String Lower_VCM = "";
    protected String Upper_VCM = "";

    protected String Lower_CAS = "";
    protected String Upper_CAS = "";

    protected boolean isEligible_CAS = false; 
    protected boolean isEligible_POS = false;
    protected boolean isEligible_VCM = false;
    
//    protected double UpperLimit_CAS = 0;
//    protected double LowerLimit_CAS = 0;

    protected double UpperLimit_VCM = 0;
    protected double LowerLimit_VCM = 0;
    
    protected double POSBidPriceUpperLimit = 0;
    protected double POSBidPriceLowerLimit = 0;

    protected double POSAskPriceUpperLimit = 0;
    protected double POSAskPriceLowerLimit = 0;
    
    private RefreshableObj POSTriggerRefreshObj;
    
    // protected String POSRefPrc = "";
    
    private RefreshableObj CASTriggerRefreshObj;
    private TableLayout miqBidTableLayout = null;
    private TableLayout miqAskTableLayout = null;
    
    private TableLayout fiqBidTableLayout = null;
    private TableLayout fiqAskTableLayout = null;
    
    //protected boolean isTriggerCAS =false;
    protected boolean bCAS_Status = false;
    protected boolean isOpenVCM;
    protected boolean bPOS_Status = false;
    
    //double autoResizeRatio=IQController.ratio;
    double autoResizeRatio=1.0;
    

    
    public JPanel getBidAskSummaryQueue_ext() {
        return bidAskSummaryQueue_ext;
    }

    public void setBidAskSummaryQueue_ext(int RowCnt, int dataRowFromIndex) {
        bidAskSummaryQueue_ext = new IQBidAskSummaryQueue(screen, screen.getScreenViewType(), RowCnt, dataRowFromIndex);
    }

    public void setOutsideControlPanel(AbstractControlPanel controlPanel) {
        this.outsideControlPanel = controlPanel;
        this.ChangeLayout();
    }

    public boolean getOpenModel() {
        return this.isOpenModel;
    }

    public void setOpenModel(boolean isOpenModel) {
        this.isOpenModel = isOpenModel;
        controlBtn.setIcon(isOpenModel ? unexpandIcon : expandIcon);
    }

    public BidAskSummaryPanel(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    public BidAskSummaryPanel(Screen screen, int width, int height) {
        this(screen);
        this.limitAlarmDialogWidth = width;
        this.limitAlarmDialogHeight = height;
    }

    @Override
    public void clearData() {
        bidAskForceBar.clearData();
        bidPrice.setText("");
        askPrice.setText("");
        bidAskSummaryQueue.clearData();
        bidAskSummaryQueue_ext.clearData();

        hasCalled = false;
        this.setBidAskHeaderPanelBgImage(hasCalled);
        Lower_VCM = "";
        Upper_VCM = "";
        Lower_CAS = "";
        Upper_CAS = "";
        
        POSBidPriceUpperLimit = 0;
        POSBidPriceLowerLimit = 0;
        POSAskPriceUpperLimit = 0;
        POSAskPriceLowerLimit = 0;
        
        this.bPOS_Status = false;
		
		    
//		UpperLimit_CAS = 0;
//		LowerLimit_CAS = 0;

		UpperLimit_VCM = 0;
		LowerLimit_VCM = 0;
		
        this.bCAS_Status = false;
        this.isTriggerCASOrVCM = false;
        this.isOpenVCM = false;
        
        this.resetLayout();
        
        // triggerCASOrVCM(false);
    }

    private void setBidAskHeaderPanelBgImage(boolean hasCalled) {
        ImageIcon bidIcon = hasCalled ? disableBidAskBgImageIcon : bidBgImageIcon;
        ImageIcon askIcon = hasCalled ? disableBidAskBgImageIcon : askBgImageIcon;
        bidHeadPanel.setIcon(bidIcon);
        askHeadPanel.setIcon(askIcon);

        this.setColor();
        if (hasCalled && ResManager.getColor() == ResManager.DARK_COLOR_STYLE) {
            bidPrice.setForeground(Color.WHITE);
            askPrice.setForeground(Color.WHITE);
        }

    }

    private void redrawPanel() {
        this.revalidate();
        this.repaint();
    }

    private void ChangeLayout() {
        if (screen instanceof ShHkQuoteScreen) {
            if (screen.getScreenViewType() == ScreenViewType.FIQ) {// Done
                double BH = 54.00D + 17 * 6 + 24;
                double h13 = 0.00D / BH; // --> bidAskSummaryPanel_ext..list for 5 lines
                double h11 = 17 / BH;
                double h12 = 18 / BH;
                double h14 = 17 * 5 / BH; // --> bidAskSummaryPanel..list for 5 lines

                this.setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL, 15 },
                        { TableLayoutConstants.FILL, h11, h12, h14, h13 } }));

                this.add(headPanel, "0, 0,1,0");
                this.add(bidAskForceBar, "0, 1,1,1");
                this.add(ashareIndicationPanel, "0, 2,1,2");
                this.add(bidAskSummaryQueue, "0, 3");
            }
        } else {
            if (screen.getScreenViewType() == ScreenViewType.FIQ) {// Done
                double BH = 54.00D + 17 * 6;
                double h13 = 0.00D / BH; // --> bidAskSummaryPanel_ext..list for 5 lines
                double h11 = 17 / BH;
                double h12 = 17 * 5 / BH; // --> bidAskSummaryPanel..list for 5 lines

                this.setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL, 15 },
                        { TableLayoutConstants.FILL, h11, h12, h13 } }));

                this.add(headPanel, "0, 0,1,0");
                this.add(bidAskForceBar, "0, 1, 1,1");
                this.add(bidAskSummaryQueue, "0, 2");
                this.add(bidAskSummaryQueue_ext, "0, 3");

                this.add(controlBtn, "1, 2,R,T");
            } else if (screen.getScreenViewType() == ScreenViewType.MIQ && outsideControlPanel != null) {// Done

                double BH = 38D + 15 * 6 - 3 - 3;
                double h13 = 0.00D / BH; // --> bidAskSummaryPanel_ext..list for 5 lines
                double h11 = 14 / BH;
                double h12 = 14 * 5 / BH; // --> bidAskSummaryPanel..list for 5 lines

                this.setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL, 15 },
                        { TableLayoutConstants.FILL, h11, h12, h13 } }));

                this.add(headPanel, "0, 0,1,0");
                this.add(bidAskForceBar, "0, 1, 1,1");
                this.add(bidAskSummaryQueue, "0, 2");
                this.add(bidAskSummaryQueue_ext, "0, 3");

                this.add(controlBtn, "1, 2,R,T");

            } else if (screen.getScreenViewType() == ScreenViewType.MIQ_MQ) {// Adjusting

                double BH = 90D;
                double h11 = 11.5D * 5 / BH; // --> bidAskSummaryPanel..list for 5 lines

                this.setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL, 15 },
                        { TableLayoutConstants.FILL, h11 } }));

                this.add(headPanel, "0, 0,1,0");
                this.add(bidAskSummaryQueue, "0, 1");

                this.add(controlBtn, "1, 2,R,T");

            } else if (screen.getScreenViewType() == ScreenViewType.FIQ_MQ_CHART) {
                // nothing to do
            } else if (outsideControlPanel != null) {
                double BH = 38D + 15 * 6 - 3 - 3;
                double h13 = 0.00D / BH; // --> bidAskSummaryPanel_ext..list for 5 lines
                double h11 = 14 / BH;
                double h12 = 14 * 5 / BH; // --> bidAskSummaryPanel..list for 5 lines

                this.setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL, 15 },
                        { TableLayoutConstants.FILL, h11, h12, h13 } }));

                this.add(headPanel, "0, 0,1,0");
                this.add(bidAskForceBar, "0, 1, 1,1");
                this.add(bidAskSummaryQueue, "0, 2");
                this.add(bidAskSummaryQueue_ext, "0, 3");
                this.add(controlBtn, "1, 2,R,T");
            }
        }
    }

    private void createGUI() {
        headPanel = createHeadPanel();
        bidAskForceBar = new BidAskForceBar();

        bidAskSummaryQueue = new IQBidAskSummaryQueue(screen, screen.getScreenViewType()) {
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                bidAskSummaryQueue_ext.refresh(fieldID, value);
                if (!super.isEmpty()) {
                    bidAskSummaryQueue_ext.setEmpty(super.isEmpty());
                }
            }

            public void refresh(String fieldID, Object value, boolean isSnapshot) {
                super.refresh(fieldID, value, isSnapshot);
                bidAskSummaryQueue_ext.refresh(fieldID, value, isSnapshot);
                if (!super.isEmpty()) {
                    bidAskSummaryQueue_ext.setEmpty(super.isEmpty());
                }
            }

        };

        bidAskSummaryQueue_ext = new IQBidAskSummaryQueue(screen, screen.getScreenViewType(), 5, 5);
        bidAskSummaryQueue_ext.setExtraPanel(true);

        // stephen
        // Color backgroundColour_ext = ResManager.getColor("BackgroundColour_ext");
        // bidAskSummaryQueue_ext.setBackground(backgroundColour_ext);

        controlBtn = new IQLabel(expandIcon);
        controlBtn.setIcon(isOpenModel ? unexpandIcon : expandIcon);
        controlBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                isOpenModel = !isOpenModel;
                controlBtn.setIcon(isOpenModel ? unexpandIcon : expandIcon);
                if (outsideControlPanel != null) {
                    outsideControlPanel.changeLayout();
                } else if (screen instanceof SingleQuoteScreen) {
                    SingleQuoteScreen sq = (SingleQuoteScreen) screen;
                    sq.ChangeLayout();
                    redrawPanel();
                } else if (screen instanceof MedSingleQuoteScreen) {
                    ((MedSingleQuoteScreen) screen).hideSummaryDataLayer(isOpenModel);
                }
            }

        });

        if (screen instanceof ShHkQuoteScreen) {
            ashareIndicationPanel = createAShareIndicationPanel();
        }

        switch (screen.getScreenViewType()) {
        case MIQ_DQ:
        case MIQ_MQ: {
            this.setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL },
                    { TableLayoutConstants.FILL, 0, 0.67 } }));
            break;
        }
        default: {
            this.setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL },
                    { TableLayoutConstants.FILL, 0.1, 0.57 } }));
            break;
        }
        }

        this.add(headPanel, "0, 0");
        this.add(bidAskForceBar, "0, 1");
        this.add(bidAskSummaryQueue, "0, 2");

        if (screen.getScreenViewType() == ScreenViewType.FIQ && outsideControlPanel == null) {
            this.ChangeLayout();
        } else if (screen.getScreenViewType() == ScreenViewType.MIQ) {
            this.ChangeLayout();
        } else if (screen.getScreenViewType() == ScreenViewType.FIQ_MQ) {
            this.ChangeLayout();
        } else if (outsideControlPanel != null) {
            this.ChangeLayout();
        }
        limitAlarmAddWindowListener = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        setLimitAlarmSetupValue();
                    }
                });
            }
        };
        LimitAlarmAddWindow.getChangeListner().addActionListener(limitAlarmAddWindowListener);
        limitAlarmSetupListener = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        setLimitAlarmSetupValue();
                    }
                });
            }
        };
        LimitAlarmSetupPanel.getInstance().getChangeListner().addActionListener(limitAlarmSetupListener);
    }

    String formatVal(double value) {
    	String retVal = "";
    	if(value >= 1000) {
    		retVal= Util.highAccuracyFormat((Double) value, 1);
    	} else if(value >= 100) {
    		retVal= Util.highAccuracyFormat((Double) value, 2);
    	} else if(value >= 0) {
    		retVal= Util.highAccuracyFormat((Double) value, 3);
    	}
    	
    	return retVal;
    }
    
    public void resetLayout_Ask() {
        if (screen.getScreenViewType() == ScreenViewType.FIQ || screen.getScreenViewType() == ScreenViewType.FIQ_MQ
                || screen.getScreenViewType() == ScreenViewType.FIQ_MQ_CHART) {
            double ratio = 55 / 119.00;
            if (screen.getScreenViewType() == ScreenViewType.FIQ_MQ) {
                ratio = 60 / 119.00;
            }
            
            if(this.fiqAskTableLayout != null) {
            	this.fiqAskTableLayout.setColumn(1, ratio);
            	this.fiqAskTableLayout.setColumn(2, 3);
            }
            
            //this.askTitle.setIcon(rightAlarmIcon);
        } else {
        	if(this.miqAskTableLayout != null) {
	            this.miqAskTableLayout.setColumn(1, 55 / 80d);
	            this.miqAskTableLayout.setColumn(1, 35 / 80d);
	            this.miqAskTableLayout.setColumn(2, 3);
        	}
        }
        

        
        askTitle.setHorizontalTextPosition(SwingConstants.RIGHT);

        limitAlarmAskPrice.setHorizontalAlignment(SwingConstants.RIGHT);
        limitAlarmAskPrice.setVerticalAlignment(SwingConstants.CENTER);

       
        this.repaint();
    }
    
    public void resetLayout_Bid() {
        if (screen.getScreenViewType() == ScreenViewType.MIQ || screen.getScreenViewType() == ScreenViewType.MIQ_MQ
                || screen.getScreenViewType() == ScreenViewType.MIQ_DQ) {
            this.miqBidTableLayout.setColumn(1, 55 / 80d);
            this.miqBidTableLayout.setColumn(0, 3);
           // this.bidTitle.setIcon(leftAlarmIcon);
        }
        
        if (screen.getScreenViewType() == ScreenViewType.FIQ || screen.getScreenViewType() == ScreenViewType.FIQ_MQ
                || screen.getScreenViewType() == ScreenViewType.FIQ_MQ_CHART) {
            double ratio = 55 / 119.00;
            if (screen.getScreenViewType() == ScreenViewType.FIQ_MQ) {
                ratio = 60 / 119.00;
            }
            
            if(this.fiqBidTableLayout != null) {
            	this.fiqBidTableLayout.setColumn(1, ratio );
            	this.fiqBidTableLayout.setColumn(0, 3 );
            }
        } else {
        	if(this.miqBidTableLayout != null) {
	            this.miqBidTableLayout.setColumn(1, 55 / 80d);
	            this.miqBidTableLayout.setColumn(1, 36 / 80d);
	            this.miqBidTableLayout.setColumn(0, 3);
        	}
        }
        
        bidHeadPanel.invalidate();
        
        bidTitle.setHorizontalTextPosition(SwingConstants.LEFT);
        limitAlarmAskPrice.setHorizontalAlignment(SwingConstants.RIGHT);
        limitAlarmAskPrice.setVerticalAlignment(SwingConstants.CENTER);
      
        this.repaint();
    }
    
    public void resetLayout() {

        if (screen.getScreenViewType() == ScreenViewType.MIQ || screen.getScreenViewType() == ScreenViewType.MIQ_MQ
                || screen.getScreenViewType() == ScreenViewType.MIQ_DQ) {
            this.miqBidTableLayout.setColumn(1, 55 / 80d);
            this.miqAskTableLayout.setColumn(1, 55 / 80d);
            
            this.miqBidTableLayout.setColumn(0, 3);
            this.miqAskTableLayout.setColumn(2, 3);
            
            this.bidTitle.setIcon(leftAlarmIcon);
            this.askTitle.setIcon(rightAlarmIcon);
        }
        
        if (screen.getScreenViewType() == ScreenViewType.FIQ || screen.getScreenViewType() == ScreenViewType.FIQ_MQ
                || screen.getScreenViewType() == ScreenViewType.FIQ_MQ_CHART) {
            double ratio = 55 / 119.00;
            if (screen.getScreenViewType() == ScreenViewType.FIQ_MQ) {
                ratio = 60 / 119.00;
            }
            
            if(this.fiqBidTableLayout != null) {
            	this.fiqBidTableLayout.setColumn(1, ratio );
            	this.fiqBidTableLayout.setColumn(0, 3 );
            }
            
            if(this.fiqAskTableLayout != null) {
            	this.fiqAskTableLayout.setColumn(1, ratio);
            	this.fiqAskTableLayout.setColumn(2, 3);
            }
            
//            bidHeadPanel.setLayout(fiqBidTableLayout);
//            askHeadPanel.setLayout(fiqAskTableLayout);
            
            this.bidTitle.setIcon(leftAlarmIcon);
            this.askTitle.setIcon(rightAlarmIcon);

            
        }
        
        bidTitle.setText(ResManager.getText("SingleQuoteScreen.bidTitle"));
        askTitle.setText(ResManager.getText("SingleQuoteScreen.askTitle"));
        bidTitle.setHorizontalTextPosition(SwingConstants.LEFT);
        askTitle.setHorizontalTextPosition(SwingConstants.RIGHT);

        limitAlarmBidPrice.setHorizontalAlignment(SwingConstants.LEFT);
        limitAlarmBidPrice.setVerticalAlignment(SwingConstants.CENTER);
        limitAlarmAskPrice.setHorizontalAlignment(SwingConstants.RIGHT);
        limitAlarmAskPrice.setVerticalAlignment(SwingConstants.CENTER);

        setLimitAlarmSetupValue();
        
        this.setText();
        
        this.repaint();
    
    }
    /**
     * Add in the version 7.8 by David
     * 
     * @param isTrigger
     */
    public synchronized void update_POS_CAS_VCM() {
    	boolean isTrigger =  (bCAS_Status && this.isEligible_CAS) 
    			|| (bPOS_Status && this.isEligible_POS) 
    			|| (isOpenVCM && this.isEligible_VCM);
    	
        this.isTriggerCASOrVCM = isTrigger;
        
        if (isTrigger) {
            if (screen.getScreenViewType() == ScreenViewType.MIQ || screen.getScreenViewType() == ScreenViewType.MIQ_MQ
                    || screen.getScreenViewType() == ScreenViewType.MIQ_DQ) {
                this.miqBidTableLayout.setColumn(1, 36 / 80d);
                this.miqAskTableLayout.setColumn(1, 35 / 80d);
            }
            
            this.bidTitle.setIcon(null);
            this.askTitle.setIcon(null);
            
            this.bidTitle.setText(ResManager.getText("SingleQuoteScreen.CASVCMLowerTitle"));
            this.askTitle.setText(ResManager.getText("SingleQuoteScreen.CASVCMUpperTitle"));
            
            bidTitle.setHorizontalTextPosition(SwingConstants.RIGHT);
            askTitle.setHorizontalTextPosition(SwingConstants.LEFT);
            
//            limitAlarmBidPrice.setText(formatLowerOrUperValue(CASVCMLower));
//            limitAlarmAskPrice.setText(formatLowerOrUperValue(CASVCMUpper));
            
        	limitAlarmAskPrice.setText("");
        	limitAlarmBidPrice.setText("");
        	
            if(this.bCAS_Status) {
            	if(this.isEligible_CAS) {
	            	limitAlarmAskPrice.setText(formatLowerOrUperValue(Upper_CAS));
	            	limitAlarmBidPrice.setText(formatLowerOrUperValue(Lower_CAS));
            	}
            } else if(this.isOpenVCM) {
            	if(this.isEligible_VCM) {
	            	limitAlarmAskPrice.setText(formatLowerOrUperValue(Upper_VCM));
	            	limitAlarmBidPrice.setText(formatLowerOrUperValue(Lower_VCM));
            	}
            } else if(this.bPOS_Status) {
            	if(this.isEligible_POS) { 
	            	String BidPrice = "";
	            	if(POSBidPriceUpperLimit > 0) {
	            		if(POSBidPriceLowerLimit> 0) {
	            			BidPrice = formatVal(POSBidPriceLowerLimit) + "~" + formatVal(POSBidPriceUpperLimit);
	            		} else {
		            		BidPrice =  " ~ " + formatVal(POSBidPriceUpperLimit) ;
	            		}
	            		limitAlarmBidPrice.setText(BidPrice);
	            		limitAlarmBidPrice.setHorizontalAlignment(SwingConstants.CENTER);
	            		
	            		if(this.miqBidTableLayout != null) {
	            			this.miqBidTableLayout.setColumn(1, 0 / 80d);
	            			this.miqBidTableLayout.setColumn(0, 0 / 80d);
	            		}
	            		
	            		if(this.fiqBidTableLayout != null) {
	            			this.fiqBidTableLayout.setColumn(1, 0 / 80d);
	            			this.fiqBidTableLayout.setColumn(0, 0 / 80d);
	            		}
	                    
	            	} else if(POSBidPriceLowerLimit > 0 ){
	            		BidPrice = formatVal(POSBidPriceLowerLimit);
	            		limitAlarmBidPrice.setText(BidPrice);
	            		
	            		resetLayout_Bid();
	            	} else {
	            		// limitAlarmBidPrice.setText("");
	            	}
	            	
	            	String AskPrice = "";
	            	if( POSAskPriceLowerLimit> 0) {
	            		if (POSAskPriceUpperLimit > 0 ) {
		            		AskPrice = formatVal(POSAskPriceLowerLimit) + "~" + formatVal(POSAskPriceUpperLimit);
	            		} else {
		            		AskPrice = formatVal(POSAskPriceLowerLimit) + " ~ " ;
	            		}
	            		
	            		limitAlarmAskPrice.setText(AskPrice);
	            		limitAlarmAskPrice.setHorizontalAlignment(SwingConstants.CENTER);
	            		// limitAlarmAskPrice.setHorizontalAlignment(SwingConstants.RIGHT);
	            		
	            		if(this.miqAskTableLayout != null) {
	            			this.miqAskTableLayout.setColumn(1, 0 / 80d);
	            			this.miqAskTableLayout.setColumn(2, 0 / 80d);
	            		}
	            		
	            		if(this.fiqAskTableLayout != null) {
	            			this.fiqAskTableLayout.setColumn(1, 0 / 80d);
	            			this.fiqAskTableLayout.setColumn(2, 0 / 80d);
	            		}
	            		
	            	} else if(POSAskPriceUpperLimit > 0 ){
	            		AskPrice = formatVal(POSAskPriceUpperLimit);
	            		limitAlarmAskPrice.setText(AskPrice);
	            		resetLayout_Ask();
	            			
	            	} else {
	            		// limitAlarmAskPrice.setText("");
	            	}
            	}
            }
            
        } else {
        	limitAlarmBidPrice.setText("");
        	limitAlarmAskPrice.setText("");
        	this.resetLayout(); //to set limit alarm value.
        }
    }

    private String formatLowerOrUperValue(String value) {
        try {
            double dValue = Double.parseDouble(value);
            if (dValue >= 1000) {
                return Util.highAccuracyFormat(dValue, 1);
            }else if (dValue >= 100) {
                return Util.highAccuracyFormat(dValue, 2);
            }

        } catch (NumberFormatException e) {
            //e.printStackTrace();
        }
        return value;
    }

    public void destory() {
        LimitAlarmSetupPanel.getInstance().getChangeListner().removeActionListener(limitAlarmSetupListener);
        LimitAlarmAddWindow.getChangeListner().removeActionListener(limitAlarmAddWindowListener);
    }

    public void setUseSHHongKong(boolean isUse) {
        this.bidAskSummaryQueue.setUseSHHongKong(isUse);
        this.bidAskSummaryQueue_ext.setUseSHHongKong(isUse);
    }

    public void setLimitAlarmSetupValue() {
        String alarmBidPriceStr = "";
        String alarmAskPriceStr = "";

        if (screen.getCode() == null) {
            return;
        }

        ScreenViewType type = screen.getScreenViewType();
        switch (type) {
        case MIQ_DQ:
        case MIQ_MQ:
        case MIQ: {
            if (!this.isTriggerCASOrVCM) {
                limitAlarmBidPrice.setText("");
                limitAlarmAskPrice.setText("");
            }
            return;
        }
        }

        LimitAlarmConfig.CodeConfig config = LimitAlarmSetupPanel.getInstance().getPopupConfig(screen.getCode());
        DecimalFormat decptFormat = new DecimalFormat("0.000");
        if (config != null) {
            if (config.getBid() != null) {
                alarmBidPriceStr = decptFormat.format(config.getBid());
            }
            if (config.getAsk() != null) {
                alarmAskPriceStr = decptFormat.format(config.getAsk());
            }
        }
        
        //Change in the version 7.8 by David
        if (!this.isTriggerCASOrVCM) {
            limitAlarmBidPrice.setText(alarmBidPriceStr);
            limitAlarmAskPrice.setText(alarmAskPriceStr);
        }
    }

    private JPanel createHeadPanel() {
        JPanel panel = new JPanel();
//        bidTitle = new IQLabel(leftAlarmIcon);
//        askTitle = new IQLabel(rightAlarmIcon);
        //bidTitle = new ChartLabel(leftAlarmIcon);
        //askTitle = new ChartLabel(rightAlarmIcon);
        bidTitle = new IQImageLabel();
        bidTitle.setDisplayIconAndText(true);
        askTitle = new IQImageLabel();
        askTitle.setDisplayIconAndText(true);
        
        bidTitle.setHorizontalTextPosition(SwingConstants.LEFT);
        askTitle.setHorizontalTextPosition(SwingConstants.RIGHT);
        bidPrice = new IQLabel() {
            @Override
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                bidAskSummaryQueue.setBidPrice((Double) value);
                bidAskSummaryQueue_ext.setBidPrice((Double) value);
            }
        };
        askPrice = new IQLabel() {
            @Override
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                bidAskSummaryQueue.setAskPrice((Double) value);
                bidAskSummaryQueue_ext.setAskPrice((Double) value);
            }
        };
        MouseAdapter bidAskPriceClickListener = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.getSource() == bidPrice) {
                    bidAskSummaryQueue.popupTransInfoOut(0, 0);
                } else if (e.getSource() == askPrice) {
                    bidAskSummaryQueue.popupTransInfoOut(1, 0);
                }
            }
        };
        bidPrice.addMouseListener(bidAskPriceClickListener);
        askPrice.addMouseListener(bidAskPriceClickListener);

        typeRefreshableObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                bidAskSummaryQueue.setType((String) value);
                bidAskSummaryQueue_ext.setType((String) value);
            }
        };
        calledRefreshableObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                if (value != null) {
                    Long called = (Long) value;
                    if (called != null) {
                        called = called % 2;
                        if (called == 0) {
                            hasCalled = false;
                        } else if (called == 1) {
                            hasCalled = true;
                        }
                        setBidAskHeaderPanelBgImage(hasCalled);
                    }
                }
            }
        };

        lotSizeRefreshableObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {

                if (value instanceof Long) {
                    String lotsize = value.toString();
                    bidAskSummaryQueue.setLotSize(lotsize);
                    bidAskSummaryQueue_ext.setLotSize(lotsize);
                }
            }
        };

        CASTriggerRefreshObj = new RefreshableObj() {

            @Override
            public void refresh(String fieldID, Object value) {
            	
            	
                if (ResManager.getFieldID("D_CASStatus").equals(fieldID)) {
                    if ("0".equals(value)) {
                        bCAS_Status = false;
                        
                    } else if ("1".equals(value)) {
                        bCAS_Status = true;
                        
                    } else {
                        bCAS_Status = false;    // false is reasonable
                        
                    }
                    resetLayout();
                    update_POS_CAS_VCM(); // false is reasonable
                }
            }
        };

        POSTriggerRefreshObj = new RefreshableObj() {

            @Override
            public void refresh(String fieldID, Object value) {
            	
            	
                if (ResManager.getFieldID("D_POSStatus").equals(fieldID)) {
                    if ("0".equals(value)) {
                        bPOS_Status = false;
                        
                    } else if ("1".equals(value)) {
                    	bPOS_Status = true;
                        
                    } else {
                    	bPOS_Status = true;    // true is reasonable by HK exchange
                    }
                    
                    resetLayout();
                    
                    update_POS_CAS_VCM(); // false is reasonable
                }
            }
        };

        
        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL_NONCOMMA);
        if (this.isSingleQuote()) {
            formatter = FormatterFactory.getFormatter(FormatterFactory.NOMINAL4SQ);
        }
        bidPrice.setFormatter(formatter);
        askPrice.setFormatter(formatter);

        limitAlarmBidPrice = new IQLabel() {
            private static final long serialVersionUID = 1L;

            @Override
            public void refresh(String fieldID, Object value) {
            	if(value instanceof String ) {
            		String val = (String) value;
            		if(val != null && val.length() == 0) {
            			value = 0.00d;
            		} else {
            			return;
            		}
            	}
            	
                if (ResManager.getFieldID("D_VcmTrigger").equals(fieldID) && value != null) {
                    VcmTriggeStruct struct = (VcmTriggeStruct) value;
                    VcmTriggePeriodStruct vcm = struct.getlastRecord();
                    
                    if(isOpenVCM != vcm.isIndicator()) {
                    	resetLayout();
                    	isOpenVCM = vcm.isIndicator();
                    }
                    
                    if (vcm != null && isOpenVCM) {
                    	Lower_VCM = vcm.getLowPrice();
                    	Upper_VCM = vcm.getUpperPrice();
                    }
                    
                } else if (ResManager.getFieldID("D_IEPRefPriceUpLimit").equals(fieldID) && value != null) {
                	if("".equals(value)) {
                		Upper_CAS = "";
                	} else {
                		Upper_CAS = Util.highAccuracyFormat((Double) value, 3);
                	}
                } else if (ResManager.getFieldID("D_IEPRefPriceLowLimit").equals(fieldID) && value != null) {
                	if("".equals(value)) {
                		Lower_CAS = "";
                	} else {
                		Lower_CAS = Util.highAccuracyFormat((Double) value, 3);
                	}
                } else if (ResManager.getFieldID("D_POSBidPriceUpperLimit").equals(fieldID) && value != null) {
                	if("".equals(value)) {
                		POSBidPriceUpperLimit = 0.00d;
                	} else {
                		POSBidPriceUpperLimit = (Double) value; // Util.highAccuracyFormat((Double) value, 3);
                	}
                } else if (ResManager.getFieldID("D_POSBidPriceLowerLimit").equals(fieldID) && value != null) {
                	if("".equals(value)) {
                		POSBidPriceLowerLimit = 0.00d;
                	} else {
                		POSBidPriceLowerLimit = (Double) value; // Util.highAccuracyFormat((Double) value, 3);
                	}
                } else if (ResManager.getFieldID("D_POSAskPriceUpperLimit").equals(fieldID) && value != null) {
                	if("".equals(value)) {
                		POSAskPriceUpperLimit = 0.00d;
                	} else {
                		POSAskPriceUpperLimit = (Double) value; // Util.highAccuracyFormat((Double) value, 3);
                	}
                } else if (ResManager.getFieldID("D_POSAskPriceLowerLimit").equals(fieldID) && value != null) {
                	if("".equals(value)) {
                		POSAskPriceLowerLimit = 0.00d;
                	} else {
                		POSAskPriceLowerLimit = (Double) value; // Util.highAccuracyFormat((Double) value, 3);
                	}
                }
                
               
                
                update_POS_CAS_VCM();  
            }
        };
        
        limitAlarmAskPrice = new IQLabel();

        bidTitle.setHorizontalAlignment(SwingConstants.LEFT);
        bidTitle.setVerticalAlignment(SwingConstants.CENTER);
        askTitle.setHorizontalAlignment(SwingConstants.RIGHT);
        askTitle.setVerticalAlignment(SwingConstants.CENTER);
        
        limitAlarmBidPrice.setHorizontalAlignment(SwingConstants.LEFT);
        limitAlarmBidPrice.setVerticalAlignment(SwingConstants.CENTER);
        limitAlarmAskPrice.setHorizontalAlignment(SwingConstants.RIGHT);
        limitAlarmAskPrice.setVerticalAlignment(SwingConstants.CENTER);

        bidPrice.setHorizontalAlignment(SwingConstants.CENTER);
        askPrice.setHorizontalAlignment(SwingConstants.CENTER);

        bidHeadPanel = new ImagePanel(bidBgImageIcon); 
        bidHeadPanel.setBaseSize(119, 55);

        askHeadPanel = new ImagePanel(askBgImageIcon);
        askHeadPanel.setBaseSize(119, 55);

        if (screen.getScreenViewType() == ScreenViewType.FIQ || screen.getScreenViewType() == ScreenViewType.FIQ_MQ
                || screen.getScreenViewType() == ScreenViewType.FIQ_MQ_CHART) {
            double ratio = 55 / 119.00;
            if (screen.getScreenViewType() == ScreenViewType.FIQ_MQ) {
                ratio = 60 / 119.00;
            }
            
            fiqBidTableLayout = new TableLayout(new double[][] { { 3, ratio, TableLayoutConstants.FILL },
                { 0.4, TableLayoutConstants.FILL } });
            
            fiqAskTableLayout = new TableLayout(new double[][] { { TableLayoutConstants.FILL, ratio, 3 },
                { 0.4, TableLayoutConstants.FILL } });

            bidHeadPanel.setLayout(fiqBidTableLayout);
            askHeadPanel.setLayout(fiqAskTableLayout);
            
        } else {
            miqBidTableLayout = new TableLayout(new double[][] { { 3, 55 / 80d, TableLayoutConstants.FILL },
                    { 0.4, TableLayoutConstants.FILL } });
            miqAskTableLayout = new TableLayout(new double[][] { { TableLayoutConstants.FILL, 55 / 80d, 3 },
                    { 0.4, TableLayoutConstants.FILL } });
            bidHeadPanel.setLayout(miqBidTableLayout);
            askHeadPanel.setLayout(miqAskTableLayout);
        }
        
        
        bidHeadPanel.add(bidTitle, "1, 0");
        bidHeadPanel.add(limitAlarmBidPrice, "2, 0");
        bidHeadPanel.add(bidPrice, "1, 1, 2, 1");

        askHeadPanel.add(limitAlarmAskPrice, "0, 0");
        askHeadPanel.add(askTitle, "1, 0");
        askHeadPanel.add(askPrice, "0, 1, 1, 1");

        bidHeadPanel.addMouseListener(altListener);
        askHeadPanel.addMouseListener(altListener);
        bidHeadPanel.setToolTipText(ResManager.getText("LimitAlarm.BidAskPmtMsg"));
        askHeadPanel.setToolTipText(ResManager.getText("LimitAlarm.BidAskPmtMsg"));

        panel
                .setLayout(new TableLayout(new double[][] { { TableLayout.FILL, TableLayout.FILL },
                        { TableLayout.FILL } }));
        panel.add(bidHeadPanel, "0, 0");
        panel.add(askHeadPanel, "1, 0");
        panel.setOpaque(false);
        return panel;
    }

    private JPanel createAShareIndicationPanel() {
        ashareIndicationPanel = new JPanel();
        bidPriceIndiLabel = new IQLabel4FontFactor();
        bidVolumnIndiLabel = new IQLabel4FontFactor();
        askVolumnIndiLabel = new IQLabel4FontFactor();
        askPriceIndiLabel = new IQLabel4FontFactor();

        bidPriceIndiLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        bidVolumnIndiLabel.setHorizontalAlignment(SwingConstants.CENTER);
        askVolumnIndiLabel.setHorizontalAlignment(SwingConstants.CENTER);
        askPriceIndiLabel.setHorizontalAlignment(SwingConstants.LEFT);
        JPanel bidPanel = new JPanel();
        bidPanel.setOpaque(false);
        double fillVal = TableLayout.FILL;
        double width = 120d;
        double[][] bidLayoutSize = { { 13 / width, fillVal, 41 / width, 27 / width, 31 / width, 8 / width },
                { fillVal } };
        bidPanel.setLayout(new TableLayout(bidLayoutSize));
        bidPanel.add(bidPriceIndiLabel, "2,0");
        bidPanel.add(bidVolumnIndiLabel, "4,0");

        JPanel askPanel = new JPanel();
        askPanel.setOpaque(false);
        double[][] askLayoutSize = { { 8 / width, 31 / width, 27 / width, 41 / width, fillVal, 13 / width },
                { fillVal } };
        askPanel.setLayout(new TableLayout(askLayoutSize));
        askPanel.add(askVolumnIndiLabel, "1,0");
        askPanel.add(askPriceIndiLabel, "3,0");

        double[][] layoutSize = { { fillVal, fillVal }, { fillVal } };
        ashareIndicationPanel.setLayout(new TableLayout(layoutSize));
        ashareIndicationPanel.add(bidPanel, "0,0");
        ashareIndicationPanel.add(askPanel, "1,0");
        return ashareIndicationPanel;
    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.clear();
        fieldToComponentMap.put(ResManager.getFieldID("bid"), bidPrice);
        fieldToComponentMap.put(ResManager.getFieldID("ask"), askPrice);
        fieldToComponentMap.put(ResManager.getFieldID("summaryQueue"), bidAskSummaryQueue);
        fieldToComponentMap.put(ResManager.getFieldID("bidAskForceBar"), bidAskForceBar);
        fieldToComponentMap.put(ResManager.getFieldID("bidAskForceBarNormal"), bidAskForceBar);
        fieldToComponentMap.put(ResManager.getFieldID("Stock2SpreadTable"), typeRefreshableObj);
        fieldToComponentMap.put(ResManager.getFieldID("Called"), calledRefreshableObj);
        fieldToComponentMap.put(ResManager.getFieldID("boardLot"), lotSizeRefreshableObj);
        
        fieldToComponentMap.put(ResManager.getFieldID("D_VcmTrigger"), this.limitAlarmBidPrice);
        
        fieldToComponentMap.put(ResManager.getFieldID("D_CASStatus"), CASTriggerRefreshObj);
        fieldToComponentMap.put(ResManager.getFieldID("D_IEPRefPriceUpLimit"), this.limitAlarmBidPrice);
        fieldToComponentMap.put(ResManager.getFieldID("D_IEPRefPriceLowLimit"), this.limitAlarmBidPrice);
        
        // POS ...  
        
        fieldToComponentMap.put(ResManager.getFieldID("D_POSStatus"), this.POSTriggerRefreshObj);
        fieldToComponentMap.put(ResManager.getFieldID("D_POSRefPrc"), this.limitAlarmBidPrice);
        
        fieldToComponentMap.put(ResManager.getFieldID("D_POSBidPriceUpperLimit"), this.limitAlarmBidPrice);
        fieldToComponentMap.put(ResManager.getFieldID("D_POSBidPriceLowerLimit"), this.limitAlarmBidPrice);
        
        fieldToComponentMap.put(ResManager.getFieldID("D_POSAskPriceUpperLimit"), this.limitAlarmBidPrice);
        fieldToComponentMap.put(ResManager.getFieldID("D_POSAskPriceLowerLimit"), this.limitAlarmBidPrice);

        fieldVector.addAll(fieldToComponentMap.keySet());
    }

    @Override
    public void regFieldsToScreen(boolean bSubmit) {
        if (StaticDataController.isSZShareCode(screen.getCode())) {
            changeFeildForHKSZSH(ResManager.getFieldID("bidAskForceBarNormal"), ResManager.getFieldID("bidAskForceBar"));
        } else if (StaticDataController.isSHShareCode(screen.getCode())) {
            changeFeildForHKSZSH(ResManager.getFieldID("bidAskForceBar"), ResManager.getFieldID("bidAskForceBarNormal"));
        } else { // for HK SQ Force Bar
            changeFeildForHKSZSH(ResManager.getFieldID("bidAskForceBar"), ResManager.getFieldID("bidAskForceBarNormal"));
        }
        super.regFieldsToScreen(bSubmit);
        updateEligible();
    }
    
    
    public void updateEligible() {
    	this.isEligible_POS = false;
    	this.isEligible_CAS = false;
    	this.isEligible_VCM = false;
    	
    	StockInfo stockInfo = StaticDataController.getStockInfoMap().get(this.screen.getCode());
    	if(stockInfo != null) {
    		this.isEligible_POS = stockInfo.isPOS();
    		this.isEligible_CAS = stockInfo.isCAS();
    		this.isEligible_VCM = stockInfo.isVCM();
    	}
    }
    
    public void changeFeildForHKSZSH(String addField, String romveField) {
        if (!fieldVector.contains(addField)) {
            this.fieldVector.add(addField);
        }
        if (fieldVector.contains(romveField)) {
            this.fieldVector.removeElement(romveField);
        }
    }

    private class AlertListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            if (!hasCalled) {
                String code = screen.getCode();
                Point p = askHeadPanel.getLocationOnScreen();
                int x = p.x;
                int y = p.y + askHeadPanel.getHeight();
                Frame frame = IQPanel.findParentFrame(BidAskSummaryPanel.this);
                if (e.getSource() == bidHeadPanel) {
                    LimitAlarmAddWindow.setTitleTpe(LimitAlarmAddWindow.TYPE_BID);
                } else if (e.getSource() == askHeadPanel) {
                    LimitAlarmAddWindow.setTitleTpe(LimitAlarmAddWindow.TYPE_ASK);
                }
                LimitAlarmAddWindow.setIsDecpt(false);
                LimitAlarmAddWindow.show(frame, code, x, y, limitAlarmDialogWidth, limitAlarmDialogHeight);
            }
        }
    }

    public void setColor() {
        Color backgroundColour = ResManager.getColor("BackgroundColour");
        Color backgroundColour_ext = ResManager.getColor("BackgroundColour_ext");
        Color textColor = ResManager.getColor("TextColor");
        Color bidForceAMColor = ResManager.getColor("BidForceAMColor");
        Color askForceAMColor = ResManager.getColor("AskForceAMColor");
        Color ratioBarTextColor = ResManager.getColor("SingleQuoteScreen.RatioBarText");
        Color bidTextColor = ResManager.getColor("BidTextColor");
        Color askTextColor = ResManager.getColor("AskTextColor");
        Color bidPriceFgColor = ResManager.getColor("SingleQuoteScreen.BidPriceFgColor");
        Color askPriceFgColor = ResManager.getColor("SingleQuoteScreen.AskPriceFgColor");

        Color textFgColor = ResManager.getColor("FuturesTextBgColor");

        this.setBackground(backgroundColour);
        bidTitle.setForeground(textColor);
        askTitle.setForeground(textColor);
        bidPrice.setForeground(bidPriceFgColor);
        askPrice.setForeground(askPriceFgColor);
        bidAskForceBar.setColors(bidForceAMColor, askForceAMColor, ratioBarTextColor);
        bidAskForceBar.setBackground(backgroundColour);
        bidAskSummaryQueue.setColors(bidTextColor, askTextColor);
        bidAskSummaryQueue_ext.setColors(bidTextColor, askTextColor);
        bidAskSummaryQueue_ext.setBackground(backgroundColour_ext);

        bidHeadPanel.setBackground(backgroundColour);
        askHeadPanel.setBackground(backgroundColour);

        if (screen instanceof ShHkQuoteScreen) {
            Color fgColor = ResManager.getColor("SHHongKongQuoteScreen.BidAskIndicationFgColor");
            bidPriceIndiLabel.setForeground(fgColor);
            bidVolumnIndiLabel.setForeground(fgColor);
            askVolumnIndiLabel.setForeground(fgColor);
            askPriceIndiLabel.setForeground(fgColor);
            ashareIndicationPanel.setBackground(backgroundColour);
        }

        limitAlarmBidPrice.setForeground(textFgColor);
        limitAlarmAskPrice.setForeground(textFgColor);

        this.setIcon();
    }

    private void setIcon() {
    	
        bidBgImageIcon = ResManager.getIcon(StaticConst.ICON_BID);
        askBgImageIcon = ResManager.getIcon(StaticConst.ICON_ASK);
        if (this.isSingleQuote()) {
            bidBgImageIcon = ResManager.getIcon(StaticConst.ICON_BID2);
            askBgImageIcon = ResManager.getIcon(StaticConst.ICON_ASK2);
        }
        disableBidAskBgImageIcon = ResManager.getIcon(StaticConst.ICON_DISABLE_BID_ASK);
        leftAlarmIcon = ResManager.getIcon(StaticConst.ICON_ALARM_BID);
        rightAlarmIcon = ResManager.getIcon(StaticConst.ICON_ALARM_ASK);

        ImageIcon bidIcon = hasCalled ? disableBidAskBgImageIcon : bidBgImageIcon;
        ImageIcon askIcon = hasCalled ? disableBidAskBgImageIcon : askBgImageIcon;
        bidHeadPanel.setIcon(bidIcon);
        askHeadPanel.setIcon(askIcon);
        // ---  miq trigger CAS or VCM not to set icon --- begin
        
        if ((screen.getScreenViewType() == ScreenViewType.MIQ || screen.getScreenViewType() == ScreenViewType.MIQ_MQ || screen
                .getScreenViewType() == ScreenViewType.MIQ_DQ)
                && this.isTriggerCASOrVCM) {
            return;
        }
        
//        Imagebid.setImage(leftAlarmIcon.getImage()
//                .getScaledInstance(Math.max((int) (leftAlarmIcon.getIconWidth() * autoResizeRatio), 1),
//                                   Math.max((int) (leftAlarmIcon.getIconHeight() * autoResizeRatio), 1),
//                                   Image.SCALE_DEFAULT));
        
        //System.err.println("TableLayout.ratio="+TableLayout.ratio);
//        Imagebid.setImage(leftAlarmIcon.getImage()
//                          .getScaledInstance(Math.max((int) (leftAlarmIcon.getIconWidth() * autoResizeRatio * TableLayout.ratio * 0.6), 1),
//                                             Math.max((int) (leftAlarmIcon.getIconHeight() * autoResizeRatio * TableLayout.ratio * 0.6), 1),
//                                             Image.SCALE_DEFAULT));
        
        bidTitle.setIcon(leftAlarmIcon);
        
//        Imageask.setImage(rightAlarmIcon.getImage()
//                .getScaledInstance(Math.max((int) (rightAlarmIcon.getIconWidth() * autoResizeRatio), 1),
//                                   Math.max((int) (rightAlarmIcon.getIconHeight() * autoResizeRatio), 1),
//                                   Image.SCALE_DEFAULT));
//        Imageask.setImage(rightAlarmIcon.getImage()
//                          .getScaledInstance(Math.max((int) (rightAlarmIcon.getIconWidth()  * autoResizeRatio * TableLayout.ratio * 0.6), 1),
//                                             Math.max((int) (rightAlarmIcon.getIconHeight()  * autoResizeRatio * TableLayout.ratio * 0.6), 1),
//                                             Image.SCALE_DEFAULT));
        
        askTitle.setIcon(rightAlarmIcon);
        
        this.repaint();
        // ----end
    }

    public void setFont() {
        Font bidAskNameFont = null;
        Font bidAskValueBigFont = null;
        Font bidAskForceBarFont = null;
        Font bidAskSummaryFont = null;

        ScreenViewType type = screen.getScreenViewType();
        switch (type) {
        case MIQ_DQ:
        case MIQ_MQ: {
            bidAskNameFont = ResManager.getFont("MedSingleQuoteScreen.BidAskNameFont");
            bidAskValueBigFont = ResManager.getFont("MiqMQ.BidAskValueBigFont");
            bidAskForceBarFont = ResManager.getFont("MedSingleQuoteScreen.BidAskForceBarFont");
            bidAskSummaryFont = ResManager.getFont("MiqMQ.BidAskSummaryFont");
            break;
        }
        case MIQ: {
            bidAskNameFont = ResManager.getFont("MedSingleQuoteScreen.BidAskNameFont");
            bidAskValueBigFont = ResManager.getFont("MedSingleQuoteScreen.BidAskValueBigFont");
            bidAskForceBarFont = ResManager.getFont("MedSingleQuoteScreen.BidAskForceBarFont");
            bidAskSummaryFont = ResManager.getFont("MedSingleQuoteScreen.BidAskSummaryFont");
            break;
        }
        default: {
            bidAskNameFont = ResManager.getFont("BidAskNameFont");
            bidAskValueBigFont = ResManager.getFont("BidAskValueBigFont");
            bidAskForceBarFont = ResManager.getFont("BidAskForceBarFont");
            bidAskSummaryFont = ResManager.getFont("BidAskSummaryFont");
            break;
        }
        }
        Font bidAskLimitAlarmFont = ResManager.getFont("BidAskLimitAlarmFont");
        if (this.isSingleQuote()) {
            bidAskValueBigFont = ResManager.getFont("LargeBidAskValueBigFontForSQ");
            bidAskLimitAlarmFont = bidAskSummaryFont;
        }
        if (this.screen != null && this.screen instanceof ShHkQuoteScreen) {
            bidAskValueBigFont = ResManager.getFont("LargeBidAskValueBigFontForSQ");
            bidAskLimitAlarmFont = bidAskSummaryFont;
        }

        if (screen.getScreenViewType() == ScreenViewType.MIQ || screen.getScreenViewType() == ScreenViewType.MIQ_MQ
                || screen.getScreenViewType() == ScreenViewType.MIQ_DQ) {
            bidAskLimitAlarmFont = ResManager.getFont("MedSingleQuoteScreen.BidAskUperLowerFont");
        }

        bidTitle.setBaseFont(bidAskNameFont);
        askTitle.setBaseFont(bidAskNameFont);
        //bidTitle.setFont(bidAskNameFont);
        //askTitle.setFont(bidAskNameFont);
        
        bidPrice.setBaseFont(bidAskValueBigFont);
        askPrice.setBaseFont(bidAskValueBigFont);
        bidAskForceBar.setBaseFont(bidAskForceBarFont);
        bidAskSummaryQueue.setFonts(bidAskSummaryFont);
        bidAskSummaryQueue_ext.setFonts(bidAskSummaryFont);

        if (screen instanceof ShHkQuoteScreen) {
            Font indiactionFont = ResManager.getFont("SHHongKongQuoteScreen.BidAskIndicationFont");
            bidPriceIndiLabel.setBaseFont(indiactionFont);
            bidVolumnIndiLabel.setBaseFont(indiactionFont);
            askVolumnIndiLabel.setBaseFont(indiactionFont);
            askPriceIndiLabel.setBaseFont(indiactionFont);
        }
        limitAlarmBidPrice.setBaseFont(bidAskLimitAlarmFont);
        limitAlarmAskPrice.setBaseFont(bidAskLimitAlarmFont);
        
        this.setIcon();
    }

    public void setText() {
        bidTitle.setText(ResManager.getText("SingleQuoteScreen.bidTitle"));
        askTitle.setText(ResManager.getText("SingleQuoteScreen.askTitle"));

        if (screen instanceof ShHkQuoteScreen) {
            bidPriceIndiLabel.setText(ResManager.getText("SHHongKongQuote.BidAskIndicationPrice"));
            bidVolumnIndiLabel.setText(ResManager.getText("SHHongKongQuote.BidAskIndicationVolumn"));
            askVolumnIndiLabel.setText(ResManager.getText("SHHongKongQuote.BidAskIndicationVolumn"));
            askPriceIndiLabel.setText(ResManager.getText("SHHongKongQuote.BidAskIndicationPrice"));
        }

        bidHeadPanel.setToolTipText(ResManager.getText("LimitAlarm.BidAskPmtMsg"));
        askHeadPanel.setToolTipText(ResManager.getText("LimitAlarm.BidAskPmtMsg"));
    }

    public int getLimitAlarmDialogWidth() {
        return limitAlarmDialogWidth;
    }

    public void setLimitAlarmDialogWidth(int limitAlarmDialogWidth) {
        this.limitAlarmDialogWidth = limitAlarmDialogWidth;
    }

    public int getLimitAlarmDialogHeight() {
        return limitAlarmDialogHeight;
    }

    public void setLimitAlarmDialogHeight(int limitAlarmDialogHeight) {
        this.limitAlarmDialogHeight = limitAlarmDialogHeight;
    }

    public boolean isSingleQuote() {
        if (this.screen != null) {
            if (this.screen instanceof SingleQuoteScreen) {
                return true;
            }
        }
        return false;
    }

    public void removeBidAskSummaryBracket() {
        this.bidAskSummaryQueue.removeBidAskSummaryBracket();
        this.bidAskSummaryQueue_ext.removeBidAskSummaryBracket();
    }
}
