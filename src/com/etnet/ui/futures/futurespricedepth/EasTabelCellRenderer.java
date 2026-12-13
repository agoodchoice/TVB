package com.etnet.ui.futures.futurespricedepth;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.RectBorder;
import com.etnet.ui.futures.futurespricedepth.bean.DepthDataAccess;
import com.etnet.ui.mainwindowbar.indexbar.Componet.AHFTStatusScreen;
import com.etnet.ui.translog.Util;

public class EasTabelCellRenderer extends DefaultTableCellRenderer {
    private DepthDataAccess dataAccess;
    private Font font;
    protected Color purpleColor;
    private Color whiteColor;
    protected Color blackColor;
    private Font wordFont;
    private Font numberFont;
    private Border borderA;
    private Border borderB;
    private Border borderC;

    public EasTabelCellRenderer() {
        setColor();
        setFont();
    }

    ResManager rm = ResManager.getInstance();

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        // Edited By Kenneth, For AHFT v6.9
        setColor();
        // End Edited
        this.setForeground(blackColor);
        // font set
        if (row == 0) {
            font = wordFont;
            this.setHorizontalAlignment(SwingConstants.RIGHT);
        } else if (row == (table.getRowCount() - 1) && (column == 0 || column == 5)) {
            font = wordFont;
            this.setHorizontalAlignment(SwingConstants.RIGHT);
        } else if (row == (table.getRowCount() - 1) && (column == 1 || column == 6)) {
            font = wordFont;
            this.setHorizontalAlignment(SwingConstants.LEFT);
        } else if (row == (table.getRowCount() - 1) && column == 6) {
            font = wordFont;
            this.setHorizontalAlignment(SwingConstants.RIGHT);
        } else {
            font = numberFont;
            if (column == 0)
                this.setHorizontalAlignment(SwingConstants.LEFT);
            else
                this.setHorizontalAlignment(SwingConstants.RIGHT);
        }

        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
        }

        // background color set
        if (row == 0 || row == (table.getRowCount() - 1)) {
            this.setBackground(purpleColor);
        } else {
            this.setBackground(whiteColor);
        }

        if (column == 0 || column == 4 || column == 8 || column == 10 || column == 12) {
            this.setBorder(borderA);
        }
        if (row == 1) {
            this.setBorder(borderB);
        }
        if ((column == 0 || column == 4 || column == 8 || column == 10 || column == 12) && row == 1) {
            this.setBorder(borderC);
        }
        if (!(column == 0 || column == 4 || column == 8 || column == 10 || column == 12) && row != 1) {
            this.setBorder(null);
        }

        // // border set
        // if (column == 0) {
        // this.setBorder(borderA);
        // }
        // if (row == 1) {
        // this.setBorder(borderB);
        // }
        // if (column == 0 && row == 1) {
        // this.setBorder(borderC);
        // }
        // if (column != 0 && row != 1) {
        // this.setBorder(null);
        // }

        if (row == 0 || row == (table.getRowCount() - 1)) {
            this.setBackground(purpleColor);
        } else {
            this.setBackground(whiteColor);
        }

        if (!AHFTStatusScreen.isAhftStatus() && this.dataAccess.getShowAHFT()) { // Added by Rocky, in oder not to show
            // Underlying data of T+1,
            // except previous close
            if (row == 1 && column > 1) {
                this.setValue(" ");
                if (column > 4) {
                    this.setBorder(null);
                }
                return this;
            }
        }

        if (column == 0 && value != null) {
            this.setValue(" " + value);
        } else if ((column == 13 || column == 4 || column == 8 || column == 10 || column == 12) && value != null) {
            this.setValue(value + " ");
        } else {
            this.setValue(value);
        }
        if (row == table.getRowCount() - 1) {
            if (column == 0) {
                String easStr = ResManager.getText("FuturesScreen.easText");
                if (easStr.length() > 4) {
                    this.setValue(easStr.substring(0, 2));
                } else {
                    this.setValue(easStr);
                }
            }
            if (column == 1) {
                String easStr = ResManager.getText("FuturesScreen.easText");
                if (easStr.length() > 4) {
                    this.setValue(easStr.substring(2));
                }
            }
            if (column == 3 || column == 4 || column == 13 || column == 5) {
                this.setValue("");
            }
            if (column == 2) {
                this.setValue(getDataAccess().getEasPrice());
            }
            if (column == 5) {
                this.setValue(ResManager.getText("FuturesScreen.totalText1"));
            }
            if (column == 6) {
                this.setValue(ResManager.getText("FuturesScreen.totalText2"));
            }
            if (column == 7) {
                this.setValue(Util.toString(getDataAccess().getVolumePreCount()));
            }
            if (column == 8) {
                this.setValue(com.etnet.ui.formatter.Util.formatSign(getDataAccess().getVolumeChgCount()));
            }
            if (column == 9) {
                this.setValue(Util.toString(getDataAccess().getGoiCount()));
            }
            if (column == 10) {
                this.setValue(com.etnet.ui.formatter.Util.formatSign(getDataAccess().getGoiChangeCount()));
            }
            if (column == 11) {
                this.setValue(Util.toString(getDataAccess().getNoiCount()));
            }
            if (column == 12) {
                this.setValue(com.etnet.ui.formatter.Util.formatSign(getDataAccess().getNoiChangeCount()));
            }
        }
        this.setFont(font);
        // Edited By Kenneth, For AHFT v6.9
        if (getDataAccess() != null) {
            if (getDataAccess().getShowAHFT()) {
                if (column > 4) {
                    this.setValue("");
                    this.setBorder(null);
                }
                if ((row == table.getRowCount() - 1)) {
                    this.setValue("");
                }
            }
        }

        // End Edited
        return this;
    }

    public DepthDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(DepthDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public void setColor() {
        purpleColor = ResManager.getColor("FururesScreen.Header_BG");
        whiteColor = ResManager.getColor("FuturesScreen.Title_Text");
        blackColor = ResManager.getColor("FuturesScreen.BidAskForceBar_TextColor");
        // Edited By Kenneth, For AHFT v6.9
        if (getDataAccess() != null) {
            if (getDataAccess().getShowAHFT()) {
                purpleColor = ResManager.getColor("Futures_Panel_AHFT");
            }
        }
        // End Edited

        borderA = new RectBorder(purpleColor, 1, false, true, false, false);
        borderB = new RectBorder(purpleColor, 1, false, false, false, true);
        borderC = new RectBorder(purpleColor, 1, false, true, false, true);
    }

    public void setFont() {
        wordFont = ResManager.getFont("FuturesScreen.wordFontBig");
        numberFont = ResManager.getFont("FuturesScreen.numberFontBig");
    }
}
