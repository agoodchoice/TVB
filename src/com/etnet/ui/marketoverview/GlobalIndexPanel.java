package com.etnet.ui.marketoverview;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.table.JTableHeader;

import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.marketoverview.bean.IndexDataAccess;
import com.etnet.ui.translog.Util;

public class GlobalIndexPanel extends JPanel {
    private IQScrollPane scrollPane;
    private IQLabel cornerLabel;
    private IQTable dataTable;

    private IndexTableModel model = new IndexTableModel(false);
    private IndexTableCellRender render = new IndexTableCellRender();
    private IndexDataAccess dataAccess = new IndexDataAccess();

    private List<String> fieldIdList = new ArrayList<String>();
    private Screen screen;
    private boolean isActive = false;

    public GlobalIndexPanel(Screen screen) {
        this.screen = screen;
        this.creatGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.configFieldID();
        // Edit by Stephen
        render.setMarketIndexType("Global");
    }

    private void creatGUI() {
        model.setDataAccess(dataAccess);
        render.setDataAccess(dataAccess);

        dataTable = new IQTable();
        dataTable.setRowHeight(25);
        dataTable.setModel(model);
        dataTable.setDefaultRenderer(Object.class, render);
        dataTable.setRowSelectionAllowed(false);
        dataTable.setShowGrid(false);
        dataTable.setIntercellSpacing(new Dimension(0, 0));
        // dataTable.setShowGrid(true);
        // dataTable.setIntercellSpacing(new Dimension(1, 1));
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

        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(scrollPane, "0, 0");
    }

    private void configFieldID() {
        fieldIdList.add(ResManager.getFieldID("code"));
        // fieldIdList.add(ResManager.getFieldID("nameTChi"));
        fieldIdList.add(ResManager.getFieldID("nominal"));
        fieldIdList.add(ResManager.getFieldID("change"));
        fieldIdList.add(ResManager.getFieldID("perChange"));
        fieldIdList.add(ResManager.getFieldID("turnover"));
        fieldIdList.add(ResManager.getFieldID("close"));
        fieldIdList.add(ResManager.getFieldID("high"));
        fieldIdList.add(ResManager.getFieldID("low"));
        fieldIdList.add(ResManager.getFieldID("Time"));
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                // if (codeList == null)
                // {
                // codeList = new ArrayList<String>();
                // List<IndexBaseInfo> forexBaseInfoList = DataLoadScreen.getGlobalIndexBaseInfoList();
                // for (IndexBaseInfo info : forexBaseInfoList)
                // {
                // codeList.add(info.getCode());
                // }
                // }
                // this.changCodeList(codeList);

                screen.getCommandController()
                        .subscribeCode(dataAccess.addCodeList(DataLoadScreen.getGlobalIndexBaseInfoList()),
                                       fieldIdList, screen);
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        model.setText();
                        setColumnWidth();
                        model.fireTableDataChanged();
                    }
                });
            } else {
                // this.changCodeList(new ArrayList<String>());

                screen.getCommandController().unSubscribeCode(dataAccess.removeCodeList(), fieldIdList, screen);
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        model.fireTableDataChanged();
                    }
                });
            }
        }
    }

    public void update(DataStruct dataStruct) {
        if (dataStruct instanceof QuoteQueue) {
            // System.out.println("update QuoteQueue");
            QuoteQueue queue = (QuoteQueue) dataStruct;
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
        Util.setColumnWidth(dataTable, new int[] { 220, 100, 93, 93, 110, 100, 100, 94 });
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

        cornerLabel.setBackground(colTitleBgColor);
        render.setColors(rowBGColor_2, rowBGColor_1, colTitleBgColor, colTitleTextColor, textColor, typeHeaderBGColor,
                         typeHeaderFgColor, highlightTextColor, priceUpColor, priceDnColor);
    }

    public void setFont() {
        Font tableHeaderFont = ResManager.getFont("MktOverview.TableHeaderNameFont");
        Font tableNameFont = ResManager.getFont("MktOverview.TableContentNameFont");
        Font tableValueFont = ResManager.getFont("MktOverview.TableContentValueFont");
        Font barFont = ResManager.getFont("WarCBBCTurnoverBarFont");
        render.setFonts(tableHeaderFont, tableNameFont, tableValueFont, barFont);
    }

    public void setText() {
        model.setText();
        this.setColumnWidth();
    }
}
