package com.etnet.ui.portfolio.setup;

import javax.swing.JPanel;

public abstract class ActivePanel extends JPanel {

    public abstract void changePortfolio(int portfolioCode);

    public abstract void reset();

    public abstract void save();

    public abstract void cancel();

    public abstract void setActive(boolean isActive);

    public abstract boolean isActive();
}
