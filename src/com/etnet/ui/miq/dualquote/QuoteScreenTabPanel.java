package com.etnet.ui.miq.dualquote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;

public class QuoteScreenTabPanel extends TabPanel {
    private Screen featureScreen;

    public QuoteScreenTabPanel(Screen screen, Screen featureScreen) {
        super();
        this.screen = screen;
        this.featureScreen = featureScreen;
        this.createGUI();
    }

    protected void createGUI() {
        this
                .setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL },
                        { TableLayoutConstants.FILL } }));
        this.add(featureScreen, "0, 0");
    }

    @Override
    public void active() {
        MiqDQScreen miqDQScreen = (MiqDQScreen) screen;
        featureScreen.active(miqDQScreen.getCookieObj().getBottomCode());

        if (miqDQScreen.getCookieObj().getTab() != MiqDQScreen.TAB_QUOTE) {
            miqDQScreen.getCookieObj().setTab(MiqDQScreen.TAB_QUOTE);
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
