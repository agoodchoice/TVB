package com.etnet.ui.ashare;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.text.DecimalFormat;
import java.util.HashMap;

import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel4FontFactor;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.singlequote.ExNominalLabel;

public class LimitUpLimitDownEntity extends IQPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private IQLabel4FontFactor limitUpValue;
    private IQLabel4FontFactor limitDownValue;
    private ExNominalLabel nominalValue;
    private Color priceUpColor;
    private Color priceDnColor;
    private Color unchangeColor;
    private Color valueBGColor;
    private Double upLimit;
    private Double nominal;
    private Double downLimit;
    protected boolean islimitUpOrDownCombineShow;
    private Font showFont;

    public LimitUpLimitDownEntity(Screen screen) {
        this.screen = screen;
        this.initComponent();
        this.mappingFieldToComponent();
    }

    private void initComponent() {
        nominalValue = new ExNominalLabel(false) {
            private static final long serialVersionUID = 1L;

            @Override
            public void refresh(String fieldID, Object value, boolean isSnapshot) {
                super.refresh(fieldID, value, isSnapshot);
                preprocessNominal(fieldID, value, isSnapshot);
                if (value != null) {
                    nominal = (Double) value;
                    if ((upLimit != null) && ((nominal + 0.0001) >= upLimit)) {
                        clearLimitUpDownHighlightColor();
                        limitUpValue.setBackground(priceUpColor);
                        limitUpValue.setForeground(Color.WHITE);
                        this.setUpDownLimit(true, false);
                    } else if ((downLimit != null) && (nominal <= (downLimit + 0.0001))) {
                        clearLimitUpDownHighlightColor();
                        limitDownValue.setBackground(priceDnColor);
                        limitDownValue.setForeground(Color.WHITE);
                        this.setUpDownLimit(false, true);
                    } else {
                        clearLimitUpDownHighlightColor();
                        this.setUpDownLimit(false, false);
                    }
                }
            }
        };

        limitUpValue = new IQLabel4FontFactor() {
            private static final long serialVersionUID = 1L;

            public void refresh(String fieldID, Object value, boolean isSnapshot) {
                if (value != null && fieldID.equals(ResManager.getFieldID("D_UpLimitPrice"))) {
                    preprocesslimitUp(fieldID, value, isSnapshot);
                    if (!(value instanceof Double)) {
                        return;
                    }

                    DecimalFormat df = new DecimalFormat("#0.00");
                    this.setText(df.format(value).toString());
                    upLimit = (Double) value;
                    if (upLimit != null && nominal != null && nominal.doubleValue() >= upLimit.doubleValue()) {
                        nominalValue.setUpDownLimit(true, false);
                        clearLimitUpDownHighlightColor();
                        limitUpValue.setBackground(priceUpColor);
                        limitUpValue.setForeground(Color.WHITE);
                    }
                }
            }

            @Override
            public Dimension getPreferredSize() {
                if (this.getGraphics() != null && islimitUpOrDownCombineShow) {
                    int fontSize = (int) Math.rint(showFont.getSize() * TableLayout.ratio);
                    Font font = new Font(showFont.getName(), showFont.getStyle(), fontSize);
                    int x = this.getGraphics().getFontMetrics(font).stringWidth(this.getText());
                    int y = super.getPreferredSize().height;
                    return new Dimension(x, y);
                }
                return super.getPreferredSize();
            }
        };

        limitDownValue = new IQLabel4FontFactor() {
            private static final long serialVersionUID = 1L;

            public void refresh(String fieldID, Object value, boolean isSnapshot) {
                if (value != null && fieldID.equals(ResManager.getFieldID("D_DownLimitPrice"))) {
                    preprocesslimitDown(fieldID, value, isSnapshot);
                    if (!(value instanceof Double)) {
                        return;
                    }

                    DecimalFormat df = new DecimalFormat("#0.00");
                    this.setText(df.format(value).toString());
                    downLimit = (Double) value;
                    if (downLimit != null && nominal != null && nominal <= downLimit) {
                        nominalValue.setUpDownLimit(false, true);
                        clearLimitUpDownHighlightColor();
                        limitDownValue.setBackground(priceDnColor);
                        limitDownValue.setForeground(Color.WHITE);
                    }
                }
            }
        };
    }

    public void setlimitUpOrDownCombineShow(boolean islimitUpOrDownCombineShow, Font showFont) {
        this.islimitUpOrDownCombineShow = islimitUpOrDownCombineShow;
        this.showFont = showFont;
    }

    protected void preprocesslimitDown(String fieldID, Object value, boolean isSnapshot) {
        // only offer to outer handle data
    }

    protected void preprocesslimitUp(String fieldID, Object value, boolean isSnapshot) {
        // only offer to outer handle data
    }

    protected void preprocessNominal(String fieldID, Object value, boolean isSnapshot) {
        // only offer to outer handle data
    }

    public IQLabel4FontFactor getLimitUpValue() {
        return limitUpValue;
    }

    public IQLabel4FontFactor getLimitDownValue() {
        return limitDownValue;
    }

    public ExNominalLabel getNominalValue() {
        return nominalValue;
    }

    private void clearLimitUpDownHighlightColor() {
        limitDownValue.setBackground(valueBGColor);
        limitDownValue.setForeground(unchangeColor);
        limitUpValue.setBackground(valueBGColor);
        limitUpValue.setForeground(unchangeColor);
    }

    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.clear();
        fieldToComponentMap.put(ResManager.getFieldID("nominal"), nominalValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_UpLimitPrice"), limitUpValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_DownLimitPrice"), limitDownValue);
        fieldVector.addAll(fieldToComponentMap.keySet());
    }

    @Override
    public void clearData() {
        this.clearLimitUpDownHighlightColor();
        limitUpValue.setText("");
        limitDownValue.setText("");
        this.downLimit = null;
        this.upLimit = null;
        this.nominal = null;
        this.nominalValue.clearData();
    }

    public void setColor() {
        valueBGColor = ResManager.getColor("ValueBGColor");
        priceUpColor = ResManager.getColor(StaticConst.COLOR_UP);
        priceDnColor = ResManager.getColor(StaticConst.COLOR_DOWN);
        unchangeColor = ResManager.getColor("TextColor");
    }
}
