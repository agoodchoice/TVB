package com.etnet.ui.miq.medportfolio.defaultscreen;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;
import java.util.HashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQCheckBox;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.portfolio.defaultscreen.bean.PortfolioDataAccess;

public class MedPortfolioTableHeaderRenderer extends DefaultTableCellRenderer {
    PortfolioDataAccess dataAccess;

    Font smallwordFont;
    Font font;
    Color grayColor;
    Color shadowColor;
    Color blackColor;
    Color confirmColor = new Color(255, 255, 102);
    // URL ascImageURL = this.getClass().getClassLoader().getResource("resource/images/asc.gif");
    // URL descImageURL = this.getClass().getClassLoader().getResource("resource/images/desc.gif");
    // ImageIcon ascImage = new ImageIcon(ascImageURL);
    // ImageIcon descImage = new ImageIcon(descImageURL);
    ImageIcon ascImage = ResManager.getIcon(StaticConst.ICON_ASC_01);
    ImageIcon descImage = ResManager.getIcon(StaticConst.ICON_DESC_01);
    ImageIcon image = new ImageIcon();

    Map<String, Integer> sortMap = new HashMap<String, Integer>();
    IQCheckBox checkBox = new IQCheckBox();
    IQLabel checkBoxLabel = new IQLabel();
    boolean isAutoResize = true;

    public MedPortfolioTableHeaderRenderer() {
        checkBoxLabel.setLayout(new BorderLayout());
        checkBoxLabel.add(checkBox, BorderLayout.CENTER);
        setColor();
        setFont();
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        font = smallwordFont;
        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            if (isAutoResize) {
                font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
            }
        }
        this.setFont(font);
        this.setHorizontalAlignment(SwingConstants.CENTER);

        // System.out.println("table header ratio=" + ((IQTable) table).getRatio());

        if (column == 0 && "checkbox".equals(dataAccess.getColumnRealName(0))) {
            if (dataAccess.getDataMode() != PortfolioDataAccess.NEW_ORDER_MODE) {
                checkBox.setHorizontalAlignment(SwingConstants.CENTER);
                checkBox.setBackground(grayColor);
                checkBoxLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, shadowColor));
                if (dataAccess != null && dataAccess.isAllSelected())
                    checkBox.setSelected(true);
                else
                    checkBox.setSelected(false);
                return checkBoxLabel;
            } else if (dataAccess.getDataMode() == PortfolioDataAccess.NEW_ORDER_MODE) {
                this.setBackground(confirmColor);
                this.setForeground(blackColor);
                this.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, shadowColor));
                this.setValue(value);
                this.setIcon(null);
                return this;
            }
            // else if (dataAccess.getDataMode() == PortfolioDataAccess.ORDERMODE) {
            // this.setBackground(confirmColor);
            // this.setForeground(blackColor);
            // this.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, shadowColor));
            // this.setValue(null);
            // this.setIcon(null);
            // return this;
            // }
        }

        if (dataAccess.getDataMode() == PortfolioDataAccess.SHOW_ORDER_MODE && column == getSortColumn()) {
            IQTable t = (IQTable) table;
            int width = (int) Math.rint(table.getRowHeight() * 12d / t.getBaseRowHeight());
            if (width == 0)
                width = 1;
            if (dataAccess.isAsc())
                image.setImage(ascImage.getImage().getScaledInstance(width, width, Image.SCALE_DEFAULT));
            else
                image.setImage(descImage.getImage().getScaledInstance(width, width, Image.SCALE_DEFAULT));
            this.setIcon(image);
            this.setIconTextGap(0);
            this.setHorizontalTextPosition(SwingConstants.LEFT);
        } else {
            this.setIcon(null);
        }

        this.setBackground(grayColor);
        this.setForeground(blackColor);
        this.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, shadowColor));
        this.setValue(value);
        return this;
    }

    public int getSortColumn() {
        if (dataAccess != null) {
            return dataAccess.getOrderColumn();
        }
        return -1;
    }

    public void setColor() {
        grayColor = ResManager.getColor("portFolioColume_Title_BG");
        shadowColor = ResManager.getColor("TableTitleBorderColor");
        blackColor = ResManager.getColor("Colume_Title_Text");
        confirmColor = ResManager.getColor("Summary_BG");

        ascImage = ResManager.getIcon(StaticConst.ICON_ASC_01);
        descImage = ResManager.getIcon(StaticConst.ICON_DESC_01);
    }

    public void setFont() {
        smallwordFont = ResManager.getFont("MiqPortfolioScreen.TablePanelHeaderRenderer.SmallwordFont");
    }

    public void setZoomFont(int fontVal) {
        setFont();
        smallwordFont = new Font(smallwordFont.getName(), smallwordFont.getStyle(), fontVal);
    }

    public PortfolioDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(PortfolioDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public boolean isAutoResize() {
        return isAutoResize;
    }

    public void setAutoResize(boolean isAutoResize) {
        this.isAutoResize = isAutoResize;
    }

}
