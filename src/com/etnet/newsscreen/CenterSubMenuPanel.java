package com.etnet.newsscreen;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.event.TreeExpansionEvent;
import javax.swing.event.TreeExpansionListener;
import javax.swing.event.TreeWillExpandListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.ExpandVetoException;
import javax.swing.tree.TreeSelectionModel;

import com.etnet.client.IQController;
import com.etnet.storage.iqstorage.NewsStorage;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.ui.ResManager;

/**
 * @classname : CenterSubMenuPanel.java
 * @author : chris
 * @version :
 * @data : 2010-5-19
 */
public class CenterSubMenuPanel extends JPanel implements TreeExpansionListener, TreeWillExpandListener {
    NewsScreen parent;

    /** The panel with 2 buttons */
    private ShadePanel buttonPanel = new ShadePanel();
    private MyLabel chiJl = new MyLabel();
    private MyLabel engJl = new MyLabel();

    private MyLabel chiJl_EX = new MyLabel();
    private MyLabel engJl_EX = new MyLabel();

    private MyLabel comJl = new MyLabel();
    private MyLabel tipsJl = new MyLabel();

    /** The panel with the JTree */
    private JScrollPane treeJsp = new JScrollPane();
    private JPanel treePanel = new JPanel();
    private CenterTree tree = new CenterTree();

    private DefaultMutableTreeNode etNewsTreeNode;
    private DefaultMutableTreeNode etNewsTreeNode_EN;
    private DefaultMutableTreeNode tipTreeNode;
    private DefaultMutableTreeNode commTreeNode;
    private DefaultMutableTreeNode rumourTreeNode;
    private DefaultMutableTreeNode exTreeNode;
    private DefaultMutableTreeNode exTreeNode_EN;

    private Map<String, Set<String>> etNewsNodes = new LinkedHashMap<String, Set<String>>();
    private Map<String, Set<String>> etNewsNodes_EN = new LinkedHashMap<String, Set<String>>();
    private Map<String, Set<String>> tipNodes = new LinkedHashMap<String, Set<String>>();
    private Map<String, Set<String>> commNodes = new LinkedHashMap<String, Set<String>>();
    private Map<String, Set<String>> rumourNodes = new LinkedHashMap<String, Set<String>>();
    private Map<String, Set<String>> exNodes = new LinkedHashMap<String, Set<String>>();
    private Map<String, Set<String>> exNodes_EN = new LinkedHashMap<String, Set<String>>();
    double autoResizeRatio = IQController.monitorRatio;

    private DefaultTreeModel treeModel = new DefaultTreeModel(etNewsTreeNode);

    public CenterSubMenuPanel(NewsScreen parent) {
        this.parent = parent;
        init();
    }

    public void init() {
        initUI();
        initNodeMap();
        initTrees();
        setFont();
        setText();
        setColor();
    }

    public void initUI() {
        this.setLayout(new BorderLayout());
        this.add(buttonPanel, BorderLayout.NORTH);
        this.add(treeJsp, BorderLayout.CENTER);
        buttonPanel.setPreferredSize(new Dimension((int)(150*autoResizeRatio), (int)(22*autoResizeRatio)));
        buttonPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.BLACK));
        buttonPanel.setLayout(null);
        buttonPanel.add(chiJl);
        buttonPanel.add(engJl);
        buttonPanel.add(chiJl_EX);
        buttonPanel.add(engJl_EX);
        buttonPanel.add(chiJl_EX);
        buttonPanel.add(engJl_EX);
        buttonPanel.add(comJl);
        buttonPanel.add(tipsJl);
        chiJl.setBounds((int)(4*autoResizeRatio), (int)(2*autoResizeRatio), (int)(40*autoResizeRatio), (int)(17*autoResizeRatio));
        engJl.setBounds((int)(50*autoResizeRatio), (int)(2*autoResizeRatio), (int)(40*autoResizeRatio), (int)(17*autoResizeRatio));
        chiJl_EX.setBounds((int)(4*autoResizeRatio), (int)(2*autoResizeRatio), (int)(40*autoResizeRatio), (int)(17*autoResizeRatio));
        engJl_EX.setBounds((int)(50*autoResizeRatio), (int)(2*autoResizeRatio), (int)(40*autoResizeRatio), (int)(17*autoResizeRatio));
        comJl.setBounds((int)(4*autoResizeRatio), (int)(2*autoResizeRatio), (int)(40*autoResizeRatio), (int)(17*autoResizeRatio));
        tipsJl.setBounds((int)(50*autoResizeRatio), (int)(2*autoResizeRatio), (int)(40*autoResizeRatio), (int)(17*autoResizeRatio));
