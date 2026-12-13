package com.etnet.ui.futures.futuresquotation.AHFT;

import info.clearthought.layout.TableLayout;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.RectBorder;
import com.etnet.ui.futures.futuresquotation.bean.QuotationInfo;
import com.etnet.ui.mainwindowbar.indexbar.Componet.AHFTStatusScreen;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.FutureUtilities;

public class AHFTQuotationTableCellRenderer extends DefaultTableCellRenderer {
    protected AHFTFuturesQuotationDataAccess dataAccess;
    private volatile Font font;
    protected Color purpleColor; // = new Color(200, 220, 250);
    protected Color whiteColor; // = Color.WHITE;
    private volatile Font wordFont; // = new Font("新體明細", Font.PLAIN, 14);
    protected Font numberFont; // = new Font("Arial", Font.BOLD, 14);
    protected Border borderA; // = new RectBorder(purpleColor, 1, false, true, false, false);
    protected Border borderB; // = new RectBorder(purpleColor, 1, false, false, false, true);
    protected Border borderC; // = new RectBorder(purpleColor, 1, false, true, false, true);

    protected ImageIcon raiseImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
    protected ImageIcon lowImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);
    protected ImageIcon image = new ImageIcon();
    protected Color redColor; // = ResManager.getInstance().getColor("UpColor");;
    protected Color greenColor; // = ResManager.getInstance().getColor("DownColor");
    protected Color blackColor; // = ResManager.getInstance().getColor("BidAskForceBar_TextColor");;

    protected JLabel imageLabel = new JLabel();
    protected JLabel centerLabel = new JLabel();
    protected JLabel arrowLabel = new JLabel();
    protected JLabel textLabel = new JLabel();

    protected JLabel charLabel = new JLabel();
    protected JLabel leftLabel = new JLabel();
    protected JLabel rightLabel = new JLabel();

    protected Color bidBgColor;
    protected Color askBgColor;
    protected Color textFgColor;

    public AHFTQuotationTableCellRenderer() {
        super();
        setFont();
        setColor();
        imageLabel.setLayout(new TableLayout(new double[][] { { 0.24, 0.58, 2, 0.18, 2 },
                { 0.1, TableLayout.FILL, 0.1 } }));
        imageLabel.add(arrowLabel, "0,0,0,2");
        imageLabel.add(centerLabel, "3,1");
        imageLabel.add(textLabel, "1,0,1,2");
        centerLabel.setOpaque(true);

        arrowLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        centerLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        textLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        imageLabel.setOpaque(true);

        imageLabel.setBackground(whiteColor);
        textLabel.setBackground(whiteColor);
        rightLabel.setBackground(whiteColor);
        centerLabel.setBackground(whiteColor);

        imageLabel.setForeground(blackColor);
        textLabel.setForeground(blackColor);
        rightLabel.setForeground(blackColor);
        centerLabel.setForeground(blackColor);

        charLabel.setLayout(new BorderLayout());
        charLabel.setBorder(null);
        charLabel.add(leftLabel, BorderLayout.WEST);
        charLabel.add(rightLabel, BorderLayout.CENTER);
        leftLabel.setHorizontalAlignment(SwingConstants.LEFT);
        leftLabel.setBorder(null);
        rightLabel.setBorder(null);
        rightLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        charLabel.setOpaque(true);
        charLabel.setBorder(null);
        charLabel.setBackground(whiteColor);
        leftLabel.setBackground(whiteColor);
        rightLabel.setBackground(whiteColor);
        charLabel.setForeground(blackColor);
        leftLabel.setForeground(blackColor);
        rightLabel.setForeground(blackColor);

    }

    public AHFTFuturesQuotationDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(AHFTFuturesQuotationDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    ResManager rm = ResManager.getInstance();
    private JLabel cellLabel = new JLabel();

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        int monthListSize = dataAccess.getDataList().size();
        int startIndex = 0;
        int upperunderlyingIndex = 1;
        int upperMonthListPanelMinIndex = 2;
        int upperMonthListPanelMaxIndex = monthListSize + 1;
        int middleIndex = monthListSize + 2;
        int lowerunderlyingIndex = monthListSize + 3;
        int lowerMonthListPanelMinIndex = monthListSize + 4;
        int lowerMonthListPanelMaxIndex = 2 * monthListSize + 3;
        int endIndex = table.getRowCount() - 1;

        arrowLabel.setText("");
        leftLabel.setText("");
        rightLabel.setText("");
        centerLabel.setText("");
        charLabel.setBorder(null);
        this.setForeground(blackColor);

        imageLabel.setBackground(whiteColor);
        textLabel.setBackground(whiteColor);
        rightLabel.setBackground(whiteColor);
        centerLabel.setBackground(whiteColor);

        imageLabel.setForeground(blackColor);
        textLabel.setForeground(blackColor);
        rightLabel.setForeground(blackColor);
        centerLabel.setForeground(blackColor);

        charLabel.setBackground(whiteColor);
        leftLabel.setBackground(whiteColor);
        rightLabel.setBackground(whiteColor);
        charLabel.setForeground(blackColor);
        leftLabel.setForeground(blackColor);
        rightLabel.setForeground(blackColor);

        if (row == 1) {
            // add by silva
            QuotationInfo infoUnderly = dataAccess.getUnderlyingInfo();
            String code = infoUnderly.getName();
            if (code != null) {
                String AHFTCode = Util.getAHFTKeyByValue(code);
                boolean bShow_t_chart = false;
                boolean bShow_t1_chart = false;
                if (Util.isAHFTIndex(code)) {
                    AHFTCode = Util.getAHFTKeyByValue(code);
                    bShow_t_chart = FutureUtilities.isFutureIndexCodeInChartScreenList(AHFTCode);
                    bShow_t1_chart = FutureUtilities.isFutureIndexCodeInChartScreenList(code);
                } else {
                    AHFTCode = Util.getAHFTCode(code);
                    bShow_t_chart = FutureUtilities.isFutureIndexCodeInChartScreenList(code);
                    bShow_t1_chart = FutureUtilities.isFutureIndexCodeInChartScreenList(AHFTCode);
                }

                if (bShow_t_chart || bShow_t1_chart) {
                    if (column == 2 || column == 3) {
                        if (column == 2) {
                            cellLabel.setBackground(bidBgColor);
                        } else {
                            cellLabel.setBackground(askBgColor);
                        }
                        cellLabel.setOpaque(true);
                        cellLabel.setText(value == null ? "" : value.toString());
                        cellLabel.setHorizontalAlignment(SwingConstants.RIGHT);
                        cellLabel.setForeground(textFgColor);
                        font = numberFont;
                        if (table instanceof IQTable) {
                            IQTable t = (IQTable) table;
                            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
                        }
                        cellLabel.setFont(font);
                        cellLabel.setToolTipText(ResManager.getText("LimitAlarm.BidAskPmtMsg"));
                        return cellLabel;
                    }
                }
            }

        }

        // Border Set
        if (row == upperunderlyingIndex) {
            if ((column == 0) || (column == 4) || (column == 9)) {
                this.setBorder(borderC);
            } else {
                this.setBorder(borderB);
            }
        } else if (row == lowerunderlyingIndex) {
            if ((column == 0) || (column == 4)) {
                this.setBorder(borderC);
            } else {
                this.setBorder(borderB);
            }
        } else if ((row >= upperMonthListPanelMinIndex) && (row <= upperMonthListPanelMaxIndex)) {
            if ((column == 0) || (column == 4) || (column == 9)) {
                this.setBorder(borderA);
            } else {
                this.setBorder(null);
            }
        } else if ((row >= lowerMonthListPanelMinIndex) && (row <= lowerMonthListPanelMaxIndex)) {
            if ((column == 0) || (column == 4)) {
                this.setBorder(borderA);
            } else {
                this.setBorder(null);
            }
        }
        charLabel.setBorder(null);
        imageLabel.setBorder(null);
        // End Border Set

        // background color set
        if (row == startIndex || row == middleIndex || row == endIndex) {
            this.setBackground(purpleColor);
        } else {
            this.setBackground(whiteColor);
        }
        // End of background color set

        // font set
        if (row == startIndex) {
            if (column == 0) {
                font = numberFont;
            } else {
                font = wordFont;
            }
            if (column == 0) {
                this.setHorizontalAlignment(SwingConstants.LEFT);
            } else if (column == 5) {
                this.setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                this.setHorizontalAlignment(SwingConstants.RIGHT);
            }
        } else if (row == middleIndex) {
            if (column == 10 || column == 11) {
                font = numberFont;
            } else {
                font = wordFont;
            }
            if (column == 0) {
                this.setHorizontalAlignment(SwingConstants.LEFT);
            } else {
                this.setHorizontalAlignment(SwingConstants.RIGHT);
            }
        } else {
            font = numberFont;
            if (column == 0)
                this.setHorizontalAlignment(SwingConstants.LEFT);
            else
                this.setHorizontalAlignment(SwingConstants.RIGHT);
        }

        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
        }
        // End of Font Set
        leftLabel.setFont(font);
        rightLabel.setFont(font);

        if (!AHFTStatusScreen.isAhftStatus()) { // Added by Rocky, in oder not to show Underlying data of T+1,
            // except previous close
            if (row == upperunderlyingIndex && column > 0) {
                this.setValue(" ");
                return this;
            }

            if (row == lowerunderlyingIndex && column > 1) {
                this.setValue(" ");
                return this;
            }

        }
        //        
        if (row == upperunderlyingIndex && column == 5) {
            imageLabel.setBorder(borderB);
            imageLabel.setBackground(whiteColor);
            QuotationInfo info = dataAccess.getUnderlyingInfo();
            if (info != null) {
                int width = (int) Math.rint(table.getRowHeight() * raiseImage.getIconWidth() / 20d);
                int height = (int) Math.rint(table.getRowHeight() * raiseImage.getIconHeight() / 20d);
                if (width == 0)
                    width = 1;
                double change = Util.todouble((Double) info.getValue(rm.getFieldID("change")));
                if (change > 0) {
                    image.setImage(raiseImage.getImage().getScaledInstance(width, height, Image.SCALE_DEFAULT));
                    textLabel.setForeground(redColor);
                    arrowLabel.setIcon(image);
                } else if (change < 0) {
                    image.setImage(lowImage.getImage().getScaledInstance(width, height, Image.SCALE_DEFAULT));
                    textLabel.setForeground(greenColor);
                    arrowLabel.setIcon(image);
                } else {
                    arrowLabel.setIcon(null);
                    textLabel.setForeground(blackColor);
                }
                textLabel.setText(Util.toString(value));
                centerLabel.setFont(font);
                textLabel.setFont(font);
                imageLabel.setFont(font);
                return imageLabel;
            } else {
                imageLabel.setBackground(whiteColor);
                arrowLabel.setIcon(null);
                textLabel.setText("");
                return imageLabel;
            }
        } else if (row > upperunderlyingIndex && row < middleIndex && column == 5) {
            imageLabel.setBackground(whiteColor);
            QuotationInfo info = dataAccess.getData(row - 2);
            if (info != null) {

                // for handle -1 clear AHFT screen
                if (info.getValue(rm.getFieldID("nominal")) == null
                        || "".equals(info.getValue(rm.getFieldID("nominal")))) {
                    arrowLabel.setIcon(null);
                    centerLabel.setText("");
                    textLabel.setText("");
                    return imageLabel;
                }
                if (info.getValue(rm.getFieldID("change")) == null || "".equals(info.getValue(rm.getFieldID("change")))
                        || "".equals(info.getValue(rm.getFieldID("change")))) {

                } else {
                    int width = (int) Math.rint(table.getRowHeight() * raiseImage.getIconWidth() / 20d);
                    int height = (int) Math.rint(table.getRowHeight() * raiseImage.getIconHeight() / 20d);
                    if (Util.todouble((Double) info.getValue(rm.getFieldID("change"))) > 0) {
                        image.setImage(raiseImage.getImage().getScaledInstance(width, height, Image.SCALE_DEFAULT));
                        textLabel.setForeground(redColor);
                        arrowLabel.setIcon(image);
                    } else if (Util.todouble((Double) info.getValue(rm.getFieldID("change"))) < 0) {
                        image.setImage(lowImage.getImage().getScaledInstance(width, height, Image.SCALE_DEFAULT));
                        textLabel.setForeground(greenColor);
                        arrowLabel.setIcon(image);
                    } else {
                        arrowLabel.setIcon(null);
                        textLabel.setForeground(blackColor);
                    }
                }
                if (value != null && !value.toString().equals("") && value.toString().charAt(0) == 'C') {
                    centerLabel.setForeground(new Color(220, 20, 60));
                    centerLabel.setText(value.toString().charAt(0) + "");
                    textLabel.setText(Util.toString(value).substring(1));
                } else if (value != null && !value.toString().equals("") && value.toString().charAt(0) == 'S') {
                    centerLabel.setForeground(new Color(153, 50, 204));
                    centerLabel.setText(value.toString().charAt(0) + "");
                    textLabel.setText(Util.toString(value).substring(1));
                } else if (value != null && !value.toString().equals("") && value.toString().charAt(0) == 'V') {
                    //triggerVCM(true);
                    centerLabel.setBackground(new Color(251, 135, 93));
                    centerLabel.setForeground(Color.white);
                    centerLabel.setText(value.toString().charAt(0) + "");
                    centerLabel.setHorizontalAlignment(SwingConstants.CENTER);
                    textLabel.setText(Util.toString(value).substring(1));
                } else {
                    textLabel.setText(Util.toString(value));

                    //For VCM off
                    centerLabel.setHorizontalAlignment(SwingConstants.LEFT);
                    centerLabel.setBackground(whiteColor);
                    centerLabel.setForeground(blackColor);
                    centerLabel.setText("");
                }

                centerLabel.setFont(font);
                textLabel.setFont(font);
                imageLabel.setFont(font);
                return imageLabel;
            } else {
                arrowLabel.setIcon(null);
                textLabel.setText("");
                return imageLabel;
            }
        }

        if (((row >= 2) && (row <= upperMonthListPanelMaxIndex)) && value != null && !value.toString().equals("")) {
            if (column == 1 || column == 4 || column == 6) {
                if (Double.parseDouble(value.toString().trim()) == 0) {
                    this.setValue("");
                    return this;
                } else {
                    if (column == 4)
                        charLabel.setBorder(borderA);
                    if (column == 6) {
                        leftLabel.setText("(");
                    } else {
                        leftLabel.setText("   (");
                    }
                    rightLabel.setText(Util.toString(value) + ") ");
                    return charLabel;
                }
            }
            if (column == 2 || column == 3) {
                if (com.etnet.ui.formatter.Util.isDouble(value.toString().trim())) {
                    if (Double.parseDouble(value.toString().trim()) == 0) {
                        this.setValue("");
                        return this;
                    }
                }
            }
        }
        if (column == 0 && value != null) {
            this.setValue(" " + value);
            this.setFont(font);
            return this;
        }

        if ((row >= startIndex) && (row <= middleIndex)) {
            if ((column == 12 || column == 9) && value != null) {
                this.setValue(value + " ");
                this.setFont(font);
                return this;
            }
        }
        if ((column == 4) && (value != null) && (row >= middleIndex)) {
            this.setValue(value + " ");
        } else {
            this.setValue(value);
        }

        this.setFont(font);
        return this;
    }

    public void setFont() {
        wordFont = ResManager.getFont("FuturesScreen.wordFont");
        numberFont = ResManager.getFont("FuturesScreen.numberFont");
    }

    public void setColor() {
        purpleColor = ResManager.getColor("Futures_Panel_AHFT");
        whiteColor = ResManager.getColor("FuturesScreen.Title_Text");
        borderA = new RectBorder(purpleColor, 1, false, true, false, false);
        borderB = new RectBorder(purpleColor, 1, false, false, false, true);
        borderC = new RectBorder(purpleColor, 1, false, true, false, true);
        redColor = ResManager.getColor(StaticConst.COLOR_UP);
        greenColor = ResManager.getColor(StaticConst.COLOR_DOWN);
        blackColor = ResManager.getColor("FuturesScreen.BidAskForceBar_TextColor");

        raiseImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
        lowImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);

        bidBgColor = ResManager.getColor("FuturesBidBgColor");
        askBgColor = ResManager.getColor("FuturesAskBgColor");
        textFgColor = ResManager.getColor("FuturesTextBgColor");
    }
}
