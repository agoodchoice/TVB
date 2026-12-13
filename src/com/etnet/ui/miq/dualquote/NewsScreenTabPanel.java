package com.etnet.ui.miq.dualquote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;

import javax.swing.JLabel;
import javax.swing.SwingConstants;

import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;

public class NewsScreenTabPanel extends TabPanel {
    private Screen featureScreen;

    public NewsScreenTabPanel(Screen screen, Screen featureScreen) {
        super();
        this.screen = screen;
        this.featureScreen = featureScreen;
        this.createGUI();
    }

    protected void createGUI() {

        this.setBackground(Color.RED);
        this
                .setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL },
                        { TableLayoutConstants.FILL } }));

        this.add(featureScreen, "0, 0");
        JLabel lb = new JLabel("News");
        lb.setHorizontalAlignment(SwingConstants.CENTER);
        this.add(lb, "0, 0");
    }

    @Override
    public void active() {
        MiqDQScreen miqDQScreen = (MiqDQScreen) screen;
        featureScreen.active(miqDQScreen.getCookieObj().getBottomCode());

        if (miqDQScreen.getCookieObj().getTab() != MiqDQScreen.TAB_NEWS) {
            miqDQScreen.getCookieObj().setTab(MiqDQScreen.TAB_NEWS);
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
