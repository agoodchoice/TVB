package com.etnet.ui.chart.drawtools;


import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;
import java.awt.geom.Rectangle2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.plaf.metal.MetalComboBoxUI;

import com.etnet.ui.ResManager;
//import com.etnet.chart.util.ChartResourceHandler;
//import com.etnet.chart.util.ScaleTool;
//import com.etnet.chart.util.ScaleTool.Info;
//import com.etnet.common.LangType;
import com.etnet.utilities.SwingUtil;

import info.clearthought.layout.TableLayout;

/**
 * @author Rocky date 2023.01.10
 * copy it form HV to IQ6 at 2023.01.10. 
 */

public class EtnetColorPickerBox_Multi extends JComboBox {
    private static final long serialVersionUID = 1346362611456553866L;
    public static final String SELECTEDCOLOR = "selectedcolor";
    public static final String DEFAULTCOLOR = "defaultcolor";
    private static String colorRGB = null;
    private boolean showWithRGB = true;
    private int colorWidth = 50;
    private boolean arrowBtnVisible;
    private boolean isShowAlpha = false;
    private double monitorRatio = 1.0;

    public boolean isShowAlpha() {
        return this.isShowAlpha;
    }
    
    public static EtnetColorPickerBox_Multi createColorPicker_Multi(boolean hasArrow, boolean isAlpha) {
        EtnetColorPickerBox_Multi result = new EtnetColorPickerBox_Multi(isAlpha);
        result.setArrowBtnVisible(hasArrow);
        return result;
    }
    
    public static EtnetColorPickerBox_Multi createColorPicker(Color c, Color defult, boolean isAlpha) {
        EtnetColorPickerBox_Multi rs = EtnetColorPickerBox_Multi.createColorPicker_Multi(true, isAlpha);
        rs.setSelectedColor(c);
        rs.setDefaultColor(defult);
        // rs.addPropertyChangeListener(EtnetColorPickerBox.SELECTEDCOLOR, styleChangeListener);
        // rs.addPropertyChangeListener(EtnetColorPickerBox.SELECTEDCOLOR, styleChangeListener);
        return rs;
    }

    public void setShowAlpha(boolean isShowAlpha) {
        this.isShowAlpha = isShowAlpha;
    }

    public EtnetColorPickerBox_Multi(boolean isShowAlpha) {
        this();
        this.isShowAlpha = isShowAlpha;
    }

