package com.etnet.ui.componets;

import java.awt.Insets;
import java.net.URL;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.plaf.metal.MetalComboBoxButton;
import javax.swing.plaf.metal.MetalComboBoxUI;

public class IQMetalComboBoxUI extends MetalComboBoxUI {

    private MetalComboBoxButton buttons;
    private ImageIcon icon;

    public IQMetalComboBoxUI() {
        super();
    }

    protected JButton createArrowButton() {
        URL url = this.getClass().getClassLoader().getResource("resource/images/comboxImage.gif");
        icon = new ImageIcon(url);
        buttons = new MetalComboBoxButton(comboBox, icon, true, currentValuePane, listBox);
        buttons.setMargin(new Insets(0, 0, 0, 0));
        buttons.setRolloverEnabled(false);
        return buttons;
    }

}
