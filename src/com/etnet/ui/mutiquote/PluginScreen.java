package com.etnet.ui.mutiquote;

import javax.swing.JTextField;

import com.etnet.ui.comm.Screen;
import com.etnet.ui.singlequote.HeaderPanel;

public abstract class PluginScreen extends Screen {
    protected IQViewPort viewPort;
    protected IQViewPortControlBar controlBar;
    protected MutiQuoteScreen mutiQuoteScreen;
    protected boolean isMainControlScr = false;
    protected boolean isLocked = false;

    public abstract void changeSecCode(String newCode);

    // public abstract IQTextField getSecCodeInputTextField();
    public abstract JTextField getSecCodeInputTextField();

    protected void saveSecCode(String secCode) {
        // System.out.println("[" + this.getClass().getSimpleName() + "] saveSecCode = " + secCode);

        if ((secCode != null) && (!secCode.trim().equalsIgnoreCase(""))) {
            mutiQuoteScreen.changeSecCode(viewPort, secCode);
        }
    }

    public abstract void destroy();

    public boolean isNeedSetDefaultFocus() {
        return true;
    }

    public IQViewPort getViewPort() {
        return viewPort;
    }

    public void setViewPort(IQViewPort viewPort) {
        this.viewPort = viewPort;
    }

    public void setMutiQuoteScreen(MutiQuoteScreen mutiQuoteScreen) {
        this.mutiQuoteScreen = mutiQuoteScreen;
    }

    public MutiQuoteScreen getMutiQuoteScreen() {
        return mutiQuoteScreen;
    }

    public boolean isMainControlScr() {
        return isMainControlScr;
    }

    public void setMainControlScr(boolean isMainControlScr) {
        this.isMainControlScr = isMainControlScr;
    }

    public boolean isLocked() {
        return isLocked;
    }

    public void setLocked(boolean isLocked) {
        this.isLocked = isLocked;
    }

    HeaderPanel headerPanel;

    public HeaderPanel getHeaderPanel() {
        return headerPanel;
    }

    public void setHeaderPanel(HeaderPanel headerPanel) {
        this.headerPanel = headerPanel;
    }

}
