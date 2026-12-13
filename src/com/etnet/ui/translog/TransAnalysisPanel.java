package com.etnet.ui.translog;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.BevelBorder;

import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.BuySellBarStruct;
import com.etnet.storage.struct.fieldstruct.transstruct.TransQueue;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.translog.screen.ShHkTranslogScreen;
import com.etnet.ui.comm.HandCursorMouseListener;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.miq.ScreenViewType;

/**
 * a part of screen
 * 
 * @author larry
 */
public class TransAnalysisPanel extends JPanel {
    IQLabel transAnalysisTextLabel = new IQLabel();
    IQLabel bidAskRadioTextLabel = new IQLabel();
    IQLabel vwapTextLabel = new IQLabel();
    IQLabel wholeDayTextLabel = new IQLabel();
    TransPercentageBar wholeDayPercentageChart = new TransPercentageBar();
    IQLabel wholeDayAverage = new IQLabel();
    IQLabel blockTradeTextLabel = new IQLabel();
    TransPercentageBar blockTradePercentageChart = new TransPercentageBar();
    IQLabel blockTradeAverage = new IQLabel();
    BidAskViewAMPMPanel bidAskViewAMPMPanel = new BidAskViewAMPMPanel();
    ImageIcon image = ResManager.getIcon(StaticConst.ICON_INFO);

    private ScreenViewType screenViewType = ScreenViewType.FIQ;

    IQLabel szDayTextLabel = new IQLabel();

    private Screen screen;

    private boolean isSzStock = false;

    public TransAnalysisPanel(Screen screen) {
        this(ScreenViewType.FIQ, screen);
    }

    public TransAnalysisPanel(ScreenViewType screenViewType, Screen screen) {
        super();
        this.screen = screen;
        if (screen.getCode() != null && StaticDataController.isSZShareCode(screen.getCode())) {
            isSzStock = true;
        }
        this.screenViewType = screenViewType;
        this.createGUI();
    }

    /**
     * init panel
     */
    public void createGUI() {
        switch (screenViewType) {
        case MIQ: {
            createGUI_MIQ();
            break;
        }
        default: {
            createGUI_FIQ();
            break;
        }
        }
    }

    private void createGUI_MIQ() {
        double height = 89;
        double[][] size = { { 2, 0.25, TableLayout.FILL, 0.20, 2 },
                { 22 / height, 20 / height, 30/height, 30/height , 2 } };
        this.setLayout(new TableLayout(size));
        this.setOpaque(true);

        initText();

        bidAskRadioTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        vwapTextLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        wholeDayTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
        szDayTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        wholeDayAverage.setHorizontalAlignment(SwingConstants.RIGHT);
        blockTradeTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
        blockTradeAverage.setHorizontalAlignment(SwingConstants.RIGHT);

        blockTradeTextLabel.setIcon(image);
        vwapTextLabel.addMouseListener(new HandCursorMouseListener());
        blockTradeTextLabel.addMouseListener(new HandCursorMouseListener());
        vwapTextLabel.setIconTextGap(3);
        blockTradeTextLabel.setIconTextGap(3);
        vwapTextLabel.setHorizontalTextPosition(SwingConstants.LEFT);
        blockTradeTextLabel.setHorizontalTextPosition(SwingConstants.LEFT);

        this.add(transAnalysisTextLabel, "1,0");
        this.add(bidAskRadioTextLabel, "2,0");
        this.add(vwapTextLabel, "3,0");
        this.add(wholeDayTextLabel, "1,1");
        if (isSzStock) {
            this.add(szDayTextLabel, "2,1");
        } else {
            this.add(wholeDayPercentageChart, "2,1");
        }

        this.add(wholeDayAverage, "3,1");
        if (!(screen instanceof ShHkTranslogScreen)) {
            this.add(blockTradeTextLabel, "1,2");
            this.add(blockTradePercentageChart, "2,2");
            this.add(blockTradeAverage, "3,2");
        }

        this.add(bidAskViewAMPMPanel, "0,3,3,3, RIGHT, CENTER");
    }

