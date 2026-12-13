package com.etnet.ui.portfolio.defaultscreen;

import info.clearthought.layout.TableLayout;

import java.applet.Applet;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Point;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.AbstractAction;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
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
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.Document;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.portfoliostruct.Portfolio;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQImageLabel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.cookie.CookieManager;
import com.etnet.ui.monitorlist.CodeSearchJPanel;
import com.etnet.ui.portfolio.PortfolioNumComboBoxRenderer;
import com.etnet.ui.portfolio.defaultscreen.PortfolioPanel.UpdateType;
import com.etnet.ui.portfolio.defaultscreen.bean.PortfolioDataAccess;
import com.etnet.ui.portfolio.setup.PortfolioSetPanel;
import com.etnet.ui.portfolio.setup.SetupPanel;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.KeyIgnorDocument;

public class PortfolioTopPanel extends InnerPanel {

    PortfolioPanel outterPanel;

    public PortfolioTopPanel(PortfolioPanel outterPanel) {
        this.outterPanel = outterPanel;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    public PortfolioTopPanel(PortfolioPanel outterPanel, Screen screen) {
        this.outterPanel = outterPanel;
        this.screen = screen;
        this.setColor();
        this.setFont();
        this.setText();
        createGUI();
    }

    IQTextField stockField = new IQTextField();
    IQComboBox portfolioComboBox = new IQComboBox();
    IQLabel changeOrderLabel = new IQLabel();
    IQLabel delLabel = new IQLabel();
    IQLabel moveLabel = new IQLabel();
    IQLabel sepLabelA = new IQLabel();
    IQLabel sepLabelB = new IQLabel();
    IQButton summaryButton = new IQButton();
    IQButton setupButton = new IQButton();

    JPopupMenu menu = new JPopupMenu();
    List<JMenuItem> moveItemsArray = new ArrayList<JMenuItem>();;
    SetupPanel setupPanel;
    public static JDialog dialog;

    private JPopupMenu fontAdjustPopupMenu;
    private ButtonGroup fontAdjustGroup;
    private RadioButtonListener radioBtnListener = new RadioButtonListener();
    private String fontConfigureText;
    private String[] fontConfItems;
    private int adjustFontIndex = -1;
    private int adjustFontSize = -1;
    private static JLayeredPane layeredPane;
    private static RootPaneContainer topContainer;
    public CodeSearchJPanel cdSearchJPanel;

    //private JButton zoomNormalJb = new JButton();
    private IQImageLabel zoomNormalJb = new IQImageLabel();
    private ImageIcon zoomNormalBtn = ResManager.getIcon(StaticConst.ICON_ZOOM_OUT_PRO);
    private boolean fontsFilterFlag = false;
    private String filterStr = "";
    //private JButton exportCSVJb = new JButton();
    private IQImageLabel exportCSVJb = new IQImageLabel();
    private ImageIcon exportCSVBtn = ResManager.getIcon(StaticConst.ICON_EXPORT_CSV);
    double autoResizeRatio=IQController.monitorRatio;

    private int[] nFontSizeList = { 11, 12, 13, 15, 16 }; // 12,15,18,22,24
    private int savedFontSize = -1;

    private int nCurrentSizeID = 2;
    {
        menu.setOpaque(true);
        {
            ActionListener listener = new MenuListener();
            for (int i = 0; i < Util.getPorfolioNum() - 1; i++) {
                JMenuItem moveItem = new JMenuItem();
                this.moveItemsArray.add(moveItem);
                this.menu.add(moveItem);
                moveItem.addActionListener(listener);
            }
        }

    }

    public void createGUI() {
    	
        double height = 38;
        double width = 890;
        // double[][] size = {
        // { 4 / width, 61 / width, 4 / width, 250 / width, 185 / width, 75 / width, 5 / width, 43 / width,
        // 5 / width, 105 / width, 4 / width, 80 / width, 4 / width, 57 / width, 8 / width },
        // { 7 / height, 24 / height, 7 / height } };

        // double[][] size = {
        // { 4 / width, 61 / width, 4 / width, 250 / width, 55 / width, 25 / width, 2 / width, 25 / width, 80 / width,
        // 75 / width, 5 / width, 43 / width,
        // 5 / width, 105 / width, 4 / width, 80 / width, 4 / width, 57 / width, 8 / width },
        // { 7 / height, 24 / height, 7 / height } };

        // double[][] size = {
        // { 4 / width, 61 / width, 4 / width, 250 / width, 30 / width, 25 / width, 2 / width, 25 / width, 2 / width, 25
        // / width, 80 / width, 75 / width, 5 / width, 43 / width,
        // 5 / width, 105 / width, 4 / width, 80 / width, 4 / width, 57 / width, 8 / width },
        // { 7 / height, 24 / height, 7 / height } };

        

        double[][] size = {
                { 4 / width, 61 / width, 4 / width, 250 / width, 80 / width, 75 / width, 5 / width, 43 / width,
                        5 / width, 105 / width, 4 / width, 20 / width, 10 / width, 20 / width, 10 / width, 80 / width,
                        4 / width, 57 / width, 8 / width }, { 7 / height, 24 / height, 7 / height } };

        /* CodeSearchJPanel */
        cdSearchJPanel = new CodeSearchJPanel(screen, true);
        cdSearchJPanel.getCurrSelectedTab().setColor();

        this.setLayout(new TableLayout(size));
        this.add(stockField, "1,1");
        this.add(portfolioComboBox, "3,1");
        this.add(changeOrderLabel, "5,1");
        this.add(sepLabelA, "6,1");
        this.add(delLabel, "7,1");
        this.add(sepLabelB, "8,1");
        this.add(moveLabel, "9,1");
        this.add(exportCSVJb, "11,1");
        this.add(zoomNormalJb, "13,1");
        this.add(summaryButton, "15,1");
        this.add(setupButton, "17,1");

        if (autoResizeRatio == 1.0) {
            zoomNormalJb.setBounds(675, 29, 25, 22); // remove by Season, add back by stephen 
        }
        
//        zoomNormalJb.setIcon(zoomNormalBtn);
//        zoomNormalBtn. setImage(zoomNormalBtn.getImage()
//                .getScaledInstance(Math.max((int) (zoomNormalBtn.getIconWidth() * autoResizeRatio), 1),
//                                   Math.max((int) (zoomNormalBtn.getIconHeight() * autoResizeRatio), 1),
//                                   Image.SCALE_DEFAULT));
                    
        zoomNormalJb.setImageDigitalResize(true);
        zoomNormalJb.setImage(zoomNormalBtn);
        zoomNormalJb.addMouseListener(new MouseAdapter() {
            public void mouseReleased(MouseEvent e) {
                //JButton fontAdjustBtn = (JButton) e.getSource();
                IQImageLabel fontAdjustBtn = (IQImageLabel) e.getSource();
                fontAdjustPopupMenu.show(fontAdjustBtn, 0, fontAdjustBtn.getHeight());
            }
        });

        
//        exportCSVJb.setIcon(exportCSVBtn);
//        exportCSVBtn. setImage(exportCSVBtn.getImage()
//        		.getScaledInstance(Math.max((int) (exportCSVBtn.getIconWidth() * autoResizeRatio), 1),
//        				Math.max((int) (exportCSVBtn.getIconHeight() * autoResizeRatio), 1),
//        				Image.SCALE_DEFAULT));
        
//        exportCSVJb.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                outterPanel.exportCSV();
//            }
//        });
        
        exportCSVJb.setImageDigitalResize(true);
        exportCSVJb.setImage(exportCSVBtn);
        exportCSVJb.addMouseListener(new MouseAdapter() {
            public void mouseReleased(MouseEvent e) {
                outterPanel.exportCSV();
            }
        });
        portfolioComboBox.setMaximumRowCount(10);
        KeyStroke ks_space = KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0);
        stockField.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_space, "space");
        stockField.getActionMap().put("space", new SpaceAction());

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

