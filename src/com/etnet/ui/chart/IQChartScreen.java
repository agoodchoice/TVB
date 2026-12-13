package com.etnet.ui.chart;

import java.awt.AWTEvent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicButtonUI;

import org.jfree.chart.axis.AxisSpace;
import org.jfree.data.xy.OHLCDataset;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.commandcontroller.CommandController;
import com.etnet.network.Sender;
import com.etnet.network.http.HTTPConnectController.ReqTypeOfChart;
import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.FieldStruct;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartMainMap;
import com.etnet.storage.struct.fieldstruct.chartstruct.ChartTIMap;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.compare.IQCompareChartController.ChartModel;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.chart.resource.Resource;
import com.etnet.ui.chart.resource.SystemProperty;
import com.etnet.ui.chart.resource.DataModel.ETChartPanelConfig;
import com.etnet.ui.chart.test.MainJFrame;
import com.etnet.ui.comm.FunctionView;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.Resizable;
import com.etnet.ui.componets.ScalePanel;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.FutureUtilities;

public class IQChartScreen extends Screen implements ActionListener {
    public static final int VIEW_TYPE_NORMAL = 0;
    public static final int VIEW_TYPE_CHART_QUOTE = 1;
    public static final int VIEW_TYPE_HALF_VERTICAL = 2;
    public static final int VIEW_TYPE_HALF_HORIZONTAL = 3;
    public static final int VIEW_TYPE_QUARTER = 4;

    StockInfoPanel stockInfoPanel1 = new StockInfoPanel(this);
    StockInfoPanel stockInfoPanel2 = new StockInfoPanel(this);
    StockInfoPanel stockInfoPanel3 = new StockInfoPanel(this);
    StockInfoPanel currenstockInfoPanel = new StockInfoPanel(this);
    TVBHeaderPanel TVBHeaderPanel;
    JPanel TVBPanel = new ScalePanel();

    private static final long serialVersionUID = 1L;
    public String defaultFid = "I100";
    public boolean bReceiveHttp = false;

    // MainWindow parent;
    // String field = "I100";
    // String currentCode = "";
    // List<String> AddTiList = new ArrayList<String>(4);
    // List<String> MainTiList = new ArrayList<String>(3);
    private int chartCodetype = 0;
    public int FutureMonth = 0;
    private int ViewType;

    public Set<String> fieldSet = new HashSet<String>();
    // public Set<String> codeSet = new HashSet<String>();
    public Map<String, Map<String, Integer>> codeToField = new HashMap<String, Map<String, Integer>>();
    public Map<String, Map<String, Integer>> codeToRealyField = new HashMap<String, Map<String, Integer>>();
    public List<String> TiParaList = new ArrayList<String>();
    long lUpdateNum = 0;
    public static IQStorageController iqStorageController = null;
    double autoResizeRatio = IQController.monitorRatio;

    public void setBackgroundLogoImage() {
    	if(curChartPane != null) {
    		curChartPane.setBackgroundLogoImage();
    	}
    }
    
    public static void setIQStorageController(IQStorageController iqStorageController1) {
        iqStorageController = iqStorageController1;
    }

    /**
     * This method is only for construct popup chart screen
     * 
     * @param ID
     */
    public IQChartScreen(Integer ID) {
        this(ID, VIEW_TYPE_NORMAL);
        keyinit();
        setDefaultFid("I100", ETChartPanel.TYPE_DAILY);
        // codeSet.add("5");

        // AddTiList.add("Will");
        // AddTiList.add("Sar");
        // AddTiList.add("Sma");
        // if (curChartPane != null) {
        // // curChartPane.SetTi("0", "Will");
        // curChartPane.SetTi("1", "Will");
        // curChartPane.SetTi("2", "Sar");
        // curChartPane.SetTi("3", "Sma");
        // curChartPane.SetTi("4", "Will");
        // }

    }

    public IQChartScreen(int ID, int viewType) {
        setViewType(viewType);
        initGui();
        moreInit();
        setColor();
        setFont();
        setText();
        instanceList.add(this);
    }

    public static IQChartScreen createView(int viewType) {
        return new IQChartScreen(-1, viewType);
    }

    public void setDefaultFid(String fid, String chartType) {
        this.defaultFid = fid;
        if (chartPane1 != null) {
            chartPane1.fieldSet.clear();
            chartPane1.fieldSet.add(defaultFid);
            chartPane1.setField(defaultFid);
        }
        if (chartPane2 != null) {
            chartPane2.fieldSet.clear();
            chartPane2.fieldSet.add(defaultFid);
            chartPane2.setField(defaultFid);
        }
        if (chartPane3 != null) {
            chartPane3.fieldSet.clear();
            chartPane3.fieldSet.add(defaultFid);
            chartPane3.setField(defaultFid);
        }
        curChartPane.setChartType(chartType);
        fieldSet.clear();
        fieldSet.add(defaultFid);
    }

    public static void setAllInstanceModel(DataModel model) {
        for (int i = 0; i < instanceList.size(); i++) {
            instanceList.get(i).setModel(model);
        }
    }

    static ArrayList<IQChartScreen> instanceList = new ArrayList<IQChartScreen>();

    public void destroy() {
        int thisInstanceIndex = instanceList.indexOf(this);
        if (thisInstanceIndex != -1) {
            instanceList.remove(this);
        }
        stockInfoPanel1.destory();
        stockInfoPanel2.destory();
        stockInfoPanel3.destory();
        currenstockInfoPanel.destory();
        this.curChartPane.destory();
    }

    private void moreInit() {
        if (model == null) {
            model = loadConfig();
        }

        this.setModel((DataModel) model);
    }

    private DataModel loadConfig() {
        DataModel defaultModel = SystemProperty.getDefaultModel();
        DataModel result = Resource.getConfigFromCookie(defaultModel);
        return result;
    }

    private void keyinit() {
        AWTEventListener l = new AWTEventListener() {
            public void eventDispatched(AWTEvent event) {
                if (event instanceof MouseEvent) {
                    if (event.getID() != MouseEvent.MOUSE_PRESSED) {
                        return;
                    }
                    // handle mouse click code search table
                    if (event.getSource() instanceof IQTable) {
                        return;
                    }
                    if (frame.isActive()
                            && !isTVBModel
                            && (curChartPane.getCompareChartController() == null || curChartPane
                                    .getCompareChartController().isThisModel(ChartModel.NORMAL))) {
                        if (curChartPane.isShouldDefaultFocus((MouseEvent) event)
                                && !currenstockInfoPanel.isOnInputComponent(((MouseEvent) event).getX(),
                                                                            ((MouseEvent) event).getY())) {
                            setFocus();
                        }
                    }
                }
            }
        };
        Toolkit tk = Toolkit.getDefaultToolkit();
        tk.addAWTEventListener(l, AWTEvent.MOUSE_EVENT_MASK);
        // AWTEventListener l = new AWTEventListener() {
        //
        // public void eventDispatched(AWTEvent event) {
        // if (event instanceof MouseEvent) {
        // if (event.getID() != MouseEvent.MOUSE_PRESSED) {
        // return;
        // }
        // if (event.getSource() instanceof Component) {
        // Component comp = (Component) event.getSource();
        // do {
        // if (comp == IQChartScreen.this.mainPane || comp == IQChartScreen.this.bottomPane) {
        // if (frame != null) {
        // frame.setFocusable(true);
        // frame.requestFocusInWindow();
        // }
        // return;
        // }
        // comp = comp.getParent();
        // } while (comp != null);
        // }
        // }
        // if (event instanceof KeyEvent) {
        // if (event.getID() != KeyEvent.KEY_PRESSED) {
        // return;
        // }
        // if (frame.isFocused() && event.getSource() == frame) {
        // if (curChartPane != null) {
        // curChartPane.keyPressed((KeyEvent) event);
        // return;
        // }
        // }
        // }
        // }
        //
        // };
        // Toolkit tk = Toolkit.getDefaultToolkit();
        // tk.addAWTEventListener(l, AWTEvent.KEY_EVENT_MASK);
        // tk.addAWTEventListener(l, AWTEvent.MOUSE_EVENT_MASK);

    }

    public ETChartPanel getRelatedETChartPanelByStockInfoPanel(StockInfoPanel stockInfoPanel) {
        if (stockInfoPanel == this.stockInfoPanel1) {
            return this.chartPane1;
        } else if (stockInfoPanel == this.stockInfoPanel2) {
            return this.chartPane2;
        } else if (stockInfoPanel == this.stockInfoPanel3) {
            return this.chartPane3;
        }
        return null;
    }