    private void createGUI_FIQ() {
        transAnalysisTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
        bidAskRadioTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        vwapTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        wholeDayTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
        szDayTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        wholeDayAverage.setHorizontalAlignment(SwingConstants.CENTER);
        blockTradeTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
        blockTradeAverage.setHorizontalAlignment(SwingConstants.CENTER);

        blockTradeTextLabel.setIcon(image);
        vwapTextLabel.addMouseListener(new HandCursorMouseListener());
        blockTradeTextLabel.addMouseListener(new HandCursorMouseListener());
        vwapTextLabel.setIconTextGap(3);
        blockTradeTextLabel.setIconTextGap(3);
        vwapTextLabel.setHorizontalTextPosition(SwingConstants.LEFT);
        blockTradeTextLabel.setHorizontalTextPosition(SwingConstants.LEFT);

        double height = 75;
        double[][] size = { { 0.04, 0.18, 0.53, 0.25 },
                { 19 / height, 14 / height, 14 / height, 4 / height, 23 / height } };
        this.setLayout(new TableLayout(size));
        this.setOpaque(true);

        initText();

        this.add(transAnalysisTextLabel, "1,0");
        this.add(bidAskRadioTextLabel, "2,0");
        this.add(vwapTextLabel, "3,0");
        this.add(wholeDayTextLabel, "1,1");
        if (isSzStock) {
            this.add(szDayTextLabel, "2,1");
        } else {
            this.add(wholeDayPercentageChart, "2,1");
        }
        this.add(wholeDayAverage, "3,1");

        if (screen instanceof TranslogScreen) {
            this.add(blockTradeTextLabel, "1,2");
            this.add(blockTradePercentageChart, "2,2");
            this.add(blockTradeAverage, "3,2");

        }
        this.add(bidAskViewAMPMPanel, "2,4,3,4");

        this.setBorder(BorderFactory.createBevelBorder(BevelBorder.RAISED));
    }

    private void initText() {
        wholeDayPercentageChart.setPercents(null);
        blockTradePercentageChart.setPercents(null);
    }

    /**
     * Receive data, update the interface
     * 
     * @param struct
     *            data object
     */
    public void refresh(QuoteStruct struct) {
        Map fieldValueMap = struct.getFieldValueMap();
        TransQueue queue = (TransQueue) fieldValueMap.get(ResManager.getFieldID("transQueue_1"));
        BuySellBarStruct wholeDaybarstruct = (BuySellBarStruct) fieldValueMap.get(ResManager
                .getFieldID("buySellTurnoverRatioBar"));
        if (struct.getCode() != null && StaticDataController.isSZShareCode(struct.getCode())) {
            szDayTextLabel.setVisible(true);
            wholeDayPercentageChart.setVisible(false);
            this.add(szDayTextLabel, "2,1");
            szDayTextLabel.setText(ResManager.getText("TranslogScreen.NotForSz"));
        } else {
            szDayTextLabel.setVisible(false);
            wholeDayPercentageChart.setVisible(true);
            this.add(wholeDayPercentageChart, "2,1");
        }

        if (wholeDaybarstruct != null) {
            wholeDayPercentageChart.setPercents(Util.getDoubleArray(wholeDaybarstruct));
        }
        if (queue != null) {
            Integer wholedayAverageNum = queue.getVWAP();
            Integer blockTradeVWAPNum = queue.getBlockTradeVWAP();
            if (wholedayAverageNum != null && wholedayAverageNum != 0)
                wholeDayAverage.setText(Util.priceFormatSpe(wholedayAverageNum));
            else
                wholeDayAverage.setText(null);
            if (blockTradeVWAPNum != null && blockTradeVWAPNum != 0)
                blockTradeAverage.setText(Util.priceFormatSpe(blockTradeVWAPNum));
            else
                blockTradeAverage.setText(null);

            BuySellBarStruct blockTradebarstruct = queue.getBlockTradeRatio();

            blockTradePercentageChart.setPercents(Util.getDoubleArray(blockTradebarstruct));

        }
        this.repaint();
    }

