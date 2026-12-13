package com.etnet.ui.sector;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.UnResizableTableLayout;

import java.applet.Applet;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Vector;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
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
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.sector.screen.ShHkSectorScreen;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.HandCursorMouseListener;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQAbstractTabPanel;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQDividLineTabbedPane;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQLegend;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.monitorlist.CodeSearchJPanel;
import com.etnet.ui.sector.bean.CodeAndNamePair;
import com.etnet.ui.sector.bean.IndustryInfo;
import com.etnet.ui.singlequote.bean.SecurityInfo;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.KeyIgnorDocument;
import com.etnet.ui.util.SectorConst;

public class IndustryConstituentsPanel extends InnerPanel implements OutterPanel {
    Font titleBarSmallFont = null;

    Font highlightFont = null;
    Font panelHighlightFont = null;
    private Color highLightFgColor;
    private Color linkFgColor;

    private boolean isIndustryPage = true;
    private boolean isTop5Page = false;
    boolean isChinaStock = false;

    JPanel top5OutstandingPanel = new JPanel(); // Today Loser Industry(%lose)
    IQLabel gainerTitle;
    IQLabel losterTitle;

    private final int TOPCount = 5; // there are top 5 average price for
    // industries
    private JPanel[] panel4Gainer;
    private IQLabel[] gainerName;
    private String[] gainerIndustryCode;
    private IQLabel[] gainerLeftBrace;
    private IQLabel[] gainerRightBrace;
    private IQLabel[] gainerValue;

    private JPanel[] panel4Loster;
    private IQLabel[] losterName;
    private String[] losterIndustryCode;
    private IQLabel[] losterLeftBrace;
    private IQLabel[] losterRightBrace;
    private IQLabel[] losterValue;

    Color bgColor = null;

    Vector<String> fieldIds = new Vector<String>();

    JPanel topPanel = new JPanel();
    boolean isUserAction = true;
    IQComboBox industryComboBox = new IQComboBox();
    DefaultComboBoxModel industryComboBoxModel;
    IQTextField stockCodeTextField = new IQTextField();

    IQButton topLoseFiveOverviewLinkBtn = new IQButton();
    IQButton industryOverviewBtn = new IQButton();
    public IQLabel allStockLinkLb = new IQLabel();
    IQLabel chinaStockLinkLb = new IQLabel();
    IQLabel splitLabel = new IQLabel();
    public IQLabel currSelectedSecTypeLb = allStockLinkLb;

    public IQLabel allSzStockLinkLb = new IQLabel();
    IQLabel szHkStockLinkLb = new IQLabel();
    IQLabel splitLabel2 = new IQLabel();
    IQLabel splitLabel3 = new IQLabel();

    IQLabel industryTextLabel = new IQLabel();
    IQLabel codeTextLabel = new IQLabel();
    public IndustryTablePanel industryTablePanel;
    public SortTablePanel sortTablePanel;

    private static JLayeredPane layeredPane;
    private static RootPaneContainer topContainer;
    public CodeSearchJPanel cdSearchJPanel;

    IndustryTablePanel4Top5 industryTablePanel4Top5;

    public static String INDUSTRY_CONSTITUENT = "industry_constituent";
    public static String INDUSTRY_CONSTITUENT_ASHARE = "industry_constituent_ashare";
    private String industryConsType = INDUSTRY_CONSTITUENT;

    private IQLabel shhkTypeCLegend;
    private IQLabel shhkTypeELegend;
    private IQLabel splitLbl1;
    private IQLabel shhkTypeCElbl;
    private JPanel legendPnl;
    private TableLayout mainLayout = null;
    private JPanel topRightPanel = new JPanel();
    private IQAbstractTabPanel tabPanel = new IQDividLineTabbedPane();
    private TableLayout topLayout = null;
    private TableLayout rightLayout = null;
    double autoResizeRatio = IQController.monitorRatio;
    

    public IndustryConstituentsPanel(Screen screen) {
        this.screen = screen;
        if (screen instanceof ShHkSectorScreen) {
            industryConsType = INDUSTRY_CONSTITUENT_ASHARE;
        }
        createGUI();
    }

    /**
     * init panel
     */
    public void createGUI() {
        sortTablePanel = new SortTablePanel(industryConsType, this);
        industryTablePanel = new IndustryTablePanel(IndustryTablePanel.CommonType, industryConsType);

        industryTablePanel4Top5 = new IndustryTablePanel4Top5(industryConsType);

        shhkTypeCLegend = new IQLabel();
        shhkTypeELegend = new IQLabel();
        shhkTypeCElbl = new IQLabel();
        splitLbl1 = new IQLabel();
        splitLbl1.setHorizontalAlignment(SwingConstants.CENTER);
        legendPnl = new JPanel();

        double width_legend = 213d;
        double[][] legendPnlSize = {
                { 15 * autoResizeRatio, 8 * autoResizeRatio, 15 * autoResizeRatio, 2* autoResizeRatio,150*autoResizeRatio,
                         }, { UnResizableTableLayout.FILL,7*autoResizeRatio } };
        //        double[][] legendPnlSize = {
        //                { 11 / width_legend, 8 / width_legend, 11 / width_legend, 2 / width_legend, UnResizableTableLayout.FILL },
        //                { UnResizableTableLayout.FILL } };
        legendPnl.setLayout(new UnResizableTableLayout(legendPnlSize));
        legendPnl.add(shhkTypeCLegend, "0,0");
        legendPnl.add(splitLbl1, "1,0,1,1");
        legendPnl.add(shhkTypeELegend, "2,0");
        legendPnl.add(shhkTypeCElbl, "4,0,4,1");
//        shhkTypeCElbl.setBorder(BorderFactory.createLineBorder(Color.RED));

        /* CodeSearchJPanel */
        cdSearchJPanel = new CodeSearchJPanel(screen, false);
        cdSearchJPanel.getCurrSelectedTab().setVisible(true);

        stockCodeTextField.setBorder(BorderFactory.createBevelBorder(BevelBorder.LOWERED));
        stockCodeTextField.setDocument(new KeyIgnorDocument(ResManager.getIgnorKeys(IQClient.SECTOR_ID2)));
        InputMap inputMap = stockCodeTextField.getInputMap(WHEN_FOCUSED);
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "null");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "null");

        industryTablePanel.setOutterPanel(this);
        this.industryTablePanel4Top5.setOutterPanel(this);
        sortTablePanel.setOutterPanel(this);
        if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
            sortTablePanel.setReqNo("15");
        } else {
            sortTablePanel.setReqNo("2");
        }

        KeyStroke ks_space = KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0);
        stockCodeTextField.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_space, "space");
        stockCodeTextField.getActionMap().put("space", new SpaceAction());
      
        
        industryComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    if (isUserAction) {
                        int index = industryComboBox.getSelectedIndex();
                        if (index == 0) {
                            if (!isIndustryPage)
                                changeToIndustryPage(false);
                        } else if (index == 1) { // Added by Rocky
                            // Change to Today outstanding industries
                            if (!isTop5Page)
                                changeToTop5Page();
                        } else {
                            CodeAndNamePair selectedItem = (CodeAndNamePair) industryComboBox.getSelectedItem();
                            String industryCode = selectedItem.getCode();
                            sortTablePanel.setReqNo("15");
                            if (currSelectedSecTypeLb == allSzStockLinkLb || currSelectedSecTypeLb == szHkStockLinkLb) {
                                sortTablePanel.setReqNo("17");
                            }
                            if (!industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
                                sortTablePanel.setReqNo("2");
                            }
                            changeToCodePage(industryCode);
                        }
                    }
                    if (industryConsType.equals(INDUSTRY_CONSTITUENT)) {
                        stockCodeTextField.setText("");
                    }
                }
            }
        });

        stockCodeTextField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                topContainer = getTopContainer(screen);

                if (topContainer == null) {
                    return;
                }
                layeredPane = topContainer.getLayeredPane();
                Point p = ResManager.getRBPoint(topContainer, screen);
                if (layeredPane != null) {
                    // if input is stock, no code search
                    if (isNum(stockCodeTextField.getText())) {
                        setCodeSearchVisible(false);
                        return;
                    }

                    int topHeight = 0;
                    if (screen instanceof SectorScreen) {
                        topHeight = ((SectorScreen) screen).getTopPanel().getHeight();
                    } else {
                        topHeight = ((ShHkSectorScreen) screen).getTopPanel().getHeight();
                    }
                    int x = (int) p.getX() - getWidth() + stockCodeTextField.getX() - 5;
                    int y = stockCodeTextField.getY() + stockCodeTextField.getHeight() + topHeight + 5;
                    cdSearchJPanel.getCurrSelectedTab().renderer.tableRatio = autoResizeRatio;
//                    cdSearchJPanel.setBounds(x, y, (int) ((getWidth() / 2.4)), (int) ((IQClient.HEIGHT / 3.0D * ((TableLayout) getLayout()).ratio)));
//                    cdSearchJPanel.setBounds(x, y, (int)(370*((TableLayout) getLayout()).ratio), (int)(230*((TableLayout)getLayout()).ratio));
//                    if (autoResizeRatio == 1){
                    	cdSearchJPanel.setBounds(x, y, (int)(370*autoResizeRatio), (int)(230*autoResizeRatio));                    	
//                    }else{
//                    	cdSearchJPanel.setBounds(x,y,(int)(330*autoResizeRatio),(int)(168*autoResizeRatio));
//                    }
                    	
                    cdSearchJPanel.getCurrSelectedTab().highlightRow = 0;
                    cdSearchJPanel.getCurrSelectedTab().setTableInfocus(false);
                    layeredPane.add(cdSearchJPanel, JLayeredPane.POPUP_LAYER, 0);
                }

                stockCodeTextField.requestFocusInWindow();

                switch (e.getKeyCode()) {
                case KeyEvent.VK_ENTER:
                case KeyEvent.VK_ESCAPE:
                    setCodeSearchVisible(false);
                    stockCodeTextField.setText("");
                    break;
                case KeyEvent.VK_DOWN:
                    cdSearchJPanel.getCurrSelectedTab().setTableInfocus(true);
                    cdSearchJPanel.getCurrSelectedTab().getCodeSearchTable().requestFocusInWindow();
                    break;
                case KeyEvent.VK_SPACE:
                    break;
                case KeyEvent.VK_PAGE_DOWN:
                    cdSearchJPanel.getCurrSelectedTab().setCurrPage(0);
                    break;
                case KeyEvent.VK_PAGE_UP:
                    cdSearchJPanel.getCurrSelectedTab().setCurrPage(1);
                    break;
                case KeyEvent.VK_UP:
                    cdSearchJPanel.getCurrSelectedTab().setCurrPage(1);
                    break;
                default:
                    setCodeSearchVisible(true);
                    break;
                }
                if ("".equals(stockCodeTextField.getText()))
                    setCodeSearchVisible(false);
            }
        });

        Document doc = stockCodeTextField.getDocument();
        doc.addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) {
            }

            public void insertUpdate(DocumentEvent e) {
                if (!"".equals(stockCodeTextField.getText()) && stockCodeTextField.getText() != null) {
                    if (isNum(stockCodeTextField.getText()))
                        return;
                    cdSearchJPanel.query(stockCodeTextField.getText().toUpperCase(), screen.getCode());
                }
            }

            public void removeUpdate(DocumentEvent e) {
                if (!"".equals(stockCodeTextField.getText()) && stockCodeTextField.getText() != null) {
                    if (isNum(stockCodeTextField.getText()))
                        return;
                    cdSearchJPanel.query(stockCodeTextField.getText().toUpperCase(), screen.getCode());
                }
            }
        });

        stockCodeTextField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String stockCode = stockCodeTextField.getText().trim();
                if (!stockCode.equals("")) {
                    stockCodeTextListener(stockCode);
                }
            }
        });

        panel4Gainer = new JPanel[TOPCount];
        gainerName = new IQLabel[TOPCount];
        gainerIndustryCode = new String[TOPCount];
        gainerLeftBrace = new IQLabel[TOPCount];
        gainerRightBrace = new IQLabel[TOPCount];
        gainerValue = new IQLabel[TOPCount];

        panel4Loster = new JPanel[TOPCount];
        losterName = new IQLabel[TOPCount];
        losterIndustryCode = new String[TOPCount];
        losterLeftBrace = new IQLabel[TOPCount];
        losterRightBrace = new IQLabel[TOPCount];
        losterValue = new IQLabel[TOPCount];

        // SH stock and SZ stock Tab
        tabPanel.clearData();
        tabPanel.setAlign(IQAbstractTabPanel.CENTER_ALIGNMENT);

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
                tabPanelActionListener();
            }
        });

        this.industryAndCodeInit();

        double width = 780d;
        double height = 33d;
        double[] colSize = { 5 * autoResizeRatio, 240 * autoResizeRatio, 8 * autoResizeRatio,37 * autoResizeRatio,
                 53 * autoResizeRatio, 3 * autoResizeRatio, 1 * autoResizeRatio, UnResizableTableLayout.FILL};
                

