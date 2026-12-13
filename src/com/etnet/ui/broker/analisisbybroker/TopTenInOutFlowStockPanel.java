package com.etnet.ui.broker.analisisbybroker;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.lang.reflect.InvocationTargetException;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.swing.SwingUtilities;

import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.BrokerTransAnalysisScreen;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.broker.analisisbystock.InOutFlowTableCellRender;
import com.etnet.ui.broker.analisisbystock.InOutFlowTableModel;
import com.etnet.ui.broker.analisisbystock.bean.InOutFlowDataAccess;
import com.etnet.ui.chart.ETChartUtil;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.RectBorder;
import com.etnet.ui.mainwindowbar.envinfo.UpdatableClock;
import com.etnet.ui.translog.Util;

public class TopTenInOutFlowStockPanel extends InnerPanel {
    private Color titleColor;
    private Font titleFont;
    private Color bgColor;
    private Color shadowColor;
    private BrokerTransAnalysisScreen screen;
    private IQLabel noteTextLabel;
    private IQLabel timeLabel;

    private static final SimpleDateFormat timeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    public TopTenInOutFlowStockPanel(BrokerTransAnalysisScreen screen, IQLabel noteTextLabel, IQLabel timeLabel) {
        this.screen = screen;
        this.noteTextLabel = noteTextLabel;
        this.timeLabel = timeLabel;
        dataInit();
        createGUI();
    }

    public void dataInit() {
        inFlowDataAccess.setType(InOutFlowDataAccess.STOCKTYPE);
        outFlowDataAccess.setType(InOutFlowDataAccess.STOCKTYPE);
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

    private InOutFlowTableModel inFlowModel = new InOutFlowTableModel(false);
    private InOutFlowTableCellRender inFlowRender = new InOutFlowTableCellRender(true, false);
    private InOutFlowDataAccess inFlowDataAccess = new InOutFlowDataAccess();

    private InOutFlowTableModel outFlowModel = new InOutFlowTableModel(false);
    private InOutFlowTableCellRender outFlowRender = new InOutFlowTableCellRender(false, false);
    private InOutFlowDataAccess outFlowDataAccess = new InOutFlowDataAccess();

    public void createGUI() {
        // double width = 890;
        double width = 900d;
        double height = 530;
        // double[][] size = { { TableLayout.FILL }, { 22 / height, 240 / height, 22 / height, 246 / height } };
        // double[][] size = { { 890 / width }, { 22 / height, 240 / height, 22 / height, 246 / height } };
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
        // int[] columnWidths = new int[] { 35, 183, 74, 268, 59, 74, 64, 67, 71 };
        int[] columnWidths = new int[] { 35, 150, 74, 301, 59, 74, 64, 67, 71 };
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

    public void reconnect() {
        // System.err.println("in AnaBrokerTransPanel, reconnect is called!!!");
        setActive(false);
        setActive(true);
    }

    public void setActive(boolean isActive) {
        this.revalidate();
        this.repaint();

        // if (isActive != this.isActive)
        {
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
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                long time = UpdatableClock.getTime();
                if (time == 0) {
                    timeLabel.setText(null);
                } else {
                    long currentTimeMill = UpdatableClock.getTime();
                    Date date = new Date(currentTimeMill);
                    SimpleDateFormat format = ETChartUtil.getDateFormat_GMT8("yyyy-MM-dd HH:mm");
                    String timeStr = format.format(date);
                    timeLabel.setText(timeStr);
                }
            }
        });
    }

    private String fieldIDInFlow = "B6";
    private String fieldIDOutFlow = "B7";

    public void cleanData() {
        outFlowDataAccess.clearData();
        inFlowDataAccess.clearData();
    }

    public void queryData(String date, String code) {
        // outFlowDataAccess.clearData();
        // inFlowDataAccess.clearData();
        cleanData();
        inFlowDataAccess.setCode(code);
        outFlowDataAccess.setCode(code);
        if ("".equals(code)) {
            return;
        }
        screen.getCommandController().subscribeBroker(fieldIDInFlow, code, date, screen);
        screen.getCommandController().subscribeBroker(fieldIDOutFlow, code, date, screen);

        long currentTimeMill = UpdatableClock.getTime();
        Date curdate = new Date(currentTimeMill);
        SimpleDateFormat format = ETChartUtil.getDateFormat_GMT8("yyyy-MM-dd HH:mm");
        String timeStr = format.format(curdate);
        timeLabel.setText(timeStr);

        // Date curDate = UpdatableClock.getClockDateTime();
        // String timeStr = timeFormat.format((Date) curDate);
        // timeLabel.setText(timeStr);
    }

    public void queryData() {
        queryData(screen.getTopPanel().getDateStr(), screen.getTopPanel().getBrokerCodeStr());
    }

    public static void main(String[] args) {
        Util.testPanel(new TopTenInOutFlowStockPanel(null, null, null), 890, 530);
    }

    public void setColor() {
        titleColor = ResManager.getColor("BrokerTrans_BarColor1");
        bgColor = ResManager.getColor("Broker_OddRowBgColor");
        shadowColor = ResManager.getColor("TableTitleBorderColor");
        this.setBackground(bgColor);
        toptenInFlowTextLabel.setForeground(titleColor);
        toptenOutFlowTextLabel.setForeground(titleColor);
        inFlowTable.setBackground(bgColor);
        outFlowTable.setBackground(bgColor);
        toptenInFlowTextLabel.setBorder(new RectBorder(shadowColor, 1, false, false, false, true));
        toptenOutFlowTextLabel.setBorder(new RectBorder(shadowColor, 1, false, false, false, true));
        inFlowRender.setColor();
        outFlowRender.setColor();
    }

    public void setFont() {
        titleFont = ResManager.getFont("BrokerTransScreen.TableContentRemark");

        toptenInFlowTextLabel.setBaseFont(titleFont);
        toptenOutFlowTextLabel.setBaseFont(titleFont);

        inFlowRender.setFont();
        outFlowRender.setFont();
    }

    public void setText() {
        toptenInFlowTextLabel.setText(ResManager.getText("BrokerTransScreen.broker.net.tennetbuy"));
        toptenOutFlowTextLabel.setText(ResManager.getText("BrokerTransScreen.broker.net.tennetsell"));
        inFlowModel.setText();
        outFlowModel.setText();
    }
}
