package com.etnet.ui.chart.tvchart;

import java.awt.AWTEvent;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseEvent;
import java.util.Vector;

import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.layout.TableLayout;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;
import com.etnet.ui.util.PinYinSearchHelper;

public class TVInputTextPanel extends JPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private TVBaseHeaderPanel headerPanel;
    private IQTextField textField;
//  private TVFutrueIndexComboBox comBox;
//  private TVFutrueIndexComboBox_TV3 comBox_TV3;
    private TVComBoBox comBox;
    private String displayCode;
    private AWTEventListener clickDuringInputlistener;
    boolean isTV_Mode3 = false;
	
//    public TVInputTextPanel(Vector<String> dataList) {
//        this(null, dataList);
//    }

//    public TVInputTextPanel(TVBaseHeaderPanel headerPanel, Vector<String> dataList) {
//        this(headerPanel, dataList, true);
//    }

    private boolean isNeedLayout;
    private PinYinSearchHelper pinYinSearchHelper;

//    public TVInputTextPanel(TVBaseHeaderPanel headerPanel, Vector<String> dataList, boolean isNeedLayout) {
//    	this(headerPanel, dataList,  isNeedLayout, false);
//    }
    
    public TVInputTextPanel(TVBaseHeaderPanel headerPanel, Vector<String> dataList, boolean isNeedLayout,boolean isTV_Mode3) {
    	this.isTV_Mode3 = isTV_Mode3;
        this.headerPanel = headerPanel;
        this.isNeedLayout = isNeedLayout;
        this.setOpaque(false);
        initComboBox(dataList);
        createGUI();

    }

    // PY-search AAA
    private void initComboBox(Vector<String> dataList) {
    	if(!this.isTV_Mode3) {
    		this.comBox = new TVFutrueIndexComboBox(dataList);  
    	} else  {
    		this.comBox = new TVFutrueIndexComboBox_TV3(this);
    	}
        
        this.textField = this.comBox.getTextField();
        this.comBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    String code = e.getItem().toString();
                    if ((code == null) || (code.trim().equalsIgnoreCase(""))) {
                        return;
                    }
                    int index = code.indexOf("-");
                    if (index >= 0) {
                        textField.setText(code.substring(0, index));
                        setFocus();
                    }
                }
            }
        });
        comBox.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (e.getModifiers() != ActionEvent.MOUSE_EVENT_MASK) {
                    return;
                }
                String fullName = (String) comBox.getSelectedItem();
                if ((fullName == null) || (fullName.trim().equalsIgnoreCase(""))) {
                    return;
                }
                IndexFutStruct istruct = IndexFutureUtil.fullName2FuStruct(fullName);
                if (istruct == null)
                    return;
                String newcode = IndexFutureUtil.getIndexFutRealCode(istruct);
                if (!newcode.equalsIgnoreCase(displayCode)) {
                    displayCode = IndexFutureUtil.realCode2DisplayCode(newcode);
                    changeSelectedCode(newcode, istruct);
                }
                comBox.setSelectedItem("");
            }
        });
    }
    
    public void changeCodeFromCombobox(String fullName){
        if ((fullName == null) || (fullName.trim().equalsIgnoreCase(""))) {
            return;
        }
        IndexFutStruct istruct = IndexFutureUtil.fullName2FuStruct(fullName);
        if (istruct == null)
            return;
        String newcode = IndexFutureUtil.getIndexFutRealCode(istruct);
        if (!newcode.equalsIgnoreCase(displayCode)) {
            displayCode = IndexFutureUtil.realCode2DisplayCode(newcode);
            changeSelectedCode(newcode, istruct);
        }
        comBox.setSelectedItem("");	
    }

    public IQTextField getTextField() {
		return textField;
	}

	protected void changeSelectedCode(String newcode, IndexFutStruct istruct) {
        this.displayCode = IndexFutureUtil.realCode2DisplayCode(newcode);
        this.headerPanel.changeSelectedCode(newcode, istruct);
        if (isNeedLayout) {
            headerPanel.changeInputLayout(false);
        }
    }

    protected void changeTextFieldCode(String newCode) {
        this.displayCode = newCode;
        headerPanel.changeSecCode(newCode);
        if (isNeedLayout) {
            headerPanel.changeInputLayout(false);
        }
    }

    private void createGUI() {
        this.setLayout(new TableLayout(new double[][] { { 0.06, TableLayout.FILL, 0.06 },
                { 0.08, TableLayout.FILL, 0.08 } }));
        textField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (pinYinSearchHelper != null && pinYinSearchHelper.isPinYinSearchVisible()) {
                    return;
                }
                String newCode = textField.getText().trim();
                if (!StaticDataController.isSZShareCode(newCode)) {
                    newCode = Util.codeTrim(newCode).toUpperCase();
                }
                if (!newCode.equals("")) {
                    if (displayCode == null || !displayCode.equals(newCode)) {
                        changeTextFieldCode(newCode);
                        displayCode = newCode;
                        textField.selectAll();
                    }
                }
                //stephen test
                // textField.setText("");
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                    	textField.selectAll();
                    }
                });

                
            }
        });

        this.add(comBox, "1,1");
        if (isNeedLayout) {
            hideComboBoxAWTEvent();
        }
    }

    private void hideComboBoxAWTEvent() {
        if (clickDuringInputlistener != null) {
            Toolkit.getDefaultToolkit().removeAWTEventListener(clickDuringInputlistener);
        }
        clickDuringInputlistener = new AWTEventListener() {
            public void eventDispatched(AWTEvent event) {
                if (event.getID() == MouseEvent.MOUSE_PRESSED) {
                    if (!isContainComponent((Component) event.getSource()) && headerPanel.isInputState()) {
                        headerPanel.changeInputLayout(false);
                        textField.setText("");
                    }
                }
            }
        };
        Toolkit.getDefaultToolkit().addAWTEventListener(clickDuringInputlistener, AWTEvent.MOUSE_EVENT_MASK);
    }

    private void removeAWTEvent() {
        Toolkit.getDefaultToolkit().removeAWTEventListener(clickDuringInputlistener);
    }

    public boolean isContainComponent(Component comp) {
        Container con = (Container) comp;
        return containComponent(con, comBox.getParent(), true);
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

    public void setFocus() {
        this.comBox.setFocus();
    }

    public void clearData() {
        this.comBox.clearData();
    }

    public void setBaseFont(Font font) {
        this.comBox.setBaseFont(font);
        // this.textField = this.comBox.getTextField();
        this.textField.setBaseFont(font);
        this.comBox.refreshFont();
        
    }

    public void setTextFgColor(Color color) {
        this.comBox.setTextColor(color, Color.LIGHT_GRAY);
    }

    public void setSecCode(String secCode) {
        if (IndexFutureUtil.containDisplayCodeOrRealCode(secCode)) {
            this.displayCode = IndexFutureUtil.realCode2DisplayCode(secCode);
        } else {
            this.displayCode = Util.getDisCode(secCode);
        }
    }

    public void setText(String codeText) {
        this.comBox.setText(codeText);
    }

    public synchronized void refreshComboBoxData(final Vector<String> underlyCodeVector,
            PinYinSearchHelper pinYinSearchHelper) {
        this.pinYinSearchHelper = pinYinSearchHelper;
        this.comBox.refreshComboBoxData(underlyCodeVector, pinYinSearchHelper);
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                comBox.clearData();
            }
        });
    }

    public TVComBoBox getComBox() {
        return comBox;
    }

    public void destory() {
        this.removeAWTEvent();
        this.removeAll();
        this.clickDuringInputlistener = null;
        headerPanel = null;
    }
}