    /**
     * Clear internal data
     */
    public void clearData() {
        wholeDayAverage.setText("");
        blockTradeAverage.setText("");
        szDayTextLabel.setText("");
        wholeDayPercentageChart.setPercents(null);
        blockTradePercentageChart.setPercents(null);
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("Background_colour");
        Color fgColor = ResManager.getColor("Text");
        Color tranAnalysisFgColor = ResManager.getColor("Title_Header");

        this.setBackground(bgColor);

        transAnalysisTextLabel.setForeground(tranAnalysisFgColor);
        vwapTextLabel.setForeground(fgColor);
        wholeDayTextLabel.setForeground(fgColor);
        szDayTextLabel.setForeground(fgColor);
        wholeDayAverage.setForeground(fgColor);
        blockTradeTextLabel.setForeground(fgColor);
        wholeDayAverage.setForeground(fgColor);
        blockTradeAverage.setForeground(fgColor);

        wholeDayPercentageChart.setBackground(bgColor);
        blockTradePercentageChart.setBackground(bgColor);
        bidAskViewAMPMPanel.setColor();

        Color[] barColors = { ResManager.getColor("Bid_-_Force_(am)"), ResManager.getColor("Bid_-_Force_(pm)"),
                ResManager.getColor("Ask_-_Force_(pm)"), ResManager.getColor("Ask_-_Force_(am)") };
        wholeDayPercentageChart.setBarColors(barColors);
        blockTradePercentageChart.setBarColors(barColors);

        String bid = ResManager.getText("TranslogScreen.Bid_2");
        String ask = ResManager.getText("TranslogScreen.Ask_2");
        String raito = ResManager.getText("TranslogScreen.Ratio");
        // bidAskRadioTextLabel.setText("<html><font color='#66FFFF'>" + bid + "</font><font color='red'>" + ask
        // + "</font>" + raito);

        int currColorStyle = ResManager.getColor();
//        int up_down_state = ResManager.getUpDownStyle();
        int up_down_state=0;
        switch (currColorStyle) {
        case ResManager.STANDARD_COLOR_STYLE:
            if (up_down_state == 0) {
                bidAskRadioTextLabel.setText("<html><font color='blue'>" + bid + "</font><font color='red'>" + ask
                        + "</font>" + "<html><font color='black'>" + raito);
            } else if (up_down_state == 1) {
                bidAskRadioTextLabel.setText("<html><font color='red'>" + bid + "</font><font color='blue'>" + ask
                        + "</font>" + "<html><font color='black'>" + raito);
            }
            break;
        case ResManager.SOFT_COLOR_STYLE:// #0A325F
            if (up_down_state == 0) {
                bidAskRadioTextLabel.setText("<html><font color='#0A325F'>" + bid + "</font><font color='red'>" + ask
                        + "</font>" + "<html><font color='black'>" + raito);
            } else if (up_down_state == 1) {
                bidAskRadioTextLabel.setText("<html><font color='red'>" + bid + "</font><font color='#0A325F'>" + ask
                        + "</font>" + "<html><font color='black'>" + raito);
            }
            break;
        case ResManager.DARK_COLOR_STYLE:// #66FFFF
            if (up_down_state == 0) {
                bidAskRadioTextLabel.setText("<html><font color='#66FFFF'>" + bid + "</font><font color='red'>" + ask
                        + "</font>" + "<html><font color='white'>" + raito);
            } else if (up_down_state == 1) {
                bidAskRadioTextLabel.setText("<html><font color='red'>" + bid + "</font><font color='#66FFFF'>" + ask
                        + "</font>" + "<html><font color='white'>" + raito);
            }
            break;
        default:
            break;
        }
        image = ResManager.getIcon(StaticConst.ICON_INFO);
        // if (ResManager.getLanguage() == ResManager.ENG) {
        // vwapTextLabel.setIcon(null);
        // } else {
        vwapTextLabel.setIcon(image);
        // }

        blockTradeTextLabel.setIcon(image);

    }

    public void setFont() {
        switch (screenViewType) {
        case MIQ: {
            setFont_MIQ();
            break;
        }
        default: {
            setFont_FIQ();
            break;
        }
        }
    }

    private void setFont_MIQ() {
        Font wordsFont = ResManager.getFont("MiqTranSummaryScreen.AnalysisText");
        Font numberFont = ResManager.getFont("MiqTranSummaryScreen.VWAPNumber");
        Font ratioBarFont = ResManager.getFont("MiqTranSummaryScreen.AnalysisRatioNumber");
        Font titleFont = ResManager.getFont("MiqTranSummaryScreen.TapTitle");
        Font enFont = ResManager.getFont("MiqTranSummaryScreen.TransFilterEn");

        transAnalysisTextLabel.setBaseFont(titleFont);
        bidAskRadioTextLabel.setBaseFont(wordsFont);
        vwapTextLabel.setBaseFont(enFont);
        wholeDayTextLabel.setBaseFont(wordsFont);
        szDayTextLabel.setBaseFont(wordsFont);
        wholeDayPercentageChart.setBaseFont(ratioBarFont);
        blockTradeTextLabel.setBaseFont(wordsFont);
        blockTradePercentageChart.setBaseFont(ratioBarFont);
        wholeDayAverage.setBaseFont(numberFont);
        blockTradeAverage.setBaseFont(numberFont);
    }

