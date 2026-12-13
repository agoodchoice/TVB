package com.etnet.ui.miq.medwarrcbbc.monitorlist;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.util.Vector;

import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.componets.IQLabel;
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
    private HeaderPanel headerPanel;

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

        double n = 10.0D;
        double[][] layoutSize = {
                { 1, 1.4D / n, 2.2D / n, 1.4D / n, 0.9D / n, 0.9D / n, 1.15D / n, 1.15D / n, 1.1D / n, TableLayout.FILL },
                { 2, TableLayout.FILL, TableLayout.FILL } };
        this.setLayout(new TableLayout(layoutSize));

        this.add(codeName, "1, 1");
        this.add(nameName, "2, 1");
        this.add(nominalName, "3, 1");
        this.add(chgName, "4, 1");
        this.add(percentChgName, "5, 1");
        this.add(highName, "6, 1");
        this.add(lowName, "7, 1");
        this.add(trunoverName, "8, 1");
        // this.add(callPutRatioName, "9, 0");

        this.add(codeValue, "1, 2");
        this.add(nameValue, "2, 2");
        this.add(nominalValue, "3, 2");
        this.add(chgValue, "4, 2");
        this.add(percentChgValue, "5, 2");
        this.add(highValue, "6, 2");
        this.add(lowValue, "7, 2");
        this.add(turnoverValue, "8, 2");
        // this.add(warCBBCTurnoverBar, "9, 1");
    }

    public void update(QuoteQueue queue) {
        if (queue != null) {
            QuoteStruct struct = queue.getStruct(0);
            if (struct != null) {
                String code = struct.getCode();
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
                        headerPanel.updateData(underlyInfo.getTurnoverWarrStruct());
                    } else {
                        warCBBCTurnoverBar.refresh(null, underlyInfo.getTurnoverCBBCStruct());
                        headerPanel.updateData(underlyInfo.getTurnoverCBBCStruct());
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

    public void setHeaderPanel(HeaderPanel headerPanel) {
        // TODO Auto-generated method stub
        this.headerPanel = headerPanel;
    }
}
