package com.etnet.ui.chart;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Hashtable;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSlider;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import com.etnet.client.IQController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.color.my.ColorButton;
import com.etnet.ui.chart.commchart.panel.composite.CombinedChartDataPanel;
import com.etnet.ui.chart.drawtools.StyleBean;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.chart.resource.SystemProperty;

public class ChartColourJPanel extends BaseJPanel {
    private static final long serialVersionUID = 1L;

    private JLabel titleLabel;

    private JPanel chartThemeSelectPane;
    private JLabel chartThemeSelectTip;
    private JRadioButton chartThemeSelectDefaultOpt;
    private JRadioButton chartThemeSelectLightOpt;
    private JRadioButton chartThemeSelectDarkOpt;

    private JPanel chartShapeColorEditPane;
    private JPanel chartBackgroundColorDeeepEditPane;
    private JLabel shapeCandleUpperTipLabel;
    private JLabel shapeCandleLowerTipLabel;
    private JLabel shapeLineTipLabel;
    private JLabel shapeHighLowTipLabel;
    private JLabel shapeAreaTipLabel;
    private ColorButton shapeCandleUpperColorEditor;
    private ColorButton shapeCandleLowerColorEditor;
    private ColorButton shapeLineColorEditor;
    private ColorButton shapeHighLowColorEditor;
    private ColorButton shapeAreaColorEditor;
    private javax.swing.JCheckBox checkBox_BoldTILine = new javax.swing.JCheckBox();
    
    private javax.swing.JSlider slider = new javax.swing.JSlider(SwingConstants.HORIZONTAL, 1, 20, 5);
    private JLabel sliderValue = new JLabel("");
    private JLabel sliderTitle = new JLabel("");
    private JPanel sliderPanel= new JPanel();
    
    double autoResizeRatio = IQController.monitorRatio;
    JLabel shapeSetup = new JLabel();

    
    private JLabel colorfromLabel;
    private JLabel colorToLabel;
    private ColorButton colorFromEditor;
    private ColorButton colorToEditor;
    private boolean isTV_Mode3 = false;
    //private boolean isShowBackGroundColorSetting = true;
    // private CompareChartPanel compareChartPanel;

    public void setShowBackGroundColorSetting(boolean isShowBackGroundColorSetting) {
    	// Normally this incoming value is false. 
    	chartBackgroundColorDeeepEditPane.setVisible(isShowBackGroundColorSetting);
    }
    
    public ChartColourJPanel() {
    	this(false);
    }
    
    public ChartColourJPanel(boolean isTV_Mode3) {
    	this.isTV_Mode3 = isTV_Mode3;
        initComponents();
        changeText();
        setData2Panel(SystemProperty.getDefaultModel(this.isTV_Mode3));
        moreInit();
    }

