package com.etnet.ui.miq.medwarrcbbc.monitorlist;

import info.clearthought.layout.TableLayout;

import java.applet.Applet;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import javax.swing.AbstractAction;
import javax.swing.ComboBoxEditor;
import javax.swing.ComboBoxModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.InputMap;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.RootPaneContainer;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.Document;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.sortedstruct.SortFieldInfo;
import com.etnet.storage.struct.sortedstruct.SortOrder;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.ImagePanel;
import com.etnet.ui.componets.WarCBBCTurnoverBar;
import com.etnet.ui.monitorlist.bean.DataAccess;
import com.etnet.ui.monitorlist.bean.WarrantListInfo;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.KeyIgnorDocument;

public class HeaderPanel extends JPanel {
    private IQComboBox inputComboBox;

    public IQComboBox getInputComboBox() {
        return inputComboBox;
    }

    private ComboBoxEditor comboBoxEditor;
    public JTextField textField;

    // added by chris
    private IQLabel bidAskLabel;
    private WarCBBCTurnoverBar warCBBCTurnoverBar;
    // private IQButton turnButton;
    // private IQButton memoButton;
    private ImageIcon turnover_enIc = ResManager.getIcon(StaticConst.ICON_LINK_MED_TURNOVER_EN);
    private ImageIcon turnover_chIc = ResManager.getIcon(StaticConst.ICON_LINK_MED_TURNOVER_CH);
    private ImageIcon memo_enIc = ResManager.getIcon(StaticConst.ICON_LINK_MED_MEMO_EN);
    private ImageIcon memo_chIc = ResManager.getIcon(StaticConst.ICON_LINK_MED_MEMO_CH);

    // private ImagePanel turnoverBtn = new ImagePanel(ResManager.getIcon(StaticConst.ICON_LINK_MED_TURNOVER));
    // private ImagePanel memoBtn = new ImagePanel(ResManager.getIcon(StaticConst.ICON_LINK_MED_MEMO));
    private ImagePanel turnoverBtn = new ImagePanel();
    private ImagePanel memoBtn = new ImagePanel();
    private IQLabel sortLabel;
    private IQComboBox[] sortedComboBoxs = new IQComboBox[3];
    private Vector<String> enNameVector = new Vector<String>();
    private Vector<String> scNameVector = new Vector<String>();
    private Vector<String> tcNameVector = new Vector<String>();

    private static final String UNDERLY_CODE_HSI = "HSI";
    private static final String UNDERLY_CODE_CEI = "CEI";
    private Map<String, String> specUnderlyCodeMap = new HashMap<String, String>();
    private String underlyingCode;
    private MedMonitorListScreen screen;

    private SortOrder sortOrder;
    private List<String> fieldIdList = new ArrayList<String>();

    public static final String ISSUER_SHORT_NAME = "IssuerName";
    public static final String SEC_NAME = "SecName";
    private Map<String, Map<Integer, String>> mutiLangFieldIdMap = new HashMap<String, Map<Integer, String>>();

    private SortFieldInfo typeSortFieldInfo_war;
    private SortFieldInfo typeSortFieldInfo_cbbc;
    private Map<String, SortFieldInfo> allSortFieldInfoMap = new LinkedHashMap<String, SortFieldInfo>();
    private Vector<String> defSortFieldLst = new Vector<String>();
    private ComboBoxListener comBoxListener = new ComboBoxListener();
    private boolean isUserAction = true;

    private ContentPanel contentPanel;
    private TablePanel tablePanel;
    private String secCode;
    private String cbbcWarCode;
    private DataAccess dataAccess;

    private static int WARRANT = 2;
    static JLayeredPane layeredPane;
    private static RootPaneContainer topContainer;

    // public CodeSearchJPanel cdSearchJPanel;

    List<WarrantListInfo> wlInfoList;

    public HeaderPanel(ContentPanel contentPanel) {
        this.contentPanel = contentPanel;
        this.dataInit();
        this.createGUI();
        this.clearData();
        // setCdSearchJPanel(cdSearchJPanel);
        // this.setColor();
        // this.setFont();
        // this.setText();
    }

    public void dataInit() {
        this.configMutiLangSortName();
        this.configFieldId();
        this.mapingUnderlyCodeList();
    }

    // public void setCdSearchJPanel(CodeSearchJPanel cdSearchJPanel) {
    // new ToolKitMouseEvent(cdSearchJPanel);
    // }

    private void createGUI() {

        /* CodeSearchJPanel */
        // cdSearchJPanel = new CodeSearchJPanel(contentPanel.getScreen());
        // cdSearchJPanel.codeSearchListTablePanel.setListType(WARRANT);
        sortLabel = new IQLabel();
        sortLabel.setHorizontalAlignment(IQLabel.RIGHT);
        bidAskLabel = new IQLabel();
        bidAskLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        warCBBCTurnoverBar = new WarCBBCTurnoverBar();

        turnoverBtn.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                IQController.getInstance().userPressedMenuitem(IQClient.MED_WAR_CBBC_ID,
                                                               IQController.putOption(IQClient.MED_WAR_CBBC_ID, null));
            }

