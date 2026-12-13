package com.etnet.ui.mutiquote.temp;

import com.etnet.ui.monitorlist.multi.MonitorListMultiScreen;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.PluginScreen;

public class MonitorScreenBuilder {
    public static PluginScreen buildPluginScreen(IQViewPort viewPort, boolean isWarrant) {
        PluginScreen screen = null;
        int viewType = viewPort.getViewType();
        IQViewPortControlBar bar = viewPort.getIQViewPortControlBar();
        switch (viewType) {
        case IQViewPort.HORIZONTAL_VIEW_PORT: {
            screen = new MonitorListMultiScreen(bar, viewType, isWarrant);
            break;
        }
        case IQViewPort.VERTICAL_VIEW_PORT: {
            screen = new MonitorListMultiScreen(bar, viewType, isWarrant);
            break;
        }
        case IQViewPort.QUARTER_VIEW_PORT: {
            screen = new MonitorListMultiScreen(bar, viewType, isWarrant);
            break;
        }
        default: {
            break;
        }
        }
        return screen;
    }

}
