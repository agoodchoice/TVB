package com.etnet.ui.chart.drawtools;

import java.awt.BasicStroke;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.event.CaretEvent;
import javax.swing.event.CaretListener;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.PlainDocument;


import com.etnet.client.IQController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.TableLayout;
import com.etnet.ui.chart.commchart.panel.composite.bean.EditorToolInfo;
import com.etnet.ui.formatter.Util;
import javax.swing.SwingUtilities;
import java.awt.event.WindowEvent;
import java.awt.event.WindowFocusListener;

public class LevelLineEditor extends JPanel {

    private static final long serialVersionUID = -9069580248592797302L;
    public static final String KEY_Font = "Style_Prop_Font";
    public static final String KEY_Foreground = "Style_Prop_Foreground";
    public static final String KEY_Background = "Style_Prop_Background";
    public static final String KEY_WindowVisible = "Window_Visible";

    private JLabel tipFontSize;
    private JLabel tipTextColor;
    private JLabel tipLineStyle;
    private JLabel tipLineWidth;
    
    // protected ETFontEditor fontEditor;
    private JTextField valueEditor;
    // protected EtnetColorPickerBox backgroundColorPicker;
    protected EtnetColorPickerBox foregroundColorPicker;
    private FloatLevelLineEditor floatLevelLineEditor;
    JComboBox lineStylePicker = null;
    JComboBox lineWidthPicker = null;
    
    private java.awt.event.ItemListener itemListener;
    boolean setSelectedItembyManual = true;
    public static final String LineWidthPicker_Cfg = "LineWidthPicker";
    public static final String Prop_Cfg = "Prop_Cfg_Change";
    
    double autoResizeRatio = IQController.monitorRatio;
    JDialog dialog;
    
    int dp = -1;
    
    public void setDp(int dp) {
    	this.dp = dp;
    }
    
    public boolean isVisible() {
    	boolean visible = false;
    	if(dialog != null) {
    		visible = dialog.isVisible();
    		
    	}
    	
        return visible;
    }
    
    public LevelLineEditor(FloatLevelLineEditor floatLevelLineEditor) {
        this.floatLevelLineEditor = floatLevelLineEditor;
        initGui();
        moreInit();
    }

    protected void initGui() {
        valueEditor = new JTextField();
        valueEditor.setEditable(true);
        valueEditor.setEnabled(true);
        
        valueEditor.setDocument(new DoubleDocument());
       // valueEditor.setDcoument(new DoubleDocument());

        
        ActionListener ll= new ActionListener() {
            public void actionPerformed(ActionEvent e) {
            	//firePropertyChange(KEY_Foreground, evt.getOldValue(), evt.getNewValue());
//            	Double a = 23d;
//            	Double b = 24d;
//            	LevelLineEditor.this.firePropertyChange(TextStyleEditor.KEY_Value, a, b);
//            	
            	// only can input . and number. 
            	String str = valueEditor.getText();
            	if(str != null && str.length() > 0) { 
            		Double value = Double.valueOf(valueEditor.getText());
            		//KEY_LineStyle
            		LevelLineEditor.this.firePropertyChange(TextStyleEditor.KEY_Value, null, value);
            	}
                
           //     Color clr = Color.RED;
            //	firePropertyChange(KEY_Foreground, null, clr);
            }
        };
        
        valueEditor.addActionListener(ll);
        
        
        foregroundColorPicker = new EtnetColorPickerBox(false, floatLevelLineEditor);
        
        // backgroundColorPicker = new EtnetColorPickerBox(true, floatLevelLineEditor);
        
        
        BasicStroke stroke = null;//(BasicStroke) bean.stroke;
//        stroke = new BasicStroke(1.0f, 
//                BasicStroke.CAP_BUTT, 
//                BasicStroke.JOIN_MITER, 
//                10.0f, 
//                10.0f,
//                0.0f);
        
        stroke =new BasicStroke(1.5f);
        valueEditor.setText("1.5");
        
        tipFontSize = new JLabel("Value:");
        tipTextColor = new JLabel("Color:");
        // Stroke. 
        tipLineStyle = new JLabel("Style:");
        tipLineWidth = new JLabel("width:");
        
        lineStylePicker = AppCommon.createLineTypeSelector();
        lineWidthPicker = AppCommon.createLineWidthSelector();
        lineStylePicker.putClientProperty(LineWidthPicker_Cfg, lineWidthPicker);
        
        if (stroke != null) {
            int lineStyleIndex = StrokeManager.getLineTypeIndex(stroke);

            lineStylePicker.setSelectedIndex(lineStyleIndex);

            lineWidthPicker
                    .setModel(new DefaultComboBoxModel(StrokeManager.getAvailableWidthStroke(lineStyleIndex)));

            int lineWidthIndex = (int) stroke.getLineWidth() - 1;

            // put it in another process...
            lineWidthPicker.setSelectedIndex(lineWidthIndex);

            int temp = lineWidthPicker.getSelectedIndex();

        }
        
        this.setLayout(new TableLayout(new double[][] { { 2*autoResizeRatio, 55*autoResizeRatio, 4*autoResizeRatio, 70*autoResizeRatio, 4*autoResizeRatio, 
        	70*autoResizeRatio, 4*autoResizeRatio, 65*autoResizeRatio, 2*autoResizeRatio }, 
        	{ 2*autoResizeRatio, 20*autoResizeRatio, 4*autoResizeRatio, 20*autoResizeRatio, 2*autoResizeRatio } }));
        this.add(tipFontSize, "1, 1");
        this.add(tipTextColor, "3, 1");
        this.add(tipLineStyle, "5, 1");
        this.add(tipLineWidth, "7, 1");

        this.add(valueEditor, "1, 3");
        this.add(foregroundColorPicker, "3, 3");
        this.add(lineStylePicker, "5, 3");
        this.add(lineWidthPicker, "7, 3");
    }

