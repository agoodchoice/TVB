package com.etnet.ui.miq.medportfolio.defaultscreen;

import info.clearthought.layout.TableLayout;

import java.applet.Applet;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;

import javax.swing.AbstractAction;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLayeredPane;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.RootPaneContainer;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import com.etnet.client.IQClient;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.portfoliostruct.Portfolio;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.cookie.CookieManager;
import com.etnet.ui.monitorlist.CodeSearchJPanel;
import com.etnet.ui.portfolio.defaultscreen.bean.PortfolioDataAccess;
import com.etnet.ui.portfolio.setup.PortfolioSetPanel;
import com.etnet.ui.portfolio.setup.SetupPanel;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.KeyIgnorDocument;

public class MedPortfolioTopPanel extends InnerPanel {

    MedPortfolioPanel outterPanel;
    public CodeSearchJPanel cdSearchJPanel;
    private static JLayeredPane layeredPane;
    private static RootPaneContainer topContainer;

    public MedPortfolioTopPanel(Screen screen, MedPortfolioPanel outterPanel) {
        this.screen = screen;
        this.outterPanel = outterPanel;
        this.setColor();
        this.setFont();
        this.setText();
        createGUI();
    }

    IQTextField stockField = new IQTextField();
    static IQComboBox portfolioComboBox = new IQComboBox();

    public static IQComboBox getPortfolioComboBox() {
        return portfolioComboBox;
    }

    IQLabel changeOrderLabel = new IQLabel();
    IQLabel delLabel = new IQLabel();
    IQLabel moveLabel = new IQLabel();
    IQLabel sepLabelA = new IQLabel();
    IQLabel sepLabelB = new IQLabel();
    IQButton summaryButton = new IQButton();
    IQButton setupButton = new IQButton();

    JPopupMenu menu = new JPopupMenu();
    JMenuItem itemA = new JMenuItem();
    JMenuItem itemB = new JMenuItem();
    JMenuItem itemC = new JMenuItem();
    JMenuItem itemD = new JMenuItem();
    JMenuItem[] itemsArray = { itemA, itemB, itemC, itemD };
    SetupPanel setupPanel;
    public static JDialog dialog;

    private JPopupMenu fontAdjustPopupMenu;
    private ButtonGroup fontAdjustGroup;
    private RadioButtonListener radioBtnListener = new RadioButtonListener();
    private String fontConfigureText;
    private String[] fontConfItems;
    private int adjustFontIndex = -1;
    private int adjustFontSize = -1;

    private JButton zoomNormalJb = new JButton();
    private ImageIcon zoomNormalBtn = ResManager.getIcon(StaticConst.ICON_ZOOM_OUT);

    // private int[] nFontSizeList = { 11, 12, 13, 15, 16 }; // 0 2 4
    private int savedFontSize = -1;

