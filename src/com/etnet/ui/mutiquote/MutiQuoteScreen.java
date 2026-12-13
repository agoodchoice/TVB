package com.etnet.ui.mutiquote;

import info.clearthought.layout.TableLayout;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Frame;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.cookie.CookieManager;
import com.etnet.ui.menubar.MutiQuotePopupMenu;
import com.etnet.ui.mutiquote.quote.HorizontalQuoteScreen;
import com.etnet.ui.mutiquote.quote.QuarterQuoteScreen;
import com.etnet.ui.mutiquote.quote.VerticalQuoteScreen;
import com.etnet.ui.singlequote.HeaderPanel;
import com.etnet.ui.translog.Util;

public class MutiQuoteScreen extends Screen {
	
    private static MutiQuoteSetupDialog mutiQuoteSetupDialog;
    private static MutiQuotePopupMenu mutiQuotePopupMenu;
    private static MutiQuoteScreen screen;
    private final static int DIVIDER_SIZE = 4;
    
    public final static int CONTROLL_BAR_WIDTH_BASE = 41;
    private final static double CONTROLL_BAR_WIDTH = TableLayout.PREFERRED;
    public int controll_bar_width;
    public static IQViewPortControlBar dummyControlBar =  new IQViewPortControlBar(null, null);
    
    private final static int LOCK_BUTTON_WIDTH = 15;
    private final static int TITLE_BAR_HEIGHT = 40;
    static double autoResizeRatio = IQController.monitorRatio;

    private static Map<Integer, Dimension> viewPortSizeMap = new HashMap<Integer, Dimension>();

    private IQViewPort viewPortLT = new IQViewPort(IQViewPort.LEFT_TOP_POSITION, this);
    private IQViewPort viewPortRT = new IQViewPort(IQViewPort.RIGHT_TOP_POSITION, this);
    private IQViewPort viewPortLB = new IQViewPort(IQViewPort.LEFT_BOTTOM_POSITION, this);
    private IQViewPort viewPortRB = new IQViewPort(IQViewPort.RIGHT_BOTTOM_POSITION, this);
    private List<IQViewPort> viewPortList = new ArrayList<IQViewPort>();
    private IQViewPort currFocusViewPort = viewPortLT;

    private LayoutInfo currLayoutInfo = null;

    public void setCurrLayoutInfo(LayoutInfo currLayoutInfo) {
        this.currLayoutInfo = currLayoutInfo;
    }

    private Integer currLayoutStyle = null;
    private String currShortcutKey = null;
    private List<PluginScreen> currScreenList = new ArrayList<PluginScreen>();
    private List<PluginScreen> lockedSrceenList = new ArrayList<PluginScreen>();
    private static PluginScreen mainControlPluginScreen = null;
    private static String mainControlSecCode = null;
    private Object currLayoutOption = null;
    private String chartCode;

    static {
        Dimension dim = null;
        dim = new Dimension(890, (590 - MutiQuoteScreen.getDividerSize()) / 2);
        viewPortSizeMap.put(IQViewPort.HORIZONTAL_VIEW_PORT, dim);
        dim = new Dimension((890 - MutiQuoteScreen.getDividerSize()) / 2, 590);
        viewPortSizeMap.put(IQViewPort.VERTICAL_VIEW_PORT, dim);
        dim = new Dimension((890 - MutiQuoteScreen.getDividerSize()) / 2, (590 - MutiQuoteScreen.getDividerSize()) / 2);
        viewPortSizeMap.put(IQViewPort.QUARTER_VIEW_PORT, dim);
        
        dummyControlBar.setVisible(false);
    }

    public static MutiQuoteScreen getMutiQuoteScreen() {
        if (screen == null) {
            screen = new MutiQuoteScreen(IQClient.MUTI_QUOTE_ID);
        }
        return screen;
    }

    public static MutiQuoteSetupDialog getMutiQuoteSetupDialog(Component component) {
        if (mutiQuoteSetupDialog == null) {
            Frame frame = IQPanel.findParentFrame(component);
            mutiQuoteSetupDialog = new MutiQuoteSetupDialog(frame);
        }
        return mutiQuoteSetupDialog;
    }

