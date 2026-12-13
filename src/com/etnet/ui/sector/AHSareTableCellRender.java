package com.etnet.ui.sector;

import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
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
import com.etnet.ui.sector.bean.AShareStockInfo;
import com.etnet.ui.sector.bean.HShareStockInfo;

public class AHSareTableCellRender extends DefaultTableCellRenderer {
    Font tableNameFont = null;
    Font tableValueFont = null;
    Font font;
    Color evenRowBgColor = null;
    Color oddRowBgColor = null;
    Color highlightBgColor;
    Color bgColor;
    // URL raiseImageURL = this.getClass().getClassLoader().getResource("resource/images/arrow_red.gif");
    // URL lowImageURL = this.getClass().getClassLoader().getResource("resource/images/arrow_green.gif");
    // URL upLimitImageURL = this.getClass().getClassLoader().getResource("resource/images/arrow-up-limit-thin.gif");
    // URL downLimitImageURL =
    // this.getClass().getClassLoader().getResource("resource/images/arrow-down-limit-thin.gif");
    // ImageIcon raiseImage = new ImageIcon(raiseImageURL);
    // ImageIcon lowImage = new ImageIcon(lowImageURL);
    // ImageIcon upLimitImage = new ImageIcon(upLimitImageURL);
    // ImageIcon downLimitImage = new ImageIcon(downLimitImageURL);
    ImageIcon raiseImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
    ImageIcon lowImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);
    ImageIcon upLimitImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP_LIMIT);
    ImageIcon downLimitImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN_LIMIT);
    ImageIcon image = new ImageIcon();
    IQLabel imageLabel = new IQLabel();
    IQLabel arrowLabel = new IQLabel();
    JLabel textLabel = new JLabel();
    AHShareDataAccess dataAccess;
    Color upColor = null;
    Color downColor = null;
    Color textColor = null;
    Color shadowColor = null;
    Border border;
    double autoResizeRatio = IQController.monitorRatio;

    IQLabel stockLinkLabel = new IQLabel();
    // URL newsImageURL = this.getClass().getClassLoader().getResource("resource/images/icon_news.gif");
    // URL chartImageURL = this.getClass().getClassLoader().getResource("resource/images/icon_chart.gif");
    // URL companyImageURL = this.getClass().getClassLoader().getResource("resource/images/icon_company.gif");
    // ImageIcon newsImage = new ImageIcon(newsImageURL);
    // ImageIcon chartImage = new ImageIcon(chartImageURL);
    // ImageIcon companyImage = new ImageIcon(companyImageURL);
    ImageIcon newsImage = ResManager.getIcon(StaticConst.ICON_LINK_CHART_02);
    ImageIcon chartImage = ResManager.getIcon(StaticConst.ICON_LINK_COMPANY_02);
    ImageIcon companyImage = ResManager.getIcon(StaticConst.ICON_LINK_NEWS_02);
    ImageIcon tempNewsImage = new ImageIcon();
    ImageIcon tempChartImage = new ImageIcon();
    ImageIcon tempCompanyImage = new ImageIcon();
    IQLabel newsLabel = new IQLabel();
    IQLabel chartLabel = new IQLabel();
    IQLabel companyLabel = new IQLabel();

    public AHSareTableCellRender() {
        super();
        imageLabel.setLayout(new UnResizableTableLayout(new double[][] { { 0.15, 0.85 },
                { UnResizableTableLayout.FILL } }));
        imageLabel.add(arrowLabel, "0,0");
        imageLabel.add(textLabel, "1,0");
        arrowLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        textLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        imageLabel.setOpaque(true);
        border = BorderFactory.createMatteBorder(0, 0, 0, 1, shadowColor);

        // stockLinkLabel.setLayout(new UnResizableTableLayout(new double[][] { { 0.25, 0.20, 0.25, 0.25, 0.05 }, {
        // UnResizableTableLayout.FILL } }));
        stockLinkLabel.setLayout(new UnResizableTableLayout(new double[][] { linkImgSize,
                { UnResizableTableLayout.FILL } }));
        stockLinkLabel.add(newsLabel, "1,0");
        stockLinkLabel.add(chartLabel, "3,0");
        stockLinkLabel.add(companyLabel, "5,0");
        stockLinkLabel.setOpaque(true);
        newsLabel.setIcon(tempNewsImage);
        chartLabel.setIcon(tempChartImage);
        companyLabel.setIcon(tempCompanyImage);

        this.setColor();
        this.setFont();
    }

    public AHShareDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(AHShareDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        if (column == 0) {
            font = tableNameFont;
            this.setHorizontalAlignment(SwingConstants.LEFT);
        } else if (column == 4 + 1) {
            font = tableNameFont;
            this.setHorizontalAlignment(SwingConstants.LEFT);
        } else {
            font = tableValueFont;
            if (column == 1)
                this.setHorizontalAlignment(SwingConstants.CENTER);
            else
                this.setHorizontalAlignment(SwingConstants.RIGHT);
        }

        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
        }
        this.setFont(font);
        this.setForeground(textColor);

        if (row % 2 == 0) {
            bgColor = evenRowBgColor;
        } else {
            bgColor = oddRowBgColor;
        }
        HShareStockInfo info = dataAccess.getData(row);
        String highlightCode = dataAccess.getHighlightCode();
        if ((highlightCode != null) && (info != null)) {
            if (highlightCode.equals(info.getStockCode())) {
                bgColor = highlightBgColor;
            }
        }

    	TableColumnModel colModel = table.getColumnModel();
    	int lastColIndex = colModel.getColumnCount();

        if (column == 2 || column == 5 + 1) {
            imageLabel.setBackground(bgColor);
        // } else if (column == 9 + 1) {
        } else if (column == lastColIndex-1) {  
        	
            stockLinkLabel.setBackground(bgColor);
        } else
            this.setBackground(bgColor);

        if (column == 3 + 1 || column == 7 + 1) {
            this.setBorder(border);
        } else {
            this.setBorder(null);
        }

        ///boolean isNoAshareAccessRight = false;
        
    	//if((!AccessRightController.getInstance().isHaveSZShareAccessRight() ||
    	//		!AccessRightController.getInstance().isHaveSHShareAccessRight()) &&  DataLoadScreen.NOT_FREE_AH) {
    	//	isNoAshareAccessRight =true;
		//}
    	
    	
        if (column == 2 || column == 5 + 1) {
            textLabel.setFont(font);
            if (row >= 0 && info != null) {
                int raiseFlag = 0;
                Double perChange = null;
                if (column == 2) {
                    perChange = info.getPerChange();
                } else if (column == 5 + 1) {
                    perChange = info.getAShareInfo().getPerChange();
                }
                if (perChange == null) {
                    raiseFlag = 0;
                } else {
                    raiseFlag = perChange.compareTo(0d);
                }

                int width = (int) Math.rint(table.getRowHeight() * raiseImage.getIconWidth() / 22d);
                int height = (int) Math.rint(table.getRowHeight() * raiseImage.getIconHeight() / 22d);
                if (width == 0)
                    width = 1;
                if (raiseFlag > 0) {
                    if (info.getAShareInfo().getLimitCase() == AShareStockInfo.UPLIMITCASE && column == 5 + 1)
                        image.setImage(upLimitImage.getImage());
                    else
                        image.setImage(raiseImage.getImage());
                    image.setImage(image.getImage()
                            .getScaledInstance(Math.max((int) (image.getIconWidth() * autoResizeRatio), 1),
                                               Math.max((int) (image.getIconHeight() * autoResizeRatio), 1),
                                               Image.SCALE_DEFAULT));
                    textLabel.setForeground(upColor);
                    arrowLabel.setIcon(image);
                } else if (raiseFlag < 0) {
                    if (info.getAShareInfo().getLimitCase() == AShareStockInfo.DOWNLIMITCASE && column == 5 + 1)
                        image.setImage(downLimitImage.getImage());
                    else {
                        image.setImage(lowImage.getImage());
                        
                        image.setImage(image.getImage()
                                .getScaledInstance(Math.max((int) (image.getIconWidth() * autoResizeRatio), 1),
                                                   Math.max((int) (image.getIconHeight() * autoResizeRatio), 1),
                                                   Image.SCALE_DEFAULT));
                    }
                    textLabel.setForeground(downColor);
                    arrowLabel.setIcon(image);
                } else {
                    arrowLabel.setIcon(null);
                    textLabel.setForeground(textColor);
                }
                textLabel.setText((String) value);
            } else {
                arrowLabel.setIcon(null);
                textLabel.setText("");
            }
            return imageLabel;
        //} else if (column == 9 + 1) {
        } else if (column == lastColIndex-1) {   
        	
            IQTable iqtable = (IQTable) table;
            double baseRowHeight = iqtable.getBaseRowHeight();
            int newswidth = (int) Math.rint(table.getRowHeight() * newsImage.getIconWidth() / baseRowHeight);
            int newsheight = (int) Math.rint(table.getRowHeight() * newsImage.getIconHeight() / baseRowHeight);
            int chartwidth = (int) Math.rint(table.getRowHeight() * chartImage.getIconWidth() / baseRowHeight);
            int chartheight = (int) Math.rint(table.getRowHeight() * chartImage.getIconHeight() / baseRowHeight);
            int companywidth = (int) Math.rint(table.getRowHeight() * companyImage.getIconWidth() / baseRowHeight);
            int companyheight = (int) Math.rint(table.getRowHeight() * companyImage.getIconHeight() / baseRowHeight);
            //            tempNewsImage.setImage(newsImage.getImage());
            //            tempChartImage.setImage(chartImage.getImage());
            //            tempCompanyImage.setImage(companyImage.getImage());
            tempNewsImage.setImage(newsImage.getImage()
                    .getScaledInstance(Math.max((int) (newsImage.getIconWidth() * autoResizeRatio), 1),
                                       Math.max((int) (newsImage.getIconHeight() * autoResizeRatio), 1),
                                       Image.SCALE_DEFAULT));
            tempChartImage.setImage(chartImage.getImage()
                    .getScaledInstance(Math.max((int) (chartImage.getIconWidth() * autoResizeRatio), 1),
                                       Math.max((int) (chartImage.getIconHeight() * autoResizeRatio), 1),
                                       Image.SCALE_DEFAULT));
            tempCompanyImage.setImage(companyImage.getImage()
                    .getScaledInstance(Math.max((int) (companyImage.getIconWidth() * autoResizeRatio), 1),
                                       Math.max((int) (companyImage.getIconHeight() * autoResizeRatio), 1),
                                       Image.SCALE_DEFAULT));
            return stockLinkLabel;
        } else {
            this.setValue(value);
        }
        return this;
    }

    public void setColor() {
        oddRowBgColor = ResManager.getColor("RowBGColor_1");
        evenRowBgColor = ResManager.getColor("RowBGColor_2");
        // upColor = ResManager.getColor("PriceUpColor");
        // downColor = ResManager.getColor("PriceDnColor");
        upColor = ResManager.getColor(StaticConst.COLOR_UP);
        downColor = ResManager.getColor(StaticConst.COLOR_DOWN);
        textColor = ResManager.getColor("TextColor");

        shadowColor = new Color(121, 139, 155); // TODO // not assign color
        border = BorderFactory.createMatteBorder(0, 0, 0, 1, shadowColor);
        highlightBgColor = ResManager.getColor("BullTurnoverBGColor");

        raiseImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
        lowImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);
        upLimitImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP_LIMIT);
        downLimitImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN_LIMIT);
    }

    public void setFont() {
        tableNameFont = ResManager.getFont("SectorScreen.TableNameFont", autoResizeRatio);
        tableValueFont = ResManager.getFont("SectorScreen.TableValueFont", autoResizeRatio);
    }

    double[] linkImgSize = { 0.02, 0.24, 0.02, 0.34, 0.02, 0.34, 0.02 };

    public int getClickedImage(double mouseRatio) {
        double d1 = linkImgSize[0];
        double d2 = d1 + linkImgSize[1];
        double d3 = d2 + linkImgSize[2];
        double d4 = d3 + linkImgSize[3];
        double d5 = d4 + linkImgSize[4];
        double d6 = d5 + linkImgSize[5];
        // double d7 = d6 + linkImgSize[6];

        if (mouseRatio < d1)
            return -1;
        if (mouseRatio >= d1 && mouseRatio < d2)
            return 0;
        if (mouseRatio >= d2 && mouseRatio < d3)
            return -1;
        if (mouseRatio >= d3 && mouseRatio < d4)
            return 1;
        if (mouseRatio >= d4 && mouseRatio < d5)
            return -1;
        if (mouseRatio >= d5 && mouseRatio < d6)
            return 2;
        return -1;
    }
}
