package com.etnet.ui.menubar;

import info.clearthought.layout.TableLayout;

import javax.swing.Icon;

import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.ImagePanel;

public class IQSeparator extends IQLabel {
    private Icon bgImageIcon;
    private int baseWidth = -1;
    private int baseHeight = -1;
    private double xRatio = 1.0;
    private double yRatio = 1.0;
    private ImagePanel separatorLine;

    public IQSeparator(Icon bgImageIcon) {
        super();
        this.bgImageIcon = bgImageIcon;
        this.setLayout(new TableLayout(new double[][] { { 5, TableLayout.FILL },
                { TableLayout.FILL, 1.0 / 18, TableLayout.FILL } }));
        separatorLine = new ImagePanel(bgImageIcon);
        separatorLine.setBaseSize(95, 1);
        this.add(separatorLine, "1, 1");
    }

    public void setBaseSize(int baseWidth, int baseHeight) {
        if ((baseWidth > 0) && (baseHeight > 0)) {
            this.baseWidth = baseWidth;
            this.baseHeight = baseHeight;
        } else {
            System.err.println("the base size is invalidate !");
        }
    }

    public Icon getBgImageIcon() {
        return bgImageIcon;
    }

    public void setBgImageIcon(Icon bgImageIcon) {
        this.bgImageIcon = bgImageIcon;
        separatorLine.setIcon(bgImageIcon);
    }
}
