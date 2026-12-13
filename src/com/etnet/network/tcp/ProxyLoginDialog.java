package com.etnet.network.tcp;

import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * @classname : ProxyLoginDialog.java
 * @author : chris
 * @version :
 * @data : 2010-8-31
 */
public class ProxyLoginDialog extends JDialog {
    private static final int WIDTH = 216, HEIGHT = 141;

    public String userName = "";
    public String passWord = "";
    // private BorderLayout borderLayout2 = new BorderLayout();
    private JLabel jLabel1 = new JLabel();
    private JTextField jTxtUsername = new JTextField();
    private JPasswordField jTxtPassword = new JPasswordField();
    private JLabel jLabel2 = new JLabel();

    // add need or not store cookie checkbox
    public JCheckBox needCookieSave = new JCheckBox();

    private JButton jBtnOK = new JButton();
    private String logonKey = "";

    private static ProxyLoginDialog proxyDialog;

    public static ProxyLoginDialog getInstance() {
        if (proxyDialog == null) {
            proxyDialog = new ProxyLoginDialog();
        }
        return proxyDialog;
    }

    private ProxyLoginDialog() {
        this(null, "", false);
    }

    private ProxyLoginDialog(Frame frame, String title, boolean modal) {
        super(frame, title, modal);
        try {
            jbInit();
            // pack();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    void jbInit() throws Exception {
        jLabel1.setText("username");
        jLabel1.setBounds(new Rectangle(24, 22, 65, 20));
        this.setTitle("Proxy Login");

        Dimension d = Toolkit.getDefaultToolkit().getScreenSize();
        this.setBounds((int) ((d.getWidth() - WIDTH) / 2), (int) ((d.getHeight() - HEIGHT) / 2), WIDTH, HEIGHT);
        this.getContentPane().setLayout(null);
        jTxtUsername.setBounds(new Rectangle(102, 22, 100, 23));
        jTxtPassword.setBounds(new Rectangle(102, 60, 99, 23));
        jTxtPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(ActionEvent e) {
                jBtnOK_actionPerformed(e);
            }
        });
        jLabel2.setBounds(new Rectangle(25, 60, 65, 20));
        jLabel2.setText("password");

        needCookieSave.setText("Save User ID & Password");

        needCookieSave.setSelected(true);
        needCookieSave.setBounds(new Rectangle(21, 96, 200, 20));

        // jBtnOK.setBounds(new Rectangle(55, 136, 111, 32));
        jBtnOK.setBounds(new Rectangle(58, 136, 111, 32));
        jBtnOK.setText("OK");
        jBtnOK.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(ActionEvent e) {
                jBtnOK_actionPerformed(e);
            }
        });
        this.getContentPane().add(jLabel1, null);
        this.getContentPane().add(jTxtUsername, null);
        this.getContentPane().add(jTxtPassword, null);
        this.getContentPane().add(jLabel2, null);

        this.getContentPane().add(needCookieSave, null);

        this.getContentPane().add(jBtnOK, null);
    }

    void jBtnOK_actionPerformed(ActionEvent e) {
        userName = jTxtUsername.getText();
        passWord = jTxtPassword.getText();
        this.hide();
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void setPassWord(String passWord) {
        this.passWord = passWord;
    }

}