//        chiJl.setBorder(BorderFactory.createLineBorder(Color.red));
//        chiJl.setVerticalAlignment(SwingConstants.EAST);
//        chiJl.setHorizontalAlignment(SwingConstants.CENTER);
        chiJl_EX.setVisible(false);
        
        engJl_EX.setVisible(false);
        comJl.setVisible(false);
        tipsJl.setVisible(false);
        chiJl.addMouseListener(parent);
        chiJl.setName(NewsStorage.ETNET_NEWS);
        engJl.addMouseListener(parent);
        engJl.setName(NewsStorage.EN_ETNET_NEWS);
        chiJl_EX.addMouseListener(parent);
        chiJl_EX.setName(NewsStorage.HKEX_NEWS);
        engJl_EX.addMouseListener(parent);
        engJl_EX.setName(NewsStorage.EN_HKEX_NEWS);
        comJl.addMouseListener(parent);
        comJl.setName(NewsStorage.COMMENTARY);
        tipsJl.addMouseListener(parent);
        tipsJl.setName(NewsStorage.TIPS);
    
        treeJsp.setPreferredSize(new Dimension(150, 490));
        treeJsp.setViewportView(treePanel);
        treeJsp.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        treePanel.add(tree);
        treePanel.setLayout(new FlowLayout(FlowLayout.LEFT, (int)(5*autoResizeRatio), (int)(5*autoResizeRatio)));
        tree.addTreeExpansionListener(this);
        tree.addTreeWillExpandListener(this);
        parent.setTree(tree);
        // tree.setPreferredSize(new Dimension(117, 470));
    }

    public void initNodeMap() {
        etNewsTreeNode = new DefaultMutableTreeNode();
        etNewsTreeNode_EN = new DefaultMutableTreeNode();
        tipTreeNode = new DefaultMutableTreeNode();
        commTreeNode = new DefaultMutableTreeNode();
        rumourTreeNode = new DefaultMutableTreeNode();
        exTreeNode = new DefaultMutableTreeNode();
        Set<String> hotSet = null;
        if (parent.getCategoryMap(NewsStorage.ETNET_NEWS) != null
                && parent.getCategoryMap(NewsStorage.ETNET_NEWS).get(NewsStorage.HOT_TOPICS) != null) {
            hotSet = new TreeSet<String>(parent.getCategoryMap(NewsStorage.ETNET_NEWS).get(NewsStorage.HOT_TOPICS));
        }
        etNewsNodes.put(NewsStorage.ALL_ETN, null);
        etNewsNodes.put(NewsStorage.EDITOR_CHOICE, null);
        etNewsNodes.put(NewsStorage.HOT_TOPICS, hotSet);
        etNewsNodes.put(NewsStorage.ASHARE_NEWS, null);
        etNewsNodes.put(NewsStorage.MARKET_TREND, null);
        etNewsNodes.put(NewsStorage.HK_Economy, null);
        etNewsNodes.put(NewsStorage.CHINA_NEWS, null);
        etNewsNodes.put(NewsStorage.BLOCK_TRADE, null);
        etNewsNodes.put(NewsStorage.RESULT_AN, null);
        etNewsNodes.put(NewsStorage.RESEARCH_RE, null);
        etNewsNodes.put(NewsStorage.MACRO_ECON, null);
        etNewsNodes.put(NewsStorage.COMPANY_NEWS, null);
        etNewsNodes.put(NewsStorage.PROPERTY_BUSINESS, null);
        etNewsNodes.put(NewsStorage.IPO, null);
        etNewsNodes.put(NewsStorage.ETF, null);
        etNewsNodes.put(NewsStorage.WARRANT_CBBC, null);
        etNewsNodes.put(NewsStorage.FOREX_METALS, null);

        // etNewsNodes_EN = parent.getCategoryMap(NewsStorage.EN_ETNET_NEWS);
        etNewsNodes_EN.put(NewsStorage.ALL_ETE, null);
        etNewsNodes_EN.put(NewsStorage.EN_MARKET_TREND, null);
        etNewsNodes_EN.put(NewsStorage.EN_HK_Economy, null);
        etNewsNodes_EN.put(NewsStorage.EN_CHINA_NEWS, null);
        etNewsNodes_EN.put(NewsStorage.EN_BLOCK_TRADE, null);
        etNewsNodes_EN.put(NewsStorage.EN_RESULT_AN, null);
        etNewsNodes_EN.put(NewsStorage.EN_RESEARCH_RE, null);
        etNewsNodes_EN.put(NewsStorage.EN_MACRO_ECON, null);
        etNewsNodes_EN.put(NewsStorage.EN_COMPANY_NEWS, null);
        etNewsNodes_EN.put(NewsStorage.EN_PROPERTY_BUSINESS, null);
        etNewsNodes_EN.put(NewsStorage.EN_IPO, null);
        etNewsNodes_EN.put(NewsStorage.EN_ETF, null);
        etNewsNodes_EN.put(NewsStorage.EN_WARRANT_CBBC, null);
        etNewsNodes_EN.put(NewsStorage.EN_FOREX_METALS, null);

        Set<String> set = DataLoadScreen.getTipsMap().keySet();
        List<String> tipList = new Vector<String>(set);
        List<String> tipNameList = new Vector<String>();
        for (int i = 0; i < tipList.size(); i++) {
            tipNameList.add(DataLoadScreen.getTipsName(tipList.get(i)));
        }
        TCComparator comparator = new TCComparator();
        Collections.sort(tipNameList, comparator);
        // Collections.sort(tipNameList);
        tipNodes.put(NewsStorage.ALL_TIPS, null);
        tipNodes.put("\u77f3\u93e1\u6cc9", null);
        tipNodes.put("\u6881\u696d\u8c6a", null);
        for (int i = 0; i < tipNameList.size(); i++) {
            tipNodes.put(tipNameList.get(i), null);
        }

        ArrayList<String> comList = new ArrayList<String>(parent.getCommList());
        Collections.sort(comList, comparator);
        commNodes.put(NewsStorage.ALL_EXPERT, null);
        commNodes.put("\u77f3\u93e1\u6cc9", null);
        commNodes.put("\u6881\u696d\u8c6a", null);
        for (int i = 0; i < comList.size(); i++) {
            commNodes.put(comList.get(i), null);
        }

        // Set<String> rumourSet = new LinkedHashSet<String>();
        // rumourSet.add(NewsStorage.RUMOUR);
        // rumourSet.add(NewsStorage.YUGANG);
        // rumourNodes.put(NewsStorage.ALL_RUMOUR, rumourSet);
        rumourNodes.put(NewsStorage.ALL_RUMOUR, null);
        rumourNodes.put(NewsStorage.SUBRUMOUR, null);
        rumourNodes.put(NewsStorage.YUGANG, null);

        exNodes.put(NewsStorage.ALL_HK_CHI, null);
        exNodes.put(NewsStorage.EXCHANGE_NEWS, null);
        exNodes.put(NewsStorage.LISTING_NEWS, null);
        exNodes.put(NewsStorage.GEM_NEWS, null);

        exNodes_EN.put(NewsStorage.ALL_HK_ENG, null);
        exNodes_EN.put(NewsStorage.EN_EXCHANGE_NEWS, null);
        exNodes_EN.put(NewsStorage.EN_LISTING_NEWS, null);
        exNodes_EN.put(NewsStorage.EN_GEM_NEWS, null);

    }

    public void initTrees() {
        etNewsTreeNode = initTree(etNewsNodes);
        etNewsTreeNode_EN = initTree(etNewsNodes_EN);
        tipTreeNode = initTree(tipNodes);
        commTreeNode = initTree(commNodes);
        rumourTreeNode = initTree(rumourNodes);
        exTreeNode = initTree(exNodes);
        exTreeNode_EN = initTree(exNodes_EN);
        canExpand = true;
        treeModel.setRoot(etNewsTreeNode);
        tree.setModel(treeModel);
        tree.setRootVisible(false);
        tree.setShowsRootHandles(false);
        tree.expandTree();
        tree.setEditable(false);
        tree.getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);

        tree.addTreeSelectionListener(parent);
        canExpand = false;
    }

    /** Set the map to node */
    public DefaultMutableTreeNode initTree(Map<String, Set<String>> nodes) {
        canExpand = true;
        DefaultMutableTreeNode node = new DefaultMutableTreeNode();
        if (nodes == null)
            return null;
        Iterator<String> firstNodes = nodes.keySet().iterator();
        for (int i = 0; firstNodes.hasNext(); i++) {
            String firstNodeString = firstNodes.next();
            // if ((type.equals(NewsStorage.COMMENTARY) && firstNodeString.equals(NewsStorage.ALL_EXPERT))
            // || !type.equals(NewsStorage.COMMENTARY)) {
            DefaultMutableTreeNode firstNode = new DefaultMutableTreeNode(firstNodeString);

            node.add(firstNode);
            Set<String> secNodeStrings = nodes.get(firstNodeString);
            // if ((firstNodeString.equals(NewsStorage.HOT_TOPICS) || firstNodeString.equals(NewsStorage.ALL_RUMOUR) ||
            // firstNodeString
            // .equals(NewsStorage.ALL_EXPERT))
            // && secNodeStrings != null) {
            if (secNodeStrings != null) {
                Iterator<String> iterator = secNodeStrings.iterator();
                for (int j = 0; iterator.hasNext(); j++) {
                    firstNode.add(new DefaultMutableTreeNode(iterator.next()));
                }
            }

            // }
        }
        // if(type.equals(NewsStorage.COMMENTARY)){
        // System.out.println(firstNodeString);
        // }
        // }
        tree.setModel(treeModel);
        tree.setRootVisible(false);
        tree.expandTree();
        tree.setEditable(false);
        canExpand = false;
        return node;

    }

    public void changeState(int state) {
        treeJsp.getVerticalScrollBar().setValue(0);
        buttonPanel.setVisible(true);
        chiJl.setVisible(false);
        engJl.setVisible(false);
        chiJl_EX.setVisible(false);
        engJl_EX.setVisible(false);
        comJl.setVisible(false);
        tipsJl.setVisible(false);
        chiJl.setPressed(false);
        engJl.setPressed(false);
        chiJl_EX.setPressed(false);
        engJl_EX.setPressed(false);
        comJl.setPressed(false);
        tipsJl.setPressed(false);
        switch (state) {
        case NewsScreen.STATE_ETNEWS_CHI:
            parent.setIsChiNews(true);
            chiJl.setVisible(true);
            engJl.setVisible(true);
            chiJl.setPressed(true);
            // etNewsNodes = parent.getCategoryMap(NewsStorage.ETNET_NEWS);
            // etNewsTreeNode = initTree(etNewsNodes, NewsStorage.ETNET_NEWS);
            Set<String> hotSet = null;
            if (parent.getCategoryMap(NewsStorage.ETNET_NEWS) != null
                    && parent.getCategoryMap(NewsStorage.ETNET_NEWS).get(NewsStorage.HOT_TOPICS) != null) {
                hotSet = new HashSet<String>(parent.getCategoryMap(NewsStorage.ETNET_NEWS).get(NewsStorage.HOT_TOPICS));
            }
            etNewsNodes.put(NewsStorage.HOT_TOPICS, hotSet);
            etNewsTreeNode = initTree(etNewsNodes);

            treeModel.setRoot(etNewsTreeNode);
            break;
        case NewsScreen.STATE_ETNEWS_ENG:
            parent.setIsChiNews(false);
            chiJl.setVisible(true);
            engJl.setVisible(true);
            engJl.setPressed(true);
            // etNewsNodes = parent.getCategoryMap(NewsStorage.EN_ETNET_NEWS);
            // etNewsTreeNode = initTree(etNewsNodes, NewsStorage.EN_ETNET_NEWS);
            treeModel.setRoot(etNewsTreeNode_EN);
            break;
        case NewsScreen.STATE_TIPS:
            tipsJl.setVisible(true);
            comJl.setVisible(true);
            tipsJl.setPressed(true);
            // tipNodes = parent.getCategoryMap(NewsStorage.TIPS);
            // tipTreeNode = initTree(tipNodes, NewsStorage.TIPS);
            treeModel.setRoot(tipTreeNode);
            break;
        case NewsScreen.STATE_COMMENTARY:
            tipsJl.setVisible(true);
            comJl.setVisible(true);
            comJl.setPressed(true);

            ArrayList<String> comList = new ArrayList<String>(parent.getCommList());
            TCComparator comparator = new TCComparator();
            Collections.sort(comList, comparator);
            commNodes.put(NewsStorage.ALL_EXPERT, null);
            commNodes.put("\u77f3\u93e1\u6cc9", null);
            commNodes.put("\u6881\u696d\u8c6a", null);
            for (int i = 0; i < comList.size(); i++) {
                commNodes.put(comList.get(i), null);
            }
            commTreeNode = initTree(commNodes);
            treeModel.setRoot(commTreeNode);
            break;
        case NewsScreen.STATE_RUMOUR:
            buttonPanel.setVisible(false);
            // rumourNodes = parent.getCategoryMap(NewsStorage.ALL_RUMOUR);
            treeModel.setRoot(rumourTreeNode);
            break;
        case NewsScreen.STATE_HKEX_CHI:
            parent.setIsChiNews(true);
            chiJl_EX.setVisible(true);
            engJl_EX.setVisible(true);
            chiJl_EX.setPressed(true);
            // exNodes = parent.getCategoryMap(NewsStorage.HKEX_NEWS);
            // exTreeNode = initTree(exNodes, NewsStorage.HKEX_NEWS);
            treeModel.setRoot(exTreeNode);
            break;
        case NewsScreen.STATE_HKEX_ENG:
            parent.setIsChiNews(false);
            chiJl_EX.setVisible(true);
            engJl_EX.setVisible(true);
            engJl_EX.setPressed(true);
            // exNodes = parent.getCategoryMap(NewsStorage.EN_HKEX_NEWS);
            // exTreeNode = initTree(exNodes, NewsStorage.EN_HKEX_NEWS);
            treeModel.setRoot(exTreeNode_EN);
            break;
        case NewsScreen.STATE_NEWS_SEARCH:
            treeModel.setRoot(new DefaultMutableTreeNode());
            break;
        case NewsScreen.STATE_MY_NEWS:
            treeModel.setRoot(new DefaultMutableTreeNode());
            break;
        }
        // tree.setRootVisible(false);
        canExpand = true;
        tree.expandTree();
        canExpand = false;
        tree.setEditable(false);
    }

    public void setColor() {
        treePanel.setBackground(ResManager.getColor("TreeBGColor"));
        buttonPanel.setBackground(ResManager.getColor("NewsBarBGColor"));
        chiJl.setForeground(ResManager.getColor("NewsScreen.TextColor"));
        engJl.setForeground(ResManager.getColor("NewsScreen.TextColor"));
        chiJl_EX.setForeground(ResManager.getColor("NewsScreen.TextColor"));
        engJl_EX.setForeground(ResManager.getColor("NewsScreen.TextColor"));
        comJl.setForeground(ResManager.getColor("NewsScreen.TextColor"));
        tipsJl.setForeground(ResManager.getColor("NewsScreen.TextColor"));
        buttonPanel.setTopColor(ResManager.getColor("NewsTopColor"));
        buttonPanel.setBottomColor(ResManager.getColor("NewsBottomColor"));
    }

    public void setFont() {
        chiJl.setFont(ResManager.getFont("TreeMenuFont",autoResizeRatio));
        engJl.setFont(ResManager.getFont("TreeMenuFont",autoResizeRatio));
        chiJl_EX.setFont(ResManager.getFont("TreeMenuFont",autoResizeRatio));
        engJl_EX.setFont(ResManager.getFont("TreeMenuFont",autoResizeRatio));
        comJl.setFont(ResManager.getFont("TreeMenuFont",autoResizeRatio));
        tipsJl.setFont(ResManager.getFont("TreeMenuFont",autoResizeRatio));
    }

    // private JLabel chiJl = new JLabel("中文");
    // private JLabel engJl = new JLabel("英文");
    //
    // private JLabel chiJl_EX = new JLabel("中文");
    // private JLabel engJl_EX = new JLabel("英文");
    //
    // private JLabel comJl = new JLabel(NewsStorage.COMMENTARY);
    // private JLabel tipsJl = new JLabel(NewsStorage.TIPS);

    public void setText() {
        chiJl.setText(ResManager.getText("NewsScreen.Chi"));
        engJl.setText(ResManager.getText("NewsScreen.Eng"));
        chiJl_EX.setText(ResManager.getText("NewsScreen.Chi"));
        engJl_EX.setText(ResManager.getText("NewsScreen.Eng"));
        comJl.setText(ResManager.getText("NewsScreen.Commentary"));
        tipsJl.setText(ResManager.getText("NewsScreen.Tips"));
    }

    boolean canExpand = true;

    public void treeWillExpand(TreeExpansionEvent e) throws ExpandVetoException {
        if (!canExpand)
            throw new ExpandVetoException(e);
    }

    // Required by TreeWillExpandListener interface.
    public void treeWillCollapse(TreeExpansionEvent e) throws ExpandVetoException {
        if (!canExpand)
            throw new ExpandVetoException(e);
    }

    // Required by TreeExpansionListener interface.
    public void treeExpanded(TreeExpansionEvent e) {
    }

    // Required by TreeExpansionListener interface.
    public void treeCollapsed(TreeExpansionEvent e) {
    }
}
