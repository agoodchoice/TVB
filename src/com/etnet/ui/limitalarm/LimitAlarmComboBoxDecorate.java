package com.etnet.ui.limitalarm;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.text.Document;

import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.chart.TableLayout;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.limitalarm.setup.LimitAlarmSetupPanel;
import com.etnet.ui.util.KeyIgnorDocument;

public class LimitAlarmComboBoxDecorate extends Screen {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private LimitAlarmComboBoxPanel setupComboBoxPanel;
    private LimitAlarmComboBoxUpdate limitUpdate;
    private String ingorePrefix;

    public LimitAlarmComboBoxDecorate(LimitAlarmComboBoxUpdate limitUpdate) {
        this.limitUpdate = limitUpdate;
        createGUI();
    }

    private void createGUI() {
        setupComboBoxPanel = new LimitAlarmComboBoxPanel(this, limitUpdate) {
            private static final long serialVersionUID = 1L;

            protected int getScrollBarY() {
                return getScrollBarCompY();
            }

            protected boolean isIgnorePinYinSearch(String text) {
                if (ingorePrefix != null) {
                    return text.startsWith(ingorePrefix);
                }
                return false;
            }

            public double getRatio() {
                return LimitAlarmComboBoxDecorate.this.getRatio();
            }

        };
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(setupComboBoxPanel, "0,0");
    }

    public double getRatio() {
        return TableLayout.ratio;
    }

    public void setPinYinSearchIngorePrefix(String ingorePrefix) {
        this.ingorePrefix = ingorePrefix;
    }

    public void setSystemHandleSpecialKey(boolean isHandle) {
        setupComboBoxPanel.setSystemHandleSpecialKey(isHandle);
    }

    public void setIgnorKeys(Integer id) {
        Document document = setupComboBoxPanel.getTextField().getDocument();
        if (document instanceof KeyIgnorDocument) {
            ((KeyIgnorDocument) document).setIgnorArray(ResManager.getIgnorKeys(id));
        } else {
            setupComboBoxPanel.getTextField().setDocument(new KeyIgnorDocument(ResManager.getIgnorKeys(id)));
        }
    }

    protected int getScrollBarCompY() {
        return LimitAlarmSetupPanel.getInstance().getScrollBarBottomY();
    }

    public void setNeedAjustPinYinSearchShowLocation(boolean isNeedAjustPinYinSearchShowLocation) {
        setupComboBoxPanel.setNeedAjustPinYinSearchShowLocation(isNeedAjustPinYinSearchShowLocation);
    }

    public JComboBox getComboBox() {
        return setupComboBoxPanel.getComboBox();
    }

    @Override
    public void update(DataStruct dataStruct) {

    }

    public void changeSecCode(String newCode) {
        setupComboBoxPanel.changeSecCode(newCode);
    }

    public JTextField getTextField() {
        return setupComboBoxPanel.getTextField();
    }

    public void changeSelectedSecCode(IndexFutStruct chartInfo) {
        setupComboBoxPanel.changeSelectedSecCode(chartInfo);
    }

    public void setCodeSearchVisible(boolean b) {
        setupComboBoxPanel.setCodeSearchVisible(b);
    }

    public void setClearTextField(boolean isClearTextField) {
        setupComboBoxPanel.setClearTextField(isClearTextField);
    }

    public void setColor() {
        setupComboBoxPanel.setColor(ResManager.getColor("TitleBarBGColor"));
    }

    public void setFont() {
        setupComboBoxPanel.setFont();
    }

    public void setText() {
        setupComboBoxPanel.setText();
    }

    public boolean isPinYinSearchVisiable() {
        return setupComboBoxPanel.isPinYinSearchVisiable();
    }

    public void destory() {
        setupComboBoxPanel.destory();
    }
}
