package com.etnet.ui.util;

import javax.swing.JOptionPane;
import javax.swing.JTextField;

import com.etnet.ui.ResManager;
import com.etnet.ui.formatter.Util;

public class InputChceck {
    public static int NUMBCI_CHECK = 0;

    public static boolean checkNumbicalInput(final JTextField inpubox) {
        boolean retValue = true;
        String inputText = inpubox.getText();

        if (Util.isPureInteger(inputText)) {
            if (inputText.length() < 1 || inputText.length() > 4 || inputText.equals("0")) {
                retValue = false;
                JOptionPane.showMessageDialog(inpubox, ResManager.getText("Util.InputCheckTextOne"));
                javax.swing.SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        inpubox.requestFocusInWindow();
                        inpubox.selectAll();
                    }
                });
            }
        } else {
            retValue = false;
            JOptionPane.showMessageDialog(inpubox, ResManager.getText("Util.InputCheckTextTwo"));
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    inpubox.requestFocusInWindow();
                    inpubox.selectAll();
                }
            });
        }

        return retValue;
    }
}
