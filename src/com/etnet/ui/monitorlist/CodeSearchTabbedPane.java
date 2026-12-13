package com.etnet.ui.monitorlist;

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

import com.etnet.client.IQController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IQChartScreen;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.Resizable;
import com.etnet.ui.limitalarm.LimitAlarmComboBoxDecorate;
import com.etnet.ui.util.PinYinSearchHelper.PinYinSearchScreen;

public class CodeSearchTabbedPane extends IQPanel implements Resizable {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private Color tabBgColor = new Color(238, 238, 238);
    private Color highlightLineColor = Color.WHITE;

    private Color unselectedTabFgColor = Color.BLACK;
    private Color unselectedTabBorderColor = Color.GRAY;

    private Color selectedTabFromColor = new Color(228, 228, 228);
    private Color selectedTabToColor = Color.WHITE;
    private Color selectedTabFgColor = new Color(60, 164, 203);
    private Color selectedTabBorderColor = Color.LIGHT_GRAY;
    private Color unselectedSHBgColor;
    private Color unselectedHKBgColor;

    private Color shadowFromColor = new Color(204, 204, 204);
    private Color shadowToColor = Color.BLACK;

    private Point selectedStartPoint = new Point(0, 0);
    private Point selectedEndPoint = new Point(0, 0);

    private Point shadowStartPoint = new Point(0, 0);
    private Point shadowEndPoint = new Point(0, 0);

