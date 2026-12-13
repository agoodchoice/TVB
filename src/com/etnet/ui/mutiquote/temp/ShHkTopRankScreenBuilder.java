package com.etnet.ui.mutiquote.temp;

import java.util.HashMap;
import java.util.Map;

import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.PluginScreen;
import com.etnet.ui.sector.multiSector.MultiShHkSectorScreen;

public class ShHkTopRankScreenBuilder {
    public static Map mutiPortMap = new HashMap();

    public static PluginScreen buildPluginScreen(IQViewPort viewPort) {
        PluginScreen screen = null;
        int viewType = viewPort.getViewType();
        IQViewPortControlBar bar = viewPort.getIQViewPortControlBar();

        int position = viewPort.getPosition();
        screen = new MultiShHkSectorScreen(bar, position, viewType);
        return screen;
    }

}
