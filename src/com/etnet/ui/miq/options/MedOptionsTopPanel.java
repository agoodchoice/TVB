package com.etnet.ui.miq.options;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Vector;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.SwingConstants;

import com.etnet.client.IQClient;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.futures.options.bean.OptionsDataAccess;
import com.etnet.ui.translog.Util;

import info.clearthought.layout.TableLayout;

public class MedOptionsTopPanel extends InnerPanel {

    IQComboBox indexComboBox = new IQComboBox();
    IQLabel contractMonthLabel = new IQLabel();
    IQComboBox monthComboBox = new IQComboBox();
    // IQLabel linkLabel = new IQLabel();
    IQLabel differentTablesTextLabel = new IQLabel();
    IQComboBox differentTablesComboBox = new IQComboBox();
    // IQButton stockPriceBtn = new IQButton();
    // IQButton futuresPriceBtn = new IQButton();
    int comboxIndex = 0;
    int monthIndex = 0;

    MedOptionsScreen screen;

    public void getFocus(int type) {
        if (type == 1) {
            indexComboBox.requestFocusInWindow();
        } else if (type == 2) {
            differentTablesComboBox.requestFocusInWindow();
        } else if (type == 3) {
            monthComboBox.requestFocusInWindow();
        }
    }

    public MedOptionsTopPanel(MedOptionsScreen screen) {
        this.screen = screen;
        createGUI();
        this.setFont();
        this.setColor();
        this.setText();
    }

