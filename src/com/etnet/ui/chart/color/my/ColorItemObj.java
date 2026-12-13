package com.etnet.ui.chart.color.my;

import java.awt.Color;

import javax.swing.ImageIcon;

public class ColorItemObj {
    private String name;
    private Color color;
    private ImageIcon icon;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public ImageIcon getIcon() {
        return icon;
    }

    public void setIcon(ImageIcon icon) {
        this.icon = icon;
    }

    public ColorItemObj(String name, ImageIcon icon, Color color) {
        this.name = name;
        this.icon = icon;
        this.color = color;
    }
}
