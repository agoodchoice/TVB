package com.etnet.ui.sector;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;
import java.util.HashMap;
import java.util.Map;

import javax.swing.ImageIcon;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.sector.panel.RiskAlertBoardPanel;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.sector.bean.StockDataAccess;
import com.etnet.ui.sector.bean.StockInfoComparator;

public class SortHeaderTableRenderer extends DefaultTableCellRenderer {
    Font tableHeaderFont = null;
    Font font;
    Color bgColor = null;
    ImageIcon ascImage = ResManager.getIcon(StaticConst.ICON_ASC_02);
    ImageIcon descImage = ResManager.getIcon(StaticConst.ICON_DESC_02);
    ImageIcon image = new ImageIcon();
    Color fgColor = null;
    Color sectorHeaderFGColor;
    Color topFiftyHeaderFGColor, topFiftyHeaderColumeTitleText;

    StockDataAccess dataAccess;

    public StockDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(StockDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    Map<Integer, Integer> sortMap = new HashMap<Integer, Integer>();

    private String infoType = "";
    double autoResizeRatio = IQController.monitorRatio;

    public SortHeaderTableRenderer(String type) {
        super();
        infoType = type;
        sortMap.put(StockInfoComparator.ORDERBY_CODE, 0);
        sortMap.put(StockInfoComparator.ORDERBY_NAME, 1);
        sortMap.put(StockInfoComparator.ORDERBY_NOMINAL, 2);
        sortMap.put(StockInfoComparator.ORDERBY_STOCKCHANGE, 3);
        sortMap.put(StockInfoComparator.ORDERBY_STOCKCHANGEPERCENT, 4);
        if (infoType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE)) {
            sortMap.put(StockInfoComparator.ORDERBY_TURNOVER, 5);
            sortMap.put(StockInfoComparator.ORDERBY_HIGHNOMINAL, 6);
            sortMap.put(StockInfoComparator.ORDERBY_LOWNOMINAL, 7);
            sortMap.put(StockInfoComparator.ORDERBY_PERATIO, 8);
        } else if (infoType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)
                || infoType.equals(SHHKConnectOverviewPanel.SH_HK_CONNECT_OVERVIEW)
                || infoType.equals(SHHKConnectOverviewPanel.HK_SH_CONNECT_OVERVIEW)) {
            sortMap.put(StockInfoComparator.ORDERBY_TURNOVER, 6);
            sortMap.put(StockInfoComparator.ORDERBY_STOCKCONNECTTYPE, 7);
            sortMap.put(StockInfoComparator.ORDERBY_HIGHNOMINAL, 8);
            sortMap.put(StockInfoComparator.ORDERBY_LOWNOMINAL, 9);
            sortMap.put(StockInfoComparator.ORDERBY_PERATIO, 10);
        } else if (infoType.equals(RiskAlertBoardPanel.RISK_ALERT_LIST)) {
            sortMap.put(StockInfoComparator.ORDERBY_TURNOVER, 6);
            sortMap.put(StockInfoComparator.ORDERBY_HIGHNOMINAL, 7);
            sortMap.put(StockInfoComparator.ORDERBY_LOWNOMINAL, 8);
            sortMap.put(StockInfoComparator.ORDERBY_PERATIO, 9);
        } else {
            sortMap.put(StockInfoComparator.ORDERBY_TURNOVER, 6);
            sortMap.put(StockInfoComparator.ORDERBY_HIGHNOMINAL, 7);
            sortMap.put(StockInfoComparator.ORDERBY_LOWNOMINAL, 8);
            sortMap.put(StockInfoComparator.ORDERBY_MARKETCAP, 9);
            sortMap.put(StockInfoComparator.ORDERBY_PERATIO, 10);
        }
        this.setFont();
        this.setColor();
    }

    public int getSortColumn() {
        if (dataAccess != null) {
            int order = dataAccess.getOrder();
            Integer columnNo = sortMap.get(order);
            if (columnNo != null)
                return columnNo;
        }
        return -1;
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        font = tableHeaderFont;
        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            //            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * ratioDetect));
        }
        this.setFont(font);
        if (infoType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE) && column == 7) {
            this.setHorizontalAlignment(SwingConstants.RIGHT);
        } else {
            this.setHorizontalAlignment(SwingConstants.CENTER);
        }

        if (column == getSortColumn()) {
            IQTable t = (IQTable) table;
            int width = (int) Math.rint(table.getRowHeight() * 12d / t.getBaseRowHeight());
            if (width == 0)
                width = 1;
            if (dataAccess.isAsc())
//                image.setImage(ascImage.getImage().getScaledInstance(width, width, Image.SCALE_DEFAULT));
                image.setImage(ascImage.getImage()
                               .getScaledInstance(Math.max((int) (ascImage.getIconWidth() * autoResizeRatio), 1),
                                                  Math.max((int) (ascImage.getIconHeight() * autoResizeRatio), 1),
                                                  Image.SCALE_DEFAULT));
            else
//                image.setImage(descImage.getImage().getScaledInstance(width, width, Image.SCALE_DEFAULT));
                image.setImage(descImage.getImage()
                               .getScaledInstance(Math.max((int) (descImage.getIconWidth() * autoResizeRatio), 1),
                                                  Math.max((int) (descImage.getIconHeight() * autoResizeRatio), 1),
                                                  Image.SCALE_DEFAULT));
            this.setIcon(image);
            this.setIconTextGap(0);
            this.setHorizontalTextPosition(SwingConstants.LEFT);
            this.setForeground(sectorHeaderFGColor);
        } else {
            this.setIcon(null);
            this.setForeground(fgColor);
        }
        this.setBackground(bgColor);
        setForeground(topFiftyHeaderColumeTitleText);
        this.setValue(value);
        return this;
    }

    public void setColor() {
        bgColor = ResManager.getColor("RowBGColor_1");
        fgColor = ResManager.getColor("ColumeTitleText");
        sectorHeaderFGColor = ResManager.getColor("sectorHeaderFGColor");
        topFiftyHeaderFGColor = ResManager.getColor("topFiftyHeaderFGColor");
        topFiftyHeaderColumeTitleText = ResManager.getColor("topFiftyHeaderColumeTitleText");
    }

    public void setFont() {
        tableHeaderFont = ResManager.getFont("SectorScreen.TableHeaderFont", autoResizeRatio);
    }

    public static double ratioDetect = 1.0d;

    public void setFontbyRatio(double ratio) {
        tableHeaderFont = ResManager.getFont("SectorScreen.TableHeaderFont",autoResizeRatio);
        this.ratioDetect = ratio;
    }
}