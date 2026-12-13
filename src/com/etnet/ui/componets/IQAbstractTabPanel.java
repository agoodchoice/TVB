package com.etnet.ui.componets;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Event;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.List;

import com.etnet.ui.comm.IQPanel;

public abstract class IQAbstractTabPanel extends IQPanel implements Resizable {

    /**
     * @author : David
     * @version :
     * @date ：2015-04-22 Modified by Rocky for Cursor on 2015-08-06
     */
    private static final long serialVersionUID = 1L;

    private Font baseFont;
    private Color tabSelectedColor = this.getBackground();
    private Color tabUnSelectedColor = this.getBackground();
    private Color tabSelectedTextColor = Color.red;
    private Color tabUnSelectedTextColor = Color.black;
    private Color disableTextColor = Color.LIGHT_GRAY;
    private Color disableBgColor = Color.LIGHT_GRAY;
    private Font tabSelectedTextFont;
    protected List<String> tabTitleList = new ArrayList<String>();
    protected List<Rectangle> eachTabRectangle = new ArrayList<Rectangle>();
    private ActionListener actionListener;
    private int selectedIndex = -1;
    private double align = IQAbstractTabPanel.CENTER_ALIGNMENT;
    protected List<Integer> disableIndexList = new ArrayList<Integer>();
    private Color lineColor = Color.blue;

    public IQAbstractTabPanel() {
        initTabAction();
    }

    private void handleMouseCursorOnTab(Point point) {
        for (int i = 0; i < eachTabRectangle.size(); i++) {
            if (eachTabRectangle.get(i).contains(point)) {// && !disableIndexList.contains(i)
                if (eachTabRectangle.get(i).x <= point.x) {// && selectedIndex != i
                    if (!disableIndexList.contains(i) && selectedIndex != i) {
                        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    } else {
                        setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
                    }
                }
                break;
            }
        }
    }

    private void initTabAction() {
        this.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent paramMouseEvent) {
                handleMouseCursorOnTab(paramMouseEvent.getPoint());
            }
        });

        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                handleTabSelectAction(e.getPoint(), e);
                handleMouseCursorOnTab(e.getPoint()); // Added by Rocky for mouse Cursor
            }

            @Override
            public void mouseEntered(MouseEvent paramMouseEvent) {
                handleMouseCursorOnTab(paramMouseEvent.getPoint()); // Added by Rocky for mouse Cursor
            }

            @Override
            public void mouseExited(MouseEvent paramMouseEvent) {
                setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR)); // Added by Rocky for mouse Cursor
            }
        });
    }

    protected void handleTabSelectAction(Point point, MouseEvent e) {
        for (int i = 0; i < eachTabRectangle.size(); i++) {
            if (eachTabRectangle.get(i).contains(point) && !disableIndexList.contains(i)) {
                if (eachTabRectangle.get(i).x <= point.x && selectedIndex != i) {
                    selectedIndex = i;
                    this.repaint();
                    if (actionListener != null) {
                        actionListener.actionPerformed(new ActionEvent(e.getSource(), e.getID(), "TabSelectChange"));
                    }
                    break;
                }
            }
        }
    }

    public void setDisableIndex(int... index) {
        this.disableIndexList.clear();
        for (int i = 0; i < index.length; i++) {
            this.disableIndexList.add(index[i]);
        }
        this.repaint();
    }

    public boolean isDisableIndex(int index) {
        return disableIndexList.contains(index);
    }

    @Override
    public void clearData() {
        this.tabTitleList.clear();
    }

    public void addTab(String title) {
        this.tabTitleList.add(title);
        defaultSelectedIndex();
    }

    public void addTab(List<String> titles) {
        this.tabTitleList = titles;
        defaultSelectedIndex();
    }

    private void defaultSelectedIndex() {
        if (this.tabTitleList != null && this.tabTitleList.size() > 0 && this.selectedIndex == -1) {
            for (int i = 0; i < tabTitleList.size(); i++) {
                if (!this.disableIndexList.contains(i)) {
                    this.selectedIndex = i;
                    break;
                }
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        eachTabRectangle.clear();
        this.paintTab(g);
    }

    public abstract void paintTab(Graphics g);

    public abstract void setColor();

    public abstract void setFont();

    public ActionListener getActionListener() {
        return actionListener;
    }

    public void addActionListener(ActionListener actionListener) {
        this.actionListener = actionListener;
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public Color getTabSelectedTextColor() {
        return tabSelectedTextColor;
    }

    public void setTabSelectedTextColor(Color tabSelectedTextColor) {
        this.tabSelectedTextColor = tabSelectedTextColor;
    }

    public Color getTabUnSelectedTextColor() {
        return tabUnSelectedTextColor;
    }

    public void setTabUnSelectedTextColor(Color tabUnSelectedTextColor) {
        this.tabUnSelectedTextColor = tabUnSelectedTextColor;
    }

    public void setSelectedIndex(int selectedIndex) {
        if (selectedIndex == this.getSelectedIndex() || disableIndexList.contains(selectedIndex)) {
            return;
        }
        this.selectedIndex = selectedIndex;
        this.repaint();
        if (actionListener != null) {
            actionListener.actionPerformed(new ActionEvent(this, Event.MOUSE_UP, "TabSelectChange"));
        }
    }

    public Color getTabSelectedColor() {
        return tabSelectedColor;
    }

    public void setTabSelectedColor(Color tabSelectedColor) {
        this.tabSelectedColor = tabSelectedColor;
    }

    public Color getTabUnSelectedColor() {
        return tabUnSelectedColor;
    }

    public void setTabUnSelectedColor(Color tabUnSelectedColor) {
        this.tabUnSelectedColor = tabUnSelectedColor;
    }

    public Color getDisableTextColor() {
        return disableTextColor;
    }

    public void setDisableTextColor(Color disableColor) {
        this.disableTextColor = disableColor;
    }

    public Color getDisableBgColor() {
        return disableBgColor;
    }

    public void setDisableBgColor(Color disableBgColor) {
        this.disableBgColor = disableBgColor;
    }

    public double getAlign() {
        return align;
    }

    public void setAlign(double align) {
        this.align = align;
    }

    public Font getTabSelectedTextFont() {
        return tabSelectedTextFont;
    }

    public void setTabSelectedTextFont(Font tabSelectedTextFont) {
        this.tabSelectedTextFont = tabSelectedTextFont;
    }

    public Font getBaseFont() {
        return this.baseFont;
    }

    public void setBaseFont(Font baseFont) {
        this.baseFont = baseFont;
    }

    public Color getLineColor() {
        return lineColor;
    }

    public void setLineColor(Color lineColor) {
        this.lineColor = lineColor;
    }

}
