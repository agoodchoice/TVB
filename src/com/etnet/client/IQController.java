package com.etnet.client;

import info.clearthought.layout.TableLayout;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Toolkit;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;

import com.etnet.ui.MainWindow;
import com.etnet.ui.MediumWindow;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IQChartScreen;
import com.etnet.ui.comm.FunctionView;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.WebFunctionView;
import com.etnet.ui.cookie.CookieManager;

/**
 * @author chris
 */
public class IQController {
    private static IQController instance = new IQController();
    private Map<Integer, Map<Object, Object>> screenParamMap = new HashMap<Integer, Map<Object, Object>>();

    public static IQController getInstance() {
        return instance;
    }

    MainWindow mainWindow;
    private static FunctionView currFuncView = null;
    // private static String SCREEN_CODE = null;
    private ControllerInfo info = new ControllerInfo();
    public static Map<String, Screen> ALL_SCREEN_MAP;

    private static Vector<Screen> screenVector = new Vector<Screen>();
    public static ImageIcon icon = new ImageIcon(IQController.class.getResource("/resource/images/iq.png"));

    public static double monitorRatio = 1.0;
    public static double embedIQRatio = 1.0;
    
    private static boolean isInitRatio = false;

    ////check screen mainWindow & PC monitor size's relation ratio
    public static void detectRatio() {
        double xRatio = 1.0;
        double yRatio = 1.0;
        int standardScreenWidth = IQClient.IQCLIENT_STANDARD_WIDTH;
        int standardScreenHeight = IQClient.IQCLIENT_STANDARD_HEIGHT;

        Dimension screensize = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = (int) screensize.getWidth();
        int screenHeight = (int) screensize.getHeight();

        //set Test case: make high resolution configure:
//        screenWidth = 4096;
//        screenHeight = 2160;

        // 1920x1080
        
        double DEFULT_SCREEN_WIDTH = 1920; 
        double DEFULT_SCREEN_HEIGHT = 1080;
        // 1K=1024,2K=2048, 4K=4096
        // So: K=2^10=1024, 2K=2^11=2048, 4K=2^12=4096
        if (screenWidth > DEFULT_SCREEN_WIDTH + 10  && screenHeight > DEFULT_SCREEN_HEIGHT + 10) {
            xRatio = screenWidth / DEFULT_SCREEN_WIDTH;
            yRatio = screenHeight / DEFULT_SCREEN_HEIGHT;
            monitorRatio = xRatio < yRatio ? xRatio : yRatio;
        }

        Parameters.parseRatio_4K();
        if(Parameters.ratio_4k > 1.0){
        	IQController.monitorRatio = Parameters.ratio_4k;
        }

        // Do not use hard code there, please change Ratio_4K=2,3 in sysconfig.

//        if(IQClient.startFromMIQ){
//        	monitorRatio = 1.0;
//        }
        
        if(!IQController.isInitRatio){
        	IQController.isInitRatio = true;
			if(IQController.monitorRatio > 1.0){
        		initGlobalResource(IQController.monitorRatio);
			}else{
				initGlobalResource(1.0);
			}
        }

    }

   public static void initGlobalResource(final double ratio){
       if(ratio < 1.0){
       	 	return;
       }
       
       final double fontRatio=  1 + (ratio - 1.0) * 0.5d;
       
       // UIManager.put("ToolTip.font", new FontUIResource("", Font.PLAIN, 12));
       
       for (Map.Entry<Object, Object> entry : javax.swing.UIManager.getDefaults().entrySet()) {
           Object key = entry.getKey();
           Object value = javax.swing.UIManager.get(key);
           
           if (value != null && value instanceof javax.swing.plaf.FontUIResource
        		   && ratio > 1.1) {
                javax.swing.plaf.FontUIResource fr=(javax.swing.plaf.FontUIResource)value;
                int fontSize = (int)(fr.getSize() * fontRatio);
                javax.swing.plaf.FontUIResource f = new javax.swing.plaf.FontUIResource(fr.getFamily(), fr.getStyle(), fontSize);
                
                javax.swing.UIManager.put(key, f);
           }
       }
	   
       initGlobalResource4Langeuage(ratio);

   }
   
