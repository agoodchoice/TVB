package com.etnet.ui.componets;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Vector;

import javax.swing.ComboBoxModel;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.plaf.ComboBoxUI;

import com.etnet.client.IQController;
import com.etnet.ui.chart.IQChartScreen;
import com.etnet.ui.util.PinYinSearchHelper.PinYinSearchScreen;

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

public class SteppedComboBox extends JComboBox implements Resizable {
    protected int popupWidth;
    protected int basePopupWidth;
    protected boolean isResize = false;
    protected int screenType;
    double ratio = 1.0;

    public boolean isResize() {
        return isResize;
    }

    public void setResize(boolean isResize) {
        this.isResize = isResize;
    }

    public void setRatio(double ratio) {
		this.ratio = ratio;
	}

	public SteppedComboBox(int width, int height) {
        super();
        setUI(new SteppedComboBoxUI(false, true, width, height));
        popupWidth = 0;
    }

    public SteppedComboBox() {
        super();
        setUI(new SteppedComboBoxUI());
        popupWidth = 0;
    }

    public JButton getClickButton() {
        return ((SteppedComboBoxUI) this.getUI()).getClickButton();
    }

    public void setListBorderColor(Color color) {
        ((SteppedComboBoxUI) this.getUI()).setListBorderColor(color);
    }

    public SteppedComboBox(ComboBoxModel aModel) {
        super(aModel);
        setUI(new SteppedComboBoxUI());
        popupWidth = 0;
    }

    public SteppedComboBox(final Object[] items) {
        super(items);
        setUI(new SteppedComboBoxUI());
        popupWidth = 0;
    }

    public SteppedComboBox(Vector items) {
        super(items);
        setUI(new SteppedComboBoxUI());
        popupWidth = 0;
    }

    public void setPopupWidth(int width) {
        popupWidth = width;
        basePopupWidth = width;
    }
    
    /* screenType: 
     *    0   - default
     *    1   - chart layout ratio
     *    2   - IQ embedded frame layout ratio
     *    3   - IQ Popup screen fixed layout ratio 
     */
    public void setPopupWidth(int width, int screenType) {
        popupWidth = width;
        basePopupWidth = width;
        this.screenType = screenType;
    }

    public void setPopupLeftAlign(boolean isLeft) {
        ComboBoxUI ui = this.getUI();
        if ((ui != null) && (ui instanceof SteppedComboBoxUI)) {
            ((SteppedComboBoxUI) ui).setPopupLeftAlign(isLeft);
        }
    }

    public Dimension getPopupSize() {
        //popupWidth = (int) (basePopupWidth * TableLayout.xRatio);
        //if (screen instanceof IQChartScreen || screen instanceof PinYinSearchScreen) {
//        if (com.etnet.ui.chart.TableLayout.xRatio != 1.0) {
//            popupWidth = (int) (basePopupWidth * com.etnet.ui.chart.TableLayout.xRatio);
//        } else if (TableLayout.xRatio != 1.0) {
//            popupWidth = (int) (basePopupWidth * TableLayout.xRatio);
//        } else {
//            popupWidth = (int) (basePopupWidth * IQController.ratio);
//        }
        
        if (screenType == 1) {
            popupWidth = (int) (basePopupWidth * com.etnet.ui.chart.TableLayout.xRatio);
        } else if (screenType == 2) {
            popupWidth = (int) (basePopupWidth * TableLayout.xRatio);
        } else if (screenType == 3) {
            popupWidth = (int) (basePopupWidth * IQController.monitorRatio);
        } else {
            popupWidth = (int) (basePopupWidth * TableLayout.xRatio);
        }
        
        Dimension size = getSize();
        if (popupWidth < 1)
            popupWidth = size.width;
        return new Dimension(popupWidth, size.height);
    }

    public void setColor(Color ableColor, Color disableColor) {
        ((SteppedComboBoxUI) getUI()).setColor(ableColor, disableColor);
    }

    Font baseFont = null;

    public void setFont(Font font) {
        if (baseFont == null)
            baseFont = font;
        super.setFont(font);
    }

    public Font getBaseFont() {
        return baseFont;
    }

    public void setBaseFont(Font baseFont) {
        this.baseFont = baseFont;
    }

    private int index = -1;

    /** Add the key "enter" function */
    public void addEnterKey(final List<Integer> list) {
        final JTextField textField = (JTextField) this.getEditor().getEditorComponent();
        textField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent event) {
                int key = event.getKeyCode();
                if ((key == KeyEvent.VK_ENTER) && (textField.getText().equals(""))) {
                    if (index < list.size() - 1) {
                        index++;

                    } else {
                        index = 0;
                    }
                    if (index < list.size()) {
                        setSelectedIndex(list.get(index));
                    }
                }
            }
        });
    }

    /** Add the key 2, 8 function */
    public void initKey() {
        InputMap inputMap = this.getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD2, 0), inputMap.get(KeyStroke
                .getKeyStroke(KeyEvent.VK_DOWN, 0)));
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD8, 0), inputMap.get(KeyStroke
                .getKeyStroke(KeyEvent.VK_UP, 0)));
        // System.out.println("down : " + inputMap.get(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0)));
        // System.out.println("up : " + inputMap.get(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0)));

    }
}