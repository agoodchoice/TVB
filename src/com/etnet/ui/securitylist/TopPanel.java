package com.etnet.ui.securitylist;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.BevelBorder;
import javax.swing.border.Border;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQAbstractTabPanel;
import com.etnet.ui.componets.IQCheckBox;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQDividLineTabbedPane;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.sector.bean.CodeAndNamePair;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.KeyIgnorDocument;
import com.etnet.ui.util.SectorConst;

public class TopPanel extends JPanel {
    SecurityListScreen screen;

    private String stockListType = "";

    public TopPanel(SecurityListScreen screen) {
        if (screen.getFunctionViewID() == IQClient.SECURITY_LIST_ID) {
            stockListType = SecurityListScreen.STOCK_LIST;
        } else {
            stockListType = SecurityListScreen.ASHARE_STOCK_LIST;
        }
        this.screen = screen;
        createGUI();
        this.dataInit();
    }

    IQLabel securityIndexTextLabel;
    IQTextField securityCodeTextField = new IQTextField();
    IQLabel securityTypeTextLabel;
    IQCheckBox stockCheckBox = new IQCheckBox();
    IQComboBox industryIndexComboBox = new IQComboBox();
    private IQAbstractTabPanel tabPanel = new IQDividLineTabbedPane();

    Color bgColor = new Color(50, 153, 204);
    Font largeWordFont = ResManager.getFont("SecurityListScreen.TopPanel.largeWordFont");
    Font wordFont = ResManager.getFont("SecurityListScreen.TopPanel.wordFont");
    Color whiteColor = Color.WHITE;
    Color blackColor = Color.BLACK;
    Color greyColor = new Color(150, 150, 150);

    String preString = "";
    String sessionIndustryCode = "";
    String sessionSearchString = "";
    int oldSelectedIdx;

