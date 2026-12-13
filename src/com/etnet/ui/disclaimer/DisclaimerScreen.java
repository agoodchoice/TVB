package com.etnet.ui.disclaimer;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.util.Vector;

import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTextArea;
import com.etnet.ui.translog.Util;
import com.etnet.utilities.Disclaimers;
import com.etnet.xml.Encoding;
import com.etnet.xml.datastruct.DisclaimerObj;

/**
 * Title: Internet Quotation (IQ) Description: IQ is an applet that run on IE browser.<BR>
 * The applet show data of stock quote and other finanical information.<BR>
 * This file is only source files for the client.<BR>
 * Copyright: Copyright (c) 2003<BR>
 * Company: ETNet Network Limited<BR>
 * 
 * @author System Team
 * @since Jan 2003
 */
public class DisclaimerScreen extends Screen {
    JPanel topPanel = new JPanel();
    JPanel contentPanel = new JPanel();
    // JLabel jlTitle = new JLabel("Disclaimer");
    IQLabel jlTitle = new IQLabel("Disclaimer");

    // JLabel jlStrip1 = new JLabel("");
    IQLabel jlStrip1 = new IQLabel("");
    // JLabel[] j1CompTitle = new JLabel[2];
    IQLabel[] j1CompTitle = new IQLabel[2];
    // JTextArea[] jtaText = new JTextArea[2];
    IQTextArea[] jtaText = new IQTextArea[2];

    private static DisclaimerScreen singletonInstance = null;

