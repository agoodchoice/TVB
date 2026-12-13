package com.etnet.ui.portfolio.defaultscreen;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;

import javax.swing.ImageIcon;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.portfolio.defaultscreen.bean.PortfolioDataAccess;
import com.etnet.ui.portfolio.defaultscreen.bean.StockInfo;
import com.etnet.ui.translog.Util;

public class PortfolioTableRenderer extends DefaultTableCellRenderer {
    public PortfolioTableRenderer() {
        setFont();
        setColor();
        checkBox.setHorizontalAlignment(SwingConstants.CENTER);

        imageLabel.setLayout(new TableLayout(new double[][] { { 0.2, 0.8 }, { TableLayout.FILL } }));
        imageLabel.add(arrowLabel, "0,0");
        imageLabel.add(textLabel, "1,0");
        arrowLabel.setHorizontalAlignment(SwingConstants.LEFT);
        textLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        imageLabel.setOpaque(true);

        orderLabel.setLayout(new TableLayout(new double[][] { linkImgSize, { TableLayout.FILL } }));
        orderLabel.add(upLabel, "1,0");
        orderLabel.add(downLabel, "2,0");
        upLabel.setHorizontalAlignment(SwingConstants.CENTER);
        downLabel.setHorizontalAlignment(SwingConstants.CENTER);
        upLabel.setIcon(tempImageA);
        downLabel.setIcon(tempImageB);
        orderLabel.setOpaque(true);

        eventReminderButton.setMargin(new Insets(0, 0, 0, 0));
        eventReminderButton.setFocusPainted(false);
        eventReminderButton.setContentAreaFilled(false);
        eventReminderButton.setFocusable(false);
        eventReminderButton.setIcon(eventReminderImage);

        ashareLable = new JLabel();
        ashareCodeLabel = new JLabel();
        asharePreLabel = new JLabel();
        double[][] layoutSize = { { 5, TableLayout.PREFERRED, 1, TableLayout.FILL }, { TableLayout.FILL } };
        ashareLable.setLayout(new TableLayout(layoutSize));
        ashareLable.add(asharePreLabel, "1,0");
        ashareLable.add(ashareCodeLabel, "3,0");
        ashareLable.setOpaque(true);

    }

    double[] linkImgSize = { 0.1, 0.4, 0.4, 0.1 };

    PortfolioDataAccess dataAccess;

    Color whiteColor = null;
    Color grayColor = null;
    Color bidColor = null;
    Color askColor = null;
    Font smallwordFont = null;
    Font chiWordFont = null;
    Font engWordFont = null;
    Font numberFont = null;
    Font font;

    // double ratio = 1.0;
    double xratio = 1.0;
    double yratio = 1.0;
    Color redColor = null;
    Color greenColor = null;
    Color blackColor = null;
    JCheckBox checkBox = new JCheckBox();
    Color highLightColor = null;
    Color selectedColor = null;
    ImageIcon eventReminderImage = ResManager.getIcon(StaticConst.ICON_EVENT_REMINDER);
    IQButton eventReminderButton = new IQButton();

