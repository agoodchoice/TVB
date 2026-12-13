package com.etnet.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.etnet.ui.ResManager;
import com.etnet.ui.comm.FunctionView;

public class AccessRightController {
    private static boolean popupPermission = false;
    private String[] accessRightList = null;
    private List<Integer> specialAccessRightList = new ArrayList<Integer>();
    private static boolean allMenuEnable = false;
    // A-share accessRight(Send the request to get A-share code list,PY search etc)
    private boolean haveSZShareAccessRight = false;
    private boolean haveSHShareAccessRight = false;
    // A-share Common accessRight(Chart, Limit Alarm, Portfolio etc)
    // private boolean haveAshareRight_Common = false;
    private boolean isTVB_Mode = false;
    private boolean isTVB3_Mode = false;
    private boolean isChartGenie = false;

    private static AccessRightController accessRightController;

    private static String[] SH_MOD_ID = new String[] { IQClient.SH_ASHARES_COMM_ID.toString(),
            IQClient.SH_ASHARES_QUOTE_ID.toString(), IQClient.SH_ASHARES_TRANS_ID.toString(),
            IQClient.SH_ASHARES_SECTORE_ID.toString(), IQClient.SH_ASHARES_COMP_INFO_ID.toString(),
            IQClient.SH_ASHARES_SECURITY_LIST_ID.toString() };

    private static String[] SZ_MOD_ID = new String[] { IQClient.SZ_ASHARES_COMM_ID.toString(),
            IQClient.SZ_ASHARES_QUOTE_ID.toString(), IQClient.SZ_ASHARES_TRANS_ID.toString(),
            IQClient.SZ_ASHARES_SECTORE_ID.toString(), IQClient.SZ_ASHARES_COMP_INFO_ID.toString(),
            IQClient.SZ_ASHARES_SECURITY_LIST_ID.toString() };

    private static String[] PROSTICK_MOD_ID = new String[] { IQClient.PROSTICKS_CHART_BASE_ID.toString(),
            IQClient.PROSTICKS_CHART_ADVANCE_ID.toString(), IQClient.WARRANT_SCREENER_ID.toString(),
            IQClient.PROSTICKS_ICHIMOKU_ID.toString(), IQClient.CBBC_SCREENER_ID.toString(),
            IQClient.BESTPICK_SCREENER_ID.toString(),  
            IQClient.RANGE_FINDER_ID.toString(),  IQClient.PATTER_SEEKER_ID.toString(),
            IQClient.TREND_BREAKER_ID.toString(), IQClient.TRADE_DISTRIBUTION_ID.toString(),
            IQClient.BACK_TESTING_ID.toString() ,  
            IQClient.DATA_DOWNLOAD_ID.toString(),  IQClient.BESTPICK_SCREENER_ID.toString(),
            IQClient.RANGE_FINDER_ID.toString(), 
    };
    
    
    private AccessRightController() {

    }

    public static AccessRightController getInstance() {
        String flag = ResManager.getInstance().getSystemCfg("AllMenuEnable");

        if (accessRightController == null) {
            accessRightController = new AccessRightController();
            if ((flag != null) && (flag.equalsIgnoreCase("true"))) {
                allMenuEnable = true;
                AccessRightController.getInstance().setChartGenie(true);
            }

        }
        return accessRightController;
    }

    private boolean IShaveSHAShareMod(String[] accessRightList) {
        boolean haveSHAShareMod = false;
        
//        String[] modID = new String[] { IQClient.SH_ASHARES_COMM_ID.toString(),
//                IQClient.SH_ASHARES_QUOTE_ID.toString(), IQClient.SH_ASHARES_TRANS_ID.toString(),
//                IQClient.SH_ASHARES_SECTORE_ID.toString(), IQClient.SH_ASHARES_COMP_INFO_ID.toString(),
//                IQClient.SH_ASHARES_SECURITY_LIST_ID.toString() };
        

        for (int i = 0; i < SH_MOD_ID.length && !haveSHAShareMod; i++) {
        	
            haveSHAShareMod = (Arrays.binarySearch(accessRightList, SH_MOD_ID[i]) >= 0);
        }
        
        return haveSHAShareMod;
    }

