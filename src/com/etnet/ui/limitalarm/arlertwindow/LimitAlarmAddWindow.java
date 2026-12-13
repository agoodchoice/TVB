package com.etnet.ui.limitalarm.arlertwindow;

import info.clearthought.layout.TableLayout;

import java.awt.Font;
import java.awt.Frame;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.DecimalFormat;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.limitalarm.LimitChangeFireListener;
import com.etnet.ui.limitalarm.setup.LimitAlarmSetupPanel;
import com.etnet.ui.limitalarm.setup.LimitAlarmSetupTabelModel;
import com.etnet.ui.limitalarm.setup.bean.LimitAlarmConfig;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;

public class LimitAlarmAddWindow extends JPanel implements ActionListener, KeyListener, FocusListener {
    private static int TYPE_NULL = 0;
    public static int TYPE_ASK = 1;
    public static int TYPE_BID = 2;
    static int titleTpe = TYPE_NULL;
    public static int DECPT_ZERO = 0;
    static int decpt = DECPT_ZERO;
    static double autoResizeRatio = 1.0;

    public static void setTitleTpe(int titleTpe) {
        LimitAlarmAddWindow.titleTpe = titleTpe;
    }

    public static void setDecpt(int decpt) {
        LimitAlarmAddWindow.decpt = decpt;
    }

    static JButton okButton = new JButton();
    static JButton cancelButton = new JButton();
    static JLabel Label0 = new JLabel();
    static JLabel Label1 = new JLabel();
    static JLabel Label2 = new JLabel();
    static JLabel Label3 = new JLabel();
    static JLabel Label4 = new JLabel();
    static JLabel Label5 = new JLabel();
    static JLabel Label6 = new JLabel();
    static JLabel Label7 = new JLabel();
    static JLabel Label8 = new JLabel();
    static JLabel Label9 = new JLabel();
    static JLabel code = new JLabel();
    static JLabel Name = new JLabel();
    JPanel panel1 = new JPanel();
    JPanel panel2 = new JPanel();
    private static LimitChangeFireListener changeListner = new LimitChangeFireListener();
    static JTextField ColumnName0 = new JTextField(15);
    static JTextField ColumnName1 = new JTextField(15);
    static JTextField ColumnName2 = new JTextField(15);
    static JTextField ColumnName3 = new JTextField(15);
    static JTextField ColumnName4 = new JTextField(15);
    static JTextField ColumnName5 = new JTextField(15);
    static JTextField ColumnName6 = new JTextField(15);
    static JTextField ColumnName7 = new JTextField(15);
    static JTextField ColumnName8 = new JTextField(15);
    static JTextField ColumnName9 = new JTextField(15);
    static LimitAlarmConfig.CodeConfig config;
    static int MaxShortValue = 100000; // 12345 is valid, 123456 NOT VALID
    static Long MaxLongValue = 1000000000000L; // 12 digits allowed
    static Double CBBCMaxValue = 10000000.000; // 7 digits allowed

    private static int width = (int)(320*autoResizeRatio);
    private static int height = (int)(300*autoResizeRatio);


    private static final DecimalFormat doubleFormat = new DecimalFormat("0.000");

    private static boolean isDecpt = false;

    public LimitAlarmAddWindow() {
        initGui();
    }

    public static void setIsDecpt(boolean isDecpt) {
        LimitAlarmAddWindow.isDecpt = isDecpt;
    }

    public static LimitChangeFireListener getChangeListner() {
        return changeListner;
    }

