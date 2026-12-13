package com.etnet.ui.sector;

import static com.etnet.client.StaticConst.SCREENOPTION_NEWS_ETNETNEWS;
import static com.etnet.client.StaticConst.SCREENPARAM_OPTION;
import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.network.Sender;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.sector.bean.DTDCDataAccess;
import com.etnet.ui.sector.bean.DTDCInfo;
import com.etnet.ui.sector.dtdc.DTDCTableBodyRender;
import com.etnet.ui.sector.dtdc.DTDCTableHeadRender;
import com.etnet.ui.sector.dtdc.DTDCTableModel;
import com.etnet.ui.translog.Util;

public class DTDCPanel extends InnerPanel {
    private static final long serialVersionUID = 1L;
    private static final String RATE_CODE = "RMB";
    private static final String RATE_FIELD_ID = ResManager.getFieldID("Rate");
    private List<String> rateIdList = new ArrayList<String>();

    private Font plainFont = null;
    private Font numberFont = null;
    private JPanel topPanel = null;
    private IQLabel rateTextLabel = new IQLabel();
    private IQLabel rateLabel = new IQLabel();

    public IQScrollPane scrollPane = new IQScrollPane();
    private IQTable dtdcTable = new IQTable();
    private DTDCDataAccess dataAccess = new DTDCDataAccess();
    private DTDCTableModel model = new DTDCTableModel(dataAccess);
    private DTDCTableHeadRender headerRenderer = new DTDCTableHeadRender(dataAccess, dtdcTable);
    private DTDCTableBodyRender renderer = new DTDCTableBodyRender(dataAccess);

    private HashSet<Integer> updatedIndexSet = new HashSet<Integer>();
    private JTableHeader th;
    double autoResizeRatio = IQController.monitorRatio;

    public DTDCPanel(Screen screen, JPanel topPanel) {
        this.topPanel = topPanel;
        this.screen = screen;
        createGUI();
        dataInit();
    }

    public void createGUI() {
        double[][] size = { { UnResizableTableLayout.FILL }, { UnResizableTableLayout.FILL } };
        this.setLayout(new UnResizableTableLayout(size));
        rateTextLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        rateLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
//        topPanel.add(rateTextLabel, "4,1");
//        topPanel.add(rateLabel, "5,1");
        
        topPanel.add(rateTextLabel, "5,1,6,1");
        topPanel.add(rateLabel, "7,1");
        
        scrollPane.getViewport().add(dtdcTable);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, new JLabel());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        dtdcTable.setModel(model);

        //        dtdcTable.setRowHeight(22);
        dtdcTable.setRowHeight((int) (22 * autoResizeRatio));

        dtdcTable.setDefaultRenderer(Object.class, renderer);
        dtdcTable.setRowSelectionAllowed(false);
        dtdcTable.setShowGrid(false);
        dtdcTable.setIntercellSpacing(new Dimension(0, 0));

        //        dtdcTable.setBaseHeaderHeight(35);
        dtdcTable.setBaseHeaderHeight((int) (35 * autoResizeRatio));

        dtdcTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        setTableColumnWidth();

        th = dtdcTable.getTableHeader();
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(headerRenderer);
        th.addMouseListener(new SortColumnListener(dtdcTable));

        dtdcTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                JTable sortTable = (JTable) e.getSource();
                int row = sortTable.getSelectedRow();
                Point p = new Point(e.getX(), e.getY());
                int columnIndex = sortTable.columnAtPoint(p);
                DTDCInfo info = dataAccess.get(row);
                if (info != null) {
                    if (columnIndex == 9) {
                        TableColumnModel colModel = sortTable.getColumnModel();
                        int countWidth = 0;
                        for (int i = 0; i < colModel.getColumnCount(); i++) {
                            int columnWidth = colModel.getColumn(i).getWidth();
                            if (i < columnIndex)
                                countWidth += columnWidth;
                        }
                        double ratio = (p.getX() - countWidth) / 65;
                        int imageIndex = renderer.getClickedImage(ratio);
                        if (imageIndex != -1) {
                            if (imageIndex == 0) {
                                Map map = IQController.putCode(IQClient.NEWS_ID, info.getCode());
                                map.put(SCREENPARAM_OPTION, SCREENOPTION_NEWS_ETNETNEWS);
                                IQController.getInstance().userPressedMenuitem(IQClient.NEWS_ID, map);
                            } else if (imageIndex == 1) {
                                IQController.getInstance().userPressedMenuitem(
                                                                               IQClient.CHART_ID,
                                                                               IQController.putCode(IQClient.CHART_ID,
                                                                                                    info.getCode()));
                            } else if (imageIndex == 2) {
                                IQController.getInstance()
                                        .userPressedMenuitem(
                                                             IQClient.COMPANY_INFO_ID,
                                                             IQController.putCode(IQClient.COMPANY_INFO_ID, info
                                                                     .getCode()));
                            }
                            return;
                        }
                    }

                    if (e.getClickCount() == 2) {
                        int col = dtdcTable.getSelectedColumn();
                        if (col == 0 || col == 1 || col == 2) {
                            int iqMode = IQController.getInstance().getIQMode();
                            int funcId;

                            if (iqMode == IQClient.FIQ_MODE) {
                                funcId = IQClient.SINGLE_QUOTE_ID;
                            } else {
                                funcId = IQClient.MED_SINGLE_QUOTE_ID;
                            }
                            String codeStr = info.getCode();
                            if (col == 2) {
                                codeStr = info.getCnyCode();
                            }
                            IQClient.getInstance().getIqController().userPressedMenuitem(
                                                                                         funcId,
                                                                                         IQController.putCode(funcId,
                                                                                                              codeStr));
                        }
                        return;
                    }
                    dataAccess.setCurrSelectedCode(info.getCode(), dtdcTable.getSelectedColumn());
                    model.fireTableDataChanged();
                }
            }
        });

        this.add(scrollPane, "0,0");
    }

    private void setTableColumnWidth() {
        // Util.setColumnWidth(dtdcTable, new int[] { 135, 60, 100, 103, 103, 105, 110, 100, 100, 65 });
        //Util.setColumnWidth(dtdcTable, new int[] { 110, 60, 65, 85, 70, 95, 100, 100, 100, 65 });
        //        Util.setColumnWidth(dtdcTable, new int[] { 125, 60, 65, 85, 70, 95, 85, 100, 100, 65 });
        Util.setColumnWidthbyRatio(dtdcTable, new int[] { 125, 60, 65, 85, 95, 95, 85, 100, 100, 85 }, autoResizeRatio);
    }

    private ArrayList<String> fieldIds = new ArrayList<String>();
    private ArrayList<String> ashareFieldIds = new ArrayList<String>();
    private List<String> codeList = new ArrayList<String>();
    private List<String> ashareCodeList = new ArrayList<String>();

    public void dataInit() {
        fieldIds.add(ResManager.getFieldID("code"));
        fieldIds.add(ResManager.getFieldID("nameTChi"));
        fieldIds.add(ResManager.getFieldID("nameSChi"));
        fieldIds.add(ResManager.getFieldID("nameEng"));
        fieldIds.add(ResManager.getFieldID("nominal"));
        fieldIds.add(ResManager.getFieldID("turnover"));
        fieldIds.add(ResManager.getFieldID("volume"));
        fieldIds.add(ResManager.getFieldID("change"));

        ashareFieldIds.add(ResManager.getFieldID("nominal"));
        ashareFieldIds.add(ResManager.getFieldID("turnover"));
        ashareFieldIds.add(ResManager.getFieldID("volume"));
        ashareFieldIds.add(ResManager.getFieldID("change"));

        rateIdList.add(RATE_FIELD_ID);
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                codeList = DataLoadScreen.getDTDCCodeList();
                ashareCodeList = DataLoadScreen.getDTDCACodeList();
                dataAccess.changeCode(codeList);
                regFieldsToScreen(codeList, fieldIds);
                regFieldsToScreen(ashareCodeList, ashareFieldIds);

                screen.getCommandController().subscribeCode(RATE_CODE, RATE_FIELD_ID, screen, Sender.COMMAND_ADD_BOTH);
            } else {
                inactive();
            }
        }
    }

    private void regFieldsToScreen(List<String> codeList, List<String> fieldIds) {
        screen.getCommandController().subscribeCode(codeList, fieldIds, screen, Sender.COMMAND_ADD_BOTH);
    }

    private void unregFieldsToScreen(List<String> codeList, List<String> fieldIds) {
        screen.getCommandController().unSubscribeCode(codeList, fieldIds, screen);
    }

    private void inactive() {
        unregFieldsToScreen(codeList, fieldIds);
        unregFieldsToScreen(ashareCodeList, ashareFieldIds);
        List<String> unCodeList = new ArrayList<String>();
        unCodeList.add(RATE_CODE);
        List<String> unFieldList = new ArrayList<String>();
        unFieldList.add(RATE_FIELD_ID);
        screen.getCommandController().unSubscribeCode(unCodeList, unFieldList, screen);
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        if (obj instanceof QuoteQueue) {
            QuoteQueue queue = (QuoteQueue) obj;
            this.updateRate(queue);
            synchronized (updatedIndexSet) {
                dataAccess.updateData(queue);
            }
            model.fireTableDataChanged();
        }
    }

    private double convRate;

    public void updateRate(DataStruct obj) {
        boolean needRecal = false;
        if (obj instanceof QuoteQueue) {
            QuoteQueue queue = (QuoteQueue) obj;
            QuoteStruct struct = null;
            String code = null;

            for (int i = 0; i < queue.size(); i++) {
                struct = queue.getStruct(i);
                code = struct.getCode();
                if (code.equals(RATE_CODE)) {
                    String txt = (String) struct.getFieldValueMap().get(RATE_FIELD_ID);
                    Double rate = Util.parseRate_Chris(txt);
                    if (null != rate) {
                        rateLabel.setText(Util.priceFormat(1 / rate, 4));
                        convRate = 1 / rate;
                        dataAccess.setRate(convRate);
                        needRecal = true;
                    }
                }
            }
            if (needRecal) {
                dataAccess.reCalByRate();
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
                }
            });
            m_table.getTableHeader().repaint();
        }
    }

    private int sortCol = 1;

    public void setSortCol(int sortCol) {
        if (this.sortCol == sortCol) {
            dataAccess.changeSortAD(sortCol);
        } else {
            this.sortCol = sortCol;
            dataAccess.sortType = sortCol;
        }
        dataAccess.sort();
        model.fireTableDataChanged();
    }

    private synchronized void doMouseClick(int columnIndex) {
        if (columnIndex != 10 && columnIndex != 8 && columnIndex != 9) {
            setSortCol(columnIndex);
            th.repaint();
            model.fireTableDataChanged();
        }
    }

    public void setColor() {
        rateTextLabel.setForeground(ResManager.getColor("rateTextLabelColor"));
        rateLabel.setForeground(ResManager.getColor("rateLabelColor"));

        headerRenderer.setColor();
        renderer.setColor();
        scrollPane.getViewport().setBackground(ResManager.getColor("BackgroundColour"));

        dtdcTable.getTableHeader().setBackground(ResManager.getColor("BackgroundColour"));
        
        model.fireTableDataChanged();
    }

    public void setFont() {
        plainFont = ResManager.getFont("SectorScreen.AHSharePanel.plainFont", autoResizeRatio);
        numberFont = ResManager.getFont("SectorScreen.AHSharePanel.numberFont", autoResizeRatio);

        rateTextLabel.setFont(plainFont);
        rateLabel.setFont(numberFont);

        headerRenderer.setFont();
        renderer.setFont();
    }

    public void setText() {
        rateTextLabel.setText(ResManager.getText("SectorScreen.HKD2RMBRatio"));
        headerRenderer.setText();
        model.setText();
        setTableColumnWidth();
    }

    public void setRateLabelVisible(boolean aFlag) {
        rateTextLabel.setVisible(aFlag);
        rateLabel.setVisible(aFlag);
    }

}
