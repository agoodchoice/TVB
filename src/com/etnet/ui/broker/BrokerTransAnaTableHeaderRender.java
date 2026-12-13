package com.etnet.ui.broker;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;
import java.awt.Rectangle;
import java.util.HashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.bean.IndustryAnaDataAccess;
import com.etnet.ui.broker.bean.IndustryAnaInfo;
import com.etnet.ui.componets.IQTable;

public class BrokerTransAnaTableHeaderRender extends DefaultTableCellRenderer {
    Font smallwordFont;
    Font font;
    Color grayColor;
    Color shadowColor;
    Color blackColor;
    // URL regionsImageURLtc =
    // this.getClass().getClassLoader().getResource("resource/images/regionstc.gif");
    // URL regionsImageURLsc =
    // this.getClass().getClassLoader().getResource("resource/images/regionssc.gif");
    // URL regionsImageURLeng =
    // this.getClass().getClassLoader().getResource("resource/images/regionseng.gif");

    //
    // ImageIcon regionsImageTC = new ImageIcon(regionsImageURLtc);
    // ImageIcon regionsImageSC = new ImageIcon(regionsImageURLsc);
    // ImageIcon regionsImageENG = new ImageIcon(regionsImageURLeng);

    ImageIcon regionsImageTC;
    ImageIcon regionsImageSC;
    ImageIcon regionsImageENG;

    ImageIcon ascImage = ResManager.getIcon(StaticConst.ICON_ASC_01);
    ImageIcon descImage = ResManager.getIcon(StaticConst.ICON_DESC_01);
    ImageIcon image = new ImageIcon();
    ImageIcon image2 = new ImageIcon();

    IndustryAnaDataAccess dataAccess;

    Map<Integer, Integer> sortMap = new HashMap<Integer, Integer>();

    public BrokerTransAnaTableHeaderRender() {
        setColor();
        setFont();
        sortMap.put(IndustryAnaInfo.ORDERBY_INDUSTRYAB, 0);
        sortMap.put(IndustryAnaInfo.ORDERBY_FUNDINFLOW, 1);
        sortMap.put(IndustryAnaInfo.ORDERBY_TURNOVER, 3);
        sortMap.put(IndustryAnaInfo.ORDERBY_FIVEDAYAVGTURNOVER, 4);
    }

    public IndustryAnaDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(IndustryAnaDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        font = smallwordFont;
        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
        }
        this.setFont(font);
        this.setHorizontalAlignment(SwingConstants.CENTER);

        if (column == getSortColumn()) {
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

        if (column == 2) { // table.getColumnModel().getColumn(2).getCellRenderer()
            // // System.out.println(value);
            this.setValue(null);
            IQTable t = (IQTable) table;
            Rectangle r = t.getCellRect(0, 2, false);
            if (ResManager.getLanguage() == 2) {
                image2.setImage(regionsImageTC.getImage()
                        .getScaledInstance(
                                           (r.height - 2)
                                                   * (regionsImageTC.getIconWidth() / regionsImageTC.getIconHeight()),
                                           r.height - 2, Image.SCALE_DEFAULT));
                this.setIcon(image2);
            } else if (ResManager.getLanguage() == 1) {
                image2.setImage(regionsImageSC.getImage()
                        .getScaledInstance(
                                           (r.height - 2)
                                                   * (regionsImageSC.getIconWidth() / regionsImageSC.getIconHeight()),
                                           r.height - 2, Image.SCALE_DEFAULT));
                this.setIcon(image2);
            } else {
                image2
                        .setImage(regionsImageENG
                                .getImage()
                                .getScaledInstance(
                                                   (r.height - 2)
                                                           * (regionsImageENG.getIconWidth() / regionsImageENG
                                                                   .getIconHeight()), r.height - 2, Image.SCALE_DEFAULT));
                this.setIcon(image2);
            }
        }

        return this;
    }

    public int getSortColumn() {
        if (dataAccess != null) {
            int order = dataAccess.getOrder();
            Integer columnNo = sortMap.get(order);
            if (columnNo != null)
                return columnNo;
        }
        return -1;
    }

    public void setColor() {
        grayColor = ResManager.getColor("OddRowBgColor_2");
        shadowColor = ResManager.getColor("ShadowColor");
        blackColor = ResManager.getColor("BidAskForceBar_TextColor");

        setIcon();
    }

    private void setIcon() {
        regionsImageTC = ResManager.getIcon(StaticConst.ICON_REGIONS_TC);
        regionsImageSC = ResManager.getIcon(StaticConst.ICON_REGIONS_SC);
        regionsImageENG = ResManager.getIcon(StaticConst.ICON_REGIONS_EN);

        ascImage = ResManager.getIcon(StaticConst.ICON_ASC_01);
        descImage = ResManager.getIcon(StaticConst.ICON_DESC_01);
    }

    public void setFont() {
        smallwordFont = ResManager.getFont("BrokerTransScreen.Industry.TableHeader");
    }
}
