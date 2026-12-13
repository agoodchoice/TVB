package com.etnet.ui.componets;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.fieldstruct.TransQueueStruct;
import com.etnet.storage.struct.fieldstruct.TransStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.miq.ScreenViewType;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.Formatter;

public class IQTranQueue extends JPanel implements Refreshable {
    private List<TransStruct> tranList;

    private Color bidColor = new Color(204, 0, 51);
    private Color askColor = new Color(51, 102, 102);
    private Color unknowColor = Color.BLACK;
    private Color blockTradeFgColor = Color.BLUE;
    private Color highlightFgColor = new Color(128, 0, 0);
    private String blockTradeSign = "";

    private IQLabel[] blockTradeMark;
    private IQLabel[] times;
    private IQLabel[] types;
    private IQLabel[] volumes;
    private IQLabel[] prices;
    private IQLabel controlButton;

    private double[] aShareColLayoutSize;
    private double[] hShareColLayoutSize;
    private double[] moreRowLayoutSize;
    private double[] lessRowLayoutSize;

    private int minRows = 6;
    private int maxRows = 20;
    private int dataRowCnt = 20;
    private int dataRowFromIndex = 0; // which data row is the first row to display. dataRowFromIndex + maxRows <=
    // dataRowCnt
    private boolean isExtendQueuePanel = false;

    // private boolean isAShare = false;
    private boolean isExpand = true;
    private int currentRows = minRows;
    private boolean ahPanelFlag = false;
    private String stockCode = null;

    public void setAhPanelFlag(boolean ahPanelFlag, String stockCode) {
    	 this.stockCode = stockCode;
         this.ahPanelFlag = ahPanelFlag;
         this.changeRows(false);
    }

    
    public int getCurrentRows() {
        return this.currentRows;
    }

    private Screen screen;

    public IQTranQueue(ScreenViewType type, int minRows, int maxRows, Screen screen, List<TransStruct> tranList) {
        this(type, minRows, maxRows, screen);
        this.tranList = tranList;
        this.isExtendQueuePanel = true;// because tranList is passed by outside
    }

    public List<TransStruct> getTranList() {
        return this.tranList;
    }

    public void setDataRowFromIndex(int dataRowFromIndex) {
        this.dataRowFromIndex = dataRowFromIndex;
        this.refreshTransQueue();
    }

    public IQTranQueue(ScreenViewType type, int minRows, int maxRows, Screen screen) {
        this(type, minRows, maxRows, screen, false);
    }



    public IQTranQueue(ScreenViewType type, int minRows, int maxRows, Screen screen, boolean ahPanelFlag) {
        this.minRows = minRows;
        this.maxRows = maxRows;
        this.screen = screen;
        this.ahPanelFlag = ahPanelFlag;
        // this.isAShare = this.ahPanelFlag;

        if (dataRowCnt < maxRows + dataRowFromIndex) {
            dataRowCnt = maxRows + dataRowFromIndex;
        }

        this.setOpaque(false);
        tranList = new ArrayList<TransStruct>(dataRowCnt);
        blockTradeMark = new IQLabel[dataRowCnt];
        times = new IQLabel[dataRowCnt];
        types = new IQLabel[dataRowCnt];
        volumes = new IQLabel[dataRowCnt];
        prices = new IQLabel[dataRowCnt];

        for (int i = 0; i < dataRowCnt; i++) {
            blockTradeMark[i] = new IQLabel();
            times[i] = new IQLabel("15:59");
            types[i] = new IQLabel("B");
            volumes[i] = new IQLabel("999K");
            prices[i] = new IQLabel("999.99" + i);

            blockTradeMark[i].setHorizontalAlignment(SwingConstants.RIGHT);
            times[i].setHorizontalAlignment(SwingConstants.LEFT);
            types[i].setHorizontalAlignment(SwingConstants.CENTER);
            volumes[i].setHorizontalAlignment(SwingConstants.RIGHT);
            prices[i].setHorizontalAlignment(SwingConstants.RIGHT);
        }

        lessRowLayoutSize = new double[minRows];
        for (int i = 0; i < lessRowLayoutSize.length; i++) {
            lessRowLayoutSize[i] = TableLayoutConstants.FILL;
        }

        moreRowLayoutSize = new double[maxRows];
        for (int i = 0; i < moreRowLayoutSize.length; i++) {
            moreRowLayoutSize[i] = TableLayoutConstants.FILL;
        }

        double hShareTotal = 12.0D;
        if (type == ScreenViewType.FIQ) {
            hShareColLayoutSize = new double[] { 2, 0.5 / hShareTotal, 4.4 / hShareTotal, 0.7 / hShareTotal,
                    2.8 / hShareTotal, TableLayoutConstants.FILL };
            aShareColLayoutSize = new double[] { 5, 0.28, 0.32, TableLayoutConstants.FILL, 5 };
        } else {
            hShareColLayoutSize = new double[] { 2, 0.5 / hShareTotal, 4.4 / hShareTotal, 0.9 / hShareTotal,
                    2.5 / hShareTotal, TableLayoutConstants.FILL };
            aShareColLayoutSize = new double[] { 5, 0.28, 0.32, TableLayoutConstants.FILL, 5 };
        }
        if (type == ScreenViewType.MIQ || type == ScreenViewType.MIQ_MQ || type == ScreenViewType.MIQ_DQ) {
            hShareColLayoutSize = new double[] { 0, 0, 4.7 / hShareTotal, 0.7 / hShareTotal, 2.8 / hShareTotal,
                    TableLayoutConstants.FILL };
            aShareColLayoutSize = new double[] { 5, 0.28, 0.32, TableLayoutConstants.FILL, 5 };
        }

        changeRows(false);
    }

