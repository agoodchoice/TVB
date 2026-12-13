package com.etnet.ui.futures.futuresquotation;

public class DualQuotationTableModel extends QuotationTableModel {

    public DualQuotationTableModel(boolean showAOrBTable) {
        super(showAOrBTable);
    }

    public int getColumnCount() {
        if (showAOrBTable) {
            return 13;
        } else {
            return 14;
        }
    }

    public int getRowCount() {
        return 7;
    }
}
