package com.etnet.ui.chart;

import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.etnet.ui.chart.color.my.ColorButton;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.chart.resource.SystemProperty;

public class CompareChartPanel extends BaseJPanel {
    private static final long serialVersionUID = 1L;

    private JLabel titleLabel;

    private JPanel drawerColorEditPane;
    private JLabel lblMainLine;
    private JLabel lblLineOne;
    private JLabel lblLineTwo;
    private JLabel lblLineThree;
    private JLabel lblLineFour;
    private JLabel lineFive;
    private ColorButton mainLineColorEditor;
    private ColorButton oneLineColorEditor;
    private ColorButton twoLineColorEditor;
    private ColorButton threeLineColorEditor;
    private ColorButton fourLineColorEditor;
    private ColorButton fiveLineColorEditor;

    public CompareChartPanel() {
        initComponents();
        changeText();
        setData2Panel(SystemProperty.getDefaultModel());
    }

    private void initComponents() {
        titleLabel = new JLabel("title");

        drawerColorEditPane = createDrawerColorEditPane();

        TableLayout thisTableLayout = new TableLayout(new double[][] { { 368, TableLayout.FILL },
                { 5, 15, 15, 90, 15, TableLayout.FILL } });
        this.setLayout(thisTableLayout);
        this.add(titleLabel, "0, 1, LEFT, TOP");
        this.add(drawerColorEditPane, "0, 3");

    }

    private JPanel createDrawerColorEditPane() {
        lblMainLine = new JLabel("0");
        lblLineOne = new JLabel("1");
        lblLineTwo = new JLabel("2");
        lblLineThree = new JLabel("3");
        lblLineFour = new JLabel("4");
        lineFive = new JLabel("5");

        mainLineColorEditor = new ColorButton();
        oneLineColorEditor = new ColorButton();
        twoLineColorEditor = new ColorButton();
        threeLineColorEditor = new ColorButton();
        fourLineColorEditor = new ColorButton();
        fiveLineColorEditor = new ColorButton();

        double vGap = 5;
        double vRowHeight = 20;
        JPanel result = new JPanel(new TableLayout(new double[][] { { 10, 75, 98, 5, 75, 98, TableLayout.FILL },
                { 6, vRowHeight, vGap, vRowHeight, vGap, vRowHeight, TableLayout.FILL } }));
        result.add(lblMainLine, "1, 1");
        result.add(lblLineOne, "1, 3");
        result.add(lblLineTwo, "1, 5");

        result.add(lblLineThree, "4, 1");
        result.add(lblLineFour, "4, 3");
        result.add(lineFive, "4, 5");

        result.add(mainLineColorEditor, "2, 1");
        result.add(oneLineColorEditor, "2, 3");
        result.add(twoLineColorEditor, "2, 5");

        result.add(threeLineColorEditor, "5, 1");
        result.add(fourLineColorEditor, "5, 3");
        result.add(fiveLineColorEditor, "5, 5");

        result.setBorder(BorderFactory.createTitledBorder(""));

        return result;
    }

    @Override
    public void setData2Model(DataModel model) {
        model.setColorLineMain(mainLineColorEditor.getSelectedColor());
        model.setColorLineOne(oneLineColorEditor.getSelectedColor());
        model.setColorLineTwo(twoLineColorEditor.getSelectedColor());
        model.setColorLineThree(threeLineColorEditor.getSelectedColor());
        model.setColorLineFour(fourLineColorEditor.getSelectedColor());
        model.setColorLineFive(fiveLineColorEditor.getSelectedColor());
    }

    @Override
    public void setData2Panel(DataModel model) {
        mainLineColorEditor.setSelectedColor(model.getColorLineMain());
        oneLineColorEditor.setSelectedColor(model.getColorLineOne());
        twoLineColorEditor.setSelectedColor(model.getColorLineTwo());
        threeLineColorEditor.setSelectedColor(model.getColorLineThree());
        fourLineColorEditor.setSelectedColor(model.getColorLineFour());
        fiveLineColorEditor.setSelectedColor(model.getColorLineFive());
    }

    @Override
    public void changeText() {
        titleLabel.setText(SystemProperty.getResource("ChartSetJPanel.JTreeNode20.text"));

        lblMainLine.setText(SystemProperty.getResource("CompareChartPanel.Line.Main"));
        lblLineOne.setText(SystemProperty.getResource("CompareChartPanel.Line.One"));
        lblLineTwo.setText(SystemProperty.getResource("CompareChartPanel.Line.Two"));
        lblLineThree.setText(SystemProperty.getResource("CompareChartPanel.Line.Three"));
        lblLineFour.setText(SystemProperty.getResource("CompareChartPanel.Line.Four"));
        lineFive.setText(SystemProperty.getResource("CompareChartPanel.Line.Five"));

        setFont();
    }

    public void setFont() {
        Font font = SystemProperty.getSystemFont();

        titleLabel.setFont(new Font(font.getName(), Font.BOLD, font.getSize() + 1));

        lblMainLine.setFont(font);
        lblLineOne.setFont(font);
        lblLineTwo.setFont(font);
        lblLineThree.setFont(font);
        lblLineFour.setFont(font);
        lineFive.setFont(font);
    }

}
