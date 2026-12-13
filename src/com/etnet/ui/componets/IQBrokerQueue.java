package com.etnet.ui.componets;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.fieldstruct.BrokerMap;
import com.etnet.storage.struct.fieldstruct.BrokerStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.translog.Util;

public class IQBrokerQueue extends JPanel implements Refreshable {
    private IQLabel[] bidValueLabels;
    private IQLabel[] askValueLabels;

    private int rows = 0;
    private int cols = 0;
    private int items = 0;

    public static final int BROKER_CODE = 0;
    public static final int BROKER_NAME = 1;
    public static final int BID = 0;
    public static final int ASK = 1;

    private int displayStyle = BROKER_CODE;

    private IQScrollContentPanel bidPanel;
    private IQScrollContentPanel askPanel;
    private IQScrollPane bidJsp = null;
    private IQScrollPane askJsp = null;

    private Map<Integer, String[]> bidQueueMap = new HashMap<Integer, String[]>();
    private Map<Integer, String[]> askQueueMap = new HashMap<Integer, String[]>();
    private String[] bidQueueArray;
    private String[] askQueueArray;

    private Color bidBgColor = null;
    private Color askBgColor = null;
    private Color spreadFgColor = null;
    private Color bidFgColor = null;
    private Color askFgColor = null;

    private Font baseWordFont = null;
    private Font baseNumFont = null;

    private Font baseBrokerCodeFont = null;
    // private Font baseBrokerNameFont = null;
    // private Font baseSpreadPriceFont = null;

    private Double bidPrice = null;
    private Double askPrice = null;
    private String type = null;
    private String lpCode = null;

    private JPopupMenu popupBox = null;
    private IQLabel popupLabel = null;
    private Border emptyBorder = BorderFactory.createEmptyBorder(1, 1, 1, 1);
    private Color lpBidBorderColor = null;
    private Color lpAskBorderColor = null;
    // private Border bidLpCodeBorder = BorderFactory.createLineBorder(lpBidBorderColor);
    private Border outterBidLpCodeBorder = BorderFactory.createEmptyBorder(1, 1, 1, 1);
    private Border innerBidLpCodeBorder = BorderFactory.createLineBorder(lpBidBorderColor);
    private CompoundBorder bidLpCodeBorder = BorderFactory.createCompoundBorder(outterBidLpCodeBorder,
                                                                                innerBidLpCodeBorder);

    // private Border askLpCodeBorder = BorderFactory.createLineBorder(lpAskBorderColor);
    private Border outterAskLpCodeBorder = BorderFactory.createEmptyBorder(1, 1, 1, 1);
    private Border innerAskLpCodeBorder = BorderFactory.createLineBorder(lpAskBorderColor);
    private CompoundBorder askLpCodeBorder = BorderFactory.createCompoundBorder(outterAskLpCodeBorder,
                                                                                innerAskLpCodeBorder);

    private MouseMonitor mouseMonitor_code = new MouseMonitor(true);
    private MouseMonitor mouseMonitor_name = new MouseMonitor(false);

    private int bidMaxSpreadNo = 0;
    private int askMaxSpreadNo = 0;

    private Screen screen;

    // public IQBrokerQueue(int displayStyle)
    // {
    // this(displayStyle, null);
    // }

