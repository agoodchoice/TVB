package com.etnet.ui.setup;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;

import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.HandCursorMouseListener;
import com.etnet.ui.componets.DottedLineBorder;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.ImageLabel;
import com.etnet.ui.componets.RoundBorder;
import com.etnet.ui.cookie.CookieManager;
import com.etnet.ui.jsUtil.JSHandler;
import com.etnet.ui.setup.childPanel.ColorThemeImagePanel;
import com.etnet.ui.translog.Util;

public class GeneralSetupPanel extends InnerPanel {
    public GeneralSetupPanel() {
        setColor();
        setFont();
        setText();
        createGUI();
        dataInit();
    }

    JPanel commonsetPanel = new JPanel();
    IQLabel commonsetText = new IQLabel();
    IQLabel versionLabelText = new IQLabel();

    JPanel colorSetPanel = new JPanel();
    IQLabel colorSetTextLabel = new IQLabel();

    // IQLabel contrastPanel = new IQLabel();
    // IQLabel lightSoftPanel = new IQLabel();
    // IQLabel blackSilverPanel = new IQLabel();
    ColorThemeImagePanel contrastPanel = new ColorThemeImagePanel();
    ColorThemeImagePanel lightSoftPanel = new ColorThemeImagePanel();
    ColorThemeImagePanel blackSilverPanel = new ColorThemeImagePanel();

    ImageLabel divLabelColorStyle = new ImageLabel();

    JPanel languageSetPanel = new JPanel();
    IQLabel languageSetTextLabel = new IQLabel();
    IQLabel traChiLinkLabel = new IQLabel();
    IQLabel simChiLinkLabel = new IQLabel();
    IQLabel enLinkLabel = new IQLabel();
    ImageLabel divLabelLanguage = new ImageLabel();

    JPanel arrowSetPanel = new JPanel();
    IQLabel arrowSetTextLabel = new IQLabel();
    JPanel updownLabelA = new JPanel();
    JPanel updownLabelB = new JPanel();
    ImageLabel divLabelUpDown = new ImageLabel();

    JPanel updateSetPanel = new JPanel();
    IQLabel updateSetTextLabel = new IQLabel();
    IQLabel onLabel = new IQLabel();
    IQLabel offLabel = new IQLabel();
    // IQRadioButton allowUpdateRdBtn = new IQRadioButton();
    // IQRadioButton disAllowUpdateRdBtn = new IQRadioButton();
    // ButtonGroup updateSetGroup = new ButtonGroup();
    ImageLabel divLabelUpdate = new ImageLabel();

    JPanel limitAlarmSetPanel = new JPanel();
    IQLabel limitAlarmTextLabel = new IQLabel();
    IQLabel insideLabel = new IQLabel();
    IQLabel outsideLabel = new IQLabel();
    ImageLabel divLabelLimitAlarm = new ImageLabel();

    ImageLabel upImageA = new ImageLabel();
    IQLabel upLabelA = new IQLabel();
    ImageLabel downImageA = new ImageLabel();
    IQLabel downLabelA = new IQLabel();

    ImageLabel upImageB = new ImageLabel();
    IQLabel upLabelB = new IQLabel();
    ImageLabel downImageB = new ImageLabel();
    IQLabel downLabelB = new IQLabel();

    JPanel resolutionSetPanel = new JPanel();
    IQLabel resolutionSetTextLabel = new IQLabel();
    IQLabel px1024768Label = new IQLabel();
    IQLabel px800600Label = new IQLabel();

    JPanel backPanel = new JPanel();
    IQButton backButton = new IQButton();
    IQLabel versionLabel = new IQLabel();
    Font versionFont = new Font("Arial", Font.PLAIN, 16);

    private ImageIcon colorStyle1Icon = ResManager.getIcon(StaticConst.ICON_SETUP_THEME1);
    private ImageIcon colorStyle2Icon = ResManager.getIcon(StaticConst.ICON_SETUP_THEME2);
    private ImageIcon colorStyle3Icon = ResManager.getIcon(StaticConst.ICON_SETUP_THEME3);

