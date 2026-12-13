package com.etnet.ui.portfolio.summary;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.lang.reflect.InvocationTargetException;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.JTableHeader;

import com.etnet.client.Parameters;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.portfolio.summary.bean.SummaryDataAccess;
import com.etnet.ui.translog.Util;

public class OverviewPanel extends JPanel {
    SummaryDataAccess dataAccess;
    IQLabel moneyTypeNoticeLabel = new IQLabel();
    IQScrollPane scrollPane = new IQScrollPane();
    IQLabel scrollCornerLabel = new IQLabel();

    public OverviewPanel() {
        setText();
        setColor();
        setFont();
        createGUI();
    }

    IQLabel titleLabel = new IQLabel();
    IQTable table = new IQTable();
    OverviewTableModel model = new OverviewTableModel();
    OverviewTableCellRenderer renderer = new OverviewTableCellRenderer();

    Color bgColor;
    Color titleColor;
    private JPanel headerPanel;

    public void createGUI() {
        moneyTypeNoticeLabel.setHorizontalAlignment(IQLabel.RIGHT);
        headerPanel = createHeaderPanel();
        // double width = 475;
        double height = 202;
        double[][] size = { { TableLayout.FILL }, { 25 / height, 25 / height, 150 / height, 2 / height } };
        this.setLayout(new TableLayout(size));
        this.add(headerPanel, "0,0");
        if (Parameters.portfolioFiles <= 5) {
            this.add(table.getTableHeader(), "0,1");
            this.add(table, "0,2");
            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        } else {
            // table.setNeedAutoResize(true);
            table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());
            scrollCornerLabel.setOpaque(true);
            scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, scrollCornerLabel);
            scrollPane.getViewport().add(table);
            this.add(scrollPane, "0,1,0,2");
        }

        table.setModel(model);
        table.setDefaultRenderer(Object.class, renderer);
        table.setRowHeight(25);
        table.setRowSelectionAllowed(false);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader th = table.getTableHeader();
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(renderer);

        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);

        setTableColumnWidth();
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new TableLayout(new double[][] { { 0.5, TableLayout.FILL, 0.02 }, { TableLayout.FILL } }));
        panel.add(this.titleLabel, "0,0");
        // panel.add(this.moneyTypeNoticeLabel, "1,0");
        return panel;
    }

    public static void main(String[] args) {
        OverviewPanel panel = new OverviewPanel();
        panel.setDataAccess(new SummaryDataAccess());
        Util.testPanel(panel, 475, 187);
    }

    private void setTableColumnWidth() {
        if (Parameters.portfolioFiles <= 5) {
            Util.setColumnWidth(table, new int[] { 29, 151, 90, 107, 98 });
        } else {
            int[] newWidths = new int[] { 29, 141, 80, 97, 92 };
            Util.setColumnWidth(table, newWidths);
        }
    }

    public boolean isActive() {
        return false;
    }

    public void setActive(boolean isActive) {
        ;
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        ;
    }

    public SummaryDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(SummaryDataAccess dataAccess) {
        this.dataAccess = dataAccess;
        model.setDataAccess(dataAccess);
        renderer.setDataAccess(dataAccess);
    }

    public void refresh() {
        model.fireTableDataChanged();
    }

    public void setText() {
        titleLabel.setText(ResManager.getText("PortfolioScreen.summary.portfolioOverview"));
        model.setText();
        model.fireTableRowsUpdated(-1, -1);
        setTableColumnWidth();
        moneyTypeNoticeLabel.setText(ResManager.getText("PortfolioScreen.MoneyTypeNotice"));
    }

    public void setFont() {
        Font titleFont = ResManager.getFont("PortfolioScreen.summaryTitleText");
        titleLabel.setBaseFont(titleFont);
        renderer.setFont();
        moneyTypeNoticeLabel.setBaseFont(ResManager.getFont("PortfolioScreen.bottomoText"));
    }

    public void setColor() {
        bgColor = ResManager.getColor("Background_colour");
        // titleColor = ResManager.getColor("Text_Link");
        titleColor = ResManager.getColor("OverviewPanelBGColor");
        titleLabel.setForeground(titleColor);
        this.setBackground(bgColor);
        renderer.setColor();
        table.setBackground(bgColor);
        scrollCornerLabel.setBackground(bgColor);
        moneyTypeNoticeLabel.setForeground(titleColor);
        // shadowColor = new Color(121, 139, 155);
        // this.setBorder(BorderFactory.createLineBorder(shadowColor));
    }
}
