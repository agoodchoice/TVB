package com.etnet.ui.menubar;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicMenuUI;

import com.etnet.client.IQClient;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;

class MyBasicMenuUI extends BasicMenuUI {
}

public class IQTextMenu extends JMenu {
    // BasicMenuUI
    private static ImageIcon doubleArrowIcon = ResManager.getIcon(StaticConst.ICON_SUB_MENU_DOUBLE_ARROW);
    public static IQTextMenu showingPopupMenu = null;
    private IQMenuItem iqMenuitem;

    private IQLabel emptyLableOnLeft = new IQLabel("");
    private IQLabel spaceLableInMiddle = new IQLabel("  ");

    private boolean clickable = true; // default(true): process Mouse press event

    private boolean hasSubMenu = false;// If it has sub menu, there will be different layout

    void setPopupMenu(IQPopupMenu popupMenu) {
        this.getMenuitem().setPopupMenu(popupMenu);
        for (int pos = 0; pos < getItemCount(); pos++) {
            JMenuItem item = getItem(pos);
            if (item instanceof IQTextMenuItem) {
                IQTextMenuItem subMenu = (IQTextMenuItem) item;
                subMenu.setPopupMenu(popupMenu);
            }
        }
    }

    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();

        d.width = Math.max(d.width, (int) (150 * info.clearthought.layout.TableLayout.ratio));

        d.height = Math.max(d.height, (int) (20 * info.clearthought.layout.TableLayout.ratio));

        if (ResManager.getLanguage() == ResManager.ENG) {
            d.width = Math.max(d.width, (int) (200 * info.clearthought.layout.TableLayout.ratio));
        }

        // System.err.println("d.width=" + d.width +"\t d.height=" + d.height);

