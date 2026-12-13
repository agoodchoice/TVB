package com.etnet.ui.setup;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.HandCursorMouseListener;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.ImageLabel;
import com.etnet.ui.componets.RoundBorder;
import com.etnet.ui.cookie.CookieManager;
import com.etnet.ui.mainwindowbar.newsbar.NewsBarScreen;
import com.etnet.ui.setup.childPanel.NewsSetImagePanel;
import com.etnet.ui.translog.Util;

public class NewsSetupPanel extends InnerPanel {
    JPanel newsSetPanel = new JPanel();
    JPanel priceTickerPanel = new JPanel();
    JPanel basePanel = new JPanel();

    IQLabel newsSetTextLabel = new IQLabel();
    IQLabel priceTickerTextLabel = new IQLabel();
    JPanel backPanel = new JPanel();
    IQButton backButton = new IQButton();

    NewsSetImagePanel chiNewsAndRumoulPanel = new NewsSetImagePanel();
    NewsSetImagePanel enNewsAndRumoulPanel = new NewsSetImagePanel();
    NewsSetImagePanel chiNewsAndPricTickerPanel = new NewsSetImagePanel();
    NewsSetImagePanel enNewsAndPricTickerPanel = new NewsSetImagePanel();

    IQLabel stockLabel = new IQLabel();
    IQLabel warLabel = new IQLabel();
    IQLabel cbbcLabel = new IQLabel();
    IQLabel[] portfolioLabelArray = new IQLabel[6];
    ImageLabel divLabel = new ImageLabel();

    public NewsSetupPanel() {
        createGUI();
        setColor();
        setFont();
        setText();
        dataInit();
    }

    //
    // @Override
    // protected void paintBorder(Graphics g) {
    // // TODO Auto-generated method stub
    // super.paintBorder(g);
    // }
    //
    // @Override
    // protected void paintComponent(Graphics g) {
    // // TODO Auto-generated method stub
    // super.paintComponent(g);
    // }

    public void createGUI() {
        double width = 890;
        double height = 555;
        double divWidth = 22d;
        double baseWidth = 225d;
        if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
            divWidth = 7d;
            baseWidth = 240d;
        }
        double[][] size = { { 23 / width, 867 / width },
                { 9 / height, 38 / height, 228 / height, divWidth / height, 33 / height, baseWidth / height } };
        this.setLayout(new TableLayout(size));
        this.add(newsSetTextLabel, "1,1");
        this.add(newsSetPanel, "1,2");
        this.add(divLabel, "1,3");
        this.add(priceTickerTextLabel, "1,4");
        this.add(basePanel, "1,5");

        this.setOpaque(true);

        newsSetTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
        priceTickerTextLabel.setHorizontalAlignment(SwingConstants.LEFT);

