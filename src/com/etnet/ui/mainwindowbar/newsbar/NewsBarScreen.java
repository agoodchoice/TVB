package com.etnet.ui.mainwindowbar.newsbar;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Date;
import java.util.Map;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.commandcontroller.CommandController;
import com.etnet.listener.heartbeatlistener.HeartBeatTimeListener;
import com.etnet.storage.iqstorage.NewsStorage;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.newsstruct.NewsInfo;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.RectBorder;
import com.etnet.ui.mainwindowbar.envinfo.EnvInfoPanel;
import com.etnet.ui.mainwindowbar.newsbar.bean.NewsDataAccess;
import com.etnet.ui.setup.NewsSetupPanel;
import com.etnet.ui.setup.SetupScreen;
import com.etnet.ui.translog.Util;

public class NewsBarScreen extends Screen {
    NewsDataAccess dataAccess = new NewsDataAccess();

    public NewsBarScreen() {
        dataAccess.setScreen(this);
        rumourPanel.setDataAccess(dataAccess);
        priceTickerPanel.setScreen(this);
        createGUI();
        setColor();
        setFont();
        setText();
    }

    IQLabel newsLabel = new IQLabel();
    IQLabel newsTimeLabel = new IQLabel();
    IQLabel newsTextLabel = new IQLabel();

    JPanel upPanel = new JPanel();
    RumourPanel rumourPanel = new RumourPanel();
    PriceTickerPanel priceTickerPanel = new PriceTickerPanel();

    EnvInfoPanel envInfoPanel = new EnvInfoPanel();
    HeartBeatTimeListener timeListener = new HeartBeatTimeListener() {
        public void timeUpdated(long millisecond) {
            envInfoPanel.updateTime(new Date(millisecond));
        }
    };

    boolean showRumourOrPriceTicker = true;// default rumour
    Color borderColor = new Color(153, 153, 153);

