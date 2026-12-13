package com.etnet.ui.chart;

import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.ButtonGroup;

import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.chart.resource.SystemProperty;

public class EditModeSetupJPanel extends BaseJPanel {

    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JCheckBox jCheckBox2;
    private javax.swing.JCheckBox jCheckBox3;
    private javax.swing.JCheckBox jCheckBox4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JRadioButton jRadioButton1;
    private javax.swing.JRadioButton jRadioButton2;
    private javax.swing.JRadioButton jRadioButton3;
    private javax.swing.JRadioButton jRadioButton4;
    private javax.swing.JRadioButton jRadioButton5;
    private javax.swing.JRadioButton jRadioButton6;
    /**
	 * 
	 */
    private static final long serialVersionUID = 1L;

    public EditModeSetupJPanel() {
        initComponents();
    }

    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jRadioButton1 = new javax.swing.JRadioButton();
        jRadioButton2 = new javax.swing.JRadioButton();
        jCheckBox1 = new javax.swing.JCheckBox();
        jCheckBox2 = new javax.swing.JCheckBox();
        jCheckBox3 = new javax.swing.JCheckBox();
        jCheckBox4 = new javax.swing.JCheckBox();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jRadioButton3 = new javax.swing.JRadioButton();
        jRadioButton4 = new javax.swing.JRadioButton();
        jRadioButton5 = new javax.swing.JRadioButton();
        jRadioButton6 = new javax.swing.JRadioButton();

        setName("EditModeSetupJPanel");

        jLabel1.setName("jLabel1");

        jPanel1.setName("jPanel1");

        jRadioButton1.setName("enable");

        jRadioButton2.setName("disable");

        jCheckBox1.setName("jCheckBox1");

        jCheckBox2.setName("jCheckBox2");

        jCheckBox3.setName("jCheckBox3");

        jCheckBox4.setName("jCheckBox4");

        jPanel2.setName("jPanel2");

        jLabel2.setName("jLabel2");

        jLabel3.setName("jLabel3");

        jRadioButton3.setName("trendSegment");

        jRadioButton4.setName("paralielSegment");

        jRadioButton5.setName("trandLine");

        jRadioButton6.setName("paralielTrandLine");

        GridBagLayout gridbag = new GridBagLayout();
        GridBagConstraints gc = new GridBagConstraints();
        setLayout(gridbag);

        // title
        buildConstraints(gc, 0, 0, 3, 1, 0, 0);
        gc.fill = GridBagConstraints.BOTH;
        gc.anchor = GridBagConstraints.WEST;
        gc.insets = new Insets(30, 15, 5, 10);
        gridbag.setConstraints(jLabel1, gc);
        this.add(jLabel1);

        // context
        buildConstraints(gc, 0, 1, 1, 1, 1, 0);
        gc.insets = new Insets(10, 15, 10, 50);
        gridbag.setConstraints(jPanel1, gc);
        this.add(jPanel1);

        buildConstraints(gc, 0, 2, 1, 1, 1, 0);
        gc.insets = new Insets(0, 15, 170, 50);
        gridbag.setConstraints(jPanel2, gc);
        this.add(jPanel2);

        GridBagLayout panel1gridbag = new GridBagLayout();
        GridBagConstraints panel1gc = new GridBagConstraints();
        this.jPanel1.setLayout(panel1gridbag);
        buildConstraints(panel1gc, 0, 0, 1, 1, 0, 0);
        panel1gc.fill = GridBagConstraints.BOTH;
        panel1gc.anchor = GridBagConstraints.WEST;
        panel1gc.insets = new Insets(5, 10, 5, 50);
        panel1gridbag.setConstraints(jRadioButton1, panel1gc);
        jPanel1.add(jRadioButton1);

        buildConstraints(panel1gc, 1, 0, 1, 1, 0, 0);
        panel1gc.insets = new Insets(5, 10, 5, 60);
        panel1gridbag.setConstraints(jRadioButton2, panel1gc);
        jPanel1.add(jRadioButton2);

        buildConstraints(panel1gc, 0, 1, 1, 1, 0, 0);
        panel1gc.insets = new Insets(0, 10, 5, 50);
        panel1gridbag.setConstraints(jCheckBox1, panel1gc);
        jPanel1.add(jCheckBox1);

