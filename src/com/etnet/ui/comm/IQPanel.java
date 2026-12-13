package com.etnet.ui.comm;

import java.awt.Component;
import java.awt.Frame;
import java.util.Map;
import java.util.Vector;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.etnet.ui.componets.Refreshable;

/**
 * This class is mini unit of IQ GUI, it can refresh specify field.
 * 
 * @author IQ team
 */
public abstract class IQPanel extends JPanel implements Refreshable {
    protected Map<String, Refreshable> fieldToComponentMap;
    // store all filed ID for IQPanel
    protected Vector<String> fieldVector = new Vector<String>();
    // the screen which this IQPanel on
    protected Screen screen;

    protected boolean isActive = false;
    protected boolean isTV_Mode3 = false;
    
    public boolean isTV_Mode3(){
    	return this.isTV_Mode3;
    }
    
    public void setTV_Mode3(boolean isTV_Mode3){
    	this.isTV_Mode3 = isTV_Mode3;
    }
    
    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }

    public void setScreen(Screen screen) {
        this.screen = screen;
    }

    public void regFieldsToScreen(boolean bSubmit) {
        screen.regFields(screen.getCode(), getFieldIDs(), this, bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        screen.unRegFields(screen.getCode(), getFieldIDs(), this, bSubmit);
    }

    /**
     * Active this panel, it will register field ID and send subscribe request.
     */
    public void active() {
    }

    /**
     * Active this panel, it will unregister field ID and send unSubscribe request.
     */
    public void inactive() {
    }

    /**
     * Mapping filed ID to Component, it is used for update data.
     */
    public void mappingFieldToComponent() {
    }

    /**
     * Get all field ID of this IQPanel.
     * 
     * @return
     */
    public Vector<String> getFieldIDs() {
        return fieldVector;
    }

    public void refresh(String code,  String fieldID, Object value, boolean isSnapshot) {
    	// this.refresh(fieldID,  value,  isSnapshot); 
    }
    
    public void refresh(String fieldID, Object value, boolean isSnapshot) {
        try {
            Refreshable comp = fieldToComponentMap.get(fieldID);
            if ((comp != null) && (value != null)) {
                comp.refresh(fieldID, value, isSnapshot);
            }
        } catch (Exception e) {
            // System.out.println("[" + this.getClass().getSimpleName() +
            // "]  refresh err, ID = " + fieldID + ", value = " +
            // value.toString());
            // System.out.println("[" + this.getClass().getSimpleName() + "]  refresh err, ID = " + fieldID);
            e.printStackTrace();
        }
    }

    /**
     * Refresh value for specify fieldID's component.
     * 
     * @param fieldID
     *            the field will be refreshed
     * @param value
     *            new value of specify field
     */
    // public abstract void refresh(String fieldID, Object value);
    public void refresh(String fieldID, Object value) {
        refresh(fieldID, value, false);
    }

    public void changeSecCode(String newCode) {

    }

    /**
     * Clear the data of this IQPanel.
     */
    public abstract void clearData();

    public void setColor() {
    }

    public void setFont() {
    }

    public void setText() {
    }

    public static Frame findParentFrame(Component component) {
        Frame frame = (Frame) SwingUtilities.getAncestorOfClass(Frame.class, component);
        return frame;
    }

}
