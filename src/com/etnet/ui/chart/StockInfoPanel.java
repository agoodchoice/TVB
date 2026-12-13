package com.etnet.ui.chart;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.Vector;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ComboBoxEditor;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.metal.MetalComboBoxEditor;
import javax.swing.text.Document;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.IndexBaseInfo;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.compare.IQCompareChartController;
import com.etnet.ui.chart.compare.IQCompareChartController.ChartModel;
import com.etnet.ui.chart.drawtools.FloatTextEditor;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.ToolKitMouseEvent;
import com.etnet.ui.componets.SecurityChiEngNameLabel;
import com.etnet.ui.componets.SteppedComboBox;
import com.etnet.ui.componets.SteppedComboBoxUI;
import com.etnet.ui.limitalarm.LimitAlarmComboBoxDecorate;
import com.etnet.ui.limitalarm.setup.LimitAlarmSetupPanel;
import com.etnet.ui.monitorlist.CodeSearchJPanel;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;
import com.etnet.ui.util.KeyIgnorDocument;
import com.etnet.ui.util.PinYinSearchHelper.PinYinSearchScreen;

/**
 * this panel shows some information of the stock,for example stock name and stock code
 * 
 * @author larry
 * @edited Rocky on 20130423 for Chart screen and T+1 Chart
 */
public class StockInfoPanel extends JPanel {
    protected SteppedComboBox inputComboBox;
    protected ComboBoxEditor comboBoxEditor;
    // public IQLabel secCodeLabel;
    // private IQLabel secChiNameLabel;
    // private IQLabel secEngNameLabel;
    private boolean isTV_Mode3 =false; 
    
    public SecurityChiEngNameLabel secChiEngNameLabel = new SecurityChiEngNameLabel() {
        protected double getRatio() {
            return TableLayout.ratio;
        }
    };

    public String secCode;
    private String tcName;
    private String scName;
    private String engName;
    protected Screen screen;
    private boolean isUserAction = true;
    protected boolean isSelfHandlerSpecialKey = true;

    private Map<Integer, IndexFutStruct> codeMap = new TreeMap<Integer, IndexFutStruct>();
    private Map<Integer, IndexFutStruct> codeSearchMap = new TreeMap<Integer, IndexFutStruct>();

    protected Map<String, IndexFutStruct> DataMap = new HashMap<String, IndexFutStruct>();
    private Vector<String> underlyCodeVector = new Vector<String>();
    public Set<String> currenCodeSet = new HashSet<String>();
    public Map<String, IndexFutStruct> codeToInfo = new HashMap<String, IndexFutStruct>();
    private Map<String, TVBCodeChangeBean> simpleCodeToIndexFutStruct = new HashMap<String, TVBCodeChangeBean>();
    protected Map<String, String> codeToFullName = new HashMap<String, String>();
    public String FutCode = "";

    private JTextField textField;
    protected CodeSearchJPanel cdSearchJPanel;
    private static JLayeredPane layeredPane;

    List<IndexFutStruct> chartInfoList;
    int CHARTTYPE = 4;
    protected List<Integer> enterLoopList;
    protected String[] enterLoopTargetList;
    private ToolKitMouseEvent toolKitMouseEvent;
    private String eventReminder;
    private Color normalBgColor;
    double IQScreenRatio = IQController.monitorRatio;
    
    public StockInfoPanel(Screen screen) {
    	this(screen, false);
    }
    
    public StockInfoPanel(Screen screen, boolean isTV_Mode3) {
    	this.isTV_Mode3 = isTV_Mode3;
        /* CodeSearchJPanel */
        cdSearchJPanel = new CodeSearchJPanel(-1, screen, true, this.isTV_Mode3) {
            private static final long serialVersionUID = 1L;

            public void setVisible(boolean flag) {
                if (flag) {
                    initPinYinSerachPopup();
                }
                super.setVisible(flag);
            }

        };
        cdSearchJPanel.getCurrSelectedTab().setListType(CHARTTYPE);

        this.mapingUnderlyCodeList();
        this.screen = screen;
        this.createGUI();
        this.setColor(ResManager.getColor("TitleBarBGColor"));
        this.setFont();
        toolKitMouseEvent = new ToolKitMouseEvent(cdSearchJPanel);
    }

    public void changeSecCode(String code) {
        if ((!code.equalsIgnoreCase(secCode)) && (StaticDataController.isValidSecCode(code))) {
            if (screen instanceof IQChartScreen
                    && ((IQChartScreen) screen).getRelatedETChartPanelByStockInfoPanel(this)
                            .getCompareChartController().isThisModel(ChartModel.COMPARE)) {
                ((IQChartScreen) screen).changeCode(code, 0, 0);
                return;
            }
            handelHeaderBgColor(code);
            secCode = code;
            // secCodeLabel.setText(secCode);
            // secChiNameLabel.setText("");
            // secEngNameLabel.setText("");
            secChiEngNameLabel.refresh(ResManager.getFieldID("code"), secCode);
            secChiEngNameLabel.refresh(ResManager.getFieldID("nameTChi"), "");
            secChiEngNameLabel.refresh(ResManager.getFieldID("nameSChi"), "");
            secChiEngNameLabel.refresh(ResManager.getFieldID("nameEng"), "");
            // changeSecCode(secCode);
            IQChartScreen trScreen = (IQChartScreen) screen;
            trScreen.changeCode(code, 0, 0);
        } else {
            showWarningForCompareChart(code);
        }
    }

    public void showWarningForCompareChart(String code) {
        if (screen instanceof IQChartScreen
                && ((IQChartScreen) screen).getRelatedETChartPanelByStockInfoPanel(this).getCompareChartController()
                        .isThisModel(ChartModel.COMPARE)) {
            code = IQCompareChartController.getDisplayCode(code);
            if (!code.equals("")) {
                Util.showMessageDialog(((IQChartScreen) screen).getRelatedETChartPanelByStockInfoPanel(this), code
                        + ResManager.getText("CompareChart.codeAlreadyExist"));
            }
        }
    }

