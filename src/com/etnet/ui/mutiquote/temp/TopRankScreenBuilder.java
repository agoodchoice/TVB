package com.etnet.ui.mutiquote.temp;

import java.util.HashMap;
import java.util.Map;

import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.PluginScreen;
import com.etnet.ui.sector.multiSector.MultiSectorScreen;

public class TopRankScreenBuilder {
    public static Map mutiPortMap = new HashMap();

    public static PluginScreen buildPluginScreen(IQViewPort viewPort) {
        PluginScreen screen = null;
        int viewType = viewPort.getViewType();
        IQViewPortControlBar bar = viewPort.getIQViewPortControlBar();

        // switch (viewType) {
        // case IQViewPort.HORIZONTAL_VIEW_PORT: {
        // screen = new PortfolioScreen(bar);
        // break;
        // }
        // case IQViewPort.VERTICAL_VIEW_PORT: {
        // screen = new PortfolioScreen(bar);
        // break;
        // }
        // case IQViewPort.QUARTER_VIEW_PORT: {
        // screen = new PortfolioScreen(bar);
        // break;
        // }
        // default: {
        // break;
        // }
        // }
        int position = viewPort.getPosition();
        screen = new MultiSectorScreen(bar, position, viewType);
        // MultiSectorScreen
        // switch (viewType) {
        // case IQViewPort.HORIZONTAL_VIEW_PORT: {
        // screen = new TopRankScreen(bar);
        // break;
        // }
        // case IQViewPort.VERTICAL_VIEW_PORT: {
        // screen = new TopRankScreen(bar);
        // break;
        // }
        // case IQViewPort.QUARTER_VIEW_PORT: {
        // screen = new TopRankScreen(bar);
        // break;
        // }
        // default: {
        // break;
        // }
        // }
        return screen;
    }

}
