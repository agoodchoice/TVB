package com.etnet.ui.chart.tvchart;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Vector;

import com.etnet.ui.chart.commchart.panel.ResizeInterface;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.componets.SteppedComboBox;
import com.etnet.ui.componets.SteppedComboBoxUI;
import com.etnet.ui.util.PinYinSearchHelper;

public abstract class TVComBoBox extends SteppedComboBox implements ResizeInterface {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private TVBComboBoxUI boxUI;
    private Font editorBaseFont;
    private double ratio = 1;

    @SuppressWarnings("unchecked")
    public TVComBoBox(Vector items) {
        super(items);
        boxUI = new TVBComboBoxUI(true);
        setUI(boxUI);
    }
    
    abstract public void setFocus();
    abstract public void clearData();
    abstract public void setTextColor(Color color, Color bgColor);
    
    abstract public void setText(String codeText);
    
    abstract public void refreshComboBoxData(final Vector<String> underlyCodeVector,
			final PinYinSearchHelper pinYinSearchHelper);
    
    abstract public IQTextField getTextField();

	
    public Dimension getPopupSize() {
        popupWidth = (int) (basePopupWidth * ratio);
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

    public void refreshFont() {
    	Font baseFont = this.getBaseFont();
    	if(baseFont != null) {
	        Font f = new Font(baseFont.getName(), baseFont.getStyle(), (int) (baseFont.getSize() * ratio));
	        this.setFont(f);
    	}
	}
    
    public void setFont(Font font) {
        super.setFont(font);
        Font newFont;
        if (editorBaseFont != null) {
            newFont = new Font(editorBaseFont.getName(), editorBaseFont.getStyle(),
                    (int) (editorBaseFont.getSize() * ratio));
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

    public void setRatio(double ratio, double ratio2, double ratio3) {
        this.ratio = ratio;
    }

}
