package com.etnet.ui.componets;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.AlphaComposite;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

import com.etnet.client.Parameters;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.singlequote.StockSelectionTabPanel;

public class IQTabbedPane extends IQPanel implements Resizable {
    public static final int TOP_STYLE = 0;
    public static final int RIGHT_STYLE = 1;
    public static final int RIGHT_RECTANGLE_STYLE = 2;

    private Color tabBgColor = new Color(238, 238, 238);
    private Color highlightLineColor = Color.WHITE;

    private Color unselectedTabBgColor = new Color(215, 211, 212);
    private Color unselectedTabFgColor = Color.BLACK;
    private Color unselectedTabBorderColor = Color.GRAY;

    private Color selectedTabFromColor = new Color(228, 228, 228);
    private Color selectedTabToColor = Color.WHITE;
    private Color selectedTabFgColor = new Color(60, 164, 203);
    private Color selectedTabBorderColor = Color.LIGHT_GRAY;
    private Color selectedTabBgColor = new Color(228, 228, 228);
    private Color tabSplitLineColor = new Color(119, 119, 119);

    private Color shadowFromColor = new Color(204, 204, 204);
    private Color shadowToColor = Color.BLACK;

    private Point selectedStartPoint = new Point(0, 0);
    private Point selectedEndPoint = new Point(0, 0);

    private Point shadowStartPoint = new Point(0, 0);
    private Point shadowEndPoint = new Point(0, 0);

    private int currStyle = TOP_STYLE;
    private int language = ResManager.TC;
    protected Font baseFont;
    private double divideRatio = 0.05D;
    private TabHeader tabHeader;
    private JPanel contentPanel;

    private CardLayout cardLayout;
    private final Map<String[], Component> titleToComponentMap = new HashMap<String[], Component>();
    private ArrayList<String[]> titlesList = new ArrayList<String[]>();

    /************************************************************************/
    private final Map<TabPanel, String[]> tabToTitleMap = new HashMap<TabPanel, String[]>();
    private final Map<TabPanel, Rectangle> tabToRectMap = new HashMap<TabPanel, Rectangle>();
    private List<TabPanel> enableTabList = new ArrayList<TabPanel>();

    private boolean isSeparated = false;

    private StockSelectionTabPanel stockSelectionTab;
    private Color aDTabFromColor = new Color(228, 228, 228);
    private Color aDTabSelectFromColor = new Color(215, 211, 212);
    private Color aDTabFgColor = Color.BLACK;
    private Color aDTabSelectFgColor = new Color(60, 164, 203);
    private Color aDTabBorderColor = Color.GRAY;
    private Color aDTabSelectBorderColor = Color.LIGHT_GRAY;
    private Color aDTabHighLightColor = Color.WHITE;
    private Color aDTabSelectHighLightColor = Color.WHITE;

    private boolean isNarrowHeader = false;

    public boolean isSeparated() {
        return isSeparated;
    }

    public void setSeparated(boolean isSeparated) {
        this.isSeparated = isSeparated;
    }

    public List<TabPanel> getEnableTabList() {
        return enableTabList;
    }

    public void setEnableTabList(List<TabPanel> enableTabList) {
        this.enableTabList = enableTabList;
    }

    private TabPanel currSelectedTab = null;

    public TabPanel getCurrSelectedTab() {
        return currSelectedTab;
    }

    public void setCurrSelectedTab(TabPanel currSelectedTab) {
        this.currSelectedTab = currSelectedTab;
        cardLayout.show(contentPanel, currSelectedTab.getClass().getName());
    }

    public void addTab(TabPanel tab, String[] title) {
        if ((tab != null) && ((title != null) && (title.length == 3))) {
            tabToTitleMap.put(tab, title);
            contentPanel.add(tab.getClass().getName(), tab);
        } else {
            // System.err.println("[" + this.getClass().getSimpleName() + "] addTab method occur err !");
        }
    }

    /************************************************************************/

    public IQTabbedPane() {
        this(IQTabbedPane.TOP_STYLE, false, false);
    }

