package com.etnet.ui.chart.compare;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Observable;
import java.util.Observer;
import java.util.Set;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.annotations.XYAnnotation;
import org.jfree.chart.event.OverlayChangeListener;
import org.jfree.chart.panel.Overlay;
import org.jfree.chart.plot.ETCombinedDomainXYPlot;
import org.jfree.chart.plot.PlotRenderingInfo;
import org.jfree.data.time.DateRange;
import org.jfree.data.xy.DefaultHighLowDataset;
import org.jfree.ui.RectangleInsets;

import com.etnet.client.IQController;
import com.etnet.commandcontroller.CommandController;
import com.etnet.network.Sender;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.ETChartPanel;
import com.etnet.ui.chart.IQChartScreen;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.chart.TableLayout;
import com.etnet.ui.chart.commchart.bean.ChartMainDataInfo;
import com.etnet.ui.chart.commchart.bean.MainChartDataAccess.DataType;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.chart.compare.bean.CodeInfo;
import com.etnet.ui.chart.compare.bean.CompareSetupInfo;
import com.etnet.ui.chart.compare.bean.DataTypeInfo;
import com.etnet.ui.chart.compare.setup.CompareSetupPanel;
import com.etnet.ui.chart.compare.setup.SetupChangeListener;
import com.etnet.ui.chart.compare.setup.SetupFileController;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.formatter.Util;
import com.etnet.ui.util.IndexFutureUtil;
import com.etnet.utilities.SwingUtil;

public class IQCompareChartController {

    public ETChartPanel etChartPanel;
    private ETCombinedDomainXYPlot combinedPlot;
    private IQCompareHeaderPanel compareHeader = new IQCompareHeaderPanel(this);
    private ChartModel currentChartModel = ChartModel.NORMAL;
    private ChartPanel freeChartPanel;
    private IQCompareChartViewHandler compareChartViewHandler;
    private boolean isSelfHandleRequest = true;
    private List<CodeInfo> codeInfoList = new ArrayList<CodeInfo>();
    private Map<Integer, CompareSetupInfo> lineNumberToSetupInfoMap = new HashMap<Integer, CompareSetupInfo>();
    private List<XYAnnotation> noramlAnnotationList = new ArrayList<XYAnnotation>();
    private List<XYAnnotation> priceAnnotationList = new ArrayList<XYAnnotation>();
    private List<XYAnnotation> percentageAnnotationList = new ArrayList<XYAnnotation>();
    private String timeType;
    private String errorTip;
    private String codeExistTip;
    private String closeCompareText;
    private String openCompareText;
    private Paint MAIN_LINE_COLOR;
    private Paint MAIN_RANGE_AXIS_COLOR;
    public static int COMPARE_LEFT_GAP = 52;
    public static double NORMAL_LEFT_GAP;
    public CodeInfo normalChartCodeInfo;
    private Boolean isLeftAxis = true;

    public enum ChartModel {
        NORMAL, COMPARE
    }

    public IQCompareChartController(final ETChartPanel etChartPanel, ETCombinedDomainXYPlot combinedPlot,
            IQChartScreen chartScreen) {
        this.etChartPanel = etChartPanel;
        this.combinedPlot = combinedPlot;
        this.freeChartPanel = etChartPanel.getChartPanel();
        NORMAL_LEFT_GAP = this.combinedPlot.getFixedRangeAxisSpace().getLeft();
        MAIN_LINE_COLOR = combinedPlot.getMainPlot().getRenderer(0).getSeriesPaint(0);
        MAIN_RANGE_AXIS_COLOR = combinedPlot.getMainPlot().getRangeAxis().getTickLabelPaint();
        compareChartViewHandler = new IQCompareChartViewHandler(etChartPanel, combinedPlot, chartScreen,
                this.compareHeader, this);
        compareHeader.setCodeInfoList(this.codeInfoList);
        compareChartViewHandler.setCodeInfoList(this.codeInfoList);
        compareHeader.addDataTypeAction(new Observer() {

            public void update(Observable o, Object obj) {
                DataType dataType = getDataTypeByIndex((Integer) obj);
                DataType tempDataType = compareChartViewHandler.getDataType();
                etChartPanel.clearVisibleRangeModel();
                changeDataType(dataType, isLeftAxis);
                configAnnotations(tempDataType == null ? DataType.price : tempDataType);
            }
        });
        this.setChartTimeType(IChart.TIME_TYPE_DAILY);
        this.drawCurrencyForPriceChart();
        this.setColor();
    }

