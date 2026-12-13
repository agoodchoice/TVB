package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.util.HashMap;

import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.RefreshableObj;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQBrokerQueue;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;
import com.etnet.ui.miq.ScreenViewType;

public class BrokerQueuePanel extends IQPanel {
    private IQLabel bidPriceName;
    private IQLabel bidPriceValue;
    private IQLabel askPriceName;
    private IQLabel askPriceValue;
    private JPanel bidTitlePanel;
    private JPanel askTitlePanel;
    private IQLabel typeDataLabel;
    private RefreshableObj lpCode;

    private IQBrokerQueue brokerQueue;
    private int displayStyle = IQBrokerQueue.BROKER_CODE;
    private boolean isMutiQuote = false;

    // public BrokerQueuePanel(int displayStyle)
    // {
    // this(displayStyle, false);
    // }

    // public BrokerQueuePanel(int displayStyle, boolean isMutiQuote)
    // {
    // this.displayStyle = displayStyle;
    // this.isMutiQuote = isMutiQuote;
    // this.createGUI();
    // this.setColor();
    // this.setFont();
    // this.setText();
    // this.mappingFieldToComponent();
    // }

    public BrokerQueuePanel(int displayStyle, Screen screen) {
        this.displayStyle = displayStyle;
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    @Override
    public void clearData() {
        bidPriceValue.setText("");
        askPriceValue.setText("");
        brokerQueue.clearData();
    }

    private void createGUI() {
        bidTitlePanel = new JPanel();
        askTitlePanel = new JPanel();

        bidPriceName = new IQLabel();
        bidPriceName.setHorizontalAlignment(SwingConstants.LEFT);
        bidPriceName.setVerticalAlignment(SwingConstants.CENTER);

        typeDataLabel = new IQLabel() {
            @Override
            public void refresh(String fieldID, Object value) {
                brokerQueue.setType((String) value);
                brokerQueue.redraw();
            }
        };

        lpCode = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                // System.out.println("LP Code = " + value);
                brokerQueue.setLpCode((String) value);
                brokerQueue.redraw();
            }
        };

