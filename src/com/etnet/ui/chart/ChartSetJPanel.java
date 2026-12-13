package com.etnet.ui.chart;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Stroke;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.Enumeration;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTree;
import javax.swing.KeyStroke;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeNode;

import com.etnet.client.IQController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.commchart.panel.composite.CombinedChartDataPanel;
import com.etnet.ui.chart.drawtools.StyleBean;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.chart.resource.SystemProperty;
import com.etnet.ui.chart.tis.BBJPanel;
import com.etnet.ui.chart.tis.B_BWJPanel;
import com.etnet.ui.chart.tis.DMIJPanel;
import com.etnet.ui.chart.tis.ENVJPanel;
import com.etnet.ui.chart.tis.MACDJPanel;
import com.etnet.ui.chart.tis.MTMJPanel;
import com.etnet.ui.chart.tis.OBVJPanel;
import com.etnet.ui.chart.tis.ROCJPanel;
import com.etnet.ui.chart.tis.RSIJPanel;
import com.etnet.ui.chart.tis.SARPanel;
import com.etnet.ui.chart.tis.SMAJPanel;
import com.etnet.ui.chart.tis.STCJPanel;
import com.etnet.ui.chart.tis.VOLJPanel;
import com.etnet.ui.chart.tis.WilliamJPanel;

public class ChartSetJPanel extends JPanel {

    // public static interface ChartSetEventListener {
    // public void stateChanged(Object e, Object data);
    // }
    //	
    // private List<ChartSetEventListener> listeners = new ArrayList<ChartSetEventListener>();
    //	
    //	
    // public void addStateChangedListener(ChartSetEventListener listener) {
    // this.listeners.add(listener);
    // }

    public final static String EVENT_CHANGE_TITLE = "changeTitle";
    public final static String EVENT_DEFAULT_TITLE = "defaultClick";
    public final static String EVENT_RESET_SIZE = "defaultSize";
    public final static String EVENT_CANCEL_CLICK = "cancelClick";
    public final static String EVENT_OK_CLICK = "okClick";
    public final static String EVENT_STORE_CLICK = "storeClick";
    public int index = 0;

    public javax.swing.JTree JTree1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private GeneralSetupJPanel generalSetupJPanel;
    private ChartColourJPanel chartColourJPanel;
    private DrawerSetupPanel drawerSetupPane;
    private ShowSetupPanel showSetupPanel;
    private SMAJPanel smajPanel;
    private BBJPanel bbjPanel;
    private B_BWJPanel bBWJPanel;
    private SARPanel sarPanel;
    private ENVJPanel envjPanel;
    private DMIJPanel dmijPanel;
    private MACDJPanel macdjPanel;
    private MTMJPanel mtmjPanel;
    private OBVJPanel obvjPanel;
    private RSIJPanel rsijPanel;
    private STCJPanel stcjPanel;
    private ROCJPanel rocjPanel;
    private WilliamJPanel williamJPanel;
    private VOLJPanel voljPanel;

    private EditModeSetupJPanel editModeSetupJPanel;

    private CardLayout cardLayout;

    private JButton jButton1;
    private JButton jButton2;
    private JButton jButton3;
    private JButton jButton4;
    private JButton recoverDefaultColorBtn;
    protected boolean isHiddenGeneralSetup;
    private JButton resetSizeBtn;
    double autoResizeRatio = IQController.monitorRatio;
    private Font treeFont ;
    private Font treeFont2;
    private boolean isTV_Mode3 =false; 

    /**
	 * 
	 */
    private static final long serialVersionUID = 1L;
    
    public ChartSetJPanel() {
    	this(false);
    }
    
