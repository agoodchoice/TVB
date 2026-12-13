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

public class ENVJPanel extends BaseJPanel {
    private static final long serialVersionUID = 1L;
    double autoResizeRatio = IQController.monitorRatio;

    public ENVJPanel() {
        initComponents();
        changeText();
        setData2Panel(SystemProperty.getDefaultModel());
    }

    private JLabel titleLabel;
    private JPanel parameterEditPane;
    private JPanel colorEditPane;
    private JLabel envTipLabel;
    private JLabel emaTipLabel;
    private JLabel emaUnitTipLabel;
    private JTextField envEditor;
    private JTextField emaEditor;
    private JLabel colorUpperTipLabel;
    private JLabel colorLowerTipLabel;
    private JLabel colorMiddleTipLabel;
    private ColorButton colorUpperEditor;
    private ColorButton colorLowerEditor;
    private ColorButton colorMiddleEditor;

    private void initComponents() {
        titleLabel = new JLabel("title");

        parameterEditPane = createParameterSetupPane();
        colorEditPane = createColorSetupPane();

        TableLayout thisLayout = new TableLayout(new double[][] { { 25*autoResizeRatio, 370*autoResizeRatio, TableLayout.FILL },
                { 25*autoResizeRatio, 25*autoResizeRatio, 25*autoResizeRatio, 45*autoResizeRatio, 15*autoResizeRatio, 100*autoResizeRatio, TableLayout.FILL } });
        this.setLayout(thisLayout);
        this.add(titleLabel, "1, 1, LEFT, Top");
        this.add(parameterEditPane, "1, 3");
        this.add(colorEditPane, "1, 5");
    }

    private JPanel createParameterSetupPane() {
        envTipLabel = new JLabel();
        emaTipLabel = new JLabel();
        emaUnitTipLabel = new JLabel("%");
        envEditor = new JTextField();
        emaEditor = new JTextField();
        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, 150*autoResizeRatio, 100*autoResizeRatio, TableLayout.FILL },
                { 0, 20*autoResizeRatio, 5*autoResizeRatio, 20*autoResizeRatio, TableLayout.FILL } }));
        result.add(envTipLabel, "1, 3");
        result.add(emaTipLabel, "1, 1");
        result.add(envEditor, "2, 3");
        result.add(emaEditor, "2, 1");
        result.add(emaUnitTipLabel, "3, 3");
        return result;
    }

    private JPanel createColorSetupPane() {
        colorUpperTipLabel = new JLabel("1");
        colorLowerTipLabel = new JLabel("2");
        colorMiddleTipLabel = new JLabel("3");
        colorUpperEditor = new ColorButton();
        colorLowerEditor = new ColorButton();
        colorMiddleEditor = new ColorButton();
        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, 150*autoResizeRatio, 100*autoResizeRatio, TableLayout.FILL },
                { 0, 20*autoResizeRatio, 5*autoResizeRatio, 20*autoResizeRatio, 5*autoResizeRatio, 20*autoResizeRatio, TableLayout.FILL } }));
        result.add(colorUpperTipLabel, "1, 1");
        result.add(colorMiddleTipLabel, "1, 3");
        result.add(colorLowerTipLabel, "1, 5");
        result.add(colorUpperEditor, "2, 1");
        result.add(colorMiddleEditor, "2, 3");
        result.add(colorLowerEditor, "2, 5");
        return result;
    }

    public void setData2Model(DataModel model) {
        model.setEnvEMA(emaEditor.getText());
        model.setEnvEnvelopes(envEditor.getText());
        model.getCurrentColorConfig().setTiENVUpperColor(colorUpperEditor.getSelectedColor());
        model.getCurrentColorConfig().setTiENVLowerColor(colorLowerEditor.getSelectedColor());
        model.getCurrentColorConfig().setTiENVMiddleColor(colorMiddleEditor.getSelectedColor());
    }

    @Override
    public void setData2Panel(DataModel model) {
        emaEditor.setText(model.getEnvEMA());
        envEditor.setText(model.getEnvEnvelopes());
        colorUpperEditor.setSelectedColor(model.getCurrentColorConfig().getTiENVUpperColor());
        colorLowerEditor.setSelectedColor(model.getCurrentColorConfig().getTiENVLowerColor());
        colorMiddleEditor.setSelectedColor(model.getCurrentColorConfig().getTiENVMiddleColor());
    }

    public void setFont() {

        Font font = SystemProperty.getSystemFont();
        Font font3 = new Font(font.getName(),Font.PLAIN,(int)(font.getSize()*autoResizeRatio));
        
        titleLabel.setFont(new Font(font.getName(), Font.BOLD, (int)((font.getSize() + 1)*autoResizeRatio)));

        envTipLabel.setFont(font3);
        emaTipLabel.setFont(font3);
        emaUnitTipLabel.setFont(font3);
        
        Font font2 = SystemProperty.getNumberFont();
        Font font4 = new Font(font2.getName(),Font.PLAIN,(int)(font2.getSize()*autoResizeRatio));
        envEditor.setFont(font4);
        emaEditor.setFont(font4);
        
        colorUpperTipLabel.setFont(font3);
        colorLowerTipLabel.setFont(font3);
        colorMiddleTipLabel.setFont(font3);
    }

    @Override
    public void changeText() {
        titleLabel.setText(SystemProperty.getResource("ENVJPanel.titleTip"));
        envTipLabel.setText(SystemProperty.getResource("ENVJPanel.argSetup.evnTip"));
        emaTipLabel.setText(SystemProperty.getResource("ENVJPanel.argSetup.emaTip"));
        emaUnitTipLabel.setText(SystemProperty.getResource("ENVJPanel.argSetup.emaUnitTip"));
        colorUpperTipLabel.setText(SystemProperty.getResource("ENVJPanel.colorSetup.upperTip"));
        colorLowerTipLabel.setText(SystemProperty.getResource("ENVJPanel.colorSetup.lowerTip"));
        colorMiddleTipLabel.setText(SystemProperty.getResource("ENVJPanel.colorSetup.middleTip"));
        colorEditPane.setBorder(BorderFactory.createTitledBorder(SystemProperty
                .getResource("ENVJPanel.colorSetup.title")));

        setFont();
    }

    public boolean CheckData() {
        String text1 = emaEditor.getText();
        String text2 = envEditor.getText();
        if (Util.isPureInteger(text1)) {
            if (text1.length() < 1 || text1.length() > 4 || text1.equals("0")) {
                Util.showMessageDialog(emaEditor, SystemProperty.getResource("BBJPanel.CheckData1.text"));
                javax.swing.SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        emaEditor.requestFocusInWindow();
                        emaEditor.selectAll();
                    }
                });
                return false;
            }
        } else {
            Util.showMessageDialog(emaEditor, SystemProperty.getResource("BBJPanel.CheckData2.text"));
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    emaEditor.requestFocusInWindow();
                    emaEditor.selectAll();
                }
            });
            return false;
        }
        if (!Util.isPureDouble(text2)) {
            Util.showMessageDialog(envEditor, SystemProperty.getResource("BBJPanel.CheckData4.text"));
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    envEditor.requestFocusInWindow();
                    envEditor.selectAll();
                }
            });
            return false;
        }
        return true;
    }
}
