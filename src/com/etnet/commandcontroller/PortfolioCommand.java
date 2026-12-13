package com.etnet.commandcontroller;

import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Observable;
import java.util.Vector;
import java.util.Map.Entry;

import com.etnet.client.IQClient;
import com.etnet.client.Parameters;
import com.etnet.network.http.HTTPConnectController;
import com.etnet.storage.struct.portfoliostruct.PortStockInfo;
import com.etnet.storage.struct.portfoliostruct.Portfolio;
import com.etnet.ui.ResManager;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.Formatter;

public class PortfolioCommand extends Observable {
    HTTPConnectController httpConnectController;

    public static final String ENC_UTF_8 = "UTF-8";
    // private final static String PRE_URL = "http://localhost:8080/HttpServer/";
    private static String PRE_URL;

    {
        PRE_URL = IQClient.httpIP + "/HttpServer/";
    }

    public boolean changePortName(int portCode, String name, boolean isBOC) {
        try {
            String urlString = HTTPConnectController.PORTFOLIOURL;
            if (isBOC) {
                urlString = HTTPConnectController.PORTFOLIOBOCURL;
            }
            StringBuilder post = new StringBuilder();
            post.append(HTTPConnectController.UID);
            post.append(IQClient.USER);
            post.append(HTTPConnectController.CP_CODE + portCode);

            post.append(HTTPConnectController.CP_NAME + URLEncoder.encode(name, ENC_UTF_8));
            // String resultStr = login();
            // String token = "";
            // if (resultStr != null) {
            // String[] strs = resultStr.split("\n");
            // if (strs.length >= 2) {
            // token = strs[1];
            // }
            // }
            String postString = post.deleteCharAt(0).toString();

            // System.out.println("postString: " + postString);
            String result = httpConnectController.getData(urlString, postString, true).get(0);
            if (result != null && result.equalsIgnoreCase("true")) {
                return true;
            }
            // if (!token.equals("")) {
            // String result = getUrl(url.toString(), token);
            // if (result != null && result.equalsIgnoreCase("true")) {
            // return true;
            // }
            // }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean changeFields(int portCode, List<String> fieldIDs, boolean isBOC) {
        // try {
        StringBuilder fieldids = new StringBuilder();
        for (String string : fieldIDs) {
            fieldids.append(string);
            fieldids.append(";");
        }
        if (fieldids.length() > 0) {
            fieldids = fieldids.deleteCharAt(fieldids.length() - 1);
        }
        String urlString = HTTPConnectController.PORTFOLIOURL;
        if (isBOC) {
            urlString = HTTPConnectController.PORTFOLIOBOCURL;
        }
        StringBuilder post = new StringBuilder();
        post.append(HTTPConnectController.UID);
        post.append(IQClient.USER);
        post.append(HTTPConnectController.C_FIELDID + fieldids.toString());
        post.append(HTTPConnectController.CP_CODE + portCode);
        String postString = post.deleteCharAt(0).toString();

        String result = httpConnectController.getData(urlString, postString, true).get(0);
        if (result != null && result.equalsIgnoreCase("true")) {
            return true;
        }
        // String resultStr = login();
        // String token = "";
        // if (resultStr != null) {
        // String[] strs = resultStr.split("\n");
        // if (strs.length >= 2) {
        // token = strs[1];
        // }
        // }
        // if (!token.equals("")) {
        // String result = getUrl(url.toString(), token);
        // if (result != null && result.equalsIgnoreCase("true")) {
        // return true;
        // }
        // }
        // } catch (IOException e) {
        // e.printStackTrace();
        // }
        return false;
    }

    public Map<Integer, Portfolio> getPortForlios(int portCode, boolean isBOC) {
        Map<Integer, Portfolio> map = new HashMap<Integer, Portfolio>();
        // try {
        String urlString = HTTPConnectController.PORTFOLIOLISTURL;
        if (isBOC) {
            urlString = HTTPConnectController.PORTFOLIOLISTBOCURL;
        }
        StringBuilder post = new StringBuilder();
        post.append(HTTPConnectController.UID);
        post.append(IQClient.USER);
        if (portCode != -1) {
            post.append("&cpcode=" + portCode);
        }
        String postString = post.deleteCharAt(0).toString();
        List<String> list = httpConnectController.getData(urlString, postString, true);

        // System.err.println("**** get portfolio list Http return DATA="+list);

        // String resultStr = login();
        // String token = "";
        // if (resultStr != null) {
        // String[] strs = resultStr.split("\n");
        // if (strs.length >= 2) {
        // token = strs[1];
        // }
        // }
        //
        // if (!token.equals("")) {
        // String result = getUrl(url.toString(), token);
        // String[] list = result.split("\n");
        for (String string : list) {
            String[] str = string.split(",");
            if (str.length == 4) {
                Portfolio port = new Portfolio();
                port.setPortCode(Integer.parseInt(str[0]));
                port.setPortFields(Arrays.asList(str[2].split(";")));
                port.setPortName(str[1]);
                map.put(Integer.parseInt(str[0]), port);
            }
        }
        // }
        // } catch (IOException e) {
        // e.printStackTrace();
        // }
        return map;
    }

    public boolean addStocks(PortStockInfo info, boolean isBOC) {
        try {
            String urlString = HTTPConnectController.PORTFOLIOADDURL;
            if (isBOC) {
                urlString = HTTPConnectController.PORTFOLIOADDBOCURL;
            }
            StringBuilder post = new StringBuilder();
            post.append(HTTPConnectController.UID);
            post.append(IQClient.USER);
            post.append(HTTPConnectController.CP_CODE + info.getPost());
            post.append(HTTPConnectController.C_CODE + info.getStock());
            if (info.getVolume() != null) {
                post.append(HTTPConnectController.C_HOLDINGSHARES + info.getVolume());
            }
            if (info.getAvgPrice() != null) {
                post.append(HTTPConnectController.C_AVGPRICE + info.getAvgPrice());
            }
            if (info.getHandingFee() != null) {
                post.append(HTTPConnectController.C_HANDINGFEE + info.getHandingFee());
            }
            if (info.getRemarks() != null) {
                post.append(HTTPConnectController.C_REMARKS + URLEncoder.encode(info.getRemarks(), ENC_UTF_8));
            }
            if (info.getTransDate() != null) {
                post.append(HTTPConnectController.DATE + info.getTransDate());
            }

            String postString = post.deleteCharAt(0).toString();
            List<String> resultList = httpConnectController.getData(urlString, postString, true);
            if (resultList.size() == 0) {
                return false;
            }
            String result = resultList.get(0);
            if (result != null && result.equalsIgnoreCase("true")) {
                setChanged();
                notifyObservers();
                return true;
            }

            // String resultStr = login();
            // String token = "";
            // if (resultStr != null) {
            // String[] strs = resultStr.split("\n");
            // if (strs.length >= 2) {
            // token = strs[1];
            // }
            // }
            // if (!token.equals("")) {
            // String result = getUrl(url.toString(), token);
            // if (result != null && result.equalsIgnoreCase("true")) {
            // return true;
            // }
            // }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean addStocks(List<PortStockInfo> infolist, boolean isBOC) {
        // try {
        // String resultStr = login();
        // String token = "";
        // if (resultStr != null) {
        // String[] strs = resultStr.split("\n");
        // if (strs.length >= 2) {
        // token = strs[1];
        // }
        // }
        // if (!token.equals("")) {
        try {
            StringBuilder url = new StringBuilder();
            if (isBOC) {
                url.append(HTTPConnectController.PORTFOLIOADDBOCURL + "?");
            } else {
                url.append(HTTPConnectController.PORTFOLIOADDURL + "?");
            }
            url.append(HTTPConnectController.UID);
            url.append(IQClient.USER);

            Map<Object, Object> map = new HashMap<Object, Object>();
            StringBuilder cpcode = new StringBuilder();
            StringBuilder ccode = new StringBuilder();
            StringBuilder choldingshares = new StringBuilder();
            StringBuilder cavgprice = new StringBuilder();
            StringBuilder chandingfee = new StringBuilder();
            StringBuilder cremarks = new StringBuilder();
            StringBuilder yyyyMMdd = new StringBuilder();
            StringBuilder corderNO = new StringBuilder();

            for (PortStockInfo info : infolist) {
                cpcode.append(info.getPost() + ",");
                ccode.append(info.getStock() + ",");
                if (info.getVolume() != null) {
                    choldingshares.append(info.getVolume() + ",");
                } else {
                    choldingshares.append("null,");
                }
                if (info.getAvgPrice() != null) {
                    cavgprice.append(info.getAvgPrice() + ",");
                } else {
                    cavgprice.append("null,");
                }
                if (info.getHandingFee() != null) {
                    chandingfee.append(info.getHandingFee() + ",");
                } else {
                    chandingfee.append("null,");
                }
                if (info.getRemarks() != null) {
                    cremarks.append(URLEncoder.encode(info.getRemarks(), ENC_UTF_8) + ",");
                } else {
                    cremarks.append("null,");
                }
                if (info.getTransDate() != null) {
                    yyyyMMdd.append(info.getTransDate() + ",");
                } else {
                    yyyyMMdd.append("null,");
                }
                if (info.getOrderno() != null) {
                    corderNO.append(info.getOrderno() + ",");
                } else {
                    corderNO.append("null,");
                }
            }
            if (cpcode.length() > 0) {
                cpcode = cpcode.deleteCharAt(cpcode.length() - 1);
            }
            if (ccode.length() > 0) {
                ccode = ccode.deleteCharAt(ccode.length() - 1);
            }
            if (choldingshares.length() > 0) {
                choldingshares = choldingshares.deleteCharAt(choldingshares.length() - 1);
            }
            if (cavgprice.length() > 0) {
                cavgprice = cavgprice.deleteCharAt(cavgprice.length() - 1);
            }
            if (chandingfee.length() > 0) {
                chandingfee = chandingfee.deleteCharAt(chandingfee.length() - 1);
            }
            if (cremarks.length() > 0) {
                cremarks = cremarks.deleteCharAt(cremarks.length() - 1);
            }
            if (yyyyMMdd.length() > 0) {
                yyyyMMdd = yyyyMMdd.deleteCharAt(yyyyMMdd.length() - 1);
            }

            if (corderNO.length() > 0) {
                corderNO = corderNO.deleteCharAt(corderNO.length() - 1);
            }
            map.put("cpcode", cpcode.toString());
            map.put("ccode", ccode.toString());
            map.put("choldingshares", choldingshares.toString());
            map.put("cavgprice", cavgprice.toString());
            map.put("chandingfee", chandingfee.toString());
            map.put("cremarks", cremarks.toString());
            map.put("yyyyMMdd", yyyyMMdd.toString());
            map.put("corderno", corderNO.toString());

            String result;
            result = httpConnectController.sendGetPostData(url.toString(), getmap(map).toString().getBytes());
            if (result != null && result.equalsIgnoreCase("true")) {
                setChanged();
                notifyObservers();
                return true;
            }
        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        // String result = getUrl(url.toString(), token, map);

        // }
        // } catch (IOException e) {1
        // e.printStackTrace();
        // }
        return false;
    }

    public boolean changeStocks(PortStockInfo info) {
        try {
            String urlString = HTTPConnectController.PORTFOLIOUPDATEURL;
            if (Parameters.isBOC) {
                urlString = HTTPConnectController.PORTFOLIOUPDATEBOCURL;
            }
            StringBuilder post = new StringBuilder();
            post.append(HTTPConnectController.UID);
            post.append(IQClient.USER);
            post.append(HTTPConnectController.CP_CODE + info.getPost());
            post.append(HTTPConnectController.C_CODE + info.getStock());
            if (info.getVolume() != null) {
                post.append(HTTPConnectController.C_HOLDINGSHARES + info.getVolume());
            }
            if (info.getAvgPrice() != null) {
                post.append(HTTPConnectController.C_AVGPRICE + info.getAvgPrice());
            }
            if (info.getHandingFee() != null) {
                post.append(HTTPConnectController.C_HANDINGFEE + info.getHandingFee());
            }
            if (info.getRemarks() != null) {
                post.append(HTTPConnectController.C_REMARKS + URLEncoder.encode(info.getRemarks(), ENC_UTF_8));
            }
            if (info.getTransDate() != null) {
                post.append(HTTPConnectController.DATE + info.getTransDate());
            }

            if (info.getOrderno() != null) {
                post.append(HTTPConnectController.C_ORDERNO + info.getOrderno());
            }

            if (Parameters.isBOC) {
                post.append(HTTPConnectController.C_OLDORDERNO + info.getOldOrderNo());
            }

            String postString = post.deleteCharAt(0).toString();
            String result = httpConnectController.getData(urlString, postString, true).get(0);
            if (result != null && result.equalsIgnoreCase("true")) {
                setChanged();
                notifyObservers();
                return true;
            }
            // String resultStr = login();
            // String token = "";
            // if (resultStr != null) {
            // String[] strs = resultStr.split("\n");
            // if (strs.length >= 2) {
            // token = strs[1];
            // }
            // }
            // if (!token.equals("")) {
            // String result = getUrl(url.toString(), token);
            // if (result != null && result.equalsIgnoreCase("true")) {
            // return true;
            // }
            // }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean changeStocks(List<PortStockInfo> infolist) {
        // try {
        // String resultStr = login();
        // String token = "";
        // if (resultStr != null) {
        // String[] strs = resultStr.split("\n");
        // if (strs.length >= 2) {
        // token = strs[1];
        // }
        // }
        // if (!token.equals("")) {
        try {

            StringBuilder urlSB = new StringBuilder();
            // urlSB.append(HTTPConnectController.PORTFOLIOUPDATEURL + "?");
            // urlSB.append(HTTPConnectController.UID);
            // urlSB.append(IQClient.USER);

            Map<Object, Object> map = new HashMap<Object, Object>();
            StringBuilder cpcode = new StringBuilder();
            StringBuilder ccode = new StringBuilder();
            StringBuilder choldingshares = new StringBuilder();
            StringBuilder cavgprice = new StringBuilder();
            StringBuilder chandingfee = new StringBuilder();
            StringBuilder cremarks = new StringBuilder();
            StringBuilder yyyyMMdd = new StringBuilder();
            StringBuilder corderNO = new StringBuilder();
            StringBuilder oldOrderNOSB = new StringBuilder();

            String url = HTTPConnectController.PORTFOLIOUPDATEURL;
            if (Parameters.isBOC) {
                url = HTTPConnectController.PORTFOLIOUPDATEBOCURL;
            }
            urlSB.append(url + "?");
            urlSB.append(HTTPConnectController.UID);
            urlSB.append(IQClient.USER);
            for (PortStockInfo info : infolist) {
                String oldOrderNo = info.getOldOrderNo();
                cpcode.append(info.getPost() + ",");
                ccode.append(info.getStock() + ",");
                if (info.getVolume() != null) {
                    choldingshares.append(info.getVolume() + ",");
                } else {
                    choldingshares.append("null,");
                }
                if (info.getAvgPrice() != null) {
                    cavgprice.append(info.getAvgPrice() + ",");
                } else {
                    cavgprice.append("null,");
                }
                if (info.getHandingFee() != null) {
                    chandingfee.append(info.getHandingFee() + ",");
                } else {
                    chandingfee.append("null,");
                }
                if (info.getRemarks() != null) {
                    cremarks.append(URLEncoder.encode(info.getRemarks(), ENC_UTF_8) + ",");
                } else {
                    cremarks.append("null,");
                }
                if (info.getTransDate() != null) {
                    yyyyMMdd.append(info.getTransDate() + ",");
                } else {
                    yyyyMMdd.append("null,");
                }
                if (info.getOrderno() != null) {
                    corderNO.append(info.getOrderno() + ",");
                } else {
                    corderNO.append("null,");
                }
                if (oldOrderNo != null) {
                    oldOrderNOSB.append(oldOrderNo + ",");
                } else {
                    oldOrderNOSB.append("null,");
                }
            }
            if (cpcode.length() > 0) {
                cpcode = cpcode.deleteCharAt(cpcode.length() - 1);
            }
            if (ccode.length() > 0) {
                ccode = ccode.deleteCharAt(ccode.length() - 1);
            }
            if (choldingshares.length() > 0) {
                choldingshares = choldingshares.deleteCharAt(choldingshares.length() - 1);
            }
            if (cavgprice.length() > 0) {
                cavgprice = cavgprice.deleteCharAt(cavgprice.length() - 1);
            }
            if (chandingfee.length() > 0) {
                chandingfee = chandingfee.deleteCharAt(chandingfee.length() - 1);
            }
            if (cremarks.length() > 0) {
                cremarks = cremarks.deleteCharAt(cremarks.length() - 1);
            }
            if (yyyyMMdd.length() > 0) {
                yyyyMMdd = yyyyMMdd.deleteCharAt(yyyyMMdd.length() - 1);
            }

            if (corderNO.length() > 0) {
                corderNO = corderNO.deleteCharAt(corderNO.length() - 1);
            }

            if (oldOrderNOSB.length() > 0) {
                oldOrderNOSB = oldOrderNOSB.deleteCharAt(oldOrderNOSB.length() - 1);
            }
            map.put("cpcode", cpcode.toString());
            map.put("ccode", ccode.toString());
            map.put("choldingshares", choldingshares.toString());
            map.put("cavgprice", cavgprice.toString());
            map.put("chandingfee", chandingfee.toString());
            map.put("cremarks", cremarks.toString());
            map.put("yyyyMMdd", yyyyMMdd.toString());
            map.put("corderno", corderNO.toString());
            map.put("oldorderno", oldOrderNOSB.toString());

            String result;
            // System.out.println("portfolio List : " + (url.toString() + "?" + getmap(map).toString()));
            result = httpConnectController.sendGetPostData(urlSB.toString(), getmap(map).toString().getBytes());
            if (result != null && result.equalsIgnoreCase("true")) {
                setChanged();
                notifyObservers();
                return true;
            }
        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        // String result = getUrl(url.toString(), token, map);
        // if (result != null && result.equalsIgnoreCase("true")) {
        // return true;
        // }
        // }
        // } catch (IOException e) {1
        // e.printStackTrace();
        // }
        return false;
    }

    public Boolean deleteStocks(int portCode, String orderStocksStr, boolean isBOC) {
        // try {
        String urlString = HTTPConnectController.PORTFOLIODELETEURL;
        if (isBOC) {
            urlString = HTTPConnectController.PORTFOLIODELETEBOCURL;
        }
        StringBuilder post = new StringBuilder();
        post.append(HTTPConnectController.UID);
        post.append(IQClient.USER);
        if (isBOC) {
            post.append(HTTPConnectController.C_ORDERNO + orderStocksStr.toString());
        } else {
            post.append(HTTPConnectController.C_CODE + orderStocksStr.toString());
        }
        post.append(HTTPConnectController.CP_CODE + portCode);

        String postString = post.deleteCharAt(0).toString();
        String result = httpConnectController.getData(urlString, postString, true).get(0);
        if (result != null && result.equalsIgnoreCase("true")) {
            setChanged();
            notifyObservers();
            return true;
        }
        return false;
    }

    public Boolean deleteStocks(int portCode, List<String> orderStocks, boolean isBOC) {
        StringBuilder orderStocksStr = new StringBuilder();
        for (String string : orderStocks) {
            orderStocksStr.append(string);
            orderStocksStr.append(",");
        }
        if (orderStocksStr.length() > 0) {
            orderStocksStr = orderStocksStr.deleteCharAt(orderStocksStr.length() - 1);
        }
        return deleteStocks(portCode, orderStocksStr.toString(), isBOC);
    }
    
    // 7.9 Chart Genie carry portfolio 1 to 5 's all stocks
    public String getAllStocks4CG() {
         Map<Integer, Portfolio> portForliosMap = new HashMap<Integer, Portfolio>();
         String portfolioDefaultName = ResManager.getText("PortfolioScreen.portfolioDefaultName");
         String portfolioName = "";
        List<PortStockInfo> portfolioStockList = null;
        String portfolioStocks = "";
        String rtnStr = "";

        // get all portfolio file info map
         portForliosMap = getPortForlios(-1, false);

        for (int i = 1; i <= Util.getPorfolioNum(); i++) {
            // get portfolio file name when need append portfolio file name 
             Portfolio portfolio = portForliosMap.get(i);

             if (portfolio != null && portfolio.getPortName() != null && !portfolio.getPortName().equals("")) {
                 portfolioName = portfolio.getPortName();
             } else {
                 portfolioName = portfolioDefaultName + i;
             }

            // rtnStr += portfolioName + "=";

            // get portfolio stock list
            portfolioStockList = CommandController.getInstance().getAllStocks(i);
            portfolioStocks = "";
            for (PortStockInfo info : portfolioStockList) {
                portfolioStocks += Formatter.format5DigitCode(info.getStock()) + ",";
            }
            if (portfolioStockList != null && portfolioStockList.size() > 0) {
                portfolioStocks = portfolioStocks.substring(0, portfolioStocks.length() - 1);
            }

            // Combine each portfolio file 's stock list
            // rtnStr += portfolioStocks + "|";
            // Combine each portfolio file 's stock list + @ + portfolio file name
            rtnStr += portfolioStocks + "@" + portfolioName + "|";
        }

        if (!"".equals(rtnStr)) {
            rtnStr = rtnStr.substring(0, rtnStr.length() - 1);
        }

        // System.err.println("in PortfolioCommand.getAllStocks4CG(), rtnStocksStr="+rtnStr);
        return rtnStr;
    }

    public List<PortStockInfo> getAllStocks(int portCode, boolean isBOC) {
        List<PortStockInfo> list = new ArrayList<PortStockInfo>();
        String urlString = HTTPConnectController.PORTFOLIOMENBERURL;
        if (isBOC) {
            urlString = HTTPConnectController.PORTFOLIOMENBERBOCURL;
        }
        // try {
        StringBuilder post = new StringBuilder();
        post.append(HTTPConnectController.UID);
        post.append(IQClient.USER);
        post.append(HTTPConnectController.CP_CODE + portCode);

        String postString = post.deleteCharAt(0).toString();
        //
        // String resultStr = login();
        // String token = "";
        // if (resultStr != null) {
        // String[] strs = resultStr.split("\n");
        // if (strs.length >= 2) {
        // token = strs[1];
        // }
        // }
        // if (!token.equals("")) {
        // String result = getUrl(url.toString(), token);
        List<String> resultlist = httpConnectController.getData(urlString, postString, true);
        if (resultlist != null) {
            // String[] resultlist = result.split("\n");

            for (String str : resultlist) {
                String[] port = str.split(",");
                if (port.length == 7) {
                    PortStockInfo info = new PortStockInfo();
                    info.setPost(portCode);
                    info.setStock(port[0]);
                    info.setVolume(port[1]);
                    info.setAvgPrice(port[2]);
                    info.setHandingFee(port[3]);
                    if (!port[4].equals("null"))
                        info.setTransDate(port[4]);
                    String remarks = port[5];
                    if (port[5] != null && port[5].length() > 0) {
                        try {
                            remarks = URLDecoder.decode(port[5], ENC_UTF_8);
                        } catch (UnsupportedEncodingException e) {
                            e.printStackTrace();
                        }
                    }
                    info.setRemarks(remarks);
                    info.setOrderno(port[6]);
                    info.setOldOrderNo(port[6]);
                    list.add(info);
                }
            }
        }
        // }
        // } catch (IOException e) {
        // e.printStackTrace();
        // }

        return list;
    }

    public boolean changePortCode(int portCode, int newPortCode, String orderStocks, boolean isBOC) {
        try {
            StringBuilder url = new StringBuilder();
            if (isBOC) {
                url.append(HTTPConnectController.PORTFOLIOMOVECODESBOCURL);
            } else {
                url.append(HTTPConnectController.PORTFOLIOMOVECODESURL);
            }
            url.append("?uid=" + IQClient.USER);
            url.append("&cpcode=" + portCode);
            url.append("&newcpcode=" + newPortCode);
            if (isBOC) {
                url.append("&cordernos=" + URLEncoder.encode(orderStocks, ENC_UTF_8));
            } else {
                url.append("&ccodes=" + URLEncoder.encode(orderStocks, ENC_UTF_8));
            }
            // String resultStr = login();
            // String token = "";
            // if (resultStr != null) {
            // String[] strs = resultStr.split("\n");
            // if (strs.length >= 2) {
            // token = strs[1];
            // }
            // }

            // if (!token.equals("")) {
            String result = getUrl(url.toString(), IQClient.TOKEN);
            if (result != null && result.equalsIgnoreCase("true")) {
                setChanged();
                notifyObservers();
                return true;
            }
            // }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean changePortCode(int portCode, int newPortCode, List<String> stocks, boolean isBOC) {
        if (stocks != null && stocks.size() > 0) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < stocks.size(); i++) {
                String str = stocks.get(i);
                if (str != null && !str.equals("")) {
                    if (i != 0)
                        sb.append(",");
                    sb.append(str);
                }
            }
            return changePortCode(portCode, newPortCode, sb.toString(), isBOC);
        }
        return false;
    }

    private String login() throws IOException {
        URL url = new URL(PRE_URL + "LoginServlet?uid=" + IQClient.USER + "&pwd=" + IQClient.USER);
        URLConnection conn = url.openConnection();
        byte[] buf = new byte[1024];
        InputStream is = conn.getInputStream();
        int ret = 0;
        StringBuffer buffer = new StringBuffer();
        while ((ret = is.read(buf)) > 0) {
            buffer.append(new String(buf, ENC_UTF_8).trim());
            // buf = new byte[1024];
        }
        is.close();
        ret = ret + 1;
        return buffer.toString();
    }

    private String getUrl(String urls, String token) throws IOException {
        StringBuilder result = new StringBuilder();
        URL url2 = new URL(urls + "&token=" + token);
        URLConnection conn2 = url2.openConnection();
        byte[] buf2 = new byte[1024];
        InputStream is2 = conn2.getInputStream();
        int ret2 = 0;
        String temp = new String();
        while ((ret2 = is2.read(buf2)) > 0) {
            String tempBuf = new String(buf2, ENC_UTF_8);
            temp = temp + tempBuf.substring(0, ret2);
            buf2 = new byte[1024];
        }
        temp.trim();
        result.append(temp);
        is2.close();

        return result.toString();
    }

    private String getUrl(String urls, String token, Map<Object, Object> postmap) throws IOException {
        StringBuilder result = new StringBuilder();
        URL url = new URL(urls + "&token=" + token);
        URLConnection conn2 = url.openConnection();

        conn2.setDoOutput(true);
        byte[] b = getmap(postmap).toString().getBytes();
        conn2.getOutputStream().write(b, 0, b.length);

        byte[] buf2 = new byte[1024];
        InputStream is2 = conn2.getInputStream();
        int ret2 = 0;
        String temp = new String();
        while ((ret2 = is2.read(buf2)) > 0) {
            String tempBuf = new String(buf2, ENC_UTF_8);
            temp = temp + tempBuf.substring(0, ret2);
            buf2 = new byte[1024];
        }
        temp.trim();
        result.append(temp);
        is2.close();

        return result.toString();
    }

    private static String getmap(Map<Object, Object> parameters) throws UnsupportedEncodingException {
        StringBuffer params = new StringBuffer();
        for (Entry<Object, Object> entry : parameters.entrySet()) {
            params.append(entry.getKey().toString());
            params.append("=");
            params.append(URLEncoder.encode(entry.getValue().toString(), ENC_UTF_8));
            params.append("&");
        }
        if (params.length() > 0) {
            params = params.deleteCharAt(params.length() - 1);
        }
        return params.toString();
    }

    // public static void main(String[] args) {
    // test_changePortName();
    // test_changeFields();
    // // test_getPortForlios();
    // // test_addStocks();
    // // test_changeStocks();
    //
    // // test_addStocks_multi();
    // // test_changeStocks_multi();
    // // test_deleteStocks();
    // // test_getAllStocks();
    // // test_getSSIP();
    // // String transServer = "http://localhost:8080/TransServer";
    // // System.out.println(transServer.substring(transServer.lastIndexOf("/")+1));
    // }
    //
    // public static void test_getSSIP() {
    // PortfolioCommand client = new PortfolioCommand();
    // try {
    // StringBuilder url = new StringBuilder();
    // url.append(PRE_URL + "SSIPServlet");
    // url.append("?uid=" + IQClient.USER);
    //
    // String resultStr = client.login();
    // String token = "";
    // if (resultStr != null) {
    // String[] strs = resultStr.split("\n");
    // if (strs.length >= 2) {
    // token = strs[1];
    // }
    // }
    // if (!token.equals("")) {
    // String result = client.getUrl(url.toString(), token);
    // System.out.println(result);
    // }
    // } catch (IOException e) {
    // e.printStackTrace();
    // }
    // }
    //
    // public static void test_getAllStocks() {
    // PortfolioCommand client = new PortfolioCommand();
    // List<PortStockInfo> infos = client.getAllStocks(1);
    // for (PortStockInfo info : infos) {
    // System.out.println("stock:" + info.getStock());
    // System.out.println("post:" + info.getPost());
    // System.out.println("avgprice:" + info.getAvgPrice());
    // System.out.println("handingfee:" + info.getHandingFee());
    // System.out.println("remarks:" + info.getRemarks());
    // System.out.println("transDate:" + info.getTransDate());
    // System.out.println("volume:" + info.getVolume());
    // System.out.println("orderno:" + info.getOrderno());
    // System.out.println("");
    // }
    //
    // }
    //
    // public static void test_changePortName() {
    // PortfolioCommand client = new PortfolioCommand();
    // boolean result = client.changePortName(1, "test H stock");
    // System.out.println(result);
    // }
    //
    // public static void test_changeFields() {
    // PortfolioCommand client = new PortfolioCommand();
    // List<String> list = new ArrayList<String>();
    // list.add("1");
    // list.add("2");
    // list.add("3");
    // list.add("7");
    // list.add("8");
    // boolean result = client.changeFields(1, list);
    // System.out.println(result);
    // }
    //
    // public static void test_getPortForlios() {
    // PortfolioCommand client = new PortfolioCommand();
    // Map<Integer, Portfolio> map = client.getPortForlios(-1);
    // Portfolio tempfolio = map.get(1);
    // System.out.println(tempfolio.getPortName());
    // System.out.println(tempfolio.getPortCode());
    // System.out.println(tempfolio.getPortFields().toString());
    // }
    //
    // public static void test_addStocks() {
    // PortfolioCommand client = new PortfolioCommand();
    // PortStockInfo info = new PortStockInfo();
    // info.setPost(1);
    // info.setStock("14");
    // info.setHandingFee("555.5");
    // info.setAvgPrice("555.5");
    // info.setRemarks("备注5");
    // info.setTransDate("20100505");
    // info.setVolume("555");
    // boolean result = client.addStocks(info);
    // System.out.println(result);
    // }
    //
    // public static void test_addStocks_multi() {
    // PortfolioCommand client = new PortfolioCommand();
    // List<PortStockInfo> list = new ArrayList<PortStockInfo>();
    // for (int i = 1; i < 5; i++) {
    // PortStockInfo info = new PortStockInfo();
    // info.setPost(1);
    // info.setStock(String.valueOf(i));
    // info.setHandingFee("555.5" + i);
    // info.setAvgPrice("555.5" + i);
    // if (i != 1) {
    // info.setRemarks("备注" + i);
    // }
    // info.setTransDate("2010050" + i);
    // info.setVolume("555" + i);
    // list.add(info);
    // }
    // boolean result = client.addStocks(list);
    // System.out.println(result);
    // }
    //
    // public static void test_changeStocks() {
    // PortfolioCommand client = new PortfolioCommand();
    // PortStockInfo info = new PortStockInfo();
    // info.setPost(1);
    // info.setStock("1");
    // info.setHandingFee("111.1");
    // info.setAvgPrice("111.1");
    // info.setRemarks("备注1");
    // info.setTransDate("20100507");
    // info.setVolume("111");
    // info.setOrderno("3");
    // boolean result = client.changeStocks(info);
    // System.out.println(result);
    // }
    //
    // public static void test_changeStocks_multi() {
    // PortfolioCommand client = new PortfolioCommand();
    // List<PortStockInfo> list = new ArrayList<PortStockInfo>();
    // for (int i = 1; i < 5; i++) {
    // PortStockInfo info = new PortStockInfo();
    // info.setPost(1);
    // info.setStock(String.valueOf(i));
    // info.setHandingFee("111.1" + i);
    // info.setAvgPrice("111.1" + i);
    // info.setRemarks("11备注" + i);
    // if (i != 2) {
    // info.setTransDate("2010010" + i);
    // info.setVolume("111" + i);
    // }
    // info.setOrderno("" + i);
    // list.add(info);
    // }
    // boolean result = client.changeStocks(list);
    // System.out.println(result);
    // }
    //
    // public static void test_deleteStocks() {
    // PortfolioCommand client = new PortfolioCommand();
    // boolean result = client.deleteStocks(1, "1,2,3,4");
    // System.out.println(result + "");
    // }

    public void setHTTPConnectController(HTTPConnectController httpConnectController) {
        this.httpConnectController = httpConnectController;
    }

}
