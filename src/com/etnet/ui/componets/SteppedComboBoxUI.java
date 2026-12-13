package com.etnet.ui.componets;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.Rectangle;

import javax.swing.JButton;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.plaf.metal.MetalComboBoxButton;
import javax.swing.plaf.metal.MetalComboBoxUI;

/**
 * <p>
 * Title: Internet Quotation (IQ)
 * </p>
 * <p>
 * Description: IQ is an applet that run on IE browser.<BR>
 * <p>
 * Copyright: Copyright (c) 2003<BR>
 * </p>
 * <p>
 * Company: ETNet Network Limited<BR>
 * </p>
 * 
 * @author unascribed
 * @since June 2003
 */

public class SteppedComboBoxUI extends MetalComboBoxUI {
    MetalComboBoxButton button = null;
    protected BasicComboPopup popup;
    
    public BasicComboPopup getPopup() {
        return popup;
    }

    private JExtendedComboBoxIcon icon = null;

    int width = 0;

    int height = 0;

    Color listBorderColor = null;

    boolean iconVisible = true;
    boolean isLeft = true;

    public SteppedComboBoxUI() {
        this(true, false, 0, 0);
    }

    public SteppedComboBoxUI(boolean iconVisible, boolean isLeft, int width, int height) {
        this.iconVisible = iconVisible;
        this.width = width;
        this.height = height;
        this.isLeft = isLeft;
    }

    public void setListBorderColor(Color color) {
        listBorderColor = color;
    }

    public void setPopupLeftAlign(boolean isLeft) {
        this.isLeft = isLeft;
    }

    protected JButton createArrowButton() {
        icon = new JExtendedComboBoxIcon(iconVisible, width, height);
        button = new MetalComboBoxButton(comboBox, icon, comboBox.isEditable(), currentValuePane, listBox);
        button.setMargin(new Insets(0, 0, 0, 0));
        button.setIconOnly(true);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setHorizontalTextPosition(SwingConstants.LEADING);
        return button;
    }

    public JButton getClickButton() {
        return button;
    }

    public void setColor(Color ableColor, Color disableColor) {
        if (icon != null)
            icon.setColor(ableColor, disableColor);
    }

    protected ComboPopup createPopup() {
        popup = new BasicComboPopup(comboBox) {
            public void show() {
                Dimension popupSize = ((SteppedComboBox) comboBox).getPopupSize();
                popupSize.setSize(popupSize.width, getPopupHeightForRowCount(comboBox.getMaximumRowCount()));
                Rectangle popupBounds = computePopupBounds(0, comboBox.getBounds().height, popupSize.width,
                                                           popupSize.height);
                Dimension size = new Dimension(popupBounds.width + 2, popupBounds.height + 2);
                scroller.setMaximumSize(size);
                scroller.setPreferredSize(size);
                scroller.setMinimumSize(size);
                // scroller.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
                if (listBorderColor != null) {
                    scroller.setBorder(new LineBorder(listBorderColor));
                }
                list.invalidate();
                int selectedIndex = comboBox.getSelectedIndex();
                if (selectedIndex == -1) {
                    list.clearSelection();
                } else {
                    list.setSelectedIndex(selectedIndex);
                }
                list.ensureIndexIsVisible(list.getSelectedIndex());
                setLightWeightPopupEnabled(comboBox.isLightWeightPopupEnabled());
                if (isLeft) {
                    show(comboBox, comboBox.getVisibleRect().x, popupBounds.y - 1);
                } else {
                    show(comboBox, popupBounds.x - popupBounds.width + comboBox.getVisibleRect().width,
                         popupBounds.y - 1);
                }
            }
        };
        popup.getAccessibleContext().setAccessibleParent(comboBox);
        return popup;
    }
};