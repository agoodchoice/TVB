package com.etnet.ui.ashare.multiquote.panel;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQTabbedPane;

public class HorizontalAShareQuotePanel extends QuarterAShareQuotePanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    protected IQTabbedPane bigTabbedPane;
    private String[] fiveMinChartTxt = new String[3];
    private String[] assistantDataTxt = new String[3];
    private List<TabPanel> bigEnableTabList = new ArrayList<TabPanel>();
    private AShareFiveMuniteChartPanel fiveMuniteChartPanel;
    private AShareAssistantDataPanel sssistantDataPanel;

    public HorizontalAShareQuotePanel(Screen screen) {
        super(screen);
        reCreateGUI();
    }

    private void reCreateGUI() {
        for (int i = 0; i < 3; i++) {
            fiveMinChartTxt[i] = ResManager.getText("SingleQuoteScreen.fiveMinChartTxt", i);
            assistantDataTxt[i] = ResManager.getText("SingleQuoteScreen.assistantDataTxt", i);
        }
        fiveMuniteChartPanel = new AShareFiveMuniteChartPanel(this.screen);
        sssistantDataPanel = new AShareAssistantDataPanel(this.screen);
        bigTabbedPane = new IQTabbedPane(IQTabbedPane.RIGHT_STYLE);
        bigTabbedPane.addTab(fiveMuniteChartPanel, fiveMinChartTxt);
        bigTabbedPane.addTab(sssistantDataPanel, assistantDataTxt);
        bigEnableTabList.add(fiveMuniteChartPanel);
        bigEnableTabList.add(sssistantDataPanel);
        bigTabbedPane.setDivideRatio(0.06);
        bigTabbedPane.setEnableTabList(bigEnableTabList);
        bigTabbedPane.setCurrSelectedTab(fiveMuniteChartPanel);
        layoutGUI();
    }

    protected void layoutGUI() {
        this.removeAll();
        final double BW = 890D;
        double[][] size = { { (210 + 15) / BW, 1, (210 + 15 - 4) / BW, 1, TableLayout.FILL }, { 1, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(leftPanel, "0, 0, 0, 1");
        this.add(shangHaiControlPanel, "2,0,2,1");
        this.add(bigTabbedPane, "4, 0, 2, 1");
        this.revalidate();
    }

    public void inactive() {
        super.inactive();
        if (bigTabbedPane.getActivePanel() == fiveMuniteChartPanel) {
            fiveMuniteChartPanel.inactive();
        } else if (bigTabbedPane.getActivePanel() == sssistantDataPanel) {
            sssistantDataPanel.inactive();
        }
    }

    public void destory() {
        super.destory();
        this.screen = null;
        this.removeAll();
        this.fiveMuniteChartPanel.destory();
        this.sssistantDataPanel.setScreen(null);
        this.sssistantDataPanel.removeAll();
        this.sssistantDataPanel = null;
    }

    public void changeSecCode(String newCode) {
        super.changeSecCode(newCode);
        bigTabbedPane.getActivePanel().changeSecCode(newCode);
    }

    public void clearData() {
        super.clearData();
        bigTabbedPane.clearData();
    }

    public void update(String key, Object value) {
        if (bigTabbedPane.getActivePanel() == sssistantDataPanel) {
            sssistantDataPanel.updateField(key, value);
        }
    }

    public void setColor() {
        super.setColor();
        Color tabBG = ResManager.getColor("TabBG");
        Color highlightLine = ResManager.getColor("HighlightLine");
        Color selectedTabsText = ResManager.getColor("SelectedTabsText");
        Color selectedTabsBG = ResManager.getColor("SelectedTabsBG");
        Color selectedTabsBorder = ResManager.getColor("SelectedTabsBorder");
        Color unselectedTabsText = ResManager.getColor("UnselectedTabsText");
        Color unselectedTabsBG = ResManager.getColor("UnselectedTabsBG");
        Color unselectedShadowTo = ResManager.getColor("UnselectedShadowTo");
        Color unselectedTabsBorder = ResManager.getColor("UnselectedTabsBorder");
        bigTabbedPane.setColors(tabBG, highlightLine, unselectedTabsBG, unselectedTabsText, unselectedTabsBorder,
                                selectedTabsBG, selectedTabsText, selectedTabsBorder, unselectedShadowTo);
        bigTabbedPane.setColor();
    }

    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_DECIMAL: {
            bigTabbedPane.switchTab(this.getNextTabPanel(bigTabbedPane.getEnableTabList(), bigTabbedPane
                    .getActiveTabPanel()));
            break;
        }
        default:
            break;
        }
    }

    public TabPanel getNextTabPanel(List<TabPanel> enableList, TabPanel currTabPanel) {
        TabPanel nextTabPanel = null;
        if ((enableList != null) && (enableList.size() > 0) && (currTabPanel != null)) {
            int i = enableList.indexOf(currTabPanel);
            int max = enableList.size();
            nextTabPanel = enableList.get((++i) % max);
        }
        return nextTabPanel;
    }

    public void setFont() {
        super.setFont();

        bigTabbedPane.setBaseFont(ResManager.getFont("TabFont_MultiQuote"));
        bigTabbedPane.setFont();
    }

    public void setText() {
        super.setText();

        bigTabbedPane.setLanguage(ResManager.getLanguage());
        bigTabbedPane.setText();
    }
}