    private boolean IShaveSZAShareMod(String[] accessRightList) {
        boolean haveSZAShareMod = false;

//        String[] modID = new String[] { IQClient.SZ_ASHARES_COMM_ID.toString(),
//                IQClient.SZ_ASHARES_QUOTE_ID.toString(), IQClient.SZ_ASHARES_TRANS_ID.toString(),
//                IQClient.SZ_ASHARES_SECTORE_ID.toString(), IQClient.SZ_ASHARES_COMP_INFO_ID.toString(),
//                IQClient.SZ_ASHARES_SECURITY_LIST_ID.toString() };

        for (int i = 0; i < SZ_MOD_ID.length && !haveSZAShareMod; i++) {
            haveSZAShareMod = (Arrays.binarySearch(accessRightList, SZ_MOD_ID[i]) >= 0);
        }
        
        return haveSZAShareMod;
    }

    public void setAccessRight(String[] accessRightList) {

        // allMenuEnable = false;

        // Test have SH access right ONLY
        // accessRightList = new String[] { "500", "501", "502", "503", "504", "505", "506", "507", "508", "509", "510",
        // "511", "512", "513", "515", "516", "517", "518", "519", "520", "521", "522", "523", "524", "525", "527",
        // "528", "529", "530", "531", "532", "533", "534", "536", "537", "538", "539", "541", "542", "543", "544",
        // "545", "546", "547", "548", "549", "550", "560", "561", "562", "563", "564", "565", "566", "567", "568",
        // "571" };
        // 563 ~ 568 SH AShare Screen

        // Test have SZ access right ONLY
        // accessRightList = new String[] { "500", "501", "502", "503", "504", "505", "506", "507", "508", "509", "510",
        // "511", "512", "513", "515", "516", "517", "518", "519", "520", "521", "522", "523", "524", "525",
        // "527", "528", "529", "530", "531", "532", "533", "534", "536", "537", "538", "539", "541", "542",
        // "543", "544", "545", "546", "547", "548", "549", "550", "560", "561", "562", "663", "664", "665",
        // "666", "667", "668", "571" };
        // 663 ~ 668 SZ AShare Screen

        // Test have Both SH & SZ access right
        // accessRightList = new String[] { "500", "501", "502", "503", "504", "505", "506", "507", "508", "509", "510",
        // "511", "512", "513", "515", "516", "517", "518", "519", "520", "521", "522", "523", "524", "525", "527",
        // "528", "529", "530", "531", "532", "533", "534", "536", "537", "538", "539", "541", "542", "543", "544",
        // "545", "546", "547", "548", "549", "550", "560", "561", "562", "563", "564", "565", "566", "567", "568",
        // "663", "664", "665", "666", "667", "668", "571" };

        // Test have NO SH & SZ Both access right
        // accessRightList = new String[] { "500", "501", "502", "503", "504", "505", "506", "507", "508", "509", "510",
        // "511", "512", "513", "515", "516", "517", "518", "519", "520", "521", "522", "523", "524", "525", "527",
        // "528", "529", "530", "531", "532", "533", "534", "536", "537", "538", "539", "541", "542", "543", "544",
        // "545", "546", "547", "548", "549", "550", "560", "561", "562", "571" };


        this.accessRightList = accessRightList;

        if (accessRightList != null) {
            Arrays.sort(accessRightList);
        }
        
//        if(Parameters.isTestModel) {
//        	List<String> tempArrayList= Arrays.asList(accessRightList);
//        	
//        	if(this.isHaveSHShareAccessRight() || allMenuEnable) {
//        		for(int i=0; i< SH_MOD_ID.length; i++) {
//        			String mod  = SH_MOD_ID[i];
//        			if(Arrays.binarySearch(accessRightList, mod) < 0) {
//        				tempArrayList.add(mod);
//        			}
//        		}
//        	}else {
//        		for(int i=0; i< SH_MOD_ID.length; i++) {
//        			String mod  = SH_MOD_ID[i];
//        			int index  =Arrays.binarySearch(accessRightList, mod);
//        			if(index > 0) {
//        				tempArrayList.remove(index);
//        			}
//        		}
//        	}
//        	
//        	if(this.isHaveSZShareAccessRight() || allMenuEnable) {
//        		for(int i=0; i< SZ_MOD_ID.length; i++) {
//        			String mod  = SZ_MOD_ID[i];
//        			if(Arrays.binarySearch(accessRightList, mod) < 0) {
//        				tempArrayList.add(mod);
//        			}
//        		}
//        	}else {
//        		for(int i=0; i< SZ_MOD_ID.length; i++) {
//        			String mod  = SZ_MOD_ID[i];
//        			if(Arrays.binarySearch(accessRightList, mod) > 0) {
//        				tempArrayList.remove(mod);
//        			}
//        		}
//        	}
//        	
//        	if(allMenuEnable) {
//     			if(Arrays.binarySearch(accessRightList, IQClient.TVB_CHART_ID.toString()) < 0) {
//    				tempArrayList.add(IQClient.TVB_CHART_ID.toString());
//    			}
//        	}else {
//     			if(Arrays.binarySearch(accessRightList, IQClient.TVB_CHART_ID.toString()) > 0) {
//    				tempArrayList.remove(IQClient.TVB_CHART_ID.toString());
//    			}
//        	}
//        	
//        	this.accessRightList =  (String[]) tempArrayList.toArray(); 
//        }
        
        if (allMenuEnable) {
            this.setHaveSHShareAccessRight(true);
            this.setHaveSZShareAccessRight(true);
            this.setTVB_Mode(true);
            this.setTVB3_Mode(true);
            // this.setHaveAshareRight_Common(true);
        } else {
        	if(!Parameters.isTestModel) {
	            this.setHaveSHShareAccessRight(IShaveSHAShareMod(accessRightList));
	            this.setHaveSZShareAccessRight(IShaveSZAShareMod(accessRightList));
	            this.setTVB_Mode((Arrays.binarySearch(accessRightList, IQClient.TVB_CHART_ID.toString()) >= 0));
	            this.setTVB3_Mode((Arrays.binarySearch(accessRightList, IQClient.TV_MODE_3_ID.toString()) >= 0));
        	}
            // this
            // .setHaveAshareRight_Common((Arrays.binarySearch(accessRightList, IQClient.ASHARES_COMM_ID
            // .toString()) >= 0));
        }

        specialAccessRightList.add(IQClient.PROSTICKS_CHART_BASE_ID);
        specialAccessRightList.add(IQClient.PROSTICKS_CHART_ADVANCE_ID);

        specialAccessRightList.add(IQClient.ASHARES_CONNECT_EDUCATE_ID);

        specialAccessRightList.add(IQClient.DISCLAIMER_ID);
        specialAccessRightList.add(IQClient.CHINA_INDEX_ONLINE);
        // specialAccessRightList.add(IQClient.OPTION_INDEX_ID);
        // specialAccessRightList.add(IQClient.OPTION_STOCK_ID);
    }

