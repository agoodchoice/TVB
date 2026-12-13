package com.etnet.ui.chart;

import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

import com.etnet.client.AccessRightController;
import com.etnet.ui.comm.Screen;

public class TVBCutKeyAction {
    private Screen screen;
    private TVBHeaderPanel headerPane;

    public TVBCutKeyAction(Screen screen, TVBHeaderPanel headerPane) {
        this.screen = screen;
        this.headerPane = headerPane;
        initAction();
    }

    private void initAction() {
        KeyStroke ks = KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_MASK);
        screen.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(ks, "cutKeyWay");
        screen.getActionMap().put("cutKeyWay", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            public void actionPerformed(ActionEvent e) {
                if (headerPane.isActive() && AccessRightController.getInstance().isTVB_Mode()) {
                    headerPane.changeLayoutForHighLow(!headerPane.isHLState());
                }
            }
        });

        KeyStroke ks1 = KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_MASK);
        screen.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(ks1, "cutKeyWay1");
        screen.getActionMap().put("cutKeyWay1", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            public void actionPerformed(ActionEvent e) {
                if (AccessRightController.getInstance().isTVB_Mode()) {
                    ((IQChartScreen) screen).cutKeyChangeTVBModel();
                }
            }
        });

        KeyStroke ks2 = KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_MASK);
        screen.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks2, "cutKeyWay2");
        screen.getActionMap().put("cutKeyWay2", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            public void actionPerformed(ActionEvent e) {
                if (headerPane.isActive() && !headerPane.isInputState()
                        && AccessRightController.getInstance().isTVB_Mode()) {
                    headerPane.changeInputLayout(true);
                }
            }
        });
    }

}
