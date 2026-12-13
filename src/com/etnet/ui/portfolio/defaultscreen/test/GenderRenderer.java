package com.etnet.ui.portfolio.defaultscreen.test;

/**
 * GenderRender.java
 */
import java.awt.Component;

import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

public class GenderRenderer extends JComboBox implements TableCellRenderer {

    public GenderRenderer() {
        super();
        addItem("请选择表名");
        addItem("请选择列名");
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {

        if (isSelected) {
            setForeground(table.getSelectionForeground());
            super.setBackground(table.getSelectionBackground());
        } else {
            setForeground(table.getForeground());
            setBackground(table.getBackground());
        }

        if (column == 1)
            this.setSelectedIndex(0);
        else
            this.setSelectedIndex(1);
        return this;
    }
}
