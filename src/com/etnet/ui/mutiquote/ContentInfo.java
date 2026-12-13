package com.etnet.ui.mutiquote;

import java.awt.Image;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.Icon;
import javax.swing.ImageIcon;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.TableLayout;


public class ContentInfo {
    public static final int QUOTE = 0;
    public static final int NEWS = 1;
    public static final int CHART = 2;
    public static final int PORTFOLIO = 3;
    public static final int FUTURE = 4;
    public static final int WARRANT_MONITOR = 5;
    public static final int CBBC_MONITOR = 6;
    public static final int TOP_RANK = 7;
    public static final int CHART_QUOTE = 8;
    public static final int SHHK_TOP_RANK = 9;
    private static Map<Integer, Icon> featureIdIconMap = new HashMap<Integer, Icon>();
    private static Map<Integer, String> featureIdNameMap_TC = new HashMap<Integer, String>();
    private static Map<Integer, String> featureIdNameMap_SC = new HashMap<Integer, String>();
    private static Map<Integer, String> featureIdNameMap_EN = new HashMap<Integer, String>();
    private static Map<Integer, List<Integer>> viewTypeFeatureListMap = new HashMap<Integer, List<Integer>>();

    private String leftTopCode = "2008";
    private String rightTopCode = "2008";
    private String leftBottomCode = "2008";
    private String rightBottomCode = "2008";

    private Vector leftTopVector;
    private Vector rightTopVector;
    private Vector leftBottomVector;
    private Vector rightBottomVector;

    private boolean leftTopLocked = false;
    private boolean rightTopLocked = false;
    private boolean leftBottomLocked = false;
    private boolean rightBottomLocked = false;

    private Integer leftTopFeatureID = ContentInfo.QUOTE;
    private Integer rightTopFeatureID = ContentInfo.QUOTE;
    private Integer leftBottomFeatureID = ContentInfo.QUOTE;
    private Integer rightBottomFeatureID = ContentInfo.QUOTE;

