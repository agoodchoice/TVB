package com.etnet.ui.broker.analisisbystock;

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
import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTrapezoidTagPanel;
import com.etnet.ui.mainwindowbar.envinfo.UpdatableClock;
import com.etnet.ui.translog.Util;

public class AnaStockTransPanel extends InnerPanel {
    // private Color tagFgColor = new Color(72, 74, 74);
    // private Font titleFont = new Font("新體明細", Font.BOLD, 13);
    // private Font noteFont = new Font("新體明細", Font.PLAIN, 13);
    // private Font dateFont = new Font("Arial", Font.BOLD, 13);
    // private Color bgColor = new Color(241, 241, 241);
    // private Color titleColor = new Color(51, 153, 204);

    private IQLabel noteTextLabel = new IQLabel();
    private IQLabel timeLabel = new IQLabel();
    private InnerPanel activePanel;
    private TopTenTurnoverBrokerPanel topTenTurnoverBrokerPanel;
    private TopTenInOutFlowBrokerPanel topTenInOutFlowBrokerPanel;
    private BrokerTransAnalysisScreen screen;
    private ArrayList<String> title;
    private String turnoverbroker = "";
    private String buysellbroker = "";

    private int sessionTab = -1;

    private static final SimpleDateFormat timeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    public AnaStockTransPanel(BrokerTransAnalysisScreen screen) {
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
                    sessionTab = actionMouse(e);
                    changePanel(sessionTab);
                }
            });
        }
    };

    public int getSessionChanged() {
        return this.sessionTab;
    }

    public void changePanel(int sessionChanged) {
        if (sessionChanged == -1) {
            sessionTab = 0;
            return;
        }
        if (sessionChanged == IQTrapezoidTagPanel.TAG_CHANGED) {
            if (tagPanel.getSelectedIndex() == 0) {
                AnaStockTransPanel.this.remove(topTenInOutFlowBrokerPanel);
                AnaStockTransPanel.this.add(topTenTurnoverBrokerPanel, "0,1,3,1");
                activePanel = topTenTurnoverBrokerPanel;
                topTenTurnoverBrokerPanel.setActive(true);
                topTenTurnoverBrokerPanel.setTableColumnWidth();
                topTenInOutFlowBrokerPanel.setActive(false);
            } else if (tagPanel.getSelectedIndex() == 1) {
                AnaStockTransPanel.this.remove(topTenTurnoverBrokerPanel);
                AnaStockTransPanel.this.add(topTenInOutFlowBrokerPanel, "0,1,3,1");
                activePanel = topTenInOutFlowBrokerPanel;
                topTenTurnoverBrokerPanel.setActive(false);
                topTenInOutFlowBrokerPanel.setActive(true);
                topTenInOutFlowBrokerPanel.setTableColumnWidth();
            }
            AnaStockTransPanel.this.validate();
            AnaStockTransPanel.this.repaint();
        }
    }

    public void createGUI() {
        double width = 890d;
        double height = 545d;
        double[][] size = { { 480 / width, 10 / width, 291 / width, 109 / width }, { 25 / height, 530 / height } };
        this.setLayout(new TableLayout(size));

        // Date curDate = UpdatableClock.getClockDateTime();
        // String timeStr = timeFormat.format((Date) curDate);
        // timeLabel.setText(timeStr);
        setUpdateTime();

        topTenTurnoverBrokerPanel = new TopTenTurnoverBrokerPanel(screen, noteTextLabel, timeLabel);
        topTenInOutFlowBrokerPanel = new TopTenInOutFlowBrokerPanel(screen);


        
        noteTextLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        noteTextLabel.setVerticalAlignment(SwingConstants.CENTER);
        
        this.add(tagPanel, "0,0");
        
        this.add(noteTextLabel, "1,0,2,0");
        //this.add(noteTextLabel, new TableLayoutConstraints(2, 0, 2, 0, TableLayout.RIGHT, TableLayout.CENTER));
        this.add(timeLabel, "3,0");
        this.add(topTenTurnoverBrokerPanel, "0,1,3,1");

        activePanel = topTenTurnoverBrokerPanel;
    }

    public void setUpdateTime() {
        long currentTimeMill = UpdatableClock.getTime();
        Date date = new Date(currentTimeMill);
        SimpleDateFormat format = ETChartUtil.getDateFormat_GMT8("yyyy-MM-dd HH:mm");
        String timeStr = format.format(date);
        timeLabel.setText(timeStr);
    }

    public void changeDate(String date) {
        activePanel.changeDate(date);
    }

    public void queryData() {
        if (activePanel.equals(topTenTurnoverBrokerPanel)) {
            topTenTurnoverBrokerPanel.queryData();
        } else {
            topTenInOutFlowBrokerPanel.queryData();
        }

        setUpdateTime();

    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void reconnect() {
        setActive(false);
        setActive(true);
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                if (tagPanel != null) {
                    changePanel(sessionTab);
                }
                if (sessionTab != IQTrapezoidTagPanel.TAG_CHANGED) {
                    activePanel.setActive(true);
                }
                if (activePanel instanceof TopTenTurnoverBrokerPanel) {
                    // System.out.println("TopTenTurnoverBrokerPanel");
                    ((TopTenTurnoverBrokerPanel) activePanel).setTableColumnWidth();
                } else if (activePanel instanceof TopTenInOutFlowBrokerPanel) {
                    // System.out.println("TopTenInOutFlowBrokerPanel");
                    ((TopTenInOutFlowBrokerPanel) activePanel).setTableColumnWidth();
                }
            } else {
                activePanel.setActive(false);
            }
        }
    }

    public void update(DataStruct dataStruct) throws InterruptedException, InvocationTargetException {
        activePanel.update(dataStruct);
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                long time = UpdatableClock.getTime();
                if (time == 0) {
                    timeLabel.setText(null);
                } else {
                    setUpdateTime();
                }
            }
        });

    }

    public static void main(String[] args) {
        Util.testPanel(new AnaStockTransPanel(null), 890, 555);
    }

    public void setColor() {
        // Color tagFgColor = new Color(72, 74, 74);
        // Color bgColor = new Color(241, 241, 241);
        // Color titleColor = new Color(51, 153, 204);
        Color tagFgColor = ResManager.getColor("TranslogScreen.UnselectedTabsText");
        Color bgColor = ResManager.getColor("Broker_OddRowBgColor");
        // Color tagBgColor = ResManager.getColor("Row_BG2");
        Color highLightTitleColor = ResManager.getColor("TranslogScreen.SelectedTabsText");
        Color textColor = ResManager.getColor("TextColor");
        this.setBackground(bgColor);

        // tagPanel.setSelectedTagTitleColor(highLightTitleColor);
        // tagPanel.setUnSelectedTagTitleColor(tagFgColor);
        // tagPanel.setBackground(bgColor);

        tagPanel.setOpaque(false);
        tagPanel.setTopLineColor(ResManager.getColor("TranslogScreen.HighlightLine"));
        tagPanel.setSelectedTopColor(ResManager.getColor("TranslogScreen.SelectedTabsBG"));
        tagPanel.setSelectedBottomColor(ResManager.getColor("TranslogScreen.SelectedTabsBG"));
        tagPanel.setSelectedTagTitleColor(ResManager.getColor("TranslogScreen.SelectedTabsText"));
        tagPanel.setUnSelectedTopColor(ResManager.getColor("TranslogScreen.UnselectedTabsBG"));
        tagPanel.setUnSelectedBottomColor(ResManager.getColor("TranslogScreen.UnselectedTabsBG"));
        tagPanel.setUnSelectedTagTitleColor(ResManager.getColor("TranslogScreen.UnselectedTabsText"));

        topTenTurnoverBrokerPanel.setColor();
        topTenInOutFlowBrokerPanel.setColor();
        noteTextLabel.setForeground(textColor);
        noteTextLabel.setBackground(bgColor);
        timeLabel.setForeground(textColor);
        timeLabel.setBackground(bgColor);
    }

    public void setFont() {
        Font titleFont = ResManager.getFont("BrokerTransScreen.chartTitle");
        Font noteFont = ResManager.getFont("BrokerTransScreen.TableHeaderNameFont");
        Font dateFont = ResManager.getFont("BrokerTransScreen.TableContentValueFont");
        noteTextLabel.setBaseFont(noteFont);
        timeLabel.setBaseFont(dateFont);
        tagPanel.setTitleFont(titleFont);
        topTenTurnoverBrokerPanel.setFont();
        topTenInOutFlowBrokerPanel.setFont();
    }

    public void setText() {
        noteTextLabel.setText(ResManager.getText("BrokerTransScreen.Remark"));
        Date curDate = UpdatableClock.getClockDateTime();
        String timeStr = timeFormat.format((Date) curDate);
        timeLabel.setText(timeStr);

        title = new ArrayList<String>();
        turnoverbroker = ResManager.getText("BrokerTransScreen.turnoverbroker");
        buysellbroker = ResManager.getText("BrokerTransScreen.buysellbroker");
        title.add(turnoverbroker);
        title.add(buysellbroker);
        tagPanel.setTitles(title);
        topTenTurnoverBrokerPanel.setText();
        topTenInOutFlowBrokerPanel.setText();
    }

}
