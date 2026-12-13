package com.etnet.ui.futures.options;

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
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.RectBorder;
import com.etnet.ui.futures.options.bean.OptionsDataAccess;
import com.etnet.ui.futures.options.bean.OptionsInfo;
import com.etnet.ui.miq.options.MedOptionsScreen;
import com.etnet.ui.translog.Util;

public class OptionsTableCellRenderer extends DefaultTableCellRenderer {
    OptionsDataAccess dataAccess;

    public OptionsDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(OptionsDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    protected Color blueColor;
    Color purpleColor;
    protected Border border;

    // protected URL raiseImageURL = this.getClass().getClassLoader().getResource("resource/images/arrow_red.gif");
    // protected URL lowImageURL = this.getClass().getClassLoader().getResource("resource/images/arrow_green.gif");
    // protected URL raiseImageURL = this.getClass().getClassLoader().getResource("resource/images/ArrowUp.gif");
    // protected URL lowImageURL = this.getClass().getClassLoader().getResource("resource/images/ArrowDn.gif");
    // protected ImageIcon raiseImage = new ImageIcon(raiseImageURL);
    // protected ImageIcon lowImage = new ImageIcon(lowImageURL);
    protected ImageIcon raiseImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
    protected ImageIcon lowImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);
    protected ImageIcon image = new ImageIcon();

    protected Color redColor;
    protected Color greenColor;
    protected Color blackColor;
    protected Color priceColor;
    protected Color whiteColor;
    protected Color orangeStrikeColor;

    protected JLabel imageLabel = new JLabel();
    protected JLabel centerLabel = new JLabel();
    protected JLabel arrowLabel = new JLabel();
    protected JLabel textLabel = new JLabel();

    protected JLabel charLabel = new JLabel();
    protected JLabel leftLabel = new JLabel();
    protected JLabel rightLabel = new JLabel();

    protected Font titleFont;
    protected Font numberFont;
    protected Font font;

    private Screen screen;

    OptionsTableCellRenderer() {
        super();
        // imageLabel.setLayout(new TableLayout(new double[][] { { 0.35, 0.5, 0.15 }, { TableLayout.FILL } }));
        // imageLabel.setLayout(new TableLayout(new double[][] { { 0.25, 0.75, 1 }, { TableLayout.FILL } }));
        // imageLabel.setLayout(new TableLayout(new double[][] { { 0.2, 0.65, 0.15 }, { TableLayout.FILL } }));
        imageLabel.setLayout(new TableLayout(new double[][] { { 0.19, 0.65, 0.16 }, { TableLayout.FILL } }));
        // imageLabel.setLayout(new TableLayout(new double[][] { { 0.34, 0.5, 0.16 }, { TableLayout.FILL } }));
        imageLabel.add(arrowLabel, "0,0");
        imageLabel.add(centerLabel, "2,0");
        imageLabel.add(textLabel, "1,0");
        arrowLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        centerLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        textLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        imageLabel.setOpaque(true);

        imageLabel.setBackground(whiteColor);
        arrowLabel.setBackground(whiteColor);
        centerLabel.setBackground(whiteColor);
        textLabel.setBackground(whiteColor);

        imageLabel.setForeground(blackColor);
        arrowLabel.setForeground(blackColor);
        centerLabel.setForeground(blackColor);
        textLabel.setForeground(blackColor);

        charLabel.setLayout(new BorderLayout());
        charLabel.setBorder(null);
        charLabel.add(leftLabel, BorderLayout.WEST);
        charLabel.add(rightLabel, BorderLayout.CENTER);
        leftLabel.setHorizontalAlignment(SwingConstants.LEFT);
        rightLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        charLabel.setOpaque(true);
        charLabel.setBorder(null);

        charLabel.setBackground(whiteColor);
        leftLabel.setBackground(whiteColor);
        rightLabel.setBackground(whiteColor);

        charLabel.setForeground(blackColor);
        leftLabel.setForeground(blackColor);
        rightLabel.setForeground(blackColor);

        this.setFont();
        this.setColor();
        this.setText();
    }

