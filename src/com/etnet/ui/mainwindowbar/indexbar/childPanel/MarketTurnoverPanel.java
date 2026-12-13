package com.etnet.ui.mainwindowbar.indexbar.childPanel;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.client.IQClient;
import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.RollComponent;
import com.etnet.ui.mainwindowbar.indexbar.bean.IndexInfo;

public class MarketTurnoverPanel extends JPanel implements RollComponent {
    int baseComponentWidth = 239;
    int baseComponentHeight = 21;
    int componentWidth;
    int componentHeight;
    
    IndexInfo info = null;

    public MarketTurnoverPanel() {
        createGUI();
    }

    IQLabel marketTurnoverTextLabel = new IQLabel();

    private final JPanel marketTurnoverPanel = new JPanel(); // Added by Rocky
    private final IQLabel marketTurnoverLabel = new IQLabel();
    private final IQLabel marketTurnoverUnit = new IQLabel();

    IQLabel marketTurnoverPercentLabel = new IQLabel();

    public void createGUI() {
        this.setOpaque(false);

        double panelWidth = 221;
        double[][] panelSize = {
                { 2 / panelWidth, 105 / panelWidth, 55 / panelWidth, 13 / panelWidth, 48 / panelWidth },
                { TableLayout.FILL } }; // 46must

        this.setLayout(new TableLayout(panelSize));
        this.add(marketTurnoverTextLabel, "1,0");
        this.add(marketTurnoverLabel, "2,0");
        this.add(marketTurnoverUnit, "3,0");
        this.add(marketTurnoverPercentLabel, "4,0");

        this.marketTurnoverLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        this.marketTurnoverUnit.setHorizontalAlignment(SwingConstants.LEFT);

        marketTurnoverPanel.setBorder(null);

        marketTurnoverTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
        marketTurnoverLabel.setBorder(null);
        marketTurnoverUnit.setPreString("");
        marketTurnoverUnit.setBorder(null);

        marketTurnoverPercentLabel.setHorizontalAlignment(SwingConstants.CENTER);
    }

    public static final int WARRENTTYPE = 0;
    public static final int CBBCTYPE = 1;
    public static final int SHORTSELL = 2;
    int type;

    public void setMarketTurnoverType(int type) {
        this.type = type;
        if (type == WARRENTTYPE) {
            marketTurnoverTextLabel.setText(warrentStr);
        } else if (type == CBBCTYPE) {
            marketTurnoverTextLabel.setText(cbbcStr);
        } else if (type == SHORTSELL) {
            marketTurnoverTextLabel.setText(shortsellStr);
        }
    }

    public void refresh(IndexInfo info) {
        this.info = info;
        if (info.fieldChange("UNDERLYINGCBBCTURNOVER")) {
            if (type == CBBCTYPE) {
                Long value = (Long) info.getValue("UNDERLYINGCBBCTURNOVER");

                if (Parameters.isTestIndex) {
                    value = new Long("999949333333");
                }
                String[] str = null;
                str = com.etnet.ui.util.Formatter.formatLongWithUnit(ResManager.getLanguage(), value);

                if (str != null && str.length == 2) {
                    marketTurnoverLabel.setText(str[0]);
                    marketTurnoverUnit.setText(str[1]);
                }
            }
        }
        if (info.fieldChange("CBBCTURNOVERPERCENTMT")) {
            if (type == CBBCTYPE) {
                marketTurnoverPercentLabel.setText((String) info.getShowValue("CBBCTURNOVERPERCENTMT"));
                if (Parameters.isTestIndex) {
                    marketTurnoverPercentLabel.setText("99.99%");
                }
            }
        }
        if (info.fieldChange("UNDERLYINGWARTURNOVER")) {
            if (type == WARRENTTYPE) {
                Long value = (Long) info.getValue("UNDERLYINGWARTURNOVER");
                String[] str = null;

                str = com.etnet.ui.util.Formatter.formatLongWithUnit(ResManager.getLanguage(), value);

                if (str != null && str.length == 2) {
                    marketTurnoverLabel.setText(str[0]);
                    marketTurnoverUnit.setText(str[1]);
                }
            }
        }
        if (info.fieldChange("WARTURNOVERPERCENTMT")) {
            if (type == WARRENTTYPE) {
                marketTurnoverPercentLabel.setText((String) info.getShowValue("WARTURNOVERPERCENTMT"));
            }
        }
        if (info.fieldChange(StaticConst.FIELDID_SHORTSELL) && type == SHORTSELL) {
            Long value = (Long) info.getValue(StaticConst.FIELDID_SHORTSELL);
            String[] str = null;
            str = com.etnet.ui.util.Formatter.formatLongWithUnit(ResManager.getLanguage(), value);
            if (str != null && str.length == 2) {
                marketTurnoverLabel.setText(str[0]);
                marketTurnoverUnit.setText(str[1]);
            }
        }
        if (info.fieldChange(StaticConst.FIELDID_SHORTSELLPERCEN) && type == SHORTSELL) {
            marketTurnoverPercentLabel.setText((String) info.getShowValue(StaticConst.FIELDID_SHORTSELLPERCEN));
        }
    }

