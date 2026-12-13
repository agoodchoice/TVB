package com.etnet.ui.futures.options;

import info.clearthought.layout.TableLayout;

import java.applet.Applet;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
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
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.AbstractAction;
import javax.swing.ComboBoxEditor;
import javax.swing.DefaultComboBoxModel;
import javax.swing.InputMap;
import javax.swing.JComboBox;
import javax.swing.JComponent;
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
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.ToolKitMouseEvent;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.futures.options.bean.OptionsDataAccess;
import com.etnet.ui.futures.options.bean.SingleOptionListInfo;
import com.etnet.ui.monitorlist.CodeSearchJPanel;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.KeyIgnorDocument;

public class OptionsTopPanel extends InnerPanel {

    private IQComboBox indexComboBox = new IQComboBox();
    IQLabel contractMonthLabel = new IQLabel();
    IQComboBox monthComboBox = new IQComboBox();
    IQLabel linkLabel = new IQLabel();
    IQLabel differentTablesTextLabel = new IQLabel();
    IQComboBox differentTablesComboBox = new IQComboBox();
    int comboxIndex = 0;
    int monthIndex = 0;

    OptionsScreen screen;

    public CodeSearchJPanel cdSearchJPanel;
    private static JLayeredPane layeredPane;
    private static RootPaneContainer topContainer;
    protected static int OPTIONTYPE = 3;
    ComboBoxEditor comboBoxEditor;
    JTextField textField;
    ArrayList<SingleOptionListInfo> solInfoList = new ArrayList<SingleOptionListInfo>();;

    protected List<Integer> enterLoopList;
    protected String[] enterLoopTargetList;

    public void getFocus(int type) {
        if (type == 1) {
            indexComboBox.requestFocusInWindow();
        } else if (type == 2) {
            differentTablesComboBox.requestFocusInWindow();
        } else if (type == 3) {
            monthComboBox.requestFocusInWindow();
        }
    }

    public OptionsTopPanel(OptionsScreen screen) {
        this.screen = screen;
        createGUI();
        setCdSearchJPanel(cdSearchJPanel);
        this.setFont();
        this.setColor();
        this.setText();
    }

