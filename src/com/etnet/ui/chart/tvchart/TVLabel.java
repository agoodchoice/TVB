package com.etnet.ui.chart.tvchart;

import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.chart.commchart.panel.ResizeInterface;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.translog.Util;
import com.etnet.utilities.SwingUtil;

public class TVLabel extends IQLabel implements ResizeInterface {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private int gap = 5;
    private Font numFont;
    private Font chiFont;
    private double ratio = 1;

    @Override
    protected synchronized void paintComponent(Graphics g) {
        if (numFont == null || this.getText().trim().equals("")) {
            super.paintComponent(g);
            return;
        }
        if(super.isOpaque()){
            g.setColor(super.getBackground());
            g.fillRect(0, 0, this.getWidth(), this.getHeight());
        }
        g.setColor(this.getForeground());
        String text = this.getText();
        int totalWidth = 0;
        Font newChiFont = null;
        if (Util.validateCode(text.trim()) && StaticDataController.isAShareCode(text.trim())) {
            newChiFont = new Font(chiFont.getFamily(), chiFont.getStyle(), (int) (chiFont.getSize() * ratio));
            totalWidth = caculateWidth(g, Util.getDisplayTypeWhenAShare(text.trim()), newChiFont);
            totalWidth = totalWidth + gap;
        }

        Font newNumFont = new Font(numFont.getFamily(), numFont.getStyle(), (int) (numFont.getSize() * ratio));
        totalWidth = totalWidth + caculateWidth(g, text, newNumFont);
        int x = 0;
        if (totalWidth < this.getWidth()) {
            x = getXByAlignment(totalWidth);
        } else {
            text = text.substring(0, 2) + "...";
        }

        Graphics2D g2d = (Graphics2D) g;
        int y = 0;
        if (Util.validateCode(text.trim()) && StaticDataController.isAShareCode(text.trim())) {
            y = getYByFont(g, newChiFont);
            g2d.setFont(newChiFont);
            SwingUtil.drawString(g2d, Util.getDisplayTypeWhenAShare(text.trim()), x, y);
            x = x + g2d.getFontMetrics().stringWidth(Util.getDisplayTypeWhenAShare(text.trim())) + gap;
        }
        y = getYByFont(g, newNumFont);
        g2d.setFont(newNumFont);
        SwingUtil.drawString(g2d, text, x, y);
    }

    private int getYByFont(Graphics g, Font font) {
        int compHeight = this.getHeight();
        int fontHeight = g.getFontMetrics(font).getHeight();
        int y = (compHeight - fontHeight) / 2 + g.getFontMetrics(font).getAscent();
        return y;
    }

    private int caculateWidth(Graphics g, String text, Font font) {
        return g.getFontMetrics(font).stringWidth(text);
    }

    private int getXByAlignment(int totalWidth) {
        if (this.getHorizontalAlignment() == IQLabel.LEFT) {
            return 0;
        } else if (this.getHorizontalAlignment() == IQLabel.CENTER) {
            return (this.getWidth() - totalWidth) / 2;
        } else if (this.getHorizontalAlignment() == IQLabel.RIGHT) {
            return (this.getWidth() - totalWidth);
        }
        return 0;
    }

    public void setCodeTypeFont(Font chiFont) {
        this.chiFont = chiFont;
    }

    public void setTextFont(Font numFont) {
        this.numFont = numFont;
        this.repaint();
    }

    public void setRatio(double ratio, double ratio2, double ratio3) {
        this.ratio = ratio;
    }
}
