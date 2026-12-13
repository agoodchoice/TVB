package com.etnet.network.http;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.MalformedURLException;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;

import org.json.JSONArray;
import org.json.JSONObject;

import com.etnet.client.ConnectionTestPanel;
import com.etnet.client.IQClient;
import com.etnet.client.Parameters;

import com.etnet.storage.StructFormatter;
import com.etnet.storage.struct.fieldstruct.FieldStruct;
import com.etnet.storage.structformatter.Formatter;
//import com.sun.java.browser.net.ProxyService;


/**
 * It controls the httpconnection
 * 
 * @classname : HTTPConnectController.java
 * @author : Chris
 * @version :
 * @date : 2009-12-10
 */

public class HTTPConnectController {
    public static String HTTPIP;

    // public static String TRANSURL = IQClient.httpIP + "/HttpServer/TransServer/servlet/TransServlet";
    public static String TRANSURL = IQClient.httpIP + "/HttpServer/TransServer/servlet/TransExServlet";

    public static String BROKERURL = IQClient.httpIP + "/HttpServer/TransServer/servlet/BrokerServlet";
    public static String ClientLocation = IQClient.httpIP + "/HttpServer/webIQ/jsp/ip-service.jsp?ip=me";
    public static String  disclaimersLinkage = IQClient.httpIP + "/webiq-data/disclaimers.json";
    
    public static String BROKER_TYPE = "&brokerType=";

    public static String CODE = "&code=";
    public static String DATE = "&yyyyMMdd=";

    public static String CHARTURL = IQClient.httpIP + "/HttpServer/TransServer/servlet/SecServlet";

    public static String CHARTURL4Index = IQClient.httpIP + "/HttpServer/TransServer/servlet/IndexServlet";

    public static String CHARTURL4Future = IQClient.httpIP + "/HttpServer/TransServer/servlet/FutServlet";

    public static String MINTYPE = "&minType=";

    public static String CHARTURL4Warrant = IQClient.httpIP + "/HttpServer/TransServer/servlet/ChartWarServlet";

    public static String WARCD = "&warcd=";

    public static String NOT_ONLY_TODAY = "&isToday=0";
    public static String ONLY_TODAY = "&isToday=1";

    public static String AHCurrencyRateOf30 = "100&code=RMB&limit=30" + NOT_ONLY_TODAY;
    public static String AHCurrencyRateOf60 = "&code=RMB&limit=60" + NOT_ONLY_TODAY;
    public static String AH_TRUE = "&AH=1";
    public static String LIMITof30 = "&limit=30" + NOT_ONLY_TODAY;

    // public static String LOGINURL = IQClient.httpIP + "/HttpServer/LoginServlet";
    public static String LOGINURL = IQClient.httpIP + "/HttpServer/token.jsp";

    public static String HTTPURL = IQClient.httpIP + "/HttpServer/";
    public static String SSIPURL = IQClient.httpIP + "/HttpServer/SSIPServlet";
    public static String UID = "&uid=";
    public static String PWD = "&pwd=";
    public static String REGION = "&region=";

    public static String TOKEN = "&token=";
    public static String TRANSSUMMARYURL = IQClient.httpIP + "/HttpServer/TransServer/servlet/TransSummaryServlet";
    public static String LIMITof20 = "&limit=20";

    public static String PORTFOLIOURL = IQClient.httpIP + "/HttpServer/PortfolioServer/servlet/PortfolioServlet";
    public static String PORTFOLIOLISTURL = IQClient.httpIP + "/HttpServer/PortfolioServer/servlet/PortfolioList";
    public static String PORTFOLIOADDURL = IQClient.httpIP + "/HttpServer/PortfolioServer/servlet/AddPortfolioMember";
    public static String PORTFOLIOUPDATEURL = IQClient.httpIP
            + "/HttpServer/PortfolioServer/servlet/UpdatePortfolioMember";
    public static String PORTFOLIODELETEURL = IQClient.httpIP
            + "/HttpServer/PortfolioServer/servlet/DelPortfolioMember";
    public static String PORTFOLIOMENBERURL = IQClient.httpIP
            + "/HttpServer/PortfolioServer/servlet/PortfolioMemberList";
    public static String PORTFOLIOMOVECODESURL;

