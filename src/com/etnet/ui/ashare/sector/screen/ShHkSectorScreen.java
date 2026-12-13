package com.etnet.ui.ashare.sector.screen;

import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.sector.panel.AShareTopFiftySecPanel;
import com.etnet.ui.ashare.sector.panel.RiskAlertBoardPanel;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.FunctionView;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTrapezoidTagPanel;
import com.etnet.ui.sector.AHSharePanel;
import com.etnet.ui.sector.IndustryConstituentsPanel;
import com.etnet.ui.sector.LocalIndexConstituentsPanel;
import com.etnet.ui.sector.SHHKConnectOverviewPanel;
import com.etnet.ui.sector.SectorScreen;
import com.etnet.ui.sector.bean.CodeAndNamePair;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.PrintUtilities;
import com.etnet.ui.util.SectorConst;
import com.etnet.ui.util.SectorUtil;

public class ShHkSectorScreen extends Screen {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private String code;

    public ShHkSectorScreen(Integer ID) {
        super(ID);
        this.createGUI();
        setCdSearchJPanel(getIndustryConstituentsPanel().cdSearchJPanel);
        this.setColor();
        this.setFont();
        this.setText();
    }

    SHHKConnectOverviewPanel shhkOverviewPanel = new SHHKConnectOverviewPanel(this);
    AShareTopFiftySecPanel topFiftySecPanel = new AShareTopFiftySecPanel(this);
    IndustryConstituentsPanel industryConstituentsPanel = new IndustryConstituentsPanel(this);
    RiskAlertBoardPanel riskAlertListPanel = new RiskAlertBoardPanel(this);
    LocalIndexConstituentsPanel localIndexConstituentsPanel = new LocalIndexConstituentsPanel(this);
    AHSharePanel aHSharePanel = new AHSharePanel(this);
    JPanel currentPanel = new JPanel();
    JPanel topRightPanel = new JPanel();
    IQTrapezoidTagPanel tpanel;
    IQLabel changeLabel = new IQLabel();
    IQButton printButton = new IQButton();
    int selectedIndex = -1;
    final double autoResizeRatio = IQController.monitorRatio;

    private Map<Object, Integer> panelMapType = new HashMap<Object, Integer>();

    public Map<Object, Integer> getPanelMapType() {
        return panelMapType;
    }

    public void setFrame(JFrame frame) {
        this.frame = frame;
        if (frame != null) {
            ShHkSectorScreen.this.setTitle(tpanel.getTitles().get(tpanel.getSelectedIndex()));
        }
    }

    public int getFunctionViewType() {
        return FunctionView.POPUP_SCREEN_FUNCTIONVIEW;
    }

    public void setTitle(String title) {
        if (frame != null) {
            frame.setTitle(title);
        }
    }