   public static void initGlobalResource4Langeuage(final double ratio){
       Font font = null;
       int language = ResManager.getLanguage();
       
       final double fontRatio=  1 + (ratio - 1.0) * 0.5d;
       
       if(language == ResManager.ENG){
       		font = new Font("Arial", Font.PLAIN, (int)(12 * fontRatio));
       }else if (language == ResManager.SC){
    	   font = new Font("SimSun", Font.PLAIN, (int)(12 * fontRatio));
       }else if (language == ResManager.TC){
			font = new Font("PMingLiu", Font.PLAIN, (int)(12 * fontRatio));
       }
       
	   UIManager.put("Label.font", font);
	   UIManager.put("Button.font", font);
	   UIManager.put("ToolTip.font", font);
       
       UIManager.put("ToolTip.background", new ColorUIResource(255, 255, 225));
       UIManager.put("ToolTip.foreground", new ColorUIResource(Color.BLACK));
       UIManager.put("ToolTip.border", new BorderUIResource(BorderFactory.createLineBorder(Color.BLACK)));

       UIManager.put("ToolTip.fontInactive", font);
       UIManager.put("ToolTip.backgroundInactive", new ColorUIResource(255, 255, 225));
       UIManager.put("ToolTip.foregroundInactive", new ColorUIResource(Color.BLACK));
       UIManager.put("ToolTip.borderInactive", new BorderUIResource(BorderFactory.createLineBorder(Color.BLACK)));

       UIManager.put("ComboBox.disabledBackground", new ColorUIResource(Color.GRAY));
       UIManager.put("TextField.disabledBackground", new ColorUIResource(Color.GRAY));

   }
    public static void addScreen(Screen screen) {
        screenVector.add(screen);
    }

    public void changeColor(int color) {
        ResManager.setColor(color);

        if (mainWindow != null) {
            mainWindow.setColor();
        }
        if (mediumWindow != null) {
            mediumWindow.setColor();
        }

        if ((functionViewMap != null) && (functionViewMap.size() > 0)) {
            Collection<FunctionView> allFunctionViews = functionViewMap.values();
            for (FunctionView view : allFunctionViews) {
                view.setColor();
            }
        }
    }

    public void changeLanguage(int lang) {
        ResManager.setLanguage(lang);

        // IQController.initGlobalResource(IQController.ratio);
        initGlobalResource4Langeuage(IQController.monitorRatio);
        
        if (mainWindow != null) {
            mainWindow.changelanguage();
        }
        if (mediumWindow != null) {
            mediumWindow.changelanguage();
        }

        if ((functionViewMap != null) && (functionViewMap.size() > 0)) {
            Collection<FunctionView> allFunctionViews = functionViewMap.values();
            for (FunctionView view : allFunctionViews) {
                view.changeLanguage();
            }
        }

    }

    public void swapUpDown(int style) {
        ResManager.swapUpDown(style);

        if (mainWindow != null) {
            mainWindow.setColor();
        }
        if (mediumWindow != null) {
            mediumWindow.setColor();
        }

        if ((functionViewMap != null) && (functionViewMap.size() > 0)) {
            Collection<FunctionView> allFunctionViews = functionViewMap.values();
            for (FunctionView view : allFunctionViews) {
                view.setColor();
            }
        }
    }

    public void swapUpdateInd(int status) {
        if (status == 0)
            ResManager.swapUpdateInd(true);
        else
            ResManager.swapUpdateInd(false);
    }

    public void swapLimitAlarm_in_out(int status) {
        if (status == 0)
            ResManager.setLimitAlarmInside(true);
        else
            ResManager.setLimitAlarmInside(false);
    }

    public static Map<String, Screen> getAllScreenMap() {
        return ALL_SCREEN_MAP;
    }

    public static void setAllScreenMap(Map<String, Screen> allScreenMap) {
        ALL_SCREEN_MAP = allScreenMap;
    }

    public void setMainWindow(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
    }

    public void setNetState(String netStatus) {
        // iqScreen.setNetStatus(netStatus);

    }

    public void setTime(String time) {
        // iqScreen.setTime(time);

    }

    // private String activeSecCode = "1";
    private IQClient iqClient;
    private static Map<Integer, FunctionView> functionViewMap;
    private static Map<Integer, JFrame> funcViewIdToFrameMap = new HashMap<Integer, JFrame>();
    /**
     * previous screen displayed at content area (right hand side)
     */
    private FunctionView preFuncViewAtContentArea = null;

    /**
     * current screen displayed at content area (right hand side)
     */
    private FunctionView curFuncViewAtContentArea = null;

    /**
     * current screen displayed at pop up JFrame
     */
    private FunctionView curFuncViewAtPopUpJFrame = null;

    public IQClient getIqClient() {
        return iqClient;
    }

    public void setIqClient(IQClient iqClient) {
        this.iqClient = iqClient;
    }

    public Map<Integer, FunctionView> getFunctionViewMap() {
        return functionViewMap;
    }

    public void reconnect() {

        Iterator iter = functionViewMap.entrySet().iterator();
        while (iter.hasNext()) {
            Map.Entry entry = (Map.Entry) iter.next();
            Object val = entry.getValue();
            if (val != null && val instanceof Screen) {
                Screen scr = (Screen) val;
                if (scr.isActive()) {
                    scr.reconnect();
                }
            }
        }
        return;
    }

    public void setFunctionViewMap(Map<Integer, FunctionView> functionViewMap) {
        this.functionViewMap = functionViewMap;
    }

