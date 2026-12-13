package com.etnet.ui.miq.medfutures.futuresquotation;

import info.clearthought.layout.TableLayout;

import java.util.List;

import javax.swing.SwingUtilities;

import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.futures.futuresquotation.bean.QuotationInfo;
import com.etnet.ui.futures.futuresquotation.vcm.SingleFutureVCMTabPanel;
import com.etnet.ui.translog.Util;

public class MedFutureVCMPanel extends SingleFutureVCMTabPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private MedSingleFuturePanel medSingleFuturePanel;

    public MedFutureVCMPanel(Screen screen, MedSingleFuturePanel medSingleFuturePanel) {
        super(screen);
        this.medSingleFuturePanel = medSingleFuturePanel;
    }

    @Override
    protected void createGUI0() {
        table.setBaseRowHeight(15);
        headerPanel.setLayout(new TableLayout(new double[][] { { 3, TableLayout.FILL }, { TableLayout.FILL } }));
        headerPanel.add(headerTitleLabel, "1,0");
        nullPanel.setLayout(new TableLayout(new double[][] { {TableLayout.FILL }, {TableLayout.FILL } }));
        nullPanel.add(nullLabel, "0,0");
        nullLabel.setHorizontalAlignment(IQLabel.CENTER);
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL, 0.09 }, { 0.16, TableLayout.FILL } }));
        this.add(headerPanel, "0,0");
        doLayoutVCM(false);
    }

    @Override
    public QuotationInfo getData(boolean isTPlus1, int index) {
        return medSingleFuturePanel.getDataAccess().getData(index);
    }

    @Override
    public List<String> getMonthList(boolean isTPlus1) {
        return medSingleFuturePanel.getDataAccess().getMonthCodeList();
    }

    @Override
    protected void setTableColumnWidth() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                Util.setColumnWidth(table, new int[] { 103, 75, 95, 95, 95 });
            }
        });
    }

    @Override
    public void setFont() {
        wordFont = ResManager.getFont("MiqFuturesScreen.TablePanelCellRenderer.WordFont");
        valueFont = ResManager.getFont("MiqFuturesScreen.TablePanelCellRenderer.NumberFont");
        this.headerTitleLabel.setBaseFont(wordFont);
        this.nullLabel.setBaseFont(wordFont);
    }

}
