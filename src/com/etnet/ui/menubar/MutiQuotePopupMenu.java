package com.etnet.ui.menubar;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.SwingConstants;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.mutiquote.LayoutIconLabel;
import com.etnet.ui.mutiquote.LayoutInfo;
import com.etnet.ui.mutiquote.MutiQuoteScreen;

public class MutiQuotePopupMenu extends IQPopupMenu {
    private IQLabel shortKeyTitle;
    private IQLabel[] shortKeyLabels;
    private LayoutIconLabel[] layoutIconLabels;
    private IQLabel setupLinkLabel;

    private int total = 0;
    private List<IQMenuItem> popupMenuItemList = new ArrayList<IQMenuItem>();

    public List<IQMenuItem> getPopupMenuItemList() {
        return popupMenuItemList;
    }

    private ImageIcon subMenuIcon = ResManager.getIcon(StaticConst.ICON_SUB_MENU_ARROW_TRANSPARENT);

    private Map<LayoutIconLabel, IQMenuItem> layoutIconToMenuItemMap = new HashMap<LayoutIconLabel, IQMenuItem>();
    private MenuListener menuListener = new MenuListener();

    private Color normalFgColor;
    private Color highlightFgColor;
    private Color shortKeyTitleFgColor;
    private Color borderColor;
    private CommonMenuPanel parent;

    public MutiQuotePopupMenu(CommonMenuPanel parent, List<Component> mqPopupMenuItemList) {
        this.parent = parent;
        // this.popupMenuItemList = mqPopupMenuItemList;
        popupMenuItemList.clear();
        for (Component p : mqPopupMenuItemList) {
            if (p instanceof IQMenuItem) {
                IQMenuItem menuItem = (IQMenuItem) p;
                this.popupMenuItemList.add(menuItem);
            }
        }
        this.menuItemList = mqPopupMenuItemList;
        this.total = (mqPopupMenuItemList != null) ? (mqPopupMenuItemList.size()) : 0;

        shortKeyTitle = new IQLabel();
        shortKeyTitle.setHorizontalAlignment(SwingConstants.CENTER);
        shortKeyLabels = new IQLabel[total];
        layoutIconLabels = new LayoutIconLabel[total];
        setupLinkLabel = new IQLabel();
        setupLinkLabel.setIcon(subMenuIcon);
        setupLinkLabel.setHorizontalAlignment(SwingConstants.LEFT);
        setupLinkLabel.addMouseListener(menuListener);

        MutiQuoteScreen.readCookie();

        Map<String, LayoutInfo> layoutMap = LayoutInfo.getUserLayoutInfoMap();
        LayoutInfo info = null;
        int i = 0;
        IQMenuItem menuItem = null;
        for (String key : layoutMap.keySet()) {
            if (i < total) {
                info = layoutMap.get(key);
                shortKeyLabels[i] = new IQLabel(info.getShortcutKey());
                shortKeyLabels[i].setHorizontalAlignment(SwingConstants.LEFT);

                menuItem = popupMenuItemList.get(i);
                menuItem.setText(info.getLayoutUserName(false));
                menuItem.setIcon(subMenuIcon);

                layoutIconLabels[i] = new LayoutIconLabel(2, 2);
                layoutIconLabels[i].setPreferredSize(new Dimension(80, 20));
                layoutIconLabels[i].setCurrLayoutStyle(info.getLayoutStyle());
                layoutIconLabels[i].addMouseListener(menuListener);
                layoutIconToMenuItemMap.put(layoutIconLabels[i], menuItem);

                i++;
            }
        }

        this.setLayout(new TableLayout(new double[][] {
                { 5, TableLayout.PREFERRED, 10, TableLayout.PREFERRED, 10, TableLayout.PREFERRED, 20 },
                getTableLayoutRowSize(total + 1) }));
        int pos = 1;
        this.add(shortKeyTitle, "5, " + pos);
        pos = 3;
        for (int j = 0; j < mqPopupMenuItemList.size(); j++) {
            // menuItem = mqPopupMenuItemList.get(j);

            Component p = mqPopupMenuItemList.get(j);
            if (p instanceof IQMenuItem) {
                menuItem = (IQMenuItem) p;
            }

            menuItem.setPopupMenu(this);
            this.add(menuItem, "1, " + pos);
            this.add(layoutIconLabels[j], "3, " + pos);
            this.add(shortKeyLabels[j], "5, " + pos);
            pos = pos + 2;
        }
        this.add(setupLinkLabel, "1, " + pos);
    }

    private double[] getTableLayoutRowSize(int totalMenuNum) {
        double[] rowSize = null;
        if (totalMenuNum >= 1) {
            int len = 0;
            if (totalMenuNum == 1) {
                len = 5;
            } else {
                len = (totalMenuNum + 1) * 2 + 1;
            }
            rowSize = new double[len];
            for (int i = 0; i < rowSize.length; i++) {
                if ((i == 0) || (i == rowSize.length - 1)) {
                    rowSize[i] = 5;
                } else if (i % 2 == 0) {
                    rowSize[i] = 2;
                } else {
                    rowSize[i] = TableLayout.FILL;
                }
            }
        }
        return rowSize;
    }

