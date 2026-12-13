package com.etnet.ui.popup;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Vector;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.SteppedComboBox;
import com.etnet.ui.translog.Util;

/**
 * @classname : UserLoginDialog.java
 * @author : Stephen
 * @version :
 * @data : 2015-2-24
 */
public class UserLoginDialog extends JDialog {
    private static final int WIDTH = 280;
    private static final int HEIGHT = 266;
    private static final int COMBOBOX_DEFAULT_SELECT = 1; // set "SZ or HK Office use HK IP" as default;
    private double autoResizeRatio = 1.0d;

    Font font = new Font("", Font.BOLD, 12);

    public String userName = "";
    public String passWord = "";
    private JLabel jLabel1 = new JLabel();
    private JTextField jTxtUsername = new JTextField();
    private JPasswordField jTxtPassword = new JPasswordField();
    private JLabel jLabel2 = new JLabel();
    // add select server
    private JLabel jLabel3 = new JLabel();
    private SteppedComboBox serverComboBox = new SteppedComboBox();
    private Vector<String> comboBoxTxt = new Vector<String>();
    {
        comboBoxTxt.add("SZ Office use SZ IP");
        comboBoxTxt.add("SZ/HK Office use HK IP");
        comboBoxTxt.add("HK Office use SZ IP");

        comboBoxTxt.add("SZ Office use mixed IP");
        comboBoxTxt.add("HK Office use mixed IP");
    }

    public String connType = "";

    // add need or not store local file checkbox
    private JCheckBox needSaveFile = new JCheckBox();
    public boolean needSaveStatus = false;
    private String separator = System.getProperty("file.separator");
    private String userProfileFilePath = System.getProperty("user.home") + separator + "IQ";
    private String filePath = userProfileFilePath + separator + "userpassip.setting";

    private JButton jBtnLogin = new JButton();

    private static UserLoginDialog loginDialog;

    public static UserLoginDialog getInstance() {
        if (loginDialog == null) {
            loginDialog = new UserLoginDialog();
        }
        return loginDialog;
    }

    private UserLoginDialog() {
        this(null, "", true);
    }

