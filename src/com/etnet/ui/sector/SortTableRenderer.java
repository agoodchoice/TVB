package com.etnet.ui.sector;

import info.clearthought.layout.UnResizableTableLayout;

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
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.fieldstruct.BuySellBarStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.sector.panel.RiskAlertBoardPanel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.sector.bean.StockDataAccess;
import com.etnet.ui.sector.bean.StockInfo;
import com.etnet.ui.translog.TransPercentageBar;
import com.etnet.ui.translog.Util;

public class SortTableRenderer extends DefaultTableCellRenderer {
    Color oddRowBgColor = null;
    Color evenRowBgColor = null;
    Color highlightBgColor = null;
    Color connectStkTypeCFgColor = null;
    Color connectStkTypeEFgColor = null;
    Color bgColor = null;
    Font numberFont = null;
    Font tableNameFont = null;
    Font LabelFont = null;
    Font tableValueFont = null;

    Font font;
    ImageIcon raiseImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
    ImageIcon lowImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);
    ImageIcon image = new ImageIcon();
    double ratio = 1.0;
    double xratio = 1.0;
    double yratio = 1.0;
    TransPercentageBar bar = new TransPercentageBar();
    Color upColor = null;
    Color downColor = null;
    Color textColor = null;

    IQLabel imageLabel = new IQLabel();
    IQLabel arrowLabel = new IQLabel();
    JLabel textLabel = new JLabel();
    DualLabel connectionTypeLabel  = new DualLabel();
    
    StockDataAccess dataAccess;
    BuySellBarStruct blackBar = new BuySellBarStruct();

    IQLabel stockLinkLabel = new IQLabel();
    ImageIcon newsImage = ResManager.getIcon(StaticConst.ICON_LINK_CHART_02);
    ImageIcon chartImage = ResManager.getIcon(StaticConst.ICON_LINK_COMPANY_02);
    ImageIcon companyImage = ResManager.getIcon(StaticConst.ICON_LINK_NEWS_02);
    ImageIcon tempNewsImage = new ImageIcon();
    ImageIcon tempChartImage = new ImageIcon();
    ImageIcon tempCompanyImage = new ImageIcon();
    IQLabel newsLabel = new IQLabel();
    IQLabel chartLabel = new IQLabel();
    IQLabel companyLabel = new IQLabel();

    private String infoType = "";
    private String hkStorkType = "";
    private String shStockType = "";
    private String szStockType = "";
    double autoResizeRatio = IQController.monitorRatio;
    private Font tableHeaderFont = null;

    public StockDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(StockDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public SortTableRenderer(String type) {
        super();
        infoType = type;
        imageLabel.setLayout(new UnResizableTableLayout(new double[][] { { 0.20, 0.80 },
                { UnResizableTableLayout.FILL } }));
        imageLabel.add(arrowLabel, "0,0");
        imageLabel.add(textLabel, "1,0");
        arrowLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        textLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        imageLabel.setOpaque(true);

        stockLinkLabel.setLayout(new UnResizableTableLayout(new double[][] { linkImgSize,
                { UnResizableTableLayout.FILL } }));
        stockLinkLabel.add(newsLabel, "1,0");
        stockLinkLabel.add(chartLabel, "3,0");
        stockLinkLabel.add(companyLabel, "5,0");
        stockLinkLabel.setOpaque(true);
        newsLabel.setIcon(tempNewsImage);
        chartLabel.setIcon(tempChartImage);
        companyLabel.setIcon(tempCompanyImage);
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        if (column == 0) {
            if (infoType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE)
                    || infoType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)
                    || infoType.equals(SHHKConnectOverviewPanel.SH_HK_CONNECT_OVERVIEW)
                    || infoType.equals(SHHKConnectOverviewPanel.HK_SH_CONNECT_OVERVIEW)
                    || infoType.equals(RiskAlertBoardPanel.RISK_ALERT_LIST) || infoType.equals(ReitsPanel.REITS_LIST)
                    || infoType.equals(HotSectorPanel.HOTSECTOR_LIST)) {
                this.setHorizontalAlignment(SwingConstants.CENTER);
                font = tableValueFont;
            } else {
                font = numberFont;
                this.setHorizontalAlignment(SwingConstants.CENTER);
            }
        } else if (column == 1) {
            font = tableNameFont;
            this.setHorizontalAlignment(SwingConstants.LEFT);
        } else if (column == 7
                && (infoType.equals(SHHKConnectOverviewPanel.SH_HK_CONNECT_OVERVIEW) || infoType
                        .equals(SHHKConnectOverviewPanel.HK_SH_CONNECT_OVERVIEW))) {
            this.setHorizontalAlignment(SwingConstants.CENTER);
            font = tableValueFont;
        } else {
            this.setHorizontalAlignment(SwingConstants.RIGHT);
            font = tableValueFont;
        }

        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
            ratio = t.getRatio();
            xratio = t.getXratio();
            yratio = t.getYratio();
        }
        this.setFont(font);

        bgColor = (row % 2 == 0) ? evenRowBgColor : oddRowBgColor;
        if (dataAccess != null) {
            StockInfo si = dataAccess.getData(row);
            String highlightCode = dataAccess.getHighlightCode();
            if ((highlightCode != null) && (si != null)) {
                if (highlightCode.equals(si.getCode())) {
                    bgColor = highlightBgColor;
                }
            }
        }

        this.setBackground(bgColor);

        if (column == 5
                && (infoType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS)
                        || infoType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT)
                        || infoType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE)
                        || infoType.equals(SHHKConnectOverviewPanel.SH_HK_CONNECT_OVERVIEW)
                        || infoType.equals(SHHKConnectOverviewPanel.HK_SH_CONNECT_OVERVIEW)
                        || infoType.equals(RiskAlertBoardPanel.RISK_ALERT_LIST)
                        || infoType.equals(ReitsPanel.REITS_LIST) || infoType.equals(HotSectorPanel.HOTSECTOR_LIST))) {
            bar.setRatio(ratio * autoResizeRatio);
            bar.setXratio(xratio * autoResizeRatio);
            bar.setYratio(yratio * autoResizeRatio);
            bar.setBackground(bgColor);
            if (value instanceof BuySellBarStruct) {
                BuySellBarStruct struct = (BuySellBarStruct) value;
                bar.setPercents(Util.getDoubleArray(struct));
            } else {
                bar.setPercents(Util.getDoubleArray(blackBar));
            }
            return bar;
        } else if ((column == 11 && infoType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS))
                || (column == 11 && infoType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT))
                || (column == 9 && infoType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE))
                || (column == 11 && infoType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE))
                || (column == 11 && infoType.equals(SHHKConnectOverviewPanel.SH_HK_CONNECT_OVERVIEW))
                || (column == 11 && infoType.equals(SHHKConnectOverviewPanel.HK_SH_CONNECT_OVERVIEW))
                || (column == 10 && infoType.equals(RiskAlertBoardPanel.RISK_ALERT_LIST))
                || (column == 11 && infoType.equals(ReitsPanel.REITS_LIST))
                || (column == 11 && infoType.equals(HotSectorPanel.HOTSECTOR_LIST))) {
            StockInfo si = dataAccess.getData(row);
            if (si != null) {
                //                tempNewsImage.setImage(newsImage.getImage());
                //                tempChartImage.setImage(chartImage.getImage());
                //                tempCompanyImage.setImage(companyImage.getImage());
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
                stockLinkLabel.setBackground(bgColor);
                return stockLinkLabel;
            }
        } else {
            String str = (String) value;
            if (column == 2) {
                imageLabel.setBackground(bgColor);
                textLabel.setFont(font);

                StockInfo si = dataAccess.getData(row);

                if (row >= 0 && si != null) {
                    if (Util.todouble(si.getStockChange()) > 0) {
                        image.setImage(raiseImage.getImage());
                        image.setImage(raiseImage.getImage()
                                .getScaledInstance(Math.max((int) (raiseImage.getIconWidth() * autoResizeRatio), 1),
                                                   Math.max((int) (raiseImage.getIconHeight() * autoResizeRatio), 1),
                                                   Image.SCALE_DEFAULT));
                        textLabel.setForeground(upColor);
                        arrowLabel.setIcon(image);
                    } else if (Util.todouble(si.getStockChange()) < 0) {
                        image.setImage(lowImage.getImage());
                        image.setImage(lowImage.getImage()
                                .getScaledInstance(Math.max((int) (raiseImage.getIconWidth() * autoResizeRatio), 1),
                                                   Math.max((int) (raiseImage.getIconHeight() * autoResizeRatio), 1),
                                                   Image.SCALE_DEFAULT));
                        textLabel.setForeground(downColor);
                        arrowLabel.setIcon(image);
                    } else {
                        arrowLabel.setIcon(null);
                        textLabel.setForeground(textColor);
                    }

                    textLabel.setText(str);
                    textLabel.setFont(font);
                } else {
                    arrowLabel.setIcon(null);
                    textLabel.setText("");
                    font = tableHeaderFont;
                }
                return imageLabel;
            } else {
                this.setForeground(textColor);

                if (infoType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS)
                        || infoType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT)
                        || infoType.equals(ReitsPanel.REITS_LIST) || infoType.equals(HotSectorPanel.HOTSECTOR_LIST)) {
                    if (column == 7) {
                        StockInfo si = dataAccess.getData(row);
                        if (si != null) {
                            if (si.is52WkHigh()) {
                                this.setForeground(upColor);
                            }
                        }
                    } else if (column == 8) {
                        StockInfo si = dataAccess.getData(row);
                        if (si != null) {
                            if (si.is52WkLow()) {
                                this.setForeground(downColor);
                            }
                        }
                    }
                }
                
                if (infoType.equals(SHHKConnectOverviewPanel.SH_HK_CONNECT_OVERVIEW)
                        || infoType.equals(SHHKConnectOverviewPanel.HK_SH_CONNECT_OVERVIEW)) {
                    if (column == 8) {
                        StockInfo si = dataAccess.getData(row);
                        if (si != null) {
                            if (si.is52WkHigh()) {
                                this.setForeground(upColor);
                            }
                        }
                    } else if (column == 9) {
                        StockInfo si = dataAccess.getData(row);
                        if (si != null) {
                            if (si.is52WkLow()) {
                                this.setForeground(downColor);
                            }
                        }
                    }
                }
                if ((column == 7 && infoType.equals(IndustryConstituentsPanel.INDUSTRY_CONSTITUENT_ASHARE))
                        || (column == 7 && infoType.equals(SHHKConnectOverviewPanel.SH_HK_CONNECT_OVERVIEW))
                        || (column == 7 && infoType.equals(SHHKConnectOverviewPanel.HK_SH_CONNECT_OVERVIEW))) {
                	
                    if (str.equals(StaticConst.SHHK_TYPE_C)) {
                        this.setForeground(connectStkTypeCFgColor);
                    } else if (str.equals(StaticConst.SHHK_TYPE_E)) {
                        this.setForeground(connectStkTypeEFgColor);
                    }
                    
                    StockInfo info = dataAccess.getData(row);

                    // if (info != null && !str.equals("")) {
                    if (info != null ) {
                        String code = dataAccess.getData(row).getCode();
                        if (StaticDataController.isSHShareCode(code)) {
							if(!str.equals("")){
	                            str = shStockType;
							}
                        } else if (StaticDataController.isSZShareCode(code)) {
 						    if(!str.equals("")){
                              	str = szStockType;
                              	if(info.IsProfInvtor()){ //Added by Rocky for SZ market Professional investor limit.
                            		str += "#";
                              	}
							 }
                        } else {
                           connectionTypeLabel.setValue(info.getStockConnectSHType(), info.getStockConnectSZType());
                            connectionTypeLabel.setBackground(bgColor);
                            return connectionTypeLabel;
                        }
                        
                    }
                    this.setFont(tableNameFont);
                }

                this.setIcon(null);
                this.setText(str);
            }
        }
        return this;
    }

    public void setColor() {
        
        this.connectionTypeLabel.setColor();
        
        oddRowBgColor = ResManager.getColor("RowBGColor_1");
        evenRowBgColor = ResManager.getColor("RowBGColor_2");
        // upColor = ResManager.getColor("PriceUpColor");
        // downColor = ResManager.getColor("PriceDnColor");
        upColor = ResManager.getColor(StaticConst.COLOR_UP);
        downColor = ResManager.getColor(StaticConst.COLOR_DOWN);
        textColor = ResManager.getColor("TextColor");
        highlightBgColor = ResManager.getColor("BullTurnoverBGColor");

        raiseImage = ResManager.getIcon(StaticConst.ICON_ARROW_UP);
        lowImage = ResManager.getIcon(StaticConst.ICON_ARROW_DOWN);

        connectStkTypeCFgColor = ResManager.getColor("ShHkSectorScreen.connectTypeCFgColor");
        connectStkTypeEFgColor = ResManager.getColor("ShHkSectorScreen.connectTypeEFgColor");
    }

    public void setFont() {

        bar.setBaseFont(ResManager.getFont("BidAskForceBarFont"));
        numberFont = ResManager.getFont("TableValueFont_Popup", autoResizeRatio);
        tableNameFont = ResManager.getFont("SectorScreen.TableNameFont", autoResizeRatio);
        tableValueFont = ResManager.getFont("SectorScreen.TableValueFont", autoResizeRatio);
        LabelFont = ResManager.getFont("SectorScreen.TableNameFont", autoResizeRatio);

    }

    public static double ratioDetect = 1.0d;

    public void setFontbyRatio(double ratio) {

        numberFont = ResManager.getFont("TableValueFont_Popup");
        bar.setBaseFont(ResManager.getFont("BidAskForceBarFont"));
        tableNameFont = ResManager.getFont("SectorScreen.TableNameFont");
        LabelFont = ResManager.getFont("SectorScreen.TableNameFont", autoResizeRatio);
        tableValueFont = ResManager.getFont("SectorScreen.TableValueFont");
        
        
        this.connectionTypeLabel.setBaseFont(tableNameFont);
		 this.ratioDetect = ratio;
    }

    public void setText() {
        tableHeaderFont = ResManager.getFont("SectorScreen.TableHeaderFont", autoResizeRatio);
        hkStorkType = ResManager.getText("ShHkSectorScreen.AShareType_HKStock");
        shStockType = ResManager.getText("ShHkSectorScreen.AShareType_SHStock");
        szStockType = ResManager.getText("ShHkSectorScreen.AShareType_SZStock");
        
        this.connectionTypeLabel.setText();
    }

    double[] linkImgSize = { 0.02, 0.24, 0.02, 0.34, 0.02, 0.34, 0.02 };

    public int getClickedImage(double mouseRatio) {
        double d1 = linkImgSize[0];
        double d2 = d1 + linkImgSize[1];
        double d3 = d2 + linkImgSize[2];
        double d4 = d3 + linkImgSize[3];
        double d5 = d4 + linkImgSize[4];
        double d6 = d5 + linkImgSize[5];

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

    public String getInfoType() {
        return infoType;
    }

    public void setInfoType(String infoType) {
        this.infoType = infoType;
    }

    
    class DualLabel extends JLabel{
    	IQLabel leftLabel = new IQLabel();
    	IQLabel middleLabel = new IQLabel();
    	IQLabel rightLabel = new IQLabel();
    	double autoResizeRatio = IQController.monitorRatio;
    	
    	public void setText(){
    		leftLabel.setText(ResManager.getText("SingleQuoteScreen.SH"));
    		rightLabel.setText(ResManager.getText("SingleQuoteScreen.SZ"));
    		middleLabel.setText("/");
    	}
    	
    	public void setBaseFont(Font tableNameFont){
    		leftLabel.setFont(tableNameFont);
    		rightLabel.setFont(tableNameFont);
    		middleLabel.setFont(tableNameFont);
    	}
    	
    	public DualLabel(){
            this.setLayout(new UnResizableTableLayout(new double[][] { 
            	{UnResizableTableLayout.FILL ,UnResizableTableLayout.PREFERRED, UnResizableTableLayout.FILL},
            	  
                { UnResizableTableLayout.FILL } }));
            
            leftLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            rightLabel.setHorizontalAlignment(SwingConstants.LEFT);
            
            // arrowLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            this.add(leftLabel, "0,0");
            this.add(middleLabel, "1,0");
            this.add(rightLabel, "2,0");
            
            this.setOpaque(true);
            
            Font tableNameFont = ResManager.getFont("SectorScreen.TableNameFont",autoResizeRatio);
     
            if(tableNameFont != null){
            	setBaseFont(tableNameFont);
            	
            	
            }
    	}
    	
    	public void setColor(){
    	    Color textColor = ResManager.getColor("TextColor");
    	    middleLabel.setForeground(textColor);
    	}
    	
    	public void setValue(String left, String right){
    		
    	    
            leftLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            rightLabel.setHorizontalAlignment(SwingConstants.LEFT);
            
            leftLabel.setVisible(true);
            middleLabel.setVisible(true);
    		rightLabel.setVisible(true);
    		
    		if("C".equalsIgnoreCase(left)){
    			leftLabel.setForeground(connectStkTypeCFgColor);
    		}else if("E".equalsIgnoreCase(left)){
    			leftLabel.setForeground(connectStkTypeEFgColor);
    		}else{
    			leftLabel.setVisible(false);

    		}
    		
    		if("C".equalsIgnoreCase(right)){
    			rightLabel.setForeground(connectStkTypeCFgColor);
    		}else if("E".equalsIgnoreCase(right)){
    			rightLabel.setForeground(connectStkTypeEFgColor);
    		}else{
    			rightLabel.setVisible(false);

    		}

    	}
    	
    }
    
}
