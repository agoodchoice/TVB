package com.etnet.ui.mutiquote;

import info.clearthought.layout.TableLayout;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.ui.ResManager;
import com.etnet.ui.menubar.CommonMenuPanel;
import com.etnet.ui.menubar.IQMenuItem;
import com.etnet.ui.menubar.MutiQuotePopupMenu;

public class MutiQuoteSetupDialog extends JDialog {
    private JLabel layoutNameLabel;
    private JLabel layoutStyleLabel;
    private JLabel shortCutKeyLabel;

    private JComboBox layoutNameBox;
    private JComboBox layoutStyleBox;
    private JLabel shortCutKeyValue;

    private JButton enterBtn;
    private JButton cancelBtn;

    private JPanel mainPanel;
    private JPanel contentPanel;
    private JPanel buttonPanel;

    private LayoutInfo currLayoutInfo;

    private static LayoutInfo savedLayoutInfo;

    private boolean isUserAction = true;
    private int currLang = ResManager.TC;
    private int shortCutValue = 0;
    double autoResizeRatio = IQController.monitorRatio;

    public MutiQuoteSetupDialog(Frame parent) {
        super(parent, true);
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.updateInfo();
        this.initsavedLayoutInfo();
        this.setSize((int)((345 + 8)*autoResizeRatio), (int)((190 + 34)*autoResizeRatio));
        this.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                if (isVisible()) {
                    setVisible(false);
                }
            }
        });

        Rectangle rect1 = null;
        if (parent != null) {
            rect1 = parent.getBounds();
        } else {
            rect1 = IQClient.PARENT_APPLET.getBounds();
            // rect1 = parent.getBounds();
        }
        Rectangle rect2 = this.getBounds();

        int x = rect1.x + (rect1.width - rect2.width) / 2;
        int y = rect1.y + (rect1.height - rect2.height) / 2;
        this.setLocation(x, y);
    }

    private void createGUI() {
        double BW = 345D;
        double BH = 190D;

        layoutNameLabel = new JLabel();
        layoutStyleLabel = new JLabel();
        shortCutKeyLabel = new JLabel();
        shortCutKeyValue = new JLabel();

        layoutStyleBox = new JComboBox();
        layoutNameBox = new JComboBox();

        ComboBoxRenderer renderer = new ComboBoxRenderer();
        layoutStyleBox.setModel(new DefaultComboBoxModel(LayoutInfo.getLayoutStyleIcons()));
        layoutStyleBox.setRenderer(renderer);

        layoutNameBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (isUserAction) {
                    if (e.getStateChange() == ItemEvent.SELECTED) {
                        updateInfo2();
                    } else if (e.getStateChange() == ItemEvent.DESELECTED) {
                        // checkChangeAndSave();
                    }
                }
            }
        });

        contentPanel = new JPanel();
        double H1 = 135D;
        contentPanel.setLayout(new TableLayout(new double[][] { { 15 / BW, 85 / BW, TableLayout.FILL, 20 / BW },
                { 10 / H1, 24 / H1, 8 / H1, 50 / H1, 8 / H1, 24 / H1, TableLayout.FILL } }));
        contentPanel.add(layoutNameLabel, "1, 1");
        contentPanel.add(layoutNameBox, "2, 1");

        contentPanel.add(layoutStyleLabel, "1, 3");
        contentPanel.add(layoutStyleBox, "2, 3");

        contentPanel.add(shortCutKeyLabel, "1, 5");
        contentPanel.add(shortCutKeyValue, "2, 5");

        enterBtn = new JButton();
        cancelBtn = new JButton();
        enterBtn.setFocusPainted(false);
        cancelBtn.setFocusPainted(false);
        enterBtn.setBorder(BorderFactory.createRaisedBevelBorder());
        cancelBtn.setBorder(BorderFactory.createRaisedBevelBorder());
        enterBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                changeLayout();
                checkChangeAndSave();
                setVisible(false);
                MutiQuoteScreen.getMutiQuotePopupMenu().updateAllLayoutInfo();
                // changeLayout();
            }
        });
        cancelBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (isVisible()) {
                    setCancelLayout();
                    setVisible(false);
                }
            }
        });

        buttonPanel = new JPanel();
        double H2 = 55D;
        buttonPanel.setLayout(new TableLayout(new double[][] {
                { 100 / BW, 50 / BW, TableLayout.FILL, 50 / BW, 100 / BW },
                { TableLayout.FILL, 27 / H2, TableLayout.FILL } }));
        buttonPanel.add(enterBtn, "1, 1");
        buttonPanel.add(cancelBtn, "3, 1");

        double[][] layoutSize = new double[][] { { TableLayout.FILL }, { 135 / BH, TableLayout.FILL } };
        mainPanel = new JPanel();
        mainPanel.setLayout(new TableLayout(layoutSize));
        mainPanel.add(contentPanel, "0, 0");
        mainPanel.add(buttonPanel, "0, 1");

        this.add(mainPanel, BorderLayout.CENTER);
        this.setResizable(false);
        this.setModal(true);
    }

    private void setCancelLayout() {
        String layoutName = (String) layoutNameBox.getSelectedItem();
        LayoutInfo newLayoutInfo = LayoutInfo.getUserlayoutInfoByName(layoutName);
        if (savedLayoutInfo != newLayoutInfo) {
            this.currLayoutInfo = savedLayoutInfo;
            String shortCutTemp = savedLayoutInfo.getShortcutKey();
            int index = LayoutInfo.getShortKeyIndex(shortCutTemp);
            if (index == 4) {
                return;
            }
            layoutNameBox.setSelectedIndex(index);
        }
    }

    public void setUserAction(boolean isUserAction) {
        this.isUserAction = isUserAction;
    }

    public void openDialog() {
        if (this.currLang != ResManager.getLanguage()) {
            this.setFont();
            this.setText();
        }
        this.updateInfo();
        this.setVisible(true);
        this.setLocationRelativeTo(IQClient.PARENT_APPLET);
    }

    private void checkChangeAndSave() {
        Integer layoutStyle = LayoutInfo.getStyleByIcon((Icon) layoutStyleBox.getSelectedItem());
        if (layoutStyle == null) {
            return;
        }
        ContentInfo cif = LayoutInfo.getDefContentInfoMap().get(layoutStyle);
        // int selectIndex = layoutNameBox.getSelectedIndex();
        // String shortCutStr = currLayoutInfo.getShortcutKey();
        // int oldSelectedIndex = LayoutInfo.getShortKeyIndex(shortCutStr);
        // boolean hasChanged = false;
        // if(selectIndex != oldSelectedIndex){
        // hasChanged = true;
        // }
        // if (currLayoutInfo.getLayoutStyle().equals(layoutStyle) == false) {
        // hasChanged = true;
        // }
        // hasChanged = true;
        // if (hasChanged) {
        // int option = Util.showYesNoOptionDialog(MutiQuoteSetupDialog.this, ResManager
        // .getText("MutiQuoteScreen.SetupDialog_SaveMsg"));
        // if (option == JOptionPane.YES_OPTION) {
        currLayoutInfo.setLayoutStyle(layoutStyle);
        // currLayoutInfo.setContentInfo(cif);
        ContentInfo tempCif = currLayoutInfo.getContentInfo();
        tempCif.setSecCode(IQViewPort.LEFT_TOP_POSITION, cif.getSecCode(IQViewPort.LEFT_TOP_POSITION));
        tempCif.setSecCode(IQViewPort.RIGHT_TOP_POSITION, cif.getSecCode(IQViewPort.RIGHT_TOP_POSITION));
        tempCif.setSecCode(IQViewPort.LEFT_BOTTOM_POSITION, cif.getSecCode(IQViewPort.LEFT_BOTTOM_POSITION));
        tempCif.setSecCode(IQViewPort.RIGHT_BOTTOM_POSITION, cif.getSecCode(IQViewPort.RIGHT_BOTTOM_POSITION));
        tempCif.setLockedFlag(IQViewPort.LEFT_TOP_POSITION, cif.getLockedFlag(IQViewPort.LEFT_TOP_POSITION));
        tempCif.setLockedFlag(IQViewPort.RIGHT_TOP_POSITION, cif.getLockedFlag(IQViewPort.RIGHT_TOP_POSITION));
        tempCif.setLockedFlag(IQViewPort.LEFT_BOTTOM_POSITION, cif.getLockedFlag(IQViewPort.LEFT_BOTTOM_POSITION));
        tempCif.setLockedFlag(IQViewPort.RIGHT_BOTTOM_POSITION, cif.getLockedFlag(IQViewPort.RIGHT_BOTTOM_POSITION));
        tempCif.setFeatureID(IQViewPort.LEFT_TOP_POSITION, cif.getFeatureID(IQViewPort.LEFT_TOP_POSITION));
        tempCif.setFeatureID(IQViewPort.RIGHT_TOP_POSITION, cif.getFeatureID(IQViewPort.RIGHT_TOP_POSITION));
        tempCif.setFeatureID(IQViewPort.LEFT_BOTTOM_POSITION, cif.getFeatureID(IQViewPort.LEFT_BOTTOM_POSITION));
        tempCif.setFeatureID(IQViewPort.RIGHT_BOTTOM_POSITION, cif.getFeatureID(IQViewPort.RIGHT_BOTTOM_POSITION));

        MutiQuoteScreen mutiQuoteScreen = MutiQuoteScreen.getMutiQuoteScreen();
        Integer funcViewID = currSelectedMenuItem.getFuncViewID();
        Object screenOption = currSelectedMenuItem.getScreenOption();
        if (mutiQuoteScreen.isActive()) {
            IQController.getInstance()
                    .userPressedMenuitem(funcViewID, IQController.putOption(funcViewID, screenOption));
            mutiQuoteScreen.switchLayoutStyle(currLayoutInfo);
        } else {
            IQController.getInstance()
                    .userPressedMenuitem(funcViewID, IQController.putOption(funcViewID, screenOption));

            mutiQuoteScreen.switchLayoutStyle(currLayoutInfo);
        }
        currLayoutInfo.setLayoutStyle(layoutStyle);
        mutiQuoteScreen.setCurrLayoutInfo(currLayoutInfo);
        mutiQuoteScreen.writeCookie();
        MutiQuotePopupMenu mutiQuotePopupMenu = MutiQuoteScreen.getMutiQuotePopupMenu();
        mutiQuotePopupMenu.updateAllLayoutInfo();
        savedLayoutInfo = this.currLayoutInfo;
        // }
    }

    // }

    public void setColor() {
        Color bgColor = ResManager.getColor("MutiQuoteScreen.SetupDialogBgColor");
        Color btnBgColor = ResManager.getColor("MutiQuoteScreen.SetupDialogButtonBgColor");
        Color textColor = ResManager.getColor("MutiQuoteScreen.SetupDialogTextColor");
        Color gridLineColor = ResManager.getColor("MutiQuoteScreen.SetupDialogGridLineColor");

        this.setBackground(bgColor);

        layoutNameLabel.setForeground(textColor);
        layoutStyleLabel.setForeground(textColor);
        shortCutKeyLabel.setForeground(textColor);

        layoutNameBox.setBackground(bgColor);
        layoutStyleBox.setBackground(bgColor);
        layoutNameBox.setForeground(textColor);
        layoutStyleBox.setForeground(textColor);
        shortCutKeyValue.setForeground(textColor);

        enterBtn.setBackground(btnBgColor);
        cancelBtn.setBackground(btnBgColor);
        enterBtn.setForeground(textColor);
        cancelBtn.setForeground(textColor);

        buttonPanel.setBorder(BorderFactory.createLineBorder(gridLineColor));
    }

    public void setFont() {
        Font chiFont = ResManager.getFont("MutiQuoteSetupDialog.ChineseFont",autoResizeRatio);
        Font engFont = ResManager.getFont("MutiQuoteSetupDialog.EngFont",autoResizeRatio);
        shortCutKeyLabel.setFont(chiFont);
        layoutStyleLabel.setFont(chiFont);
        layoutNameLabel.setFont(chiFont);
        shortCutKeyValue.setFont(engFont);
        layoutNameBox.setFont(chiFont);
        enterBtn.setFont(chiFont);
        cancelBtn.setFont(chiFont);
    }

    public void setText() {
        this.currLang = ResManager.getLanguage();

        Vector<String> layoutNameVector = new Vector<String>();
        String[] shortcutKeys = LayoutInfo.getAllShortcutKey();
        for (String key : shortcutKeys) {
            // layoutNameVector.add(LayoutInfo.getUserLayoutInfoMap().get(key).getLayoutSystemName());
            if (!key.equals(LayoutInfo.SHORTCUT_KEY_F6)) {
                layoutNameVector.add(LayoutInfo.getUserLayoutInfoMap().get(key).getLayoutSystemName());
            }
        }
        this.setUserAction(false);
        int selectedIdx = layoutNameBox.getSelectedIndex();
        selectedIdx = (selectedIdx < 0) ? 0 : selectedIdx;
        layoutNameBox.setModel(new DefaultComboBoxModel(layoutNameVector));
        layoutNameBox.setSelectedIndex(selectedIdx);

        this.setUserAction(true);

        shortCutKeyLabel.setText(ResManager.getText("MutiQuoteScreen.SetupDialog_ShortcutKeyName"));
        layoutStyleLabel.setText(ResManager.getText("MutiQuoteScreen.SetupDialog_LayoutStyleName"));
        layoutNameLabel.setText(ResManager.getText("MutiQuoteScreen.SetupDialog_LayoutNameName"));
        enterBtn.setText(ResManager.getText("MutiQuoteScreen.SetupDialog_EnterBtn"));
        cancelBtn.setText(ResManager.getText("MutiQuoteScreen.SetupDialog_CancelBtn"));
    }

    private void initsavedLayoutInfo() {
        String layoutName = "";
        currSelectedMenuItem = CommonMenuPanel.getCurrSelectedMenuItem();// 

        if (isLayoutMenuItem(currSelectedMenuItem)) {
            String text = currSelectedMenuItem.getText();
            if (text.contains("IQMenuBar")) {
                text = text.substring(text.length() - 1, text.length());
                layoutNameBox.setSelectedIndex(Integer.parseInt(text) - 1);
                layoutName = (String) layoutNameBox.getSelectedItem();
            } else {
                layoutName = text;
            }
        } else {
            layoutNameBox.setSelectedIndex(0);
            layoutName = (String) layoutNameBox.getSelectedItem();
        }
        savedLayoutInfo = LayoutInfo.getUserlayoutInfoByName(layoutName);
    }

    private void updateInfo() {
        String layoutName = "";
        currSelectedMenuItem = CommonMenuPanel.getCurrSelectedMenuItem();// 

        if (isLayoutMenuItem(currSelectedMenuItem)) {
            String text = currSelectedMenuItem.getText();
            if (text.contains("IQMenuBar")) {
                text = text.substring(text.length() - 1, text.length());
                layoutNameBox.setSelectedIndex(Integer.parseInt(text) - 1);
                layoutName = (String) layoutNameBox.getSelectedItem();
            } else {
                layoutName = text;
            }
        } else {
            layoutName = (String) layoutNameBox.getSelectedItem();
        }
        currLayoutInfo = LayoutInfo.getUserlayoutInfoByName(layoutName);
        String shortCutkey = currLayoutInfo.getShortcutKey();
        if (shortCutkey == LayoutInfo.SHORTCUT_KEY_F6) {// chart layout
            layoutNameBox.setSelectedIndex(0);
            layoutStyleBox.setSelectedItem(LayoutInfo.getIconByStyle(2));
            shortCutKeyValue.setText(LayoutInfo.SHORTCUT_KEY_F1);
            LayoutInfo newLayoutInfo = new LayoutInfo(LayoutInfo.SHORTCUT_KEY_F1);
            newLayoutInfo.setLayoutSystemName(ResManager.getText("IQMenuBar.MutiQuote_MenuItem_CustomLayout01",
                                                                 ResManager.TC), ResManager.TC);
            newLayoutInfo.setLayoutSystemName(ResManager.getText("IQMenuBar.MutiQuote_MenuItem_CustomLayout01",
                                                                 ResManager.SC), ResManager.SC);
            newLayoutInfo.setLayoutSystemName(ResManager.getText("IQMenuBar.MutiQuote_MenuItem_CustomLayout01",
                                                                 ResManager.ENG), ResManager.ENG);
            newLayoutInfo.setLayoutStyle(2);
            newLayoutInfo.setContentInfo(new ContentInfo());
            currLayoutInfo = newLayoutInfo;
        } else {
            layoutNameBox.setSelectedItem(currLayoutInfo.getLayoutSystemName());
            layoutStyleBox.setSelectedItem(LayoutInfo.getIconByStyle(currLayoutInfo.getLayoutStyle()));
            shortCutKeyValue.setText(currLayoutInfo.getShortcutKey());

        }
        setTitle(currLayoutInfo.getLayoutSystemName() + "  " + ResManager.getText("MutiQuoteScreen.SetupDialog_Setup"));

    }

    private void updateInfo2() {
        String layoutName = "";
        layoutName = (String) layoutNameBox.getSelectedItem();
        currLayoutInfo = LayoutInfo.getUserlayoutInfoByName(layoutName);
        layoutStyleBox.setSelectedItem(LayoutInfo.getIconByStyle(currLayoutInfo.getLayoutStyle()));
        shortCutKeyValue.setText(currLayoutInfo.getShortcutKey());
        setTitle(currLayoutInfo.getLayoutSystemName() + "  " + ResManager.getText("MutiQuoteScreen.SetupDialog_Setup"));
    }

    private class ComboBoxRenderer extends JLabel implements ListCellRenderer {
        public ComboBoxRenderer() {
            setOpaque(true);
            setHorizontalAlignment(SwingConstants.LEFT);
            setVerticalAlignment(SwingConstants.CENTER);
        }

        public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected,
                boolean cellHasFocus) {
            if (isSelected) {
                setBackground(list.getSelectionBackground());
                setForeground(list.getSelectionForeground());
            } else {
                setBackground(list.getBackground());
                setForeground(list.getForeground());
            }
            ImageIcon icon = (ImageIcon) value;
            setIcon(icon);
            return this;
        }
    }

    private IQMenuItem currSelectedMenuItem = null;

    public void changeLayout() {
        String shortCutText = shortCutKeyValue.getText();
        Color normalFgColor = ResManager.getColor("IQMenuBar.UnselectedMenuFgColor");
        Color mouseOverFgColor = ResManager.getColor("IQMenuBar.MouseOverMenuFgColor");
        MutiQuotePopupMenu mutiQuotePopupMenu = MutiQuoteScreen.getMutiQuotePopupMenu();
        List<IQMenuItem> list = mutiQuotePopupMenu.getPopupMenuItemList();
        shortCutValue = LayoutInfo.getShortKeyIndex(shortCutText);
        ;
        IQMenuItem item = (IQMenuItem) list.get(shortCutValue);

        if (item.isEnabled()) {
            Integer funcViewID = item.getFuncViewID();
            if (funcViewID != null) {
                // if (currSelectedMenuItem != null) {
                // currSelectedMenuItem.setForeground(normalFgColor);
                // }
                // CommonMenuPanel menuPanel = CommonMenuPanel.getInstance();

                currSelectedMenuItem = CommonMenuPanel.getCurrSelectedMenuItem();// null
                if (isLayoutMenuItem(currSelectedMenuItem)) {
                    // currSelectedMenuItem.setForeground(normalFgColor);
                    // item.setForeground(mouseOverFgColor);
                    // currSelectedMenuItem = item;
                    // CommonMenuPanel.setCurrSelectedMenuItem(currSelectedMenuItem);

                    currSelectedMenuItem.setForeground(normalFgColor);
                    item.setForeground(mouseOverFgColor);

                    // currSelectedMenuItem.setForeground(Color.white);
                    // currSelectedMenuItem = item;
                    // Object screenOption = item.getScreenOption();
                    // IQController.getInstance()
                    // .userPressedMenuitem(funcViewID, IQController.putOption(funcViewID, screenOption));
                    // item.getPopupMenu().setVisible(false);
                    currSelectedMenuItem = item;
                    CommonMenuPanel.setCurrSelectedMenuItem(item);

                }

                //               
                else {
                    currSelectedMenuItem.setForeground(normalFgColor);
                    currSelectedMenuItem = item;
                    item.setForeground(mouseOverFgColor);
                    CommonMenuPanel.setCurrSelectedMenuItem(item);
                }

                // currSelectedMenuItem.setForeground(normalFgColor);
                //                
                // item.setForeground(mouseOverFgColor);
                // item.setForeground(normalFgColor);

                // currSelectedMenuItem.setForeground(Color.white);
                // currSelectedMenuItem = item;
                // Object screenOption = item.getScreenOption();
                // IQController.getInstance()
                // .userPressedMenuitem(funcViewID, IQController.putOption(funcViewID, screenOption));
                // item.getPopupMenu().setVisible(false);

                // CommonMenuPanel.setCurrSelectedMenuItem(item);

                // currSelectedMenuItem = item;
                item.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
            }
        }
    }

    private boolean isLayoutMenuItem(IQMenuItem menuItem) {
        boolean isLayoutMenuItem = false;
        Integer funcViewId = menuItem.getFuncViewID();
        if (funcViewId == IQClient.MUTI_QUOTE_ID) {
            isLayoutMenuItem = true;
        } else {
            isLayoutMenuItem = false;
        }
        return isLayoutMenuItem;
    }

}
