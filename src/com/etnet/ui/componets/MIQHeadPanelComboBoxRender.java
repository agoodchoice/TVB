package com.etnet.ui.componets;

import java.awt.Component;
import java.awt.Dimension;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;

public class MIQHeadPanelComboBoxRender extends DefaultListCellRenderer {
    private static final long serialVersionUID = 1L;
    public static double ratio;

    public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected,
            boolean cellHasFocus) {
        Component component = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        component.setPreferredSize(new Dimension(list.getWidth(), (int) (ratio * 14)));
        return component;
    }

}
