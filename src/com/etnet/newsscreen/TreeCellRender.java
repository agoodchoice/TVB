package com.etnet.newsscreen;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;

import javax.swing.ImageIcon;
import javax.swing.JTree;
import javax.swing.tree.DefaultTreeCellRenderer;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;

/**
 * @classname : TreeCellRender.java
 * @author : chris
 * @version :
 * @data : 2010-7-23
 */
class TreeCellRender extends DefaultTreeCellRenderer {
    // private ImageIcon treeCellIc = new
    // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/tree.gif"));
    private ImageIcon treeCellIc = ResManager.getIcon(StaticConst.ICON_TREE);
    private boolean selected = true;
    double autoResizeRatio = IQController.monitorRatio;
    ImageIcon treeCellIc1=new ImageIcon();

    public Component getTreeCellRendererComponent(JTree tree, Object value, boolean sel, boolean expanded,
            boolean leaf, int row, boolean hasFocus) {
        super.getTreeCellRendererComponent(tree, value, sel, expanded, leaf, row, hasFocus);

        setIcon(treeCellIc1);
        treeCellIc1. setImage(treeCellIc.getImage()
                .getScaledInstance(Math.max((int) (treeCellIc.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (treeCellIc.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));

        if (!selected) {
            setBackground(Color.WHITE);
        }
        Font treeFont = null;
        switch (NewsScreen.state_I) {
        case NewsScreen.STATE_ETNEWS_ENG:
        case NewsScreen.STATE_HKEX_ENG:
            treeFont = new Font("Arial", Font.PLAIN, (int)(12*autoResizeRatio));
            break;

        default:
            treeFont = new Font("PMingLiU", Font.PLAIN, (int)(12*autoResizeRatio));
            break;
        }
        this.setFont(treeFont);
        return this;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }
}
