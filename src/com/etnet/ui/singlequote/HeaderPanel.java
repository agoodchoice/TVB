package com.etnet.ui.singlequote;

import static com.etnet.client.IQClient.BROKER_TRANSACTION_ID;
import static com.etnet.client.IQClient.CHART_ID;
import static com.etnet.client.IQClient.COMPANY_INFO_ID;
import static com.etnet.client.IQClient.NEWS_ID;
import static com.etnet.client.IQClient.SH_ASHARES_QUOTE_ID;
import static com.etnet.client.IQClient.SH_ASHARES_TRANS_ID;
import static com.etnet.client.IQClient.SINGLE_QUOTE_ID;
import static com.etnet.client.IQClient.TRANSACTION_ID;
import static com.etnet.client.IQClient.WAR_CBBC_MONITORING_ID;
import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.applet.Applet;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Image;
import java.awt.KeyboardFocusManager;
import java.awt.Point;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.RootPaneContainer;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.BevelBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.FontUIResource;
import javax.swing.text.Document;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.staticdata.StockInfo;
import com.etnet.storage.struct.fieldstruct.FieldStruct;
import com.etnet.storage.struct.fieldstruct.VcmTriggePeriodStruct;
import com.etnet.storage.struct.fieldstruct.VcmTriggeStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.singlequote.screen.ShHkQuoteScreen;
import com.etnet.ui.chartquote.ChartQuoteScreen;
import com.etnet.ui.comm.HandCursorLabelMouseListener;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.RefreshableObj;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQAdvanceEventLabel;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQImageLabel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.componets.ImagePanel;
import com.etnet.ui.componets.PriceUpDownBar;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.componets.SecurityChiEngNameLabel;
import com.etnet.ui.componets.IQAdvanceEventLabel.EventType;
import com.etnet.ui.inputable.InputAble;
import com.etnet.ui.inputable.action.NoneAction;
import com.etnet.ui.inputable.bean.HisStack;
import com.etnet.ui.inputable.component.HeaderComboboxModel;
import com.etnet.ui.miq.medsinglequote.MedHeaderPanel;
import com.etnet.ui.monitorlist.CodeSearchJPanel;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.quote.QuarterQuoteScreen;
import com.etnet.ui.mutiquote.quote.VerticalQuoteScreen;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.GeneralUtilities;
import com.etnet.ui.util.KeyIgnorDocument;

/**
 * Header panel of SigleQuoteScreen, it is used for input security code, display security name and so on.
 * 
 * @author IQ team
 */
public class HeaderPanel extends IQPanel implements InputAble {
    protected JTextField textField;
    protected SecurityChiEngNameLabel secChiEngNameLabel;

    protected JPanel infoPanel;
    protected JPanel warCBBCEventInfoPanel;
    protected JPanel industryInfoPanel;
    private IndustryPriceUpDownPanel industryPriceUDPanel;
    protected IQLabel industryName;
    private PriceUpDownBar industryRatioBar;
    private IQLabel industryRightBracket;

    protected IQLabel ETFLinkLabel;
    protected IQLabel war_cbbc_type;
    protected IQAdvanceEventLabel eventReminderValue;
    protected IQImageLabel warCBBCEventReminderValue;

    protected EventReminderStruct evtReminderStruct = new EventReminderStruct();
    protected EventReminderStruct oldEvtReminderStruct;

    protected JPanel linkBtnPanel;
    protected final ArrayList<ImagePanel> linkBtnList = new ArrayList<ImagePanel>();

    protected ImagePanel transBtn = new ImagePanel(ResManager.getIcon(StaticConst.ICON_LINK_TRANSACTION));
    // private ImagePanel brokerBtn = new ImagePanel(ResManager.getIcon(StaticConst.ICON_LINK_BROKER));
    private ImagePanel brokerBtn;
    protected ImagePanel compBtn = new ImagePanel(ResManager.getIcon(StaticConst.ICON_LINK_COMPANY));
    protected ImagePanel chartBtn = new ImagePanel(ResManager.getIcon(StaticConst.ICON_LINK_CHART));
    protected ImagePanel warBtn = new ImagePanel(ResManager.getIcon(StaticConst.ICON_LINK_WARRANT));
    protected ImagePanel CBBCBtn = new ImagePanel(ResManager.getIcon(StaticConst.ICON_LINK_CBBC));
    protected ImagePanel newsBtn = new ImagePanel(ResManager.getIcon(StaticConst.ICON_LINK_NEWS));
    protected ImagePanel quoteBtn = new ImagePanel(ResManager.getIcon(StaticConst.ICON_LINK_QUOTE));

    protected IQLabel shhkMarkLabel;

    private boolean isTransaction = false;
    private boolean isShHk = false;

    protected String secCode = "1";
    private static final String LEFT_BRACKET_STR = "[";
    private static final String RIGHT_BRACKET_STR = "]";

    private static JLayeredPane layeredPane;
    private static RootPaneContainer topContainer;
    private Screen transactionScreen;

    public CodeSearchJPanel cdSearchJPanel;
    private ImageIcon stockSuspendIcon;

    private int availableTradingDay = -1;
    private String lastTradingDate = "";

    private Map<String, String> ashareStkEventReminder = new HashMap<String, String>();
    private Map<String, String> ashareStkEventReminderToolTip = new HashMap<String, String>();

    private List<String> ashareStkEventReminderST = new ArrayList<String>();
    private String delist_str = "\u9000\u5e02";
    double autoResizeRatio = IQController.monitorRatio;

    String POS_Status = null;
    String CAS_Status = null;
    String POS_Indicator = null;
    String CAS_Indicator = null;
    boolean isSuspended_Indicator = false;
    
    protected boolean isEligible_CAS = false; 
    protected boolean isEligible_POS = false;
    protected boolean isEligible_VCM = false;
    
    public HisStack getHisStack() {
        return hisStack;
    }

    public void regFieldsToScreen(boolean bSubmit) {
        this.getIndustryPriceUDPanel().regFieldsToScreen(bSubmit);
        super.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        this.getIndustryPriceUDPanel().unRegFieldsToScreen(bSubmit);
        super.unRegFieldsToScreen(bSubmit);
    }

    public HeaderPanel(Screen screen, boolean isTransaction) {
        this(screen, isTransaction, false);
    }