    public static String PORTFOLIOBOCURL;
    public static String PORTFOLIOLISTBOCURL;
    public static String PORTFOLIOADDBOCURL;
    public static String PORTFOLIOUPDATEBOCURL;
    public static String PORTFOLIODELETEBOCURL;
    public static String PORTFOLIOMENBERBOCURL;
    public static String PORTFOLIOMOVECODESBOCURL;

    /** The code for the one of the portfolios */
    public static String CP_CODE = "&cpcode=";
    /** The name for the one of the portfolios */
    public static String CP_NAME = "&cpname=";
    /** The fieldIDs to save for portfolios */
    public static String C_FIELDID = "&cfieldid=";
    /** The stockcodes in the portfolio */
    // http://192.168.1.205:9877/HttpServer/PortfolioServer/servlet/FavoriteNewServlet?method=add&cnewscode=2&cpnewsname=news&uid=a
    public static String C_CODE = "&ccode=";
    public static String C_HOLDINGSHARES = "&choldingshares=";
    public static String C_AVGPRICE = "&cavgprice=";
    public static String C_REMARKS = "&cremarks=";
    public static String C_PRICE = "&cprice=";
    public static String C_STATUS = "&cstatus=";
    public static String C_HANDINGFEE = "&chandingfee=";
    public static String C_ORDERNO = "&corderno=";
    public static String C_OLDORDERNO = "&oldorderno=";

    /** news Content */
    // public static String NEWSURL = "http://" + IQClient.httpIP + ":" + IQClient.httpPort
    // + "/HttpServer/NewsServer/NewsSearch?type=NEWSID&key=";
    public static String NEWSURL = IQClient.httpIP + "/HttpServer/NewsServer/NewsSearch";
    public final static String GET_CONTENT = "&type=NEWSID&key=";

    public static String ENCODE = "&encode=";
    public final static String BIG5 = "big5";
    public final static String UTF8 = "UTF-8";
    public final static String BIG5HK = "big5-HKscs";
    /** news Search */
    // public static String NEWSSEARCH_URL = "http://" + IQClient.httpIP + ":" + IQClient.httpPort
    // + "/HttpServer/NewsServer/NewsSearch?";
    public static String NEWSSEARCH_URL = IQClient.httpIP + "/HttpServer/NewsServer/NewsSearch";
    public static String KEY = "&key=";
    public static String TYPE = "&type=";
    public static String KEYWORD = "KEYWORD";
    public static String CHI = "_C";
    public static String ENG = "_E";
    public static String CATEGORY = "CATEGORY";
    public static String TOPIC = "TOPIC";
    public static String NEWSTYPE = "NEWSTYPE";
    public static String RELATEDSTOCK = "RELATEDSTOCK";
    public static String JOINTYPE = "&joinType=";
    public static String ISTODAY = "&isToday=0";
    public static String OR = ",or";
    public static String AND = ",and";
    public static String ENDNEWS = "&limit=400&groupID=rt";
    public static String TIMESTART = "&timeStart=";
    public static String TIMEEND = "&timeEnd=";
    public static String DEFAULTNEWS = "&key=&type=TOPIC";
    public static String DEFAULTNEWS_CHI = "&key=&type=CATEGORY_C";
    public static String DEFAULTNEWS_ENG = "&key=&type=CATEGORY_E";
    public static String ISRESTRICTED = "&isrestricted=";
    /** My news */
    // ?method=add&cnewscode=2&cpnewsname=news&uid=a
    public static String MYNEWSURL = IQClient.httpIP + "/HttpServer/PortfolioServer/servlet/";
    // public static String MYNEWS = "FavoriteNewServlet?uid=";
    public static String MYNEWS = "FavoriteNewServlet";
    public static String METHOD = "&method=";
    public static String ADD = "add";
    public static String REMOVE = "del";
    public static String LIST = "list";
    public static String NEWSCODE = "&cnewscode=";
    public static String NEWSNAME = "&cpnewsname=news";

