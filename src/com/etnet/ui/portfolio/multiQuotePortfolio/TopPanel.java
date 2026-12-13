package com.etnet.ui.portfolio.multiQuotePortfolio;

import info.clearthought.layout.TableLayout;

import java.applet.Applet;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;

import javax.swing.AbstractAction;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLayeredPane;
import javax.swing.JList;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.RootPaneContainer;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.Document;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.Parameters;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.portfoliostruct.Portfolio;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.monitorlist.CodeSearchJPanel;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.MutiQuoteScreen;
import com.etnet.ui.mutiquote.temp.PortfolioScreenBuilder;
import com.etnet.ui.portfolio.PortfolioNumComboBoxRenderer;
import com.etnet.ui.portfolio.defaultscreen.PortfolioPanel.UpdateType;
import com.etnet.ui.portfolio.setup.PortfolioSetPanel;
import com.etnet.ui.portfolio.setup.SetupPanel;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.KeyIgnorDocument;

public class TopPanel extends InnerPanel {

    MultiPortfolioPanel outterPanel;

    private static JLayeredPane layeredPane;
    private static RootPaneContainer topContainer;

    public CodeSearchJPanel cdSearchJPanel;
    MultiPortfolioScreen screen;

    public TopPanel(MultiPortfolioPanel outterPanel) {
        this.portfolioCode = outterPanel.getPortfolioCode();
        this.outterPanel = outterPanel;
        this.setColor();
        this.setFont();
        this.setText();
        createGUI();
    }

    IQTextField stockField = new IQTextField();
    IQComboBox portfolioComboBox = new IQComboBox();
    // IQLabel changeOrderLabel = new IQLabel();
    // IQLabel delLabel = new IQLabel();
    // IQLabel moveLabel = new IQLabel();
    // IQLabel sepLabelA = new IQLabel();
    // IQLabel sepLabelB = new IQLabel();
    // IQButton summaryButton = new IQButton();
    IQButton setupButton = new IQButton();

    // JPopupMenu menu = new JPopupMenu();
    // JMenuItem itemA = new JMenuItem();
    // JMenuItem itemB = new JMenuItem();
    // JMenuItem itemC = new JMenuItem();
    // JMenuItem itemD = new JMenuItem();
    // JMenuItem[] itemsArray = { itemA, itemB, itemC, itemD };
    SetupPanel setupPanel;
    JDialog dialog;
    String posViewTarget;
    int portfolioCode = 1;
    double autoResizeRatio= IQController.monitorRatio;

    public JDialog getDialog() {
        return dialog;
    }

    public void setDialog(JDialog dialog) {
        this.dialog = dialog;
    }