    private void handelHeaderBgColor(String newCode) {
        if (newCode == null || "".equals(newCode)) {
            this.setBackground(normalBgColor);
            return;
        }
        boolean isAshare = StaticDataController.isAShareCode(newCode);
        if (isAshare) {
            this.setBackground(ResManager.getColor("SHHongKong.HeaderColor"));
        } else if (!isAshare || secCode.equals("")) {
            this.setBackground(normalBgColor);
        }
    }

    // Added by Rocky, to check if code is Future code(its type equal to 1 or 3) or Index code(its type equal to 2).
    private static boolean isIndexFuture(String sscode) {
        boolean bRet = false;
        int len = sscode.length();
        String inital = "";
        String end = "";

        if (len == 5) {
            inital = sscode.substring(0, 1);
            end = sscode.substring(4);
            if (inital.equalsIgnoreCase("F")) {
                if (end.equalsIgnoreCase("2") || end.equalsIgnoreCase("1"))
                    bRet = true;
            }
        }

        return bRet;
    }

    private void SetCodeType(String sscode, IndexFutStruct istruct, List monthList) {
        String month = "";
        istruct.setType(2);
        if (!isIndexFuture(sscode)) {
            return;
        }

        istruct.setType(1);
        String tempcode = sscode;
        sscode = sscode.substring(1, 4);
        month = tempcode.substring(4);
        istruct.setSSCode(sscode);

        if (!(screen instanceof LimitAlarmComboBoxDecorate)) {
            istruct.setHSCode(sscode);
        }

        if (month.equals("2")) {
            istruct.setmonth(1);
            if (monthList != null) {
                istruct.setType(3);// future nextmonth
            }
        }

        boolean isAhftCode = DataLoadScreen.isAHFTIndex(sscode);
        istruct.setAhftCode(isAhftCode);
    }

    // Modified by Rocky for T+1 Chart on 2013-04-14
    private void mapingUnderlyCodeList() {
        DataMap.clear();
        codeMap.clear();
        codeSearchMap.clear();
        underlyCodeVector.clear();
        this.simpleCodeToIndexFutStruct.clear();
        codeToFullName.clear();

        chartInfoList = new ArrayList<IndexFutStruct>();
        //aaaa
        //public static List<IndexBaseInfo> getScreenList(String screenID) {
        //List<IndexBaseInfo> underlyCodeList = StaticDataController.getIndexInfoList();//
        //List<IndexBaseInfo> underlyCodeList = StaticDataController.getIndexInfoList();
        List<IndexBaseInfo> underlyCodeList =   DataLoadScreen.getScreenList(DataLoadScreen.ChartCode_Name_TV3);
        List<String> monthList = StaticDataController.getFutureMonth("HSI");
        
        if (monthList != null) {
            Collections.sort(monthList);
        }

        if ((underlyCodeList != null) && (underlyCodeList.size() > 0)) {
            for (IndexBaseInfo indexBaseInfo : underlyCodeList) {
                // Step 1: process codeMap of chart
                IndexFutStruct istruct = new IndexFutStruct();
                IndexFutStruct codeSearchStruct = null;
                int pos1 = -1;
                String code = indexBaseInfo.getCode();
                String key = indexBaseInfo.getPosition();
                String sscode = null;
                String hscode = null;
                String month = null;

                // pos1 = code.indexOf('_');
                // if (pos1 >= 0) {
                // sscode = code.substring(0, pos1);
                // hscode = code.substring(pos1 + 1);
                // } else {
                // sscode = code;
                // hscode = code;
                // }
                //                
                sscode = code;
                hscode = indexBaseInfo.getDisplayCode();

                istruct.setSSCode(sscode);
                istruct.setHSCode(hscode);

                istruct.setengName(indexBaseInfo.getEnName());

                istruct.settcName(indexBaseInfo.getTcName());
                istruct.setchiName(indexBaseInfo.getScName());

                // Set Code Type
                SetCodeType(sscode, istruct, monthList);// Added by Rocky with a dedicated function to set Code type
                codeMap.put(Integer.parseInt(key), istruct);

                codeSearchStruct = istruct.copy();
                codeSearchMap.put(Integer.parseInt(key), codeSearchStruct);

                // Step 2: process DataMap of chart

                if (!getFutureRight() && istruct.getType() != 2) {
                    continue;
                }

                DataMap.put(indexBaseInfo.getFullName(), istruct);
                codeSearchStruct.setHSCode(indexBaseInfo.getDisplayCode());
                underlyCodeVector.add(indexBaseInfo.getFullName());
                chartInfoList.add(codeSearchStruct);
                String futureCode = getFutureCode(istruct);
                if (futureCode != null) {
                    codeToFullName.put(futureCode, indexBaseInfo.getFullName());
                } else {
                    codeToFullName.put(istruct.getSSCode(), indexBaseInfo.getFullName());
                }
                int index = -1;
                if ((index = indexBaseInfo.getFullName().indexOf("-")) >= 0) {
                    simpleCodeToIndexFutStruct.put(indexBaseInfo.getFullName().substring(0, index).trim(),
                                                   new TVBCodeChangeBean(indexBaseInfo.getFullName(), istruct));
                }
            }

            cdSearchJPanel.getCurrSelectedTab().setChartList(chartInfoList);
        }
    }

    private boolean getFutureRight() {
        return IQClient.getInstance().getAccessRightController().hasFutureDisRight();
    }