    public EtnetColorPickerBox_Multi() {
        setArrowBtnVisible(true);
        this.setEditable(false);
        this.setRenderer(new ListCellRenderer() {
            ColorTextField textField = new ColorTextField();

            public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
                textField.setColor(getSelectedColor());
                return textField;
            }
        });
    }

    public boolean isArrowBtnVisible() {
        return arrowBtnVisible;
    }

    public void setArrowBtnVisible(boolean arrowBtnVisible) {
        if (this.arrowBtnVisible != arrowBtnVisible) {
            this.arrowBtnVisible = arrowBtnVisible;
            this.getInsets().set(0, 0, 0, 0);
            updateUI();
        }
    }

    public EtnetColorPickerBox_Multi(int colorWidth) {
        this();
        setColorWidth(colorWidth);
    }

    public void updateUI() {
        this.setUI(new MetalDateComboBoxUI());
    }

    public void setMonitorRatio(double monitorRatio) {
        this.monitorRatio = monitorRatio;
    }

    public void trySuitMonitorRatio() {
//        Info info = ScaleTool.getRootInfo(this);
//        if (info != null) {
//            setMonitorRatio(info.ratio);
//        }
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

    public Color getDefaultColor() {
        Object obj = getClientProperty(DEFAULTCOLOR);
        if (obj != null && obj instanceof Color) {
            return (Color) obj;
        } else {
            return null;
        }
    }

    public void setDefaultColor(Color color) {

        putClientProperty(DEFAULTCOLOR, color);
        // this.defaultColor = color;
    }

    // end of EtnetColorPickerBox_Multi

    class MetalDateComboBoxUI extends MetalComboBoxUI {
        protected ComboPopup createPopup() {
            return new ColorPopup(comboBox);
        }

        protected void installComponents() {
            if (isArrowBtnVisible()) {
                super.installComponents();
            } else {
                if (comboBox.isEditable()) {
                    addEditor();
                }

                comboBox.add(currentValuePane);
            }
        }

        protected Rectangle rectangleForCurrentValue() {
            Rectangle result = super.rectangleForCurrentValue();
            if (isArrowBtnVisible()) {
                return result;
            } else {
                result.width = result.width + result.height;
                return result;
            }
        }
    }

    class ColorPopup extends BasicComboPopup implements PropertyChangeListener {
        private EtnetColorPickerComp picker;

        // public void setVisiable(boolean isVisible) {
        // super.setVisible(b);
        // }

        public ColorPopup(JComboBox box) {
            super(box);
            picker = new EtnetColorPickerComp();
            picker.addPropertyChangeListener(this);
            this.setLayout(new BorderLayout());
            this.add(picker, BorderLayout.CENTER);
            this.setBorder(BorderFactory.createEmptyBorder());
        }

        public void propertyChange(PropertyChangeEvent evt) {

            if (evt.getPropertyName() == EtnetColorPickerComp.SELECTEDCOLORCHANGE) {
                if (!picker.isShowAlpha) {
                    comboBox.setPopupVisible(false);
                }
                // comboBox.setVisible(false);
                Color pickColor = picker.getSelectedColor();

                comboBox.putClientProperty(SELECTEDCOLOR, picker.getSelectedColor());
                comboBox.invalidate();
                comboBox.repaint();
            }

        }

        public void show() {

            ((EtnetColorPickerBox_Multi) comboBox).trySuitMonitorRatio();

            Color clr = (Color) comboBox.getClientProperty(DEFAULTCOLOR);
            picker.setDefaultColor(clr);

            Color initColor = (Color) comboBox.getClientProperty(SELECTEDCOLOR);

            picker.setAlphaValue(initColor);
            picker.dolayout();

            reset();
            picker.setText();
            picker.setFont();
            super.show();
        }

        private void reset() {
            picker.reset();
        }
    }

    class EtnetColorPickerComp extends JComponent {
        public static final String SELECTEDCOLORCHANGE = "selectedcolorchange";
        public static final String OVERCOLORCHANGE = "overcolorchange";

        private EtnetColorPanelComp colorPanel = new EtnetColorPanelComp();
        private ColorTextField colorField = new ColorTextField();
        private Color selectedColor = null;
        private Color defaultColor = null;
        private JButton defaultColorBtn;
        private JSlider slider = new JSlider(JSlider.HORIZONTAL, 0, 255, 0); // max = 255
        private JPanel sliderPanel = new JPanel();
        private JLabel slideValueLabel = new JLabel("0%");
        private JLabel slideNameLabel = new JLabel("Transparent");
        private boolean isShowAlpha = false;

        // public void setShowAlpha(boolean isShowAlpha) {
        // this.isShowAlpha =isShowAlpha;
        // }

        public EtnetColorPickerComp() {
            initGUI();
            installListener();
        }

        public void setAlphaValue(Color defaultColor) {
            if (defaultColor != null) {
                int alpha = defaultColor.getAlpha();
                slider.setValue(255 - alpha);
            }
        }

        // null or -1, means do not need this component.
        public void setDefaultColor(Color defaultColor) {
            this.defaultColor = defaultColor;
            this.isShowAlpha = false;
            this.isShowAlpha = isShowAlpha();
        }

        private void initGUI() {
            // this.setLayout(new BorderLayout());
            // this.add(colorPanel, BorderLayout.CENTER);
            // ----------------
            sliderPanel.setLayout(new TableLayout(new double[][] {
                    { 5, TableLayout.PREFERRED, 5, TableLayout.FILL, TableLayout.FILL, 5, TableLayout.FILL, 1 },
                    { 1, TableLayout.FILL, 1 } }));
            sliderPanel.add(slideNameLabel, "1, 1, r, c");
            sliderPanel.add(slider, "3, 1, 4, 1, c, c");
            sliderPanel.add(slideValueLabel, "6, 1, l, c");

            slider.addChangeListener(new ChangeListener() {
               
                public void stateChanged(ChangeEvent e) {
                    // TODO Auto-generated method stub
                    int precent = (int) ((slider.getValue()) * 100 / 255);
                    slideValueLabel.setText(String.valueOf(precent) + "%");
                }
            });

            slider.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseReleased(MouseEvent e) {
                    // TODO Auto-generated method stub
                    setSelectedColor(selectedColor);
                }
            });

            // -------------------
            this.setLayout(new TableLayout(new double[][] { { 1, TableLayout.FILL, TableLayout.FILL, 5, 120, 1 },
                    { 1, TableLayout.PREFERRED, 0, 0, 2 } }));

            this.add(colorPanel, "1, 1, 4, 1");
            setBorder(BorderFactory.createRaisedBevelBorder());

            defaultColorBtn = new JButton("Default Color");
            defaultColorBtn.setFocusable(false);
            defaultColorBtn.setContentAreaFilled(false);

            defaultColorBtn.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    // setSelectedColor(defaultColor);
                    resetDefaultColor(defaultColor);
                }
            });

        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setColor(getBackground());
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }

        // public Dimension getPreferredSize() {
        // Dimension colorPaneSize = colorPanel.getPreferredSize();
        // return new Dimension(colorPaneSize.width + 2, colorPaneSize.height + 2);
        // }

        public Insets getInsets() {
            return new Insets(1, 1, 1, 1);
        }

        private void installListener() {
            colorPanel.addPropertyChangeListener(new PropertyChangeListener() {
                public void propertyChange(PropertyChangeEvent evt) {
                    if (evt.getPropertyName() == SELECTEDCOLORCHANGE) {
                        Object newValue = evt.getNewValue();
                        if (newValue == null) {
                            setSelectedColor(null);
                        } else {
                            Color clr = (Color) newValue;
                            // int transparent = slider.getValue();
                            // slider.setValue(transparent);
                            // clr = new Color(clr.getRed(), clr.getGreen(), clr.getBlue(), transparent);

                            setSelectedColor(clr);
                        }
                    }

                    if (evt.getPropertyName() == OVERCOLORCHANGE) {
                        Object newValue = evt.getNewValue();
                        if (newValue == null) {
                            colorField.setColor(null);
                        } else {
                            Color clr = (Color) newValue;
                            colorField.setColor(clr);
                        }
                    }
                }
            });
        }

        public Color getSelectedColor() {
            return this.selectedColor;
        }

        public void resetDefaultColor(Color defaultColor) {

            if (this.isShowAlpha && defaultColor != null) {
                this.slider.setValue(255 - defaultColor.getAlpha());
            } else {
                this.slider.setValue(0);
            }

            Color old = this.selectedColor;
            this.selectedColor = defaultColor;
            this.firePropertyChange(SELECTEDCOLORCHANGE, old, defaultColor);

            if (!this.isShowAlpha) {
                EtnetColorPickerBox_Multi.this.setPopupVisible(false);
            }

            if (selectedColor != null && selectedColor.equals(old)) {
                EtnetColorPickerBox_Multi.this.setPopupVisible(false);
            }
        }

        public void setSelectedColor(Color selectedColor) {
            if (selectedColor == null) {
                return;
            }

            Color old = this.selectedColor;
            if (this.isShowAlpha) {
                int sliderValue = this.slider.getValue();
                selectedColor = new Color(selectedColor.getRed(), selectedColor.getGreen(), selectedColor.getBlue(),
                        255 - sliderValue);
            }

            this.selectedColor = selectedColor;
            this.firePropertyChange(SELECTEDCOLORCHANGE, old, selectedColor);

            if (selectedColor != null && selectedColor.equals(old)) {
                EtnetColorPickerBox_Multi.this.setPopupVisible(false);
            }
        }

        public void setTextColor(Color color) {
            colorField.setColor(color);
        }

        public ColorTextField getColorField() {
            return colorField;
        }

        public void setText() {
            defaultColorBtn.setText(ResManager.getText("ColorPickerBox.tip.defaultColor_multi"));
            slideNameLabel.setText(ResManager.getText("ColorPickerBox.tip.Transparent_multi"));
        }

        public void setFont() {
            // defaultColorBtn.setFont(ChartResourceHandler.getFont("ColorPickerBox.tip.defaultColor.Font"));
        	
            defaultColorBtn.setFont(ResManager.getFont("ColorPickerBox.tip.defaultColor.Font"));
            slideValueLabel.setFont(ResManager.getFont("ColorPickerBox.tip.defaultColor.Font", ResManager.ENG));
            // slideNameLabel.setFont(ChartResourceHandler.getFont("ColorPickerBox.tip.Transparent.Font"));
            slideNameLabel.setFont(ResManager.getFont("ColorPickerBox.tip.Transparent.Font"));

        }

        public void dolayout() {
            if (!this.isShowAlpha) {
                if (defaultColor != null) {
                    ((TableLayout) this.getLayout()).setRow(3, 25 * monitorRatio);
                    this.add(defaultColorBtn, "1,3, 4,3, c,c");
                    this.remove(sliderPanel);
                } else {
                    ((TableLayout) this.getLayout()).setRow(3, 0);
                    this.remove(defaultColorBtn);
                    this.remove(sliderPanel);
                }
            } else {
                if (defaultColor != null) {
                    ((TableLayout) this.getLayout()).setRow(3, 25 * monitorRatio);
                    ((TableLayout) this.getLayout()).setColumn(4, 120 * monitorRatio);

                    // ((TableLayout) this.getLayout()).setRow(3, 120 * monitorRatio);

                    this.add(sliderPanel, "1, 3, 2,3, l,c");
                    this.add(defaultColorBtn, "4,3, 4,3,c,c");
                } else {
                    ((TableLayout) this.getLayout()).setRow(3, 25 * monitorRatio);
                    this.add(sliderPanel, "1, 3, 2,3, l,c");
                    this.remove(defaultColorBtn);
                }
            }
        }

        public void reset() {
            colorPanel.reset();
            selectedColor = EtnetColorPickerBox_Multi.this.getSelectedColor();

        }
    }

    class EtnetColorPanelComp extends JComponent {
        private static final long serialVersionUID = -1427343187641442965L;
        private List<Color> colorList = new ArrayList<Color>();
        private Map<Rectangle2D, Color> colorMap = new HashMap<Rectangle2D, Color>();

        private Color overColor = null;
        private Color selectedColor = null;

        private Color overFillColor = new Color(255, 200, 0, 100);
        private Color borderColor = Color.BLACK;
        // private int rowCount = 9;
        private int colCount = 31;
        private int cellGap = 3;

        public EtnetColorPanelComp() {
            // int count = 5;
            // int gap = 255 / (count - 1);
            // for (int r = count - 1; r >= 0; r--) {
            // int red = Math.round(gap * r);
            // for (int b = count - 1; b >= 0; b--) {
            // int blue = Math.round(gap * b);
            // for (int g = count - 1; g >= 0; g--) {
            // int green = Math.round(gap * g);
            // colorList.add(new Color(red, blue, green));
            // }
            // }
            // }
            // int[] bV = new int[]{0, 51, 102, 153, 204, 255};
            // for (int r = 0; r < bV.length; r++) {
            // for (int g = 0; g < bV.length; g++) {
            // for (int b = 0; b < bV.length; b++) {
            // colorList.add(new Color(bV[r], bV[g], bV[b]));
            // }
            // }
            // }
            int[] rawValues = initRawValues();
            int numColors = rawValues.length / 3;
            colorList = new ArrayList<Color>(numColors);
            for (int i = 0; i < numColors; i++) {
                colorList.add(new Color(rawValues[(i * 3)], rawValues[(i * 3) + 1], rawValues[(i * 3) + 2]));
            }
            // 128 color table
            // for (int r = 7; r >= 0; r--) {
            // int red = (int)Math.rint(r * 36.4);
            // for (int b = 3; b >= 0; b--) {
            // int blue = (int)Math.rint(b * 85);
            // for (int g = 3; g >= 0; g--) {
            // int green = (int)Math.rint(g * 85);
            // colorList.add(new Color(red, blue, green));
            // }
            // }
            // }
            installListener();
        }

        private int[] initRawValues() {

            int[] rawValues = { 255, 255, 255, // first row.
                    204, 255, 255, 204, 204, 255, 204, 204, 255, 204, 204, 255, 204, 204, 255, 204, 204, 255, 204, 204,
                    255, 204, 204, 255, 204, 204, 255, 204, 204, 255, 255, 204, 255, 255, 204, 204, 255, 204, 204, 255,
                    204, 204, 255, 204, 204, 255, 204, 204, 255, 204, 204, 255, 204, 204, 255, 204, 204, 255, 204, 204,
                    255, 255, 204, 204, 255, 204, 204, 255, 204, 204, 255, 204, 204, 255, 204, 204, 255, 204, 204, 255,
                    204, 204, 255, 204, 204, 255, 204, 204, 255, 204, 204, 204, 204, // second row.
                    153, 255, 255, 153, 204, 255, 153, 153, 255, 153, 153, 255, 153, 153, 255, 153, 153, 255, 153, 153,
                    255, 153, 153, 255, 153, 153, 255, 204, 153, 255, 255, 153, 255, 255, 153, 204, 255, 153, 153, 255,
                    153, 153, 255, 153, 153, 255, 153, 153, 255, 153, 153, 255, 153, 153, 255, 153, 153, 255, 204, 153,
                    255, 255, 153, 204, 255, 153, 153, 255, 153, 153, 255, 153, 153, 255, 153, 153, 255, 153, 153, 255,
                    153, 153, 255, 153, 153, 255, 153, 153, 255, 204, 204, 204, 204, // third row
                    102, 255, 255, 102, 204, 255, 102, 153, 255, 102, 102, 255, 102, 102, 255, 102, 102, 255, 102, 102,
                    255, 102, 102, 255, 153, 102, 255, 204, 102, 255, 255, 102, 255, 255, 102, 204, 255, 102, 153, 255,
                    102, 102, 255, 102, 102, 255, 102, 102, 255, 102, 102, 255, 102, 102, 255, 153, 102, 255, 204, 102,
                    255, 255, 102, 204, 255, 102, 153, 255, 102, 102, 255, 102, 102, 255, 102, 102, 255, 102, 102, 255,
                    102, 102, 255, 102, 102, 255, 153, 102, 255, 204, 153, 153, 153, // fourth row
                    51, 255, 255, 51, 204, 255, 51, 153, 255, 51, 102, 255, 51, 51, 255, 51, 51, 255, 51, 51, 255, 102,
                    51, 255, 153, 51, 255, 204, 51, 255, 255, 51, 255, 255, 51, 204, 255, 51, 153, 255, 51, 102, 255,
                    51, 51, 255, 51, 51, 255, 51, 51, 255, 102, 51, 255, 153, 51, 255, 204, 51, 255, 255, 51, 204, 255,
                    51, 153, 255, 51, 102, 255, 51, 51, 255, 51, 51, 255, 51, 51, 255, 51, 51, 255, 102, 51, 255, 153,
                    51, 255, 204, 153, 153, 153, // Fifth row
                    0, 255, 255, 0, 204, 255, 0, 153, 255, 0, 102, 255, 0, 51, 255, 0, 0, 255, 51, 0, 255, 102, 0, 255,
                    153, 0, 255, 204, 0, 255, 255, 0, 255, 255, 0, 204, 255, 0, 153, 255, 0, 102, 255, 0, 51, 255, 0, 0,
                    255, 51, 0, 255, 102, 0, 255, 153, 0, 255, 204, 0, 255, 255, 0, 204, 255, 0, 153, 255, 0, 102, 255,
                    0, 51, 255, 0, 0, 255, 0, 0, 255, 51, 0, 255, 102, 0, 255, 153, 0, 255, 204, 102, 102, 102, // sixth
                                                                                                                // row
                    0, 204, 204, 0, 204, 204, 0, 153, 204, 0, 102, 204, 0, 51, 204, 0, 0, 204, 51, 0, 204, 102, 0, 204,
                    153, 0, 204, 204, 0, 204, 204, 0, 204, 204, 0, 204, 204, 0, 153, 204, 0, 102, 204, 0, 51, 204, 0, 0,
                    204, 51, 0, 204, 102, 0, 204, 153, 0, 204, 204, 0, 204, 204, 0, 204, 204, 0, 153, 204, 0, 102, 204,
                    0, 51, 204, 0, 0, 204, 0, 0, 204, 51, 0, 204, 102, 0, 204, 153, 0, 204, 204, 102, 102, 102, // seventh
                                                                                                                // row
                    0, 153, 153, 0, 153, 153, 0, 153, 153, 0, 102, 153, 0, 51, 153, 0, 0, 153, 51, 0, 153, 102, 0, 153,
                    153, 0, 153, 153, 0, 153, 153, 0, 153, 153, 0, 153, 153, 0, 153, 153, 0, 102, 153, 0, 51, 153, 0, 0,
                    153, 51, 0, 153, 102, 0, 153, 153, 0, 153, 153, 0, 153, 153, 0, 153, 153, 0, 153, 153, 0, 102, 153,
                    0, 51, 153, 0, 0, 153, 0, 0, 153, 51, 0, 153, 102, 0, 153, 153, 0, 153, 153, 51, 51, 51, // eigth
                                                                                                             // row
                    0, 102, 102, 0, 102, 102, 0, 102, 102, 0, 102, 102, 0, 51, 102, 0, 0, 102, 51, 0, 102, 102, 0, 102,
                    102, 0, 102, 102, 0, 102, 102, 0, 102, 102, 0, 102, 102, 0, 102, 102, 0, 102, 102, 0, 51, 102, 0, 0,
                    102, 51, 0, 102, 102, 0, 102, 102, 0, 102, 102, 0, 102, 102, 0, 102, 102, 0, 102, 102, 0, 102, 102,
                    0, 51, 102, 0, 0, 102, 0, 0, 102, 51, 0, 102, 102, 0, 102, 102, 0, 102, 102, 0, 0, 0, // ninth row
                    0, 51, 51, 0, 51, 51, 0, 51, 51, 0, 51, 51, 0, 51, 51, 0, 0, 51, 51, 0, 51, 51, 0, 51, 51, 0, 51,
                    51, 0, 51, 51, 0, 51, 51, 0, 51, 51, 0, 51, 51, 0, 51, 51, 0, 51, 51, 0, 0, 51, 51, 0, 51, 51, 0,
                    51, 51, 0, 51, 51, 0, 51, 51, 0, 51, 51, 0, 51, 51, 0, 51, 51, 0, 0, 51, 0, 0, 51, 51, 0, 51, 51, 0,
                    51, 51, 0, 51, 51, 51, 51, 51 };
            return rawValues;
        }

        private void installListener() {
            this.addMouseMotionListener(new MouseMotionListener() {
                public void mouseMoved(MouseEvent e) {
                    Color clr = getColorByPoint(e.getPoint());
                    setOverColor(clr);
                }

                public void mouseDragged(MouseEvent e) {
                    setOverColor(getColorByPoint(e.getPoint()));
                }
            });
            this.addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) {
                    setSelectedColor(overColor);
                }

                public void mouseExited(MouseEvent e) {
                    setOverColor(null);
                }
            });
        }

        private Color getColorByPoint(Point point) {
            Iterator<Entry<Rectangle2D, Color>> entries = colorMap.entrySet().iterator();
            while (entries.hasNext()) {
                Entry<Rectangle2D, Color> entry = entries.next();
                if (entry.getKey().contains(point)) {
                    return entry.getValue();
                }
            }
            return null;
        }

        public void setBounds(int x, int y, int width, int height) {
            super.setBounds(x, y, width, height);
            calcluteColorBounds();
        }

        private Color getColorForCell(int row, int column) {
            return colorList.get((row * 31) + column); // (STEVE) - change data orientation here
        }

        private void calcluteColorBounds() {
            colorMap.clear();
            int size = colorList.size();
            double width = this.getWidth();
            double height = this.getHeight();
            int xOffset = (cellGap + 1) / 2;
            int yOffset = (cellGap + 1) / 2;
            Insets insets = getInsets();
            if (insets != null) {
                width = width - (insets.left + insets.right);
                height = height - (insets.top + insets.bottom);
                xOffset = xOffset + insets.left;
                yOffset = yOffset + insets.top;
            }
            int rowCount = size / colCount + (size % colCount == 0 ? 0 : 1);
            double perWidth = (width - ((cellGap + 1) / 2) * 2 + cellGap) / colCount - cellGap;
            double perHeight = (height - ((cellGap + 1) / 2) * 2 + cellGap) / rowCount - cellGap;
            for (int i = 0; i < size; i++) {
                int row = i / colCount;
                int col = i % colCount;
                double x = xOffset + col * (perWidth + cellGap);
                double y = yOffset + row * (perHeight + cellGap);
                Rectangle2D rect = new Rectangle2D.Double(x, y, perWidth, perHeight);
                colorMap.put(rect, getColorForCell(row, col));
            }
        }

        public Dimension getPreferredSize() {
            int size = colorList.size();
            int rowCount = size / colCount + (size % colCount == 0 ? 0 : 1);
            int prefCellW = (int) (13 * monitorRatio);
            int prefCellH = (int) (13 * monitorRatio);
            int width = colCount * (prefCellW + cellGap) + ((cellGap + 1) / 2) * 2 - cellGap;
            int height = rowCount * (prefCellH + cellGap) + ((cellGap + 1) / 2) * 2 - cellGap;
            Insets insets = getInsets();
            if (insets != null) {
                width = width + (insets.left + insets.right);
                height = height + (insets.top + insets.bottom);
            }
            return new Dimension(width, height);
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setColor(getBackground());
            g2d.fillRect(0, 0, getWidth(), getHeight());
            Iterator<Entry<Rectangle2D, Color>> entries = colorMap.entrySet().iterator();
            while (entries.hasNext()) {
                Entry<Rectangle2D, Color> entry = entries.next();

                Rectangle2D rect = entry.getKey();
                Color color = entry.getValue();
                if (color == overColor) {
                    double rw = rect.getWidth();
                    double rh = rect.getHeight();
                    int pOffset = (cellGap + 1) / 2;
                    int lOffset = (cellGap + 1) / 2;
                    Rectangle2D focusRect = new Rectangle2D.Double(rect.getX() - pOffset, rect.getY() - pOffset,
                            rw + 2 * lOffset, rh + 2 * lOffset);
                    g2d.setColor(overFillColor);
                    g2d.fill(focusRect);
                    g2d.setColor(borderColor);
                    Rectangle2D realFocusRect = new Rectangle2D.Double(focusRect.getX(), focusRect.getY(),
                            focusRect.getWidth() - 1, focusRect.getHeight() - 1);
                    g2d.draw(realFocusRect);
                }
                g2d.setColor(color);
                g2d.fill(rect);
                g2d.setColor(borderColor);
                Rectangle2D realRect = new Rectangle2D.Double(rect.getX(), rect.getY(), rect.getWidth() - 1,
                        rect.getHeight() - 1);
                g2d.draw(realRect);
            }
        }

        private void setOverColor(Color overColor) {
            if (this.overColor != overColor) {
                Color old = this.overColor;
                this.overColor = overColor;
                this.firePropertyChange(EtnetColorPickerComp.OVERCOLORCHANGE, old, overColor);
                this.repaint();
            }
        }

        public void setSelectedColor(Color selectedColor) {
            if (selectedColor == null) {
                return;
            }
            if (this.selectedColor != selectedColor || true) {
                Color old = this.selectedColor;
                this.selectedColor = selectedColor;

                this.firePropertyChange(EtnetColorPickerComp.SELECTEDCOLORCHANGE, old, selectedColor);
            } else {
                EtnetColorPickerBox_Multi.this.setPopupVisible(false);
            }
        }

        public Color getSelectedColor() {
            return selectedColor;
        }

        public void setOverFillColor(Color overFillColor) {
            this.overFillColor = overFillColor;
            this.repaint();
        }

        public Color getOverFillColor() {
            return overFillColor;
        }

        public Color getBorderColor() {
            return borderColor;
        }

        public void setBorderColor(Color borderColor) {
            this.borderColor = borderColor;
            this.repaint();
        }

        public Color getOverColor() {
            return overColor;
        }

        public void reset() {
            overColor = EtnetColorPickerBox_Multi.this.getSelectedColor();
            selectedColor = EtnetColorPickerBox_Multi.this.getSelectedColor();
        }
    }

    public void setShowWithRGB(boolean showWithRGB) {
        this.showWithRGB = showWithRGB;
    }

    public void setColorWidth(int colorWidth) {
        this.colorWidth = colorWidth;
    }

    public String getColorWithRGB() {
        return colorRGB;
    }

    class ColorTextField extends JTextField {
        private Color color = null;

        public ColorTextField() {
            this.setEditable(false);
        }

        public Insets getInsets() {
            Insets insets = super.getInsets();
            insets.left += colorWidth;
            insets.right += 2;
            return insets;
        }

        public Dimension getPreferredSize() {
            return new Dimension(100, 20);
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            // int gap = 2;
            // double h = 16;
            // double w = colorWidth - gap * 2;
            // if (h >= this.getHeight()) {
            // h = this.getHeight() - 4;
            // }
            Insets insets = EtnetColorPickerBox_Multi.this.getInsets();
            Rectangle2D colorRect = new Rectangle2D.Double(insets.left, insets.top,
                    getWidth() - (insets.left + insets.right), getHeight() - (insets.top + insets.bottom));
            if (color != null) {
                g2d.setColor(color);
                // Rectangle2D rect = new Rectangle2D.Double(gap, this.getHeight() / 2.0 - h / 2, w, h);
                // g2d.fill(rect);
                g2d.fill(colorRect);
            } else {
                Rectangle2D borderRect = colorRect;// new Rectangle2D.Double(gap, this.getHeight() / 2.0 - h / 2, w, h);
                /*
                 * int rCount = 3; int cCount = 7; double pw = h / rCount; double ph = w / cCount; int size = rCount *
                 * cCount; for (int i = 0; i < size; i++) { int row = i / rCount; int col = i % rCount; if (i % 2 == 0)
                 * { g2d.setColor(Color.WHITE); } else { g2d.setColor(Color.GRAY); } Rectangle2D rect = new
                 * Rectangle2D.Double(gap + row * ph, borderRect.getY() + col * pw, ph, pw); g2d.fill(rect); }
                 */
                borderRect.setFrame(borderRect.getX() - 1, borderRect.getY() - 1, borderRect.getWidth() + 1,
                                    borderRect.getHeight() + 1);
                g2d.setColor(Color.BLACK);
                g2d.draw(borderRect);
            }
        }

        public Color getColor() {
            return color;
        }

        public void setColor(Color color) {
            if (this.color != color) {
                this.color = color;
                seText();
                this.repaint();
            }
        }

        private void seText() {
            if (color != null) {
                if (showWithRGB) {
                    colorRGB = color.getRed() + "," + color.getGreen() + "," + color.getBlue();
                    // this.setText(color.getRed() + "," + color.getGreen() + "," + color.getBlue());
                } else {
                    colorRGB = Integer.toHexString(color.getRGB() & 0xffffff).toUpperCase();
                    // this.setText(Integer.toHexString(color.getRGB() & 0xffffff).toUpperCase());
                }
            }
            this.repaint();
        }

        public boolean isShowWithRGB() {
            return showWithRGB;
        }
    }
}
