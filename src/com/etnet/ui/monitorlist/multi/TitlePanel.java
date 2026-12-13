package com.etnet.ui.monitorlist.multi;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.applet.Applet;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Point;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import javax.swing.AbstractAction;
import javax.swing.ComboBoxEditor;
import javax.swing.ImageIcon;
import javax.swing.InputMap;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.RootPaneContainer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.Document;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.CodeSearchable;
import com.etnet.ui.comm.HandCursorLabelMouseListener;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQImageLabel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.futures.futuresquotation.bean.FuturesQuotationDataAccess;
import com.etnet.ui.monitorlist.CodeSearchJPanel;
import com.etnet.ui.monitorlist.bean.DataAccess;
import com.etnet.ui.monitorlist.bean.WarrantListInfo;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.MutiQuoteScreen;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.KeyIgnorDocument;

public class TitlePanel extends JPanel {
    private IQComboBox inputComboBox;
    private ComboBoxEditor comboBoxEditor;
    private JTextField textField;
    private IQLabel titleLabel;
    private IQViewPortControlBar controlBar;

    private boolean isWarrant = true;
    private static final String UNDERLY_CODE_HSI = "HSI";
    private static final String UNDERLY_CODE_CEI = "CEI";
    private Map<String, String> specUnderlyCodeMap = new HashMap<String, String>();

    private int viewType = IQViewPort.QUARTER_VIEW_PORT;
    private ContentPanel contentPanel;
    private DataAccess dataAccess;
    private MonitorListMultiScreen screen;

    private static int WARRANT = 2;
    private static JLayeredPane layeredPane;
    private static RootPaneContainer topContainer;

    public CodeSearchJPanel cdSearchJPanel;
    List<WarrantListInfo> wlInfoList;
    
    public IQImageLabel zoominBtn = new IQImageLabel();
    public IQImageLabel zoomoutBtn = new IQImageLabel();
    
    private ImageIcon zoomInIc = ResManager.getIcon(StaticConst.ICON_ZOOM_IN_MUTI);
    private ImageIcon zoomOutIc = ResManager.getIcon(StaticConst.ICON_ZOOM_OUT_MUTI);

