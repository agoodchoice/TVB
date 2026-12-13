package com.etnet.ui.singlequote.DTDCShare;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.HashMap;

import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.HandCursorMouseListener;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.RefreshableObj;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.FormatterFactory;
import com.etnet.ui.singlequote.ExNominalLabel;
import com.etnet.ui.translog.Util;

public class DTDCRightPanel extends IQPanel {
    Screen screen;

    private DTDCTabPanel tabPanel = null;
    private JPanel upperPanel = new JPanel();
    private JPanel buttomPanel = new JPanel();

    private IQLabel upperTitleLabel = new IQLabel();
    private IQLabel upperTitleCurrency = new IQLabel();
    private IQLabel upperTitleCode = new IQLabel();
    private JPanel upperNameLabelPanel = new JPanel();
    private JPanel upperValueLabelPanel = new JPanel();
    private IQLabel buttomTitleLabel = new IQLabel();
    private JPanel buttomNameLabelPanel = new JPanel();
    private JPanel buttomValueLabelPanel = new JPanel();

    // For Upper Panel
    private IQLabel upperLeft_NominalName = new IQLabel();
    private IQLabel upperLeft_ChgName = new IQLabel();
    private IQLabel upperLeft_PercentChgName = new IQLabel();
    private JSeparator nameSplitLine_01 = new JSeparator(SwingConstants.HORIZONTAL);

    private IQLabel upperLeft_OpenName = new IQLabel();
    private IQLabel upperLeft_HighName = new IQLabel();
    private IQLabel upperLeft_LowName = new IQLabel();
    private IQLabel upperLeft_CloseName = new IQLabel();
    private IQLabel upperLeft_PriceName = new IQLabel();
    private JSeparator nameSplitLine_02 = new JSeparator(SwingConstants.HORIZONTAL);

    private IQLabel upperLeft_VolumeName = new IQLabel();
    private IQLabel upperLeft_TurnoverName = new IQLabel();
    private IQLabel upperLeft_TransName = new IQLabel();
    private IQLabel upperLeft_LotssizeName = new IQLabel();
    private JSeparator nameSplitLine_03 = new JSeparator(SwingConstants.HORIZONTAL);

    private IQLabel upperLeft_PercentPremName = new IQLabel();

    private ExNominalLabel upperRight_NominalValue = new ExNominalLabel(false, true);
    private RefreshableObj CDayCloseRefreshObj;

    private IQLabel upperRight_ChgValue = new IQLabel();
    private IQLabel upperRight_PercentChgValue = new IQLabel();
    private JSeparator valueSplitLine_01 = new JSeparator(SwingConstants.HORIZONTAL);

    private IQLabel upperRight_OpenValue = new IQLabel();
    private IQLabel upperRight_HighValue = new IQLabel();
    private IQLabel upperRight_LowValue = new IQLabel();
    private IQLabel upperRight_CloseValue = new IQLabel();
    private IQLabel upperRight_PriceValue = new IQLabel();
    private JSeparator valueSplitLine_02 = new JSeparator(SwingConstants.HORIZONTAL);

    private IQLabel upperRight_VolumeValue = new IQLabel();
    private IQLabel upperRight_TurnoverValue = new IQLabel();
    private IQLabel upperRight_TransValue = new IQLabel();
    private IQLabel upperRight_LotssizeValue = new IQLabel();
    private JSeparator valueSplitLine_03 = new JSeparator(SwingConstants.HORIZONTAL);

    private IQLabel upperRight_PercentPremValue = new IQLabel();
    // End For Upper Panel

    // For Buttom Panel
    private IQLabel buttomLeft_TotalVolumeName = new IQLabel();
    private IQLabel buttomLeft_TotalTurnoverName = new IQLabel();

    private IQLabel buttomRight_TotalTurnoverValue = new IQLabel();
    private IQLabel buttomRight_TotalVolumeValue = new IQLabel();
    private IQPanel exchangeRatePanel = null;
    // End For Buttom Panel

    private double nominalDTDCValue = -1;
    private long DTDCTurnover = 0;
    private long DTDCVolume = 0;
    private Double high;
    private Double low;
    private Double high52Week;
    private Double low52Week;
    private RefreshableObj high52WeekObj;
    private RefreshableObj low52WeekObj;
    private Double RMBToHKDRate = null;

    protected boolean isDayCloseFieldReturn;

