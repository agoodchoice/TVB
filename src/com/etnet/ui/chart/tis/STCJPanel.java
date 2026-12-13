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
import com.etnet.ui.util.InputChceck;

enum StcType {
    TOP, BOTTOM
};

public class STCJPanel extends BaseJPanel {

    private SubSTCJPanel topPanel = new SubSTCJPanel(StcType.TOP);
    private SubSTCJPanel bottomPanel = new SubSTCJPanel(StcType.BOTTOM);
    static JLabel titleLabel;
    double autoResizeRatio = IQController.monitorRatio;

    public STCJPanel() {
        initComponents();
        changeText();
        setData2Panel(SystemProperty.getDefaultModel());
        

    }

    private void initComponents() {
        titleLabel = new JLabel("titleLabel");

        TableLayout thisLayout = new TableLayout(new double[][] { { 25*autoResizeRatio, 370*autoResizeRatio, TableLayout.FILL },
                { 25*autoResizeRatio, 15*autoResizeRatio, 1*autoResizeRatio, TableLayout.FILL, 1*autoResizeRatio, TableLayout.FILL, 50*autoResizeRatio } });
        this.setLayout(thisLayout);
        this.add(titleLabel, "1, 1, LEFT, TOP");
        this.add(topPanel, "1, 3, LEFT, TOP");
        this.add(bottomPanel, "1, 5, LEFT, TOP");
        setFont();

    }

    public void changeText() {
        titleLabel.setText(SystemProperty.getResource("STCJPanel.titleTip"));

        topPanel.changeText();
        bottomPanel.changeText();
    }

    public void setFont() {
  
        Font font = SystemProperty.getSystemFont();
        Font font5 = new Font(font.getName(),Font.PLAIN,(int)(font.getSize()*autoResizeRatio));
        
        titleLabel.setFont(new Font(font.getName(), Font.BOLD, (int)((font.getSize() + 1)*autoResizeRatio)));
       
       

        topPanel.setFont();
        bottomPanel.setFont();
    }

    public boolean CheckData() {
        boolean reVal1 = topPanel.CheckData();
        boolean reVal2 = false;
        if (reVal1) {
            reVal2 = bottomPanel.CheckData();
        }
        return reVal1 && reVal2;
    }

    public void setData2Model(DataModel model) {
        topPanel.setData2Model(model);
        bottomPanel.setData2Model(model);
    }

    public void setData2Panel(DataModel model) {
        topPanel.setData2Panel(model);
        bottomPanel.setData2Panel(model);
    }
}

class SubSTCJPanel extends BaseJPanel {

    private StcType type = StcType.TOP;

    private JLabel titleLabel2;
    private JPanel parametherEditPane;
    private JPanel colorEditPane;
    private JLabel pKTipLabel;
    private JLabel pDTipLabel;
    // private JLabel pSKTipLabel;
    // private JLabel pSDTipLabel;
    private JTextField pKEditor;
    private JTextField pDEditor;
    // private JTextField pSKEditor;
    // private JTextField pSDEditor;
    // private JRadioButton typeFastOpt;
    // private JRadioButton typeSlowOpt;
    private JLabel colorPKAndPSKTipLabel;
    private JLabel colorPDAndPSDTipLabel;
    private ColorButton colorPKAndPSKEditor;
    private ColorButton colorPDAndPSDEditor;
    double autoResizeRatio = IQController.monitorRatio;

    public SubSTCJPanel(StcType type) {
        this.type = type;
        initComponents();
        changeText();
        setData2Panel(SystemProperty.getDefaultModel());
    }

    private void initComponents() {

        titleLabel2 = new JLabel("subTitleLabel");

        parametherEditPane = createParameterEditPane();
        colorEditPane = createColorEditPane();

        TableLayout thisLayout = new TableLayout(new double[][] { { 1*autoResizeRatio, 370*autoResizeRatio, TableLayout.FILL },
                { 15*autoResizeRatio, 15*autoResizeRatio, 5*autoResizeRatio, 45*autoResizeRatio, 15*autoResizeRatio, 75*autoResizeRatio, TableLayout.FILL } });
        this.setLayout(thisLayout);
        this.add(titleLabel2, "1, 1, LEFT, TOP");
        this.add(parametherEditPane, "1, 3");
        this.add(colorEditPane, "1, 5");
    }

