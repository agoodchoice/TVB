package com.etnet.ui.comm;

import java.awt.Color;
import java.awt.Component;
import java.util.HashMap;
import java.util.Vector;

import com.etnet.ui.componets.Refreshable;

/**
 * This class subclass of IQPanel, it is a simulations of JDK's JTabbedPane.
 * 
 * @author IQ team
 */
public class TabPanel extends IQPanel {
    public TabPanel() {
    }

    public TabPanel(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.mappingFieldToComponent();
        this.setBackground(new Color(51, 151, 204));
    }

    protected void createGUI() {
    }

    @Override
    public void active() {

        regFieldsToScreen(true);
    }

    @Override
    public void inactive() {
        this.clearData();
        unRegFieldsToScreen(true);
    }

    public void changeSecCode() {
    }

    @Override
    public Vector<String> getFieldIDs() {
        fieldVector.clear();
        Component IQPanels[] = this.getComponents();
        for (int i = 0; i < IQPanels.length; i++) {
            fieldVector.addAll(((IQPanel) IQPanels[i]).getFieldIDs());
        }
        return fieldVector;
    }

    @Override
    public void clearData() {
        Component comps[] = this.getComponents();
        for (int i = 0; i < comps.length; i++) {
            if (comps[i] instanceof IQPanel) {
                ((IQPanel) comps[i]).clearData();
            }
        }
    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }
        fieldToComponentMap.clear();

        String fieldID = null;

        Vector<String> fieldVector;
        Component comps[] = getComponents();
        IQPanel iqPanel = null;
        for (int i = 0; i < comps.length; i++) {
            if (comps[i] instanceof IQPanel) {
                iqPanel = ((IQPanel) comps[i]);
                fieldVector = iqPanel.getFieldIDs();
                for (int j = 0; j < fieldVector.size(); j++) {
                    fieldID = fieldVector.get(j);
                    fieldToComponentMap.put(fieldID, iqPanel);
                }
            }
        }
    }

    @Override
    public void refresh(String fieldID, Object value) {
        IQPanel iqPanel = (IQPanel) fieldToComponentMap.get(fieldID);
        if (iqPanel != null) {
            iqPanel.refresh(fieldID, value);
        }
    }

    public void setColor() {
    }

    public void setFont() {
    }

    public void setText() {
    }

    public void reconnect() {
    }

    public void changeHeight(double height) {
    	
    }
    
    public void printMsg(boolean isActive) {
        String action = "";
        if (isActive) {
            action = "[inactive] ";
        } else {
            action = "[active] ";
        }

        // System.out.println(action + this.getClass().getSimpleName());
    }
}
