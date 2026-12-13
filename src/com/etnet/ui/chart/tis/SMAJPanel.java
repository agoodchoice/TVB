package com.etnet.ui.chart.tis;

import java.awt.Dimension;
import java.awt.Font;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.etnet.client.IQController;
import com.etnet.ui.chart.BaseJPanel;
import com.etnet.ui.chart.LimitedDocument;
import com.etnet.ui.chart.TableLayout;
import com.etnet.ui.chart.color.my.ColorButton;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.chart.resource.SystemProperty;
import com.etnet.ui.formatter.Util;

public class SMAJPanel extends BaseJPanel {

    private JPanel parametherEditPane;
    private JPanel colorEditPane;

    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JCheckBox jCheckBox2;
    private javax.swing.JCheckBox jCheckBox3;
    private javax.swing.JCheckBox jCheckBox4;
    private javax.swing.JCheckBox jCheckBox5;

    private javax.swing.JComboBox maTypeCombo;

    private ColorButton jComboBox2;
    private ColorButton jComboBox3;
    private ColorButton jComboBox4;
    private ColorButton jComboBox5;
    private ColorButton jComboBox6;
    private ColorButton jComboBox7;
    private ColorButton jComboBox8;
    private ColorButton jComboBox9;
    private ColorButton jComboBox10;
    private ColorButton jComboBox11;

    private javax.swing.JLabel titleLabel;
    private javax.swing.JLabel maTypeLabel;

    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    private JLabel[] nameLabel = new JLabel[5];
    double autoResizeRatio = IQController.monitorRatio;
    public static final String[] smaArray = new String[] { " SMA", " EMA", " WMA" };
    /**
	 * 
	 */
    private static final long serialVersionUID = 1L;

    public SMAJPanel() {
        initComponents();
        changeText();
        setData2Panel(SystemProperty.getDefaultModel());
    }

    private void initComponents() {
        titleLabel = new javax.swing.JLabel();
        titleLabel.setName("jLabel1");
        titleLabel.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        parametherEditPane = createParameterEditPane();
        colorEditPane = createColorEditPane();

        setName("SMAJPanel");

        TableLayout thisLayout = new TableLayout(new double[][] { { 25*autoResizeRatio, 370*autoResizeRatio, TableLayout.FILL },
                { 25*autoResizeRatio, 25*autoResizeRatio, 30*autoResizeRatio, 45*autoResizeRatio, 15*autoResizeRatio, 180*autoResizeRatio, TableLayout.FILL } });
        this.setLayout(thisLayout);
        this.add(titleLabel, "1, 1, LEFT, TOP");
        this.add(parametherEditPane, "1, 3");
        this.add(colorEditPane, "1, 5");

    }

