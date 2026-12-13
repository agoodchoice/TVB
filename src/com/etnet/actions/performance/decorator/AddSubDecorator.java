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
 * @classname : AddSubDecorator.java
 * @author : chris
 * @version :
 * @data : 2010-12-2
 */
public class AddSubDecorator extends ScreenPerformance {
    public AddSubDecorator(ScreenPerformance performance) {
        this.focusPanel = performance.focusPanel;
        initAddSubKey();
    }

    /** press * to start popup */
    private void initAddSubKey() {
        InputMap ipm = focusPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        Action actionAdd = ActionFactory.createNormalAction(focusPanel, ScreenAction.KEY_ADD);
        Action actionSub = ActionFactory.createNormalAction(focusPanel, ScreenAction.KEY_SUBTRANT);
        ipm.put(KeyStroke.getKeyStroke(KeyEvent.VK_SUBTRACT, 0), KEY_SUBTRAIT);
        ipm.put(KeyStroke.getKeyStroke(KeyEvent.VK_ADD, 0), KEY_ADD);
        focusPanel.getActionMap().put(KEY_SUBTRAIT, actionSub);
        focusPanel.getActionMap().put(KEY_ADD, actionAdd);
    }
}
