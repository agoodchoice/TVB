package com.etnet.ui.miq.medmarketoverview;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.JTableHeader;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.marketoverview.bean.IndexDataAccess;
import com.etnet.ui.translog.Util;

public class MedLocalIndexPanel extends JPanel {
    private static final String SUMMARY_CODE_AOI = "HSIS.AOI";
    private static final String SUMMARY_CODE_GEI = "HSIS.GEI";
    private static final String SUMMARY_FIELD_ID_TURNOVER = ResManager.getFieldID("turnover");
    private List<String> summaryCodeList = new ArrayList<String>();
    private List<String> summaryFieldIdList = new ArrayList<String>();

    private JPanel summaryInfoPanel;
    private IQLabel aoiTurnoverName;
    private IQLabel aoiTurnoverValue;
    private IQLabel geiTurnoverName;
    private IQLabel geiTurnoverValue;

    private IQScrollPane scrollPane;
    private IQLabel cornerLabel;
    private IQTable dataTable;

    private MedIndexTableModel model = new MedIndexTableModel(true);
    private MedIndexTableCellRender render = new MedIndexTableCellRender();
    private IndexDataAccess dataAccess = new IndexDataAccess();
    private List<String> fieldIdList = new ArrayList<String>();

    private Screen screen;
    private boolean isActive = false;

    public MedLocalIndexPanel(Screen screen) {
        this.screen = screen;
        this.creatGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.configFieldID();
    }

