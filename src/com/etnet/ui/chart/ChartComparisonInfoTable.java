package com.etnet.ui.chart;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.EventObject;
import java.util.List;

import javax.swing.Icon;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellEditor;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.translog.Util;

/**
 * lost focus will cancel editingCanceled, only editingStopped when press 'Enter' key
 * 
 * @author shine
 */
public class ChartComparisonInfoTable extends JTable {
    private static final long serialVersionUID = 1L;

    private List<CellValueChangedListener> cellValueListenerList;

    public ChartComparisonInfoTable(List<ComparisonCodeInfo> dataList) {
        super();
        this.setDataList(dataList);
        this.setModel(new ChartComparisonInfoTableModel());
        DefaultTableCellRenderer defaultRenderer = new ChartComparisonInfoTableRenderer();
        this.setDefaultRenderer(Object.class, defaultRenderer);
        this.setOpaque(false);
        this.setRowHeight(18);
        this.setShowGrid(false);
        this.setRowSelectionAllowed(false);
        this.setColumnSelectionAllowed(false);
        this.setCellSelectionEnabled(false);
        this.getTableHeader().setDefaultRenderer(defaultRenderer);
        this.getTableHeader().setResizingAllowed(false);
        this.getTableHeader().setReorderingAllowed(false);
        this.setFocusable(false);
        this.addMouseListener(new MouseAdapter() {

            public void mouseClicked(MouseEvent e) {
                processMouseClicked(e);
            }

        });
        textInputActionListener = new ActionListener() {

            public void actionPerformed(ActionEvent e) {
                if (isEditing()) {
                    isTrueForInput = true;
                }
            }

        };
        focusListener = new FocusListener() {

            public void focusGained(FocusEvent e) {

            }

            public void focusLost(FocusEvent e) {// popup msg时，也会focusLost
                if (ChartComparisonInfoTable.this.isEditing()) {
                    if (!popMsg) {
                        ChartComparisonInfoTable.this.getCellEditor().cancelCellEditing();
                    }
                }
            }

        };
    }

    public void refreshData() {
        ((AbstractTableModel) getModel()).fireTableDataChanged();
    }

    private void processMouseClicked(MouseEvent e) {
        int row = rowAtPoint(e.getPoint());
        int column = columnAtPoint(e.getPoint());
        if (row >= 0) {
            if (column == 0) {
                if (row != 0) {// first row no close action
                    if (getModel() instanceof ChartComparisonInfoTableModel) {
                        ((ChartComparisonInfoTableModel) getModel()).removeRow(row);
                    }
                }
            } else if (column == 1) {
                editRow = row;
                editCellAt(row, 2);
            } else {
                if (this.isEditing()) {
                    this.getCellEditor().cancelCellEditing();
                }
            }
        }
    }

    public boolean editCellAt(int row, int column, EventObject e) {
        boolean result = true;
        if (!isEditing()) {
            result = super.editCellAt(row, column, e);
        } else if (getEditingRow() != row || getEditingColumn() != column) {
            getCellEditor().cancelCellEditing();
            result = super.editCellAt(row, column, e);
        }
        if (isEditing() && getEditorComponent() instanceof JTextField) {
            JTextField editor = (JTextField) getEditorComponent();
            editor.requestFocusInWindow();
            editor.selectAll();
            editor.addFocusListener(focusListener);
            editor.addActionListener(textInputActionListener);
            editor.setAlignmentY(JTextField.TOP);
            if (valueFont != null) {
                editor.setFont(valueFont);
            }
        }
        return result;
    }

    boolean popMsg = false;
    boolean isContinueEdiding = false;
    boolean isAvoidNext = false; // when editor.getCellEditorValue().equals(""), This method will be call twice.