    private void createGUI() {
        securityIndexTextLabel = createTextLabel("", SwingConstants.CENTER, whiteColor, largeWordFont);
        securityTypeTextLabel = createTextLabel("test:", SwingConstants.RIGHT, whiteColor, wordFont);

        securityCodeTextField.setBorder(BorderFactory.createBevelBorder(BevelBorder.LOWERED));
        securityCodeTextField.setDocument(new KeyIgnorDocument(ResManager.getIgnorKeys(IQClient.SECURITY_LIST_ID)));
        securityTypeTextLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        double width = 890d;
        double height = 40d;
        double[][] size = {
                { 110 / width, 20 / width, 80 / width, 2 / width, 120 / width, 10 / width, 163 / width, 2 / width,
                        150 / width, TableLayout.FILL }, { 5 / height, TableLayout.FILL, 5 / height } };
        if (stockListType == SecurityListScreen.ASHARE_STOCK_LIST) {
            size = new double[][] {
                    { 110 / width, 20 / width, 80 / width, 2 / width, 120 / width, 10 / width, 243 / width, 2 / width,
                            150 / width, TableLayout.FILL }, { 5 / height, TableLayout.FILL, 5 / height } };
        }
        this.setLayout(new TableLayout(size));
        this.setBackground(bgColor);
        this.add(securityIndexTextLabel, "0,1");

        this.add(securityTypeTextLabel, "2,1");
        this.add(securityCodeTextField, "4,1");
        this.add(industryIndexComboBox, "6,1");

        // SH stock and SZ stock Tab
        tabPanel.addTab(ResManager.getText("SectorScreen.SH_Stock"));
        tabPanel.addTab(ResManager.getText("SectorScreen.SZ_Stock"));
        if (!AccessRightController.getInstance().isHaveSHShareAccessRight()) {
            tabPanel.setDisableIndex(0);
        }
        if (!AccessRightController.getInstance().isHaveSZShareAccessRight()) {
            tabPanel.setDisableIndex(1);
        }
        tabPanel.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                changeTabListener(tabPanel.getSelectedIndex());
            }
        });
        if (stockListType.equals(SecurityListScreen.ASHARE_STOCK_LIST)) {
            this.add(tabPanel, "8,1");
        }

        securityCodeTextField.setText(preString);

        securityCodeTextField.setHorizontalAlignment(SwingConstants.LEFT);

        securityCodeTextField.setForeground(greyColor);
        industryIndexComboBox.setForeground(blackColor);

        securityCodeTextField.setFont(wordFont);

        industryIndexComboBox.setFont(wordFont);
        industryIndexComboBox.setBackground(whiteColor);

        industryIndexComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    CodeAndNamePair selectItem = (CodeAndNamePair) industryIndexComboBox.getSelectedItem();
                    industryCode = (String) selectItem.getCode();
                    if (industryCode != null && !industryCode.equals("-1")) {
                        screen.setScrollBarToTop();
                        sessionIndustryCode = (String) industryCode;
                        stockCheckBox.setSelected(true);
                        refreshFilterTypeList();
                    } else {
                        industryCode = "";
                        sessionIndustryCode = "";
                    }
                    screen.query(queryStr, getFilterTypeList(), industryCode, tabPanel.getSelectedIndex());
                }
            }
        });

        securityCodeTextField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() != KeyEvent.VK_UP && e.getKeyCode() != KeyEvent.VK_LEFT
                        && e.getKeyCode() != KeyEvent.VK_DOWN && e.getKeyCode() != KeyEvent.VK_RIGHT) {
                    screen.setScrollBarToTop();
                    sessionSearchString = securityCodeTextField.getText();
                    queryStr = sessionSearchString.toUpperCase().trim();
                    screen.query(queryStr, getFilterTypeList(), industryCode, tabPanel.getSelectedIndex());
                }
            }

            // Edited by kenneth, For Security List highlight
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                case KeyEvent.VK_UP:
                    screen.keyCodeUp(true);
                    break;
                case KeyEvent.VK_LEFT:
                    screen.keyCodeUp(true);
                    break;
                case KeyEvent.VK_DOWN:
                    screen.keyCodeUp(false);
                    break;
                case KeyEvent.VK_RIGHT:
                    screen.keyCodeUp(false);
                    break;
                case KeyEvent.VK_ENTER:
                    screen.linkToSingleQuotion();
                    break;
                default:
                    break;
                }
                securityCodeTextField.setForeground(blackColor);
            }
            // End Edited
        });

        securityCodeTextField.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                securityCodeTextField.setText("");
                sessionSearchString = "";
            }
        });

        securityCodeTextField.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) {
            }

            public void focusLost(FocusEvent e) {
                if (securityCodeTextField.getText().trim().equals(""))
                    clearQuery();
            }
        });
    }

    private void changeTabListener(int selectIndex) {
        if (selectIndex == SectorConst.TAB_SZ_STOCK) {
            clearQuery();
            refreshComboxData(SectorConst.COMBOX_SZ_STOCK);
            // industryIndexComboBox.setSelectedIndex(0);
        } else {
            clearQuery();
            refreshComboxData(SectorConst.COMBOX_SH_STOCK);
            // industryIndexComboBox.setSelectedIndex(0);
        }
        screen.query(queryStr, getFilterTypeList(), industryCode, selectIndex);
    }

    public void indusrtyComboboxFocus() {
        industryIndexComboBox.requestFocusInWindow();
    }

    private ArrayList<Integer> filterTypeList = new ArrayList<Integer>();
    private List<String> industryCodeList = null;
    private List<String> szIndustryCodeList = null;
    List<CodeAndNamePair> industryNameList = new ArrayList<CodeAndNamePair>();
    List<CodeAndNamePair> szIndustryNameList = new ArrayList<CodeAndNamePair>();
    String industryCode = "";
    boolean dataInitDone = false;

    public void dataInit() {
        if (!dataInitDone) {
            if (stockListType.equals(SecurityListScreen.STOCK_LIST)) {
                industryCodeList = Util.getIndustryCodeList();
            } else {
                industryCodeList = StaticDataController.getSHShareIndustryCodes();
                szIndustryCodeList = StaticDataController.getSZShareIndustryCodes();
                Collections.sort(industryCodeList);
                Collections.sort(szIndustryCodeList);
            }
            dataInitDone = true;
        }
    }

    private void buildIndustryComboBoxModel() {
        String code = null;
        CodeAndNamePair codeAndNamePair = null;
        String industryName = null;
        if (industryCodeList != null) {
            industryNameList.clear();
            for (int i = 0; i < industryCodeList.size(); i++) {
                code = industryCodeList.get(i);
                if (stockListType.equals(SecurityListScreen.STOCK_LIST)) {
                    industryName = Util.getIndustryName(code);
                } else {
                    industryName = StaticDataController.getAShareIndustryName(code, ResManager.getLanguage());
                }
                codeAndNamePair = new CodeAndNamePair(code, industryName);
                industryNameList.add(codeAndNamePair);
            }
        }
        if (szIndustryCodeList != null) {
            szIndustryNameList.clear();
            for (int i = 0; i < szIndustryCodeList.size(); i++) {
                code = szIndustryCodeList.get(i);
                industryName = StaticDataController.getAShareIndustryName(code, ResManager.getLanguage());
                codeAndNamePair = new CodeAndNamePair(code, industryName);
                szIndustryNameList.add(codeAndNamePair);
            }
        }
        Vector<CodeAndNamePair> industryIndexNameList = new Vector<CodeAndNamePair>();
        industryIndexNameList.add(new CodeAndNamePair("-1", ResManager.getText("SecurityListScreen.All")));
        if (tabPanel.getSelectedIndex() == SectorConst.TAB_SZ_STOCK) {
            industryIndexNameList.addAll(szIndustryNameList);
        } else {
            industryIndexNameList.addAll(industryNameList);
        }

        final DefaultComboBoxModel industryModel = new DefaultComboBoxModel(industryIndexNameList);
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                industryIndexComboBox.setModel(industryModel);
                for (int i = 0; i < industryIndexComboBox.getItemCount(); i++) {
                    CodeAndNamePair itemAt = (CodeAndNamePair) industryIndexComboBox.getItemAt(i);
                    if (itemAt.getCode().equals(sessionIndustryCode)) {
                        industryIndexComboBox.setSelectedItem(itemAt);
                        break;
                    }
                }
                if (!stockListType.equals(SecurityListScreen.STOCK_LIST)) {
                    if (!AccessRightController.getInstance().isHaveSHShareAccessRight()) {
                        tabPanel.setSelectedIndex(1);
                    }
                }
            }
        });
    }

    public IQLabel createTextLabel(String text, int alignment, Color fg, Font font) {
        IQLabel result = new IQLabel(text, alignment);
        result.setForeground(fg);
        result.setFont(font);
        return result;
    }

    String queryStr;

    private void refreshFilterTypeList() {
        filterTypeList.clear();
        if (stockCheckBox.isSelected()) {
            addDetailTypeToList(TYPE_STOCK, filterTypeList);
        }
    }

    private static final int TYPE_STOCK = 0;

    private void addDetailTypeToList(int type, List<Integer> list) {
        switch (type) {
        case TYPE_STOCK: {
            list.add(DataLoadScreen.SEC_TYPE_STOCK);
            if (stockListType.equals(SecurityListScreen.STOCK_LIST)) {
                list.add(DataLoadScreen.SEC_TYPE_ADR);
            }
            return;
        }
        }
    }

    public boolean isStockType(int type) {
        return (type == DataLoadScreen.SEC_TYPE_STOCK || type == DataLoadScreen.SEC_TYPE_ADR);
    }

    public void clearQuery() {
        securityCodeTextField.setText(preString);
        securityCodeTextField.setForeground(greyColor);
        queryStr = "";
        sessionSearchString = "";
    }

    public String getQueryStr() {
        return queryStr;
    }

    public List<Integer> getFilterTypeList() {
        if (stockCheckBox.isSelected()) {
            return filterTypeList;
        } else {
            return null;
        }
    }

    public String getIndustryCode() {
        return industryCode;
    }

    public IQAbstractTabPanel getTabPanel() {
        return tabPanel;
    }

    public void setColor() {
        Color titleTextColor = ResManager.getColor("TitleTextColor");
        Color titleBarBGColor = ResManager.getColor("TitleBarBGColor");
        if (stockListType == SecurityListScreen.ASHARE_STOCK_LIST) {
            titleBarBGColor = ResManager.getColor("AShareTitleBarBGColor");
        }
        this.setBackground(titleBarBGColor);
        Border border_01 = BorderFactory.createMatteBorder(0, 0, 1, 0, Color.WHITE);
        Border border_02 = BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(163, 163, 163));
        Border border_03 = BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(213, 211, 215));
        Border compoundBorder = BorderFactory.createCompoundBorder(border_02, border_01);
        this.setBorder(BorderFactory.createCompoundBorder(border_03, compoundBorder));

        securityIndexTextLabel.setForeground(titleTextColor);
        securityTypeTextLabel.setForeground(titleTextColor);
        industryIndexComboBox.setForeground(blackColor);

        tabPanel.setBackground(null);
        tabPanel.setTabSelectedTextColor(Color.YELLOW);
        tabPanel.setTabUnSelectedTextColor(Color.WHITE);
        tabPanel.setLineColor(Color.white);
    }

    public void setText() {
        preString = ResManager.getText("SecurityListScreen.HintTxt");
        if (sessionSearchString != null && !sessionSearchString.equals("")) {
            securityCodeTextField.setText(sessionSearchString);
        } else {
            securityCodeTextField.setText(preString);
        }
        if (stockListType.equals(SecurityListScreen.STOCK_LIST)) {
            securityIndexTextLabel.setText(ResManager.getText("SecurityListScreen.TitleTxt"));
        } else {
            securityIndexTextLabel.setText(ResManager.getText("SecurityListScreen.AShareTitleTxt"));
        }
        securityTypeTextLabel.setText(ResManager.getText("SecurityListScreen.FilterLabel"));

        tabPanel.clearData();
        tabPanel.addTab(ResManager.getText("SectorScreen.SH_Stock"));
        tabPanel.addTab(ResManager.getText("SectorScreen.SZ_Stock"));

        this.buildIndustryComboBoxModel();
    }

    public void setFont() {
        Font titleBarBigFont = ResManager.getFont("TitleBarBigFont");
        Font titleBarSmallFont = ResManager.getFont("TitleBarSmallFont");
        Font titleBarTextFont = ResManager.getFont("TitleBarTextFont");
        securityIndexTextLabel.setBaseFont(titleBarBigFont);
        securityCodeTextField.setBaseFont(titleBarTextFont);
        securityTypeTextLabel.setBaseFont(titleBarSmallFont);
        industryIndexComboBox.setBaseFont(titleBarSmallFont);

        tabPanel.setFont();
        tabPanel.setTabSelectedTextFont(ResManager.getFont("ShHkSectorScreen.SH_HK_OverviewSelectedTypeFont"));
        tabPanel.setBaseFont(ResManager.getFont("ShHkSectorScreen.SH_HK_OverviewFont"));
    }

    public void refreshComboxData(int stockType) {
        oldSelectedIdx = industryIndexComboBox.getSelectedIndex();
        if (oldSelectedIdx < 0) {
            oldSelectedIdx = 0;
        }
        Vector<CodeAndNamePair> pageIndustryNameList = new Vector<CodeAndNamePair>();
        pageIndustryNameList.add(new CodeAndNamePair("-1", ResManager.getText("SecurityListScreen.All")));
        if (stockType == SectorConst.COMBOX_SH_STOCK) {
            pageIndustryNameList.addAll(industryNameList);
        } else if (stockType == SectorConst.COMBOX_SZ_STOCK) {
            pageIndustryNameList.addAll(szIndustryNameList);
        }
        DefaultComboBoxModel industryComboBoxModel = new DefaultComboBoxModel(pageIndustryNameList);
        industryIndexComboBox.setModel(industryComboBoxModel);
        if (oldSelectedIdx < industryIndexComboBox.getItemCount()) {
            industryIndexComboBox.setSelectedIndex(oldSelectedIdx);
        } else {
            industryIndexComboBox.setSelectedIndex(0);
        }
    }

    public void changeTypeShOrSz() {
        if (tabPanel.isDisableIndex(SectorConst.TAB_SH_STOCK) || tabPanel.isDisableIndex(SectorConst.TAB_SZ_STOCK)) {
            return;
        }

        tabPanel.setSelectedIndex((tabPanel.getSelectedIndex() + 1) % 2);
        changeTabListener(tabPanel.getSelectedIndex());
    }
}