    public static void openWebLink(String key, String[] params) {
        IQController.getInstance().userPressedMenuitem(IQClient.URL_ID, IQController.putUrlKey(key, params));
    }

    public void userPressedMenuitem(Integer nextFuncViewID, Map<Object, Object> linkInfoMap) {
        userPressedMenuitem(nextFuncViewID, linkInfoMap, false);
    }

    private String ACodeForController;
    private String HCodeForController;

    public void userPressedMenuitem(Integer nextFuncViewID, Map<Object, Object> linkInfoMap, boolean fromWebControl) {
        if ((nextFuncViewID == null) || (functionViewMap == null)) {
            return;
        }

        // test: calculate ratio for auto resize
       // detectRatio();

        FunctionView nextFuncView = functionViewMap.get(nextFuncViewID);
        // nextFuncView = null;
        if (nextFuncView == null) {
            nextFuncView = iqClient.createFunctionView(nextFuncViewID);
            if (nextFuncView == null) {
                return;
            }
        }

        String codeForController = null;
        if (curFuncViewAtContentArea != null && !fromWebControl) {
            codeForController = curFuncViewAtContentArea.getCodeForController();
            if (codeForController != null) {
                info.setCode(codeForController);
                if (curFuncViewAtContentArea.isFromAHScreen()) {
                    ACodeForController = codeForController;
                } else {
                    HCodeForController = codeForController;
                }
            }
        }

        int type = nextFuncView.getFunctionViewType();
        switch (type) {
        case FunctionView.EMBED_SCREEN_FUNCTIONVIEW: {
            // if (nextFuncView == curFuncViewAtContentArea) {
            // return;
            // }
            if (nextFuncView.isBelongToFIQ()) {
                mainWindow.setHighlightMenu(nextFuncView.getFunctionViewID());
                mainWindow.displayFunctionView(nextFuncView);

                if (curFuncViewAtContentArea != nextFuncView && curFuncViewAtContentArea != null) {
                    curFuncViewAtContentArea.inactive();
                }
                preFuncViewAtContentArea = curFuncViewAtContentArea;
                curFuncViewAtContentArea = nextFuncView;
                // nextFuncView.active(linkInfoMap);
            } else {
                mediumWindow.displayFunctionView(nextFuncView);
                info.setMiqScreenID(nextFuncView.getFunctionViewID());
                if (curFuncViewAtContentArea != nextFuncView && curFuncViewAtContentArea != null) {
                    curFuncViewAtContentArea.inactive();
                }
                preFuncViewAtContentArea = curFuncViewAtContentArea;
                curFuncViewAtContentArea = nextFuncView;
            }
            currFuncView = curFuncViewAtContentArea;
            break;
        }
        case FunctionView.POPUP_SCREEN_FUNCTIONVIEW: {
            curFuncViewAtPopUpJFrame = nextFuncView;
            currFuncView = curFuncViewAtPopUpJFrame;
            break;
        }
        case FunctionView.POPUP_WEB_FUNCTIONVIEW: {
            break;
        }

        default:
            break;
        }

        Object codeObject = linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
        String code = null;
        if (codeObject != null && (codeObject instanceof String)) {
            code = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);

        }
        if (fromWebControl && info.getCode() != null) {
            linkInfoMap.put(StaticConst.SCREENPARAM_CODE, info.getCode());
        } else if ((code == null || code.trim().equals(""))) {
            // && info.getCode() != null
            // && (nextFuncViewID.equals(IQClient.SINGLE_QUOTE_ID) || nextFuncViewID.equals(IQClient.TRANSACTION_ID) ||
            // nextFuncViewID
            // .equals(IQClient.CHART_ID)) || nextFuncViewID.equals(IQClient.MED_SINGLE_QUOTE_ID) ||
            // nextFuncViewID.equals(IQClient.MED_TRANSACTION_ID) ) {

            // if (codeForController != null
            // && (type == FunctionView.EMBED_SCREEN_FUNCTIONVIEW || nextFuncViewID.equals(IQClient.CHART_ID))) {
            // info.setCode(codeForController);
            // linkInfoMap.put(StaticConst.SCREENPARAM_CODE, codeForController);
            // }
            if (info.getCode() != null && nextFuncView.needTransCode()) {
                // Only need set acode
                if (nextFuncViewID.equals(IQClient.SH_ASHARES_COMP_INFO_ID)
                        || nextFuncViewID.equals(IQClient.SH_ASHARES_QUOTE_ID)
                        || nextFuncViewID.equals(IQClient.SH_ASHARES_TRANS_ID)) {
                    linkInfoMap.put(StaticConst.SCREENPARAM_CODE, ACodeForController);

                } else if (nextFuncViewID.equals(IQClient.CHART_ID) || nextFuncViewID.equals(IQClient.MUTI_QUOTE_ID)) {
                    // Hcode and Acode both can be token to Chart and ChartQuote Screen
                    linkInfoMap.put(StaticConst.SCREENPARAM_CODE, info.getCode());
                } else {
                    // Only need to set hcode
                    linkInfoMap.put(StaticConst.SCREENPARAM_CODE, HCodeForController);
                }

            }
        }
        this.asynTVAndBigChart(nextFuncViewID);
        nextFuncView.active(linkInfoMap); // maybe , there is some problem.

