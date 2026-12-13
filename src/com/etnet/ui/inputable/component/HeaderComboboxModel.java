package com.etnet.ui.inputable.component;

import java.util.Vector;

import javax.swing.DefaultComboBoxModel;
import javax.swing.event.ListDataEvent;
import javax.swing.event.ListDataListener;

import com.etnet.ui.inputable.bean.HisStack;

public class HeaderComboboxModel extends DefaultComboBoxModel {
    public HeaderComboboxModel() {
        super();
    }

    public HeaderComboboxModel(Vector<?> v) {
        super(v);
    }

    public HeaderComboboxModel(HisStack hisStack) {
        super(hisStack.getVector());
    }

    public void fireIntervalAdded(Object source, int index0, int index1) {
        Object[] listeners = listenerList.getListenerList();
        ListDataEvent e = null;

        for (int i = listeners.length - 2; i >= 0; i -= 2) {
            if (listeners[i] == ListDataListener.class) {
                if (e == null) {
                    e = new ListDataEvent(source, ListDataEvent.INTERVAL_ADDED, index0, index1);
                }
                try {
                    ((ListDataListener) listeners[i + 1]).intervalAdded(e);
                } catch (IndexOutOfBoundsException e2) {
                    // TODO: handle exception
                }
            }
        }
    }

    public void fireContentsChanged(Object source, int index0, int index1) {
        Object[] listeners = listenerList.getListenerList();
        ListDataEvent e = null;

        for (int i = listeners.length - 2; i >= 0; i -= 2) {
            if (listeners[i] == ListDataListener.class) {
                if (e == null) {
                    e = new ListDataEvent(source, ListDataEvent.CONTENTS_CHANGED, index0, index1);
                }
                ((ListDataListener) listeners[i + 1]).contentsChanged(e);
            }
        }
    }
}
