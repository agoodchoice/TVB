package com.etnet.ui.futures.futurespricedepth;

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
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.AbstractAction;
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
import javax.swing.SwingUtilities;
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
import com.etnet.ui.futures.futuresquotation.bean.SingleFutureListInfo;
import com.etnet.ui.monitorlist.CodeSearchJPanel;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.FutureUtilities;
import com.etnet.ui.util.KeyIgnorDocument;

public class DepthTopPanel extends InnerPanel {
    /**
	 *
	 */
    private static final long serialVersionUID = 1L;
    IQComboBox indexComboBox = new IQComboBox();
    ComboBoxEditor comboBoxEditor;
    JTextField textField;
    IQLabel contractMonthLabel = new IQLabel();
    IQComboBox monthComboBox = new IQComboBox();
    IQLabel doubleQuotationLabel = new IQLabel();
    IQLabel indexOptionLabel = new IQLabel();
    int comboxIndex = 0;
    int monthIndex = 0;

    private boolean dataInitDone = false;
    List<String> indexAndStockCodeList = new Vector<String>();
    Vector<String> indexAndStockNameList = new Vector<String>();
    DefaultComboBoxModel indexAndStockModel;
    List<String> stockFutureList;
    String futureCode = "";

    FuturesPriceDepthScreen screen;

    private static JLayeredPane layeredPane;
    private static RootPaneContainer topContainer;
    public CodeSearchJPanel cdSearchJPanel;
    protected static int FUTURETYPE = 1;
    protected List<Integer> enterLoopList;
    protected String[] enterLoopTargetList;

    List<SingleFutureListInfo> sflInfoList = new ArrayList<SingleFutureListInfo>();
    Map<String, SingleFutureListInfo> allFutureMap;
    private String name;
    private IQImageLabel future_Chart_linkage = new IQImageLabel();// Added by Rocky, in order to link big chart screen
    private IQLabel_Extend tipLabel = new IQLabel_Extend();
    private TableLayout tableLayout;
    private double height;
    private double width;

    public void getFocus(boolean isIndex) {
        if (isIndex) {
            boolean ret = indexComboBox.requestFocusInWindow();

            if (!ret || !indexComboBox.hasFocus()) {
                indexComboBox.requestFocus();
            }
        } else {
            boolean ret = monthComboBox.requestFocusInWindow();

            if (!ret || !monthComboBox.hasFocus()) {
                monthComboBox.requestFocus();
            }
        }
    }

    public DepthTopPanel(FuturesPriceDepthScreen screen) {
        this.screen = screen;
        createGUI();
        setCdSearchJPanel(cdSearchJPanel);
        this.setFont();
        this.setColor();
        this.setText();
    }

    public void initLayout() {
        height = 38d;
        width = 890d;
        double[][] size = {
                { 5 / width, 303 / width, 80 / width, 112 / width, TableLayout.FILL, 14 / width, 15 / width,
                        85 / width, 7 / width }, { 7 / height, 24 / height, 7 / height } };
        if (!future_Chart_linkage.isVisible()) {
            size[0][6] = 0;
            size[0][7] = 0;
        }
        tableLayout = new TableLayout(size);
        this.setLayout(tableLayout);
        this.add(indexComboBox, "1,1");
        this.add(contractMonthLabel, "2,1");
        this.add(monthComboBox, "3,1");
        this.add(tipLabel, "5,1");
        this.add(this.future_Chart_linkage, "7,1");// added by Rocky
    }