    public void changeRows(boolean isExpand) {
        //if (this.isExpand != isExpand) 
        {
            this.isExpand = isExpand;
            if (isExpand && (controlButton != null)) {
                controlButton.setVisible(true);
            }

            double[] rowSize = null;
            if (isExpand) {
                currentRows = maxRows;
                rowSize = moreRowLayoutSize;
            } else {
                currentRows = minRows;
                rowSize = lessRowLayoutSize;
            }

            double[] colSize = null;
            if (ahPanelFlag) {
                colSize = aShareColLayoutSize; // look into it
            } else {
                colSize = hShareColLayoutSize;
            }

            double[][] size = { colSize, rowSize };
            TableLayout tableLayout = new TableLayout(size);
            this.setLayout(tableLayout);

            this.removeAll();
            if (ahPanelFlag) {
                for (int i = 0; i < currentRows; i++) {
                    this.add(times[i], "1, " + (i));
                    this.add(volumes[i], "2, " + (i));
                    this.add(prices[i], "3, " + (i));
                }
            } else {
                for (int i = 0; i < currentRows; i++) {
                    this.add(blockTradeMark[i], "1, " + (i));
                    this.add(times[i], "2, " + (i));
                    this.add(types[i], "3, " + (i));
                    this.add(volumes[i], "4, " + (i));
                    this.add(prices[i], "5, " + (i));
                }
            }

            refreshTransQueue();
            this.revalidate();
            this.repaint();
        }
    }

    // parameter this.screen is added to fix ZenTao bug#13325
    public IQTranQueue(ScreenViewType type, int rowsNum, Screen screen) {
        this.screen = screen;
        if (dataRowCnt < rowsNum) {
            dataRowCnt = rowsNum;
        }

        this.setOpaque(false);
        tranList = new ArrayList<TransStruct>(dataRowCnt);
        blockTradeMark = new IQLabel[dataRowCnt];
        times = new IQLabel[dataRowCnt];
        types = new IQLabel[dataRowCnt];
        volumes = new IQLabel[dataRowCnt];
        prices = new IQLabel[dataRowCnt];

        for (int i = 0; i < dataRowCnt; i++) {
            blockTradeMark[i] = new IQLabel();
            times[i] = new IQLabel("15:59");
            types[i] = new IQLabel("B");
            volumes[i] = new IQLabel("999K");
            prices[i] = new IQLabel("999.99" + i);

            blockTradeMark[i].setHorizontalAlignment(SwingConstants.RIGHT);
            times[i].setHorizontalAlignment(SwingConstants.LEFT);
            types[i].setHorizontalAlignment(SwingConstants.CENTER);
            volumes[i].setHorizontalAlignment(SwingConstants.RIGHT);
            prices[i].setHorizontalAlignment(SwingConstants.RIGHT);
        }

        double[] rowSize = new double[rowsNum];
        for (int i = 0; i < rowSize.length; i++) {
            rowSize[i] = 1.0 / (rowSize.length);
        }

        double transTotalWidth = 12.0D;
        double[] colSize = new double[] { 2, 0.5 / transTotalWidth, 4.5 / transTotalWidth, 0.7 / transTotalWidth,
                2.6 / transTotalWidth, TableLayoutConstants.FILL };
        if (type == ScreenViewType.MIQ || type == ScreenViewType.MIQ_MQ || type == ScreenViewType.MIQ_DQ) {
            hShareColLayoutSize = new double[] { 5, 0, 3.5 / transTotalWidth, 1 / transTotalWidth, 3 / transTotalWidth,
                    TableLayoutConstants.FILL };
        }

        double[][] size = { colSize, rowSize };
        TableLayout tableLayout = new TableLayout(size);
        this.setLayout(tableLayout);

        this.removeAll();
        for (int i = 0; i < currentRows; i++) {
            this.add(blockTradeMark[i], "1, " + (i));
            this.add(times[i], "2, " + (i));
            this.add(types[i], "3, " + (i));
            this.add(volumes[i], "4, " + (i));
            this.add(prices[i], "5, " + (i));
        }

        refreshTransQueue();
        this.revalidate();
        this.repaint();
    }

    public void refresh(String fieldID, Object value, boolean isSnapshot) {
        // if the data is Snapshot, then data module should be set to zero.
        if (isSnapshot) {
            tranList.clear();
        }

        refresh(fieldID, value);
    }

