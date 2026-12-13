package com.etnet.ui.sector.multiSector;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.sector.panel.AShareTopFiftySecPanel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.sector.TopFiftySecPanel;
import com.etnet.ui.toprank.bean.StockDataAccess;
import com.etnet.ui.toprank.bean.StockInfo;
import com.etnet.ui.translog.Util;

public class TopFiftySecTableCellRender4MQ extends DefaultTableCellRenderer {
    Color oddRowBgColor = null;
    Color evenRowBgColor = null;
    Color colTitleFgColor = null;
    Color upFgColor = null;
    Color downFgColor = null;
    Color textColor = null;
    Color highlightBgColor = null;
    Color bgColor;
    Color fgColor; // Added by Rocky to highlight text
    Color linkColor;
    Color connectStkTypeCFgColor = null;
    Color connectStkTypeEFgColor = null;
    Color callBullCodefgColor = null;
    Color putBearCodefgColor = null;// callBullCodefgColor
    Color inlineCodeFgColor = null;
    Color calledCBBCCodefgColor = null;
    double autoResizeRatio = IQController.embedIQRatio;  //IQController.getInstance().ratio;

    private Font font;
    private Font nameFont = null;
    private Font valueFont = null;
    private Font plainNumberFont = null;
    ImageIcon raiseImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
    ImageIcon lowImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);
    ImageIcon image = new ImageIcon();
    IQLabel imageLabel = new IQLabel();
    IQLabel arrowLabel = new IQLabel();
    JLabel textLabel = new JLabel();
    IQLabel stockLinkLabel = new IQLabel();

    private String hkStorkType = "";
    private String shStockType = "";
    private String szStockType = "";
    ImageIcon newsImage = ResManager.getIcon(StaticConst.ICON_LINK_CHART_02);
    ImageIcon chartImage = ResManager.getIcon(StaticConst.ICON_LINK_COMPANY_02);
    ImageIcon companyImage = ResManager.getIcon(StaticConst.ICON_LINK_NEWS_02);
    ImageIcon tempNewsImage = new ImageIcon();
    ImageIcon tempChartImage = new ImageIcon();
    ImageIcon tempCompanyImage = new ImageIcon();
    IQLabel newsLabel = new IQLabel();
    IQLabel chartLabel = new IQLabel();
    IQLabel companyLabel = new IQLabel();

    private IQLabel warCbbcLinkLabel = new IQLabel();
    private ImageIcon tempNewsImage_WarCbbc = new ImageIcon();
    private ImageIcon tempChartImage_WarCbbc = new ImageIcon();
    private IQLabel newsLabel_WarCbbc = new IQLabel();
    private IQLabel chartLabel_WarCbbc = new IQLabel();

    public TopFiftySecTableCellRender4MQ() {
        super();
        imageLabel.setLayout(new TableLayout(new double[][] { { 0.20, 0.8 }, { TableLayout.FILL } }));
        imageLabel.add(arrowLabel, "0,0");
        imageLabel.add(textLabel, "1,0");
        arrowLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        textLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        imageLabel.setOpaque(true);

        stockLinkLabel.setLayout(new TableLayout(new double[][] { linkImgSize, { TableLayout.FILL } }));
        stockLinkLabel.add(newsLabel, "1,0");
        stockLinkLabel.add(chartLabel, "3,0");
        stockLinkLabel.add(companyLabel, "5,0");
        stockLinkLabel.setOpaque(true);
        newsLabel.setIcon(tempNewsImage);
        tempNewsImage.setImage(newsImage.getImage());
        chartLabel.setIcon(tempChartImage);
        companyLabel.setIcon(tempCompanyImage);

        warCbbcLinkLabel.setLayout(new TableLayout(new double[][] { warCbbcLinkImgSize, { TableLayout.FILL } }));
        warCbbcLinkLabel.add(newsLabel_WarCbbc, "1,0");
        warCbbcLinkLabel.add(chartLabel_WarCbbc, "3,0");
        warCbbcLinkLabel.setOpaque(true);
        newsLabel_WarCbbc.setIcon(tempNewsImage_WarCbbc);
        chartLabel_WarCbbc.setIcon(tempChartImage_WarCbbc);
    }

    StockDataAccess dataAccess;
    int secType;

    public int getSecType() {
        return secType;
    }

    public void setSecType(int secType) {
        this.secType = secType;
    }

    public StockDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(StockDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        switch (secType) {
        case TopFiftySecPanel.TYPE_STK_COMMON: {
            return getComponetStkCommon(table, value, isSelected, hasFocus, row, column);
        }
        case TopFiftySecPanel.TYPE_STK_52W_HIGHT: {
            return getComponetStk52WeekHL(table, value, isSelected, hasFocus, row, column);
        }
        case TopFiftySecPanel.TYPE_STK_52W_LOW: {
            return getComponetStk52WeekHL(table, value, isSelected, hasFocus, row, column);
        }
        case TopFiftySecPanel.TYPE_WAR_CBBC: {
            return getComponetWarCBBC(table, value, isSelected, hasFocus, row, column);
        }
        case AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_HIGHT:
        case AShareTopFiftySecPanel.TYPE_ASHARE_STK_52W_LOW:
        case AShareTopFiftySecPanel.TYPE_ASHARE:
        case AShareTopFiftySecPanel.TYPE_ASHARE_STK_UP_LIMIT:
        case AShareTopFiftySecPanel.TYPE_ASHARE_STK_DOWN_LIMIT: {
            return getComponetStkAShare(table, value, isSelected, hasFocus, row, column);
        }
        default: {
            return null;
        }
        }
    }

    public void setText() {
        hkStorkType = ResManager.getText("ShHkSectorScreen.AShareType_HKStock");
        shStockType = ResManager.getText("ShHkSectorScreen.AShareType_SHStock");
        szStockType = ResManager.getText("ShHkSectorScreen.AShareType_SZStock");
    }

    private Component getComponetStk52WeekHL(JTable table, Object value, boolean isSelected, boolean hasFocus, int row,
            int column) {
        if (row == -1)
            font = nameFont;
        else if (column == 0) {
            font = plainNumberFont;
        } else if (column == 2 || column == 10) {
            font = nameFont;
        } else {
            font = valueFont;
        }
        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
        }
        this.setFont(font);

        String str = (String) value;
        if (row < 0) {
            this.setBackground(oddRowBgColor);
            this.setForeground(colTitleFgColor);

            switch (column) {
            case 0:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                break;
            case 1:
                this.setHorizontalAlignment(SwingConstants.CENTER);
                break;
            case 2:
                this.setHorizontalAlignment(SwingConstants.CENTER);
                break;
            case 3:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 4:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 5:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 6:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 7:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 8:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 9:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 10:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                break;
            case 11:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            }
        } else {
            switch (column) {
            case 0:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                break;
            case 1:
                this.setHorizontalAlignment(SwingConstants.CENTER);
                break;
            case 2:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                break;
            case 3:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 4:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 5:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 6:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 7:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 8:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 9:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 10:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                break;
            case 11:
                break;
            }
            this.setForeground(textColor);

            StockInfo si = dataAccess.getData(row);
            if (row % 2 == 0) {
                bgColor = evenRowBgColor;
            } else {
                bgColor = oddRowBgColor;
            }
            String highlightCode = dataAccess.getHighlightCode();
            if ((highlightCode != null) && (si != null)) {
                if (highlightCode.equals(si.getCode())) {
                    bgColor = highlightBgColor;
                }
            }
            this.setBackground(bgColor);
            imageLabel.setBackground(bgColor);
            stockLinkLabel.setBackground(bgColor);

            if (si != null) {
                if (column == 3) {
                	
                    int width = (int) Math.rint(table.getRowHeight() * raiseImage.getIconWidth() / 22d);
                    int height = (int) Math.rint(table.getRowHeight() * raiseImage.getIconHeight() / 22d);
                    if (width == 0)
                        width = 1;
                    if (Util.todouble(si.getStockChange()) > 0) {
                        image.setImage(raiseImage.getImage());
                        image. setImage(image.getImage()
                                .getScaledInstance(Math.max((int) (image.getIconWidth() * IQController.embedIQRatio), 1),
                                                   Math.max((int) (image.getIconHeight() * IQController.embedIQRatio), 1),
                                                   Image.SCALE_DEFAULT));
                        
                        textLabel.setForeground(upFgColor);
                        arrowLabel.setIcon(image);
                    } else if (Util.todouble(si.getStockChange()) < 0) {
                        image.setImage(lowImage.getImage());
                        image.setImage(lowImage.getImage()
                                .getScaledInstance(Math.max((int) (raiseImage.getIconWidth() * IQController.embedIQRatio), 1),
                                                   Math.max((int) (raiseImage.getIconHeight() * IQController.embedIQRatio), 1),
                                                   Image.SCALE_DEFAULT));
                        textLabel.setForeground(downFgColor);
                        arrowLabel.setIcon(image);
                    } else {
                        arrowLabel.setIcon(null);
                        textLabel.setForeground(textColor);
                    }

                    textLabel.setText(str);
                    textLabel.setFont(font);
                    return imageLabel;
                } else if (column == 6) {
                    if (secType == TopFiftySecPanel.TYPE_STK_52W_HIGHT) {
                        this.setForeground(upFgColor);
                    } else if (secType == TopFiftySecPanel.TYPE_STK_52W_LOW) {
                        this.setForeground(downFgColor);
                    }
                } else if (column == 11) {
                    IQTable iqtable = (IQTable) table;
                    double baseRowHeight = iqtable.getBaseRowHeight();
                    int newswidth = (int) Math.rint(table.getRowHeight() * newsImage.getIconWidth() / baseRowHeight);
                    int newsheight = (int) Math.rint(table.getRowHeight() * newsImage.getIconHeight() / baseRowHeight);
                    int chartwidth = (int) Math.rint(table.getRowHeight() * chartImage.getIconWidth() / baseRowHeight);
                    int chartheight = (int) Math
                            .rint(table.getRowHeight() * chartImage.getIconHeight() / baseRowHeight);
                    int companywidth = (int) Math.rint(table.getRowHeight() * companyImage.getIconWidth()
                            / baseRowHeight);
                    int companyheight = (int) Math.rint(table.getRowHeight() * companyImage.getIconHeight()
                            / baseRowHeight);

//                    tempNewsImage.setImage(newsImage.getImage());
//                    tempChartImage.setImage(chartImage.getImage());
//                    tempCompanyImage.setImage(companyImage.getImage());
                    tempNewsImage.setImage(newsImage.getImage()
                            .getScaledInstance(Math.max((int) (newsImage.getIconWidth() * IQController.embedIQRatio), 1),
                                               Math.max((int) (newsImage.getIconHeight() * IQController.embedIQRatio), 1),
                                               Image.SCALE_DEFAULT));
                    tempChartImage.setImage(chartImage.getImage()
                            .getScaledInstance(Math.max((int) (chartImage.getIconWidth() * IQController.embedIQRatio), 1),
                                               Math.max((int) (chartImage.getIconHeight() * IQController.embedIQRatio), 1),
                                               Image.SCALE_DEFAULT));
                    tempCompanyImage.setImage(companyImage.getImage()
                            .getScaledInstance(Math.max((int) (companyImage.getIconWidth() * IQController.embedIQRatio), 1),
                                               Math.max((int) (companyImage.getIconHeight() * IQController.embedIQRatio), 1),
                                               Image.SCALE_DEFAULT));
                    return stockLinkLabel;
                } else {
                    if (column != 10)
                        this.setForeground(textColor);
                    else
                        this.setForeground(linkColor);
                }
            }
        }
        this.setText(str);
        return this;
    }

    private Component getComponetWarCBBC(JTable table, Object value, boolean isSelected, boolean hasFocus, int row,
            int column) {
        if (row == -1)
            font = nameFont;
        else if (column == 0) {
            font = plainNumberFont;
        } else if (column == 2) {
            font = nameFont;
        } else {
            font = valueFont;
        }
        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
        }
        this.setFont(font);

        String str = (String) value;
        if (row < 0) {
            this.setBackground(oddRowBgColor);
            this.setForeground(colTitleFgColor);

            switch (column) {
            case 0:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                break;
            case 1:
                this.setHorizontalAlignment(SwingConstants.CENTER);
                break;
            case 2:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                break;
            case 3:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 4:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 5:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 6:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 7:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 8:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 9:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            }
        } else {
            switch (column) {
            case 0:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                break;
            case 1:
                this.setHorizontalAlignment(SwingConstants.CENTER);
                break;
            case 2:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                break;
            case 3:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 4:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 5:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 6:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 7:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 8:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 9:
                break;
            }

            this.setForeground(textColor);

            StockInfo si = dataAccess.getData(row);
            if (row % 2 == 0) {
                bgColor = evenRowBgColor;
            } else {
                bgColor = oddRowBgColor;
            }
            String highlightCode = dataAccess.getHighlightCode();
            if ((highlightCode != null) && (si != null)) {
                if (highlightCode.equals(si.getCode())) {
                    bgColor = highlightBgColor;
                }
            }
            this.setBackground(bgColor);
            imageLabel.setBackground(bgColor);
            warCbbcLinkLabel.setBackground(bgColor);
            warCbbcLinkLabel.setBackground(bgColor);

            if (si != null) {
                if (column == 1) {
                    int type = DataLoadScreen.SEC_TYPE_NONE;
                    if (Util.getSecType(Util.codeTrim(si.getCode())) == DataLoadScreen.SEC_TYPE_CBBC) // CBBC
                    {
                        type = Util.getCBBCType(Util.codeTrim(str));
                        if (type == DataLoadScreen.SEC_TYPE_BULL) {
                            fgColor = callBullCodefgColor;
                        } else if (type == DataLoadScreen.SEC_TYPE_BEAR) {
                            fgColor = putBearCodefgColor;
                        }

                        if (si.isCalled()) {
                            fgColor = calledCBBCCodefgColor;
                        }
                    } else {
                        type = Util.getWarrantType(Util.codeTrim(str));
                        if (type == DataLoadScreen.SEC_TYPE_CALL) {
                            fgColor = callBullCodefgColor;
                        } else if (type == DataLoadScreen.SEC_TYPE_PUT) {
                            fgColor = putBearCodefgColor;
                        } else if (type == DataLoadScreen.SEC_TYPE_WAR_INL) {
                        	fgColor = this.inlineCodeFgColor;
                        }
                    }

                    this.setForeground(fgColor);

                } else if (column == 3) {
                    int width = (int) Math.rint(table.getRowHeight() * 12d / 22d);
                    if (width == 0)
                        width = 1;
                    if (Util.todouble(si.getStockChange()) > 0) {
                        image.setImage(raiseImage.getImage());
                        image. setImage(image.getImage()
                                .getScaledInstance(Math.max((int) (image.getIconWidth() * IQController.embedIQRatio), 1),
                                                   Math.max((int) (image.getIconHeight() * IQController.embedIQRatio), 1),
                                                   Image.SCALE_DEFAULT));
                        textLabel.setForeground(upFgColor);
                        arrowLabel.setIcon(image);
                    } else if (Util.todouble(si.getStockChange()) < 0) {
                        image.setImage(lowImage.getImage());
                        image.setImage(lowImage.getImage()
                                .getScaledInstance(Math.max((int) (raiseImage.getIconWidth() * IQController.embedIQRatio), 1),
                                                   Math.max((int) (raiseImage.getIconHeight() * IQController.embedIQRatio), 1),
                                                   Image.SCALE_DEFAULT));
                        textLabel.setForeground(downFgColor);
                        arrowLabel.setIcon(image);
                    } else {
                        arrowLabel.setIcon(null);
                        textLabel.setForeground(textColor);
                    }

                    textLabel.setText(str);
                    textLabel.setFont(font);
                    return imageLabel;
                } else if (column == 9) {
//                    tempNewsImage_WarCbbc.setImage(newsImage.getImage());
//                    tempChartImage_WarCbbc.setImage(chartImage.getImage());
                	tempChartImage_WarCbbc.setImage(chartImage.getImage()
                            .getScaledInstance(Math.max((int) (chartImage.getIconWidth() * IQController.embedIQRatio), 1),
                                               Math.max((int) (chartImage.getIconHeight() * IQController.embedIQRatio), 1),
                                               Image.SCALE_DEFAULT));
                    tempNewsImage_WarCbbc.setImage(newsImage.getImage()
                            .getScaledInstance(Math.max((int) (newsImage.getIconWidth() * IQController.embedIQRatio), 1),
                                               Math.max((int) (newsImage.getIconHeight() * IQController.embedIQRatio), 1),
                                               Image.SCALE_DEFAULT));
                  
                    return warCbbcLinkLabel;
                } else {
                    this.setForeground(textColor);
                }
            }
        }
        this.setText(str);
        return this;
    }

    private Component getComponetStkAShare(JTable table, Object value, boolean isSelected, boolean hasFocus, int row,
            int column) {
        if (row == -1)
            font = nameFont;
        else if (column == 0) {
            font = plainNumberFont;
        } else if (column == 2 || column == 10 || column == 9) {
            font = nameFont;
        } else {
            font = valueFont;
        }
        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
        }
        this.setFont(font);

        if (row != -1 && column == 9) {
            toString();
        }
        String str = (String) value;
        if (row < 0) {
            this.setBackground(oddRowBgColor);
            this.setForeground(colTitleFgColor);
            switch (column) {
            case 0:
            case 2:
            case 10:
            case 12:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                break;
            case 1:
                this.setHorizontalAlignment(SwingConstants.CENTER);
                break;
            default:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            }
        } else {
            switch (column) {
            case 0:
            case 2:
            case 10:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                break;
            case 1:
                this.setHorizontalAlignment(SwingConstants.CENTER);
                break;
            case 12:
                break;
            default:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            }
            this.setForeground(textColor);

            StockInfo si = dataAccess.getData(row);
            if (row % 2 == 0) {
                bgColor = evenRowBgColor;
            } else {
                bgColor = oddRowBgColor;
            }
            String highlightCode = dataAccess.getHighlightCode();
            if ((highlightCode != null) && (si != null)) {
                if (highlightCode.equals(si.getCode())) {
                    bgColor = highlightBgColor;
                }
            }
            this.setBackground(bgColor);
            imageLabel.setBackground(bgColor);
            stockLinkLabel.setBackground(bgColor);

            if (si != null) {
                if (column == 3) {
                    int width = (int) Math.rint(table.getRowHeight() * raiseImage.getIconWidth() / 22d);
                    if (width == 0)
                        width = 1;
                    if (Util.todouble(si.getStockChange()) > 0) {
                        image.setImage(raiseImage.getImage());
                        image. setImage(image.getImage()
                                .getScaledInstance(Math.max((int) (image.getIconWidth() * IQController.embedIQRatio), 1),
                                                   Math.max((int) (image.getIconHeight() * IQController.embedIQRatio), 1),
                                                   Image.SCALE_DEFAULT));
                        textLabel.setForeground(upFgColor);
                        arrowLabel.setIcon(image);
                    } else if (Util.todouble(si.getStockChange()) < 0) {
                        image.setImage(lowImage.getImage());
                        image.setImage(lowImage.getImage()
                                .getScaledInstance(Math.max((int) (raiseImage.getIconWidth() * IQController.embedIQRatio), 1),
                                                   Math.max((int) (raiseImage.getIconHeight() * IQController.embedIQRatio), 1),
                                                   Image.SCALE_DEFAULT));
                        textLabel.setForeground(downFgColor);
                        arrowLabel.setIcon(image);
                    } else {
                        arrowLabel.setIcon(null);
                        textLabel.setForeground(textColor);
                    }

                    textLabel.setText(str);
                    textLabel.setFont(font);
                    return imageLabel;
                } else if (column == 12) {
//                    tempNewsImage.setImage(newsImage.getImage());
//                    tempChartImage.setImage(chartImage.getImage());
//                    tempCompanyImage.setImage(companyImage.getImage());
                	 tempNewsImage.setImage(newsImage.getImage()
                             .getScaledInstance(Math.max((int) (newsImage.getIconWidth() * IQController.embedIQRatio), 1),
                                                Math.max((int) (newsImage.getIconHeight() * IQController.embedIQRatio), 1),
                                                Image.SCALE_DEFAULT));
                     tempChartImage.setImage(chartImage.getImage()
                             .getScaledInstance(Math.max((int) (chartImage.getIconWidth() * IQController.embedIQRatio), 1),
                                                Math.max((int) (chartImage.getIconHeight() * IQController.embedIQRatio), 1),
                                                Image.SCALE_DEFAULT));
                     tempCompanyImage.setImage(companyImage.getImage()
                             .getScaledInstance(Math.max((int) (companyImage.getIconWidth() * IQController.embedIQRatio), 1),
                                                Math.max((int) (companyImage.getIconHeight() * IQController.embedIQRatio), 1),
                                                Image.SCALE_DEFAULT));
                    return stockLinkLabel;
                } else if (column == 9) {
                    if (str.equals(StaticConst.SHHK_TYPE_C)) {
                        this.setForeground(connectStkTypeCFgColor);
                    } else if (str.equals(StaticConst.SHHK_TYPE_E)) {
                        this.setForeground(connectStkTypeEFgColor);
                    }
                    if (!str.equals("")) {
                        String code = dataAccess.getData(row).getCode();
                        if (StaticDataController.isSHShareCode(code)) {
                            str = shStockType;
                        } else if (StaticDataController.isSZShareCode(code)) {
                            str = szStockType;
                            
                            if(dataAccess.getData(row).IsProfInvtor()){ //Added by Rocky for SZ market Professional investor limit.
                                str += "#";
                            }
                            
                        } else {
                            str = hkStorkType;
                        }
                    }
                } else {
                    if (column != 10)
                        this.setForeground(textColor);
                    else
                        this.setForeground(linkColor);
                }
            }
        }
        this.setText(str);
        return this;
    }

    private Component getComponetStkCommon(JTable table, Object value, boolean isSelected, boolean hasFocus, int row,
            int column) {
        if (row == -1)
            font = nameFont;
        else if (column == 0) {
            font = plainNumberFont;
        } else if (column == 2 || column == 9) {
            font = nameFont;
        } else {
            font = valueFont;
        }
        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
        }
        this.setFont(font);

        String str = (String) value;
        if (row < 0) {
            this.setBackground(oddRowBgColor);
            this.setForeground(colTitleFgColor);

            switch (column) {
            case 0:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                break;
            case 1:
                this.setHorizontalAlignment(SwingConstants.CENTER);
                break;
            case 2:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                break;
            case 3:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 4:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 5:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 6:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 7:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 8:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 9:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                break;
            case 10:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                break;
            }
        } else {
            switch (column) {
            case 0:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                break;
            case 1:
                this.setHorizontalAlignment(SwingConstants.CENTER);
                break;
            case 2:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                break;
            case 3:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 4:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 5:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 6:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 7:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 8:
                this.setHorizontalAlignment(SwingConstants.RIGHT);
                break;
            case 9:
                this.setHorizontalAlignment(SwingConstants.LEFT);
                break;
            case 10:
                break;
            }
            this.setForeground(textColor);

            StockInfo si = dataAccess.getData(row);
            if (row % 2 == 0) {
                bgColor = evenRowBgColor;
            } else {
                bgColor = oddRowBgColor;
            }
            String highlightCode = dataAccess.getHighlightCode();
            if ((highlightCode != null) && (si != null)) {
                if (highlightCode.equals(si.getCode())) {
                    bgColor = highlightBgColor;
                }
            }
            this.setBackground(bgColor);
            imageLabel.setBackground(bgColor);
            stockLinkLabel.setBackground(bgColor);

            if (si != null) {
                if (column == 3) {
                    int width = (int) Math.rint(table.getRowHeight() * raiseImage.getIconWidth() / 22d);
                    if (width == 0)
                        width = 1;
                    if (Util.todouble(si.getStockChange()) > 0) {
                        // image.setImage(raiseImage.getImage());
                        image.setImage(raiseImage.getImage());
                        image. setImage(image.getImage()
                                .getScaledInstance(Math.max((int) (image.getIconWidth() * IQController.embedIQRatio), 1),
                                                   Math.max((int) (image.getIconHeight() * IQController.embedIQRatio), 1),
                                                   Image.SCALE_DEFAULT));
                        textLabel.setForeground(upFgColor);
                        arrowLabel.setIcon(image);
                    } else if (Util.todouble(si.getStockChange()) < 0) {
                        // image.setImage(lowImage.getImage());
                        image.setImage(lowImage.getImage());
                        image.setImage(lowImage.getImage()
                                .getScaledInstance(Math.max((int) (raiseImage.getIconWidth() * IQController.embedIQRatio), 1),
                                                   Math.max((int) (raiseImage.getIconHeight() * IQController.embedIQRatio), 1),
                                                   Image.SCALE_DEFAULT));
                        textLabel.setForeground(downFgColor);
                        arrowLabel.setIcon(image);
                    } else {
                        arrowLabel.setIcon(null);
                        textLabel.setForeground(textColor);
                    }

                    textLabel.setText(str);
                    textLabel.setFont(font);
                    return imageLabel;
                } else if (column == 10) {
                    IQTable iqtable = (IQTable) table;
                    double baseRowHeight = iqtable.getBaseRowHeight();
                    int newswidth = (int) Math.rint(table.getRowHeight() * newsImage.getIconWidth() / baseRowHeight);
                    int newsheight = (int) Math.rint(table.getRowHeight() * newsImage.getIconHeight() / baseRowHeight);
                    int chartwidth = (int) Math.rint(table.getRowHeight() * chartImage.getIconWidth() / baseRowHeight);
                    int chartheight = (int) Math
                            .rint(table.getRowHeight() * chartImage.getIconHeight() / baseRowHeight);
                    int companywidth = (int) Math.rint(table.getRowHeight() * companyImage.getIconWidth()
                            / baseRowHeight);
                    int companyheight = (int) Math.rint(table.getRowHeight() * companyImage.getIconHeight()
                            / baseRowHeight);
//                    tempNewsImage.setImage(newsImage.getImage());
//                    tempChartImage.setImage(chartImage.getImage());
//                    tempCompanyImage.setImage(companyImage.getImage());
                    tempNewsImage.setImage(newsImage.getImage()
                            .getScaledInstance(Math.max((int) (newsImage.getIconWidth() * IQController.embedIQRatio), 1),
                                               Math.max((int) (newsImage.getIconHeight() * IQController.embedIQRatio), 1),
                                               Image.SCALE_DEFAULT));
                    tempChartImage.setImage(chartImage.getImage()
                            .getScaledInstance(Math.max((int) (chartImage.getIconWidth() * IQController.embedIQRatio), 1),
                                               Math.max((int) (chartImage.getIconHeight() * IQController.embedIQRatio), 1),
                                               Image.SCALE_DEFAULT));
                    tempCompanyImage.setImage(companyImage.getImage()
                            .getScaledInstance(Math.max((int) (companyImage.getIconWidth() * IQController.embedIQRatio), 1),
                                               Math.max((int) (companyImage.getIconHeight() * IQController.embedIQRatio), 1),
                                               Image.SCALE_DEFAULT));
                    return stockLinkLabel;
                } else {
                    if (column != 9)
                        this.setForeground(textColor);
                    else
                        this.setForeground(linkColor);
                }
            }
        }
        this.setText(str);
        return this;
    }

    public void setColor() {
        oddRowBgColor = ResManager.getColor("RowBGColor_1");
        evenRowBgColor = ResManager.getColor("RowBGColor_2");
        colTitleFgColor = ResManager.getColor("ColumeTitleText");
        // upFgColor = ResManager.getColor("PriceUpColor");
        // downFgColor = ResManager.getColor("PriceDnColor");
        upFgColor = ResManager.getColor(StaticConst.COLOR_UP);
        downFgColor = ResManager.getColor(StaticConst.COLOR_DOWN);
        textColor = ResManager.getColor("TextColor");
        highlightBgColor = ResManager.getColor("BullTurnoverBGColor");
        linkColor = ResManager.getColor("Text_Link");

        // callBullCodeBgColor = ResManager.getColor("CallBullCodeBgColor");
        // putBearCodeBgColor = ResManager.getColor("PutBearCodeBgColor");
        // calledCBBCCodeBgColor = ResManager.getColor("CalledCBBCCodeBgColor");

        callBullCodefgColor = ResManager.getColor("MonitorListScreen.CallBullCodeFgColor");
        putBearCodefgColor = ResManager.getColor("MonitorListScreen.PutBearCodeFgColor");
        calledCBBCCodefgColor = ResManager.getColor("MonitorListScreen.CalledCBBCCodeFgColor");

        raiseImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
        lowImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);

        connectStkTypeCFgColor = ResManager.getColor("ShHkSectorScreen.connectTypeCFgColor");
        connectStkTypeEFgColor = ResManager.getColor("ShHkSectorScreen.connectTypeEFgColor");
        
        this.inlineCodeFgColor = ResManager.getColor("MonitorListScreen.InlineFgColor");
    }

    public void setFont() {
        nameFont = ResManager.getFont("TableNameFont_Popup");
        valueFont = ResManager.getFont("TableValueFont_Popup");
        plainNumberFont = ResManager.getFont("TableNumberPlainFont_Popup");
    }

    public void setFont_MIQ() {
        nameFont = ResManager.getFont("MiqTopRankingScreen.TableWordFont");
        valueFont = ResManager.getFont("MiqTopRankingScreen.TableNumberFont");
        plainNumberFont = ResManager.getFont("MiqTopRankingScreen.TableOrderFont");
    }

    double[] linkImgSize = { 0.02, 0.24, 0.02, 0.34, 0.02, 0.34, 0.02 };

    public int getStockClickedImage(double mouseRatio) {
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

    double[] warCbbcLinkImgSize = { 0.45, 0.2, 0.05, 0.3 };

    public int getWarCbbcClickedImage(double mouseRatio) {
        double d1 = warCbbcLinkImgSize[0];
        double d2 = d1 + warCbbcLinkImgSize[1];
        double d3 = d2 + warCbbcLinkImgSize[2];
        double d4 = d3 + warCbbcLinkImgSize[3];
        if (mouseRatio < d1)
            return -1;
        if (mouseRatio >= d1 && mouseRatio < d2)
            return 0;
        if (mouseRatio >= d2 && mouseRatio < d3)
            return -1;
        if (mouseRatio >= d3 && mouseRatio < d4)
            return 1;
        return -1;
    }
}
