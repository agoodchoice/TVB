/*
 * 
 * @author zhangtao
 * 
 * Msn & Mail: zht_dream@hotmail.com
 */
package com.etnet.ui.chart.color;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.etnet.ui.chart.color.my.ColorButton;
import com.etnet.ui.chart.color.my.ColorButton2;
import com.etnet.ui.chart.color.my.ColorComboBox2;
import com.etnet.ui.chart.color.my.ColorComboxBox;
import com.etnet.ui.chart.color.my.ColorItemObj;

public class ColorPickerDemo extends JPanel {

    /**
	 * 
	 */
    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        JFrame frame = new JFrame();
        frame.setContentPane(new ColorPickerDemo());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // private ZHTColorPicker picker = new ZHTColorPicker();
    // private JPopupMenu menu = new JPopupMenu();

    public ColorPickerDemo() {
        final JLabel label = new JLabel("测试ColorComboBox2");
        final JButton jButton1 = new JButton("得到ColorPickerCombobox");
        ColorComboBox2 mycolor = new ColorComboBox2(false);

        mycolor.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                Object value = e.getItem();
                label.setForeground(((ColorItemObj) value).getColor());
            }
        });
        final ColorPickerCombobox com = new ColorPickerCombobox();
        jButton1.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {
                // TODO Auto-generated method stub
                jButton1.setBackground(com.getSelectedColor());
            }
        });
        // this.setLayout(new GridLayout(4 , 2));

        this.add(mycolor);
        this.add(label);

        this.add(com);
        this.add(jButton1);

        this.add(new ColorButton());
        this.add(new JButton("测试Color"));
        this.add(new ColorComboxBox());

        this.add(new JButton("dsfdsfs"));
        this.add(new ColorButton2());
        this.add(new ColorButton(false, 88, 20));
    }
}