    public void moreInit() {
        ActionListener actionListener = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Object source = e.getSource();
                if (source == chartThemeSelectDefaultOpt && chartThemeSelectDefaultOpt.isSelected()) {
                    fireSchemeChanged(DataModel.COLOR_THEME_APP);
                    return;
                }
                if (source == chartThemeSelectLightOpt && chartThemeSelectLightOpt.isSelected()) {
                    fireSchemeChanged(DataModel.COLOR_THEME_LIGHT);
                    return;
                }
                if (source == chartThemeSelectDarkOpt && chartThemeSelectDarkOpt.isSelected()) {
                    fireSchemeChanged(DataModel.COLOR_THEME_DARK);
                    return;
                }
            }
        };
        chartThemeSelectDefaultOpt.addActionListener(actionListener);
        chartThemeSelectLightOpt.addActionListener(actionListener);
        chartThemeSelectDarkOpt.addActionListener(actionListener);
        
        if(this.isTV_Mode3) {
        	chartThemeSelectDefaultOpt.setEnabled(false);
        	chartThemeSelectLightOpt.setEnabled(false);
        	
        	chartThemeSelectDarkOpt.setEnabled(true);
        	chartThemeSelectDarkOpt.setSelected(true);
        }
        
    }

    private void initComponents() {
    	// this.removeAll();
        titleLabel = new JLabel("title");

        chartThemeSelectPane = createChartThemeSelectPane();
        chartShapeColorEditPane = createChartShapeColorEditPane();
        
        chartBackgroundColorDeeepEditPane = createChartBackgroundCColorDeeepEditPane();
        // compareChartPanel = new CompareChartPanel();
        setLayout(false);
        
    }

    private void initSlide() {
//    	AnimationTimeMin=1
//    			AnimationTimeMax=10
//    			AnimationTimeDefault=5
        String maxValue = ResManager.getInstance().getSystemCfg("AnimationTimeMax");
        String minValue = ResManager.getInstance().getSystemCfg("AnimationTimeMin");
        String currentValue = ResManager.getInstance().getSystemCfg("AnimationTimeDefault");
        
        if(maxValue == null) {
        	maxValue = "10";
        }
        if(minValue == null) {
        	minValue = "1";
        }
        if(currentValue == null) {
        	currentValue = "2";
        }
        
    	StyleBean style = StyleBean.getDrawCfg(ResManager.Animation_Time_Key, ResManager.DARK_COLOR_STYLE);
    	if(style != null) {
    		//style = new StyleBean(ResManager.Animation_Time_Key, animotionTime);
    		Integer value = style.width *2 /1000;
    		currentValue = "" + value;
    	}
    	
        slider = new javax.swing.JSlider(SwingConstants.HORIZONTAL, 
        		Integer.parseInt(minValue), Integer.parseInt(maxValue), Integer.parseInt(currentValue));
        
        TableLayout AnimationLabel_tly = new TableLayout(new double[][] { 
    	    { 150, TableLayout.FILL, 5 },
            {TableLayout.FILL } });
        
        this.sliderPanel.removeAll();
        this.sliderPanel.setLayout(AnimationLabel_tly);
        //LEFT, TOP
        //this.add(this.checkBox_BoldTILine, "1, 7,1, 9, LEFT, TOP");
        this.sliderPanel.add(sliderValue,"0, 0, CENTER, CENTER" );
        this.sliderPanel.add(slider, "1, 0");
        sliderValue.setVerticalTextPosition(SwingConstants.CENTER);
//        sliderValue.setOpaque(true);
//        sliderValue.setBackground(Color.RED);
        
        slider.setMajorTickSpacing(25);
        slider.setPaintTicks(true);
        java.util.Hashtable<Integer,JLabel> labelTable = new java.util.Hashtable<Integer,JLabel>();
//        labelTable.put(new Integer(10), new JLabel("1.0"));
//        labelTable.put(new Integer(75), new JLabel("0.75"));
//        labelTable.put(new Integer(50), new JLabel("0.50"));
//        labelTable.put(new Integer(25), new JLabel("0.25"));
//        labelTable.put(new Integer(0), new JLabel("0.0"));
        for(int i= Integer.parseInt(minValue); i<= Integer.parseInt(maxValue); i++) {
        	labelTable.put(new Integer(i), new JLabel("" + i/2.0));
        	labelTable.put(new Integer(i+1), new JLabel("" + i +".0"));
        }
        slider.setLabelTable( labelTable );
        slider.setPaintLabels(true);
//        slider.setMajorTickSpacing(5);
          slider.setMinorTickSpacing(1);
//        slider.setPaintTicks(true);
//        slider.setPaintLabels(true);
        slider.addChangeListener(new ChangeListener() {
			public void stateChanged(ChangeEvent e) {
				// TODO Auto-generated method stub
				// System.out.println("Current Value: " + slider.getValue());
				float value = slider.getValue()/2.0f;
				//sliderValue.setText("  Ani  Time: " + value + " S");
				//int  animotionTime =  slider.getValue();
				changeText();
				//CombinedChartDataPanel.setAnimotionTime(animotionTime* 1000/2);
			}
        });

        
       // this.sliderPanel.removeAll();
        
        //sliderValue.setText("  Ani Time: " + slider.getValue()/2.0f + " S");
        changeText();
		if(!this.isTV_Mode3) {
		    this.sliderPanel.setVisible(false);
		}
    }
    
    public int getSliderValue() {
    	int  animotionTime =  slider.getValue();
    	return animotionTime* 1000/2;
    }
    
    public void setLayout(boolean isTV2) {
    	this.removeAll();
		initSlide();
		TableLayout thisTableLayout = new TableLayout(new double[][] { 
    	    { 25*autoResizeRatio, 370*autoResizeRatio, TableLayout.FILL },
            { 25*autoResizeRatio, 25*autoResizeRatio, 25*autoResizeRatio, 
    	     20*autoResizeRatio,  15*autoResizeRatio, 150*autoResizeRatio,
    	     15*autoResizeRatio, 92*autoResizeRatio,   15*autoResizeRatio, 
    	     15*autoResizeRatio, 5*autoResizeRatio, 40*autoResizeRatio,
    	     TableLayout.FILL } });
		
    	if(this.isTV_Mode3) {
        	thisTableLayout = new TableLayout(new double[][] { 
	    	    { 25*autoResizeRatio, 370*autoResizeRatio, TableLayout.FILL },
	    	    
	            { 25*autoResizeRatio, 25*autoResizeRatio, 25*autoResizeRatio, 
	    	     20*autoResizeRatio,  15*autoResizeRatio, (150-10 +10)*autoResizeRatio,
	    	     (15 -10)*autoResizeRatio, (92-10 -5)*autoResizeRatio,   15*autoResizeRatio, 
	    	     15*autoResizeRatio, 5*autoResizeRatio, (40+20)*autoResizeRatio,
	    	     TableLayout.FILL } });
    	     //15*autoResizeRatio, 125*autoResizeRatio, TableLayout.FILL } });
	    }
    	
    	// System.err.println("---this.isTV_Mode3=" + this.isTV_Mode3 + "\t isTV2=" + isTV2);
    	
	    this.setLayout(thisTableLayout);
	    this.add(titleLabel, "1, 1, LEFT, TOP");
	    this.add(chartThemeSelectPane, "1, 3");
	    this.add(chartShapeColorEditPane, "1, 5");
   // this.add(chartBackgroundColorDeeepEditPane, "1, 7");
    // this.add(chartBackgroundColorDeeepEditPane, "1, 7");
	    if(isTV2) {
	    	this.add(chartBackgroundColorDeeepEditPane, "1, 7");
	    	this.add(this.checkBox_BoldTILine, "1, 9, LEFT, TOP");
	    	this.add(this.sliderPanel, "1, 11, 2, 11 ");
	    	
	    	// this.sliderPanel.setOpaque(false);
	    	//this.sliderPanel.setBackground(Color.RED);
//	        private javax.swing.JSlider slider = new javax.swing.JSlider(SwingConstants.VERTICAL, 5, 1,100);
//	        private JLabel sliderValue = new JLabel("");
//	        private JPanel sliderPanel= new JPanel();

	    	
	    }else {
	    	this.add(this.checkBox_BoldTILine, "1, 7,1, 9, LEFT, TOP");
	    }
	    // System.err.println("---isTV2 =" + isTV2);
    }
    
    public void disableBoldLineFunction() {
    	this.checkBox_BoldTILine.setEnabled(false);
    	this.setLayout(true);
    }
    
    private JPanel createChartThemeSelectPane() {
        chartThemeSelectTip = new JLabel("background");
        chartThemeSelectDefaultOpt = new JRadioButton("opt 1");
        chartThemeSelectLightOpt = new JRadioButton("opt 2");
        chartThemeSelectDarkOpt = new JRadioButton("opt 3");
        ButtonGroup chartThemeSelectOptGp = new ButtonGroup();
        chartThemeSelectOptGp.add(chartThemeSelectDefaultOpt);
        chartThemeSelectOptGp.add(chartThemeSelectLightOpt);
        chartThemeSelectOptGp.add(chartThemeSelectDarkOpt);

        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, 65*autoResizeRatio, 90*autoResizeRatio, 60*autoResizeRatio, 60*autoResizeRatio, TableLayout.FILL },
                { TableLayout.FILL } }));
        result.add(chartThemeSelectTip, "1, 0");
        result.add(chartThemeSelectDefaultOpt, "2, 0");
        result.add(chartThemeSelectLightOpt, "3, 0");
        result.add(chartThemeSelectDarkOpt, "4, 0");
        return result;
    }

    private JPanel createChartBackgroundCColorDeeepEditPane() {
//        shapeCandleUpperTipLabel = new JLabel("1");
//        shapeCandleLowerTipLabel = new JLabel("2");
        colorfromLabel = new JLabel("L1");
        colorToLabel = new JLabel("L2");

        
        colorFromEditor = new ColorButton();
        colorToEditor = new ColorButton(); 
        //shapeCandleLowerColorEditor = new ColorButton();

        double vGap = 5*autoResizeRatio;
        double vRowHeight = 20*autoResizeRatio;
        JPanel result = new JPanel(new TableLayout(new double[][] {
                { 10 / 370d, 180 / 370d, 100 / 370d, TableLayout.FILL },
                { 0, vRowHeight, vGap, vRowHeight,
                        TableLayout.FILL } }));
        
        result.add(colorfromLabel, "1, 1");
        result.add(colorToLabel, "1, 3");
//        result.add(shapeHighLowTipLabel, "1, 5");
//        result.add(shapeLineTipLabel, "1, 7");
//        result.add(shapeAreaTipLabel, "1, 9");
//        result.add(shapeCandleUpperColorEditor, "2, 1");
//        result.add(shapeCandleLowerColorEditor, "2, 3");

        result.add(colorFromEditor, "2, 1");
        result.add(colorToEditor, "2, 3");

        result.setBorder(BorderFactory.createTitledBorder("TitledBorder"));

        return result;    	
    }
    
    private JPanel createChartShapeColorEditPane() {
        shapeCandleUpperTipLabel = new JLabel("1");
        shapeCandleLowerTipLabel = new JLabel("2");
        shapeLineTipLabel = new JLabel("3");
        shapeHighLowTipLabel = new JLabel("4");
        shapeAreaTipLabel = new JLabel("5");

        shapeCandleUpperColorEditor = new ColorButton();
        shapeCandleLowerColorEditor = new ColorButton();
        shapeLineColorEditor = new ColorButton();
        shapeHighLowColorEditor = new ColorButton();
        shapeAreaColorEditor = new ColorButton();

        double vGap = 5*autoResizeRatio;
        double vRowHeight = 20*autoResizeRatio;
        JPanel result = new JPanel(new TableLayout(new double[][] {
                { 10 / 370d, 180 / 370d, 100 / 370d, TableLayout.FILL },
                { 0, vRowHeight, vGap, vRowHeight, vGap, vRowHeight, vGap, vRowHeight, vGap, vRowHeight,
                        TableLayout.FILL } }));
        result.add(shapeCandleUpperTipLabel, "1, 1");
        result.add(shapeCandleLowerTipLabel, "1, 3");
        result.add(shapeHighLowTipLabel, "1, 5");
        result.add(shapeLineTipLabel, "1, 7");
        result.add(shapeAreaTipLabel, "1, 9");
        result.add(shapeCandleUpperColorEditor, "2, 1");
        result.add(shapeCandleLowerColorEditor, "2, 3");
        result.add(shapeHighLowColorEditor, "2, 5");
        result.add(shapeLineColorEditor, "2, 7");
        result.add(shapeAreaColorEditor, "2, 9");

        result.setBorder(BorderFactory.createTitledBorder(""));

        return result;
    }

    @Override
    public void setData2Model(DataModel model) {
        model.getCurrentColorConfig().setShapeCandleUpperColor(shapeCandleUpperColorEditor.getSelectedColor());
        model.getCurrentColorConfig().setShapeCandleLowerColor(shapeCandleLowerColorEditor.getSelectedColor());
        model.getCurrentColorConfig().setShapeHighLowColor(shapeHighLowColorEditor.getSelectedColor());
        model.getCurrentColorConfig().setShapeLineColor(shapeLineColorEditor.getSelectedColor());
        model.getCurrentColorConfig().setShapeAreaColor(shapeAreaColorEditor.getSelectedColor());

        if(chartBackgroundColorDeeepEditPane.isVisible()) {
	        model.getCurrentColorConfig().setPlotGradientFromColor(colorFromEditor.getSelectedColor());
	        model.getCurrentColorConfig().setPlotGradientToColor(colorToEditor.getSelectedColor());
        }
        // compareChartPanel.setData2Model(model);
        
        //checkBox_BoldTILine.setsSelected(model.getBo)
        model.setBoldTILine(checkBox_BoldTILine.isSelected());
        DataModel.isBoldTILineByCheckBox = checkBox_BoldTILine.isSelected();
    }

    @Override
    public void setData2Panel(DataModel model) {
        if(this.isTV_Mode3) {
        	model.setChartColorTheme(DataModel.COLOR_THEME_DARK);
        }

        shapeCandleUpperColorEditor.setSelectedColor(model.getCurrentColorConfig().getShapeCandleUpperColor());
        shapeCandleLowerColorEditor.setSelectedColor(model.getCurrentColorConfig().getShapeCandleLowerColor());
        shapeHighLowColorEditor.setSelectedColor(model.getCurrentColorConfig().getShapeHighLowColor());
        shapeLineColorEditor.setSelectedColor(model.getCurrentColorConfig().getShapeLineColor());
        shapeAreaColorEditor.setSelectedColor(model.getCurrentColorConfig().getShapeAreaColor());
        
        if(chartBackgroundColorDeeepEditPane.isVisible()) {
	        colorFromEditor.setSelectedColor(model.getCurrentColorConfig().getPlotGradientFromColor());
	        colorToEditor.setSelectedColor(model.getCurrentColorConfig().getPlotGradientToColor());
        }
        
        //model.getCurrentColorConfig().setPlotGradientFromColor(colorFromEditor.getSelectedColor());
        //model.getCurrentColorConfig().setPlotGradientToColor(colorToEditor.getSelectedColor());

        if (model.isChartColorTheme(DataModel.COLOR_THEME_APP) && !chartThemeSelectDefaultOpt.isSelected()) {
            chartThemeSelectDefaultOpt.setSelected(true);
        } else if (model.isChartColorTheme(DataModel.COLOR_THEME_LIGHT) && !chartThemeSelectLightOpt.isSelected()) {
            chartThemeSelectLightOpt.setSelected(true);
        } else if (model.isChartColorTheme(DataModel.COLOR_THEME_DARK) && !chartThemeSelectDarkOpt.isSelected()) {
        	chartThemeSelectDarkOpt.setSelected(true);
        }
        
        if(this.isTV_Mode3) {
        	chartThemeSelectDarkOpt.setSelected(true);
        }
        
        if(model.isBoldTILine() != null) {
        	checkBox_BoldTILine.setSelected(model.isBoldTILine());
        }else {
        	checkBox_BoldTILine.setSelected(false);
        }

    }

    @Override
    public void changeText() {
        titleLabel.setText(SystemProperty.getResource("ChartColorSetup.titleTip"));
        // titleLabel.setText("ChartColorSetup.titleTip");
        // chartThemeSelectTip.setText("BGBG");
        chartThemeSelectTip.setText(SystemProperty.getResource("ChartColorSetup.ThemeSelect.SelectTip"));
        chartThemeSelectDefaultOpt.setText(SystemProperty.getResource("ChartColorSetup.ThemeSelect.SelectOptDefault"));
        chartThemeSelectLightOpt.setText(SystemProperty.getResource("ChartColorSetup.ThemeSelect.SelectOptLight"));
        chartThemeSelectDarkOpt.setText(SystemProperty.getResource("ChartColorSetup.ThemeSelect.SelectOptDark"));

        chartShapeColorEditPane.setBorder(BorderFactory.createTitledBorder(SystemProperty
                .getResource("ChartColorSetup.ShapeSetup.title")));

        //chartShapeColorEditPane.setBorder(BorderFactory.createTitledBorder("ChartColorSetup.ShapeSetup.title"));

        
        shapeCandleUpperTipLabel.setText(SystemProperty.getResource("ChartColorSetup.ShapeSetup.CandleUpper"));
        shapeCandleLowerTipLabel.setText(SystemProperty.getResource("ChartColorSetup.ShapeSetup.CandleLower"));
        shapeLineTipLabel.setText(SystemProperty.getResource("ChartColorSetup.ShapeSetup.Line"));
        shapeHighLowTipLabel.setText(SystemProperty.getResource("ChartColorSetup.ShapeSetup.HighLow"));
        shapeAreaTipLabel.setText(SystemProperty.getResource("ChartColorSetup.ShapeSetup.Hill"));
        
        chartBackgroundColorDeeepEditPane.setBorder(BorderFactory.createTitledBorder(SystemProperty.getResource("ChartColorSetup.backgroundSetup.Title")));
        colorfromLabel.setText(SystemProperty.getResource("ChartColorSetup.backgroundSetup.From"));
        colorToLabel.setText(SystemProperty.getResource("ChartColorSetup.backgroundSetup.To"));
        
        checkBox_BoldTILine.setText(SystemProperty.getResource("ChartColorSetup.BoldTILine"));
        String Ani_Time = SystemProperty.getResource("Ani_Time");
        // compareChartPanel.changeText();
		float value = slider.getValue()/2.0f;
		sliderValue.setText(Ani_Time + "" + value + "S ");

		
        setFont();
    }

    public void setFont() {
        Font font = SystemProperty.getSystemFont();
        Font font1 = new Font(font.getName(),Font.PLAIN,(int)(font.getSize()*autoResizeRatio));

        titleLabel.setFont(new Font(font.getName(), Font.BOLD, (int)((font.getSize() + 1)*autoResizeRatio)));

        chartThemeSelectTip.setFont(font1);
        chartThemeSelectDefaultOpt.setFont(font1);
        chartThemeSelectLightOpt.setFont(font1);
        chartThemeSelectDarkOpt.setFont(font1);
        
        chartShapeColorEditPane.setFont(font1);

        shapeCandleUpperTipLabel.setFont(font1);
        shapeCandleLowerTipLabel.setFont(font1);
        shapeLineTipLabel.setFont(font1);
        shapeHighLowTipLabel.setFont(font1);
        shapeAreaTipLabel.setFont(font1);
     
        chartBackgroundColorDeeepEditPane.setFont(font1);
        colorfromLabel.setFont(font1);
        colorToLabel.setFont(font1);
        
        checkBox_BoldTILine.setFont(font1);
        sliderValue.setFont(font1);
        //initComponents();
//         compareChartPanel.setFont();
    }

    public ArrayList<ColorSchemeChangeListener> schemeChangeListeners = new ArrayList<ColorSchemeChangeListener>();

    public void fireSchemeChanged(int newSchemeID) {
        for (int i = 0; i < schemeChangeListeners.size(); i++) {
            schemeChangeListeners.get(i).colorSchemeChanged(newSchemeID);
        }
    }

    public void addSchemeChangeListener(ColorSchemeChangeListener listener) {
        schemeChangeListeners.add(listener);
    }

    public void removeSchemeChangeListener(ColorSchemeChangeListener listener) {
        schemeChangeListeners.remove(listener);
    }

    public static interface ColorSchemeChangeListener {
        public void colorSchemeChanged(int newSchemeID);
    }

}