        bidPriceValue = new IQLabel("999.999") {
            @Override
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                brokerQueue.setBidPrice((Double) value);
                brokerQueue.redraw();
            }
        };
        bidPriceValue.setHorizontalAlignment(SwingConstants.RIGHT);
        bidPriceValue.setVerticalAlignment(SwingConstants.CENTER);

        askPriceValue = new IQLabel("999.999") {
            @Override
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                brokerQueue.setAskPrice((Double) value);
                brokerQueue.redraw();
            }
        };
        askPriceValue.setHorizontalAlignment(SwingConstants.LEFT);
        askPriceValue.setVerticalAlignment(SwingConstants.CENTER);

        askPriceName = new IQLabel();
        askPriceName.setHorizontalAlignment(SwingConstants.RIGHT);
        askPriceName.setVerticalAlignment(SwingConstants.CENTER);

        Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        bidPriceValue.setFormatter(formatter);
        askPriceValue.setFormatter(formatter);

        bidTitlePanel.setLayout(new TableLayout(new double[][] { { 5, TableLayout.FILL, TableLayout.FILL, 10 },
                { TableLayout.FILL } }));
        bidTitlePanel.add(bidPriceName, "1, 0");
        bidTitlePanel.add(bidPriceValue, "2, 0");
        askTitlePanel.setLayout(new TableLayout(new double[][] { { 10, TableLayout.FILL, TableLayout.FILL, 5 },
                { TableLayout.FILL } }));
        askTitlePanel.add(askPriceValue, "1, 0");
        askTitlePanel.add(askPriceName, "2, 0");

        brokerQueue = new IQBrokerQueue(displayStyle, screen);

        double queueRowSize;

        if (displayStyle == IQBrokerQueue.BROKER_NAME) {
            // queueRowSize = isMutiQuote ? (1.0 / 16) : (1.0 / 21);
            ScreenViewType scrViewType = screen.getScreenViewType();
            switch (scrViewType) {
            case FIQ_MQ: {
                queueRowSize = 1.0 / 16;
                break;
            }
            case MIQ_DQ: {
                // queueRowSize = 1.0 / 10;
                queueRowSize = 1.0 / 11;
                break;
            }
            default: {
                queueRowSize = 1.0 / 21;
                break;
            }
            }
        } else {
            queueRowSize = 1.0 / 11;
        }

        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL, TableLayout.FILL },
                { queueRowSize, TableLayout.FILL } }));

        this.add(bidTitlePanel, "0, 0");
        this.add(askTitlePanel, "1, 0");
        this.add(brokerQueue, "0, 1, 1, 1");
    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.clear();
        fieldToComponentMap.put(ResManager.getFieldID("bid"), bidPriceValue);
        fieldToComponentMap.put(ResManager.getFieldID("ask"), askPriceValue);
        fieldToComponentMap.put(ResManager.getFieldID("brokerQueue"), brokerQueue);
        fieldToComponentMap.put(ResManager.getFieldID("Stock2SpreadTable"), typeDataLabel);
        fieldToComponentMap.put(ResManager.getFieldID("LPCode"), lpCode);
        this.fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color backgroundColour = ResManager.getColor("BackgroundColour");
        Color bidTitleBGColor = ResManager.getColor("BidTitleBGColor");
        Color askTitleBGColor = ResManager.getColor("AskTitleBGColor");
        Color bidBGColor = ResManager.getColor("CaptionBGColor");
        Color askBGColor = ResManager.getColor("BackgroundColour");
        Color bidTextColor = ResManager.getColor("BidTextColor");
        Color askTextColor = ResManager.getColor("AskTextColor");
        Color bidHeaderTextColor = ResManager.getColor("BidHeaderTextColor");
        Color askHeaderTextColor = ResManager.getColor("AskHeaderTextColor");
        Color lpCodeBidBgColor = ResManager.getColor("LPCodeBidBgColor");
        Color lpCodeAskBgColor = ResManager.getColor("LPCodeAskBgColor");
        // Color textColor = ResManager.getColor("TextColor");
        Color textColor = ResManager.getColor("ColNameColor");

        this.setBackground(backgroundColour);
        bidTitlePanel.setBackground(bidTitleBGColor);
        askTitlePanel.setBackground(askTitleBGColor);
        bidPriceName.setForeground(bidHeaderTextColor);
        bidPriceValue.setForeground(bidHeaderTextColor);
        askPriceName.setForeground(askHeaderTextColor);
        askPriceValue.setForeground(askHeaderTextColor);
        brokerQueue.setBackground(backgroundColour);
        brokerQueue.setColors(bidBGColor, askBGColor, bidTextColor, askTextColor, lpCodeBidBgColor, lpCodeAskBgColor,
                              textColor);
    }

    public void setFont() {
        // Font bidAskNameFont = ResManager.getFont("BidAskNameFont");
        // Font bidAskValueSmallFont = ResManager.getFont("BidAskValueSmallFont");

        Font bidAskNameFont = null;
        Font bidAskValueSmallFont = null;
        if (screen != null) {
            ScreenViewType scrViewType = screen.getScreenViewType();
            switch (scrViewType) {
            case MIQ_DQ: {
                bidAskNameFont = ResManager.getFont("MedSingleQuoteScreen.BidAskNameFont");
                bidAskValueSmallFont = ResManager.getFont("MedSingleQuoteScreen.BidAskValueSmallFont");

                Font brokerCodeFont = ResManager.getFont("MiqDQ.BrokerQueueCodeFont");
                Font brokerNameFont = ResManager.getFont("MiqDQ.BrokerQueueWordFont");
                Font spreadPriceFont = ResManager.getFont("MiqDQ.BrokerQueueNumFont");
                brokerQueue.setFont(brokerCodeFont, brokerNameFont, spreadPriceFont);
                break;
            }
            case MIQ: {
                bidAskNameFont = ResManager.getFont("MedSingleQuoteScreen.BidAskNameFont");
                bidAskValueSmallFont = ResManager.getFont("MedSingleQuoteScreen.BidAskValueSmallFont");

                Font brokerCodeFont = ResManager.getFont("MedSingleQuoteScreen.BrokerQueueCodeFont");
                Font brokerNameFont = ResManager.getFont("MedSingleQuoteScreen.BrokerQueueWordFont");
                Font spreadPriceFont = ResManager.getFont("MedSingleQuoteScreen.BrokerQueueNumFont");
                brokerQueue.setFont(brokerCodeFont, brokerNameFont, spreadPriceFont);
                break;
            }
            default: {
                bidAskNameFont = ResManager.getFont("BidAskNameFont");
                bidAskValueSmallFont = ResManager.getFont("BidAskValueSmallFont");
                brokerQueue.setFont();
                break;
            }
            }
        }

        bidPriceName.setBaseFont(bidAskNameFont);
        askPriceName.setBaseFont(bidAskNameFont);
        bidPriceValue.setBaseFont(bidAskValueSmallFont);
        askPriceValue.setBaseFont(bidAskValueSmallFont);
        // brokerQueue.setFont();
    }

    public void setText() {
        bidPriceName.setText(ResManager.getText("SingleQuoteScreen.bidTitle"));
        askPriceName.setText(ResManager.getText("SingleQuoteScreen.askTitle"));
    }
}
