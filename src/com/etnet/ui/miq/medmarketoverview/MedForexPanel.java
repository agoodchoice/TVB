package com.etnet.ui.miq.medmarketoverview;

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

import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.marketoverview.bean.ForexDataAccess;
import com.etnet.ui.translog.Util;

public class MedForexPanel extends JPanel {
    private IQScrollPane scrollPane;
    private IQLabel cornerLabel;
    private IQTable dataTable;

    private MedForexTableModel model = new MedForexTableModel();
    private MedForexTableCellRender render = new MedForexTableCellRender();
    private ForexDataAccess dataAccess = new ForexDataAccess();

    private List<String> fieldIdList = new ArrayList<String>();
    private Screen screen;
    private boolean isActive = false;

    public MedForexPanel(Screen screen) {
        this.screen = screen;
        this.creatGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.configFieldID();
    }

    private void creatGUI() {
        model.setDataAccess(dataAccess);
        render.setDataAccess(dataAccess);

        dataTable = new IQTable();
        dataTable.setRowHeight(15);
        dataTable.setModel(model);
        dataTable.setDefaultRenderer(Object.class, render);
        dataTable.setRowSelectionAllowed(false);
        dataTable.setShowGrid(false);
        dataTable.setIntercellSpacing(new Dimension(0, 0));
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
        fieldIdList.add(ResManager.getFieldID("bid"));
        fieldIdList.add(ResManager.getFieldID("ask"));
        fieldIdList.add(ResManager.getFieldID("change"));
        fieldIdList.add(ResManager.getFieldID("perChange"));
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
                screen.getCommandController().subscribeCode(
                                                            dataAccess.addCodeList(DataLoadScreen
                                                                    .getForexBaseInfoList()), fieldIdList, screen);
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        model.fireTableDataChanged();
                    }
                });
            } else {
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
        // Util.setColumnWidth(dataTable, new int[] { 117, 113, 115, 115, 115,
        // 115, 115, 108 });
        Util.setColumnWidth(dataTable, new int[] { 160, 82, 105, 115, 115, 115, 115, 108 });

    }

    public IQScrollPane getScrollPane() {
        return scrollPane;
    }

    public void setScrollPane(IQScrollPane scrollPane) {
        this.scrollPane = scrollPane;
    }

    public void setColor() {
        Color rowBGColor_1 = ResManager.getColor("RowBGColor_1");
        Color rowBGColor_2 = ResManager.getColor("RowBGColor_2");
        Color colTitleBgColor = ResManager.getColor("MktOverviewScreen.ColumeTitleBgColor");
        Color colTitleTextColor = ResManager.getColor("ColumnTitleTextColor");
        Color textColor = ResManager.getColor("TextColor");
        render.setColors(rowBGColor_2, rowBGColor_1, colTitleBgColor, colTitleTextColor, textColor);
    }

    public void setFont() {
        Font tableHeaderFont = ResManager.getFont("MiqMktOverViewScreen.ForexIndex.TableHeaderNameFont");
        Font tableNameFont = ResManager.getFont("MiqMktOverViewScreen.ForexIndex.TableContentNameFont");
        Font tableValueFont = ResManager.getFont("MiqMktOverViewScreen.ForexIndex.tableValueFont");
        render.setFonts(tableHeaderFont, tableNameFont, tableValueFont);
    }

    public void setText() {
        model.setText();
        this.setColumnWidth();
    }
}
