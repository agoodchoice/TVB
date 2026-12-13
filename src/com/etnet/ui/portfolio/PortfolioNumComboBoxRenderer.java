package com.etnet.ui.portfolio;

import java.awt.Component;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;

import com.etnet.ui.ResManager;
import com.etnet.ui.translog.Util;

/*****************************************************/
public class PortfolioNumComboBoxRenderer extends DefaultListCellRenderer {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    public PortfolioNumComboBoxRenderer() {
    }

    public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected,
            boolean cellHasFocus) {
        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        if (index == Util.getPortfolioAShareCode() - 1) {
            setForeground(ResManager.getColor("PortfolioScreen.aShareNameLabelFg"));
        } else {
            setForeground(list.getForeground());
        }
        if (value != null) {
            this.setText(value.toString());
        }
        return this;
    }
}
/*****************************************************/
