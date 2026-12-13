package com.etnet.actions.actioninstance;

import java.awt.event.ActionEvent;

import javax.swing.JPanel;

import com.etnet.actions.PerformanceController;

/**
 * @classname : FrameFunction.java
 * @author : chris
 * @version :
 * @data : 2010-10-28
 */
public class FrameAction extends ScreenAction {

    protected JPanel mainUI;
    private String actionKey;

    public FrameAction(String actionKey) {
        this.actionKey = actionKey;
    }

    public void actionPerformed(ActionEvent actionEvent) {
        PerformanceController.actionChanged(actionKey);
    }

    public void setMainUI(JPanel mainUI) {
        this.mainUI = mainUI;
    }
}
