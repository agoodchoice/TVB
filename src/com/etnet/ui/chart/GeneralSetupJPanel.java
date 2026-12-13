package com.etnet.ui.chart;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;

import javax.swing.ButtonGroup;
import javax.swing.JPanel;

import com.etnet.client.IQController;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.chart.resource.SystemProperty;
import com.etnet.ui.chart.resource.DataModel.ETChartPanelConfig;

public class GeneralSetupJPanel extends BaseJPanel {

    private javax.swing.JComboBox jComboBox1;
    private javax.swing.JComboBox jComboBox10;
    private javax.swing.JComboBox jComboBox2;
    private javax.swing.JComboBox jComboBox3;
    private javax.swing.JComboBox jComboBox4;
    private javax.swing.JComboBox jComboBox5;
    private javax.swing.JComboBox jComboBox6;
    private javax.swing.JComboBox jComboBox7;
    private javax.swing.JComboBox jComboBox8;
    private javax.swing.JComboBox jComboBox9;
    private JPanel jPanel1;
    private JPanel jPanel2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JRadioButton jRadioButton1;
    private javax.swing.JRadioButton jRadioButton2;
    private javax.swing.JRadioButton jRadioButton3;
    double autoResizeRatio = IQController.monitorRatio;
    /**
	 * 
	 */
    private static final long serialVersionUID = 1L;

    public GeneralSetupJPanel() {
        initComponents();
    }

