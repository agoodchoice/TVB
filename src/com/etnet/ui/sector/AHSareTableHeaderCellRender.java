package com.etnet.ui.sector;

import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;
import java.util.HashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumnModel;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.sector.bean.AHShareDataAccess;
import com.etnet.ui.sector.bean.AHShareStockInfoComparator;

public class AHSareTableHeaderCellRender extends DefaultTableCellRenderer {
    AHShareDataAccess dataAccess;

    String[] ashareColumnNameBottom = new String[11];
    String[] ashareColumnNameTop = new String[11];
    String[] adrColumnNameBottom = new String[8];
    String[] adrColumnNameTop = new String[8];

    Font tableHeaderFont = null;
    Font font;
    Color bgColor = null;
    Color fgColor = null;
    Color shadowColor = null;
    Color linkColor = null;
    Color topFiftyHeaderFGColor;
    // URL ascImageURL = this.getClass().getClassLoader().getResource("resource/images/asc_blue.gif");
    // URL descImageURL = this.getClass().getClassLoader().getResource("resource/images/desc_blue.gif");
    // ImageIcon ascImage = new ImageIcon(ascImageURL);
    // ImageIcon descImage = new ImageIcon(descImageURL);
    ImageIcon ascImage = ResManager.getIcon(StaticConst.ICON_ASC_02);
    ImageIcon descImage = ResManager.getIcon(StaticConst.ICON_DESC_02);
    ImageIcon image = new ImageIcon();
    IQLabel doubleLayerLabel = new IQLabel();
    IQLabel topLabel = new IQLabel();
    IQLabel bottomLabel = new IQLabel();
    double autoResizeRatio = IQController.monitorRatio;

