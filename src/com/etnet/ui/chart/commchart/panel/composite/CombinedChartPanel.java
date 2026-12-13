package com.etnet.ui.chart.commchart.panel.composite;

import java.awt.Component;
import java.awt.Point;
import java.awt.Toolkit;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JFrame;

import org.jfree.chart.annotations.XYAnnotation;
import org.jfree.chart.panel.Overlay;
import org.jfree.chart.plot.XYPlot;
import org.jfree.data.xy.DefaultHighLowDataset;

import com.etnet.client.IQController;
import com.etnet.client.Parameters;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.chart.PopupTiSelectionPane;
import com.etnet.ui.chart.TiParameterPanel;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.chart.commchart.panel.ITransMsgToOuterScreen;
import com.etnet.ui.chart.commchart.panel.ResizeInterface;
import com.etnet.ui.chart.commchart.panel.composite.bean.EditorToolInfo;
import com.etnet.ui.chart.commchart.panel.composite.bean.UpdateTiHanderParameter;
import com.etnet.ui.chart.commchart.panel.composite.components.ETChartPanel;
import com.etnet.ui.chart.commchart.panel.composite.iface.IChartAction;
import com.etnet.ui.chart.commchart.panel.composite.iface.IDataModelAndTi;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.chart.test.MainJFrame;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.layout.TableLayout;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;

public class CombinedChartPanel extends IQPanel implements IChartAction, ResizeInterface {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private CombinedChartHeaderPanel chartHeaderPanel;
    private String currentCode;
    final double zoomOutRange = 1.0d + 0.25d;// for zoomVisibleRange function
    final double zoomInRange = 1.0d / zoomOutRange;
    private MainJFrame setupFrame;
    private DataModel model;
    private PopupTiSelectionPane tiSelectionPane;
    private ArrayList<Integer> emptyList = new ArrayList<Integer>();
    private ArrayList<Integer> mainTiIDList = new ArrayList<Integer>();
    private ArrayList<Integer> secondTiIDList = new ArrayList<Integer>();
    private ITransMsgToOuterScreen outerScreen;
    private String chartModel;
    private List<IDataModelAndTi> dataModelAndTiListenerList = new ArrayList<IDataModelAndTi>();
    private CombinedChartDataPanel chartDataPanel;
    private ToolOpInfo toolOpInfo = new ToolOpInfo();
    private List<List<XYAnnotation>> annotaionList = new ArrayList<List<XYAnnotation>>();
    private boolean isRemoveSmaCheckBox = false;
    private boolean isTVB;
    private double ratio = 1;
    private double xRatio;
    private double yRatio;
    double autoResizeRatio = IQController.monitorRatio;
    int axisOffset = Parameters.axisOffset;   //---> Task Pt2. 1.5 candle space.
    
    public Double getSmaPrice(String tiName) {
    	return chartDataPanel.getSmaPrice(tiName);
    }
    
    public void updateRangeAxisAccrodingLevelLine() {
    	chartDataPanel.updateRangeAxisAccrodingLevelLine();
    }
    
    public void zoomRangAix(final int zoomStyle) {
    	if(chartDataPanel != null) {
    		chartDataPanel.zoomRangAix(zoomStyle);
    	}
    	
    }
    
    public void setActive(boolean isActive) {
    	super.setActive(isActive);
    	chartDataPanel.setActive(isActive);
    }
    
    public void synQuoteDatawithChart(QuoteStruct quoteStruct) {
    	this.outerScreen.synQuoteDatawithChart(quoteStruct);
    }
    
    public void setBackgroundLogoImage() {
    	chartDataPanel.setBackgroundLogoImage();
    	this.revalidate();
    }
    
    public CombinedChartPanel(ITransMsgToOuterScreen outerScreen, boolean isTV_Mode3) {
        this.outerScreen = outerScreen;
        //super.screen = this.outerScreen.getScreen();
        this.isTV_Mode3 = isTV_Mode3;
        createGUI();
    }

