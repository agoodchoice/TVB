package com.etnet.ui.mainwindowbar.newsbar;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;

import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.mainwindowbar.indexbar.NominalLabel;
import com.etnet.ui.translog.Util;

public class StockPanel extends JPanel {
    IQLabel prefixLabel = new IQLabel();
    IQLabel codeLabel = new IQLabel();
    IQLabel nameLabel = new IQLabel();
    NominalLabel nominalLabel = new NominalLabel();
    NewChangeLabel changeLabel = new NewChangeLabel();
    private boolean needToCheckLengh; // if is ashare code and language is english

    public StockPanel() {
        setFont();
        setColor();
        createGUI();
    }

    public void createGUI() {
        this.setOpaque(false);
        codeLabel.setHorizontalAlignment(SwingConstants.LEFT);
        nameLabel.setHorizontalAlignment(SwingConstants.LEFT);
        nominalLabel.setNominalHorizontalAlignment(SwingConstants.CENTER);

        layoutPanel();
    }

    public void layoutPanel() {
        if (this.getFontMetrics(wordFont) != null) {
            if (prefixLabel.getText() != null) {
                prefixLabelLength = this.getFontMetrics(wordFont).stringWidth(prefixLabel.getText()) + 2;
            }
            if (code != null) {
                baseCodeLabelLength = this.getFontMetrics(numberFont).stringWidth(code) + 10;
            } else {
                baseCodeLabelLength = 40;
            }
            if (name != null) {
                if (needToCheckLengh) {
                    baseNameLabelLength = this.getFontMetrics(wordFont).stringWidth(name);
                    baseNameLabelLength = Math.min(baseNameLabelLength, 115);
                } else {
                    baseNameLabelLength = this.getFontMetrics(wordFont).stringWidth(name) + 10;
                }
            } else {
                baseNameLabelLength = 43;
            }
            if (nominal != null)
                baseNominalLabelLength = this.getFontMetrics(nominalFont).stringWidth(nominal) + 22;
            else {
                baseNominalLabelLength = 63;
            }
            if (change != null || perChange != null)
                baseChangeLabelLength = this.getFontMetrics(numberFont).stringWidth(Util.joinString(change, perChange)) + 25;
            else {
                baseChangeLabelLength = 40;
            }
        }

        baseEndSpace = panelWidth - prefixLabelLength - baseCodeLabelLength - baseNameLabelLength
                - baseNominalLabelLength - baseChangeLabelLength;

        double[][] size = {
                { baseEndSpace * 0.5 / panelWidth, prefixLabelLength / panelWidth, baseCodeLabelLength / panelWidth,
                        baseNameLabelLength / panelWidth, baseNominalLabelLength / panelWidth,
                        baseChangeLabelLength / panelWidth, baseEndSpace * 0.5 / panelWidth }, { TableLayout.FILL } };
        // double[][] size = {
        // { 5 / panelWidth, TableLayout.PREFERRED, TableLayout.PREFERRED,
        // baseNominalLabelLength / panelWidth, baseChangeLabelLength / panelWidth,
        // baseEndSpace * 0.5 / panelWidth }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(prefixLabel, "1,0");
        this.add(codeLabel, "2,0");
        this.add(nameLabel, "3,0");
        this.add(nominalLabel, "4,0");
        this.add(changeLabel, "5,0");
        // codeLabel.setOpaque(true);
        // nameLabel.setOpaque(true);
        // nominalLabel.setOpaque(true);
        // changeLabel.setOpaque(true);
        //
        // codeLabel.setBackground(Color.RED);
        // nameLabel.setBackground(Color.BLUE);
        // nominalLabel.setBackground(Color.RED);
        // changeLabel.setBackground(Color.BLUE);
    }

    public static void main(String[] args) {
        StockPanel p = new StockPanel();
        p.setOpaque(true);
        p.setBackground(Color.BLACK);
        p.setCode("00001");
        p.setName("\u4e2d\u6587\u516b\u5b57\u4e2d\u6587\u516b\u5b57");
        p.setNominal("131.234");
        p.setPerChange("-113.224%");
        p.setChange("-121.322");
        p.layoutPanel();
        Util.testPanel(p, (int) p.panelWidth, 26);
        // Collections.sort(list);
    }

    String code;
    String name;
    String nominal;
    String change;
    String perChange;

    public static double panelWidth = 359 + 3;// panelWidth=350
    public double prefixLabelLength = 0;
    public double baseCodeLabelLength = 40;// fixed,ok
    public double baseNameLabelLength = 43;// float,stringLength
    public double baseNominalLabelLength = 53;// float,length*12|
    public double baseChangeLabelLength = 40;// float,
    public double baseEndSpace = 30;// float

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = Util.getDisCode(code);
        if (StaticDataController.isAShareCode(code)) {
            prefixLabel.setText(Util.getDisplayTypeWhenAShare(this.code));
        } else {
            prefixLabel.setText("");
        }
        codeLabel.setText(this.code);
        if (ResManager.getLanguage() == ResManager.ENG) {
            needToCheckLengh = true;
        }
        layoutPanel();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        nameLabel.setText(name);
        layoutPanel();
    }

    public String getNominal() {
        return nominal;
    }

    public void setNominal(String nominal) {
        this.nominal = nominal;
        nominalLabel.setNominalStr(nominal);
        layoutPanel();
    }

    public String getChange() {
        return change;
    }

    public void setChange(String change) {
        this.change = change;
        changeLabel.setChangeStr(change);
        if (change != null && !change.equals("")) {
            nominalLabel.setChange(Double.parseDouble(change));
        }
        layoutPanel();
    }

    public String getPerChange() {
        return perChange;
    }

    public void setPerChange(String perChange) {
        this.perChange = perChange;
        changeLabel.setPerChangeStr(perChange);
        // Double perChangeValue = null;
        // if (perChange != null) {
        // perChangeValue = Double.parseDouble(perChange.substring(0, perChange.length() - 1));
        // if (perChangeValue > 0) {
        // nominalLabel.setForeground(redColor);
        // } else if (perChangeValue < 0) {
        // nominalLabel.setForeground(greenColor);
        // } else {
        // nominalLabel.setForeground(whiteColor);
        // }
        // } else {
        // nominalLabel.setForeground(whiteColor);
        // }

        layoutPanel();
    }

    Font numberFont;
    Font nominalFont;
    Font wordFont;

    public void setFont() {
        numberFont = ResManager.getFont("PriceTickerNumber");
        nominalFont = ResManager.getFont("PriceTickerNominal");
        wordFont = ResManager.getFont("PriceTickerText");
        prefixLabel.setBaseFont(wordFont);
        codeLabel.setBaseFont(numberFont);
        nameLabel.setBaseFont(wordFont);
        nominalLabel.setBaseFont(nominalFont);
        changeLabel.setBaseFont(numberFont);
    }

    Color whiteColor;
    Color redColor;
    Color greenColor;

    public void setColor() {
        whiteColor = ResManager.getColor("NewsBarScreen.PriceTickerFgColor");
        redColor = ResManager.getColor(StaticConst.COLOR_UP);
        greenColor = ResManager.getColor(StaticConst.COLOR_DOWN);
        changeLabel.setColor();
        prefixLabel.setForeground(whiteColor);
        codeLabel.setForeground(whiteColor);
        nominalLabel.setColor();
        // nominalLabel.setWhiteColor(ResManager.getColor("Index_Text"));
        nameLabel.setForeground(whiteColor);
    }

    public void clear() {
        this.setName(null);
        this.setPerChange(null);
        this.setChange(null);
        this.setNominal(null);
        this.setCode(null);
    }
}
