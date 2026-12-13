package com.etnet.ui.chart.tis;

import info.clearthought.layout.TableLayout;

import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.etnet.client.IQController;
import com.etnet.ui.chart.BaseJPanel;
import com.etnet.ui.chart.color.my.ColorButton;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.chart.resource.SystemProperty;
import com.etnet.ui.formatter.Util;

public class BBJPanel extends BaseJPanel {
    private static final long serialVersionUID = 1L;
    double autoResizeRatuo = IQController.monitorRatio;

    public BBJPanel() {
        initComponents();
        changeText();
        setData2Panel(SystemProperty.getDefaultModel());
    }

    private JLabel titleLabel;
    private JPanel parameterEditPane;
    private JPanel colorEditPane;

    private void initComponents() {
        titleLabel = new JLabel("title");

        parameterEditPane = createParametherEditPane();
        colorEditPane = createColorEditPane();

        TableLayout thisLayout = new TableLayout(new double[][] { { 25*autoResizeRatuo, 370*autoResizeRatuo, TableLayout.FILL },
                { 25*autoResizeRatuo, 25*autoResizeRatuo, 25*autoResizeRatuo, 45*autoResizeRatuo, 15*autoResizeRatuo, 125*autoResizeRatuo, TableLayout.FILL } });
        this.setLayout(thisLayout);
        this.add(titleLabel, "1, 1, LEFT, TOP");
        this.add(parameterEditPane, "1, 3");
        this.add(colorEditPane, "1, 5");
    }

    private JLabel intervalsTipLabel;
    private JLabel stdDevTipLabel;
    private JTextField intervalsValueEditor;
    private JTextField stdDevValueEditor;

