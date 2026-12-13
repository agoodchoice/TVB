package com.etnet.ui.sector;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;
import java.util.HashMap;
import java.util.Map;

import javax.swing.ImageIcon;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.sector.bean.IndustryDataAccess;
import com.etnet.ui.sector.bean.IndustryInfoComparator;

public class IndustryTableHeaderCellRenderer extends DefaultTableCellRenderer {
    Font tableHeaderFont = null;
    Font font;
    Color bgColor = null;
    Color fgColor = null;
    Color linkColor = null;
    Color topFiftyHeaderFGColor;
    IndustryDataAccess dataAccess;
    ImageIcon ascImage = ResManager.getIcon(StaticConst.ICON_ASC_02);
    ImageIcon descImage = ResManager.getIcon(StaticConst.ICON_DESC_02);
    ImageIcon image = new ImageIcon();
    boolean isTop5 = false;
    double autoResizeRatio = IQController.monitorRatio;

    private String industryConsType = IndustryConstituentsPanel.INDUSTRY_CONSTITUENT;

    public boolean isTop5() {
        return isTop5;
    }

    public void setTop5(boolean isTop5) {
        this.isTop5 = isTop5;
    }

    public IndustryDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(IndustryDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public IndustryTableHeaderCellRenderer(String type) {
        super();
        this.industryConsType = type;
        sortMap.put(IndustryInfoComparator.ORDERBY_INDUSTRYCODE, -1);
        sortMap.put(IndustryInfoComparator.ORDERBY_INDUSTRYNAME, 0);
        sortMap.put(IndustryInfoComparator.ORDERBY_AVGCHG, 1);
        sortMap.put(IndustryInfoComparator.ORDERBY_TURNOVER, 3);
        if (industryConsType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)) {
            sortMap.put(IndustryInfoComparator.ORDERBY_NUMOFSHHK, 4);
        } else {
            sortMap.put(IndustryInfoComparator.ORDERBY_PEROFMARKET, 4);
            sortMap.put(IndustryInfoComparator.ORDERBY_LASTDAYTURNOVER, 5);
            sortMap.put(IndustryInfoComparator.ORDERBY_LASTDAYPEROFMARKET, 6);
        }

        this.setColor();
        this.setFont();
    }

    // private int[] tempArray = { -1, 2, 3, 4, 5 };
    Map<Integer, Integer> sortMap = new HashMap<Integer, Integer>();

    public int getSortColumn() {
        if (dataAccess != null) {
            int order = dataAccess.getOrder();
            Integer columnNo = sortMap.get(order);
            if (columnNo != null)
                return columnNo;
        }
        return -1;
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        font = tableHeaderFont;
        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
        }
        this.setFont(font);
        this.setHorizontalAlignment(this.getHorizontalAlignment(column));

        if (column == getSortColumn()) {
            IQTable t = (IQTable) table;
            int width = (int) Math.rint(table.getRowHeight() * 12d / t.getBaseRowHeight());
            if (width == 0)
                width = 1;
            if (dataAccess.isAsc())
//                image.setImage(ascImage.getImage().getScaledInstance(width, width, Image.SCALE_DEFAULT));
                image.setImage(ascImage.getImage()
                           .getScaledInstance(Math.max((int) (ascImage.getIconWidth() * autoResizeRatio), 1),
                                              Math.max((int) (ascImage.getIconHeight() * autoResizeRatio), 1),
                                              Image.SCALE_DEFAULT));
            else
//                image.setImage(descImage.getImage().getScaledInstance(width, width, Image.SCALE_DEFAULT));
                image.setImage(descImage.getImage()
                               .getScaledInstance(Math.max((int) (descImage.getIconWidth() * autoResizeRatio), 1),
                                                  Math.max((int) (descImage.getIconHeight() * autoResizeRatio), 1),
                                                  Image.SCALE_DEFAULT));
            this.setIcon(image);
            this.setIconTextGap(0);

            if (isTop5) {
                this.setIcon(null);
            }

            this.setHorizontalTextPosition(SwingConstants.LEFT);
            // this.setForeground(linkColor);
        } else {
            // this.setForeground(fgColor);
            this.setIcon(null);
        }

        this.setForeground(topFiftyHeaderFGColor);

        this.setBackground(bgColor);
        this.setValue(value);
        return this;
    }

    private int getHorizontalAlignment(int column) {
        int hAlignment = SwingConstants.CENTER;
        switch (column) {
        case 0:
            hAlignment = SwingConstants.LEFT;
            break;
        case 1:
            hAlignment = SwingConstants.CENTER;
            break;
        case 2:
            hAlignment = SwingConstants.CENTER;
            break;
        case 3:
            hAlignment = SwingConstants.RIGHT;
            break;
        case 4:
            hAlignment = SwingConstants.RIGHT;
            break;
        case 5:
            if (industryConsType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)) {
                hAlignment = SwingConstants.CENTER;
            } else {
                hAlignment = SwingConstants.RIGHT;
            }
            break;
        case 6:
            hAlignment = SwingConstants.RIGHT;
            break;
        case 7:
            hAlignment = SwingConstants.CENTER;
            break;
        default:
            hAlignment = SwingConstants.CENTER;
            break;
        }
        return hAlignment;
    }

    public void setColor() {
        bgColor = ResManager.getColor("RowBGColor_1");
        fgColor = ResManager.getColor("ColumeTitleText");
        linkColor = ResManager.getColor("Bid_Text");
        topFiftyHeaderFGColor = ResManager.getColor("topFiftyHeaderFGColor");
    }

    public void setFont() {
        tableHeaderFont = ResManager.getFont("SectorScreen.TableHeaderFont", autoResizeRatio);
    }
}