package com.etnet.ui.comm;

import java.util.Map;

import javax.swing.JFrame;
import javax.swing.JPanel;

public interface FunctionView {
    int EMBED_SCREEN_FUNCTIONVIEW = 0;
    int POPUP_SCREEN_FUNCTIONVIEW = 1;
    int POPUP_WEB_FUNCTIONVIEW = 2;


    
    public String getCodeForController();

    public boolean isFromAHScreen();

    public boolean needTransCode();

    public int getFunctionViewType();

    public void setFunctionViewID(Integer functionViewID);

    /**
     * Every impl classes should have an unqiue ID. This method is to return the ID of the function view.
     */
    public Integer getFunctionViewID();

    /**
     * Active this screen, it will send subscribe request.
     */
    public abstract void active(String code);

    /**
     * Active this screen, it will send unSubscribe request.
     */
    public abstract void inactive();
    
    public abstract boolean isActive();

    public abstract boolean isBelongToFIQ();

    /*
     * to return the JPanel such that the right-hand side content area only. Not all implementation need to return a
     * real instance.
     * @return Jpanel is the implementation have a Jpanel, otherwise null
     * @since Feb 2004
     */
    public JPanel getContentAreaPanel();

    public void active(Map<Object, Object> linkInfoMap);

    public abstract void setColor();

    public abstract void setFont();

    public abstract void setText();

    public void setFocus();

    public abstract void changeLanguage();

    public void setFrame(JFrame frame);

    public void windowDeIconified();
}
