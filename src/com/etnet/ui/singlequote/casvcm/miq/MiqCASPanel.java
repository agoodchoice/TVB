package com.etnet.ui.singlequote.casvcm.miq;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;

import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;
import com.etnet.ui.singlequote.casvcm.CASPanel;
import com.etnet.ui.translog.Util;

public class MiqCASPanel extends CASPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    public MiqCASPanel(Screen screen) {
        super(screen);
    }

    @Override
    protected void initComponents() {
        super.initComponents();
        referPriceValue_CAS = new IQLabel() {
            private static final long serialVersionUID = 1L;

            @Override
            public void refresh(String fieldID, Object value) {
                if (isNeedSpecialHandleValue(this, value)) {
                    return;
                }
                super.refresh(fieldID, value);
            }
        };
        
        priceUpperValue_CAS = new IQLabel() {
            private static final long serialVersionUID = 1L;

            @Override
            public void refresh(String fieldID, Object value) {
                if (isNeedSpecialHandleValue(this, value)) {
                    return;
                }
                super.refresh(fieldID, value);
            }
        };
        
        priceLowerValue_CAS = new IQLabel() {
            private static final long serialVersionUID = 1L;

            @Override
            public void refresh(String fieldID, Object value) {
                if (isNeedSpecialHandleValue(this, value)) {
                    return;
                }
                super.refresh(fieldID, value);
            }
        };
        
        this.referPriceValue_CAS.setHorizontalAlignment(IQLabel.RIGHT);
        this.priceUpperValue_CAS.setHorizontalAlignment(IQLabel.RIGHT);
        this.priceLowerValue_CAS.setHorizontalAlignment(IQLabel.RIGHT);

        Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        this.referPriceValue_CAS.setFormatter(formatter);
        this.priceUpperValue_CAS.setFormatter(formatter);
        this.priceLowerValue_CAS.setFormatter(formatter);
    }

    @Override
    protected void createGUI() {
    	super.createGUI();
//        int gap = 3;
//        this.setLayout(new TableLayout(new double[][] { { gap, TableLayout.FILL, gap }, { 0.26, TableLayout.FILL } }));
//        //header
//        titlePanel_CAS.setLayout(new TableLayout(new double[][] { { gap, TableLayout.FILL }, { TableLayout.FILL } }));
//        titlePanel_CAS.add(titleLabel_CAS, "1,0");
//
//        panel_CAS.setOpaque(false);
//        panel_CAS.setLayout(new TableLayout(new double[][] { { 0.26, 0.24, 0.01, 0.20, TableLayout.FILL },
//                { 1d / 3, 1d / 3, TableLayout.FILL } }));
//        //left
//        panel_CAS.add(referPriceName_CAS, "0,0");
//        panel_CAS.add(referPriceValue_CAS, "1,0");
//        panel_CAS.add(priceUpperName_CAS, "0,1");
//        panel_CAS.add(priceUpperValue_CAS, "1,1");
//        panel_CAS.add(priceLowerName_CAS, "0,2");
//        panel_CAS.add(priceLowerValue_CAS, "1,2");
//
//        //right
////        fieldsPanel.add(notBalanceTitle, "3,0,4,0");
////        fieldsPanel.add(directionName, "3,1");
////        fieldsPanel.add(directionValue, "4,1");
////        fieldsPanel.add(countName, "3,2");
////        fieldsPanel.add(countValue, "4,2");
////
////        this.add(titlePanel_CAS_POS, "0,0,2,0");
//        this.add(panel_CAS, "1,1");
    }

    @Override
    public void setNameLabeBackground(Color color) {
        // miq not need to set name color
    }

    protected boolean isNeedSpecialHandleValue(IQLabel label, Object value) {
        if (value != null) {
            if (value instanceof Double) {
                if (((Double) value) >= 1000) {
                    label.setText(Util.highAccuracyFormat((Double) value, 2));
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void setColor() {
        super.setColor();
        this.titleLabel_CAS.setForeground(ResManager.getColor("TitleTextColor"));
        this.titlePanel_CAS.setBackground(ResManager.getColor("MeqSingleQuoteCASVCMTabBorderColor"));

        titlePanel_POS.setOpaque(true);
        titlePanel_POS.setBackground(ResManager.getColor("MeqSingleQuoteCASVCMTabBorderColor"));
        
        
        this.titleLabel_POS.setForeground(ResManager.getColor("TitleTextColor"));
        this.titleLabel_POS.setBackground(ResManager.getColor("MeqSingleQuoteCASVCMTabBorderColor"));
        //this.titleLabel_POS.setBackground(Color.RED);
       // this.notBalanceTitle.setBackground(ResManager.getColor("FururesScreen.Header_BG"));
    }

    @Override
    public void setText() {
        super.setText();
        this.titleLabel_CAS.setText(ResManager.getText("SingleQuoteScreen.CASTitleText"));
        this.titleLabel_POS.setText(ResManager.getText("SingleQuoteScreen.CASTitleText"));
        
        this.referPriceName_CAS.setText(ResManager.getText("MedSingleQuoteScreen.CASVCMReferPrice"));
        this.priceUpperName_CAS.setText(ResManager.getText("MedSingleQuoteScreen.CASVCMUpperLimit"));
        this.priceLowerName_CAS.setText(ResManager.getText("MedSingleQuoteScreen.CASVCMLowerLimit"));
    }

    @Override
    public void setFont() {

        Font titleFont = ResManager.getFont("TitleBarSmallFont");
        titleLabel_CAS.setBaseFont(titleFont);
        
        Font nameFont = ResManager.getFont("MedSingleQuoteScreen.FieldNameFont");
        Font valueFont = ResManager.getFont("MedSingleQuoteScreen.FieldValueFont");
        
        super.setFont(nameFont, valueFont, ResManager.getFont("MiqCASDirectionValueFont"));
    }

}
