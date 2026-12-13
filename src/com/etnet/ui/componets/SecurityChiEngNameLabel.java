package com.etnet.ui.componets;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import com.etnet.ui.ResManager;
import com.etnet.ui.translog.Util;

public class SecurityChiEngNameLabel extends IQLabel {
    private String code = "";
    private String tcName = "";
    private String scName = "";
    private String chiName = "";
    private String enName = "";
    private String eventKey = "";

    private Font secCodeBaseFont = new Font("", Font.BOLD, 16);
    private Font chiNameBaseFont = new Font("", Font.BOLD, 16);
    private Font engNameBaseFont = new Font("", Font.BOLD, 14);
    private Font engNameBigBaseFont = new Font("", Font.BOLD, 16);
    private int contentGap = 10;

    private boolean isShowAll = true;

    public SecurityChiEngNameLabel() {
        super();
    }

    public SecurityChiEngNameLabel(String string) {
        super(string);
    }

    @Override
    public void refresh(String fieldID, Object value) {
        if (fieldID.equals(ResManager.getFieldID("code"))) {
            code = Util.getDisCode(value.toString());
        } else if (fieldID.equals(ResManager.getFieldID("nameEng"))) {
            enName = value.toString();
        } else if (fieldID.equals(ResManager.getFieldID("nameSChi"))) {
            scName = value.toString();
        } else if (fieldID.equals(ResManager.getFieldID("nameTChi"))) {
            tcName = value.toString();
        } else if (fieldID.equals(ResManager.getFieldID("prefixGBName"))) {
            eventKey = value.toString();
        }

        this.repaint();
    }

    private double ratio = 1;
    private String codeHeaderType;
    private Font codeTypeFont;
    private int typeGap = 6;
    private String lastStr;
    private Font lastStrFont;

    public void setRatio(double ratio) {
        this.ratio = ratio;
    }

    protected double getRatio() {
        // return TableLayout.ratio;
        return ratio;
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (ResManager.getLanguage() == ResManager.TC) {
            this.chiName = tcName;
        } else if (ResManager.getLanguage() == ResManager.SC) {
            this.chiName = scName;
        } else if (ResManager.getLanguage() == ResManager.ENG) {
            this.chiName = tcName;
        }

        int x = 0;
        int y = 0;
        double ratio = getRatio();

        if (this.isOpaque()) {
            g.setColor(this.getBackground());
            g.fillRect(0, 0, this.getWidth(), this.getHeight());
        }

        Font font = null;
        FontMetrics fm = null;
        int ascent = 0;
        int h = 0;
        if (codeTypeFont != null) {
            codeHeaderType = Util.getDisplayTypeWhenAShare(code);
            if (codeHeaderType != null) {
                font = new Font(codeTypeFont.getName(), codeTypeFont.getStyle(), (int) (codeTypeFont.getSize() * ratio));
                g.setFont(font);
                fm = g.getFontMetrics();
                ascent = fm.getAscent();
                h = fm.getHeight();
                y = (this.getHeight() - h) / 2 + ascent;
                g.setColor(this.getForeground());
                g.drawString(codeHeaderType, x, y);
                x = x + fm.stringWidth(codeHeaderType) + typeGap;
            }
        }

        int strWidth = 0;
        if ((code != null) && (!code.equals(""))) {
            font = new Font(secCodeBaseFont.getName(), secCodeBaseFont.getStyle(),
                    (int) (secCodeBaseFont.getSize() * ratio));
            g.setFont(font);
            fm = g.getFontMetrics();
            ascent = fm.getAscent();
            h = fm.getHeight();

            g.setColor(this.getForeground());
            y = (this.getHeight() - h) / 2 + ascent;
            g.drawString(code, x, y);
            strWidth = g.getFontMetrics().stringWidth(code);
        }

        if (strWidth > 0) {
            x = (int) (x + strWidth + Math.ceil(contentGap * ratio));
        }

        strWidth = 0;
        if (isShowAll || ResManager.getLanguage() == ResManager.TC || ResManager.getLanguage() == ResManager.SC) {
            if ((chiName != null) && (!chiName.equals(""))) {
                font = new Font(chiNameBaseFont.getName(), chiNameBaseFont.getStyle(),
                        (int) (chiNameBaseFont.getSize() * ratio));
                g.setFont(font);
                fm = g.getFontMetrics(font);
                ascent = fm.getAscent();
                h = fm.getHeight();

                g.setColor(this.getForeground());
                y = (this.getHeight() - h) / 2 + ascent;
                String tempName = "";
                if (!eventKey.equals("")) {
                    tempName = eventKey + "" + chiName;
                } else {
                    tempName = chiName;
                }
                g.drawString(tempName, x, y);
                strWidth = g.getFontMetrics().stringWidth(tempName);
            }
        }

        if (strWidth > 0) {
            x = x + strWidth + contentGap;
            strWidth = 0;
        }
        if (isShowAll || ResManager.getLanguage() == ResManager.ENG || this.chiName.equals("")) {
            if ((enName != null) && (!enName.equals(""))) {
                if ((chiName != null) && (!chiName.equals(""))) {
                    font = new Font(engNameBaseFont.getName(), engNameBaseFont.getStyle(), (int) (engNameBaseFont
                            .getSize() * ratio));
                } else {
                    font = new Font(engNameBigBaseFont.getName(), engNameBigBaseFont.getStyle(),
                            (int) (engNameBigBaseFont.getSize() * ratio));
                }

                g.setFont(font);
                fm = g.getFontMetrics();
                ascent = fm.getAscent();
                h = fm.getHeight();

                g.setColor(this.getForeground());
                y = (this.getHeight() - h) / 2 + ascent;
                String tempName = enName;
                if (ResManager.getLanguage() == ResManager.ENG && !isShowAll) {
                    tempName = eventKey + " " + enName;
                }
                g.drawString(tempName, x, y);
                strWidth = g.getFontMetrics().stringWidth(tempName);
            }
        }
        if (strWidth > 0) {
            x = x + strWidth + contentGap;
        }

        if (lastStr != null && !lastStr.equals("") && lastStrFont != null && lastStrFont.getSize() > 0) {
            font = new Font(lastStrFont.getName(), lastStrFont.getStyle(), (int) (lastStrFont.getSize() * ratio));
            Graphics2D g2d = (Graphics2D) g;
            g2d.setFont(font);
            fm = g2d.getFontMetrics();
            ascent = fm.getAscent();
            h = fm.getHeight();

            g2d.setColor(this.getForeground());
            y = (this.getHeight() - h) / 2 + ascent;
            if (ResManager.getLanguage() == ResManager.ENG) {
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.drawString(lastStr, x, y);
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            } else {
                g2d.drawString(lastStr, x, y);
            }

        }
    }