    public void createGUI() {
        tpanel = new IQTrapezoidTagPanel() {
            /**
             * 
             */
            private static final long serialVersionUID = 1L;

            public void createGUI() {
                this.setSectorScreen(true);
                this.setSeparateChiEng(true);
                //                this.setTagHeight(23);
                //                this.setForespace(5);
                //                this.setTagStart(4);
                this.setTagHeight((int) (23 * autoResizeRatio));
                this.setForespace((int) (5 * autoResizeRatio));
                this.setTagStart((int) (4 * autoResizeRatio));

                this.setEngForeSpace(2);
                this.setEngTagStart(2);
                this.setEngSpaceEachTab(3);

                this.setTitles(new ArrayList<String>());
                this.addMouseListener(new MouseAdapter() {
                    public void mousePressed(MouseEvent e) {
                        int changed = actionMouse(e);
                        if (changed == IQTrapezoidTagPanel.TAG_CHANGED) {
                            changeTab(tpanel.getSelectedIndex());
                        }
                    }
                });
            }
        };
        tpanel.setRoundRectStyle(true);

        currentPanel.setLayout(new UnResizableTableLayout(new double[][] { { UnResizableTableLayout.FILL },
                { UnResizableTableLayout.FILL } }));
        currentPanel.add(topFiftySecPanel, "0,0");

        printButton.setMargin(new Insets(0, 0, 0, 0));
        printButton.setFocusPainted(false);
        printButton.setContentAreaFilled(false);
        printButton.setFocusable(false);
        double topRightWidth = 110d;
        topRightPanel.setLayout(new UnResizableTableLayout(new double[][] {
                { 1 *autoResizeRatio, UnResizableTableLayout.FILL, 2 *autoResizeRatio, 24 *autoResizeRatio,
                        5 *autoResizeRatio }, { 4 *autoResizeRatio, UnResizableTableLayout.FILL, 4 *autoResizeRatio } }));
//        topRightPanel.setLayout(new UnResizableTableLayout(new double[][] {
//                { 1 / topRightWidth, UnResizableTableLayout.FILL, 2 / topRightWidth, 24 / topRightWidth,
//                        5 / topRightWidth }, { 4 / 30d, UnResizableTableLayout.FILL, 4 / 30d } }));
        changeLabel.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {
                Object option = StaticConst.SCREENOPTION_SECTOR_TOP50;
                boolean onlyOpen = false;
                if (screenType == StaticConst.SCREEN_TYPE_SZ_ASHARE_TOP50
                        || screenType == StaticConst.SCREEN_TYPE_SH_ASHARE_TOP50) {
                    option = StaticConst.SCREENOPTION_SECTOR_TOP50;
                } else if (screenType == StaticConst.SCREEN_TYPE_ASHARE_CHINAINDEX) {
                    option = StaticConst.SCREENOPTION_SECTOR_INDEXCONSTITUENT;
                } else if (screenType == StaticConst.SCREEN_TYPE_SZ_ASHARE_INDUSTRY
                        || screenType == StaticConst.SCREEN_TYPE_SH_ASHARE_INDUSTRY) {
                    option = StaticConst.SCREENOPTION_SECTOR_INDUSTRY;
                } else if (screenType == StaticConst.SCREEN_TYPE_ASHARE_AHSHARES) {
                    option = StaticConst.SCREENOPTION_SECTOR_ASHARE;
                } else if (screenType == StaticConst.SCREEN_TYPE_SZ_ASHAREHKOVERVIEW
                        || screenType == StaticConst.SCREEN_TYPE_SH_ASHAREHKOVERVIEW) {
                    option = StaticConst.SCREENOPTION_SECTOR_HKSH;
                } else if (screenType == StaticConst.SCREEN_TYPE_SZ_ASHARE_STLIST
                        || screenType == StaticConst.SCREEN_TYPE_SH_ASHARE_STLIST) {
                    option = StaticConst.SCREENOPTION_SECTOR_TOP50;

                    FunctionView functionView = IQController.getInstance().getFunctionViewMap().get(IQClient.SECTOR_ID);
                    if (functionView != null && functionView instanceof SectorScreen) {
                        SectorScreen sectorScreen = (SectorScreen) functionView;
                        if (sectorScreen.getActivePanel().isActive()) {
                            onlyOpen = true;
                        }
                    }

                }

                Map putMap = IQController.putOption(IQClient.SECTOR_ID, option);
                if (onlyOpen) {
                    putMap.put(StaticConst.SCREENPARAM_NO_CHANGE, StaticConst.NO_REFRESH);
                } else {
                    // add by silva 2015-08-03
                    SectorUtil.getInstance().addChangeFlagToMap(putMap, IQClient.SECTOR_ID, option);
                }

                IQController.getInstance().userPressedMenuitem(IQClient.SECTOR_ID, putMap);
            }

        });
        topRightPanel.add(changeLabel, "1, 1");
        topRightPanel.add(printButton, "3, 1");

        double width = 780d;
        double[][] size = { { UnResizableTableLayout.FILL, topRightWidth *autoResizeRatio }, { 30*autoResizeRatio, UnResizableTableLayout.FILL } };
                