    public void createGUI() {
        double width = 890;
        double height = 51;
        double[][] size = { { 770 / width, 120 / width }, { 26 / height, 25 / height } };
        this.setLayout(new TableLayout(size));
        this.add(upPanel, "0,0");
        this.add(rumourPanel, "0,1");
        this.add(envInfoPanel, "1,0,1,1");

        {
            double upPanelWidth = 770;
            if (IQClient.isHsbcNewsFilter) {

                double[][] sizeA = { { 5 / upPanelWidth, 70 / upPanelWidth, 50 / upPanelWidth, 650 / upPanelWidth },
                        { TableLayout.FILL } };
                upPanel.setLayout(new TableLayout(sizeA));
                upPanel.add(newsTextLabel, "1,0");
                upPanel.add(newsTimeLabel, "2,0");
                upPanel.add(newsLabel, "3,0");

            } else {
                double[][] sizeA = { { 70 / upPanelWidth, 50 / upPanelWidth, 650 / upPanelWidth }, { TableLayout.FILL } };
                upPanel.setLayout(new TableLayout(sizeA));
                upPanel.add(newsTextLabel, "0,0");
                upPanel.add(newsTimeLabel, "1,0");
                upPanel.add(newsLabel, "2,0");
                newsTextLabel.setPreString("  ");
            }

            upPanel.setBorder(new RectBorder(borderColor, 1, false, false, true, false));
            newsTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
            newsTimeLabel.setHorizontalAlignment(SwingConstants.CENTER);
            newsLabel.setHorizontalAlignment(SwingConstants.LEFT);

            newsLabel.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    NewsInfo info = dataAccess.getNewsInfo();
                    if (info != null) {
                        // System.out.println("NewsID: " + info.getNewsID());
                        // System.out.println("NewsType: " + info.getNewsType());
                        Map map = IQController.getInstance().getParamMap(IQClient.NEWS_ID);
                        map.put(StaticConst.SCREENPARAM_NEWSID, info.getNewsID());
                        map.put(StaticConst.SCREENPARAM_NEWSTYPE, info.getNewsType());
                        IQController.getInstance().userPressedMenuitem(IQClient.NEWS_ID, map);
                    }
                }

                public void mouseEntered(MouseEvent e) {
                    if (newsLabel.getText() != null && !newsLabel.getText().equals("")) {
                        Object source = e.getSource();
                        if (source instanceof JComponent) {
                            ((JComponent) source).setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                        }
                    }
                }

                public void mouseExited(MouseEvent e) {
                    if (newsLabel.getText() != null && !newsLabel.getText().equals("")) {
                        Object source = e.getSource();
                        if (source instanceof JComponent) {
                            ((JComponent) source).setCursor(Cursor.getDefaultCursor());
                        }
                    }
                }
            });
        }

        rumourPanel.getChangePanelLabel().addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                changePanel(false);
            }

            public void mouseEntered(MouseEvent e) {
                JComponent c = (JComponent) e.getSource();
                c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            public void mouseExited(MouseEvent e) {
                JComponent c = (JComponent) e.getSource();
                c.setCursor(Cursor.getDefaultCursor());
            }

        });

        priceTickerPanel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                changePanel(true);
            }

            public void mouseEntered(MouseEvent e) {
                priceTickerPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            public void mouseExited(MouseEvent e) {
                priceTickerPanel.setCursor(Cursor.getDefaultCursor());
            }
        });

    }

    public void changePanel(boolean showRumourOrPriceTicker) {
        if (this.showRumourOrPriceTicker != showRumourOrPriceTicker) {
            this.showRumourOrPriceTicker = showRumourOrPriceTicker;
            if (showRumourOrPriceTicker) {
                this.remove(priceTickerPanel);
                priceTickerPanel.setActive(false);
                rumourPanel.setActive(true);
                this.add(rumourPanel, "0,1");
                this.revalidate();
                this.repaint();
                SetupScreen screen = (SetupScreen) IQClient.getInstance().getIqController()
                        .getScreen(IQClient.SETUP_ID);
                screen.getNewsSetupPanel().setRumourBar(NewsSetupPanel.SHOWRUMOURBAR);
            } else {
                this.remove(rumourPanel);
                rumourPanel.setActive(false);
                priceTickerPanel.setActive(true);
                this.add(priceTickerPanel, "0,1");
                this.revalidate();
                this.repaint();
                SetupScreen screen = (SetupScreen) IQClient.getInstance().getIqController()
                        .getScreen(IQClient.SETUP_ID);
                if (screen != null) {
                    screen.getNewsSetupPanel().setRumourBar(NewsSetupPanel.SHOWPRICETICKER);
                }
            }
        }
    }

    boolean engOrChi = false;

    public void changeNewsLang(boolean engOrChi) {
        if (this.engOrChi != engOrChi) {
            dataAccess.unRequestNewsData();
            if (engOrChi) {
                dataAccess.setNewsType(NewsStorage.EN_ETNET_NEWS);
                // System.out.println("set newstype eng");
            } else {
                // System.out.println("set newstype chi");
                dataAccess.setNewsType(NewsStorage.ETNET_NEWS);
            }

            dataAccess.setUserSwapNewsLang(true);
            dataAccess.setUserSwapRumourLang(true);

            dataAccess.requestNewsData();
            this.engOrChi = engOrChi;
        }
    }

    public void refreshNews(NewsInfo info) {
        if (info != null) {
            newsLabel.setText(info.getNewsHeadLine());
            String time = info.getNewsDateTime();
            if (time != null) {
                newsTimeLabel.setText(Util.timeFormat(time));
            }
        } else {
            clearNews();
        }
    }

    public void clearNews() {
        newsLabel.setText(null);
        newsTimeLabel.setText(null);
    }

    public static void main(String[] args) {
        Util.testPanel(new NewsBarScreen(), 770, 51);
    }

    private boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                if (IQClient.isHsbcNewsFilter) {
                    if (IQClient.defLanguage == ResManager.ENG) {
                        dataAccess.setNewsType(NewsStorage.EN_ETNET_NEWS);
                        // System.out.println("init newstype eng");
                    } else {
                        // System.out.println("init newstype chi");
                        dataAccess.setNewsType(NewsStorage.ETNET_NEWS);
                    }
                }
                
                dataAccess.requestNewsData();

                if (showRumourOrPriceTicker) {
                    rumourPanel.setActive(true);
                } else {
                    priceTickerPanel.setActive(true);
                }
            } else {
                dataAccess.unRequestNewsData();
                if (showRumourOrPriceTicker) {
                    rumourPanel.setActive(false);
                } else {
                    priceTickerPanel.setActive(false);
                }
            }
        }
    }

    public void changePriceTicker(int type) {
        if (priceTickerPanel.isActive()) {
            priceTickerPanel.setActive(false);
            priceTickerPanel.changePriceTicker(type);
            priceTickerPanel.setActive(true);
        } else {
            priceTickerPanel.changePriceTicker(type);
        }
    }

    public void active(String code) {
        setActive(true);
    }

    public void inactive() {
        setActive(false);
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("NewsBarScreen.NewsBarBgColor");
        borderColor = ResManager.getColor("NewsBarScreen.NewsBarBorderColor");
        Color headlineTimeFgColor = ResManager.getColor("NewsBarScreen.NewsHeadlineTimeFgColor");
        Color headlineContentFgColor = ResManager.getColor("NewsBarScreen.NewsHeadlineContentFgColor");
        Color titleFgColor = ResManager.getColor("NewsBarScreen.NewsTitleFgColor");

        upPanel.setBackground(bgColor);
        upPanel.setBorder(new RectBorder(borderColor, 1, false, false, true, false));
        newsLabel.setForeground(headlineContentFgColor);
        newsTimeLabel.setForeground(headlineTimeFgColor);
        newsTextLabel.setForeground(titleFgColor);

        rumourPanel.setColor();
        priceTickerPanel.setColor();
        envInfoPanel.setColor();
    }

    public void setFont() {
        Font wordFont = ResManager.getFont("NewsBarText");
        Font numberFont = ResManager.getFont("NewsBarTime");
        Font chiFont = ResManager.getFont("NewsBarTextChi");

        newsLabel.setBaseFont(chiFont);
        newsTimeLabel.setBaseFont(numberFont);
        newsTextLabel.setBaseFont(wordFont);
        rumourPanel.setFont();
        priceTickerPanel.setFont();

        envInfoPanel.setFont();
    }

    public void setText() {
        rumourPanel.setText();
        priceTickerPanel.setText();

        if (IQClient.isHsbcNewsFilter) {
            newsTextLabel.setText(ResManager.getText("NewsBarScreen.NEWS_HSBC"));
        } else {
            newsTextLabel.setText(ResManager.getText("NewsBarScreen.NEWS"));
        }

        envInfoPanel.setText();
    }

    public void update(final DataStruct dataStruct) {
    	
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
            	dataAccess.update(dataStruct);
            }});
    }

    public HeartBeatTimeListener getTimeListener() {
        return timeListener;
    }

    public void setTimeListener(HeartBeatTimeListener timeListener) {
        this.timeListener = timeListener;
    }

    public RumourPanel getRumourPanel() {
        return rumourPanel;
    }

    public void setRumourPanel(RumourPanel rumourPanel) {
        this.rumourPanel = rumourPanel;
    }

    public void setCommandController(CommandController commandController) {
        super.setCommandController(commandController);
        envInfoPanel.setCommandController(commandController);
    }
}
