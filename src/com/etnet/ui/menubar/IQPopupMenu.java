package com.etnet.ui.menubar;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JPopupMenu;

import com.etnet.ui.ResManager;

public class IQPopupMenu extends JPopupMenu {
    public static Color bgColor = Color.BLUE;
    private int pos = 1;
    private int totalMenuNum = 0;
    private TableLayout layout;
    // protected List<IQMenuItem> menuItemList = new ArrayList<IQMenuItem>();

    protected List<Component> menuItemList = new ArrayList<Component>();

    public void processMouseEvent(MouseEvent event) {
        super.processMouseEvent(event);
    }

    public void show(Component invoker, int x, int y) {
        this.revalidate();
        this.doLayout();
        super.show(invoker, x, y);
    }

    public IQPopupMenu(int totalMenuNum) {
        super();
        this.totalMenuNum = totalMenuNum;
        layout = new TableLayout(new double[][] { { 5, TableLayout.FILL, 20 }, getTableLayoutRowSize(totalMenuNum) });
        this.setLayout(layout);
        this.setBorder(BorderFactory.createEmptyBorder());
        this.setBackground(bgColor);
    }

    private double[] getTableLayoutRowSize(int totalMenuNum) {
        double[] rowSize = null;
        if (totalMenuNum >= 1) {
            int len = 0;
            if (totalMenuNum == 1) {
                len = 3;
            } else {
                len = 2 + totalMenuNum * 2 - 1;
            }
            // System.out.println("[layout] row = " + len);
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

    public void addMenu(IQTextMenu menuItem) {
        if (menuItem != null) {
            if (pos < layout.getNumRow()) {
                // System.out.println("pos = " + pos);
                this.add(menuItem, "0, " + pos + ",2," + pos);
                pos = pos + 2;
                menuItem.setPopupMenu(this);
                // menuItem.getMenuitem().setPopupMenu(this);
                menuItemList.add(menuItem.getMenuitem());
            }
        }
    }

    public void addMenu(IQMenuItem menuItem) {
        if (menuItem != null) {
            if (pos < layout.getNumRow()) {
                // System.out.println("pos = " + pos);
                this.add(menuItem, "1, " + pos);
                pos = pos + 2;

                menuItem.setPopupMenu(this);
                menuItemList.add(menuItem);
            }
        }
    }

    public IQPopupMenu(String label) {
        super(label);
        // TODO Auto-generated constructor stub
    }

    public IQPopupMenu() {
        this.setBorder(BorderFactory.createEmptyBorder());
        this.setBackground(bgColor);
    }

    public void setColor() {
        Color popupMenuBgColor = ResManager.getColor("IQMenuBar.PopupMenBgColor");
        this.setOpaque(true);
        this.setBackground(popupMenuBgColor);

        for (int i = 0; i < menuItemList.size(); i++) {
            Component comp = menuItemList.get(i);
            if (comp instanceof IQTextMenu) {
                IQTextMenu menu = (IQTextMenu) comp;
                menu.setBgColor(popupMenuBgColor);
                menu.setBackground(popupMenuBgColor);
            } else if (comp instanceof IQTextMenuItem) {
                IQTextMenuItem menuItem = (IQTextMenuItem) comp;
                menuItem.setBgColor(popupMenuBgColor);
            } else if (comp instanceof IQMenuItem) {
                IQMenuItem item = (IQMenuItem) comp;
                item.setBackground(popupMenuBgColor);
                if (item.getParent() instanceof IQTextMenu) {
                    IQTextMenu menu = (IQTextMenu) item.getParent();
                    menu.setBgColor(popupMenuBgColor);
                }
            }
        }
        // normalFgColor = Color.WHITE;
        // // mouseOverFgColor = ResManager.getColor("BullTurnoverBGColor");
        // mouseOverFgColor = Color.YELLOW;
        //
        // if ((menuVector != null) && (menuVector.size() > 0))
        // {
        // Object obj = null;
        // IQMenu menu = null;
        // Color fgColor = normalFgColor;
        // for (int i = 0; i < menuVector.size(); i++)
        // {
        // obj = menuVector.get(i);
        // if (obj instanceof IQMenu)
        // {
        // menu = (IQMenu) obj;
        // fgColor = (obj == menuListener.getCurrSelectedMenu()) ? selectedFgColor : normalFgColor;
        // // fgColor = (!menu.isEnabled())? Color.LIGHT_GRAY: fgColor;
        // menu.setForeground(fgColor);
        // }
        // }
        // }
    }

    public void setFont() {
        // if ((menuVector != null) && (menuVector.size() > 0))
        // {
        // Object obj = null;
        // IQMenu menu = null;
        // for (int i = 0; i < menuVector.size(); i++)
        // {
        // obj = menuVector.get(i);
        // if (obj instanceof IQMenu)
        // {
        // menu = (IQMenu) obj;
        // menu.setFont(menuFont);
        // }
        // }
        // }
    }

    public void setText() {
    }

    public static Color getBgColor() {
        return bgColor;
    }

    public static void setBgColor(Color bgColor) {
        IQPopupMenu.bgColor = bgColor;
    }

    public void setParentMenu(IQMenu menu) {
        if ((menuItemList != null) && (menuItemList.size() > 0)) {
            for (int i = 0; i < menuItemList.size(); i++) {
                Component comp = menuItemList.get(i);
                if (comp instanceof IQMenuItem) {
                    IQMenuItem menuItem = (IQMenuItem) comp;
                    menuItem.setParentMenu(menu);
                }
            }
        }

    }

    public void configHighlightMenu(Map<Integer, IQMenu> highlightMenuMap) {
        if (highlightMenuMap != null) {
            if ((menuItemList != null) && (menuItemList.size() > 0)) {
                for (int i = 0; i < menuItemList.size(); i++) {
                    Component comp = menuItemList.get(i);
                    if (comp instanceof IQMenuItem) {
                        IQMenuItem menuItem = (IQMenuItem) comp;
                        highlightMenuMap.put(menuItem.getFuncViewID(), menuItem.getParentMenu());
                    } else if (comp instanceof IQTextMenu) {
                        IQTextMenu textMenu = (IQTextMenu) comp;
                        highlightMenuMap.put(textMenu.getMenuitem().getFuncViewID(), textMenu.getMenuitem()
                                .getParentMenu());
                    }
                }
            }
        }

    }
}
