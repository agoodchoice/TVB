package com.etnet.ui.chart.tis;

import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.etnet.client.IQController;
import com.etnet.ui.chart.BaseJPanel;
import com.etnet.ui.chart.TableLayout;
import com.etnet.ui.chart.color.my.ColorButton;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.chart.resource.SystemProperty;
import com.etnet.ui.formatter.Util;

public class SARPanel extends BaseJPanel {
    private static final long serialVersionUID = 1L;
    double autoResizeRatio = IQController.monitorRatio;

    public SARPanel() {
        initComponents();
        changeText();
        setData2Panel(SystemProperty.getDefaultModel());
    }

    private JLabel titleLabel;
    private JPanel parametherEditPane;
    private JPanel colorEditPane;
    private JLabel accelerationTipLabel;
    private JLabel maxAccelerationTipLabel;
    private JTextField accelerationEditor;
    private JTextField maxAccelerationEditor;
    private JLabel colorSARTipLabel;
    private ColorButton colorSAREditor;

    private void initComponents() {
        titleLabel = new JLabel("titleLabel");

        parametherEditPane = createParameterEditPane();
        colorEditPane = createColorEditPane();

        TableLayout thisLayout = new TableLayout(new double[][] { { 25*autoResizeRatio, 370*autoResizeRatio, TableLayout.FILL },
                { 25*autoResizeRatio, 25*autoResizeRatio, 25*autoResizeRatio, 45*autoResizeRatio, 15*autoResizeRatio, 50*autoResizeRatio, TableLayout.FILL } });
        this.setLayout(thisLayout);
        this.add(titleLabel, "1, 1, LEFT, TOP");
        this.add(parametherEditPane, "1, 3");
        this.add(colorEditPane, "1, 5");
    }

    private JPanel createParameterEditPane() {
        accelerationTipLabel = new JLabel();
        maxAccelerationTipLabel = new JLabel();
        accelerationEditor = new JTextField();
        maxAccelerationEditor = new JTextField();
        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, 180*autoResizeRatio, 100*autoResizeRatio, TableLayout.FILL },
                { 0, 20*autoResizeRatio, 5*autoResizeRatio, 20*autoResizeRatio, TableLayout.FILL } }));
        result.add(accelerationTipLabel, "1, 1");
        result.add(maxAccelerationTipLabel, "1, 3");
        result.add(accelerationEditor, "2, 1");
        result.add(maxAccelerationEditor, "2, 3");
        return result;
    }

    private JPanel createColorEditPane() {
        colorSARTipLabel = new JLabel();
        colorSAREditor = new ColorButton();
        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, 150*autoResizeRatio, 100*autoResizeRatio, TableLayout.FILL },
                { 0, 20*autoResizeRatio, TableLayout.FILL } }));
        result.add(colorSARTipLabel, "1, 1");
        result.add(colorSAREditor, "2, 1");
        return result;
    }

    @Override
    public void setData2Model(DataModel model) {
        model.setSarAcc(accelerationEditor.getText());
        model.setSarMaxAcc(maxAccelerationEditor.getText());

        model.getCurrentColorConfig().setTiSARSarColor(colorSAREditor.getSelectedColor());
    }

    @Override
    public void setData2Panel(DataModel model) {
        accelerationEditor.setText(model.getSarAcc());
        maxAccelerationEditor.setText(model.getSarMaxAcc());

        colorSAREditor.setSelectedColor(model.getCurrentColorConfig().getTiSARSarColor());
    }

    public void setFont() {
        Font font = SystemProperty.getSystemFont();
        Font font3 = new Font(font.getName(),Font.PLAIN,(int)(font.getSize()*autoResizeRatio));
        
        titleLabel.setFont(new Font(font.getName(), Font.BOLD, (int)((font.getSize() + 1)*autoResizeRatio)));

        accelerationTipLabel.setFont(font3);
        maxAccelerationTipLabel.setFont(font3);
        
        Font font2 = SystemProperty.getNumberFont();
        Font font4 = new Font(font2.getName(),Font.PLAIN,(int)(font2.getSize()*autoResizeRatio));
        accelerationEditor.setFont(font4);
        maxAccelerationEditor.setFont(font4);
        
        colorSARTipLabel.setFont(font3);

    }

    @Override
    public void changeText() {
        titleLabel.setText(SystemProperty.getResource("SARPanel.titleTip"));
        accelerationTipLabel.setText(SystemProperty.getResource("SARPanel.argSetup.AccelerationTip"));
        maxAccelerationTipLabel.setText(SystemProperty.getResource("SARPanel.argSetup.MaxAccelerationTip"));
        colorSARTipLabel.setText(SystemProperty.getResource("SARPanel.colorSetup.sarTip"));
        colorEditPane.setBorder(BorderFactory.createTitledBorder(SystemProperty
                .getResource("SARPanel.colorSetup.title")));

        setFont();
    }

    public boolean CheckData() {
        String text1 = accelerationEditor.getText();
        String text2 = maxAccelerationEditor.getText();
        if (!Util.isPureDouble(text1)) {
            Util.showMessageDialog(accelerationEditor, SystemProperty.getResource("BBJPanel.CheckData4.text"));
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    accelerationEditor.requestFocusInWindow();
                    accelerationEditor.selectAll();
                }
            });
            return false;
        }
        if (!Util.isPureDouble(text2)) {
            Util.showMessageDialog(maxAccelerationEditor, SystemProperty.getResource("BBJPanel.CheckData4.text"));
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    maxAccelerationEditor.requestFocusInWindow();
                    maxAccelerationEditor.selectAll();
                }
            });
            return false;
        }
        return true;
    }
}