    public static MutiQuotePopupMenu getMutiQuotePopupMenu() {
        return mutiQuotePopupMenu;
    }

    public static void setMutiQuotePopupMenu(MutiQuotePopupMenu popupMenu) {
        mutiQuotePopupMenu = popupMenu;
    }

    private MutiQuoteScreen(Integer ID) {
        super(ID);
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    public static void readCookie() {
        String cookieStr = CookieManager.getValue(StaticConst.COOKIE_MUTIQUOTE);
        Map<String, LayoutInfo> layoutMap = LayoutInfo.getUserLayoutInfoMap();
        LayoutInfo info = null;
        ContentInfo cif = null;

        if ((cookieStr != null) && (!cookieStr.trim().equals(""))) {
            String[] values1 = cookieStr.split("\\|");
            String[] value2 = null;
            for (int i = 0; i < values1.length; i++) {
                value2 = values1[i].split(":");
                info = layoutMap.get(value2[0]);
                if (info == null) {
                    continue;
                }
                info.setLayoutUserName(value2[1]);
                info.setLayoutStyle(Integer.valueOf(value2[2]));

                // ignore original layout style in cookie, which for the fifth layout
                if (info.getShortcutKey().equalsIgnoreCase(LayoutInfo.SHORTCUT_KEY_F6)) {
                    if (!Integer.valueOf(value2[2]).equals(LayoutInfo.CHART_QUOTE)) {
                        info.setLayoutStyle(LayoutInfo.CHART_QUOTE);
                    }
                }

                cif = info.getContentInfo();
                if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
                    cif.setFeatureID(IQViewPort.LEFT_TOP_POSITION, Integer.valueOf(value2[3]));
                    cif.setFeatureID(IQViewPort.RIGHT_TOP_POSITION, Integer.valueOf(value2[4]));
                    cif.setFeatureID(IQViewPort.LEFT_BOTTOM_POSITION, Integer.valueOf(value2[5]));
                    cif.setFeatureID(IQViewPort.RIGHT_BOTTOM_POSITION, Integer.valueOf(value2[6]));
                } else {
                    Integer featureID = Integer.valueOf(value2[3]);
                    if (featureID == ContentInfo.SHHK_TOP_RANK) {
                        featureID = ContentInfo.QUOTE;
                    }
                    cif.setFeatureID(IQViewPort.LEFT_TOP_POSITION, featureID);
                    featureID = Integer.valueOf(value2[4]);
                    if (featureID == ContentInfo.SHHK_TOP_RANK) {
                        featureID = ContentInfo.QUOTE;
                    }
                    cif.setFeatureID(IQViewPort.RIGHT_TOP_POSITION, featureID);
                    featureID = Integer.valueOf(value2[5]);
                    if (featureID == ContentInfo.SHHK_TOP_RANK) {
                        featureID = ContentInfo.QUOTE;
                    }
                    cif.setFeatureID(IQViewPort.LEFT_BOTTOM_POSITION, featureID);
                    featureID = Integer.valueOf(value2[6]);
                    if (featureID == ContentInfo.SHHK_TOP_RANK) {
                        featureID = ContentInfo.QUOTE;
                    }
                    cif.setFeatureID(IQViewPort.RIGHT_BOTTOM_POSITION, featureID);
                }

                cif.setSecCode(IQViewPort.LEFT_TOP_POSITION, value2[7]);
                cif.setSecCode(IQViewPort.RIGHT_TOP_POSITION, value2[8]);
                cif.setSecCode(IQViewPort.LEFT_BOTTOM_POSITION, value2[9]);
                cif.setSecCode(IQViewPort.RIGHT_BOTTOM_POSITION, value2[10]);

                if (value2.length == 15) {
                    cif.setLockedFlag(IQViewPort.LEFT_TOP_POSITION, Integer.valueOf(value2[11]));
                    cif.setLockedFlag(IQViewPort.RIGHT_TOP_POSITION, Integer.valueOf(value2[12]));
                    cif.setLockedFlag(IQViewPort.LEFT_BOTTOM_POSITION, Integer.valueOf(value2[13]));
                    cif.setLockedFlag(IQViewPort.RIGHT_BOTTOM_POSITION, Integer.valueOf(value2[14]));
                }
            }
        } else {
            cookieStr = "";
            final String seperatorStr = ":";
            int i = 0;
            String layoutUserName = null;
            for (String key : layoutMap.keySet()) {
                info = layoutMap.get(key);
                cif = info.getContentInfo();
                if (i >= 1) {
                    cookieStr = cookieStr + "|";
                }

                layoutUserName = info.getLayoutUserName(true);
                if ((layoutUserName == null) || (layoutUserName.trim().equals(""))) {
                    layoutUserName = "";
                }

                cookieStr = cookieStr + info.getShortcutKey() + seperatorStr + layoutUserName + seperatorStr
                        + info.getLayoutStyle() + seperatorStr + cif.getFeatureID(IQViewPort.LEFT_TOP_POSITION)
                        + seperatorStr + cif.getFeatureID(IQViewPort.RIGHT_TOP_POSITION) + seperatorStr
                        + cif.getFeatureID(IQViewPort.LEFT_BOTTOM_POSITION) + seperatorStr
                        + cif.getFeatureID(IQViewPort.RIGHT_BOTTOM_POSITION) + seperatorStr
                        + cif.getSecCode(IQViewPort.LEFT_TOP_POSITION) + seperatorStr
                        + cif.getSecCode(IQViewPort.RIGHT_TOP_POSITION) + seperatorStr
                        + cif.getSecCode(IQViewPort.LEFT_BOTTOM_POSITION) + seperatorStr
                        + cif.getSecCode(IQViewPort.RIGHT_BOTTOM_POSITION);
                i++;
            }
            CookieManager.setValue(StaticConst.COOKIE_MUTIQUOTE, cookieStr);
        }
    }

