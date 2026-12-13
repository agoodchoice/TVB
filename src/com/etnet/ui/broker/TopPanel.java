package com.etnet.ui.broker;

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
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.AbstractAction;
import javax.swing.ComboBoxEditor;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.RootPaneContainer;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.PlainDocument;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.componets.IQTrapezoidTagPanel;
import com.etnet.ui.monitorlist.CodeSearchJPanel;
import com.etnet.ui.translog.Util;
import com.etnet.utilities.CharSort;

public class TopPanel extends JPanel {

    BrokerTransAnalysisScreen screen;

    IQTrapezoidTagPanel tagPanel;

    /** The index for the tabmenu */
    int selectedTagIndex = -1;
    IQLabel brokerTraceTextLabel = new IQLabel();
    IQLabel dateTextLabel = new IQLabel();
    IQComboBox dateComboBox = new IQComboBox();
    IQLabel securityCodeLabel = new IQLabel();
    IQLabel securitiesNameLabel = new IQLabel();
    IQTextField securitiesTextField = new IQTextField();
    IQComboBox brokerComboBox = new IQComboBox();
    ComboBoxEditor brokerComboBoxEditor;
    JTextField brokerComboTextField = null;
    boolean brokerSearchDone = false;

    private String sessionSecurityString = "";
    private String sessionBrokerCode = "";

    CharSort chSort = new CharSort(ResManager.getLanguage());

    private static JLayeredPane layeredPane;
    private static RootPaneContainer topContainer;

    public CodeSearchJPanel cdSearchJPanel;
    public BrokerSearchJPanel brokerSearchJPanel;

    String dateStr;
    int dateBoxIndex = 0;

    Color blackColor = null;
    Color greyColor = null;
    Color selectAllColor = null;
    // Font brokerCodeNameFont = null;
    Font pinYinSrhFont = null;
    // Font prestringFont = null;

    String stockPreString = null; // BrokerTransScreen.StockPreString
    String brokerPreString = null; // BrokerTransScreen.BrokerPreString
    boolean isUserAction = true;
    boolean decimalPressed = false;
    double autoResizeRatio = IQController.monitorRatio;

    public TopPanel(BrokerTransAnalysisScreen screen) {
        super();
        this.screen = screen;
        createGUI();
        setColor();
        setFont();
        setText();
        screen.setCdSearchJPanel(cdSearchJPanel);
        screen.setBrokerSearchJPanel(brokerSearchJPanel);
    }

    public void storeSession() {
        storeSessionForSecurity();
        storeSessionForBroker();
    }

    public void storeSessionForSecurity() {
        sessionSecurityString = stockCodeStr;
    }

    public void storeSessionForBroker() {
        sessionBrokerCode = brokerCode;
    }

    public void setSessionForSecurityToStockCodeStr() {
        stockCodeStr = sessionSecurityString;
    }

    public void restoreSessionForBroker() {
        if ((brokerCodeList == null) || (brokerCodeList.size() <= 0)) {
            return;
        }
        if ((sessionBrokerCode == null) || (sessionBrokerCode.trim().equals(""))) {
            return;
        }
        int brokerIndex = brokerCodeList.indexOf(sessionBrokerCode);
        brokerIndex++;
        brokerComboBox.setSelectedIndex(brokerIndex);
    }

    public void restoreSessionForSecurity() {
        if ((sessionSecurityString == null) || (sessionSecurityString.trim().equals(""))) {
            return;
        }
        boolean isSameStock = stockCodeStr.equals(sessionSecurityString.trim());
        stockCodeStr = sessionSecurityString.trim();
        if (!sessionSecurityString.equals(securitiesTextField.getText())) {
            if (isInteger(stockCodeStr) && !((Util.getSecName(stockCodeStr, ResManager.getLanguage())).equals(""))) {
                // securitiesTextField.setText("");
                securitiesTextField.setText(stockPreString);
                securitiesTextField.selectAll();

                securityCodeLabel.setText(stockCodeStr);
                securitiesNameLabel.setText(Util.getSecName(stockCodeStr, ResManager.getLanguage()));
                if (!isSameStock) {
                    screen.changePanel(BrokerTransAnalysisScreen.ANABYSTOCK);
                    screen.getActivePanel().setActive(true);
                }
            } else if (!stockCodeStr.equals("") && !stockCodeStr.equals(stockPreString)) {
                cdSearchJPanel.getCurrSelectedTab().changeDefaultCode();
            }
        }

    }