    private JPanel createParameterEditPane() {
        maTypeLabel = new JLabel();
        maTypeLabel.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        maTypeCombo = createComboBox();
        maTypeCombo.setPreferredSize(new Dimension((int)(82*autoResizeRatio), (int)(25*autoResizeRatio)));
        maTypeCombo.setModel(new javax.swing.DefaultComboBoxModel(smaArray));
        maTypeCombo.setName("jComboBox1");

        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, 50*autoResizeRatio, 10*autoResizeRatio, 80*autoResizeRatio, TableLayout.FILL },
                { 5*autoResizeRatio, 20*autoResizeRatio, TableLayout.FILL } }));
        result.add(maTypeLabel, "1, 1");
        result.add(maTypeCombo, "3, 1");

        return result;
    }

    private JPanel createColorEditPane() {

        jCheckBox1 = new javax.swing.JCheckBox();
        jCheckBox2 = new javax.swing.JCheckBox();
        jCheckBox3 = new javax.swing.JCheckBox();
        jCheckBox4 = new javax.swing.JCheckBox();
        jCheckBox5 = new javax.swing.JCheckBox();

        jTextField1 = new javax.swing.JTextField();
        jTextField2 = new javax.swing.JTextField();
        jTextField3 = new javax.swing.JTextField();
        jTextField4 = new javax.swing.JTextField();
        jTextField5 = new javax.swing.JTextField();

        jTextField1.setPreferredSize(new Dimension((int)(70*autoResizeRatio), (int)(25*autoResizeRatio)));
        jTextField2.setPreferredSize(new Dimension((int)(70*autoResizeRatio), (int)(25*autoResizeRatio)));
        jTextField3.setPreferredSize(new Dimension((int)(70*autoResizeRatio), (int)(25*autoResizeRatio)));
        jTextField4.setPreferredSize(new Dimension((int)(70*autoResizeRatio), (int)(25*autoResizeRatio)));
        jTextField5.setPreferredSize(new Dimension((int)(70*autoResizeRatio), (int)(25*autoResizeRatio)));

        jComboBox2 = new ColorButton(false, 94, 20);
        jComboBox3 = new ColorButton(true, 94, 20);
        jComboBox4 = new ColorButton(false, 94, 20);
        jComboBox5 = new ColorButton(true, 94, 20);
        jComboBox6 = new ColorButton(false, 94, 20);
        jComboBox7 = new ColorButton(true, 94, 20);
        jComboBox8 = new ColorButton(false, 94, 20);
        jComboBox9 = new ColorButton(true, 94, 20);
        jComboBox10 = new ColorButton(false, 94, 20);
        jComboBox11 = new ColorButton(true, 94, 20);

        jComboBox2.setPreferredSize(new Dimension((int)(90*autoResizeRatio), (int)(20*autoResizeRatio)));
        jComboBox3.setPreferredSize(new Dimension((int)(90*autoResizeRatio), (int)(20*autoResizeRatio)));
        jComboBox4.setPreferredSize(new Dimension((int)(90*autoResizeRatio), (int)(20*autoResizeRatio)));
        jComboBox5.setPreferredSize(new Dimension((int)(90*autoResizeRatio), (int)(20*autoResizeRatio)));
        jComboBox6.setPreferredSize(new Dimension((int)(90*autoResizeRatio), (int)(20*autoResizeRatio)));
        jComboBox7.setPreferredSize(new Dimension((int)(90*autoResizeRatio), (int)(20*autoResizeRatio)));
        jComboBox8.setPreferredSize(new Dimension((int)(90*autoResizeRatio), (int)(20*autoResizeRatio)));
        jComboBox9.setPreferredSize(new Dimension((int)(90*autoResizeRatio), (int)(20*autoResizeRatio)));
        jComboBox10.setPreferredSize(new Dimension((int)(90*autoResizeRatio), (int)(20*autoResizeRatio)));
        jComboBox11.setPreferredSize(new Dimension((int)(90*autoResizeRatio), (int)(20*autoResizeRatio)));

        JPanel reSharpPanel1 = new JPanel(new TableLayout(new double[][] { { TableLayout.FILL },
                { 1, TableLayout.FILL, 1 } }));
        JPanel reSharpPanel2 = new JPanel(new TableLayout(new double[][] { { TableLayout.FILL },
                { 1, TableLayout.FILL, 1 } }));
        JPanel reSharpPanel3 = new JPanel(new TableLayout(new double[][] { { TableLayout.FILL },
                { 1, TableLayout.FILL, 1 } }));
        JPanel reSharpPanel4 = new JPanel(new TableLayout(new double[][] { { TableLayout.FILL },
                { 1, TableLayout.FILL, 1 } }));
        JPanel reSharpPanel5 = new JPanel(new TableLayout(new double[][] { { TableLayout.FILL },
                { 1, TableLayout.FILL, 1 } }));

        reSharpPanel1.add(jComboBox2, "0, 1");
        reSharpPanel2.add(jComboBox4, "0, 1");
        reSharpPanel3.add(jComboBox6, "0, 1");
        reSharpPanel4.add(jComboBox8, "0, 1");
        reSharpPanel5.add(jComboBox10, "0, 1");

        jCheckBox1.setName("jCheckBox1");
        jCheckBox2.setName("jCheckBox2");
        jCheckBox3.setName("jCheckBox3");
        jCheckBox4.setName("jCheckBox4");
        jCheckBox5.setName("jCheckBox5");

        jTextField1.setName("jTextField1");

        jTextField2.setName("jTextField2");

        jTextField3.setName("jTextField3");

        jTextField4.setName("jTextField4");

        jTextField5.setName("jTextField5");

        jComboBox2.setName("jComboBox2");

        jComboBox3.setName("jComboBox3");

        jComboBox4.setName("jComboBox4");

        jComboBox5.setName("jComboBox5");

        jComboBox6.setName("jComboBox6");

        jComboBox7.setName("jComboBox7");

        jComboBox8.setName("jComboBox8");

        jComboBox9.setName("jComboBox9");

        jComboBox10.setName("jComboBox10");

        jComboBox11.setName("jComboBox11");

        jTextField1.setDocument(new LimitedDocument(4));
        jTextField2.setDocument(new LimitedDocument(4));
        jTextField3.setDocument(new LimitedDocument(4));
        jTextField4.setDocument(new LimitedDocument(4));
        jTextField5.setDocument(new LimitedDocument(4));

        // colorSARTipLabel = new JLabel();
        // colorSAREditor = new ColorButton();
        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, 105*autoResizeRatio, 3*autoResizeRatio, 65*autoResizeRatio, 
        	20*autoResizeRatio, 90*autoResizeRatio, TableLayout.FILL },
                { 0, 22*autoResizeRatio, 15*autoResizeRatio, 22*autoResizeRatio, 15*autoResizeRatio, 22*autoResizeRatio, 
        		15*autoResizeRatio, 22*autoResizeRatio, 15*autoResizeRatio, 22*autoResizeRatio, TableLayout.FILL } }));
        result.add(jCheckBox1, "1, 1");
        result.add(jTextField1, "3, 1");
        result.add(reSharpPanel1, "5, 1");

        result.add(jCheckBox2, "1, 3");
        result.add(jTextField2, "3, 3");
        result.add(reSharpPanel2, "5, 3");

        result.add(jCheckBox3, "1, 5");
        result.add(jTextField3, "3, 5");
        result.add(reSharpPanel3, "5, 5");

        result.add(jCheckBox4, "1, 7");
        result.add(jTextField4, "3, 7");
        result.add(reSharpPanel4, "5, 7");

        result.add(jCheckBox5, "1, 9");
        result.add(jTextField5, "3, 9");
        result.add(reSharpPanel5, "5, 9");

        return result;
    }

    public void removeCheckBox() {
        for (int i = 0; i < nameLabel.length; i++) {
            nameLabel[i] = new JLabel();
            nameLabel[i].setName("jCheckBox" + (i + 1));
            nameLabel[i].setHorizontalAlignment(JLabel.LEFT);
        }
        colorEditPane.remove(jCheckBox1);
        colorEditPane.remove(jCheckBox2);
        colorEditPane.remove(jCheckBox3);
        colorEditPane.remove(jCheckBox4);
        colorEditPane.remove(jCheckBox5);

        colorEditPane.add(nameLabel[0], "1, 1");
        colorEditPane.add(nameLabel[1], "1, 3");
        colorEditPane.add(nameLabel[2], "1, 5");
        colorEditPane.add(nameLabel[3], "1, 7");
        colorEditPane.add(nameLabel[4], "1, 9");
        colorEditPane.revalidate();
        colorEditPane.repaint();
    }

    @Override
    public void setData2Model(DataModel model) {
        model.setSmaMA1(jTextField1.getText());
        model.setSmaMA2(jTextField2.getText());
        model.setSmaMA3(jTextField3.getText());
        model.setSmaMA4(jTextField4.getText());
        model.setSmaMA5(jTextField5.getText());
        model.setSmaMA(maTypeCombo.getSelectedIndex());

        model.setSma1(jCheckBox1.isSelected());
        model.setSma2(jCheckBox2.isSelected());
        model.setSma3(jCheckBox3.isSelected());
        model.setSma4(jCheckBox4.isSelected());
        model.setSma5(jCheckBox5.isSelected());

        model.setSmaColor1(jComboBox2.getSelectedColor());
        model.setSmaColor2(jComboBox4.getSelectedColor());
        model.setSmaColor3(jComboBox6.getSelectedColor());
        model.setSmaColor4(jComboBox8.getSelectedColor());
        model.setSmaColor5(jComboBox10.getSelectedColor());

        model.setSmaline1(jComboBox3.getSelectedColor());
        model.setSmaline2(jComboBox5.getSelectedColor());
        model.setSmaline3(jComboBox7.getSelectedColor());
        model.setSmaline4(jComboBox9.getSelectedColor());
        model.setSmaline5(jComboBox11.getSelectedColor());
    }

    @Override
    public void setData2Panel(DataModel model) {
        jTextField1.setText(model.getSmaMA1());
        jTextField2.setText(model.getSmaMA2());
        jTextField3.setText(model.getSmaMA3());
        jTextField4.setText(model.getSmaMA4());
        jTextField5.setText(model.getSmaMA5());

        maTypeCombo.setSelectedIndex(model.getSmaMA());
        jCheckBox1.setSelected(model.isSma1());
        jCheckBox2.setSelected(model.isSma2());
        jCheckBox3.setSelected(model.isSma3());
        jCheckBox4.setSelected(model.isSma4());
        jCheckBox5.setSelected(model.isSma5());

        jComboBox2.setSelectedColor(model.getSmaColor1());
        jComboBox4.setSelectedColor(model.getSmaColor2());
        jComboBox6.setSelectedColor(model.getSmaColor3());
        jComboBox8.setSelectedColor(model.getSmaColor4());
        jComboBox10.setSelectedColor(model.getSmaColor5());

        jComboBox3.setSelectedColor(model.getSmaline1());
        jComboBox5.setSelectedColor(model.getSmaline2());
        jComboBox7.setSelectedColor(model.getSmaline3());
        jComboBox9.setSelectedColor(model.getSmaline4());
        jComboBox11.setSelectedColor(model.getSmaline5());
        jComboBox2.updateUI();
        jComboBox3.updateUI();
        jComboBox4.updateUI();
        jComboBox5.updateUI();
        jComboBox6.updateUI();
        jComboBox7.updateUI();
        jComboBox8.updateUI();
        jComboBox9.updateUI();
        jComboBox10.updateUI();
        jComboBox11.updateUI();
    }

    public void setUIFont(Font font) {

        // jLabel1.setFont(new Font(font.getName(), Font.BOLD, font.getSize() + 1));
        maTypeLabel.setFont(font);
        titleLabel.setFont(new Font(font.getName(), Font.BOLD, (int)(font.getSize() + 1)));

     
        Font font3 = new Font(font.getName(),Font.PLAIN,(int)(font.getSize()));
        
        jTextField1.setFont(font3);
        jTextField2.setFont(font3);
        jTextField3.setFont(font3);
        jTextField4.setFont(font3);
        jTextField5.setFont(font3);

        maTypeCombo.setFont(font);

        jCheckBox1.setFont(font);
        jCheckBox2.setFont(font);
        jCheckBox3.setFont(font);
        jCheckBox4.setFont(font);
        jCheckBox5.setFont(font);

        for (int i = 0; i < nameLabel.length; i++) {
            if (nameLabel[i] != null) {
                nameLabel[i].setFont(font);
            }
        }
    }

    @Override
    public void changeText() {
        titleLabel.setText(SystemProperty.getResource("SMAJPanel.titleTip"));
        maTypeLabel.setText(SystemProperty.getResource("SMAJPanel.MAType.text"));
        jCheckBox1.setText(SystemProperty.getResource(this.getName() + "." + this.jCheckBox1.getName() + ".text"));
        jCheckBox2.setText(SystemProperty.getResource(this.getName() + "." + this.jCheckBox2.getName() + ".text"));
        jCheckBox3.setText(SystemProperty.getResource(this.getName() + "." + this.jCheckBox3.getName() + ".text"));
        jCheckBox4.setText(SystemProperty.getResource(this.getName() + "." + this.jCheckBox4.getName() + ".text"));
        jCheckBox5.setText(SystemProperty.getResource(this.getName() + "." + this.jCheckBox5.getName() + ".text"));
        for (int i = 0; i < this.nameLabel.length; i++) {
            if (nameLabel[i] != null) {
                nameLabel[i].setText(SystemProperty
                        .getResource(this.getName() + "." + nameLabel[i].getName() + ".text"));
            }
        }
        Font font = SystemProperty.getSystemFont();
        Font font1 = new Font(font.getName(),Font.PLAIN,(int)(font.getSize()*autoResizeRatio));
        setUIFont(font1);
    }

    public boolean CheckData() {
        String text1 = jTextField1.getText();
        String text2 = jTextField2.getText();
        String text3 = jTextField3.getText();
        String text4 = jTextField4.getText();
        String text5 = jTextField5.getText();
        // int[] arr = new int[]{3,5,1,7};
        final JTextField[] textfields = new JTextField[] {jTextField1, jTextField2, jTextField3,
        		jTextField4, jTextField5};
        
        if (Util.isPureInteger(text1)) {
            if (text1.length() < 1 || text1.length() > 4 || text1.equals("0")) {
                Util.showMessageDialog(jTextField1, SystemProperty.getResource("BBJPanel.CheckData1.text"));
                javax.swing.SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        jTextField1.requestFocusInWindow();
                        jTextField1.selectAll();
                    }
                });
                return false;
            }
        } else {
            Util.showMessageDialog(jTextField1, SystemProperty.getResource("BBJPanel.CheckData2.text"));
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    jTextField1.requestFocusInWindow();
                    jTextField1.selectAll();

                }
            });
            return false;
        }
        if (Util.isPureInteger(text2)) {
            if (text2.length() < 1 || text2.length() > 4 || text2.equals("0")) {
                Util.showMessageDialog(jTextField2, SystemProperty.getResource("BBJPanel.CheckData1.text"));
                javax.swing.SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        jTextField2.requestFocusInWindow();
                        jTextField2.selectAll();
                    }
                });
                return false;
            }
        } else {
            Util.showMessageDialog(jTextField2, SystemProperty.getResource("BBJPanel.CheckData2.text"));
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    jTextField2.requestFocusInWindow();
                    jTextField2.selectAll();
                }
            });
            return false;
        }

        if (Util.isPureInteger(text3)) {
            if (text3.length() < 1 || text3.length() > 4 || text3.equals("0")) {
                Util.showMessageDialog(jTextField3, SystemProperty.getResource("BBJPanel.CheckData1.text"));
                javax.swing.SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        jTextField3.requestFocusInWindow();
                        jTextField3.selectAll();
                    }
                });
                return false;
            }
        } else {
            Util.showMessageDialog(jTextField3, SystemProperty.getResource("BBJPanel.CheckData2.text"));
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    jTextField3.requestFocusInWindow();
                    jTextField3.selectAll();
                }
            });
            return false;
        }
        if (Util.isPureInteger(text4)) {
            if (text4.length() < 1 || text4.length() > 4 || text4.equals("0")) {
                Util.showMessageDialog(jTextField4, SystemProperty.getResource("BBJPanel.CheckData1.text"));
                javax.swing.SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        jTextField4.requestFocusInWindow();
                        jTextField4.selectAll();
                    }
                });
                return false;
            }
        } else {
            Util.showMessageDialog(jTextField4, SystemProperty.getResource("BBJPanel.CheckData2.text"));
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    jTextField4.requestFocusInWindow();
                    jTextField4.selectAll();
                }
            });
            return false;
        }
        if (Util.isPureInteger(text5)) {
            if (text5.length() < 1 || text5.length() > 4 || text5.equals("0")) {
                Util.showMessageDialog(jTextField5, SystemProperty.getResource("BBJPanel.CheckData1.text"));
                javax.swing.SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        jTextField5.requestFocusInWindow();
                        jTextField5.selectAll();
                    }
                });
                return false;
            }
        } else {
            Util.showMessageDialog(jTextField5, SystemProperty.getResource("BBJPanel.CheckData2.text"));
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    jTextField5.requestFocusInWindow();
                    jTextField5.selectAll();
                }
            });
            return false;
        }
        
        for(int i = 0; i < textfields.length; i++) {
        	for(int j = i + 1; j < textfields.length; j++) {
        		if(textfields[i].getText().equals(textfields[j].getText())) {
        			Util.showMessageDialog(jTextField5, SystemProperty.getResource("BBJPanel.CheckData5.text"));
        			final JTextField text = textfields[j];
                    javax.swing.SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                        	text.requestFocusInWindow();
                        	text.selectAll();
                        }
                    });
                    
                    return false;
        			
        		}

        	}
        }
        	

        
        return true;
    }
}