    public void processPostKeyEvent(KeyEvent e) {
        if (e.getID() != KeyEvent.KEY_PRESSED) {
            return;
        }
        if (e.getKeyCode() == KeyEvent.VK_DIVIDE) {
            keyPressed(e);
            return;
        }
        if (curChartPane != null) {
            curChartPane.keyPressed((KeyEvent) e);
            return;
        }
    }

    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_DIVIDE) {
            AbstractButton btn = null;
            if (curChartPane == chartPane1) {
                btn = btnChart2;
            } else if (curChartPane == chartPane2) {
                btn = btnChart3;
            } else if (curChartPane == chartPane3) {
                btn = btnChart1;
            }
            if (btn != null) {
                btn.doClick();
            }
        }
    }

    public void keyPressed(int keyCode) {
        if (curChartPane != null) {
            curChartPane.keyPressed(keyCode);
            return;
        }
    }

    private void initGui() {
        // to avoid multiquote memory overflow
        if (AccessRightController.getInstance().isTVB_Mode() && isViewType(VIEW_TYPE_NORMAL)) {
            initTVBGUI();
        }
        initChartPane();
        JPanel chartToolPane = this.createChartEditToolPane();
        JPanel dummyPane = new JPanel();
        dummyPane.setOpaque(false);

        TableLayout bottomPaneLayout = null;
//        System.err.println("autoResizeRatio="+autoResizeRatio);
        //System.err.println("TableLayout.ratio="+TableLayout.ratio);
        if (autoResizeRatio > 1) {
            int yAxisWidth = Util.getFontWidth(new Font("Arial", Font.PLAIN, 11)); 
            //System.err.println("yAxisWidth="+yAxisWidth);
            //System.err.println("yAxisWidth*6*autoResizeRatio="+(yAxisWidth*6*autoResizeRatio));  //to calc 50000M display width
            if (isViewType(VIEW_TYPE_HALF_VERTICAL)) {
                bottomPaneLayout = new TableLayout(new double[][] {
                        { 12 / 740d, 126 / 740d, 8 / 740d, 171 / 740d, TableLayout.FILL, 360 / 740d, yAxisWidth*4*autoResizeRatio },
                        { 18d / 25, 7d / 25 } });
            } else if (isViewType(VIEW_TYPE_CHART_QUOTE)) {
                bottomPaneLayout = new TableLayout(new double[][] {
                        { 12 / 740d, 126 / 740d, 8 / 740d, 171 / 740d, TableLayout.FILL, 360 / 740d, yAxisWidth*4*autoResizeRatio },
                        { 18d / 25, 7d / 25 } });
            } else {
                bottomPaneLayout = new TableLayout(new double[][] {
                        { 12 / 740d, 126 / 740d, 8 / 740d, 171 / 740d, TableLayout.FILL, 360 / 740d, yAxisWidth*6*autoResizeRatio },
                        { 18d / 25, 7d / 25 } });
            }
            
        } else {
            bottomPaneLayout = new TableLayout(new double[][] {
                  { 12 / 740d, 126 / 740d, 8 / 740d, 171 / 740d, TableLayout.FILL, 360 / 740d, 60 },
                  { 18d / 25, 7d / 25 } });
        }

        bottomPane.setLayout(bottomPaneLayout);
        bottomPane.add(chartToolPane, "1, 0");
        if (enableMultiTabbed) {
            dummyPane.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.gray));
            bottomPaneLayout.setColumn(3, 171 / 740d);
            JPanel tabbedBarPane = createTabbedBarPane();
            tabbedBarPane.setOpaque(false);
            bottomPane.add(tabbedBarPane, "3, 0, 3, 1");
        } else {
            if (isViewType(VIEW_TYPE_HALF_VERTICAL)) {
                bottomPaneLayout.setColumn(0, 12 / 380d);
                bottomPaneLayout.setColumn(1, 126 / 380d);
                bottomPaneLayout.setColumn(2, 0);
                bottomPaneLayout.setColumn(3, 0);
                bottomPaneLayout.setColumn(5, 190 / 380d);
            } else if (isViewType(VIEW_TYPE_CHART_QUOTE)) {
                bottomPaneLayout.setColumn(0, 12 / 590d);
                bottomPaneLayout.setColumn(1, 126 / 590d);
                bottomPaneLayout.setColumn(2, 0);
                bottomPaneLayout.setColumn(3, 0);
                bottomPaneLayout.setColumn(5, 300 / 590d);
            }
        }
        bottomPane.add(dummyPane, "4, 0");
        bottomPane.add(curChartPane.getScrollBar(), "5, 0");
        bottomPane.setOpaque(false);
        
        mainPane.setBackground(null);

        TableLayout contentPaneLayout = new TableLayout(new double[][] { { TableLayout.FILL },
                { 0, TableLayout.FILL, 25d / 600 } });
        if (isViewType(VIEW_TYPE_NORMAL)) {
            contentPane = new ScalePanel();
        } else {
            contentPane = new JPanel();
        }
        contentPane.setLayout(contentPaneLayout);
        if (enableTopInput) {
            contentPaneLayout.setRow(0, 30d / 600);
            currenstockInfoPanel = stockInfoPanel1;
            contentPane.add(currenstockInfoPanel, "0, 0");
        }
        contentPane.add(mainPane, "0, 1");
        if (enableBottom) {
            contentPane.add(bottomPane, "0, 2");
        }
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(contentPane, "0, 0");
    }

    private void initTVBGUI() {
        TVBHeaderPanel = new TVBHeaderPanel(this);
        TVBPanel.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { 0.15, TableLayout.FILL } }));
        TVBPanel.add(this.TVBHeaderPanel, "0,0");
    }

    JPanel bottomPane = new JPanel();
    private JPanel mainPane = new JPanel();
    private JPanel contentPane;

    private JPanel initChartPane() {
        mainPane.setLayout(new TableLayout(new double[][] { { 0, TableLayout.FILL, 0 }, { 0, TableLayout.FILL, 0 } }));
        chartPane1 = new ETChartPanel("", this, null);
        chartPane1.setVisible(true);
        if (enableMultiTabbed) {
            chartPane2 = new ETChartPanel("", this, null);
            chartPane3 = new ETChartPanel("", this, null);
            chartPane2.setVisible(false);
            chartPane3.setVisible(false);
        }
        curChartPane = chartPane1;
        mainPane.add(curChartPane, "1, 1");
        return null;
    }

    private ETChartPanel chartPane1;
    private ETChartPanel chartPane2;
    private ETChartPanel chartPane3;
    private ETChartPanel curChartPane;

    JToggleButton buttonPointer;

    JToggleButton buttonTextbox;

    JToggleButton buttonDrawLine;

    JToggleButton buttonTrendLine;

    JToggleButton buttonParallelLine;

    JToggleButton buttonDeleteLast;

    JToggleButton buttonClearAll;

    public JPanel createChartEditToolPane() {
        buttonPointer = createToggleIconButton("resource/images/chart/edit_point_off.gif",
                                               "resource/images/chart/edit_point_on.gif", "Pointer", "EDIT_POINTER",
                                               this);

        buttonTextbox = createToggleIconButton("resource/images/chart/edit_text_off.gif",
                                               "resource/images/chart/edit_text_on.gif", "Textbox", "EDIT_TEXTBOX",
                                               this);

        buttonDrawLine = createToggleIconButton("resource/images/chart/edit_line_off.gif",
                                                "resource/images/chart/edit_line_on.gif", "Draw Line",
                                                "EDIT_DRAW_LINE", this);

        buttonTrendLine = createToggleIconButton("resource/images/chart/edit_trend_off.gif",
                                                 "resource/images/chart/edit_trend_on.gif", "Trend Line",
                                                 "EDIT_TREND_LINE", this);

        buttonParallelLine = createToggleIconButton("resource/images/chart/edit_prl_off.gif",
                                                    "resource/images/chart/edit_prl_on.gif", "Parallel Line",
                                                    "EDIT_PARALLE_LINE", this);

        buttonDeleteLast = createToggleIconButton("resource/images/chart/edit_del_off.gif",
                                                  "resource/images/chart/edit_del_on.gif", "Clear", "EDIT_DELETE_LAST",
                                                  this);

        buttonClearAll = createToggleIconButton("resource/images/chart/edit_clear_off.gif",
                                                "resource/images/chart/edit_clear_on.gif", "Clear All",
                                                "EDIT_CLEAR_ALL", this);

        // ButtonGroup editBtnGroup = new ButtonGroup();
        editBtnGroup.add(buttonPointer);
        editBtnGroup.add(buttonTextbox);
        editBtnGroup.add(buttonDrawLine);
        editBtnGroup.add(buttonTrendLine);
        editBtnGroup.add(buttonParallelLine);
        editBtnGroup.add(buttonDeleteLast);
        editBtnGroup.add(buttonClearAll);

        double width = 1d / 7;
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new TableLayout(new double[][] { { width, width, width, width, width, width, width },
                { TableLayout.FILL } }));
        buttonPanel.add(buttonPointer, "0, 0");
        buttonPanel.add(buttonTextbox, "1, 0");
        buttonPanel.add(buttonDrawLine, "2, 0");
        buttonPanel.add(buttonParallelLine, "3, 0");
        buttonPanel.add(buttonTrendLine, "4, 0");
        buttonPanel.add(buttonDeleteLast, "5, 0");
        buttonPanel.add(buttonClearAll, "6, 0");

        return buttonPanel;
    }

    List<AbstractButton> editBtnGroup = new ArrayList<AbstractButton>();

    ShapeButton btnChart1 = new ShapeButton();
    ShapeButton btnChart2 = new ShapeButton();
    ShapeButton btnChart3 = new ShapeButton();

    private JPanel createTabbedBarPane() {
        JPanel tabbedBarPane = new JPanel();
        btnChart1.setActionCommand("TABBED_1");
        btnChart2.setActionCommand("TABBED_2");
        btnChart3.setActionCommand("TABBED_3");

        btnChart1.addActionListener(this);
        btnChart2.addActionListener(this);
        btnChart3.addActionListener(this);

        btnChart1.setFocusable(false);
        btnChart2.setFocusable(false);
        btnChart3.setFocusable(false);

        ButtonGroup bg = new ButtonGroup();
        bg.add(btnChart1);
        bg.add(btnChart2);
        bg.add(btnChart3);
        btnChart1.setSelected(true);

        double width = 1d / 3;
        double[][] size = new double[][] { { width, TableLayout.FILL, width }, { 3 / 4d, 1 / 4d } };
        tabbedBarPane.setLayout(new TableLayout(size));
        tabbedBarPane.add(btnChart1, "0, 0");
        tabbedBarPane.add(btnChart2, "1, 0");
        tabbedBarPane.add(btnChart3, "2, 0");
        return tabbedBarPane;
    }

    private static final Insets zeroMargins = new Insets(0, 0, 0, 0);

    private JToggleButton createToggleIconButton(String normalIconPath, String selectedIconPath, String tooltip,
            String command, ActionListener l) {
        JToggleButton button = new JToggleButton(new ImageIcon(getClass().getClassLoader().getResource(normalIconPath)));
        button.setUI(new ScaleIconButtonUI());
        if (selectedIconPath != null) {
            button.setSelectedIcon(new ImageIcon(getClass().getClassLoader().getResource(selectedIconPath)));
        }
        if (command != null) {
            button.setActionCommand(command);
        }
        if (tooltip != null) {
            button.setToolTipText(tooltip);
        }
        if (l != null) {
            button.addActionListener(l);
        }
        button.setMargin(zeroMargins);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setFocusable(false);
        return button;
    }

    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();
        if ("EDIT_POINTER".equals(command)) {
            if (((AbstractButton) e.getSource()).isSelected()) {
                setEditButtonSelected(0);
                curChartPane.setCurrentOperate(ETChartPanel.EDIT_POINT_SELECTED);
            } else {
                curChartPane.setCurrentOperate(ETChartPanel.DEFAULT_STATE);
            }
            return;
        } else if ("EDIT_TEXTBOX".equals(command)) {
            if (((AbstractButton) e.getSource()).isSelected()) {
                setEditButtonSelected(1);
                curChartPane.setCurrentOperate(ETChartPanel.EDIT_TEXTBOX_SELECTED);
            } else {
                curChartPane.setCurrentOperate(ETChartPanel.DEFAULT_STATE);
            }
            return;
        } else if ("EDIT_DRAW_LINE".equals(command)) {
            if (((AbstractButton) e.getSource()).isSelected()) {
                setEditButtonSelected(2);
                curChartPane.setCurrentOperate(ETChartPanel.EDIT_DRAW_LINE_SELECTED);
            } else {
                curChartPane.setCurrentOperate(ETChartPanel.DEFAULT_STATE);
            }
            return;
        } else if ("EDIT_TREND_LINE".equals(command)) {
            if (((AbstractButton) e.getSource()).isSelected()) {
                setEditButtonSelected(3);
                curChartPane.setCurrentOperate(ETChartPanel.EDIT_TREND_LINE_SELECTED);
            } else {
                curChartPane.setCurrentOperate(ETChartPanel.DEFAULT_STATE);
            }
            return;
        } else if ("EDIT_PARALLE_LINE".equals(command)) {
            if (((AbstractButton) e.getSource()).isSelected()) {
                setEditButtonSelected(4);
                curChartPane.setCurrentOperate(ETChartPanel.EDIT_PARALLEL_LINE_SELECTED);
            } else {
                curChartPane.setCurrentOperate(ETChartPanel.DEFAULT_STATE);
            }
            return;
        } else if ("EDIT_DELETE_LAST".equals(command)) {
            if (((AbstractButton) e.getSource()).isSelected()) {
                setEditButtonSelected(5);
                curChartPane.setCurrentOperate(ETChartPanel.EDIT_DELETE_LAST_SELECTED);
            } else {
                curChartPane.setCurrentOperate(ETChartPanel.DEFAULT_STATE);
            }
            return;
        } else if ("EDIT_CLEAR_ALL".equals(command)) {
            if (((AbstractButton) e.getSource()).isSelected()) {
                int i = getEditButtonSelected();
                this.editBtnGroup.get(i).setSelected(false);
                setEditButtonSelected(6);
                curChartPane.clearAnnotations();
                this.editBtnGroup.get(i).setSelected(true);
                ((AbstractButton) e.getSource()).setSelected(false);
            }
            return;
        } else if ("TABBED_1".equals(command)) {
            if (curChartPane != chartPane1) {

                currenstockInfoPanel.setVisible(false);
                currenstockInfoPanel = stockInfoPanel1;
                currenstockInfoPanel.setVisible(true);
                contentPane.add(currenstockInfoPanel, "0, 0");
                currenstockInfoPanel.setText();
                currenstockInfoPanel.requestFocusForInput();

                curChartPane.setVisible(false);
                curChartPane.getScrollBar().setVisible(false);
                curChartPane = chartPane1;
                curChartPane.setVisible(true);
                curChartPane.getScrollBar().setVisible(true);
                mainPane.add(curChartPane, "1, 1");
                bottomPane.add(curChartPane.getScrollBar(), "5, 0");
                if (curChartPane.isChartEditable()) {
                    setEditButtonEnable(true);
                    if (curChartPane.isOperate(ETChartPanel.EDIT_POINT_SELECTED)) {
                        setEditButtonSelected(0);
                    } else if (curChartPane.isOperate(ETChartPanel.EDIT_TEXTBOX_SELECTED)) {
                        setEditButtonSelected(1);
                    } else if (curChartPane.isOperate(ETChartPanel.EDIT_DRAW_LINE_SELECTED)) {
                        setEditButtonSelected(2);
                    } else if (curChartPane.isOperate(ETChartPanel.EDIT_TREND_LINE_SELECTED)) {
                        setEditButtonSelected(3);
                    } else if (curChartPane.isOperate(ETChartPanel.EDIT_PARALLEL_LINE_SELECTED)) {
                        setEditButtonSelected(4);
                    } else if (curChartPane.isOperate(ETChartPanel.EDIT_DELETE_LAST_SELECTED)) {
                        setEditButtonSelected(5);
                    } else {
                        setEditButtonSelected(-1);
                    }
                } else {
                    setEditButtonEnable(false);
                }
            }
            return;
        } else if ("TABBED_2".equals(command)) {
            if (curChartPane != chartPane2) {
                currenstockInfoPanel.setVisible(false);
                currenstockInfoPanel = stockInfoPanel2;
                currenstockInfoPanel.setVisible(true);
                contentPane.add(currenstockInfoPanel, "0, 0");
                currenstockInfoPanel.setText();
                currenstockInfoPanel.requestFocusForInput();

                curChartPane.setVisible(false);
                curChartPane.getScrollBar().setVisible(false);
                curChartPane = chartPane2;
                curChartPane.setVisible(true);
                curChartPane.getScrollBar().setVisible(true);
                mainPane.add(curChartPane, "1, 1");
                bottomPane.add(curChartPane.getScrollBar(), "5, 0");
                if (curChartPane.isChartEditable()) {
                    setEditButtonEnable(true);
                    if (curChartPane.isOperate(ETChartPanel.EDIT_POINT_SELECTED)) {
                        setEditButtonSelected(0);
                    } else if (curChartPane.isOperate(ETChartPanel.EDIT_TEXTBOX_SELECTED)) {
                        setEditButtonSelected(1);
                    } else if (curChartPane.isOperate(ETChartPanel.EDIT_DRAW_LINE_SELECTED)) {
                        setEditButtonSelected(2);
                    } else if (curChartPane.isOperate(ETChartPanel.EDIT_TREND_LINE_SELECTED)) {
                        setEditButtonSelected(3);
                    } else if (curChartPane.isOperate(ETChartPanel.EDIT_PARALLEL_LINE_SELECTED)) {
                        setEditButtonSelected(4);
                    } else if (curChartPane.isOperate(ETChartPanel.EDIT_DELETE_LAST_SELECTED)) {
                        setEditButtonSelected(5);
                    } else {
                        setEditButtonSelected(-1);
                    }
                } else {
                    setEditButtonEnable(false);
                }

            }
            return;
        } else if ("TABBED_3".equals(command)) {
            if (curChartPane != chartPane3) {
                currenstockInfoPanel.setVisible(false);
                currenstockInfoPanel = stockInfoPanel3;
                currenstockInfoPanel.setVisible(true);
                contentPane.add(currenstockInfoPanel, "0, 0");
                currenstockInfoPanel.setText();
                currenstockInfoPanel.requestFocusForInput();

                curChartPane.setVisible(false);
                curChartPane.getScrollBar().setVisible(false);
                curChartPane = chartPane3;
                curChartPane.setVisible(true);
                curChartPane.getScrollBar().setVisible(true);
                mainPane.add(curChartPane, "1, 1");
                bottomPane.add(curChartPane.getScrollBar(), "5, 0");
                if (curChartPane.isChartEditable()) {
                    setEditButtonEnable(true);
                    if (curChartPane.isOperate(ETChartPanel.EDIT_POINT_SELECTED)) {
                        setEditButtonSelected(0);
                    } else if (curChartPane.isOperate(ETChartPanel.EDIT_TEXTBOX_SELECTED)) {
                        setEditButtonSelected(1);
                    } else if (curChartPane.isOperate(ETChartPanel.EDIT_DRAW_LINE_SELECTED)) {
                        setEditButtonSelected(2);
                    } else if (curChartPane.isOperate(ETChartPanel.EDIT_TREND_LINE_SELECTED)) {
                        setEditButtonSelected(3);
                    } else if (curChartPane.isOperate(ETChartPanel.EDIT_PARALLEL_LINE_SELECTED)) {
                        setEditButtonSelected(4);
                    } else if (curChartPane.isOperate(ETChartPanel.EDIT_DELETE_LAST_SELECTED)) {
                        setEditButtonSelected(5);
                    } else {
                        setEditButtonSelected(-1);
                    }
                } else {
                    setEditButtonEnable(false);
                }
            }
            return;
        }

    }

    public void setEditButtonEnable(boolean b) {
        for (int i = 0; i < this.editBtnGroup.size(); i++) {
            this.editBtnGroup.get(i).setEnabled(b);
        }
        setEditButtonSelected(-1);
    }

    private void setEditButtonSelected(int index) {
        for (int i = 0; i < this.editBtnGroup.size(); i++) {
            if (i == index) {
                this.editBtnGroup.get(i).setSelected(true);
            } else {
                this.editBtnGroup.get(i).setSelected(false);
            }
        }
    }

    private int getEditButtonSelected() {
        for (int i = 0; i < this.editBtnGroup.size(); i++) {
            if (this.editBtnGroup.get(i).isSelected()) {
                return i;
            }
        }
        return -1;
    }

    MainJFrame setupFrame;

    public void popupSetupPanel() {
        if (isViewType(VIEW_TYPE_NORMAL)) {
            // init default chart in setup is current panel
            if (curChartPane == chartPane1) {
                ((DataModel) model).setGchart(0);
            } else if (curChartPane == chartPane2) {
                ((DataModel) model).setGchart(1);
            } else {
                ((DataModel) model).setGchart(2);
            }
            ((DataModel) model).setChartPanelConfig1(chartPane1.getChartConfig());
            ((DataModel) model).setChartPanelConfig2(chartPane2.getChartConfig());
            ((DataModel) model).setChartPanelConfig3(chartPane3.getChartConfig());
        } else if (isViewType(VIEW_TYPE_CHART_QUOTE) || isViewType(VIEW_TYPE_HALF_VERTICAL)) {
            ((DataModel) model).setGchart(3);
            ((DataModel) model).setChartPanelConfig4(chartPane1.getChartConfig());
        }
        setupFrame.setSize((int)(630*autoResizeRatio), (int)(520*autoResizeRatio));
        int w = (Toolkit.getDefaultToolkit().getScreenSize().width - setupFrame.getWidth()) / 2;
        int h = (Toolkit.getDefaultToolkit().getScreenSize().height - setupFrame.getHeight()) / 2;
        setupFrame.setLocation(w, h);
        setupFrame.setModeltoPanel((DataModel) model);
        setupFrame.setParent(this);
        setupFrame.setVisible(true);
    }

    private DataModel model;

    public void setModel(DataModel timodel) {// need notice some popes are shared, other personally for chart panel
        this.model = timodel;
        if (isViewType(VIEW_TYPE_NORMAL)) {
            chartPane1.setChartConfig(timodel.getChartPanelConfig1());
            chartPane2.setChartConfig(timodel.getChartPanelConfig2());
            chartPane3.setChartConfig(timodel.getChartPanelConfig3());

            TiParaList.clear();
            chartPane1.setModel(timodel);
            chartPane2.setModel(timodel);
            chartPane3.setModel(timodel);
            TiParaList.clear();
        } else if (isViewType(VIEW_TYPE_CHART_QUOTE) || isViewType(VIEW_TYPE_HALF_VERTICAL)) {
            chartPane1.setChartConfig(timodel.getChartPanelConfig4());

            TiParaList.clear();
            chartPane1.setModel(timodel);
            TiParaList.clear();
        } else {
            chartPane1.setModel(timodel);
        }
        if (isViewType(VIEW_TYPE_QUARTER)) {
            chartPane1.setTiSelected(new ArrayList<Integer>() {
                {
                    add(1);
                    add(5);
                }
            }, new ArrayList<Integer>());
        }
        /*
         * =========================================================== setColor:
         * ==================================================
         */{
            contentPane.setBackground(model.getCurrentColorConfig().getAppBodyBGColor());
            this.TVBPanel.setBackground(model.getCurrentColorConfig().getAppBodyBGColor());

            btnChart1.selectedTextColor = btnChart2.selectedTextColor = btnChart3.selectedTextColor = model
                    .getCurrentColorConfig().getTabbedBtnSelectTextColor();
            btnChart1.setForeground(model.getCurrentColorConfig().getTabbedBtnTextColor());
            btnChart2.setForeground(model.getCurrentColorConfig().getTabbedBtnTextColor());
            btnChart3.setForeground(model.getCurrentColorConfig().getTabbedBtnTextColor());
            btnChart1.darkColor = model.getCurrentColorConfig().getTabbedBtnBG();
            btnChart2.darkColor = model.getCurrentColorConfig().getTabbedBtnBG();
            btnChart3.darkColor = model.getCurrentColorConfig().getTabbedBtnBG();
            btnChart1.repaint();
            btnChart2.repaint();
            btnChart3.repaint();

            stockInfoPanel1.setColor(model.getCurrentColorConfig().getAppHeaderBGColor());

            if (enableMultiTabbed) {
                stockInfoPanel2.setColor(model.getCurrentColorConfig().getAppHeaderBGColor());
                stockInfoPanel3.setColor(model.getCurrentColorConfig().getAppHeaderBGColor());
            }
        }// ================================================================================================
    }

    private JFrame frame;

    public void setFrame(JFrame frame) {
        super.setFrame(frame);
        // frame.setSize(800 + IQClient.H_INSET_WIDTH, 565 + IQClient.V_INSET_HEIGHT);
        // frame.setMinimumSize(new Dimension(800, 600));
        if (this.frame == null && (isViewType(VIEW_TYPE_NORMAL) || isViewType(VIEW_TYPE_CHART_QUOTE))) {
            setupFrame = new MainJFrame(frame);
            setupFrame.setFont();
        }
        this.frame = frame;

        if (isViewType(VIEW_TYPE_NORMAL)) {
            if (this.chartPane1 != null) {
                this.chartPane1.getCompareChartController().setFrame(frame);
            }
            if (this.chartPane2 != null) {
                this.chartPane2.getCompareChartController().setFrame(frame);
            }
            if (this.chartPane3 != null) {
                this.chartPane3.getCompareChartController().setFrame(frame);
            }
        }
        frame.setTitle(frameTitle);
        // frame.setFocusable(true);
        // frame.requestFocusInWindow();
    }

    public JFrame getFrame() {
        return frame;
    }

    public Integer getChartTabId() {
        if (this.curChartPane == this.chartPane1) {
            return 0;
        } else if (this.curChartPane == this.chartPane2) {
            return 1;
        } else if (this.curChartPane == this.chartPane3) {
            return 2;
        }
        return null;
    }

    public void setFocus() {
        super.setFocus();
        this.requestFocus();
        IQClient.printFocus("requestFocusInWindow in IQChartScreen. ");
        currenstockInfoPanel.requestFocusForInput();
    }

    // ===========================Method for implement screen

    public void active(String fid, String code) {

        code = Util.getDisCode(code); // Added by Rocky for SH-HK code
        AxisSpace domainSpace = new AxisSpace();
        // domainSpace.setRight(50);
        domainSpace.setRight(50 * IQController.monitorRatio);
        if(!this.isTVBModel) {
        	this.btnChart1.doClick();
        }
        if (chartPane1.getCompareChartController() != null
                && chartPane1.getCompareChartController().isThisModel(ChartModel.COMPARE)) {
            chartPane1.clearCompareChart();
        }
        if (fid != null) {
            // this.defaultFid = fid;
            if (chartPane1 != null) {
                chartPane1.fieldSet.clear();
                chartPane1.fieldSet.add(fid);
                chartPane1.setField(fid);
            }
            if (fid.equals("I100")) {
                curChartPane.setChartType(ETChartPanel.TYPE_DAILY);
                curChartPane.setTimeIntervalBtnSelected(6);
            } else {
                curChartPane.setChartType(ETChartPanel.TYPE_5_MIN);
                curChartPane.setTimeIntervalBtnSelected(2);
            }

            fieldSet.clear();
            fieldSet.add(fid);
        }
        if(!this.isTVBModel) {
        	btnChart1.doClick();
        }

        if (chartPane1.isChartMode(ETChartPanel.COMPARISON_MODE)) {
            chartPane1.setChartMode(ETChartPanel.NORMAL_MODE);
        }
        if (!code.equals(this.curChartPane.currentCode))
            this.currenstockInfoPanel.clearData();
        if (!StaticDataController.isAShareCode(code)) {
            this.currenstockInfoPanel.addCode(code);
        }
        int type = 0;
        if (isHSI(code)) {
            type = 2;
        } else if (FutureUtilities.isFutureIndexCode(code)) {
            type = 1;
        }
        curChartPane.setModel(this.model);
        if (code == curChartPane.currentCode && fid != null) {
            this.ChangeChartType(fid);
        } else {
            changeCode(code, type, 0);
        }
    }

    @Override
    public void active(String code) {
        this.active(null, code);
    }

    protected boolean isHSI(String code) {
        return "HSIS.HSI".equals(code);
    }
    
    @Override
    public void active(Map<Object, Object> linkInfoMap) {
    	// Step 01: do some clean & init between TV1 and big Chart.
        Object option = linkInfoMap.get(StaticConst.SCREENPARAM_OPTION);
        if (StaticConst.SCREENOPTION_CHART_TVMODE1 == option && !this.isTVBModel) {
			 btnChart1.doClick(0);
		     try {
		            Thread.currentThread().sleep(1000);
		         } catch(InterruptedException ie) {
		        	 
		         }
             this.inactive();
        }

        if (StaticConst.SCREENOPTION_CHART_TVMODE1 != option && this.isTVBModel) {
            this.inactive();
        }
        
        // Step 02: do the normal function as before.  
    	active2( linkInfoMap); 
    }
    
    public void active2(Map<Object, Object> linkInfoMap) {
        screenType = StaticConst.SCREEN_TYPE_CHART;
        String code = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
        if (code == null || code.equals("")) {
            if (this.curChartPane.currentCode == null || this.curChartPane.currentCode.equals(""))
                code = StaticConst.DEFAULTCODE_HK;
            else
                code = this.chartPane1.currentCode;
            // code = this.curChartPane.currentCode;
        }
        String fid = (String) linkInfoMap.get("TIME_INTERVAL");
        linkInfoMap.remove("TIME_INTERVAL");
        if (this.isTVBModel) {
        	// this.btnChart1.doClick(0);
            this.curChartPane.changeToTVBModel(false);
        }

        Object option = linkInfoMap.get(StaticConst.SCREENPARAM_OPTION);
        if (StaticConst.SCREENOPTION_CHART_TVMODE1 == option) {
            this.curChartPane.changeToTVBModel(true);
        }

        active(fid, code);

        if (FutureUtilities.isFutureIndexCode(code)) {
            // String splitCodes[] = code.split("\\.");
            // if (splitCodes.length >= 2) {
            // String realCode = splitCodes[0];
            // this.currenstockInfoPanel.linkToFutureChart(realCode);
            // }
            //this.currenstockInfoPanel.linkToFutureChart(code);

            String tempcode = code;
            int pos = code.indexOf('.');
            if (pos >= 0) {
                tempcode = code.substring(0, pos);
            }
            boolean bAhftCode = DataLoadScreen.isAHFTIndex(tempcode);
            if (bAhftCode) {
                this.curChartPane.DisableDailyGroupButtons();
            }
        }
    }

    public int getFunctionViewType() {
        return FunctionView.POPUP_SCREEN_FUNCTIONVIEW;
    }

    public void clearData() {
        // System.err.println("call iq chart screen cleardata");
        if (curChartPane.fieldSet != null && curChartPane.fieldSet.size() > 0) {
            Set<String> tempSet1 = new HashSet<String>();
            tempSet1.addAll(curChartPane.fieldSet);
            GetCodeAndFieldNum(curChartPane.currentCode, curChartPane.fieldSet, null);
            CanRemove(curChartPane.currentCode, tempSet1);
            commandController.unsubscribeChart(new Vector<String>(curChartPane.currenCodeSet), new Vector<String>(
                    tempSet1), IQChartScreen.this);
        }

        // currentCode = "";
        // curChartPane.fieldSet = new HashSet<String>();
        // fieldSet = new HashSet<String>();
        currenstockInfoPanel.clearData();
    }

    public void inactive() {
        commandController.unsubscribeChart(new Vector<String>(chartPane1.currenCodeSet), new Vector<String>(
                chartPane1.fieldSet), IQChartScreen.this);
        if (enableMultiTabbed) {
            commandController.unsubscribeChart(new Vector<String>(chartPane2.currenCodeSet), new Vector<String>(
                    chartPane2.fieldSet), IQChartScreen.this);
            commandController.unsubscribeChart(new Vector<String>(chartPane3.currenCodeSet), new Vector<String>(
                    chartPane3.fieldSet), IQChartScreen.this);
        }

        if (chartPane1.MainTiList.size() > 0)
            commandController.unsubscribeTI(chartPane1.currentCode, chartPane1.field, chartPane1.MainTiList,
                                            IQChartScreen.this);
        if (chartPane1.AddTiList.size() > 0)
            commandController.unsubscribeTI(chartPane1.currentCode, chartPane1.field, chartPane1.AddTiList,
                                            IQChartScreen.this);

        chartPane1.cleardata();

        if (enableMultiTabbed) {
            if (chartPane2.MainTiList.size() > 0)
                commandController.unsubscribeTI(chartPane2.currentCode, chartPane2.field, chartPane2.MainTiList,
                                                IQChartScreen.this);
            if (chartPane2.AddTiList.size() > 0)
                commandController.unsubscribeTI(chartPane2.currentCode, chartPane2.field, chartPane2.AddTiList,
                                                IQChartScreen.this);

            if (chartPane3.MainTiList.size() > 0)
                commandController.unsubscribeTI(chartPane3.currentCode, chartPane3.field, chartPane3.MainTiList,
                                                IQChartScreen.this);
            if (chartPane3.AddTiList.size() > 0)
                commandController.unsubscribeTI(chartPane3.currentCode, chartPane3.field, chartPane3.AddTiList,
                                                IQChartScreen.this);
            chartPane2.cleardata();
            chartPane3.cleardata();
        }

        stockInfoPanel1.clearData();
        stockInfoPanel2.clearData();
        stockInfoPanel3.clearData();

        stockInfoPanel1.currenCodeSet.clear();
        stockInfoPanel2.currenCodeSet.clear();
        stockInfoPanel3.currenCodeSet.clear();

        stockInfoPanel1.codeToInfo.clear();
        stockInfoPanel2.codeToInfo.clear();
        stockInfoPanel3.codeToInfo.clear();

        // chartPane1 = new ETChartPanel("", this, null);
        // chartPane2 = new ETChartPanel("", this, null);
        // chartPane3 = new ETChartPanel("", this, null);
        // curChartPane=new ETChartPanel("", this, null);
        //        
        // stockInfoPanel1 = new StockInfoPanel(this);
        // stockInfoPanel2 = new StockInfoPanel(this);
        // stockInfoPanel3 = new StockInfoPanel(this);

        this.fieldSet.clear();
        this.codeToField.clear();
        this.codeToFieldPanelMap.clear();
        this.codeToRealyField.clear();

        chartPane1.fieldSet.clear();
        chartPane1.currenCodeSet.clear();
        chartPane1.fieldSet.add(defaultFid);

        if (enableMultiTabbed) {
            chartPane2.fieldSet.clear();
            chartPane3.fieldSet.clear();
            chartPane2.currenCodeSet.clear();
            chartPane3.currenCodeSet.clear();
            chartPane2.fieldSet.add(defaultFid);
            chartPane3.fieldSet.add(defaultFid);
        }
        //        
        //        
        fieldSet.add(defaultFid);
        chartPane1.field = defaultFid;
        chartPane1.currentCode = "";
        chartPane1.setChartType(chartPane1.TYPE_DAILY);
        // chartPane1.setCurrentOperate(ETChartPanel.DEFAULT_STATE);
        chartPane1.setTimeIntervalBtnSelected(6);
        if (enableMultiTabbed) {
            chartPane2.field = defaultFid;
            chartPane3.field = defaultFid;
            chartPane2.currentCode = "";
            chartPane3.currentCode = "";
            //        
            chartPane2.setChartType(chartPane2.TYPE_DAILY);
            chartPane3.setChartType(chartPane3.TYPE_DAILY);
            // chartPane2.setCurrentOperate(ETChartPanel.DEFAULT_STATE);
            // chartPane3.setCurrentOperate(ETChartPanel.DEFAULT_STATE);
            chartPane2.setTimeIntervalBtnSelected(6);
            chartPane3.setTimeIntervalBtnSelected(6);
        }

        setEditButtonSelected(-1);
        // ChangeChartType("I100");

        // curChartPane=chartPane1;
        // currenstockInfoPanel=stockInfoPanel1;

        // currentCode = "";
        // curChartPane.fieldSet = new HashSet<String>();
        // fieldSet = new HashSet<String>();
        // currenstockInfoPanel.clearData();
        if (this.isTVBModel) {
            this.curChartPane.changeToTVBModel(false);
        }
        chartPane1.clearCompareChart();
        if (chartPane2 != null) {
            chartPane2.clearCompareChart();
        }
        if (chartPane3 != null) {
            chartPane3.clearCompareChart();
        }
    }

    public void setColor() {
        // contentPane.setBackground(ResManager.getColor("ChartScreen.Common.Background"));
        //        
        // btnChart1.selectedTextColor = ResManager.getColor("ChartScreen.Normal.TabbedBtnSelectedTextColor");
        // btnChart2.selectedTextColor = ResManager.getColor("ChartScreen.Normal.TabbedBtnSelectedTextColor");
        // btnChart3.selectedTextColor = ResManager.getColor("ChartScreen.Normal.TabbedBtnSelectedTextColor");
        // btnChart1.setForeground(ResManager.getColor("ChartScreen.Normal.TabbedBtnTextColor"));
        // btnChart2.setForeground(ResManager.getColor("ChartScreen.Normal.TabbedBtnTextColor"));
        // btnChart3.setForeground(ResManager.getColor("ChartScreen.Normal.TabbedBtnTextColor"));
        // btnChart1.darkColor = ResManager.getColor("ChartScreen.Normal.TabbedBtnBackground");
        // btnChart2.darkColor = ResManager.getColor("ChartScreen.Normal.TabbedBtnBackground");
        // btnChart3.darkColor = ResManager.getColor("ChartScreen.Normal.TabbedBtnBackground");
        if (model != null && model.isChartColorTheme(DataModel.COLOR_THEME_APP)) {
            setModel(model);
        }

        this.setIcon();
        if (this.isViewType(VIEW_TYPE_NORMAL)) {
            if (this.chartPane1 != null) {
                this.chartPane1.getCompareChartController().setColor();
            }
            if (this.chartPane2 != null) {
                this.chartPane2.getCompareChartController().setColor();
            }
            if (this.chartPane3 != null) {
                this.chartPane3.getCompareChartController().setColor();
            }
        }
        if (TVBHeaderPanel != null) {
            TVBHeaderPanel.setColor();
        }
    }

    public void setIcon() {
        if (chartPane1 != null)
            chartPane1.setBackgroundLogoImage();
        if (chartPane2 != null)
            chartPane2.setBackgroundLogoImage();
        if (chartPane3 != null)
            chartPane3.setBackgroundLogoImage();
    }

    public void setFont() {
        if (!this.isViewType(VIEW_TYPE_NORMAL)) {
            Font font = new Font("Arial", Font.PLAIN, 11);
            if (chartPane1 != null) {
                chartPane1.setPlotTipFont(font);
                chartPane1.setOhlcFont(font);
            }
            if (chartPane2 != null) {
                chartPane2.setPlotTipFont(font);
                chartPane2.setOhlcFont(font);
            }
            if (chartPane3 != null) {
                chartPane3.setPlotTipFont(font);
                chartPane3.setOhlcFont(font);
            }
        }
        Font tabbedBtnFont = ResManager.getFont("TabFont");

        btnChart1.setBaseFont(tabbedBtnFont);
        btnChart2.setBaseFont(tabbedBtnFont);
        btnChart3.setBaseFont(tabbedBtnFont);
        chartPane1.setFont();
        if (enableMultiTabbed) {
            chartPane2.setFont();
            chartPane3.setFont();
        }
        if (stockInfoPanel1 != null)
            stockInfoPanel1.setFont();
        if (stockInfoPanel2 != null)
            stockInfoPanel2.setFont();
        if (stockInfoPanel3 != null)
            stockInfoPanel3.setFont();
        // Reload initial data for setup panel, in order to avoid incorrect parameters
        // and corresponding warning message.
        if (setupFrame != null) {
            setupFrame.setModeltoPanel((DataModel) model);

            setupFrame.setFont();
        }
        if (TVBHeaderPanel != null) {
            TVBHeaderPanel.setFont();
        }
    }

    String comparisonFullMsg;
    String frameTitle;

    public void setText() {
        frameTitle = ResManager.getText("chart.FrameTitle");
        if (getFrame() != null) {
            getFrame().setTitle(frameTitle);
        }
        btnChart1.setText(ResManager.getText("chart.Normal_tabbedTitle1"));
        btnChart2.setText(ResManager.getText("chart.Normal_tabbedTitle2"));
        btnChart3.setText(ResManager.getText("chart.Normal_tabbedTitle3"));
        chartPane1.setText();
        if (enableMultiTabbed) {
            chartPane2.setText();
            chartPane3.setText();
        }
        currenstockInfoPanel.setText();
        comparisonFullMsg = ResManager.getText("chart.Comparison_SecFullMsg");
        if (TVBHeaderPanel != null) {
            TVBHeaderPanel.setText();
        }

        buttonPointer.setToolTipText(ResManager.getText("ChartPanel.Btn.Pointer"));
        buttonTextbox.setToolTipText(ResManager.getText("ChartPanel.Btn.Textbox"));
        buttonDrawLine.setToolTipText(ResManager.getText("ChartPanel.Btn.DrawLine"));
        buttonTrendLine.setToolTipText(ResManager.getText("ChartPanel.Btn.TrendLine"));
        buttonParallelLine.setToolTipText(ResManager.getText("ChartPanel.Btn.ParallelLine"));
        buttonDeleteLast.setToolTipText(ResManager.getText("ChartPanel.Btn.Clear"));
        buttonClearAll.setToolTipText(ResManager.getText("ChartPanel.Btn.ClearAll"));
    }

    public boolean CheckDataofPanel(String code, String field, ETChartPanel ChartPane) {
        List<String> tempCode = new Vector<String>(ChartPane.currenCodeSet);
        boolean bFind = false;
        for (int icode = 0; icode < tempCode.size(); icode++) {
            String chartcode = tempCode.get(icode);
            chartcode = Util.getDisCode(chartcode);
            if (chartcode == "" || chartcode == null)
                return false;
            if (chartcode.equalsIgnoreCase(code)) {
                bFind = true;
                break;
            }
        }
        if (!bFind)
            return false;
        boolean bFindField = false;
        List<String> tempField = new Vector<String>(ChartPane.fieldSet);
        for (int i = 0; i < tempField.size(); i++) {
            String chartField = tempField.get(i);
            if (chartField == "" || chartField == null)
                return false;
            if (chartField.equalsIgnoreCase(field)) {
                bFindField = true;
                break;
            }
        }
        if (!bFindField)
            return false;
        return true;
    }

    public synchronized void update(final DataStruct obj) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                updateInSwingThread(obj);
            }
        });
    }

    public Set<String> getAllTabCompareChartField() {
        Set<String> allField = new HashSet<String>();
        if (!this.isViewType(VIEW_TYPE_NORMAL)) {
            return allField;
        }
        if (this.chartPane1.getCompareChartController().isThisModel(ChartModel.COMPARE)) {
            allField.addAll(chartPane1.getCompareChartController().getCompareField());
        }
        if (this.chartPane2 != null && this.chartPane2.getCompareChartController().isThisModel(ChartModel.COMPARE)) {
            allField.addAll(chartPane2.getCompareChartController().getCompareField());
        }
        if (this.chartPane3 != null && this.chartPane3.getCompareChartController().isThisModel(ChartModel.COMPARE)) {
            allField.addAll(chartPane3.getCompareChartController().getCompareField());
        }
        return allField;
    }

    public void updateInSwingThread(DataStruct obj) {
        // TODO Auto-generated method stub
        if (obj == null) {
            return;
        }
        if (obj instanceof QuoteQueue) {
            QuoteQueue value = (QuoteQueue) obj;

            List<String> tempField;
            try {
                tempField = new Vector<String>(fieldSet);
                tempField.addAll(getAllTabCompareChartField());
            } catch (Exception e) {
                e.printStackTrace();
                return;
            }
            QuoteStruct quoteStruct = value.getStruct(0);
            String quoteCode = quoteStruct.getCode();
            if (this.isTVBModel) {
                this.TVBHeaderPanel.update(quoteStruct);
            }
            for (int i = 0; i < tempField.size(); i++) {
                ReqTypeOfChart chartType = CommandController.getChartType(quoteCode);
                final String chartField = tempField.get(i);
                String dataField = CommandController.convertToNewChartField(chartField, chartType);

                if (chartField.indexOf("I") != -1) {
                    FieldStruct fieldStruct = (FieldStruct) quoteStruct.getFieldValueMap().get(dataField);

                    if (fieldStruct instanceof ChartData) {

                        final ChartData chartData = (ChartData) fieldStruct;
                        if (chartData.IsCurrentUpdateFromHTTP()) {
                            this.curChartPane.setContinue(true);
                        }

                        if (!chartData.isHttpDataReady()) {
                            return;
                        }

                        final String dataCode = Util.getDisCode(chartData.getStockStock());

                        Map<String, ChartTIMap> chartTIMap = chartData.getWholeTiMap();
                        final ChartMainMap chartMainMap = chartData.getMainMap();
                        ETChartPanel notifyPane = null;
                        if (CheckDataofPanel(dataCode, chartField, chartPane1)
                                || (this.isViewType(VIEW_TYPE_NORMAL)
                                        && chartPane1.getCompareChartController().isThisModel(ChartModel.COMPARE)
                                        && chartPane1.getCompareChartController().getCompareField()
                                                .contains(chartField) && chartPane1.getCompareChartController()
                                        .contianThisCode(chartData.getStockStock()))) {
                            notifyPane = chartPane1;
                            if (notifyPane == null) {
                                return;
                            }
                            if (lUpdateNum == 0) {
                                final ETChartPanel tempnotifyPane = notifyPane;
                                // SwingUtilities.invokeLater(new Runnable() {
                                // public void run() {
                                if (tempnotifyPane.isChartMode(ETChartPanel.COMPARISON_MODE)) {
                                    if (tempnotifyPane.IsinComparison(dataCode, chartField)) {
                                        OHLCDataset compdataset = tempnotifyPane.createComparisonDataset(chartField,
                                                                                                         dataCode,
                                                                                                         chartMainMap);
                                        if (compdataset == null)
                                            return;
                                        tempnotifyPane.SetComparison(dataCode, "", compdataset, -1, null, "");
                                    }
                                } else {
                                    if (enableMultiTabbed)
                                        tempnotifyPane.Update(chartData);
                                    else
                                        tempnotifyPane.RealyUpdate(chartData);
                                    // notifyPane.createDataset4OHLCFromScreen(chartMainMap, chartData
                                    // .getRealtime4LastRecord());
                                    // notifyPane.createTIDataset(chartTIMap);
                                }
                                // }
                                // });
                            } else {
                                if (notifyPane.isChartMode(ETChartPanel.COMPARISON_MODE)) {
                                    if (notifyPane.IsinComparison(dataCode, chartField)) {
                                        OHLCDataset compdataset = notifyPane.createComparisonDataset(chartField,
                                                                                                     dataCode,
                                                                                                     chartMainMap);
                                        if (compdataset == null)
                                            return;
                                        notifyPane.SetComparison(dataCode, "", compdataset, -1, null, "");
                                    }
                                } else {
                                    if (enableMultiTabbed)
                                        notifyPane.Update(chartData);
                                    else
                                        notifyPane.RealyUpdate(chartData);
                                    // notifyPane.createDataset4OHLCFromScreen(chartMainMap, chartData
                                    // .getRealtime4LastRecord());
                                    // notifyPane.createTIDataset(chartTIMap);
                                }
                            }

                        }
                        if (enableMultiTabbed) {
                            if (CheckDataofPanel(dataCode, chartField, chartPane2)
                                    || (this.isViewType(VIEW_TYPE_NORMAL)
                                            && chartPane2.getCompareChartController().isThisModel(ChartModel.COMPARE)
                                            && chartPane2.getCompareChartController().getCompareField()
                                                    .contains(chartField) && chartPane2.getCompareChartController()
                                            .contianThisCode(chartData.getStockStock()))) {
                                notifyPane = chartPane2;
                                if (notifyPane == null) {
                                    return;
                                }

                                if (lUpdateNum == 0) {
                                    final ETChartPanel tempnotifyPane = notifyPane;
                                    SwingUtilities.invokeLater(new Runnable() {
                                        public void run() {
                                            if (tempnotifyPane.isChartMode(ETChartPanel.COMPARISON_MODE)) {
                                                if (tempnotifyPane.IsinComparison(dataCode, chartField)) {
                                                    OHLCDataset compdataset = tempnotifyPane
                                                            .createComparisonDataset(chartField, chartData
                                                                    .getStockStock(), chartMainMap);
                                                    if (compdataset == null)
                                                        return;
                                                    tempnotifyPane.SetComparison(dataCode, "", compdataset, -1, null,
                                                                                 "");
                                                }
                                            } else {
                                                tempnotifyPane.Update(chartData);
                                                // notifyPane.createDataset4OHLCFromScreen(chartMainMap, chartData
                                                // .getRealtime4LastRecord());
                                                // notifyPane.createTIDataset(chartTIMap);
                                            }
                                        }
                                    });
                                } else {
                                    if (notifyPane.isChartMode(ETChartPanel.COMPARISON_MODE)) {
                                        if (notifyPane.IsinComparison(dataCode, chartField)) {
                                            OHLCDataset compdataset = notifyPane.createComparisonDataset(chartField,
                                                                                                         dataCode,
                                                                                                         chartMainMap);
                                            if (compdataset == null)
                                                return;
                                            notifyPane.SetComparison(dataCode, "", compdataset, -1, null, "");
                                        }
                                    } else {
                                        notifyPane.Update(chartData);
                                        // notifyPane.createDataset4OHLCFromScreen(chartMainMap, chartData
                                        // .getRealtime4LastRecord());
                                        // notifyPane.createTIDataset(chartTIMap);
                                    }
                                }
                            }
                            if (CheckDataofPanel(dataCode, chartField, chartPane3)
                                    || (this.isViewType(VIEW_TYPE_NORMAL)
                                            && chartPane3.getCompareChartController().isThisModel(ChartModel.COMPARE)
                                            && chartPane3.getCompareChartController().getCompareField()
                                                    .contains(chartField) && chartPane3.getCompareChartController()
                                            .contianThisCode(chartData.getStockStock()))) {
                                notifyPane = chartPane3;
                                if (notifyPane == null) {
                                    return;
                                }
                                if (lUpdateNum == 0) {
                                    final ETChartPanel tempnotifyPane = notifyPane;
                                    SwingUtilities.invokeLater(new Runnable() {
                                        public void run() {
                                            if (tempnotifyPane.isChartMode(ETChartPanel.COMPARISON_MODE)) {
                                                if (tempnotifyPane.IsinComparison(dataCode, chartField)) {
                                                    OHLCDataset compdataset = tempnotifyPane
                                                            .createComparisonDataset(chartField, chartData
                                                                    .getStockStock(), chartMainMap);
                                                    if (compdataset == null)
                                                        return;
                                                    tempnotifyPane.SetComparison(dataCode, "", compdataset, -1, null,
                                                                                 "");
                                                }
                                            } else {
                                                tempnotifyPane.Update(chartData);
                                                // notifyPane.createDataset4OHLCFromScreen(chartMainMap, chartData
                                                // .getRealtime4LastRecord());
                                                // notifyPane.createTIDataset(chartTIMap);
                                            }
                                        }
                                    });
                                } else {
                                    if (notifyPane.isChartMode(ETChartPanel.COMPARISON_MODE)) {
                                        if (notifyPane.IsinComparison(dataCode, chartField)) {
                                            OHLCDataset compdataset = notifyPane.createComparisonDataset(chartField,
                                                                                                         dataCode,
                                                                                                         chartMainMap);
                                            if (compdataset == null)
                                                return;
                                            notifyPane.SetComparison(dataCode, "", compdataset, -1, null, "");
                                        }
                                    } else {
                                        notifyPane.Update(chartData);
                                        // notifyPane.createDataset4OHLCFromScreen(chartMainMap, chartData
                                        // .getRealtime4LastRecord());
                                        // notifyPane.createTIDataset(chartTIMap);
                                    }
                                }
                            }
                        }

                        // System.out.println("chartQueue size : " + chartMainMap.size() + " code:"
                        // + chartData.getStockStock());
                    }
                    // lUpdateNum++;
                } else {

                    if (currenstockInfoPanel == null || curChartPane == null) {
                        return;
                    }
                    if (Util.getDisCode(quoteCode).equalsIgnoreCase(Util.getDisCode(this.curChartPane.currentCode)))
                        currenstockInfoPanel.refresh(quoteStruct);
                    if (curChartPane.isChartMode(ETChartPanel.COMPARISON_MODE)) {
                        if (quoteStruct.getCode().equalsIgnoreCase(currenstockInfoPanel.getCode())) {
                            if (curChartPane.IsinComparison(quoteCode, null))
                                curChartPane.SetComparison(quoteCode, currenstockInfoPanel.getScName(), null, -1, null,
                                                           "");
                        }
                    } else {
                        curChartPane.setCodeAndName(quoteCode, currenstockInfoPanel.getScName());
                    }
                }
            }

        }

    }

    public void AddCodeToRealyMap(String code, Set<String> fieldlist) {
        if (code == null || code == "")
            return;
        Map<String, Integer> FieldToNum = codeToRealyField.get(code);
        if (FieldToNum == null) {
            FieldToNum = new HashMap<String, Integer>();
        }
        List<String> tempField = new Vector<String>(fieldlist);
        for (int i = 0; i < tempField.size(); i++) {
            String newField = converToNewField(code, tempField.get(i));
            String[] realFields = IQClient.specialFieldMap.get(newField);
            if (realFields == null)
                continue;
            for (int j = 0; j < realFields.length; j++) {
                if (FieldToNum.get(realFields[j]) == null) {
                    FieldToNum.put(realFields[j], 1);
                } else {
                    int num = FieldToNum.get(realFields[j]) + 1;
                    FieldToNum.put(realFields[j], num);
                }
            }
        }
        codeToRealyField.put(code, FieldToNum);
    }

    public String converToNewField(String code, String fid) {
        String newCode = CommandController.convertToNewCode(code);
        ReqTypeOfChart chartType = CommandController.getChartType(newCode);
        String newField = CommandController.convertToNewChartField(fid, chartType);
        return newField;
    }

    public boolean CanRemove(String code, Set<String> fieldlist) {
        boolean bRet = true;
        if (code == null || code == "")
            return false;
        Map<String, Integer> FieldToNum = codeToRealyField.get(code);
        if (FieldToNum == null)
            return bRet;

        List<String> tempField = new Vector<String>(fieldlist);
        for (int i = 0; i < tempField.size(); i++) {
            String newField = converToNewField(code, tempField.get(i));
            String[] realFields = IQClient.specialFieldMap.get(newField);
            if (realFields == null)
                continue;
            for (int j = 0; j < realFields.length; j++) {
                if (FieldToNum.get(realFields[j]) == null) {
                    continue;
                }
                int Fnum = FieldToNum.get(realFields[j]);
                if (Fnum > 1) {
                    Fnum--;
                    FieldToNum.put(realFields[j], Fnum);
                    bRet = false;
                } else {
                    FieldToNum.remove(realFields[j]);
                }
            }
            if (!bRet) {
                fieldlist.remove(tempField.get(i));
            }
        }
        codeToRealyField.put(code, FieldToNum);
        return bRet;
    }

    public void AddCodeToMap(String code, Set<String> fieldlist) {
        if (code == null || code == "")
            return;
        Map<String, Integer> FieldToNum = codeToField.get(code);
        if (FieldToNum == null) {
            FieldToNum = new HashMap<String, Integer>();
        }
        List<String> tempField = new Vector<String>(fieldlist);
        for (int i = 0; i < tempField.size(); i++) {
            if (FieldToNum.get(tempField.get(i)) == null) {
                FieldToNum.put(tempField.get(i), 1);
            } else {
                int num = FieldToNum.get(tempField.get(i)) + 1;
                FieldToNum.put(tempField.get(i), num);
            }
        }
        codeToField.put(code, FieldToNum);
        AddCodeToRealyMap(code, fieldlist);
    }

    public boolean GetCodeAndFieldNum(String code, Set<String> fieldlist, String oldField) {
        boolean bRet = false;
        if (code == null || code == "")
            return bRet;
        Map<String, Integer> FieldToNum = codeToField.get(code);
        if (FieldToNum == null)
            return bRet;
        List<String> tempField = new Vector<String>(fieldlist);
        for (int i = 0; i < tempField.size(); i++) {
            if (FieldToNum.get(tempField.get(i)) == null) {
                continue;
            }
            if (oldField != "" && oldField != null && oldField.equalsIgnoreCase(tempField.get(i))) {
                if (FieldToNum.get(oldField) == null) {
                    bRet = false;
                } else {
                    int Fnum = FieldToNum.get(oldField);
                    if (Fnum <= 1)
                        bRet = true;
                }
            }
            int num = FieldToNum.get(tempField.get(i));
            if (num > 1) {
                num--;
                FieldToNum.put(tempField.get(i), num);
                fieldlist.remove(tempField.get(i));
            } else if (num <= 1) {
                FieldToNum.remove(tempField.get(i));
            }
        }
        codeToField.put(code, FieldToNum);
        return bRet;
    }

    public void changeCode(final String code, int type, int month) {
        boolean bAhftCode = false;

        if ((code == null || code.equals(""))) {
            return;
        }
        if (this.commandController == null)
            return;
        if (this.isViewType(VIEW_TYPE_NORMAL)
                && curChartPane.getCompareChartController().isThisModel(ChartModel.COMPARE)
                && curChartPane.getCompareChartController().isSelfHandleRequest()) {
            curChartPane.getCompareChartController().changeCode(code, type, month);
            return;
        }
        if (curChartPane.ComparisonList.size() >= 5 && curChartPane.isChartMode(ETChartPanel.COMPARISON_MODE))// check
        {
            JOptionPane.showMessageDialog(null, comparisonFullMsg, "OK", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (curChartPane.isChartMode(ETChartPanel.COMPARISON_MODE))// check
        {
            for (int i = 0; i < curChartPane.ComparisonList.size(); i++) {
                if (code.equalsIgnoreCase(curChartPane.ComparisonList.get(i).getCode())) {
                    JOptionPane.showMessageDialog(null, "This code have add into Comparsion", "OK",
                                                  JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
            }
        }
        if (type == 3 && curChartPane.isChartMode(ETChartPanel.COMPARISON_MODE)) {
            JOptionPane.showMessageDialog(null, "Not select next month Future", "OK", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        bReceiveHttp = false;
        this.curChartPane.setContinue(false);
        // System.err.println("start send chart request.");
        curChartPane.Tidatamap.clear();
        curChartPane.mapValue.clear();
        curChartPane.mapToCount.clear();

        currenstockInfoPanel.removeCode(curChartPane.currentCode);

        // currenstockInfoPanel.clearData();

        if (!curChartPane.isChartMode(ETChartPanel.COMPARISON_MODE)) {
            if (curChartPane.currentCode != "") {
                Set<String> tempSet = new HashSet<String>();
                tempSet.addAll(curChartPane.fieldSet);
                GetCodeAndFieldNum(curChartPane.currentCode, tempSet, null);
                Set<String> tempSet1 = new HashSet<String>();
                tempSet1.addAll(curChartPane.fieldSet);
                CanRemove(curChartPane.currentCode, tempSet1);
                commandController.unsubscribeChart(new Vector<String>(curChartPane.currenCodeSet), new Vector<String>(
                        tempSet1), IQChartScreen.this);
            }
        }
        if (type == 1 || type == 3)// future
        {
            curChartPane.FutureRealCode = currenstockInfoPanel.FutCode;
            String tempcode = code;
            int pos = code.indexOf('.');
            if (pos >= 0) {
                tempcode = code.substring(0, pos);
            }
            bAhftCode = DataLoadScreen.isAHFTIndex(tempcode);
            // curChartPane.addCode(tempcode);
            if (curChartPane.fieldSet.contains("I103")) {
                curChartPane.fieldSet.remove("I103");
                curChartPane.fieldSet.add("I100");
                curChartPane.field = "I100";
                // fieldSet.remove("I103");
                fieldSet.add("I100");
            } else if (curChartPane.fieldSet.contains("I104")) {
                curChartPane.fieldSet.remove("I104");
                curChartPane.fieldSet.add("I101");
                curChartPane.field = "I101";
                // fieldSet.remove("I104");
                fieldSet.add("I101");
            } else if (curChartPane.fieldSet.contains("I105")) {
                curChartPane.fieldSet.remove("I105");
                curChartPane.fieldSet.add("I102");
                curChartPane.field = "I102";
                // fieldSet.remove("I105");
                fieldSet.add("I102");
            } else {
                if (!fieldSet.contains(curChartPane.field))
                    fieldSet.add(curChartPane.field);
            }
            currenstockInfoPanel.addCode(code);
            // currenstockInfoPanel.changeSecCode(tempcode);
        } else {
            if (type == 2)// index
            {
                if (curChartPane.fieldSet.contains("I100")) {
                    curChartPane.fieldSet.remove("I100");
                    curChartPane.fieldSet.add("I103");
                    curChartPane.field = "I103";
                    // fieldSet.remove("I100");
                    fieldSet.add("I103");
                } else if (curChartPane.fieldSet.contains("I101")) {
                    curChartPane.fieldSet.remove("I101");
                    curChartPane.fieldSet.add("I104");
                    curChartPane.field = "I104";
                    // fieldSet.remove("I101");
                    fieldSet.add("I104");
                } else if (curChartPane.fieldSet.contains("I102")) {
                    curChartPane.fieldSet.remove("I102");
                    curChartPane.fieldSet.add("I105");
                    curChartPane.field = "I105";
                    // fieldSet.remove("I102");
                    fieldSet.add("I105");
                } else {
                    if (!fieldSet.contains(curChartPane.field))
                        fieldSet.add(curChartPane.field);
                }
            } else {
                if (curChartPane.fieldSet.contains("I103")) {
                    curChartPane.fieldSet.remove("I103");
                    curChartPane.fieldSet.add("I100");
                    curChartPane.field = "I100";
                    // fieldSet.remove("I103");
                    fieldSet.add("I100");
                } else if (curChartPane.fieldSet.contains("I104")) {
                    curChartPane.fieldSet.remove("I104");
                    curChartPane.fieldSet.add("I101");
                    curChartPane.field = "I101";
                    // fieldSet.remove("I104");
                    fieldSet.add("I101");
                } else if (curChartPane.fieldSet.contains("I105")) {
                    curChartPane.fieldSet.remove("I105");
                    curChartPane.fieldSet.add("I102");
                    curChartPane.field = "I102";
                    // fieldSet.remove("I105");
                    fieldSet.add("I102");
                } else {
                    if (!fieldSet.contains(curChartPane.field))
                        fieldSet.add(curChartPane.field);
                }
                //                currenstockInfoPanel.changeSecCode(code);
            }
            currenstockInfoPanel.addCode(code);
        }
        if (curChartPane.isChartMode(ETChartPanel.COMPARISON_MODE)) {
            curChartPane.SetComparison(code, "", null, type, curChartPane.field, currenstockInfoPanel.FutCode);
        }
        currenstockInfoPanel.RemoveField(curChartPane.fieldSet);
        currenstockInfoPanel.addField(curChartPane.fieldSet);
        currenstockInfoPanel.RemoveField(fieldSet);
        currenstockInfoPanel.addField(fieldSet);

        AddCodeToMap(code, curChartPane.fieldSet);

        if (!curChartPane.isChartMode(ETChartPanel.COMPARISON_MODE)) {
            if (curChartPane.AddTiList.size() > 0) {
                if (curChartPane.currentCode != "")
                    commandController.unsubscribeTI(curChartPane.currentCode, curChartPane.field,
                                                    curChartPane.AddTiList, IQChartScreen.this);
                commandController.subscribeTI(code, curChartPane.field, curChartPane.AddTiList, IQChartScreen.this);
            }
            if (curChartPane.MainTiList.size() > 0) {
                if (curChartPane.currentCode != "")
                    commandController.unsubscribeTI(curChartPane.currentCode, curChartPane.field,
                                                    curChartPane.MainTiList, IQChartScreen.this);
                commandController.subscribeTI(code, curChartPane.field, curChartPane.MainTiList, IQChartScreen.this);
            }
        }

        // codeToField.remove(curChartPane.currentCode);
        if (!curChartPane.isChartMode(ETChartPanel.COMPARISON_MODE))
            curChartPane.removeCode(curChartPane.currentCode);
        curChartPane.cleardata();

        chartCodetype = type;
        FutureMonth = month;

        final Set<String> tempCodeSet = new HashSet<String>();
        tempCodeSet.add(code);
        if (type != 1 && type != 3)// stock or index
        {

            // curChartPane.codetype = type;
            curChartPane.addCode(code);
            curChartPane.setCurrentCode(code);
            if (type == 0)// stock
            {
                if (!curChartPane.setCodeType(type)) {

                    Thread t = new Thread(new Runnable() {
                        public void run() {
                            commandController.subscribeChart(new Vector<String>(tempCodeSet), new Vector<String>(
                                    curChartPane.fieldSet), IQChartScreen.this, ReqTypeOfChart.Stock,
                                                             Sender.COMMAND_ADD_BOTH);
                        }
                    });
                    t.start();
                }
            } else {
                if (!curChartPane.setCodeType(type)) {
                    Thread t = new Thread(new Runnable() {
                        public void run() {
                            commandController.subscribeChart(new Vector<String>(tempCodeSet), new Vector<String>(
                                    curChartPane.fieldSet), IQChartScreen.this, ReqTypeOfChart.Index,
                                                             Sender.COMMAND_ADD_BOTH);
                        }
                    });
                    t.start();
                }
            }
        } else {
            // curChartPane.codetype = type;
            curChartPane.addCode(code);
            curChartPane.setCurrentCode(code);
            if (!curChartPane.setCodeType(type)) {
                Thread t2 = new Thread(new Runnable() {
                    public void run() {
                        commandController.subscribeChart(new Vector<String>(tempCodeSet), new Vector<String>(
                                curChartPane.fieldSet), IQChartScreen.this, ReqTypeOfChart.Future,
                                                         Sender.COMMAND_ADD_BOTH);
                    }
                });
                t2.start();
            }
        }

        if (bAhftCode) {
            curChartPane.DisableDailyGroupButtons();// Dsiable Daily, weekly, monthly button of the chart
        }
    }

    public String getCurrentCode() {
        return curChartPane.getCurrentCode();
    }

    public void setCurrentCode(String currentCode) {
        curChartPane.setCurrentCode(currentCode);
    }

    public void ChangeChartType(String newField) {
        String currField = curChartPane.field;
        if (curChartPane.currentCode == "") {
            curChartPane.field = newField;
            curChartPane.fieldSet.remove(currField);
            curChartPane.fieldSet.add(newField);
            return;
        }
        bReceiveHttp = false;
        this.curChartPane.setContinue(false);
        if (curChartPane.codetype == 2)// index
        {
            if (newField.equalsIgnoreCase("I100"))
                newField = "I103";
            else if (newField.equalsIgnoreCase("I101"))
                newField = "I104";
            else if (newField.equalsIgnoreCase("I102"))
                newField = "I105";
        } else {
            if (newField.equalsIgnoreCase("I103"))
                newField = "I100";
            else if (newField.equalsIgnoreCase("I104"))
                newField = "I101";
            else if (newField.equalsIgnoreCase("I105"))
                newField = "I102";
        }
        curChartPane.Tidatamap.clear();
        curChartPane.mapValue.clear();
        curChartPane.mapToCount.clear();
        if (curChartPane.MainTiList.size() > 0)
            commandController.unsubscribeTI(curChartPane.currentCode, curChartPane.field, curChartPane.MainTiList,
                                            IQChartScreen.this);
        if (curChartPane.AddTiList.size() > 0)
            commandController.unsubscribeTI(curChartPane.currentCode, curChartPane.field, curChartPane.AddTiList,
                                            IQChartScreen.this);

        curChartPane.field = newField;
        Set<String> tempSet = new HashSet<String>();
        tempSet.addAll(curChartPane.fieldSet);

        if (GetCodeAndFieldNum(curChartPane.currentCode, tempSet, currField)) {
            // fieldSet.remove(currField);
        }
        Set<String> tempSet1 = new HashSet<String>();
        tempSet1.addAll(curChartPane.fieldSet);
        CanRemove(curChartPane.currentCode, tempSet1);
        commandController.unsubscribeChart(new Vector<String>(curChartPane.currenCodeSet),
                                           new Vector<String>(tempSet1), IQChartScreen.this);
        curChartPane.fieldSet.remove(currField);
        curChartPane.fieldSet.add(newField);
        fieldSet.add(newField);
        AddCodeToMap(curChartPane.currentCode, curChartPane.fieldSet);

        if (curChartPane.MainTiList.size() > 0) {
            Thread t1 = new Thread(new Runnable() {
                public void run() {
                    commandController.subscribeTI(curChartPane.currentCode, curChartPane.field,
                                                  curChartPane.MainTiList, IQChartScreen.this);
                }
            });
            t1.start();
        }
        if (curChartPane.AddTiList.size() > 0) {
            Thread t1 = new Thread(new Runnable() {
                public void run() {
                    commandController.subscribeTI(curChartPane.currentCode, curChartPane.field, curChartPane.AddTiList,
                                                  IQChartScreen.this);
                }
            });
            t1.start();
        }

        if (curChartPane.codetype != 1 && curChartPane.codetype != 3)// stock or index
        {
            if (curChartPane.codetype == 0)// stock
            {
                Thread t = new Thread(new Runnable() {
                    public void run() {
                        commandController.subscribeChart(new Vector<String>(curChartPane.currenCodeSet),
                                                         new Vector<String>(curChartPane.fieldSet), IQChartScreen.this,
                                                         ReqTypeOfChart.Stock, Sender.COMMAND_ADD_BOTH);
                    }
                });
                t.start();
            } else {
                Thread t = new Thread(new Runnable() {
                    public void run() {
                        commandController.subscribeChart(new Vector<String>(curChartPane.currenCodeSet),
                                                         new Vector<String>(curChartPane.fieldSet), IQChartScreen.this,
                                                         ReqTypeOfChart.Index, Sender.COMMAND_ADD_BOTH);
                    }
                });
                t.start();
            }
        } else {
            Thread t2 = new Thread(new Runnable() {
                public void run() {
                    commandController.subscribeChart(new Vector<String>(curChartPane.currenCodeSet),
                                                     new Vector<String>(curChartPane.fieldSet), IQChartScreen.this,
                                                     ReqTypeOfChart.Future, Sender.COMMAND_ADD_BOTH);
                }
            });
            t2.start();
        }

    }

    public void AddTiSelect(final ETChartPanel curChartPane, List<Integer> mainTiList, List<Integer> addTiList) {
        if (commandController != null && curChartPane.MainTiList.size() > 0)
            commandController.unsubscribeTI(curChartPane.currentCode, curChartPane.field, curChartPane.MainTiList,
                                            IQChartScreen.this);
        if (commandController != null && curChartPane.AddTiList.size() > 0)
            commandController.unsubscribeTI(curChartPane.currentCode, curChartPane.field, curChartPane.AddTiList,
                                            IQChartScreen.this);
        // System.err.println("call AddTiSelect,mainTiList size=" + mainTiList.size() + "\t addTiList size="
        // + addTiList.size());
        curChartPane.MainTiList.clear();
        curChartPane.AddTiList.clear();
        curChartPane.index2TIsMap.clear();
        curChartPane.Tidatamap.clear();
        curChartPane.mapValue.clear();
        curChartPane.mapToCount.clear();
        curChartPane.cleardata();
        for (int i = 0; i < mainTiList.size(); i++) {
            switch (mainTiList.get(i)) {
            case PopupTiSelectionPane.MainTI_SMA:
                curChartPane.MainTiList.add("Sma");
                break;
            case PopupTiSelectionPane.MainTI_BB:
                curChartPane.MainTiList.add("BB");
                break;
            case PopupTiSelectionPane.MainTI_PecnteBB:
                curChartPane.MainTiList.add("pbb");
                break;
            case PopupTiSelectionPane.MainTI_SAR:
                curChartPane.MainTiList.add("Sar");
                break;
            case PopupTiSelectionPane.MainTI_ENV:
                curChartPane.MainTiList.add("Env");
                break;
            case PopupTiSelectionPane.MainTI_VOL:
                curChartPane.MainTiList.add("Vol");
                break;
            case PopupTiSelectionPane.MainTI_TUR:
                curChartPane.MainTiList.add("tur");
                break;
            }
        }
        for (int i = 0; i < curChartPane.MainTiList.size(); i++) {
            curChartPane.SetTi(0, curChartPane.MainTiList.get(i));
        }
        if (commandController != null) {
            Thread t1 = new Thread(new Runnable() {
                public void run() {
                    if (curChartPane.MainTiList.size() > 0) {
                        commandController.subscribeTI(curChartPane.currentCode, curChartPane.field,
                                                      curChartPane.MainTiList, IQChartScreen.this);
                    }
                }
            });
            t1.start();
        }
        for (int i = 0; i < addTiList.size(); i++) {
            switch (addTiList.get(i)) {
            case PopupTiSelectionPane.AddedTI_DMI:
                curChartPane.AddTiList.add("Dmi");
                break;
            case PopupTiSelectionPane.AddedTI_MACD:
                curChartPane.AddTiList.add("Macd");
                break;
            case PopupTiSelectionPane.AddedTI_MTM:
                curChartPane.AddTiList.add("Mom");
                break;
            case PopupTiSelectionPane.AddedTI_OBV:
                curChartPane.AddTiList.add("Obv");
                break;
            case PopupTiSelectionPane.AddedTI_ROC:
                curChartPane.AddTiList.add("Roc");
                break;
            case PopupTiSelectionPane.AddedTI_RSI:
                curChartPane.AddTiList.add("Rsi");
                break;
            case PopupTiSelectionPane.AddedTI_STC:
                curChartPane.AddTiList.add("Stc");
                break;
            case PopupTiSelectionPane.AddedTI_STC2:
                curChartPane.AddTiList.add("Stc2");// Added by Rocky for chart
                break;
            case PopupTiSelectionPane.AddedTI_TUR:
                curChartPane.AddTiList.add("tur");
                break;
            case PopupTiSelectionPane.AddedTI_VOL:
                curChartPane.AddTiList.add("Vol");
                break;
            case PopupTiSelectionPane.AddedTI_William:
                curChartPane.AddTiList.add("Will");
                break;
            case PopupTiSelectionPane.AddedTI_BW:
                curChartPane.AddTiList.add("BW");
                break;
            case PopupTiSelectionPane.AddedTI_PB:
                curChartPane.AddTiList.add("PB");
                break;
            }
        }
        for (int i = 0; i < curChartPane.AddTiList.size(); i++) {
            curChartPane.SetTi(i + 1, curChartPane.AddTiList.get(i));
        }
        Thread t1 = new Thread(new Runnable() {
            public void run() {
                if (commandController != null && curChartPane.AddTiList.size() > 0) {
                    commandController.subscribeTI(curChartPane.currentCode, curChartPane.field, curChartPane.AddTiList,
                                                  IQChartScreen.this);
                }
            }
        });
        t1.start();
    }

    class ShapeButton extends JToggleButton implements Resizable {
        private Color darkColor = new Color(215, 211, 212);
        private Color selectedTextColor = new Color(0, 65, 140);

        class ShapeButtonUI extends BasicButtonUI {
            public void update(Graphics g, JComponent c) {
                if (!(c instanceof ShapeButton)) {
                    super.update(g, c);
                    return;
                }
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c.getBackground());
                g2.fill(((ShapeButton) c).getShape());
                paint(g, c);
            }

            public Dimension getPreferredSize(JComponent c) {
                return new Dimension(200, 80);
            }
        }

        public ShapeButton() {
            super();
            this.setUI(new ShapeButtonUI());
            this.setFocusPainted(false);
            this.setContentAreaFilled(false);
            this.setMargin(zeroMargins);
        }

        public Shape getShape() {
            int[][] coords = getCoords();
            return new Polygon(coords[0], coords[1], coords[0].length);
        }

        private int[][] getCoords() {
            int width = getWidth();
            int height = getHeight() - 1;
            int extend = 3;// (int) Math.round(height / 4d);
            return new int[][] { { 0, extend, width - extend, width }, { 0, height, height, 0 } };
        }

        public Color getBackground() {
            Color bgColor = super.getBackground();
            if ((model.isArmed() && model.isPressed()) || model.isSelected()) {
                return bgColor;
            }
            return bgColor != null ? darkColor : null;
        }

        public Color getForeground() {
            if ((model.isArmed() && model.isPressed()) || model.isSelected()) {
                return selectedTextColor;
            }
            return super.getForeground();
        }

        protected void paintBorder(Graphics g) {
            int[][] coords = getCoords();
            Color oldColor = g.getColor();

            g.setColor(Color.gray);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setColor(Color.gray);
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            for (int i = 1; i < coords[0].length; i++) {
                g2d.drawLine(coords[0][i - 1], coords[1][i - 1], coords[0][i], coords[1][i]);
            }
            if (!model.isSelected()) {
                g2d.setColor(Color.gray.brighter());
                g2d.drawLine(coords[0][0], coords[1][0], coords[0][coords[0].length - 1],
                             coords[1][coords[0].length - 1]);
            }
            g.setColor(oldColor);
        }

        public boolean contains(int x, int y) {
            return getShape().contains(x, y);
        }

        Font baseFont = null;

        public Font getBaseFont() {
            return baseFont;
        }

        public void setBaseFont(Font baseFont) {
            this.baseFont = baseFont;
        }

    }

    public void changeComparisonCode(final String code, final String oldcode, int type, int month) {
        if ((code == null || code.equals("")) || (code.equals(oldcode))) {
            return;
        }

        currenstockInfoPanel.removeCode(curChartPane.currentCode);
        if (type == 1 || type == 3)// future
        {
            String tempcode = code;
            int pos = code.indexOf('.');
            if (pos >= 0) {
                tempcode = code.substring(0, pos);
            }
            // curChartPane.addCode(tempcode);
            if (curChartPane.fieldSet.contains("I103")) {
                curChartPane.fieldSet.remove("I103");
                curChartPane.fieldSet.add("I100");
                curChartPane.field = "I100";
                // fieldSet.remove("I103");
                fieldSet.add("I100");
            } else if (curChartPane.fieldSet.contains("I104")) {
                curChartPane.fieldSet.remove("I104");
                curChartPane.fieldSet.add("I101");
                curChartPane.field = "I101";
                // fieldSet.remove("I104");
                fieldSet.add("I101");
            } else if (curChartPane.fieldSet.contains("I105")) {
                curChartPane.fieldSet.remove("I105");
                curChartPane.fieldSet.add("I102");
                curChartPane.field = "I102";
                // fieldSet.remove("I105");
                fieldSet.add("I102");
            } else {
                if (!fieldSet.contains(curChartPane.field))
                    fieldSet.add(curChartPane.field);
            }
            currenstockInfoPanel.addCode(code);
        } else {
            if (type == 2)// index
            {
                if (curChartPane.fieldSet.contains("I100")) {
                    curChartPane.fieldSet.remove("I100");
                    curChartPane.fieldSet.add("I103");
                    curChartPane.field = "I103";
                    // fieldSet.remove("I100");
                    fieldSet.add("I103");
                } else if (curChartPane.fieldSet.contains("I101")) {
                    curChartPane.fieldSet.remove("I101");
                    curChartPane.fieldSet.add("I104");
                    curChartPane.field = "I104";
                    // fieldSet.remove("I101");
                    fieldSet.add("I104");
                } else if (curChartPane.fieldSet.contains("I102")) {
                    curChartPane.fieldSet.remove("I102");
                    curChartPane.fieldSet.add("I105");
                    curChartPane.field = "I105";
                    // fieldSet.remove("I102");
                    fieldSet.add("I105");
                } else {
                    if (!fieldSet.contains(curChartPane.field))
                        fieldSet.add(curChartPane.field);
                }
            } else {
                if (curChartPane.fieldSet.contains("I103")) {
                    curChartPane.fieldSet.remove("I103");
                    curChartPane.fieldSet.add("I100");
                    curChartPane.field = "I100";
                    // fieldSet.remove("I103");
                    fieldSet.add("I100");
                } else if (curChartPane.fieldSet.contains("I104")) {
                    curChartPane.fieldSet.remove("I104");
                    curChartPane.fieldSet.add("I101");
                    curChartPane.field = "I101";
                    // fieldSet.remove("I104");
                    fieldSet.add("I101");
                } else if (curChartPane.fieldSet.contains("I105")) {
                    curChartPane.fieldSet.remove("I105");
                    curChartPane.fieldSet.add("I102");
                    curChartPane.field = "I102";
                    // fieldSet.remove("I105");
                    fieldSet.add("I102");
                } else {
                    if (!fieldSet.contains(curChartPane.field))
                        fieldSet.add(curChartPane.field);
                }
            }
            currenstockInfoPanel.addCode(code);
        }
        if (curChartPane.isChartMode(ETChartPanel.COMPARISON_MODE)) {
            curChartPane.SetComparison(code, "", null, -1, curChartPane.field, currenstockInfoPanel.FutCode);
        }
        currenstockInfoPanel.RemoveField(curChartPane.fieldSet);
        currenstockInfoPanel.addField(curChartPane.fieldSet);
        currenstockInfoPanel.RemoveField(fieldSet);
        currenstockInfoPanel.addField(fieldSet);

        AddCodeToMap(code, curChartPane.fieldSet);

        // codeToField.remove(curChartPane.currentCode);
        curChartPane.removeCode(oldcode);
        curChartPane.cleardata();

        chartCodetype = type;
        FutureMonth = month;

        if (type != 1 && type != 3)// stock or index
        {
            // curChartPane.codetype = type;
            curChartPane.addCode(code);
            curChartPane.setCurrentCode(code);
            if (type == 0)// stock
            {
                if (!curChartPane.setCodeType(type)) {
                    Thread t = new Thread(new Runnable() {
                        public void run() {
                            commandController.subscribeChart(new Vector<String>(curChartPane.currenCodeSet),
                                                             new Vector<String>(curChartPane.fieldSet),
                                                             IQChartScreen.this, ReqTypeOfChart.Stock,
                                                             Sender.COMMAND_ADD_BOTH);
                        }
                    });
                    t.start();
                }
            } else {
                if (!curChartPane.setCodeType(type)) {
                    Thread t = new Thread(new Runnable() {
                        public void run() {
                            commandController.subscribeChart(new Vector<String>(curChartPane.currenCodeSet),
                                                             new Vector<String>(curChartPane.fieldSet),
                                                             IQChartScreen.this, ReqTypeOfChart.Index,
                                                             Sender.COMMAND_ADD_BOTH);
                        }
                    });
                    t.start();
                }
            }
        } else {
            // curChartPane.codetype = type;
            curChartPane.addCode(code);
            curChartPane.setCurrentCode(code);
            if (!curChartPane.setCodeType(type)) {
                Thread t2 = new Thread(new Runnable() {
                    public void run() {
                        commandController.subscribeChart(new Vector<String>(curChartPane.currenCodeSet),
                                                         new Vector<String>(curChartPane.fieldSet), IQChartScreen.this,
                                                         ReqTypeOfChart.Future, Sender.COMMAND_ADD_BOTH);
                    }
                });
                t2.start();
            }
        }
    }

    public void ChangeComparisonChartType(String oldField, String newField, String code, int type) {
        // System.err.println("Start ChangeComparisonChartType Type:"+newField+" code:"+code);
        if (oldField == null || oldField.equalsIgnoreCase(""))
            oldField = "I100";
        if (type == -1)
            type = 0;
        String currField = oldField;
        if (code == "") {
            return;
        }

        if (type == 2)// index
        {
            if (newField.equalsIgnoreCase("I100"))
                newField = "I103";
            else if (newField.equalsIgnoreCase("I101"))
                newField = "I104";
            else if (newField.equalsIgnoreCase("I102"))
                newField = "I105";
        } else {
            if (newField.equalsIgnoreCase("I103"))
                newField = "I100";
            else if (newField.equalsIgnoreCase("I104"))
                newField = "I101";
            else if (newField.equalsIgnoreCase("I105"))
                newField = "I102";
        }

        curChartPane.SetComparison(code, "", null, -1, newField, "");

        final Set<String> tempSet = new HashSet<String>();
        tempSet.add(newField);

        // if (GetCodeAndFieldNum(code, tempSet, currField)) {
        // // fieldSet.remove(currField);
        // }
        Set<String> tempSet1 = new HashSet<String>();
        tempSet1.add(currField);
        // CanRemove(code, tempSet1);
        final Set<String> tempCode = new HashSet<String>();
        tempCode.add(code);
        commandController.unsubscribeChart(new Vector<String>(tempCode), new Vector<String>(tempSet1),
                                           IQChartScreen.this);
        // curChartPane.fieldSet.remove(currField);
        curChartPane.fieldSet.add(newField);
        fieldSet.add(newField);
        AddCodeToMap(curChartPane.currentCode, curChartPane.fieldSet);

        if (type != 1 && type != 3)// stock or index
        {
            if (type == 0)// stock
            {
                Thread t = new Thread(new Runnable() {
                    public void run() {
                        commandController.subscribeChart(new Vector<String>(tempCode), new Vector<String>(tempSet),
                                                         IQChartScreen.this, ReqTypeOfChart.Stock,
                                                         Sender.COMMAND_ADD_BOTH);
                    }
                });
                t.start();
            } else {
                Thread t = new Thread(new Runnable() {
                    public void run() {
                        commandController.subscribeChart(new Vector<String>(tempCode), new Vector<String>(tempSet),
                                                         IQChartScreen.this, ReqTypeOfChart.Index,
                                                         Sender.COMMAND_ADD_BOTH);
                    }
                });
                t.start();
            }
        } else {
            Thread t2 = new Thread(new Runnable() {
                public void run() {
                    commandController
                            .subscribeChart(new Vector<String>(tempCode), new Vector<String>(tempSet),
                                            IQChartScreen.this, ReqTypeOfChart.Future, Sender.COMMAND_ADD_BOTH);
                }
            });
            t2.start();
        }
        // System.err.println("End ChangeComparisonChartType");
    }

    private boolean enableBottom = true;
    private boolean enableMultiTabbed = false;
    private boolean enableTopInput = false;
    private boolean isTVBModel;

    private void setViewType(int chartViewType) {
        this.ViewType = chartViewType;
        if (isViewType(VIEW_TYPE_NORMAL)) {
            this.setupFrame = new MainJFrame(this.frame);
            enableMultiTabbed = true;
            enableTopInput = true;
            enableBottom = true;
        } else if (isViewType(VIEW_TYPE_CHART_QUOTE) || isViewType(VIEW_TYPE_HALF_VERTICAL)) {
            Frame frame = IQPanel.findParentFrame(IQClient.getInstance().getMainWindow());
            this.setupFrame = new MainJFrame(frame);
            enableMultiTabbed = false;
            enableTopInput = false;
            enableBottom = true;
        } else if (isViewType(VIEW_TYPE_QUARTER)) {
            enableMultiTabbed = false;
            enableTopInput = false;
            enableBottom = false;
        }
    }

    public boolean isViewType(int chartViewType) {
        return this.ViewType == chartViewType;
    }

    public int getViewType() {
        return this.ViewType;
    }

    public void syncChartPanelConfig(ETChartPanel etChartPanel, ETChartPanelConfig chartPanelConfig) {
        if (isViewType(VIEW_TYPE_NORMAL)) {
            if (chartPane1 == etChartPanel) {
                chartPane1.setChartConfig(chartPanelConfig);
                ((DataModel) this.model).setChartPanelConfig1(chartPanelConfig);
            } else if (chartPane2 == etChartPanel) {
                chartPane2.setChartConfig(chartPanelConfig);
                ((DataModel) this.model).setChartPanelConfig2(chartPanelConfig);
            } else if (chartPane3 == etChartPanel) {
                chartPane3.setChartConfig(chartPanelConfig);
                ((DataModel) this.model).setChartPanelConfig3(chartPanelConfig);
            }
        } else if (isViewType(VIEW_TYPE_CHART_QUOTE) || isViewType(VIEW_TYPE_HALF_VERTICAL)) {
            ((DataModel) this.model).setChartPanelConfig4(chartPanelConfig);
            for (int i = 0; i < instanceList.size(); i++) {
                IQChartScreen viewInstance = instanceList.get(i);
                if (viewInstance.isViewType(VIEW_TYPE_CHART_QUOTE) || viewInstance.isViewType(VIEW_TYPE_HALF_VERTICAL)) {
                    viewInstance.chartPane1.setChartConfig(chartPanelConfig);
                }
            }
        }
    }

    public StockInfoPanel getCurrStockInfoPanel() {
        return currenstockInfoPanel;
    }

    @Override
    public boolean needTransCode() {
        return true;
    }

    @Override
    public JTextField getTextField() {
        return getCurrStockInfoPanel().getTextField();
    }

    public String toString() {
        return this.getClass().getSimpleName();
    }

    public void changeSecCode(String newCode) {
        this.changeCode(newCode, 0, 0);
    }

    private void clearDrawState() {
        boolean isHaseSelected = false;
        for (int i = 0; i < this.editBtnGroup.size(); i++) {
            if (this.editBtnGroup.get(i).isSelected()) {
                isHaseSelected = true;
                break;
            }
        }
        if (!isHaseSelected) {
            return;
        }
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                setEditButtonSelected(-1);
                curChartPane.setCurrentOperate(ETChartPanel.DEFAULT_STATE);
            }
        });
    }

    public void changeToTVBModel(boolean isChangeTVB) {
        this.isTVBModel = isChangeTVB;
        this.removeAll();
        curChartPane.setTitleFont();
        if (isChangeTVB) {
            this.getCurrStockInfoPanel().getTextField().setText("");
            this.getCurrStockInfoPanel().setCodeSearchVisible(false);
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    clearDrawState(); // clear draw state
                    // send request for header
                    TVBHeaderPanel.requestTableData(curChartPane.currentCode, getCurrStockInfoPanel().getSelectedStr(),
                                                    curChartPane.codetype);
                }
            });
            // change layout
            TVBPanel.add(this.curChartPane, "0,1");
            this.add(TVBPanel, "0, 0");
            TVBPanel.revalidate();
            TVBPanel.repaint();
        } else {
            this.TVBHeaderPanel.clearHeaderData();
            this.TVBHeaderPanel.inactive();
            this.getCurrStockInfoPanel().addCode(curChartPane.currentCode);
            // change layout
            this.add(contentPane, "0, 0");
            mainPane.add(curChartPane, "1, 1");
            mainPane.revalidate();
            mainPane.repaint();
        }
        this.revalidate();
        this.repaint();
        this.setFocus();
    }

    public void cutKeyChangeTVBModel() {
        curChartPane.changeToTVBModel(!curChartPane.isTVBModel);
    }

    public void changeStockInfoPanelState(String selectedStr) {
        this.getCurrStockInfoPanel().changeStockInfoPanelState(selectedStr);
    }

    public String getCode() {
        return this.curChartPane.currentCode;
    }

    public ETChartPanel getChartPane1() {
        return chartPane1;
    }

    public ETChartPanel getChartPane2() {
        return chartPane2;
    }

    public ETChartPanel getChartPane3() {
        return chartPane3;
    }

}