    public void createGUI() {

        /* CodeSearchJPanel */
        // cdSearchJPanel = new CodeSearchJPanel(screen);
        // using future screen's pinyin code search table column width type
        cdSearchJPanel = new CodeSearchJPanel(CodeSearchJPanel.SCREEN_TYPE_OPTION, screen, false);
        cdSearchJPanel.getCurrSelectedTab().setListType(OPTIONTYPE);

        double height = 38;
        double width = 890;
        double[][] size = {
                { 7 / width, 269 / width, 65 / width, 164 / width, 63 / width, 114 / width, 136 / width, 72 / width },
                { 7 / height, 24 / height, 7 / height } };
        this.setLayout(new TableLayout(size));

        this.add(indexComboBox, "1,1");

        this.add(differentTablesTextLabel, "2,1");
        this.add(differentTablesComboBox, "3,1");
        this.add(contractMonthLabel, "4,1");
        this.add(monthComboBox, "5,1");
        // this.add(linkLabel, "7,1");

        indexComboBox.setEditable(true);

        KeyStroke ks = KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0);
        indexComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks, "down");
        indexComboBox.getActionMap().put("down", new DownAction());

        KeyStroke ks_space = KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0);
        indexComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_space, "space");
        indexComboBox.getActionMap().put("space", new SpaceAction());

        contractMonthLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        linkLabel.setHorizontalAlignment(SwingConstants.CENTER);
        differentTablesTextLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        indexComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    try {
                        optionCode = indexAndStockCodeList.get(indexComboBox.getSelectedIndex());
                        comboxIndex = indexComboBox.getSelectedIndex();
                        // comboxindex = index;
                        screen.changeOptionCode();
                    } catch (ArrayIndexOutOfBoundsException ex) {
                    }
                    // int index = indexComboBox.getSelectedIndex();
                    // optionCode = indexAndStockCodeList.get(index);
                    // comboxIndex = index;
                    // String underlyingCode = Util.getOptionUnderlying(optionCode);
                    // if (underlyingCode == null || underlyingCode.length() < 1) {
                    // if (differentTablesComboBox.getItemCount() == 6) {
                    // differentTablesComboBox.addItem(ResManager.getText("OptionsScreen.differentName7"));
                    // }
                    // } else if (com.etnet.ui.formatter.Util.isNumeric(underlyingCode)) {
                    // if (differentTablesComboBox.getItemCount() == 7) {
                    // differentTablesComboBox.removeItemAt(6);
                    // }
                    // } else {
                    // if (differentTablesComboBox.getItemCount() == 6) {
                    // differentTablesComboBox.addItem(ResManager.getText("OptionsScreen.differentName7"));
                    // }
                    // }

                    // differentTablesComboBox.getItemCount()
                    // screen.changeOptionCode();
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

        differentTablesComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    int index = differentTablesComboBox.getSelectedIndex();
                    modeCode = index;
                    screen.changeMode();
                }
            }
        });

        indexComboBox.setMaximumRowCount(10);
        comboBoxEditor = indexComboBox.getEditor();
        textField = (JTextField) comboBoxEditor.getEditorComponent();
        textField.setBackground(ResManager.getColor("CodeSearch.ComboxBGColor"));
        textField.setDocument(new KeyIgnorDocument(ResManager.getIgnorKeys(IQClient.WAR_CBBC_MONITORING_ID)));

        InputMap inputMap = textField.getInputMap(WHEN_FOCUSED);
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "null");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "null");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "null");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "null");

        // add by stephen
        KeyStroke ks_numpad8 = KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD8, 0);
        indexComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_numpad8, "ks_numpad8");
        indexComboBox.getActionMap().put("ks_numpad8", null);

        KeyStroke ks_numpad2 = KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD2, 0);
        indexComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_numpad2, "ks_numpad2");
        indexComboBox.getActionMap().put("ks_numpad2", null);

        // Stephen
        enterLoopList = new ArrayList<Integer>();
        enterLoopTargetList = new String[] { "HSI", "HHI", "MHI" };
        // enterLoopList.add(1);// HSI
        // enterLoopList.add(0);// HHI
        // enterLoopList.add(2);// MHI

        textField.addKeyListener(new java.awt.event.KeyAdapter() {

            public void keyTyped(KeyEvent e) {

                String str = String.valueOf(e.getKeyChar());
                if (".".equals(str)) {
                    e.consume();
                }
            }

            public void keyReleased(KeyEvent e) {
                topContainer = getTopContainer(screen);

                if (topContainer == null) {
                    return;
                }

                // No anywhere to use it Need delete it
                // List<Integer> list = new ArrayList<Integer>();
                // list.add(1);// HSI
                // list.add(0);// HHI
                // list.add(2);// MHI

                // if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                //
                // }
                // end of add

                layeredPane = topContainer.getLayeredPane();
                Point p = ResManager.getRBPoint(topContainer, screen);
                if (layeredPane != null) {
                    // if input is stock, no code search
                    if (isNum(textField.getText()) || "".equals(textField.getText())
                            || indexAndStockNameList.contains(textField.getText().trim())) {
                        setCodeSearchVisible(false);
                        if (e.getKeyCode() == KeyEvent.VK_DIVIDE || e.getKeyCode() == KeyEvent.VK_SLASH
                                || e.getKeyCode() == KeyEvent.VK_BACK_SPACE || e.getKeyCode() == KeyEvent.VK_ADD
                                || e.getKeyCode() == KeyEvent.VK_SUBTRACT) {
                            setSelectedItem();
                        }
                        return;
                    }
                    indexComboBox.setPopupVisible(false);
                    int x = (int) p.getX() - getWidth() + textField.getX();
                    int y = (int) p.getY() + textField.getHeight() - 25;
                    // int y = OptionsTopPanel.this.getHeight() + textField.getHeight() + 15;
                    // cdSearchJPanel.setBounds(x, y, (int) (getWidth() / 2.4),
                    // (int) (IQClient.HEIGHT / 3.0D * ((TableLayout) getLayout()).ratio));
                    cdSearchJPanel.setBounds(x, y, (int) (getWidth() / 2.2),
                                             (int) (IQClient.HEIGHT / 3.0D * ((TableLayout) getLayout()).ratio));
                    cdSearchJPanel.getCurrSelectedTab().highlightRow = 0;
                    // set True to fix using mouse select codeSearchListTable's row
                    cdSearchJPanel.getCurrSelectedTab().setTableInfocus(true);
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
                    // cdSearchJPanel.codeSearchListTablePanel.setHighlightString(textField.getText().toUpperCase());
                    // cdSearchJPanel.codeSearchListTablePanel.query(textField.getText().toUpperCase(), null, "");
                    // fix for jump to 2nd row in codeSearchListTablePanel
                    cdSearchJPanel.query(textField.getText().toUpperCase(), screen.getCode());
                    cdSearchJPanel.getCurrSelectedTab().renderer.setInitSet(false);
                    // cdSearchJPanel.setVisible(true);
                }
            }

            public void removeUpdate(DocumentEvent e) {
                if (!"".equals(textField.getText()) && textField.getText() != null) {
                    if (isNum(textField.getText()) || indexAndStockNameList.contains(textField.getText()))
                        return;
                    // cdSearchJPanel.codeSearchListTablePanel.setHighlightString(textField.getText().toUpperCase());
                    // cdSearchJPanel.codeSearchListTablePanel.query(textField.getText().toUpperCase(), null, "");
                    // fix for jump to 2nd row in codeSearchListTablePanel
                    cdSearchJPanel.query(textField.getText().toUpperCase(), screen.getCode());
                    cdSearchJPanel.getCurrSelectedTab().renderer.setInitSet(false);
                    // cdSearchJPanel.setVisible(true);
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
                // System.out.println("test textField.getText():"+textField.getText().trim());
                // if (!indexAndStockNameList.contains(textField.getText().trim())) {
                if (!indexAndStockNameList.contains(textField.getText().trim())
                        || Util.validateCode(textField.getText().trim())) {

                    for (int i = 0; i < solInfoList.size(); i++) {
                        SingleOptionListInfo info = (SingleOptionListInfo) solInfoList.get(i);
                        try {

                            if (com.etnet.ui.formatter.Util.formatDecimal(
                                                                          (Double.parseDouble(textField.getText()
                                                                                  .trim())), "00000")
                                    .equals(info.getCode())) {
                                // code = info.getCode();
                                optionCode = info.getCode();
                                indexComboBox.setSelectedIndex(i);
                                screen.changeOptionCode();
                                return;
                            }
                        } catch (Exception ex) {
                        }

                        String Stockcode = textField.getText().trim();

                        String underlyingCode = Util.getOptionUnderlying(info.getCode());

                        // System.out.println("a=" +Stockcode );
                        // System.out.println("b=" +underlyingCode);

                        if (Stockcode.equalsIgnoreCase(underlyingCode)) {

                            optionCode = info.getCode();
                            indexComboBox.setSelectedIndex(i);
                            screen.changeOptionCode();
                            return;

                        }
                    }
                    cdSearchJPanel.getCurrSelectedTab().changeDefaultCode();
                    setCodeSearchVisible(false);
                    setSelectedItem();
                } else {
                    // Stephen
                    if (!indexComboBox.isPopupVisible()) {
                        if (index_pos < 2) {
                            index_pos++;
                        } else {
                            index_pos = 0;
                        }
                        try {
                            optionCode = indexAndStockCodeList.get(enterLoopList.get(index_pos));
                            comboxIndex = indexComboBox.getSelectedIndex();
                            // comboxindex = index;
                            screen.changeOptionCode();

                        } catch (ArrayIndexOutOfBoundsException ex) {
                        } catch (IndexOutOfBoundsException e2) {
                            // TODO: handle exception
                        }
                    }
                }

            }
        });

    }

    private boolean dataInitDone = false;
    List<String> indexAndStockCodeList = new Vector<String>();;
    Vector<String> indexAndStockNameList = new Vector<String>();;
    DefaultComboBoxModel indexAndStockModel;
    String optionCode = "";
    DefaultComboBoxModel difTablesModel;
    private int modeCode = OptionsDataAccess.STANDARDMODE;

    public void dataInit() {
        if (!dataInitDone) {
//            Thread t = new Thread(new Runnable() {
//                public void run() {
                    dataInitDone = true;
                    initComboxList();
                    generateEnterLoopList(0);

//                }
//            });
//            t.start();
        }
    }

    public boolean isDataInitDone() {
        return dataInitDone;
    }

    private void initComboxList() {
        // solInfoList = new ArrayList<SingleOptionListInfo>();
        // Added by Rocky;
        boolean indexRight = IQClient.getInstance().getAccessRightController().hasIndexOptionRight();
        boolean stockRight = IQClient.getInstance().getAccessRightController().hasStockOptionRight();

        // System.err.println("indexRight=" + indexRight + "\t stockRight=" + stockRight);

        String screenID = DataLoadScreen.OptionsQuote_ScreenList;
        Util.makeScreenList4Option(indexAndStockNameList, indexAndStockCodeList, screenID, indexRight, stockRight,
                                   solInfoList);

        // PY search configuration
        // cdSearchJPanel.codeSearchListTablePanel.setFutureList(solInfoList);
        cdSearchJPanel.getCurrSelectedTab().setOptionList(solInfoList);
        // To PY search for configuration of Option
        // cdSearchJPanel.codeSearchListTablePanel.setOptionList(solInfoList);
        // cdSearchJPanel.codeSearchListTablePanel.setOptionList(solInfoList);

        // ending of addition by Rocky

        // SwingUtilities.invokeLater(new Runnable() {
        // public void run() {
        // set the default value for combox. default="HSI". if there is no HSI in the list, then set
        // combox.index=0

        dateModel = new DefaultComboBoxModel(indexAndStockNameList);
        indexComboBox.setModel(dateModel);
        if (!dataInitDone)
            return;
        if (indexAndStockCodeList.size() > 0 && indexAndStockCodeList.contains("HSI")) {
            for (int i = 0; i < indexAndStockCodeList.size(); i++) {
                if (indexAndStockCodeList.get(i).equals("HSI")) {
                    indexComboBox.setSelectedIndex(i);
                    //Added by Rocky, to avoid empty screen. We do test this case, with no problem. 
                    optionCode = indexAndStockCodeList.get(i);
  
                    break;
                }
            }
        } else if (indexComboBox.getItemCount() > 0) {
            indexComboBox.setSelectedIndex(0);
        }
        // }
        // });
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

        // check enterloop, need hiden when release to production
        // for (int i = 0; i < enterLoopList.size(); i++) {
        // System.err.println("enterLoopList(" + i + ")=" + enterLoopList.get(i));
        // }

        // enterLoopList.add(1);// HSI
        // enterLoopList.add(0);// HHI
        // enterLoopList.add(2);// MHI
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
        Util.testPanel(new OptionsTopPanel(null), 890, 38);
    }

    public String getMonthCode() {
        return monthCode;
    }

    public void setMonthCode(String monthCode) {
        this.monthCode = monthCode;
    }

    public int getModeCode() {
        return modeCode;
    }

    public void setModeCode(int modeCode) {
        this.modeCode = modeCode;
    }

    public String getOptionCode() {
        return optionCode;
    }

    public void setOptionCode(String optionCode) {
        this.optionCode = optionCode;
    }

    Color whiteColor;

    public void setColor() {
        Color bgColor = ResManager.getColor("FuturesScreen.Title_Bar_BG");

        Color topLaberColor = ResManager.getColor("FururesScreen.topLaberColor");

        whiteColor = ResManager.getColor("OptionsScreen.TextColor");
        this.setBackground(bgColor);

        Color comboxColor = ResManager.getColor("FururesScreen.ComboxColor");
        // indexComboBox.setForeground(whiteColor);
        // monthComboBox.setForeground(whiteColor);
        // differentTablesComboBox.setForeground(whiteColor);
        // indexComboBox.setBackground(comboxColor);
        // differentTablesComboBox.setBackground(comboxColor);
        // monthComboBox.setBackground(comboxColor);

        contractMonthLabel.setForeground(topLaberColor);
        linkLabel.setForeground(topLaberColor);
        differentTablesTextLabel.setForeground(topLaberColor);
        if (cdSearchJPanel != null)
            cdSearchJPanel.setColor();
    }

    private void disableFocusBackground(JComboBox combo, Color bccolor, Color forcolor) {
        if (combo == null) {
            return;
        }

        java.awt.Component comp = combo.getEditor().getEditorComponent();

        if (comp instanceof javax.swing.JTextField) {
            javax.swing.JTextField field = (javax.swing.JTextField) comp;
            field.setEditable(false);
            field.setBackground(bccolor);
            field.setForeground(forcolor);
            field.setSelectionColor(bccolor);
            combo.setEditable(true);
        }
    }

    public void setFont() {
        Font pinYinSrhFont = ResManager.getFont("PinYinSrhFont");
        Font wordFont = ResManager.getFont("FuturesScreen.titleBar");
        Font smallWordFont = ResManager.getFont("FuturesScreen.wordFontSmall");
        contractMonthLabel.setBaseFont(smallWordFont);
        linkLabel.setBaseFont(wordFont);
        // indexComboBox.setBaseFont(wordFont);
        indexComboBox.setBaseFont(pinYinSrhFont);
        monthComboBox.setBaseFont(wordFont);
        differentTablesTextLabel.setBaseFont(smallWordFont);
        differentTablesComboBox.setBaseFont(wordFont);
        cdSearchJPanel.setFont();
    }

    public void setText() {
        contractMonthLabel.setText(ResManager.getText("FuturesScreen.contractMonth"));
        differentTablesTextLabel.setText(ResManager.getText("OptionsScreen.differentTables"));
        linkLabel.setText("<html><u>" + ResManager.getText("FuturesScreen.title") + "</u>");
        Vector<String> difTablesNames = new Vector<String>();
        difTablesNames.add(ResManager.getText("OptionsScreen.differentName1"));
        difTablesNames.add(ResManager.getText("OptionsScreen.differentName2"));
        difTablesNames.add(ResManager.getText("OptionsScreen.differentName3"));
        difTablesNames.add(ResManager.getText("OptionsScreen.differentName4"));
        difTablesNames.add(ResManager.getText("OptionsScreen.differentName5"));
        difTablesNames.add(ResManager.getText("OptionsScreen.differentName6"));
        difTablesNames.add(ResManager.getText("OptionsScreen.differentName7"));
        difTablesModel = new DefaultComboBoxModel(difTablesNames);
        // SwingUtilities.invokeLater(new Runnable() {
        // public void run() {
        differentTablesComboBox.setModel(difTablesModel);
        if (differentTablesComboBox.getItemCount() > modeCode) {
            differentTablesComboBox.setSelectedIndex(modeCode);
        }
        cdSearchJPanel.setText();
        // }
        // });

        // List<String> stockOptionList = Util.getOptionList();
        // indexAndStockCodeList = new Vector<String>();
        // indexAndStockNameList = new Vector<String>();
        // List<String> stocklist = new ArrayList<String>();
        // List<String> indexlist = new ArrayList<String>();
        // List<String> blankList = new ArrayList<String>();
        // Map<String, SingleOptionListInfo> allOptionMap = new HashMap<String, SingleOptionListInfo>();
        // solInfoList = new ArrayList<SingleOptionListInfo>();
        //
        // if (stockOptionList != null) {
        // for (String str : stockOptionList) {
        // String underlyingCode = Util.getOptionUnderlying(str);
        // SingleOptionListInfo info = new SingleOptionListInfo();
        // info.setCode(str);
        // if (underlyingCode == null || underlyingCode.length() < 1) {
        // blankList.add(str);
        // allOptionMap.put(str, info);
        // } else if (com.etnet.ui.formatter.Util.isNumeric(underlyingCode)) {
        // String stockName = Util.getSecName(underlyingCode);
        // stocklist.add(com.etnet.ui.formatter.Util.formatDecimal((Double.parseDouble(underlyingCode)),
        // "00000")
        // + " "
        // + str
        // + " "
        // + FuturesQuotationDataAccess.SEPARTOR + " " + stockName + ";" + str);
        // allOptionMap.put(com.etnet.ui.formatter.Util.formatDecimal((Double.parseDouble(underlyingCode)),
        // "00000")
        // + " "
        // + str
        // + " "
        // + FuturesQuotationDataAccess.SEPARTOR + " " + stockName + ";" + str, info);
        // } else {
        // String indexName = FuturesQuotationDataAccess.getIndexNameByCode(str);
        // if (!indexName.equals("")) {
        // indexlist.add(str + ";" + str + " " + FuturesQuotationDataAccess.SEPARTOR + " " + indexName);
        // allOptionMap.put(str + ";" + str + " " + FuturesQuotationDataAccess.SEPARTOR + " " + indexName,
        // info);
        // } else {
        // indexlist.add(str + ";");
        // allOptionMap.put(str + ";", info);
        // }
        // }
        // }
        // if (IQClient.getInstance().getAccessRightController().hasIndexOptionRight()) {
        // for (String str : blankList) {
        // if (str.equals("GLD")) {
        // if (ResManager.getLanguage() == 0) {
        // indexAndStockNameList.add(str + " " + FuturesQuotationDataAccess.SEPARTOR + " "
        // + FuturesQuotationDataAccess.getIndexNameByCode("GLD") + " "
        // + ResManager.getText("OptionsScreen.optionName"));
        // } else {
        // indexAndStockNameList.add(str + " " + FuturesQuotationDataAccess.SEPARTOR + " "
        // + FuturesQuotationDataAccess.getIndexNameByCode("GLD")
        // + ResManager.getText("OptionsScreen.optionName"));
        // }
        // SingleOptionListInfo info = (SingleOptionListInfo) allOptionMap.get(str);
        // info.setEngName(str + " " + FuturesQuotationDataAccess.SEPARTOR + " "
        // + FuturesQuotationDataAccess.getIndexNameByCode(str, 0) + " "
        // + ResManager.getText("OptionsScreen.optionName", 0));
        // info.setChiSCName(str + " " + FuturesQuotationDataAccess.SEPARTOR + " "
        // + FuturesQuotationDataAccess.getIndexNameByCode(str, 1) + " "
        // + ResManager.getText("OptionsScreen.optionName", 1));
        // info.setChiName(str + " " + FuturesQuotationDataAccess.SEPARTOR + " "
        // + FuturesQuotationDataAccess.getIndexNameByCode(str, 2) + " "
        // + ResManager.getText("OptionsScreen.optionName", 2));
        //
        // indexAndStockCodeList.add(str);
        // info.setCode(str);
        // solInfoList.add(info);
        // }
        // }
        // for (String index : indexlist) {
        // String[] indexInfo = index.split(";", 2);
        // SingleOptionListInfo info = new SingleOptionListInfo();
        // info = (SingleOptionListInfo) allOptionMap.get(index);
        // if (ResManager.getLanguage() == 0) {
        // indexAndStockNameList.add(indexInfo[1] + " " + ResManager.getText("OptionsScreen.optionName"));
        // } else {
        // indexAndStockNameList.add(indexInfo[1] + ResManager.getText("OptionsScreen.optionName"));
        // }
        // indexAndStockCodeList.add(indexInfo[0]);
        // info.setEngName(FuturesQuotationDataAccess.getIndexNameByCode(info.getCode(), 0) + " "
        // + ResManager.getText("OptionsScreen.optionName", 0));
        // info.setChiSCName(FuturesQuotationDataAccess.getIndexNameByCode(info.getCode(), 1)
        // + ResManager.getText("OptionsScreen.optionName", 1));
        // info.setChiName(FuturesQuotationDataAccess.getIndexNameByCode(info.getCode(), 2)
        // + ResManager.getText("OptionsScreen.optionName", 2));
        // solInfoList.add(info);
        // }
        // }
        // if (IQClient.getInstance().getAccessRightController().hasStockOptionRight()) {
        // Collections.sort(stocklist);
        // for (String stock : stocklist) {
        // String[] stockInfo = stock.split(";", 2);
        // SingleOptionListInfo info = new SingleOptionListInfo();
        // info = (SingleOptionListInfo) allOptionMap.get(stock);
        // if (ResManager.getLanguage() == 0) {
        // indexAndStockNameList.add(stockInfo[0] + " " + ResManager.getText("OptionsScreen.optionName"));
        // } else {
        // indexAndStockNameList.add(stockInfo[0] + ResManager.getText("OptionsScreen.optionName"));
        // }
        // String underlyingCode = Util.getOptionUnderlying(info.getCode());
        // info.setEngName(Util.getSecName(underlyingCode, 0) + " "
        // + ResManager.getText("OptionsScreen.optionName", 0));
        // info.setChiSCName(Util.getSecName(underlyingCode, 1)
        // + ResManager.getText("OptionsScreen.optionName", 1));
        // info.setChiName(Util.getSecName(underlyingCode, 2)
        // + ResManager.getText("OptionsScreen.optionName", 2));
        // indexAndStockCodeList.add(stockInfo[1]);
        // solInfoList.add(info);
        // }
        // }
        //            
        //            
        // Added by Rocky;
        this.initComboxList();
        // indexAndStockNameList.clear();
        // indexAndStockCodeList.clear();
        //            
        // List<IndexBaseInfo> list = DataLoadScreen.getScreenList(DataLoadScreen.OptionsQuote_ScreenList);
        // if(list != null){
        // for (IndexBaseInfo info : list) {
        // String code = info.getCode();
        // String name = info.getName();
        //                	
        // indexAndStockCodeList.add(info.getCode());
        // indexAndStockNameList.add(info.getName());
        // }
        // }
        // //ending of addition by Rocky
        //            
        // cdSearchJPanel.codeSearchListTablePanel.setOptionList(solInfoList);
        //
        // indexAndStockModel = new DefaultComboBoxModel(indexAndStockNameList);
        // SwingUtilities.invokeLater(new Runnable() {
        // public void run() {
        // indexComboBox.setModel(indexAndStockModel);
        // if (indexComboBox.getItemCount() > comboxIndex) {
        // indexComboBox.setSelectedIndex(comboxIndex);
        // }
        // }
        // });
        // }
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

    public void setCode(String code) {
        this.optionCode = code;
    }

    public JTextField getTextField() {
        return textField;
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

    public void setSelectedItem() {
        for (int i = 0; i < indexAndStockNameList.size(); i++) {
            String name = indexAndStockNameList.get(i);
            String codeName = indexAndStockCodeList.get(i);

            // if (name.indexOf(optionCode) != -1) {
            // if (codeName != null && codeName != null && codeName.indexOf(optionCode) != -1) {
            if (codeName != null && codeName.equalsIgnoreCase(optionCode)) {
                textField.setText(name);
                textField.selectAll();
                if (indexComboBox.getItemCount() != 0)
                    indexComboBox.setSelectedIndex(i);
            }
        }
    }

    public void setCdSearchJPanel(CodeSearchJPanel cdSearchJPanel) {
        new ToolKitMouseEvent(cdSearchJPanel);
    }

    class SpaceAction extends AbstractAction {
        public void actionPerformed(ActionEvent e) {
            JComboBox comboBox = (JComboBox) e.getSource();
            ComboBoxEditor editor = comboBox.getEditor();
            JTextField text = (JTextField) editor.getEditorComponent();
            if (!"".equals(text.getText().trim())) {
                cdSearchJPanel.getCurrSelectedTab().setPageDown();
            }
        }
    }
}
