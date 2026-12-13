package com.etnet.ui.futures.options;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.RectBorder;
import com.etnet.ui.futures.options.bean.OptionsDataAccess;
import com.etnet.ui.translog.Util;

public class OptionsTableCellRendererEx extends DefaultTableCellRenderer {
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

    protected ImageIcon raiseImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
    protected ImageIcon lowImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);
    protected ImageIcon image = new ImageIcon();

    protected Color redColor;
    protected Color greenColor;
    protected Color blackColor;
    protected Color priceColor;
    protected Color whiteColor;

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

    OptionsTableCellRendererEx() {
        super();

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

        charLabel.setBackground(whiteColor);
        leftLabel.setBackground(whiteColor);
        rightLabel.setBackground(whiteColor);

        charLabel.setForeground(blackColor);
        leftLabel.setForeground(blackColor);
        rightLabel.setForeground(blackColor);

        this.setForeground(Color.BLACK);
        if (row == -1) {
            font = titleFont;
            if (column == 8) {
                this.setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                this.setHorizontalAlignment(SwingConstants.RIGHT);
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
        leftLabel.setFont(font);
        centerLabel.setFont(font);
        rightLabel.setFont(font);
        if (row % 5 == 4 && row != 0) {
            this.setBorder(border);
        } else {
            this.setBorder(null);
        }

        // background&foreground
        if (row == -1) {
            this.setBackground(purpleColor);
            this.setForeground(blackColor);
            this.setBorder(null);
        } else if (column == 8) {
            this.setBackground(priceColor);
            this.setForeground(blackColor);
            this.setBorder(null);
        } else {
            this.setBackground(whiteColor);
            this.setForeground(blackColor);
        }
        if (column == 8 && value != null) {
            this.setValue(value + " ");
        } else if (column == 16 && value != null) {
            this.setValue(value + " ");
        } else {
            this.setValue(value);
        }
        if (value != null && !value.toString().equals("")) {
            if (row > -1) {
                if (column == 4 || column == 7 || column == 9 || column == 12) {
                    if (Double.parseDouble(value.toString().trim()) == 0) {
                        this.setValue("");
                    } else {
                        leftLabel.setText("    (");
                        rightLabel.setText(Util.toString(value) + ") ");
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
                if (column == 5 || column == 6 || column == 10 || column == 11) {
                    if (Double.parseDouble(value.toString().trim()) == 0) {
                        this.setValue("");
                    } else {
                        // this.setValue(Util.formatNominal(Double.parseDouble(value.toString())));
                        this.setValue(com.etnet.ui.formatter.Util.formatDecimal(Double.parseDouble(value.toString()),
                                                                                decpt));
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

    }

}
