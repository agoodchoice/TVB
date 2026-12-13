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
 * @classname : LEFTRIGHTDecorator.java
 * @author : chris
 * @version :
 * @data : 2010-12-6
 */
public class LeftRightDecorator extends ScreenPerformance {
    public LeftRightDecorator(ScreenPerformance performance) {
        this.focusPanel = performance.focusPanel;
        initLeftRightKey();
    }

    /** press * to start popup */
    private void initLeftRightKey() {
        InputMap ipm = focusPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        Action leftTab = ActionFactory.createNormalAction(focusPanel, ScreenAction.KEY_LEFT);
        Action rightTab = ActionFactory.createNormalAction(focusPanel, ScreenAction.KEY_RIGHT);
        ipm.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), KEY_LEFT);
        ipm.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), KEY_RIGHT);
        focusPanel.getActionMap().put(KEY_LEFT, leftTab);
        focusPanel.getActionMap().put(KEY_RIGHT, rightTab);
    }
}
