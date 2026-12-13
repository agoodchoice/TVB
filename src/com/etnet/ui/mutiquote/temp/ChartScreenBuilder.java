package com.etnet.ui.mutiquote.temp;

import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.PluginScreen;

public class ChartScreenBuilder {
    public static PluginScreen buildPluginScreen(IQViewPort viewPort) {
        PluginScreen screen = null;
        int viewType = viewPort.getViewType();
        IQViewPortControlBar bar = viewPort.getIQViewPortControlBar();
        switch (viewType) {
        case IQViewPort.HORIZONTAL_VIEW_PORT: {
            screen = ChartScreen.getHorizontalViewInstance(bar);
            break;
        }
        case IQViewPort.VERTICAL_VIEW_PORT: {
            screen = ChartScreen.getVerticalViewInstance(bar);
            break;
        }
        case IQViewPort.QUARTER_VIEW_PORT: {
            screen = ChartScreen.getQuarterViewInstance(bar);
            break;
        }
        default: {
            break;
        }
        }
        return screen;

    }
}
