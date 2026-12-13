package com.etnet.ui.ashare.companyInfo;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.UnResizableTableLayout;

import java.applet.Applet;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.AdjustmentEvent;
import java.awt.event.AdjustmentListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JFrame;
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

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.commandcontroller.CommandController;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.FunctionView;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.compinfo.CompinfoScreen;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.componets.IQTrapezoidTagPanel;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.componets.SecurityChiEngNameLabel;
import com.etnet.ui.monitorlist.CodeSearchJPanel;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.KeyIgnorDocument;
import com.etnet.ui.util.PrintUtilities;

public class ShHkCompanyInfoScreen extends Screen {

    // private JPanel topPanel = new JPanel();
    private IQPanel topPanel;
    private IQTextField stockCodeTextField = new IQTextField();
    public CodeSearchJPanel cdSearchJPanel;
    private String securityCode = StaticConst.DEFAULTCODE_SH;

    private JPanel currentPanel = new JPanel();
    private JPanel topRightPanel = new JPanel();
    private IQTrapezoidTagPanel tpanel;

    private IQButton printButton = new IQButton();
    private ShHkDisplayPanel displayPanel;
    private int currSelectedIndex = -1;

    private JPanel subTopPanel = new JPanel();
    IQLabel[] indivialCompanyInfo = new IQLabel[1];

    InnerPanel activePanel = null;
    private long beginTimeStamp;
    private long threadAliveTimeStamp;
    private long killThreadTimeStamp;
    private int THREAD_MAX_WAIT_TIME = 8000; // 8 second

    private static RootPaneContainer topContainer;
    private static JLayeredPane layeredPane;

    private SecurityChiEngNameLabel secChiEngNameLabel;

    private Thread webPanThread = null;

    private int totalPage = 0;
    private int pageIndex = 1;
    private int scrollTotalPage = 0;
    private int scrollPageIndex = 1;
    public Set<String> fieldSet = new HashSet<String>();
    double autoResizeRatio = IQController.monitorRatio;
    ImageIcon printIcon ;

    private AdjustmentListener adjustmentListener = new AdjustmentListener() {

        public void adjustmentValueChanged(AdjustmentEvent arg0) {
            setScrollPage(arg0);
        }

    };

    public AdjustmentListener getAdjustmentListener() {
        return adjustmentListener;
    }

    public ShHkCompanyInfoScreen(Integer ID) {
        super(ID);
        this.createGUI();
        setCdSearchJPanel(cdSearchJPanel);
        this.setColor();
        this.setFont();
        this.setText();
    }

    public void setFrame(JFrame frame) {
        this.frame = frame;
        setTitle();
    }

    public int getFunctionViewType() {
        return FunctionView.POPUP_SCREEN_FUNCTIONVIEW;
    }

    public void setTitle() {
        if (frame != null) {
            frame.setTitle(ResManager.getText("ShHkCompanyInfo.frameTitle"));
        }
    }

    public void createGUI() {
        cdSearchJPanel = new CodeSearchJPanel(this, true);
        cdSearchJPanel.getCurrSelectedTab().setVisible(true);
        topPanel = new IQPanel() {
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
                fieldToComponentMap.put(ResManager.getFieldID("prefixGBName"), secChiEngNameLabel);
                fieldVector.addAll(fieldToComponentMap.keySet());
            }

            @Override
            public void clearData() {
                // TODO Auto-generated method stub

            }
        };
        fieldSet.add(ResManager.getFieldID("code"));
        fieldSet.add(ResManager.getFieldID("nameEng"));
        fieldSet.add(ResManager.getFieldID("nameSChi"));
        fieldSet.add(ResManager.getFieldID("nameTChi"));
        fieldSet.add(ResManager.getFieldID("prefixGBName"));
        tpanel = new IQTrapezoidTagPanel() {
            /**
             * init panel
             */
            public void createGUI() {
                this.setSectorScreen(true);
                this.setTagHeight((int)(23*autoResizeRatio));
                this.setForespace(5);
                this.setTagStart(4);
                this.setTitles(new ArrayList<String>());
                this.addMouseListener(new MouseAdapter() {
                    public void mousePressed(MouseEvent e) {
                        if (isWebPanelBusy())
                            return;

                        actionMouse(e);
                    }
                });

            }

            public void actionChangeTab(int index) {
                changeTab(index);
            }
        };
        tpanel.setRoundRectStyle(true);