    public void initGui() {
        okButton.setMargin(new Insets(0, 0, 0, 0));
        cancelButton.setMargin(new Insets(0, 0, 0, 0));

        double height = 290d;

        this.setLayout(new TableLayout(new double[][] {
                { 10 / 180d, 80 / 180d, 80 / 180d, 10 / 180d },
                { 10 / height, 20 / height, 10 / height, 20 / height, 20 / height, 20 / height, 20 / height,
                        20 / height, 20 / height, 20 / height, 20 / height, 20 / height, 20 / height, 50 / height } }));

        panel1.setLayout(new TableLayout(
                new double[][] { { 10 / 180d, 50 / 180d, 120 / 180d }, { 10 / 30d, 20 / 30d } }));
        panel2.setLayout(new TableLayout(new double[][] {
                { 30 / 180d, 40 / 180d, 20 / 180d, 40 / 180d, 40 / 180d, 5 / 180d, 5 / 180d },
                { 12 / 50d, 25 / 50d, 13 / 50d } }));

        this.add(Label0, "1,3");
        this.add(Label1, "1,4");
        this.add(Label2, "1,5");
        this.add(Label3, "1,6");
        this.add(Label4, "1,7");
        this.add(Label5, "1,8");
        this.add(Label6, "1,9");
        this.add(Label7, "1,10");
        this.add(Label8, "1,11");
        this.add(Label9, "1,12");

        this.add(ColumnName0, "2,3");
        this.add(ColumnName1, "2,4");
        this.add(ColumnName2, "2,5");
        this.add(ColumnName3, "2,6");
        this.add(ColumnName4, "2,7");
        this.add(ColumnName5, "2,8");
        this.add(ColumnName6, "2,9");
        this.add(ColumnName7, "2,10");
        this.add(ColumnName8, "2,11");
        this.add(ColumnName9, "2,12");

        this.add(panel1, "0,0,3,1");
        this.add(panel2, "0,13,3,13");
        panel1.add(code, "1,1");
        panel1.add(Name, "2,1");
        panel2.add(okButton, "1,1");
        panel2.add(cancelButton, "3,1");
        okButton.addActionListener(this);
        cancelButton.addActionListener(this);
        ColumnName0.addFocusListener(this);
        ColumnName1.addFocusListener(this);
        ColumnName2.addFocusListener(this);
        ColumnName3.addFocusListener(this);
        ColumnName4.addFocusListener(this);
        ColumnName5.addFocusListener(this);
        ColumnName6.addFocusListener(this);
        ColumnName7.addFocusListener(this);
        ColumnName8.addFocusListener(this);
        ColumnName9.addFocusListener(this);
    };

    public static void setCode(String code) {
        config = LimitAlarmSetupPanel.getInstance().getPopupConfig(code);
        if (config == null) {
            return;
        }

        DecimalFormat decptFormat = new DecimalFormat("0.000");
        if (LimitAlarmAddWindow.isDecpt) {
            StringBuffer zeroSbf = new StringBuffer("0");
            int decptSpe = LimitAlarmAddWindow.decpt;
            for (int i = 0; i < decptSpe; i++) {
                if (i == 0) {
                    zeroSbf.append(".");
                }
                zeroSbf.append("0");
            }
            decptFormat = new DecimalFormat(zeroSbf.toString());
        }

        window.ColumnName0.setText(config.getBid() == null ? "" : decptFormat.format(config.getBid()));
        window.ColumnName1.setText(config.getAsk() == null ? "" : decptFormat.format(config.getAsk()));
        window.ColumnName2.setText(config.getChange() == null ? "" : decptFormat.format(config.getChange()));
        window.ColumnName3.setText(config.getPercentChange() == null ? "" : doubleFormat.format(config
                .getPercentChange()));
        window.ColumnName4.setText(config.getVolume() == null ? "" : config.getVolume().toString());
        window.ColumnName5.setText(config.getTurnover() == null ? "" : String.valueOf(config.getTurnover()));
        window.ColumnName6.setText(config.getMaxLast() == null ? "" : decptFormat.format(config.getMaxLast()));
        window.ColumnName7.setText(config.getMinLast() == null ? "" : decptFormat.format(config.getMinLast()));
        window.ColumnName8.setText(config.getQuantityLast() == null ? "" : config.getQuantityLast().toString());
        window.ColumnName9.setText(config.getChange2CallPrice() == null ? "" : doubleFormat.format(config
                .getChange2CallPrice()));

    }

    static boolean warnedWhenLastEdit = false;