    private void changeCodeByRow(int row, CodeInfo oldInfo, CodeInfo newInfo) {
        if (this.compareChartViewHandler.getDataType() == DataType.price && (row == 0 || row == 1)) {
            getCurrecyForPriceCompare();
        }
        etChartPanel.clearValueSelector();
        if (row == 0) {
            this.compareHeader.clearTableHighLowTempData();
            if (newInfo.getCode() == null) {
                clearMainCodeChart();
                return;
            }
            this.compareChartViewHandler.clearMainCodeOriginData();
            setSelfHandleRequest(false);
            if (oldInfo != null) {
                this.compareChartViewHandler.removeStoreData(oldInfo.getCode());
            }
            etChartPanel.parent.changeCode(newInfo.getCode(), newInfo.getType(), newInfo.getFutureMonth());
            setSelfHandleRequest(true);
        } else {
            if (oldInfo != null && oldInfo.getCode() != null) {
                compareChartViewHandler.stopRequestClearData(oldInfo.getCode());
                compareChartViewHandler.refresh();
            }
            this.compareHeader.clearTableHighLowTempData();
            compareChartViewHandler.setClearRangeFlag(true);
            compareChartViewHandler.sendRequest(newInfo.getCode(), newInfo.getType(), timeType);
            compareChartViewHandler.setRecreateMainTiData(true);
            this.compareHeader.fireTableChanged();
        }
    }