    private JPanel createParameterEditPane() {
        pKTipLabel = new JLabel();
        pDTipLabel = new JLabel();

        pKEditor = new JTextField();
        pDEditor = new JTextField();

        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, 50*autoResizeRatio, 70*autoResizeRatio, 30*autoResizeRatio, 50*autoResizeRatio, TableLayout.FILL },
                { 0, 20*autoResizeRatio, 5*autoResizeRatio, 20*autoResizeRatio, TableLayout.FILL } }));
        result.add(pKTipLabel, "1, 1");
        result.add(pKEditor, "2, 1");

        result.add(pDTipLabel, "1, 3");
        result.add(pDEditor, "2, 3");

        return result;
    }

    private JPanel createColorEditPane() {
        colorPKAndPSKTipLabel = new JLabel();
        colorPDAndPSDTipLabel = new JLabel();
        colorPKAndPSKEditor = new ColorButton();
        colorPDAndPSDEditor = new ColorButton();
        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, 150*autoResizeRatio, 100*autoResizeRatio, TableLayout.FILL },
                { 0, 20*autoResizeRatio, 5*autoResizeRatio, 20*autoResizeRatio, TableLayout.FILL } }));
        result.add(colorPKAndPSKTipLabel, "1, 1");
        result.add(colorPDAndPSDTipLabel, "1, 3");
        result.add(colorPKAndPSKEditor, "2, 1");
        result.add(colorPDAndPSDEditor, "2, 3");
        return result;
    }

    @Override
    public void setData2Model(DataModel model) {
        if (this.type == StcType.TOP) {
            model.setStck(pKEditor.getText());
            model.setStcd(pDEditor.getText());

            model.getCurrentColorConfig().setTiSTCSkColor(colorPKAndPSKEditor.getSelectedColor());
            model.getCurrentColorConfig().setTiSTCSdColor(colorPDAndPSDEditor.getSelectedColor());

        } else {
            model.setStcsk(pKEditor.getText());
            model.setStcsd(pDEditor.getText());

            model.getCurrentColorConfig().setTiSTCSkColor2(colorPKAndPSKEditor.getSelectedColor());
            model.getCurrentColorConfig().setTiSTCSdColor2(colorPDAndPSDEditor.getSelectedColor());
        }
    }

    @Override
    public void setData2Panel(DataModel model) {
        if (this.type == StcType.TOP) {
            pKEditor.setText(model.getStck());
            pDEditor.setText(model.getStcd());

            colorPKAndPSKEditor.setSelectedColor(model.getCurrentColorConfig().getTiSTCSkColor());
            colorPDAndPSDEditor.setSelectedColor(model.getCurrentColorConfig().getTiSTCSdColor());

        } else {
            pKEditor.setText(model.getStcsk());
            pDEditor.setText(model.getStcsd());

            colorPKAndPSKEditor.setSelectedColor(model.getCurrentColorConfig().getTiSTCSkColor2());
            colorPDAndPSDEditor.setSelectedColor(model.getCurrentColorConfig().getTiSTCSdColor2());
        }
    }

    public void setFont() {
    	Font font = SystemProperty.getSystemFont();
   
        Font font6 = new Font(font.getName(),Font.PLAIN,(int)(font.getSize()*autoResizeRatio));
        titleLabel2.setFont(font6);

        pKTipLabel.setFont(font6);
        pDTipLabel.setFont(font6);

        pKEditor.setFont(font6);
        pDEditor.setFont(font6);

        colorPKAndPSKTipLabel.setFont(font6);
        colorPDAndPSDTipLabel.setFont(font6);
    }

    @Override
    public void changeText() {

        if (this.type == StcType.TOP) {
            titleLabel2.setText(SystemProperty.getResource("STCJPanel.fastSTC"));

            pKTipLabel.setText(SystemProperty.getResource("STCJPanel.argSetup.pKTip"));
            pDTipLabel.setText(SystemProperty.getResource("STCJPanel.argSetup.pDTip"));

            colorPKAndPSKTipLabel.setText(SystemProperty.getResource("STCJPanel.colorSetup.pKTip"));
            colorPDAndPSDTipLabel.setText(SystemProperty.getResource("STCJPanel.colorSetup.pDTip"));

        } else {
            titleLabel2.setText(SystemProperty.getResource("STCJPanel.slowSTC"));

            pKTipLabel.setText(SystemProperty.getResource("STCJPanel.argSetup.pSKTip"));
            pDTipLabel.setText(SystemProperty.getResource("STCJPanel.argSetup.pSDTip"));

            colorPKAndPSKTipLabel.setText(SystemProperty.getResource("STCJPanel.colorSetup.pSKTip"));
            colorPDAndPSDTipLabel.setText(SystemProperty.getResource("STCJPanel.colorSetup.pSDTip"));
        }

        colorEditPane.setBorder(BorderFactory.createTitledBorder(SystemProperty
                .getResource("STCJPanel.colorSetup.title")));

        setFont();
    }

    public boolean CheckData() {

        boolean retIntervals = InputChceck.checkNumbicalInput(pKEditor);

        boolean retSma = false;
        if (retIntervals) {
            retSma = InputChceck.checkNumbicalInput(pDEditor);
        }

        return retIntervals && retSma;

    }
}