    ResManager rm = ResManager.getInstance();

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        int decpt = 0;
        String deci = StaticDataController.getDeci(dataAccess.getCode());
        if (com.etnet.ui.formatter.Util.isInteger(deci)) {
            decpt = Integer.parseInt(deci);
        }
        imageLabel.setBackground(whiteColor);
        arrowLabel.setBackground(whiteColor);
        centerLabel.setBackground(whiteColor);
        textLabel.setBackground(whiteColor);

        imageLabel.setForeground(blackColor);
        arrowLabel.setForeground(blackColor);
        centerLabel.setForeground(blackColor);
        textLabel.setForeground(blackColor);
        charLabel.setBackground(whiteColor);
        leftLabel.setBackground(whiteColor);
        rightLabel.setBackground(whiteColor);

        charLabel.setForeground(blackColor);
        leftLabel.setForeground(blackColor);
        rightLabel.setForeground(blackColor);

        this.setForeground(Color.BLACK);
        arrowLabel.setText("");
        leftLabel.setText("");
        rightLabel.setText("");
        centerLabel.setText("");
        if (row == -1) {
            font = titleFont;
            if (column == 7) {
                this.setHorizontalAlignment(SwingConstants.CENTER);
            } else if ((dataAccess.getMode() == OptionsDataAccess.STANDARDMODE || dataAccess.getMode() == OptionsDataAccess.PRVCLSMODE)
                    && (column == 1 || column == 12)) {
                this.setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                this.setHorizontalAlignment(SwingConstants.RIGHT);
            }

            if ((this.getScreen() != null) && (this.screen instanceof MedOptionsScreen)) {
                if ((dataAccess.getMode() == OptionsDataAccess.GOIMODE)
                        || (dataAccess.getMode() == OptionsDataAccess.NOIMODE)) {
                    if ((column == 0) || (column == 1)) {
                        this.setHorizontalAlignment(SwingConstants.LEFT);
                    }
                } else if ((dataAccess.getMode() == OptionsDataAccess.PRVVOLMODE)) {
                    if (column == 0) {
                        this.setHorizontalAlignment(SwingConstants.LEFT);
                    } else if (column == 1) {
                        this.setHorizontalAlignment(SwingConstants.RIGHT);
                    }
                }
            }

        } else {
            font = numberFont;
            this.setHorizontalAlignment(SwingConstants.RIGHT);
        }

        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
        }

        this.setFont(font);
        charLabel.setFont(font);
        imageLabel.setFont(font);
        leftLabel.setFont(font);
        centerLabel.setFont(font);
        rightLabel.setFont(font);
        if (row % 5 == 4 && row != 0) {
            if ((dataAccess.getMode() == OptionsDataAccess.STANDARDMODE || dataAccess.getMode() == OptionsDataAccess.PRVCLSMODE)
                    && (column == 1 || column == 12)) {
                imageLabel.setBorder(border);
            } else
                this.setBorder(border);
        } else {
            if ((dataAccess.getMode() == OptionsDataAccess.STANDARDMODE || dataAccess.getMode() == OptionsDataAccess.PRVCLSMODE)
                    && (column == 1 || column == 12)) {
                imageLabel.setBorder(null);
            } else
                this.setBorder(null);
        }

        // background&foreground
        if (row == -1) {
            this.setBackground(purpleColor);
            this.setForeground(blackColor);
            this.setBorder(null);
        } else if (column == 7) {
            this.setBackground(priceColor);
            this.setForeground(orangeStrikeColor);
            this.setBorder(null);
        } else {
            if ((dataAccess.getMode() == OptionsDataAccess.STANDARDMODE || dataAccess.getMode() == OptionsDataAccess.PRVCLSMODE)
                    && (column == 1 || column == 12)) {
                imageLabel.setBackground(whiteColor);
                OptionsInfo info = dataAccess.getData(row);
                if (info != null) {
                    // int width = (int) Math.rint(table.getRowHeight() * 8d / 20d);
                    // if (width == 0)
                    // width = 1;
                    // int height = (int) Math.rint(width * 13d/10d);
                    int width = (int) Math.rint(table.getRowHeight() * raiseImage.getIconWidth() / 24d);
                    int height = (int) Math.rint(table.getRowHeight() * raiseImage.getIconHeight() / 24d);
                    double change;
                    if (column == 1)
                        change = Util.todouble(info.getValue("OPTIONCALL" + rm.getFieldID("Option_change")));
                    else {
                        change = Util.todouble(info.getValue("OPTIONPUT" + rm.getFieldID("Option_change")));
                    }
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

                } else {
                    arrowLabel.setIcon(null);
                    textLabel.setForeground(blackColor);
                }
                if (value != null && !value.toString().equals("") && value.toString().charAt(0) == 'C') {
                    centerLabel.setForeground(new Color(220, 20, 60));
                    centerLabel.setText(value.toString().charAt(0) + "");
                    textLabel.setText(Util.toString(value).substring(1));
                } else if (value != null && !value.toString().equals("") && value.toString().charAt(0) == 'S') {
                    centerLabel.setForeground(new Color(153, 50, 204));
                    centerLabel.setText(value.toString().charAt(0) + "");
                    textLabel.setText(Util.toString(value).substring(1));
                } else {
                    textLabel.setText(Util.toString(value));
                }

                // if (value != null && com.etnet.ui.formatter.Util.isDouble(value.toString())) {
                // textLabel.setText(com.etnet.ui.formatter.Util.formatDecimal(Double.parseDouble(value.toString()),
                // decpt));
                // } else {
                // textLabel.setText(Util.toString(value));
                // }
                centerLabel.setFont(font);
                imageLabel.setFont(font);
                textLabel.setFont(font);
                return imageLabel;
            } else {
                this.setBackground(whiteColor);
                this.setForeground(blackColor);
            }
        }
        if (column == 7 && value != null) {
            this.setValue(value + " ");
        } else if (column == 14 && value != null) {
            this.setValue(value + " ");
        } else {
            this.setValue(value);
        }
        if (value != null && !value.toString().equals("")) {
            if ((dataAccess.getMode() == OptionsDataAccess.STANDARDMODE) && column == 0) {
                if (com.etnet.ui.formatter.Util.isDouble(value.toString())) {
                    if (Long.parseLong(value.toString()) == dataAccess.getCall_Vol() && dataAccess.getCall_Vol() != 0) {
                        this.setForeground(blueColor);
                    }
                }
            } else if ((dataAccess.getMode() == OptionsDataAccess.STANDARDMODE) && column == 14) {
                if (com.etnet.ui.formatter.Util.isDouble(value.toString())) {
                    if (Long.parseLong(value.toString()) == dataAccess.getPut_Vol() && dataAccess.getPut_Vol() != 0) {
                        this.setForeground(blueColor);
                    }
                }
            } else if ((dataAccess.getMode() == OptionsDataAccess.PRVVOLMODE) && column == 0) {
                if (com.etnet.ui.formatter.Util.isDouble(value.toString())) {
                    if (Long.parseLong(value.toString()) == dataAccess.getCall_PreVol()
                            && dataAccess.getCall_PreVol() != 0) {
                        this.setForeground(blueColor);
                    }
                }
            } else if ((dataAccess.getMode() == OptionsDataAccess.PRVVOLMODE) && column == 14) {
                if (com.etnet.ui.formatter.Util.isDouble(value.toString())) {
                    if (Long.parseLong(value.toString()) == dataAccess.getPut_PreVol()
                            && dataAccess.getPut_PreVol() != 0) {
                        this.setForeground(blueColor);
                    }
                }
            } else if ((dataAccess.getMode() == OptionsDataAccess.PRVVOLMODE) && column == 1) {
                if (com.etnet.ui.formatter.Util.isDouble(value.toString())) {
                    if (Long.parseLong(value.toString()) == dataAccess.getCall_Vol() && dataAccess.getCall_Vol() != 0) {
                        this.setForeground(blueColor);
                    }
                }
            } else if ((dataAccess.getMode() == OptionsDataAccess.PRVVOLMODE) && column == 12) {
                if (com.etnet.ui.formatter.Util.isDouble(value.toString())) {
                    if (Long.parseLong(value.toString()) == dataAccess.getPut_Vol() && dataAccess.getPut_Vol() != 0) {
                        this.setForeground(blueColor);
                    }
                }
            } else if ((dataAccess.getMode() == OptionsDataAccess.GOIMODE) && column == 0) {
                if (com.etnet.ui.formatter.Util.isDouble(value.toString())) {
                    if (Long.parseLong(value.toString()) == dataAccess.getCall_PreGOI()
                            && dataAccess.getCall_PreGOI() != 0) {
                        this.setForeground(blueColor);
                    }
                }
            } else if ((dataAccess.getMode() == OptionsDataAccess.GOIMODE) && column == 1) {
                if (com.etnet.ui.formatter.Util.isDouble(value.toString())) {
                    if (Long.parseLong(value.toString()) == dataAccess.getCall_GOI() && dataAccess.getCall_GOI() != 0) {
                        this.setForeground(blueColor);
                    }
                }
            } else if ((dataAccess.getMode() == OptionsDataAccess.GOIMODE) && column == 12) {
                if (com.etnet.ui.formatter.Util.isDouble(value.toString())) {
                    if (Long.parseLong(value.toString()) == dataAccess.getPut_GOI() && dataAccess.getPut_GOI() != 0) {
                        this.setForeground(blueColor);
                    }
                }
            } else if ((dataAccess.getMode() == OptionsDataAccess.GOIMODE) && column == 14) {
                if (com.etnet.ui.formatter.Util.isDouble(value.toString())) {
                    if (Long.parseLong(value.toString()) == dataAccess.getPut_PreGOI()
                            && dataAccess.getPut_PreGOI() != 0) {
                        this.setForeground(blueColor);
                    }
                }
            } else if ((dataAccess.getMode() == OptionsDataAccess.NOIMODE) && column == 0) {
                if (com.etnet.ui.formatter.Util.isDouble(value.toString())) {
                    if (Long.parseLong(value.toString()) == dataAccess.getCall_PreNOI()
                            && dataAccess.getCall_PreNOI() != 0) {
                        this.setForeground(blueColor);
                    }
                }
            } else if ((dataAccess.getMode() == OptionsDataAccess.NOIMODE) && column == 1) {
                if (com.etnet.ui.formatter.Util.isDouble(value.toString())) {
                    if (Long.parseLong(value.toString()) == dataAccess.getCall_NOI() && dataAccess.getCall_NOI() != 0) {
                        this.setForeground(blueColor);
                    }
                }
            } else if ((dataAccess.getMode() == OptionsDataAccess.NOIMODE) && column == 12) {
                if (com.etnet.ui.formatter.Util.isDouble(value.toString())) {
                    if (Long.parseLong(value.toString()) == dataAccess.getPut_NOI() && dataAccess.getPut_NOI() != 0) {
                        this.setForeground(blueColor);
                    }
                }
            } else if ((dataAccess.getMode() == OptionsDataAccess.NOIMODE) && column == 14) {
                if (com.etnet.ui.formatter.Util.isDouble(value.toString())) {
                    if (Long.parseLong(value.toString()) == dataAccess.getPut_preNOI()
                            && dataAccess.getPut_preNOI() != 0) {
                        this.setForeground(blueColor);
                    }
                }
            }
            if (row > -1) {
                if (column == 3 || column == 6 || column == 8 || column == 11) {
                    if (Double.parseDouble(value.toString().trim()) == 0) {
                        this.setValue("");
                    } else {
                        if ((this.getScreen() != null) && (this.screen instanceof MedOptionsScreen)) {
                            leftLabel.setText(" (");
                            rightLabel.setText(Util.toString(value) + ")");
                        } else {
                            leftLabel.setText("    (");
                            rightLabel.setText(Util.toString(value) + ") ");
                        }

                        if (row % 5 == 4 && row != 0) {
                            leftLabel.setBorder(border);
                            rightLabel.setBorder(border);
                        } else {
                            leftLabel.setBorder(null);
                            rightLabel.setBorder(null);
                        }
                        return charLabel;
                    }
                }
                if (column == 4 || column == 5 || column == 9 || column == 10) {
                    if (Double.parseDouble(value.toString().trim()) == 0) {
                        this.setValue("");
                    } else {
                        // this.setValue(Util.formatNominal(Double.parseDouble(value.toString())));
                        this.setValue(com.etnet.ui.formatter.Util.formatDecimal(Double.parseDouble(value.toString()),
                                                                                decpt));
                    }
                }
                if ((dataAccess.getMode() == OptionsDataAccess.STANDARDMODE)) {
                    if (column == 2 || column == 13) {
                        if (Double.parseDouble(value.toString().trim()) == 0) {
                            this.setValue("");
                        } else {
                            if ((this.getScreen() != null) && (this.getScreen() instanceof MedOptionsScreen)) {
                                leftLabel.setText(" (");
                                rightLabel.setText(Util.toString(value) + ") ");
                            } else {
                                leftLabel.setText("    (");
                                rightLabel.setText(Util.toString(value) + ") ");
                            }
                            if (row % 5 == 4 && row != 0) {
                                leftLabel.setBorder(border);
                                rightLabel.setBorder(border);
                            } else {
                                leftLabel.setBorder(null);
                                rightLabel.setBorder(null);
                            }
                            return charLabel;
                        }
                    }
                }
                if (dataAccess.getMode() == OptionsDataAccess.PRVCLSMODE) {
                    if (column == 2 || column == 13) {
                        this.setValue(Util.priceFormat(Double.parseDouble(value.toString()), decpt,
                                                       Util.WITHNEGATIVESIGN, false));
                    }
                }
                if ((dataAccess.getMode() == OptionsDataAccess.PRVVOLMODE)
                        || (dataAccess.getMode() == OptionsDataAccess.GOIMODE)
                        || (dataAccess.getMode() == OptionsDataAccess.NOIMODE)) {
                    if (column == 2 || column == 13) {
                        this.setValue(Util.priceFormat(Double.parseDouble(value.toString()), 0, Util.WITHNEGATIVESIGN,
                                                       false));
                    }
                }
                if ((dataAccess.getMode() == OptionsDataAccess.OPENHIGHLOWMODE)) {
                    if (column == 0 || column == 1 || column == 2 || column == 12 || column == 13 || column == 14) {
                        this.setValue(com.etnet.ui.formatter.Util.formatDecimal(Double.parseDouble(value.toString()),
                                                                                decpt)
                                + " ");
                    }
                }
                if ((dataAccess.getMode() == OptionsDataAccess.PRVCLSMODE)) {
                    if (column == 0 || column == 14) {
                        this.setValue(com.etnet.ui.formatter.Util.formatDecimal(Double.parseDouble(value.toString()),
                                                                                decpt)
                                + " ");
                    }
                }
            }
        }
        return this;
    }

    public void setFont() {
        titleFont = ResManager.getFont("FuturesScreen.titleBar");
        numberFont = ResManager.getFont("FuturesScreen.titleNumber");
    }

    public void setFontForMiq() {
        titleFont = ResManager.getFont("FuturesScreen.titleBar");
        numberFont = ResManager.getFont("FuturesScreen.titleNumber");
        titleFont = new Font(titleFont.getName(), titleFont.getStyle(), 11);
        numberFont = new Font(numberFont.getName(), Font.BOLD, 9);
    }

    public void setText() {
    }

    public void setColor() {
        blueColor = ResManager.getColor("OptionsScreen.Max");
        purpleColor = ResManager.getColor("OptionsScreen.Header_BG");
        border = new RectBorder(purpleColor, 1, false, false, false, true);
        redColor = ResManager.getColor(StaticConst.COLOR_UP);
        greenColor = ResManager.getColor(StaticConst.COLOR_DOWN);
        blackColor = ResManager.getColor("OptionsScreen.BidAskForceBar_TextColor");
        priceColor = ResManager.getColor("OptionsScreen.Exercise_Price_BG");
        whiteColor = ResManager.getColor("FuturesScreen.Title_Text");

        raiseImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
        lowImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);

        orangeStrikeColor = ResManager.getColor("OptionsScreen.StrikeBar_TextColor");

    }

    public Screen getScreen() {
        return screen;
    }

    public void setScreen(Screen screen) {
        this.screen = screen;
    }

}
