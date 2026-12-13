package com.etnet.ui.translog;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.text.DecimalFormat;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.BevelBorder;
import javax.swing.border.Border;

import com.etnet.client.StaticConst;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.BuySellBarStruct;
import com.etnet.storage.struct.fieldstruct.transstruct.TransFilter;
import com.etnet.storage.struct.fieldstruct.transstruct.TransQueue;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.translog.screen.ShHkTranslogScreen;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQRadioButton;
import com.etnet.ui.componets.IQTextField;

/**
 * the interface of filter input
 * 
 * @author Administrator
 */
public class TransFilterPanel extends JPanel {
    TransFilter transFilter = new TransFilter();

    Screen screen;

    // JPanel matchFilterPanelContainer = new JPanel();
    JPanel matchTypePanel = new JPanel();
    JPanel jp1 = new JPanel();
    JPanel jp2 = new JPanel();

    IQComboBox timecb1 = new IQComboBox();
    IQComboBox timecb2 = new IQComboBox();

    JPanel matchFilterPanel = new JPanel();
    JPanel contentPanel = new JPanel();
    JPanel rowPanel1 = new JPanel();
    JPanel rowPanel2 = new JPanel();
    JPanel rowPanel3 = new JPanel();
    JPanel rowPanel4 = new JPanel();

    IQRadioButton alldayRadio = new IQRadioButton();
    IQRadioButton morningRadio = new IQRadioButton();
    IQRadioButton afternoonRadio = new IQRadioButton();
    IQRadioButton timeRadioBtn = new IQRadioButton();

    ButtonGroup group1 = new ButtonGroup();

    IQLabel dpLab = new IQLabel();
    IQRadioButton sellBuyRadio = new IQRadioButton();
    IQRadioButton buyRadio = new IQRadioButton();
    IQRadioButton sellRadio = new IQRadioButton();
    ButtonGroup group2 = new ButtonGroup();

    IQLabel autoMatchTextLabel = new IQLabel();
    IQRadioButton allMatchRadioButton = new IQRadioButton();
    IQRadioButton autoMatchRadioButton = new IQRadioButton();
    IQRadioButton manualMatchRadioButton = new IQRadioButton();
    ButtonGroup group3 = new ButtonGroup();

    IQLabel row1jl1 = new IQLabel();
    IQLabel row2jl1 = new IQLabel();
    IQLabel row2jl2 = new IQLabel();
    IQLabel row3jl1 = new IQLabel();
    IQLabel row3jl2 = new IQLabel();
    IQLabel row4jl1 = new IQLabel();
    IQLabel row4jl2 = new IQLabel();
    IQTextField volumeTextField = new IQTextField();
    IQTextField turnoverTextField = new IQTextField();

    IQButton filterButton = new IQButton();
    IQButton removeButton = new IQButton();

    IQLabel vwapLab = new IQLabel();
    IQLabel sellBuyRatioLab = new IQLabel();
    IQLabel vwapNum = new IQLabel();
    TransPercentageBar sellBuyRatio = new TransPercentageBar();

    private Border bevelBorderRaise = BorderFactory.createRaisedBevelBorder();// new

    // add to allow only number and add thousand "," for Vol and Turnover value
    final DecimalFormat intFormat = new DecimalFormat("###,###,###,###,###");

    public TransFilterPanel(Screen screen) {
        super();
        this.screen = screen;
        this.createGUI();
    }

