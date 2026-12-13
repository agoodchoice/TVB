package com.etnet.actions.actioninstance;

import java.awt.event.ActionEvent;

import com.etnet.ui.comm.Screen;
import com.etnet.ui.popup.PopupDialog;

/**
 * @classname : StarAction.java
 * @author : chris
 * @version :
 * @data : 2010-11-30
 */
public class StarAction extends ScreenAction {
    private PopupDialog popupDialog;

    public StarAction(PopupDialog popupDialog, Screen focusPanel) {
        this.popupDialog = popupDialog;
        this.focusPanel = focusPanel;
    }

    public void actionPerformed(ActionEvent e) {
        int frameX = (int) focusPanel.getLocationOnScreen().getX();
        int frameY = (int) focusPanel.getLocationOnScreen().getY();
        popupDialog.setLocation(frameX + (focusPanel.getWidth() - popupDialog.getWidth()) / 2, frameY
                + (focusPanel.getHeight() - popupDialog.getHeight()) / 2);
        popupDialog.active(focusPanel.getScreenType());
    }

}
