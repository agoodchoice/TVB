package com.etnet.ui.miq.dualquote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;

import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;

public class PortfolioScreenTabPanel extends TabPanel {
    private Screen featureScreen;

    public PortfolioScreenTabPanel(Screen screen, Screen featureScreen) {
        super();
        this.screen = screen;
        this.featureScreen = featureScreen;
        this.createGUI();
    }

    protected void createGUI() {

        this.setBackground(Color.GREEN);
        this
                .setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL },
                        { TableLayoutConstants.FILL } }));

        this.add(featureScreen, "0, 0");
        // JLabel lb = new JLabel("Portfolio");
        // lb.setHorizontalAlignment(SwingConstants.CENTER);
        // this.add(lb, "0, 0");
    }

    @Override
    public void active() {
        MiqDQScreen miqDQScreen = (MiqDQScreen) screen;
        featureScreen.active(miqDQScreen.getCookieObj().getBottomCode());

        if (miqDQScreen.getCookieObj().getTab() != MiqDQScreen.TAB_PORTFOLIO) {
            miqDQScreen.getCookieObj().setTab(MiqDQScreen.TAB_PORTFOLIO);
        }
    }

    @Override
    public void clearData() {
        // TODO Auto-generated method stub
        featureScreen.clearData();
    }

    @Override
    public void inactive() {
        // TODO Auto-generated method stub
        featureScreen.inactive();
    }

    public void setColor() {
        featureScreen.setColor();
    }

    public void setFont() {
        featureScreen.setFont();
    }

    public void setText() {
        featureScreen.setText();
    }
}
