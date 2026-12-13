package com.etnet.ui.sector;

import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Image;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.sector.screen.ShHkSectorScreen;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.FunctionView;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTrapezoidTagPanel;
import com.etnet.ui.componets.ScalePanel;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.PrintUtilities;
import com.etnet.ui.util.SectorConst;
import com.etnet.ui.util.SectorUtil;

public class SectorScreen extends Screen {
    private String code;

    public SectorScreen(Integer ID) {
        super(ID);
        this.createGUI();
        setCdSearchJPanel(getIndustryConstituentsPanel().cdSearchJPanel);
        this.setColor();
        this.setFont();
        this.setText();
    }

    TopFiftySecPanel topFiftySecPanel = new TopFiftySecPanel(this);
    LocalIndexConstituentsPanel localIndexConstituentsPanel = new LocalIndexConstituentsPanel(this);
    IndustryConstituentsPanel industryConstituentsPanel = new IndustryConstituentsPanel(this);
    AHSharePanel aHSharePanel = new AHSharePanel(this);
    SHHKConnectOverviewPanel shhkConnectOverviewPanel = new SHHKConnectOverviewPanel(this);
    OthersModulePanel othersModulePanel = new OthersModulePanel(this);
    JPanel currentPanel = new JPanel();
    JPanel topRightPanel = new JPanel();
    IQTrapezoidTagPanel tpanel;
    IQLabel changeLabel = new IQLabel();
    IQButton printButton = new IQButton();


    /** The index for the tabmenu */
    int selectedIndex = -1;
    final double autoResizeRatio = IQController.monitorRatio;