    public IQTabbedPane(int style) {
        this(style, false, false);
    }

    public IQTabbedPane(int style, boolean isSeparated, boolean isNarrowHeader) {
        this.isSeparated = isSeparated;
        this.currStyle = style;
        this.isNarrowHeader = isNarrowHeader;
        this.createGUI();
    }

    public IQTabbedPane(boolean isSeparated) {
        this(IQTabbedPane.TOP_STYLE, isSeparated, false);
    }

    private void createGUI() {
        if (isNarrowHeader)
            tabHeader = new narrowTabHeader();
        else
            tabHeader = new TabHeader();
        tabHeader.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                Object obj = e.getSource();
                TabHeader tp = (TabHeader) obj;
                tp.doMouseAction(e.getX(), e.getY());
            }
        });
        tabHeader.setPreferredSize(new Dimension(400, 30));
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        this.ajustLayout();
    }

    public void addTab(String[] title, Component comp) {
        titleToComponentMap.put(title, comp);
        contentPanel.add(title[title.length - 1], comp);
        titlesList.add(title);

        String[] currTitle = titlesList.get(tabHeader.selectedIdx);
        if (currTitle == title) {
            this.switchTab(tabHeader.selectedIdx);
        }
    }

    private void ajustLayout() {
        double[][] layoutSize = null;
        TableLayout tableLayout = null;

        this.removeAll();

        if (isSeparated) {
            layoutSize = new double[][] { { TableLayout.FILL }, { TableLayout.FILL } };
            tableLayout = new TableLayout(layoutSize);
            setLayout(tableLayout);
            this.add(contentPanel, "0, 0");
        } else {
            switch (currStyle) {
            case TOP_STYLE: {
                layoutSize = new double[][] { { TableLayoutConstants.FILL, 0.2 },
                        { divideRatio, TableLayoutConstants.FILL } };
                tableLayout = new TableLayout(layoutSize);
                setLayout(tableLayout);
                this.add(tabHeader, "0, 0, 1, 0");
                this.add(contentPanel, "0, 1, 1, 1");
                break;
            }
            case RIGHT_STYLE: {
                layoutSize = new double[][] { { TableLayoutConstants.FILL, divideRatio }, { TableLayoutConstants.FILL } };
                tableLayout = new TableLayout(layoutSize);
                setLayout(tableLayout);
                this.add(tabHeader, "1, 0");
                this.add(contentPanel, "0, 0");
                break;
            }
            default: {
                layoutSize = new double[][] { { TableLayoutConstants.FILL, 0.2 },
                        { divideRatio, TableLayoutConstants.FILL } };
                tableLayout = new TableLayout(layoutSize);
                setLayout(tableLayout);
                this.add(tabHeader, "0, 0, 1, 0");
                this.add(contentPanel, "0, 1, 1, 1");
            }
                break;
            }
        }

        this.revalidate();
        this.repaint();
    }

    public void regFieldsToScreen(boolean bSubmit) {
        this.getActivePanel().regFieldsToScreen(bSubmit);
    }

    @Override
    public void clearData() {
        for (TabPanel tab : tabToTitleMap.keySet()) {
            tab.clearData();
        }
    }

    public void setColor() {
        for (TabPanel tab : tabToTitleMap.keySet()) {
            tab.setColor();
        }
    }

    public void setFont() {
        for (TabPanel tab : tabToTitleMap.keySet()) {
            tab.setFont();
        }
    }

    public void setText() {
        for (TabPanel tab : tabToTitleMap.keySet()) {
            tab.setText();
        }
    }

    public void setLanguage(int language) {
        this.language = language;
        this.repaint();
    }

    public int getLanguage() {
        return language;
    }

    public Font getBaseFont() {
        return baseFont;
    }

    public void setBaseFont(Font baseFont) {
        this.baseFont = baseFont;
    }

    public void setDivideRatio(double divideRatio) {
        this.divideRatio = divideRatio;
        this.ajustLayout();
    }

    public void setSelectedIndex(int idx) {
        if ((0 <= idx) && (idx < titlesList.size())) {
            switchTab(idx);
        }
    }

    public void setColors(Color tabBgColor, Color unselectedTabFgColor, Color selectedTabFgColor) {
        this.selectedTabFgColor = selectedTabFgColor;
    }

    public void setColors(Color tabBgColor, Color highlightLineColor, Color unselectedTabBgColor,
            Color unselectedTabFgColor, Color unselectedTabBorderColor, Color selectedTabFromColor,
            Color selectedTabFgColor, Color selectedTabBorderColor, Color shadowFromColor) {
        this.tabBgColor = tabBgColor;
        this.highlightLineColor = highlightLineColor;

        this.unselectedTabBgColor = unselectedTabBgColor;
        this.unselectedTabFgColor = unselectedTabFgColor;
        this.unselectedTabBorderColor = unselectedTabBorderColor;

        // this.selectedTabFromColor = selectedTabFromColor;
        // this.selectedTabToColor = Color.WHITE;//
        this.selectedTabFromColor = selectedTabFromColor;
        this.selectedTabToColor = selectedTabFromColor;

        this.selectedTabFgColor = selectedTabFgColor;
        this.selectedTabBorderColor = selectedTabBorderColor;

        this.shadowFromColor = new Color(shadowFromColor.getRed(), shadowFromColor.getGreen(), shadowFromColor
                .getBlue(), 0);
        this.shadowToColor = shadowFromColor;
        // this.shadowFromColor = shadowFromColor;
        // this.shadowToColor = Color.BLACK;
        if (Parameters.isAD) {
            aDTabFromColor = ResManager.getColor("AdTabBG");
            aDTabSelectFromColor = ResManager.getColor("AdTabSelectBG");
            aDTabFgColor = ResManager.getColor("AdTabFG");
            aDTabSelectFgColor = ResManager.getColor("AdTabSelectFG");
            aDTabBorderColor = ResManager.getColor("AdTabBorder");
            aDTabSelectBorderColor = ResManager.getColor("AdTabSelectBorder");
            aDTabHighLightColor = ResManager.getColor("AdTabHighlightLine");
            aDTabSelectHighLightColor = ResManager.getColor("AdTabSelectHighlightLine");
        }
    }

    public Color getTabBgColor() {
        return tabBgColor;
    }

    public void setTabBgColor(Color tabBgColor) {
        this.tabBgColor = tabBgColor;
    }

    public Color getUnselectedTabBgColor() {
        return unselectedTabBgColor;
    }

    public void setUnselectedTabBgColor(Color unselectedTabBgColor) {
        this.unselectedTabBgColor = unselectedTabBgColor;
    }

    public Color getUnselectedTabFgColor() {
        return unselectedTabFgColor;
    }

    public void setUnselectedTabFgColor(Color unselectedTabFgColor) {
        this.unselectedTabFgColor = unselectedTabFgColor;
    }

    public Color getSelectedTabFgColor() {
        return selectedTabFgColor;
    }

    public void setSelectedTabFgColor(Color selectedTabFgColor) {
        this.selectedTabFgColor = selectedTabFgColor;
    }

    public Color getSelectedTabBgColor() {
        return selectedTabBgColor;
    }

    public void setSelectedTabBgColor(Color selectedTabBgColor) {
        this.selectedTabBgColor = selectedTabBgColor;
    }

    public Color getTabSplitLineColor() {
        return tabSplitLineColor;
    }

    public void setTabSplitLineColor(Color tabSplitLineColor) {
        this.tabSplitLineColor = tabSplitLineColor;
    }

    public void removeAllTabs() {
        tabHeader.selectedIdx = 0;

        String[] title = null;
        Component comp = null;
        for (int i = 0; i < titlesList.size(); i++) {
            title = titlesList.get(i);
            comp = titleToComponentMap.get(title);
            contentPanel.remove(comp);
            // System.out.println("tt2-tt1 = " + (tt2 - tt1) + ", title[" + i + "] =" + title[0]);
            titleToComponentMap.remove(title);
            titlesList.remove(title);
        }

        titlesList.clear();
        titleToComponentMap.clear();
        contentPanel.removeAll();
        validate();
        this.repaint();
    }

    public void removeTab(String[] title) {
        this.removeTab(title, null);
    }

    public void removeTab(String[] title, Component comp) {
        if (titlesList.contains(title) == false) {
            return;
        }

        if (comp == null) {
            comp = titleToComponentMap.get(title);
        }
        titleToComponentMap.remove(title);
        contentPanel.remove(comp);
        titlesList.remove(title);

        validate();
        this.repaint();
    }

    public void switchTab(int newIdx) {
        String[] preTitle = titlesList.get(tabHeader.selectedIdx);
        String[] nextTitle = titlesList.get(newIdx);
        if (preTitle == nextTitle) {
            return;
        }

        IQPanel activePanel = getActivePanel();
        activePanel.inactive();

        tabHeader.selectedIdx = newIdx;
        tabHeader.repaint();

        activePanel = (IQPanel) titleToComponentMap.get(nextTitle);
        activePanel.active();
        cardLayout.show(contentPanel, nextTitle[nextTitle.length - 1]);
    }

    public void switchTab(TabPanel nextTab) {
        if ((nextTab != null) && (nextTab != currSelectedTab)) {
            IQPanel activePanel = getActivePanel();
            currSelectedTab = nextTab;
            tabHeader.repaint();
            if (activePanel != null) {
                activePanel.inactive();
            }
            cardLayout.show(contentPanel, nextTab.getClass().getName());
            nextTab.active();
        }
    }

    // add on 2010-9-7
    public void setActiveTab(TabPanel nextTab) {
        if ((nextTab != null) && (nextTab != currSelectedTab)) {
            IQPanel activePanel = getActivePanel();
            currSelectedTab = nextTab;
            tabHeader.repaint();
            if (activePanel != null) {
                activePanel.inactive();
            }
            cardLayout.show(contentPanel, nextTab.getClass().getName());
            // nextTab.active();

            // add on 2010-9-14
            nextTab.setActive(true);

        }
    }

    // public IQPanel getActivePanel()
    // {
    // String[] title = titlesList.get(tabHeader.selectedIdx);
    // IQPanel panel = (IQPanel) titleToComponentMap.get(title);
    // return panel;
    // }
    public IQPanel getActivePanel() {
        return currSelectedTab;
    }

    public TabPanel getActiveTabPanel() {
        return currSelectedTab;
    }

    // public TabPanel getActiveTabPanel() {
    // String[] title = titlesList.get(tabHeader.selectedIdx);
    // TabPanel tabPanel = (TabPanel) titleToComponentMap.get(title);
    // return tabPanel;
    // }

    class narrowTabHeader extends TabHeader {
        public narrowTabHeader() {
            super();
            leftGap = 6;
            rightGap = 5;
        }

    }

    class TabHeader extends JPanel {
        int selectedIdx = 0;
        int leftGap = 10;
        int rightGap = 10;
        int topGap = 3;
        int bottomGap = 3;
        Graphics g = null;

        // tab bottom shadow line height
        int shadowHeight = 5;

        public TabHeader() {
            super();
            setLayout(null);
            setBorder(BorderFactory.createEmptyBorder(2, 2, 0, 2));
        }

        // ----------------------------------------------------------
        private void calculateTabRect() {
            if (currStyle == IQTabbedPane.TOP_STYLE) {
                FontMetrics fm = g.getFontMetrics();
                int x = 5;
                int y = topGap;
                int w = 0;
                int h = this.getSize().height - topGap;

                tabToRectMap.clear();
                String[] title;
                String str = "";
                for (TabPanel tab : enableTabList) {
                    title = tabToTitleMap.get(tab);
                    str = title[language];
                    w = leftGap + fm.stringWidth(str) + rightGap;
                    Rectangle rect = new Rectangle();
                    rect.setBounds(x, y, w, h);
                    tabToRectMap.put(tab, rect);
                    x = x + w + -1;
                }

                // add on 2011-1-30
                if (isSeparated()) {
                    int totalWidth = 0;
                    for (Rectangle rect : tabToRectMap.values()) {
                        totalWidth = totalWidth + rect.width;
                    }
                    int gap = tabHeader.getWidth() - totalWidth - h;
                    if (gap > 0) {
                        for (Rectangle rect : tabToRectMap.values()) {
                            rect.x = gap + rect.x;
                        }
                    }
                }

            } else if (currStyle == IQTabbedPane.RIGHT_STYLE) {

                int topGap = 3;
                int bottomGap = 3;
                int topBlank = 0;
                int rightBlank = 5;

                FontMetrics fm = g.getFontMetrics();
                int x = 0;
                int y = topBlank;
                int w = this.getSize().width - rightBlank;
                int h = 0;

                String[] title;
                String str = "";
                tabToRectMap.clear();
                for (TabPanel tab : enableTabList) {
                    title = tabToTitleMap.get(tab);
                    str = title[language];
                    h = topGap + (fm.getAscent() * str.length()) + bottomGap;

                    if (language == ResManager.ENG) {

                        h = topGap + fm.stringWidth(str) + bottomGap;
                    }

                    Rectangle rect = new Rectangle();
                    rect.setBounds(x, y, w, h);
                    tabToRectMap.put(tab, rect);
                    y = y + h;
                }
            }
        }

        private void paintTab(Graphics2D g2, int width, int height, Rectangle rect, String title, TabPanel tab,
                boolean isSelected) {
            if (currStyle == IQTabbedPane.TOP_STYLE) {
                paintTab_1(g2, width, height, rect, title, tab, false);
            } else if (currStyle == IQTabbedPane.RIGHT_STYLE) {
                paintTab_2(g2, width, height, rect, title, tab, false);
            }
        }

        private void paintShadow(Graphics2D g2, int w, int h) {
            if (currStyle == IQTabbedPane.TOP_STYLE) {
                paintShadow_1(g2, w, h);
            } else if (currStyle == IQTabbedPane.RIGHT_STYLE) {
                paintShadow_2(g2, w, h);
            }
        }

        // ----------------------------------------------------------

        public void doMouseAction(int x, int y) {

            Set<TabPanel> keySet = tabToRectMap.keySet();
            for (TabPanel tab : keySet) {
                if (tabToRectMap.get(tab).contains(x, y)) {
                    switchTab(tab);
                    break;
                }
            }
        }

        @Override
        public void paint(Graphics g) {
            this.setBackground(tabBgColor);
            super.paint(g);
            if ((enableTabList == null) || (enableTabList.size() <= 0)) {
                return;
            }

            if (currStyle == IQTabbedPane.RIGHT_RECTANGLE_STYLE) {
                g.setFont(IQTabbedPane.this.getFont());
                this.paint_2((Graphics2D) g);
                return;
            }

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // g2.setFont(new Font(baseFont.getName(), baseFont.getStyle(), (int) (baseFont.getSize() *
            // TableLayout.ratio)));
            g2.setFont(IQTabbedPane.this.getFont());

            this.g = g2;
            int width = getSize().width;
            int height = getSize().height;

            this.calculateTabRect();

            String[] title;
            String str = "";
            Rectangle rect;
            TabPanel tab = null;
            for (int i = enableTabList.size() - 1; i >= 0; i--) {
                tab = enableTabList.get(i);
                if (tab == currSelectedTab) {
                    continue;
                }
                title = tabToTitleMap.get(tab);
                str = title[language];
                rect = tabToRectMap.get(tab);
                this.paintTab(g2, width, height, rect, str, tab, false);
            }
            // int x = leftGap;
            this.paintShadow(g2, width, height);

            title = tabToTitleMap.get(currSelectedTab);
            str = title[language];
            rect = tabToRectMap.get(currSelectedTab);
            if (currStyle == IQTabbedPane.TOP_STYLE) {
                paintTab_1(g2, width, height, rect, str, currSelectedTab, true);

                g2.setColor(selectedTabToColor);
                // g2.drawLine(0, height - 1, width, height - 1);
            } else if (currStyle == IQTabbedPane.RIGHT_STYLE) {
                paintTab_2(g2, width, height, rect, str, currSelectedTab, true);
            }
            // x = x + rect.width + leftGap;
        }

        private void paint_2(Graphics2D g2) {
            int width = getSize().width;
            int height = getSize().height;

            /* calculate tab rect */
            {
                int topGap = 10;
                int bottomGap = 5;
                int topBlank = 0;
                int rightBlank = 0;

                int splitLine = 2;

                FontMetrics fm = g2.getFontMetrics();
                int x = 0;
                int y = topBlank;
                int w = this.getSize().width - rightBlank;
                int h = 0;

                String[] title;
                String str = "";
                tabToRectMap.clear();
                for (TabPanel tab : enableTabList) {
                    title = tabToTitleMap.get(tab);
                    str = title[language];
                    h = topGap + (fm.getAscent() * str.length()) + bottomGap;

                    if (language == ResManager.ENG) {

                        h = topGap + fm.stringWidth(str) + bottomGap;
                    }

                    Rectangle rect = new Rectangle();
                    rect.setBounds(x, y, w, h);
                    tabToRectMap.put(tab, rect);
                    // y = y + h;
                    y = y + h + splitLine;
                }
            }

            /* paint tab */
            {
                String[] titles;
                String title = "";
                Rectangle rect;
                TabPanel tab = null;
                boolean isSelected = false;
                for (int i = enableTabList.size() - 1; i >= 0; i--) {
                    tab = enableTabList.get(i);
                    isSelected = (tab == currSelectedTab);
                    titles = tabToTitleMap.get(tab);
                    title = titles[language];
                    rect = tabToRectMap.get(tab);

                    int x = rect.x;
                    int y = rect.y;
                    int w = rect.width;
                    int h = rect.height;

                    g2.setColor(tabSplitLineColor);
                    g2.drawLine(x, y - 1, x + w, y - 1);

                    Color oldColor = g2.getColor();
                    Color textColor;

                    if (isSelected) {
                        textColor = selectedTabFgColor;
                        g2.setColor(selectedTabBgColor);

                        // g2.fillRect(x, y, rect.width, rect.height);
                        g2.fillRect(x, y - 1, rect.width, rect.height + 3);
                    } else {
                        textColor = unselectedTabFgColor;
                        g2.setColor(unselectedTabBgColor);
                        g2.fillRect(x, y, rect.width, rect.height);
                    }

                    FontMetrics fm = g2.getFontMetrics(g2.getFont());
                    g2.setColor(textColor);
                    int n = 0;
                    y = y + fm.getAscent() + 5;
                    String str = "";
                    int strWidth = 0;

                    if (language == ResManager.ENG) {
                        int tempX = x + (w - fm.getHeight()) / 2 + fm.getAscent() / 2;
                        int tempY = y - fm.getAscent();
                        str = title;
                        g2.rotate(90 * Math.PI / 180);
                        g2.drawString(str, tempY, -tempX);
                        g2.rotate(-90 * Math.PI / 180);
                    } else {
                        while (n < title.length()) {
                            str = title.substring(n, n + 1);
                            strWidth = fm.stringWidth(str);
                            g2.drawString(str, (w - strWidth) / 2, y);
                            y = y + fm.getAscent();
                            n++;
                        }
                    }
                    g2.setColor(oldColor);
                }
            }

        }

        private void paintShadow_1(Graphics2D g2, int w, int h) {
            shadowStartPoint.setLocation(0, h - shadowHeight);
            shadowEndPoint.setLocation(0, h);
            GradientPaint gp = new GradientPaint(shadowStartPoint, shadowFromColor, shadowEndPoint, shadowToColor, true);
            g2.setPaint(gp);
            Composite oldCompsite = g2.getComposite();
            // AlphaComposite ac = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.2f);
            AlphaComposite ac = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f);
            g2.setComposite(ac);
            g2.fillRect(0, h - shadowHeight, w, shadowHeight);
            g2.setComposite(oldCompsite);
        }

        private void paintShadow_2(Graphics2D g2, int w, int h) {
            shadowStartPoint.setLocation(shadowHeight, 0);
            shadowEndPoint.setLocation(0, 0);
            GradientPaint gp = new GradientPaint(shadowStartPoint, shadowFromColor, shadowEndPoint, shadowToColor, true);
            g2.setPaint(gp);
            // AlphaComposite ac = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.2f);
            AlphaComposite ac = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f);
            g2.setComposite(ac);
            g2.fillRect(0, 0, shadowHeight, h);
            ac = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f);
            g2.setComposite(ac);
        }

        private void paintTab_1(Graphics2D g2, int width, int height, Rectangle rect, String title, TabPanel tab,
                boolean isSelected) {
            int x = rect.x;
            int y = rect.y;
            int w = rect.width;
            int h = rect.height;
            int tabIndex = 0;
            Polygon tabRegion;

            // shape
            {
                int xp[] = { x, x, x + 2, x + w - 5, x + w - 1, x + w - 1 + (tabIndex == 0 || isSelected ? h / 2 : 0) };
                int yp[] = { y + h, y + 3, y + 1, y + 1, y + 3, y + h };
                int np = yp.length;
                tabRegion = new Polygon(xp, yp, np);
            }

            Color oldColor = g2.getColor();

            Color textColor = null;
            Color borderColor = null;
            Color highlightColor = null;

            if (isSelected) {
                // fill shape
                selectedStartPoint.setLocation(0, height - rect.height);
                selectedEndPoint.setLocation(0, height);
                GradientPaint g1 = null;
                if (tab == stockSelectionTab) {
                    highlightColor = aDTabSelectHighLightColor;
                    borderColor = aDTabSelectBorderColor;
                    textColor = aDTabSelectFgColor;
                    g1 = new GradientPaint(selectedStartPoint, aDTabSelectFromColor, selectedEndPoint,
                            aDTabSelectFromColor, false);
                } else {
                    highlightColor = highlightLineColor;
                    borderColor = selectedTabBorderColor;
                    textColor = selectedTabFgColor;
                    g1 = new GradientPaint(selectedStartPoint, selectedTabFromColor, selectedEndPoint,
                            selectedTabToColor, false);
                }

                g2.setPaint(g1);
                g2.fill(tabRegion);

                // draw shape
                g.setColor(borderColor);
                g2.draw(tabRegion);
            } else {
                if (tab == stockSelectionTab) {
                    highlightColor = aDTabHighLightColor;
                    textColor = aDTabFgColor;
                    borderColor = aDTabBorderColor;

                    // fill shape
                    g2.setPaint(aDTabFromColor);
                    g2.fill(tabRegion);

                    // draw shape
                    g.setColor(borderColor);
                    g2.draw(tabRegion);
                } else {
                    highlightColor = highlightLineColor;
                    textColor = unselectedTabFgColor;
                    borderColor = unselectedTabBorderColor;

                    // fill shape
                    g2.setPaint(unselectedTabBgColor);
                    g2.fill(tabRegion);

                    // draw shape
                    g.setColor(borderColor);
                    g2.draw(tabRegion);
                }

            }

            // draw high light line
            g2.setColor(highlightColor);
            g2.drawLine(x + 2, y + 2, x + w - 5, y + 2);

            FontMetrics fm = g2.getFontMetrics(g2.getFont());
            int strHeight = fm.getAscent() + fm.getDescent(); // fm.getHeight();
            int ascent = fm.getAscent();

            g2.setColor(textColor);
            g2.drawString(title, x + 10, (h - strHeight) / 2 + ascent + topGap);
            g2.setColor(oldColor);
        }

        private void paintTab_2(Graphics2D g2, int width, int height, Rectangle rect, String title, TabPanel tab,
                boolean isSelected) {
            int x = rect.x;
            int y = rect.y;
            int w = rect.width;
            int h = rect.height;
            int tabIndex = 0;
            Polygon tabRegion;

            // shape
            {
                int xp[] = { x, x + w - 3, x + w - 1, x + w - 1, x + w - 3, x };
                int yp[] = { y, y, y + 2, y + h - 5, y + h - 1, y + h - 1 + (tabIndex == 0 || isSelected ? w / 2 : 0) };
                int np = yp.length;
                tabRegion = new Polygon(xp, yp, np);
            }

            Color oldColor = g2.getColor();

            Color textColor = null;
            Color borderColor = null;
            Color highlightColor = null;

            if (isSelected) {
                // fill shape
                Point p1 = new Point(width - rect.width, 0);
                Point p2 = new Point(0, 0);
                GradientPaint g1 = null;
                if (tab == stockSelectionTab) {
                    highlightColor = aDTabSelectHighLightColor;
                    textColor = aDTabSelectFgColor;
                    borderColor = aDTabSelectBorderColor;
                    g1 = new GradientPaint(p1, aDTabSelectFromColor, p2, aDTabSelectFromColor, false);
                } else {
                    highlightColor = highlightLineColor;
                    textColor = selectedTabFgColor;
                    borderColor = selectedTabBorderColor;
                    g1 = new GradientPaint(p1, selectedTabFromColor, p2, selectedTabToColor, false);
                }
                g2.setPaint(g1);
                g2.fill(tabRegion);

                // draw shape
                g.setColor(borderColor);
                g2.draw(tabRegion);
            } else {
                if (tab == stockSelectionTab) {
                    highlightColor = aDTabHighLightColor;
                    textColor = aDTabFgColor;
                    borderColor = aDTabBorderColor;

                    // fill shape
                    g2.setPaint(aDTabFromColor);
                    g2.fill(tabRegion);

                    // draw shape
                    g.setColor(borderColor);
                    g2.draw(tabRegion);
                } else {
                    highlightColor = highlightLineColor;
                    textColor = unselectedTabFgColor;
                    borderColor = unselectedTabBorderColor;

                    // fill shape
                    g2.setPaint(unselectedTabBgColor);
                    g2.fill(tabRegion);

                    // draw shape
                    g.setColor(borderColor);
                    g2.draw(tabRegion);
                }

            }

            // draw high light line
            g2.setColor(highlightColor);
            g2.drawLine(x + w - 2, y + 2, x + w - 2, y + h - 5);

            FontMetrics fm = g2.getFontMetrics(g2.getFont());
            g2.setColor(textColor);
            int n = 0;
            y = y + fm.getAscent() + 5;
            String str = "";
            int strWidth = 0;

            if (language == ResManager.ENG) {
                int tempX = x + (w - fm.getHeight()) / 2 + fm.getAscent() / 2;
                int tempY = y - fm.getAscent();
                str = title;
                // System.out.println("x = " + x + ", y = " + y);
                g2.rotate(90 * Math.PI / 180);
                g2.drawString(str, tempY, -tempX);
                g2.rotate(-90 * Math.PI / 180);
            } else {
                while (n < title.length()) {
                    str = title.substring(n, n + 1);
                    strWidth = fm.stringWidth(str);
                    g2.drawString(str, (w - strWidth) / 2, y);
                    y = y + fm.getAscent();
                    n++;
                }
            }
            g2.setColor(oldColor);
        }
    }

    public void setCurrStyle(int currStyle) {
        this.currStyle = currStyle;
        this.ajustLayout();
    }

    public TabHeader getTabHeader() {
        return tabHeader;
    }

    public void setTabHeader(TabHeader tabHeader) {
        this.tabHeader = tabHeader;
    }

    public void setStockSelectionTab(StockSelectionTabPanel stockSelectionTab) {
        this.stockSelectionTab = stockSelectionTab;
    }

}