package com.etnet.ui.mutiquote.quote.special;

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
import java.awt.event.KeyEvent;
import java.util.HashMap;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.RootPaneContainer;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.componets.SecurityChiEngNameLabel;
import com.etnet.ui.inputable.action.NoneAction;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.MutiQuoteScreen;
import com.etnet.ui.singlequote.HeaderPanel;
import com.etnet.ui.translog.Util;

public class QuarterQuoteHeaderPanel extends HeaderPanel {
    // private JTextField textField;
    // private SecurityChiEngNameLabel secChiEngNameLabel;
    private SecurityChiEngNameLabel secChiEngNameLabel;
    private IQViewPortControlBar controlBar;
    private String secCode;

    private static JLayeredPane layeredPane;
    private static RootPaneContainer topContainer;
    public static JTextField hasFocusTextField;

    public QuarterQuoteHeaderPanel(Screen screen, IQViewPortControlBar controlBar) {
        this.screen = screen;
        this.controlBar = controlBar;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    public void changeSecCode(String code) {
        super.changeSecCode(code);
        secCode = code;
        secChiEngNameLabel.refresh(ResManager.getFieldID("code"), secCode);
    }

    public JTextField getTextField() {
        return textField;
    }

    @Override
    protected void createGUI() {
        super.createGUI();
        secChiEngNameLabel = new SecurityChiEngNameLabel();
        secChiEngNameLabel.setShowAll(false);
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
                    if (isNum(textField.getText())) {
                        setCodeSearchVisible(false);
                        return;
                    }
                    int x = (int) p.getX() - getWidth() + textField.getX() - 4;
                    int y = (int) p.getY() + textField.getHeight() - 25;
                    // int y = QuarterQuoteHeaderPanel.this.getHeight() + textField.getHeight() + 15;
                    // cdSearchJPanel.setBounds(x,y,(int)(IQClient.PARENT_FRAME.getWidth()/3),(int)(IQClient.PARENT_FRAME.getHeight()/2.6));
                    if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
                        cdSearchJPanel.setBounds(x, y, (int) (370 * ((TableLayout) getLayout()).ratio),
                                                 (int) (IQClient.HEIGHT / 2.75D * ((TableLayout) getLayout()).ratio));
                    } else {
                        cdSearchJPanel.setBounds(x, y, (int) (370 * ((TableLayout) getLayout()).ratio),
                                                 (int) (IQClient.HEIGHT / 3.0D * ((TableLayout) getLayout()).ratio));
                    }
                    cdSearchJPanel.getCurrSelectedTab().highlightRow = 0;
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
        
        final double BW = (890D - MutiQuoteScreen.getDividerSize()) / 2;
        final double BH = 40D;

        double[][] size = {
                //{ 5, 76 / BW, 10, 257 / BW, 5, TableLayout.FILL, 5, MutiQuoteScreen.getControllBarWidth() },
                { 5, 74 / BW, 10, 241 / BW, 1, TableLayout.FILL, 1, MutiQuoteScreen.getControllBarWidth() },
                { 5 / BH, TableLayoutConstants.FILL, 8 / BH } };
        this.removeAll();
        this.revalidate();
        final TableLayout tablelayout = new TableLayout(size);
        this.setLayout(tablelayout);
        this.add(textCombobox, "1, 1");
        this.add(secChiEngNameLabel, "3, 1");
        this.add(infoPanel, "5, 1");

        if (controlBar != null) {
            this.add(controlBar, "7, 1"); // old is 4
        } else {
            //tablelayout.setColumn(7, MutiQuoteScreen.CONTROLL_BAR_WIDTH_BASE * TableLayout.ratio);
        	 this.add(MutiQuoteScreen.dummyControlBar, "7, 1"); // old is 4
        }

        this.setBorder(Util.createTitleBarBorder());
        
//        this.addComponentListener(new java.awt.event.ComponentAdapter() {
//            public void componentResized(java.awt.event.ComponentEvent evt) {
//            	   if (QuarterQuoteHeaderPanel.this.controlBar == null) {
//            		   tablelayout.setColumn(7, MutiQuoteScreen.CONTROLL_BAR_WIDTH_BASE * TableLayout.ratio);            		   
//            	   }
//            }
//        });
        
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
        fieldToComponentMap.put(ResManager.getFieldID("code"), secChiEngNameLabel);
        fieldToComponentMap.put(ResManager.getFieldID("nameEng"), secChiEngNameLabel);
        fieldToComponentMap.put(ResManager.getFieldID("nameSChi"), secChiEngNameLabel);
        fieldToComponentMap.put(ResManager.getFieldID("nameTChi"), secChiEngNameLabel);
        fieldToComponentMap.put(ResManager.getFieldID("EventReminder"), eventReminderValue);
        fieldToComponentMap.put(ResManager.getFieldID("StkSuspendReminder"), eventReminderValue);
        fieldToComponentMap.put(ResManager.getFieldID("prefixGBName"), eventReminderValue);
        
        fieldToComponentMap.put(ResManager.getFieldID("stockConnect"), shhkMarkLabel);
        fieldToComponentMap.put(ResManager.getFieldID("S_HK_SZ_StockConnect"), shhkMarkLabel);
        fieldToComponentMap.put(ResManager.getFieldID("D_VcmTrigger"), VCM_POS_CAS_TriggerRefreshObj);
        fieldToComponentMap.put(ResManager.getFieldID("S_SZ_ProfInvestor"), limitedProfInvestorLabel);
        
        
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

        Font pinYinSrhFont = ResManager.getFont("PinYinSrhFont");
        Font secCodeFont = ResManager.getFont("SecCdFont");
        Font chiNameFont = ResManager.getFont("SecChineseNameFont4MQnCQ");
        Font enNamefont = ResManager.getFont("SecEnglishNameFont");
        Font englishNameBigFont = ResManager.getFont("SecEnglishNameBigFont");

        textCombobox.setBaseFont(pinYinSrhFont);
        secChiEngNameLabel.setSecCodeBaseFont(secCodeFont);
        secChiEngNameLabel.setChiNameBaseFont(chiNameFont);
        secChiEngNameLabel.setEngNameBaseFont(enNamefont);
        secChiEngNameLabel.setCodeHeaderTypeFont(ResManager.getFont("SecChineseNameFont4MQnCQ"));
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
