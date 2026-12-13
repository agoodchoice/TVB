package com.etnet.ui.futures.futuresquotation;

import info.clearthought.layout.TableLayout;

import java.applet.Applet;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Point;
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
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.AbstractAction;
import javax.swing.ButtonGroup;
import javax.swing.ComboBoxEditor;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.RootPaneContainer;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.Document;

import com.etnet.client.IQClient;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.HandCursorLabelMouseListener;
import com.etnet.ui.comm.ToolKitMouseEvent;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQImageLabel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQLabel_Extend;
import com.etnet.ui.componets.IQRadioButton;
import com.etnet.ui.futures.futuresquotation.bean.SingleFutureListInfo;
import com.etnet.ui.monitorlist.CodeSearchJPanel;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.FutureUtilities;
import com.etnet.ui.util.KeyIgnorDocument;

public class TopPanel extends InnerPanel {

    IQComboBox indexComboBox = new IQComboBox();
    ComboBoxEditor comboBoxEditor;
    JTextField textField;
    int comboxindex = 0;

    protected boolean dataInitDone = false;
    List<String> indexAndStockCodeList = new Vector<String>();;
    Vector<String> indexAndStockNameList = new Vector<String>();;
    DefaultComboBoxModel dateModel;
    String code;

    // Edited By Kenneth, For AHFT v6.9
    private String AHFTLabelString;
    private String AHFTLabelAHFTString;
    private Font AHFTLabelFont;
    private Color AHFTLabelColor = Color.WHITE;

    private IQRadioButton chartButton = new IQRadioButton();
    private IQLabel chartLabel = new IQLabel();
    private IQRadioButton AHFTButton = new IQRadioButton();
    private IQLabel AHFTLabel = new IQLabel();
    private ButtonGroup buttonGroup = new ButtonGroup();

    protected IQImageLabel future_T_linkage = new IQImageLabel();
    private IQImageLabel future_T1_linkage = new IQImageLabel();
    protected IQImageLabel future_Chart_linkage = new IQImageLabel();
    private Boolean currAHFTStatus = null;

    private String chartLabelString;
    private String chartLabelAHFTString;
    private boolean haveDecimalFunction;

    public boolean changeAHFTButtonState(boolean onOff) {
        if (!screen.getAHFTAvailable()) {
            chartButton.setSelected(true);
            return false;
        } else {
            chartButton.setSelected(true);
            AHFTButton.setSelected(onOff);
            showChartLinkage();
            return true;
        }

    }

    public boolean changeAHFTButtonAvailable() {
        this.AHFTButton.setVisible(false);
        this.AHFTLabel.setVisible(false);
        currAHFTStatus = null;
        if ((screen == null) || !(screen instanceof FuturesQuotationScreen)) {
            return false;
        }
        if (screen.getAHFTAvailable()) {
            this.AHFTButton.setVisible(true);
            this.AHFTLabel.setVisible(true);
        }

        this.repaint();
        this.revalidate();
        return true;
    }

    public void showChartLinkage() {

        String AHFTCode = "";
        boolean bShow_t_chart = false;
        boolean bShow_t1_chart = false;

        if (Util.isAHFTIndex(this.code)) {
            AHFTCode = Util.getAHFTKeyByValue(this.code);
            bShow_t_chart = FutureUtilities.isFutureIndexCodeInChartScreenList(AHFTCode);
            bShow_t1_chart = FutureUtilities.isFutureIndexCodeInChartScreenList(this.code);
        } else {
            AHFTCode = Util.getAHFTCode(this.code);
            bShow_t_chart = FutureUtilities.isFutureIndexCodeInChartScreenList(this.code);
            bShow_t1_chart = FutureUtilities.isFutureIndexCodeInChartScreenList(AHFTCode);
        }

        future_T_linkage.setVisible(bShow_t_chart);
        future_T1_linkage.setVisible(bShow_t1_chart);
        this.changeLayout();
    }

