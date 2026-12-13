package com.etnet.ui.ashare.multiquote.panel;

import com.etnet.client.Parameters;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.LimitUpLimitDownEntity;
import com.etnet.ui.chartquote.MainDataPanel;
import com.etnet.ui.comm.Screen;

public class AShareMainDataPanel extends MainDataPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private LimitUpLimitDownEntity limitUpLimitDownEntity;

    public AShareMainDataPanel(Screen screen) {
        super(screen);

    }

    @Override
    protected void createValueLabels() {
        super.createValueLabels();
        this.limitUpLimitDownEntity = new LimitUpLimitDownEntity(this.screen);
        super.nominalValue = this.limitUpLimitDownEntity.getNominalValue();
        if (Parameters.isNewColorStyle) {
            nominalValue.setImageLabelStyle(Parameters.nominalChgColor);
            nominalValue.setAppliedNewColorStyle(true);
        }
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
    public void clearData() {
        super.clearData();
        this.limitUpLimitDownEntity.clearData();
    }

    public void setFont() {
        super.setFont();
    }

    public void setText() {
        super.setText();
        nominalName.setText(ResManager.getText("SHHongKongQuote.LastName"));
    }

    public void setColor() {
        super.setColor();
    }
}