    private void createGUI() {
        viewPortList.add(viewPortLT);
        viewPortList.add(viewPortRT);
        viewPortList.add(viewPortLB);
        viewPortList.add(viewPortRB);

        TableLayout layout = new TableLayout(new double[][] { { 0.5, MutiQuoteScreen.DIVIDER_SIZE, 0.5 },
                { 0.5, MutiQuoteScreen.DIVIDER_SIZE, 0.5 } });
        this.setLayout(layout);
        
    }

    public void switchLayoutStyle(LayoutInfo info) {// call it in active() funtion in IQController.
        if (info == null) {
            return;
        }

        if (currLayoutInfo != null) {
            String newShortcutKey = info.getShortcutKey();
            Integer newLayoutStyle = info.getLayoutStyle();
            if ((newShortcutKey.equalsIgnoreCase(currShortcutKey)) && (newLayoutStyle.equals(currLayoutStyle))) {
                // System.err.println("ignore the same layout style, ShortKey = " + newShortcutKey);
                // return;
            }
        }

        this.currLayoutInfo = info;
        currLayoutStyle = currLayoutInfo.getLayoutStyle();
        currShortcutKey = currLayoutInfo.getShortcutKey();

        this.removeAll();
        if (isActive()) {
            this.viewPortLT.removeScreen();
            this.viewPortLB.removeScreen();
            this.viewPortRT.removeScreen();
            this.viewPortRB.removeScreen();
            this.lockedSrceenList.clear();
        }

        currScreenList.clear();
        switch (currLayoutStyle) {
        case LayoutInfo.TOP_1_BOTTOM_1: {// 2
            this.updateViewPort(viewPortLT, IQViewPort.HORIZONTAL_VIEW_PORT, info);
            this.updateViewPort(viewPortLB, IQViewPort.HORIZONTAL_VIEW_PORT, info);

            this.add(viewPortLT, "0, 0, 2, 0");
            this.add(viewPortLB, "0, 2, 2, 2");
            break;
        }
        case LayoutInfo.LEFT_1_RIGHT_1: {// 3
            this.updateViewPort(viewPortLT, IQViewPort.VERTICAL_VIEW_PORT, info);
            this.updateViewPort(viewPortRT, IQViewPort.VERTICAL_VIEW_PORT, info);

            this.add(viewPortLT, "0, 0, 0, 2");
            this.add(viewPortRT, "2, 0, 2, 2");
            break;
        }
        case LayoutInfo.LEFT_2_RITHT_2: {// 1
            this.updateViewPort(viewPortLT, IQViewPort.QUARTER_VIEW_PORT, info);
            this.updateViewPort(viewPortRT, IQViewPort.QUARTER_VIEW_PORT, info);
            this.updateViewPort(viewPortLB, IQViewPort.QUARTER_VIEW_PORT, info);
            this.updateViewPort(viewPortRB, IQViewPort.QUARTER_VIEW_PORT, info);

            this.add(viewPortLT, "0, 0");
            this.add(viewPortRT, "2, 0");
            this.add(viewPortLB, "0, 2");
            this.add(viewPortRB, "2, 2");
            break;
        }
        case LayoutInfo.TOP_2_BOTTOM_1: {
            this.updateViewPort(viewPortLT, IQViewPort.QUARTER_VIEW_PORT, info);
            this.updateViewPort(viewPortRT, IQViewPort.QUARTER_VIEW_PORT, info);
            this.updateViewPort(viewPortLB, IQViewPort.HORIZONTAL_VIEW_PORT, info);

            this.add(viewPortLT, "0, 0");
            this.add(viewPortRT, "2, 0");
            this.add(viewPortLB, "0, 2, 2, 2");
            break;
        }
        case LayoutInfo.TOP_1_BOTTOM_2: {
            this.updateViewPort(viewPortLT, IQViewPort.HORIZONTAL_VIEW_PORT, info);
            this.updateViewPort(viewPortLB, IQViewPort.QUARTER_VIEW_PORT, info);
            this.updateViewPort(viewPortRB, IQViewPort.QUARTER_VIEW_PORT, info);

            this.add(viewPortLT, "0, 0, 2, 0");
            this.add(viewPortLB, "0, 2");
            this.add(viewPortRB, "2, 2");
            break;
        }
        case LayoutInfo.LEFT_2_RIGHT_1: {
            this.updateViewPort(viewPortLT, IQViewPort.QUARTER_VIEW_PORT, info);
            this.updateViewPort(viewPortLB, IQViewPort.QUARTER_VIEW_PORT, info);
            this.updateViewPort(viewPortRT, IQViewPort.VERTICAL_VIEW_PORT, info);

            this.add(viewPortLT, "0, 0");
            this.add(viewPortLB, "0, 2");
            this.add(viewPortRT, "2, 0, 2, 2");
            break;
        }
        case LayoutInfo.LEFT_1_RIGHT_2: {
            this.updateViewPort(viewPortLT, IQViewPort.VERTICAL_VIEW_PORT, info);
            this.updateViewPort(viewPortRT, IQViewPort.QUARTER_VIEW_PORT, info);
            this.updateViewPort(viewPortRB, IQViewPort.QUARTER_VIEW_PORT, info);

            this.add(viewPortLT, "0, 0, 0, 2");
            this.add(viewPortRT, "2, 0");
            this.add(viewPortRB, "2, 2");
            break;
        }
        case LayoutInfo.CHART_QUOTE: {
            this.updateViewPort(viewPortLT, IQViewPort.FULL_VIEW_PORT, info);
            this.add(viewPortLT, "0, 0, 2, 2");
            break;
        }
        default: {
            // System.err.println("defautlt");
            break;
        }
        }
        this.revalidate();
        this.repaint();
        System.gc();
    }

