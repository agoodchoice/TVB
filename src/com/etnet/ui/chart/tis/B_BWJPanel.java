package com.etnet.ui.chart.tis;

import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JLabel;

import com.etnet.ui.chart.BaseJPanel;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.chart.resource.SystemProperty;

public class B_BWJPanel extends BaseJPanel {
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    /**
	 * 
	 */
    private static final long serialVersionUID = 1L;

    public B_BWJPanel() {
        initComponents();
    }

    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jTextField2 = new javax.swing.JTextField();

        setName("B_BWJPanel");
        jLabel1.setName("jLabel1");
        jLabel2.setName("jLabel2");
        jLabel3.setName("jLabel3");
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        jTextField1.setName("jTextField1");
        jTextField2.setName("jTextField2");

        jTextField1.setColumns(8);
        jTextField2.setColumns(8);

        GridBagLayout gridbag = new GridBagLayout();
        GridBagConstraints gc = new GridBagConstraints();
        setLayout(gridbag);

        JLabel blank1 = new JLabel(" ");
        buildConstraints(gc, 0, 0, 1, 1, 0, 0);
        gc.fill = GridBagConstraints.BOTH;
        gc.anchor = GridBagConstraints.WEST;
        gc.insets = new Insets(0, 15, 5, 10);
        gridbag.setConstraints(blank1, gc);
        this.add(blank1);

        buildConstraints(gc, 0, 1, 4, 1, 0, 0);

        gc.insets = new Insets(0, 15, 3, 3);
        gridbag.setConstraints(jLabel1, gc);
        this.add(jLabel1);

        JLabel blank2 = new JLabel(" ");
        buildConstraints(gc, 0, 2, 1, 1, 0, 0);
        gc.insets = new Insets(0, 15, 5, 10);
        gridbag.setConstraints(blank2, gc);
        this.add(blank2);

        buildConstraints(gc, 0, 3, 1, 1, 0, 0);
        gc.insets = new Insets(0, 15, 5, 0);
        gridbag.setConstraints(jLabel2, gc);
        this.add(jLabel2);
        buildConstraints(gc, 1, 3, 1, 1, 0, 0);
        gc.insets = new Insets(0, 1, 5, 10);
        gridbag.setConstraints(jTextField1, gc);
        this.add(jTextField1);

        buildConstraints(gc, 0, 4, 1, 1, 0, 0);
        gc.insets = new Insets(0, 15, 5, 0);
        gridbag.setConstraints(jLabel3, gc);
        this.add(jLabel3);
        buildConstraints(gc, 1, 4, 1, 1, 0, 0);
        gc.insets = new Insets(0, 1, 5, 10);
        gridbag.setConstraints(jTextField2, gc);
        this.add(jTextField2);

        JLabel blank = new JLabel(" ");
        buildConstraints(gc, 0, 5, 10, 1, 1, 1);
        gc.insets = new Insets(0, 10, 200, 5);
        gridbag.setConstraints(blank, gc);
        this.add(blank);

        changeText();
        setData2Panel(SystemProperty.getDefaultModel());
    }

    public void setData2Model(DataModel model) {
        model.setBbwintervals(jTextField1.getText());
        model.setBbwstddev(jTextField2.getText());
    }

    @Override
    public void setData2Panel(DataModel model) {
        jTextField1.setText(model.getBbwintervals());
        jTextField2.setText(model.getBbwstddev());
    }

    public void setUIFont(Font font) {
        jLabel1.setFont(new Font(font.getName(), Font.BOLD, font.getSize() + 1));
        jLabel2.setFont(font);
        jLabel3.setFont(font);
        jTextField1.setFont(SystemProperty.getNumberFont());
        jTextField2.setFont(SystemProperty.getNumberFont());

    }

    @Override
    public void changeText() {
        jLabel1.setText(SystemProperty.getResource(this.getName() + "." + this.jLabel1.getName() + ".text"));
        jLabel2.setText(SystemProperty.getResource(this.getName() + "." + this.jLabel2.getName() + ".text"));
        jLabel3.setText(SystemProperty.getResource(this.getName() + "." + this.jLabel3.getName() + ".text"));
        setUIFont(SystemProperty.getSystemFont());
    }
}
