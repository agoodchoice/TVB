package com.etnet.ui.mainwindowbar.indexbar.childPanel;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.lang.reflect.InvocationTargetException;

import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.SteppedComboBox;
import com.etnet.ui.mainwindowbar.indexbar.ChangeLabel;
import com.etnet.ui.mainwindowbar.indexbar.NominalLabel;
import com.etnet.ui.mainwindowbar.indexbar.bean.IndexInfo;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.FutureUtilities;

public class FutureIndexPanel extends InnerPanel {
    boolean isTrimPercentageChangeSignSymbol = false;

    public FutureIndexPanel() {
        createGUI();
    }

    private IQLabel futureIndexNameLabel = new IQLabel();
    private NominalLabel futureIndexNominalLabel = new NominalLabel();
    // private ChangeLabel futureIndexChangeLabel = new ChangeLabel();

    private ChangeLabel futureIndexChangeLabel = new ChangeLabel();
    private IQLabel premTextLabel = new IQLabel();
    private IQLabel premLabel = new IQLabel();
    private IQLabel futureIndexQuantityTextLabel = new IQLabel();
    private IQLabel futureIndexQuantityLabel = new IQLabel();
    private IQLabel quantityLabel = new IQLabel();
    private SteppedComboBox futureIndexComboBox = new SteppedComboBox();
    JPanel panel1 = new JPanel();
    JPanel panel2 = new JPanel();

