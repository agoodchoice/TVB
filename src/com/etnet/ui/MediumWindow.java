package com.etnet.ui;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.CardLayout;
import java.awt.Color;

import javax.swing.Icon;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.client.StaticConst;
import com.etnet.commandcontroller.CommandController;
import com.etnet.listener.heartbeatlistener.HeartBeatTimeListener;
import com.etnet.ui.comm.FunctionView;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.ScalePanel;
import com.etnet.ui.mainwindowbar.newsbar.NewsBarScreen;
import com.etnet.ui.miq.medindexbar.MedIndexBarScreen;
import com.etnet.ui.miq.medmenubar.MedMenuBar;
import com.etnet.ui.miq.mednewsbar.MedNewsBarScreen;

public class MediumWindow extends ScalePanel {
    private Screen indexBar;
    private MedMenuBar menuBar;
    private Screen newsBar;
    private JPanel contentArea;
    private CardLayout cardLayout = new CardLayout();
    private CommandController commandController;
    private static final Icon lightGreen = ResManager.getIcon(StaticConst.ICON_LIGHT_GREEN);
    private static final Icon lightYellow = ResManager.getIcon(StaticConst.ICON_LIGHT_YELLOW);
    private static final Icon lightRed = ResManager.getIcon(StaticConst.ICON_LIGHT_RED);
    private IQLabel netIconLabel = new IQLabel(lightGreen);
    private int menuBarAlign;

    public MediumWindow() {
        this.setMIQ(true);

        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();

        this.setRequestFocusEnabled(true);
        this.requestFocusInWindow();
        this.requestFocusInWindow();
    }

    private void createGUI() {
        indexBar = this.createIndexBar();
        menuBar = new MedMenuBar();
        newsBar = this.createNewsBar();

        contentArea = new JPanel();
        contentArea.setLayout(cardLayout);

        menuBarAlign = SwingConstants.LEFT;
        final double BW = 600;
        final double BH = 350;

        // double[][] layoutSize = { { 20D / BW, 1, TableLayoutConstants.FILL },
        // { 20D / BH, TableLayoutConstants.FILL, 20D / BH } };
        double[][] layoutSize = { { 20D / BW, 1, TableLayoutConstants.FILL },
                { 20D / BH, TableLayoutConstants.FILL, 22D / BH } };
        this.setLayout(new TableLayout(layoutSize));

        this.add(indexBar, "0, 0, 2, 0");
        this.add(menuBar, "0, 1");
        this.add(contentArea, "2, 1");
        this.add(newsBar, "0, 2, 2, 2");

        menuBar.add(netIconLabel, "0, 15");
    }

    private Screen createIndexBar() {
        MedIndexBarScreen indexBar = new MedIndexBarScreen();
        return indexBar;
    }

    private Screen createNewsBar() {
        MedNewsBarScreen newsBar = new MedNewsBarScreen();
        return newsBar;
    }

    public CommandController getCommandController() {
        return commandController;
    }

    public void setCommandController(CommandController commandController) {
        this.commandController = commandController;
        newsBar.setCommandController(commandController);
        newsBar.active("");
        indexBar.setCommandController(commandController);
        indexBar.active("");
    }

    public HeartBeatTimeListener getTimeListener() {
        return ((NewsBarScreen) newsBar).getTimeListener();
    }

    public Screen getNewsBar() {
        return newsBar;
    }

    public void setNewsBar(Screen newsBar) {
        this.newsBar = newsBar;
    }

    public Screen getIndexBar() {
        return indexBar;
    }

    public void setIndexBar(Screen indexBar) {
        this.indexBar = indexBar;
    }

    public void displayFunctionView(FunctionView nextFuncView) {
        cardLayout.show(contentArea, nextFuncView.getFunctionViewID().toString());
    }

    public void addFunctionView(FunctionView funcView) {
        contentArea.add(funcView.getContentAreaPanel(), funcView.getFunctionViewID().toString());
    }

    public void changelanguage() {
        this.setFont();
        this.setText();
    }

    public void changeLanguage(int language) {
        ((MedNewsBarScreen) newsBar).changeLanguage(language);
        ((MedNewsBarScreen) newsBar).repaint();
    }

    public void setColor() {
        this.getIndexBar().setColor();
        this.getNewsBar().setColor();
        this.menuBar.setColor();
        // contentArea.setBackground(Color.WHITE);
        contentArea.setBackground(Color.RED);
    }

    private void setText() {
        switch (netState) {
        case 0:
            netIconLabel.setToolTipText(ResManager.getText("Miq.netStateNormalTooltip"));
            break;
        case 1:
            netIconLabel.setToolTipText(ResManager.getText("Miq.netStateBusyTooltip"));
            break;
        case 2:
            netIconLabel.setToolTipText(ResManager.getText("Miq.netStateDisconnTooltip"));
            break;
        }
        this.getIndexBar().setText();
        this.getNewsBar().setText();
        this.menuBar.setText();
    }

    private void setFont() {
        this.menuBar.setFont();
        this.getIndexBar().setFont();
        this.getNewsBar().setFont();
    }

    public void setMenuBarAlign(int align) {
        if (menuBarAlign == align) {
            return;
        }
        final double BW = 600;
        final double BH = 350;
        if (align == SwingConstants.LEFT) {
            menuBarAlign = align;
            double[][] layoutSize = { { 20D / BW, 1, TableLayoutConstants.FILL },
                    { 20D / BH, TableLayoutConstants.FILL, 22D / BH } };
            this.setLayout(new TableLayout(layoutSize));

            this.add(indexBar, "0, 0, 2, 0");
            this.add(menuBar, "0, 1");
            this.add(contentArea, "2, 1");
            this.add(newsBar, "0, 2, 2, 2");
        } else if (align == SwingConstants.RIGHT) {
            menuBarAlign = align;
            double[][] layoutSize = { { TableLayoutConstants.FILL, 1, 20D / BW },
                    { 20D / BH, TableLayoutConstants.FILL, 22D / BH } };
            this.setLayout(new TableLayout(layoutSize));

            this.add(indexBar, "0, 0, 2, 0");
            this.add(contentArea, "0, 1");
            this.add(menuBar, "2, 1");
            this.add(newsBar, "0, 2, 2, 2");
        }
    }

    private int netState;

    public void setNetStatus(int status) {
        switch (status) {
        case 0:
            netIconLabel.setIcon(lightGreen);
            netIconLabel.setToolTipText(ResManager.getText("Miq.netStateNormalTooltip"));
            break;
        case 1:
            netIconLabel.setIcon(lightYellow);
            netIconLabel.setToolTipText(ResManager.getText("Miq.netStateBusyTooltip"));
            break;
        case 2:
            netIconLabel.setIcon(lightRed);
            netIconLabel.setToolTipText(ResManager.getText("Miq.netStateDisconnTooltip"));
            break;
        }
        netState = status;
    }
}
