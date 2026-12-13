package com.etnet.ui.singlequote.casvcm.miq;

import info.clearthought.layout.TableLayout;

import javax.swing.BorderFactory;

import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.singlequote.casvcm.CASVCMTabPanel;

public class MiqCASVCMTabPanel extends CASVCMTabPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    public MiqCASVCMTabPanel() {
    }

    public MiqCASVCMTabPanel(Screen screen) {
        super(screen);
    }

    @Override
    protected void createGUI() {
        nullCASVCMPanel = new NullCASVCMPanel();
        CASPanel = new MiqCASPanel(this.screen);
        VCMPanel = new MiqVCMPanel(this.screen);
        // this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { 0.275, TableLayout.FILL, 0.1 } }));
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { 0.4125, TableLayout.FILL, } }));
        this.add(this.CASPanel, "0,0");
        this.add(this.VCMPanel, "0,1");
    }

    @Override
    public void setColor() {
        super.setColor();
        this.setBorder(BorderFactory.createLineBorder(ResManager.getColor("MeqSingleQuoteCASVCMTabBorderColor"), 2));
    }
    
    @Override
    public void setFont() {
        super.setFont();
        nullCASVCMPanel.setLabelFont(ResManager.getFont("MedSingleQuoteScreen.FieldNameFont"));
    }

}
