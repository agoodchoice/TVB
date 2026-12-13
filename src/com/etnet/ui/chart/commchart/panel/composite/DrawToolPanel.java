package com.etnet.ui.chart.commchart.panel.composite;

import info.clearthought.layout.TableLayout;

import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;

import com.etnet.ui.ResManager;
import com.etnet.ui.chart.ScaleIconButtonUI;
import com.etnet.ui.chart.commchart.panel.ChartToolBarOpActionSupport;
import com.etnet.ui.chart.commchart.panel.composite.iface.IChartToolBarOpAction;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.translog.Util;
import com.etnet.utilities.SwingUtil;

public class DrawToolPanel extends IQPanel implements ActionListener {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private JRadioButton[] toolButton = new JRadioButton[8+1];
    private String[] toolTip = new String[] { "Pointer", "Textbox", "Draw Line","Ellipse", "Parallel Line", "Horizontal Line",
            "Trend Line", "Clear", "Clear All" };
    private JPanel toolPanel;
    private String tipForClearAnnotations;
    private JToggleButton currSelectedButton;
    private CombinedChartHeaderPanel chartHeaderPanel;
    private ChartToolBarOpActionSupport opActionSupport = new ChartToolBarOpActionSupport();

    public DrawToolPanel(CombinedChartHeaderPanel chartHeaderPanel) {
        this.chartHeaderPanel = chartHeaderPanel;
        createGUI();
        this.setIcon();
    }

    private void createGUI() {
        toolPanel = createToolButtonPanel();
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(toolPanel, "0,0");
    }

    @Override
    public void clearData() {

    }

    private JPanel createToolButtonPanel() {
        JPanel panel = createLayoutPanel(this.toolButton.length * 2 - 1, 128d);
        for (int i = 0; i < toolButton.length; i++) {
            toolButton[i] = createItemListenerRadioButton();
            toolButton[i].setToolTipText(toolTip[i]);
            panel.add(toolButton[i], i * 2 + ",0");
        }
        return panel;
    }

    private JPanel createLayoutPanel(int colums, double totalWidth) {
        double columns[] = new double[colums];
        for (int i = 0; i < columns.length; i++) {
            if (i % 2 == 0) {
                columns[i] = TableLayout.FILL;
            } else {
                columns[i] = 0 / totalWidth;
            }
        }

        JPanel panel = new JPanel();
        panel.setOpaque(false);
        TableLayout tableLayout = new TableLayout(new double[][] { columns, { TableLayout.FILL } });
        panel.setLayout(tableLayout);
        return panel;
    }

    public void addChartOpAction(IChartToolBarOpAction chartOpAction) {
        opActionSupport.addOpChangeListener(chartOpAction);
    }

    private JRadioButton createItemListenerRadioButton() {
        JRadioButton radioButton;
        radioButton = new JRadioButton();
        radioButton.setUI(ScaleIconButtonUI.getDefaultUI());
        radioButton.setOpaque(false);
        radioButton.setMargin(new Insets(0, 5, 0, 5));
        radioButton.setBorderPainted(false);
        radioButton.setFocusable(false);
        radioButton.addActionListener(this);
        return radioButton;
    }

    private void changeMouseOperationType(int type) {
        chartHeaderPanel.changeMouseOperationType(type);
        opActionSupport.getFireSupport().changeMouseOperationType(type);
    }

