package com.etnet.ui.chart.resource;

import java.awt.Font;

import com.etnet.ui.ResManager;

public class SystemProperty {
    public final static String VERSION = "1.4.2";
    //    public final static int LANGUAGE_EN = 0;
    //    public final static int LANGUAGE_CN = 1;
    //    public final static int LANGUAGE_TW = 2;
    public final static boolean isShowTiName = false;
    private static int language = 2;

    public static int getLanguage() {
        return language;
    }

    public static void setLanguage(int language) {
        SystemProperty.language = language;
    }

    public static String getResource(String obj) {
        Resource resource = Resource.getInstance();
        return resource.getResource(obj);
    }

    public static DataModel getDefaultModel() {
    	return getDefaultModel(false);
    }
    public static DataModel getDefaultModel(boolean isTV_Mode3) {
        Resource resource = Resource.getInstance();
        DataModel model = resource.getDefaultModel();
        if(isTV_Mode3) {
            model.setRsiAddSMA(false);
         }
        
        return model;
    }

    // public static DataModel getStoreModel() {
    // Resource resource = Resource.getInstance();
    // return resource.getStoreModel();
    // }
    // public static void setStoreModel2File(DataModel model) {
    // Resource resource = Resource.getInstance();
    // resource.setStoreModel2File(model);
    // }
    public static Font getNumberFont() {
        return new Font("Arial", Font.PLAIN, 14);
    }

    public static Font getSystemFont() {
        // Font font = new Font("新细明体", Font.PLAIN, 14);
        Font font = new Font("\u65b0\u7ec6\u660e\u4f53", Font.PLAIN, 14);
        if (ResManager.getLanguage() == ResManager.SC) {
            font = new Font("\u5b8b\u4f53", Font.PLAIN, 14);
        } else if (ResManager.getLanguage() == ResManager.TC) {
            font = new Font("\u65b0\u7ec6\u660e\u4f53", Font.PLAIN, 14);
            // font = new Font("Pminliu", Font.PLAIN, 14);
        } else if (ResManager.getLanguage() == ResManager.ENG) {
            font = new Font("Arial", Font.PLAIN, 14);
        }
        return font;
    }
}