    public ChartSetJPanel(boolean isTV_Mode3) {
    	this.isTV_Mode3 = isTV_Mode3;
        initComponents();
        
        ((JComponent) this).registerKeyboardAction(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
            	storeButtonClick(); 
            }
        }, 
        KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.ALT_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
     }

    public void setShowBackgroundColorSetting(boolean isShowBackGroundColorSetting) {
    	// Normally this incoming value is false. 
    	chartColourJPanel.setShowBackGroundColorSetting(isShowBackGroundColorSetting);
    }
    
    private void initComponents() {
        generalSetupJPanel = new GeneralSetupJPanel();
        smajPanel = new SMAJPanel();
        bbjPanel = new BBJPanel();
        bBWJPanel = new B_BWJPanel();
        sarPanel = new SARPanel();
        envjPanel = new ENVJPanel();
        dmijPanel = new DMIJPanel();
        macdjPanel = new MACDJPanel();
        mtmjPanel = new MTMJPanel();
        obvjPanel = new OBVJPanel();
        rsijPanel = new RSIJPanel();
        stcjPanel = new STCJPanel();
        rocjPanel = new ROCJPanel();
        williamJPanel = new WilliamJPanel();
        voljPanel = new VOLJPanel();

        chartColourJPanel = new ChartColourJPanel(this.isTV_Mode3);
        ChartColourJPanel.ColorSchemeChangeListener colorSchemeChangeListener = new ChartColourJPanel.ColorSchemeChangeListener() {

            public void colorSchemeChanged(int newSchemeID) {
                changeNewSchemeForSetup(newSchemeID);
            }
        };
        chartColourJPanel.addSchemeChangeListener(colorSchemeChangeListener);
        drawerSetupPane = new DrawerSetupPanel();
        
        editModeSetupJPanel = new EditModeSetupJPanel();

        showSetupPanel = new ShowSetupPanel();
        cardLayout = new CardLayout();

        jScrollPane1 = new javax.swing.JScrollPane();

        JTree1 = new javax.swing.JTree();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();

        setName("ChartSetJPanel");

        jScrollPane1.setName("jScrollPane1");
        this.setLayout(new BorderLayout());

        jPanel1.setName("jPanel1");
        jPanel2.setName("jPanel2");

        jScrollPane1.setName("jScrollPane1");

        DefaultMutableTreeNode treeNode1 = new DefaultMutableTreeNode("root");
        DefaultMutableTreeNode treeNode2 = new DefaultMutableTreeNode("一般設定");
        treeNode1.add(treeNode2);
        treeNode2 = new DefaultMutableTreeNode("图表颜色");
        treeNode1.add(treeNode2);

        treeNode2 = new DefaultMutableTreeNode("技術指標");
        DefaultMutableTreeNode treeNode3 = new DefaultMutableTreeNode("SMA移動平均線");
        treeNode2.add(treeNode3);
        treeNode3 = new DefaultMutableTreeNode("Bollinger Band 保力加通道");
        treeNode2.add(treeNode3);
        // treeNode3 = new DefaultMutableTreeNode("%B/BW BB 保力加通道");
        //
        // treeNode2.add(treeNode3);
        treeNode3 = new DefaultMutableTreeNode("SAR 拋物線");
        treeNode2.add(treeNode3);
        // treeNode3 = new DefaultMutableTreeNode("Volume 成交量");
        // treeNode2.add(treeNode3);
        // treeNode3 = new DefaultMutableTreeNode("Turnover 成交金额");
        // treeNode2.add(treeNode3);
        treeNode3 = new DefaultMutableTreeNode("DMI 趨向指標");
        treeNode2.add(treeNode3);
        treeNode3 = new DefaultMutableTreeNode("Envelopes 信封");
        treeNode2.add(treeNode3);
        // treeNode3 = new DefaultMutableTreeNode("Fibonacci Ratio 黄金比率");
        // treeNode2.add(treeNode3);
        treeNode3 = new DefaultMutableTreeNode("MACD 移動平均匯聚背馳指標");
        treeNode2.add(treeNode3);
        treeNode3 = new DefaultMutableTreeNode("MTM 動量指標");
        treeNode2.add(treeNode3);
        treeNode3 = new DefaultMutableTreeNode("ROC 變動速度指標");
        treeNode2.add(treeNode3);
        treeNode3 = new DefaultMutableTreeNode("OBV 淨值成交量");
        treeNode2.add(treeNode3);
        treeNode3 = new DefaultMutableTreeNode("RSI 相對強弱指數");
        treeNode2.add(treeNode3);
        treeNode3 = new DefaultMutableTreeNode("STC 隨機指數");
        treeNode2.add(treeNode3);
        treeNode3 = new DefaultMutableTreeNode("William %R 威廉指數");
        treeNode2.add(treeNode3);
        treeNode3 = new DefaultMutableTreeNode("VOL 成交量");
        treeNode2.add(treeNode3);

        treeNode1.add(treeNode2);
        treeNode2 = new DefaultMutableTreeNode("画图设定");
        treeNode1.add(treeNode2);

        if(this.isTV_Mode3) { 
	        treeNode2 = new DefaultMutableTreeNode("顯示設定");
	        treeNode1.add(treeNode2);
        }
        
        JTree1.setModel(new DefaultTreeModel(treeNode1));
        JTree1.setName("abc");
        JTree1.setRootVisible(false);
        JTree1.expandRow(2);
        jScrollPane1.setViewportView(JTree1);

        jScrollPane1.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.gray));
        jScrollPane1.setPreferredSize(new Dimension((int)(218*autoResizeRatio), (int)(430*autoResizeRatio)));
        JTree1.setPreferredSize(new Dimension((int)(200*autoResizeRatio), (int)(65*autoResizeRatio)));
        JTree1.addTreeSelectionListener(new TreeSelectionListener() {

            public void valueChanged(TreeSelectionEvent e) {
                jTreeValueChanged(e);
            }

        });
        JTree1.setToggleClickCount(0);
        JTree1.setRowHeight((int)(20*autoResizeRatio));
        JTree1.setBackground(new Color(240, 240, 240));
        JTree1.setCellRenderer(new DefaultTreeCellRenderer() {
            @Override
            public Component getTreeCellRendererComponent(JTree tree, Object value, boolean sel, boolean expanded,
                    boolean leaf, int row, boolean hasFocus) {
                Component comm = super.getTreeCellRendererComponent(tree, value, sel, expanded, leaf, row, hasFocus);
                setIcon(null);
                setBackgroundSelectionColor(Color.WHITE);
                setBackgroundNonSelectionColor(new Color(240, 240, 240));

                setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0));
                
//                Font font = SystemProperty.getSystemFont();
//                titleLabel.setFont(new Font(font.getName(), Font.BOLD, (int)((font.getSize() + 1)*autoResizeRatio)));
                
               Font treeFont4=SystemProperty.getSystemFont();
                setFont(new Font(treeFont4.getName(),Font.PLAIN,(int)((treeFont4.getSize()+1)*autoResizeRatio)));
                setForeground(new Color(27, 71, 154));
                return comm;
            }

            private static final long serialVersionUID = 1L;
        });
        jButton1 = new JButton();
        recoverDefaultColorBtn = new JButton();
        resetSizeBtn = new JButton();
        jButton2 = new JButton();
        jButton2.setMaximumSize(new Dimension((int)(60*autoResizeRatio), (int)(25*autoResizeRatio)));
        jButton2.setMinimumSize(new Dimension((int)(60*autoResizeRatio), (int)(25*autoResizeRatio)));
        jButton2.setPreferredSize(new Dimension((int)(60*autoResizeRatio), (int)(25*autoResizeRatio)));
        
        jButton3 = new JButton();
        jButton3.setMaximumSize(new Dimension((int)(75*autoResizeRatio), (int)(25*autoResizeRatio)));
        jButton3.setMinimumSize(new Dimension((int)(75*autoResizeRatio), (int)(25*autoResizeRatio)));
        jButton3.setPreferredSize(new Dimension((int)(75*autoResizeRatio), (int)(25*autoResizeRatio)));
        
        jButton4 = new JButton();
        jButton4.setMaximumSize(new Dimension((int)(63*autoResizeRatio), (int)(25*autoResizeRatio)));
        jButton4.setMinimumSize(new Dimension((int)(63*autoResizeRatio), (int)(25*autoResizeRatio)));
        jButton4.setPreferredSize(new Dimension((int)(63*autoResizeRatio), (int)(25*autoResizeRatio)));
        jButton1.setName("jButton1");
        jButton2.setName("jButton2");
        jButton3.setName("jButton3");
        jButton4.setName("jButton4");
        Font treeFont3=SystemProperty.getSystemFont();