    public int getComponentWidth() {
        return componentWidth;
    }

    public void setComponentWidth(int componentWidth) {
        this.componentWidth = componentWidth;
    }

    public int getComponentHeight() {
        return componentHeight;
    }

    public void setComponentHeight(int componentHeight) {
        this.componentHeight = componentHeight;
    }

    double ratio = 1.0;
    double xratio = 1.0;
    double yratio = 1.0;

    public double getXratio() {
        return xratio;
    }

    public void setXratio(double xratio) {
        this.xratio = xratio;
        componentWidth = (int) Math.rint(baseComponentWidth * xratio);
    }

    public double getYratio() {
        return yratio;
    }

    public void setYratio(double yratio) {
        this.yratio = yratio;
        componentHeight = (int) Math.rint(baseComponentHeight * yratio);
    }

    public double getRatio() {
        return ratio;
    }

    public void setRatio(double ratio) {
        this.ratio = ratio;
    }

    public void setColor() {
        Color whiteColor = ResManager.getColor("IndexBarScreen.TextColor");

        marketTurnoverTextLabel.setForeground(whiteColor);
        marketTurnoverLabel.setForeground(whiteColor);
        // new
        marketTurnoverPanel.setOpaque(false);
        marketTurnoverUnit.setForeground(whiteColor);

        marketTurnoverPercentLabel.setForeground(whiteColor);
    }

    public void setFont() {
        Font textFont = ResManager.getFont("IndexBarMarketTurnover.textFont");
        Font numberFont = ResManager.getFont("IndexBarMarketTurnover.numberFont");
        Font unitFont = ResManager.getFont("IndexBarMarketTurnover.unitFont");
        Font percentFont = ResManager.getFont("IndexBarMarketTurnover.percentFont");
        marketTurnoverTextLabel.setBaseFont(textFont);
        marketTurnoverLabel.setBaseFont(numberFont);
        marketTurnoverUnit.setBaseFont(unitFont);
        marketTurnoverPercentLabel.setBaseFont(percentFont);

    }

    String cbbcStr;
    String warrentStr;
    String shortsellStr;
    String shortSellPreStr;
    String shortSellHalfStr;
    String shortSellFullStr;

    public void setText() {
        warrentStr = ResManager.getText("IndexBarScreen.WarTurnover");
        cbbcStr = ResManager.getText("IndexBarScreen.CBBCTurnover");
        shortsellStr = ResManager.getText("IndexBarScreen.Shortsell");

        shortSellPreStr = ResManager.getText("IndexBarScreen.ShortsellPre");
        shortSellHalfStr = ResManager.getText("IndexBarScreen.ShortsellHalf");
        shortSellFullStr = ResManager.getText("IndexBarScreen.ShortsellFull");

        setMarketTurnoverType(this.type);

        setFont();
        
        if(this.info != null){
            refresh(this.info);
        }
        revalidate();
    }

    boolean isShow = false;

    public boolean isShow() {
        return isShow;
    }

    public void setShow(boolean isShow) {
        this.isShow = isShow;
    }

    public void needShowFlag(int showType) {
        if(marketTurnoverTextLabel == null){
            return;
        }
        switch (showType) {
        case 1:
            marketTurnoverTextLabel.setText(shortsellStr + shortSellPreStr);
            break;
        case 2:
            marketTurnoverTextLabel.setText(shortsellStr + shortSellHalfStr);
            break;
        case 3:
             marketTurnoverTextLabel.setText(shortsellStr + shortSellFullStr);
            break;
        default:
            marketTurnoverTextLabel.setText(shortsellStr);
        }
    }
    
    public void revalidate() {
        if(this.type == SHORTSELL){
            needShowFlag(needHalfDayFlag(DataLoadScreen.getShortSellDate()));
        }
        super.revalidate();
    }
    

    
    public static int needHalfDayFlag(Object value) {
        int retType = 0;
        
        if(value == null){
            return retType;
        }
        
        try {
            String valueStr = value.toString();
            if (valueStr.length() > 11) {
                SimpleDateFormat shortSellDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                Date shortSellDate = shortSellDateFormat.parse(valueStr);
                
                SimpleDateFormat tradingDayFormat = new SimpleDateFormat("yyyyMMdd");
                Date tradingDate = tradingDayFormat.parse(StaticDataController.getToday_HK());

                if (shortSellDate.before(tradingDate)) {
                    retType = 1;
                } else {
                    Calendar shortSellCal = Calendar.getInstance(IQClient.timeZone_GMT8);
                    shortSellCal.setTime(shortSellDate);
                    
                    if (shortSellCal.get(GregorianCalendar.HOUR_OF_DAY) < 15) {
                        retType = 2;
                    } else {
                        retType = 3;
                    }
                }
            }
        } catch (ParseException e) {
            return retType;
        }
        return retType;
    }
}
