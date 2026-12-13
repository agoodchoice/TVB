package com.etnet.ui.menubar;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JMenuItem;

import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;

public class IQTextMenuItem extends JMenuItem {

    private IQMenuItem iqMenuitem;
    private IQLabel emptyLable = new IQLabel("");

    private boolean isPopup = false;
    private boolean isSelected = false;

    void setPopupMenu(IQPopupMenu popupMenu) {
        this.iqMenuitem.setPopupMenu(popupMenu);
    }

    public void setlayout() {
        this.setLayout(new TableLayout(new double[][] { { 5, TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(emptyLable, "0,0");
    }

    public IQTextMenuItem(String name) {
        super(name);
    }

    public IQTextMenuItem(IQMenuItem iqMenuitem) {
        this.setBorder(BorderFactory.createEmptyBorder());
        this.iqMenuitem = iqMenuitem;
        this.setLayout(new TableLayout(new double[][] { { 5, TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(iqMenuitem, "1,0");

        this.add(emptyLable, "0,0");

        // iqMenuitem.setOpaque(true);
        // iqMenuitem.setBackground(new Color(10,50,95));
        //        
        // emptyLable.setOpaque(true);
        // emptyLable.setBackground(new Color(10,50,95));
        //
        // this.setBgColor(new Color(10, 50, 95));

        emptyLable.addMouseListener(new MouseAdapter() {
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

    public void setPopup(boolean isPopup) {
        this.isPopup = isPopup;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean isSelected) {
        this.isSelected = isSelected;
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();

        d.width = Math.max(d.width, (int) (150 * info.clearthought.layout.TableLayout.ratio));
        d.height = Math.max(d.height, (int) (23 * info.clearthought.layout.TableLayout.ratio));
        return d;
    }

    public void setBgColor(Color bgColor) {

        // IQPopupMenu.bgColor = bgColor;
        iqMenuitem.setOpaque(true);
        iqMenuitem.setBackground(bgColor);

        emptyLable.setOpaque(true);
        emptyLable.setBackground(bgColor);

        // set left border line dynamically by Setup change color
        if (ResManager.getColor() == ResManager.DARK_COLOR_STYLE) {
            this.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Color.WHITE));
        } else if (ResManager.getColor() == ResManager.SOFT_COLOR_STYLE) {
            this.setBorder(BorderFactory.createMatteBorder(0, 2, 0, 0, Color.DARK_GRAY));
        } else {
            this.setBorder(BorderFactory.createMatteBorder(0, 3, 0, 0, Color.BLACK));
        }
    }

}
