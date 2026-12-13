package com.etnet.ui.componets;

import java.awt.Color;
import java.awt.Font;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicComboBoxEditor;

import com.etnet.client.IQClient;
import com.etnet.ui.ResManager;
import com.etnet.ui.util.KeyIgnorDocument;
import com.etnet.ui.util.PinYinSearchHelper;

public class FutureIndexComboBox extends SteppedComboBox {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    protected JTextField textField;
    private PinYinSearchHelper pinYinSearchHelper;

    {
        setUI(new SteppedComboBoxUI() {
            public void installUI(JComponent c) {
                super.installUI(c);
                this.popup.getList().setBackground(Color.white);
            }
        });
    }

    public FutureIndexComboBox(Vector<String> dataList) {
        super(dataList);
        init(dataList);
    }

    private void init(Vector<String> dataList) {
        BasicComboBoxEditor editor = new BasicComboBoxEditor() {
            {
                editor = new JTextField() {
                    private static final long serialVersionUID = 1L;

                    protected void firePropertyChange(String propertyName, Object oldValue, Object newValue) {
                        if (!propertyName.equals("background")) {
                            super.firePropertyChange(propertyName, oldValue, newValue);
                        }
                    }

                    @Override
                    public void setText(String t) {
                        if (pinYinSearchHelper != null) {
                            pinYinSearchHelper.setCanShowPinYinSearch(false);
                            super.setText(t);
                            pinYinSearchHelper.setCanShowPinYinSearch(true);
                        } else {
                            super.setText(t);
                        }
                    }
                };
            }
        };

        this.textField = (JTextField) editor.getEditorComponent();
        this.textField.setDocument((new KeyIgnorDocument(ResManager.getIgnorKeys(IQClient.CHART_ID))));
        this.setEditor(editor);
        this.setSelectedItem(null);
        this.setBorder(BorderFactory.createLineBorder(new Color(128, 128, 128)));
        this.setEditable(true);
        this.getEditor().setItem(null);
        this.setPopupWidth(387, 1);
        this.setPopupLeftAlign(true);
        this.getClickButton().setBorderPainted(false);
        textField.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(128, 128, 128)));
        textField.setHorizontalAlignment(JTextField.CENTER);
    }

    public JTextField getTextField() {
        return this.textField;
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
        this.setSelectedIndex(-1);
        textField.setText("");
    }

    public void setBaseFont(Font font) {
        super.setBaseFont(ResManager.getFont("PinYinSrhFont"));
    }

    public void setTextColor(Color color, Color bgColor) {
        textField.setForeground(color);
        textField.setBackground(bgColor);
    }

    public void setText(String codeText) {
        this.textField.setText(codeText);
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                textField.requestFocus();
            }
        });
    }

    public synchronized void refreshComboBoxData(final Vector<String> underlyCodeVector,
            final PinYinSearchHelper pinYinSearchHelper) {
        this.pinYinSearchHelper = pinYinSearchHelper;
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                if (pinYinSearchHelper != null) {
                    pinYinSearchHelper.setCanShowPinYinSearch(false);
                    FutureIndexComboBox.this.removeAllItems();
                    for (String item : underlyCodeVector) {
                        FutureIndexComboBox.this.addItem(item);
                    }
                    pinYinSearchHelper.setCanShowPinYinSearch(true);
                } else {
                    FutureIndexComboBox.this.removeAllItems();
                    for (String item : underlyCodeVector) {
                        FutureIndexComboBox.this.addItem(item);
                    }
                }
            }
        });
    }

    public void destory() {
        this.removeAll();
    }
}
