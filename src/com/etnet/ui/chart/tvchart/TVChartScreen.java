package com.etnet.ui.chart.tvchart;

import java.awt.Color;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.drawtools.StyleBean;
import com.etnet.ui.chart.resource.SystemProperty;
import com.etnet.ui.chart.tvchart.TVTabScrollPanel.Direction;
import com.etnet.ui.chart.tvchart.TVTabScrollPanel.RollType;
import com.etnet.ui.chart.tvchart.TVTabSetupDialog.TabType;
import com.etnet.ui.comm.AbstractUpdateScreen;
import com.etnet.ui.comm.FunctionView;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.layout.TableLayout;
import com.etnet.ui.translog.Util;

/**
 * @author David
 */
public class TVChartScreen extends AbstractUpdateScreen_TV {
    private static final long serialVersionUID = 1L;
    private TVCardLayer chartLayer = new TVCardLayer();
    private String curCode;
    private TVTabPanel tpanel;
    private TVDynamicTabController dynamicTabControl;
    private JPanel changeTabPanel;
    private TVButton leftButton;
    private TVButton rightButton;
    private TVTabScrollPanel tabScrollPanel;

    private long previousSlapkeyTimestamp = 0L;
    private long gapOfSlapkeyTimestamp = 1 * 1000L; //1 second gap
    private boolean isDefaultStart;
    private RollType currType;

    public TVChartScreen() {
        super();
    }

    public void destroy() {
    	this.removeAll();
        tpanel = null;
        tabScrollPanel = null;
        dynamicTabControl = null;
        
        changeTabPanel = null; 
        tabScrollPanel = null;
        changeTabPanel = null;
        
        chartLayer = null;
        // create tabs by local save's file
    }

    public void setRatio(double ratio, double xRatio, double yRatio) {
    	super.setRatio(ratio, xRatio, yRatio);
    	
    	if(this.chartLayer != null) {
    		this.chartLayer.setRatio(ratio, xRatio, yRatio);
    	}
    }
    
    public TVChartScreen(Integer ID) {
    	// int TV_Mode = Screen.Mode_TV1;
    	this(ID, Screen.Mode_TV1);
    }
    
    public TVChartScreen(Integer ID, int TV_Mode) {
        super(ID);
        this.TV_Mode = TV_Mode;
        createGUI();
        initShortcutAction();
        this.setText();
        this.setFont();
        this.setColor();
        if(this.isTV3_Mode()) {
        	StyleBean.loadAllDrawCfg();
        }
    }

