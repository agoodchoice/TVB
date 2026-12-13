package com.etnet.actions;

import java.awt.Container;
import java.util.HashMap;
import java.util.Map;

import com.etnet.actions.performance.BrokerListPerformance;
import com.etnet.actions.performance.BrokerTransPerformance;
import com.etnet.actions.performance.ChartPerformance;
import com.etnet.actions.performance.CompinfoPerformance;
import com.etnet.actions.performance.DualFuturePerformance;
import com.etnet.actions.performance.FutureDepthPerformance;
import com.etnet.actions.performance.FuturePerformance;
import com.etnet.actions.performance.IndexPerformance;
import com.etnet.actions.performance.LimitAlarmPerformance;
import com.etnet.actions.performance.MainWindowPerformance;
import com.etnet.actions.performance.MutiQuotePerformance;
import com.etnet.actions.performance.NewsPerformance;
import com.etnet.actions.performance.OptionPerformance;
import com.etnet.actions.performance.Performance;
import com.etnet.actions.performance.PortfolioPerformance;
import com.etnet.actions.performance.ScreenPerformance;
import com.etnet.actions.performance.SecListPerformance;
import com.etnet.actions.performance.SectorPerformance;
import com.etnet.actions.performance.SetupPerformance;
import com.etnet.actions.performance.ShHkCompanyInfoPerformance;
import com.etnet.actions.performance.ShHkQuotePerformance;
import com.etnet.actions.performance.ShHkSecListPerformance;
import com.etnet.actions.performance.ShHkSectorPerformance;
import com.etnet.actions.performance.ShHkTransactionPerformance;
import com.etnet.actions.performance.SingleQuotePerformance;
import com.etnet.actions.performance.TransactionPerformance;
import com.etnet.actions.performance.TvbChartPerformance;
import com.etnet.actions.performance.WarrantMemoPerformance;
import com.etnet.actions.performance.WarrantMoniPerformance;
import com.etnet.actions.performance.WarrantTurnoverPerformance;
import com.etnet.ui.comm.Screen;
import com.etnet.utilities.LoadConfig;

/**
 * @classname : PerformanceFactory.java
 * @author : chris
 * @version :
 * @data : 2010-11-29
 */
public class PerformanceFactory {
    // private static PerformanceFactory performanceFactory;
    // private PerformanceFactory(){
    //
    // }
    public static Map<String, String> funcMenuRelationMap = new HashMap<String, String>();
    static {
        funcMenuRelationMap = LoadConfig.readValues("funcmenu.properties");
    }

    public static Performance buildScreenPerformance(int screenID, Screen screen, Container container) {
        ScreenPerformance performance = null;
        ScreenPerformance screenPerformance = new ScreenPerformance(screen, container);
        switch (screenID) {
        case 1000: // IQClient.MAIN_WINDOW_ID
            performance = new MainWindowPerformance(screenPerformance);
            break;
        case 516: // IQClient.NEWS_ID
            performance = new NewsPerformance(screenPerformance);
            break;
        case 513: // IQClient.CHART_ID
            performance = new ChartPerformance(screenPerformance);
            break;
        case 510: // IQClient.SECTOR_ID
            performance = new SectorPerformance(screenPerformance);
            break;
        case 500: // IQClient.SINGLE_QUOTE_ID
            performance = new SingleQuotePerformance(screenPerformance);
            break;
        case 502: // IQClient.MUTI_QUOTE_ID
            performance = new MutiQuotePerformance(screenPerformance);
            break;
        case 507: // IQClient.WAR_CBBC_MONITORING_ID
            performance = new WarrantMoniPerformance(screenPerformance);
            break;
        case 546: // IQClient.WAR_CBBC_MEMO_ID
            performance = new WarrantMemoPerformance(screenPerformance);
            break;
        case 545: // IQClient.WAR_CBBC_TURNOVER_ID
            performance = new WarrantTurnoverPerformance(screenPerformance);
            break;
        case 503: // IQClient.FUTURE_ID
            performance = new FuturePerformance(screenPerformance);
            break;
        case 504: // IQClient.DUAL_FUTURE_ID
            performance = new DualFuturePerformance(screenPerformance);
            break;
        case 505: // IQClient.FUTURE_PRICE_DEPTH_ID
            performance = new FutureDepthPerformance(screenPerformance);
            break;

        case 506: // IQClient.OPTION_INDEX_ID
        case 540: // IQClient.OPTION_STOCK_ID
            performance = new OptionPerformance(screenPerformance);
            break;
        case 511: // IQClient.PORTFOLIO_ID
            performance = new PortfolioPerformance(screenPerformance);
            break;
        case 509: // IQClient.TRANSACTION_ID
            performance = new TransactionPerformance(screenPerformance);
            break;
        case 537: // IQClient.MKT_OVERVIEW_ID
            performance = new IndexPerformance(screenPerformance);
            break;
        case 547: // IQClient.BROKER_LIST_ID
            performance = new BrokerListPerformance(screenPerformance);
            break;
        case 548: // IQClient.BROKER_TRANSACTION_ID
            performance = new BrokerTransPerformance(screenPerformance);
            break;
        case 512: // IQClient.BROKER_MONITORING_ID
            performance = new BrokerTransPerformance(screenPerformance);
            break;
        case 525: // IQClient.SECURITY_LIST_ID
            performance = new SecListPerformance(screenPerformance);
            break;
        case 536: // IQClient.LIMIT_ALARM_REPORT_ID
            performance = new LimitAlarmPerformance(screenPerformance);
            break;
        case 560:
            performance = new CompinfoPerformance(screenPerformance);
            break;
        case 1001:
            performance = new SetupPerformance(screenPerformance);
            break;
        case 564:
            performance = new ShHkQuotePerformance(screenPerformance);
            break;
        case 565:
            performance = new ShHkTransactionPerformance(screenPerformance);
            break;
        case 566:
            performance = new ShHkSectorPerformance(screenPerformance);
        case 567:
            performance = new ShHkCompanyInfoPerformance(screenPerformance);
            break;
        case 568:
            performance = new ShHkSecListPerformance(screenPerformance);
            break;
        case 573:
            performance = new TvbChartPerformance(screenPerformance);
            break;
        default:
            break;
        }
        return performance;
    }

}
