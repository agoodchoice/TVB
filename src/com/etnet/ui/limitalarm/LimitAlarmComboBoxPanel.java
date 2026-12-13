package com.etnet.ui.limitalarm;

import info.clearthought.layout.UnResizableTableLayout;

import java.awt.event.ItemEvent;
import java.awt.event.KeyEvent;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;

import com.etnet.client.IQController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.chart.StockInfoPanel;
import com.etnet.ui.chart.TableLayout;
import com.etnet.ui.comm.Screen;
import com.sun.media.sound.AutoConnectSequencer;

public class LimitAlarmComboBoxPanel extends StockInfoPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private LimitAlarmComboBoxUpdate limitUpdate;
    private boolean isClearTextField = true;
    private boolean isNeedAjustPinYinSearchShowLocation = false;
    double autoResizeRatio = IQController.monitorRatio;

    public LimitAlarmComboBoxPanel(Screen screen, LimitAlarmComboBoxUpdate limitUpdate) {
        super(screen);
        this.limitUpdate = limitUpdate;
        renewGUI();
    }

    private void renewGUI() {
        this.removeAll();
        this.setLayout(new UnResizableTableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(inputComboBox, "0,0");
    }

    public void setClearTextField(boolean isClearTextField) {
        this.isClearTextField = isClearTextField;
    }

    public void setNeedAjustPinYinSearchShowLocation(boolean isNeedAjustPinYinSearchShowLocation) {
        this.isNeedAjustPinYinSearchShowLocation = isNeedAjustPinYinSearchShowLocation;
    }

    @Override
    protected boolean isNeedAjustPinYinSearchShowLocation() {
        return isNeedAjustPinYinSearchShowLocation;
    }
    
    public void setSystemHandleSpecialKey(boolean isHandle){
        super.isSelfHandlerSpecialKey = !isHandle;
    }

    // be call combox select action
    protected void changeSelectedSecCode(ItemEvent e) {
        if (e.getStateChange() == ItemEvent.SELECTED) {
            String fullName = e.getItem().toString();
            if ((fullName == null) || (fullName.trim().equalsIgnoreCase(""))) {
                return;
            }
            IndexFutStruct istruct = DataMap.get(fullName);
            if (istruct == null)
                return;
            addIndexFuture(istruct);
            if (!this.isClearTextField) {
                int index = fullName.indexOf("-");
                if (index > -1) {
                    inputComboBox.setSelectedItem(fullName.substring(0, index).trim());
                }
            } else {
                inputComboBox.setSelectedItem("");
            }
        }
    }

    // be call pinYin search deliver index and future
    public void changeSelectedSecCode(IndexFutStruct info) {
        addIndexFuture(info);
        if (!this.isClearTextField) {
            this.getTextField().setText(info.getHSCode());
        }
    }

    // be call combox text field action
    protected void changeSecCode() {
        JTextField tf = (JTextField) comboBoxEditor.getEditorComponent();
        String newCode = tf.getText();
        if (!newCode.equals("")) {
            if (cdSearchJPanel.isVisible()) {
                cdSearchJPanel.getCurrSelectedTab().changeDefaultCode();
            } else {
                addStockCode(newCode, false);
            }
            if (isClearTextField) {
                tf.setText("");
            }
        }
    }

    protected void texFieldInsertUpdate(DocumentEvent e) {
        limitUpdate.texFieldInsertUpdate(this.getTextField().getText());
        if (!"".equals(this.getTextField().getText()) && this.getTextField().getText() != null) {
            if (isNum(this.getTextField().getText()) || inputComboBox.isPopupVisible() || e.getLength() != 1)
                return;
            cdSearchJPanel.query(this.getTextField().getText().toUpperCase(), screen.getCode());
        }
    }

    protected void textFieldRemoveUpdate(DocumentEvent e) {
        if (!inputComboBox.isPopupVisible() && !cdSearchJPanel.isVisible()) {
            limitUpdate.textFieldRemoveUpdate(this.getTextField().getText());
        }
        if (!"".equals(this.getTextField().getText()) && this.getTextField().getText() != null) {
            if (isNum(this.getTextField().getText()))
                return;
            cdSearchJPanel.query(this.getTextField().getText().toUpperCase(), screen.getCode());
        }
    }

    protected void keyEventHandler(KeyEvent e) {
        // override parent class , don,t do some thing.
    }

    // be call pinYin search deliver stock code
    public void changeSecCode(String newCode) {
        addStockCode(newCode, true);
        if (!isClearTextField) {
            this.getTextField().setText(newCode);
        }
    }

    private void addStockCode(String code, boolean isCallByPinYin) {
        this.limitUpdate.addStock(code, isCallByPinYin);
    }

    private void addIndexFuture(IndexFutStruct info) {
        this.limitUpdate.addIndexFuture(info);
    }

    public void generateEnterLoopList() {

    }

    public void setFont() {
        super.setFont();
        inputComboBox.setFont(ResManager.getFont("PinYinSrhFont",autoResizeRatio));
        
    }

    public JComboBox getComboBox() {
        return this.inputComboBox;
    }

    public boolean isPinYinSearchVisiable() {
        return cdSearchJPanel.isShowing();
    }
}