    public void createGUI() {
        // double panelWidth = 452;
        // double[][] panelSize = {
        // { 60 / panelWidth, 80 / panelWidth, 3 / panelWidth, 120 / panelWidth, 2 / panelWidth, 40 / panelWidth,
        // 30 / panelWidth, 30 / panelWidth, 49 / panelWidth, 15 / panelWidth, 3 / panelWidth,
        // 20 / panelWidth }, { TableLayout.FILL } };
        // double panelWidth = 412; //-40
        // double[][] panelSize = {
        // { 42 / panelWidth, 80 / panelWidth, 3 / panelWidth, 118 / panelWidth, 2 / panelWidth, 30 / panelWidth,
        // 30 / panelWidth, 30 / panelWidth, 49 / panelWidth, 15 / panelWidth, 3 / panelWidth,
        // 20 / panelWidth }, { TableLayout.FILL } };

        // double panelWidth = 412; //-40
        // double[][] panelSize = {
        // { 60 / panelWidth, 60 / panelWidth, 3 / panelWidth, 120 / panelWidth, 2 / panelWidth, 26 / panelWidth,
        // 30 / panelWidth, 30 / panelWidth, 49 / panelWidth, 15 / panelWidth, 3 / panelWidth,
        // 20 / panelWidth }, { TableLayout.FILL } };
        // double panelWidth = 422; //-30
        // double panelWidth = 428; // -20
        // double[][] panelSize = { //ok for 13
        // { 80 / panelWidth, 60 / panelWidth, 3 / panelWidth, 100 / panelWidth, 2 / panelWidth, 30 / panelWidth,
        // 30 / panelWidth, 30 / panelWidth, 49 / panelWidth, 15 / panelWidth, 3 / panelWidth,
        // 20 / panelWidth }, { TableLayout.FILL } };

        // double[][] panelSize = {
        // { 60 / panelWidth, 80 / panelWidth, 3 / panelWidth, 95 / panelWidth, 2 / panelWidth, 40 / panelWidth,
        // 30 / panelWidth, 30 / panelWidth, 49 / panelWidth, 15 / panelWidth, 3 / panelWidth,
        // 20 / panelWidth }, { TableLayout.FILL } };
        // double[][] panelSize = {
        // { 60 / panelWidth, 80 / panelWidth, 3 / panelWidth, 95 / panelWidth, 5 / panelWidth, 35 / panelWidth,
        // 30 / panelWidth, 30 / panelWidth, 46 / panelWidth, 15 / panelWidth, 3 / panelWidth,
        // 20 / panelWidth }, { TableLayout.FILL } };
        // double[][] panelSize = {
        // { 66 / panelWidth, 80 / panelWidth, 3 / panelWidth, 93 / panelWidth, 5 / panelWidth, 35 / panelWidth,
        // 30 / panelWidth, 30 / panelWidth, 46 / panelWidth, 15 / panelWidth, 3 / panelWidth,
        // 20 / panelWidth }, { TableLayout.FILL } };
        // double[][] panelSize = {
        // { 66 / panelWidth, 80 / panelWidth, 3 / panelWidth, 89 / panelWidth, 3 / panelWidth, 35 / panelWidth,
        // 30 / panelWidth, 30 / panelWidth, 51 / panelWidth, 17 / panelWidth, 2 / panelWidth,
        // 20 / panelWidth }, { TableLayout.FILL } };

        // double[][] panelSize = {
        // { 66 / panelWidth, 80 / panelWidth, 3 / panelWidth, 89 / panelWidth, 3 / panelWidth, 39 / panelWidth,
        // 30 / panelWidth, 27 / panelWidth, 51 / panelWidth, 17 / panelWidth, 2 / panelWidth,
        // 20 / panelWidth }, { TableLayout.FILL } };

        // double[][] panelSize = {
        // { 71 / panelWidth, 77 / panelWidth, 1 / panelWidth, 89 / panelWidth, 3 / panelWidth, 40 / panelWidth,
        // 30 / panelWidth, 26 / panelWidth, 51 / panelWidth, 17 / panelWidth, 2 / panelWidth,
        // 20 / panelWidth }, { TableLayout.FILL } };

        // double[][] panelSize = {
        // { 74 / panelWidth, 74 / panelWidth, 1 / panelWidth, 89 / panelWidth, 3 / panelWidth, 40 / panelWidth,
        // 30 / panelWidth, 26 / panelWidth, 51 / panelWidth, 17 / panelWidth, 2 / panelWidth,
        // 20 / panelWidth }, { TableLayout.FILL } };

        // double[][] panelSize = {
        // { 74 / panelWidth, 62 / panelWidth, 1 / panelWidth, 100 / panelWidth, 4 / panelWidth, 40 / panelWidth,
        // 30 / panelWidth, 26 / panelWidth, 51 / panelWidth, 17 / panelWidth, 2 / panelWidth,
        // 20 / panelWidth }, { TableLayout.FILL } };

        // panelWidth = 441.0;
        // double[][] panelSize = {
        // { 78 / panelWidth, 60 / panelWidth, 4 / panelWidth, 112 / panelWidth, 3 / panelWidth, 40 / panelWidth,
        // 30 / panelWidth, 25 / panelWidth, 50 / panelWidth, 17 / panelWidth, 2 / panelWidth,
        // 20 / panelWidth }, { TableLayout.FILL } };

        // double[][] panelSize = {
        // { 75 / panelWidth, 63 / panelWidth, 4 / panelWidth, 113 / panelWidth, 3 / panelWidth, 40 / panelWidth,
        // 30 / panelWidth, 26 / panelWidth, 48 / panelWidth, 17 / panelWidth, 2 / panelWidth,
        // 20 / panelWidth }, { TableLayout.FILL } };

        // double[][] panelSize = {
        // { 64 / panelWidth, 85 / panelWidth, 2 / panelWidth, 110 / panelWidth, 2 / panelWidth, 39 / panelWidth,
        // 30 / panelWidth, 26 / panelWidth, 48 / panelWidth, 13 / panelWidth, 2 / panelWidth,
        // 20 / panelWidth }, { TableLayout.FILL } };
        //
        // this.setLayout(new TableLayout(panelSize));
        // this.add(futureIndexNameLabel, "0,0");
        // this.add(futureIndexNominalLabel, "1,0");
        // this.add(futureIndexChangeLabel, "3,0");
        // this.add(premTextLabel, "5,0");
        // this.add(premLabel, "6,0");
        // this.add(futureIndexQuantityTextLabel, "7,0");
        // this.add(futureIndexQuantityLabel, "8,0");
        // this.add(quantityLabel, "9,0");
        // // this.add(futureIndexComboBox, "11,0");
        // this.add(futureIndexComboBox, "11, 0, C, C");

        // double panelWidth = 245.0;

        double[][] panelSize = { { TableLayout.FILL }, { 0.55, 0.40, 0.05 } };

        double panelWidth = 231.0;
        double[][] panel1Size = {
                { 61 / panelWidth, 72 / panelWidth, 6 / panelWidth, TableLayout.FILL, 36 / panelWidth, 36 / panelWidth,
                        17 / panelWidth }, { TableLayout.FILL } };
        panel1.setLayout(new TableLayout(panel1Size));
        panel1.add(futureIndexNameLabel, "0,0");
        panel1.add(futureIndexNominalLabel, "1,0");
        panel1.add(premTextLabel, "4,0");
        panel1.add(premLabel, "5,0");
        panel1.add(futureIndexComboBox, "6,0,C,C");

        double[][] panel2Size = { { 139 / panelWidth, TableLayout.FILL, 35 / panelWidth, 54 / panelWidth },
                { TableLayout.FILL } };
        panel2.setLayout(new TableLayout(panel2Size));
        panel2.add(futureIndexChangeLabel, "0,0");
        panel2.add(futureIndexQuantityTextLabel, "2,0");
        panel2.add(futureIndexQuantityLabel, "3,0");

        this.setLayout(new TableLayout(panelSize));
        this.add(panel1, "0,0");
        this.add(panel2, "0,1");

        futureIndexComboBox.setPopupWidth(200);
        futureIndexNameLabel.setPreString(" ");
        futureIndexNameLabel.setHorizontalAlignment(SwingConstants.LEFT);

        futureIndexNominalLabel.setNominalHorizontalAlignment(SwingConstants.RIGHT);
        futureIndexChangeLabel.setChangeLabelHorizontalAlignment(SwingConstants.RIGHT);
        premTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
        premLabel.setHorizontalAlignment(SwingConstants.LEFT);
        futureIndexQuantityTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
        futureIndexQuantityLabel.setHorizontalAlignment(SwingConstants.LEFT);
        quantityLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        if (Parameters.isNewColorStyle) {
            futureIndexNominalLabel.setAppliedNewColorStyle(true);
            futureIndexChangeLabel.setAppliedNewColorStyle(true);
        }

    }