    private void initComponents() {
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jComboBox1 = createComboBox();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jRadioButton1 = new javax.swing.JRadioButton();
        jComboBox2 = createComboBox();
        jRadioButton2 = new javax.swing.JRadioButton();
        jRadioButton3 = new javax.swing.JRadioButton();
        jLabel5 = new javax.swing.JLabel();
        jComboBox3 = createComboBox();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jComboBox4 = createComboBox();
        jComboBox5 = createComboBox();
        jComboBox6 = createComboBox();
        jComboBox7 = createComboBox();
        jComboBox8 = createComboBox();
        jComboBox9 = createComboBox();
        jComboBox10 = createComboBox();
        jPanel1 = new JPanel();
        jPanel2 = new JPanel();

        setName("GeneralSetupJPanel");
        jLabel1.setName("jLabel1");
        jLabel2.setName("jLabel2");
        jLabel3.setName("jLabel3");
        jLabel4.setName("jLabel4");
        jLabel5.setName("jLabel5");

        jRadioButton1.setName("fully_adjusted");
        jRadioButton2.setName("partial");
        jRadioButton3.setName("non_adjusted");
        ButtonGroup buttonGroup = new ButtonGroup();
        buttonGroup.add(jRadioButton1);
        buttonGroup.add(jRadioButton2);
        buttonGroup.add(jRadioButton3);
        jComboBox4.setPreferredSize(new Dimension((int)(200*autoResizeRatio), (int)(25*autoResizeRatio)));
        jComboBox5.setPreferredSize(new Dimension((int)(200*autoResizeRatio), (int)(25*autoResizeRatio)));
        jComboBox6.setPreferredSize(new Dimension((int)(200*autoResizeRatio), (int)(25*autoResizeRatio)));
        jComboBox7.setPreferredSize(new Dimension((int)(200*autoResizeRatio), (int)(25*autoResizeRatio)));
        jComboBox8.setPreferredSize(new Dimension((int)(200*autoResizeRatio), (int)(25*autoResizeRatio)));
        jComboBox9.setPreferredSize(new Dimension((int)(200*autoResizeRatio), (int)(25*autoResizeRatio)));
        jComboBox10.setPreferredSize(new Dimension((int)(200*autoResizeRatio), (int)(25*autoResizeRatio)));

        jLabel6.setName("jLabel6");
        jLabel7.setName("jLabel7");
        jLabel8.setName("jLabel8");
        jLabel9.setName("jLabel9");
        jLabel10.setName("jLabel10");
        jLabel11.setName("jLabel11");
        jLabel12.setName("jLabel12");
        jLabel13.setName("jLabel13");
        jLabel14.setName("jLabel14");
        jComboBox1.setName("jComboBox1");
        jComboBox2.setName("jComboBox2");
        jComboBox3.setName("jComboBox3");
        jComboBox4.setName("jComboBox4");
        jComboBox5.setName("jComboBox5");
        jComboBox6.setName("jComboBox6");
        jComboBox7.setName("jComboBox7");
        jComboBox8.setName("jComboBox8");
        jComboBox9.setName("jComboBox9");
        jComboBox10.setName("jComboBox10");

        this.setLayout(new TableLayout(new double[][] { { 15*autoResizeRatio, TableLayout.FILL },
                { 25*autoResizeRatio, 20*autoResizeRatio, 25*autoResizeRatio, 0, 270*autoResizeRatio, TableLayout.FILL } }));

        this.add(jLabel1, "1, 1, Left, CENTER");
        // this.add(jPanel1, "1, 3, LEFT, TOP");
        this.add(jPanel2, "1, 4, LEFT, TOP");

        // GridBagLayout gridbag = new GridBagLayout();
        // GridBagConstraints gc = new GridBagConstraints();
        // jPanel1.setLayout(gridbag);
        //
        // buildConstraints(gc, 0, 0, 2, 1, 0, 0);
        // gc.fill = GridBagConstraints.BOTH;
        // gc.anchor = GridBagConstraints.WEST;
        // gc.insets = new Insets(10, 10, 10, 10);
        // gridbag.setConstraints(jLabel1, gc);
        // jPanel1.add(jLabel1);
        //
        // buildConstraints(gc, 0, 1, 1, 1, 0, 0);
        // gc.insets = new Insets(0, 10, 5, 10);
        // gridbag.setConstraints(jLabel2, gc);
        // jPanel1.add(jLabel2);
        //
        // buildConstraints(gc, 1, 1, 1, 1, 0, 0);
        // gc.insets = new Insets(0, 1, 5, 10);
        // gridbag.setConstraints(jComboBox1, gc);
        // jPanel1.add(jComboBox1);
        //
        // buildConstraints(gc, 0, 2, 1, 1, 0, 0);
        // gc.insets = new Insets(0, 10, 5, 10);
        // gridbag.setConstraints(jLabel3, gc);
        // jPanel1.add(jLabel3);
        //
        // buildConstraints(gc, 1, 2, 3, 1, 0, 0);
        // gc.insets = new Insets(0, 1, 0, 10);
        // gridbag.setConstraints(jRadioButton1, gc);
        // jPanel1.add(jRadioButton1);
        //
        // buildConstraints(gc, 1, 3, 3, 1, 0, 0);
        // gc.insets = new Insets(0, 1, 0, 10);
        // gridbag.setConstraints(jRadioButton2, gc);
        // jPanel1.add(jRadioButton2);
        //
        // buildConstraints(gc, 1, 4, 3, 1, 0, 0);
        // gc.insets = new Insets(0, 1, 0, 0);
        // gridbag.setConstraints(jRadioButton3, gc);
        // jPanel1.add(jRadioButton3);
        // JLabel blank = new JLabel("  ");
        // blank.setPreferredSize(new Dimension(100, 5));
        // buildConstraints(gc, 1, 5, 3, 1, 0, 0);
        // gc.insets = new Insets(0, 1, 0, 220);
        // gridbag.setConstraints(blank, gc);
        // jPanel1.add(blank);

        jPanel2.setLayout(new TableLayout(new double[][] { { 5*autoResizeRatio, 60*autoResizeRatio, 10*autoResizeRatio, 90*autoResizeRatio, 10*autoResizeRatio, 80*autoResizeRatio, 120*autoResizeRatio, TableLayout.FILL },
                { 0*autoResizeRatio, 20*autoResizeRatio, 5*autoResizeRatio, 25*autoResizeRatio, 5*autoResizeRatio, 25*autoResizeRatio, 5*autoResizeRatio, 25*autoResizeRatio,
        	5*autoResizeRatio, 25*autoResizeRatio, 5*autoResizeRatio, 25*autoResizeRatio, 5*autoResizeRatio, 25*autoResizeRatio, 5*autoResizeRatio, 25*autoResizeRatio,
        	5*autoResizeRatio, 25*autoResizeRatio, 10*autoResizeRatio } }));

        jPanel2.add(jLabel4, "1, 1, 3, 1, LEFT, Top");

        jPanel2.add(jComboBox2, "1, 3, 3, 3, CENTER, CENTER");

        jPanel2.add(jLabel5, "5, 3");

        jPanel2.add(jComboBox3, "6, 3");

        jPanel2.add(jLabel6, "1, 5, LEFT, CENTER");

        jPanel2.add(jLabel8, "3, 5");

        jPanel2.add(jComboBox4, "5, 5, 6, 5");

        jPanel2.add(jLabel9, "3, 7");

        jPanel2.add(jComboBox5, "5, 7, 6, 7");

        jPanel2.add(jLabel10, "3, 9");

        jPanel2.add(jComboBox6, "5, 9, 6, 9");

        jPanel2.add(jLabel7, "1, 11, LEFT, CENTER");

        jPanel2.add(jLabel11, "3, 11");

        jPanel2.add(jComboBox7, "5, 11, 6, 11");

        jPanel2.add(jLabel12, "3, 13");

        jPanel2.add(jComboBox8, "5, 13, 6, 13");

        jPanel2.add(jLabel13, "3, 15");

        jPanel2.add(jComboBox9, "5, 15, 6, 15");

        jPanel2.add(jLabel14, "3, 17");

        jPanel2.add(jComboBox10, "5, 17, 6, 17");

        ItemListener itemListener = new ItemListener() {

            public void itemStateChanged(ItemEvent e) {
                if (isAppChangeItemState || e.getStateChange() != ItemEvent.SELECTED) {
                    return;
                }
                if (e.getSource() == jComboBox2) {
                    // set which config to show
                    if (jComboBox2.getSelectedIndex() == 0) {
                        if (jComboBox2.getItemCount() == 1) {
                            setChartConfig(chartConfig4);
                        } else {
                            setChartConfig(chartConfig1);
                        }
                    } else if (jComboBox2.getSelectedIndex() == 1) {
                        setChartConfig(chartConfig2);
                    } else {
                        setChartConfig(chartConfig3);
                    }
                    return;
                }
                // if config changed, we must know which config changed.
                DataModel.ETChartPanelConfig curConfig = null;
                if (jComboBox2.getSelectedIndex() == 0) {
                    if (jComboBox2.getItemCount() == 1) {
                        curConfig = chartConfig4;
                    } else {
                        curConfig = chartConfig1;
                    }
                } else if (jComboBox2.getSelectedIndex() == 1) {
                    curConfig = chartConfig2;
                } else if (jComboBox2.getSelectedIndex() == 2) {
                    curConfig = chartConfig3;
                }
                if (curConfig == null) {
                    return;
                }

                // set value to the selected config
                if (e.getSource() == jComboBox3) {
                    curConfig.setChartStyle(jComboBox3.getSelectedIndex());
                } else if (e.getSource() == jComboBox4) {
                    curConfig.setMainTI1(jComboBox4.getSelectedIndex());
                } else if (e.getSource() == jComboBox5) {
                    curConfig.setMainTI2(jComboBox5.getSelectedIndex());
                } else if (e.getSource() == jComboBox6) {
                    curConfig.setMainTI3(jComboBox6.getSelectedIndex());
                } else if (e.getSource() == jComboBox7) {
                    curConfig.setAddTI1(jComboBox7.getSelectedIndex());
                } else if (e.getSource() == jComboBox8) {
                    curConfig.setAddTI2(jComboBox8.getSelectedIndex());
                } else if (e.getSource() == jComboBox9) {
                    curConfig.setAddTI3(jComboBox9.getSelectedIndex());
                } else if (e.getSource() == jComboBox10) {
                    curConfig.setAddTI4(jComboBox10.getSelectedIndex());
                }
            }

        };
        jComboBox2.addItemListener(itemListener);
        jComboBox3.addItemListener(itemListener);
        jComboBox4.addItemListener(itemListener);
        jComboBox5.addItemListener(itemListener);
        jComboBox6.addItemListener(itemListener);
        jComboBox7.addItemListener(itemListener);
        jComboBox8.addItemListener(itemListener);
        jComboBox9.addItemListener(itemListener);
        jComboBox10.addItemListener(itemListener);
        changeText();
        
        setData2Panel(SystemProperty.getDefaultModel());
    }

