package com.etnet.ui.chart.tis;

import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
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

public class DMIJPanel extends BaseJPanel {
    private static final long serialVersionUID = 1L;
    double autoResizeRatio = IQController.monitorRatio;

    public DMIJPanel() {
        initComponents();
        changeText();
        setData2Panel(SystemProperty.getDefaultModel());
    }

    private JLabel titleLabel;
    private JPanel parameterEditPane;
    private JPanel colorEditPane;
    private JLabel intervalsTipLabel;
    private JTextField intervalsEditor;
    private JCheckBox addAdxrOpt;
    private JLabel colorDIPTipLabel;
    private JLabel colorDINTipLabel;
    private JLabel colorADXTipLabel;
    private JLabel colorADXRTipLabel;
    private ColorButton colorDIPEditor;
    private ColorButton colorDINEditor;
    private ColorButton colorADXEditor;
    private ColorButton colorADXREditor;

    private void initComponents() {
        titleLabel = new JLabel("title");

        parameterEditPane = createParameterSetupPane();
        colorEditPane = createColorSetupPane();

        TableLayout thisLayout = new TableLayout(new double[][] { { 25*autoResizeRatio, 370*autoResizeRatio, TableLayout.FILL },
                { 25*autoResizeRatio, 25*autoResizeRatio, 25*autoResizeRatio, 45*autoResizeRatio, 15*autoResizeRatio, 125*autoResizeRatio, TableLayout.FILL } });
        this.setLayout(thisLayout);
        this.add(titleLabel, "1, 1, LEFT, Top");
        this.add(parameterEditPane, "1, 3");
        this.add(colorEditPane, "1, 5");
    }

    private JPanel createParameterSetupPane() {
        intervalsTipLabel = new JLabel("1");
        intervalsEditor = new JTextField();
        addAdxrOpt = new JCheckBox("opt");
        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, 150*autoResizeRatio, 100*autoResizeRatio, TableLayout.FILL },
                { 0, 20*autoResizeRatio, 5*autoResizeRatio, 20*autoResizeRatio } }));
        result.add(intervalsTipLabel, "1, 1");
        result.add(intervalsEditor, "2, 1");
        result.add(addAdxrOpt, "1, 3, 2, 3, LEFT, TOP");
        return result;
    }

    private JPanel createColorSetupPane() {
        colorDIPTipLabel = new JLabel("1");
        colorDINTipLabel = new JLabel("2");
        colorADXTipLabel = new JLabel("3");
        colorADXRTipLabel = new JLabel("4");
        colorDIPEditor = new ColorButton();
        colorDINEditor = new ColorButton();
        colorADXEditor = new ColorButton();
        colorADXREditor = new ColorButton();
        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, 150*autoResizeRatio, 100*autoResizeRatio, TableLayout.FILL },
                { 0, 20*autoResizeRatio, 5*autoResizeRatio, 20*autoResizeRatio, 5*autoResizeRatio, 20*autoResizeRatio, 5*autoResizeRatio, 20*autoResizeRatio } }));
        result.add(colorDIPTipLabel, "1, 1");
        result.add(colorDINTipLabel, "1, 3");
        result.add(colorADXTipLabel, "1, 5");
        result.add(colorADXRTipLabel, "1, 7");
        result.add(colorDIPEditor, "2, 1");
        result.add(colorDINEditor, "2, 3");
        result.add(colorADXEditor, "2, 5");
        result.add(colorADXREditor, "2, 7");
        return result;
    }

    public void setData2Model(DataModel model) {
        model.setDmiIntervals(intervalsEditor.getText());
        model.setDmiAddADXR(addAdxrOpt.isSelected());

        model.getCurrentColorConfig().setTiDMIDiPColor(colorDIPEditor.getSelectedColor());
        model.getCurrentColorConfig().setTiDMIDiNColor(colorDINEditor.getSelectedColor());
        model.getCurrentColorConfig().setTiDMIAdxColor(colorADXEditor.getSelectedColor());
        model.getCurrentColorConfig().setTiDMIAdxrColor(colorADXREditor.getSelectedColor());
    }

    @Override
    public void setData2Panel(DataModel model) {
        intervalsEditor.setText(model.getDmiIntervals());
        this.addAdxrOpt.setSelected(model.isDmiAddADXR());

        colorDIPEditor.setSelectedColor(model.getCurrentColorConfig().getTiDMIDiPColor());
        colorDINEditor.setSelectedColor(model.getCurrentColorConfig().getTiDMIDiNColor());
        colorADXEditor.setSelectedColor(model.getCurrentColorConfig().getTiDMIAdxColor());
        colorADXREditor.setSelectedColor(model.getCurrentColorConfig().getTiDMIAdxrColor());
    }

    public void setFont() {
       
        Font font = SystemProperty.getSystemFont();
        Font font3 = new Font(font.getName(),Font.PLAIN,(int)(font.getSize()*autoResizeRatio));
        
        titleLabel.setFont(new Font(font.getName(), Font.BOLD, (int)((font.getSize() + 1)*autoResizeRatio)));

        intervalsTipLabel.setFont(font3);
        intervalsEditor.setFont(font3);
        addAdxrOpt.setFont(font3);
        colorDIPTipLabel.setFont(font3);
        colorDINTipLabel.setFont(font3);
        colorADXTipLabel.setFont(font3);
        colorADXRTipLabel.setFont(font3);
    }

    @Override
    public void changeText() {
        titleLabel.setText(SystemProperty.getResource("DMIJPanel.titleTip"));
        intervalsTipLabel.setText(SystemProperty.getResource("DMIJPanel.argSetup.intervalsTip"));
        addAdxrOpt.setText(SystemProperty.getResource("DMIJPanel.argSetup.addADXROptTip"));
        colorDIPTipLabel.setText(SystemProperty.getResource("DMIJPanel.colorSetup.diPTip"));
        colorDINTipLabel.setText(SystemProperty.getResource("DMIJPanel.colorSetup.diNTip"));
        colorADXTipLabel.setText(SystemProperty.getResource("DMIJPanel.colorSetup.adxTip"));
        colorADXRTipLabel.setText(SystemProperty.getResource("DMIJPanel.colorSetup.adxrTip"));
        colorEditPane.setBorder(BorderFactory.createTitledBorder(SystemProperty
                .getResource("DMIJPanel.colorSetup.title")));

        setFont();
    }

    public boolean CheckData() {
        String text1 = intervalsEditor.getText();
        if (Util.isPureInteger(text1)) {
            if (text1.length() < 1 || text1.length() > 4 || text1.equals("0")) {
                Util.showMessageDialog(intervalsEditor, SystemProperty.getResource("BBJPanel.CheckData1.text"));
                javax.swing.SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        intervalsEditor.requestFocusInWindow();
                        intervalsEditor.selectAll();
                    }
                });
                return false;
            }
        } else {
            Util.showMessageDialog(intervalsEditor, SystemProperty.getResource("BBJPanel.CheckData2.text"));
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    intervalsEditor.requestFocusInWindow();
                    intervalsEditor.selectAll();
                }
            });
            return false;
        }
        return true;
    }
}