    protected void moreInit() {
    	this.setSelectedItembyManual = true;
    	
        itemListener = new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent e) {
                if (!setSelectedItembyManual ) {
                    return;
                }

                Component component = (Component) e.getSource();
                if (component instanceof JComboBox) {
                    JComboBox lineStylePicker = (JComboBox) e.getSource();
                    JComboBox lineWidthPicker = (JComboBox) lineStylePicker.getClientProperty(LineWidthPicker_Cfg);
                    if (lineWidthPicker != null) {

                        int style = lineStylePicker.getSelectedIndex();
                        int lineWidthIndex = lineWidthPicker.getSelectedIndex();

                        lineWidthPicker
                                .setModel(new DefaultComboBoxModel(StrokeManager.getAvailableWidthStroke(style)));

                        setSelectedItembyManual = false;
                        if (lineWidthIndex < lineWidthPicker.getItemCount()) {
                            lineWidthPicker.setSelectedIndex(lineWidthIndex);
                        } else {
                            lineWidthPicker.setSelectedIndex(0);
                        }
                        
                        setSelectedItembyManual = true;
                    }
                    
                	// KEY_LineStyle
                    // stroke = (BasicStroke) ((JComboBox) components[indexComp + 1]).getSelectedItem();
                    
                    if(LevelLineEditor.this.lineWidthPicker != null) {
                    	BasicStroke stroke = (BasicStroke) LevelLineEditor.this.lineWidthPicker.getSelectedItem();
                    	LevelLineEditor.this.firePropertyChange(TextStyleEditor.KEY_LineStyle, null, stroke);
                    }

                }

                //below two lines to notify the Parent Panel to draw Annonation again.
                //List<Tuple.C3<String, StyleBean, Object>> Rs = getRs();
               // firePropertyChange(Prop_Cfg, oldCfg, Rs);
                
            }
        };

        
        PropertyChangeListener styleChangeListener = new PropertyChangeListener() {

            public void propertyChange(PropertyChangeEvent evt) {
                if (evt.getSource() == foregroundColorPicker) {
                    firePropertyChange(KEY_Foreground, evt.getOldValue(), evt.getNewValue());
                } else if (evt.getSource() == null) {
                    firePropertyChange(KEY_Background, evt.getOldValue(), evt.getNewValue());
                } else if (evt.getSource() == valueEditor) {
                    firePropertyChange(KEY_Font, evt.getOldValue(), evt.getNewValue());
                }
            }
        };
        
        foregroundColorPicker.addPropertyChangeListener(EtnetColorPickerBox.SELECTEDCOLOR, styleChangeListener);
        
        
        // fontEditor.addPropertyChangeListener(ETFontEditor.EditingFontKey, styleChangeListener);

        lineStylePicker.addItemListener(itemListener);
        lineWidthPicker.addItemListener(itemListener);
    }


    
    private String getFormatValueStr(double y1Value) {
        int noOfDecimal = 0;
        if (y1Value >= 1000) {
            noOfDecimal = 0;
        } else if (y1Value >= 10) {
            noOfDecimal = 2;
        } else {
            noOfDecimal = 3;
        }
        
        if(this.dp > 0) {
        	noOfDecimal =  this.dp;
        }
        
        String retVal = Util.formatDecimal(y1Value, noOfDecimal);
        
        // retVal = "1800.10";
        if(retVal != null ) {
        	while(retVal.indexOf(".") > 0 && retVal.endsWith("0")) {
        		retVal = retVal.substring(0, retVal.length() -1);
        		if(retVal.endsWith(".")) {
        			retVal = retVal.substring(0, retVal.length() -1);
        		}
        	}
        }
		
        return retVal;
    }

    public void setEditStyle(String value, Color foreground, BasicStroke stroke) {
    	
    	valueEditor.setText("" + value);
        foregroundColorPicker.setSelectedColor(foreground);
    }

    public Color getEditedForeground() {
        return foregroundColorPicker.getSelectedColor();
    }

    public Color getEditedBackground() {
        return  null;
    }

    public String getValue() {
        return valueEditor.getText();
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

    public static boolean isDescendingFrom(Component a,Component b) {
        if(a == b || a == null) {
            return true;
        }
        
        for(Container p = a.getParent();p!=null;p=p.getParent()){
            if(p == b) {
                return true;
            }
        }
        
        return false;
    }

    public void show(JComponent invoke, int x, int y, boolean focusableState) {
        hide();
        setFont();
        setText();
        if (dialog == null) {
            dialog = new JDialog(getWindow(invoke));
            
            
          
            this.setFocusable(true);
            dialog.setTitle(ResManager.getText("TVB_DrawSetup"));
            dialog.getContentPane().add(this);
            dialog.pack();
            dialog.addWindowListener(new WindowAdapter() {
                public void windowClosed(WindowEvent e) {
                    firePropertyChange(KEY_WindowVisible, Boolean.TRUE, Boolean.FALSE);
                  //  isEditingAnnonation = false;
                }
            });
            
            dialog.addWindowFocusListener(new WindowFocusListener() {
                public void windowGainedFocus(WindowEvent e) {
                }
                public void windowLostFocus(WindowEvent e) {
                  if (isDescendingFrom(e.getOppositeWindow(), dialog)) {
                    return;
                  }
                  dialog.setVisible(false);
                }
              });

        }
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        if (isCloseable()) {
            dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        }
        
//        dialog = new JPopupMenu() {
//            @Override
//            public void menuSelectionChanged(boolean isIncluded) {
//                return;
//            }
//        };
//        
      //  dialog.setOpaque(false);
        //dialog.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        //dialog.add(textField);
        //dialog.add(this);
        //dialog.pack();
        
        Point p = invoke.getLocationOnScreen();
        dialog.setLocation(p.x + x, p.y + y - dialog.getHeight());
        dialog.setFocusable(true);
        // focusableState = true;
        dialog.setFocusableWindowState(focusableState);
        dialog.setVisible(true);
       // valueEditor.setfo
        dialog.requestFocusInWindow();
        dialog.requestFocus();
        valueEditor.requestFocusInWindow();
        valueEditor.requestFocus();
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
        tipLineStyle.setFont(font);
        tipLineWidth.setFont(font);
    }

    public void setText() {
        tipFontSize.setText(ResManager.getText("DrawTextToolValue") + ":");
        tipTextColor.setText(ResManager.getText("DrawTextToolLineFg") + ":");
        
        tipLineStyle.setText(ResManager.getText("DrawTextToolTextStyle") + ":");
        tipLineWidth.setText(ResManager.getText("DrawTextToolWidth") + ":");
    }

    public void initByEditorToolInfo(EditorToolInfo editorInfo) {
    	this.dp  = editorInfo.getDp();
    	this.valueEditor.setText("" + getFormatValueStr(editorInfo.getValue()));
        this.foregroundColorPicker.setSelectedColor(editorInfo.getFgColor());
        BasicStroke stroke = (BasicStroke) editorInfo.getStoke();
        
        
        
        if (stroke != null) {
            int lineStyleIndex = StrokeManager.getLineTypeIndex(stroke);

            lineStylePicker.setSelectedIndex(lineStyleIndex);

            lineWidthPicker
                    .setModel(new DefaultComboBoxModel(StrokeManager.getAvailableWidthStroke(lineStyleIndex)));

            int lineWidthIndex = (int) stroke.getLineWidth() - 1;

            // put it in another process...
            lineWidthPicker.setSelectedIndex(lineWidthIndex);

        }
        
//        int lineWidthIndex = (int)stroke.getLineWidth();
//        
//        if (lineWidthIndex < lineWidthPicker.getItemCount()) {
//            lineWidthPicker.setSelectedIndex(lineWidthIndex);
//        } else {
//            lineWidthPicker.setSelectedIndex(0);
//        }
        
        //this.lineWidthPicker.setSelectedIndex(editorInfo.getStoke());
        
        //this.backgroundColorPicker.setSelectedColor(editorInfo.getBgColor());
        //fontEditor.setEditFont(editorInfo.getFont());
        if (!editorInfo.isOpaque()) {
           // this.backgroundColorPicker.setSelectedColor(null);
        }
    }
    
}

