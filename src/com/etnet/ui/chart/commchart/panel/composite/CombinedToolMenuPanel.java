package com.etnet.ui.chart.commchart.panel.composite;

import java.awt.Color;
import java.awt.Component;
import java.awt.Insets;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;

import javax.swing.ButtonGroup;
import javax.swing.DefaultButtonModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JRadioButton;

import com.etnet.ui.ResManager;
import com.etnet.ui.chart.PopupTiSelectionPane;
import com.etnet.ui.chart.ScaleIconButtonUI;
import com.etnet.ui.chart.commchart.panel.ChartToolBarOpActionSupport;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.chart.commchart.panel.composite.iface.IChartToolBarOpAction;
import com.etnet.ui.chart.tvchart.TVInputTextPanel;
import com.etnet.ui.chart.tvchart.TVShortcutToolPanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.layout.TableLayout;
import com.etnet.ui.util.PrintUtilities;

public class CombinedToolMenuPanel extends IQPanel implements ItemListener, ActionListener, IChartToolBarOpAction {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    // 0: 1_minute chart, 1: 5_minute chart, 2: 15_minute chart,
    // 3: 30_minute chart, 4: 60_minute chart, 5: daily chart,
    // 6: weekly chart, 7: monthly chart
    private JRadioButton[] chartTimeTypeButton = new JRadioButton[8];
    // 0: candle shape, 1: bar shape, 2:line shape 3: area shape
    private JRadioButton[] chartShapeTypeButton = new JRadioButton[4];
    //
    private JRadioButton[] chartLineButton = new JRadioButton[3];
    private JRadioButton handButtom;
    private JRadioButton recordSelectorButton;
    private JRadioButton valueCursorButtom;
    private JPanel firstSectorPanel;
    private JRadioButton zoomInButton;
    private JRadioButton zoomOutButton;
    private JPanel secondSectorPanel;
    private JPanel chartTimeTypePanel;
    private JPanel chartShapeTypePanel;
    private CombinedChartHeaderPanel chartHeaderPanel;
    final double zoomOutRange = 1.0d + 0.25d;// for zoomVisibleRange function
    final double zoomInRange = 1.0d / zoomOutRange;
    private ButtonGroup timeTypeGroup;
    private IQButton setupButton = new IQButton();
    private JRadioButton zoomInDraggedButton;
    private double firstSectorWidth;
    private double secondSectorWidth;
    private double chartTimeWidth;
    private double chartShapeTypeWidth;
    private JPanel chartLinePanel;
    private double chartLineWidth;
    private JRadioButton printButton;
    private IQButton tiButton;
    private CombinedChartPanel combinedChartPanel;
    private DrawToolPanel drawToolPanel;
    private PopupTiSelectionPane.LabelClickListener tiOkClickListener = new PopupTiSelectionPane.LabelClickListener() {
        public void labelClicked() {
            processTiSelectedSuccess();
        }
    };
    private ButtonGroup firstSectorButtonGroup;

    public final static int NONE = -1;
    public final static int HAND = 0;
    public final static int RECORD_SELECTOR = 1;
    public final static int VALUE_CURSOR = 2;
    public final static int EDITOR_POINT = 3;
    public final static int EDITOR_TEXT = 4;
    public final static int EDITOR_DRAW_LINE = 5;
    public final static int EDITOR_HORIZONTAL_LINE = 6;
    public final static int EDITOR_PARALLE_LINE = 11;
  
    public final static int EDITOR_ELLIPSE = 12;
    public final static int EDITOR_TREND_LINE = 7;
    public final static int EDITOR_REMOVE_LINE = 8;
    public final static int EDITOR_CLEAR_ALL = 9;
    public final static int DRAGGED_ZOOM_IN_SELECTED = 10;
    private ChartToolBarOpActionSupport opActionSupport = new ChartToolBarOpActionSupport();
    private TableLayout tableLayout;
    private boolean isManualChangeTimeType = true;
    TVShortcutToolPanel tvShortcutToolPanel = null;
    
    public CombinedToolMenuPanel(Screen screen, CombinedChartHeaderPanel chartHeaderPanel,
            CombinedChartPanel combinedChartPanel) {
        this.chartHeaderPanel = chartHeaderPanel;
        this.combinedChartPanel = combinedChartPanel;
        this.screen = screen;
        drawToolPanel = new DrawToolPanel(chartHeaderPanel);
        createGUI();
        initIcon();
    }

