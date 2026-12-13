package com.etnet.ui.mainwindowbar.newsbar;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.RollComponent;
import com.etnet.ui.mainwindowbar.newsbar.bean.PriceTickerDataAccess;
import com.etnet.ui.translog.Util;

public class PriceTickerPanel extends InnerPanel {

    public PriceTickerPanel() {
        createGUI();
        this.setFont();
        this.setColor();
        this.setText();
    }

    RollPanel rollPanel = new RollPanel();

    List<RollComponent> panelList = new ArrayList<RollComponent>();

    IQLabel titleLabel = new IQLabel();

    public void createGUI() {
        double width = 890;
        // double height = 25;
        double[][] size = { { Top10Panel.titleWidth / width, TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));

        this.add(titleLabel, "0,0");
        this.add(rollPanel, "1,0");

        titleLabel.setPreString("  ");
    }

    private boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (panelList != null)
                for (int i = 0; i < panelList.size(); i++)
                    ((Top10Panel) panelList.get(i)).setScreen(screen);
            if (isActive) {
                for (int i = 0; i < panelList.size(); i++) {
                    ((Top10Panel) panelList.get(i)).setActive(true);
                }
                rollPanel.setActive(true);
                changeTitle();
                this.repaint();
            } else {
                rollPanel.setActive(false);
                for (int i = 0; i < panelList.size(); i++) {
                    ((Top10Panel) panelList.get(i)).setActive(false);
                }
                this.repaint();
            }
        }
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
    }

    public void setScreen(Screen screen) {
        this.screen = screen;
    }

    public void changeTitle() {
        List<RollComponent> panelList = rollPanel.getPanelList();
        if (panelList != null) {
            for (int i = 0; i < panelList.size(); i++) {
                RollComponent panel = panelList.get(i);
                if (panel.isShow()) {
                    String title = ((Top10Panel) panel).getTitle();
                    titleLabel.setText(title);
                    return;
                }
            }
        }
    }

    public void setText() {
        if (this.isActive) {
            this.setActive(false);
            PriceTickerDataAccess.setLanguage();
            PriceTickerDataAccess.textInit();
            changeTitle();
            this.setActive(true);
        } else {
            PriceTickerDataAccess.setLanguage();
            PriceTickerDataAccess.textInit();
        }
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("NewsBarScreen.PriceTickerBgColor");
        Color fgColor = ResManager.getColor("NewsBarScreen.PriceTickerFgColor");

        Color titleFgColor = ResManager.getColor("NewsBarScreen.PriceTickerFgColor4Title");

        this.setBackground(bgColor);
        titleLabel.setForeground(titleFgColor);

        List<RollComponent> panelList = rollPanel.getPanelList();
        if (panelList != null) {
            for (int i = 0; i < panelList.size(); i++) {
                Top10Panel panel = (Top10Panel) panelList.get(i);
                panel.setColor();
            }
        }
    }

    public void setFont() {
        Font baseWordFont = ResManager.getFont("NewsBarText");
        titleLabel.setBaseFont(baseWordFont);

        List<RollComponent> panelList = rollPanel.getPanelList();
        if (panelList != null) {
            for (int i = 0; i < panelList.size(); i++) {
                Top10Panel panel = (Top10Panel) panelList.get(i);
                panel.setFont();
            }
        }
    }

    public void changePriceTicker(int type) {
        panelList.clear();
        Top10Panel p;
        switch (type) {
        case 0:
            p = new Top10Panel();
            p.setType(PriceTickerDataAccess.TOP10GAINERS_STOCK);
            p.setPriceTickerPanel(this);
            panelList.add(p);
            p = new Top10Panel();
            p.setType(PriceTickerDataAccess.TOP10LOSERS_STOCK);
            p.setPriceTickerPanel(this);
            panelList.add(p);
            p = new Top10Panel();
            p.setType(PriceTickerDataAccess.TOP10TURNOVER_STOCK);
            p.setPriceTickerPanel(this);
            panelList.add(p);
            break;
        case 1:
            p = new Top10Panel();
            p.setType(PriceTickerDataAccess.TOP10GAINERS_WAR);
            p.setPriceTickerPanel(this);
            panelList.add(p);
            p = new Top10Panel();
            p.setType(PriceTickerDataAccess.TOP10LOSERS_WAR);
            p.setPriceTickerPanel(this);
            panelList.add(p);
            p = new Top10Panel();
            p.setType(PriceTickerDataAccess.TOP10TURNOVER_WAR);
            p.setPriceTickerPanel(this);
            panelList.add(p);
            break;
        case 2:
            p = new Top10Panel();
            p.setType(PriceTickerDataAccess.TOP10GAINERS_CBBC);
            p.setPriceTickerPanel(this);
            panelList.add(p);
            p = new Top10Panel();
            p.setType(PriceTickerDataAccess.TOP10LOSERS_CBBC);
            p.setPriceTickerPanel(this);
            panelList.add(p);
            p = new Top10Panel();
            p.setType(PriceTickerDataAccess.TOP10TURNOVER_CBBC);
            p.setPriceTickerPanel(this);
            panelList.add(p);
            break;
        case 3:
            p = new Top10Panel();
            p.setPortCode(1);
            p.setType(PriceTickerDataAccess.PORTFOLIO);
            p.setPriceTickerPanel(this);
            panelList.add(p);
            break;
        case 4:
            p = new Top10Panel();
            p.setPortCode(2);
            p.setType(PriceTickerDataAccess.PORTFOLIO);
            p.setPriceTickerPanel(this);
            panelList.add(p);
            break;
        case 5:
            p = new Top10Panel();
            p.setPortCode(3);
            p.setType(PriceTickerDataAccess.PORTFOLIO);
            p.setPriceTickerPanel(this);
            panelList.add(p);
            break;
        case 6:
            p = new Top10Panel();
            p.setPortCode(4);
            p.setType(PriceTickerDataAccess.PORTFOLIO);
            p.setPriceTickerPanel(this);
            panelList.add(p);
            break;
        case 7:
            p = new Top10Panel();
            p.setPortCode(5);
            p.setType(PriceTickerDataAccess.PORTFOLIO);
            p.setPriceTickerPanel(this);
            panelList.add(p);
            break;
        case 8:
            p = new Top10Panel();
            p.setPortCode(Util.getPortfolioAShareCode());
            p.setType(PriceTickerDataAccess.PORTFOLIO);
            p.setPriceTickerPanel(this);
            panelList.add(p);
            break;
        }
        rollPanel.setPanelList(panelList);
    }
}
