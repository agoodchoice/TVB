package com.etnet.ui.singlequote.casvcm.miq;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.JPanel;
import javax.swing.JTable;

import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.singlequote.casvcm.VCMPanel;
import com.etnet.ui.translog.Util;

public class MiqVCMPanel extends VCMPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    public MiqVCMPanel(Screen screen) {
        super(screen);
    }

    @Override
    protected void createGUI() {
    	super.createGUI();
        JPanel headerPanel = createHeader();
//        amPanel = createAMOrPMPanel(this.amComponents);
//        pmPanel = createAMOrPMPanel(this.pmComponents);
        
        this.removeAll();
        
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { 0.12, TableLayout.FILL } }));
        this.add(headerPanel, "0,0");
        
        //this.add(headerPanel, "0,0");
        this.add(scrollPane, "0,1");

//        this.add(amPanel, "0,1");
//        this.add(pmPanel, "0,2");
    }
    
    @Override
    protected void setTableColumnWidth() {

    	super.setTableColumnWidth();
//    	vcmTable.setRatio(TableLayout.ratio);
//    	vcmTable.setNeedAutoResize(true);
//    	vcmTable.setBaseRowHeight(19);
//    	vcmTable.setBaseHeaderHeight(22);
//    	vcmTable.setShowGrid(false);
//    	vcmTable.setIntercellSpacing(new Dimension(0, 0));
//    	vcmTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
//    	vcmTable.setRowSelectionAllowed(true);


        //super.vcmTable.setBaseColWidth(new int[] { 127, 67, 64});
    	// super.vcmTable.setBaseColWidth(new int[] { 109, 47, 102});
    	Util.setColumnWidth(vcmTable, new int[] {111, 47, 100});
        
    }
    
    @Override
    protected JPanel createAMOrPMPanel(ComponentInitializer components) {
        int gap = 3;
        components.titelPanel.setLayout(new TableLayout(new double[][] { { gap, TableLayout.FILL },
                { TableLayout.FILL } }));
        components.titelPanel.add(components.titleLabel, "1,0");
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        double rowRatio = 1d / 4;
        panel.setLayout(new TableLayout(new double[][] { { gap, 0.25, 0.24, 0.01, 0.26, TableLayout.FILL, gap },
                { 0.24, rowRatio, rowRatio, TableLayout.FILL } }));
        panel.add(components.titelPanel, "0,0,5,0");
        panel.add(components.beginTimeNameLabel, "1,1");
        panel.add(components.beginTimeValueLabel, "2,1");
        panel.add(components.endTimeNameLabel, "1,2");
        panel.add(components.endTimeValueLabel, "2,2");
        panel.add(components.referPriceNameLabel, "1,3");
        panel.add(components.referPriceValueLabel, "2,3");
        panel.add(components.priceUpperNameLabel, "4,1");
        panel.add(components.priceUpperValueLabel, "5,1");
        panel.add(components.priceLowerNameLabel, "4,2");
        panel.add(components.priceLowerValueLabel, "5,2");
        return panel;
    }

    @Override
    public void setNameLabeBackground(Color color) {
        // miq not need to set name color
    }

    @Override
    public void setColor() {
        super.setColor();
        super.headerPanel.setBackground(ResManager.getColor("MeqSingleQuoteCASVCMTabBorderColor"));
        Color nameFgColor = ResManager.getColor("ColNameColor");
        Color valueFgColor = ResManager.getColor("ColNameColor");
        Color titleBgColor = ResManager.getColor("FururesScreen.Header_BG");
        
//        this.amComponents.setColor(nameFgColor, valueFgColor, nameFgColor, titleBgColor);
//        this.pmComponents.setColor(nameFgColor, valueFgColor, nameFgColor, titleBgColor);
        
        
        
    }

    @Override
    public void setText() {
        super.setText();

        this.headerTitleLabel.setText(ResManager.getText("SingleQuoteScreen.VCMTitleText"));
        
    }

    @Override
    public void setFont() {
        Font nameFont = ResManager.getFont("MedSingleQuoteScreen.FieldNameFont");
        Font valueFont = ResManager.getFont("MedSingleQuoteScreen.FieldValueFont");
        
        Font titleFont = ResManager.getFont("TitleBarSmallFont");
        super.setFont(titleFont, nameFont, valueFont);
    }

}