    public void setTVShortcutToolPanel(TVShortcutToolPanel tvShortcutToolPanel) {
    	this.tvShortcutToolPanel = tvShortcutToolPanel;
    }
    
    private void createGUI() {
        firstSectorWidth = 72d;
        secondSectorWidth = 36d;
        chartTimeWidth = 142d;
        chartShapeTypeWidth = 70d;
        chartLineWidth = 52d;

        setupButton.setFocusPainted(false);
        setupButton.addActionListener(this);

        firstSectorPanel = createFirstSectorPanel();
        secondSectorPanel = createSecondSectorPanel();
        chartTimeTypePanel = createChartTimeTypePanel();
        chartShapeTypePanel = createChartShapeTypePanel();
        chartLinePanel = createChartLinePanel();
        printButton = createActionListenerRadioButton();

        tiButton = new IQButton();
        tiButton.addActionListener(this);
        tiButton.setFocusPainted(false);
        tiButton.setFocusable(false);

        double width = 930d;
        double ajdust  = 0.005	;
        double splitWidth = 17 / width -ajdust;
        
        double ajdust2  = 3	;
        tableLayout = new TableLayout(new double[][] {
                { 0, 0.07 - ajdust, firstSectorWidth / width, 
                	splitWidth, 
                	secondSectorWidth / width,
                	splitWidth,
                        chartTimeWidth / width, 
                        (10-ajdust2) / width, 
						chartShapeTypeWidth / width, 
                        (10-ajdust2) / width,
                        chartLineWidth / width,
                        (10-ajdust2) / width, 
                        16 / width, 
                        (10-ajdust2) / width,
                        73 / width, // --> ti button
                        (10-ajdust2 ) / width,
                        (240+ 30) / width, // drawToolPanel
                        TableLayout.FILL }, 
						{ 4 / 29d, TableLayout.FILL, 2 / 29d } });
        this.setLayout(tableLayout);
        this.add(setupButton, "1,1");
        this.add(firstSectorPanel, "2,1");
        this.add(secondSectorPanel, "4,1");
        this.add(chartTimeTypePanel, "6,1");
        this.add(chartShapeTypePanel, "8,1");
        this.add(chartLinePanel, "10,1");
        this.add(printButton, "12,1");
        this.add(tiButton, "14,1");
    }

    public void hiddenTiButton(boolean isHidden) {
        tiButton.setVisible(!isHidden);
    }

    public void addDrawTool() {
        this.add(drawToolPanel, "16,1");
    }

    private JPanel createChartLinePanel() {
        JPanel panel = createLayoutPanel(this.chartLineButton.length * 2 - 1, this.chartLineWidth);
        for (int i = 0; i < chartLineButton.length; i++) {
            chartLineButton[i] = createActionListenerRadioButton();
            panel.add(chartLineButton[i], i * 2 + ",0");
        }
        chartLineButton[0].setSelected(true);
        return panel;
    }

    public void addOpActionListener(IChartToolBarOpAction opActionListener) {
        opActionSupport.addOpChangeListener(opActionListener);
        this.drawToolPanel.addChartOpAction(opActionListener);
    }

    private JPanel createLayoutPanel(int colums, double totalWidth) {
        double columns[] = new double[colums];
        for (int i = 0; i < columns.length; i++) {
            if (i % 2 == 0) {
                columns[i] = TableLayout.FILL;
            } else {
                columns[i] = 2 / totalWidth;
            }
        }

        JPanel panel = new JPanel();
        panel.setOpaque(false);
        TableLayout tableLayout = new TableLayout(new double[][] { columns, { TableLayout.FILL } });
        panel.setLayout(tableLayout);
        return panel;
    }

    private JPanel createChartShapeTypePanel() {
        ButtonGroup group = new ButtonGroup();
        JPanel panel = createLayoutPanel(this.chartShapeTypeButton.length * 2 - 1, this.chartShapeTypeWidth);
        for (int i = 0; i < chartShapeTypeButton.length; i++) {
            chartShapeTypeButton[i] = createItemListenerRadioButton();
            group.add(chartShapeTypeButton[i]);
            panel.add(chartShapeTypeButton[i], i * 2 + ",0");
        }
        return panel;
    }

