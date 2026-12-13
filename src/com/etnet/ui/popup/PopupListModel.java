package com.etnet.ui.popup;

import java.util.List;

import javax.swing.DefaultListModel;

import com.etnet.actions.bean.KeyboardStruct;
import com.etnet.ui.ResManager;

/**
 * @classname : PopupListModel.java
 * @author : chris
 * @version :
 * @data : 2010-11-2
 */
public class PopupListModel extends DefaultListModel {
    List<KeyboardStruct> keyboardList;

    public PopupListModel(PopupDialog parentDialog) {
    }

    // public Object getElementAt(int index) {
    // KeyboardStruct keyboardStruct = null;
    // if(keyboardList != null){
    // keyboardStruct = keyboardList.get(index);
    // }
    // return keyboardStruct;
    // }

    public boolean fireDataChanged(String num) {
        keyboardList = ResManager.getStructList(num);
        if (keyboardList == null || keyboardList.size() == 0) {
            return false;
        }
        if (keyboardList != null && keyboardList.size() != 0) {
            this.removeAllElements();
            for (int i = 0; i < keyboardList.size(); i++) {
                this.addElement(keyboardList.get(i));
            }
        }
        return true;
    }

    public void fireDefaultData() {
        keyboardList = ResManager.getDefaultStructList();
        if (keyboardList != null && keyboardList.size() != 0) {
            this.removeAllElements();
            for (int i = 0; i < keyboardList.size(); i++) {
                this.addElement(keyboardList.get(i));
            }
        }
    }

}
