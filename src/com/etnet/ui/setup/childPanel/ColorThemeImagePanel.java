package com.etnet.ui.setup.childPanel;

import info.clearthought.layout.TableLayout;

import java.awt.Color;

import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;

import com.etnet.ui.ResManager;
import com.etnet.ui.componets.DottedLineBorder;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.ImageLabel;

@SuppressWarnings("serial")
public class ColorThemeImagePanel extends JPanel {
    // IQPanel newsSetPanel = new IQPanel();
    // ChartLabel contrastPanel = new ChartLabel();
    public ColorThemeImagePanel() {
        createGUI();
        setFont();
        setColor();
    }

    double width = 210;
    double height = 146;
    IQLabel titleLabel = new IQLabel();
    ImageLabel imageLabel = new ImageLabel();

    public void createGUI() {
        double[][] size = { { 10 / width, 190 / width, 10 / width },
                { 8 / height, 100 / height, 4 / height, 25 / height, 8 / height } };
        this.setLayout(new TableLayout(size));
        this.setOpaque(false);
        this.add(imageLabel, "1,1");
        this.add(titleLabel, "1,3");

        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
    }

    public void setImageURI(String imageURI) {
        imageLabel.setImage(imageURI);
    }

    public void setImageIcon(ImageIcon imageIcon) {
        imageLabel.setImage(imageIcon);
    }

    public void setTitle(String title) {
        titleLabel.setText(title);
    }

    Border border;

    boolean isSelected = false;

    public void setSelected(boolean isSelected) {
        if (isSelected) {
            // this.setBorder(border);
            this.setBackground(highLightColor);
            titleLabel.setForeground(askColor);
        } else {
            // this.setBorder(null);
            this.setBackground(bgColor);
            titleLabel.setForeground(bidColor);
        }
    }

    public void setFont() {
        titleLabel.setBaseFont(ResManager.getFont("TitleBarBigFont"));
    }

    Color bidColor;
    Color askColor;
    Color bgColor;
    Color highLightColor;

    public void setColor() {
        bidColor = ResManager.getColor("SetupScreen.UnselectedItemFgColor");
        askColor = ResManager.getColor("SetupScreen.SelectedItemFgColor");
        Color borderColor = ResManager.getColor("Text");
        border = new DottedLineBorder(borderColor);
        // bgColor = ResManager.getColor("Background_colour");
        // highLightColor = ResManager.getColor("setup.highlightColor");
        bgColor = ResManager.getColor("SetupScreen.SetupBG");
        // highLightColor = ResManager.getColor("SetupScreen.SelectionButton");
        highLightColor = ResManager.getColor("SetupScreen.SelectedTabsBGColor");
        this.setBackground(bgColor);
        setSelected(isSelected);
    }

    public void setColor(boolean isSelected) {
        bidColor = ResManager.getColor("SetupScreen.UnselectedItemFgColor");
        askColor = ResManager.getColor("SetupScreen.SelectedItemFgColor");
        Color borderColor = ResManager.getColor("Text");
        border = new DottedLineBorder(borderColor);
        // bgColor = ResManager.getColor("Background_colour");
        // highLightColor = ResManager.getColor("setup.highlightColor");
        bgColor = ResManager.getColor("SetupScreen.SetupBG");
        // highLightColor = ResManager.getColor("SetupScreen.SelectionButton");
        highLightColor = ResManager.getColor("SetupScreen.SelectedTabsBGColor");
        this.setBackground(bgColor);
        setSelected(isSelected);
    }
}
