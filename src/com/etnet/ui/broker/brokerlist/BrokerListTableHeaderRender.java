package com.etnet.ui.broker.brokerlist;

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
import com.etnet.ui.broker.brokerlist.bean.BrokerDataAccess;
import com.etnet.ui.broker.brokerlist.bean.BrokerInfo;
import com.etnet.ui.componets.IQTable;

public class BrokerListTableHeaderRender extends DefaultTableCellRenderer {
    Font smallwordFont;
    Font font;
    Color grayColor;
    Color shadowColor;
    Color blackColor;
    // URL ascImageURL = this.getClass().getClassLoader().getResource("resource/images/asc.gif");
    // URL descImageURL = this.getClass().getClassLoader().getResource("resource/images/desc.gif");
    // ImageIcon ascImage = new ImageIcon(ascImageURL);
    // ImageIcon descImage = new ImageIcon(descImageURL);
    ImageIcon ascImage = ResManager.getIcon(StaticConst.ICON_ASC_01);
    ImageIcon descImage = ResManager.getIcon(StaticConst.ICON_DESC_01);
    ImageIcon image = new ImageIcon();

    BrokerDataAccess dataAccess;

    public BrokerDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(BrokerDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    Map<Integer, Integer> sortMap = new HashMap<Integer, Integer>();

    public BrokerListTableHeaderRender() {
        sortMap.put(BrokerInfo.ORDERBY_CODE, 0);
        sortMap.put(BrokerInfo.ORDERBY_ENGNAME, 1);
        sortMap.put(BrokerInfo.ORDERBY_CHINAME, 2);
        sortMap.put(BrokerInfo.ORDERBY_REGION, 3);
        sortMap.put(BrokerInfo.ORDERBY_SCNAME, 4);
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

    public void setFont() {
        smallwordFont = ResManager.getFont("BrokerScreen.titleBarLabelText");
    }

    public void setColor() {
        grayColor = ResManager.getColor("BrokerScreen.titleBarBGColor");
        blackColor = ResManager.getColor("BrokerScreen.titleBarFGColor");
        ascImage = ResManager.getIcon(StaticConst.ICON_ASC_01);
        descImage = ResManager.getIcon(StaticConst.ICON_DESC_01);
        shadowColor = new Color(121, 139, 155);
    }
}
