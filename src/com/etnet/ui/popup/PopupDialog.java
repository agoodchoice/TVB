package com.etnet.ui.popup;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.border.BevelBorder;
import javax.swing.border.Border;

import com.etnet.actions.PerformanceController;
import com.etnet.actions.bean.KeyboardStruct;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.singlequote.InlineWarrantPopup;
import com.etnet.ui.util.KeyIgnorDocument;

/**
 * @classname : PopupDialog.java
 * @author : chris
 * @version :
 * @data : 2010-10-29
 * @data : 2013-3-28 Modified by Rocky to add *0 to logout and show Used ID
 */
public class PopupDialog extends JDialog {
	static double autoResizeRatio=IQController.monitorRatio;
//	static double autoResizeRatio = IQController.embedIQRatio;

    // public final static int WIDTH = 235;
    public final static int WIDTH = 440;
    // public final static int HEIGHT = 285;
    public final static int HEIGHT = 294;

    private PopupDialog popupDialog;

    private JPanel mainPanel;

    private JPanel leftPanel;
    private JPanel centerPanel;
    private JPanel inputPanel;
    private JPanel listPanel;
    private JPanel footerPanel;
    private JTextField inputJtf;
    private JList dataList;
    private JLabel infoJlUp;
    private JLabel infoJlDown;
    private PopupListModel listModel;
    private PopupListRender listRenderer; // PopupInfoListRender

    private JPanel rightPanel;
    // private JPanel titlePanel;
    private JLabel titleLabel;
    private JLabel issueLabel;
    private PopupInfoListModel infoListModel;
    private PopupInfoListRender infoListRender;
    private JList infoList;

    private Container owner;

    boolean inThePopup = false;

    // static ImageIcon icon = ResManager.getIcon(StaticConst.ICON_POPUP_FOOTER);

    private static Map<Container, PopupDialog> popupMap = new HashMap<Container, PopupDialog>();

    private boolean isSubMenu = false;

    private static long activeTimestamp = 0;
    private static long closeTimestamp = 0;
    private static final long TIME_GAP = 1000;

    public void setVisible(boolean aFlag) {
    	InlineWarrantPopup.getInstance().setVisible(false);
    	super.setVisible(aFlag);
    }
    
    public PopupDialog(Frame owner) {
        super(owner, ResManager.getText("Popup.Directory", ResManager.getLanguage()), true);
        this.owner = owner;
        init();
    }

    public static PopupDialog createInstance(Container owner, JPanel focusPanel) {
        PopupDialog popupDialog = null;
        if (owner == null) {
            JFrame frame = new JFrame();
            popupDialog = new PopupDialog(frame);
        } else if (popupMap.get(owner) != null) {
            return popupMap.get(owner);

        } else {
            if (owner instanceof Frame) {
                popupDialog = new PopupDialog((Frame) owner);
                popupMap.put(owner, popupDialog);
            } else {
                JFrame frame = new JFrame();
                popupDialog = new PopupDialog(frame);
                popupMap.put(owner, popupDialog);
            }
        }
        return popupDialog;
    }

    private void setOwnerer(Container ownerer) {
        owner = ownerer;
    }

    public void init() {
        initData();
        initUI();
    }

    public void initData() {
        listModel = new PopupListModel(this);
        listRenderer = new PopupListRender(this);
    }