//        double[][] size = { { UnResizableTableLayout.FILL, (topRightWidth + 10 * autoResizeRatio) / width },
//                { 30 * autoResizeRatio, UnResizableTableLayout.FILL } };
        //        double[][] size = { { UnResizableTableLayout.FILL, topRightWidth / width }, { 30, UnResizableTableLayout.FILL } };
        this.setLayout(new UnResizableTableLayout(size));
        this.add(tpanel, "0,0");
        this.add(topRightPanel, "1,0");
        this.add(currentPanel, "0,1,1,1");

        printButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                PrintUtilities.printComponent(frame);
            }
        });
    }

    InnerPanel activePanel = topFiftySecPanel;
    private boolean isSzStockType = false;
    private boolean isFirstIndustry = true;

    public void changeTab(int selectedIndex) {
        currentPanel.removeAll();
        activePanel.setActive(false);
        this.selectedIndex = selectedIndex;
        switch (selectedIndex) {
        case SectorConst.SCREEN_ASHAREHKOVERVIEW_INDEX:
            activePanel = shhkOverviewPanel;
            if (this.isSzStockType) {
                screenType = StaticConst.SCREEN_TYPE_SZ_ASHAREHKOVERVIEW;
            } else {
                screenType = StaticConst.SCREEN_TYPE_SH_ASHAREHKOVERVIEW;
            }
            shhkOverviewPanel.changeSelectLabel(panelMapType.get(shhkOverviewPanel));
            break;
        case SectorConst.SCREEN_TOP50_INDEX:
            activePanel = topFiftySecPanel;
            if (this.isSzStockType) {
                screenType = StaticConst.SCREEN_TYPE_SZ_ASHARE_TOP50;
            } else {
                screenType = StaticConst.SCREEN_TYPE_SH_ASHARE_TOP50;
            }
            topFiftySecPanel.getTabPanel().setSelectedIndex(panelMapType.get(topFiftySecPanel));
            break;
        case SectorConst.SCREEN_INDUSTRY_INDEX:
            activePanel = industryConstituentsPanel;
            if (this.isSzStockType) {
                screenType = StaticConst.SCREEN_TYPE_SZ_ASHARE_INDUSTRY;
            } else {
                screenType = StaticConst.SCREEN_TYPE_SH_ASHARE_INDUSTRY;
            }
            if (isFirstIndustry) {
                int stockTab = SectorConst.TAB_SH_STOCK;
                int stockCombox = SectorConst.COMBOX_SH_STOCK;
                if (isSzStockType) {
                    stockTab = SectorConst.TAB_SZ_STOCK;
                    stockCombox = SectorConst.COMBOX_SZ_STOCK;
                }
                industryConstituentsPanel.refreshComboxData(stockCombox);
                industryConstituentsPanel.getIndustryTablePanel().setSzStock(isSzStockType);
                industryConstituentsPanel.getIndustryTablePanel().setActive();
                industryConstituentsPanel.getTabPanel().setSelectedIndex(stockTab);
                isFirstIndustry = false;
            }
            break;
        case SectorConst.SCREEN_STLIST_INDEX:
            activePanel = riskAlertListPanel;
            if (this.isSzStockType) {
                screenType = StaticConst.SCREEN_TYPE_SZ_ASHARE_STLIST;
            } else {
                screenType = StaticConst.SCREEN_TYPE_SH_ASHARE_STLIST;
            }
            riskAlertListPanel.getTabPanel().setSelectedIndex(panelMapType.get(riskAlertListPanel));
            break;
        case SectorConst.SCREEN_CHINAINDEX_INDEX:
            activePanel = localIndexConstituentsPanel;
            screenType = StaticConst.SCREEN_TYPE_ASHARE_CHINAINDEX;
            break;
        case SectorConst.SCREEN_AHSHARESZ_INDEX:
            activePanel = aHSharePanel;
            screenType = StaticConst.SCREEN_TYPE_ASHARE_AHSHARES;
            break;
        }
        currentPanel.add(activePanel, "0,0");
        this.setTitle(tpanel.getTitles().get(tpanel.getSelectedIndex()));
        activePanel.setActive(true);
        this.revalidate();
        this.repaint();
        activePanel.setFocus();
    }

    public void active(String code) {
        changeTab(tpanel.getSelectedIndex());
    }

    public synchronized void active(Map<Object, Object> linkInfoMap) {
        Object changeObj = linkInfoMap.get(StaticConst.SCREENPARAM_NO_CHANGE);
        if (changeObj == StaticConst.NO_REFRESH) {
            return;
        }

        initPanelMapTypeValue();

        boolean isLeftOrStart = false;
        Object typeObj = linkInfoMap.get(StaticConst.SCREENPARAM_FROMTYPE);
        Object shareObj = StaticConst.FROMTYPE_SHARE_MKT;
        if (typeObj == shareObj) {
            isLeftOrStart = true;
        }

        Object option = linkInfoMap.get(StaticConst.SCREENPARAM_OPTION);
        if (option == StaticConst.SCREENOPTION_SH_SHARE_SECTOR_TOP50
                || option == StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_TOP50) {
            tpanel.setSelectedIndex(SectorConst.SCREEN_TOP50_INDEX);
        } else if (option == StaticConst.SCREENOPTION_ASHARE_SECTOR_INDEXCONSTITUENT) {
            tpanel.setSelectedIndex(SectorConst.SCREEN_CHINAINDEX_INDEX);
        } else if (option == StaticConst.SCREENOPTION_SH_SHARE_SECTOR_INDUSTRY
                || option == StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_INDUSTRY) {
            tpanel.setSelectedIndex(SectorConst.SCREEN_INDUSTRY_INDEX);
        } else if (option == StaticConst.SCREENOPTION_ASHARE_SECTOR_AHSHARE) {
            tpanel.setSelectedIndex(SectorConst.SCREEN_AHSHARESZ_INDEX);
        } else if (option == StaticConst.SCREENOPTION_SH_SHARE_SECTOR_SHHK
                || option == StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_SZHK) {
            tpanel.setSelectedIndex(SectorConst.SCREEN_ASHAREHKOVERVIEW_INDEX);
        } else if (option == StaticConst.SCREENOPTION_SH_SHARE_SECTOR_ST
                || option == StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_ST) {
            tpanel.setSelectedIndex(SectorConst.SCREEN_STLIST_INDEX);
        }

        boolean isSendActive = true;
        if (option == StaticConst.SCREENOPTION_SH_SHARE_SECTOR_TOP50) {
            if (isLeftOrStart) {
                addVauleToPanelMap(false);
            } else {
                panelMapType.put(topFiftySecPanel, SectorConst.TAB_SH_STOCK);
            }
        } else if (option == StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_TOP50) {
            if (isLeftOrStart) {
                addVauleToPanelMap(true);
            } else {
                panelMapType.put(topFiftySecPanel, SectorConst.TAB_SZ_STOCK);
            }
        } else if (option == StaticConst.SCREENOPTION_SH_SHARE_SECTOR_INDUSTRY
                || option == StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_INDUSTRY) {
            code = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
            if (code != null && !code.equals("")) {
                if (StaticDataController.isSHShareCode(code) || StaticDataController.isSZShareCode(code)) {
                    tpanel.setSelectedIndex(SectorConst.SCREEN_INDUSTRY_INDEX);
                    this.changeTab(SectorConst.SCREEN_INDUSTRY_INDEX);
                    if (StaticDataController.isSHShareCode(code)) {
                        industryConstituentsPanel.setShForCurrentLabel();
                        if (isLeftOrStart) {
                            addVauleToPanelMap(false);
                        }
                    } else if (StaticDataController.isSZShareCode(code)) {
                        industryConstituentsPanel.setSzForCurrentLabel();
                        if (isLeftOrStart) {
                            addVauleToPanelMap(true);
                        }
                    }
                    String industyNameStr = industryConstituentsPanel.getIndustyNameStr(code);
                    industryConstituentsPanel.changeSelectedIndustry(industyNameStr);
                } else {
                    // HK
                    if (!industryConstituentsPanel.isActive()) {
                        industryConstituentsPanel.industryAndCodeInit();
                    }
                    industryConstituentsPanel.changeStockCode(code);
                    String industryCode = Util.getCodeIndustry(code);
                    industryConstituentsPanel.changeToCodePage(industryCode);
                    changeTab(tpanel.getSelectedIndex());
                }
                isSendActive = false;
                industryConstituentsPanel.setStockHighlightByCode(code);
            } else {
                if (option == StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_INDUSTRY) {
                    industryChangeToShOrSz(true, isLeftOrStart);
                } else {
                    industryChangeToShOrSz(false, isLeftOrStart);
                }
                
                if(industryConstituentsPanel.isActive()){
                    isSendActive= false;
                }
            }
        } else if (option == StaticConst.SCREENOPTION_ASHARE_SECTOR_INDEXCONSTITUENT) {
            String code = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
            if (code != null) {
                localIndexConstituentsPanel.changeCode(code);
            }
        } else if (option == StaticConst.SCREENOPTION_SH_SHARE_SECTOR_SHHK) {
            if (isLeftOrStart) {
                addVauleToPanelMap(false);
            } else {
                panelMapType.put(shhkOverviewPanel, SectorConst.TAB_SH_STOCK);
            }
        } else if (option == StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_SZHK) {
            if (isLeftOrStart) {
                addVauleToPanelMap(true);
            } else {
                panelMapType.put(shhkOverviewPanel, SectorConst.TAB_SZ_STOCK);
            }
        } else if (option == StaticConst.SCREENOPTION_SH_SHARE_SECTOR_ST) {
            if (isLeftOrStart) {
                addVauleToPanelMap(false);
            } else {
                panelMapType.put(riskAlertListPanel, SectorConst.TAB_SH_STOCK);
            }
        } else if (option == StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_ST) {
            if (isLeftOrStart) {
                addVauleToPanelMap(true);
            } else {
                panelMapType.put(riskAlertListPanel, SectorConst.TAB_SZ_STOCK);
            }
        }
        if (isSendActive) {
            this.active("");
        }
    }

    private void addVauleToPanelMap(boolean isSzStock) {
        this.isSzStockType = isSzStock;
        int selectType = SectorConst.TAB_SH_STOCK;
        if (isSzStock) {
            selectType = SectorConst.TAB_SZ_STOCK;
        }
        panelMapType.put(shhkOverviewPanel, selectType);
        panelMapType.put(topFiftySecPanel, selectType);
        panelMapType.put(riskAlertListPanel, selectType);
    }

    private void initPanelMapTypeValue() {
        if (shhkOverviewPanel.currSelectedLb == shhkOverviewPanel.sz_hkNLabel) {
            panelMapType.put(shhkOverviewPanel, 1);
        } else {
            panelMapType.put(shhkOverviewPanel, 0);
        }
        panelMapType.put(topFiftySecPanel, topFiftySecPanel.getTabPanel().getSelectedIndex());
        panelMapType.put(riskAlertListPanel, riskAlertListPanel.getTabPanel().getSelectedIndex());
    }

    private void industryChangeToShOrSz(boolean isSzType, boolean isLeftOrStart) {
        industryConstituentsPanel.getIndustryTablePanel().setSzStock(isSzType);
        industryConstituentsPanel.getIndustryTablePanel().setActive();
        int selectType = SectorConst.TAB_SH_STOCK;
        if (isSzType) {
            selectType = SectorConst.TAB_SZ_STOCK;
        }
        industryConstituentsPanel.getTabPanel().setSelectedIndex(selectType);
        industryConstituentsPanel.refreshComboxData(selectType + 1);
        if (!industryConstituentsPanel.isIndustryPage() && !industryConstituentsPanel.isTop5Page()) {
            CodeAndNamePair selectedItem = (CodeAndNamePair) industryConstituentsPanel.getIndustryComboBox()
                    .getSelectedItem();
            if (isSzType) {
                industryConstituentsPanel.sortTablePanel.setReqNo("17");
                industryConstituentsPanel.currSelectedSecTypeLb = industryConstituentsPanel.allStockLinkLb;
            } else {
                industryConstituentsPanel.sortTablePanel.setReqNo("15");
                industryConstituentsPanel.currSelectedSecTypeLb = industryConstituentsPanel.allSzStockLinkLb;
            }
            industryConstituentsPanel.sortTablePanel.setFilterEnabled(false);
            industryConstituentsPanel.changeToCodePage(selectedItem.getCode());
        }

        panelMapType.put(industryConstituentsPanel, selectType);
        if (isLeftOrStart) {
            addVauleToPanelMap(isSzType);
        }
    }

    // private void setStockType(int stockType) {
    // topFiftySecPanel.getTabPanel().setSelectedIndex(stockType);
    // topFiftySecPanel.setActive(false);
    //
    // shhkOverviewPanel.changeSelectLabel(stockType);
    // shhkOverviewPanel.setActive(false);
    //
    // riskAlertListPanel.getTabPanel().setSelectedIndex(stockType);
    // riskAlertListPanel.setActive(false);
    // }
    //
    // private void initStockTypeByFirstIn(boolean isSzStockType) {
    // this.isSzStockType = isSzStockType;
    // // default select SH or SZ
    // int stockTab = SectorConst.TAB_SH_STOCK;
    // int stockCombox = SectorConst.COMBOX_SH_STOCK;
    // if (isSzStockType) {
    // stockTab = SectorConst.TAB_SZ_STOCK;
    // stockCombox = SectorConst.COMBOX_SZ_STOCK;
    // }
    // topFiftySecPanel.getTabPanel().setSelectedIndex(stockTab);
    // topFiftySecPanel.setActive(false);
    //
    // shhkOverviewPanel.changeSelectLabel(stockTab);
    // shhkOverviewPanel.setActive(false);
    //
    // industryConstituentsPanel.refreshComboxData(stockCombox);
    // industryConstituentsPanel.getIndustryTablePanel().setSzStock(isSzStockType);
    // industryConstituentsPanel.getIndustryTablePanel().setActive();
    // industryConstituentsPanel.getTabPanel().setSelectedIndex(stockTab);
    // industryConstituentsPanel.getIndustryTablePanel().cleanDataByFirstIn();
    //
    // riskAlertListPanel.getTabPanel().setSelectedIndex(stockTab);
    // riskAlertListPanel.setActive(false);
    // }

    public void inactive() {
        activePanel.setActive(false);
    }


    public synchronized void update(final DataStruct obj) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                update_inAWT(obj);
            }
        });
    }
    
    public void update_inAWT(DataStruct obj) {
        if (obj != null) {
            try {
                if (topFiftySecPanel.isActive()) {
                    topFiftySecPanel.update(obj);
                } else if (localIndexConstituentsPanel.isActive()) {
                    localIndexConstituentsPanel.update(obj);
                } else if (industryConstituentsPanel.isActive()) {
                    industryConstituentsPanel.update(obj);
                } else if (aHSharePanel.isActive()) {
                    aHSharePanel.update(obj);
                } else if (shhkOverviewPanel.isActive()) {
                    shhkOverviewPanel.update(obj);
                } else if (riskAlertListPanel.isActive()) {
                    riskAlertListPanel.update(obj);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void changToIndConstituentsWithSpecIndustry(String industryName, int selectIndex) {
        if (industryName != null && !industryName.equals("")) {
            tpanel.setSelectedIndex(SectorConst.SCREEN_INDUSTRY_INDEX);
            this.changeTab(SectorConst.SCREEN_INDUSTRY_INDEX);
            if (selectIndex == 1) {
                industryConstituentsPanel.setSzForCurrentLabel();
            } else {
                industryConstituentsPanel.setShForCurrentLabel();
            }
            industryConstituentsPanel.changeSelectedIndustry(industryName);
        }
    }

    public IQTrapezoidTagPanel getTopPanel() {
        return tpanel;
    }

    @Override
    public void setColor() {
        Color titleBarBGColor = ResManager.getColor("AShareTitleBarBGColor");
        Color selectedTabsBGColor = ResManager.getColor("SectorScreen.SelectedTabsBGColor");
        Color unselectedTabsBGColor = ResManager.getColor("ShHkSectorScreen.unselectedTabsBGColor");
        Color selectedTabFgColor = ResManager.getColor("SectorScreen.SelectedTabFgColor");
        Color unelectedTabFgColor = ResManager.getColor("SectorScreen.UnselectedTabFgColor");
        Color selectedTagColor = ResManager.getColor("SectorScreen.tagPanelSelectedTagColor");

        tpanel.setBackground(titleBarBGColor);
        tpanel.setUnSelectedTabBgColor(unselectedTabsBGColor);
        tpanel.setUnSelectedTagTitleColor(unelectedTabFgColor);

        tpanel.setSelectedTabBgColor(selectedTabsBGColor);
        tpanel.setSelectedTagTitleColor(selectedTabFgColor);
        tpanel.setSectorScreenSelectedTagColor(selectedTagColor);
        tpanel.repaint();

        //        printButton.setIcon(new ImageIcon(this.getClass().getClassLoader()
        //                .getResource("resource/images/chart/printer_on.gif")));

        ImageIcon baseImage = new ImageIcon(this.getClass().getClassLoader()
                .getResource("resource/images/chart/printer_on.gif"));
        ImageIcon image = new ImageIcon();
        image.setImage(baseImage.getImage()
                .getScaledInstance(Math.max((int) (baseImage.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (baseImage.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
        printButton.setIcon(image);

        topRightPanel.setBackground(titleBarBGColor);

        topFiftySecPanel.setColor();
        localIndexConstituentsPanel.setColor();
        industryConstituentsPanel.setColor();
        aHSharePanel.setColor();
        shhkOverviewPanel.setColor();
        riskAlertListPanel.setColor();
    }

    @Override
    public void setFont() {
        tpanel.setTitleFont(ResManager.getFont("ShHkSectorScreen.TabTitleFont", autoResizeRatio));
        topFiftySecPanel.setFont();
        localIndexConstituentsPanel.setFont();
        industryConstituentsPanel.setFont();
        aHSharePanel.setFont();
        shhkOverviewPanel.setFont();
        riskAlertListPanel.setFont();
    }

    @Override
    public void setText() {
        List<String> titleList = tpanel.getTitles();
        titleList.clear();
        titleList.add(ResManager.getText("ShHkSectorScreen.ShanghaiHKConnectOverview"));
        titleList.add(ResManager.getText("ShHkSectorScreen.ASharesTop50"));
        titleList.add(ResManager.getText("ShHkSectorScreen.ChinaIndexConstituents"));
        titleList.add(ResManager.getText("ShHkSectorScreen.ASharesIndustry"));
        titleList.add(ResManager.getText("ShHkSectorScreen.AHShares"));
        titleList.add(ResManager.getText("ShHkSectorScreen.STList"));

        tpanel.repaint();

        ShHkSectorScreen.this.setTitle(tpanel.getTitles().get(tpanel.getSelectedIndex()));

        topFiftySecPanel.setText();
        localIndexConstituentsPanel.setText();
        industryConstituentsPanel.setText();
        aHSharePanel.setText();
        shhkOverviewPanel.setText();
        if (ResManager.getLanguage() == ResManager.ENG) {
            //            changeLabel.setIcon(ResManager.getIcon(StaticConst.ICON_SECTOR_HK_ENG));
            ImageIcon baseImage = ResManager.getIcon(StaticConst.ICON_SECTOR_HK_ENG);
            ImageIcon image = new ImageIcon();
            image.setImage(baseImage.getImage()
                    .getScaledInstance(Math.max((int) (baseImage.getIconWidth() * autoResizeRatio), 1),
                                       Math.max((int) (baseImage.getIconHeight() * autoResizeRatio), 1),
                                       Image.SCALE_DEFAULT));

            changeLabel.setIcon(image);
        } else {
            //            changeLabel.setIcon(ResManager.getIcon(StaticConst.ICON_SECTOR_HK_CHI));
            ImageIcon baseImage = ResManager.getIcon(StaticConst.ICON_SECTOR_HK_CHI);
            ImageIcon image = new ImageIcon();
            image.setImage(baseImage.getImage()
                    .getScaledInstance(Math.max((int) (baseImage.getIconWidth() * autoResizeRatio), 1),
                                       Math.max((int) (baseImage.getIconHeight() * autoResizeRatio), 1),
                                       Image.SCALE_DEFAULT));

            changeLabel.setIcon(image);
        }
        riskAlertListPanel.setText();
    }

    /** Key action */
    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_DECIMAL:
            deciPressed();
            break;
        case ScreenAction.KEY_ADD:
            addPressed();
            break;
        case ScreenAction.KEY_SUBTRANT:
            subtraitPressed();
            break;
        case ScreenAction.KEY_DIVIDE: // case ScreenAction.KEY_DIVIDE:
            dividPressed();
            break;
        case ScreenAction.KEY_UP:
            break;
        case ScreenAction.KEY_8:
            break;

        case ScreenAction.KEY_DOWN:
            break;
        case ScreenAction.KEY_2:
            break;
        case ScreenAction.KEY_LEFT: // case ScreenAction.KEY_DIVIDE:
            leftArrowPressed();
            break;
        case ScreenAction.KEY_RIGHT: // case ScreenAction.KEY_DIVIDE:
            rightArrowPressed();
            break;
        default:
            break;
        }
    }

    public void deciPressed() {
        switch (this.selectedIndex) {
        case SectorConst.SCREEN_TOP50_INDEX:
            topFiftySecPanel.changeTypeShOrSz();
            break;
        case SectorConst.SCREEN_INDUSTRY_INDEX:
            industryConstituentsPanel.changeTypeInSHOrAll();
            break;
        case SectorConst.SCREEN_ASHAREHKOVERVIEW_INDEX:
            shhkOverviewPanel.changeTypeShOrSz();
            break;
        case SectorConst.SCREEN_STLIST_INDEX:
            riskAlertListPanel.changeTypeShOrSz();
        default:
            break;
        }
    }

    public void leftArrowPressed() {
        switch (this.selectedIndex) {
        case SectorConst.SCREEN_TOP50_INDEX:
            topFiftySecPanel.scrollPane.scroll(SwingConstants.HORIZONTAL, -1);
            break;
        case SectorConst.SCREEN_CHINAINDEX_INDEX:
            localIndexConstituentsPanel.currSortTablePanel.sortTablePane.scroll(SwingConstants.HORIZONTAL, -1);
            break;
        case SectorConst.SCREEN_INDUSTRY_INDEX:
            if (industryConstituentsPanel.isIndustryPage()) {
                industryConstituentsPanel.industryTablePanel.sortTablePane.scroll(SwingConstants.HORIZONTAL, -1);
            } else {
                industryConstituentsPanel.sortTablePanel.sortTablePane.scroll(SwingConstants.HORIZONTAL, -1);
            }
            break;
        case SectorConst.SCREEN_AHSHARESZ_INDEX:
            aHSharePanel.scrollPane.scroll(SwingConstants.HORIZONTAL, -1);
        case SectorConst.SCREEN_ASHAREHKOVERVIEW_INDEX:
            shhkOverviewPanel.scrollPane.scroll(SwingConstants.HORIZONTAL, -1);
        default:
            break;
        }
    }

    public void rightArrowPressed() {
        switch (this.selectedIndex) {
        case SectorConst.SCREEN_TOP50_INDEX:
            topFiftySecPanel.scrollPane.scroll(SwingConstants.HORIZONTAL, 1);
            break;
        case SectorConst.SCREEN_CHINAINDEX_INDEX:
            localIndexConstituentsPanel.currSortTablePanel.sortTablePane.scroll(SwingConstants.HORIZONTAL, 1);
            break;
        case SectorConst.SCREEN_INDUSTRY_INDEX:
            if (industryConstituentsPanel.isIndustryPage()) {
                industryConstituentsPanel.industryTablePanel.sortTablePane.scroll(SwingConstants.HORIZONTAL, 1);
            } else {
                industryConstituentsPanel.sortTablePanel.sortTablePane.scroll(SwingConstants.HORIZONTAL, 1);
            }
            break;
        case SectorConst.SCREEN_AHSHARESZ_INDEX:
            aHSharePanel.scrollPane.scroll(SwingConstants.HORIZONTAL, 1);
        case SectorConst.SCREEN_ASHAREHKOVERVIEW_INDEX:
            shhkOverviewPanel.scrollPane.scroll(SwingConstants.HORIZONTAL, 1);
        default:
            break;
        }
    }

    public void addPressed() {
        switch (this.selectedIndex) {
        case SectorConst.SCREEN_TOP50_INDEX:
            topFiftySecPanel.scrollPane.scroll(SwingConstants.VERTICAL, 1);
            break;

        case SectorConst.SCREEN_CHINAINDEX_INDEX:
            localIndexConstituentsPanel.currSortTablePanel.sortTablePane.scroll(SwingConstants.VERTICAL, 1);
            break;

        case SectorConst.SCREEN_INDUSTRY_INDEX:
            if (industryConstituentsPanel.isIndustryPage()) {
                industryConstituentsPanel.industryTablePanel.sortTablePane.scroll(SwingConstants.VERTICAL, 1);
            } else {
                industryConstituentsPanel.sortTablePanel.sortTablePane.scroll(SwingConstants.VERTICAL, 1);
            }
            break;

        case SectorConst.SCREEN_AHSHARESZ_INDEX:
            aHSharePanel.scrollPane.scroll(SwingConstants.VERTICAL, 1);
        case SectorConst.SCREEN_ASHAREHKOVERVIEW_INDEX:
            shhkOverviewPanel.scrollPane.scroll(SwingConstants.VERTICAL, 1);
        case SectorConst.SCREEN_STLIST_INDEX:
            riskAlertListPanel.getScrollPane().scroll(SwingConstants.VERTICAL, 1);
        default:
            break;
        }
    }

    public void subtraitPressed() {
        switch (this.selectedIndex) {
        case SectorConst.SCREEN_TOP50_INDEX:
            topFiftySecPanel.scrollPane.scroll(SwingConstants.VERTICAL, -1);
            break;
        case SectorConst.SCREEN_CHINAINDEX_INDEX:
            localIndexConstituentsPanel.currSortTablePanel.sortTablePane.scroll(SwingConstants.VERTICAL, -1);
            break;
        case SectorConst.SCREEN_INDUSTRY_INDEX:
            if (industryConstituentsPanel.isIndustryPage()) {
                industryConstituentsPanel.industryTablePanel.sortTablePane.scroll(SwingConstants.VERTICAL, -1);
            } else {
                industryConstituentsPanel.sortTablePanel.sortTablePane.scroll(SwingConstants.VERTICAL, -1);
            }
        case SectorConst.SCREEN_AHSHARESZ_INDEX:
            aHSharePanel.scrollPane.scroll(SwingConstants.VERTICAL, -1);
        case SectorConst.SCREEN_ASHAREHKOVERVIEW_INDEX:
            shhkOverviewPanel.scrollPane.scroll(SwingConstants.VERTICAL, -1);
        case SectorConst.SCREEN_STLIST_INDEX:
            riskAlertListPanel.getScrollPane().scroll(SwingConstants.VERTICAL, -1);
        default:
            break;
        }
    }

    public void dividPressed() {
        int totalTape = tpanel.getTitles().size();
        int tapeIndexSelected = tpanel.getSelectedIndex();

        tapeIndexSelected = (this.selectedIndex + 1) % totalTape;

        tpanel.setSelectedIndex(tapeIndexSelected);
        changeTab(tapeIndexSelected);
    }

    public void setFocus() {
        super.setFocus();
        activePanel.setFocus();
    }

    public IndustryConstituentsPanel getIndustryConstituentsPanel() {
        return industryConstituentsPanel;
    }

    public JTextField getTextField() {
        return getIndustryConstituentsPanel().getStockCodeTextField();
    }

    public AShareTopFiftySecPanel getTopFiftySecPanel() {
        return topFiftySecPanel;
    }

    public SHHKConnectOverviewPanel getShhkOverviewPanel() {
        return shhkOverviewPanel;
    }

    public LocalIndexConstituentsPanel getLocalIndexConstituentsPanel() {
        return localIndexConstituentsPanel;
    }

    public InnerPanel getActivePanel() {
        return activePanel;
    }

    public AHSharePanel getAHSharePanel() {
        return aHSharePanel;
    }

    public RiskAlertBoardPanel getRiskAlertListPanel() {
        return riskAlertListPanel;
    }
}
