package com.etnet.ui.chart.compare.setup;

import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Observer;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import com.etnet.client.IQController;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.chart.TableLayout;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.FutureIndexComboBox;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;
import com.etnet.ui.util.PinYinSearchHelper;

public class StockInputPanel extends JPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private JTextField comboxTextField;
    private FutureIndexComboBox comboBox;
    private JTextField showTextField = new JTextField();
    private ChangeListener changeListener;
    private Observer changeLayoutListener;
    private boolean isShowTextField;
    private PinYinSearchHelper pinYinSearchHelper;
    private CompareSetupPanel compareSetupPanel;
    double autoResizeRatio = IQController.monitorRatio;

    public StockInputPanel(CompareSetupPanel compareSetupPanel) {
        this.compareSetupPanel = compareSetupPanel;
        initComboBox();
        createGUI();
        initPinYinSearch();
    }

    private void initComboBox() {
        this.showTextField.setBorder(BorderFactory.createLineBorder(new Color(128, 128, 128)));
        this.showTextField.setHorizontalAlignment(JTextField.CENTER);
        this.showTextField.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (!showTextField.isEditable() || !isShowTextField) {
                    return;
                }
                if (changeLayoutListener != null) {
                    changeLayoutListener.update(null, true);
                }
                changeToShowTextFieldLayout(false);
                comboxTextField.selectAll();
            }
        });
        this.comboBox = new FutureIndexComboBox(Util.getChartFutureAndIndexFullNameList());
        this.comboxTextField = this.comboBox.getTextField();
        comboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    String code = e.getItem().toString();
                    if ((code == null) || (code.trim().equalsIgnoreCase(""))) {
                        return;
                    }
                    int index = code.indexOf("-");
                    if (index >= 0) {
                        comboxTextField.setText(code.substring(0, index).trim());
                    }
                }
            }
        });
        comboBox.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (e.getModifiers() != ActionEvent.MOUSE_EVENT_MASK) {
                    return;
                }
                String text = (String) comboBox.getSelectedItem();
                comboBox.setSelectedItem("");
                text = text == null ? "" : text;
                int index = text.indexOf("-");
                if (index >= 0) {
                    text = text.substring(0, index).trim();
                }
                changeToShowTextFieldLayout(true);
                IndexFutStruct struct = IndexFutureUtil.displayCode2IndexFutStruct(text.trim());
                if (struct != null) {
                    if (validateCompareCode(IndexFutureUtil.getIndexFutRealCode(struct), struct.getType())) {
                        fireChange(text, true);
                    } else {
                        setFocus();
                    }
                }
            }
        });
    }

    protected void initPinYinSearch() {
        //int width = (int)(478*autoResizeRatio);
        int width = (int)(508*autoResizeRatio);
        int height = (int)(201*autoResizeRatio);
        Screen screen = new Screen() {
            private static final long serialVersionUID = 1L;

            @Override
            public void update(DataStruct dataStruct) {
            }
        };
        screen.dialog = compareSetupPanel.getDialogFrame();
        pinYinSearchHelper = PinYinSearchHelper.newInstance().initChartPinYinSearch(screen, comboBox, width, height, 
        		screen.isTV3_Mode());
        pinYinSearchHelper.setPageSize(8);
        pinYinSearchHelper.addPinYinSearchListener(new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                Object newObj = evt.getNewValue();
                if (newObj instanceof String) {
                    fireChange(newObj.toString(), true);
                } else if (newObj instanceof IndexFutStruct) {
                    IndexFutStruct struct = (IndexFutStruct) newObj;
                    if (struct != null) {
                        String realCode = IndexFutureUtil.getIndexFutRealCode(struct);
                        if (validateCompareCode(IndexFutureUtil.getIndexFutRealCode(struct), struct.getType())) {
                            fireChange(IndexFutureUtil.realCode2DisplayCode(realCode), true);
                        } else {
                            comboxTextField.setText("");
                            showTextField.setText("");
                        }
                    }
                }
            }
        });
    }

    public void fireChange(String code, boolean isNextFocus) {
        this.comboxTextField.setText(code);
        this.showTextField.setText(code);
        if (changeListener != null) {
            changeListener.itemChange(code, isNextFocus);
        }
    }

    public void addChangeLayoutListener(Observer changeLayoutListener) {
        this.changeLayoutListener = changeLayoutListener;
    }

    public void addChangeListener(ChangeListener changeListener) {
        this.changeListener = changeListener;
    }

    public void changeToShowTextFieldLayout(boolean isShowTextField) {
        this.isShowTextField = isShowTextField;
        if (isShowTextField) {
            this.remove(this.comboBox);
            this.add(this.showTextField, "1,0");
        } else {
            this.remove(this.showTextField);
            this.add(this.comboBox, "1,0");
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    comboxTextField.setText(showTextField.getText());
                    comboxTextField.requestFocusInWindow();
                    comboxTextField.selectAll();
                }
            });
        }
        this.revalidate();
        this.repaint();
    }

    public boolean isShowTextField() {
        return isShowTextField;
    }

    public void setShowTextField(boolean isShowTextField) {
        this.isShowTextField = isShowTextField;
    }

    private void createGUI() {
        this.setLayout(new UnResizableTableLayout(new double[][] { { 0.02, TableLayout.FILL, 0.02 },
                { TableLayout.FILL } }));
        this.changeToShowTextFieldLayout(true);
        comboxTextField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (pinYinSearchHelper != null && pinYinSearchHelper.isPinYinSearchVisible()) {
                    return;
                }
                String newCode = comboxTextField.getText().trim();
                if (IndexFutureUtil.containDisplayCodeOrRealCode(newCode)) {
                    changeToShowTextFieldLayout(true);
                    IndexFutStruct struct = IndexFutureUtil.displayCode2IndexFutStruct(newCode);
                    if (validateCompareCode(IndexFutureUtil.getIndexFutRealCode(struct), struct.getType())) {
                        fireChange(newCode, true);
                    } else {
                        setFocus();
                    }
                } else if (Util.validateCode(newCode)) {
                    changeToShowTextFieldLayout(true);
                    fireChange(newCode, true);
                }

            }
        });
    }

    public boolean validateCompareCode(String code, int type) {
        if (type == 3) {
            Util.showMessageDialog(this, ResManager.getText("CompareChart.notCanCompareCode"));
            return false;
        } else if (type == 1) {
            String tempcode = code;
            int pos = tempcode.indexOf('.');
            if (pos >= 0) {
                tempcode = tempcode.substring(0, pos);
            }
            boolean bAhftCode = DataLoadScreen.isAHFTIndex(tempcode);
            if (bAhftCode) {
                Util.showMessageDialog(this, ResManager.getText("CompareChart.notCanCompareCode"));
                return false;
            }
        }
        return true;
    }

    public void setFocus() {
        if (this.changeLayoutListener != null) {
            changeLayoutListener.update(null, true);
        }
        changeToShowTextFieldLayout(false);
        SwingUtilities.invokeLater(new Runnable() {

            public void run() {
                comboxTextField.requestFocusInWindow();
            }
        });
    }

    public void clearData() {
        this.pinYinSearchHelper.setCodeSearchVisible(false);
        this.comboBox.clearData();
        this.showTextField.setText("");
    }

    public void setBaseFont(Font font) {
        this.comboBox.setFont(ResManager.getFont("PinYinSrhFont",autoResizeRatio));
        this.comboxTextField.setFont(ResManager.getFont("CompareChart.SetupCommonFont",autoResizeRatio));
//        this.showTextField.setFont(ResManager.getFont("CompareChart.SetupCommonFont",autoResizeRatio));
        this.showTextField.setFont(font);
        pinYinSearchHelper.setFont();
    }

    public void setTextFgColor(Color color) {
        this.comboBox.setTextColor(color, Color.white);
        this.showTextField.setForeground(color);
        pinYinSearchHelper.setColor();
    }

    public void setText(String codeText) {
        this.showTextField.setText(codeText);
        this.comboxTextField.setText(codeText);
        pinYinSearchHelper.setText();
    }

    public synchronized void refreshComboBoxData(final Vector<String> underlyCodeVector) {
        this.comboBox.refreshComboBoxData(underlyCodeVector, this.pinYinSearchHelper);
    }

    public boolean stopIfInputeState() {
        IndexFutStruct struct = IndexFutureUtil.displayCode2IndexFutStruct(this.comboxTextField.getText().trim());
        if (struct != null && !validateCompareCode(IndexFutureUtil.getIndexFutRealCode(struct), struct.getType())) {
            this.comboxTextField.setText("");
            this.comboxTextField.requestFocusInWindow();
            return false;
        }
        if (!this.isShowTextField) {
            this.fireChange(this.comboxTextField.getText(), false);
        }
        return true;
    }

    public void destory() {
        this.removeAll();
        pinYinSearchHelper.destory();
    }

    public String getText() {
        return this.showTextField.getText();
    }

    public boolean isEditable() {
        return this.showTextField.isEditable();
    }

    public void setEditable(boolean b) {
        if (!this.isShowTextField && b) {
            this.changeToShowTextFieldLayout(true);
        }
        this.showTextField.setEditable(b);
    }
}

interface ChangeListener {
    void itemChange(String code, boolean isNextFocus);
}
