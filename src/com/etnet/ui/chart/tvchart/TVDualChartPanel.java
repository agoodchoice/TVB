package com.etnet.ui.chart.tvchart;

import java.awt.Color;
import java.awt.Font;
import java.util.Map;

import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.chart.commchart.panel.composite.CombinedChartPanel;
import com.etnet.ui.chart.commchart.panel.composite.CombinedToolMenuPanel;
import com.etnet.ui.chart.commchart.panel.composite.bean.EditorToolInfo;
import com.etnet.ui.chart.commchart.panel.composite.iface.IChartToolBarOpAction;
import com.etnet.ui.chart.commchart.panel.composite.iface.IDataModelAndTi;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.chart.resource.Resource;
import com.etnet.ui.chart.resource.DataModel.ETChartPanelConfig;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.layout.TableLayout;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;
import com.etnet.ui.util.PinYinSearchHelper;

/**
 * @author Administrator
 * @date 2015-9-2
 */
public class TVDualChartPanel extends IQPanel implements ITVBSave {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private DualChartPanel leftChartPanel;
    private DualChartPanel rightChartPanel;
    private JPanel splitLine;
    private Map<String, Object> needSaveParameterMap;
    private String leftDefaultCode;
    private String rightDefaultCode;
    private long leftChartId;
    private long rightChartId;
    public static final int leftFlag = -1;
    public static final int rightFlag = -2;
    public static final String leftDefaultCodeKey = "leftDefaultCodeKey";
    public static final String rightDefaultCodeKey = "rightDefaultCodeKey";
    public static final String leftDefaultChartID = "leftDefaultChartID";
    public static final String rightDefaultChartID = "rightDefaultChartID";

    public void zoomRangAix(final int zoomStyle) {
    	if(leftChartPanel != null) {
    		leftChartPanel.zoomRangAix(zoomStyle);
    	}
    	
    	if(rightChartPanel != null) {
    		rightChartPanel.zoomRangAix(zoomStyle);
    	}
    }
    
    public void setActive(boolean isActive) {
    	super.setActive(isActive);
    	leftChartPanel.setActive(isActive);
    	rightChartPanel.setActive(isActive);
    	checkAhPair();
    }
    
    public TVDualChartPanel(Screen screen, String leftDefaultCode, String rightDefaultCode, long leftChartId,
            long rightChartId) {
        this.screen = screen;
        this.leftDefaultCode = leftDefaultCode;
        this.rightDefaultCode = rightDefaultCode;
        this.leftChartId = leftChartId;
        this.rightChartId = rightChartId;
        createGUI();
    }

    private void createGUI() {
        rightChartPanel = new DualChartPanel(this.screen, this.rightDefaultCode, IChart.TIME_TYPE_DAILY,
                IChart.SHAPE_TYPE_CANDLESTICK, this.rightChartId);
        rightChartPanel.setTVBDualChartPanel(this, rightFlag);
        rightChartPanel.setLeftMargin(0);
        rightChartPanel.chartPanel.setPreferedVisibleCount(40);

        leftChartPanel = new DualChartPanel(this.screen, this.leftDefaultCode, IChart.TIME_TYPE_DAILY,
                IChart.SHAPE_TYPE_CANDLESTICK, this.leftChartId);
        leftChartPanel.setTVBDualChartPanel(this, leftFlag);
        leftChartPanel.layoutRightComboBox(rightChartPanel.chartHeadPanel);
        leftChartPanel.chartPanel.setRemoveSmaCheckBox(true);
        leftChartPanel.chartPanel.setPreferedVisibleCount(40);

        EditorToolInfo edtiorToolInfo = leftChartPanel.chartPanel.getEdtiorToolInfo();
        rightChartPanel.chartPanel.setEdtiorToolInfo(edtiorToolInfo);
        combineLeftAndRightChartAction();

        splitLine = new JPanel();
        this.setLayout(new TableLayout(new double[][] { { 0.5, 2, TableLayout.FILL }, { TableLayout.FILL, 0.05 } }));
        this.add(leftChartPanel, "0,0");
        this.add(splitLine, "1,0");
        this.add(rightChartPanel, "2,0");
        this.add(leftChartPanel.getChartHeaderPanel().getCompositeToolMenuPanel(), "0,1,2,1");
    }

