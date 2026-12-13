package com.etnet.ui.monitorlist;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.Icon;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.SwingConstants;
import javax.swing.border.EtchedBorder;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQCheckBox;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.cookie.MonitorListScreenCookieObj;
import com.etnet.ui.translog.Util;

public class FilterPanel extends JPanel {
    private TableLayout simpleLayout = new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } });
    private TableLayout advancedLayout = new TableLayout(new double[][] { { TableLayout.FILL },
            { 30D / 115, TableLayout.FILL } });
    private TableLayout baseSimpleLayout;
    private TableLayout baseadvancedLayout;

    private TableLayout baseSimpleLayout_en;
    private TableLayout baseadvancedLayout_en;
    private TableLayout baseSimpleLayout_chi;
    private TableLayout baseadvancedLayout_chi;

    private JPanel basePanel;
    private AdvancedFilterPanel advancedFilterPanel;
    private boolean isSimpleFilter = true;
    private boolean isDisplayStar = false;
    private boolean isDisplayAll = true;
    private boolean isHided = true;
    private boolean isFiltered = false;
    private List<String> simpleFilterList = new ArrayList<String>();
    private List<String> advancefilterList;

    public static final int MODE_DISPLAY_ALL = 0;
    public static final int MODE_DISPLAY_STAR = 1;
    public static final int MODE_SIMPLE_FILTER = 2;
    public static final int MODE_ADVANCE_FILTER = 3;
    private int currMode = MODE_DISPLAY_ALL;
    private ViewLinkListener viewLinkListener = new ViewLinkListener();
    private LinkLbListener linkLbListener = new LinkLbListener();

    private IQLabel displayAllBtn;
    private IQLabel displayStarBtn;
    private IQLabel advanceFilterBtn;
    private IQLabel currSelectedBtn = displayAllBtn;
    private Vector<IQLabel> btnVector = new Vector<IQLabel>();

    private IQLabel s_FilterTitle;
    private IQCheckBox s_WarTypeCheckBox;
    private IQCheckBox s_CBBCTypeCheckBox;
    private IQCheckBox s_IssuerCheckBox;
    private IQCheckBox s_PerMoneynessCheckBox;
    private IQCheckBox s_PerChgToCPCheckBox;
    private IQCheckBox s_OutQtyCheckBox;
    private IQCheckBox s_AvailableTrDayCheckBox;
    private IQLabel s_WarTypeLabel;
    private IQLabel s_CBBCTypeLabel;
    private IQLabel s_IssuerLabel;
    private IQLabel s_PermoneynessLabel;
    private IQLabel s_PerChgToCPLabel;
    private IQLabel s_OutQtyLabel;
    private IQLabel s_AvailableTrDayLabel;

    private IQLabel filterMsglabel;
    private String filterResultMsgTxt;
    private String filterResultUnitTxt;
    private String filterResultWaittingTxt;

    private IQLabel simpleFilterBtn;
    private IQLabel hideFilterBtn;

    private String hideFilterTxt;
    private String expandFilterTxt;
    private String hasFilterTxt;
    private String unfilterTxt;

    private IQLabel splitLabel_01;
    private IQLabel splitLabel_02;
    private IQLabel splitLabel_03;

    private Font normalBtnFont;
    private Font normalBtnFont1;
    private Font highlightBtnFont;

    private Color linkColor;
    private Color highlightColor;
    private Color normalColor;
    private Color filteredColor;

    private Icon starOnIcon = ResManager.getIcon(StaticConst.ICON_STAR_ON);
    private Icon arrowIcon = ResManager.getIcon(StaticConst.ICON_LINK_ARROW_03);

    private IssuerDialog issuerDilaog;
    private JPopupMenu warTypePopupMenu;
    private JPopupMenu cbbcTypePopupMenu;
    private JPopupMenu perMoneynessPopupMenu;
    private JPopupMenu perChgToCPPopupMenu;
    private JPopupMenu OutQtyPopupMenu;
    private JPopupMenu availableTrDayPopupMenu;

    private Vector<JRadioButtonMenuItem> warTypeOptionsVector = new Vector<JRadioButtonMenuItem>();
    private Vector<JRadioButtonMenuItem> cbbcTypeOptionsVector = new Vector<JRadioButtonMenuItem>();
    private Vector<JRadioButtonMenuItem> perMoneynessOptionsVector = new Vector<JRadioButtonMenuItem>();
    private Vector<JRadioButtonMenuItem> perChgToCallPriceOptionsVector = new Vector<JRadioButtonMenuItem>();
    private Vector<JRadioButtonMenuItem> perOutQtyOptionsVector = new Vector<JRadioButtonMenuItem>();
    private Vector<JRadioButtonMenuItem> availableTrDayOptionsVector = new Vector<JRadioButtonMenuItem>();

    private Map<String, String> warTypeParaMap = new HashMap<String, String>();
    private Map<String, String> cbbcTypeParaMap = new HashMap<String, String>();
    private Map<String, String> perMoneynessParaMap = new HashMap<String, String>();
    private Map<String, String> perChgToCPParaMap = new HashMap<String, String>();
    private Map<String, String> outQtyParaMap = new HashMap<String, String>();
    private Map<String, String> availableTrDayParaMap = new HashMap<String, String>();

    private Vector<String> warTypeOptions_en = new Vector<String>();
    private Vector<String> warTypeOptions_sc = new Vector<String>();
    private Vector<String> warTypeOptions_tc = new Vector<String>();

    private Vector<String> cbbcTypeOptions_en = new Vector<String>();
    private Vector<String> cbbcTypeOptions_sc = new Vector<String>();
    private Vector<String> cbbcTypeOptions_tc = new Vector<String>();

    private Vector<String> perMoneynessOptions_en = new Vector<String>();
    private Vector<String> perMoneynessOptions_sc = new Vector<String>();
    private Vector<String> perMoneynessOptions_tc = new Vector<String>();

    private Vector<String> perChgToCPOptions_en = new Vector<String>();
    private Vector<String> perChgToCPOptions_sc = new Vector<String>();
    private Vector<String> perChgToCPOptions_tc = new Vector<String>();

    private Vector<String> outQtyOptions_en = new Vector<String>();
    private Vector<String> outQtyOptions_sc = new Vector<String>();
    private Vector<String> outQtyOptions_tc = new Vector<String>();

    private Vector<String> availableTrDayOptions_en = new Vector<String>();
    private Vector<String> availableTrDayOptions_sc = new Vector<String>();
    private Vector<String> availableTrDayOptions_tc = new Vector<String>();

    private ContentPanel contentPanel;
    private CheckBoxListener cbListener = new CheckBoxListener();
    private RadioButtonListener radioBtnListener = new RadioButtonListener();
    private boolean isUserAction = true;
    private Set<String> issuerSet = null;
    private Map<String, String> issuerNameFieldIdMap = new HashMap<String, String>();
    private MonitorListScreenCookieObj cookieObj = MonitorListScreen.getCookieObj();
    double autoResizeRatio = IQController.monitorRatio;

    public Set<String> getIssuerSet() {
        return issuerSet;
    }

    Vector<Boolean> IQCheckBoxStates = new Vector<Boolean>();

    public void storeSession() {
        if (currMode == FilterPanel.MODE_ADVANCE_FILTER) {
            advancedFilterPanel.storeSession();
        }
        if (currMode == FilterPanel.MODE_SIMPLE_FILTER) {
            IQCheckBoxStates.clear();
            for (int i = 0; i < basePanel.getComponentCount(); i++) {
                if (basePanel.getComponent(i) instanceof IQCheckBox) {
                    IQCheckBoxStates.add(((IQCheckBox) basePanel.getComponent(i)).getModel().isSelected());
                }
            }
        }
    }

    public void restoreSession() {
        if (IQCheckBoxStates.size() == 0)
            return;
        int j = 0;
        for (int i = 0; i < basePanel.getComponentCount(); i++) {
            if (basePanel.getComponent(i) instanceof IQCheckBox) {
                ((IQCheckBox) basePanel.getComponent(i)).setSelected(IQCheckBoxStates.get(j++));
            }
        }
    }

    public void setIssuerSet(Set<String> issuerSet) {
        this.issuerSet = issuerSet;

        if (issuerDilaog != null) {
            ArrayList<JCheckBox> issuerBoxList = new ArrayList<JCheckBox>();
            if ((issuerSet != null) && (issuerSet.size() > 0)) {
                for (String issuerNameTxt : issuerSet) {
                    issuerBoxList.add(new JCheckBox(issuerNameTxt));
                }
            }
            issuerDilaog.setIssuerList(issuerBoxList);
        }
    }

    public FilterPanel(ContentPanel warPanel) {
        this.contentPanel = warPanel;
        this.dataInit();
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    private void dataInit() {
        this.configMutiLang();
    }

    private void configMutiLang() {
        String fieldID = null;
        Vector<String> textKeyVector = new Vector<String>();
        Vector<String> filterStrVector = new Vector<String>();

        /* Warrant Type Options */
        textKeyVector.clear();
        textKeyVector.add("IQ.All");
        textKeyVector.add("IQ.Call");
        textKeyVector.add("IQ.Put");
        textKeyVector.add("IQ.Inline");
        filterStrVector.clear();
        fieldID = ResManager.getFieldID("secType");
        filterStrVector.add(fieldID + "=" + "");
        filterStrVector.add(fieldID + "=" + "CALL");
        filterStrVector.add(fieldID + "=" + "PUT");
        filterStrVector.add(fieldID + "=" + "WAR_INL");
        this.configLangAndParam(warTypeOptions_en, warTypeOptions_sc, warTypeOptions_tc, textKeyVector,
                                filterStrVector, warTypeParaMap);

        /* CBBC Type Options */
        textKeyVector.clear();
        textKeyVector.add("IQ.All");
        textKeyVector.add("IQ.Bull");
        textKeyVector.add("IQ.Bear");
        filterStrVector.clear();
        fieldID = ResManager.getFieldID("secType");
        filterStrVector.add(fieldID + "=" + "");
        filterStrVector.add(fieldID + "=" + "BULL");
        filterStrVector.add(fieldID + "=" + "BEAR");
        this.configLangAndParam(cbbcTypeOptions_en, cbbcTypeOptions_sc, cbbcTypeOptions_tc, textKeyVector,
                                filterStrVector, cbbcTypeParaMap);

        /* Percent Moneyness Options */
        textKeyVector.clear();
        textKeyVector.add("MonitorListScreen.Options_PerMoneyness_01");
        textKeyVector.add("MonitorListScreen.Options_PerMoneyness_02");
        textKeyVector.add("MonitorListScreen.Options_PerMoneyness_03");
        filterStrVector.clear();
        fieldID = ResManager.getFieldID("PerMoneyness");
        filterStrVector.add(fieldID + ">=-10" + "&" + fieldID + "<=10");
        filterStrVector.add(fieldID + ">=10" + "&" + fieldID + "<=20");
        filterStrVector.add(fieldID + ">=20");
        this.configLangAndParam(perMoneynessOptions_en, perMoneynessOptions_sc, perMoneynessOptions_tc, textKeyVector,
                                filterStrVector, perMoneynessParaMap);

        /* Percent Change To Call Price Options */
        textKeyVector.clear();
        textKeyVector.add("MonitorListScreen.Options_PerChgToCP_01");
        textKeyVector.add("MonitorListScreen.Options_PerChgToCP_02");
        textKeyVector.add("MonitorListScreen.Options_PerChgToCP_03");
        filterStrVector.clear();
        fieldID = ResManager.getFieldID("PerChgToCallPrice");
        filterStrVector.add(fieldID + "<=10");
        filterStrVector.add(fieldID + ">=10" + "&" + fieldID + "<=20");
        filterStrVector.add(fieldID + ">=20");
        this.configLangAndParam(perChgToCPOptions_en, perChgToCPOptions_sc, perChgToCPOptions_tc, textKeyVector,
                                filterStrVector, perChgToCPParaMap);

        /* Out Qty Options */
        textKeyVector.clear();
        textKeyVector.add("MonitorListScreen.Options_OutQty_01");
        textKeyVector.add("MonitorListScreen.Options_OutQty_02");
        textKeyVector.add("MonitorListScreen.Options_OutQty_03");
        filterStrVector.clear();
        fieldID = ResManager.getFieldID("perOutstandingQuantity");
        filterStrVector.add(fieldID + "<30");
        filterStrVector.add(fieldID + ">=30" + "&" + fieldID + "<=70");
        filterStrVector.add(fieldID + ">70");
        this.configLangAndParam(outQtyOptions_en, outQtyOptions_sc, outQtyOptions_tc, textKeyVector, filterStrVector,
                                outQtyParaMap);

        /* Available Tr Day Options */
        textKeyVector.clear();
        textKeyVector.add("MonitorListScreen.Options_AvaiTrDay_01");
        textKeyVector.add("MonitorListScreen.Options_AvaiTrDay_02");
        textKeyVector.add("MonitorListScreen.Options_AvaiTrDay_03");
        textKeyVector.add("MonitorListScreen.Options_AvaiTrDay_04");
        filterStrVector.clear();
        fieldID = ResManager.getFieldID("availableTradingDay");
        filterStrVector.add(fieldID + "<=" + (3 * 30));
        filterStrVector.add(fieldID + ">=" + (3 * 30) + "&" + fieldID + "<=" + (6 * 30));
        filterStrVector.add(fieldID + ">=" + (6 * 30) + "&" + fieldID + "<=" + (12 * 30));
        filterStrVector.add(fieldID + ">=" + (12 * 30));
        this.configLangAndParam(availableTrDayOptions_en, availableTrDayOptions_sc, availableTrDayOptions_tc,
                                textKeyVector, filterStrVector, availableTrDayParaMap);

        issuerNameFieldIdMap.put("" + ResManager.TC, ResManager.getFieldID("IssuerShortTcName"));
        issuerNameFieldIdMap.put("" + ResManager.SC, ResManager.getFieldID("IssuerShortScName"));
        issuerNameFieldIdMap.put("" + ResManager.ENG, ResManager.getFieldID("IssuerShortEnName"));
    }

    private void configLangAndParam(Vector<String> enVector, Vector<String> scVector, Vector<String> tcVector,
            Vector<String> textKeyVector, Vector<String> filterStrVector, Map<String, String> paraMap) {
        String filterStr = null;
        String enTxt = null;
        String scTxt = null;
        String tcTxt = null;

        for (int i = 0; i < textKeyVector.size(); i++) {
            filterStr = filterStrVector.get(i);
            enTxt = ResManager.getText(textKeyVector.get(i), ResManager.ENG);
            scTxt = ResManager.getText(textKeyVector.get(i), ResManager.SC);
            tcTxt = ResManager.getText(textKeyVector.get(i), ResManager.TC);

            enVector.add(enTxt);
            scVector.add(scTxt);
            tcVector.add(tcTxt);

            paraMap.put(enTxt, filterStr);
            paraMap.put(scTxt, filterStr);
            paraMap.put(tcTxt, filterStr);
        }
    }

    private void createGUI() {
        this.createAllPopupMenu();

        displayAllBtn = new IQLabel();
        displayStarBtn = new IQLabel();
        displayStarBtn.setIcon(starOnIcon);
        displayStarBtn.setHorizontalTextPosition(IQButton.LEFT);
        simpleFilterBtn = new IQLabel();
        advanceFilterBtn = new IQLabel("", IQLabel.CENTER);

        currSelectedBtn = displayAllBtn;
        btnVector.clear();
        btnVector.add(displayAllBtn);
        btnVector.add(displayStarBtn);
        btnVector.add(simpleFilterBtn);
        btnVector.add(advanceFilterBtn);
        displayAllBtn.addMouseListener(viewLinkListener);
        displayStarBtn.addMouseListener(viewLinkListener);
        simpleFilterBtn.addMouseListener(viewLinkListener);
        advanceFilterBtn.addMouseListener(viewLinkListener);

        splitLabel_01 = new IQLabel("|");
        splitLabel_02 = new IQLabel("|");
        splitLabel_03 = new IQLabel("|");

        splitLabel_01.setHorizontalAlignment(SwingConstants.CENTER);
        splitLabel_02.setHorizontalAlignment(SwingConstants.CENTER);
        splitLabel_03.setHorizontalAlignment(SwingConstants.CENTER);
        displayStarBtn.setHorizontalAlignment(SwingConstants.CENTER);
        advanceFilterBtn.setHorizontalAlignment(SwingConstants.CENTER);

        filterMsglabel = new IQLabel(filterResultMsgTxt + " " + 0 + " " + filterResultUnitTxt);
        hideFilterBtn = new IQLabel();
        hideFilterBtn.setOpaque(true);
        hideFilterBtn.setHorizontalAlignment(SwingConstants.CENTER);
        hideFilterBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                isHided = (isHided == false) ? true : false;
                contentPanel.changeLayout(isHided);
                changeLayout(isHided);

                if (isHided) {
                    hideFilterBtn.setText(expandFilterTxt);
                } else {
                    hideFilterBtn.setText(hideFilterTxt);
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                ((IQLabel) e.getSource()).setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                ((IQLabel) e.getSource()).setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
            }
        });

        s_FilterTitle = new IQLabel();
        s_FilterTitle.setHorizontalAlignment(IQLabel.CENTER);

        s_WarTypeCheckBox = new IQCheckBox();
        s_CBBCTypeCheckBox = new IQCheckBox();
        s_IssuerCheckBox = new IQCheckBox();
        s_PerMoneynessCheckBox = new IQCheckBox();
        s_PerChgToCPCheckBox = new IQCheckBox();
        s_OutQtyCheckBox = new IQCheckBox();
        s_AvailableTrDayCheckBox = new IQCheckBox();

        s_WarTypeCheckBox.addItemListener(cbListener);
        s_CBBCTypeCheckBox.addItemListener(cbListener);
        s_IssuerCheckBox.addItemListener(cbListener);
        s_PerMoneynessCheckBox.addItemListener(cbListener);
        s_PerChgToCPCheckBox.addItemListener(cbListener);
        s_OutQtyCheckBox.addItemListener(cbListener);
        s_AvailableTrDayCheckBox.addItemListener(cbListener);

        s_WarTypeLabel = new IQLabel();
        s_CBBCTypeLabel = new IQLabel();
        s_IssuerLabel = new IQLabel();
        s_PermoneynessLabel = new IQLabel();
        s_PerChgToCPLabel = new IQLabel();
        s_OutQtyLabel = new IQLabel();
        s_AvailableTrDayLabel = new IQLabel();

        s_WarTypeLabel.addMouseListener(linkLbListener);
        s_CBBCTypeLabel.addMouseListener(linkLbListener);
        s_IssuerLabel.addMouseListener(linkLbListener);
        s_PermoneynessLabel.addMouseListener(linkLbListener);
        s_PerChgToCPLabel.addMouseListener(linkLbListener);
        s_OutQtyLabel.addMouseListener(linkLbListener);
        s_AvailableTrDayLabel.addMouseListener(linkLbListener);

        s_WarTypeLabel.setIcon(arrowIcon);
        s_WarTypeLabel.setHorizontalTextPosition(IQButton.LEFT);
        s_CBBCTypeLabel.setIcon(arrowIcon);
        s_CBBCTypeLabel.setHorizontalTextPosition(IQButton.LEFT);
        s_IssuerLabel.setIcon(arrowIcon);
        s_IssuerLabel.setHorizontalTextPosition(IQButton.LEFT);
        s_PermoneynessLabel.setIcon(arrowIcon);
        s_PermoneynessLabel.setHorizontalTextPosition(IQButton.LEFT);
        s_PerChgToCPLabel.setIcon(arrowIcon);
        s_PerChgToCPLabel.setHorizontalTextPosition(IQButton.LEFT);
        s_OutQtyLabel.setIcon(arrowIcon);
        s_OutQtyLabel.setHorizontalTextPosition(IQButton.LEFT);
        s_AvailableTrDayLabel.setIcon(arrowIcon);
        s_AvailableTrDayLabel.setHorizontalTextPosition(IQButton.LEFT);

        this.createIssuerDialog();

        basePanel = new JPanel();
        final double BW = 890D;

        double[][] baseSimpleLayoutSize_en = new double[][] {
                { 5 / BW, (60 + 10) / BW, 10 / BW, (75 + 15) / BW, 10 / BW, (60 - 10) / BW, 10 / BW, 60 / BW, 17 / BW,
                        5 / BW, 65 / BW, 17 / BW, 5 / BW, 75 / BW, 17 / BW, 5 / BW, (90 + 30) / BW, 17 / BW, 5 / BW,
                        (75 + 10) / BW, 17 / BW, 5 / BW, (75 + 45) / BW, TableLayout.FILL }, { TableLayout.FILL } };
        // (75 + 10) / BW, 17 / BW, 5 / BW, (75 + 25) / BW, TableLayout.FILL }, { TableLayout.FILL } };
        double[][] baseAdvanceLayoutSize_en = new double[][] {
                { 5 / BW, (60 + 10) / BW, 10 / BW, (75 + 15) / BW, 10 / BW, (190 + 30) / BW, (65 + 25) / BW, 10 / BW,
                        60 / BW, TableLayout.FILL }, { TableLayout.FILL } };
        baseSimpleLayout_en = new TableLayout(baseSimpleLayoutSize_en);
        baseadvancedLayout_en = new TableLayout(baseAdvanceLayoutSize_en);

        double[][] baseSimpleLayoutSize_chi = new double[][] {
                { 5 / BW, 60 / BW, 10 / BW, 75 / BW, 10 / BW, 60 / BW, 10 / BW, (60 + 5) / BW, 17 / BW, 5 / BW,
                        65 / BW, 17 / BW, 5 / BW, 75 / BW, 17 / BW, 5 / BW, 90 / BW, 17 / BW, 5 / BW, 75 / BW, 17 / BW,
                        5 / BW, 75 / BW, TableLayout.FILL }, { TableLayout.FILL } };
        double[][] baseAdvanceLayoutSize_chi = new double[][] {
                { 5 / BW, 60 / BW, 10 / BW, 75 / BW, 10 / BW, 190 / BW, 65 / BW, 10 / BW, 60 / BW, TableLayout.FILL },
                { TableLayout.FILL } };
        baseSimpleLayout_chi = new TableLayout(baseSimpleLayoutSize_chi);
        baseadvancedLayout_chi = new TableLayout(baseAdvanceLayoutSize_chi);

        changeCtrPanelLayout();
        advancedFilterPanel = new AdvancedFilterPanel(this, contentPanel); // TODO
        advancedFilterPanel.setIssuerNameFieldIdMap(issuerNameFieldIdMap);
        this.changeLayout(isSimpleFilter);
    }

    private void createAllPopupMenu() {
        warTypePopupMenu = new JPopupMenu();
        cbbcTypePopupMenu = new JPopupMenu();
        perMoneynessPopupMenu = new JPopupMenu();
        perChgToCPPopupMenu = new JPopupMenu();
        OutQtyPopupMenu = new JPopupMenu();
        availableTrDayPopupMenu = new JPopupMenu();

        warTypePopupMenu.setOpaque(true);
        cbbcTypePopupMenu.setOpaque(true);
        perMoneynessPopupMenu.setOpaque(true);
        perChgToCPPopupMenu.setOpaque(true);
        OutQtyPopupMenu.setOpaque(true);
        availableTrDayPopupMenu.setOpaque(true);

        ButtonGroup warTypeGroup = new ButtonGroup();
        ButtonGroup cbbcTypeGroup = new ButtonGroup();
        ButtonGroup exerciseGroup = new ButtonGroup();
        ButtonGroup perChgToCPGroup = new ButtonGroup();
        ButtonGroup outQtyGroup = new ButtonGroup();
        ButtonGroup availableTrDayGroup = new ButtonGroup();

        /* warrant type */
        int i = 0;
        JRadioButtonMenuItem item = null;
        while (i < 4) {
            item = new JRadioButtonMenuItem();
            item.addActionListener(radioBtnListener);
            warTypeGroup.add(item);
            warTypePopupMenu.add(item);
            warTypeOptionsVector.add(item);
            i++;
        }

        /* cbbc type */
        i = 0;
        item = null;
        while (i < 3) {
            item = new JRadioButtonMenuItem();
            item.addActionListener(radioBtnListener);
            cbbcTypeGroup.add(item);
            cbbcTypePopupMenu.add(item);
            cbbcTypeOptionsVector.add(item);
            i++;
        }

        /* perMoneyness */
        i = 0;
        item = null;
        while (i < 3) {
            item = new JRadioButtonMenuItem();
            item.addActionListener(radioBtnListener);
            exerciseGroup.add(item);
            perMoneynessPopupMenu.add(item);
            perMoneynessOptionsVector.add(item);
            i++;
        }

        /* perChgToCallPrice */
        i = 0;
        item = null;
        while (i < 3) {
            item = new JRadioButtonMenuItem();
            item.addActionListener(radioBtnListener);
            perChgToCPGroup.add(item);
            perChgToCPPopupMenu.add(item);
            perChgToCallPriceOptionsVector.add(item);
            i++;
        }

        /* out Qty */
        i = 0;
        item = null;
        while (i < 3) {
            item = new JRadioButtonMenuItem();
            item.addActionListener(radioBtnListener);
            outQtyGroup.add(item);
            OutQtyPopupMenu.add(item);
            perOutQtyOptionsVector.add(item);
            i++;
        }

        /* out Qty */
        i = 0;
        item = null;
        while (i < 4) {
            item = new JRadioButtonMenuItem();
            item.addActionListener(radioBtnListener);
            availableTrDayGroup.add(item);
            availableTrDayPopupMenu.add(item);
            availableTrDayOptionsVector.add(item);
            i++;
        }

        // warTypeOptionsVector.get(0).setSelected(true);
        // cbbcTypeOptionsVector.get(0).setSelected(true);
        // perMoneynessOptionsVector.get(0).setSelected(true);
        // perChgToCallPriceOptionsVector.get(0).setSelected(true);
        // outQtyOptionsVector.get(0).setSelected(true);
        // availableTrDayOptionsVector.get(1).setSelected(true);
        if (contentPanel.isWarrant()) {
            warTypeOptionsVector.get(cookieObj.getBaseWarType()).setSelected(true);
            perMoneynessOptionsVector.get(cookieObj.getBaseWarPerMoneyness()).setSelected(true);
            perOutQtyOptionsVector.get(cookieObj.getBaseWarPerOutQty()).setSelected(true);
            availableTrDayOptionsVector.get(cookieObj.getBaseWarAvailableTrDay()).setSelected(true);
        } else {
            cbbcTypeOptionsVector.get(cookieObj.getBaseCbbcType()).setSelected(true);
            perChgToCallPriceOptionsVector.get(cookieObj.getBaseCbbcPerChgToCp()).setSelected(true);
            perOutQtyOptionsVector.get(cookieObj.getBaseCbbcPerOutQty()).setSelected(true);
            availableTrDayOptionsVector.get(cookieObj.getBaseCbbcAvailableTrDay()).setSelected(true);
        }
    }

    class RadioButtonListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            Object obj = e.getSource();
            if (!(obj instanceof JRadioButtonMenuItem)) {
                return;
            }

            if (warTypeOptionsVector.contains(obj)) {
                if (!s_WarTypeCheckBox.isSelected()) {
                    s_WarTypeCheckBox.setSelected(true);
                } else {
                    gatherSimpleFilterValue();
                }

                cookieObj.setBaseWarType(warTypeOptionsVector.indexOf(obj));
                cookieObj.writeCookie();
            } else if (cbbcTypeOptionsVector.contains(obj)) {
                if (!s_CBBCTypeCheckBox.isSelected()) {
                    s_CBBCTypeCheckBox.setSelected(true);
                } else {
                    gatherSimpleFilterValue();
                }

                cookieObj.setBaseCbbcType(cbbcTypeOptionsVector.indexOf(obj));
                cookieObj.writeCookie();
            } else if (perMoneynessOptionsVector.contains(obj)) {
                if (!s_PerMoneynessCheckBox.isSelected()) {
                    s_PerMoneynessCheckBox.setSelected(true);
                } else {
                    gatherSimpleFilterValue();
                }

                cookieObj.setBaseWarPerMoneyness(perMoneynessOptionsVector.indexOf(obj));
                cookieObj.writeCookie();
            } else if (perChgToCallPriceOptionsVector.contains(obj)) {
                if (!s_PerChgToCPCheckBox.isSelected()) {
                    s_PerChgToCPCheckBox.setSelected(true);
                } else {
                    gatherSimpleFilterValue();
                }

                cookieObj.setBaseCbbcPerChgToCp(perChgToCallPriceOptionsVector.indexOf(obj));
                cookieObj.writeCookie();
            } else if (perOutQtyOptionsVector.contains(obj)) {
                if (!s_OutQtyCheckBox.isSelected()) {
                    s_OutQtyCheckBox.setSelected(true);
                } else {
                    gatherSimpleFilterValue();
                }

                if (contentPanel.isWarrant()) {
                    cookieObj.setBaseWarPerOutQty(perOutQtyOptionsVector.indexOf(obj));
                } else {
                    cookieObj.setBaseCbbcPerOutQty(perOutQtyOptionsVector.indexOf(obj));
                }
                cookieObj.writeCookie();
            } else if (availableTrDayOptionsVector.contains(obj)) {
                if (!s_AvailableTrDayCheckBox.isSelected()) {
                    s_AvailableTrDayCheckBox.setSelected(true);
                } else {
                    gatherSimpleFilterValue();
                }

                if (contentPanel.isWarrant()) {
                    cookieObj.setBaseWarAvailableTrDay(availableTrDayOptionsVector.indexOf(obj));
                } else {
                    cookieObj.setBaseCbbcAvailableTrDay(availableTrDayOptionsVector.indexOf(obj));
                }
                cookieObj.writeCookie();
            }
        }
    }

    private void changeCtrPanelLayout() {
        if (ResManager.getLanguage() == ResManager.ENG) {
            baseSimpleLayout = baseSimpleLayout_en;
            baseadvancedLayout = baseadvancedLayout_en;
        } else {
            baseSimpleLayout = baseSimpleLayout_chi;
            baseadvancedLayout = baseadvancedLayout_chi;
        }

        if (isSimpleFilter) /* simple filter */
        {
            basePanel.setLayout(baseSimpleLayout);
            basePanel.add(displayAllBtn, "1, 0");
            basePanel.add(splitLabel_01, "2, 0");
            basePanel.add(displayStarBtn, "3, 0");
            basePanel.add(splitLabel_02, "4, 0");
            basePanel.add(advanceFilterBtn, "5, 0");
            basePanel.add(splitLabel_03, "6, 0");

            basePanel.add(s_FilterTitle, "7, 0");

            if (contentPanel.isWarrant()) {
                basePanel.add(s_WarTypeCheckBox, "8, 0");
                basePanel.add(s_WarTypeLabel, "10, 0");
            } else {
                basePanel.add(s_CBBCTypeCheckBox, "8, 0");
                basePanel.add(s_CBBCTypeLabel, "10, 0");
            }

            basePanel.add(s_IssuerCheckBox, "11, 0");
            basePanel.add(s_IssuerLabel, "13, 0");

            if (contentPanel.isWarrant()) {
                basePanel.add(s_PerMoneynessCheckBox, "14, 0");
                basePanel.add(s_PermoneynessLabel, "16, 0");
            } else {
                basePanel.add(s_PerChgToCPCheckBox, "14, 0");
                basePanel.add(s_PerChgToCPLabel, "16, 0");
            }

            basePanel.add(s_OutQtyCheckBox, "17, 0");
            basePanel.add(s_OutQtyLabel, "19, 0");
            basePanel.add(s_AvailableTrDayCheckBox, "20, 0");
            basePanel.add(s_AvailableTrDayLabel, "22, 0");
        } else
        /* advanced filter */
        {
            basePanel.setLayout(baseadvancedLayout);
            basePanel.add(displayAllBtn, "1, 0");
            basePanel.add(splitLabel_01, "2, 0");
            basePanel.add(displayStarBtn, "3, 0");
            basePanel.add(splitLabel_02, "4, 0");
            basePanel.add(filterMsglabel, "5, 0");
            basePanel.add(hideFilterBtn, "6, 0");
            basePanel.add(splitLabel_03, "7, 0");
            basePanel.add(simpleFilterBtn, "8, 0");
        }
        this.revalidate();
        this.repaint();

    }

    private void changeLayout(boolean isSimpleFilter) {
        if (isSimpleFilter) /* simple filter */
        {
            this.setLayout(simpleLayout);
            this.add(basePanel, "0, 0");
        } else
        /* advanced filter */
        {
            this.setLayout(advancedLayout);
            this.add(basePanel, "0, 0");
            this.add(advancedFilterPanel, "0, 1");
        }
        this.revalidate();
        this.repaint();
    }

    public void setColor() {
        Color quickFilterSearchBGColor = ResManager.getColor("MonitorListScreen.QuickFilterSearchBgColor");
        Color noLinkTextColor = ResManager.getColor("MonitorListScreen.NoLinkTextColor");
        highlightColor = noLinkTextColor;
        normalColor = noLinkTextColor;
        filteredColor = noLinkTextColor;
        linkColor = ResManager.getColor("MonitorListScreen.LinkTextColor");

        this.setBackground(quickFilterSearchBGColor);
        s_WarTypeCheckBox.setBackground(quickFilterSearchBGColor);
        s_CBBCTypeCheckBox.setBackground(quickFilterSearchBGColor);
        s_IssuerCheckBox.setBackground(quickFilterSearchBGColor);
        s_PerMoneynessCheckBox.setBackground(quickFilterSearchBGColor);
        s_PerChgToCPCheckBox.setBackground(quickFilterSearchBGColor);
        s_OutQtyCheckBox.setBackground(quickFilterSearchBGColor);
        s_AvailableTrDayCheckBox.setBackground(quickFilterSearchBGColor);

        s_WarTypeLabel.setForeground(linkColor);
        s_CBBCTypeLabel.setForeground(linkColor);
        s_IssuerLabel.setForeground(linkColor);
        s_PermoneynessLabel.setForeground(linkColor);
        s_PerChgToCPLabel.setForeground(linkColor);
        s_OutQtyLabel.setForeground(linkColor);
        s_AvailableTrDayLabel.setForeground(linkColor);

        displayAllBtn.setForeground(linkColor);
        displayStarBtn.setForeground(linkColor);
        advanceFilterBtn.setForeground(linkColor);
        hideFilterBtn.setForeground(linkColor);
        simpleFilterBtn.setForeground(linkColor);
        hideFilterBtn
                .setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(quickFilterSearchBGColor,
                                                                                             3), BorderFactory
                        .createEtchedBorder(EtchedBorder.LOWERED)));
        hideFilterBtn.setBackground(ResManager.getColor("MonitorListScreen.HideSearchButtonBgColor"));

        if (currSelectedBtn != null) {
            currSelectedBtn.setForeground(highlightColor);
        }

        warTypePopupMenu.setBorder(BorderFactory.createLineBorder(linkColor, 2));
        cbbcTypePopupMenu.setBorder(BorderFactory.createLineBorder(linkColor, 2));
        perMoneynessPopupMenu.setBorder(BorderFactory.createLineBorder(linkColor, 2));
        perChgToCPPopupMenu.setBorder(BorderFactory.createLineBorder(linkColor, 2));
        OutQtyPopupMenu.setBorder(BorderFactory.createLineBorder(linkColor, 2));
        availableTrDayPopupMenu.setBorder(BorderFactory.createLineBorder(linkColor, 2));

        basePanel.setBackground(quickFilterSearchBGColor);
        basePanel.setBorder(BorderFactory.createEtchedBorder(EtchedBorder.LOWERED));

        splitLabel_01.setBackground(noLinkTextColor);
        splitLabel_02.setBackground(noLinkTextColor);
        splitLabel_03.setBackground(noLinkTextColor);

        advancedFilterPanel.setColor();

        if (issuerDilaog != null) {
            issuerDilaog.setColor();
        }

        this.setIcon();
    }

    private void setIcon() {
        starOnIcon = ResManager.getIcon(StaticConst.ICON_STAR_ON);
        arrowIcon = ResManager.getIcon(StaticConst.ICON_LINK_ARROW_03);

        displayStarBtn.setIcon(starOnIcon);
        s_WarTypeLabel.setIcon(arrowIcon);
        s_CBBCTypeLabel.setIcon(arrowIcon);
        s_IssuerLabel.setIcon(arrowIcon);
        s_PermoneynessLabel.setIcon(arrowIcon);
        s_PerChgToCPLabel.setIcon(arrowIcon);
        s_OutQtyLabel.setIcon(arrowIcon);
        s_AvailableTrDayLabel.setIcon(arrowIcon);
    }

    public void setFont() {
        normalBtnFont1 = ResManager.getFont("FilterNameFont",autoResizeRatio);
        normalBtnFont = ResManager.getFont("FilterNameFont");
        highlightBtnFont = ResManager.getFont("FilterNameHighlightFont");

        splitLabel_01.setBaseFont(highlightBtnFont);
        splitLabel_02.setBaseFont(highlightBtnFont);
        splitLabel_03.setBaseFont(highlightBtnFont);

        displayAllBtn.setBaseFont(normalBtnFont);
        displayStarBtn.setBaseFont(normalBtnFont);
        advanceFilterBtn.setBaseFont(normalBtnFont);
        filterMsglabel.setBaseFont(highlightBtnFont);
        hideFilterBtn.setBaseFont(normalBtnFont);
        simpleFilterBtn.setBaseFont(normalBtnFont);

        s_FilterTitle.setBaseFont(normalBtnFont);
        if (currSelectedBtn != null) {
            currSelectedBtn.setBaseFont(highlightBtnFont);
            if (currSelectedBtn == simpleFilterBtn) {
                s_FilterTitle.setBaseFont(highlightBtnFont);
            }
        }

        s_WarTypeLabel.setBaseFont(normalBtnFont);
        s_CBBCTypeLabel.setBaseFont(normalBtnFont);
        s_IssuerLabel.setBaseFont(normalBtnFont);
        s_PermoneynessLabel.setBaseFont(normalBtnFont);
        s_PerChgToCPLabel.setBaseFont(normalBtnFont);
        s_OutQtyLabel.setBaseFont(normalBtnFont);
        s_AvailableTrDayLabel.setBaseFont(normalBtnFont);

        s_WarTypeCheckBox.setBaseFont(normalBtnFont);
        s_CBBCTypeCheckBox.setBaseFont(normalBtnFont);
        s_IssuerCheckBox.setBaseFont(normalBtnFont);
        s_PerMoneynessCheckBox.setBaseFont(normalBtnFont);
        s_PerChgToCPCheckBox.setBaseFont(normalBtnFont);
        s_OutQtyCheckBox.setBaseFont(normalBtnFont);
        s_AvailableTrDayCheckBox.setBaseFont(normalBtnFont);

        for (JRadioButtonMenuItem item : warTypeOptionsVector) {
            item.setFont(normalBtnFont1);
        }
        for (JRadioButtonMenuItem item : cbbcTypeOptionsVector) {
            item.setFont(normalBtnFont1);
        }
        for (JRadioButtonMenuItem item : perMoneynessOptionsVector) {
            item.setFont(normalBtnFont1);
        }
        for (JRadioButtonMenuItem item : perChgToCallPriceOptionsVector) {
            item.setFont(normalBtnFont1);
        }
        for (JRadioButtonMenuItem item : perOutQtyOptionsVector) {
            item.setFont(normalBtnFont1);
        }
        for (JRadioButtonMenuItem item : availableTrDayOptionsVector) {
            item.setFont(normalBtnFont1);
        }

        advancedFilterPanel.setFont();

        if (issuerDilaog != null) {
            issuerDilaog.setFont();
        }
    }

    public void setText() {
        this.changeCtrPanelLayout();

        displayAllBtn.setText(ResManager.getText("MonitorListScreen.DisplayAllTxt"));
        displayStarBtn.setText(ResManager.getText("MonitorListScreen.DisplayStarTxt"));
        advanceFilterBtn.setText(ResManager.getText("MonitorListScreen.AdvanceFilterTxt"));
        simpleFilterBtn.setText(ResManager.getText("MonitorListScreen.SimpleFilterTxt"));

        hideFilterTxt = ResManager.getText("MonitorListScreen.HideFilterTxt");
        expandFilterTxt = ResManager.getText("MonitorListScreen.ExpandFilterTxt");
        hideFilterBtn.setText(isHided ? expandFilterTxt : hideFilterTxt);

        hasFilterTxt = ResManager.getText("MonitorListScreen.HasFilterTxt");
        unfilterTxt = ResManager.getText("MonitorListScreen.UnfilterTxt");
        s_FilterTitle.setText(isFiltered ? hasFilterTxt : unfilterTxt);

        filterResultMsgTxt = ResManager.getText("MonitorListScreen.FilterResultMsg");
        filterResultUnitTxt = ResManager.getText("MonitorListScreen.FilterResultUnit");
        filterResultWaittingTxt = ResManager.getText("MonitorListScreen.FilterResultWaitting");
        filterMsglabel.setText(filterResultMsgTxt + " " + 0 + " " + filterResultUnitTxt);

        s_WarTypeLabel.setText(ResManager.getText("MonitorListScreen.FilterType"));
        s_CBBCTypeLabel.setText(ResManager.getText("MonitorListScreen.FilterType"));
        s_IssuerLabel.setText(ResManager.getText("MonitorListScreen.FilterIssuer"));
        s_OutQtyLabel.setText(ResManager.getText("MonitorListScreen.FilterOutQty"));
        s_AvailableTrDayLabel.setText(ResManager.getText("MonitorListScreen.FilterAvailableTrDay"));
        s_PermoneynessLabel.setText(ResManager.getText("MonitorListScreen.FilterPerMoneyness"));
        s_PerChgToCPLabel.setText(ResManager.getText("MonitorListScreen.FilterPerChgToCP"));

        this.setTextForOptions(warTypeOptions_en, warTypeOptions_sc, warTypeOptions_tc, warTypeOptionsVector);
        this.setTextForOptions(cbbcTypeOptions_en, cbbcTypeOptions_sc, cbbcTypeOptions_tc, cbbcTypeOptionsVector);
        this.setTextForOptions(perMoneynessOptions_en, perMoneynessOptions_sc, perMoneynessOptions_tc,
                               perMoneynessOptionsVector);
        this.setTextForOptions(perChgToCPOptions_en, perChgToCPOptions_sc, perChgToCPOptions_tc,
                               perChgToCallPriceOptionsVector);
        this.setTextForOptions(outQtyOptions_en, outQtyOptions_sc, outQtyOptions_tc, perOutQtyOptionsVector);
        this.setTextForOptions(availableTrDayOptions_en, availableTrDayOptions_sc, availableTrDayOptions_tc,
                               availableTrDayOptionsVector);

        advancedFilterPanel.setText();
        issuerSet = Util.getIssueSet();
        this.setIssuerSet(issuerSet);
        advancedFilterPanel.setIssuerSet(issuerSet);

        if (issuerDilaog != null) {
            issuerDilaog.setText();
        }
    }

    private void setTextForOptions(Vector<String> enVector, Vector<String> scVector, Vector<String> tcVector,
            Vector<JRadioButtonMenuItem> optionVector) {
        Vector<String> options = null;
        switch (ResManager.getLanguage()) {
        case ResManager.ENG:
            options = enVector;
            break;
        case ResManager.SC:
            options = scVector;
            break;
        case ResManager.TC:
            options = tcVector;
            break;
        default:
            options = tcVector;
            break;
        }
        JRadioButtonMenuItem item = null;
        for (int i = 0; i < optionVector.size(); i++) {
            item = optionVector.get(i);
            item.setText(options.get(i));
        }
    }

    public void setSearchResult(int result) {
        filterMsglabel.setText(filterResultMsgTxt + " " + result + " " + filterResultUnitTxt);
    }

    public void setSearchingMsg() {
        filterMsglabel.setText(filterResultWaittingTxt);
    }

    public List<String> getFilterList() {
        advancefilterList = advancedFilterPanel.getFilterList();
        return isSimpleFilter ? simpleFilterList : advancefilterList;
    }

    private void clearSimpleFilterCheckBox() {
        this.setUserAction(false);
        s_WarTypeCheckBox.setSelected(false);
        s_CBBCTypeCheckBox.setSelected(false);
        s_IssuerCheckBox.setSelected(false);
        s_PerMoneynessCheckBox.setSelected(false);
        s_PerChgToCPCheckBox.setSelected(false);
        s_OutQtyCheckBox.setSelected(false);
        s_AvailableTrDayCheckBox.setSelected(false);
        this.setUserAction(true);
    }

    private class CheckBoxListener implements ItemListener {
        public void itemStateChanged(ItemEvent e) {
            Object obj = e.getSource();
            if ((obj == s_WarTypeCheckBox) || (obj == s_CBBCTypeCheckBox) || (obj == s_IssuerCheckBox)
                    || (obj == s_PerMoneynessCheckBox) || (obj == s_PerChgToCPCheckBox) || (obj == s_OutQtyCheckBox)
                    || (obj == s_AvailableTrDayCheckBox)) {
                if (currSelectedBtn != simpleFilterBtn) {
                    resetOtherStatus(simpleFilterBtn);
                    s_FilterTitle.setBaseFont(highlightBtnFont);
                    currSelectedBtn = simpleFilterBtn;
                    currMode = FilterPanel.MODE_SIMPLE_FILTER;
                }
                gatherSimpleFilterValue();
            }
        }
    }

    public ContentPanel getWarPanel() {
        return contentPanel;
    }

    public void setContentPanel(ContentPanel warPanel) {
        this.contentPanel = warPanel;
    }

    public boolean isUserAction() {
        return isUserAction;
    }

    public void setUserAction(boolean isUserAction) {
        this.isUserAction = isUserAction;
    }

    private String getSelectedOption(Vector<JRadioButtonMenuItem> vector) {
        String value = null;
        if ((vector != null) && (vector.size() > 0)) {
            for (JRadioButtonMenuItem item : vector) {
                if (item.isSelected()) {
                    value = item.getText();
                    break;
                }
            }
        }
        return value;
    }

    public void gatherSimpleFilterValue() {
        String filterStr = null;
        boolean filterFlag = false;
        simpleFilterList.clear();

        if (s_WarTypeCheckBox.getModel().isSelected()) /* Warrant Type */
        {
            filterFlag = true;
            String type = this.getSelectedOption(warTypeOptionsVector);
            if (type != null) {
                filterStr = warTypeParaMap.get(type);
                if (!filterStr.endsWith("=")) // special process
                {
                    simpleFilterList.add(filterStr);
                }
            }
        }
        if (s_CBBCTypeCheckBox.getModel().isSelected()) /* CBBC Type */
        {
            filterFlag = true;
            String type = this.getSelectedOption(cbbcTypeOptionsVector);
            if (type != null) {
                filterStr = cbbcTypeParaMap.get(type);
                if (!filterStr.endsWith("=")) // special process
                {
                    simpleFilterList.add(filterStr);
                }
            }
        }
        if (s_IssuerCheckBox.getModel().isSelected()) /* Issuer */
        {
            filterFlag = true;
            if (issuerDilaog != null) {
                List<String> list = issuerDilaog.getSelectedIssuers();
                if ((list != null) && (list.size() > 0)) {
                    String issuerNameID = issuerNameFieldIdMap.get("" + ResManager.getLanguage());
                    filterStr = "";
                    int n = 0;
                    for (String issuerName : list) {
                        n++;
                        filterStr = filterStr + issuerNameID + "=" + issuerName;
                        if ((list.size() >= 2) && (n >= 1) && (n < list.size())) {
                            filterStr = filterStr + "|";
                        }
                    }
                    simpleFilterList.add(filterStr);
                }
            }
        }
        if (s_PerMoneynessCheckBox.getModel().isSelected()) /* PerMoneyness */
        {
            filterFlag = true;
            String perMoneyness = this.getSelectedOption(perMoneynessOptionsVector);
            filterStr = perMoneynessParaMap.get(perMoneyness);
            simpleFilterList.add(filterStr);
        }
        if (s_PerChgToCPCheckBox.getModel().isSelected()) /* PerChgToCallPrice */
        {
            filterFlag = true;
            String perChgToCP = this.getSelectedOption(perChgToCallPriceOptionsVector);
            filterStr = perChgToCPParaMap.get(perChgToCP);
            simpleFilterList.add(filterStr);
        }
        if (s_OutQtyCheckBox.getModel().isSelected()) /* OutQty */
        {
            filterFlag = true;
            String outQty = this.getSelectedOption(perOutQtyOptionsVector);
            filterStr = outQtyParaMap.get(outQty);
            simpleFilterList.add(filterStr);
        }
        if (s_AvailableTrDayCheckBox.getModel().isSelected()) /* Tr Day */
        {
            filterFlag = true;
            String availableTrDay = this.getSelectedOption(availableTrDayOptionsVector);
            filterStr = availableTrDayParaMap.get(availableTrDay);
            simpleFilterList.add(filterStr);
        }

        this.isFiltered = filterFlag;

        if (isFiltered) {
            s_FilterTitle.setText(hasFilterTxt);
            s_FilterTitle.setForeground(filteredColor);
        } else {
            s_FilterTitle.setText(unfilterTxt);
            s_FilterTitle.setForeground(normalColor);
        }

        // System.out.println("FilterList = " + simpleFilterList);
        if (isUserAction) {
            contentPanel.sendSortRequest();
        }
    }

    public void fileterByIssuer() {
        if (s_IssuerCheckBox.getModel().isSelected()) /* Issuer */
        {
            if (issuerDilaog != null) {
                List<String> list = issuerDilaog.getSelectedIssuers();
                if ((list != null) && (list.size() > 0)) {
                    String issuerNameID = issuerNameFieldIdMap.get("" + ResManager.getLanguage());
                    String filterStr = "";
                    int n = 0;
                    for (String issuerName : list) {
                        n++;
                        filterStr = filterStr + issuerNameID + "=" + issuerName;
                        if ((n > 1) && (n < list.size())) {
                            filterStr = filterStr + "|";
                        }
                    }
                    simpleFilterList.add(filterStr);
                    contentPanel.sendSortRequest();
                }
            }
        }
    }

    public void setDisplayAll() {
        if (currMode != FilterPanel.MODE_DISPLAY_ALL) {
            resetOtherStatus(displayAllBtn);
            displayAllBtn.setBaseFont(highlightBtnFont);
            displayAllBtn.setForeground(highlightColor);
            displayAllBtn.revalidate();

            isSimpleFilter = true;
            contentPanel.changeLayout(isSimpleFilter);
            changeCtrPanelLayout();
            changeLayout(isSimpleFilter);

            clearSimpleFilterCheckBox();
            advancedFilterPanel.clearAdvanceFilterCheckBox();
            simpleFilterList.clear();
            advancedFilterPanel.getFilterList().clear();

            currMode = FilterPanel.MODE_DISPLAY_ALL;
            currSelectedBtn = displayAllBtn;
        }
    }

    private void resetOtherStatus(IQLabel nextSelectedLabel) {
        if ((nextSelectedLabel != null) && (btnVector != null) && (btnVector.size() > 0)) {
            for (IQLabel lb : btnVector) {
                if (lb != nextSelectedLabel) {
                    lb.setBaseFont(normalBtnFont);
                    lb.setForeground(linkColor);
                    lb.revalidate();
                }
            }

            s_FilterTitle.setBaseFont(normalBtnFont);

            if (currSelectedBtn == displayStarBtn) {
                isDisplayStar = false;
                contentPanel.setStarMode(isDisplayStar);
            }
        }
    }

    // for war/cbbc "." operation
    public void changeViewType(int viewType) {
        IQLabel lb = null;
        if (viewType == 0) {
            lb = displayAllBtn;
            if (currMode != FilterPanel.MODE_DISPLAY_ALL) {
                // this.resetOtherStatus(lb);
                resetOtherStatus(lb);
                displayAllBtn.setBaseFont(highlightBtnFont);
                displayAllBtn.setForeground(highlightColor);
                displayAllBtn.revalidate();

                isSimpleFilter = true;
                contentPanel.changeLayout(isSimpleFilter);
                changeCtrPanelLayout();
                changeLayout(isSimpleFilter);

                clearSimpleFilterCheckBox();
                advancedFilterPanel.clearAdvanceFilterCheckBox();
                simpleFilterList.clear();
                advancedFilterPanel.getFilterList().clear();

                contentPanel.sendSortRequest();
                currMode = FilterPanel.MODE_DISPLAY_ALL;
                currSelectedBtn = lb;
            }
        } else if (viewType == 1) {
            lb = displayStarBtn;
            if (currMode != FilterPanel.MODE_DISPLAY_STAR) {
                // this.resetOtherStatus(lb);
                resetOtherStatus(lb);
                displayStarBtn.setBaseFont(highlightBtnFont);
                displayStarBtn.setForeground(highlightColor);
                displayStarBtn.revalidate();

                isSimpleFilter = true;
                contentPanel.changeLayout(isSimpleFilter);
                changeCtrPanelLayout();
                changeLayout(isSimpleFilter);

                clearSimpleFilterCheckBox();
                advancedFilterPanel.clearAdvanceFilterCheckBox();
                simpleFilterList.clear();
                advancedFilterPanel.getFilterList().clear();

                contentPanel.setCodeListTimerStatus(false);
                isDisplayStar = true;
                contentPanel.setStarMode(isDisplayStar);
                currMode = FilterPanel.MODE_DISPLAY_STAR;
                currSelectedBtn = lb;
            }
        }
    }

    class ViewLinkListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            if (currMode == FilterPanel.MODE_ADVANCE_FILTER) {
                FilterPanel.this.advancedFilterPanel.storeSession();
            }
            if (currMode == FilterPanel.MODE_SIMPLE_FILTER) {
                FilterPanel.this.storeSession();
            }
            Object obj = e.getSource();
            if (obj instanceof IQLabel) {
                IQLabel lb = (IQLabel) obj;
                if (lb == displayAllBtn) {
                    if (currMode != FilterPanel.MODE_DISPLAY_ALL) {
                        // this.resetOtherStatus(lb);
                        resetOtherStatus(lb);
                        displayAllBtn.setBaseFont(highlightBtnFont);
                        displayAllBtn.setForeground(highlightColor);
                        displayAllBtn.revalidate();

                        isSimpleFilter = true;
                        contentPanel.changeLayout(isSimpleFilter);
                        changeCtrPanelLayout();
                        changeLayout(isSimpleFilter);

                        clearSimpleFilterCheckBox();
                        advancedFilterPanel.clearAdvanceFilterCheckBox();
                        simpleFilterList.clear();
                        advancedFilterPanel.getFilterList().clear();

                        contentPanel.sendSortRequest();
                        currMode = FilterPanel.MODE_DISPLAY_ALL;
                        currSelectedBtn = lb;
                        FilterPanel.this.IQCheckBoxStates.clear();
                    }
                } else if (lb == displayStarBtn) {
                    if (currMode != FilterPanel.MODE_DISPLAY_STAR) {
                        // this.resetOtherStatus(lb);
                        resetOtherStatus(lb);
                        displayStarBtn.setBaseFont(highlightBtnFont);
                        displayStarBtn.setForeground(highlightColor);
                        displayStarBtn.revalidate();

                        isSimpleFilter = true;
                        contentPanel.changeLayout(isSimpleFilter);
                        changeCtrPanelLayout();
                        changeLayout(isSimpleFilter);

                        clearSimpleFilterCheckBox();
                        advancedFilterPanel.clearAdvanceFilterCheckBox();
                        simpleFilterList.clear();
                        advancedFilterPanel.getFilterList().clear();

                        contentPanel.setCodeListTimerStatus(false);
                        isDisplayStar = true;
                        contentPanel.setStarMode(isDisplayStar);
                        currMode = FilterPanel.MODE_DISPLAY_STAR;
                        currSelectedBtn = lb;
                    }
                } else if (lb == simpleFilterBtn) {
                    if (currMode != FilterPanel.MODE_SIMPLE_FILTER) {
                        // this.resetOtherStatus(lb);
                        resetOtherStatus(lb);
                        s_FilterTitle.setBaseFont(highlightBtnFont);
                        displayStarBtn.revalidate();

                        isSimpleFilter = true;
                        contentPanel.changeLayout(isSimpleFilter);
                        changeCtrPanelLayout();
                        changeLayout(isSimpleFilter);

                        clearSimpleFilterCheckBox();
                        advancedFilterPanel.clearAdvanceFilterCheckBox();
                        simpleFilterList.clear();
                        advancedFilterPanel.getFilterList().clear();

                        contentPanel.sendSortRequest();
                        currMode = FilterPanel.MODE_SIMPLE_FILTER;
                        currSelectedBtn = lb;
                        FilterPanel.this.restoreSession();
                    }
                } else if (lb == advanceFilterBtn) {
                    if (currMode != FilterPanel.MODE_ADVANCE_FILTER) {
                        // this.resetOtherStatus(lb);
                        resetOtherStatus(lb);
                        isHided = false;
                        hideFilterBtn.setText(hideFilterTxt);
                        isSimpleFilter = false;
                        contentPanel.changeLayout(isSimpleFilter);
                        changeCtrPanelLayout();
                        changeLayout(isSimpleFilter);

                        clearSimpleFilterCheckBox();
                        advancedFilterPanel.clearAdvanceFilterCheckBox();
                        simpleFilterList.clear();
                        advancedFilterPanel.getFilterList().clear();
                        FilterPanel.this.advancedFilterPanel.restoreSession();
                        contentPanel.sendSortRequest();
                        currMode = FilterPanel.MODE_ADVANCE_FILTER;
                        currSelectedBtn = lb;
                    }
                }
            }
        }

        @Override
        public void mouseEntered(MouseEvent e) {
            Object obj = e.getSource();
            if (obj instanceof IQLabel) {
                IQLabel lb = (IQLabel) obj;
                if (lb != currSelectedBtn) {
                    lb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                }
            }
        }

        @Override
        public void mouseExited(MouseEvent e) {
            Object obj = e.getSource();
            if (obj instanceof IQLabel) {
                IQLabel lb = (IQLabel) obj;
                lb.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
            }
        }
    }

    private void createIssuerDialog() {
        if (issuerDilaog == null) {
            Frame frame = IQPanel.findParentFrame(this);
            issuerDilaog = new IssuerDialog(frame, FilterPanel.this, s_IssuerCheckBox);
            if (contentPanel.isWarrant()) {
                issuerDilaog.setSelectedIssuers(cookieObj.getBaseWarIssuers());
            } else {
                issuerDilaog.setSelectedIssuers(cookieObj.getBaseCbbcIssuers());
            }
        }
    }

    class LinkLbListener extends MouseAdapter {
        private void popupIssuerDialog() {
            if (issuerDilaog == null) {
                createIssuerDialog();
            }

            ArrayList<JCheckBox> issuerBoxList = new ArrayList<JCheckBox>();
            if ((issuerSet != null) && (issuerSet.size() > 0)) {
                for (String issuerNameTxt : issuerSet) {
                    issuerBoxList.add(new JCheckBox(issuerNameTxt));
                }
            }
            issuerDilaog.setIssuerList(issuerBoxList);

            int x = (int) s_IssuerLabel.getLocationOnScreen().getX();
            int y = (int) s_IssuerLabel.getLocationOnScreen().getY() + s_IssuerLabel.getHeight();
            issuerDilaog.setLocation(x, y);
            issuerDilaog.setVisible(true);
        }

        @Override
        public void mouseClicked(MouseEvent e) {
            IQLabel lb = (IQLabel) e.getSource();
            if (lb == s_WarTypeLabel) {
                warTypePopupMenu.show(lb, 0, lb.getHeight());
            } else if (lb == s_CBBCTypeLabel) {
                cbbcTypePopupMenu.show(lb, 0, lb.getHeight());
            } else if (lb == s_IssuerLabel) {
                popupIssuerDialog();
            } else if (lb == s_PermoneynessLabel) {
                perMoneynessPopupMenu.show(lb, 0, lb.getHeight());
            } else if (lb == s_PerChgToCPLabel) {
                perChgToCPPopupMenu.show(lb, 0, lb.getHeight());
            } else if (lb == s_OutQtyLabel) {
                OutQtyPopupMenu.show(lb, 0, lb.getHeight());
            } else if (lb == s_AvailableTrDayLabel) {
                availableTrDayPopupMenu.show(lb, 0, lb.getHeight());
            }
        }

        @Override
        public void mouseEntered(MouseEvent e) {
            ((IQLabel) e.getSource()).setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        public void mouseExited(MouseEvent e) {
            ((IQLabel) e.getSource()).setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
        }
    }
}
