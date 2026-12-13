package com.etnet.ui.marketoverview;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.border.EtchedBorder;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTrapezoidTagPanel;

public class MktOverviewScreen extends Screen {
    public static final int LOCAL_INDEX_TAB = 0;
    public static final int CHINA_INDEX_TAB = 1;
    public static final int GLOBAL_INDEX_TAB = 2;
    public static final int FOREX_TAB = 3;
    private int currTag = LOCAL_INDEX_TAB;

    private JPanel headerPanel;
    private IQTrapezoidTagPanel tabPanel;
    private IQLabel titleLabel;
    private IQLabel hsLinkLabel;
    private IQLabel timeLinkLabel;
    private LinkLabelListener linkLabelListener = new LinkLabelListener();

    private LocalIndexPanel localIndexPanel;
    private ChinaIndexPanel chinaIndexPanel;
    private GlobalIndexPanel globalIndexPanel;
    private ForexPanel forexPanel;
    private JPanel currPanel;

    public MktOverviewScreen(Integer ID) {
        super(ID);
        this.creatGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    public void creatGUI() {
        headerPanel = new JPanel();
        tabPanel = new IQTrapezoidTagPanel() {
            public void createGUI() {
                this.setTagHeight(28); // 33
                this.setForespace(5);
                this.setTagStart(4);

                this.setTitles(new ArrayList<String>());
                this.addMouseListener(new MouseAdapter() {
                    public void mousePressed(MouseEvent e) {
                        int changed = actionMouse(e);
                        if (changed == IQTrapezoidTagPanel.TAG_CHANGED) {
                            changeTag(tabPanel.getSelectedIndex());
                        }
                    }
                });
            }
        };
        tabPanel.setRoundRectStyle(true);

        titleLabel = new IQLabel();
        // titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        hsLinkLabel = new IQLabel();
        hsLinkLabel.setHorizontalAlignment(SwingConstants.CENTER);
        hsLinkLabel.setOpaque(true);
        hsLinkLabel.addMouseListener(linkLabelListener);
        timeLinkLabel = new IQLabel();
        timeLinkLabel.setOpaque(true);
        timeLinkLabel.setHorizontalAlignment(SwingConstants.CENTER);
        timeLinkLabel.addMouseListener(linkLabelListener);

        hsLinkLabel.setVisible(false);
        timeLinkLabel.setVisible(false);

        localIndexPanel = new LocalIndexPanel(this);
        chinaIndexPanel = new ChinaIndexPanel(this);
        globalIndexPanel = new GlobalIndexPanel(this);
        forexPanel = new ForexPanel(this);
        currPanel = new JPanel(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        currPanel.add(localIndexPanel, "0, 0");

        double BW = 890d;
        double BH = 590d;
        double[][] size = { { TableLayout.FILL }, { 40 / BH, 555 / BH } };
        double[][] headerPanelSize = { { 5 / BW, 130 / BW, TableLayout.FILL, 200 / BW, 5 / BW, 80 / BW, 3 / BW },
                { 5, TableLayout.FILL, 2 } };
        Border border_01 = BorderFactory.createMatteBorder(0, 0, 1, 0, Color.WHITE);
        Border border_02 = BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(163, 163, 163));
        Border border_03 = BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(213, 211, 215));
        Border compoundBorder = BorderFactory.createCompoundBorder(border_02, border_01);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(border_03, compoundBorder));
        headerPanel.setLayout(new TableLayout(headerPanelSize));
        headerPanel.add(titleLabel, "1, 1, 1, 2");
        headerPanel.add(tabPanel, "2, 1, 2, 2");
        headerPanel.add(hsLinkLabel, "3, 1");
        headerPanel.add(timeLinkLabel, "5, 1");
        this.setLayout(new TableLayout(size));
        this.add(headerPanel, "0,0");
        this.add(currPanel, "0,1");
    }

    private void changeTag(int index) {
        currTag = index;
        // System.out.println("change currTag to = " + currTag);

        if (localIndexPanel.getParent() == currPanel) {
            currPanel.remove(localIndexPanel);
            localIndexPanel.setActive(false);
        }
        if (chinaIndexPanel.getParent() == currPanel) {
            currPanel.remove(chinaIndexPanel);
            chinaIndexPanel.setActive(false);
        }
        if (globalIndexPanel.getParent() == currPanel) {
            currPanel.remove(globalIndexPanel);
            globalIndexPanel.setActive(false);
        }
        if (forexPanel.getParent() == currPanel) {
            currPanel.remove(forexPanel);
            forexPanel.setActive(false);
        }
        if (currTag == 0)
            currPanel.remove(localIndexPanel);
        else if (currTag == 1)
            currPanel.remove(chinaIndexPanel);
        else if (currTag == 2)
            currPanel.remove(globalIndexPanel);
        else if (currTag == 3)
            currPanel.remove(forexPanel);

        currTag = index;

        hsLinkLabel.setVisible(false);
        timeLinkLabel.setVisible(false);
        switch (currTag) {
        case LOCAL_INDEX_TAB: {
            currPanel.add(localIndexPanel, "0, 0");
            localIndexPanel.setActive(true);
            break;
        }
        case CHINA_INDEX_TAB: {
            hsLinkLabel.setVisible(true);
            timeLinkLabel.setVisible(true);
            currPanel.add(chinaIndexPanel, "0, 0");
            chinaIndexPanel.setActive(true);
            break;
        }
        case GLOBAL_INDEX_TAB: {
            hsLinkLabel.setVisible(true);
            timeLinkLabel.setVisible(true);
            currPanel.add(globalIndexPanel, "0, 0");
            globalIndexPanel.setActive(true);
            break;
        }
        case FOREX_TAB: {
            currPanel.add(forexPanel, "0, 0");
            forexPanel.setActive(true);
            break;
        }
        default: {
            System.err.println("err tag !");
        }
        }

        currPanel.revalidate();
        currPanel.repaint();
    }

    public void active(String code) {
        switch (currTag) {
        case LOCAL_INDEX_TAB:
            localIndexPanel.setActive(true);
            break;
        case CHINA_INDEX_TAB:
            chinaIndexPanel.setActive(true);
            break;
        case GLOBAL_INDEX_TAB:
            globalIndexPanel.setActive(true);
            break;
        case FOREX_TAB:
            forexPanel.setActive(true);
            break;
        }
    }

    public void active(Map<Object, Object> linkInfoMap) {
        String code = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
        if (code == null || code.equals(""))
            code = StaticConst.DEFAULTCODE_HK;
        Object option = linkInfoMap.get(StaticConst.SCREENPARAM_OPTION);
        if (option == StaticConst.SCREENOPTION_MKTOVERVIEW_LOCALINDEX) {
            tabPanel.setSelectedIndex(0);
            this.changeTag(0);
        } else if (option == StaticConst.SCREENOPTION_MKTOVERVIEW_CHINA_INDEX) {
            tabPanel.setSelectedIndex(1);
            this.changeTag(1);
        } else if (option == StaticConst.SCREENOPTION_MKTOVERVIEW_GLOBALINDEX) {
            tabPanel.setSelectedIndex(2);
            this.changeTag(2);
        } else if (option == StaticConst.SCREENOPTION_MKTOVERVIEW_FOREX) {
            tabPanel.setSelectedIndex(3);
            this.changeTag(3);
        }
        active(code);
    }

    public void inactive() {
        switch (currTag) {
        case LOCAL_INDEX_TAB:
            localIndexPanel.setActive(false);
            break;
        case CHINA_INDEX_TAB:
            chinaIndexPanel.setActive(false);
            break;
        case GLOBAL_INDEX_TAB:
            globalIndexPanel.setActive(false);
            break;
        case FOREX_TAB:
            forexPanel.setActive(false);
            break;
        }
    }

    public void clearData() {
    }

    public void update(DataStruct dataStruct) {
        if (dataStruct != null) {
            if (localIndexPanel.isActive()) {
                localIndexPanel.update(dataStruct);
            } else if (chinaIndexPanel.isActive()) {
                chinaIndexPanel.update(dataStruct);
            } else if (globalIndexPanel.isActive()) {
                globalIndexPanel.update(dataStruct);
            } else if (forexPanel.isActive()) {
                forexPanel.update(dataStruct);
            } else {
                System.err.println("there is no panel need data !");
            }
        }
    }

    @Override
    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_DIVIDE: {
            int index = (currTag + 1) % 4;
            tabPanel.setSelectedIndex(index);
            this.changeTag(index);
            break;
        }
        case ScreenAction.KEY_ADD: {
            proccessChangePage(key);
            break;
        }
        case ScreenAction.KEY_SUBTRANT: {
            proccessChangePage(key);
            break;
        }
        default:
            break;
        }
    }

    private void proccessChangePage(int key) {
        int direction = 1;
        switch (key) {
        case ScreenAction.KEY_ADD: {
            direction = 1;
            break;
        }
        case ScreenAction.KEY_SUBTRANT: {
            direction = -1;
            break;
        }
        default: {
            break;
        }
        }

        switch (currTag) {
        case LOCAL_INDEX_TAB:
            localIndexPanel.getScrollPane().scroll(SwingConstants.VERTICAL, direction);
            break;
        case CHINA_INDEX_TAB:
            chinaIndexPanel.getScrollPane().scroll(SwingConstants.VERTICAL, direction);
            break;
        case GLOBAL_INDEX_TAB:
            globalIndexPanel.getScrollPane().scroll(SwingConstants.VERTICAL, direction);
            break;
        case FOREX_TAB:
            forexPanel.getScrollPane().scroll(SwingConstants.VERTICAL, direction);
            break;
        }
    }

    @Override
    public void setFocus() {
        super.setFocus();
        headerPanel.setFocusable(true);
        headerPanel.requestFocusInWindow();
    }

    public String getScreenType() {
        switch (currTag) {
        case LOCAL_INDEX_TAB:
            screenType = StaticConst.SCREEN_TYPE_LOCAL_INDEX;
            break;
        case CHINA_INDEX_TAB:
            screenType = StaticConst.SCREEN_TYPE_GLOBAL_INDEX;
            break;
        case GLOBAL_INDEX_TAB:
            screenType = StaticConst.SCREEN_TYPE_GLOBAL_INDEX;
            break;
        case FOREX_TAB:
            screenType = StaticConst.SCREEN_TYPE_FOREX;
            break;
        }
        return screenType;
    }

    @Override
    public void setColor() {
        Color titleBarBGColor = ResManager.getColor("TitleBarBGColor");
        Color selectedTabsBGColor = ResManager.getColor("MktOverviewScreen.SelectedTabsBGColor");
        Color unselectedTabsBGColor = ResManager.getColor("MktOverviewScreen.UnselectedTabsBGColor");
        Color selectedTabFgColor = ResManager.getColor("MktOverviewScreen.SelectedTabFgColor");
        Color unelectedTabFgColor = ResManager.getColor("MktOverviewScreen.UnselectedTabFgColor");
        Color titleTextColor = ResManager.getColor("TitleTextColor");

        headerPanel.setBackground(titleBarBGColor);
        titleLabel.setForeground(titleTextColor);
        tabPanel.setBackground(titleBarBGColor);
        tabPanel.setUnSelectedTabBgColor(unselectedTabsBGColor);
        tabPanel.setUnSelectedTagTitleColor(unelectedTabFgColor);
        tabPanel.setSelectedTabBgColor(selectedTabsBGColor);
        tabPanel.setSelectedTagTitleColor(selectedTabFgColor);

        localIndexPanel.setColor();
        chinaIndexPanel.setColor();
        globalIndexPanel.setColor();
        forexPanel.setColor();

        Color linkBtnBgColor = ResManager.getColor("MktOverviewScreen.LinkButtonBgColor");
        hsLinkLabel.setBackground(linkBtnBgColor);
        timeLinkLabel.setBackground(linkBtnBgColor);
        hsLinkLabel.setBorder(BorderFactory
                .createCompoundBorder(BorderFactory.createLineBorder(titleBarBGColor, 2), BorderFactory
                        .createEtchedBorder(EtchedBorder.LOWERED)));
        timeLinkLabel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(titleBarBGColor, 2),
                                                                   BorderFactory
                                                                           .createEtchedBorder(EtchedBorder.LOWERED)));
    }

    @Override
    public void setFont() {
        Font tabTitleFont = ResManager.getFont("TabTitleFont");
        tabPanel.setTitleFont(tabTitleFont); // TODO revise method name ?
        titleLabel.setBaseFont(ResManager.getFont("TitleBarBigFont"));

        hsLinkLabel.setBaseFont(ResManager.getFont("TitleBarSmallFont"));
        timeLinkLabel.setBaseFont(ResManager.getFont("TitleBarSmallFont"));

        localIndexPanel.setFont();
        chinaIndexPanel.setFont();
        globalIndexPanel.setFont();
        forexPanel.setFont();
    }

    @Override
    public void setText() {
        List<String> titleList = tabPanel.getTitles();
        titleList.clear();
        titleList.add(ResManager.getText("MktOverviewScreen.LocalIndexTabTitle"));
        titleList.add(ResManager.getText("MktOverviewScreen.ChinaIndexTabTitle"));
        titleList.add(ResManager.getText("MktOverviewScreen.GlobalIndexTabTitle"));
        titleList.add(ResManager.getText("MktOverviewScreen.ForexTabTitle"));
        titleLabel.setText(ResManager.getText("MktOverviewScreen.Title"));
        hsLinkLabel.setText(ResManager.getText("MktOverviewScreen.HzIndex"));
        timeLinkLabel.setText(ResManager.getText("MktOverviewScreen.TimeTable"));

        localIndexPanel.setText();
        chinaIndexPanel.setText();
        globalIndexPanel.setText();
        forexPanel.setText();
    }

    class LinkLabelListener extends MouseAdapter {
        // private final String cmdStr = "\"C:\\Program Files\\Internet Explorer\\IEXPLORE.EXE\"";

        @Override
        public void mouseClicked(MouseEvent e) {
            if (e.getSource() == hsLinkLabel) {
                try {
                    // Runtime.getRun?time().exec(cmdStr + " " + URL_REALTIME_HZ_INDEX);
                    IQController.openWebLink(StaticConst.URL_GLOBAL_RT_INDEXES, new String[] {});
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else if (e.getSource() == timeLinkLabel) {
                try {
                    // Runtime.getRuntime().exec(cmdStr + " " + URL_MARKET_TIME_TABLE);
                    IQController.openWebLink(StaticConst.URL_GLOBAL_TIMETABLE, new String[] {});
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }

        @Override
        public void mouseEntered(MouseEvent e) {
            ((Component) (e.getSource())).setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
    }
}