    private void combineLeftAndRightChartAction() {
        final CombinedToolMenuPanel rightToolPanel = this.rightChartPanel.getChartHeaderPanel()
                .getCompositeToolMenuPanel();
        leftChartPanel.getChartHeaderPanel().getCompositeToolMenuPanel()
                .addOpActionListener(new IChartToolBarOpAction() {
                    public void changeChartGridLine(String chartGridLines, boolean isSelected) {
                        rightToolPanel.changeChartGridLine(chartGridLines, isSelected);
                    }

                    public void changeChartShapeType(String shapeType) {
                        rightToolPanel.changeChartShapeType(shapeType);
                    }

                    public void changeChartTimeType(String timetype, String chartTimeTitle) {
                        rightToolPanel.changeChartTimeType(timetype, chartTimeTitle);
                    }

                    public void changeMouseOperationType(int type) {
                        rightToolPanel.changeMouseOperationType(type);
                    }

                    public void zoomChart(double zoomRange) {
                        rightToolPanel.zoomChart(zoomRange);
                    }
                });
        leftChartPanel.getChartHeaderPanel().getCompositeToolMenuPanel().hiddenTiButton(true);
        leftChartPanel.chartPanel.addDataModelAndTiListener(new IDataModelAndTi() {

            public void changeDataModel(DataModel model, boolean isRest) {
                DataModel rightDataModel = rightChartPanel.chartPanel.getDataModel();
                if (isRest) {
                    rightDataModel = Resource.getInstance().getDefaultModel();
                } else {
                    DataModelCopy.copyDataModelExceptSMA(rightDataModel, model);
                    DataModelCopy.copySMAText(rightDataModel, model);
                    rightDataModel.setSmaMA(model.getSmaMA());
                }
                
                // new fixed Dualchart Right Chart 's Setup control by stephen
                // rightDataModel.setTv3ShowStyle(leftChartPanel.chartPanel.getDataModel().getTv3ShowStyle());                
                rightChartPanel.chartPanel.changeDataModelByCalledSetup(rightDataModel, isRest);  //Called by here by set default value.
                rightChartPanel.chartPanel.fireSaveFile();
                if (isRest) {
                	
                	if(rightChartPanel != null &&  leftChartPanel != null ) {
		                rightChartPanel.setFont();
		                leftChartPanel.setFont();
                	}
                }
            }

            public void configTiNum(ETChartPanelConfig chartPanelConfig) {

            }
        });
    }

    public void checkAhPair() {
    	if(leftChartPanel != null && rightChartPanel != null) {
    		String leftCode = leftChartPanel.getCurCode();
    		String rightCode = rightChartPanel.getCurCode();
    		
    		// System.err.println("leftCode=" + leftCode);
    		// System.err.println("rightCode=" + rightCode); 
    		
            String aShareCode = Util.getAShareCode(leftCode);
            if (aShareCode != null && (aShareCode.startsWith(Util.ASHARE_SH) || aShareCode.startsWith(Util.ASHARE_SZ))
            		&& aShareCode.equals(rightCode)) {
            	leftChartPanel.showAhPair(true);
            	rightChartPanel.showAhPair(true);
            } else {
            	leftChartPanel.showAhPair(false);
            	rightChartPanel.showAhPair(false);
            }
    	}
    }
    		
    public synchronized void resetLegendsPosition() {	
    	leftChartPanel.resetLegendsPosition();
    	rightChartPanel.resetLegendsPosition();
    }
    
    public void resetAxis() {
    	leftChartPanel.resetAxis();
    	rightChartPanel.resetAxis();
    }
    		
