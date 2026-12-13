package com.etnet.ui.miq.medsinglequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.applet.Applet;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Point;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.HashMap;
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
import javax.swing.border.BevelBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.Document;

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
import com.etnet.ui.comm.HandCursorLabelMouseListener;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.RefreshableObj;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQAdvanceEventLabel;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQImageLabel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.componets.MIQHeadPanelComboBoxRender;
import com.etnet.ui.componets.PriceUpDownBar;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.componets.IQAdvanceEventLabel.EventType;
import com.etnet.ui.inputable.action.NoneAction;
import com.etnet.ui.inputable.bean.MedHisStack;
import com.etnet.ui.inputable.component.HeaderComboboxModel;
import com.etnet.ui.miq.MedSecurityChiEngNameLabel;
import com.etnet.ui.miq.dualquote.DQHorizontalQuoteScreen;
import com.etnet.ui.miq.medmultiquote.MedQuarterQuoteScreen;
import com.etnet.ui.monitorlist.CodeSearchJPanel;
import com.etnet.ui.singlequote.HeaderPanel;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.GeneralUtilities;
import com.etnet.ui.util.KeyIgnorDocument;

public class MedHeaderPanel extends IQPanel {
    protected JTextField textField;
    protected MedSecurityChiEngNameLabel secChiEngNameLabel;

    protected JPanel infoPanel;
    protected JPanel industryInfoPanel;
    private IndustryPriceUpDownPanel industryPriceUDPanel;
    private IQLabel industryName;
    private PriceUpDownBar industryRatioBar;
    private IQLabel industryRightBracket;

    protected IQLabel ETFLinkLabel;
    protected IQLabel war_cbbc_type;
    protected IQAdvanceEventLabel eventReminderValue;
    protected IQImageLabel warCBBCEventReminderValue;
    // protected IQImageLabel eventReminderValue;

    protected EventReminderStruct evtReminderStruct = new EventReminderStruct();
    protected EventReminderStruct oldEvtReminderStruct;
    protected Color evtAlertHyperLinkColor;

    private JPanel tabHeader;
    private boolean isTransaction = false;
    private int screenType = CodeSearchJPanel.SCREEN_TYPE_MED_NORMAL;

    private String secCode;
    private static final String LEFT_BRACKET_STR = "[ ";
    private static final String RIGHT_BRACKET_STR = " ]";

    /** add for code search */
    private static JLayeredPane layeredPane;
    private static RootPaneContainer topContainer;
    private Screen transactionScreen;
    public CodeSearchJPanel cdSearchJPanel;
    private int medQuotePostion = 0;

    private int availableTradingDay = 0;
    private String lastTradingDate = "";
    protected RefreshableObj VCM_POS_CAS_TriggerRefreshObj;
    protected boolean IS_VCM_AM;
    private TableLayout tableLayout; 

    String POS_Status = null;
    String CAS_Status = null;
    String POS_Indicator = null;
    String CAS_Indicator = null;
    boolean isSuspended_Indicator = false;
	
    private Object vcmIcon;
    private Object casIcon;
    private Object casGrayIcon;

    private Object posIcon;
    private Object posGrayIcon;

    protected boolean isEligible_CAS = false; 
    protected boolean isEligible_POS = false;
    protected boolean isEligible_VCM = false;
    
    public void setMedQuotePostion(int medQuotePostion) {
        this.medQuotePostion = medQuotePostion;
    }

    public void regFieldsToScreen(boolean bSubmit) {
        this.getIndustryPriceUDPanel().regFieldsToScreen(bSubmit);
        super.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        this.getIndustryPriceUDPanel().unRegFieldsToScreen(bSubmit);
        super.unRegFieldsToScreen(bSubmit);
    }

    public MedHeaderPanel(Screen screen) {
        this(screen, false, CodeSearchJPanel.SCREEN_TYPE_MED_NORMAL);
    }

    public MedHeaderPanel(Screen screen, boolean isTransaction, int screenType) {
        this.screen = screen;
        this.isTransaction = isTransaction;
        this.screenType = screenType;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
        initEventReminderMouseAction();
    }

