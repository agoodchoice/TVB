package com.etnet.ui.chart;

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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicComboBoxEditor;

import com.etnet.client.IQClient;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.tvchart.TVFutrueIndexComboBox;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.KeyIgnorDocumentEx;

public class TVBInputTextPanel extends JPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private TVBHeaderPanel headerPanel;
    private IQTextField textField;
    private TVBComBoBox comBox;
    private String secCode;

    public TVBInputTextPanel(TVBHeaderPanel headerPanel, Vector<String> dataList) {
        this.headerPanel = headerPanel;
        initComboBox(dataList);
        createGUI();
    }

    private void initComboBox(Vector<String> dataList) {
        BasicComboBoxEditor editor = new BasicComboBoxEditor() {
            {
                editor = new IQTextField() {
                    private static final long serialVersionUID = 1L;

                    protected void firePropertyChange(String propertyName, Object oldValue, Object newValue) {
                        if (!propertyName.equals("background")) {
                            super.firePropertyChange(propertyName, oldValue, newValue);
                        }
                    }
                };
            }
        };

        /*
         * this.textField.setDocument((new KeyIgnorDocument(ResManager.getIgnorKeys(IQClient.CHART_ID))));
         * BasicComboBoxEditor editor = new BasicComboBoxEditor() { protected JTextField createEditorComponent() {
         * return textField; } };
         */
        this.textField = (IQTextField) editor.getEditorComponent();
        KeyIgnorDocumentEx document = new KeyIgnorDocumentEx(ResManager.getIgnorKeys(IQClient.CHART_ID));
        document.setNotFilterOrigionList(Arrays.asList(new String[] { "*" }));
        this.textField.setDocument(document);
        this.comBox = new TVBComBoBox(dataList);
        this.comBox.setEditor(editor);
        comBox.setSelectedItem(null);
        comBox.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        comBox.setEditable(true);
        comBox.getEditor().setItem(null);
        comBox.setPopupWidth(387, 1);
        comBox.setPopupLeftAlign(true);
        comBox.getClickButton().setBorderPainted(false);
        comBox.addItemListener(new ItemListener() {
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
                String code = (String) comBox.getSelectedItem();
                if ((code == null) || (code.trim().equalsIgnoreCase(""))) {
                    return;
                }
                changeSelectedCode(code);
                headerPanel.changeInputLayout(false);
            }
        });
    }

    public String getIndexFutureRealCode(IndexFutStruct istruct) {
        String newCode = "";
        if (istruct.getType() == 2)// index
        {
            newCode = istruct.getSSCode();
        } else {
            List<String> monthList = StaticDataController.getFutureMonth(istruct.getSSCode());
            if (monthList != null) {
                Collections.sort(monthList);
                newCode = istruct.getHSCode() + "." + monthList.get(istruct.getmonth());
            }
        }
        return newCode;
    }

    protected void changeSelectedCode(String selectedStr) {
        IndexFutStruct istruct = headerPanel.getSelectedIndexFutStruct(selectedStr);
        if (istruct == null)
            return;
        String newcode = getIndexFutureRealCode(istruct);
        if (!newcode.equalsIgnoreCase(secCode)) {
            // this.secCode = newcode;
            setSecCode(newcode);
            this.headerPanel.changeSelectedCode(newcode, istruct, selectedStr);
        }
        comBox.setSelectedItem("");
    }

    public void setSecCode(String secCode) {
        this.secCode = secCode;
    }

    private void createGUI() {
        this.setLayout(new TableLayout(new double[][] { { 0.06, TableLayout.FILL, 0.06 },
                { 0.08, TableLayout.FILL, 0.08 } }));
        textField.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.lightGray));
        textField.setHorizontalAlignment(JTextField.CENTER);
        textField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String newCode = textField.getText().trim();

                if (!StaticDataController.isSZShareCode(newCode)) {
                    newCode = Util.codeTrim(newCode).toUpperCase();
                }
                if (!newCode.equals("")) {
                    if (secCode == null || !secCode.equals(newCode)) {
                        headerPanel.changeSecCode(newCode);
                        // secCode = newCode;
                        setSecCode(newCode);
                    }
                }
                headerPanel.changeInputLayout(false);
                textField.setText("");

            }
        });

        this.add(comBox, "1,1");
        hideComboBoxAWTEvent();
    }

    private void hideComboBoxAWTEvent() {
        AWTEventListener clickDuringInputlistener = new AWTEventListener() {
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
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                textField.requestFocusInWindow();
                textField.selectAll();
            }
        });
    }

    public void clearData() {
        // this.secCode = null;
        this.setSecCode(null);
    }

    public void setBaseFont(Font font) {
        this.comBox.setBaseFont(ResManager.getFont("PinYinSrhFont"));
        this.comBox.setEditorBaseFont(font);
    }

    public void setTextFgColor(Color color) {
        textField.setForeground(color);
        textField.setBackground(Color.LIGHT_GRAY);
        comBox.setPopupBackground(Color.white);
    }

    public void setText(String codeText) {
        this.textField.setText(codeText);
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                textField.requestFocus();
            }
        });
    }

    public synchronized void refreshComboBoxData(final Vector<String> underlyCodeVector) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                comBox.removeAllItems();
                for (String item : underlyCodeVector) {
                    comBox.addItem(item);
                }
            }
        });
    }

    //IQTextField textField
    public IQTextField getTextField() {
        return this.textField;
    }

}
