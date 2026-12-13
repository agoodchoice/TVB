package com.etnet.ui.sector;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.fieldstruct.BuySellBarStruct;
import com.etnet.storage.struct.fieldstruct.PriceUDStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.TriColorBar;
import com.etnet.ui.sector.bean.IndustryDataAccess;
import com.etnet.ui.sector.bean.IndustryInfo;
import com.etnet.ui.translog.TransPercentageBar;
import com.etnet.ui.translog.Util;

public class IndustryTableCellRender extends DefaultTableCellRenderer {

    Color oddRowBgColor = null;
    Color evenRowBgColor = null;
    Color textColor = null;
    Color highlightBgColor = null;

    Font barFont = null;
    Font tableNameFont = null;
    Font tableValueFont = null;
    Font font;
    IndustryDataAccess dataAccess;
    double ratio = 1.0;
    double xratio = 1.0;
    double yratio = 1.0;
    TransPercentageBar bar = new TransPercentageBar();
    BuySellBarStruct blackBar = new BuySellBarStruct();
    TriColorBar triColorBar = new TriColorBar();
    Color upFgColor = null;
    Color downFgColor = null;
    double autoResizeRatio = IQController.monitorRatio;

    private String industryType = IndustryConstituentsPanel.INDUSTRY_CONSTITUENT;

    IndustryTableCellRender() {
        super();
        triColorBar.setBarHeightRatio(0.7);
        triColorBar.setOpaque(true);
        this.setColor();
        this.setFont();
    }

    public IndustryTableCellRender(String industryType) {
        this.industryType = industryType;
        triColorBar.setBarHeightRatio(0.7);
        triColorBar.setOpaque(true);
        this.setColor();
        this.setFont();
    }

    public IndustryDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(IndustryDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {

        boolean isHightLightRow = false;
        String highlightCode = dataAccess.getHighlightCode();
        IndustryInfo info = dataAccess.getData(row);
        if (info != null && highlightCode != null && highlightBgColor != null) {
            if (highlightCode.equalsIgnoreCase(info.getIndustryCode())) {
                isHightLightRow = true;
            }
        }

        if (value == null) {
            this.setText("");
            return this;
        }

        if (column == 0) {
            font = tableNameFont;
            this.setHorizontalAlignment(SwingConstants.LEFT);
        } else {
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            font = tableValueFont;
        }

        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
            ratio = t.getRatio();
            xratio = t.getXratio();
            yratio = t.getYratio();
        }
        this.setFont(font);

        if (row % 2 == 0) {
            this.setBackground(evenRowBgColor);
        } else {
            this.setBackground(oddRowBgColor);
        }

        if (isHightLightRow) {
            this.setBackground(this.highlightBgColor);
        }

        if ((column == 7 && industryType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT))
                || (column == 5 && industryType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE))) {
            bar.setRatio(ratio * autoResizeRatio);
            bar.setXratio(xratio * autoResizeRatio);
            bar.setYratio(yratio * autoResizeRatio);
            if (row % 2 == 0) {
                bar.setBackground(evenRowBgColor);
            } else {
                bar.setBackground(oddRowBgColor);
            }

            if (isHightLightRow) {
                bar.setBackground(this.highlightBgColor);
            }

            if (value instanceof BuySellBarStruct) {
                BuySellBarStruct struct = (BuySellBarStruct) value;
                bar.setPercents(Util.getDoubleArray(struct));
            } else {
                bar.setPercents(Util.getDoubleArray(blackBar));
            }
            return bar;
        } else if (column == 2) {
            if (value instanceof PriceUDStruct) {
                PriceUDStruct struct = (PriceUDStruct) value;
                triColorBar.setPriceUDStruct(struct);
                triColorBar.setRatio(ratio);
                triColorBar.setXratio(xratio);
                triColorBar.setYratio(yratio);
                if (row % 2 == 0) {
                    triColorBar.setBackground(evenRowBgColor);
                } else {
                    triColorBar.setBackground(oddRowBgColor);
                }
                if (isHightLightRow) {
                    triColorBar.setBackground(this.highlightBgColor);
                }

                return triColorBar;
            } else {
                this.setText("");
                return this;
            }

        } else if (column == 1) {
            String txt = (String) value;

            txt = txt + "   ";
            this.setText(txt);

            if (txt.substring(0, 1).equalsIgnoreCase("+")) {
                this.setForeground(upFgColor);
            } else if (txt.substring(0, 1).equalsIgnoreCase("-")) {
                this.setForeground(downFgColor);
            } else {
                this.setForeground(textColor);
            }
        } else {
            this.setForeground(textColor);
            this.setIcon(null);
            this.setText((String) value);
        }

        return this;
    }

    public void setColor() {
        oddRowBgColor = ResManager.getColor("RowBGColor_1");
        evenRowBgColor = ResManager.getColor("RowBGColor_2");
        textColor = ResManager.getColor("TextColor");
        triColorBar.setColor();
        upFgColor = ResManager.getColor(StaticConst.COLOR_UP);
        downFgColor = ResManager.getColor(StaticConst.COLOR_DOWN);
        highlightBgColor = ResManager.getColor("BullTurnoverBGColor");
    }

    public void setFont() {
        barFont = ResManager.getFont("WarCBBCTurnoverBarFont", autoResizeRatio);
        triColorBar.setBaseFont(barFont);
        tableNameFont = ResManager.getFont("SectorScreen.TableNameFont", autoResizeRatio);
        tableValueFont = ResManager.getFont("SectorScreen.TableValueFont", autoResizeRatio);
    }
}
