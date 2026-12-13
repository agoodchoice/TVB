package com.etnet.ui.monitorlist;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Vector;

import javax.swing.ImageIcon;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.etnet.client.StaticConst;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.componets.IQImageLabel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQLegendPanel;
import com.etnet.ui.componets.WarCBBCTurnoverBar;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;
import com.etnet.ui.monitorlist.bean.UnderlyInfo;
import com.etnet.ui.singlequote.ExNominalLabel;
import com.etnet.ui.translog.Util;

public class UnderlyingInfoPanel extends IQPanel {
    private IQLabel codeName;
    private IQLabel nameName;
    private IQLabel nominalName;
    private IQLabel chgName;
    private IQLabel percentChgName;
    private IQLabel highName;
    private IQLabel lowName;
    private IQLabel trunoverName;
    private IQLabel closeName;
    private IQLabel callPutRatioName;

    private IQLabel codeValue;
    private IQLabel nameValue;
    private ExNominalLabel nominalValue;
    private IQLabel chgValue;
    private IQLabel percentChgValue;
    private IQLabel highValue;
    private IQLabel lowValue;
    private IQLabel turnoverValue;
    private IQLabel closeValue;
    private WarCBBCTurnoverBar warCBBCTurnoverBar;

    private Color unchangeColor = null;

    private ContentPanel contentPanel;
    private UnderlyInfo underlyInfo = new UnderlyInfo();
    private IQLegendPanel legendPanel = new IQLegendPanel();
    
    public IQImageLabel zoominBtn = new IQImageLabel();
    public IQImageLabel zoomoutBtn = new IQImageLabel();
    
    private ImageIcon zoomInIc = ResManager.getIcon(StaticConst.ICON_ZOOM_IN_MUTI);
    private ImageIcon zoomOutIc = ResManager.getIcon(StaticConst.ICON_ZOOM_OUT_MUTI);
    private ImageIcon tempImageIcon = new ImageIcon();
    private ImageIcon tempImageIcon1 = new ImageIcon();

    public UnderlyingInfoPanel(ContentPanel panel) {
        this.contentPanel = panel;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
        this.clearData();
    }