    public void processNotSaveClose() {
        LimitAlarmConfig.CodeConfig oldConfig = LimitAlarmSetupPanel.getInstance().getDataAccess()
                .getCodeConfig(config.getCode());
        if (oldConfig != null) {
            config.setBid(oldConfig.getBid());
            config.setAsk(oldConfig.getAsk());
            config.setChange(oldConfig.getChange());
            config.setPercentChange(oldConfig.getPercentChange());
            config.setVolume(oldConfig.getVolume());
            config.setTurnover(oldConfig.getTurnover());
            config.setMaxLast(oldConfig.getMaxLast());
            config.setMinLast(oldConfig.getMinLast());
            config.setQuantityLast(oldConfig.getQuantityLast());
            config.setChange2CallPrice(oldConfig.getChange2CallPrice());
        } else {
            config.setCode(null);
            config.setBid(null);
            config.setAsk(null);
            config.setChange(null);
            config.setPercentChange(null);
            config.setVolume(null);
            config.setTurnover(null);
            config.setMaxLast(null);
            config.setMinLast(null);
            config.setQuantityLast(null);
            config.setChange2CallPrice(null);
        }
        config = null;
        dialog.setVisible(false);
    }

    public static Double getDouble(String str) {
        if (isEmptyStr(str)) {
            return null;
        }
        if ((Util.validateDouble(str, true, false) < 0)) {
            warnedWhenLastEdit = true;
            showMessages(warningInvalidValue);
        }
        return Double.parseDouble(str);

    }

    public static Double getNDouble(String str) {
        if (isEmptyStr(str)) {
            return null;
        }
        if ((Util.validateDouble(str, true, true) < 0)) {
            warnedWhenLastEdit = true;
            showMessages(warningInvalidValue);
            return null;
        }
        return Double.parseDouble(str);
    }

    public static Double getChange2CallPrice(String str) {
        if (isEmptyStr(str)) {
            return null;
        }
        if (Util.validateDouble(str, true, true) < 0) {
            warnedWhenLastEdit = true;
            showMessages(warningInvalidValue);
            return null;
        }
        return Double.parseDouble(str);
    }

    public static Long getLong(String str) {
        if (isEmptyStr(str)) {
            return null;
        }
        if ((Util.validateDouble(str, true, false) < 0)) {
            warnedWhenLastEdit = true;
            showMessages(warningInvalidValue);
            return null;
        }
        return Long.parseLong(str);
    }

    public static boolean isEmptyStr(String str) {
        return str == null || str.trim().equals("");
    }

    public static void setColor() {
    }

    public static void setFont() {
        int language = ResManager.getLanguage();
        Font font = null;
        if (language == ResManager.ENG){
        	font = new Font("Arial", Font.PLAIN, (int)(12*autoResizeRatio));

        }
        
        else if (language == ResManager.SC){
        	font = new Font("SimSun", Font.PLAIN, (int)(12*autoResizeRatio));
        }
        else if (language == ResManager.TC){
        	font = new Font("PMingLiU", Font.PLAIN, (int)(12*autoResizeRatio));
        }
        
        Label0.setFont(font);
        Label1.setFont(font);
        Label2.setFont(font);
        Label3.setFont(font);
        Label4.setFont(font);
        Label5.setFont(font);
        Label6.setFont(font);
        Label7.setFont(font);
        Label8.setFont(font);
        Label9.setFont(font);
        okButton.setFont(font);
        cancelButton.setFont(font);
        Name.setFont(font);
        
        code.setFont(font);
        
        Font numberFont =new Font("Arial", Font.PLAIN, (int)(12*autoResizeRatio));
        ColumnName0.setFont(numberFont);
        ColumnName1.setFont(numberFont);
        ColumnName2.setFont(numberFont);
        ColumnName3.setFont(numberFont);
        ColumnName4.setFont(numberFont);
        ColumnName5.setFont(numberFont);
        ColumnName6.setFont(numberFont);
        ColumnName7.setFont(numberFont);
        ColumnName8.setFont(numberFont);
        ColumnName9.setFont(numberFont);
        
      
    
    }

