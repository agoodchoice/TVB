package com.etnet.ui.securitylist;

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
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.securitylist.bean.SecurityDataAccess;
import com.etnet.ui.securitylist.bean.SecurityInfoComparator;

public class SecurityListTableHeaderRender extends DefaultTableCellRenderer {
    Font smallwordFont = new Font("新體明細", Font.PLAIN, 12);
    Font font;
    Color colNameBgColor = new Color(238, 238, 238);
    Color cellBorderColor = new Color(121, 139, 155);
    // URL ascImageURL = this.getClass().getClassLoader().getResource("resource/images/asc.gif");
    // URL descImageURL = this.getClass().getClassLoader().getResource("resource/images/desc.gif");
    // ImageIcon ascImage = new ImageIcon(ascImageURL);
    // ImageIcon descImage = new ImageIcon(descImageURL);
    ImageIcon ascImage = ResManager.getIcon(StaticConst.ICON_ASC_01);
    ImageIcon descImage = ResManager.getIcon(StaticConst.ICON_DESC_01);
    ImageIcon image = new ImageIcon();
    Color colNameFgColor = Color.BLACK;

    SecurityDataAccess dataAccess;

    public SecurityDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(SecurityDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    Map<Integer, Integer> sortMap = new HashMap<Integer, Integer>();

    public SecurityListTableHeaderRender() {
        sortMap.put(SecurityInfoComparator.ORDERBY_CODE, 0);
        sortMap.put(SecurityInfoComparator.ORDERBY_ENNAME, 1);
        sortMap.put(SecurityInfoComparator.ORDERBY_SCNAME, 2);
        sortMap.put(SecurityInfoComparator.ORDERBY_INDUSTRY, 3);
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

        this.setBackground(colNameBgColor);
        this.setForeground(colNameFgColor);
        this.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, cellBorderColor));
        this.setValue(value);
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
        colNameBgColor = ResManager.getColor("ColumeTitleBGColor");
        colNameFgColor = ResManager.getColor("ColumeTitleText");
        cellBorderColor = new Color(121, 139, 155); // TODO // not assign color

        ascImage = ResManager.getIcon(StaticConst.ICON_ASC_01);
        descImage = ResManager.getIcon(StaticConst.ICON_DESC_01);
    }

    public void setFont() {
        smallwordFont = ResManager.getFont("BrokerListScreen.TableHeaderNameFont");
    }
}