    public HeaderPanel(Screen screen, boolean isTransaction, boolean isShhk) {
        this.screen = screen;
        this.isTransaction = isTransaction;
        this.isShHk = isShhk;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    public HeaderPanel() {
    }

    public void rebuildLinkBtnPanel(int secType) {
        this.createDynamicLinkButton(secType);

        linkBtnPanel.removeAll();
        if ((linkBtnList != null) && (linkBtnList.size() > 0)) {
            // TableLayout tl = (TableLayout) (linkBtnPanel.getLayout());
            int size = linkBtnList.size();

            //double[] colSize = new double[12];
            //double[] colSize = new double[8];
            double[] colSize = new double[size*2];
            //int enlargePlace = 0;
            //double linkBtnPanelWidth = 144D;
            double linkBtnPanelWidth = 99D;
            //if (this.isShHk && this.isTransaction) {
                  //n = 4;
                  //linkBtnPanelWidth = 44D;
            // }

            if (this.isShHk && this.isTransaction) {
                linkBtnPanelWidth = 49D;
            } else if (!this.isShHk && this.isTransaction) {
                linkBtnPanelWidth = 74D;
            }
            
            for (int i = 0; i < colSize.length; i++) {
                if (i % 2 == 0) {
                    colSize[i] = 24 / linkBtnPanelWidth;
                } else {
                    colSize[i] = 1;
                }
            }
            colSize[colSize.length - 1] = 1;
            double new_size[][] = { colSize, { 2, TableLayoutConstants.FILL, 2 } };
            linkBtnPanel.setLayout(new TableLayout(new_size));

            for (int i = 0; i < size; i++) {
                Component comp = (Component) (linkBtnList.get(i));
                //linkBtnPanel.add(comp, (n - (size * 2) + (i * 2)) + ", 1");
                linkBtnPanel.add(comp, i * 2 + ", 1");
            }
        }
        linkBtnPanel.revalidate();
        linkBtnPanel.repaint();
    }

    // eventReminderValue
    public void changeSecCode(String code) {
        secCode = code;
        // reset normal for stock
        eventReminderValue.clearData();

        warCBBCEventReminderValue.setText("");
        warCBBCEventReminderValue.setImage(null);
        availableTradingDay = -1;
        lastTradingDate = "";
        
        this.isTrigger_VCM(false);
        
        
        oldEvtReminderStruct = null;

        int secType = Util.getSecType(code);
        secType = (secType == DataLoadScreen.SEC_TYPE_NONE) ? DataLoadScreen.SEC_TYPE_STOCK : secType;
        this.rebuildLinkBtnPanel(secType);

        refreshEventWhenAShareOrDTDCorETF(code);

        infoPanel.removeAll();
        warCBBCEventInfoPanel.removeAll();
        // if (industryInfoPanel.getParent() == this) {
        // this.remove(industryInfoPanel);
        // } else if (warCBBCEventInfoPanel.getParent() == this) {
        // this.remove(warCBBCEventInfoPanel);
        // }
        final double BW = 890D;
        
        final double w_non_Stock = 400;
        final double w_Stock = 372;

        final double w_non_etf_industryInfor_Width = 147;
        final double w_etf_industryInfor_Width = 2;

        
        industryInfoPanel.setVisible(false);
        warCBBCEventInfoPanel.setVisible(false);
        
        tableLayout.setColumn(6, w_non_etf_industryInfor_Width / BW); //recover ,because it may be changed by ETF
        
        switch (secType) {
        case DataLoadScreen.SEC_TYPE_STOCK: {
                tableLayout.setColumn(3, w_Stock / BW);
                infoPanel.add(eventReminderValue, "0,0,2,0");
                if (StaticDataController.isAShareCode(secCode)) {
                    String industrCode = StaticDataController.getAShareIndustryCode(secCode);
                    if (industrCode != null && !industrCode.trim().equals("")) {
                        String industryNameStr = StaticDataController.getAShareIndustryName(industrCode, ResManager
                                .getLanguage());
                        industryName.setText(HeaderPanel.LEFT_BRACKET_STR + industryNameStr);
                        industryName.setToolTipText(industryNameStr);
                        industryInfoPanel.setVisible(true);
                    }
                } else {
                    String industryCode = Util.getCodeIndustry(secCode);
                    if ((industryCode != null) && (!industryCode.trim().equals(""))) {
                        industryName.setText(HeaderPanel.LEFT_BRACKET_STR + Util.getIndustryNameBySecCode(secCode));
                        industryName.setToolTipText(Util.getIndustryNameBySecCode(secCode));
                        industryInfoPanel.setVisible(true);
                    }
                    
                    if (Util.isETF(code) ) {
                        tableLayout.setColumn(3, w_non_Stock / BW);
                        tableLayout.setColumn(6, w_etf_industryInfor_Width/BW);
                    }
                }

            break;
        }
        case DataLoadScreen.SEC_TYPE_WARR: {
            tableLayout.setColumn(3, w_non_Stock / BW);
            infoPanel.add(war_cbbc_type, "0, 0,2,0");
            warCBBCEventInfoPanel.add(warCBBCEventReminderValue, "0,0");
            this.add(warCBBCEventInfoPanel, "6,1");
            warCBBCEventInfoPanel.setVisible(true);

            war_cbbc_type.setText(this.getWarCBBCTypeStr(secCode));

            break;
        }
        case DataLoadScreen.SEC_TYPE_CBBC: {
            tableLayout.setColumn(3, w_non_Stock / BW);
            infoPanel.add(war_cbbc_type, "0, 0,2,0");
            warCBBCEventInfoPanel.add(warCBBCEventReminderValue, "0,0");
            this.add(warCBBCEventInfoPanel, "6,1");
            warCBBCEventInfoPanel.setVisible(true);
            war_cbbc_type.setText(this.getWarCBBCTypeStr(secCode));

            break;
        }
        default: {
            break;
        }
        }
        
        infoPanel.revalidate();
        infoPanel.repaint();
        
        warCBBCEventInfoPanel.revalidate();
        warCBBCEventInfoPanel.repaint();
        
        this.revalidate();
        this.repaint();

    }

    private void refreshEventWhenAShareOrDTDCorETF(String code) {
        String aShareCode = StaticDataController.getAShareCode(code);
        if (aShareCode != null) {
            this.eventReminderValue.refreshValue(EventType.AH, ResManager.getText("SingleQuoteScreen.AshareEvent"));
        }
        String dtdcCode = StaticDataController.getDTDCCode(code);
        if (dtdcCode != null) {
            this.eventReminderValue.refreshValue(EventType.DTDC, ResManager.getText("SingleQuoteScreen.DTDCEvent"));
        }
        
        if(Util.isETF(code)){
        	this.eventReminderValue.refreshValue(EventType.ETF, ResManager.getText("SingleQuoteScreen.ETFEvent"));
        }
    }

    private ImageIcon getSHHKEvent(String stockConnectType, String fieldID) {
        if (stockConnectType == null || stockConnectType.equals("")) {
            return null;
        }
        ImageIcon showText = null;
        String tipText = null;
        boolean isAShare = StaticDataController.isAShareCode(secCode);
        if (isAShare) {
            if (stockConnectType.equals("C")) {
                if (StaticDataController.isSHShareCode(secCode)) {
                    if(ResManager.getLanguage()== ResManager.TC){
                        showText = ResManager.getIcon("SH_Southbound_TC_Icon");
                        
                  } else if(ResManager.getLanguage()== ResManager.SC){
                       showText = ResManager.getIcon("SH_Southbound_SC_Icon");
                      
                   }
                   else{
                        showText = ResManager.getIcon("SH_Southbound_En_Icon");
                   }
                  // showText = ResManager.getIcon("NB_SB_Icon");
                    tipText = ResManager.getText("SingleQuoteScreen.ToolTip_SHBuySell");
                } else if (StaticDataController.isSZShareCode(secCode)) {
                    if(ResManager.getLanguage()== ResManager.TC){
                        showText = ResManager.getIcon("SZ_Southbound_TC_Icon");
                        
                  }
                    else if(ResManager.getLanguage()== ResManager.SC){
                       showText = ResManager.getIcon("SZ_Southbound_SC_Icon");
                      
                   }
                   else{
                        showText = ResManager.getIcon("SZ_Southbound_En_Icon");
                   }
                    //showText = ResManager.getIcon("NB_SB_Icon");
                    tipText = ResManager.getText("SingleQuoteScreen.ToolTip_SZBuySell");
                    if ("P".equals(limitedProfInvestorFlag)) {
                        if(ResManager.getLanguage()== ResManager.TC){
                            showText = ResManager.getIcon("Pro_Investor_TC_Icon");
                            
                      }
                        else if(ResManager.getLanguage()== ResManager.SC){
                           showText = ResManager.getIcon("Pro_Investor_SC_Icon");
                          
                       }
                       else{
                            showText = ResManager.getIcon("Pro_Investor_EN_Icon");
                       }
                        
                        tipText = decorateToolTips(tipText);
                    }
                }
            } else if (stockConnectType.equals("E")) {
                if (StaticDataController.isSHShareCode(secCode)) {
                    if(ResManager.getLanguage()== ResManager.TC){
                        showText = ResManager.getIcon("EX_SHHK_TC_Icon");
                        
                  }
                    else if(ResManager.getLanguage()== ResManager.SC){
                       showText = ResManager.getIcon("EX_SHHK_SC_Icon");
                      
                   }
                   else{
                        showText = ResManager.getIcon("EX_SHHK_EN_Icon");
                   }
                 
                    
                    //showText = ResManager.getIcon("EX_SHHK_Icon");
                    tipText = ResManager.getText("SingleQuoteScreen.ToolTip_SHSellOnly");
                    
                    
                } else if (StaticDataController.isSZShareCode(secCode)) {
                    if(ResManager.getLanguage()== ResManager.TC){
                        showText = ResManager.getIcon("EX_SZHK_TC_Icon");
                        
                  }
                    else if(ResManager.getLanguage()== ResManager.SC){
                       showText = ResManager.getIcon("EX_SZHK_SC_Icon");
                      
                   }
                   else{
                        showText = ResManager.getIcon("EX_SZHK_EN_Icon");
                   }
                    
                   // showText = ResManager.getIcon("EX_SHHK_Icon");
                   
                    tipText = ResManager.getText("SingleQuoteScreen.ToolTip_SZSellOnly");
                    
                    if ("P".equals(limitedProfInvestorFlag)) {
                        if(ResManager.getLanguage()== ResManager.TC){
                            showText = ResManager.getIcon("EX_Pro_Investor_TC_Icon");
                            
                      }
                        else if(ResManager.getLanguage()== ResManager.SC){
                           showText = ResManager.getIcon("EX_Pro_Investor_SC_Icon");
                          
                       }
                       else{
                            showText = ResManager.getIcon("EX_Pro_Investor_EN_Icon");
                       }
                        tipText = decorateToolTips(tipText);
                        
                    }
                }
            }
        } else {
            if (ResManager.getFieldID("S_HK_SZ_StockConnect").equals(fieldID)) {
                String szHKTipText = null;
                if (stockConnectType.equals("C")) {
                    if(ResManager.getLanguage()== ResManager.TC){
                        showText = ResManager.getIcon("SZ_Southbound_TC_Icon");
                        
                  }
                    else if(ResManager.getLanguage()== ResManager.SC){
                       showText = ResManager.getIcon("SZ_Southbound_SC_Icon");
                      
                   }
                   else{
                        showText = ResManager.getIcon("SZ_Southbound_En_Icon");
                   }
                    szHKTipText = ResManager.getText("SingleQuoteScreen.ToolTip_HKSZBuySell");
                    
                } else if (stockConnectType.equals("E")) {
                    if(ResManager.getLanguage()== ResManager.TC){
                        showText = ResManager.getIcon("EX_SZ_Southbound_TC_Icon");
                        
                  }
                    else if(ResManager.getLanguage()== ResManager.SC){
                       showText = ResManager.getIcon("EX_SZ_Southbound_SC_Icon");
                      
                   }
                   else{
                        showText = ResManager.getIcon("EX_SZ_Southbound_EN_Icon");
                   }
                    szHKTipText = ResManager.getText("SingleQuoteScreen.ToolTip_HKSZSellOnly");
                    
                    
                }
                this.eventReminderValue.refreshToolTips(EventType.HK_SZ, szHKTipText);
                return showText;
            } else {
                if (stockConnectType.equals("C")) {//Connection
                    if(ResManager.getLanguage()== ResManager.TC){
                        showText = ResManager.getIcon("SH_Southbound_TC_Icon");
                        
                  }
                    else if(ResManager.getLanguage()== ResManager.SC){
                       showText = ResManager.getIcon("SH_Southbound_SC_Icon");
                      
                   }
                   else{
                        showText = ResManager.getIcon("SH_Southbound_En_Icon");
                   }
                    tipText = ResManager.getText("SingleQuoteScreen.ToolTip_HKSHBuySell");
                } else if (stockConnectType.equals("E")) {//Expired 
                    
                    if(ResManager.getLanguage()== ResManager.TC){
                        showText = ResManager.getIcon("EX_SH_Southbound_TC_Icon");
                        
                  }
                    else if(ResManager.getLanguage()== ResManager.SC){
                       showText = ResManager.getIcon("EX_SH_Southbound_SC_Icon");
                      
                   }
                   else{
                        showText = ResManager.getIcon("EX_SH_Southbound_EN_Icon");
                   }
                    //showText = ResManager.getIcon("EX_SH_Southbound_Icon");
                    tipText = ResManager.getText("SingleQuoteScreen.ToolTip_HKSellOnly");
                    }
                }
            }
        
        this.eventReminderValue.refreshToolTips(EventType.HK_A_COMMON, tipText);
        return showText;
    }

    private String decorateToolTips(String tipText) {
        StringBuilder stringBuilder = new StringBuilder();
        tipText = stringBuilder.append("<html>").append(tipText).append("<br>")
                .append(ResManager.getText("SingleQuoteScreen.ToolTip_LimitedProf")).append("</html>").toString();
        return tipText;
    }

    // private String getWarCBBCTypeStr(String code) {
    public String getWarCBBCTypeStr(String code) {
        if ((code == null) || (code.trim().equals(""))) {
            return "";
        }

        String typeStr = "";
        int secType = Util.getSecType(code);
        if (secType == DataLoadScreen.SEC_TYPE_WARR) {
            int warType = Util.getWarrantType(code);
            if (warType == DataLoadScreen.SEC_TYPE_CALL) {
                typeStr = ResManager.getText("SingleQuoteScreen.Call");
            } else if (warType == DataLoadScreen.SEC_TYPE_PUT) {
                typeStr = ResManager.getText("SingleQuoteScreen.Put");
            } else if (warType == DataLoadScreen.SEC_TYPE_WAR_INL) {
                typeStr = ResManager.getText("SingleQuoteScreen.inline");
            } else {
                typeStr = "";
            }
        } else if (secType == DataLoadScreen.SEC_TYPE_CBBC) {
            int cbbcType = Util.getCBBCNRType(code);
            if (cbbcType == DataLoadScreen.SEC_TYPE_Bull_R) {
                typeStr = ResManager.getText("SingleQuoteScreen.RBull");
            } else if (cbbcType == DataLoadScreen.SEC_TYPE_Bull_N) {
                typeStr = ResManager.getText("SingleQuoteScreen.NBull");
            } else if (cbbcType == DataLoadScreen.SEC_TYPE_BEAR_R) {
                typeStr = ResManager.getText("SingleQuoteScreen.RBear");
            } else if (cbbcType == DataLoadScreen.SEC_TYPE_BEAR_N) {
                typeStr = ResManager.getText("SingleQuoteScreen.NBear");
            } else {
                typeStr = "";
            }
        }
        return typeStr;
    }

    protected ArrayList<ImagePanel> createDynamicLinkButton(int secType) {
        linkBtnList.clear();

        if (this.isTransaction) {
            if (!isShHk) {
                linkBtnList.add(brokerBtn);
            }
            linkBtnList.add(quoteBtn);
            linkBtnList.add(newsBtn);
            return linkBtnList;
        }

        switch (secType) {
        case DataLoadScreen.SEC_TYPE_STOCK: {
            if (StaticDataController.isAShareCode(secCode)) {
                linkBtnList.add(transBtn);
                linkBtnList.add(compBtn);
                linkBtnList.add(chartBtn);
                linkBtnList.add(newsBtn);
            } else {
                linkBtnList.add(brokerBtn);
                linkBtnList.add(transBtn);
                linkBtnList.add(compBtn);
                linkBtnList.add(chartBtn);
//                linkBtnList.add(CBBCBtn);
//                linkBtnList.add(warBtn);
            }

            break;
        }
        case DataLoadScreen.SEC_TYPE_WARR: {
            linkBtnList.add(brokerBtn);
            linkBtnList.add(warBtn);
            linkBtnList.add(transBtn);
            linkBtnList.add(chartBtn);
            break;
        }
        case DataLoadScreen.SEC_TYPE_CBBC: {
            linkBtnList.add(brokerBtn);
            linkBtnList.add(CBBCBtn);
            linkBtnList.add(transBtn);
            linkBtnList.add(chartBtn);
            break;
        }
        case DataLoadScreen.SEC_TYPE_ETF: {
            break;
        }
        default:
            break;
        }

        return linkBtnList;
    }

    // private void createGUI()
    private int SINGLE_COMBOX_IGNORKEYS = 1010;
    private MouseAdapter linksBtnMouseListener;
    private TableLayout tableLayout;
    protected String ashareToolTipTmp = "";
    
    private ImageIcon vcmIcon;
    private ImageIcon casIcon;
    private ImageIcon casGrayIcon;

    private ImageIcon posIcon;
    private ImageIcon posGrayIcon;

    protected RefreshableObj VCM_POS_CAS_TriggerRefreshObj;
    protected boolean IS_VCM_AM;
    protected IQLabel limitedProfInvestorLabel;
    protected String limitedProfInvestorFlag;
    protected String connectType;

    protected void createGUI() {
        this.initAShareEventReminderText();

        /* CodeSearchJPanel */
        initInputAble();
        cdSearchJPanel = isTransaction ? new CodeSearchJPanel(transactionScreen, true) : new CodeSearchJPanel(screen,
                true);
        cdSearchJPanel.getCurrSelectedTab().setColor();

        // textField = new IQTextField("");
        textField.setBorder(BorderFactory.createBevelBorder(BevelBorder.LOWERED));
        textField.setDocument(new KeyIgnorDocument(ResManager.getIgnorKeys(isTransaction ? IQClient.TRANSACTION_ID
                : SINGLE_COMBOX_IGNORKEYS)));

        KeyStroke ks_space = KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0);
        textField.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_space, "space");
        textField.getActionMap().put("space", new SpaceAction());

