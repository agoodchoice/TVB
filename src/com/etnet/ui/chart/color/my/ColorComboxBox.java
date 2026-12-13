package com.etnet.ui.chart.color.my;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import javax.swing.BorderFactory;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.ListCellRenderer;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.plaf.metal.MetalComboBoxUI;

import com.etnet.ui.chart.color.ZHTColorTextField;

public class ColorComboxBox extends JComboBox {
    /**
	 * 
	 */
    private static final long serialVersionUID = 1L;
    public static final String SELECTEDCOLOR = "selectedcolor";
    public static final String SELECTEDCOLORCHANGE = "selectedcolorchange";

    public ColorComboxBox(final boolean isLine) {

        this.setEditable(false);
        this.setRenderer(new ListCellRenderer() {
            public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
                ZHTColorTextField textField = new ZHTColorTextField();
                textField.setColor(getSelectedColor());
                textField.setLine(isLine);
                return textField;
            }
        });
        this.setPreferredSize(new Dimension(150, 22));
    }

    public ColorComboxBox() {
        this.setEditable(false);
        this.setRenderer(new ListCellRenderer() {
            public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
                ZHTColorTextField textField = new ZHTColorTextField();
                textField.setColor(getSelectedColor());
                return textField;
            }
        });
        this.setPreferredSize(new Dimension(150, 22));
    }

    public void updateUI() {
        this.setUI(new MetalDateComboBoxUI());
    }

    class MetalDateComboBoxUI extends MetalComboBoxUI {
        protected ComboPopup createPopup() {
            return new ColorPopup(comboBox);
        }
    }

    class ColorPopup extends BasicComboPopup {
        /**
		 * 
		 */
        private static final long serialVersionUID = 1L;

        public ColorPopup(JComboBox box) {
            super(box);
            this.setLayout(new BorderLayout());
            this.setBorder(BorderFactory.createEmptyBorder());
            this.setOpaque(true);
        }

        @Override
        protected MouseListener createMouseListener() {
            // TODO Auto-generated method stub
            return new MouseListener() {

                public void mouseReleased(MouseEvent e) {
                    // TODO Auto-generated method stub
                }

                public void mousePressed(MouseEvent e) {
                    // TODO Auto-generated method stub

                    Color selectedColor = JColorChooser.showDialog(null, "Colors", null);
                    if (selectedColor != null) {
                        // Color old = getSelectedColor();
                        ColorComboxBox.this.setSelectedColor(selectedColor);
                        ColorComboxBox.this.repaint();
                        // firePropertyChange(SELECTEDCOLORCHANGE, old, selectedColor);
                    }

                }

                public void mouseExited(MouseEvent e) {
                    // TODO Auto-generated method stub

                }

                public void mouseEntered(MouseEvent e) {
                    // TODO Auto-generated method stub

                }

                public void mouseClicked(MouseEvent e) {
                    // TODO Auto-generated method stub

                }
            };
        }
    }

    public Color getSelectedColor() {
        Object obj = getClientProperty(SELECTEDCOLOR);
        if (obj != null && obj instanceof Color) {
            return (Color) obj;
        } else {
            return null;
        }
    }

    public void setSelectedColor(Color selectedColor) {
        putClientProperty(SELECTEDCOLOR, selectedColor);
    }
}
