package com.etnet.ui.componets;

import java.awt.Color;

import com.etnet.client.StaticConst;
import com.etnet.storage.struct.fieldstruct.PriceUDStruct;
import com.etnet.ui.ResManager;

public class TriColorBar extends PriceUpDownBar {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    public void setPriceUDStruct(PriceUDStruct struct) {
        super.setStruct(struct);
        this.repaint();
    }

    public void setColor() {
        Color rightRedColor = ResManager.getColor(StaticConst.COLOR_UP_RATIO);
        Color rightGreyColor = ResManager.getColor(StaticConst.COLOR_UNCHANGE);
        Color rightGreenColor = ResManager.getColor(StaticConst.COLOR_DOWN_RATIO);
        Color foregroundColor = ResManager.getColor("PriceUpDnTextColor"); // stephen
        setColors(rightRedColor, rightGreyColor, rightGreenColor, foregroundColor);
    }
}