    // public static String ALERTNEWS = "NewsAlertServlet?uid=";
    // public static String ALERTLIST = "NewsAlertListServlet?uid=";
    public static String ALERTNEWS = "NewsAlertServlet";
    public static String ALERTLIST = "NewsAlertListServlet";
    /** Editor choice */
    // public static String EDITORCHOICE = "http://" + IQClient.httpIP + ":" + IQClient.httpPort
    // + "/HttpServer/NewsServer/editorChoice.html?uid=";
    public static String EDITORCHOICE = IQClient.httpIP + "/HttpServer/NewsServer/editorChoice.html";

    public static String ACCESS_URL = IQClient.httpIP + "/HttpServer/jsp/IQ_App/etprivate_GetAR.jsp";
    public static String MODID = "&MOD_ID=";
    public static long httpRequestTimes= 0;
    //202.62.215.188   chartse.etnet.com.hk
    // CHARTURL = IQClient.httpIP + "/HttpServer/TransServer/servlet/SecServlet";
    
    // public static String Forex_URL = "http://202.62.215.188/HttpServer/TransServer/servlet/ForexServlet";
    public static String Forex_URL = IQClient.httpIP + "/HttpServer/TransServer/servlet/ForexServlet";
    public static String Forex_URL_POST = "&isForex=y&limit=1232&dataType=hist_today";
    public static String Forex_URL_POST_2DAYS = "&isForex=y&limit=3&dataType=hist_today";
    // &minType=100&code=FOREX.USD/HKD&limit=1232&dataType=hist_today
    // &uid=DEV04&token=%C3%B1%C2%89%3B%C2%85%C2%8D%7D%C3%87R0b%5B%C3%84%C3%91%C2%BE%C3%A1%16%09%14%C2%A7%40%C2%9C%0C%C2%BE%C2%A8
    	
    // http://192.168.1.205:9877/TransServer/servlet/SecServlet?minType=1&code=2

    // http://192.168.1.205:9877/HttpServer/servlet/BrokerServlet?brokerType=2&code=1&yyyyMMdd=20100304
    public Map<String, Formatter> formatterMap;

    public enum ReqTypeOfChart {
        Stock, Future, Index, Index_SH, Index_SZ, Forex
    };

