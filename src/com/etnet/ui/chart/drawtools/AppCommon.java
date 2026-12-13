package com.etnet.ui.chart.drawtools;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;

public class AppCommon {

	public AppCommon() {
		// TODO Auto-generated constructor stub
	}
	
    public static JComboBox createLineTypeSelector(int width) {
        JComboBox result = SwingUiUtil.createStrokePicker();
        result.setModel(new DefaultComboBoxModel(StrokeManager.getAvailableStyleStroke(width)));
        return result;
    }

    public static JComboBox createLineTypeSelector() {
        JComboBox result = SwingUiUtil.createStrokePicker();
        result.setModel(new DefaultComboBoxModel(StrokeManager.getAvailableStyleStroke(2)));
        return result;
    }

    public static JComboBox createLineWidthSelector() {
        JComboBox result = SwingUiUtil.createStrokePicker();
        result.setModel(new DefaultComboBoxModel(StrokeManager.getAvailableWidthStroke(0)));
        return result;
    }
    

}
