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
import com.etnet.ui.chart.EllipseAnnotation;
import com.etnet.ui.chart.LevelLineAnnotation;
import com.etnet.ui.chart.TableLayout;
import com.etnet.ui.chart.commchart.panel.composite.bean.EditorToolInfo;
import com.etnet.ui.formatter.Util;
import javax.swing.SwingUtilities;
import java.awt.event.WindowEvent;
import java.awt.event.WindowFocusListener;

public class EllipseAnnotationEditor extends JPanel {
	//	LevelLineEditor
    private static final long serialVersionUID = -9069580248592797302L;
    public static final String KEY_Font = "Style_Prop_Font";
    public static final String KEY_Foreground = "Style_Prop_Foreground";
    public static final String KEY_Background = "Style_Prop_Background";
    public static final String KEY_WindowVisible = "Window_Visible";

    private JLabel tipBgColor;
    private JLabel tipTextColor;
    private JLabel tipLineStyle;
    private JLabel tipLineWidth;
    
    // protected ETFontEditor fontEditor;
    //private JTextField valueEditor;
    // protected EtnetColorPickerBox backgroundColorPicker;
    protected EtnetColorPickerBox_Multi foregroundColorPicker;
    protected EtnetColorPickerBox_Multi backgroundColorPicker;
    private FloatEllipseAnnotationEditor editor;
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
    


    
    public EllipseAnnotationEditor(FloatEllipseAnnotationEditor editor) {
        this.editor = editor;
        initGui();
        moreInit();
    }

    protected void initGui() {
    	// backgroundColorPicker = new EtnetColorPickerBox(true, editor);
    	// public static EtnetColorPickerBox_Multi createColorPicker(Color c, Color defult, boolean isAlpha,PropertyChangeListener styleChangeListener) {
        
        // backgroundColorPicker.setDefaultColor(EllipseAnnotation.bgPaint_default);
        // foregroundColorPicker.setDefaultColor(EllipseAnnotation.paint_default);

    	backgroundColorPicker = EtnetColorPickerBox_Multi.createColorPicker(Color.BLACK, EllipseAnnotation.bgPaint_default, true);
    	
        foregroundColorPicker = EtnetColorPickerBox_Multi.createColorPicker(Color.BLACK, EllipseAnnotation.paint_default, false);
        
        BasicStroke stroke = null;//(BasicStroke) bean.stroke;
        
        stroke =new BasicStroke(1.5f);
    
        
        tipBgColor = new JLabel("Bg Color:");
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
        
        this.setLayout(new TableLayout(new double[][] { { 4*autoResizeRatio, 70*autoResizeRatio, 4*autoResizeRatio, 70*autoResizeRatio, 4*autoResizeRatio, 
        	70*autoResizeRatio, 4*autoResizeRatio, 65*autoResizeRatio, 2*autoResizeRatio }, 
        	{ 2*autoResizeRatio, 20*autoResizeRatio, 4*autoResizeRatio, 20*autoResizeRatio, 2*autoResizeRatio } }));
        this.add(tipTextColor, "1, 1");
        this.add(tipBgColor, "3, 1");
        this.add(tipLineStyle, "5, 1");
        this.add(tipLineWidth, "7, 1");

        this.add(foregroundColorPicker, "1, 3");
        this.add(backgroundColorPicker, "3, 3");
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
                    
                    if(EllipseAnnotationEditor.this.lineWidthPicker != null) {
                    	BasicStroke stroke = (BasicStroke) EllipseAnnotationEditor.this.lineWidthPicker.getSelectedItem();
                    	EllipseAnnotationEditor.this.firePropertyChange(TextStyleEditor.KEY_LineStyle, null, stroke);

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
                } else if (evt.getSource() == backgroundColorPicker) {
        
                    firePropertyChange(KEY_Background, evt.getOldValue(), evt.getNewValue());
                }                
            }
        };
        
        foregroundColorPicker.addPropertyChangeListener(EtnetColorPickerBox.SELECTEDCOLOR, styleChangeListener);
        backgroundColorPicker.addPropertyChangeListener(EtnetColorPickerBox.SELECTEDCOLOR, styleChangeListener);
        
        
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

    public void setEditStyle(Color background, Color foreground, BasicStroke stroke) {
    	
    	backgroundColorPicker.setSelectedColor(background);
    	

        foregroundColorPicker.setSelectedColor(foreground);


    }

    public Color getEditedForeground() {
        return foregroundColorPicker.getSelectedColor();
    }

    public Color getEditedBackground() {
        return  null;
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
        tipBgColor.setFont(font);
        tipTextColor.setFont(font);
        tipLineStyle.setFont(font);
        tipLineWidth.setFont(font);
    }

    public void setText() {
        tipBgColor.setText(ResManager.getText("DrawToolBgColor") + ":");
        
        tipTextColor.setText(ResManager.getText("DrawTextToolLineFg") + ":");
        
        tipLineStyle.setText(ResManager.getText("DrawTextToolTextStyle") + ":");
        tipLineWidth.setText(ResManager.getText("DrawTextToolWidth") + ":");
    }

    public void initByEditorToolInfo(EditorToolInfo editorInfo) {
//    	this.dp  = editorInfo.getDp();
//    	this.valueEditor.setText("" + getFormatValueStr(editorInfo.getValue()));
        this.foregroundColorPicker.setSelectedColor(editorInfo.getFgColor());
        this.backgroundColorPicker.setSelectedColor(editorInfo.getBgColor());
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

        if (!editorInfo.isOpaque()) {
           // this.backgroundColorPicker.setSelectedColor(null);
        }
    }    
}




