package com.etnet.ui.miq.medfutures.dualquote;

import info.clearthought.layout.TableLayout;

import java.awt.Dimension;

import javax.swing.JTable;

import com.etnet.ui.miq.medfutures.futuresquotation.MedFutureTablePanel;

public class MedFutureTablePanel4DQ extends MedFutureTablePanel {

    private static final long serialVersionUID = 1L;

    public MedFutureTablePanel4DQ(MedSingleFuturePanel4DQ outterPanel, boolean showAOrBTable) {
        super(outterPanel, showAOrBTable);
    }

    public void createGUI() {
        double[][] size = { { TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(table, "0,0");

        table.setModel(model);
        table.setDefaultRenderer(Object.class, renderer);
        table.setRowHeight(15);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setRowSelectionAllowed(false);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        setTableColumnWidth();

        super.tableActionListener();
    }
}
