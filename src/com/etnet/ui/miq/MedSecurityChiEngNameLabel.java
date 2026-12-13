package com.etnet.ui.miq;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;

import com.etnet.ui.ResManager;
import com.etnet.ui.componets.SecurityChiEngNameLabel;

public class MedSecurityChiEngNameLabel extends SecurityChiEngNameLabel {
    private String code = "";
    private String tcName = "";
    private String scName = "";
    private String chiName = "";
    private String enName = "";

    private Font secCodeBaseFont = new Font("", Font.BOLD, 16);
    private Font chiNameBaseFont = new Font("", Font.BOLD, 16);
    private Font engNameBaseFont = new Font("", Font.BOLD, 14);
    private Font engNameBigBaseFont = new Font("", Font.BOLD, 16);
    private int contentGap = 5;

    public MedSecurityChiEngNameLabel() {
        super();
    }

    public MedSecurityChiEngNameLabel(String string) {
        super(string);
    }

    @Override
    public void refresh(String fieldID, Object value) {
        if (fieldID.equals(ResManager.getFieldID("code"))) {
            code = value.toString();
        } else if (fieldID.equals(ResManager.getFieldID("nameEng"))) {
            enName = value.toString();
        } else if (fieldID.equals(ResManager.getFieldID("nameSChi"))) {
            scName = value.toString();
        } else if (fieldID.equals(ResManager.getFieldID("nameTChi"))) {
            tcName = value.toString();
        }

        this.repaint();
    }

    private double ratio;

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
        int leading = 0;
        int ascent = 0;
        int descent = 0;
        int h = 0;

        int strWidth = 0;
        if ((code != null) && (!code.equals(""))) {
            font = new Font(secCodeBaseFont.getName(), secCodeBaseFont.getStyle(),
                    (int) (secCodeBaseFont.getSize() * ratio));
            g.setFont(font);
            fm = g.getFontMetrics();
            leading = fm.getLeading();
            ascent = fm.getAscent();
            descent = fm.getDescent();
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
        if (ResManager.getLanguage() == ResManager.TC || ResManager.getLanguage() == ResManager.SC) {
            if ((chiName != null) && (!chiName.equals(""))) {
                font = new Font(chiNameBaseFont.getName(), chiNameBaseFont.getStyle(),
                        (int) (chiNameBaseFont.getSize() * ratio));
                g.setFont(font);
                fm = g.getFontMetrics(font);
                leading = fm.getLeading();
                ascent = fm.getAscent();
                h = fm.getHeight();

                g.setColor(this.getForeground());
                y = (this.getHeight() - h) / 2 + ascent;
                g.drawString(chiName, x, y);
                strWidth = g.getFontMetrics().stringWidth(chiName);
                return;
            }
        }

        if (strWidth > 0) {
            x = x + strWidth + contentGap;
        }

        if ((enName != null) && (!enName.equals(""))) {
            if ((chiName != null) && (!chiName.equals(""))) {
                font = new Font(engNameBaseFont.getName(), engNameBaseFont.getStyle(),
                        (int) (engNameBaseFont.getSize() * ratio));
            } else {
                font = new Font(engNameBigBaseFont.getName(), engNameBigBaseFont.getStyle(), (int) (engNameBigBaseFont
                        .getSize() * ratio));
            }

            g.setFont(font);
            fm = g.getFontMetrics();
            leading = fm.getLeading();
            ascent = fm.getAscent();
            descent = fm.getDescent();
            h = fm.getHeight();

            g.setColor(this.getForeground());
            y = (this.getHeight() - h) / 2 + ascent;
            g.drawString(enName, x, y);
        }
    }

    public void clearData() {
        this.tcName = "";
        this.scName = "";
        this.enName = "";
        this.chiName = "";
        this.enName = "";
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
}