    public void createGUI() {
        double width = 890;
        // double height = 555;
        double height = 594;
        double[][] size = { { 23 / width, 867 / width },// 14,16,24
                // { 13 / height, 25 / height, 172 / height, 90 / height, 90 / height, 90 / height, 65 / height,
                // 34 / height, TableLayout.FILL } };
                { 13 / height, 25 / height, 172 / height, 73 / height, 73 / height, 73 / height, 73 / height,
                        52 / height, 32 / height, 8 / height } };
        this.setLayout(new TableLayout(size));
        this.add(commonsetPanel, "1,1");
        this.add(colorSetPanel, "1,2");
        this.add(languageSetPanel, "1,3");
        this.add(arrowSetPanel, "1,4");
        this.add(updateSetPanel, "1,5");
        this.add(limitAlarmSetPanel, "1,6");
        this.add(resolutionSetPanel, "1,7");
        this.add(backPanel, "1,8");

        double panelWidth = 867;
        {
            // double panelHeight = 110;
            double panelHeight = 172;
            double[][] panelSize = {
                    // { 6 / panelWidth, 210 / panelWidth, 87 / panelWidth, 20 /
                    // panelWidth, 89 / panelWidth,
                    { 6 / panelWidth, 130 / panelWidth, 210 / panelWidth, 1 / panelWidth, 205 / panelWidth,
                            1 / panelWidth, 210 / panelWidth, TableLayout.FILL },
                    { 7 / panelHeight, 146 / panelHeight, 15 / panelHeight, 5 / panelHeight } };
            colorSetPanel.setLayout(new TableLayout(panelSize));
            colorSetPanel.setOpaque(false);
            colorSetPanel.add(colorSetTextLabel, "1,1");
            colorSetPanel.add(contrastPanel, "2,1");
            colorSetPanel.add(lightSoftPanel, "4,1");
            colorSetPanel.add(blackSilverPanel, "6,1");
            colorSetPanel.add(divLabelColorStyle, "0,3,7,3");

            contrastPanel.setOpaque(true);
            lightSoftPanel.setOpaque(true);
            blackSilverPanel.setOpaque(true);

            contrastPanel.setImageIcon(colorStyle1Icon);
            lightSoftPanel.setImageIcon(colorStyle2Icon);
            blackSilverPanel.setImageIcon(colorStyle3Icon);

            colorSetTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
            contrastPanel.setColor(true);

            contrastPanel.addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changeColorState(0);
                    // contrastPanel.setColor(true);
                    // lightSoftPanel.setColor(false);
                    // blackSilverPanel.setColor(false);
                }
            });
            lightSoftPanel.addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changeColorState(1);
                    // lightSoftPanel.setColor(true);
                    // contrastPanel.setColor(false);
                    // blackSilverPanel.setColor(false);
                }
            });
            blackSilverPanel.addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changeColorState(2);
                    // blackSilverPanel.setColor(true);
                    // lightSoftPanel.setColor(false);
                    // contrastPanel.setColor(false);
                }
            });
        }

        {
            double panelHeight = 73; // 110 //90
            double[][] panelSize = {
                    { 6 / panelWidth, 210 / panelWidth, 87 / panelWidth, 20 / panelWidth, 81 / panelWidth,
                            20 / panelWidth, 66 / panelWidth, TableLayout.FILL },
                    // { 30 / panelHeight, 50 / panelHeight, 25 / panelHeight, 5
                    // / panelHeight } };
                    // { 15 / panelHeight, 55 / panelHeight, 15 / panelHeight, 5 / panelHeight } };
                    { 8 / panelHeight, 52 / panelHeight, 8 / panelHeight, 5 / panelHeight } };
            languageSetPanel.setLayout(new TableLayout(panelSize));
            languageSetPanel.setOpaque(false);
            languageSetPanel.add(languageSetTextLabel, "1,1");
            languageSetPanel.add(traChiLinkLabel, "2,1");
            languageSetPanel.add(simChiLinkLabel, "4,1");
            languageSetPanel.add(enLinkLabel, "6,1");
            languageSetPanel.add(divLabelLanguage, "0,3,7,3");

            traChiLinkLabel.setOpaque(true);
            simChiLinkLabel.setOpaque(true);
            enLinkLabel.setOpaque(true);

            languageSetTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
            traChiLinkLabel.setHorizontalAlignment(SwingConstants.CENTER);
            simChiLinkLabel.setHorizontalAlignment(SwingConstants.CENTER);
            enLinkLabel.setHorizontalAlignment(SwingConstants.CENTER);

            traChiLinkLabel.addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changeLanguageState(ResManager.TC);
                }
            });
            simChiLinkLabel.addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changeLanguageState(ResManager.SC);
                }
            });
            enLinkLabel.addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changeLanguageState(ResManager.ENG);
                }
            });
        }

        {
            double panelHeight = 73; // 90
            double[][] panelSize = {
                    { 6 / panelWidth, 210 / panelWidth, 168 / panelWidth, 40 / panelWidth, 168 / panelWidth,
                            TableLayout.FILL },
                    // { 30 / panelHeight, 50 / panelHeight, 25 / panelHeight, 5
                    // / panelHeight } };
                    // { 25 / panelHeight, 55 / panelHeight, 15 / panelHeight, 5
                    // / panelHeight } };
                    // { 15 / panelHeight, 55 / panelHeight, 15 / panelHeight, 5 / panelHeight } };
                    { 8 / panelHeight, 52 / panelHeight, 8 / panelHeight, 5 / panelHeight } };

            arrowSetPanel.setLayout(new TableLayout(panelSize));
            arrowSetPanel.setOpaque(false);

            arrowSetPanel.add(arrowSetTextLabel, "1,1");
            arrowSetPanel.add(updownLabelA, "2,1");
            arrowSetPanel.add(updownLabelB, "4,1");
            arrowSetPanel.add(divLabelUpDown, "0,3,5,3");

            arrowSetTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
            {
                double upDownPanelWidth = 132;
                double[][] upDownPanelSize = {
                        { 16 / upDownPanelWidth, 20 / upDownPanelWidth, 30 / upDownPanelWidth, 20 / upDownPanelWidth,
                                46 / upDownPanelWidth }, { 0.3, 0.4, 0.3 } };
                updownLabelA.setLayout(new TableLayout(upDownPanelSize));
                updownLabelA.add(upImageA, "1,1");
                updownLabelA.add(upLabelA, "2,1");
                updownLabelA.add(downImageA, "3,1");
                updownLabelA.add(downLabelA, "4,1");
                upLabelA.setHorizontalAlignment(SwingConstants.CENTER);
                downLabelA.setHorizontalAlignment(SwingConstants.CENTER);

                updownLabelB.setLayout(new TableLayout(upDownPanelSize));
                updownLabelB.add(upImageB, "1,1");
                updownLabelB.add(upLabelB, "2,1");
                updownLabelB.add(downImageB, "3,1");
                updownLabelB.add(downLabelB, "4,1");
                upLabelB.setHorizontalAlignment(SwingConstants.CENTER);
                downLabelB.setHorizontalAlignment(SwingConstants.CENTER);
            }

            updownLabelA.addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changeArrowState(0);
                }
            });
            updownLabelB.addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changeArrowState(1);
                }
            });
        }

        {
            double panelHeight = 73; // 100
            double[][] panelSize = {
                    { 6 / panelWidth, 210 / panelWidth, 168 / panelWidth, 40 / panelWidth, 168 / panelWidth,
                            TableLayout.FILL },
                    // { 30 / panelHeight, 50 / panelHeight, 25 / panelHeight, 5
                    // / panelHeight } };
                    // { 25 / panelHeight, 50 / panelHeight, 20 / panelHeight, 5
                    // / panelHeight } };
                    // { 15 / panelHeight, 55 / panelHeight, 15 / panelHeight, 5 / panelHeight } };
                    { 8 / panelHeight, 52 / panelHeight, 8 / panelHeight, 5 / panelHeight } };
            updateSetPanel.setLayout(new TableLayout(panelSize));
            updateSetPanel.setOpaque(false);

            updateSetPanel.add(updateSetTextLabel, "1,1");
            updateSetPanel.add(onLabel, "2,1");
            updateSetPanel.add(offLabel, "4,1");
            updateSetPanel.add(divLabelUpdate, "0,3,5,3");

            updateSetTextLabel.setHorizontalAlignment(SwingConstants.LEFT);

            // allowUpdateRdBtn.setSelected(true);
            // allowUpdateRdBtn.setOpaque(false);
            // disAllowUpdateRdBtn.setOpaque(false);
            // updateSetGroup.add(allowUpdateRdBtn);
            // updateSetGroup.add(disAllowUpdateRdBtn);

            onLabel.setOpaque(true);
            offLabel.setOpaque(true);

            onLabel.setHorizontalAlignment(SwingConstants.CENTER);
            offLabel.setHorizontalAlignment(SwingConstants.CENTER);

            onLabel.addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changeUpdateInd(0);
                }
            });

            offLabel.addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changeUpdateInd(1);
                }
            });

        }

        {
            double panelHeight = 73; // 100
            double[][] panelSize = {
            // { 6 / panelWidth, 210 / panelWidth, 132 / panelWidth, 40 / panelWidth, 132 / panelWidth,
                    // TableLayout.FILL },
                    { 6 / panelWidth, 210 / panelWidth, 168 / panelWidth, 40 / panelWidth, 168 / panelWidth,
                            TableLayout.FILL },
                    // { 30 / panelHeight, 50 / panelHeight, 25 / panelHeight, 5
                    // / panelHeight } };
                    // { 25 / panelHeight, 50 / panelHeight, 20 / panelHeight, 5
                    // / panelHeight } };
                    // { 15 / panelHeight, 55 / panelHeight, 15 / panelHeight, 5 / panelHeight } };
                    { 8 / panelHeight, 52 / panelHeight, 8 / panelHeight, 5 / panelHeight } };
            limitAlarmSetPanel.setLayout(new TableLayout(panelSize));
            limitAlarmSetPanel.setOpaque(false);

            limitAlarmSetPanel.add(limitAlarmTextLabel, "1,1");
            limitAlarmSetPanel.add(insideLabel, "2,1");
            limitAlarmSetPanel.add(outsideLabel, "4,1");
            limitAlarmSetPanel.add(divLabelLimitAlarm, "0,3,5,3");

            limitAlarmTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
            insideLabel.setOpaque(true);
            outsideLabel.setOpaque(true);

            insideLabel.setHorizontalAlignment(SwingConstants.CENTER);
            outsideLabel.setHorizontalAlignment(SwingConstants.CENTER);

            insideLabel.addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changeLimitAlarmState(0);
                }
            });

            outsideLabel.addMouseListener(new HandCursorMouseListener() {
                public void mouseClicked(MouseEvent e) {
                    changeLimitAlarmState(1);
                }
            });

        }

        {
            double panelHeight = 60;
            double[][] panelSize = {
                    { 6 / panelWidth, 210 / panelWidth, 127 / panelWidth, 40 / panelWidth, 127 / panelWidth,
                    // TableLayout.FILL }, { 15 / panelHeight, 60 /
                            // panelHeight, 15 / panelHeight } };
                            TableLayout.FILL }, { 5 / panelHeight, 50 / panelHeight, 5 / panelHeight } };
            resolutionSetPanel.setLayout(new TableLayout(panelSize));
            resolutionSetPanel.setOpaque(false);
            resolutionSetPanel.add(resolutionSetTextLabel, "1,1");
            resolutionSetPanel.add(px1024768Label, "2,1");
            resolutionSetPanel.add(px800600Label, "4,1");

            resolutionSetTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
            px1024768Label.setHorizontalAlignment(SwingConstants.CENTER);
            px800600Label.setHorizontalAlignment(SwingConstants.CENTER);

            px1024768Label.setOpaque(true);
            px800600Label.setOpaque(true);

            px1024768Label.addMouseListener(new HandCursorMouseListener() {
                public void mousePressed(MouseEvent e) {
                    px1024768Label.setBackground(highLightColor);
                    px1024768Label.setForeground(askColor);
                }

                public void mouseReleased(MouseEvent e) {
                    px1024768Label.setBackground(bgColor);
                    px1024768Label.setForeground(bidColor);
                    changeResolutionState(0);
                }
            });
            px800600Label.addMouseListener(new HandCursorMouseListener() {
                public void mousePressed(MouseEvent e) {
                    px800600Label.setBackground(highLightColor);
                    px800600Label.setForeground(askColor);
                }

                public void mouseReleased(MouseEvent e) {
                    px800600Label.setBackground(bgColor);
                    px800600Label.setForeground(bidColor);
                    changeResolutionState(1);
                }
            });
        }

        {
            double[][] panelSize = { { 679 / panelWidth, 78 / panelWidth, 110 / panelWidth }, { TableLayout.FILL } };
            backPanel.setLayout(new TableLayout(panelSize));
            backPanel.setOpaque(false);
            backPanel.add(backButton, "1,0");
            backButton.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    IQController.getInstance().backToPrevMenuitem();
                }
            });
        }

        {
            double[][] panelSize = { { 675 / panelWidth, 77 / panelWidth, 115 / panelWidth }, { TableLayout.FILL } };
            commonsetPanel.setLayout(new TableLayout(panelSize));
            commonsetPanel.setOpaque(false);
            commonsetPanel.add(commonsetText, "0,0");
            commonsetPanel.add(versionLabelText, "2,0");
        }

    }

    public void dataInit() {
        /* read cookie */
        int colorState = -1;
        int langState = -1;
        int arrowState = -1;
        int updIndState = -1;
        int alarmState = -1;
        {
            if (IQClient.defColorSchema != null) {
                if (IQClient.defColorSchema.equals("0")) {
                    colorState = 0;
                } else if (IQClient.defColorSchema.equals("1")) {
                    colorState = 1;
                } else if (IQClient.defColorSchema.equals("2")) {
                    colorState = 2;
                }
            }
            if (IQClient.swap != null) {
                if (IQClient.swap.equals("0")) {
                    arrowState = 0;
                } else if (IQClient.swap.equals("1")) {
                    arrowState = 1;
                }
            }

        }
        try {
            colorState = Integer.parseInt(CookieManager.getValue(StaticConst.COOKIE_SETUP_THEME));
        } catch (NumberFormatException e) {
        }
        try {
            String setUpLang = CookieManager.getValue(StaticConst.COOKIE_SETUP_LANG);
            if (setUpLang != null && !setUpLang.equals("")) {
                langState = Integer.parseInt(setUpLang);
            } else {
                IQClient iqClient = IQClient.getInstance();
                langState = iqClient.defLanguage;
            }
        } catch (NumberFormatException e) {
            langState = -1;
        }
        try {
            arrowState = Integer.parseInt(CookieManager.getValue(StaticConst.COOKIE_SETUP_ARROW));
        } catch (NumberFormatException e) {
        }
        try {
            String setUptInd = CookieManager.getValue(StaticConst.COOKIE_UPDATE_IND);
            if (setUptInd != null && !setUptInd.equals("")) {
                updIndState = Integer.parseInt(setUptInd);
            } else {
                IQClient iqClient = IQClient.getInstance();
                updIndState = iqClient.defUpdateInd;
            }
        } catch (NumberFormatException e) {
        }
        try {
            String alarmWay = CookieManager.getValue(StaticConst.COOKIE_LIMITALARM_WAY);
            if (alarmWay != null && !alarmWay.equals("")) {
                alarmState = Integer.parseInt(alarmWay);
            } else {
                IQClient iqClient = IQClient.getInstance();
                alarmState = iqClient.defAlarmWay;
            }
        } catch (NumberFormatException e) {
        }
        colorState = (colorState == -1) ? ResManager.STANDARD_COLOR_STYLE : colorState;
        changeColorState(colorState);
        langState = (langState == -1) ? ResManager.TC : langState;
        changeLanguageState(langState);
        if (AccessRightController.getInstance().isTVB_Mode()) {
            arrowState = (arrowState == -1) ? 1 : arrowState;
        } else {
            arrowState = (arrowState == -1) ? 0 : arrowState;
        }
        changeArrowState(arrowState);
        updIndState = (updIndState == -1) ? 0 : updIndState;
        changeUpdateInd(updIndState);
        alarmState = (alarmState == -1) ? 0 : alarmState;
        changeLimitAlarmState(alarmState);
    }

    public void changeColorState(int colorState) {
        int color = ResManager.STANDARD_COLOR_STYLE;
        if (colorState == 0) {
            color = ResManager.STANDARD_COLOR_STYLE;
        } else if (colorState == 1) {
            color = ResManager.SOFT_COLOR_STYLE;
        } else if (colorState == 2) {
            color = ResManager.DARK_COLOR_STYLE;
        }
        this.revalidate();
        this.repaint();

        IQClient.getInstance().getIqController().changeColor(color);
        setColorState(colorState);
        CookieManager.setValue(StaticConst.COOKIE_SETUP_THEME, Integer.toString(colorState));

        if (colorState == 0) {
            blackSilverPanel.setColor(false);
            lightSoftPanel.setColor(false);
            contrastPanel.setColor(true);
        } else if (colorState == 1) {
            blackSilverPanel.setColor(false);
            lightSoftPanel.setColor(true);
            contrastPanel.setColor(false);
        } else if (colorState == 2) {
            blackSilverPanel.setColor(true);
            lightSoftPanel.setColor(false);
            contrastPanel.setColor(false);
        }

    }

    public void changeLanguageState(int languageState) {
        int lang = ResManager.TC;
        if (languageState == ResManager.TC) {
            lang = ResManager.TC;
        } else if (languageState == ResManager.SC) {
            lang = ResManager.SC;
        } else if (languageState == ResManager.ENG) {
            lang = ResManager.ENG;
        }
        IQClient.getInstance().getIqController().changeLanguage(lang);
        setLanguageState(languageState);
        fireBrowserSaveLanguage(languageState);
        CookieManager.setValue(StaticConst.COOKIE_SETUP_LANG, Integer.toString(languageState));
    }

    public void fireBrowserSaveLanguage(int languageState) {
        try {
            JSHandler.callJSWithThrowException(IQClient.getInstance(), "changeJSLanguage", new String[] { Integer
                    .toString(languageState) });
        } catch (Exception e) {
            // for there are no changeJSLanguage JS 's user. display nothing.
        }
    }

    public void changeArrowState(int arrowState) {
        IQClient.getInstance().getIqController().swapUpDown(arrowState);
        setArrowState(arrowState);
        CookieManager.setValue(StaticConst.COOKIE_SETUP_ARROW, Integer.toString(arrowState));
    }

    public void changeUpdateInd(int updatIndStatus) {
        IQClient.getInstance().getIqController().swapUpdateInd(updatIndStatus);
        setUpdateIndState(updatIndStatus);
        CookieManager.setValue(StaticConst.COOKIE_UPDATE_IND, Integer.toString(updatIndStatus));
    }

    public void changeLimitAlarmState(int limitAlarmStatus) {
        IQClient.getInstance().getIqController().swapLimitAlarm_in_out(limitAlarmStatus);
        setLimitAlarmState(limitAlarmStatus);
        CookieManager.setValue(StaticConst.COOKIE_LIMITALARM_WAY, Integer.toString(limitAlarmStatus));
    }

    public void changeResolutionState(int resolutionState) {
        boolean isResult;
        if (resolutionState == 0) {
            isResult = JSHandler.callJS(IQClient.getInstance(), "setWinSize", new String[] { "1024", "768" });
            if (!isResult) {
                // why to write 990,690, the aim is to keep size with old .(window size not have 1024,768 in website)
                IQClient.getInstance().changeMainWindowSize(990, 690);
            }
        } else {
            isResult = JSHandler.callJS(IQClient.getInstance(), "setWinSize", new String[] { "800", "600" });
            if (!isResult) {
                IQClient.getInstance().changeMainWindowSize(800, 520);
            }
        }

        CookieManager.setValue(StaticConst.COOKIE_SETUP_RESOLUTION, Integer.toString(resolutionState));
    }

    int colorState;
    int languageState;
    int arrowState;
    int updateIndState;
    int limitAlarmState;

    JComponent[] colorLinks = { contrastPanel, lightSoftPanel, blackSilverPanel };
    JComponent[] languageLinks = { enLinkLabel, simChiLinkLabel, traChiLinkLabel };
    JComponent[] arrowLinks = { updownLabelA, updownLabelB };
    JComponent[] updateIndLinks = { onLabel, offLabel };
    JComponent[] limitAlarmLinks = { insideLabel, outsideLabel };
    JComponent[][] upDownTextLabels = { { upLabelA, downLabelA }, { upLabelB, downLabelB } };
    JComponent[] resolutionLinks = { px1024768Label, px800600Label };

    public void setColorState(int colorState) {
        colorLinks[this.colorState].setForeground(bidColor);
        colorLinks[this.colorState].setBackground(bgColor);
        colorLinks[colorState].setForeground(askColor);
        colorLinks[colorState].setBackground(highLightColor);
        this.colorState = colorState;
    }

    public void setLanguageState(int languageState) {
        languageLinks[this.languageState].setForeground(bidColor);
        languageLinks[this.languageState].setBackground(bgColor);
        languageLinks[languageState].setForeground(askColor);
        languageLinks[languageState].setBackground(highLightColor);
        this.languageState = languageState;
    }

    public void setArrowState(int arrowState) {
        for (JComponent comp : upDownTextLabels[this.arrowState]) {
            comp.setForeground(bidColor);
        }
        for (JComponent comp : upDownTextLabels[arrowState]) {
            comp.setForeground(askColor);
        }

        arrowLinks[this.arrowState].setForeground(bidColor);
        arrowLinks[this.arrowState].setBackground(bgColor);
        arrowLinks[arrowState].setForeground(askColor);
        arrowLinks[arrowState].setBackground(highLightColor);
        this.arrowState = arrowState;
    }

    public void setUpdateIndState(int updateIndState) {

        updateIndLinks[this.updateIndState].setForeground(bidColor);
        updateIndLinks[this.updateIndState].setBackground(bgColor);
        updateIndLinks[updateIndState].setForeground(askColor);
        updateIndLinks[updateIndState].setBackground(highLightColor);
        this.updateIndState = updateIndState;
    }

    public void setLimitAlarmState(int limitAlarmState) {

        limitAlarmLinks[this.limitAlarmState].setForeground(bidColor);
        limitAlarmLinks[this.limitAlarmState].setBackground(bgColor);
        limitAlarmLinks[limitAlarmState].setForeground(askColor);
        limitAlarmLinks[limitAlarmState].setBackground(highLightColor);
        this.limitAlarmState = limitAlarmState;
    }

    public void setResolutionState(int resolutionState) {
    }

    public static void main(String[] args) {
        Util.testPanel(new GeneralSetupPanel(), 890, 555);
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (this.isActive != isActive) {
            if (isActive) {
                setColorState(colorState);
                setLanguageState(languageState);
                setArrowState(arrowState);
                setUpdateIndState(updateIndState);
            }
        }
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        ;
    }

    Color bidColor;
    Color askColor;
    Border border;
    Color bgColor;
    Color highLightColor;

    RoundBorder roundBorder;

    public void setColor() {
        bgColor = ResManager.getColor("SetupScreen.SetupBG");
        // bgColor = ResManager.getColor("SetupScreen.TitleBarBGColor");

        Color textColor = ResManager.getColor("SetupScreen.TextColor");
        bidColor = ResManager.getColor("SetupScreen.UnselectedItemFgColor");
        askColor = ResManager.getColor("SetupScreen.SelectedItemFgColor");
        // highLightColor = ResManager.getColor("setup.highlightColor");
        // highLightColor = ResManager.getColor("SetupScreen.SelectionButton");
        highLightColor = ResManager.getColor("SetupScreen.SelectedTabsBGColor");

        this.setBackground(bgColor);

        Color borderColor = ResManager.getColor("SetupScreen.BorderColor");
        // border = BorderFactory.createLineBorder(borderColor);
        border = new DottedLineBorder(borderColor);

        commonsetText.setForeground(textColor);
        versionLabelText.setForeground(textColor);

        colorSetTextLabel.setForeground(textColor);
        contrastPanel.setForeground(bidColor);
        lightSoftPanel.setForeground(bidColor);
        blackSilverPanel.setForeground(bidColor);

        languageSetTextLabel.setForeground(textColor);
        traChiLinkLabel.setForeground(bidColor);
        simChiLinkLabel.setForeground(bidColor);
        enLinkLabel.setForeground(bidColor);

        arrowSetTextLabel.setForeground(textColor);
        updownLabelA.setForeground(bidColor);
        updownLabelB.setForeground(bidColor);

        for (JComponent[] comps : upDownTextLabels) {
            for (JComponent comp : comps) {
                comp.setForeground(bidColor);
            }
        }

        updateSetTextLabel.setForeground(textColor);
        onLabel.setForeground(bidColor);
        offLabel.setForeground(bidColor);

        limitAlarmTextLabel.setForeground(textColor);
        insideLabel.setForeground(bidColor);
        outsideLabel.setForeground(bidColor);

        resolutionSetTextLabel.setForeground(textColor);
        px1024768Label.setForeground(bidColor);
        px800600Label.setForeground(bidColor);

        versionLabel.setForeground(textColor);

        roundBorder = new RoundBorder();
        roundBorder.setColor(bgColor);

        contrastPanel.setBorder(roundBorder);
        lightSoftPanel.setBorder(roundBorder);
        blackSilverPanel.setBorder(roundBorder);

        traChiLinkLabel.setBorder(roundBorder);
        simChiLinkLabel.setBorder(roundBorder);
        enLinkLabel.setBorder(roundBorder);

        updownLabelA.setBorder(roundBorder);
        updownLabelB.setBorder(roundBorder);

        onLabel.setBorder(roundBorder);
        offLabel.setBorder(roundBorder);

        insideLabel.setBorder(roundBorder);
        outsideLabel.setBorder(roundBorder);

        px1024768Label.setBorder(roundBorder);
        px800600Label.setBorder(roundBorder);

        contrastPanel.setBackground(bgColor);
        lightSoftPanel.setBackground(bgColor);
        blackSilverPanel.setBackground(bgColor);
        traChiLinkLabel.setBackground(bgColor);
        simChiLinkLabel.setBackground(bgColor);
        enLinkLabel.setBackground(bgColor);
        updownLabelA.setBackground(bgColor);
        updownLabelB.setBackground(bgColor);
        onLabel.setBackground(bgColor);
        offLabel.setBackground(bgColor);
        insideLabel.setBackground(bgColor);
        outsideLabel.setBackground(bgColor);
        px1024768Label.setBackground(bgColor);
        px800600Label.setBackground(bgColor);
        backButton.setBackground(ResManager.getColor("SetupScreen.ButtonBgColor"));

        setColorState(colorState);
        setLanguageState(languageState);
        setArrowState(arrowState);
        setUpdateIndState(updateIndState);
        setLimitAlarmState(limitAlarmState);
        // setResolutionState(resolutionState);

        this.setIcon();
    }

    private void setIcon() {
        downImageA.setImage(ResManager.getIcon(StaticConst.ICON_ARROW_DOWN_GREEN_02));
        upImageA.setImage(ResManager.getIcon(StaticConst.ICON_ARROW_UP_RED_02));

        downImageB.setImage(ResManager.getIcon(StaticConst.ICON_ARROW_DOWN_RED_02));
        upImageB.setImage(ResManager.getIcon(StaticConst.ICON_ARROW_UP_GREEN_02));

        divLabelColorStyle.setImage(ResManager.getIcon(StaticConst.ICON_SETUP_BORDER));
        divLabelLanguage.setImage(ResManager.getIcon(StaticConst.ICON_SETUP_BORDER));
        divLabelUpDown.setImage(ResManager.getIcon(StaticConst.ICON_SETUP_BORDER));
        divLabelUpdate.setImage(ResManager.getIcon(StaticConst.ICON_SETUP_BORDER));
        divLabelLimitAlarm.setImage(ResManager.getIcon(StaticConst.ICON_SETUP_BORDER));

    }

    public void setFont() {
        Font titleFont = ResManager.getFont("SetupScreen.textFont");
        Font linkFont = ResManager.getFont("SetupScreen.textFont");
        Font textFont = ResManager.getFont("SetupScreen.textFont");

        commonsetText.setBaseFont(titleFont);
        versionLabelText.setBaseFont(titleFont);

        colorSetTextLabel.setBaseFont(textFont);
        contrastPanel.setFont(linkFont);
        lightSoftPanel.setFont(linkFont);
        blackSilverPanel.setFont(linkFont);

        contrastPanel.setFont();
        lightSoftPanel.setFont();
        blackSilverPanel.setFont();

        languageSetTextLabel.setBaseFont(textFont);
        traChiLinkLabel.setBaseFont(ResManager.getFont("SetupScreen.TraTextFont"));
        simChiLinkLabel.setBaseFont(ResManager.getFont("SetupScreen.ChiTextFont"));
        enLinkLabel.setBaseFont(ResManager.getFont("SetupScreen.EngTextFont"));

        arrowSetTextLabel.setBaseFont(textFont);

        upLabelA.setBaseFont(linkFont);
        downLabelA.setBaseFont(linkFont);
        upLabelB.setBaseFont(linkFont);
        downLabelB.setBaseFont(linkFont);

        updateSetTextLabel.setBaseFont(textFont);
        onLabel.setBaseFont(textFont);
        offLabel.setBaseFont(textFont);

        limitAlarmTextLabel.setBaseFont(textFont);
        insideLabel.setBaseFont(textFont);
        outsideLabel.setBaseFont(textFont);

        resolutionSetTextLabel.setBaseFont(textFont);

        px1024768Label.setBaseFont(linkFont);
        px800600Label.setBaseFont(linkFont);
        backButton.setBaseFont(textFont);
        versionLabel.setBaseFont(versionFont);

    }

    public void setText() {
        commonsetText.setText(ResManager.getText("SetupScreen.GeneralSetup"));
        versionLabelText.setText(ResManager.getText("SetupScreen.Version") + "  "
                + ResManager.getInstance().getSystemCfg("AppVersion"));

        colorSetTextLabel.setText(ResManager.getText("SetupScreen.BackgroundTheme"));
        contrastPanel.setTitle(ResManager.getText("SetupScreen.Contrast"));
        lightSoftPanel.setTitle(ResManager.getText("SetupScreen.Light&Soft"));
        blackSilverPanel.setTitle(ResManager.getText("SetupScreen.Black&Silver"));

        languageSetTextLabel.setText(ResManager.getText("SetupScreen.Language"));
        traChiLinkLabel.setText(ResManager.getText("SetupScreen.TraditionalChinese"));
        simChiLinkLabel.setText(ResManager.getText("SetupScreen.SimplifiedChinese"));
        enLinkLabel.setText(ResManager.getText("SetupScreen.English"));

        arrowSetTextLabel.setText(ResManager.getText("SetupScreen.PriceUpDownColor"));

        updateSetTextLabel.setText(ResManager.getText("SetupScreen.UpdateIndicator"));
        onLabel.setText(ResManager.getText("SetupScreen.UpdateIndicatorON"));
        offLabel.setText(ResManager.getText("SetupScreen.UpdateIndicatorOFF"));

        limitAlarmTextLabel.setText(ResManager.getText("SetupScreen.LimitAlarm"));
        insideLabel.setText(ResManager.getText("SetupScreen.LimitAlarmInside"));
        outsideLabel.setText(ResManager.getText("SetupScreen.LimitAlarmOutside"));

        resolutionSetTextLabel.setText(ResManager.getText("SetupScreen.ResetResolution"));
        px1024768Label.setText(ResManager.getText("SetupScreen.1024768PX"));
        px800600Label.setText(ResManager.getText("SetupScreen.800600PX"));

        versionLabel.setText(" " + ResManager.getInstance().getSystemCfg("AppVersion"));

        downImageA.setImage(ResManager.getIcon(StaticConst.ICON_ARROW_DOWN_GREEN_02));
        upImageA.setImage(ResManager.getIcon(StaticConst.ICON_ARROW_UP_RED_02));
        upLabelA.setText(ResManager.getText("SetupScreen.PriceUp"));
        downLabelA.setText(ResManager.getText("SetupScreen.PriceDown"));

        downImageB.setImage(ResManager.getIcon(StaticConst.ICON_ARROW_DOWN_RED_02));
        upImageB.setImage(ResManager.getIcon(StaticConst.ICON_ARROW_UP_GREEN_02));

        upLabelB.setText(ResManager.getText("SetupScreen.PriceUp"));
        downLabelB.setText(ResManager.getText("SetupScreen.PriceDown"));
        backButton.setText(ResManager.getText("SetupScreen.Back"));

        // divLabelColorStyle.setImage(ResManager.getIcon(StaticConst.ICON_SETUP_BORDER));
        // divLabelLanguage.setImage(ResManager.getIcon(StaticConst.ICON_SETUP_BORDER));
        // divLabelUpDown.setImage(ResManager.getIcon(StaticConst.ICON_SETUP_BORDER));
        // divLabelUpdate.setImage(ResManager.getIcon(StaticConst.ICON_SETUP_BORDER));
    }

    public int getColorState() {
        return colorState;
    }

    public int getLanguageState() {
        return languageState;
    }

    public int getArrowState() {
        return arrowState;
    }

    // public int getResolutionState() {
    // return resolutionState;
    // }
}
