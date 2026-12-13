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
 * @classname : DivideDecorator.java
 * @author : chris
 * @version :
 * @data : 2010-12-6
 */
public class DivideDecorator extends ScreenPerformance {
    public DivideDecorator(ScreenPerformance performance) {
        this.focusPanel = performance.focusPanel;
        initDecimalKey();
    }

    /** press * to start popup */
    private void initDecimalKey() {
        InputMap ipm = focusPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        Action divideTab = ActionFactory.createNormalAction(focusPanel, ScreenAction.KEY_DIVIDE);
        ipm.put(KeyStroke.getKeyStroke(KeyEvent.VK_DIVIDE, 0), KEY_DIVIDE);
        focusPanel.getActionMap().put(KEY_DIVIDE, divideTab);
    }
}
