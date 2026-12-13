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
import javax.swing.SwingConstants;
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

public class ForexPanel extends JPanel {
    private IQScrollPane scrollPane_Top;
    private JPanel mockPanel = new JPanel();// only for layout purpose
    private IQScrollPane scrollPane_Bottom;
    private IQLabel cornerLabel_Top;
    private IQLabel cornerLabel_Bottom;
    private IQTable dataTable_Top;
    private IQTable dataTable_Bottom;

    private ForexTableModel model_Top = new ForexTableModel();
    private ForexTableCellRender render_Top = new ForexTableCellRender();
    private ForexDataAccess dataAccess_Top = new ForexDataAccess();

    private ForexTableModel model_Bottom = new ForexTableModel(false);

    // private ForexTableCellRender render_Bottom = new ForexTableCellRender(false);
    private ForexTableCellRender render_Bottom = new ForexTableCellRender();
    private ForexDataAccess dataAccess_Bottom = new ForexDataAccess();

    private List<String> fieldIdList_Top = new ArrayList<String>();
    private List<String> fieldIdList_Bottom = new ArrayList<String>();
    private Screen screen;
    private boolean isActive = false;

    private IQLabel disclaimerLabel;

    public ForexPanel(Screen screen) {
        this.screen = screen;
        this.creatGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.configFieldID();
    }

    private void creatGUI() {
        model_Top.setDataAccess(dataAccess_Top);
        render_Top.setDataAccess(dataAccess_Top);

        model_Bottom.setDataAccess(dataAccess_Bottom);
        render_Bottom.setDataAccess(dataAccess_Bottom);

        dataTable_Top = new IQTable();
        dataTable_Top.setRowHeight(25);
        dataTable_Top.setModel(model_Top);
        dataTable_Top.setDefaultRenderer(Object.class, render_Top);
        dataTable_Top.setRowSelectionAllowed(false);
        dataTable_Top.setShowGrid(false);
        dataTable_Top.setIntercellSpacing(new Dimension(0, 0));
        // dataTable.setShowGrid(true);
        // dataTable.setIntercellSpacing(new Dimension(1, 1));

        dataTable_Bottom = new IQTable();
        dataTable_Bottom.setRowHeight(25);
        dataTable_Bottom.setModel(model_Bottom);
        dataTable_Bottom.setDefaultRenderer(Object.class, render_Bottom);
        dataTable_Bottom.setRowSelectionAllowed(false);
        dataTable_Bottom.setShowGrid(false);
        dataTable_Bottom.setIntercellSpacing(new Dimension(0, 0));

        this.setColumnWidth();

        JTableHeader th_Top = dataTable_Top.getTableHeader();
        th_Top.setResizingAllowed(false);
        th_Top.setReorderingAllowed(false);
        th_Top.setDefaultRenderer(render_Top);

        JTableHeader th_bottom = dataTable_Bottom.getTableHeader();
        th_bottom.setResizingAllowed(false);
        th_bottom.setReorderingAllowed(false);
        th_bottom.setDefaultRenderer(render_Bottom);

        cornerLabel_Top = new IQLabel();
        cornerLabel_Top.setOpaque(true);
        scrollPane_Top = new IQScrollPane();
        scrollPane_Top.getViewport().add(dataTable_Top, null);
        scrollPane_Top.setCorner(JScrollPane.UPPER_RIGHT_CORNER, cornerLabel_Top);
        scrollPane_Top.setBorder(BorderFactory.createEmptyBorder());

        cornerLabel_Bottom = new IQLabel();
        cornerLabel_Bottom.setOpaque(true);
        scrollPane_Bottom = new IQScrollPane();
        scrollPane_Bottom.getViewport().add(dataTable_Bottom, null);
        scrollPane_Bottom.setCorner(JScrollPane.UPPER_RIGHT_CORNER, cornerLabel_Bottom);
        scrollPane_Bottom.setBorder(BorderFactory.createEmptyBorder());

        // this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        // modified by Stephen on 14/5/2013 for add Forex screen's disclaimer and 21row x 25 = 525
        double height = 525;
        this
                .setLayout(new TableLayout(new double[][] { { TableLayout.FILL },
                        { TableLayout.FILL, TableLayout.FILL, } }));

        this.add(scrollPane_Top, "0, 0");
        this.add(mockPanel, "0, 1");

        mockPanel.setLayout(new TableLayout(new double[][] { { TableLayout.FILL },
                { TableLayout.FILL, 25 * 2 / height } }));

        // modified by Stephen on 14/5/2013 for add Forex screen's disclaimer
        disclaimerLabel = new IQLabel();
        disclaimerLabel.setVerticalAlignment(SwingConstants.TOP);
        mockPanel.add(disclaimerLabel, "0,1");

        mockPanel.add(scrollPane_Bottom, "0,0");

    }

