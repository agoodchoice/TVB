package com.etnet.ui.chart.tvchart;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.etnet.ui.ResManager;
import com.etnet.ui.chart.PopupTiSelectionPane;
import com.etnet.ui.chart.commchart.bean.ChartDataUtil;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.chart.commchart.panel.composite.CombinedChartPanel;
import com.etnet.ui.chart.commchart.panel.composite.iface.IDataModelAndTi;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.chart.resource.DataModel.ETChartPanelConfig;
import com.etnet.ui.chart.tis.SMAJPanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQCheckBox;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQLabel_Extend;
import com.etnet.ui.layout.TableLayout;
import com.etnet.ui.translog.Util;

public class TVShortcutToolPanel extends IQPanel {
    private static final long serialVersionUID = 1L;

    private IQLabel lblPic = new IQLabel();
    private IQLabel lblAssistPic = new IQLabel();
    private IQLabel_Extend tipLabel = new IQLabel_Extend();

    // analyse
    private IQCheckBox ccbSma = new IQCheckBox();
    private IQCheckBox ccbBb = new IQCheckBox();
    private IQCheckBox ccbSar = new IQCheckBox();

    //Intra-day and large font
    private IQCheckBox ccbIntraday = new IQCheckBox();
    private IQCheckBox ccbLargeFont_Y = new IQCheckBox();
    
    // time
    private IQCheckBox ccbTen = new IQCheckBox();
    private IQCheckBox ccbTwenty = new IQCheckBox();
    private IQCheckBox ccbFifty = new IQCheckBox();
    private IQCheckBox ccbHundred = new IQCheckBox();
    private IQCheckBox ccbYearDay = new IQCheckBox();

    // quota
    private IQCheckBox ccbMacd = new IQCheckBox();
    private IQCheckBox ccbObv = new IQCheckBox();
    private IQCheckBox ccbVol = new IQCheckBox();
    private IQCheckBox ccbFastStc = new IQCheckBox();
    private IQCheckBox ccbSlowStc = new IQCheckBox();
    private IQCheckBox ccbRsi = new IQCheckBox();
    private IQCheckBox ccbRoc = new IQCheckBox();
    private IQCheckBox ccbDmi = new IQCheckBox();
    private IQCheckBox ccbWill = new IQCheckBox();
    private String chartType;

    private String addedTiFullMsg;
    private Screen screen;
    private CombinedChartPanel chartPanel;

    private String mainTiFullMsg;
    private static List<Integer> excludeMainList = new ArrayList<Integer>();
    private static List<Integer> excludeSecondList = new ArrayList<Integer>();
    static { // main ti
        excludeMainList.add(PopupTiSelectionPane.MainTI_ENV);
        excludeMainList.add(PopupTiSelectionPane.MainTI_VOL);
        excludeMainList.add(PopupTiSelectionPane.MainTI_TUR);
        excludeMainList.add(PopupTiSelectionPane.MainTI_PecnteBB);
        // second ti--------------
        excludeSecondList.add(PopupTiSelectionPane.AddedTI_MTM);
        excludeSecondList.add(PopupTiSelectionPane.AddedTI_BW);
        excludeSecondList.add(PopupTiSelectionPane.AddedTI_PB);
        excludeSecondList.add(PopupTiSelectionPane.AddedTI_TUR);
    }

    public TVShortcutToolPanel(CombinedChartPanel chartPanel, String chartType, long chartUniqueID, Screen screen) {
        this.chartPanel = chartPanel;
        this.chartType = chartType;
        this.screen = screen;
        creatGUI();
        setText();
        setFont();
        setColor();
        
        this.tipLabel.setVisible(false);
        if(screen instanceof TVChartScreen) {
        	if(((TVChartScreen)screen).isTV3_Mode()) {
        		this.tipLabel.setVisible(true);
        	}
        }
        
       
        
		this.tipLabel.addMouseListener(new MouseAdapter() {

			public void mouseClicked(MouseEvent me) {
				tipLabel.setToolTipText(ResManager.getText("Chart.TI_Tip_TV3"));
				
				int x = 1;
				int y = 1;
				MouseEvent sourceEvent = me;
				MouseEvent  newEvent = new MouseEvent(tipLabel,
								      //sourceEvent.getID(),
						 			  MouseEvent.MOUSE_MOVED,
								      sourceEvent.getWhen(),
								      sourceEvent.getModifiers(),
								      x, y,
								      sourceEvent.getClickCount(),
								      sourceEvent.isPopupTrigger());
				 				 
				tipLabel.dispatchEvent(newEvent);
			}

		    public void mouseEntered(MouseEvent e) {
		    	tipLabel.setToolTipText("");		    	
		    }

		    public void mouseExited(MouseEvent e) {
		    	tipLabel.setToolTipText("");		    	
		    }
		    
		});

    }

