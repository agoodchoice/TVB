package com.etnet.ui.singlequote.DTDCShare;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.SingleChartPanel;
import com.etnet.ui.comm.AbstractControlPanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;

public class DTDCLeftPanel extends AbstractControlPanel {

    DTDCBidAskSummaryPanel bidAskSummaryPanel; // should be removed
    DTDCTransactionPanel transactionPanel; // should be removed
    JPanel blankPanel = new JPanel();
    JPanel buttomPanel = new JPanel();

    IQPanel chatPanel;
    DTDCTabPanel tabPanel;

    SingleChartPanel singleChart = null;
    SingleChartPanel singleChart1 = null;
    JPanel textPanel = new JPanel();

    JPanel bidAskSummaryQueue_ext = null;

    String currentCNYCode = "";
    String currentHKDCode = "";

    IQLabel hLable = new IQLabel();
    IQLabel aLable = new IQLabel();
    IQLabel pLable = new IQLabel();

    IQLabel hLegendLable = new IQLabel();
    IQLabel aLegendLable = new IQLabel();
    IQLabel premiumLegendLable = new IQLabel();

    private boolean OpenModel4PriceDepth = true;

    public DTDCLeftPanel(Screen screen, DTDCTabPanel tabPanel) {
        this.screen = screen;
        this.tabPanel = tabPanel;
        this.createGUI();
        this.setFont();
        this.setText();
        this.setColor();
        this.mappingFieldToComponent();
    }

