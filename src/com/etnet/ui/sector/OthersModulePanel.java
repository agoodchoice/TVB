package com.etnet.ui.sector;

import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;

import com.etnet.client.IQController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQAbstractTabPanel;
import com.etnet.ui.componets.IQDividLineTabbedPane;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;

public class OthersModulePanel extends InnerPanel {
    private static final long serialVersionUID = 1L;

    private JPanel topPanel = new JPanel();
    private IQLabel cornerLabel = new IQLabel();

    private DTDCPanel dtdcPanel;
    private ADRPerformancePanel adrPerformancePanel;
    private ReitsPanel reitsPanel;
    private ETFPanel etfPanel;
    private VcmPanel vcmPanel;
    private HotSectorPanel hotSectorPanel;
    private JPanel currentPanel = new JPanel();

    private InnerPanel activePanel;
    private IQScrollPane scrollPane;
    private IQAbstractTabPanel tabPanel = new IQDividLineTabbedPane();
    double autoResizeRatio = IQController.monitorRatio;

    public OthersModulePanel(Screen screen) {
        super();
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    private void initPanel() {
        dtdcPanel = new DTDCPanel(screen, topPanel);
        adrPerformancePanel = new ADRPerformancePanel(screen, topPanel);
        reitsPanel = new ReitsPanel(screen);
        etfPanel = new ETFPanel(screen, topPanel);
        vcmPanel = new VcmPanel(screen);
        hotSectorPanel = new HotSectorPanel(screen, topPanel);
        dtdcPanel.setRateLabelVisible(true);
        adrPerformancePanel.setRateLabelVisible(false);
        hotSectorPanel.setComboBoxVisible(false);
        etfPanel.setEtfBtnVisible(false);
        activePanel = dtdcPanel;
    }

    public void createGUI() {
        double width = 780d;
        double topHeight = 33d;

        //        double[][] size = { { UnResizableTableLayout.FILL }, { 33, UnResizableTableLayout.FILL } };
        double[][] size = { { UnResizableTableLayout.FILL }, { 33 * autoResizeRatio, UnResizableTableLayout.FILL } };

        double[][] topPanelSize = {
                { 2 * autoResizeRatio, UnResizableTableLayout.PREFERRED, 5 * autoResizeRatio,
                        UnResizableTableLayout.FILL, 70 * autoResizeRatio, 130 * autoResizeRatio, 20 * autoResizeRatio,
                        70 * autoResizeRatio, 5 * autoResizeRatio },
                { 5 * autoResizeRatio, UnResizableTableLayout.FILL, 5 * autoResizeRatio } };
        //        double[][] topPanelSize = {
        //                { 2 / width, UnResizableTableLayout.PREFERRED , 5 / width, UnResizableTableLayout.FILL, 70, 130, 20, 70, 5 / width },
        //                { 5 / topHeight, UnResizableTableLayout.FILL, 5 / topHeight } };

        topPanel.setLayout(new UnResizableTableLayout(topPanelSize));
        topPanel.add(tabPanel, "1, 1");

        initPanel();

        cornerLabel.setOpaque(true);

        this.setLayout(new UnResizableTableLayout(size));
        this.add(topPanel, "0,0");

        currentPanel.setLayout(new UnResizableTableLayout(new double[][] { { UnResizableTableLayout.FILL },
                { UnResizableTableLayout.FILL } }));
        currentPanel.add(dtdcPanel, "0,0");

        this.add(currentPanel, "0,1");

        tabPanel.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                changeOrderType(tabPanel.getSelectedIndex());
            }
        });

    }

    public synchronized void update(DataStruct obj) {
        if (obj != null) {
            try {
                activePanel.update(obj);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void setColor() {
        Color topFiftyHeadBGColor = ResManager.getColor("topFiftyHeadBGColor");
        topPanel.setBackground(topFiftyHeadBGColor);
        cornerLabel.setBackground(ResManager.getColor("RowBGColor_1"));

        adrPerformancePanel.setColor();
        dtdcPanel.setColor();
        reitsPanel.setColor();
        etfPanel.setColor();
        this.vcmPanel.setColor();
        hotSectorPanel.setColor();

        Color linkFgColor = ResManager.getColor("LinkWithoutSearchColor");
        Color textColor = ResManager.getColor("TextColor");
        tabPanel.setBackground(null);
        tabPanel.setTabSelectedTextColor(textColor);
        tabPanel.setTabUnSelectedTextColor(linkFgColor);
        tabPanel.setLineColor(textColor);
    }

    public void setHighlightCode4VCM(String code){
        this.vcmPanel.setHighlightCode(code);
    }
    
    public void setFont() {
        adrPerformancePanel.setFont();
        dtdcPanel.setFont();
        reitsPanel.setFont();
        etfPanel.setFont();
        this.vcmPanel.setFont();
        hotSectorPanel.setFont();

        tabPanel.setFont();
        Font panelHighlightFont = ResManager
                .getFont("ShHkSectorScreen.SH_HK_OverviewSelectedTypeFont", autoResizeRatio);
        tabPanel.setTabSelectedTextFont(panelHighlightFont);
        Font wordFont = ResManager.getFont("ShHkSectorScreen.SH_HK_OverviewFont", autoResizeRatio);
        tabPanel.setFont(wordFont);
    }

    public void setText() {
        adrPerformancePanel.setText();
        dtdcPanel.setText();
        reitsPanel.setText();
        etfPanel.setText();
        this.vcmPanel.setText();
        hotSectorPanel.setText();

        tabPanel.clearData();
        tabPanel.setAlign(IQAbstractTabPanel.LEFT_ALIGNMENT);
        tabPanel.addTab(ResManager.getText("SectorScreen.DTDCTabTxt"));
        tabPanel.addTab(ResManager.getText("SectorScreen.ADR"));
        tabPanel.addTab(ResManager.getText("SectorScreen.Reits"));
        tabPanel.addTab(ResManager.getText("SectorScreen.ETF"));
        tabPanel.addTab(ResManager.getText("SectorScreen.HotSector"));
        tabPanel.addTab(ResManager.getText("SectorScreen.vcm"));
    }

    public boolean isActive() {
        return activePanel.isActive();
    }

    public synchronized void setActive(boolean isActive) {
        activePanel.setActive(isActive);
    }

    private void changeOrderType(int index) {
        currentPanel.removeAll();

        dtdcPanel.setRateLabelVisible(false);
        adrPerformancePanel.setRateLabelVisible(false);
        hotSectorPanel.setComboBoxVisible(false);
        etfPanel.setEtfBtnVisible(false);

        activePanel.setActive(false);
        if (index == 1) {
            adrPerformancePanel.setRateLabelVisible(true);
            activePanel = adrPerformancePanel;
        } else if (index == 2) {
            activePanel = reitsPanel;
        } else if (index == 3) {
            etfPanel.setEtfBtnVisible(true);
            activePanel = etfPanel;
        } else if (index == 4) {
            hotSectorPanel.setComboBoxVisible(true);
            activePanel = hotSectorPanel;
        } else if (index == 5) {
           //index. hotSectorPanel.setComboBoxVisible(true);
            activePanel = this.vcmPanel;
        }        else {
            dtdcPanel.setRateLabelVisible(true);
            activePanel = dtdcPanel;
        }
        activePanel.setActive(true);
        currentPanel.add(activePanel, "0,0");

        screen.revalidate();
        screen.repaint();
    }

    public IQScrollPane getScrollPane() {
        if (tabPanel.getSelectedIndex() == 1) {
            scrollPane = adrPerformancePanel.scrollPane;
        } else if (tabPanel.getSelectedIndex() == 2) {
            scrollPane = reitsPanel.getScrollPane();
        } else if (tabPanel.getSelectedIndex() == 3) {
            scrollPane = etfPanel.getScrollPane();
        } else if (tabPanel.getSelectedIndex() == 4) {
            scrollPane = hotSectorPanel.getScrollPane();
        } else if (tabPanel.getSelectedIndex() == 5) {
            scrollPane = this.vcmPanel.getScrollPane();
        } else {
            scrollPane = dtdcPanel.scrollPane;
        }

        return scrollPane;
    }

    public void changeDifferentPanel() {
        int selectedIndex = tabPanel.getSelectedIndex();
        int idx = (selectedIndex + 1) % 6;
        tabPanel.setSelectedIndex(idx);
    }

    @Override
    public void setFocus() {
        activePanel.setFocus();
    }

    public IQAbstractTabPanel getTabPanel() {
        return tabPanel;
    }

}
