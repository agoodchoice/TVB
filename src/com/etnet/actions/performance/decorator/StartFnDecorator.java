package com.etnet.actions.performance.decorator;

import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.Iterator;

import javax.swing.Action;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

import com.etnet.actions.PerformanceFactory;
import com.etnet.actions.actioninstance.ActionFactory;
import com.etnet.actions.actioninstance.FrameAction;
import com.etnet.actions.performance.ScreenPerformance;
import com.etnet.client.AccessRightController;
import com.etnet.ui.popup.PopupDialog;

/**
 * The performance will listen to and "*" and control + Fn keyevent
 * 
 * @classname : StartFnDecorator.java
 * @author : chris
 * @version :
 * @data : 2010-11-29
 */
public class StartFnDecorator extends ScreenPerformance {
    PopupDialog popupDialog;

    // public StartFnDecorator(JPanel focusPanel, Container owner) {
    // this.focusPanel = focusPanel;
    // this.owner = owner;
    // initCtrlMap();
    // initOtherKey();
    // }

    public StartFnDecorator(ScreenPerformance performance) {
        this.focusPanel = performance.focusPanel;
        this.owner = performance.owner;
        initCtrlMap();
        if (AccessRightController.getPopupPermission() == true)
            initOtherKey();
    }

    private void initCtrlMap() {
        InputMap ipm = focusPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        Iterator<String> iterator = PerformanceFactory.funcMenuRelationMap.keySet().iterator();
        // ipm.put(KeyStroke.getKeyStroke("control F1"), "1");
        // ipm.put(KeyStroke.getKeyStroke("control F2"), "2");
        // ipm.put(KeyStroke.getKeyStroke("control F3"), "3");
        for (int i = 0; iterator.hasNext(); i++) {
            final String key = iterator.next();
            String actionKey = PerformanceFactory.funcMenuRelationMap.get(key);
            ipm.put(KeyStroke.getKeyStroke(CONTROL_KEY + key), actionKey);
            FrameAction action = ActionFactory.createFrameAction(actionKey);
            action.setMainUI(focusPanel);
            focusPanel.getActionMap().put(actionKey, action);
        }
    }

    /** press * to start popup */
    private void initOtherKey() {
        InputMap ipm = focusPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        popupDialog = PopupDialog.createInstance(owner, focusPanel);
        Action actionStar = ActionFactory.createStarAction(popupDialog, focusPanel);

        ipm.put(KeyStroke.getKeyStroke(KeyEvent.VK_8, InputEvent.SHIFT_MASK), SHIFT_KEY + KEY_8);
        ipm.put(KeyStroke.getKeyStroke(KeyEvent.VK_MULTIPLY, 0), SHIFT_KEY + KEY_8);
        focusPanel.getActionMap().put(SHIFT_KEY + KEY_8, actionStar);
    }
}
