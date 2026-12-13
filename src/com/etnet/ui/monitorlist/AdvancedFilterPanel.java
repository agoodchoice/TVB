package com.etnet.ui.monitorlist;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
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
import javax.swing.DefaultComboBoxModel;
import javax.swing.Icon;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.BevelBorder;
import javax.swing.border.Border;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQCheckBox;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.cookie.MonitorListScreenCookieObj;

public class AdvancedFilterPanel extends JPanel {
    private IQLabel filterLabel;

    private IQCheckBox warTypeCB;
    private IQCheckBox cbbcTypeCB;
    private IQCheckBox issuerCB;
    private IQCheckBox moneynessCB;

    private IQCheckBox perMoneynessCB;
    private IQCheckBox perChgToCpCB;
    private IQCheckBox availabeleTrDayCB;
    private IQCheckBox perOutQtyCB;

    private IQCheckBox IVCB;
    private IQCheckBox perPremiumCB;
    private IQCheckBox outQtyCB;

    private IQComboBox warTypeComBox;
    private IQComboBox cbbcTypeComBox;
    private IQComboBox moneynessComBox;

    private IQTextField perMoneynessFromTF;
    private IQTextField perMoneynessToTF;

    private IQTextField perChgToCpFromTF;
    private IQTextField perChgToCpToTF;

    private IQTextField availabeleTrDayFromTF;
    private IQTextField availabeleTrDayToTF;

    private IQTextField perOutQtyFromTF;
    private IQTextField perOutQtyToTF;

    private IQTextField IVFromTF;
    private IQTextField IVToTF;

    private IQTextField perPremiumFromTF;
    private IQTextField perPremiumToTF;

    private IQTextField outQtyFromTF;
    private IQTextField outQtyToTF;

    private IQLabel perMoneynessToLB;
    private IQLabel perChgToCpToLB;
    private IQLabel perOutQtyToLB;
    private IQLabel availabeleTrDayToLB;
    private IQLabel IVToLB;
    private IQLabel perPremiumToLB;
    private IQLabel outQtyToLB;

    private Icon arrowIcon = ResManager.getIcon(StaticConst.ICON_LINK_ARROW_03);
    private IQLabel s_IssuerLabel;
    private IssuerDialog issuerDilaog;

    private IQLabel perMoneynessLb;
    private IQLabel perChgToCpLb;
    private IQLabel perOutQtyLb;
    private IQLabel availabeleTrDayLb;
    private IQLabel IVLb;
    private IQLabel perPremiumLb;
    private IQLabel outQtyLb;

    private Vector<String> warTypeOptions_en = new Vector<String>();
    private Vector<String> warTypeOptions_sc = new Vector<String>();
    private Vector<String> warTypeOptions_tc = new Vector<String>();

    private Vector<String> cbbcTypeOptions_en = new Vector<String>();
    private Vector<String> cbbcTypeOptions_sc = new Vector<String>();
    private Vector<String> cbbcTypeOptions_tc = new Vector<String>();

    private Vector<String> perMoneynessOptions_en = new Vector<String>();
    private Vector<String> perMoneynessOptions_sc = new Vector<String>();
    private Vector<String> perMoneynessOptions_tc = new Vector<String>();

    private Vector<String> issuerVector = new Vector<String>();

    private Map<String, String> warTypeParaMap = new HashMap<String, String>();
    private Map<String, String> cbbcTypeParaMap = new HashMap<String, String>();
    private Map<String, String> moneynessParaMap = new HashMap<String, String>();

    /* hint labels */
    private IQLabel perMoneynessHint;
    private IQLabel availabeleTrDayHint;
    private IQLabel perOutQtyHint;
    private IQLabel perChgToCpHint;

    private Border loweredBevelBorder = BorderFactory.createBevelBorder(BevelBorder.LOWERED);
    private Border bevelBorderRaise = BorderFactory.createRaisedBevelBorder();

    private IQButton searchBtn;
    private IQButton cancelBtn;
    private ButtonListener btnListener = new ButtonListener();
    private TextFieldFoucuListener textFieldFoucuListener = new TextFieldFoucuListener();
    private ComboBoxListener comboBoxListener = new ComboBoxListener();
    private FilterPanel filterPanel;
    private List<String> filterList = new ArrayList<String>();
    private ContentPanel contentPanel;

    private Map<String, String> issuerNameFieldIdMap;
    double autoResizeRatio = IQController.monitorRatio;

    public Map<String, String> getIssuerNameFieldIdMap() {
        return issuerNameFieldIdMap;
    }

    public void setIssuerNameFieldIdMap(Map<String, String> issuerNameFieldIdMap) {
        this.issuerNameFieldIdMap = issuerNameFieldIdMap;
    }

    private Set<String> issuerSet;

    public Set<String> getIssuerSet() {
        return issuerSet;
    }