    public synchronized void refreshAnimotion() {	
    	leftChartPanel.refreshAnimotion();
    	rightChartPanel.refreshAnimotion();
    }
    public void changeSecCode(String newCode, long chartUniqueID) {// call be left chart
        if (this.leftChartPanel.isUseCodeAsTabName()) {
            changeDualChartTabName(newCode, chartUniqueID);
        } else {
            ((TVChartScreen) this.screen).saveAllTabSnapshotToFile();
        }
        
        leftChartPanel.chartPanel.adjustForSpecialCode(leftChartPanel.chartPanel.getCode(), rightChartPanel.chartPanel
                .getCode());
        
        String aShareCode = Util.getAShareCode(newCode);
        if (aShareCode != null && (aShareCode.startsWith(Util.ASHARE_SH) || aShareCode.startsWith(Util.ASHARE_SZ))) {
            
        	int dotIndexPostion = aShareCode.indexOf(".") + 1;
        	//aShareCode = aShareCode.substring(2);
        	aShareCode = aShareCode.substring(dotIndexPostion);
        	
            if (chartUniqueID == this.leftChartId) {
                // setSecCode,to fix auto change a share , it can't input prev code.
                leftChartPanel.rightInputTextPanel.setSecCode(aShareCode);
                
                
                rightChartPanel.changeSecCode(aShareCode, false);
                
                leftChartPanel.rightInputTextPanel.clearData();
//                if(rightChartPanel != null) {
//                	TVInputTextPanel textPanel= rightChartPanel.getInputTextPanel();
//                	if(textPanel != null) {
//                		textPanel.setText("");
//                		
//                		IQTextField textField  = textPanel.getTextField();
//                		if(textField != null) {
//                			String q = textField.getText();
//                			textField.setText("");
//                		}
//                	}
//                }
            } else if (chartUniqueID == this.rightChartId) {
                //leftChartPanel.changeSecCode(aShareCode, false);
            }
        }
        
        this.checkAhPair();
    }

    private void changeDualChartTabName(String newCode, long chartUniqueID) {
        StringBuilder sb = new StringBuilder();
        String aShareCode = Util.getAShareCode(newCode);
        String tabName = null;

        if (aShareCode != null && chartUniqueID == this.leftChartId
        		&& (aShareCode.startsWith(Util.ASHARE_SH) || aShareCode.startsWith(Util.ASHARE_SZ))) {// if auto change A share, need to set left and right tab name together
        	int dotIndexPostion = aShareCode.indexOf(".") + 1;
        	String noPrexFixCode = aShareCode.substring(dotIndexPostion);
        	
        	if(aShareCode.startsWith(Util.ASHARE_SH)){
        		noPrexFixCode = "SH " + noPrexFixCode;
        	}else if(aShareCode.startsWith(Util.ASHARE_SZ)){
        		noPrexFixCode = "SZ " + noPrexFixCode;
        	}
        	
            tabName = sb.append(Util.formatCode(newCode)).append(",").append(noPrexFixCode).toString();
        } else {// if not auto change a share, need to change a side tab name;
            String[] leftRightName = getTabName();
            String tabCode = formatTabName(newCode);
            if (chartUniqueID == this.leftChartId) {
                if (leftRightName.length == 2) {
                    tabName = sb.append(tabCode).append(",").append(leftRightName[1]).toString();
                } else {
                    tabName = sb.append(tabCode).append(",").toString();
                }
            } else if (chartUniqueID == this.rightChartId) {
                if (leftRightName.length == 2) {
                    tabName = sb.append(leftRightName[0]).append(",").append(tabCode).toString();
                } else {
                    tabName = sb.append(",").append(tabCode).toString();
                }
            }
        }
        if (this.screen instanceof TVChartScreen) {
            ((TVChartScreen) this.screen).changeTabText(tabName);
            ((TVChartScreen) this.screen).saveAllTabSnapshotToFile();
        }
    }

    private String[] getTabName() {
        String tabName = (String) needSaveParameterMap.get("tcName");
        if (tabName == null) {
            tabName = ",";
        }
        return tabName.split("\\,", -1);
    }

    private String formatTabName(String newCode) {
        if (IndexFutureUtil.containDisplayCodeOrRealCode(newCode)) {
            return IndexFutureUtil.realCode2DisplayCode(newCode);
        }
        return Util.formatCodeWidthTypePostfix(Util.getDisCode(newCode));
    }

    public void backFocusToInputComboBox() {
        this.leftChartPanel.backFocusToInputComboBox();
    }

