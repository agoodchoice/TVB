package com.etnet.ui.ashare.singlequote.panel;

import com.etnet.ui.ashare.LimitUpLimitDownEntity;
import com.etnet.ui.ashare.singlequote.screen.ShHkQuoteScreen;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.singlequote.CommonDataPanel;

public class LeftTopPanel extends CommonDataPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private LimitUpLimitDownEntity limitUpLimitDownEntity;

    public LeftTopPanel(Screen screen) {
        super(screen);
    }

    public LeftTopPanel(Screen screen, boolean isShhk) {
        super(screen, isShhk);
    }

    @Override
    protected void createValueLabels() {
        super.createValueLabels();
        this.limitUpLimitDownEntity = new LimitUpLimitDownEntity(this.screen);
        super.nominalValue = this.limitUpLimitDownEntity.getNominalValue();
    }

    @Override
    public void regFieldsToScreen(boolean bSubmit) {
        super.regFieldsToScreen(bSubmit);
        this.limitUpLimitDownEntity.regFieldsToScreen(bSubmit);
    }

    @Override
    public void unRegFieldsToScreen(boolean bSubmit) {
        super.unRegFieldsToScreen(bSubmit);
        this.limitUpLimitDownEntity.unRegFieldsToScreen(bSubmit);
    }

    @Override
    protected void createGUI() {
        super.createGUI();
        if (screen instanceof ShHkQuoteScreen) {
            super.changeLeftRightLayoutWidth(0.45);
        }
    }

    @Override
    public void clearData() {
        super.clearData();
        this.limitUpLimitDownEntity.clearData();
    }

    public boolean isSingleQuote() {
        return true;
    }
}