    private void creatGUI() {
        double width = 717d;
        double height = 72d;
        double adjust = 72d;
		if (chartType.equalsIgnoreCase(IChart.CHART_SHOW_DUAL)) {
			adjust = 0d;
		}
        double[] colSize = new double[] { 5 / width, (488-adjust) / width, 3 / width, (70+adjust) / width, 3 / width, (143+0) / width,
                5 / width };
        double[] rowSize = new double[] { 5 / height, 30 / height, 2 / height, 30 / height, 5 / height };

        double[][] leftPanelSize = { colSize, rowSize };

        // this.removeAll();
        
        this.setLayout(new TableLayout(leftPanelSize));
        this.add(initLeftPanel(), "1,1");
        // this.add(initMidPanel(), "5,1");
		if (chartType.equalsIgnoreCase(IChart.CHART_SHOW_DUAL)) {
	        // this.add(initMidPanel(), "3,1,5,1");
			this.add(initMidPanel(), "5,1");
//	        this.add(initRightPanel(), "");	
			initRightPanel(); // in order to avoid null pointer when set font/text
		} else {
	        this.add(initMidPanel(), "3,1");
	        this.add(initRightPanel(), "5,1");		
		}

        this.add(initBottomPanel(), "1,3,5,3");

        addActionListener();
    }

    public void setText() {
        lblPic.setText(ResManager.getText("TVB_TOOL_ANALYSE"));
        lblAssistPic.setText(ResManager.getText("TVB_TOOL_QUOTA"));

        tipLabel.setToolTipText(ResManager.getText("Chart.TI_Tip_TV3"));
        tipLabel.setToolTipText("");
        ccbMacd.setText("MACD");
        ccbObv.setText("OBV");
        ccbVol.setText("VOL");
        ccbFastStc.setText("Fast STC");
        ccbSlowStc.setText("Slow STC");

        ccbRsi.setText("RSI");
        ccbRoc.setText("ROC");
        ccbDmi.setText("DMI");
        ccbWill.setText("WILL %R");

        // ccbSma.setText("SMA:");
        ccbBb.setText("BB");
        ccbSar.setText("SAR");

//        chart.IntradayOnly=IntradayChart
//        chart.Large_Y=Enlarge Y-axis
        ccbIntraday.setText(ResManager.getText("chart.IntradayOnly"));
        ccbLargeFont_Y.setText(ResManager.getText("chart.Large_Y"));
        
        mainTiFullMsg = ResManager.getText("Chart.TiSelect_MainTiFullMsg");
        addedTiFullMsg = ResManager.getText("Chart.TiSelect_AddedTiFullMsg");
        
         // this.creatGUI();
    }

    public void setFont() {
        Font labelFont = ResManager.getFont("shortcutToolPanel.labelFont");
        lblPic.setFont(labelFont);
        lblAssistPic.setBaseFont(labelFont);
        ccbMacd.setFont(labelFont);
        ccbObv.setFont(labelFont);
        ccbVol.setFont(labelFont);
        ccbFastStc.setFont(labelFont);
        ccbSlowStc.setFont(labelFont);
        ccbSma.setFont(labelFont);
        ccbBb.setFont(labelFont);
        ccbSar.setFont(labelFont);

        
        ccbIntraday.setFont(labelFont);
        ccbLargeFont_Y.setFont(labelFont);
        
//        if (chartType.equalsIgnoreCase(IChart.CHART_SHOW_DUAL)) {
//        	ccbIntraday.setEnabled(false);
//        	ccbLargeFont_Y.setEnabled(false); 
//        }
        
        ccbRsi.setFont(labelFont);
        ccbRoc.setFont(labelFont);
        ccbDmi.setFont(labelFont);
        ccbWill.setFont(labelFont);

        ccbTen.setFont(labelFont);
        ccbTwenty.setFont(labelFont);
        ccbFifty.setFont(labelFont);
        ccbHundred.setFont(labelFont);
        ccbYearDay.setFont(labelFont);
    }

