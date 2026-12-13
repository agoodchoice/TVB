package com.etnet.ui.portfolio.summary;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.JTableHeader;

import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.portfolio.summary.bean.SummaryDataAccess;
import com.etnet.ui.translog.Util;

public class TopTenPanel extends JPanel {
    Color bgColor;
    Color titleBgColor;
    private int showMode = 1;
    private int profitOrLoss;
    public static final int SHOWPERCENT = 0;
    public static final int SHOWPROFITLOSS = 1;
    public static final int PROFIT = 0;
    public static final int LOSS = 1;
    private SummaryDataAccess dataAccess;

    IQLabel titleLabel = new IQLabel();
    IQTable table = new IQTable();
    TopTenTableCellRenderer renderer = new TopTenTableCellRenderer();
    TopTenTableModel model = new TopTenTableModel();

    Color redColor;
    Color greenColor;
    Font wordFont;

    public TopTenPanel() {
        setColor();
        setFont();
        setText();
        createGUI();
    }

    public void createGUI() {
        double height = 264;
        double[][] size = { { TableLayout.FILL }, { 22 / height, 22 / height, 240 / height } };
        this.setLayout(new TableLayout(size));
        this.setBackground(bgColor);
        titleLabel.setOpaque(true);
        this.add(titleLabel, "0,0");
        this.add(table.getTableHeader(), "0,1");
        this.add(table, "0,2");

        table.setModel(model);
        table.setDefaultRenderer(Object.class, renderer);
        table.setRowHeight(22);
        table.setRowSelectionAllowed(false);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader th = table.getTableHeader();
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(renderer);
    }

    public static void main(String[] args) {
        TopTenPanel topTenPanel = new TopTenPanel();
        topTenPanel.setShowModeAndProfit(SHOWPERCENT, PROFIT);
        Util.testPanel(topTenPanel, 400, 264);
    }

    public void refresh() {
        model.fireTableDataChanged();
    }

    public void update(DataStruct obj) {
        ;
    }

    public int getShowMode() {
        return showMode;
    }

    public void setShowMode(int showMode) {
        this.showMode = showMode;
        model.setShowMode(showMode);
        renderer.setShowMode(showMode);
        model.fireTableRowsUpdated(-1, -1);
        model.fireTableDataChanged();
        setTableColumnWidth();
        if (profitOrLoss == PROFIT) {
            if (showMode == SHOWPERCENT)
                titleLabel.setText(top10PerProfitStock);
            else
                titleLabel.setText(top10ProfitStock);
        } else {
            if (showMode == SHOWPERCENT)
                titleLabel.setText(top10PerLossStock);
            else
                titleLabel.setText(top10LossStock);
        }
    }

    String top10ProfitStock;
    String top10PerProfitStock;
    String top10LossStock;
    String top10PerLossStock;

    public int getProfitOrLoss() {
        return profitOrLoss;
    }

    public void setProfitOrLoss(int profitOrLoss) {
        this.profitOrLoss = profitOrLoss;
        model.setProfitOrLoss(profitOrLoss);
        renderer.setProfitOrLoss(profitOrLoss);
        if (profitOrLoss == PROFIT) {
            titleLabel.setForeground(redColor);
        } else {
            titleLabel.setForeground(greenColor);
        }
    }

    public void setShowModeAndProfit(int showMode, int profitOrLoss) {
        setProfitOrLoss(profitOrLoss);
        setShowMode(showMode);
    }

    private void setTableColumnWidth() {
        Util.setColumnWidth(table, new int[] { 28, 67+15, 135, 144 - 8-15, 77 + 8 });
    }

    public void setColor() {
        bgColor = ResManager.getColor("Title_Bar_BG");
        int upDwonStyle = ResManager.getUpDownStyle();
        if (upDwonStyle == 0) {
            redColor = ResManager.getColor("ProfitColor");
            greenColor = ResManager.getColor("LossColor");
        } else if (upDwonStyle == 1) {
            greenColor = ResManager.getColor("ProfitColor");
            redColor = ResManager.getColor("LossColor");
        }
        titleBgColor = ResManager.getColor("topTenPanelBGColor");
        titleLabel.setBackground(titleBgColor);
        this.setBackground(bgColor);
        table.setBackground(bgColor);
        renderer.setColor();
    }

    public void setFont() {
        wordFont = ResManager.getFont("PortfolioScreen.summaryTitleText");
        titleLabel.setBaseFont(wordFont);
        renderer.setFont();
        model.fireTableDataChanged();
    }

    public void setText() {
        top10ProfitStock = ResManager.getText("PortfolioScreen.summary.top10ProfitStock");
        top10PerProfitStock = ResManager.getText("PortfolioScreen.summary.top10PerProfitStock");
        top10LossStock = ResManager.getText("PortfolioScreen.summary.top10LossStock");
        top10PerLossStock = ResManager.getText("PortfolioScreen.summary.top10PerLossStock");
        setShowMode(this.showMode);
        renderer.setText();
        model.setText();
        model.fireTableRowsUpdated(-1, -1);
        setTableColumnWidth();
    }

    public SummaryDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(SummaryDataAccess dataAccess) {
        this.dataAccess = dataAccess;
        renderer.setDataAccess(dataAccess);
        model.setDataAccess(dataAccess);
    }

}
