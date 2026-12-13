package com.etnet.ui.singlequote.casvcm;

import info.clearthought.layout.TableLayout;

import java.awt.Font;

import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.translog.Util;

public class CASVCMTabPanel extends TabPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    protected CASPanel CASPanel;
    protected VCMPanel VCMPanel;
    protected NullCASVCMPanel nullCASVCMPanel;
    private CASVCMType currentType;

    public CASVCMTabPanel() {
        super();
    }

    public CASVCMTabPanel(Screen screen) {
        super(screen);
    }

    public enum CASVCMType {
        NONE, ONLY_CAS_POS, ONLY_VCM, BOTH
    }

    protected void createGUI() {
        nullCASVCMPanel = new NullCASVCMPanel();
        CASPanel = new CASPanel(this.screen);
        VCMPanel = new VCMPanel(this.screen);
        int casHeight = 136; 
        double totalHeight = 389d;
        // this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { 0.235, TableLayout.FILL } }));
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { casHeight/totalHeight, TableLayout.FILL } }));
        this.add(this.CASPanel, "0,0");
        this.add(this.VCMPanel, "0,1");
    }

    public void active() {
        if (!isActive()) {
            changeSecCode();
            regFieldsToScreen(true);
            CASPanel.active();
            VCMPanel.active();
            setActive(true);
            layoutByCode(this.screen.getCode());
        }
    }

    public void inactive() {
        if (isActive()) {
            clearData();
            CASPanel.inactive();
            VCMPanel.inactive();
            unRegFieldsToScreen(true);
            setActive(false);
        }
    }

    public void layoutByCode(String code) {
        CASVCMType type = Util.getCASVCMType(code);
        this.layoutByType(type);
    }

    public void layoutByType(CASVCMType type) {
    	
//        if (type == this.currentType) {
//            return;
//        }
        
        this.setBackground(ResManager.getColor("BackgroundColour"));
        switch (type) {
        case BOTH:
            this.CASPanel.doLayout(null);
            this.VCMPanel.doLayout(null);
            break;
        case ONLY_CAS_POS:
            this.CASPanel.doLayout(null);
            this.VCMPanel.doLayout(this.nullCASVCMPanel);
            this.setBackground(ResManager.getColor("CaptionBGColor"));
            break;
        case ONLY_VCM:
            this.CASPanel.doLayout(this.nullCASVCMPanel);
            this.VCMPanel.doLayout(null);
            break;
        }
    }

    public void clearData() {
        CASPanel.clearData();
        VCMPanel.clearData();
    }

    public void regFieldsToScreen(boolean bSubmit) {
        CASPanel.regFieldsToScreen(bSubmit, this.screen);
        VCMPanel.regFieldsToScreen(bSubmit, screen);
        
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        CASPanel.unRegFieldsToScreen(bSubmit);
        VCMPanel.unRegFieldsToScreen(bSubmit);
    }

    public void reconnect() {
        CASPanel.reconnect();
        VCMPanel.reconnect();
    }

    public void setColor() {
        CASPanel.setColor();
        VCMPanel.setColor();
        nullCASVCMPanel.setColor();
        if (CASVCMType.ONLY_CAS_POS == this.currentType) {
            this.setBackground(ResManager.getColor("CaptionBGColor"));
        } else {
            this.setBackground(ResManager.getColor("BackgroundColour"));
        }
    }

    public void setText() {
        CASPanel.setText();
        VCMPanel.setText();
        nullCASVCMPanel.setText();
    }

    public void setFont() {
        CASPanel.setFont();
        VCMPanel.setFont();
        nullCASVCMPanel.setLabelFont(ResManager.getFont("FieldNameFont"));
    }

    public class NullCASVCMPanel extends IQPanel {

        /**
         * 
         */
        private static final long serialVersionUID = 1L;
        private IQLabel noticeLabel;

        public NullCASVCMPanel() {
            noticeLabel = new IQLabel();
            this.noticeLabel.setHorizontalAlignment(IQLabel.CENTER);
            this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
            this.add(this.noticeLabel, "0,0");
        }

        @Override
        public void clearData() {
        }

        public void setColor() {
            noticeLabel.setForeground(ResManager.getColor("ColNameColor"));
            this.setBackground(ResManager.getColor("CaptionBGColor"));
        }

        public void setLabelFont(Font font) {
            noticeLabel.setBaseFont(font);
        }

        public void setText() {
            this.noticeLabel.setText(ResManager.getText("SingleQuoteScreen.StockNotCASOrVCM"));
        }

    }
}
