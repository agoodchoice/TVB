package com.etnet.ui.miq.medfutures.futuresquotation;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Vector;

import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JLabel;

import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.HandCursorLabelMouseListener;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQLabel_Extend;
import com.etnet.ui.mutiquote.temp.FutureScreenBuilder;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.FutureUtilities;

public class MedFutureTopPanel extends InnerPanel {

    /**
     *
     */
	
    private static final long serialVersionUID = 1L;
    public IQComboBox indexComboBox = new IQComboBox();
    public int comboxindex = 0;

    boolean showHyperLink;
    //private ImageLabel tipLabel = new ImageLabel();
    protected IQLabel_Extend tipLabel = new IQLabel_Extend();
    
    public MedSingleFuturePanel outterPanel;
    public boolean isUserAction = true;
    protected IQLabel future_linkage = new IQLabel() {
        protected void paintComponent(Graphics g) {
            ImageIcon image = (ImageIcon) this.getIcon();
            if (image != null) {
                g.drawImage(image.getImage(), 0, 0, this.getWidth(), this.getHeight(), MedFutureTopPanel.this);
            }
        }
    };
    private TableLayout tableLayout;
    private double height;
    private double width;

    public MedFutureTopPanel(MedSingleFuturePanel outterPanel) {
        this.outterPanel = outterPanel;
        this.code = outterPanel.getCode();
        createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    public MedFutureTopPanel(Screen screen) {
        this.code = outterPanel.getCode();
        createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    public void setFutureCode(String code) {

    }

    public void setShowHyperLink(boolean showHyperLink) {
        this.showHyperLink = showHyperLink;
        if (showHyperLink) {
            // this.add(doubleQuotationLabel, "5,1");
            // this.add(indexOptionLabel, "6,1");
            // doubleQuotationLabel.setForeground(whiteColor);
            // indexOptionLabel.setForeground(whiteColor);
            // doubleQuotationLabel.setHorizontalAlignment(SwingConstants.CENTER);
            // indexOptionLabel.setHorizontalAlignment(SwingConstants.CENTER);
        }
    }
    protected void initLayout() {
        height = 40d;
        width = 600d;
        double[][] size = {
                { 2 / width, 250 / width, TableLayout.FILL,
                	30 / width, 15 / width, 85 / width, 7 / width},
                { 4 / height, TableLayout.FILL, 4 / height } };
        
        if(!future_linkage.isVisible()){
        	size[0][4] = 0;
        	size[0][5] = 0;	
        }
        tableLayout = new TableLayout(size);
        this.setLayout(tableLayout);

        this.add(indexComboBox, "1,1,1,1");
        this.add(tipLabel, "3,1");
        this.add(future_linkage, "5,1");

    }
    
    public void createGUI() {
        indexComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    int index = indexComboBox.getSelectedIndex();
                    code = indexAndStockCodeList.get(index);
                    FutureScreenBuilder.updateMutiFutMap(posViewTarget, (code + 1));

                    comboxindex = index;
                    if (isUserAction) {
                        outterPanel.changeCode();
                        setLinkIcon();
                    }

                }
            }
        });

        this.setBorder(Util.createTitleBarBorder());
        indexComboBox.setMaximumRowCount(8);

        this.future_linkage.addMouseListener(new HandCursorLabelMouseListener(true) {
            @Override
            public void mouseClicked(MouseEvent e) {
                FutureUtilities.linktoChart(code);
            }

            public void mouseEntered(MouseEvent e) {
                Object source = e.getSource();
                JLabel lb = (JLabel) source;
                lb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        });
        
        this.initLayout();
    }

    public void setLinkIcon() {
        this.showChartLinkage();
        if (ResManager.getLanguage() == ResManager.TC) {
            this.future_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T_CHART_TC));
            if (FutureUtilities.isFutureT1Code(code)) {
                this.future_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T1_CHART_TC));
            }
        } else if (ResManager.getLanguage() == ResManager.SC) {
            this.future_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T_CHART_SC));
            if (FutureUtilities.isFutureT1Code(code)) {
                this.future_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T1_CHART_SC));
            }
        } else {
            this.future_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T_CHART_EN));
            if (FutureUtilities.isFutureT1Code(code)) {
                this.future_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T1_CHART_EN));
            }
        }
    }

    public void showChartLinkage() {
        boolean bShow_t_chart = FutureUtilities.isFutureIndexCodeInChartScreenList(this.code);
        future_linkage.setVisible(bShow_t_chart);
        this.changeLayout();
        this.invalidate();
       }

    protected void changeLayout() {
        if(!future_linkage.isVisible()){
            tableLayout.setColumn(4, 0);
            tableLayout.setColumn(5, 0);
        }else{
            tableLayout.setColumn(4, 15 / width);
            tableLayout.setColumn(5, 85 / width);
        }
    }

    protected boolean dataInitDone = false;
    public List<String> indexAndStockCodeList = new Vector<String>();
    public Vector<String> indexAndStockNameList = new Vector<String>();
    public DefaultComboBoxModel dateModel;
    public String code;
    public String posViewTarget;

    public void dataInit() {

        if (!dataInitDone) {
            // Added by Rocky;
            boolean indexRight = true;
            boolean stockRight = true;
            Util.makeScreenList(indexAndStockNameList, indexAndStockCodeList,
                                DataLoadScreen.DualFuturesQuote_ScreenList, indexRight, stockRight);

            dateModel = new DefaultComboBoxModel(indexAndStockNameList);
            // SwingUtilities.invokeLater(new Runnable() {
            // public void run() {
            indexComboBox.setModel(dateModel);
            if (indexAndStockCodeList.size() > 0) {
                if (showHyperLink && indexAndStockCodeList.contains("HSI")) {
                    for (int i = 0; i < indexAndStockCodeList.size(); i++) {
                        if (indexAndStockCodeList.get(i).equals("HSI")) {
                            indexComboBox.setSelectedIndex(i);
                            code = indexAndStockCodeList.get(i);
                            break;
                        }
                    }
                } else if (!showHyperLink && indexAndStockCodeList.contains("HHI")) {
                    for (int i = 0; i < indexAndStockCodeList.size(); i++) {
                        if (indexAndStockCodeList.get(i).equals("HHI")) {
                            indexComboBox.setSelectedIndex(i);
                            code = indexAndStockCodeList.get(i);
                            break;
                        }
                    }
                } else {
                    indexComboBox.setSelectedIndex(0);
                }
            }
            // }
            // });

            // }
            // }
            // });
            // t.start();
            dataInitDone = true;
        }
    }

    public boolean isActive() {
        return false;
    }

    public void setActive(boolean isActive) {
        ;
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        ;
    }

    Color whiteColor;

    public void setColor() {
        Color bgColor = ResManager.getColor("FuturesScreen.Title_Bar_BG");
        whiteColor = ResManager.getColor("OptionsScreen.TextColor");
        this.setBackground(bgColor);
        this.tipLabel.setImage(ResManager.getIcon("FutureIconTip"));
    }

    public void setFont() {

        Font wordFont = ResManager.getFont("MiqFuturesScreen.TopPanel.ComboBoxWordFont");
        indexComboBox.setBaseFont(wordFont);
    }

    public void setText() {

        // List<String> stockFutureList = Util.getFutureList();
        // indexAndStockCodeList = new Vector<String>();
        // indexAndStockNameList = new Vector<String>();
        // List<String> stocklist = new ArrayList<String>();
        // List<String> indexlist = new ArrayList<String>();
        // List<String> blankList = new ArrayList<String>();
        // if (stockFutureList != null) {
        // for (String str : stockFutureList) {
        // String underlyingCode = Util.getFutureUnderlying(str);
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
        // for (String str : blankList) {
        // if (str.equals("GLD") || str.equals("VHS") || str.equals("CUS")) {
        // if (ResManager.getLanguage() == 0) {
        // indexAndStockNameList.add(str + " " + FuturesQuotationDataAccess.SEPARTOR + " "
        // + FuturesQuotationDataAccess.getIndexNameByCode(str) + " "
        // + ResManager.getText("FuturesScreen.futureName"));
        // } else {
        // indexAndStockNameList.add(str + " " + FuturesQuotationDataAccess.SEPARTOR + " "
        // + FuturesQuotationDataAccess.getIndexNameByCode(str)
        // + ResManager.getText("FuturesScreen.futureName"));
        // }
        // indexAndStockCodeList.add(str);
        // }
        // }
        // for (String index : indexlist) {
        // String[] indexInfo = index.split(";", 2);
        // if (ResManager.getLanguage() == 0) {
        // indexAndStockNameList.add(indexInfo[1] + " " + ResManager.getText("FuturesScreen.futureName"));
        // } else {
        // indexAndStockNameList.add(indexInfo[1] + ResManager.getText("FuturesScreen.futureName"));
        // }
        // indexAndStockCodeList.add(indexInfo[0]);
        // }
        //
        // Collections.sort(stocklist);
        // for (String stock : stocklist) {
        // String[] stockInfo = stock.split(";", 2);
        // if (ResManager.getLanguage() == 0) {
        // indexAndStockNameList.add(stockInfo[0] + " " + ResManager.getText("FuturesScreen.futureName"));
        // } else {
        // indexAndStockNameList.add(stockInfo[0] + ResManager.getText("FuturesScreen.futureName"));
        // }
        // indexAndStockCodeList.add(stockInfo[1]);
        // }
        //
        // Added by Rocky;
        // Added by Rocky;
        boolean indexRight = true;
        boolean stockRight = true;
        // indexAndStockCodeList = new Vector<String>();
        // indexAndStockNameList = new Vector<String>();
        Util.makeScreenList(indexAndStockNameList, indexAndStockCodeList, DataLoadScreen.DualFuturesQuote_ScreenList,
                            indexRight, stockRight);

        dateModel = new DefaultComboBoxModel(indexAndStockNameList);
        // SwingUtilities.invokeLater(new Runnable() {
        // public void run() {
        indexComboBox.setModel(dateModel);
        if (indexComboBox.getItemCount() > comboxindex) {
            indexComboBox.setSelectedIndex(comboxindex);
        }
        tipLabel.setToolTipText(ResManager.getText("FutureQuoteScreen.FutureTip"));
        // }
        // });
        // }
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public boolean isDataInitDone() {
        return dataInitDone;
    }

    public void setDataInitDone(boolean dataInitDone) {
        this.dataInitDone = dataInitDone;
    }

    public void setPosViewTarget(String posViewTarget) {
        this.posViewTarget = posViewTarget;
    }

    public IQComboBox getIndexComboBox() {
        return indexComboBox;
    }

    public void setIndexComboBox(IQComboBox indexComboBox) {
        this.indexComboBox = indexComboBox;
    }

    public void setFocus() {
        indexComboBox.requestFocus();
    }
}
