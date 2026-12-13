package com.etnet.ui.mutiquote;

import com.etnet.commandcontroller.CommandController;
import com.etnet.ui.mutiquote.quote.QuoteScreenBuilder;
import com.etnet.ui.mutiquote.temp.ChartScreenBuilder;
import com.etnet.ui.mutiquote.temp.FutureScreenBuilder;
import com.etnet.ui.mutiquote.temp.MonitorScreenBuilder;
import com.etnet.ui.mutiquote.temp.NewsScreenBuilder;
import com.etnet.ui.mutiquote.temp.PortfolioScreenBuilder;
import com.etnet.ui.mutiquote.temp.ShHkTopRankScreenBuilder;
import com.etnet.ui.mutiquote.temp.TopRankScreenBuilder;

public class PluginScreenFactory {
    private static CommandController cmdController;;
    private static MutiQuoteScreen mutiQuoteScreen;

    public static PluginScreen getPluginScreen(LayoutInfo info, IQViewPort viewPort) {
        PluginScreen screen = null;
        boolean isDisplayLockIcon = true;
        boolean isDisplayFeatureComboBox = true;
        int featureID = info.getContentInfo().getFeatureID(viewPort.getPosition());

        viewPort.setFeatureID(featureID);

        switch (featureID) {
        case ContentInfo.CHART_QUOTE:
        case ContentInfo.QUOTE: {
            screen = QuoteScreenBuilder.buildPluginScreen(viewPort);
            screen.setCommandController(cmdController);
            screen.setMutiQuoteScreen(mutiQuoteScreen);
            screen.setViewPort(viewPort);

            if (viewPort.getPosition() == IQViewPort.LEFT_TOP_POSITION) {
                isDisplayLockIcon = false;
                isDisplayFeatureComboBox = false;
                screen.setMainControlScr(true);
            }
            break;
        }
        case ContentInfo.NEWS: {
            screen = NewsScreenBuilder.buildPluginScreen(viewPort);
            screen.setCommandController(cmdController);
            screen.setMutiQuoteScreen(mutiQuoteScreen);
            screen.setViewPort(viewPort);
            break;
        }
        case ContentInfo.CHART: {
            screen = ChartScreenBuilder.buildPluginScreen(viewPort);
            screen.setCommandController(cmdController);
            screen.setMutiQuoteScreen(mutiQuoteScreen);
            screen.setViewPort(viewPort);
            break;
        }
        case ContentInfo.PORTFOLIO: {
            screen = PortfolioScreenBuilder.buildPluginScreen(viewPort);
            screen.setCommandController(cmdController);
            screen.setMutiQuoteScreen(mutiQuoteScreen);
            screen.setViewPort(viewPort);

            isDisplayLockIcon = false;
            break;
        }
        case ContentInfo.FUTURE: {
            screen = FutureScreenBuilder.buildPluginScreen(viewPort);
            screen.setCommandController(cmdController);
            screen.setMutiQuoteScreen(mutiQuoteScreen);
            screen.setViewPort(viewPort);

            isDisplayLockIcon = false;
            break;
        }
        case ContentInfo.WARRANT_MONITOR: {
            screen = MonitorScreenBuilder.buildPluginScreen(viewPort, true);
            screen.setCommandController(cmdController);
            screen.setMutiQuoteScreen(mutiQuoteScreen);
            screen.setViewPort(viewPort);
            break;
        }
        case ContentInfo.CBBC_MONITOR: {
            screen = MonitorScreenBuilder.buildPluginScreen(viewPort, false);
            screen.setCommandController(cmdController);
            screen.setMutiQuoteScreen(mutiQuoteScreen);
            screen.setViewPort(viewPort);
            break;
        }
        case ContentInfo.TOP_RANK: {
            screen = TopRankScreenBuilder.buildPluginScreen(viewPort);
            screen.setCommandController(cmdController);
            screen.setMutiQuoteScreen(mutiQuoteScreen);
            screen.setViewPort(viewPort);

            isDisplayLockIcon = false;
            break;
        }
        case ContentInfo.SHHK_TOP_RANK: {
            screen = ShHkTopRankScreenBuilder.buildPluginScreen(viewPort);
            screen.setCommandController(cmdController);
            screen.setMutiQuoteScreen(mutiQuoteScreen);
            screen.setViewPort(viewPort);

            isDisplayLockIcon = false;
            break;
        }
        default: {
            break;
        }
        }

        IQViewPortControlBar bar = viewPort.getIQViewPortControlBar();
        if (bar != null) {
            bar.setLockIconVisible(isDisplayLockIcon);
            bar.setFeatureComboBoxVisible(isDisplayFeatureComboBox);
        }
        return screen;
    }

    public static void setCommandController(CommandController commandController) {
        cmdController = commandController;
    }

    public static void setMutiQuoteScreen(MutiQuoteScreen mutiQuoteScreen) {
        PluginScreenFactory.mutiQuoteScreen = mutiQuoteScreen;
    }
}
