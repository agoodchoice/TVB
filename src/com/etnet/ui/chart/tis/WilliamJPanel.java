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

public class WilliamJPanel extends BaseJPanel {
    private static final long serialVersionUID = 1L;
    double autoResizeRatio = IQController.monitorRatio;

    public WilliamJPanel() {
        initComponents();
        changeText();
        setData2Panel(SystemProperty.getDefaultModel());
    }

    private JLabel titleLabel;
    private JPanel parametherEditPane;
    private JPanel colorEditPane;
    private JLabel intervalsTipLabel;
    private JCheckBox addSmaToWilliamOpt;
    private JLabel smaTipLabel;
    private JTextField intervalsEditor;
    private JTextField smaEditor;
    private JLabel colorWilliamRTipLabel;
    private JLabel colorSmaTipLabel;
    private ColorButton colorWilliamREditor;
    private ColorButton colorSmaEditor;

    private void initComponents() {
        titleLabel = new JLabel("titleLabel");

        parametherEditPane = createParameterEditPane();
        colorEditPane = createColorEditPane();

        TableLayout thisLayout = new TableLayout(new double[][] { { 25*autoResizeRatio, 370*autoResizeRatio, TableLayout.FILL },
                { 25*autoResizeRatio, 15*autoResizeRatio, 25*autoResizeRatio, 45*autoResizeRatio, 15*autoResizeRatio, 75*autoResizeRatio, TableLayout.FILL } });
        this.setLayout(thisLayout);
        this.add(titleLabel, "1, 1, LEFT, TOP");
        this.add(parametherEditPane, "1, 3");
        this.add(colorEditPane, "1, 5");
    }

    private JPanel createParameterEditPane() {
        intervalsTipLabel = new JLabel();
        addSmaToWilliamOpt = new JCheckBox("opt");
        smaTipLabel = new JLabel();
        intervalsEditor = new JTextField();
        smaEditor = new JTextField();
        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, 150*autoResizeRatio, 50*autoResizeRatio, 50*autoResizeRatio, 50*autoResizeRatio, 50*autoResizeRatio, TableLayout.FILL },
                { 0, 20*autoResizeRatio, 5*autoResizeRatio, 20*autoResizeRatio, TableLayout.FILL } }));
        result.add(intervalsTipLabel, "1, 1");
        result.add(intervalsEditor, "2, 1, 3, 1");
        result.add(addSmaToWilliamOpt, "1, 3, 2, 3");
        result.add(smaTipLabel, "3, 3");
        result.add(smaEditor, "4, 3, 5, 3");
        return result;
    }

    private JPanel createColorEditPane() {
        colorWilliamRTipLabel = new JLabel();
        colorSmaTipLabel = new JLabel();
        colorWilliamREditor = new ColorButton();
        colorSmaEditor = new ColorButton();
        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, 150*autoResizeRatio, 100*autoResizeRatio, TableLayout.FILL },
                { 0, 20*autoResizeRatio, 5*autoResizeRatio, 20*autoResizeRatio, TableLayout.FILL } }));
        result.add(colorWilliamRTipLabel, "1, 1");
        result.add(colorSmaTipLabel, "1, 3");
        result.add(colorWilliamREditor, "2, 1");
        result.add(colorSmaEditor, "2, 3");
        return result;
    }

    @Override
    public void setData2Model(DataModel model) {
        model.setWilliamIntervals(intervalsEditor.getText());
        model.setWilliamSMA(smaEditor.getText());
        model.setWilliamAddSMA(addSmaToWilliamOpt.isSelected());

        model.getCurrentColorConfig().setTiWILLIAMRColor(colorWilliamREditor.getSelectedColor());
        model.getCurrentColorConfig().setTiWILLIAMSma5Color(colorSmaEditor.getSelectedColor());
    }

    @Override
    public void setData2Panel(DataModel model) {
        intervalsEditor.setText(model.getWilliamIntervals());
        smaEditor.setText(model.getWilliamSMA());
        addSmaToWilliamOpt.setSelected(model.isWilliamAddSMA());

        colorWilliamREditor.setSelectedColor(model.getCurrentColorConfig().getTiWILLIAMRColor());
        colorSmaEditor.setSelectedColor(model.getCurrentColorConfig().getTiWILLIAMSma5Color());
    }

    public void setFont() {
    	Font font = SystemProperty.getSystemFont();
        Font font3 = new Font(font.getName(),Font.PLAIN,(int)(font.getSize()*autoResizeRatio));
        
        titleLabel.setFont(new Font(font.getName(), Font.BOLD, (int)((font.getSize() + 1)*autoResizeRatio)));

        intervalsTipLabel.setFont(font3);
        addSmaToWilliamOpt.setFont(font3);
        smaTipLabel.setFont(font3);
        
        Font font2 = SystemProperty.getNumberFont();
        Font font4 = new Font(font2.getName(),Font.PLAIN,(int)(font2.getSize()*autoResizeRatio));
        intervalsEditor.setFont(font4);
        smaEditor.setFont(font4);
        
        colorWilliamRTipLabel.setFont(font3);
        colorSmaTipLabel.setFont(font3);
    }

    @Override
    public void changeText() {
        titleLabel.setText(SystemProperty.getResource("WilliamJPanel.titleTip"));
        intervalsTipLabel.setText(SystemProperty.getResource("WilliamJPanel.argSetup.intervalsTip"));
        addSmaToWilliamOpt.setText(SystemProperty.getResource("WilliamJPanel.argSetup.addSmaToWilliamOpt"));
        smaTipLabel.setText(SystemProperty.getResource("WilliamJPanel.argSetup.smaTip"));
        colorWilliamRTipLabel.setText(SystemProperty.getResource("WilliamJPanel.colorSetup.williamRTip"));
        colorSmaTipLabel.setText(SystemProperty.getResource("WilliamJPanel.colorSetup.smaTip"));
        colorEditPane.setBorder(BorderFactory.createTitledBorder(SystemProperty
                .getResource("WilliamJPanel.colorSetup.title")));

        setFont();
    }

    public boolean CheckData() {
        String text1 = intervalsEditor.getText();
        String text2 = smaEditor.getText();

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

        if (Util.isPureInteger(text2)) {
            if (text2.length() < 1 || text2.length() > 4 || text2.equals("0")) {
                Util.showMessageDialog(smaEditor, SystemProperty.getResource("BBJPanel.CheckData1.text"));
                javax.swing.SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        smaEditor.requestFocusInWindow();
                        smaEditor.selectAll();
                    }
                });
                return false;
            }
        } else {
            Util.showMessageDialog(smaEditor, SystemProperty.getResource("BBJPanel.CheckData2.text"));
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    smaEditor.requestFocusInWindow();
                    smaEditor.selectAll();
                }
            });
            return false;
        }
        return true;
    }

}
