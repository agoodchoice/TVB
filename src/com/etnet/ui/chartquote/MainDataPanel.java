package com.etnet.ui.chartquote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.util.HashMap;

import javax.swing.JPanel;

import com.etnet.client.Parameters;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.RefreshableObj;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;
import com.etnet.ui.singlequote.ExNominalLabel;

/**
 * This panel display common info for Stock,Warrant,CBBC.
 * 
 * @author IQ team
 */
public class MainDataPanel extends IQPanel {
    /* name-labels */
    protected IQLabel nominalName;
    private IQLabel chgName;
    private IQLabel percentChgName;

    /* value-labels */
    protected ExNominalLabel nominalValue;
    private IQLabel chgValue;
    private IQLabel percentChgValue;

    private JPanel nameLabelPanel;
    private JPanel valueLabelPanel;
    private RefreshableObj CASTriggerRefreshObj;
    private RefreshableObj recoverNomimalNameRefreshObj;
    protected boolean isDayCloseFieldReturn;

    public MainDataPanel(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    @Override
    public void clearData() {
        nominalValue.clearData();
        chgValue.setText("");
        percentChgValue.setText("");
        isDayCloseFieldReturn = false;
    }

    protected void createGUI() {
        createNameLabels();
        createValueLabels();
        setFormatForValueLabel();

        nameLabelPanel = new JPanel();
        valueLabelPanel = new JPanel();

        double[] rowSize = new double[3];
        for (int i = 0; i < rowSize.length; i++) {
            if (i == 0) {
                rowSize[i] = TableLayout.FILL;
                continue;
            } else {
                rowSize[i] = 1.0 / rowSize.length;
            }
        }
        double[][] size = { { 5, TableLayout.FILL }, rowSize };
        TableLayout tableLayout = new TableLayout(size);
        nameLabelPanel.setLayout(tableLayout);
        valueLabelPanel.setLayout(tableLayout);

        int col = 1;
        int row = 0;
        nameLabelPanel.add(nominalName, col + "," + (row++));
        nameLabelPanel.add(chgName, col + "," + (row++));
        nameLabelPanel.add(percentChgName, col + "," + (row++));

        col = 1;
        row = 0;
        valueLabelPanel.add(nominalValue, col + "," + (row++));
        valueLabelPanel.add(chgValue, col + "," + (row++));
        valueLabelPanel.add(percentChgValue, col + "," + (row++));

        this.setLayout(new TableLayout(new double[][] { { 0.5, TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(nameLabelPanel, "0, 0");
        this.add(valueLabelPanel, "1, 0");
    }

    private void createNameLabels() {
        nominalName = new IQLabel();
        chgName = new IQLabel();
        percentChgName = new IQLabel();

        CASTriggerRefreshObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                String[] flag;
                if (value != null && (flag = value.toString().split("\\|")).length == 2) {
                    isDayCloseFieldReturn = true;
                    if ("C".equalsIgnoreCase(flag[1])) {
                        nominalName.setText(ResManager.getText("SingleQuoteScreen.Closing"));
                    } else {
                        nominalName.setText(ResManager.getText("SingleQuoteScreen.nominalName"));
                    }
                }
            }
        };
        // this add in 7.8 version, discuss with stephen and andrew, they agree do this.
        // this logic maybe not good , but if can make business good, because of it can fix flash , when nominal text be change.
        // if this code is valid code, because of only currency field value can be get always in client(if not currency , it also come back "()").
        recoverNomimalNameRefreshObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                if (!isDayCloseFieldReturn) {
                    nominalName.setText(ResManager.getText("SingleQuoteScreen.nominalName"));
                }
            }
        };
    }

    protected void createValueLabels() {
        nominalValue = new ExNominalLabel(false);
        if (Parameters.isNewColorStyle) {
            nominalValue.setImageLabelStyle(Parameters.nominalChgColor);
            nominalValue.setAppliedNewColorStyle(true);
        }

        chgValue = new IQLabel("") {
            @Override
            public void refresh(String fieldID, Object value) {
                super.refresh(fieldID, value);
                nominalValue.setChange((Double) value);
                if (Parameters.isNewColorStyle) {
                    this.setChange((Double) value, Parameters.nominalChgColor);
                    percentChgValue.setChange((Double) value, Parameters.nominalChgColor);
                }
            }
        };
        percentChgValue = new IQLabel("");
    }

    private void setFormatForValueLabel() {
        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_WITH_PN_SIGN);
        chgValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PNP_SIGN);
        percentChgValue.setFormatter(formatter);

        formatter = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL_NONCOMMA);
        nominalValue.setFormatter(formatter);
    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.clear();
        fieldToComponentMap.put(ResManager.getFieldID("currency"), this.recoverNomimalNameRefreshObj);
        fieldToComponentMap.put(ResManager.getFieldID("nominal"), nominalValue);
        fieldToComponentMap.put(ResManager.getFieldID("change"), chgValue);
        fieldToComponentMap.put(ResManager.getFieldID("perChange"), percentChgValue);
        fieldToComponentMap.put(ResManager.getFieldID("D_DayClose"), this.CASTriggerRefreshObj);
        fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color captionBGColor = ResManager.getColor("ChartQuoteScreen.CaptionBGColor");
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        Color textColor = ResManager.getColor("TextColor");

        nominalValue.setBackground(valueBGColor);
        nameLabelPanel.setBackground(captionBGColor);
        valueLabelPanel.setBackground(valueBGColor);

        nominalName.setForeground(textColor);
        chgName.setForeground(textColor);
        percentChgName.setForeground(textColor);

        nominalValue.setColor();
        chgValue.setForeground(textColor);
        if (Parameters.isNewColorStyle) {
            chgValue.setColor();
            percentChgValue.setColor();
        }
        percentChgValue.setForeground(textColor);
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("FieldNameFont");
        Font valueFont = ResManager.getFont("FieldValueFont");
        Font nominalValueBigFont = ResManager.getFont("NominalValueBigFont");

        /* set font for name-label */
        nominalName.setBaseFont(nameFont);
        chgName.setBaseFont(nameFont);
        percentChgName.setBaseFont(nameFont);

        /* set font for value-label */
        nominalValue.setBaseFont(nominalValueBigFont);
        chgValue.setBaseFont(valueFont);
        percentChgValue.setBaseFont(valueFont);
    }

    public void setText() {
        nominalName.setText(ResManager.getText("SingleQuoteScreen.nominalName"));
        chgName.setText(ResManager.getText("SingleQuoteScreen.chgName"));
        percentChgName.setText(ResManager.getText("SingleQuoteScreen.percentChgName"));
    }
}