    public IQBrokerQueue(int displayStyle, Screen screen) {
        this.displayStyle = displayStyle;
        this.screen = screen;

        this.createPopupBox();

        if (displayStyle == BROKER_NAME) {
            rows = 40;
            cols = 2;
        } else if (displayStyle == BROKER_CODE) {
            rows = 10;
            cols = 4;
        }
        items = rows * cols;

        bidQueueArray = new String[items];
        askQueueArray = new String[items];
        for (int i = 0; i < items; i++) {
            bidQueueArray[i] = "";
            askQueueArray[i] = "";
        }

        bidValueLabels = new IQLabel[items];
        askValueLabels = new IQLabel[items];
        for (int i = 0; i < items; i++) {
            String str = 1001 + i + "";
            if (displayStyle == BROKER_NAME) {
                if (i >= rows) {
                    str = "中银国际证券";
                }
                bidValueLabels[i] = new IQLabel(str);
                askValueLabels[i] = new IQLabel(str);

                bidValueLabels[i].setOpaque(true);
                askValueLabels[i].setOpaque(true);

                bidValueLabels[i].addMouseListener(mouseMonitor_name);
                bidValueLabels[i].setBorder(emptyBorder);
                askValueLabels[i].setBorder(emptyBorder);
                askValueLabels[i].addMouseListener(mouseMonitor_name);
            } else if (displayStyle == BROKER_CODE) {
                bidValueLabels[i] = new IQLabel(str);
                askValueLabels[i] = new IQLabel(str);

                bidValueLabels[i].setOpaque(true);
                askValueLabels[i].setOpaque(true);

                bidValueLabels[i].addMouseListener(mouseMonitor_code);
                bidValueLabels[i].setBorder(emptyBorder);
                askValueLabels[i].setBorder(emptyBorder);
                askValueLabels[i].addMouseListener(mouseMonitor_code);
            }

            bidValueLabels[i].setHorizontalAlignment(SwingConstants.CENTER);
            askValueLabels[i].setHorizontalAlignment(SwingConstants.CENTER);
        }

        if (displayStyle == BROKER_NAME) {
            int i = rows;
            while (i < items) {
                bidValueLabels[i].setHorizontalAlignment(SwingConstants.LEFT);
                askValueLabels[i].setHorizontalAlignment(SwingConstants.LEFT);
                i++;
            }
        }

        double[] rowSize = new double[rows];
        for (int i = 0; i < rowSize.length; i++) {
            rowSize[i] = 1.0 / rows;
        }

        double[] colSize = new double[cols];
        for (int i = 0; i < colSize.length; i++) {
            if (displayStyle == BROKER_NAME) {
                if (i != colSize.length - 1) {
                    // colSize[i] = 1.0 / 5;
                    //
                    // if (screen != null)
                    // {
                    // if (screen.getScreenViewType() == ScreenViewType.MIQ)
                    // {
                    // colSize[i] = 1.4 / 5;
                    // }
                    // }

                    switch (screen.getScreenViewType()) {
                    case MIQ: {
                        colSize[i] = 1.4 / 5;
                        break;
                    }
                    case MIQ_DQ: {
                        colSize[i] = 1.4 / 5;
                        break;
                    }
                    default: {
                        colSize[i] = 1.0 / 5;
                        break;
                    }
                    }
                } else {
                    colSize[i] = TableLayoutConstants.FILL;
                }
            } else if (displayStyle == BROKER_CODE) {
                colSize[i] = 1.0 / cols;
            }
        }

        double[][] size = { colSize, rowSize };
        TableLayout tableLayout = new TableLayout(size);

        bidPanel = new IQScrollContentPanel();
        // bidPanel.setPreferredSize(new Dimension(204, 740)); //stephen: must there, but 39
        bidPanel.setPreferredSize(new Dimension(204, 759)); // stephen: must there, but 39
        // 740/40=18.5
        // +740 = 759
        bidPanel.setBaseWidth(204);
        bidPanel.setBaseHeight(740);
        bidPanel.setLayout(tableLayout);

        askPanel = new IQScrollContentPanel();
        // askPanel.setPreferredSize(new Dimension(204, 740)); //stephen: must there, but 39
        askPanel.setPreferredSize(new Dimension(204, 759)); // stephen: must there, but 39
        askPanel.setBaseWidth(204);
        askPanel.setBaseHeight(740);
        askPanel.setLayout(tableLayout);

        int n = 0;
        for (int i = 0; i < cols; i++) {
            for (int j = 0; j < rows; j++) {
                bidPanel.add(bidValueLabels[n], i + ", " + j);
                askPanel.add(askValueLabels[n], i + ", " + j);
                n++;
            }
        }

        // //////////////////////////

        double[] queueRowSize;
        if (displayStyle == IQBrokerQueue.BROKER_NAME) {
            queueRowSize = new double[20];
        } else {
            queueRowSize = new double[10];
        }

        for (int i = 0; i < queueRowSize.length; i++) {
            if (i == queueRowSize.length - 1) {
                queueRowSize[i] = TableLayout.FILL;
            } else {
                queueRowSize[i] = 1.0 / queueRowSize.length;
            }
        }

        this.setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL, TableLayoutConstants.FILL },
                queueRowSize }));

        if (displayStyle == IQBrokerQueue.BROKER_NAME) {
            bidJsp = new IQScrollPane(bidPanel);
            bidJsp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            bidJsp.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
            bidJsp.setBorder(null);

            askJsp = new IQScrollPane(askPanel);
            askJsp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            askJsp.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
            askJsp.setBorder(null);

            this.add(bidJsp, "0, 0, 0, " + (queueRowSize.length - 1));
            this.add(askJsp, "1, 0, 1, " + (queueRowSize.length - 1));
            return;
        }

        this.add(bidPanel, "0, 0, 0, " + (queueRowSize.length - 1));
        this.add(askPanel, "1, 0, 1, " + (queueRowSize.length - 1));
    }

    private void createPopupBox() {
        popupBox = new JPopupMenu();
        popupLabel = new IQLabel();

        popupBox.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        popupBox.add(popupLabel, "0, 0");
    }

    public void refresh(String fieldID, Object value, boolean isSnapshot) {
        refresh(fieldID, value);
    }

    public void refresh(String fieldID, Object value) {

        // try {
        // bidValueLabels.wait(1000);
        // } catch (InterruptedException e) {
        // } catch (Exception e) {
        // }

        BrokerMap brokerMap = (BrokerMap) value;
        Map<Integer, BrokerStruct> map = brokerMap.getMap();
        BrokerStruct struct = null;
        int spreadNo = 0;
        String[] brokerCodes = null;
        // System.out.println("");
        for (Integer key : map.keySet()) {
            struct = map.get(key);
            if (struct != null) {
                spreadNo = struct.getSpreadNo();
                if ((brokerCodes = struct.getBidBrokers()) != null) {
                    bidQueueMap.put(spreadNo, brokerCodes);
                } else {
                    bidQueueMap.put(spreadNo, null);
                }
                if ((brokerCodes = struct.getAskBrokers()) != null) {
                    askQueueMap.put(spreadNo, brokerCodes);
                } else {
                    askQueueMap.put(spreadNo, null);
                }

                // System.out.println("[bid] spreadNo = " + spreadNo + ", brokers = " +
                // TempUtil.getPrintedArrayString(struct.getBidBrokers()));
                // System.out.println("[ask] spreadNo = " + spreadNo + ", brokers = " +
                // TempUtil.getPrintedArrayString(struct.getAskBrokers()));
            }
        }

        bidMaxSpreadNo = brokerMap.getBidLim();
        askMaxSpreadNo = brokerMap.getAskLim();
        // System.out.println("bidMaxSpreadNo = " + bidMaxSpreadNo);
        // System.out.println("askMaxSpreadNo = " + askMaxSpreadNo);
        // System.out.println("");

        fillBidAskArray(IQBrokerQueue.BID);
        fillBidAskArray(IQBrokerQueue.ASK);

        /* refresh */
        refreshQueue();
    }

    public void redraw() {
        fillBidAskArray(IQBrokerQueue.BID);
        fillBidAskArray(IQBrokerQueue.ASK);

        /* refresh */
        refreshQueue();
    }

    private synchronized void refreshQueue() {
        // synchronized (bidValueLabels) {

        Font font = null;
        Font tempNumWordFont = new Font(baseNumFont.getName(), baseNumFont.getStyle(), baseNumFont.getSize());
        Font tempWordFont = new Font(baseWordFont.getName(), baseWordFont.getStyle(), baseWordFont.getSize());
        Font tempBrokerCodeFont = new Font(baseBrokerCodeFont.getName(), baseBrokerCodeFont.getStyle(),
                baseBrokerCodeFont.getSize());

        String text = "";
        int temp = 0;
        if (displayStyle == BROKER_NAME) {
            for (int i = 0, j = 0; i < rows; i++) {
                /* bid/ask broker code or spread no */
                text = bidQueueArray[j];
                if (text.startsWith("-")) {
                    bidValueLabels[i].setForeground(spreadFgColor);
                    bidValueLabels[i].setBorder(emptyBorder);
                    font = tempNumWordFont;
                } else {
                    bidValueLabels[i].setForeground(bidFgColor);
                    bidValueLabels[i].setBorder(isLPCode(text) ? bidLpCodeBorder : emptyBorder);
                    // font = tempNumWordFont;
                    font = tempBrokerCodeFont;
                }
                bidValueLabels[i].setBaseFont(font);
                bidValueLabels[i].setText(text);

                text = askQueueArray[j];
                if (text.startsWith("+")) {
                    askValueLabels[i].setForeground(spreadFgColor);
                    askValueLabels[i].setBorder(emptyBorder);
                    font = tempNumWordFont;
                } else {
                    askValueLabels[i].setForeground(askFgColor);
                    askValueLabels[i].setBorder(isLPCode(text) ? askLpCodeBorder : emptyBorder);
                    // font = tempNumWordFont;
                    font = tempBrokerCodeFont;
                }
                askValueLabels[i].setBaseFont(font);
                askValueLabels[i].setText(text);

                /* bid/ask broker name or spread price */
                temp = i + rows;
                j++;
                text = bidQueueArray[j];
                // if (text.startsWith("-"))
                if (bidQueueArray[j - 1].startsWith("-")) {
                    bidValueLabels[temp].setForeground(spreadFgColor);
                    font = tempNumWordFont;
                } else {
                    bidValueLabels[temp].setForeground(bidFgColor);
                    font = tempWordFont;
                }
                bidValueLabels[temp].setBaseFont(font);
                bidValueLabels[temp].setText(text);

                text = askQueueArray[j];
                // if (text.startsWith("+"))
                if (askQueueArray[j - 1].startsWith("+")) {
                    askValueLabels[temp].setForeground(spreadFgColor);
                    font = tempNumWordFont;
                } else {
                    askValueLabels[temp].setForeground(askFgColor);
                    font = tempWordFont;
                }
                askValueLabels[temp].setBaseFont(font);
                askValueLabels[temp].setText(text);
                j++;
            }
        } else {
            font = tempNumWordFont;
            for (int i = 0; i < items; i++) {
                text = bidQueueArray[i];
                if (text.startsWith("-")) {
                    bidValueLabels[i].setForeground(spreadFgColor);
                    bidValueLabels[i].setBorder(emptyBorder);
                    font = tempNumWordFont;
                } else {
                    bidValueLabels[i].setForeground(bidFgColor);
                    bidValueLabels[i].setBorder(isLPCode(text) ? bidLpCodeBorder : emptyBorder);
                    font = tempBrokerCodeFont;
                }
                bidValueLabels[i].setBaseFont(font);
                bidValueLabels[i].setText(text);

                text = askQueueArray[i];
                if (text.startsWith("+")) {
                    askValueLabels[i].setForeground(spreadFgColor);
                    askValueLabels[i].setBorder(emptyBorder);
                    font = tempNumWordFont;
                } else {
                    askValueLabels[i].setForeground(askFgColor);
                    askValueLabels[i].setBorder(isLPCode(text) ? askLpCodeBorder : emptyBorder);
                    font = tempBrokerCodeFont;
                }
                askValueLabels[i].setBaseFont(font);
                askValueLabels[i].setText(text);
            }
        }
        // bidValueLabels.notifyAll();
        // }

    }

    private boolean isLPCode(String brokerCode) {
        if ((brokerCode != null) && (lpCode != null) && (brokerCode.equals(lpCode))) {
            return true;
        } else {
            return false;
        }
    }

    // private void refreshQueue()
    // {
    // String text = "";
    // int temp = 0;
    // if (displayStyle == BROKER_NAME)
    // {
    // for (int i = 0, j = 0; i < rows; i++)
    // {
    // /* bid/ask broker code or spread no */
    // text = bidQueueArray[j];
    // if (text.startsWith("-"))
    // {
    // bidValueLabels[i].setForeground(spreadFgColor);
    // }
    // else
    // {
    // bidValueLabels[i].setForeground(bidFgColor);
    // }
    // bidValueLabels[i].setText(text);
    //
    // text = askQueueArray[j];
    // if (text.startsWith("+"))
    // {
    // askValueLabels[i].setForeground(spreadFgColor);
    // }
    // else
    // {
    // askValueLabels[i].setForeground(askFgColor);
    // }
    // askValueLabels[i].setText(text);
    //
    // /* bid/ask broker name or spread price */
    // temp = i + rows;
    // j++;
    // text = bidQueueArray[j];
    // // if (text.startsWith("-"))
    // if (bidQueueArray[j - 1].startsWith("-"))
    // {
    // bidValueLabels[temp].setForeground(spreadFgColor);
    // }
    // else
    // {
    // bidValueLabels[temp].setForeground(bidFgColor);
    // // bidValueLabels[temp].setForeground(Color.GREEN);
    // }
    // bidValueLabels[temp].setText(text);
    //
    // text = askQueueArray[j];
    // // if (text.startsWith("+"))
    // if (askQueueArray[j - 1].startsWith("+"))
    // {
    // askValueLabels[temp].setForeground(spreadFgColor);
    // }
    // else
    // {
    // askValueLabels[temp].setForeground(askFgColor);
    // }
    // askValueLabels[temp].setText(text);
    // j++;
    // }
    // }
    // else
    // {
    // for (int i = 0; i < items; i++)
    // {
    // text = bidQueueArray[i];
    // if (text.startsWith("-"))
    // {
    // bidValueLabels[i].setForeground(spreadFgColor);
    // }
    // else
    // {
    // bidValueLabels[i].setForeground(bidFgColor);
    // }
    // bidValueLabels[i].setText(text);
    //
    // text = askQueueArray[i];
    // if (text.startsWith("+"))
    // {
    // askValueLabels[i].setForeground(spreadFgColor);
    // }
    // else
    // {
    // askValueLabels[i].setForeground(askFgColor);
    // }
    // askValueLabels[i].setText(text);
    // }
    // }
    // }

    private void fillBidAskArray(int bidAskFlag) {
        String[] textArray = null;
        Map<Integer, String[]> queueMap = null;
        String spreadSign = null;
        int maxSpreadNo = 0;

        if (bidAskFlag == IQBrokerQueue.BID) {
            textArray = this.bidQueueArray;
            queueMap = this.bidQueueMap;
            spreadSign = "-";
            maxSpreadNo = this.bidMaxSpreadNo;
        } else if (bidAskFlag == IQBrokerQueue.ASK) {
            textArray = this.askQueueArray;
            queueMap = this.askQueueMap;
            spreadSign = "+";
            maxSpreadNo = this.askMaxSpreadNo;
        }

        /* clear data */
        for (int i = 0; i < items; i++) {
            textArray[i] = "";
        }

        String[] brokerCodes = null;
        int count = 0;
        int temp = -1;
        for (Integer currentSpread : queueMap.keySet()) {
            if (currentSpread.intValue() > temp)
                temp = currentSpread.intValue();
        }

        temp = maxSpreadNo;

        for (int i = 0; (count < items) && (i <= temp); i++) {
            if (i != 0) {
                textArray[count] = spreadSign + i + "s";
                count++;
                if ((displayStyle == BROKER_NAME) && (count < items)) {
                    // textArray[count] = "888";
                    textArray[count] = this.getSpreadPrice(i, bidAskFlag);
                    count++;
                }
            }

            brokerCodes = queueMap.get(Integer.valueOf(i));
            if (brokerCodes == null) {
                if (count < items) {
                    textArray[count] = "";
                    count++;
                }

                if ((displayStyle == BROKER_NAME) && (count < items)) {
                    textArray[count] = "";
                    count++;
                }
                continue;
            }
            for (int j = 0; (count < items) && (j < brokerCodes.length); j++) {
                textArray[count] = com.etnet.ui.util.Formatter.getFixedLenStr(brokerCodes[j], "0", 4);
                count++;
                if ((displayStyle == BROKER_NAME) && (count < items)) {
                    // textArray[count] = "中银国际证券";
                    textArray[count] = Util.getUngroupBrokerName(textArray[count - 1]);
                    count++;
                }
            }
        }

        /* fill up the array */
        // int currSpreadNO = 0;
        // if (queueMap != null)
        // {
        // currSpreadNO = queueMap.size();
        // }
        // while (count < items)
        // {
        // if (displayStyle == BROKER_NAME)
        // {
        // textArray[count] = spreadSign + currSpreadNO + "s";
        // count++;
        // if (count < items)
        // {
        // // textArray[count] = "888"; // "xxxx";
        // textArray[count] = this.getSpreadPrice(currSpreadNO, bidAskFlag);
        // count++;
        // }
        // if (count < items)
        // {
        // textArray[count] = "";
        // count++;
        // }
        // if (count < items)
        // {
        // textArray[count] = "";
        // count++;
        // }
        // }
        // else if ((displayStyle == BROKER_CODE))
        // {
        // textArray[count] = spreadSign + currSpreadNO + "s";
        // count++;
        // if (count < items)
        // {
        // textArray[count] = "";
        // count++;
        // }
        // }
        //
        // currSpreadNO++;
        // }
    }

    public void clearData() {
        bidPrice = null;
        askPrice = null;
        lpCode = null;
        bidQueueMap.clear();
        askQueueMap.clear();
        bidMaxSpreadNo = -1;
        askMaxSpreadNo = -1;
        for (int i = 0; i < items; i++) {
            bidValueLabels[i].setText(" ");
            askValueLabels[i].setText(" ");
            bidValueLabels[i].setBackground(bidBgColor);
            askValueLabels[i].setBackground(askBgColor);
            bidValueLabels[i].setBorder(emptyBorder);
            askValueLabels[i].setBorder(emptyBorder);
            bidQueueArray[i] = " ";
            askQueueArray[i] = " ";
        }

        if (bidJsp != null) {
            bidJsp.getVerticalScrollBar().setValue(0);
        }
        if (askJsp != null) {
            askJsp.getVerticalScrollBar().setValue(0);
        }
    }

    /**
     * check a string whether is a number
     * 
     * @param str
     *            the string will be check
     * @return return true if the string is a number,otherwize return false
     */
    public boolean isNumeric(String str) {
        Pattern pattern = Pattern.compile("([0-9]|,)*[.]?[0-9]*");
        Matcher isNum = pattern.matcher(str);
        if (isNum.matches()) {
            return true;
        }
        return false;
    }

    public void setColors(Color bidBgColor, Color askBgColor, Color bidFgColor, Color askFgColor,
            Color lpCodeBidBgColor, Color lpCodeAskBgColor, Color spreadFgColor) {
        this.bidBgColor = bidBgColor;
        this.askBgColor = askBgColor;
        this.bidFgColor = bidFgColor;
        this.askFgColor = askFgColor;
        this.spreadFgColor = spreadFgColor;

        bidPanel.setBackground(bidBgColor);
        askPanel.setBackground(askBgColor);

        lpBidBorderColor = bidFgColor;
        lpAskBorderColor = askFgColor;
        // bidLpCodeBorder = BorderFactory.createLineBorder(lpBidBorderColor);
        bidLpCodeBorder = BorderFactory.createCompoundBorder(outterBidLpCodeBorder, innerBidLpCodeBorder);
        // askLpCodeBorder = BorderFactory.createLineBorder(lpAskBorderColor);
        askLpCodeBorder = BorderFactory.createCompoundBorder(outterAskLpCodeBorder, innerAskLpCodeBorder);

        popupBox.setBackground(Color.WHITE);
        popupBox.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));

        for (int i = 0; i < items; i++) {
            bidValueLabels[i].setBackground(bidBgColor);
            askValueLabels[i].setBackground(askBgColor);
        }
    }

    public void setFont() {
        baseWordFont = ResManager.getFont("BrokerQueueWordFont");
        baseNumFont = ResManager.getFont("BrokerQueueNumFont");
        popupLabel.setBaseFont(baseWordFont);
        baseBrokerCodeFont = baseNumFont;
        refreshQueue();
    }

    public void setFont(Font brokerCodeFont, Font brokerNameFont, Font spreadPriceFont) {
        this.baseBrokerCodeFont = brokerCodeFont;
        this.baseWordFont = brokerNameFont;
        this.baseNumFont = spreadPriceFont;
        popupLabel.setBaseFont(baseWordFont);
    }

    private String getSpreadPrice(int spreadNo, int bidAskFlag) {
        Double price = null;
        switch (bidAskFlag) {
        case IQBrokerQueue.BID: {
            spreadNo = spreadNo * (-1);
            price = this.bidPrice;
            break;
        }
        case IQBrokerQueue.ASK: {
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

    public String getLpCode() {
        return lpCode;
    }

    public void setLpCode(String lpCode) {
        this.lpCode = lpCode;
    }

    private class MouseMonitor extends MouseAdapter {
        boolean isCodeStyle = false;

        public MouseMonitor(boolean isCodeStyle) {
            this.isCodeStyle = isCodeStyle;
        }

        @Override
        public void mouseClicked(MouseEvent e) {
            if (!screen.isBelongToFIQ()) {
                return;
            }
            if (e.getClickCount() >= 2) {
                IQLabel lb = (IQLabel) (e.getSource());
                String text = lb.getText();
                if (Util.validateCode(text)) {
                    if ((text != null) && (Util.validateCode(text))) {
                        Map map = IQController.getInstance().getParamMap(IQClient.BROKER_MONITORING_ID);
                        map.put(StaticConst.SCREENPARAM_BROKERCODE, text);
                        IQController.getInstance().userPressedMenuitem(IQClient.BROKER_MONITORING_ID, map);
                    }
                } else if (!isCodeStyle) {
                    String brokerCode = searchBrokerCode(lb);
                    if ((brokerCode != null) && (!brokerCode.trim().equals(""))) {
                        Map map = IQController.getInstance().getParamMap(IQClient.BROKER_MONITORING_ID);
                        map.put(StaticConst.SCREENPARAM_BROKERCODE, brokerCode);
                        IQController.getInstance().userPressedMenuitem(IQClient.BROKER_MONITORING_ID, map);
                    }
                }
            }
        }

        @Override
        public void mousePressed(MouseEvent e) {
            IQLabel lb = (IQLabel) (e.getSource());
            String text = lb.getText();

            if (isCodeStyle) {
                if ((text != null) && (!text.trim().equals(""))) {
                    int flag = IQBrokerQueue.BID;
                    if ((text.startsWith("+")) || (text.startsWith("-"))) {
                        if (text.startsWith("+")) {
                            flag = IQBrokerQueue.ASK;
                        } else if (text.startsWith("-")) {
                            flag = IQBrokerQueue.BID;
                        }

                        try {
                            text = getSpreadPrice(Integer.parseInt(text.substring(1, text.indexOf('s'))), flag);
                        } catch (NumberFormatException e1) {
                            text = "       ";
                        }
                    } else {
                        text = Util.getUngroupBrokerName(text);
                    }

                    if ((text == null) || (text.trim().equals(""))) {
                        text = "       ";
                    }

                    // popupLabel.setText(text);
                    // popupBox.show(lb, 0, -lb.getHeight());

                    // popupLabel.setText(text);
                    // popupLabel.setFont(lb.getFont());
                    // popupBox.show(lb, 0, -lb.getHeight());

                    popupLabel.setText(text);
                    popupBox.doLayout();
                    popupBox.show(lb, 0, -lb.getHeight());

                    // popupLabel.setText(text);
                    // popupBox.show(lb, 0, -lb.getHeight());
                    // popupBox.setVisible(false);
                    // popupBox.show(lb, 0, -lb.getHeight());
                }
            } else {
                String brokerCode = searchBrokerCode(lb);
                if ((brokerCode != null) && (!brokerCode.trim().equals(""))) {
                    String brokerName = Util.getUngroupBrokerName(brokerCode);
                    if ((brokerName == null) || (brokerName.trim().equals(""))) {
                        brokerName = "       ";
                    }

                    // popupLabel.setText(brokerName);
                    // popupBox.show(lb, 0, -lb.getHeight());

                    popupLabel.setText(brokerName);
                    popupLabel.setFont(lb.getFont());
                    popupBox.show(lb, 0, -lb.getHeight());
                }
            }
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            IQLabel lb = (IQLabel) (e.getSource());
            // lb.setBorder(emptyBorder);
            popupBox.setVisible(false);
        }
    }

    private String searchBrokerCode(IQLabel lb) {
        if (lb == null) {
            return null;
        }
        String text = lb.getText();
        if ((text == null) || (lb.getText().trim().equals("")) || (isNumeric(text))) {
            return null;
        }

        for (int i = 0; i < items; i++) {
            if (bidValueLabels[i] == lb) {
                return ((i - rows) >= 0) ? (bidValueLabels[i - rows].getText()) : null;
            } else if (askValueLabels[i] == lb) {
                return ((i - rows) >= 0) ? (askValueLabels[i - rows].getText()) : null;
            }
        }
        return null;
    }
}
