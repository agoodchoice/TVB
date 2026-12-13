package com.etnet.ui.miq.medmarketoverview;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.StaticConst;
import com.etnet.storage.struct.fieldstruct.PriceUDStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.TriColorBar;
import com.etnet.ui.marketoverview.bean.IndexDataAccess;
import com.etnet.ui.marketoverview.bean.IndexInfo;
import com.etnet.ui.translog.Util;

public class MedIndexTableCellRender extends DefaultTableCellRenderer {
    private Color evenRowBgColor = null;
    private Color oddRowBgColor = null;
    private Color colTitleBgColor = null;
    private Color colTitleTextColor = null;
    private Color typeHeaderBGColor = null;
    private Color typeHeaderFgColor = null;
    private Color highlightTextColor = null;
    private Color textColor = null;
    private Color upFgColor = null;
    private Color downFgColor = null;
    private Color fgColor;
    private Color bgColor;
    private Font font;
    private Font headerFont = null;
    private Font wordsFont = null;
    private Font numberFont = null;
    private Font barFont = null;

    // private ImageIcon upImage = new
    // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/arrow_red.gif"));
    // private ImageIcon downImage = new
    // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/arrow_green.gif"));
    private ImageIcon upImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
    private ImageIcon downImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);
    private ImageIcon image = new ImageIcon();
    private IQLabel imageLabel = new IQLabel();
    private IQLabel arrowLabel = new IQLabel();
    private JLabel textLabel = new JLabel();

    // private ImageIcon levelImage = new
    // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/RightArrow.gif"));
    private ImageIcon levelImage = ResManager.getIcon(StaticConst.ICON_LINK_ARROW_04);
    private ImageIcon tempLevelImage = new ImageIcon();
    private IQLabel nameLabel = new IQLabel();
    private IQLabel nameImageLabel = new IQLabel();
    private JLabel nameTextLabel = new JLabel();

    private double ratio = 1.0;
    private double xratio = 1.0;
    private double yratio = 1.0;
    private TriColorBar triColorBar = new TriColorBar();

    private IndexDataAccess dataAccess;
    private String marketIndexType = "";

    public MedIndexTableCellRender() {
        imageLabel.setLayout(new TableLayout(new double[][] { { 0.15, TableLayout.FILL }, { TableLayout.FILL } }));
        imageLabel.add(arrowLabel, "0,0");
        imageLabel.add(textLabel, "1,0");
        arrowLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        textLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        imageLabel.setOpaque(true);

        nameLabel.setLayout(new TableLayout(new double[][] { { 0.05, TableLayout.FILL }, { TableLayout.FILL } }));
        nameLabel.add(nameImageLabel, "0,0");
        nameLabel.add(nameTextLabel, "1,0");
        nameImageLabel.setHorizontalAlignment(SwingConstants.LEFT);
        nameTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
        nameLabel.setOpaque(true);

        triColorBar.setBarHeightRatio(0.7);
        triColorBar.setBarWidthRatio(0.9);
        triColorBar.setOpaque(true);
    }

    public IndexDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(IndexDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        if (row == -1) {
            font = headerFont;
        } else if (column == 0) {
            font = wordsFont;
        } else {
            font = numberFont;
        }

        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
            ratio = t.getRatio();
            xratio = t.getXratio();
            yratio = t.getYratio();
        }

        /* set alignment */
        switch (column) {
        case 0:
            this.setHorizontalAlignment(SwingConstants.LEFT);
            break;
        case 1:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 2:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 3:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 4:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 5:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 6:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 7:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        case 8:
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            break;
        }

        if (row < 0) {
            bgColor = colTitleBgColor;
            fgColor = (column == 0) ? textColor : colTitleTextColor;

            this.setIcon(null);
            this.setIconTextGap(0);
            this.setHorizontalTextPosition(SwingConstants.LEFT);
        } else {
            if (row % 2 == 0) {
                bgColor = evenRowBgColor;
                fgColor = textColor;
            } else {
                bgColor = oddRowBgColor;
                fgColor = textColor;
            }

            /* set special row back ground color */
            {
                IndexInfo info = dataAccess.getData(row);
                if ((info != null) && (info.getLevel().equalsIgnoreCase("0"))) {
                    bgColor = typeHeaderBGColor;
                    fgColor = typeHeaderFgColor;
                }
            }

            if (column == 0) {
                IndexInfo info = dataAccess.getData(row);
                // Edit by Stephen
                if (info == null && row != -1 && row + 1 == ((IQTable) table).getModel().getRowCount()
                        && "Global".equals(getMarketIndexType())) {
                    imageLabel.setBackground(new Color(239, 239, 231));
                    font = new Font(font.getName(), Font.PLAIN, font.getSize());
                    Font remarkSmallFont = new Font(font.getName(), Font.PLAIN, (int) (font.getSize() * 0.95));
                    this.setBackground(bgColor);
                    this.setFont(remarkSmallFont);
                    this.setText("  " + ResManager.getText("MktOverviewScreen.GlobalIndexNote"));
                    this.setIcon(null);
                    return this;
                }

                if (info != null) {
                    if (dataAccess.getLinkableIndexCodeList().contains(info.getCode())) {
                        fgColor = highlightTextColor;
                    }

                    if (info.getLevel().equalsIgnoreCase("0")) {
                        font = new Font(font.getName(), Font.BOLD, font.getSize());
                    }

                    if (info.getLevel().equalsIgnoreCase("2")) {
                        String text = (String) value;
                        nameLabel.setBackground(bgColor);
                        nameTextLabel.setFont(font);

                        int width = (int) Math.rint(table.getRowHeight() * levelImage.getIconWidth() / 25d);
                        int height = (int) Math.rint(table.getRowHeight() * levelImage.getIconHeight() / 25d);
                        if (width == 0)
                            width = 1;
                        // tempLevelImage.setImage(levelImage.getImage().getScaledInstance(width, height,
                        // Image.SCALE_DEFAULT));
                        tempLevelImage.setImage(levelImage.getImage());
                        nameTextLabel.setForeground(fgColor);
                        nameImageLabel.setIcon(tempLevelImage);
                        nameTextLabel.setText(text);
                        nameTextLabel.setFont(font);
                        return nameLabel;
                    }
                }
            } else if (column == 1) {
                String text = (String) value;
                imageLabel.setBackground(bgColor);
                textLabel.setFont(font);

                IndexInfo info = dataAccess.getData(row);
                if (info != null) {
                    int width = (int) Math.rint(table.getRowHeight() * upImage.getIconWidth() / 25d);
                    int height = (int) Math.rint(table.getRowHeight() * upImage.getIconHeight() / 25d);
                    if (Util.todouble(info.getPerChg()) > 0) {
                        image.setImage(upImage.getImage().getScaledInstance(width, height, Image.SCALE_DEFAULT));
                        textLabel.setForeground(upFgColor);
                        arrowLabel.setIcon(image);
                    } else if (Util.todouble(info.getPerChg()) < 0) {
                        image.setImage(downImage.getImage().getScaledInstance(width, height, Image.SCALE_DEFAULT));
                        textLabel.setForeground(downFgColor);
                        arrowLabel.setIcon(image);
                    } else {
                        arrowLabel.setIcon(null);
                        textLabel.setForeground(textColor);
                    }
                    textLabel.setText(text);
                    textLabel.setFont(font);
                } else {
                    arrowLabel.setIcon(null);
                    textLabel.setText("");
                }
                return imageLabel;
            } else if ((column == 8) && (value instanceof PriceUDStruct)) {
                PriceUDStruct struct = (PriceUDStruct) value;
                triColorBar.setPriceUDStruct(struct);
                triColorBar.setRatio(ratio);
                triColorBar.setXratio(xratio);
                triColorBar.setYratio(yratio);
                triColorBar.setBackground(bgColor);

                return triColorBar;
            }
        }
        String text = (String) value;
        this.setBackground(bgColor);
        this.setForeground(fgColor);
        this.setFont(font);
        this.setText(text);
        this.setIcon(null);
        return this;
    }

    public void setFonts(Font headerFont, Font wordsFont, Font numberFont, Font barFont) {
        this.headerFont = headerFont;
        this.wordsFont = wordsFont;
        this.numberFont = numberFont;
        this.barFont = barFont;
        triColorBar.setBaseFont(barFont);
    }

    public void setColors(Color evenRowBgColor, Color oddRowBgColor, Color colTitleBgColor, Color colTitleTextColor,
            Color textColor, Color typeHeaderBGColor, Color typeHeaderFgColor, Color highlightTextColor,
            Color upFgColor, Color downFgColor) {
        this.evenRowBgColor = evenRowBgColor;
        this.oddRowBgColor = oddRowBgColor;
        this.colTitleBgColor = colTitleBgColor;
        this.colTitleTextColor = colTitleTextColor;
        this.textColor = textColor;
        this.typeHeaderBGColor = typeHeaderBGColor;
        this.typeHeaderFgColor = typeHeaderFgColor;
        this.highlightTextColor = highlightTextColor;
        this.upFgColor = upFgColor;
        this.downFgColor = downFgColor;
        triColorBar.setColor();

        upImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
        downImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);
        levelImage = ResManager.getIcon(StaticConst.ICON_LINK_ARROW_04);
    }

    public void setMarketIndexType(String inMarketIndexType) {
        marketIndexType = inMarketIndexType;
    }

    public String getMarketIndexType() {
        return marketIndexType;
    }
}