    public void initUI() {
        this.setSize(new Dimension((int)(WIDTH*autoResizeRatio), (int)(HEIGHT*autoResizeRatio)));
        this.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        // this.setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);
        this.setResizable(false);
        this.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {

                PopupDialog.this.inActive();
            }
        });
        this.addWindowListener(new WindowListener() {
            public void windowDeactivated(WindowEvent e) {
                long currentTimestamp = System.currentTimeMillis();
                closeTimestamp = currentTimestamp;
                if (currentTimestamp - activeTimestamp > TIME_GAP) {
                    PopupDialog.this.inActive();
                }
            }

            public void windowActivated(WindowEvent arg0) {
                boolean isFocus = inputJtf.requestFocusInWindow();
                if (!isFocus || !inputJtf.isFocusable()) {
                    inputJtf.requestFocus();
                }
            }

            public void windowClosed(WindowEvent arg0) {
            }

            public void windowClosing(WindowEvent arg0) {
            }

            public void windowDeiconified(WindowEvent arg0) {
            }

            public void windowIconified(WindowEvent arg0) {
            }

            public void windowOpened(WindowEvent arg0) {
            }
        });
        mainPanel = new JPanel();

        if (autoResizeRatio > 1){
        	this.setLayout(new FlowLayout(SwingConstants.CENTER, (int)(4*autoResizeRatio), (int)(6*autoResizeRatio)));        	
        }else{
        	this.setLayout(new FlowLayout(SwingConstants.CENTER, 3, 3));
        }
             
        this.add(mainPanel, BorderLayout.CENTER);
        if(autoResizeRatio>1){
        	mainPanel.setPreferredSize(new Dimension((int)((WIDTH - 14)*autoResizeRatio), (int)((HEIGHT - 35)*autoResizeRatio)));        	
        }else{
        	mainPanel.setPreferredSize(new Dimension((int)((WIDTH - 15)), (int)((HEIGHT - 40))));
        }
        mainPanel.setLayout(new FlowLayout(SwingConstants.LEADING, 0, 0));
        mainPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        // this.setLayout(new BorderLayout());

        /** init left panel */
        leftPanel = new JPanel();
        // leftPanel.setPreferredSize(new Dimension(WIDTH / 2 - 3, HEIGHT - 10));
        mainPanel.add(leftPanel);
        leftPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.BLACK));
        leftPanel.setLayout(new BorderLayout());
        centerPanel = new JPanel();
        inputPanel = new JPanel();
        inputPanel.setLayout(new FlowLayout());

        setBorderForInput();
        inputJtf = new IQTextField();
        inputJtf.setBorder(BorderFactory.createBevelBorder(BevelBorder.LOWERED));
        if (autoResizeRatio>1){
        	inputJtf.setPreferredSize(new Dimension((int)((WIDTH / 2 - 37)*autoResizeRatio), (int)(27*autoResizeRatio)));        	
        }else{
        	inputJtf.setPreferredSize(new Dimension((int)((WIDTH / 2 - 37)*autoResizeRatio), (int)(20*autoResizeRatio)));  
        }
        inputPanel.add(inputJtf);
        inputJtf.setDocument((new KeyIgnorDocument(ResManager.getIgnorKeys(IQClient.CHART_ID))));

        listPanel = new JPanel();
        listPanel.setLayout(new FlowLayout());

        dataList = new JList();
        dataList.setCellRenderer(listRenderer);
        dataList.setModel(listModel);
        dataList.setPreferredSize(new Dimension((int)((WIDTH / 2 - 37)*autoResizeRatio), (int)(185*autoResizeRatio)));

        listPanel.add(dataList);

        // centerPanel.setPreferredSize(new Dimension(220, 240));

        leftPanel.add(centerPanel, BorderLayout.CENTER);

        infoJlUp = new JLabel();
        infoJlUp.setText(ResManager.getText("Popup.FooterUp", ResManager.getLanguage()));
        infoJlUp.setHorizontalAlignment(SwingConstants.CENTER);

        infoJlDown = new JLabel();
        infoJlDown.setText(ResManager.getText("Popup.FooterDown", ResManager.getLanguage()));
        infoJlDown.setHorizontalAlignment(SwingConstants.CENTER);

        footerPanel = new JPanel();
        footerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 3));
        // footerPanel.add(infoJlUp);
        footerPanel.add(infoJlDown);
        if (autoResizeRatio>1){
        	footerPanel.setPreferredSize(new Dimension((int)((WIDTH / 2 - 37)*autoResizeRatio), (int)(35*autoResizeRatio)));        	
        }else{
        	footerPanel.setPreferredSize(new Dimension((int)((WIDTH / 2 - 37)*autoResizeRatio), (int)(25*autoResizeRatio))); 
        }
        
        footerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.BLACK));

        leftPanel.add(footerPanel, BorderLayout.SOUTH);

        centerPanel.setLayout(new BorderLayout());
        centerPanel.add(inputPanel, BorderLayout.NORTH);
        centerPanel.add(listPanel, BorderLayout.CENTER);

        /** init right panel */
        rightPanel = new JPanel();
        // rightPanel.setPreferredSize(new Dimension(WIDTH / 2 - 3, HEIGHT - 10));
        mainPanel.add(rightPanel);
        // rightPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 1, Color.BLACK));
        rightPanel.setLayout(new BorderLayout());
        titleLabel = new JLabel();
        issueLabel = new JLabel();
        // JScrollPane jsp = new JScrollPane();
        // jsp.setBorder(null);
        infoList = new JList();
        titleLabel.setPreferredSize(new Dimension((int)((WIDTH / 2 - 7)*autoResizeRatio), (int)(28*autoResizeRatio)));
        issueLabel.setPreferredSize(new Dimension((int)((WIDTH / 2 - 7)*autoResizeRatio), (int)(18*autoResizeRatio)));
        infoList.setPreferredSize(new Dimension((int)((WIDTH / 2 - 7)*autoResizeRatio), (int)(200*autoResizeRatio)));
        rightPanel.add(titleLabel, BorderLayout.NORTH);
        rightPanel.add(issueLabel, BorderLayout.CENTER);
        rightPanel.add(infoList, BorderLayout.SOUTH);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(0, 8, 5, 8));
        infoListModel = new PopupInfoListModel();
        infoListRender = new PopupInfoListRender();
        infoList.setModel(infoListModel);
        infoList.setCellRenderer(infoListRender);
        // jsp.getViewport().add(infoList);
        // jsp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        setFont();
        setColor();

        inputJtf.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_MULTIPLY) {

                    PopupDialog.this.inActive();
                    IQController.getInstance().setFocus();// Added by Rocky
                }
            }

            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_MULTIPLY || e.getKeyCode() == KeyEvent.VK_ADD
                        || e.getKeyCode() == KeyEvent.VK_SUBTRACT || e.getKeyCode() == KeyEvent.VK_DIVIDE) {
                    // inputJtf.selectAll();
                    return;
                }
                String numInInputJtf = inputJtf.getText();
                Pattern pattern = Pattern.compile("[0-9]+");
                Matcher matcher = pattern.matcher(numInInputJtf);
                if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    int index;
                    if (dataList.getSelectedIndex() >= dataList.getModel().getSize() - 1) {
                        index = dataList.getModel().getSize() - 1;
                    } else {
                        index = dataList.getSelectedIndex() + 1;
                    }
                    dataList.setSelectedIndex(index);
                    setRightPanelInfoByListSelected(index);
                } else if (e.getKeyCode() == KeyEvent.VK_UP) {
                    int index;
                    if (dataList.getSelectedIndex() <= 0) {
                        index = 0;
                    } else {
                        index = dataList.getSelectedIndex() - 1;
                    }
                    dataList.setSelectedIndex(index);
                    setRightPanelInfoByListSelected(index);
                } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    final String key = ((KeyboardStruct) dataList.getSelectedValue()).getKey();
                    if (key.length() >= 2) {
                        PopupDialog.this.inActive();
                        if (listRenderer.checkIfHaveAccessRightForStarMenu(key)) {
                            PerformanceController.actionChanged(key);
                        }
                        SwingUtilities.invokeLater(new Runnable() {
                            public void run() {
                                IQController.getInstance().setFocus();// Added by Rocky
                            }
                        });
                    } else {
                        if (listModel.fireDataChanged(key)) {
                            dataList.setSelectedIndex(0);
                            inputJtf.setText(key.substring(0, 1));
                            setRightPanelInfoByListSelected(0);
                            isSubMenu = true;
                            displaySubInfo();
                        } else {
                            inputJtf.selectAll();
                        }
                    }
                } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    PopupDialog.this.inActive();
                    IQController.getInstance().setFocus();
                } else if (numInInputJtf.equals("") && (e.getKeyCode() != KeyEvent.VK_NUMPAD8)
                        && (e.getKeyCode() != KeyEvent.VK_8) && (e.getKeyCode() != KeyEvent.VK_SHIFT)) {
                    displayDefault();
                    dataList.setSelectedIndex(0);

                    setRightPanelInfoByListSelected(0);

                    // System.err.println("aaaa");

                } else if (matcher.matches()) {// input
                    if (listModel.fireDataChanged(numInInputJtf)) {
                        isSubMenu = true;
                        displaySubInfo();
                        dataList.setSelectedIndex(0);
                        // System.err.println("bbbb");
                        setRightPanelInfoByListSelected(0);
                    } else {
                        inputJtf.selectAll();
                    }
                } else {
                    inputJtf.selectAll();
                }
            }

        });

        dataList.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                String key = ((KeyboardStruct) dataList.getSelectedValue()).getKey();
                inputJtf.setText(key);
                inputJtf.requestFocusInWindow();
            }
        });
    }

    private void displaySubInfo() {
        if (isSubMenu) {
            infoJlUp.setText("                                              ");
        } else {
            infoJlUp.setText(ResManager.getText("Popup.FooterUp"));
        }
    }

    private void setBorderForInput() {
        Border border_01 = BorderFactory.createMatteBorder(0, 0, 1, 0, Color.WHITE);
        Border border_02 = BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(163, 163, 163));
        Border border_03 = BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(213, 211, 215));
        Border compoundBorder = BorderFactory.createCompoundBorder(border_02, border_01);
        inputPanel.setBorder(BorderFactory.createCompoundBorder(border_03, compoundBorder));
    }

    private void setRightPanelInfoByListSelected(int index) {
        KeyboardStruct struct;
        if (listModel.getElementAt(index) != null) {
            struct = (KeyboardStruct) listModel.getElementAt(index);
            String key = struct.getKey();

            // System.err.println("struct=" + struct);

            setRightPanelInfo(key);
        }
    }

    public void active(String keybordKey) {
        long currTimestamp = System.currentTimeMillis();
        if (currTimestamp - closeTimestamp < this.TIME_GAP) {
            return;
        }
        issueLabel.setText(ResManager.getText("Popup.KeyInstruction"));

        if (keybordKey.equals(StaticConst.SCREEN_TYPE_DEFAULT)) {
            keybordKey = "1";
        }
        setRightPanelInfo(keybordKey);
        inputJtf.setText("");
        displayDefault();
        int parent = Integer.parseInt(keybordKey.substring(0, 1));
        dataList.setSelectedIndex(parent - 1);
        this.setTitle(ResManager.getText("Popup.Directory"));
        infoJlUp.setText(ResManager.getText("Popup.FooterUp"));
        infoJlDown.setText(ResManager.getText("Popup.FooterDown"));
        setFont();
        setColor();
        activeTimestamp = System.currentTimeMillis();
        this.setVisible(true);
        // this.requestFocusInWindow();
        boolean isFocus = inputJtf.requestFocusInWindow();
        if (!isFocus || !inputJtf.isFocusable()) {
            inputJtf.requestFocus();
        }
        InlineWarrantPopup.getInstance().setVisible(false);
    }

    public void inActive() {
        inputJtf.setText("");
        this.setVisible(false);
    }

    private void displayDefault() {
        isSubMenu = false;
        displaySubInfo();
        listModel.fireDefaultData();
    }

    private void setRightPanelInfo(String keybordKey) {
        setTitleInfo(keybordKey);
        setInfoList(keybordKey);
    }

    private void setTitleInfo(String keybordKey) {
        KeyboardStruct struct = ResManager.getKeyboardStruct(keybordKey);
        String title = "";
        if (struct != null) {
            switch (ResManager.getLanguage()) {
            case ResManager.TC:
                title = struct.getNameTc();
                break;
            case ResManager.SC:
                title = struct.getNameSc();
                break;
            case ResManager.ENG:
                title = struct.getNameEn();
                break;
            default:
                break;
            }
        }
        titleLabel.setText(title);

        // System.err.println(" keybordKey=" + keybordKey +"\t title=" + title);

    }

    private void setInfoList(String keybordKey) {
        List<PopupInfoStruct> listTotle = ResManager.getScreenPopupInfo(keybordKey);

        infoListModel.fireDataChanged(listTotle);

        boolean isEmpty = true;
        if (listTotle != null && listTotle.size() != 0) {
            for (int i = 0; i < listTotle.size(); i++) {

                PopupInfoStruct infoStruct = listTotle.get(i);
                if (!infoStruct.isEmpty()) {
                    isEmpty = false;
                }
            }
        }

        if (isEmpty) {
            issueLabel.setText("");

        } else {
            issueLabel.setText(ResManager.getText("Popup.KeyInstruction"));
        }

    }

    public JTextField getTextField() {
        return this.inputJtf;
    }

    public void setText() {
        this.setTitle(ResManager.getText("Popup.Directory"));
        // infoJlUp.setText(ResManager.getText("Popup.FooterUp"));
        displaySubInfo();
        infoJlDown.setText(ResManager.getText("Popup.FooterDown"));
    }

    Font footerFont;
    Font titleFont;
    Font issueFont;

    public void setFont() {
        footerFont = ResManager.getFont("StarMenu.footerTextFont",autoResizeRatio);
        titleFont = ResManager.getFont("StarMenu.titleFont",autoResizeRatio);
        issueFont = ResManager.getFont("StarMenu.issueFont",autoResizeRatio);

        listRenderer.setFont();
        infoListRender.setFont();
        // dataList.setFont(listTextFont);
        infoJlUp.setFont(footerFont);
        infoJlDown.setFont(footerFont);
        titleLabel.setFont(titleFont);
        issueLabel.setFont(issueFont);
        // fix input Text do not enlarge font size for 4K
        inputJtf.setFont(issueFont);

    }

    Color dialogBgColor = ResManager.getColor("StarMenu.dialogBgColor");
    Color inputPanBgColor = ResManager.getColor("StarMenu.inputPanBgColor");
    Color footerBgColor = ResManager.getColor("StarMenu.footerBgColor");
    Color issueColor = ResManager.getColor("StarMenu.issueColor");

    public void setColor() {
        dialogBgColor = ResManager.getColor("StarMenu.dialogBgColor");
        inputPanBgColor = ResManager.getColor("StarMenu.inputPanBgColor");
        footerBgColor = ResManager.getColor("StarMenu.footerBgColor");
        issueColor = ResManager.getColor("StarMenu.issueColor");

        centerPanel.setBackground(dialogBgColor);
        inputPanel.setBackground(inputPanBgColor);
        setBorderForInput();
        listPanel.setBackground(dialogBgColor);
        dataList.setBackground(dialogBgColor);
        infoList.setBackground(dialogBgColor);
        footerPanel.setBackground(footerBgColor);
        issueLabel.setForeground(issueColor);
    }

    public static void main(String[] args) {
        PopupDialog popupDialog = createInstance(null, null);
        popupDialog.active("");
    }
}
