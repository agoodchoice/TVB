package com.etnet.ui.mutiquote.quote.special;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.commchart.panel.GenerateTimeRange;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.mutiquote.quote.HorizontalHShareQuotePanel;
import com.etnet.ui.singlequote.FiveMinChartPanel;
import com.etnet.ui.singlequote.SendFiveMinChartReq;

public class FiveMinChartTabPanel_M_Stock extends TabPanel {
    private FiveMinChartPanel fiveMinChartPanel;
    private SummaryDataPanel_M summaryDataPanel_M;
    private String currentCode = "";
    private SendFiveMinChartReq sendFiveMinChartReq;

    public FiveMinChartTabPanel_M_Stock(Screen screen, SendFiveMinChartReq sendFiveMinChartReq) {
        super(screen);
        this.sendFiveMinChartReq = sendFiveMinChartReq;
    }

    protected void createGUI() {
        fiveMinChartPanel = new FiveMinChartPanel();
        fiveMinChartPanel.setScreen(screen);
        summaryDataPanel_M = new SummaryDataPanel_M(true);

        final double BH = 260D;
        double[][] layoutSize = new double[][] { { TableLayoutConstants.FILL },
                { (190 + 4) / BH, 1, TableLayoutConstants.FILL } };
        this.setLayout(new TableLayout(layoutSize));

        this.add(fiveMinChartPanel, "0, 0");
        this.add(summaryDataPanel_M, "0, 2");
    }

    public void refresh(DataStruct obj) {
        if (obj == null)
            return;
        if (isActive()) {
            fiveMinChartPanel.refresh(obj);
        }
    }

    public void setColor() {
        this.setBackground(ResManager.getColor("ValueBGColor"));
        fiveMinChartPanel.setColor();
        summaryDataPanel_M.setColor();
    }

    public void setFont() {
        fiveMinChartPanel.setFont();
        summaryDataPanel_M.setFont();
    }

    public void setText() {
        fiveMinChartPanel.setText();
        summaryDataPanel_M.setText();
    }

    public void changeSecCode() {
        if (isActive()) {
            sendFiveMinChartReq.unsubFiveChart(currentCode);
            sendFiveMinChartReq.subFiveChart(screen.getCode());
            currentCode = screen.getCode();
        }
    }

    public void active() {
        if (!isActive()) {
            regFieldsToScreen(true);

            currentCode = screen.getCode();
            fiveMinChartPanel.singleChart.setDateList(GenerateTimeRange.generateStockTimeRange(currentCode, 5));
            fiveMinChartPanel.singleChart1.setDateList(GenerateTimeRange.generateFutureTimeRange("HSI", 5));
            sendFiveMinChartReq.subFiveChart(screen.getCode());
            
            if(sendFiveMinChartReq instanceof HorizontalHShareQuotePanel){
            	HorizontalHShareQuotePanel panel = (HorizontalHShareQuotePanel) sendFiveMinChartReq;
            	panel.subFiveChart4Future(currentCode);
            }
            
            this.setActive(true);
            
           
        }
    }

    public void reconnect() {
        // this.setActive(false);
        // this.inactive();
        // this.active();

        // this.clearData();

        sendFiveMinChartReq.unsubFiveChart(screen.getCode());
        sendFiveMinChartReq.subFiveChart(screen.getCode());
    }

    public void inactive() {
        if (isActive()) {
            unRegFieldsToScreen(true);

            // Note: can't remove request here, otherwise, lead to other panel can't receive data.
            sendFiveMinChartReq.unsubFiveChart(currentCode);
            this.clearData();
            this.setActive(false);
        }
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
}