    static {
    	double autoResizeRatio = IQController.monitorRatio;
        autoResizeRatio = IQController.embedIQRatio;
        
    	ImageIcon QUOTE_1 =new ImageIcon();
    	ImageIcon QUOTE_2 =new ImageIcon();
    	QUOTE_1= ResManager.getIcon(StaticConst.ICON_LINK_QUOTE);
    	QUOTE_2. setImage(QUOTE_1.getImage()
                .getScaledInstance(Math.max((int) (QUOTE_1.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (QUOTE_1.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
    
    	ImageIcon NEWS_1 =new ImageIcon();
    	ImageIcon NEWS_2 =new ImageIcon();
    	NEWS_1=ResManager.getIcon(StaticConst.ICON_LINK_NEWS);
    	NEWS_2. setImage(NEWS_1.getImage()
                .getScaledInstance(Math.max((int) (NEWS_1.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (NEWS_1.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
    	ImageIcon CHART_1 =new ImageIcon();
    	ImageIcon CHART_2 =new ImageIcon();
    	CHART_1=ResManager.getIcon(StaticConst.ICON_LINK_CHART);
    	CHART_2. setImage(CHART_1.getImage()
                .getScaledInstance(Math.max((int) (CHART_1.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (CHART_1.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
    	ImageIcon PORTFOLIO_1 =new ImageIcon();
    	ImageIcon PORTFOLIO_2 =new ImageIcon();
    	PORTFOLIO_1=ResManager.getIcon(StaticConst.ICON_LINK_PORTFOLIO);
    	PORTFOLIO_2. setImage(PORTFOLIO_1.getImage()
                .getScaledInstance(Math.max((int) (PORTFOLIO_1.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (PORTFOLIO_1.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
    	ImageIcon FUTURE_1 =new ImageIcon();
    	ImageIcon FUTURE_2 =new ImageIcon();
    	FUTURE_1=ResManager.getIcon(StaticConst.ICON_LINK_FUTURE);
    	FUTURE_2. setImage(FUTURE_1.getImage()
                .getScaledInstance(Math.max((int) (FUTURE_1.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (FUTURE_1.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
    	ImageIcon WARRANT_MONITOR_1 =new ImageIcon();
    	ImageIcon WARRANT_MONITOR_2 =new ImageIcon();
    	WARRANT_MONITOR_1=ResManager.getIcon(StaticConst.ICON_LINK_WARRANT);
    	WARRANT_MONITOR_2. setImage(WARRANT_MONITOR_1.getImage()
                .getScaledInstance(Math.max((int) (WARRANT_MONITOR_1.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (WARRANT_MONITOR_1.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
    	ImageIcon CBBC_MONITOR_1 =new ImageIcon();
    	ImageIcon CBBC_MONITOR_2 =new ImageIcon();
    	CBBC_MONITOR_1=ResManager.getIcon(StaticConst.ICON_LINK_CBBC);
    	CBBC_MONITOR_2. setImage(CBBC_MONITOR_1.getImage()
                .getScaledInstance(Math.max((int) (CBBC_MONITOR_1.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (CBBC_MONITOR_1.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
    	ImageIcon TOP_RANK_1 =new ImageIcon();
    	ImageIcon TOP_RANK_2 =new ImageIcon();
    	TOP_RANK_1=ResManager.getIcon(StaticConst.ICON_LINK_TOP50);
    	TOP_RANK_2. setImage(TOP_RANK_1.getImage()
                .getScaledInstance(Math.max((int) (TOP_RANK_1.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (TOP_RANK_1.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
    	ImageIcon SHHK_TOP_RANK_1 =new ImageIcon();
    	ImageIcon SHHK_TOP_RANK_2 =new ImageIcon();
    	SHHK_TOP_RANK_1=ResManager.getIcon(StaticConst.ICON_LINK_ASHARETOP50);
    	SHHK_TOP_RANK_2. setImage(SHHK_TOP_RANK_1.getImage()
                .getScaledInstance(Math.max((int) (SHHK_TOP_RANK_1.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (SHHK_TOP_RANK_1.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));

 
    	
        featureIdIconMap.put(QUOTE, QUOTE_2);
        featureIdIconMap.put(NEWS, NEWS_2);
        featureIdIconMap.put(CHART, CHART_2);
        featureIdIconMap.put(PORTFOLIO, PORTFOLIO_2);
        featureIdIconMap.put(FUTURE, FUTURE_2);
        featureIdIconMap.put(WARRANT_MONITOR, WARRANT_MONITOR_2);
        featureIdIconMap.put(CBBC_MONITOR, CBBC_MONITOR_2);
        featureIdIconMap.put(TOP_RANK, TOP_RANK_2);
        featureIdIconMap.put(SHHK_TOP_RANK, SHHK_TOP_RANK_2);

        featureIdNameMap_TC.put(QUOTE, ResManager.getText("MutiQuoteScreen.FeatureOption_Quote", ResManager.TC));
        featureIdNameMap_TC.put(NEWS, ResManager.getText("MutiQuoteScreen.FeatureOption_News", ResManager.TC));
        featureIdNameMap_TC.put(CHART, ResManager.getText("MutiQuoteScreen.FeatureOption_Chart", ResManager.TC));
        featureIdNameMap_TC
                .put(PORTFOLIO, ResManager.getText("MutiQuoteScreen.FeatureOption_Portfolio", ResManager.TC));
        featureIdNameMap_TC.put(FUTURE, ResManager.getText("MutiQuoteScreen.FeatureOption_Futrue", ResManager.TC));
        featureIdNameMap_TC.put(WARRANT_MONITOR, ResManager.getText("MutiQuoteScreen.FeatureOption_WarrantMonitoring",
                                                                    ResManager.TC));
        featureIdNameMap_TC.put(CBBC_MONITOR, ResManager.getText("MutiQuoteScreen.FeatureOption_CBBCMonitoring",
                                                                 ResManager.TC));
        featureIdNameMap_TC
                .put(TOP_RANK, ResManager.getText("MutiQuoteScreen.FeatureOption_TopRanking", ResManager.TC));
        featureIdNameMap_TC.put(SHHK_TOP_RANK, ResManager.getText("MutiQuoteScreen.FeatureOption_AShareTopRanking",
                                                                  ResManager.TC));

        featureIdNameMap_SC.put(QUOTE, ResManager.getText("MutiQuoteScreen.FeatureOption_Quote", ResManager.SC));
        featureIdNameMap_SC.put(NEWS, ResManager.getText("MutiQuoteScreen.FeatureOption_News", ResManager.SC));
        featureIdNameMap_SC.put(CHART, ResManager.getText("MutiQuoteScreen.FeatureOption_Chart", ResManager.SC));
        featureIdNameMap_SC
                .put(PORTFOLIO, ResManager.getText("MutiQuoteScreen.FeatureOption_Portfolio", ResManager.SC));
        featureIdNameMap_SC.put(FUTURE, ResManager.getText("MutiQuoteScreen.FeatureOption_Futrue", ResManager.SC));
        featureIdNameMap_SC.put(WARRANT_MONITOR, ResManager.getText("MutiQuoteScreen.FeatureOption_WarrantMonitoring",
                                                                    ResManager.SC));
        featureIdNameMap_SC.put(CBBC_MONITOR, ResManager.getText("MutiQuoteScreen.FeatureOption_CBBCMonitoring",
                                                                 ResManager.SC));
        featureIdNameMap_SC
                .put(TOP_RANK, ResManager.getText("MutiQuoteScreen.FeatureOption_TopRanking", ResManager.SC));

        featureIdNameMap_SC.put(SHHK_TOP_RANK, ResManager.getText("MutiQuoteScreen.FeatureOption_AShareTopRanking",
                                                                  ResManager.SC));

        featureIdNameMap_EN.put(QUOTE, ResManager.getText("MutiQuoteScreen.FeatureOption_Quote", ResManager.ENG));
        featureIdNameMap_EN.put(NEWS, ResManager.getText("MutiQuoteScreen.FeatureOption_News", ResManager.ENG));
        featureIdNameMap_EN.put(CHART, ResManager.getText("MutiQuoteScreen.FeatureOption_Chart", ResManager.ENG));
        featureIdNameMap_EN.put(PORTFOLIO, ResManager
                .getText("MutiQuoteScreen.FeatureOption_Portfolio", ResManager.ENG));
        featureIdNameMap_EN.put(FUTURE, ResManager.getText("MutiQuoteScreen.FeatureOption_Futrue", ResManager.ENG));
        featureIdNameMap_EN.put(WARRANT_MONITOR, ResManager.getText("MutiQuoteScreen.FeatureOption_WarrantMonitoring",
                                                                    ResManager.ENG));
        featureIdNameMap_EN.put(CBBC_MONITOR, ResManager.getText("MutiQuoteScreen.FeatureOption_CBBCMonitoring",
                                                                 ResManager.ENG));
        featureIdNameMap_EN.put(TOP_RANK, ResManager
                .getText("MutiQuoteScreen.FeatureOption_TopRanking", ResManager.ENG));

        featureIdNameMap_EN.put(SHHK_TOP_RANK, ResManager.getText("MutiQuoteScreen.FeatureOption_AShareTopRanking",
                                                                  ResManager.ENG));
        List<Integer> horizontalFeatureList = new ArrayList<Integer>();
        horizontalFeatureList.add(QUOTE);
        horizontalFeatureList.add(CHART);
        horizontalFeatureList.add(NEWS);
        horizontalFeatureList.add(PORTFOLIO);
        horizontalFeatureList.add(WARRANT_MONITOR);
        horizontalFeatureList.add(CBBC_MONITOR);
        horizontalFeatureList.add(TOP_RANK);
        if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
            horizontalFeatureList.add(SHHK_TOP_RANK);
        }
        if (getFutureRight()) {
            horizontalFeatureList.add(FUTURE);
        }

        List<Integer> verticalFeatureList = new ArrayList<Integer>();
        verticalFeatureList.add(QUOTE);
        verticalFeatureList.add(CHART);
        verticalFeatureList.add(PORTFOLIO);
        verticalFeatureList.add(WARRANT_MONITOR);
        verticalFeatureList.add(CBBC_MONITOR);
        verticalFeatureList.add(TOP_RANK);
        if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
            verticalFeatureList.add(SHHK_TOP_RANK);
        }

        List<Integer> quarterFeatureList = new ArrayList<Integer>();
        quarterFeatureList.add(QUOTE);
        quarterFeatureList.add(CHART);
        quarterFeatureList.add(NEWS);
        quarterFeatureList.add(PORTFOLIO);
        quarterFeatureList.add(WARRANT_MONITOR);
        quarterFeatureList.add(CBBC_MONITOR);
        quarterFeatureList.add(TOP_RANK);
        if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
            quarterFeatureList.add(SHHK_TOP_RANK);
        }
        if (getFutureRight()) {
            quarterFeatureList.add(FUTURE);
        }

        viewTypeFeatureListMap.put(IQViewPort.HORIZONTAL_VIEW_PORT, horizontalFeatureList);
        viewTypeFeatureListMap.put(IQViewPort.VERTICAL_VIEW_PORT, verticalFeatureList);
        viewTypeFeatureListMap.put(IQViewPort.QUARTER_VIEW_PORT, quarterFeatureList);
    }

    public static boolean getFutureRight() {
        return IQClient.getInstance().getAccessRightController().hasFutureDisRight();
    }

    public String getSecCode(int position) {
        switch (position) {
        case IQViewPort.LEFT_TOP_POSITION: {
            return leftTopCode;
        }
        case IQViewPort.RIGHT_TOP_POSITION: {
            return rightTopCode;
        }
        case IQViewPort.LEFT_BOTTOM_POSITION: {
            return leftBottomCode;
        }
        case IQViewPort.RIGHT_BOTTOM_POSITION: {
            return rightBottomCode;
        }
        default: {
            return null;
        }
        }
    }

    public void setSecCode(int position, String secCode) {
        switch (position) {
        case IQViewPort.LEFT_TOP_POSITION: {
            leftTopCode = secCode;
            break;
        }
        case IQViewPort.RIGHT_TOP_POSITION: {
            rightTopCode = secCode;
            break;
        }
        case IQViewPort.LEFT_BOTTOM_POSITION: {
            leftBottomCode = secCode;
            break;
        }
        case IQViewPort.RIGHT_BOTTOM_POSITION: {
            rightBottomCode = secCode;
            break;
        }
        default: {
        }
        }
    }

    public void setComboxHistoryVector(int position, Vector vector) {
        switch (position) {
        case IQViewPort.LEFT_TOP_POSITION: {
            leftTopVector = vector;
            break;
        }
        case IQViewPort.RIGHT_TOP_POSITION: {
            rightTopVector = vector;
            break;
        }
        case IQViewPort.LEFT_BOTTOM_POSITION: {
            leftBottomVector = vector;
            break;
        }
        case IQViewPort.RIGHT_BOTTOM_POSITION: {
            rightBottomVector = vector;
            break;
        }
        default: {
        }
        }
    }

    public Vector getComboxHistoryVector(int position) {
        switch (position) {
        case IQViewPort.LEFT_TOP_POSITION: {
            return leftTopVector;
        }
        case IQViewPort.RIGHT_TOP_POSITION: {
            return rightTopVector;
        }
        case IQViewPort.LEFT_BOTTOM_POSITION: {
            return leftBottomVector;
        }
        case IQViewPort.RIGHT_BOTTOM_POSITION: {
            return rightBottomVector;
        }
        default: {
            return null;
        }
        }
    }

    public boolean getLockedFlag(int position) {
        switch (position) {
        case IQViewPort.LEFT_TOP_POSITION: {
            return leftTopLocked;
        }
        case IQViewPort.RIGHT_TOP_POSITION: {
            return rightTopLocked;
        }
        case IQViewPort.LEFT_BOTTOM_POSITION: {
            return leftBottomLocked;
        }
        case IQViewPort.RIGHT_BOTTOM_POSITION: {
            return rightBottomLocked;
        }
        default: {
            return false;
        }
        }
    }

    public void setLockedFlag(int position, boolean lockedFlag) {
        switch (position) {
        case IQViewPort.LEFT_TOP_POSITION: {
            leftTopLocked = lockedFlag;
            break;
        }
        case IQViewPort.RIGHT_TOP_POSITION: {
            rightTopLocked = lockedFlag;
            break;
        }
        case IQViewPort.LEFT_BOTTOM_POSITION: {
            leftBottomLocked = lockedFlag;
            break;
        }
        case IQViewPort.RIGHT_BOTTOM_POSITION: {
            rightBottomLocked = lockedFlag;
            break;
        }
        default: {
            break;
        }
        }
    }

    public void setLockedFlag(int position, Integer i) {
        boolean lockedFlag = false;
        if (i != null) {
            if (i == 0) {
                lockedFlag = false;
            } else if (i == 1) {
                lockedFlag = true;
            }
        }

        switch (position) {
        case IQViewPort.LEFT_TOP_POSITION: {
            leftTopLocked = lockedFlag;
            break;
        }
        case IQViewPort.RIGHT_TOP_POSITION: {
            rightTopLocked = lockedFlag;
            break;
        }
        case IQViewPort.LEFT_BOTTOM_POSITION: {
            leftBottomLocked = lockedFlag;
            break;
        }
        case IQViewPort.RIGHT_BOTTOM_POSITION: {
            rightBottomLocked = lockedFlag;
            break;
        }
        default: {
            break;
        }
        }
    }

    public Integer getFeatureID(int position) {
        switch (position) {
        case IQViewPort.LEFT_TOP_POSITION: {
            return leftTopFeatureID;
        }
        case IQViewPort.RIGHT_TOP_POSITION: {
            return rightTopFeatureID;
        }
        case IQViewPort.LEFT_BOTTOM_POSITION: {
            return leftBottomFeatureID;
        }
        case IQViewPort.RIGHT_BOTTOM_POSITION: {
            return rightBottomFeatureID;
        }
        default: {
            return null;
        }
        }
    }

    public void setFeatureID(int position, Integer featureID) {
        switch (position) {
        case IQViewPort.LEFT_TOP_POSITION: {
            leftTopFeatureID = featureID;
            break;
        }
        case IQViewPort.RIGHT_TOP_POSITION: {
            rightTopFeatureID = featureID;
            break;
        }
        case IQViewPort.LEFT_BOTTOM_POSITION: {
            leftBottomFeatureID = featureID;
            break;
        }
        case IQViewPort.RIGHT_BOTTOM_POSITION: {
            rightBottomFeatureID = featureID;
            break;
        }
        default: {
            break;
        }
        }
    }

    public static Map<Integer, String> getFeatureIdNameMap() {
        // return featureIdNameMap;

        switch (ResManager.getLanguage()) {
        case ResManager.TC:
            return featureIdNameMap_TC;
        case ResManager.SC:
            return featureIdNameMap_SC;
        case ResManager.ENG:
            return featureIdNameMap_EN;
        default:
            return featureIdNameMap_TC;
        }
    }

    public static Icon getFeatureIcon(Integer featureID) {
        return featureIdIconMap.get(featureID);
    }

    public static Map<Integer, List<Integer>> getViewTypeFeatureListMap() {
        return viewTypeFeatureListMap;
    }

    public ContentInfo copyInfo(ContentInfo info) {
        this.setSecCode(IQViewPort.LEFT_TOP_POSITION, info.getSecCode(IQViewPort.LEFT_TOP_POSITION));
        this.setSecCode(IQViewPort.RIGHT_TOP_POSITION, info.getSecCode(IQViewPort.RIGHT_TOP_POSITION));
        this.setSecCode(IQViewPort.LEFT_BOTTOM_POSITION, info.getSecCode(IQViewPort.LEFT_BOTTOM_POSITION));
        this.setSecCode(IQViewPort.RIGHT_BOTTOM_POSITION, info.getSecCode(IQViewPort.RIGHT_BOTTOM_POSITION));
        this.setLockedFlag(IQViewPort.LEFT_TOP_POSITION, info.getLockedFlag(IQViewPort.LEFT_TOP_POSITION));
        this.setLockedFlag(IQViewPort.RIGHT_TOP_POSITION, info.getLockedFlag(IQViewPort.RIGHT_TOP_POSITION));
        this.setLockedFlag(IQViewPort.LEFT_BOTTOM_POSITION, info.getLockedFlag(IQViewPort.LEFT_BOTTOM_POSITION));
        this.setLockedFlag(IQViewPort.RIGHT_BOTTOM_POSITION, info.getLockedFlag(IQViewPort.RIGHT_BOTTOM_POSITION));
        this.setFeatureID(IQViewPort.LEFT_TOP_POSITION, info.getFeatureID(IQViewPort.LEFT_TOP_POSITION));
        this.setFeatureID(IQViewPort.RIGHT_TOP_POSITION, info.getFeatureID(IQViewPort.RIGHT_TOP_POSITION));
        this.setFeatureID(IQViewPort.LEFT_BOTTOM_POSITION, info.getFeatureID(IQViewPort.LEFT_BOTTOM_POSITION));
        this.setFeatureID(IQViewPort.RIGHT_BOTTOM_POSITION, info.getFeatureID(IQViewPort.RIGHT_BOTTOM_POSITION));

        return this;
    }
}