    public void createGUI() {
        InputMap inputMap = stockField.getInputMap(WHEN_FOCUSED);
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "null");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "null");
        double height = 40;
        double width = 0;
        screen = (MultiPortfolioScreen) outterPanel.getScreen();

        /* CodeSearchJPanel */
        cdSearchJPanel = new CodeSearchJPanel(screen, true);
        cdSearchJPanel.getCurrSelectedTab().setColor();

        if (screen.getViewType() == IQViewPort.HORIZONTAL_VIEW_PORT) {
            width = 890;
        } else {
            width = (890 - MutiQuoteScreen.getDividerSize()) / 2;
        }
        double[][] size = {
                { 4 / width, 61 / width, 4 / width, 160 / width, TableLayout.FILL, 57 / width, 120 / width },
                { 5 / height, 27 / height, 8 / height } };
        // size[0][6] = MutiQuoteScreen.getControllBarWidth() / width;
        size[0][6] = MutiQuoteScreen.getControllBarWidth();
        this.setLayout(new TableLayout(size));
        stockField.setDocument(new KeyIgnorDocument(ResManager.getIgnorKeys(IQClient.TRANSACTION_ID)));
        this.add(stockField, "1,1");
        this.add(portfolioComboBox, "3,1");
        // this.add(changeOrderLabel, "5,1");
        // this.add(sepLabelA, "6,1");
        // this.add(delLabel, "7,1");
        // this.add(sepLabelB, "8,1");
        // this.add(moveLabel, "9,1");
        // this.add(summaryButton, "11,1");
        this.add(setupButton, "5,1");
        if (screen.getBar() != null)
            this.add(screen.getBar(), "6,1");

        // changeOrderLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        // delLabel.setHorizontalAlignment(SwingConstants.CENTER);
        // moveLabel.setHorizontalAlignment(SwingConstants.LEFT);
        // sepLabelA.setHorizontalAlignment(SwingConstants.RIGHT);
        // sepLabelB.setHorizontalAlignment(SwingConstants.LEFT);

        this.setBorder(Util.createTitleBarBorder());

        // summaryButton.setMargin(new Insets(0, 0, 0, 0));
        setupButton.setMargin(new Insets(0, 0, 0, 0));

        // menu.setOpaque(true);
        //
        // {
        // menu.add(itemA);
        // menu.add(itemB);
        // menu.add(itemC);
        // menu.add(itemD);
        //
        // ActionListener listener = new MenuListener();
        // itemA.addActionListener(listener);
        // itemB.addActionListener(listener);
        // itemC.addActionListener(listener);
        // itemD.addActionListener(listener);
        // }
        //
        // moveLabel.addMouseListener(new MouseAdapter() {
        // public void mouseClicked(MouseEvent e) {
        // menu.show(moveLabel, 0, moveLabel.getHeight());
        // }
        // });

        portfolioComboBox.setRenderer(new PortfolioNumComboBoxRenderer());
        portfolioComboBox.setMaximumRowCount(10);
        portfolioComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    int index = portfolioComboBox.getSelectedIndex();
                    if (portfolioCode != index + 1) {
                        portfolioCode = index + 1;
                        PortfolioScreenBuilder.updateMutiPortMap(posViewTarget, String.valueOf(portfolioCode));
                        if (isUserAction)
                            outterPanel.changePortfolio();
                    }
                }
            }
        });

        // changeOrderLabel.addMouseListener(new MouseAdapter() {
        // public void mouseClicked(MouseEvent e) {
        // outterPanel.changeMode();
        // outterPanel.getTopPanel().resetOrderLabel();
        // }
        //
        // public void mouseEntered(MouseEvent e) {
        // changeOrderLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // }
        //
        // public void mouseExited(MouseEvent e) {
        // changeOrderLabel.setCursor(Cursor.getDefaultCursor());
        // }
        // });
        //

        KeyStroke ks_space = KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0);
        stockField.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_space, "space");
        stockField.getActionMap().put("space", new SpaceAction());

        String[] ignorkey = ResManager.getIgnorKeys(IQClient.PORTFOLIO_ID);
        stockField.setDocument(new KeyIgnorDocument(ignorkey));

        stockField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                final String stockCode = stockField.getText();
                stockField.setText("");
                if (!"".equals(stockCode) && !Util.validateCode(stockCode)) {
                    cdSearchJPanel.getCurrSelectedTab().changeDefaultCode();
                } else {
                    outterPanel.addStock(stockCode, portfolioCode);
                    stockField.requestFocus();
                }
            }
        });

        stockField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                topContainer = getTopContainer(outterPanel.getScreen());

                if (topContainer == null) {
                    return;
                }
                layeredPane = topContainer.getLayeredPane();
                Point p = ResManager.getRBPoint(topContainer, outterPanel.getScreen());
                if (layeredPane != null) {
                    // if input is stock, no code search
                    if (isNum(stockField.getText())) {
                        setCodeSearchVisible(false);
                        return;
                    }
                    int x = (int) p.getX() - getWidth() + stockField.getX() - 4;
                    int y = (int) p.getY() + stockField.getHeight() - 25;
                    // int y = TopPanel.this.getHeight() + stockField.getHeight() + 15;
                    // cdSearchJPanel.setBounds(x, y, (int)(getWidth()*2/3),
                    // (int)(IQClient.PARENT_FRAME.getHeight()/2.6));
                    if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
                        cdSearchJPanel.setBounds(x, y, (int) (370 * ((TableLayout) getLayout()).ratio),
                                                 (int) (IQClient.HEIGHT / 2.75D * ((TableLayout) getLayout()).ratio));
                    } else {
                        cdSearchJPanel.setBounds(x, y, (int) (370 * ((TableLayout) getLayout()).ratio),
                                                 (int) (IQClient.HEIGHT / 3.0D * ((TableLayout) getLayout()).ratio));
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

        //
        // delLabel.addMouseListener(new MouseAdapter() {
        // public void mouseClicked(MouseEvent e) {
        // outterPanel.deleteStock();
        // }
        //
        // public void mouseEntered(MouseEvent e) {
        // delLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // }
        //
        // public void mouseExited(MouseEvent e) {
        // delLabel.setCursor(Cursor.getDefaultCursor());
        // }
        // });
        setupButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showSetupDialog();
            }
        });

        // summaryButton.addActionListener(new ActionListener() {
        // public void actionPerformed(ActionEvent e) {
        // PortfolioScreen screen = (PortfolioScreen) outterPanel.getScreen();
        // screen.changePanel();
        // }
        // });
    }

    public boolean isUserAction = true;

    public void showSetupDialog() {
        if (setupPanel == null) {
            setupPanel = new SetupPanel(outterPanel);
            Frame frame = IQPanel.findParentFrame(this);
            dialog = new JDialog(frame, setupStr, true);
            dialog.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
            dialog.setLayout(new TableLayout(Util.FILLSIZE));
            dialog.add(setupPanel, "0,0");
            dialog.setSize((int)((764 + 8)*autoResizeRatio), (int)((407 + 30)*autoResizeRatio));
            dialog.setResizable(false);
            dialog.setLocation(0, 0);
            dialog.addWindowListener(new WindowAdapter() {
                public void windowClosing(WindowEvent e) {
                    if ((setupPanel.getActivePanel() instanceof PortfolioSetPanel)
                            && !setupPanel.leavePortfolioSetPage()) {
                        return;
                    } else {
                        setupPanel.setActive(false);
                        dialog.setVisible(false);
                    }
                }
            });
        }
        setupPanel.setPortfolioCode(portfolioCode);
        setupPanel.setActive(true);
        dialog.setVisible(true);
    }

    // @SuppressWarnings("deprecation")
    // public void setAddable(boolean flag) {
    // if (flag) {
    // stockField.setBackground(whiteColor);
    // stockField.setEnabled(true);
    // portfolioComboBox.enable(true);
    // } else {
    // stockField.setEnabled(false);
    // stockField.setBackground(new Color(212, 212, 212));
    // portfolioComboBox.enable(false);
    // }
    // }
    // private String promptStr;
    // String storeMessage;
    private String setupStr;

    // int oldPortfolioCode = -1;

    public void changePortfolio(final int portfolioCode) {
        portfolioComboBox.setSelectedIndex(portfolioCode - 1);
        PortfolioScreenBuilder.updateMutiPortMap(posViewTarget, String.valueOf(portfolioCode));
    }

    // private int portfolioCode = 1;

    public static void main(String[] args) {
        Util.testPanel(new TopPanel(null), 890, 38);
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
    // String moveToStr;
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
                            outterPanel.changePortfolio();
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

    public void setPortfolioCode(int portfolioCode, UpdateType type) {
        if (this.portfolioCode != portfolioCode) {
            this.portfolioComboBox.setSelectedIndex(portfolioCode - 1);
            this.portfolioCode = portfolioCode;
        } else {
            outterPanel.changePortfolio(type);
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

    public Vector<String> getPortfolioNameList() {
        return portfolioNameList;
    }

    public void setPortfolioNameList(Vector<String> portfolioNameList) {
        this.portfolioNameList = portfolioNameList;
    }

    public void setPosViewTarget(String posViewTarget) {
        this.posViewTarget = posViewTarget;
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

        Color textFieldFgColor = ResManager.getColor("PortfolioScreen.TextFieldFgColor");
        Color buttonFgColor = ResManager.getColor("PortfolioScreen.ButtonFgColor");
        aShareNameLabelFg = ResManager.getColor("PortfolioScreen.aShareNameLabelFg");

        this.setBackground(bgColor);
        stockField.setBackground(whiteColor);
        // // portfolioComboBox.setBackground(bgColor);
        // moveLabel.setBackground(bgColor);
        // summaryButton.setBackground(buttonColor);
        setupButton.setBackground(buttonColor);

        stockField.setForeground(textFieldFgColor);
        // portfolioComboBox.setForeground(blackColor);
        // changeOrderLabel.setForeground(whiteColor);
        // delLabel.setForeground(whiteColor);
        // moveLabel.setForeground(whiteColor);
        // sepLabelA.setForeground(whiteColor);
        // sepLabelB.setForeground(whiteColor);
        // summaryButton.setForeground(blackColor);
        setupButton.setForeground(buttonFgColor);
        // menu.setBackground(bgColor);

        // itemA.setBackground(bgColor);
        // itemB.setBackground(bgColor);
        // itemC.setBackground(bgColor);
        // itemD.setBackground(bgColor);
        //
        // itemA.setForeground(whiteColor);
        // itemB.setForeground(whiteColor);
        // itemC.setForeground(whiteColor);
        // itemD.setForeground(whiteColor);

        if (setupPanel != null)
            setupPanel.setColor();
        if (cdSearchJPanel != null) {
            cdSearchJPanel.setColor();
        }
    }

    public void setFont() {
        // Font wordFont = ResManager.getFont("PortfolioScreen.titleBar");
        Font pinYinSrhFont = ResManager.getFont("PinYinSrhFont");
        Font smallWordFont = ResManager.getFont("PortfolioScreen.commonText");
        Font comboBoxFont = ResManager.getFont("PortfolioScreen.defaultScreen.comboBoxFont");

        portfolioComboBox.setBaseFont(comboBoxFont);
        stockField.setBaseFont(pinYinSrhFont);
        // changeOrderLabel.setBaseFont(wordFont);
        // delLabel.setBaseFont(wordFont);
        // moveLabel.setBaseFont(wordFont);
        // sepLabelA.setBaseFont(ResManager.getFont("PortfolioScreen.titleBarEnText"));
        // sepLabelB.setBaseFont(ResManager.getFont("PortfolioScreen.titleBarEnText"));
        // summaryButton.setBaseFont(smallWordFont);
        setupButton.setBaseFont(smallWordFont);

        // itemA.setFont(comboBoxFont);
        // itemB.setFont(comboBoxFont);
        // itemC.setFont(comboBoxFont);
        // itemD.setFont(comboBoxFont);
        if (setupPanel != null)
            setupPanel.setFont();
    }

    // String changeOrderStr;
    // String userOrderStr;

    public void setText() {
        // changeOrderStr = ResManager.getText("PortfolioScreen.CHANGEORDER");
        // userOrderStr = ResManager.getText("PortfolioScreen.USERORDER");
        // changeOrderLabel.setText(changeOrderStr);
        // delLabel.setText(ResManager.getText("PortfolioScreen.del"));
        // moveLabel.setText(ResManager.getText("PortfolioScreen.move"));
        // sepLabelA.setText("|");
        // sepLabelB.setText("|");
        // summaryButton.setText(ResManager.getText("PortfolioScreen.summary"));
        setupButton.setText(ResManager.getText("PortfolioScreen.setup"));

        setupStr = ResManager.getText("PortfolioScreen.setup1");
        portfolioDefaultName = ResManager.getText("PortfolioScreen.portfolioDefaultName");
        portfolioDefaultName_SH = ResManager.getText("PortfolioScreen.portfolioAShareDefaultName");
        // moveToStr = ResManager.getText("PortfolioScreen.moveTo") + " ";

        if (dialog != null)
            dialog.setTitle(setupStr);

        // promptStr = ResManager.getText("PortfolioScreen.prompt");
        // storeMessage = ResManager.getText("PortfolioScreen.storeMessage");
        if (setupPanel != null)
            setupPanel.setText();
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

    public void addStock(String stockCode) {
        outterPanel.addStock(stockCode, portfolioCode);
    }

    public IQTextField getStockField() {
        return stockField;
    }

    class SpaceAction extends AbstractAction {
        public void actionPerformed(ActionEvent e) {
            JTextField text = (JTextField) e.getSource();
            if (!"".equals(text.getText().trim())) {
                cdSearchJPanel.getCurrSelectedTab().setPageDown();
            }
        }
    }

    public void destory() {
        this.cdSearchJPanel.destory();
        this.removeAll();
        screen = null;
    }

    /*****************************************************/
    private class ComboBoxRenderer extends DefaultListCellRenderer {
        public ComboBoxRenderer() {
        }

        public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected,
                boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (index == 5) {
                setForeground(aShareNameLabelFg);
            } else {
                setForeground(list.getForeground());
            }
            if (value != null) {
                this.setText(value.toString());
            }
            return this;
        }
    }
    /*****************************************************/
}
