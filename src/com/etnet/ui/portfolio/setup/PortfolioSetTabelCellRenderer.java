package com.etnet.ui.portfolio.setup;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.portfolio.setup.been.SetUpDataAccess;

public class PortfolioSetTabelCellRenderer extends DefaultTableCellRenderer {
    public PortfolioSetTabelCellRenderer() {
        super();
        setFont();
        setColor();
    }

    SetUpDataAccess dataAccess;

    public SetUpDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(SetUpDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    Font smallwordFont = null;
    Font numberFont = null;
    Font chiFont = null;
    Font font;
    Color whiteColor = null;
    Color grayColor = null;
    Color blackColor = null;
    Color shadowColor = null;
    Color cellBordColor = null;
    Color nameBgColor = null;
    Border headerBorder = null;
    Border cellBorder = null;
    double autoResizeRatio = IQController.monitorRatio;

    // URL delImageURL = this.getClass().getClassLoader().getResource("resource/images/del.gif");
    // ImageIcon delImage = new ImageIcon(delImageURL);
    ImageIcon delImage = ResManager.getIcon(StaticConst.ICON_DEL);
    ImageIcon image = new ImageIcon();

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        if (row == -1) {
            font = smallwordFont;
            this.setHorizontalAlignment(SwingConstants.CENTER);
            this.setBackground(grayColor);
            this.setBorder(headerBorder);
            this.setIcon(null);
        } else {
            if (column == 1) {
                // this.setBackground(nameBgColor);
                this.setBackground(whiteColor);
            } else {
                this.setBackground(whiteColor);
            }
            if (column == 7 && row < dataAccess.getRowCount()) {
                IQTable t = (IQTable) table;
                int width = (int) Math.rint(table.getRowHeight() * 12d / t.getBaseRowHeight());
                if (width == 0)
                    width = 1;
//                image.setImage(delImage.getImage().getScaledInstance(width, width, Image.SCALE_DEFAULT));
                autoResizeRatio = IQController.embedIQRatio;
                image.setImage(delImage.getImage()
                        .getScaledInstance(Math.max((int) (delImage.getIconWidth() * autoResizeRatio), 1),
                                           Math.max((int) (delImage.getIconHeight() * autoResizeRatio), 1),
                                           Image.SCALE_DEFAULT));
                this.setIcon(image);
            } else {
                this.setIcon(null);
            }
            switch (column) {
            case 0:
                this.setHorizontalAlignment(SwingConstants.CENTER);
                font = numberFont;
                break;
            case 1:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                font = smallwordFont;
                break;
            case 2:
            case 3:
            case 4:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                font = numberFont;
                break;
            case 5:
                this.setHorizontalAlignment(SwingConstants.CENTER);
                font = numberFont;
                break;
            case 6:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                font = chiFont;
                break;
            case 7:
                this.setHorizontalAlignment(SwingConstants.CENTER);
                break;
            }
            this.setBorder(cellBorder);
        }

        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
        }
        this.setFont(font);

        this.setForeground(blackColor);
        this.setValue(value);
        return this;
    }

    public void setColor() {
        // whiteColor = ResManager.getColor("ValueBgColor");
        // grayColor = ResManager.getColor("OddRowBgColor_2");
        // blackColor = ResManager.getColor("BidAskForceBar_TextColor");
        // shadowColor = ResManager.getColor("ShadowColor");
        // cellBordColor = ResManager.getColor("HeaderFgColor");
        // nameBgColor = ResManager.getColor("Portfolio_TableColor");

        // whiteColor = ResManager.getColor("tableValueBgColor");
        whiteColor = new Color(255, 255, 255);
        // grayColor = ResManager.getColor("OddRowBgColor_2");
        grayColor = new Color(238, 238, 238);
        // blackColor = ResManager.getColor("BidAskForceBar_TextColor");
        blackColor = new Color(0, 0, 0);
        // shadowColor = ResManager.getColor("ShadowColor");
        shadowColor = new Color(121, 139, 155);
        // cellBordColor = ResManager.getColor("HeaderFgColor");
        cellBordColor = new Color(150, 150, 150);
        nameBgColor = ResManager.getColor("Portfolio_Tableolor");
        cellBordColor = new Color(215, 215, 215);
        headerBorder = BorderFactory.createMatteBorder(0, 0, 1, 1, shadowColor);
        cellBorder = BorderFactory.createMatteBorder(0, 0, 1, 1, cellBordColor);
    }

    public void setFont() {
    	autoResizeRatio = IQController.monitorRatio;
        smallwordFont = ResManager.getFont("PortfolioScreen.setup.tableTextFont",autoResizeRatio);
        numberFont = ResManager.getFont("PortfolioScreen.setup.tableNumberFont",autoResizeRatio);
        chiFont = ResManager.getFont("PortfolioScreen.setup.tableChiTextFont",autoResizeRatio);
    }
}
