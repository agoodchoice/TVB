package com.etnet.newsscreen;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.TableCellRenderer;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;

/**
 * @classname : NewsTableCellRender.java
 * @author : chris
 * @version :
 * @data : 2010-6-4
 */

public class HLTableCellRender extends JLabel implements TableCellRenderer {
	double autoResizeRatio = IQController.monitorRatio;
    ImageIcon mynewsOnIc = ResManager.getIcon(StaticConst.ICON_FOLDER_ON);
    
    ImageIcon mynewsOffIc = ResManager.getIcon(StaticConst.ICON_FOLDER_OFF);

    int[] eng = { (int)(12*autoResizeRatio), (int)(13*autoResizeRatio), (int)(14*autoResizeRatio), (int)(16*autoResizeRatio), (int)(18*autoResizeRatio) };
    int[] chi = { (int)(12*autoResizeRatio), (int)(13*autoResizeRatio), (int)(15*autoResizeRatio), (int)(16*autoResizeRatio), (int)(18*autoResizeRatio) };
    Font engFont = new Font("Arial", Font.PLAIN, 14);
    Font chiFont = new Font("PMingLiU", Font.PLAIN, 15);

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        setOpaque(true);
        setHorizontalAlignment(SwingConstants.LEFT);
        if (value instanceof String) {
            String vaulueString = (String) value;
            if (vaulueString.split("---").length == 1) {
                // System.err.println("news headline table : " + vaulueString);
            }
            if (vaulueString.split("---").length <= 1)
                return null;
            String isContentReady = vaulueString.split("---")[0];
            String headLine = vaulueString.split("---")[1];
            this.setText(headLine);
            if (isContentReady.equals("true")) {
                this.setForeground(ResManager.getColor("NewsScreen.TextColor"));
            } else {
                this.setForeground(ResManager.getColor("ContentNReadyColor"));
            }
            this.setIcon(null);

        } // Not supposed to happen
        else if (value instanceof Icon) {
            this.setText(null);
            this.setIcon((Icon)value);
//            this.setIcon(mynewsOnIc);
//            mynewsOnIc. setImage(mynewsOnIc.getImage()
//                    .getScaledInstance(Math.max((int) (mynewsOnIc.getIconWidth() * autoResizeRatio), 1),
//                                       Math.max((int) (mynewsOnIc.getIconHeight() * autoResizeRatio), 1),
//                                       Image.SCALE_DEFAULT));
           
        } else if (value == null) {
            this.setText(null);
            this.setIcon(null);
        }
        if (isSelected) {
            this.setBackground(ResManager.getColor("ContentBGColor"));
            // this.setForeground(selectedColor);
        } else {
            this.setBackground(Color.WHITE);
        }
        Font font = null;
        this.setFont(ResManager.getFont("NewsHeadLineFont",autoResizeRatio));
        switch (NewsScreen.state_I) {
        case NewsScreen.STATE_ETNEWS_ENG:
        case NewsScreen.STATE_HKEX_ENG:
            font = new Font(engFont.getFontName(), Font.PLAIN, eng[NewsScreen.fontIndex]);
            break;
        case NewsScreen.STATE_NEWS_SEARCH:
            if (column < 3) {
                font = new Font(engFont.getFontName(), engFont.getStyle(), eng[NewsScreen.fontIndex]);
            } else {
                font = new Font(chiFont.getFontName(), chiFont.getStyle(), chi[NewsScreen.fontIndex]);
            }
            break;
        default:
            if (column < 4) {
                font = new Font(engFont.getFontName(), engFont.getStyle(), eng[NewsScreen.fontIndex]);
            } else {
                font = new Font(chiFont.getFontName(), chiFont.getStyle(), chi[NewsScreen.fontIndex]);
            }
            break;
        }

        if (font != null) {
            this.setFont(font);
        }
        repaint();
        return this;
    }

    public void setFont() {

    }

}
