package com.etnet.actions;

import java.awt.Container;
import java.util.Map;

import netscape.javascript.JSException;
import netscape.javascript.JSObject;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.util.SectorUtil;

/**
 * Control the relationship between Components and actions.
 * 
 * @classname : ActionController.java
 * @author : chris
 * @version :
 * @data : 2010-11-23
 */
public class PerformanceController {
    private static String SYSTEM_EXIT = "02";
    private static String SYSTEM_BACK = "01";
    private static PerformanceController performanceController;

    private PerformanceController() {

    }

    public static PerformanceController getInstance() {
        if (performanceController == null) {
            performanceController = new PerformanceController();
        }
        return performanceController;
    }

    public static void addScreenPerformance(int screenID, Screen screen, Container container) {
        PerformanceFactory.buildScreenPerformance(screenID, screen, container);
    }

    /** Change by screenID */
    public static void actionChanged(String actionKey) {
        Integer screenID = ResManager.getScreenID(actionKey);
        if (screenID == IQClient.SYSTEM_ID) {
            try {
                if (actionKey.equals(SYSTEM_EXIT)) {
                    IQController.getInstance().saveCookies();
                    JSObject jsroot = JSObject.getWindow(IQClient.getInstance());
                    jsroot.call("closeFullSrnIQ", new Object[] { "" });
                }
            } catch (JSException e1) {
                System.exit(0);
            }
        } else if (actionKey.equals(SYSTEM_BACK)) {
            return;
        }
        Object screenObject = ResManager.getScreenObject(actionKey);
        Map map = IQController.putOption(screenID, screenObject);
        map.put(StaticConst.SCREENPARAM_FROMTYPE, StaticConst.FROMTYPE_SHARE_MKT);
        // add by silva 2015-08-03
        SectorUtil.getInstance().addChangeFlagToMap(map, screenID, screenObject);

        IQClient.getInstance().getIqController().userPressedMenuitem(screenID, map);
    }
}