    public CombinedChartPanel(ITransMsgToOuterScreen outerScreen) {
    	this(outerScreen, false);
    }
    
    public void synTV_showStyle(boolean isShow_TI_name_mainChart) {
    	chartDataPanel.synTV_showStyle(isShow_TI_name_mainChart);
    }

    
    private void createGUI() {
        tiSelectionPane = new PopupTiSelectionPane();

        // initSetupFrame(this.outerScreen.getFrame());
        chartDataPanel = new CombinedChartDataPanel(this, outerScreen, this.isTV_Mode3);
        chartHeaderPanel = new CombinedChartHeaderPanel(screen, this, chartDataPanel, this.isTV_Mode3);
        TableLayout tableLayout = new TableLayout(new double[][] { { TableLayout.FILL },
                { 43 / 570d, TableLayout.FILL } });
        this.setLayout(tableLayout);
        this.add(chartHeaderPanel, "0,0");
        this.add(chartDataPanel, "0,1");
        
       
    }
    
    public void setShowStyle(int showStyle) {
    	chartHeaderPanel.setShowStyle(showStyle);
    }
    
    public synchronized void sendRequest() {
    	chartDataPanel.sendRequest();
    }
    
    private void initSetupFrame(JFrame frame) {
        if (setupFrame != null) {
            setupFrame.destory();
            setupFrame = null;
        }
        
        setupFrame = new MainJFrame(frame, this);
        if (model != null) {
            setupFrame.setModeltoPanel(model);
        }
        if (isTVB) {
            setupFrame.hiddenGeneralSetup();
        }
        if (this.isRemoveSmaCheckBox) {
            setupFrame.removeSmaCheckBox();
        }
        setupFrame.setFont();
    }

    public void addOverlay(Overlay overlay) {
        this.chartDataPanel.getChartPanel().addOverlay(overlay);
    }

    public void setPreferedVisibleCount(int preferedVisibleCount) {
        this.chartDataPanel.setPreferedVisibleCount(preferedVisibleCount);
    }

    public OpenHighLowClosePanel getOpenHighLowClosePanel() {
        return chartHeaderPanel.getOpenHighLowClosePanel();
    }

    public void addDataModelAndTiListener(IDataModelAndTi dataModelAndTiListener) {
        if (dataModelAndTiListener == null) {
            throw new NullPointerException();
        }
        dataModelAndTiListenerList.add(dataModelAndTiListener);
    }

    public void removeDataModelAndTiListener(IDataModelAndTi dataModelAndTiListener) {
        dataModelAndTiListenerList.remove(dataModelAndTiListener);
    }

    public void setHowManyScaleInScreen(int howManyAcaleInScreen) {
        this.chartDataPanel.setHowManyScaleInScreen(howManyAcaleInScreen);
    }

    public int getMouseOperationType() {
        return this.chartDataPanel.getMouseOperationType();
    }

    public void setTVB(boolean isTVB) {
        this.isTVB = isTVB;
        this.chartDataPanel.setTVB(isTVB);
        changeToTVLayout();
        this.chartHeaderPanel.getCompositeToolMenuPanel().addDrawTool();
    }