    /**
     * @param itemList
     *            the list from http server
     */
    // AccessRightController(String[] accessRightList) {
    // // String flag = ResManager.getInstance().getSystemCfg("AllMenuEnable");
    // // if ((flag != null) && (flag.equalsIgnoreCase("true"))) {
    // // allMenuEnable = true;
    // // }
    //
    // allMenuEnable = false;
    //
    // this.accessRightList = accessRightList;
    // if (accessRightList != null) {
    // Arrays.sort(accessRightList);
    // }
    //
    // specialAccessRightList.add(IQClient.PROSTICKS_CHART_BASE_ID);
    // specialAccessRightList.add(IQClient.PROSTICKS_CHART_ADVANCE_ID);
    // specialAccessRightList.add(IQClient.OPTION_INDEX_ID);
    // specialAccessRightList.add(IQClient.OPTION_STOCK_ID);
    // }
    public boolean isPermitted(Integer functionViewID) {
        // only for test
        if (allMenuEnable) {
            return true;
        }

        if (functionViewID == null) {
            return false;
        }

        if (functionViewID.equals(IQClient.SETUP_ID)) {
            return true;
        }

        final String id = functionViewID.toString();
        if (accessRightList == null) {
            return false;
        } else {
            Integer fiqID = IQClient.getInstance().getFiqFunIDByMiqFuncID(functionViewID);
            if (fiqID != null) {
                boolean result = Arrays.binarySearch(accessRightList, fiqID.toString()) >= 0;

                if (!result) {
                    if (specialAccessRightList.contains(fiqID)) {
                        return true;
                    }
                }
                return result;
            }

            if (functionViewID.equals(IQClient.SZ_ASHARES_COMM_ID)) {
                return isHaveSZShareAccessRight();
            } else if (functionViewID.equals(IQClient.SH_ASHARES_COMM_ID)) {
                return isHaveSHShareAccessRight();
            }

            if (functionViewID.equals(IQClient.SH_ASHARES_QUOTE_ID)
                    || functionViewID.equals(IQClient.SH_ASHARES_TRANS_ID)
                    || functionViewID.equals(IQClient.SH_ASHARES_SECURITY_LIST_ID)
                    || functionViewID.equals(IQClient.SH_ASHARES_SECTORE_ID)
                    || functionViewID.equals(IQClient.SH_ASHARES_COMP_INFO_ID)) {
                return isHaveAShareAccessRight();
            }

            // All TVB mode, we share only one access right: TVB_CHART_ID
            if (functionViewID.equals(IQClient.TV_MODE_2_ID) || functionViewID.equals(IQClient.TV_MODE_1_ID)) {
                // return (Arrays.binarySearch(accessRightList, IQClient.TVB_CHART_ID.toString()) >= 0);
                return this.isTVB_Mode();
            }
            
            if (functionViewID.equals(IQClient.TV_MODE_3_ID)) {
                // return (Arrays.binarySearch(accessRightList, IQClient.TVB_CHART_ID.toString()) >= 0);
                return this.isTVB3_Mode();
            }
            
            
            if (functionViewID.equals(IQClient.CHART_GENIE_RT_ID)
                    || functionViewID.equals(IQClient.CHART_GENIE_DL_ID)) {
                return isChartGenieRT() || isChartGenieDL();
            }

            if (functionViewID.equals(IQClient.OPTION_INDEX_ID)) {

                boolean indexRight = this.hasIndexOptionRight();
                boolean stockRight = this.hasStockOptionRight();

                if ((indexRight || stockRight)) {
                    return true;
                }
            }

            boolean result = (Arrays.binarySearch(accessRightList, id) >= 0);

            if (!result) {
                if (specialAccessRightList.contains(functionViewID)) {
                    return true;
                }
            }
            return result;
        }
    }