    public TitlePanel(ContentPanel contentPanel, IQViewPortControlBar controlBar, boolean isWarrant, int viewType) {
        this.contentPanel = contentPanel;
        this.controlBar = controlBar;
        this.isWarrant = isWarrant;
        this.viewType = viewType;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    public TitlePanel(ContentPanel contentPanel, IQViewPortControlBar controlBar, boolean isWarrant) {
        this(contentPanel, controlBar, true, IQViewPort.QUARTER_VIEW_PORT);
    }

    public TitlePanel(ContentPanel contentPanel, IQViewPortControlBar controlBar) {
        this(contentPanel, controlBar, true);
    }

    private void createGUI() {

        /* CodeSearchJPanel */
        cdSearchJPanel = new CodeSearchJPanel(contentPanel.getScreen(), false);
        cdSearchJPanel.getCurrSelectedTab().setListType(WARRANT);
        cdSearchJPanel.getCurrSelectedTab().setColor();
        ((CodeSearchable) contentPanel.getScreen()).setCdSearchJPanel(cdSearchJPanel);

        /* JComboBox */
        this.mapingUnderlyCodeList();
        Set<String> keySet = specUnderlyCodeMap.keySet();
        String[] codeList = new String[keySet.size()];
        keySet.toArray(codeList);
        Arrays.sort(codeList);

        Vector<String> underlyCodeVector = new Vector<String>(Arrays.asList(codeList));
        if (underlyCodeVector.remove(UNDERLY_CODE_CEI)) {
            underlyCodeVector.add(0, UNDERLY_CODE_CEI);
        }
        if (underlyCodeVector.remove(UNDERLY_CODE_HSI)) {
            underlyCodeVector.add(0, UNDERLY_CODE_HSI);
        }
        wlInfoList = new ArrayList<WarrantListInfo>();
        for (int i = 0; i < underlyCodeVector.size(); i++) {
            String str = (String) underlyCodeVector.get(i);
            WarrantListInfo info = new WarrantListInfo();
            info.setCode(str);
            info.setEngName(str);
            info.setChiSCName(FuturesQuotationDataAccess.getIndexNameByCode(info.getCode(), 1));
            info.setChiName(FuturesQuotationDataAccess.getIndexNameByCode(info.getCode(), 2));
            wlInfoList.add(info);
        }

        cdSearchJPanel.getCurrSelectedTab().setWarrantList(wlInfoList);

        inputComboBox = new IQComboBox(underlyCodeVector);
        inputComboBox.setSelectedItem(null);
        inputComboBox.setEditable(true);

        inputComboBox.setEmptyEditor();
        List<Integer> list = new ArrayList<Integer>();
        list.add(0);
        list.add(1);
        inputComboBox.addEnterKey(list);

        inputComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    String code = e.getItem().toString();
                    // inputComboBox.setSelectedItem("");

                    String underlyingCode;
                    underlyingCode = specUnderlyCodeMap.get(code);

                    if ((underlyingCode == null) || (underlyingCode.trim().equalsIgnoreCase(""))) {
                        return;
                    }
                    if ((code != null) && (!code.trim().equalsIgnoreCase(""))) {
                        changeSecCode(code);
                    }
                }
            }
        });

        inputComboBox.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (e.getModifiers() == ActionEvent.MOUSE_EVENT_MASK) {
                    textField.setText("");
                }

            }
        });

        KeyStroke ks = KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0);
        inputComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks, "down");
        inputComboBox.getActionMap().put("down", new DownAction());

        KeyStroke ks_space = KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0);
        inputComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_space, "space");
        inputComboBox.getActionMap().put("space", new SpaceAction());

        comboBoxEditor = inputComboBox.getEditor();
        comboBoxEditor.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JTextField tf = (JTextField) comboBoxEditor.getEditorComponent();
                String code = tf.getText().trim();
                tf.setText("");

                if ((code != null) && (!code.trim().equalsIgnoreCase(""))) {
                    changeSecCode(code);
                }
            }
        });

        textField = (JTextField) comboBoxEditor.getEditorComponent();
        textField.setDocument(new KeyIgnorDocument(ResManager.getIgnorKeys(IQClient.MUTI_QUOTE_ID)));
        InputMap inputMap = textField.getInputMap(WHEN_FOCUSED);
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "null");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "null");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "null");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "null");

        titleLabel = new IQLabel();
        titleLabel.addMouseListener(new HandCursorLabelMouseListener(true) {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() >= 2) {
                    if (!isEmpty(e)) {
                        Map map = IQController.putCode(IQClient.WAR_CBBC_MONITORING_ID, contentPanel
                                .getUnderlyingCode());
                        Object obj = isWarrant() ? (StaticConst.SCREENOPTION_WARCBBC_WARMONITORING)
                                : (StaticConst.SCREENOPTION_WARCBBC_CBBCMONITORING);
                        map.put(StaticConst.SCREENPARAM_OPTION, obj);
                        IQController.getInstance().userPressedMenuitem(IQClient.WAR_CBBC_MONITORING_ID, map);
                    }
                }
            }
        });

        textField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                topContainer = getTopContainer(screen);

                if (topContainer == null) {
                    return;
                }
                layeredPane = topContainer.getLayeredPane();
                Point p = ResManager.getRBPoint(topContainer, screen);
                if (layeredPane != null) {
                    // if input is stock, no code search
                    if (isNum(textField.getText())) {
                        setCodeSearchVisible(false);
                        return;
                    }
                    int x = (int) p.getX() - getWidth() + textField.getX();
                    int y = (int) p.getY() + textField.getHeight() - 25;
                    // int y = TitlePanel.this.getHeight() + textField.getHeight() + 15;
                    // cdSearchJPanel.setBounds(x, y, (int)(getWidth()*2/3),
                    // (int)(IQClient.PARENT_FRAME.getHeight()/2.6));
                    cdSearchJPanel.setBounds(x, y, (int) (370 * ((TableLayout) getLayout()).ratio),
                                             (int) (IQClient.HEIGHT / 3.0D * ((TableLayout) getLayout()).ratio));
                    cdSearchJPanel.getCurrSelectedTab().highlightRow = 0;
                    cdSearchJPanel.getCurrSelectedTab().setTableInfocus(false);
                    // cdSearchJPanel.codeSearchListTablePanel.setHighlightString(textField.getText().toUpperCase());
                    layeredPane.add(cdSearchJPanel, JLayeredPane.POPUP_LAYER, 0);
                }

                textField.requestFocusInWindow();

                switch (e.getKeyCode()) {
                case KeyEvent.VK_ENTER:
                case KeyEvent.VK_ESCAPE:
                    setCodeSearchVisible(false);
                    textField.setText("");
                    break;
                case KeyEvent.VK_SPACE:
                    break;
                case KeyEvent.VK_DOWN:
                    if ("".equals(textField.getText().trim())) {
                        setCodeSearchVisible(false);
                        return;
                    }
                    cdSearchJPanel.getCurrSelectedTab().setTableInfocus(true);
                    cdSearchJPanel.getCurrSelectedTab().getCodeSearchTable().requestFocusInWindow();
                    break;
                case KeyEvent.VK_UP:
                    cdSearchJPanel.getCurrSelectedTab().setCurrPage(1);
                    break;
                default:
                    // cdSearchJPanel.codeSearchListTablePanel.query(textField.getText().toUpperCase(), null, "");
                    inputComboBox.hidePopup();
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
                if (!"".equals(textField.getText()) && textField.getText() != null) {
                    if (isNum(textField.getText()))
                        return;
                    cdSearchJPanel.query(textField.getText().toUpperCase(), screen.getCode());
                }
            }

            public void removeUpdate(DocumentEvent e) {
                if (!"".equals(textField.getText()) && textField.getText() != null) {
                    if (isNum(textField.getText()))
                        return;
                    cdSearchJPanel.query(textField.getText().toUpperCase(), screen.getCode());
                }
            }
        });
        
        //add A-/+ button
        zoominBtn.setImageDigitalResize(true);
        zoominBtn.setImage(zoomInIc);
        zoomoutBtn.setImageDigitalResize(true);
        zoomoutBtn.setImage(zoomOutIc);

        zoominBtn.addMouseListener(new MouseAdapter() {
            public void mouseReleased(MouseEvent e) {
                if (zoominBtn.isEnabled())
                    jbZoomInText_actionPerformed();
            }
        });
        
        zoomoutBtn.addMouseListener(new MouseAdapter() {
            public void mouseReleased(MouseEvent e) {
                if (zoomoutBtn.isEnabled())
                    jbZoomOutText_actionPerformed();
            }
        });

        final double BW = MutiQuoteScreen.getViewPortSize(viewType).getWidth();
        final double BH = MutiQuoteScreen.getTitleBarHeight();
        double[][] size = {

                
                { 5, 110 / BW, 5, MutiQuoteScreen.getLockButtonWidht(), 5, TableLayout.FILL, 28 / BW, 1, 28 / BW, 1,
                    MutiQuoteScreen.getControllBarWidth() }, { 5 / BH, TableLayoutConstants.FILL, 8 / BH } };

        
        TableLayout thisLayout = new TableLayout(new double[][] {
                { 3, 10, 2, 230 / BW, 5, 113 / BW, TableLayout.FILL, 28 / BW, 5, 28 / BW, 5,
                        MutiQuoteScreen.getControllBarWidth() }, { 5 / BH, TableLayoutConstants.FILL, 8 / BH } });

        this.setLayout(new TableLayout(size));
        this.add(inputComboBox, "1, 1");
        this.add(controlBar.getLockButton(), "3, 1");
        this.add(titleLabel, "5, 1");
        
        //add A-/+ button
        this.add(zoominBtn, "6, 1");
        this.add(zoomoutBtn, "8, 1");
        
        //this.add(controlBar, "6, 1");
        this.add(controlBar, "10, 1");
        this.setBorder(Util.createTitleBarBorder());
    }
    
    public void jbZoomOutText_actionPerformed() {
        if (contentPanel.zoomIndex < contentPanel.MAX_INDEX){
            ++contentPanel.zoomIndex;
        }

        if (contentPanel.zoomIndex == contentPanel.MAX_INDEX) {
            zoomoutBtn.setEnabled(false);
        }
        if (zoominBtn.isEnabled() == false) {
            zoominBtn.setEnabled(true);
        }
        contentPanel.setZoomInOut();
    }

    public void jbZoomInText_actionPerformed() {
        if (contentPanel.zoomIndex > 0){
            --contentPanel.zoomIndex;
        }

        if (contentPanel.zoomIndex == 0) {
            zoominBtn.setEnabled(false);
        }
        if (zoomoutBtn.isEnabled() == false) {
            zoomoutBtn.setEnabled(true);
        }
        

        
        contentPanel.setZoomInOut();
    }
    
    public void adjustZoomButtonVisible(int zoomIndex) {
    	
    	zoomoutBtn.setEnabled(true);
    	zoominBtn.setEnabled(true);
    	
        if (zoomIndex == 0) {
            zoominBtn.setEnabled(false);
        }
        if (zoomIndex >= 4) {
            zoomoutBtn.setEnabled(false);
        }
    }

    private void mapingUnderlyCodeList() {
        specUnderlyCodeMap.clear();
        List<String> underlyCodeList = Util.getSpecialUnderlyList();
        if ((underlyCodeList != null) && (underlyCodeList.size() > 0)) {
            int pos = -1;
            String key = null;
            for (String str : underlyCodeList) {
                if ((str != null) && (str.trim().length() > 0)) {
                    pos = str.indexOf('.');
                    if (pos >= 0) {
                        key = str.substring(pos + 1);
                    } else {
                        key = str;
                    }
                    specUnderlyCodeMap.put(key, str);
                }
            }
        }
    }

    public void changeSecCode(String code) {
        String newCode = null;
        if (Util.validateCode(code)) {
            newCode = Util.codeTrim(code);
        } else {
            newCode = specUnderlyCodeMap.get(code.toUpperCase());
            cdSearchJPanel.getCurrSelectedTab().changeDefaultCode();
        }
        if ((newCode != null) && (!newCode.trim().equals(""))) {
            ((MonitorListMultiScreen) screen).changeSecCode(newCode);
        }
    }

    public boolean isUnderlyCode(String code) {
        return specUnderlyCodeMap.containsValue(code);
    }

    public void setColor() {
        this.setBackground(ResManager.getColor("MonitorListScreen.TitleBarBGColor"));
        inputComboBox.setBackground(ResManager.getColor("MonitorListScreen.InputComboBoxBgColor"));
        inputComboBox.setForeground(ResManager.getColor("MonitorListScreen.InputComboBoxFgColor"));
        titleLabel.setForeground(ResManager.getColor("MonitorListScreen.TitleTextColor"));
        if (cdSearchJPanel != null)
            cdSearchJPanel.setColor();
    }

    public void setFont() {
        Font pinYinSrhFont = ResManager.getFont("PinYinSrhFont");
        // inputComboBox.setBaseFont(ResManager.getFont("TabTitleFont"));
        inputComboBox.setBaseFont(ResManager.getFont("PinYinSrhFont"));
        titleLabel.setBaseFont(ResManager.getFont("WarrantCBBCMonitor4MqScreen.TitleNameFont"));
        // textField.setFont(pinYinSrhFont);

    }

    public void setText() {
        if (isWarrant()) {
            titleLabel.setText(ResManager.getText("MutiQuoteScreen.FeatureOption_WarrantMonitoring"));
        } else {
            titleLabel.setText(ResManager.getText("MutiQuoteScreen.FeatureOption_CBBCMonitoring"));
        }
    }

    public boolean isWarrant() {
        return isWarrant;
    }

    public void setWarrant(boolean isWarrant) {
        this.isWarrant = isWarrant;
    }

    public ContentPanel getContentPanel() {
        return contentPanel;
    }

    public void setContentPanel(ContentPanel contentPanel) {
        this.contentPanel = contentPanel;
    }

    public void setDataAccess(DataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public DataAccess getDataAccess() {
        return dataAccess;
    }

    public MonitorListMultiScreen getScreen() {
        return screen;
    }

    public void setScreen(MonitorListMultiScreen screen) {
        this.screen = screen;
    }

    public IQComboBox getComboBox() {
        return inputComboBox;
    }

    public JTextField getTextField() {
        return textField;
    }

    public void setTextField(JTextField textField) {
        this.textField = textField;
    }

    private static RootPaneContainer getTopContainer(Component comp) {
        Container parent = comp.getParent();
        while (!(parent instanceof Window || parent instanceof Applet) && (parent != null)) {
            parent = parent.getParent();
        }
        return (RootPaneContainer) parent;
    }

    public static boolean isNum(String value) {
        boolean result = false;
        if (value != null) {
            result = value.matches("[0-9]+");
        }
        return result;
    }

    public void setCodeSearchVisible(boolean setVisible) {
        cdSearchJPanel.setVisible(setVisible);
    }

    public String getUnderlyingCode(String code) {
        return (String) specUnderlyCodeMap.get(code);
    }

    class DownAction extends AbstractAction {
        public void actionPerformed(ActionEvent e) {
            JComboBox comboBox = (JComboBox) e.getSource();
            ComboBoxEditor editor = comboBox.getEditor();
            JTextField text = (JTextField) editor.getEditorComponent();
            if ("".equals(text.getText().trim())) {
                if (comboBox.isEnabled() && comboBox.isShowing()) {
                    int index = comboBox.getSelectedIndex();
                    if (index < comboBox.getModel().getSize() - 1) {
                        comboBox.setSelectedIndex(index + 1);
                    }
                }
                comboBox.showPopup();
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

    public void destory() {
        this.cdSearchJPanel.destory();
        this.removeAll();
    }
}
