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

public class ROCJPanel extends BaseJPanel {
    private static final long serialVersionUID = 1L;
    double autoResizeratio = IQController.monitorRatio;

    public ROCJPanel() {
        initComponents();
        changeText();
        setData2Panel(SystemProperty.getDefaultModel());
    }

    private JLabel titleLabel;
    private JPanel parametherEditPane;
    private JPanel colorEditPane;
    private JLabel intervalsTipLabel;
    private JTextField intervalsEditor;
    private JLabel colorRocTipLabel;
    private ColorButton colorRocEditor;

    private void initComponents() {
        titleLabel = new JLabel("titleLabel");

        parametherEditPane = createParameterEditPane();
        colorEditPane = createColorEditPane();

        TableLayout thisLayout = new TableLayout(new double[][] { { 25*autoResizeratio, 370*autoResizeratio, TableLayout.FILL },
                { 25*autoResizeratio, 15*autoResizeratio, 25*autoResizeratio, 20*autoResizeratio, 15*autoResizeratio, 50*autoResizeratio, TableLayout.FILL } });
        this.setLayout(thisLayout);
        this.add(titleLabel, "1, 1, LEFT, TOP");
        this.add(parametherEditPane, "1, 3");
        this.add(colorEditPane, "1, 5");
    }

    private JPanel createParameterEditPane() {
        intervalsTipLabel = new JLabel();
        intervalsEditor = new JTextField();
        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeratio, 150*autoResizeratio, 100*autoResizeratio, TableLayout.FILL },
                { 0, 20*autoResizeratio, TableLayout.FILL } }));
        result.add(intervalsTipLabel, "1, 1");
        result.add(intervalsEditor, "2, 1");
        return result;
    }

    private JPanel createColorEditPane() {
        colorRocTipLabel = new JLabel();
        colorRocEditor = new ColorButton();
        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeratio, 150*autoResizeratio, 100*autoResizeratio, TableLayout.FILL },
                { 0, 20*autoResizeratio, TableLayout.FILL } }));
        result.add(colorRocTipLabel, "1, 1");
        result.add(colorRocEditor, "2, 1");
        return result;
    }

    public void setData2Model(DataModel model) {
        model.setRocIntervals(intervalsEditor.getText());

        model.getCurrentColorConfig().setTiROCRocColor(colorRocEditor.getSelectedColor());
    }

    public void setData2Panel(DataModel model) {
        intervalsEditor.setText(model.getRocIntervals());

        colorRocEditor.setSelectedColor(model.getCurrentColorConfig().getTiROCRocColor());
    }

    public void setFont() {
    	Font font = SystemProperty.getSystemFont();
        Font font3 = new Font(font.getName(),Font.PLAIN,(int)(font.getSize()*autoResizeratio));
         
        titleLabel.setFont(new Font(font.getName(), Font.BOLD, (int)((font.getSize() + 1)*autoResizeratio)));

        intervalsTipLabel.setFont(font3);
        
        Font font2 = SystemProperty.getNumberFont();
        Font font4 = new Font(font2.getName(),Font.PLAIN,(int)(font2.getSize()*autoResizeratio));
        intervalsEditor.setFont(font4);
        
        colorRocTipLabel.setFont(font3);
    }

    @Override
    public void changeText() {
        titleLabel.setText(SystemProperty.getResource("ROCJPanel.titleTip"));
        intervalsTipLabel.setText(SystemProperty.getResource("ROCJPanel.argSetup.intervalsTip"));
        colorRocTipLabel.setText(SystemProperty.getResource("ROCJPanel.colorSetup.rocTip"));
        colorEditPane.setBorder(BorderFactory.createTitledBorder(SystemProperty
                .getResource("ROCJPanel.colorSetup.title")));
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