    private int language = ResManager.TC;
    protected Font baseFont = new Font("PMingLiU", Font.PLAIN, 13);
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
    double autoResizeRatio = IQController.monitorRatio;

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
        cardLayout.show(contentPanel, currSelectedTab.getClass().getSimpleName());
    }

    public void addTab(TabPanel tab, String[] title) {
        if ((tab != null) && ((title != null) && (title.length == 3))) {
            tabToTitleMap.put(tab, title);
            contentPanel.add(tab.getClass().getSimpleName(), tab);
        } else {
            // System.err.println("[" + this.getClass().getSimpleName() + "] addTab method occur err !");
        }
    }

    /************************************************************************/

    public CodeSearchTabbedPane() {
        this.createGUI();
    }

    private void createGUI() {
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
        layoutSize = new double[][] { { TableLayoutConstants.FILL, 0.2 }, { divideRatio, TableLayoutConstants.FILL } };
        tableLayout = new TableLayout(layoutSize);
        setLayout(tableLayout);
        this.add(tabHeader, "0, 0, 1, 0");
        this.add(contentPanel, "0, 1, 1, 1");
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
        tabBgColor = ResManager.getColor("TabBG");
        highlightLineColor = ResManager.getColor("PYSearch.HighlightLine");
        selectedTabFgColor = ResManager.getColor("PYSearch.selectedTextColor");
        selectedTabFromColor = ResManager.getColor("PYSearch.selectedTabFromColor");
        selectedTabToColor = ResManager.getColor("PYSearch.selectedTabToColor");
        selectedTabBorderColor = ResManager.getColor("PYSearch.SelectedTabsBorder");
        unselectedTabFgColor = ResManager.getColor("PYSearch.TextColor");
        unselectedTabBorderColor = ResManager.getColor("PYSearch.UnselectedTabsBorder");
        shadowFromColor = ResManager.getColor("PYSearch.selectedShadowFromColor");
        shadowToColor = ResManager.getColor("PYSearch.selectedShadowToColor");
        unselectedSHBgColor = ResManager.getColor("PYSearch.unselectedSHBgColor");
        unselectedHKBgColor = ResManager.getColor("PYSearch.unselectedHKBgColor");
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
            cardLayout.show(contentPanel, nextTab.getClass().getSimpleName());
            nextTab.active();
        }
    }

    public IQPanel getActivePanel() {
        return currSelectedTab;
    }

    public TabPanel getActiveTabPanel() {
        return currSelectedTab;
    }

    class TabHeader extends JPanel {
        int selectedIdx = 0;
        int leftGap = 10;
        int rightGap = 10;
        int topGap = -1;
        int bottomGap = 3;
        Graphics g = null;

        int shadowHeight = 3;

        public TabHeader() {
            super();
            setLayout(null);
            setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        }

        // ----------------------------------------------------------
        private void calculateTabRect() {
            int x = 0;
            int y = topGap;
            int w = 0;
            int h = this.getSize().height - topGap;

            tabToRectMap.clear();
            for (TabPanel tab : enableTabList) {
                w = this.getWidth() / 2;
                Rectangle rect = new Rectangle();
                rect.setBounds(x, y, w, h);
                tabToRectMap.put(tab, rect);
                x = x + w;
            }

        }

        private void paintTab(Graphics2D g2, int width, int height, Rectangle rect, String title, TabPanel tab,
                boolean isSelected) {
        	
            int x = rect.x;
            int y = rect.y;
            int w = rect.width;
            int h = rect.height;
            Polygon tabRegion;

            // shape
            {
                int xp[] = { x, x, x + 2, x + w - 5, x + w - 1, x + w - 1 };
                int yp[] = { y + h, y + 3, y + 1, y + 1, y + 3, y + h };
                int np = yp.length;
                tabRegion = new Polygon(xp, yp, np);
            }

            Color oldColor = g2.getColor();

            Color textColor = null;
            Color unselectedBgColor = null;
            Color highlightColor = null;

            if (isSelected) {
                // fill shape
                selectedStartPoint.setLocation(0, height - rect.height);
                selectedEndPoint.setLocation(0, height);
                GradientPaint g1 = null;
                highlightColor = highlightLineColor;
                textColor = selectedTabFgColor;
                g1 = new GradientPaint(selectedStartPoint, selectedTabFromColor, selectedEndPoint, selectedTabToColor,
                        false);
                g2.setPaint(g1);
                g2.fill(tabRegion);

                // draw shape
                g.setColor(selectedTabBorderColor);
                g2.draw(tabRegion);
            } else {
                if (tab instanceof CodeAShareSearchListTablePanel) {
                    unselectedBgColor = unselectedSHBgColor;
                } else {
                    unselectedBgColor = unselectedHKBgColor;
                    // unselectedBgColor = unselectedTabBgColor;
                }
                highlightColor = highlightLineColor;
                textColor = unselectedTabFgColor;

                // fill shape
                g2.setPaint(unselectedBgColor);
                g2.fill(tabRegion);

                // draw shape
                g.setColor(unselectedTabBorderColor);
                g2.draw(tabRegion);

            }

            // draw high light line
            g2.setColor(highlightColor);
            g2.drawLine(x + 2, y + 2, x + w - 5, y + 2);

            FontMetrics fm = g2.getFontMetrics(g2.getFont());
            int strHeight = fm.getAscent() + fm.getDescent(); // fm.getHeight();
            int ascent = fm.getAscent();

            g2.setColor(textColor);
            x = x + (w - fm.stringWidth(title)) / 2;
            g2.drawString(title, x, (h - strHeight) / 2 + ascent + topGap);
            g2.setColor(oldColor);
        }

        private void paintShadow(Graphics2D g2, int w, int h) {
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
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            double ratio = 1.0;
            if (screen instanceof IQChartScreen) {
                //add by stephen for big Chart's pinyin popup dialog 's Tab text
                ratio = com.etnet.ui.chart.TableLayout.ratio;
               
            } else if (screen instanceof PinYinSearchScreen) {
                ratio = com.etnet.ui.chart.TableLayout.ratio;
            } else {
                ratio = TableLayout.ratio;
            } 
            if (screen instanceof LimitAlarmComboBoxDecorate|| screen instanceof PinYinSearchScreen){
            	g2.setFont(new Font(baseFont.getFamily(), baseFont.getStyle(), (int) (baseFont.getSize() * autoResizeRatio)));
            }else{
            	g2.setFont(new Font(baseFont.getFamily(), baseFont.getStyle(), (int) (baseFont.getSize() * ratio)));  
            	
            }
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
            this.paintShadow(g2, width, height);
            title = tabToTitleMap.get(currSelectedTab);
            if (title != null) {
                str = title[language] == null ? "" : title[language];
            }
            rect = tabToRectMap.get(currSelectedTab);
            if (rect == null) {
                return;
            }
            paintTab(g2, width, height, rect, str, currSelectedTab, true);
            g2.setColor(selectedTabToColor);
        }
    }

    public TabHeader getTabHeader() {
        return tabHeader;
    }

    public void setTabHeader(TabHeader tabHeader) {
        this.tabHeader = tabHeader;
    }
}