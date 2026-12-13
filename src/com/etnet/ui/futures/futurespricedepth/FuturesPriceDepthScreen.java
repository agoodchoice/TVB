package com.etnet.ui.futures.futurespricedepth;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.futures.futurespricedepth.bean.DepthDataAccess;
import com.etnet.ui.mainwindowbar.indexbar.Componet.AHFTStatusScreen;
import com.etnet.ui.translog.Util;

public class FuturesPriceDepthScreen extends Screen {
    DepthTopPanel topPanel = new DepthTopPanel(this);
    DepthPanel depthPanel = new DepthPanel(this);
    EasPanel easPanel = new EasPanel(this);
    DepthDataAccess dataAccess = new DepthDataAccess();
    boolean isCodeForce = true;
    private JPanel depthAndEstPanel;
    private IQScrollPane scrollPane = new IQScrollPane();

    // Edited By Kenneth, For AHFT v6.9
    boolean enableAHFT = false;
    boolean showAHFT = false;

    AHFTStatusScreen AHFTStatusProvider = new AHFTStatusScreen() {
        public void AHFTStatusChanged(int AHFTStatus) {
            FuturesPriceDepthScreen.this.changeAfhtStatus();
        }
    };

    public void changeAfhtStatus() {
        depthPanel.setText();
        easPanel.setText();
    }

    public boolean getEnableAHFT() {
        return this.enableAHFT;
    }

    public boolean getShowAHFT() {
        return this.showAHFT;
    }

    public void setEnableAHFT(boolean enableAHFT) {
        this.enableAHFT = enableAHFT;
    }

    public void setShowAHFT(boolean showAHFT) {
        dataAccess.setShowAHFT(showAHFT);
        depthPanel.revalidate();
        depthPanel.repaint();
        easPanel.revalidate();
        easPanel.repaint();
        this.showAHFT = showAHFT;
    }

    // End Edited

    public FuturesPriceDepthScreen(Integer ID) {
        super(ID);
        screenType = StaticConst.SCREEN_TYPE_FUTURE_DEPTH;
        createGUI();
        setFont();
        setText();
        setColor();
    }