    public boolean isTheSameLayoutInfo(LayoutInfo info) {
        boolean sameflag = false;
        if (info != null) {
            String newShortcutKey = info.getShortcutKey();
            Integer newLayoutStyle = info.getLayoutStyle();
            if ((newShortcutKey.equalsIgnoreCase(currShortcutKey)) && (newLayoutStyle.equals(currLayoutStyle))) {
                sameflag = true;
            }
        }
        return sameflag;
    }

    private Map<Integer, HeaderPanel> headerPanelMap = new HashMap<Integer, HeaderPanel>();

    // public Map<Integer, Map> screenTypeToComboxHistory = new Hashtable<Integer, Map>();

    public void updateViewPort(IQViewPort viewPort, int viewType, LayoutInfo info) {
        try {
            viewPort.setViewType(viewType);
            String secCode = info.getContentInfo().getSecCode(viewPort.getPosition());
            if (!Util.validateCode(secCode)) {
                int featureID = info.getContentInfo().getFeatureID(viewPort.getPosition());
                if ((featureID == ContentInfo.QUOTE) || (featureID == ContentInfo.CHART)
                        || (featureID == ContentInfo.NEWS)) {
                    info.getContentInfo().setSecCode(viewPort.getPosition(),
                                                     IQViewPort.getSecCodeByViewPortPosition(viewPort.getPosition()));
                }
            }
            viewPort.setLocked(info.getContentInfo().getLockedFlag(viewPort.getPosition()));
            PluginScreen screen = PluginScreenFactory.getPluginScreen(info, viewPort);
            viewPort.addScreen(screen);
            HeaderPanel headerPanel = screen.getHeaderPanel();
            if (headerPanel != null) {
                headerPanelMap.put(viewPort.getPosition(), headerPanel);
            }
            if (viewType == IQViewPort.FULL_VIEW_PORT) {
                screen.active(chartCode);
            } else {
                screen.active(info.getContentInfo().getSecCode(viewPort.getPosition()));
            }
            currScreenList.add(screen);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void changeLockedSecCode(String newCode) {
        boolean isNeedChangeCode = true;
        for (int i = 0; i < lockedSrceenList.size(); i++) {
            // System.err.print(lockedSrceenList.get(i));
            isNeedChangeCode = true;

            PluginScreen pluginScreen = lockedSrceenList.get(i);

            if (pluginScreen instanceof QuarterQuoteScreen) {
                isNeedChangeCode = false;
            } else if (pluginScreen instanceof HorizontalQuoteScreen) {
                isNeedChangeCode = false;
            } else if (pluginScreen instanceof VerticalQuoteScreen) {
                isNeedChangeCode = false;
            }

            if (isNeedChangeCode) {
                lockedSrceenList.get(i).changeSecCode(newCode);
            }
        }
    }

    public void addLockedScreen(PluginScreen screen) {
        if (!lockedSrceenList.contains(screen)) {
            lockedSrceenList.add(screen);
        }
    }

    public void removeLockedScreen(PluginScreen screen) {
        lockedSrceenList.remove(screen);
    }

    public List<PluginScreen> getAllLockedScreens() {
        return lockedSrceenList;
    }

    public void changeSecCode(IQViewPort viewPort, String secCode) {
        secCode = Util.getDisCode(secCode);
        ContentInfo cif = currLayoutInfo.getContentInfo();
        HeaderPanel headerPanel = headerPanelMap.get(viewPort.getPosition());
        cif.setSecCode(viewPort.getPosition(), secCode);
        if (headerPanel != null && Util.validateCode(secCode)) {
            headerPanel.addHistory(secCode);
        }
        this.writeCookie();

        if (viewPort.getPosition() == IQViewPort.LEFT_TOP_POSITION) {
            MutiQuoteScreen.setMainControlSecCode(secCode);
        }
    }

    public void writeCookie() {
        String cookieStr = "";
        Map<String, LayoutInfo> layoutMap = LayoutInfo.getUserLayoutInfoMap();
        LayoutInfo info = null;
        ContentInfo cif = null;
        final String seperatorStr = ":";
        String layoutUserName = "";
        int i = 0;
        for (String key : layoutMap.keySet()) {
            info = layoutMap.get(key);
            cif = info.getContentInfo();
            if (i >= 1) {
                cookieStr = cookieStr + "|";
            }

            layoutUserName = info.getLayoutUserName(true);
            if ((layoutUserName == null) || (layoutUserName.trim().equals(""))) {
                layoutUserName = "";
            }
            // cookieStr = cookieStr + info.getShortcutKey() + seperatorStr + layoutUserName + seperatorStr +
            // info.getLayoutStyle() + seperatorStr + cif.getFeatureID(IQViewPort.LEFT_TOP_POSITION) + seperatorStr +
            // cif.getFeatureID(IQViewPort.RIGHT_TOP_POSITION) + seperatorStr +
            // cif.getFeatureID(IQViewPort.LEFT_BOTTOM_POSITION) + seperatorStr +
            // cif.getFeatureID(IQViewPort.RIGHT_BOTTOM_POSITION) + seperatorStr +
            // cif.getSecCode(IQViewPort.LEFT_TOP_POSITION) + seperatorStr
            // + cif.getSecCode(IQViewPort.RIGHT_TOP_POSITION) + seperatorStr +
            // cif.getSecCode(IQViewPort.LEFT_BOTTOM_POSITION) + seperatorStr +
            // cif.getSecCode(IQViewPort.RIGHT_BOTTOM_POSITION);
            cookieStr = cookieStr + info.getShortcutKey() + seperatorStr + layoutUserName + seperatorStr
                    + info.getLayoutStyle() + seperatorStr + cif.getFeatureID(IQViewPort.LEFT_TOP_POSITION)
                    + seperatorStr + cif.getFeatureID(IQViewPort.RIGHT_TOP_POSITION) + seperatorStr
                    + cif.getFeatureID(IQViewPort.LEFT_BOTTOM_POSITION) + seperatorStr
                    + cif.getFeatureID(IQViewPort.RIGHT_BOTTOM_POSITION) + seperatorStr
                    + cif.getSecCode(IQViewPort.LEFT_TOP_POSITION) + seperatorStr
                    + cif.getSecCode(IQViewPort.RIGHT_TOP_POSITION) + seperatorStr
                    + cif.getSecCode(IQViewPort.LEFT_BOTTOM_POSITION) + seperatorStr
                    + cif.getSecCode(IQViewPort.RIGHT_BOTTOM_POSITION)

                    + seperatorStr + (cif.getLockedFlag(IQViewPort.LEFT_TOP_POSITION) ? 1 : 0) + seperatorStr
                    + (cif.getLockedFlag(IQViewPort.RIGHT_TOP_POSITION) ? 1 : 0) + seperatorStr
                    + (cif.getLockedFlag(IQViewPort.LEFT_BOTTOM_POSITION) ? 1 : 0) + seperatorStr
                    + (cif.getLockedFlag(IQViewPort.RIGHT_BOTTOM_POSITION) ? 1 : 0);
            i++;
        }

        CookieManager.setValue(StaticConst.COOKIE_MUTIQUOTE, cookieStr);
    }

    public void changeLock(IQViewPort viewPort, boolean lockedFlag) {
        ContentInfo cif = currLayoutInfo.getContentInfo();
        cif.setLockedFlag(viewPort.getPosition(), lockedFlag);
        this.writeCookie();
    }

    public void changeFeature(IQViewPort viewPort, String featureName) {
        // System.out.println("[changeFeature] viewPort(position) = " + viewPort.getPosition() +
        // ", viewPort(viewType) = " + viewPort.getViewType() + ", featureName = " + featureName);
        Integer featureID = null;
        Map<Integer, String> map = ContentInfo.getFeatureIdNameMap();
        Iterator<Integer> iter = map.keySet().iterator();

        Integer key = null;
        String value = null;
        while (iter.hasNext()) {
            key = iter.next();
            value = map.get(key);
            if (value.equalsIgnoreCase(featureName)) {
                featureID = key;
                break;
            }
        }

        ContentInfo cif = currLayoutInfo.getContentInfo();
        cif.setFeatureID(viewPort.getPosition(), featureID);
        this.updateViewPort(viewPort, viewPort.getViewType(), currLayoutInfo);

        this.writeCookie();

        this.setFocus();
    }

    public static PluginScreen getMainControlPluginScreen() {
        return mainControlPluginScreen;
    }

    public static void setMainControlPluginScreen(PluginScreen pluginScreen) {
        mainControlPluginScreen = pluginScreen;
    }

    public LayoutInfo getCurrLayoutInfo() {
        return currLayoutInfo;
    }

    public static int getDividerSize() {
        return DIVIDER_SIZE;
    }

    public static double getControllBarWidth() {
    	 
        return CONTROLL_BAR_WIDTH;
        //return CONTROLL_BAR_WIDTH * IQController.embedIQRatio;
//        int controll_bar_width=0;
//        if(autoResizeRatio ==1){
//        	controll_bar_width=41;
//        }else{
//        	controll_bar_width=41+19;
//        }
//        return controll_bar_width;
    }

    public static int getLockButtonWidht() {
        return LOCK_BUTTON_WIDTH;
    }

    public static int getTitleBarHeight() {
        return TITLE_BAR_HEIGHT;
    }

    public static Dimension getViewPortSize(Integer viewPortType) {
        Dimension dim = null;
        if (viewPortSizeMap != null) {
            dim = viewPortSizeMap.get(viewPortType);
        }
        return dim;
    }

    public static String getMainControlSecCode() {
        return mainControlSecCode;
    }

    public static void setMainControlSecCode(String mainControlSecCode) {
        MutiQuoteScreen.mainControlSecCode = mainControlSecCode;
    }

    @Override
    public boolean needTransCode() {
        return true;
    }

    public void active(Map<Object, Object> linkInfoMap) {
        Map<String, LayoutInfo> map = LayoutInfo.getUserLayoutInfoMap();
        LayoutInfo info = null;
        chartCode = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
        Object layoutOption = linkInfoMap.get(StaticConst.SCREENPARAM_OPTION);
        if ((layoutOption == null) && (currLayoutOption != null)) {
            layoutOption = currLayoutOption;
        }

        if (layoutOption == null) {
            return;
        } else {
            if (isActive() && (layoutOption == currLayoutOption)) {
                return;
            }

            currLayoutOption = layoutOption;
            if (layoutOption == StaticConst.SCREENOPTION_MUTIQUOTE_LAYOUT01) {
                info = map.get(LayoutInfo.SHORTCUT_KEY_F1);
            } else if (layoutOption == StaticConst.SCREENOPTION_MUTIQUOTE_LAYOUT02) {
                info = map.get(LayoutInfo.SHORTCUT_KEY_F2);
            } else if (layoutOption == StaticConst.SCREENOPTION_MUTIQUOTE_LAYOUT03) {
                info = map.get(LayoutInfo.SHORTCUT_KEY_F3);
            } else if (layoutOption == StaticConst.SCREENOPTION_MUTIQUOTE_LAYOUT04) {
                info = map.get(LayoutInfo.SHORTCUT_KEY_F4);
            } else if (layoutOption == StaticConst.SCREENOPTION_MUTIQUOTE_LAYOUT05) {
                info = map.get(LayoutInfo.SHORTCUT_KEY_F6);
            }
        }

        if (info != null) {
            this.switchLayoutStyle(info);
        }

        if (!isActive()) {
            this.setActive(true);
        }

        this.setFocus();
    }

    @Override
    public void inactive() {
        if (isActive()) {
            this.viewPortLT.removeScreen();
            this.viewPortLB.removeScreen();
            this.viewPortRT.removeScreen();
            this.viewPortRB.removeScreen();
            this.setActive(false);
            lockedSrceenList.clear();
        }
    }

    @Override
    public void update(DataStruct dataStruct) {
        // do nothing here
    }

    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_DIVIDE: {
            this.transferFocusToNextViewPort();
            break;
        }
        default: {
            currFocusViewPort.getScreen().keyPressed(key);
            break;
        }
        }
    }

