package com.etnet.ui.chart.tis;

import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import com.etnet.client.IQController;
import com.etnet.ui.chart.BaseJPanel;
import com.etnet.ui.chart.TableLayout;
import com.etnet.ui.chart.color.my.ColorButton;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.chart.resource.SystemProperty;
import com.etnet.ui.formatter.Util;

public class VOLJPanel extends BaseJPanel {
    private static final long serialVersionUID = 1L;
    double autoResizeRatio = IQController.monitorRatio;

    public VOLJPanel() {
        initComponents();
        changeText();
        setData2Panel(SystemProperty.getDefaultModel());
    }

    private JLabel titleLabel;
    private JPanel parametherEditPane;
    private JPanel colorEditPane;
    private JCheckBox addSmaToVolOpt;
    private JLabel smaTipLabel;
    private JTextField smaEditor;
    private JLabel colorSmaTipLabel;
    private JLabel colorVolInMainChartTipLabel;
    private ColorButton colorSmaEditor;
    private ColorButton colorVolInMainChartEditor;

    private void initComponents() {
        titleLabel = new JLabel("titleLabel");

        parametherEditPane = createParameterEditPane();
        colorEditPane = createColorEditPane();

        TableLayout thisLayout = new TableLayout(new double[][] { { 25*autoResizeRatio, 370*autoResizeRatio, TableLayout.FILL },
                { 25*autoResizeRatio, 15*autoResizeRatio, 25*autoResizeRatio, 20*autoResizeRatio, 15*autoResizeRatio, 75*autoResizeRatio, TableLayout.FILL } });
        this.setLayout(thisLayout);
        this.add(titleLabel, "1, 1, LEFT, TOP");
        this.add(parametherEditPane, "1, 3");
        this.add(colorEditPane, "1, 5");
    }

    private JPanel createParameterEditPane() {
        addSmaToVolOpt = new JCheckBox();
        smaTipLabel = new JLabel();
        smaEditor = new JTextField();
        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, 150*autoResizeRatio, 50*autoResizeRatio, 100*autoResizeRatio, TableLayout.FILL },
                { 0, 20*autoResizeRatio, TableLayout.FILL } }));
        result.add(addSmaToVolOpt, "1, 1");
        result.add(smaTipLabel, "2, 1");
        result.add(smaEditor, "3, 1");
        return result;
    }

    private JPanel createColorEditPane() {
        colorSmaTipLabel = new JLabel();
        colorVolInMainChartTipLabel = new JLabel();
        colorSmaEditor = new ColorButton();
        colorVolInMainChartEditor = new ColorButton();
        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, 150*autoResizeRatio, 100*autoResizeRatio, TableLayout.FILL },
                { 0, 20*autoResizeRatio, 5*autoResizeRatio, 20*autoResizeRatio, TableLayout.FILL } }));
        result.add(colorSmaTipLabel, "1, 1");
        result.add(colorVolInMainChartTipLabel, "1, 3");
        result.add(colorSmaEditor, "2, 1");
        result.add(colorVolInMainChartEditor, "2, 3");
        return result;
    }

    @Override
    public void setData2Model(DataModel model) {
        model.setVolSMA(smaEditor.getText());
        model.setVolAddSMA(addSmaToVolOpt.isSelected());

        model.getCurrentColorConfig().setTiVOLAvg5Color(colorSmaEditor.getSelectedColor());
        model.getCurrentColorConfig().setTiVOLInMainColor(colorVolInMainChartEditor.getSelectedColor());
    }

    public void setData2Panel(DataModel model) {
        smaEditor.setText(model.getVolSMA());
        addSmaToVolOpt.setSelected(model.isVolAddSMA());

        colorSmaEditor.setSelectedColor(model.getCurrentColorConfig().getTiVOLAvg5Color());
        colorVolInMainChartEditor.setSelectedColor(model.getCurrentColorConfig().getTiVOLInMainColor());
    }

    public void setFont() {
    	Font font = SystemProperty.getSystemFont();
        Font font3 = new Font(font.getName(),Font.PLAIN,(int)(font.getSize()*autoResizeRatio));
        
        titleLabel.setFont(new Font(font.getName(), Font.BOLD, (int)((font.getSize() + 1)*autoResizeRatio)));

        addSmaToVolOpt.setFont(font3);
        smaTipLabel.setFont(font3);
        
        Font font2 = SystemProperty.getNumberFont();
        Font font4 = new Font(font2.getName(),Font.PLAIN,(int)(font2.getSize()*autoResizeRatio));
        smaEditor.setFont(font4);
        colorSmaTipLabel.setFont(font3);
        colorVolInMainChartTipLabel.setFont(font3);
    }

    @Override
    public void changeText() {
        titleLabel.setText(SystemProperty.getResource("VOLJPanel.titleTip"));
        addSmaToVolOpt.setText(SystemProperty.getResource("VOLJPanel.argSetup.addSMATOVolOpt"));
        smaTipLabel.setText(SystemProperty.getResource("VOLJPanel.argSetup.smaTip"));
        colorSmaTipLabel.setText(SystemProperty.getResource("VOLJPanel.colorSetup.smaTip"));
        colorVolInMainChartTipLabel.setText(SystemProperty.getResource("VOLJPanel.colorSetup.volInMainChartTip"));
        colorEditPane.setBorder(BorderFactory.createTitledBorder(SystemProperty
                .getResource("VOLJPanel.colorSetup.title")));

        setFont();
    }

    public boolean CheckData() {
        String text2 = smaEditor.getText();

        if (Util.isPureInteger(text2)) {
            if (text2.length() < 1 || text2.length() > 4 || text2.equals("0")) {
                Util.showMessageDialog(smaEditor, SystemProperty.getResource("BBJPanel.CheckData1.text"));
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        smaEditor.requestFocusInWindow();
                        smaEditor.selectAll();
                    }
                });
                return false;
            }
        } else {
            Util.showMessageDialog(smaEditor, SystemProperty.getResource("BBJPanel.CheckData2.text"));
            SwingUtilities.invokeLater(new Runnable() {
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
