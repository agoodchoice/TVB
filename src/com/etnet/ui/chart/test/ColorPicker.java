package com.etnet.ui.chart.test;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JFrame;
import javax.swing.colorchooser.AbstractColorChooserPanel;

public class ColorPicker extends JFrame {

    /**
	 * 
	 */
    private static final long serialVersionUID = 1L;
    /**
     * Launch the application
     * 
     * @param args
     */
    Container content;

    public static void main(String args[]) {
        try {
            ColorPicker frame = new ColorPicker();
            frame.setVisible(true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Create the frame
     */
    public ColorPicker() {
        super();
        getContentPane().setLayout(null);
        setBounds(100, 100, 500, 375);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        content = getContentPane();

        final JButton go = new JButton();
        go.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Color c;
                c = JColorChooser.showDialog(((Component) e.getSource()).getParent(), "Demo", Color.blue);
                content.setBackground(c);

            }
        });
        final JButton go2 = new JButton();
        go2.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JColorChooser chooser = new JColorChooser();
                int numPanels = chooser.getChooserPanels().length;
                AbstractColorChooserPanel[] newPanels = new AbstractColorChooserPanel[numPanels];
                newPanels[0] = findPanel(chooser, "javax.swing.colorchooser.DefaultHSBChooserPanel");
                newPanels[1] = findPanel(chooser, "javax.swing.colorchooser.DefaultRGBChooserPanel");
                newPanels[2] = findPanel(chooser, "javax.swing.colorchooser.DefaultSwatchChooserPanel");
                chooser.setChooserPanels(newPanels);
                Color c = chooser.showDialog(((Component) e.getSource()).getParent(), "Demo", Color.blue);
                content.setBackground(c);
            }

        });
        go.setText("ChooserColor");
        go.setBounds(33, 77, 128, 28);

        go2.setText("ChooserColor");
        go2.setBounds(80, 200, 128, 28);
        getContentPane().add(go);
        getContentPane().add(go2);
        //  
    }

    public static AbstractColorChooserPanel findPanel(JColorChooser chooser, String name) {
        AbstractColorChooserPanel[] panels = chooser.getChooserPanels();
        for (int i = 0; i < panels.length; i++) {
            String clsName = panels[i].getClass().getName();
            if (clsName.equals(name)) {
                return panels[i];
            }
        }
        return null;
    }

}