    public void changeInputComboBoxFocus() {
        this.leftChartPanel.hiddenPinYinSearch();
        this.rightChartPanel.hiddenPinYinSearch();
        if (this.leftChartPanel.inputTextPanel.getComBox().getEditor().getEditorComponent().isFocusOwner()) {
            changeComboBoxFocus(this.leftChartPanel.rightInputTextPanel);
        } else if (this.leftChartPanel.rightInputTextPanel.getComBox().getEditor().getEditorComponent().isFocusOwner()) {
            changeComboBoxFocus(this.leftChartPanel.inputTextPanel);
        }
    }

    public void changeComboBoxFocus(final TVInputTextPanel textPanel) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                textPanel.setFocus();
            }
        });
    }

    @Override
    public void active() {
        leftChartPanel.active();
        rightChartPanel.active();
        this.checkAhPair();
        this.updateRangeAxisAccrodingLevelLine();
    }

    public void updateRangeAxisAccrodingLevelLine(){
    	this.leftChartPanel.updateRangeAxisAccrodingLevelLine();
    	this.rightChartPanel.updateRangeAxisAccrodingLevelLine();
    }
    
    @Override
    public void inactive() {
        leftChartPanel.inactive();
        rightChartPanel.inactive();
    }

    @Override
    public void clearData() {
        leftChartPanel.clearData();
        rightChartPanel.clearData();
    }

    public void setColor() {
        splitLine.setBackground(Color.LIGHT_GRAY);
        leftChartPanel.setColor();
        rightChartPanel.setColor();
    }

    public void setFocus() {

    	if(!leftChartPanel.isFocusGained() && !rightChartPanel.isFocusGained()) {

    		leftChartPanel.setFocus();
    	}
    }
    
    public void setFont() {
        leftChartPanel.setFont();
        rightChartPanel.setFont();
    }

    public void setText() {
        leftChartPanel.setText();
        rightChartPanel.setText();
    }

    public void setNeedSaveParameterMap(Map<String, Object> map) {
        this.needSaveParameterMap = map;
        leftChartPanel.setNeedSaveParameterMap(map);
        rightChartPanel.setNeedSaveParameterMap(map);
        this.needSaveParameterMap.put(leftDefaultChartID, this.leftChartId);
        this.needSaveParameterMap.put(rightDefaultChartID, this.rightChartId);
    }

    public void destory() {
        this.leftChartPanel.destory();
        this.rightChartPanel.destory();
        this.screen = null;
    }

    public DualChartPanel getLeftChartPanel() {
        return leftChartPanel;
    }

    class DualChartPanel extends TVSingleChartPanel {

        /**
         * 
         */
        private static final long serialVersionUID = 1L;
        private TVInputTextPanel rightInputTextPanel;
        private PinYinSearchHelper pinYinSarch;

        public DualChartPanel(Screen screen, String defualtCode, String chartTimeType, String chartShape, long chartID) {
            super(screen, defualtCode, chartTimeType, chartShape, chartID);
            super.axisOffset = Parameters.axisOffset_dualchart;
            chartPanel.setAxisOffset(Parameters.axisOffset_dualchart);
            chartPanel.getOpenHighLowClosePanel().changeLayout(0.09, 0.21, 0.04, 0.1);
        }

        @Override
        protected void initHeaderAndBootomHeight() {
            headerHeight = 0.2;
            bootomHeight = 0.092;
            oHLCHeight = 0.04;
        }

        @Override
        protected void initHeaderAndBootomPanel() {
            chartPanel.setHowManyScaleInScreen(7);
			// pink color if A-share.
            chartHeadPanel = new TVDualChartHeaderPanel(this, this.isTV_Mode3);
            inputTextPanel = new TVInputTextPanel(chartHeadPanel, Util.getChartFutureAndIndexFullNameList(), false, this.isTV_Mode3);
            chartPanel.getChartHeaderPanel().getCompositeToolMenuPanel().layoutInputComboBox(inputTextPanel);
            shortcutToolPanel = new TVShortcutToolPanel(chartPanel, IChart.CHART_SHOW_DUAL, chartUniqueID, screen);
            
            initHeaderAndBootomPanel_More();

        }

        public void showAhPair(boolean isAhPair) {
        	chartHeadPanel.showAhPair(isAhPair);
        }
        
        protected void initHeaderAndBootomPanel_More() {
            final IQTextField textField = inputTextPanel.getComBox().getTextField();
            TVSingleChartPanel.addKeyListener4Inputbox(textField, chartPanel);
            

            
//            final IQTextField textField = rightInputTextPanel.getComBox().getTextField();
//            TVSingleChartPanel.addKeyListener4Inputbox(textField, chartPanel);
            
            if(rightChartPanel != null) {
            	TVSingleChartPanel.addKeyListener4Inputbox(textField, rightChartPanel.chartPanel);
            	
            }
            

            
//            if(leftChartPanel != null)
//            	TVSingleChartPanel.addKeyListener4Inputbox(textField, leftChartPanel.chartPanel);
        }

        public void layoutRightComboBox(TVBaseHeaderPanel headerPanel) {
            rightInputTextPanel = new TVInputTextPanel(headerPanel, Util.getChartFutureAndIndexFullNameList(), false, this.isTV_Mode3);
            chartPanel.getChartHeaderPanel().getCompositeToolMenuPanel().layoutInputComboBox(inputTextPanel,
                                                                                             rightInputTextPanel);
            pinYinSarch = super.initPinYinSearch(rightInputTextPanel);


            if(rightInputTextPanel != null && rightChartPanel != null) {
	            final IQTextField textField_right = rightInputTextPanel.getComBox().getTextField();
	            TVSingleChartPanel.addKeyListener4Inputbox(textField_right, chartPanel);
	            TVSingleChartPanel.addKeyListener4Inputbox(textField_right, rightChartPanel.chartPanel);
            }
            

            // public static void addKeyListener4Inputbox(final IQTextField textField, final CombinedChartPanel chartPanel) {
        }

        @Override
        public void active() {
            super.active();
            if (chartUniqueID == rightChartId) {
                leftChartPanel.chartPanel.adjustForSpecialCode(this.chartPanel.getCode(), leftChartPanel.getCurCode());
            }
            
            this.setFont();
        }

        @Override
        public void clearData() {
            super.clearData();
            if (pinYinSarch != null) {
                rightInputTextPanel.clearData();
                pinYinSarch.setCodeSearchVisible(false);
            }
        }

        @Override
        public void setText() {
            super.setText();
            if (this.rightInputTextPanel != null) {
                this.rightInputTextPanel.refreshComboBoxData(Util.getChartFutureAndIndexFullNameList(), pinYinSarch);
                pinYinSarch.setText();
            }
        }

        @Override
        public void setFont() {
            super.setFont();
            chartPanel.getOpenHighLowClosePanel().setFontForLabel(ResManager.getFont("TVDualChartOHLCNameFont"),
                                                                  ResManager.getFont("TVDualChartOHLCValueFont"));
            if (this.rightInputTextPanel != null) {
                Font numFont = ResManager.getFont("TVBInputTextFont");
                rightInputTextPanel.setBaseFont(numFont);
                pinYinSarch.setFont();
            }
        }

        @Override
        public void setColor() {
            super.setColor();
            if (this.rightInputTextPanel != null) {
                Color textColor = ResManager.getColor("TVB_TextBlackColor");
                rightInputTextPanel.setTextFgColor(textColor);
                pinYinSarch.setColor();
            }
        }

        public void hiddenPinYinSearch() {
            if (pinYinSearchHelper.isPinYinSearchVisible()) {
                pinYinSearchHelper.setCodeSearchVisible(false);
                inputTextPanel.clearData();
            } else if (pinYinSarch != null && pinYinSarch.isPinYinSearchVisible()) {
                pinYinSarch.setCodeSearchVisible(false);
                rightInputTextPanel.clearData();
            }
        }
    }

    public void setHeaderShowHighLow() {
        this.leftChartPanel.setHeaderShowHighLow();
        this.rightChartPanel.setHeaderShowHighLow();
    }

    public void changeLegendShow() {
        if (this.leftChartPanel.isShowLegend() != this.rightChartPanel.isShowLegend()) {
            if (this.leftChartPanel.isShowLegend()) {
                this.leftChartPanel.changeLegendShow();
            } else if (this.rightChartPanel.isShowLegend()) {
                this.rightChartPanel.changeLegendShow();
            }
        } else {
            this.leftChartPanel.changeLegendShow();
            this.rightChartPanel.changeLegendShow();
        }
    }
}
