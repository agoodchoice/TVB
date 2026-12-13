package com.etnet.ui.util;

import java.util.Map;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.sector.screen.ShHkSectorScreen;
import com.etnet.ui.comm.FunctionView;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.sector.SectorScreen;
import com.etnet.ui.sector.bean.StockInfo;

public class SectorUtil {
    private static SectorUtil instance;

    private SectorUtil() {
    }

    public static synchronized SectorUtil getInstance() {
        if (instance == null) {
            instance = new SectorUtil();
        }
        return instance;
    }

    public void addChangeFlagToMap(Map map, Integer screenID, Object screenOption) {
        FunctionView functionView = IQController.getInstance().getFunctionViewMap().get(screenID);
        boolean changeFlag = false;
        if (functionView != null) {
            if (functionView instanceof SectorScreen) {
                SectorScreen sectorScreen = (SectorScreen) functionView;
                if (sectorScreen.getActivePanel().isActive()) {
                    if (screenOption == StaticConst.SCREENOPTION_SECTOR_TOP50) {
                        if (sectorScreen.getActivePanel() == sectorScreen.getTopFiftySecPanel()) {
                            changeFlag = true;
                        }
                    } else if (screenOption == StaticConst.SCREENOPTION_SECTOR_INDEXCONSTITUENT) {
                        if (sectorScreen.getActivePanel() == sectorScreen.getLocalIndexConstituentsPanel()) {
                            changeFlag = true;
                        }
                    } else if (screenOption == StaticConst.SCREENOPTION_SECTOR_INDUSTRY) {
                        if (sectorScreen.getActivePanel() == sectorScreen.getIndustryConstituentsPanel()) {
                            changeFlag = true;
                        }
                    } else if (screenOption == StaticConst.SCREENOPTION_SECTOR_ASHARE) {
                        if (sectorScreen.getActivePanel() == sectorScreen.getAHSharePanel()) {
                            changeFlag = true;
                        }
                    } else if (screenOption == StaticConst.SCREENOPTION_SECTOR_OTHERS
                            || screenOption == StaticConst.SCREENOPTION_SECTOR_DTDC
                            || screenOption == StaticConst.SCREENOPTION_SECTOR_ADR
                            || screenOption == StaticConst.SCREENOPTION_SECTOR_REITS
                            || screenOption == StaticConst.SCREENOPTION_SECTOR_ETF
                            || screenOption == StaticConst.SCREENOPTION_SECTOR_HOT) {
                        if (sectorScreen.getActivePanel() == sectorScreen.getOthersModulePanel()) {
                            changeFlag = detailSelectPanel(screenOption, sectorScreen);
                        }
                    } else if (screenOption == StaticConst.SCREENOPTION_SECTOR_HKSH) {
                        if (sectorScreen.getActivePanel() == sectorScreen.getShhkConnectOverviewPanel()) {
                            changeFlag = true;
                        }
                    }
                }
            } else if (functionView instanceof ShHkSectorScreen) {
                ShHkSectorScreen shHkSectorScreen = (ShHkSectorScreen) functionView;
                if (shHkSectorScreen.getActivePanel().isActive()) {
                    if (shHkSectorScreen.getActivePanel() == shHkSectorScreen.getTopFiftySecPanel()) {
                        if ((screenOption == StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_TOP50)
                                && (shHkSectorScreen.getTopFiftySecPanel().getTabPanel().getSelectedIndex() == SectorConst.TAB_SZ_STOCK)) {
                            changeFlag = true;
                        } else if ((screenOption == StaticConst.SCREENOPTION_SH_SHARE_SECTOR_TOP50)
                                && (shHkSectorScreen.getTopFiftySecPanel().getTabPanel().getSelectedIndex() == SectorConst.TAB_SH_STOCK)) {
                            changeFlag = true;
                        }
                    } else if (shHkSectorScreen.getActivePanel() == shHkSectorScreen.getLocalIndexConstituentsPanel()) {
                        if (screenOption == StaticConst.SCREENOPTION_ASHARE_SECTOR_INDEXCONSTITUENT) {
                            changeFlag = true;
                        }
                    } else if (shHkSectorScreen.getActivePanel() == shHkSectorScreen.getIndustryConstituentsPanel()) {
                        if ((screenOption == StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_INDUSTRY)
                                && (shHkSectorScreen.getIndustryConstituentsPanel().getTabPanel().getSelectedIndex() == SectorConst.TAB_SZ_STOCK)) {
                            changeFlag = true;
                        } else if ((screenOption == StaticConst.SCREENOPTION_SH_SHARE_SECTOR_INDUSTRY)
                                && (shHkSectorScreen.getIndustryConstituentsPanel().getTabPanel().getSelectedIndex() == SectorConst.TAB_SH_STOCK)) {
                            changeFlag = true;
                        }
                    } else if (shHkSectorScreen.getActivePanel() == shHkSectorScreen.getAHSharePanel()) {
                        if (screenOption == StaticConst.SCREENOPTION_ASHARE_SECTOR_AHSHARE) {
                            changeFlag = true;
                        }
                    } else if (shHkSectorScreen.getActivePanel() == shHkSectorScreen.getShhkOverviewPanel()) {
                        if ((screenOption == StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_SZHK)
                                && (shHkSectorScreen.getShhkOverviewPanel().currSelectedLb == shHkSectorScreen
                                        .getShhkOverviewPanel().sz_hkNLabel)) {
                            changeFlag = true;
                        } else if ((screenOption == StaticConst.SCREENOPTION_SH_SHARE_SECTOR_SHHK)
                                && (shHkSectorScreen.getShhkOverviewPanel().currSelectedLb == shHkSectorScreen
                                        .getShhkOverviewPanel().sh_hkNLabel)) {
                            changeFlag = true;
                        }
                    } else if (shHkSectorScreen.getActivePanel() == shHkSectorScreen.getRiskAlertListPanel()) {
                        if ((screenOption == StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_ST)
                                && (shHkSectorScreen.getTopFiftySecPanel().getTabPanel().getSelectedIndex() == SectorConst.TAB_SZ_STOCK)) {
                            changeFlag = true;
                        } else if ((screenOption == StaticConst.SCREENOPTION_SH_SHARE_SECTOR_ST)
                                && (shHkSectorScreen.getTopFiftySecPanel().getTabPanel().getSelectedIndex() == SectorConst.TAB_SH_STOCK)) {
                            changeFlag = true;
                        }
                    }
                }
            }
        }
        if (changeFlag) {
            map.put(StaticConst.SCREENPARAM_NO_CHANGE, StaticConst.NO_REFRESH);
        }
    }