    public DTDCRightPanel(Screen screen, DTDCTabPanel tabPanel) {
        this.screen = screen;
        this.tabPanel = tabPanel;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    private void createGUI() {
        this.setNamesLabel();
        this.setValueLabel();

        double height = 384;

        double[][] wholePanelSize = { { TableLayout.FILL },
                { 20 / height, 266 / height, 20 / height, TableLayout.FILL } };
        TableLayout tableLayout = new TableLayout(wholePanelSize);
        this.setLayout(tableLayout);

        upperPanel = setUpperPanel();
        buttomPanel = setButtomPanel();

        this.add(upperTitleLabel, "0,0");
        this.add(upperPanel, "0,1");
        this.add(buttomTitleLabel, "0,2");
        this.add(buttomPanel, "0,3");

        CDayCloseRefreshObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                String[] flag;
                if (value != null && (flag = value.toString().split("\\|")).length == 2) {
                    isDayCloseFieldReturn = true;
                    if ("C".equalsIgnoreCase(flag[1])) {
                        upperLeft_NominalName.setText(ResManager.getText("SingleQuoteScreen.Closing"));
                    } else {
                        upperLeft_NominalName.setText(ResManager.getText("SingleQuoteScreen.nominalName"));
                    }
                }
            }
        };
    }

    private JPanel setUpperPanel() {
        JPanel result = new JPanel();
        double[] rowSize = new double[16];
        for (int i = 0; i < rowSize.length; i++) {
            if ((i == 3) || (i == 9) || (i == 14)) {
                rowSize[i] = 1;
                continue;
            } else if (i == (rowSize.length - 1)) {
                rowSize[i] = TableLayout.FILL;
                continue;
            } else {
                rowSize[i] = 1.0 / 13;
            }
        }
        double[][] size = { { 5, TableLayout.FILL }, rowSize };
        TableLayout tableLayout = new TableLayout(size);

        upperValueLabelPanel.setLayout(tableLayout);

        upperNameLabelPanel.setLayout(tableLayout);

        upperNameLabelPanel.add(upperLeft_NominalName, "1,0");
        upperNameLabelPanel.add(upperLeft_ChgName, "1,1");
        upperNameLabelPanel.add(upperLeft_PercentChgName, "1,2");
        upperNameLabelPanel.add(nameSplitLine_01, "0,3,1,3");
        upperNameLabelPanel.add(upperLeft_OpenName, "1,4");
        upperNameLabelPanel.add(upperLeft_HighName, "1,5");
        upperNameLabelPanel.add(upperLeft_LowName, "1,6");
        upperNameLabelPanel.add(upperLeft_CloseName, "1,7");
        upperNameLabelPanel.add(upperLeft_PriceName, "1,8");
        upperLeft_PriceName.setVerticalAlignment(SwingConstants.BOTTOM);
        upperLeft_PriceName.setHorizontalAlignment(SwingConstants.LEFT);

        upperNameLabelPanel.add(nameSplitLine_02, "0,9,1,9");
        upperNameLabelPanel.add(upperLeft_VolumeName, "1,10,1,10");
        upperNameLabelPanel.add(upperLeft_TurnoverName, "1,11,1,11");
        upperNameLabelPanel.add(upperLeft_TransName, "1,12,1,12");
        upperNameLabelPanel.add(upperLeft_LotssizeName, "1,13,1,13");
        upperNameLabelPanel.add(nameSplitLine_03, "0,14,1,14");
        upperNameLabelPanel.add(upperLeft_PercentPremName, "1,15,1,15");

        upperValueLabelPanel.add(upperRight_NominalValue, "1,0");
        upperValueLabelPanel.add(upperRight_ChgValue, "1,1");
        upperValueLabelPanel.add(upperRight_PercentChgValue, "1,2");
        upperValueLabelPanel.add(valueSplitLine_01, "0,3,1,3");
        upperValueLabelPanel.add(upperRight_OpenValue, "1,4");
        upperValueLabelPanel.add(upperRight_HighValue, "1,5");
        upperValueLabelPanel.add(upperRight_LowValue, "1,6");
        upperValueLabelPanel.add(upperRight_CloseValue, "1,7");
        upperValueLabelPanel.add(upperRight_PriceValue, "1,8");
        upperValueLabelPanel.add(valueSplitLine_02, "0,9,1,9");
        upperValueLabelPanel.add(upperRight_VolumeValue, "1,10");
        upperValueLabelPanel.add(upperRight_TurnoverValue, "1,11");
        upperValueLabelPanel.add(upperRight_TransValue, "1,12");
        upperValueLabelPanel.add(upperRight_LotssizeValue, "1,13");
        upperValueLabelPanel.add(valueSplitLine_03, "0,14,1,14");
        upperValueLabelPanel.add(upperRight_PercentPremValue, "1,15");

        double[][] layout = { { TableLayout.FILL, TableLayout.FILL }, { TableLayout.FILL } };
        TableLayout upperPanelLayout = new TableLayout(layout);
        result.setLayout(upperPanelLayout);
        result.add(upperNameLabelPanel, "0,0");
        result.add(upperValueLabelPanel, "1,0");
        return result;
    }

    private JPanel setButtomPanel() {
        JPanel result = new JPanel();

        double[] rowSize = new double[5];
        for (int i = 0; i < rowSize.length; i++) {
            if (i == (rowSize.length - 1)) {
                rowSize[i] = TableLayout.FILL;
                continue;
            } else {
                rowSize[i] = 1.0 / 5;
            }
        }
        double[][] size = { { 5, TableLayout.FILL }, rowSize };
        TableLayout tableLayout = new TableLayout(size);

        buttomNameLabelPanel.setLayout(tableLayout);
        buttomValueLabelPanel.setLayout(tableLayout);

        buttomNameLabelPanel.add(buttomLeft_TotalVolumeName, "1,0");
        buttomNameLabelPanel.add(buttomLeft_TotalTurnoverName, "1,1");

        buttomValueLabelPanel.add(buttomRight_TotalVolumeValue, "1,0");
        buttomValueLabelPanel.add(buttomRight_TotalTurnoverValue, "1,1");

        double[][] layout = { { TableLayout.FILL, TableLayout.FILL }, { TableLayout.FILL } };
        TableLayout upperPanelLayout = new TableLayout(layout);
        result.setLayout(upperPanelLayout);
        result.add(buttomNameLabelPanel, "0,0");
        result.add(buttomValueLabelPanel, "1,0");
        return result;
    }

    private void setNamesLabel() {
        upperTitleLabel = new IQLabel();
        upperTitleLabel.setFormatter(FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL));
        upperTitleLabel.setOpaque(false);
        upperTitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        upperTitleLabel.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                Object obj = e.getSource();
                ((IQLabel) obj).setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            public void mouseExited(MouseEvent e) {
                Object obj = e.getSource();
                ((IQLabel) obj).setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
            }

            public void mouseClicked(MouseEvent e) {
                // System.err.println("DTDC code=" + tabPanel.getDTDCCode());
                // System.err.println("DTDC code2=" + upperTitleCode.getText());
                // IQClient.getInstance()
                // .getIqController()
                // .userPressedMenuitem(IQClient.SINGLE_QUOTE_ID,
                // IQController.putCode(IQClient.SINGLE_QUOTE_ID, tabPanel.getDTDCCode()));
                if (upperTitleCode.getText().equals("")) {
                    return;
                }
                IQClient.getInstance().getIqController()
                        .userPressedMenuitem(IQClient.SINGLE_QUOTE_ID,
                                             IQController.putCode(IQClient.SINGLE_QUOTE_ID, upperTitleCode.getText()));

            }
        });

        upperTitleCurrency = new IQLabel() {
            public void refresh(String fieldID, Object value) {
                if (!isDayCloseFieldReturn) {
                    // this add in 7.8 version, discuss with stephen and andrew, they agree do this.
                    // this logic maybe not good , but if can make business good, because of it can fix flash , when nominal text be change.
                    // if this code is valid code, because of only currency field value can be get always in client(if not currency , it also come back "()").
                    upperLeft_NominalName.setText(ResManager.getText("SingleQuoteScreen.nominalName"));
                }
                String tempString = formatter.format(value);
                tempString = tempString.replace("(", "");
                tempString = tempString.replace(")", "");
                upperTitleCurrency.setText(tempString);
                setTitleLabel();
                setPriceValue();
                setTotalTurnoverValue();
                tabPanel.setDTDCCurrency(tempString);
            }
        };
        upperTitleCurrency.setFormatter(FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL));

        upperTitleCode = new IQLabel() {
            public void refresh(String fieldID, Object value) {
                String tempString = formatter.format(value);
                upperTitleCode.setText(tempString);
                setTitleLabel();
            }
        };
        upperTitleCode.setFormatter(FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL));

        buttomTitleLabel.setOpaque(false);
        buttomTitleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        upperLeft_PriceName.addPropertyChangeListener(new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                setPriceNameLabel();
            }
        });

    }

    private void setValueLabel() {

        high52WeekObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                high52Week = (value != null) ? ((Double) value) : null;
                judge52WeekHighLow(true);
            }
        };

        low52WeekObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                low52Week = (value != null) ? ((Double) value) : null;
                judge52WeekHighLow(false);
            }
        };
        upperRight_NominalValue = new ExNominalLabel(false) {
            @Override
            public void refresh(String fieldID, Object value, boolean isSnapshot) {
                super.refresh(fieldID, value, isSnapshot);
                nominalDTDCValue = ((Double) value).doubleValue();
                setPriceValue();
            }
        };
        if (Parameters.isNewColorStyle) {
            upperRight_NominalValue.setImageLabelStyle(Parameters.nominalChgColor);
            upperRight_NominalValue.setAppliedNewColorStyle(true);
        }

        upperRight_NominalValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL_NONCOMMA));

        upperRight_ChgValue = new IQLabel() {
            public void refresh(String fieldID, Object value) {
                upperRight_ChgValue.setText(formatter.format(value));
                upperRight_NominalValue.setChange((Double) value);
                if (Parameters.isNewColorStyle) {
                    this.setChange((Double) value, Parameters.nominalChgColor);
                    upperRight_PercentChgValue.setChange((Double) value, Parameters.nominalChgColor);
                }
            }
        };
        upperRight_ChgValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.PRICE_3_WITH_PN_SIGN));

        upperRight_PercentChgValue = new IQLabel() {
            public void refresh(String fieldID, Object value) {
                upperRight_PercentChgValue.setText(formatter.format(value));
            }
        };
        upperRight_PercentChgValue
                .setFormatter(FormatterFactory.getFormatter(FormatterFactory.PERCENT_3_WITH_PNP_SIGN));

        upperRight_OpenValue = new IQLabel() {
            public void refresh(String fieldID, Object value) {
                upperRight_OpenValue.setText(formatter.format(value));
            }
        };
        upperRight_OpenValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL));

        upperRight_HighValue = new IQLabel() {
            public void refresh(String fieldID, Object value) {
                high = (value != null) ? ((Double) value) : null;
                judge52WeekHighLow(true);
                upperRight_HighValue.setText(formatter.format(value));
            }
        };
        upperRight_HighValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL));

        upperRight_LowValue = new IQLabel() {
            public void refresh(String fieldID, Object value) {
                low = (value != null) ? ((Double) value) : null;
                judge52WeekHighLow(false);
                upperRight_LowValue.setText(formatter.format(value));
            }
        };
        upperRight_LowValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL));

        upperRight_CloseValue = new IQLabel() {
            public void refresh(String fieldID, Object value) {
                upperRight_CloseValue.setText(formatter.format(value));
            }
        };
        upperRight_CloseValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL));

        upperRight_VolumeValue = new IQLabel() {
            public void refresh(String fieldID, Object value) {
                DTDCVolume = ((Long) value).longValue();
                upperRight_VolumeValue.setText(formatter.format(value));
                setTotalVolumeValue();
            }
        };
        upperRight_VolumeValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT));

        upperRight_TurnoverValue = new IQLabel() {
            public void refresh(String fieldID, Object value) {
                upperRight_TurnoverValue.setText(formatter.format(value));
                DTDCTurnover = ((Long) value).longValue();
                setTotalTurnoverValue();
            }
        };
        upperRight_TurnoverValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT));

        upperRight_TransValue = new IQLabel() {
            public void refresh(String fieldID, Object value) {
                upperRight_TransValue.setText(formatter.format(value));
            }
        };
        upperRight_TransValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL));

        upperRight_LotssizeValue = new IQLabel() {
            public void refresh(String fieldID, Object value) {
                upperRight_LotssizeValue.setText(formatter.format(value));
            }
        };
        upperRight_LotssizeValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL));

        upperRight_PriceValue.setFormatter(FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL_NONCOMMA));

        exchangeRatePanel = new RmbPanel();
    }

    public class RmbPanel extends IQPanel {

        private final String RMB_CODE = "RMB";
        private final String RMB_FIELD_ID = ResManager.getFieldID("Rate");

        // String RMBcode = "1";
        // String FID = "1";

        private IQLabel lbTemp = new IQLabel();

        public void clearData() {
        }

        public void regFieldsToScreen(boolean bSubmit) {
            // public void regFieldsToScreen(boolean bSubmit, Screen screen) {
            clearData();
            fieldToComponentMap = new HashMap<String, Refreshable>();
            fieldToComponentMap.put(RMB_FIELD_ID, lbTemp);
            fieldVector.clear();
            fieldVector.addAll(fieldToComponentMap.keySet());
            screen.regFields(RMB_CODE, getFieldIDs(), this, bSubmit);
        }

        public void unRegFieldsToScreen(boolean bSubmit) {
            screen.unRegFields(RMB_CODE, getFieldIDs(), this, bSubmit);
        }

        public void refresh(String fieldID, Object value, boolean isSnapshot) {

            if (value instanceof String) {
                String txt = (String) value;

                RMBToHKDRate = Util.parseRate_Chris(txt); // 1.2
                // System.err.println("RMBToHKDRate=" + RMBToHKDRate);
                setTotalTurnoverValue();
                setPriceValue();

                ImageIcon infoIcon = ResManager.getIcon(StaticConst.ICON_INFO);
                upperLeft_PriceName.setIcon(infoIcon);
                upperLeft_PriceName.setIconTextGap(3);
                upperLeft_PriceName.setHorizontalTextPosition(SwingConstants.LEFT);
                upperLeft_PriceName.addMouseListener(new HandCursorMouseListener());
                upperLeft_PriceName.setToolTipText(ResManager.getText("SectorScreen.HKD2RMBRatio") + " "
                        + FormatterFactory.getFormatter(FormatterFactory.PRICE_4_DECIMAL).format((1 / RMBToHKDRate)));

            }
        }
    };

    public void setColor() {
        Color BackgroundColor = ResManager.getColor("DTDC_Color");
        Color titleTextColor = ResManager.getColor("DTDC_TitleText");
        Color captionBGColor = ResManager.getColor("CaptionBGColor");
        Color valueBGColor = ResManager.getColor("ValueBGColor");
        Color textColor = ResManager.getColor("ColNameColor");
        Color gridLineColor = ResManager.getColor("GridLineColor");

        this.setBackground(BackgroundColor);
        upperTitleLabel.setBackground(BackgroundColor);
        upperTitleLabel.setForeground(titleTextColor);
        buttomTitleLabel.setBackground(BackgroundColor);
        buttomTitleLabel.setForeground(titleTextColor);

        upperNameLabelPanel.setBackground(captionBGColor);
        buttomNameLabelPanel.setBackground(captionBGColor);
        buttomValueLabelPanel.setBackground(valueBGColor);
        upperValueLabelPanel.setBackground(valueBGColor);
        nameSplitLine_01.setBackground(gridLineColor);
        nameSplitLine_02.setBackground(gridLineColor);
        nameSplitLine_03.setBackground(gridLineColor);
        valueSplitLine_01.setBackground(gridLineColor);
        valueSplitLine_02.setBackground(gridLineColor);
        valueSplitLine_03.setBackground(gridLineColor);

        upperLeft_NominalName.setForeground(textColor);
        upperLeft_ChgName.setForeground(textColor);
        upperLeft_PercentChgName.setForeground(textColor);
        upperLeft_OpenName.setForeground(textColor);
        upperLeft_HighName.setForeground(textColor);
        upperLeft_LowName.setForeground(textColor);
        upperLeft_CloseName.setForeground(textColor);
        upperLeft_PriceName.setForeground(textColor);
        upperLeft_VolumeName.setForeground(textColor);
        upperLeft_TurnoverName.setForeground(textColor);
        upperLeft_TransName.setForeground(textColor);
        upperLeft_LotssizeName.setForeground(textColor);
        upperLeft_PercentPremName.setForeground(textColor);

        buttomLeft_TotalVolumeName.setForeground(textColor);
        buttomLeft_TotalTurnoverName.setForeground(textColor);

        upperRight_NominalValue.setColor();
        upperRight_ChgValue.setForeground(textColor);
        upperRight_PercentChgValue.setForeground(textColor);
        if (Parameters.isNewColorStyle) {
            upperRight_ChgValue.setColor();
            upperRight_PercentChgValue.setColor();
        }
        upperRight_OpenValue.setForeground(textColor);
        upperRight_HighValue.setForeground(textColor);
        upperRight_LowValue.setForeground(textColor);
        upperRight_CloseValue.setForeground(textColor);
        upperRight_PriceValue.setForeground(textColor);
        upperRight_VolumeValue.setForeground(textColor);
        upperRight_TurnoverValue.setForeground(textColor);
        upperRight_TransValue.setForeground(textColor);
        upperRight_LotssizeValue.setForeground(textColor);
        upperRight_PercentPremValue.setForeground(textColor);
        buttomRight_TotalTurnoverValue.setForeground(textColor);
        buttomRight_TotalVolumeValue.setForeground(textColor);

    }

    public void setText() {
        buttomTitleLabel.setText(ResManager.getText("SingleQutoeScreen.DTDCButtomTitleLabel"));
        upperLeft_NominalName.setText(ResManager.getText("SingleQuoteScreen.DTDCNominalName"));
        upperLeft_ChgName.setText(ResManager.getText("SingleQuoteScreen.DTDCChangeName"));
        upperLeft_PercentChgName.setText(ResManager.getText("SingleQuoteScreen.DTDCPercentChangeName"));
        upperLeft_OpenName.setText(ResManager.getText("SingleQuoteScreen.DTDCOpenName"));
        upperLeft_HighName.setText(ResManager.getText("SingleQuoteScreen.DTDCHighName"));
        upperLeft_LowName.setText(ResManager.getText("SingleQuoteScreen.DTDCLowName"));
        upperLeft_CloseName.setText(ResManager.getText("SingleQuoteScreen.DTDCCloseName"));
        upperLeft_PriceName.setText(ResManager.getText("SingleQutoeScreen.DTDCPriceName"));
        upperLeft_VolumeName.setText(ResManager.getText("SingleQutoeScreen.DTDCVolumeName"));
        upperLeft_TurnoverName.setText(ResManager.getText("SingleQutoeScreen.DTDCTurnoverName"));
        upperLeft_TransName.setText(ResManager.getText("SingleQutoeScreen.DTDCTransactionName"));
        upperLeft_LotssizeName.setText(ResManager.getText("SingleQutoeScreen.DTDClotsizeName"));
        upperLeft_PercentPremName.setText(ResManager.getText("SingleQutoeScreen.DTDCPercentPremName"));

        buttomLeft_TotalVolumeName.setText(ResManager.getText("SingleQuoteScreen.DTDCTotalVolumeName"));
        buttomLeft_TotalTurnoverName.setText(ResManager.getText("SingleQuoteScreen.DTDCTotalTurnoverName"));

        upperRight_NominalValue.setText("");
        upperRight_ChgValue.setText("");
        upperRight_PercentChgValue.setText("");
        upperRight_OpenValue.setText("");
        upperRight_HighValue.setText("");
        upperRight_LowValue.setText("");
        upperRight_CloseValue.setText("");
        upperRight_VolumeValue.setText("");
        upperRight_TurnoverValue.setText("");
        upperRight_TransValue.setText("");
        upperRight_LotssizeValue.setText("");
        buttomRight_TotalTurnoverValue.setText("");
        buttomRight_TotalVolumeValue.setText("");

        if (tabPanel != null) {
            setPriceNameLabel();
        }
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("FieldNameFont");
        Font valueFont = ResManager.getFont("FieldValueFont");
        Font TitleFont = ResManager.getFont("FieldTitleFont");

        upperTitleLabel.setBaseFont(TitleFont);
        buttomTitleLabel.setBaseFont(TitleFont);
        upperLeft_NominalName.setBaseFont(nameFont);
        upperLeft_ChgName.setBaseFont(nameFont);
        upperLeft_PercentChgName.setBaseFont(nameFont);
        upperLeft_OpenName.setBaseFont(nameFont);
        upperLeft_HighName.setBaseFont(nameFont);
        upperLeft_LowName.setBaseFont(nameFont);
        upperLeft_CloseName.setBaseFont(nameFont);
        upperLeft_PriceName.setBaseFont(nameFont);
        upperLeft_VolumeName.setBaseFont(nameFont);
        upperLeft_TurnoverName.setBaseFont(nameFont);
        upperLeft_TransName.setBaseFont(nameFont);
        upperLeft_LotssizeName.setBaseFont(nameFont);
        upperLeft_PercentPremName.setBaseFont(nameFont);
        buttomLeft_TotalVolumeName.setBaseFont(nameFont);
        buttomLeft_TotalTurnoverName.setBaseFont(nameFont);

        buttomRight_TotalVolumeValue.setBaseFont(valueFont);
        buttomRight_TotalTurnoverValue.setBaseFont(valueFont);
        upperRight_PercentPremValue.setBaseFont(valueFont);
        upperRight_LotssizeValue.setBaseFont(valueFont);
        upperRight_TransValue.setBaseFont(valueFont);
        upperRight_TurnoverValue.setBaseFont(valueFont);
        upperRight_VolumeValue.setBaseFont(valueFont);
        upperRight_PriceValue.setBaseFont(valueFont);
        upperRight_CloseValue.setBaseFont(valueFont);
        upperRight_LowValue.setBaseFont(valueFont);
        upperRight_HighValue.setBaseFont(valueFont);
        upperRight_OpenValue.setBaseFont(valueFont);
        upperRight_NominalValue.setBaseFont(valueFont);

        upperRight_ChgValue.setBaseFont(valueFont);
        upperRight_PercentChgValue.setBaseFont(valueFont);

    }

    public void regFieldsToScreen(boolean bSubmit, Screen screen) {
        screen.regFields(this.tabPanel.getDTDCCode(), this.getFieldIDs(), this, bSubmit);
        this.screen = screen;

        exchangeRatePanel.setScreen(screen);
        exchangeRatePanel.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        screen.unRegFields(this.tabPanel.getDTDCCode(), this.getFieldIDs(), this, bSubmit);
        clearData();

        exchangeRatePanel.unRegFieldsToScreen(bSubmit);
    }

    public void active() {
        regFieldsToScreen(true, this.screen);
        setText();
    }

    public void inactive() {
        unRegFieldsToScreen(true);

    }

    public void reconnect() {
        this.inactive();
        this.active();
    }

    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }
        fieldToComponentMap.put(ResManager.getFieldID("code"), upperTitleCode);
        fieldToComponentMap.put(ResManager.getFieldID("currency"), upperTitleCurrency);
        fieldToComponentMap.put(ResManager.getFieldID("nominal"), upperRight_NominalValue);
        fieldToComponentMap.put(ResManager.getFieldID("change"), upperRight_ChgValue);
        fieldToComponentMap.put(ResManager.getFieldID("perChange"), upperRight_PercentChgValue);
        fieldToComponentMap.put(ResManager.getFieldID("open"), upperRight_OpenValue);
        fieldToComponentMap.put(ResManager.getFieldID("high"), upperRight_HighValue);
        fieldToComponentMap.put(ResManager.getFieldID("low"), upperRight_LowValue);
        fieldToComponentMap.put(ResManager.getFieldID("close"), upperRight_CloseValue);

        fieldToComponentMap.put(ResManager.getFieldID("volume"), upperRight_VolumeValue);
        fieldToComponentMap.put(ResManager.getFieldID("turnover"), upperRight_TurnoverValue);
        fieldToComponentMap.put(ResManager.getFieldID("noOfTransaction"), upperRight_TransValue);
        fieldToComponentMap.put(ResManager.getFieldID("boardLot"), upperRight_LotssizeValue);
        fieldToComponentMap.put(ResManager.getFieldID("52WkHigh"), high52WeekObj);
        fieldToComponentMap.put(ResManager.getFieldID("52WkLow"), low52WeekObj);
        fieldToComponentMap.put(ResManager.getFieldID("D_DayClose"), this.CDayCloseRefreshObj);
        fieldVector.addAll(fieldToComponentMap.keySet());
    }

    private void setTitleLabel() {
        String tempString1 = upperTitleCode.getText();
        String tempString2 = upperTitleCurrency.getText();
        String result = "";
        if (tempString2.trim().equals("")) {
            result = tempString1;
        } else {
            result = tempString1 + " (" + tempString2 + ")";
        }
        upperTitleLabel.setText(result);

    }

    public void setTotalTurnoverValue() {
        String dtdcCurrency = upperTitleCurrency.getText();
        String mainCurrency = tabPanel.getMainCurrency();
        // double RMBToHKDRate = tabPanel.getRMBToHKDRate();

        double result = 0;
        buttomRight_TotalTurnoverValue.setText("");

        if (RMBToHKDRate == null) {
            return;
        }
        if (tabPanel == null) {
            return;
        }

        if (dtdcCurrency.equals("CNY")) {
            result += DTDCTurnover * RMBToHKDRate;
        } else {
            result += DTDCTurnover;
        }

        if (mainCurrency.equals("CNY")) {
            result += tabPanel.getMainTurnover() * RMBToHKDRate;
        } else {
            result += tabPanel.getMainTurnover();
        }

        buttomRight_TotalTurnoverValue.setText(FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT)
                .format(result));
    }

    public void setTotalVolumeValue() {
        if (tabPanel == null)
            return;
        long result = DTDCVolume + tabPanel.getMainVolume();
        buttomRight_TotalVolumeValue.setText(FormatterFactory.getFormatter(FormatterFactory.LONG_WITH_UNIT)
                .format(result));
    }

    public void setPriceValue() {
        String nominalValue = upperRight_NominalValue.getText();
        String dtdcCurrency = upperTitleCurrency.getText();
        String mainCurrency = tabPanel.getMainCurrency();
        // double RMBToHKDRate = tabPanel.getRMBToHKDRate();

        upperRight_PriceValue.setText("");
        if (nominalDTDCValue == -1)
            return;

        if (RMBToHKDRate == null) {
            return;
        }

        Double priceValue = null;
        if (dtdcCurrency.equals(mainCurrency)) {
            priceValue = new Double(nominalDTDCValue);
        } else if (dtdcCurrency.equals("CNY")) {
            priceValue = new Double(nominalDTDCValue * RMBToHKDRate);
        } else if (dtdcCurrency.equals("HKD")) {
            priceValue = new Double(nominalDTDCValue / RMBToHKDRate);
        }
        String tempString = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_DECIMAL_NONCOMMA).format(priceValue);
        upperRight_PriceValue.setText(tempString);
        setPremValue();
    }

    public void setPremValue() {
        String priceString = upperRight_PriceValue.getText();

        upperRight_PercentPremValue.setText("");
        if (tabPanel == null)
            return;
        double nominalFromMain = tabPanel.getMainNomainal();
        if (nominalFromMain == -1)
            return;
        if ((priceString == null) || (priceString.trim().equals(""))) {
            return;
        }
        Double priceValue = new Double(priceString);
        Double resultValue = new Double(((priceValue - nominalFromMain) / nominalFromMain) * 100);
        String result = FormatterFactory.getFormatter(FormatterFactory.PRICE_3_WITH_PN_SIGN).format(resultValue);
        upperRight_PercentPremValue.setText(result);
    }

    public void setPriceNameLabel() {
        if (tabPanel == null) {
            return;
        }
        String mainStockCurrency = tabPanel.getMainCurrency();
        String tempString = ResManager.getText("SingleQutoeScreen.DTDCPriceName");
        tempString = tempString + " ";

        Font priceCurrencyFont = ResManager.getFont("FieldPriceCurrencyFont");
        boolean fontIsBond = priceCurrencyFont.isBold();
        int fontSize = ((int) ((priceCurrencyFont.getSize()) * TableLayout.ratio));
        String fontName = priceCurrencyFont.getName();
        String b1 = "<b>";
        String b2 = "</b>";
        if (!fontIsBond) {
            b1 = b2 = "";
        }
        if ((mainStockCurrency.equals("CNY")) || (mainStockCurrency.equals("HKD"))) {
            String tempString2 = "<html>" + tempString + b1 + "<font style='font-size:" + fontSize + "px; font-family:"
                    + fontName + ";'>" + mainStockCurrency + "</font>" + b2 + "</html>";
            upperLeft_PriceName.setText(tempString2);
        } else {
            upperLeft_PriceName.setText(tempString);
        }

    }

    @Override
    public void clearData() {
        // XXX Auto-generated method stub
        upperTitleLabel.setText("");
        upperRight_NominalValue.clearData();
        upperRight_ChgValue.setText("");
        upperRight_PercentChgValue.setText("");
        upperRight_OpenValue.setText("");
        upperRight_HighValue.setText("");
        upperRight_LowValue.setText("");
        upperRight_CloseValue.setText("");
        upperRight_PriceValue.setText("");
        upperRight_VolumeValue.setText("0");
        upperRight_TurnoverValue.setText("0");
        upperRight_TransValue.setText("0");
        upperRight_LotssizeValue.setText("");
        upperRight_PercentPremValue.setText("");
        buttomRight_TotalTurnoverValue.setText("");
        buttomRight_TotalVolumeValue.setText("");
        nominalDTDCValue = -1;
        DTDCTurnover = 0;
        DTDCVolume = 0;
        upperLeft_PriceName.setText(ResManager.getText("SingleQutoeScreen.DTDCPriceName"));
        upperTitleCurrency.setText("");
        upperTitleCode.setText("");
        upperTitleLabel.setText("");
        high52Week = null;
        low52Week = null;
        high = null;
        low = null;

        upperRight_HighValue.setForeground(ResManager.getColor("ColNameColor"));
        upperRight_LowValue.setForeground(ResManager.getColor("ColNameColor"));
        isDayCloseFieldReturn = false;
    }

    private void judge52WeekHighLow(boolean isJudgeHigh) {
        if (isJudgeHigh && (high != null) && (high52Week != null) && (high > high52Week)) {
            upperRight_HighValue.setForeground(ResManager.getColor(StaticConst.COLOR_UP));
        } else if ((low != null) && (low52Week != null) && (low < low52Week)) {
            upperRight_LowValue.setForeground(ResManager.getColor(StaticConst.COLOR_DOWN));
        }
    }
}
