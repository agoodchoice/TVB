package com.etnet.ui.portfolio.summary;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.BevelBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQRadioButton;
import com.etnet.ui.mainwindowbar.envinfo.UpdatableClock;
import com.etnet.ui.portfolio.defaultscreen.PortfolioScreen;
import com.etnet.ui.portfolio.summary.bean.SummaryDataAccess;
import com.etnet.ui.translog.Util;

public class SummaryPanel extends InnerPanel {
    public SummaryPanel(Screen screen) {
        this.screen = screen;
        dataInit();
        setText();
        setColor();
        setFont();
        createGUI();
    }

    SummaryDataAccess dataAccess = new SummaryDataAccess();

    Font wordFont;
    Font bigFont;
    Font boldWordFont;
    Font numberFont;
    Color topBgColor;
    Color linkColor;
    Color bgColor;
    Color titleColor;
    Color fgColor;
    Color buttonColor;
    JPanel topPanel = new JPanel();
    // JPanel updateTimePanel = new JPanel();
    JPanel profitLosssTablePanel = new JPanel();

    IQLabel titleLabel = new IQLabel();
    IQLabel showLabel = new IQLabel();
    IQRadioButton absoluteValueButton = new IQRadioButton();
    IQLabel absoluteLabel = new IQLabel();
    IQRadioButton percentButton = new IQRadioButton();
    IQLabel percentLabel = new IQLabel();
    IQLabel updateTimeLabel = new IQLabel();
    IQLabel timeValueLabel = new IQLabel();
    public IQButton changePanelButton = new IQButton();
    public IQButton setupButton = new IQButton();
    ButtonGroup buttonGroup = new ButtonGroup();

    public void dataInit() {
        topProfitPanel.setDataAccess(dataAccess);
        topLossPanel.setDataAccess(dataAccess);
        overviewPanel.setDataAccess(dataAccess);
        chartPanel.setDataAccess(dataAccess);
    }

    OverviewPanel overviewPanel = new OverviewPanel();
    TopTenPanel topProfitPanel = new TopTenPanel();
    TopTenPanel topLossPanel = new TopTenPanel();
    TopTenChartPanel chartPanel = new TopTenChartPanel();
    IQLabel infoLabel = new IQLabel();

