package com.etnet.ui.sector;

import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Font;
import java.lang.reflect.InvocationTargetException;
import java.util.Vector;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.sector.bean.IndexInfo;
import com.etnet.ui.translog.Util;

public class InfoPanel extends JPanel {
    JLabel hsiTextLabel = new IQLabel();
    JLabel hsiCHTextLabel = new IQLabel();
    JLabel hsiNominalLabel = new IQLabel();
    JLabel hsiChangeLabel = new IQLabel();
    JLabel hsiChgLabel = new IQLabel();
    JLabel highLabel = new IQLabel();
    JLabel highNominalLabel = new IQLabel();
    JLabel lowLabel = new IQLabel();
    JLabel lowNominalLabel = new IQLabel();
    JLabel turnoverTextLabel = new IQLabel();
    JLabel turnoverNumLabel = new IQLabel();
    Color bgColor = null;
    Font bigwordFont = null;
    Font bigStrongwordFont = null;
    Font smallwordFont = null;
    Font numberFont = null;
    OutterPanel outterPanel;
    Vector<String> fieldIds = new Vector<String>();

    public OutterPanel getOutterPanel() {
        return outterPanel;
    }

    public void setOutterPanel(OutterPanel outterPanel) {
        this.outterPanel = outterPanel;
    }

    public InfoPanel(String indexesText, String indexesTextCH) {
        super();
        this.indexesText = indexesText;
        this.indexesTextCH = indexesTextCH;
        dataInit();
        createGUI();
    }

    private void dataInit() {
        fieldIds.add(ResManager.getFieldID("nominal"));
        fieldIds.add(ResManager.getFieldID("change"));
        fieldIds.add(ResManager.getFieldID("perChange"));
        fieldIds.add(ResManager.getFieldID("high"));
        fieldIds.add(ResManager.getFieldID("low"));
        fieldIds.add(ResManager.getFieldID("turnover"));
    }

    public InfoPanel() {
        super();
        dataInit();
        createGUI();
    }

    String indexesText;

    public String getIndexesText() {
        return indexesText;
    }

    public void setIndexesText(String indexesText) {
        this.indexesText = indexesText;
        if (info.getCode() == null && indexesText != null)
            info.setCode("HSIS." + indexesText);
        hsiTextLabel.setText(indexesText);
    }

    String indexesTextCH;

    public String getIndexesTextCH() {
        return indexesTextCH;
    }

    public void setIndexesTextCH(String indexesTextCH) {
        this.indexesTextCH = indexesTextCH;
        hsiCHTextLabel.setText(indexesTextCH);
    }

    JLabel[] labelArray = null;
    Font[] fontArray = null;

    public void createGUI() {
        double screenWidth = 700d;
        double[][] infoSize = {
                { 43 / screenWidth, 74 / screenWidth, 73 / screenWidth, 58 / screenWidth, 59 / screenWidth,
                        40 / screenWidth, 63 / screenWidth, 47 / screenWidth, 73 / screenWidth, 66 / screenWidth,
                        77 / screenWidth, 31 / screenWidth }, { UnResizableTableLayout.FILL } };
        this.setLayout(new UnResizableTableLayout(infoSize));
        initText();
        labelArray = new JLabel[] { hsiTextLabel, hsiCHTextLabel, hsiNominalLabel, hsiChangeLabel, hsiChgLabel,
                highLabel, highNominalLabel, lowLabel, lowNominalLabel, turnoverTextLabel, turnoverNumLabel };
        Util.setHorizontalAlignment(labelArray, SwingConstants.CENTER);
        this.add(hsiTextLabel, "0,0");
        this.add(hsiCHTextLabel, "1,0");
        this.add(hsiNominalLabel, "2,0");
        this.add(hsiChangeLabel, "3,0");
        this.add(hsiChgLabel, "4,0");
        this.add(highLabel, "5,0");
        this.add(highNominalLabel, "6,0");
        this.add(lowLabel, "7,0");
        this.add(lowNominalLabel, "8,0");
        this.add(turnoverTextLabel, "9,0");
        this.add(turnoverNumLabel, "10,0");
        this.setOpaque(true);
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        if (obj instanceof QuoteQueue) {
            QuoteQueue queue = (QuoteQueue) obj;
            for (int i = 0; i < queue.size(); i++) {
                QuoteStruct struct = queue.getStruct(i);
                String code = struct.getCode();
                if (code.equals(info.getCode())) {
                    info.clear();
                    info.update(struct);
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            InfoPanel.this.refresh(info);
                        }
                    });
                }
            }
        }
    }

    IndexInfo info = new IndexInfo();

    public void refresh(IndexInfo hi) {
        if (hi != null) {
            Double nominal = hi.getNominal();
            if (nominal != null)
                hsiNominalLabel.setText(Util.priceFormat(nominal, 2));
            Double change = hi.getChange();
            if (change != null) {
                hsiChangeLabel.setText(Util.priceFormat(change, 2, Util.WITHNEGATIVESIGN, true));
                if (change > 0) {
                    ;
                } else if (change < 0) {
                    ;
                } else {
                    ;
                }
            }
            Double perChange = hi.getChangePercent();
            if (perChange != null) {
                hsiChgLabel.setText("(" + Util.percentFormat(perChange, 2, true, true) + ")");
            }
            Double high = hi.getHigh();
            if (high != null)
                highNominalLabel.setText(Util.priceFormat(high, 2));
            Double low = hi.getLow();
            if (low != null)
                lowNominalLabel.setText(Util.priceFormat(low, 2));
            Long turnover = hi.getTurnover();
            if (turnover != null)
                turnoverNumLabel.setText(Util.bigNumVolumeFormat(turnover));
        }
    }

    private void initText() {
        hsiTextLabel.setText(indexesText);
        hsiCHTextLabel.setText(indexesTextCH);
    }

    boolean isActive = false;

    public void setActive(boolean isActive) {
        if (this.isActive != isActive) {
            this.isActive = isActive;
            if (isActive) {
                outterPanel.getScreen().getCommandController().subscribeCode(info.getCode(), fieldIds,
                                                                             outterPanel.getScreen());
            } else {
                outterPanel.getScreen().getCommandController().unSubscribeCode(info.getCode(), fieldIds,
                                                                               outterPanel.getScreen());
            }
        }
    }

    public void setColor() {
        bgColor = ResManager.getColor("SummaryPanelBgColor");
        this.setBackground(bgColor);
    }

    public void setFont() {
        bigStrongwordFont = ResManager.getFont("SecEngNameFont");
        bigwordFont = ResManager.getFont("SecChiNameFont_2");
        numberFont = ResManager.getFont("TableNumberFont");
        smallwordFont = ResManager.getFont("TableTextFont");
        fontArray = new Font[] { bigStrongwordFont, bigwordFont, numberFont, numberFont, numberFont, smallwordFont,
                numberFont, smallwordFont, numberFont, smallwordFont, numberFont };
        Util.setFont(labelArray, fontArray);
    }

    public void setText() {
        highLabel.setText(ResManager.getText("SectorScreen.High"));
        lowLabel.setText(ResManager.getText("SectorScreen.Low"));
        turnoverTextLabel.setText(ResManager.getText("SectorScreen.Turnover"));
    }
}
