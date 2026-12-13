package com.etnet.ui.portfolio.defaultscreen.test;

import java.awt.Component;

import javax.swing.DefaultCellEditor;
import javax.swing.JCheckBox;
import javax.swing.JTable;

public class GenderCellEditor extends DefaultCellEditor {
    public GenderCellEditor(JCheckBox checkBox) {
        super(checkBox);
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        // TODO Auto-generated method stub
        return super.getTableCellEditorComponent(table, value, isSelected, row, column);
    }

}