    public void actionPerformed(ActionEvent e) {
        if (!(e.getSource() instanceof JToggleButton)) {
            return;
        }
        final JToggleButton radioButton = (JToggleButton) e.getSource();
        if (!radioButton.isSelected()) {
            this.changeMouseOperationType(CombinedToolMenuPanel.HAND);
            return;
        }
        if (radioButton == this.toolButton[0]) {// editor point
            this.changeMouseOperationType(CombinedToolMenuPanel.EDITOR_POINT);
        } else if (radioButton == this.toolButton[1]) {// editor text
            this.changeMouseOperationType(CombinedToolMenuPanel.EDITOR_TEXT);
        } else if (radioButton == this.toolButton[2]) {// editor one line
            this.changeMouseOperationType(CombinedToolMenuPanel.EDITOR_DRAW_LINE);
        }else if (radioButton == this.toolButton[3]) {// 
            this.changeMouseOperationType(CombinedToolMenuPanel.EDITOR_ELLIPSE);
        } else if (radioButton == this.toolButton[4]) {//  editor two line
            this.changeMouseOperationType(CombinedToolMenuPanel.EDITOR_PARALLE_LINE); ///
        } else if (radioButton == this.toolButton[5]) {// editor horizontal line
            this.changeMouseOperationType(CombinedToolMenuPanel.EDITOR_HORIZONTAL_LINE);
        } else if (radioButton == this.toolButton[6]) {// editor trend line
            this.changeMouseOperationType(CombinedToolMenuPanel.EDITOR_TREND_LINE);
        } else if (radioButton == this.toolButton[7]) {// editor remove line
            this.changeMouseOperationType(CombinedToolMenuPanel.EDITOR_REMOVE_LINE);
        } else if (radioButton == this.toolButton[8]) {// editor clear
            for (int i = 0; i < this.toolButton.length; i++) {
                if (this.toolButton[i] != radioButton && this.toolButton[i].isSelected()) {
                    this.toolButton[i].setSelected(false);
                }
            }
            int answer = Util.showYesNoOptionDialog(SwingUtil.getWindow(this), tipForClearAnnotations);
            if (answer == JOptionPane.YES_OPTION) {
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        changeMouseOperationType(CombinedToolMenuPanel.EDITOR_CLEAR_ALL);
                        if (currSelectedButton != null) {
                            currSelectedButton.doClick();
                        } else {
                            radioButton.setSelected(false);
                        }
                    }
                });
            } else {
                radioButton.setSelected(false);
            }
        }
        if (radioButton.isSelected() && radioButton != this.toolButton[7]) {
            currSelectedButton = radioButton;
        }
        chartHeaderPanel.clearHandSelecte();
        this.setSingleEditorButtonSelected(radioButton);
    }

    public void setButtonEnabled(boolean b) {
        for (int i = 0; i < this.toolButton.length; i++) {
            this.toolButton[i].setEnabled(b);
        }
    }
    public void clearPointButton2() {
    	 toolButton[0].doClick();
    	//this.changeMouseOperationType(CombinedToolMenuPanel.HAND);
    	 // this.changeMouseOperationType(CombinedToolMenuPanel.HAND);
    	//this.changeMouseOperationType(CombinedToolMenuPanel.EDITOR_POINT);
    }
    		
    public void clearPointButton() {
        for (int i = 0; i < this.toolButton.length; i++) {
            this.toolButton[i].setSelected(false);
        }
        currSelectedButton = null;
    }

    private void setSingleEditorButtonSelected(JToggleButton button) {
        for (int i = 0; i < this.toolButton.length; i++) {
            if (this.toolButton[i] != button) {
                toolButton[i].setSelected(false);
            }
        }
    }

    public void setIcon() {
        this.toolButton[0].setIcon(ResManager.getIcon("EditorPointOff"));
        this.toolButton[0].setSelectedIcon(ResManager.getIcon("EditorPointOn"));

        this.toolButton[1].setIcon(ResManager.getIcon("EditorTextOff"));
        this.toolButton[1].setSelectedIcon(ResManager.getIcon("EditorTextOn"));

        this.toolButton[2].setIcon(ResManager.getIcon("EditorLineOn"));
        this.toolButton[2].setSelectedIcon(ResManager.getIcon("EditorLineOff"));

        this.toolButton[3].setIcon(ResManager.getIcon("EditorEllipseOff2"));
        this.toolButton[3].setSelectedIcon(ResManager.getIcon("EditorEllipseOn2"));
        
        this.toolButton[4].setIcon(ResManager.getIcon("EditorPrlOff"));
        this.toolButton[4].setSelectedIcon(ResManager.getIcon("EditorPrlOn"));

        
        this.toolButton[5].setIcon(ResManager.getIcon("EditorLevelOff"));
        this.toolButton[5].setSelectedIcon(ResManager.getIcon("EditorLevelOn"));

        this.toolButton[6].setIcon(ResManager.getIcon("EditorTrendOff"));
        this.toolButton[6].setSelectedIcon(ResManager.getIcon("EditorTrendOn"));

        this.toolButton[7].setIcon(ResManager.getIcon("EditorDelOn"));
        this.toolButton[7].setSelectedIcon(ResManager.getIcon("EditorDelOff"));

        this.toolButton[8].setIcon(ResManager.getIcon("EditorClearOn"));
        this.toolButton[8].setSelectedIcon(ResManager.getIcon("EditorClearOff"));

    }

    public void setColor() {
        setIcon();
    }

    public void setFont() {
    }

    public void setText() {
        tipForClearAnnotations = ResManager.getText("chart.Edit_ClearAnnotationsTip");
        String[] toolTipArray = new String[] { ResManager.getText("ChartPanel.Btn.Pointer"),
                ResManager.getText("ChartPanel.Btn.Textbox"), ResManager.getText("ChartPanel.Btn.DrawLine"),
                ResManager.getText("ChartPanel.Btn.Ellipse"),
                ResManager.getText("ChartPanel.Btn.ParallelLine"), ResManager.getText("ChartPanel.Btn.HorizontalLine"),
                ResManager.getText("ChartPanel.Btn.TrendLine"), ResManager.getText("ChartPanel.Btn.Clear"),
                ResManager.getText("ChartPanel.Btn.ClearAll") };
        for (int i = 0; i < toolButton.length; i++) {
            if (toolButton[i] != null) {
                toolButton[i].setToolTipText(toolTipArray[i]);
            }
        }
    }
}
