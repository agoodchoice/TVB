package com.etnet.ui.futures.multQuoteFutures;

import info.clearthought.layout.TableLayout;

import java.applet.Applet;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Point;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.AbstractAction;
import javax.swing.ComboBoxEditor;
import javax.swing.DefaultComboBoxModel;
import javax.swing.InputMap;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.RootPaneContainer;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.Document;

import com.etnet.client.IQClient;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.CodeSearchable;
import com.etnet.ui.comm.HandCursorLabelMouseListener;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQImageLabel;
import com.etnet.ui.componets.IQLabel_Extend;
import com.etnet.ui.futures.futuresquotation.bean.SingleFutureListInfo;
import com.etnet.ui.monitorlist.CodeSearchJPanel;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.MutiQuoteScreen;
import com.etnet.ui.mutiquote.temp.FutureScreenBuilder;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.FutureUtilities;
import com.etnet.ui.util.KeyIgnorDocument;

public class TopPanel extends InnerPanel {

    /**
     *
     */
    private static final long serialVersionUID = 1L;
    IQComboBox indexComboBox = new IQComboBox();
    ComboBoxEditor comboBoxEditor;
    JTextField textField;
    int comboxindex = 0;

    MultiFuturePanel outterPanel;
    public boolean isUserAction = true;

    private static JLayeredPane layeredPane;
    private static RootPaneContainer topContainer;
    public CodeSearchJPanel cdSearchJPanel;
    protected static int FUTURETYPE = 1;
    List<SingleFutureListInfo> sflInfoList = new ArrayList<SingleFutureListInfo>();;
    Map<String, SingleFutureListInfo> allFutureMap;

    private IQImageLabel future_Chart_linkage = new IQImageLabel();// Added by Rocky, in order to link big chart screen

    protected boolean dataInitDone = false;
    List<String> indexAndStockCodeList = new Vector<String>();
    Vector<String> indexAndStockNameList = new Vector<String>();
    DefaultComboBoxModel dateModel;
    MultiFutureScreen screen;
    String code;
    String mutiSessionCode;

    public TopPanel(MultiFuturePanel outterPanel) {
        this.outterPanel = outterPanel;
        this.code = outterPanel.getCode();
        createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    public void setFutureCode(String code) {

    }

    List<Integer> enterLoopList;
    protected String[] enterLoopTargetList;
    // private ImageLabel tipLabel = new ImageLabel();
    protected IQLabel_Extend tipLabel = new IQLabel_Extend();
    private TableLayout tableLayout;
    private double height;
    private double width;

    public void initLayout() {
        height = 40d;
        width = 0d;
        screen = (MultiFutureScreen) outterPanel.getScreen();
        if (screen.getViewType() == IQViewPort.HORIZONTAL_VIEW_PORT) {
            width = 890;
        } else {
            width = (890 - MutiQuoteScreen.getDividerSize()) / 2;
        }
        double[][] size = {
                { 5 / width, 303 / width, TableLayout.FILL, 15 / width, 10 / width, 90 / width, 7 / width,
                        MutiQuoteScreen.getControllBarWidth() }, { 5 / height, 27 / height, 8 / height } };
        if (!future_Chart_linkage.isVisible()) {
            size[0][4] = 1;
            size[0][5] = 1;
        }
        tableLayout = new TableLayout(size);
        this.setLayout(tableLayout);

        this.add(indexComboBox, "1,1");
        this.add(future_Chart_linkage, "5,1");
        this.add(tipLabel, "3,1,c,c");
        if (screen.getBar() != null) {
            this.add(screen.getBar(), "7,1");
        }
    }

    public void createGUI() {

        /* CodeSearchJPanel */
        cdSearchJPanel = new CodeSearchJPanel(CodeSearchJPanel.SCREEN_TYPE_FUTURE, outterPanel.getScreen(), false);
        cdSearchJPanel.getCurrSelectedTab().setListType(FUTURETYPE);
        cdSearchJPanel.getCurrSelectedTab().setColor();
        ((CodeSearchable) outterPanel.screen).setCdSearchJPanel(cdSearchJPanel);

        future_Chart_linkage.setVerticalAlignment(SwingConstants.CENTER);
        future_Chart_linkage.setHorizontalAlignment(SwingConstants.RIGHT);

        indexComboBox.setEditable(true);
        KeyStroke ks = KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0);
        indexComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks, "down");
        indexComboBox.getActionMap().put("down", new DownAction());

