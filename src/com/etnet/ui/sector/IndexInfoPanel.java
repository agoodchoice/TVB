package com.etnet.ui.sector;

import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.IndexBaseInfo;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.SteppedComboBox;
import com.etnet.ui.mainwindowbar.indexbar.NominalLabel;
import com.etnet.ui.sector.bean.IndexInfo;
import com.etnet.ui.translog.Util;

public class IndexInfoPanel extends JPanel {
    SteppedComboBox indexComboBox = new SteppedComboBox();

    public SteppedComboBox getIndexComboBox() {
        return indexComboBox;
    }

    public void setIndexComboBox(SteppedComboBox indexComboBox) {
        this.indexComboBox = indexComboBox;
    }

    private Vector<String> indexComboBoxTxt = new Vector<String>();
    private boolean isUserAction = true;

    JLabel codeValueLabel = new IQLabel();
    JLabel nominalNameLabel = new IQLabel();
    JLabel chgValueLabel = new IQLabel();
    JLabel perChgValueLabel = new IQLabel();
    JLabel highNameLabel = new IQLabel();
    JLabel highValueLabel = new IQLabel();
    JLabel lowNameValue = new IQLabel();
    JLabel lowValueLabel = new IQLabel();
    JLabel turnoverNameValue = new IQLabel();
    JLabel turnoverValueLabel = new IQLabel();

    NominalLabel nominalLabel = new NominalLabel();

    Font indexNameFont = null;
    Font indexCodeFont = null;
    Font nameFont = null;
    Font valueFont = null;
    Font comboBoxFont = null;

    OutterPanel outterPanel;
    Vector<String> fieldIds = new Vector<String>();
    private boolean isActive = false;

    JLabel[] labelArray = null;
    Font[] fontArray = null;
    IndexInfo info = new IndexInfo();
    double autoResizeRatio = IQController.monitorRatio;

    private String indexType = LocalIndexConstituentsPanel.LOCAL_INDEX_CONS;

    public IndexInfoPanel(String indexType) {
        this.indexType = indexType;
        this.createGUI();
        this.gatherFieldId();
    }

    private void gatherFieldId() {
        fieldIds.add(ResManager.getFieldID("nominal"));
        fieldIds.add(ResManager.getFieldID("change"));
        fieldIds.add(ResManager.getFieldID("perChange"));
        fieldIds.add(ResManager.getFieldID("high"));
        fieldIds.add(ResManager.getFieldID("low"));
        fieldIds.add(ResManager.getFieldID("turnover"));
    }