    public boolean isPermittted(FunctionView view) {
        return isPermitted(view.getFunctionViewID());
    }

    public String[] getAccessRightList() {
        return accessRightList;
    }

    public boolean hasIndexOptionRight() {
        // only for test
        if (allMenuEnable) {
            return true;
        }

        return (Arrays.binarySearch(accessRightList, IQClient.OPTION_INDEX_ID.toString()) >= 0);
    }

    public static void setPopupPermission(boolean permission) {
        popupPermission = permission;
    }

    public static boolean getPopupPermission() {
        if (allMenuEnable) {
            return true;
        }

        return popupPermission;
    }

    public boolean hasFutureDisRight() {
        // only for test
        if (allMenuEnable) {
            return true;
        }

        return (Arrays.binarySearch(accessRightList, IQClient.FUTURE_ID.toString()) >= 0);
    }

    public boolean hasStockOptionRight() {
        // only for test
        if (allMenuEnable) {
            return true;
        }

        return (Arrays.binarySearch(accessRightList, IQClient.OPTION_STOCK_ID.toString()) >= 0);
    }

    public boolean hasProsticksChartBaseRight() {
        // only for test
        if (allMenuEnable) {
            return true;
        }

        return (Arrays.binarySearch(accessRightList, IQClient.PROSTICKS_CHART_BASE_ID.toString()) >= 0);
    }

    public boolean hasProsticksChartAdvanceRight() {
        // only for test
        if (allMenuEnable) {
            return true;
        }

        return (Arrays.binarySearch(accessRightList, IQClient.PROSTICKS_CHART_ADVANCE_ID.toString()) >= 0);
    }