//        double[] colSize = { 5 * autoResizeRatio, 240 * autoResizeRatio, 15 * autoResizeRatio, 40 * autoResizeRatio,
//                60 * autoResizeRatio, 1 * autoResizeRatio, 1 * autoResizeRatio, UnResizableTableLayout.FILL };
//                double[] colSize = { 5 / width, 240 / width, 15 / width, 40 / width, 60 / width, 1 / width, 1 / width,
//                        UnResizableTableLayout.FILL };
        if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
            if (ResManager.getLanguage() == ResManager.ENG) {
                colSize = new double[] { 5 * autoResizeRatio, 240 * autoResizeRatio, 8 * autoResizeRatio,
                        37 * autoResizeRatio, 53 * autoResizeRatio, 3 * autoResizeRatio, 145 * autoResizeRatio,
                        UnResizableTableLayout.FILL };
                //                colSize = new double[] { 5 / width, 240 / width, 8 / width, 37 / width, 53 / width, 3 / width,
                //                        145 / width, UnResizableTableLayout.FILL };
            } else {

                colSize = new double[] { 5 * autoResizeRatio, 255 * autoResizeRatio, 8 * autoResizeRatio,
                        37 * autoResizeRatio, 53 * autoResizeRatio, 3 * autoResizeRatio, 100 * autoResizeRatio,
                        UnResizableTableLayout.FILL };

                //                colSize = new double[] { 5 / width, 240 / width, 8 / width, 37 / width, 53 / width, 3 / width,
                //                        100 / width, UnResizableTableLayout.FILL };
            }
        }
        double[] rowSize = { 5 * autoResizeRatio, UnResizableTableLayout.FILL, 5 * autoResizeRatio };
        //        double[] rowSize = { 5 / height, UnResizableTableLayout.FILL, 5 / height };
        double[][] topSize = { colSize, rowSize };

        topPanel.removeAll();
        if (topLayout == null) {
            topLayout = new UnResizableTableLayout(topSize);
        }
        topPanel.setLayout(topLayout);
        topPanel.add(industryComboBox, "1,1");
        topPanel.add(codeTextLabel, "3,1");
        topPanel.add(stockCodeTextField, "4,1");

        if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
            topPanel.add(tabPanel, "6,1");
        }
        topPanel.add(topRightPanel, "7,1");