    public void setFrame(JFrame frame) {
        CompareSetupPanel seupPanel = this.compareHeader.initSeupPanel(frame);
        seupPanel.setCompareController(this);
        seupPanel.addSetupChangeListener(new SetupChangeListener() {

            public void stateChange(DataTypeInfo dataTypeInfo, List<CodeInfo> codeList) {
                changeDataType(dataTypeInfo.getDataType(), dataTypeInfo.isLeftAxis());
                compareHeader.setSelectPriceRadioButton(dataTypeInfo.isPriceCompare());
                for (int i = 0; i < codeList.size(); i++) {
                    CodeInfo oldInfo = codeInfoList.get(i);
                    CodeInfo newInfo = codeList.get(i);
                    if (!oldInfo.equals(newInfo)) {
                        codeInfoList.set(i, newInfo);
                        changeCodeByRow(i, oldInfo, newInfo);
                    } else if (oldInfo.isDisplay() != newInfo.isDisplay()) {
                        codeInfoList.set(i, newInfo);
                        compareChartViewHandler.refresh();
                    } else {// color change, refresh chart
                        compareChartViewHandler.refresh();
                    }
                }
                compareHeader.fireTableChanged();
            }
        });
        seupPanel.addWindowAction(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                backFocusToHeaderInputComboBox();
            }
        });
    }

    private void changeDataType(final DataType dataType, Boolean isLeft) {
        this.isLeftAxis = isLeft;
        etChartPanel.clearValueSelector();
        this.compareChartViewHandler.clearComparePlot();
        if (DataType.percentage == dataType || (DataType.price == dataType && !isLeft)) {
            combinedPlot.getFixedRangeAxisSpace().setLeft(NORMAL_LEFT_GAP);
        } else {
            combinedPlot.getFixedRangeAxisSpace().setLeft(COMPARE_LEFT_GAP);
        }
        this.etChartPanel.getChartPanel().getChart().setNotify(true);
        this.compareHeader.clearTableHighLowTempData();
        compareChartViewHandler.setDataType(dataType, isLeft);
        if (dataType == DataType.price) {
            getCurrecyForPriceCompare();
        }
    }

    private void getCurrecyForPriceCompare() {
        // this currency not need.
        if (true) {
            return;
        }
        for (int i = 0; i < 2; i++) {
            final CodeInfo info = this.codeInfoList.get(i);
            final String code = info.getCode();
            if (code != null && !"".equals(code)) {
                CommandController.getInstance().subscribeCode(code, ResManager.getFieldID("currency"), new Screen() {
                    private static final long serialVersionUID = 1L;

                    @Override
                    public void update(DataStruct dataStruct) {
                        if (dataStruct != null && dataStruct instanceof QuoteQueue) {
                            QuoteQueue queue = (QuoteQueue) dataStruct;
                            QuoteStruct struct = queue.getStruct(0);
                            Map fieldValueMap = struct.getFieldValueMap();
                            String currencyType = (String) fieldValueMap.get(ResManager.getFieldID("currency"));
                            if (currencyType != null && struct.getCode().equals(code)) {
                                info.setCurrency("(" + currencyType.replace("()", "") + ")");
                                etChartPanel.getChartPanel().repaint();
                            }
                        }

                    }
                }, Sender.COMMAND_ADD_SNAPSHOT);
            }
        }
    }

    public void drawCurrencyForPriceChart() {
        etChartPanel.getChartPanel().addOverlay(new Overlay() {

            public void addChangeListener(OverlayChangeListener listener) {
            }

            public void paintOverlay(Graphics2D g2, ChartPanel chartPanel) {
                if (compareChartViewHandler.getDataType() == DataType.price && codeInfoList.size() > 2) {
                    String rightCurrency = codeInfoList.get(0).getCurrency();
                    String leftCurrency = codeInfoList.get(1).getCurrency();
                    PlotRenderingInfo plotRenderingInfo = chartPanel.getChartRenderingInfo().getPlotInfo();
                    if (plotRenderingInfo.getSubplotCount() > 0) {
                        Rectangle2D area = plotRenderingInfo.getSubplotInfo(0).getDataArea();
                        g2.setColor(lineNumberToSetupInfoMap.get(1).getColor());
                        SwingUtil.drawString2D(g2, leftCurrency, (float) area.getX()
                                - g2.getFontMetrics().stringWidth(leftCurrency) - 5, (float) area.getY()
                                + g2.getFontMetrics().getHeight() - 5);
                        g2.setColor(lineNumberToSetupInfoMap.get(0).getColor());
                        SwingUtil.drawString2D(g2, rightCurrency, (float) (area.getX() + area.getWidth()) + 5,
                                               (float) area.getY() + g2.getFontMetrics().getHeight() - 5);
                    }
                }
            }

            public void removeChangeListener(OverlayChangeListener listener) {
            }
        });
    }

    public void refreshNewColor() {
        this.setColor();
        if (this.isThisModel(ChartModel.COMPARE)) {
            List<Color> colorList = SetupFileController.getColorListByTabId(this.etChartPanel.parent.getChartTabId(),
                                                                            this.etChartPanel.getDataModel());
            for (int i = 0; i < colorList.size(); i++) {
                CompareSetupInfo setupInfo = this.lineNumberToSetupInfoMap.get(i);
                if (setupInfo != null) {
                    setupInfo.setColor(colorList.get(i));
                } else {
                    setupInfo = new CompareSetupInfo();
                    setupInfo.setColor(colorList.get(i));
                    lineNumberToSetupInfoMap.put(i, setupInfo);
                }
            }
            compareChartViewHandler.refresh();
            this.compareHeader.fireTableChanged();
        }
    }

    public static DataType getDataTypeByIndex(int index) {
        if (index == 0) {
            return DataType.percentage;
        } else if (index == 1) {
            return DataType.price;
        }
        return null;
    }

    /**
     * init default compare color
     */
    private void initConfigColor() {
        if (this.etChartPanel.getDataModel() == null) {
            return;
        }
        CodeInfo mainInfo = this.getMainCodeInfo();
        codeInfoList.clear();
        List<Color> colorList = SetupFileController.getColorListByTabId(this.etChartPanel.parent.getChartTabId(),
                                                                        this.etChartPanel.getDataModel());
        for (int i = 0; i < colorList.size(); i++) {
            CompareSetupInfo setupInfo = new CompareSetupInfo();
            setupInfo.setColor(colorList.get(i));
            if (i == 1) {
                setupInfo.setLeftAxis(true);
            }
            lineNumberToSetupInfoMap.put(i, setupInfo);
            if (i == 0) {
                if (mainInfo != null) {
                    this.codeInfoList.add(mainInfo);
                } else {
                    codeInfoList.add(new CodeInfo());
                }
            } else {
                codeInfoList.add(new CodeInfo());
            }
        }
        this.compareHeader.getSetupPanel().initSetupInfo(lineNumberToSetupInfoMap);
        this.compareHeader.fireTableChanged();
    }

    /**
     * @param code
     *            :stock code
     * @param index
     *            :table row
     * @return
     */
    public CompareSetupInfo getCompareSetInfo(int index) {
        return lineNumberToSetupInfoMap.get(index);
    }

    /**
     * @param code
     */
    public void removeCompareCode(int row) {
        if (row == 0) {
            if (isOnlyMainCode()) {
                clearMainCodeChart();
            } else {
                SwingUtilities.invokeLater(new Runnable() {

                    public void run() {
                        compareHeader.getTable().editCellAt(0, 1);
                        compareHeader.getInputCodeCellEditor().getTextField().setText("");
                        compareHeader.getInputCodeCellEditor().getTextField().requestFocusInWindow();
                    }
                });
            }
            return;
        }
        CodeInfo oldInfo = this.codeInfoList.set(row, new CodeInfo());
        if (oldInfo != null && oldInfo.getCode() != null) {
            // stop old code request
            this.compareChartViewHandler.stopRequestClearData(oldInfo.getCode());
            this.compareHeader.clearTableHighLowTempData();
            this.compareHeader.fireTableChanged();
            this.compareChartViewHandler.clearDataAccess();
            this.etChartPanel.clearVisibleRangeModel();
            this.compareChartViewHandler.refresh();
            oldInfo.clerData();
        }
        this.etChartPanel.parent.setFocus();
    }

    private void clearMainCodeChart() {
        CodeInfo codeInfo = this.codeInfoList.set(0, new CodeInfo());
        this.etChartPanel.stopRequest();
        this.etChartPanel.cleardata();
        this.etChartPanel.clearCurrCode();
        this.etChartPanel.parent.getCurrStockInfoPanel().clearData();
        this.clearData();
        codeInfo.clerData();
        this.compareHeader.fireTableChanged();
    }

    private boolean isOnlyMainCode() {
        boolean flag = true;
        for (int i = 0; i < this.codeInfoList.size(); i++) {
            if (i == 0) {
                if (this.codeInfoList.get(i).getCode() == null) {
                    flag = false;
                    break;
                }
            } else {
                if (this.codeInfoList.get(i).getCode() != null) {
                    flag = false;
                    break;
                }
            }
        }
        return flag;
    }

    public void backFocusToHeaderInputComboBox() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                etChartPanel.parent.setFocus();
            }
        });
    }

    /**
     * table input code
     * 
     * @param row
     * @param code
     */
    public void changeCodeByTableInput(int row, String code) {
        if (row > 0 && this.codeInfoList.get(0).getCode() == null) {
            Util.showMessageDialog(this.etChartPanel, ResManager.getText("CompareChart.Setup_Line1"));
            return;
        }
        CodeInfo newInfo = createCodeInfo(code);
        if (newInfo == null) {
            Util.showMessageDialog(this.etChartPanel, ResManager.getText("CompareChart.validateCode"));
            backFocusToHeaderInputComboBox();
            return;
        }
        if (!this.validateCompareCode(newInfo)) {
            return;
        }
        if (row < this.codeInfoList.size()) {
            CodeInfo info = this.codeInfoList.get(row);
            if (info.getCode() != null && info.getCode().equals(newInfo.getCode())) {
                backFocusToHeaderInputComboBox();
                return;
            } else if (this.codeInfoList.contains(newInfo)) {
                Util.showMessageDialog(this.etChartPanel, getDisplayCode(code) + codeExistTip);
                backFocusToHeaderInputComboBox();
                return;
            }
            CodeInfo oldInfo = this.codeInfoList.set(row, newInfo);
            changeCodeByRow(row, oldInfo, newInfo);
            backFocusToHeaderInputComboBox();
        }
    }

    public static String getDisplayCode(String code) {
        String displayCode = "";
        if (IndexFutureUtil.containDisplayCodeOrRealCode(code)) {
            displayCode = IndexFutureUtil.realCode2DisplayCode(code);
            displayCode = displayCode == null ? code.toUpperCase() : displayCode;
        } else if (StaticDataController.isAShareCode(code)) {
            displayCode = com.etnet.ui.translog.Util.getDisCode(code);
        } else if (StaticDataController.isValidSecCode(code)) {
            displayCode = com.etnet.ui.translog.Util.formatCode(code);
        }
        return displayCode;
    }

    /**
     * if current is compare model, this method will be call , when input a new code
     * 
     * @param code
     * @param type
     * @param month
     * @param b
     */
    public void changeCode(String code, int type, int month) {
        if (StaticDataController.isAShareCode(code)) {
            code = com.etnet.ui.translog.Util.formatAShareCode(code);
        } else {
            code = com.etnet.ui.translog.Util.codeTrim(code);
        }
        CodeInfo newInfo = new CodeInfo(code, type, month);
        if (!this.codeInfoList.contains(newInfo)) {
            if (!validateCompareCode(newInfo)) {
                return;
            }
            boolean isTableFull = true;
            for (int i = 0; i < this.codeInfoList.size(); i++) {
                CodeInfo codeInfo = this.codeInfoList.get(i);
                if (getDataTypeByIndex(this.compareHeader.getCurrIndex()) == DataType.price) {
                    if (i <= 1 && codeInfo.getCode() == null) {
                        isTableFull = false;
                        this.codeInfoList.set(i, newInfo);
                        changeCodeByRow(i, null, newInfo);
                        break;
                    }
                } else {
                    if (codeInfo.getCode() == null) {
                        isTableFull = false;
                        this.codeInfoList.set(i, newInfo);
                        changeCodeByRow(i, null, newInfo);
                        break;
                    }
                }
            }
            if (isTableFull) {
                int replaceIndex = codeInfoList.size() - 1;
                if (getDataTypeByIndex(this.compareHeader.getCurrIndex()) == DataType.price) {
                    replaceIndex = 1;
                }
                CodeInfo oldInfo = this.codeInfoList.set(replaceIndex, newInfo);
                this.changeCodeByRow(replaceIndex, oldInfo, newInfo);
            }
        } else if (this.isThisModel(ChartModel.COMPARE) && this.isSelfHandleRequest()) {
            Util.showMessageDialog(this.etChartPanel, getDisplayCode(code) + codeExistTip);
        }
    }

    public IQCompareHeaderPanel getCompareHeader() {
        return compareHeader;
    }

    private CodeInfo createCodeInfo(String code) {
        CodeInfo codeInfo = null;
        String realCode;
        if (StaticDataController.isAShareCode(code)) {
            codeInfo = new CodeInfo();
            realCode = com.etnet.ui.translog.Util.formatAShareCode(code);
            codeInfo.setCode(realCode);
            codeInfo.setType(0);
        } else if (IndexFutureUtil.containDisplayCodeOrRealCode(code)) {
            codeInfo = new CodeInfo();
            IndexFutStruct struct = IndexFutureUtil.displayCode2IndexFutStruct(code);
            if (struct == null) {
                realCode = code;
                struct = IndexFutureUtil.displayCode2IndexFutStruct(IndexFutureUtil.realCode2DisplayCode(code));
            } else {
                realCode = IndexFutureUtil.getIndexFutRealCode(struct);
            }
            codeInfo.setCode(realCode);
            codeInfo.setType(struct.getType());
            codeInfo.setFutureMonth(struct.getmonth());
        } else if (StaticDataController.isValidSecCode(code)) {
            codeInfo = new CodeInfo();
            realCode = com.etnet.ui.translog.Util.codeTrim(code);
            codeInfo.setCode(realCode);
            codeInfo.setType(0);
        }
        return codeInfo;
    }

    /**
     * if current is compare model, it will change to normal model if current is normal model, it will change to compare
     * model
     * 
     * @param bodyPane
     * @param chartInfoPanel
     * @param tableLayout
     */
    public void changChartModel(JPanel bodyPane, JPanel chartInfoPanel, TableLayout tableLayout, JButton changeButton) {
        // if is normal chart, change it to compare chart
        if (currentChartModel == ChartModel.NORMAL) {
            if (!validateCompareCode(getMainCodeInfo())) {
                return;
            }
            normalChartCodeInfo = this.getMainCodeInfo();
            this.timeType = this.etChartPanel.changeToDailyChartIfMinChart();
            this.etChartPanel.stopRequest();
            this.initConfigColor();
            changeButton.setText(closeCompareText);
            this.currentChartModel = ChartModel.COMPARE;
            this.backupNormalChartAnnotation();
            this.etChartPanel.cleardata();
            isLeftAxis = true;
            changeToCompareLayout(bodyPane, chartInfoPanel, tableLayout);
            this.etChartPanel.setToolBarButtonState();
            this.etChartPanel.setEnableMainTiForCompareChart(false);
            this.setSelfHandleRequest(false);
            this.changeDataType(DataType.percentage, this.isLeftAxis);
        } else if (currentChartModel == ChartModel.COMPARE) {
            this.etChartPanel.stopRequest();
            changeButton.setText(openCompareText);
            this.currentChartModel = ChartModel.NORMAL;
            changeToNormalLayout(bodyPane, chartInfoPanel, tableLayout);
            this.etChartPanel.setToolBarButtonState();
            this.etChartPanel.setEnableMainTiForCompareChart(true);
            this.compareChartViewHandler.stopAllRequestExceptMainCode(this.codeInfoList);
            this.clearData();
            this.compareHeader.clearDataType();
            this.etChartPanel.refreshForNewColorConfig();
        }
        // send main code request
        if (normalChartCodeInfo != null) {
            this.etChartPanel.parent.changeCode(normalChartCodeInfo.getCode(), normalChartCodeInfo.getType(),
                                                normalChartCodeInfo.getFutureMonth());
        } else {
            this.etChartPanel.cleardata();
            this.etChartPanel.clearCurrCode();
            this.etChartPanel.parent.getCurrStockInfoPanel().clearData();
        }
        this.setSelfHandleRequest(true);
        if (currentChartModel == ChartModel.COMPARE) {
            this.compareHeader.showSetup();
        }
        configAnnotations(null);
    }

    @SuppressWarnings("unchecked")
    private void backupNormalChartAnnotation() {
        this.noramlAnnotationList.addAll(this.combinedPlot.getMainPlot().getAnnotations());
    }

    /**
     * config before annotation according to type
     */
    @SuppressWarnings("unchecked")
    private void configAnnotations(DataType fromDataType) {
        if (this.currentChartModel == ChartModel.NORMAL) {
            this.addAnnotation(this.noramlAnnotationList);
            this.percentageAnnotationList.clear();
            this.priceAnnotationList.clear();
        } else if (this.currentChartModel == ChartModel.COMPARE) {
            // backup annotation
            if (fromDataType == DataType.price) {
                this.priceAnnotationList.addAll(this.combinedPlot.getMainPlot().getAnnotations());
            } else if (fromDataType == DataType.percentage) {
                this.percentageAnnotationList.addAll(this.combinedPlot.getMainPlot().getAnnotations());
            }
            // restore annotation
            if (compareChartViewHandler.getDataType() == DataType.price) {
                this.addAnnotation(this.priceAnnotationList);
            } else if (compareChartViewHandler.getDataType() == DataType.percentage) {
                this.addAnnotation(this.percentageAnnotationList);
            }
        }
    }

    /**
     * @param list
     */
    private void addAnnotation(List<XYAnnotation> list) {
        this.combinedPlot.getMainPlot().clearAnnotations();
        for (int i = 0; i < list.size(); i++) {
            this.combinedPlot.getMainPlot().addAnnotation(list.get(i));
        }
        list.clear();
    }

    public void clearAnnotations() {
        this.priceAnnotationList.clear();
        this.percentageAnnotationList.clear();
        this.combinedPlot.getMainPlot().clearAnnotations();
    }

    /**
     * check the code if can be compare
     * 
     * @return
     */
    public boolean validateCompareCode(CodeInfo mainCodeInfo) {
        if (mainCodeInfo == null) {
            return true;
        }
        if (mainCodeInfo.getType() == 3) {
            Util.showMessageDialog(this.etChartPanel, errorTip);
            return false;
        } else if (mainCodeInfo.getType() == 1) {
            String tempcode = mainCodeInfo.getCode();
            int pos = tempcode.indexOf('.');
            if (pos >= 0) {
                tempcode = tempcode.substring(0, pos);
            }
            boolean bAhftCode = DataLoadScreen.isAHFTIndex(tempcode);
            if (bAhftCode) {
                Util.showMessageDialog(this.etChartPanel, errorTip);
                return false;
            }
        }
        return true;
    }

    public CodeInfo getMainCodeInfo() {
        return this.createCodeInfo(this.etChartPanel.getCurrentCode());
    }

    /**
     * change layout to normal layout from compare layout.
     * 
     * @param bodyPane
     * @param chartInfoPanel
     * @param tableLayout
     */
    private void changeToNormalLayout(JPanel bodyPane, JPanel chartInfoPanel, TableLayout tableLayout) {
        combinedPlot.getFixedRangeAxisSpace().setLeft(NORMAL_LEFT_GAP);
        combinedPlot.getMainPlot().getRenderer(0).setSeriesPaint(0, MAIN_LINE_COLOR);
        combinedPlot.getMainPlot().getRangeAxis().setTickLabelPaint(MAIN_RANGE_AXIS_COLOR);
        bodyPane.remove(compareHeader);
        JFreeChart chart = new JFreeChart("   ", JFreeChart.DEFAULT_TITLE_FONT, combinedPlot, false);
        RectangleInsets tmpPaddding = chart.getPadding();
        chart.setPadding(new RectangleInsets(tmpPaddding.getTop(), tmpPaddding.getLeft(), tmpPaddding.getBottom() + 2,
                tmpPaddding.getLeft()));
        this.freeChartPanel.setChart(chart);
        this.freeChartPanel.getChart().setBackgroundPaint(null);
        // this.freeChartPanel.getChart().getTitle().setFont(new Font("Arial", Font.PLAIN, 8));// here not real set font,
        this.etChartPanel.setTitleFont();
        tableLayout.setRow(0, 15 * IQController.monitorRatio);
        bodyPane.add(chartInfoPanel, "0, 0");
        bodyPane.revalidate();
        bodyPane.repaint();
    }

    public boolean isSelfHandleRequest() {
        return this.isSelfHandleRequest;
    }

    public void setSelfHandleRequest(boolean isSelfHandleRequest) {
        this.isSelfHandleRequest = isSelfHandleRequest;
    }

    public boolean contianThisCode(String dataCode) {
        CodeInfo info = new CodeInfo(dataCode, 0, -1);
        return this.codeInfoList.contains(info);
    }

    /**
     * get compare chart compare time
     * 
     * @return
     */
    public Date getCompareChartBeginTime() {
        return this.compareChartViewHandler.getCompareChartBeginTime();
    }

    /**
     * change layout to compare model
     * 
     * @param bodyPane
     * @param chartInfoPanel
     * @param tableLayout
     */
    private void changeToCompareLayout(JPanel bodyPane, JPanel chartInfoPanel, TableLayout tableLayout) {
        bodyPane.remove(chartInfoPanel);
        tableLayout.setRow(0, 0.32);
        bodyPane.add(compareHeader, "0, 0");
        JFreeChart chart = new JFreeChart(this.etChartPanel.getTitle(), JFreeChart.DEFAULT_TITLE_FONT, combinedPlot,
                false);
        RectangleInsets tmpPaddding = chart.getPadding();
        chart.setPadding(new RectangleInsets(tmpPaddding.getTop(), tmpPaddding.getLeft(), tmpPaddding.getBottom() + 2,
                tmpPaddding.getLeft()));
        this.freeChartPanel.setChart(chart);
        this.freeChartPanel.getChart().setBackgroundPaint(null);
        bodyPane.validate();
        combinedPlot.getFixedRangeAxisSpace().setLeft(COMPARE_LEFT_GAP);
    }

    /**
     * check chart model if equal
     * 
     * @param chartModel
     * @return
     */
    public boolean isThisModel(ChartModel chartModel) {
        if (this.currentChartModel == null) {
            return false;
        }
        return this.currentChartModel == chartModel;
    }

    /**
     * update compare header table by selected index, called by etchartpanel
     * 
     * @param index
     */
    public void updateTableData(int index) {
        this.compareChartViewHandler.updateHeaderInfo(index);
    }

    public void changeCompareBeginTime(Date date) {
        this.compareHeader.clearTableHighLowTempData();
        etChartPanel.clearValueSelector();
        this.compareChartViewHandler.changeCompareBeginTime(date);
    }

    public void clearData() {
        this.compareHeader.clearData();
        this.compareChartViewHandler.clearData();
    }

    /**
     * if etchartpanel have new data, this method will be call
     * 
     * @param chartData
     * @param isFirst
     */
    public void createCodeToDataMapping(ChartData chartData, boolean isFirst) {
        if (this.codeInfoList.size() > 0 && chartData.getStockStock().equals(this.codeInfoList.get(0).getCode())) {
            this.compareChartViewHandler.createCodeToDataMapping(chartData, true);
        } else {
            this.compareChartViewHandler.createCodeToDataMapping(chartData, false);
        }
        CodeInfo info = new CodeInfo(chartData.getStockStock(), 0, 0);
        if (!this.codeInfoList.contains(info) || isFirst) {
            this.refreshData();
        }
    }

    public DefaultHighLowDataset getMainCodeOriginDataset() {
        String mianCode = this.codeInfoList.get(0).getCode();
        ChartMainDataInfo info = this.compareChartViewHandler.getMainCodeOriginData(mianCode);
        if (info != null) {
            return info.getPriceDataset();
        }
        return null;
    }

    /**
     * change chart time type
     * 
     * @param timeType
     */
    public void setChartTimeType(String timeType) {
        compareChartViewHandler.stopAllRequestExceptMainCode(codeInfoList);
        this.clearData();
        this.timeType = timeType;
        this.compareHeader.fireTableChanged();
        this.compareChartViewHandler.setChartTimeType(timeType);
        for (int i = 1; i < this.codeInfoList.size(); i++) {
            CodeInfo info = this.codeInfoList.get(i);
            this.compareChartViewHandler.sendRequest(info.getCode(), info.getType(), timeType);
        }
    }

    /**
     * this method be call by etchartpanel timer
     */
    public void refreshData() {
        this.compareChartViewHandler.refresh();
    }

    public void setColor() {
        this.compareHeader.setColor();
    }

    public void setText() {
        this.compareHeader.setText();
        this.compareChartViewHandler.setText();
        this.errorTip = ResManager.getText("CompareChart.notCanCompareCode");
        this.codeExistTip = ResManager.getText("CompareChart.codeAlreadyExist");
        this.closeCompareText = ResManager.getText("CompareChart.closeCompareMode");
        this.openCompareText = ResManager.getText("CompareChart.openCompareMode");
    }

    public DataModel getDataModel() {
        return this.etChartPanel.getDataModel();
    }

    public void setFont() {
        this.compareHeader.setFont();
    }

    public Set<String> getCompareField() {
        return this.compareChartViewHandler.getFieldSet();
    }

    public boolean isMainCodeNotNull() {
        return (this.codeInfoList.size() > 0 && this.codeInfoList.get(0).getCode() != null);
    }

    public void backFocusToHeaderComboBox() {
        this.etChartPanel.parent.setFocus();
    }
    
    public DateRange getOrigionTimeRange() {
        return this.compareChartViewHandler.getOrigionTimeRange();
    }

    public void resetCompareTime() {
        etChartPanel.clearOperateValue();
        etChartPanel.initScrollBarLocation();
        this.compareChartViewHandler.resetCompareTime();
    }

    public boolean isLeftShowUnadusted() {
        CompareSetupInfo setupInfo = lineNumberToSetupInfoMap.get(1);
        if (this.codeInfoList.size() > 2 && setupInfo != null) {
            String firstRowCode = this.codeInfoList.get(0).getCode();
            String secondRowCode = this.codeInfoList.get(1).getCode();
            return this.isThisModel(ChartModel.COMPARE) && compareChartViewHandler.getDataType() == DataType.price
                    && StaticDataController.isAShareCode(secondRowCode)
                    && !StaticDataController.isAShareCode(firstRowCode) && this.codeInfoList.get(1).isDisplay()
                    && setupInfo.isLeftAxis();
        }
        return false;
    }

}
