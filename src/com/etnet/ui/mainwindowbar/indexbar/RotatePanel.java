package com.etnet.ui.mainwindowbar.indexbar;

import info.clearthought.layout.TableLayout;

import java.util.List;

import javax.swing.JComponent;
import javax.swing.JPanel;

import com.etnet.ui.componets.RollComponent;
import com.etnet.ui.translog.Util;

public class RotatePanel extends JPanel {
    public RotatePanel() {
        createGUI();
    }

    public void createGUI() {
        this.setLayout(new TableLayout(Util.FILLSIZE));
    }

    Thread moveActionThread;

    public void start() {
        if (moveActionThread == null) {
            moveActionThread = new Thread(new Runnable() {
                public void run() {
                    while (true) {
                        if (!fixed) {
                            int currentPanelNum = sleepCount % panelNum;
                            
                            JComponent p = (JComponent) panelList.get(currentPanelNum);
                            p.revalidate();
                            p.repaint();
                            
                            RotatePanel.this.removeAll();
                            RotatePanel.this.add(p, "0,0");
                            RotatePanel.this.revalidate();
                            RotatePanel.this.repaint();
                        }
                        try {
                            Thread.sleep(sleepTime);
                            sleepCount++;
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                }
            });
            moveActionThread.start();
        }
    }

    int sleepTime = 5000;
    List<RollComponent> panelList;
    int sleepCount = 0;
    int panelNum;
    boolean fixed = false;

    public void setPanelList(List<RollComponent> panelList) {
        this.panelList = panelList;
        this.removeAll();
        if (panelList != null && panelList.size() > 0) {
            panelNum = panelList.size();
            this.start();
        }
    }

    public List<RollComponent> getPanelList() {
        return panelList;
    }

    public int getSleepTime() {
        return sleepTime;
    }

    public void setSleepTime(int sleepTime) {
        this.sleepTime = sleepTime;
    }

    public boolean isFixed() {
        return fixed;
    }

    public void setFixed(boolean fixed) {
        this.fixed = fixed;
    }

}