        textField.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {
                String text = textField.getText().trim();
                textField.setText("");
                if (Util.validateCode(text)) {
                    jumpScreenAccordingCode(text);
                } else {
                    if (!"".equals(text))
                        cdSearchJPanel.getCurrSelectedTab().changeDefaultCode();
                    setCodeSearchVisible(false);
                }

            }
        });

        textCombobox.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (e.getModifiers() != ActionEvent.MOUSE_EVENT_MASK) {
                    return;
                }
                String code = (String) textCombobox.getSelectedItem();
                if (Util.validateCode(code)) {
                    jumpScreenAccordingCode(code);
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            textField.setText("");
                        }
                    });
                }
            }
        });

        if (!(screen instanceof QuarterQuoteScreen) && !(screen instanceof VerticalQuoteScreen)
                && !(screen instanceof ChartQuoteScreen)) {
            textField.addKeyListener(new java.awt.event.KeyAdapter() {
                public void keyPressed(KeyEvent e) {
                    switch (e.getKeyCode()) {
                    case KeyEvent.VK_DOWN:
                        KeyStroke ks = KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0);
                        textCombobox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks, "down");
                        if (cdSearchJPanel.isVisible()) {
                            textCombobox.getActionMap().put("down", noneAction);
                        } else {
                            textCombobox.getActionMap().put("down", downAction);
                        }
                        break;
                    case KeyEvent.VK_PAGE_DOWN:
                        KeyStroke pdown = KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_DOWN, 0);
                        textCombobox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(pdown, "pagedown");
                        if (cdSearchJPanel.isVisible()) {
                            textCombobox.getActionMap().put("pagedown", noneAction);
                        } else {
                            textCombobox.getActionMap().put("pagedown", pageDownAction);
                        }
                        break;
                    case KeyEvent.VK_PAGE_UP:
                        KeyStroke pup = KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_UP, 0);
                        textCombobox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(pup, "pageup");
                        if (cdSearchJPanel.isVisible()) {
                            textCombobox.getActionMap().put("pageup", noneAction);
                        } else {
                            textCombobox.getActionMap().put("pageup", pageUpAction);
                        }
                        break;
                    }
                }

                public void keyReleased(KeyEvent e) {
                    topContainer = isTransaction ? getTopContainer(transactionScreen) : getTopContainer(screen);
                    if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                        if (textField.getText().trim().equals("") && textCombobox.isPopupVisible()) {
                            textCombobox.setSelectedIndex(0);
                        }
                    }
                    if (topContainer == null) {
                        return;
                    }
                    layeredPane = topContainer.getLayeredPane();
                    Point p = isTransaction ? ResManager.getRBPoint(topContainer, transactionScreen) : ResManager
                            .getRBPoint(topContainer, screen);
                    if (layeredPane != null) {
                        // if input is stock, no code search
                        if (isNum(textField.getText())) {
                            setCodeSearchVisible(false);
                            return;
                        }
                        int x = (int) p.getX() - getWidth();
                        int y = (int) p.getY() + textField.getHeight() - 25;
                        // int y = HeaderPanel.this.getHeight() + textField.getHeight() + 15;
                        if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
                            cdSearchJPanel
                                    .setBounds(x, y, (int) ((getWidth() / 2.4)),
                                               (int) ((IQClient.HEIGHT / 2.75D * ((TableLayout) getLayout()).ratio)));
                        } else {
                            cdSearchJPanel
                                    .setBounds(x, y, (int) ((getWidth() / 2.4)),
                                               (int) ((IQClient.HEIGHT / 3.0D * ((TableLayout) getLayout()).ratio)));
                        }

                        cdSearchJPanel.getCurrSelectedTab().highlightRow = 0;
                        cdSearchJPanel.getCurrSelectedTab().setTableInfocus(false);
                        // cdSearchJPanel.codeSearchListTablePanel.setHighlightString(textField.getText().toUpperCase());

                        // layeredPane.add(((SingleQuoteScreen)screen).getCdSrchJPanel(), JLayeredPane.POPUP_LAYER, 0);
                        layeredPane.add(cdSearchJPanel, JLayeredPane.POPUP_LAYER, 0);
                        // int x = IQClient.PARENT_FRAME.getWidth() - getWidth() + textField.getX() - 20 ;
                        // int y = getHeight() + textField.getHeight() + 10;
                        // int x = (int)p.getX() - getWidth() + textField.getX();

                    }

                    // textCombobox.requestFocusInWindow();

                    switch (e.getKeyCode()) {
                    case KeyEvent.VK_ENTER:
                    case KeyEvent.VK_ESCAPE:
                        setCodeSearchVisible(false);
                        textField.setText("");
                        break;
                    case KeyEvent.VK_SPACE:
                        break;
                    case KeyEvent.VK_DOWN:
                        // layeredPane.requestFocusInWindow();
                        cdSearchJPanel.getCurrSelectedTab().setTableInfocus(true);
                        cdSearchJPanel.getCurrSelectedTab().getCodeSearchTable().requestFocusInWindow();
                        break;
                    case KeyEvent.VK_UP:
                        cdSearchJPanel.getCurrSelectedTab().setCurrPage(1);
                        break;
                    case KeyEvent.VK_PAGE_DOWN:
                        cdSearchJPanel.getCurrSelectedTab().setCurrPage(0);
                        break;
                    case KeyEvent.VK_PAGE_UP:
                        cdSearchJPanel.getCurrSelectedTab().setCurrPage(1);
                        break;

                    default:
                        // cdSearchJPanel.codeSearchListTablePanel.query(textField.getText().toUpperCase(), null, "");
                        textCombobox.hidePopup();
                        setCodeSearchVisible(true);
                        break;
                    }
                    if ("".equals(textField.getText()))
                        setCodeSearchVisible(false);
                }
            });
        }

        Document doc = textField.getDocument();
        doc.addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) {
            }

            public void insertUpdate(DocumentEvent e) {
                if (!"".equals(textField.getText()) && textField.getText() != null) {
                    if (isNum(textField.getText()))
                        return;
                    cdSearchJPanel.query(textField.getText().toUpperCase(), screen.getCode());
                }
            }

            public void removeUpdate(DocumentEvent e) {
                if (!"".equals(textField.getText()) && textField.getText() != null) {
                    if (isNum(textField.getText()))
                        return;
                    cdSearchJPanel.query(textField.getText().toUpperCase(), screen.getCode());
                }
            }
        });

        // textField.addFocusListener(new FocusListener() {
        // public void focusGained(FocusEvent e) {
        // IQClient.printFocus("SQ textField in Headpanel focusGained");
        // cdSearchJPanel.getCurrSelectedTab().setTableInfocus(false);
        // }
        //
        // public void focusLost(FocusEvent e) {
        // if (!cdSearchJPanel.getCurrSelectedTab().getTableInfocus()) {
        // IQClient.printFocus("SQ textField in Headpanel focus Lost");
        //
        // setCodeSearchVisible(false);
        // }
        // }
        // });

        secChiEngNameLabel = new SecurityChiEngNameLabel();
        industryInfoPanel = createIndustryInfoPanel();
        industryInfoPanel.setOpaque(false);

        war_cbbc_type = new IQLabel();
        ETFLinkLabel = new IQLabel();
        ETFLinkLabel.addMouseListener(new HandCursorLabelMouseListener(true) {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!isEmpty(e)) {
                    // System.out.println("Click ETF = " + secCode);
                    String key = StaticConst.URL_ETF;
                    String[] params = { secCode };
                    IQController.openWebLink(key, params);
                }
            }
        });

        eventReminderValue = new IQAdvanceEventLabel() {
            @Override
            public void refresh(String fieldID, Object value) {
                if (value == null) {
                    return;
                }
                if (ResManager.getFieldID("prefixGBName").equalsIgnoreCase(fieldID)) {
                    if (StaticDataController.isAShareCode(secCode)) {
                        String txt = value.toString();
                        String txtVal = null;
                        String tempStr = "";
                        if (!txt.equals("")) {
                            if (txt.length() > 1 && txt.endsWith("2")) {
                                tempStr = txt.substring(0, txt.length() - 1);
                                txtVal = ResManager.getText(ashareStkEventReminder.get(tempStr));
                            } else {
                                txtVal = ResManager.getText(ashareStkEventReminder.get(txt));
                            }
                        }
                        eventReminderValue.refreshValue(EventType.riskAlert, txtVal);
                    }
                } else if (ResManager.getFieldID("StkSuspendReminder").equalsIgnoreCase(fieldID)) { // 286 FID
                    String bodyTxt = (String) value;
                    // SS response value:
                    // "" (empty) - no data for SS
                    // 0 - normal
                    // 1 - suspend status
                    if ("".equals(bodyTxt)) {
                        evtReminderStruct.setType(EventReminderStruct.UNKNOW);

                    } else if ("0".equals(bodyTxt)) {
                        eventReminderValue.refreshValue(EventType.suspended, null);

                    } else if ("1".equals(bodyTxt)) {
                        eventReminderValue.refreshValue(EventType.suspended, stockSuspendIcon);
                        isSuspended_Indicator = true;
                    }
                } else {
                    String[] contents = ((String) value).split("\\|");
                    if ((contents != null) && (contents.length == 3)) {
                        evtReminderStruct.setTranDay(Integer.valueOf(contents[0]));
                        evtReminderStruct.setType(Integer.valueOf(contents[1]));
                        evtReminderStruct.setMessage(contents[2]);
                        refreshEventReminderData(evtReminderStruct);
                    } else {
                        System.err.println("CSV format err, FieldID = " + fieldID + ", value = " + value);
                    }

                }

            }
        };

        eventReminderValue.applyDefaultOrder();
        VCM_POS_CAS_TriggerRefreshObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
            	
                if (ResManager.getFieldID("D_VcmTrigger").equals(fieldID)) {
                    VcmTriggeStruct struct = (VcmTriggeStruct) value;
                    VcmTriggePeriodStruct vcm = struct.getlastRecord();
                    if (vcm != null) {
                        IS_VCM_AM = vcm.isMoringRecordIndicator();
                        if (vcm.isIndicator()) {
                            isTrigger_VCM(true);
                        } else {
                            isTrigger_VCM(false);
                        }
                    }
                } else if (ResManager.getFieldID("D_CASStatus").equals(fieldID)) {
                	String status = (String) value;
                	isTrigger_CAS(status);
                } else if (ResManager.getFieldID("D_POSStatus").equals(fieldID)) {
                	String status = (String) value;
                	isTrigger_POS_Status(status);
                	
                } else if (ResManager.getFieldID("D_POSIndicator").equals(fieldID)) {
                	String status = (String) value;
                	isTrigger_POS_Indicator(status);
                } 
            }
        };

        warCBBCEventReminderValue = new IQImageLabel() {
            public void refresh(String fieldID, Object value) {
                warCBBCEventReminderValue.setText("");
                if (value == null) {
                    return;
                }
                if (ResManager.getFieldID("availableTradingDay").equalsIgnoreCase(fieldID)) {
                    availableTradingDay = ((Long) value).intValue();
                }
                if (ResManager.getFieldID("lastTradingDate").equalsIgnoreCase(fieldID)) {
                    lastTradingDate = (String) value;
                }
                if (availableTradingDay >= 0 && availableTradingDay < 5 && !"".equals(lastTradingDate)) {
                    boolean isExpired = GeneralUtilities.isWarrCBBCEventReminderExpired(lastTradingDate);
                    if (!isExpired) {
                        String eventMessage = GeneralUtilities.getWarrCBBCEventReminderMessage(availableTradingDay);
                        warCBBCEventReminderValue.setText(eventMessage);
                        warCBBCEventReminderValue.setToolTipText(eventMessage);
                    }
                }
            }
        };

        warCBBCEventReminderValue.setVerticalAlignment(SwingConstants.CENTER);
        warCBBCEventReminderValue.setVerticalTextPosition(SwingConstants.CENTER);
        warCBBCEventInfoPanel = new JPanel(new TableLayout(
                new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        warCBBCEventInfoPanel.setOpaque(false);

        initEventReminderMouseAction();

        ETFLinkLabel.setVerticalAlignment(SwingConstants.CENTER);
        war_cbbc_type.setVerticalAlignment(SwingConstants.CENTER);
        eventReminderValue.setVerticalAlignment(SwingConstants.CENTER);
        eventReminderValue.setHorizontalAlignment(SwingConstants.CENTER);

        ETFLinkLabel.setVerticalTextPosition(SwingConstants.CENTER);
        war_cbbc_type.setVerticalTextPosition(SwingConstants.CENTER);
        eventReminderValue.setVerticalTextPosition(SwingConstants.CENTER);

        infoPanel = new JPanel(new TableLayout(new double[][] { { TableLayout.FILL, 1, TableLayout.PREFERRED, 3 },
                { TableLayout.FILL } }));
        infoPanel.setOpaque(false);

        limitedProfInvestorLabel = new IQLabel() {
            private static final long serialVersionUID = 1L;

            public void refresh(String fieldID, Object value) {
                if (value != null && "P".equalsIgnoreCase(value.toString())) {
                    limitedProfInvestorFlag = "P";
					
                    ImageIcon icon =  getSHHKEvent(connectType, fieldID);
                    eventReminderValue.refreshValue(EventType.HK_A_COMMON, icon);
					
                    // getSHHKEvent(connectType, fieldID);
                    // Object obj = eventReminderValue.getEventValueByType(EventType.HK_A_COMMON);
                    // if (obj != null && !"".equals(obj)) {
                    //     eventReminderValue.refreshToolTips(EventType.HK_A_COMMON, obj.toString() + "#");
                    // }
                }
            }
        };

        shhkMarkLabel = new IQLabel() {
            private static final long serialVersionUID = 1L;

            public void refresh(String fieldID, Object value) {
                connectType = value.toString();
                ImageIcon shhkMarkType = getSHHKEvent(value.toString(), fieldID);
                if (shhkMarkType != null) {
                    if (ResManager.getFieldID("S_HK_SZ_StockConnect").equals(fieldID)) {
                        eventReminderValue.refreshValue(EventType.HK_SZ, shhkMarkType);
                    } else {
                        eventReminderValue.refreshValue(EventType.HK_A_COMMON, shhkMarkType);
                    }
                }
            }
        };
        linkBtnPanel = createLinksPanel();
        linkBtnPanel.setOpaque(false);

        textField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE && textCombobox.isPopupVisible()) {
                    textField.setText("");
                }
            }
        });

        this.setBorder(Util.createTitleBarBorder());

        final double BW = 890D;
        int gap = 2;
        //double linkButtonWidth = 142 / BW;
        double linkButtonWidth = 99 / BW;    //warIcon = 24 + 1 pixel space + cbbcIcon = 24 + 1 pixel space, should be 99
        if (this.isShHk && this.isTransaction) {
            linkButtonWidth = 49 / BW;
        } else if (!this.isShHk && this.isTransaction) {
            linkButtonWidth = 74 / BW;
        }