    private JPanel createParametherEditPane() {
        intervalsTipLabel = new JLabel("1");
        stdDevTipLabel = new JLabel("2");
        intervalsValueEditor = new JTextField();
        stdDevValueEditor = new JTextField();
        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatuo, 150*autoResizeRatuo, 100*autoResizeRatuo, TableLayout.FILL },
                { 0, 20*autoResizeRatuo, 5*autoResizeRatuo, 20*autoResizeRatuo } }));
        result.add(intervalsTipLabel, "1, 1");
        result.add(stdDevTipLabel, "1, 3");
        result.add(intervalsValueEditor, "2, 1");
        result.add(stdDevValueEditor, "2, 3");
        return result;
    }

    private JLabel colorUpAndLowTipLabel;
    private JLabel colorMiddleTipLabel;
    private JLabel colorPercentTipLabel;
    private JLabel colorBWTipLabel;
    private ColorButton colorUpAndLowEditor;
    private ColorButton colorMiddleEditor;
    private ColorButton colorPercentEditor;
    private ColorButton colorBWEditor;

    private JPanel createColorEditPane() {
        colorUpAndLowTipLabel = new JLabel("1");
        colorMiddleTipLabel = new JLabel("2");
        colorPercentTipLabel = new JLabel("3");
        colorBWTipLabel = new JLabel("4");
        colorUpAndLowEditor = new ColorButton();
        colorMiddleEditor = new ColorButton();
        colorPercentEditor = new ColorButton();
        colorBWEditor = new ColorButton();
        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatuo, 150*autoResizeRatuo, 100*autoResizeRatuo, TableLayout.FILL },
                { 0, 20*autoResizeRatuo, 5*autoResizeRatuo, 20*autoResizeRatuo, 5*autoResizeRatuo, 20*autoResizeRatuo, 5*autoResizeRatuo, 20*autoResizeRatuo } }));
        result.add(colorUpAndLowTipLabel, "1, 1");
        result.add(colorMiddleTipLabel, "1, 3");
        result.add(colorPercentTipLabel, "1, 5");
        result.add(colorBWTipLabel, "1, 7");
        result.add(colorUpAndLowEditor, "2, 1");
        result.add(colorMiddleEditor, "2, 3");
        result.add(colorPercentEditor, "2, 5");
        result.add(colorBWEditor, "2, 7");
        return result;
    }

    public void setData2Model(DataModel model) {
        model.setBbintervals(intervalsValueEditor.getText());
        model.setBbstddev(stdDevValueEditor.getText());

        model.getCurrentColorConfig().setTiBBLowerColor(colorUpAndLowEditor.getSelectedColor());
        model.getCurrentColorConfig().setTiBBUpperColor(colorUpAndLowEditor.getSelectedColor());
        model.getCurrentColorConfig().setTiBBMiddleColor(colorMiddleEditor.getSelectedColor());
        model.getCurrentColorConfig().setTiPBPbColor(colorPercentEditor.getSelectedColor());
        model.getCurrentColorConfig().setTiBWBwColor(colorBWEditor.getSelectedColor());
    }

    @Override
    public void setData2Panel(DataModel model) {
        intervalsValueEditor.setText(model.getBbintervals());
        stdDevValueEditor.setText(model.getBbstddev());

        colorUpAndLowEditor.setSelectedColor(model.getCurrentColorConfig().getTiBBLowerColor());
        colorMiddleEditor.setSelectedColor(model.getCurrentColorConfig().getTiBBMiddleColor());
        colorPercentEditor.setSelectedColor(model.getCurrentColorConfig().getTiPBPbColor());
        colorBWEditor.setSelectedColor(model.getCurrentColorConfig().getTiBWBwColor());
    }

    public void setFont() {
        Font font = SystemProperty.getSystemFont();
        Font font3 = new Font(font.getName(),Font.PLAIN,(int)(font.getSize()*autoResizeRatuo));
        
        titleLabel.setFont(new Font(font.getName(), Font.BOLD, (int)((font.getSize() + 1)*autoResizeRatuo)));

        intervalsTipLabel.setFont(font3);
        stdDevTipLabel.setFont(font3);
        intervalsValueEditor.setFont(font3);
        stdDevValueEditor.setFont(font3);
        colorUpAndLowTipLabel.setFont(font3);
        colorMiddleTipLabel.setFont(font3);
        colorPercentTipLabel.setFont(font3);
        colorBWTipLabel.setFont(font3);

    }

    @Override
    public void changeText() {
        titleLabel.setText(SystemProperty.getResource("BBJPanel.titleTip"));
        intervalsTipLabel.setText(SystemProperty.getResource("BBJPanel.argSetup.intervalsTip"));
        stdDevTipLabel.setText(SystemProperty.getResource("BBJPanel.argSetup.stdDevTip"));
        colorUpAndLowTipLabel.setText(SystemProperty.getResource("BBJPanel.colorSetup.upAndLowBBTip"));
        colorMiddleTipLabel.setText(SystemProperty.getResource("BBJPanel.colorSetup.middleBBTip"));
        colorPercentTipLabel.setText(SystemProperty.getResource("BBJPanel.colorSetup.PercentBTip"));
        colorBWTipLabel.setText(SystemProperty.getResource("BBJPanel.colorSetup.BWTip"));
        colorEditPane.setBorder(BorderFactory.createTitledBorder(SystemProperty
                .getResource("BBJPanel.colorSetup.title")));
        setFont();
    }

    public boolean CheckData() {
        String text1 = intervalsValueEditor.getText();
        if (Util.isPureInteger(text1)) {
            if (text1.length() < 1 || text1.length() > 4 || text1.equals("0")) {
                Util.showMessageDialog(intervalsValueEditor, SystemProperty.getResource("BBJPanel.CheckData1.text"));
                javax.swing.SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        intervalsValueEditor.requestFocusInWindow();
                        intervalsValueEditor.selectAll();
                    }
                });
                return false;
            }
        } else {
            Util.showMessageDialog(intervalsValueEditor, SystemProperty.getResource("BBJPanel.CheckData2.text"));
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    intervalsValueEditor.requestFocusInWindow();
                    intervalsValueEditor.selectAll();
                }
            });
            return false;
        }
        String text2 = stdDevValueEditor.getText();
        if (Util.isPureDouble(text2)) {
            double temp = Double.parseDouble(text2);
            if (temp < 0.01d || temp > 10) {
                Util.showMessageDialog(stdDevValueEditor, SystemProperty.getResource("BBJPanel.CheckData3.text"));
                javax.swing.SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        stdDevValueEditor.requestFocusInWindow();
                        stdDevValueEditor.selectAll();
                    }
                });
                return false;
            }
        } else {
            Util.showMessageDialog(stdDevValueEditor, SystemProperty.getResource("BBJPanel.CheckData3.text"));
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    stdDevValueEditor.requestFocusInWindow();
                    stdDevValueEditor.selectAll();
                }
            });
            return false;
        }
        return true;
    }

}
