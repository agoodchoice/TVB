package com.etnet.ui.popup;

import java.util.List;

import javax.swing.DefaultListModel;

/**
 * @classname : PopupInfoListMedel.java
 * @author : chris
 * @version :
 * @data : 2010-12-27
 */
public class PopupInfoListModel extends DefaultListModel {

    public boolean fireDataChanged(List<PopupInfoStruct> list) {
        this.removeAllElements();
        if (list != null && list.size() != 0) {
            for (int i = 0; i < list.size(); i++) {
                this.addElement(list.get(i));
            }
        }
        return true;
    }
}
