package com.etnet.ui.broker.brokermonitor;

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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.AbstractAction;
import javax.swing.ButtonGroup;
import javax.swing.ComboBoxEditor;
import javax.swing.DefaultComboBoxModel;
import javax.swing.InputMap;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.RootPaneContainer;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.PlainDocument;

import com.etnet.client.IQClient;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.BrokerSearchJPanel;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQRadioButton;
import com.etnet.ui.translog.Util;
import com.etnet.utilities.CharSort;

public class TopPanel extends JPanel {
    BrokerMonitorScreen screen;
    boolean groupFlag;

    public TopPanel(BrokerMonitorScreen screen) {
        this.screen = screen;
        createGUI();
        setColor();
        setFont();
        setText();

        // screen.setBrokerSearchJPanel(brokerSearchJPanel);
    }

    IQLabel brokerMonTextLabel = new IQLabel();
    // IQTextField brokerCodeTextField = new IQTextField();
    IQComboBox brokerComboBox = new IQComboBox();
    ComboBoxEditor brokerComboBoxEditor;
    JTextField brokerComboTextField = null;
    boolean brokerSearchDone = false;
    IQComboBox indexIndustryComboBox = new IQComboBox();
    IQButton secNameCodeButton = new IQButton();

    private static JLayeredPane layeredPane;
    private static RootPaneContainer topContainer;
    public BrokerSearchJPanel brokerSearchJPanel;

    // private ImagePanel panel;
    JPanel whiteBorderPanel = new JPanel();

    CharSort chSort = new CharSort(ResManager.getLanguage());

    String titleAllIndexIndustry;
    String titleHSI;
    String titleCEI;
    String titleCCI;
    String inputStr;

    IQLabel displayTextLabel = new IQLabel();
    IQRadioButton secNameButton = new IQRadioButton();
    IQLabel secNameTextLabel = new IQLabel();
    IQRadioButton secCodeButton = new IQRadioButton();
    IQLabel secCodeTextLabel = new IQLabel();
    ButtonGroup buttonGroup = new ButtonGroup();

    Color blackColor = null;
    Color greyColor = null;
    Color selectAllColor = null;
    // Font brokerCodeNameFont = null;
    Font pinYinSrhFont = null;