    public void clear() {
        futureIndexNominalLabel.clear();
        futureIndexChangeLabel.clear();
        futureIndexQuantityLabel.setText(null);
        premLabel.setText(null);
        premTextLabel.setText(null);
    }

    public static void main(String[] args) {
        FutureIndexPanel panel = new FutureIndexPanel();
        panel.setColor();
        panel.setText();
        panel.setFont();

        // panel.futureIndexNominalLabel.setNominalStr("20,000");
        // panel.futureIndexNominalLabel.setChange(8888d);
        // panel.futureIndexChangeLabel.setChangeStr("+8888");
        // panel.futureIndexChangeLabel.setPerChangeStr("+20.00%");
        // panel.premLabel.setText("8888");
        // panel.futureIndexQuantityLabel.setText("222222");
        Util.testPanel(panel, 452, 21);
    }

    public boolean isActive() {
        return false;
    }

    public void setActive(boolean isActive) {
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
    }

    public void refresh(IndexInfo futureIndexInfo, IndexInfo futureUnderlyingInfo) {
        if (futureIndexInfo != null) {
            if (futureIndexInfo.fieldChange(StaticConst.FIELDID_NOMINAL)) {
                // handle clear screen empty String case
                if ("".equals(futureIndexInfo.getShowValue(StaticConst.FIELDID_NOMINAL))) {
                    futureIndexNominalLabel.clear();
                } else {
                    futureIndexNominalLabel.setNominalStrFormat((String) futureIndexInfo
                            .getShowValue(StaticConst.FIELDID_NOMINAL));
                    if (Parameters.isTestIndex) {
                        futureIndexNominalLabel.setNominalStrFormat("19,999");
                    }
                }
            }
            if (futureIndexInfo.fieldChange(StaticConst.FIELDID_CHANGE)) {
                // handle clear screen empty String case
                if ("".equals(futureIndexInfo.getShowValue(StaticConst.FIELDID_CHANGE))) {
                    futureIndexChangeLabel.setChangeStr(null);
                    futureIndexNominalLabel.setChange(null);
                } else {
                    futureIndexChangeLabel.setChangeStr((String) futureIndexInfo
                            .getShowValue(StaticConst.FIELDID_CHANGE));
                    futureIndexNominalLabel.setChange((Double) futureIndexInfo.getValue(StaticConst.FIELDID_CHANGE));
                    if (Parameters.isTestIndex) {
                        futureIndexChangeLabel.setChangeStr("+1,999");
                        futureIndexNominalLabel.setChange(1999.0);
                    }
                }
            }
            if (futureIndexInfo.fieldChange(StaticConst.FIELDID_PERCHANGE)) {
                // handle clear screen empty String case
                if ("".equals(futureIndexInfo.getShowValue(StaticConst.FIELDID_PERCHANGE))) {
                    futureIndexChangeLabel.setPerChangeStr(null);
                } else {
                    futureIndexChangeLabel.setPerChangeStr((String) futureIndexInfo
                            .getShowValue(StaticConst.FIELDID_PERCHANGE));
                    if (Parameters.isTestIndex) {
                        futureIndexChangeLabel.setPerChangeStr("+19.99%");
                    }
                }
            }
            if (futureIndexInfo.fieldChange(StaticConst.FIELDID_VOLUME)) {
                futureIndexQuantityLabel.setText((String) futureIndexInfo.getShowValue(StaticConst.FIELDID_VOLUME));
                if (Parameters.isTestIndex) {
                    futureIndexQuantityLabel.setText("199999");
                }
            }

            // Calculate Premium, change for T+1 Premium
            if (futureUnderlyingInfo != null) {
                // isT1Code);
                Double premium = FutureUtilities.calPrem(futureIndexInfo, futureUnderlyingInfo);
                if (premium != null) {
                    int prem = 0;
                    double tempPrem = premium.doubleValue();
                    if (Parameters.isTestIndex) {
                        tempPrem = 198.99;
                        // tempPrem = +998.99;
                    }
                    if (tempPrem > 0)
                        prem = (int) (tempPrem + 0.5);
                    else if (tempPrem < 0)
                        prem = (int) (tempPrem - 0.5);
                    if (prem > 0) {
                        if (ResManager.getLanguage() == ResManager.ENG) {
                            premLabel.setText("+" + Integer.toString(prem));
                        } else {
                            premLabel.setText(Integer.toString(prem));
                        }
                        premTextLabel.setText(highLevelStr);
                    } else if (prem < 0) {
                        if (ResManager.getLanguage() == ResManager.ENG) {
                            premLabel.setText(Integer.toString(prem));
                        } else {
                            premLabel.setText(Integer.toString(-prem));
                        }
                        premTextLabel.setText(lowLevelStr);
                    } else {
                        premLabel.setText(Integer.toString(prem));
                        premTextLabel.setText(midLevelStr);
                    }
                } else {
                    premLabel.setText(null);
                    premTextLabel.setText(null);
                }
                // }
            }
        }
    }

