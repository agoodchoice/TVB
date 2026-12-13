package com.etnet.actions.actioninstance;

import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;

import com.etnet.ui.comm.Screen;

/**
 * @classname : ScreenAction.java
 * @author : chris
 * @version :
 * @data : 2010-11-30
 */
public abstract class ScreenAction extends AbstractAction {
    Screen focusPanel;
    int key;
    public final static int KEY_TAB = KeyEvent.VK_TAB;
    /** key "." */
    public final static int KEY_DECIMAL = KeyEvent.VK_DECIMAL;
    /** key "+" */
    public final static int KEY_SUBTRANT = KeyEvent.VK_SUBTRACT;
    /** key "-" */
    public final static int KEY_ADD = KeyEvent.VK_ADD;
    /** key "/" */
    public final static int KEY_DIVIDE = KeyEvent.VK_DIVIDE;
    /** key */
    public static final int KEY_LEFT = KeyEvent.VK_LEFT;
    /** key */
    public static final int KEY_UP = KeyEvent.VK_UP;
    /** key */
    public static final int KEY_RIGHT = KeyEvent.VK_RIGHT;
    /** key */
    public static final int KEY_DOWN = KeyEvent.VK_DOWN;
    /** key */
    public static final int KEY_8 = KeyEvent.VK_NUMPAD8;
    /** key */
    public static final int KEY_2 = KeyEvent.VK_NUMPAD2;

}
