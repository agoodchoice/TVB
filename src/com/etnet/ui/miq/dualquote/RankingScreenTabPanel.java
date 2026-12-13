package com.etnet.ui.miq.dualquote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;

public class RankingScreenTabPanel extends TabPanel {
    private Screen featureScreen;

    public RankingScreenTabPanel(Screen screen, Screen featureScreen) {
        super();
        this.screen = screen;
        this.featureScreen = featureScreen;
        this.createGUI();
    }

    protected void createGUI() {
        // this.setBackground(Color.ORANGE);
        this
                .setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL },
                        { TableLayoutConstants.FILL } }));

        this.add(featureScreen, "0, 0");
        // JLabel lb = new JLabel("Ranking");
        // lb.setHorizontalAlignment(SwingConstants.CENTER);
        // this.add(lb, "0, 0");
    }

    @Override
    public void active() {
        MiqDQScreen miqDQScreen = (MiqDQScreen) screen;
        featureScreen.active(miqDQScreen.getCookieObj().getBottomCode());

        if (miqDQScreen.getCookieObj().getTab() != MiqDQScreen.TAB_RANKING) {
            miqDQScreen.getCookieObj().setTab(MiqDQScreen.TAB_RANKING);
        }
    }

    @Override
    public void clearData() {
        featureScreen.clearData();
    }

    @Override
    public void inactive() {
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
