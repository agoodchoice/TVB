package com.etnet.ui.miq.medmultiquote;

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
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.RootPaneContainer;
import javax.swing.border.BevelBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.Document;

import com.etnet.client.IQClient;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.inputable.action.NoneAction;
import com.etnet.ui.miq.MedSecurityChiEngNameLabel;
import com.etnet.ui.miq.medsinglequote.MedHeaderPanel;
import com.etnet.ui.monitorlist.CodeSearchJPanel;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.KeyIgnorDocument;

//public class MedQuarterQuoteHeaderPanel extends IQPanel {
public class MedQuarterQuoteHeaderPanel extends MedHeaderPanel {
    private MedSecurityChiEngNameLabel secChiEngNameLabel;
    private String secCode;

    private static JLayeredPane layeredPane;
    private static RootPaneContainer topContainer;

    public MedQuarterQuoteHeaderPanel(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
        this.initEventReminderMouseAction();
    }

    public void changeSecCode(String code) {
        super.changeSecCode(code);
        secCode = code;
        secChiEngNameLabel.refresh(ResManager.getFieldID("code"), secCode);
    }

    public void createGUI() {
        if (screen instanceof MedQuarterQuoteScreen) {
            setMedQuotePostion(((MedQuarterQuoteScreen) screen).getViewPortPosition());
        }
        super.createGUI();
        /* CodeSearchJPanel */
        cdSearchJPanel = new CodeSearchJPanel(CodeSearchJPanel.SCREEN_TYPE_MED_QUARTER, screen, true);
        cdSearchJPanel.getCurrSelectedTab().setColor();

        textField.setBorder(BorderFactory.createBevelBorder(BevelBorder.LOWERED));
        textField.setDocument(new KeyIgnorDocument(ResManager.getIgnorKeys(IQClient.MUTI_QUOTE_ID)));
        KeyStroke ks_space = KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0);
        textField.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_space, "space");
        textField.getActionMap().put("space", new SpaceAction());

        textField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String text = textField.getText().trim();
                textField.setText("");
                if (Util.validateCode(text)) {
                    String newCode = Util.codeTrim(text);
                    if (!newCode.equalsIgnoreCase(secCode)) {
                        secCode = newCode;
                        secChiEngNameLabel.refresh(ResManager.getFieldID("code"), secCode);
                        screen.changeSecCode(newCode);
                    }
                } else {
                    if (!"".equals(text))
                        cdSearchJPanel.getCurrSelectedTab().changeDefaultCode();
                }
            }
        });

        textField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                case KeyEvent.VK_DOWN:
                    KeyStroke ks = KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0);
                    textCombobox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks, "down");
                    if (cdSearchJPanel.isVisible()) {
                        textCombobox.getActionMap().put("down", new NoneAction());
                    } else {
                        textCombobox.getActionMap().put("down", downAction);
                    }
                    break;
                case KeyEvent.VK_PAGE_DOWN:
                    KeyStroke pdown = KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_DOWN, 0);
                    textCombobox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(pdown, "pagedown");
                    if (cdSearchJPanel.isVisible()) {
                        textCombobox.getActionMap().put("pagedown", new NoneAction());
                    } else {
                        textCombobox.getActionMap().put("pagedown", pageDownAction);
                    }
                    break;
                case KeyEvent.VK_PAGE_UP:
                    KeyStroke pup = KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_UP, 0);
                    textCombobox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(pup, "pageup");
                    if (cdSearchJPanel.isVisible()) {
                        textCombobox.getActionMap().put("pageup", new NoneAction());
                    } else {
                        textCombobox.getActionMap().put("pageup", pageUpAction);
                    }
                    break;
                }
            }

            public void keyReleased(KeyEvent e) {
                topContainer = getTopContainer(screen);
                if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    if (textField.getText().trim().equals("") && textCombobox.isPopupVisible()) {
                        textCombobox.setSelectedIndex(0);
                    }
                }
                if (topContainer == null) {
                    return;
                }
                layeredPane = topContainer.getLayeredPane();
                Point p = ResManager.getRBPoint(topContainer, screen);

                if (layeredPane != null) {
                    // if input is stock, no code search
                    if (isNum(textField.getText()))
                        return;
                    int x = (int) p.getX() - getWidth() + textField.getX();
                    int y = (int) p.getY() + textField.getHeight();
                    // int y = MedQuarterQuoteHeaderPanel.this.getHeight() + textField.getHeight() + 15;
                    // cdSearchJPanel.setBounds(x,y,(int)(IQClient.PARENT_FRAME.getWidth()/3),(int)(IQClient.PARENT_FRAME.getHeight()/2.6));
                    // cdSearchJPanel.setBounds(x, y, (int) 370,
                    // (int) (IQClient.HEIGHT / 3.0D * ((TableLayout) getLayout()).ratio));
                    cdSearchJPanel
                            .setBounds(x, y, (int) (getWidth() / 1.1),
                                       (int) (IQClient.HEIGHT / 4.5D * ((TableLayout) getLayout()).getMiqRatio()));
                    // cdSearchJPanel.codeSearchListTablePanel.highlightRow = 0;
                    // cdSearchJPanel.codeSearchListTablePanel.codeSearchTable.setRowSelectionInterval(1,1);
                    cdSearchJPanel.getCurrSelectedTab().setTableInfocus(false);
                    // cdSearchJPanel.codeSearchListTablePanel.setHighlightString(textField.getText().toUpperCase());
                    layeredPane.add(cdSearchJPanel, JLayeredPane.POPUP_LAYER, 0);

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
                    // layeredPane.requestFocusInWindow();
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
                default:
                    // cdSearchJPanel.codeSearchListTablePanel.query(textField.getText().toUpperCase(), null, "");
                    textCombobox.setPopupVisible(false);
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
                    cdSearchJPanel.query(textField.getText().toUpperCase(), screen.getCode());
                }
            }

            public void removeUpdate(DocumentEvent e) {
                if (!"".equals(textField.getText()) && textField.getText() != null) {
                    if (isNum(textField.getText()))
                        return;
                    cdSearchJPanel.query(textField.getText().toUpperCase(), screen.getCode());
                }
            }
        });

        secChiEngNameLabel = new MedSecurityChiEngNameLabel();
        
        changeLayout();
    }

    public void changeLayout(){
        final double BW = (580 - MiqMQScreen.DIVIDER_SIZE) / 2.0;
        final double BH = 20D;

//        double[][] size = { { 2, 55 / BW, 5, 166 / BW, 1, TableLayout.FILL },
//                { 2 / BH, TableLayoutConstants.FILL, 2 / BH } };
        
        double[][] size = { { 2, 55 / BW, 4, 152 / BW, 0, TableLayout.FILL },
                { 2 / BH, TableLayoutConstants.FILL, 2 / BH } };

        this.removeAll();
        this.revalidate();
        this.setLayout(new TableLayout(size));
        this.add(textCombobox, "1, 1");
        this.add(secChiEngNameLabel, "3, 1");
        this.add(infoPanel, "5, 1");
    }
    public void setFocus() {
        textField.requestFocusInWindow();
    }

    @Override
    public void clearData() {
        super.clearData();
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
        fieldToComponentMap.put(ResManager.getFieldID("EventReminder"), eventReminderValue);
        fieldToComponentMap.put(ResManager.getFieldID("StkSuspendReminder"), eventReminderValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_VcmTrigger"), VCM_POS_CAS_TriggerRefreshObj);
        

        fieldToComponentMap.put(ResManager.getFieldID("D_POSStatus"), VCM_POS_CAS_TriggerRefreshObj);
        fieldToComponentMap.put(ResManager.getFieldID("D_CASStatus"), VCM_POS_CAS_TriggerRefreshObj);
        fieldToComponentMap.put(ResManager.getFieldID("D_POSIndicator"), VCM_POS_CAS_TriggerRefreshObj);

        
        fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        super.setColor();
        Color titleTextColor = ResManager.getColor("TitleTextColor");
        Color titleBarBGColor = ResManager.getColor("TitleBarBGColor");

        secChiEngNameLabel.setForeground(titleTextColor);
        this.setBackground(titleBarBGColor);
        if (cdSearchJPanel != null)
            cdSearchJPanel.setColor();
    }

    public void setFont() {
        super.setFont();
        Font pinYinSrhFont = ResManager.getFont("MedPinYinSrhFont");
        Font secCodeFont = ResManager.getFont("MedSingleQuoteScreen.SecCdFont");
        Font chiNameFont = ResManager.getFont("MedSingleQuoteScreen.SecChineseNameFont");
        Font enNamefont = ResManager.getFont("MedSingleQuoteScreen.SecEnglishNameFont");
        Font englishNameBigFont = ResManager.getFont("MedSingleQuoteScreen.SecEnglishNameBigFont");

        textCombobox.setBaseFont(pinYinSrhFont);
        // textField.setBaseFont(secCodeFont);
        secChiEngNameLabel.setSecCodeBaseFont(secCodeFont);
        secChiEngNameLabel.setChiNameBaseFont(chiNameFont);
        secChiEngNameLabel.setEngNameBaseFont(enNamefont);
        secChiEngNameLabel.setEngNameBigBaseFont(englishNameBigFont);
    }

    public JTextField getTextField() {
        return textField;
    }

    private static RootPaneContainer getTopContainer(Component comp) {
        Container parent = comp.getParent();
        while (!(parent instanceof Window || parent instanceof Applet) && (parent != null)) {
            parent = parent.getParent();
        }
        return (RootPaneContainer) parent;
    }

    // private static boolean isNum(String value) {
    // try {
    // Integer.parseInt(value);
    // } catch (NumberFormatException e) {
    // return false;
    // }
    // return true;
    // }

    public void setCodeSearchVisible(boolean setVisible) {
        cdSearchJPanel.setVisible(setVisible);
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
