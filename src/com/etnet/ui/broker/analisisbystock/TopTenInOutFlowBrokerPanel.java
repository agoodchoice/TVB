package com.etnet.ui.broker.analisisbystock;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.lang.reflect.InvocationTargetException;

import javax.swing.SwingUtilities;

import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.BrokerTransAnalysisScreen;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.broker.analisisbystock.bean.InOutFlowDataAccess;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.RectBorder;
import com.etnet.ui.translog.Util;

public class TopTenInOutFlowBrokerPanel extends InnerPanel {

    private BrokerTransAnalysisScreen screen;

    public TopTenInOutFlowBrokerPanel(BrokerTransAnalysisScreen screen) {
        this.screen = screen;
        dataInit();
        createGUI();
    }

    public void dataInit() {
        inFlowDataAccess.setType(InOutFlowDataAccess.BROKERTYPE);
        outFlowDataAccess.setType(InOutFlowDataAccess.BROKERTYPE);
        inFlowDataAccess.setINOUTTYPE(InOutFlowDataAccess.INTYPE);
        outFlowDataAccess.setINOUTTYPE(InOutFlowDataAccess.OUTTYPE);

        inFlowModel.setDataAccess(inFlowDataAccess);
        inFlowRender.setDataAccess(inFlowDataAccess);
        inFlowDataAccess.setFieldID(fieldIDInFlow);

        outFlowModel.setDataAccess(outFlowDataAccess);
        outFlowRender.setDataAccess(outFlowDataAccess);
        outFlowDataAccess.setFieldID(fieldIDOutFlow);
    }

    private IQLabel toptenInFlowTextLabel = new IQLabel();
    private IQLabel toptenOutFlowTextLabel = new IQLabel();
    private IQTable inFlowTable = new IQTable();
    private IQTable outFlowTable = new IQTable();

    private InOutFlowTableModel inFlowModel = new InOutFlowTableModel(true);
    private InOutFlowTableCellRender inFlowRender = new InOutFlowTableCellRender(true, true);
    private InOutFlowDataAccess inFlowDataAccess = new InOutFlowDataAccess();

    private InOutFlowTableModel outFlowModel = new InOutFlowTableModel(true);
    private InOutFlowTableCellRender outFlowRender = new InOutFlowTableCellRender(false, true);
    private InOutFlowDataAccess outFlowDataAccess = new InOutFlowDataAccess();
    Color shadowColor;

    public void createGUI() {
        // double width = 890;
        double width = 900d;
        double height = 530;
        double[][] size = { { 5, 890 / width }, { 22 / height, 240 / height, 22 / height, 246 / height } };
        this.setLayout(new TableLayout(size));
        this.add(toptenInFlowTextLabel, "1,0");
        this.add(inFlowTable, "1,1");
        this.add(toptenOutFlowTextLabel, "1,2");
        this.add(outFlowTable, "1,3");

        inFlowTable.setBaseRowHeight(22);
        outFlowTable.setBaseRowHeight(22);

        inFlowTable.setModel(inFlowModel);
        inFlowTable.setDefaultRenderer(Object.class, inFlowRender);
        inFlowTable.setRowSelectionAllowed(false);
        inFlowTable.setShowGrid(false);
        inFlowTable.setIntercellSpacing(new Dimension(0, 0));

        outFlowTable.setModel(outFlowModel);
        outFlowTable.setDefaultRenderer(Object.class, outFlowRender);
        outFlowTable.setRowSelectionAllowed(false);
        outFlowTable.setShowGrid(false);
        outFlowTable.setIntercellSpacing(new Dimension(0, 0));
        setTableColumnWidth();
    }

    public void setTableColumnWidth() {
        // int[] columnWidths = new int[] { 20, 183, 74, 268, 59, 74, 64, 67, 71 };
        int[] columnWidths = new int[] { 25, 223, 74, 268, 69, 74, 74, 67, 71 };
        Util.setColumnWidth(inFlowTable, columnWidths);
        Util.setColumnWidth(outFlowTable, columnWidths);
    }

    public void changeDate(String date) {
        queryData();
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                setTableColumnWidth();
                Thread t = new Thread(new Runnable() {
                    public void run() {
                        queryData();
                    }
                });
                t.start();
            }
        }
    }

    public void update(final DataStruct obj) throws InterruptedException, InvocationTargetException {
        if (this.isActive())
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    if (obj != null) {
                        if (obj instanceof QuoteQueue) {
                            inFlowDataAccess.updateData((QuoteQueue) obj);
                            outFlowDataAccess.updateData((QuoteQueue) obj);
                        }
                    }
                    inFlowModel.fireTableDataChanged();
                    outFlowModel.fireTableDataChanged();
                }
            });
    }

    private String fieldIDInFlow = "B3";
    private String fieldIDOutFlow = "B4";

    public void cleanData() {
        outFlowDataAccess.clearData();
        inFlowDataAccess.clearData();
    }

    public void queryData(String date, String code) {
        cleanData();
        inFlowDataAccess.setCode(code);
        outFlowDataAccess.setCode(code);
        if ("".equals(code)) {
            return;
        }

        screen.getCommandController().subscribeBroker(fieldIDInFlow, code, date, screen);
        screen.getCommandController().subscribeBroker(fieldIDOutFlow, code, date, screen);
    }

    public void queryData() {
        queryData(screen.getTopPanel().getDateStr(), screen.getTopPanel().getStockCodeStr());
    }

    public static void main(String[] args) {
        Util.testPanel(new TopTenInOutFlowBrokerPanel(null), 890, 530);
    }

    public void setColor() {
        Color titleColor = ResManager.getColor("BrokerTrans_BarColor1");
        Color bgColor = ResManager.getColor("Broker_OddRowBgColor");
        shadowColor = ResManager.getColor("TableTitleBorderColor");
        this.setBackground(bgColor);
        toptenInFlowTextLabel.setForeground(titleColor);
        toptenOutFlowTextLabel.setForeground(titleColor);
        toptenInFlowTextLabel.setBorder(new RectBorder(shadowColor, 1, false, false, false, true));
        toptenOutFlowTextLabel.setBorder(new RectBorder(shadowColor, 1, false, false, false, true));
        inFlowTable.setBackground(bgColor);
        outFlowTable.setBackground(bgColor);
        inFlowRender.setColor();
        outFlowRender.setColor();
    }

    public void setFont() {
        Font titleFont = ResManager.getFont("BrokerTransScreen.TableContentRemark");
        toptenInFlowTextLabel.setBaseFont(titleFont);
        toptenOutFlowTextLabel.setBaseFont(titleFont);
        inFlowRender.setFont();
        outFlowRender.setFont();
    }

    public void setText() {
        toptenInFlowTextLabel.setText(ResManager.getText("BrokerTransScreen.stock.net.tennetbuy"));
        toptenOutFlowTextLabel.setText(ResManager.getText("BrokerTransScreen.stock.net.tennetsell"));
        inFlowModel.setText();
        outFlowModel.setText();
    }
}