class NumberTextFieldDocument extends PlainDocument implements KeyListener, CaretListener {

    int integerLength = -1;
    int fractionLength = -1;
    double MaxValue, MinValue;
    boolean useBound = false;
    String correctValue = "";
    private int caretposold;
    private int caretpos;

    /**
    * 
    *
    */
    public NumberTextFieldDocument() {
        super();
    }

    /**
     * @param maxValue
     * @param minValue
     */
    public NumberTextFieldDocument(double maxValue, double minValue) {
        super();
        setBound(maxValue, minValue);
    }

    /**
     * @param integerLength
     * @param fractionLength
     */
    public NumberTextFieldDocument(int integerLength, int fractionLength) {
        super();
        setLength(integerLength, fractionLength);
    }

    /**
     * @param integerLength
     * @param fractionLength
     */
    public void setLength(int integerLength, int fractionLength) {
        if (integerLength < 1 || fractionLength < 0) {
            // Error
        } else {
            this.integerLength = integerLength;
            this.fractionLength = fractionLength;
        }
    }

    /**
     * @param maxValue
     * @param minValue
     */
    public void setBound(double maxValue, double minValue) {
        if (maxValue < minValue)
            return;
        MaxValue = maxValue;
        MinValue = minValue;
        useBound = true;
    }