    public static void initHttpIP() {
        // TRANSURL = IQClient.httpIP + "/HttpServer/TransServer/servlet/TransServlet";
        TRANSURL = IQClient.httpIP + "/HttpServer/TransServer/servlet/TransExServlet";

        BROKERURL = IQClient.httpIP + "/HttpServer/TransServer/servlet/BrokerServlet";

        CHARTURL = IQClient.httpIP + "/HttpServer/TransServer/servlet/SecServlet";
        CHARTURL4Index = IQClient.httpIP + "/HttpServer/TransServer/servlet/IndexServlet";
        CHARTURL4Future = IQClient.httpIP + "/HttpServer/TransServer/servlet/FutServlet";
        CHARTURL4Warrant = IQClient.httpIP + "/HttpServer/TransServer/servlet/ChartWarServlet";

        // LOGINURL = IQClient.httpIP + "/HttpServer/LoginServlet";
        LOGINURL = IQClient.httpIP + "/HttpServer/token.jsp";

        HTTPURL = IQClient.httpIP + "/HttpServer/";
        SSIPURL = IQClient.httpIP + "/HttpServer/SSIPServlet";
        TRANSSUMMARYURL = IQClient.httpIP + "/HttpServer/TransServer/servlet/TransSummaryServlet";
        PORTFOLIOURL = IQClient.httpIP + "/HttpServer/PortfolioServer/servlet/PortfolioServlet";
        PORTFOLIOLISTURL = IQClient.httpIP + "/HttpServer/PortfolioServer/servlet/PortfolioList";
        PORTFOLIOADDURL = IQClient.httpIP + "/HttpServer/PortfolioServer/servlet/AddPortfolioMember";
        PORTFOLIOUPDATEURL = IQClient.httpIP + "/HttpServer/PortfolioServer/servlet/UpdatePortfolioMember";
        PORTFOLIODELETEURL = IQClient.httpIP + "/HttpServer/PortfolioServer/servlet/DelPortfolioMember";
        PORTFOLIOMENBERURL = IQClient.httpIP + "/HttpServer/PortfolioServer/servlet/PortfolioMemberList";
        PORTFOLIOMOVECODESURL = IQClient.httpIP + "/HttpServer/PortfolioServer/servlet/UpdatePortfolioCode";

        PORTFOLIOBOCURL = IQClient.httpIP + "/HttpServer/PortfolioServer/servlet/PortfolioServlet2G";
        PORTFOLIOLISTBOCURL = IQClient.httpIP + "/HttpServer/PortfolioServer/servlet/PortfolioList2G";
        PORTFOLIOADDBOCURL = IQClient.httpIP + "/HttpServer/PortfolioServer/servlet/AddPortfolioMember2G";
        PORTFOLIOUPDATEBOCURL = IQClient.httpIP + "/HttpServer/PortfolioServer/servlet/UpdatePortfolioMember2G";
        PORTFOLIODELETEBOCURL = IQClient.httpIP + "/HttpServer/PortfolioServer/servlet/DelPortfolioMember2G";
        PORTFOLIOMENBERBOCURL = IQClient.httpIP + "/HttpServer/PortfolioServer/servlet/PortfolioMemberList2G";
        PORTFOLIOMOVECODESBOCURL = IQClient.httpIP + "/HttpServer/PortfolioServer/servlet/UpdatePortfolioCode2G";

        NEWSURL = IQClient.httpIP + "/HttpServer/NewsServer/NewsSearch";
        NEWSSEARCH_URL = IQClient.httpIP + "/HttpServer/NewsServer/NewsSearch";
        MYNEWSURL = IQClient.httpIP + "/HttpServer/PortfolioServer/servlet/";
        EDITORCHOICE = IQClient.httpIP + "/HttpServer/NewsServer/editorChoice.html";
        ACCESS_URL = IQClient.httpIP + "/HttpServer/jsp/IQ_App/etprivate_GetAR.jsp";

    }

    /*
     * public enum Day { SUNDAY, MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY }
     */

    public HTTPConnectController() {

    }

    // public FieldStruct getRMBCurrRate(String urlString, String postString) {
    // boolean isPost = true;
    // String field = "I1002";
    // String code = "RMB";
    //
    // postString = postString + UID + IQClient.USER + TOKEN + IQClient.TOKEN;
    // List<String> arrayList = this.sendGetData(urlString, postString, null, isPost);
    //
    // StructFormatter.getInstance();
    // Formatter formatter = StructFormatter.fieldFormatMap.get(field);
    // FieldStruct struct = (FieldStruct) formatter.formatData(code, field, arrayList);
    //
    // return struct;
    // }

    // public static class CustomAuthenticator extends Authenticator {
    //
    // private String userName = "";
    // private String password = "";
    //
    // public CustomAuthenticator(String userName, String password) {
    // super();
    // this.userName = userName;
    // this.password = password;
    // }
    //
    // // Called when password authorization is needed
    // protected PasswordAuthentication getPasswordAuthentication() {
    // // Get information about the request
    // String prompt = getRequestingPrompt();
    // String hostname = getRequestingHost();
    // InetAddress ipaddr = getRequestingSite();
    //
    // int port = getRequestingPort();
    // // Return the information (a data holder that is used by Authenticator)
    // if (password == null) {
    // password = "";
    // }
    // return new PasswordAuthentication(userName, password.toCharArray());
    //
    // }
    // }