    public void setColor() {
        Color textColor = this.chartPanel.getDataModel().getCurrentColorConfig().getAppNormalTextColor();
        lblPic.setForeground(textColor);
        lblAssistPic.setForeground(textColor);
        ccbMacd.setForeground(textColor);
        ccbObv.setForeground(textColor);
        ccbVol.setForeground(textColor);
        ccbFastStc.setForeground(textColor);
        ccbSlowStc.setForeground(textColor);
        ccbSma.setForeground(textColor);
        ccbBb.setForeground(textColor);
        ccbSar.setForeground(textColor);

        ccbIntraday.setForeground(textColor);
        ccbLargeFont_Y.setForeground(textColor);
        
        
        ccbRsi.setForeground(textColor);
        ccbRoc.setForeground(textColor);
        ccbDmi.setForeground(textColor);
        ccbWill.setForeground(textColor);

        ccbTen.setForeground(textColor);
        ccbTwenty.setForeground(textColor);
        ccbFifty.setForeground(textColor);
        ccbHundred.setForeground(textColor);
        ccbYearDay.setForeground(textColor);

        Color bgColor = this.chartPanel.getDataModel().getCurrentColorConfig().getAppBodyBGColor();
        jplLeft.setBackground(bgColor);
        jplBottom.setBackground(bgColor);
        jplMid.setBackground(bgColor);
        jplRight.setBackground(bgColor);
        borderJpl.setBackground(bgColor);
        borderJpl.setBorder(BorderFactory.createLineBorder(textColor));
        this.setBackground(bgColor);

        lblPic.setBackground(bgColor);
        lblAssistPic.setBackground(bgColor);
        this.tipLabel.setImage(ResManager.getIcon("Ti_Tip_TV3"));
        // lblPic.setIcon(ResManager.getIcon("FutureIconTip"));
        ccbMacd.setBackground(bgColor);
        ccbObv.setBackground(bgColor);
        ccbVol.setBackground(bgColor);
        ccbFastStc.setBackground(bgColor);
        ccbSlowStc.setBackground(bgColor);
        ccbSma.setBackground(bgColor);
        ccbBb.setBackground(bgColor);
        ccbSar.setBackground(bgColor);
        
        ccbIntraday.setBackground(bgColor);
        ccbLargeFont_Y.setBackground(bgColor);

        ccbRsi.setBackground(bgColor);
        ccbRoc.setBackground(bgColor);
        ccbDmi.setBackground(bgColor);
        ccbWill.setBackground(bgColor);

        ccbTen.setBackground(bgColor);
        ccbTwenty.setBackground(bgColor);
        ccbFifty.setBackground(bgColor);
        ccbHundred.setBackground(bgColor);
        ccbYearDay.setBackground(bgColor);
    }

    private void setSmaCcbText() {
        int smaMA = chartPanel.getDataModel().getSmaMA();
        String[] smaArray = SMAJPanel.smaArray;
        try {
            ccbSma.setText(smaArray[smaMA]);
        } catch (Exception e) {
            ccbSma.setText(smaArray[0]);
        }

    }