//        if (this.isTransaction) {
//            //linkButtonWidth = 47 / BW;
//            //gap = 5;
//            linkButtonWidth = 75 / BW;
//            gap = 1;
//        }
        double[][] size = { { 3, 65 / BW, 10, 400 / BW, 2, TableLayoutConstants.FILL, 147 / BW, gap, linkButtonWidth }, // 144+56 116
                { 5 / 40D, TableLayoutConstants.FILL, 8 / 40D } };
        
        tableLayout = new TableLayout(size);
        this.setLayout(tableLayout);
        this.add(textCombobox, "1, 1");
        this.add(secChiEngNameLabel, "3, 1");
        this.add(infoPanel, "5, 1");
        this.add(industryInfoPanel, "6, 1");
        this.add(warCBBCEventInfoPanel, "6,1");
        this.add(linkBtnPanel, "8, 1");
    }

    protected void jumpScreenAccordingCode(String newCode) {
        boolean isAshare = StaticDataController.isAShareCode(newCode);
        String tmpCode = newCode;
        if (!isAshare) {
            tmpCode = Util.codeTrim(newCode);
        }
        secChiEngNameLabel.refresh(ResManager.getFieldID("code"), tmpCode);
        if (isChangeCode(tmpCode)) {
            if (isAshare) {
                secCode = Util.formatAShareCode(newCode);
                if (screen instanceof SingleQuoteScreen) {
                    forwardAShareScreen(secCode);
                    return;
                }
            } else {
                secCode = tmpCode;
                if (screen instanceof ShHkQuoteScreen) {
                    forwardHongkongScreen(newCode);
                    return;
                }
            }
            screen.changeSecCode(secCode);
        }
    }

    private void forwardHongkongScreen(String newCode) {
        IQController.getInstance().userPressedMenuitem(IQClient.SINGLE_QUOTE_ID,
                                                       IQController.putCode(IQClient.SINGLE_QUOTE_ID, secCode));
    }

    private void forwardAShareScreen(String newCode) {
        IQController.getInstance().userPressedMenuitem(IQClient.SH_ASHARES_QUOTE_ID,
                                                       IQController.putCode(IQClient.SH_ASHARES_QUOTE_ID, newCode));
    }

    private boolean isChangeCode(String newCode) {
        if (newCode != null && !newCode.equals(Util.getDisCode(this.secCode))) {
            return true;
        }
        return false;
    }

    protected void refreshEventReminderData(EventReminderStruct struct) {
        if (struct != null) {
            String eventText = "";
            String dayText = "";
            int type = struct.getType();
            Integer day = struct.getTranDay();

            if ((day == null) && (type <= 0)) {
                return;
            }

            switch (type) {
            case EventReminderStruct.SUSPEND_DATA: {
                eventText = ResManager.getText("SingleQuoteScreen.Stk_Suspend_Event");
                break;
            }
            case EventReminderStruct.EX_DATE: {
                eventText = ResManager.getText("SingleQuoteScreen.ExDate_Event");
                break;
            }
            case EventReminderStruct.RESULT_DATE: {
                if (day == 0) {
                    eventText = ResManager.getText("SingleQuoteScreen.ResultsAnno_Event");
                } else {
                    eventText = ResManager.getText("SingleQuoteScreen.ResultsAnno_Event2");
                }
                break;
            }
            case EventReminderStruct.DIVIDEND_DATE: {
                eventText = ResManager.getText("SingleQuoteScreen.DividendAnno_Event");
                break;
            }
            case EventReminderStruct.PAYABLE_DATE: {
                eventText = ResManager.getText("SingleQuoteScreen.Payable_Event");
                break;
            }
            default:
                break;
            }

            if (day != null) {
                if (day >= 2) {
                    dayText = ResManager.getText("TranDay_Event");
                    dayText = day + dayText;
                } else if (day == 1) {
                    dayText = ResManager.getText("NextTranDay_Event");
                } else if (day == 0) {
                    dayText = ResManager.getText("SingleQuoteScreen.Today_Event");
                } else if (day < 0) {
                    dayText = ResManager.getText("SingleQuoteScreen.Last_Event");
                }
            }
            if (type == EventReminderStruct.EX_DATE || type == EventReminderStruct.RESULT_DATE
                    || type == EventReminderStruct.DIVIDEND_DATE || type == EventReminderStruct.PAYABLE_DATE) {
                EventType.other.setType(type);
                eventReminderValue.refreshValue(EventType.other, dayText + eventText);
            }
        }
    }

    /**
     * Create industry info panel.
     * 
     * @return
     */
    private JPanel createIndustryInfoPanel() {
        JPanel panel = new JPanel();

        industryRatioBar = new PriceUpDownBar();
        industryPriceUDPanel = new IndustryPriceUpDownPanel(this.screen);

        industryName = new IQLabel();
        industryRightBracket = new IQLabel(HeaderPanel.RIGHT_BRACKET_STR);

        initIndustryNameMouseAction();

        industryName.setHorizontalAlignment(SwingConstants.RIGHT);
        industryRightBracket.setHorizontalAlignment(SwingConstants.CENTER);

        double width = 144d;
        double[][] size = { { 57 / width, 2, TableLayoutConstants.FILL, 1, 4 / width },
                { 0.15, TableLayoutConstants.FILL, 0.15 } };
        TableLayout tableLayout = new TableLayout(size);
        panel.setLayout(tableLayout);
        panel.add(industryName, "0, 1");
        panel.add(industryRatioBar, "2, 1");
        panel.add(industryRightBracket, "4, 1");
        return panel;
    }

    protected void initIndustryNameMouseAction() {
        industryName.addMouseListener(new HandCursorLabelMouseListener(true) {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!isEmpty(e)) {
                    Integer functionViewId = IQClient.SECTOR_ID;
                    Object option = StaticConst.SCREENOPTION_SECTOR_INDUSTRY;
                    if (isTransaction && isShHk || (StaticDataController.isAShareCode(secCode))) {
                        functionViewId = IQClient.SH_ASHARES_SECTORE_ID;
                        if (StaticDataController.isSHShareCode(secCode)) {
                            option = StaticConst.SCREENOPTION_SH_SHARE_SECTOR_INDUSTRY;
                        } else if (StaticDataController.isSZShareCode(secCode)) {
                            option = StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_INDUSTRY;
                        }
                    }
                    Map map = IQController.putCode(functionViewId, secCode);
                    map.put(StaticConst.SCREENPARAM_OPTION, option);
                    IQController.getInstance().userPressedMenuitem(functionViewId, map);
                }
            }
        });
    }

    protected void initEventReminderMouseAction() {
        eventReminderValue.addEventListener(new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                Map map = IQController.putCode(IQClient.SH_ASHARES_SECTORE_ID, secCode);
                if (StaticDataController.isSHShareCode(secCode)) {
                    map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_SH_SHARE_SECTOR_ST);
                } else if (StaticDataController.isSZShareCode(secCode)) {
                    map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_ST);
                }
                IQController.getInstance().userPressedMenuitem(IQClient.SH_ASHARES_SECTORE_ID, map);
            }
        }, EventType.riskAlert);

        eventReminderValue.addEventListener(new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                Map map = IQController.putCode(IQClient.SECTOR_ID, secCode);
                map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_SECTOR_ASHARE);
                IQController.getInstance().userPressedMenuitem(IQClient.SECTOR_ID, map);
            }
        }, EventType.AH);

        eventReminderValue.addEventListener(new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                Map map = IQController.putCode(IQClient.SECTOR_ID, secCode);
                map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_SECTOR_ETF);
                IQController.getInstance().userPressedMenuitem(IQClient.SECTOR_ID, map);
            }
        }, EventType.ETF);

        eventReminderValue.addEventListener(new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                Map map = IQController.putCode(IQClient.SECTOR_ID, secCode);
                map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_SECTOR_DTDC);
                IQController.getInstance().userPressedMenuitem(IQClient.SECTOR_ID, map);
            }
        }, EventType.DTDC);

        eventReminderValue.addEventListener(new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                Integer functionViewId = IQClient.SECTOR_ID;
                Object option = StaticConst.SCREENOPTION_SECTOR_HKSH;
                if (StaticDataController.isSHShareCode(secCode)) {
                    functionViewId = IQClient.SH_ASHARES_SECTORE_ID;
                    option = StaticConst.SCREENOPTION_SH_SHARE_SECTOR_SHHK;
                } else if (StaticDataController.isSZShareCode(secCode)) {
                    functionViewId = IQClient.SH_ASHARES_SECTORE_ID;
                    option = StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_SZHK;
                }
                Map map = IQController.putCode(functionViewId, secCode);
                map.put(StaticConst.SCREENPARAM_OPTION, option);
                IQController.getInstance().userPressedMenuitem(functionViewId, map);
            }
        }, EventType.HK_A_COMMON, EventType.HK_SZ);
        
        eventReminderValue.addEventListener(new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                if (screen instanceof SingleQuoteScreen) {
                    SingleQuoteScreen singleQuoteScreen = (SingleQuoteScreen) screen;
                    singleQuoteScreen.changeToVCMTab();
                } else {
                    int screenId = IQClient.SECTOR_ID;
                    Map map = IQController.putCode(screenId, secCode);
                    map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_SECTOR_VCM);
                    map.put(StaticConst.IS_VCM_AM, IS_VCM_AM);
                    IQController.getInstance().userPressedMenuitem(screenId, map);
                }
            }
        }, EventType.VCM);
        
        eventReminderValue.addEventListener(new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                if (screen instanceof SingleQuoteScreen) {
                    SingleQuoteScreen singleQuoteScreen = (SingleQuoteScreen) screen;
                    singleQuoteScreen.changeToVCMTab();
                } 
            }
        },  EventType.CAS, EventType.POS,EventType.CAS_GRAY,  EventType.POS_GRAY);
        
        
        eventReminderValue.addEventListener(new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                int type = (Integer) evt.getNewValue();
                if (type == EventReminderStruct.EX_DATE) {
                    String key = StaticConst.URL_CI_DIVIDEND;
                    String[] params = { secCode };
                    IQController.openWebLink(key, params);
                } else if (type == EventReminderStruct.PAYABLE_DATE) {
                    String key = StaticConst.URL_CI_DIVIDEND;
                    String[] params = { secCode };
                    IQController.openWebLink(key, params);
                } else if (type == EventReminderStruct.DIVIDEND_DATE) {
                    String key = StaticConst.URL_CI_DIVIDEND;
                    String[] params = { secCode };
                    IQController.openWebLink(key, params);
                } else if (type == EventReminderStruct.RESULT_DATE) {
                    String key = StaticConst.URL_CI_EVENT_REMINDER;
                    String[] params = { secCode };
                    IQController.openWebLink(key, params);
                }
            }
        }, EventType.other);
    }

    public void addActionForLinkButton(MouseAdapter newMouseListener) {
        if (linksBtnMouseListener != null) {
            transBtn.removeMouseListener(linksBtnMouseListener);
            brokerBtn.removeMouseListener(linksBtnMouseListener);
            compBtn.removeMouseListener(linksBtnMouseListener);
            chartBtn.removeMouseListener(linksBtnMouseListener);
            warBtn.removeMouseListener(linksBtnMouseListener);
            CBBCBtn.removeMouseListener(linksBtnMouseListener);
            newsBtn.removeMouseListener(linksBtnMouseListener);
            quoteBtn.removeMouseListener(linksBtnMouseListener);
        }
        this.linksBtnMouseListener = newMouseListener;
        transBtn.addMouseListener(newMouseListener);
        brokerBtn.addMouseListener(newMouseListener);
        compBtn.addMouseListener(newMouseListener);
        chartBtn.addMouseListener(newMouseListener);
        warBtn.addMouseListener(newMouseListener);
        CBBCBtn.addMouseListener(newMouseListener);
        newsBtn.addMouseListener(newMouseListener);
        quoteBtn.addMouseListener(newMouseListener);
    }

    /**
     * Create linked button panel.
     * 
     * @return
     */
    private JPanel createLinksPanel() {
        JPanel panel = new JPanel();

        if (ResManager.getLanguage() == 2) {
            brokerBtn = new ImagePanel(ResManager.getIcon(StaticConst.ICON_LINK_BROKER_TC));
        } else if (ResManager.getLanguage() == 1) {
            brokerBtn = new ImagePanel(ResManager.getIcon(StaticConst.ICON_LINK_BROKER_SC));
        } else {
            brokerBtn = new ImagePanel(ResManager.getIcon(StaticConst.ICON_LINK_BROKER_EN));
        }
        int baseWidth = 24;
        int baseHeight = 22;
        linksBtnMouseListener = new LinkBtnMouseListener();
        addActionForLinkButton(linksBtnMouseListener);

        transBtn.setBaseSize(baseWidth, baseHeight);
        brokerBtn.setBaseSize(baseWidth, baseHeight); 
        compBtn.setBaseSize(baseWidth, baseHeight);
        chartBtn.setBaseSize(baseWidth, baseHeight);
        warBtn.setBaseSize(baseWidth, baseHeight);
        CBBCBtn.setBaseSize(baseWidth, baseHeight);
        newsBtn.setBaseSize(baseWidth, baseHeight);
        quoteBtn.setBaseSize(baseWidth, baseHeight);

        //double[] colSize = new double[12];
        double[] colSize = new double[8];
        for (int i = 0; i < colSize.length; i++) {
            if (i % 2 == 0) {
                colSize[i] = 1.0 / (colSize.length / 2);
            } else {
                colSize[i] = 1;
            }
        }
        double size[][] = { colSize, { 2, TableLayoutConstants.FILL, 2 } };
        TableLayout tl = new TableLayout(size);
        panel.setLayout(tl);
        return panel;
    }

    public void setFocus() {
        // textField.requestFocusInWindow();

        boolean result = textField.requestFocusInWindow();

        IQClient.printFocus("requestFocusInWindow in textField.requestFocusInWindow() in headPanel. result= " + result);

        boolean isFocusInstockInput = textField.isFocusOwner();

        IQClient.printFocus("isFocusInstockInput= " + isFocusInstockInput);

        Window w = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();

        IQClient.printFocus("ActiveWindow= " + w);
    }

    @Override
    public void clearData() {
        secChiEngNameLabel.clearData();
        evtReminderStruct.clearData();
        industryPriceUDPanel.clearData();

        warCBBCEventReminderValue.setText("");
        warCBBCEventReminderValue.setImage(null);

        oldEvtReminderStruct = null;
        ashareToolTipTmp = "";
        limitedProfInvestorFlag = null;
        eventReminderValue.clearData();
        warCBBCEventReminderValue.setToolTipText(null);
        
        POS_Status = "";
        CAS_Status = "";
        
        POS_Indicator = null;
        CAS_Indicator = null;
        isSuspended_Indicator = false;
        
        this.isEligible_CAS = false;
        this.isEligible_POS = false;
        this.isEligible_VCM = false;
        
        eventReminderValue.refreshValue(EventType.POS, null);
        eventReminderValue.refreshValue(EventType.CAS, null);
        eventReminderValue.refreshValue(EventType.POS_GRAY, null);
        eventReminderValue.refreshValue(EventType.CAS_GRAY, null);
        
        eventReminderValue.refreshValue(EventType.VCM, null);
    }

    public void inactive() {
        // secCode = "";
        setCodeSearchVisible(false);
    }

    private void isTrigger_VCM(boolean trigger) {
        if (trigger ) {
        	if(this.isEligible_VCM) {
        		eventReminderValue.refreshValue(EventType.VCM, this.vcmIcon);
        	}
        } else {
            eventReminderValue.refreshValue(EventType.VCM, null);
        }
    }

    protected void isTrigger_POS_Status(String status) {
    	this.POS_Status = status;
    	updateStatus_POS_CAS();
    }
    
    public static void updateStatus_POS_CAS(boolean isSuspended_Indicator,boolean isPOS_Indicator, boolean isCAS_Indicator, 
    		String POS_Status, String CAS_Status, IQAdvanceEventLabel eventReminderValue,
    		Object posIcon, Object posGrayIcon, Object casIcon, Object casGrayIcon,
    		boolean isEligible_POS, boolean isEligible_CAS) {
    	
    	// Clean all CAS and POS status
        eventReminderValue.refreshValue(EventType.POS, null);
        eventReminderValue.refreshValue(EventType.CAS, null);
        eventReminderValue.refreshValue(EventType.POS_GRAY, null);
        eventReminderValue.refreshValue(EventType.CAS_GRAY, null);
        
//        if(isSuspended_Indicator) {
//        	return;
//        }
        
        
        if("1".equals(POS_Status) &&  "".equals(CAS_Status)) {
        	if(isEligible_POS) {
        		eventReminderValue.refreshValue(EventType.POS, posIcon);
        	}
        } else if("0".equals(POS_Status) &&  "".equals(CAS_Status)) {
        	if(isEligible_POS) {
        		// eventReminderValue.refreshValue(EventType.POS_GRAY, posGrayIcon);
        		eventReminderValue.refreshValue(EventType.POS_GRAY, null);
        	}
        } else if("0".equals(POS_Status) &&  "1".equals(CAS_Status)) {
        	if(isEligible_CAS) {
        		eventReminderValue.refreshValue(EventType.CAS, casIcon);
        	}
        } else if("0".equals(POS_Status) &&  "0".equals(CAS_Status)) {
        	if(isEligible_CAS) {
        		// eventReminderValue.refreshValue(EventType.CAS_GRAY, casGrayIcon);
        		eventReminderValue.refreshValue(EventType.CAS_GRAY, null);
        	}
        } else if("".equals(POS_Status) &&  "".equals(CAS_Status)) {
            if(isPOS_Indicator) {
            	if(isEligible_POS) {
            		eventReminderValue.refreshValue(EventType.POS_GRAY, posGrayIcon);
            	}
            }
        } else if("".equals(POS_Status) &&  "1".equals(CAS_Status)) {
        	if(isEligible_CAS) {
        		eventReminderValue.refreshValue(EventType.CAS, casIcon);
        	}
        } else if("".equals(POS_Status) &&  "0".equals(CAS_Status)) {
        	if(isEligible_CAS) {
        		// eventReminderValue.refreshValue(EventType.CAS_GRAY, casGrayIcon);
        		eventReminderValue.refreshValue(EventType.CAS_GRAY, null);
        	}
        }  else if("1".equals(POS_Status) &&  "1".equals(CAS_Status)) {
        	if(isEligible_CAS) { 
        		eventReminderValue.refreshValue(EventType.CAS, casIcon); // no such a case.
        	}
        }  else if("1".equals(POS_Status) &&  "0".equals(CAS_Status)) {
        	if(isEligible_CAS) {
        		// eventReminderValue.refreshValue(EventType.CAS_GRAY, casGrayIcon);
        		eventReminderValue.refreshValue(EventType.CAS_GRAY, null);
        	}
        } else {
        	// nothing to do.
        }
    }
    
    protected void updateStatus_POS_CAS() { 
    	boolean isPOS_Indicator = "1".equals(POS_Indicator);
    	boolean isCAS_Indicator = "1".equals(CAS_Indicator);
    	
        this.isEligible_CAS = false;
        this.isEligible_POS = false;
        this.isEligible_VCM = false;
        
        
    	StockInfo stockInfo = StaticDataController.getStockInfoMap().get(secCode);
    	if(stockInfo != null) {
    		this.isEligible_POS = stockInfo.isPOS();
    		this.isEligible_CAS = stockInfo.isCAS();
    		this.isEligible_VCM = stockInfo.isVCM();
    	}
    	
    	HeaderPanel.updateStatus_POS_CAS(isSuspended_Indicator, isPOS_Indicator, isCAS_Indicator, 
        		POS_Status, CAS_Status, eventReminderValue,
        		 posIcon,  posGrayIcon,  casIcon,  casGrayIcon,
        		 isEligible_POS, isEligible_CAS);
    	
    } 
    
    protected void updateStatus_POS_CAS_bak() {
    	
    }
    
    protected void isTrigger_POS_Indicator(String indicator) {
    	this.POS_Indicator = indicator;
    	updateStatus_POS_CAS();
    }
    
    protected void isTrigger_CAS(String status) {
    	this.CAS_Status = status;
    	updateStatus_POS_CAS();
    }
    
    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.clear();
        fieldToComponentMap.put(ResManager.getFieldID("code"), secChiEngNameLabel);
        fieldToComponentMap.put(ResManager.getFieldID("nameEng"), secChiEngNameLabel);
        fieldToComponentMap.put(ResManager.getFieldID("nameSChi"), secChiEngNameLabel);
        fieldToComponentMap.put(ResManager.getFieldID("nameTChi"), secChiEngNameLabel);
        fieldToComponentMap.put(ResManager.getFieldID("EventReminder"), eventReminderValue);
        fieldToComponentMap.put(ResManager.getFieldID("StkSuspendReminder"), eventReminderValue);
        fieldToComponentMap.put(ResManager.getFieldID("prefixGBName"), eventReminderValue);

        fieldToComponentMap.put(ResManager.getFieldID("lastTradingDate"), warCBBCEventReminderValue);
        fieldToComponentMap.put(ResManager.getFieldID("availableTradingDay"), warCBBCEventReminderValue);

        fieldToComponentMap.put(ResManager.getFieldID("stockConnect"), shhkMarkLabel);
        fieldToComponentMap.put(ResManager.getFieldID("S_HK_SZ_StockConnect"), shhkMarkLabel);
        
        fieldToComponentMap.put(ResManager.getFieldID("D_VcmTrigger"), VCM_POS_CAS_TriggerRefreshObj);
        
        fieldToComponentMap.put(ResManager.getFieldID("D_POSStatus"), VCM_POS_CAS_TriggerRefreshObj);
        fieldToComponentMap.put(ResManager.getFieldID("D_CASStatus"), VCM_POS_CAS_TriggerRefreshObj);
        fieldToComponentMap.put(ResManager.getFieldID("D_POSIndicator"), VCM_POS_CAS_TriggerRefreshObj);
        
        fieldToComponentMap.put(ResManager.getFieldID("S_SZ_ProfInvestor"), limitedProfInvestorLabel);
        
        fieldVector.addAll(fieldToComponentMap.keySet());
        

    }

    public void setColor() {
        Color titleBarBGColor = ResManager.getColor("TitleBarBGColor");
        Color titleTextColor = ResManager.getColor("TitleTextColor");
        Color textColor = ResManager.getColor("TextColor");
        Color upBgColor = ResManager.getColor(StaticConst.COLOR_UP_RATIO);
        Color unchangeBgColor = ResManager.getColor(StaticConst.COLOR_UNCHANGE);
        Color downBgColor = ResManager.getColor(StaticConst.COLOR_DOWN_RATIO);
        Color evtAlertHyperLinkColor = ResManager.getColor("EventAlertHyperlinkColor");

        this.setBackground(titleBarBGColor);
        secChiEngNameLabel.setForeground(titleTextColor);
        industryName.setForeground(titleTextColor);
        industryRatioBar.setBackground(titleBarBGColor);
        industryRatioBar.setColors(upBgColor, unchangeBgColor, downBgColor, textColor);
        industryRatioBar.setBorder(BorderFactory.createMatteBorder(1, 1, 1, 1, unchangeBgColor));
        industryRightBracket.setForeground(titleTextColor);

        ETFLinkLabel.setForeground(titleTextColor);
        war_cbbc_type.setForeground(titleTextColor);
        eventReminderValue.setForeground(evtAlertHyperLinkColor);
        warCBBCEventReminderValue.setForeground(evtAlertHyperLinkColor);
        if (cdSearchJPanel != null)
            cdSearchJPanel.setColor();

        this.setIcon();
        eventReminderValue.setPopupBgColor(titleBarBGColor);
        eventReminderValue.setColor();
    }

    private void initAShareEventReminderText() {
        ashareStkEventReminder.clear();
        ashareStkEventReminderToolTip.clear();
        ashareStkEventReminder.put("N", "AShare_EventRemainder_N");
        ashareStkEventReminder.put("XR", "AShare_EventRemainder_XR");
        ashareStkEventReminder.put("XD", "AShare_EventRemainder_XD");
        ashareStkEventReminder.put("DR", "AShare_EventRemainder_DR");
        ashareStkEventReminder.put("PT", "AShare_EventRemainder_PT");
        ashareStkEventReminder.put("S*ST", "AShare_EventRemainder_S_ST");
        ashareStkEventReminder.put("SST", "AShare_EventRemainder_SST");
        ashareStkEventReminder.put("*ST", "AShare_EventRemainder__ST");
        ashareStkEventReminder.put("ST", "AShare_EventRemainder_ST");
        ashareStkEventReminder.put("S", "AShare_EventRemainder_S");
        ashareStkEventReminder.put("NST", "AShare_EventRemainder_NST");
        ashareStkEventReminder.put(delist_str, "AShare_EventRemainder_Delist");

        ashareStkEventReminderToolTip.put("N", "AShare_EventRemainder_Tooltip_N");
        ashareStkEventReminderToolTip.put("XR", "AShare_EventRemainder_Tooltip_XR");
        ashareStkEventReminderToolTip.put("XD", "AShare_EventRemainder_Tooltip_XD");
        ashareStkEventReminderToolTip.put("DR", "AShare_EventRemainder_Tooltip_DR");
        ashareStkEventReminderToolTip.put("PT", "AShare_EventRemainder_Tooltip_PT");
        ashareStkEventReminderToolTip.put("S*ST", "AShare_EventRemainder_Tooltip_S_ST");
        ashareStkEventReminderToolTip.put("SST", "AShare_EventRemainder_Tooltip_SST");
        ashareStkEventReminderToolTip.put("*ST", "AShare_EventRemainder_Tooltip__ST");
        ashareStkEventReminderToolTip.put("ST", "AShare_EventRemainder_Tooltip_ST");
        ashareStkEventReminderToolTip.put("S", "AShare_EventRemainder_Tooltip_S");
        ashareStkEventReminderToolTip.put("NST", "AShare_EventRemainder_Tooltip_NST");
        ashareStkEventReminderToolTip.put(delist_str, "AShare_EventRemainder_Tooltip_Delist");

        ashareStkEventReminderST.clear();
        ashareStkEventReminderST.add("S*ST");
        ashareStkEventReminderST.add("SST");
        ashareStkEventReminderST.add("*ST");
        ashareStkEventReminderST.add("ST");

    }

    private void setIcon() {
        transBtn.setIcon(ResManager.getIcon(StaticConst.ICON_LINK_TRANSACTION));
        // brokerBtn.setIcon(ResManager.getIcon(StaticConst.ICON_LINK_BROKER));
        if (ResManager.getLanguage() == 2) {
            brokerBtn.setIcon(ResManager.getIcon(StaticConst.ICON_LINK_BROKER_TC));
            stockSuspendIcon = ResManager.getIcon(StaticConst.ICON_STOCK_SUSPEND_TC);
            vcmIcon = ResManager.getIcon(StaticConst.ICON_VCM_TC);
            
            this.casIcon = ResManager.getIcon(StaticConst.ICON_CAS_TC);
            this.casGrayIcon = ResManager.getIcon(StaticConst.ICON_CAS_GRAY_TC);
            
            this.posIcon = this.casIcon;
            this.posGrayIcon = this.casGrayIcon;
        } else if (ResManager.getLanguage() == 1) {
            brokerBtn.setIcon(ResManager.getIcon(StaticConst.ICON_LINK_BROKER_SC));
            stockSuspendIcon = ResManager.getIcon(StaticConst.ICON_STOCK_SUSPEND_SC);
            
            vcmIcon = ResManager.getIcon(StaticConst.ICON_VCM_SC);
            
            this.casIcon = ResManager.getIcon(StaticConst.ICON_CAS_SC);
            this.casGrayIcon = ResManager.getIcon(StaticConst.ICON_CAS_GRAY_SC);
            
            this.posIcon = this.casIcon;
            this.posGrayIcon = this.casGrayIcon;
            
        } else {
            brokerBtn.setIcon(ResManager.getIcon(StaticConst.ICON_LINK_BROKER_EN));
            stockSuspendIcon = ResManager.getIcon(StaticConst.ICON_STOCK_SUSPEND_EN);
            vcmIcon = ResManager.getIcon(StaticConst.ICON_VCM_EN);
            
            this.casIcon = ResManager.getIcon(StaticConst.ICON_CAS_EN);
            this.casGrayIcon = ResManager.getIcon(StaticConst.ICON_CAS_GRAY_EN);
            
            this.posIcon = ResManager.getIcon(StaticConst.ICON_POS_EN);
            
            // this.posIcon = this.casIcon;
            
            this.posGrayIcon =  ResManager.getIcon(StaticConst.ICON_POS_GRAY_EN);
            
            
            
        }

        compBtn.setIcon(ResManager.getIcon(StaticConst.ICON_LINK_COMPANY));
        chartBtn.setIcon(ResManager.getIcon(StaticConst.ICON_LINK_CHART));
//        warBtn.setIcon(ResManager.getIcon(StaticConst.ICON_LINK_WARRANT));
//        CBBCBtn.setIcon(ResManager.getIcon(StaticConst.ICON_LINK_CBBC));
        newsBtn.setIcon(ResManager.getIcon(StaticConst.ICON_LINK_NEWS));
        quoteBtn.setIcon(ResManager.getIcon(StaticConst.ICON_LINK_QUOTE));

    }

    public void setFont() {
        Font pinYinSrhFont = ResManager.getFont("PinYinSrhFont");
        Font secCodeFont = ResManager.getFont("SecCdFont");
        Font chiNameFont = ResManager.getFont("SecChineseNameFont4SQ");
        Font enNamefont = ResManager.getFont("SecEnglishNameFont");
        Font englishNameBigFont = ResManager.getFont("SecEnglishNameBigFont");
        Font industryRatioNameFont = ResManager.getFont("IndustryRatioNameFont");
        Font industryRatioBarFont = ResManager.getFont("IndustryRatioBarFont");

        // if (!(this.screen instanceof SingleQuoteScreen)) {
        // chiNameFont = ResManager.getFont("SecChineseNameFont4MQnCQ");
        // }
        // if (this.screen instanceof UpdateScreen) {
        // chiNameFont = ResManager.getFont("SecChineseNameFont4SQ");
        // }

        textCombobox.setBaseFont(pinYinSrhFont);

        secChiEngNameLabel.setSecCodeBaseFont(secCodeFont);
        secChiEngNameLabel.setChiNameBaseFont(chiNameFont);
        secChiEngNameLabel.setCodeHeaderTypeFont(ResManager.getFont("SecChineseNameFont4MQnCQ"));
        secChiEngNameLabel.setEngNameBaseFont(enNamefont);
        secChiEngNameLabel.setEngNameBigBaseFont(englishNameBigFont);

        industryName.setBaseFont(industryRatioNameFont);
        industryRatioBar.setBaseFont(industryRatioBarFont);
        Font industryRatioBracketFont = ResManager.getFont("IndustryRatioBracketFont");
        industryRightBracket.setBaseFont(industryRatioBracketFont);

        ETFLinkLabel.setBaseFont(industryRatioNameFont);
        war_cbbc_type.setBaseFont(industryRatioNameFont);
        eventReminderValue.setBaseFont(industryRatioNameFont);
        warCBBCEventReminderValue.setBaseFont(industryRatioNameFont);
        try {
            if (cdSearchJPanel != null)
                cdSearchJPanel.getCurrSelectedTab().more.setFont(ResManager
                        .getFont("BrokerListScreen.TableHeaderNameFont"));
        } catch (Exception e) {
        }
    }

    public void setText() {
        industryName.setText(HeaderPanel.LEFT_BRACKET_STR + Util.getIndustryNameBySecCode(secCode));
        industryName.setToolTipText(Util.getIndustryNameBySecCode(secCode));
        industryRightBracket.setText(HeaderPanel.RIGHT_BRACKET_STR);
        ETFLinkLabel.setText(ResManager.getText("SingleQuoteScreen.ETFDetail"));
        war_cbbc_type.setText(this.getWarCBBCTypeStr(secCode));
        transBtn.setToolTipText(ResManager.getText("SingleQuoteScreen.ToolTip_TransactionSummary"));
        brokerBtn.setToolTipText(ResManager.getText("SingleQuoteScreen.ToolTip_BrokerTransaction"));
        compBtn.setToolTipText(ResManager.getText("SingleQuoteScreen.ToolTip_CompanyInfo"));
        chartBtn.setToolTipText(ResManager.getText("SingleQuoteScreen.ToolTip_Chart"));
        
        warBtn.setToolTipText(ResManager.getText("SingleQuoteScreen.ToolTip_WarMonitoringList"));
        CBBCBtn.setToolTipText(ResManager.getText("SingleQuoteScreen.ToolTip_CBBCMonitoringList"));
        
        newsBtn.setToolTipText(ResManager.getText("SingleQuoteScreen.ToolTip_News"));
        quoteBtn.setToolTipText(ResManager.getText("SingleQuoteScreen.ToolTip_Quote"));
        try {
            if (cdSearchJPanel != null)
                cdSearchJPanel.setText();
        } catch (Exception e) {
        }
        // added by stephen
        this.setIcon();

    }

    public class EventReminderStruct implements FieldStruct {
        public static final int UNKNOW = -1;
        public static final int NORMAL = 0;
        public static final int EX_DATE = 1;
        public static final int PAYABLE_DATE = 2;
        public static final int DIVIDEND_DATE = 3;
        public static final int RESULT_DATE = 4;
        public static final int SUSPEND_DATA = 5;
        public static final int RESUME_DATA = 6;

        private Integer tranDay;
        private int type;
        private String message;

        public EventReminderStruct() {
            this.tranDay = null;
            this.type = -1;
            this.message = "";
        }

        public String toString() {
            String str = "";
            str = "type = " + type + ", tranDay = " + tranDay + ", message = " + message;
            return str;
        }

        public void clearData() {
            this.tranDay = null;
            this.type = -1;
            this.message = "";
        }

        public Integer getTranDay() {
            return tranDay;
        }

        public void setTranDay(Integer tranDay) {
            this.tranDay = tranDay;
        }

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public EventReminderStruct copy() {
            // private Integer tranDay;
            // private int type;
            // private String message;
            EventReminderStruct newEventReminderStruct = new EventReminderStruct();
            newEventReminderStruct.setTranDay(this.tranDay);
            newEventReminderStruct.setType(this.type);
            newEventReminderStruct.setMessage(this.message);

            return newEventReminderStruct;
        }
    }

    public class LinkBtnMouseListener extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent e) {
            Object obj = e.getSource();
            if (obj == transBtn) {
                boolean isAShare = StaticDataController.isAShareCode(secCode);
                Integer viewId = TRANSACTION_ID;
                if (isAShare || isShHk) {
                    viewId = SH_ASHARES_TRANS_ID;
                }
                IQController.getInstance().userPressedMenuitem(viewId, IQController.putCode(viewId, secCode));
            } else if (obj == brokerBtn) {
                // IQController.getInstance().userPressedMenuitem(BROKER_TRANSACTION_ID,
                // IQController.putCode(BROKER_TRANSACTION_ID, secCode),
                // true);
                Map map = IQController.putCode(BROKER_TRANSACTION_ID, secCode);
                map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_BROKER_STOCK_TRANS);
                IQController.getInstance().userPressedMenuitem(BROKER_TRANSACTION_ID, map);
            } else if (obj == compBtn) {
                if (StaticDataController.isAShareCode(secCode)) {
                    IQController.getInstance().userPressedMenuitem(
                                                                   IQClient.SH_ASHARES_COMP_INFO_ID,
                                                                   IQController
                                                                           .putCode(IQClient.SH_ASHARES_COMP_INFO_ID,
                                                                                    secCode));
                } else {
                    IQController.getInstance().userPressedMenuitem(COMPANY_INFO_ID,
                                                                   IQController.putCode(COMPANY_INFO_ID, secCode));
                }

            } else if (obj == chartBtn) {
                IQController.getInstance().userPressedMenuitem(CHART_ID, IQController.putCode(CHART_ID, secCode));
            } else if (obj == warBtn) {
                Map map = IQController.putCode(WAR_CBBC_MONITORING_ID, secCode);
                map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_WARCBBC_WARMONITORING);
                IQController.getInstance().userPressedMenuitem(WAR_CBBC_MONITORING_ID, map);
            } else if (obj == CBBCBtn) {
                Map map = IQController.putCode(WAR_CBBC_MONITORING_ID, secCode);
                map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_WARCBBC_CBBCMONITORING);
                IQController.getInstance().userPressedMenuitem(WAR_CBBC_MONITORING_ID, map);
            } else if (obj == newsBtn) {
                IQController.getInstance().userPressedMenuitem(NEWS_ID, IQController.putCode(NEWS_ID, secCode));
            } else if (obj == quoteBtn) {
                if (isTransaction && isShHk) {
                    IQController.getInstance().userPressedMenuitem(SH_ASHARES_QUOTE_ID,
                                                                   IQController.putCode(SH_ASHARES_QUOTE_ID, secCode));
                } else {
                    IQController.getInstance().userPressedMenuitem(SINGLE_QUOTE_ID,
                                                                   IQController.putCode(SINGLE_QUOTE_ID, secCode));
                }
            }
        }

        @Override
        public void mouseEntered(MouseEvent e) {
            Object obj = e.getSource();
            ImagePanel btn = null;
            if (obj instanceof ImagePanel) {
                btn = (ImagePanel) obj;
                btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        }
    }

    public class IndustryPriceUpDownPanel extends IQPanel {
        public void regFieldsToScreen(boolean bSubmit) {
            this.screen.regFields(screen.getIndustryCode(), this.getFieldIDs(), this, bSubmit);
        }

        public void unRegFieldsToScreen(boolean bSubmit) {
            this.screen.unRegFields(screen.getIndustryCode(), this.getFieldIDs(), this, bSubmit);
        }

        IndustryPriceUpDownPanel(Screen screen) {
            this.screen = screen;
            this.mappingFieldToComponent();
        }

        @Override
        public void clearData() {
            industryRatioBar.clearData();
        }

        @Override
        public void mappingFieldToComponent() {
            if (fieldToComponentMap == null) {
                fieldToComponentMap = new HashMap<String, Refreshable>();
            }
            fieldToComponentMap.clear();
            fieldToComponentMap.put(ResManager.getFieldID("PriceUpDown"), industryRatioBar);
            this.fieldVector.addAll(fieldToComponentMap.keySet());
        }
    }

    public IndustryPriceUpDownPanel getIndustryPriceUDPanel() {
        return industryPriceUDPanel;
    }

    public JTextField getTextField() {
        return textField;
    }

    public void setTextField(IQTextField textField) {
        this.textField = textField;
    }

    private static RootPaneContainer getTopContainer(Component comp) {
        Container parent = comp.getParent();
        while (!(parent instanceof Window || parent instanceof Applet) && (parent != null)) {
            parent = parent.getParent();
        }
        return (RootPaneContainer) parent;
    }

    public void setCodeSearchVisible(boolean setVisible) {
        cdSearchJPanel.setVisible(setVisible);
    }

    public static boolean isNum(String value) {
        boolean result = false;
        if (value != null) {
            result = value.matches("[0-9]+");
        }
        return result;
    }

    public void setTransactionScreen(Screen screen) {
        this.transactionScreen = screen;
        cdSearchJPanel.setScreen(transactionScreen);
    }

    /** Add History */
    protected IQComboBox textCombobox;
    public static HisStack leftTopHisStack;
    public static HisStack leftBottomHisStack;
    public static HisStack rightTopHisStack;
    public static HisStack rightBottomStack;
    protected HisStack hisStack;
    HeaderComboboxModel headerModel;
    protected Action downAction;
    protected Action pageDownAction;
    protected Action pageUpAction;
    private Action noneAction;
    protected IQViewPort viewPort;

    private int LEFT_TOP_POSITION = 0;
    private int RIGHT_TOP_POSITION = 1;
    private int LEFT_BOTTOM_POSITION = 2;
    private int RIGHT_BOTTOM_POSITION = 3;

    private void initInputAble() {
        viewPort = screen.getViewPort1();
        if (viewPort == null || viewPort.getPosition() == LEFT_TOP_POSITION) {
            if (leftTopHisStack == null) {
                leftTopHisStack = new HisStack();
                if (MedHeaderPanel.topLeftHisStack.getSize() > 0) {
                    leftTopHisStack.setHisVector(MedHeaderPanel.topLeftHisStack.getVector());
                }
            }
            hisStack = leftTopHisStack;
        } else if (viewPort.getPosition() == RIGHT_TOP_POSITION) {
            if (rightTopHisStack == null) {
                rightTopHisStack = new HisStack();
                if (MedHeaderPanel.topRightHisStack.getSize() > 0) {
                    rightTopHisStack.setHisVector(MedHeaderPanel.topRightHisStack.getVector());
                }
            }
            hisStack = rightTopHisStack;
        } else if (viewPort.getPosition() == LEFT_BOTTOM_POSITION) {
            if (leftBottomHisStack == null) {
                leftBottomHisStack = new HisStack();
                if (MedHeaderPanel.bottomLeftHisStack.getSize() > 0) {
                    leftBottomHisStack.setHisVector(MedHeaderPanel.bottomLeftHisStack.getVector());
                }
            }
            hisStack = leftBottomHisStack;
        } else if (viewPort.getPosition() == RIGHT_BOTTOM_POSITION) {
            if (rightBottomStack == null) {
                rightBottomStack = new HisStack();
                if (MedHeaderPanel.bottomRightHisStack.getSize() > 0) {
                    rightBottomStack.setHisVector(MedHeaderPanel.bottomRightHisStack.getVector());
                }
            }
            hisStack = rightBottomStack;
        }
        textCombobox = new IQComboBox();
        headerModel = new HeaderComboboxModel(hisStack.getVector());
        textCombobox.setMaximumRowCount(HisStack.limitSize);
        textCombobox.setModel(headerModel);
        textCombobox.setEditable(true);
        textField = (JTextField) textCombobox.getEditor().getEditorComponent();

        InputMap inputMap = textCombobox.getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD2, 0), "null");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD8, 0), "null");

        KeyStroke ks = KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0);
        downAction = textCombobox.getActionMap()
                .get(textCombobox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).get(ks));

        KeyStroke pdown = KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_DOWN, 0);
        pageDownAction = textCombobox.getActionMap()
                .get(textCombobox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).get(pdown));

        KeyStroke pup = KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_UP, 0);
        pageUpAction = textCombobox.getActionMap()
                .get(textCombobox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).get(pup));
        noneAction = new NoneAction();

    }

    public void addHistory(String code) {
        hisStack.addHis(code);
        textCombobox.setSelectedItem("");
        ((HeaderComboboxModel) headerModel).fireIntervalAdded(headerModel, 0, hisStack.getSize() - 1);
        ((HeaderComboboxModel) headerModel).fireContentsChanged(headerModel, 0, hisStack.getSize() - 1);
    }

    /** End */

    public class SpaceAction extends AbstractAction {
        public void actionPerformed(ActionEvent e) {
            JTextField text = (JTextField) e.getSource();
            if (!"".equals(text.getText().trim())) {
                cdSearchJPanel.getCurrSelectedTab().setPageDown();
            }
        }
    }

    class UpAction extends AbstractAction {
        public void actionPerformed(ActionEvent e) {
            // JComboBox comboBox = (JComboBox) e.getSource();
            // ComboBoxEditor editor = comboBox.getEditor();
            // JTextField text = (JTextField) editor.getEditorComponent();
            // if ("".equals(text.getText().trim()) || hisStack.contains(text.getText().trim())) {
            // if (comboBox.isEnabled() && comboBox.isShowing()) {
            // int index = comboBox.getSelectedIndex();
            // System.out.println("index : " + index);
            // if (index > 0) {
            // // comboBox.setSelectedIndex(index - 1);
            // // System.out.println("indexComboBox getSelectedIndex " + indexComboBox.getSelectedIndex());
            // text.setText((String) hisStack.getVector().get(index - 1));
            // // comboBox.showPopup();
            // }
            // // else {
            // // comboBox.hidePopup();
            // // }
            // }
        }
    }

    public void setSecCode(String currHCode) {
        this.secCode = currHCode;
        // changeSecCode(this.secCode);
        updateStatus_POS_CAS();
        refreshEventWhenAShareOrDTDCorETF(currHCode);
    }
}

class DownAction extends AbstractAction {
    public void actionPerformed(ActionEvent e) {
        // JComboBox comboBox = (JComboBox) e.getSource();
        // ComboBoxEditor editor = comboBox.getEditor();
        // JTextField text = (JTextField) editor.getEditorComponent();
        // if ("".equals(text.getText().trim()) || hisStack.contains(text.getText().trim())) {
        // if (comboBox.isEnabled() && comboBox.isShowing()) {
        // int index = comboBox.getSelectedIndex();
        // if (index < comboBox.getModel().getSize() - 1) {
        // // comboBox.setSelectedIndex(index + 1);
        // // System.out.println("indexComboBox getSelectedIndex " + indexComboBox.getSelectedIndex());
        // text.setText((String) hisStack.getVector().get(index + 1));
        // }
        // }
        // // comboBox.showPopup();
        // }
        // }
    }
}