    public void refresh(String fieldID, Object value) {
        Vector<TransStruct> queueVector = ((TransQueueStruct) value).getTransQueueStruct();
        TransStruct struct = null;

        if (!isExtendQueuePanel) {
            for (int i = 0; i < (queueVector.size()); i++) {
                struct = queueVector.get(i);
                if (tranList.size() > dataRowCnt) {
                    tranList.remove(tranList.size() - 1);
                }
                tranList.add(0, struct);
            }
        }

        refreshTransQueue();
    }

    public int getItemsCount() {
        return tranList.size();
    }

    public synchronized void refreshTransQueue() {
        Color bidColor = this.bidColor;
        Color askColor = this.askColor;
        Color unknowColor = this.unknowColor;

        // clear data
        for (int i = 0; i < maxRows; i++) {
            blockTradeMark[i].setText("");
            times[i].setText("");
            types[i].setText("");
            volumes[i].setText("");
            prices[i].setText("");
        }

        // fresh data
        TransStruct struct = null;
        String bidAskFlag = null;
        Color fgColor = null;

        for (int i = 0; (i < currentRows) && (i + this.dataRowFromIndex < tranList.size()); i++) {
            struct = tranList.get(i + this.dataRowFromIndex);
            if (struct != null) {
                bidAskFlag = struct.getBidAskFlag();
                if (bidAskFlag.equalsIgnoreCase("B")) {
                    fgColor = bidColor;
                } else if (bidAskFlag.equalsIgnoreCase("A")) {
                    fgColor = askColor;
                } else {
                    fgColor = unknowColor;
                }

                if (screen != null) { // This condition is added by Rocky to fix ZenTao bug#13325
                    if (ahPanelFlag) {
                        blockTradeMark[i].setText("");
                    } else {
                        String code = screen.getCode();
                        // if provide code, then we use this code, otherwise, we use screen code.
                        if(this.stockCode != null) {   
                        	code = this.stockCode;
                        }
                        
                        boolean isDisableBlockTrade = false;
                        if (code != null && !code.equals("")) {
                            if (StaticDataController.isSZShareCode(code) || code.startsWith("A.")) {
                                isDisableBlockTrade = true;
                            }
                        }
                        
                        if (isDisableBlockTrade) {
                            blockTradeMark[i].setText("");
                        } else {
                            if (isBlockTrade(struct.getPrice(), struct.getVolume())) {
                                blockTradeMark[i].setForeground(blockTradeFgColor);
                                blockTradeMark[i].setText(blockTradeSign);
                            } else {
                                blockTradeMark[i].setText("");
                            }

                        }
                        
                        
                    }
                }

                times[i].setForeground(fgColor);
                types[i].setForeground(fgColor);
                volumes[i].setForeground(fgColor);

                if (i == 0 && this.dataRowFromIndex == 0) {
                    prices[i].setForeground(highlightFgColor);
                } else {
                    prices[i].setForeground(fgColor);
                }

                times[i].setText(struct.getTime() + " " + struct.getTransType());
                if (bidAskFlag == null) {
                    types[i].setText(" ");
                } else {
                    types[i].setText(bidAskFlag);
                }
                volumes[i].setText(Formatter.formatLongWithBMK(struct.getVolume()));
                prices[i].setText(Formatter.formatDecimal(struct.getPrice(), 3));
            }
        }
    }

    public boolean isBlockTrade(Double price, Long volume) {
    	
        if ((price != null) && (volume != null)) {
            if (price * volume >= Util.BLOCKTRADENUM_EX) {
                return true;
            }
        }
        return false;
    }

    public IQLabel getControlButton() {
        return controlButton;
    }

    public void setControlButton(IQLabel controlButton) {
        this.controlButton = controlButton;
    }

    private void resetTranList() {
        tranList.clear();
    }

    public void clearData() {
        for (int i = 0; i < maxRows; i++) {
            blockTradeMark[i].setText("");
            times[i].setText("");
            types[i].setText("");
            volumes[i].setText("");
            prices[i].setText("");
        }
        this.resetTranList();

        if (controlButton != null) {
            controlButton.setVisible(isExpand);
        }
    }

    public void setColors(Color bidFgColor, Color askFgColor, Color unknowColor, Color blockTradeFgColor,
            Color highlightFgColor) {
        this.bidColor = bidFgColor;
        this.askColor = askFgColor;
        this.unknowColor = unknowColor;
        this.blockTradeFgColor = blockTradeFgColor;
        this.highlightFgColor = highlightFgColor;
    }

    public void setFonts(Font tranQueueFont, Font blockTradeSignFont) {
        for (int i = 0; i < maxRows; i++) {
            blockTradeMark[i].setBaseFont(blockTradeSignFont);
            times[i].setBaseFont(tranQueueFont);
            types[i].setBaseFont(tranQueueFont);
            volumes[i].setBaseFont(tranQueueFont);
            prices[i].setBaseFont(tranQueueFont);
        }
    }

    public void setText() {
        blockTradeSign = ResManager.getText("SingleQuoteScreen.BlockTradeSign");
    }
}