        buildConstraints(panel1gc, 1, 1, 1, 1, 0, 0);
        panel1gc.insets = new Insets(0, 10, 5, 60);
        panel1gridbag.setConstraints(jCheckBox2, panel1gc);
        jPanel1.add(jCheckBox2);

        buildConstraints(panel1gc, 0, 2, 1, 1, 0, 0);
        panel1gc.insets = new Insets(0, 10, 5, 50);
        panel1gridbag.setConstraints(jCheckBox3, panel1gc);
        jPanel1.add(jCheckBox3);
        buildConstraints(panel1gc, 1, 2, 1, 1, 0, 0);
        panel1gc.insets = new Insets(0, 10, 1, 60);
        panel1gridbag.setConstraints(jCheckBox4, panel1gc);
        jPanel1.add(jCheckBox4);

        GridBagLayout panel2gridbag = new GridBagLayout();
        GridBagConstraints panel2gc = new GridBagConstraints();
        this.jPanel2.setLayout(panel2gridbag);
        buildConstraints(panel2gc, 0, 0, 1, 1, 0, 0);
        panel2gc.fill = GridBagConstraints.BOTH;
        panel2gc.anchor = GridBagConstraints.WEST;
        panel2gc.insets = new Insets(5, 10, 5, 10);
        panel2gridbag.setConstraints(jLabel2, panel2gc);
        jPanel2.add(jLabel2);

        buildConstraints(panel2gc, 1, 0, 1, 1, 0, 0);
        panel2gc.insets = new Insets(5, 10, 5, 10);
        panel2gridbag.setConstraints(jRadioButton3, panel2gc);
        jPanel2.add(jRadioButton3);

        buildConstraints(panel2gc, 2, 0, 1, 1, 0, 0);
        panel2gc.insets = new Insets(0, 10, 5, 10);
        panel2gridbag.setConstraints(jRadioButton5, panel2gc);
        jPanel2.add(jRadioButton5);

        buildConstraints(panel2gc, 0, 1, 1, 1, 0, 0);
        panel2gc.insets = new Insets(0, 10, 5, 10);
        panel2gridbag.setConstraints(jLabel3, panel2gc);
        jPanel2.add(jLabel3);

        buildConstraints(panel2gc, 1, 1, 1, 1, 0, 0);
        panel2gc.insets = new Insets(0, 10, 5, 10);
        panel2gridbag.setConstraints(jRadioButton4, panel2gc);
        jPanel2.add(jRadioButton4);
        buildConstraints(panel2gc, 2, 1, 1, 1, 0, 0);
        panel2gc.insets = new Insets(0, 10, 1, 10);
        panel2gridbag.setConstraints(jRadioButton6, panel2gc);
        jPanel2.add(jRadioButton6);

