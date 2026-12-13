/**
 * 
 */
package com.etnet.ui.chart.drawtools;

import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.font.TextAttribute;
import java.util.Hashtable;
import java.util.Map;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.border.Border;

import com.etnet.client.IQController;
import com.etnet.ui.chart.TableLayout;
import com.etnet.ui.chart.resource.SystemProperty;

/**
 * @author Shine
 */
public class ETFontEditor extends JPanel {
    private static final long serialVersionUID = -1742594650770923663L;
    private static final Border SingleLineBorder = BorderFactory.createLineBorder(Color.gray);

    public static final String EditingFontKey = "Editing Font Key";
    static double autoResizeRatio = IQController.monitorRatio;
    public static final Font DefaultFont = new Font("Arial", Font.PLAIN, (int)(12*autoResizeRatio));

    public static final Integer[] SIZES = new Integer[45];
    static {
        for (int i = 0; i < SIZES.length; i++) {
            SIZES[i] = i + 8;
        }
    }
    private Font editingFont;

    private JComboBox fontSizeSelector;
    private JButton bold;
    private JButton italic;
    private JButton underline;

    Font lastFont = DefaultFont;

    public ETFontEditor() {
        fontSizeSelector = new JComboBox(SIZES);
        fontSizeSelector.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                Font newFont = getEditedFont();
                firePropertyChange(EditingFontKey, lastFont, newFont);
                lastFont = newFont;
            }
        });

        bold = createButton("B", null);
        bold.setFont(DefaultFont.deriveFont(Font.BOLD));
        italic = createButton("I", null);
        italic.setFont(DefaultFont.deriveFont(Font.ITALIC + Font.BOLD));
        underline = createButton("U", null);
        Map<TextAttribute, Object> map = new Hashtable<TextAttribute, Object>();
        map.put(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON);
        underline.setFont(DefaultFont.deriveFont(map).deriveFont(Font.BOLD));
        ActionListener fontStyleBtnListener = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                AbstractButton btn = (AbstractButton) e.getSource();
                btn.setSelected(!btn.isSelected());
                updateBtnStyle();
                Font newFont = getEditedFont();
                firePropertyChange(EditingFontKey, lastFont, newFont);
                lastFont = newFont;
            }
        };
        bold.addActionListener(fontStyleBtnListener);
        italic.addActionListener(fontStyleBtnListener);
        underline.addActionListener(fontStyleBtnListener);

        this.setLayout(new TableLayout(new double[][] { { 0, TableLayout.FILL, 2*autoResizeRatio, 20*autoResizeRatio, 2*autoResizeRatio, 20*autoResizeRatio, 2*autoResizeRatio, 20*autoResizeRatio, 0 },
                { 0, TableLayout.FILL, 0 } }));
        this.add(fontSizeSelector, "1, 1");
        this.add(bold, "3, 1");
        this.add(italic, "5, 1");
        this.add(underline, "7, 1");
        this.setOpaque(false);

        setEditFont(null);
        
        Font font = SystemProperty.getSystemFont();
        fontSizeSelector.setFont(new Font(font.getName(), Font.BOLD, (int)((font.getSize() )*autoResizeRatio)));
    }

    private void updateBtnStyle() {
        if (bold.isSelected()) {
            bold.setBorder(SingleLineBorder);
            bold.setOpaque(true);
        } else {
            bold.setBorder(null);
            bold.setOpaque(false);
        }
        if (italic.isSelected()) {
            italic.setBorder(SingleLineBorder);
            italic.setOpaque(true);
        } else {
            italic.setBorder(null);
            italic.setOpaque(false);
        }
        if (underline.isSelected()) {
            underline.setBorder(SingleLineBorder);
            underline.setOpaque(true);
        } else {
            underline.setBorder(null);
            underline.setOpaque(false);
        }
    }

    protected JButton createButton(String text, String cmd) {
        JButton result = new JButton(text);
        result.setFocusPainted(false);
        result.setMargin(new Insets(0, 0, 0, 0));
        result.setOpaque(false);
        result.setBorder(null);
        result.setBackground(Color.white);
        if (cmd != null) {
            result.setActionCommand(cmd);
        }
        return result;
    }

    public Font getEditedFont() {
        Font result = editingFont.deriveFont(getSelectedStyle(), getSelectedSize());
        if (underline.isSelected()) {
            Map<TextAttribute, Object> map = new Hashtable<TextAttribute, Object>();
            map.put(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON);
            result = result.deriveFont(map);
        } else {
            Map<TextAttribute, Object> map = new Hashtable<TextAttribute, Object>();
            map.put(TextAttribute.UNDERLINE, Integer.valueOf(-1));
            result = result.deriveFont(map);
        }
        return result;
    }

    public void setEditFont(Font font) {
        if (font == null) {
            font = DefaultFont;
        }
        this.editingFont = font;
        lastFont = font;
        bold.setSelected(font.isBold());
        italic.setSelected(font.isItalic());
        underline.setSelected(font.getAttributes().get(TextAttribute.UNDERLINE) == TextAttribute.UNDERLINE_ON);
        fontSizeSelector.setSelectedItem(Integer.valueOf(font.getSize()));
        updateBtnStyle();
    }

    public int getSelectedStyle() {
        if (this.bold.isSelected() && this.italic.isSelected()) {
            return Font.BOLD + Font.ITALIC;
        }
        if (this.bold.isSelected()) {
            return Font.BOLD;
        }
        if (this.italic.isSelected()) {
            return Font.ITALIC;
        } else {
            return Font.PLAIN;
        }
    }

    public int getSelectedSize() {
        final Integer selected = (Integer) this.fontSizeSelector.getSelectedItem();
        if (selected != null) {
            return selected.intValue();
        } else {
            return 10;
        }
    }

    public JButton getBold() {
        return bold;
    }

    public void setBold(JButton bold) {
        this.bold = bold;
    }

    public void removeFontSizeEditor() {
        this.remove(getFontSizeSelector());
        ((TableLayout) this.getLayout()).setColumn(1, 0);
        ((TableLayout) this.getLayout()).setColumn(2, 0);
    }

    public JComboBox getFontSizeSelector() {
        return fontSizeSelector;
    }

    public void setFontSizeSelector(JComboBox fontSizeSelector) {
        this.fontSizeSelector = fontSizeSelector;
    }

    public JButton getItalic() {
        return italic;
    }

    public void setItalic(JButton italic) {
        this.italic = italic;
    }

    public JButton getUnderline() {
        return underline;
    }

    public void setUnderline(JButton underline) {
        this.underline = underline;
    }

}
