package com.etnet.actions.actioninstance;

import java.awt.event.ActionEvent;

import com.etnet.ui.comm.Screen;

/**
 * @classname : NormalAction.java
 * @author : chris
 * @version :
 * @data : 2010-12-2
 */
public class NormalAction extends ScreenAction {
    public NormalAction(Screen focusPanel, int key) {
        this.focusPanel = focusPanel;
        this.key = key;
    }

    public void actionPerformed(ActionEvent e) {
        ((Screen) focusPanel).keyPressed(key);
    }

}