    public void createGUI() {
        double height = 593;
        double[][] size = { { TableLayout.FILL },
                { 38 / height, 253 / height + 4 / height + 161 / height + 137 / height } };
        // double[][] sizeDepth = { { TableLayout.FILL }, { 273 / height, 12 / height, 174 / height, 137 / height } };
        double[][] sizeDepth = { { TableLayout.FILL }, { 273 / height, 12, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        depthAndEstPanel = new JPanel() {
            double width = 0;
            double hegiht = 0;

            public Dimension getPreferredSize() {
                double temp = width;
                if (scrollPane.getVerticalScrollBar().isVisible()) {
                    temp -= scrollPane.getVerticalScrollBar().getWidth();
                }
                return new Dimension((int) (temp * TableLayout.xRatio), (int) (hegiht * TableLayout.yRatio));
            }

            public void setPreferredSize(Dimension d) {
                this.width = d.getWidth();
                this.hegiht = d.getHeight();
            }
        };
        depthAndEstPanel.setLayout(new TableLayout(sizeDepth));

        depthAndEstPanel.add(depthPanel, "0,0");
        depthAndEstPanel.add(easPanel, "0,2");

        scrollPane.getViewport().add(depthAndEstPanel);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, new IQLabel());
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        this.add(topPanel, "0,0");
        // this.add(depthAndEstPanel, "0,1");
        this.add(scrollPane, "0,1");

        depthPanel.setDataAccess(dataAccess);
        easPanel.setDataAccess(dataAccess);
        depthPanel.addPropertyChangeListener("ChangeMonthClick", new PropertyChangeListener() {

            public void propertyChange(PropertyChangeEvent evt) {
                if (com.etnet.ui.formatter.Util.isInteger(evt.getNewValue().toString())) {
                    topPanel.ChangeMonthComboBox(Integer.parseInt(evt.getNewValue().toString()));
                }
            }
        });
    }

    public void changeFutureCode() {
        getDataAccess().closeDataRequest(FuturesPriceDepthScreen.this);
        getDataAccess().setUnderlyingCode(getTopPanel().getFutureCode());
        List<String> monthList = Util.getFutureMonth(getTopPanel().getFutureCode());
        topPanel.setMonthList(monthList);

        // Edited By Kenneth, For AHFT v6.9
        this.setShowAHFT(Util.isAHFTIndex(getTopPanel().getFutureCode()));
        // End Edited

        getDataAccess().setMonthList(monthList);
        repaintPanel();
        getDataAccess().requestData(FuturesPriceDepthScreen.this);
        changeMonth();
        // topPanel.getFocus(true);
        topPanel.setSelectedItem();
        this.scrollPane.getVerticalScrollBar().setValue(0);
    }

    public void repaintPanel() {

        if (dataAccess != null && dataAccess.getMonthCodeList() != null) {
            int monthListSize = dataAccess.getMonthCodeList().size();

            // System.err.println("in FutPriceDepth_screen, dataAccess.getMonthCodeList().size()="
            // + dataAccess.getMonthCodeList().size());

            // if (dataAccess.getMonthCodeList().size() <= 5) {
            // double height = 593; // 593 + 0
            // double[][] size = { { TableLayout.FILL }, { 273 / height, 12 / height, 174 / height, 137 / height } };
            // depthAndEstPanel.setLayout(new TableLayout(size));
            //
            // } else if (dataAccess.getMonthCodeList().size() == 6) {
            // // double height = 673; //593 + 2*40
            // double height = 573;
            // double[][] size = { { TableLayout.FILL }, { 312 / height, 5 / height, 214 / height, TableLayout.FILL } };
            // depthAndEstPanel.setLayout(new TableLayout(size));
            //
            // } else if (dataAccess.getMonthCodeList().size() >= 7) { // CUS
            // // double height = 713; //593 + 3*40
            // double height = 593;
            // double[][] size = { { TableLayout.FILL }, { 342 / height, 5 / height, 242 / height, TableLayout.FILL } };
            // depthAndEstPanel.setLayout(new TableLayout(size));

            // }
            double height = 550;
            double depthPan_height = 0;
            double buttomHeight = 0;

            if (monthListSize < 4) {
                monthListSize = 4;
            }

            // double[][] size = { { TableLayout.FILL }, { 253 / height, 12, TableLayout.FILL } };

            depthPan_height = (377 + (monthListSize - 4) * 23);
            buttomHeight = (161 + (monthListSize - 4) * 23);
            height = depthPan_height + buttomHeight + 12;

            double[][] size = { { TableLayout.FILL }, { depthPan_height / height, 12, TableLayout.FILL } };

            // if (dataAccess.getMonthCodeList().size() <= 5) {
            // size = new double[][] { { TableLayout.FILL }, { 377 / height, 12, TableLayout.FILL } };
            // depthAndEstPanel.setPreferredSize(new Dimension(889, 550));
            //
            // } else if (dataAccess.getMonthCodeList().size() == 6) {
            // height = 653 * TableLayout.ratio;
            // depthPan_height = (int) (430 * TableLayout.ratio);
            // // height = 631;
            // // depthPan_height = 413;
            //
            // // size = new double[][] { { TableLayout.FILL }, { 413 / height, 12 / height, TableLayout.FILL } };
            // size = new double[][] { { TableLayout.FILL }, { depthPan_height / height, 12, TableLayout.FILL } };
            //
            // System.err.println("6month's height = " + height);
            // depthAndEstPanel.setPreferredSize(new Dimension(872, (int) height));
            //
            // } else if (dataAccess.getMonthCodeList().size() >= 7 && dataAccess.getMonthCodeList().size() < 11) {
            // height = 667 * TableLayout.ratio;
            // depthPan_height = (int) (449 * TableLayout.ratio);
            //
            // size = new double[][] { { TableLayout.FILL }, { depthPan_height / height, 12, TableLayout.FILL } };
            // depthAndEstPanel.setPreferredSize(new Dimension(872, (int) height));
            // } else if (dataAccess.getMonthCodeList().size() >= 11) {
            // height = 915 * TableLayout.ratio;
            // depthPan_height = (int) (558 * TableLayout.ratio);
            //
            // size = new double[][] { { TableLayout.FILL }, { depthPan_height / height, 12, TableLayout.FILL } };
            // depthAndEstPanel.setPreferredSize(new Dimension(872, (int) height));
            // }

            depthAndEstPanel.setLayout(new TableLayout(size));

            depthAndEstPanel.add(depthPanel, "0,0");
            depthAndEstPanel.add(easPanel, "0,2");

            depthPanel.repaintPanel();
            easPanel.repaintPanel();

            depthAndEstPanel.revalidate();
            depthAndEstPanel.repaint();

            depthAndEstPanel.setPreferredSize(new Dimension(889, (int) height));
            // if (monthListSize > 4) {
            // depthAndEstPanel.setPreferredSize(new Dimension(872, (int) height));
            // } else {
            //                
            // }

            // remark for topPanel combobox can input stock
            // topPanel.getFocus(true);

        }

    }

    // public void changeFutureCode2() {
    // getDataAccess().setUnderlyingCode(getTopPanel().getFutureCode());
    // changeMonth();
    // }

    public void changeMonth() {
        getDataAccess().setCurrentMonth(getTopPanel().getMonthCode(), this);
        getDataAccess().requestCurrentMonth(this);
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                getTopPanel().dataInit();
                if (getTopPanel().isDataInitDone()) {
                    changeFutureCode();
                }
            } else {
                getDataAccess().closeDataRequest(this);
                getDataAccess().closeFutureDepthRequest(this);
            }
        }

