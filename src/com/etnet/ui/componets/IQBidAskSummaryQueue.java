package com.etnet.ui.componets;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Map;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.Border;

import com.etnet.client.IQClient;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.fieldstruct.BidAskSummaryMap;
import com.etnet.storage.struct.fieldstruct.BidAskSummaryStruct;
import com.etnet.storage.structformatter.chartformatter.grouping.GroupingController;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.miq.ScreenViewType;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.Formatter;
import com.etnet.ui.util.PushInfoOutHelper;

public class IQBidAskSummaryQueue extends JPanel implements Refreshable {
    private int ROWS = 5;
    private String lotSize = "";

    private IQLabel[] bidLeftBracket;
    private IQLabel[] bidNo;
    private IQLabel[] bidRightBracket;
    private IQLabel[] bidVolume;

    private String[] bidNo_orginal;
    private String[] bidVolume_orginal;
    private long[] bidUpdateTimestamp;

    private IQLabel[] askLeftBracket;
    private IQLabel[] askNo;

    private IQLabel[] askRightBracket;
    private IQLabel[] askVolume;

    private IQLabel[] bidBlank;
    private IQLabel[] askBlank;
    private IQLabel[] middleBlank;

    private String[] askNo_orginal;
    private String[] askVolume_orginal;

    private String[] askPrice_orginal;
    private String[] bidPrice_orginal;
    private long[] askUpdateTimestamp;

    private Vector<JPanel> bidRows;
    private Vector<JPanel> askRows;

    private Double bidPrice = null;
    private Double askPrice = null;
    private String type = null;

    public static final int BID = 0;
    public static final int ASK = 1;
    private JPopupMenu popupBox = null;
    private IQLabel popupLabel = null;
    private MouseMonitor mouseMonitor = new MouseMonitor();

    private Color bidFgColor = null;
    private Color askFgColor = null;
    private Color bgColor = Color.WHITE;
    private Color bgColor_ext = Color.WHITE;
    private Color flashfgColor = Color.WHITE;
    private boolean isEmpty = true;
    private boolean isMIQ = false;
    private boolean isDTDC = false;

    private ScreenViewType scrViewtype = ScreenViewType.FIQ;

    private int dataRowFromIndex = 0; // which data row is the first row to display. dataRowFromIndex + maxRows <=
    // dataRowCnt
    // private boolean isExtendQueuePanel = false;
    private boolean isExpand = true;
    private final boolean accurateVolume = false;

    private Border highlightBorder4Change = null;
    private Color highlightBgColor4Change = null;
    private Color highlightBorderColor4Change = null;

    private Border highlightBorder4Change_ext = null;
    private Color highlightBgColor4Change_ext = null;
    private Color highlightBorderColor4Change_ext = null;

    private boolean isUpdateIndicate = true;
    private boolean isExtraPanel = false;
    Screen screen;