    public synchronized List<String> sendGetData(String urlString, String postString, String encode, boolean isPost) {
        ArrayList<String> arrayList = new ArrayList<String>();

        HttpURLConnection urlConnection = null;
        BufferedReader br = null;
        OutputStream out = null;
        

    	
    	
        try {
            // http://192.168.1.205:9877/HttpServer/LoginServlet?&uid=chris119_192.168.1.78&pwd=chris119_192.168.1.78
        	// urlString = urlString.replaceAll(IQClient.httpIP , "http://202.62.215.31");
        	
        	httpRequestTimes++;
            String reqUrl = urlString;
            
            if(postString != null && postString.length() >0 ){
            	reqUrl +=  "?" + postString;
            }
            
            //IQClient.printHttpReq("HTTP Request Url=" + reqUrl +"\t httpRequestTimes="+ httpRequestTimes);

            // System.err.println("HTTP Request Url=" + reqUrl);
         	
//          if(postString.indexOf("HSI") > 0)
//        	{
//            	try{
//            		throw new IOException();
//            	}catch(Exception e){
//            		e.printStackTrace();
//            	}
//        	}
         	
            URL url = new URL(urlString);

            urlConnection = (HttpURLConnection) url.openConnection();

            urlConnection.setRequestMethod("POST");
            urlConnection.setRequestProperty("Accept-Encoding", "gzip,deflate");
            urlConnection.setDoInput(true);
            urlConnection.setDoOutput(true);
            urlConnection.setUseCaches(false);
            urlConnection.setAllowUserInteraction(false);

            out = urlConnection.getOutputStream();

            out.write(postString.getBytes(), 0, postString.getBytes().length);

            // urlConnection.getOutputStream().write(postString.getBytes(),0,postString.getBytes().length);

            new StringBuffer();
            // urlConnection.
            String contentEncoding = urlConnection.getHeaderField("Content-Encoding");

            if (encode != null && encode.equals(BIG5)) {
                encode = BIG5HK;
            }
            if (contentEncoding != null && contentEncoding.indexOf("gzip") >= 0) {
                if (encode == null)
                    br = new BufferedReader(new InputStreamReader(new GZIPInputStream(urlConnection.getInputStream()),
                            "utf-8"));
                else {
                    br = new BufferedReader(new InputStreamReader(new GZIPInputStream(urlConnection.getInputStream()),
                            encode));
                }

            } else {
                if (encode == null)
                    br = new BufferedReader(new InputStreamReader(urlConnection.getInputStream(), "utf-8"));
                else {
                    br = new BufferedReader(new InputStreamReader(urlConnection.getInputStream(), encode));
                }
            }

            String strLine;
            while ((strLine = br.readLine()) != null) {
                arrayList.add(strLine);
            }

            IQClient.printHttpReq("HTTP Request Url=" + reqUrl +"\t httpRequestTimes="+ httpRequestTimes + "\t arrayList.size=" + arrayList.size());
            
            
        } catch (MalformedURLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (java.io.FileNotFoundException e) {
            System.err.println("Cant get data from :" + urlString);
        } catch (java.net.NoRouteToHostException e) {
            System.err.println(" No route to host :" + urlString);
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } finally {
            if (br != null) {
                try {
                    br.close();
                } catch (IOException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }
            if (out != null) {

                try {
                    out.close();
                } catch (IOException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }
            if (urlConnection != null) {
                urlConnection.disconnect();
            }
        }
        return arrayList;
    }

    /** Get data from httpserver and format it */
    public FieldStruct sendGetData(String code, String field, String urlString, String postString, boolean isPost) {
    	
		
        postString = postString + UID + IQClient.USER + TOKEN + IQClient.TOKEN;
        List<String> arrayList = this.sendGetData(urlString, postString, null, isPost);

        StructFormatter.getInstance();
        Formatter formatter = StructFormatter.fieldFormatMap.get(field);
        FieldStruct struct = (FieldStruct) formatter.formatData(code, field, arrayList);

        return struct;
    }

    // a new FID for Warrant
    public FieldStruct sendGetData4Warrant(String code, String field, String urlString, String postString,
            boolean isPost) {
        postString = postString + UID + IQClient.USER + TOKEN + IQClient.TOKEN;
        List<String> arrayList = this.sendGetData(urlString, postString, null, isPost);

        StructFormatter.getInstance();
        Formatter formatter = StructFormatter.fieldFormatMap.get(field); // I101
        FieldStruct struct = (FieldStruct) formatter.formatData(code, field, arrayList);

        return struct;
    }

    /** Get data without token */
    // public List<String> getSimData(String urlString, String postString, boolean isPost) {
    // List<String> arrayList = this.sendGetData(urlString, postString, null, isPost);
    // URL fullURL = null;
    // HttpURLConnection urlConn = null;
    // try {
    //
    // fullURL = new URL(urlString);
    // urlConn = (HttpURLConnection) fullURL.openConnection();
    // urlConn.setRequestMethod("POST");
    // urlConn.setDoInput(true);
    // urlConn.setDoOutput(true);
    // urlConn.setUseCaches(false);
    // urlConn.setAllowUserInteraction(false);
    // BufferedReader in = new BufferedReader(new InputStreamReader(urlConn.getInputStream()));
    //
    // StringBuffer sb = new StringBuffer();
    // String inputLine;
    // while ((inputLine = in.readLine()) != null) {
    // sb.append(inputLine);
    // }
    // in.close();
    // String info = sb.toString();
    // } catch (MalformedURLException e) {
    // // TODO Auto-generated catch block
    // urlConn.disconnect();
    // } catch (IOException e) {
    // // TODO Auto-generated catch block
    // urlConn.disconnect();
    // }
    // return arrayList;
    // }
    /** Get data from httpserver without format */
    public List<String> getData(String urlString, String postString, boolean isPost) {
        postString = postString + TOKEN + IQClient.TOKEN;
        List<String> arrayList = this.sendGetData(urlString, postString, null, isPost);
        return arrayList;
    }

    
    public List<String> getData(String urlString, String postString, String encode, boolean isPost) {
        postString = postString + TOKEN + IQClient.TOKEN;
        List<String> arrayList = this.sendGetData(urlString, postString, encode, isPost);
        return arrayList;
    }

    /** To use post method to send data */
    public String sendGetPostData(String urlString, byte[] postdata) {
        StringBuilder data = new StringBuilder();

        URL url;
        URLConnection conn = null;
        BufferedReader br = null;
        try {
            url = new URL(urlString + TOKEN + IQClient.TOKEN);
            conn = url.openConnection();
            conn.setDoOutput(true);

            conn.getOutputStream().write(postdata, 0, postdata.length);
            String strLine;

            br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            while ((strLine = br.readLine()) != null) {
                data.append(strLine);
            }
        } catch (MalformedURLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } finally {
            try {
                if (br != null) {
                    br.close();
                }
            } catch (Exception e2) {
                // TODO: handle exception
            }
        }

        return data.toString();
    }

    /** For proxy */
    private static String proxyHost;
    private static int proxyPort;
    public static String proxyType;
    private static Proxy httpProxy;

    public static void initProxyInfo() {
        boolean usingProxy = false;
        if (!detectProxy()) {
            usingProxy = false;
            IQClient.setNeedProxy("false");

        } else {
            usingProxy = true;
            IQClient.setNeedProxy("true");
        }
        if (IQClient.IS_CONN_TEST) {
            ConnectionTestPanel.getInstance().setProxyServer(usingProxy);

        }
        constructProxy();
    }

    static String httpURLForProxy = "http://www.etnet.com.hk";
    static String socketURLForProxy = "socket://www.etnet.com.hk";

    public static boolean detectProxy() {

        // System.out.println("detect proxy");
        // boolean isUsedProxySelector = false;
//        java.net.InetSocketAddress addr = null;
//        com.sun.java.browser.net.ProxyInfo[] pi = null;
//        try {
//            pi = ProxyService.getProxyInfo(new URL(httpURLForProxy));
//            try {
//                if (pi != null && pi.length > 0) {
//                    proxyHost = pi[0].getHost();
//                    proxyPort = pi[0].getPort();
//                    return true;
//                }
//            } catch (Exception e) {
//                System.out.println("unknown error occur when retrieve proxy setting");
//                return false;
//            }
//            return false;
//        } catch (Exception e) 
        {
        	
            // if (e.getMessage().equalsIgnoreCase("Proxy service provider is not yet set")) {
            System.setProperty("java.net.useSystemProxies", "true"); // I don't know if this part is always
            List<Proxy> l = null;
            boolean isSet = false;
            List<String> uriList = new ArrayList<String>();
            uriList.add("http://www.etnet.com.hk");
            uriList.add("socket://www.etnet.com.hk");
            for (String uri : uriList) {
                if (isSet) {
                    break;
                }
                try {
                    l = ProxySelector.getDefault().select(new java.net.URI(uri));
                } catch (URISyntaxException e1) {
                    e1.printStackTrace();
                }

                for (Iterator<Proxy> iter = l.iterator(); iter.hasNext();) {
                    Proxy proxy = iter.next();
                    InetSocketAddress iNetAddr = (InetSocketAddress) proxy.address();
                    if (iNetAddr == null) {
                        // com.etnet.utilities.LogUtils.log.info(this, "No Proxy");
                        // System.out.println("detected IE has No Proxy");
                        // NEED_PROXY = false;
                    } else {
                        // NEED_PROXY = true;
                        if (proxy.type() == Proxy.Type.SOCKS) {
                            proxyHost = iNetAddr.getHostName();
                            proxyPort = iNetAddr.getPort();
                            proxyType = "SOCKS";
                            System.out.println("Found a SOCKS proxyIP:port=" + proxyHost + ":" + proxyPort);
                            isSet = true;
                            break;
                        }
                        if (proxy.type() == Proxy.Type.HTTP) {
                            proxyHost = iNetAddr.getHostName();
                            proxyPort = iNetAddr.getPort();
                            proxyType = "HTTP";
                            System.out.println("Found a HTTP proxyIP:port=" + proxyHost + ":" + proxyPort);
                            isSet = true;
                            break;
                        }
                    }
                } // end for
            }
            if (!isSet) {
                // IQClient.setNeedProxy("false");
                System.out.println("No Proxy");
                return false;
            } else {
                return true;
            }
            // ProxySelector.setDefault(null);
        }
    }

    // public static boolean detectPacProxy() {
    // BrowserProxyInfo b = new BrowserProxyInfo();
    // b.setType(ProxyType.AUTO);
    // b.setAutoConfigURL("file://d:/proxy.pac");
    // File file = new File("d:/proxy.pac");
    // if (!file.exists()) {
    // IQClient.setNeedProxy("false");
    // return false;
    // }
    // DummyAutoProxyHandler handler = new DummyAutoProxyHandler();
    // try {
    // handler.init(b);
    // } catch (ProxyConfigException e1) {
    // // TODO Auto-generated catch block
    // e1.printStackTrace();
    // }
    //
    // URL url;
    // try {
    // // need add socket
    // url = new URL("http://www.etnet.com.hk");
    // ProxyInfo[] ps = handler.getProxyInfo(url);
    // for (ProxyInfo p : ps) {
    // String[] info = p.toString().split(":");
    // proxyHost = info[0];
    // proxyPort = Integer.parseInt(info[1]);
    // }
    // return true;
    // } catch (MalformedURLException e) {
    // // TODO Auto-generated catch block
    // e.printStackTrace();
    // return false;
    // }
    // }

    // construct the instance of Proxy for http
    public static void constructProxy() {
        try {
            InetSocketAddress iNetAddr = new InetSocketAddress(proxyHost, proxyPort);
            if ("SOCKS".equals(proxyType)) {
                httpProxy = new Proxy(Proxy.Type.SOCKS, iNetAddr);
            } else if ("HTTP".equals(proxyType)) {
                httpProxy = new Proxy(Proxy.Type.HTTP, iNetAddr);
            }
        } catch (IllegalArgumentException ex) {
        }
    }

    public String getProxyHost() {
        return proxyHost;
    }

    public int getProxyPort() {
        return proxyPort;
    }

    public static void main(String[] args) {
        HTTPConnectController hConnectController = new HTTPConnectController();
        // hConnectController.sendGetData(TRANS,
        // "http://192.168.1.204:8080/TransServer/servlet/TransServlet?code=5");

    }

    public String[] getDisclaimers(String urlString) {
    	if(urlString == null) {
    		return null;
    	}
    	
    	List<String> reply = this.sendGetData(urlString, "", null, true);
        try 
        {
            String response = "";
            if(reply != null && reply.size() >= 1 ) {
            	response = reply.toString();
            	response = response.replaceAll("  ", " ");
            	response = response.replaceAll("  ", " ");
            	response = response.replaceAll("  ", " ");
            	response = response.replaceAll("  ", " ");
            	response = response.replaceAll("  ", " ");
            	

            	response = response.replace(", \"", "\"");
            
	            if (response != null &&  response.length() > 0) {
	                JSONArray jsonArr = new  JSONArray(response);
	                if(jsonArr.length() >= 1) {
	               		JSONObject jsObject = (JSONObject)jsonArr.get(0);
	               		Object disclaimer= jsObject.getString("ICE_Disclaimer");
	               		JSONArray jsonArr2= new  JSONArray(disclaimer.toString());
	               		if(jsonArr2 != null && jsonArr2.length() > 0) {
	               			Object obj =jsonArr2.get(0);
	               			if(obj != null && (obj instanceof JSONObject)) {
			               		JSONObject jsObject2 = (JSONObject)jsonArr2.get(0);
			               		
			               		String tc = jsObject2.getString("tc");
			               		String sc = jsObject2.getString("sc");
			               		String en = jsObject2.getString("en");
			               		String [] returnval = new String[] {tc,sc,en};
			               		return returnval;
	               			}
	               		}
	                }
	            }	
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    	return null;
    }
    
    
    public String getClientLocation() {
        String countryId = "";
        String urlString = HTTPConnectController.ClientLocation;
        
    	List<String> reply = this.sendGetData(urlString, "", null, true);
    	
        try 
        {
        	//public List<String> sendGetData(String urlString, String postString, String encode, boolean isPost) {
            String response = "";
            if(reply != null && reply.size() >= 1 ) {
            	response = reply.get(0);
            }
            
            if (response != null &&  response.length() > 0) {
                JSONObject resultObj = new JSONObject(response);
                String status = resultObj.getString("status");
                if ("success".equals(status)) {
                    JSONObject dataObj = resultObj.getJSONObject("data");
                    if(dataObj != null) {
	                    String is_cn_string = dataObj.getString("is_cn");
	                    boolean is_cn_boolean = dataObj.getBoolean("is_cn");
	                    if("true".equalsIgnoreCase(is_cn_string) || is_cn_boolean) {
	                    	countryId = Parameters.LOCATION_ID_CN;
	                    } else {
	                    	countryId = Parameters.LOCATION_ID_HK;
	                    }
                    }
                }
            }	
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return countryId ;
    }
}