    private DisclaimerScreen(Integer ID) {
        super(ID);

        try {
            jbInit();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void update(DataStruct dataStruct) {
    }

    public static DisclaimerScreen createInstance(Integer ID) {
        if (singletonInstance == null) {
            singletonInstance = new DisclaimerScreen(ID);
        }

        return singletonInstance;
    }

    public static DisclaimerScreen getInstance() {
        return singletonInstance;
    }

    private void jbInit() throws Exception {
        double height = 593;
        double width = 890;
        double[][] size = { { TableLayout.FILL }, { 38 / height, 555 / height } };
        this.setLayout(new TableLayout(size));

        this.add(topPanel, "0,0");
        this.add(contentPanel, "0,1");

        {
            double topHeight = 38;
            double[][] topSize = { { 110 / width, 557 / width, 223 / width }, { 8 / topHeight, 30 / topHeight } };
            topPanel.setLayout(new TableLayout(topSize));
            topPanel.setBorder(Util.createTitleBarBorder());

            topPanel.add(jlTitle, "0,1");
            jlTitle.setHorizontalAlignment(SwingConstants.CENTER);
            jlTitle.setBounds(5, 2, 200, 21);
        }
        // add(jlTitle);
        // add(jlStrip1);
        {
            j1CompTitle[0] = new IQLabel("");
            j1CompTitle[1] = new IQLabel("");

            jtaText[0] = new IQTextArea("");
            jtaText[1] = new IQTextArea("");

            width = 890;
            height = 555;
            double[][] contentSize = { { 15 / width, 867 / width },
                    { 8 / height, 20 / height, 80 / height, 8 / height, 20 / height, TableLayout.FILL } };

            contentPanel.setLayout(new TableLayout(contentSize));
            // contentPanel.setLayout(null);
            // contentPanel.setBorder(Util.createTitleBarBorder());
            contentPanel.add(j1CompTitle[0], "1, 1");
            contentPanel.add(jtaText[0], "1, 2");
            contentPanel.add(j1CompTitle[1], "1, 4");
            contentPanel.add(jtaText[1], "1, 5");

            // jlStrip1.setBounds(0, 0, 800, 25);
            jlStrip1.setBounds(0, 0, 800, 5);
            jlStrip1.setOpaque(true);

            j1CompTitle[0].setBounds(0, 30, 660, 20);

            // jtaText[0].setBounds(0, 50, 660, 120);
            jtaText[0].setBounds(0, 50, 860, 120);
            jtaText[0].setLineWrap(true);
            jtaText[0].setWrapStyleWord(true);
            jtaText[0].setEditable(false);

            j1CompTitle[1].setBounds(0, 170, 660, 20);

            // jtaText[1].setBounds(0, 190, 660, 150);
            jtaText[1].setBounds(0, 190, 860, 180);
            jtaText[1].setLineWrap(true);
            jtaText[1].setWrapStyleWord(true);
            jtaText[1].setEditable(false);

        }

        setColor();
        setFont();

    }

    public void setColor() {
        // Color setupBackgroundColor = IQColor.getColor("BackgroundColor", Color.yellow);
        Color setupBackgroundColor = ResManager.getColor("SetupScreen.SetupBG");

        setBackground(setupBackgroundColor);
        topPanel.setBackground(ResManager.getColor("SetupScreen.TitleBarBGColor"));
        contentPanel.setBackground(setupBackgroundColor);

        jtaText[0].setBackground(setupBackgroundColor);
        jtaText[1].setBackground(setupBackgroundColor);
        j1CompTitle[0].setBackground(setupBackgroundColor);
        j1CompTitle[1].setBackground(setupBackgroundColor);

        // Color titleBarColor = IQColor.getColor("TitleBarColor", Color.blue);
        // jlStrip1.setBackground(titleBarColor);
        // jlTitle.setForeground(Color.white);
        // Color titleBarColor = ResManager.getColor("SetupScreen.TitleTextColor");
        jlStrip1.setBackground(ResManager.getColor("SetupScreen.TitleBarBGColor"));
        jlTitle.setForeground(ResManager.getColor("SetupScreen.TitleTextColor"));

        super.setColor();
        repaint();
    }

    public void setFont() {
        // Font bigTitleFont = IQFont.getFont("BigTitleFont", new Font("Dialog", Font.BOLD, 16));
        Font bigTitleFont = ResManager.getFont("SetupScreen.titleTextFont");
        // Font titleFont = ResManager.getFont("TranslogScreen.TapTitle");
        Font textFont = ResManager.getFont("SetupScreen.textFont");
        jlTitle.setBaseFont(bigTitleFont);

        j1CompTitle[0].setBaseFont(textFont);
        j1CompTitle[1].setBaseFont(textFont);

        jtaText[0].setBaseFont(textFont);
        jtaText[1].setBaseFont(textFont);

        changeEncoding(getLangEncoding());

    }

    public void windowDeIconified() {
        // this.setFocus();
    }

    public void active(String stockCode) {
    }

    public void init() {
    }

    public void inactive() {
        // nothing do
    }

    Encoding oriEncoding = null;

    protected void changeEncoding(Encoding newEncoding) {
        if (oriEncoding == null || !newEncoding.equals(oriEncoding)) {
            Vector dis = Disclaimers.getDisclaimers();
            String titleText = ResManager.getText("DisclaimerScreen.disclaimerTitle");
            jlTitle.setText(titleText);
            if (newEncoding.equals(Encoding.ENGLISH)) {
                if (dis != null) {
                    for (int i = 0; i < dis.size() && i < 2; i++) {
                        DisclaimerObj objDis = (DisclaimerObj) dis.get(i);
                        j1CompTitle[i].setText(objDis.engTitle);
                        jtaText[i].setText(objDis.engDisclaimer);
                    }
                }
            } else if (newEncoding.equals(Encoding.TRADITIONAL_CHINESE)) {
                if (dis != null) {
                    for (int i = 0; i < dis.size() && i < 2; i++) {
                        DisclaimerObj objDis = (DisclaimerObj) dis.get(i);
                        j1CompTitle[i].setText(objDis.tchiTitle);
                        jtaText[i].setText(objDis.tchiDisclaimer);
                    }
                }
            } else {
                if (dis != null) {
                    for (int i = 0; i < dis.size() && i < 2; i++) {
                        DisclaimerObj objDis = (DisclaimerObj) dis.get(i);
                        j1CompTitle[i].setText(objDis.schiTitle);
                        jtaText[i].setText(objDis.schiDisclaimer);
                    }
                }
            }
            this.oriEncoding = newEncoding;
        }
    }

    public boolean isUseContentArea() {
        return true;
    }

    public Encoding getLangEncoding() {
        Encoding rtn = null;
        switch (ResManager.getLanguage()) {
        case ResManager.TC:
            rtn = Encoding.TRADITIONAL_CHINESE;
            break;
        case ResManager.SC:
            rtn = Encoding.SIMPLIFIED_CHINESE;
            break;
        case ResManager.ENG:
            rtn = Encoding.ENGLISH;
            break;
        }
        return rtn;
    }

    public void destory() {
        singletonInstance = null;

        jlTitle.removeAll();
        jlTitle = null;

        jlStrip1.removeAll();
        jlStrip1 = null;

        j1CompTitle = null;
        jtaText = null;
    }
};
