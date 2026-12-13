package com.etnet.ui.componets;

import java.awt.Image;

import javax.swing.ImageIcon;

public class ImageLabel extends ChartLabel {
    public ImageLabel() {
        createGUI();
    }

    ImageIcon image = new ImageIcon();
    ImageIcon baseImage;

    public void createGUI() {
        this.setIcon(image);
    }

    public void setRatio(double ratio) {
        super.setRatio(ratio);
        if (baseImage != null) {
            image.setImage(baseImage.getImage()
                    .getScaledInstance(Math.max((int) (baseImage.getIconWidth() * ratio), 1),
                                       Math.max((int) (baseImage.getIconHeight() * ratio), 1), Image.SCALE_DEFAULT));
        }
    }

    public void setImage(String fileName) {
        baseImage = new ImageIcon(this.getClass().getClassLoader().getResource(fileName));
    }

    public void setImage(ImageIcon imageIcon) {
        baseImage = imageIcon;
        this.setRatio(ratio);
        this.setIcon(image);
        this.repaint();
    }

}