    public void createGUI() {

        /* CodeSearchJPanel */
        cdSearchJPanel = new CodeSearchJPanel(CodeSearchJPanel.SCREEN_TYPE_FUTURE, screen, false);
        cdSearchJPanel.getCurrSelectedTab().setListType(FUTURETYPE);

        contractMonthLabel.setVerticalAlignment(SwingConstants.CENTER);
        contractMonthLabel.setHorizontalAlignment(SwingConstants.CENTER);

        future_Chart_linkage.setVerticalAlignment(SwingConstants.CENTER);
        future_Chart_linkage.setHorizontalAlignment(SwingConstants.RIGHT);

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
        // textField.setDocument(new KeyIgnorDocument(ResManager.getIgnorKeys(IQClient.FUTURE_PRICE_DEPTH_ID)));
        textField.setDocument(new KeyIgnorDocument(ResManager.getIgnorKeys(IQClient.OPTION_INDEX_ID)));

        // this.add(doubleQuotationLabel, "5,1");
        // this.add(indexOptionLabel, "6,1");

        // contractMonthLabel.setHorizontalAlignment(SwingConstants.CENTER);
        // doubleQuotationLabel.setHorizontalAlignment(SwingConstants.CENTER);
        // indexOptionLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Stephen
        enterLoopList = new ArrayList<Integer>();
        enterLoopTargetList = new String[] { "HSI", "HHI", "MHI", "MCH", "GLD", "VHS", "CUS" };
        // enterLoopList.add(3);// HSI
        // enterLoopList.add(2);// HHI
        // enterLoopList.add(5);// MHI
        // enterLoopList.add(4);// MCH
        // enterLoopList.add(0);// GLD
        // enterLoopList.add(1);// VHS

        indexComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    // int index = indexComboBox.getSelectedIndex();
                    // futureCode = indexAndStockCodeList.get(index);
                    // comboxIndex = index;
                    // screen.changeFutureCode();
                    try {
                        futureCode = indexAndStockCodeList.get(indexComboBox.getSelectedIndex());
                        comboxIndex = indexComboBox.getSelectedIndex();

                        screen.changeFutureCode();
                        setIcon();

                    } catch (ArrayIndexOutOfBoundsException ex) {
                    }
                }
            }
        });
        monthComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    int index = monthComboBox.getSelectedIndex();
                    monthCode = monthList.get(index);
                    monthIndex = index;
                    screen.changeMonth();
                }
            }
        });

        indexComboBox.setMaximumRowCount(10);
        KeyStroke ks_numpad8 = KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD8, 0);
        indexComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_numpad8, "ks_numpad8");
        indexComboBox.getActionMap().put("ks_numpad8", null);

        KeyStroke ks_numpad2 = KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD2, 0);
        indexComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_numpad2, "ks_numpad2");
        indexComboBox.getActionMap().put("ks_numpad2", null);

        textField.addKeyListener(new java.awt.event.KeyAdapter() {
            boolean isAdd = false;
            boolean isSubtract = false;

            public void keyTyped(KeyEvent e) {

                String str = String.valueOf(e.getKeyChar());
                if (".".equals(str)) {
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
                if (isAdd) {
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
                    // int y = DepthTopPanel.this.getHeight() + textField.getHeight() + 15;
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
                    textField.setText(name);
                    textField.select(-1, -1);
                    textField.setBackground(Color.WHITE);
                }
            }
        });

        comboBoxEditor.addActionListener(new ActionListener() {
            int index_pos = 0;

            public void actionPerformed(ActionEvent e) {

                if (!indexAndStockNameList.contains(textField.getText().trim())) {
                    // if (Util.validateCode(textField.getText().trim())) {
                    for (int i = 0; i < sflInfoList.size(); i++) {
                        try {
                            SingleFutureListInfo info = (SingleFutureListInfo) sflInfoList.get(i);
                            if (com.etnet.ui.formatter.Util.formatDecimal(
                                                                          (Double.parseDouble(textField.getText()
                                                                                  .trim())), "00000")
                                    .equals(info.getStockCode())) {
                                futureCode = info.getCode();
                                indexComboBox.setSelectedIndex(i);
                                screen.changeFutureCode();
                                return;
                            } else {
                            }
                        } catch (Exception ex) {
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
                        try {
                            futureCode = indexAndStockCodeList.get(enterLoopList.get(index_pos));
                            comboxIndex = indexComboBox.getSelectedIndex();
                            // comboxindex = index;
                            screen.changeFutureCode();

                        } catch (ArrayIndexOutOfBoundsException ex) {
                        }
                    }
                    // end of add
                }

            }
            // }
        });

        monthComboBox.addKeyListener(new java.awt.event.KeyAdapter() {
            boolean isAdd = false;
            boolean isSubtract = false;

            public void keyTyped(KeyEvent e) {

                String str = String.valueOf(e.getKeyChar());
                if (".".equals(str)) {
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
                if (isAdd) {
                    screen.setScrollPage(true);
                    isAdd = false;
                    return;
                } else if (isSubtract) {
                    screen.setScrollPage(false);
                    isSubtract = false;
                    return;
                }
            }
        });

        this.future_Chart_linkage.addMouseListener(new HandCursorLabelMouseListener(true) {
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

    public void linkto_T_Chart() {
        FutureUtilities.linktoChart(this.futureCode);
    }

    private void setIcon() {
        this.showChartLinkage();

        if (ResManager.getLanguage() == ResManager.TC) {
            this.future_Chart_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T_CHART_TC));
            if (FutureUtilities.isFutureT1Code(futureCode)) {
                this.future_Chart_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T1_CHART_TC));
            }
        } else if (ResManager.getLanguage() == ResManager.SC) {
            this.future_Chart_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T_CHART_SC));
            if (FutureUtilities.isFutureT1Code(futureCode)) {
                this.future_Chart_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T1_CHART_SC));
            }
        } else {
            this.future_Chart_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T_CHART_EN));
            if (FutureUtilities.isFutureT1Code(futureCode)) {
                this.future_Chart_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T1_CHART_EN));
            }
        }
    }

    public void showChartLinkage() {
        boolean bShow_t_chart = FutureUtilities.isFutureIndexCodeInChartScreenList(this.futureCode);
        future_Chart_linkage.setVisible(bShow_t_chart);
        this.changeLayout();
    }

    private void changeLayout() {
        if (!future_Chart_linkage.isVisible()) {
            this.tableLayout.setColumn(6, 0);
            this.tableLayout.setColumn(7, 0);
        } else {
            this.tableLayout.setColumn(6, 15 / width);
            this.tableLayout.setColumn(7, 85 / width);
        }
    }

    public void ChangeMonthComboBox(int index) {
        if (index >= 0 && index < monthComboBox.getItemCount()) {
            monthComboBox.setSelectedIndex(index);
        }
        
    }

    public void dataInit() {
    	
    	
        if (!dataInitDone) {
            initComboxList();
            // Create enterloop list
            generateEnterLoopList(0); // 0 is from 0 position of enterLoopTargetList to search

//            SwingUtilities.invokeLater(new Runnable() {
//                public void run() {
                    // set the default value for combox. default="HSI". if there is no HSI in the list, then set
                    // combox.index=0
                    if (indexAndStockCodeList.size() > 0 && indexAndStockCodeList.contains("HSI")) {
                        for (int i = 0; i < indexAndStockCodeList.size(); i++) {
                            if (indexAndStockCodeList.get(i).equals("HSI")) {
                                indexComboBox.setSelectedIndex(i);
                                
                            	futureCode = indexAndStockCodeList.get(i);
   
                                
                                break;
                            }
                        }
                    } else if (indexComboBox.getItemCount() > 0) {
                        indexComboBox.setSelectedIndex(0);
                    }
//                }
//            });

            dataInitDone = true;
   
        }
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

    List<String> monthList;
    DefaultComboBoxModel dateModel;
    String monthCode;

    public void setMonthList(List<String> monthLists) {
        if (monthLists != null && monthLists.size() > 0) {
            this.monthList = monthLists;
            Vector<String> monthNameList = new Vector<String>();
            for (int i = 0; i < monthLists.size(); i++) {
                String str = monthLists.get(i);
                str = Util.getMonthAbb(str) + " " + str.subSequence(0, 4);
                monthNameList.add(str);
            }
            monthCode = monthLists.get(0);
            dateModel = new DefaultComboBoxModel(monthNameList);
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    monthComboBox.setModel(dateModel);
                    if (monthList.size() > monthIndex) {
                        monthComboBox.setSelectedIndex(monthIndex);
                    }
                }
            });
        } else {
            monthCode = null;
        }
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
        }
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        ;
    }

    public static void main(String[] args) {
        Util.testPanel(new DepthTopPanel(null), 890, 38);
    }

    Color whiteColor;

    public void setColor() {
        Color bgColor = ResManager.getColor("FuturesScreen.Title_Bar_BG");
        // whiteColor = ResManager.getColor("FuturesScreen.Title_Text");
        whiteColor = ResManager.getColor("OptionsScreen.TextColor");
        Color topLaberColor = ResManager.getColor("FururesScreen.topLaberColor");
        this.setBackground(bgColor);
        contractMonthLabel.setForeground(topLaberColor);
        doubleQuotationLabel.setForeground(topLaberColor);
        indexOptionLabel.setForeground(topLaberColor);
        this.tipLabel.setImage(ResManager.getIcon("FutureIconTip"));
        Color comboxColor = ResManager.getColor("FururesScreen.ComboxColor");
        if (cdSearchJPanel != null)
            cdSearchJPanel.setColor();
        // indexComboBox.setForeground(whiteColor);
        // monthComboBox.setForeground(whiteColor);
        // indexComboBox.setBackground(comboxColor);
        // monthComboBox.setBackground(comboxColor);
    }

    public void setFont() {
        Font pinYinSrhFont = ResManager.getFont("PinYinSrhFont");
        Font wordFont = ResManager.getFont("FuturesScreen.wordFontBig");
        // Font smallWordFont = ResManager.getFont("FuturesScreen.numberFontSmall");
        contractMonthLabel.setBaseFont(wordFont);
        doubleQuotationLabel.setBaseFont(wordFont);
        indexOptionLabel.setBaseFont(wordFont);
        // indexComboBox.setBaseFont(wordFont);
        indexComboBox.setBaseFont(pinYinSrhFont);
        monthComboBox.setBaseFont(wordFont);
        cdSearchJPanel.setFont();

    }

    public void initComboxList() {
        // Added by Rocky;
        boolean indexRight = true;
        boolean stockRight = true;
        String screenID = DataLoadScreen.FuturesPriceDepth_ScreenList;
        Util
                .makeScreenList(indexAndStockNameList, indexAndStockCodeList, screenID, indexRight, stockRight,
                                sflInfoList);
        cdSearchJPanel.getCurrSelectedTab().setFutureList(sflInfoList);

        indexAndStockModel = new DefaultComboBoxModel(indexAndStockNameList);
        // SwingUtilities.invokeLater(new Runnable() {
        // public void run() {
        indexComboBox.setModel(indexAndStockModel);
        if (indexAndStockCodeList.size() > comboxIndex) {
            indexComboBox.setSelectedIndex(comboxIndex);
        }
        // }
        // });
        // ending of addition by Rocky
    }

    public void setText() {
        contractMonthLabel.setText(ResManager.getText("FuturesScreen.contractMonth"));
        doubleQuotationLabel.setText("<html><u>" + ResManager.getText("FuturesScreen.dualtitle") + "</u>");
        indexOptionLabel.setText("<html><u>" + ResManager.getText("OptionsScreen.title") + "</u>");
        cdSearchJPanel.setText();
        tipLabel.setToolTipText(ResManager.getText("FutureQuoteScreen.FutureTip"));
        initComboxList();
        setIcon();
    }

    public String getFutureCode() {
        return futureCode;
    }

    public void setFutureCode(String futureCode) {
        this.futureCode = futureCode;
    }

    public String getMonthCode() {
        return monthCode;
    }

    public void setMonthCode(String monthCode) {
        this.monthCode = monthCode;
    }

    public boolean isDataInitDone() {
        return dataInitDone;
    }

    public void setDataInitDone(boolean dataInitDone) {
        this.dataInitDone = dataInitDone;
    }

    public void setCode(String code) {
        this.futureCode = code;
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
                    }
                }
                comboBox.showPopup();
            }
        }
    }

    public JTextField getTextField() {
        return textField;
    }

    public void setSelectedItem() {

        boolean isMatch = false;
        for (int i = 0; i < indexAndStockNameList.size(); i++) {
            name = indexAndStockNameList.get(i);
            // indexComboBox.setSelectedItem(name);
            String codeName = indexAndStockCodeList.get(i);
            try {
                // if (name.indexOf(futureCode) == 0) {
                if (codeName != null && codeName.equalsIgnoreCase(futureCode)) {
                    textField.setText(name);
                    textField.selectAll();
                    indexComboBox.setSelectedIndex(i);
                    isMatch = true;
                    break;
                }

            } catch (java.lang.NullPointerException e) {
                // TODO: handle exception
                e.printStackTrace();
            }
        }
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
}
