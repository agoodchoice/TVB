package com.etnet.ui.limitalarm;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class LimitChangeFireListener {

    private List<ActionListener> actionListeners = new ArrayList<ActionListener>();

    public void addActionListener(ActionListener listener) {
        this.actionListeners.add(listener);
    }

    public void removeActionListener(ActionListener listener) {
        this.actionListeners.remove(listener);
    }

    public void clearActionListeners() {
        this.actionListeners.clear();
    }

    public void fireChange(Object obj) {
        ActionEvent event = new ActionEvent(obj == null ? new Object() : obj, ActionEvent.ACTION_PERFORMED, "");
        for (int i = 0; i < this.actionListeners.size(); i++) {
            this.actionListeners.get(i).actionPerformed(event);
        }
    }
}
