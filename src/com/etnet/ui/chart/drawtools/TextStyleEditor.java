package com.etnet.ui.chart.drawtools;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Point;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

import org.jfree.chart.annotations.XYTextAnnotation;

import com.etnet.client.IQController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.TableLayout;
import com.etnet.ui.chart.commchart.panel.composite.bean.EditorToolInfo;

public class TextStyleEditor extends JPanel {

    private static final long serialVersionUID = -9069580248592797302L;
    public static final String KEY_Font = "Style_Prop_Font";
    public static final String KEY_Foreground = "Style_Prop_Foreground";
    public static final String KEY_Value = "Style_Prop_Value";
    public static final String KEY_LineStyle = "Style_Prop_LineStyle";
    public static final String KEY_Background = "Style_Prop_Background";
    public static final String KEY_WindowVisible = "Window_Visible";

    protected ETFontEditor fontEditor;
    protected EtnetColorPickerBox backgroundColorPicker;
    protected EtnetColorPickerBox foregroundColorPicker;
    private FloatTextEditor floatTextEditor;
    double autoResizeRatio = IQController.monitorRatio;

    public TextStyleEditor(FloatTextEditor floatTextEditor) {
        this.floatTextEditor = floatTextEditor;
        initGui();
        moreInit();
    }

    private JLabel tipFontSize;
    private JLabel tipTextColor;
    private JLabel tipTextBg;
    private JLabel tipFontStyle;

    protected void initGui() {
        fontEditor = new ETFontEditor();
        foregroundColorPicker = new EtnetColorPickerBox(false, floatTextEditor);
        backgroundColorPicker = new EtnetColorPickerBox(true, floatTextEditor);
        fontEditor.removeFontSizeEditor();
        tipFontSize = new JLabel("Size:");
        tipTextColor = new JLabel("Text:");
        tipTextBg = new JLabel("Background:");
        tipFontStyle = new JLabel("Style:");
        this.setLayout(new TableLayout(new double[][] { { 2*autoResizeRatio, 55*autoResizeRatio, 4*autoResizeRatio, 70*autoResizeRatio, 4*autoResizeRatio, 
        	70*autoResizeRatio, 4*autoResizeRatio, 65*autoResizeRatio, 2*autoResizeRatio }, 
        	{ 2*autoResizeRatio, 20*autoResizeRatio, 4*autoResizeRatio, 20*autoResizeRatio, 2*autoResizeRatio } }));
        this.add(tipFontSize, "1, 1");
        this.add(tipTextColor, "3, 1");
        this.add(tipTextBg, "5, 1");
        this.add(tipFontStyle, "7, 1");

        this.add(fontEditor.getFontSizeSelector(), "1, 3");
        this.add(foregroundColorPicker, "3, 3");
        this.add(backgroundColorPicker, "5, 3");
        this.add(fontEditor, "7, 3");
    }

    protected void moreInit() {
        PropertyChangeListener styleChangeListener = new PropertyChangeListener() {

            public void propertyChange(PropertyChangeEvent evt) {
                if (evt.getSource() == foregroundColorPicker) {
                    firePropertyChange(KEY_Foreground, evt.getOldValue(), evt.getNewValue());
                } else if (evt.getSource() == backgroundColorPicker) {
                    firePropertyChange(KEY_Background, evt.getOldValue(), evt.getNewValue());
                } else if (evt.getSource() == fontEditor) {
                    firePropertyChange(KEY_Font, evt.getOldValue(), evt.getNewValue());
                }
            }
        };
        foregroundColorPicker.addPropertyChangeListener(EtnetColorPickerBox.SELECTEDCOLOR, styleChangeListener);
        backgroundColorPicker.addPropertyChangeListener(EtnetColorPickerBox.SELECTEDCOLOR, styleChangeListener);
        fontEditor.addPropertyChangeListener(ETFontEditor.EditingFontKey, styleChangeListener);

    }

    public void setEditStyle(Color foreground, Color background, Font font) {
        foregroundColorPicker.setSelectedColor(foreground);
        backgroundColorPicker.setSelectedColor(background);
        fontEditor.setEditFont(font);
    }

    public Color getEditedForeground() {
        return foregroundColorPicker.getSelectedColor();
    }

    public Color getEditedBackground() {
        return backgroundColorPicker.getSelectedColor();
    }

    public Font getEditedFont() {
        return fontEditor.getEditedFont();
    }

    public static Frame getWindow(Component comp) {
        if (comp == null) {
            return null;
        }
        Container parentComp = comp.getParent();
        while (parentComp != null) {
            if (parentComp instanceof Frame) {
                return (Frame) parentComp;
            } else {
                parentComp = parentComp.getParent();
            }
        }
        return null;
    }

    JDialog dialog;

    public void show(JComponent invoke, int x, int y, boolean focusableState) {
        hide();
        setFont();
        setText();
        if (dialog == null) {
            dialog = new JDialog(getWindow(invoke));
            this.setFocusable(false);
            dialog.setTitle(ResManager.getText("TVB_DrawSetup"));
            dialog.getContentPane().add(this);
            dialog.pack();
            dialog.addWindowListener(new WindowAdapter() {
                public void windowClosed(WindowEvent e) {
                    firePropertyChange(KEY_WindowVisible, Boolean.TRUE, Boolean.FALSE);
                }
            });
        }
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        if (isCloseable()) {
            dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        }
        Point p = invoke.getLocationOnScreen();
        dialog.setLocation(p.x + x, p.y + y - dialog.getHeight());
        dialog.setFocusable(false);
        dialog.setFocusableWindowState(focusableState);
        dialog.setVisible(true);
    }

    public void hide() {
        if (dialog != null) {
            dialog.setVisible(false);
        }
    }

    private boolean closeable = false;

    public boolean isCloseable() {
        return closeable;
    }

    public void setCloseable(boolean closeable) {
        this.closeable = closeable;
    }

    public void setFont() {
        Font font = ResManager.getFont("TVB_FontSetupTipFont",autoResizeRatio);
        tipFontSize.setFont(font);
        tipTextColor.setFont(font);
        tipTextBg.setFont(font);
        tipFontStyle.setFont(font);
    }

    public void setText() {
        tipFontSize.setText(ResManager.getText("DrawTextToolFontSize") + ":");
        tipTextColor.setText(ResManager.getText("DrawTextToolTextFg") + ":");
        tipTextBg.setText(ResManager.getText("DrawTextToolTextBg") + ":");
        tipFontStyle.setText(ResManager.getText("DrawTextToolTextStyle") + ":");
    }

    public void initByEditorToolInfo(EditorToolInfo editorInfo) {
        this.foregroundColorPicker.setSelectedColor(editorInfo.getFgColor());
        this.backgroundColorPicker.setSelectedColor(editorInfo.getBgColor());
        fontEditor.setEditFont(editorInfo.getFont());
        if (!editorInfo.isOpaque()) {
            this.backgroundColorPicker.setSelectedColor(null);
        }
        
        if(editorInfo.getAnno() instanceof XYTextAnnotation) {
        	XYTextAnnotation anno = (XYTextAnnotation) editorInfo.getAnno();
        	if(anno != null) {
        		this.foregroundColorPicker.setSelectedColor((Color)anno.getPaint());
        	    this.backgroundColorPicker.setSelectedColor((Color)anno.getBackgroundPaint());
        	    fontEditor.setEditFont(anno.getFont());
        	}
        }
    }
}