        this.setBorder(Util.createTitleBarBorder());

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
            // if (i == 0)
            // adjustFontSize = -1;
            // adjustFontIndex = 0;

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
        moveLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                menu.show(moveLabel, 0, moveLabel.getHeight());
            }
        });

        portfolioComboBox.setRenderer(new PortfolioNumComboBoxRenderer());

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
                // PortfolioTopPanel.this.dataInit();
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
                if (!"".equals(stockCode) && !Util.validateCode(stockCode)) {
                    outterPanel.setStockField(stockField);
                    cdSearchJPanel.getCurrSelectedTab().changeDefaultCode();
                } else {
                    outterPanel.setStockField(stockField);
                    outterPanel.addStock(stockCode, portfolioCode);
                }
            }
        });

        stockField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(KeyEvent e) {

                topContainer = getTopContainer(screen);
                if (topContainer == null) {
                    return;
                }
                layeredPane = topContainer.getLayeredPane();
                Point p = ResManager.getRBPoint(topContainer, screen);
                if (layeredPane != null) {
                    // if input is stock, no code search
                    if (isNum(stockField.getText())) {
                        setCodeSearchVisible(false);
                        return;
                    }
                    int x = (int) p.getX() - getWidth() + stockField.getX() - 5;
                    // int y = (int) p.getY() + stockField.getHeight() + 5;
                    int y = PortfolioTopPanel.this.getHeight() + stockField.getHeight() + 15;
                    // cdSearchJPanel.setBounds(x, y, (int)(getWidth()/2),
                    // (int)(IQClient.PARENT_FRAME.getHeight()/2.6));
                    if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
                        cdSearchJPanel.setBounds(x, y, (int) ((getWidth() / 2.4)),
                                                 (int) ((IQClient.HEIGHT / 2.75D * ((TableLayout) getLayout()).ratio)));
                    } else {
                        cdSearchJPanel.setBounds(x, y, (int) ((getWidth() / 2.4)),
                                                 (int) ((IQClient.HEIGHT / 3.0D * ((TableLayout) getLayout()).ratio)));                                              
                    }
                    cdSearchJPanel.getCurrSelectedTab().highlightRow = 0;
                    cdSearchJPanel.getCurrSelectedTab().setTableInfocus(false);
                    // cdSearchJPanel.codeSearchListTablePanel.setHighlightString(stockField.getText().toUpperCase());
                    layeredPane.add(cdSearchJPanel, JLayeredPane.POPUP_LAYER, 0);

                }

                stockField.requestFocusInWindow();

                switch (e.getKeyCode()) {
                case KeyEvent.VK_ENTER:
                case KeyEvent.VK_ESCAPE:
                    setCodeSearchVisible(false);
                    stockField.setText("");
                    break;
                case KeyEvent.VK_DOWN:
                    // layeredPane.requestFocusInWindow();
                    cdSearchJPanel.getCurrSelectedTab().setTableInfocus(true);
                    cdSearchJPanel.getCurrSelectedTab().getCodeSearchTable().requestFocusInWindow();
                    break;
                case KeyEvent.VK_UP:
                    cdSearchJPanel.getCurrSelectedTab().setCurrPage(1);
                    break;
                case KeyEvent.VK_SPACE:
                    break;
                case KeyEvent.VK_PAGE_DOWN:
                    cdSearchJPanel.getCurrSelectedTab().setCurrPage(0);
                    break;
                case KeyEvent.VK_PAGE_UP:
                    cdSearchJPanel.getCurrSelectedTab().setCurrPage(1);
                    break;
                default:
                    // cdSearchJPanel.codeSearchListTablePanel.query(stockField.getText().toUpperCase(), null, "");
                    setCodeSearchVisible(true);
                    break;
                }
                if ("".equals(stockField.getText()))
                    setCodeSearchVisible(false);
            }
        });

        Document doc = stockField.getDocument();
        doc.addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) {
            }

            public void insertUpdate(DocumentEvent e) {
                if (!"".equals(stockField.getText()) && stockField.getText() != null) {
                    if (isNum(stockField.getText()))
                        return;
                    // cdSearchJPanel.codeSearchListTablePanel.setHighlightString(stockField.getText().toUpperCase());
                    // cdSearchJPanel.codeSearchListTablePanel.query(stockField.getText().toUpperCase(), null, "");
                    cdSearchJPanel.query(stockField.getText().toUpperCase(), screen.getCode());
                    // cdSearchJPanel.setVisible(true);
                }
            }

            public void removeUpdate(DocumentEvent e) {
                if (!"".equals(stockField.getText()) && stockField.getText() != null) {
                    if (isNum(stockField.getText()))
                        return;
                    // cdSearchJPanel.codeSearchListTablePanel.setHighlightString(stockField.getText().toUpperCase());
                    // cdSearchJPanel.codeSearchListTablePanel.query(stockField.getText().toUpperCase(), null, "");
                    cdSearchJPanel.query(stockField.getText().toUpperCase(), screen.getCode());
                    // cdSearchJPanel.setVisible(true);
                }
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
                PortfolioScreen screen = (PortfolioScreen) outterPanel.getScreen();
                screen.changePanel();
            }
        });
    }

    public boolean isUserAction = true;

    public void readCookie_Fontsize() {
        try {
            String cookieFontSize = CookieManager.getValue(StaticConst.COOKIE_PORTFOLIO_FONTSIZE);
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
            Frame frame = IQPanel.findParentFrame(this);
            dialog = new JDialog(frame, setupStr, true);
            dialog.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
            dialog.setLayout(new TableLayout(Util.FILLSIZE));
            dialog.add(setupPanel, "0,0");
            dialog.setSize((int)((764 + 8)*autoResizeRatio),(int) ((407 + 30)*autoResizeRatio));
//            dialog.setSize(764 + 8, 407 + 30);
            dialog.setResizable(false);
            dialog.setLocation(0, 0);
            dialog.addWindowListener(new WindowAdapter() {
                public void windowClosing(WindowEvent e) {
                    if ((setupPanel.getActivePanel() instanceof PortfolioSetPanel)
                            && !setupPanel.leavePortfolioSetPage()) {
                        return;
                    } else {
                        setupPanel.setActive(false);
                        PortfolioTopPanel.dialog.setVisible(false);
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
            // portfolioComboBox.enable(true);

            // to fix After Re-ordering, the pull down menu will still be high-lightened,
            // its background color does not turn to normal bug
            portfolioComboBox.setEnabled(true);
        } else {
            stockField.setEnabled(false);
            stockField.setBackground(new Color(212, 212, 212));
            // portfolioComboBox.enable(false);
            portfolioComboBox.setEnabled(false);
        }
    }

    String promptStr;
    // String storeMessage;
    String setupStr;

    // int oldPortfolioCode = -1;

    public void changePortfolio(final int portfolioCode) {
        // oldPortfolioCode = portfolioCode;
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                if (portfolioNameList != null && portfolioNameList.size() > 4) {
                    int temp = 0;
                    for (int i = 0; i < moveItemsArray.size(); i++) {
                        if (temp == portfolioCode - 1)
                            temp++;
                        moveItemsArray.get(i).setText(moveToStr + portfolioNameList.get(temp));
                        temp++;
                    }
                }
                if (portfolioCode == Util.getPortfolioAShareCode()) {
                    PortfolioTopPanel.this.remove(sepLabelB);
                    PortfolioTopPanel.this.remove(moveLabel);
                    PortfolioTopPanel.this.repaint();
                } else {
                    PortfolioTopPanel.this.add(sepLabelB, "8,1");
                    PortfolioTopPanel.this.add(moveLabel, "9,1");
                    PortfolioTopPanel.this.repaint();
                }
            }
        });
    }

    private int portfolioCode = 1;

    public static void main(String[] args) {
        Util.testPanel(new PortfolioTopPanel(null), 890, 38);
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
    String portfolioDefaultName_SH;
    String moveToStr;
    Map<Integer, Portfolio> portForliosMap = new HashMap<Integer, Portfolio>();
    Thread initThread;

    public void dataInit() {
        if (initThread == null) {
            Thread t = new Thread(new Runnable() {
                public void run() {
                    portfolioNameList = new Vector<String>();
                    if (Parameters.isBOC) {
                        portForliosMap = outterPanel.getCommandController().getPortForliosBOC(-1);
                    } else {
                        portForliosMap = outterPanel.getCommandController().getPortForlios(-1);
                    }
                    for (int i = 1; i <= Util.getPorfolioNum(); i++) {
                        Portfolio portfolio = portForliosMap.get(i);
                        if (portfolio != null && portfolio.getPortName() != null && !portfolio.getPortName().equals("")) {
                            portfolioNameList.add(portfolio.getPortName());
                        } else {
                            portfolioNameList.add(portfolioDefaultName + i);
                        }
                    }
                    if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
                        portfolioNameList.add(portfolioDefaultName_SH);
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
        setPortfolioCode(portfolioCode, UpdateType.ALL);
    }

    public void setPortfolioCode(int portfolioCode, UpdateType type) {
        if (this.portfolioCode != portfolioCode) {
            this.portfolioComboBox.setSelectedIndex(portfolioCode - 1);
            this.portfolioCode = portfolioCode;
        } else if (type.contain(UpdateType.COLUMN) || type.contain(UpdateType.RECORD)) {
            outterPanel.changePortfolio(type);
        }
    }

    public void setComboBox(int portfolioCode) {
        if (this.portfolioCode == portfolioCode)
            this.portfolioComboBox.setSelectedIndex(portfolioCode - 1);
    }

    public IQComboBox getComboBox() {
        return portfolioComboBox;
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
            int index = moveItemsArray.indexOf(obj);
            if (index != -1) {
                moveStocks(index + 1); // portCode begin from 1
            }
        }
    }

    public void moveStocks(int newPortCode) {
        if (newPortCode >= portfolioCode) {
            newPortCode = newPortCode + 1;
        }
        outterPanel.moveStocks(portfolioCode, newPortCode);
        // PortfolioTopPanel.this.dataInit();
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
    private Color aShareNameLabelFg;

    public void setColor() {
        ResManager.getInstance();
        bgColor = ResManager.getColor("Title_Bar_BG");
        whiteColor = ResManager.getColor("Title_Text");
        Color blackColor = ResManager.getColor("Text");
        Color buttonColor = ResManager.getColor("ButtonColor");
        disabelColor = ResManager.getColor("PortfolioScreen.defaultScreen.disableColor");
        // Color comboBoxBgColor = ResManager.getColor("PortfolioScreen.ComboBoxBgColor");

        Color textFieldFgColor = ResManager.getColor("PortfolioScreen.TextFieldFgColor");
        Color buttonFgColor = ResManager.getColor("PortfolioScreen.ButtonFgColor");
        aShareNameLabelFg = ResManager.getColor("PortfolioScreen.aShareNameLabelFg");

        this.setBackground(bgColor);
        stockField.setBackground(whiteColor);

        // portfolioComboBox.setBackground(bgColor);
        // portfolioComboBox.setBackground(comboBoxBgColor);

        moveLabel.setBackground(bgColor);
        summaryButton.setBackground(buttonColor);
        setupButton.setBackground(buttonColor);

        stockField.setForeground(textFieldFgColor);
        // portfolioComboBox.setForeground(blackColor);
        changeOrderLabel.setForeground(whiteColor);
        delLabel.setForeground(whiteColor);
        moveLabel.setForeground(whiteColor);
        sepLabelA.setForeground(whiteColor);
        sepLabelB.setForeground(whiteColor);
        // summaryButton.setForeground(blackColor);
        summaryButton.setForeground(buttonFgColor);
        // setupButton.setForeground(blackColor);
        setupButton.setForeground(buttonFgColor);
        menu.setBackground(bgColor);

        for (int i = 0; i < moveItemsArray.size(); i++) {
            JMenuItem item = moveItemsArray.get(i);
            item.setBackground(bgColor);
            item.setForeground(whiteColor);
        }

        if (setupPanel != null)
            setupPanel.setColor();
        if (cdSearchJPanel != null) {
            cdSearchJPanel.setColor();
        }
    }

    public void setFont() {
        Font pinYinSrhFont = ResManager.getFont("PinYinSrhFont");
        Font wordFont = ResManager.getFont("PortfolioScreen.titleBar");
        Font smallWordFont = ResManager.getFont("PortfolioScreen.commonText");
        Font comboBoxFont = ResManager.getFont("PortfolioScreen.defaultScreen.comboBoxFont",autoResizeRatio);

        // portfolioComboBox.setBaseFont(comboBoxFont);
        portfolioComboBox.setBaseFont(pinYinSrhFont);
        changeOrderLabel.setBaseFont(wordFont);
        delLabel.setBaseFont(wordFont);
        moveLabel.setBaseFont(wordFont);
        sepLabelA.setBaseFont(ResManager.getFont("PortfolioScreen.titleBarEnText"));
        sepLabelB.setBaseFont(ResManager.getFont("PortfolioScreen.titleBarEnText"));
        summaryButton.setBaseFont(smallWordFont);
        setupButton.setBaseFont(smallWordFont);

        for (int i = 0; i < moveItemsArray.size(); i++) {
            JMenuItem item = moveItemsArray.get(i);
            item.setFont(comboBoxFont);
        }

        if (setupPanel != null)
            setupPanel.setFont();
        if (cdSearchJPanel != null) {
            cdSearchJPanel.setFont();
        }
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
        portfolioDefaultName_SH = ResManager.getText("PortfolioScreen.portfolioAShareDefaultName");
        moveToStr = ResManager.getText("PortfolioScreen.moveTo") + " ";
        exportCSVJb.setToolTipText(ResManager.getText("PortfolioScreen.exportCSVJbToolTip"));
        zoomNormalJb.setToolTipText(ResManager.getText("PortfolioScreen.zoomNormalJbToolTip"));

        fontConfigureText = ResManager.getText("PortfolioScreen.screenFontAdjustText");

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
        // storeMessage = ResManager.getText("PortfolioScreen.storeMessage");
        if (setupPanel != null)
            setupPanel.setText();
        if (cdSearchJPanel != null) {
            cdSearchJPanel.setText();
        }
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

    public void setCodeSearchVisible(boolean setVisible) {
        cdSearchJPanel.setVisible(setVisible);
    }

    public int getSavedFontSize() {
        return savedFontSize;
    }

    public void setSavedFontSize(int savedFontSize) {
        this.savedFontSize = savedFontSize;
    }

    public static boolean isNum(String value) {
        boolean result = false;
        if (value != null) {
            result = value.matches("[0-9]+");
        }
        return result;
    }

    public void addStock(String stockCode) {
        // final String stockCode = stockField.getText();
        stockField.setText("");
        outterPanel.setStockField(stockField);
        outterPanel.addStock(stockCode, portfolioCode);
    }

    // When screen auto-resize, need detect current srn w/h, calc tablelayout ratio with ori setup w/h
    public void controlZoomAction() {
        outterPanel.getTablePanel().clearTempTableColumnWidth();
        if (adjustFontSize == -1) {
            outterPanel.getTablePanel().createAutoResizeGUI();
            outterPanel.getTablePanel().setFont();
            outterPanel.getTablePanel().setAutoTableColumnRowLength();
        } else {
            outterPanel.getTablePanel().createFixSizeGUI();
            outterPanel.getTablePanel().setZoomFont(adjustFontSize);
            outterPanel.getTablePanel().setZoomTableColumnRowLength(adjustFontIndex);
            // outterPanel.getTablePanel().setZoomPanelWidth(adjustFontIndex);
        }
        this.dataInit();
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

            // System.out.println("filter item = " + adjustFontSize);
            CookieManager.setValue(StaticConst.COOKIE_PORTFOLIO_FONTSIZE, Integer.toString(adjustFontSize));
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