    static String warningInvalidValue;
    static String popupTitleTrail;
    static String warning_config_full;
    static String[] LabelNames = { "", "", "", "", "", "", "", "", "", "" };

    static String save_failed ;
    

    public static void setText() {
        window.okButton.setText(ResManager.getText("LimitAlarm.setup_tipOK"));
        window.cancelButton.setText(ResManager.getText("LimitAlarm.setup_tipCancel"));
        warningInvalidValue = ResManager.getText("LimitAlarm.setup_tableWarnInvalidValue");
        
        popupTitleTrail = ResManager.getText("LimitAlarm.setup_tipTitle");
        warning_config_full = ResManager.getText("LimitAlarm.setup_warnConfigFull");
        save_failed = ResManager.getText("LimitAlarm.setup_saveFailed");
        LabelNames[0] = ResManager.getText("LimitAlarm.setup_tableBid");
        LabelNames[1] = ResManager.getText("LimitAlarm.setup_tableAsk");
        LabelNames[2] = ResManager.getText("LimitAlarm.setup_tableChg");
        LabelNames[3] = ResManager.getText("LimitAlarm.setup_tablePctChg");
        LabelNames[4] = ResManager.getText("LimitAlarm.setup_tableVolume");
        LabelNames[5] = ResManager.getText("LimitAlarm.setup_tableTurnover");
        LabelNames[6] = ResManager.getText("LimitAlarm.setup_tableMaxLast");
        LabelNames[7] = ResManager.getText("LimitAlarm.setup_tableMinLast");
        LabelNames[8] = ResManager.getText("LimitAlarm.setup_tableTransQuantity");
        LabelNames[9] = ResManager.getText("LimitAlarm.setup_tableCallPriceChg");

        window.Label0.setText(LabelNames[0]);
        window.Label1.setText(LabelNames[1]);
        window.Label2.setText(LabelNames[2]);
        window.Label3.setText(LabelNames[3]);
        window.Label4.setText(LabelNames[4]);
        window.Label5.setText(LabelNames[5]);
        window.Label6.setText(LabelNames[6]);
        window.Label7.setText(LabelNames[7]);
        window.Label8.setText(LabelNames[8]);
        window.Label9.setText(LabelNames[9]);
    }

    private static LimitAlarmAddWindow window = new LimitAlarmAddWindow();
    private static JDialog dialog = createDialog(null, true, width, height);