    public void createGUI() {
        double height = 20;
        double width = 580;
        double[][] size = {
                { 5 / width, 230 / width, 60 / width, 100 / width, 55 / width, 80 / width, 2 / width, 44 / width, 2,
                        54 / width, TableLayout.FILL }, { 1, TableLayout.FILL, 1 } };
        this.setLayout(new TableLayout(size));

        this.add(indexComboBox, "1,1");

        this.add(differentTablesTextLabel, "2,1");
        this.add(differentTablesComboBox, "3,1");
        this.add(contractMonthLabel, "4,1");
        this.add(monthComboBox, "5,1");
        // this.add(stockPriceBtn, "7, 1");
        // this.add(futuresPriceBtn, "9, 1");

        contractMonthLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        // linkLabel.setHorizontalAlignment(SwingConstants.CENTER);
        differentTablesTextLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        indexComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    int index = indexComboBox.getSelectedIndex();
                    optionCode = indexAndStockCodeList.get(index);
                    comboxIndex = index;
                    // String underlyingCode = Util.getOptionUnderlying(optionCode);
                    // if (underlyingCode == null || underlyingCode.length() < 1) {
                    // if (differentTablesComboBox.getItemCount() == 6) {
                    // differentTablesComboBox.addItem(ResManager.getText("OptionsScreen.differentName7"));
                    // }
                    // } else if (com.etnet.ui.formatter.Util.isNumeric(underlyingCode)) {
                    // if (differentTablesComboBox.getItemCount() == 7) {
                    // differentTablesComboBox.removeItemAt(6);
                    // }
                    // } else {
                    // if (differentTablesComboBox.getItemCount() == 6) {
                    // differentTablesComboBox.addItem(ResManager.getText("OptionsScreen.differentName7"));
                    // }
                    // }

                    // differentTablesComboBox.getItemCount()
                    screen.changeOptionCode();
                }
            }
        });
        monthComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    int index = monthComboBox.getSelectedIndex();
                    monthCode = monthList.get(index);
                    monthIndex = index;
                    screen.changeMonth();
                }
            }
        });

        differentTablesComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    int index = differentTablesComboBox.getSelectedIndex();
                    modeCode = index;
                    screen.changeMode();
                }
            }
        });

        // stockPriceBtn.setFocusable(false);
        // stockPriceBtn.setMargin(new Insets(0, 0, 0, 0));
        // stockPriceBtn.addActionListener(new ActionListener() {
        //
        // public void actionPerformed(ActionEvent e) {
        // IQClient.getInstance().getIqController().userPressedMenuitem(IQClient.MED_SINGLE_QUOTE_ID);
        // }
        //
        // });
        // futuresPriceBtn.setFocusable(false);
        // futuresPriceBtn.setMargin(new Insets(0, 0, 0, 0));
        // futuresPriceBtn.addActionListener(new ActionListener() {
        //
        // public void actionPerformed(ActionEvent e) {
        // IQClient.getInstance().getIqController().userPressedMenuitem(IQClient.MED_FUTURE_ID);
        // }
        //
        // });
    }

    private boolean dataInitDone = false;
    List<String> indexAndStockCodeList = new Vector<String>();
    Vector<String> indexAndStockNameList = new Vector<String>();
    DefaultComboBoxModel indexAndStockModel;
    String optionCode = "";
    DefaultComboBoxModel difTablesModel;
    private int modeCode = OptionsDataAccess.STANDARDMODE;

    public void dataInit() {
        if (!dataInitDone) {

            // Added by Rocky;
            boolean indexRight = IQClient.getInstance().getAccessRightController().hasIndexOptionRight();
            boolean stockRight = IQClient.getInstance().getAccessRightController().hasStockOptionRight();
            String screenID = DataLoadScreen.OptionsQuote_ScreenList;
            Util.makeScreenList4Option(indexAndStockNameList, indexAndStockCodeList, screenID, indexRight, stockRight,
                                       null);

            indexAndStockModel = new DefaultComboBoxModel(indexAndStockNameList);
            // SwingUtilities.invokeLater(new Runnable() {
            // public void run() {
            indexComboBox.setModel(indexAndStockModel);
            if (indexAndStockCodeList.size() > 0 && indexAndStockCodeList.contains("HSI")) {
                for (int i = 0; i < indexAndStockCodeList.size(); i++) {
                    if (indexAndStockCodeList.get(i).equals("HSI")) {
                        indexComboBox.setSelectedIndex(i);
                        this.optionCode = indexAndStockCodeList.get(i);
                        break;
                    }
                }
            } else if (indexComboBox.getItemCount() > 0) {
                indexComboBox.setSelectedIndex(0);
            }
            // }
            // });
            dataInitDone = true;
        }
        // }
        // });
        // t.start();
        // }
    }

    List<String> monthList;
    DefaultComboBoxModel dateModel;
    String monthCode;

    public void setMonthList(List<String> monthLists) {
        if (monthLists != null && monthLists.size() > 0) {
            this.monthList = monthLists;
            Vector<String> monthNameList = new Vector<String>();
            for (int i = 0; i < monthLists.size(); i++) {
                String str = monthLists.get(i);
                str = Util.getMonthAbb(str) + " " + str.subSequence(0, 4);
                monthNameList.add(str);
            }
            monthCode = monthLists.get(0);
            dateModel = new DefaultComboBoxModel(monthNameList);
//            SwingUtilities.invokeLater(new Runnable() {
//                public void run() {
                    monthComboBox.setModel(dateModel);
                    if (monthList.size() > monthIndex) {
                        monthComboBox.setSelectedIndex(monthIndex);
                    }
//                }
//            });
        } else {
            monthCode = null;
        }
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
        }
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        ;
    }

    public static void main(String[] args) {
        Util.testPanel(new MedOptionsTopPanel(null), 890, 38);
    }

    public String getMonthCode() {
        return monthCode;
    }

    public void setMonthCode(String monthCode) {
        this.monthCode = monthCode;
    }

    public int getModeCode() {
        return modeCode;
    }

    public void setModeCode(int modeCode) {
        this.modeCode = modeCode;
    }

    public String getOptionCode() {
        return optionCode;
    }

    public void setOptionCode(String optionCode) {
        this.optionCode = optionCode;
    }

    Color whiteColor;

    public void setColor() {
        Color bgColor = ResManager.getColor("FuturesScreen.Title_Bar_BG");

        Color topLaberColor = ResManager.getColor("FururesScreen.topLaberColor");

        whiteColor = ResManager.getColor("OptionsScreen.TextColor");
        this.setBackground(bgColor);

        Color comboxColor = ResManager.getColor("FururesScreen.ComboxColor");
        // indexComboBox.setForeground(whiteColor);
        // monthComboBox.setForeground(whiteColor);
        // differentTablesComboBox.setForeground(whiteColor);
        // indexComboBox.setBackground(comboxColor);
        // differentTablesComboBox.setBackground(comboxColor);
        // monthComboBox.setBackground(comboxColor);

        contractMonthLabel.setForeground(topLaberColor);
        // linkLabel.setForeground(topLaberColor);
        differentTablesTextLabel.setForeground(topLaberColor);
    }

    private void disableFocusBackground(JComboBox combo, Color bccolor, Color forcolor) {
        if (combo == null) {
            return;
        }

        java.awt.Component comp = combo.getEditor().getEditorComponent();

        if (comp instanceof javax.swing.JTextField) {
            javax.swing.JTextField field = (javax.swing.JTextField) comp;
            field.setEditable(false);
            field.setBackground(bccolor);
            field.setForeground(forcolor);
            field.setSelectionColor(bccolor);
            combo.setEditable(true);
        }
    }

    public void setFont() {
        Font wordFont = ResManager.getFont("MiqOptionsScreen.ComboBoxOptFont");
        Font smallWordFont = ResManager.getFont("MiqOptionsScreen.tipLabelFont");
        contractMonthLabel.setBaseFont(smallWordFont);
        // linkLabel.setBaseFont(wordFont);
        indexComboBox.setBaseFont(wordFont);
        monthComboBox.setBaseFont(wordFont);
        differentTablesTextLabel.setBaseFont(smallWordFont);
        differentTablesComboBox.setBaseFont(wordFont);
    }

    public void setText() {
        contractMonthLabel.setText(ResManager.getText("FuturesScreen.contractMonth"));
        differentTablesTextLabel.setText(ResManager.getText("OptionsScreen.differentTables"));
        // linkLabel.setText("<html><u>" + ResManager.getText("FuturesScreen.title") + "</u>");
        Vector<String> difTablesNames = new Vector<String>();
        difTablesNames.add(ResManager.getText("OptionsScreen.differentName1"));
        difTablesNames.add(ResManager.getText("OptionsScreen.differentName2"));
        difTablesNames.add(ResManager.getText("OptionsScreen.differentName3"));
        difTablesNames.add(ResManager.getText("OptionsScreen.differentName4"));
        difTablesNames.add(ResManager.getText("OptionsScreen.differentName5"));
        difTablesNames.add(ResManager.getText("OptionsScreen.differentName6"));
        // difTablesNames.add(ResManager.getText("OptionsScreen.differentName7"));
        difTablesModel = new DefaultComboBoxModel(difTablesNames);
        // SwingUtilities.invokeLater(new Runnable() {
        // public void run() {
        differentTablesComboBox.setModel(difTablesModel);
        if (differentTablesComboBox.getItemCount() > modeCode) {
            differentTablesComboBox.setSelectedIndex(modeCode);
        }
        // }
        // });

        // List<String> stockOptionList = Util.getOptionList();
        // indexAndStockCodeList = new Vector<String>();
        // indexAndStockNameList = new Vector<String>();
        // List<String> stocklist = new ArrayList<String>();
        // List<String> indexlist = new ArrayList<String>();
        // List<String> blankList = new ArrayList<String>();
        // if (stockOptionList != null) {
        // for (String str : stockOptionList) {
        // String underlyingCode = Util.getOptionUnderlying(str);
        // if (underlyingCode == null || underlyingCode.length() < 1) {
        // blankList.add(str);
        // } else if (com.etnet.ui.formatter.Util.isNumeric(underlyingCode)) {
        // String stockName = Util.getSecName(underlyingCode);
        // stocklist.add(com.etnet.ui.formatter.Util.formatDecimal((Double.parseDouble(underlyingCode)),
        // "00000")
        // + " " + str + " " + FuturesQuotationDataAccess.SEPARTOR + " " + stockName + ";" + str);
        // } else {
        // String indexName = FuturesQuotationDataAccess.getIndexNameByCode(str);
        // if (!indexName.equals("")) {
        // indexlist.add(str + ";" + str + " " + FuturesQuotationDataAccess.SEPARTOR + " " + indexName);
        // } else {
        // indexlist.add(str + ";");
        // }
        // }
        // }
        // if (IQClient.getInstance().getAccessRightController().hasIndexOptionRight()) {
        // for (String str : blankList) {
        // if (str.equals("GLD")) {
        // if (ResManager.getLanguage() == 0) {
        // indexAndStockNameList.add(str + " " + FuturesQuotationDataAccess.SEPARTOR + " "
        // + FuturesQuotationDataAccess.getIndexNameByCode("GLD") + " "
        // + ResManager.getText("OptionsScreen.optionName"));
        // } else {
        // indexAndStockNameList.add(str + " " + FuturesQuotationDataAccess.SEPARTOR + " "
        // + FuturesQuotationDataAccess.getIndexNameByCode("GLD")
        // + ResManager.getText("OptionsScreen.optionName"));
        // }
        // indexAndStockCodeList.add(str);
        // }
        // }
        // for (String index : indexlist) {
        // String[] indexInfo = index.split(";", 2);
        // if (ResManager.getLanguage() == 0) {
        // indexAndStockNameList.add(indexInfo[1] + " " + ResManager.getText("OptionsScreen.optionName"));
        // } else {
        // indexAndStockNameList.add(indexInfo[1] + ResManager.getText("OptionsScreen.optionName"));
        // }
        // indexAndStockCodeList.add(indexInfo[0]);
        // }
        // }
        // if (IQClient.getInstance().getAccessRightController().hasStockOptionRight()) {
        // Collections.sort(stocklist);
        // for (String stock : stocklist) {
        // String[] stockInfo = stock.split(";", 2);
        // if (ResManager.getLanguage() == 0) {
        // indexAndStockNameList.add(stockInfo[0] + " " + ResManager.getText("OptionsScreen.optionName"));
        // } else {
        // indexAndStockNameList.add(stockInfo[0] + ResManager.getText("OptionsScreen.optionName"));
        // }
        // indexAndStockCodeList.add(stockInfo[1]);
        // }
        // }

        // Added by Rocky;
        // boolean indexRight = IQClient.getInstance().getAccessRightController().hasIndexOptionRight();
        // boolean stockRight = IQClient.getInstance().getAccessRightController().hasStockOptionRight();
        // String screenID = DataLoadScreen.OptionsQuote_ScreenList;
        // Util.makeScreenList(indexAndStockNameList, indexAndStockCodeList, screenID, indexRight, stockRight);

        initComboxList();

        indexAndStockModel = new DefaultComboBoxModel(indexAndStockNameList);
        // SwingUtilities.invokeLater(new Runnable() {
        // public void run() {
        indexComboBox.setModel(indexAndStockModel);
        if (indexComboBox.getItemCount() > comboxIndex) {
            indexComboBox.setSelectedIndex(comboxIndex);
        }
        // }
        // });
        // }
        // stockPriceBtn.setText(ResManager.getText("MiqOptionsScreen.StockPriceBtnTipText"));
        // futuresPriceBtn.setText(ResManager.getText("MiqOptionsScreen.FuturesPriceBtnTipText"));
    }

    private void initComboxList() {
        // Added by Rocky;
        boolean indexRight = IQClient.getInstance().getAccessRightController().hasIndexOptionRight();
        boolean stockRight = IQClient.getInstance().getAccessRightController().hasStockOptionRight();
        String screenID = DataLoadScreen.OptionsQuote_ScreenList;
        Util
                .makeScreenList4Option(indexAndStockNameList, indexAndStockCodeList, screenID, indexRight, stockRight,
                                       null);

    }
}
