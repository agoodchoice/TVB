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
import com.etnet.ui.util.InputChceck;

enum RsiType {
    TOP, BOTTOM
};

public class RSIJPanel extends BaseJPanel {

    private SubRSIJPanel rsiPanel1 = new SubRSIJPanel(RsiType.TOP);
    private SubRSIJPanel rsiPanel2 = new SubRSIJPanel(RsiType.BOTTOM);
    private JLabel titleLabel;
    double autoResizeRatio = IQController.monitorRatio;

    public RSIJPanel() {
        initComponents();
        changeText();
        setData2Panel(SystemProperty.getDefaultModel());
    }

    private void initComponents() {
        titleLabel = new JLabel("titleLabel");

        TableLayout thisLayout = new TableLayout(new double[][] { { 25*autoResizeRatio, 370*autoResizeRatio, TableLayout.FILL },
                { 25*autoResizeRatio, 25*autoResizeRatio, 1*autoResizeRatio, TableLayout.FILL, 1*autoResizeRatio, TableLayout.FILL, 50*autoResizeRatio } });
        this.setLayout(thisLayout);
        this.add(titleLabel, "1, 1, LEFT, TOP");
        this.add(rsiPanel1, "1, 3, LEFT, TOP");
        this.add(rsiPanel2, "1, 5, LEFT, TOP");

    }

    public void changeText() {

        titleLabel.setText(SystemProperty.getResource("RSIJPanel.titleTip"));

        rsiPanel1.changeText();
        rsiPanel2.changeText();

        this.setFont();
    }

    public boolean CheckData() {
        boolean reVal1 = rsiPanel1.CheckData();
        boolean reVal2 = false;
        if (reVal1) {
            reVal2 = rsiPanel2.CheckData();
        }
        return reVal1 && reVal2;
    }

    public void setData2Model(DataModel model) {
        rsiPanel1.setData2Model(model);
        rsiPanel2.setData2Model(model);
    }

    public void setData2Panel(DataModel model) {

        rsiPanel1.setData2Panel(model);
        rsiPanel2.setData2Panel(model);
    }

    public void setFont() {
    	Font font = SystemProperty.getSystemFont();
        Font font3 = new Font(font.getName(),Font.PLAIN,(int)(font.getSize()*autoResizeRatio));
         
        titleLabel.setFont(new Font(font.getName(), Font.BOLD, (int)((font.getSize() + 1)*autoResizeRatio)));

        rsiPanel1.setFont();
        rsiPanel2.setFont();
    }
}

class SubRSIJPanel extends BaseJPanel {

    private RsiType type = RsiType.TOP;
    private JCheckBox rsiCheckBox;
    private JLabel titleLabel;
    private JPanel parametherEditPane;
    private JPanel colorEditPane;
    private JLabel intervalsTipLabel;
    private JCheckBox addSmaToRsiOpt;
    private JLabel smaTipLabel;
    private JTextField intervalsEditor;
    private JTextField smaEditor;
    private JLabel colorRsiTipLabel;
    private JLabel colorSmaTipLabel;
    private ColorButton colorRsiEditor;
    private ColorButton colorSmaEditor;
    double autoResizeRatio = IQController.monitorRatio;

    public SubRSIJPanel(RsiType type) {
        this.type = type;
        initComponents();
        changeText();
        setData2Panel(SystemProperty.getDefaultModel());
    }

    private void initComponents() {
        rsiCheckBox = new JCheckBox("RSI");
        titleLabel = new JLabel("subTitleLabel");

        parametherEditPane = createParameterEditPane();
        colorEditPane = createColorEditPane();

        TableLayout thisLayout = new TableLayout(new double[][] { { 1*autoResizeRatio, 370*autoResizeRatio, TableLayout.FILL },
                { 15*autoResizeRatio, 15*autoResizeRatio, 5*autoResizeRatio, 45*autoResizeRatio, 15*autoResizeRatio, 75*autoResizeRatio, TableLayout.FILL } });
        this.setLayout(thisLayout);
        this.add(rsiCheckBox, "1, 1, LEFT, TOP");
        this.add(titleLabel, "1, 1, LEFT, TOP");
        this.add(parametherEditPane, "1, 3");
        this.add(colorEditPane, "1, 5");

        // To control use a Checkbox or Lable to Show on the screen. Request is changed by BA.
        if (this.type == RsiType.TOP) {
            titleLabel.setVisible(true);
            rsiCheckBox.setVisible(false);

            rsiCheckBox.setSelected(true);
            rsiCheckBox.setEnabled(false);
        } else {
            titleLabel.setVisible(false);
            rsiCheckBox.setVisible(true);
        }
    }