    // URL raiseImageURL = this.getClass().getClassLoader().getResource("resource/images/arrow_red.gif");
    // URL lowImageURL = this.getClass().getClassLoader().getResource("resource/images/arrow_green.gif");
    // ImageIcon raiseImage = new ImageIcon(raiseImageURL);
    // ImageIcon lowImage = new ImageIcon(lowImageURL);
    ImageIcon raiseImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
    ImageIcon lowImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);
    ImageIcon image = new ImageIcon();
    IQLabel imageLabel = new IQLabel();
    IQLabel arrowLabel = new IQLabel();
    JLabel textLabel = new JLabel();

    // URL upImageURL = this.getClass().getClassLoader().getResource("resource/images/green_up_arrow.gif");
    // URL downImageURL = this.getClass().getClassLoader().getResource("resource/images/green_down_arrow.gif");
    // ImageIcon upImage = new ImageIcon(upImageURL);
    // ImageIcon downImage = new ImageIcon(downImageURL);
    ImageIcon upImage = ResManager.getIcon(StaticConst.ICON_MOVE_UP);
    ImageIcon downImage = ResManager.getIcon(StaticConst.ICON_MOVE_DOWN);
    ImageIcon tempImageA = new ImageIcon();
    ImageIcon tempImageB = new ImageIcon();
    IQLabel upLabel = new IQLabel();
    IQLabel downLabel = new IQLabel();
    JLabel orderLabel = new JLabel();
    boolean isAutoResize = true;

    private JLabel ashareLable;
    private JLabel ashareCodeLabel;
    private JLabel asharePreLabel;

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
        }
        column = table.convertColumnIndexToModel(column);
        boolean isPro = false;
        this.setIcon(null);
        this.setToolTipText(null);
        if (dataAccess != null) {
            String realName = dataAccess.getColumnRealName(column);
            int selectedRow = dataAccess.getSelectedRow();
            if ("checkbox".equals(realName)) {
                if (dataAccess.getDataMode() != PortfolioDataAccess.NEW_ORDER_MODE) {
                    if (row % 2 == 0) {
                        checkBox.setBackground(grayColor);
                    } else
                        checkBox.setBackground(whiteColor);
                    if (row == selectedRow)
                        checkBox.setBackground(selectedColor);

                    StockInfo info = dataAccess.getData(row);
                    if (info != null && info.isSelected()) {
                        checkBox.setSelected(true);
                    } else {
                        if (info != null) {
                            checkBox.setSelected(false);
                        } else {
                            if (row % 2 == 0) {
                                this.setBackground(grayColor);
                            } else
                                this.setBackground(whiteColor);
                            if (row == selectedRow)
                                this.setBackground(selectedColor);
                            this.setValue(null);
                            return this;
                        }
                    }
                    return checkBox;
                } else {
                    double baseRowHeight = ((IQTable) table).getBaseRowHeight();
                    int width = (int) Math.rint(table.getRowHeight() * upImage.getIconWidth() / 20d);
                    int height = (int) Math.rint(table.getRowHeight() * upImage.getIconHeight() / 19d);
                    // int width = (int) Math.rint(table.getRowHeight() * upImage.getIconWidth() / baseRowHeight);
                    // int height = (int) Math.rint(table.getRowHeight() * upImage.getIconHeight() / baseRowHeight);

                    if (width == 0)
                        width = 1;
                    tempImageA.setImage(upImage.getImage().getScaledInstance(width, height, Image.SCALE_DEFAULT));
                    tempImageB.setImage(downImage.getImage().getScaledInstance(width, height, Image.SCALE_DEFAULT));
                    if (row % 2 == 0)
                        orderLabel.setBackground(grayColor);
                    else
                        orderLabel.setBackground(whiteColor);
                    if (row == selectedRow)
                        orderLabel.setBackground(selectedColor);
                    if (dataAccess.getDataMode() == PortfolioDataAccess.NEW_ORDER_MODE
                            && dataAccess.getSelectedRow() == row)
                        orderLabel.setBackground(highLightColor);

                    return orderLabel;
                }
            } else if ("code".equals(realName)) {
                if (value != null) {
                    String txt = value.toString();
                    if (StaticDataController.isAShareCode(txt)) {
                        if (ResManager.getLanguage() == ResManager.ENG) {
                            font = engWordFont;
                        } else {
                            font = chiWordFont;
                        }
                        Font codeFont = numberFont;
                        if (table instanceof IQTable) {
                            IQTable t = (IQTable) table;
                            if (isAutoResize) {
                                font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
                                codeFont = new Font(numberFont.getName(), numberFont.getStyle(), (int) (numberFont
                                        .getSize() * t.getRatio()));
                            }
                        }
                        asharePreLabel.setFont(font);
                        asharePreLabel.setForeground(blackColor);
                        asharePreLabel.setText(Util.getDisplayTypeWhenAShare(txt));
                        ashareCodeLabel.setFont(codeFont);
                        ashareCodeLabel.setText(txt);
                        ashareCodeLabel.setForeground(blackColor);
                        asharePreLabel.setHorizontalAlignment(SwingConstants.CENTER);
                        ashareCodeLabel.setHorizontalAlignment(SwingConstants.CENTER);
                        if (row % 2 == 0) {
                            ashareLable.setBackground(grayColor);
                        } else {
                            ashareLable.setBackground(whiteColor);
                        }
                        if (row == dataAccess.getSelectedRow()) {
                            ashareLable.setBackground(selectedColor);
                        }
                        if (dataAccess.getDataMode() == PortfolioDataAccess.NEW_ORDER_MODE
                                && dataAccess.getSelectedRow() == row) {
                            ashareLable.setBackground(highLightColor);
                        }
                        return ashareLable;
                    }
                }
                font = numberFont;
                this.setHorizontalAlignment(SwingConstants.CENTER);
                this.setForeground(blackColor);
                // TODO add a message icon here//
            } else if ("ename".equals(realName)) {
                font = engWordFont;
                this.setHorizontalAlignment(SwingConstants.LEFT);
                this.setForeground(blackColor);
            } else if ("cname".equals(realName)) {
                font = chiWordFont;
                this.setHorizontalAlignment(SwingConstants.LEFT);
                this.setForeground(blackColor);
            } else if ("nominal".equals(realName)) {
                font = numberFont;
                if (row % 2 == 0) {
                    imageLabel.setBackground(grayColor);
                } else
                    imageLabel.setBackground(whiteColor);
                if (row == dataAccess.getSelectedRow())
                    imageLabel.setBackground(selectedColor);
                if (dataAccess.getDataMode() == PortfolioDataAccess.NEW_ORDER_MODE
                        && dataAccess.getSelectedRow() == row)
                    imageLabel.setBackground(highLightColor);

                if (table instanceof IQTable) {
                    IQTable t = (IQTable) table;
                    if (isAutoResize) {
                        font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
                    }
                }
                textLabel.setFont(font);

                StockInfo info = dataAccess.getData(row);

                if (row >= 0 && info != null) {
                    Double change = (Double) info.getValue(StaticConst.FIELDID_CHANGE);
                    Double nominal = (Double) info.getValue(StaticConst.FIELDID_NOMINAL);
                    int raiseOfFallFlag = 0;
                    if (change != null && nominal != null) {
                        if (change > 0)
                            raiseOfFallFlag = 1;
                        else if (change < 0)
                            raiseOfFallFlag = -1;
                    }
                    double baseRowHeight = ((IQTable) table).getBaseRowHeight();
                    // int width = (int) Math.rint(table.getRowHeight() * raiseImage.getIconWidth() / 19d);
                    // int height = (int) Math.rint(table.getRowHeight() * raiseImage.getIconHeight() / 19d);
                    int width = (int) Math.rint(table.getRowHeight() * raiseImage.getIconWidth() / 19d);
                    int height = (int) Math.rint(table.getRowHeight() * raiseImage.getIconHeight() / 19d);

                    if (raiseOfFallFlag == 1) {
                        image.setImage(raiseImage.getImage().getScaledInstance(width, height, Image.SCALE_DEFAULT));
                        textLabel.setForeground(redColor);
                        arrowLabel.setIcon(image);
                    } else if (raiseOfFallFlag == -1) {
                        image.setImage(lowImage.getImage().getScaledInstance(width, height, Image.SCALE_DEFAULT));
                        textLabel.setForeground(greenColor);
                        arrowLabel.setIcon(image);
                    } else {
                        arrowLabel.setIcon(null);
                        textLabel.setForeground(blackColor);
                    }

                    textLabel.setText(Util.toString(value));
                    textLabel.setFont(font);
                } else {
                    arrowLabel.setIcon(null);
                    textLabel.setText("");
                }
                return imageLabel;
            } else if ("bid".equals(realName)) {
                font = numberFont;
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                this.setForeground(bidColor);
            } else if ("ask".equals(realName)) {
                font = numberFont;
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                this.setForeground(askColor);
            } else if ("high".equals(realName)) {
                font = numberFont;
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                StockInfo info = dataAccess.getData(row);
                if ((info != null) && (info.is52WkHigh())) {
                    this.setForeground(redColor);
                } else {
                    this.setForeground(blackColor);
                }
            } else if ("low".equals(realName)) {
                font = numberFont;
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                StockInfo info = dataAccess.getData(row);
                if ((info != null) && (info.is52WkLow())) {
                    this.setForeground(greenColor);
                } else {
                    this.setForeground(blackColor);
                }
            } else if ("profitlossper".equals(realName)) {
                font = numberFont;
                if (Util.toString(value).contains("+")) {
                    this.setForeground(redColor);
                } else if (Util.toString(value).contains("-")) {
                    this.setForeground(greenColor);
                } else {
                    this.setForeground(blackColor);
                }
                this.setHorizontalAlignment(SwingConstants.RIGHT);
            } else if ("profitloss".equals(realName)) {
                font = numberFont;
                if (Util.toString(value).contains("-")) {
                    this.setForeground(greenColor);
                } else if (Util.toString(value).equals("0")) {
                    this.setForeground(blackColor);
                } else if (Util.toString(value) != null && !Util.toString(value).trim().equals("")) {
                    String formatValue = "+" + Util.toString(value);
                    this.setText(formatValue);
                    this.setForeground(redColor);
                    isPro = true;
                }
                this.setHorizontalAlignment(SwingConstants.RIGHT);
            } else if ("eventReminder".equals(realName)) {
                if (ResManager.getLanguage() == ResManager.ENG) {
                    font = engWordFont;
                } else {
                    font = chiWordFont;
                }
                StockInfo info = dataAccess.getData(row);
                if (row >= 0 && info != null) {
                    String eventMessage = info.getEventReminderMessage();
                    if ((eventMessage != null) && (!eventMessage.equals(""))) {
                        // this.setIcon(eventReminderImage);
                        this.setForeground(blackColor);
                        // this.setToolTipText(eventMessage);
                        this.setHorizontalAlignment(SwingConstants.LEFT);
                        value = eventMessage.replace("(", "").replace(")", "");
                    }
                }
            } else {
                font = numberFont;
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                this.setForeground(blackColor);
            }
        }

        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            if (isAutoResize) {
                font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
            }
        }
        this.setFont(font);

        if (row % 2 == 0) {
            this.setBackground(grayColor);
        } else
            this.setBackground(whiteColor);
        if (row == dataAccess.getSelectedRow())
            this.setBackground(selectedColor);
        if (dataAccess.getDataMode() == PortfolioDataAccess.NEW_ORDER_MODE && dataAccess.getSelectedRow() == row)
            this.setBackground(highLightColor);

        if (!isPro) {

            this.setValue(value);
        }
        return this;
    }

    public void setColor() {
        whiteColor = ResManager.getColor("Row_BG2");
        grayColor = ResManager.getColor("Row_BG1");
        // redColor = ResManager.getColor("Price_Up");
        // greenColor = ResManager.getColor("Price_Dn");
        redColor = ResManager.getColor(StaticConst.COLOR_UP);
        greenColor = ResManager.getColor(StaticConst.COLOR_DOWN);
        blackColor = ResManager.getColor("Text");
        bidColor = ResManager.getColor("Bid_Text");
        askColor = ResManager.getColor("Ask_Text");
        highLightColor = ResManager.getColor("Portfolio_HighLightColor");
        selectedColor = ResManager.getColor("BullTurnoverBGColor");

        raiseImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
        lowImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);
    }

    public void setText() {
    }

    public void setFont() {
        smallwordFont = ResManager.getFont("PortfolioScreen.commonText");
        numberFont = ResManager.getFont("PortfolioScreen.number");
        engWordFont = ResManager.getFont("PortfolioScreen.engText");
        chiWordFont = ResManager.getFont("PortfolioScreen.chiText");
    }

    public void setZoomFont(int fontVal) {
        // System.err.println("setZoomFont is called in portfolio Table Render");
        smallwordFont = new Font(smallwordFont.getName(), smallwordFont.getStyle(), fontVal);
        numberFont = new Font(numberFont.getName(), numberFont.getStyle(), fontVal);
        engWordFont = new Font(engWordFont.getName(), engWordFont.getStyle(), fontVal);
        chiWordFont = new Font(chiWordFont.getName(), chiWordFont.getStyle(), fontVal);
    }

    public PortfolioDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(PortfolioDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public boolean isAutoResize() {
        return isAutoResize;
    }

    public void setAutoResize(boolean isAutoResize) {
        this.isAutoResize = isAutoResize;
    }

    public int getClickedImage(double mouseRatio) {
        double d1 = linkImgSize[0];
        double d2 = d1 + linkImgSize[1];
        double d3 = d2 + linkImgSize[2];
        double d4 = d3 + linkImgSize[3];
        // double d5 = d4 + linkImgSize[4];
        // double d6 = d5 + linkImgSize[5];
        // double d7 = d6 + linkImgSize[6];

        if (mouseRatio < d1)
            return -1;
        if (mouseRatio >= d1 && mouseRatio < d2)
            return 0;
        if (mouseRatio >= d2 && mouseRatio < d3)
            return 1;
        if (mouseRatio >= d3 && mouseRatio < d4)
            return -1;
        // if (mouseRatio >= d4 && mouseRatio < d5)
        // return -1;
        // if (mouseRatio >= d5 && mouseRatio < d6)
        // return 2;
        return -1;
    }
}