    /**
     * @param lastStr
     *            the lastStr to set
     */
    public void setLastStr(String lastStr) {
        this.lastStr = lastStr;
        this.repaint();
    }

    /**
     * @param lastStrFont
     *            the lastStrFont to set
     */
    public void setLastStrFont(Font lastStrFont) {
        this.lastStrFont = lastStrFont;
    }

    public void clearData() {
        this.tcName = "";
        this.scName = "";
        this.enName = "";
        this.chiName = "";
        this.enName = "";
        this.eventKey = "";
        this.lastStr = "";
        this.repaint();
    }

    public Font getSecCodeBaseFont() {
        return secCodeBaseFont;
    }

    public void setSecCodeBaseFont(Font secCodeBaseFont) {
        this.secCodeBaseFont = secCodeBaseFont;
    }

    public Font getChiNameBaseFont() {
        return chiNameBaseFont;
    }

    public void setChiNameBaseFont(Font chiNameBaseFont) {
        this.chiNameBaseFont = chiNameBaseFont;
    }

    public Font getEngNameBaseFont() {
        return engNameBaseFont;
    }

    public void setEngNameBaseFont(Font engNameBaseFont) {
        this.engNameBaseFont = engNameBaseFont;
    }

    public Font getEngNameBigBaseFont() {
        return engNameBigBaseFont;
    }

    public void setEngNameBigBaseFont(Font engNameBigBaseFont) {
        this.engNameBigBaseFont = engNameBigBaseFont;
    }

    public int getContentGap() {
        return contentGap;
    }

    public void setContentGap(int contentGap) {
        this.contentGap = contentGap;
    }

    public boolean isShowAll() {
        return isShowAll;
    }

    public void setShowAll(boolean isShowAll) {
        this.isShowAll = isShowAll;
    }

    public void setCodeHeaderTypeFont(Font codeTypeFont) {
        this.codeTypeFont = codeTypeFont;
    }
}
