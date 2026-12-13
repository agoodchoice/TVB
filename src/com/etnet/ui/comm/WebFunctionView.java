package com.etnet.ui.comm;

import java.applet.Applet;
import java.applet.AppletContext;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.commandcontroller.CommandController;
import com.etnet.network.Sender;
import com.etnet.network.http.HTTPConnectController.ReqTypeOfChart;
import com.etnet.storage.staticdata.IEInfoStruct;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IQChartScreen;
import com.etnet.ui.jsUtil.JSHandler;
import com.etnet.ui.util.Formatter;

public class WebFunctionView implements FunctionView {
//    private static final String cmdStr = "\"C:\\Program Files\\Internet Explorer\\IEXPLORE.EXE\"";

//    private static final String URL_REALTIME_HZ_INDEX = "http://www.etnet.com.hk";
    final static String JSMETHODNAME = "windowopener";
    private Integer functionViewID;
	private static boolean isCG_Ready_flag = true; // For Chart Genie to avoid
													// duplicated call.

    public void setFunctionViewID(Integer functionViewID) {
        this.functionViewID = functionViewID;
    }

    protected JFrame frame;

    private int originalTypeID;

    public void setFrame(JFrame frame) {
        this.frame = frame;
    }

    public WebFunctionView(Integer ID) {
        this.functionViewID = ID;
        // avoid some time cann't open visit url
        this.originalTypeID = ID.intValue();
    }

    public void active(final String stockCode) {
    }

    public boolean isActive() {
        return true;
    }
	
    // public String linkPage;
    public String[] paraNames;
    public String[] params;
    public String url;