    public void editingStopped(ChangeEvent e) {
        if (!isTrueForInput) {
            return;
        }
        isTrueForInput = false;
        if (isAvoidNext) {
            isAvoidNext = false;
            return;
        }
        TableCellEditor editor = getCellEditor();
        if (editor != null) {
            Object value = editor.getCellEditorValue();
            if (value.equals("")) {
                isAvoidNext = true;
            }
            setValueAt(value, editingRow, editingColumn);
            if (!isContinueEdiding) {
                removeEditor();
                editRow = -2;
            }
        }
    }

    public void editingCanceled(ChangeEvent e) {
        super.editingCanceled(e);
        editRow = -2;
        fireEditCanceled();
    }

    public Color getCellForeground(int row, int column) {
        return Color.black;
    }

    private static Font defaultFont = new Font("Tohamo", Font.PLAIN, 11);
    public static final int[] widths = new int[] { 10, 10, 45, 75, 60, 60, 80, 60, 70, 60, 70 };
    private static final String[] columnNames = { "", "", "代号", "名称", "现价", "累积变动", "累积变动率%", "最高", "", "最低", "" };

    private List<ComparisonCodeInfo> dataList;
    private int editRow = -2;
    private DateFormat dateFormat = ETChartUtil.getDateFormat_GMT8("dd/MM/yyyy");
    private NumberFormat doubleFormat = new DecimalFormat("0.000");
    private Icon closeIcon;
    private Icon editIcon;
    private Font headerFont;
    private Font valueFont;
    private FocusListener focusListener;
    private ActionListener textInputActionListener;
    boolean isTrueForInput = false;// make sure only answer once when confirm input

    public List<ComparisonCodeInfo> getDataList() {
        return dataList;
    }

    public void setDataList(List<ComparisonCodeInfo> dataList) {
        this.dataList = dataList;
        refreshData();
    }

    public DateFormat getDateFormat() {
        return dateFormat;
    }

    public void setDateFormat(DateFormat dateFormat) {
        this.dateFormat = dateFormat;
    }

    public NumberFormat getDoubleFormat() {
        return doubleFormat;
    }

    public void setDoubleFormat(NumberFormat doubleFormat) {
        this.doubleFormat = doubleFormat;
    }

    public Icon getCloseIcon() {
        return closeIcon;
    }

    public void setCloseIcon(Icon closeIcon) {
        this.closeIcon = closeIcon;
    }

    public Icon getEditIcon() {
        return editIcon;
    }

    public void setEditIcon(Icon editIcon) {
        this.editIcon = editIcon;
    }

    public Font getHeaderFont() {
        return headerFont;
    }

    public void setHeaderFont(Font headerFont) {
        this.headerFont = headerFont;
    }

    public Font getValueFont() {
        return valueFont;
    }

    public void setValueFont(Font valueFont) {
        this.valueFont = valueFont;
    }

    protected boolean isEmptyStr(String str) {
        return str == null || str.trim().length() == 0;
    }

    protected void popupMsg(String msg) {
        popMsg = true;
        Util.showMessageDialog(this, msg);
        popMsg = false;
    }

    protected boolean popupConfirmMsg(String msg) {
        return Util.showYesNoOptionDialog(this, msg) == 0;// YES_OPTION is 0
    }

    public void fireEditCanceled() {
        if (cellValueListenerList == null) {
            return;
        }
        for (int i = 0; i < cellValueListenerList.size(); i++) {
            cellValueListenerList.get(i).cellEditCanceled();
        }
    }

    public void fireCellValueChanged(int row, int column, Object oldValue, Object newValue) {
        if (cellValueListenerList == null) {
            return;
        }
        for (int i = 0; i < cellValueListenerList.size(); i++) {
            cellValueListenerList.get(i).cellValueChanged(row, column, oldValue, newValue);
        }
    }

    public void fireRowRemoved(int row, Object oldRowValue) {
        if (cellValueListenerList == null) {
            return;
        }
        for (int i = 0; i < cellValueListenerList.size(); i++) {
            cellValueListenerList.get(i).rowRemoved(row, oldRowValue);
        }
    }

