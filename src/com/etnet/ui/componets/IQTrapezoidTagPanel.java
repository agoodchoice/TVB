package com.etnet.ui.componets;

import info.clearthought.layout.TableLayout;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JPanel;

import com.etnet.ui.ResManager;
import com.etnet.utilities.SwingUtil;

public class IQTrapezoidTagPanel extends ChartPanel {
    List<String> titles;
    Font titleFont;
    int selectedIndex = 0;
    int lastSelectedIndex = 0;
    Color selectedTopColor = new Color(178, 178, 178);
    Color selectedBottomColor = Color.WHITE;
    // Color blue = new Color(97, 155, 179);
    Color unSelectedBottomColor = new Color(216, 216, 216);
    Color unSelectedTopColor = new Color(151, 151, 151);
    Color selectedTagTitleColor;
    Color unSelectedTagTitleColor;
    Color topLineColor = Color.WHITE;
    Color sectorScreenSelectedTagColor = ResManager.getColor("SectorScreen.tagPanelSelectedTagColor");
    int addTabStartX;
    int addTabEndX;
    // Color =Color.WHITE;

    protected int[] startXArray;
    int startX;
    int startY;
    int tagHeight;
    int forespace;
    int baseTagHeight = 30;
    int baseMiddelPoint = 20;
    int baseForeSpace = 5;
    int tagStart = 4;

    int engForeSpace = 5;
    int engTagStart = 4;

    int spaceEachTab = 1;
    int engSpaceEachTab = 1;

    int bottomExt;
    double ratio = 1.0;
    double xratio = 1.0;
    double yratio = 1.0;
    private boolean isSectorScreen = false;

    private boolean isSeparateChiEng = false;

    public IQTrapezoidTagPanel() {
        super();
        createGUI();
    }

    private boolean isRoundRectStyle = false;
    private Color unSelectedTabBgColor = Color.ORANGE;
    private Color selectedTabBgColor = Color.WHITE;
    private boolean isDynamicAddTab = false;
    private Color circleColor;
    private Color closeColor;
    private int mouseOverIndex = -1;
    protected int dynamicAddTabLenght = 0;
    public int lastX;

    public boolean isRoundRectStyle() {
        return isRoundRectStyle;
    }

    public void setRoundRectStyle(boolean isRoundRectStyle) {
        this.isRoundRectStyle = isRoundRectStyle;
    }

    public Color getUnSelectedTabBgColor() {
        return unSelectedTabBgColor;
    }

    public void setUnSelectedTabBgColor(Color unSelectedTabBgColor) {
        this.unSelectedTabBgColor = unSelectedTabBgColor;
    }

    public Color getSelectedTabBgColor() {
        return selectedTabBgColor;
    }

    public int getMouseOverIndex() {
        return mouseOverIndex;
    }

    public void setDynamicAddTab(boolean isDynamicAddTab) {
        this.isDynamicAddTab = isDynamicAddTab;
        closeColor = Color.gray;
        this.repaint();

        this.addMouseMotionListener(new MouseMotionListener() {
            public void mouseDragged(MouseEvent e) {

            }

            public void mouseMoved(MouseEvent e) {
                int x = e.getX();
                int y = e.getY();
                circleColor = selectedTabBgColor;
                closeColor = Color.gray;
                mouseOverIndex = checkCloseTab(x, y);
                IQTrapezoidTagPanel.this.repaint();
            }
        });
    }

    private int checkCloseTab(int x, int y) {
        if (y > startY && y < startY + tagHeight) {
            for (int i = 0; i < startXArray.length - 1; i++) {
                if (x > startXArray[i] && x < startXArray[i + 1]) {
                    if (x > startXArray[i + 1] - Math.rint(20 * ratio) && y > startY + 1
                            && y < startY + Math.rint(10 * ratio)) {
                        return i;
                    }
                }
            }
        }
        return -1;
    }

    public void setSelectedTabBgColor(Color selectedTabBgColor) {
        this.selectedTabBgColor = selectedTabBgColor;
        this.circleColor = selectedTabBgColor;
    }

    public Color getTopLineColor() {
        return topLineColor;
    }

    public void setTopLineColor(Color topLineColor) {
        this.topLineColor = topLineColor;
    }