    public void active(Map<Object, Object> linkInfoMap) {
        String key = (String) linkInfoMap.get(StaticConst.SCREENPARAM_URLKEY);
        params = (String[]) linkInfoMap.get(StaticConst.SCREENPARAM_URLPARAM);
        String windowKey = "common";

        IEInfoStruct struct = null;

        if (key == null) {
            Screen quoteScreen = IQController.getInstance().getScreen(IQClient.SINGLE_QUOTE_ID);
            if (IQClient.getInstance().getIqController().getIQMode() == IQClient.MIQ_MODE) {
                quoteScreen = IQController.getInstance().getScreen(IQClient.MED_SINGLE_QUOTE_ID);
            }
            if (quoteScreen != null)
                if (originalTypeID == IQClient.PROSTICKS_CHART_BASE_ID) {
                    if (IQClient.getInstance().getAccessRightController().hasProsticksChartAdvanceRight()) {
                        key = StaticConst.URL_PROSTICK_CHART_VALUEADDED;
                    } else if (IQClient.getInstance().getAccessRightController().hasProsticksChartBaseRight()) {
                        key = StaticConst.URL_PROSTICK_CHART_BUNDLED;
                    }

                    windowKey = "chart";

                    // Stephen: add for handle new parameters to prostick chart: default stock code, withfutures, userid
                    String code = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
                    boolean hasFutureRight = false;
                    String userid = IQClient.USER;

                    if (code == null)
                        code = quoteScreen.getCode();

                    code = Formatter.format5DigitCode(code);

                    if (IQClient.getInstance().getAccessRightController().hasFutureDisRight()) {
                        hasFutureRight = true;
                    }

                    // old params = new String[] { IQClient.USER, IQClient.TOKEN };
                    params = new String[] { IQClient.USER, IQClient.TOKEN, hasFutureRight ? "1" : "0", code, userid };

                } else if (originalTypeID == IQClient.COMPANY_INFO_ID) {
                    key = StaticConst.URL_CI_MAIN;
                    String code = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
                    if (code == null)
                        code = quoteScreen.getCode();
                    params = new String[] { code };
                } else if (originalTypeID == IQClient.STOCK_SCREENER_ID) {
                    key = StaticConst.URL_PROSTICK_STOCKSCREENER;
                    params = new String[] { IQClient.USER, IQClient.TOKEN };
                } else if (originalTypeID == IQClient.WARRANT_SCREENER_ID) {
                    key = StaticConst.URL_PROSTICK_WARRANT;
                    params = new String[] { IQClient.USER, IQClient.TOKEN };
                } else if (originalTypeID == IQClient.PATTER_SEEKER_ID) {
                    key = StaticConst.URL_PROSTICK_CHARTPATTERNS;
                    params = new String[] { IQClient.USER, IQClient.TOKEN };
                } else if (originalTypeID == IQClient.CBBC_SCREENER_ID) {
                    key = StaticConst.URL_PROSTICK_CBBC;
                    params = new String[] { IQClient.USER, IQClient.TOKEN };
                } else if (originalTypeID == IQClient.BESTPICK_SCREENER_ID) {
                    key = StaticConst.URL_PROSTICK_BESTPICK;
                    params = new String[] { IQClient.USER, IQClient.TOKEN };
                } else if (originalTypeID == IQClient.RANGE_FINDER_ID) {
                    key = StaticConst.URL_PROSTICK_RANGEFINDER;
                    params = new String[] { IQClient.USER, IQClient.TOKEN };
                } else if (originalTypeID == IQClient.PROSTICKS_ICHIMOKU_ID) {
                    key = StaticConst.URL_PROSTICK_ICHIMOKU;
                    params = new String[] { IQClient.USER, IQClient.TOKEN };
                } else if (originalTypeID == IQClient.TREND_BREAKER_ID) {
                    key = StaticConst.URL_PROSTICK_TRENDBREAKER;
                    params = new String[] { IQClient.USER, IQClient.TOKEN };
                } else if (originalTypeID == IQClient.TRADE_DISTRIBUTION_ID) {
                    key = StaticConst.URL_PROSTICK_DISTRIBUTION;
                    params = new String[] { IQClient.USER, IQClient.TOKEN };
                } else if (originalTypeID == IQClient.BACK_TESTING_ID) {
                    key = StaticConst.URL_PROSTICK_BACKTESTING;
                    params = new String[] { IQClient.USER, IQClient.TOKEN };
                } else if (originalTypeID == IQClient.DATA_DOWNLOAD_ID) {
                    key = StaticConst.URL_PROSTICK_DATADOWNLOAD;
                    params = new String[] { IQClient.USER, IQClient.TOKEN };
                } else if (originalTypeID == IQClient.IPO_ID) {
                    key = StaticConst.URL_CI_IPO;
                    String code = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
                    if (code == null)
                        code = quoteScreen.getCode();
                    params = new String[] { code };
                } else if (originalTypeID == IQClient.ETF_ID) {
                    key = StaticConst.URL_ETF;
                    params = new String[] {};
                } else if (originalTypeID == IQClient.CS_Notice_Board_ID) {
                    key = StaticConst.URL_CS_NOTICE_BOARD;
                    // params = new String[] { IQClient.USER };
                    params = new String[] { IQClient.USER, IQClient.TOKEN };
                    // params[0] = IQClient.USER;
                } else if (originalTypeID == IQClient.ASHARES_CONNECT_EDUCATE_ID) {
                    key = StaticConst.URL_SH_HK_CONNECT_EDUCATE;
                } else if (originalTypeID == IQClient.CHINA_INDEX_ONLINE) {
                    key = StaticConst.URL_GLOBAL_RT_INDEXES;
                    params = new String[] {};
                } else if (originalTypeID == IQClient.CHART_GENIE_RT_ID) {
                    key = StaticConst.URL_CHART_GENIE_RT;
                    params = new String[] {};
                } else if (originalTypeID == IQClient.CHART_GENIE_DL_ID) {
                    key = StaticConst.URL_CHART_GENIE_DL;
                    params = new String[] {};
                }

        }
        if (key == null) {
            System.err.println("cann't match functionViewID in the class of WebFuctionView,functionViewID="
                    + functionViewID);
            return;
        }

        if (key.equals(StaticConst.URL_PROSTICK_USER_GUIDE)) {
            // struct = StaticDataController.getIEInfoStruct(key);
            // url = this.parseURL(struct, key);
            params = new String[] { IQClient.USER, IQClient.TOKEN };
            struct = StaticDataController.getIEInfoStruct(StaticConst.URL_CS_NOTICE_BOARD);
            url = this.parseURL(struct);
            url = url + "&pageName=prosticks";

        } else if (key.equals(StaticConst.URL_PROSTICK_BESTPICK)) {
            // Below two lines can be used when SS has add bestpick URL in configure
            // struct = StaticDataController.getIEInfoStruct(key);
            // url = this.parseURL(struct);

            // Below using Hardcode Prostick BestPick URLs inside systemCfg.properties

            if (ResManager.getLanguage() == ResManager.ENG) {
                url = Parameters.ProstickBestPickUrlEng;
            } else if (ResManager.getLanguage() == ResManager.SC) {
                url = Parameters.ProstickBestPickUrlSc;
            } else {
                url = Parameters.ProstickBestPickUrlTc;
            }

            paraNames = new String[] { "uid", "token" };
            params = new String[] { IQClient.USER, IQClient.TOKEN };
            StringBuffer paramStr = new StringBuffer();
            for (int i = 0; i < paraNames.length; i++) {
                if (i != 0)
                    paramStr.append("&");
                paramStr.append(paraNames[i]);
                paramStr.append("=");
                paramStr.append(params[i]);
            }

            if (url.contains("?")) {
                url = url + "&" + paramStr;
            } else {
                url = url + "?" + paramStr;
            }
        } else if (key.equals(StaticConst.URL_PROSTICK_RANGEFINDER)) {
            // Below two lines can be used when SS has add bestpick URL in configure
            // struct = StaticDataController.getIEInfoStruct(key);
            // url = this.parseURL(struct);

            // Below using Hardcode Prostick BestPick URLs inside systemCfg.properties

            if (ResManager.getLanguage() == ResManager.ENG) {
                url = Parameters.ProstickRangeFinderUrlEng;
            } else if (ResManager.getLanguage() == ResManager.SC) {
                url = Parameters.ProstickRangeFinderUrlSc;
            } else {
                url = Parameters.ProstickRangeFinderUrlTc;
            }

            paraNames = new String[] { "uid", "token" };
            params = new String[] { IQClient.USER, IQClient.TOKEN };
            StringBuffer paramStr = new StringBuffer();
            for (int i = 0; i < paraNames.length; i++) {
                if (i != 0)
                    paramStr.append("&");
                paramStr.append(paraNames[i]);
                paramStr.append("=");
                paramStr.append(params[i]);
            }

            if (url.contains("?")) {
                url = url + "&" + paramStr;
            } else {
                url = url + "?" + paramStr;
            }
        } else if (key.equals(StaticConst.URL_SH_HK_CONNECT_EDUCATE)) {
            if (ResManager.getLanguage() == ResManager.ENG) {
                url = Parameters.shHkConnectEducateUrlEng;
            } else if (ResManager.getLanguage() == ResManager.SC) {
                url = Parameters.shHkConnectEducateUrlSc;
            } else {
                url = Parameters.shHkConnectEducateUrlTc;
            }

        } else if (key.equals(StaticConst.URL_CHART_GENIE_RT)) {
            url = "chart_genie_rt";

        } else if (key.equals(StaticConst.URL_CHART_GENIE_DL)) {
            url = "chart_genie_dl";

        } else {
            struct = StaticDataController.getIEInfoStruct(key);
            url = this.parseURL(struct);
        }

        if (url == null || "".equals(url)) {
            return;
        }

        try {
            openBrowserWindow(IQClient.getInstance(), url, windowKey, 823, 580);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public String parseURL(IEInfoStruct struct) {
        String url;
        if (ResManager.getLanguage() == ResManager.ENG) {
            url = struct.getEn_Url();
        } else if (ResManager.getLanguage() == ResManager.SC) {
            url = struct.getSc_Url();
        } else {
            url = struct.getTc_Url();
        }
        StringBuffer paramStr = new StringBuffer();
        List<String> list = struct.getTargetList();
        if (list != null) {
            for (int i = 0; i < list.size(); i++) {
                String tempStr = list.get(i);
                if (i != 0)
                    paramStr.append("&");
                paramStr.append(tempStr);
                paramStr.append("=");
                if (i < params.length)
                    paramStr.append(params[i]);
            }
        }
        if (url.contains("?")) {
            url = url + "&" + paramStr;
        } else {
            url = url + "?" + paramStr;
        }

        return url;
    }

    public String parseURL(IEInfoStruct struct, String key) {
        String url;
        if (ResManager.getLanguage() == ResManager.ENG) {
            url = struct.getEn_Url();
        } else if (ResManager.getLanguage() == ResManager.SC) {
            url = struct.getSc_Url();
        } else {
            url = struct.getTc_Url();
        }
        StringBuffer paramStr = new StringBuffer();
        List<String> list = struct.getTargetList();
        if (list != null) {
            for (int i = 0; i < list.size(); i++) {
                String tempStr = list.get(i);
                if (i != 0)
                    paramStr.append("&");
                paramStr.append(tempStr);
                paramStr.append("=");
                if (key.equals(StaticConst.URL_PROSTICK_USER_GUIDE)) {
                    String userId = IQClient.USER;
                    paramStr.append(userId);
                }
            }
        }
        if (url.contains("?")) {
            url = url + "&" + paramStr;
        } else {
            url = url + "?" + paramStr;
        }
        return url;
    }

    public static boolean openBrowserWindow(final Applet applet, String url, String strWndName, int width, int height) {
        AppletContext context = null;
        try {
            if (applet != null) {
                context = applet.getAppletContext();
            }
        } catch (NullPointerException npe) {
        } catch (Exception e) {
            e.printStackTrace(System.err);
        }

        final String[] s = new String[5];

        s[0] = url;
        s[1] = strWndName;
        s[2] = "scrollbars=yes,resizable=yes";
        s[3] = String.valueOf(width);
        s[4] = String.valueOf(height);

		if (context != null) {
			// start a new thread for window opening
			final Thread th = new Thread(new Runnable() {
				public void run() {
					try {
						IQClient.getInstance().requestFocus();
						// JSHandler.callJS(applet, JSMETHODNAME, s);
						if ("chart_genie_rt".equalsIgnoreCase(s[0])) {
							// pls hide println when release, but keep in UAT,
							// as need display in Jconsole
							// String stocksStr =
							// CommandController.getInstance().getAllStocks4CG();
							// System.err.println("calling Javascript:
							// cg_open('1','"+stocksStr+"');");
							// JSHandler.callJS(applet, "cg_open", new String[]
							// { "1", stocksStr});

							handleAllStocks4CG(applet, "1");
						} else if ("chart_genie_dl".equalsIgnoreCase(s[0])) {
							// String stocksStr =
							// CommandController.getInstance().getAllStocks4CG();
							// System.err.println("calling Javascript:
							// cg_open('0','"+stocksStr+"');");
							// JSHandler.callJS(applet, "cg_open", new String[]
							// { "0", stocksStr});

							handleAllStocks4CG(applet, "0");
						} else {
							JSHandler.callJS(applet, JSMETHODNAME, s);
						}
						Thread.sleep(1000);
					} catch (Exception e) {
						e.printStackTrace(System.err);
					}
				}
			});

			th.setName("Javascript Window Opening");
			th.setDaemon(true);
			th.setPriority(Thread.MIN_PRIORITY);
			th.start();
		} else {
			try {
				 String cmdStr = "\"C:\\Program Files\\Internet Explorer\\IEXPLORE.EXE\"";
				 
				 String osFlag = System.getProperty("os.name");
				 if(osFlag != null){
					 if (osFlag.startsWith("Windows")) {
						 try {
							 Runtime.getRuntime().exec(cmdStr + " " + url);
						 } catch (Exception e) {
							 ProcessBuilder pb = new ProcessBuilder(cmdStr, url);
							 Process p = pb.start();
						 }
					 }else if (osFlag.startsWith("Mac")) {
						 Process p=Runtime.getRuntime().exec( new String[] { "open" , "-a", "Safari", url}) ;
					 }
				 }

				// BareBonesBrowserLaunch.openURL(url);
				if ("chart_genie_rt".equalsIgnoreCase(s[0])) {
					// String stocksStr =
					// CommandController.getInstance().getAllStocks4CG();
					// System.err.println("calling Javascript:
					// cg_open('1','"+stocksStr+"');");
					// System.err.println();
					// JSHandler.callJS(applet, "cg_open", new String[] { "1",
					// stocksStr});

					handleAllStocks4CG(applet, "1");
				} else if ("chart_genie_dl".equalsIgnoreCase(s[0])) {
					// String stocksStr =
					// CommandController.getInstance().getAllStocks4CG();
					// System.err.println("calling Javascript:
					// cg_open('0','"+stocksStr+"');");
					// System.err.println();
					// JSHandler.callJS(applet, "cg_open", new String[] { "0",
					// stocksStr});

					handleAllStocks4CG(applet, "0");
				} else {
					// BareBonesBrowserLaunch.openURL(url);
				}

            } catch (Exception ex) {
                ex.printStackTrace();
                return false;
            }
        }
        return true;
    }

	public synchronized static void  setCG_Ready_flag(boolean flag){
		isCG_Ready_flag = flag;
	}
	
	public static void handleAllStocks4CG(final Applet applet, final String type) {

		if (!isCG_Ready_flag)
			return;

		setCG_Ready_flag(false);

		Thread t = new Thread(new Runnable() {
			public void run() {
				try {
					String stocksStr = CommandController.getInstance().getAllStocks4CG();
					System.err.println("calling Javascript: cg_open('" + type + "','" + stocksStr + "');");
					System.err.println();

					JSHandler.callJS(applet, "cg_open", new String[] { type, stocksStr });
				} catch (Exception e) {
					e.printStackTrace();
				} finally {
					//isCG_Ready_flag = true;
					setCG_Ready_flag(true);
				}
			}
		});
		t.start();
	}

	public void changeLanguage() {
		// TODO Auto-generated method stub

    }

    public JPanel getContentAreaPanel() {
        // TODO Auto-generated method stub
        return null;
    }

    public Integer getFunctionViewID() {
        return functionViewID;
    }

    public void inactive() {
        // TODO Auto-generated method stub

    }

    public boolean isBelongToFIQ() {
        // TODO Auto-generated method stub
        return false;
    }

    public void setColor() {
        // TODO Auto-generated method stub

    }

    public void setFont() {
        // TODO Auto-generated method stub

    }

    public void setText() {
        // TODO Auto-generated method stub

    }

    public int getFunctionViewType() {
        return FunctionView.POPUP_WEB_FUNCTIONVIEW;
    }

    public void windowDeIconified() {
        // TODO Auto-generated method stub
    }

    public void setFocus() {
        // TODO Auto-generated method stub
    }

    public String getCodeForController() {
        return null;
    }

    public boolean needTransCode() {
        return false;
    }

    public boolean isFromAHScreen() {
        return false;
    }
}