        return d;
    }

    public IQTextMenu(String text, Integer funcViewID, Object screenOption, Icon subMenuIcon,
            String noAccessRightMessage) {
        // boolean clickable = false;
        // boolean hasSubMenu = false;
        this(text, funcViewID, screenOption, subMenuIcon, noAccessRightMessage, false, false);
        // this.hasSubMenu = hasSubMenu;
    }

    public IQTextMenu(String text, Integer funcViewID, Object screenOption, Icon subMenuIcon,
            String noAccessRightMessage, boolean clickable) {
        this(text, funcViewID, screenOption, subMenuIcon, noAccessRightMessage);
        this.clickable = clickable;

        // System.err.println("----IQTextMenu.this.clickable=" + IQTextMenu.this.clickable + "\t text=" + text);

    }

    public IQTextMenu(String text, Integer funcViewID, Object screenOption, Icon subMenuIcon,
            String noAccessRightMessage, boolean clickable, boolean hasSubMenu) {
        this.clickable = clickable;
        this.hasSubMenu = hasSubMenu;

        this.iqMenuitem = new IQMenuItem(text) {
            public void processMouseEvent(MouseEvent event) {
                IQTextMenu.this.processMouseEvent(event);
                if (event.getID() == event.MOUSE_ENTERED) {
                    super.processMouseEvent(event);
                } else if (event.getID() == event.MOUSE_EXITED) {
                    super.processMouseEvent(event);
                } else if (event.getID() == event.MOUSE_PRESSED) {
                    // Disable this event,because there is mouse enter event to ensure the sub-popup menu to come out.
                    // System.err.println("IQTextMenu.this.clickable=" + IQTextMenu.this.clickable);
                    if (IQTextMenu.this.clickable) {
                        super.processMouseEvent(event);
                    }
                }
            }
        };

        this.iqMenuitem.setName(text);

        this.iqMenuitem.setIcon(subMenuIcon);
        spaceLableInMiddle.setIcon(subMenuIcon);
        spaceLableInMiddle.setHorizontalTextPosition(SwingConstants.LEFT);

        this.iqMenuitem.setVerticalAlignment(SwingConstants.CENTER);
        this.spaceLableInMiddle.setVerticalAlignment(SwingConstants.CENTER);

        this.iqMenuitem.setFuncViewID(funcViewID);
        this.iqMenuitem.setScreenOption(screenOption);

        if (!IQClient.getInstance().getAccessRightController().isPermitted(funcViewID)) {
            this.iqMenuitem.setEnabled(false);
            this.iqMenuitem.setForeground(Color.LIGHT_GRAY);
            this.iqMenuitem.setToolTipText(noAccessRightMessage);
        }

        this.setBorder(BorderFactory.createEmptyBorder());

        this.setLayout(new TableLayout(new double[][] { { 5, TableLayout.FILL }, { TableLayout.FILL } }));

        /*
         * this.add(iqMenuitem, "1,0"); this.add(emptyLable, "0,0"); emptyLable.setOpaque(true);
         * emptyLable.setBackground(new Color(10, 50, 95));
         */

        this.setLayout(new TableLayout(new double[][] { { 5, TableLayout.PREFERRED, TableLayout.FILL },
                { TableLayout.FILL } }));

        this.add(emptyLableOnLeft, "0,0");

        // System.err.println("this.hasSubMenu=" + this.hasSubMenu + "\t this.text" + this.iqMenuitem.getText());
        // System.err.println("this.hasSubMenu=" + this.);

        if (this.hasSubMenu) {
            this.add(iqMenuitem, "1,0");
            this.add(spaceLableInMiddle, "2,0");
        } else {
            this.add(iqMenuitem, "1,0,2,0");
        }

        this.iqMenuitem.setOpaque(true);
        // this.iqMenuitem.setBackground(new Color(10, 50, 95));

        this.spaceLableInMiddle.setOpaque(true);
        // this.spaceLableInMiddle.setBackground(new Color(10, 50, 95));
        this.spaceLableInMiddle.setIcon(doubleArrowIcon);

        IQTextMenu.this.getPopupMenu().setBorder(BorderFactory.createEmptyBorder());

        // Disable mouse event for blank place in the menuItme.
        emptyLableOnLeft.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
            }

            @Override
            public void mouseEntered(MouseEvent e) {
            }

            @Override
            public void mouseExited(MouseEvent e) {
            }
        });

    }

    public IQTextMenu(IQMenuItem iqMenuitem) {
        // super();

        this.setBorder(BorderFactory.createEmptyBorder());
        this.iqMenuitem = iqMenuitem;
        this.setLayout(new TableLayout(new double[][] { { 5, TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(iqMenuitem, "1,0");

        this.add(emptyLableOnLeft, "0,0");

        emptyLableOnLeft.setOpaque(true);

        emptyLableOnLeft.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
            }

            @Override
            public void mouseEntered(MouseEvent e) {
            }

            @Override
            public void mouseExited(MouseEvent e) {
            }
        });

        this.iqMenuitem.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                IQTextMenu.this.setMenuLocation(IQTextMenu.this.getWidth(), 0);

                if (IQTextMenu.this.isPopupMenuVisible()) {
                    IQTextMenu.this.setPopupMenuVisible(false);
                } else {
                    IQTextMenu.this.setPopupMenuVisible(true);
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {

            }

            @Override
            public void mouseExited(MouseEvent e) {

            }
        });
    }

    public IQMenuItem getMenuitem() {
        return this.iqMenuitem;
    }

    public void setBgColor(Color bgColor) {
        this.getPopupMenu().setOpaque(true);
        this.emptyLableOnLeft.setOpaque(true);
        this.iqMenuitem.setOpaque(true);

        this.emptyLableOnLeft.setBackground(bgColor);
        this.iqMenuitem.setBackground(bgColor);
        this.getPopupMenu().setBackground(bgColor);

        this.spaceLableInMiddle.setBackground(bgColor);
        this.spaceLableInMiddle.setOpaque(true);

        IQTextMenu.this.getPopupMenu().setBorder(BorderFactory.createEmptyBorder());

        for (int pos = 0; pos < getItemCount(); pos++) {
            JMenuItem item = getItem(pos);
            if (item instanceof IQTextMenuItem) {
                IQTextMenuItem subMenu = (IQTextMenuItem) item;
                subMenu.setBgColor(bgColor);
            }
        }

        if (!this.iqMenuitem.isEnabled()) {
            this.setDisableForeground();
        }
    }

    public boolean isHasSubMenu() {
        return hasSubMenu;
    }

    public void setDisableForeground() {
        if (this.spaceLableInMiddle != null) {
            this.spaceLableInMiddle.setEnabled(false);
        }
    }
}
