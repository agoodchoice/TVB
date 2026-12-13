package com.etnet.ui.componets;

import java.awt.Font;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Vector;

import javax.swing.ComboBoxEditor;
import javax.swing.ComboBoxModel;
import javax.swing.InputMap;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import javax.swing.plaf.metal.MetalComboBoxEditor;

import com.etnet.ui.menubar.IQMenu;
import com.etnet.ui.menubar.IQMenuBar;

public class IQComboBox extends JComboBox implements Resizable {
    public static IQMenuBar menuBar;
    public IQMetalComboBoxUI comboxUI = new IQMetalComboBoxUI();

    public IQComboBox() {
        super();
        this.setUI(comboxUI);
        initKey();

    }

    public IQComboBox(ComboBoxModel model) {
        super(model);
        this.setUI(comboxUI);
        initKey();

    }

    public IQComboBox(Object[] items) {
        super(items);
        this.setUI(comboxUI);
        initKey();
    }

    public IQComboBox(Vector<?> items) {
        super(items);
        this.setUI(comboxUI);
        initKey();
    }

    Font baseFont = null;

    public void setFont(Font font) {
        if (baseFont == null)
            this.setBaseFont(font);
        super.setFont(font);
    }

    public Font getBaseFont() {
        return baseFont;
    }

    public void setBaseFont(Font baseFont) {
        this.baseFont = baseFont;
    }

    /** Set the comboboxeditor that will not setItem by the operation from combobox */
    public void setEmptyEditor() {
        ComboBoxEditor comboBoxEditor = new MetalComboBoxEditor() {
            @Override
            public void setItem(Object item) {
                // editor.setText("");
            }
        };
        this.setEditor(comboBoxEditor);
        final JTextField txtField = (JTextField) comboBoxEditor.getEditorComponent();
        txtField.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) {
                Vector<?> menuVector = menuBar.getCommonMenuPanel().getMenuVector();
                for (int i = 0; i < menuVector.size(); i++) {
                    if (menuVector.get(i) instanceof IQMenu) {
                        IQMenu menu = (IQMenu) menuVector.get(i);
                        if (menu.getPopupMenu() != null && menu.getPopupMenu().isVisible()) {
                            menu.getPopupMenu().setVisible(false);
                            txtField.requestFocus();
                        } else {
                            continue;
                        }
                    }
                }
            }

            public void focusLost(FocusEvent e) {

            }
        });
    }

    private int index = 0;
    private boolean popupVisable = false;

    private void initKey() {
        InputMap inputMap = this.getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD2, 0), inputMap.get(KeyStroke
                .getKeyStroke(KeyEvent.VK_DOWN, 0)));
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD8, 0), inputMap.get(KeyStroke
                .getKeyStroke(KeyEvent.VK_UP, 0)));
        // System.out.println("down : " + inputMap.get(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0)));
        // System.out.println("up : " + inputMap.get(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0)));
        final JTextField txtField = (JTextField) this.getEditor().getEditorComponent();
        txtField.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) {
                Vector<?> menuVector = menuBar.getCommonMenuPanel().getMenuVector();
                for (int i = 0; i < menuVector.size(); i++) {
                    if (menuVector.get(i) instanceof IQMenu) {
                        IQMenu menu = (IQMenu) menuVector.get(i);
                        if (menu.getPopupMenu() != null && menu.getPopupMenu().isVisible()) {
                            menu.getPopupMenu().setVisible(false);
                            txtField.requestFocus();
                        } else {
                            continue;
                        }
                    }
                }
            }

            public void focusLost(FocusEvent e) {
            }
        });
    }

    /** Add the key "enter" function */
    public void addEnterKey(final List<Integer> list) {

        InputMap inputMap = this.getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD2, 0), "null");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD8, 0), "null");
        final JTextField textField = (JTextField) this.getEditor().getEditorComponent();

        this.addPopupMenuListener(new PopupMenuListener() {

            public void popupMenuCanceled(PopupMenuEvent e) {
                // TODO Auto-generated method stub
            }

            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                // TODO Auto-generated method stub
                popupVisable = false;
            }

            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
                popupVisable = true;
            }

        });
        textField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent event) {
                if (!popupVisable) {

                    int key = event.getKeyCode();
                    if ((key == KeyEvent.VK_ENTER) && (textField.getText().equals(""))) {
                        if (index < list.size() - 1) {
                            index++;

                        } else {
                            index = 0;
                        }
                        setSelectedIndex(list.get(index));
                    }
                }
            }
        });
    }
}