    private void initMarginAction(final int keyCode, final int modifiers, final int zoomStyle) {		
    	KeyStroke ks = KeyStroke.getKeyStroke(keyCode, modifiers);
        String shortcutKey = "cutKeyWay_margin_" + keyCode +"_" + modifiers + "_" + zoomStyle;
        this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(ks, shortcutKey);
        
        this.getActionMap().put(shortcutKey, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            public void actionPerformed(ActionEvent e) {
                if ((AccessRightController.getInstance().isTVB_Mode() || AccessRightController.getInstance().isTVB3_Mode() ) && TVChartScreen.this.isActive()) {
                    IQPanel panel = chartLayer.getActivePanel();
                    
                    if (panel instanceof TVSingleChartPanel) {
                        TVSingleChartPanel singleChartPanel = (TVSingleChartPanel) panel;
                        singleChartPanel.zoomRangAix(zoomStyle);
                    } else if (panel instanceof TVDualChartPanel) {
                        TVDualChartPanel dualChartPanel = (TVDualChartPanel) panel;
                        dualChartPanel.zoomRangAix(zoomStyle);
                    }
                }
            }
        });
        
    }
 
    private void initShortcutAction() {


		
		KeyStroke ks = KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_MASK);
        this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(ks, "cutKeyWay");
        this.getActionMap().put("cutKeyWay", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            public void actionPerformed(ActionEvent e) {
                if ((AccessRightController.getInstance().isTVB_Mode() || AccessRightController.getInstance().isTVB3_Mode() ) && TVChartScreen.this.isActive()) {
                    IQPanel panel = chartLayer.getActivePanel();
                    if (panel instanceof TVSingleChartPanel) {
                        TVSingleChartPanel singleChartPanel = (TVSingleChartPanel) panel;
                        singleChartPanel.setHeaderShowHighLow();
                    } else if (panel instanceof TVDualChartPanel) {
                        TVDualChartPanel dualChartPanel = (TVDualChartPanel) panel;
                        dualChartPanel.setHeaderShowHighLow();
                    }
                }
            }
        });

        // initMarginAction(final int keyCode, final int modifiers, final int zoomStyle) {
    	int zoomStyle_plus = StaticConst.RANGE_AXIS_TOP_ZOOM_IN
				|StaticConst.RANGE_AXIS_BOTTOM_ZOOM_IN;
    	
    	int zoomStyle_minus = StaticConst.RANGE_AXIS_TOP_ZOOM_OUT
				|StaticConst.RANGE_AXIS_BOTTOM_ZOOM_OUT;
    	
        initMarginAction(KeyEvent.VK_EQUALS, KeyEvent.CTRL_DOWN_MASK, zoomStyle_plus);
        initMarginAction(KeyEvent.VK_EQUALS, KeyEvent.CTRL_DOWN_MASK | KeyEvent.SHIFT_DOWN_MASK, zoomStyle_plus);
        initMarginAction(KeyEvent.VK_PLUS, KeyEvent.CTRL_DOWN_MASK, zoomStyle_plus);
        initMarginAction(KeyEvent.VK_ADD, KeyEvent.CTRL_DOWN_MASK, zoomStyle_plus);  // numpad 
        
        
        initMarginAction(KeyEvent.VK_MINUS, KeyEvent.CTRL_DOWN_MASK, zoomStyle_minus);
        initMarginAction(KeyEvent.VK_MINUS, KeyEvent.CTRL_DOWN_MASK | KeyEvent.SHIFT_DOWN_MASK, zoomStyle_minus);
        initMarginAction(KeyEvent.VK_UNDERSCORE, KeyEvent.CTRL_DOWN_MASK, zoomStyle_minus);
        initMarginAction(KeyEvent.VK_SUBTRACT, KeyEvent.CTRL_DOWN_MASK, zoomStyle_minus); // numpad





        
        ks = KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_MASK);
        this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(ks, "FreshAnimaiton");
        this.getActionMap().put("FreshAnimaiton", new AbstractAction() {
            private static final long serialVersionUID = 1L;
            public void actionPerformed(ActionEvent e) {
                if ((AccessRightController.getInstance().isTVB_Mode() || AccessRightController.getInstance().isTVB3_Mode() )&& TVChartScreen.this.isActive()) {
                    IQPanel panel = chartLayer.getActivePanel();
                    if (panel instanceof TVSingleChartPanel) {
                        TVSingleChartPanel singleChartPanel = (TVSingleChartPanel) panel;
                        singleChartPanel.refreshAnimotion();
						
						// reset  Legend Position &  Y-Axis
                        singleChartPanel.resetLegendsPosition();
                        singleChartPanel.resetAxis();
						
                    } else if (panel instanceof TVDualChartPanel) {
                        TVDualChartPanel dualChartPanel = (TVDualChartPanel) panel;
                        dualChartPanel.refreshAnimotion();
                        
                     // reset  Legend Position &  Y-Axis
                        dualChartPanel.resetLegendsPosition();
                        dualChartPanel.resetAxis();
                    }
                }
            }
        });
        
        
        ks = KeyStroke.getKeyStroke(KeyEvent.VK_W, InputEvent.CTRL_MASK);
        this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(ks, "OpLegend");
        this.getActionMap().put("OpLegend", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            public void actionPerformed(ActionEvent e) {
                if ((AccessRightController.getInstance().isTVB_Mode() || AccessRightController.getInstance().isTVB3_Mode() )&& TVChartScreen.this.isActive()) {
                    IQPanel panel = chartLayer.getActivePanel();
                    if (panel instanceof TVSingleChartPanel) {
                        TVSingleChartPanel singleChartPanel = (TVSingleChartPanel) panel;
                        singleChartPanel.changeLegendShow();
                    } else if (panel instanceof TVDualChartPanel) {
                        TVDualChartPanel dualChartPanel = (TVDualChartPanel) panel;
                        dualChartPanel.changeLegendShow();
                    }
                }
            }
        });
        
        
