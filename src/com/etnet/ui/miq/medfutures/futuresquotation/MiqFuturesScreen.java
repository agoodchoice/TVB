package com.etnet.ui.miq.medfutures.futuresquotation;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.border.Border;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQTrapezoidTagPanel;
import com.etnet.ui.futures.futuresquotation.bean.FuturesQuotationDataAccess;
import com.etnet.ui.mainwindowbar.indexbar.Componet.AHFTStatusScreen;
import com.etnet.ui.miq.medfutures.dualfuture.MedDualFuturePanel;

public class MiqFuturesScreen extends Screen {
    public static final int SINGLE_FUTURE_TAB = 0;
    public static final int DUAL_FUTURE_TAB = 1;
    private int currTag = SINGLE_FUTURE_TAB;

    private JPanel headerPanel;
    private IQTrapezoidTagPanel tabPanel;

    private MedSingleFuturePanel medSingleFuturePanel;
    private MedDualFuturePanel meddualFuturePanel;
    private JPanel currPanel;

    AHFTStatusScreen AHFTStatusProvider = new AHFTStatusScreen() {
        public void AHFTStatusChanged(int AHFTStatus) {
            MiqFuturesScreen.this.changeAfhtStatus();
        }
    };

    public FuturesQuotationDataAccess getDataAccess() {
        return medSingleFuturePanel.getDataAccess();
    }
    public void changeAfhtStatus() {
        this.setText();
    }