        IQClient.printFocus("***Active the View. " + "\tView=" + nextFuncView.getClass().getSimpleName());

        IQClient.printFocus("===============Begin to handel foucs===========================");
        IQClient.printFocus("Viewtype= " + type + "\tViewID=" + nextFuncViewID + "\tView="
                + nextFuncView.getClass().getSimpleName());

        if (type == FunctionView.POPUP_SCREEN_FUNCTIONVIEW) {
            final FunctionView tempFuncView = nextFuncView;
            if (nextFuncViewID.equals(IQClient.CHART_ID)) {
                // println("start to popup Chart Screen", nextFuncViewID);
            }

            IQClient.printFocus("start to popup  Screen. \t nextFuncViewID= " + nextFuncViewID);

            setFrameToFront(tempFuncView);
            if (nextFuncViewID.equals(IQClient.CHART_ID)) {
                // println("popup Chart Screen finished", nextFuncViewID);
            }

            if (nextFuncViewID.equals(IQClient.SECTOR_ID) || nextFuncViewID.equals(IQClient.SECTOR_ID2)) {
                // println("popup Chart Screen finished", nextFuncViewID);
                IQClient.printFocus("SECTOR screen popup ");
            }

            IQClient.printFocus("popup  Screen finished. \t nextFuncViewID= " + nextFuncViewID + "\tFuncView="
                    + tempFuncView.getClass().getSimpleName());

        } else if (type == FunctionView.EMBED_SCREEN_FUNCTIONVIEW) {
            // comment on 2010-11-17, set focus for every screen
            // mainWindow.requestFocusInWindow();

            // nextFuncView.setFocus();

            // comment on 2010-11-17, set focus for every screen
            // mainWindow.requestFocusInWindow(); //don't know if it work

            // setFrameToFront(nextFuncView);
            // IQClient.printFocus("set mainFrame.toFront for enbedded screen!");
            // IQClient.mainFrame.setVisible(true);
            // IQClient.mainFrame.toFront();
            //
            // IQClient.mainFrame.requestFocus();

            mainWindow.requestFocus();

            IQClient.printFocus("mainWindow.requestFocus....!");

            // boolean result = mainWindow.requestFocusInWindow(); // test by stephen
            // if (result) {
            // IQClient.printFocus("mainWindow has request for Focus!");
            // } else {
            // IQClient.printFocus("ERROR: mainWindow has  request for Focus in vain!");
            // }

            nextFuncView.setFocus();
        }

        IQClient.printFocus("nextFuncView has asked to setFocus ! nextFuncView = "
                + nextFuncView.getClass().getSimpleName());

