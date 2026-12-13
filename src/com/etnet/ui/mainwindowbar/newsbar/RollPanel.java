package com.etnet.ui.mainwindowbar.newsbar;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;

import com.etnet.ui.componets.ChartPanel;
import com.etnet.ui.componets.RollComponent;
import com.etnet.ui.translog.Util;

public class RollPanel extends ChartPanel {
    public RollPanel() {
        createGUI();
    }

    // JLabel t1 = new JLabel();
    int containerWidth;
    int containerHeight;
    // Integer baseWidth;
    // Integer baseHeight;
    List<RollComponent> panelList;
    int totalLength;

    boolean rollable = true;

    public void createGUI() {
        this.setLayout(null);
        this.setOpaque(false);

        // t1.setText(showText);
        // t1.setForeground(Color.RED);
        // t1.setFont(baseFont);

        // this.add(t1);// TODO
    }

    int xspeed = 1;
    int yspeed = 1;
    int xsleepTime = 15;
    int ysleepTime = 50;
    int baseX = 0;
    int baseY = 1;
    boolean hOrVroll = true;// default horizontal
    int sleepCount = 0;

    Thread moveActionThread;

    public void move() {
        if (moveActionThread == null) {
            Thread t = new Thread(new Runnable() {
                public void run() {
                    while (true) {
                        if (isActive && rollable) {
                            if (panelList != null && panelList.size() > 0) {
                                if (hOrVroll) {
                                    int panelWidthCount = 0;
                                    int totalWidth = 0;
                                    for (int i = 0; i < panelList.size(); i++) {
                                        totalWidth += panelList.get(i).getComponentWidth();
                                    }
                                    baseX = baseX - xspeed;
                                    if (baseX + totalWidth < 0) {
                                        baseX = containerWidth;
                                    }
                                    for (int i = 0; i < panelList.size(); i++) {
                                        JComponent panel = (JComponent) panelList.get(i);
                                        RollComponent rc = (RollComponent) panel;
                                        int positionX = baseX + panelWidthCount;
                                        int panelWidth = ((RollComponent) panel).getComponentWidth();
                                        int panelHeight = ((RollComponent) panel).getComponentHeight();
                                        if (isInShowAreaX(positionX, panelWidth)) {
                                            panel.setBounds(positionX, baseY, panelWidth, panelHeight);
                                            if (!rc.isShow()) {
                                                rc.setShow(true);
                                            }
                                        } else {
                                            if (rc.isShow()) {
                                                rc.setShow(false);
                                            }
                                            if (isInShowAreaX(panel.getX(), panel.getWidth())) {
                                                panel.setBounds(-2, 0, 0, 0);
                                            }
                                        }
                                        panelWidthCount = panelWidthCount + ((RollComponent) panel).getComponentWidth();
                                    }
                                } else {
                                    int panelHeightCount = 0;
                                    if (sleepCount % step == 0) {
                                        baseY = baseY - yspeed;
                                        int totalHeight = 0;
                                        for (int i = 0; i < panelList.size(); i++) {
                                            totalHeight += panelList.get(i).getComponentHeight();
                                        }
                                        if (baseY + totalHeight < 0) {
                                            baseY = containerHeight;
                                        }
                                        for (int i = 0; i < panelList.size(); i++) {
                                            JComponent panel = (JComponent) panelList.get(i);
                                            int positionY = baseY + panelHeightCount;
                                            int panelWidth = ((RollComponent) panel).getComponentWidth();
                                            int panelHeight = ((RollComponent) panel).getComponentHeight();
                                            if (isInShowAreaX(positionY, panelHeight)) {
                                                panel.setBounds(0, positionY, panelWidth, panelHeight);
                                            }
                                            panelHeightCount = panelHeightCount
                                                    + ((RollComponent) panel).getComponentHeight();
                                        }
                                    }
                                }
                            }
                        }
                        try {
                            if (hOrVroll) {
                                Thread.sleep(xsleepTime);
                            } else {
                                Thread.sleep(ysleepTime);
                            }
                            sleepCount++;
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }

                    }
                }
            });
            t.start();
            moveActionThread = t;
        }
    }

    public boolean isInShowAreaX(int x, int width) {
        if (x + width < -1 || x > containerWidth + 1) {
            return false;
        }
        return true;
    }

    private boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                baseX = 0;
                baseY = 1;
            }
        }
    }

    int step = 4;

    public void setStep(int step) {
        this.step = step;
    }

    public void speadDown() {
        xsleepTime = xsleepTime + 10;
    }

    public void speadUp() {
        xsleepTime = (int) (xsleepTime - 5);
    }

    public static void main(String[] args) {
        RollPanel r = new RollPanel();
        r.setHOrVroll(true);
        Top10Panel p = new Top10Panel();
        p.setBackground(Color.RED);
        p.setOpaque(true);
        List panelList = new ArrayList();
        panelList.add(p);
        p = new Top10Panel();
        p.setBackground(Color.BLUE);
        p.setOpaque(true);
        panelList.add(p);
        p = new Top10Panel();
        p.setBackground(Color.GRAY);
        p.setOpaque(true);
        panelList.add(p);
        p = new Top10Panel();
        p.setBackground(Color.WHITE);
        p.setOpaque(true);
        panelList.add(p);
        r.setPanelList(panelList);
        r.setActive(true);
        Util.testPanel(r, 300, 300);
    }

    public void setBounds(int x, int y, int width, int height) {
        super.setBounds(x, y, width, height);
        this.containerWidth = width;
        this.containerHeight = height;
        // if (baseWidth == null) {
        // baseWidth = width;
        // }
        // if (baseHeight == null)
        // baseHeight = height;
        // TODO
        // if (baseWidth != null) {
        double xratio = this.getXratio();
        double yratio = this.getYratio();
        double ratio = this.getRatio();
        if (panelList != null && panelList.size() > 0) {
            for (int i = 0; i < panelList.size(); i++) {
                panelList.get(i).setXratio(xratio);
                panelList.get(i).setYratio(yratio);
                panelList.get(i).setRatio(ratio);
            }
            // }
        }
    }

    public boolean isRollable() {
        return rollable;
    }

    public void setRollable(boolean rollable) {
        this.rollable = rollable;
    }

    public int getContainerHeight() {
        return containerHeight;
    }

    public void setContainerHeight(int containerHeight) {
        this.containerHeight = containerHeight;
    }

    public int getContainerWidth() {
        return containerWidth;
    }

    public void setContainerWidth(int containerWidth) {
        this.containerWidth = containerWidth;
    }

    public List<RollComponent> getPanelList() {
        return panelList;
    }

    public void setPanelList(List<RollComponent> panelList) {
        this.panelList = panelList;
        this.removeAll();
        if (panelList != null && panelList.size() > 0) {
            for (int i = 0; i < panelList.size(); i++) {
                JComponent c = (JComponent) panelList.get(i);
                this.add(c);
                c.setBounds(0, 0, 0, 0);
            }
            this.move();
        }
    }

    public boolean isHOrVroll() {
        return hOrVroll;
    }

    public void setHOrVroll(boolean orVroll) {
        hOrVroll = orVroll;
    }

    public int getYspeed() {
        return yspeed;
    }

    public void setYspeed(int yspeed) {
        this.yspeed = yspeed;
    }
}