    private boolean detailSelectPanel(Object screenOption, SectorScreen sectorScreen) {
        boolean retResult = false;
        int selectedIndex = sectorScreen.getOthersModulePanel().getTabPanel().getSelectedIndex();
        if (screenOption == StaticConst.SCREENOPTION_SECTOR_ADR && selectedIndex == 1) {
            retResult = true;
        } else if (screenOption == StaticConst.SCREENOPTION_SECTOR_REITS && selectedIndex == 2) {
            retResult = true;
        } else if (screenOption == StaticConst.SCREENOPTION_SECTOR_ETF && selectedIndex == 3) {
            retResult = true;
        } else if (screenOption == StaticConst.SCREENOPTION_SECTOR_HOT && selectedIndex == 4) {
            retResult = true;
        } else if ((screenOption == StaticConst.SCREENOPTION_SECTOR_OTHERS || screenOption == StaticConst.SCREENOPTION_SECTOR_DTDC)
                && selectedIndex == 0) {
            retResult = true;
        }

        return retResult;
    }

    public void setTableColumnLength(int length, IQTable sortTable) {
        sortTable.getColumnModel().getColumn(5).setMinWidth(length);
        sortTable.getColumnModel().getColumn(5).setMaxWidth(length);
        sortTable.getColumnModel().getColumn(5).setPreferredWidth(length);
    }

    public void setTableColumnLength(int length, IQTable sortTable, double autoResizeRatio) {
        sortTable.getColumnModel().getColumn(5).setMinWidth((int) (length * autoResizeRatio));
        sortTable.getColumnModel().getColumn(5).setMaxWidth((int) (length * autoResizeRatio));
        sortTable.getColumnModel().getColumn(5).setPreferredWidth((int) (length * autoResizeRatio));
    }

    public String getStockShowName(StockInfo info) {
        if (info.getEventReminder() != null && !info.getEventReminder().equals("")) {
            if (info.getEventReminder().length() > 1 && info.getEventReminder().endsWith("2")) {
                return info.getName();
            }
            if (ResManager.getLanguage() == ResManager.ENG) {
                return info.getEventReminder() + " " + info.getName();
            } else {
                return info.getEventReminder() + info.getName();
            }
        }
        return info.getName();
    }

    public String getTopFiftyStockName(com.etnet.ui.toprank.bean.StockInfo info) {
        if (info.getEventReminder() != null && !info.getEventReminder().equals("")) {
            if (info.getEventReminder().length() > 1 && info.getEventReminder().endsWith("2")) {
                return info.getName();
            }
            if (ResManager.getLanguage() == ResManager.ENG) {
                return info.getEventReminder() + " " + info.getName();
            } else {
                return info.getEventReminder() + info.getName();
            }
        }
        return info.getName();
    }
}