    private void creatGUI() {
        summaryInfoPanel = this.createSummaryInfoPanel();

        model.setDataAccess(dataAccess);
        render.setDataAccess(dataAccess);

        dataTable = new IQTable();
        dataTable.setRowHeight(15);
        dataTable.setModel(model);
        dataTable.setDefaultRenderer(Object.class, render);
        dataTable.setRowSelectionAllowed(false);
        dataTable.setShowGrid(false);
        dataTable.setIntercellSpacing(new Dimension(0, 0));
        dataTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                JTable sortTable = (JTable) e.getSource();
                Point p = new Point(e.getX(), e.getY());
                int columnIndex = sortTable.columnAtPoint(p);
                int row = dataTable.getSelectedRow();
                if (columnIndex == 0) {
                    Map map = IQController.getInstance().getParamMap(IQClient.SECTOR_ID);
                    map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_SECTOR_INDEXCONSTITUENT);
                    if (row == 0) {
                        map.put(StaticConst.SCREENPARAM_CODE, "HSI");
                        IQController.getInstance().userPressedMenuitem(IQClient.SECTOR_ID, map);
                    } else if (row == 5) {
                        map.put(StaticConst.SCREENPARAM_CODE, "CEI");
                        IQController.getInstance().userPressedMenuitem(IQClient.SECTOR_ID, map);
                    } else if (row == 6) {
                        map.put(StaticConst.SCREENPARAM_CODE, "CCI");
                        IQController.getInstance().userPressedMenuitem(IQClient.SECTOR_ID, map);
                    } else if (row == 7) {
                        map.put(StaticConst.SCREENPARAM_CODE, "MLH");
                        IQController.getInstance().userPressedMenuitem(IQClient.SECTOR_ID, map);
                    }
                }
            }
        });
        this.setColumnWidth();

        JTableHeader th = dataTable.getTableHeader();
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(render);

        cornerLabel = new IQLabel();
        cornerLabel.setOpaque(true);
        scrollPane = new IQScrollPane();
        scrollPane.getViewport().add(dataTable, null);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, cornerLabel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        final double BH = (double) (590 - 40);
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { 27 / BH, TableLayout.FILL } }));
        this.add(scrollPane, "0, 0, 0, 1");
    }

    private JPanel createSummaryInfoPanel() {
        aoiTurnoverName = new IQLabel();// Main Board Total Turnover
        aoiTurnoverValue = new IQLabel();
        geiTurnoverName = new IQLabel();
        geiTurnoverValue = new IQLabel();
        final double BH = 890D;
        JPanel panel = new JPanel(new TableLayout(new double[][] {
                { 5 / BH, 160 / BH, 150 / BH, 160 / BH, TableLayout.FILL }, { TableLayout.FILL } }));
        panel.add(aoiTurnoverName, "1, 0");
        panel.add(aoiTurnoverValue, "2, 0");
        panel.add(geiTurnoverName, "3, 0");
        panel.add(geiTurnoverValue, "4, 0");
        return panel;
    }

    private void configFieldID() {
        fieldIdList.add(ResManager.getFieldID("code"));
        fieldIdList.add(ResManager.getFieldID("nominal"));
        fieldIdList.add(ResManager.getFieldID("change"));
        fieldIdList.add(ResManager.getFieldID("perChange"));
        fieldIdList.add(ResManager.getFieldID("turnover"));
        fieldIdList.add(ResManager.getFieldID("close"));
        fieldIdList.add(ResManager.getFieldID("high"));
        fieldIdList.add(ResManager.getFieldID("low"));

        summaryCodeList.add(MedLocalIndexPanel.SUMMARY_CODE_AOI);
        summaryCodeList.add(MedLocalIndexPanel.SUMMARY_CODE_GEI);
        summaryFieldIdList.add(MedLocalIndexPanel.SUMMARY_FIELD_ID_TURNOVER);
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {

                screen.getCommandController().subscribeCode(
                                                            dataAccess.addCodeList(DataLoadScreen
                                                                    .getLocalIndexBaseInfoList()), fieldIdList, screen);
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        model.setText();
                        setColumnWidth();
                        model.fireTableDataChanged();
                    }
                });

                screen.getCommandController().subscribeCode(summaryCodeList, summaryFieldIdList, screen);
            } else {
                screen.getCommandController().unSubscribeCode(dataAccess.removeCodeList(), fieldIdList, screen);
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        model.fireTableDataChanged();
                    }
                });

                screen.getCommandController().unSubscribeCode(summaryCodeList, summaryFieldIdList, screen);
            }
        }
    }

    private void updateSummaryInfo(QuoteQueue queue) {
        if (queue != null) {

            for (int i = 0; i < queue.size(); i++) {
                QuoteStruct struct = queue.getStruct(i);
                if (struct != null) {
                    Map<String, Object> map = struct.getFieldValueMap();
                    String code = struct.getCode();
                    Long turnover = null;
                    Object obj = null;
                    if (code.equalsIgnoreCase(MedLocalIndexPanel.SUMMARY_CODE_AOI)) {
                        obj = map.get(ResManager.getFieldID("turnover"));
                        if (obj != null) {
                            turnover = (Long) obj;
                            aoiTurnoverValue.setText(Util.bigNumVolumeFormat(turnover));
                        }

                    } else if (code.equalsIgnoreCase(MedLocalIndexPanel.SUMMARY_CODE_GEI)) {
                        obj = map.get(ResManager.getFieldID("turnover"));
                        if (obj != null) {
                            turnover = (Long) obj;
                            geiTurnoverValue.setText(Util.bigNumVolumeFormat(turnover));
                        }
                    }
                }
            }
        }
    }

    public void update(DataStruct dataStruct) {
        if (dataStruct instanceof QuoteQueue) {
            QuoteQueue queue = (QuoteQueue) dataStruct;
            this.updateSummaryInfo(queue);
            dataAccess.updateData(queue);
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    model.fireTableDataChanged();
                }
            });
        }
    }

    private void changCodeList(List<String> codeList) {
        List<String>[] codeArray = dataAccess.changeCodeList(codeList);
        if (codeArray != null) {
            List<String> removeList = codeArray[0];
            List<String> addList = codeArray[1];

            screen.getCommandController().unSubscribeCode(removeList, fieldIdList, screen);
            screen.getCommandController().subscribeCode(addList, fieldIdList, screen);

            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    model.fireTableDataChanged();
                }
            });
        }
    }

    private void setColumnWidth() {
        // Util.setColumnWidth(dataTable, new int[] { 225, 90, 68, 63, 77, 77, 80, 80, 130 });
        // Edit by Stephen
        Util.setColumnWidth(dataTable, new int[] { 217, 92, 68, 69, 77, 77, 80, 80, 130 });
    }

    public IQScrollPane getScrollPane() {
        return scrollPane;
    }

    public void setScrollPane(IQScrollPane scrollPane) {
        this.scrollPane = scrollPane;
    }

    public void setColor() {
        // Color priceUpColor = ResManager.getColor("PriceUpColor");
        // Color priceDnColor = ResManager.getColor("PriceDnColor");
        Color priceUpColor = ResManager.getColor(StaticConst.COLOR_UP);
        Color priceDnColor = ResManager.getColor(StaticConst.COLOR_DOWN);
        Color rowBGColor_1 = ResManager.getColor("RowBGColor_1");
        Color rowBGColor_2 = ResManager.getColor("RowBGColor_2");
        Color colTitleBgColor = ResManager.getColor("MktOverviewScreen.ColumeTitleBgColor");
        Color colTitleTextColor = ResManager.getColor("ColumnTitleTextColor");
        Color typeHeaderBGColor = ResManager.getColor("MktOverviewScreen.typeHeaderBgColor");
        Color typeHeaderFgColor = ResManager.getColor("MktOverviewScreen.typeHeaderfgColor");
        Color textColor = ResManager.getColor("TextColor");
        Color highlightTextColor = ResManager.getColor("CodeHyperlinkColor");

        aoiTurnoverName.setForeground(ResManager.getColor("MktOverviewScreen.SummaryFgColor"));
        aoiTurnoverValue.setForeground(ResManager.getColor("MktOverviewScreen.SummaryFgColor"));
        geiTurnoverName.setForeground(ResManager.getColor("MktOverviewScreen.SummaryFgColor"));
        geiTurnoverValue.setForeground(ResManager.getColor("MktOverviewScreen.SummaryFgColor"));

        summaryInfoPanel.setBackground(ResManager.getColor("SummaryBGMTColor"));
        cornerLabel.setBackground(colTitleBgColor);
        render.setColors(rowBGColor_2, rowBGColor_1, colTitleBgColor, colTitleTextColor, textColor, typeHeaderBGColor,
                         typeHeaderFgColor, highlightTextColor, priceUpColor, priceDnColor);
    }

    public void setFont() {
        Font titleBarSmallFont = ResManager.getFont("MiqMktOverViewScreen.LocalIndex.TitleBarSmallFont");
        Font titleBarNumValueFont = ResManager.getFont("MiqMktOverViewScreen.LocalIndex.TitleBarNumValueFont");
        Font tableHeaderFont = ResManager.getFont("MiqMktOverViewScreen.LocalIndex.TableHeaderFont");
        Font tableNameFont = ResManager.getFont("MiqMktOverViewScreen.LocalIndex.TableNameFont");
        Font tableValueFont = ResManager.getFont("MiqMktOverViewScreen.LocalIndex.TableContentValueFont");
        Font barFont = ResManager.getFont("MiqMktOverViewScreen.LocalIndex.BarFont");

        render.setFonts(tableHeaderFont, tableNameFont, tableValueFont, barFont);

        aoiTurnoverName.setBaseFont(titleBarSmallFont);
        geiTurnoverName.setBaseFont(titleBarSmallFont);
        aoiTurnoverValue.setBaseFont(titleBarNumValueFont);
        geiTurnoverValue.setBaseFont(titleBarNumValueFont);
    }

    public void setText() {
        aoiTurnoverName.setText(ResManager.getText("MktOverviewScreen.Turnover_AOI"));
        geiTurnoverName.setText(ResManager.getText("MktOverviewScreen.Turnover_GEI"));

        model.setText();
        this.setColumnWidth();
    }
}