//        setFont(new Font(treeFont3.getName(),Font.PLAIN,(int)((treeFont3.getSize()+1)*autoResizeRatio)));
        jButton1.setFont(new Font(treeFont3.getName(),Font.BOLD,(int)((treeFont3.getSize()-2)*autoResizeRatio)));
        jButton2.setFont(new Font(treeFont3.getName(),Font.BOLD,(int)((treeFont3.getSize()-2)*autoResizeRatio)));
        jButton3.setFont(new Font(treeFont3.getName(),Font.BOLD,(int)((treeFont3.getSize()-2)*autoResizeRatio)));
        jButton4.setFont(new Font(treeFont3.getName(),Font.BOLD,(int)((treeFont3.getSize()-2)*autoResizeRatio)));
        recoverDefaultColorBtn.setFont(new Font(treeFont3.getName(),Font.BOLD,(int)((treeFont3.getSize()-2)*autoResizeRatio)));
        resetSizeBtn.setFont(new Font(treeFont3.getName(),Font.BOLD,(int)((treeFont3.getSize()-2)*autoResizeRatio)));
        

        JPanel jPanel3 = new javax.swing.JPanel();
        jPanel3.setLayout(new FlowLayout(FlowLayout.RIGHT, 2, 15));
        jPanel3.add(jButton2);
        jPanel3.add(jButton3);
        jPanel3.add(jButton4);  //Error is here. 
        jPanel3.add(new JLabel(" "));

        JPanel jPanel4 = new javax.swing.JPanel();
        jPanel4.setLayout(new FlowLayout(FlowLayout.CENTER, 2, 15));
        jPanel4.setPreferredSize(new Dimension((int)(405*autoResizeRatio), (int)(jPanel4.getHeight()*autoResizeRatio)));

        jButton1.setMaximumSize(new Dimension((int)(125*autoResizeRatio), (int)(25*autoResizeRatio)));
        jButton1.setMinimumSize(new Dimension((int)(125*autoResizeRatio), (int)(25*autoResizeRatio)));
        jButton1.setPreferredSize(new Dimension((int)(125*autoResizeRatio), (int)(25*autoResizeRatio)));

        recoverDefaultColorBtn.setMaximumSize(new Dimension((int)(125*autoResizeRatio), (int)(25*autoResizeRatio)));
        recoverDefaultColorBtn.setMinimumSize(new Dimension((int)(125*autoResizeRatio), (int)(25*autoResizeRatio)));
        recoverDefaultColorBtn.setPreferredSize(new Dimension((int)(125*autoResizeRatio), (int)(25*autoResizeRatio)));

        resetSizeBtn.setMaximumSize(new Dimension((int)(148*autoResizeRatio), (int)(25*autoResizeRatio)));
        resetSizeBtn.setMinimumSize(new Dimension((int)(148*autoResizeRatio), (int)(25*autoResizeRatio)));
        resetSizeBtn.setPreferredSize(new Dimension((int)(148*autoResizeRatio), (int)(25*autoResizeRatio)));

        jPanel4.add(jButton1);
        jPanel4.add(recoverDefaultColorBtn);
        jPanel4.add(resetSizeBtn);

         
        
        jPanel1.setLayout(cardLayout);
        jPanel1.add(generalSetupJPanel, "generalSetup");
        jPanel1.add(smajPanel, "sma");
        jPanel1.add(bbjPanel, "bb");
        jPanel1.add(bBWJPanel, "bbw");
        jPanel1.add(sarPanel, "sar");
        jPanel1.add(envjPanel, "env");
        jPanel1.add(dmijPanel, "dmi");
        jPanel1.add(macdjPanel, "macd");
        jPanel1.add(mtmjPanel, "mtm");
        jPanel1.add(obvjPanel, "obv");
        jPanel1.add(rsijPanel, "rsi");
        jPanel1.add(stcjPanel, "stc");
        jPanel1.add(rocjPanel, "roc");
        jPanel1.add(voljPanel, "vol");

        jPanel1.add(chartColourJPanel, "chartColour");
        jPanel1.add(drawerSetupPane, "drawingSetup");
        
        if(isTV_Mode3) {
        	jPanel1.add(showSetupPanel, "showSetup");
        }
        
        jPanel1.add(editModeSetupJPanel, "editModeSetup");

        jPanel1.add(williamJPanel, "william");

        jPanel2.setBackground(new Color(239, 251, 254));
        jPanel3.setBackground(new Color(239, 251, 254));
        jPanel4.setBackground(new Color(239, 251, 254));

        
        jPanel2.setBorder(BorderFactory.createEtchedBorder());
        
        jPanel2.setPreferredSize(new Dimension((int)((jPanel2.getWidth())*autoResizeRatio), (int)(50*autoResizeRatio)));
        
        jPanel2.setLayout(new BorderLayout());
        
        jPanel2.add(jPanel4, BorderLayout.WEST);// Rokcy
        
        jPanel2.add(jPanel3, BorderLayout.CENTER); // Rocky

        
        this.add(jScrollPane1, BorderLayout.WEST);
        this.add(jPanel1, BorderLayout.CENTER);
        
        this.add(jPanel2, BorderLayout.SOUTH);

        jButton1.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {
                defaultAction();
            }
        });

        recoverDefaultColorBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                restoreDefaultColor();
            }
        });

        resetSizeBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                resetSizeAction();
            }
        });

        jButton2.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {
                if (sarPanel.CheckData() && smajPanel.CheckData() && smajPanel.CheckData() && bbjPanel.CheckData()
                        && envjPanel.CheckData() && dmijPanel.CheckData() && macdjPanel.CheckData()
                        && mtmjPanel.CheckData() && rsijPanel.CheckData() && stcjPanel.CheckData()
                        && williamJPanel.CheckData() && rocjPanel.CheckData() && voljPanel.CheckData()) {
                    okAction();
                }
            }
        });
        jButton3.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {
                cancelAction();

            }
        });
        jButton4.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (sarPanel.CheckData() && smajPanel.CheckData() && smajPanel.CheckData() && bbjPanel.CheckData()
                        && envjPanel.CheckData() && dmijPanel.CheckData() && macdjPanel.CheckData()
                        && mtmjPanel.CheckData() && rsijPanel.CheckData() && stcjPanel.CheckData()
                        && williamJPanel.CheckData() && rocjPanel.CheckData() && voljPanel.CheckData()) {
                    storeAction();
                }
            }
        });
        changeText();
    }

    private void resetSizeAction() {
        this.firePropertyChange(EVENT_RESET_SIZE, "", "resetSize");
    }

    protected void changeNewSchemeForSetup(int newSchemeID) {
        // save last setup on panel to model
        DataModel model = getDataModelFromUI();

        // apply model with new color scheme to setup panel
        model.setChartColorTheme(newSchemeID);
        setModeltoPanel(model);
    }

    protected DataModel getDataModelFromUI() {
        DataModel model = new DataModel();
        model.getDarkChartColorConfig().setValue(oldModel.getDarkChartColorConfig());
        model.getLightChartColorConfig().setValue(oldModel.getLightChartColorConfig());
        model.setChartColorTheme(oldModel.getChartColorTheme());
        chartColourJPanel.setData2Model(model);
		

		
        //if(isTV_Mode3) 
        {
        	showSetupPanel.setData2Model(model);
        }
		
        drawerSetupPane.setData2Model(model);
        editModeSetupJPanel.setData2Model(model);
        generalSetupJPanel.setData2Model(model);
        bBWJPanel.setData2Model(model);
        bbjPanel.setData2Model(model);
        dmijPanel.setData2Model(model);
        envjPanel.setData2Model(model);
        macdjPanel.setData2Model(model);
        mtmjPanel.setData2Model(model);
        obvjPanel.setData2Model(model);
        rocjPanel.setData2Model(model);
        rsijPanel.setData2Model(model);
        sarPanel.setData2Model(model);
        smajPanel.setData2Model(model);
        stcjPanel.setData2Model(model);
        williamJPanel.setData2Model(model);
        voljPanel.setData2Model(model);
        return model;
    }

    private void changeText() {
        jButton1.setText(SystemProperty.getResource(this.getName() + "." + this.jButton1.getName() + ".text"));
        jButton2.setText(SystemProperty.getResource(this.getName() + "." + this.jButton2.getName() + ".text"));
        jButton3.setText(SystemProperty.getResource(this.getName() + "." + this.jButton3.getName() + ".text"));
        jButton4.setText(SystemProperty.getResource(this.getName() + "." + this.jButton4.getName() + ".text"));
        
        recoverDefaultColorBtn.setText(SystemProperty.getResource("ChartPanel.RestoreDefaultColorBtnText"));
        resetSizeBtn.setText(SystemProperty.getResource("ChartPanel.ResetSizeBtnText"));
        
        String[] treeNodeText = {
                SystemProperty.getResource(this.getName() + ".JTreeNode0.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode1.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode16.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode2.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode3.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode4.text"),
                // SystemProperty.getResource(this.getName() + ".JTreeNode5.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode6.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode7.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode8.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode9.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode10.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode11.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode12.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode13.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode14.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode15.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode18.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode17.text"), 
                SystemProperty.getResource(this.getName() + ".JTreeNode17B.text")
                };
        JTree1.setCellRenderer(new DefaultTreeCellRenderer() {
            /**
			 * 
			 */
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTreeCellRendererComponent(JTree tree, Object value, boolean sel, boolean expanded,
                    boolean leaf, int row, boolean hasFocus) {
                if (isHiddenGeneralSetup && row == 0) {
                    return new JLabel();
                }
                Component comm = super.getTreeCellRendererComponent(tree, value, sel, expanded, leaf, row, hasFocus);
                setIcon(null);
                setBackgroundSelectionColor(Color.WHITE);
                setBackgroundNonSelectionColor(new Color(240, 240, 240));

                setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0));
                // new Font("新细明体", Font.PLAIN, 14)
//                setFont(SystemProperty.getSystemFont());
                Font treeFont3=SystemProperty.getSystemFont();
                setFont(new Font(treeFont3.getName(),Font.PLAIN,(int)((treeFont3.getSize()+1)*autoResizeRatio)));
                setForeground(new Color(27, 71, 154));
                return comm;
            }
        });
        index = 0;
        visitAllNodes((TreeNode) JTree1.getModel().getRoot(), treeNodeText);
        JTree1.setRootVisible(false);
        selectPath();
    }

    public void selectPath() {
        if (isHiddenGeneralSetup) {
            JTree1.setSelectionPath(JTree1.getPathForRow(1));
        } else {
            JTree1.setSelectionPath(JTree1.getPathForRow(0));
        }
    }

    private void visitAllNodes(TreeNode _node, String[] treeNodeText) {
        DefaultMutableTreeNode node = (DefaultMutableTreeNode) _node;
        node.setUserObject(treeNodeText[index]);
        ++index;
        if (node.getChildCount() >= 0) {
            for (Enumeration e = node.children(); e.hasMoreElements();) {
                TreeNode n = (TreeNode) e.nextElement();
                // TreePath path = node.pathByAddingChild(n);
                visitAllNodes(n, treeNodeText);
            }
        }
    }

    private DataModel oldModel;
    private boolean isNeedFire = true;

    public void setModeltoPanel(DataModel model) {
        oldModel = model;
        chartColourJPanel.setData2Panel(model);
		
      
		
        showSetupPanel.setData2Panel(model);
        
	  
        drawerSetupPane.setData2Panel(model);
        editModeSetupJPanel.setData2Panel(model);
        generalSetupJPanel.setData2Panel(model);
        bBWJPanel.setData2Panel(model);
        bbjPanel.setData2Panel(model);
        dmijPanel.setData2Panel(model);
        envjPanel.setData2Panel(model);
        macdjPanel.setData2Panel(model);
        mtmjPanel.setData2Panel(model);
        obvjPanel.setData2Panel(model);
        rocjPanel.setData2Panel(model);
        rsijPanel.setData2Panel(model);
        sarPanel.setData2Panel(model);
        smajPanel.setData2Panel(model);
        stcjPanel.setData2Panel(model);
        williamJPanel.setData2Panel(model);
        voljPanel.setData2Panel(model);
    }

    private void restoreDefaultColor() {
        DataModel defaultModel = SystemProperty.getDefaultModel();
        DataModel newModel = getDataModelFromUI();
        newModel.getLightChartColorConfig().setValue(defaultModel.getLightChartColorConfig());
        newModel.getDarkChartColorConfig().setValue(defaultModel.getDarkChartColorConfig());
        newModel.setChartColorTheme(oldModel.getChartColorTheme());
        

        StyleBean style_el = new StyleBean(EllipseAnnotation.getClassID(), 0);
        StyleBean.clearStyle(style_el);
        StyleBean style_ll = new StyleBean(LevelLineAnnotation.getClassID(), 0);
        StyleBean.clearStyle(style_ll);
        
        
        
//        newModel.isBoldTILineByCheckBox = null;
//        System.err.println("newModel.getBoldTILine="  + newModel.isBoldTILine());
        //newModel.setBoldTILine(false);
        
        setModeltoPanel(newModel);
        
       // this.firePropertyChange(EVENT_OK_CLICK, "", modeltemp);
        //okAction();
    }

    private void defaultAction() {
        DataModel model = SystemProperty.getDefaultModel(this.isTV_Mode3);
        if(!this.isTV_Mode3) { // Added by Rocky , switch between normal chart and TV3 chart. 
        	model.setTv3ShowStyle(oldModel.getTv3ShowStyle());
        }
        
        final DataModel oldDataModle = oldModel;
        chartColourJPanel.setData2Panel(model);
        
        if(this.isTV_Mode3) {
        	model.setChartColorTheme(DataModel.COLOR_THEME_DARK);
        	// Poey said Rsi chart only show one line on system default
        }
        
        showSetupPanel.setData2Panel(model);
        
        drawerSetupPane.setData2Panel(model);
        editModeSetupJPanel.setData2Panel(model);
        generalSetupJPanel.setData2Panel(model);
        bBWJPanel.setData2Panel(model);
        bbjPanel.setData2Panel(model);
        dmijPanel.setData2Panel(model);
        envjPanel.setData2Panel(model);
        macdjPanel.setData2Panel(model);
        mtmjPanel.setData2Panel(model);
        obvjPanel.setData2Panel(model);
        rocjPanel.setData2Panel(model);
        rsijPanel.setData2Panel(model);
        sarPanel.setData2Panel(model);
        smajPanel.setData2Panel(model);
        stcjPanel.setData2Panel(model);
        williamJPanel.setData2Panel(model);
        voljPanel.setData2Panel(model);
        DataModel newModel = getDataModelFromUI();
        newModel.getLightChartColorConfig().setValue(oldDataModle.getLightChartColorConfig());
        newModel.getDarkChartColorConfig().setValue(oldDataModle.getDarkChartColorConfig());
        newModel.setChartColorTheme(model.getChartColorTheme());
        newModel.setGchart(oldDataModle.getGchart());
        newModel.isBoldTILineByCheckBox = null; 
        newModel.setBoldTILine(false);
        setModeltoPanel(newModel);
        this.firePropertyChange(EVENT_DEFAULT_TITLE, "", newModel);
    }

    private void okAction() {
        DataModel model = new DataModel();
        model.getDarkChartColorConfig().setValue(oldModel.getDarkChartColorConfig());
        model.getLightChartColorConfig().setValue(oldModel.getLightChartColorConfig());
        model.setChartColorTheme(oldModel.getChartColorTheme());
        chartColourJPanel.setData2Model(model);
        
        showSetupPanel.setData2Model(model);
        
        
		

		
        drawerSetupPane.setData2Model(model);
        editModeSetupJPanel.setData2Model(model);
        generalSetupJPanel.setData2Model(model);
        bBWJPanel.setData2Model(model);
        bbjPanel.setData2Model(model);
        dmijPanel.setData2Model(model);
        envjPanel.setData2Model(model);
        macdjPanel.setData2Model(model);
        mtmjPanel.setData2Model(model);
        obvjPanel.setData2Model(model);
        rocjPanel.setData2Model(model);
        rsijPanel.setData2Model(model);
        sarPanel.setData2Model(model);
        smajPanel.setData2Model(model);
        stcjPanel.setData2Model(model);
        williamJPanel.setData2Model(model);
        voljPanel.setData2Model(model);
        DataModel modeltemp = model;
        this.firePropertyChange(EVENT_OK_CLICK, "", modeltemp);
        
        saveStyle(model);
    
    }

    private void saveStyle(DataModel model){
        if(this.isTV_Mode3) {
	        if(model.getChartColorTheme() == model.COLOR_THEME_DARK ) {
		    	Color colorLevel = model.getColorLevel();
		    	Color colorText =  model.getColorTextItem();
		    	
		    	// System.err.println("--colorLevel=" + colorLevel);
		    	// System.err.println("--colorText=" + colorText);
		    	
		       	// getDrawCfg
//		    	StyleBean style_level = StyleBean.getDrawCfg(LevelLineAnnotation.getClassID(), ResManager.DARK_COLOR_STYLE);
//		    	if(style_level != null) {
//		    		style_level.paint = colorLevel;
//		    		style_level.bgOrFill= colorLevel;
//		    	}
		    	
		    	
		    	int animotionTime = chartColourJPanel.getSliderValue();
		    	
		    	CombinedChartDataPanel.setAnimotionTime(animotionTime);
		    	
		    	StyleBean style_ani = StyleBean.getDrawCfg(ResManager.Animation_Time_Key, ResManager.DARK_COLOR_STYLE);
		    	if(style_ani == null) {
		    		style_ani = new StyleBean(ResManager.Animation_Time_Key, animotionTime);
		    	}
		    	
		    	style_ani.width = animotionTime;
		    	StyleBean.saveStyle(style_ani);
	        }
        }
    }
    
    private void cancelAction() {
        this.firePropertyChange(EVENT_CANCEL_CLICK, "", "Cancel");
    }

    public void storeButtonClick() {
    	// storeAction();
    	jButton4.doClick();
    }
    
    
    private void storeAction() {
        DataModel model = new DataModel();
        model.getDarkChartColorConfig().setValue(oldModel.getDarkChartColorConfig());
        model.getLightChartColorConfig().setValue(oldModel.getLightChartColorConfig());
        model.setChartColorTheme(oldModel.getChartColorTheme());
        
	
        
        chartColourJPanel.setData2Model(model);
        
        showSetupPanel.setData2Model(model);
        
		// showSetupPanel.setData2Model(model);
		
        drawerSetupPane.setData2Model(model);
        editModeSetupJPanel.setData2Model(model);
        generalSetupJPanel.setData2Model(model);
        bBWJPanel.setData2Model(model);
        bbjPanel.setData2Model(model);
        dmijPanel.setData2Model(model);
        envjPanel.setData2Model(model);
        macdjPanel.setData2Model(model);
        mtmjPanel.setData2Model(model);
        obvjPanel.setData2Model(model);
        rocjPanel.setData2Model(model);
        rsijPanel.setData2Model(model);
        sarPanel.setData2Model(model);
        smajPanel.setData2Model(model);
        stcjPanel.setData2Model(model);
        williamJPanel.setData2Model(model);
        voljPanel.setData2Model(model);
        DataModel modetemp = model;
        // DataModel.setStoreModel(model);
        this.firePropertyChange(EVENT_STORE_CLICK, "", modetemp);
        
        saveStyle(model);
    }

    private void jTreeValueChanged(javax.swing.event.TreeSelectionEvent evt) {
        DefaultMutableTreeNode selectedNode = (DefaultMutableTreeNode) JTree1.getLastSelectedPathComponent();// 返回最后选定的节点

        Object obj = selectedNode.getUserObject();
        String[] treeNodeText = { SystemProperty.getResource(this.getName() + ".JTreeNode0.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode1.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode2.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode3.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode4.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode5.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode6.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode7.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode8.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode9.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode10.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode11.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode12.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode13.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode14.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode15.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode18.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode16.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode17.text"),
                SystemProperty.getResource(this.getName() + ".JTreeNode17B.text"),
                };
        if (evt.getOldLeadSelectionPath() != null) {
            DefaultMutableTreeNode selectedOldNode = (DefaultMutableTreeNode) evt.getOldLeadSelectionPath()
                    .getLastPathComponent();
            Object oldobj = selectedOldNode.getUserObject();
            if (oldobj.equals(treeNodeText[1])) {
            } else if (oldobj.equals(treeNodeText[19])) {

            } else if (oldobj.equals(treeNodeText[17])) {

            } else if (oldobj.equals(treeNodeText[16])) {
                if (!voljPanel.CheckData()) {
                    JTree1.setSelectionPath(evt.getOldLeadSelectionPath());
                    return;
                }
            } else if (oldobj.equals(treeNodeText[3])) {
                if (!smajPanel.CheckData()) {
                    JTree1.setSelectionPath(evt.getOldLeadSelectionPath());
                    return;
                }
            } else if (oldobj.equals(treeNodeText[4])) {
                if (!bbjPanel.CheckData()) {
                    JTree1.setSelectionPath(evt.getOldLeadSelectionPath());
                    return;
                }
            } else if (oldobj.equals(treeNodeText[6])) {
                if (!sarPanel.CheckData()) {
                    JTree1.setSelectionPath(evt.getOldLeadSelectionPath());
                    return;
                }
            } else if (oldobj.equals(treeNodeText[8])) {
                if (!envjPanel.CheckData()) {
                    JTree1.setSelectionPath(evt.getOldLeadSelectionPath());
                    return;
                }

            } else if (oldobj.equals(treeNodeText[7])) {
                if (!dmijPanel.CheckData()) {
                    JTree1.setSelectionPath(evt.getOldLeadSelectionPath());
                    return;
                }
            } else if (oldobj.equals(treeNodeText[9])) {
                if (!macdjPanel.CheckData()) {
                    JTree1.setSelectionPath(evt.getOldLeadSelectionPath());
                    return;
                }

            } else if (oldobj.equals(treeNodeText[10])) {
                if (!mtmjPanel.CheckData()) {
                    JTree1.setSelectionPath(evt.getOldLeadSelectionPath());
                    return;
                }
            } else if (oldobj.equals(treeNodeText[12])) {

            } else if (oldobj.equals(treeNodeText[13])) {
                if (!rsijPanel.CheckData()) {
                    JTree1.setSelectionPath(evt.getOldLeadSelectionPath());
                    return;
                }
            } else if (oldobj.equals(treeNodeText[14])) {
                if (!stcjPanel.CheckData()) {
                    JTree1.setSelectionPath(evt.getOldLeadSelectionPath());
                    return;
                }
            } else if (oldobj.equals(treeNodeText[15])) {
                if (!williamJPanel.CheckData()) {
                    JTree1.setSelectionPath(evt.getOldLeadSelectionPath());
                    return;
                }
            } else if (oldobj.equals(treeNodeText[11])) {
                if (!rocjPanel.CheckData()) {
                    JTree1.setSelectionPath(evt.getOldLeadSelectionPath());
                    return;
                }
                // } else if (oldobj.equals(treeNodeText[12])) {
                // if (!voljPanel.CheckData()) {
                // JTree1.setSelectionPath(evt.getOldLeadSelectionPath());
                // return;
                // }
            } else {
                // JOptionPane.showMessageDialog(this, selectedNode.toString());
            }

        }
        if (obj.equals(treeNodeText[1])) {
            cardLayout.show(jPanel1, "generalSetup");
            this.firePropertyChange("changeTitle", "", treeNodeText[1]);
        } else if (obj.equals(treeNodeText[17])) {
            cardLayout.show(jPanel1, "chartColour");
            this.firePropertyChange("changeTitle", "", treeNodeText[17]);
        } else if (obj.equals(treeNodeText[16])) {
            cardLayout.show(jPanel1, "vol");
            this.firePropertyChange("changeTitle", "", treeNodeText[16]);
        } else if (obj.equals(treeNodeText[3])) {
            cardLayout.show(jPanel1, "sma");
            this.firePropertyChange("changeTitle", "", treeNodeText[3]);
        } else if (obj.equals(treeNodeText[4])) {
            cardLayout.show(jPanel1, "bb");
            this.firePropertyChange("changeTitle", "", treeNodeText[4]);
            // } else if (obj.equals(treeNodeText[5])) {
            // cardLayout.show(jPanel1, "bbw");
            // this.firePropertyChange("changeTitle", "", treeNodeText[5]);
        } else if (obj.equals(treeNodeText[6])) {
            cardLayout.show(jPanel1, "sar");
            this.firePropertyChange("changeTitle", "", treeNodeText[6]);
        } else if (obj.equals(treeNodeText[8])) {
            cardLayout.show(jPanel1, "env");
            this.firePropertyChange("changeTitle", "", treeNodeText[8]);
        } else if (obj.equals(treeNodeText[7])) {
            cardLayout.show(jPanel1, "dmi");
            this.firePropertyChange("changeTitle", "", treeNodeText[7]);
        } else if (obj.equals(treeNodeText[9])) {
            cardLayout.show(jPanel1, "macd");
            this.firePropertyChange("changeTitle", "", treeNodeText[9]);
        } else if (obj.equals(treeNodeText[10])) {
            cardLayout.show(jPanel1, "mtm");
            this.firePropertyChange("changeTitle", "", treeNodeText[10]);
        } else if (obj.equals(treeNodeText[12])) {
            cardLayout.show(jPanel1, "obv");
            this.firePropertyChange("changeTitle", "", treeNodeText[12]);
        } else if (obj.equals(treeNodeText[13])) {
            cardLayout.show(jPanel1, "rsi");
            this.firePropertyChange("changeTitle", "", treeNodeText[13]);
        } else if (obj.equals(treeNodeText[14])) {
            cardLayout.show(jPanel1, "stc");
            this.firePropertyChange("changeTitle", "", treeNodeText[14]);
        } else if (obj.equals(treeNodeText[15])) {
            this.firePropertyChange("changeTitle", "", treeNodeText[15]);
            cardLayout.show(jPanel1, "william");
        } else if (obj.equals(treeNodeText[11])) {
            cardLayout.show(jPanel1, "roc");
            this.firePropertyChange("changeTitle", "", treeNodeText[11]);
            // } else if (obj.equals(treeNodeText[17])) {
            // cardLayout.show(jPanel1, "editModeSetup");
            // this.firePropertyChange("changeTitle", "", treeNodeText[17]);
        } else if (obj.equals(treeNodeText[2])) {
            cardLayout.show(jPanel1, "sma");
            this.firePropertyChange("changeTitle", "", treeNodeText[3]);
        } else if (obj.equals(treeNodeText[18])) {
            cardLayout.show(jPanel1, "drawingSetup");
            this.firePropertyChange("changeTitle", "", treeNodeText[18]);
        } else if (obj.equals(treeNodeText[19])) {
            cardLayout.show(jPanel1, "showSetup");
            this.firePropertyChange("changeTitle", "", treeNodeText[19]);
        } else {
            // JOptionPane.showMessageDialog(this, selectedNode.toString());
        }

    }

    public void changeLanguage(int style) {
        SystemProperty.setLanguage(style);
        
        chartColourJPanel.changeText();
        showSetupPanel.changeText();
        drawerSetupPane.changeText();
        editModeSetupJPanel.changeText();
        generalSetupJPanel.changeText();
        bBWJPanel.changeText();
        bbjPanel.changeText();
        dmijPanel.changeText();
        envjPanel.changeText();
        macdjPanel.changeText();
        mtmjPanel.changeText();
        obvjPanel.changeText();
        rocjPanel.changeText();
        rsijPanel.changeText();
        sarPanel.changeText();
        smajPanel.changeText();
        stcjPanel.changeText();
        williamJPanel.changeText();
        voljPanel.changeText();
        this.changeText();
    }
    
    public void removeSmaCheckBox() {
        smajPanel.removeCheckBox();
    }

    public void hiddenGeneralSetup() {
        isHiddenGeneralSetup = true;
        chartColourJPanel.disableBoldLineFunction();
    }

}