    private JPanel createChartTimeTypePanel() {
        timeTypeGroup = new ButtonGroup();
        JPanel panel = createLayoutPanel(this.chartTimeTypeButton.length * 2 - 1, this.chartTimeWidth);
        for (int i = 0; i < chartTimeTypeButton.length; i++) {
            chartTimeTypeButton[i] = createItemListenerRadioButton();
            timeTypeGroup.add(chartTimeTypeButton[i]);
            panel.add(chartTimeTypeButton[i], i * 2 + ",0");
        }
        return panel;
    }

    private JPanel createSecondSectorPanel() {
        zoomInButton = createActionListenerRadioButton();
        zoomOutButton = createActionListenerRadioButton();

        JPanel panel = new JPanel();
        panel.setOpaque(false);
        TableLayout tableLayout = new TableLayout(new double[][] {
                { 17d / secondSectorWidth, 2 / secondSectorWidth, TableLayout.FILL }, { TableLayout.FILL } });
        panel.setLayout(tableLayout);
        panel.add(zoomInButton, "0,0");
        panel.add(zoomOutButton, "2,0");
        return panel;
    }

    private JPanel createFirstSectorPanel() {
        handButtom = createItemListenerRadioButton();
        recordSelectorButton = createItemListenerRadioButton();
        valueCursorButtom = createItemListenerRadioButton();
        zoomInDraggedButton = createItemListenerRadioButton();
        firstSectorButtonGroup = new ButtonGroup();
        firstSectorButtonGroup.add(handButtom);
        firstSectorButtonGroup.add(recordSelectorButton);
        firstSectorButtonGroup.add(valueCursorButtom);
        firstSectorButtonGroup.add(zoomInDraggedButton);

        JPanel panel = new JPanel();
        panel.setOpaque(false);
        double hg = 2 / firstSectorWidth;
        double bwidth = 16 / firstSectorWidth;
        TableLayout tableLayout = new TableLayout(new double[][] {
                { hg, bwidth, hg, bwidth, hg, bwidth, hg, TableLayout.FILL }, { TableLayout.FILL } });
        panel.setLayout(tableLayout);
        panel.add(handButtom, "1,0");
        panel.add(recordSelectorButton, "3,0");
        panel.add(valueCursorButtom, "5,0");
        panel.add(zoomInDraggedButton, "7,0");
        return panel;
    }

    private JRadioButton createActionListenerRadioButton() {
        JRadioButton radioButton = new JRadioButton();
        radioButton.setUI(ScaleIconButtonUI.getDefaultUI());
        radioButton.setOpaque(false);
        radioButton.setFocusable(false);
        radioButton.addActionListener(this);
        return radioButton;
    }

    private JRadioButton createItemListenerRadioButton() {
        JRadioButton radioButton = new JRadioButton();
        radioButton.setUI(ScaleIconButtonUI.getDefaultUI());
        radioButton.setOpaque(false);
        radioButton.addItemListener(this);
        radioButton.setMargin(new Insets(0, 5, 0, 5));
        radioButton.setBorderPainted(false);
        radioButton.setFocusable(false);
        return radioButton;
    }

    public void clearData() {

    }

