package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.event.HyperlinkEvent;
import javax.swing.event.HyperlinkListener;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.IEInfoStruct;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.WebFunctionView;
import com.etnet.ui.componets.IQTextPane;
import com.etnet.ui.translog.Util;

public class StockSelectionPanel extends IQPanel {

    private static final long serialVersionUID = 1L;
    private IQTextPane textPane;
    private String lang;
    private String code = "1";
    private int initCodeCount = 1;
    private int initLangCount = 1;
    private int initThemeCount = 1;
    private int currentColor;
    private String tableURL = null;
    IEInfoStruct struct;

    public StockSelectionPanel(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setFont();
    }

    private void createGUI() {
        this
                .setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL },
                        { TableLayoutConstants.FILL } }));
        textPane = new IQTextPane();
        textPane.addHyperlinkListener(new IQHyperlinkListener());

        textPane.addPropertyChangeListener(new IQPropertyChangeListener());
        textPane.setEditable(false);
        this.add(textPane, "0,0");
        struct = StaticDataController.getIEInfoStruct(StaticConst.URL_AD_TABLE);
    }

    class IQPropertyChangeListener implements PropertyChangeListener {

        public void propertyChange(PropertyChangeEvent evt) {
            String property = evt.getPropertyName();
            if (property.equals("page")) {
                textPane.setCssFont();
            }
        }
    }

    class IQHyperlinkListener implements HyperlinkListener {

        public void hyperlinkUpdate(HyperlinkEvent e) {
            if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED) {
                String hrefContent = e.getDescription().trim();
                String clickCode = Util.codeTrim(new String(hrefContent).trim());
                if (Util.validateCode(clickCode)) {
                    IQController.getInstance().userPressedMenuitem(
                                                                   IQClient.SINGLE_QUOTE_ID,
                                                                   IQController.putCode(IQClient.SINGLE_QUOTE_ID,
                                                                                        clickCode));
                } else if (hrefContent.equals("reloadWeb")) {
                    createSetPageThread(code);
                } else {
                    try {
                        WebFunctionView.openBrowserWindow(IQClient.getInstance(), clickCode, "common", 823, 580);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }

            }
        }

    }

    public void setFont() {
        Font nameFont = ResManager.getFont("AdBaseFont");
        textPane.setBaseFont(nameFont);
        textPane.setFont(nameFont);
    }

    public synchronized String readHTMLFromServer(final URL netUrl) {
        String strRecieveLine = "";
        String strRecieveTotal = "";
        InputStream in = null;
        InputStreamReader isr = null;
        if (netUrl == null) {
            return "";
        }
        try {
            in = netUrl.openStream();
            isr = new InputStreamReader(in, "UTF-8");
            BufferedReader buf = new BufferedReader(isr);
            while ((strRecieveLine = buf.readLine()) != null) {
                strRecieveTotal = strRecieveTotal + strRecieveLine;
                if (strRecieveLine.toLowerCase().contains("</title>"))
                    break;
            }
            in.close();
        } catch (IOException e) {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
            }
            System.err.println("Fail to open AD Table's URL.");
            setADErroPage();
        }
        return strRecieveTotal;
    }

    public String getTitleFromHTML(String url) {
        Pattern p = null;
        Matcher m = null;
        String regexa = "<title>[a-zA-Z0-9_. \u4e00-\u9fa5]+</title>";
        p = Pattern.compile(regexa);
        URL netURL = null;
        try {
            netURL = new URL(url);
        } catch (MalformedURLException e) {
            setADErroPage();
            System.err.println("AD Table's url is Malformed error.");
        }
        m = p.matcher(readHTMLFromServer(netURL));
        if (m.find()) {
            String str = m.group();
            String resultStr = str.substring(7, str.length() - 8);
            return resultStr;
        } else {
            return "";
        }
    }

    public void setText() {
        // 0:eng 1 c 2:tc
        if (struct != null) {
            if (ResManager.getLanguage() == ResManager.ENG) {
                tableURL = struct.getEn_Url();
                lang = "eng";
            } else if (ResManager.getLanguage() == ResManager.SC) {
                tableURL = struct.getSc_Url();
                lang = "sc";
            } else {
                tableURL = struct.getTc_Url();
                lang = "tc";
            }
            if (tableURL == null || tableURL.equals("")) {
                tableURL = Parameters.adTableUrl + "?lang=" + lang;
            }
        } else {
            if (ResManager.getLanguage() == ResManager.ENG) {
                lang = "eng";
            } else if (ResManager.getLanguage() == ResManager.SC) {
                lang = "sc";
            } else {
                lang = "tc";
            }
            tableURL = Parameters.adTableUrl + "?lang=" + lang;
        }
        if (initLangCount > 1) {// try to avoid to init more than 1 time
            textPane.setText(null);
            createChangeLangugeThread();
        } else {
            initLangCount++;
        }
    }

    public void setColor() {
        if (initThemeCount > 2) {// try to avoid to init more than 1 time
            if (currentColor != ResManager.getColor()) {
                createSetPageThread(this.code);
            }
            currentColor = ResManager.getColor();
        } else {
            initThemeCount++;
        }
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        textPane.setBackground(valueBGColor);
    }

    @Override
    public void clearData() {

    }

    public void changeSecCode(String newCode) {
        if (initCodeCount > 1) {// try to avoid load it more than 1 time
            String code = StaticDataController.getUnderlyingCode(newCode);
            if (code != null) {
                if (!code.trim().equals(this.code)) {
                    this.code = code;
                    createSetPageThread(this.code);
                }
            } else {
                if (!this.code.equals(newCode)) {
                    this.code = newCode.trim();
                    createSetPageThread(this.code);
                }
            }
        } else {
            initCodeCount++;
        }
    }

    public void createSetPageThread(final String postCode) {
        new Thread(new Runnable() {
            public void run() {
                setPage(postCode);
            }
        }).start();
    }

    public void createChangeLangugeThread() {
        new Thread(new Runnable() {
            public void run() {
                String url = tableURL + "&code=" + code + "&color=" + ResManager.getColor();
                String titleStr = "";
                if (MiddlePanel.stockSelecTxt[ResManager.getLanguage()].equals("")) {
                    titleStr = getTitleFromHTML(url).trim();
                    if (titleStr != null && !titleStr.equals("")) {
                        MiddlePanel.stockSelecTxt[ResManager.getLanguage()] = titleStr;
                    } else {
                        MiddlePanel.stockSelecTxt[ResManager.getLanguage()] = ResManager
                                .getText("SingleQuoteScreen.smallTabbedPane.JPTopPicks", ResManager.getLanguage());
                    }
                }
                createSetPageThread(code);

            }
        }).start();
    }

    public synchronized void setPage(String postCode) {
        if (!this.code.equals(postCode)) {
            return;
        }
        try {
            URL locBlankUrl = this.getClass().getClassLoader().getResource("resource/advertisement/Adv_Blank.html");
            textPane.setPage(locBlankUrl);
            String url = tableURL + "&code=" + code + "&color=" + ResManager.getColor();
            textPane.setPage(url);
        } catch (IOException e1) {
            setADErroPage();
        }

    }

    public void setADErroPage() {
        String warrTxt = ResManager.getText("MidPanel.WarrTxt");
        String cbbcTxt = ResManager.getText("MidPanel.CbbcTxt");
        String warrPriceTxt = ResManager.getText("MidPanel.WarrPriceTxt");
        String cbbcPriceTxt = ResManager.getText("MidPanel.CbbcPriceTxt");
        String userTxt = ResManager.getText("MidPanel.UserTxt");
        String disclimerTxt = ResManager.getText("MidPanel.DisclimerTxt");
        Color txtColor = ResManager.getColor("AdErrorText");
        String txtColorStr = RGBToHexadecimal(txtColor.getRed(), txtColor.getGreen(), txtColor.getBlue());
        URL url = this.getClass().getClassLoader().getResource("resource/advertisement/Adv_Error_Template.html");
        String htmlModel = readHTMLFromServer(url);
        htmlModel = htmlModel.replaceAll("warrTxt", warrTxt);
        htmlModel = htmlModel.replaceAll("cbbcTxt", cbbcTxt);
        htmlModel = htmlModel.replaceAll("warrPriceTxt", warrPriceTxt);
        htmlModel = htmlModel.replaceAll("cbbcPriceTxt", cbbcPriceTxt);
        htmlModel = htmlModel.replaceAll("userTxt", userTxt);
        htmlModel = htmlModel.replaceAll("disclimerTxt", disclimerTxt);
        htmlModel = htmlModel.replaceAll("txtColor", txtColorStr);
        textPane.setCssFont(ResManager.getFont("AdBaseFont"));
        textPane.setText(htmlModel);
    }

    public String RGBToHexadecimal(int red, int green, int blue) {
        String r, g, b;
        r = Integer.toHexString(red).toUpperCase();
        g = Integer.toHexString(green).toUpperCase();
        b = Integer.toHexString(blue).toUpperCase();
        r = r.length() == 1 ? "0" + r : r;
        g = g.length() == 1 ? "0" + g : g;
        b = b.length() == 1 ? "0" + b : b;
        return "#" + r + g + b;
    }
}