    private void configFieldID() {
        // fieldIdList.add(ResManager.getFieldID("nameEng"));
        // fieldIdList.add(ResManager.getFieldID("nameSChi"));
        // fieldIdList.add(ResManager.getFieldID("nameTChi"));
        fieldIdList_Top.add(ResManager.getFieldID("bid"));
        fieldIdList_Top.add(ResManager.getFieldID("ask"));
        fieldIdList_Top.add(ResManager.getFieldID("change"));
        fieldIdList_Top.add(ResManager.getFieldID("perChange"));
        fieldIdList_Top.add(ResManager.getFieldID("high"));
        fieldIdList_Top.add(ResManager.getFieldID("low"));
        fieldIdList_Top.add(ResManager.getFieldID("Time"));

        fieldIdList_Bottom.add(ResManager.getFieldID("bid"));
        fieldIdList_Bottom.add(ResManager.getFieldID("ask"));
        fieldIdList_Bottom.add(ResManager.getFieldID("high"));
        fieldIdList_Bottom.add(ResManager.getFieldID("low"));
        fieldIdList_Bottom.add(ResManager.getFieldID("Time"));

        // Add change and % change, required by Andrew
        fieldIdList_Bottom.add(ResManager.getFieldID("change"));
        fieldIdList_Bottom.add(ResManager.getFieldID("perChange"));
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
                // List<ForexBaseInfo> forexBaseInfoList = DataLoadScreen.getForexBaseInfoList();
                // for (ForexBaseInfo info : forexBaseInfoList)
                // {
                // codeList.add(info.getCode());
                // }
                // }
                // this.changCodeList(codeList);

                screen.getCommandController().subscribeCode(
                                                            dataAccess_Top.addCodeList(DataLoadScreen
                                                                    .getForexBaseInfoList()), fieldIdList_Top, screen);

                screen.getCommandController().subscribeCode(
                                                            dataAccess_Bottom.addCodeList(DataLoadScreen
                                                                    .getCommodityBaseInfoList()), fieldIdList_Bottom,
                                                            screen);
                //
                // screen.getCommandController().subscribeCode(
                // dataAccess_Bottom.addCodeList(DataLoadScreen
                // .getForexBaseInfoList()), fieldIdList_Bottom, screen);

                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        model_Top.fireTableDataChanged();
                        model_Bottom.fireTableDataChanged();
                    }
                });

            } else {
                // this.changCodeList(new ArrayList<String>());

                screen.getCommandController().unSubscribeCode(dataAccess_Top.removeCodeList(), fieldIdList_Top, screen);
                screen.getCommandController().unSubscribeCode(dataAccess_Bottom.removeCodeList(), fieldIdList_Bottom,
                                                              screen);

                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        model_Top.fireTableDataChanged();
                        model_Bottom.fireTableDataChanged();
                    }
                });
            }
        }
    }

    public void update(DataStruct dataStruct) {
        if (dataStruct instanceof QuoteQueue) {
            // System.out.println("[Forex] update QuoteQueue");
            QuoteQueue queue = (QuoteQueue) dataStruct;
            dataAccess_Top.updateData(queue);
            dataAccess_Bottom.updateData(queue);
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    model_Top.fireTableDataChanged();
                    model_Bottom.fireTableDataChanged();
                }
            });
        }
    }

    private void changCodeList(List<String> codeList) {
        List<String>[] codeArray = dataAccess_Top.changeCodeList(codeList);
        if (codeArray != null) {
            List<String> removeList = codeArray[0];
            List<String> addList = codeArray[1];

            screen.getCommandController().unSubscribeCode(removeList, fieldIdList_Top, screen);
            screen.getCommandController().subscribeCode(addList, fieldIdList_Top, screen);

            screen.getCommandController().unSubscribeCode(removeList, fieldIdList_Bottom, screen);
            screen.getCommandController().subscribeCode(addList, fieldIdList_Bottom, screen);

            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    model_Top.fireTableDataChanged();
                    model_Bottom.fireTableDataChanged();
                }
            });
        }
    }

    private void setColumnWidth() {
        // Util.setColumnWidth(dataTable, new int[] { 100, 93, 116, 116, 116, 116, 116, 116, 116 });
        Util.setColumnWidth(dataTable_Top, new int[] { 108, 115, 115, 115, 115, 115, 115, 115 });
        Util.setColumnWidth(dataTable_Bottom, new int[] { 118, 105, 115, 115, 115, 115, 115, 115 });
    }

    public IQScrollPane getScrollPane() {
        return scrollPane_Top;
    }

    public void setScrollPane(IQScrollPane scrollPane) {
        this.scrollPane_Top = scrollPane;
    }

    public void setColor() {
        Color rowBGColor_1 = ResManager.getColor("RowBGColor_1");
        Color rowBGColor_2 = ResManager.getColor("RowBGColor_2");
        Color colTitleBgColor = ResManager.getColor("MktOverviewScreen.ColumeTitleBgColor");
        Color colTitleTextColor = ResManager.getColor("ColumnTitleTextColor");
        Color textColor = ResManager.getColor("TextColor");
        disclaimerLabel.setBackground(rowBGColor_2);
        disclaimerLabel.setForeground(textColor);

        scrollPane_Top.getViewport().setBackground(rowBGColor_2);
        scrollPane_Bottom.getViewport().setBackground(rowBGColor_2);
        this.setBackground(rowBGColor_2);

        render_Top.setColors(rowBGColor_2, rowBGColor_1, colTitleBgColor, colTitleTextColor, textColor);
        render_Bottom.setColors(rowBGColor_2, rowBGColor_1, colTitleBgColor, colTitleTextColor, textColor);
    }

    public void setFont() {
        Font tableHeaderFont = ResManager.getFont("MktOverview.TableHeaderNameFont");
        Font tableNameFont = ResManager.getFont("MktOverview.TableContentNameFont");
        Font tableValueFont = ResManager.getFont("MktOverview.TableContentValueFont");

        // disclaimerLabel.setBaseFont(ResManager.getFont("BrokerTransScreen.Industry.IndustryName"));
        Font remarkSmallFont = new Font(tableNameFont.getName(), Font.PLAIN, (int) (tableNameFont.getSize() * 0.95));
        disclaimerLabel.setBaseFont(remarkSmallFont);

        render_Top.setFonts(tableHeaderFont, tableNameFont, tableValueFont);
        render_Bottom.setFonts(tableHeaderFont, tableNameFont, tableValueFont);
    }

    public void setText() {
        model_Top.setText();
        model_Bottom.setText();
        // modified by Stephen on 14/5/2013 for add Forex screen's disclaimer
        disclaimerLabel.setText("  " + ResManager.getText("MktOverviewScreen.ForexDisclaimer"));
        this.setColumnWidth();
    }
}