    public void show(Component invoker, int x, int y) {
        this.revalidate();
        this.doLayout();
        super.show(invoker, x, y);
    }

    public void updateAllLayoutInfo() {
        Map<String, LayoutInfo> layoutMap = LayoutInfo.getUserLayoutInfoMap();
        LayoutInfo info = null;
        IQMenuItem menuItem = null;
        int i = 0;
        for (String key : layoutMap.keySet()) {
            if (i <= total - 1) {
                info = layoutMap.get(key);
                shortKeyLabels[i].setText(info.getShortcutKey());
                menuItem = popupMenuItemList.get(i);
                menuItem.setText(info.getLayoutUserName(false));
                layoutIconLabels[i].setCurrLayoutStyle(info.getLayoutStyle());
                i++;
            } else {
                break;
            }
        }
    }

    public void setColor() {
        normalFgColor = ResManager.getColor("IQMenuBar.UnselectedMenuFgColor");
        highlightFgColor = ResManager.getColor("IQMenuBar.MouseOverMenuFgColor");
        shortKeyTitleFgColor = ResManager.getColor("IQMenuBar.ShortKeyTitleFgColor");
        borderColor = ResManager.getColor("IQMenuBar.MultiQuotePopupMenuBorderColor");

        // this.setBackground(bgColor);
        shortKeyTitle.setForeground(shortKeyTitleFgColor);
        setupLinkLabel.setForeground(normalFgColor);
        for (int i = 0; i < total; i++) {
            shortKeyLabels[i].setForeground(normalFgColor);
            layoutIconLabels[i].setForeground(normalFgColor);
        }

        this.setBorder(BorderFactory.createLineBorder(borderColor, 1));
        this.setIcon();
    }

    private void setIcon() {
        subMenuIcon = ResManager.getIcon(StaticConst.ICON_SUB_MENU_ARROW_TRANSPARENT);
        setupLinkLabel.setIcon(subMenuIcon);

        IQMenuItem menuItem = null;
        for (int i = 0; i < total; i++) {
            menuItem = popupMenuItemList.get(i);
            menuItem.setIcon(subMenuIcon);
        }
    }

    public void setFont() {
        Font menuFont = ResManager.getFont("MenuFont");
        Font shortcutKeyFont = ResManager.getFont("ShortcutKeyFont");
        Font layoutNameFont = ResManager.getFont("LayoutNameFont");

        shortKeyTitle.setFont(menuFont);
        setupLinkLabel.setBaseFont(menuFont);

        int i = 0;
        for (IQMenuItem menuItem : popupMenuItemList) {
            if (i < total) {
                menuItem = popupMenuItemList.get(i);
                menuItem.setBaseFont(layoutNameFont);
                shortKeyLabels[i].setBaseFont(shortcutKeyFont);
                layoutIconLabels[i].setBaseFont(menuFont);
                i++;
            }
        }
    }

    public void setText() {
        shortKeyTitle.setText(ResManager.getText("IQMenuBar.MutiQuote_ShortcutKeyTitle"));
        setupLinkLabel.setText(ResManager.getText("IQMenuBar.MutiQuote_SetupTitle"));

        Map<String, LayoutInfo> layoutMap = LayoutInfo.getUserLayoutInfoMap();
        LayoutInfo info = null;
        int i = 0;
        IQMenuItem menuItem = null;
        for (String key : layoutMap.keySet()) {
            if (i < total) {
                info = layoutMap.get(key);
                menuItem = popupMenuItemList.get(i);
                menuItem.setText(info.getLayoutUserName(false));
                i++;
            }
        }
    }

    class MenuListener extends MouseAdapter {
        @Override
        public void mouseEntered(MouseEvent e) {
            IQLabel lb = (IQLabel) (e.getSource());
            lb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            lb.setForeground(highlightFgColor);
        }

        @Override
        public void mouseExited(MouseEvent e) {
            IQLabel lb = (IQLabel) (e.getSource());
            lb.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
            lb.setForeground(normalFgColor);
        }

        @Override
        public void mousePressed(MouseEvent e) {
            IQLabel lb = (IQLabel) (e.getSource());
            if (Arrays.asList(layoutIconLabels).contains(lb)) {
                MutiQuotePopupMenu.this.setVisible(false);
                IQController.getInstance().userPressedMenuitem(
                                                               IQClient.MUTI_QUOTE_ID,
                                                               IQController.putOption(IQClient.MUTI_QUOTE_ID,
                                                                                      layoutIconToMenuItemMap.get(lb)
                                                                                              .getScreenOption()));
            } else if (lb == setupLinkLabel) {
                MutiQuotePopupMenu.this.setVisible(false);
                MutiQuoteScreen.getMutiQuoteSetupDialog(parent).openDialog();
            }
            lb.setForeground(normalFgColor);
        }
    }
}