    public MedHeaderPanel() {
    }

    

    
    protected void updateStatus_POS_CAS(String code) {
    	boolean isPOS_Indicator = "1".equals(POS_Indicator);
    	boolean isCAS_Indicator = "1".equals(CAS_Indicator);
    	
        this.isEligible_CAS = false;
        this.isEligible_POS = false;
        this.isEligible_VCM = false;
        
        
    	StockInfo stockInfo = StaticDataController.getStockInfoMap().get(code);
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
    
    protected void isTrigger_POS_Indicator(String indicator) {
    	this.POS_Indicator = indicator;
    	updateStatus_POS_CAS(this.secCode);
    }
    
    protected void isTrigger_CAS(String status) {
    	this.CAS_Status = status;
    	updateStatus_POS_CAS(this.secCode);
    }
    protected void isTrigger_POS_Status(String status) {
    	this.POS_Status = status;
    	updateStatus_POS_CAS(this.secCode);
    }

    public void changeSecCode(String code) {
        secCode = code;

        this.isEligible_CAS = false;
        this.isEligible_POS = false;
        this.isEligible_VCM = false;
        
        
    	StockInfo stockInfo = StaticDataController.getStockInfoMap().get(secCode);
    	if(stockInfo != null) {
    		this.isEligible_POS = stockInfo.isPOS();
    		this.isEligible_CAS = stockInfo.isCAS();
    		this.isEligible_VCM = stockInfo.isVCM();
    	}
    	
        // reset normal for stock
        eventReminderValue.clearData();
        this.isTriggerVCM(false);
        
//		this.isTrigger_POS_Status("");
//      this.isTrigger_CAS("");
        
        eventReminderValue.refreshValue(EventType.VCM, null);
        eventReminderValue.refreshValue(EventType.CAS, null);
        eventReminderValue.refreshValue(EventType.POS, null);

        eventReminderValue.refreshValue(EventType.CAS_GRAY, null);
        eventReminderValue.refreshValue(EventType.POS_GRAY, null);

        // eventReminderValue.setImage(null);
        oldEvtReminderStruct = null;
        warCBBCEventReminderValue.setText("");
        warCBBCEventReminderValue.setImage(null);
        warCBBCEventReminderValue.setToolTipText(null);
        availableTradingDay = 0;
        lastTradingDate = "";
        int secType = Util.getSecType(code);
        secType = (secType == DataLoadScreen.SEC_TYPE_NONE) ? DataLoadScreen.SEC_TYPE_STOCK : secType;
        refreshEventWhenAShare_DTDC_ETF_CAS_POS(code);
        infoPanel.removeAll();
        industryInfoPanel.setVisible(false);
        switch (secType) {
        case DataLoadScreen.SEC_TYPE_STOCK: {
            if (!isTransaction) {
                tableLayout.setColumn(5, 116 / 580d);
                tableLayout.setColumn(7, 259 / 580d);
            }
            double[][] infoPanelLayoutSize = { { TableLayout.FILL }, { TableLayout.FILL } };
            infoPanel.setLayout(new TableLayout(infoPanelLayoutSize));
            //            if (Util.isETF(code)) {
            //                //infoPanel.add(ETFLinkLabel, "0, 0");
            //                infoPanel.add(eventReminderValue, "0, 0");
            //            } else {
            infoPanel.add(eventReminderValue, "0, 0");

            String industryCode = Util.getCodeIndustry(secCode);
            if ((industryCode != null) && (!industryCode.trim().equals(""))) {
                industryName.setText(MedHeaderPanel.LEFT_BRACKET_STR + Util.getIndustryNameBySecCode(secCode));
                industryName.setToolTipText(Util.getIndustryNameBySecCode(secCode));
                industryInfoPanel.setVisible(true);
            }
            //            }
            break;
        }
        case DataLoadScreen.SEC_TYPE_WARR: {
            double infoPanelWidth = 158d;
            if (this.screen instanceof MedSingleQuoteScreen) {
                tableLayout.setColumn(5, 158 / 580d);
                tableLayout.setColumn(7, 217 / 580d);
                double[][] infoPanelLayoutSize = { { 48d / infoPanelWidth, TableLayout.FILL }, { TableLayout.FILL } };
                infoPanel.setLayout(new TableLayout(infoPanelLayoutSize));
                infoPanel.add(war_cbbc_type, "0, 0");
                infoPanel.add(warCBBCEventReminderValue, "1,0");
            } else {
                double[][] infoPanelLayoutSize = { { TableLayout.FILL }, { TableLayout.FILL } };
                infoPanel.setLayout(new TableLayout(infoPanelLayoutSize));
                infoPanel.add(war_cbbc_type, "0, 0");
            }
            war_cbbc_type.setText(this.getWarCBBCTypeStr(secCode));
            break;
        }
        case DataLoadScreen.SEC_TYPE_CBBC: {
            double infoPanelWidth = 158d;
            if (this.screen instanceof MedSingleQuoteScreen) {
                tableLayout.setColumn(5, 156 / 580d);
                tableLayout.setColumn(7, 219 / 580d);
                double[][] infoPanelLayoutSize = { { 48d / infoPanelWidth, TableLayout.FILL }, { TableLayout.FILL } };
                infoPanel.setLayout(new TableLayout(infoPanelLayoutSize));
                infoPanel.add(war_cbbc_type, "0, 0");
                infoPanel.add(warCBBCEventReminderValue, "1,0");
            } else {
                double[][] infoPanelLayoutSize = { { TableLayout.FILL }, { TableLayout.FILL } };
                infoPanel.setLayout(new TableLayout(infoPanelLayoutSize));
                infoPanel.add(war_cbbc_type, "0, 0");
            }

            war_cbbc_type.setText(this.getWarCBBCTypeStr(secCode));
            break;
        }
        default: {
            break;
        }
        }
        
        infoPanel.revalidate();
        infoPanel.repaint();
        
        
    }

    public void refreshEventWhenAShare_DTDC_ETF_CAS_POS(String code) {
        String aShareCode = StaticDataController.getAShareCode(code);
        if (aShareCode != null) {
            this.eventReminderValue.refreshValue(EventType.AH, ResManager.getText("SingleQuoteScreen.AshareEvent"));
        }
        String dtdcCode = StaticDataController.getDTDCCode(code);
        if (dtdcCode != null) {
            this.eventReminderValue.refreshValue(EventType.DTDC, ResManager.getText("SingleQuoteScreen.DTDCEvent"));
        }

        if (Util.isETF(code)) {
            this.eventReminderValue.refreshValue(EventType.ETF, ResManager.getText("SingleQuoteScreen.ETFEvent"));
        }
        
        updateStatus_POS_CAS(code);
    }

    private String getWarCBBCTypeStr(String code) {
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

    protected void createGUI() {
        if (screen instanceof DQHorizontalQuoteScreen) {
            this.medQuotePostion = ((DQHorizontalQuoteScreen) screen).getPostion();
        }
        initInputAble();
        /* CodeSearchJPanel */
        cdSearchJPanel = isTransaction ? new CodeSearchJPanel(screenType, transactionScreen, true)
                : new CodeSearchJPanel(screenType, screen, true);
        cdSearchJPanel.getCurrSelectedTab().setColor();

        textField.setBorder(BorderFactory.createBevelBorder(BevelBorder.LOWERED));
        textField.setDocument(new KeyIgnorDocument(ResManager.getIgnorKeys(IQClient.SINGLE_QUOTE_ID)));
        KeyStroke ks_space = KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0);
        textField.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_space, "space");
        textField.getActionMap().put("space", new SpaceAction());

        textField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String text = textField.getText().trim();
                textField.setText("");
                if (Util.validateCode(text)) {
                    String newCode = Util.codeTrim(text);
                    if (!newCode.equalsIgnoreCase(secCode)) {
                        secCode = newCode;
                        secChiEngNameLabel.refresh(ResManager.getFieldID("code"), secCode);
                        screen.changeSecCode(newCode);
                    }
                } else {
                    if (!"".equals(text))
                        cdSearchJPanel.getCurrSelectedTab().changeDefaultCode();
                }
            }
        });
        if (!(screen instanceof MedQuarterQuoteScreen)) {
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
                        if (isNum(textField.getText()))
                            return;
                        int x = (int) p.getX() - getWidth();
                        int y = (int) p.getY() + textField.getHeight() + 5;
                        // int y = MedHeaderPanel.this.getHeight() + textField.getHeight() + 15;
                        // cdSearchJPanel.setBounds(x, y, (int) (getWidth() / 1.7),
                        // (int) (IQClient.HEIGHT / 3.0D * ((TableLayout) getLayout()).ratio));
                        // System.out.println("((TableLayout) getLayout()) : " + ((TableLayout) getLayout()).isMIQ() +
                        // ", ratio : " + ((TableLayout) getLayout()).ratio);
                        if (screenType == CodeSearchJPanel.SCREEN_TYPE_MED_NORMAL) {
                            cdSearchJPanel.setBounds(x, y, (int) (getWidth() / 1.7),
                                                     (int) (IQClient.HEIGHT / 3.0D * ((TableLayout) getLayout())
                                                             .getMiqRatio()));

                        } else {
                            cdSearchJPanel.setBounds(x, y, (int) (getWidth() / 1.7),
                                                     (int) (IQClient.HEIGHT / 4.5D * ((TableLayout) getLayout())
                                                             .getMiqRatio()));
                        }
                        // cdSearchJPanel.setBounds(x, y, (int) (getWidth() / 1.7),
                        // (int) (IQClient.HEIGHT / 4.5D * ((TableLayout) getLayout()).ratio));
                        cdSearchJPanel.getCurrSelectedTab().highlightRow = 0;
                        cdSearchJPanel.getCurrSelectedTab().setTableInfocus(false);
                        // cdSearchJPanel.codeSearchListTablePanel.setHighlightString(textField.getText().toUpperCase());

                        // layeredPane.add(((SingleQuoteScreen)screen).getCdSrchJPanel(), JLayeredPane.POPUP_LAYER, 0);
                        layeredPane.add(cdSearchJPanel, JLayeredPane.POPUP_LAYER, 0);
                        // int x = IQClient.PARENT_FRAME.getWidth() - getWidth() + textField.getX() - 20 ;
                        // int y = getHeight() + textField.getHeight() + 10;
                        // int x = (int)p.getX() - getWidth() + textField.getX();

                    }

                    textField.requestFocusInWindow();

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
                        textCombobox.setPopupVisible(false);
                        // cdSearchJPanel.codeSearchListTablePanel.query(textField.getText().toUpperCase(), null, "");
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
                    // cdSearchJPanel.codeSearchListTablePanel.setHighlightString(textField.getText().toUpperCase());
                    // cdSearchJPanel.codeSearchListTablePanel.query(textField.getText().toUpperCase(), null, "");
                    cdSearchJPanel.query(textField.getText().toUpperCase(), screen.getCode());
                    // cdSearchJPanel.setVisible(true);
                }
            }

            public void removeUpdate(DocumentEvent e) {
                if (!"".equals(textField.getText()) && textField.getText() != null) {
                    if (isNum(textField.getText()))
                        return;
                    // cdSearchJPanel.codeSearchListTablePanel.setHighlightString(textField.getText().toUpperCase());
                    // cdSearchJPanel.codeSearchListTablePanel.query(textField.getText().toUpperCase(), null, "");
                    cdSearchJPanel.query(textField.getText().toUpperCase(), screen.getCode());
                    // cdSearchJPanel.setVisible(true);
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
                    String newCode = Util.codeTrim(code);
                    if (!newCode.equalsIgnoreCase(secCode)) {
                        secCode = newCode;
                        secChiEngNameLabel.refresh(ResManager.getFieldID("code"), secCode);
                        screen.changeSecCode(newCode);
                    } else {
                        SwingUtilities.invokeLater(new Runnable() {
                            public void run() {
                                textField.setText("");
                            }
                        });
                    }
                }
            }
        });
        secChiEngNameLabel = new MedSecurityChiEngNameLabel();
        industryInfoPanel = createIndustryInfoPanel();
        industryInfoPanel.setOpaque(false);

        war_cbbc_type = new IQLabel();
        ETFLinkLabel = new IQLabel();
        ETFLinkLabel.addMouseListener(new HandCursorLabelMouseListener(true) {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!isEmpty(e)) {
                    String key = StaticConst.URL_ETF;
                    String[] params = { secCode };
                    IQController.openWebLink(key, params);
                }
            }
        });

        // eventReminderValue = new IQImageLabel() {
        eventReminderValue = new IQAdvanceEventLabel() {
            @Override
            public void refresh(String fieldID, Object value) {
                // two types of Field ID will be received, i.e. E_StkSuspendReminder=286 and E_EventRemindar=223
                // System.err.println("EventReminder SS data, FieldID = " + fieldID + ", value = " + value);
                // EventReminder SS data, FieldID = 286, value =
                // com.etnet.storage.struct.fieldstruct.FieldInfoList@3c0965
                // SQ, Multi-Quote display Suspended text next to the security name in replacement of event reminder
                // area
                // Question: if have suspend, does other event reminder event, like dividend announcement also
                // broadcast?
                // Answer: Yes. so need front-end system to handle the priority
                // and if stock suspend message is hosting, other event reminder message will not display out

                if (value == null) {
                    return;
                }

                if (ResManager.getFieldID("StkSuspendReminder").equalsIgnoreCase(fieldID)) { // 286 FID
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
                        eventReminderValue.refreshValue(EventType.suspended, ResManager
                                .getText("SingleQuoteScreen.Stk_Suspend_Event"));
                        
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
                            isTriggerVCM(true);
                        } else {
                            isTriggerVCM(false);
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
                warCBBCEventReminderValue.setToolTipText(null);
                if (value == null) {
                    return;
                }
                if (ResManager.getFieldID("availableTradingDay").equalsIgnoreCase(fieldID)) {
                    availableTradingDay = ((Long) value).intValue();
                }
                if (ResManager.getFieldID("lastTradingDate").equalsIgnoreCase(fieldID)) {
                    lastTradingDate = (String) value;
                }
                if (availableTradingDay < 5 && !"".equals(lastTradingDate)) {
                    boolean isExpired = GeneralUtilities.isWarrCBBCEventReminderExpired(lastTradingDate);
                    if (!isExpired) {
                        String eventMessage = GeneralUtilities.getWarrCBBCEventReminderMessage(availableTradingDay);
                        warCBBCEventReminderValue.setText(eventMessage);
                        warCBBCEventReminderValue.setToolTipText(eventMessage);
                    }
                }
            }
        };

        ETFLinkLabel.setVerticalAlignment(SwingConstants.CENTER);
        war_cbbc_type.setVerticalAlignment(SwingConstants.CENTER);
        eventReminderValue.setVerticalAlignment(SwingConstants.CENTER);
        warCBBCEventReminderValue.setVerticalAlignment(SwingConstants.CENTER);

        ETFLinkLabel.setVerticalTextPosition(SwingConstants.CENTER);
        war_cbbc_type.setVerticalTextPosition(SwingConstants.CENTER);
        eventReminderValue.setVerticalTextPosition(SwingConstants.CENTER);
        warCBBCEventReminderValue.setVerticalTextPosition(SwingConstants.CENTER);

        infoPanel = new JPanel(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        infoPanel.setOpaque(false);
        textField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    textField.setText("");
                }
            }
        });

        // only for test
        // secChiEngNameLabel.setOpaque(true);
        // secChiEngNameLabel.setBackground(Color.PINK);
        // eventReminderValue.setOpaque(true);
        // eventReminderValue.setBackground(Color.RED);
        // infoPanel.setOpaque(true);
        // infoPanel.setBackground(Color.GREEN);
        // industryInfoPanel.setOpaque(true);
        // industryInfoPanel.setBackground(Color.GREEN);

        final double BW = 580D;
        final double BH = 20D;

        double[][] size2 = { { 2 / BW, 55 / BW, 5 / BW, TableLayout.FILL, 5 / BW, 91 / BW, 5 / BW, 258 / BW },
                { 2 / BH, TableLayout.FILL, 2 / BH } };
        // double[][] size3 = { { 2 / BW, 55 / BW, 4 / BW, TableLayout.FILL, 1 / BW, 158 / BW, 1 / BW, 212 / BW },
        double[][] size3 = { { 2 / BW, 55 / BW, 4 / BW, TableLayout.FILL, 0 / BW, 116 / BW, 1 / BW, 259 / BW },
                { 2 / BH, TableLayout.FILL, 2 / BH } };

        tableLayout = new TableLayout(size2);

        if (this.screen instanceof MedSingleQuoteScreen) {
            tableLayout = new TableLayout(size3);
        }

        if (isTransaction) {
            tableLayout = new TableLayout(new double[][] {
                    { 2 / BW, 55 / BW, 5 / BW, TableLayout.FILL, 5 / BW, 278 / BW },
                    { 2 / BH, TableLayout.FILL, 2 / BH } });
            this.setLayout(tableLayout);
            this.add(textCombobox, "1, 1");
            this.add(secChiEngNameLabel, "3, 1");
            this.add(infoPanel, "5, 1");
        } else {
            this.setLayout(tableLayout);
            this.add(textCombobox, "1, 1");
            this.add(secChiEngNameLabel, "3, 1");
            this.add(infoPanel, "5, 1");
            // this.add(industryInfoPanel, "6, 1");
        }
    }

    private synchronized void refreshEventReminderData(EventReminderStruct struct) {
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
                eventText = ResManager.getText("SingleQuoteScreen.ResultsAnno_Event");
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
                    dayText = ResManager.getText("SingleQuoteScreen.TranDay_Event");
                    dayText = day + dayText;
                } else if (day == 1) {
                    dayText = ResManager.getText("SingleQuoteScreen.NextTranDay_Event");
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

    protected void initEventReminderMouseAction() {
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
                map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_SECTOR_DTDC);
                IQController.getInstance().userPressedMenuitem(IQClient.SECTOR_ID, map);
            }
        }, EventType.DTDC);

        eventReminderValue.addEventListener(new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                Map map = IQController.putCode(IQClient.SECTOR_ID, secCode);
                map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_SECTOR_ETF);
                IQController.getInstance().userPressedMenuitem(IQClient.SECTOR_ID, map);
            }
        }, EventType.ETF);

        eventReminderValue.addEventListener(new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
            	
                if (screen instanceof MedSingleQuoteScreen) {
                    MedSingleQuoteScreen medSingleQuoteScreen = (MedSingleQuoteScreen) screen;
                    medSingleQuoteScreen.changeToVCMTab();
                    return;
                }

//                
//                int screenId = IQClient.SECTOR_ID;
//                Map map = IQController.putCode(screenId, secCode);
//                map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_SECTOR_VCM);
//                map.put(StaticConst.IS_VCM_AM, IS_VCM_AM);
//
//                IQController.getInstance().userPressedMenuitem(screenId, map);
            }
        }, EventType.VCM);

        
        eventReminderValue.addEventListener(new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
            	
                if (screen instanceof MedSingleQuoteScreen) {
                    MedSingleQuoteScreen medSingleQuoteScreen = (MedSingleQuoteScreen) screen;
                    medSingleQuoteScreen.changeToVCMTab();
                    return;
                }
                
//                int screenId = IQClient.SECTOR_ID;
//                Map map = IQController.putCode(screenId, secCode);
//                map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_SECTOR_VCM);
//                map.put(StaticConst.IS_VCM_AM, IS_VCM_AM);
//
//                IQController.getInstance().userPressedMenuitem(screenId, map);
            }
        }, EventType.CAS, EventType.POS,EventType.CAS_GRAY,  EventType.POS_GRAY);

        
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
        industryRightBracket = new IQLabel(MedHeaderPanel.RIGHT_BRACKET_STR);

        industryName.addMouseListener(new HandCursorLabelMouseListener(true) {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!isEmpty(e)) {
                    Map map = IQController.putCode(IQClient.SECTOR_ID, secCode);
                    map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_SECTOR_INDUSTRY);
                    IQController.getInstance().userPressedMenuitem(IQClient.SECTOR_ID, map);
                }
            }
        });

        industryName.setHorizontalAlignment(SwingConstants.RIGHT);
        industryRightBracket.setHorizontalAlignment(SwingConstants.CENTER);

        double[][] size = { { 0.4, 2, TableLayoutConstants.FILL, 0.08 }, { 0.15, TableLayoutConstants.FILL, 0.15 } };
        TableLayout tableLayout = new TableLayout(size);
        panel.setLayout(tableLayout);
        panel.add(industryName, "0, 1");
        panel.add(industryRatioBar, "2, 1");
        panel.add(industryRightBracket, "3, 1");
        return panel;
    }

    public void setFocus() {
        boolean isFocus = textField.requestFocusInWindow();
        if (!isFocus || !textField.isFocusable()) {
            textField.requestFocus();
        }
    }

    @Override
    public void clearData() {
        secChiEngNameLabel.clearData();
        evtReminderStruct.clearData();
        industryPriceUDPanel.clearData();

        eventReminderValue.clearData();
        warCBBCEventReminderValue.setText("");
        warCBBCEventReminderValue.setImage(null);
        oldEvtReminderStruct = null;
        warCBBCEventReminderValue.setToolTipText(null);
        
        POS_Status = "";
        CAS_Status = "";
        
        POS_Indicator = null;
        CAS_Indicator = null;
        this.isSuspended_Indicator = false;
        
        this.isEligible_CAS = false;
        this.isEligible_POS = false;
        this.isEligible_VCM = false;

        eventReminderValue.refreshValue(EventType.VCM, null);
        eventReminderValue.refreshValue(EventType.POS, null);
        eventReminderValue.refreshValue(EventType.CAS, null);
        eventReminderValue.refreshValue(EventType.POS_GRAY, null);
        eventReminderValue.refreshValue(EventType.CAS_GRAY, null);
        
    }

    public void inactive() {
        setCodeSearchVisible(false);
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
        fieldToComponentMap.put(ResManager.getFieldID("lastTradingDate"), warCBBCEventReminderValue);
        fieldToComponentMap.put(ResManager.getFieldID("availableTradingDay"), warCBBCEventReminderValue);
        
        fieldToComponentMap.put(ResManager.getFieldID("D_VcmTrigger"), VCM_POS_CAS_TriggerRefreshObj);
        fieldToComponentMap.put(ResManager.getFieldID("D_POSStatus"), VCM_POS_CAS_TriggerRefreshObj);
        fieldToComponentMap.put(ResManager.getFieldID("D_CASStatus"), VCM_POS_CAS_TriggerRefreshObj);
        fieldToComponentMap.put(ResManager.getFieldID("D_POSIndicator"), VCM_POS_CAS_TriggerRefreshObj);
        
        
        fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
    	// this.setIcon();
    	eventReminderValue.setColor();
    	
        Color titleBarBGColor = ResManager.getColor("TitleBarBGColor");
        Color titleTextColor = ResManager.getColor("TitleTextColor");
        Color textColor = ResManager.getColor("TextColor");
        Color upBgColor = ResManager.getColor(StaticConst.COLOR_UP_RATIO);
        Color unchangeBgColor = ResManager.getColor(StaticConst.COLOR_UNCHANGE);
        Color downBgColor = ResManager.getColor(StaticConst.COLOR_DOWN_RATIO);
        evtAlertHyperLinkColor = ResManager.getColor("EventAlertHyperlinkColor");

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

    }

    private synchronized void isTriggerVCM(boolean trigger) {
        if (trigger) {
        	if(this.isEligible_VCM) {
            	eventReminderValue.refreshValue(EventType.VCM, ResManager.getText("SingleQuoteScreen.MiqVCMEventText"));
        	}
        } else {
            eventReminderValue.refreshValue(EventType.VCM, null);
        }
    }

    private void setIcon() {

    }

    public void setFont() {
        Font pinYinSrhFont = ResManager.getFont("MedPinYinSrhFont");
        Font secCodeFont = ResManager.getFont("MedSingleQuoteScreen.SecCdFont");
        Font chiNameFont = ResManager.getFont("MedSingleQuoteScreen.SecChineseNameFont");
        Font enNamefont = ResManager.getFont("MedSingleQuoteScreen.SecEnglishNameFont");
        Font englishNameBigFont = ResManager.getFont("MedSingleQuoteScreen.SecEnglishNameBigFont");
        Font industryRatioNameFont = ResManager.getFont("MedSingleQuoteScreen.IndustryRatioNameFont");
        Font industryRatioBarFont = ResManager.getFont("MedSingleQuoteScreen.IndustryRatioBarFont");

        textCombobox.setBaseFont(pinYinSrhFont);

        secChiEngNameLabel.setSecCodeBaseFont(secCodeFont);
        secChiEngNameLabel.setChiNameBaseFont(chiNameFont);
        secChiEngNameLabel.setEngNameBaseFont(enNamefont);
        secChiEngNameLabel.setEngNameBigBaseFont(englishNameBigFont);

        industryName.setBaseFont(industryRatioNameFont);
        industryRatioBar.setBaseFont(industryRatioBarFont);
        industryRightBracket.setBaseFont(industryRatioNameFont);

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
        this.setIcon();
    }

    public void setText() {
        //vcmIcon = ResManager.getText("SingleQuoteScreen.MiqCASEventText");
        
        this.casIcon = ResManager.getText("SingleQuoteScreen.MiqCASEventText");
        this.posIcon = ResManager.getText("SingleQuoteScreen.MiqPOSEventText");
        
        this.casGrayIcon = this.casIcon;
        this.posGrayIcon = this.posIcon;
        
        industryName.setText(MedHeaderPanel.LEFT_BRACKET_STR + Util.getIndustryNameBySecCode(secCode));
        industryName.setToolTipText(Util.getIndustryNameBySecCode(secCode));
        industryRightBracket.setText(MedHeaderPanel.RIGHT_BRACKET_STR);
        ETFLinkLabel.setText(ResManager.getText("SingleQuoteScreen.ETFDetail"));
        war_cbbc_type.setText(this.getWarCBBCTypeStr(secCode));
        
        // setIcon();
        try {
            if (cdSearchJPanel != null)
                cdSearchJPanel.setText();
        } catch (Exception e) {
        }
        // this.setIcon();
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
        cdSearchJPanel.getCurrSelectedTab().setScreen(transactionScreen);
    }

    class EventReminderStruct implements FieldStruct {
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

    class SpaceAction extends AbstractAction {
        public void actionPerformed(ActionEvent e) {
            JTextField text = (JTextField) e.getSource();
            if (!"".equals(text.getText().trim())) {
                cdSearchJPanel.getCurrSelectedTab().setPageDown();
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

    public JPanel getTabHeader() {
        return tabHeader;
    }

    public void setTabHeader(JPanel tabHeader) {
        this.tabHeader = tabHeader;
        this.add(tabHeader, "6, 0, 7, 2");

        // only for test
        // tabHeader.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
    }

    public void setButton(JComponent btn) {
        this.add(btn, "5, 1, 5, 2");

        // only for test
        // tabHeader.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
    }

    /** Add History */
    protected IQComboBox textCombobox;
    protected MedHisStack hisStack;
    public static MedHisStack topLeftHisStack = new MedHisStack();
    public static MedHisStack topRightHisStack = new MedHisStack();
    public static MedHisStack bottomLeftHisStack = new MedHisStack();
    public static MedHisStack bottomRightHisStack = new MedHisStack();
    HeaderComboboxModel headerModel;
    protected Action downAction;
    private Action noneAction;
    protected Action pageDownAction;
    protected Action pageUpAction;

    private void initInputAble() {
        if (medQuotePostion == 0) {
            if (HeaderPanel.leftTopHisStack != null && HeaderPanel.leftTopHisStack.getSize() > 0) {
                topLeftHisStack.setHisVector(HeaderPanel.leftTopHisStack.getVector());
            }
            hisStack = topLeftHisStack;
        } else if (medQuotePostion == 1) {
            if (HeaderPanel.rightTopHisStack != null && HeaderPanel.rightTopHisStack.getSize() > 0) {
                topRightHisStack.setHisVector(HeaderPanel.rightTopHisStack.getVector());
            }
            hisStack = topRightHisStack;
        } else if (medQuotePostion == 2) {
            if (HeaderPanel.leftBottomHisStack != null && HeaderPanel.leftBottomHisStack.getSize() > 0) {
                bottomLeftHisStack.setHisVector(HeaderPanel.leftBottomHisStack.getVector());
            }
            hisStack = bottomLeftHisStack;
        } else if (medQuotePostion == 3) {
            if (HeaderPanel.rightBottomStack != null && HeaderPanel.rightBottomStack.getSize() > 0) {
                bottomRightHisStack.setHisVector(HeaderPanel.rightBottomStack.getVector());
            }
            hisStack = bottomRightHisStack;
        }
        textCombobox = new IQComboBox();
        textCombobox.setRenderer(new MIQHeadPanelComboBoxRender());
        textCombobox.setMaximumRowCount(MedHisStack.limitSize);
        headerModel = new HeaderComboboxModel(hisStack.getVector());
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
}
