package com.etnet.newsscreen;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.ImageIcon;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;

/**
 * @classname : AlertCellRender.java
 * @author : chris
 * @version :
 * @data : 2010-7-9
 */
public class AlertCellRender extends DefaultTableCellRenderer {

    // ImageIcon icon = new ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/delete.gif"));
    ImageIcon icon = ResManager.getIcon(StaticConst.ICON_DEL_02);

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        setOpaque(true);
        setHorizontalAlignment(SwingConstants.LEFT);
        Color headerColor = ResManager.getColor("N_TextColr");
        Color headerBGColor = ResManager.getColor("N_AlertHDColor");
        Color tableColor = ResManager.getColor("NewsScreen.Text");
        Color tableBGColor1 = ResManager.getColor("N_AlertTableColor1");
        Color tableBGColor2 = ResManager.getColor("N_AlertTableColor2");
        Font font = ResManager.getFont("N_AlertFont", ResManager.TC);
        this.setFont(font);

        if (row < 0) {
            this.setForeground(headerColor);
            this.setBackground(headerBGColor);
        } else {
            if (row % 2 == 0) {
                this.setBackground(tableBGColor1);
            } else {
                this.setBackground(tableBGColor2);
            }
            this.setForeground(tableColor);
        }

        this.setText("");
        this.setIcon(null);
        if (column == 4 && row > -1) {
            setIcon(icon);
            setHorizontalAlignment(SwingConstants.CENTER);
        }
        if (value != null) {
            setText((String) value);
        }
        return this;
    }

}
