package com.etnet.ui.mainwindowbar.indexbar;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;

import javax.swing.ImageIcon;
import javax.swing.SwingConstants;

import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.ChartLabel;
import com.etnet.ui.componets.IQLabel;

public class NominalLabel extends ChartLabel {

    Font baseNumberFont = new Font("Arial", Font.BOLD, 13);
    Font font;

    // URL upImageURL = this.getClass().getClassLoader().getResource("resource/images/ArrowUp.gif");
    // URL downImageURL = this.getClass().getClassLoader().getResource("resource/images/ArrowDn.gif");
    ImageIcon upImage;
    ImageIcon downImage;
    ImageIcon baseImage;
    ImageIcon image = new ImageIcon();

    // IQLabel imageLabel = new IQLabel();
    IQLabel imageNominalLabel = new IQLabel();

    private boolean isAppliedNewColorStyle = false;

    String nominalStr;
    // IQLabel nominalLabel = new IQLabel();

    Double change;

    public void setAppliedNewColorStyle(boolean isAppliedNewColorStyle) {
        this.isAppliedNewColorStyle = isAppliedNewColorStyle;
    }

    public NominalLabel() {
        // this.setUpImage("resource/images/ArrowUp.gif");
        // this.setDownImage("resource/images/ArrowDn.gif");
        upImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP_02);
        downImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN_02);
        // double[][] size = { { 0.15, 0.85 }, { TableLayout.FILL } };
        double[][] size = { { TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        // this.add(imageLabel, "0,0");
        // this.add(nominalLabel, "1,0");
        this.add(imageNominalLabel, "0,0");
        imageNominalLabel.setIcon(image);
        imageNominalLabel.setHorizontalAlignment(SwingConstants.LEFT);
    }

    public void setUpImage(String imagePath) {
        upImage = new ImageIcon(this.getClass().getClassLoader().getResource(imagePath));
    }

    public void setDownImage(String imagePath) {
        downImage = new ImageIcon(this.getClass().getClassLoader().getResource(imagePath));
    }

    public void setNominalHorizontalAlignment(int alignment) {
        imageNominalLabel.setHorizontalAlignment(alignment);
    }

    public void clear() {
        this.setNominalStr(null);
        this.setChange(null);
    }

    public String getNominalStr() {
        return nominalStr;
    }

    public void setNominalStr(String nominalStr) {
        this.nominalStr = nominalStr;
        // nominalStr = getNominalStrFormat(nominalStr);
        // nominalLabel.setText(nominalStr);
        imageNominalLabel.setText(nominalStr);
    }

    public void setNominalStrFormat(String nominalStr) {
        this.nominalStr = nominalStr;
        nominalStr = getNominalStrFormat(nominalStr);
        // nominalLabel.setText(nominalStr);
        imageNominalLabel.setText(nominalStr);
    }

    double ratio = 1.0;

    public void setRatio(double ratio) {
        this.ratio = ratio;
        super.setRatio(ratio);
        int fontSize = (int) Math.rint(baseNumberFont.getSize() * this.getRatio());
        font = new Font(baseNumberFont.getName(), baseNumberFont.getStyle(), fontSize);
        this.setFont(font);
        if (baseImage != null)
            image.setImage(baseImage.getImage()
                    .getScaledInstance(Math.max((int) (baseImage.getIconWidth() * ratio), 1),
                                       Math.max((int) (baseImage.getIconHeight() * ratio), 1), Image.SCALE_DEFAULT));
    }

    public void setChange(Double change) {
        this.change = change;
        if (change != null && change != 0.0) {
            if (change > 0) {
                // nominalLabel.setForeground(redColor);
                imageNominalLabel.setForeground(redColor);
                if (this.isAppliedNewColorStyle) {
                    // nominalLabel.setForeground(whiteColor);
                    imageNominalLabel.setForeground(whiteColor);
                }
                baseImage = upImage;
                setRatio(ratio); // added by stephen
                imageNominalLabel.setIcon(image);
                return;
            } else if (change < 0) {
                // nominalLabel.setForeground(greenColor);
                imageNominalLabel.setForeground(greenColor);
                if (this.isAppliedNewColorStyle) {
                    // nominalLabel.setForeground(whiteColor);
                    imageNominalLabel.setForeground(whiteColor);
                }
                baseImage = downImage;
                setRatio(ratio); // added by stephen
                imageNominalLabel.setIcon(image);
                return;
            }
        } else {
            // nominalLabel.setForeground(whiteColor);
            imageNominalLabel.setForeground(whiteColor);
        }

        imageNominalLabel.setIcon(null);
        return;
    }

    public Double getChange() {
        return change;
    }

    private Color whiteColor;
    private Color redColor;
    private Color greenColor;

    public void setColor() {
        whiteColor = ResManager.getColor("NewsBarScreen.PriceTickerFgColor");
        // redColor = ResManager.getColor("Price_Up_Value");
        // greenColor = ResManager.getColor("Price_Down_Value");
        redColor = ResManager.getColor(StaticConst.COLOR_UP_SHARP);
        greenColor = ResManager.getColor(StaticConst.COLOR_DOWN_SHARP);
        // if (change == null || change == 0)
        // nominalLabel.setForeground(whiteColor);
        // else if (change < 0) {
        // nominalLabel.setForeground(greenColor);
        // } else {
        // nominalLabel.setForeground(redColor);
        // }

        upImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP_02);
        downImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN_02);
        setRatio(this.ratio);
        setChange(this.change);
    }

    public Font getBaseFont() {
        return baseNumberFont;
    }

    public void setBaseFont(Font baseNumberFont) {
        this.baseNumberFont = baseNumberFont;
    }

    public Color getGreenColor() {
        return greenColor;
    }

    public void setGreenColor(Color greenColor) {
        this.greenColor = greenColor;
    }

    public Color getRedColor() {
        return redColor;
    }

    public void setRedColor(Color redColor) {
        this.redColor = redColor;
    }

    public Color getWhiteColor() {
        return whiteColor;
    }

    public void setWhiteColor(Color whiteColor) {
        this.whiteColor = whiteColor;
    }

    public ImageIcon getUpImage() {
        return upImage;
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

    // public IQLabel getNominalLabel() {
    // return nominalLabel;
    // }

    // public void setNominalLabel(IQLabel nominalLabel) {
    // this.nominalLabel = nominalLabel;
    // }

    public IQLabel getImageNominalLabel() {
        return imageNominalLabel;
    }

    public void setImageNominalLabel(IQLabel imageNominalLabel) {
        this.imageNominalLabel = imageNominalLabel;
    }

    public String getNominalStrFormat(String nominalStr) {
        String value = null;
        if (nominalStr != null && !nominalStr.equals("")) {
            int length = nominalStr.length();
            StringBuffer strTemp = new StringBuffer();
            int index = nominalStr.indexOf(",");
            if (index != -1) {
                strTemp.append(nominalStr.substring(0, index)).append(nominalStr.substring(index + 1, length));
                nominalStr = getNominalStrFormat(strTemp.toString());
            }
            value = nominalStr;
        }
        return value;
    }

}