//        createArrowShortcutKey(KeyEvent.VK_UP, StaticConst.RANGE_AXIS_TOP_ZOOM_OUT);
//        createArrowShortcutKey(KeyEvent.VK_DOWN, StaticConst.RANGE_AXIS_TOP_ZOOM_IN);
//        
//        createArrowShortcutKey(KeyEvent.VK_LEFT, StaticConst.RANGE_AXIS_BOTTOM_ZOOM_OUT);
//        createArrowShortcutKey(KeyEvent.VK_RIGHT, StaticConst.RANGE_AXIS_BOTTOM_ZOOM_IN);


        
    }

    private void createArrowShortcutKey(final int keyCode, final int zoomStyle) {
    	final KeyStroke ks = KeyStroke.getKeyStroke(keyCode, InputEvent.CTRL_MASK);
    	// final KeyStroke ks = KeyStroke.getKeyStroke(keyCode, 0);
    	final String actionMapKey = "OP_ZOOM_" + zoomStyle;
        this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(ks, actionMapKey);
        this.getActionMap().put(actionMapKey, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            public void actionPerformed(ActionEvent e) {
                if ((AccessRightController.getInstance().isTVB_Mode() || AccessRightController.getInstance().isTVB3_Mode() )&& TVChartScreen.this.isActive()) {
                    IQPanel panel = chartLayer.getActivePanel();
                    // System.err.println("---keyCode=" + keyCode);
                    if (panel instanceof TVSingleChartPanel) {
                        TVSingleChartPanel singleChartPanel = (TVSingleChartPanel) panel;
                        singleChartPanel.zoomRangAix(zoomStyle);
                    } else if (panel instanceof TVDualChartPanel) {
                        TVDualChartPanel dualChartPanel = (TVDualChartPanel) panel;
                        dualChartPanel.zoomRangAix(zoomStyle);
                    }
                }
            }
        });
    }
    
    
    private void createGUI() {
        tpanel = new TVTabPanel(this);
        tabScrollPanel = new TVTabScrollPanel(tpanel) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void fireOneScrollCompleted() {
                doChangeButtomLayout();
            }
        };
        dynamicTabControl = new TVDynamicTabController(this);
        TableLayout layout = new TableLayout(new double[][] { { TableLayout.FILL, 0.038 },
                { 30 / 600d, TableLayout.FILL } });
        layout.setBaseSize(800, 600);

        this.setLayout(layout);
        this.setTitle(ResManager.getText("IQMenuBar.Chart_MenuItem_TVMode2"));
        changeTabPanel = createChangeTabPanel();
        this.add(tabScrollPanel, "0,0");
        this.add(changeTabPanel, "1,0");
        this.add(chartLayer, "0,1,1,1");
        // create tabs by local save's file
        if (!dynamicTabControl.createTabAccordingToLocalFile()) {
            isDefaultStart = true;
            dynamicTabControl.initDeafultTab();
        }
        this.tabScrollPanel.addComponentListener(new ComponentListener() {

            public void componentHidden(ComponentEvent e) {
            }

            public void componentMoved(ComponentEvent e) {
            }

            public void componentResized(ComponentEvent e) {
                doChangeButtomLayout();
                tabScrollPanel.revalidate();
                tabScrollPanel.repaint();
            }

            public void componentShown(ComponentEvent e) {

            }
        });
        addKeyListener();
    }

    public void doChangeButtomLayout() {
        RollType rollType = tabScrollPanel.getRollType();
        if (this.currType == rollType) {
            return;
        }

        if (rollType == RollType.None_Roll) {
            if (this.currType != RollType.None_Roll) {
                changeTabPanel.removeAll();
            }
        } else if (this.currType == RollType.None_Roll) {
            changeTabPanel.add(leftButton, "1,1");
            changeTabPanel.add(rightButton, "3,1");
        }
        changeTabPanel.revalidate();
        changeTabPanel.repaint();
        this.currType = rollType;
        if (rollType == RollType.Only_Roll_Left) {
            leftButton.setEnabled(true);
            rightButton.setEnabled(false);
        } else if (rollType == RollType.Only_Roll_Right) {
            leftButton.setEnabled(false);
            rightButton.setEnabled(true);
        } else if (rollType == RollType.Both_Roll) {
            leftButton.setEnabled(true);
            rightButton.setEnabled(true);
        }
    }

    public boolean isDefaultStart() {
        return isDefaultStart;
    }

    private void addKeyListener() {
        KeyStroke ks2 = KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_MASK);
        this.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks2, "cutKeyWay2");
        this.getActionMap().put("cutKeyWay2", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            public void actionPerformed(ActionEvent e) {
                backFocusToInputComboBox();
            }
        });
    }

    private JPanel createChangeTabPanel() {
        leftButton = new TVButton();
        rightButton = new TVButton();
        leftButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                tabScrollPanel.scroll(Direction.right);
            }
        });
        rightButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                tabScrollPanel.scroll(Direction.left);
            }
        });
        leftButton.setBaseIncon(ResManager.getIcon("TabChangRightIcon"));
        leftButton.setMargin(new Insets(0, 0, 0, 0));
        leftButton.setBorderPainted(false);
        leftButton.setFocusPainted(false);
        rightButton.setBorderPainted(false);
        rightButton.setMargin(new Insets(0, 0, 0, 0));
        rightButton.setFocusPainted(false);
        rightButton.setBaseIncon(ResManager.getIcon("TabChangLeftIcon"));
        JPanel panel = new JPanel();
        panel.setLayout(new TableLayout(new double[][] { { 0.05, 0.45, 2, TableLayout.FILL, 0.05 },
                { 0.12, TableLayout.FILL, 0.12 } }));
        panel.add(leftButton, "1,1");
        panel.add(rightButton, "3,1");
        return panel;
    }

    /**
     * call by the class of TVBSingleChartPanel function: dynamic change tab name
     * 
     * @param name
     *            stock code
     */
    public void changeTabText(String name) {
        changeTabText(name, tpanel.getSelectedIndex());
    }

    /**
     * function: dynamic change tab name
     * 
     * @param name
     *            : stock code
     * @param index
     *            : related tab index
     */
    private void changeTabText(String name, int index) {
        name = Util.formatCodeWidthTypePostfix(name);
        if (index < tpanel.getTitles().size()) {
            tpanel.getTitles().set(index, name);
            tpanel.repaint();
            try {
                this.dynamicTabControl.saveFixTabNameToSessionMap(index, name, name, name);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void active(Map<Object, Object> linkInfoMap) {
        String code = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
        if (code == null || code.equals("")) {
            code = StaticConst.DEFAULTCODE_HK;
        }
        this.curCode = code;
        
        
        
        if(this.isTV3_Mode()) {
			this.chartLayer.getActivePanel().setActive(true);
        	this.chartLayer.getActivePanel().active();
        	
			
        	Set<String> set = this.chartLayer.getAllLayers();
        	for(String key:set) {
        		IQPanel panel = this.chartLayer.getLayer(key);

        		if(panel != null) {
        			// panel.setActive(true);
        		}
        	}
        } else {
        	this.chartLayer.getActivePanel().active();
        }
        
        this.setActive(true);
    }

    public void setFrame(JFrame frame) {
        this.frame = frame;
        if (this.frame != null) {
            this.tpanel.initAddTabDialog(this.frame, this, dynamicTabControl);
            this.dynamicTabControl.setFrame(this.frame);
			
            
			if(!this.isTV3_Mode()) {
				TVChartScreen.this.setTitle(ResManager.getText("IQMenuBar.Chart_MenuItem_TVMode2"));
			} else {
				TVChartScreen.this.setTitle(ResManager.getText("IQMenuBar.Chart_MenuItem_TVMode3"));
			}

            this.frame.addWindowListener(new WindowAdapter() {
                public void windowActivated(WindowEvent e) {
                    backFocusToInputComboBox();
                }
            });
            int layerCount = this.chartLayer.getLayerCount();
            for (int i = 0; i < layerCount; i++) {
                IQPanel panel = this.chartLayer.getPanel(String.valueOf(i));
                if (panel instanceof TVSingleChartPanel) {
                    TVSingleChartPanel singleChart = (TVSingleChartPanel) panel;
                    // singleChart.chartPanel.initSetupFrame(frame);
                } else if (panel instanceof TVDualChartPanel) {
                    TVDualChartPanel dualChartPanel = (TVDualChartPanel) panel;
                    // dualChartPanel.getLeftChartPanel().chartPanel.initSetupFrame(frame);
                }
            }
        }
    }

    public JFrame getFrame() {
        return frame;
    }

    public void setTitle(String title) {
        if (frame != null) {
            frame.setTitle(title);
        }
    }

    /**
     * this method not be use now
     */
    public void changeSecCode(String newCode) {
        if ((newCode == null) || (newCode.trim().equals(""))) {
            return;
        }
        if (this.chartLayer.getActivePanel() instanceof TVSingleChartPanel) {
            TVSingleChartPanel singleChart = (TVSingleChartPanel) this.chartLayer.getActivePanel();
            singleChart.changeSecCode(newCode);
        }
    }

    public String getCode() {
        return this.curCode;
    }

    public void inactive() {
        if(this.isTV3_Mode()) {
        	Set<String> set = this.chartLayer.getAllLayers();
        	for(String key:set) {
        		IQPanel panel = this.chartLayer.getLayer(key);

        		if(panel != null) {
 					panel.setActive(false);
        			panel.inactive();
        		}
        	}
        } else {
        	this.chartLayer.getActivePanel().inactive();	
        }
        
        clearData();
        this.setActive(false);

    }

    public void changeTab(int tabIndex) {
        this.chartLayer.switchLayer(tabIndex);
        backFocusToInputComboBox();
    }

    private void backFocusToInputComboBox() {
        if (this.chartLayer.getActivePanel() instanceof TVSingleChartPanel) {
            ((TVSingleChartPanel) this.chartLayer.getActivePanel()).backFocusToInputComboBox();
        } else if (this.chartLayer.getActivePanel() instanceof TVDualChartPanel) {
            ((TVDualChartPanel) this.chartLayer.getActivePanel()).backFocusToInputComboBox();
        }
    }

    public int getFunctionViewType() {
        return FunctionView.POPUP_SCREEN_FUNCTIONVIEW;
    }

    public void keyPressed(int keyCode) {
        if (keyCode == KeyEvent.VK_DIVIDE) {
            long currentSlapkeyTimestamp = System.currentTimeMillis();
            // Added this logic by Rocky to avoid memory rise too quickly.\
            long gap = currentSlapkeyTimestamp - this.previousSlapkeyTimestamp;


            if (gap <= this.gapOfSlapkeyTimestamp) {
                return;
            } else {
                this.previousSlapkeyTimestamp = currentSlapkeyTimestamp;
            }

            int oldSelectIndex = tpanel.getSelectedIndex();
            int totalTape = tpanel.getTitles().size();
            int tapeIndexSelected = tpanel.getSelectedIndex();
            tapeIndexSelected = (oldSelectIndex + 1) % totalTape;

            tpanel.setSelectedIndex(tapeIndexSelected);
            changeTab(tapeIndexSelected);
        } else if (keyCode == KeyEvent.VK_DECIMAL) {
            if (this.chartLayer.getActivePanel() instanceof TVDualChartPanel) {
                ((TVDualChartPanel) this.chartLayer.getActivePanel()).changeInputComboBoxFocus();
            }
        }
    }

    public void clearData() {
        this.chartLayer.clearData();
    }

    public void setColor() {
        this.chartLayer.setColor();
        Color titleBarBGColor = ResManager.getColor("TitleBarBGColor");
        Color selectedTabsBGColor = ResManager.getColor("SectorScreen.SelectedTabsBGColor");
        Color unselectedTabsBGColor = ResManager.getColor("SectorScreen.UnselectedTabsBGColor");
        Color selectedTabFgColor = ResManager.getColor("SectorScreen.SelectedTabFgColor");
        Color unelectedTabFgColor = ResManager.getColor("SectorScreen.UnselectedTabFgColor");
        Color selectedTagColor = ResManager.getColor("SectorScreen.tagPanelSelectedTagColor");

        this.leftButton.setBackground(titleBarBGColor);
        this.rightButton.setBackground(titleBarBGColor);
        changeTabPanel.setBackground(titleBarBGColor);
        tpanel.setBackground(titleBarBGColor);
        tpanel.setUnSelectedTabBgColor(unselectedTabsBGColor);
        tpanel.setUnSelectedTagTitleColor(unelectedTabFgColor);

        tpanel.setSelectedTabBgColor(selectedTabsBGColor);
        tpanel.setSelectedTagTitleColor(selectedTabFgColor);
        tpanel.setSectorScreenSelectedTagColor(selectedTagColor);
    }

    public void setFocus() {
        super.setFocus();
        
        IQPanel panel = chartLayer.getActivePanel();
        if (panel instanceof TVSingleChartPanel) {
            TVSingleChartPanel singleChartPanel = (TVSingleChartPanel) panel;
            singleChartPanel.setFocus();
        } else if (panel instanceof TVDualChartPanel) {
            TVDualChartPanel dualChartPanel = (TVDualChartPanel) panel;
            dualChartPanel.setFocus();
        }

        
//        this.requestFocus();

//        IQClient.printFocus("requestFocusInWindow in IQChartScreen. ");
    //    currenstockInfoPanel.requestFocusForInput();
    }

    
    public void setFont() {
        this.tpanel.setFont();
        tpanel.setTitleFont(ResManager.getFont("TVTabTitleFont"));
        this.chartLayer.setFont();
        this.invalidate();
    }

    public void setText() {
        tpanel.setText();
        TabType.SINGLE_CHART.setName(SystemProperty.getResource("TvbAddDlg.Chart"));
        TabType.DUAL_CHART.setName(SystemProperty.getResource("TvbAddDlg.Dual.Chart"));
        TabType.PORTFOLOIE.setName(SystemProperty.getResource("TvbAddDlg.Portfolio"));
        this.dynamicTabControl.setText();
        this.chartLayer.setText();
        TVChartScreen.this.setTitle(ResManager.getText("IQMenuBar.Chart_MenuItem_TVMode2"));
					if(this.isTV3_Mode()) {
				TVChartScreen.this.setTitle(ResManager.getText("IQMenuBar.Chart_MenuItem_TVMode3"));
			}
    }

    /**
     * call by the class of TVBDynamicTabControl function: refresh tab all title name
     * 
     * @param tabsList
     */
    public void refreshTabName(List<Map<String, Object>> tabsList) {
        List<String> titleList = tpanel.getTitles();
        titleList.clear();
        for (int i = 0; i < tabsList.size(); i++) {
            String textKey = getTextKeyByLanguage();
            String tabName = (String) tabsList.get(i).get(textKey);
            titleList.add(tabName == null ? "" : tabName);
        }
        tpanel.repaint();
    }

    private String getTextKeyByLanguage() {
        return "tcName";
    }

    /**
     * call by the class of TVBAddTabDialog to create a tab
     * 
     * @param tabType
     *            such as single_chart,dual chart, portfolio
     * @param tabName
     */
    public void addDynamicNameTab(TabType tabType, String tabName) {
        String defaultCode = "";
        this.dynamicTabControl.addTabByTabType(tabType, defaultCode, true);
        try {
            this.dynamicTabControl.addTabName(tabName);
        } catch (Exception e) {
            e.printStackTrace();
        }
        updateHeader();
    }

    private void updateHeader() {
        this.dynamicTabControl.refreshTabNameAndSaveLocalFile(true);
        tpanel.setSelectedIndex(tpanel.getTitles().size() - 1);
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                tabScrollPanel.repaint();
            }
        });
    }

    /**
     * call by the class of TVBAddTabDialog to create a tab with fix tab's name
     */
    public void addFixNameTab(TabType tabType, String tcName, String scName, String enName, String defaultCode) {
        this.dynamicTabControl.addTabByTabType(tabType, defaultCode, false);
        this.dynamicTabControl.addNewCreateTabName(tcName, scName, enName);
        updateHeader();
    }

    // modify --- start--by silva-
    public void modifyTabName(Map<String, Object> modifyTabMap, String tabName, int modifyIndex, boolean isCodeAsName) {
        String oldName = (String) modifyTabMap.get("tcName");
        if (isCodeAsName) {
            modifyTabMap.put("oldName", oldName);
        }
        modifyTabMap.put("tcName", tabName);
        modifyTabMap.put("scName", tabName);
        modifyTabMap.put("enName", tabName);
        modifyTabMap.put(TVDynamicTabController.userCodeAsTabName, isCodeAsName);
        this.dynamicTabControl.refreshTabNameAndSaveLocalFile(true);
        // if not is the last one tab, not need to check roll, only need to check left button or right button enable.
        if (tpanel.getSelectedIndex() != tpanel.getTitles().size() - 1) {
            updateHeaderScrollPanel();
            return;
        }
        // if is the last one tab, need to check roll and left button or right button enable.
        if ((oldName == null && tabName != null)) {
            this.tpanel.checkMove(false);
        } else if (oldName != null && tabName == null) {
            this.tpanel.checkMove(true);
        } else if (oldName != null && tabName != null) {
            if (oldName.length() > tabName.length()) {
                this.tpanel.checkMove(false);
            } else if (oldName.length() < tabName.length()) {
                this.tpanel.checkMove(true);
            }
        }
        updateHeaderScrollPanel();
    }

    private void updateHeaderScrollPanel() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                doChangeButtomLayout();
                tabScrollPanel.revalidate();
                tabScrollPanel.repaint();
            }
        });
    }

    // modify --- end-- by silva-

    @Override
    public boolean isAutoResize() {
        return true;
    }

    /**
     * add panel to card layout
     * 
     * @param iqPanel
     */
    public void addTabToTVBLayer(IQPanel iqPanel) {
        chartLayer.addLayer(String.valueOf(chartLayer.getLayerCount()), iqPanel);
    }

    /**
     * @param key
     *            : card layout key, it relate with tab index.
     * @param b
     *            : remove if is current select, if it is selected it will remove request.
     * @return: if success, it can be return this panel be removed ,otherwise return null
     */
    public IQPanel removeTabInTVBLayer(String key, boolean b) {
        return chartLayer.removeCard(key, b);
    }

    /**
     * remove card layout all component.
     */
    public void removeTVBLayerAllComponent() {
        chartLayer.removeAllComponent();
    }

    /**
     * remove this tab ,destroy it all instance.and it's related config(contain local file). if remove tab is selected ,
     * will be remove it all request first
     * 
     * @param clickIndex
     *            : need to remove tab's index
     * @param selectedIndex
     *            : current selected tab's index
     */
    public void removeTab(int clickIndex, int selectedIndex) {
        this.dynamicTabControl.removeTab(clickIndex, selectedIndex);
    }

    /**
     * fire save all parameter to local file, be called by each tab panel
     */
    public void saveAllTabSnapshotToFile() {
        this.dynamicTabControl.refreshTabNameAndSaveLocalFile(false);
    }
}

/**
 *if tab panel have parameter to save ,please implements this interface.
 */