    private void transferFocusToNextViewPort() {
        int i = viewPortList.indexOf(currFocusViewPort);
        int j = i;
        while (true) {
            j = (j + 1) % 4;
            PluginScreen screen = viewPortList.get(j).getScreen();
            if ((screen != null) && (screen.isNeedSetDefaultFocus())) {
                screen.setFocus();
                currFocusViewPort = viewPortList.get(j);
                // System.out.println("transferFocusToNextViewPort, j= " + j);
                break;
            }

            if (i == j) {
                // System.out.println("transferFocusToNextViewPort, i=j= " + j);
                break;
            }
        }
    }

    @Override
    public void setColor() {
        this.setBackground(ResManager.getColor("MutiQuoteScreen.GridLineColor"));

        if ((currScreenList != null) && (currScreenList.size() > 0)) {
            for (PluginScreen screen : currScreenList) {
                screen.setColor();
            }
        }

        MutiQuoteScreen.getMutiQuoteSetupDialog(this).setColor();
        viewPortLT.setColor();
        viewPortRT.setColor();
        viewPortLB.setColor();
        viewPortRB.setColor();
    }

    @Override
    public void setFont() {
        if ((currScreenList != null) && (currScreenList.size() > 0)) {
            for (PluginScreen screen : currScreenList) {
                screen.setFont();
            }
        }

        MutiQuoteScreen.getMutiQuoteSetupDialog(this).setFont();
        viewPortLT.setFont();
        viewPortRT.setFont();
        viewPortLB.setFont();
        viewPortRB.setFont();
    }