        {
            double newsSetWidth = 867;
            double newsSetHeight = 228;
            newsSetPanel.setOpaque(false);
            double[][] newsSetSize = {
                    { 15 / newsSetWidth, 375 / newsSetWidth, 61 / newsSetWidth, 375 / newsSetWidth, 41 / newsSetWidth },
                    { 104 / newsSetHeight, 10 / newsSetHeight, 104 / newsSetHeight, 10 / newsSetHeight } };
            newsSetPanel.setLayout(new TableLayout(newsSetSize));
            newsSetPanel.add(chiNewsAndRumoulPanel, "1,0");
            newsSetPanel.add(enNewsAndRumoulPanel, "3,0");
            newsSetPanel.add(chiNewsAndPricTickerPanel, "1,2");
            newsSetPanel.add(enNewsAndPricTickerPanel, "3,2");

            chiNewsAndRumoulPanel.setOpaque(true);
            enNewsAndRumoulPanel.setOpaque(true);
            chiNewsAndPricTickerPanel.setOpaque(true);
            enNewsAndPricTickerPanel.setOpaque(true);

            chiNewsAndRumoulPanel.addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changeNewsSet(0);
                }
            });
            enNewsAndRumoulPanel.addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changeNewsSet(1);
                }
            });
            chiNewsAndPricTickerPanel.addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changeNewsSet(2);
                }
            });
            enNewsAndPricTickerPanel.addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changeNewsSet(3);
                }
            });
        }

        {
            double basePanWidth = 867;
            double basePanHeight = 225;

            basePanel.setOpaque(false);
            for (int i = 0; i < portfolioLabelArray.length; i++) {
                portfolioLabelArray[i] = new IQLabel();
            }

            double[][] basePanelSize = {
                    { 6 / basePanWidth, 320 / basePanWidth, 400 / basePanWidth, 77 / basePanWidth, 65 / basePanWidth },
                    { 1 / basePanHeight, 25 / basePanHeight, 25 / basePanHeight, 25 / basePanHeight,
                            25 / basePanHeight, 25 / basePanHeight, 25 / basePanHeight, 25 / basePanHeight,
                            33 / basePanHeight, 1 / basePanHeight } };

            basePanel.setLayout(new TableLayout(basePanelSize));
            basePanel.add(priceTickerPanel, "1,1,1,8");
            basePanel.add(backButton, "3,8");

        }

        {
            double priceTickerWidth = 320;
            double priceTickerHeight = 208;
            priceTickerPanel.setOpaque(false);

            double ashareWidth = 0;
            double bottomWidth = 7;
            if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
                ashareWidth = TableLayout.FILL;
                bottomWidth = 1d;
            }

            double[][] priceTickerSize = {
                    { 4 / priceTickerWidth, 312 / priceTickerWidth, 4 / priceTickerWidth },
                    { 1 / priceTickerHeight, TableLayout.FILL, TableLayout.FILL, TableLayout.FILL, TableLayout.FILL,
                            TableLayout.FILL, TableLayout.FILL, TableLayout.FILL, TableLayout.FILL, ashareWidth,
                            bottomWidth / priceTickerHeight } };

            priceTickerPanel.setLayout(new TableLayout(priceTickerSize));

            priceTickerPanel.add(stockLabel, "1,1");
            priceTickerPanel.add(warLabel, "1,2");
            priceTickerPanel.add(cbbcLabel, "1,3");
            priceTickerPanel.add(portfolioLabelArray[0], "1,4");
            priceTickerPanel.add(portfolioLabelArray[1], "1,5");
            priceTickerPanel.add(portfolioLabelArray[2], "1,6");
            priceTickerPanel.add(portfolioLabelArray[3], "1,7");
            priceTickerPanel.add(portfolioLabelArray[4], "1,8");
            priceTickerPanel.add(portfolioLabelArray[5], "1,9");

            priceTickerPanel.setBorder(BorderFactory.createTitledBorder(""));

            stockLabel.setOpaque(true);
            warLabel.setOpaque(true);
            cbbcLabel.setOpaque(true);
            portfolioLabelArray[0].setOpaque(true);
            portfolioLabelArray[1].setOpaque(true);
            portfolioLabelArray[2].setOpaque(true);
            portfolioLabelArray[3].setOpaque(true);
            portfolioLabelArray[4].setOpaque(true);
            portfolioLabelArray[5].setOpaque(true);

            stockLabel.addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changePriceTickerSet(0);
                }
            });

            warLabel.addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changePriceTickerSet(1);
                }
            });

            cbbcLabel.addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changePriceTickerSet(2);
                }
            });

            portfolioLabelArray[0].addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changePriceTickerSet(3);
                }
            });

            portfolioLabelArray[1].addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changePriceTickerSet(4);
                }
            });

            portfolioLabelArray[2].addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changePriceTickerSet(5);
                }
            });

            portfolioLabelArray[3].addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changePriceTickerSet(6);
                }
            });

            portfolioLabelArray[4].addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changePriceTickerSet(7);
                }
            });

            portfolioLabelArray[5].addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changePriceTickerSet(8);
                }
            });

            backButton.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    IQController.getInstance().backToPrevMenuitem();
                }
            });
        }

    }

    boolean dataInitDone = false;

    public void dataInit() {
        priceTickerSets = new IQLabel[] { stockLabel, warLabel, cbbcLabel, portfolioLabelArray[0],
                portfolioLabelArray[1], portfolioLabelArray[2], portfolioLabelArray[3], portfolioLabelArray[4],
                portfolioLabelArray[5] };
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                // changePriceTickerSet(priceTickSetType);
                // changeNewsSet(newsSetType);

                /* read cookie */
                int newsSetType = -1;
                int priceTickSetType = -1;
                try {
                    newsSetType = Integer.parseInt(CookieManager.getValue(StaticConst.COOKIE_SETUP_NEWS));
                } catch (NumberFormatException e) {
                    newsSetType = -1;
                }
                try {
                    priceTickSetType = Integer.parseInt(CookieManager.getValue(StaticConst.COOKIE_SETUP_PRICETICK));
                } catch (NumberFormatException e) {
                    priceTickSetType = -1;
                }
                newsSetType = (newsSetType == -1) ? 0 : newsSetType;
                changeNewsSet(newsSetType);

                priceTickSetType = (priceTickSetType == -1) ? 0 : priceTickSetType;

                // Added by Kiki to handle the change of A-Share Access Right
                if (!AccessRightController.getInstance().isHaveAShareAccessRight() && priceTickSetType == 8) {
                    priceTickSetType = 0;
                }

                changePriceTickerSet(priceTickSetType);
                /* end */

                dataInitDone = true;
            }
        });
    }

    public static final int SHOWRUMOURBAR = 0;
    public static final int SHOWPRICETICKER = 1;

    public void setRumourBar(int type) {
        int tempNewsSetType = newsSetType;
        if (type == SHOWRUMOURBAR) {
            switch (tempNewsSetType) {
            case 0:
                tempNewsSetType = 0;
                break;
            case 1:
                tempNewsSetType = 1;
                break;
            case 2:
                tempNewsSetType = 0;
                break;
            case 3:
                tempNewsSetType = 1;
                break;
            }
        } else {
            switch (tempNewsSetType) {
            case 0:
                tempNewsSetType = 2;
                break;
            case 1:
                tempNewsSetType = 3;
                break;
            case 2:
                tempNewsSetType = 2;
                break;
            case 3:
                tempNewsSetType = 3;
                break;
            }
        }
        setNewsSetType(tempNewsSetType);
    }

    Color bidColor;
    Color askColor;
    Color highLightColor;
    Color bgColor;

    int newsSetType = 0;
    int priceTickSetType = 0;
    NewsSetImagePanel[] newsSetPanels = { chiNewsAndRumoulPanel, enNewsAndRumoulPanel, chiNewsAndPricTickerPanel,
            enNewsAndPricTickerPanel };

    public void changeNewsSet(int type) {
        if (!dataInitDone || type != newsSetType) {
            newsSetPanels[newsSetType].setSelected(false);
            newsSetPanels[type].setSelected(true);
            newsSetType = type;

            NewsBarScreen newsBarScreen = (NewsBarScreen) IQClient.getInstance().getIqController().getNewsBar();
            if (type == 0) {
                newsBarScreen.changeNewsLang(false);
                newsBarScreen.changePanel(true);
            } else if (type == 1) {
                newsBarScreen.changeNewsLang(true);
                newsBarScreen.changePanel(true);
            } else if (type == 2) {
                newsBarScreen.changeNewsLang(false);
                newsBarScreen.changePanel(false);
            } else if (type == 3) {
                newsBarScreen.changeNewsLang(true);
                newsBarScreen.changePanel(false);
            }

            CookieManager.setValue(StaticConst.COOKIE_SETUP_NEWS, Integer.toString(type));
        }
    }

    IQLabel[] priceTickerSets;

    public void changePriceTickerSet(int type) {
        if (!dataInitDone || type != priceTickSetType) {
            // priceTickerSets[priceTickSetType].setBorder(null);
            priceTickerSets[priceTickSetType].setBackground(bgColor);
            priceTickerSets[priceTickSetType].setForeground(bidColor);
            // priceTickerSets[type].setBorder(border);
            priceTickerSets[type].setBackground(highLightColor);
            priceTickerSets[type].setForeground(askColor);
            NewsBarScreen newsBarScreen = (NewsBarScreen) IQClient.getInstance().getIqController().getNewsBar();
            newsBarScreen.changePriceTicker(type);

            this.priceTickSetType = type;

            CookieManager.setValue(StaticConst.COOKIE_SETUP_PRICETICK, Integer.toString(type));
        }
    }

    public static void main(String[] args) {
        Util.testPanel(new NewsSetupPanel(), 890, 555);
    }

    boolean isActive;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
        if (isActive) {
            setNewsSetType(newsSetType);
            setPriceTickSetType(priceTickSetType);
        } else {
            ;
        }
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        ;
    }

    RoundBorder roundBorder;

    public void setColor() {
        bidColor = ResManager.getColor("SetupScreen.UnselectedItemFgColor");
        askColor = ResManager.getColor("SetupScreen.SelectedItemFgColor");
        // highLightColor = ResManager.getColor("setup.highlightColor");
        // highLightColor = ResManager.getColor("SetupScreen.SelectionButton");
        highLightColor = ResManager.getColor("SetupScreen.SelectedTabsBGColor");

        bgColor = ResManager.getColor("SetupScreen.SetupBG");
        roundBorder = new RoundBorder();
        roundBorder.setColor(bgColor);

        this.setBackground(bgColor);
        newsSetTextLabel.setForeground(ResManager.getColor("SetupScreen.TextColor"));
        priceTickerTextLabel.setForeground(ResManager.getColor("SetupScreen.TextColor"));

        stockLabel.setForeground(bidColor);
        warLabel.setForeground(bidColor);
        cbbcLabel.setForeground(bidColor);
        portfolioLabelArray[0].setForeground(bidColor);
        portfolioLabelArray[1].setForeground(bidColor);
        portfolioLabelArray[2].setForeground(bidColor);
        portfolioLabelArray[3].setForeground(bidColor);
        portfolioLabelArray[4].setForeground(bidColor);
        portfolioLabelArray[5].setForeground(bidColor);

        stockLabel.setBorder(roundBorder);
        warLabel.setBorder(roundBorder);
        cbbcLabel.setBorder(roundBorder);
        portfolioLabelArray[0].setBorder(roundBorder);
        portfolioLabelArray[1].setBorder(roundBorder);
        portfolioLabelArray[2].setBorder(roundBorder);
        portfolioLabelArray[3].setBorder(roundBorder);
        portfolioLabelArray[4].setBorder(roundBorder);
        portfolioLabelArray[5].setBorder(roundBorder);

        chiNewsAndRumoulPanel.setBorder(roundBorder);
        enNewsAndRumoulPanel.setBorder(roundBorder);
        chiNewsAndPricTickerPanel.setBorder(roundBorder);
        enNewsAndPricTickerPanel.setBorder(roundBorder);

        chiNewsAndRumoulPanel.setBackground(bgColor);
        enNewsAndRumoulPanel.setBackground(bgColor);
        chiNewsAndPricTickerPanel.setBackground(bgColor);
        enNewsAndPricTickerPanel.setBackground(bgColor);
        stockLabel.setBackground(bgColor);
        warLabel.setBackground(bgColor);
        cbbcLabel.setBackground(bgColor);
        portfolioLabelArray[0].setBackground(bgColor);
        portfolioLabelArray[1].setBackground(bgColor);
        portfolioLabelArray[2].setBackground(bgColor);
        portfolioLabelArray[3].setBackground(bgColor);
        portfolioLabelArray[4].setBackground(bgColor);
        portfolioLabelArray[5].setBackground(bgColor);
        // backButton.setBackground(ResManager.getColor("SetupScreen.SelectionButton"));
        backButton.setBackground(ResManager.getColor("SetupScreen.ButtonBgColor"));

        chiNewsAndRumoulPanel.setColor();
        enNewsAndRumoulPanel.setColor();
        chiNewsAndPricTickerPanel.setColor();
        enNewsAndPricTickerPanel.setColor();

        this.setIcon();
    }

    private void setIcon() {
        divLabel.setImage(ResManager.getIcon(StaticConst.ICON_SETUP_BORDER));

        if (ResManager.getLanguage() == ResManager.TC) {
            chiNewsAndRumoulPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_TC01));
            enNewsAndRumoulPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_TC03));
            chiNewsAndPricTickerPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_TC02));
            enNewsAndPricTickerPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_TC04));
        } else if (ResManager.getLanguage() == ResManager.SC) {
            chiNewsAndRumoulPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_SC01));
            enNewsAndRumoulPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_SC03));
            chiNewsAndPricTickerPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_SC02));
            enNewsAndPricTickerPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_SC04));
        } else {
            chiNewsAndRumoulPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_EN01));
            enNewsAndRumoulPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_EN03));
            chiNewsAndPricTickerPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_EN02));
            enNewsAndPricTickerPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_EN04));
        }
    }

    public void setFont() {
        Font textFont = ResManager.getFont("SetupScreen.textFont");
        // Font linkFont = ResManager.getFont("SetupScreen.textFont");
        Font linkFont = ResManager.getFont("SetupScreen.linktextFont");

        newsSetTextLabel.setBaseFont(textFont);
        priceTickerTextLabel.setBaseFont(textFont);

        stockLabel.setBaseFont(linkFont);
        warLabel.setBaseFont(linkFont);
        cbbcLabel.setBaseFont(linkFont);
        portfolioLabelArray[0].setBaseFont(linkFont);
        portfolioLabelArray[1].setBaseFont(linkFont);
        portfolioLabelArray[2].setBaseFont(linkFont);
        portfolioLabelArray[3].setBaseFont(linkFont);
        portfolioLabelArray[4].setBaseFont(linkFont);
        portfolioLabelArray[5].setBaseFont(linkFont);

        backButton.setBaseFont(textFont);

        chiNewsAndRumoulPanel.setFont();
        enNewsAndRumoulPanel.setFont();
        chiNewsAndPricTickerPanel.setFont();
        enNewsAndPricTickerPanel.setFont();
    }

    public void setText() {
        newsSetTextLabel.setText(ResManager.getText("SetupScreen.NewsBarSetup"));
        priceTickerTextLabel.setText(ResManager.getText("SetupScreen.PriceTickerSetup"));

        stockLabel.setText(ResManager.getText("SetupScreen.top10Stock"));
        warLabel.setText(ResManager.getText("SetupScreen.top10War"));
        cbbcLabel.setText(ResManager.getText("SetupScreen.top10CBBC"));
        String portfolioStr = ResManager.getText("NewsBarScreen.PORTFOLIO");
        backButton.setText(ResManager.getText("SetupScreen.Back"));
        for (int i = 0; i < portfolioLabelArray.length; i++) {
            IQLabel label = portfolioLabelArray[i];
            if (i < portfolioLabelArray.length - 1) {
                label.setText(portfolioStr + (i + 1));
            } else if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
                label.setText(ResManager.getText("PortfolioScreen.portfolioAShareDefaultName"));
            }
        }

        if (ResManager.getLanguage() == ResManager.TC) {
            // chiNewsAndRumoulPanel.setImageURI("resource/images/setup_newsbar_tc01.gif");
            // enNewsAndRumoulPanel.setImageURI("resource/images/setup_newsbar_tc03.gif");
            // chiNewsAndPricTickerPanel.setImageURI("resource/images/setup_newsbar_tc02.gif");
            // enNewsAndPricTickerPanel.setImageURI("resource/images/setup_newsbar_tc04.gif");
            chiNewsAndRumoulPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_TC01));
            enNewsAndRumoulPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_TC03));
            chiNewsAndPricTickerPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_TC02));
            enNewsAndPricTickerPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_TC04));
        } else if (ResManager.getLanguage() == ResManager.SC) {
            // chiNewsAndRumoulPanel.setImageURI("resource/images/setup_newsbar_sc01.gif");
            // enNewsAndRumoulPanel.setImageURI("resource/images/setup_newsbar_sc03.gif");
            // chiNewsAndPricTickerPanel.setImageURI("resource/images/setup_newsbar_sc02.gif");
            // enNewsAndPricTickerPanel.setImageURI("resource/images/setup_newsbar_sc04.gif");
            chiNewsAndRumoulPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_SC01));
            enNewsAndRumoulPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_SC03));
            chiNewsAndPricTickerPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_SC02));
            enNewsAndPricTickerPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_SC04));
        } else {
            // chiNewsAndRumoulPanel.setImageURI("resource/images/setup_newsbar_en01.gif");
            // enNewsAndRumoulPanel.setImageURI("resource/images/setup_newsbar_en03.gif");
            // chiNewsAndPricTickerPanel.setImageURI("resource/images/setup_newsbar_en02.gif");
            // enNewsAndPricTickerPanel.setImageURI("resource/images/setup_newsbar_en04.gif");
            chiNewsAndRumoulPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_EN01));
            enNewsAndRumoulPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_EN03));
            chiNewsAndPricTickerPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_EN02));
            enNewsAndPricTickerPanel.setImageIcon(ResManager.getIcon(StaticConst.ICON_SETUP_NEWSBAR_EN04));
        }

        chiNewsAndRumoulPanel.setTitle(ResManager.getText("SetupScreen.newsOption1"));
        enNewsAndRumoulPanel.setTitle(ResManager.getText("SetupScreen.newsOption2"));
        chiNewsAndPricTickerPanel.setTitle(ResManager.getText("SetupScreen.newsOption3"));
        enNewsAndPricTickerPanel.setTitle(ResManager.getText("SetupScreen.newsOption4"));
    }

    public int getPriceTickSetType() {
        return priceTickSetType;
    }

    public void setPriceTickSetType(int priceTickSetType) {
        // priceTickerSets[this.priceTickSetType].setBorder(null);
        priceTickerSets[this.priceTickSetType].setBackground(bgColor);
        priceTickerSets[this.priceTickSetType].setForeground(bidColor);
        // priceTickerSets[priceTickSetType].setBorder(border);
        priceTickerSets[priceTickSetType].setBackground(highLightColor);
        priceTickerSets[priceTickSetType].setForeground(askColor);
        this.priceTickSetType = priceTickSetType;
    }

    public int getNewsSetType() {
        return newsSetType;
    }

    public void setNewsSetType(int newsSetType) {
        newsSetPanels[this.newsSetType].setSelected(false);
        newsSetPanels[newsSetType].setSelected(true);
        this.newsSetType = newsSetType;
    }
}
