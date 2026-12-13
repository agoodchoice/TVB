package com.etnet.ui.setup;

import info.clearthought.layout.TableLayout;

import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Map;

import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.client.IQClient;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTrapezoidTagPanel;
import com.etnet.ui.cookie.CookieManager;
import com.etnet.ui.mainwindowbar.newsbar.NewsBarScreen;
import com.etnet.ui.translog.Util;

public class SetupScreen extends Screen {
    JPanel topPanel = new JPanel();
    GeneralSetupPanel generalSetupPanel = new GeneralSetupPanel();
    DisclaimerPanel disclaimerPanel = new DisclaimerPanel();
    NewsSetupPanel newsSetupPanel = new NewsSetupPanel();
    IQTrapezoidTagPanel tpanel;
    IQLabel setupTextLabel = new IQLabel();
    InnerPanel activePanel = generalSetupPanel;

    private static SetupScreen setupScreen;

    public static SetupScreen getInstance() {
        if (setupScreen == null) {
            setupScreen = new SetupScreen(IQClient.SETUP_ID);
        }
        return setupScreen;
    }

    private SetupScreen(Integer ID) {
        super(ID);
        this.creatGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    public void creatGUI() {
        double height = 593;
        double width = 890;
        double[][] size = { { TableLayout.FILL }, { 38 / height, 555 / height } };
        this.setLayout(new TableLayout(size));

        this.add(topPanel, "0,0");
        this.add(generalSetupPanel, "0,1");

        {
            tpanel = new IQTrapezoidTagPanel() {
                ArrayList<String> title = null;

                public void createGUI() {
                    this.setTagHeight(28);
                    this.setForespace(5);
                    this.setTagStart(4);
                    title = new ArrayList<String>();
                    this.setTitles(title);

                    this.addMouseListener(new MouseAdapter() {
                        public void mousePressed(MouseEvent e) {
                            int changed = actionMouse(e);
                            if (changed == IQTrapezoidTagPanel.TAG_CHANGED) {
                                changeTab();
                            }
                        }
                    });
                }
            };
            tpanel.setRoundRectStyle(true);

            double topHeight = 38;

            double[][] topSize = { { 110 / width, 557 / width, 223 / width }, { 8 / topHeight, 30 / topHeight } };
            topPanel.setLayout(new TableLayout(topSize));

            topPanel.add(setupTextLabel, "0,1");
            topPanel.add(tpanel, "1,1");

            setupTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        }
    }

    public static void main(String[] args) {
        SetupScreen screen = new SetupScreen(1386);
        Util.testPanel(screen, 890, 595);
    }

    public void setColor() {
        this.setBackground(ResManager.getColor("SetupScreen.SetupBG"));
        topPanel.setBackground(ResManager.getColor("SetupScreen.TitleBarBGColor"));
        topPanel.setBorder(Util.createTitleBarBorder());
        setupTextLabel.setForeground(ResManager.getColor("SetupScreen.TitleTextColor"));

        tpanel.setBackground(ResManager.getColor("SetupScreen.TitleBarBGColor"));
        tpanel.setUnSelectedTabBgColor(ResManager.getColor("SetupScreen.UnselectedTabsBGColor"));
        tpanel.setUnSelectedTagTitleColor(ResManager.getColor("SetupScreen.UnselectedTabFgColor"));
        tpanel.setSelectedTabBgColor(ResManager.getColor("SetupScreen.SelectedTabsBGColor"));
        tpanel.setSelectedTagTitleColor(ResManager.getColor("SetupScreen.SelectedTabFgColor"));

        generalSetupPanel.setColor();
        disclaimerPanel.setColor();
        newsSetupPanel.setColor();
        tpanel.repaint();
    }

    public void setFont() {
        Font titleFont = ResManager.getFont("TranslogScreen.TapTitle");
        tpanel.setTitleFont(titleFont);
        setupTextLabel.setBaseFont(ResManager.getFont("SetupScreen.titleTextFont"));
        generalSetupPanel.setFont();
        disclaimerPanel.setFont();
        newsSetupPanel.setFont();
        tpanel.repaint();
    }

    public void setText() {
        tpanel.getTitles().clear();
        if (IQClient.getInstance().allowGeneralSetup()) {
            tpanel.getTitles().add(ResManager.getText("SetupScreen.GeneralSetup"));
        } else {
            if (activePanel != newsSetupPanel) {
                this.remove(activePanel);
                activePanel.setActive(false);
                activePanel = newsSetupPanel;
                this.add(activePanel, "0,1");
                activePanel.setActive(true);
            }
        }
        tpanel.getTitles().add(ResManager.getText("SetupScreen.NewsBar&PriceTickerSetup"));
        tpanel.getTitles().add(ResManager.getText("SetupScreen.DisclaimerTabName"));
        setupTextLabel.setText(ResManager.getText("SetupScreen.Setup"));

        generalSetupPanel.setText();
        disclaimerPanel.setText();
        newsSetupPanel.setText();
        disclaimerPanel.repaint();
        tpanel.repaint();
    }

    public void update(DataStruct dataStruct) {
        ;
    }

    boolean isActive = false;

    public void setActive(boolean isActive) {
        if (this.isActive != isActive) {
            activePanel.setActive(isActive);
        }
    }

    public void active(String code) {
        // CookieManager.readCookies();
        setActive(true);
    }

    public void inactive() {
        CookieManager.saveCookies();
        CookieManager.readCookies();
        setActive(false);
    }

    public NewsSetupPanel getNewsSetupPanel() {
        return newsSetupPanel;
    }

    public void setNewsSetupPanel(NewsSetupPanel newsSetupPanel) {
        this.newsSetupPanel = newsSetupPanel;
    }

    public void changeLanguage(int lan) {
        generalSetupPanel.changeLanguageState(lan);

        if (IQClient.isHsbcNewsFilter) {
            NewsBarScreen newsBarScreen = (NewsBarScreen) IQClient.getInstance().getIqController().getNewsBar();
            if (lan == ResManager.TC || lan == ResManager.SC) {
                newsBarScreen.changeNewsLang(false);
            } else if (lan == ResManager.ENG) {
                newsBarScreen.changeNewsLang(true);
            }
        }
    }

    public void changeTab() {
        if (tpanel.getSelectedIndex() == 0) {
            SetupScreen.this.remove(activePanel);
            activePanel.setActive(false);
            activePanel = generalSetupPanel;
            SetupScreen.this.add(activePanel, "0,1");
            activePanel.setActive(true);
        } else if (tpanel.getSelectedIndex() == 1) {
            SetupScreen.this.remove(activePanel);
            activePanel.setActive(false);
            activePanel = newsSetupPanel;
            SetupScreen.this.add(activePanel, "0,1");
            activePanel.setActive(true);
        } else if (tpanel.getSelectedIndex() == 2) {
            SetupScreen.this.remove(activePanel);
            activePanel.setActive(false);
            activePanel = disclaimerPanel;
            SetupScreen.this.add(activePanel, "0,1");
            activePanel.setActive(true);
        }
        SetupScreen.this.validate();
        SetupScreen.this.repaint();
    }

    public void active(Map<Object, Object> linkInfoMap) {
        Object option = linkInfoMap.get(StaticConst.SCREENPARAM_OPTION);
        if (option == StaticConst.SCREENOPTION_SETUP_DISCLAIMER) {
            tpanel.setSelectedIndex(2);
            changeTab();
        } else {
            tpanel.setSelectedIndex(0);
            changeTab();
        }

    }
}
