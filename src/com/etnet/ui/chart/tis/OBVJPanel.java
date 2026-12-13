package com.etnet.ui.chart.tis;

import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;

import com.etnet.client.IQController;
import com.etnet.ui.chart.BaseJPanel;
import com.etnet.ui.chart.TableLayout;
import com.etnet.ui.chart.color.my.ColorButton;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.chart.resource.SystemProperty;

public class OBVJPanel extends BaseJPanel {
    private static final long serialVersionUID = 1L;
    double autoResizeRatio = IQController.monitorRatio;

    public OBVJPanel() {
        initComponents();
        changeText();
        setData2Panel(SystemProperty.getDefaultModel());
    }

    private JLabel titleLabel;
    private JPanel parameterEditPane;
    private JPanel colorEditPane;
    private JRadioButton weightCloseOpt;
    private JRadioButton closeOpt;
    private JLabel colorOBVTipLabel;
    private ColorButton colorOBVEditor;

    private void initComponents() {
        titleLabel = new JLabel("title");

        parameterEditPane = createParameterSetupPane();
        colorEditPane = createColorSetupPane();

        TableLayout thisLayout = new TableLayout(new double[][] { { 25*autoResizeRatio, 370*autoResizeRatio, TableLayout.FILL },
                { 25*autoResizeRatio, 25*autoResizeRatio, 25*autoResizeRatio, 45*autoResizeRatio, 15*autoResizeRatio, 50*autoResizeRatio, TableLayout.FILL } });
        this.setLayout(thisLayout);
        this.add(titleLabel, "1, 1, LEFT, Top");
        this.add(parameterEditPane, "1, 3");
        this.add(colorEditPane, "1, 5");
    }

    private JPanel createParameterSetupPane() {
        weightCloseOpt = new JRadioButton();
        closeOpt = new JRadioButton();
        ButtonGroup obvOptBtnGp = new ButtonGroup();
        obvOptBtnGp.add(weightCloseOpt);
        obvOptBtnGp.add(closeOpt);
        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, 250*autoResizeRatio, TableLayout.FILL },
                { 0, 20*autoResizeRatio, 5*autoResizeRatio, 20*autoResizeRatio, TableLayout.FILL } }));
        result.add(weightCloseOpt, "1, 1");
        result.add(closeOpt, "1, 3");
        return result;
    }

    private JPanel createColorSetupPane() {
        colorOBVTipLabel = new JLabel();
        colorOBVEditor = new ColorButton();
        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, 150*autoResizeRatio, 100*autoResizeRatio, TableLayout.FILL },
                { 0, 20*autoResizeRatio, TableLayout.FILL } }));
        result.add(colorOBVTipLabel, "1, 1");
        result.add(colorOBVEditor, "2, 1");
        return result;
    }

    @Override
    public void setData2Model(DataModel model) {
        if (weightCloseOpt.isSelected()) {
            model.setObvPrice(true);
        }
        if (closeOpt.isSelected()) {
            model.setObvPrice(false);
        }
        model.getCurrentColorConfig().setTiOBVObvColor(colorOBVEditor.getSelectedColor());
    }

    @Override
    public void setData2Panel(DataModel model) {
        if (model.isObvPrice()) {
            weightCloseOpt.setSelected(true);
        } else {
            closeOpt.setSelected(true);
        }
        colorOBVEditor.setSelectedColor(model.getCurrentColorConfig().getTiOBVObvColor());
    }

    public void setFont() {

    	Font font = SystemProperty.getSystemFont();
        Font font3 = new Font(font.getName(),Font.PLAIN,(int)(font.getSize()*autoResizeRatio));
         
        titleLabel.setFont(new Font(font.getName(), Font.BOLD, (int)((font.getSize() + 1)*autoResizeRatio)));

        weightCloseOpt.setFont(font3);
        closeOpt.setFont(font3);
        colorOBVTipLabel.setFont(font3);
    }

    @Override
    public void changeText() {
        titleLabel.setText(SystemProperty.getResource("OBVJPanel.titleTip"));
        weightCloseOpt.setText(SystemProperty.getResource("OBVJPanel.argSetup.WeightedClosingPriceOptTip"));
        closeOpt.setText(SystemProperty.getResource("OBVJPanel.argSetup.ClosingPriceOptTip"));
        colorOBVTipLabel.setText(SystemProperty.getResource("OBVJPanel.colorSetup.obvTip"));
        colorEditPane.setBorder(BorderFactory.createTitledBorder(SystemProperty
                .getResource("OBVJPanel.colorSetup.title")));
        setFont();
    }
}
