package com.etnet.ui.chart.drawtools;

import java.awt.AWTEvent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Stroke;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.geom.Rectangle2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;

import com.etnet.ui.chart.commchart.panel.composite.bean.EditorToolInfo;

import com.etnet.ui.chart.drawtools.FloatTextEditor.DashBorder;

public class FloatEllipseAnnotationEditor extends AbstractFloatEditor {
    PropertyChangeSupport propSupport;
    public static final String Key_EditedText = "Edited Text";

    protected JTextField textField;
    
    protected EllipseAnnotationEditor editor;
    
    private AWTEventListener clickDuringInputlistener;
    private JPopupMenu popup;
    protected boolean isHide;
    
    public FloatEllipseAnnotationEditor() {
        propSupport = new PropertyChangeSupport(this);
        textField = new JTextField(8);
        textField.setBorder(null);
        textField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                propSupport.firePropertyChange(Key_EditedText, "", textField.getText());
            }
        });
        
        editor = new EllipseAnnotationEditor(this);
        
        editor.setCloseable(true);
        PropertyChangeListener styleChangeListener = new PropertyChangeListener() {

            public void propertyChange(PropertyChangeEvent evt) {
                if (TextStyleEditor.KEY_WindowVisible.equals(evt.getPropertyName())) {
                    if (Boolean.FALSE.equals(evt.getNewValue())) {
                        cancelEditing();
                        return;
                    }
                }
                
                if (evt.getPropertyName() == TextStyleEditor.KEY_LineStyle) {
                	BasicStroke stroke= (BasicStroke)evt.getNewValue();
                    if (editorInfo != null) {
                        propSupport.firePropertyChange(Key_EditedText, TextStyleEditor.KEY_LineStyle, stroke);
                    }
                } else if (evt.getPropertyName() == TextStyleEditor.KEY_Value) {
                	Double value = (Double)evt.getNewValue();
                    if (editorInfo != null) {

                        propSupport.firePropertyChange(Key_EditedText, TextStyleEditor.KEY_Value, value);
                    }
                } else if (evt.getPropertyName() == TextStyleEditor.KEY_Foreground) {
                    textField.setForeground((Color) evt.getNewValue());
                    if (editorInfo != null) {
                        editorInfo.setFgColor((Color) evt.getNewValue());
                        propSupport.firePropertyChange(Key_EditedText,TextStyleEditor.KEY_Foreground, evt.getNewValue());
                    }
                } else if (evt.getPropertyName() == TextStyleEditor.KEY_Background) {
                    textField.setBackground((Color) evt.getNewValue());
                    if (editorInfo != null) {
                        editorInfo.setBgColor((Color) evt.getNewValue());
                        propSupport.firePropertyChange(Key_EditedText,TextStyleEditor.KEY_Background, evt.getNewValue());
                    }
                } else if (evt.getPropertyName() == TextStyleEditor.KEY_Font) {
                    textField.setFont((Font) evt.getNewValue());
                    if (editorInfo != null) {
                        editorInfo.setFont((Font) evt.getNewValue());
                    }
                    if (textField.getParent() != null) {
                        ((JPopupMenu) textField.getParent()).pack();
                    }
                }
                
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        textField.requestFocusInWindow();
                    }
                });
                
            }
        };
        
        editor.addPropertyChangeListener(TextStyleEditor.KEY_LineStyle, styleChangeListener);
        editor.addPropertyChangeListener(TextStyleEditor.KEY_Value, styleChangeListener);
        editor.addPropertyChangeListener(TextStyleEditor.KEY_Foreground, styleChangeListener);
        editor.addPropertyChangeListener(TextStyleEditor.KEY_Background, styleChangeListener);
        editor.addPropertyChangeListener(TextStyleEditor.KEY_Font, styleChangeListener);
        editor.addPropertyChangeListener(TextStyleEditor.KEY_WindowVisible, styleChangeListener);
        
        clickDuringInputlistener = new AWTEventListener() {

            public void eventDispatched(AWTEvent event) {
                if (event.getID() == MouseEvent.MOUSE_PRESSED) {
                    MouseEvent mouseEvent = (MouseEvent) event;
                    if (!isContainComponent((Component) event.getSource())) {
                        if (!dataArea.contains(mouseEvent.getPoint())) {
                            cancelEditing();
                        }
                    }
                }
            }
        };

        popup = new JPopupMenu() {
            @Override
            public void menuSelectionChanged(boolean isIncluded) {
                return;
            }
        };
        popup.setOpaque(false);
        popup.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        //popup.add(textField);
       // popup.add(levelLineEditor);
        popup.pack();
    }

    public boolean isContainComponent(Component comp) {
        Container con = (Container) comp;
        return containComponent(con, textField.getParent(), true) || containComponent(con, editor, true);
    }

    public static boolean containComponent(Container con, Component comp, boolean findPopupInvoke) {
        while (con != null && con != comp) {
            if (findPopupInvoke && con instanceof JPopupMenu) {
                con = (Container) ((JPopupMenu) con).getInvoker();
            } else {
                con = con.getParent();
            }
        }
        return con == comp;
    }

    protected void cancelEditing() {
        textField.setText("");
        hideEditor();
    }

    private PropertyChangeListener tmpListener;
    private Rectangle2D dataArea;
    private EditorToolInfo editorInfo;

    public void showEditor(JComponent invoker, int x, int y, PropertyChangeListener l) {
        if (tmpListener != null) {
            propSupport.removePropertyChangeListener(tmpListener);
        }
        this.tmpListener = l;
        propSupport.addPropertyChangeListener(tmpListener);
        // y = y - popup.getHeight() - 70;
        
//        showTextField(invoker, x, y);
//        if (popup.getHeight() == 0) {
//            popup.show(invoker, x, y);
//        }
        
        editor.show(invoker, x, y - popup.getHeight(), true);
       //levelLineEditor.requestFocus();
        
        Toolkit.getDefaultToolkit().addAWTEventListener(clickDuringInputlistener, AWTEvent.MOUSE_EVENT_MASK);
    }

    public void showEditorByConfig(JComponent invoker, int x, int y, PropertyChangeListener l, EditorToolInfo editorInfo) {
        initByEditorToolInfo(editorInfo);
        showEditor(invoker, x, y, l);
        
    }

    private void initByEditorToolInfo(EditorToolInfo editorInfo) {
        this.editorInfo = editorInfo;
        
//        textField.setFont(editorInfo.getFont());
//        textField.setForeground(editorInfo.getFgColor());
//        textField.setBackground(editorInfo.getBgColor());
        
        editor.initByEditorToolInfo(editorInfo);
        setTextFieldOpaque(editorInfo.isOpaque());
    }

    private void showTextField(final JComponent invoker, final int x, final int y) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                textField.setText("");
                popup.show(invoker, x, y);
                textField.requestFocusInWindow();
            }
        });
    }

    public void hideEditor() {
        if (tmpListener != null) {
            propSupport.firePropertyChange(Key_EditedText, "HIDE", "");
            propSupport.removePropertyChangeListener(tmpListener);
        }
        Toolkit.getDefaultToolkit().removeAWTEventListener(clickDuringInputlistener);
        editor.hide();
        popup.setVisible(false);
    }

    public boolean isHide() {
    	
        return !editor.isVisible();
    }

    public String getText() {
        return textField.getText();
    }

    public Font getTextFont() {
      //  return levelLineEditor.getEditedFont();
    	return null;
    }

    public Color getTextBackground() {
        return editor.getEditedBackground();
    }

    public Color getTextForeground() {
        return editor.getEditedForeground();
    }

    public void setEditStyle( Color background, Color foreground, BasicStroke stroke) {
    	editor.setEditStyle(background, foreground, stroke);
    }

    public JPopupMenu getPopup() {
        return popup;
    }

    public JComponent getBaseComponent() {
        return textField;
    }

    private static FloatTextEditor instance;

    public static FloatTextEditor getInstance() {
        if (instance == null) {
            instance = new FloatTextEditor();
        }
        return instance;
    }

    private static FloatEllipseAnnotationEditor tvbInstance;

    public static FloatEllipseAnnotationEditor getTvbInstance() {
        if (tvbInstance == null) {
            tvbInstance = new FloatEllipseAnnotationEditor();
        }
        return tvbInstance;
    }

    public void saveLastTextIfNotEmpty() {
        if (textField.isShowing()) {
            if (textField.getText() != null && textField.getText().length() > 0) {
                propSupport.firePropertyChange(Key_EditedText, "", textField.getText());
            }
        }
    }

    public void setRange(Rectangle2D dataArea) {
        this.dataArea = dataArea;
    }

    public void setTextFieldOpaque(final boolean isOpaque) {
        if (editorInfo != null) {
            editorInfo.setOpaque(isOpaque);
        }
        textField.setOpaque(isOpaque);
        popup.setOpaque(isOpaque);
        if (!isOpaque) {
            popup.setBorder(new DashBorder(2));
        } else {
            popup.setBorder(BorderFactory.createEmptyBorder());
        }
        popup.pack();
    }

    class DashBorder implements Border {

        private int thickness;
        private Color color = new Color(51, 153, 255);

        public DashBorder(int thickness, Color color) {
            super();
            this.thickness = thickness;
            this.color = color;
        }

        public DashBorder(int thickness) {
            super();
            this.thickness = thickness;
        }

        public Insets getBorderInsets(Component c) {
            return new Insets(thickness, thickness, thickness, thickness);
        }

        public boolean isBorderOpaque() {
            return false;
        }

        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2d = (Graphics2D) g;
            Color oldColor = g2d.getColor();
            Stroke oldStroke = g2d.getStroke();
            g2d.setColor(color);
            BasicStroke dotted = new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0,
                    new float[] { 0, 6, 0, 6 }, 0);
            g2d.setStroke(dotted);
            g2d.drawRect(x, y, width - thickness, height - thickness);
            g2d.setColor(oldColor);
            g2d.setStroke(oldStroke);
        }
    }

}