    public void changeLayout() {
        if (!future_T1_linkage.isVisible()) {
            tableLayout.setColumn(10, 0);
            tableLayout.setColumn(11, 0);
        } else {
            tableLayout.setColumn(10, 15 / width);
            tableLayout.setColumn(11, 82 / width);
        }

        if (!future_T_linkage.isVisible()) {
            tableLayout.setColumn(12, 0);
            tableLayout.setColumn(13, 0);
        } else {
            tableLayout.setColumn(12, 7 / width);
            tableLayout.setColumn(13, 85 / width);
        }
    }

    // set linkage for future chart
    private void setIcon() {
        if (ResManager.getLanguage() == ResManager.TC) {
            this.future_T_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T_CHART_TC));
            this.future_T1_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T1_CHART_TC));
        } else if (ResManager.getLanguage() == ResManager.SC) {
            this.future_T_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T_CHART_SC));
            this.future_T1_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T1_CHART_SC));
        } else {
            this.future_T_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T_CHART_EN));
            this.future_T1_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T1_CHART_EN));
        }
    }

    FuturesQuotationScreen screen;

    private static JLayeredPane layeredPane;
    private static RootPaneContainer topContainer;
    public CodeSearchJPanel cdSearchJPanel;
    protected static int FUTURETYPE = 1;
    protected List<Integer> enterLoopList;
    protected String[] enterLoopTargetList;

    List<SingleFutureListInfo> sflInfoList = new ArrayList<SingleFutureListInfo>();
    Map<String, SingleFutureListInfo> allFutureMap;
    protected IQLabel_Extend tipLabel = new IQLabel_Extend();
    protected TableLayout tableLayout;
    protected double width;
    private double height;

    public void getFocus() {
        boolean ret = indexComboBox.requestFocusInWindow();
        if (!ret || !indexComboBox.hasFocus()) {
            indexComboBox.requestFocus();
        }
    }

    public TopPanel(FuturesQuotationScreen screen, boolean haveDecimalFunction) {
        this.screen = screen;
        this.haveDecimalFunction = haveDecimalFunction;
        createGUI();
        setCdSearchJPanel(cdSearchJPanel);
        this.setColor();
        this.setFont();
        this.setText();
    }

    protected void initLayout() {
        height = 38d;
        width = 890d;
        double[][] size = {
                { 5 / width, 303 / width, 28 / width, 28 / width, 135 / width, 5 / width, 28 / width, 135 / width,
                        TableLayout.FILL, 13 / width, 15 / width, 82 / width, 7 / width, 85 / width, 7 / width },
                { 7 / height, 24 / height, 7 / height } };

        if (!future_T1_linkage.isVisible()) {
            size[0][10] = 1;
            size[0][11] = 1;
        }

        if (!future_T_linkage.isVisible()) {
            size[0][12] = 1;
            size[0][13] = 1;
        }

        tableLayout = new TableLayout(size);
        this.setLayout(tableLayout);

        // End Edited
        this.add(indexComboBox, "1,1");

        this.add(this.chartButton, "3,1");
        this.add(this.chartLabel, "4,1");
        this.add(this.AHFTButton, "6,1");
        this.add(this.AHFTLabel, "7,1");

        this.add(tipLabel, "9,1");

        this.add(this.future_T1_linkage, "11,1");
        this.add(this.future_T_linkage, "13,1");
    }

    public void createGUI() {
        /* CodeSearchJPanel */
        cdSearchJPanel = new CodeSearchJPanel(CodeSearchJPanel.SCREEN_TYPE_FUTURE, screen, false);
        cdSearchJPanel.getCurrSelectedTab().setListType(FUTURETYPE);

        chartLabel.setHorizontalAlignment(SwingConstants.LEFT);
        AHFTLabel.setHorizontalAlignment(SwingConstants.LEFT);
        buttonGroup.add(chartButton);
        buttonGroup.add(AHFTButton);
        chartButton.setSelected(true);
        chartButton.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (chartButton.isSelected()) {
                    screen.setShowAHFT(false);
                    chartLabel.setForeground(ResManager.getColor("Futures_TopPanel_SelectLabelColor"));
                    AHFTLabel.setForeground(ResManager.getColor("Futures_TopPanel_AHFTLabelColor"));
                    showChartLinkage();
                }
            }
        });
        AHFTButton.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (AHFTButton.isSelected()) {
                    screen.setShowAHFT(true);
                    AHFTLabel.setForeground(ResManager.getColor("Futures_TopPanel_SelectLabelColor"));
                    chartLabel.setForeground(ResManager.getColor("Futures_TopPanel_AHFTLabelColor"));
                    showChartLinkage();
                }
            }
        });

        chartLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                chartButton.setSelected(true);
            }
        });
        AHFTLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                AHFTButton.setSelected(true);
            }
        });

        future_T1_linkage.setVerticalAlignment(SwingConstants.CENTER);
        future_T1_linkage.setHorizontalAlignment(SwingConstants.RIGHT);

        future_T_linkage.setVerticalAlignment(SwingConstants.CENTER);
        future_T_linkage.setHorizontalAlignment(SwingConstants.RIGHT);

        indexComboBox.setEditable(true);
        KeyStroke ks = KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0);
        indexComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks, "down");
        indexComboBox.getActionMap().put("down", new DownAction());

        KeyStroke ks_up = KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0);
        indexComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_up, "up");
        indexComboBox.getActionMap().put("up", new UpAction());

        KeyStroke ks_space = KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0);
        indexComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_space, "space");
        indexComboBox.getActionMap().put("space", new SpaceAction());

        comboBoxEditor = indexComboBox.getEditor();
        textField = (JTextField) comboBoxEditor.getEditorComponent();
        textField.setBackground(ResManager.getColor("CodeSearch.ComboxBGColor"));
        // textField.setDocument(new KeyIgnorDocument(ResManager.getIgnorKeys(IQClient.WAR_CBBC_MONITORING_ID)));
        textField.setDocument(new KeyIgnorDocument(ResManager.getIgnorKeys(IQClient.OPTION_INDEX_ID)));

        // Stephen
        enterLoopList = new ArrayList<Integer>();
        enterLoopTargetList = new String[] { "HSI", "HHI", "MHI", "MCH", "GLD", "VHS", "CUS" };

        indexComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    try {
                        code = indexAndStockCodeList.get(indexComboBox.getSelectedIndex());
                        comboxindex = indexComboBox.getSelectedIndex();
                        if (dataInitDone) {
                            screen.changeCode();
                            if (Util.isAHFTIndex(TopPanel.this.getCode())) {
                                chartLabel.setText(chartLabelAHFTString);
                                AHFTLabel.setText(AHFTLabelAHFTString);
                            } else {
                                chartLabel.setText(chartLabelString);
                                AHFTLabel.setText(AHFTLabelString);
                            }
                            showChartLinkage(); // show linkage to Chart Screen
                        }
                    } catch (ArrayIndexOutOfBoundsException ex) {
                    }
                }
            }
        });

        indexComboBox.setMaximumRowCount(10);
        // add by stephen
        KeyStroke ks_numpad8 = KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD8, 0);
        indexComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_numpad8, "ks_numpad8");
        indexComboBox.getActionMap().put("ks_numpad8", null);

        KeyStroke ks_numpad2 = KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD2, 0);
        indexComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_numpad2, "ks_numpad2");
        indexComboBox.getActionMap().put("ks_numpad2", null);

        textField.addKeyListener(new java.awt.event.KeyAdapter() {
            boolean isDecimal = false;
            boolean isAdd = false;
            boolean isSubtract = false;

            public void keyTyped(KeyEvent e) {

                String str = String.valueOf(e.getKeyChar());
                if (".".equals(str)) {
                    isDecimal = true;
                    e.consume();
                } else if ("+".equals(str)) {
                    isAdd = true;
                    e.consume();
                } else if ("-".equals(str)) {
                    isSubtract = true;
                    e.consume();
                }
            }

            public void keyReleased(KeyEvent e) {
                if (isDecimal && haveDecimalFunction) {
                    isDecimal = false;
                    swapChartOption();
                    return;
                } else if (isAdd) {
                    screen.setScrollPage(true);
                    isAdd = false;
                    return;
                } else if (isSubtract) {
                    screen.setScrollPage(false);
                    isSubtract = false;
                    return;
                }
                topContainer = getTopContainer(screen);

                if (topContainer == null) {
                    return;
                }

                layeredPane = topContainer.getLayeredPane();
                Point p = ResManager.getRBPoint(topContainer, screen);
                if (layeredPane != null) {
                    // if input is stock, no code search
                    if (isNum(textField.getText()) || "".equals(textField.getText())
                            || indexAndStockNameList.contains(textField.getText().trim())) {
                        setCodeSearchVisible(false);
                        if (e.getKeyCode() == KeyEvent.VK_DIVIDE || e.getKeyCode() == KeyEvent.VK_SLASH
                                || e.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
                            setSelectedItem();
                        }
                        return;
                    }

                    indexComboBox.setPopupVisible(false);
                    int x = (int) p.getX() - getWidth() + textField.getX();
                    int y = (int) p.getY() + textField.getHeight() - 25;
                    // int y = TopPanel.this.getHeight() + textField.getHeight() + 15;
                    // cdSearchJPanel.setBounds(x, y, (int)(getWidth()/2),
                    // (int)(IQClient.PARENT_FRAME.getHeight()/2.6));
                    cdSearchJPanel.setBounds(x, y, (int) (getWidth() / 2.2),
                                             (int) (IQClient.HEIGHT / 3.0D * ((TableLayout) getLayout()).ratio));
                    cdSearchJPanel.getCurrSelectedTab().highlightRow = 0;
                    cdSearchJPanel.getCurrSelectedTab().setTableInfocus(true); // set True to fix using mouse select
                    // codeSearchListTable's row
                    // fix for jump to 2nd row in codeSearchListTablePanel
                    cdSearchJPanel.getCurrSelectedTab().renderer.setInitSet(false);
                    // cdSearchJPanel.codeSearchListTablePanel.setHighlightString(textField.getText().toUpperCase());
                    layeredPane.add(cdSearchJPanel, JLayeredPane.POPUP_LAYER, 0);
                }

                // textField.requestFocusInWindow();

                switch (e.getKeyCode()) {
                case KeyEvent.VK_ENTER:
                case KeyEvent.VK_ESCAPE:
                    setCodeSearchVisible(false);
                    setSelectedItem();
                    break;
                case KeyEvent.VK_SPACE:
                    break;
                case KeyEvent.VK_UP:
                    cdSearchJPanel.getCurrSelectedTab().setCurrPage(1);
                    break;
                case KeyEvent.VK_DOWN:
                    // Need jump to 2nd row in codeSearchListTablePanel
                    cdSearchJPanel.getCurrSelectedTab().renderer.setInitSet(true);
                    // cdSearchJPanel.codeSearchListTablePanel.setTableInfocus(true);
                    cdSearchJPanel.getCurrSelectedTab().getCodeSearchTable().requestFocusInWindow();
                    break;
                default:
                    // cdSearchJPanel.codeSearchListTablePanel.query(textField.getText().toUpperCase(), null, "");
                    indexComboBox.hidePopup();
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
                    if (isNum(textField.getText()) || indexAndStockNameList.contains(textField.getText()))
                        return;
                    cdSearchJPanel.query(textField.getText().toUpperCase(), screen.getCode());
                    cdSearchJPanel.getCurrSelectedTab().renderer.setInitSet(false);
                }
            }

            public void removeUpdate(DocumentEvent e) {
                if (!"".equals(textField.getText()) && textField.getText() != null) {
                    if (isNum(textField.getText()) || indexAndStockNameList.contains(textField.getText()))
                        return;
                    cdSearchJPanel.query(textField.getText().toUpperCase(), screen.getCode());
                    cdSearchJPanel.getCurrSelectedTab().renderer.setInitSet(false);
                }
            }
        });

        textField.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) {
                cdSearchJPanel.getCurrSelectedTab().setTableInfocus(false);
                textField.selectAll();
                textField.setBackground(ResManager.getColor("CodeSearch.ComboxBGColor"));
            }

            public void focusLost(FocusEvent e) {
                if (!cdSearchJPanel.getCurrSelectedTab().getTableInfocus()) {
                    setSelectedItem();
                    textField.select(-1, -1);
                    textField.setBackground(Color.WHITE);
                }
            }
        });

        comboBoxEditor.addActionListener(new ActionListener() {
            int index_pos = 0;

            public void actionPerformed(ActionEvent e) {
                String tempStockCode = textField.getText().trim();
                if (!indexAndStockNameList.contains(tempStockCode)) {
                    // if (Util.validateCode(textField.getText().trim())) {
                    for (int i = 0; i < sflInfoList.size(); i++) {
                        SingleFutureListInfo info = (SingleFutureListInfo) sflInfoList.get(i);
                        if (com.etnet.ui.formatter.Util.isPositiveInt(tempStockCode)
                                && tempStockCode.equals(info.getStockCode())) {
                            code = info.getCode();
                            indexComboBox.setSelectedIndex(i);
                            screen.changeCode();
                            return;
                        }
                    }
                    cdSearchJPanel.getCurrSelectedTab().changeDefaultCode();
                    setCodeSearchVisible(false);
                    setSelectedItem();
                } else {
                    if (!indexComboBox.isPopupVisible()) {
                        if (index_pos < enterLoopList.size() - 1) {
                            index_pos++;
                        } else {
                            index_pos = 0;
                        }

                        if (indexAndStockCodeList.size() > 0 && enterLoopList.size() > 0) {
                            try {
                                code = indexAndStockCodeList.get(enterLoopList.get(index_pos));
                                comboxindex = indexComboBox.getSelectedIndex();
                                // comboxindex = index_pos;
                                screen.changeCode();

                            } catch (ArrayIndexOutOfBoundsException ex) {
                            }
                        }
                    }
                }

            }
            // }
        });

        this.future_T1_linkage.addMouseListener(new HandCursorLabelMouseListener(true) {
            @Override
            public void mouseClicked(MouseEvent e) {
                linkto_T1_Chart();
            }

            public void mouseEntered(MouseEvent e) {
                Object source = e.getSource();
                JLabel lb = (JLabel) source;
                lb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        });

        this.future_T_linkage.addMouseListener(new HandCursorLabelMouseListener(true) {
            @Override
            public void mouseClicked(MouseEvent e) {
                linkto_T_Chart();
            }

            public void mouseEntered(MouseEvent e) {
                Object source = e.getSource();
                JLabel lb = (JLabel) source;
                lb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        });

        initLayout();
    }

    public void linkto_T1_Chart() {
        if (Util.isAHFTIndex(this.code)) {
            FutureUtilities.linktoChart(this.code);
        } else {
            String t1_Code = Util.getAHFTCode(this.code);
            FutureUtilities.linktoChart(t1_Code);
        }

    }

    public void linkto_T_Chart() {
        if (Util.isAHFTIndex(this.code)) {
            String t_Code = Util.getAHFTKeyByValue(this.code);
            FutureUtilities.linktoChart(t_Code);
        } else {
            FutureUtilities.linktoChart(this.code);
        }
    }

    public void dataInit() {
        // System.err.println("futuresquotation.TopPanel.dataInit() is called");
        if (!dataInitDone) {
            dataInitDone = true;
            initComboxList();
            generateEnterLoopList(0);
        }
    }

    private boolean initSelectionDone = false;

    private void initSelection() {
        if (!initSelectionDone) {
            try {
                if (indexAndStockCodeList.size() > 0 && indexAndStockCodeList.contains("HSI")) {
                    for (int i = 0; i < indexAndStockCodeList.size(); i++) {
                        if (indexAndStockCodeList.get(i).equals("HSI")) {
                            // fixed ,if selected the first code in combobox,
                            // it cann't trigger selected action , cause code is null.
                            this.code = indexAndStockCodeList.get(i);
                            indexComboBox.setSelectedIndex(i);
                            initSelectionDone = true;
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                initSelectionDone = false;
            }

        }
    }

    private void initComboxList() {
        // Added by Rocky;
        // sflInfoList = new ArrayList<SingleFutureListInfo>();
        boolean indexRight = true;
        boolean stockRight = true;
        String screenID = DataLoadScreen.FuturesQuote_ScreenList;
        // screenID = DataLoadScreen.FuturesPriceDepth_ScreenList;
        Util
                .makeScreenList(indexAndStockNameList, indexAndStockCodeList, screenID, indexRight, stockRight,
                                sflInfoList);
        // PY search configuration
        cdSearchJPanel.getCurrSelectedTab().setFutureList(sflInfoList);

        dateModel = new DefaultComboBoxModel(indexAndStockNameList);
        // ending of addition by Rocky

        indexComboBox.setModel(dateModel);
        initSelection();
    }

    public void generateEnterLoopList(int startIdx) {
        // Create enterloop list
        int locatedIndex = -1;
        enterLoopList.clear();

        for (int i = startIdx; i < enterLoopTargetList.length; i++) {
            locatedIndex = locateIndexPosition(enterLoopTargetList[i]);
            if (locatedIndex != -1) {
                enterLoopList.add(locatedIndex);
            }
        }

        for (int i = 0; i < startIdx; i++) {
            locatedIndex = locateIndexPosition(enterLoopTargetList[i]);
            if (locatedIndex != -1) {
                enterLoopList.add(locatedIndex);
            }
        }
    }

    public int locateIndexPosition(String searchTxt) {
        int rtn = -1;
        String idxStr;
        for (int i = 0; i < indexAndStockCodeList.size(); i++) {
            idxStr = indexAndStockCodeList.get(i);

            if (searchTxt.equalsIgnoreCase(idxStr)) {
                // System.err.println("indexAndStockCodeList(" + i + ")=" + searchTxt);
                rtn = i;
                break;
            }

        }
        return rtn;
    }

    public boolean isActive() {
        return false;
    }

    public void setActive(boolean isActive) {
        ;
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        ;
    }

    Color whiteColor;

    public void setColor() {
        Color bgColor = ResManager.getColor("FuturesScreen.Title_Bar_BG");
        // whiteColor = ResManager.getColor("FuturesScreen.Title_Text");
        whiteColor = ResManager.getColor("OptionsScreen.TextColor");
        // Edited By Kenneth, For AHFT v6.9
        AHFTLabelColor = ResManager.getColor("Futures_TopPanel_AHFTLabelColor");
        // AHFTTextLabel.setForeground(AHFTLabelColor);
        // End Edited

        AHFTButton.setBackground(bgColor);
        chartButton.setBackground(bgColor);

        AHFTLabel.setForeground(AHFTLabelColor);
        chartLabel.setForeground(ResManager.getColor("Futures_TopPanel_SelectLabelColor"));

        Color topLaberColor = ResManager.getColor("FururesScreen.topLaberColor");

        this.setBackground(bgColor);
        // doubleQuotationLabel.setForeground(topLaberColor);
        // indexOptionLabel.setForeground(topLaberColor);

        Color comboxColor = ResManager.getColor("FururesScreen.ComboxColor");
        if (cdSearchJPanel != null)
            cdSearchJPanel.setColor();
        // indexComboBox.setForeground(whiteColor);
        // indexComboBox.setBackground(comboxColor);
        this.tipLabel.setImage(ResManager.getIcon("FutureIconTip"));
    }

    public void setFont() {
        Font pinYinSrhFont = ResManager.getFont("PinYinSrhFont");
        Font wordFont = ResManager.getFont("FuturesScreen.wordFont");
        cdSearchJPanel.setFont();
        indexComboBox.setBaseFont(pinYinSrhFont);

        // Edited By Kenneth, For AHFT v6.9
        AHFTLabelFont = ResManager.getFont("FuturesScreen.TopPanel.AHFTFont");
        // End Edited

        chartLabel.setBaseFont(AHFTLabelFont);
        AHFTLabel.setBaseFont(AHFTLabelFont);
        tipLabel.setFont(AHFTLabelFont);
    }

    public void setText() {
        // Edited By Kenneth, For AHFT v6.9
        AHFTLabelString = ResManager.getText("FuturesScreen.TopPanel.AHFTLabelString");
        AHFTLabelAHFTString = ResManager.getText("FuturesScreen.TopPanel.AHFTLabelAHFTString");
        // AHFTTextLabel.setText(AHFTLabelString);
        // End Edited

        chartLabelString = ResManager.getText("FuturesScreen.TopPanel.chartLabelString");
        chartLabelAHFTString = ResManager.getText("FuturesScreen.TopPanel.chartLabelAHFTString");

        if (Util.isAHFTIndex(TopPanel.this.getCode())) {
            chartLabel.setText(chartLabelAHFTString);
            AHFTLabel.setText(AHFTLabelAHFTString);
        } else {
            chartLabel.setText(chartLabelString);
            AHFTLabel.setText(AHFTLabelString);
        }
        cdSearchJPanel.setText();
        this.initComboxList();

        setIcon();// set linkage for future chart
        tipLabel.setToolTipText(ResManager.getText("FutureQuoteScreen.FutureTip"));
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public boolean isDataInitDone() {
        return dataInitDone;
    }

    public void setDataInitDone(boolean dataInitDone) {
        this.dataInitDone = dataInitDone;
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

    class UpAction extends AbstractAction {
        public void actionPerformed(ActionEvent e) {
            JComboBox comboBox = (JComboBox) e.getSource();
            ComboBoxEditor editor = comboBox.getEditor();
            JTextField text = (JTextField) editor.getEditorComponent();
            if ("".equals(text.getText().trim()) || indexAndStockNameList.contains(text.getText().trim())) {
                if (comboBox.isEnabled() && comboBox.isShowing()) {
                    int index = comboBox.getSelectedIndex();
                    if (index > 0) {
                        comboBox.setSelectedIndex(index - 1);
                        // System.out.println("indexComboBox getSelectedIndex " + indexComboBox.getSelectedIndex());
                    }
                }
                comboBox.showPopup();
            }
        }
    }

    class DownAction extends AbstractAction {
        public void actionPerformed(ActionEvent e) {
            JComboBox comboBox = (JComboBox) e.getSource();
            ComboBoxEditor editor = comboBox.getEditor();
            JTextField text = (JTextField) editor.getEditorComponent();
            if ("".equals(text.getText().trim()) || indexAndStockNameList.contains(text.getText().trim())) {
                if (comboBox.isEnabled() && comboBox.isShowing()) {
                    int index = comboBox.getSelectedIndex();
                    if (index < comboBox.getModel().getSize() - 1) {
                        comboBox.setSelectedIndex(index + 1);
                        // System.out.println("indexComboBox getSelectedIndex " + indexComboBox.getSelectedIndex());
                    }
                }
                comboBox.showPopup();
            }
        }
    }

    public JTextField getTextField() {
        return textField;
    }

    public boolean setSelectedItem() {
        boolean isMatch = false;
        for (int i = 0; i < indexAndStockNameList.size(); i++) {
            String name = indexAndStockNameList.get(i);
            String codeName = indexAndStockCodeList.get(i);
            if (codeName != null && codeName.equalsIgnoreCase(code) && indexComboBox.getSelectedIndex() != i) {
                textField.setText(name);
                textField.selectAll();
                indexComboBox.setSelectedIndex(i);
                isMatch = true;
                break;
            }
        }
        return isMatch;
    }

    public int getComboBoxIndex() {
        return indexComboBox.getSelectedIndex();
    }

    public void setCdSearchJPanel(CodeSearchJPanel cdSearchJPanel) {
        new ToolKitMouseEvent(cdSearchJPanel);
    }

    class SpaceAction extends AbstractAction {
        public void actionPerformed(ActionEvent e) {
            IQComboBox text = (IQComboBox) e.getSource();
            if (!"".equals(text.getSelectedItem().toString().trim())) {
                cdSearchJPanel.getCurrSelectedTab().setPageDown();
            }
        }
    }

    public boolean swapChartOption() {
        if ((chartButton.isVisible()) && (AHFTButton.isVisible())) {
            if (chartButton.isSelected()) {
                AHFTButton.setSelected(true);
            } else {
                chartButton.setSelected(true);
            }
            this.getFocus();
            return true;
        } else {
            return false;
        }
    }

}