    private void configTiData() {
        List<Integer> mainList = new ArrayList<Integer>();
        DataModel.ETChartPanelConfig chartPanelConfig = chartPanel.getCurrentChartPanelCfg();
        // get selected main ti only in popup
        if (excludeMainList.contains(chartPanelConfig.getMainTI1())) {
            mainList.add(chartPanelConfig.getMainTI1());
        }
        if (excludeMainList.contains(chartPanelConfig.getMainTI2())) {
            mainList.add(chartPanelConfig.getMainTI2());
        }
        if (excludeMainList.contains(chartPanelConfig.getMainTI3())) {
            mainList.add(chartPanelConfig.getMainTI3());
        }
        // get shortcurt selected main ti
        setTimeBoxStatus(this.ccbSma.isSelected());
        if (ccbSma.isSelected()) {
            mainList.add(PopupTiSelectionPane.MainTI_SMA);
        }
        if (ccbBb.isSelected()) {
            mainList.add(PopupTiSelectionPane.MainTI_BB);
        }
        if (ccbSar.isSelected()) {
            mainList.add(PopupTiSelectionPane.MainTI_SAR);
        }

        List<Integer> addtionList = new ArrayList<Integer>();
        // get selected second ti only in popup
        if (excludeSecondList.contains(chartPanelConfig.getAddTI1())) {
            addtionList.add(chartPanelConfig.getAddTI1());
        }
        if (excludeSecondList.contains(chartPanelConfig.getAddTI2())) {
            addtionList.add(chartPanelConfig.getAddTI2());
        }
        if (excludeSecondList.contains(chartPanelConfig.getAddTI3())) {
            addtionList.add(chartPanelConfig.getAddTI3());
        }
        if (excludeSecondList.contains(chartPanelConfig.getAddTI4())) {
            addtionList.add(chartPanelConfig.getAddTI4());
        }
        // get shortcurt selected main ti
        if (this.ccbMacd.isSelected()) {
            addtionList.add(PopupTiSelectionPane.AddedTI_MACD);
        }
        if (this.ccbObv.isSelected()) {
            addtionList.add(PopupTiSelectionPane.AddedTI_OBV);
        }
        if (this.ccbVol.isSelected()) {
            addtionList.add(PopupTiSelectionPane.AddedTI_VOL);
        }
        if (this.ccbFastStc.isSelected()) {
            addtionList.add(PopupTiSelectionPane.AddedTI_STC);
        }
        if (this.ccbSlowStc.isSelected()) {
            addtionList.add(PopupTiSelectionPane.AddedTI_STC2);
        }
        if (this.ccbRsi.isSelected()) {
            addtionList.add(PopupTiSelectionPane.AddedTI_RSI);
        }
        if (this.ccbRoc.isSelected()) {
            addtionList.add(PopupTiSelectionPane.AddedTI_ROC);
        }
        if (this.ccbDmi.isSelected()) {
            addtionList.add(PopupTiSelectionPane.AddedTI_DMI);
        }
        if (this.ccbWill.isSelected()) {
            addtionList.add(PopupTiSelectionPane.AddedTI_William);
        }
        chartPanel.updateTiByTiList(mainList, addtionList);
    }

    public boolean isOverTiNum(boolean isCheckMainTiNum, IQCheckBox clickedCheckBox) {
        DataModel.ETChartPanelConfig chartPanelConfig = chartPanel.getCurrentChartPanelCfg();
        int nowTiNum = 0;
        if (isCheckMainTiNum) {
            if (chartPanelConfig.getMainTI1() != 0) {
                nowTiNum++;
            }
            if (chartPanelConfig.getMainTI2() != 0) {
                nowTiNum++;
            }
            if (chartPanelConfig.getMainTI3() != 0) {
                nowTiNum++;
            }
            if (nowTiNum == 3) {
                clickedCheckBox.setSelected(false);
                popupMessageDialog(mainTiFullMsg);
                return true;
            }
        } else {
            if (chartPanelConfig.getAddTI1() != 0) {
                nowTiNum++;
            }
            if (chartPanelConfig.getAddTI2() != 0) {
                nowTiNum++;
            }
            if (chartPanelConfig.getAddTI3() != 0) {
                nowTiNum++;
            }
            if (chartPanelConfig.getAddTI4() != 0) {
                nowTiNum++;
            }
            if (nowTiNum == 4) {
                clickedCheckBox.setSelected(false);
                popupMessageDialog(addedTiFullMsg);
                return true;
            }
        }
        return false;
    }