        displayPanel = new ShHkDisplayPanel(this);
        displayPanel.setFirstCreate(true);
        currentPanel.setLayout(new UnResizableTableLayout(new double[][] { { UnResizableTableLayout.FILL },
                { UnResizableTableLayout.FILL } }));
        currentPanel.add(displayPanel, "0,0");

        printButton.setMargin(new Insets(0, 0, 0, 0));
        printButton.setFocusPainted(false);
        printButton.setContentAreaFilled(false);
        printButton.setFocusable(false);
        topRightPanel
                .setLayout(new UnResizableTableLayout(new double[][] {
                        { 1 / 30d, UnResizableTableLayout.FILL, 5 / 30d },
                        { 4 / 30d, UnResizableTableLayout.FILL, 4 / 30d } }));
        topRightPanel.add(printButton, "1, 1");

        double width = 780d;
        double height = 650d;
        double topPanelHeight = 33d;

        stockCodeTextField.setBorder(BorderFactory.createBevelBorder(BevelBorder.LOWERED));

        double[][] topPanelSize = {
                { 5 / width, 60 / width, 10 / width, 480 / width, UnResizableTableLayout.FILL, 10 / width, 100 / width,
                        10 / width }, { 5 / topPanelHeight, UnResizableTableLayout.FILL, 5 / topPanelHeight } };
        topPanel.setLayout(new UnResizableTableLayout(topPanelSize));
        secChiEngNameLabel = new SecurityChiEngNameLabel() {
            @Override
            public void refresh(String fieldID, Object value) {
                if (ResManager.getLanguage() == ResManager.TC) {
                    if (!fieldID.equals(ResManager.getFieldID("nameSChi"))
                            && !fieldID.equals(ResManager.getFieldID("nameEng"))) {
                        super.refresh(fieldID, value);
                    }
                } else if (ResManager.getLanguage() == ResManager.SC) {
                    if (!fieldID.equals(ResManager.getFieldID("nameTChi"))
                            && !fieldID.equals(ResManager.getFieldID("nameEng"))) {
                        super.refresh(fieldID, value);
                    }
                } else if (ResManager.getLanguage() == ResManager.ENG) {
                    if (!fieldID.equals(ResManager.getFieldID("nameSChi"))
                            && !fieldID.equals(ResManager.getFieldID("nameTChi"))) {
                        super.refresh(fieldID, value);
                    }
                }
            }

        };
        topPanel.add(stockCodeTextField, "1,1");
        topPanel.add(secChiEngNameLabel, "3,1");

        double[][] size = { { UnResizableTableLayout.FILL, 30 / width },
                { 30.0 / height, 33.0 / height, UnResizableTableLayout.FILL } };
        this.setLayout(new UnResizableTableLayout(size));
        this.add(tpanel, "0,0");
        this.add(topRightPanel, "1,0");
        this.add(topPanel, "0,1,1,1");
        this.add(currentPanel, "0,2,1,2");

        printButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                PrintUtilities.printComponent(frame);
            }
        });

        stockCodeTextField.setDocument(new KeyIgnorDocument(ResManager.getIgnorKeys(IQClient.SH_ASHARES_COMP_INFO_ID)));
        InputMap inputMap = stockCodeTextField.getInputMap(WHEN_FOCUSED);
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "null");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "null");

        KeyStroke ks_space = KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0);
        stockCodeTextField.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_space, "space");
        stockCodeTextField.getActionMap().put("space", new SpaceAction());

        stockCodeTextField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                topContainer = getTopContainer(ShHkCompanyInfoScreen.this);

                if (topContainer == null) {
                    return;
                }
                layeredPane = topContainer.getLayeredPane();
                Point p = ResManager.getRBPoint(topContainer, ShHkCompanyInfoScreen.this);
                if (layeredPane != null) {
                    // if input is stock, no code search
                    if (isNum(stockCodeTextField.getText())) {
                        setCodeSearchVisible(false);
                        return;
                    }
                    int x = (int) p.getX() - getWidth() + stockCodeTextField.getX() - 8;
                    int y = stockCodeTextField.getY() + stockCodeTextField.getHeight()
                            + ShHkCompanyInfoScreen.this.getTopPanel().getHeight() + 5;
                    cdSearchJPanel.setBounds(x - 5, y, (int) (getWidth() / 2.4),
                                             (int) (IQClient.HEIGHT / 2.75D * ((TableLayout) getLayout()).ratio));

                    cdSearchJPanel.getCurrSelectedTab().highlightRow = 0;
                    cdSearchJPanel.getCurrSelectedTab().setTableInfocus(false);
                    layeredPane.add(cdSearchJPanel, JLayeredPane.POPUP_LAYER, 0);
                }

                stockCodeTextField.requestFocusInWindow();
                long endTimeStamp = System.currentTimeMillis();

                switch (e.getKeyCode()) {
                case KeyEvent.VK_ENTER:
                case KeyEvent.VK_ESCAPE:
                    setCodeSearchVisible(false);
                    stockCodeTextField.setText("");
                    break;
                case KeyEvent.VK_DECIMAL:
                    if (endTimeStamp - beginTimeStamp < 300) {
                        return;
                    }
                    if (!isWebPanelBusy()) {
                        // decimalPressed();
                        beginTimeStamp = endTimeStamp;
                    }
                    break;
                case KeyEvent.VK_DIVIDE:
                    if (System.currentTimeMillis() - beginTimeStamp < 300) {
                        return;
                    }
                    if (!isWebPanelBusy()) {
                        dividPressed();
                        beginTimeStamp = endTimeStamp;
                    }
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
                    cdSearchJPanel.query(stockCodeTextField.getText().toUpperCase(), securityCode);
                }
            }

            public void removeUpdate(DocumentEvent e) {
                if (!"".equals(stockCodeTextField.getText()) && stockCodeTextField.getText() != null) {
                    if (isNum(stockCodeTextField.getText()))
                        return;
                    cdSearchJPanel.query(stockCodeTextField.getText().toUpperCase(), securityCode);
                }
            }
        });

        stockCodeTextField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String stockCode = stockCodeTextField.getText().trim();
                stockCodeTextField.setText("");
                if (!stockCode.equals("") && !isWebPanelBusy()) {
                    if (Util.validateCode(stockCode) && !StaticDataController.isAShareCode(stockCode)) {
                        IQController.getInstance().userPressedMenuitem(
                                                                       IQClient.COMPINFO_ID,
                                                                       IQController.putCode(IQClient.COMPINFO_ID,
                                                                                            stockCode));
                    } else {
                        ShHkCompanyInfoScreen.this.changeStockCode(stockCode);
                        changeSubTab();
                    }
                }

            }
        });

        activePanel = displayPanel;

    }

    public void changeStockCode(String stockCode) {
        if (Util.validateCode(stockCode)) {
            secChiEngNameLabel.clearData();
            secChiEngNameLabel.refresh(ResManager.getFieldID("code"), stockCode);
            if (!StaticDataController.isSZShareCode(stockCode)) {
                stockCode = Util.codeTrim(stockCode);
            }
            if ((stockCode != null) && (!stockCode.equals(""))) {
                this.commandController.unSubscribeCode(Util.formatAShareCode(securityCode),
                                                       new Vector<String>(fieldSet), this);
                securityCode = stockCode;
                this.commandController.subscribeCode(Util.formatAShareCode(stockCode), new Vector<String>(fieldSet),
                                                     this);
            }
        } else {
            cdSearchJPanel.getCurrSelectedTab().changeDefaultCode();
        }
    }

    public void changeTab(int nextSelectedIndex) {

        if (isWebPanelBusy()) {
            return;
        }

        screenType = StaticConst.SCREEN_TYPE_ASHARE_COMPINFO;
        if (nextSelectedIndex != this.currSelectedIndex) {
            this.currSelectedIndex = nextSelectedIndex;
            scrollPageIndex = 1;
            pageIndex = 1;
            totalPage = 0;
            changeSubTab();
            this.revalidate();
            this.repaint();
        }
    }

    public void active(String code) {
        if (isWebPanelBusy()) {
            return;
        }

        tpanel.setSelectedIndex(tpanel.getSelectedIndex());
    }

    public void active(Map<Object, Object> linkInfoMap) {
        FunctionView view = IQController.getInstance().getFunctionViewMap().get(IQClient.COMPINFO_ID);
        if ((view != null) && (view instanceof CompinfoScreen)) {
            ((CompinfoScreen) view).inactive();
            ((CompinfoScreen) view).frame.setVisible(false);
        }
        String code = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
        currSelectedIndex = -1;
        if (code == null || !StaticDataController.isAShareCode(code)) {
            if (AccessRightController.getInstance().isHaveSHShareAccessRight()) {
                code = StaticConst.DEFAULTCODE_SH;
            } else if (AccessRightController.getInstance().isHaveSZShareAccessRight()) {
                code = StaticConst.DEFAULTCODE_SZ;
            }
        }
        stockCodeTextField.setText("");
        changeStockCode(Util.getDisCode(code));
        tpanel.setSelectedIndex(0);
        activePanel.setActive(true);
        this.setFocus();
    }

    public void inactive() {
        this.commandController.unSubscribeCode(Util.formatAShareCode(securityCode), new Vector<String>(fieldSet), this);
        activePanel.setActive(false);
    }

    public IQTrapezoidTagPanel getTopPanel() {
        return tpanel;
    }

    @Override
    public void setColor() {

        Color titleBarBGColor = ResManager.getColor("AShareTitleBarBGColor", ResManager.STANDARD_COLOR_STYLE);
        Color selectedTabsBGColor = ResManager.getColor("SectorScreen.SelectedTabsBGColor",
                                                        ResManager.STANDARD_COLOR_STYLE);
        Color unselectedTabsBGColor = ResManager.getColor("ShHkSectorScreen.unselectedTabsBGColor",
                                                          ResManager.STANDARD_COLOR_STYLE);
        Color selectedTabFgColor = ResManager.getColor("SectorScreen.SelectedTabFgColor",
                                                       ResManager.STANDARD_COLOR_STYLE);
        Color unelectedTabFgColor = ResManager.getColor("SectorScreen.UnselectedTabFgColor",
                                                        ResManager.STANDARD_COLOR_STYLE);
        Color subTopPanelBgColor = ResManager.getColor("Top5IndustryBg", ResManager.STANDARD_COLOR_STYLE);
        Color selectedTagColor = ResManager.getColor("SectorScreen.tagPanelSelectedTagColor",
                                                     ResManager.STANDARD_COLOR_STYLE);

        secChiEngNameLabel.setForeground(ResManager.getColor("AShareTitleTextColor"));
        tpanel.setBackground(titleBarBGColor);
        tpanel.setUnSelectedTabBgColor(unselectedTabsBGColor);
        tpanel.setUnSelectedTagTitleColor(unelectedTabFgColor);

        tpanel.setSelectedTabBgColor(selectedTabsBGColor);
        tpanel.setSelectedTagTitleColor(selectedTabFgColor);
        tpanel.setSectorScreenSelectedTagColor(selectedTagColor);

//        printButton.setIcon(new ImageIcon(this.getClass().getClassLoader()
//                .getResource("resource/images/chart/printer_on.gif")));
        printIcon=new ImageIcon(this.getClass().getClassLoader().getResource("resource/images/chart/printer_on.gif"));
        printIcon. setImage(printIcon.getImage()
                .getScaledInstance(Math.max((int) (printIcon.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (printIcon.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
        printButton.setIcon(printIcon);
        
        topRightPanel.setBackground(titleBarBGColor);
        topPanel.setBackground(ResManager.getColor("topFiftyHeadBGColor", ResManager.STANDARD_COLOR_STYLE));

        subTopPanel.setBackground(subTopPanelBgColor);

        displayPanel.setColor();

        cdSearchJPanel.setColor();
    }

    @Override
    public void setFont() {
        Font pinYinSrhFont = ResManager.getFont("PinYinSrhFont",autoResizeRatio);
        Font wordFont = ResManager.getFont("FieldTitleFont",autoResizeRatio);

        stockCodeTextField.setFont(pinYinSrhFont);

        secChiEngNameLabel.setLastStrFont(wordFont);

        tpanel.setTitleFont(ResManager.getFont("Company.TabTitleFont",autoResizeRatio));
        displayPanel.setFont();
        secChiEngNameLabel.setSecCodeBaseFont(ResManager.getFont("SecCdFont",autoResizeRatio));
        secChiEngNameLabel.setChiNameBaseFont(ResManager.getFont("SecChineseNameFont4MQnCQ",autoResizeRatio));
        secChiEngNameLabel.setEngNameBaseFont(ResManager.getFont("SecEnglishNameFont",autoResizeRatio));
        secChiEngNameLabel.setCodeHeaderTypeFont(ResManager.getFont("SecChineseNameFont4MQnCQ",autoResizeRatio));
    }

    @Override
    public void setText() {
        List<String> titleList = tpanel.getTitles();
        titleList.clear();
        titleList.add(ResManager.getText("ShHkCompanyInfo.overviewCompanyInfo"));
        titleList.add(ResManager.getText("ShHkCompanyInfo.DividendRecords"));
        titleList.add(ResManager.getText("ShHkCompanyInfo.IncomeStatement"));
        titleList.add(ResManager.getText("ShHkCompanyInfo.FinancialPosition"));
        titleList.add(ResManager.getText("ShHkCompanyInfo.CashFlowStatement"));
        titleList.add(ResManager.getText("ShHkCompanyInfo.FinancialRatio"));

        tpanel.repaint();
        setTitle();
        secChiEngNameLabel.clearData();
        CommandController.getInstance().subscribeCode(Util.formatAShareCode(securityCode),
                                                      new Vector<String>(fieldSet), this);

        while (isWebPanelBusy()) {
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        displayPanel.setText();

        cdSearchJPanel.setText();
        secChiEngNameLabel.setLastStr(" " + "(" + tpanel.getTitles().get(tpanel.getSelectedIndex()) + ")");
    }

    /** Key action */
    public void keyPressed(int key) {
        long endTimeStamp = System.currentTimeMillis();
        if (endTimeStamp - beginTimeStamp < 600) {
            return;
        } else {

        }

        if (isWebPanelBusy()) {
            return;
        }

        switch (key) {
        case ScreenAction.KEY_DECIMAL:
            if (!stockCodeTextField.isFocusOwner()) {
                setFocus();
            }
            break;
        case ScreenAction.KEY_ADD:
            addPressed();
            beginTimeStamp = endTimeStamp;
            break;
        case ScreenAction.KEY_SUBTRANT:
            subtrantPressed();
            beginTimeStamp = endTimeStamp;
            break;
        case ScreenAction.KEY_DIVIDE:
            if (!stockCodeTextField.isFocusOwner()) {
                setFocus();
            }
            break;
        case ScreenAction.KEY_LEFT:
            leftArrowPressed();
            break;
        case ScreenAction.KEY_RIGHT:
            rightArrowPressed();
            break;
        default:
            break;
        }
    }

    public void setFocus() {
        super.setFocus();
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                if (!stockCodeTextField.requestFocusInWindow()) {
                    stockCodeTextField.requestFocus();
                }
            }
        });
    }

    @Override
    public void update(DataStruct dataStruct) {
        // XXX Auto-generated method stub
        if (dataStruct == null)
            return;
        if (dataStruct instanceof QuoteQueue && secChiEngNameLabel != null) {
            QuoteQueue queue = (QuoteQueue) dataStruct;
            QuoteStruct struct = queue.getStruct(0);
            if (!Util.getDisCode(struct.getCode()).equals(Util.getDisCode(this.securityCode))) {
                return;
            }
            Map<String, Object> map = struct.getFieldValueMap();
            Object value1 = map.get(ResManager.getFieldID("code"));
            Object value2 = map.get(ResManager.getFieldID("nameTChi"));
            Object value3 = map.get(ResManager.getFieldID("nameSChi"));
            Object value4 = map.get(ResManager.getFieldID("nameEng"));
            Object value5 = map.get(ResManager.getFieldID("prefixGBName"));
            if (value1 != null) {
                secChiEngNameLabel.refresh(ResManager.getFieldID("code"), value1);
            }
            if (value2 != null) {
                secChiEngNameLabel.refresh(ResManager.getFieldID("nameTChi"), value2);
            }
            if (value3 != null) {
                secChiEngNameLabel.refresh(ResManager.getFieldID("nameSChi"), value3);
            }
            if (value4 != null) {
                secChiEngNameLabel.refresh(ResManager.getFieldID("nameEng"), value4);
            }
            if (value5 != null) {
                secChiEngNameLabel.refresh(ResManager.getFieldID("prefixGBName"), value5);
            }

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

    private static RootPaneContainer getTopContainer(Component comp) {
        Container parent = comp.getParent();
        while (!(parent instanceof Window || parent instanceof Applet) && (parent != null)) {
            parent = parent.getParent();
        }
        return (RootPaneContainer) parent;
    }

    public static boolean isNum(String value) {
        boolean result = false;
        if (value != null) {
            result = value.matches("[0-9]+");
        }
        return result;
    }

    public void setCodeSearchVisible(boolean setVisible) {
        cdSearchJPanel.setVisible(setVisible);
    }

    public IQTrapezoidTagPanel getTpanel() {
        return tpanel;
    }

    public String getSecurityCode() {
        return this.securityCode;
    }

    public void addPressed() {
        setCodeSearchVisible(false);
        stockCodeTextField.setText("");
        if (displayPanel != null) {
            if ((getTotalPage() == 0) || (getTotalPage() == 1)) {
                if (displayPanel.getScrollPanel() != null) {
                    scrollPageIndex++;
                    // System.err.println("scrollpageIndex="+scrollPageIndex+" and totalScrollPage="+getScrollTotalPage());
                    if (scrollPageIndex > getScrollTotalPage()) {
                        displayPanel.getScrollPanel().getVerticalScrollBar().setValue(0);
                        scrollPageIndex = getScrollPageIndex();
                    } else {
                        displayPanel.getScrollPanel().scroll(SwingConstants.VERTICAL, 1);
                    }
                }
            } else {
                if (getTotalPage() > 1) {
                    pageIndex++;
                    displayPanel.setWebPage();
                }
            }
        }
    }

    public void subtrantPressed() {
        setCodeSearchVisible(false);
        stockCodeTextField.setText("");
        if (displayPanel != null) {
            if ((getTotalPage() == 0) || (getTotalPage() == 1)) {
                if (displayPanel.getScrollPanel() != null) {
                    displayPanel.getScrollPanel().scroll(SwingConstants.VERTICAL, -1);
                }
            } else {
                if (getTotalPage() > 1) {
                    pageIndex--;
                    displayPanel.setWebPage();
                }
            }
        }
    }

    public void leftArrowPressed() {
        setCodeSearchVisible(false);
        stockCodeTextField.setText("");
        if (displayPanel != null) {
            if (displayPanel.getScrollPanel() != null) {
                displayPanel.getScrollPanel().scroll(SwingConstants.HORIZONTAL, -1);
            }
        }
    }

    public void rightArrowPressed() {
        setCodeSearchVisible(false);
        stockCodeTextField.setText("");
        if (displayPanel != null) {
            if (displayPanel.getScrollPanel() != null) {
                displayPanel.getScrollPanel().scroll(SwingConstants.HORIZONTAL, 1);
            }
        }
    }

    public boolean needTransCode() {
        return true;
    }

    public void dividPressed() {
        setCodeSearchVisible(false);
        stockCodeTextField.setText("");
        int totalTape = tpanel.getTitles().size();
        int tapeIndexSelected = tpanel.getSelectedIndex();

        tapeIndexSelected = (tapeIndexSelected + 1) % totalTape;

        tpanel.setSelectedIndex(tapeIndexSelected);
    }

    public boolean isWebPanelBusy() {
        boolean isWebBusy = false;
        webPanThread = displayPanel.getT();

        if ((webPanThread != null) && (webPanThread.isAlive()) && !displayPanel.isSetPgDone()) {

            killThreadTimeStamp = System.currentTimeMillis();
            // need stop thread when wait longer than max wait time
            if (killThreadTimeStamp - threadAliveTimeStamp > THREAD_MAX_WAIT_TIME) {
                try {
                    webPanThread.interrupt();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                threadAliveTimeStamp = killThreadTimeStamp;
                // isWebBusy = false;
            } else {
                isWebBusy = true;
            }
        } else {
            threadAliveTimeStamp = killThreadTimeStamp;
        }

        return isWebBusy;
    }

    private void changeSubTab() {
        pageIndex = 1;
        secChiEngNameLabel.setLastStr(" " + "(" + tpanel.getTitles().get(tpanel.getSelectedIndex()) + ")");
        displayPanel.setWebPage();
        this.revalidate();
        this.repaint();
        this.setFocus();
    }

    public int getTotalPage() {
        return totalPage;
    }

    public int getScrollTotalPage() {
        return scrollTotalPage;
    }

    public void setTotalPage(int totalPage) {
        if ((totalPage != 0) && (totalPage != 1)) {
            displayPanel.getScrollPanel().getVerticalScrollBar().removeAdjustmentListener(adjustmentListener);
            String pageNumberString = ResManager.getText("CompanyInfo.headerPageNo");
            pageNumberString = pageNumberString.replace("pageIndex", "" + getPageIndex());
            pageNumberString = pageNumberString.replace("totalPage", "" + totalPage);
            secChiEngNameLabel.setLastStr(" " + "(" + tpanel.getTitles().get(tpanel.getSelectedIndex()) + ")" + " "
                    + pageNumberString);

            this.totalPage = totalPage;
        } else {
            secChiEngNameLabel.setLastStr(" " + "(" + tpanel.getTitles().get(tpanel.getSelectedIndex()) + ")");
        }
    }

    public int getPageIndex() {
        if (pageIndex <= 0)
            pageIndex += getTotalPage();
        if (getTotalPage() == 0)
            return 1;
        else if (pageIndex % getTotalPage() == 0)
            return getTotalPage();
        else
            return pageIndex % getTotalPage();

    }

    public int getScrollPageIndex() {
        if (scrollPageIndex <= 0)
            scrollPageIndex += getScrollTotalPage();
        if (getScrollTotalPage() == 0)
            return 1;
        else if (scrollPageIndex % getScrollTotalPage() == 0)
            return getScrollTotalPage();
        else
            return scrollPageIndex % getScrollTotalPage();

    }

    public void setPageIndex(int pageIndex) {
        this.pageIndex = pageIndex;
    }

    public long getThreadAliveTimeStamp() {
        return threadAliveTimeStamp;
    }

    public void setThreadAliveTimeStamp(long threadAliveTimeStamp) {
        this.threadAliveTimeStamp = threadAliveTimeStamp;
    }

    public void setScrollPage(AdjustmentEvent e) {
        int visibleHeight = 0;
        int currentHeight = 0;
        int maxHeight = 0;

        if (e == null) {
            visibleHeight = displayPanel.getScrollPanel().getVerticalScrollBar().getVisibleAmount();
            currentHeight = displayPanel.getScrollPanel().getVerticalScrollBar().getValue();
            maxHeight = displayPanel.getScrollPanel().getVerticalScrollBar().getMaximum();
        } else {
            visibleHeight = e.getAdjustable().getVisibleAmount();
            currentHeight = e.getAdjustable().getValue();
            maxHeight = e.getAdjustable().getMaximum();
        }
        if ((visibleHeight == 0) || (maxHeight == 0)) {
            return;
        }
        int totalPage = maxHeight % visibleHeight == 0 ? (maxHeight / visibleHeight) : (maxHeight / visibleHeight + 1);
        this.scrollTotalPage = totalPage;

        int currentPage = currentHeight % visibleHeight == 0 ? (currentHeight / visibleHeight) : (currentHeight
                / visibleHeight + 1);
        currentPage = currentPage + 1;
        String pageNumberString = ResManager.getText("CompanyInfo.headerPageNo");
        pageNumberString = pageNumberString.replace("pageIndex", "" + currentPage);
        pageNumberString = pageNumberString.replace("totalPage", "" + totalPage);
        if (totalPage > 1) {
            secChiEngNameLabel.setLastStr(" " + "(" + tpanel.getTitles().get(tpanel.getSelectedIndex()) + ")" + " "
                    + pageNumberString);
        } else {
            secChiEngNameLabel.setLastStr(" " + "(" + tpanel.getTitles().get(tpanel.getSelectedIndex()) + ")");
        }

    }

    public void changeSecurityCode4CodeSearchPanel(String StockCode) {
        if (isWebPanelBusy())
            return;
        if (Util.validateCode(StockCode) && !StaticDataController.isAShareCode(StockCode)) {
            IQController.getInstance().userPressedMenuitem(IQClient.COMPINFO_ID,
                                                           IQController.putCode(IQClient.COMPINFO_ID, StockCode));
        } else {
            changeStockCode(Util.getDisCode(StockCode));
            stockCodeTextField.setText("");
            changeSubTab();
        }
    }

    public void reloadExceptionPage() {
        int reloadCurrIndex = this.currSelectedIndex;
        this.currSelectedIndex = -1;

        tpanel.setSelectedIndex(reloadCurrIndex);

    }

    @Override
    public JTextField getTextField() {
        return stockCodeTextField;
    }

}