    public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {

        String oldtxt = getText(0, getLength());
        String newtxt = oldtxt.substring(0, offs) + str + oldtxt.substring(offs);
        boolean strRight = testString(oldtxt);
        boolean newtxtRight = testString(newtxt);
        if (strRight && !newtxtRight) {
            return;
        } else if (!strRight && !newtxtRight) {
            int rlen = correctValue.length();
            int flen = oldtxt.length();
            int sublen = rlen - flen;
            for (int i = 0; i < flen; i++) {
                String substr = correctValue.substring(0, i) + correctValue.substring(i + sublen);
                if (substr.equals(oldtxt)) {
                    super.insertString(i, correctValue.substring(i, i + sublen), a);
                    correctValue = String.copyValueOf(getText(0, getLength()).toCharArray());
                    return;
                }
            }
            return;
        }

        super.insertString(offs, str, a);
        correctValue = String.copyValueOf(getText(0, getLength()).toCharArray());

    }

    public void caretUpdate(CaretEvent e) {
        caretposold = caretpos;
        caretpos = e.getDot();
        // System.out.print(" " + caretpos);
    }

    public void keyTyped(KeyEvent e) {

    }

    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE || e.getKeyCode() == KeyEvent.VK_DELETE) {
            JTextField field = (JTextField) e.getSource();
            try {
                String nowtxt = getText(0, getLength());
                String selecttxt = field.getSelectedText();
                if (correctValue == null || (selecttxt != null && selecttxt.equals(correctValue))) {
                    correctValue = null;
                    return;
                }
                if (!testString(nowtxt)) {
                    int nowpos = caretposold - caretpos == correctValue.length() - nowtxt.length() ? caretposold
                            : caretpos;
                    remove(0, getLength());
                    insertString(0, correctValue, null);
                    field.setCaretPosition(nowpos);
                } else {
                    correctValue = nowtxt;
                }
            } catch (BadLocationException e1) {
                System.out.println(e1);
            }
        }
    }

    public void keyReleased(KeyEvent e) {
        if (getLength() == 0) {
            return;
        }
        if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE || e.getKeyCode() == KeyEvent.VK_DELETE) {
            JTextField field = (JTextField) e.getSource();
            try {
                String nowtxt = getText(0, getLength());
                String selecttxt = field.getSelectedText();
                if (correctValue == null || (selecttxt != null && selecttxt.equals(correctValue))) {
                    correctValue = null;
                    return;
                }
                if (!testString(nowtxt)) {
                    int nowpos = caretposold - caretpos == correctValue.length() - nowtxt.length() ? caretposold
                            : caretpos;
                    remove(0, getLength());
                    insertString(0, correctValue, null);
                    field.setCaretPosition(nowpos);
                } else {
                    correctValue = nowtxt;
                }
            } catch (BadLocationException e1) {
                System.out.println(e1);
            }
        }
    }

    private boolean testString(String waitfortest) {
        int dotindex = waitfortest.indexOf(" . ");
        int strLength = waitfortest.length();
        if (integerLength != -1 && fractionLength != -1) {
            if (fractionLength == 0 && dotindex >= 0) {
                return false;
            }
            if (dotindex > 0 && dotindex != strLength - 1) {
                String[] splitstrs = waitfortest.split(" \\. ");
                if (splitstrs.length != 2) { // impossible
                    return false;
                } else if (splitstrs[0].length() > integerLength || splitstrs[1].length() > fractionLength) {
                    return false;
                }
            } else if ((dotindex == 0 && strLength > fractionLength + 1)
                    || (dotindex == strLength - 1 && strLength > integerLength + 1)
                    || (dotindex < 0 && strLength > integerLength)) {
                return false;
            }
        }

        waitfortest = waitfortest.toLowerCase();

        // if (waitfortest.indexOf( " " ) >= 0 || waitfortest.indexOf( " d " )
        // >= 0 || waitfortest.indexOf( " f " ) >= 0
        // ) {
        // return false ;
        // }

        if (waitfortest.indexOf(" ") >= 0 || waitfortest.indexOf("d") >= 0 || waitfortest.indexOf("f") >= 0
                || waitfortest.indexOf(".") <= 0) {
            return false;
        }

        waitfortest = waitfortest.trim();

        if (waitfortest.length() > 7) {
            return false;
        }

        try {
            if (dotindex == 0) {
                waitfortest = " 0 " + waitfortest;
            }
            double num = Double.parseDouble(waitfortest);
            if (useBound && (num > MaxValue || num < MinValue)) {
                return false;
            }
        } catch (Exception e) {
            return false;
        }
        return true;
    }
}

class DoubleDocument extends PlainDocument {
	
	private static final long serialVersionUID = 1L;
	private String reg = "^[0-9]+([.]{1}[0-9]+){0,1}$";
	public void insertString(int offset, String s, AttributeSet attributeSet)
			throws BadLocationException {
 
		if (offset == 0 && s.equals(".")) {
 
			Toolkit.getDefaultToolkit().beep();
			return;
		}
		String str = this.getText(0, this.getLength()) + s;
		int i = this.getText(0, this.getLength()).indexOf(".");
		if (i == -1 && str.endsWith(".")) {
			super.insertString(offset, s, attributeSet);
			return;
		}
		if (str.matches(reg)) {
			super.insertString(offset, s, attributeSet);
		} else {
			Toolkit.getDefaultToolkit().beep();
		}
	}
}