    protected void changeSecCode() {
        JTextField tf = (JTextField) comboBoxEditor.getEditorComponent();
        String newCode = tf.getText();
        if (!StaticDataController.isAShareCode(newCode)) {
            newCode = Util.codeTrim(newCode);
        }
        if ((!newCode.equalsIgnoreCase(secCode)) && (StaticDataController.isValidSecCode(newCode))) {
            if (screen instanceof IQChartScreen
                    && ((IQChartScreen) screen).getRelatedETChartPanelByStockInfoPanel(this)
                            .getCompareChartController().isThisModel(ChartModel.COMPARE)) {
                // if is compare , this need to do nothing
            } else {
                handelHeaderBgColor(newCode);
                secCode = newCode;
                // secCodeLabel.setText(secCode);
                // secChiNameLabel.setText("");
                // secEngNameLabel.setText("");
                secChiEngNameLabel.refresh(ResManager.getFieldID("code"), secCode);
                secChiEngNameLabel.refresh(ResManager.getFieldID("nameTChi"), "");
                secChiEngNameLabel.refresh(ResManager.getFieldID("nameSChi"), "");
                secChiEngNameLabel.refresh(ResManager.getFieldID("nameEng"), "");
            }
            // changeSecCode(secCode);
            IQChartScreen trScreen = (IQChartScreen) screen;
            trScreen.changeCode(newCode, 0, 0);
        } else {
            if (newCode.equalsIgnoreCase(secCode)) {
                this.showWarningForCompareChart(secCode);
            }
            if (!"".equals(tf.getText())) {
                cdSearchJPanel.getCurrSelectedTab().changeDefaultCode();
            }
        }
        tf.setText("");
    }

    public String getSelectedStr() {
        String fullName = codeToFullName.get(this.secCode);
        if (fullName == null) {
            return "";
        }
        return fullName;
    }

    private String getFutureCode(IndexFutStruct istruct) {
        List<String> monthList = StaticDataController.getFutureMonth(istruct.getSSCode());
        if (monthList != null) {
            Collections.sort(monthList);
            return istruct.getHSCode() + "." + monthList.get(istruct.getmonth());
        }
        return null;
    }

    protected void changeSelectedSecCode(ItemEvent e) {
        if (e.getStateChange() == ItemEvent.SELECTED) {
            String code = e.getItem().toString();
            if ((code == null) || (code.trim().equalsIgnoreCase(""))) {
                // System.out.println("select code err !");
                return;
            }
            IndexFutStruct istruct = DataMap.get(code);
            if (istruct == null)
                return;
            String newcode = "";
            if (istruct.getType() == 2)// index
            {
                newcode = istruct.getSSCode();
            } else {
                FutCode = code;

                List<String> monthList = StaticDataController.getFutureMonth(istruct.getSSCode());

                if (monthList != null) {
                    Collections.sort(monthList);
                    newcode = istruct.getHSCode() + "." + monthList.get(istruct.getmonth());
                } else {
                    inputComboBox.setSelectedItem("");
                    return;
                }
            }
            if (screen instanceof IQChartScreen
                    && ((IQChartScreen) screen).getRelatedETChartPanelByStockInfoPanel(this)
                            .getCompareChartController().isThisModel(ChartModel.COMPARE)) {
                ((IQChartScreen) screen).changeCode(newcode, istruct.getType(), istruct.getmonth());
                inputComboBox.setSelectedItem("");
                return;
            }
            if (!newcode.equalsIgnoreCase(secCode)) {
                handelHeaderBgColor(newcode);
                secCode = newcode;
                // secCodeLabel.setText(fcode);
                // changeSecCode(secCode);this.
                IQChartScreen trScreen = (IQChartScreen) screen;
                trScreen.changeCode(secCode, istruct.getType(), istruct.getmonth());
                IndexFutStruct struct = codeToInfo.get(secCode);

                if (struct != null) {
                    struct.setchiName(istruct.getchiName());
                    struct.settcName(istruct.gettcName());
                    struct.setengName(istruct.getengName());

                    secChiEngNameLabel.refresh(ResManager.getFieldID("code"), "");
                    secChiEngNameLabel.refresh(ResManager.getFieldID("nameTChi"), struct.gettcName());
                    secChiEngNameLabel.refresh(ResManager.getFieldID("nameSChi"), struct.getchiName());
                    secChiEngNameLabel.refresh(ResManager.getFieldID("nameEng"), struct.getengName());
                }
                // this.secCode = fcode;
                this.scName = istruct.getchiName();
                this.tcName = istruct.gettcName();
                this.engName = istruct.getengName();

            } else {
                showWarningForCompareChart(newcode);
            }
            inputComboBox.setSelectedItem("");
        }
    }

    public void changeSelectedSecCode(IndexFutStruct info) {

        IndexFutStruct istruct = info;
        if (istruct == null)
            return;
        String newcode = "";
        if (istruct.getType() == 2)// index
        {
            newcode = istruct.getSSCode();
        } else {
            FutCode = info.getHSCode();
            if (FutCode.startsWith("F")) {
                // FutCode = FutCode.substring(1, FutCode.length() - 1);
                FutCode = info.getSSCode();
                // if(info.isAhftCode()) {
                // FutCode = DataLoadScreen.getAHFTKeyByValue(FutCode);
                // }
            }
            List<String> monthList = StaticDataController.getFutureMonth(FutCode);
            if (monthList != null) {
                Collections.sort(monthList);
                newcode = FutCode + "." + monthList.get(istruct.getmonth());
            } else {
                inputComboBox.setSelectedItem("");
                return;
            }
        }
        if (screen instanceof IQChartScreen
                && ((IQChartScreen) screen).getRelatedETChartPanelByStockInfoPanel(this).getCompareChartController()
                        .isThisModel(ChartModel.COMPARE)) {
            ((IQChartScreen) screen).changeCode(newcode, istruct.getType(), istruct.getmonth());
            inputComboBox.setSelectedItem("");
            return;
        }
        if (!newcode.equalsIgnoreCase(secCode)) {
            handelHeaderBgColor(newcode);
            secCode = newcode;
            // secCodeLabel.setText(fcode);
            // changeSecCode(secCode);
            IQChartScreen trScreen = (IQChartScreen) screen;
            trScreen.changeCode(secCode, istruct.getType(), istruct.getmonth());
            IndexFutStruct struct = codeToInfo.get(secCode);

            if (struct != null) {
                struct.setchiName(istruct.getchiName());
                struct.settcName(istruct.gettcName());
                struct.setengName(istruct.getengName());

                secChiEngNameLabel.refresh(ResManager.getFieldID("code"), "");
                secChiEngNameLabel.refresh(ResManager.getFieldID("nameTChi"), struct.gettcName());
                secChiEngNameLabel.refresh(ResManager.getFieldID("nameSChi"), struct.getchiName());
                secChiEngNameLabel.refresh(ResManager.getFieldID("nameEng"), struct.getengName());
            }
            // this.secCode = fcode;
            this.scName = istruct.getchiName();
            this.tcName = istruct.gettcName();
            this.engName = istruct.getengName();

        } else {
            showWarningForCompareChart(newcode);
        }
        inputComboBox.setSelectedItem("");
    }