    @Override
    public void setData2Model(DataModel model) {
        if (jRadioButton1.isSelected()) {
            model.setGdata(jRadioButton1.getName());
        }
        if (jRadioButton2.isSelected()) {
            model.setGdata(jRadioButton2.getName());
        }
        if (jRadioButton3.isSelected()) {
            model.setGdata(jRadioButton3.getName());
        }
        // model.setGbgColor(jComboBox1.getSelectedIndex());
        if (jComboBox2.getItemCount() == 1) {
            model.setGchart(3);
        } else {
            model.setGchart(jComboBox2.getSelectedIndex());
        }
        model.setChartPanelConfig1(chartConfig1);
        model.setChartPanelConfig2(chartConfig2);
        model.setChartPanelConfig3(chartConfig3);
        model.setChartPanelConfig4(chartConfig4);

    }

    DataModel.ETChartPanelConfig chartConfig1;
    DataModel.ETChartPanelConfig chartConfig2;
    DataModel.ETChartPanelConfig chartConfig3;
    DataModel.ETChartPanelConfig chartConfig4;

    @Override
    public void setData2Panel(DataModel model) {
        // jComboBox1.setSelectedIndex(model.getGbgColor());
        if (jRadioButton1.getName().equals(model.getGdata())) {
            jRadioButton1.setSelected(true);
        }
        if (jRadioButton2.getName().equals(model.getGdata())) {
            jRadioButton2.setSelected(true);
        }
        if (jRadioButton3.getName().equals(model.getGdata())) {
            jRadioButton3.setSelected(true);
        }
        isAppChangeItemState = true;
        if (model.getGchart() < 3) {
            jComboBox2.setModel(new javax.swing.DefaultComboBoxModel(new String[] {
                    SystemProperty.getResource(this.getName() + "." + this.jComboBox2.getName() + ".item0"),
                    SystemProperty.getResource(this.getName() + "." + this.jComboBox2.getName() + ".item1"),
                    SystemProperty.getResource(this.getName() + "." + this.jComboBox2.getName() + ".item2") }));
            jComboBox2.setSelectedIndex(model.getGchart());
        } else {
            jComboBox2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { SystemProperty.getResource(this
                    .getName()
                    + "." + this.jComboBox2.getName() + ".item3") }));
            jComboBox2.setSelectedIndex(0);
        }
        chartConfig1 = ((DataModel) model).getChartPanelConfig1();
        chartConfig2 = ((DataModel) model).getChartPanelConfig2();
        chartConfig3 = ((DataModel) model).getChartPanelConfig3();
        chartConfig4 = ((DataModel) model).getChartPanelConfig4();
        isAppChangeItemState = false;
        if (model.getGchart() == 0) {
            setChartConfig(chartConfig1);
        } else if (model.getGchart() == 1) {
            setChartConfig(chartConfig2);
        } else if (model.getGchart() == 2) {
            setChartConfig(chartConfig3);
        } else if (model.getGchart() == 3) {
            setChartConfig(chartConfig4);
        }

    }

    private boolean isAppChangeItemState = false;

    private void setChartConfig(ETChartPanelConfig chartConfig) {
        if (chartConfig == null) {
            return;
        }
        isAppChangeItemState = true;
        jComboBox3.setSelectedIndex(chartConfig.getChartStyle());
        jComboBox4.setSelectedIndex(chartConfig.getMainTI1());
        jComboBox5.setSelectedIndex(chartConfig.getMainTI2());
        jComboBox6.setSelectedIndex(chartConfig.getMainTI3());
        jComboBox7.setSelectedIndex(chartConfig.getAddTI1());
        jComboBox8.setSelectedIndex(chartConfig.getAddTI2());
        jComboBox9.setSelectedIndex(chartConfig.getAddTI3());
        jComboBox10.setSelectedIndex(chartConfig.getAddTI4());
        isAppChangeItemState = false;
    }

    public void setUIFont(Font font) {
        jLabel1.setFont(new Font(font.getName(), Font.BOLD, (int)((font.getSize() + 1))));
        this.setFont(font);
        jLabel2.setFont(font);
        jLabel3.setFont(font);
        jLabel4.setFont(new Font(font.getName(), Font.BOLD, (int)(font.getSize())));
        jLabel5.setFont(font);
        jLabel6.setFont(font);
        jLabel7.setFont(font);
        jLabel8.setFont(font);
        jLabel9.setFont(font);
        jLabel10.setFont(font);
        jLabel11.setFont(font);
        jLabel12.setFont(font);
        jLabel13.setFont(font);
        jLabel14.setFont(font);
        Font font2 = new Font(font.getName(), font.getStyle(), (int)((font.getSize() - 1)));
        jComboBox1.setFont(font2);
        jComboBox2.setFont(font2);
        jComboBox3.setFont(font2);
        jComboBox4.setFont(font2);
        jComboBox5.setFont(font2);
        jComboBox6.setFont(font2);
        jComboBox7.setFont(font2);
        jComboBox8.setFont(font2);
        jComboBox9.setFont(font2);
        jComboBox10.setFont(font2);
        jRadioButton1.setFont(font);
        jRadioButton2.setFont(font);
        jRadioButton3.setFont(font);
    }

    @Override
    public void changeText() {
        isAppChangeItemState = true;
        jLabel1.setText(SystemProperty.getResource(this.getName() + "." + this.jLabel1.getName() + ".text"));
        jLabel2.setText(SystemProperty.getResource(this.getName() + "." + this.jLabel2.getName() + ".text"));
        jLabel3.setText(SystemProperty.getResource(this.getName() + "." + this.jLabel3.getName() + ".text"));
        jLabel4.setText(SystemProperty.getResource(this.getName() + "." + this.jLabel4.getName() + ".text"));
        jLabel5.setText(SystemProperty.getResource(this.getName() + "." + this.jLabel5.getName() + ".text"));
        jLabel6.setText("<html><u>"
                + SystemProperty.getResource(this.getName() + "." + this.jLabel6.getName() + ".text") + "</u></html>");
        jLabel7.setText("<html><u>"
                + SystemProperty.getResource(this.getName() + "." + this.jLabel7.getName() + ".text") + "</u></html>");
        jLabel8.setText(SystemProperty.getResource(this.getName() + "." + this.jLabel8.getName() + ".text"));
        jLabel9.setText(SystemProperty.getResource(this.getName() + "." + this.jLabel9.getName() + ".text"));
        jLabel10.setText(SystemProperty.getResource(this.getName() + "." + this.jLabel10.getName() + ".text"));
        jLabel11.setText(SystemProperty.getResource(this.getName() + "." + this.jLabel11.getName() + ".text"));
        jLabel12.setText(SystemProperty.getResource(this.getName() + "." + this.jLabel12.getName() + ".text"));
        jLabel13.setText(SystemProperty.getResource(this.getName() + "." + this.jLabel13.getName() + ".text"));
        jLabel14.setText(SystemProperty.getResource(this.getName() + "." + this.jLabel14.getName() + ".text"));

        jRadioButton1
                .setText(SystemProperty.getResource(this.getName() + "." + this.jRadioButton1.getName() + ".text"));
        jRadioButton2
                .setText(SystemProperty.getResource(this.getName() + "." + this.jRadioButton2.getName() + ".text"));
        jRadioButton3
                .setText(SystemProperty.getResource(this.getName() + "." + this.jRadioButton3.getName() + ".text"));

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel(new String[] {
                SystemProperty.getResource(this.getName() + "." + this.jComboBox1.getName() + ".item0"),
                SystemProperty.getResource(this.getName() + "." + this.jComboBox1.getName() + ".item1") }));
        jComboBox1.setSelectedIndex(1);

        if (jComboBox2.getItemCount() == 1) {
            jComboBox2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { SystemProperty.getResource(this
                    .getName()
                    + "." + this.jComboBox2.getName() + ".item3") }));
        } else {
            jComboBox2.setModel(new javax.swing.DefaultComboBoxModel(new String[] {
                    SystemProperty.getResource(this.getName() + "." + this.jComboBox2.getName() + ".item0"),
                    SystemProperty.getResource(this.getName() + "." + this.jComboBox2.getName() + ".item1"),
                    SystemProperty.getResource(this.getName() + "." + this.jComboBox2.getName() + ".item2") }));
        }

        jComboBox3.setModel(new javax.swing.DefaultComboBoxModel(new String[] {
                SystemProperty.getResource(this.getName() + "." + this.jComboBox3.getName() + ".item0"),
                SystemProperty.getResource(this.getName() + "." + this.jComboBox3.getName() + ".item1"),
                SystemProperty.getResource(this.getName() + "." + this.jComboBox3.getName() + ".item2"),
                SystemProperty.getResource(this.getName() + "." + this.jComboBox3.getName() + ".item3") }));
        jComboBox3.setSelectedIndex(2);

        String jcombobox4Item0 = SystemProperty
                .getResource(this.getName() + "." + this.jComboBox4.getName() + ".item0");
        String jcombobox4Item1 = SystemProperty
                .getResource(this.getName() + "." + this.jComboBox4.getName() + ".item1");
        String jcombobox4Item2 = SystemProperty
                .getResource(this.getName() + "." + this.jComboBox4.getName() + ".item2");
        String jcombobox4Item3 = SystemProperty
                .getResource(this.getName() + "." + this.jComboBox4.getName() + ".item3");
        String jcombobox4Item4 = SystemProperty
                .getResource(this.getName() + "." + this.jComboBox4.getName() + ".item4");
        String jcombobox4Item5 = SystemProperty
                .getResource(this.getName() + "." + this.jComboBox4.getName() + ".item5");
        String jcombobox4Item6 = SystemProperty
                .getResource(this.getName() + "." + this.jComboBox4.getName() + ".item6");
        jComboBox4.setModel(new javax.swing.DefaultComboBoxModel(new String[] { jcombobox4Item0, jcombobox4Item1,
                jcombobox4Item2, jcombobox4Item3, jcombobox4Item4, jcombobox4Item5 }));
        jComboBox4.setSelectedIndex(1);

        jComboBox5.setModel(new javax.swing.DefaultComboBoxModel(new String[] { jcombobox4Item0, jcombobox4Item1,
                jcombobox4Item2, jcombobox4Item3, jcombobox4Item4, jcombobox4Item5 }));
        jComboBox5.setSelectedIndex(1);

        jComboBox6.setModel(new javax.swing.DefaultComboBoxModel(new String[] { jcombobox4Item0, jcombobox4Item1,
                jcombobox4Item2, jcombobox4Item3, jcombobox4Item4, jcombobox4Item5 }));
        jComboBox6.setSelectedIndex(1);

        String jcombobox7Item0 = SystemProperty
                .getResource(this.getName() + "." + this.jComboBox7.getName() + ".item0");
        String jcombobox7Item1 = SystemProperty
                .getResource(this.getName() + "." + this.jComboBox7.getName() + ".item1");
        String jcombobox7Item2 = SystemProperty
                .getResource(this.getName() + "." + this.jComboBox7.getName() + ".item2");
        String jcombobox7Item3 = SystemProperty
                .getResource(this.getName() + "." + this.jComboBox7.getName() + ".item3");
        String jcombobox7Item4 = SystemProperty
                .getResource(this.getName() + "." + this.jComboBox7.getName() + ".item4");
        String jcombobox7Item5 = SystemProperty
                .getResource(this.getName() + "." + this.jComboBox7.getName() + ".item5");
        String jcombobox7Item6 = SystemProperty
                .getResource(this.getName() + "." + this.jComboBox7.getName() + ".item6");
        String jcombobox7Item7 = SystemProperty
                .getResource(this.getName() + "." + this.jComboBox7.getName() + ".item7");
        String jcombobox7Item8 = SystemProperty
                .getResource(this.getName() + "." + this.jComboBox7.getName() + ".item8");
        String jcombobox7Item9 = SystemProperty
                .getResource(this.getName() + "." + this.jComboBox7.getName() + ".item9");
        String jcombobox7Item10 = SystemProperty.getResource(this.getName() + "." + this.jComboBox7.getName()
                + ".item10");
        String jcombobox7Item11 = SystemProperty.getResource(this.getName() + "." + this.jComboBox7.getName()
                + ".item11");

        String jcombobox7Item12 = SystemProperty.getResource(this.getName() + "." + this.jComboBox7.getName()
                + ".item12");

        jComboBox7.setModel(new javax.swing.DefaultComboBoxModel(new String[] { jcombobox7Item0, jcombobox7Item1,
                jcombobox7Item2, jcombobox7Item3, jcombobox7Item4, jcombobox7Item5, jcombobox7Item6, jcombobox7Item7,
                jcombobox7Item8, jcombobox7Item9, jcombobox7Item10, jcombobox7Item11, jcombobox7Item12 }));
        jComboBox7.setSelectedIndex(6);

        jComboBox8.setModel(new javax.swing.DefaultComboBoxModel(new String[] { jcombobox7Item0, jcombobox7Item1,
                jcombobox7Item2, jcombobox7Item3, jcombobox7Item4, jcombobox7Item5, jcombobox7Item6, jcombobox7Item7,
                jcombobox7Item8, jcombobox7Item9, jcombobox7Item10, jcombobox7Item11, jcombobox7Item12 }));
        jComboBox8.setSelectedIndex(6);

        jComboBox9.setModel(new javax.swing.DefaultComboBoxModel(new String[] { jcombobox7Item0, jcombobox7Item1,
                jcombobox7Item2, jcombobox7Item3, jcombobox7Item4, jcombobox7Item5, jcombobox7Item6, jcombobox7Item7,
                jcombobox7Item8, jcombobox7Item9, jcombobox7Item10, jcombobox7Item11, jcombobox7Item12 }));

        jComboBox9.setSelectedIndex(6);
        jComboBox10.setModel(new javax.swing.DefaultComboBoxModel(new String[] { jcombobox7Item0, jcombobox7Item1,
                jcombobox7Item2, jcombobox7Item3, jcombobox7Item4, jcombobox7Item5, jcombobox7Item6, jcombobox7Item7,
                jcombobox7Item8, jcombobox7Item9, jcombobox7Item10, jcombobox7Item11, jcombobox7Item12 }));
        jComboBox10.setSelectedIndex(6);

        Font font2=SystemProperty.getSystemFont();
        setUIFont(new Font(font2.getName(),Font.PLAIN,(int)((font2.getSize()+1)*autoResizeRatio)));
        isAppChangeItemState = false;

    }

}
