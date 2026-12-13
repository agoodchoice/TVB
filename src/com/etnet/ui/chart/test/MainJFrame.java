package com.etnet.ui.chart.test;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Frame;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.JDialog;

import org.jfree.chart.plot.ETCombinedDomainXYPlot;
import org.jfree.chart.plot.XYPlot;

import com.etnet.client.IQController;
import com.etnet.ti.WilliamCalcultor;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.ChartSetJPanel;
import com.etnet.ui.chart.ETChartPanel;
import com.etnet.ui.chart.IQChartScreen;
import com.etnet.ui.chart.commchart.panel.composite.CombinedChartPanel;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.chart.resource.Resource;
import com.etnet.ui.chart.resource.SystemProperty;

public class MainJFrame extends JDialog {
    private static final long serialVersionUID = 1L;
    ChartSetJPanel chartset = null;
    DataModel Timodel = new DataModel();
    private CombinedChartPanel combinedChartPanel = null;
    IQChartScreen parent = null;

    public MainJFrame(Frame frame) {
    	this(frame, null);
    }

    public MainJFrame(Frame frame, CombinedChartPanel combinedChartPanel) {
        
        super(frame);
        
        boolean isTV3 = false;
        if(combinedChartPanel != null) {
        	this.combinedChartPanel = combinedChartPanel;
        	isTV3 = this.combinedChartPanel.isTV_Mode3();
        }
        
        chartset = new ChartSetJPanel(isTV3);
        this.setModal(true);
        initComponents();

        
    }

    private void initComponents() {
        setName("Chart Set");
        setTitle(SystemProperty.getResource("ChartSetJPanel.title"));
        this.setResizable(false);

        Container container = getContentPane();
        container.setLayout(new BorderLayout());

        chartset.addPropertyChangeListener(ChartSetJPanel.EVENT_CHANGE_TITLE, new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                ChartSet_eventChangeTitle(evt);
            }
        });
        chartset.addPropertyChangeListener(ChartSetJPanel.EVENT_CANCEL_CLICK, new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                ChartSet_eventCancelClick(evt);
            }
        });
        chartset.addPropertyChangeListener(ChartSetJPanel.EVENT_OK_CLICK, new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                ChartSet_eventOKClick(evt);
            }
        });
        chartset.addPropertyChangeListener(ChartSetJPanel.EVENT_STORE_CLICK, new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                ChartSet_eventStockClick(evt);
            }
        });
        chartset.addPropertyChangeListener(ChartSetJPanel.EVENT_DEFAULT_TITLE, new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                ChartSet_eventDefaultClick(evt);
            }
        });

        chartset.addPropertyChangeListener(ChartSetJPanel.EVENT_RESET_SIZE, new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                ChartSet_eventResetSizeClick(evt);
            }
        });

        container.add(chartset, BorderLayout.CENTER);

        pack();
        changeLanguage(ResManager.ENG);
    }

    // 更新標題
    private void ChartSet_eventChangeTitle(PropertyChangeEvent evt) {
        this.setTitle(evt.getNewValue().toString());
    }

    // 取消按鈕
    private void ChartSet_eventCancelClick(PropertyChangeEvent evt) {
        setVisible(false);

    }

    // ok按鈕事件
    private void ChartSet_eventOKClick(PropertyChangeEvent evt) {
        if (evt.getNewValue() instanceof DataModel) {
            this.Timodel = (DataModel) evt.getNewValue();
            if (this.parent != null) {
                IQChartScreen.setAllInstanceModel(this.Timodel);
            }
            if (combinedChartPanel != null) {
                updateNewCombineChart(false, false);
            }
            WilliamCalcultor.getPara().setN_diff(Integer.parseInt(Timodel.getWilliamIntervals()));
        }
        setVisible(false);
    }

    private void updateNewCombineChart(boolean isSaveFiel, boolean isReset) {
        combinedChartPanel.changeDataModelByCalledSetup(Timodel, isReset);
        if (isSaveFiel) {
            combinedChartPanel.fireSaveFile();
        }
    }

    // 存儲按鈕事件
    private void ChartSet_eventStockClick(PropertyChangeEvent evt) {
        if (evt.getNewValue() instanceof DataModel) {
            this.Timodel = (DataModel) evt.getNewValue();
            if (this.parent != null) {
                IQChartScreen.setAllInstanceModel(this.Timodel);
            }
            if (combinedChartPanel != null) {
                updateNewCombineChart(true, false);
            } else {
                Resource.storeModelToCookie(Timodel);
                IQController.getInstance().saveCookies();
            }
        }
        setVisible(false);
    }

    private void ChartSet_eventDefaultClick(PropertyChangeEvent evt) {
        if (evt.getNewValue() instanceof DataModel) {
            this.Timodel = (DataModel) evt.getNewValue();
            if (this.parent != null) {
                IQChartScreen.setAllInstanceModel(this.Timodel);
            }
            if (combinedChartPanel != null) {
                updateNewCombineChart(false, true);
            }
        }
    }

    private void ChartSet_eventResetSizeClick(PropertyChangeEvent evt) {
        if (this.parent != null) {
            ETChartPanel chartPane1 = parent.getChartPane1();
            resetPanelDefaultSize(chartPane1);
            ETChartPanel chartPane2 = parent.getChartPane2();
            resetPanelDefaultSize(chartPane2);
            ETChartPanel chartPane3 = parent.getChartPane3();
            resetPanelDefaultSize(chartPane3);
        }
        setVisible(false);
    }

    private void resetPanelDefaultSize(ETChartPanel chartPane) {
        if (chartPane == null) {
            return;
        }
        try {
            ETCombinedDomainXYPlot basePlot = (ETCombinedDomainXYPlot) chartPane.getChartPanel().getChart().getXYPlot();
            for (int i = 0; i < basePlot.getSubplots().size(); i++) {
                XYPlot item = (XYPlot) basePlot.getSubplots().get(i);
                item.setWeight(1);
            }
            basePlot.configPlotWeight();
        } catch (Exception e) {
            return;
        }
    }

    public void setModeltoPanel(DataModel model) {
        this.Timodel = model;
        chartset.setModeltoPanel(model);
        chartset.selectPath();
    }

    /*
     * 改語言 0表示英文，1表示繁体，2表示简体 *
     */
    private void changeLanguage(int style) {
        chartset.changeLanguage(style);
        setTitle(SystemProperty.getResource("ChartSetJPanel.title"));
    }

    public void setParent(IQChartScreen panel) {
        this.parent = panel;
        // This is not TV2, when this function is called. 
        // Set the gradintColor Settting = false;
        boolean isShowBackGroundColorSetting = false; 
        this.chartset.setShowBackgroundColorSetting(isShowBackGroundColorSetting);
        // isTVB2 = false;
    }

    public void setFont() {
        chartset.changeLanguage(ResManager.getLanguage());
        setTitle(SystemProperty.getResource("ChartSetJPanel.title"));
    }

    public void destory() {
        this.removeAll();
        Container container = getContentPane();
        container.setLayout(null);
        container = null;
        combinedChartPanel = null;
        parent = null;
        chartset = null;
        this.Timodel = null;
        this.rootPane = null;
    }

    public void removeSmaCheckBox() {
        chartset.removeSmaCheckBox();
    }

    public void hiddenGeneralSetup() {
        chartset.hiddenGeneralSetup();
    }
}