    public void setColor() {
        ResManager.getInstance();
        Color bgColor = ResManager.getColor("IndexBarScreen.BgColor");
        Color whiteColor = ResManager.getColor("IndexBarScreen.TextColor");
        Color comboBoxBgColor = ResManager.getColor("IndexBarScreen.ComboBoxBgColor");
        Color comboBoxFgColor = ResManager.getColor("IndexBarScreen.ComboBoxFgColor");
        Color comboBoxArrowColor = ResManager.getColor("IndexBarScreen.ComboBoxArrowColor");

        this.setBackground(bgColor);
        panel1.setBackground(bgColor);
        panel2.setBackground(bgColor);
        futureIndexChangeLabel.setColor();
        futureIndexNameLabel.setForeground(whiteColor);
        futureIndexNominalLabel.setColor();
        // futureIndexNominalLabel.setRedColor(ResManager.getColor(StaticConst.COLOR_UP_SHARP));
        // futureIndexNominalLabel.setGreenColor(ResManager.getColor(StaticConst.COLOR_DOWN_SHARP));
        premTextLabel.setForeground(whiteColor);
        premLabel.setForeground(whiteColor);
        futureIndexQuantityTextLabel.setForeground(whiteColor);
        futureIndexQuantityLabel.setForeground(whiteColor);
        quantityLabel.setForeground(whiteColor);
        futureIndexComboBox.setBackground(comboBoxBgColor);
        futureIndexComboBox.setForeground(comboBoxFgColor);
        futureIndexComboBox.setColor(comboBoxArrowColor, null);
    }

    public void setFont() {
        Font hsiFont = ResManager.getFont("IndexBarScreen.hsiTextFont");
        Font nominalFont = ResManager.getFont("IndexBarScreen.hsiNominalFont");
        Font textFont = ResManager.getFont("IndexBarfuturePanel.textFont");
        Font numFont = ResManager.getFont("IndexBarfuturePanel.numFont");
        Font changeFont = ResManager.getFont("IndexBarfuturePanel.changeFont");
        futureIndexNameLabel.setBaseFont(hsiFont);
        futureIndexNominalLabel.setBaseFont(nominalFont);
        premTextLabel.setBaseFont(textFont);
        futureIndexQuantityTextLabel.setBaseFont(textFont);
        quantityLabel.setBaseFont(textFont);
        futureIndexComboBox.setBaseFont(textFont);
        futureIndexChangeLabel.setBaseFont(changeFont);
        premLabel.setBaseFont(numFont);
        futureIndexQuantityLabel.setBaseFont(numFont);

    }

    String highLevelStr;
    String lowLevelStr;
    String midLevelStr;

    public void setText() {
        futureIndexQuantityTextLabel.setText(ResManager.getText("IndexBarScreen.futureTurnover"));
        quantityLabel.setText(ResManager.getText("IndexBarScreen.Unit"));
        highLevelStr = ResManager.getText("IndexBarScreen.PremiumHigh");
        lowLevelStr = ResManager.getText("IndexBarScreen.PremiumLow");
        midLevelStr = ResManager.getText("IndexBarScreen.PremiumMid");
    }

    public SteppedComboBox getFutureIndexComboBox() {
        return futureIndexComboBox;
    }

    public void setFutureIndexComboBox(SteppedComboBox futureIndexComboBox) {
        this.futureIndexComboBox = futureIndexComboBox;
    }

    public IQLabel getFutureIndexNameLabel() {
        return futureIndexNameLabel;
    }

    // public void setFutureIndexNameLabel(IQLabel futureIndexNameLabel) {
    // this.futureIndexNameLabel = futureIndexNameLabel;
    // }

}
