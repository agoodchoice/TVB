package com.etnet.ui.broker.analisisbybroker;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstraints;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.BrokerTransAnalysisScreen;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.broker.analisisbystock.AnaStockTransPanel;
import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTrapezoidTagPanel;
import com.etnet.ui.mainwindowbar.envinfo.UpdatableClock;
import com.etnet.ui.translog.Util;

public class AnaBrokerTransPanel extends InnerPanel {
    private IQLabel noteTextLabel = new IQLabel();
    private IQLabel timeLabel = new IQLabel();
    private InnerPanel activePanel;
    private TopTenTurnoverStockPanel topTenTurnoverStockPanel;
    private TopTenInOutFlowStockPanel topTenInOutFlowStockPanel;
    private BrokerTransAnalysisScreen screen;
    private String turnoverstock = "";
    private String buysellstock = "";

    private int sessionChanged = -1;

    private static final SimpleDateFormat timeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    public AnaBrokerTransPanel(BrokerTransAnalysisScreen screen) {
        this.screen = screen;
        createGUI();
    }

    IQTrapezoidTagPanel tagPanel = new IQTrapezoidTagPanel() {
        public void createGUI() {
            this.setTagHeight(22);
            this.setForespace(10);
            this.setTagStart(20);

            this.addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) {
                    sessionChanged = actionMouse(e);
                    changePanel(sessionChanged);
                }
            });
        }
    };

    private void changePanel(int sessionChanged) {
        if (sessionChanged == IQTrapezoidTagPanel.TAG_CHANGED) {
            if (tagPanel.getSelectedIndex() == 0) {
                AnaBrokerTransPanel.this.remove(topTenInOutFlowStockPanel);
                AnaBrokerTransPanel.this.add(topTenTurnoverStockPanel, "0,1,3,1");
                activePanel = topTenTurnoverStockPanel;
                topTenTurnoverStockPanel.setActive(true);
                topTenTurnoverStockPanel.setTableColumnWidth();
                topTenInOutFlowStockPanel.setActive(false);
            } else if (tagPanel.getSelectedIndex() == 1) {
                AnaBrokerTransPanel.this.remove(topTenTurnoverStockPanel);
                AnaBrokerTransPanel.this.add(topTenInOutFlowStockPanel, "0,1,3,1");
                activePanel = topTenInOutFlowStockPanel;
                topTenTurnoverStockPanel.setActive(false);
                topTenInOutFlowStockPanel.setActive(true);
                topTenInOutFlowStockPanel.setTableColumnWidth();
            }
            AnaBrokerTransPanel.this.validate();
            AnaBrokerTransPanel.this.repaint();
        }

    }

    public void createGUI() {
        double width = 890d;
        double height = 545d;	
        //double adj = 50.0;
        // double[][] size = { { 340 / width, 200 / width, 241 / width, 109 / width }, { 25 / height, 530 / height } };
        double[][] size = { { 480/ width, 10 / width, 291/ width, 109 / width }, { 25 / height, 530 / height } };
        this.setLayout(new TableLayout(size));

        topTenTurnoverStockPanel = new TopTenTurnoverStockPanel(screen, noteTextLabel, timeLabel);
        topTenInOutFlowStockPanel = new TopTenInOutFlowStockPanel(screen, noteTextLabel, timeLabel);

        this.add(tagPanel, "0,0");
        // this.add(noteTextLabel, "2,0");
        this.add(noteTextLabel, "1,0,2,0");
        
        noteTextLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        noteTextLabel.setVerticalAlignment(SwingConstants.CENTER);
        
        // this.add(noteTextLabel, new TableLayoutConstraints(2, 0, 2, 0, TableLayout.RIGHT, TableLayout.CENTER));
        this.add(timeLabel, "3,0");
        this.add(topTenTurnoverStockPanel, "0,1,3,1");

        activePanel = topTenTurnoverStockPanel;
    }

    public void changeDate(String date) {
        activePanel.changeDate(date);
    }

    public void cleanPanel() {
        if (activePanel.equals(topTenTurnoverStockPanel)) {
            topTenTurnoverStockPanel.clearData();
        } else {
            topTenInOutFlowStockPanel.cleanData();
        }
    }

    public void queryData() {
        if (activePanel.equals(topTenTurnoverStockPanel)) {
            topTenTurnoverStockPanel.queryData();
        } else {
            topTenInOutFlowStockPanel.queryData();
        }
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void reconnect() {
        // System.err.println("in AnaBrokerTransPanel, reconnect is called!!!");
        // setActive(false);
        // setActive(true);
        activePanel.reconnect();
    }

    public void setActive(boolean isActive) {
        // if (isActive != this.isActive)
        {
            this.isActive = isActive;
            if (isActive) {
                if (tagPanel != null) {
                    if (sessionChanged != -1) {
                        changePanel(sessionChanged);
                    }
                }
                if (sessionChanged != IQTrapezoidTagPanel.TAG_CHANGED) {
                    activePanel.setActive(true);
                }
                if (activePanel instanceof TopTenTurnoverStockPanel) {
                    // System.out.println("TopTenTurnoverStockPanel");
                    ((TopTenTurnoverStockPanel) activePanel).setTableColumnWidth();

                } else if (activePanel instanceof TopTenInOutFlowStockPanel) {
                    // System.out.println("TopTenInOutFlowStockPanel");
                    ((TopTenInOutFlowStockPanel) activePanel).setTableColumnWidth();
                }

            } else {
                activePanel.setActive(false);
            }
        }
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {

        activePanel.update(obj);
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                long time = UpdatableClock.getTime();
                if (time == 0) {
                    timeLabel.setText(null);
                } else {
                    long currentTimeMill = UpdatableClock.getTime();
                    Date date = new Date(currentTimeMill);
                    SimpleDateFormat format = ETChartUtil.getDateFormat_GMT8("yyyy-MM-dd HH:mm");
                    String timeStr = format.format(date);
                    timeLabel.setText(timeStr);
                }
            }
        });
    }

    public static void main(String[] args) {
        Util.testPanel(new AnaStockTransPanel(null), 890, 555);
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("Broker_OddRowBgColor");
        Color tagFgColor = ResManager.getColor("TranslogScreen.UnselectedTabsText");
        // Color tagBgColor = ResManager.getColor("Row_BG2");
        Color highLightTitleColor = ResManager.getColor("TranslogScreen.SelectedTabsText");
        Color textColor = ResManager.getColor("TextColor");

        // tagPanel.setBackground(bgColor);
        // tagPanel.setSelectedTagTitleColor(highLightTitleColor);
        // tagPanel.setUnSelectedTagTitleColor(tagFgColor);

        tagPanel.setOpaque(false);
        tagPanel.setTopLineColor(ResManager.getColor("TranslogScreen.HighlightLine"));
        tagPanel.setSelectedTopColor(ResManager.getColor("TranslogScreen.SelectedTabsBG"));
        tagPanel.setSelectedBottomColor(ResManager.getColor("TranslogScreen.SelectedTabsBG"));
        tagPanel.setSelectedTagTitleColor(ResManager.getColor("TranslogScreen.SelectedTabsText"));
        tagPanel.setUnSelectedTopColor(ResManager.getColor("TranslogScreen.UnselectedTabsBG"));
        tagPanel.setUnSelectedBottomColor(ResManager.getColor("TranslogScreen.UnselectedTabsBG"));
        tagPanel.setUnSelectedTagTitleColor(ResManager.getColor("TranslogScreen.UnselectedTabsText"));

        this.setBackground(bgColor);
        topTenTurnoverStockPanel.setColor();
        topTenInOutFlowStockPanel.setColor();
        noteTextLabel.setForeground(textColor);
        noteTextLabel.setBackground(bgColor);
        timeLabel.setForeground(textColor);
        timeLabel.setBackground(bgColor);
    }

    public void setFont() {
        Font titleFont = ResManager.getFont("BrokerTransScreen.TableContentRemark");
        Font noteFont = ResManager.getFont("BrokerTransScreen.TableContentNameFont");
        Font dateFont = ResManager.getFont("BrokerTransScreen.TableContentValueFont");
        topTenTurnoverStockPanel.setFont();
        topTenInOutFlowStockPanel.setFont();
        tagPanel.setTitleFont(titleFont);
        noteTextLabel.setBaseFont(noteFont);
        timeLabel.setBaseFont(dateFont);
        topTenTurnoverStockPanel.setFont();
        topTenInOutFlowStockPanel.setFont();
    }

    public void setText() {

        ArrayList<String> title = new ArrayList<String>();
        turnoverstock = ResManager.getText("BrokerTransScreen.turnoverstock");
        buysellstock = ResManager.getText("BrokerTransScreen.buysellstock");
        title.add(turnoverstock);
        title.add(buysellstock);
        tagPanel.setTitles(title);

        noteTextLabel.setText(ResManager.getText("BrokerTransScreen.Remark"));
        // Date time = envInfoScreen.getTime();
        // Date curDate = UpdatableClock.getClockDateTime();
        // String timeStr = timeFormat.format((Date) curDate);
        // timeLabel.setText(timeStr);
        long currentTimeMill = UpdatableClock.getTime();
        Date curDate = new Date(currentTimeMill);
        SimpleDateFormat format = ETChartUtil.getDateFormat_GMT8("yyyy-MM-dd HH:mm");
        String timeStr = format.format(curDate);
        timeLabel.setText(timeStr);

        turnoverstock = ResManager.getText("BrokerTransScreen.turnoverstock");
        buysellstock = ResManager.getText("BrokerTransScreen.buysellstock");
        title.clear();
        title.add(turnoverstock);
        title.add(buysellstock);
        topTenTurnoverStockPanel.setText();
        topTenInOutFlowStockPanel.setText();

    }

}