    public MiqFuturesScreen(Integer ID) {
        super(ID);
        this.creatGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    public void active(Map<Object, Object> linkInfoMap) {
        String code = (String) linkInfoMap.get(StaticConst.SCREENPARAM_CODE);
        if (code == null || code.equals(""))
            code = StaticConst.DEFAULTCODE_HK;
        Object option = linkInfoMap.get(StaticConst.SCREENPARAM_OPTION);
        if (option == StaticConst.SCREENOPTION_MKTOVERVIEW_LOCALINDEX) {
            tabPanel.setSelectedIndex(0);
            this.changeTag(0);
        } else if (option == StaticConst.SCREENOPTION_MKTOVERVIEW_GLOBALINDEX) {
            tabPanel.setSelectedIndex(1);
            this.changeTag(1);
        }
        active(code);
    }

    public void active(String code) {
        switch (currTag) {
        case SINGLE_FUTURE_TAB:
            medSingleFuturePanel.setActive(true);
            break;
        case DUAL_FUTURE_TAB:
            meddualFuturePanel.setActive(true);
            break;
        }

        AHFTStatusProvider.active("HSI");
    }

    private void changeTag(int index) {
        currTag = index;

        if (medSingleFuturePanel.getParent() == currPanel) {
            currPanel.remove(medSingleFuturePanel);
            medSingleFuturePanel.setActive(false);
        }
        if (meddualFuturePanel.getParent() == currPanel) {
            currPanel.remove(meddualFuturePanel);
            meddualFuturePanel.setActive(false);
        }
        if (currTag == 0)
            currPanel.remove(medSingleFuturePanel);
        if (currTag == 1)
            currPanel.remove(meddualFuturePanel);

        currTag = index;

        switch (currTag) {
        case SINGLE_FUTURE_TAB: {
            currPanel.add(medSingleFuturePanel, "0, 0");
            medSingleFuturePanel.setActive(true);
            medSingleFuturePanel.setDefaultFocus();
            break;
        }
        case DUAL_FUTURE_TAB: {
            currPanel.add(meddualFuturePanel, "0, 0");
            meddualFuturePanel.setActive(true);
            meddualFuturePanel.setDefaultFocus();
            break;
        }
        default: {
        }
        }

        currPanel.revalidate();
        currPanel.repaint();
    }

    public void clearData() {

    }

    public void creatGUI() {
        headerPanel = new JPanel();
        tabPanel = new IQTrapezoidTagPanel() {
            public void createGUI() {
                this.setTagHeight(18); // 33
                this.setForespace(5);
                this.setTagStart(4);

                this.setTitles(new ArrayList<String>());
                this.addMouseListener(new MouseAdapter() {
                    public void mousePressed(MouseEvent e) {
                        int changed = actionMouse(e);
                        if (changed == IQTrapezoidTagPanel.TAG_CHANGED) {
                            changeTag(tabPanel.getSelectedIndex());
                        }
                    }
                });
            }
        };
        
        tabPanel.setRoundRectStyle(true);
        medSingleFuturePanel = new MedSingleFuturePanel(this);
        meddualFuturePanel = new MedDualFuturePanel(this);
        currPanel = new JPanel(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        currPanel.add(medSingleFuturePanel, "0, 0");

        double BW = 600d;
        // double BH = 350d;
        // double[][] size = { { TableLayout.FILL }, { 24 / BH, TableLayout.FILL } };
        double BH = 310d;
        double[][] size = { { TableLayout.FILL }, { 23 / BH, TableLayout.FILL } };
        double[][] headerPanelSize = { { 3 / BW, 95 / BW, TableLayout.FILL, 175 / BW, 3 / BW, 80 / BW, 3 / BW },
                { 1, TableLayout.FILL, 1 } };

        Border border_01 = BorderFactory.createMatteBorder(0, 0, 1, 0, Color.WHITE);
        Border border_02 = BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(163, 163, 163));
        Border border_03 = BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(213, 211, 215));
        Border compoundBorder = BorderFactory.createCompoundBorder(border_02, border_01);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(border_03, compoundBorder));
        headerPanel.setLayout(new TableLayout(headerPanelSize));
        headerPanel.add(tabPanel, "1, 1, 2, 2");
        this.setLayout(new TableLayout(size));
        this.add(headerPanel, "0,0");
        this.add(currPanel, "0,1");
    }

    public String getScreenType() {
        switch (currTag) {
        case SINGLE_FUTURE_TAB:
            screenType = StaticConst.SCREEN_TYPE_LOCAL_INDEX;
            break;
        case DUAL_FUTURE_TAB:
            screenType = StaticConst.SCREEN_TYPE_GLOBAL_INDEX;
            break;
        }
        return screenType;
    }

    public void inactive() {
        switch (currTag) {
        case SINGLE_FUTURE_TAB:
            medSingleFuturePanel.setActive(false);
            break;
        case DUAL_FUTURE_TAB:
            meddualFuturePanel.setActive(false);
            break;
        }

        AHFTStatusProvider.inactive();
    }

    @Override
    public boolean isBelongToFIQ() {
        return false;
    }

    @Override
    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_DIVIDE: {
            int index = (currTag + 1) % 3;
            tabPanel.setSelectedIndex(index);
            this.changeTag(index);
            break;
        }
        case ScreenAction.KEY_ADD: {
            proccessChangePage(key);
            break;
        }
        case ScreenAction.KEY_SUBTRANT: {
            proccessChangePage(key);
            break;
        }
        default:
            break;
        }
    }

    private void proccessChangePage(int key) {
        int direction = 1;
        switch (key) {
        case ScreenAction.KEY_ADD: {
            direction = 1;
            break;
        }
        case ScreenAction.KEY_SUBTRANT: {
            direction = -1;
            break;
        }
        default: {
            break;
        }
        }

        switch (currTag) {
        case SINGLE_FUTURE_TAB:
            break;
        case DUAL_FUTURE_TAB:
            break;
        }
    }

    @Override
    public void setColor() {
        Color titleBarBGColor = ResManager.getColor("TitleBarBGColor");
        Color selectedTabsBGColor = ResManager.getColor("MktOverviewScreen.SelectedTabsBGColor");
        Color unselectedTabsBGColor = ResManager.getColor("MktOverviewScreen.UnselectedTabsBGColor");
        Color selectedTabFgColor = ResManager.getColor("MktOverviewScreen.SelectedTabFgColor");
        Color unelectedTabFgColor = ResManager.getColor("MktOverviewScreen.UnselectedTabFgColor");

        headerPanel.setBackground(titleBarBGColor);
        tabPanel.setBackground(titleBarBGColor);
        tabPanel.setUnSelectedTabBgColor(unselectedTabsBGColor);
        tabPanel.setUnSelectedTagTitleColor(unelectedTabFgColor);
        tabPanel.setSelectedTabBgColor(selectedTabsBGColor);
        tabPanel.setSelectedTagTitleColor(selectedTabFgColor);

        medSingleFuturePanel.setColor();
        meddualFuturePanel.setColor();
    }

    @Override
    public void setFocus() {
        headerPanel.setFocusable(true);
        // headerPanel.requestFocusInWindow();
        switch (currTag) {
        case SINGLE_FUTURE_TAB:
            medSingleFuturePanel.setDefaultFocus();
            break;
        case DUAL_FUTURE_TAB:
            meddualFuturePanel.setDefaultFocus();
            break;
        }
    }

    @Override
    public void setFont() {
        Font tabTitleFont = ResManager.getFont("MiqFuturesScreen.TabTitleFont");
        tabPanel.setTitleFont(tabTitleFont); // TODO revise method name ?
        medSingleFuturePanel.setFont();
        meddualFuturePanel.setFont();
    }

    @Override
    public void setText() {
        List<String> titleList = tabPanel.getTitles();
        titleList.clear();
        titleList.add(ResManager.getText("IQMenuBar.FutureOption_MenuItem_FuturesQuotation"));
        titleList.add(ResManager.getText("IQMenuBar.FutureOption_MenuItem_DualFutures"));
        medSingleFuturePanel.setText();
        meddualFuturePanel.setText();
    }

    public void update(DataStruct dataStruct) {
        if (dataStruct != null) {
            if (medSingleFuturePanel.isActive()) {
                medSingleFuturePanel.update(dataStruct);
            } else if (meddualFuturePanel.isDefActive()) {
                meddualFuturePanel.update(dataStruct);
            } else {
            }
        }
    }
}