    private void popupMessageDialog(final String msg) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                Util.showMessageDialog(screen, msg);
            }
        });
    }

    private void setTimeBoxStatus(boolean isSmaSelect) {
        ccbTen.setEnabled(isSmaSelect);
        ccbTwenty.setEnabled(isSmaSelect);
        ccbFifty.setEnabled(isSmaSelect);
        ccbHundred.setEnabled(isSmaSelect);
        ccbYearDay.setEnabled(isSmaSelect);
    }

    public void initLargFrontStatusByDataModel(DataModel dataModel) {
        boolean isTodayOnly = dataModel.isTodayOnly_4TVB();
        boolean isLargeFontOnRangeAxis = dataModel.isLargeFontOnRangeAxis_4TVB();
        
        if(this.isTV_Mode3) {
        	isLargeFontOnRangeAxis = true;
        }
        
        boolean isNeedFresh = false;
        
        this.chartPanel.changeShortcutPara(isTodayOnly, isLargeFontOnRangeAxis, isNeedFresh);
        
        this.ccbIntraday.setSelected(isTodayOnly);
        this.ccbLargeFont_Y.setSelected(isLargeFontOnRangeAxis);
    }
    
    public void initStatusByDataModel(DataModel dataModel) {
    	
        //DataModel dataModel = chartPanel.getDataModel();
        updateSMAStatus(dataModel);
        if (dataModel != null) {
            updateTiStatus(dataModel.getChartPanelConfig1());
        }
        
        
    }

    private void updateSMAStatus(DataModel model) {
        if (model != null) {
            setSmaCcbText();

            ccbTen.setSelected(model.isSma1());
            ccbTen.setText(model.getSmaMA1());

            ccbTwenty.setSelected(model.isSma2());
            ccbTwenty.setText(model.getSmaMA2());

            ccbFifty.setSelected(model.isSma3());
            ccbFifty.setText(model.getSmaMA3());

            ccbHundred.setSelected(model.isSma4());
            ccbHundred.setText(model.getSmaMA4());

            ccbYearDay.setSelected(model.isSma5());
            ccbYearDay.setText(model.getSmaMA5());
            
            setColor();
        }
    }

    private void updateTiStatus(ETChartPanelConfig chartPanelConfig) {
        clearMainTiCheckBox();
        clearSecondTiCheckBox();
        changeMainTi(chartPanelConfig.getMainTI1());
        changeMainTi(chartPanelConfig.getMainTI2());
        changeMainTi(chartPanelConfig.getMainTI3());

        changeSecondTi(chartPanelConfig.getAddTI1());
        changeSecondTi(chartPanelConfig.getAddTI2());
        changeSecondTi(chartPanelConfig.getAddTI3());
        changeSecondTi(chartPanelConfig.getAddTI4());
        setTimeBoxStatus(ccbSma.isSelected());
        
       // this.chartPanel.changeShortcutPara(isTodayOnly, isLargeFontOnRangeAxis, isNeedFresh);
    }

    private void addActionListener() {
        chartPanel.addDataModelAndTiListener(new IDataModelAndTi() {
            public void changeDataModel(DataModel model, boolean isReset) {
                updateSMAStatus(model);
            }

            public void configTiNum(ETChartPanelConfig chartPanelConfig) {
                updateTiStatus(chartPanelConfig);
            }
        });

        ActionListener checkboxListener = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                IQCheckBox ccbSource = (IQCheckBox) e.getSource();
                if (ccbSource == ccbSma || ccbSource == ccbBb || ccbSource == ccbSar) {
                    if (ccbSource.isSelected() && isOverTiNum(true, ccbSource)) {
                        return;
                    }
                } else {
                    if (ccbSource.isSelected() && isOverTiNum(false, ccbSource)) {
                        return;
                    }
                }
                configTiData();
                
                // chartPanel.setFont();
              
            }
        };


        ActionListener timeBoxListener = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                DataModel dataModel = chartPanel.getDataModel();
                if (dataModel != null) {
                    dataModel.setSma1(ccbTen.isSelected());
                    dataModel.setSma2(ccbTwenty.isSelected());
                    dataModel.setSma3(ccbFifty.isSelected());
                    dataModel.setSma4(ccbHundred.isSelected());
                    dataModel.setSma5(ccbYearDay.isSelected());
                    chartPanel.changeDataModel(dataModel);
                    chartPanel.fireSaveFile();
                    
                }
            }
        };
        
        ActionListener TVBSepcialOperation = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
            	boolean isNeedFresh = true;
            	TVBSepcialOperation(isNeedFresh);
            }
        };
        
        ccbIntraday.addActionListener(TVBSepcialOperation);
        ccbLargeFont_Y.addActionListener(TVBSepcialOperation);
        
        ccbSma.addActionListener(checkboxListener);
        ccbBb.addActionListener(checkboxListener);
        ccbSar.addActionListener(checkboxListener);

        ccbMacd.addActionListener(checkboxListener);
        ccbObv.addActionListener(checkboxListener);
        ccbVol.addActionListener(checkboxListener);
        ccbFastStc.addActionListener(checkboxListener);
        ccbSlowStc.addActionListener(checkboxListener);

        ccbRsi.addActionListener(checkboxListener);
        ccbRoc.addActionListener(checkboxListener);
        ccbDmi.addActionListener(checkboxListener);
        ccbWill.addActionListener(checkboxListener);

        ccbTen.addActionListener(timeBoxListener);
        ccbTwenty.addActionListener(timeBoxListener);
        ccbFifty.addActionListener(timeBoxListener);
        ccbHundred.addActionListener(timeBoxListener);
        ccbYearDay.addActionListener(timeBoxListener);
    }

    private JPanel jplLeft;
    private JPanel jplBottom;
    private JPanel jplMid;
    private JPanel jplRight;
    private JPanel borderJpl;

    private void TVBSepcialOperation(boolean isNeedFresh) {
        DataModel dataModel = chartPanel.getDataModel();
        if (dataModel != null) {
        	boolean isTodayOnly = ccbIntraday.isSelected() && ccbIntraday.isEnabled();
        	boolean isLargeFontOnRangeAxis = ccbLargeFont_Y.isSelected();
        	
            dataModel.setTodayOnly_4TVB(ccbIntraday.isSelected());
            dataModel.setLargeFontOnRangeAxis_4TVB(isLargeFontOnRangeAxis);
            
            // chartPanel.changeDataModel(dataModel);  //NO, we do not need to change code.
            //boolean isNeedFresh = true;
            chartPanel.changeShortcutPara(isTodayOnly,isLargeFontOnRangeAxis, isNeedFresh);
            chartPanel.fireSaveFile();
        }

    }
    
    private JPanel initLeftPanel() {
        jplLeft = new JPanel();
        double width = 488d;
        double height = 32d;
        double[][] leftPanelSize = {
                { 4 / width, 66 / width, 3 / width, 66 / width, 3 / width, 66 / width, 3 / width, 66 / width,
                        3 / width, 66 / width, 3 / width, 66 / width, 3 / width, 66 / width, 4 / width },
                { 2 / height, 28 / height, 2 / height } };
        jplLeft.setLayout(new TableLayout(leftPanelSize));

        jplLeft.add(lblAssistPic, "1,1");
        jplLeft.add(ccbSma, "3,1");

        borderJpl = new JPanel();
        double borderWidth = 349d;
        double borderHeight = 32d;
        double[][] borderJplSize = {
                { 66 / borderWidth, 3 / borderWidth, 66 / borderWidth, 3 / borderWidth, 66 / borderWidth,
                        3 / borderWidth, 66 / borderWidth, 3 / borderWidth, 66 / borderWidth, 4 / borderWidth },
                { 2 / borderHeight, 28 / borderHeight, 2 / borderHeight } };
        borderJpl.setLayout(new TableLayout(borderJplSize));

        borderJpl.add(ccbTen, "0,1");
        borderJpl.add(ccbTwenty, "2,1");
        borderJpl.add(ccbFifty, "4,1");
        borderJpl.add(ccbHundred, "6,1");
        borderJpl.add(ccbYearDay, "8,1");

        jplLeft.add(borderJpl, "5,1,13,1");

        borderJpl.setBorder(BorderFactory.createLineBorder(ResManager.getColor("TextColor")));

        return jplLeft;
    }

    private JPanel initBottomPanel() {
        jplBottom = new JPanel();
        double width = 707d;
        double height = 32d;
        double ajust = 11d;
        if (chartType.equalsIgnoreCase(IChart.CHART_SHOW_DUAL)) {
            double[][] bottomPanelSize4Dual = {
                    //{ 4 / width, 66 / width, 3 / width, 66 / width, 3 / width, 66 / width, 3 / width, 66 / width,
                    { 4 / width, 66 / width, 1 / width, 72 / width, 1 / width, 59 / width, 1 / width, 60 / width,
                    //3 / width, 72 / width, 3 / width, 72 / width, 3 / width, 66 / width, 3 / width, 66 / width,
                            1 / width, 87 / width, 1 / width, 89 / width, 1 / width, 58 / width, 1 / width, 58 / width,
                            //3 / width, 66 / width, 3 / width, 66 / width, 4 / width },
                            1 / width, 58 / width, 1 / width, 88 / width, 1 / width },
                    { 2 / height, 28 / height, 2 / height } };
            jplBottom.setLayout(new TableLayout(bottomPanelSize4Dual));
            
            jplBottom.removeAll();
            // do not show jplBottom in dual chart
            // jplBottom.add(tipLabel, "1,1");  //Stephen:  dual chart keep as old place
        } else {
            /*double[][] bottomPanelSize4S = {
                    { 4 / width, (66-ajust-40) / width, (3+40) / width, (66 -10)/ width, 3 / width, 66 / width, 3 / width, (66+10) / width,
                            3 / width, 72 / width, 3 / width, (72+3) / width, 3 / width, (66+ajust/2-3) / width, 3 / width, (66+ajust/2) / width,
                            3 / width, 66 / width, 3 / width, 66 / width, 4 / width },
                    { 2 / height, 28 / height, 2 / height } };*/
            
            double[][] bottomPanelSize4S = {
                    { 4 / width, (66-ajust-40) / width, (3+40) / width, (66 -10)/ width, 3 / width, 66 / width, 3 / width, (66+10) / width,
                            3 / width, 72 / width, 3 / width, (72+3) / width, 3 / width, (66+ajust/2-3) / width, 3 / width, (66+ajust/2) / width,
                            3 / width, 66 / width, 3 / width, (66 - 14) / width, 3 / width, 11 / width, 4 / width},
                    { 2 / height, 28 / height, 2 / height } };
            
            jplBottom.setLayout(new TableLayout(bottomPanelSize4S));
            
            jplBottom.removeAll();
            jplBottom.add(tipLabel, "21,1");   //Stephen:  single chart "i" move to new place
        }

        
        //jplBottom.removeAll();    //Stephen: move to dual and single chart above
        // lblPic.setText("");
        // jplBottom.add(lblPic, "1,1");
        // jplBottom.add(tipLabel, "1,1");   //Stephen: move from 1 to 22 position		
        jplBottom.add(ccbMacd, "3,1");
        jplBottom.add(ccbObv, "5,1");
        jplBottom.add(ccbVol, "7,1");
        jplBottom.add(ccbFastStc, "9,1");
        jplBottom.add(ccbSlowStc, "11,1");

        jplBottom.add(ccbRsi, "13,1");
        jplBottom.add(ccbRoc, "15,1");
        jplBottom.add(ccbDmi, "17,1");
        jplBottom.add(ccbWill, "19,1");
        
        
        return jplBottom;
    }

    
    private JPanel initRightPanel() {
        jplRight = new JPanel();
        double width = 143d;
        double height = 32d;
        double[][] leftPanelSize4Right = { { 4 / width, 66 / width, 3 / width, 66 / width, 4 / width },
                { 2 / height, 28 / height, 2 / height } };
        jplRight.setLayout(new TableLayout(leftPanelSize4Right));

//        private IQCheckBox ccbIntraday = new IQCheckBox();
//        private IQCheckBox ccbLargeFont_Y = new IQCheckBox();

        jplRight.add(ccbIntraday, "1,1");
        jplRight.add(ccbLargeFont_Y, "3,1");
        
        return jplRight;
    }
    
    private JPanel initMidPanel() {
        jplMid = new JPanel();
        double width = 143d;
        double height = 32d;
        double[][] leftPanelSize4Mid = { { 4 / width, 66 / width, 3 / width, 66 / width, 4 / width },
                { 2 / height, 28 / height, 2 / height } };
        jplMid.setLayout(new TableLayout(leftPanelSize4Mid));

        jplMid.add(ccbBb, "1,1");
        jplMid.add(ccbSar, "3,1");

        return jplMid;
    }

    @Override
    public void clearData() {

    }

    public String getChartType() {
        return chartType;
    }

    public void changeChartShapeType(String shapeType) {
        if (IChart.SHAPE_TYPE_LINE.equals(shapeType)) {
            ccbMacd.setSelected(true);
        } else if (IChart.SHAPE_TYPE_HIGH_LOW.equals(shapeType)) {
            ccbObv.setSelected(true);
        } else if (IChart.SHAPE_TYPE_CANDLESTICK.equals(shapeType)) {
            ccbVol.setSelected(true);
        }
    }

    public void changeChartTimeType(String timeType) {
    	this.ccbIntraday.setEnabled(!ChartDataUtil.isEqualDayTimeType(timeType));
    	boolean isNeedFresh = false;
    	TVBSepcialOperation(isNeedFresh);
    }

    public void changeMainTi(int tiType) {
        if (PopupTiSelectionPane.MainTI_BB == tiType) {
            ccbBb.setSelected(true);
        } else if (PopupTiSelectionPane.MainTI_SAR == tiType) {
            ccbSar.setSelected(true);
        } else if (PopupTiSelectionPane.MainTI_SMA == tiType) {
            this.ccbSma.setSelected(true);
        }
    }

    private void clearMainTiCheckBox() {
        ccbBb.setSelected(false);
        ccbSar.setSelected(false);
        this.ccbSma.setSelected(false);
    }

    public void changeSecondTi(int tiType) {
        if (PopupTiSelectionPane.AddedTI_MACD == tiType) {
            ccbMacd.setSelected(true);
        } else if (PopupTiSelectionPane.AddedTI_OBV == tiType) {
            ccbObv.setSelected(true);
        } else if (PopupTiSelectionPane.AddedTI_VOL == tiType) {
            ccbVol.setSelected(true);
        } else if (PopupTiSelectionPane.AddedTI_STC == tiType) {
            ccbFastStc.setSelected(true);
        } else if (PopupTiSelectionPane.AddedTI_STC2 == tiType) {
            ccbSlowStc.setSelected(true);
        } else if (PopupTiSelectionPane.AddedTI_RSI == tiType) {
            ccbRsi.setSelected(true);
        } else if (PopupTiSelectionPane.AddedTI_ROC == tiType) {
            ccbRoc.setSelected(true);
        } else if (PopupTiSelectionPane.AddedTI_DMI == tiType) {
            ccbDmi.setSelected(true);
        } else if (PopupTiSelectionPane.AddedTI_William == tiType) {
            ccbWill.setSelected(true);
        }
    }

    private void clearSecondTiCheckBox() {
        ccbMacd.setSelected(false);
        ccbObv.setSelected(false);
        ccbVol.setSelected(false);
        ccbFastStc.setSelected(false);
        ccbSlowStc.setSelected(false);
        ccbRsi.setSelected(false);
        ccbRoc.setSelected(false);
        ccbDmi.setSelected(false);
        ccbWill.setSelected(false);
    }

    public void disableSecondTi(boolean disable) {
        ccbMacd.setEnabled(!disable);
        ccbObv.setEnabled(!disable);
        ccbVol.setEnabled(!disable);
        ccbFastStc.setEnabled(!disable);
        ccbSlowStc.setEnabled(!disable);
        ccbRsi.setEnabled(!disable);
        ccbRoc.setEnabled(!disable);
        ccbDmi.setEnabled(!disable);
        ccbWill.setEnabled(!disable);
    }
}