    public void changeToTVLayout() {
        this.removeAll();
        TableLayout tableLayout = new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } });
        this.setLayout(tableLayout);
        this.add(chartDataPanel, "0,0");
    }

    public void initByDataModel(DataModel model) {
    	this.model = model;
        this.changeDataModelByCalledSetup(model, false);
        this.configTiNum(getCurrentChartPanelCfg());
        updateEditorToolInfo(model);
        
    }

    public EditorToolInfo getEdtiorToolInfo() {
        return this.chartDataPanel.getEdtiorToolInfo();
    }

    public void setEdtiorToolInfo(EditorToolInfo edtiorToolInfo) {
        this.chartDataPanel.setEdtiorToolInfo(edtiorToolInfo);
    }

    private void updateEditorToolInfo(DataModel model) {
        EditorToolInfo editeInfo = this.chartDataPanel.getEdtiorToolInfo();
        editeInfo.setBgColor(model.getColorTextBG());
        editeInfo.setFgColor(model.getColorTextItem());
        editeInfo.setFont(ResManager.getFont("TVB_DefaultDrawFont"));
    }

    public DataModel.ETChartPanelConfig getCurrentChartPanelCfg() {
        return this.getDataModel().getChartPanelConfig1();
    }

    public DataModel getDataModel() {
        return model;
    }

    public boolean isContainMainTi() {
        return isContainMATi()
        	||isContain_TI(TiParameterPanel.MainTI_BB) 
	        || isContain_TI(TiParameterPanel.MainTI_SAR)
	        || isContain_TI(TiParameterPanel.MainTI_ENV)
	        || isContain_TI(TiParameterPanel.MainTI_VOL);
    }
    
    public boolean isContainMATi() {
        return mainTiIDList.contains(TiParameterPanel.MainTI_SMA)
                && (this.getDataModel().isSma1() || this.getDataModel().isSma2() || this.getDataModel().isSma3()
                        || this.getDataModel().isSma4() || this.getDataModel().isSma5());
    }

    public boolean isContain_TI(Integer TI) {
       //  return secondTiIDList.contains(TI) || mainTiIDList.contains(TI);
    	 return mainTiIDList.contains(TI);
    }
    public boolean isHaveChartData() {
        if (this.chartDataPanel.getDataset() != null && this.chartDataPanel.getDataset().getItemCount(0) > 0) {
            return true;
        }
        return false;
    }

    public void changeShortcutPara(boolean isTodayOnly, boolean isLargeFontOnRangeAxis, boolean isNeedFresh) {
    	this.chartDataPanel.changeShortcutPara(isTodayOnly, isLargeFontOnRangeAxis,isNeedFresh);
    }
    
    public void changeDataModel(DataModel model) {
        this.model = model;
        this.configChartTiParameter();
        this.configChartColor(model);
        this.configChartShape(getCurrentChartPanelCfg());
        
    }

    public synchronized void refreshAnimotion() {
    	this.chartDataPanel.refreshAnimotion();
    }
    

    
    public void setAxisOffsetStatus(boolean isAxisOffsetStatus) {
    	this.chartDataPanel.setAxisOffsetStatus(isAxisOffsetStatus);
    	
    	//chartDataPanel.refresh();
    }
    public void setAxisOffset(int setAxisOffset) {
    	this.chartDataPanel.setAxisOffset(setAxisOffset);
    }

    public int getAxisOffset() {
    	return this.chartDataPanel.getAxisOffset();
    }
    
    public void changeDataModelByCalledSetup(DataModel model, boolean isReset) {
        this.changeDataModel(model);
        
        // System.err.println("--isReset=" + isReset);
        
        if (isReset) {
            this.configTiNum(getCurrentChartPanelCfg());
            this.fireTiListener(getCurrentChartPanelCfg());
            outerScreen.resetConfig();
        }
        fireDataModelListner(model, isReset);
        updateEditorToolInfo(model);
    }

    private void fireDataModelListner(DataModel model, boolean isReset) {
        for (IDataModelAndTi listener : this.dataModelAndTiListenerList) {
            listener.changeDataModel(model, isReset);
        }
    }

    private void configChartColor(DataModel model) {
        this.chartDataPanel.configChartColor(model, getCurrentChartPanelCfg());
        this.chartHeaderPanel.configChartColor(model);
        this.tiSelectionPane.setColor();
    }

    private void configChartTiParameter() {
        this.chartDataPanel.stopTiRequest();
        this.chartDataPanel.tiDataAcess.cleardata();
        UpdateTiHanderParameter.update(model, this.chartDataPanel.isTVB);
        this.chartDataPanel.sendTiRequest();
    }

    private void configChartShape(DataModel.ETChartPanelConfig chartPanelConfig) {
        if (chartPanelConfig == null) {
            return;
        }
        if (chartPanelConfig.getChartStyle() == 0) {
            chartHeaderPanel.setChartShapeType(IChart.SHAPE_TYPE_AREA);
        } else if (chartPanelConfig.getChartStyle() == 1) {
            chartHeaderPanel.setChartShapeType(IChart.SHAPE_TYPE_HIGH_LOW);
        } else if (chartPanelConfig.getChartStyle() == 2) {
            chartHeaderPanel.setChartShapeType(IChart.SHAPE_TYPE_CANDLESTICK);
        } else if (chartPanelConfig.getChartStyle() == 3) {
            chartHeaderPanel.setChartShapeType(IChart.SHAPE_TYPE_LINE);
        }
    }

    public void configTiNum(DataModel.ETChartPanelConfig chartPanelConfig) {
        if (chartPanelConfig == null) {
            return;
        }
        this.mainTiIDList.clear();
        this.secondTiIDList.clear();

        List<String> mainTiIDList = new ArrayList<String>();
        List<String> secondTiIDList = new ArrayList<String>();

        if (chartPanelConfig.getMainTI1() != 0) {
            this.mainTiIDList.add(chartPanelConfig.getMainTI1());
            String ti = PopupTiSelectionPane.mainTiStringMap.get(chartPanelConfig.getMainTI1());
            if (ti != null) {
                mainTiIDList.add(ti);
            }
        }
        if (chartPanelConfig.getMainTI2() != 0 && !mainTiIDList.contains(chartPanelConfig.getMainTI2())) {
            this.mainTiIDList.add(chartPanelConfig.getMainTI2());
            String ti = PopupTiSelectionPane.mainTiStringMap.get(chartPanelConfig.getMainTI2());
            if (ti != null) {
                mainTiIDList.add(ti);
            }
        }
        if (chartPanelConfig.getMainTI3() != 0 && !mainTiIDList.contains(chartPanelConfig.getMainTI3())) {
            this.mainTiIDList.add(chartPanelConfig.getMainTI3());
            String ti = PopupTiSelectionPane.mainTiStringMap.get(chartPanelConfig.getMainTI3());
            if (ti != null) {
                mainTiIDList.add(ti);
            }
        }
        if (chartPanelConfig.getAddTI1() != 0) {
            this.secondTiIDList.add(chartPanelConfig.getAddTI1());
            String ti = PopupTiSelectionPane.secondTiStringMap.get(chartPanelConfig.getAddTI1());
            if (ti != null) {
                secondTiIDList.add(ti);
            }
        }
        if (chartPanelConfig.getAddTI2() != 0 && !secondTiIDList.contains(chartPanelConfig.getAddTI2())) {
            this.secondTiIDList.add(chartPanelConfig.getAddTI2());
            String ti = PopupTiSelectionPane.secondTiStringMap.get(chartPanelConfig.getAddTI2());
            if (ti != null) {
                secondTiIDList.add(ti);
            }
        }
        if (chartPanelConfig.getAddTI3() != 0 && !secondTiIDList.contains(chartPanelConfig.getAddTI3())) {
            this.secondTiIDList.add(chartPanelConfig.getAddTI3());
            String ti = PopupTiSelectionPane.secondTiStringMap.get(chartPanelConfig.getAddTI3());
            if (ti != null) {
                secondTiIDList.add(ti);
            }
        }
        if (chartPanelConfig.getAddTI4() != 0 && !secondTiIDList.contains(chartPanelConfig.getAddTI4())) {
            this.secondTiIDList.add(chartPanelConfig.getAddTI4());
            String ti = PopupTiSelectionPane.secondTiStringMap.get(chartPanelConfig.getAddTI4());
            if (ti != null) {
                secondTiIDList.add(ti);
            }
        }
        chartDataPanel.changeTI(mainTiIDList, secondTiIDList);
        
        this.setFont();
        // this.chartDataPanel.setAxisOffset();
        this.chartDataPanel.setCrosshairColor();
    }

    public void processTiSelectedSuccess() {
        List<Integer> mainTiIDList = this.tiSelectionPane.getSelectedMainTIs();
        List<Integer> addedTiList = this.tiSelectionPane.getSelectedAddedTIs();

        updateTiByTiList(mainTiIDList, addedTiList);
    }

    public void updateTiByTiList(List<Integer> mainTiIDList, List<Integer> addedTiList) {
        List<Integer> correctOrderMainTiList = new ArrayList<Integer>(this.mainTiIDList);
        for (int i = 0; i < correctOrderMainTiList.size(); i++) {
            if (!mainTiIDList.contains(correctOrderMainTiList.get(i))) {
                correctOrderMainTiList.remove(i);
                i--;
            }
        }
        for (int i = 0; i < mainTiIDList.size(); i++) {
            if (!correctOrderMainTiList.contains(mainTiIDList.get(i))) {
                correctOrderMainTiList.add(mainTiIDList.get(i));
            }
        }
        List<Integer> correctOrderAddedTiList = new ArrayList<Integer>(this.secondTiIDList);
        for (int i = 0; i < correctOrderAddedTiList.size(); i++) {
            if (!addedTiList.contains(correctOrderAddedTiList.get(i))) {
                correctOrderAddedTiList.remove(i);
                i--;
            }
        }
        for (int i = 0; i < addedTiList.size(); i++) {
            if (!correctOrderAddedTiList.contains(addedTiList.get(i))) {
                correctOrderAddedTiList.add(addedTiList.get(i));
            }
        }
        DataModel.ETChartPanelConfig chartPanelConfig = getCurrentChartPanelCfg();
        if (chartPanelConfig != null) {
            chartPanelConfig.setAddTI1(0);
            chartPanelConfig.setAddTI2(0);
            chartPanelConfig.setAddTI3(0);
            chartPanelConfig.setAddTI4(0);
            chartPanelConfig.setMainTI1(0);
            chartPanelConfig.setMainTI2(0);
            chartPanelConfig.setMainTI3(0);
            for (int i = 0; i < correctOrderMainTiList.size(); i++) {
                if (i == 0)
                    chartPanelConfig.setMainTI1(correctOrderMainTiList.get(i));
                if (i == 1)
                    chartPanelConfig.setMainTI2(correctOrderMainTiList.get(i));
                if (i == 2)
                    chartPanelConfig.setMainTI3(correctOrderMainTiList.get(i));
            }
            for (int i = 0; i < correctOrderAddedTiList.size(); i++) {
                if (i == 0)
                    chartPanelConfig.setAddTI1(correctOrderAddedTiList.get(i));
                if (i == 1)
                    chartPanelConfig.setAddTI2(correctOrderAddedTiList.get(i));
                if (i == 2)
                    chartPanelConfig.setAddTI3(correctOrderAddedTiList.get(i));
                if (i == 3)
                    chartPanelConfig.setAddTI4(correctOrderAddedTiList.get(i));
            }
            this.configTiNum(chartPanelConfig);
            this.getDataModel().setChartPanelConfig1(chartPanelConfig);
            this.fireTiListener(chartPanelConfig);
        }
    }

    private void fireTiListener(DataModel.ETChartPanelConfig chartPanelConfig) {
        for (IDataModelAndTi listener : this.dataModelAndTiListenerList) {
            listener.configTiNum(chartPanelConfig);
        }
        this.fireSaveFile();
    }

    public List<Integer> getMainTiList() {
        return mainTiIDList;
    }

    public List<Integer> getSecondTiList() {
        if (IChart.CHART_MODEL_TVB_COMPARE.equals(this.chartModel)) {
            this.emptyList.clear();
            return this.emptyList;
        }
        return secondTiIDList;
    }

    public PopupTiSelectionPane getTiSelectionPane() {
        return tiSelectionPane;
    }

    public void showSetupFrame() {
    	if(setupFrame == null) {
    		initSetupFrame(this.outerScreen.getFrame());
    		this.setupFrame.hiddenGeneralSetup();
    	}
    	
        setupFrame.setSize((int)(630*autoResizeRatio), (int)(520*autoResizeRatio));
        int w = (Toolkit.getDefaultToolkit().getScreenSize().width - setupFrame.getWidth()) / 2;
        int h = (Toolkit.getDefaultToolkit().getScreenSize().height - setupFrame.getHeight()) / 2;
        setupFrame.setLocation(w, h);
		
        setupFrame.setModeltoPanel((DataModel) model);
        setupFrame.setFont();
		
        setupFrame.setVisible(true);
    }

    public void active(String code) {
        if (code == null) {
            return;
        }
        if (currentCode != null && currentCode.equals(code)) {
            return;
        }
        if (this.isActive()) {
            this.chartInactive();
            
        }
        adjustForSpecialCode(code);
        currentCode = code;
        chartHeaderPanel.getOpenHighLowClosePanel().setCode(currentCode);
        chartDataPanel.setCode(code);
        configDefaultParameter();
        configTiNum(getCurrentChartPanelCfg());
        changeDataModel(model);
        // this.setActive(true);
        this.setFont();
    }

    private void configDefaultParameter() {
        chartHeaderPanel.setChartShapeType(toolOpInfo.getChartShape());
        chartHeaderPanel.setChartOperation(toolOpInfo.getMouseOp());
        chartHeaderPanel.setChartTimeType(toolOpInfo.getTimeType());
        chartHeaderPanel.setChartGridLine(toolOpInfo.getGridType(), toolOpInfo.isSelectedGrid());
    }

    public ToolOpInfo getToolOpInfo() {
        return toolOpInfo;
    }

    public void setToolOpInfo(ToolOpInfo toolOpInfo) {
        this.toolOpInfo = toolOpInfo;
    }

    public void adjustForSpecialCode(String... code) {
        boolean isSpecailCode = false;
        boolean isForexCode = false;
        for (int i = 0; i < code.length; i++) {
            if (checkSpecialCode(code[i])) {
                isSpecailCode = true;
                break;
            }
        }

        for (int i = 0; i < code.length; i++) {
            if (code[i].startsWith("FOREX.")) {
            	isForexCode = false;
                break;
            }
        }
        
       // this.chartHeaderPanel.getCompositeToolMenuPanel().disableDailyWeeklyMonthlyButton(false);
        // check there....
        if (isSpecailCode) {
            this.chartHeaderPanel.getCompositeToolMenuPanel().disableDailyWeeklyMonthlyButton(true);
        } else if (isForexCode) {
            // this.chartHeaderPanel.getCompositeToolMenuPanel().disableWeeklyMonthlyButton(true);
        } else {
            this.chartHeaderPanel.getCompositeToolMenuPanel().disableDailyWeeklyMonthlyButton(false);
        }
    }

    private boolean checkSpecialCode(String code) {
        if (IndexFutureUtil.containDisplayCodeOrRealCode(code)) {
            String displayCode = IndexFutureUtil.realCode2DisplayCode(code);
            displayCode = displayCode == null ? code : displayCode;
            IndexFutStruct struct = IndexFutureUtil.displayCode2IndexFutStruct(displayCode);
            if (struct.getType() == 3) {
                return true;
            } else {
                int pos = code.indexOf('.');
                if (pos >= 0) {
                    code = code.substring(0, pos);
                }
                boolean bAhftCode = DataLoadScreen.isAHFTIndex(code);
                if (bAhftCode) {
                    return true;
                } else {
                    return false;
                }
            }
        } else {
            return false;
        }
    }

    public void changeSecCode(String code) {
        if (currentCode != null && currentCode.equals(code)) {
            return;
        }
        adjustForSpecialCode(code);
        code = Util.formatAShareCode(code);
        if (Util.validateCode(code)) {
            currentCode = Util.codeTrim(code);
        } else {
            currentCode = code;
        }
        chartHeaderPanel.clearData();
        chartHeaderPanel.setText();
        chartHeaderPanel.getOpenHighLowClosePanel().setCode(currentCode);
        chartHeaderPanel.getOpenHighLowClosePanel().setText();
        chartDataPanel.changeSecCode(currentCode);
    }

    public void active() {
        if (!this.isActive()) {
            configDefaultParameter();
            configTiNum(getCurrentChartPanelCfg());
            changeDataModel(model);
            this.setActive(true);
        }
        
    	if(DataLoadScreen.isFOREX(currentCode)) {
    		chartDataPanel.active();
    	}
    }

    public void chartInactive() {
        chartDataPanel.inactive();
        this.clearData();
        // this.setActive(false);
        currentCode = null;
    }

    public void clearCurrentCode() {
        currentCode = null;
    }

    public String getChartTimeType() {
        return chartDataPanel.getTimeType();
    }

    @Override
    public void clearData() {
        chartDataPanel.stopSendRequest();
        chartDataPanel.clearData();
        chartHeaderPanel.clearData();
    }

    public void refreshOHLCValue(DefaultHighLowDataset dataset, int index, String realyTime, long realyTime_long) {
        chartHeaderPanel.freshValue(dataset, index, realyTime, realyTime_long);
    }
    
    public void refreshOHLCValue(DefaultHighLowDataset dataset, int index, String realyTime) {
        chartHeaderPanel.freshValue(dataset, index, realyTime);
    }

    public void setChartGridLine(String type, boolean isSelected) {
        chartHeaderPanel.setChartGridLine(type, isSelected);
    }

    public void changeButtonEnbale(boolean b) {
        chartHeaderPanel.changeButtonEnbale(b);
    }

    public CombinedChartHeaderPanel getChartHeaderPanel() {
        return chartHeaderPanel;
    }

    public void setFont() {
        chartHeaderPanel.setFont();
        chartDataPanel.setFont();
        
//        if (setupFrame != null) {
//            setupFrame.setFont();
//        }
        
        this.tiSelectionPane.setFont();
    }

    public void setText() {
        chartHeaderPanel.setText();
        this.tiSelectionPane.setText();
        this.chartDataPanel.setText();
    }

    public void setColor() {
        if (model != null && model.isChartColorTheme(DataModel.COLOR_THEME_APP)) {
            changeDataModel(model);
            chartHeaderPanel.setColor();
            chartDataPanel.setColor();
        }
    }

    public void ZoomIn() {
        chartDataPanel.zoomChart(zoomInRange);
    }

    public void ZoomOut() {
        chartDataPanel.zoomChart(zoomOutRange);
    }

    public Component getScrollBar() {
        return chartDataPanel.getScrollBar();
    }

    public void clearHandSelecte() {
        chartHeaderPanel.clearHandSelecte();
    }

    public void clearPointButton() {
       // outerScreen.clearPointButton();
    }

    public void setEditorButtonDisable(boolean b) {
        outerScreen.setEditorButtonDisable(b);
    }

    public void changeChartGridLine(String chartGridLines, boolean b) {
        this.chartDataPanel.changeChartGridLine(chartGridLines, b);
    }

    public String getCode() {
        return this.currentCode;
    }

    public void removeSecondTiByName(String ti) {
        Integer tiNo = TiParameterPanel.secondTiIdMap.get(ti);
        this.secondTiIDList.remove(tiNo);
        DataModel.ETChartPanelConfig chartPanelConfig = getCurrentChartPanelCfg();
        if (chartPanelConfig.getAddTI1() == tiNo.intValue()) {
            this.getDataModel().setGaddTI1_1(0);
        } else if (chartPanelConfig.getAddTI2() == tiNo.intValue()) {
            this.getDataModel().setGaddTI1_2(0);
        } else if (chartPanelConfig.getAddTI3() == tiNo.intValue()) {
            this.getDataModel().setGaddTI1_3(0);
        } else if (chartPanelConfig.getAddTI4() == tiNo.intValue()) {
            this.getDataModel().setGaddTI1_4(0);
        }
        this.fireTiListener(getCurrentChartPanelCfg());
    }

    public void destory() {
        chartDataPanel.destory();
        chartHeaderPanel.destory();
        
        if(this.setupFrame != null) {
        	this.setupFrame.destory();
        	this.setupFrame = null;
        }
        
        this.outerScreen = null;
        chartDataPanel = null;
    }

    public void setLeftMargin(double margin) {
        this.chartDataPanel.currentcombinedPlot.getFixedRangeAxisSpace().setLeft(margin);
    }

    public void setRatio(double ratio, double xRatio, double yRatio) {
        this.ratio = ratio;
        this.xRatio = xRatio;
        this.yRatio = yRatio;
    }

    public double getRatio() {
        return ratio;
    }

    public double getXRatio() {
        return xRatio;
    }

    public double getYRatio() {
        return yRatio;
    }

    public void moveTiDown(int index) {
        Integer temp = this.secondTiIDList.get(index);
        this.secondTiIDList.set(index, this.secondTiIDList.get(index + 1));
        this.secondTiIDList.set(index + 1, temp);
        updateTiOrder(this.secondTiIDList);
    }

    private void updateTiOrder(List<Integer> list) {
        this.getDataModel().setGaddTI1_1(0);
        this.getDataModel().setGaddTI1_2(0);
        this.getDataModel().setGaddTI1_3(0);
        this.getDataModel().setGaddTI1_4(0);
        for (int i = 0; i < list.size(); i++) {
            switch (i) {
            case 0:
                this.getDataModel().setGaddTI1_1(list.get(i));
                break;
            case 1:
                this.getDataModel().setGaddTI1_2(list.get(i));
                break;
            case 2:
                this.getDataModel().setGaddTI1_3(list.get(i));
                break;
            case 3:
                this.getDataModel().setGaddTI1_4(list.get(i));
                break;
            default:
                break;
            }
        }
        this.fireTiListener(getCurrentChartPanelCfg());
    }

    public void moveTiUp(int index) {
        Integer temp = this.secondTiIDList.get(index);
        this.secondTiIDList.set(index, this.secondTiIDList.get(index - 1));
        this.secondTiIDList.set(index - 1, temp);
        updateTiOrder(this.secondTiIDList);
    }

    @SuppressWarnings("unchecked")
    public void sessionAnnotation() {
        List plotList = chartDataPanel.getCombinedPlot().getSubplots();
        annotaionList.clear();
        for (int i = 0; i < plotList.size(); i++) {
            XYPlot plot = (XYPlot) plotList.get(i);
            List temp = new ArrayList();
            temp.addAll(plot.getAnnotations());
            annotaionList.add(temp);
        }
    }

    @SuppressWarnings("unchecked")
    public void rollBackAnnotation() {
        List plotList = chartDataPanel.getCombinedPlot().getSubplots();
        if (annotaionList.size() > 0 && plotList.size() == annotaionList.size()) {
            for (int i = 0; i < plotList.size(); i++) {
                XYPlot plot = (XYPlot) plotList.get(i);
                for (XYAnnotation annotation : annotaionList.get(i)) {
                    plot.addAnnotation(annotation);
                }
            }
            annotaionList.clear();
        }
    }

    public void setRemoveSmaCheckBox(boolean b) {
        this.isRemoveSmaCheckBox = b;
        if (this.setupFrame != null) {
            this.setupFrame.removeSmaCheckBox();
        }
    }

    public void fireSaveFile() {
        super.firePropertyChange("SaveFile", null, this.getDataModel());
    }
}
