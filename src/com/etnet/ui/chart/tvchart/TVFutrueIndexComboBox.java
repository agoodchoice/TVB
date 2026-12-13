package com.etnet.ui.chart.tvchart;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JLayeredPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicComboBoxEditor;
import javax.swing.text.Document;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.util.KeyIgnorDocumentEx;
import com.etnet.ui.util.PinYinSearchHelper;

public class TVFutrueIndexComboBox extends TVComBoBox {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    protected IQTextField textField;
    private PinYinSearchHelper pinYinSearchHelper;
    private KeyIgnorDocumentEx keyIgnorDocumentEx;
    double autoResizeRatio = IQController.monitorRatio;

    public TVFutrueIndexComboBox(Vector<String> dataList) {
        super(dataList);
        init(dataList);
    }

    private void init(Vector<String> dataList) {
        BasicComboBoxEditor editor = new BasicComboBoxEditor() {
            {
                editor = new IQTextField() {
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

        this.textField = (IQTextField) editor.getEditorComponent();
        keyIgnorDocumentEx = new KeyIgnorDocumentEx(ResManager.getIgnorKeys(IQClient.TVB_CHART_ID));
        this.textField.setDocument(keyIgnorDocumentEx);
        this.setEditor(editor);
        this.setSelectedItem(null);
        this.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        this.setEditable(true);
        this.getEditor().setItem(null);
        //this.setPopupWidth((int)(387*autoResizeRatio));
        this.setPopupWidth(335, 3);  // 3   - IQ Popup screen fixed layout ratio,  i.e. using IQController.ratio type
        this.setPopupLeftAlign(true);
        this.getClickButton().setBorderPainted(false);
        textField.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.lightGray));
        textField.setHorizontalAlignment(JTextField.CENTER);
        
        //new feature for text lisenter
//        textField.addKeyListener(new java.awt.event.KeyAdapter() {
//            public void keyReleased(KeyEvent e) {
//                if (layeredPane != null) {
//                    // if input is stock, no code search
//                    if (isNum(textField.getText())) {
//                        setCodeSearchVisible(false);
//                        return;
//                    }
//                    cdSearchJPanel.getCurrSelectedTab().highlightRow = 0;
//                    cdSearchJPanel.getCurrSelectedTab().setTableInfocus(false);
//                    // cdSearchJPanel.codeSearchListTablePanel.setHighlightString(textField.getText().toUpperCase());
//                    layeredPane.add(cdSearchJPanel, JLayeredPane.POPUP_LAYER, 0);
//                    cdSearchJPanel.getCurrSelectedTab().codeSearchTable.invalidate();
//                    cdSearchJPanel.getCurrSelectedTab().codeSearchTable.repaint();
//                }
//
//                // textField.requestFocusInWindow();
//
//                switch (e.getKeyCode()) {
//
//                case KeyEvent.VK_ENTER:
//                case KeyEvent.VK_ESCAPE:
//                    setCodeSearchVisible(false);
//                    //if (!(screen instanceof LimitAlarmComboBoxDecorate)) {  // limit alarm follow other screen behaviour
//                        textField.setText("");
//                    //}
//                    break;
//                case KeyEvent.VK_SPACE:
//                    break;
//                case KeyEvent.VK_DOWN:
//                    // layeredPane.requestFocusInWindow();
//                    cdSearchJPanel.getCurrSelectedTab().setTableInfocus(true);
//                    cdSearchJPanel.getCurrSelectedTab().getCodeSearchTable().requestFocusInWindow();
//                    break;
//                case KeyEvent.VK_UP:
//                    cdSearchJPanel.getCurrSelectedTab().setCurrPage(1);
//                    break;
//                case KeyEvent.VK_PAGE_DOWN:
//                    cdSearchJPanel.getCurrSelectedTab().setCurrPage(0);
//                    break;
//                case KeyEvent.VK_PAGE_UP:
//                    cdSearchJPanel.getCurrSelectedTab().setCurrPage(1);
//                    break;
//                default:
//                    // cdSearchJPanel.codeSearchListTablePanel.query(textField.getText().toUpperCase(), null, "");
//                    setCodeSearchVisible(true);
//                    break;
//                }
//                if ("".equals(textField.getText()))
//                    setCodeSearchVisible(false);
//            }
//        });
//
//        Document doc = textField.getDocument();
//        doc.addDocumentListener(new DocumentListener() {
//            public void changedUpdate(DocumentEvent e) {
//            }
//
//            public void insertUpdate(DocumentEvent e) {
//                texFieldInsertUpdate(e);
//            }
//
//            public void removeUpdate(DocumentEvent e) {
//                textFieldRemoveUpdate(e);
//            }
//        });

    }

    public void setIgnorArray(String[] ignorWords) {
        keyIgnorDocumentEx.setIgnorArray(ignorWords);
    }

    public void setNotFilterList(List<String> notFilterList) {
        keyIgnorDocumentEx.setNotFilterOrigionList(notFilterList);
    }

    public IQTextField getTextField() {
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
        super.setEditorBaseFont(font);
        
    }

    public void setTextColor(Color color, Color bgColor) {
        textField.setForeground(color);
        textField.setBackground(bgColor);
        this.setPopupBackground(Color.white);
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
                    resetComboxValue(underlyCodeVector);
                    pinYinSearchHelper.setCanShowPinYinSearch(true);
                } else {
                    resetComboxValue(underlyCodeVector);
                }
            }

            private void resetComboxValue(final Vector<String> underlyCodeVector) {
                TVFutrueIndexComboBox.this.removeAllItems();
                for (String item : underlyCodeVector) {
                    TVFutrueIndexComboBox.this.addItem(item);
                }
            }
        });
    }

    public void destory() {
        this.removeAll();
    }
}