    public AHSareTableHeaderCellRender() {
        super();
        double[][] size = { { UnResizableTableLayout.FILL }, { 0.5, 0.5 } };
        doubleLayerLabel.setLayout(new UnResizableTableLayout(size));
        doubleLayerLabel.setOpaque(true);
        doubleLayerLabel.add(topLabel, "0,0");
        doubleLayerLabel.add(bottomLabel, "0,1");
        topLabel.setHorizontalAlignment(SwingConstants.CENTER);
        bottomLabel.setHorizontalAlignment(SwingConstants.CENTER);
        doubleLayerLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, shadowColor));

        ashareSortMap.put(AHShareStockInfoComparator.ORDERBY_NAME, 0);
        ashareSortMap.put(AHShareStockInfoComparator.ORDERBY_STOCKCODE, 1);
        ashareSortMap.put(AHShareStockInfoComparator.ORDERBY_NOMINAL, 2);
        ashareSortMap.put(AHShareStockInfoComparator.ORDERBY_CHANGEPERCENT, 3);
        ashareSortMap.put(AHShareStockInfoComparator.ORDERBY_TURNOVER, 4);
        ashareSortMap.put(AHShareStockInfoComparator.ORDERBY_ASHARECODE, 5);
        ashareSortMap.put(AHShareStockInfoComparator.ORDERBY_ASHARENOMINAL, 6);
        ashareSortMap.put(AHShareStockInfoComparator.ORDERBY_ASHARECHANGEPERCENT, 7);
        ashareSortMap.put(AHShareStockInfoComparator.ORDERBY_ASHARETURNOVER, 8);
        ashareSortMap.put(AHShareStockInfoComparator.ORDERBY_ASHAREPREMIUMPRICE, 9);

        adrSortMap.put(AHShareStockInfoComparator.ORDERBY_NAME, 0);
        adrSortMap.put(AHShareStockInfoComparator.ORDERBY_STOCKCODE, 1);
        // adrSortMap.put(AHShareStockInfoComparator.ORDERBY_CLOSINGPRICE, 2);
        adrSortMap.put(AHShareStockInfoComparator.ORDERBY_NOMINAL, 2);
        adrSortMap.put(AHShareStockInfoComparator.ORDERBY_CHANGEPERCENT, 3);
        adrSortMap.put(AHShareStockInfoComparator.ORDERBY_ADRCLOSINGPRICE, 4);
        adrSortMap.put(AHShareStockInfoComparator.ORDERBY_ADRCHANGEPERCENT, 5);
        adrSortMap.put(AHShareStockInfoComparator.ORDERBY_ADRPREMIUMPRICE, 6);

        this.setColor();
        this.setFont();
    }

    public AHShareDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(AHShareDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    private Map<Integer, Integer> ashareSortMap = new HashMap<Integer, Integer>();
    private Map<Integer, Integer> adrSortMap = new HashMap<Integer, Integer>();

    public int getSortColumn() {
        if (dataAccess != null) {
            int order = dataAccess.getOrder();
            Integer columnNo = null;
            if (dataAccess.isAShareData())
                columnNo = ashareSortMap.get(order);
            if (dataAccess.isADRData())
                columnNo = adrSortMap.get(order);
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
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
        }
        topLabel.setFont(font);
        bottomLabel.setFont(font);

        if (dataAccess.isAShareData()) {
            topLabel.setText(ashareColumnNameTop[column]);
            bottomLabel.setText(ashareColumnNameBottom[column]);
        } else if (dataAccess.isADRData()) {
            topLabel.setText(adrColumnNameTop[column]);
            bottomLabel.setText(adrColumnNameBottom[column]);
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
            bottomLabel.setIcon(image);
            bottomLabel.setIconTextGap(0);
            bottomLabel.setHorizontalTextPosition(SwingConstants.LEFT);
            // topLabel.setForeground(linkColor);
            bottomLabel.setForeground(linkColor);
        } else {
            bottomLabel.setForeground(fgColor);
            // topLabel.setForeground(fgColor);
            bottomLabel.setIcon(null);
        }

        topLabel.setForeground(topFiftyHeaderFGColor);
        doubleLayerLabel.setBackground(bgColor);

        return doubleLayerLabel;
    }

    public void setColor() {
        bgColor = ResManager.getColor("RowBGColor_1");
        fgColor = ResManager.getColor("ColumeTitleText");
        shadowColor = new Color(121, 139, 155); // TODO // not assign color
        doubleLayerLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, shadowColor));
        linkColor = ResManager.getColor("topFiftyHeaderFGColor");
        topFiftyHeaderFGColor = ResManager.getColor("topFiftyHeaderFGColor");
    }

    public void setFont() {
        tableHeaderFont = ResManager.getFont("SectorScreen.TableHeaderFont", autoResizeRatio);
    }

    public void setText() {
        ashareColumnNameBottom[0] = ResManager.getText("SectorScreen.Name");
        ashareColumnNameBottom[1] = ResManager.getText("SectorScreen.Code");
        ashareColumnNameBottom[2] = ResManager.getText("SectorScreen.HKD");
        ashareColumnNameBottom[3] = ResManager.getText("SectorScreen.PercentChange");
        ashareColumnNameBottom[4] = ResManager.getText("SectorScreen.Turnover");
        ashareColumnNameBottom[5] = ResManager.getText("SectorScreen.ACode");
        ashareColumnNameBottom[6] = ResManager.getText("SectorScreen.RMB");
        ashareColumnNameBottom[7] = ResManager.getText("SectorScreen.PercentChange");
        ashareColumnNameBottom[8] = ResManager.getText("SectorScreen.Turnover");
        ashareColumnNameBottom[9] = ResManager.getText("SectorScreen.A2H");
        ashareColumnNameBottom[10] = ResManager.getText("SectorScreen.RelatedInfo");

        ashareColumnNameTop[0] = ResManager.getText("SectorScreen.Empty");
        ashareColumnNameTop[1] = ResManager.getText("SectorScreen.Empty");
        ashareColumnNameTop[2] = ResManager.getText("SectorScreen.H_Nominal");
        ashareColumnNameTop[3] = ResManager.getText("SectorScreen.Empty");
        ashareColumnNameTop[4] = ResManager.getText("SectorScreen.Empty");
        ashareColumnNameTop[5] = ResManager.getText("SectorScreen.AShares");
        ashareColumnNameTop[6] = ResManager.getText("SectorScreen.A_Nominal");
        ashareColumnNameTop[7] = ResManager.getText("SectorScreen.Empty");
        ashareColumnNameTop[8] = ResManager.getText("SectorScreen.Empty");
        ashareColumnNameTop[9] = ResManager.getText("SectorScreen.Prem");
        ashareColumnNameTop[10] = ResManager.getText("SectorScreen.Empty");
        
    	if((!AccessRightController.getInstance().isHaveSZShareAccessRight() ||
    			!AccessRightController.getInstance().isHaveSHShareAccessRight())) {
    		ashareColumnNameBottom[9] = ashareColumnNameBottom[10];
    		ashareColumnNameTop[9] = ashareColumnNameTop[10];
    	}
 
        adrColumnNameBottom[0] = ResManager.getText("SectorScreen.Name");
        adrColumnNameBottom[1] = ResManager.getText("SectorScreen.Code");
        adrColumnNameBottom[2] = ResManager.getText("SectorScreen.H_Share");
        adrColumnNameBottom[3] = ResManager.getText("SectorScreen.PercentChange");
        adrColumnNameBottom[4] = ResManager.getText("SectorScreen.Change2HKD");
        adrColumnNameBottom[5] = ResManager.getText("SectorScreen.PercentChange");
        adrColumnNameBottom[6] = ResManager.getText("SectorScreen.H2USA");
        adrColumnNameBottom[7] = ResManager.getText("SectorScreen.RelatedInfo");

        adrColumnNameTop[0] = ResManager.getText("SectorScreen.Empty");
        adrColumnNameTop[1] = ResManager.getText("SectorScreen.Empty");
        adrColumnNameTop[2] = ResManager.getText("SectorScreen.Nominal");
        adrColumnNameTop[3] = ResManager.getText("SectorScreen.Empty");
        adrColumnNameTop[4] = ResManager.getText("SectorScreen.Close");
        adrColumnNameTop[5] = ResManager.getText("SectorScreen.Empty");
        adrColumnNameTop[6] = ResManager.getText("SectorScreen.Prem");
        adrColumnNameTop[7] = ResManager.getText("SectorScreen.Empty");
    }
}
