package com.etnet.commandcontroller;

import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.etnet.client.IQClient;
import com.etnet.network.http.HTTPConnectController;
import com.etnet.ui.limitalarm.setup.bean.AddCodeConfig;
import com.etnet.ui.limitalarm.setup.bean.LimitAlarmConfig;

public class AlertCommand {

    HTTPConnectController httpConnectController;
    // private final static String PRE_URL = "http://localhost:8080/HttpServer/";
    // private final static String PRE_URL = "http://192.168.1.205:9877/HttpServer/";
    private final static String user = IQClient.USER;
    private final static String pwd = IQClient.PASS;
    private static String token = IQClient.TOKEN;

    public static List<LimitAlarmConfig.CodeConfig> getAlarmCodeConfig() {
        List<LimitAlarmConfig.CodeConfig> list = new ArrayList<LimitAlarmConfig.CodeConfig>();
        try {
            StringBuilder url = new StringBuilder();
            url.append(HTTPConnectController.HTTPURL + "PortfolioServer/servlet/LimitAlertListServlet");
            url.append("?uid=" + user);
            String result = getUrl(url.toString(), token);
            if (result != null) {
                String[] resultlist = result.split("\n");
                for (String str : resultlist) {
                    String[] port = str.split(",");
                    if (port.length >= 9) {
                        LimitAlarmConfig.CodeConfig info = new LimitAlarmConfig.CodeConfig();
                        if ("null" == port[0].trim() || port[0].length() == 0) {
                            info.setCode(null);
                        } else {
                            info.setCode(port[0]);
                        }
                        if (null == port[1] || port[1].length() == 0) {
                            info.setBid(null);
                        } else {
                            info.setBid(Double.parseDouble(port[1]));
                        }
                        if (null == port[2] || port[2].length() == 0) {
                            info.setAsk(null);
                        } else {
                            info.setAsk(Double.parseDouble(port[2]));
                        }
                        if (null == port[3] || port[3].length() == 0) {
                            info.setChange(null);
                        } else {
                            info.setChange(Double.parseDouble(port[3]));
                        }
                        if (null == port[4] || port[4].length() == 0) {
                            info.setPercentChange(null);
                        } else {
                            info.setPercentChange(Double.parseDouble(port[4]));
                        }
                        if (null == port[5] || port[5].length() == 0) {
                            info.setQuantityLast(null);
                        } else {
                            info.setQuantityLast(Long.parseLong(port[5]));
                        }
                        if (null == port[6] || port[6].length() == 0) {
                            info.setVolume(null);
                        } else {
                            info.setVolume(Long.parseLong(port[6]));
                        }
                        if (null == port[7] || port[7].length() == 0) {
                            info.setChange2CallPrice(null);
                        } else {
                            info.setChange2CallPrice(Double.parseDouble(port[7]));
                        }

                        info.setOrder(Integer.parseInt(port[8]));

                        if (port.length >= 10) {
                            if (null == port[9] || port[9].length() == 0) {
                                info.setTurnover(null);
                            } else {
                                try {
                                    info.setTurnover(Long.parseLong(port[9]));
                                } catch (NumberFormatException e) {
                                    info.setTurnover(Long.parseLong(port[9].substring(0, port[9].indexOf("."))));
                                }

                            }
                        }
                        if (port.length >= 11) {
                            if (null == port[10] || port[10].length() == 0) {
                                info.setMaxLast(null);
                            } else {
                                info.setMaxLast(Double.parseDouble(port[10]));
                            }
                        }
                        if (port.length >= 12) {
                            if (null == port[11] || port[11].length() == 0) {
                                info.setMinLast(null);
                            } else {
                                info.setMinLast(Double.parseDouble(port[11]));
                            }
                        }
                        list.add(info);
                    }
                }

            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean[] getAlarmPopupAndSound() {
        boolean[] results = null;
        try {
            StringBuilder url = new StringBuilder();
            url.append(HTTPConnectController.HTTPURL + "PortfolioServer/servlet/LimitAlertSetListServlet");
            url.append("?uid=" + user);

            String result = getUrl(url.toString(), token);
            if (result != null && !result.trim().equals("")) {
                String[] res = result.split(",", 2);
                // results = new boolean[] { !"0".equals(res[0]), !res[1].equals("0") };
                results = new boolean[] { !"0".equals(res[0]), !res[1].trim().equals("0") };
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return results;
    }

    // if one not change, null in it position
    public static boolean updateAlarmPopupAndSound(Boolean[] value) {
        if (value != null && value.length >= 2) {
            try {
                StringBuilder url = new StringBuilder();
                url.append(HTTPConnectController.HTTPURL + "PortfolioServer/servlet/LimitAlertSetServlet");
                url.append("?uid=" + user);
                if (value[0] != null) {
                    url.append("&autoEject=" + (value[0] ? "1" : "0"));
                }
                if (value[1] != null) {
                    url.append("&screenPrompts=" + (value[1] ? "1" : "0"));
                }

                String result = getUrl(url.toString(), token);
                if (result != null && result.equalsIgnoreCase("true")) {
                    return true;
                }

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    public static boolean delAlarmCodeConfig(String orders) {
        try {
            StringBuilder url = new StringBuilder();
            url.append(HTTPConnectController.HTTPURL + "PortfolioServer/servlet/DelLimitAlertServlet");
            url.append("?uid=" + user);
            url.append("&orderNO=" + orders.toString());

            String result = getUrl(url.toString(), token);
            if (result != null && result.equalsIgnoreCase("true")) {
                return true;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    // include add and update
    public static boolean updateAlarmCodeConfig(List<AddCodeConfig> previousConfig) {
        try {
            StringBuilder url = new StringBuilder();
            url.append(HTTPConnectController.HTTPURL + "PortfolioServer/servlet/LimitAlertServlet");
            url.append("?uid=" + user);

            Map<Object, Object> map = new HashMap<Object, Object>();
            StringBuilder ccode = new StringBuilder();
            StringBuilder corderNO = new StringBuilder();
            StringBuilder cbid = new StringBuilder();
            StringBuilder cask = new StringBuilder();
            StringBuilder cchange = new StringBuilder();
            StringBuilder cchangePercent = new StringBuilder();
            StringBuilder cqtylast = new StringBuilder();
            StringBuilder csharesTr = new StringBuilder();
            StringBuilder cchgCP = new StringBuilder();
            StringBuilder cturnover = new StringBuilder();
            StringBuilder cminLast = new StringBuilder();
            StringBuilder cmaxLast = new StringBuilder();

            for (AddCodeConfig info : previousConfig) {
                corderNO.append(info.getOrder() + ",");
                if (info.getCode() != null) {
                    ccode.append(info.getCode() + ",");
                } else {
                    ccode.append("null,");
                }
                if (info.getBid() != null) {
                    cbid.append(info.getBid() + ",");
                } else {
                    cbid.append("null,");
                }

                if (info.getAsk() != null) {
                    cask.append(info.getAsk() + ",");
                } else {
                    cask.append("null,");
                }
                if (info.getChange() != null) {
                    cchange.append(info.getChange() + ",");
                } else {
                    cchange.append("null,");
                }
                if (info.getPercentChange() != null) {
                    cchangePercent.append(info.getPercentChange() + ",");
                } else {
                    cchangePercent.append("null,");
                }
                if (info.getQuantityLast() != null) {
                    cqtylast.append(info.getQuantityLast() + ",");
                } else {
                    cqtylast.append("null,");
                }
                if (info.getVolume() != null) {
                    csharesTr.append(info.getVolume() + ",");
                } else {
                    csharesTr.append("null,");
                }
                if (info.getChange2CallPrice() != null) {
                    cchgCP.append(info.getChange2CallPrice() + ",");
                } else {
                    cchgCP.append("null,");
                }
                if (info.getTurnover() != null) {
                    cturnover.append(info.getTurnover() + ",");
                } else {
                    cturnover.append("null,");
                }

                if (info.getMinLast() != null) {
                    cminLast.append(info.getMinLast() + ",");
                } else {
                    cminLast.append("null,");
                }

                if (info.getMaxLast() != null) {
                    cmaxLast.append(info.getMaxLast() + ",");
                } else {
                    cmaxLast.append("null,");
                }
            }
            if (ccode.length() > 0) {
                ccode = ccode.deleteCharAt(ccode.length() - 1);
            }
            if (corderNO.length() > 0) {
                corderNO = corderNO.deleteCharAt(corderNO.length() - 1);
            }
            if (cbid.length() > 0) {
                cbid = cbid.deleteCharAt(cbid.length() - 1);
            }
            if (cask.length() > 0) {
                cask = cask.deleteCharAt(cask.length() - 1);
            }
            if (cchange.length() > 0) {
                cchange = cchange.deleteCharAt(cchange.length() - 1);
            }
            if (cchangePercent.length() > 0) {
                cchangePercent = cchangePercent.deleteCharAt(cchangePercent.length() - 1);
            }
            if (cqtylast.length() > 0) {
                cqtylast = cqtylast.deleteCharAt(cqtylast.length() - 1);
            }
            if (csharesTr.length() > 0) {
                csharesTr = csharesTr.deleteCharAt(csharesTr.length() - 1);
            }
            if (cchgCP.length() > 0) {
                cchgCP = cchgCP.deleteCharAt(cchgCP.length() - 1);
            }
            if (cturnover.length() > 0) {
                cturnover = cturnover.deleteCharAt(cturnover.length() - 1);
            }
            if (cminLast.length() > 0) {
                cminLast = cminLast.deleteCharAt(cminLast.length() - 1);
            }
            if (cmaxLast.length() > 0) {
                cmaxLast = cmaxLast.deleteCharAt(cmaxLast.length() - 1);
            }

            map.put("ccode", ccode.toString());
            map.put("corderNO", corderNO.toString());
            map.put("cbid", cbid.toString());
            map.put("cask", cask.toString());
            map.put("cchange", cchange.toString());
            map.put("cchangePercent", cchangePercent.toString());
            map.put("cqtylast", cqtylast.toString());
            map.put("csharesTr", csharesTr.toString());
            map.put("cchgCP", cchgCP.toString());
            map.put("cturnover", cturnover.toString());
            map.put("cminlast", cminLast.toString());
            map.put("cmaxlast", cmaxLast.toString());
            String result = getUrl(url.toString(), token, map);
            if (result != null && result.equalsIgnoreCase("true")) {
                return true;
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    private static String getUrl(String urls, String token) throws IOException {
        StringBuilder result = new StringBuilder();
        URL url2 = new URL(urls + "&token=" + token);
        URLConnection conn2 = url2.openConnection();
        byte[] buf2 = new byte[10240];
        InputStream is2 = conn2.getInputStream();
        int ret2 = 0;
        String temp = new String();
        while ((ret2 = is2.read(buf2)) > 0) {
            String tempBuf = new String(buf2, "UTF-8");
            temp = temp + tempBuf.substring(0, ret2);
            buf2 = new byte[10240];
        }
        temp.trim();
        result.append(temp);
        is2.close();

        return result.toString();
    }

    private static String getUrl(String urls, String token, Map<Object, Object> postmap) throws IOException {
        StringBuilder result = new StringBuilder();
        URL url = new URL(urls + "&token=" + token);
        URLConnection conn2 = url.openConnection();

        conn2.setDoOutput(true);
        byte[] b = getmap(postmap).toString().getBytes();
        conn2.getOutputStream().write(b, 0, b.length);

        byte[] buf2 = new byte[10240];
        InputStream is2 = conn2.getInputStream();
        int ret2 = 0;
        String temp = new String();
        while ((ret2 = is2.read(buf2)) > 0) {
            String tempBuf = new String(buf2, "UTF-8");
            temp = temp + tempBuf.substring(0, ret2);
            buf2 = new byte[10240];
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
            params.append(URLEncoder.encode(entry.getValue().toString(), "UTF-8"));
            params.append("&");
        }
        if (params.length() > 0) {
            params = params.deleteCharAt(params.length() - 1);
        }
        return params.toString();
    }

}