        IQClient.printFocus("===============End of Handle Foucs===========================");
    }

    private void asynTVAndBigChart(Integer nextFuncViewID) {
        Integer asynId_all[] = new Integer[]{IQClient.CHART_ID,IQClient.TV_MODE_2_ID, IQClient.TV_MODE_3_ID };
        boolean isChart_for_nextFuncViewID = false; 
        for(Integer asynId: asynId_all) {
        	if(asynId == nextFuncViewID) {
        		isChart_for_nextFuncViewID = true;
        		break;
        	}
        }
        if(!isChart_for_nextFuncViewID) {
        	return;
        }
        
        for(Integer asynId: asynId_all) {
        	if(asynId != nextFuncViewID) {
		        FunctionView asynView = functionViewMap.get(asynId);
		      //  if(nextFuncView != null && nextFuncView.isActive()){
		        if(asynView != null){
		        	asynView.inactive();
			        JFrame frame = funcViewIdToFrameMap.get(asynId);
			        if (frame != null && frame.isVisible()) {
			            frame.setVisible(false);
			        }
		        }
        	}
        }
    }

    public void setFocus() {

        if (currFuncView == curFuncViewAtContentArea) {
            mainWindow.requestFocus();
            currFuncView.setFocus();
        } else if (currFuncView == curFuncViewAtPopUpJFrame) {

        }

    }

    public FunctionView getCurFuncViewAtContentArea() {
        return curFuncViewAtContentArea;
    }

    public void userPressedMenuitem(Integer nextFuncViewID) {
        Map map = this.getParamMap(nextFuncViewID);
        userPressedMenuitem(nextFuncViewID, map);
    }

    public void userPressedMenuitem(Integer nextFuncViewID, boolean fromWebControl) {
        Map map = this.getParamMap(nextFuncViewID);
        userPressedMenuitem(nextFuncViewID, map, fromWebControl);
    }

    public void setStartFunctionView(final Integer nextFuncViewID) {
        this.userPressedMenuitem(nextFuncViewID);
    }

    public void backToPrevMenuitem() {
        // if (preFuncViewAtContentArea.getFunctionViewID().equals(IQClient.PORTFOLIO_ID)
        // || preFuncViewAtContentArea.getFunctionViewID().equals(IQClient.BROKER_TRANSACTION_ID)) {

        if (preFuncViewAtContentArea.getFunctionViewID().equals(IQClient.PORTFOLIO_ID)
                || preFuncViewAtContentArea.getFunctionViewID().equals(IQClient.WAR_CBBC_MONITORING_ID)) {
            this.userPressedMenuitem(preFuncViewAtContentArea.getFunctionViewID(), this
                    .getOldParamMap(preFuncViewAtContentArea.getFunctionViewID()));
        } else {
            this.userPressedMenuitem(preFuncViewAtContentArea.getFunctionViewID());
        }
    }

    public void addFunctionViewIntoFrame(final FunctionView funcView) {
        if (funcView != null) {
            final JFrame frame = new JFrame();
            frame.setIconImage(icon.getImage());
            frame.addWindowListener(new WindowAdapter() {
                public void windowClosing(WindowEvent e) {
                    funcView.inactive();
                }
            });
            frame.getContentPane().setLayout(new BorderLayout());
            frame.setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);
            frame.getContentPane().add(BorderLayout.CENTER, funcView.getContentAreaPanel());
            // frame.setSize(680, 600);
            // Dimension screensize = Toolkit.getDefaultToolkit().getScreenSize();
            // int screenWidth = (int) screensize.getWidth();
            // int screenHeight = (int) screensize.getHeight();
            // int popupWidth = 1;
            // int popupHeight = 1;
            // if (funcView.getFunctionViewID().equals(IQClient.CHART_ID)) {
            // popupWidth = 800;
            // popupHeight = 600;
            // } else if (funcView.getFunctionViewID().equals(IQClient.SECTOR_ID)) {
            // popupWidth = 780;
            // popupHeight = 590;
            // } else if (funcView.getFunctionViewID().equals(IQClient.LIMIT_ALARM_REPORT_ID)) {
            // popupWidth = 680;
            // popupHeight = 600;
            // } else if (funcView.getFunctionViewID().equals(IQClient.NEWS_ID)) {
            // popupWidth = 950;
            // popupHeight = 590;
            // }
            // popupWidth = popupWidth + IQClient.H_INSET_WIDTH;
            // popupHeight = popupHeight + IQClient.V_INSET_HEIGHT;
            // int locationX = (screenWidth - popupWidth) / 2;
            // int locationY = (screenHeight - popupHeight) / 2;
            // frame.setSize(popupWidth, popupHeight);
            // frame.setLocation(locationX, locationY);
            funcView.setFrame(frame);
            funcViewIdToFrameMap.put(funcView.getFunctionViewID(), frame);
        }
    }

    public static JFrame getFrameToFront(FunctionView nextFuncView) {
    	JFrame frame = funcViewIdToFrameMap.get((nextFuncView.getFunctionViewID()));
    	return frame;
    }
    
    private void setFrameToFront(FunctionView nextFuncView) {
        JFrame frame = funcViewIdToFrameMap.get((nextFuncView.getFunctionViewID()));
        // println("popup Frame: " + "get screen Frame", nextFuncView);
        if (frame != null) {
            if (!frame.isVisible()) {
                Dimension screensize = Toolkit.getDefaultToolkit().getScreenSize();
                int screenWidth = (int) screensize.getWidth();
                int screenHeight = (int) screensize.getHeight();
                //              int popupWidth = 1;
                //              int popupHeight = 1;
                double popupWidth = 1;
                double popupHeight = 1;

                if (nextFuncView.getFunctionViewID().equals(IQClient.CHART_ID)) {
                    popupWidth = 800;
                    popupHeight = 600;
                } else if (nextFuncView.getFunctionViewID().equals(IQClient.SECTOR_ID)) {
                    popupWidth = 805;
                    popupHeight = 590;
                } else if (nextFuncView.getFunctionViewID().equals(IQClient.LIMIT_ALARM_REPORT_ID)) {
                    popupWidth = 680;
                    popupHeight = 600;
                } else if (nextFuncView.getFunctionViewID().equals(IQClient.NEWS_ID)) {
                    popupWidth = 820;
                    popupHeight = 550;
                } else if (nextFuncView.getFunctionViewID().equals(IQClient.COMPINFO_ID)) {
                    popupWidth = 990;
                    popupHeight = 760;
                } else if (nextFuncView.getFunctionViewID().equals(IQClient.SH_ASHARES_COMP_INFO_ID)) {
                    popupWidth = 990;
                    popupHeight = 760;
                } else if (nextFuncView.getFunctionViewID().equals(IQClient.SH_ASHARES_SECTORE_ID)) {
                    popupWidth = 805;
                    popupHeight = 590;
                } else if (nextFuncView.getFunctionViewID().equals(IQClient.TV_MODE_2_ID) ||
                		nextFuncView.getFunctionViewID().equals(IQClient.TV_MODE_3_ID)) {
                    Dimension fullScreenSize = Toolkit.getDefaultToolkit().getScreenSize();
                    if(fullScreenSize.width <= 1920 && fullScreenSize.height <= 1080){
                        popupWidth = 1024;
                        popupHeight = 768;
                    }else{
                        popupWidth = 1920;
                        popupHeight = 1080;
                    }
                }

                if (monitorRatio > 1 && (!nextFuncView.getFunctionViewID().equals(IQClient.TV_MODE_2_ID)
                		&& !nextFuncView.getFunctionViewID().equals(IQClient.TV_MODE_3_ID)) ) {
                    popupWidth *= monitorRatio;
                    popupHeight *= monitorRatio;
                }

                frame.setSize((int) popupWidth, (int) popupHeight);
                int locationX = (int) (screenWidth - popupWidth) / 2;
                int locationY = (int) (screenHeight - popupHeight) / 2;

                if (locationX < 0)
                    locationX = (int) (100 * monitorRatio);
                if (locationY < 0)
                    locationY = (int) (150 * monitorRatio);

              
                IQClient.print_FrameToFront("in IQController's setFrameToFront(), Ratio=" + monitorRatio + "; Popup Frame: "
                        + "frame Size is (" + (int) popupWidth + "X" + (int) popupHeight + ")");

                // println("popup Frame: " + "frame set Size.", nextFuncView);
                frame.getContentPane().setPreferredSize(new Dimension((int) popupWidth, (int) popupHeight));
                frame.pack();
                // println("popup Frame: " + "frame set Location.", nextFuncView);
                frame.setLocation(locationX, locationY);
                // println("popup Frame: " + "frame set visible.", nextFuncView);
                if (frame.isFocusableWindow())
                    frame.setFocusableWindowState(true);
                if (nextFuncView.getFunctionViewID().equals(IQClient.TV_MODE_2_ID)
                		|| nextFuncView.getFunctionViewID().equals(IQClient.TV_MODE_3_ID)) {
                    frame.setSize((int) popupWidth, (int) popupHeight);
                    Dimension fullScreenSize = Toolkit.getDefaultToolkit().getScreenSize();
                    if(fullScreenSize.width <= 1920 && fullScreenSize.height <= 1080){
                        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
                    }
                }
                frame.setVisible(true);
            }
            if (frame.getState() == Frame.ICONIFIED) {
                // println("popup Frame: " + "frame set State.", nextFuncView);
                frame.setState(Frame.NORMAL);
            }
            // println("popup Frame: " + "frame set toFront.", nextFuncView);
            IQClient.printFocus("popup Frame: " + "frame set toFront. \t frame = " + frame.getClass().getSimpleName());

            frame.toFront();

            // println("popup Frame: " + "frame requestFocus.", nextFuncView);
            frame.requestFocusInWindow();
            nextFuncView.setFocus();
        }
    }

    public Screen getNewsBar() {
        if (mainWindow != null) {
            return mainWindow.getNewsBar();
        } else {
            return null;
        }
    }

    public Screen getIndexBar() {
        if (mainWindow != null) {
            return mainWindow.getIndexBar();
        } else {
            return null;
        }
    }

    public Screen getScreen(Integer nextFuncViewID) {
        if (nextFuncViewID != null) {
            FunctionView view = functionViewMap.get(nextFuncViewID);
            if ((view != null) && (view instanceof Screen)) {
                return (Screen) view;
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    public void windowDeIconified() {
        if (curFuncViewAtContentArea != null) {
            curFuncViewAtContentArea.windowDeIconified();
        }
    }

    public static Map putCode(Integer viewId, String code) {
        Map map = IQController.getInstance().getParamMap(viewId);
        map.put(StaticConst.SCREENPARAM_CODE, code);
        return map;
    }

    public static String getScreenCode(Integer viewId) {
        Map map = IQController.getInstance().getParamMap(viewId);
        Object code = map.get(StaticConst.SCREENPARAM_CODE);
        if (code == null)
            code = "";
        return (String) code;
    }

    public static Map putOption(Integer viewId, Object option) {
        Map map = IQController.getInstance().getParamMap(viewId);
        map.put(StaticConst.SCREENPARAM_OPTION, option);
        return map;
    }

    public static Map putUrlKey(String key, String[] params) {
        Map map = IQController.getInstance().getParamMap(IQClient.URL_ID);
        map.clear();
        map.put(StaticConst.SCREENPARAM_URLKEY, key);
        map.put(StaticConst.SCREENPARAM_URLPARAM, params);
        return map;
    }

    public Map<Object, Object> getParamMap(Integer viewId) {
        Map<Object, Object> map = screenParamMap.get(viewId);
        if (map != null) {
            map.clear();
            return map;
        }
        map = new HashMap<Object, Object>();
        screenParamMap.put(viewId, map);
        return map;
    }

    public Map<Object, Object> getOldParamMap(Integer viewId) {
        Map<Object, Object> map = screenParamMap.get(viewId);
        if (map != null) {
            return map;
        }
        map = new HashMap<Object, Object>();
        screenParamMap.put(viewId, map);
        return map;
    }

    public static Integer[] webFuncViewArray = { IQClient.PROSTICKS_CHART_BASE_ID, IQClient.COMPANY_INFO_ID,
            IQClient.STOCK_SCREENER_ID, IQClient.WARRANT_SCREENER_ID, IQClient.PATTER_SEEKER_ID,
            IQClient.TREND_BREAKER_ID, IQClient.TRADE_DISTRIBUTION_ID, IQClient.BACK_TESTING_ID,
            IQClient.DATA_DOWNLOAD_ID, IQClient.URL_ID, IQClient.CBBC_SCREENER_ID, IQClient.BESTPICK_SCREENER_ID,
            IQClient.RANGE_FINDER_ID, IQClient.PROSTICKS_ICHIMOKU_ID, IQClient.IPO_ID, IQClient.ETF_ID,
            IQClient.CS_Notice_Board_ID, IQClient.ASHARES_CONNECT_EDUCATE_ID, IQClient.CHINA_INDEX_ONLINE,
            IQClient.CHART_GENIE_RT_ID, IQClient.CHART_GENIE_DL_ID};

    public static boolean isWebFuncView(Integer functionViewID) {
        for (Integer i : webFuncViewArray)
            if (i.equals(functionViewID))
                return true;
        return false;
    }

    public synchronized static WebFunctionView createWebFuntionView(Integer functionViewID) {
        WebFunctionView funcView = new WebFunctionView(functionViewID);
        return funcView;
    }

    public void saveCookies() {
        if (ResManager.getInstance().getSystemCfg("Cookie").equals("true")) {
            CookieManager.saveCookies();
        }
    }

    /** ************************************************************************ */

    private MediumWindow mediumWindow = null;

    public MediumWindow getMediumWindow() {
        return mediumWindow;
    }

    public void setMediumWindow(MediumWindow mediumWindow) {
        this.mediumWindow = mediumWindow;
    }

    public void openFullWindow() {
        final JFrame mainFrame = new JFrame();
        mainFrame.setIconImage(icon.getImage());
        this.fiqFrame = mainFrame;
        mainFrame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        mainFrame.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        mainFrame.getContentPane().add(mainWindow, "0, 0");

        Dimension szScn = Toolkit.getDefaultToolkit().getScreenSize();
        Dimension szFrm = new Dimension(IQClient.FIQ_DEFAULT_SIZE.width + IQClient.H_INSET_WIDTH,
                IQClient.FIQ_DEFAULT_SIZE.height + IQClient.V_INSET_HEIGHT);
        mainFrame.setSize(szFrm);
        mainFrame.setLocation((szScn.width - szFrm.width) / 2, (szScn.height - szFrm.height) / 2);
        mainFrame.setVisible(true);

        // final IQClient finalClient = iqClient;
        mainFrame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
            }

            public void windowDeiconified(WindowEvent e) {
            }

            public void windowIconified(WindowEvent e) {
            }
        });
    }

    private JFrame fiqFrame = null;

    public void switchIQMode(int newMode) {
        CookieManager.saveCookies();
        switch (newMode) {
        case IQClient.MIQ_MODE: {
            this.setStartFunctionView(info.getMiqScreenID());

            fiqFrame.dispose();
            TableLayout.setMIQ(true);
            Container c = IQClient.getInstance().getContentPane();
            c.removeAll();
            IQClient.getInstance().getIqController().getMediumWindow().getNewsBar().active("");
            IQClient.getInstance().getIqController().getMediumWindow().setMenuBarAlign(
                                                                                       IQClient.getInstance()
                                                                                               .getMiqMenuBarAlign());
            c.add(IQClient.getInstance().getIqController().getMediumWindow(), "0, 0");
            ((JComponent) c).revalidate();
            c.repaint();
            break;
        }
        case IQClient.FIQ_MODE: {
            this.setStartFunctionView(IQClient.SINGLE_QUOTE_ID);

            final JFrame mainFrame = new JFrame();
            // IQClient.getInstance().setMainWindow(mainFrame);
            mainFrame.setIconImage(icon.getImage());
            this.fiqFrame = mainFrame;
            mainFrame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
            mainFrame.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
            mainFrame.getContentPane().add(mainWindow, "0, 0");
            mainFrame.setVisible(true);
            int w = mainFrame.getInsets().left + mainFrame.getInsets().right;
            int h = mainFrame.getInsets().top + mainFrame.getInsets().bottom;
            IQClient.H_INSET_WIDTH = w;
            IQClient.V_INSET_HEIGHT = h;

            Dimension szScn = Toolkit.getDefaultToolkit().getScreenSize();
            Dimension szFrm = new Dimension((int)(IQClient.IQCLIENT_STANDARD_WIDTH * IQController.monitorRatio) + IQClient.H_INSET_WIDTH,
                    (int)(IQClient.IQCLIENT_STANDARD_HEIGHT * IQController.monitorRatio)  + IQClient.V_INSET_HEIGHT);
            
            mainFrame.setSize(szFrm);
            
            int locationX = (szScn.width - szFrm.width) / 2;
            int locationY = (szScn.height - szFrm.height) / 2;
            
            if(locationX < 0){
            	locationX = 20;
            }
            
            if(locationY < 0){
            	locationY = 10;
            }
            
            mainFrame.setLocation( locationX, locationY);
            
            IQClient.getInstance().getIqController().getMediumWindow().getNewsBar().inactive();
            
            mainFrame.addComponentListener(new java.awt.event.ComponentAdapter() {
                public void componentResized(java.awt.event.ComponentEvent evt) {
                    double xRatio = 1.0;
                    double yRatio = 1.0;

                    xRatio = ((JFrame)(evt.getSource())).getWidth() / (double)IQClient.IQCLIENT_STANDARD_WIDTH;
                    yRatio = ((JFrame)(evt.getSource())).getHeight() / (double)IQClient.IQCLIENT_STANDARD_HEIGHT;
                    IQController.embedIQRatio = xRatio < yRatio ? xRatio : yRatio;
//                                    
//	                if(IQClient.startFromMIQ){
//    	            	IQController.embedIQRatio = 1.0;
//        	        }
                    
                    IQClient.print_resize("pop-up Full IQClient calc ratio=" + IQController.embedIQRatio);
                }
            });
            
            
            mainFrame.addWindowListener(new WindowAdapter() {
                public void windowClosing(WindowEvent e) {
                    System.out.println("windowClosing");
                    IQController.getInstance().switchIQMode(IQClient.MIQ_MODE);
                }

                public void windowDeiconified(WindowEvent e) {
                }

                public void windowIconified(WindowEvent e) {
                }
            });

            break;
        }
        default:
            break;
        }
        
        ((Screen) IQClient.getInstance().getIqController().getCurFuncViewAtContentArea()).setFocus();
        
        iqMode = newMode;
        
        
        calculateEmbedIQRatio();// Added by Rocky 
    }
    
    public static void calculateEmbedIQRatio() {
    	MainWindow  mainWindow = IQClient.getInstance().getMainWindow();
    	
        double xRatio = 1.0;
        double yRatio = 1.0;

        xRatio = mainWindow.getWidth() / (double)IQClient.IQCLIENT_STANDARD_WIDTH;
        yRatio = mainWindow.getHeight() / (double)IQClient.IQCLIENT_STANDARD_HEIGHT;
        
        
        IQController.embedIQRatio = xRatio < yRatio ? xRatio : yRatio;
        
        if(IQClient.MIQ_MODE == IQController.getInstance().getIQMode()){
        	IQController.embedIQRatio = 1.0;
        }
        
        mainWindow.invalidate();
        mainWindow.repaint();
        
        IQClient.print_resize("------ IQClient calc ratio=" + IQController.embedIQRatio);
        
    }
    
    public ControllerInfo getControllerInfo() {
        return info;
    }

    public void setActiveStock(String code) {
        info.setCode(code);
        HCodeForController = code;
    }

    private int iqMode;

    public void setIQMode(int iqMode) {
        this.iqMode = iqMode;
    }

    public int getIQMode() {
        return iqMode;
    }
    /** ************************************************************************ */
}

/**
 * It keeps the info for the screen, code and other info in miq and fiq
 * 
 * @classname : ControllerInfo.java
 * @author : chris
 * @version :
 * @data : 2011-5-13
 */
class ControllerInfo {

    private String code;
    private int miqScreenID = IQClient.MED_SINGLE_QUOTE_ID;;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public int getMiqScreenID() {
        return miqScreenID;
    }

    public void setMiqScreenID(int miqScreenID) {
        this.miqScreenID = miqScreenID;
    }

}
