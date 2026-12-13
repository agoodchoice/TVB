package com.etnet.actions.performance.decorator;

import java.awt.event.KeyEvent;

import javax.swing.Action;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

import com.etnet.actions.actioninstance.ActionFactory;
import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.actions.performance.ScreenPerformance;

/**
 * @classname : UpDownDecorator.java
 * @author : chris
 * @version :
 * @data : 2010-12-6
 */
public class UpDownDecorator extends ScreenPerformance {
    public UpDownDecorator(ScreenPerformance performance) {
        this.focusPanel = performance.focusPanel;
        initUpDownKey();
    }

    /** press * to start popup */
    private void initUpDownKey() {
        InputMap ipm = focusPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        Action upTab = ActionFactory.createNormalAction(focusPanel, ScreenAction.KEY_UP);
        Action downTab = ActionFactory.createNormalAction(focusPanel, ScreenAction.KEY_DOWN);
        // Action key8 = ActionFactory.createNormalAction(focusPanel, ScreenAction.KEY_8);
        // Action key2 = ActionFactory.createNormalAction(focusPanel, ScreenAction.KEY_2);
        ipm.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), KEY_UP);
        ipm.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), KEY_DOWN);
        // ipm.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD8, 0), KEY_8);
        // ipm.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD2, 0), KEY_2);

        focusPanel.getActionMap().put(KEY_UP, upTab);
        focusPanel.getActionMap().put(KEY_DOWN, downTab);
        // focusPanel.getActionMap().put(KEY_8, key8);
        // focusPanel.getActionMap().put(KEY_2, key2);
    }
}
