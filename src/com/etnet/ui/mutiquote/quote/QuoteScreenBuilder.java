package com.etnet.ui.mutiquote.quote;

import com.etnet.ui.chartquote.ChartQuoteScreen;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.PluginScreen;

public class QuoteScreenBuilder {
    public static PluginScreen buildPluginScreen(IQViewPort viewPort) {
        PluginScreen screen = null;
        int viewType = viewPort.getViewType();
        IQViewPortControlBar bar = viewPort.getIQViewPortControlBar();
        switch (viewType) {
        case IQViewPort.HORIZONTAL_VIEW_PORT: {
            screen = new HorizontalQuoteScreen(bar, viewPort);
            break;
        }
        case IQViewPort.VERTICAL_VIEW_PORT: {
            screen = new VerticalQuoteScreen(bar, viewPort);
            break;
        }
        case IQViewPort.QUARTER_VIEW_PORT: {
            screen = new QuarterQuoteScreen(bar, viewPort);
            break;
        }
        case IQViewPort.FULL_VIEW_PORT: {
            screen = ChartQuoteScreen.getInstance();
            break;
        }
        default: {
            break;
        }
        }

        if (screen != null) {
            screen.setColor();
            screen.changeLanguage();
        }

        return screen;
    }
}
