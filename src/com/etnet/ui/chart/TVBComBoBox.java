package com.etnet.ui.chart;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Vector;

import com.etnet.ui.componets.SteppedComboBox;
import com.etnet.ui.componets.SteppedComboBoxUI;

public class TVBComBoBox extends SteppedComboBox {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private TVBComboBoxUI boxUI;
    private Font editorBaseFont;

    @SuppressWarnings("unchecked")
    public TVBComBoBox(Vector items) {
        super(items);
        boxUI = new TVBComboBoxUI(true);
        setUI(boxUI);
    }

    public Dimension getPopupSize() {
        popupWidth = (int) (basePopupWidth * TableLayout.ratio);
        Dimension size = getSize();
        if (popupWidth < this.getWidth())
            popupWidth = this.getWidth();
        return new Dimension(popupWidth, size.height);
    }

    public void setPopupBackground(Color color) {
        boxUI.setPopupBackground(color);
    }

    public void setEditorBaseFont(Font editorBaseFont) {
        this.editorBaseFont = editorBaseFont;
    }

    public void setFont(Font font) {
        super.setFont(font);
        Font newFont;
        if (editorBaseFont != null) {
            newFont = new Font(editorBaseFont.getName(), editorBaseFont.getStyle(),
                    (int) (editorBaseFont.getSize() * TableLayout.ratio));
            this.getEditor().getEditorComponent().setFont(newFont);
        }
    }

    private class TVBComboBoxUI extends SteppedComboBoxUI {
        private boolean separatEditorFont;

        public TVBComboBoxUI(boolean separatEditorFont) {
            this.separatEditorFont = separatEditorFont;
        }

        public PropertyChangeListener createPropertyChangeListener() {
            if (separatEditorFont) {
                return new SeparatEditorFontListener();
            } else {
                return super.createPropertyChangeListener();
            }
        }

        public class SeparatEditorFontListener extends MetalPropertyChangeListener {
            public void propertyChange(PropertyChangeEvent e) {
                if (e.getPropertyName().equals("font")) {
                    listBox.setFont(comboBox.getFont());
                    isMinimumSizeDirty = true;
                    comboBox.validate();
                } else {
                    super.propertyChange(e);
                }
            }
        }

        public void setPopupBackground(Color color) {
            this.popup.getList().setBackground(color);
        }
    }

}
