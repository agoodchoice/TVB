package com.etnet.actions.actioninstance;

import com.etnet.ui.comm.Screen;
import com.etnet.ui.popup.PopupDialog;

/**
 * @classname : ActionFactory.java
 * @author : chris
 * @version :
 * @data : 2010-11-24
 */
public class ActionFactory {

    private static ActionFactory actionFactory = null;

    private ActionFactory() {

    }

    public static ActionFactory getInstance() {
        if (actionFactory == null) {
            actionFactory = new ActionFactory();
        }
        return actionFactory;
    }

    public static FrameAction createFrameAction(String key) {
        return new FrameAction(key);
    }

    public static StarAction createStarAction(PopupDialog popupDialog, Screen focusPanel) {
        return new StarAction(popupDialog, focusPanel);
    }

    // public static TabAction createTabAction(JPanel focusPanel){
    // return new TabAction(focusPanel);
    // }
    //
    // public static DeciAction createDeciAction(JPanel focusPanel){
    // return new DeciAction(focusPanel);
    // }

    public static NormalAction createNormalAction(Screen focusPanel, int key) {
        return new NormalAction(focusPanel, key);
    }

}
