package com.etnet.ui.chart.compare.setup;

import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.util.List;

import com.etnet.ui.ResManager;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.util.IQFileUtil;

public class SetupFileController {

    private static final String BASE_PATH = System.getProperty("user.home") + File.separator + "IQ" + File.separator
            + "Chart" + File.separator + "Compare" + File.separator;
    private static final String DARK_FILE_NAME = "SetupDarkColor_{?}.setting";
    private static final String LIGHT_FILE_NAME = "SetupLightColor_{?}.setting";

    public static boolean saveSingleSetupColor(List<Color> colorList, int tabId, DataModel dataModel) {
        String savePath = BASE_PATH + LIGHT_FILE_NAME.replace("{?}", String.valueOf(tabId));
        if (isDarkTheme(dataModel)) {
            savePath = BASE_PATH + DARK_FILE_NAME.replace("{?}", String.valueOf(tabId));
        }
        return IQFileUtil.saveObjectToFile(colorList, savePath, false);
    }

    public static boolean shareTabColor(List<Color> colorList, int beginId, int endId, DataModel dataModel) {
        boolean isSuccess = true;
        for (int i = beginId; i <= endId; i++) {
            String savePath = BASE_PATH + LIGHT_FILE_NAME.replace("{?}", String.valueOf(i));
            if (isDarkTheme(dataModel)) {
                savePath = BASE_PATH + DARK_FILE_NAME.replace("{?}", String.valueOf(i));
            }
            if (!IQFileUtil.saveObjectToFile(colorList, savePath, false)) {
                isSuccess = false;
                break;
            }
        }
        return isSuccess;
    }

    @SuppressWarnings("unchecked")
    public static List<Color> getColorListByTabId(int tabId, DataModel dataModel) {
        String path = BASE_PATH + LIGHT_FILE_NAME.replace("{?}", String.valueOf(tabId));
        if (isDarkTheme(dataModel)) {
            path = BASE_PATH + DARK_FILE_NAME.replace("{?}", String.valueOf(tabId));
        }
        List<Color> colorList = null;
        try {
            List<Object> objList = IQFileUtil.getObjectsFromFile(path);
            if (objList != null && objList.size() > 0) {
                colorList = (List<Color>) objList.get(0);
            }
        } catch (IOException e) {
            //e.printStackTrace();
        }
        if (colorList == null || colorList.size() == 0) {
            colorList = dataModel.getCurrentColorConfig().getCompareLineColorList();
        }
        return colorList;
    }

    public static boolean isDarkTheme(DataModel dataModel) {
        if ((dataModel.isChartColorTheme(DataModel.COLOR_THEME_APP) && ResManager.getColor() == ResManager.DARK_COLOR_STYLE)
                || dataModel.isChartColorTheme(DataModel.COLOR_THEME_DARK)) {
            return true;
        }
        return false;
    }
}
