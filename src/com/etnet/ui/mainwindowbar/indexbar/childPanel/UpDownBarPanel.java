package com.etnet.ui.mainwindowbar.indexbar.childPanel;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;

import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.client.StaticConst;
import com.etnet.storage.struct.fieldstruct.PriceUDStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.RollComponent;
import com.etnet.ui.componets.TriColorBar;
import com.etnet.ui.mainwindowbar.indexbar.bean.IndexInfo;

public class UpDownBarPanel extends JPanel implements RollComponent {

    int baseComponentWidth = 229;
    int baseComponentHeight = 21;
    int componentWidth;
    int componentHeight;

    private IQLabel upDownTextLabel = new IQLabel();
    private TriColorBar upDownBar = new TriColorBar();

    public UpDownBarPanel() {
        createGUI();
    }

    public void createGUI() {
        double panelWidth = 221;
        double[][] panelSize = { { 2 / panelWidth, 58 / panelWidth, TableLayout.FILL }, { TableLayout.FILL } };

        this.setOpaque(false);
        this.setLayout(new TableLayout(panelSize));
        this.add(upDownTextLabel, "1,0");
        this.add(upDownBar, "2,0");
        upDownBar.setBarHeightRatio(0.7);
        upDownBar.setBarWidthRatio(0.95);
        // upDownTextLabel.setPreString(" ");
        upDownTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
    }

    public void refresh(IndexInfo aoiInfo) {
        if (aoiInfo.fieldChange(StaticConst.FIELDID_PRICEUPDOWN)) {
            upDownBar.setPriceUDStruct((PriceUDStruct) aoiInfo.getValue(StaticConst.FIELDID_PRICEUPDOWN));
        }
    }

    public int getComponentWidth() {
        return componentWidth;
    }

    public void setComponentWidth(int componentWidth) {
        this.componentWidth = componentWidth;
    }

    public int getComponentHeight() {
        return componentHeight;
    }

    public void setComponentHeight(int componentHeight) {
        this.componentHeight = componentHeight;
    }

    double ratio = 1.0;
    double xratio = 1.0;
    double yratio = 1.0;

    public double getXratio() {
        return xratio;
    }

    public void setXratio(double xratio) {
        this.xratio = xratio;
        componentWidth = (int) Math.rint(baseComponentWidth * xratio);
    }

    public double getYratio() {
        return yratio;
    }

    public void setYratio(double yratio) {
        this.yratio = yratio;
        componentHeight = (int) Math.rint(baseComponentHeight * yratio);
    }

    public double getRatio() {
        return ratio;
    }

    public void setRatio(double ratio) {
        this.ratio = ratio;
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("IndexBarScreen.BgColor");
        Color whiteColor = ResManager.getColor("IndexBarScreen.TextColor");

        upDownTextLabel.setForeground(whiteColor);
        upDownBar.setBackground(bgColor);

        // upDownBar.setRedColor(ResManager.getColor("Price_Up_ratio"));
        ;
        // upDownBar.setGreyColor(ResManager.getColor("Unchanged_ratio"));
        upDownBar.setColors(ResManager.getColor(StaticConst.COLOR_UP_RATIO), ResManager
                .getColor(StaticConst.COLOR_UNCHANGE), ResManager.getColor(StaticConst.COLOR_DOWN_RATIO), ResManager
                .getColor("IndexBarScreen.RatioBarTextColor"));
        upDownBar.setBorderColor(ResManager.getColor("IndexBarScreen.RatioBarBorderColor"));
        upDownBar.repaint();
    }

    public void setFont() {
        Font textFont = ResManager.getFont("IndexBarUpDownBar.textFont");
        Font barFont = ResManager.getFont("IndexBarUpDownBar.barFont");
        upDownTextLabel.setBaseFont(textFont);
        upDownBar.setBaseFont(barFont);
    }

    public void setText() {
        upDownTextLabel.setText(ResManager.getText("IndexBarScreen.UpDn"));
    }

    boolean isShow = false;

    public boolean isShow() {
        return isShow;
    }

    public void setShow(boolean isShow) {
        this.isShow = isShow;
    }
}