    public void createGUI() {
        indexComboBox.setPopupWidth(250, 3);
        indexComboBox.setPopupLeftAlign(true);
        indexComboBox.initKey();
        indexComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    if (isUserAction) {
                        int idx = indexComboBox.getSelectedIndex();
                        if (indexType == LocalIndexConstituentsPanel.LOCAL_INDEX_CONS) {
                            changeIndexCode(idx);
                        }
                        ((LocalIndexConstituentsPanel) outterPanel).switchTablePanel(idx);
                    }
                }
            }
        });

        final double BW = 720d;
        double[][] infoSize = {
                { 5 * autoResizeRatio, 185 * autoResizeRatio, 56 * autoResizeRatio, 85 * autoResizeRatio,
                        55 * autoResizeRatio, 75 * autoResizeRatio, 35 * autoResizeRatio, 63 * autoResizeRatio,
                        35 * autoResizeRatio, 63 * autoResizeRatio, 75 * autoResizeRatio, 57 * autoResizeRatio },
                { 5 * autoResizeRatio, UnResizableTableLayout.FILL, 5 * autoResizeRatio } };// 20
        //        double[][] infoSize = {
        //                { 5 / BW, 161 / BW, 56 / BW, 85 / BW, 55 / BW, 55 / BW, 35 / BW, 63 / BW, 35 / BW, 63 / BW, 55 / BW,
        //                        52 / BW }, { 5, UnResizableTableLayout.FILL, 5 } };// 20
        this.setLayout(new UnResizableTableLayout(infoSize));
        labelArray = new JLabel[] { codeValueLabel, nominalNameLabel, nominalLabel, chgValueLabel, perChgValueLabel,
                highNameLabel, highValueLabel, lowNameValue, lowValueLabel, turnoverNameValue, turnoverValueLabel };
        Util.setHorizontalAlignment(labelArray, SwingConstants.CENTER);
        nominalLabel.setNominalHorizontalAlignment(SwingConstants.CENTER);

        this.add(indexComboBox, "1, 1");

        if (indexType == LocalIndexConstituentsPanel.LOCAL_INDEX_CONS) {
            this.add(nominalNameLabel, "2, 1");
            this.add(nominalLabel, "3, 1");
            this.add(chgValueLabel, "4, 1");
            this.add(perChgValueLabel, "5, 1");
            this.add(highNameLabel, "6, 1");
            this.add(highValueLabel, "7, 1");
            this.add(lowNameValue, "8, 1");
            this.add(lowValueLabel, "9, 1");
            this.add(turnoverNameValue, "10, 1");
            this.add(turnoverValueLabel, "11, 1");
        }
        this.setOpaque(true);
    }

    public void clear() {
        nominalLabel.clear();
        chgValueLabel.setText("");
        perChgValueLabel.setText("");
        highValueLabel.setText("");
        lowValueLabel.setText("");
        turnoverValueLabel.setText("");
        info.clear();

    }

    public void setArrow() {
        // imageLabel.setImage(imageURI);
    }

    private void changeIndexCode(int idx) {

        outterPanel.getScreen().getCommandController().unSubscribeCode(info.getCode(), fieldIds,
                                                                       outterPanel.getScreen());
        clear();
        List<IndexBaseInfo> infoList = new ArrayList<IndexBaseInfo>();
        String codeStr = "HSIS.HSI";

        if (indexType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE)) {
            // infoList = DataLoadScreen.getScreenList(DataLoadScreen.ShHkSectorIndexList_ScreenList);
            if (AccessRightController.getInstance().isHaveSHShareAccessRight()) {
                infoList.addAll(DataLoadScreen.getScreenList(DataLoadScreen.SectorSHIndexList_ScreenList));
            }

            if (AccessRightController.getInstance().isHaveSZShareAccessRight()) {
                infoList.addAll(DataLoadScreen.getScreenList(DataLoadScreen.SectorSZIndexList_ScreenList));
            }

        } else {
            infoList = DataLoadScreen.getScreenList(DataLoadScreen.SectorIndexList_ScreenList);
        }
        if (infoList != null && idx < infoList.size()) {
            codeStr = infoList.get(idx).getCode();
        }
        this.setCode(codeStr);

        // info.clear();
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                IndexInfoPanel.this.refresh(info);
            }
        });
        outterPanel.getScreen().getCommandController().subscribeCode(info.getCode(), fieldIds, outterPanel.getScreen());
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        if (obj instanceof QuoteQueue) {
            QuoteQueue queue = (QuoteQueue) obj;
            for (int i = 0; i < queue.size(); i++) {
                QuoteStruct struct = queue.getStruct(i);
                String code = struct.getCode();
                if (code.equals(info.getCode())) {
                    // info.clear();
                    info.update(struct);
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            IndexInfoPanel.this.refresh(info);
                        }
                    });
                }
            }
        }
    }

    public void refresh(IndexInfo info) {
        if (info != null) {
            Double nominal = info.getNominal();
            if (nominal != null) {
                nominalLabel.setNominalStr(Util.priceFormat(nominal, 2));
            }
            Double change = info.getChange();
            if (change != null) {
                chgValueLabel.setText(Util.priceFormat(change, 2, Util.WITHNEGATIVESIGN, true));
                nominalLabel.setChange(change);
                nominalLabel.setRatio(1.0);
            }
            Double perChange = info.getChangePercent();
            if (perChange != null) {
                perChgValueLabel.setText("(" + Util.percentFormat(perChange, 3, true, true) + ")");
            }
            Double high = info.getHigh();
            if (high != null)
                highValueLabel.setText(Util.priceFormat(high, 2));
            Double low = info.getLow();
            if (low != null)
                lowValueLabel.setText(Util.priceFormat(low, 2));
            Long turnover = info.getTurnover();
            if (turnover != null)
                turnoverValueLabel.setText(Util.bigNumVolumeFormat(turnover));
        }
    }

    public OutterPanel getOutterPanel() {
        return outterPanel;
    }

    public void setOutterPanel(OutterPanel outterPanel) {
        this.outterPanel = outterPanel;
    }

    public void setActive(boolean isActive) {
        if (this.isActive != isActive) {
            this.isActive = isActive;
            if (indexType == LocalIndexConstituentsPanel.LOCAL_INDEX_CONS) {
                if (isActive) {
                    outterPanel.getScreen().getCommandController().subscribeCode(info.getCode(), fieldIds,
                                                                                 outterPanel.getScreen());
                } else {
                    outterPanel.getScreen().getCommandController().unSubscribeCode(info.getCode(), fieldIds,
                                                                                   outterPanel.getScreen());
                }
            }
        }
        // System.err.println("IndexInfoPanel.java -->indexComboBox.requestFocus!!!");

        // indexComboBox.setSelectedIndex(3);
        if (isActive) {
            indexComboBox.requestFocusInWindow();
        }
    }

    public void setColor() {
        Color textColor = ResManager.getColor("TextColor");
        // indexComboBox.setForeground(textColor);

        nominalNameLabel.setForeground(textColor);
        nominalLabel.setRedColor(ResManager.getColor(StaticConst.COLOR_UP));
        nominalLabel.setGreenColor(ResManager.getColor(StaticConst.COLOR_DOWN));
        nominalLabel.setWhiteColor(ResManager.getColor("TextColor"));
        nominalLabel.setUpImage(ResManager.getIcon(StaticConst.ICON_ARROW_UP));
        nominalLabel.setDownImage(ResManager.getIcon(StaticConst.ICON_ARROW_DOWN));
        nominalLabel.setChange(nominalLabel.getChange());
        nominalLabel.setRatio(1);
        // redColor = ResManager.getColor(StaticConst.COLOR_UP);
        // greenColor = ResManager.getColor(StaticConst.COLOR_DOWN);
        chgValueLabel.setForeground(textColor);
        perChgValueLabel.setForeground(textColor);
        highNameLabel.setForeground(textColor);
        highValueLabel.setForeground(textColor);
        lowNameValue.setForeground(textColor);
        lowValueLabel.setForeground(textColor);
        turnoverNameValue.setForeground(textColor);
        turnoverValueLabel.setForeground(textColor);
        this.setBackground(ResManager.getColor("topFiftyHeadBGColor"));
    }

    public void setFont() {
        valueFont = ResManager.getFont("TitleBarNumValueFont", autoResizeRatio);
        nameFont = ResManager.getFont("SectorScreen.LocalIndexConstituentsPanel.nameFont", autoResizeRatio);
        comboBoxFont = ResManager.getFont("SectorScreen.comboBoxFont", autoResizeRatio);
        fontArray = new Font[] { valueFont, nameFont, valueFont, valueFont, valueFont, nameFont, valueFont, nameFont,
                valueFont, nameFont, valueFont };
        Util.setFont(labelArray, fontArray);
        nominalLabel.setBaseFont(valueFont);
        indexComboBox.setFont(comboBoxFont);
    }

    public void setText() {

        int selectedIdx = indexComboBox.getSelectedIndex();
        selectedIdx = (selectedIdx < 0) ? 0 : selectedIdx;
        
        indexComboBoxTxt.clear();

        List<IndexBaseInfo> infoList = new ArrayList<IndexBaseInfo>();
        if (indexType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE)) {
            // infoList = DataLoadScreen.getScreenList(DataLoadScreen.ShHkSectorIndexList_ScreenList);
            if (AccessRightController.getInstance().isHaveSHShareAccessRight()
                    && DataLoadScreen.getScreenList(DataLoadScreen.SectorSHIndexList_ScreenList) != null) {
                infoList.addAll(DataLoadScreen.getScreenList(DataLoadScreen.SectorSHIndexList_ScreenList));
            }

            if (AccessRightController.getInstance().isHaveSZShareAccessRight()
                    && DataLoadScreen.getScreenList(DataLoadScreen.SectorSZIndexList_ScreenList) != null) {
                infoList.addAll(DataLoadScreen.getScreenList(DataLoadScreen.SectorSZIndexList_ScreenList));
            }

        } else {
            infoList = DataLoadScreen.getScreenList(DataLoadScreen.SectorIndexList_ScreenList);
        } 

        
        if (infoList == null || infoList.size() == 0) {
            selectedIdx = -1;
        }

        if (infoList != null) {
            for (IndexBaseInfo info : infoList) {
                indexComboBoxTxt.add(info.getName());
            }
        }
        indexComboBox.setModel(new DefaultComboBoxModel(indexComboBoxTxt));
        isUserAction = false;
        indexComboBox.setSelectedIndex(selectedIdx);
        isUserAction = true;

        if (indexType.equals(LocalIndexConstituentsPanel.LOCAL_INDEX_CONS_ASHARE)) {
            nominalNameLabel.setText(ResManager.getText("ShHkSectorScreen.LastName"));
        } else {
            nominalNameLabel.setText(ResManager.getText("SectorScreen.NominalName"));
        }
        highNameLabel.setText(ResManager.getText("SectorScreen.High"));
        lowNameValue.setText(ResManager.getText("SectorScreen.Low"));
        turnoverNameValue.setText(ResManager.getText("SectorScreen.Turnover"));
    }

    public void setCode(String code) {
        info.clear();
        info.setCode(code);
    }
}