    public void setIssuerSet(Set<String> issuerSet) {
        this.issuerSet = issuerSet;

        issuerVector.clear();
        if (issuerSet != null) {
            issuerVector.addAll(issuerSet);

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
    }

    public AdvancedFilterPanel(FilterPanel filterPanel, ContentPanel contentPanel) {
        this.filterPanel = filterPanel;
        this.contentPanel = contentPanel;
        this.dataInit();
        this.createGUI();
        this.setFont();
        this.setColor();
    }

    Vector<Boolean> IQCheckBoxStates = new Vector<Boolean>();

    public void storeSession() {
        IQCheckBoxStates.clear();
        for (int i = 0; i < this.getComponentCount(); i++) {
            if (this.getComponent(i) instanceof IQCheckBox) {
                IQCheckBoxStates.add(((IQCheckBox) this.getComponent(i)).getModel().isSelected());
            }
        }
    }

    public void restoreSession() {
        if (IQCheckBoxStates.size() == 0)
            return;
        int j = 0;
        for (int i = 0; i < this.getComponentCount(); i++) {
            if (this.getComponent(i) instanceof IQCheckBox) {
                ((IQCheckBox) this.getComponent(i)).setSelected(IQCheckBoxStates.get(j++));
            }
        }
        if (checkFilterField()) {
            filterPanel.setSearchingMsg();
            filterPanel.getWarPanel().sendSortRequest();
            MonitorListScreen.getCookieObj().writeCookie();
        }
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
        textKeyVector.add("IQ.All");
        textKeyVector.add("IQ.MoneynessIn");
        textKeyVector.add("IQ.MoneynessOut");
        filterStrVector.clear();
        fieldID = ResManager.getFieldID("PerMoneyness");
        filterStrVector.add(fieldID + "=" + "");
        filterStrVector.add(fieldID + ">=0");
        filterStrVector.add(fieldID + "<0");
        this.configLangAndParam(perMoneynessOptions_en, perMoneynessOptions_sc, perMoneynessOptions_tc, textKeyVector,
                                filterStrVector, moneynessParaMap);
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
        filterLabel = new IQLabel();

        perMoneynessHint = new IQLabel();
        availabeleTrDayHint = new IQLabel();
        perOutQtyHint = new IQLabel();
        perChgToCpHint = new IQLabel();

        warTypeCB = new IQCheckBox();
        cbbcTypeCB = new IQCheckBox();
        issuerCB = new IQCheckBox();
        moneynessCB = new IQCheckBox();

        perMoneynessCB = new IQCheckBox();
        perChgToCpCB = new IQCheckBox();
        perOutQtyCB = new IQCheckBox();
        availabeleTrDayCB = new IQCheckBox();

        IVCB = new IQCheckBox();
        perPremiumCB = new IQCheckBox();
        outQtyCB = new IQCheckBox();

        warTypeComBox = new IQComboBox(warTypeOptions_tc);
        cbbcTypeComBox = new IQComboBox(cbbcTypeOptions_tc);
        moneynessComBox = new IQComboBox(perMoneynessOptions_tc);

        issuerVector.clear();
        if (issuerSet != null) {
            issuerVector.addAll(issuerSet);
        }

        warTypeComBox.addItemListener(comboBoxListener);
        cbbcTypeComBox.addItemListener(comboBoxListener);
        moneynessComBox.addItemListener(comboBoxListener);

        perMoneynessFromTF = new IQTextField();
        perMoneynessToTF = new IQTextField();

        perChgToCpFromTF = new IQTextField();
        perChgToCpToTF = new IQTextField();

        availabeleTrDayFromTF = new IQTextField();
        availabeleTrDayToTF = new IQTextField();

        perOutQtyFromTF = new IQTextField();
        perOutQtyToTF = new IQTextField();

        IVFromTF = new IQTextField();
        IVToTF = new IQTextField();

        perPremiumFromTF = new IQTextField();
        perPremiumToTF = new IQTextField();

        outQtyFromTF = new IQTextField();
        outQtyToTF = new IQTextField();

        perMoneynessFromTF.setText("1");
        perMoneynessToTF.setText("2");
        perChgToCpFromTF.setText("1");
        perChgToCpToTF.setText("2");
        availabeleTrDayFromTF.setText("3");
        availabeleTrDayToTF.setText("4");
        perOutQtyFromTF.setText("5");
        perOutQtyToTF.setText("6");
        IVFromTF.setText("7");
        IVToTF.setText("8");
        perPremiumFromTF.setText("9");
        perPremiumToTF.setText("10");
        outQtyFromTF.setText("11");
        outQtyToTF.setText("12");

        perMoneynessFromTF.setBorder(loweredBevelBorder);
        perMoneynessToTF.setBorder(loweredBevelBorder);
        perChgToCpFromTF.setBorder(loweredBevelBorder);
        perChgToCpToTF.setBorder(loweredBevelBorder);
        availabeleTrDayFromTF.setBorder(loweredBevelBorder);
        availabeleTrDayToTF.setBorder(loweredBevelBorder);
        perOutQtyFromTF.setBorder(loweredBevelBorder);
        perOutQtyToTF.setBorder(loweredBevelBorder);
        IVFromTF.setBorder(loweredBevelBorder);
        IVToTF.setBorder(loweredBevelBorder);
        perPremiumFromTF.setBorder(loweredBevelBorder);
        perPremiumToTF.setBorder(loweredBevelBorder);
        outQtyFromTF.setBorder(loweredBevelBorder);
        outQtyToTF.setBorder(loweredBevelBorder);

        perMoneynessFromTF.addFocusListener(textFieldFoucuListener);
        perMoneynessToTF.addFocusListener(textFieldFoucuListener);
        perChgToCpFromTF.addFocusListener(textFieldFoucuListener);
        perChgToCpToTF.addFocusListener(textFieldFoucuListener);
        availabeleTrDayFromTF.addFocusListener(textFieldFoucuListener);
        availabeleTrDayToTF.addFocusListener(textFieldFoucuListener);
        perOutQtyFromTF.addFocusListener(textFieldFoucuListener);
        perOutQtyToTF.addFocusListener(textFieldFoucuListener);
        IVFromTF.addFocusListener(textFieldFoucuListener);
        IVToTF.addFocusListener(textFieldFoucuListener);
        perPremiumFromTF.addFocusListener(textFieldFoucuListener);
        perPremiumToTF.addFocusListener(textFieldFoucuListener);
        outQtyFromTF.addFocusListener(textFieldFoucuListener);
        outQtyToTF.addFocusListener(textFieldFoucuListener);

        perMoneynessToLB = new IQLabel();
        perChgToCpToLB = new IQLabel();
        perOutQtyToLB = new IQLabel();
        availabeleTrDayToLB = new IQLabel();
        IVToLB = new IQLabel();
        perPremiumToLB = new IQLabel();
        outQtyToLB = new IQLabel();
        perMoneynessToLB.setHorizontalAlignment(IQLabel.CENTER);
        perChgToCpToLB.setHorizontalAlignment(IQLabel.CENTER);
        perOutQtyToLB.setHorizontalAlignment(IQLabel.CENTER);
        availabeleTrDayToLB.setHorizontalAlignment(IQLabel.CENTER);
        IVToLB.setHorizontalAlignment(IQLabel.CENTER);
        perPremiumToLB.setHorizontalAlignment(IQLabel.CENTER);
        outQtyToLB.setHorizontalAlignment(IQLabel.CENTER);

        s_IssuerLabel = new IQLabel();
        s_IssuerLabel.setIcon(arrowIcon);
        s_IssuerLabel.setHorizontalTextPosition(IQButton.LEFT);
        s_IssuerLabel.addMouseListener(new MouseAdapter() {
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
                popupIssuerDialog();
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

        perMoneynessLb = new IQLabel();
        perChgToCpLb = new IQLabel();
        perOutQtyLb = new IQLabel();
        availabeleTrDayLb = new IQLabel();
        IVLb = new IQLabel();
        perPremiumLb = new IQLabel();
        outQtyLb = new IQLabel();

        searchBtn = new IQButton();
        searchBtn.setFocusPainted(false);
        searchBtn.setBorder(bevelBorderRaise);
        searchBtn.addActionListener(btnListener);

        cancelBtn = new IQButton();
        cancelBtn.setFocusPainted(false);
        cancelBtn.setBorder(bevelBorderRaise);
        cancelBtn.addActionListener(btnListener);

        this.createIssuerDialog();

        double H = 85D;
        double W = 890D;
//        double[] rowSize = { TableLayout.FILL, 22 *autoResizeRatio, 5 *autoResizeRatio, 22 *autoResizeRatio, 5 *autoResizeRatio,
//        		22 *autoResizeRatio, TableLayout.FILL };
        double[] rowSize = { TableLayout.FILL, 22 / H, 5 / H, 22 / H, 5 / H, 22 / H, TableLayout.FILL };
//        double[] colSize = { 5*autoResizeRatio, 45*autoResizeRatio, 25*autoResizeRatio, 82*autoResizeRatio, 15*autoResizeRatio, 
//        		25*autoResizeRatio, 90 *autoResizeRatio, 53 *autoResizeRatio, 20 *autoResizeRatio, 53 *autoResizeRatio, 
//        		8 *autoResizeRatio, 115 *autoResizeRatio,25*autoResizeRatio, 83 *autoResizeRatio, 53 *autoResizeRatio, 
//        		20 *autoResizeRatio, 53 *autoResizeRatio, TableLayout.FILL, 50 *autoResizeRatio, 10 *autoResizeRatio, 50 *autoResizeRatio, 5 *autoResizeRatio };
        double[] colSize = { 5, 45 / W, 25 / W, 82 / W, 15 / W, 25 / W, 90 / W, 53 / W, 20 / W, 53 / W, 8 / W, 115 / W,
                25 / W, 83 / W, 53 / W, 20 / W, 53 / W, TableLayout.FILL, 50 / W, 10 / W, 50 / W, 5 / W };
        this.setLayout(new TableLayout(new double[][] { colSize, rowSize, }));

        this.add(filterLabel, "1, 1");
        if (contentPanel.isWarrant()) {
            this.add(warTypeCB, "2, 1");
            this.add(moneynessCB, "2, 3");
            this.add(issuerCB, "2, 5");

            this.add(warTypeComBox, "3, 1");
            this.add(moneynessComBox, "3, 3");
            this.add(s_IssuerLabel, "3, 5");

            // ----------------> split 01

            this.add(perMoneynessCB, "5, 1");
            this.add(availabeleTrDayCB, "5, 3");
            this.add(perOutQtyCB, "5, 5");

            this.add(perMoneynessLb, "6, 1");
            this.add(availabeleTrDayLb, "6, 3");
            this.add(perOutQtyLb, "6, 5");

            this.add(perMoneynessFromTF, "7, 1");
            this.add(availabeleTrDayFromTF, "7, 3");
            this.add(perOutQtyFromTF, "7, 5");

            this.add(perMoneynessToLB, "8, 1");
            this.add(availabeleTrDayToLB, "8, 3");
            this.add(perOutQtyToLB, "8, 5");

            this.add(perMoneynessToTF, "9, 1");
            this.add(availabeleTrDayToTF, "9, 3");
            this.add(perOutQtyToTF, "9, 5");

            // warrant hints
            this.add(perMoneynessHint, "11, 1");
            this.add(availabeleTrDayHint, "11, 3");
            this.add(perOutQtyHint, "11, 5");

            // ----------------> split 02

            this.add(IVCB, "12, 1");
            this.add(perPremiumCB, "12, 3");
            this.add(outQtyCB, "12, 5");

            this.add(IVLb, "13, 1");
            this.add(perPremiumLb, "13, 3");
            this.add(outQtyLb, "13, 5");

            this.add(IVFromTF, "14, 1");
            this.add(perPremiumFromTF, "14, 3");
            this.add(outQtyFromTF, "14, 5");

            this.add(IVToLB, "15, 1");
            this.add(perPremiumToLB, "15, 3");
            this.add(outQtyToLB, "15, 5");

            this.add(IVToTF, "16, 1");
            this.add(perPremiumToTF, "16, 3");
            this.add(outQtyToTF, "16, 5");
        } else {
            this.add(cbbcTypeCB, "2, 1");
            this.add(issuerCB, "2, 3");

            this.add(cbbcTypeComBox, "3, 1");
            this.add(s_IssuerLabel, "3, 3");

            // ----------------> split 01

            this.add(perChgToCpCB, "5, 1");
            this.add(availabeleTrDayCB, "5, 3");
            this.add(perOutQtyCB, "5, 5");

            this.add(perChgToCpLb, "6, 1");
            this.add(availabeleTrDayLb, "6, 3");
            this.add(perOutQtyLb, "6, 5");

            this.add(perChgToCpFromTF, "7, 1");
            this.add(availabeleTrDayFromTF, "7, 3");
            this.add(perOutQtyFromTF, "7, 5");

            this.add(perChgToCpToLB, "8, 1");
            this.add(availabeleTrDayToLB, "8, 3");
            this.add(perOutQtyToLB, "8, 5");

            this.add(perChgToCpToTF, "9, 1");
            this.add(availabeleTrDayToTF, "9, 3");
            this.add(perOutQtyToTF, "9, 5");

            // cbbc hints
            this.add(perChgToCpHint, "11, 1");
            this.add(availabeleTrDayHint, "11, 3");
            this.add(perOutQtyHint, "11, 5");

            // ----------------> split 02

            this.add(perPremiumCB, "12, 1");
            this.add(outQtyCB, "12, 3");

            this.add(perPremiumLb, "13, 1");
            this.add(outQtyLb, "13, 3");

            this.add(perPremiumFromTF, "14, 1");
            this.add(outQtyFromTF, "14, 3");

            this.add(perPremiumToLB, "15, 1");
            this.add(outQtyToLB, "15, 3");

            this.add(perPremiumToTF, "16, 1");
            this.add(outQtyToTF, "16, 3");
        }
        this.add(searchBtn, "18, 5");
        this.add(cancelBtn, "20, 5");
        this.setBorder(BorderFactory.createLoweredBevelBorder());

        /* clear all TextField */
        // this.resetFilterValue();
        this.readCookie();

    }

    private void createIssuerDialog() {
        if (issuerDilaog == null) {
            Frame frame = IQPanel.findParentFrame(this);
            issuerDilaog = new IssuerDialog(frame, null, issuerCB);

            if (contentPanel.isWarrant()) {
                issuerDilaog.setSelectedIssuers(MonitorListScreen.getCookieObj().getAdvancedWarIssuers());
            } else {
                issuerDilaog.setSelectedIssuers(MonitorListScreen.getCookieObj().getAdvancedCbbcIssuers());
            }
        }
    }

    private void readCookie() {
        MonitorListScreenCookieObj cookieObj = MonitorListScreen.getCookieObj();

        comboBoxListener.setUserAction(false);
        if (contentPanel.isWarrant()) {
            warTypeComBox.setSelectedIndex(cookieObj.getAdvancedWarType());
            moneynessComBox.setSelectedIndex(cookieObj.getAdvancedWarMoneyness());

            perMoneynessFromTF.setText(cookieObj.getAdvancedWarPerMoneynessFrom());
            perMoneynessToTF.setText(cookieObj.getAdvancedWarPerMoneynessTo());

            availabeleTrDayFromTF.setText(cookieObj.getAdvancedWarAvailableTrDayFrom());
            availabeleTrDayToTF.setText(cookieObj.getAdvancedWarAvailableTrDayTo());

            perOutQtyFromTF.setText(cookieObj.getAdvancedWarPerOutQtyFrom());
            perOutQtyToTF.setText(cookieObj.getAdvancedWarPerOutQtyTo());

            IVFromTF.setText(cookieObj.getAdvancedWarPerIVFrom());
            IVToTF.setText(cookieObj.getAdvancedWarPerIVTo());

            perPremiumFromTF.setText(cookieObj.getAdvancedWarPerPremFrom());
            perPremiumToTF.setText(cookieObj.getAdvancedWarPerPremTo());

            outQtyFromTF.setText(cookieObj.getAdvancedWarOutQtyFrom());
            outQtyToTF.setText(cookieObj.getAdvancedWarOutQtyTo());
        } else {
            cbbcTypeComBox.setSelectedIndex(cookieObj.getAdvancedCbbcType());

            perChgToCpFromTF.setText(cookieObj.getAdvancedCbbcPerChgToCpFrom());
            perChgToCpToTF.setText(cookieObj.getAdvancedCbbcPerChgToCpTo());

            availabeleTrDayFromTF.setText(cookieObj.getAdvancedCbbcAvailableTrDayFrom());
            availabeleTrDayToTF.setText(cookieObj.getAdvancedCbbcAvailableTrDayTo());

            perOutQtyFromTF.setText(cookieObj.getAdvancedCbbcPerOutQtyFrom());
            perOutQtyToTF.setText(cookieObj.getAdvancedCbbcPerOutQtyTo());

            perPremiumFromTF.setText(cookieObj.getAdvancedCbbcPerPremFrom());
            perPremiumToTF.setText(cookieObj.getAdvancedCbbcPerPremTo());

            outQtyFromTF.setText(cookieObj.getAdvancedCbbcOutQtyFrom());
            outQtyToTF.setText(cookieObj.getAdvancedCbbcOutQtyTo());
        }
        comboBoxListener.setUserAction(true);
    }

    private void resetFilterValue() {
        comboBoxListener.setUserAction(false);
        warTypeComBox.setSelectedIndex(0);
        cbbcTypeComBox.setSelectedIndex(0);
        moneynessComBox.setSelectedIndex(0);
        comboBoxListener.setUserAction(true);

        perMoneynessFromTF.setText("");
        perMoneynessToTF.setText("");
        perChgToCpFromTF.setText("");
        perChgToCpToTF.setText("");
        availabeleTrDayFromTF.setText("");
        availabeleTrDayToTF.setText("");
        perOutQtyFromTF.setText("");
        perOutQtyToTF.setText("");
        IVFromTF.setText("");
        IVToTF.setText("");
        perPremiumFromTF.setText("");
        perPremiumToTF.setText("");
        outQtyFromTF.setText("");
        outQtyToTF.setText("");
    }

    public void clearAdvanceFilterCheckBox() {
        warTypeCB.setSelected(false);
        cbbcTypeCB.setSelected(false);
        issuerCB.setSelected(false);
        moneynessCB.setSelected(false);

        perMoneynessCB.setSelected(false);
        perChgToCpCB.setSelected(false);
        perOutQtyCB.setSelected(false);
        availabeleTrDayCB.setSelected(false);

        IVCB.setSelected(false);
        perPremiumCB.setSelected(false);
        outQtyCB.setSelected(false);
    }

    public List<String> getFilterList() {
        return filterList;
    }

    public void setFilterList(List<String> filterList) {
        this.filterList = filterList;
    }

    public void setColor() {
        Color quickFilterSearchBGColor = ResManager.getColor("QuickFilterSearchBGColor");
        Color linkTextColor = ResManager.getColor("MonitorListScreen.LinkTextColor");
        Color hintTextColor = ResManager.getColor("MonitorListScreen.HintTextColor");
        Color buttonBgColor = ResManager.getColor("MonitorListScreen.ButtonBgColor");
        Color buttonFgColor = ResManager.getColor("MonitorListScreen.ButtonFgColor");

        this.setBackground(quickFilterSearchBGColor);
        warTypeCB.setBackground(quickFilterSearchBGColor);
        cbbcTypeCB.setBackground(quickFilterSearchBGColor);
        issuerCB.setBackground(quickFilterSearchBGColor);
        moneynessCB.setBackground(quickFilterSearchBGColor);

        perMoneynessCB.setBackground(quickFilterSearchBGColor);
        perChgToCpCB.setBackground(quickFilterSearchBGColor);
        perOutQtyCB.setBackground(quickFilterSearchBGColor);
        availabeleTrDayCB.setBackground(quickFilterSearchBGColor);

        IVCB.setBackground(quickFilterSearchBGColor);
        perPremiumCB.setBackground(quickFilterSearchBGColor);
        outQtyCB.setBackground(quickFilterSearchBGColor);

        s_IssuerLabel.setForeground(linkTextColor);
        perMoneynessLb.setForeground(linkTextColor);
        perChgToCpLb.setForeground(linkTextColor);
        perOutQtyLb.setForeground(linkTextColor);
        availabeleTrDayLb.setForeground(linkTextColor);
        IVLb.setForeground(linkTextColor);
        perPremiumLb.setForeground(linkTextColor);
        outQtyLb.setForeground(linkTextColor);

        perMoneynessToLB.setForeground(linkTextColor);
        perChgToCpToLB.setForeground(linkTextColor);
        perOutQtyToLB.setForeground(linkTextColor);
        availabeleTrDayToLB.setForeground(linkTextColor);
        IVToLB.setForeground(linkTextColor);
        perPremiumToLB.setForeground(linkTextColor);
        outQtyToLB.setForeground(linkTextColor);

        perMoneynessHint.setForeground(hintTextColor);
        perChgToCpHint.setForeground(hintTextColor);
        availabeleTrDayHint.setForeground(hintTextColor);
        perOutQtyHint.setForeground(hintTextColor);

        searchBtn.setBackground(buttonBgColor);
        searchBtn.setForeground(buttonFgColor);
        cancelBtn.setBackground(buttonBgColor);
        cancelBtn.setForeground(buttonFgColor);

        if (issuerDilaog != null) {
            issuerDilaog.setColor();
        }

        this.setIcon();
    }

    private void setIcon() {
        arrowIcon = ResManager.getIcon(StaticConst.ICON_LINK_ARROW_03);
        s_IssuerLabel.setIcon(arrowIcon);
    }

    public void setText() {
        filterLabel.setText(ResManager.getText("MonitorListScreen.FilterTitle"));
        s_IssuerLabel.setText(ResManager.getText("MonitorListScreen.FilterIssuer"));
        perMoneynessLb.setText(ResManager.getText("MonitorListScreen.FilterPerMoneyness"));
        perChgToCpLb.setText(ResManager.getText("MonitorListScreen.FilterPerChgToCP"));
        perOutQtyLb.setText(ResManager.getText("MonitorListScreen.FilterPerOutQty"));
        availabeleTrDayLb.setText(ResManager.getText("MonitorListScreen.FilterAvailableTrDay"));
        IVLb.setText(ResManager.getText("MonitorListScreen.FilterPerIV"));
        perPremiumLb.setText(ResManager.getText("MonitorListScreen.FilterPerPremium"));
        outQtyLb.setText(ResManager.getText("MonitorListScreen.FilterOutQtyWithUnit"));

        String toTxt = ResManager.getText("MonitorListScreen.To");
        perMoneynessToLB.setText(toTxt);
        perChgToCpToLB.setText(toTxt);
        perOutQtyToLB.setText(toTxt);
        availabeleTrDayToLB.setText(toTxt);
        IVToLB.setText(toTxt);
        perPremiumToLB.setText(toTxt);
        outQtyToLB.setText(toTxt);

        this.setTextForComboBox(warTypeComBox, warTypeOptions_en, warTypeOptions_sc, warTypeOptions_tc);
        this.setTextForComboBox(cbbcTypeComBox, cbbcTypeOptions_en, cbbcTypeOptions_sc, cbbcTypeOptions_tc);
        this
                .setTextForComboBox(moneynessComBox, perMoneynessOptions_en, perMoneynessOptions_sc,
                                    perMoneynessOptions_tc);

        perMoneynessHint.setText(ResManager.getText("MonitorListScreen.FilterHint_PerMoneyness"));
        perChgToCpHint.setText(ResManager.getText("MonitorListScreen.FilterHint_PerChgToCP"));
        availabeleTrDayHint.setText(ResManager.getText("MonitorListScreen.FilterHint_AvailabeleTrDay"));
        perOutQtyHint.setText(ResManager.getText("MonitorListScreen.FilterHint_PerOutQty"));

        searchBtn.setText(ResManager.getText("MonitorListScreen.SearchBtn"));
        cancelBtn.setText(ResManager.getText("MonitorListScreen.CancelBtn"));

        if (this.issuerDilaog != null) {
            this.issuerDilaog.setText();
        }
    }

    private void setTextForComboBox(IQComboBox comboBox, Vector<String> enVector, Vector<String> scVector,
            Vector<String> tcVector) {
        Vector<String> nameVector = null;
        int selectedIdx = comboBox.getSelectedIndex();
        int lang = ResManager.getLanguage();
        switch (lang) {
        case ResManager.ENG:
            nameVector = enVector;
            break;
        case ResManager.SC:
            nameVector = scVector;
            break;
        case ResManager.TC:
            nameVector = tcVector;
            break;
        default:
            nameVector = tcVector;
            break;
        }
        comboBox.setModel(new DefaultComboBoxModel(nameVector));
        comboBox.setSelectedIndex(selectedIdx);
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("FilterNameFont");
        Font valueFont = ResManager.getFont("FilterValueont");

        perMoneynessHint.setBaseFont(nameFont);
        perChgToCpHint.setBaseFont(nameFont);
        availabeleTrDayHint.setBaseFont(nameFont);
        perOutQtyHint.setBaseFont(nameFont);

        filterLabel.setBaseFont(nameFont);
        warTypeCB.setBaseFont(nameFont);
        cbbcTypeCB.setBaseFont(nameFont);

        warTypeComBox.setBaseFont(nameFont);
        cbbcTypeComBox.setBaseFont(nameFont);
        s_IssuerLabel.setBaseFont(nameFont);
        moneynessComBox.setBaseFont(nameFont);

        perMoneynessLb.setBaseFont(nameFont);
        perChgToCpLb.setBaseFont(nameFont);
        perOutQtyLb.setBaseFont(nameFont);
        availabeleTrDayLb.setBaseFont(nameFont);

        IVLb.setBaseFont(nameFont);
        perPremiumLb.setBaseFont(nameFont);
        outQtyLb.setBaseFont(nameFont);

        perMoneynessToLB.setBaseFont(nameFont);
        perChgToCpToLB.setBaseFont(nameFont);
        perOutQtyToLB.setBaseFont(nameFont);
        availabeleTrDayToLB.setBaseFont(nameFont);
        IVToLB.setBaseFont(nameFont);
        perPremiumToLB.setBaseFont(nameFont);
        outQtyToLB.setBaseFont(nameFont);

        perMoneynessFromTF.setBaseFont(valueFont);
        perMoneynessToTF.setBaseFont(valueFont);
        perChgToCpFromTF.setBaseFont(valueFont);
        perChgToCpToTF.setBaseFont(valueFont);
        availabeleTrDayFromTF.setBaseFont(valueFont);
        availabeleTrDayToTF.setBaseFont(valueFont);
        perOutQtyFromTF.setBaseFont(valueFont);
        perOutQtyToTF.setBaseFont(valueFont);
        IVFromTF.setBaseFont(valueFont);
        IVToTF.setBaseFont(valueFont);
        perPremiumFromTF.setBaseFont(valueFont);
        perPremiumToTF.setBaseFont(valueFont);
        outQtyFromTF.setBaseFont(valueFont);
        outQtyToTF.setBaseFont(valueFont);

        searchBtn.setBaseFont(nameFont);
        cancelBtn.setBaseFont(nameFont);

        if (this.issuerDilaog != null) {
            this.issuerDilaog.setFont();
        }
    }

    /**
     * Check all advanced filter field whether valid.
     * 
     * @return if valid will return true
     */
    public boolean checkFilterField() {
        filterList.clear();
        String filterStr = null;
        String fieldID = null;

        if (warTypeCB.getModel().isSelected()) {
            if (warTypeComBox.getSelectedIndex() != 0) {
                String type = (String) (warTypeComBox.getSelectedItem());
                filterStr = warTypeParaMap.get(type);
                if ((filterStr != null) && (filterStr.trim().equalsIgnoreCase("") == false)) {
                    filterList.add(filterStr);
                }
            }

            MonitorListScreen.getCookieObj().setAdvancedWarType(warTypeComBox.getSelectedIndex());
        }
        if (cbbcTypeCB.getModel().isSelected()) {
            if (cbbcTypeComBox.getSelectedIndex() != 0) {
                String type = (String) (cbbcTypeComBox.getSelectedItem());
                filterStr = cbbcTypeParaMap.get(type);
                if ((filterStr != null) && (filterStr.trim().equalsIgnoreCase("") == false)) {
                    filterList.add(filterStr);
                }
            }

            MonitorListScreen.getCookieObj().setAdvancedCbbcType(cbbcTypeComBox.getSelectedIndex());
        }
        if (issuerCB.getModel().isSelected()) {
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
                    filterList.add(filterStr);
                }
            }
        }
        if (moneynessCB.getModel().isSelected()) {
            if (moneynessComBox.getSelectedIndex() != 0) {
                String moneyness = (String) (moneynessComBox.getSelectedItem());
                filterStr = moneynessParaMap.get(moneyness);
                if ((filterStr != null) && (filterStr.trim().equalsIgnoreCase("") == false)) {
                    filterList.add(filterStr);
                }
            }

            MonitorListScreen.getCookieObj().setAdvancedWarMoneyness(moneynessComBox.getSelectedIndex());
        }
        if (perMoneynessCB.getModel().isSelected()) {
            String from = perMoneynessFromTF.getText();
            String to = perMoneynessToTF.getText();
            fieldID = ResManager.getFieldID("PerMoneyness");
            this.fillFilterParam(filterList, from, to, fieldID);

            MonitorListScreen.getCookieObj().setAdvancedWarPerMoneynessFrom(from);
            MonitorListScreen.getCookieObj().setAdvancedWarPerMoneynessTo(to);
        }
        if (perChgToCpCB.getModel().isSelected()) {
            String from = perChgToCpFromTF.getText();
            String to = perChgToCpToTF.getText();
            fieldID = ResManager.getFieldID("PerChgToCallPrice");
            this.fillFilterParam(filterList, from, to, fieldID);

            MonitorListScreen.getCookieObj().setAdvancedCbbcPerChgToCpFrom(from);
            MonitorListScreen.getCookieObj().setAdvancedCbbcPerChgToCpTo(to);
        }
        if (availabeleTrDayCB.getModel().isSelected()) {
            String from = availabeleTrDayFromTF.getText();
            String to = availabeleTrDayToTF.getText();
            fieldID = ResManager.getFieldID("availableTradingDay");
            this.fillFilterParam(filterList, from, to, fieldID);

            if (contentPanel.isWarrant()) {
                MonitorListScreen.getCookieObj().setAdvancedWarAvailableTrDayFrom(from);
                MonitorListScreen.getCookieObj().setAdvancedWarAvailableTrDayTo(to);
            } else {
                MonitorListScreen.getCookieObj().setAdvancedCbbcAvailableTrDayFrom(from);
                MonitorListScreen.getCookieObj().setAdvancedCbbcAvailableTrDayTo(to);
            }
        }
        if (perOutQtyCB.getModel().isSelected()) {
            String from = perOutQtyFromTF.getText();
            String to = perOutQtyToTF.getText();
            fieldID = ResManager.getFieldID("perOutstandingQuantity");
            this.fillFilterParam(filterList, from, to, fieldID);

            if (contentPanel.isWarrant()) {
                MonitorListScreen.getCookieObj().setAdvancedWarPerOutQtyFrom(from);
                MonitorListScreen.getCookieObj().setAdvancedWarPerOutQtyTo(to);
            } else {
                MonitorListScreen.getCookieObj().setAdvancedCbbcPerOutQtyFrom(from);
                MonitorListScreen.getCookieObj().setAdvancedCbbcPerOutQtyTo(to);
            }
        }
        if (IVCB.getModel().isSelected()) {
            String from = IVFromTF.getText();
            String to = IVToTF.getText();
            fieldID = ResManager.getFieldID("perIV");
            this.fillFilterParam(filterList, from, to, fieldID);

            MonitorListScreen.getCookieObj().setAdvancedWarPerIVFrom(from);
            MonitorListScreen.getCookieObj().setAdvancedWarPerIVTo(to);
        }
        if (perPremiumCB.getModel().isSelected()) {
            String from = perPremiumFromTF.getText();
            String to = perPremiumToTF.getText();
            fieldID = ResManager.getFieldID("perPremium");
            this.fillFilterParam(filterList, from, to, fieldID);

            if (contentPanel.isWarrant()) {
                MonitorListScreen.getCookieObj().setAdvancedWarPerPremFrom(from);
                MonitorListScreen.getCookieObj().setAdvancedWarPerPremTo(to);
            } else {
                MonitorListScreen.getCookieObj().setAdvancedCbbcPerPremFrom(from);
                MonitorListScreen.getCookieObj().setAdvancedCbbcPerPremTo(to);
            }
        }
        if (outQtyCB.getModel().isSelected()) {
            String from = outQtyFromTF.getText();
            String to = outQtyToTF.getText();
            Double fromValue = this.formatM(from);
            Double toValue = this.formatM(to);
            String from2 = (fromValue == null) ? "" : fromValue.toString();
            String to2 = (toValue == null) ? "" : toValue.toString();
            fieldID = ResManager.getFieldID("outstandingQuantity");
            this.fillFilterParam(filterList, from2, to2, fieldID);

            if (contentPanel.isWarrant()) {
                MonitorListScreen.getCookieObj().setAdvancedWarOutQtyFrom(from);
                MonitorListScreen.getCookieObj().setAdvancedWarOutQtyTo(to);
            } else {
                MonitorListScreen.getCookieObj().setAdvancedCbbcOutQtyFrom(from);
                MonitorListScreen.getCookieObj().setAdvancedCbbcOutQtyTo(to);
            }
        }
        return true;
    }

    private List<String> fillFilterParam(List<String> filterList, String from, String to, String fieldID) {
        String fromFilterStr = null;
        String toFilterStr = null;
        String filterStr = null;

        if ((from != null) && (!from.trim().equals(""))) {
            fromFilterStr = fieldID + ">=" + from;
            filterStr = fromFilterStr;
        }
        if ((to != null) && (!to.trim().equals(""))) {
            toFilterStr = fieldID + "<=" + to;
            filterStr = (filterStr == null) ? toFilterStr : (filterStr + "&" + toFilterStr);
        }

        if (filterStr != null) {
            filterList.add(filterStr);
        }
        return filterList;
    }

    private Double formatM(String value) {
        Double result = null;
        if ((value != null) && (!value.trim().equals(""))) {
            try {
                result = Double.parseDouble(value);
                result = result * 1000000;
            } catch (NumberFormatException e) {
                result = null;
            }
        }
        return result;
    }

    class ButtonListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            Object obj = e.getSource();
            if (obj == searchBtn) {
                if (checkFilterField()) {
                    filterPanel.setSearchingMsg();
                    filterPanel.getWarPanel().sendSortRequest();

                    MonitorListScreen.getCookieObj().writeCookie();
                }
            } else if (obj == cancelBtn) {
                clearAdvanceFilterCheckBox();
                resetFilterValue();
            }
        }
    }

    class TextFieldFoucuListener extends FocusAdapter {
        @Override
        public void focusGained(FocusEvent e) {
            ((JTextField) e.getSource()).selectAll();
        }
    }

    class ComboBoxListener implements ItemListener {
        private boolean isUserAction = true;

        public boolean isUserAction() {
            return isUserAction;
        }

        public void setUserAction(boolean isUserAction) {
            this.isUserAction = isUserAction;
        }

        public void itemStateChanged(ItemEvent e) {
            Object obj = e.getSource();
            if (e.getStateChange() == ItemEvent.SELECTED) {
                if (isUserAction) {
                    if (obj == warTypeComBox) {
                        warTypeCB.setSelected(true);
                    } else if (obj == cbbcTypeComBox) {
                        cbbcTypeCB.setSelected(true);
                    } else if (obj == moneynessComBox) {
                        moneynessCB.setSelected(true);
                    }
                }
            }
        }
    }
}