    public Vector<String> getUnderlyCodeVector() {
        return underlyCodeVector;
    }

    public Map<String, IndexFutStruct> getDataMap() {
        return DataMap;
    }

    public TVBCodeChangeBean getIndexFutStruct(String simpleCode) {
        return simpleCodeToIndexFutStruct.get(simpleCode);
    }

    private void createGUI() {
        // Vector<String> underlyCodeVector = new Vector<String>(specUnderlyCodeMap.keySet());
        inputComboBox = new SteppedComboBox(underlyCodeVector) {
            {
                setUI(new SteppedComboBoxUI() {
                    public void installUI(JComponent c) {
                        super.installUI(c);
                        this.popup.getList().setBackground(Color.white);
                    }
                });
            }
        };
        inputComboBox.setSelectedItem(null);
        inputComboBox.setEditable(true);
        inputComboBox.getEditor().setItem(null);
        if (screen instanceof IQChartScreen) {
            inputComboBox.setPopupWidth(387, 1);
        } else if (screen instanceof LimitAlarmComboBoxDecorate) {
            inputComboBox.setPopupWidth(387, 3);
        }
        inputComboBox.setPopupLeftAlign(true);
        inputComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    if (!isUserAction) {
                        isUserAction = !isUserAction;
                        return;
                    }
                    changeSelectedSecCode(e);
                }
            }
        });
        
        KeyStroke ks = KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0);
        inputComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks, "noList");
        inputComboBox.getActionMap().put("noList", new NoListAction(null));

        KeyStroke ks_space = KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0);
        inputComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_space, "space");
        inputComboBox.getActionMap().put("space", new SpaceAction());

        comboBoxEditor = new MetalComboBoxEditor() {
            {
                JTextField oldEditor = editor;
                editor = new JTextField("", 9) {

                    // workaround for 4530952
                    public void setText(String s) {
                        if (getText().equals(s)) {
                            return;
                        }
                        super.setText(s);
                    }

                    // The preferred and minimum sizes are overriden and padded by
                    // 4 to keep the size as it previously was. Refer to bugs
                    // 4775789 and 4517214 for details.
                    public Dimension getPreferredSize() {
                        Dimension pref = super.getPreferredSize();
                        pref.height += 4;
                        return pref;
                    }

                    public Dimension getMinimumSize() {
                        Dimension min = super.getMinimumSize();
                        min.height += 4;
                        return min;
                    }

                    protected void processKeyEvent(KeyEvent e) {
                        if (e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_RIGHT
                                || e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_DOWN
                                || e.getKeyCode() == KeyEvent.VK_DIVIDE || e.getKeyCode() == KeyEvent.VK_ADD
                                || e.getKeyCode() == KeyEvent.VK_SUBTRACT) {
                            JTextField text = (JTextField) comboBoxEditor.getEditorComponent();
                            if ("".equals(text.getText().trim()) && isSelfHandlerSpecialKey) {
                                keyEventHandler(e);
                                return;
                            }
                        }
                        super.processKeyEvent(e);
                    }
                };
                editor.setBorder(oldEditor.getBorder());
            }
        };

        JTextField tf = (JTextField) comboBoxEditor.getEditorComponent();
        tf.setDocument((new KeyIgnorDocument(ResManager.getIgnorKeys(IQClient.CHART_ID))));
        inputComboBox.setEditor(comboBoxEditor);
        comboBoxEditor.getEditorComponent();
        comboBoxEditor.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                changeSecCode();
            }
        });

        tf.addFocusListener(new FocusListener() {

            public void focusGained(FocusEvent e) {
                if (AccessRightController.getInstance().isTVB_Mode() && FloatTextEditor.getInstance().isHide()) {
                    FloatTextEditor.getInstance().getBaseComponent().requestFocus();
                }
            }

            public void focusLost(FocusEvent e) {
            }

        });

        enterLoopList = new ArrayList<Integer>();

        if (!getFutureRight()) {
            enterLoopTargetList = new String[] { "HSIS.HSI", "HSIS.CEI" };
        } else {
            enterLoopTargetList = new String[] { "HSIS.HSI", "FHSI1", "HSIS.CEI", "FHHI1" };
        }

        generateEnterLoopList();

        // List<Integer> list = new ArrayList<Integer>();
        // list.add(0);// HSI
        // list.add(1);// FHSI
        // // list.add(3);// FHSI*
        // list.add(7);// CEI
        // list.add(8);//FHHI
        // // list.add(10);//FHHI*

        // if (!getFutureRight()) {
        // list.clear();
        // list.add(0);
        // list.add(1);
        // }

        inputComboBox.addEnterKey(enterLoopList);

        textField = (JTextField) comboBoxEditor.getEditorComponent();
        textField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                if (layeredPane != null) {
                    // if input is stock, no code search
                    if (isNum(textField.getText())) {
                        setCodeSearchVisible(false);
                        return;
                    }
                    cdSearchJPanel.getCurrSelectedTab().highlightRow = 0;
                    cdSearchJPanel.getCurrSelectedTab().setTableInfocus(false);
                    // cdSearchJPanel.codeSearchListTablePanel.setHighlightString(textField.getText().toUpperCase());
                    layeredPane.add(cdSearchJPanel, JLayeredPane.POPUP_LAYER, 0);
                    cdSearchJPanel.getCurrSelectedTab().codeSearchTable.invalidate();
                    cdSearchJPanel.getCurrSelectedTab().codeSearchTable.repaint();
                }

                // textField.requestFocusInWindow();

                switch (e.getKeyCode()) {

                case KeyEvent.VK_ENTER:
                    setCodeSearchVisible(false);
                    if (!(screen instanceof LimitAlarmComboBoxDecorate)) {
                        textField.setText("");
                    }
                    break;
                case KeyEvent.VK_ESCAPE:
                    setCodeSearchVisible(false);
                    //if (!(screen instanceof LimitAlarmComboBoxDecorate)) {    // limit alarm follow other screen behaviour
                        textField.setText("");
                    //}
                    break;
                case KeyEvent.VK_SPACE:
                    break;
                case KeyEvent.VK_DOWN:
                    // layeredPane.requestFocusInWindow();
                    cdSearchJPanel.getCurrSelectedTab().setTableInfocus(true);
                    cdSearchJPanel.getCurrSelectedTab().getCodeSearchTable().requestFocusInWindow();
                    break;
                case KeyEvent.VK_UP:
                    cdSearchJPanel.getCurrSelectedTab().setCurrPage(1);
                    break;
                case KeyEvent.VK_PAGE_DOWN:
                    cdSearchJPanel.getCurrSelectedTab().setCurrPage(0);
                    break;
                case KeyEvent.VK_PAGE_UP:
                    cdSearchJPanel.getCurrSelectedTab().setCurrPage(1);
                    break;
                default:
                    // cdSearchJPanel.codeSearchListTablePanel.query(textField.getText().toUpperCase(), null, "");
                    setCodeSearchVisible(true);
                    break;
                }
                if ("".equals(textField.getText()))
                    setCodeSearchVisible(false);
            }
        });

        Document doc = textField.getDocument();
        doc.addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) {
            }

            public void insertUpdate(DocumentEvent e) {
                texFieldInsertUpdate(e);
            }

            public void removeUpdate(DocumentEvent e) {
                textFieldRemoveUpdate(e);
            }
        });

        final double BW = 890d;
        final double BH = 35d;
        double[][] size = { { 10, 70 / BW, 20 / BW, 190 / BW, 10, 200 / BW, 5, 180 / BW, TableLayout.FILL, 63d / BW },
                { 5 / BH, 25 / BH, 5 / BH } };
        TableLayout tableLayout = new TableLayout(size);
        