    public void createGUI() {
        // ImageIcon titleIcon = new
        // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/titleBar.gif"));
        // panel = new ImagePanel(titleIcon);
        // panel.setBaseSize(889, 40);
        // double width = 890d;
        // double height = 39d;
        /*
         * double[][] size = { { 4 / width, 61 / width, 8 / width, 271 / width, 4 / width, 241 / width, 8 / width, 120 /
         * width, 183 / width }, { 6 / height, 27 / height, 6 / height } };
         */
        // double[][] size = { { 4 / width, 61 / width, 8 / width, 253 / width, 8 / width, 271 / width, 4 / width, 241 /
        // width, 40 / width }, { 6 / height, 27 / height, 6 / height } };
        // panel.setLayout(new TableLayout(size));
        // this.setLayout(new TableLayout(size));
        {
            double newWidth = 250;
            double[][] size1 = {
            // { 94 / newWidth, 24 / newWidth, 35 / newWidth, 14 / newWidth, 24 / newWidth, 35 / newWidth,
                    // 24 / newWidth }, { TableLayout.FILL } };
                    { 94 / newWidth, 24 / newWidth, 39 / newWidth, 12 / newWidth, 22 / newWidth, 35 / newWidth,
                            24 / newWidth }, { TableLayout.FILL } };
            whiteBorderPanel.setLayout(new TableLayout(size1));

            secNameButton.setOpaque(false);
            secCodeButton.setOpaque(false);

            buttonGroup.add(secNameButton);
            buttonGroup.add(secCodeButton);
            secNameButton.setSelected(true);

            whiteBorderPanel.add(displayTextLabel, "0,0");
            whiteBorderPanel.add(secNameButton, "1,0");
            whiteBorderPanel.add(secNameTextLabel, "2,0");
            whiteBorderPanel.add(secCodeButton, "4,0");
            whiteBorderPanel.add(secCodeTextLabel, "5,0");
        }

        // setColor();
        // setFont();
        // setText();

        // panel.add(brokerCodeTextField, "1,1");
        // this.add(secNameCodeButton, "3,1");
        // panel.add(whiteBorderPanel, "3,1");
        // panel.add(brokerNameComboBox, "5,1");
        // panel.add(indexIndustryComboBox, "7,1");

        brokerSearchJPanel = new BrokerSearchJPanel(screen);

        double width = 890d;
        double height = 39d;
        double[][] size = {
        // { 4 / width, 108 / width, 8 / width, 236 / width, 8 / width, 241 / width, 4 / width, 241 / width,
                // 40 / width }, { 6 / height, 27 / height, 6 / height } };
                { 4 / width, 112 / width, 8 / width, 246 / width, 4 / width, 241 / width, 4 / width, 241 / width,
                        40 / width }, { 6 / height, 27 / height, 6 / height } };

        this.setLayout(new TableLayout(size));
        // this.add(brokerCodeTextField, "1,1");
        this.add(brokerMonTextLabel, "1,1");
        this.add(whiteBorderPanel, "3,1");
        this.add(brokerComboBox, "5,1");
        this.add(indexIndustryComboBox, "7,1");

        // brokerCodeTextField.setHorizontalAlignment(SwingConstants.LEFT);
        brokerMonTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        secNameCodeButton.setHorizontalAlignment(SwingConstants.CENTER);

        displayTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        secNameTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
        secCodeTextLabel.setHorizontalAlignment(SwingConstants.LEFT);

        FilterActionListener actionListener = new FilterActionListener();
        secCodeButton.addMouseListener(actionListener);
        secNameButton.addMouseListener(actionListener);

        secNameCodeButton.setText(buttonTextSecName);

        secNameCodeButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (mode == BidAskQueuePanel.SHOWSTOCKCODE) {
                    mode = BidAskQueuePanel.SHOWSTOCKNAME;
                    secNameCodeButton.setText(buttonTextSecName);
                    screen.getBrokerMonitorDataPanel().changeShowMode(BidAskQueuePanel.SHOWSTOCKNAME);
                } else {
                    mode = BidAskQueuePanel.SHOWSTOCKCODE;
                    secNameCodeButton.setText(buttonTextSecCode);
                    screen.getBrokerMonitorDataPanel().changeShowMode(BidAskQueuePanel.SHOWSTOCKCODE);
                }
            }
        });

        // brokerCodeTextField.addActionListener(new ActionListener() {
        // public void actionPerformed(ActionEvent e) {
        // try {
        // String text = brokerCodeTextField.getText();
        // text = com.etnet.ui.util.Formatter.formatBrokerCode(text);
        // String brokerFirmCode = Util.getFirmCode(text);
        // if (brokerFirmCode != null)
        // for (int i = 0; i < brokerCodeList.size(); i++) {
        // if (brokerFirmCode.equals(brokerCodeList.get(i))) {
        // isUserAction = false;
        // brokerComboBox.setSelectedIndex(i + 1);
        // isUserAction = true;
        // brokerCode = brokerCodeList.get(i);
        // screen.getBrokerMonitorDataPanel().changeBroker(text, brokerCode);
        // break;
        // }
        // }
        // } catch (Exception ex) {
        // ex.printStackTrace();
        // }
        // brokerCodeTextField.setText("");
        // }
        // });
        // brokerCodeTextField.setDocument(new PlainDocument() {
        // @Override
        // public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
        // if (str.equals("/") || str.equals("*") || str.equals("+") || str.equals("-")) {
        // return;
        // }
        // super.insertString(offs, str, a);
        // }
        // });
        //
        // brokerCodeTextField.addKeyListener(new KeyAdapter() {
        // public void keyReleased(KeyEvent e) {
        // inputStr = brokerCodeTextField.getText().trim();
        // inputStr = StringUtil.getOnlyNumerics(inputStr);
        // brokerCodeTextField.setText(inputStr);
        // }
        // });

        indexIndustryComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    int index = indexIndustryComboBox.getSelectedIndex();
                    if (index != 0) {
                        industryCode = industryIndexCodeList.get(index - 1);
                        sessionIndustryCode = industryCode;
                    } else {
                        industryCode = "";
                    }
                    industryListSelect = industryCode;
                    if (indexComboBoxIniting != true && !"".equals(brokerCode)) {
                        screen.getBrokerMonitorDataPanel().requestBrokerMonitor();
                    } else {
                        indexComboBoxIniting = false;
                    }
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

        brokerComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    int index = brokerComboBox.getSelectedIndex();

                    // System.out.println("in brokerComboBox itemChanged, brokerComboBoxIniting="+brokerComboBoxIniting);
                    // System.out.println("in brokerComboBox itemChanged, isUserAction="+isUserAction);
                    // System.out.println("in brokerComboBox itemChanged, index selected ="+index);
                    // System.out.println("in brokerComboBox itemChanged, brokerComboBox text field value ="+((JTextField)
                    // brokerComboBox.getEditor().getEditorComponent()).getText());
                    // setBrokerSearchDone(false);
                    if (brokerComboBoxIniting != true) {
                        // if (index != 0) {
                        if (index > 0) {
                            brokerCode = brokerCodeList.get(index - 1); // as there are pre-text at index '0'
                            brokerName = brokerNameList.get(index);
                            sessionBrokerCode = brokerName;
                            // System.out.println("in brokerComboBox itemChanged, brokerName="+brokerName);
                            // System.out.println("in brokerComboBox itemChanged, isUserAction="+isUserAction);
                            if (isUserAction) {
                                screen.getBrokerMonitorDataPanel().changeBrokerFirm(brokerCode);
                                setBrokerSearchDone(true);
                                brokerComboTextField.selectAll();
                                setBrokerSearchVisible(false);
                            }
                        } else if (index == 0) {
                            brokerCode = "";
                            brokerName = "";
                            screen.getBrokerMonitorDataPanel().changeBrokerFirm(null);
                            brokerComboTextField.selectAll();
                        } else { // index = -1 case: input 5, or "/" will give -1
                            String handleSwapStr = ((JTextField) brokerComboBox.getEditor().getEditorComponent())
                                    .getText();
                            // System.err.println("itemchange, handleSwapStr="+handleSwapStr);
                            if (!handleSwapStr.equals("") && isNum(handleSwapStr)) {
                                brokerCode = "";
                                brokerName = "";
                                brokerComboTextField.setText(ResManager.getText("BrokerTransScreen.BrokerPreString"));
                                brokerComboTextField.selectAll();
                            }
                        }
                        // brokerCodeTextField.setText("");
                    } else {
                        brokerComboBoxIniting = false;
                        // System.out.println("in brokerComboBox itemChanged, index="+index);
                        // brokerCode = "";
                        // brokerName = "";
                        // screen.getBrokerMonitorDataPanel().changeBrokerFirm(null);
                    }
                }
            }
        });

        brokerComboBox.setEditable(true);
        // brokerComboBox.getEditor().setItem(null); //new

        brokerComboBoxEditor = brokerComboBox.getEditor();

        brokerComboTextField = (JTextField) brokerComboBox.getEditor().getEditorComponent();

        InputMap inputMap = brokerComboTextField.getInputMap(WHEN_FOCUSED);
        // inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "null");
        // inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "null");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), null);
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), null);

        // brokerComboTextField.setFont(prestringFont);
        brokerComboTextField.setText(ResManager.getText("BrokerTransScreen.BrokerPreString"));
        brokerComboTextField.selectAll();
        // brokerComboTextField.setForeground(greyColor);
        brokerComboTextField.setForeground(blackColor);

        // brokerComboTextField.addActionListener(new ActionListener() {
        brokerComboBoxEditor.addActionListener(new ActionListener() {
            String searchTxt;

            public void actionPerformed(ActionEvent e) {
                searchTxt = brokerComboTextField.getText().trim();
                // System.err.println("brokerComboBoxEditor's actionPerformed in TopPanel, searchTxt=" + searchTxt);
                // System.err.println("brokerComboBoxEditor's actionPerformed in TopPanel, isUserAction=" +
                // isUserAction);
                if (isNum(searchTxt)) {
                    try {
                        String formatText = com.etnet.ui.util.Formatter.formatBrokerCode(searchTxt);
                        String brokerFirmCode = Util.getFirmCode(formatText);

                        // System.err.println("brokerComboBoxEditor's actionPerformed in TopPanel, " + "searchTxt="
                        // + searchTxt + " brokerFirmCode=" + brokerFirmCode);
                        if (brokerFirmCode != null) {
                            for (int i = 0; i < brokerCodeList.size(); i++) {
                                if (brokerFirmCode.equals(brokerCodeList.get(i))) {
                                    isUserAction = false;
                                    // brokerComboBoxIniting = false;
                                    brokerComboBox.setSelectedIndex(i + 1);

                                    isUserAction = true;
                                    // brokerComboBoxIniting = true;
                                    // brokerCode = formatText;
                                    brokerCode = brokerFirmCode;
                                    brokerName = brokerNameList.get(i + 1); // newly
                                    // storedBrokerFirmCode = brokerFirmCode;
                                    // System.out.println("in TopPanel of broker monitor, enter press, brokerName="+brokerName);
                                    // System.out.println("in TopPanel of broker monitor, enter press, brokerFirmCode="+brokerFirmCode);
                                    // System.out.println("in TopPanel of broker monitor, enter press, brokerCode="+brokerCode);
                                    screen.getBrokerMonitorDataPanel().changeBroker(formatText, brokerFirmCode);
                                    // brokerSearchJPanel.brokerSearchListTablePanel.changeDefaultCode();
                                    // screen.getBrokerMonitorDataPanel().changeBrokerFirm(brokerCode);
                                    brokerComboTextField.setText(brokerName);
                                    brokerComboTextField.selectAll();
                                    setBrokerSearchDone(true);
                                    break;
                                }
                            }
                        } else {
                            // brokerComboBoxIniting = false;
                            isUserAction = false;
                            brokerComboBox.setSelectedIndex(0);
                            // brokerComboBoxIniting = true;
                            isUserAction = true;
                            brokerCode = "";
                            brokerName = "";
                        }

                    } catch (Exception ex) {
                        System.err.println("Exception:" + ex.toString());
                        ex.printStackTrace();
                    }

                    // } else if (!searchTxt.equals("")
                } else if (!searchTxt.equals("") && !isBrokerSearchDone()
                // } else if (!searchTxt.equals("") && !brokerNameList.contains(searchTxt)
                        && !searchTxt.equals(ResManager.getText("BrokerTransScreen.BrokerPreString"))) {
                    brokerSearchJPanel.brokerSearchListTablePanel.changeDefaultCode();
                } else {
                    brokerComboTextField.setForeground(blackColor);
                }
                // brokerComboTextField.setText("");
            }
        });

        brokerComboTextField.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {
                if (brokerComboTextField.getText().trim().equals(
                                                                 ResManager
                                                                         .getText("BrokerTransScreen.BrokerPreString"))) {
                    brokerComboTextField.setText("");
                    brokerComboTextField.setForeground(blackColor);
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (brokerComboTextField.getText().trim().equals(
                                                                 ResManager
                                                                         .getText("BrokerTransScreen.BrokerPreString"))) {
                    brokerComboTextField.setText("");
                    brokerComboTextField.setForeground(blackColor);
                }
            }

        });

        brokerComboTextField.setDocument(new PlainDocument() {
            @Override
            public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
                if (str.equals("/") || str.equals(" ") || str.equals("*") || str.equals(".") || str.equals("+")
                        || str.equals("-")) {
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
            // String txtBrokCodeToName = "-1";
            boolean isBrokerFound = false;

            @Override
            public void keyReleased(KeyEvent e) {
                isBrokerFound = false;
                txtFieldValue = brokerComboTextField.getText();
                // System.out.println("keyReleased, txtFieldValue = "+txtFieldValue+" And KeyEvent.VK_DOWN="+KeyEvent.VK_DOWN+" and e.getKeyCode()="+e.getKeyCode());
                // System.out.println("keyReleased, txtFieldValue = " + txtFieldValue + " And isUserAction="
                // + isUserAction);
                // System.out.println("isBrokerSearchDone() = " +
                // isBrokerSearchDone());
                if (e.getKeyCode() == KeyEvent.VK_MULTIPLY || e.getKeyCode() == KeyEvent.VK_DIVIDE)
                    return;

                if (isNum(txtFieldValue)) {
                    isBrokerCode = true;
                } else {
                    isBrokerCode = false;
                    for (int i = 0; i < brokerNameList.size(); i++) {
                        if (brokerNameList.get(i).equals(txtFieldValue)) {
                            // System.out.println("keyReleased, isBrokerfound and txtFieldValue = "+txtFieldValue);
                            setBrokerSearchVisible(false);
                            brokerName = txtFieldValue;
                            isBrokerFound = true;
                            break;
                        }
                    }
                    if (isBrokerFound) {
                        setBrokerSearchDone(true);
                    } else {
                        setBrokerSearchDone(false);
                    }
                }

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
                    // int x = (int) p.getX() - brokerComboTextField.getWidth() - 310;
                    int x = (int) p.getX() - getWidth() + brokerComboBox.getX();
                    // int x = tagPanel.getWidth() + 107;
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
                    // System.out.println("keyReleased, txtFieldValue = "+txtFieldValue+" And isUserAction="+isUserAction);
                    // System.out.println("txtFieldValue in VK_ENTER = "+txtFieldValue);
                    setBrokerSearchVisible(false);
                    brokerComboTextField.selectAll();
                    // if (isBrokerCode) {
                    // // //System.out.println("isBrokerCode = true");
                    // String formattedText = com.etnet.ui.util.Formatter.formatBrokerCode(txtFieldValue);
                    //
                    // txtBrokCodeToName = Util.getUngroupBrokerName(formattedText); // Util.getBrokerName(brokerCode)
                    //
                    // // System.out.println("txtBrokCodeToName = "+txtBrokCodeToName);
                    //
                    // if ("".equals(txtBrokCodeToName)) {
                    // isBrokerFound = false;
                    // } else {
                    // isBrokerFound = true;
                    //
                    // }
                    // // System.out.println("brokerNameList.size() = "+brokerNameList.size());
                    // for (int i = 0; i < brokerNameList.size(); i++) {
                    // if (brokerNameList.get(i).equals(txtBrokCodeToName)) {
                    // // System.out.println("brokerNameList.get("+i+") = "+brokerNameList.get(i));
                    // brokerComboBox.setSelectedIndex(i);
                    //
                    // if (i > 0) {
                    // brokerCode = brokerCodeList.get(i - 1);
                    // brokerName = brokerNameList.get(i); //newly add
                    // screen.getBrokerMonitorDataPanel().changeBrokerFirm(brokerCode);
                    // setBrokerSearchDone(true);
                    // isBrokerFound = true;
                    // brokerComboTextField.setText(brokerName);
                    // brokerComboTextField.selectAll();
                    // setBrokerSearchVisible(false);
                    // break;
                    // } else {
                    // brokerCode = "";
                    // brokerName = "";
                    // screen.getBrokerMonitorDataPanel().changeBrokerFirm(null);
                    // brokerComboTextField.selectAll();
                    // }
                    //
                    // }
                    // }
                    // }
                    // if (!isBrokerFound) {
                    // // System.out.println("Cannot found broker");
                    // brokerComboTextField.setText(ResManager.getText("BrokerTransScreen.BrokerPreString"));
                    // // brokerComboTextField.setFont(prestringFont);
                    // // brokerComboTextField.setForeground(greyColor);
                    // brokerComboTextField.setForeground(blackColor);
                    // brokerComboTextField.setBackground(selectAllColor);
                    // // brokerComboTextField.setBackground(Color.WHITE);
                    //
                    // brokerComboTextField.repaint();
                    // brokerComboBox.repaint();
                    // brokerComboTextField.selectAll();
                    // }
                    break;

                case KeyEvent.VK_ESCAPE:
                    setSelectedItem();
                    setBrokerSearchVisible(false);
                    // brokerComboTextField.setText(ResManager.getText("BrokerTransScreen.BrokerPreString"));
                    // brokerComboTextField.setText(Util.getBrokerName(brokerCode));
                    break;

                case KeyEvent.VK_SPACE:
                    break;
                case KeyEvent.VK_DOWN:
                    // System.out.println("Key arrow down pressed in TopPanel!");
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
                    break;
                case KeyEvent.VK_DIVIDE:
                    // System.out.println("VK_DIVIDE in brokerComboTextField");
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
                // System.out.println("changedUpdate in TopPanel of broker monitor");
            }

            public void insertUpdate(DocumentEvent e) {
                searchTxt = brokerComboTextField.getText().trim();
                // System.out.println("insertUpdate in TopPanel of broker monitor, searchTxt="+searchTxt);

                // System.out.println("insertUpdate, searchTxt = " + searchTxt + " And isUserAction=" + isUserAction);

                if (!"".equals(searchTxt) && !searchTxt.equals(ResManager.getText("BrokerTransScreen.BrokerPreString"))) {
                    brokerComboTextField.setForeground(blackColor);
                    brokerComboTextField.setBackground(selectAllColor);

                    if (isNum(searchTxt)) {
                        return;
                    }

                    if (brokerNameList.contains(searchTxt)) {
                        setBrokerSearchDone(true);
                        return;
                    }

                    brokerSearchJPanel.brokerSearchListTablePanel.setHighlightString(searchTxt.toUpperCase());
                    brokerSearchJPanel.brokerSearchListTablePanel.query(searchTxt.toUpperCase(), 0, true);
                    // brokerSearchJPanel.setVisible(true);
                    // if (isBrokerSearchDone()) {
                    // brokerName = searchTxt;
                    // }
                }
            }

            // public void removeUpdate(DocumentEvent e) {
            // searchTxt = brokerComboTextField.getText();
            // System.out.println("removeUpdate in TopPanel, searchTxt="+searchTxt);
            // }
            public void removeUpdate(DocumentEvent e) {
                searchTxt = brokerComboTextField.getText();
                // System.out.println("removeUpdate in TopPanel of broker monitor, searchTxt="+searchTxt);
                if (!"".equals(searchTxt) && !searchTxt.equals(ResManager.getText("BrokerTransScreen.BrokerPreString"))) {
                    // brokerComboTextField.setFont(brokerCodeNameFont);
                    brokerComboTextField.setForeground(blackColor);
                    brokerComboTextField.setBackground(selectAllColor);
                    if (isNum(searchTxt))
                        return;
                    brokerSearchJPanel.brokerSearchListTablePanel.setHighlightString(searchTxt.toUpperCase());
                    brokerSearchJPanel.brokerSearchListTablePanel.query(searchTxt.toUpperCase(), 0, true);
                    // cdSearchJPanel.setVisible(true);
                } else {
                    brokerSearchJPanel.brokerSearchListTablePanel.setHighlightString("");
                    brokerSearchJPanel.setVisible(false);
                }
            }
        });

        brokerComboTextField.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) {
                // System.out.println("focus Gained in brokerComboTextField of broker monitor!!!");
                brokerSearchJPanel.brokerSearchListTablePanel.setTableInfocus(false);

                brokerComboTextField.setForeground(blackColor);
                brokerComboTextField.setBackground(selectAllColor);
                brokerComboTextField.selectAll();

                // if(!brokerSearchJPanel.brokerSearchListTablePanel.getTableInfocus()
                // && !isBrokerSearchDone()) {
                // System.out.println("in TopPanel of broker monitor, when focus gain, isBrokerSearchDone()="+isBrokerSearchDone());
                // System.out.println("in TopPanel of broker monitor, when focus gain, brokerComboTextField="
                // + brokerComboTextField.getText());
                // System.out.println("in TopPanel of broker monitor, when focus gain, brokerCode="+brokerCode);
                // System.out.println("in TopPanel of broker monitor, when focus gain, brokerName=" + brokerName);

                if (!isBrokerSearchDone()
                        || "".equals(brokerComboTextField.getText().trim())
                        || ResManager.getText("BrokerTransScreen.BrokerPreString").equals(
                                                                                          brokerComboTextField
                                                                                                  .getText().trim())) {
                    brokerComboTextField.setText(ResManager.getText("BrokerTransScreen.BrokerPreString"));
                    setBrokerSearchVisible(false);
                    brokerComboTextField.selectAll();
                }

                // Special handle keypress "/" case
                if (ResManager.getText("BrokerTransScreen.BrokerPreString").equals(
                                                                                   brokerComboTextField.getText()
                                                                                           .trim())
                        && brokerName != null && !"".equals(brokerName)) {
                    // System.out.println("in TopPanel of broker monitor, when focus gain, brokerComboTextField=\"\", set back brokername="+brokerName);
                    brokerComboTextField.setText(brokerName);
                    setBrokerSearchVisible(false);
                    brokerComboTextField.selectAll();
                }

                // special handling for vk.divide, swap back case
                // if
                // (!(ResManager.getText("BrokerTransScreen.BrokerPreString")).equals(brokerComboTextField.getText().trim()))
                // {
                // System.out.println("in TopPanel of broker monitor, when focus gain, brokerComboTextField=\"\", set back brokername="+brokerName);
                // brokerName = brokerComboTextField.getText().trim();
                // }

            }

            public void focusLost(FocusEvent e) {
                // System.out.println("focus lost in brokerComboTextField of broker monitor!!!");
                // System.out.println("in TopPanel of broker monitor, when focus lost, brokerComboTextField="+brokerComboTextField.getText());
                // System.out.println("in TopPanel of broker monitor, when focus lost, brokerName="+brokerName);
                // if (!isBrokerSearchDone()) {
                // System.out.println("in TopPanel of broker monitor, when focus lost, isBrokerSearchDone()=false");
                // brokerComboTextField.setText(ResManager.getText("BrokerTransScreen.BrokerPreString"));
                // setBrokerSearchVisible(false);
                // brokerComboTextField.selectAll();
                // }

                if (!brokerSearchJPanel.brokerSearchListTablePanel.getTableInfocus() && !isBrokerSearchDone()) {
                    // System.out.println("in TopPanel of broker monitor, when focus lost, isBrokerSearchDone()=false");
                    setBrokerSearchVisible(false);
                    brokerComboTextField.selectAll();
                }

                // Special handle keypress "/" case
                if ("".equals(brokerComboTextField.getText().trim()) && brokerName != null && !"".equals(brokerName)) {
                    // System.out.println("in TopPanel of broker monitor, when focus lost, brokerComboTextField=\"\", set back brokername="+brokerName);
                    brokerComboTextField.setText(brokerName);
                    setBrokerSearchVisible(false);
                    brokerComboTextField.selectAll();
                } else if ("".equals(brokerComboTextField.getText().trim())) {
                    brokerComboTextField.setText(ResManager.getText("BrokerTransScreen.BrokerPreString"));
                    setBrokerSearchVisible(false);
                    brokerComboTextField.selectAll();
                }
                // brokerComboTextField.select(-1, -1);
            }
        });

    }

    public JTextField getBrokerTextField() {
        return brokerComboTextField;
    }

    public IQComboBox getBrokerComboBox() {
        return brokerComboBox;
    }

    boolean isUserAction = true;

    public void setUserAction(boolean isUserAction) {
        this.isUserAction = isUserAction;
    }

    int mode = BidAskQueuePanel.SHOWSTOCKNAME;

    String buttonTextSecName;
    String buttonTextSecCode;
    String brokerCode = "";
    String brokerName = "";
    private String industryListSelect = "";
    private String titleBrokerFirm;

    public String getBrokerCode() {
        return brokerCode;
    }

    public void setBrokerCode(String inBrokerCode) {
        brokerCode = inBrokerCode;
    }

    public String getBrokerName() {
        return brokerName;
    }

    public void setBrokerName(String brokerName) {
        this.brokerName = brokerName;
    }

    public static void main(String[] args) {
        Util.testPanel(new TopPanel(null), 890, 39);
    }

    public void queryBrokerCode(final String text) {
        Thread t = new Thread(new Runnable() {
            public void run() {
                try {
                    String bCode;
                    Integer.parseInt(text);
                    bCode = com.etnet.ui.util.Formatter.formatBrokerCode(text);
                    String brokerFirmCode = "";
                    String name = "";
                    if (groupFlag) {
                        brokerFirmCode = bCode;
                    } else {
                        brokerFirmCode = Util.getFirmCode(bCode);
                    }
                    while (!dataInitDone) {
                        Thread.sleep(500);
                    }
                    for (int i = 0; i < brokerCodeList.size(); i++) {
                        if (brokerCodeList.get(i).equals(brokerFirmCode)) {
                            isUserAction = false;
                            brokerComboBox.setSelectedIndex(i + 1);
                            isUserAction = true;
                            brokerCode = brokerCodeList.get(i);
                            brokerName = brokerNameList.get(i + 1);
                            setBrokerSearchDone(true);
                            setBrokerSearchVisible(false);
                            brokerComboTextField.selectAll();
                            if (groupFlag) {
                                screen.getBrokerMonitorDataPanel().changeBrokerFirm(bCode);
                            } else {
                                screen.getBrokerMonitorDataPanel().changeBroker(bCode, brokerCode);
                            }
                            break;
                        }
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                // brokerCodeTextField.setText("");
            }
        });
        t.start();
    }

    List<String> brokerCodeList = new ArrayList<String>();
    Vector<String> brokerNameList = new Vector<String>();
    List<String> unsortedBrokerCodeList;
    DefaultComboBoxModel brokerFirmModel;
    DefaultComboBoxModel industryModel;
    List<String> industryIndexCodeList;
    boolean dataInitDone = false;
    boolean brokerComboBoxIniting = false;
    boolean indexComboBoxIniting = false;

    private class FilterActionListener extends MouseAdapter {
        public void mouseClicked(MouseEvent e) {
            if (secNameButton.isSelected()) {
                mode = BidAskQueuePanel.SHOWSTOCKNAME;
                // secNameCodeButton.setText(buttonTextSecName);
                screen.getBrokerMonitorDataPanel().changeShowMode(BidAskQueuePanel.SHOWSTOCKNAME);
            } else {
                mode = BidAskQueuePanel.SHOWSTOCKCODE;
                // secNameCodeButton.setText(buttonTextSecCode);
                screen.getBrokerMonitorDataPanel().changeShowMode(BidAskQueuePanel.SHOWSTOCKCODE);
            }
        }
    }

    private void clearBrokerCode() {
        if (brokerComboBox.getModel().getSize() > 0)
            brokerComboBox.setSelectedIndex(-1);
        brokerCode = "";
        brokerName = "";
    }

    public void dataInit() {
        this.clearBrokerCode();
        if (!dataInitDone) {
            // Thread t = new Thread(new Runnable() {
            // public void run() {
            brokerCode = sessionBrokerCode;
            unsortedBrokerCodeList = Util.getBrokerCodes();
            brokerNameList.clear();
            brokerCodeList.clear();
            // brokerNameList = new Vector<String>();
            // brokerCodeList = new ArrayList<String>();

            brokerNameList.add(titleBrokerFirm);
            String allBrokerFirm[] = new String[unsortedBrokerCodeList.size()];
            Map<String, String> name2bCode = new HashMap<String, String>();
            for (int i = 0; i < unsortedBrokerCodeList.size(); i++) {
                String tempCode = unsortedBrokerCodeList.get(i);
                String name = Util.getBrokerName(tempCode);
                allBrokerFirm[i] = name;
                name2bCode.put(name, tempCode);
                // brokerNameList.add("can't get name");
            }
            chSort.setLang(ResManager.getLanguage());
            allBrokerFirm = chSort.doSort(allBrokerFirm);

            for (int i = 0; i < allBrokerFirm.length; i++) {
                brokerCodeList.add(name2bCode.get(allBrokerFirm[i]));
                brokerNameList.add(allBrokerFirm[i]);
            }
            brokerFirmModel = new DefaultComboBoxModel(brokerNameList);

            Vector<String> industryIndexNameList = new Vector<String>();
            industryIndexCodeList = new Vector<String>();
            industryIndexNameList.add(titleAllIndexIndustry);
            industryIndexNameList.add(titleHSI);
            industryIndexNameList.add(titleCEI);
            industryIndexNameList.add(titleCCI);

            industryIndexCodeList.add("HSIS.HSI");
            industryIndexCodeList.add("HSIS.CEI");
            industryIndexCodeList.add("HSIS.CCI");

            List<String> industryCodeList = Util.getIndustryCodeList();
            String allIndustryIndex[] = new String[industryCodeList.size()];
            Map<String, String> name2Code = new HashMap<String, String>();
            if (industryCode != null)
                for (int i = 0; i < industryCodeList.size(); i++) {
                    String code = industryCodeList.get(i);
                    String name = Util.getIndustryName(code);
                    allIndustryIndex[i] = name;
                    name2Code.put(name, code);
                    // industryIndexCodeList.add(code);
                    // industryIndexNameList.add(name);
                }

            chSort.setLang(ResManager.getLanguage());
            allIndustryIndex = chSort.doSort(allIndustryIndex);
            for (int i = 0; i < allIndustryIndex.length; i++) {
                industryIndexCodeList.add(name2Code.get(allIndustryIndex[i]));
                industryIndexNameList.add(allIndustryIndex[i]);
            }

            industryModel = new DefaultComboBoxModel(industryIndexNameList);
            // SwingUtilities.invokeLater(new Runnable() {
            // public void run() {
            indexComboBoxIniting = true;
            brokerComboBoxIniting = true;
            indexIndustryComboBox.setModel(industryModel);
            brokerComboBox.setModel(brokerFirmModel);

            if (brokerCode != null && !brokerCode.equals("")) {
                for (int i = 0; i < brokerCodeList.size(); i++) {

                    if (brokerCode.equals(brokerCodeList.get(i))) {
                        brokerComboBox.setSelectedItem(Util.getBrokerName(brokerCode));
                        // screen.getBrokerMonitorDataPanel().changeBroker(text);
                        break;
                    }
                }
            } else {
                brokerComboBoxIniting = false;
            }
            if (!industryListSelect.equals("")) {
                for (int i = 0; i < industryIndexCodeList.size(); i++) {
                    String tempIndustry = industryIndexCodeList.get(i);
                    if (industryListSelect == tempIndustry) {
                        indexIndustryComboBox.setSelectedIndex(i + 1);
                        break;
                    }
                }
            } else {
                indexComboBoxIniting = false;
            }

            if (mode == BidAskQueuePanel.SHOWSTOCKNAME) {
                secNameCodeButton.setText(buttonTextSecName);
            } else {
                secNameCodeButton.setText(buttonTextSecCode);
            }
            // }
            // });

            secNameCodeButton.setText(buttonTextSecName);

            dataInitDone = true;
            // }
            // });
            // t.start();
        }
    }

    String sessionBrokerCode = "";
    String sessionIndustryCode = "";

    public void saveSession() {
        sessionBrokerCode = brokerCode;
        sessionIndustryCode = industryCode;
    }

    public void restoreSession() {
        if (!sessionBrokerCode.trim().equals("")) {
            for (int i = 0; i < brokerCodeList.size(); i++) {
                if (brokerCodeList.get(i).equals(sessionBrokerCode)) {
                    brokerComboBox.setSelectedItem(Util.getBrokerName(sessionBrokerCode));
                    String bCode = screen.getBrokerMonitorDataPanel().getSesionSelectedListItem();
                    if (bCode != null && !bCode.equals("")) {
                        screen.getBrokerMonitorDataPanel().changeBroker(bCode, brokerCode);
                    } else {
                        screen.getBrokerMonitorDataPanel().changeBrokerFirm(brokerCode);
                    }
                    break;
                }
            }
        }
        restoreIndustryIndexCodeSession();
    }

    public void restoreIndustryIndexCodeSession() {
        if (sessionIndustryCode.trim().equals(""))
            return;

        for (int i = 0; i < industryIndexCodeList.size(); i++) {
            if (industryIndexCodeList.get(i).equals(sessionIndustryCode)) {
                indexIndustryComboBox.setSelectedIndex((++i));
                break;
            }
        }
    }

    public void clear() {
        isUserAction = true;
        brokerComboBox.setSelectedIndex(0);
        indexIndustryComboBox.setSelectedIndex(0);
        mode = BidAskQueuePanel.SHOWSTOCKNAME;
        secNameCodeButton.setText(buttonTextSecName);
        // brokerCodeTextField.setText("");
        industryCode = "";
        brokerCode = "";
        brokerName = "";
        screen.getBrokerMonitorDataPanel().changeBrokerFirm(null);
    }

    String industryCode = "";

    public String getIndustryCode() {
        return industryCode;
    }

    private static RootPaneContainer getTopContainer(Component comp) {
        Container parent = comp.getParent();
        while (!(parent instanceof Window || parent instanceof Applet) && (parent != null)) {
            parent = parent.getParent();
        }
        return (RootPaneContainer) parent;
    }

    public void setColor() {
        blackColor = new Color(0, 0, 0);
        greyColor = new Color(204, 204, 204);
        selectAllColor = ResManager.getColor("CodeSearch.ComboxBGColor");

        Color bgColor = ResManager.getColor("Title_Bar_BG");
        Color whiteColor = ResManager.getColor("Title_Text");
        Color buttonColor = ResManager.getColor("ButtonColor");
        // Color blackColor = ResManager.getColor("Text");
        // Color blackColor = ResManager.getColor("Text");
        // Color greyColor = new Color(204, 204, 204);

        // this.setBackground(bgColor);

        whiteBorderPanel.setBackground(bgColor);
        // brokerComboBox.setBackground(bgColor);
        // indexIndustryComboBox.setBackground(bgColor);
        secNameCodeButton.setBackground(buttonColor);
        // brokerComboBox.setForeground(whiteColor);
        // indexIndustryComboBox.setForeground(whiteColor);

        brokerMonTextLabel.setForeground(whiteColor);
        displayTextLabel.setForeground(whiteColor);
        secNameTextLabel.setForeground(whiteColor);
        secCodeTextLabel.setForeground(whiteColor);

        this.setBackground(bgColor);
        this.setBorder(Util.createTitleBarBorder());

        if (brokerSearchJPanel != null) {
            brokerSearchJPanel.brokerSearchListTablePanel.setColor();
            brokerSearchJPanel.setColor();
        }
    }

    public void setFont() {
        // Font wordFont = ResManager.getFont("PortfolioScreen.titleBar");
        Font bigFont = ResManager.getFont("BrokerScreen.titleBar");
        Font smallWordFont = ResManager.getFont("PortfolioScreen.commonText");
        Font comboBoxFont = ResManager.getFont("BrokerMonitorScreen.defaultScreen.comboBoxFont");
        Font titleWordFont = ResManager.getFont("BrokerScreen.titleBarLabelText");
        Font brokerCodeFont = ResManager.getFont("BrokerMonitorScreen.BrokerCdFont");
        pinYinSrhFont = ResManager.getFont("BrokerMonitorScreen.PinYinSrhFont");
        // brokerCodeNameFont = ResManager.getFont("BrokerMonitorScreen.PinYinSrhFont");

        // brokerCodeTextField.setFont(brokerCodeFont);
        // brokerCodeTextField.setBaseFont(brokerCodeFont);
        brokerMonTextLabel.setBaseFont(bigFont);
        // brokerComboBox.setBaseFont(comboBoxFont);
        brokerComboBox.setBaseFont(pinYinSrhFont);
        // brokerComboBox.setFont(comboBoxFont);
        indexIndustryComboBox.setBaseFont(comboBoxFont);
        // indexIndustryComboBox.setFont(comboBoxFont);
        secNameCodeButton.setBaseFont(smallWordFont);

        displayTextLabel.setBaseFont(titleWordFont);
        secNameTextLabel.setBaseFont(titleWordFont);
        secCodeTextLabel.setBaseFont(titleWordFont);

        if (brokerSearchJPanel != null) {
            brokerSearchJPanel.setFont();
        }
    }

    public void setText() {
        // changeOrderStr = ResManager.getText("BrokerMonitorScreen.all");
        // userOrderStr = ResManager.getText("BrokerMonitorScreen.bid");
        // changeOrderLabel.setText(changeOrderStr);
        // delLabel.setText(ResManager.getText("BrokerMonitorScreen.ask"));
        buttonTextSecName = ResManager.getText("BrokerMonitorScreen.secname");
        buttonTextSecCode = ResManager.getText("BrokerMonitorScreen.seccode");
        titleAllIndexIndustry = ResManager.getText("BrokerMonitorScreen.indexindustry");
        titleHSI = ResManager.getText("BrokerMonitorScreen.hsi");
        titleCEI = ResManager.getText("BrokerMonitorScreen.cei");
        titleCCI = ResManager.getText("BrokerMonitorScreen.cci");
        // titleBrokerFirm =
        // ResManager.getText("BrokerMonitorScreen.selectfirm");
        titleBrokerFirm = ResManager.getText("BrokerTransScreen.BrokerPreString");

        brokerMonTextLabel.setText(ResManager.getText("BrokerMonitorScreen.BrokerMon"));
        displayTextLabel.setText(ResManager.getText("BrokerMonitorScreen.display"));
        secNameTextLabel.setText(ResManager.getText("BrokerMonitorScreen.secname"));
        secCodeTextLabel.setText(ResManager.getText("BrokerMonitorScreen.seccode"));

        brokerComboTextField.setText(ResManager.getText("BrokerTransScreen.BrokerPreString"));
        brokerComboTextField.selectAll();
        if (brokerSearchJPanel != null) {
            brokerSearchJPanel.setText();
        }
    }

    public void setFocus(int type) {
        if (type == 1) {
            // brokerCodeTextField.requestFocusInWindow();
        } else if (type == 2) {
            brokerComboBox.requestFocusInWindow();
        } else if (type == 3) {
            indexIndustryComboBox.requestFocusInWindow();
        }
    }

    public boolean isBrokerSearchDone() {
        return this.brokerSearchDone;
    }

    public void setBrokerSearchDone(boolean brokerSearchDone) {
        this.brokerSearchDone = brokerSearchDone;
    }

    public void setBrokerSearchVisible(boolean setVisible) {
        brokerSearchJPanel.setVisible(setVisible);
    }

    public static boolean isNum(String value) {
        try {
            Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return false;
        }
        return true;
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
            setBrokerSearchDone(false);
            brokerComboTextField.setText(ResManager.getText("BrokerTransScreen.BrokerPreString"));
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
                comboBox.showPopup();
            }
            // if (!"".equals(text.getText().trim()) ||
            // stockNameList.contains(text.getText().trim())) {
            // brokerSearchJPanel.brokerSearchListTablePanel.setItemDown();
            // brokerSearchJPanel.brokerSearchListTablePanel.model.fireTableDataChanged();
            // }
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

    class NoListAction extends AbstractAction {
        public void actionPerformed(ActionEvent e) {
            // do nothing
        }
    }

    public void setGroupFlag(boolean groupFlag) {
        this.groupFlag = groupFlag;
    }
}
