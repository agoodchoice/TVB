package com.etnet.ui.miq.medmenubar;

import static com.etnet.client.StaticConst.SCREENOPTION_NEWS_ETNETNEWS;
import static com.etnet.client.StaticConst.SCREENOPTION_WARCBBC_WARMONITORING;

import java.awt.Color;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.ImageIcon;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.UIUtil;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.MiqMenuButton;

import info.clearthought.layout.TableLayout;

public class MedMenuBar extends Screen {
    private List<MedMenu> menuList = new ArrayList<MedMenu>();
    private MenuListener menuListener = new MenuListener();

    public MedMenuBar() {
        createGUI();
        setColor();
        setFont();
        setText();
    }

    public void createGUI() {
        menuList.clear();
        // menuList.add(new MedMenu(1, "resource/images/miq/MedMktOverview.gif"));
        // menuList.add(new MedMenu(2, "resource/images/miq/MedSingleQuote.gif"));
        // menuList.add(new MedMenu(3, "resource/images/miq/MedDualQuote.gif"));
        // menuList.add(new MedMenu(4, "resource/images/miq/MedMultiQuote.gif"));
        // menuList.add(new MedMenu(5, "resource/images/miq/MedTranSummary.gif"));
        // menuList.add(new MedMenu(6, "resource/images/miq/MedTop50.gif"));
        // menuList.add(new MedMenu(7, "resource/images/miq/MedPortFolio.gif"));
        // menuList.add(new MedMenu(8, "resource/images/miq/MedFuture.gif"));
        // menuList.add(new MedMenu(9, "resource/images/miq/MedOption.gif"));
        // menuList.add(new MedMenu(10,"resource/images/miq/MedWarCBBC.gif"));
        // menuList.add(new MedMenu(11, "resource/images/miq/MedChart.gif"));
        // menuList.add(new MedMenu(12, "resource/images/miq/MedNews.gif"));
        // menuList.add(new MedMenu(13, "resource/images/miq/MedCompInfo.gif"));

        menuList.add(createMedMenu(IQClient.MED_SINGLE_QUOTE_ID, null, "resource/images/miq/MedSingleQuote.gif",
                                   "resource/images/miq/MedSingleQuote_disable.gif"));
        menuList.add(createMedMenu(IQClient.MED_DUAL_QUOTE_ID, null, "resource/images/miq/MedDualQuote.gif",
                                   "resource/images/miq/MedDualQuote_disable.gif"));
        menuList.add(createMedMenu(IQClient.MED_MUTI_QUOTE_ID, null, "resource/images/miq/MedMultiQuote.gif",
                                   "resource/images/miq/MedMultiQuote_disable.gif"));
        menuList.add(createMedMenu(IQClient.MED_WARRANT_MONITOR_LIST, SCREENOPTION_WARCBBC_WARMONITORING,
                                   "resource/images/miq/MedWarCBBC.gif", "resource/images/miq/MedWarCBBC_disable.gif"));
        menuList.add(createMedMenu(IQClient.MED_FUTURE_ID, null, "resource/images/miq/MedFuture.gif",
                                   "resource/images/miq/MedFuture_disable.gif"));
        menuList.add(createMedMenu(IQClient.MED_OPTION_ID, null, "resource/images/miq/MedOption.gif",
                                   "resource/images/miq/MedOption_disable.gif"));
        menuList.add(createMedMenu(IQClient.MED_TRANSACTION_ID, null, "resource/images/miq/MedTranSummary.gif",
                                   "resource/images/miq/MedTranSummary_disable.gif"));
        menuList.add(createMedMenu(IQClient.MED_TOP_RANKING_ID, null, "resource/images/miq/MedTop50.gif",
                                   "resource/images/miq/MedTop50_disable.gif"));
        menuList.add(createMedMenu(IQClient.MED_MKT_OVERVIEW_ID, null, "resource/images/miq/MedMktOverview.gif",
                                   "resource/images/miq/MedMktOverview_disable.gif"));
        menuList.add(createMedMenu(IQClient.MED_PORTFOLIO_ID, null, "resource/images/miq/MedPortFolio.gif",
                                   "resource/images/miq/MedPortFolio_disable.gif"));
        // menuList.add(new MedMenu(IQClient.MED_WARRANT_MEMO_ID, null, "resource/images/miq/MedWarCBBC.gif"));
        // menuList.add(new MedMenu(IQClient.MED_WAR_CBBC_ID, null, "resource/images/miq/MedWarCBBC.gif"));// This is
        // added
        // for test turn
        // over
        menuList.add(createMedMenu(IQClient.NEWS_ID, SCREENOPTION_NEWS_ETNETNEWS, "resource/images/miq/MedNews.gif",
                                   "resource/images/miq/MedNews_disable.gif"));
        menuList.add(createMedMenu(IQClient.CHART_ID, null, "resource/images/miq/MedChart.gif",
                                   "resource/images/miq/MedChart_disable.gif"));
        menuList.add(createMedMenu(IQClient.COMPANY_INFO_ID, null, "resource/images/miq/MedCompInfo.gif",
                                   "resource/images/miq/MedCompInfo_disable.gif"));
        
        double[] rowSize = null;
        //7.8 add Chart Genie  CHART_GENIE_RT_ID
        if (AccessRightController.getInstance().isChartGenieRT()) {
            menuList.add(createMedMenu(IQClient.CHART_GENIE_RT_ID, null, "resource/images/miq/MedChartGenie.gif",
                    "resource/images/miq/MedChartGenie_disable.gif"));
            rowSize = new double[17];
        } else if (AccessRightController.getInstance().isChartGenieDL()) {
            menuList.add(createMedMenu(IQClient.CHART_GENIE_DL_ID, null, "resource/images/miq/MedChartGenie.gif",
                    "resource/images/miq/MedChartGenie_disable.gif"));
            rowSize = new double[17];
        } else {
            rowSize = new double[16];
        }
        
        for (int i = 0; i < rowSize.length; i++) {
            if (i == (rowSize.length - 1)) {
                rowSize[i] = TableLayout.FILL;
            } else {
                rowSize[i] = 1.0 / rowSize.length;
            }
        }
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, rowSize }));

        String dotStr = ",";
        int row = 0;
        int col = 0;

        for (MedMenu menu : menuList) {
            this.add(menu, col + dotStr + (row++));
        }
    }

    public void update(DataStruct dataStruct) {
    }

    public void setColor() {
        this.setBackground(new Color(230, 229, 215));
    }

    @Override
    public void setText() {
        super.setText();
        for (MedMenu menu : menuList) {
            if (!IQClient.getInstance().getAccessRightController().isPermitted(menu.getFuncViewID())) {
                menu.setToolTipText(ResManager.getText("Miq.NoRightAccessToolTip"));
            } else {
                if (menu.getFuncViewID().equals(IQClient.MED_SINGLE_QUOTE_ID)) {
                    menu.setToolTipText(ResManager.getText("MiqMenu.tooltipQuote"));
                } else if (menu.getFuncViewID().equals(IQClient.MED_DUAL_QUOTE_ID)) {
                    menu.setToolTipText(ResManager.getText("MiqMenu.tooltipDualQuote"));
                } else if (menu.getFuncViewID().equals(IQClient.MED_MUTI_QUOTE_ID)) {
                    menu.setToolTipText(ResManager.getText("MiqMenu.tooltipMultiQuote"));
                } else if (menu.getFuncViewID().equals(IQClient.MED_WARRANT_MONITOR_LIST)) {
                    menu.setToolTipText(ResManager.getText("MiqMenu.tooltipWarCBBC"));
                } else if (menu.getFuncViewID().equals(IQClient.MED_FUTURE_ID)) {
                    menu.setToolTipText(ResManager.getText("MiqMenu.tooltipFutures"));
                } else if (menu.getFuncViewID().equals(IQClient.MED_OPTION_ID)) {
                    menu.setToolTipText(ResManager.getText("MiqMenu.tooltipOptions"));
                } else if (menu.getFuncViewID().equals(IQClient.MED_TRANSACTION_ID)) {
                    menu.setToolTipText(ResManager.getText("MiqMenu.tooltipTrans"));
                } else if (menu.getFuncViewID().equals(IQClient.MED_TOP_RANKING_ID)) {
                    menu.setToolTipText(ResManager.getText("MiqMenu.tooltipTop50"));
                } else if (menu.getFuncViewID().equals(IQClient.MED_MKT_OVERVIEW_ID)) {
                    menu.setToolTipText(ResManager.getText("MiqMenu.tooltipIndexes"));
                } else if (menu.getFuncViewID().equals(IQClient.MED_PORTFOLIO_ID)) {
                    menu.setToolTipText(ResManager.getText("MiqMenu.tooltipPortfolio"));
                } else if (menu.getFuncViewID().equals(IQClient.NEWS_ID)) {
                    menu.setToolTipText(ResManager.getText("MiqMenu.tooltipNews"));
                } else if (menu.getFuncViewID().equals(IQClient.CHART_ID)) {
                    menu.setToolTipText(ResManager.getText("MiqMenu.tooltipChart"));
                } else if (menu.getFuncViewID().equals(IQClient.COMPANY_INFO_ID)) {
                    menu.setToolTipText(ResManager.getText("MiqMenu.tooltipCompInfo"));
                } else if (menu.getFuncViewID().equals(IQClient.CHART_GENIE_RT_ID)) {
                    menu.setToolTipText(ResManager.getText("MiqMenu.tooltipChartGenie"));
                } else if (menu.getFuncViewID().equals(IQClient.CHART_GENIE_DL_ID)) {
                    menu.setToolTipText(ResManager.getText("MiqMenu.tooltipChartGenie"));
                }
            }
        }
    }

    private MedMenu createMedMenu(Integer funcViewID, Object screenOption, String iconPath, String disableIconPath) {
        MedMenu result = new MedMenu(funcViewID, screenOption, iconPath);

        if (!IQClient.getInstance().getAccessRightController().isPermitted(funcViewID)) {
            result.setDisabledIcon(new ImageIcon(this.getClass().getClassLoader().getResource(disableIconPath)));
            result.setToolTipText(ResManager.getText("Miq.NoRightAccessToolTip"));
            result.setEnabled(false);
        }
        UIUtil.enableMouseMoveHandStyle(result);

        return result;
    }

    private class MedMenu extends MiqMenuButton {
        private Integer funcViewID;
        private Object screenOption;

        public Object getScreenOption() {
            return screenOption;
        }

        public void setScreenOption(Object screenOption) {
            this.screenOption = screenOption;
        }

        public Integer getFuncViewID() {
            return funcViewID;
        }

        public void setFuncViewID(Integer funcViewID) {
            this.funcViewID = funcViewID;
        }

        public MedMenu(Integer funcViewID, Object screenOption, String iconPath) {
            this.setFuncViewID(funcViewID);
            this.setScreenOption(screenOption);
            this.addActionListener(menuListener);

            this.setIcon(new ImageIcon(this.getClass().getClassLoader().getResource(iconPath)));
            this.setOpaque(false);
            this.setMargin(new Insets(0, 0, 0, 0));
            this.setFocusPainted(false);
            this.setContentAreaFilled(false);
            this.setFocusable(false);
        }
    }

    private class MenuListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            Object obj = e.getSource();
            if (!(obj instanceof MedMenu)) {
                return;
            }

            MedMenu menu = (MedMenu) obj;
            Integer funcViewID = menu.getFuncViewID();
            Object screenOption = menu.getScreenOption();
            IQController.getInstance()
                    .userPressedMenuitem(funcViewID, IQController.putOption(funcViewID, screenOption));
        }
    }
}
