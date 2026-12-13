package com.etnet.ui.chart;

import java.awt.Color;
import java.awt.GridBagConstraints;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.plaf.metal.MetalComboBoxUI;

import com.etnet.ui.chart.resource.DataModel;

public abstract class BaseJPanel extends JPanel {

    /**
	 * 
	 */
    private static final long serialVersionUID = 1L;

    public abstract void changeText();

    public abstract void setData2Model(DataModel model);

    public abstract void setData2Panel(DataModel model);

    protected static void buildConstraints(GridBagConstraints gbc, int gx, int gy, int gw, int gh, int wx, int wy) {
        gbc.gridx = gx;
        gbc.gridy = gy;
        gbc.gridwidth = gw;
        gbc.gridheight = gh;
        gbc.weightx = wx;
        gbc.weighty = wy;
    }

    protected static JComboBox createComboBox() {
        JComboBox result = new DiffColorComboBox();
        result.setBackground(Color.white);
        return result;
    }

    public static class DiffColorComboBox extends JComboBox {
        private static final long serialVersionUID = 1L;

        ComboPopup popup;

        DiffColorComboBox() {
            setPopupColor(Color.white);
            setUI(new MetalComboBoxUI() {
                protected ComboPopup createPopup() {
                    popup = super.createPopup();
                    return popup;
                }

                public void installUI(JComponent c) {
                    super.installUI(c);
                    this.popup.getList().setBackground(popupColor);
                }
            });
        }

        Color popupColor;

        public Color getPopupColor() {
            return popupColor;
        }

        public void setPopupColor(Color color) {
            popupColor = color;
            if (popup != null) {
                popup.getList().setBackground(color);
            }
        }
    }
}