    /**
     * init panel
     */
    public void createGUI() {
        alldayRadio.setSelected(true);

        alldayRadio.setOpaque(false);
        morningRadio.setOpaque(false);
        afternoonRadio.setOpaque(false);
        timeRadioBtn.setOpaque(false);

        group1.add(alldayRadio);
        group1.add(morningRadio);
        group1.add(afternoonRadio);
        group1.add(timeRadioBtn);

        row1jl1.setHorizontalAlignment(SwingConstants.LEFT);
        sellBuyRadio.setSelected(true);
        dpLab.setHorizontalAlignment(SwingConstants.RIGHT);
        sellBuyRadio.setHorizontalAlignment(SwingConstants.LEFT);
        buyRadio.setHorizontalAlignment(SwingConstants.LEFT);
        sellRadio.setHorizontalAlignment(SwingConstants.LEFT);

        group2.add(sellBuyRadio);
        group2.add(buyRadio);
        group2.add(sellRadio);

        sellBuyRadio.setOpaque(false);
        buyRadio.setOpaque(false);
        sellRadio.setOpaque(false);

        double[][] size1 = { { TableLayout.FILL }, { 0.04, 0.22, 0.01, 0.22, 0.04, 0.20, 0.03, 0.20, 0.04 } };
        jp1.setLayout(new TableLayout(size1));
        jp1.setOpaque(true);

        double[][] rowsize1 = { { TableLayout.FILL, 28 / 100d, 25 / 100d, 25 / 100d }, { TableLayout.FILL } };
        double[][] rowsize2 = { { TableLayout.FILL, 78 / 100d }, { TableLayout.FILL } };
        double[][] rowsize3 = { { 0.35, 0.56, 0.09 }, { TableLayout.FILL } };
        double[][] rowsize4 = { { 0.35, 0.56, 0.09 }, { TableLayout.FILL } };
        rowPanel1.setLayout(new TableLayout(rowsize1));
        rowPanel2.setLayout(new TableLayout(rowsize2));
        rowPanel3.setLayout(new TableLayout(rowsize3));
        rowPanel4.setLayout(new TableLayout(rowsize4));

        rowPanel1.add(row2jl1, "0,0");
        rowPanel1.add(alldayRadio, "1,0");
        rowPanel1.add(morningRadio, "2,0");
        rowPanel1.add(afternoonRadio, "3,0");

        String[] times = { "09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00" };
        if (screen instanceof ShHkTranslogScreen) {
            times = new String[] { "09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00" };
        }
        timecb1.setModel(new DefaultComboBoxModel(times));
        timecb2.setModel(new DefaultComboBoxModel(times));
        timecb1.setEditable(true);
        timecb2.setEditable(true);
        timecb1.setSelectedIndex(0);
        timecb2.setSelectedIndex(times.length - 1);

        row2jl2.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel timePanel = new JPanel(new TableLayout(new double[][] {
                { TableLayout.FILL, 52d / 155, 25d / 155, 52d / 155 }, { TableLayout.FILL } }));
        timePanel.setOpaque(false);
        timePanel.add(timeRadioBtn, "0 ,0");
        timePanel.add(timecb1, "1 ,0");
        timePanel.add(row2jl2, "2 ,0");
        timePanel.add(timecb2, "3 ,0");
        rowPanel2.add(timePanel, "1 ,0");

        row3jl2.setHorizontalAlignment(SwingConstants.CENTER);
        volumeTextField.setSize(new Dimension(60, 4));

        rowPanel3.add(row3jl1, "0,0");
        rowPanel3.add(volumeTextField, "1,0,f,f");
        rowPanel3.add(row3jl2, "2,0");

        row4jl2.setText("");
        row4jl2.setHorizontalAlignment(SwingConstants.CENTER);
        turnoverTextField.setSize(new Dimension(60, 12));

        rowPanel4.add(row4jl1, "0,0");
        rowPanel4.add(turnoverTextField, "1,0,f,f");
        rowPanel4.add(row4jl2, "2,0");

        // stephen: new feature add to allow only number and add thousand ","
        // final DecimalFormat intFormat = new DecimalFormat("###,###,###,###,###");

        volumeTextField.addKeyListener(new KeyAdapter() {
            String inputStr = null;
            String trimCommasStr = null;
            String formatCommasStr = null;

            public void keyReleased(KeyEvent e) {
                formatCommasStr = "";
                try {
                    inputStr = volumeTextField.getText().trim();

                    trimCommasStr = trimCommas(inputStr);
                    if (!"".equals(trimCommasStr))
                        formatCommasStr = intFormat.format(Integer.parseInt(trimCommasStr));
                } catch (java.lang.NumberFormatException ex) {

                    Util.showMessageDialog(volumeTextField, validateVolumeStr);
                    volumeTextField.setText("");
                    volumeTextField.requestFocusInWindow();
                }

                switch (e.getKeyCode()) {
                case KeyEvent.VK_1:
                case KeyEvent.VK_2:
                case KeyEvent.VK_3:
                case KeyEvent.VK_4:
                case KeyEvent.VK_5:
                case KeyEvent.VK_6:
                case KeyEvent.VK_7:
                case KeyEvent.VK_8:
                case KeyEvent.VK_9:
                case KeyEvent.VK_0:
                case KeyEvent.VK_NUMPAD0:
                case KeyEvent.VK_NUMPAD1:
                case KeyEvent.VK_NUMPAD2:
                case KeyEvent.VK_NUMPAD3:
                case KeyEvent.VK_NUMPAD4:
                case KeyEvent.VK_NUMPAD5:
                case KeyEvent.VK_NUMPAD6:
                case KeyEvent.VK_NUMPAD7:
                case KeyEvent.VK_NUMPAD8:
                case KeyEvent.VK_NUMPAD9:
                case KeyEvent.VK_ENTER:
                case KeyEvent.VK_DELETE:

                case KeyEvent.VK_BACK_SPACE:
                    volumeTextField.setText(formatCommasStr);
                    break;
                case KeyEvent.VK_COMMA:
                    Util.showMessageDialog(volumeTextField, validateVolumeStr);
                    volumeTextField.setText("");
                    volumeTextField.requestFocusInWindow();
                    break;
                default:
                    break;
                }
            }
        });

        turnoverTextField.addKeyListener(new KeyAdapter() {
            String inputStr = null;
            String trimCommasStr = null;
            String formatCommasStr = null;

            public void keyReleased(KeyEvent e) {
                formatCommasStr = "";
                try {
                    inputStr = turnoverTextField.getText().trim();
                    trimCommasStr = trimCommas(inputStr);
                    if (!"".equals(trimCommasStr))
                        formatCommasStr = intFormat.format(Long.parseLong(trimCommasStr));
                } catch (java.lang.NumberFormatException ex) {

                    Util.showMessageDialog(turnoverTextField, validateTurnoverStr);
                    turnoverTextField.setText("");
                    turnoverTextField.requestFocusInWindow();
                }

                switch (e.getKeyCode()) {
                case KeyEvent.VK_1:
                case KeyEvent.VK_2:
                case KeyEvent.VK_3:
                case KeyEvent.VK_4:
                case KeyEvent.VK_5:
                case KeyEvent.VK_6:
                case KeyEvent.VK_7:
                case KeyEvent.VK_8:
                case KeyEvent.VK_9:
                case KeyEvent.VK_0:
                case KeyEvent.VK_NUMPAD0:
                case KeyEvent.VK_NUMPAD1:
                case KeyEvent.VK_NUMPAD2:
                case KeyEvent.VK_NUMPAD3:
                case KeyEvent.VK_NUMPAD4:
                case KeyEvent.VK_NUMPAD5:
                case KeyEvent.VK_NUMPAD6:
                case KeyEvent.VK_NUMPAD7:
                case KeyEvent.VK_NUMPAD8:
                case KeyEvent.VK_NUMPAD9:
                case KeyEvent.VK_ENTER:
                case KeyEvent.VK_DELETE:
                case KeyEvent.VK_BACK_SPACE:
                    turnoverTextField.setText(formatCommasStr);
                    break;
                case KeyEvent.VK_COMMA:
                    Util.showMessageDialog(turnoverTextField, validateTurnoverStr);
                    turnoverTextField.setText("");
                    turnoverTextField.requestFocusInWindow();
                    break;
                default:
                    break;
                }
            }
        });
        // end of new feature add to allow only number and add thousand ","

        jp1.add(rowPanel1, "0,1");
        jp1.add(rowPanel2, "0,3");
        jp1.add(rowPanel3, "0,5");
        jp1.add(rowPanel4, "0,7");

        {
            double[][] size3 = { { 0.20, 0.20, 0.20, 0.40 }, { TableLayout.FILL } };
            matchFilterPanel.setOpaque(false);
            matchFilterPanel.setLayout(new TableLayout(size3));
            matchFilterPanel.add(dpLab, "0,0");
            matchFilterPanel.add(sellBuyRadio, "1,0");
            matchFilterPanel.add(buyRadio, "2,0");
            matchFilterPanel.add(sellRadio, "3,0");

            allMatchRadioButton.setSelected(true);
            autoMatchTextLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            allMatchRadioButton.setHorizontalAlignment(SwingConstants.LEFT);
            autoMatchRadioButton.setHorizontalAlignment(SwingConstants.LEFT);
            manualMatchRadioButton.setHorizontalAlignment(SwingConstants.LEFT);

            allMatchRadioButton.setOpaque(false);
            autoMatchRadioButton.setOpaque(false);
            manualMatchRadioButton.setOpaque(false);

            group3.add(allMatchRadioButton);
            group3.add(autoMatchRadioButton);
            group3.add(manualMatchRadioButton);

            matchTypePanel.setOpaque(false);
            matchTypePanel.setLayout(new TableLayout(size3));
            matchTypePanel.add(autoMatchTextLabel, "0,0");
            matchTypePanel.add(allMatchRadioButton, "1,0");
            matchTypePanel.add(autoMatchRadioButton, "2,0");
            matchTypePanel.add(manualMatchRadioButton, "3,0");
        }

        {
            double[][] size3 = { { 0.05, 0.35, TableLayout.FILL, 0.05 }, { 0.5, TableLayout.FILL } };
            contentPanel.setLayout(new TableLayout(size3));

            contentPanel.add(vwapLab, "1,0");
            contentPanel.add(sellBuyRatioLab, "1,1");
            contentPanel.add(vwapNum, "2,0");
            contentPanel.add(sellBuyRatio, "2,1");
        }

        filterButton.setBorder(bevelBorderRaise);
        removeButton.setBorder(bevelBorderRaise);
        filterButton.setOpaque(true);
        removeButton.setOpaque(true);

        filterButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                sendFilter();
            }
        });
        removeButton.setEnabled(false);
        removeButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                resetFilter();
            }
        });
        volumeTextField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                sendFilter();
            }
        });
        turnoverTextField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                sendFilter();
            }
        });

        double[][] size2 = { { 0.06, 0.24, 0.32, 0.08, 0.24, 0.06 },
                { 0.04, 0.22, 0.01, 0.22, 0.02, 0.22, 0.01, 0.22, 0.04 } };
        jp2.setLayout(new TableLayout(size2));
        jp2.setOpaque(true);
        if (screen instanceof TranslogScreen) {
            jp2.add(matchTypePanel, "0,1,5,1");
        } else {
            transFilter.setTradeType(TransFilter.MATCH_All_TYPE);
            jp2.add(matchFilterPanel, "0,1,5,1");
        }
        jp2.add(contentPanel, "1,3,4,5");
        jp2.add(filterButton, "1,7");
        jp2.add(removeButton, "4,7");

        double[][] size = { { 0.02, 0.43, 0.02, TableLayout.FILL }, { 0.7 / 5, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(row1jl1, "1, 0, 2, 0");
        this.add(jp1, "1,1");
        this.add(jp2, "3,1");

        if (screen instanceof TranslogScreen) {
            this.add(matchFilterPanel, "3, 0");
        }
        this.setBorder(BorderFactory.createBevelBorder(BevelBorder.RAISED));

    }

    String validateTimeStr;
    String validateVolumeStr;
    String validateTurnoverStr;

    public void resetFilter() {
        alldayRadio.setSelected(true);
        timecb1.setSelectedIndex(0);
        timecb2.setSelectedIndex(timecb2.getModel().getSize() - 1);
        volumeTextField.setText("");
        turnoverTextField.setText("");
        sellBuyRadio.setSelected(true);
        allMatchRadioButton.setSelected(true);
        sendFilter();
    }

    private void sendFilter() {
        transFilter = new TransFilter();
        int flag = checkInsert(transFilter);
        if (flag != 0) {
            if (flag == 1) {
                Util.showMessageDialog(this, validateTimeStr);
                timecb1.requestFocusInWindow();
                return;
            }
            if (flag == 2) {
                Util.showMessageDialog(this, validateTimeStr);
                timecb2.requestFocusInWindow();
                return;
            }
            if (flag == 3) {
                Util.showMessageDialog(this, validateVolumeStr);
                volumeTextField.requestFocusInWindow();
                return;
            }
            if (flag == 4) {
                Util.showMessageDialog(this, validateTurnoverStr);// Plesae input valid Turnover value.
                turnoverTextField.requestFocusInWindow();
                return;
            }
        } else {
            filterAltered();
            if (transFilter != null && transFilter.hasChanged()) {
                removeButton.setEnabled(true);
            } else {
                removeButton.setEnabled(false);
            }
        }
    }

    private void sendCommand(TransFilter transFilter) {
        screen.getCommandController().filterTrans(this.getTransFilter(), screen);
    }

    public void filterAltered() {
        this.getRadioButtonValue(transFilter);
        sendCommand(transFilter);
    }

    public void getRadioButtonValue(TransFilter transFilter) {
        if (transFilter == null)
            return;
        if (alldayRadio.isSelected())
            transFilter.setTradingPeriod(TransFilter.TRADINGPERIOD_WHOLEDAY);
        if (morningRadio.isSelected())
            transFilter.setTradingPeriod(TransFilter.TRADINGPERIOD_MORNING);
        if (afternoonRadio.isSelected())
            transFilter.setTradingPeriod(TransFilter.TRADINGPERIOD_AFTERNOON);

        if (sellBuyRadio.isSelected())
            transFilter.setBidAskFlag(TransFilter.BIDASK_ALLTYPE);
        if (buyRadio.isSelected())
            transFilter.setBidAskFlag(TransFilter.BIDASK_BIDTYPE);
        if (sellRadio.isSelected())
            transFilter.setBidAskFlag(TransFilter.BIDASK_ASKTYPE);

        if (allMatchRadioButton.isSelected()) {
            transFilter.setTradeType(TransFilter.MATCH_All_TYPE);
        } else if (autoMatchRadioButton.isSelected()) {
            transFilter.setTradeType(TransFilter.MATCH_AUTO_TYPE);
        } else if (manualMatchRadioButton.isSelected()) {
            transFilter.setTradeType(TransFilter.MATCH_MANUAL_TYPE);
        }
    }

    private int checkInsert(TransFilter transFilter) {
        String startTimeStr = timecb1.getSelectedItem().toString().trim();
        String endTimeStr = timecb2.getSelectedItem().toString();
        String volumeStr = volumeTextField.getText();
        volumeStr = trimCommas(volumeStr); // add for remove thousand common
        String turnoverStr = turnoverTextField.getText();
        turnoverStr = trimCommas(turnoverStr); // add for remove thousand common

        if (!volumeStr.matches("\\d*")) {
            volumeTextField.setText("");
            return 3;
        }
        if (!turnoverStr.matches("\\d*")) {
            turnoverTextField.setText("");
            return 4;
        }

        if (timeRadioBtn.isSelected()) {
            if (!startTimeStr.matches("|((([0-1]?\\d)|(2[0-3])):([0-5]\\d))")) {
                timecb1.setSelectedIndex(0);
                return 1;
            }
            if (!endTimeStr.matches("(([0-1]?\\d)|(2[0-3])):([0-5]\\d)")) {
                timecb2.setSelectedIndex(timecb2.getModel().getSize() - 1);
                return 2;
            }
            int startTime = -1;
            int endTime = -1;
            if (!startTimeStr.equals("")) {
                String[] tempstr = startTimeStr.split(":");
                startTime = Integer.parseInt(tempstr[0] + tempstr[1]);
                transFilter.setStarttime(startTimeStr);
            }
            if (!endTimeStr.equals("")) {
                String[] tempstr = endTimeStr.split(":");
                endTime = Integer.parseInt(tempstr[0] + tempstr[1]);
                if (startTime != -1 && endTime != -1 && startTime > endTime) {
                    timecb1.setSelectedIndex(0);
                    timecb2.setSelectedIndex(timecb2.getModel().getSize() - 1);
                    return 1;
                }
                transFilter.setEndtime(endTimeStr);
            }
        }
        if (!turnoverStr.equals("")) {
            try {
                long turnovernum = Long.parseLong(turnoverStr);

                // Stephen: convert back to number from 000,000,000 format
                // long turnovernum = Long.parseLong(StringUtil.getOnlyNumerics(turnoverStr));

                transFilter.setTurnover(turnovernum);
            } catch (NumberFormatException ne) {
                turnoverTextField.setText("");
                return 4;
            }
        }
        if (!volumeStr.equals("")) {
            try {
                int volumenum = Integer.parseInt(volumeStr);

                // Stephen: convert back to number from x00,000,000 format
                // int volumenum = Integer.parseInt(StringUtil.getOnlyNumerics(volumeStr));

                transFilter.setVolume(volumenum);
            } catch (NumberFormatException ne) {
                volumeTextField.setText("");
                return 3;
            }
        }

        return 0;
    }

    public TransFilter getTransFilter() {
        return transFilter;
    }

    public void setTransFilter(TransFilter transFilter) {
        this.transFilter = transFilter;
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
        if (queue != null) {
            Integer filteredVWAP = queue.getFilteredVWAP();
            vwapNum.setText(Util.priceFormatSpe(filteredVWAP));
            BuySellBarStruct tempWholedayRatio = (BuySellBarStruct) struct.getFieldValueMap()
                    .get(StaticConst.FIELDID_BUYSELLTURNOVERRATIOBAR);
            if (tempWholedayRatio != null)
                wholedayRatio = tempWholedayRatio;
            if (transFilter == null || !transFilter.hasChanged() && wholedayRatio != null) {
                sellBuyRatio.setPercents(Util.getDoubleArray(wholedayRatio));
            } else if (queue.isContainAllRecord()) {
                sellBuyRatio.setPercents(Util.getDoubleArray(wholedayRatio));
            } else {
                BuySellBarStruct bbs = queue.getFilteredBidAskRatio();
                if (bbs != null && bbs.getAskPer() != null)
                    sellBuyRatio.setPercents(Util.getDoubleArray(bbs));
            }
            vwapNum.repaint();
            sellBuyRatio.repaint();
        } else {
            BuySellBarStruct wholedayRatioTemp = (BuySellBarStruct) struct.getFieldValueMap()
                    .get(StaticConst.FIELDID_BUYSELLTURNOVERRATIOBAR);
            wholedayRatio = wholedayRatioTemp;
            if (transFilter == null || !transFilter.hasChanged() && wholedayRatioTemp != null) {
                sellBuyRatio.setPercents(new double[] { wholedayRatioTemp.getAskPer(), 0, 0,
                        wholedayRatioTemp.getBidPer() });
            }
        }

    }

    BuySellBarStruct wholedayRatio;

    /**
     * Clear internal data
     */
    public void clearData() {
        vwapNum.setText("");
        wholedayRatio = null;
        sellBuyRatio.setPercents(null);
        // timecb1.setSelectedIndex(0);
        // timecb2.setSelectedIndex(timecb2.getModel().getSize() - 1);
        // volumeTextField.setText("");
        // turnoverTextField.setText("");
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("Background_colour");
        Color fgColor = ResManager.getColor("Text");
        Color boderColor = ResManager.getColor("BuySellForceBar_AskAMColor");
        Color row2jl1LableColor = ResManager.getColor("row2jl1LableColor");

        this.setBackground(bgColor);
        jp1.setBackground(bgColor);
        rowPanel1.setBackground(bgColor);
        rowPanel2.setBackground(bgColor);
        rowPanel3.setBackground(bgColor);
        rowPanel4.setBackground(bgColor);
        jp2.setBackground(bgColor);
        sellBuyRatio.setBackground(bgColor);

        // timecb1.setBackground(bgColor);
        // timecb2.setBackground(bgColor);
        // timecb1.setForeground(fgColor);
        // timecb2.setForeground(fgColor);

        // filterButton.setForeground(fgColor);
        filterButton.setForeground(Color.BLACK);
        contentPanel.setBackground(bgColor);
        contentPanel.setBorder(BorderFactory.createLineBorder(boderColor));
        row1jl1.setForeground(ResManager.getColor("Title_Header"));
        filterButton.setBackground(ResManager.getColor("Trans_buttonBgColor"));
        // resetButton.setBackground(ResManager.getColor("Trans_buttonBgColor"));
        removeButton.setBackground(ResManager.getColor("Trans_buttonBgColor"));

        Color[] barColors = { ResManager.getColor("Bid_-_Force_(am)"), ResManager.getColor("Bid_-_Force_(pm)"),
                ResManager.getColor("Ask_-_Force_(pm)"), ResManager.getColor("Ask_-_Force_(am)") };
        sellBuyRatio.setBarColors(barColors);

        row2jl1.setForeground(row2jl1LableColor);
        row2jl1.setForeground(row2jl1LableColor);
        row2jl2.setForeground(row2jl1LableColor);
        row3jl1.setForeground(row2jl1LableColor);

        row3jl2.setForeground(row2jl1LableColor);
        row4jl1.setForeground(row2jl1LableColor);
        row4jl2.setForeground(row2jl1LableColor);

        vwapLab.setForeground(row2jl1LableColor);
        sellBuyRatioLab.setForeground(row2jl1LableColor);
        vwapNum.setForeground(row2jl1LableColor);

        autoMatchTextLabel.setForeground(row2jl1LableColor);
        allMatchRadioButton.setForeground(row2jl1LableColor);
        autoMatchRadioButton.setForeground(row2jl1LableColor);
        manualMatchRadioButton.setForeground(row2jl1LableColor);

        alldayRadio.setForeground(row2jl1LableColor);
        morningRadio.setForeground(row2jl1LableColor);
        afternoonRadio.setForeground(row2jl1LableColor);
        timeRadioBtn.setForeground(row2jl1LableColor);

        dpLab.setForeground(row2jl1LableColor);
        sellBuyRadio.setForeground(row2jl1LableColor);
        buyRadio.setForeground(row2jl1LableColor);
        sellRadio.setForeground(row2jl1LableColor);

        IQButton filterButton = new IQButton();
        // IQButton resetButton = new IQButton();
        IQButton removeButton = new IQButton();
    }

    public void setFont() {
        Font wordsFont = ResManager.getFont("TranslogScreen.TransFilterText");
        Font numberFont = ResManager.getFont("TranslogScreen.TransFilterNumber");
        // Font titleFont = ResManager.getFont("SecChiNameFont_2");
        Font titleFont = ResManager.getFont("TranslogScreen.TapTitle");
        Font enFont = ResManager.getFont("TranslogScreen.TransFilterEn");

        timecb1.setBaseFont(wordsFont);
        timecb2.setBaseFont(wordsFont);
        volumeTextField.setBaseFont(wordsFont);
        turnoverTextField.setBaseFont(wordsFont);
        row1jl1.setBaseFont(titleFont);
        row2jl1.setBaseFont(wordsFont);
        row2jl2.setBaseFont(wordsFont);
        row3jl1.setBaseFont(wordsFont);
        row3jl2.setBaseFont(wordsFont);
        row4jl1.setBaseFont(wordsFont);
        row4jl2.setBaseFont(wordsFont);
        vwapLab.setBaseFont(enFont);
        sellBuyRatioLab.setBaseFont(wordsFont);
        vwapNum.setBaseFont(numberFont);
        filterButton.setBaseFont(wordsFont);
        // resetButton.setBaseFont(wordsFont);
        removeButton.setBaseFont(wordsFont);
        autoMatchTextLabel.setBaseFont(wordsFont);
        allMatchRadioButton.setBaseFont(wordsFont);
        autoMatchRadioButton.setBaseFont(wordsFont);
        manualMatchRadioButton.setBaseFont(wordsFont);
        sellBuyRatio.setBaseFont(numberFont);

        alldayRadio.setBaseFont(wordsFont);
        morningRadio.setBaseFont(wordsFont);
        afternoonRadio.setBaseFont(wordsFont);
        dpLab.setBaseFont(wordsFont);
        sellBuyRadio.setBaseFont(wordsFont);
        buyRadio.setBaseFont(wordsFont);
        sellRadio.setBaseFont(wordsFont);

        timecb1.repaint();
        timecb2.repaint();
    }

    public void setText() {
        row1jl1.setText(ResManager.getText("TranslogScreen.TranFilter"));
        row2jl1.setText(ResManager.getText("TranslogScreen.Period"));
        row2jl2.setText(ResManager.getText("TranslogScreen.To"));
        row3jl1.setText(ResManager.getText("TranslogScreen.TranShare_2"));
        row3jl2.setText(ResManager.getText("TranslogScreen.Share_2"));
        row4jl1.setText(ResManager.getText("TranslogScreen.Turnover_2"));
        // row4jl2.setText(ResManager.getText("TranslogScreen.Unit"));
        vwapLab.setText(ResManager.getText("TranslogScreen.AvgPrice_2"));
        sellBuyRatioLab.setText(ResManager.getText("TranslogScreen.BidAskRatio"));
        filterButton.setText(ResManager.getText("TranslogScreen.Filter"));
        // resetButton.setText(ResManager.getText("TranslogScreen.Reset"));
        // removeButton.setText(ResManager.getText("TranslogScreen.CancelFilter"));
        removeButton.setText(ResManager.getText("TranslogScreen.Reset"));

        alldayRadio.setText(ResManager.getText("TranslogScreen.AllDay"));
        morningRadio.setText(ResManager.getText("TranslogScreen.Morning"));
        afternoonRadio.setText(ResManager.getText("TranslogScreen.Afternoon"));

        dpLab.setText(ResManager.getText("TranslogScreen.Matching"));
        sellBuyRadio.setText(ResManager.getText("TranslogScreen.All"));
        buyRadio.setText(ResManager.getText("TranslogScreen.Bid"));
        sellRadio.setText(ResManager.getText("TranslogScreen.Ask"));
        autoMatchTextLabel.setText(ResManager.getText("TranslogScreen.AutoMatch_LEAD"));
        allMatchRadioButton.setText(ResManager.getText("TranslogScreen.AutoMatch_ALL"));
        autoMatchRadioButton.setText(ResManager.getText("TranslogScreen.AutoMatch_AUTO"));
        manualMatchRadioButton.setText(ResManager.getText("TranslogScreen.AutoMatch_MANUAL"));

        validateTimeStr = ResManager.getText("TranslogScreen.transFilter.validateTime");
        validateVolumeStr = ResManager.getText("TranslogScreen.transFilter.validateVolume");
        validateTurnoverStr = ResManager.getText("TranslogScreen.transFilter.validateTurnover");
    }

    public String trimCommas(String inStr) {
        String value = inStr;
        if (inStr != null && !inStr.equals("")) {
            int length = inStr.length();
            StringBuffer strTemp = new StringBuffer();
            int index = inStr.indexOf(",");
            if (index != -1) {
                strTemp.append(inStr.substring(0, index)).append(inStr.substring(index + 1, length));
                inStr = trimCommas(strTemp.toString());
            }
            value = inStr;
        }
        return value;
    }

}