    private void paintTap(Graphics g) {
        super.paint(g);
        Graphics2D g2d = (Graphics2D) g;
        Object oldHint = g2d.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        startXArray = new int[titles.size() + 1];
        tagHeight = (int) Math.rint(baseTagHeight * yratio);

        startX = (isSeparateChiEng && ResManager.getLanguage() == ResManager.ENG) ? (int) Math.rint(engTagStart
                * xratio) : (int) Math.rint(tagStart * xratio);
        startY = this.getHeight() - tagHeight;
        int toplength;
        int middelPoint = (int) Math.rint(tagHeight / 3 * 2);
        forespace = (isSeparateChiEng && ResManager.getLanguage() == ResManager.ENG) ? (int) Math.rint(engForeSpace
                * xratio) : (int) Math.rint(baseForeSpace * xratio);
        bottomExt = (int) Math.rint(baseTagHeight / 2 * xratio);

        int fontSize = (int) Math.rint(titleFont.getSize() * ratio);
        Font font = new Font(titleFont.getName(), titleFont.getStyle(), fontSize);
        g2d.setFont(font);

        FontMetrics fm = g2d.getFontMetrics();
        for (int i = 0; i < titles.size(); i++) {
            if (titles.get(i) != null) {
                int tempSpaceEachTab = (isSeparateChiEng && ResManager.getLanguage() == ResManager.ENG) ? engSpaceEachTab
                        : spaceEachTab;
                int gapRatio = 2;
                if (this.isDynamicAddTab) {
                    gapRatio = 4;
                }
                toplength = fm.stringWidth(titles.get(i)) + titles.get(i).length() / tempSpaceEachTab + forespace
                        * gapRatio;
            } else {
                toplength = forespace * 3;
            }
            if (i != selectedIndex) {
                drawEachTab(g2d, toplength, fontSize, font, titles.get(i), i);
            }
            startXArray[i] = startX;
            // startX = startX + toplength + bottomExt / 2;
            startX = startX + toplength + 3;
            startXArray[i + 1] = startX;
            if(i == titles.size() - 1){
                lastX = startX;
            }
        }
        if (isDynamicAddTab) {// draw the add button "+"
            int tempSpaceEachTab = (isSeparateChiEng && ResManager.getLanguage() == ResManager.ENG) ? engSpaceEachTab
                    : spaceEachTab;
            toplength = fm.stringWidth(" + ") + " + ".length() / tempSpaceEachTab + forespace * 2;
            addTabStartX = this.startX;
            this.addTabEndX = this.startX + toplength;
            dynamicAddTabLenght = toplength;
            drawEachTab(g2d, toplength, fontSize, font, " + ", -1);
        }
        if (selectedIndex >= 0 && selectedIndex < titles.size()) {
            startX = startXArray[selectedIndex];
            if (titles.get(selectedIndex) != null) {
                int tempSpaceEachTab = (isSeparateChiEng && ResManager.getLanguage() == ResManager.ENG) ? engSpaceEachTab
                        : spaceEachTab;
                int gapRatio = 2;
                if (this.isDynamicAddTab) {
                    gapRatio = 4;
                }
                toplength = fm.stringWidth(titles.get(selectedIndex)) + titles.get(selectedIndex).length()
                        / tempSpaceEachTab + forespace * gapRatio;
            } else
                toplength = forespace * 3;
            // draw selected tab
            g2d.setPaint(selectedTabBgColor);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.fillRoundRect(startX, startY, toplength, tagHeight + 8, 8, 8);
            if (this.isDynamicAddTab) {// draw close icon
                drawCloseIcon(g2d, toplength, this.selectedIndex, this.selectedTabBgColor, Color.gray);
            }
            // draw tab title name
            if (this.isSectorScreen) {
                g2d.setPaint(sectorScreenSelectedTagColor);
            } else {
                g2d.setPaint(this.getSelectedTagTitleColor());
            }
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            SwingUtil.drawString(g2d, titles.get(selectedIndex), startX + forespace, startY + tagHeight / 2 + fontSize
                    / 2);
            if (this.isSectorScreen) {
                g2d.setPaint(ResManager.getColor("SectorScrren.tagPanelBorderColor"));
                g2d.setStroke(new BasicStroke(3));
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.drawRoundRect(startX, startY, toplength, tagHeight + 8, 8, 8);
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            }
        }
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldHint);
    }

    private void drawCloseIcon(Graphics2D g2d, int toplength, int tabId, Color circleColor, Color closeColor) {
        if (tabId == mouseOverIndex) {
            g2d.drawImage(ResManager.getIcon("CloseTask_On").getImage(), startX + toplength
                    - (int) Math.rint(12 * ratio), startY + (int) Math.rint(2 * ratio), this);
        } else {
            g2d.drawImage(ResManager.getIcon("CloseTask_Off").getImage(), startX + toplength
                    - (int) Math.rint(12 * ratio), startY + (int) Math.rint(2 * ratio), this);
        }
    }

    private void drawEachTab(Graphics2D g2d, int toplength, int fontSize, Font font, String text, int tabId) {
        g2d.setFont(font);
        g2d.setPaint(unSelectedTabBgColor);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.fillRoundRect(startX, startY, toplength, tagHeight + 8, 8, 8);
        if (this.isDynamicAddTab && tabId > -1) {
            drawCloseIcon(g2d, toplength, tabId, this.unSelectedTabBgColor, Color.gray);
        }
        g2d.setPaint(this.getUnSelectedTagTitleColor());
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        SwingUtil.drawString(g2d, text, startX + forespace + 2, startY + tagHeight / 2 + fontSize / 2);
    }

    @Override
    public void paint(Graphics g) {
        if (isRoundRectStyle) {
            this.paintTap(g);
            return;
        }

        super.paint(g);
        startXArray = new int[titles.size() + 1];
        Graphics2D g2d = (Graphics2D) g;
        tagHeight = (int) Math.rint(baseTagHeight * yratio);

        startX = (isSeparateChiEng && ResManager.getLanguage() == ResManager.ENG) ? (int) Math.rint(engTagStart
                * xratio) : (int) Math.rint(tagStart * xratio);
        startY = this.getHeight() - tagHeight;
        int toplength;
        int middelPoint = (int) Math.rint(tagHeight / 3 * 2);
        forespace = (isSeparateChiEng && ResManager.getLanguage() == ResManager.ENG) ? (int) Math.rint(engForeSpace
                * xratio) : (int) Math.rint(baseForeSpace * xratio);
        bottomExt = (int) Math.rint(baseTagHeight / 2 * xratio);

        int fontSize = (int) Math.rint(titleFont.getSize() * ratio);
        Font font = new Font(titleFont.getName(), titleFont.getStyle(), fontSize);
        g2d.setFont(font);

        FontMetrics fm = g2d.getFontMetrics();
        for (int i = 0; i < titles.size(); i++) {
            if (titles.get(i) != null) {
                int tempSpaceEachTab = (isSeparateChiEng && ResManager.getLanguage() == ResManager.ENG) ? engSpaceEachTab
                        : spaceEachTab;
                toplength = fm.stringWidth(titles.get(i)) + titles.get(i).length() / tempSpaceEachTab + forespace * 2;
            } else {
                toplength = forespace * 3;
            }
            if (i != selectedIndex) {
                g2d.setFont(font);

                int[] xpoints = { startX, startX, startX + toplength + bottomExt, startX + toplength };
                int[] ypoints = { startY, startY + tagHeight, startY + tagHeight, startY };
                Polygon p = new Polygon(xpoints, ypoints, 4);

                GradientPaint paint = new GradientPaint(startX, startY - tagHeight / 3, unSelectedTopColor, startX,
                        startY + middelPoint, unSelectedBottomColor);

                g2d.setPaint(paint);
                g2d.fill(p);
                g2d.setColor(this.getUnSelectedTagTitleColor());

                g2d.drawString(titles.get(i), startX + forespace + 2, startY + tagHeight / 2 + fontSize / 2);
                g2d.setColor(topLineColor);
                g2d.drawLine(startX + 1, startY + 1, xpoints[3] - 1, startY + 1);
            }
            startXArray[i] = startX;
            startX = startX + toplength + bottomExt / 2;
            startXArray[i + 1] = startX;
        }
        if (selectedIndex >= 0 && selectedIndex < titles.size()) {
            startX = startXArray[selectedIndex];
            if (titles.get(selectedIndex) != null) {
                int tempSpaceEachTab = (isSeparateChiEng && ResManager.getLanguage() == ResManager.ENG) ? engSpaceEachTab
                        : spaceEachTab;
                toplength = fm.stringWidth(titles.get(selectedIndex)) + titles.get(selectedIndex).length()
                        / tempSpaceEachTab + forespace * 2;
            } else {
                toplength = forespace * 3;
            }

            int[] xpoints = { startX, startX, startX + toplength + bottomExt, startX + toplength };
            int[] ypoints = { startY, startY + tagHeight, startY + tagHeight, startY };
            Polygon p = new Polygon(xpoints, ypoints, 4);

            GradientPaint paint = new GradientPaint(startX, startY - tagHeight / 3, selectedTopColor, startX, startY
                    + middelPoint, selectedBottomColor);
            g2d.setPaint(paint);
            g2d.fill(p);

            g2d.setColor(this.getSelectedTagTitleColor());
            g2d.drawString(titles.get(selectedIndex), startX + forespace, startY + tagHeight / 2 + fontSize / 2);

            g2d.setColor(topLineColor);
            g2d.drawLine(startX + 1, startY + 1, xpoints[3] - 1, startY + 1);
        }
    }

    public int inarea(int x, int y) {
        if (y > startY && y < startY + tagHeight) {
            if (x < startXArray[0] || x > startXArray[startXArray.length - 1]) {
                return -1;
            }
            for (int i = 0; i < startXArray.length - 1; i++) {
                if (x > startXArray[i] && x < startXArray[i + 1]) {
                    return i;
                }
            }
        }
        return -1;
    }

    public void createGUI() {
    }

    public int actionMouse(MouseEvent e) {
        int x = e.getX();
        int y = e.getY();
        int clickedIndex = inarea(x, y);
        if (clickedIndex >= 0 && clickedIndex != getSelectedIndex()) {
            if (this.isDynamicAddTab) {
                if (this.mouseOverIndex < 0) {// if click not is close icon, fire to change tab
                    setSelectedIndex(clickedIndex);
                    return TAG_CHANGED;
                }
            } else {
                setSelectedIndex(clickedIndex);
                return TAG_CHANGED;
            }
        }
        if (this.isDynamicAddTab) { // trigger add or remove tab action
            if (y > startY && y < startY + tagHeight) {
                if (x >= this.addTabStartX && x <= this.addTabEndX) {// add tab action
                    dynamicAddTab(this.addTabEndX, this.addTabEndX);
                } else if (mouseOverIndex > -1) {// remove tab
                    boolean isLast = mouseOverIndex == this.getTitles().size() - 1;
                    boolean isOnlyOne = this.getTitles().size() == 1;
                    if (dynamicRemoveTab(mouseOverIndex, this.selectedIndex)) {
                        if (this.mouseOverIndex < this.selectedIndex) {
                            this.selectedIndex = this.selectedIndex - 1;
                        } else if ((this.mouseOverIndex == this.selectedIndex) && isLast && !isOnlyOne) {
                            this.selectedIndex = this.selectedIndex - 1;
                        }
                    }
                    mouseOverIndex = -1;
                    IQTrapezoidTagPanel.this.repaint();
                }
            }

        }
        return TAG_UNCHANGED;
    }

    protected boolean dynamicRemoveTab(int clickIndex, int selectedIndex) {
        return false;
    }

    protected void dynamicAddTab(int buttonStartX, int buttonEndX) {

    }

    /** to execute change tab by setSelectedIndex which need implement outside */
    public void actionChangeTab(int index) {

    }

    public final static int TAG_UNCHANGED = 0;
    public final static int TAG_CHANGED = 1;

    public static void main(String[] args) {
        JFrame f = new JFrame();
        Container c = f.getContentPane();
        double size[][] = { { TableLayout.FILL }, { TableLayout.FILL } };
        c.setLayout(new TableLayout(size));
        JPanel j1 = new ScalePanel();
        c.add(j1, "0,0");
        j1.setLayout(new TableLayout(size));
        j1.add(new IQTrapezoidTagPanel(), "0,0");

        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setSize(new Dimension(890 + 8, 25 + 35));
        f.setVisible(true);
    }

    public void setRatio(double ratio) {
        this.ratio = ratio;
    }

    public void setXratio(double xratio) {
        this.xratio = xratio;
    }

    public void setYratio(double yratio) {
        this.yratio = yratio;
    }

    public double getXratio() {
        return xratio;
    }

    public double getYratio() {
        return yratio;
    }

    public int getTagHeight() {
        return tagHeight;
    }

    public void setTagHeight(int tagHeight) {
        this.baseTagHeight = tagHeight;
    }

    public int getForespace() {
        return forespace;
    }

    public void setForespace(int forespace) {
        this.baseForeSpace = forespace;
    }

    public Font getTitleFont() {
        return titleFont;
    }

    public void setTitleFont(Font titleFont) {
        this.titleFont = titleFont;
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public void setSelectedIndex(int selectedIndex) {
        this.selectedIndex = selectedIndex;
        actionChangeTab(selectedIndex);
        this.repaint();
    }

    public List<String> getTitles() {
        return titles;
    }

    public void setTitles(ArrayList<String> titles) {
        this.titles = titles;
    }

    public void setTagStart(int tagStart) {
        this.tagStart = tagStart;
    }

    public Color getSelectedTagTitleColor() {
        return selectedTagTitleColor;
    }

    public void setSelectedTagTitleColor(Color selectedTagTitleColor) {
        this.selectedTagTitleColor = selectedTagTitleColor;
    }

    public Color getUnSelectedTagTitleColor() {
        return unSelectedTagTitleColor;
    }

    public void setUnSelectedTagTitleColor(Color unSelectedTagTitleColor) {
        this.unSelectedTagTitleColor = unSelectedTagTitleColor;
    }

    public int getLastSelectedIndex() {
        return lastSelectedIndex;
    }

    public void setLastSelectedIndex(int lastSelectedIndex) {
        this.lastSelectedIndex = lastSelectedIndex;
    }

    Font baseFont = null;

    public void setFont(Font font) {
        if (baseFont == null)
            this.setBaseFont(font);
        super.setFont(font);
    }

    public Font getBaseFont() {
        return baseFont;
    }

    public void setBaseFont(Font baseFont) {
        this.baseFont = baseFont;
    }

    public Color getSelectedTopColor() {
        return selectedTopColor;
    }

    public void setSelectedTopColor(Color selectedTopColor) {
        this.selectedTopColor = selectedTopColor;
    }

    public Color getSelectedBottomColor() {
        return selectedBottomColor;
    }

    public void setSelectedBottomColor(Color selectedBottomColor) {
        this.selectedBottomColor = selectedBottomColor;
    }

    public Color getUnSelectedBottomColor() {
        return unSelectedBottomColor;
    }

    public void setUnSelectedBottomColor(Color unSelectedBottomColor) {
        this.unSelectedBottomColor = unSelectedBottomColor;
    }

    public Color getUnSelectedTopColor() {
        return unSelectedTopColor;
    }

    public void setUnSelectedTopColor(Color unSelectedTopColor) {
        this.unSelectedTopColor = unSelectedTopColor;
    }

    public void setSectorScreen(boolean isSectorScreen) {
        this.isSectorScreen = isSectorScreen;
    }

    public void setSectorScreenSelectedTagColor(Color sectorScreenSelectedTagColor) {
        this.sectorScreenSelectedTagColor = sectorScreenSelectedTagColor;
    }

    public void setSeparateChiEng(boolean isSeparateChiEng) {
        this.isSeparateChiEng = isSeparateChiEng;
    }

    public int getEngTagStart() {
        return engTagStart;
    }

    public void setEngTagStart(int engTagStart) {
        this.engTagStart = engTagStart;
    }

    public int getEngForeSpace() {
        return engForeSpace;
    }

    public void setEngForeSpace(int engForeSpace) {
        this.engForeSpace = engForeSpace;
    }

    public int getEngSpaceEachTab() {
        return engSpaceEachTab;
    }

    public void setEngSpaceEachTab(int engSpaceEachTab) {
        this.engSpaceEachTab = engSpaceEachTab;
    }
}
