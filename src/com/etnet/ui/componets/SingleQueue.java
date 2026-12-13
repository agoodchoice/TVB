package com.etnet.ui.componets;

import java.awt.Font;

import javax.swing.JLabel;

import info.clearthought.layout.TableLayout;

public class SingleQueue  extends JLabel implements Resizable, Refreshable {

    private IQLabel nameLabel = new IQLabel();
    private IQLabel valueLabel = new IQLabel();
    private double ratio_left = TableLayout.PREFERRED;
    private double ratio_right = TableLayout.FILL;

	public SingleQueue(IQLabel nameLabel, IQLabel valueLabel, double ratio_left) {
		this.ratio_left = ratio_left;
		createGUI();
	}
	
	public SingleQueue(IQLabel nameLabel, IQLabel valueLabel, double ratio_left, double ratio_right) {
		this.ratio_right = ratio_right;
		this.ratio_left = ratio_left;
		createGUI();
	}

	public SingleQueue(IQLabel nameLabel, IQLabel valueLabel) {
		createGUI();
	}
	
    private void createGUI() {
        this.setOpaque(false);
        nameLabel.setHorizontalAlignment(IQLabel.LEFT);
        valueLabel.setHorizontalAlignment(IQLabel.LEFT);
        
        double[][] size = null;
        //size = new double[][] { { ratio_left, TableLayout.FILL, ratio_right }, { TableLayout.FILL } };
        size = new double[][] { { ratio_left, ratio_right }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        
        this.add(nameLabel, "0,0");
        this.add(valueLabel, "1,0");
    }
    


	public void refresh(String fieldID, Object value) {

		
	}

	public void refresh(String fieldID, Object value, boolean isSnapshot) {

		
	}

	public Font getBaseFont() {
		// TODO Auto-generated method stub
		return null;
	}

	public void setBaseFont(Font baseFont) {
		// TODO Auto-generated method stub
		
	}

}
