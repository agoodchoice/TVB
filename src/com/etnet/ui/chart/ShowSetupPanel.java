package com.etnet.ui.chart;

import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;

import com.etnet.client.IQController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.chart.resource.SystemProperty;

public class ShowSetupPanel extends BaseJPanel {
    private static final long serialVersionUID = 1L;
    
    private JLabel titleLabel = new JLabel("title");

    private JPanel mainYAxisOptions = new JPanel();
    private JPanel mainchartOptions = new JPanel();
    private JPanel subchartOptions = new JPanel();
    //private JPanel subchartOptions2 = new JPanel();
    
    
    private JCheckBox show_yaxis_Hi_mainChart_ChkBox = new JCheckBox("hi", true);
    private JCheckBox show_yaxis_Lo_mainChart_ChkBox = new JCheckBox("lo", true);
    private JCheckBox show_yaxis_Cl_mainChart_ChkBox = new JCheckBox("last", true);
    private JCheckBox show_yaxis_datetime_mainChart_ChkBox = new JCheckBox("datetime", true);
    private JCheckBox show_yaxis_OHLC_mainChart_ChkBox = new JCheckBox("OHLC", true);
    
    private JCheckBox show_TI_name_mainChart_ChkBox = new JCheckBox("option 1", true);
    private JCheckBox show_TI_value_mainChart_ChkBox = new JCheckBox("option 2", true);
    
    private JCheckBox show_TI_name_subChart_ChkBox =  new JCheckBox("option 1", true);
    private JCheckBox show_TI_value_subChart_ChkBox =  new JCheckBox("option 2", true);
    
    double autoResizeRatio = IQController.monitorRatio;

    public ShowSetupPanel(){
    	setLayout();
    	this.changeText();
    	DataModel model = SystemProperty.getDefaultModel(); 
    	setData2Panel(model);
    }
    
    private void setLayout() {
//        ButtonGroup approxSwitchBtnGp = new ButtonGroup();
//        approxSwitchBtnGp.add(approxSwitchOnBtn);
//        approxSwitchBtnGp.add(approxSwitchOffBtn);
        TableLayout thisTableLayout = new TableLayout(new double[][] { { 25*autoResizeRatio, 370*autoResizeRatio, TableLayout.FILL },
            { 25*autoResizeRatio, 25*autoResizeRatio, 30*autoResizeRatio, 59*1.5*autoResizeRatio, 25*autoResizeRatio, 59*autoResizeRatio, 
              25*autoResizeRatio, 59*autoResizeRatio,25*autoResizeRatio, 59*autoResizeRatio,
        		TableLayout.FILL } });
        
	    this.setLayout(thisTableLayout);
	    this.add(titleLabel, "1, 1, LEFT, TOP");
	    //this.add(mainchartOptions, "1, 3");
	    //this.add(subchartOptions, "1, 5");
	    this.add(mainYAxisOptions, "1, 3");
        this.add(mainchartOptions, "1, 5");
	    this.add(subchartOptions, "1, 7");
	    
	    TableLayout layout = new TableLayout(new double[][] { { 25*autoResizeRatio, 150*autoResizeRatio, 150*autoResizeRatio, TableLayout.FILL },
            { TableLayout.FILL } });
	    
	    TableLayout yaxislayout = new TableLayout(new double[][] { { 25*autoResizeRatio, TableLayout.FILL, TableLayout.FILL,TableLayout.FILL,   },
	            { TableLayout.FILL,   TableLayout.FILL} });
	    
	    mainYAxisOptions.setLayout(yaxislayout);
	    mainchartOptions.setLayout(layout);
	    subchartOptions.setLayout(layout);
	    //subchartOptions2.setLayout(layout);
	    
	    mainYAxisOptions.add(show_yaxis_Cl_mainChart_ChkBox, "1, 1");
	    mainYAxisOptions.add(show_yaxis_Hi_mainChart_ChkBox, "2, 1");
	    mainYAxisOptions.add(show_yaxis_Lo_mainChart_ChkBox, "3, 1");
	    
	    mainYAxisOptions.add(show_yaxis_datetime_mainChart_ChkBox, "1, 0");
	    mainYAxisOptions.add(show_yaxis_OHLC_mainChart_ChkBox, "2, 0, 3,0");
	    
	    mainchartOptions.add(show_TI_name_mainChart_ChkBox, "1, 0");
	    mainchartOptions.add(show_TI_value_mainChart_ChkBox, "2, 0");
	    
	    subchartOptions.add(show_TI_name_subChart_ChkBox, "1, 0");
	    subchartOptions.add(show_TI_value_subChart_ChkBox, "2, 0");
	    
	    //subchartOptions2.add(show_TI_name_subChart_ChkBox, "1, 0");
        //subchartOptions2.add(show_TI_value_subChart_ChkBox, "2, 0");
    }

    
    private void addActionListener() {
    	
    }
    
