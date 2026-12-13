package com.etnet.ui.translog;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Set;

import javax.swing.JFrame;
import javax.swing.JPanel;

import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.translog.screen.ShHkTranslogScreen;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQTrapezoidTagPanel;
import com.etnet.ui.componets.ScalePanel;

/**
 * FilterPanel is a part of transaction screen,it contains two parts, TransAnalysisPanel on the left and
 * TransFilterPanel on the right
 * 
 * @author Administrator
 */
public class FilterPanel extends JPanel {
    TransAnalysisPanel transAnalysisPanel;
    TransFilterPanel transFilterPanel;
    TranslogBaseScreen screen;
    IQTrapezoidTagPanel tpanel = new IQTrapezoidTagPanel() {
        ArrayList<String> title = null;

        /**
         * init panel
         */
        public void createGUI() {
            this.setTagHeight(25);
            this.setForespace(5);
            this.setTagStart(4);
            title = new ArrayList<String>();
            this.setTitles(title);

            this.addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) {
                    int changed = actionMouse(e);
                    if (changed == IQTrapezoidTagPanel.TAG_CHANGED) {
                        changeTape1(getSelectedIndex());
                    }
                }
            });
        }
    };

    public void changeTape(int selectedIndex) {
        tpanel.setSelectedIndex(selectedIndex);
        changeTape1(selectedIndex);
    }

    private void changeTape1(int selectedIndex) {
        if (screen != null) {
            if (selectedIndex == 0) {
                screen.dataPanel1.removeAll();
                screen.dataPanel1.add(screen.top20PriceChart, "0,0");
            } else if (selectedIndex == 1) {
                screen.dataPanel1.removeAll();
                screen.dataPanel1.add(screen.transChartPanel, "0,0");
            } else if (selectedIndex == 2) {
                screen.dataPanel1.removeAll();
                screen.dataPanel1.add(screen.summaryPanel, "0,0");
            }

            screen.validate();
            screen.repaint();
        }
    }

    public FilterPanel(Screen screen) {
        super();
        this.screen = (TranslogBaseScreen) screen;
        this.createGUI();
    }

    public void createGUI() {
        transFilterPanel = new TransFilterPanel(screen);
        transAnalysisPanel = new TransAnalysisPanel(screen);
        final double BH = 135d;
        final double BW = 890d;
        // double[][] size = { { 5, 375 / BW, TableLayout.FILL, 490 / BW, TableLayout.FILL },
        // { TableLayout.FILL, 70 / BH, 35 / BH, 20 / BH, TableLayout.FILL } };
        double[][] size = { { 5, 375 / BW, TableLayout.FILL, 490 / BW, TableLayout.FILL },
                { 5, 70 / BH, 30 / BH, 20 / BH, 10 / BH, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(transAnalysisPanel, "1,1,1,2");
        if (screen instanceof TranslogScreen) {
            this.add(transFilterPanel, "3,1, 3, 4");// right
        }
        this.add(tpanel, "0, 3, 1, 5");
    }

    // test method
    public static void main(String[] args) {
        JFrame f = new JFrame();
        Container c = f.getContentPane();
        double size[][] = { { TableLayout.FILL }, { TableLayout.FILL } };
        c.setLayout(new TableLayout(size));
        JPanel j1 = new ScalePanel();
        c.add(j1, "0,0");

        j1.setLayout(new TableLayout(size));
        j1.add(new FilterPanel(null), "0,0");

        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setSize(new Dimension(890 + 8, 115 + 30));
        f.setVisible(true);
    }

    /**
     * Receive data, update the interface
     * 
     * @param struct
     *            data object
     */
    public void refresh(QuoteStruct struct) {
        transAnalysisPanel.refresh(struct);
        transFilterPanel.refresh(struct);
    }

    /**
     * Clear internal data
     */
    public void clearData() {
        transAnalysisPanel.clearData();
        transFilterPanel.clearData();
    }

    public void resetFilter() {
        transFilterPanel.resetFilter();
    }

    /**
     * collect fieldid of interface, put it into fieldSet, this method will be called by screen
     * 
     * @param fieldSet
     */
    public void addField(Set<String> fieldSet) {
        if (fieldSet != null) {
            fieldSet.add(ResManager.getFieldID("transQueue_1"));
            fieldSet.add(ResManager.getFieldID("buySellTurnoverRatioBar"));
        }
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("BG");

        this.setBackground(bgColor);

        transAnalysisPanel.setColor();
        transFilterPanel.setColor();

        tpanel.setOpaque(false);
        tpanel.setTopLineColor(ResManager.getColor("TranslogScreen.HighlightLine"));
        tpanel.setSelectedTopColor(ResManager.getColor("TranslogScreen.SelectedTabsBG"));
        tpanel.setSelectedBottomColor(ResManager.getColor("TranslogScreen.SelectedTabsBG"));
        tpanel.setSelectedTagTitleColor(ResManager.getColor("TranslogScreen.SelectedTabsText"));
        tpanel.setUnSelectedTopColor(ResManager.getColor("TranslogScreen.UnselectedTabsBG"));
        tpanel.setUnSelectedBottomColor(ResManager.getColor("TranslogScreen.UnselectedTabsBG"));
        tpanel.setUnSelectedTagTitleColor(ResManager.getColor("TranslogScreen.UnselectedTabsText"));
    }

    public void setFont() {
        transAnalysisPanel.setFont();
        transFilterPanel.setFont();
        tpanel.setTitleFont(ResManager.getFont("TranslogScreen.TapTitle"));
    }

    public void setText() {
        transAnalysisPanel.setText();
        transFilterPanel.setText();
        tpanel.getTitles().clear();
        tpanel.getTitles().add(ResManager.getText("TranslogScreen.Top20PriceChart"));
        if (!(screen instanceof ShHkTranslogScreen)) {
            tpanel.getTitles().add(ResManager.getText("TranslogScreen.PriceTranChart"));
            tpanel.getTitles().add(ResManager.getText("TranslogScreen.TranTable"));
        }
    }
}
