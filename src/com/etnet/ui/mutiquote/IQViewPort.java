package com.etnet.ui.mutiquote;

import info.clearthought.layout.TableLayout;

import java.util.HashMap;
import java.util.Map;

import javax.swing.JPanel;

import com.etnet.ui.ResManager;

public class IQViewPort extends JPanel {
    public static final int UNKONWN_VIEW_PORT = -1;
    public static final int HORIZONTAL_VIEW_PORT = 0;
    public static final int VERTICAL_VIEW_PORT = 1;
    public static final int QUARTER_VIEW_PORT = 2;
    public static final int FULL_VIEW_PORT = 3;
    private int viewType = QUARTER_VIEW_PORT;

    public static final int UNKONWN_POSITION = -1;
    public static final int LEFT_TOP_POSITION = 0;
    public static final int RIGHT_TOP_POSITION = 1;
    public static final int LEFT_BOTTOM_POSITION = 2;
    public static final int RIGHT_BOTTOM_POSITION = 3;
    private int position = UNKONWN_POSITION;

    private Integer featureID = null;
    private boolean isLocked = false;

    private IQViewPortControlBar controlBar;
    private PluginScreen screen;
    private MutiQuoteScreen mutiQuoteScreen;

    private static Map<Integer, String> defaultCodeMap = new HashMap<Integer, String>();

    static {
        defaultCodeMap.put(LEFT_TOP_POSITION, "1");
        defaultCodeMap.put(RIGHT_TOP_POSITION, "5");
        defaultCodeMap.put(LEFT_BOTTOM_POSITION, "941");
        defaultCodeMap.put(RIGHT_BOTTOM_POSITION, "939");
    }

    public static String getSecCodeByViewPortPosition(int viewPortPosition) {
        String code = null;
        if (defaultCodeMap != null) {
            code = defaultCodeMap.get(viewPortPosition);
        }
        return code;
    }

    public IQViewPort(int position, MutiQuoteScreen mutiQuoteScreen) {
        this.position = position;
        this.mutiQuoteScreen = mutiQuoteScreen;
        this.controlBar = new IQViewPortControlBar(mutiQuoteScreen, this);
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
    }

    public void addScreen(PluginScreen screen) {
        this.removeScreen();
        this.screen = screen;
        this.add(screen, "0, 0");
        this.revalidate();
        this.repaint();
        controlBar.setViewType(viewType, featureID);
        controlBar.setScreen(screen);
        controlBar.setLock(isLocked);

        /* set main control screen */
        if (this.position == IQViewPort.LEFT_TOP_POSITION) {
            MutiQuoteScreen.setMainControlPluginScreen(screen);
        }
    }

    public void removeScreen() {
        if (screen != null) {
            this.remove(screen);
            this.revalidate();
            this.repaint();
            screen.inactive();
            screen.destroy();
            mutiQuoteScreen.getCurrScreenList().remove(screen);
            mutiQuoteScreen.getHeaderPanelMap().remove(getPosition());
            mutiQuoteScreen.removeLockedScreen(screen);
            if (this.position == IQViewPort.LEFT_TOP_POSITION) {
                MutiQuoteScreen.setMainControlPluginScreen(null);
            }
            controlBar.setScreen(null);
            if (screen.getHeaderPanel() != null) {
                screen.getHeaderPanel().cdSearchJPanel.destory();
            }
            screen = null;
        }
    }

    public void setViewType(int viewType) {
        this.viewType = viewType;
    }

    public int getViewType() {
        return viewType;
    }

    public IQViewPortControlBar getIQViewPortControlBar() {
        if (this.position == IQViewPort.LEFT_TOP_POSITION) {
            return null;
        }

        return controlBar;
    }

    public int getPosition() {
        return position;
    }

    public void setFeatureID(Integer featureID) {
        this.featureID = featureID;
    }

    public void setLocked(boolean isLocked) {
        this.isLocked = isLocked;
    }

    public PluginScreen getScreen() {
        return screen;
    }

    public void setScreen(PluginScreen screen) {
        this.screen = screen;
    }

    public void setColor() {
        this.setBackground(ResManager.getColor("MutiQuoteScreen.GridLineColor"));
        controlBar.setColor();
    }

    public void setFont() {
        controlBar.setFont();
    }

    public void setText() {
        controlBar.setText();
    }
}
