package com.etnet.ui.futures.futuresquotation;

import info.clearthought.layout.TableLayout;

import java.awt.Cursor;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseEvent;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JLabel;

import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.HandCursorLabelMouseListener;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.FutureUtilities;

public class SingleFuturesTopPanel extends TopPanel {

    protected boolean dataInitDone_sub = false;

    public boolean isDataInitDone() {
        return dataInitDone_sub;
    }

    public SingleFuturesTopPanel(FuturesQuotationScreen screen, boolean haveDecimalFunction) {
        super(screen, haveDecimalFunction);
    }

    boolean showHyperLink;
    private double height;

    @Override
    protected void initLayout() {
        height = 38d;
        width = 890d;
        double[][] size = {
                { 5 / width, 303 / width, 28 / width, 28 / width, 135 / width, 5 / width, 28 / width, 135 / width,
                        TableLayout.FILL, 14 / width, 0, 0, 7 / width, 85 / width, 7 / width },
                { 7 / height, 24 / height, 7 / height } };
        if (!future_Chart_linkage.isVisible()) {
            size[0][12] = 0;
            size[0][13] = 0;
        }
        tableLayout = new TableLayout(size);
        this.setLayout(tableLayout);
        this.add(indexComboBox, "1,1");
        this.add(tipLabel, "9,1");
        this.add(super.future_Chart_linkage, "13,1");
    }

    public void createGUI() {
        super.createGUI();
        indexComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    int index = indexComboBox.getSelectedIndex();
                    if (index != -1) {
                        code = indexAndStockCodeList.get(index);
                        comboxindex = index;
                    } else {
                        return;
                    }
                    screen.changeCode();
                    SingleFuturesTopPanel.this.setIcon();
                }
            }
        });

        this.future_Chart_linkage.addMouseListener(new HandCursorLabelMouseListener(true) {
            @Override
            public void mouseClicked(MouseEvent e) {
                linkto_T_Chart();
            }

            public void mouseEntered(MouseEvent e) {
                Object source = e.getSource();
                JLabel lb = (JLabel) source;
                lb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        });
    }

    private void setIcon() {
        this.showChartLinkage();
        if (ResManager.getLanguage() == ResManager.TC) {
            this.future_Chart_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T_CHART_TC));
            if (FutureUtilities.isFutureT1Code(code)) {
                this.future_Chart_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T1_CHART_TC));
            }
        } else if (ResManager.getLanguage() == ResManager.SC) {
            this.future_Chart_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T_CHART_SC));
            if (FutureUtilities.isFutureT1Code(code)) {
                this.future_Chart_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T1_CHART_SC));
            }
        } else {
            this.future_Chart_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T_CHART_EN));
            if (FutureUtilities.isFutureT1Code(code)) {
                this.future_Chart_linkage.setIcon(ResManager.getIcon(StaticConst.ICON_FUTURE_T1_CHART_EN));
            }
        }
    }

    public void showChartLinkage() {
        boolean bShow_t_chart = FutureUtilities.isFutureIndexCodeInChartScreenList(this.code);
        future_Chart_linkage.setVisible(bShow_t_chart);
        this.changeLayout();
    }

    @Override
    public void changeLayout() {
        if (!future_Chart_linkage.isVisible()) {
            tableLayout.setColumn(12, 0);
            tableLayout.setColumn(13, 0);
        } else {
            tableLayout.setColumn(12, 7 / width);
            tableLayout.setColumn(13, 85 / width);
        }
    }

    public void dataInit() {

        if (!dataInitDone_sub) {

            initComboxList();
            dataInitDone_sub = true;

            if (indexAndStockCodeList.size() > 0) {
                if (showHyperLink && indexAndStockCodeList.contains("HSI")) {
                    for (int i = 0; i < indexAndStockCodeList.size(); i++) {
                        if (indexAndStockCodeList.get(i).equals("HSI")) {
                            indexComboBox.setSelectedIndex(i);
                            break;
                        }
                    }
                    // Create enterloop list
                    generateEnterLoopList(0); // 0 is from 0 position of enterLoopTargetList to
                    // search
                } else if (!showHyperLink && indexAndStockCodeList.contains("HHI")) {
                    for (int i = 0; i < indexAndStockCodeList.size(); i++) {
                        if (indexAndStockCodeList.get(i).equals("HHI")) {
                            indexComboBox.setSelectedIndex(i);
                            break;
                        }
                    }
                    // Create enterloop list
                    generateEnterLoopList(1); // 1 is from 1 position of enterLoopTargetList to
                    // search
                } else {
                    indexComboBox.setSelectedIndex(0);
                }
            }
        }
    }

    public boolean isShowHyperLink() {
        return showHyperLink;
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

    @Override
    public void setText() {
        super.setText();
        initComboxList();
        this.setIcon();
    }

    public void initComboxList() {
        // Added by Rocky;
        boolean indexRight = true;
        boolean stockRight = true;
        String screenID = DataLoadScreen.DualFuturesQuote_ScreenList;

        Util
                .makeScreenList(indexAndStockNameList, indexAndStockCodeList, screenID, indexRight, stockRight,
                                sflInfoList);
        cdSearchJPanel.getCurrSelectedTab().setFutureList(sflInfoList);

        // indexAndStockModel = new DefaultComboBoxModel(indexAndStockNameList);
        dateModel = new DefaultComboBoxModel(indexAndStockNameList);
        indexComboBox.setModel(dateModel);

        // if (indexAndStockNameList.size() > comboxIndex) {
        // indexComboBox.setSelectedIndex(comboxIndex);
        // }
    }

}
