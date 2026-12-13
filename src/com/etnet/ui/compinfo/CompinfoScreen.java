package com.etnet.ui.compinfo;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.UnResizableTableLayout;

import java.applet.Applet;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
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
import java.util.List;
import java.util.Map;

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
import javax.swing.border.BevelBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.Document;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.companyInfo.ShHkCompanyInfoScreen;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.FunctionView;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.componets.IQTrapezoidTagPanel;
import com.etnet.ui.componets.ScalePanel;
import com.etnet.ui.monitorlist.CodeSearchJPanel;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.Formatter;
import com.etnet.ui.util.KeyIgnorDocument;
import com.etnet.ui.util.PrintUtilities;

public class CompinfoScreen extends Screen {
    private JPanel topPanel = new JPanel();
    private IQTextField stockCodeTextField = new IQTextField();
    // private IQLabel securityNameLabel = new IQLabel();
    // private IQLabel securityCodeLabel = new IQLabel();
    public CodeSearchJPanel cdSearchJPanel;
    private String securityCode = StaticConst.DEFAULTCODE_HK;

    private JPanel currentPanel = new JPanel();
    private JPanel topRightPanel = new JPanel();
    private IQTrapezoidTagPanel tpanel;

    private IQButton printButton = new IQButton();
    private DisplayPanel displayPanel;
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

    private ArrayList<ArrayList<String>> headerHints = new ArrayList<ArrayList<String>>();
    private ArrayList<String> currentHeaderHint = null;
    public IQLabel headerHintLabel = new IQLabel();
    private ArrayList<ArrayList<String>> headerContents = new ArrayList<ArrayList<String>>();
    private ArrayList<String> currentHeaderContent = null;
    private IQLabel headerContentLabel = new IQLabel();

    private Thread webPanThread = null;

    private int subSelectedIndex = 0;
    private int totalPage = 0;
    private int pageIndex = 1;
    private int scrollTotalPage = 0;
    private int scrollPageIndex = 1;

    private AdjustmentListener adjustmentListener = new AdjustmentListener() {

        public void adjustmentValueChanged(AdjustmentEvent arg0) {
            setScrollPage(arg0);
        }

    };

    public AdjustmentListener getAdjustmentListener() {
        return adjustmentListener;
    }