    public void createGUI() {

        // buttonToIndustry.setActionCommand("TECHNICAL_ANALYZE");
        // buttonToIndustry.addActionListener(this);
        // buttonToIndustry.setPreferredSize(new Dimension(80, 22));
        /* CodeSearchJPanel */
        cdSearchJPanel = new CodeSearchJPanel(screen, false);
        brokerSearchJPanel = new BrokerSearchJPanel(screen);

        tagPanel = new IQTrapezoidTagPanel() {
            /**
             * init panel
             */
            public void createGUI() {
                // this.setTagHeight(23);
                this.setTagHeight(25);
                this.setForespace(5);
                this.setTagStart(4);

                this.setTitles(new ArrayList<String>());
                this.addMouseListener(new MouseAdapter() {
                    public void mousePressed(MouseEvent e) {
                        // System.out.println("tag is pressed");
                        int changed = actionMouse(e);
                        if (changed == IQTrapezoidTagPanel.TAG_CHANGED) {
                            selectedTagIndex = tagPanel.getSelectedIndex();
                            // System.out.println("tag index = " + selectedTagIndex);
                            changeHeader(selectedTagIndex);
                            screen.changePanel(selectedTagIndex);
                        }
                    }
                });
            }
        };
        tagPanel.setRoundRectStyle(true);
        double width = 767d;
        double height = 35d;
        /*
         * double[][] size = { { 71 / width, 108 / width, 7 / width, 5 / width, 54 / width, 50 / width, 120 / width, 20
         * / width, 36 / width, 160 / width, 10 / width, 59 / width, 64 / width }, { 4 / height, 26 / height, 4 / height
         * } };// 50 this.setLayout(new TableLayout(size));
         */
        /*
         * double[][] size = { { 120 / width, 108 / width, 7 / width, 5 / width, 54 / width, 50 / width, 120 / width, 1
         * / width, 1 / width, 1 / width, 76 / width, 160 / width, 64 / width }, { 4 / height, 26 / height, 4 / height }
         * };
         */
        // double[][] size = {
        // { 120 / width, 108 / width, 7 / width, 5 / width, 54 / width, 50 /
        // width, 120 / width, 1 / width,
        // 1 / width, 1 / width, 70 / width, 160 / width, 3 / width, 64 / width,
        // 3 / width },
        // { 4 / height, 26 / height, 4 / height } };// 50
        double[][] size = {
        // { 226 / width, 7 / width, 88 / width, 50 / width, 120 /
                // width, TableLayout.FILL, 90 / width, 60 / width, 3 / width,
                // 108 / width, 3 / width },
                { 250 / width, 7 / width, 88 / width, 50 / width, 120 / width, TableLayout.FILL, 60 / width,
                        60 / width, 3 / width, 108 / width, 3 / width }, { 5 / height, 26 / height, 4 / height } };// 50

        this.setLayout(new TableLayout(size));
        // this.add(brokerTraceTextLabel, "0,1");
        this.add(tagPanel, "0,1,0,2");
        // this.add(dateComboBox, "1,1");
        this.add(securitiesTextField, "2,1");
        this.add(securityCodeLabel, "3,1");
        this.add(securitiesNameLabel, "4,1");

        // this.add(brokerComboBox, "6,1");
        // this.add(brokerComboBox, "2,1,3,1");
        this.add(brokerComboBox, "2,1,4,1");

        this.add(dateTextLabel, "7,1");
        this.add(dateComboBox, "9,1");

        // this.add(brokerButtonTextLabel, "9,1");
        // this.add(buttonToIndustry, "12,1");
        // this.add(industryHyperLinkLabel, "12,1");
        // this.add(transHyperLinkLabel, "12,1");

        // System.out.println("topPanel's init(), stockCode="+IQController.getScreenCode(BROKER_TRANSACTION_ID));
        // System.out.println("topPanel's init(), stockCode="+IQController.getInstance().getScreenCode(BROKER_TRANSACTION_ID));

        // Disabled by Rocky
        // String code = IQController.getInstance().getScreenCode(BROKER_TRANSACTION_ID);
        //
        // if (IQController.getInstance().getScreenCode(BROKER_TRANSACTION_ID) == null
        // || "".equals(IQController.getInstance().getScreenCode(BROKER_TRANSACTION_ID))) {
        // this.changeHeader(BrokerTransAnalysisScreen.ANABYINDUSTRY);
        // } else {
        // this.changeHeader(BrokerTransAnalysisScreen.ANABYSTOCK);
        // screen.changePanel(BrokerTransAnalysisScreen.ANABYSTOCK);
        // }
        // this.changeHeader(BrokerTransAnalysisScreen.ANABYINDUSTRY);

        // tagPanel
        tagPanel.setAlignmentX(CENTER_ALIGNMENT);
        tagPanel.setAlignmentY(BOTTOM_ALIGNMENT);
        brokerTraceTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        dateTextLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        securityCodeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        securitiesTextField.setHorizontalAlignment(SwingConstants.LEFT);
        // brokerButtonTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        // industryHyperLinkLabel.setHorizontalAlignment(SwingConstants.CENTER);
        // transHyperLinkLabel.setHorizontalAlignment(SwingConstants.CENTER);

        KeyStroke ks_space = KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0);
        securitiesTextField.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_space, "space");
        securitiesTextField.getActionMap().put("space", new SpaceAction());

        dateComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    dateStr = unFormatDateStr((String) dateComboBox.getSelectedItem());
                    dateBoxIndex = dateComboBox.getSelectedIndex();
                    screen.getActivePanel().changeDate(dateStr);
                }
            }
        });

        securitiesTextField.setForeground(blackColor);

        securitiesTextField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                stockCodeStr = securitiesTextField.getText().trim();
                if (Util.validateCode(stockCodeStr)) {
                    String newCode = Util.codeTrim(stockCodeStr);
                    if (!Util.getSecName(newCode, ResManager.getLanguage()).equals("")) {
                        securitiesTextField.setText(stockPreString);
                        securitiesTextField.selectAll();
                        securityCodeLabel.setText(newCode);
                        securitiesNameLabel.setText(Util.getSecName(newCode, ResManager.getLanguage()));
                        // System.out.println("brokertran's toppan, stockcode="+stockCodeStr+" and namelabel="+
                        // Util.getSecName(stockCodeStr, ResManager.getLanguage()));
                        // clearBrokerCode();
                        screen.changePanel(BrokerTransAnalysisScreen.ANABYSTOCK);
                    }
                } else if (!stockCodeStr.equals("") && !stockCodeStr.equals(stockPreString)) {
                    cdSearchJPanel.getCurrSelectedTab().changeDefaultCode();
                } else if (stockCodeStr.equals("") || stockCodeStr.equals(stockPreString)) {
                    stockCodeStr = securityCodeLabel.getText();
                }
                // securitiesTextField.setText(stockPreString);
                // securitiesTextField.setForeground(greyColor);
                // securitiesTextField.setBackground(selectAllColor);
                // securitiesTextField.selectAll();
            }
        });

        securitiesTextField.addMouseListener(new MouseAdapter() {

            public void mouseClicked(MouseEvent e) {
                securitiesTextField.setText("");
                securitiesTextField.setForeground(blackColor);
                securitiesTextField.selectAll();
            }

            public void mousePressed(MouseEvent e) {
                securitiesTextField.setText("");
                securitiesTextField.setForeground(blackColor);
                securitiesTextField.selectAll();
            }

        });
        securitiesTextField.setDocument(new PlainDocument() {
            @Override
            public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
                if (str.equals("/") || str.equals(" ") || str.equals("*") || str.equals("+") || str.equals("-")
                        || str.equals(".")) {
                    return;
                }
                super.insertString(offs, str, a);
            }
        });

        securitiesTextField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                topContainer = getTopContainer(screen);

                if (topContainer == null) {
                    return;
                }

                layeredPane = topContainer.getLayeredPane();
                Point p = ResManager.getRBPoint(topContainer, screen);
                if (layeredPane != null) {
                    // if input is stock, no code search
                    if (isNum(securitiesTextField.getText())) {
                        setCodeSearchVisible(false);
                        return;
                    }
                    int x = (int) p.getX() - getWidth() + securitiesTextField.getX() - 5;
                    int y = (int) p.getY() + securitiesTextField.getHeight() - 25;
                    // int y = TopPanel.this.getHeight() + securitiesTextField.getHeight() + 15;
                    // cdSearchJPanel.setBounds(x, y, (int)(getWidth()/2),
                    // (int)(IQClient.PARENT_FRAME.getHeight()/2.6));
                    // if (!isNum(securitiesTextField.getText())) {

                    cdSearchJPanel.setBounds(x, y, (int) ((getWidth() / 2.4)),
                                             (int) ((IQClient.HEIGHT / 3.0D * ((TableLayout) getLayout()).ratio)));
                    cdSearchJPanel.getCurrSelectedTab().highlightRow = 0;
                    cdSearchJPanel.getCurrSelectedTab().setTableInfocus(false);
                    // cdSearchJPanel.codeSearchListTablePanel.setHighlightString(securitiesTextField.getText()
                    // .toUpperCase());
                    layeredPane.add(cdSearchJPanel, JLayeredPane.POPUP_LAYER, 0);
                    // }

                }

                securitiesTextField.requestFocusInWindow();

                switch (e.getKeyCode()) {
                case KeyEvent.VK_ENTER:
                    break;
                case KeyEvent.VK_ESCAPE:
                    // System.err.println("VK_ESCAPE keyReleased from sec textfield in TopPanel of broker trans!");
                    setCodeSearchVisible(false);
                    securitiesTextField.setText(stockPreString);
                    // securitiesTextField.setForeground(greyColor);

                    securitiesTextField.selectAll();
                    break;
                case KeyEvent.VK_SPACE:
                    break;
                case KeyEvent.VK_DOWN:
                    cdSearchJPanel.getCurrSelectedTab().setTableInfocus(true);
                    cdSearchJPanel.getCurrSelectedTab().getCodeSearchTable().requestFocusInWindow();
                    break;
                case KeyEvent.VK_UP:
                    cdSearchJPanel.getCurrSelectedTab().setCurrPage(1);
                    break;
                case KeyEvent.VK_PAGE_DOWN:
                    cdSearchJPanel.getCurrSelectedTab().setCurrPage(0);
                    break;
                case KeyEvent.VK_PAGE_UP:
                    cdSearchJPanel.getCurrSelectedTab().setCurrPage(1);
                    break;
                case KeyEvent.VK_DECIMAL:
                    securitiesTextField.setText(stockPreString);
                    // securitiesTextField.setForeground(greyColor);
                    securitiesTextField.selectAll();
                    break;
                default:
                    // cdSearchJPanel.codeSearchListTablePanel
                    // .query(securitiesTextField.getText().toUpperCase(), null, "");
                    setCodeSearchVisible(true);
                    break;
                }
                if ("".equals(securitiesTextField.getText()) || securitiesTextField.getText().equals(stockPreString))
                    setCodeSearchVisible(false);
            }
        });

        Document doc = securitiesTextField.getDocument();
        doc.addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) {
            }

            public void insertUpdate(DocumentEvent e) {
                String tempStr = securitiesTextField.getText().trim();
                if (!"".equals(tempStr) && !tempStr.equals(stockPreString)) {
                    if (isNum(securitiesTextField.getText()))
                        return;
                    cdSearchJPanel.query(securitiesTextField.getText().toUpperCase(), screen.getCode());
                }
            }

            public void removeUpdate(DocumentEvent e) {
                String tempStr = securitiesTextField.getText().trim();
                if (!"".equals(tempStr) && !tempStr.equals(stockPreString)) {
                    if (isNum(securitiesTextField.getText()))
                        return;
                    cdSearchJPanel.query(securitiesTextField.getText().toUpperCase(), screen.getCode());
                }
            }
        });

        securitiesTextField.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) {
                cdSearchJPanel.getCurrSelectedTab().setTableInfocus(false);
                securitiesTextField.setText(stockPreString);
                securitiesTextField.selectAll();
            }

            public void focusLost(FocusEvent e) {
                if (!cdSearchJPanel.getCurrSelectedTab().getTableInfocus()) {
                    securitiesTextField.setText(stockPreString);
                }
            }
        });

        KeyStroke ks = KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0);
        brokerComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks, "down");
        brokerComboBox.getActionMap().put("down", new DownAction());

        KeyStroke ks_numpad2 = KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD2, 0);
        brokerComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_numpad2, "noList");
        brokerComboBox.getActionMap().put("noList", new NoListAction());

        KeyStroke ks_space2 = KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0);
        brokerComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_space2, "space");
        brokerComboBox.getActionMap().put("space", new ComboxSpaceAction());

        brokerComboBox.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (e.getModifiers() == ActionEvent.MOUSE_EVENT_MASK) {
                    int index = brokerComboBox.getSelectedIndex();
                    if (index > 0) {
                        if (brokerCode.equals(brokerCodeList.get(index - 1))) {
                            return;
                        }
                        brokerCode = brokerCodeList.get(index - 1);
                        brokerName = brokerNameList.get(index);
                        if (isUserAction) {
                            screen.changePanel(BrokerTransAnalysisScreen.ANABYBROKER);
                            setBrokerSearchDone(true);
                            brokerComboTextField.selectAll();
                            setBrokerSearchVisible(false);
                        }
                    } else if (index == 0) {
                        brokerCode = "";
                        brokerName = "";
                        screen.cleanPanel(BrokerTransAnalysisScreen.ANABYBROKER);
                        brokerComboTextField.selectAll();
                    }
                }
            }
        });
        brokerComboBox.setEditable(true);

        brokerComboBoxEditor = brokerComboBox.getEditor();

        brokerComboTextField = (JTextField) brokerComboBox.getEditor().getEditorComponent();

        brokerComboTextField.setText(brokerPreString);
        brokerComboTextField.setForeground(blackColor);
        brokerComboTextField.setBackground(selectAllColor);
        brokerComboTextField.selectAll();

        brokerComboBoxEditor.addActionListener(new ActionListener() {
            String searchTxt;

            public void actionPerformed(ActionEvent e) {
                searchTxt = brokerComboTextField.getText();
                if (isNum(searchTxt)) {
                } else if (!searchTxt.trim().equals("") && !searchTxt.equals(brokerPreString)) {
                    brokerSearchJPanel.brokerSearchListTablePanel.changeDefaultCode();
                } else {
                    // brokerComboTextField.setForeground(blackColor);
                }
                // brokerComboTextField.setText("");
            }
        });

        brokerComboTextField.addMouseListener(new MouseAdapter() {

            public void mouseClicked(MouseEvent e) {
                // brokerComboTextField.setText("");
                if (brokerComboTextField.getText().trim().equals(brokerPreString)) {
                    brokerComboTextField.setText("");
                    // brokerComboTextField.setForeground(blackColor);
                    // brokerComboTextField.setBackground(selectAllColor);
                }
            }

            public void mousePressed(MouseEvent e) {
                if (brokerComboTextField.getText().trim().equals(brokerPreString)) {
                    brokerComboTextField.setText("");
                }
            }

        });

        brokerComboTextField.setDocument(new PlainDocument() {
            @Override
            public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
                if (str.equals("/") || str.equals(" ") || str.equals("*") || str.equals("+") || str.equals("-")
                        || str.equals(".")) {
                    return;
                }
                super.insertString(offs, str, a);
            }
        });

        brokerComboTextField.addKeyListener(new java.awt.event.KeyAdapter() {
            // boolean isFirstKeyIn = true;
            // int idxSelected = -1;
            boolean isBrokerCode = false;
            String txtFieldValue;
            String txtBrokCodeToName = "-1";
            boolean isBrokerFound = false;

            public void keyReleased(KeyEvent e) {
                isBrokerFound = false;
                txtFieldValue = brokerComboTextField.getText();
                // System.out.println("txtFieldValue = "+txtFieldValue+" And KeyEvent.VK_DOWN="+KeyEvent.VK_DOWN+" and e.getKeyCode()="+e.getKeyCode());
                // System.out.println("txtFieldValue = "+txtFieldValue+" And KeyEvent.VK_MULTIPLY="+KeyEvent.VK_MULTIPLY+" and e.getKeyCode()="+e.getKeyCode());
                if (e.getKeyCode() == KeyEvent.VK_MULTIPLY)
                    return;
                if (isNum(txtFieldValue)) {
                    isBrokerCode = true;
                } else {
                    isBrokerCode = false;
                    for (int i = 0; i < brokerNameList.size(); i++) {
                        if (brokerNameList.get(i).equals(txtFieldValue)) {
                            // System.out.println("txtFieldValue = "+txtFieldValue);
                            setBrokerSearchVisible(false);
                            isBrokerFound = true;
                            break;
                        }
                    }
                    if (isBrokerFound) {
                        setBrokerSearchDone(true);
                        brokerComboTextField.selectAll();
                    } else {
                        setBrokerSearchDone(false);
                    }
                }

                // setBrokerSearchDone(false);
                // isUserAction = false;

                topContainer = getTopContainer(screen);
                if (topContainer == null) {
                    return;
                }
                layeredPane = topContainer.getLayeredPane();
                Point p = ResManager.getRBPoint(topContainer, screen);
                if (layeredPane != null && !isBrokerCode) {
                    // if (layeredPane != null) {
                    // int x = (int) p.getX() - getWidth() +
                    // brokerComboTextField.getX() - 5;
                    // int x = (int) p.getX() + brokerComboTextField.getX() -
                    // brokerComboTextField.getWidth() - 5;
                    // //System.out.println("p.getX =" + p.getX() +
                    // " and brokerComboTextField.getWidth()=" +
                    // brokerComboTextField.getWidth());
                    // //System.out.println("tagPanel.getBounds().getX() ="
                    // +tagPanel.getBounds().getX() +
                    // " and tagPanel.getWidth()=" + tagPanel.getWidth());
                    // int x = (int) p.getX() - brokerComboTextField.getWidth()
                    // - 225;
                    // int x = tagPanel.getWidth() + 107;
                    int x = (int) p.getX() - getWidth() + brokerComboBox.getX();
                    int y = (int) p.getY() + brokerComboTextField.getHeight() - 25;

                    brokerSearchJPanel.setBounds(x, y, (int) (getWidth() / 2.4),
                                                 (int) (IQClient.HEIGHT / 3.0D * ((TableLayout) getLayout()).ratio));
                    brokerSearchJPanel.brokerSearchListTablePanel.highlightRow = 0;
                    brokerSearchJPanel.brokerSearchListTablePanel.setTableInfocus(false);

                    layeredPane.add(brokerSearchJPanel, JLayeredPane.POPUP_LAYER, 0);

                    // setBrokerSearchVisible(false);

                }

                brokerComboTextField.requestFocusInWindow();

                switch (e.getKeyCode()) {
                case KeyEvent.VK_ENTER:
                    // System.out.println("VK_ENTER in brokerComboTextField");
                    // System.out.println("txtFieldValue = "+txtFieldValue);
                    setBrokerSearchVisible(false);

                    // brokerComboTextField.setText("");
                    // System.out.println("txtFieldValue = "+txtFieldValue);
                    // isBrokerFound = false;
                    if (isBrokerCode) {
                        String formattedText = com.etnet.ui.util.Formatter.formatBrokerCode(txtFieldValue);

                        txtBrokCodeToName = Util.getUngroupBrokerName(formattedText); // Util.getBrokerName(brokerCode)

                        // System.out.println("BrokCode = " + txtFieldValue + " covert to txtBrokCodeToName = "
                        // + txtBrokCodeToName);

                        if ("".equals(txtBrokCodeToName)) {
                            isBrokerFound = false;
                        } else {
                            isBrokerFound = true;

                        }

                        // System.out.println("brokerNameList.size() = "+brokerNameList.size());
                        for (int i = 0; i < brokerNameList.size(); i++) {
                            // if (
                            // brokerNameList.get(i).equals(txtBrokCodeToName)
                            // || brokerNameList.get(i).indexOf(txtFieldValue)
                            // != -1) {
                            if (brokerNameList.get(i).equals(txtBrokCodeToName)) {
                                // System.out.println("brokerNameList.get("+i+") = "+brokerNameList.get(i));
                                brokerComboBox.setSelectedIndex(i);
                                if (i < 1) {
                                    brokerComboTextField.selectAll();
                                    return;
                                }

                                brokerCode = brokerCodeList.get(i - 1);
                                brokerName = brokerNameList.get(i);
                                // System.out.println("brokerCode="+brokerCode+" and brokerNameList.get("+i+") = "+brokerName);
                                // setBrokerCodeStr(brokerCode);
                                // clearStockCode();
                                brokerComboTextField.setText(brokerName);
                                // brokerComboTextField.setFont(pinYinSrhFont);
                                // brokerComboTextField.setForeground(blackColor);
                                // brokerComboTextField.setBackground(selectAllColor);
                                brokerComboTextField.selectAll();
                                setBrokerSearchDone(true);
                                isUserAction = true;
                                setBrokerSearchVisible(false);
                                isBrokerFound = true;

                                screen.changePanel(BrokerTransAnalysisScreen.ANABYBROKER);

                                break;
                            }
                        }
                    }
                    if (!isBrokerFound) {
                        // brokerComboTextField.setText("");
                        // System.out.println("Cannot found broker");
                        // brokerComboBox.setSelectedIndex(0);
                        brokerComboTextField.setText(brokerPreString);
                        // brokerComboTextField.setForeground(greyColor);
                        // brokerComboTextField.setForeground(blackColor);
                        brokerComboTextField.setBackground(selectAllColor);
                        // brokerComboTextField.setBackground(Color.WHITE);

                        brokerComboTextField.repaint();
                        brokerComboBox.repaint();
                        brokerComboTextField.selectAll();
                        // brokerComboTextField.requestFocus();
                        isUserAction = true;
                        isBrokerFound = false;

                    }
                    break;

                case KeyEvent.VK_ESCAPE:
                    // brokerComboTextField.setText("");
                    setSelectedItem();
                    setBrokerSearchVisible(false);
                    break;

                case KeyEvent.VK_SPACE:
                    break;
                case KeyEvent.VK_DOWN:
                    // System.out.println("Key arrow down pressed in Broker trans TopPanel!");
                    if ("".equals(txtFieldValue) || isNum(txtFieldValue)) {
                        // System.out.println("In Key arrow down pressed case, txtFieldValue=\"\" || isNum(txtFieldValue)");
                        setBrokerSearchVisible(false);
                        return;
                    }
                    brokerSearchJPanel.brokerSearchListTablePanel.setTableInfocus(true);
                    brokerSearchJPanel.brokerSearchListTablePanel.getBrokerSearchTable().requestFocus();
                    int selectRow = brokerSearchJPanel.brokerSearchListTablePanel.getBrokerSearchTable()
                            .getSelectedRow();
                    if (selectRow == 0)
                        brokerSearchJPanel.brokerSearchListTablePanel.getBrokerSearchTable().setRowSelectionInterval(1,
                                                                                                                     1);

                    break;
                case KeyEvent.VK_UP:
                    brokerSearchJPanel.brokerSearchListTablePanel.setCurrPage(1);
                    // setBrokerSearchVisible(true);
                    break;
                case KeyEvent.VK_PAGE_DOWN:
                    brokerSearchJPanel.brokerSearchListTablePanel.setCurrPage(0);
                    // setBrokerSearchVisible(true);
                    break;
                case KeyEvent.VK_PAGE_UP:
                    brokerSearchJPanel.brokerSearchListTablePanel.setCurrPage(1);
                    // setBrokerSearchVisible(true);
                    break;
                case KeyEvent.VK_DECIMAL:
                    // System.out.println("VK_DECIMAL in brokerComboTextField, txtFieldValue="+txtFieldValue);
                    // brokerComboTextField.setText(ResManager.getText("BrokerTransScreen.BrokerPreString"));

                    if (getDecimalPressed()) {
                        brokerComboTextField.setText(Util.getBrokerName(getBrokerCodeStr()));
                    } else {
                        brokerComboTextField.setText(brokerPreString);
                        brokerComboTextField.selectAll();
                    }
                    if (!"".equals(txtFieldValue) && !txtFieldValue.equals(brokerPreString)) {
                        brokerComboTextField.setText(txtFieldValue);
                        brokerComboTextField.selectAll();
                    }

                    break;
                case KeyEvent.VK_DIVIDE:
                    break;
                default:
                    // brokerSearchJPanel(textField.getText().toUpperCase(),
                    // null, "");
                    if (!isBrokerCode && !isBrokerSearchDone()) {
                        brokerComboBox.setPopupVisible(false);
                        setBrokerSearchVisible(true);
                        brokerSearchJPanel.brokerSearchListTablePanel.setTableInfocus(true);
                        // brokerComboTextField.selectAll();
                    }
                    break;
                }
                if ("".equals(txtFieldValue.trim()) || isBrokerCode
                        || txtFieldValue.equals(ResManager.getText("BrokerTransScreen.BrokerPreString"))) {
                    setBrokerSearchVisible(false);
                }

                // if (!isBrokerCode ) {
                // brokerComboTextField.selectAll();
                // }

            }
        });

        Document brokerFirmDoc = brokerComboTextField.getDocument();
        brokerFirmDoc.addDocumentListener(new DocumentListener() {
            String searchTxt;

            public void changedUpdate(DocumentEvent e) {
            }

            public void insertUpdate(DocumentEvent e) {
                searchTxt = brokerComboTextField.getText();
                if (!"".equals(searchTxt) && !searchTxt.equals(brokerPreString)) {
                    // brokerComboTextField.setFont(pinYinSrhFont);
                    // brokerComboTextField.setForeground(blackColor);
                    // brokerComboTextField.setBackground(selectAllColor);

                    if (isNum(searchTxt)) {
                        return;
                    }

                    brokerSearchJPanel.brokerSearchListTablePanel.setHighlightString(searchTxt.toUpperCase());
                    brokerSearchJPanel.brokerSearchListTablePanel.query(searchTxt.toUpperCase(), 0, true);
                    // cdSearchJPanel.setVisible(true);
                }
            }

            public void removeUpdate(DocumentEvent e) {
                searchTxt = brokerComboTextField.getText();
                // System.out.println("removeUpdate in TopPanel, searchTxt="+searchTxt);
                if (!"".equals(searchTxt) && !searchTxt.equals(brokerPreString)) {
                    if (isNum(searchTxt))
                        return;
                    brokerSearchJPanel.brokerSearchListTablePanel.setHighlightString(searchTxt.toUpperCase());
                    brokerSearchJPanel.brokerSearchListTablePanel.query(searchTxt.toUpperCase(), 0, true);
                } else {
                    brokerSearchJPanel.brokerSearchListTablePanel.setHighlightString("");
                    brokerSearchJPanel.setVisible(false);
                }
            }
        });

        brokerComboTextField.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) {
                // //System.out.println("focus Gained in brokerComboTextField!!!");
                brokerSearchJPanel.brokerSearchListTablePanel.setTableInfocus(false);
                setBrokerSearchVisible(false);
                brokerComboTextField.selectAll();

                if (!isBrokerSearchDone() || "".equals(brokerComboTextField.getText().trim())
                        || brokerPreString.equals(brokerComboTextField.getText().trim())) {
                    brokerComboTextField.setText(brokerPreString);
                    brokerComboTextField.setBackground(selectAllColor);
                }

            }

            public void focusLost(FocusEvent e) {
                // System.out.println("focus lost in brokerComboTextField!!!");
                if (!brokerSearchJPanel.brokerSearchListTablePanel.getTableInfocus() && !isBrokerSearchDone()) {
                    // System.out.println("focus lost and TableInfocus=false and isBrokerSearchDone=false!!!");
                    setBrokerSearchVisible(false);
                    // brokerComboTextField.setText(ResManager.getText("BrokerTransScreen.BrokerPreString"));
                }
                // Special handle keypress "/" case
                if ("".equals(brokerComboTextField.getText().trim()) && brokerName != null && !"".equals(brokerName)) {
                    // System.out
                    // .println("in TopPanel of broker trans, when focus lost, brokerComboTextField=\"\", set back brokername="
                    // + brokerName);
                    brokerComboTextField.setText(brokerName);
                    setBrokerSearchVisible(false);
                    brokerComboTextField.selectAll();
                }

            }
        });
    }

    public JTextField getBrokerTextField() {
        return brokerComboTextField;
    }

    public IQComboBox getBrokerComboBox() {
        return brokerComboBox;
    }

    public void changeHeader(int selectedIndex) {
        tagPanel.setSelectedIndex(selectedIndex);
        switch (selectedIndex) {
        case 0:
            // stockTextfield, borkerfirm combo, data comb hidden
            // dateComboBox always visible
            securitiesTextField.setVisible(false);
            securityCodeLabel.setVisible(false);
            securitiesNameLabel.setVisible(false);
            brokerComboBox.setVisible(false);
            break;

        case 1:
            // AnaStockTransPanel.this.remove(topTenInOutFlowStockPanel);
            // AnaStockTransPanel.this.add(topTenTurnoverStockPanel, "0,1,3,1");

            // borkerfirm combo, data comb hidden
            securitiesTextField.setVisible(true);
            securityCodeLabel.setVisible(true);
            securitiesNameLabel.setVisible(true);
            brokerComboBox.setVisible(false);
            break;

        case 2:
            // borkerfirm combo, data comb hidden
            securitiesTextField.setVisible(false);
            securityCodeLabel.setVisible(false);
            securitiesNameLabel.setVisible(false);
            brokerComboBox.setVisible(true);
            // brokerComboTextField.selectAll();
            break;
        }
        this.revalidate();
        this.repaint();
        setFocus(selectedIndex);
    }

    public void stockAna() {
        if (isInteger(stockCodeStr) && !((Util.getSecName(stockCodeStr, ResManager.getLanguage())).equals(""))) {
            securityCodeLabel.setText(stockCodeStr);
            securitiesNameLabel.setText(Util.getSecName(stockCodeStr, ResManager.getLanguage()));
            // clearBrokerCode();
            screen.changePanel(BrokerTransAnalysisScreen.ANABYSTOCK);
            changeHeader(BrokerTransAnalysisScreen.ANABYSTOCK);
        }
        securitiesTextField.setText("");
    }

    public void clearStockCode() {
        securityCodeLabel.setText("");
        securitiesTextField.setText("");
        securitiesNameLabel.setText("");
        stockCodeStr = "";

        securitiesTextField.setText(stockPreString);
        // securitiesTextField.setForeground(greyColor);
        securitiesTextField.setForeground(blackColor);
        securitiesTextField.setBackground(selectAllColor);
        securitiesTextField.selectAll();
        // queryStr = "";
    }

    private void clearBrokerCode() {
        if (brokerComboBox.getModel().getSize() > 0)
            // brokerComboBox.setSelectedIndex(0);
            brokerComboBox.setSelectedIndex(-1);
        brokerCode = "";
        brokerName = "";
    }

    private String brokerCode = "";
    private String brokerName = "";

    public String getBrokerCodeStr() {
        return brokerCode;
    }

    public void setBrokerCodeStr(String brokerCode) {
        this.brokerCode = brokerCode;
    }

    private String unFormatDateStr(String date) {
        String[] strs = date.split("/");
        String newDateStr = strs[2] + strs[1] + strs[0];
        return newDateStr;
    }

    public String getDateStr() {
        return dateStr;
    }

    public void setDateStr(String dateStr) {
        this.dateStr = dateStr;
    }

    String stockCodeStr;

    public String getStockCodeStr() {
        return stockCodeStr;
    }

    public void setStockCodeStr(String stockCodeStr) {

        this.stockCodeStr = stockCodeStr;
        securityCodeLabel.setText(stockCodeStr);
        securitiesNameLabel.setText(Util.getSecName(stockCodeStr, ResManager.getLanguage()));

    }

    public boolean isInteger(String input) {
        try {
            Integer.parseInt(input);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    List<String> brokerCodeList;
    Vector<String> brokerNameList;
    List<String> unsortedBrokerCodeList;
    boolean dataInitDone = false;
    DefaultComboBoxModel brokerModel;
    DefaultComboBoxModel dateModel;
    Vector<String> tradingDayComboBoxList;

    public void dataInit() {
        // this.clearStockCode();
        // this.clearBrokerCode(); now we needn't to change tab when change language ,so not to clear this
        if (!dataInitDone) {
            Thread t = new Thread(new Runnable() {
                public void run() {
                    Vector<String> tradingDayList = Util.getTradingDay();
                    tradingDayComboBoxList = new Vector<String>();
                    if (tradingDayList != null) {
                        Collections.sort(tradingDayList);
                        for (int i = tradingDayList.size() - 6; i > 0; i--) {
                            tradingDayComboBoxList.add(Util.formateDate(tradingDayList.get(i), 2));
                        }
                    }
                    dateModel = new DefaultComboBoxModel(tradingDayComboBoxList);
                    // dateStr = unFormatDateStr(tradingDayComboBoxList.get(0));

                    unsortedBrokerCodeList = Util.getBrokerCodes();
                    // Vector<String> brokerNameList = new Vector<String>();
                    brokerNameList = new Vector<String>();
                    brokerCodeList = new ArrayList<String>();

                    brokerNameList.add(selectStr);
                    String allBrokerFirm[] = new String[unsortedBrokerCodeList.size()];
                    Map<String, String> name2bCode = new HashMap<String, String>();
                    for (int i = 0; i < unsortedBrokerCodeList.size(); i++) {
                        // //System.out.println("code:" +
                        // unsortedBrokerCodeList.get(i));
                        String tempCode = unsortedBrokerCodeList.get(i);
                        String name = Util.getBrokerName(tempCode);
                        // ////System.out.println("name:" + name);
                        allBrokerFirm[i] = name;
                        name2bCode.put(name, tempCode);
                    }
                    chSort.setLang(ResManager.getLanguage());
                    allBrokerFirm = chSort.doSort(allBrokerFirm);

                    for (int i = 0; i < allBrokerFirm.length; i++) {
                        brokerCodeList.add(name2bCode.get(allBrokerFirm[i]));
                        brokerNameList.add(allBrokerFirm[i]);
                    }
                    brokerModel = new DefaultComboBoxModel(brokerNameList);
                    dataInitDone = true;
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            dateComboBox.setModel(dateModel);
                            if (dateComboBox.getItemCount() > 0) {
                                dateComboBox.setSelectedIndex(dateBoxIndex);
                            }
                            brokerComboBox.setModel(brokerModel);

                            if (brokerCode != null && !brokerCode.equals("")) {
                                for (int i = 0; i < brokerCodeList.size(); i++) {

                                    if (brokerCode.equals(brokerCodeList.get(i))) {
                                        isUserAction = false;
                                        brokerComboBox.setSelectedIndex(i + 1);
                                        isUserAction = true;
                                        setBrokerSearchDone(true);
                                        setBrokerSearchVisible(false);
                                        // screen.getBrokerMonitorDataPanel().changeBroker(text);
                                        break;
                                    }
                                }
                            }
                            TopPanel.this.restoreSessionForBroker();
                        }
                    });
                }
            });
            t.start();
        }
    }

    String selectStr;

    public void setColor() {
        blackColor = new Color(0, 0, 0);
        greyColor = new Color(204, 204, 204);
        selectAllColor = ResManager.getColor("CodeSearch.ComboxBGColor");

        Color titleBarBGColor = ResManager.getColor("TitleBarBGColor");
        Color selectedTabsBGColor = ResManager.getColor("SectorScreen.SelectedTabsBGColor");
        Color unselectedTabsBGColor = ResManager.getColor("SectorScreen.UnselectedTabsBGColor");
        Color selectedTabFgColor = ResManager.getColor("SectorScreen.SelectedTabFgColor");
        Color unelectedTabFgColor = ResManager.getColor("SectorScreen.UnselectedTabFgColor");

        Color bgColor = ResManager.getColor("Title_Bar_BG");
        Color whiteColor = ResManager.getColor("Title_Text");
        Color buttonColor = ResManager.getColor("ButtonColor");
        Color blackColor = ResManager.getColor("Text");

        this.setBackground(bgColor);

        tagPanel.setBackground(titleBarBGColor);
        tagPanel.setUnSelectedTabBgColor(unselectedTabsBGColor);
        tagPanel.setUnSelectedTagTitleColor(unelectedTabFgColor);

        tagPanel.setSelectedTabBgColor(selectedTabsBGColor);
        tagPanel.setSelectedTagTitleColor(selectedTabFgColor);

        brokerTraceTextLabel.setForeground(whiteColor);
        dateTextLabel.setForeground(whiteColor);

        securityCodeLabel.setForeground(whiteColor);
        securitiesNameLabel.setForeground(whiteColor);

        if (cdSearchJPanel != null)
            cdSearchJPanel.setColor();

        if (brokerSearchJPanel != null) {
            brokerSearchJPanel.brokerSearchListTablePanel.setColor();
            brokerSearchJPanel.setColor();
        }
    }

    public void setFont() {
        pinYinSrhFont = ResManager.getFont("BrokerTransScreen.PinYinSrhFont");
        Font wordFont = ResManager.getFont("BrokerTransScreen.titleBar");
        Font labelFont = ResManager.getFont("BrokerTransScreen.labelTextFont");
        Font tableNameFont = ResManager.getFont("TableNameFont");

        tagPanel.setTitleFont(ResManager.getFont("TabTitleFont"));
        brokerTraceTextLabel.setBaseFont(wordFont);
        dateTextLabel.setBaseFont(labelFont);
        dateComboBox.setBaseFont(labelFont);
        securitiesTextField.setBaseFont(pinYinSrhFont);
        brokerComboBox.setBaseFont(pinYinSrhFont);
        securityCodeLabel.setBaseFont(wordFont);
        securitiesNameLabel.setBaseFont(wordFont);

        if (brokerSearchJPanel != null) {
            brokerSearchJPanel.setFont();
        }
    }

    public void setText() {
        List<String> titleList = tagPanel.getTitles();
        titleList.clear();

        stockPreString = ResManager.getText("BrokerTransScreen.StockPreString");
        brokerPreString = ResManager.getText("BrokerTransScreen.BrokerPreString");

        if (ResManager.getLanguage() == ResManager.TC || ResManager.getLanguage() == ResManager.SC) {
            titleList.add("  " + ResManager.getText("BrokerTransScreen.BrokerAna") + "  ");
            titleList.add("  " + ResManager.getText("BrokerTransScreen.BrokerStockAna") + " ");
            titleList.add("  " + ResManager.getText("BrokerTransScreen.BrokerFirmAna") + " ");
        } else if (ResManager.getLanguage() == ResManager.ENG) {
            titleList.add(ResManager.getText("BrokerTransScreen.BrokerAna"));
            titleList.add(ResManager.getText("BrokerTransScreen.BrokerStockAna"));
            titleList.add(ResManager.getText("BrokerTransScreen.BrokerFirmAna"));
        }

        tagPanel.repaint();

        if ((securityCodeLabel.getText()).equals("")) {
            brokerTraceTextLabel.setText(ResManager.getText("BrokerTransScreen.BrokerAna"));
        } else {
            brokerTraceTextLabel.setText(ResManager.getText("BrokerTransScreen.BrokerStockAna"));
        }
        dateTextLabel.setText(ResManager.getText("BrokerTransScreen.TransDate"));
        selectStr = ResManager.getText("BrokerTransScreen.BrokerPreString");

        if (isInteger(stockCodeStr) && !((Util.getSecName(stockCodeStr, ResManager.getLanguage())).equals(""))) {
            securitiesNameLabel.setText(Util.getSecName(stockCodeStr, ResManager.getLanguage()));
        }

        brokerComboTextField.setText(brokerPreString);
        brokerComboTextField.selectAll();

        if (brokerSearchJPanel != null) {
            brokerSearchJPanel.setText();
        }

    }

    public static void main(String[] args) {
        Util.testPanel(new TopPanel(null), 767, 34);
    }

    public void setFocus(int type) {
        if (type == 0) {
            boolean isFocus = dateComboBox.requestFocusInWindow();
            if (!isFocus) {
                dateComboBox.requestFocus();
            }
        } else if (type == 1) {
            boolean isFocus = securitiesTextField.requestFocusInWindow();
            if (!isFocus) {
                securitiesTextField.requestFocus();
            }
            if (!isBrokerSearchDone() || "".equals(brokerComboTextField.getText().trim()))
                brokerComboTextField.setText(brokerPreString);
            brokerComboTextField.selectAll();
        } else if (type == 2) {
            boolean isFocus = brokerComboBox.requestFocusInWindow();
            if (!isFocus) {
                brokerComboBox.requestFocus();
            }
            brokerComboTextField.selectAll();
        }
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

    public void setBrokerSearchVisible(boolean setVisible) {
        brokerSearchJPanel.setVisible(setVisible);
    }

    public static boolean isNum(String value) {
        boolean result = false;
        if (value != null) {
            result = value.matches("[0-9]+");
        }
        return result;
    }

    public IQLabel getBrokerTraceTextLabel() {
        return brokerTraceTextLabel;
    }

    public IQLabel getDateTextLabel() {
        return dateTextLabel;
    }

    public IQTextField getSecuritiesTextField() {
        return securitiesTextField;
    }

    public boolean isUserAction() {
        return isUserAction;
    }

    public void setUserAction(boolean isUserAction) {
        this.isUserAction = isUserAction;
    }

    public boolean isBrokerSearchDone() {
        return this.brokerSearchDone;
    }

    public void setDecimalPressed(boolean decimalPressed) {
        this.decimalPressed = decimalPressed;
    }

    public boolean getDecimalPressed() {
        return this.decimalPressed;
    }

    public void setBrokerSearchDone(boolean brokerSearchDone) {
        this.brokerSearchDone = brokerSearchDone;
    }

    public IQTrapezoidTagPanel getTagPanel() {
        return tagPanel;
    }

    public IQComboBox getDateComboBox() {
        return dateComboBox;
    }

    public void changeSecCode(String code) {
        stockCodeStr = code.trim();
        if (isInteger(stockCodeStr) && !((Util.getSecName(stockCodeStr, ResManager.getLanguage())).equals(""))) {
            securityCodeLabel.setText(stockCodeStr);
            securitiesNameLabel.setText(Util.getSecName(stockCodeStr, ResManager.getLanguage()));
            screen.changePanel(BrokerTransAnalysisScreen.ANABYSTOCK);
        }
        securitiesTextField.setText("");
    }

    public void setSelectedItem() {
        boolean isBrokerFound = false;
        // boolean isMatch = false;
        for (int i = 0; i < brokerNameList.size(); i++) {

            if (brokerName != null && brokerNameList.get(i).equals(brokerName)) {
                // System.out.println("brokerNameList.get("+i+") = "+brokerNameList.get(i)+" and brokerName="+brokerName);
                brokerComboTextField.setText(brokerName);
                brokerComboTextField.selectAll();
                isBrokerFound = true;
                break;
            }
        }

        if (isBrokerFound) {
            setBrokerSearchDone(true);
        } else {
            brokerComboTextField.setText(brokerPreString);
            brokerComboTextField.selectAll();
        }

    }

    class DownAction extends AbstractAction {
        public void actionPerformed(ActionEvent e) {
            JComboBox comboBox = (JComboBox) e.getSource();
            ComboBoxEditor editor = comboBox.getEditor();
            JTextField text = (JTextField) editor.getEditorComponent();
            if ("".equals(text.getText().trim()) || brokerNameList.contains(text.getText().trim())) {
                // System.out.println("In DownAction, combox field text="+text.getText().trim());
                if (comboBox.isEnabled() && comboBox.isShowing()) {
                    int index = comboBox.getSelectedIndex();
                    if (index < comboBox.getModel().getSize() - 1) {
                        comboBox.setSelectedIndex(index + 1);
                        setBrokerSearchDone(true);
                    }
                }
                // comboBox.setPopupVisible(true); //new
                comboBox.showPopup();

            }
        }
    }

    class ComboxSpaceAction extends AbstractAction {
        public void actionPerformed(ActionEvent e) {
            JComboBox comboBox = (JComboBox) e.getSource();
            ComboBoxEditor editor = comboBox.getEditor();
            JTextField text = (JTextField) editor.getEditorComponent();
            if (!"".equals(text.getText().trim())) {
                brokerSearchJPanel.brokerSearchListTablePanel.setPageDown();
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

    class NoListAction extends AbstractAction {
        public void actionPerformed(ActionEvent e) {
            // do nothing
        }
    }
}
