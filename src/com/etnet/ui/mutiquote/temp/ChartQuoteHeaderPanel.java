package com.etnet.ui.mutiquote.temp;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.applet.Applet;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Point;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.util.HashMap;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.RootPaneContainer;
import javax.swing.border.BevelBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.Document;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.componets.SecurityChiEngNameLabel;
import com.etnet.ui.monitorlist.CodeSearchJPanel;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.MutiQuoteScreen;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.KeyIgnorDocument;

public class ChartQuoteHeaderPanel extends IQPanel {
    private IQTextField textField;
    private SecurityChiEngNameLabel secChiEngNameLabel;
    private IQViewPortControlBar controlBar;
    private String secCode;
    private boolean enableLock;
    private int initWidth;

    private static JLayeredPane layeredPane;
    private static RootPaneContainer topContainer;
    public CodeSearchJPanel cdSearchJPanel;

    public ChartQuoteHeaderPanel(Screen screen, IQViewPortControlBar controlBar, boolean enableLock, int initWidth) {
        this.screen = screen;
        this.controlBar = controlBar;
        this.enableLock = enableLock;
        this.initWidth = initWidth;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    public void changeSecCode(String code) {
        secChiEngNameLabel.refresh(ResManager.getFieldID("nameTChi"), "");
        secChiEngNameLabel.refresh(ResManager.getFieldID("nameSChi"), "");
        secChiEngNameLabel.refresh(ResManager.getFieldID("nameEng"), "");
        secCode = code;
        secChiEngNameLabel.refresh(ResManager.getFieldID("code"), secCode);
    }

    public IQTextField getTextField() {
        return textField;
    }

    private void createGUI() {

        /* CodeSearchJPanel */
        cdSearchJPanel = new CodeSearchJPanel(screen, true);
        cdSearchJPanel.getCurrSelectedTab().setColor();
        textField = new IQTextField("");

        KeyStroke ks_space = KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0);
        textField.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_space, "space");
        textField.getActionMap().put("space", new SpaceAction());