    private UserLoginDialog(Frame frame, String title, boolean modal) {
        super(frame, title, modal);
        try {
            initLoginGUI();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void initLoginGUI() throws Exception {
        IQController.getInstance().detectRatio();
        autoResizeRatio = IQController.monitorRatio;
        font = new Font("", Font.BOLD, (int) (12 * autoResizeRatio));
        Dimension d = Toolkit.getDefaultToolkit().getScreenSize();
        this.setTitle("User Login");
        this.setBounds((int) ((d.getWidth() - WIDTH * autoResizeRatio) / 2), (int) ((d.getHeight() - HEIGHT
                * autoResizeRatio) / 2), (int) (WIDTH * autoResizeRatio), (int) (HEIGHT * autoResizeRatio));
        this.getContentPane().setLayout(null);

        jLabel1.setText("Login ID : ");
        jLabel1.setFont(font);
        jLabel1.setBounds(new Rectangle((int) (24 * autoResizeRatio), (int) (22 * autoResizeRatio),
                (int) (67 * autoResizeRatio), (int) (20 * autoResizeRatio)));

        jTxtUsername.setBounds(new Rectangle((int) (98 * autoResizeRatio), (int) (22 * autoResizeRatio),
                (int) (100 * autoResizeRatio), (int) (23 * autoResizeRatio)));
        jTxtUsername.setFont(font);
        jTxtUsername.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(ActionEvent e) {
                jBtnLogin_actionPerformed(e);
            }
        });

        jLabel2.setText("Password : ");
        jLabel2.setFont(font);
        jLabel2.setBounds(new Rectangle((int) (24 * autoResizeRatio), (int) (60 * autoResizeRatio),
                (int) (67 * autoResizeRatio), (int) (20 * autoResizeRatio)));
        jTxtPassword.setBounds(new Rectangle((int) (98 * autoResizeRatio), (int) (60 * autoResizeRatio),
                (int) (99 * autoResizeRatio), (int) (23 * autoResizeRatio)));
        jTxtPassword.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                jTxtPassword.setText("");
            }
        });

        jTxtPassword.setFont(font);
        jTxtPassword.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                jTxtPassword.setText("");
            }
        });
        jTxtPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(ActionEvent e) {
                jBtnLogin_actionPerformed(e);
            }
        });

        // Add Select Connect IP label and pulldown list
        jLabel3.setText("Connect IP :");
        jLabel3.setFont(font);
        jLabel3.setBounds(new Rectangle((int) (17 * autoResizeRatio), (int) (98 * autoResizeRatio),
                (int) (72 * autoResizeRatio), (int) (20 * autoResizeRatio)));

        serverComboBox.setModel(new DefaultComboBoxModel(comboBoxTxt));
        serverComboBox.setBounds(new Rectangle((int) (97 * autoResizeRatio), (int) (98 * autoResizeRatio),
                (int) (149 * autoResizeRatio), (int) (23 * autoResizeRatio)));
        serverComboBox.setBackground(ResManager.getColor("WhiteColor"));
        serverComboBox.setFont(font);

        needSaveFile.setText("Remember Login ID and Password");
        needSaveFile.setFont(font);
        needSaveFile.setBounds(new Rectangle((int) (21 * autoResizeRatio), (int) (134 * autoResizeRatio),
                (int) (222 * autoResizeRatio), (int) (20 * autoResizeRatio)));

        jBtnLogin.setText("Login");
        jBtnLogin.setFont(font);
        jBtnLogin.setBounds(new Rectangle((int) (76 * autoResizeRatio), (int) (174 * autoResizeRatio),
                (int) (111 * autoResizeRatio), (int) (32 * autoResizeRatio)));
        jBtnLogin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(ActionEvent e) {
                jBtnLogin_actionPerformed(e);
            }
        });

        this.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                Util.showMessageDialog(null, "Running IQ application must pass login validation !");
                System.exit(0);
            }
        });
        this.getContentPane().add(jLabel1, null);
        this.getContentPane().add(jTxtUsername, null);
        this.getContentPane().add(jTxtPassword, null);
        this.getContentPane().add(jLabel2, null);

        // add select Server
        this.getContentPane().add(jLabel3, null);
        this.getContentPane().add(serverComboBox, null);
        this.getContentPane().add(needSaveFile, null);

        this.getContentPane().add(jBtnLogin, null);
    }

    public void setLoadCfg(ArrayList<String> list) {
        if (list.size() == 3) {
            this.setUserName(list.get(0));
            this.setPassWord(list.get(1));
            this.setServerComboIndex(list.get(2)); // set connType and comboBox's selectedIndex using stored ArrayList

            // After applied setting, set Remember CheckBox off to disable write same setting to same local file again
            this.setNeedSaveCheckBox(false);
        }
    }

    public void setDefaultCfg() {
        this.setUserName(IQClient.USER);
        this.setPassWord(IQClient.PASS);
        this.setServerComboIndex(String.valueOf(COMBOBOX_DEFAULT_SELECT)); // set default as "SZ or HK Office use HK IP"
        this.setNeedSaveCheckBox(true);
    }

    public void popupLoginDialog() {
        //this.setSize(WIDTH, HEIGHT);       
        this.setSize((int) (WIDTH * IQController.monitorRatio),
                     (int) (HEIGHT * IQController.monitorRatio));
        this.setVisible(true);
        this.validate();
        this.setResizable(false);
    }

    public void destroyLoginDialog() {
        this.setVisible(false);
        this.invalidate();
    }

    void jBtnLogin_actionPerformed(ActionEvent e) {
        this.userName = jTxtUsername.getText();
        this.passWord = String.valueOf(jTxtPassword.getPassword());
        // select Server ip
        this.connType = String.valueOf(serverComboBox.getSelectedIndex());

        // based on latest select connType to convert out connection IPs
        selectIPbyConnType(this.connType);

        if (needSaveFile.isSelected()) {
            this.needSaveStatus = true;
            // save file has moved to tcp_conn_controller when connect success
            // saveUserPassIP();
        } else {
            this.needSaveStatus = false;
        }
        IQClient.USER = userName;
        IQClient.PASS = passWord;

        destroyLoginDialog();
    }

    public void selectIPbyConnType(String connType) {
        if (connType != null) {
            // 0 - "SZ Office use SZ IP"
            // 1 - "SZ or HK Office use HK IP", called HKHK
            // 2 - "HK Office use SZ IP"
            // 3 -- SZ office use mixed IP
            // 4 -- HK office use mixed IP

            if (connType.equalsIgnoreCase("0")) {
                IQClient.ip = ResManager.getInstance().getSystemCfg("SZSZ_SS_IP");
                IQClient.port = ResManager.getInstance().getSystemCfg("SZSZ_SS_Port");
                IQClient.hIP = ResManager.getInstance().getSystemCfg("SZSZ_HS_IP");
                IQClient.hPort = ResManager.getInstance().getSystemCfg("SZSZ_HS_Port");

            } else if (connType.equalsIgnoreCase("1")) {
                IQClient.ip = ResManager.getInstance().getSystemCfg("HKHK_SS_IP");
                IQClient.port = ResManager.getInstance().getSystemCfg("HKHK_SS_Port");
                IQClient.hIP = ResManager.getInstance().getSystemCfg("HKHK_HS_IP");
                IQClient.hPort = ResManager.getInstance().getSystemCfg("HKHK_HS_Port");

            } else if (connType.equalsIgnoreCase("2")) {
                IQClient.ip = ResManager.getInstance().getSystemCfg("HKSZ_SS_IP");
                IQClient.port = ResManager.getInstance().getSystemCfg("HKSZ_SS_Port");
                IQClient.hIP = ResManager.getInstance().getSystemCfg("HKSZ_HS_IP");
                IQClient.hPort = ResManager.getInstance().getSystemCfg("HKSZ_HS_Port");

            } else if (connType.equalsIgnoreCase("3")) { // Mixed for SZ
                IQClient.ip = ResManager.getInstance().getSystemCfg("MIX_SZSZ_SS_IP");
                IQClient.port = ResManager.getInstance().getSystemCfg("MIX_SZSZ_SS_Port");
                IQClient.hIP = ResManager.getInstance().getSystemCfg("MIX_SZHK_HS_IP");
                IQClient.hPort = ResManager.getInstance().getSystemCfg("MIX_SZHK_HS_Port");

            } else if (connType.equalsIgnoreCase("4")) { // Mixed for HK
                IQClient.ip = ResManager.getInstance().getSystemCfg("MIX_HKSZ_SS_IP");
                IQClient.port = ResManager.getInstance().getSystemCfg("MIX_HKSZ_SS_Port");
                IQClient.hIP = ResManager.getInstance().getSystemCfg("MIX_HKHK_HS_IP");
                IQClient.hPort = ResManager.getInstance().getSystemCfg("MIX_HKHK_HS_Port");

            }

            IQClient.httpIP = "http://" + IQClient.hIP + ":" + IQClient.hPort;

            System.err.println("ss_ip=" + IQClient.ip + ":" + IQClient.port + " and hs_ip=" + IQClient.hIP + ":"
                    + IQClient.hPort);

            System.err.println("httpIP=" + IQClient.httpIP);
        }
    }

    public void setUserName(String userName) {
        this.userName = userName;
        jTxtUsername.setText(userName);
        IQClient.USER = userName;
    }

    public void setPassWord(String passWord) {
        this.passWord = passWord;
        jTxtPassword.setText(passWord);
        IQClient.PASS = passWord;
    }

    public void setServerComboIndex(String index) {
        this.connType = index;
        serverComboBox.setSelectedIndex(Integer.parseInt(index));
    }

    public void setNeedSaveCheckBox(boolean isOnOff) {
        this.needSaveStatus = isOnOff;
        needSaveFile.setSelected(isOnOff);
    }

    public void saveUserPassIP() {
        ArrayList<String> tmpList = new ArrayList<String>();
        tmpList.add(this.userName);
        tmpList.add(this.passWord);
        tmpList.add(this.connType);

        ObjectOutputStream out = null;
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                String folderPath = filePath.substring(0, filePath.lastIndexOf(File.separator));
                File folderFile = new File(folderPath);
                if (!folderFile.exists()) {
                    folderFile.mkdirs();
                }
            }
            out = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(file)));
            out.writeObject(tmpList);
            out.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // if file not exist, return null
    // if file read as arrayList, size not correct, return a default systemCfg's User, Pass
    public ArrayList<String> loadUserPassIP() {
        File file = new File(filePath);
        if (!file.exists()) {
            return null;
        }
        ArrayList<String> tempList = null;
        ObjectInputStream ois = null;
        try {
            ois = new ObjectInputStream(new FileInputStream(filePath));
            tempList = (ArrayList<String>) ois.readObject();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (ois != null) {
                try {
                    ois.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return tempList;
    }

}