    public void initIcon() {
        ImageIcon handIconUnselected = ResManager.getIcon("HandIconOff");
        ImageIcon handIconSelected = ResManager.getIcon("HandIconOn");
        ImageIcon eyeIconUnselected = ResManager.getIcon("RecordOnorOff");
        ImageIcon eyeIconSelected = ResManager.getIcon("RecordOnorOn");
        ImageIcon pointIconUnselected = ResManager.getIcon("ValueCursorIconOff");
        ImageIcon pointIconSelected = ResManager.getIcon("ValueCursorIconOn");
        ImageIcon zoomInIconUnselected = ResManager.getIcon("ZoomInIconOff");
        ImageIcon zoomInIconSelected = ResManager.getIcon("ZoomInIconOn");
        ImageIcon zoomOutIconUnselected = ResManager.getIcon("ZoomOutIconOff");
        ImageIcon zoomOutIconSelected = ResManager.getIcon("ZoomOutIconOn");

        ImageIcon oneMinuteIconUnselected = ResManager.getIcon("1MinChartIconOff");
        ImageIcon oneMinuteIconSelected = ResManager.getIcon("1MinChartIconOn");
        ImageIcon fiveMinuteIconUnselected = ResManager.getIcon("5MinChartIconOff");
        ImageIcon fiveMinuteIconSelected = ResManager.getIcon("5MinChartIconOn");
        ImageIcon fifteenMinuteIconUnselected = ResManager.getIcon("15MinChartIconOff");
        ImageIcon fifteenMinuteIconSelected = ResManager.getIcon("15MinChartIconOn");
        ImageIcon halfHourIconUnselected = ResManager.getIcon("30MinChartIconOff");
        ImageIcon halfHourIconSelected = ResManager.getIcon("30MinChartIconOn");
        ImageIcon hourIconUnselected = ResManager.getIcon("HourChartIconOff");
        ImageIcon hourIconSelected = ResManager.getIcon("HourChartIconOn");
        ImageIcon dailyIconUnselected = ResManager.getIcon("DailyChartIconOff");
        ImageIcon dailyIconSelected = ResManager.getIcon("DailyChartIconOn");
        ImageIcon weeklyIconUnselected = ResManager.getIcon("WeeklyChartIconOff");
        ImageIcon weeklyIconSelected = ResManager.getIcon("WeeklyChartIconOn");
        ImageIcon monthIconUnselected = ResManager.getIcon("MonthChartIconOff");
        ImageIcon monthIconSelected = ResManager.getIcon("MonthChartIconOn");
        ImageIcon candleIconUnselected = ResManager.getIcon("CandleSticksIconOff");
        ImageIcon candleIconSelected = ResManager.getIcon("CandleSticksIconOn");
        ImageIcon barIconUnselected = ResManager.getIcon("BarIconOff");
        ImageIcon barIconSelected = ResManager.getIcon("BarIconOn");
        ImageIcon lineIconUnselected = ResManager.getIcon("LineIconOff");
        ImageIcon lineIconSelected = ResManager.getIcon("LineIconOn");
        ImageIcon areaIconUnselected = ResManager.getIcon("AreaIconOff");
        ImageIcon areaIconSelected = ResManager.getIcon("AreaIconOn");

        handButtom.setSelectedIcon(handIconSelected);
        handButtom.setIcon(handIconUnselected);
        recordSelectorButton.setSelectedIcon(eyeIconSelected);
        recordSelectorButton.setIcon(eyeIconUnselected);
        valueCursorButtom.setSelectedIcon(pointIconSelected);
        valueCursorButtom.setIcon(pointIconUnselected);
        zoomInDraggedButton.setSelectedIcon(ResManager.getIcon("ZoomInDraggedOn"));
        zoomInDraggedButton.setIcon(ResManager.getIcon("ZoomInDraggedOff"));

        zoomInButton.setIcon(zoomInIconUnselected);
        zoomInButton.setSelectedIcon(zoomInIconSelected);
        zoomOutButton.setIcon(zoomOutIconUnselected);
        zoomOutButton.setSelectedIcon(zoomOutIconSelected);

        chartTimeTypeButton[0].setIcon(oneMinuteIconUnselected);
        chartTimeTypeButton[0].setSelectedIcon(oneMinuteIconSelected);
        chartTimeTypeButton[1].setIcon(fiveMinuteIconUnselected);
        chartTimeTypeButton[1].setSelectedIcon(fiveMinuteIconSelected);
        chartTimeTypeButton[2].setIcon(fifteenMinuteIconUnselected);
        chartTimeTypeButton[2].setSelectedIcon(fifteenMinuteIconSelected);
        chartTimeTypeButton[3].setIcon(halfHourIconUnselected);
        chartTimeTypeButton[3].setSelectedIcon(halfHourIconSelected);
        chartTimeTypeButton[4].setIcon(hourIconUnselected);
        chartTimeTypeButton[4].setSelectedIcon(hourIconSelected);
        chartTimeTypeButton[5].setIcon(dailyIconUnselected);
        chartTimeTypeButton[5].setSelectedIcon(dailyIconSelected);
        chartTimeTypeButton[6].setIcon(weeklyIconUnselected);
        chartTimeTypeButton[6].setSelectedIcon(weeklyIconSelected);
        chartTimeTypeButton[7].setIcon(monthIconUnselected);
        chartTimeTypeButton[7].setSelectedIcon(monthIconSelected);

        chartShapeTypeButton[0].setIcon(candleIconUnselected);
        chartShapeTypeButton[0].setSelectedIcon(candleIconSelected);
        chartShapeTypeButton[1].setIcon(barIconUnselected);
        chartShapeTypeButton[1].setSelectedIcon(barIconSelected);
        chartShapeTypeButton[2].setIcon(lineIconUnselected);
        chartShapeTypeButton[2].setSelectedIcon(lineIconSelected);
        chartShapeTypeButton[3].setIcon(areaIconUnselected);
        chartShapeTypeButton[3].setSelectedIcon(areaIconSelected);

        chartLineButton[0].setIcon(ResManager.getIcon("HorizonVerticalLineOff"));
        chartLineButton[0].setSelectedIcon(ResManager.getIcon("HorizonVerticalLineOn"));
        chartLineButton[1].setIcon(ResManager.getIcon("HorizontalLineOff"));
        chartLineButton[1].setSelectedIcon(ResManager.getIcon("HorizontalLineOn"));
        chartLineButton[2].setIcon(ResManager.getIcon("VerticalLineOff"));
        chartLineButton[2].setSelectedIcon(ResManager.getIcon("VerticalLineOn"));

        printButton.setIcon(ResManager.getIcon("PrinterButtonOff"));
        printButton.setSelectedIcon(ResManager.getIcon("PrinterButtonOn"));
    }

