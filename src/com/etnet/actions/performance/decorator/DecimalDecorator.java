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
 * @classname : DecimalDecorator.java
 * @author : chris
 * @version :
 * @data : 2010-12-2
 */
public class DecimalDecorator extends ScreenPerformance {
    public DecimalDecorator(ScreenPerformance performance) {
        this.focusPanel = performance.focusPanel;
        initDecimalKey();
    }

    /** press * to start popup */
    private void initDecimalKey() {
        InputMap ipm = focusPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        Action deciTab = ActionFactory.createNormalAction(focusPanel, ScreenAction.KEY_DECIMAL);
        ipm.put(KeyStroke.getKeyStroke(KeyEvent.VK_DECIMAL, 0), KEY_DECIMAL);
        focusPanel.getActionMap().put(KEY_DECIMAL, deciTab);
    }
}
