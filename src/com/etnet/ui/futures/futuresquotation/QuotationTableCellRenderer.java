package com.etnet.ui.futures.futuresquotation;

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
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.RectBorder;
import com.etnet.ui.futures.futuresquotation.bean.FuturesQuotationDataAccess;
import com.etnet.ui.futures.futuresquotation.bean.QuotationInfo;
import com.etnet.ui.futures.multQuoteFutures.MultiFuturePanel;
import com.etnet.ui.mainwindowbar.indexbar.Componet.AHFTStatusScreen;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.FutureUtilities;

public class QuotationTableCellRenderer extends DefaultTableCellRenderer {
    protected FuturesQuotationDataAccess dataAccess;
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

    protected boolean showAOrBTable = true;

    public static ResManager rm = ResManager.getInstance();
    private JLabel cellLabel = new JLabel();
    
    public boolean isShowAOrBTable() {
        return showAOrBTable;
    }

    public QuotationTableCellRenderer() {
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
        centerLabel.setHorizontalAlignment(SwingConstants.CENTER);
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

    public void setShowAOrBTable(boolean showAOrBTable) {
        this.showAOrBTable = showAOrBTable;
    }

    public FuturesQuotationDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(FuturesQuotationDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    MultiFuturePanel multiFuturePanel = null;

    public void setMultiFuturePanel(MultiFuturePanel multiFuturePanel) {
        this.multiFuturePanel = multiFuturePanel;
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {

        // Edited By Kenneth, For AHFT v6.9
        boolean bShowAhftTable = false;
        if (getDataAccess() != null) {
            if (getDataAccess().getShowAHFT()) {
                purpleColor = ResManager.getColor("Futures_Panel_AHFT");
                bShowAhftTable = true;
            } else {
                purpleColor = ResManager.getColor("FururesScreen.Header_BG");
                bShowAhftTable = false;
            }
            borderA = new RectBorder(purpleColor, 1, false, true, false, false);
            borderB = new RectBorder(purpleColor, 1, false, false, false, true);
            borderC = new RectBorder(purpleColor, 1, false, true, false, true);
        }
        // End Edited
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
        // handleWhenVCM(table, row);
        if (row == 1 && isShowAOrBTable()) {
            // add by silva
            String code = "";
            if (multiFuturePanel != null) {
                code = multiFuturePanel.getTopPanel().getCode();
            } else {
                QuotationInfo infoUnderly = dataAccess.getUnderlyingInfo();
                code = infoUnderly.getName();
            }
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

        // font set
        if (row == 0) {
            if (column == 0) {
                font = numberFont;
            } else {
                font = wordFont;
            }
            if (column == 5 && isShowAOrBTable()) {
                this.setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                this.setHorizontalAlignment(SwingConstants.RIGHT);
            }
        } else if (row == (table.getRowCount() - 1) && !isShowAOrBTable()) {
            font = wordFont;
            if (column == 0 || column == 5) {
                this.setHorizontalAlignment(SwingConstants.RIGHT);
            } else if ((column == 1 || column == 6)) {
                this.setHorizontalAlignment(SwingConstants.LEFT);
            } else {
                font = numberFont;
                this.setHorizontalAlignment(SwingConstants.RIGHT);
            }
        } else if (row == (table.getRowCount() - 1) && column == 9 && isShowAOrBTable()) {
            font = wordFont;
            this.setHorizontalAlignment(SwingConstants.RIGHT);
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
        // background color set
        if (row == 0 || row == (table.getRowCount() - 1)) {
            this.setBackground(purpleColor);
        } else {
            this.setBackground(whiteColor);
        }

        // border set
        if (this.isShowAOrBTable()) {
            if (column == 0 || column == 4 || column == 9 || column == 12) {
                this.setBorder(borderA);
            }
            if (row == 1) {
                this.setBorder(borderB);
            }
            if ((column == 0 || column == 4 || column == 9 || column == 12) && row == 1) {
                this.setBorder(borderC);
            }
            if (!(column == 0 || column == 4 || column == 9 || column == 12) && row != 1) {
                this.setBorder(null);
            }
        } else {
            if (column == 0 || column == 4 || column == 8 || column == 10 || column == 12) {
                this.setBorder(borderA);
            }
            if (row == 1) {
                this.setBorder(borderB);
            }
            if ((column == 0 || column == 4 || column == 8 || column == 10 || column == 12) && row == 1) {
                this.setBorder(borderC);
            }
            if (!(column == 0 || column == 4 || column == 8 || column == 10 || column == 12) && row != 1) {
                this.setBorder(null);
            }
        }

        if (row == 0 || row == (table.getRowCount() - 1)) {
            this.setBackground(purpleColor);
        } else {
            this.setBackground(whiteColor);
        }
        leftLabel.setFont(font);
        rightLabel.setFont(font);

        boolean bEmptyFristRow = !AHFTStatusScreen.isAhftStatus() && bShowAhftTable;

        if (this.isShowAOrBTable()) {

            if (bEmptyFristRow) { // Added by Rocky, in oder not to show Underlying data of T+1,
                // except previous close
                if (row == 1 && column > 0) {
                    this.setValue(" ");
                    return this;
                }
            }

        } else {
            if (bEmptyFristRow) { // Added by Rocky, in oder not to show Underlying data of T+1,
                // except previous close
                if (row == 1 && column > 1) {
                    this.setValue(" ");
                    return this;
                }
            }
        }
        if (this.isShowAOrBTable()) {
            if (row == 1 && column == 5) {
                imageLabel.setBorder(borderB);
                imageLabel.setBackground(whiteColor);
                QuotationInfo info = dataAccess.getUnderlyingInfo();
                if (info != null) {
                    // int width = (int) Math.rint(table.getRowHeight() * 12d / 19d);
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
                    imageLabel.setBorder(null);
                    imageLabel.setBackground(whiteColor);
                    arrowLabel.setIcon(null);
                    textLabel.setText("");
                    return imageLabel;
                }
            }
            if (row > 1 && row < (table.getRowCount() - 1) && column == 5) {
                imageLabel.setBorder(null);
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
                    if (info.getValue(rm.getFieldID("change")) == null
                            || "".equals(info.getValue(rm.getFieldID("change")))
                            || "ClearData".equals(info.getValue(rm.getFieldID("change")))
                            || "".equals(info.getValue(rm.getFieldID("change")))) {
                        arrowLabel.setIcon(null);
                    } else {

                        // int width = (int) Math.rint(table.getRowHeight() * 12d / 19d);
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
                        
                    // VCM trigger case    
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
            if (row > 1 && value != null && !value.toString().equals("")) {
                if (column == 4) {
                    charLabel.setBorder(borderA);
                }
                if (column == 1 || column == 4 || column == 6) {
                    if (Double.parseDouble(value.toString().trim()) == 0) {
                        this.setValue("");
                        return this;
                    } else {
                        if(column == 6){
                            leftLabel.setText("(");
                        }else{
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
        }

        if (column == 0 && value != null) {
            this.setValue(" " + value);
        } else if ((column == 12 || column == 9) && value != null && isShowAOrBTable()) {
            this.setValue(value + " ");
        } else if ((column == 13 || column == 4 || column == 8 || column == 10 || column == 12) && value != null
                && !isShowAOrBTable()) {
            this.setValue(value + " ");
        } else {
            this.setValue(value);
        }

        if (row == table.getRowCount() - 1 && isShowAOrBTable()) {
            if (column == 9) {
                this.setValue(ResManager.getText("FuturesScreen.totalText"));
            }
            if (column == 10) {
                this.setValue(Util.toString(getDataAccess().getVolumeCount()));
            }
            if (column == 11) {
                this.setValue(Util.toString(getDataAccess().getNoOfTransactionCount()));
            }
        }
        if (row == table.getRowCount() - 1 && !isShowAOrBTable()) {
            if (column == 0) {
                String easStr = ResManager.getText("FuturesScreen.easText");
                if (easStr.length() > 4) {
                    this.setValue(easStr.substring(0, 2));
                } else {
                    this.setValue(easStr);
                }
            }
            if (column == 1) {
                String easStr = ResManager.getText("FuturesScreen.easText");
                if (easStr.length() > 4) {
                    this.setValue(easStr.substring(2));
                }
            }
            if (column == 2) {
                this.setValue(getDataAccess().getEasPrice());
            }
            if (column == 5) {
                this.setValue(ResManager.getText("FuturesScreen.totalText1"));
            }
            if (column == 6) {
                this.setValue(ResManager.getText("FuturesScreen.totalText2"));
            }
            if (column == 7) {
                this.setValue(Util.toString(getDataAccess().getVolumePreCount()));
            }
            if (column == 8) {
                this.setValue(com.etnet.ui.formatter.Util.formatSign(getDataAccess().getVolumeChgCount()) + " ");
            }
            if (column == 9) {
                this.setValue(Util.toString(getDataAccess().getGoiCount()));
            }
            if (column == 10) {
                this.setValue(com.etnet.ui.formatter.Util.formatSign(getDataAccess().getGoiChangeCount()) + " ");
            }
            if (column == 11) {
                this.setValue(Util.toString(getDataAccess().getNoiCount()));
            }
            if (column == 12) {
                this.setValue(com.etnet.ui.formatter.Util.formatSign(getDataAccess().getNoiChangeCount()) + " ");
            }
        }
        this.setFont(font);

        // Edited By Kenneth, For AHFT v6.9
        if (getDataAccess() != null) {
            if (getDataAccess().getShowAHFT()) {
                if (!this.isShowAOrBTable()) {
                    if (column > 4) {
                        this.setValue(null);
                        this.setBorder(null);
                    }
                    if (row == table.getRowCount() - 1) {
                        this.setValue(null);
                    }
                } else {
                    if ((column == 0) && (row == 0)) {
                        this.setHorizontalAlignment(SwingConstants.LEFT);
                    }
                }
            }
        }
        // End Edited
        return this;
    }

    public void setFont() {
        wordFont = ResManager.getFont("FuturesScreen.wordFont");
        numberFont = ResManager.getFont("FuturesScreen.numberFont");
    }

    public void setColor() {

        purpleColor = ResManager.getColor("FururesScreen.Header_BG");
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