            public void mouseEntered(MouseEvent e) {
                Object obj = e.getSource();
                ImagePanel btn = null;
                if (obj instanceof ImagePanel) {
                    btn = (ImagePanel) obj;
                    btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                }
            }

        });
        memoBtn.addMouseListener(new MouseAdapter() {

            public void mousePressed(MouseEvent e) {
                IQController.getInstance().userPressedMenuitem(
                                                               IQClient.MED_WARRANT_MEMO_ID,
                                                               IQController.putOption(IQClient.MED_WARRANT_MEMO_ID,
                                                                                      null));
            }

            public void mouseEntered(MouseEvent e) {
                Object obj = e.getSource();
                ImagePanel btn = null;
                if (obj instanceof ImagePanel) {
                    btn = (ImagePanel) obj;
                    btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                }
            }

        });

        int baseWidth = 55;
        int baseHeight = 18;

        turnoverBtn.setBaseSize(baseWidth, baseHeight);
        memoBtn.setBaseSize(baseWidth, baseHeight);

        Set<String> keySet = specUnderlyCodeMap.keySet();
        String[] codeList = new String[keySet.size()];
        keySet.toArray(codeList);
        Arrays.sort(codeList);

        Vector<String> underlyCodeVector = new Vector<String>(Arrays.asList(codeList));
        Map<String, WarrantListInfo> allFutureMap = new HashMap<String, WarrantListInfo>();
        // wlInfoList = new ArrayList<WarrantListInfo>();
        // for (int i = 0; i < underlyCodeVector.size(); i++) {
        // String str = (String) underlyCodeVector.get(i);
        // WarrantListInfo info = new WarrantListInfo();
        // info.setCode(str);
        // info.setEngName(str);
        // info.setChiSCName(FuturesQuotationDataAccess.getIndexNameByCode(info.getCode(), 1));
        // info.setChiName(FuturesQuotationDataAccess.getIndexNameByCode(info.getCode(), 2));
        // wlInfoList.add(info);
        // }
        //
        // cdSearchJPanel.codeSearchListTablePanel.setWarrantList(wlInfoList);

        if (underlyCodeVector.remove(UNDERLY_CODE_CEI)) {
            underlyCodeVector.add(0, UNDERLY_CODE_CEI);
        }
        if (underlyCodeVector.remove(UNDERLY_CODE_HSI)) {
            underlyCodeVector.add(0, UNDERLY_CODE_HSI);
        }

        inputComboBox = new IQComboBox(underlyCodeVector);
        inputComboBox.setSelectedItem(null);
        inputComboBox.setEditable(true);
        inputComboBox.setEmptyEditor();
        List<Integer> list = new ArrayList<Integer>();
        list.add(0);
        list.add(1);
        inputComboBox.addEnterKey(list);
        inputComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                // new Throwable().printStackTrace();
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    // System.err.println("itemStateChanged = " + e.getStateChange() + ", text = " +
                    // e.getItem().toString());
                    changeSelectedSecCode(e);
                }
            }
        });

        KeyStroke ks = KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0);
        inputComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks, "down");
        inputComboBox.getActionMap().put("down", new DownAction());
        KeyStroke ks_space = KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0);
        inputComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_space, "space");
        inputComboBox.getActionMap().put("space", new SpaceAction());

        comboBoxEditor = inputComboBox.getEditor();
        comboBoxEditor.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                changeSecCode();
            }
        });

        textField = (JTextField) comboBoxEditor.getEditorComponent();
        textField.setDocument(new KeyIgnorDocument(ResManager.getIgnorKeys(IQClient.WAR_CBBC_MONITORING_ID)));
        InputMap inputMap = textField.getInputMap(WHEN_FOCUSED);
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "null");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "null");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "null");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "null");

        sortOrder = contentPanel.getSortOrder();
        for (int i = 0; i < sortedComboBoxs.length; i++) {
            sortedComboBoxs[i] = new IQComboBox();
            sortedComboBoxs[i].addItemListener(comBoxListener);
        }

        for (int p = 0; p < defSortFieldLst.size(); p++) {
            String fieldID = defSortFieldLst.get(p);
            sortOrder.setOrder(p, allSortFieldInfoMap.get(fieldID));

            // add on 2010-8-28
            if (fieldID.equalsIgnoreCase(ResManager.getFieldID("secType"))) {
                sortOrder.setOrder(p, (contentPanel.isWarrant() ? typeSortFieldInfo_war : typeSortFieldInfo_cbbc));
            }
        }

        textField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                topContainer = getTopContainer(screen);
                if (topContainer == null) {
                    return;
                }
                layeredPane = topContainer.getLayeredPane();

                // if (layeredPane != null) {
                // // if input is stock, no code search
                // if (isNum(textField.getText()))
                // return;
                // Point p = ResManager.getRBPoint(topContainer, screen);
                // int x = (int) p.getX() - ((MonitorListScreen) screen).getWidth(); // .getTabPanel().getWidth();
                // int y = ((MonitorListScreen) screen).getTabPanel().getHeight() + textField.getHeight() + 15;
                //
                // cdSearchJPanel
                // .setBounds(x, y, (int) (IQClient.PARENT_FRAME.getWidth() / 2.8),
                // (int) (IQClient.HEIGHT / 3.0D * ((TableLayout) tablePanel.getLayout()).ratio));
                // cdSearchJPanel.codeSearchListTablePanel.highlightRow = 0;
                // cdSearchJPanel.codeSearchListTablePanel.setTableInfocus(false);
                // // cdSearchJPanel.codeSearchListTablePanel.setHighlightString(textField.getText().toUpperCase());
                // layeredPane.add(cdSearchJPanel, JLayeredPane.POPUP_LAYER, 0);
                //
                // }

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
                    if ("".equals(textField.getText().trim())) {
                        setCodeSearchVisible(false);
                        return;
                    }
                    // cdSearchJPanel.codeSearchListTablePanel.setTableInfocus(true);
                    // cdSearchJPanel.codeSearchListTablePanel.getCodeSearchTable().requestFocusInWindow();
                    break;
                case KeyEvent.VK_UP:
                    // cdSearchJPanel.codeSearchListTablePanel.setCurrPage(1);
                    break;
                default:
                    // cdSearchJPanel.codeSearchListTablePanel.query(textField.getText().toUpperCase(), null, "");
                    setCodeSearchVisible(true);
                    break;
                }
                if ("".equals(textField.getText()))
                    setCodeSearchVisible(false);
            }
        });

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
                    // cdSearchJPanel.setVisible(true);
                }
            }

            public void removeUpdate(DocumentEvent e) {
                if (!"".equals(textField.getText()) && textField.getText() != null) {
                    if (isNum(textField.getText()))
                        return;
                    // cdSearchJPanel.codeSearchListTablePanel.setHighlightString(textField.getText().toUpperCase());
                    // cdSearchJPanel.codeSearchListTablePanel.query(textField.getText().toUpperCase(), null, "");
                    // cdSearchJPanel.setVisible(true);
                }
            }
        });

        textField.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) {
                // cdSearchJPanel.codeSearchListTablePanel.setTableInfocus(false);
            }

            public void focusLost(FocusEvent e) {
                // if (!cdSearchJPanel.codeSearchListTablePanel.getTableInfocus()) {
                // setCodeSearchVisible(false);
                // }
            }
        });
    }

    private void mapingUnderlyCodeList() {
        specUnderlyCodeMap.clear();
        List<String> underlyCodeList = Util.getSpecialUnderlyList();
        if ((underlyCodeList != null) && (underlyCodeList.size() > 0)) {
            int pos = -1;
            String key = null;
            for (String str : underlyCodeList) {
                if ((str != null) && (str.trim().length() > 0)) {

                    pos = str.indexOf('.');
                    if (pos >= 0) {
                        key = str.substring(pos + 1);
                    } else {
                        key = str;
                    }
                    specUnderlyCodeMap.put(key, str);
                }
            }
        }
    }

    public void updateData(Object data) {
        warCBBCTurnoverBar.refresh(null, data);
    }

    private void configMutiLangSortName() {
        Vector<String> tempVector = new Vector<String>();
        tempVector.add("MonitorListScreen.Code");
        tempVector.add("MonitorListScreen.Name");

        tempVector.add("MonitorListScreen.Nominal");
        tempVector.add("MonitorListScreen.Chg");
        tempVector.add("MonitorListScreen.PercentChg");
        tempVector.add("MonitorListScreen.Turnover");
        tempVector.add("MonitorListScreen.NoOfTran");

        tempVector.add("MonitorListScreen.Bid");
        tempVector.add("MonitorListScreen.Ask");
        tempVector.add("MonitorListScreen.StrikePrice");
        if (contentPanel.isWarrant()) {
            tempVector.add("MonitorListScreen.PercentIV");
            tempVector.add("MonitorListScreen.PercentMoneyness");
        } else {
            tempVector.add("MonitorListScreen.CallPrice");
            tempVector.add("MonitorListScreen.PerChgToCallPrice");
        }
        
        tempVector.add("MonitorListScreen.PercentPremium");
        
        if (contentPanel.isWarrant()) {
            tempVector.add("MonitorListScreen.EGRatio");
            tempVector.add("MonitorListScreen.Delta");
            tempVector.add("MonitorListScreen.EntitlementRatio");
        } else {
            tempVector.add("MonitorListScreen.GRatio");
        }
        tempVector.add("MonitorListScreen.AvailableTrDay");
        tempVector.add("MonitorListScreen.PercentOutQty");
        tempVector.add("MonitorListScreen.OutQty");
        tempVector.add("MonitorListScreen.ExpiryDate");
		
        if (contentPanel.isWarrant()) {
			tempVector.add("SingleQuoteScreen.InoutofRange");
			tempVector.add("SingleQuoteScreen.PotentialReturn");
			tempVector.add("SingleQuoteScreen.DistanceToStrike");
									        	
			tempVector.add("SingleQuoteScreen.UpperStrike");
			tempVector.add("SingleQuoteScreen.LowerStrike");
			tempVector.add("SingleQuoteScreen.DistanceToUpperPercent2");
			tempVector.add("SingleQuoteScreen.DistanceToLowerPercent2");
			tempVector.add("SingleQuoteScreen.RangeWidth");
	   }		
        tempVector.add("MonitorListScreen.Issuer");
        tempVector.add("MonitorListScreen.Type");

        for (int i = 0; i < tempVector.size(); i++) {
            enNameVector.add(ResManager.getText(tempVector.get(i), ResManager.ENG));
            scNameVector.add(ResManager.getText(tempVector.get(i), ResManager.SC));
            tcNameVector.add(ResManager.getText(tempVector.get(i), ResManager.TC));
        }
    }

    private void configFieldId() {
        String fieldID = null;
        SortFieldInfo sfi = null;

        fieldIdList.clear();
        allSortFieldInfoMap.clear();

        fieldID = ResManager.getFieldID("code");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);

        fieldID = HeaderPanel.SEC_NAME;
        fieldIdList.add(fieldID);

        fieldID = ResManager.getFieldID("nominal");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);

        fieldID = ResManager.getFieldID("change");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);
        allSortFieldInfoMap.put(fieldID, sfi);

        fieldID = ResManager.getFieldID("perChange");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);
        allSortFieldInfoMap.put(fieldID, sfi);

        fieldID = ResManager.getFieldID("turnover");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);
        allSortFieldInfoMap.put(fieldID, sfi);

        fieldID = ResManager.getFieldID("noOfTransaction");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);
        allSortFieldInfoMap.put(fieldID, sfi);

        fieldID = ResManager.getFieldID("bid");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);

        fieldID = ResManager.getFieldID("ask");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);

        fieldID = ResManager.getFieldID("exercsePrice");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);
        allSortFieldInfoMap.put(fieldID, sfi);

        if (contentPanel.isWarrant()) {
            fieldID = ResManager.getFieldID("perIV");
            fieldIdList.add(fieldID);
            sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
            allSortFieldInfoMap.put(fieldID, sfi);

            fieldID = ResManager.getFieldID("PerMoneyness");
            fieldIdList.add(fieldID);
            sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
            allSortFieldInfoMap.put(fieldID, sfi);

            fieldID = ResManager.getFieldID("perPremium");
            fieldIdList.add(fieldID);
            sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
            allSortFieldInfoMap.put(fieldID, sfi);

            fieldID = ResManager.getFieldID("effectiveGearingRatio");
            fieldIdList.add(fieldID);
            sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);
            allSortFieldInfoMap.put(fieldID, sfi);

            fieldID = ResManager.getFieldID("delta");
            fieldIdList.add(fieldID);
            sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
            allSortFieldInfoMap.put(fieldID, sfi);

            fieldID = ResManager.getFieldID("entitlementRatio");
            fieldIdList.add(fieldID);
            sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
            allSortFieldInfoMap.put(fieldID, sfi);
        } else {
            fieldID = ResManager.getFieldID("callPrice");
            fieldIdList.add(fieldID);
            sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);
            allSortFieldInfoMap.put(fieldID, sfi);

            fieldID = ResManager.getFieldID("PerChgToCallPrice");
            fieldIdList.add(fieldID);
            sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
            allSortFieldInfoMap.put(fieldID, sfi);

            fieldID = ResManager.getFieldID("perPremium");
            fieldIdList.add(fieldID);
            sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
            allSortFieldInfoMap.put(fieldID, sfi);

            fieldID = ResManager.getFieldID("gearingRatio");
            fieldIdList.add(fieldID);
            sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);
            allSortFieldInfoMap.put(fieldID, sfi);
        }

        fieldID = ResManager.getFieldID("availableTradingDay");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);

        fieldID = ResManager.getFieldID("perOutstandingQuantity");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);
        allSortFieldInfoMap.put(fieldID, sfi);

        fieldID = ResManager.getFieldID("outstandingQuantity");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);
        allSortFieldInfoMap.put(fieldID, sfi);

        fieldID = ResManager.getFieldID("expiryDate");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);

        
        if (contentPanel.isWarrant()) {
	        this.configFieldId4One("D_isInTheRange", SortFieldInfo.SORT_DES);
	        this.configFieldId4One("D_PotentialReturn", SortFieldInfo.SORT_DES);
	        this.configFieldId4One("D_StrikeDistanceRate", SortFieldInfo.SORT_DES);
	        
	        this.configFieldId4One("D_UpperStrikePrice", SortFieldInfo.SORT_DES);
	        this.configFieldId4One("D_LowerStrikePrice", SortFieldInfo.SORT_DES);
	        
	        
	        this.configFieldId4One("D_UpperStrikeDistanceRate", SortFieldInfo.SORT_DES);
	        this.configFieldId4One("D_LowerStrikeDistanceRate", SortFieldInfo.SORT_DES);
	        this.configFieldId4One("D_StrikeWidth", SortFieldInfo.SORT_ASC);
        }

        fieldID = HeaderPanel.ISSUER_SHORT_NAME;
        fieldIdList.add(fieldID);

        fieldID = ResManager.getFieldID("secType");
        fieldIdList.add(fieldID);
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);
        typeSortFieldInfo_war = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        typeSortFieldInfo_cbbc = new SortFieldInfo(fieldID, SortFieldInfo.SORT_DES);

        /* Security Name */
        Map<Integer, String> langToFieldIdMap_SecName = new HashMap<Integer, String>();
        // EN
        fieldID = ResManager.getFieldID("nameEng");
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);
        langToFieldIdMap_SecName.put(ResManager.ENG, fieldID);
        // SC
        fieldID = ResManager.getFieldID("nameSChi");
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);
        langToFieldIdMap_SecName.put(ResManager.SC, fieldID);
        // TC
        fieldID = ResManager.getFieldID("nameTChi");
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);
        langToFieldIdMap_SecName.put(ResManager.TC, fieldID);
        mutiLangFieldIdMap.put(HeaderPanel.SEC_NAME, langToFieldIdMap_SecName);

        /* Issuer Name */
        Map<Integer, String> langToFieldIdMap_IssuerName = new HashMap<Integer, String>();
        // EN
        fieldID = ResManager.getFieldID("IssuerShortEnName");
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);
        langToFieldIdMap_IssuerName.put(ResManager.ENG, fieldID);
        // SC
        fieldID = ResManager.getFieldID("IssuerShortScName");
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);
        langToFieldIdMap_IssuerName.put(ResManager.SC, fieldID);
        // TC
        fieldID = ResManager.getFieldID("IssuerShortTcName");
        sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);
        langToFieldIdMap_IssuerName.put(ResManager.TC, fieldID);
        mutiLangFieldIdMap.put(HeaderPanel.ISSUER_SHORT_NAME, langToFieldIdMap_IssuerName);

        /* set default sort field */
        defSortFieldLst.add(ResManager.getFieldID("secType"));
        defSortFieldLst.add(ResManager.getFieldID("turnover"));
        defSortFieldLst.add(HeaderPanel.ISSUER_SHORT_NAME);
    }

    private void configFieldId4One(String fidString, String sortOrder) {
    	String fieldID = ResManager.getFieldID(fidString);
        fieldIdList.add(fieldID);
        SortFieldInfo sfi = new SortFieldInfo(fieldID, SortFieldInfo.SORT_ASC);
        allSortFieldInfoMap.put(fieldID, sfi);
    }
    
    public void setColor() {
        // inputComboBox.setBackground(ResManager.getColor("MonitorListScreen.InputComboBoxBgColor"));
        // inputComboBox.setForeground(ResManager.getColor("MonitorListScreen.InputComboBoxFgColor"));
        sortLabel.setForeground(ResManager.getColor("MonitorListScreen.SortTitleFgColor"));
        Color underlyTitleFgColor = ResManager.getColor("MedMonitorListScreen.UnderlyTitleFgColor");
        Color callTurnoverBGColor = ResManager.getColor("MonitorListScreen.CallTurnoverBG");
        Color putTurnoverBGColor = ResManager.getColor("MonitorListScreen.PutTurnoverBG");
        Color bullTurnoverBGColor = ResManager.getColor("MonitorListScreen.BullTurnoverBG");
        Color bearTurnoverBGColor = ResManager.getColor("MonitorListScreen.BearTurnoverBG");
        Color ratioBarTextColor = ResManager.getColor("MonitorListScreen.RatioBarTextColor");
        bidAskLabel.setForeground(underlyTitleFgColor);

        warCBBCTurnoverBar.setBackground(ResManager.getColor("MonitorListScreen.TitleBarBGColor"));
        if (contentPanel.isWarrant()) {
            warCBBCTurnoverBar.setColors(callTurnoverBGColor, putTurnoverBGColor, ratioBarTextColor);
        } else {
            warCBBCTurnoverBar.setColors(bullTurnoverBGColor, bearTurnoverBGColor, ratioBarTextColor);
        }
        // for (int i = 0; i < sortedComboBoxs.length; i++)
        // {
        // sortedComboBoxs[i].setBackground(ResManager.getColor("MonitorListScreen.SortComboBoxBgColor"));
        // sortedComboBoxs[i].setForeground(ResManager.getColor("MonitorListScreen.SortComboBoxFgColor"));
        // }
        // if (cdSearchJPanel != null)
        // cdSearchJPanel.codeSearchListTablePanel.setColor();
    }

    public void setFont() {
        Font pinYinSrhFont = ResManager.getFont("MedPinYinSrhFont");
        Font headerFont = ResManager.getFont("MedTabTitleFont");
        Font nameFont = ResManager.getFont("UnderlyNameFont");
        // inputComboBox.setBaseFont(headerFont);
        sortLabel.setBaseFont(headerFont);

        inputComboBox.setBaseFont(pinYinSrhFont);

        for (int i = 0; i < sortedComboBoxs.length; i++) {
            sortedComboBoxs[i].setBaseFont(headerFont);
        }
        Font warCBBCTurnoverBarFont = ResManager.getFont("MedWarCBBCTurnoverBarFont");
        warCBBCTurnoverBar.setBaseFont(warCBBCTurnoverBarFont);
        bidAskLabel.setBaseFont(headerFont);
    }

    public void setText() {
        sortLabel.setText(ResManager.getText("MonitorListScreen.SortTitle"));

        ComboBoxModel model = null;
        Vector<String> nameVector = null;
        int[] sortIdx = new int[sortedComboBoxs.length];
        for (int i = 0; i < sortIdx.length; i++) {
            sortIdx[i] = sortedComboBoxs[i].getSelectedIndex();
            if (sortIdx[i] == -1) {
                sortIdx[i] = fieldIdList.indexOf(defSortFieldLst.get(i));
            }
        }
        int lang = ResManager.getLanguage();
        switch (lang) {
        case ResManager.ENG:
            nameVector = enNameVector;
            turnoverBtn.setIcon(turnover_enIc);
            memoBtn.setIcon(memo_enIc);
            // turnoverBtn.setBaseSize(57, 18);
            // memoBtn.setBaseSize(34, 18);
            break;
        case ResManager.SC:
            nameVector = scNameVector;
            turnoverBtn.setIcon(turnover_chIc);
            memoBtn.setIcon(memo_chIc);
            // turnoverBtn.setBaseSize(49, 18);
            // memoBtn.setBaseSize(57, 18);
            break;
        case ResManager.TC:
            nameVector = tcNameVector;
            turnoverBtn.setIcon(turnover_chIc);
            memoBtn.setIcon(memo_chIc);
            // turnoverBtn.setBaseSize(49, 18);
            // memoBtn.setBaseSize(57, 18);
            break;
        default:
            nameVector = tcNameVector;
            break;
        }
        for (int i = 0; i < sortedComboBoxs.length; i++) {
            model = new DefaultComboBoxModel(nameVector);
            model.setSelectedItem(nameVector.get(sortIdx[i]));
            sortedComboBoxs[i].setModel(model);
        }

        for (int p = 0; p < defSortFieldLst.size(); p++) {
            String fieldID = defSortFieldLst.get(p);

            if (fieldID.equalsIgnoreCase(HeaderPanel.ISSUER_SHORT_NAME)) {
                fieldID = mutiLangFieldIdMap.get(fieldID).get(ResManager.getLanguage());
            } else if (fieldID.equalsIgnoreCase(HeaderPanel.SEC_NAME)) {
                fieldID = mutiLangFieldIdMap.get(fieldID).get(ResManager.getLanguage());
            }

            sortOrder.setOrder(p, allSortFieldInfoMap.get(fieldID));

            if (fieldID.equalsIgnoreCase(ResManager.getFieldID("secType"))) {
                sortOrder.setOrder(p, (contentPanel.isWarrant() ? typeSortFieldInfo_war : typeSortFieldInfo_cbbc));
            }
        }

        tablePanel.changeSortColumn(sortedComboBoxs[0].getSelectedIndex());

        // added by chris
        String txt = (contentPanel.isWarrant()) ? (ResManager.getText("MonitorListScreen.UnderlyCallPutBarName"))
                : (ResManager.getText("MonitorListScreen.UnderlyBullBearName"));
        bidAskLabel.setText(txt);
    }

    public void clearData() {
        warCBBCTurnoverBar.clearData();
    }

    private void changeSecCode() {
        JTextField tf = (JTextField) comboBoxEditor.getEditorComponent();
        String text = tf.getText().trim();
        if ((text == null) || (text.trim().equals(""))) {
            return;
        }

        String newCode = null;
        if (Util.validateCode(text)) {
            newCode = Util.codeTrim(text);
        } else {
            newCode = specUnderlyCodeMap.get(text.toUpperCase());
            // cdSearchJPanel.codeSearchListTablePanel.changeDefaultCode();
        }

        if ((newCode != null) && (!newCode.trim().equals(""))) {
            int secType = Util.getSecType(newCode);
            switch (secType) {
            case DataLoadScreen.SEC_TYPE_STOCK: {
                this.secCode = newCode;
                break;
            }
            case DataLoadScreen.SEC_TYPE_WARR: {
                cbbcWarCode = newCode;
                dataAccess.setCbbcWarCode(cbbcWarCode);
                this.secCode = StaticDataController.getUnderlyingCode(newCode);
                if (!contentPanel.isWarrant()) {
                    if (screen instanceof MedMonitorListScreen) {
                        ((MedMonitorListScreen) screen).switchContentPanel(!contentPanel.isWarrant(), secCode);
                        tf.setText("");
                        return;
                    }
                }
                break;
            }
            case DataLoadScreen.SEC_TYPE_CBBC: {
                cbbcWarCode = newCode;
                dataAccess.setCbbcWarCode(cbbcWarCode);
                this.secCode = StaticDataController.getUnderlyingCode(newCode);
                if (contentPanel.isWarrant()) {
                    if (screen instanceof MedMonitorListScreen) {
                        ((MedMonitorListScreen) screen).switchContentPanel(!contentPanel.isWarrant(), secCode);
                        tf.setText("");
                        return;
                    }
                }
                break;
            }
            default: {
                return;
            }
            }

            contentPanel.setCode(secCode);
            if (contentPanel.isStarMode()) {
                contentPanel.setDisplayAll();
            }
            contentPanel.sendSortRequest();
            contentPanel.changeUnderlyingCode(secCode);
        }
        tf.setText("");
    }

    public void changeSecCode(String text) {
        JTextField tf = (JTextField) comboBoxEditor.getEditorComponent();
        if ((text == null) || (text.trim().equals(""))) {
            return;
        }
        String newCode = null;
        if (Util.validateCode(text)) {
            newCode = Util.codeTrim(text);
        } else {
            newCode = specUnderlyCodeMap.get(text.toUpperCase());
            // ((MonitorListScreen) screen).cdSearchJPanel.codeSearchListTablePanel.changeDefaultCode();
        }

        if ((newCode != null) && (!newCode.trim().equals(""))) {
            int secType = Util.getSecType(newCode);
            switch (secType) {
            case DataLoadScreen.SEC_TYPE_STOCK: {
                this.secCode = newCode;
                break;
            }
            case DataLoadScreen.SEC_TYPE_WARR: {
                cbbcWarCode = newCode;
                dataAccess.setCbbcWarCode(cbbcWarCode);
                this.secCode = StaticDataController.getUnderlyingCode(newCode);
                if (!contentPanel.isWarrant()) {
                    if (screen instanceof MedMonitorListScreen) {
                        ((MedMonitorListScreen) screen).switchContentPanel(!contentPanel.isWarrant(), secCode);
                        tf.setText("");
                        return;
                    }
                }
                break;
            }
            case DataLoadScreen.SEC_TYPE_CBBC: {
                cbbcWarCode = newCode;
                dataAccess.setCbbcWarCode(cbbcWarCode);
                this.secCode = StaticDataController.getUnderlyingCode(newCode);
                if (contentPanel.isWarrant()) {
                    if (screen instanceof MedMonitorListScreen) {
                        ((MedMonitorListScreen) screen).switchContentPanel(!contentPanel.isWarrant(), secCode);
                        tf.setText("");
                        return;
                    }
                }
                break;
            }
            default: {
                return;
            }
            }

            contentPanel.setCode(secCode);
            if (contentPanel.isStarMode()) {
                contentPanel.setDisplayAll();
            }
            contentPanel.sendSortRequest();
            contentPanel.changeUnderlyingCode(secCode);
        }
        tf.setText("");
    }

    private void changeSelectedSecCode(ItemEvent e) {
        if (e.getStateChange() == ItemEvent.SELECTED) {
            String code = e.getItem().toString();
            if ((code == null) || (code.trim().equalsIgnoreCase(""))) {
                return;
            }
            // System.err.println("changeSelectedSecCode, code = " + code);
            underlyingCode = specUnderlyCodeMap.get(code);
            // System.err.println("changeSelectedSecCode, underlyingCode = " + underlyingCode);
            if ((underlyingCode == null) || (underlyingCode.trim().equalsIgnoreCase(""))) {
                return;
            }

            contentPanel.setCode(underlyingCode);

            if (contentPanel.isStarMode()) {
                contentPanel.setDisplayAll();
            }

            contentPanel.sendSortRequest();
            contentPanel.changeUnderlyingCode(underlyingCode);
            // inputComboBox.setSelectedItem("");
        }
    }

    public JPanel getSortFieldPanel() {
        JPanel panel = new JPanel(new TableLayout(new double[][] {
                { TableLayout.FILL, 10.0 / 35, 5, 10.0 / 35, 5, 6.8 / 39, 0.3 / 39, 6.8 / 39 },
                { 0, TableLayout.FILL, 0 } }));
        panel.add(bidAskLabel, "1, 1");
        panel.add(warCBBCTurnoverBar, "3, 1");
        panel.add(turnoverBtn, "5, 1, 4, 1");
        panel.add(memoBtn, "7, 1, 6, 1");
        // panel.add(sortLabel, "0, 0");
        // panel.add(sortedComboBoxs[0], "2, 0");
        // panel.add(sortedComboBoxs[1], "3, 0");
        // panel.add(sortedComboBoxs[2], "4, 0");
        panel.setOpaque(false);
        return panel;
    }

    public IQComboBox getIQComboBox() {
        return inputComboBox;
    }

    public void setScreen(MedMonitorListScreen screen) {
        this.screen = screen;
    }

    public List<String> getFieldIdList() {
        return fieldIdList;
    }

    public String setSort(int idx) {
        String fieldID = fieldIdList.get(idx);
        if (fieldID.equalsIgnoreCase(HeaderPanel.ISSUER_SHORT_NAME)) {
            fieldID = mutiLangFieldIdMap.get(fieldID).get(ResManager.getLanguage());
        } else if (fieldID.equalsIgnoreCase(HeaderPanel.SEC_NAME)) {
            fieldID = mutiLangFieldIdMap.get(fieldID).get(ResManager.getLanguage());
        }

        String sortType = SortFieldInfo.SORT_ASC;
        sortType = allSortFieldInfoMap.get(fieldID).getOrder();

        if (fieldID.equalsIgnoreCase(ResManager.getFieldID("secType"))) {
            sortType = (contentPanel.isWarrant() ? typeSortFieldInfo_war.getOrder() : typeSortFieldInfo_cbbc.getOrder());
        }

        if (tablePanel.isStarMode()) {
            comBoxListener.setUserAction(false);
            sortedComboBoxs[0].setSelectedIndex(idx);
            comBoxListener.setUserAction(true);
            tablePanel.getDataAccess().sortData();
        } else {
            sortedComboBoxs[0].setSelectedIndex(idx);
        }

        return sortType;
    }

    public DataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(DataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public String getCbbcWarCode() {
        return cbbcWarCode;
    }

    public void setCbbcWarCode(String cbbcWarCode) {
        this.cbbcWarCode = cbbcWarCode;
    }

    public TablePanel getTablePanel() {
        return tablePanel;
    }

    public void setTablePanel(TablePanel tablePanel) {
        this.tablePanel = tablePanel;
    }

    private static RootPaneContainer getTopContainer(Component comp) {
        Container parent = comp.getParent();
        while (!(parent instanceof Window || parent instanceof Applet) && (parent != null)) {
            parent = parent.getParent();
        }
        return (RootPaneContainer) parent;
    }

    public static boolean isNum(String value) {
        try {
            Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return false;
        }
        return true;
    }

    public JTextField getTextField() {
        return textField;
    }

    public void setCodeSearchVisible(boolean setVisible) {
        // cdSearchJPanel.setVisible(setVisible);
    }

    class ComboBoxListener implements ItemListener {
        boolean finished = false;
        boolean isUserAction = true;

        public boolean isUserAction() {
            return isUserAction;
        }

        public void setUserAction(boolean isUserAction) {
            this.isUserAction = isUserAction;
        }

        public void itemStateChanged(ItemEvent e) {
            IQComboBox box = (IQComboBox) e.getSource();
            if (e.getStateChange() == ItemEvent.SELECTED) {
                for (int i = 0; i < sortedComboBoxs.length; i++) {
                    if (box == sortedComboBoxs[i]) {
                        int idx = box.getSelectedIndex();
                        for (int m = 0; m < sortedComboBoxs.length; m++) {
                            if ((sortedComboBoxs[m] != null) && (box != sortedComboBoxs[m])
                                    && (idx == sortedComboBoxs[m].getSelectedIndex())) {
                                int x = fieldIdList.indexOf(defSortFieldLst.get(i));
                                defSortFieldLst.set(i, fieldIdList.get(idx));
                                sortedComboBoxs[m].setSelectedIndex(x);
                                break;
                            }
                        }
                        defSortFieldLst.set(i, fieldIdList.get(idx));
                    }
                }

                for (int p = 0; p < defSortFieldLst.size(); p++) {
                    String fieldID = defSortFieldLst.get(p);
                    if (fieldID.equalsIgnoreCase(HeaderPanel.SEC_NAME)) {
                        fieldID = mutiLangFieldIdMap.get(fieldID).get(ResManager.getLanguage());
                    } else if (fieldID.equalsIgnoreCase(HeaderPanel.ISSUER_SHORT_NAME)) {
                        fieldID = mutiLangFieldIdMap.get(fieldID).get(ResManager.getLanguage());
                    }
                    sortOrder.setOrder(p, allSortFieldInfoMap.get(fieldID));

                    if (fieldID.equalsIgnoreCase(ResManager.getFieldID("secType"))) {
                        sortOrder.setOrder(p, (contentPanel.isWarrant() ? typeSortFieldInfo_war
                                : typeSortFieldInfo_cbbc));
                    }
                }

                /* only for test */
                // for (int p = 0; p < sortOrder.size(); p++)
                // {
                // SortFieldInfo sfi = sortOrder.get(p);
                // System.out.println("sorted field [" + p + "] FieldID = " + sfi.getFieldID() + ", Order = " +
                // sfi.getOrder());
                // }
                if (contentPanel.isActive()) {
                    if (tablePanel.isStarMode()) {
                        tablePanel.getDataAccess().sortData();
                    } else {
                        contentPanel.sendSortRequest();
                    }
                }

                /* inform table */
                tablePanel.changeSortColumn(sortedComboBoxs[0].getSelectedIndex());
            }
        }
    }

    class DownAction extends AbstractAction {
        public void actionPerformed(ActionEvent e) {
            JComboBox comboBox = (JComboBox) e.getSource();
            ComboBoxEditor editor = comboBox.getEditor();
            JTextField text = (JTextField) editor.getEditorComponent();
            if ("".equals(text.getText().trim())) {
                if (comboBox.isEnabled() && comboBox.isShowing()) {
                    int index = comboBox.getSelectedIndex();
                    if (index < comboBox.getModel().getSize() - 1) {
                        comboBox.setSelectedIndex(index + 1);
                    }
                }
                comboBox.showPopup();
            }
        }
    }

    class SpaceAction extends AbstractAction {
        public void actionPerformed(ActionEvent e) {
            JComboBox comboBox = (JComboBox) e.getSource();
            ComboBoxEditor editor = comboBox.getEditor();
            JTextField text = (JTextField) editor.getEditorComponent();
            if (!"".equals(text.getText().trim())) {
                // cdSearchJPanel.codeSearchListTablePanel.setPageDown();
            }
        }
    }

}