    public CompinfoScreen(Integer ID) {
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
            frame.setTitle(ResManager.getText("CompanyInfo.frameTitle"));
        }
    }

    public void createGUI() {
        cdSearchJPanel = new CodeSearchJPanel(this, true);
        cdSearchJPanel.getCurrSelectedTab().setVisible(true);
        tpanel = new IQTrapezoidTagPanel() {
            /**
             * init panel
             */
            public void createGUI() {
                this.setSectorScreen(true);
                this.setTagHeight(23);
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

        displayPanel = new DisplayPanel(this);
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
                { 5 / width, 60 / width, 10 / width, 365 / width, UnResizableTableLayout.FILL, 10 / width, 310 / width,
                        10 / width }, { 5 / topPanelHeight, UnResizableTableLayout.FILL, 5 / topPanelHeight } };
        topPanel.setLayout(new UnResizableTableLayout(topPanelSize));
        headerContentLabel.setHorizontalAlignment(SwingConstants.LEFT);
        headerHintLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        topPanel.add(stockCodeTextField, "1,1");
        topPanel.add(headerContentLabel, "3,1");
        topPanel.add(headerHintLabel, "6,1");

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

        stockCodeTextField.setDocument(new KeyIgnorDocument(ResManager.getIgnorKeys(IQClient.COMPINFO_ID)));
        InputMap inputMap = stockCodeTextField.getInputMap(WHEN_FOCUSED);
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "null");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "null");

        KeyStroke ks_space = KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0);
        stockCodeTextField.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_space, "space");
        stockCodeTextField.getActionMap().put("space", new SpaceAction());

        stockCodeTextField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                topContainer = getTopContainer(CompinfoScreen.this);

                if (topContainer == null) {
                    return;
                }
                layeredPane = topContainer.getLayeredPane();
                Point p = ResManager.getRBPoint(topContainer, CompinfoScreen.this);
                if (layeredPane != null) {
                    // if input is stock, no code search
                    if (isNum(stockCodeTextField.getText())) {
                        setCodeSearchVisible(false);
                        return;
                    }
                    int x = (int) p.getX() - getWidth() + stockCodeTextField.getX() - 8;
                    int y = stockCodeTextField.getY() + stockCodeTextField.getHeight()
                            + CompinfoScreen.this.getTopPanel().getHeight() + 5;
                    // if (IQClient.startFromMIQ) {
                    // y = (int) p.getY() + stockCodeTextField.getHeight() + 6;
                    // } else {
                    // y = (int) p.getY();
                    // }

                    // int y = IndustryConstituentsPanel.this.getHeight() + stockCodeTextField.getHeight() + 15;
                    // cdSearchJPanel.setBounds(x, y, (int)(getWidth()/2),
                    // (int)(IQClient.PARENT_FRAME.getHeight()/2.6));
                    // cdSearchJPanel.setBounds(x, y, (int)(getWidth()/2.0),
                    // (int)(IQClient.HEIGHT/3.0D*((TableLayout)getLayout()).ratio));
                    // cdSearchJPanel.codeSearchListTablePanel.renderer.tableRatio = 0.0;

                    cdSearchJPanel.setBounds(x, y, (int) (getWidth() / 2.4),
                                             (int) (IQClient.HEIGHT / 3.0D * ((TableLayout) getLayout()).ratio));

                    // cdSearchJPanel.setBounds(x, y, (int) (370), (int) (690 / 3.1));

                    cdSearchJPanel.getCurrSelectedTab().highlightRow = 0;
                    cdSearchJPanel.getCurrSelectedTab().setTableInfocus(false);
                    // cdSearchJPanel.codeSearchListTablePanel.setHighlightString(stockCodeTextField.getText()
                    // .toUpperCase());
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
                        decimalPressed();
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
                    // cdSearchJPanel.codeSearchListTablePanel.query(stockCodeTextField.getText().toUpperCase(), null,
                    // "");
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
                    cdSearchJPanel.query(stockCodeTextField.getText().toUpperCase(), getCode());
                }
            }

            public void removeUpdate(DocumentEvent e) {
                if (!"".equals(stockCodeTextField.getText()) && stockCodeTextField.getText() != null) {
                    if (isNum(stockCodeTextField.getText()))
                        return;
                    cdSearchJPanel.query(stockCodeTextField.getText().toUpperCase(), getCode());
                }
            }
        });

        stockCodeTextField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String stockCode = stockCodeTextField.getText().trim();
                stockCodeTextField.setText("");
                if (!stockCode.equals("") && !isWebPanelBusy()) {
                    // setCodeSearchVisible(false);
                    if (StaticDataController.isAShareCode(stockCode)) {
                        IQController.getInstance()
                                .userPressedMenuitem(IQClient.SH_ASHARES_COMP_INFO_ID,
                                                     IQController.putCode(IQClient.SH_ASHARES_COMP_INFO_ID, stockCode));
                    } else {
                        CompinfoScreen.this.changeStockCode(stockCode);

                        if ((CompinfoScreen.this.getTpanel().getSelectedIndex() == 4)
                                || (CompinfoScreen.this.getTpanel().getSelectedIndex() == 5)) {
                            tpanel.setSelectedIndex(0);
                        } else {
                            changeSubTab();
                        }
                    }

                }

            }
        });

        activePanel = displayPanel;

    }

    public void changeStockCode(String stockCode) {
        if (Util.validateCode(stockCode)) {
            stockCode = Util.codeTrim(stockCode);
            if ((stockCode != null) && (!stockCode.equals(""))) {
                securityCode = stockCode;
                String codeText = Formatter.format5DigitCode(securityCode) + " "
                        + Util.getSecName(securityCode, ResManager.getLanguage()) + " ("
                        + tpanel.getTitles().get(tpanel.getSelectedIndex()) + ") ";
                headerContentLabel.setText(codeText);
                subSelectedIndex = 0;
            }
        } else {
            cdSearchJPanel.getCurrSelectedTab().changeDefaultCode();
        }
    }

    public void changeTab(int nextSelectedIndex) {

        if (isWebPanelBusy()) {
            return;
        }

        switch (nextSelectedIndex) {
        case 0:
            screenType = StaticConst.SCREEN_TYPE_COMPINFO_OVERVIEW;
            break;
        case 1:
            screenType = StaticConst.SCREEN_TYPE_COMPINFO_DIVIDEND;
            break;
        case 2:
            screenType = StaticConst.SCREEN_TYPE_COMPINFO_RESULTANNOUNCEMENT;
            break;
        case 3:
            screenType = StaticConst.SCREEN_TYPE_COMPINFO_SHORTSELL;
            break;
        case 4:
            screenType = StaticConst.SCREEN_TYPE_COMPINFO_IPOOVERVIEW;
            break;
        case 5:
            screenType = StaticConst.SCREEN_TYPE_COMPINFO_ECONDATA;
            break;
        default:
            screenType = StaticConst.SCREEN_TYPE_COMPINFO_OVERVIEW;
            break;
        }

        if (nextSelectedIndex != this.currSelectedIndex) {
            this.currSelectedIndex = nextSelectedIndex;
            subSelectedIndex = 0;
            scrollPageIndex = 1; // newly add by stephen
            pageIndex = 1;
            totalPage = 0;
            currentHeaderHint = headerHints.get(this.currSelectedIndex);
            currentHeaderContent = headerContents.get(this.currSelectedIndex);

            changeSubTab();
            this.revalidate();
            this.repaint();
        }
    }

    public static void main(String[] args) {
        JFrame f = new JFrame();
        Container c = f.getContentPane();
        double size[][] = { { UnResizableTableLayout.FILL }, { UnResizableTableLayout.FILL } };
        c.setLayout(new UnResizableTableLayout(size));
        JPanel j1 = new ScalePanel();
        c.add(j1, "0,0");

        j1.setLayout(new UnResizableTableLayout(size));
        j1.add(new CompinfoScreen(999999), "0,0");

        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setSize(new Dimension(700 + 8, 700 + 30));
        f.setVisible(true);
    }

    public void active(String code) {
        if (isWebPanelBusy()) {
            return;
        }

        tpanel.setSelectedIndex(tpanel.getSelectedIndex());
    }

    public void active(Map<Object, Object> linkInfoMap) {
        FunctionView view = IQController.getInstance().getFunctionViewMap().get(IQClient.SH_ASHARES_COMP_INFO_ID);
        if ((view != null) && (view instanceof ShHkCompanyInfoScreen)) {
            ((ShHkCompanyInfoScreen) view).inactive();
            ((ShHkCompanyInfoScreen) view).frame.setVisible(false);
        }
        Object option = linkInfoMap.get(StaticConst.SCREENPARAM_OPTION);
        String code = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
        currSelectedIndex = -1;

        if (code == null || StaticDataController.isAShareCode(code)) {
            code = securityCode;
        }

        stockCodeTextField.setText("");

        if (option == StaticConst.SCREENOPTION_COMPINFO_OVERVIEW) {
            changeStockCode(code);
            tpanel.setSelectedIndex(0);

        } else if (option == StaticConst.SCREENOPTION_COMPINFO_DIVIDEND) {
            changeStockCode(code);
            tpanel.setSelectedIndex(1);

        } else if (option == StaticConst.SCREENOPTION_COMPINFO_RESULTANNOUNCEMENT) {
            changeStockCode(code);
            tpanel.setSelectedIndex(2);

        } else if (option == StaticConst.SCREENOPTION_COMPINFO_SHORTSELL) {
            changeStockCode(code);
            tpanel.setSelectedIndex(3);

        } else if (option == StaticConst.SCREENOPTION_COMPINFO_IPOOVERVIEW) {
            changeStockCode(code);
            tpanel.setSelectedIndex(4);

        } else if (option == StaticConst.SCREENOPTION_COMPINFO_ECONDATA) {
            changeStockCode(code);
            tpanel.setSelectedIndex(5);
        } else {
            changeStockCode(code);
            tpanel.setSelectedIndex(0);
        }
        activePanel.setActive(true);
    }

    public void inactive() {
        activePanel.setActive(false);
    }

    public IQTrapezoidTagPanel getTopPanel() {
        return tpanel;
    }

    @Override
    public void setColor() {

        Color titleBarBGColor = ResManager.getColor("TitleBarBGColor", ResManager.STANDARD_COLOR_STYLE);
        Color selectedTabsBGColor = ResManager.getColor("SectorScreen.SelectedTabsBGColor",
                                                        ResManager.STANDARD_COLOR_STYLE);
        Color unselectedTabsBGColor = ResManager.getColor("SectorScreen.UnselectedTabsBGColor",
                                                          ResManager.STANDARD_COLOR_STYLE);
        Color selectedTabFgColor = ResManager.getColor("SectorScreen.SelectedTabFgColor",
                                                       ResManager.STANDARD_COLOR_STYLE);
        Color unelectedTabFgColor = ResManager.getColor("SectorScreen.UnselectedTabFgColor",
                                                        ResManager.STANDARD_COLOR_STYLE);
        Color subTopPanelBgColor = ResManager.getColor("Top5IndustryBg", ResManager.STANDARD_COLOR_STYLE);
        Color selectedTagColor = ResManager.getColor("SectorScreen.tagPanelSelectedTagColor",
                                                     ResManager.STANDARD_COLOR_STYLE);

        headerContentLabel.setForeground(ResManager.getColor("codeTextLabelColor", ResManager.STANDARD_COLOR_STYLE));
        headerHintLabel.setForeground(ResManager.getColor("codeTextLabelColor", ResManager.STANDARD_COLOR_STYLE));

        tpanel.setBackground(titleBarBGColor);
        tpanel.setUnSelectedTabBgColor(unselectedTabsBGColor);
        tpanel.setUnSelectedTagTitleColor(unelectedTabFgColor);

        tpanel.setSelectedTabBgColor(selectedTabsBGColor);
        tpanel.setSelectedTagTitleColor(selectedTabFgColor);
        tpanel.setSectorScreenSelectedTagColor(selectedTagColor);

        printButton.setIcon(new ImageIcon(this.getClass().getClassLoader()
                .getResource("resource/images/chart/printer_on.gif")));
        topRightPanel.setBackground(titleBarBGColor);
        topPanel.setBackground(ResManager.getColor("topFiftyHeadBGColor", ResManager.STANDARD_COLOR_STYLE));

        subTopPanel.setBackground(subTopPanelBgColor);

        displayPanel.setColor();

    }

    @Override
    public void setFont() {
        Font pinYinSrhFont = ResManager.getFont("PinYinSrhFont");
        Font wordFont = ResManager.getFont("FieldTitleFont");

        stockCodeTextField.setFont(pinYinSrhFont);
        headerContentLabel.setFont(wordFont);
        headerHintLabel.setFont(wordFont);

        tpanel.setTitleFont(ResManager.getFont("Company.TabTitleFont"));
        displayPanel.setFont();
    }

    @Override
    public void setText() {
        List<String> titleList = tpanel.getTitles();
        titleList.clear();
        titleList.add(ResManager.getText("CompanyInfo.overviewCompanyInfo"));
        titleList.add(ResManager.getText("CompanyInfo.dividendAnnouncement"));
        titleList.add(ResManager.getText("CompanyInfo.resultAnnouncement"));
        titleList.add(ResManager.getText("CompanyInfo.shortSellRecord"));
        titleList.add(ResManager.getText("CompanyInfo.IPOOverview"));
        titleList.add(ResManager.getText("CompanyInfo.econData"));

        ArrayList<String> tempArray = null;

        tpanel.repaint();
        setTitle();
        String codeText = Formatter.format5DigitCode(securityCode) + " "
                + Util.getSecName(securityCode, ResManager.getLanguage()) + " ("
                + tpanel.getTitles().get(tpanel.getSelectedIndex()) + ") ";
        headerContentLabel.setText(codeText);

        headerHints.clear();
        headerHints.add(null);
        tempArray = new ArrayList<String>();
        tempArray.clear();
        tempArray.add(ResManager.getText("CompanyInfo.dividendAnnouncementHeaderHint0"));
        tempArray.add(ResManager.getText("CompanyInfo.dividendAnnouncementHeaderHint1"));
        headerHints.add(tempArray);
        tempArray = new ArrayList<String>();
        tempArray.clear();
        tempArray.add(ResManager.getText("CompanyInfo.resultAnnouncementHeaderHint0"));
        tempArray.add(ResManager.getText("CompanyInfo.resultAnnouncementHeaderHint1"));
        headerHints.add(tempArray);
        tempArray = new ArrayList<String>();
        tempArray.clear();
        tempArray.add(ResManager.getText("CompanyInfo.shortSellRecordHeaderHint0"));
        tempArray.add(ResManager.getText("CompanyInfo.shortSellRecordHeaderHint1"));
        headerHints.add(tempArray);
        headerHints.add(null);
        tempArray = new ArrayList<String>();
        tempArray.clear();
        tempArray.add(ResManager.getText("CompanyInfo.econDataHeaderHint0"));
        tempArray.add(ResManager.getText("CompanyInfo.econDataHeaderHint1"));
        headerHints.add(tempArray);

        headerContents.clear();
        headerContents.add(null);
        tempArray = new ArrayList<String>();
        tempArray.clear();
        tempArray.add(null);
        tempArray.add(ResManager.getText("CompanyInfo.dividendAnnouncementHeaderContent"));
        headerContents.add(tempArray);
        tempArray = new ArrayList<String>();
        tempArray.clear();
        tempArray.add(null);
        tempArray.add(ResManager.getText("CompanyInfo.resultAnnouncementHeaderContent"));
        headerContents.add(tempArray);
        tempArray = new ArrayList<String>();
        tempArray.clear();
        tempArray.add(null);
        tempArray.add(ResManager.getText("CompanyInfo.shortSellHeaderContent"));
        headerContents.add(tempArray);
        tempArray = new ArrayList<String>();
        tempArray.clear();
        tempArray.add(ResManager.getText("CompanyInfo.IPOHeaderContent"));
        headerContents.add(tempArray);
        tempArray = new ArrayList<String>();
        tempArray.clear();
        tempArray.add(ResManager.getText("CompanyInfo.econDataHeaderContent0"));
        tempArray.add(ResManager.getText("CompanyInfo.econDataHeaderContent1"));
        headerContents.add(tempArray);

        currentHeaderContent = headerContents.get(CompinfoScreen.this.getTpanel().getSelectedIndex());
        currentHeaderHint = headerHints.get(CompinfoScreen.this.getTpanel().getSelectedIndex());

        if (currentHeaderHint != null) {
            if (currentHeaderHint.get(getSubSelectedIndex()) != null) {
                headerHintLabel.setText(currentHeaderHint.get(getSubSelectedIndex()));
            }
        }
        String contentMessage = null;
        if (currentHeaderContent != null) {
            contentMessage = currentHeaderContent.get(getSubSelectedIndex());
        }
        if (contentMessage != null) {
            headerContentLabel.setText(currentHeaderContent.get(getSubSelectedIndex()));
        } else {
            codeText = Formatter.format5DigitCode(securityCode) + " "
                    + Util.getSecName(securityCode, ResManager.getLanguage()) + " ("
                    + tpanel.getTitles().get(tpanel.getSelectedIndex()) + ") ";
            headerContentLabel.setText(codeText);
        }

        while (isWebPanelBusy()) {
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        displayPanel.setText();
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
        if (!stockCodeTextField.requestFocusInWindow()) {
            stockCodeTextField.requestFocus();
        }
    }

    @Override
    public void update(DataStruct dataStruct) {
        // XXX Auto-generated method stub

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

    // public IQTextField getStockCodeTextField() {
    // return stockCodeTextField;
    // }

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

    public void decimalPressed() {
        setCodeSearchVisible(false);
        stockCodeTextField.setText("");
        if ((currentHeaderContent != null) && (currentHeaderContent.size() >= 2)) {
            subSelectedIndex++;
            changeSubTab();
        }

    }

    /**
     * Added by Stephen to avoid both change tab & webPan.setPage by mouse click or by press / or . or stock code or *9x
     * There are stop thread machanism when access max waiting time
     */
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
        // XXX Auto-generated method stub
        if (currentHeaderHint == null) {
            headerHintLabel.setText("");
        }
        pageIndex = 1;
        String contentMessage = null;
        if (currentHeaderContent != null) {
            contentMessage = currentHeaderContent.get(getSubSelectedIndex());
        }
        if (contentMessage != null) {
            headerContentLabel.setText(currentHeaderContent.get(getSubSelectedIndex()));
        } else {
            String codeText = Formatter.format5DigitCode(securityCode) + " "
                    + Util.getSecName(securityCode, ResManager.getLanguage()) + " ("
                    + tpanel.getTitles().get(tpanel.getSelectedIndex()) + ") ";
            headerContentLabel.setText(codeText);
        }
        if (currentHeaderHint != null) {
            headerHintLabel.setText(currentHeaderHint.get(getSubSelectedIndex()));
        } else {
            headerHintLabel.setText("");
        }

        displayPanel.setWebPage();
        this.revalidate();
        this.repaint();
        this.setFocus();
    }

    public int getSubSelectedIndex() {
        if (currentHeaderHint == null)
            return 0;
        else
            return subSelectedIndex % this.currentHeaderHint.size();
    }

    public void setSubSelectedIndex(int subSelectedIndex) {
        this.subSelectedIndex = subSelectedIndex;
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
            String headerContent = "";
            if (currentHeaderContent != null) {
                if (currentHeaderContent.get(getSubSelectedIndex()) != null) {
                    headerContent = currentHeaderContent.get(getSubSelectedIndex());
                }
            }
            if (headerContent.equals("")) {
                String codeText = Formatter.format5DigitCode(securityCode) + " "
                        + Util.getSecName(securityCode, ResManager.getLanguage()) + " ("
                        + tpanel.getTitles().get(tpanel.getSelectedIndex()) + ") ";
                headerContent = codeText;

            }
            String pageNumberString = ResManager.getText("CompanyInfo.headerPageNo");
            pageNumberString = pageNumberString.replace("pageIndex", "" + getPageIndex());
            pageNumberString = pageNumberString.replace("totalPage", "" + totalPage);

            headerContentLabel.setText(headerContent + " " + pageNumberString);
            this.totalPage = totalPage;
        }
        // else {
        // default adjustmentListener(AdjustmentEvent) setScrollPage(arg0)
        // has triggered before PropertyChange=="page";
        // }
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
        String headerContent = "";
        if (currentHeaderContent != null) {
            if (currentHeaderContent.get(getSubSelectedIndex()) != null) {
                headerContent = currentHeaderContent.get(getSubSelectedIndex());
            }
        }
        if (headerContent.equals("")) {
            String codeText = Formatter.format5DigitCode(securityCode) + " "
                    + Util.getSecName(securityCode, ResManager.getLanguage()) + " ("
                    + tpanel.getTitles().get(tpanel.getSelectedIndex()) + ") ";
            headerContent = codeText;

        }
        String pageNumberString = ResManager.getText("CompanyInfo.headerPageNo");
        pageNumberString = pageNumberString.replace("pageIndex", "" + currentPage);
        pageNumberString = pageNumberString.replace("totalPage", "" + totalPage);
        if (totalPage > 1) {
            headerContentLabel.setText(headerContent + " " + pageNumberString);
        } else {
            headerContentLabel.setText(headerContent);
        }

    }

    public void changeSecurityCode4CodeSearchPanel(String StockCode) {
        if (isWebPanelBusy())
            return;
        if (StaticDataController.isAShareCode(StockCode)) {
            IQController.getInstance().userPressedMenuitem(
                                                           IQClient.SH_ASHARES_COMP_INFO_ID,
                                                           IQController.putCode(IQClient.SH_ASHARES_COMP_INFO_ID,
                                                                                StockCode));
        } else {
            changeStockCode(Util.getDisCode(StockCode));
            stockCodeTextField.setText("");
            if ((CompinfoScreen.this.getTpanel().getSelectedIndex() == 4)
                    || (CompinfoScreen.this.getTpanel().getSelectedIndex() == 5)) {

                tpanel.setSelectedIndex(0);
            } else {
                changeSubTab();
            }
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
