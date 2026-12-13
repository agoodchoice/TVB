package com.etnet.ui.mainwindowbar.indexbar.childPanel;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;

import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.RollComponent;
import com.etnet.ui.mainwindowbar.indexbar.NominalLabel;
import com.etnet.ui.mainwindowbar.indexbar.bean.IndexInfo;
import com.etnet.ui.translog.Util;

public class GlobalIndexPanel extends JPanel implements RollComponent {

    // URL upImageURL = this.getClass().getClassLoader().getResource("resource/images/ArrowUp.gif");
    // URL downImageURL = this.getClass().getClassLoader().getResource("resource/images/ArrowDn.gif");
    // ImageIcon upImage = new ImageIcon(upImageURL);
    // ImageIcon downImage = new ImageIcon(downImageURL);
    // // ImageIcon baseImage;
    // ImageIcon image = new ImageIcon();
    // IQLabel imageLabel = new IQLabel();

    private IQLabel globalIndexNameLable = new IQLabel();
    private NominalLabel globalIndexNominalLable = new NominalLabel();
    private IQLabel globalIndexChangeLable = new IQLabel();

    int baseComponentWidth = 210;
    int baseComponentHeight = 21;
    int componentWidth;
    int componentHeight;
    double change = 0d;

    public GlobalIndexPanel() {
        createGUI();
        setColor();
        setFont();
        setText();
    }

    public void createGUI() {
        this.setOpaque(false);
        double panelWidth = 203;
        double[][] panelSize = { { 2 / panelWidth, 73 / panelWidth, 73 / panelWidth, 57 / panelWidth },
                { TableLayout.FILL } };

        this.setLayout(new TableLayout(panelSize));
        this.add(globalIndexNameLable, "1,0");
        this.add(globalIndexNominalLable, "2,0");
        this.add(globalIndexChangeLable, "3,0");

        // globalIndexNameLable.setPreString(" ");
        globalIndexNameLable.setHorizontalAlignment(SwingConstants.LEFT);
        globalIndexChangeLable.setHorizontalAlignment(SwingConstants.CENTER);

        if (Parameters.isNewColorStyle) {
            globalIndexNominalLable.setAppliedNewColorStyle(true);
        }

    }

    public static void main(String[] args) {
        GlobalIndexPanel panel = new GlobalIndexPanel();
        IndexInfo info = new IndexInfo();
        info.setValue(StaticConst.FIELDID_NOMINAL, 22222.57);
        info.setValue(StaticConst.FIELDID_CHANGE, -1222.56);

        panel.refresh(info);
        panel.setName("首爾KOSPI");

        panel.setBackground(Color.BLACK);
        panel.setOpaque(true);
        Util.testPanel(panel, 210, 21);
    }

    public boolean isActive() {
        return false;
    }

    public void setActive(boolean isActive) {
        ;
    }

    public void clear() {
        ;
    }

    public void setName(String globalIndexName) {
        globalIndexNameLable.setText(globalIndexName);
    }

    public void refresh(IndexInfo info) {
        if (info != null) {
            if (info.fieldChange(StaticConst.FIELDID_NOMINAL)) {
                globalIndexNominalLable.setNominalStrFormat((String) info.getShowValue(StaticConst.FIELDID_NOMINAL));
            }
            if (info.fieldChange(StaticConst.FIELDID_CHANGE)) {
                change = Util.todouble((Double) info.getValue(StaticConst.FIELDID_CHANGE));
                if (Parameters.isNewColorStyle) {
                    globalIndexChangeLable.setChange(change, Parameters.nominalChgColor);
                }
                // if (change > 0) {
                // globalIndexChangeLable.setForeground(redColor);
                // } else if (change < 0) {
                // globalIndexChangeLable.setForeground(greenColor);
                // } else {
                // globalIndexChangeLable.setForeground(whiteColor);
                // }
                globalIndexChangeLable.setText((String) info.getShowValue(StaticConst.FIELDID_CHANGE));
                globalIndexNominalLable.setChange((Double) info.getValue(StaticConst.FIELDID_CHANGE));
            }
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

    private Color whiteColor;
    private Color redColor;
    private Color greenColor;

    public void setColor() {
        ResManager.getInstance();
        whiteColor = ResManager.getColor("IndexBarScreen.TextColor");
        redColor = ResManager.getColor(StaticConst.COLOR_UP_SHARP);
        greenColor = ResManager.getColor(StaticConst.COLOR_DOWN_SHARP);

        globalIndexNameLable.setForeground(whiteColor);
        globalIndexNominalLable.setColor();
        // globalIndexNominalLable.setRedColor(ResManager.getColor(StaticConst.COLOR_UP_SHARP));
        // globalIndexNominalLable.setGreenColor(ResManager.getColor(StaticConst.COLOR_DOWN_SHARP));
        globalIndexChangeLable.setForeground(whiteColor);
        if (Parameters.isNewColorStyle) {
            globalIndexChangeLable.setFgColor(ResManager.getColor(StaticConst.COLOR_UP_SHARP), ResManager
                    .getColor(StaticConst.COLOR_DOWN_SHARP), ResManager.getColor("TextColor"));
            globalIndexChangeLable.setChange(change, Parameters.nominalChgColor);

        }

    }

    public void setFont() {
        Font wordFont = ResManager.getFont("IndexBarGlobalIndex.wordFont");
        Font numberFont = ResManager.getFont("IndexBarGlobalIndex.numberFont");
        globalIndexNameLable.setBaseFont(wordFont);
        globalIndexNominalLable.setBaseFont(numberFont);
        globalIndexChangeLable.setBaseFont(numberFont);
    }

    public void setText() {
    }

    boolean isShow = false;

    public boolean isShow() {
        return isShow;
    }

    public void setShow(boolean isShow) {
        this.isShow = isShow;
    }
}