        changeText();
        setData2Panel(SystemProperty.getDefaultModel());
    }

    @Override
    public void setData2Model(DataModel model) {
        if (jRadioButton1.isSelected()) {
            model.setChartState(jRadioButton1.getName());
        }
        if (jRadioButton2.isSelected()) {
            model.setChartState(jRadioButton2.getName());
        }
        if (jRadioButton3.isSelected()) {
            model.setChartTreadLine(jRadioButton3.getName());
        }
        if (jRadioButton5.isSelected()) {
            model.setChartTreadLine(jRadioButton5.getName());
        }
        if (jRadioButton4.isSelected()) {
            model.setChartParalielLine(jRadioButton4.getName());
        }
        if (jRadioButton6.isSelected()) {
            model.setChartParalielLine(jRadioButton6.getName());
        }
        model.setChartOpen(jCheckBox1.isSelected());
        model.setChartMax(jCheckBox2.isSelected());
        model.setChartClose(jCheckBox3.isSelected());
        model.setChartMin(jCheckBox4.isSelected());
    }

    @Override
    public void setData2Panel(DataModel model) {
        if (jRadioButton1.getName().equals(model.getChartState())) {
            jRadioButton1.setSelected(true);
        }
        if (jRadioButton2.getName().equals(model.getChartState())) {
            jRadioButton2.setSelected(true);
        }
        if (jRadioButton3.getName().equals(model.getChartTreadLine())) {
            jRadioButton3.setSelected(true);
        }

        if (jRadioButton5.getName().equals(model.getChartTreadLine())) {
            jRadioButton5.setSelected(true);
        }
        if (jRadioButton4.getName().equals(model.getChartParalielLine())) {
            jRadioButton4.setSelected(true);
        }
        if (jRadioButton6.getName().equals(model.getChartParalielLine())) {
            jRadioButton6.setSelected(true);
        }

        this.jCheckBox1.setSelected(model.isChartOpen());
        this.jCheckBox2.setSelected(model.isChartMax());
        this.jCheckBox3.setSelected(model.isChartClose());
        this.jCheckBox4.setSelected(model.isChartMin());
    }

    public void setUIFont(Font font) {
        jLabel1.setFont(new Font(font.getName(), font.getStyle(), font.getSize() + 1));
        this.jLabel2.setFont(font);
        this.jLabel3.setFont(font);

        this.jPanel1.setFont(font);
        this.jPanel2.setFont(font);
        this.jRadioButton1.setFont(font);
        this.jRadioButton2.setFont(font);
        this.jRadioButton3.setFont(font);
        this.jRadioButton4.setFont(font);
        this.jRadioButton5.setFont(font);
        this.jRadioButton6.setFont(font);
        this.jCheckBox1.setFont(font);
        this.jCheckBox2.setFont(font);
        this.jCheckBox3.setFont(font);
        this.jCheckBox4.setFont(font);

    }

    @Override
    public void changeText() {
        ButtonGroup buttonGroup1 = new ButtonGroup();
        buttonGroup1.add(jRadioButton1);
        buttonGroup1.add(jRadioButton2);

        ButtonGroup buttonGroup2 = new ButtonGroup();
        buttonGroup2.add(jRadioButton3);
        buttonGroup2.add(jRadioButton5);

        ButtonGroup buttonGroup3 = new ButtonGroup();
        buttonGroup3.add(jRadioButton4);
        buttonGroup3.add(jRadioButton6);
        jRadioButton1
                .setText(SystemProperty.getResource(this.getName() + "." + this.jRadioButton1.getName() + ".text"));
        jRadioButton2
                .setText(SystemProperty.getResource(this.getName() + "." + this.jRadioButton2.getName() + ".text"));
        jRadioButton3
                .setText(SystemProperty.getResource(this.getName() + "." + this.jRadioButton3.getName() + ".text"));
        jRadioButton4
                .setText(SystemProperty.getResource(this.getName() + "." + this.jRadioButton4.getName() + ".text"));
        jRadioButton5
                .setText(SystemProperty.getResource(this.getName() + "." + this.jRadioButton5.getName() + ".text"));
        jRadioButton6
                .setText(SystemProperty.getResource(this.getName() + "." + this.jRadioButton6.getName() + ".text"));

        jLabel1.setText("<html><b>"
                + SystemProperty.getResource(this.getName() + "." + this.jLabel1.getName() + ".text") + "</b></html>");
        jLabel2.setText(SystemProperty.getResource(this.getName() + "." + this.jLabel2.getName() + ".text"));
        jLabel3.setText(SystemProperty.getResource(this.getName() + "." + this.jLabel3.getName() + ".text"));
        jCheckBox1.setText(SystemProperty.getResource(this.getName() + "." + this.jCheckBox1.getName() + ".text"));
        jCheckBox2.setText(SystemProperty.getResource(this.getName() + "." + this.jCheckBox2.getName() + ".text"));
        jCheckBox3.setText(SystemProperty.getResource(this.getName() + "." + this.jCheckBox3.getName() + ".text"));
        jCheckBox4.setText(SystemProperty.getResource(this.getName() + "." + this.jCheckBox4.getName() + ".text"));

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(SystemProperty.getResource(this.getName() + "."
                + this.jPanel1.getName() + ".TitledBorder")));
        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder(SystemProperty.getResource(this.getName() + "."
                + this.jPanel2.getName() + ".TitledBorder")));

        this.setUIFont(SystemProperty.getSystemFont());
    }
}