//        double[][] size = { { 10, 70*IQScreenRatio*com.etnet.ui.chart.TableLayout.ratio, 20*IQScreenRatio*com.etnet.ui.chart.TableLayout.ratio, 
//            190*IQScreenRatio*com.etnet.ui.chart.TableLayout.ratio, 10, 200*IQScreenRatio*com.etnet.ui.chart.TableLayout.ratio, 5, 
//            180*IQScreenRatio*com.etnet.ui.chart.TableLayout.ratio, com.etnet.ui.chart.TableLayout.FILL, 63*IQScreenRatio*com.etnet.ui.chart.TableLayout.ratio },
//                { 5 / BH, 25 / BH, 5 / BH } };
//        com.etnet.ui.chart.TableLayout tableLayout = new com.etnet.ui.chart.TableLayout(size);  // this way the combo-box not good resize width
        
        this.setLayout(tableLayout);

        this.add(inputComboBox, "1, 1");
        this.add(secChiEngNameLabel, "3, 1, 8, 1");
        // this.add(secCodeLabel, "2, 1");
        // this.add(secChiNameLabel, "3, 1");
        // this.add(secEngNameLabel, "5, 1");
        KeyStroke pdown = KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_DOWN, 0);
        Action oldPageDownAction = inputComboBox.getActionMap()
                .get(inputComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).get(pdown));
        inputComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(pdown, "pagedown");
        inputComboBox.getActionMap().put("pagedown", new NoListAction(oldPageDownAction));

        KeyStroke pup = KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_UP, 0);
        Action oldPageUpAction = inputComboBox.getActionMap()
                .get(inputComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).get(pup));
        inputComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(pup, "pageup");
        inputComboBox.getActionMap().put("pageup", new NoListAction(oldPageUpAction));
    }

    protected boolean isIgnorePinYinSearch(String text) {
        return false;
    }

    private void initPinYinSerachPopup() {
        if (screen instanceof LimitAlarmComboBoxDecorate && screen.dialog != null) {
            layeredPane = screen.dialog.getLayeredPane();
        } else if (screen.frame != null) {
            layeredPane = screen.frame.getLayeredPane();
        } else {
            return;
        }

        if (layeredPane != null) {
            int x = inputComboBox.getX();
            int y = inputComboBox.getY() + textField.getHeight();
            // cdSearchJPanel.setBounds(x, y,
            // (int)(IQClient.PARENT_FRAME.getWidth()/3),(int)(IQClient.PARENT_FRAME.getHeight()/2.6));
            // cdSearchJPanel.setBounds(x, y,
            // (int)(getWidth()/1.7),(int)(IQClient.PARENT_FRAME.getHeight()/3.1));
            // cdSearchJPanel.codeSearchListTablePanel.renderer.tableRatio = 0.00;
            
            cdSearchJPanel.getCurrSelectedTab().renderer.tableRatio = getRatio();
            int width = (int) (getWidth() / 1.7);

            // Set the Row Height of Table in PY Search Panel, according to Ratio, Added by Rocky .
            // int baseRowHeight = (int) (20 * TableLayout.ratio);
            // cdSearchJPanel.getCurrSelectedTab().codeSearchTable.setBaseRowHeight(baseRowHeight);
            
            if (screen instanceof LimitAlarmComboBoxDecorate) {
                if (IQScreenRatio > 1.0) {
                    width = (int) (460 * IQScreenRatio);
                } else {
                    width = (int) (478 * getRatio()) + 1;
                }
                Dimension dim = Util.getJLayeredPaneLocation(inputComboBox);
                x = dim.width;
                
                if (IQScreenRatio > 1.0) {
                    if (!isNeedAjustPinYinSearchShowLocation()
                            || (getScrollBarY() - dim.height > (int) (705 / 2.8 * IQScreenRatio))) {
                        y = dim.height + inputComboBox.getHeight();
                    } else {
                        y = dim.height - (int) (705 / 2.8 * IQScreenRatio);
                    }
                } else {
                    if (!isNeedAjustPinYinSearchShowLocation()
                            || (getScrollBarY() - dim.height > (int) (705 / 2.8 * getRatio()))) {
                        y = dim.height + inputComboBox.getHeight();
                    } else {
                        y = dim.height - (int) (705 / 2.8 * getRatio());
                    }
                }
            }
            
            if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
                if (IQScreenRatio > 1.0) {
                    if (screen instanceof IQChartScreen) {
                        //System.err.println("IQChart isAShare 4K Mon case, setBound height="+(int) ((705 / 2.8 * getRatio())));
                        cdSearchJPanel.setBounds(x, y, (int)(width), (int) ((700 / 2.8 * getRatio())));
                    } else {
                        //System.err.println("Not IQChart, isAShare 4K Mon case, setBound height="+(int) ((705 / 2.8 * getRatio())));
                        cdSearchJPanel.setBounds(x, y, (int)(width), (int) ((690 / 2.8 * IQScreenRatio)));
                    }
                } else {
                    cdSearchJPanel.setBounds(x, y, (int)(width), (int) ((705 / 2.8 * getRatio())));
                }
            } else {
                if (IQScreenRatio > 1.0) {
                    if (screen instanceof IQChartScreen) {
                        //System.err.println("IQChart NON_AShare 4K Mon case, setBound height="+(int) (int) ((705 / 3.1 * getRatio())));
                        cdSearchJPanel.setBounds(x, y, (int)(width), (int) ((705 / 3.1 * getRatio())));
                    } else {
                        //System.err.println("Not IQChart NON_AShare 4K Mon case, setBound height="+(int) ((690 / 3.1 * autoResizeRatio)));
                        cdSearchJPanel.setBounds(x, y, (int)(width), (int) ((690 / 3.1 * IQScreenRatio)));
                    }
                } else {
                    cdSearchJPanel.setBounds(x, y, (int)(width), (int) ((705 / 3.1 * getRatio())));
                }
                
            }
        }
    }

    public double getRatio() {
        return TableLayout.ratio;
        // return com.etnet.ui.chart.TableLayout.ratio;
    }

    protected int getScrollBarY() {
        return LimitAlarmSetupPanel.getInstance().getScrollBarBottomY();
    }

    protected boolean isNeedAjustPinYinSearchShowLocation() {
        return false;
    }

    protected void textFieldRemoveUpdate(DocumentEvent e) {
        if (!"".equals(textField.getText()) && textField.getText() != null) {
            if (isNum(textField.getText()))
                return;
            cdSearchJPanel.query(textField.getText().toUpperCase(), screen.getCode());
        }
    }

    protected void texFieldInsertUpdate(DocumentEvent e) {
        if (!"".equals(textField.getText()) && textField.getText() != null) {
            if (isNum(textField.getText()))
                return;
            cdSearchJPanel.query(textField.getText().toUpperCase(), screen.getCode());
        }
    }

    protected void keyEventHandler(KeyEvent e) {
        if (screen != null) {
            IQChartScreen trScreen = (IQChartScreen) screen;
            trScreen.processPostKeyEvent(e);
        }
    }

    /**
     * Create industry info panel.
     * 
     * @param color
     * @return
     */

    public void setColor(Color normalBgColor) {
        this.normalBgColor = normalBgColor;
        secChiEngNameLabel.setForeground(ResManager.getColor("TitleTextColor"));
        if (cdSearchJPanel != null) {
            cdSearchJPanel.setColor();
        }
        handelHeaderBgColor(this.secCode);
    }

    public void setFont() {
        secChiEngNameLabel.setSecCodeBaseFont(ResManager.getFont("SecCdFont"));
        secChiEngNameLabel.setChiNameBaseFont(ResManager.getFont("SecChineseNameFont4MQnCQ"));
        secChiEngNameLabel.setEngNameBaseFont(ResManager.getFont("SecEnglishNameFont"));
        secChiEngNameLabel.setCodeHeaderTypeFont(ResManager.getFont("SecChineseTypeFont4MQnHCQ"));
        inputComboBox.setBaseFont(ResManager.getFont("PinYinSrhFont"));
        if (cdSearchJPanel != null) {
            cdSearchJPanel.setFont();
        }
        this.mapingUnderlyCodeList();
        this.invalidate();
    }

    public void setText() {
        if (cdSearchJPanel != null) {
            cdSearchJPanel.setText();
        }
        if (secCode == "" || secCode == null) {
            clearData();
            return;
        }
        IndexFutStruct struct = codeToInfo.get(Util.formatAShareCode(secCode));
        this.handelHeaderBgColor(secCode);
        if (struct == null) {
            clearData();
            return;
        }
        int pos = secCode.indexOf('.');
        if (pos < 0) {
            secChiEngNameLabel.refresh(ResManager.getFieldID("code"), secCode);
        } else {
            secChiEngNameLabel.refresh(ResManager.getFieldID("code"), "");
        }
        secChiEngNameLabel.refresh(ResManager.getFieldID("nameTChi"), struct.gettcName());
        secChiEngNameLabel.refresh(ResManager.getFieldID("nameSChi"), struct.getchiName());
        secChiEngNameLabel.refresh(ResManager.getFieldID("nameEng"), struct.getengName());
        this.mapingUnderlyCodeList();
    }

    public void clearData() {
        // System.err.println("call stockinfo cleardata code=" + secCode);
        this.secCode = "";
        this.tcName = "";
        this.scName = "";
        this.engName = "";
        secChiEngNameLabel.refresh(ResManager.getFieldID("code"), "");
        secChiEngNameLabel.clearData();
        this.textField.setText("");
        this.cdSearchJPanel.setVisible(false);
        this.setBackground(ResManager.getColor("TitleBarBGColor"));
    }

    /**
     * collect fieldid of interfaces, put it into fieldSet, this method will be called by screen
     * 
     * @param fieldSet
     */
    public void addField(Set<String> fieldSet) {
        if (fieldSet != null) {
            fieldSet.add(ResManager.getFieldID("code"));
            fieldSet.add(ResManager.getFieldID("nameEng"));
            fieldSet.add(ResManager.getFieldID("nameSChi"));
            fieldSet.add(ResManager.getFieldID("nameTChi"));
            fieldSet.add(ResManager.getFieldID("prefixGBName"));
        }
    }

    public void RemoveField(Set<String> fieldSet) {
        if (fieldSet != null) {
            fieldSet.remove(ResManager.getFieldID("nameEng"));
            fieldSet.remove(ResManager.getFieldID("nameSChi"));
            fieldSet.remove(ResManager.getFieldID("nameTChi"));
        }
    }

    /**
     * Receive data, update the interface
     * 
     * @param struct
     *            data object
     */
    public void refresh(QuoteStruct struct) {
        Map<String, Object> map = struct.getFieldValueMap();

        Object value = map.get(ResManager.getFieldID("code"));
        String tempcode = "";
        if (value != null) {
            tempcode = value.toString();
            List<String> tempCodeList = new Vector<String>(currenCodeSet);
            boolean bFind = false;
            for (int icode = 0; icode < tempCodeList.size(); icode++) {
                String chartcode = tempCodeList.get(icode);
                if (chartcode == "" || chartcode == null)
                    return;
                if (Util.getDisCode(chartcode).equalsIgnoreCase(Util.getDisCode(tempcode))) {
                    bFind = true;
                    break;
                }
            }
            if (!bFind)
                return;
            int pos = Util.getDisCode(tempcode).indexOf('.');
            if (pos < 0) {
                secChiEngNameLabel.refresh(ResManager.getFieldID("code"), Util.getDisCode(tempcode));
                // secCodeLabel.setText(tempcode);
            } else
                secChiEngNameLabel.refresh(ResManager.getFieldID("code"), "");// secCodeLabel.setText("");
            this.secCode = Util.getDisCode(tempcode);
        }
        value = map.get(ResManager.getFieldID("nameTChi"));

        if (value != null) {
            tcName = value.toString();
            if (secCode != "" && secCode != null) {
                if (codeToInfo.get(secCode) != null)
                    codeToInfo.get(secCode).settcName(tcName);
            }
            secChiEngNameLabel.refresh(ResManager.getFieldID("nameTChi"), tcName);
        }
        value = map.get(ResManager.getFieldID("nameSChi"));

        if (value != null) {
            scName = value.toString();
            if (secCode != "" && secCode != null) {
                if (codeToInfo.get(secCode) != null)
                    codeToInfo.get(secCode).setchiName(scName);
            }
            secChiEngNameLabel.refresh(ResManager.getFieldID("nameSChi"), scName);
        }

        value = map.get(ResManager.getFieldID("prefixGBName"));
        if (value != null) {
            eventReminder = value.toString();
            if (secCode != "" && secCode != null) {
                if (codeToInfo.get(secCode) != null)
                    codeToInfo.get(secCode).setEventReminder(eventReminder);
            }
            secChiEngNameLabel.refresh(ResManager.getFieldID("prefixGBName"), value.toString());
        }

        value = map.get(ResManager.getFieldID("nameEng"));

        if (value != null) {
            engName = value.toString();
            if (secCode != "" && secCode != null) {
                if (codeToInfo.get(secCode) != null)
                    codeToInfo.get(secCode).setengName(engName);
            }
            secChiEngNameLabel.refresh(ResManager.getFieldID("nameEng"), value.toString());
        }
    }

    public String getTcName() {
        return this.tcName;
    }

    public String getScName() {
        return this.scName;
    }

    public String getEngName() {
        return this.engName;
    }

    public String getCode() {
        return this.secCode;
    }

    public void addCode(String code) {
        currenCodeSet.add(code);
        IndexFutStruct struct = new IndexFutStruct();
        struct.setSSCode(code);
        codeToInfo.put(Util.formatAShareCode(code), struct);
        if (IndexFutureUtil.containDisplayCodeOrRealCode(code)) {
            String displayCode = IndexFutureUtil.realCode2DisplayCode(code);
            displayCode = displayCode == null ? code : displayCode;
            IndexBaseInfo info = IndexFutureUtil.displayCode2IndexBaseInfo(displayCode);
            if (info != null) {
                struct.settcName(info.getTcName());
                struct.setchiName(info.getScName());
                struct.setengName(info.getEnName());
            }
        } else {
            secChiEngNameLabel.refresh(ResManager.getFieldID("code"), code);
            struct.settcName(Util.getSecName(Util.formatAShareCode(code), ResManager.TC));
            struct.setchiName(Util.getSecName(Util.formatAShareCode(code), ResManager.SC));
            struct.setengName(Util.getSecName(Util.formatAShareCode(code), ResManager.ENG));
        }
        handelHeaderBgColor(code);
        secChiEngNameLabel.refresh(ResManager.getFieldID("nameTChi"), struct.gettcName());
        secChiEngNameLabel.refresh(ResManager.getFieldID("nameSChi"), struct.getchiName());
        secChiEngNameLabel.refresh(ResManager.getFieldID("nameEng"), struct.getengName());
    }

    public void removeCode(String code) {
        currenCodeSet.remove(code);
        codeToInfo.remove(code);
    }

    public void requestFocusForInput() {

        boolean result = inputComboBox.requestFocusInWindow();

        IQClient.printFocus("requestFocusInWindow in IQChartScreen for inputComboBox. result = " + result);
    }

    public boolean isOnInputComponent(int x, int y) {
        return inputComboBox.contains(x, y) || inputComboBox.isPopupVisible();
    }

    public synchronized void linkToFutureChart(String futureCode) {

        String splitCodes[] = futureCode.split("\\.");
        String realCode = splitCodes[0];
        for (Map.Entry<String, IndexFutStruct> entry : DataMap.entrySet()) {
            // String displayCode = entry.getKey();
            IndexFutStruct istruct = entry.getValue();
            // String hsCode = istruct.getHSCode();
            String ssCode = istruct.getSSCode();
            int type = istruct.getType();

            if (ssCode != null && ssCode.equalsIgnoreCase(realCode) && type == 1) { // Current month
                this.codeToInfo.put(futureCode, istruct);
                this.setText();
                break;
            }
        }
    }

    public void ChangeFutCode(String code) {
        if ((code == null) || (code.trim().equalsIgnoreCase(""))) {
            // System.out.println("select code err !");
            return;
        }

        IndexFutStruct istruct = DataMap.get(code);
        if (istruct == null)
            return;
        String newcode = "";
        if (istruct.getType() == 2)// index
        {
            newcode = istruct.getSSCode();
        } else {
            FutCode = code;
            List<String> monthList = StaticDataController.getFutureMonth(istruct.getHSCode());
            if (monthList != null) {
                Collections.sort(monthList);
                newcode = istruct.getHSCode() + "." + monthList.get(istruct.getmonth());
            } else {
                return;
            }
        }
        if (!newcode.equalsIgnoreCase(secCode)) {
            secCode = newcode;
            IQChartScreen trScreen = (IQChartScreen) screen;
            trScreen.changeCode(secCode, istruct.getType(), istruct.getmonth());
            IndexFutStruct struct = codeToInfo.get(secCode);

            if (struct != null) {
                struct.setchiName(istruct.getchiName());
                struct.settcName(istruct.gettcName());
                struct.setengName(istruct.getengName());

                secChiEngNameLabel.refresh(ResManager.getFieldID("code"), "");
                secChiEngNameLabel.refresh(ResManager.getFieldID("nameTChi"), struct.gettcName());
                secChiEngNameLabel.refresh(ResManager.getFieldID("nameSChi"), struct.getchiName());
                secChiEngNameLabel.refresh(ResManager.getFieldID("nameEng"), struct.getengName());
            }
            // this.secCode = fcode;
            this.scName = istruct.getchiName();
            this.tcName = istruct.gettcName();
            this.engName = istruct.getengName();

        }
    }

    protected static boolean isNum(String value) {
        boolean result = false;
        if (value != null) {
            result = value.matches("[0-9]+");
        }
        return result;
    }

    public void setCodeSearchVisible(boolean setVisible) {
        cdSearchJPanel.setVisible(setVisible);
    }

    public JTextField getTextField() {
        return textField;
    }

    private class NoListAction extends AbstractAction {
        private static final long serialVersionUID = 1L;
        private Action oldAction;

        public NoListAction(Action oldAction) {
            this.oldAction = oldAction;
        }

        public void actionPerformed(ActionEvent e) {
            if (this.oldAction != null && !cdSearchJPanel.isVisible()) {
                this.oldAction.actionPerformed(e);
            }
        }
    }

    class SpaceAction extends AbstractAction {
        public void actionPerformed(ActionEvent e) {
            JComboBox comboBox = (JComboBox) e.getSource();
            ComboBoxEditor editor = comboBox.getEditor();
            JTextField text = (JTextField) editor.getEditorComponent();
            if (!"".equals(text.getText().trim())) {
                cdSearchJPanel.getCurrSelectedTab().setPageDown();
            }
        }
    }

    public int locateIndexPosition(String searchTxt) {
        int rtn = -1;
        String idxCodeStr = "";

        List<IndexBaseInfo> underlyCodeList = StaticDataController.getIndexInfoList();
        if ((underlyCodeList != null) && (underlyCodeList.size() > 0)) {
            for (int i = 0; i < underlyCodeList.size(); i++) {
                idxCodeStr = underlyCodeList.get(i).getCode();
                if (searchTxt.equalsIgnoreCase(idxCodeStr)) {
                    rtn = i;
                    break;
                }
            }
        }

        return rtn;
    }

    public void generateEnterLoopList() {
        // Create enterloop list
        int locatedIndex = -1;
        enterLoopList.clear();

        for (int i = 0; i < enterLoopTargetList.length; i++) {
            locatedIndex = locateIndexPosition(enterLoopTargetList[i]);
            if (locatedIndex != -1) {
                enterLoopList.add(locatedIndex);
            }
        }
    }

    public void destory() {
        this.screen = null;
        this.cdSearchJPanel.destory();
        this.removeAll();
        toolKitMouseEvent.destory();
    }

    public void changeStockInfoPanelState(String selectedStr) {
        IndexFutStruct istruct = DataMap.get(selectedStr);
        if (istruct == null)
            return;
        String newcode = "";
        if (istruct.getType() == 2)// index
        {
            newcode = istruct.getSSCode();
        } else {
            FutCode = selectedStr;
            List<String> monthList = StaticDataController.getFutureMonth(istruct.getSSCode());
            if (monthList != null) {
                Collections.sort(monthList);
                newcode = istruct.getHSCode() + "." + monthList.get(istruct.getmonth());
            } else {
                inputComboBox.setSelectedItem("");
                return;
            }
        }
        if (!newcode.equalsIgnoreCase(secCode)) {
            handelHeaderBgColor(newcode);
            secCode = newcode;
            IndexFutStruct struct = codeToInfo.get(secCode);
            if (struct != null) {
                struct.setchiName(istruct.getchiName());
                struct.settcName(istruct.gettcName());
                struct.setengName(istruct.getengName());
                secChiEngNameLabel.refresh(ResManager.getFieldID("code"), "");
                secChiEngNameLabel.refresh(ResManager.getFieldID("nameTChi"), struct.gettcName());
                secChiEngNameLabel.refresh(ResManager.getFieldID("nameSChi"), struct.getchiName());
                secChiEngNameLabel.refresh(ResManager.getFieldID("nameEng"), struct.getengName());
            }
            this.scName = istruct.getchiName();
            this.tcName = istruct.gettcName();
            this.engName = istruct.getengName();

        }
    }

}