    public void setTimeTypeRadioSelected(String timeType) {
        clearSelection(timeTypeGroup);
        if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_1_MIN)) {
            chartTimeTypeButton[0].setSelected(true);
        } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_5_MIN)) {
            chartTimeTypeButton[1].setSelected(true);
        } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_15_MIN)) {
            chartTimeTypeButton[2].setSelected(true);
        } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_30_MIN)) {
            chartTimeTypeButton[3].setSelected(true);
        } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_HOUR)) {
            chartTimeTypeButton[4].setSelected(true);
        } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_DAILY)) {
            chartTimeTypeButton[5].setSelected(true);
        } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_WEEKLY)) {
            chartTimeTypeButton[6].setSelected(true);
        } else if (timeType.equalsIgnoreCase(IChart.TIME_TYPE_MONTHLY)) {
            chartTimeTypeButton[7].setSelected(true);
        }
    }

    public void setShapeRadioRadioSelected(String shapeType) {
        if (shapeType.equalsIgnoreCase(IChart.SHAPE_TYPE_CANDLESTICK)) {
            chartShapeTypeButton[0].setSelected(true);
        } else if (shapeType.equalsIgnoreCase(IChart.SHAPE_TYPE_HIGH_LOW)) {
            chartShapeTypeButton[1].setSelected(true);
        } else if (shapeType.equalsIgnoreCase(IChart.SHAPE_TYPE_LINE)) {
            chartShapeTypeButton[2].setSelected(true);
        } else if (shapeType.equalsIgnoreCase(IChart.SHAPE_TYPE_AREA)) {
            chartShapeTypeButton[3].setSelected(true);
        }
    }

    public void setMouseOperationType(int type) {
        if (type == CombinedToolMenuPanel.HAND) {
            handButtom.setSelected(true);
        } else if (type == CombinedToolMenuPanel.RECORD_SELECTOR) {
            recordSelectorButton.setSelected(true);
        } else if (type == CombinedToolMenuPanel.VALUE_CURSOR) {
            valueCursorButtom.setSelected(true);
        }
    }

    public void itemStateChanged(ItemEvent e) {
        if (!(e.getSource() instanceof JRadioButton)) {
            return;
        }
        JRadioButton radioButton = (JRadioButton) e.getSource();
        if (!radioButton.isSelected()) {
            return;
        }
        if (radioButton == handButtom) {
            this.drawToolPanel.clearPointButton();
            this.drawToolPanel.setButtonEnabled(true);
            this.changeMouseOperationType(CombinedToolMenuPanel.HAND);
        } else if (radioButton == recordSelectorButton) {
            this.drawToolPanel.setButtonEnabled(false);
            this.changeMouseOperationType(CombinedToolMenuPanel.RECORD_SELECTOR);
        } else if (radioButton == valueCursorButtom) {
            this.drawToolPanel.setButtonEnabled(false);
            this.changeMouseOperationType(CombinedToolMenuPanel.VALUE_CURSOR);
        } else if (zoomInDraggedButton == radioButton) {
            this.drawToolPanel.setButtonEnabled(false);
            this.changeMouseOperationType(CombinedToolMenuPanel.DRAGGED_ZOOM_IN_SELECTED);
        }
        // chart time type
        else if (radioButton == chartTimeTypeButton[0]) { // one minutes chart
            this.changeChartTimeType(IChart.TIME_TYPE_1_MIN, "1_MinChartTitleStr");
        } else if (radioButton == chartTimeTypeButton[1]) {// 5 minutes chart
            this.changeChartTimeType(IChart.TIME_TYPE_5_MIN, "5_MinChartTitleStr");
        } else if (radioButton == chartTimeTypeButton[2]) {// 15 minutes chart
            this.changeChartTimeType(IChart.TIME_TYPE_15_MIN, "15_MinChartTitleStr");
        } else if (radioButton == chartTimeTypeButton[3]) {// 30 minutes chart
            this.changeChartTimeType(IChart.TIME_TYPE_30_MIN, "30_MinChartTitleStr");
        } else if (radioButton == chartTimeTypeButton[4]) {// 60 minutes chart
            this.changeChartTimeType(IChart.TIME_TYPE_HOUR, "hourlyChartTitleStr");
        } else if (radioButton == chartTimeTypeButton[5]) {// daily minutes chart
            this.changeChartTimeType(IChart.TIME_TYPE_DAILY, "dailyChartTitleStr");
        } else if (radioButton == chartTimeTypeButton[6]) {// weekly minutes chart
            this.changeChartTimeType(IChart.TIME_TYPE_WEEKLY, "weeklyChartTitleStr");
        } else if (radioButton == chartTimeTypeButton[7]) {// month minutes chart
            this.changeChartTimeType(IChart.TIME_TYPE_MONTHLY, "monthlyChartTitleStr");
        }
        // chart shape type
        else if (radioButton == chartShapeTypeButton[0]) { // candle shape
            this.changeChartShapeType(IChart.SHAPE_TYPE_CANDLESTICK);
        } else if (radioButton == chartShapeTypeButton[1]) { // bar shape
            this.changeChartShapeType(IChart.SHAPE_TYPE_HIGH_LOW);
        } else if (radioButton == chartShapeTypeButton[2]) { // line shape
            this.changeChartShapeType(IChart.SHAPE_TYPE_LINE);
        } else if (radioButton == chartShapeTypeButton[3]) { // area shape
            this.changeChartShapeType(IChart.SHAPE_TYPE_AREA);
        }
    }

    public void setChartGridLine(String type, boolean isSelected) {
        if (IChart.CHART_GRID_LINES.equals(type)) { // grid line
            if (isSelected) {
                chartLineButton[1].setSelected(false);
                chartLineButton[2].setSelected(false);
            }
            if (isSelected != this.chartLineButton[0].isSelected()) {
                this.chartLineButton[0].setSelected(isSelected);
            }
            this.changeChartGridLine(IChart.CHART_GRID_LINES, isSelected);
        } else if (IChart.CHART_HORIZONTAL_GRID_LINES.equals(type)) { // horizontal line
            if (isSelected) {
                chartLineButton[0].setSelected(false);
                chartLineButton[2].setSelected(false);
            }
            if (isSelected != this.chartLineButton[1].isSelected()) {
                this.chartLineButton[1].setSelected(isSelected);
            }
            this.changeChartGridLine(IChart.CHART_HORIZONTAL_GRID_LINES, isSelected);
        } else if (IChart.CHART_VERTICAL_GRID_LINES.equals(type)) { // vertical line
            if (isSelected) {
                chartLineButton[0].setSelected(false);
                chartLineButton[1].setSelected(false);
            }
            if (isSelected != this.chartLineButton[2].isSelected()) {
                this.chartLineButton[2].setSelected(isSelected);
            }
            this.changeChartGridLine(IChart.CHART_VERTICAL_GRID_LINES, isSelected);
        }
    }

    private JFrame getParentWindow(Component component) {
        Component comp = component.getParent();
        while (comp != null) {
            if (comp instanceof JFrame) {
                return (JFrame) comp;
            }
            comp = comp.getParent();
        }
        return null;
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() instanceof JRadioButton) {
            JRadioButton radioButton = (JRadioButton) e.getSource();
            if (radioButton == zoomInButton) {
                this.zoomChart(zoomInRange);
                if (radioButton.isSelected()) {
                    radioButton.setSelected(false);
                }
            } else if (radioButton == zoomOutButton) {
                this.zoomChart(zoomOutRange);
                if (radioButton.isSelected()) {
                    radioButton.setSelected(false);
                }
            } else if (radioButton == this.printButton) {
                PrintUtilities.printComponent(getParentWindow(combinedChartPanel));
                if (radioButton.isSelected()) {
                    radioButton.setSelected(false);
                }
            }
            // chart grid line
            else if (chartLineButton[0] == radioButton) { // grid line
                setChartGridLine(IChart.CHART_GRID_LINES, radioButton.isSelected());
            } else if (chartLineButton[1] == radioButton) { // horizontal line
                setChartGridLine(IChart.CHART_HORIZONTAL_GRID_LINES, radioButton.isSelected());
            } else if (chartLineButton[2] == radioButton) { // vertical line
                setChartGridLine(IChart.CHART_VERTICAL_GRID_LINES, radioButton.isSelected());
            }
        } else if (e.getSource() instanceof JButton) {
            JButton button = (JButton) e.getSource();
            if (button == this.setupButton) {
                this.combinedChartPanel.showSetupFrame();
            } else if (button == this.tiButton) {
                PopupTiSelectionPane tiSelectionPane = this.combinedChartPanel.getTiSelectionPane();
                Point location = tiButton.getLocation();
                if (tiSelectionPane.isShowing()) {
                    return;
                } else {
                    tiSelectionPane.setBounds(0, 0, 360, 300);
                    tiSelectionPane.show(this.combinedChartPanel.getMainTiList(), this.combinedChartPanel
                            .getSecondTiList(), combinedChartPanel, (int) location.getX()
                            - ((int) tiSelectionPane.getPreferredSize().getWidth() - tiButton.getWidth()),
                                         (int) location.getY() + tiButton.getHeight(), tiOkClickListener);
                }
            }
        }
    }

    public void clearPointButton(){
    	this.drawToolPanel.clearPointButton2();
    }
    
    public void clearHandSelecte() {
        clearSelection(firstSectorButtonGroup);
    }

    public void clearSelection(ButtonGroup group) {
        group.setSelected(new DefaultButtonModel(), true);
    }

    protected void processTiSelectedSuccess() {
        this.combinedChartPanel.processTiSelectedSuccess();
    }

    public void changeButtonEnbale(boolean b) {
        for (int i = 0; i < chartShapeTypeButton.length; i++) {
            chartShapeTypeButton[i].setEnabled(b);
        }
        for (int i = 0; i < 5; i++) {
            chartTimeTypeButton[i].setEnabled(b);
        }
    }

    public void disableWeeklyMonthlyButton(boolean isDisable) {
    	
        for (int i = 6; i < 8; i++) {
            if (isDisable && chartTimeTypeButton[i].isSelected()) {
                setTimeTypeRadioSelected(IChart.TIME_TYPE_DAILY);
                isManualChangeTimeType = false;
            }
            if (!isDisable && !isManualChangeTimeType) {
                setTimeTypeRadioSelected(IChart.TIME_TYPE_HOUR);
            }
            chartTimeTypeButton[i].setEnabled(!isDisable);
        }
    }
    
    public void disableDailyWeeklyMonthlyButton(boolean isDisable) {
        for (int i = 5; i < 8; i++) {
            if (isDisable && chartTimeTypeButton[i].isSelected()) {
                setTimeTypeRadioSelected(IChart.TIME_TYPE_HOUR);
                isManualChangeTimeType = false;
            }
            if (!isDisable && !isManualChangeTimeType) {
                setTimeTypeRadioSelected(IChart.TIME_TYPE_DAILY);
            }
            chartTimeTypeButton[i].setEnabled(!isDisable);
        }
    }

    public void setText() {
        setupButton.setText(ResManager.getText("chart.SetupBtnTip"));
        tiButton.setText(ResManager.getText("chart.TiBtnTip"));
        drawToolPanel.setText();

        setBtnToolTipText();
    }

    private void setBtnToolTipText() {
        chartTimeTypeButton[0].setToolTipText(ResManager.getText("ChartPanel.1.min"));
        chartTimeTypeButton[1].setToolTipText(ResManager.getText("ChartPanel.5.min"));
        chartTimeTypeButton[2].setToolTipText(ResManager.getText("ChartPanel.15.min"));
        chartTimeTypeButton[3].setToolTipText(ResManager.getText("ChartPanel.30.min"));
        chartTimeTypeButton[4].setToolTipText(ResManager.getText("ChartPanel.Hourly"));
        chartTimeTypeButton[5].setToolTipText(ResManager.getText("ChartPanel.Daily"));
        chartTimeTypeButton[6].setToolTipText(ResManager.getText("ChartPanel.Weekly"));
        chartTimeTypeButton[7].setToolTipText(ResManager.getText("ChartPanel.Monthly"));

        chartShapeTypeButton[0].setToolTipText(ResManager.getText("ChartPanel.Candlesticks"));
        chartShapeTypeButton[1].setToolTipText(ResManager.getText("ChartPanel.Bar"));
        chartShapeTypeButton[2].setToolTipText(ResManager.getText("ChartPanel.Line"));
        chartShapeTypeButton[3].setToolTipText(ResManager.getText("ChartPanel.Area"));

        chartLineButton[0].setToolTipText(ResManager.getText("ChartPanel.Grid.Lines"));
        chartLineButton[1].setToolTipText(ResManager.getText("ChartPanel.Horizontal.Lines"));
        chartLineButton[2].setToolTipText(ResManager.getText("ChartPanel.Vertical.Lines"));

        handButtom.setToolTipText(ResManager.getText("ChartPanel.Hand"));
        recordSelectorButton.setToolTipText(ResManager.getText("ChartPanel.Record"));
        valueCursorButtom.setToolTipText(ResManager.getText("ChartPanel.Cursor"));
        zoomInButton.setToolTipText(ResManager.getText("ChartPanel.Zoom.In"));
        zoomOutButton.setToolTipText(ResManager.getText("ChartPanel.Zoom.Out"));
        zoomInDraggedButton.setToolTipText(ResManager.getText("ChartPanel.Zoom.Box"));
        printButton.setToolTipText(ResManager.getText("ChartPanel.Print"));
    }

    public void destory() {
        this.combinedChartPanel = null;
        tiButton = null;
        this.setupButton = null;
    }

    public void setFont() {
        setupButton.setBaseFont(ResManager.getFont("ChartScreen.buttonTipFont"));
        tiButton.setBaseFont(ResManager.getFont("ChartScreen.buttonTipFont"));
        drawToolPanel.setFont();
        setupButton.setFocusable(false);
    }

    public void setColor() {
        this.setBackground(new Color(200, 220, 250));
        drawToolPanel.setColor();
    }

    public void layoutInputComboBox(TVInputTextPanel... textPanel) {
        if (textPanel.length == 1) {
            this.tableLayout.setColumn(0, 65 / 930d);
            this.add(textPanel[0], "0,1");
        } else if (textPanel.length == 2) {
            this.tableLayout.setColumn(0, 130 / 930d);
            this.tableLayout.setColumn(14, 0); // hidden the ti button
            JPanel panel = new JPanel();
            panel.setOpaque(false);
            panel.setLayout(new TableLayout(new double[][] { { 0.5, TableLayout.FILL }, { TableLayout.FILL } }));
            panel.add(textPanel[0], "0,0");
            panel.add(textPanel[1], "1,0");
            this.add(panel, "0,1");
        }
    }

    public void changeChartGridLine(String chartGridLines, boolean isSelected) {
        combinedChartPanel.changeChartGridLine(chartGridLines, isSelected);
        opActionSupport.getFireSupport().changeChartGridLine(chartGridLines, isSelected);
    }

    public void changeChartShapeType(String shapeType) {
        chartHeaderPanel.changeChartShapeType(shapeType);
        opActionSupport.getFireSupport().changeChartShapeType(shapeType);
    }

    public void changeChartTimeType(String timetype, String timeTitleKey) {
	    if(this.tvShortcutToolPanel != null) {
    		this.tvShortcutToolPanel.changeChartTimeType(timetype);
		}
		
        chartHeaderPanel.changeChartTimeType(timetype);
        chartHeaderPanel.setChartTimeTypeTitle(timeTitleKey);
        opActionSupport.getFireSupport().changeChartTimeType(timetype, timeTitleKey);
        this.isManualChangeTimeType = true;
    }

    public void changeMouseOperationType(int type) {
        chartHeaderPanel.changeMouseOperationType(type);
        opActionSupport.getFireSupport().changeMouseOperationType(type);
    }

    public void zoomChart(double zoomRange) {
        chartHeaderPanel.zoomChart(zoomRange);
        opActionSupport.getFireSupport().zoomChart(zoomRange);
    }

    public void checkedHandBox() {
        if (!this.handButtom.isSelected()) {
            this.handButtom.setSelected(true);
        }
    }
}