        InputMap inputMap = textField.getInputMap(WHEN_FOCUSED);
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "null");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "null");
        textField.setBorder(BorderFactory.createBevelBorder(BevelBorder.LOWERED));
        textField.setDocument(new KeyIgnorDocument(ResManager.getIgnorKeys(IQClient.SINGLE_QUOTE_ID)));
        textField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String text = textField.getText().trim();
                textField.setText("");
                if (Util.validateCode(text)) {
                    String newCode = Util.codeTrim(text);
                    if (StaticDataController.isSZShareCode(text)) {
                        newCode = text;
                    }

                    if (!newCode.equalsIgnoreCase(secCode)) {
                        secCode = newCode;
                        secChiEngNameLabel.refresh(ResManager.getFieldID("code"), secCode);
                        screen.changeSecCode(newCode);
                    }
                } else {
                    cdSearchJPanel.getCurrSelectedTab().changeDefaultCode();
                }
            }
        });

        textField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                topContainer = getTopContainer(screen);

                if (topContainer == null) {
                    return;
                }
                layeredPane = topContainer.getLayeredPane();
                Point p = ResManager.getRBPoint(topContainer, screen);
                if (layeredPane != null) {
                    // if input is stock, no code search
                    if (isNum(textField.getText())) {
                        setCodeSearchVisible(false);
                        return;
                    }
                    cdSearchJPanel.getCurrSelectedTab().highlightRow = 0;
                    cdSearchJPanel.getCurrSelectedTab().setTableInfocus(false);
                    // cdSearchJPanel.codeSearchListTablePanel.setHighlightString(textField.getText().toUpperCase());
                    layeredPane.add(cdSearchJPanel, JLayeredPane.POPUP_LAYER, 0);
                    int x = (int) p.getX() - getWidth() + textField.getX();
                    int y = (int) p.getY() + textField.getHeight() - 25;
                    // int y = ChartQuoteHeaderPanel.this.getHeight() + textField.getHeight() + 15;
                    // cdSearchJPanel.setBounds(x, y, (int)(getWidth()/1.5),
                    // (int)(IQClient.PARENT_FRAME.getHeight()/2.6));
                    if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
                        cdSearchJPanel.setBounds(x, y, (int) (370 * ((TableLayout) getLayout()).ratio),
                                                 (int) (IQClient.HEIGHT / 2.75D * ((TableLayout) getLayout()).ratio));
                    } else {
                        cdSearchJPanel.setBounds(x, y, (int) (370 * ((TableLayout) getLayout()).ratio),
                                                 (int) (IQClient.HEIGHT / 3.0D * ((TableLayout) getLayout()).ratio));
                    }
                }

                textField.requestFocusInWindow();

                switch (e.getKeyCode()) {
                case KeyEvent.VK_ENTER:
                case KeyEvent.VK_ESCAPE:
                    setCodeSearchVisible(false);
                    textField.setText("");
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
                    if (isNum(textField.getText()))
                        return;
                    // cdSearchJPanel.codeSearchListTablePanel.setHighlightString(textField.getText().toUpperCase());
                    // cdSearchJPanel.codeSearchListTablePanel.query(textField.getText().toUpperCase(), null, "");
                    cdSearchJPanel.query(textField.getText().toUpperCase(), screen.getCode());
                    // cdSearchJPanel.setVisible(true);
                }
            }

            public void removeUpdate(DocumentEvent e) {
                if (!"".equals(textField.getText()) && textField.getText() != null) {
                    if (isNum(textField.getText()))
                        return;
                    // cdSearchJPanel.codeSearchListTablePanel.setHighlightString(textField.getText().toUpperCase());
                    // cdSearchJPanel.codeSearchListTablePanel.query(textField.getText().toUpperCase(), null, "");
                    cdSearchJPanel.query(textField.getText().toUpperCase(), screen.getCode());
                    // cdSearchJPanel.setVisible(true);
                }
            }
        });

        secChiEngNameLabel = new SecurityChiEngNameLabel();

        final double BW = initWidth - MutiQuoteScreen.getDividerSize() / 2d;
        final double BH = 40D;

        TableLayout thisLayout = new TableLayout(new double[][] {
                { 5, 60 / BW, 10, 25 / BW, TableLayout.FILL, MutiQuoteScreen.getControllBarWidth() },
                { 5 / BH, TableLayoutConstants.FILL, 8 / BH } });
        this.setLayout(thisLayout);
        this.add(textField, "1, 1");
        if (this.enableLock) {
            thisLayout.setColumn(2, 25);
            this.add(controlBar.getLockButton(), "2, 1, CENTER, CENTER");
        }
        this.add(secChiEngNameLabel, "3,1,4, 1");
        if (controlBar != null) {
            controlBar.setBackground(Color.RED);
            this.add(controlBar, "5, 1");
        }

        this.setBorder(Util.createTitleBarBorder());
    }

    public void setFocus() {
        textField.requestFocusInWindow();
    }

    @Override
    public void clearData() {
        secChiEngNameLabel.clearData();
    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.clear();
        fieldToComponentMap.put(ResManager.getFieldID("nameEng"), secChiEngNameLabel);
        fieldToComponentMap.put(ResManager.getFieldID("nameSChi"), secChiEngNameLabel);
        fieldToComponentMap.put(ResManager.getFieldID("nameTChi"), secChiEngNameLabel);
        fieldToComponentMap.put(ResManager.getFieldID("prefixGBName"), secChiEngNameLabel);
        fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color titleTextColor = ResManager.getColor("TitleTextColor");
        Color titleBarBGColor = ResManager.getColor("TitleBarBGColor");

        secChiEngNameLabel.setForeground(titleTextColor);
        this.setBackground(titleBarBGColor);
        if (cdSearchJPanel != null)
            cdSearchJPanel.setColor();
    }

    public void setFont() {
        Font pinYinSrhFont = ResManager.getFont("PinYinSrhFont");
        Font secCodeFont = ResManager.getFont("SecCdFont");
        Font chiNameFont = ResManager.getFont("SecChineseNameFont4MQnCQ");
        Font enNamefont = ResManager.getFont("SecEnglishNameFont");
        Font englishNameBigFont = ResManager.getFont("SecEnglishNameBigFont");

        textField.setBaseFont(pinYinSrhFont);
        secChiEngNameLabel.setCodeHeaderTypeFont(ResManager.getFont("SecChineseTypeFont4MQnHCQ"));
        secChiEngNameLabel.setSecCodeBaseFont(secCodeFont);
        secChiEngNameLabel.setChiNameBaseFont(chiNameFont);
        secChiEngNameLabel.setEngNameBaseFont(enNamefont);
        secChiEngNameLabel.setEngNameBigBaseFont(englishNameBigFont);
    }

    public void setText() {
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

    class SpaceAction extends AbstractAction {
        public void actionPerformed(ActionEvent e) {
            JTextField text = (JTextField) e.getSource();
            if (!"".equals(text.getText().trim())) {
                cdSearchJPanel.getCurrSelectedTab().setPageDown();
            }
        }
    }
}