    public void createGUI() {
        double width = 890;
        double height = 593;
        double[][] size = {
                { 7 / width, 465 / width, 5 / width, 405 / width, 8 / width },
                { 38 / height, 10 / height, 202 / height, 5 / height, 64 / height, 7 / height, 240 / height,
                        22 / height, 5 / height } };
        this.setLayout(new TableLayout(size));
        this.add(overviewPanel, "1,2");
        this.add(chartPanel, "1,4,1,6");
        this.add(infoLabel, "1,7");
        this.add(profitLosssTablePanel, "3,2,3,7");
        {
            double panelHeight = 538;
            double[][] panelSize = { { TableLayout.FILL },
                    { 267 / panelHeight, 3 / panelHeight, 267 / panelHeight, 1 / panelHeight } };
            profitLosssTablePanel.setLayout(new TableLayout(panelSize));
            profitLosssTablePanel.add(topProfitPanel, "0,0");
            profitLosssTablePanel.add(topLossPanel, "0,2");
        }
        // this.add(topProfitPanel, "3,2,3,4");
        // this.add(topLossPanel, "3,6,3,7");
        this.add(topPanel, "0,0,4,0");
        // this.add(updateTimePanel, "0,1,4,1");

        overviewPanel.setBorder(BorderFactory.createBevelBorder(BevelBorder.RAISED));
        // topProfitPanel.setBorder(BorderFactory.createBevelBorder(BevelBorder.RAISED));
        profitLosssTablePanel.setBorder(BorderFactory.createBevelBorder(BevelBorder.RAISED));
        // topLossPanel.setBorder(BorderFactory.createBevelBorder(BevelBorder.RAISED));
        chartPanel.setBorder(BorderFactory.createBevelBorder(BevelBorder.RAISED));

        // topProfitPanel.setShowModeAndProfit(TopTenPanel.SHOWPERCENT, TopTenPanel.PROFIT);
        // topLossPanel.setShowModeAndProfit(TopTenPanel.SHOWPERCENT, TopTenPanel.LOSS);

        {
            height = 38;
            // double[][] topSize = {
            // { 8 / width, 242 / width, 497 / width, 78 / width, 6 / width, 54 / width, 9 / width },
            // { 7 / height, 24 / height, 7 / height } };
            double[][] topSize = {
                    { 10 / width, 122 / width, 38 / width, 20 / width, 71 / width, 20 / width, 114 / width,
                            197 / width, 87 / width, 40 / width, 22 / width, 80 / width, 4 / width, 57 / width,
                            8 / width }, { 7 / height, 24 / height, 7 / height } };
            topPanel.setLayout(new TableLayout(topSize));
            topPanel.add(titleLabel, "1,1");
            topPanel.add(showLabel, "2,1");
            topPanel.add(percentButton, "3,1");
            topPanel.add(absoluteValueButton, "5,1");
            topPanel.add(absoluteLabel, "6,1");
            topPanel.add(percentLabel, "4,1");
            topPanel.add(updateTimeLabel, "8,1");
            topPanel.add(timeValueLabel, "9,1");
            topPanel.add(changePanelButton, "11,1");
            topPanel.add(setupButton, "13,1");

            titleLabel.setHorizontalAlignment(SwingConstants.LEFT);
            showLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            absoluteLabel.setHorizontalAlignment(SwingConstants.LEFT);
            percentLabel.setHorizontalAlignment(SwingConstants.LEFT);
            updateTimeLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            timeValueLabel.setHorizontalAlignment(SwingConstants.CENTER);
            changePanelButton.setHorizontalAlignment(SwingConstants.CENTER);
            setupButton.setHorizontalAlignment(SwingConstants.CENTER);

            topPanel.setBorder(Util.createTitleBarBorder());

            changePanelButton.setMargin(new Insets(0, 0, 0, 0));
            setupButton.setMargin(new Insets(0, 0, 0, 0));
            buttonGroup.add(absoluteValueButton);
            buttonGroup.add(percentButton);
            percentButton.setSelected(true);

            titleLabel.setHorizontalAlignment(SwingConstants.LEFT);
            changePanelButton.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    ((PortfolioScreen) screen).changePanel();
                }
            });
            setupButton.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    ((PortfolioScreen) screen).showSetupDialog();
                }
            });
            percentButton.addChangeListener(new ChangeListener() {
                public void stateChanged(ChangeEvent e) {
                    if (percentButton.isSelected()) {
                        if (topProfitPanel.getShowMode() == TopTenPanel.SHOWPROFITLOSS) {
                            topProfitPanel.setShowMode(TopTenPanel.SHOWPERCENT);
                            topLossPanel.setShowMode(TopTenPanel.SHOWPERCENT);
                        }
                        if (chartPanel.getShowMode() == TopTenChartPanel.SHOWPROFITLOSS) {
                            chartPanel.setShowMode(TopTenChartPanel.SHOWPERCENT);
                        }
                    }
                }
            });

            absoluteValueButton.addChangeListener(new ChangeListener() {
                public void stateChanged(ChangeEvent e) {
                    if (absoluteValueButton.isSelected()) {
                        if (topProfitPanel.getShowMode() == TopTenPanel.SHOWPERCENT) {
                            topProfitPanel.setShowMode(TopTenPanel.SHOWPROFITLOSS);
                            topLossPanel.setShowMode(TopTenPanel.SHOWPROFITLOSS);
                        }
                        if (chartPanel.getShowMode() == TopTenChartPanel.SHOWPERCENT) {
                            chartPanel.setShowMode(TopTenChartPanel.SHOWPROFITLOSS);
                        }

                    }
                }
            });

            absoluteLabel.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    absoluteValueButton.setSelected(true);
                }
            });
            percentLabel.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    percentButton.setSelected(true);
                }

            });
        }

    }

    public static void main(String[] args) {
        Util.testPanel(new SummaryPanel(null), 890, 593);
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    Thread initThread;

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                if (initThread == null) {
                    Thread t = new Thread(new Runnable() {
                        public void run() {
                            dataAccess.requestPortfolio(SummaryPanel.this);
                            overviewPanel.refresh();
                            initThread = null;
                        }
                    });
                    initThread = t;
                    t.start();
                }
            } else {
                dataAccess.closeConnection(this);
            }
        }
    }

    public void updateScreen() {
        setActive(false);
        setActive(true);
    }

    public void setColor() {
        topBgColor = ResManager.getColor("Title_Bar_BG");
        linkColor = ResManager.getColor("Text_Link");
        bgColor = ResManager.getColor("Title_Bar_BG");
        titleColor = ResManager.getColor("Title_Text");
        fgColor = ResManager.getColor("Text");
        buttonColor = ResManager.getColor("TempButtonColor");
        Color buttonFgColor = ResManager.getColor("PortfolioScreen.ButtonFgColor");
        this.setBackground(bgColor);
        profitLosssTablePanel.setBackground(ResManager.getColor("Background_colour"));

        topPanel.setBackground(topBgColor);
        titleLabel.setForeground(titleColor);
        infoLabel.setForeground(titleColor);
        // changePanelButton.setForeground(fgColor);
        // setupButton.setForeground(fgColor);

        changePanelButton.setForeground(buttonFgColor);
        setupButton.setForeground(buttonFgColor);

        changePanelButton.setBackground(buttonColor);
        setupButton.setBackground(buttonColor);

        percentButton.setBackground(topBgColor);
        absoluteValueButton.setBackground(topBgColor);
        showLabel.setForeground(titleColor);
        absoluteLabel.setForeground(titleColor);
        percentLabel.setForeground(titleColor);
        updateTimeLabel.setForeground(titleColor);
        timeValueLabel.setForeground(titleColor);

        overviewPanel.setColor();
        topProfitPanel.setColor();
        topLossPanel.setColor();
        topProfitPanel.setShowModeAndProfit(TopTenPanel.SHOWPERCENT, TopTenPanel.PROFIT);
        topLossPanel.setShowModeAndProfit(TopTenPanel.SHOWPERCENT, TopTenPanel.LOSS);
        chartPanel.setColor();
    }

    public void setFont() {
        wordFont = ResManager.getFont("PortfolioScreen.summaryTabelText");
        bigFont = ResManager.getFont("PortfolioScreen.titleBar");
        boldWordFont = ResManager.getFont("PortfolioScreen.summaryTitleText");
        numberFont = ResManager.getFont("PortfolioScreen.summaryTabelNumber");
        Font smallWordFont = ResManager.getFont("PortfolioScreen.commonText");
        Font infoFont = ResManager.getFont("PortfolioScreen.summaryInfoFont");

        titleLabel.setBaseFont(bigFont);
        changePanelButton.setBaseFont(smallWordFont);
        setupButton.setBaseFont(smallWordFont);

        showLabel.setBaseFont(wordFont);
        absoluteLabel.setBaseFont(wordFont);
        percentLabel.setBaseFont(wordFont);
        updateTimeLabel.setBaseFont(wordFont);
        infoLabel.setBaseFont(infoFont);
        timeValueLabel.setBaseFont(numberFont);

        overviewPanel.setFont();
        topProfitPanel.setFont();
        topLossPanel.setFont();
        chartPanel.setFont();
    }

    public void setText() {
        titleLabel.setText(ResManager.getText("PortfolioScreen.summary.portfolioSummary"));
        changePanelButton.setText(ResManager.getText("PortfolioScreen.summary.portfolio"));
        setupButton.setText(ResManager.getText("PortfolioScreen.setup"));

        showLabel.setText(ResManager.getText("PortfolioScreen.summary.show"));
        absoluteLabel.setText(ResManager.getText("PortfolioScreen.summary.amount"));
        percentLabel.setText(ResManager.getText("PortfolioScreen.summary.percent"));
        updateTimeLabel.setText(ResManager.getText("PortfolioScreen.summary.updateTime"));
        infoLabel.setText(ResManager.getText("PortfolioScreen.MoneyTypeNotice"));
        overviewPanel.setText();
        topProfitPanel.setText();
        topLossPanel.setText();
        chartPanel.setText();
        dataAccess.setText();
    }

    public void update(DataStruct dataStruct) {
        if (dataStruct != null && dataStruct instanceof QuoteQueue) {
            dataAccess.updateData((QuoteQueue) dataStruct);
            if (dataAccess.isDataReady()) {
                dataAccess.reOrder();
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        overviewPanel.refresh();
                        chartPanel.refresh();
                        topProfitPanel.refresh();
                        topLossPanel.refresh();
                        long time = UpdatableClock.getTime();
                        if (time == 0) {
                            timeValueLabel.setText(null);
                        } else {
                            Date date = new Date(time);
                            SimpleDateFormat format = ETChartUtil.getDateFormat_GMT8("HH:mm");
                            String timeValue = format.format(date);
                            timeValueLabel.setText(timeValue);
                        }
                    }
                });
            }
        }
    }
}