    private JPanel createParameterEditPane() {
        intervalsTipLabel = new JLabel();
        addSmaToRsiOpt = new JCheckBox("opt");
        smaTipLabel = new JLabel();
        intervalsEditor = new JTextField();
        smaEditor = new JTextField();
        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, 150*autoResizeRatio, 70*autoResizeRatio, 30*autoResizeRatio, 50*autoResizeRatio, TableLayout.FILL },
                { 0, 20*autoResizeRatio, 5*autoResizeRatio, 20*autoResizeRatio, TableLayout.FILL } }));
        result.add(intervalsTipLabel, "1, 1");
        result.add(intervalsEditor, "2, 1, 3, 1");
        result.add(addSmaToRsiOpt, "1, 3");
        result.add(smaTipLabel, "2, 3");
        result.add(smaEditor, "3, 3, 4, 3");
        return result;
    }

    private JPanel createColorEditPane() {
        colorRsiTipLabel = new JLabel();
        colorSmaTipLabel = new JLabel();
        colorRsiEditor = new ColorButton();
        colorSmaEditor = new ColorButton();
        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, 150*autoResizeRatio, 100*autoResizeRatio, TableLayout.FILL },
                { 0, 20*autoResizeRatio, 5*autoResizeRatio, 20*autoResizeRatio, TableLayout.FILL } }));
        result.add(colorRsiTipLabel, "1, 1");
        result.add(colorSmaTipLabel, "1, 3");
        result.add(colorRsiEditor, "2, 1");
        result.add(colorSmaEditor, "2, 3");
        return result;
    }

    @Override
    public void setData2Model(DataModel model) {
        if (this.type == RsiType.TOP) {

            model.setRsi1(rsiCheckBox.isSelected());
            model.setRsiIntervals(intervalsEditor.getText());
            model.setRsiSMA(smaEditor.getText());
            model.setRsiAddSMA(addSmaToRsiOpt.isSelected());

            model.getCurrentColorConfig().setTiRSIRsiColor(colorRsiEditor.getSelectedColor());
            model.getCurrentColorConfig().setTiRSISma5Color(colorSmaEditor.getSelectedColor());
        } else {
            model.setRsi2(rsiCheckBox.isSelected());
            model.setRsiIntervals2(intervalsEditor.getText());

            model.setRsiSMA2(smaEditor.getText());

            if (model.getRsi2()) {
                model.setRsiAddSMA2(addSmaToRsiOpt.isSelected());
            } else {
                model.setRsiAddSMA2(false);
            }

            model.getCurrentColorConfig().setTiRSIRsiColor2(colorRsiEditor.getSelectedColor());
            model.getCurrentColorConfig().setTiRSISma5Color2(colorSmaEditor.getSelectedColor());
        }
    }

    public void setData2Panel(DataModel model) {
        if (this.type == RsiType.TOP) {
            rsiCheckBox.setSelected(model.getRsi1());

            intervalsEditor.setText(model.getRsiIntervals());
            smaEditor.setText(model.getRsiSMA());
            addSmaToRsiOpt.setSelected(model.isRsiAddSMA());

            colorRsiEditor.setSelectedColor(model.getCurrentColorConfig().getTiRSIRsiColor());
            colorSmaEditor.setSelectedColor(model.getCurrentColorConfig().getTiRSISma5Color());
        } else {
            rsiCheckBox.setSelected(model.getRsi2());
            intervalsEditor.setText(model.getRsiIntervals2());
            smaEditor.setText(model.getRsiSMA2());
            addSmaToRsiOpt.setSelected(model.isRsiAddSMA2());

            colorRsiEditor.setSelectedColor(model.getCurrentColorConfig().getTiRSIRsiColor2());
            colorSmaEditor.setSelectedColor(model.getCurrentColorConfig().getTiRSISma5Color2());
        }
    }

    public void setFont() {
    	
        Font font = SystemProperty.getSystemFont();
        Font font5 = new Font(font.getName(),Font.PLAIN,(int)(font.getSize()*autoResizeRatio));

        // titleLabel.setFont(new Font(font.getName(), Font.BOLD, font.getSize() + 1));
        rsiCheckBox.setFont(font5);
        titleLabel.setFont(font5);

        intervalsTipLabel.setFont(font5);
        addSmaToRsiOpt.setFont(font5);
        smaTipLabel.setFont(font5);
        
        Font font2 = SystemProperty.getNumberFont();
        Font font4 = new Font(font2.getName(),Font.PLAIN,(int)(font2.getSize()*autoResizeRatio));
        intervalsEditor.setFont(font4);
        smaEditor.setFont(font4);
        
        colorRsiTipLabel.setFont(font5);
        colorSmaTipLabel.setFont(font5);
    }

    @Override
    public void changeText() {
        if (type == RsiType.TOP) {
            rsiCheckBox.setText(SystemProperty.getResource("RSIJPanel.subTitleTip"));
            titleLabel.setText(SystemProperty.getResource("RSIJPanel.subTitleTip"));
            smaTipLabel.setText(SystemProperty.getResource("RSIJPanel.argSetup.smaTip"));
            colorRsiTipLabel.setText(SystemProperty.getResource("RSIJPanel.colorSetup.rsiTip"));
            colorSmaTipLabel.setText(SystemProperty.getResource("RSIJPanel.colorSetup.smaTip"));
        } else {
            rsiCheckBox.setText(SystemProperty.getResource("RSIJPanel.subTitleTip2"));
            titleLabel.setText(SystemProperty.getResource("RSIJPanel.subTitleTip2"));
            smaTipLabel.setText(SystemProperty.getResource("RSIJPanel.argSetup.smaTip2"));
            colorRsiTipLabel.setText(SystemProperty.getResource("RSIJPanel.colorSetup.rsiTip2"));
            colorSmaTipLabel.setText(SystemProperty.getResource("RSIJPanel.colorSetup.smaTip2"));
        }

        intervalsTipLabel.setText(SystemProperty.getResource("RSIJPanel.argSetup.intervalsTip"));// OK in common
        addSmaToRsiOpt.setText(SystemProperty.getResource("RSIJPanel.argSetup.addSmaToRsiOpt"));// OK in common

        colorEditPane.setBorder(BorderFactory.createTitledBorder(SystemProperty
                .getResource("RSIJPanel.colorSetup.title")));

        setFont();
    }

    public boolean CheckData() {

        boolean retIntervals = InputChceck.checkNumbicalInput(intervalsEditor);
        boolean retSma = false;
        if (retIntervals) {
            retSma = InputChceck.checkNumbicalInput(smaEditor);
        }

        return retIntervals && retSma;
    }
}