    private void createGUI() {
        codeName = new IQLabel();
        nameName = new IQLabel();
        nominalName = new IQLabel();
        chgName = new IQLabel();
        percentChgName = new IQLabel();
        highName = new IQLabel();
        lowName = new IQLabel();
        trunoverName = new IQLabel();
        closeName = new IQLabel();
        callPutRatioName = new IQLabel();

        codeValue = new IQLabel();
        nameValue = new IQLabel();
        nominalValue = new ExNominalLabel(false);
        chgValue = new IQLabel();
        percentChgValue = new IQLabel();
        highValue = new IQLabel();
        lowValue = new IQLabel();
        turnoverValue = new IQLabel();
        closeValue = new IQLabel();
        warCBBCTurnoverBar = new WarCBBCTurnoverBar();

        nominalValue.getNominalValueLabel().setOpaque(false);

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);
        codeValue.setFormatter(formatter);
        nameValue.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL);
        nominalValue.setFormatter(formatter);
        chgValue.setFormatter(formatter);
        percentChgValue.setFormatter(formatter);
        highValue.setFormatter(formatter);
        lowValue.setFormatter(formatter);
        closeValue.setFormatter(formatter);
        formatter = FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT);
        turnoverValue.setFormatter(formatter);

        nominalName.setHorizontalAlignment(SwingConstants.CENTER);
        nominalValue.setHorizontalAlignment(SwingConstants.CENTER);

        // double n = 11.0D;
        // double[][] layoutSize = {
        // { 5, 1.0D / n, TableLayout.FILL, 1.3D / n, 1.0D / n, 1.0D / n, 1.0D / n, 1.0D / n, 1.0D / n, 1.2D / n,
        // 5 }, { TableLayout.FILL, TableLayout.FILL } };
        // this.setLayout(new TableLayout(layoutSize));

        double wholePanelWidth = 889d;
        int extendWidth4Inline = 0;
        if (contentPanel.isWarrant()) {
        	extendWidth4Inline = 20+10+10+10+10;
        }
        double[][] wholePanelLayoutSize = {// 191
                { 5, 61 / wholePanelWidth, TableLayout.FILL, 80 / wholePanelWidth, 76 / wholePanelWidth,
                        76 / wholePanelWidth, 76 / wholePanelWidth, 76 / wholePanelWidth, 61 / wholePanelWidth,
                        97 / wholePanelWidth, (57+extendWidth4Inline) / wholePanelWidth, 10, 57 / wholePanelWidth, 5 }, { TableLayout.FILL, TableLayout.FILL } };
        
        this.setLayout(new TableLayout(wholePanelLayoutSize));

        this.add(codeName, "1, 0");
        this.add(nameName, "2, 0");
        this.add(nominalName, "3, 0");
        this.add(chgName, "4, 0");
        this.add(percentChgName, "5, 0");
        this.add(highName, "6, 0");
        this.add(lowName, "7, 0");
        this.add(trunoverName, "8, 0");
        this.add(callPutRatioName, "9, 0");
        
        //add A-/+ button
        this.add(zoominBtn, "10, 0");
        this.add(zoomoutBtn, "12, 0");
        zoominBtn.setHorizontalAlignment(SwingConstants.RIGHT);
        zoomoutBtn.setHorizontalAlignment(SwingConstants.LEFT);

        this.add(codeValue, "1, 1");
        this.add(nameValue, "2, 1");
        this.add(nominalValue, "3, 1");
        this.add(chgValue, "4, 1");
        this.add(percentChgValue, "5, 1");
        this.add(highValue, "6, 1");
        this.add(lowValue, "7, 1");
        this.add(turnoverValue, "8, 1");
        this.add(warCBBCTurnoverBar, "9, 1");
        this.add(legendPanel, "10,1,12,1");
        
        //set A-/+ button
        zoominBtn.setImageDigitalResize(true);
        int width = zoomInIc.getIconWidth();
        //int height = zoomInIc.getIconWidth();
        int height = (int) (zoomInIc.getIconWidth() * 12d / 16d);
        tempImageIcon.setImage(zoomInIc.getImage().getScaledInstance(width, height, Image.SCALE_DEFAULT));
        zoominBtn.setImage(tempImageIcon);

        zoomoutBtn.setImageDigitalResize(true);
        tempImageIcon1.setImage(zoomOutIc.getImage().getScaledInstance(width, height, Image.SCALE_DEFAULT));
        //zoomoutBtn.setImage(zoomOutIc);
        zoomoutBtn.setImage(tempImageIcon1);
        
        zoominBtn.addMouseListener(new MouseAdapter() {
            public void mouseReleased(MouseEvent e) {
                if (zoominBtn.isEnabled())
                    jbZoomInText_actionPerformed();
            }
        });
        
        zoomoutBtn.addMouseListener(new MouseAdapter() {
            public void mouseReleased(MouseEvent e) {
                if (zoomoutBtn.isEnabled())
                    jbZoomOutText_actionPerformed();
            }
        });
    }
    
    public void jbZoomOutText_actionPerformed() {
        if (contentPanel.zoomIndex < contentPanel.MAX_INDEX){
            ++contentPanel.zoomIndex;
        }

        if (contentPanel.zoomIndex == contentPanel.MAX_INDEX) {
            zoomoutBtn.setEnabled(false);
        }
        if (zoominBtn.isEnabled() == false) {
            zoominBtn.setEnabled(true);
        }
        contentPanel.setZoomInOut();
    }

    public void jbZoomInText_actionPerformed() {
        if (contentPanel.zoomIndex > 0){
            --contentPanel.zoomIndex;
        }

        if (contentPanel.zoomIndex == 0) {
            zoominBtn.setEnabled(false);
        }
        if (zoomoutBtn.isEnabled() == false) {
            zoomoutBtn.setEnabled(true);
        }
        contentPanel.setZoomInOut();
    }
    
    public void adjustZoomButtonVisible(int zoomIndex) {
    	
    	zoomoutBtn.setEnabled(true);
    	zoominBtn.setEnabled(true);
        if (zoomIndex == 0) {
            zoominBtn.setEnabled(false);
        }
        if (zoomIndex >= 4) {
            zoomoutBtn.setEnabled(false);
        }
    }

    public void update(QuoteQueue queue) {
        if (queue != null) {
            QuoteStruct struct = queue.getStruct(0);
            if (struct != null) {
                String code = Util.getDisCode(struct.getCode());
                if (code.equalsIgnoreCase(underlyInfo.getCode())) {
                    underlyInfo.update(struct);
                    // index underlying code
                    if (!code.matches("[0-9]+")) {
                        code = code.substring(code.indexOf(".") + 1);
                    }
                    codeValue.setText(code);

                    nameValue.setText(underlyInfo.getName());
                    nominalValue.refresh(ResManager.getFieldID("nominal"), underlyInfo.getNominal());
                    chgValue.setText(Util.priceFormat(underlyInfo.getChange(), 3, Util.WITHNEGATIVESIGN, true));
                    highValue.setText(Util.priceFormat(underlyInfo.getHigh(), 3, Util.NORMALNEGATIVESIGN, true));
                    lowValue.setText(Util.priceFormat(underlyInfo.getLow(), 3, Util.NORMALNEGATIVESIGN, true));
                    turnoverValue.setText(Util.bigNumVolumeFormat(underlyInfo.getTurnover()));
                    closeValue.setText(Util.priceFormat(underlyInfo.getClose(), 3, Util.NORMALNEGATIVESIGN, true));
                    percentChgValue.setText(Util.percentFormat(underlyInfo.getPerChange(), 3, true, true));

                    Double chg = underlyInfo.getChange();
                    if (chg != null) {
                        nominalValue.setChange((Double) chg);
                    }

                    if (contentPanel.isWarrant()) {
                        warCBBCTurnoverBar.refresh(null, underlyInfo.getTurnoverWarrStruct());
                    } else {
                        warCBBCTurnoverBar.refresh(null, underlyInfo.getTurnoverCBBCStruct());
                    }
                }
            }
        }
    }

    @Override
    public void clearData() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                underlyInfo.clearData();

                codeValue.setText("");
                nameValue.setText("");
                nominalValue.clearData();
                chgValue.setText("");
                percentChgValue.setText("");
                highValue.setText("");
                lowValue.setText("");
                turnoverValue.setText("");
                closeValue.setText("");
                warCBBCTurnoverBar.clearData();

                nominalValue.setIcon(null);
                nominalValue.setForeground(unchangeColor);
            }
        });
    }

    public Vector<String> getFieldIdsVector() {
        Vector<String> vector = new Vector<String>();
        vector.clear();
        vector.add(ResManager.getFieldID("code"));
        vector.add(ResManager.getFieldID("nameTChi"));
        vector.add(ResManager.getFieldID("nameSChi"));
        vector.add(ResManager.getFieldID("nameEng"));
        vector.add(ResManager.getFieldID("nominal"));
        vector.add(ResManager.getFieldID("change"));
        vector.add(ResManager.getFieldID("perChange"));
        vector.add(ResManager.getFieldID("high"));
        vector.add(ResManager.getFieldID("low"));
        vector.add(ResManager.getFieldID("turnover"));
        vector.add(ResManager.getFieldID("close"));
        if (contentPanel.isWarrant()) {
            vector.add(ResManager.getFieldID("UnderlyingWARTurnover"));
        } else {
            vector.add(ResManager.getFieldID("UnderlyingCBBCTurnover"));
        }
        return vector;
    }

    public void setColor() {
        Color underlyTitleFgColor = ResManager.getColor("MonitorListScreen.UnderlyTitleFgColor");
        Color underlyValueFgColor = ResManager.getColor("MonitorListScreen.UnderlyValueFgColor");
        Color callTurnoverBGColor = ResManager.getColor("MonitorListScreen.CallTurnoverBG");
        Color putTurnoverBGColor = ResManager.getColor("MonitorListScreen.PutTurnoverBG");
        Color bullTurnoverBGColor = ResManager.getColor("MonitorListScreen.BullTurnoverBG");
        Color bearTurnoverBGColor = ResManager.getColor("MonitorListScreen.BearTurnoverBG");
        Color ratioBarTextColor = ResManager.getColor("MonitorListScreen.RatioBarTextColor");
        Color callBullLegendColor = ResManager.getColor("MonitorListScreen.CallBullCodeFgColor");
        Color putBearCodeFgColor = ResManager.getColor("MonitorListScreen.PutBearCodeFgColor");
        Color InlineLegendColor = ResManager.getColor("MonitorListScreen.InlineFgColor");

        this.setBackground(ResManager.getColor("MonitorListScreen.UnderlyBgColor"));
        warCBBCTurnoverBar.setBackground(ResManager.getColor("MonitorListScreen.UnderlyBgColor"));
        if (contentPanel.isWarrant()) {
            warCBBCTurnoverBar.setColors(callTurnoverBGColor, putTurnoverBGColor, ratioBarTextColor);
        } else {
            warCBBCTurnoverBar.setColors(bullTurnoverBGColor, bearTurnoverBGColor, ratioBarTextColor);
        }

        unchangeColor = underlyValueFgColor;

        codeName.setForeground(underlyTitleFgColor);
        nameName.setForeground(underlyTitleFgColor);
        nominalName.setForeground(underlyTitleFgColor);
        chgName.setForeground(underlyTitleFgColor);
        percentChgName.setForeground(underlyTitleFgColor);
        highName.setForeground(underlyTitleFgColor);
        lowName.setForeground(underlyTitleFgColor);
        trunoverName.setForeground(underlyTitleFgColor);
        closeName.setForeground(underlyTitleFgColor);
        callPutRatioName.setForeground(underlyTitleFgColor);

        codeValue.setForeground(underlyValueFgColor);
        nameValue.setForeground(underlyValueFgColor);
        nominalValue.setColor();
        chgValue.setForeground(underlyValueFgColor);
        percentChgValue.setForeground(underlyValueFgColor);
        highValue.setForeground(underlyValueFgColor);
        lowValue.setForeground(underlyValueFgColor);
        turnoverValue.setForeground(underlyValueFgColor);
        closeValue.setForeground(underlyValueFgColor);
        if (contentPanel.isWarrant()) {
        	legendPanel.setColor(new Color[] { callBullLegendColor, putBearCodeFgColor, InlineLegendColor });
        } else {
        	legendPanel.setColor(new Color[] { callBullLegendColor, putBearCodeFgColor});
        }
        
        legendPanel.setTextColor(underlyValueFgColor);

    }

    public void setFont() {
        Font nameFont = ResManager.getFont("UnderlyNameFont");
        Font valueFont = ResManager.getFont("UnderlyValueFont");
        Font warCBBCTurnoverBarFont = ResManager.getFont("WarCBBCTurnoverBarFont");

        codeName.setBaseFont(nameFont);
        nameName.setBaseFont(nameFont);
        nominalName.setBaseFont(nameFont);
        chgName.setBaseFont(nameFont);
        percentChgName.setBaseFont(nameFont);
        highName.setBaseFont(nameFont);
        lowName.setBaseFont(nameFont);
        trunoverName.setBaseFont(nameFont);
        closeName.setBaseFont(nameFont);
        callPutRatioName.setBaseFont(nameFont);

        codeValue.setBaseFont(valueFont);
        nameValue.setBaseFont(nameFont);
        nominalValue.setBaseFont(valueFont);
        chgValue.setBaseFont(valueFont);
        percentChgValue.setBaseFont(valueFont);
        highValue.setBaseFont(valueFont);
        lowValue.setBaseFont(valueFont);
        turnoverValue.setBaseFont(valueFont);
        closeValue.setBaseFont(valueFont);
        warCBBCTurnoverBar.setBaseFont(warCBBCTurnoverBarFont);
        legendPanel.setTextFont(nameFont);

    }

    public void setText() {
        codeName.setText(ResManager.getText("MonitorListScreen.UnderlyCode"));
        nameName.setText(ResManager.getText("MonitorListScreen.UnderlyName"));
        nominalName.setText(ResManager.getText("MonitorListScreen.UnderlyNominal"));
        chgName.setText(ResManager.getText("MonitorListScreen.UnderlyChange"));
        percentChgName.setText(ResManager.getText("MonitorListScreen.UnderlyPerChg"));
        highName.setText(ResManager.getText("MonitorListScreen.UnderlyHigh"));
        lowName.setText(ResManager.getText("MonitorListScreen.UnderlyLow"));
        trunoverName.setText(ResManager.getText("MonitorListScreen.UnderlyTurnover"));
        closeName.setText(ResManager.getText("MonitorListScreen.UnderlyClose"));

        String txt = (contentPanel.isWarrant()) ? (ResManager.getText("MonitorListScreen.UnderlyCallPutBarName"))
                : (ResManager.getText("MonitorListScreen.UnderlyBullBearName"));
        callPutRatioName.setText(txt);
        if (contentPanel.isWarrant()) {
            legendPanel.setName(new String[] { ResManager.getText("IQ.Call"), ResManager.getText("IQ.Put") , ResManager.getText("IQ.Inline")});
        } else {
            legendPanel.setName(new String[] { ResManager.getText("IQ.Bull"), ResManager.getText("IQ.Bear") });
        }
    }

    public String getUnderlyingCode() {
        if (underlyInfo != null) {
            return underlyInfo.getCode();
        } else
            return null;
    }

    public void setUnderlyingCode(String underlyingCode) {
        if (underlyInfo != null) {
            underlyInfo.setCode(underlyingCode);
        }
    }
}
