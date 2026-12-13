package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.ImageIcon;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.ChartLabel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQLabel4FontFactor;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;

public class ExNominalLabel extends ChartLabel implements Refreshable {
    private IQLabel imageLabel = new IQLabel();
    private IQLabel nominalValueLabel = new IQLabel();
    private Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
    private Double nominal;
    private Double change;
    private boolean isUpLimit = false;
    private boolean isDownLimit = false;

    private TableLayout layout;
    // private double columnSize_UpDown[] = new double[] { 0.2, TableLayout.FILL };
    private double columnSize_UpDown[] = new double[] { 0.15, TableLayout.FILL };
    private double columnSize_Unchange[] = new double[] { 0, TableLayout.FILL };

    private ImageIcon upImage;
    private ImageIcon downImage;
    private ImageIcon upLimitImage;
    private ImageIcon downLimitImage;
    private ImageIcon baseImage;
    private ImageIcon upDownIcon = new ImageIcon();

    private Color unchangeFgColor;
    private Color upFgColor;
    private Color downFgColor;
    private Color normalBgColor;
    // private Color unHighlightFgColor;
    private boolean isHighlight = false;
    private final int flashInterval = 2000;// 2 second to flash

    ActionListener timerAction = new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            // System.err.println("normalBgColor=" + normalBgColor + "  ... timer is stopped....");
            nominalValueLabel.setBackground(normalBgColor);
            // nominalValueLabel.setForeground(unHighlightFgColor);
            // nominalValueLabel.setBorder(emptyBorder);
            timer.stop();
        }
    };

    Timer timer = new Timer(flashInterval, timerAction);

    // private Border emptyBorder = null;//BorderFactory.createEmptyBorder(1, 1,
    // 1, 1);
    // private Border highlightBorder = null;//
    // BorderFactory.createLineBorder(Color.BLUE, 1);
    Color highlightBgColor = null;
    Color highlightBorderColor = null;

    public ExNominalLabel() {
        this(false);
    }

    private boolean isAppliedNewColorStyle = false;
    private boolean isShownImageLabel = true;

    public void setImageLabelStyle(int nominalChgColor) {
        isShownImageLabel = true;
        if (nominalChgColor == 1) {
            isShownImageLabel = false;
        } else {
            isShownImageLabel = true;
        }
        this.removeAll();
        if (isShownImageLabel) {
            double[][] size = { { 0.15, TableLayout.FILL }, { TableLayout.FILL } };
            this.setLayout(new TableLayout(size));
            this.add(imageLabel, "0,0");
            this.add(nominalValueLabel, "1,0");
        } else {
            double[][] size = { { TableLayout.FILL }, { TableLayout.FILL } };
            this.setLayout(new TableLayout(size));
            this.add(nominalValueLabel, "0,0");
        }
        this.repaint();
    }

    public void setAppliedNewColorStyle(boolean isAppliedNewColorStyle) {
        this.isAppliedNewColorStyle = isAppliedNewColorStyle;
    }

    public ExNominalLabel(boolean isHighlight, boolean isAutoFontFactor) {
        if (isAutoFontFactor) {
            imageLabel = new IQLabel4FontFactor();
            nominalValueLabel = new IQLabel4FontFactor();
        }

        this.isHighlight = isHighlight;
        nominalValueLabel.setOpaque(true);
        // this.setUpImage("resource/images/Up_new.gif");
        // this.setDownImage("resource/images/Down_new.gif");
        // this.setUpLimitImage("resource/images/UpLimit_new.gif");
        // this.setDownLimitImage("resource/images/DownLimit_new.gif");
        upImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
        downImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);
        upLimitImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP_LIMIT);
        downLimitImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN_LIMIT);
        imageLabel.setHorizontalAlignment(SwingConstants.LEFT);
        imageLabel.setIcon(upDownIcon);

        layout = new TableLayout(new double[][] { columnSize_UpDown, { TableLayout.FILL } });
        this.setLayout(layout);
        this.add(imageLabel, "0,0");
        this.add(nominalValueLabel, "1,0");

        // this.emptyBorder = BorderFactory.createEmptyBorder(1, 1, 1, 1);
        this.highlightBgColor = ResManager.getColor("UI.HightLightBgColor");
        this.highlightBorderColor = ResManager.getColor("UI.HightLightBorderColor");
        // this.highlightBorder = BorderFactory.createLineBorder(highlightBorderColor, 1);
    }

    public ExNominalLabel(boolean isHighlight) {
        this(isHighlight, false);
    }

    public void clearData() {
        nominalValueLabel.setText("");
        nominalValueLabel.setForeground(unchangeFgColor);
        nominalValueLabel.setBackground(normalBgColor);
        nominal = null;
        this.isUpLimit = false;
        this.isDownLimit = false;
        this.setChange(null);
    }

    public void refresh(String fieldID, Object value, boolean isSnapshot) {
        if (value != null) {
            nominal = (Double) value;
            String text = formatter.format(value);

            this.isHighlight = ResManager.isUpdateIndicate();

            if (isHighlight && !isSnapshot) {
                nominalValueLabel.setBackground(this.highlightBgColor);
                if (timer.isRunning()) {
                    timer.stop();
                    timer.start();
                } else {
                    timer.start();
                }
            }

            nominalValueLabel.setText(text);
        }
    }

    public void refresh(String fieldID, Object value) {
        refresh(fieldID, value, true);
    }

    public void setUpDownLimit(boolean isUpLimit, boolean isDownLimit) {
        // System.out.println("change = " + change + ", isUpLimit = " + isUpLimit + ", isDownLimit = " + isDownLimit);

        this.isUpLimit = isUpLimit;
        this.isDownLimit = isDownLimit;
        if (change != null) {
            if (change > 0) {
                baseImage = isUpLimit ? upLimitImage : upImage;
            } else if (change < 0) {
                baseImage = isDownLimit ? downLimitImage : downImage;
            }

            setRatio(getRatio());
            imageLabel.setIcon(upDownIcon);
            imageLabel.repaint();
        }
    }

    public void setChange(Double change) {
        // System.out.println("change = " + change + ", isUpLimit = " + isUpLimit + ", isDownLimit = " + isDownLimit);

        this.change = change;
        if (change != null) {
            boolean isUpDown = true;
            Color fgColor = null;
            if (change > 0) {
                fgColor = upFgColor;
                baseImage = isUpLimit ? upLimitImage : upImage;
            } else if (change < 0) {
                fgColor = downFgColor;
                baseImage = isDownLimit ? downLimitImage : downImage;
            } else {
                fgColor = unchangeFgColor;
                isUpDown = false;
            }
            if (this.isAppliedNewColorStyle) {
                fgColor = unchangeFgColor;
            }
            if (fgColor != null) {
                nominalValueLabel.setForeground(fgColor);
            }

            if (isUpDown) {
                layout.setColumn(columnSize_UpDown);
                imageLabel.setIcon(upDownIcon);
            } else {
                layout.setColumn(columnSize_Unchange);
                imageLabel.setIcon(null);
            }
        } else {
            layout.setColumn(columnSize_Unchange);
            imageLabel.setIcon(null);
        }
    }

    public Double getChange() {
        return change;
    }

    public IQLabel getNominalValueLabel() {
        return nominalValueLabel;
    }

    // public void setNominalValueLabel(IQLabel nominalValueLabel) {
    // this.nominalValueLabel = nominalValueLabel;
    // }

    // ActionListener timerAction = new ActionListener() {
    // public void actionPerformed(ActionEvent e) {
    // nominalValueLabel.setBackground(normalBgColor);
    // // nominalValueLabel.setForeground(unHighlightFgColor);
    // // nominalValueLabel.setBorder(emptyBorder);
    // timer.stop();
    // }
    // };
    // Timer timer = new Timer(10000, timerAction);

    public void setRatio(double ratio) {
        super.setRatio(ratio);
        if (baseImage != null) {
            upDownIcon.setImage(baseImage.getImage()
                    .getScaledInstance(Math.max((int) (baseImage.getIconWidth() * ratio), 1),
                                       Math.max((int) (baseImage.getIconHeight() * ratio), 1), Image.SCALE_DEFAULT));
        }
    }

    public void setColor() {
        upImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
        downImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);
        upLimitImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP_LIMIT);
        downLimitImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN_LIMIT);

        upFgColor = ResManager.getColor(StaticConst.COLOR_UP);
        downFgColor = ResManager.getColor(StaticConst.COLOR_DOWN);
        unchangeFgColor = ResManager.getColor("TextColor");
        normalBgColor = ResManager.getColor("ValueBGColor");

        if (change == null || change == 0) {
            nominalValueLabel.setForeground(unchangeFgColor);
        } else if (change < 0) {
            nominalValueLabel.setForeground(downFgColor);
        } else {
            nominalValueLabel.setForeground(upFgColor);
        }
        if (this.isAppliedNewColorStyle) {
            nominalValueLabel.setForeground(unchangeFgColor);
        }
        nominalValueLabel.setBackground(normalBgColor);

        this.highlightBgColor = ResManager.getColor("UI.HightLightBgColor");
        this.highlightBorderColor = ResManager.getColor("UI.HightLightBorderColor");
        // this.highlightBorder = BorderFactory.createLineBorder(highlightBorderColor, 1);

        this.repaint();
    }

    public void setUpImage(String imagePath) {
        upImage = new ImageIcon(this.getClass().getClassLoader().getResource(imagePath));
    }

    public void setDownImage(String imagePath) {
        downImage = new ImageIcon(this.getClass().getClassLoader().getResource(imagePath));
    }

    public void setUpLimitImage(String imagePath) {
        upLimitImage = new ImageIcon(this.getClass().getClassLoader().getResource(imagePath));
    }

    public void setDownLimitImage(String imagePath) {
        downLimitImage = new ImageIcon(this.getClass().getClassLoader().getResource(imagePath));
    }

    public void setNominalHorizontalAlignment(int alignment) {
        nominalValueLabel.setHorizontalAlignment(alignment);
    }

    public void setBaseFont(Font baseFont) {
        nominalValueLabel.setBaseFont(baseFont);
    }

    public void setUpImage(ImageIcon upImage) {
        this.upImage = upImage;
    }

    public ImageIcon getDownImage() {
        return downImage;
    }

    public void setDownImage(ImageIcon downImage) {
        this.downImage = downImage;
    }

    public ImageIcon getBaseImage() {
        return baseImage;
    }

    public void setBaseImage(ImageIcon baseImage) {
        this.baseImage = baseImage;
    }

    public void setFormatter(Formatter formatter) {
        this.formatter = formatter;
    }

    public boolean isHighlight() {
        return isHighlight;
    }

    public void setHighlight(boolean isHighlight) {
        this.isHighlight = isHighlight;
    }

    public void setUpLimit(boolean isUpLimit) {
        this.isUpLimit = isUpLimit;
    }

    public void setDownLimit(boolean isDownLimit) {
        this.isDownLimit = isDownLimit;
    }
}
