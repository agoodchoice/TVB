package com.etnet.ui.broker.analisisbystock;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.ui.ResManager;
import com.etnet.ui.broker.analisisbystock.bean.InOutFlowDataAccess;
import com.etnet.ui.broker.chart.ColorBar;
import com.etnet.ui.componets.IQTable;

public class InOutFlowTableCellRender extends DefaultTableCellRenderer {
    public InOutFlowTableCellRender(boolean isIn, boolean isBroker) {
        super();
        setColorBar();
        this.isIn = isIn;
        this.isBroker = isBroker;
    }

    InOutFlowDataAccess dataAccess;

    Color whiteColor;
    Color grayColor;
    Color blackColor;
    Color titleColor;
    Color shadowColor;
    Font smallwordFont;
    Font numberFont;
    Font font;

    Color yellowColor;
    Color redColor;
    Color greenColor;
    Color pinkColor;

    Color inColor;
    Color outColor;
    Color curColor;

    Color cnRegion;
    Color hkRegion;
    Color twRegion;
    Color usRegion;
    Color euRegion;
    Color otherRegion;

    ColorBar bar = new ColorBar();

    boolean isIn = true;
    boolean isBroker = true;

    private void setColorBar() {
        bar.setHeighRatio(0.4);
    }

    public InOutFlowDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(InOutFlowDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        if (row > 0) {
            if (column == 0 || column == 1) {
                // font = smallwordFont;
                font = ResManager.getFont("BrokerMonitorScreen.commonText");
                // if (column == 0)
                // this.setHorizontalAlignment(SwingConstants.CENTER);
                // else
                this.setHorizontalAlignment(SwingConstants.LEFT);
            } else {
                font = numberFont;
                this.setHorizontalAlignment(SwingConstants.RIGHT);
            }
            this.setForeground(blackColor);
        } else {
            if (column == 0) {
                this.setHorizontalAlignment(SwingConstants.LEFT);
            } else if (column == 1) {
                this.setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                this.setHorizontalAlignment(SwingConstants.RIGHT);
            }
            font = smallwordFont;
            this.setForeground(titleColor);
            // this.setBorder(new RectBorder(shadowColor, 1, false, false, true, false));
        }

        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
        }

        if (row % 2 == 0) {
            this.setBackground(grayColor);
        } else
            this.setBackground(whiteColor);

        if (column == 3) {
            if (row % 2 == 0) {
                bar.setBackground(grayColor);
            } else
                bar.setBackground(whiteColor);

            if (!this.isBroker) {
                if (isIn) {
                    curColor = inColor;
                } else {
                    curColor = outColor;
                }
            }

            switch (row) {
            case 1:
                bar.setBarColor(curColor);
                break;
            case 2:
                bar.setBarColor(curColor);
                break;
            case 3:
                bar.setBarColor(curColor);
                break;
            case 4:
                bar.setBarColor(curColor);
                break;
            case 5:
                bar.setBarColor(curColor);
                break;
            case 6:
                bar.setBarColor(curColor);
                break;
            case 7:
                bar.setBarColor(curColor);
                break;
            case 8:
                bar.setBarColor(curColor);
                break;
            case 9:
                bar.setBarColor(curColor);
                break;
            case 10:
                bar.setBarColor(curColor);
                break;
            }

            /*
             * if (value instanceof Double) { Double d = (Double) value; if (d != null && dataAccess.getMaxValue() != 0)
             * { bar.setPercent(d / dataAccess.getMaxValue()); } else bar.setPercent(0); } else bar.setPercent(0);
             */

            if (this.isBroker) {
                if (value instanceof String) {
                    if (value != null && (value.toString()).length() >= 6
                            && ((value.toString()).substring(0, 2)).equals("##")) {

                        Color regionColor = getRegionColor((value.toString()).substring(2, 4));
                        bar.setBarColor(regionColor);

                        // Double d = (Double) value;
                        double d = 0.0;
                        try {
                            d = Double.parseDouble((value.toString()).substring(6));
                        } catch (Exception e) {
                            d = 0.0;
                        }
                        if (dataAccess.getMaxValue() != 0) {
                            bar.setPercent(d / dataAccess.getMaxValue());
                        } else
                            bar.setPercent(0);
                    } else
                        bar.setPercent(0);
                }
            } else {
                if (value instanceof Double) {
                    Double d = (Double) value;
                    if (d != null && dataAccess.getMaxValue() != 0) {
                        bar.setPercent(d / dataAccess.getMaxValue());
                    } else
                        bar.setPercent(0);
                } else
                    bar.setPercent(0);
            }

            return bar;
        }

        this.setFont(font);
        this.setValue(value);

        return this;
    }

    private Color getRegionColor(String regionName) {
        if (regionName.equals("EU")) {
            return euRegion;
        } else if (regionName.equals("CN")) {
            return cnRegion;
        } else if (regionName.equals("US")) {
            return usRegion;
        } else if (regionName.equals("HK")) {
            return hkRegion;
        } else if (regionName.equals("TW")) {
            return twRegion;
        } else {
            return otherRegion;
        }
    }

    public void setColor() {
        whiteColor = ResManager.getColor("Background_colour");
        grayColor = ResManager.getColor("OddRowBgColor_2");
        blackColor = ResManager.getColor("Text");
        titleColor = new Color(119, 119, 119);
        shadowColor = ResManager.getColor("TableTitleBorderColor");
        yellowColor = new Color(255, 255, 204);
        redColor = new Color(255, 102, 0);
        greenColor = new Color(0, 128, 128);
        pinkColor = new Color(255, 153, 204);

        inColor = ResManager.getColor("Bid_(am)");
        outColor = ResManager.getColor("Ask_(am)");
        curColor = null;

        cnRegion = new Color(255, 0, 0);
        hkRegion = new Color(51, 153, 204);
        twRegion = new Color(51, 102, 0);
        usRegion = new Color(255, 204, 51);
        euRegion = new Color(153, 0, 51);
        otherRegion = new Color(134, 134, 134);
        bar.setColor();
    }

    public void setFont() {
        smallwordFont = ResManager.getFont("BrokerTransScreen.TableContentNameFont");
        numberFont = ResManager.getFont("BrokerTransScreen.TableContentValueFont");
    }

    public void setText() {

    }
}