        KeyStroke ks_space = KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0);
        indexComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_space, "space");
        indexComboBox.getActionMap().put("space", new SpaceAction());

        indexComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {

                    comboxindex = indexComboBox.getSelectedIndex();
                    if (comboxindex < 0 || comboxindex >= indexAndStockCodeList.size()) {
                        return;
                    }

                    code = indexAndStockCodeList.get(comboxindex);
                    FutureScreenBuilder.updateMutiFutMap(posViewTarget, code); // moved to here from line 6
                    // move the existing line to line between line 7 and line 8
                    if (isUserAction) {
                        outterPanel.changeCode();
                    }
                    TopPanel.this.setIcon(); // show linkage to Chart Screen
                }
            }
        });

        this.setBorder(Util.createTitleBarBorder());
        indexComboBox.setMaximumRowCount(10);

        comboBoxEditor = indexComboBox.getEditor();
        textField = (JTextField) comboBoxEditor.getEditorComponent();
        // textField.setBackground(ResManager.getColor("CodeSearch.ComboxBGColor"));
        textField.setDocument(new KeyIgnorDocument(ResManager.getIgnorKeys(IQClient.WAR_CBBC_MONITORING_ID)));
        InputMap inputMap = textField.getInputMap(WHEN_FOCUSED);
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "null");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "null");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "null");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "null");

        KeyStroke ks_numpad8 = KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD8, 0);
        indexComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_numpad8, "ks_numpad8");
        indexComboBox.getActionMap().put("ks_numpad8", null);

        KeyStroke ks_numpad2 = KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD2, 0);
        indexComboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_numpad2, "ks_numpad2");
        indexComboBox.getActionMap().put("ks_numpad2", null);

        // Stephen
        enterLoopList = new ArrayList<Integer>();
        enterLoopTargetList = new String[] { "HSI", "HHI", "MHI", "MCH", "GLD", "VHS", "CUS" };

        textField.addKeyListener(new java.awt.event.KeyAdapter() {

            public void keyTyped(KeyEvent e) {

                String str = String.valueOf(e.getKeyChar());
                if (".".equals(str)) {
                    e.consume();
                }
            }

            public void keyReleased(KeyEvent e) {
                topContainer = getTopContainer(outterPanel.screen);

                if (topContainer == null) {
                    return;
                }
                layeredPane = topContainer.getLayeredPane();
                Point p = ResManager.getRBPoint(topContainer, outterPanel.screen);
                if (layeredPane != null) {
                    // if input is stock, no code search
                    if (isNum(textField.getText()) || "".equals(textField.getText())
                            || indexAndStockNameList.contains(textField.getText().trim())) {
                        setCodeSearchVisible(false);
                        if (e.getKeyCode() == KeyEvent.VK_DIVIDE || e.getKeyCode() == KeyEvent.VK_SLASH
                                || e.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
                            setSelectedItem();
                        }
                        return;
                    }
                    int x = (int) p.getX() - getWidth() + textField.getX();
                    int y = (int) p.getY() + textField.getHeight() - 25;
                    cdSearchJPanel.setBounds(x, y, (int) (370 * ((TableLayout) getLayout()).ratio),
                                             (int) (IQClient.HEIGHT / 3.0D * ((TableLayout) getLayout()).ratio));
                    cdSearchJPanel.getCurrSelectedTab().highlightRow = 0;
                    cdSearchJPanel.getCurrSelectedTab().setTableInfocus(true); // set True to fix using mouse select
                    cdSearchJPanel.getCurrSelectedTab().renderer.setInitSet(false);

                    layeredPane.add(cdSearchJPanel, JLayeredPane.POPUP_LAYER, 0);
                }

                textField.requestFocusInWindow();

                switch (e.getKeyCode()) {
                case KeyEvent.VK_ENTER:
                case KeyEvent.VK_ESCAPE:
                    setCodeSearchVisible(false);
                    setSelectedItem();
                    break;
                case KeyEvent.VK_SPACE:
                    break;
                case KeyEvent.VK_DOWN:
                    // Need jump to 2nd row in codeSearchListTablePanel
                    cdSearchJPanel.getCurrSelectedTab().renderer.setInitSet(true);
                    // cdSearchJPanel.codeSearchListTablePanel.setTableInfocus(true);
                    cdSearchJPanel.getCurrSelectedTab().getCodeSearchTable().requestFocusInWindow();
                    break;
                case KeyEvent.VK_UP:
                    cdSearchJPanel.getCurrSelectedTab().setCurrPage(1);
                    break;
                default:
                    indexComboBox.hidePopup();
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
                    if (isNum(textField.getText()) || indexAndStockNameList.contains(textField.getText()))
                        return;
                    // cdSearchJPanel.codeSearchListTablePanel.setHighlightString(textField.getText().toUpperCase());
                    // cdSearchJPanel.codeSearchListTablePanel.query(textField.getText().toUpperCase(), null, "");
                    // fix for jump to 2nd row in codeSearchListTablePanel
                    cdSearchJPanel.query(textField.getText().toUpperCase(), screen.getCode());
                    cdSearchJPanel.getCurrSelectedTab().renderer.setInitSet(false);
                    // cdSearchJPanel.setVisible(true);
                }
            }

            public void removeUpdate(DocumentEvent e) {
                if (!"".equals(textField.getText()) && textField.getText() != null) {
                    if (isNum(textField.getText()) || indexAndStockNameList.contains(textField.getText()))
                        return;
                    // cdSearchJPanel.codeSearchListTablePanel.setHighlightString(textField.getText().toUpperCase());
                    // cdSearchJPanel.codeSearchListTablePanel.query(textField.getText().toUpperCase(), null, "");
                    // fix for jump to 2nd row in codeSearchListTablePanel
                    cdSearchJPanel.query(textField.getText().toUpperCase(), screen.getCode());
                    cdSearchJPanel.getCurrSelectedTab().renderer.setInitSet(false);
                    // cdSearchJPanel.setVisible(true);
                }
            }
        });

        textField.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) {
                cdSearchJPanel.getCurrSelectedTab().setTableInfocus(false);
                setSelectedItem();
                textField.selectAll();
                textField.setBackground(ResManager.getColor("CodeSearch.ComboxBGColor"));
            }

            public void focusLost(FocusEvent e) {

                if (!cdSearchJPanel.getCurrSelectedTab().getTableInfocus()) {
                    setSelectedItem();
                    textField.select(-1, -1);
                    textField.setBackground(Color.WHITE);
                }
            }
        });

        comboBoxEditor.addActionListener(new ActionListener() {
            int index_pos = 0;

            public void actionPerformed(ActionEvent e) {
                String tempStockCode = textField.getText().trim();
                if (!indexAndStockNameList.contains(tempStockCode)) {
                    for (int i = 0; i < sflInfoList.size(); i++) {
                        SingleFutureListInfo info = (SingleFutureListInfo) sflInfoList.get(i);
                        if (com.etnet.ui.formatter.Util.isPositiveInt(tempStockCode)
                                && tempStockCode.equals(info.getStockCode())) {
                            code = info.getCode();
                            indexComboBox.setSelectedIndex(i);
                            outterPanel.changeCode();
                            return;
                        }
                    }
                    cdSearchJPanel.getCurrSelectedTab().changeDefaultCode();
                    setCodeSearchVisible(false);
                    setSelectedItem();
                } else {
                    if (!indexComboBox.isPopupVisible()) {
                        if (index_pos < enterLoopList.size() - 1) {
                            index_pos++;
                        } else {
                            index_pos = 0;
                        }
                        try {
                            SingleFutureListInfo info = (SingleFutureListInfo) sflInfoList.get(enterLoopList
                                    .get(index_pos));
                            code = info.getCode();
                            indexComboBox.setSelectedIndex(enterLoopList.get(index_pos));
                            outterPanel.changeCode();

                        } catch (ArrayIndexOutOfBoundsException ex) {
                        }
                    }
                }
            }
        });

        this.future_Chart_linkage.addMouseListener(new HandCursorLabelMouseListener(true) {
            @Override
            public void mouseClicked(MouseEvent e) {
                linkto_T_Chart();
            }

            public void mouseEntered(MouseEvent e) {
                Object source = e.getSource();
                JLabel lb = (JLabel) source;
                lb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        });

        this.initLayout();
    }

    public void linkto_T_Chart() {
        FutureUtilities.linktoChart(this.code);
    }

    public void setMutiSessionCode(String mutiSessionCode) {
        this.mutiSessionCode = mutiSessionCode;
    }

    String posViewTarget;

    public void dataInit() {
        if (!dataInitDone) {

            // Thread t = new Thread(new Runnable() {
            // public void run() {
            dataInitDone = true;
            initComboxList();
            generateEnterLoopList(0);
            for (int i = 0; i < indexAndStockNameList.size(); i++) {
                String name = indexAndStockNameList.get(i);
                String codeName = indexAndStockCodeList.get(i);
                // if (name.indexOf(code) != -1) {
                if (codeName != null && codeName.equalsIgnoreCase(mutiSessionCode)) {
                    textField.setText(name);
                    textField.selectAll();
                    indexComboBox.setSelectedIndex(i);
                }
            }
            // }
            // });
            // t.start();
        }
    }

    private void initComboxList() {
        // Added by Rocky;
        boolean indexRight = true;
        boolean stockRight = true;
        String screenID = DataLoadScreen.DualFuturesQuote_ScreenList;
        Util
                .makeScreenList(indexAndStockNameList, indexAndStockCodeList, screenID, indexRight, stockRight,
                                sflInfoList);
        if (dateModel == null) {
            dateModel = new DefaultComboBoxModel(indexAndStockNameList);
            indexComboBox.setModel(dateModel);
        }

        // ending of addition by Rocky

        // PY search configuration
        cdSearchJPanel.getCurrSelectedTab().setFutureList(sflInfoList);

        if (!dataInitDone)
            return;
        if (indexAndStockCodeList.size() > 0 && indexAndStockCodeList.contains("HSI")) {
            for (int i = 0; i < indexAndStockCodeList.size(); i++) {
                if (indexAndStockCodeList.get(i).equals("HSI")) {
                    indexComboBox.setSelectedIndex(i);
                    break;
                }
            }
        } else if (indexComboBox.getItemCount() > 0) {
            indexComboBox.setSelectedIndex(0);
        }
        // }
        // });

    }

    public void generateEnterLoopList(int startIdx) {
        // Create enterloop list
        int locatedIndex = -1;
        enterLoopList.clear();

        for (int i = startIdx; i < enterLoopTargetList.length; i++) {
            locatedIndex = locateIndexPosition(enterLoopTargetList[i]);
            if (locatedIndex != -1) {
                enterLoopList.add(locatedIndex);
            }
        }

        for (int i = 0; i < startIdx; i++) {
            locatedIndex = locateIndexPosition(enterLoopTargetList[i]);
            if (locatedIndex != -1) {
                enterLoopList.add(locatedIndex);
            }
        }

    }

    public int locateIndexPosition(String searchTxt) {
        int rtn = -1;
        String idxStr;
        for (int i = 0; i < indexAndStockCodeList.size(); i++) {
            idxStr = indexAndStockCodeList.get(i);

            if (searchTxt.equalsIgnoreCase(idxStr)) {
                rtn = i;
                break;
            }

        }
        return rtn;
    }

    public boolean isActive() {
        return false;
    }

    public void setActive(boolean isActive) {
        ;
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        ;
    }

    public static void main(String[] args) {
        Util.testPanel(new TopPanel(null), 890, 38);
    }

    Color whiteColor;

    public void setColor() {
        Color bgColor = ResManager.getColor("FuturesScreen.Title_Bar_BG");
        // whiteColor = ResManager.getColor("FuturesScreen.Title_Text");
        whiteColor = ResManager.getColor("OptionsScreen.TextColor");
        this.setBackground(bgColor);
        Color comboxColor = ResManager.getColor("FururesScreen.ComboxColor");
        if (cdSearchJPanel != null)
            cdSearchJPanel.setColor();
        this.tipLabel.setImage(ResManager.getIcon("FutureIconTip"));
        // indexComboBox.setForeground(whiteColor);
        // indexComboBox.setBackground(comboxColor);
    }

    public void setFont() {
        Font pinYinSrhFont = ResManager.getFont("PinYinSrhFont");
        Font wordFont = ResManager.getFont("FuturesScreen.wordFont");
        indexComboBox.setBaseFont(pinYinSrhFont);
        textField.setFont(pinYinSrhFont);
    }

    private void setIcon() {
        this.showChartLinkage();

        if (ResManager.getLanguage() == ResManager.TC) {
            this.future_Chart_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T_CHART_TC));
            if (FutureUtilities.isFutureT1Code(code)) {
                this.future_Chart_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T1_CHART_TC));
            }
        } else if (ResManager.getLanguage() == ResManager.SC) {
            this.future_Chart_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T_CHART_SC));
            if (FutureUtilities.isFutureT1Code(code)) {
                this.future_Chart_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T1_CHART_SC));
            }
        } else {
            this.future_Chart_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T_CHART_EN));
            if (FutureUtilities.isFutureT1Code(code)) {
                this.future_Chart_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T1_CHART_EN));
            }
        }
    }

    public void showChartLinkage() {
        boolean bShow_t_chart = FutureUtilities.isFutureIndexCodeInChartScreenList(this.code);
        future_Chart_linkage.setVisible(bShow_t_chart);
        this.changeLayout();
    }

    private void changeLayout() {
        if (!future_Chart_linkage.isVisible()) {
            this.tableLayout.setColumn(4, 0);
            this.tableLayout.setColumn(5, 0);
        } else {
            this.tableLayout.setColumn(4, 10 / width);
            this.tableLayout.setColumn(5, 90 / width);
        }
    }

    public void setText() {
        this.initComboxList();
        this.setIcon();
        tipLabel.setToolTipText(ResManager.getText("FutureQuoteScreen.FutureTip"));
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public boolean isDataInitDone() {
        return dataInitDone;
    }

    public void setDataInitDone(boolean dataInitDone) {
        this.dataInitDone = dataInitDone;
    }

    public void setPosViewTarget(String posViewTarget) {
        this.posViewTarget = posViewTarget;
    }

    public IQComboBox getIndexComboBox() {
        return indexComboBox;
    }

    public void setIndexComboBox(IQComboBox indexComboBox) {
        this.indexComboBox = indexComboBox;
    }

    private static RootPaneContainer getTopContainer(Component comp) {
        Container parent = comp.getParent();
        while (!(parent instanceof Window || parent instanceof Applet) && (parent != null)) {
            parent = parent.getParent();
        }
        return (RootPaneContainer) parent;
    }

    public void setCodeSearchVisible(boolean setVisible) {
        cdSearchJPanel.setVisible(setVisible);
    }

    public static boolean isNum(String value) {
        boolean result = false;
        if (value != null) {
            result = value.matches("[0-9]+");
        }
        return result;
    }

    public JTextField getTextField() {
        return textField;
    }

    public void setSelectedItem() {
        for (int i = 0; i < indexAndStockNameList.size(); i++) {
            String name = indexAndStockNameList.get(i);
            String codeName = indexAndStockCodeList.get(i);
            // if (name.indexOf(code) != -1) {
            if (codeName != null && codeName.equalsIgnoreCase(code)) {
                textField.setText(name);
                textField.selectAll();
                indexComboBox.setSelectedIndex(i);
            }
        }
    }

    class DownAction extends AbstractAction {
        public void actionPerformed(ActionEvent e) {
            JComboBox comboBox = (JComboBox) e.getSource();
            ComboBoxEditor editor = comboBox.getEditor();
            JTextField text = (JTextField) editor.getEditorComponent();
            if ("".equals(text.getText().trim()) || indexAndStockNameList.contains(text.getText().trim())) {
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
        cdSearchJPanel.destory();
        this.removeAll();
    }
}