//        topRightPanel.setBorder(BorderFactory.createLineBorder(Color.RED));
        
        topRightPanel.setAlignmentX(IQAbstractTabPanel.RIGHT_ALIGNMENT);

        this.layoutGUI4TopPanel();
        this.layoutGUI4Top5();
        this.plotLayout();

        HandCursorMouseListener listener = new HandCursorMouseListener() {

            public void mouseEntered(MouseEvent e) {
                IQLabel lb = (IQLabel) e.getSource();
                if (lb != currSelectedSecTypeLb) {
                    if (!isTop5Page) {
                        lb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    }
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                IQLabel lb = (IQLabel) e.getSource();
                lb.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
            }

            public void mouseClicked(MouseEvent e) {
                // module has not been changed.
                if (isIndustryPage) {
                    changeToTop5Page();
                } else if (!isTop5Page) {
                    IQLabel lb = (IQLabel) e.getSource();
                    if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
                        if (lb != currSelectedSecTypeLb) {
                            currSelectedSecTypeLb = lb;
                            boolean isFilterEanble = false;
                            if (currSelectedSecTypeLb == chinaStockLinkLb) {
                                isChinaStock = true;
                                isFilterEanble = true;
                            }
                            if (currSelectedSecTypeLb == szHkStockLinkLb) {
                                isFilterEanble = true;
                            }
                            // judge right
                            if (!AccessRightController.getInstance().isHaveSHShareAccessRight()
                                    && (lb == allStockLinkLb || lb == chinaStockLinkLb)) {
                                return;
                            }
                            if (!AccessRightController.getInstance().isHaveSZShareAccessRight()
                                    && (lb == allSzStockLinkLb || lb == szHkStockLinkLb)) {
                                return;
                            }

                            if (currSelectedSecTypeLb == allSzStockLinkLb || currSelectedSecTypeLb == szHkStockLinkLb) {
                                refreshComboxData(SectorConst.COMBOX_SZ_STOCK);
                                if (industryComboBox.getSelectedIndex() == 0) {
                                    changeToIndustryPage(false);
                                    return;
                                }
                                CodeAndNamePair selectedItem = (CodeAndNamePair) industryComboBox.getSelectedItem();
                                String industryCode = selectedItem.getCode();
                                if (industryCode != null) {
                                    sortTablePanel.setQueryStr(industryCode);
                                    sortTablePanel.setReqNo("17");
                                }
                                if (tabPanel.getSelectedIndex() == 0) {
                                    tabPanel.setSelectedIndex(1);
                                }

                                shhkTypeCElbl.setText(ResManager.getText("ShHkSectorScreen.StockType_SZShare_Comment"));
                                sortTablePanel.setTableColumnLength(0);
                            } else {
                                refreshComboxData(SectorConst.COMBOX_SH_STOCK);
                                if (industryComboBox.getSelectedIndex() == 0) {
                                    changeToIndustryPage(false);
                                    return;
                                }
                                CodeAndNamePair selectedItem = (CodeAndNamePair) industryComboBox.getSelectedItem();
                                String industryCode = selectedItem.getCode();
                                if (industryCode != null) {
                                    sortTablePanel.setQueryStr(industryCode);
                                    sortTablePanel.setReqNo("15");
                                }
                                if (tabPanel.getSelectedIndex() == 1) {
                                    tabPanel.setSelectedIndex(0);
                                }
                                shhkTypeCElbl.setText(ResManager.getText("ShHkSectorScreen.StockType_AShare_Comment"));
                                //                                sortTablePanel.setTableColumnLength(118);
                                sortTablePanel.setTableColumnLength((int) (118 * autoResizeRatio));
                            }
                            changeToCodePage(isFilterEanble);
                        }
                    } else {
                        if (lb != currSelectedSecTypeLb) {
                            currSelectedSecTypeLb = lb;
                            boolean isFilterEanble = false;
                            if (currSelectedSecTypeLb == chinaStockLinkLb) {
                                isChinaStock = true;
                                isFilterEanble = true;
                            }
                            changeToCodePage(isFilterEanble);
                        }
                    }
                    lb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                }
            }
        };// end of HandCursorMouseListener

        industryOverviewBtn.setMargin(new Insets(0, 0, 0, 0));
        industryOverviewBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                changeToIndustryPage(true);
            }
        });
        topLoseFiveOverviewLinkBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (isTop5Page) {
                    changeToIndustryPage(true);
                } else if (isIndustryPage) {
                    changeToTop5Page();
                } else {
                    IQButton lb = (IQButton) e.getSource();
                    if (lb == topLoseFiveOverviewLinkBtn) {
                        changeToIndustryPage(true);
                    }
                }
            }
        });
        if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
            topLoseFiveOverviewLinkBtn.setMargin(new Insets(0, 0, 0, 0));
        }
        // industryOverviewLinkLb.addMouseListener(listener);
        allStockLinkLb.addMouseListener(listener);
        chinaStockLinkLb.addMouseListener(listener);

        allSzStockLinkLb.addMouseListener(listener);
        szHkStockLinkLb.addMouseListener(listener);

        gainerTitle.addMouseListener(listener);
        losterTitle.addMouseListener(listener);

        // set label Enable
        if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
            if (!AccessRightController.getInstance().isHaveSHShareAccessRight()) {
                allStockLinkLb.setEnabled(false);
                chinaStockLinkLb.setEnabled(false);
            }
            if (!AccessRightController.getInstance().isHaveSZShareAccessRight()) {
                allSzStockLinkLb.setEnabled(false);
                szHkStockLinkLb.setEnabled(false);
            }
        }
    }

    private void stockCodeTextListener(String stockCode) {
        if (Util.validateCode(stockCode) || StaticDataController.isAShareCode(stockCode)) {
            filterStockByCode(stockCode);
        } else {
            SecurityInfo secInfo = cdSearchJPanel.getCurrSelectedTab().getSecurityInfo();
            if (secInfo != null) {
                filterStockByCode(secInfo.getCode());
            }
            getStockCodeTextField().setText("");
            setCodeSearchVisible(false);
            getStockCodeTextField().requestFocus();

        }

        setCodeSearchVisible(false);
        stockCodeTextField.setText("");
    }

    private void filterStockByCode(String stockCode) {
        if (!StaticDataController.isAShareCode(stockCode)) {
            stockCode = Util.codeTrim(stockCode);
        }

        String industryCode = null;
        if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
            stockCode = Util.formatAShareCode(stockCode);
            industryCode = StaticDataController.getAShareIndustryCode(stockCode);
        } else {
            industryCode = Util.getCodeIndustry(stockCode);
        }
        if (industryCode != null && !industryCode.equals("")) {
            if (StaticDataController.isSHShareCode(stockCode)) {
                refreshComboxData(SectorConst.COMBOX_SH_STOCK);
                setShForCurrentLabel();
            } else if (StaticDataController.isSZShareCode(stockCode)) {
                refreshComboxData(SectorConst.COMBOX_SZ_STOCK);
                setSzForCurrentLabel();
            }

            String industryName = "";
            if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
                industryName = StaticDataController.getAShareIndustryName(industryCode, ResManager.getLanguage());
            } else {
                industryName = Util.getIndustryName(industryCode);
            }
            CodeAndNamePair itemAt = null;
            for (int i = 0; i < industryComboBox.getItemCount(); i++) {
                itemAt = (CodeAndNamePair) industryComboBox.getItemAt(i);
                if (itemAt.getName().equals(industryName)) {
                    industryComboBox.setSelectedItem(itemAt);

                    // add by silva
                    sortTablePanel.setReqNo("15");
                    if (currSelectedSecTypeLb == allSzStockLinkLb || currSelectedSecTypeLb == szHkStockLinkLb) {
                        sortTablePanel.setReqNo("17");
                    }
                    if (!industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
                        sortTablePanel.setReqNo("2");
                    }
                    changeToCodePage(industryCode);
                    break;
                }
            }
            sortTablePanel.setHighlightCode(stockCode);
            sortTablePanel.repaint();
        }
    }

    private void tabPanelActionListener() {
        int selectedIndex = tabPanel.getSelectedIndex();

        if (selectedIndex == SectorConst.TAB_SZ_STOCK) {
            shhkTypeCElbl.setText(ResManager.getText("ShHkSectorScreen.StockType_SZShare_Comment"));
        } else {
            shhkTypeCElbl.setText(ResManager.getText("ShHkSectorScreen.StockType_AShare_Comment"));
        }
        industryTablePanel.industryTable.getTableHeader().validate();

        industryTablePanel.cleanDataByFirstIn();
        industryTablePanel4Top5.tablePanel4UpChange.cleanDataByFirstIn();
        industryTablePanel4Top5.tablePanel4DownChange.cleanDataByFirstIn();
        if (this.isIndustryPage) { // Industry overview
            stockCodeTextField.setText("");
            if (selectedIndex == SectorConst.TAB_SZ_STOCK) {
                refreshComboxData(SectorConst.COMBOX_SZ_STOCK);
                industryTablePanel.setSzStock(true);
                industryTablePanel.setActive();
            } else {
                refreshComboxData(SectorConst.COMBOX_SH_STOCK);
                industryTablePanel.setSzStock(false);
                industryTablePanel.setActive();
            }
        } else if (this.isTop5Page) { // Top5 up and down of Industry overview
            stockCodeTextField.setText("");
            if (selectedIndex == SectorConst.TAB_SZ_STOCK) {
                refreshComboxData(SectorConst.COMBOX_SZ_STOCK);
                industryTablePanel4Top5.tablePanel4UpChange.setSzStock(true);
                industryTablePanel4Top5.tablePanel4DownChange.setSzStock(true);
                industryTablePanel4Top5.setActive();
            } else {
                refreshComboxData(SectorConst.COMBOX_SH_STOCK);
                industryTablePanel4Top5.tablePanel4UpChange.setSzStock(false);
                industryTablePanel4Top5.tablePanel4DownChange.setSzStock(false);
                industryTablePanel4Top5.setActive();
            }
        }
    }

    public void refreshComboxData(int stockType) {
        oldSelectedIdx = industryComboBox.getSelectedIndex();
        if (oldSelectedIdx < 0) {
            oldSelectedIdx = 0;
        }
        Vector<CodeAndNamePair> pageIndustryNameList = new Vector<CodeAndNamePair>();
        pageIndustryNameList.add(new CodeAndNamePair("0", ResManager.getText("SectorScreen.AllIndustries")));
        pageIndustryNameList.add(new CodeAndNamePair("1", ResManager
                .getText("SectorScreen.TodayIndustriesOutsandingNew")));

        // 1 is SH ,2 is SZ,3 is SH link ,4 is SZ link
        if (stockType == SectorConst.COMBOX_SH_STOCK) {
            if (currSelectedSecTypeLb == szHkStockLinkLb || currSelectedSecTypeLb == allSzStockLinkLb) {
                currSelectedSecTypeLb = allStockLinkLb;
            }
            pageIndustryNameList.addAll(industryNameList);
        } else if (stockType == SectorConst.COMBOX_SZ_STOCK) {
            if (currSelectedSecTypeLb == chinaStockLinkLb || currSelectedSecTypeLb == allStockLinkLb) {
                currSelectedSecTypeLb = allSzStockLinkLb;
            }
            pageIndustryNameList.addAll(szIndustryNameList);
        } else if (stockType == SectorConst.COMBOX_LINK_SH_STOCK) {
            pageIndustryNameList.addAll(industryNameList);
        } else if (stockType == SectorConst.COMBOX_LINK_SZ_STOCK) {
            pageIndustryNameList.addAll(szIndustryNameList);
        }

        industryComboBoxModel = new DefaultComboBoxModel(pageIndustryNameList);
        industryComboBox.setModel(industryComboBoxModel);
        isUserAction = false;
        if (oldSelectedIdx < industryComboBox.getItemCount()) {
            industryComboBox.setSelectedIndex(oldSelectedIdx);
        } else {
            industryComboBox.setSelectedIndex(0);
        }
        isUserAction = true;
    }

    private void activePanel() {
        sortTablePanel.setActive(false);
        industryTablePanel.setActive(false, false);
        industryTablePanel4Top5.setActive(false, false);
        boolean selectSzStock = false;
        if (tabPanel.getSelectedIndex() == SectorConst.TAB_SZ_STOCK) {
            selectSzStock = true;
        }

        if (this.isIndustryPage) { // Industry overview
            industryTablePanel.setActive(true, selectSzStock);
        } else if (this.isTop5Page) { // Top5 up and down of Industry overview
            industryTablePanel4Top5.setActive(true, selectSzStock);
        } else {
            sortTablePanel.setActive(true);
        }
    }

    private void plotLayout() {
        if (mainLayout == null) {
            double topHeight = 33d;
            //
            double[][] size = { { UnResizableTableLayout.FILL },
                    { topHeight * autoResizeRatio, 50 * autoResizeRatio, UnResizableTableLayout.FILL } };
            //            double[][] size1 = { { (int)(780*autoResizeRatio) }, { topHeight*autoResizeRatio, 50*autoResizeRatio, UnResizableTableLayout.FILL } };
            //            double[][] size = { { (int)(780*autoResizeRatio) }, { topHeight*autoResizeRatio, 50*autoResizeRatio, UnResizableTableLayout.FILL } };

            //double[][] size = { { UnResizableTableLayout.FILL }, { topHeight, 50, UnResizableTableLayout.FILL } };
            //            double[][] size = { { UnResizableTableLayout.FILL }, { topHeight, 50, UnResizableTableLayout.FILL } };
            mainLayout = new UnResizableTableLayout(size);
            this.setLayout(new UnResizableTableLayout(size));
            this.add(topPanel, "0,0");
        } else {
            if (this.isIndustryPage) { // Industry overview
                mainLayout.setRow(1, 50);
            } else {
                mainLayout.setRow(1, 0);
            }
            this.remove(top5OutstandingPanel);
            this.remove(industryTablePanel);
            this.remove(industryTablePanel4Top5);
            this.remove(sortTablePanel);
        }
        if (this.isIndustryPage && industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)
                && ResManager.getLanguage() == ResManager.ENG) {
            rightLayout.setColumn(0, 50 * autoResizeRatio);
        } else {
            rightLayout.setColumn(0, 2 * autoResizeRatio);
        }
        if (this.isIndustryPage) { // Industry overview
            this.add(this.top5OutstandingPanel, "0,1"); // Added by Rocky
            this.add(industryTablePanel, "0,2");
            if (ResManager.getLanguage() == ResManager.ENG) {
                topLayout.setColumn(6, 145 * autoResizeRatio);
            } else {
                topLayout.setColumn(6, 100 * autoResizeRatio);
            }
            if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
                topPanel.add(tabPanel, "6,1");
            }
            if (currSelectedSecTypeLb == szHkStockLinkLb || currSelectedSecTypeLb == allSzStockLinkLb) {
                tabPanel.setSelectedIndex(1);
            } else if (currSelectedSecTypeLb == chinaStockLinkLb || currSelectedSecTypeLb == allStockLinkLb) {
                tabPanel.setSelectedIndex(0);
            }
        } else if (this.isTop5Page) {
            this.add(industryTablePanel4Top5, "0,1 0,2");
            if (ResManager.getLanguage() == ResManager.ENG) {
                topLayout.setColumn(6, 150 * autoResizeRatio);
            } else {
                topLayout.setColumn(6, 100 * autoResizeRatio);
            }
            if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
                topPanel.add(tabPanel, "6,1");
            }
            if (currSelectedSecTypeLb == szHkStockLinkLb || currSelectedSecTypeLb == allSzStockLinkLb) {
                tabPanel.setSelectedIndex(1);
            } else if (currSelectedSecTypeLb == chinaStockLinkLb || currSelectedSecTypeLb == allStockLinkLb) {
                tabPanel.setSelectedIndex(0);
            }
        } else {
            this.add(sortTablePanel, "0,1 0,2");
            topLayout.setColumn(6, 0d);
            topPanel.remove(tabPanel);
            if (tabPanel.getSelectedIndex() == 1) {
                if (currSelectedSecTypeLb == chinaStockLinkLb || currSelectedSecTypeLb == allStockLinkLb) {
                    currSelectedSecTypeLb = allSzStockLinkLb;
                }
            } else {
                if (currSelectedSecTypeLb == szHkStockLinkLb || currSelectedSecTypeLb == allSzStockLinkLb) {
                    currSelectedSecTypeLb = allStockLinkLb;
                }
            }

            if (currSelectedSecTypeLb == allSzStockLinkLb || currSelectedSecTypeLb == szHkStockLinkLb) {
                sortTablePanel.setTableColumnLength(0);
            } else {
                //                sortTablePanel.setTableColumnLength(118);
                sortTablePanel.setTableColumnLength((int) (118 * autoResizeRatio));
            }
        }

        // keep all industry,Top 5 industry,particular industry SH or SZ same
        layoutGUI4TopPanel();
        this.revalidate();
        this.repaint();
        if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
            industryComboBox.requestFocus();
        } else {
            stockCodeTextField.requestFocus();
        }
    }

    private void layoutGUI4TopPanel() {
        double[] rowSize = { UnResizableTableLayout.FILL };
        double width2 = 420d;
        double[] industryColSize = { 8 * autoResizeRatio, UnResizableTableLayout.FILL, 0,
                0 * autoResizeRatio, 50 * autoResizeRatio, 10 * autoResizeRatio, 40 * autoResizeRatio,
                3 * autoResizeRatio, 165 * autoResizeRatio, 8 * autoResizeRatio };
        //        double[] industryColSize = { 8 / width2, UnResizableTableLayout.FILL, 90 / width2, 10 / width2, 50 / width2,
        //                10 / width2, 40 / width2, 3 / width2, 165 / width2, 8 / width2 };
        if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
            width2 = 440d;
            industryColSize = new double[] { 2 * autoResizeRatio, UnResizableTableLayout.FILL, 64 * autoResizeRatio,
                    8 * autoResizeRatio, 50 * autoResizeRatio, 8 * autoResizeRatio, 63 * autoResizeRatio,
                    8 * autoResizeRatio, 50 * autoResizeRatio, 5 * autoResizeRatio };
            //            industryColSize = new double[] { 2 / width2, UnResizableTableLayout.FILL, 64 / width2, 8 / width2,
            //                    50 / width2, 8 / width2, 63 / width2, 8 / width2, 50 / width2, 5 / width2 };
        }
        double[][] industryPanelSize = { industryColSize, rowSize };
        rightLayout = new UnResizableTableLayout(industryPanelSize);
        topRightPanel.setLayout(rightLayout);

        if (this.isIndustryPage && industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)
                && ResManager.getLanguage() == ResManager.ENG) {
            rightLayout.setColumn(0, 50 * autoResizeRatio);
            //            rightLayout.setColumn(0, 50 / 440d);
        } else if (industryConsType.equals(INDUSTRY_CONSTITUENT) && ResManager.getLanguage() == ResManager.ENG) {
            rightLayout.setColumn(0, 2 * autoResizeRatio);
            rightLayout.setColumn(4, 85 * autoResizeRatio);
            //            rightLayout.setColumn(0, 2 / 420d);
            //            rightLayout.setColumn(4, 85 / 420d);
        } else if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
            rightLayout.setColumn(0, 2 * autoResizeRatio);
            //            rightLayout.setColumn(0, 2 / 440d);
        } else {
            rightLayout.setColumn(0, 2 * autoResizeRatio);
            //            rightLayout.setColumn(0, 2 / 420d);
        }

        if (isIndustryPage) {
            if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE) && ResManager.getLanguage() == ResManager.ENG) {
                topRightPanel.add(topLoseFiveOverviewLinkBtn, "1,0,8,0");
            } else if (ResManager.getLanguage() == ResManager.ENG) {
                topRightPanel.add(topLoseFiveOverviewLinkBtn, "2,0,8,0");
            } else {
                if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
                    topRightPanel.add(topLoseFiveOverviewLinkBtn, "3,0,8,0");
                } else {
                    topRightPanel.add(topLoseFiveOverviewLinkBtn, "5,0,8,0");
                }
            }
        } else {// Code page
            if (!isTop5Page && industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
                topRightPanel.add(legendPnl, "1,0");
            }

            if (isTop5Page) {
                if (ResManager.getLanguage() == ResManager.ENG) {
                    topRightPanel.add(topLoseFiveOverviewLinkBtn, "2,0,8,0");
                } else {
                    if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
                        topRightPanel.add(topLoseFiveOverviewLinkBtn, "3,0,8,0");
                    } else {
                        topRightPanel.add(topLoseFiveOverviewLinkBtn, "5,0,8,0");
                    }
                }
            } else {
                if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
                    if (ResManager.getLanguage() == ResManager.ENG) {
                        rightLayout.setColumn(2, 64 * autoResizeRatio);
                        rightLayout.setColumn(4, 50 * autoResizeRatio);
                        rightLayout.setColumn(6, 63 * autoResizeRatio);
                        rightLayout.setColumn(8, 50 * autoResizeRatio);
                        //                        rightLayout.setColumn(2, 64 / 440d);
                        //                        rightLayout.setColumn(4, 50 / 440d);
                        //                        rightLayout.setColumn(6, 63 / 440d);
                        //                        rightLayout.setColumn(8, 50 / 440d);
                    } else {
                        rightLayout.setColumn(2, 50 * autoResizeRatio);
                        rightLayout.setColumn(4, 50 * autoResizeRatio);
                        rightLayout.setColumn(6, 50 * autoResizeRatio);
                        rightLayout.setColumn(8, 50 * autoResizeRatio);
                        //                        rightLayout.setColumn(2, 50 / 440d);
                        //                        rightLayout.setColumn(4, 50 / 440d);
                        //                        rightLayout.setColumn(6, 50 / 440d);
                        //                        rightLayout.setColumn(8, 50 / 440d);
                    }
                    topRightPanel.add(chinaStockLinkLb, "2,0");
                    topRightPanel.add(splitLabel, "3,0");
                    topRightPanel.add(allStockLinkLb, "4,0");
                    topRightPanel.add(splitLabel2, "5,0");
                    topRightPanel.add(szHkStockLinkLb, "6,0");
                    topRightPanel.add(splitLabel3, "7,0");
                    topRightPanel.add(allSzStockLinkLb, "8,0");
                } else {
                    topRightPanel.add(chinaStockLinkLb, "4,0");
                    topRightPanel.add(splitLabel, "5,0");
                    topRightPanel.add(allStockLinkLb, "6,0");
                    topRightPanel.add(industryOverviewBtn, "8,0");
                }
            }
        }
    }

    private void layoutGUI4Top5() {

        HandCursorMouseListener top5Listener = new HandCursorMouseListener() {

            public void mouseEntered(MouseEvent e) {
                IQLabel lb = (IQLabel) e.getSource();
                if (lb != currSelectedSecTypeLb) {

                    if (isIndustryPage) {
                        String industryName = "";
                        for (int i = 0; i < TOPCount; i++) {
                            if (gainerName[i] == lb) {
                                industryName = gainerIndustryCode[i];
                                if (industryName != null && industryName.length() > 0) {
                                    lb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                                } else {
                                    lb.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
                                }
                            } else if (losterName[i] == lb) {
                                industryName = losterIndustryCode[i];

                                if (industryName != null && industryName.length() > 0) {
                                    lb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                                } else {
                                    lb.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
                                }
                            }
                        }
                    }
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                IQLabel lb = (IQLabel) e.getSource();
                lb.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
            }

            public void mouseClicked(MouseEvent e) {
                // module has not been changed.
                if (isIndustryPage) {
                    IQLabel lb = (IQLabel) e.getSource();
                    String industryName = "";
                    for (int i = 0; i < TOPCount; i++) {
                        if (gainerName[i] == lb) {
                            industryName = gainerIndustryCode[i];
                            changeSelectedIndustry(industryName);
                        } else if (losterName[i] == lb) {
                            industryName = losterIndustryCode[i];
                            changeSelectedIndustry(industryName);
                        }
                    }
                }
            }

        };

        gainerTitle = new IQLabel(ResManager.getText("SectorScreen.Top5forGainer"));
        losterTitle = new IQLabel(ResManager.getText("SectorScreen.Top5forLoser"));

        // this.top5OutstandingPanel.setOpaque(true);

        // top5OutstandingPanel.removeAll();
        changeTop5OutstandingPanelLayout();

        double layout4oneIndustry[][] = { { 0.5 / 10, TableLayout.FILL, 0.5 / 10, 4.0 / 10, 0.5 / 10 },
                { TableLayout.FILL } };

        for (int i = 0; i < this.TOPCount; i++) {

            panel4Gainer[i] = new JPanel();
            panel4Loster[i] = new JPanel();

            gainerName[i] = new IQLabel("");
            gainerIndustryCode[i] = "";
            gainerName[i].setAlignmentY(LEFT_ALIGNMENT);

            gainerLeftBrace[i] = new IQLabel("(");
            gainerRightBrace[i] = new IQLabel(")");
            gainerValue[i] = new IQLabel("");

            losterName[i] = new IQLabel("");
            losterIndustryCode[i] = "";
            losterLeftBrace[i] = new IQLabel("(");
            losterRightBrace[i] = new IQLabel(")");
            losterValue[i] = new IQLabel("");

            gainerName[i].setHorizontalAlignment(SwingConstants.RIGHT);
            gainerLeftBrace[i].setHorizontalAlignment(SwingConstants.LEFT);
            gainerRightBrace[i].setHorizontalAlignment(SwingConstants.LEFT);
            gainerValue[i].setHorizontalAlignment(SwingConstants.RIGHT);

            gainerName[i].addMouseListener(top5Listener);

            losterName[i].setHorizontalAlignment(SwingConstants.RIGHT);
            losterLeftBrace[i].setHorizontalAlignment(SwingConstants.LEFT);
            losterRightBrace[i].setHorizontalAlignment(SwingConstants.LEFT);
            losterValue[i].setHorizontalAlignment(SwingConstants.RIGHT);

            top5OutstandingPanel.add(panel4Gainer[i], i + 2 + ",1");

            panel4Gainer[i].setLayout(new UnResizableTableLayout(layout4oneIndustry));
            panel4Gainer[i].add(gainerName[i], "1,0");
            panel4Gainer[i].add(gainerLeftBrace[i], "2,0");
            panel4Gainer[i].add(gainerValue[i], "3,0");
            panel4Gainer[i].add(gainerRightBrace[i], "4,0");

            top5OutstandingPanel.add(panel4Loster[i], i + 2 + ",2");

            panel4Loster[i].setLayout(new UnResizableTableLayout(layout4oneIndustry));

            panel4Loster[i].add(losterName[i], "1,0");
            panel4Loster[i].add(losterLeftBrace[i], "2,0");
            panel4Loster[i].add(losterValue[i], "3,0");
            panel4Loster[i].add(losterRightBrace[i], "4,0");
            losterName[i].addMouseListener(top5Listener);
        }
    }

    public void changeTop5OutstandingPanelLayout() {
        top5OutstandingPanel.removeAll();
        if (ResManager.getLanguage() == ResManager.ENG) {
            double width = 780d;
            double height = 66d;
            double industryNameWidth = 140d; // need to change
            double[][] top5OutstandingPanelSize = {
                    { 3 * autoResizeRatio, industryNameWidth * autoResizeRatio, UnResizableTableLayout.FILL,
                            UnResizableTableLayout.FILL, UnResizableTableLayout.FILL, UnResizableTableLayout.FILL,
                            UnResizableTableLayout.FILL, 3 * autoResizeRatio, },
                    { 1 * autoResizeRatio, UnResizableTableLayout.FILL, UnResizableTableLayout.FILL,
                            5 * autoResizeRatio } };

            //            double[][] top5OutstandingPanelSize = {
            //                    { 3 / width, industryNameWidth / width, UnResizableTableLayout.FILL, UnResizableTableLayout.FILL,
            //                            UnResizableTableLayout.FILL, UnResizableTableLayout.FILL, UnResizableTableLayout.FILL,
            //                            3 / width, },
            //                    { 1 / height, UnResizableTableLayout.FILL, UnResizableTableLayout.FILL, 5 / height } };
            top5OutstandingPanel.setLayout(new UnResizableTableLayout(top5OutstandingPanelSize));
            top5OutstandingPanel.add(gainerTitle, "1,1");
            top5OutstandingPanel.add(losterTitle, "1,2");
            for (int i = 0; i < this.TOPCount; i++) {
                if (panel4Gainer[i] != null) {
                    top5OutstandingPanel.add(panel4Gainer[i], i + 2 + ",1");
                }
                if (panel4Loster[i] != null) {
                    top5OutstandingPanel.add(panel4Loster[i], i + 2 + ",2");
                }
            }
            top5OutstandingPanel.revalidate();
            top5OutstandingPanel.repaint();
        } else {
            double width = 780d;
            double height = 66d;
            double industryNameWidth = 100d; // need to change
            double[][] top5OutstandingPanelSize = {
                    { 3 * autoResizeRatio, industryNameWidth * autoResizeRatio, UnResizableTableLayout.FILL,
                            UnResizableTableLayout.FILL, UnResizableTableLayout.FILL, UnResizableTableLayout.FILL,
                            UnResizableTableLayout.FILL, 3 * autoResizeRatio, },
                    { 1 * autoResizeRatio, UnResizableTableLayout.FILL, UnResizableTableLayout.FILL,
                            5 * autoResizeRatio } };
            //            double[][] top5OutstandingPanelSize = {
            //                    { 3 / width, industryNameWidth / width, UnResizableTableLayout.FILL, UnResizableTableLayout.FILL,
            //                            UnResizableTableLayout.FILL, UnResizableTableLayout.FILL, UnResizableTableLayout.FILL,
            //                            3 / width, },
            //                    { 1 / height, UnResizableTableLayout.FILL, UnResizableTableLayout.FILL, 5 / height } };
            top5OutstandingPanel.setLayout(new UnResizableTableLayout(top5OutstandingPanelSize));
            top5OutstandingPanel.add(gainerTitle, "1,1");
            top5OutstandingPanel.add(losterTitle, "1,2");
            for (int i = 0; i < this.TOPCount; i++) {
                if (panel4Gainer[i] != null) {
                    top5OutstandingPanel.add(panel4Gainer[i], i + 2 + ",1");
                }
                if (panel4Loster[i] != null) {
                    top5OutstandingPanel.add(panel4Loster[i], i + 2 + ",2");
                }
            }
            top5OutstandingPanel.revalidate();
            top5OutstandingPanel.repaint();
        }
    }

    public void changeSelectedIndustry(String industryName) {
        if (currSelectedSecTypeLb == allSzStockLinkLb || currSelectedSecTypeLb == szHkStockLinkLb) {
            refreshComboxData(SectorConst.COMBOX_LINK_SZ_STOCK);
        } else if (currSelectedSecTypeLb == allStockLinkLb || currSelectedSecTypeLb == chinaStockLinkLb) {
            refreshComboxData(SectorConst.COMBOX_LINK_SH_STOCK);
        }
        CodeAndNamePair itemAt = null;
        for (int i = 0; i < industryComboBox.getItemCount(); i++) {
            itemAt = (CodeAndNamePair) industryComboBox.getItemAt(i);
            if (itemAt.getName().equals(industryName)) {
                if (industryComboBox.getSelectedIndex() == i) {
                    sortTablePanel.setReqNo("15");
                    if (currSelectedSecTypeLb == allSzStockLinkLb || currSelectedSecTypeLb == szHkStockLinkLb) {
                        sortTablePanel.setReqNo("17");
                    }
                    if (!industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
                        sortTablePanel.setReqNo("2");
                    }
                    changeToCodePage(itemAt.getCode());
                } else {
                    industryComboBox.setSelectedItem(itemAt);
                }
                break;
            }
        }
    }

    public void changeStockByAShareCode(String stockCode) {
        if (StaticDataController.isSHShareCode(stockCode)) {
            setShForCurrentLabel();
        } else if (StaticDataController.isSZShareCode(stockCode)) {
            setSzForCurrentLabel();
        }
        String formatCode = Util.formatAShareCode(stockCode);
        String industyNameStr = getIndustyNameStr(formatCode);
        changeSelectedIndustry(industyNameStr);
        sortTablePanel.setHighlightCode(formatCode);
        sortTablePanel.repaint();
    }

    public void changeStockCode(String stockCode) {
        if (Util.validateCode(stockCode) || StaticDataController.isAShareCode(stockCode)) {
            stockCode = Util.codeTrim(stockCode);
            String industryCode = null;
            if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
                stockCode = Util.formatAShareCode(stockCode);
                industryCode = StaticDataController.getAShareIndustryCode(stockCode);
            } else {
                industryCode = Util.getCodeIndustry(stockCode);
            }
            if (industryCode != null && !industryCode.equals("")) {
                if (isChinaStock) {
                    isChinaStock = false;
                    this.setActive(true);
                    currSelectedSecTypeLb = allStockLinkLb;
                    changeToCodePage(false);
                    allStockLinkLb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                }
                String industryName = "";
                if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
                    industryName = StaticDataController.getAShareIndustryName(industryCode, ResManager.getLanguage());
                } else {
                    industryName = Util.getIndustryName(industryCode);
                }
                CodeAndNamePair itemAt = null;
                for (int i = 0; i < industryComboBox.getItemCount(); i++) {
                    itemAt = (CodeAndNamePair) industryComboBox.getItemAt(i);
                    if (itemAt.getName().equals(industryName)) {
                        industryComboBox.setSelectedItem(itemAt);
                        break;
                    }
                }
                sortTablePanel.setHighlightCode(stockCode);
                sortTablePanel.repaint();
            }
        } else {
            cdSearchJPanel.getCurrSelectedTab().changeDefaultCode();
        }
    }

    public void setStockHighlightByCode(String stockCode) {
        sortTablePanel.setHighlightCode(stockCode);
        sortTablePanel.repaint();
    }

    public String getIndustyNameStr(String stockCode) {
        String industryName = "";
        if (Util.validateCode(stockCode) || StaticDataController.isAShareCode(stockCode)) {
            String industryCode = null;
            if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
                industryCode = StaticDataController.getAShareIndustryCode(stockCode);
            } else {
                industryCode = Util.getCodeIndustry(stockCode);
            }
            if (industryCode != null && !industryCode.equals("")) {
                if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
                    industryName = StaticDataController.getAShareIndustryName(industryCode, ResManager.getLanguage());
                } else {
                    industryName = Util.getIndustryName(industryCode);
                }
            }
        } else {
            cdSearchJPanel.getCurrSelectedTab().changeDefaultCode();
        }
        return industryName;

    }

    private void changeToTop5Page() {
        if (this.isActive) {

            this.isIndustryPage = false;
            this.isTop5Page = true;
            this.plotLayout();

            industryComboBox.setSelectedIndex(1);
            stockCodeTextField.setText("");

            this.activePanel();
            this.changeIndustry();
            this.setColor();
        }
    }

    private void changeToIndustryPage(boolean isNeedChangeIndex) {
        if (this.isActive) {
            this.isIndustryPage = true;
            this.isTop5Page = false;
            this.plotLayout();

            if (isNeedChangeIndex) {
                industryComboBox.setSelectedIndex(0);
            }

            stockCodeTextField.setText("");

            this.activePanel();
            this.changeIndustry();
            this.setFont();
            this.setColor();
        }
    }

    public void changeToCodePage(String industryCode) {
        this.isIndustryPage = false;
        this.isTop5Page = false;
        this.plotLayout();
        if (industryCode != null && !industryCode.equals("")) {
            queryIndustry(industryCode);
        }

        this.changeIndustry();
        this.setFont();
        this.setColor();
    }

    public void changeToCodePage(boolean isFilterEnabled) {
        if (this.isActive) {
            sortTablePanel.setFilterEnabled(isFilterEnabled);
            sortTablePanel.setActive(false);
            sortTablePanel.setActive(true);

            this.changeIndustry();
            this.setFont();
            this.setColor();
        }
    }

    private void queryIndustry(String industryCode) {
        if (industryCode != null) {
            sortTablePanel.setActive(false);
            sortTablePanel.setQueryStr(industryCode);
            if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
                String[] codeArr = StaticDataController.getAShareIndustryStockCodeList(industryCode);
                int stockNo = 0;
                if (codeArr != null) {
                    stockNo = codeArr.length;
                }
                sortTablePanel.setAllStockNo(stockNo);
            } else {
                sortTablePanel.setAllStockNo(Util.getIndustryStockNum(industryCode));
            }
            sortTablePanel.setActive(true);
        }
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    List<String> industryCodeList;
    List<CodeAndNamePair> industryNameList = new ArrayList<CodeAndNamePair>();
    List<String> szIndustryCodeList;
    List<CodeAndNamePair> szIndustryNameList = new ArrayList<CodeAndNamePair>();

    public void industryAndCodeInit() {
        if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
            industryCodeList = StaticDataController.getSHShareIndustryCodes();
            szIndustryCodeList = StaticDataController.getSZShareIndustryCodes();
        } else {
            industryCodeList = Util.getIndustryCodeList();
        }
        Collections.sort(industryCodeList);
        if (szIndustryCodeList != null) {
            Collections.sort(szIndustryCodeList);
            industryTablePanel.setSzIndustryCodeList(szIndustryCodeList);
            industryTablePanel4Top5.setSzIndustryCodeList(szIndustryCodeList);
        }
        industryTablePanel.setIndustryCodeList(industryCodeList);
        industryTablePanel4Top5.setIndustryCodeList(industryCodeList);
    }

    int oldSelectedIdx;

    private void setTextForIndustryBox() {
        CodeAndNamePair codeAndNamePair = null;
        if (industryCodeList != null) {
            industryNameList.clear();

            for (int i = 0; i < industryCodeList.size(); i++) {
                if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
                    String indName = StaticDataController.getAShareIndustryName(industryCodeList.get(i), ResManager
                            .getLanguage());
                    codeAndNamePair = new CodeAndNamePair(industryCodeList.get(i), indName);
                    industryNameList.add(codeAndNamePair);
                } else {
                    codeAndNamePair = new CodeAndNamePair(industryCodeList.get(i), Util
                            .getIndustryName(industryCodeList.get(i)));
                    industryNameList.add(codeAndNamePair);
                }
            }
        }

        if (szIndustryCodeList != null) {
            szIndustryNameList.clear();
            for (int i = 0; i < szIndustryCodeList.size(); i++) {
                if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
                    String indName = StaticDataController.getAShareIndustryName(szIndustryCodeList.get(i), ResManager
                            .getLanguage());
                    codeAndNamePair = new CodeAndNamePair(szIndustryCodeList.get(i), indName);
                    szIndustryNameList.add(codeAndNamePair);
                } else {
                    codeAndNamePair = new CodeAndNamePair(szIndustryCodeList.get(i), Util
                            .getIndustryName(szIndustryCodeList.get(i)));
                    szIndustryNameList.add(codeAndNamePair);
                }
            }
        }

        Vector<CodeAndNamePair> pageIndustryNameList = new Vector<CodeAndNamePair>();
        oldSelectedIdx = industryComboBox.getSelectedIndex();
        if (oldSelectedIdx < 0) {
            oldSelectedIdx = 0;
        }
        pageIndustryNameList.add(new CodeAndNamePair("0", ResManager.getText("SectorScreen.AllIndustries")));
        pageIndustryNameList.add(new CodeAndNamePair("1", ResManager
                .getText("SectorScreen.TodayIndustriesOutsandingNew")));

        if (tabPanel.getSelectedIndex() == SectorConst.TAB_SZ_STOCK) {
            pageIndustryNameList.addAll(szIndustryNameList);
        } else {
            pageIndustryNameList.addAll(industryNameList);
        }
        industryComboBoxModel = new DefaultComboBoxModel(pageIndustryNameList);
        industryComboBox.setModel(industryComboBoxModel);
        isUserAction = false;
        industryComboBox.setSelectedIndex(oldSelectedIdx);
        isUserAction = true;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                if (industryCodeList == null) {
                    industryAndCodeInit();
                }
            }
            if (isIndustryPage) {
                boolean selectSzStock = false;
                if (tabPanel.getSelectedIndex() == SectorConst.TAB_SZ_STOCK) {
                    selectSzStock = true;
                }
                industryTablePanel.setActive(isActive, selectSzStock);
                Thread t = new Thread(new Runnable() {
                    public void run() {
                        try {
                            Thread.sleep(500);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
                            industryComboBox.requestFocusInWindow();
                        } else {
                            stockCodeTextField.requestFocusInWindow();
                        }
                    }
                });
                t.start();
            } else if (this.isTop5Page) {
                int SZ_SH_TabIndex = getTabPanel().getSelectedIndex();
                this.industryTablePanel4Top5.setActive(isActive, SZ_SH_TabIndex == SectorConst.TAB_SZ_STOCK);
            } else {
                sortTablePanel.setActive(isActive);
            }
        }
    }

    public synchronized void update(final DataStruct obj) throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                try {
                    if (obj != null) {
                        if (isIndustryPage) {
                            industryTablePanel.update(obj);

                            boolean isneedUpdateTop5 = industryTablePanel.getDataAccess().isChangeOfTop5ofAvgChange();

                            if (isneedUpdateTop5) {
                                List<IndustryInfo> dataList = industryTablePanel.getDataAccess()
                                        .getDataList4Top5ofAvgChange();

                                updateTop5(dataList);
                                industryTablePanel.getDataAccess().setChangeOfTop5ofAvgChange(false);
                            }
                        } else if (isTop5Page) {
                            industryTablePanel4Top5.update(obj);
                        } else {
                            sortTablePanel.update(obj);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private synchronized void updateTop5(List<IndustryInfo> dataList) {
        int listSize = dataList.size();
        if (listSize < this.TOPCount) {
            return;
        }

        for (int i = 0; i < this.TOPCount; i++) {
            // Handle Top5 up
            String name = dataList.get(i).getIndustryName();
            String code = dataList.get(i).getIndustryCode();
            Double avgChange = dataList.get(i).getAvgChange();
            String avgChangeStr = null;

            if (avgChange != null) {
                avgChangeStr = Util.percentFormat(avgChange, 2, true, true);
                if (avgChange > StaticConst.ZERO) {
                    this.gainerName[i].setText(name);
                    this.gainerName[i].setToolTipText(name);
                    this.gainerIndustryCode[i] = name;
                    this.gainerValue[i].setText(avgChangeStr);
                    this.gainerLeftBrace[i].setText("(");
                    this.gainerRightBrace[i].setText(")");
                } else {
                    this.gainerName[i].setText("");
                    this.gainerName[i].setToolTipText(null);
                    this.gainerIndustryCode[i] = "";
                    this.gainerValue[i].setText("");
                    this.gainerLeftBrace[i].setText("");
                    this.gainerRightBrace[i].setText("");
                }
            } else {
                this.gainerName[i].setText("");
                this.gainerName[i].setToolTipText(null);
                this.gainerIndustryCode[i] = "";
                this.gainerValue[i].setText("");
                this.gainerLeftBrace[i].setText("");
                this.gainerRightBrace[i].setText("");
            }

            // Handle Top5 down
            name = dataList.get(listSize - i - 1).getIndustryName();
            code = dataList.get(listSize - i - 1).getIndustryCode();
            avgChange = dataList.get(listSize - i - 1).getAvgChange();

            if (avgChange != null) {
                avgChangeStr = Util.percentFormat(avgChange, 2, true, true);
                if (avgChange < -StaticConst.ZERO) {
                    this.losterName[i].setText(name);
                    this.losterName[i].setToolTipText(name);
                    this.losterIndustryCode[i] = name;
                    this.losterValue[i].setText(avgChangeStr);
                    this.losterLeftBrace[i].setText("(");
                    this.losterRightBrace[i].setText(")");
                } else {
                    this.losterName[i].setText("");
                    this.losterName[i].setToolTipText(null);
                    this.losterIndustryCode[i] = code;
                    this.losterValue[i].setText("");
                    this.losterLeftBrace[i].setText("");
                    this.losterRightBrace[i].setText("");
                }
            } else {
                this.losterName[i].setText("");
                this.losterName[i].setToolTipText(null);
                this.losterIndustryCode[i] = code;
                this.losterValue[i].setText("");
                this.losterLeftBrace[i].setText("");
                this.losterRightBrace[i].setText("");
            }
        }
        this.top5OutstandingPanel.revalidate();
        this.top5OutstandingPanel.repaint();
    }

    public void setColor() {

        highLightFgColor = ResManager.getColor("TextColor");
        Color textColor = ResManager.getColor("TextColor");
        linkFgColor = ResManager.getColor("LinkWithoutSearchColor");
        Color topBgColor = ResManager.getColor("topFiftyHeadBGColor");
        topPanel.setBackground(topBgColor);
        legendPnl.setBackground(topBgColor);
        topRightPanel.setBackground(topBgColor);

        codeTextLabel.setForeground(ResManager.getColor("codeTextLabelColor"));// example
        Color buttonFgColor = ResManager.getColor("Sector.ButtonFgColor");
        Color buttonColor = ResManager.getColor("ButtonColor");

        topLoseFiveOverviewLinkBtn.setBackground(buttonColor);
        topLoseFiveOverviewLinkBtn.setForeground(buttonFgColor);

        industryOverviewBtn.setBackground(buttonColor);
        industryOverviewBtn.setForeground(buttonFgColor);

        allStockLinkLb.setForeground(linkFgColor);
        chinaStockLinkLb.setForeground(linkFgColor);
        splitLabel.setForeground(textColor);

        allSzStockLinkLb.setForeground(linkFgColor);
        szHkStockLinkLb.setForeground(linkFgColor);
        splitLabel2.setForeground(textColor);
        splitLabel3.setForeground(textColor);

        currSelectedSecTypeLb.setForeground(highLightFgColor);

        sortTablePanel.setColor();
        industryTablePanel.setColor();
        industryTablePanel4Top5.setColor();

        Color connectStkTypeCFgColor = ResManager.getColor("ShHkSectorScreen.connectTypeCFgColor");
        Color connectStkTypeEFgColor = ResManager.getColor("ShHkSectorScreen.connectTypeEFgColor");
        shhkTypeCLegend.setForeground(Color.RED);
        shhkTypeELegend.setForeground(Color.black);
        shhkTypeCElbl.setForeground(textColor);
        splitLbl1.setForeground(textColor);

        if (cdSearchJPanel != null)
            cdSearchJPanel.setColor();

        // Set font for Top5
        Color Top5Bg = ResManager.getColor("Top5IndustryBg");
        // this.setOpaque(true);
        this.top5OutstandingPanel.setBackground(Top5Bg);

        Color upFgColor = ResManager.getColor(StaticConst.COLOR_UP);
        Color downFgColor = ResManager.getColor(StaticConst.COLOR_DOWN);

        Color txtColor = ResManager.getColor("codeTextLabelColor");
        gainerTitle.setForeground(txtColor);
        losterTitle.setForeground(txtColor);

        for (int i = 0; i < this.TOPCount; i++) {
            panel4Gainer[i].setOpaque(false);
            gainerName[i].setForeground(txtColor);
            gainerLeftBrace[i].setForeground(txtColor);
            gainerRightBrace[i].setForeground(txtColor);
            gainerValue[i].setForeground(upFgColor);

            panel4Loster[i].setOpaque(false);
            losterName[i].setForeground(txtColor);
            losterLeftBrace[i].setForeground(txtColor);
            losterRightBrace[i].setForeground(txtColor);
            losterValue[i].setForeground(downFgColor);
        }

        tabPanel.setBackground(null);
        tabPanel.setTabSelectedTextColor(highLightFgColor);
        tabPanel.setTabUnSelectedTextColor(linkFgColor);
        tabPanel.setLineColor(textColor);
    }

    public void setFont() {
    	
//        UIManager.put("ToolTip.font",
//                new FontUIResource("SansSerif", Font.BOLD, 38));
        
        titleBarSmallFont = ResManager.getFont("TitleBarSmallFont", autoResizeRatio);
        highlightFont = ResManager.getFont("FilterNameHighlightFont", autoResizeRatio);
        Font pinYinSrhFont = ResManager.getFont("PinYinSrhFont", autoResizeRatio);
        Font comboBoxFont = ResManager.getFont("SectorScreen.comboBoxFont", autoResizeRatio);
        Font wordFont;
        if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
            wordFont = ResManager.getFont("ShHkSectorScreen.SH_HK_OverviewFont", autoResizeRatio);
        } else {
            wordFont = ResManager.getFont("SectorScreen.IndustryConstituentsPanel.wordFont", autoResizeRatio);
        }
        panelHighlightFont = ResManager
                .getFont("SectorScreen.IndustryConstituentsPanel.highlightFont", autoResizeRatio);
        if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
            panelHighlightFont = ResManager.getFont("ShHkSectorScreen.SH_HK_OverviewSelectedTypeFont", autoResizeRatio);
        } else {
            panelHighlightFont = ResManager.getFont("SectorScreen.IndustryConstituentsPanel.highlightFont",
                                                    autoResizeRatio);
        }
        industryComboBox.setFont(comboBoxFont);
        codeTextLabel.setFont(wordFont);
        stockCodeTextField.setFont(pinYinSrhFont);
        // Font linkFont = isIndustryPage ? highlightFont : titleBarSmallFont;
        Font linkBtn = ResManager.getFont("SectorScreen.IndustryConstituentsPanel.highlightFont", autoResizeRatio);
        topLoseFiveOverviewLinkBtn.setFont(linkBtn);
        industryOverviewBtn.setFont(linkBtn);

        sortTablePanel.setFont();
        industryTablePanel.setFont();
        industryTablePanel4Top5.setFont();

        Font legendFont = ResManager.getFont("ShHkSectorScreen.LegendStockType", autoResizeRatio);
        shhkTypeCElbl.setFont(legendFont);
        splitLbl1.setFont(legendFont);
        Font boxSyboleFont = ResManager.getFont("SectorScreen.boxSybole", autoResizeRatio*1.2);
        shhkTypeCLegend.setFont(boxSyboleFont);
        shhkTypeELegend.setFont(boxSyboleFont);

        // Set font for Top5
        Font numberFont = ResManager.getFont("TableValueFont_Popup", autoResizeRatio);
        gainerTitle.setFont(highlightFont);
        losterTitle.setFont(highlightFont);

        this.gainerTitle.setFont(highlightFont);
        this.losterTitle.setFont(highlightFont);

        for (int i = 0; i < this.TOPCount; i++) {
            gainerName[i].setFont(titleBarSmallFont);
            gainerLeftBrace[i].setFont(numberFont);
            gainerRightBrace[i].setFont(numberFont);
            gainerValue[i].setFont(numberFont);

            losterName[i].setFont(titleBarSmallFont);
            losterLeftBrace[i].setFont(numberFont);
            losterRightBrace[i].setFont(numberFont);
            losterValue[i].setFont(numberFont);
        }

        allStockLinkLb.setFont(wordFont);
        chinaStockLinkLb.setFont(wordFont);
        splitLabel.setFont(wordFont);

        allSzStockLinkLb.setFont(wordFont);
        szHkStockLinkLb.setFont(wordFont);
        splitLabel2.setFont(wordFont);
        splitLabel3.setFont(wordFont);

        currSelectedSecTypeLb.setFont(panelHighlightFont);

        tabPanel.setFont();
        tabPanel.setTabSelectedTextFont(panelHighlightFont);
        tabPanel.setFont(wordFont);
    }

    public void setText() {

        plotLayout();

        this.setTextForIndustryBox();
        if (tabPanel.getSelectedIndex() == SectorConst.TAB_SZ_STOCK) {
            shhkTypeCElbl.setText(ResManager.getText("ShHkSectorScreen.StockType_SZShare_Comment"));
            shhkTypeCLegend.setText(ResManager.getText("SectorScreen.boxSybole"));
            shhkTypeELegend.setText(ResManager.getText("SectorScreen.boxSybole"));
        } else {
            shhkTypeCElbl.setText(ResManager.getText("ShHkSectorScreen.StockType_AShare_Comment"));
            shhkTypeCLegend.setText(ResManager.getText("SectorScreen.boxSybole"));
            shhkTypeELegend.setText(ResManager.getText("SectorScreen.boxSybole"));
        }
        splitLbl1.setText("/");
        changeIndustry();
        industryTextLabel.setText(ResManager.getText("SectorScreen.Industry"));
        codeTextLabel.setText(ResManager.getText("SectorScreen.Code"));
        stockCodeTextField.setText("");

        sortTablePanel.setText();
        industryTablePanel.setText();
        industryTablePanel4Top5.setText();

        gainerTitle.setText(ResManager.getText("SectorScreen.Top5forGainer"));
        losterTitle.setText(ResManager.getText("SectorScreen.Top5forLoser"));
        chinaStockLinkLb.setHorizontalAlignment(SwingConstants.CENTER);
        allStockLinkLb.setHorizontalAlignment(SwingConstants.CENTER);
        splitLabel.setHorizontalAlignment(SwingConstants.CENTER);

        allSzStockLinkLb.setHorizontalAlignment(SwingConstants.CENTER);
        szHkStockLinkLb.setHorizontalAlignment(SwingConstants.CENTER);
        splitLabel2.setHorizontalAlignment(SwingConstants.CENTER);
        splitLabel3.setHorizontalAlignment(SwingConstants.CENTER);

        if (isIndustryPage) {
            topRightPanel.remove(topLoseFiveOverviewLinkBtn);
            if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE) && ResManager.getLanguage() == ResManager.ENG) {
                topRightPanel.add(topLoseFiveOverviewLinkBtn, "1,0,8,0");
            } else if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
                topRightPanel.add(topLoseFiveOverviewLinkBtn, "2,0,8,0");
            } else {
                if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
                    topRightPanel.add(topLoseFiveOverviewLinkBtn, "3,0,8,0");
                } else {
                    topRightPanel.add(topLoseFiveOverviewLinkBtn, "5,0,8,0");
                }
            }
        }
        industryOverviewBtn.setHorizontalAlignment(SwingConstants.CENTER);
        List<IndustryInfo> dataList = industryTablePanel.getDataAccess().getDataList();// .getDataList4Top5ofAvgChange();
        updateTop5(dataList);

        if (isIndustryPage || isTop5Page) {
            if (ResManager.getLanguage() == ResManager.ENG) {
                topLayout.setColumn(6, 138 * autoResizeRatio);
            } else {
                topLayout.setColumn(6, 100 * autoResizeRatio);
            }
        } else {
            topLayout.setColumn(6, 0d);
        }

        // SH stock and SZ stock Tab
        tabPanel.clearData();
        tabPanel.addTab(ResManager.getText("SectorScreen.SH_Stock"));
        tabPanel.addTab(ResManager.getText("SectorScreen.SZ_Stock"));
        if (!AccessRightController.getInstance().isHaveSHShareAccessRight()) {
            tabPanel.setDisableIndex(0);
        }
        if (!AccessRightController.getInstance().isHaveSZShareAccessRight()) {
            tabPanel.setDisableIndex(1);
        }

        plotLayout();
    }

    public void changeIndustry() {
        if (this.isTop5Page) {
            topLoseFiveOverviewLinkBtn.setText(ResManager.getText("SectorScreen.IndustryOverview") + "");
            industryOverviewBtn.setText(ResManager.getText("SectorScreen.IndustryOverview") + "");
            allStockLinkLb.setText("");
            chinaStockLinkLb.setText("");
            splitLabel.setText("");

            allSzStockLinkLb.setText("");
            szHkStockLinkLb.setText("");
            splitLabel2.setText("");
            splitLabel3.setText("");
        } else if (this.isIndustryPage) {
            changeTop5OutstandingPanelLayout();// to adjust label's width between English and Chinese
            topLoseFiveOverviewLinkBtn.setText(ResManager.getText("SectorScreen.TodayIndustriesOutsanding") + "");
            industryOverviewBtn.setText(ResManager.getText("SectorScreen.IndustryOverview") + "");
            allStockLinkLb.setText("");
            chinaStockLinkLb.setText("");
            splitLabel.setText("");

            allSzStockLinkLb.setText("");
            szHkStockLinkLb.setText("");
            splitLabel2.setText("");
            splitLabel3.setText("");
        } else {
            topLoseFiveOverviewLinkBtn.setText(ResManager.getText("SectorScreen.IndustryOverview") + "");
            industryOverviewBtn.setText(ResManager.getText("SectorScreen.IndustryOverview") + "");
            if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
                allStockLinkLb.setText(ResManager.getText("ShHkSectorScreen.AShareType_All_SH"));
                chinaStockLinkLb.setText(ResManager.getText("ShHkSectorScreen.AShareType_SHStock"));
            } else {
                allStockLinkLb.setText(ResManager.getText("SectorScreen.All2"));
                chinaStockLinkLb.setText(ResManager.getText("SectorScreen.ChinaStock"));
            }
            splitLabel.setText(ResManager.getText("SectorScreen.split"));

            szHkStockLinkLb.setText(ResManager.getText("ShHkSectorScreen.AShareType_SZStock"));
            allSzStockLinkLb.setText(ResManager.getText("ShHkSectorScreen.AShareType_All_SZ"));
            splitLabel2.setText(ResManager.getText("SectorScreen.split"));
            splitLabel3.setText(ResManager.getText("SectorScreen.split"));
        }
    }

    public void setFocus() {
        if (industryConsType.equals(INDUSTRY_CONSTITUENT_ASHARE)) {
            industryComboBox.requestFocus();
        } else {
            stockCodeTextField.requestFocus();
        }
    }

    public void changeTypeInFifty() {
        if (!isIndustryPage) {
            topLoseFiveOverviewLinkBtn.setFont(panelHighlightFont);
            topLoseFiveOverviewLinkBtn.setForeground(highLightFgColor);
            changeToIndustryPage(true);
            topLoseFiveOverviewLinkBtn.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
            return;
        }

        if (!this.isTop5Page) {
            changeToTop5Page();
            return;
        }
    }

    public void changeTypeInSHOrAll() {
        if (isIndustryPage || isTop5Page) {
            if ((!AccessRightController.getInstance().isHaveSHShareAccessRight() && AccessRightController.getInstance()
                    .isHaveSZShareAccessRight())
                    || (AccessRightController.getInstance().isHaveSHShareAccessRight() && !AccessRightController
                            .getInstance().isHaveSZShareAccessRight())) {
                return;
            }
            tabPanel.setSelectedIndex((tabPanel.getSelectedIndex() + 1) % 2);
            tabPanelActionListener();
        } else {
            industryInShOrSz();
        }
    }

    private void industryInShOrSz() {
        IQLabel lb = null;
        boolean isFilterEanble = false;
        if (currSelectedSecTypeLb == chinaStockLinkLb) {
            lb = allStockLinkLb;
            isChinaStock = false;
            isFilterEanble = false;
        } else if (currSelectedSecTypeLb == allStockLinkLb) {
            if (AccessRightController.getInstance().isHaveSZShareAccessRight()) {
                lb = szHkStockLinkLb;
            } else {
                lb = chinaStockLinkLb;
            }
            isChinaStock = true;
            isFilterEanble = true;
        } else if (currSelectedSecTypeLb == szHkStockLinkLb) {
            lb = allSzStockLinkLb;
            isFilterEanble = false;
        } else if (currSelectedSecTypeLb == allSzStockLinkLb) {
            if (AccessRightController.getInstance().isHaveSHShareAccessRight()) {
                lb = chinaStockLinkLb;
            } else {
                lb = szHkStockLinkLb;
            }
            isFilterEanble = true;
        }
        currSelectedSecTypeLb = lb;
        if (currSelectedSecTypeLb == allSzStockLinkLb || currSelectedSecTypeLb == szHkStockLinkLb) {
            refreshComboxData(SectorConst.COMBOX_SZ_STOCK);
            CodeAndNamePair selectedItem = (CodeAndNamePair) industryComboBox.getSelectedItem();
            String industryCode = selectedItem.getCode();
            if (industryCode != null) {
                sortTablePanel.setQueryStr(industryCode);
                sortTablePanel.setReqNo("17");
            }
            if (tabPanel.getSelectedIndex() == 0) {
                tabPanel.setSelectedIndex(1);
            }

            shhkTypeCElbl.setText(ResManager.getText("ShHkSectorScreen.StockType_SZShare_Comment"));
            shhkTypeCLegend.setText(ResManager.getText("SectorScreen.boxSybole"));
            shhkTypeELegend.setText(ResManager.getText("SectorScreen.boxSybole"));
            sortTablePanel.setTableColumnLength(0);

        } else {
            refreshComboxData(SectorConst.COMBOX_SH_STOCK);
            CodeAndNamePair selectedItem = (CodeAndNamePair) industryComboBox.getSelectedItem();
            String industryCode = selectedItem.getCode();
            if (industryCode != null) {
                sortTablePanel.setQueryStr(industryCode);
                sortTablePanel.setReqNo("15");
            }
            if (tabPanel.getSelectedIndex() == 1) {
                tabPanel.setSelectedIndex(0);
            }
            shhkTypeCElbl.setText(ResManager.getText("ShHkSectorScreen.StockType_AShare_Comment"));
            shhkTypeCLegend.setText(ResManager.getText("SectorScreen.boxSybole"));
            shhkTypeELegend.setText(ResManager.getText("SectorScreen.boxSybole"));
            //            sortTablePanel.setTableColumnLength(118);
            sortTablePanel.setTableColumnLength((int) (118 * autoResizeRatio));
        }
        changeToCodePage(isFilterEanble);
        industryComboBox.requestFocus();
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

    public IQTextField getStockCodeTextField() {
        return stockCodeTextField;
    }

    class SpaceAction extends AbstractAction {
        public void actionPerformed(ActionEvent e) {
            JTextField text = (JTextField) e.getSource();
            if (!"".equals(text.getText().trim())) {
                cdSearchJPanel.getCurrSelectedTab().setPageDown();
            }
        }
    }

    public IQAbstractTabPanel getTabPanel() {
        return tabPanel;
    }

    public IndustryTablePanel getIndustryTablePanel() {
        return industryTablePanel;
    }

    public boolean isIndustryPage() {
        return isIndustryPage;
    }

    public boolean isTop5Page() {
        return isTop5Page;
    }

    public IQComboBox getIndustryComboBox() {
        return industryComboBox;
    }

    public void setShForCurrentLabel() {
        currSelectedSecTypeLb = allStockLinkLb;
        sortTablePanel.setFilterEnabled(false);
        tabPanel.setSelectedIndex(0);
        this.isIndustryPage = false;
        this.isTop5Page = false;
        changeIndustry();
    }

    public void setSzForCurrentLabel() {
        currSelectedSecTypeLb = allSzStockLinkLb;
        sortTablePanel.setFilterEnabled(false);
        tabPanel.setSelectedIndex(1);
        this.isIndustryPage = false;
        this.isTop5Page = false;
        changeIndustry();
    }

}