	@Override
	public void changeText() {
		// TODO Auto-generated method stub
		
		titleLabel.setText(SystemProperty.getResource("ChartSetJPanel.JTreeNode17B.text"));
		
		mainYAxisOptions.setBorder(BorderFactory.createTitledBorder(SystemProperty.getResource("ShowSetup.mainYAxisOptions")));
		
        mainchartOptions.setBorder(BorderFactory.createTitledBorder(SystemProperty
                .getResource("ShowSetup.mainChart.title")));
        
        subchartOptions.setBorder(BorderFactory.createTitledBorder(SystemProperty
                .getResource("ShowSetup.subChart.title")));
        
        show_TI_name_mainChart_ChkBox.setText(SystemProperty.getResource("ShowSetup.TIName.checkbox"));
        show_TI_value_mainChart_ChkBox.setText(SystemProperty.getResource("ShowSetup.TIValue.checkbox"));
        
        
        show_TI_name_subChart_ChkBox.setText(SystemProperty.getResource("ShowSetup.TIName.checkbox"));
        //show_TI_name_subChart_ChkBox.setText("AAA");
        show_TI_value_subChart_ChkBox.setText(SystemProperty.getResource("ShowSetup.TIValue.checkbox"));
        
        show_yaxis_Hi_mainChart_ChkBox.setText(SystemProperty.getResource("ShowSetup.high.checkbox"));
        show_yaxis_Lo_mainChart_ChkBox.setText(SystemProperty.getResource("ShowSetup.low.checkbox"));
        show_yaxis_Cl_mainChart_ChkBox.setText(SystemProperty.getResource("ShowSetup.last.checkbox"));
        
        show_yaxis_datetime_mainChart_ChkBox.setText(SystemProperty.getResource("ShowSetup.datetime.checkbox"));
        show_yaxis_OHLC_mainChart_ChkBox.setText(SystemProperty.getResource("ShowSetup.OHLC.checkbox"));
        
        setFont();
	}
	
    public void setFont() {
        Font font = SystemProperty.getSystemFont();
        
        
        
        Font font_label = new Font(font.getName(),Font.PLAIN,(int)(font.getSize()*autoResizeRatio));
        
        titleLabel.setFont(new Font(font.getName(), Font.BOLD, (int)((font.getSize() + 1)*autoResizeRatio)));
        
        mainYAxisOptions.setFont(font_label);
        mainchartOptions.setFont(font_label);
        subchartOptions.setFont(font_label);
        //subchartOptions2.setFont(font1);

        Font font_checkbox = new Font(font.getName(), font.getStyle(), (int)((font.getSize() + 1)*autoResizeRatio));
	   show_yaxis_Cl_mainChart_ChkBox.setFont(font_checkbox);
	   show_yaxis_Hi_mainChart_ChkBox.setFont(font_checkbox);
	   show_yaxis_Lo_mainChart_ChkBox.setFont(font_checkbox);
	   
	   show_yaxis_datetime_mainChart_ChkBox.setFont(font_checkbox);
	   show_yaxis_OHLC_mainChart_ChkBox.setFont(font_checkbox);
	   
	   show_TI_name_mainChart_ChkBox.setFont(font_checkbox);
	   show_TI_value_mainChart_ChkBox.setFont(font_checkbox);
	   
	   show_TI_name_subChart_ChkBox.setFont(font_checkbox);
	   show_TI_value_subChart_ChkBox.setFont(font_checkbox);
	   
    }
    
	@Override
	public void setData2Model(DataModel model) {
		int retVal = 0;
		
		if(show_yaxis_Hi_mainChart_ChkBox.isSelected()) {
			retVal |= ResManager.TV3_HIGH_PRICE;
		}
		if(show_yaxis_Lo_mainChart_ChkBox.isSelected()) {
			retVal |= ResManager.TV3_LOW_PRICE;
		}
		if(show_yaxis_Cl_mainChart_ChkBox.isSelected()) {
			retVal |= ResManager.TV3_LAST_PRICE;
		}

		if(show_yaxis_datetime_mainChart_ChkBox.isSelected()) {
			retVal |= ResManager.TV3_SHOW_TIME;
		}
		if(show_yaxis_OHLC_mainChart_ChkBox.isSelected()) {
			retVal |= ResManager.TV3_SHOW_OHLC;
		}

		
		if(show_TI_name_mainChart_ChkBox.isSelected()) {
			retVal |= ResManager.TV3_MAIN_TI_NAME;
		}
		if(show_TI_value_mainChart_ChkBox.isSelected()) {
			retVal |= ResManager.TV3_MAIN_TI_VALUE;
		}


		if(show_TI_name_subChart_ChkBox.isSelected()) {
			retVal |= ResManager.TV3_SUB_TI_NAME;
		}
		if(show_TI_value_subChart_ChkBox.isSelected()) {
			retVal |= ResManager.TV3_SUB_TI_VALUE;
		}

		model.setTv3ShowStyle(retVal);
		
		// System.err.println("~~~~~~~~~~~~^^^^..setData2Model(), model.style=" + model.getTv3ShowStyle());
	}

	@Override
	public void setData2Panel(DataModel model) {
		// TODO Auto-generated method stub
		int showStyle = model.getTv3ShowStyle();
		
		show_yaxis_Hi_mainChart_ChkBox.setSelected((showStyle & ResManager.TV3_HIGH_PRICE) != 0);
		show_yaxis_Lo_mainChart_ChkBox.setSelected((showStyle & ResManager.TV3_LOW_PRICE) != 0);
		show_yaxis_Cl_mainChart_ChkBox.setSelected((showStyle & ResManager.TV3_LAST_PRICE) != 0);
		
		show_yaxis_datetime_mainChart_ChkBox.setSelected((showStyle & ResManager.TV3_SHOW_TIME) != 0);
		show_yaxis_OHLC_mainChart_ChkBox.setSelected((showStyle & ResManager.TV3_SHOW_OHLC) != 0);

		show_TI_name_mainChart_ChkBox.setSelected((showStyle & ResManager.TV3_MAIN_TI_NAME) != 0);
		show_TI_value_mainChart_ChkBox.setSelected((showStyle & ResManager.TV3_MAIN_TI_VALUE) != 0);
		
		show_TI_name_subChart_ChkBox.setSelected((showStyle & ResManager.TV3_SUB_TI_NAME) != 0);
		show_TI_value_subChart_ChkBox.setSelected((showStyle & ResManager.TV3_SUB_TI_VALUE) != 0);

	}

}
