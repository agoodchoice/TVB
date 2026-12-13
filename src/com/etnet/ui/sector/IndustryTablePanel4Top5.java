package com.etnet.ui.sector;

import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Font;
import java.lang.reflect.InvocationTargetException;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.SwingConstants;

import com.etnet.client.IQController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;

public class IndustryTablePanel4Top5 extends JPanel {
    IQLabel gainerTitle = null;
    IQLabel losterTitle = null;
    IQLabel emptyTitle4gainer = null;
    IQLabel emptyTitle4loster = null;
    IndustryTablePanel tablePanel4UpChange = null;
    IndustryTablePanel tablePanel4DownChange = null;
    boolean isActive = false;
    double autoResizeRatio = IQController.monitorRatio;

    private String industryConsType = IndustryConstituentsPanel.INDUSTRY_CONSTITUENT;

    public IndustryTablePanel4Top5(String industrytype) {
        this.industryConsType = industrytype;
        createGUI();
    }

    public void createGUI() {
        gainerTitle = new IQLabel();
        losterTitle = new IQLabel();
        emptyTitle4gainer = new IQLabel("");
        emptyTitle4loster = new IQLabel("");
        gainerTitle.setHorizontalAlignment(SwingConstants.LEFT);
        losterTitle.setHorizontalAlignment(SwingConstants.LEFT);

        tablePanel4UpChange = new IndustryTablePanel(IndustryTablePanel.Top5UpChangeType, industryConsType);
        tablePanel4DownChange = new IndustryTablePanel(IndustryTablePanel.Top5DownChangeType, industryConsType);

        JScrollBar jDownlScrollBar = tablePanel4DownChange.sortTablePane.getHorizontalScrollBar();

        JScrollBar jUplScrollBar = tablePanel4UpChange.sortTablePane.getHorizontalScrollBar();

        tablePanel4DownChange.sortTablePane.setHorizontalScrollBar(tablePanel4UpChange.sortTablePane
                .getHorizontalScrollBar());

        plotLayout();

    }

    public void plotLayout() {

        this.removeAll();

        double[][] size = {
                { 5 * autoResizeRatio, UnResizableTableLayout.FILL },
                { 25 * autoResizeRatio, 145 * autoResizeRatio, 25 * autoResizeRatio, 150 * autoResizeRatio,
                        UnResizableTableLayout.FILL } };
        //        double[][] size = { { 5, UnResizableTableLayout.FILL }, { 25, 145, 25, 150, UnResizableTableLayout.FILL } };

        this.setLayout(new UnResizableTableLayout(size));
        this.add(gainerTitle, "1,0");
        this.add(losterTitle, "1,2");
        this.add(emptyTitle4gainer, "0,0");
        this.add(emptyTitle4loster, "0,2");

        this.add(tablePanel4UpChange, "0,1,1,1");
        this.add(tablePanel4DownChange, "0,3,1,3");
    }

    public synchronized void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        tablePanel4UpChange.update(obj);
        tablePanel4DownChange.update(obj);
    }

    public void setOutterPanel(OutterPanel outterPanel) {
        tablePanel4UpChange.setOutterPanel(outterPanel);
        tablePanel4DownChange.setOutterPanel(outterPanel);
    }

    public void setIndustryCodeList(List<String> industryCodeList) {
        // this.industryCodeList = industryCodeList;
        tablePanel4UpChange.setIndustryCodeList(industryCodeList);
        tablePanel4DownChange.setIndustryCodeList(industryCodeList);
    }

    public void setSzIndustryCodeList(List<String> industryCodeList) {
        tablePanel4UpChange.setSzIndustryCodeList(industryCodeList);
        tablePanel4DownChange.setSzIndustryCodeList(industryCodeList);
    }

    public void setActive() {
        // System.err.println("IndustryTablePanel4Top5.java  setActive =" + isActive);
        tablePanel4UpChange.setActive();
        tablePanel4DownChange.setActive();
        // tablePanel4DownChange.freshUI();
    }

    public void setActive(boolean isActive) {
        // System.err.println("IndustryTablePanel4Top5.java  setActive =" + isActive);
        tablePanel4UpChange.setActive(isActive, false);
        tablePanel4DownChange.setActive(isActive, false);
        // tablePanel4DownChange.freshUI();
    }

    public void setActive(boolean isActive, boolean selectSzStock) {
        // System.err.println("IndustryTablePanel4Top5.java  setActive =" + isActive);
        tablePanel4UpChange.setActive(isActive, selectSzStock);
        tablePanel4DownChange.setActive(isActive, selectSzStock);
        // tablePanel4DownChange.freshUI();
    }

    public void setColor() {
        Color txtColor = ResManager.getColor("codeTextLabelColor");
        Color bgColor = ResManager.getColor("MktOverviewScreen.typeHeaderBgColor");

        gainerTitle.setForeground(txtColor);
        losterTitle.setForeground(txtColor);

        gainerTitle.setOpaque(true);
        losterTitle.setOpaque(true);
        gainerTitle.setBackground(bgColor);
        losterTitle.setBackground(bgColor);

        emptyTitle4gainer.setOpaque(true);
        emptyTitle4gainer.setBackground(bgColor);

        emptyTitle4loster.setOpaque(true);
        emptyTitle4loster.setBackground(bgColor);

        tablePanel4UpChange.setColor();
        tablePanel4DownChange.setColor();

        // Color txtColor =ResManager.getColor("codeTextLabelColor");
        // Color bgClolr = ResManager.getColor("BackgroundColour");
        this.setBackground(bgColor);

        plotLayout();
    }

    public void setFont() {
        Font wordFont = ResManager.getFont("SectorScreen.IndustryTablePanel4Top5.wordFont", autoResizeRatio);
        gainerTitle.setFont(wordFont);
        losterTitle.setFont(wordFont);

        tablePanel4UpChange.setFont();
        tablePanel4DownChange.setFont();
    }

    public void setText() {
        gainerTitle.setText(ResManager.getText("SectorScreen.TodayGainer"));
        losterTitle.setText(ResManager.getText("SectorScreen.TodayLoser"));

        tablePanel4UpChange.setText();
        tablePanel4DownChange.setText();
    }
}