    ActionListener timerAction = new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            resetColor();
        }
    };

    private final int checkInterval = 1000;// how long to check the color to disable the color indicator
    Timer timer = new Timer(checkInterval, timerAction);
    private final int updateInterval = 2000; // how long to update/ reset the color to disable the color indicator
    private final int maxNoColorResetTimes = 120; // how many max times does allow to no color to update in Timer
    private int currNoColorResetTimes = 0;// current times does allow to no

    public IQBidAskSummaryQueue(Screen screen, ScreenViewType srcViewtype, int RowCnt, int dataRowFromIndex) {

        this(screen, srcViewtype);
        // this.rowCnt = RowCnt;
        if (RowCnt < this.ROWS) {
            ROWS = RowCnt;
        }

        this.dataRowFromIndex = dataRowFromIndex;
        this.layoutGUI();
    }

    public IQBidAskSummaryQueue(Screen screen, ScreenViewType srcViewtype) {
        this.screen = screen;
        this.scrViewtype = srcViewtype;
        this.setOpaque(false);
        this.createPopupBox();

        bidLeftBracket = new IQLabel[ROWS];
        bidNo = new IQLabel[ROWS];
        bidRightBracket = new IQLabel[ROWS];
        bidVolume = new IQLabel[ROWS];

        askLeftBracket = new IQLabel[ROWS];
        askVolume = new IQLabel[ROWS];
        askRightBracket = new IQLabel[ROWS];
        askNo = new IQLabel[ROWS];

        bidRows = new Vector<JPanel>(ROWS);
        askRows = new Vector<JPanel>(ROWS);

        askNo_orginal = new String[ROWS];
        askPrice_orginal = new String[ROWS];
        askVolume_orginal = new String[ROWS];
        askUpdateTimestamp = new long[ROWS];

        bidNo_orginal = new String[ROWS];
        bidPrice_orginal = new String[ROWS];
        bidVolume_orginal = new String[ROWS];
        bidUpdateTimestamp = new long[ROWS];

        bidBlank = new IQLabel[ROWS];
        askBlank = new IQLabel[ROWS];
        middleBlank = new IQLabel[ROWS];

        for (int i = 0; i < ROWS; i++) {

            bidLeftBracket[i] = new IQLabel("(");
            bidNo[i] = new IQLabel("999");
            bidRightBracket[i] = new IQLabel(")");
            bidVolume[i] = new IQLabel("999K");

            askLeftBracket[i] = new IQLabel("(");
            askVolume[i] = new IQLabel("999K");
            askRightBracket[i] = new IQLabel(")");
            askNo[i] = new IQLabel("999");

            bidLeftBracket[i].setHorizontalAlignment(SwingConstants.LEFT);
            bidNo[i].setHorizontalAlignment(SwingConstants.RIGHT);
            bidRightBracket[i].setHorizontalAlignment(SwingConstants.RIGHT);
            bidVolume[i].setHorizontalAlignment(SwingConstants.RIGHT);

            askLeftBracket[i].setHorizontalAlignment(SwingConstants.RIGHT);
            askVolume[i].setHorizontalAlignment(SwingConstants.RIGHT);
            askRightBracket[i].setHorizontalAlignment(SwingConstants.RIGHT);
            askNo[i].setHorizontalAlignment(SwingConstants.RIGHT);

            JPanel panel = new JPanel();
            panel.setOpaque(true);
            panel.addMouseListener(mouseMonitor);
            bidRows.add(panel);

            if (IQClient.getInstance().enableBringBrokerPrice().equals("true")) {
                enableClickToPushTransInfo(panel);

            }

            panel = new JPanel();
            panel.setOpaque(true);
            panel.addMouseListener(mouseMonitor);
            if (IQClient.getInstance().enableBringBrokerPrice().equals("true")) {
                enableClickToPushTransInfo(panel);
            }
            askRows.add(panel);

            askNo_orginal[i] = "";
            askPrice_orginal[i] = "";
            askVolume_orginal[i] = "";
            askUpdateTimestamp[i] = 0;

            bidNo_orginal[i] = "";
            bidPrice_orginal[i] = "";
            bidVolume_orginal[i] = "";
            bidUpdateTimestamp[i] = 0;

            bidBlank[i] = new IQLabel("");
            askBlank[i] = new IQLabel("");
            middleBlank[i] = new IQLabel("");
        }

        this.layoutGUI();
    }

    private void layoutGUI() {
        double miqBidSize[][] = { { 0.0, 1.0 / 10, 3.3 / 10, 1.0 / 10, TableLayout.FILL, 4.5 / 10 },
                { TableLayout.FILL } };
        double miqAskSize[][] = { { 4.5 / 10, TableLayout.FILL, 1.0 / 10, 3.3 / 10, 1.0 / 10, 0.0 },
                { TableLayout.FILL } };

        double fiqBidSize[][] = { { 2, 1.0 / 10, 3.0 / 10, 1.0 / 10, TableLayout.FILL, 4.5 / 10 }, { TableLayout.FILL } };
        double fiqAskSize[][] = { { 4.5 / 10, TableLayout.FILL, 1.0 / 10, 3.0 / 10, 1.0 / 10, 2 }, { TableLayout.FILL } };

        double bidSize[][] = isMIQ ? miqBidSize : fiqBidSize;
        double askSize[][] = isMIQ ? miqAskSize : fiqAskSize;

        switch (scrViewtype) {
        case MIQ_DQ:
        case MIQ_MQ:
        case MIQ: {
            bidSize = miqBidSize;
            askSize = miqAskSize;
            break;
        }
        default: {
            bidSize = fiqBidSize;
            askSize = fiqAskSize;
            break;
        }
        }

        TableLayout bidLayout = new TableLayout(bidSize);
        TableLayout askLayout = new TableLayout(askSize);
        for (int i = 0; i < ROWS; i++) {
            bidRows.get(i).setLayout(bidLayout);
            bidRows.get(i).add(bidLeftBracket[i], "1, 0");
            bidRows.get(i).add(bidNo[i], "2, 0");
            bidRows.get(i).add(bidRightBracket[i], "3, 0");
            bidRows.get(i).add(bidBlank[i], "4, 0");

            // bidRows.get(i).setBackground(Color.RED);

            bidRows.get(i).add(bidVolume[i], "5, 0");
            askRows.get(i).setLayout(askLayout);
            askRows.get(i).add(askVolume[i], "0, 0");
            askRows.get(i).add(askLeftBracket[i], "2, 0");
            askRows.get(i).add(askNo[i], "3, 0");
            askRows.get(i).add(askRightBracket[i], "4, 0");
        }

        double[] rowSize = new double[this.ROWS];

        double[] colSize = new double[] { TableLayoutConstants.FILL, 1, TableLayoutConstants.FILL };

        for (int i = 0; i < this.ROWS; i++) {
            rowSize[i] = TableLayoutConstants.FILL;
        }

        this.setLayout(new TableLayout(new double[][] { colSize, rowSize }));

        for (int i = 0; i < this.ROWS; i++) {
            this.add(bidRows.get(i), "0, " + i);
            this.add(askRows.get(i), "2, " + i);
            this.add(middleBlank[i], "1, " + i);
        }
    }

    public void removeBidAskSummaryBracket() {
        if (ROWS > 0) {
            TableLayout bidLayout = (TableLayout) bidRows.get(0).getLayout();
            double lBracket = bidLayout.getColumn(1);
            double rBracket = bidLayout.getColumn(3);
            double bid = bidLayout.getColumn(2);
            bidLayout.setColumn(1, 0);
            bidLayout.setColumn(3, 0);
            bidLayout.setColumn(2, (lBracket + rBracket + bid + 0.05));

            TableLayout askLayout = (TableLayout) askRows.get(0).getLayout();
            double lefBracket = askLayout.getColumn(2);
            double rightBracket = askLayout.getColumn(4);
            double ask = askLayout.getColumn(3);
            askLayout.setColumn(2, 0);
            askLayout.setColumn(4, 0);
            askLayout.setColumn(3, (lefBracket + rightBracket + ask + 0.05));
        }
    }

    private MouseAdapter pushTransInfoMouseListener;
    private boolean isUseSHHongKong = false;
    private IQLabel priceNameLabel;
    private IQLabel valumnNameLabel;
    private IQLabel peopleNameLabel;
    private IQLabel priceLabel;
    private IQLabel valumnLabel;
    private IQLabel peopleLabel;
    private JPanel aSharePopupTipContentPanel;

    private void enableClickToPushTransInfo(JComponent comp) {
        if (pushTransInfoMouseListener == null) {
            pushTransInfoMouseListener = new MouseAdapter() {
                public void mousePressed(MouseEvent e) {
                    int flag = IQBidAskSummaryQueue.BID;
                    int spreadNo = bidRows.indexOf(e.getSource());
                    if (spreadNo >= 0) {
                        flag = IQBidAskSummaryQueue.BID;
                    } else {
                        spreadNo = askRows.indexOf(e.getSource());
                        if (spreadNo >= 0) {
                            flag = IQBidAskSummaryQueue.ASK;
                        } else {
                            return;
                        }
                    }

                    popupTransInfoOut(flag, spreadNo);
                };
            };
        }
        comp.addMouseListener(pushTransInfoMouseListener);
    }

    /**
     * @param flag
     *            : 0->bid, 1->ask
     * @param spreadNo
     *            : The row No. of the TransQueue
     */

    public static final String MARKET_TARGET = "A";

    public void popupTransInfoOut(int flag, int spreadNo) {
        if (spreadNo >= bidVolume.length) {
            return;
        }
        String code = screen.getCode();
        String type = null;
        String price = null;
        String volume = null;
        String market = "";
        if (flag == IQBidAskSummaryQueue.BID) {
            type = "0";
            if (GroupingController.is_SH_Code(code) || GroupingController.is_SZ_Code(code)) {
                price = this.bidPrice_orginal[spreadNo];
            } else {
                price = getSpreadPrice(spreadNo, flag);
            }
            if (accurateVolume) {
                volume = bidVolume_orginal[spreadNo]; // Changed by Rocky
            } else {
                volume = bidVolume[spreadNo].getText();
            }
        } else if (flag == IQBidAskSummaryQueue.ASK) {
            type = "1";
            if (GroupingController.is_SH_Code(code) || GroupingController.is_SZ_Code(code)) {
                price = this.askPrice_orginal[spreadNo];// Fixed ZenTao Bug#13791
            } else {
                price = getSpreadPrice(spreadNo, flag);
            }

            if (accurateVolume) {
                volume = askVolume_orginal[spreadNo];// changed Rocky
            } else {
                volume = askVolume[spreadNo].getText();
            }
        }

        if (GroupingController.is_SH_Code(code) || GroupingController.is_SZ_Code(code)) {
            market = code.split("\\.")[0] + MARKET_TARGET;
            code = code.split("\\.")[1];
        }
        if (isDTDC) {
            String codeDTDC = StaticDataController.getDTDCCode(code);
            if (codeDTDC != null && !codeDTDC.equals("")) {
                code = codeDTDC;
            }
        }
        PushInfoOutHelper.pushTransInfoOut(code, type, price, volume, lotSize, market);
    }

    private void createPopupBox() {
        popupLabel = new IQLabel(" ");
        popupLabel.setHorizontalAlignment(SwingConstants.CENTER);
        popupBox = new JPopupMenu();
        popupBox.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        popupBox.add(popupLabel, "0, 0");
    }

    private JPanel createASharePopupContent() {
        aSharePopupTipContentPanel = new JPanel();
        aSharePopupTipContentPanel.setLayout(new TableLayout(new double[][] { { 0.3, 0.3, TableLayout.FILL },
                { 0.48, TableLayout.FILL } }));
        priceNameLabel = new IQLabel();
        valumnNameLabel = new IQLabel();
        peopleNameLabel = new IQLabel();
        priceLabel = new IQLabel();
        valumnLabel = new IQLabel();
        peopleLabel = new IQLabel();

        priceNameLabel.setHorizontalAlignment(JLabel.CENTER);
        valumnNameLabel.setHorizontalAlignment(JLabel.CENTER);
        peopleNameLabel.setHorizontalAlignment(JLabel.CENTER);
        priceLabel.setHorizontalAlignment(JLabel.CENTER);
        valumnLabel.setHorizontalAlignment(JLabel.CENTER);
        peopleLabel.setHorizontalAlignment(JLabel.CENTER);
        aSharePopupTipContentPanel.add(priceNameLabel, "0,0");
        aSharePopupTipContentPanel.add(valumnNameLabel, "1,0");
        aSharePopupTipContentPanel.add(peopleNameLabel, "2,0");
        aSharePopupTipContentPanel.add(priceLabel, "0,1");
        aSharePopupTipContentPanel.add(valumnLabel, "1,1");
        aSharePopupTipContentPanel.add(peopleLabel, "2,1");
        return aSharePopupTipContentPanel;
    }

    private void initFontAndText() {
        aSharePopupTipContentPanel.setBackground(Color.white);
        priceNameLabel.setText(ResManager.getText("SHHongKongQuote.BidAskIndicationPrice"));
        valumnNameLabel.setText(ResManager.getText("SHHongKongQuote.BidAskIndicationVolumn"));
        peopleNameLabel.setText(ResManager.getText("SHHongKongQuote.BidAskIndicationPeople"));

        Font nameFont = ResManager.getFont("SHHongKongQuoteScreen.BidAskIndicationFont");
        Font valueFont = ResManager.getFont("SHHongKongQuoteScreen.BidAskIndicationValueFont");
        priceNameLabel.setBaseFont(nameFont);
        valumnNameLabel.setBaseFont(nameFont);
        peopleNameLabel.setBaseFont(nameFont);
        priceLabel.setBaseFont(valueFont);
        valumnLabel.setBaseFont(valueFont);
        peopleLabel.setBaseFont(valueFont);

        Color fgNameColor = ResManager.getColor("SHHongKongQuoteScreen.BidAskIndicationFgColor");
        Color fgValueColor = Color.BLACK;
        priceNameLabel.setForeground(fgNameColor);
        valumnNameLabel.setForeground(fgNameColor);
        peopleNameLabel.setForeground(fgNameColor);
        priceLabel.setForeground(fgValueColor);
        valumnLabel.setForeground(fgValueColor);
        peopleLabel.setForeground(fgValueColor);
    }

    public void refresh(String fieldID, Object value) {
        refresh(fieldID, value, false);
    }

    public void setUseSHHongKong(boolean isUseSHHongKong) {
        this.isUseSHHongKong = isUseSHHongKong;
        if (this.isUseSHHongKong) {
            JPanel contentPanel = createASharePopupContent();
            popupBox.removeAll();
            popupBox.add(contentPanel, "0, 0");
        }
    }

    public synchronized void refresh(String fieldID, Object value, boolean isSnapshot) {
        Map<Integer, BidAskSummaryStruct> map = ((BidAskSummaryMap) value).getMap();
        BidAskSummaryStruct struct = null;
        int spreadNo = 0;
        int rowIndex = 0;
        String txt = "";
        boolean bNeedUpdaateAsk = false;
        boolean bNeedUpdaateBid = false;
        long timeStamp = System.currentTimeMillis();
        this.isUpdateIndicate = ResManager.isUpdateIndicate();
        for (Integer key : map.keySet()) {
            struct = map.get(key);
            if (struct != null) {

                spreadNo = struct.getSpreadNo();
                rowIndex = spreadNo - dataRowFromIndex;
                bNeedUpdaateAsk = false;
                bNeedUpdaateBid = false;

                if (rowIndex < this.ROWS && rowIndex >= 0) {
                    if (isUseSHHongKong) {
                        if ((txt = struct.getBidPrice()) != null) {
                            if (!this.bidPrice_orginal[rowIndex].equalsIgnoreCase(txt)) {
                                bNeedUpdaateBid = true;
                                bidPrice_orginal[rowIndex] = txt;
                                if (!txt.trim().equals("")) {
                                    double price = Double.parseDouble(txt);
                                    if (price > 999.999) {
                                        txt = Formatter.formatDecimal(txt, 2);
                                    } else {
                                        txt = Formatter.formatDecimal(txt, 3);
                                    }
                                }
                                bidNo[rowIndex].setText(txt);
                            }
                        }
                        if (struct.getBidNumber() != null) {
                            bidNo_orginal[rowIndex] = struct.getBidNumber();
                        }
                    } else {
                        if ((txt = struct.getBidNumber()) != null) {
                            if (!this.bidNo_orginal[rowIndex].equalsIgnoreCase(txt)) {
                                bNeedUpdaateBid = true;
                                bidNo_orginal[rowIndex] = txt;

                                txt = Formatter.getNumberOfOrderDisplay(txt);
                                bidNo[rowIndex].setText(txt);
                            }
                        }
                    }

                    if ((txt = struct.getBidVolume()) != null) {
                        if (!this.bidVolume_orginal[rowIndex].equalsIgnoreCase(txt)) {
                            bNeedUpdaateBid = true;

                            bidVolume_orginal[rowIndex] = txt; // added by Rocky

                            txt = Formatter.getNumberOfShareDisplay(txt);
                            bidVolume[rowIndex].setText(txt);

                        }
                    } else {
                        txt = struct.getBidVolume();
                    }

                    if (isUseSHHongKong) {
                        if ((txt = struct.getAskPrice()) != null) {
                            if (!this.askPrice_orginal[rowIndex].equalsIgnoreCase(txt)) {
                                bNeedUpdaateAsk = true;
                                askPrice_orginal[rowIndex] = txt;
                                if (!txt.trim().equals("")) {
                                    double price = Double.parseDouble(txt);
                                    if (price > 999.999) {
                                        txt = Formatter.formatDecimal(txt, 2);
                                    } else {
                                        txt = Formatter.formatDecimal(txt, 3);
                                    }
                                }
                                askNo[rowIndex].setText(txt);
                            }
                            if (struct.getAskNumber() != null) {
                                askNo_orginal[rowIndex] = struct.getAskNumber();
                            }
                        }
                    } else {
                        if ((txt = struct.getAskNumber()) != null) {
                            if (!this.askNo_orginal[rowIndex].equalsIgnoreCase(txt)) {
                                bNeedUpdaateAsk = true;
                                askNo_orginal[rowIndex] = txt;

                                txt = Formatter.getNumberOfOrderDisplay(txt);
                                askNo[rowIndex].setText(txt);

                            }
                        }
                    }

                    if ((txt = struct.getAskVolume()) != null) {
                        if (!this.askVolume_orginal[rowIndex].equalsIgnoreCase(txt)) {
                            bNeedUpdaateAsk = true;
                            askVolume_orginal[rowIndex] = txt;

                            txt = Formatter.getNumberOfShareDisplay(txt);
                            askVolume[rowIndex].setText(txt);

                        }
                    }

                    if (bNeedUpdaateBid && this.isUpdateIndicate && !isSnapshot) {

                        if (this.isExtraPanel) {
                            this.bidRows.get(rowIndex).setBackground(this.highlightBgColor4Change_ext);
                        } else {
                            this.bidRows.get(rowIndex).setBackground(this.highlightBgColor4Change);
                        }

                        this.bidUpdateTimestamp[rowIndex] = timeStamp;
                    }

                    if (bNeedUpdaateAsk && this.isUpdateIndicate && !isSnapshot) {
                        if (this.isExtraPanel) {
                            this.askRows.get(rowIndex).setBackground(this.highlightBgColor4Change_ext);
                        } else {
                            this.askRows.get(rowIndex).setBackground(this.highlightBgColor4Change);
                        }

                        this.askUpdateTimestamp[rowIndex] = timeStamp;
                    }

                    if (this.isUpdateIndicate && !timer.isRunning()) {
                        timer.start();
                    }

                    this.isEmpty = false;
                }
            }

        }
        this.revalidate();
        this.repaint();
    }

    public void resetColor() {
        long timeStamp = System.currentTimeMillis();

        boolean noClorReset = true;

        for (int i = 0; i < ROWS; i++) {
            if (this.askUpdateTimestamp[i] != 0 && timeStamp - this.askUpdateTimestamp[i] > this.updateInterval) {
                // askVolume[i].setForeground(askFgColor);
                // askLeftBracket[i].setForeground(askFgColor);
                // askNo[i].setForeground(askFgColor);
                // askRightBracket[i].setForeground(askFgColor);
                if (isExtraPanel) {
                    this.askRows.get(i).setBackground(this.bgColor_ext);
                } else {
                    this.askRows.get(i).setBackground(this.bgColor);
                }
                // this.askRows.get(i).setBorder(this.emptyBorder);

                // bidLeftBracket[rowIndex].setForeground(this.flashfgColor);
                // bidVolume[rowIndex].setForeground(this.flashfgColor);
                // bidRightBracket[rowIndex].setForeground(this.flashfgColor);
                // bidNo[rowIndex].setForeground(this.flashfgColor);

                askUpdateTimestamp[i] = 0;
                noClorReset = false;
                // askVolume[i].setBackground(this.bgColor);
                // askLeftBracket[i].setBackground(this.bgColor);
                // askNo[i].setBackground(this.bgColor);
                // askRightBracket[i].setBackground(this.bgColor);
            }

            if (bidUpdateTimestamp[i] != 0 && timeStamp - this.bidUpdateTimestamp[i] > this.updateInterval) {
                bidLeftBracket[i].setForeground(bidFgColor);

                bidNo[i].setForeground(bidFgColor);
                bidRightBracket[i].setForeground(bidFgColor);
                bidVolume[i].setForeground(bidFgColor);

                if (isExtraPanel) {
                    this.bidRows.get(i).setBackground(this.bgColor_ext);
                } else {
                    this.bidRows.get(i).setBackground(this.bgColor);
                }

                // this.bidRows.get(i).setBorder(this.emptyBorder);

                bidUpdateTimestamp[i] = 0;
                noClorReset = false;
                // bidLeftBracket[i].setBackground(this.bgColor);
                // bidNo[i].setBackground(this.bgColor);
                // bidRightBracket[i].setBackground(this.bgColor);
                // bidVolume[i].setBackground(this.bgColor);
            }
        }

        // if in the times of maxNoColorResetTimes, there is no color to reset, then we stop this timer.
        if (noClorReset && this.currNoColorResetTimes++ > this.maxNoColorResetTimes) {
            timer.stop();
            this.currNoColorResetTimes = 0;
        }
    }

    public void setFonts(Font bidAskSummaryFont) {
        for (int i = 0; i < ROWS; i++) {
            bidLeftBracket[i].setBaseFont(bidAskSummaryFont);
            bidNo[i].setBaseFont(bidAskSummaryFont);
            bidRightBracket[i].setBaseFont(bidAskSummaryFont);
            bidVolume[i].setBaseFont(bidAskSummaryFont);

            askLeftBracket[i].setBaseFont(bidAskSummaryFont);
            askVolume[i].setBaseFont(bidAskSummaryFont);
            askRightBracket[i].setBaseFont(bidAskSummaryFont);
            askNo[i].setBaseFont(bidAskSummaryFont);
        }
        popupLabel.setBaseFont(bidAskSummaryFont);
    }

    // override
    public void inactive() {
        // System.err.println("in inActive of IQBiDaskSummary...");
        if (this.timer.isRunning()) {
            this.timer.stop();
            // System.err.println(" stop the timer.");
        }

    }

    public void clearData() {
        bidPrice = null;
        askPrice = null;
        for (int i = 0; i < ROWS; i++) {
            bidNo[i].setText("");
            bidVolume[i].setText("");
            askNo[i].setText("");
            askVolume[i].setText("");
            this.bidUpdateTimestamp[i] = 1;
            this.askUpdateTimestamp[i] = 1;

            askNo_orginal[i] = "";
            askPrice_orginal[i] = "";
            askVolume_orginal[i] = "";

            bidNo_orginal[i] = "";
            bidPrice_orginal[i] = "";
            bidVolume_orginal[i] = "";

        }
        this.resetColor();
        this.currNoColorResetTimes = 0;
        isEmpty = true;
        this.lotSize = "";
        if (this.timer.isRunning()) {
            this.timer.stop();
        }
    }

    public void setColors(Color bidFgColor, Color askFgColor) {

        Color backgroundColour = ResManager.getColor("BackgroundColour");
        Color backgroundColour_ext = ResManager.getColor("BackgroundColour_ext");

        this.highlightBgColor4Change = ResManager.getColor("UI.HightLightBgColor");
        this.highlightBorderColor4Change = ResManager.getColor("UI.HightLightBorderColor");

        this.highlightBgColor4Change_ext = ResManager.getColor("UI.HightLightBgColor_ext");
        this.highlightBorderColor4Change_ext = ResManager.getColor("UI.HightLightBorderColor_ext");

        this.bgColor = backgroundColour;
        this.bgColor_ext = backgroundColour_ext;

        this.setOpaque(true);
        this.setBackground(backgroundColour);

        // this.setBackground(Color.red);
        for (int i = 0; i < ROWS; i++) {
            bidLeftBracket[i].setForeground(bidFgColor);
            bidNo[i].setForeground(bidFgColor);
            bidRightBracket[i].setForeground(bidFgColor);
            bidVolume[i].setForeground(bidFgColor);

            // System.err.println("bidVolume=" + bidVolume[i].getText());
            // System.err.println("bidNo=" + bidNo[i].getText());
            //            

            askVolume[i].setForeground(askFgColor);
            askLeftBracket[i].setForeground(askFgColor);
            askNo[i].setForeground(askFgColor);
            askRightBracket[i].setForeground(askFgColor);

            middleBlank[i].setOpaque(true);
            middleBlank[i].setBackground(backgroundColour);

            bidRows.get(i).setBackground(backgroundColour);
            askRows.get(i).setBackground(backgroundColour);

            if (isExtraPanel) {
                bidRows.get(i).setBackground(backgroundColour_ext);
                middleBlank[i].setBackground(backgroundColour_ext);
                askRows.get(i).setBackground(backgroundColour_ext);
            }
        }

        this.bidFgColor = bidFgColor;
        this.askFgColor = askFgColor;

        popupBox.setBackground(Color.WHITE);
        popupBox.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));

        this.highlightBorder4Change = BorderFactory.createLineBorder(this.highlightBorderColor4Change, 1);
        this.highlightBorder4Change_ext = BorderFactory.createLineBorder(this.highlightBorderColor4Change_ext, 1);
        this.isUpdateIndicate = ResManager.isUpdateIndicate();

        this.revalidate();
        this.repaint();
    }

    private String getSpreadPrice(int spreadNo, int bidAskFlag) {
        Double price = null;

        spreadNo = spreadNo + this.dataRowFromIndex;

        switch (bidAskFlag) {
        case IQBidAskSummaryQueue.BID: {
            spreadNo = spreadNo * (-1);
            price = this.bidPrice;
            break;
        }
        case IQBidAskSummaryQueue.ASK: {
            // spreadNo = spreadNo * (1);
            price = this.askPrice;
            break;
        }
        default:
            break;
        }
        return Util.getSpreadPrice(type, price, spreadNo);
    }

    public Double getBidPrice() {
        return bidPrice;
    }

    public void setBidPrice(Double bidPrice) {
        this.bidPrice = bidPrice;
    }

    public Double getAskPrice() {
        return askPrice;
    }

    public void setAskPrice(Double askPrice) {
        this.askPrice = askPrice;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    // we have to change this function.
    private class MouseMonitor extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent e) {
            if (!isEmpty) {
                if (!StaticDataController.isSZShareCode(screen.getCode())) {
                    popupTip(e);
                }
            }
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            popupBox.setVisible(false);
        }
    }

    public synchronized void popupTip(MouseEvent e) {
        JPanel rowPanel = (JPanel) (e.getSource());
        int flag = IQBidAskSummaryQueue.BID;
        int spreadNo = 0;
        if (bidRows.contains(rowPanel)) {
            flag = IQBidAskSummaryQueue.BID;
            spreadNo = bidRows.indexOf(rowPanel);
        } else if (askRows.contains(rowPanel)) {
            flag = IQBidAskSummaryQueue.ASK;
            spreadNo = askRows.indexOf(rowPanel);
        }
        if (isUseSHHongKong) {
            this.initFontAndText();
            if (setAShareTip(flag, spreadNo)) {
                int popupWidth = 2 * rowPanel.getWidth() - 20;
                popupBox.setPopupSize(new Dimension(popupWidth, 2 * rowPanel.getHeight()));
                if (flag == IQBidAskSummaryQueue.ASK) {
                    popupBox.show(rowPanel, rowPanel.getWidth() - popupWidth + 15, -2 * rowPanel.getHeight() + 3);
                } else {
                    popupBox.show(rowPanel, 0, -2 * rowPanel.getHeight() + 3);
                }
            }
        } else {
            String spreadPrice = getSpreadPrice(spreadNo, flag);
            if (!"".equals(spreadPrice)) {
                popupLabel.setText(spreadPrice);
                popupBox.setPopupSize(new Dimension(rowPanel.getWidth(), rowPanel.getHeight()));
                popupBox.show(rowPanel, 0, -rowPanel.getHeight() + 5);
            }
        }
    }

    private boolean setAShareTip(int flag, int spreadNo) {
        String price = "";
        String volumn = "";
        String people = getNumber(spreadNo, flag);
        if (flag == IQBidAskSummaryQueue.ASK) {
            price = askNo[spreadNo].getText();
            volumn = askVolume[spreadNo].getText();
        } else if (flag == IQBidAskSummaryQueue.BID) {
            price = bidNo[spreadNo].getText();
            volumn = bidVolume[spreadNo].getText();
        }
        if ("".equals(price)) {
            return false;
        }
        this.priceLabel.setText(price);
        this.valumnLabel.setText(volumn);
        this.peopleLabel.setText(people);
        return true;
    }

    public boolean isEmpty() {
        return isEmpty;
    }

    public String getNumber(int spreadNo, int bidAskFlag) {
        switch (bidAskFlag) {
        case IQBidAskSummaryQueue.BID:
            if (spreadNo > -1 && spreadNo < bidNo_orginal.length && !"".equals(bidNo_orginal[spreadNo])) {
                // return "people=" + bidNo_orginal[spreadNo];
                return "( " + bidNo_orginal[spreadNo] + " )";
            }
            break;
        case IQBidAskSummaryQueue.ASK:
            if (spreadNo > -1 && spreadNo < askNo_orginal.length && !"".equals(askNo_orginal[spreadNo])) {
                // return "people=" + askNo_orginal[spreadNo];
                return "( " + askNo_orginal[spreadNo] + " )";
            }
            break;
        }
        return "";
    }

    public void setEmpty(boolean isEmpty) {
        this.isEmpty = isEmpty;
    }

    public boolean isExtraPanel() {
        return isExtraPanel;
    }

    public void setExtraPanel(boolean isExtraPanel) {
        this.isExtraPanel = isExtraPanel;
    }

    public void setLotSize(String lotSize) {
        this.lotSize = lotSize;
    }

    public void isDTDC(boolean flag) {
        isDTDC = flag;
    }
}
