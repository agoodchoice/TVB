package com.etnet.ui.broker;

import info.clearthought.layout.TableLayout;

import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.Vector;

import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;

import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.bean.IndustryAnaDataAccess;
import com.etnet.ui.broker.bean.IndustryAnaInfo;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.mainwindowbar.envinfo.UpdatableClock;
import com.etnet.ui.translog.Util;

public class BrokerTransAnaTablePanel extends InnerPanel {

    IQScrollPane scrollPane = new IQScrollPane();
    IQLabel updateTimeLabel = new IQLabel();
    IQTable table = new IQTable();
    BrokerTransAnaTableMode model = new BrokerTransAnaTableMode();
    BrokerTransAnaTableCellRender renderer = new BrokerTransAnaTableCellRender();
    BrokerTransAnaTableHeaderRender headerRenderer = new BrokerTransAnaTableHeaderRender();
    IndustryAnaDataAccess dataAccess = new IndustryAnaDataAccess();
    BrokerTransAnalysisScreen screen;
    private static final SimpleDateFormat timeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    public BrokerTransAnaTablePanel(BrokerTransAnalysisScreen screen) {
        this.screen = screen;
        dataInit();
        createGUI();
    }

    public void createGUI() {
        double height = 555;
        double[][] size = { { TableLayout.FILL }, { TableLayout.FILL, 20 / height } };
        this.setLayout(new TableLayout(size));
        this.add(scrollPane, "0,0");
        this.add(updateTimeLabel, "0,1");

        scrollPane.getViewport().add(table);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, new JLabel());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        table.setModel(model);
        table.setBaseRowHeight(20);
        table.setBaseHeaderHeight(20);
        table.setDefaultRenderer(Object.class, renderer);
        table.setRowSelectionAllowed(false);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        setTableColumnWidth();

        JTableHeader th = table.getTableHeader();
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(headerRenderer);
        th.addMouseListener(new SortColumnListener(table));
    }

    private void setTableColumnWidth() {
        Util.setColumnWidth(table, new int[] { 65, 45, 50, 45, 45 });
    }

    public void dataInit() {
        model.setDataAccess(dataAccess);
        headerRenderer.setDataAccess(dataAccess);
        renderer.setDataAccess(dataAccess);
    }

    boolean isActive = false;
    String fieldID = "B1";

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                Thread t = new Thread(new Runnable() {
                    public void run() {
                        Vector<String> tradingDayList = Util.getTradingDay();
                        String currentDate = null;
                        if (tradingDayList != null) {
                            Collections.sort(tradingDayList);
                            int i = tradingDayList.size() - 6;
                            currentDate = unFormatDateStr(Util.formateDate(tradingDayList.get(i)));
                        }
                        if (screen.getTopPanel().getDateStr() != null) {
                            queryData(screen.getTopPanel().getDateStr());
                        } else {
                            queryData(currentDate);
                        }
                    }
                });
                t.start();
            }
        } else {
        }
    }

    public void reconnect() {
        setActive(false);
        setActive(true);
    }

    public void queryData(String date) {
        dataAccess.clearData();
        screen.getCommandController().subscribeBroker(fieldID, null, date, screen);
    }

    static int counter = 0;

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        if (this.isActive())
            if (obj != null) {
                if (obj instanceof QuoteQueue) {
                    dataAccess.updateData((QuoteQueue) obj);
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            // Date curDate = UpdatableClock.getClockDateTime();
                            // String timeStr = timeFormat.format((Date) curDate);
                            // updateTimeLabel.setText("<html>" + ResManager.getText("BrokerTransScreen.Remark") + "<b>"
                            // + timeStr + "</b>");
                            // model.fireTableDataChanged();
                            long currentTimeMill = UpdatableClock.getTime();
                            Date date = new Date(currentTimeMill);
                            String timeStr = timeFormat.format((Date) date);
                            updateTimeLabel.setText("<html>" + ResManager.getText("BrokerTransScreen.Remark") + "<b>"
                                    + timeStr + "</b>");
                            model.fireTableDataChanged();
                        }
                    });
                }
            }
    }

    class SortColumnListener extends MouseAdapter {
        protected JTable m_table;

        public SortColumnListener(JTable table) {
            m_table = table;
        }

        public void mouseClicked(MouseEvent e) {
            TableColumnModel colModel = m_table.getColumnModel();
            final int columnModelIndex = colModel.getColumnIndexAtX(e.getX());
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    doMouseClick(columnModelIndex);
                    m_table.getTableHeader().repaint();
                }
            });
        }
    }

    private void doMouseClick(int columnIndex) {
        int oldOrder = dataAccess.getOrder();
        int newOrder = -1;
        switch (columnIndex) {
        case 0:
            newOrder = IndustryAnaInfo.ORDERBY_INDUSTRYAB;
            break;
        case 1:
            newOrder = IndustryAnaInfo.ORDERBY_FUNDINFLOW;
            break;
        case 2:
            return;
        case 3:
            newOrder = IndustryAnaInfo.ORDERBY_TURNOVER;
            break;
        case 4:
            newOrder = IndustryAnaInfo.ORDERBY_FIVEDAYAVGTURNOVER;
            break;
        }

        if (newOrder != -1) {
            if (newOrder == oldOrder) {
                dataAccess.setAsc(!dataAccess.isAsc());
            } else {
                dataAccess.setOrder(newOrder);
                dataAccess.setAsc(false);
            }
            dataAccess.setLang(ResManager.getLanguage());
            dataAccess.reOrder();
            model.fireTableDataChanged();
        }
    }

    public static void main(String[] args) {
        Util.testPanel(new BrokerTransAnaTablePanel(null), 767, 479);
    }

    public void changeDate(String date) {
        if (this.isActive()) {
            queryData(date);
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    model.fireTableDataChanged();
                }
            });
        }
    }

    public void setColor() {
        renderer.setColor();
        headerRenderer.setColor();
        this.setBackground(ResManager.getColor("Row_BG2"));
        updateTimeLabel.setBackground(ResManager.getColor("Row_BG2"));
        updateTimeLabel.setForeground(ResManager.getColor("TextColor"));
        model.fireTableStructureChanged();
    }

    public void setFont() {
        renderer.setFont();
        headerRenderer.setFont();
        updateTimeLabel.setBaseFont(ResManager.getFont("BrokerTransScreen.Industry.IndustryName"));
    }

    public void setText() {
        model.setText();
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                model.fireTableRowsUpdated(-1, -1);
                setTableColumnWidth();
                dataAccess.setLang(ResManager.getLanguage());
                dataAccess.reOrder();
                model.fireTableDataChanged();
            }
        });
    }

    private String unFormatDateStr(String date) {
        String[] strs = date.split("/");
        String newDateStr = strs[2] + strs[0] + strs[1];
        return newDateStr;
    }

}
