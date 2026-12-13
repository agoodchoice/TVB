package com.etnet.ui.chart.tvchart;

import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import com.etnet.ui.chart.drawtools.FloatTextEditor;
import com.etnet.ui.chart.resource.SystemProperty;
import com.etnet.ui.componets.IQOptionPane;
import com.etnet.ui.componets.IQTrapezoidTagPanel;
import com.etnet.ui.translog.Util;

public class TVTabPanel extends IQTrapezoidTagPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private TVChartScreen screen;
    private TVTabSetupDialog addTabDialog;
    private TVTabSetupDialog modifyTabDialog;
    public static final int MAX_TAB = 10;

    public TVTabPanel(TVChartScreen screen) {
        this.screen = screen;
        this.setRoundRectStyle(true);
        this.setDynamicAddTab(true);
    }

    public void createGUI() {
        this.setSectorScreen(true);
        this.setTagHeight(23);
        this.setForespace(5);
        this.setTagStart(4);

        this.setTitles(new ArrayList<String>());
        this.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                actionMouse(e);
            }
        });
        this.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int x = e.getX();
                    int y = e.getY();
                    int editIndex = inarea(x, y);
                    if (editIndex != -1) {
                        modifyTabDialog.initModifyStatusAndValue(editIndex);
                        modifyTabDialog.show(getLocationOnScreen(), getHeight(), x + 40, x + 130);
                    }
                }
            }
        });
    }

    @Override
    public void setSelectedIndex(int selectedIndex) {
        FloatTextEditor.getTvbInstance().hideEditor();
        super.setSelectedIndex(selectedIndex);
        if (super.getSelectedIndex() + 1 < startXArray.length) {
            super.firePropertyChange(TVTabScrollPanel.CHECH_MOVE, startXArray[super.getSelectedIndex()],
                                     startXArray[super.getSelectedIndex() + 1]);
        }
    }

    @Override
    public Dimension getPreferredSize() {
        if (startXArray == null) {
            return super.getPreferredSize();
        }
        int maxX = lastX + dynamicAddTabLenght;
        Dimension old = super.getPreferredSize();
        if (maxX > old.getWidth()) {
            Dimension newd = new Dimension();
            newd.setSize(maxX, old.getHeight());
            return newd;
        }
        return old;
    }

    @Override
    public void actionChangeTab(int index) {
        screen.changeTab(index);
    }

    @Override
    protected void dynamicAddTab(int buttonStartX, int buttonEndX) {
        if (this.getTitles().size() < MAX_TAB) {
            addTabDialog.show(getLocationOnScreen(), getHeight(), buttonStartX, buttonEndX);
            if (addTabDialog.isAddNewTabSuccess) {
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        TVTabPanel.super.firePropertyChange(TVTabScrollPanel.CHECH_LEFT_MOVE, "", new Object());
                    }
                });
            }
        } else {
            Util.showMessageDialog(this.screen, SystemProperty.getResource("TvbScreen.Max.Support"));
        }
    }

    public void checkMove(final boolean isLeftMove) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                if (isLeftMove) {
                    TVTabPanel.super.firePropertyChange(TVTabScrollPanel.CHECH_LEFT_MOVE, "", new Object());
                } else {
                    TVTabPanel.super.firePropertyChange(TVTabScrollPanel.CHECH_RIGHT_MOVE, "", new Object());
                }
            }
        });
    }

    protected boolean dynamicRemoveTab(int clickIndex, int selectedIndex) {
        if (super.getTitles().size() <= 1) {
            Util.showMessageDialog(this.screen, SystemProperty.getResource("TvbScreen.Delete.Last"));
        } else if (Util.showYesNoOptionDialog(this.screen, SystemProperty.getResource("TvbScreen.Confirm.Delete")) == IQOptionPane.OK_OPTION) {
            screen.removeTab(clickIndex, selectedIndex);
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    TVTabPanel.super.firePropertyChange(TVTabScrollPanel.CHECH_RIGHT_MOVE, "", new Object());
                }
            });
            return true;
        }
        return false;
    }

    public void initAddTabDialog(JFrame frame, TVChartScreen screen, TVDynamicTabController dynamicTabControl) {
        addTabDialog = new TVTabSetupDialog(frame, screen);
        modifyTabDialog = new TVTabSetupDialog(frame, screen, dynamicTabControl);
    }

    public void setFont() {
        if (addTabDialog != null) {
            addTabDialog.setFont();
        }
        if (modifyTabDialog != null) {
            modifyTabDialog.setFont();
        }
    }

    public void setText() {
        if (addTabDialog != null) {
            addTabDialog.setText();
        }
        if (modifyTabDialog != null) {
            modifyTabDialog.setText();
        }
    }

}
