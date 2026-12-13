package com.etnet.ui.miq.medsinglequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.commchart.panel.GenerateTimeRange;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.singlequote.FiveMinChartPanel;
import com.etnet.ui.singlequote.SendFiveMinChartReq;
import com.etnet.ui.singlequote.TransactionChart;

public class MedChartTabPanel_CBBC extends TabPanel {
    private MedTransactionChart transactionChartPanel;
    private FiveMinChartPanel fiveMinChartPanel;
    private MedSummaryDataPanel_WarCBBC summaryDataPanel_CBBC;
    private MedRelatedSecPanel relatedSecPanel;
    private String currentCode = "";

    public void regFieldsToScreen(boolean bSubmit) {
        transactionChartPanel.regFieldsToScreen(bSubmit);
        fiveMinChartPanel.regFieldsToScreen(bSubmit);
        summaryDataPanel_CBBC.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        transactionChartPanel.unRegFieldsToScreen(bSubmit);
        fiveMinChartPanel.unRegFieldsToScreen(bSubmit);
        summaryDataPanel_CBBC.unRegFieldsToScreen(bSubmit);
    }

    public MedChartTabPanel_CBBC(Screen screen) {
        super(screen);
    }

    protected void createGUI() {
        transactionChartPanel = new MedTransactionChart(screen);
        fiveMinChartPanel = new FiveMinChartPanel();
        fiveMinChartPanel.setScreen(screen);
        summaryDataPanel_CBBC = new MedSummaryDataPanel_WarCBBC(screen);
        relatedSecPanel = new MedRelatedSecPanel(screen);

        final double BH = 290d;
        double[][] layoutSize = new double[][] { { TableLayoutConstants.FILL },
                { 120 / BH, 1, TableLayoutConstants.FILL, 36 / BH, 18 / BH } };
        setLayout(new TableLayout(layoutSize));

        this.add(transactionChartPanel, "0, 0");
        this.add(fiveMinChartPanel, "0, 2");
        this.add(summaryDataPanel_CBBC, "0, 3");
        this.add(relatedSecPanel, "0, 4");

        this.setColor();
    }

    public TransactionChart getTransactionChartPanel() {
        return transactionChartPanel;
    }

    public void setColor() {
        this.setBackground(ResManager.getColor("GridLineColor"));
        transactionChartPanel.setColor();
        fiveMinChartPanel.setColor();
        summaryDataPanel_CBBC.setColor();
        relatedSecPanel.setColor();
    }

    public MedRelatedSecPanel getRelatedSecPanel() {
        return relatedSecPanel;
    }

    public void setFont() {
        transactionChartPanel.setFont();
        fiveMinChartPanel.setFont();
        summaryDataPanel_CBBC.setFont();
        relatedSecPanel.setFont();
    }

    public void setText() {
        transactionChartPanel.setText();
        fiveMinChartPanel.setText();
        summaryDataPanel_CBBC.setText();
        relatedSecPanel.setText();
    }

    public void refresh(DataStruct obj) {
        if (obj == null)
            return;
        fiveMinChartPanel.refresh(obj);
    }

    public void changeSecCode() {
        if (isActive()) {
            ((SendFiveMinChartReq) screen).unsubFiveChart(currentCode);
            ((SendFiveMinChartReq) screen).subFiveChart(screen.getCode());
            currentCode = screen.getCode();

            if (!relatedSecPanel.isActive()) {
                relatedSecPanel.setActive(true);
            }

            relatedSecPanel.changeSecCode(screen.getCode());
            transactionChartPanel.changeSecCode(screen.getCode());
        }
    }

    public void active() {
        if (!isActive()) {
            regFieldsToScreen(true);

            currentCode = screen.getCode();
            fiveMinChartPanel.singleChart.setDateList(GenerateTimeRange.generateStockTimeRange(currentCode, 5));
            fiveMinChartPanel.singleChart1.setDateList(GenerateTimeRange.generateFutureTimeRange("HSI", 5));
            ((SendFiveMinChartReq) screen).subFiveChart(screen.getCode());

            relatedSecPanel.active();
            transactionChartPanel.active();

            this.setActive(true);
        }
    }

    public void inactive() {
        if (isActive()) {
            unRegFieldsToScreen(true);

            // Note: can't remove request here, otherwise, lead to other panel can't receive data.
            // ((SendFiveMinChartReq) screen).unsubFiveChart(currentCode);

            relatedSecPanel.inactive();
            transactionChartPanel.inactive();

            this.clearData();
            this.setActive(false);
        }
    }

    @Override
    /*
     * * when system reconnect to Steam Server, we need to send the Only HTTP request to HTTP Server. SS request has
     * been done in Data process layer.
     */
    public void reconnect() {
        // ((SendFiveMinChartReq) screen).unsubFiveChart(currentCode);
        this.inactive();
        this.active();
    }

    public void addCode(String code) {
        fiveMinChartPanel.singleChart.ClearData();
        fiveMinChartPanel.singleChart.addCode(code);
        fiveMinChartPanel.SetText(code);
    }

    public void removeCode(String code) {
        fiveMinChartPanel.singleChart.removeCode(code);
    }

    public void addCode1(String code) {
        fiveMinChartPanel.singleChart1.addCode(code);
    }

    public void removeCode1(String code) {
        fiveMinChartPanel.singleChart1.removeCode(code);
    }

    @Override
    public void setActive(boolean isActive) {
        super.setActive(isActive);
        transactionChartPanel.setActive(isActive);
        relatedSecPanel.setActive(isActive);
    }
}