    @Override
    public void setText() {
        if ((currScreenList != null) && (currScreenList.size() > 0)) {
            for (PluginScreen screen : currScreenList) {
                screen.setText();
            }
        }

        MutiQuoteScreen.getMutiQuoteSetupDialog(this).setText();
        viewPortLT.setText();
        viewPortRT.setText();
        viewPortLB.setText();
        viewPortRB.setText();
    }

    public List<PluginScreen> getCurrScreenList() {
        return currScreenList;
    }

    public void setCurrScreenList(List<PluginScreen> currScreenList) {
        this.currScreenList = currScreenList;
    }

    public void setFocus() {
        super.setFocus();
        if (viewPortLT.getScreen() != null) {
            viewPortLT.getScreen().setFocus();
        }
        currFocusViewPort = viewPortLT;
    }

    public String getScreenType() {
        if (currLayoutInfo != null) {
            if (currLayoutInfo.getShortcutKey().equalsIgnoreCase(LayoutInfo.SHORTCUT_KEY_F1)) {
                screenType = StaticConst.SCREEN_TYPE_MUTI1;
            } else if (currLayoutInfo.getShortcutKey().equalsIgnoreCase(LayoutInfo.SHORTCUT_KEY_F2)) {
                screenType = StaticConst.SCREEN_TYPE_MUTI2;
            } else if (currLayoutInfo.getShortcutKey().equalsIgnoreCase(LayoutInfo.SHORTCUT_KEY_F3)) {
                screenType = StaticConst.SCREEN_TYPE_MUTI3;
            } else if (currLayoutInfo.getShortcutKey().equalsIgnoreCase(LayoutInfo.SHORTCUT_KEY_F4)) {
                screenType = StaticConst.SCREEN_TYPE_MUTI4;
            } else if (currLayoutInfo.getShortcutKey().equalsIgnoreCase(LayoutInfo.SHORTCUT_KEY_F6)) {
                screenType = StaticConst.SCREEN_TYPE_CHARTQUOTE;
            }
        }
        return screenType;
    }

    /**
     * when system reconnect to Steam Server, we need to send the Only HTTP request to HTTP Server. SS request has been
     * done in Data process layer.
     */
    public void reconnect() {
        for (int i = 0; i < currScreenList.size(); i++) {
            Screen screen = currScreenList.get(i);
            screen.reconnect();
        }
    }

    public Map<Integer, HeaderPanel> getHeaderPanelMap() {
        return headerPanelMap;
    }

}