    public void setFrame(JFrame frame) {
        this.frame = frame;
        if (frame != null) {
            SectorScreen.this.setTitle(tpanel.getTitles().get(tpanel.getSelectedIndex()));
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
             * init panel
             */
            public void createGUI() {
                this.setSectorScreen(true);
                this.setTagHeight((int) (23 * autoResizeRatio));
                this.setForespace((int) (5 * autoResizeRatio));
                this.setTagStart((int) (4 * autoResizeRatio));

                //                this.setRatio(autoResizeRatio);
                //                this.setXratio(autoResizeRatio);
                //                this.setYratio(autoResizeRatio);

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
                { 1*autoResizeRatio, UnResizableTableLayout.FILL, 2*autoResizeRatio, 24*autoResizeRatio, 5*autoResizeRatio },
                { 4 *autoResizeRatio, UnResizableTableLayout.FILL, 4 *autoResizeRatio } }));
        
//        topRightPanel.setLayout(new UnResizableTableLayout(new double[][] {
//                { 1, UnResizableTableLayout.FILL, 2, 24 / topRightWidth, 5 },
//                { 4 / 30d, UnResizableTableLayout.FILL, 4 / 30d } }));
        //        topRightPanel.setLayout(new TableLayout(new double[][] {
        //                { 1 / topRightWidth, TableLayout.FILL, 2 / topRightWidth, 24 / topRightWidth,
        //                        5 / topRightWidth }, { 4 / 30d, TableLayout.FILL, 4 / 30d } }));
        changeLabel.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {
                if (!AccessRightController.getInstance().isHaveAShareAccessRight()) {
                    return;
                }
                boolean onlyOpen = false;
                boolean onlySzRight = false;
                if (!AccessRightController.getInstance().isHaveSHShareAccessRight()
                        && AccessRightController.getInstance().isHaveSZShareAccessRight()) {
                    onlySzRight = true;
                }

                FunctionView functionView = IQController.getInstance().getFunctionViewMap()
                        .get(IQClient.SH_ASHARES_SECTORE_ID);
                ShHkSectorScreen shHkSectorScreen = null;
                if (functionView != null && functionView instanceof ShHkSectorScreen) {
                    shHkSectorScreen = (ShHkSectorScreen) functionView;
                }

                Object option = StaticConst.SCREENOPTION_SH_SHARE_SECTOR_TOP50;
                if (screenType == StaticConst.SCREEN_TYPE_TOP50) {
                    if (onlySzRight) {
                        option = StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_TOP50;
                    } else {
                        option = StaticConst.SCREENOPTION_SH_SHARE_SECTOR_TOP50;
                        if (shHkSectorScreen != null
                                && SectorConst.TAB_SZ_STOCK == shHkSectorScreen.getTopFiftySecPanel().getTabPanel()
                                        .getSelectedIndex()) {
                            option = StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_TOP50;
                        }
                    }
                } else if (screenType == StaticConst.SCREEN_TYPE_INDEX) {
                    option = StaticConst.SCREENOPTION_ASHARE_SECTOR_INDEXCONSTITUENT;
                } else if (screenType == StaticConst.SCREEN_TYPE_INDUSTRY) {
                    if (onlySzRight) {
                        option = StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_INDUSTRY;
                    } else {
                        option = StaticConst.SCREENOPTION_SH_SHARE_SECTOR_INDUSTRY;
                        if (shHkSectorScreen != null
                                && SectorConst.TAB_SZ_STOCK == shHkSectorScreen.getIndustryConstituentsPanel()
                                        .getTabPanel().getSelectedIndex()) {
                            option = StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_INDUSTRY;
                        }

                    }
                } else if (screenType == StaticConst.SCREEN_TYPE_ASHARE) {
                    option = StaticConst.SCREENOPTION_ASHARE_SECTOR_AHSHARE;
                } else if (screenType == StaticConst.SCREEN_TYPE_HKASHAREOVERVIEW) {
                    if (onlySzRight) {
                        option = StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_SZHK;
                    } else {
                        option = StaticConst.SCREENOPTION_SH_SHARE_SECTOR_SHHK;
                        if (shHkSectorScreen != null
                                && (shHkSectorScreen.getShhkOverviewPanel().currSelectedLb == shHkSectorScreen
                                        .getShhkOverviewPanel().sz_hkNLabel)) {
                            option = StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_SZHK;
                        }
                    }
                } else if (screenType == StaticConst.SCREEN_TYPE_OTHERS) {
                    option = StaticConst.SCREENOPTION_SH_SHARE_SECTOR_SHHK;
                    if (shHkSectorScreen != null && shHkSectorScreen.getActivePanel().isActive()) {
                        onlyOpen = true;
                    }
                }

                Map putMap = IQController.putOption(IQClient.SH_ASHARES_SECTORE_ID, option);
                if (onlyOpen) {
                    putMap.put(StaticConst.SCREENPARAM_NO_CHANGE, StaticConst.NO_REFRESH);
                } else {
                    // add by silva 2015-08-03
                    SectorUtil.getInstance().addChangeFlagToMap(putMap, IQClient.SH_ASHARES_SECTORE_ID, option);
                }
                if (onlySzRight) {
                    putMap.put(StaticConst.SCREENPARAM_FROMTYPE, StaticConst.FROMTYPE_SHARE_MKT);
                }

                IQController.getInstance().userPressedMenuitem(IQClient.SH_ASHARES_SECTORE_ID, putMap);
            }
        });
        topRightPanel.add(changeLabel, "1, 1");
        topRightPanel.add(printButton, "3, 1");
       
        double width = 780d;
        //        double[][] size = { { UnResizableTableLayout.FILL, topRightWidth / width }, { 30, UnResizableTableLayout.FILL } };
        //        this.setLayout(new UnResizableTableLayout(size));
        //double[][] size = { { UnResizableTableLayout.FILL, topRightWidth / width }, { 30 * autoResizeRatio, UnResizableTableLayout.FILL } };
        //this.setLayout(new UnResizableTableLayout(size));
