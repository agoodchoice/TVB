package com.etnet.ui.menubar;

import javax.swing.Icon;

import com.etnet.ui.componets.IQLabel;

public class IQMenuItem extends IQLabel {
    private IQMenu parentMenu;
    private Integer funcViewID;
    private Object screenOption;
    private IQPopupMenu popupMenu;

    public IQMenuItem(String text, Icon icon, int horizontalAlignment) {
        super(text, icon, horizontalAlignment);
    }

    public IQMenuItem(String text, int horizontalAlignment) {
        super(text, horizontalAlignment);
    }

    public IQMenuItem(String text) {
        super(text);
    }

    public IQMenuItem(Icon image, int horizontalAlignment) {
        super(image, horizontalAlignment);
    }

    public IQMenuItem(Icon image) {
        super(image);
    }

    public IQMenuItem() {
    }

    public void setParentMenu(IQMenu menu) {
        this.parentMenu = menu;
    }

    public IQMenu getParentMenu() {
        return parentMenu;
    }

    public Integer getFuncViewID() {
        return funcViewID;
    }

    public void setFuncViewID(Integer funcViewID) {
        this.funcViewID = funcViewID;
    }

    public IQPopupMenu getPopupMenu() {
        return popupMenu;
    }

    public void setPopupMenu(IQPopupMenu popupMenu) {
        this.popupMenu = popupMenu;
    }

    public Object getScreenOption() {
        return screenOption;
    }

    public void setScreenOption(Object screenOption) {
        this.screenOption = screenOption;
    }

}