    public void createGUI() {
        // double height = 26;
        double height = 20;
        double width = 600;
        // double[][] size = {
        // { 4 / width, 50 / width, 4 / width, 160 / width, TableLayout.FILL, 60 / width, 3 / width, 4 / width,
        // 40 / width, 0 / width, 4 / width, 3 / width, 78 / width, 50 / width, 4 / width },
        // { 1 / height, TableLayout.FILL, 1 / height } };

        double[][] size = {
        // { 4 / width, 50 / width, 4 / width, 160 / width, 30 / width, 25 / width, 2 / width, 25 / width, 2 /
                // width, 25 / width, TableLayout.FILL, 60 / width, 3 / width, 4 / width,
                // 40 / width, 0 / width, 4 / width, 3 / width, 78 / width, 50 / width, 4 / width },
                // { 1 / height, TableLayout.FILL, 1 / height } };
                { 4 / width, 50 / width, 4 / width, 160 / width, TableLayout.FILL, 60 / width, 3 / width, 4 / width,
                        40 / width, 4 / width, 3 / width, 78 / width, 4 / width, 20 / width, 10 / width, 50 / width,
                        4 / width }, { 1 / height, TableLayout.FILL, 1 / height } };

        this.setLayout(new TableLayout(size));
        this.add(stockField, "1,1");
        this.add(portfolioComboBox, "3,1");
        this.add(changeOrderLabel, "5,1");
        this.add(sepLabelA, "7,1");
        this.add(delLabel, "8,1");
        this.add(sepLabelB, "9,1");
        this.add(moveLabel, "11,1");
        this.add(zoomNormalJb, "13,1");
        this.add(setupButton, "15,1");

        zoomNormalJb.setBounds(675, 29, 25, 22);
        zoomNormalJb.setIcon(zoomNormalBtn);
        zoomNormalJb.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // jbZoomNormalText_actionPerformed();
                // System.err.println("test zoom normal ok");
                JButton fontAdjustBtn = (JButton) e.getSource();
                fontAdjustPopupMenu.show(fontAdjustBtn, 0, fontAdjustBtn.getHeight());
            }
        });

        String[] ignorkey = ResManager.getIgnorKeys(IQClient.PORTFOLIO_ID);
        stockField.setDocument(new KeyIgnorDocument(ignorkey));
        InputMap inputMap = stockField.getInputMap(WHEN_FOCUSED);
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "null");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "null");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "null");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "null");

        changeOrderLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        delLabel.setHorizontalAlignment(SwingConstants.CENTER);
        moveLabel.setHorizontalAlignment(SwingConstants.LEFT);
        sepLabelA.setHorizontalAlignment(SwingConstants.RIGHT);
        sepLabelB.setHorizontalAlignment(SwingConstants.LEFT);

        // this.setBorder(Util.createTitleBarBorder());
        fontAdjustPopupMenu = new JPopupMenu();
        fontAdjustPopupMenu.setOpaque(true);

        fontAdjustGroup = new ButtonGroup();
        /* font setting configure */
        fontConfItems = fontConfigureText.split(",");
        JRadioButtonMenuItem item = null;
        readCookie_Fontsize();

        for (int i = 0; i < fontConfItems.length; i++) {
            item = new JRadioButtonMenuItem();
            // item.setText("item "+i);
            item.setText(fontConfItems[i]);
            item.addActionListener(radioBtnListener);

            if (fontConfItems[i].equals(String.valueOf(savedFontSize))) {
                item.setSelected(true);
                adjustFontIndex = i;
                adjustFontSize = savedFontSize;
            } else if (savedFontSize == -1 && i == 0) {
                item.setSelected(true);
                adjustFontIndex = 0;
                adjustFontSize = -1;
            }
            fontAdjustGroup.add(item);
            fontAdjustPopupMenu.add(item);
        }

        summaryButton.setMargin(new Insets(0, 0, 0, 0));
        setupButton.setMargin(new Insets(0, 0, 0, 0));

        menu.setOpaque(true);

        {
            menu.add(itemA);
            menu.add(itemB);
            menu.add(itemC);
            menu.add(itemD);

            ActionListener listener = new MenuListener();
            itemA.addActionListener(listener);
            itemB.addActionListener(listener);
            itemC.addActionListener(listener);
            itemD.addActionListener(listener);
        }

        moveLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                menu.show(moveLabel, 0, moveLabel.getHeight());
            }
        });

        portfolioComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    int index = portfolioComboBox.getSelectedIndex();
                    if (portfolioCode != index + 1) {
                        portfolioCode = index + 1;
                        if (isUserAction)
                            outterPanel.changePortfolio(true);
                    }
                }
            }
        });

        changeOrderLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                outterPanel.changeMode();
                outterPanel.getTopPanel().resetOrderLabel();
            }

            public void mouseEntered(MouseEvent e) {
                changeOrderLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            public void mouseExited(MouseEvent e) {
                changeOrderLabel.setCursor(Cursor.getDefaultCursor());
            }
        });

        stockField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                final String stockCode = stockField.getText();
                stockField.setText("");
                outterPanel.addStock(stockCode, portfolioCode);
            }
        });

        delLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                outterPanel.deleteStock();
            }

            public void mouseEntered(MouseEvent e) {
                delLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            public void mouseExited(MouseEvent e) {
                delLabel.setCursor(Cursor.getDefaultCursor());
            }
        });
        setupButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showSetupDialog();
            }
        });

        summaryButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                MiqPortfolioScreen screen = (MiqPortfolioScreen) outterPanel.getScreen();
                screen.changePanel();
            }
        });

    }

    public boolean isUserAction = true;

    public void readCookie_Fontsize() {
        try {
            String cookieFontSize = CookieManager.getValue(StaticConst.COOKIE_MIQ_PORTFOLIO_FONTSIZE);
            if (cookieFontSize != null && !cookieFontSize.equals("")) {
                savedFontSize = Integer.parseInt(cookieFontSize);
            } else {
                savedFontSize = -1;
            }
        } catch (NumberFormatException e) {
            savedFontSize = -1;
        }
        // adjustFontSize = -1;
        // adjustFontIndex = 0;

    }

    public void showSetupDialog() {
        if (setupPanel == null) {
            setupPanel = new SetupPanel(outterPanel);
            dialog = new JDialog(IQClient.PARENT_FRAME, setupStr, true);
            dialog.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
            dialog.setLayout(new TableLayout(Util.FILLSIZE));
            dialog.add(setupPanel, "0,0");
            dialog.setSize(764 + 8, 407 + 30);
            dialog.setResizable(false);
            dialog.setLocation(0, 0);
            dialog.addWindowListener(new WindowAdapter() {
                public void windowClosing(WindowEvent e) {
                    if ((setupPanel.getActivePanel() instanceof PortfolioSetPanel)
                            && !setupPanel.leavePortfolioSetPage()) {
                        return;
                    } else {
                        setupPanel.setActive(false);
                        MedPortfolioTopPanel.dialog.setVisible(false);
                    }
                }
            });
        }
        setupPanel.setPortfolioCode(portfolioCode);
        setupPanel.setActive(true);
        dialog.setVisible(true);
    }

    @SuppressWarnings("deprecation")
    public void setAddable(boolean flag) {
        if (flag) {
            stockField.setBackground(whiteColor);
            stockField.setEnabled(true);
            portfolioComboBox.setEnabled(true);
        } else {
            stockField.setEnabled(false);
            stockField.setBackground(new Color(212, 212, 212));
            portfolioComboBox.setEnabled(false);
        }
    }

    String promptStr;
    String setupStr;

    public void changePortfolio(final int portfolioCode) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                if (portfolioNameList != null && portfolioNameList.size() > 4) {
                    int temp = 0;
                    for (int i = 0; i < itemsArray.length; i++) {
                        if (temp == portfolioCode - 1)
                            temp++;
                        itemsArray[i].setText(moveToStr + portfolioNameList.get(temp));
                        temp++;
                    }
                }
            }
        });
    }

    private int portfolioCode = 1;

    public static void main(String[] args) {
        // Util.testPanel(new MedPortfolioTopPanel(null), 890, 38);
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
        }
    }

    private Vector<String> portfolioNameList;
    String portfolioDefaultName;
    String moveToStr;
    Map<Integer, Portfolio> portForliosMap = new HashMap<Integer, Portfolio>();
    Thread initThread;

    public void dataInit() {
        if (initThread == null) {
            Thread t = new Thread(new Runnable() {
                public void run() {
                    portfolioNameList = new Vector<String>();
                    portForliosMap = outterPanel.getCommandController().getPortForlios(-1);
                    for (int i = 1; i <= 5; i++) {
                        Portfolio portfolio = portForliosMap.get(i);
                        if (portfolio != null && portfolio.getPortName() != null && !portfolio.getPortName().equals("")) {
                            portfolioNameList.add(portfolio.getPortName());
                        } else {
                            portfolioNameList.add(portfolioDefaultName + i);
                        }
                    }
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            DefaultComboBoxModel comboBoxModel = new DefaultComboBoxModel(portfolioNameList);
                            portfolioComboBox.setModel(comboBoxModel);
                            isUserAction = false;
                            portfolioComboBox.setSelectedIndex(portfolioCode - 1);
                            isUserAction = true;
                            outterPanel.changePortfolio(false);
                            // dataInitDone = true;
                            initThread = null;
                        }
                    });
                }
            });
            initThread = t;
            t.start();
        }
    }

    public int getPortfolioCode() {
        return portfolioCode;
    }

    public void setPortfolioCode(int portfolioCode) {
        if (this.portfolioCode != portfolioCode) {
            this.portfolioComboBox.setSelectedIndex(portfolioCode - 1);
            this.portfolioCode = portfolioCode;
        } else {
            outterPanel.changePortfolio(false);
        }
    }

    public void setComboBox(int portfolioCode) {
        if (this.portfolioCode == portfolioCode)
            this.portfolioComboBox.setSelectedIndex(portfolioCode - 1);
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        ;
    }

    public Map<Integer, Portfolio> getPortForliosMap() {
        return portForliosMap;
    }

    public void setPortForliosMap(Map<Integer, Portfolio> portForliosMap) {
        this.portForliosMap = portForliosMap;
    }

    public int getAdjustFontIndex() {
        return adjustFontIndex;
    }

    class MenuListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            Object obj = e.getSource();
            if (obj == itemA) {
                moveStocks(1);
            } else if (obj == itemB) {
                moveStocks(2);
            } else if (obj == itemC) {
                moveStocks(3);
            } else if (obj == itemD) {
                moveStocks(4);
            }
        }
    }

    public void moveStocks(int newPortCode) {
        if (newPortCode >= portfolioCode) {
            newPortCode = newPortCode + 1;
        }
        outterPanel.moveStocks(portfolioCode, newPortCode);
    }

    public Vector<String> getPortfolioNameList() {
        return portfolioNameList;
    }

    public void setPortfolioNameList(Vector<String> portfolioNameList) {
        this.portfolioNameList = portfolioNameList;
    }

    public SetupPanel getSetupPanel() {
        return setupPanel;
    }

    public void setSetupPanel(SetupPanel setupPanel) {
        this.setupPanel = setupPanel;
    }

    Color whiteColor;
    Color bgColor;
    Color disabelColor;

    public void setColor() {
        ResManager.getInstance();
        bgColor = ResManager.getColor("Title_Bar_BG");
        whiteColor = ResManager.getColor("Title_Text");
        Color blackColor = ResManager.getColor("Text");
        Color buttonColor = ResManager.getColor("ButtonColor");
        disabelColor = ResManager.getColor("PortfolioScreen.defaultScreen.disableColor");

        Color textFieldFgColor = ResManager.getColor("PortfolioScreen.TextFieldFgColor");
        Color buttonFgColor = ResManager.getColor("PortfolioScreen.ButtonFgColor");

        this.setBackground(bgColor);
        stockField.setBackground(whiteColor);

        moveLabel.setBackground(bgColor);
        summaryButton.setBackground(buttonColor);
        setupButton.setBackground(buttonColor);

        stockField.setForeground(textFieldFgColor);
        changeOrderLabel.setForeground(whiteColor);
        delLabel.setForeground(whiteColor);
        moveLabel.setForeground(whiteColor);
        sepLabelA.setForeground(whiteColor);
        sepLabelB.setForeground(whiteColor);
        summaryButton.setForeground(buttonFgColor);
        setupButton.setForeground(buttonFgColor);
        menu.setBackground(bgColor);

        itemA.setBackground(bgColor);
        itemB.setBackground(bgColor);
        itemC.setBackground(bgColor);
        itemD.setBackground(bgColor);

        itemA.setForeground(whiteColor);
        itemB.setForeground(whiteColor);
        itemC.setForeground(whiteColor);
        itemD.setForeground(whiteColor);

        if (setupPanel != null)
            setupPanel.setColor();
    }

    public void setFont() {

        Font wordFont = ResManager.getFont("MiqPortfolioScreen.TopPanel.WordFont");
        Font smallWordFont = ResManager.getFont("MiqPortfolioScreen.TopPanel.SmallWordFont");
        Font comboBoxFont = ResManager.getFont("MiqPortfolioScreen.TopPanel.ComboBoxFont");
        Font headerNormalFont = ResManager.getFont("MiqHeaderPanel.NormalTextFont");
        Font pinYinSrhFont = ResManager.getFont("MedPinYinSrhFont");
        stockField.setBaseFont(pinYinSrhFont);
        portfolioComboBox.setBaseFont(comboBoxFont);
        // changeOrderLabel.setBaseFont(wordFont);
        // delLabel.setBaseFont(wordFont);
        // moveLabel.setBaseFont(wordFont);
        changeOrderLabel.setBaseFont(headerNormalFont);
        delLabel.setBaseFont(headerNormalFont);
        moveLabel.setBaseFont(headerNormalFont);
        sepLabelA.setBaseFont(ResManager.getFont("PortfolioScreen.titleBarEnText"));
        sepLabelB.setBaseFont(ResManager.getFont("PortfolioScreen.titleBarEnText"));
        summaryButton.setBaseFont(smallWordFont);
        setupButton.setBaseFont(smallWordFont);

        itemA.setFont(comboBoxFont);
        itemB.setFont(comboBoxFont);
        itemC.setFont(comboBoxFont);
        itemD.setFont(comboBoxFont);
        if (setupPanel != null)
            setupPanel.setFont();
    }

    String changeOrderStr;
    String userOrderStr;

    public void setText() {
        changeOrderStr = ResManager.getText("PortfolioScreen.CHANGEORDER");
        userOrderStr = ResManager.getText("PortfolioScreen.USERORDER");
        changeOrderLabel.setText(changeOrderStr);
        delLabel.setText(ResManager.getText("PortfolioScreen.del"));
        moveLabel.setText(ResManager.getText("PortfolioScreen.move"));
        sepLabelA.setText("|");
        sepLabelB.setText("|");
        summaryButton.setText(ResManager.getText("PortfolioScreen.summary"));
        setupButton.setText(ResManager.getText("PortfolioScreen.setup"));

        setupStr = ResManager.getText("PortfolioScreen.setup1");
        portfolioDefaultName = ResManager.getText("PortfolioScreen.portfolioDefaultName");
        moveToStr = ResManager.getText("PortfolioScreen.moveTo") + " ";

        fontConfigureText = ResManager.getText("MiqPortfolioScreen.screenFontAdjustText");

        if (fontAdjustPopupMenu != null) {
            fontConfItems = fontConfigureText.split(",");
            JRadioButtonMenuItem item;
            // System.out.println("size=" + fontAdjustPopupMenu.getComponentCount());
            for (int i = 0; i < fontAdjustPopupMenu.getComponentCount(); i++) {
                item = (JRadioButtonMenuItem) fontAdjustPopupMenu.getComponent(i);
                item.setText(fontConfItems[i]);
            }
        }
        if (dialog != null)
            dialog.setTitle(setupStr);

        promptStr = ResManager.getText("PortfolioScreen.prompt");
        if (setupPanel != null)
            setupPanel.setText();
    }

    public void resetOrderLabel() {
        if (outterPanel.getTablePanel().getDataAccess().getDataMode() == PortfolioDataAccess.SHOW_ORDER_MODE) {
            changeOrderLabel.setText(userOrderStr);
        } else {
            changeOrderLabel.setText(changeOrderStr);
        }
    }

    public IQTextField getStockField() {
        return stockField;
    }

    public void setStockField(IQTextField stockField) {
        this.stockField = stockField;
    }

    private static RootPaneContainer getTopContainer(Component comp) {
        Container parent = comp.getParent();
        while (!(parent instanceof Window || parent instanceof Applet) && (parent != null)) {
            parent = parent.getParent();
        }
        return (RootPaneContainer) parent;
    }

    public int getSavedFontSize() {
        return savedFontSize;
    }

    public void setSavedFontSize(int savedFontSize) {
        this.savedFontSize = savedFontSize;
    }

    private static boolean isNum(String value) {
        try {
            Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return false;
        }
        return true;
    }

    public void setCodeSearchVisible(boolean setVisible) {
        cdSearchJPanel.setVisible(setVisible);
    }

    public void controlZoomAction() {
        if (adjustFontSize == -1) {
            outterPanel.getTablePanel().createAutoResizeGUI();
            outterPanel.getTablePanel().setFont();
            outterPanel.getTablePanel().setAutoTableColumnRowLength();
        } else {
            outterPanel.getTablePanel().createFixSizeGUI(); // as it's fixSize already, no need create again
            outterPanel.getTablePanel().setZoomFont(adjustFontSize);
            outterPanel.getTablePanel().setZoomTableColumnRowLength(adjustFontIndex);
            // outterPanel.getTablePanel().setBottomPanelZoomWidth(adjustFontIndex); //for bottom summary panel re-size
        }
    }

    class SpaceAction extends AbstractAction {
        public void actionPerformed(ActionEvent e) {
            JTextField text = (JTextField) e.getSource();
            if (!"".equals(text.getText().trim())) {
                cdSearchJPanel.getCurrSelectedTab().setPageDown();
            }
        }
    }

    class RadioButtonListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            Object obj = e.getSource();
            if (!(obj instanceof JRadioButtonMenuItem)) {
                return;
            }
            String valText = "";
            try {
                valText = ((JRadioButtonMenuItem) obj).getText();
                adjustFontSize = Integer.parseInt(valText);
            } catch (Exception e2) {
                adjustFontSize = -1;
            }

            // System.out.println("filter item in TopPan = " + adjustFontSize);
            CookieManager.setValue(StaticConst.COOKIE_MIQ_PORTFOLIO_FONTSIZE, Integer.toString(adjustFontSize));
            for (int i = 0; i < fontConfItems.length; i++) {
                if (fontConfItems[i].equals(valText)) {
                    adjustFontIndex = i;
                    break;
                }
            }
            controlZoomAction();
            // cookieObj.setBaseWarType(warTypeOptionsVector.indexOf(obj));
            // cookieObj.writeCookie();
        }
    }
}