//        double[][] size = { { UnResizableTableLayout.FILL, (topRightWidth + 10 * autoResizeRatio) / width },
//                { 30 * autoResizeRatio, UnResizableTableLayout.FILL } };
        double[][] size = { { UnResizableTableLayout.FILL,topRightWidth *autoResizeRatio }, { 30*autoResizeRatio, UnResizableTableLayout.FILL } };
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

    public void changeTab(int selectedIndex) {
        currentPanel.removeAll();
        activePanel.setActive(false);
        this.selectedIndex = selectedIndex;
        if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
            changeLabel.setVisible(true);
        }
        switch (selectedIndex) {
        case 0:
            activePanel = topFiftySecPanel;
            screenType = StaticConst.SCREEN_TYPE_TOP50;
            break;
        case 1:
            activePanel = localIndexConstituentsPanel;
            screenType = StaticConst.SCREEN_TYPE_INDEX;
            break;
        case 2:
            activePanel = industryConstituentsPanel;
            screenType = StaticConst.SCREEN_TYPE_INDUSTRY;
            break;
        case 3:
            activePanel = aHSharePanel;
            screenType = StaticConst.SCREEN_TYPE_ASHARE;
            break;
        case 4:
            activePanel = shhkConnectOverviewPanel;
            screenType = StaticConst.SCREEN_TYPE_HKASHAREOVERVIEW;
            break;
        case 5:
            activePanel = othersModulePanel;
            screenType = StaticConst.SCREEN_TYPE_OTHERS;
            break;
        }
        currentPanel.add(activePanel, "0,0");
        this.setTitle(tpanel.getTitles().get(tpanel.getSelectedIndex()));
        activePanel.setActive(true);
        this.revalidate();
        this.repaint();
        activePanel.setFocus();
    }

    public static void main(String[] args) {
        JFrame f = new JFrame();
        Container c = f.getContentPane();
        double size[][] = { { UnResizableTableLayout.FILL }, { UnResizableTableLayout.FILL } };
        c.setLayout(new UnResizableTableLayout(size));
        JPanel j1 = new ScalePanel();
        c.add(j1, "0,0");

        j1.setLayout(new UnResizableTableLayout(size));
        j1.add(new SectorScreen(999999), "0,0");

        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setSize(new Dimension(700 + 8, 700 + 30));
        f.setVisible(true);
    }

    public void active(String code) {
        changeTab(tpanel.getSelectedIndex());
    }

    public synchronized void active(Map<Object, Object> linkInfoMap) {
        Object changeObj = linkInfoMap.get(StaticConst.SCREENPARAM_NO_CHANGE);
        if (changeObj == StaticConst.NO_REFRESH) {
            return;
        }

        boolean isOtherOption = false;
        Object option = linkInfoMap.get(StaticConst.SCREENPARAM_OPTION);
        if (option == StaticConst.SCREENOPTION_SECTOR_TOP50) {
            tpanel.setSelectedIndex(0);
        } else if (option == StaticConst.SCREENOPTION_SECTOR_INDEXCONSTITUENT) {
            tpanel.setSelectedIndex(1);
        } else if (option == StaticConst.SCREENOPTION_SECTOR_INDUSTRY) {
            tpanel.setSelectedIndex(2);
        } else if (option == StaticConst.SCREENOPTION_SECTOR_ASHARE) {
            tpanel.setSelectedIndex(3);
        } else if (option == StaticConst.SCREENOPTION_SECTOR_HKSH) {
            tpanel.setSelectedIndex(4);
        } else if (option == StaticConst.SCREENOPTION_SECTOR_OTHERS || option == StaticConst.SCREENOPTION_SECTOR_DTDC
                || option == StaticConst.SCREENOPTION_SECTOR_ADR || option == StaticConst.SCREENOPTION_SECTOR_REITS
                || option == StaticConst.SCREENOPTION_SECTOR_ETF || option == StaticConst.SCREENOPTION_SECTOR_HOT 
                || option == StaticConst.SCREENOPTION_SECTOR_VCM) {
            tpanel.setSelectedIndex(5);
            isOtherOption = true;
        }

        if (isOtherOption) {
            this.active("");
            othersModulePanel.getTabPanel().setSelectedIndex(getSelectIndex(option));
            
            // System.err.println("code=" + code);
            if(option == StaticConst.SCREENOPTION_SECTOR_VCM){
                String hightlightCode = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
                Object IS_VCM_AM = linkInfoMap.get(StaticConst.IS_VCM_AM);
                if(IS_VCM_AM !=null && hightlightCode!=null){
                    String realCode = hightlightCode + (Boolean.TRUE.equals(IS_VCM_AM)? "_v1":"_v2");//real code = nssCode request code
                    othersModulePanel.setHighlightCode4VCM(realCode);
                }
            }
        } else if (option == StaticConst.SCREENOPTION_SECTOR_INDUSTRY) {
            code = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
            if (code != null && !code.equals("")) {
                if (!industryConstituentsPanel.isActive) {
                    industryConstituentsPanel.industryAndCodeInit();
                }
                industryConstituentsPanel.changeStockCode(code);
                String industryCode = Util.getCodeIndustry(code);
                industryConstituentsPanel.changeToCodePage(industryCode);
                changeTab(tpanel.getSelectedIndex());
                industryConstituentsPanel.setStockHighlightByCode(code);
            } else {
                this.active("");
            }
        } else if (option == StaticConst.SCREENOPTION_SECTOR_INDEXCONSTITUENT) {
            String code = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
            if (code != null) {
                localIndexConstituentsPanel.changeCode(code);
            }
            this.active("");
        } else {
            this.active("");
        }
    }

    private int getSelectIndex(Object option) {
        int retIndex = 0;
        if (option == StaticConst.SCREENOPTION_SECTOR_ADR) {
            retIndex = 1;
        } else if (option == StaticConst.SCREENOPTION_SECTOR_REITS) {
            retIndex = 2;
        } else if (option == StaticConst.SCREENOPTION_SECTOR_ETF) {
            retIndex = 3;
        } else if (option == StaticConst.SCREENOPTION_SECTOR_HOT) {
            retIndex = 4;
        }else if (option == StaticConst.SCREENOPTION_SECTOR_VCM) {
            retIndex = 5;
        }
        return retIndex;
    }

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

    public synchronized void update_inAWT(DataStruct obj) {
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
                } else if (shhkConnectOverviewPanel.isActive()) {
                    shhkConnectOverviewPanel.update(obj);
                } else if (othersModulePanel.isActive()) {
                    othersModulePanel.update(obj);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void changToIndConstituentsWithSpecIndustry(String industryName) {
        if (industryName != null && !industryName.equals("")) {
            tpanel.setSelectedIndex(2);
            this.changeTab(2);
            industryConstituentsPanel.changeSelectedIndustry(industryName);
        }
    }

    public IQTrapezoidTagPanel getTopPanel() {
        return tpanel;
    }

    @Override
    public void setColor() {
        Color titleBarBGColor = ResManager.getColor("TitleBarBGColor");
        Color selectedTabsBGColor = ResManager.getColor("SectorScreen.SelectedTabsBGColor");
        Color unselectedTabsBGColor = ResManager.getColor("SectorScreen.UnselectedTabsBGColor");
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
        shhkConnectOverviewPanel.setColor();
        othersModulePanel.setColor();
        if (!AccessRightController.getInstance().isHaveAShareAccessRight()) {
            changeLabel.setVisible(false);
        }
    }

    @Override
    public void setFont() {
        //tpanel.setTitleFont(ResManager.getFont("SectorScreen.TabTitleFont"));
        Font tabTitleFont = ResManager.getFont("SectorScreen.TabTitleFont");
        Font tabTitleFontAutoResize = new Font(tabTitleFont.getName(), tabTitleFont.getStyle(), (int) (tabTitleFont
                .getSize() * autoResizeRatio));
        tpanel.setTitleFont(tabTitleFontAutoResize);

        topFiftySecPanel.setFont();
        localIndexConstituentsPanel.setFont();
        industryConstituentsPanel.setFont();
        aHSharePanel.setFont();
        shhkConnectOverviewPanel.setFont();
        othersModulePanel.setFont();
    }

    @Override
    public void setText() {
        List<String> titleList = tpanel.getTitles();
        titleList.clear();
        titleList.add(ResManager.getText("SectorScreen.TopFitfySec"));
        titleList.add(ResManager.getText("SectorScreen.LocalIndexConstituent"));
        titleList.add(ResManager.getText("SectorScreen.IndustryOverviewTitle"));
        titleList.add(ResManager.getText("SectorScreen.AShareComparision"));
        titleList.add(ResManager.getText("SectorScreen.SHHKOverview"));
        titleList.add(ResManager.getText("SectorScreen.Others"));
        tpanel.repaint();

        SectorScreen.this.setTitle(tpanel.getTitles().get(tpanel.getSelectedIndex()));

        topFiftySecPanel.setText();
        localIndexConstituentsPanel.setText();
        industryConstituentsPanel.setText();
        aHSharePanel.setText();
        shhkConnectOverviewPanel.setText();
        othersModulePanel.setText();
        if (ResManager.getLanguage() == ResManager.ENG) {
            ImageIcon baseImage = ResManager.getIcon(StaticConst.ICON_SECTOR_SSE_ENG);
            ImageIcon image = new ImageIcon();
            image.setImage(baseImage.getImage()
                    .getScaledInstance(Math.max((int) (baseImage.getIconWidth() * autoResizeRatio), 1),
                                       Math.max((int) (baseImage.getIconHeight() * autoResizeRatio), 1),
                                       Image.SCALE_DEFAULT));

            changeLabel.setIcon(image);
        } else {
            ImageIcon baseImage = ResManager.getIcon(StaticConst.ICON_SECTOR_SSE_CHI);
            ImageIcon image = new ImageIcon();
            image.setImage(baseImage.getImage()
                    .getScaledInstance(Math.max((int) (baseImage.getIconWidth() * autoResizeRatio), 1),
                                       Math.max((int) (baseImage.getIconHeight() * autoResizeRatio), 1),
                                       Image.SCALE_DEFAULT));

            changeLabel.setIcon(image);
        }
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
            // subtraitPressed();
            break;

        case ScreenAction.KEY_DOWN:
            break;
        case ScreenAction.KEY_2:
            // subtraitPressed();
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
        case 0:
            topFiftySecPanel.changeTypeInFifty();
            break;
        case 2:
            industryConstituentsPanel.changeTypeInFifty();
            break;
        case 4:
            shhkConnectOverviewPanel.changeTypeShOrSz();
            break;
        case 5:
            othersModulePanel.changeDifferentPanel();
            break;
        default:
            break;
        }
    }

    public void leftArrowPressed() {
        switch (this.selectedIndex) {
        case 0:
            topFiftySecPanel.scrollPane.scroll(SwingConstants.HORIZONTAL, -1);
            break;
        case 1:
            localIndexConstituentsPanel.currSortTablePanel.sortTablePane.scroll(SwingConstants.HORIZONTAL, -1);
            break;
        case 2:
            if (industryConstituentsPanel.isIndustryPage()) {
                industryConstituentsPanel.industryTablePanel.sortTablePane.scroll(SwingConstants.HORIZONTAL, -1);
            } else {
                industryConstituentsPanel.sortTablePanel.sortTablePane.scroll(SwingConstants.HORIZONTAL, -1);
            }
            break;
        case 3:
            aHSharePanel.scrollPane.scroll(SwingConstants.HORIZONTAL, -1);
        case 4:
            shhkConnectOverviewPanel.scrollPane.scroll(SwingConstants.HORIZONTAL, -1);
        case 5:
            othersModulePanel.getScrollPane().scroll(SwingConstants.HORIZONTAL, -1);
        default:
            break;
        }
    }

    public void rightArrowPressed() {
        switch (this.selectedIndex) {
        case 0:
            topFiftySecPanel.scrollPane.scroll(SwingConstants.HORIZONTAL, 1);
            break;
        case 1:
            localIndexConstituentsPanel.currSortTablePanel.sortTablePane.scroll(SwingConstants.HORIZONTAL, 1);
            break;
        case 2:
            if (industryConstituentsPanel.isIndustryPage()) {
                industryConstituentsPanel.industryTablePanel.sortTablePane.scroll(SwingConstants.HORIZONTAL, 1);
            } else {
                industryConstituentsPanel.sortTablePanel.sortTablePane.scroll(SwingConstants.HORIZONTAL, 1);
            }
            break;
        case 3:
            aHSharePanel.scrollPane.scroll(SwingConstants.HORIZONTAL, 1);
        case 4:
            shhkConnectOverviewPanel.scrollPane.scroll(SwingConstants.HORIZONTAL, 1);
        case 5:
            othersModulePanel.getScrollPane().scroll(SwingConstants.HORIZONTAL, 1);
        default:
            break;
        }

    }

    public void addPressed() {
        switch (this.selectedIndex) {
        case 0:
            topFiftySecPanel.scrollPane.scroll(SwingConstants.VERTICAL, 1);
            break;
        case 1:
            localIndexConstituentsPanel.currSortTablePanel.sortTablePane.scroll(SwingConstants.VERTICAL, 1);
            break;
        case 2:
            if (industryConstituentsPanel.isIndustryPage()) {
                industryConstituentsPanel.industryTablePanel.sortTablePane.scroll(SwingConstants.VERTICAL, 1);
            } else {
                industryConstituentsPanel.sortTablePanel.sortTablePane.scroll(SwingConstants.VERTICAL, 1);
            }
            break;
        case 3:
            aHSharePanel.scrollPane.scroll(SwingConstants.VERTICAL, 1);
        case 4:
            shhkConnectOverviewPanel.scrollPane.scroll(SwingConstants.VERTICAL, 1);
        case 5:
            othersModulePanel.getScrollPane().scroll(SwingConstants.VERTICAL, 1);
        default:
            break;
        }
    }

    public void subtraitPressed() {
        switch (this.selectedIndex) {
        case 0:
            topFiftySecPanel.scrollPane.scroll(SwingConstants.VERTICAL, -1);
            break;
        case 1:
            localIndexConstituentsPanel.currSortTablePanel.sortTablePane.scroll(SwingConstants.VERTICAL, -1);
            break;
        case 2:
            if (industryConstituentsPanel.isIndustryPage()) {
                industryConstituentsPanel.industryTablePanel.sortTablePane.scroll(SwingConstants.VERTICAL, -1);
            } else {
                industryConstituentsPanel.sortTablePanel.sortTablePane.scroll(SwingConstants.VERTICAL, -1);
            }
        case 3:
            aHSharePanel.scrollPane.scroll(SwingConstants.VERTICAL, -1);
        case 4:
            shhkConnectOverviewPanel.scrollPane.scroll(SwingConstants.VERTICAL, -1);
        case 5:
            othersModulePanel.getScrollPane().scroll(SwingConstants.VERTICAL, -1);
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

    public InnerPanel getActivePanel() {
        return activePanel;
    }

    public TopFiftySecPanel getTopFiftySecPanel() {
        return topFiftySecPanel;
    }

    public LocalIndexConstituentsPanel getLocalIndexConstituentsPanel() {
        return localIndexConstituentsPanel;
    }

    public AHSharePanel getAHSharePanel() {
        return aHSharePanel;
    }

    public SHHKConnectOverviewPanel getShhkConnectOverviewPanel() {
        return shhkConnectOverviewPanel;
    }

    public OthersModulePanel getOthersModulePanel() {
        return othersModulePanel;
    }

}