    static interface CellValueChangedListener {
        /**
         * @Note Here the value is the cellValue
         */
        public void cellValueChanged(int row, int column, Object oldValue, Object newValue);

        /**
         * @Note Here the value is the rowValue
         */
        public void rowRemoved(int row, Object oldRowValue);

        public void cellEditCanceled();
    }

    public void addCellValueChangedListener(CellValueChangedListener l) {
        if (cellValueListenerList == null) {
            cellValueListenerList = new ArrayList<CellValueChangedListener>();
        }
        if (!cellValueListenerList.contains(l)) {
            cellValueListenerList.add(l);
        }
    }

    public void removeCellValueChangedListener(CellValueChangedListener l) {
        if (cellValueListenerList == null) {
            return;
        }
        cellValueListenerList.remove(l);
    }

    class ChartComparisonInfoTableModel extends AbstractTableModel {
        private static final long serialVersionUID = 1L;

        public ChartComparisonInfoTableModel() {
        }

        public int getRowCount() {
            if (dataList != null) {
                return Math.max(1, dataList.size());
            }
            return 1;
        }

        public int getColumnCount() {
            return columnNames.length;
        }

        public String getColumnName(int i) {
            return columnNames[i];
        }

        public Object getValueAt(int rowIndex, int columnIndex) {
            if (columnIndex == 0 || columnIndex == 1 || dataList == null) {
                return null;
            }
            if (rowIndex < 0 || rowIndex >= dataList.size()) {
                return null;
            }
            ComparisonCodeInfo rowData = dataList.get(rowIndex);
            switch (columnIndex) {
            case 2: {
                return rowData.getCode();
            }
            case 3: {
                return rowData.getName();
            }
            case 4: {
                return rowData.getCurPrice();
            }
            case 5: {
                return rowData.getChange();
            }
            case 6: {
                return rowData.getPercentChange();
            }
            case 7: {
                return rowData.getHighPrice();
            }
            case 8: {
                return rowData.getHighDate();
            }
            case 9: {
                return rowData.getLowPrice();
            }
            case 10: {
                return rowData.getLowDate();
            }
            }
            return null;
        }

        public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
            isContinueEdiding = false;
            if (rowIndex == -1 || columnIndex != 2) {
                super.setValueAt(aValue, rowIndex, columnIndex);
            }
            // TODO validate the code is correct
            Object oldValue = getValueAt(rowIndex, columnIndex);
            if (isEmptyStr((String) oldValue) && isEmptyStr((String) aValue)) {
                fireEditCanceled();
                return;
            }
            if (oldValue != null && oldValue.equals(aValue)) {
                fireEditCanceled();
                return;
            }
            if (isEmptyStr((String) aValue)) {
                popupMsg("Please input a code.");
                isContinueEdiding = true;
                return;
            }
            for (int i = 0; i < dataList.size(); i++) {
                if (i != rowIndex) {
                    if (dataList.get(i).getCode().equals(aValue)) {
                        popupMsg("The code has been compared.");
                        return;
                    }
                }
            }
            if (!StaticDataController.isValidSecCode((String) aValue)) {
                popupMsg("Please input valid code.");
                isContinueEdiding = true;
                return;
            }
            dataList.get(rowIndex).setCode(String.valueOf(aValue));
            fireCellValueChanged(rowIndex, columnIndex, oldValue, aValue);
        }

        public boolean isCellEditable(int row, int col) {
            if (row == editRow && col == 2) {
                return true;
            }
            return false;
        }