        if (isActive) {
            AHFTStatusProvider.active("HSI");
        } else {
            AHFTStatusProvider.inactive();
        }
    }

    public void active(String code) {
        setActive(true);
    }

    public void inactive() {
        setActive(false);
    }

    public void update(DataStruct dataStruct) {
        if (dataStruct != null && dataStruct instanceof QuoteQueue) {
            QuoteQueue queue = (QuoteQueue) dataStruct;
            getDataAccess().updateData(queue);
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    if (getDataAccess().isUpdatePanelA() || getDataAccess().isDepthDataUpdated()) {
                        depthPanel.refresh();
                    }
                    if (getDataAccess().isUpdatePanelB()) {
                        easPanel.refresh();
                    }
                }
            });
        }
    }

    public DepthDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(DepthDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public DepthTopPanel getTopPanel() {
        return topPanel;
    }

    public void setTopPanel(DepthTopPanel topPanel) {
        this.topPanel = topPanel;
    }

    public void clearData() {
    }

    public void regFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("FuturesScreen.Title_Text");
        this.setBackground(bgColor);
        depthAndEstPanel.setBackground(bgColor);
        topPanel.setColor();
        depthPanel.setColor();
        easPanel.setColor();
    }

    public void setFont() {
        topPanel.setFont();
        depthPanel.setFont();
        easPanel.setFont();

    }

    public void setText() {
        topPanel.setText();
        depthPanel.setText();
        easPanel.setText();
    }

    public synchronized void unRegFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    @Override
    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_DIVIDE:
            if (isCodeForce) {
                isCodeForce = false;
            } else {
                isCodeForce = true;
            }
            topPanel.getFocus(isCodeForce);
            break;
        default:
            break;
        }
    }

    @Override
    public void setFocus() {
        super.setFocus();
        topPanel.getFocus(true);
    }

    public JTextField getTextField() {
        return getTopPanel().getTextField();
    }

    public void setScrollPage(boolean isAdd) {
        if (isAdd) {
            scrollPane.scroll(SwingConstants.VERTICAL, 1);
        } else {
            scrollPane.scroll(SwingConstants.VERTICAL, -1);
        }
    }
}