    private void setFont_FIQ() {
        Font wordsFont = ResManager.getFont("TranslogScreen.AnalysisText");
        Font numberFont = ResManager.getFont("TranslogScreen.VWAPNumber");
        Font ratioBarFont = ResManager.getFont("TranslogScreen.AnalysisRatioNumber");
        Font titleFont = ResManager.getFont("TranslogScreen.TapTitle");
        Font enFont = ResManager.getFont("TranslogScreen.TransFilterEn");

        bidAskViewAMPMPanel.setFont();
        transAnalysisTextLabel.setBaseFont(titleFont);
        bidAskRadioTextLabel.setBaseFont(wordsFont);
        vwapTextLabel.setBaseFont(enFont);
        wholeDayTextLabel.setBaseFont(wordsFont);
        szDayTextLabel.setBaseFont(wordsFont);
        wholeDayPercentageChart.setBaseFont(ratioBarFont);
        blockTradeTextLabel.setBaseFont(wordsFont);
        blockTradePercentageChart.setBaseFont(ratioBarFont);
        wholeDayAverage.setBaseFont(numberFont);
        blockTradeAverage.setBaseFont(numberFont);
    }

    public void setText() {
        bidAskViewAMPMPanel.setText();
        transAnalysisTextLabel.setText(ResManager.getText("TranslogScreen.Trananalysis"));
        String bid = ResManager.getText("TranslogScreen.Bid_2");//
        String ask = ResManager.getText("TranslogScreen.Ask_2");//
        String raito = ResManager.getText("TranslogScreen.Ratio");//

        vwapTextLabel.setText(ResManager.getText("TranslogScreen.VWAP"));
        vwapTextLabel.setToolTipText(ResManager.getText("TranslogScreen.VWAPTooltip"));
        wholeDayTextLabel.setText(ResManager.getText("TranslogScreen.AllDay"));
        szDayTextLabel.setText(ResManager.getText("TranslogScreen.NotForSz"));
        blockTradeTextLabel.setText(ResManager.getText("TranslogScreen.BlockTrande"));
        blockTradeTextLabel.setToolTipText(ResManager.getText("TranslogScreen.BlockTradeTooltip"));

        // if (ResManager.getLanguage() == ResManager.ENG) {
        // vwapTextLabel.setIcon(null);
        // } else {
        vwapTextLabel.setIcon(image);
        // }
        int currColorStyle = ResManager.getColor();
//        int up_down_state = ResManager.getUpDownStyle();
        int up_down_state =0;
        switch (currColorStyle) {
        case ResManager.STANDARD_COLOR_STYLE:
            if (up_down_state == 0) {
                bidAskRadioTextLabel.setText("<html><font color='blue'>" + bid + "</font><font color='red'>" + ask
                        + "</font>" + "<html><font color='black'>" + raito);
            } else if (up_down_state == 1) {
                bidAskRadioTextLabel.setText("<html><font color='red'>" + bid + "</font><font color='blue'>" + ask
                        + "</font>" + "<html><font color='black'>" + raito);
            }
            break;
        case ResManager.SOFT_COLOR_STYLE:// #0A325F
            if (up_down_state == 0) {
                bidAskRadioTextLabel.setText("<html><font color='#0A325F'>" + bid + "</font><font color='red'>" + ask
                        + "</font>" + "<html><font color='black'>" + raito);
            } else if (up_down_state == 1) {
                bidAskRadioTextLabel.setText("<html><font color='red'>" + bid + "</font><font color='#0A325F'>" + ask
                        + "</font>" + "<html><font color='black'>" + raito);
            }
            break;
        case ResManager.DARK_COLOR_STYLE:// #66FFFF
            if (up_down_state == 0) {
                bidAskRadioTextLabel.setText("<html><font color='#66FFFF'>" + bid + "</font><font color='red'>" + ask
                        + "</font>" + "<html><font color='white'>" + raito);
            } else if (up_down_state == 1) {
                bidAskRadioTextLabel.setText("<html><font color='red'>" + bid + "</font><font color='#66FFFF'>" + ask
                        + "</font>" + "<html><font color='white'>" + raito);
            }
            break;

        default:
            break;
        }
    }
}