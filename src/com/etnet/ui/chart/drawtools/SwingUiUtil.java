package com.etnet.ui.chart.drawtools;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Paint;
import java.awt.Stroke;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;

import javax.swing.JComboBox;

import org.jfree.io.SerialUtilities;




public class SwingUiUtil {

	public SwingUiUtil() {
		// TODO Auto-generated constructor stub
	}
	
    private static StrokeRenderer strokeRender = new StrokeRenderer();

    public static JComboBox createStrokePicker() {
        JComboBox result = new JComboBox();
        result.setRenderer(strokeRender);
        return result;
    }
    
    
    
}