    static JDialog createDialog(Frame frame, boolean modal, int width, int height) {
        final JDialog dialog = new JDialog(frame, true);
        dialog.setUndecorated(true);
        dialog.getRootPane().setWindowDecorationStyle(JRootPane.PLAIN_DIALOG);
        
//        System.out.println("In LimitAlarmAddWin, TableLayout.ratio=" + TableLayout.ratio + ", TableLayout.Xratio=" + TableLayout.xRatio + ", yRatio=" + TableLayout.yRatio);
        //dialog.setSize((int)(width*ratio), (int)(height*ratio));
        if (IQController.monitorRatio > 1.0) {
            autoResizeRatio = TableLayout.ratio;
            dialog.setSize((int)(width*autoResizeRatio), (int)(height*autoResizeRatio));
            setFont();
        } else {
            autoResizeRatio = 1.0;
            dialog.setSize(width, height);
            setFont();
        }
        
        dialog.setResizable(true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setContentPane(window);
        dialog.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                if (window.isShowing()) {
                    window.processNotSaveClose();
                }
            }

            @Override
            public void windowDeactivated(WindowEvent e) {
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        if (focusTable != null) {
                            if (!focusTable.requestFocusInWindow()) {
                                focusTable.requestFocus();
                            }
                        }
                    }
                });
            }
        });
        return dialog;
    }

    public static void show(Frame client, String code, int x, int y, int width, int height) {
        dialog = createDialog(client, true, width, height);
        LimitAlarmAddWindow.width = width;
        LimitAlarmAddWindow.height = height;

        window.setCode(code);
        if (window.config == null) {
            Util.showMessageDialog(client, warning_config_full.replace("{num}", String
                    .valueOf(LimitAlarmSetupTabelModel.MAX_ROW)));
            return;
        }
        warnedWhenLastEdit = false;
        window.config.setCode(code);
        if (StaticDataController.isAShareCode(code)) {
            window.code.setText(Util.getDisplayTypeWhenAShare(code) + Util.getDisCode(code));
        } else {
            window.code.setText(code);
        }
        String displayName = Util.getSecName(code, ResManager.getLanguage());
        if (displayName == null || "".equals(displayName)) {
            IndexFutStruct code2FutStruct = IndexFutureUtil.displayCode2IndexFutStruct(code);
            if (code2FutStruct == null) {
                return;
            }
            displayName = code2FutStruct.getengName();
            if (ResManager.getLanguage() == ResManager.TC) {
                displayName = code2FutStruct.gettcName();
            } else if (ResManager.getLanguage() == ResManager.SC) {
                displayName = code2FutStruct.getchiName();
            }
            if (displayName == null) {
                displayName = "";
            }
        }

        window.Name.setText(displayName);
        dialog.setLocation((int) (x - 0.5 * dialog.getBounds().getWidth()), y);
        dialog.setTitle(popupTitleTrail);
        dialog.addWindowListener(new WindowAdapter() {
            public void windowActivated(WindowEvent e) {
                // ColumnName0.requestFocusInWindow();
                // ColumnName0.requestFocusInWindow();
            }

            public void windowOpened(WindowEvent e) {
                // ColumnName0.requestFocusInWindow();
                if (LimitAlarmAddWindow.titleTpe == LimitAlarmAddWindow.TYPE_ASK) {
                    ColumnName1.requestFocus();
                } else if (LimitAlarmAddWindow.titleTpe == LimitAlarmAddWindow.TYPE_BID) {
                    ColumnName0.requestFocus();
                }
            }
        });
        okButton.addKeyListener(new KeyAdapter() {
            public void KeyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    setValue();
                }
            }
        });
        cancelButton.addKeyListener(new KeyAdapter() {
            public void KeyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    window.processNotSaveClose();
                }
            }
        });

        int typeId = DataLoadScreen.getCBBCType(config.getCode());
        switch (typeId) {
        case DataLoadScreen.SEC_TYPE_BEAR:
        case DataLoadScreen.SEC_TYPE_BEAR_N:
        case DataLoadScreen.SEC_TYPE_BEAR_R:
        case DataLoadScreen.SEC_TYPE_BULL:
        case DataLoadScreen.SEC_TYPE_Bull_N:
        case DataLoadScreen.SEC_TYPE_Bull_R:
            ColumnName9.setEditable(true);
            break;
        default:
            ColumnName9.setEditable(false);
        }

        dialog.setVisible(true);
    }

    private static IQTable focusTable = null;

    public static void showFuture(Frame client, String code, int x, int y, int width, int height, IQTable dataTable) {
        ColumnName5.setEditable(false);
        ColumnName8.setEditable(false);
        ColumnName9.setEditable(false);
        focusTable = dataTable;
        show(client, code, x, y, width, height);
    }

    public static void setValue() {
        if (warnedWhenLastEdit) {
            return;
        }
        Double dbl0 = null;
        Double dbl1 = null;
        Double dbl2 = null;
        Double dbl3 = null;
        Long dbl4 = null;
        Long dbl5 = null;
        Double dbl6 = null;
        Double dbl7 = null;
        Long dbl8 = null;
        String dbl9 = null;
        dbl0 = getDouble(ColumnName0.getText().trim());
        dbl1 = getDouble(ColumnName1.getText().trim());
        dbl2 = getNDouble((ColumnName2.getText()).trim());
        dbl3 = getNDouble((ColumnName3.getText()).trim());
        dbl4 = getLong((ColumnName4.getText()).trim());
        dbl5 = getLong((ColumnName5.getText()).trim());
        dbl6 = getDouble((ColumnName6.getText()).trim());
        dbl7 = getDouble((ColumnName7.getText()).trim());
        dbl8 = getLong((ColumnName8.getText()).trim());
        dbl9 = (ColumnName9.getText()).trim();

        if (LimitAlarmAddWindow.isDecpt) {
            dbl0 = getValueByDecpt(dbl0);
            dbl1 = getValueByDecpt(dbl1);
            dbl2 = getValueByDecpt(dbl2);
            dbl6 = getValueByDecpt(dbl6);
            dbl7 = getValueByDecpt(dbl7);
        }

        config.setBid(dbl0 == null ? null : dbl0);
        config.setAsk(dbl1 == null ? null : dbl1);
        config.setChange(dbl2 == null ? null : dbl2);
        config.setPercentChange(dbl3 == null ? null : dbl3);
        config.setVolume(dbl4 == null ? null : dbl4);
        config.setTurnover(dbl5 == null ? null : dbl5);
        config.setMaxLast(dbl6 == null ? null : dbl6);
        config.setMinLast(dbl7 == null ? null : dbl7);
        config.setQuantityLast(dbl8 == null ? null : dbl8);
        config.setChange2CallPrice(getNDouble(dbl9 == null ? null : dbl9));

        if (LimitAlarmSetupPanel.getInstance().storeConfig(config) && !warnedWhenLastEdit) {
            changeListner.fireChange(null);
            dialog.setVisible(false);
        } else if (!LimitAlarmSetupPanel.getInstance().storeConfig(config)) {
            showMessages(save_failed);
        }

    }

    private static Double getValueByDecpt(Double value) {
        if (value == null) {
            return value;
        }
        return Double.parseDouble(com.etnet.ui.formatter.Util.formatDecimal(value, decpt));
    }

    public void actionPerformed(ActionEvent e) {
        ColumnName0.requestFocusInWindow();
        if (e.getSource() == okButton) {
            setValue();
            return;
        }
        if (e.getSource() == cancelButton) {
            processNotSaveClose();
        }
    }

    public static void showMessages(String message) {
        warnedWhenLastEdit = true;
        if (ResManager.getLanguage() == ResManager.TC) {
            Font font = new Font("PMingLiu", Font.PLAIN, (int)(12*autoResizeRatio));
          
        } else if (ResManager.getLanguage() == ResManager.SC) {
            Font font = new Font("SimSum", Font.PLAIN, (int)(12*autoResizeRatio));
       

        } else if (ResManager.getLanguage() == ResManager.ENG) {
            Font font = new Font("Arial", Font.PLAIN, (int)(12*autoResizeRatio));
        
        }
        Util.showMessageDialog(window, message);
    }

    public void focusGained(FocusEvent e) {
    }

    public void focusLost(FocusEvent e) {
        warnedWhenLastEdit = false;
        if (e.getSource() == ColumnName0 && !ColumnName0.getText().equals("")) {
            if ((Util.validateDouble(ColumnName0.getText(), true, false) < 0)
                    || (Double.valueOf(ColumnName0.getText())) >= MaxShortValue) {
                warnedWhenLastEdit = true;
                showMessages(warningInvalidValue);
                ColumnName0.setText("");
                ColumnName0.requestFocusInWindow();
            }
        } else if (e.getSource() == ColumnName1 && !ColumnName1.getText().equals("")) {
            if ((Util.validateDouble(ColumnName1.getText(), true, false) < 0)
                    || (Double.valueOf(ColumnName1.getText()) >= MaxShortValue)) {
                warnedWhenLastEdit = true;
                showMessages(warningInvalidValue);
                ColumnName1.setText("");
                ColumnName1.requestFocusInWindow();
            }
        } else if (e.getSource() == ColumnName2 && !ColumnName2.getText().equals("")) {
            if ((Util.validateDouble(ColumnName2.getText(), true, true) < 0)
                    || (Double.valueOf(ColumnName2.getText()) >= MaxShortValue)) {
                warnedWhenLastEdit = true;
                showMessages(warningInvalidValue);
                ColumnName2.setText("");
                ColumnName2.requestFocusInWindow();
            }
        } else if (e.getSource() == ColumnName3 && !ColumnName3.getText().equals("")) {
            if ((Util.validateDouble(ColumnName3.getText(), true, true) < 0)
                    || (Double.valueOf(ColumnName3.getText()) >= MaxShortValue)) {
                warnedWhenLastEdit = true;
                showMessages(warningInvalidValue);
                ColumnName3.setText("");
                ColumnName3.requestFocusInWindow();
            }
        } else if (e.getSource() == ColumnName4 && !ColumnName4.getText().equals("")) {
            if ((Util.validateLong(ColumnName4.getText(), true, false) < 0)
                    || (Double.valueOf(ColumnName4.getText()) >= MaxLongValue)) {
                warnedWhenLastEdit = true;
                showMessages(warningInvalidValue);
                ColumnName4.setText("");
                ColumnName4.requestFocusInWindow();
            }
        } else if (e.getSource() == ColumnName5 && !ColumnName5.getText().equals("")) {
            if ((Util.validateLong(ColumnName5.getText(), true, false) < 0)
                    || (Double.valueOf(ColumnName5.getText()) >= MaxLongValue)) {
                warnedWhenLastEdit = true;
                showMessages(warningInvalidValue);
                ColumnName5.setText("");
                ColumnName5.requestFocusInWindow();
            }
        } else if (e.getSource() == ColumnName6 && !ColumnName6.getText().equals("")) {
            if ((Util.validateDouble(ColumnName6.getText(), true, false) < 0)
                    || (Double.valueOf(ColumnName6.getText())) >= MaxShortValue) {
                warnedWhenLastEdit = true;
                showMessages(warningInvalidValue);
                ColumnName6.setText("");
                ColumnName6.requestFocusInWindow();
            }
        } else if (e.getSource() == ColumnName7 && !ColumnName7.getText().equals("")) {
            if ((Util.validateDouble(ColumnName7.getText(), true, false) < 0)
                    || (Double.valueOf(ColumnName7.getText())) >= MaxShortValue) {
                warnedWhenLastEdit = true;
                showMessages(warningInvalidValue);
                ColumnName7.setText("");
                ColumnName7.requestFocusInWindow();
            }
        } else if (e.getSource() == ColumnName8 && !ColumnName8.getText().equals("")) {
            if ((Util.validateLong(ColumnName8.getText(), true, false) < 0)
                    || (Double.valueOf(ColumnName8.getText()) >= MaxLongValue)) {
                warnedWhenLastEdit = true;
                showMessages(warningInvalidValue);
                ColumnName8.setText("");
                ColumnName8.requestFocusInWindow();
            }
        } else if (e.getSource() == ColumnName9 && !ColumnName9.getText().equals("")) {
            if (!ColumnName9.isEditable())
                return;
            else {
                if (Util.validateDouble(ColumnName9.getText(), true, true) < 0
                        || Double.valueOf(ColumnName9.getText()) > CBBCMaxValue) {
                    warnedWhenLastEdit = true;
                    showMessages(warningInvalidValue);
                    ColumnName9.setText("");
                    ColumnName9.requestFocusInWindow();
                } else {
                    Double txtValue = Double.valueOf(ColumnName9.getText());
                    ColumnName9.setText(String.valueOf(Math.abs(txtValue)));
                }
            }
        }
    }

    public void keyPressed(KeyEvent e) {
        if (e.getKeyChar() == KeyEvent.VK_ENTER) {
            setValue();
            return;
        }

    }

    public void keyReleased(KeyEvent e) {

    }

    public void keyTyped(KeyEvent e) {
    }

    public static void setWidth(int width) {
        LimitAlarmAddWindow.width = width;
    }

    public static void setHeight(int height) {
        LimitAlarmAddWindow.height = height;
    }
}