package com.etnet.ui.componets;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Rectangle;

import com.etnet.ui.ResManager;
import com.etnet.utilities.SwingUtil;

public class IQDividLineTabbedPane extends IQAbstractTabPanel {
    private static final long serialVersionUID = 1L;
    // private int textToDividLineGap = 10;
    private int textToDividLineGap = 8;
    private int borderGap = 10;
    private int lineHeightOffset = -8;

    @Override
    public void paintTab(Graphics g) {
        if (super.getAlign() == IQAbstractTabPanel.LEFT_ALIGNMENT) {
            this.drawAlignLeft(g);
        } else if (super.getAlign() == IQAbstractTabPanel.CENTER_ALIGNMENT) {
            this.drawAlignCenter(g);
        } else if (super.getAlign() == IQAbstractTabPanel.RIGHT_ALIGNMENT) {
            this.drawAlignRight(g);
        }
    }

    private void drawAlignRight(Graphics g) {
        int tabTotalLength = computeLength(g);
        // int beginX = this.getWidth() - tabTotalLength - this.borderGap;
        int beginX = this.getWidth() - tabTotalLength;
        drawTab(g, beginX);
    }

    private void drawAlignCenter(Graphics g) {
        int tabTotalLength = computeLength(g);
        int beginX = (int) Math.rint((this.getWidth() - tabTotalLength) / 2.0);
        drawTab(g, beginX);
    }

    private void drawAlignLeft(Graphics g) {
        int beginX = this.borderGap;
        drawTab(g, beginX);
    }

    private void drawTab(Graphics g, int beginX) {
        int currTabX = beginX;
        int fontHeight = g.getFontMetrics().getHeight();
        int tabHeight = fontHeight + this.lineHeightOffset;
        int currTabY = (int) Math.rint((this.getHeight() - tabHeight) / 2.0);
        int currTextX = currTabX + this.textToDividLineGap;
        int currTextY = (int) Math.rint((this.getHeight() - g.getFontMetrics().getHeight()) / 2.0)
                + g.getFontMetrics().getAscent();
        for (int i = 0; i < super.tabTitleList.size(); i++) {
            if (super.getSelectedIndex() == i && !super.disableIndexList.contains(i)) {
                g.setFont(getResizeFont(super.getTabSelectedTextFont()));
                g.setColor(super.getTabSelectedTextColor());
                SwingUtil.drawString(g, super.tabTitleList.get(i), currTextX, currTextY);
            } else if (super.disableIndexList.contains(i)) {
                g.setFont(super.getFont());
                g.setColor(super.getDisableTextColor());
                SwingUtil.drawString(g, super.tabTitleList.get(i), currTextX, currTextY);
            } else {
                g.setFont(super.getFont());
                g.setColor(super.getTabUnSelectedTextColor());
                SwingUtil.drawString(g, super.tabTitleList.get(i), currTextX, currTextY);
            }
            int tabWidth = getStrMaxLengthByFont(g, super.tabTitleList.get(i)) + 2 * this.textToDividLineGap;
            Rectangle tmpRectangle = new Rectangle(currTabX, currTabY, tabWidth, tabHeight);
            super.eachTabRectangle.add(tmpRectangle);
            g.setColor(super.getLineColor());
            currTabX = currTabX + tabWidth;
            if (i < super.tabTitleList.size() - 1) {
                g.drawLine(currTabX, currTabY, currTabX, currTabY + tabHeight);
            }
            currTabX = currTabX + 1;
            currTextX = currTabX + this.textToDividLineGap;
        }
    }

    private int getStrMaxLengthByFont(Graphics g, String text) {
        int notSelectedStrWidth = g.getFontMetrics(super.getFont()).stringWidth(text); // unselected tab text width
        FontMetrics fontMetrics = g.getFontMetrics(super.getTabSelectedTextFont());
        int selectedStrWidth = fontMetrics.stringWidth(text);// selected tab text width
        return Math.max(notSelectedStrWidth, selectedStrWidth);
    }

    private Font getResizeFont(Font font) {
        if (super.getBaseFont() != null && font != null) {
            double ratio = super.getFont().getSize() / Double.valueOf(super.getBaseFont().getSize());
            return new Font(font.getFamily(), font.getStyle(), (int) Math.rint(font.getSize() * ratio));
        }
        return font;
    }

    private int computeLength(Graphics g) {
        int total = 0;
        for (int i = 0; i < super.tabTitleList.size(); i++) {
            total = total + 2 * textToDividLineGap + getStrMaxLengthByFont(g, super.tabTitleList.get(i));
        }
        return total + super.tabTitleList.size() - 1;
    }
    
    // Added by Rocky in V7.8, in order to improve the layout of the combox in ETF panel. 
    public Dimension getPreferredSize(){
        // + 10 : means some gap for table layout. normally, gap = [5,10] is acceptable.
        int width = computeLength(this.getGraphics()) + 10;// this.getGraphics().getFontMetrics(font).stringWidth(this.getText());
        int height = super.getPreferredSize().height;
        return new Dimension(width,height);
    }
    
    @Override
    public void setColor() {
        super.setBackground(null);
        super.setTabSelectedTextColor(Color.black);
        super.setTabUnSelectedTextColor(ResManager.getColor("LinkWithoutSearchColor"));
        super.setLineColor(Color.blue);
    }

    @Override
    public void setFont() {

    }
}