        public void removeRow(int row) {
            if (dataList == null || row >= dataList.size()) {
                return;
            }
            ComparisonCodeInfo oldValue = dataList.get(row);
            if (oldValue != null && !isEmptyStr(oldValue.getCode())) {
                boolean answer = popupConfirmMsg("Are you sure to remove " + oldValue.getCode());
                if (answer == false) {
                    return;
                }
            }
            dataList.remove(row);
            fireTableDataChanged();
            fireRowRemoved(row, oldValue);
        }
    }

    class ChartComparisonInfoTableRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        ChartComparisonInfoTableRenderer() {
            setOpaque(false);
        }

        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            setForeground(getCellForeground(row, column));
            // set text
            this.setText(null);
            if (value != null) {
                if (value instanceof Date && getDateFormat() != null) {
                    this.setText(getDateFormat().format(value));
                } else if (value instanceof Double && getDoubleFormat() != null) {
                    if (column == 6) {
                        this.setText(getDoubleFormat().format(((Double) value).doubleValue() * 100) + "%");
                    } else {
                        this.setText(getDoubleFormat().format(value));
                    }
                } else {
                    this.setText(String.valueOf(value));
                }
            }
            // set icon
            setIcon(null);
            if (row >= 0) {
                if (column == 0) {
                    if (row != 0) {// first row no close action
                        setIcon(getCloseIcon());
                    }
                } else if (column == 1) {
                    setIcon(getEditIcon());
                }
            }
            // setFont
            if (row == -1) {
                if (getHeaderFont() != null) {
                    setFont(getHeaderFont());
                } else {
                    setFont(defaultFont);
                }
            } else {
                if (getValueFont() != null) {
                    setFont(getValueFont());
                } else {
                    setFont(defaultFont);
                }
            }
            // set align
            if (column == 4 || column == 5 || column == 6 || column == 7 || column == 9) {
                this.setHorizontalAlignment(SwingConstants.RIGHT);
            } else if (column == 0 || column == 1 || column == 8 || column == 10) {
                this.setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                this.setHorizontalAlignment(SwingConstants.LEFT);
            }
            return this;
        }
    }

    // public static void main(String[] args) {
    // List<ComparisonCodeInfo> dataList = new java.util.ArrayList<ComparisonCodeInfo>();
    // ComparisonCodeInfo data = new ComparisonCodeInfo();
    // data.setCode("00005");
    // data.setName("汇丰控股");
    // data.setCurPrice(80.95);
    // data.setChange(-0.606);
    // data.setPercentChange(-28.852);
    // data.setHighPrice(81.45);
    // data.setHighDate(new java.util.Date("11/23/2009"));
    // data.setLowPrice(81.8);
    // data.setLowDate(new java.util.Date("03/25/2009"));
    // dataList.add(data);
    // data = new ComparisonCodeInfo();
    // data.setCode("HSI");
    // data.setName("恒生指数");
    // data.setCurPrice(20324.96);
    // data.setChange(-213.52);
    // data.setPercentChange(-12.321);
    // data.setHighPrice(20325.16);
    // data.setHighDate(new java.util.Date("11/23/2009"));
    // data.setLowPrice(20200.12);
    // data.setLowDate(new java.util.Date("11/13/2009"));
    // dataList.add(data);
    // ChartComparisonInfoTable table = new ChartComparisonInfoTable(dataList) {
    // Color headerColor = new Color(140, 140, 140);
    // public Color getCellForeground(int row, int column) {
    // if (row == -1) {
    // return headerColor;
    // }
    // if (column == 2 || column == 3) {
    // if (row == 0) {
    // return Color.red;
    // } else if (row == 1) {
    // return Color.green;
    // }
    // }
    // return super.getCellForeground(row, column);
    // }
    // };
    // com.etnet.ui.translog.Util.setColumnWidth(table, widths);
    // javax.swing.JPanel contentPane = new javax.swing.JPanel();
    // contentPane.setLayout(new java.awt.BorderLayout());
    // contentPane.add(table.getTableHeader(), java.awt.BorderLayout.NORTH);
    // contentPane.add(table, java.awt.BorderLayout.CENTER);
    // javax.swing.JFrame frame = new javax.swing.JFrame();
    // frame.setContentPane(contentPane);
    // frame.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);
    // frame.pack();
    // frame.setVisible(true);
    // }
}