    public void changeSecCode() {
        bidAskSummaryPanel.regFieldForDTDC(tabPanel.getDTDCCode());
        transactionPanel.regFieldForDTDC(tabPanel.getDTDCCode());
        changeCodeForChat(tabPanel.getMainCode(), tabPanel.getDTDCCode());

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                bidAskSummaryPanel.setLimitAlarmSetupValue();
            }
        });
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        if ((screen != null) && (tabPanel.getDTDCCode() != null)) {
            bidAskSummaryPanel.unRegFieldForDTDC(tabPanel.getDTDCCode());
            transactionPanel.unRegFieldForDTDC(tabPanel.getDTDCCode());
            super.unRegFieldsToScreen(bSubmit);
        }
    }

    public void regFieldsToScreen(boolean bSubmit) {
        if ((screen != null) && (tabPanel.getDTDCCode() != null)) {
            this.bidAskSummaryPanel.regFieldForDTDC(tabPanel.getDTDCCode());
            this.transactionPanel.regFieldForDTDC(tabPanel.getDTDCCode());
            super.regFieldsToScreen(bSubmit);
        }
    }

    private JPanel getTextPanel() {
        hLable.setOpaque(true);
        aLable.setOpaque(true);
        pLable.setOpaque(true);

        hLegendLable.setOpaque(true);
        aLegendLable.setOpaque(true);
        premiumLegendLable.setOpaque(true);

        hLegendLable.setVerticalAlignment(SwingConstants.CENTER);
        hLable.setVerticalAlignment(SwingConstants.CENTER);
        aLegendLable.setVerticalAlignment(SwingConstants.CENTER);
        aLable.setVerticalAlignment(SwingConstants.CENTER);
        premiumLegendLable.setVerticalAlignment(SwingConstants.CENTER);
        pLable.setVerticalAlignment(SwingConstants.CENTER);

        JPanel p = new JPanel();
        double n = 5.5D;

        p.setLayout(new TableLayout(new double[][] {
                { 5, 0.5 / n, 1.5 / n, 5, 0.5 / n, 1.5 / n, 5, 0.5 / n, 1.0 / n, 5 },
                { TableLayout.FILL, 3, TableLayout.FILL } }));
        p.add(hLegendLable, "1, 1");
        p.add(hLable, "2, 0, 2, 2");
        p.add(aLegendLable, "4, 1");
        p.add(aLable, "5, 0, 5, 2");
        p.add(premiumLegendLable, "7, 1");
        p.add(pLable, "8, 0, 8, 2");
        p.setOpaque(true);
        for (int i = 0; i < p.getComponentCount(); i++) {
            p.getComponents()[i].setBackground(Color.WHITE);
            if (p.getComponents()[i] instanceof JComponent) {
                ((JComponent) p.getComponents()[i]).setOpaque(true);
            }
        }
        return p;
    }

    /**
     * Hide the summaryDataLayer if isHide flag is true.
     * 
     * @param isHide
     */

    public void changeLayout() {
        boolean currOpenModel4PriceDepth = bidAskSummaryPanel.getOpenModel();
        final double BH = 384D;
        double upperHeight = 155D / BH;
        double[][] wholeSize = { { TableLayout.FILL }, { upperHeight, TableLayout.FILL } };
        this.setLayout(new TableLayout(wholeSize));
        this.removeAll();
        this.add(bidAskSummaryPanel, "0,0");
        // unRegFieldsToScreen(true);

        if (currOpenModel4PriceDepth) {
            double buttomHeight = 229D;
            double b0 = 90D / buttomHeight;

            bidAskSummaryQueue_ext = bidAskSummaryPanel.getBidAskSummaryQueue_ext();

            double[][] buttomSize = { { TableLayout.FILL, 15 }, { b0, TableLayout.FILL } };
            buttomPanel.setLayout(new TableLayout(buttomSize));

            buttomPanel.removeAll();
            buttomPanel.add(bidAskSummaryQueue_ext, "0,0");
            buttomPanel.add(blankPanel, "1,0");
            buttomPanel.add(transactionPanel, "0,1,1,1");
            buttomPanel.revalidate();
            buttomPanel.repaint();
            this.add(buttomPanel, "0,1");

            if (this.OpenModel4PriceDepth != currOpenModel4PriceDepth) {
                this.OpenModel4PriceDepth = currOpenModel4PriceDepth;
                // transactionPanel.setOpenModel(!currOpenModel4PriceDepth);
                // transactionPanel.changeLayout();
                transactionPanel.regFieldForDTDC(tabPanel.getDTDCCode());
                transactionPanel.revalidate();
                this.revalidate();
                this.repaint();
            }
            this.revalidate();
            this.repaint();

        } else {
            changeCodeForChat(tabPanel.getMainCode(), tabPanel.getDTDCCode());
            double buttomHeight = 229D;
            double b0 = 5D / buttomHeight;
            double b1 = 95D / buttomHeight;
            double b2 = 5D / buttomHeight;
            double b3 = 95D / buttomHeight;
            double b4 = 5D / buttomHeight;
            double b5 = 19D / buttomHeight;
            double b6 = 5D / buttomHeight;
            // JPanel[] blackPanelArray = new JPanel[4];
            // for (int i = 0; i < blackPanelArray.length; i++) {
            // blackPanelArray[i] = new JPanel();
            // blackPanelArray[i].setBackground(Color.WHITE);
            // }
            // int i = 0;
            double[][] buttomSize = { { TableLayout.FILL }, { b0, b1, b2, b3, b4, b5, b6, TableLayout.FILL } };
            buttomPanel.setLayout(new TableLayout(buttomSize));
            // buttomPanel.add(blackPanelArray[i++], "0,0");
            // buttomPanel.add(blackPanelArray[i++], "0,2");
            // buttomPanel.add(blackPanelArray[i++], "0,4");
            // buttomPanel.add(blackPanelArray[i++], "0,6");

            textPanel = getTextPanel();
            buttomPanel.add(singleChart, "0,1");
            buttomPanel.add(singleChart1, "0,3");
            buttomPanel.add(textPanel, "0, 5");

            this.add(buttomPanel, "0,1");

            if (this.OpenModel4PriceDepth != currOpenModel4PriceDepth) {
                this.OpenModel4PriceDepth = currOpenModel4PriceDepth;
                // transactionPanel.setOpenModel(!currOpenModel4PriceDepth);
                // transactionPanel.unRegFieldForDTDC(tabPanel.getDTDCCode());
                this.revalidate();
                this.repaint();
            }
            this.setBackground(Color.RED);
            this.revalidate();
            this.repaint();
        }
        setColor();
    }

    private void createGUI() {
        this.setOpaque(true);
        /* BidAskSummaryPanel */
        bidAskSummaryPanel = new DTDCBidAskSummaryPanel(this.screen);
        bidAskSummaryPanel.setOutsideControlPanel(this);

        /* TransactionPanel */
        transactionPanel = new DTDCTransactionPanel(this.screen);
        transactionPanel.setOutsideControlPanel(this);

        singleChart = new SingleChartPanel("", null);
        singleChart.InitAHGui();
        singleChart.HideX();
        singleChart1 = new SingleChartPanel("", null);
        singleChart1.InitAHGui();
        singleChart1.changeToPer();
        singleChart.setColor();
        singleChart1.setColor();

        /* ChatPanel */
        changeLayout();
    }

    @Override
    public void clearData() {
        bidAskSummaryPanel.clearData();
        transactionPanel.clearData();
        singleChart.ClearData();
        singleChart1.ClearData();
    }

    public void reconnect() {
        this.inactive();
        this.active();
    }

    public void setColor() {
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        Color backgroundColour_ext = ResManager.getColor("BackgroundColour_ext");
        Color backgroundColour = ResManager.getColor("BackgroundColour");
        Color commonTextColor = ResManager.getColor("SmallChart.Common.textColor");
        Color aShareColor = ResManager.getColor("SmallChart.AHShare.HShareColor");
        Color hShareColor = ResManager.getColor("SmallChart.AHShare.AShareColor");
        Color PremiumColor = ResManager.getColor("SmallChart.AHShare.PremiumColor");

        this.setBackground(backgroundColour);
        blankPanel.setForeground(backgroundColour_ext);
        blankPanel.setBackground(backgroundColour_ext);
        bidAskSummaryPanel.setColor();
        transactionPanel.setColor();
        hLable.setBackground(valueBGColor);
        hLable.setForeground(commonTextColor);
        aLable.setBackground(valueBGColor);
        aLable.setForeground(commonTextColor);
        pLable.setBackground(valueBGColor);
        pLable.setForeground(commonTextColor);
        hLegendLable.setBackground(hShareColor);
        hLegendLable.setForeground(hShareColor);
        aLegendLable.setBackground(aShareColor);
        aLegendLable.setForeground(aShareColor);
        premiumLegendLable.setBackground(PremiumColor);
        singleChart.setSeriesColor4AH(hShareColor, aShareColor);
        singleChart1.SetColor(0, PremiumColor);
        singleChart1.setTextForAH();

        singleChart.setColor();
        singleChart1.setColor();
        buttomPanel.setBackground(valueBGColor);
        textPanel.setBackground(valueBGColor);
        this.revalidate();
        this.repaint();
    }

    public void setFont() {
        bidAskSummaryPanel.setFont();
        transactionPanel.setFont();

        Font chartLengendFont = ResManager.getFont("SmallChartLegendFont");
        hLable.setBaseFont(chartLengendFont);
        aLable.setBaseFont(chartLengendFont);
        pLable.setBaseFont(chartLengendFont);

    }

    public void setText() {
        bidAskSummaryPanel.setText();
        transactionPanel.setText();

        hLable.setText("HKD");
        aLable.setText("RMB");
        pLable.setText(ResManager.getText("SingleQuoteScreen.chart_legend_Premium"));
        singleChart1.setTextForAH();

    }

    /**
     * InActive this panel, it will unregister field ID and send unSubscribe request.
     */
    public void inactive() {
        transactionPanel.inactive();
        bidAskSummaryPanel.inactive();
    }

    public void active() {
        bidAskSummaryPanel.revalidate();
        bidAskSummaryPanel.repaint();
        transactionPanel.active();
        bidAskSummaryPanel.active();
        changeCodeForChat(tabPanel.getMainCode(), tabPanel.getDTDCCode());

    }

    public void changeCodeForChat(String mainCode, String DTDCCode) {
        if (singleChart != null && singleChart1 != null && mainCode != "" && mainCode != null && DTDCCode != ""
                && DTDCCode != null) {
            String mainCurrency = tabPanel.getMainCurrency();
            String CNYCode = "";
            String HKDCode = "";
            if (mainCurrency.trim().equals("CNY")) {
                CNYCode = mainCode;
                HKDCode = DTDCCode;
            } else {
                CNYCode = DTDCCode;
                HKDCode = mainCode;
            }

            if (currentCNYCode != "") {
                singleChart.removeCode(currentCNYCode);
            }
            if (currentHKDCode != "") {
                singleChart.removeCode(currentHKDCode);
            }
            if (currentCNYCode != "" && currentHKDCode != "") {
                singleChart1.removeCode(currentCNYCode + "." + currentHKDCode);
            }
            singleChart.ClearData();
            singleChart1.ClearData();
            singleChart.addCode(CNYCode);
            singleChart.AddComparison(CNYCode, true);
            singleChart.addCode(HKDCode);
            singleChart1.addCode(CNYCode + "." + HKDCode);
            singleChart1.AddComparison(CNYCode + "." + HKDCode, true);
            currentHKDCode = HKDCode;
            currentCNYCode = CNYCode;
            this.sendHttpRequest();
        }

    }

    public void sendHttpRequest() {
        new Thread() {
            public void run() {
                String dtdcCurrency = tabPanel.getDTDCCurrency();
                if (dtdcCurrency.equals("HKD") || dtdcCurrency.equals("CNY")) {
                    screen.getCommandController().getDTDCData4Chart(currentCNYCode, currentHKDCode, dtdcCurrency,
                                                                    screen);
                }
            }
        }.start();
    }

    public void update(ChartData chartData) {
        this.singleChart.updateChart(chartData);
        this.singleChart1.updateChart(chartData);

    }
}
