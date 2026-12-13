package com.etnet.ui.componets;

import java.awt.Component;
import java.awt.HeadlessException;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.Icon;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;

import com.etnet.client.IQController;
import com.etnet.ui.ResManager;

public class IQOptionPane extends JOptionPane {
    static KeyStroke rightStroke = KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0);
    static KeyStroke leftStroke = KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0);
    static KeyStroke enterStroke = KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0);

    public static int showOptionDialog(Component parentComponent, Object message, String title, int optionType,
            int messageType, Icon icon, final Object[] options, final Object initialValue) throws HeadlessException {
        final JOptionPane pane = new JOptionPane(message, messageType, optionType, icon, options, initialValue);
        // pane.setXxxx(...); // Configure
        pane.setFont(ResManager.getFont("JOptionPane.Font"));
        final int size = options.length;
        final Index index = new Index((Integer) initialValue);
        pane.setInitialValue(options[(Integer) initialValue]);
        pane.selectInitialValue();
        pane.setComponentOrientation(((parentComponent == null) ? getRootFrame() : parentComponent)
                .getComponentOrientation());
        JDialog dialog = pane.createDialog(parentComponent, title);
        Component[] coms = pane.getComponents();
        InputMap inputMap = pane.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);

        inputMap.put(rightStroke, "right");
        inputMap.put(leftStroke, "left");
        // inputMap.put(enterStroke, "enter");
        ActionMap actionMap = pane.getActionMap();
        actionMap.put("left", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                index.decreace();
                pane.setInitialValue(options[index.getIndex()]);
                pane.selectInitialValue();
            }
        });

        actionMap.put("right", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                index.increace(size);
                pane.setInitialValue(options[index.getIndex()]);
                pane.selectInitialValue();
            }
        });

        dialog.show();
        Object selectedValue = pane.getValue();
        if (selectedValue == null)
            return CLOSED_OPTION;
        // If there is not an array of option buttons:
        if (options == null) {
            if (selectedValue instanceof Integer)
                return ((Integer) selectedValue).intValue();
            return CLOSED_OPTION;
        }
        // If there is an array of option buttons:
        for (int counter = 0, maxCounter = options.length; counter < maxCounter; counter++) {
            if (options[counter].equals(selectedValue))
                return counter;
        }
        return CLOSED_OPTION;
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame();
        frame.setSize(600, 400);
        frame.setVisible(true);
        String[] options = { "yes", "No", "chancel" };
        IQOptionPane.showOptionDialog(frame, "Wahaha", "Option", JOptionPane.YES_NO_CANCEL_OPTION,
                                      JOptionPane.QUESTION_MESSAGE, null, options, JOptionPane.YES_OPTION);
    }
}

class Index {
    int index;

    Index(int index) {
        this.index = index;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public void increace(int size) {
        if (index < size - 2) {
            index++;
        } else {
            index = size - 1;
        }
    }

    public void decreace() {
        if (index > 0) {
            index--;
        } else {
            index = 0;
        }
    }
}

// class OptionPaneListener extends KeyAdapter {
// public void keyPressed(KeyEvent e) {
// System.out.println(e.getKeyCode());
// }
// }