    /**
     * A-share accessRight(Send the request to get A-share code list,PY search etc)
     * 
     * @return the haveAShareAccessRight
     */
    public boolean isHaveAShareAccessRight() {
        return haveSZShareAccessRight || haveSHShareAccessRight;
    }

    /**
     * A-share accessRight(Send the request to get A-share code list,PY search etc)
     * 
     * @return the haveAShareAccessRight
     */
    public boolean isHaveAShareAllAccessRight() {
        return haveSZShareAccessRight && haveSHShareAccessRight;
    }

    /**
     * A-share accessRight(Send the request to get A-share code list,PY search etc)
     * 
     * @return the haveSZAShareAccessRight
     */
    public boolean isHaveSZShareAccessRight() {
    	if(Parameters.isTestModel){
    		return Parameters.hasSZAccessRight;
    	}
    	
        return this.haveSZShareAccessRight;
    }

    /**
     * @param haveSZAShareAccessRight
     *            the haveSZAShareAccessRight to set
     */
    public void setHaveSZShareAccessRight(boolean haveSZShareAccessRight) {
        this.haveSZShareAccessRight = haveSZShareAccessRight;
    }

    /**
     * A-share accessRight(Send the request to get A-share code list,PY search etc)
     * 
     * @return the haveSHAShareAccessRight
     */
    public boolean isHaveSHShareAccessRight() {
    	if(Parameters.isTestModel){
    		return Parameters.hasSHAccessRight;
    	}
    	
        return haveSHShareAccessRight;
    }

    /**
     * @param haveSHAShareAccessRight
     *            the haveSHAShareAccessRight to set
     */
    public void setHaveSHShareAccessRight(boolean haveSHShareAccessRight) {
        this.haveSHShareAccessRight = haveSHShareAccessRight;
    }

    // /**
    // * // A-share accessRight(Send the request to get A-share code list,PY search etc)
    // *
    // * @return the haveAshareRight_Common
    // */
    // public boolean isHaveAshareRight_Common() {
    // return haveAshareRight_Common;
    // }
    //
    // /**
    // * @param haveAshareRight_Common
    // * the haveAshareRight_Common to set
    // */
    // public void setHaveAshareRight_Common(boolean haveAshareRight_Common) {
    // this.haveAshareRight_Common = haveAshareRight_Common;
    // }

    /**
     * @return the isTVB_Mode
     */
    public boolean isTVB_Mode() {
        return isTVB_Mode;
    }

    public boolean isTVB3_Mode() {
        return isTVB3_Mode;
    }
    
    public void setTVB3_Mode(boolean isTVB3_Mode) {
        this.isTVB3_Mode = isTVB3_Mode;
    }
    
    /**
     * @param isTVB_Mode
     *            the isTVB_Mode to set
     */
    public void setTVB_Mode(boolean isTVB_Mode) {
        this.isTVB_Mode = isTVB_Mode;
    }
    
    /**
     * @return the isChartGenie
     */

    public boolean isChartGenie() {
        
        //test hardcode available for IQClient ModID miss 522 case
        if (isChartGenie) {
            return true;
        }
        
        return isChartGenieRT() || isChartGenieDL();
    }
    
    public boolean isChartGenieRT() {
        
        //test hardcode available for IQClient ModID miss 522 case
        if (isChartGenie) {
            return true;
        }

        boolean haveChartGenieMod = false;
        String[] modID = new String[] { IQClient.CHART_GENIE_RT_ID.toString() };

        for (int i = 0; i < modID.length && !haveChartGenieMod; i++) {
            haveChartGenieMod = (Arrays.binarySearch(accessRightList, modID[i]) >= 0);
        }
        return haveChartGenieMod;
    }
    
    public boolean isChartGenieDL() {
        
        boolean haveChartGenieMod = false;
        String[] modID = new String[] { IQClient.CHART_GENIE_DL_ID.toString() };

        for (int i = 0; i < modID.length && !haveChartGenieMod; i++) {
            haveChartGenieMod = (Arrays.binarySearch(accessRightList, modID[i]) >= 0);
        }
        return haveChartGenieMod;
    }

    /**
     * @param isChartGenie
     *            the isChartGenie to set
     */
    public void setChartGenie(boolean isChartGenie) {
        this.isChartGenie = isChartGenie;
    }

}