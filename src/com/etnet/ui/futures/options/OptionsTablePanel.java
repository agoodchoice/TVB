package com.etnet.ui.futures.options;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Rectangle;
import java.lang.reflect.InvocationTargetException;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.JTableHeader;

import com.etnet.client.IQClient;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.futures.options.bean.OptionsDataAccess;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.Formatter;

public class OptionsTablePanel extends InnerPanel {
    private static final long serialVersionUID = 1L;
    Screen screen;
    boolean result = true;

    public OptionsTablePanel(Screen screen) {
        this.screen = screen;
        createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    IQLabel callTextLabel = new IQLabel();
    IQLabel putTextLabel = new IQLabel();
    IQLabel centerBlankLabel = new IQLabel();
    JPanel bottomPanel = new JPanel();
    IQLabel bottom00 = new IQLabel();
    IQLabel bottom10 = new IQLabel();
    IQLabel bottom20 = new IQLabel();
    IQLabel bottom30 = new IQLabel();
    IQLabel bottom50 = new IQLabel();
    IQLabel bottom70 = new IQLabel();
    IQLabel bottom110 = new IQLabel();
    IQLabel bottom120 = new IQLabel();
    IQLabel bottom130 = new IQLabel();
    IQLabel bottom140 = new IQLabel();

    IQLabel bottom01 = new IQLabel();
    IQLabel bottom11 = new IQLabel();
    IQLabel bottom21 = new IQLabel();
    IQLabel bottom31 = new IQLabel();
    IQLabel bottom51 = new IQLabel();
    IQLabel bottom71 = new IQLabel();
    IQLabel bottom111 = new IQLabel();
    IQLabel bottom121 = new IQLabel();
    IQLabel bottom131 = new IQLabel();
    IQLabel bottom141 = new IQLabel();

    IQLabel label = new IQLabel();
    private IQTable table = new IQTable() {

        @Override
        public Dimension getPreferredSize() {
            Dimension origPreferedSize = super.getPreferredSize();
            if (screen.isBelongToFIQ()) {
                return origPreferedSize;
            }
            return new Dimension((int) (origPreferedSize.width * TableLayout.miqXRatio),
                    (int) (origPreferedSize.height * TableLayout.miqYRatio));
        }

        protected JTableHeader createDefaultTableHeader() {
            return new JTableHeader(columnModel) {
                public Dimension getPreferredSize() {
                    Dimension origPreferedSize = super.getPreferredSize();
                    if (screen.isBelongToFIQ()) {
                        return origPreferedSize;
                    }
                    return new Dimension((int) (origPreferedSize.width * TableLayout.miqXRatio),
                            (int) (origPreferedSize.height * TableLayout.miqYRatio));
                };
            };
        };
    };
    IQScrollPane scrollPane = new IQScrollPane();
    OptionsTableCellRenderer renderer = new OptionsTableCellRenderer();
    OptionsTableCellRendererEx rendererEx = new OptionsTableCellRendererEx();
    OptionsTableModelEx modelEx = new OptionsTableModelEx();
    OptionsTableModel model = new OptionsTableModel();

    public void createGUI() {
        double height = 555;
        double width = 890d;
        // double[][] size = { { 404 / width, 64 / width, 404 / width, 18 / width },
        // { 31 / height, 490 / height, 34 / height } };
        double[][] size = { { 404 / width, 64 / width, 404 / width, 18 / width },
                { 25 / height, 496 / height, 34 / height } };
        double bottomheight = 34;
        double[][] bottomsize = {
                { 54 / width, 68 / width, TableLayout.FILL, 50 / width, 54 / width, 54 / width, 58 / width, 64 / width,
                        58 / width, 54 / width, 54 / width, 58 / width, 68 / width, 58 / width, 64 / width, 17 },
                { 17 / bottomheight, 17 / bottomheight } };
        // Util.setColumnWidth(table, new int[] { 54, 68, 58, 58, 54, 54, 58, 64, 58, 54, 54, 58, 68, 58, 64 });
        bottomPanel.setLayout(new TableLayout(bottomsize));
        this.setLayout(new TableLayout(size));
        this.add(callTextLabel, "0,0");
        this.add(centerBlankLabel, "1,0");
        this.add(putTextLabel, "2,0");
        this.add(scrollPane, "0,1,3,1");
        this.add(bottomPanel, "0,2,3,2");

        bottom00.setHorizontalAlignment(SwingConstants.RIGHT);
        bottom10.setHorizontalAlignment(SwingConstants.RIGHT);
        bottom20.setHorizontalAlignment(SwingConstants.RIGHT);
        bottom30.setHorizontalAlignment(SwingConstants.RIGHT);
        bottom50.setHorizontalAlignment(SwingConstants.RIGHT);
        bottom70.setHorizontalAlignment(SwingConstants.RIGHT);
        bottom110.setHorizontalAlignment(SwingConstants.RIGHT);
        bottom120.setHorizontalAlignment(SwingConstants.RIGHT);
        bottom130.setHorizontalAlignment(SwingConstants.RIGHT);
        bottom140.setHorizontalAlignment(SwingConstants.RIGHT);

        bottom01.setHorizontalAlignment(SwingConstants.RIGHT);
        bottom11.setHorizontalAlignment(SwingConstants.RIGHT);
        bottom21.setHorizontalAlignment(SwingConstants.RIGHT);
        bottom31.setHorizontalAlignment(SwingConstants.RIGHT);
        bottom51.setHorizontalAlignment(SwingConstants.RIGHT);
        bottom71.setHorizontalAlignment(SwingConstants.RIGHT);
        bottom111.setHorizontalAlignment(SwingConstants.RIGHT);
        bottom121.setHorizontalAlignment(SwingConstants.RIGHT);
        bottom131.setHorizontalAlignment(SwingConstants.RIGHT);
        bottom141.setHorizontalAlignment(SwingConstants.RIGHT);

        bottomPanel.add(bottom00, "0,0");
        bottomPanel.add(bottom10, "1,0");
        bottomPanel.add(bottom20, "2,0");
        bottomPanel.add(bottom30, "3,0,4,0");
        bottomPanel.add(bottom50, "5,0,7,0");
        bottomPanel.add(bottom70, "8,0");
        bottomPanel.add(bottom110, "10,0,11,0");
        bottomPanel.add(bottom120, "12,0");
        bottomPanel.add(bottom130, "13,0");
        bottomPanel.add(bottom140, "14,0");

        bottomPanel.add(bottom01, "0,1");
        bottomPanel.add(bottom11, "1,1");
        bottomPanel.add(bottom21, "2,1");
        bottomPanel.add(bottom31, "3,1,4,1");

        bottomPanel.add(bottom51, "5,1,7,1");
        bottomPanel.add(bottom71, "8,1");
        bottomPanel.add(bottom111, "10,1,11,1");
        bottomPanel.add(bottom121, "12,1");
        bottomPanel.add(bottom131, "13,1");
        bottomPanel.add(bottom141, "14,1");

        scrollPane.getViewport().add(table);

        label.setOpaque(true);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, label);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        table.setModel(model);
        // table.setBaseRowHeight(24);
        table.setBaseRowHeight(19);
        table.setDefaultRenderer(Object.class, renderer);
        table.setRowSelectionAllowed(false);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader th = table.getTableHeader();
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(renderer);
        setTableColumnWidth();

        callTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        putTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        this.renderer.setScreen(this.screen);
    }

    private void setTableColumnWidth() {
        // Util.setColumnWidth(table, new int[] { 54, 68, 58, 58, 54, 54, 68, 64, 58, 54, 54, 58, 68, 58, 54 });
        // Util.setColumnWidth(table, new int[] { 54, 68, 58, 58, 54, 54, 58, 64, 58, 54, 54, 58, 68, 58, 64 });
        if (isBelongToFIQ()) {
            // Util.setColumnWidth(table, new int[] { 54, 68, 58, 60, 56, 56, 60, 48, 60, 56, 56, 60, 68, 58, 64 });
            if (dataAccess != null) {
                if (dataAccess.getMode() == OptionsDataAccess.STANDARDMODE) {
                    Util
                            .setColumnWidth(table, new int[] { 35, 76, 62, 62, 58, 58, 62, 58, 62, 58, 58, 62, 76, 62,
                                    35 });
                } else if (dataAccess.getMode() == OptionsDataAccess.OPENHIGHLOWMODE) {
                    Util
                            .setColumnWidth(table, new int[] { 56, 56, 56, 64, 58, 58, 64, 60, 64, 58, 58, 64, 56, 56,
                                    56 });
                } else if (dataAccess.getMode() == OptionsDataAccess.PRVCLSMODE) {
                    Util
                            .setColumnWidth(table, new int[] { 51, 75, 59, 61, 54, 54, 61, 54, 61, 54, 54, 61, 75, 59,
                                    51 });
                } else if (dataAccess.getMode() == OptionsDataAccess.PRVVOLMODE) {
                    Util
                            .setColumnWidth(table, new int[] { 43, 43, 65, 67, 63, 63, 67, 62, 67, 63, 63, 67, 40, 65,
                                    46 });
                } else if (dataAccess.getMode() == OptionsDataAccess.GOIMODE) {
                    Util
                            .setColumnWidth(table, new int[] { 62, 51, 62, 57, 58, 58, 57, 67, 57, 60, 60, 57, 54, 62,
                                    62 });
                } else if (dataAccess.getMode() == OptionsDataAccess.NOIMODE) {
                    Util
                            .setColumnWidth(table, new int[] { 62, 51, 62, 57, 58, 58, 57, 67, 57, 60, 60, 57, 54, 62,
                                    62 });
                } else {
                    Util
                            .setColumnWidth(table, new int[] { 54, 65, 58, 60, 56, 56, 60, 55, 60, 56, 56, 60, 68, 58,
                                    62 });
                }
            } else {
                Util.setColumnWidth(table, new int[] { 54, 65, 58, 60, 56, 56, 60, 55, 60, 56, 56, 60, 68, 58, 62 });
            }

        } else {
            // Util.setColumnWidth(table, new int[] { 26, 49, 41, 41, 30, 30, 41, 40, 41, 30, 30, 41, 49, 41, 34 });
            // Util.setColumnWidth(table, new int[] { 50, 52, 41, 45, 30, 30, 45, 40, 45, 30, 30, 45, 52, 41, 50 });
            // Util.setColumnWidth(table, new int[] { 64, 68, 58, 60, 56, 56, 60, 62, 60, 56, 56, 60, 68, 58, 64 });
            // ////////////////////////////
            if (dataAccess.getMode() == OptionsDataAccess.STANDARDMODE) {
                Util.setColumnWidth(table, new int[] { 52, 89, 53, 53, 60, 60, 53, 65, 53, 60, 60, 53, 90, 53, 52 });
            } else if (dataAccess.getMode() == OptionsDataAccess.OPENHIGHLOWMODE) {
                Util.setColumnWidth(table, new int[] { 54, 60, 60, 54, 63, 63, 60, 69, 60, 63, 63, 60, 61, 61, 55 });
            } else if (dataAccess.getMode() == OptionsDataAccess.PRVCLSMODE) {
                Util.setColumnWidth(table, new int[] { 52, 78, 51, 54, 57, 57, 61, 64, 59, 59, 59, 59, 81, 51, 64 });
            } else if (dataAccess.getMode() == OptionsDataAccess.PRVVOLMODE) {
                // Util.setColumnWidth(table, new int[] { 59, 60, 66, 53, 63, 63, 53, 67, 53, 63, 63, 53, 60, 67, 63 });
                Util.setColumnWidth(table, new int[] { 56, 52, 72, 53, 63, 63, 53, 67, 53, 63, 63, 53, 57, 75, 63 });
            } else if (dataAccess.getMode() == OptionsDataAccess.GOIMODE) {
                // Util.setColumnWidth(table, new int[] { 60, 60, 69, 53, 62, 62, 53, 68, 53, 62, 62, 53, 60, 69, 60 });
                Util.setColumnWidth(table, new int[] { 60, 57, 72, 53, 62, 62, 53, 68, 53, 62, 62, 53, 57, 72, 60 });
            } else if (dataAccess.getMode() == OptionsDataAccess.NOIMODE) {
                // Util.setColumnWidth(table, new int[] { 60, 60, 69, 53, 62, 62, 53, 68, 53, 62, 62, 53, 60, 69, 60 });
                Util.setColumnWidth(table, new int[] { 60, 57, 72, 53, 62, 62, 53, 68, 53, 62, 62, 53, 57, 72, 60 });
            } else {
                Util.setColumnWidth(table, new int[] { 64, 68, 58, 60, 56, 56, 60, 62, 60, 56, 56, 60, 68, 58, 64 });
            }
        }

    }
    public void changeToVerticalCenter(){
    	
    	JScrollBar jb = scrollPane.getVerticalScrollBar();
    	Rectangle bounds = scrollPane.getViewport().getViewRect();

    	 // int max = jb.getMaximum();
    	 // int min = jb.getMinimum();
         // jb.setValue((min+max)/2);
    	jb.setValue( (jb.getMaximum() - bounds.height) / 2 );

    }

    public void changeMode(int modeCode) {
        dataAccess.closeDataRequest(screen);
        dataAccess.setMode(modeCode);
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                model.fireTableRowsUpdated(-1, -1);
            }
        });
        dataAccess.requestData(screen);
    }

    boolean isActive = false;

    private OptionsDataAccess dataAccess;

    public OptionsDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(OptionsDataAccess dataAccess) {
        this.dataAccess = dataAccess;
        model.setDataAccess(dataAccess);
        renderer.setDataAccess(dataAccess);
        modelEx.setDataAccess(dataAccess);
        rendererEx.setDataAccess(dataAccess);
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
        }
    }

    public void refresh(int mode) {
        final int modes = mode;
        result = true;
        if (mode == dataAccess.ANALYSIS1MODE) {
            if (dataAccess != null) {
                String underlyingCode = Util.getOptionUnderlying(dataAccess.getCode());
                if (underlyingCode == null || underlyingCode.length() < 1) {
                    modelEx.updateColumnName(false);
                } else if (com.etnet.ui.formatter.Util.isNumeric(underlyingCode)) {
                    modelEx.updateColumnName(true);
                } else {
                    modelEx.updateColumnName(false);
                }
            }
            table.setModel(modelEx);
            // table.setBaseRowHeight(24);
            table.setBaseRowHeight(19);
            table.setDefaultRenderer(Object.class, rendererEx);
            table.setRowSelectionAllowed(false);
            table.setShowGrid(false);
            table.setIntercellSpacing(new Dimension(0, 0));

            JTableHeader th = table.getTableHeader();
            th.setResizingAllowed(false);
            th.setReorderingAllowed(false);
            th.setDefaultRenderer(rendererEx);
            modelEx.fireTableRowsUpdated(-1, -1);
            modelEx.fireTableDataChanged();
            // int adj = 8;
            // Util.setColumnWidth(table, new int[] { 52 - adj * 2, 48, 52, 55, 54 + adj, 50, 50, 54 + adj, 45 + adj,
            // 54 + adj, 50, 50, 54 + adj, 55, 52, 48, 57 - adj * 2 });

            Util
                    .setColumnWidth(table, new int[] { 53, 43, 54, 55, 58, 49, 49, 63, 53, 59, 48, 48, 64, 55, 55, 43,
                            57 });

            // Util.setColumnWidth(table, new int[] { 52 - adj * 2, 48, 52, 55, 54 + adj, 50, 50, 54 + adj, 45 + adj,
            // 54 + adj, 50, 50, 54 + adj, 55, 52, 48, 57 - adj * 2 });
            // Util.setColumnWidth(table, new int[] { 54, 68, 58, 58, 54, 54, 58, 64, 58, 54, 54, 58, 68, 58, 64 });
        } else {
            table.setModel(model);
            // table.setBaseRowHeight(24);
            table.setBaseRowHeight(19);
            table.setDefaultRenderer(Object.class, renderer);
            table.setRowSelectionAllowed(false);
            table.setShowGrid(false);
            table.setIntercellSpacing(new Dimension(0, 0));

            JTableHeader th = table.getTableHeader();
            th.setResizingAllowed(false);
            th.setReorderingAllowed(false);
            th.setDefaultRenderer(renderer);
            model.fireTableRowsUpdated(-1, -1);
            model.fireTableDataChanged();
            setTableColumnWidth();
        }
        // if (!isBelongToFIQ()) {
        // if (mode == dataAccess.NOIMODE || mode == dataAccess.GOIMODE) {

        // int adj = 6;
        // Util.setColumnWidth(table, new int[] { 64-adj, 68, 58+adj, 60, 56, 56, 60, 62, 60, 56, 56, 60, 68,
        // 58+adj, 64-adj });
        // int adj2 =6;
        // Util.setColumnWidth(table, new int[] { 64-adj-adj2, 68, 58+adj, 60+adj2, 56, 56, 60, 62, 60, 56, 56,
        // 60, 68, 58+adj, 64-adj });
        // }
        // if (mode == dataAccess.PRVVOLMODE) {
        //
        // // System.err.println("PRV_VOL_MODE");
        // int adj = 8;
        // Util.setColumnWidth(table, new int[] { 64 - adj, 68, 58 + adj, 60, 56, 56, 60, 62, 60, 56, 56, 60,
        // 68,
        // 58 + adj, 64 - adj });
        // }
        // }

        // SwingUtilities.invokeLater(new Runnable() {
        // public void run() {
        // model.fireTableRowsUpdated(-1, -1);
        // modelEx.fireTableCellUpdated(-1, -1);
        // model.fireTableDataChanged();
        // modelEx.fireTableDataChanged();
        // if (modes == dataAccess.ANALYSIS1MODE) {
        // Util.setColumnWidth(table, new int[] { 33, 54, 55, 55, 55, 54, 54, 55, 45, 55, 54, 54, 55, 55, 55,
        // 54, 38 });
        // } else {
        // setTableColumnWidth();
        // }
        // result = true;
        // }
        // });
    }

    public void refresh() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                model.fireTableRowsUpdated(-1, -1);
                modelEx.fireTableRowsUpdated(-1, -1);
                model.fireTableDataChanged();
                modelEx.fireTableDataChanged();
                if (dataAccess.getMode() == dataAccess.ANALYSIS1MODE) {
                    // Util.setColumnWidth(table, new int[] { 30, 54, 55, 55, 55, 54, 54, 55, 56, 55, 54, 54, 55, 55,
                    // 55,
                    // 54, 30 });
                    Util.setColumnWidth(table, new int[] { 52, 48, 52, 55, 54, 50, 50, 54, 45, 54, 50, 50, 54, 55, 52,
                            48, 57 });
                } else {
                    setTableColumnWidth();
                }
                result = true;
            }
        });
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        if (!screen.isBelongToFIQ()) {
            updateForMiq(obj);
            return;
        }
        if (obj instanceof QuoteQueue) {
            QuoteQueue queue = (QuoteQueue) obj;
            dataAccess.updateData(queue);
            int rate = (int) Math
                    .round((dataAccess.getCall_TotalVol() * 1.0 / (dataAccess.getCall_TotalVol() + dataAccess
                            .getPut_TotalVol())) * 100);
            int totalrate = (int) Math.round((dataAccess.getTotalInfo().getTtlVol_C() * 1.0 / (dataAccess
                    .getTotalInfo().getTtlVol_C() + dataAccess.getTotalInfo().getTtlVol_P())) * 100);
            if (dataAccess.getMode() == dataAccess.STANDARDMODE) {
                bottom00.setText(dataAccess.getCall_TotalVol().toString());
                bottom10.setText("");
                bottom20.setText(ResManager.getText("OptionsScreen.monthTotal"));
                bottom30.setText("");
                bottom50.setText(ResManager.getText("OptionsScreen.monthValRate"));
                if (rate == 0 && dataAccess.getPut_TotalVol() == 0 && dataAccess.getPut_TotalVol() == 0) {
                    bottom70.setText("");
                } else {
                    bottom70.setText(Formatter.getFixedLenStr(rate + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - rate) + "", "0", 2));
                }
                bottom110.setText("");
                bottom120.setText(ResManager.getText("OptionsScreen.monthTotal"));
                bottom130.setText("");
                bottom140.setText(dataAccess.getPut_TotalVol().toString());
                bottom01.setText(dataAccess.getTotalInfo().getTtlVol_C().toString());
                bottom11.setText("");
                bottom21.setText(ResManager.getText("OptionsScreen.total"));
                bottom31.setText("");
                bottom51.setText(ResManager.getText("OptionsScreen.totalValRate"));
                if (totalrate == 0 && dataAccess.getTotalInfo().getTtlVol_C() == 0
                        && dataAccess.getTotalInfo().getTtlVol_P() == 0) {
                    bottom71.setText("");
                } else {
                    bottom71.setText(Formatter.getFixedLenStr(totalrate + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - totalrate) + "", "0", 2));
                }
                bottom111.setText("");
                bottom121.setText(ResManager.getText("OptionsScreen.total"));
                bottom131.setText("");
                bottom141.setText(dataAccess.getTotalInfo().getTtlVol_P().toString());
            } else if (dataAccess.getMode() == dataAccess.OPENHIGHLOWMODE
                    || dataAccess.getMode() == dataAccess.PRVCLSMODE) {
                bottom00.setText("");
                bottom10.setText("");
                bottom20.setText("");
                bottom30.setText("");
                bottom50.setText(ResManager.getText("OptionsScreen.monthValRate"));
                if (rate == 0 && dataAccess.getPut_TotalVol() == 0 && dataAccess.getPut_TotalVol() == 0) {
                    bottom70.setText("");
                } else {
                    bottom70.setText(Formatter.getFixedLenStr(rate + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - rate) + "", "0", 2));
                }
                bottom110.setText("");
                bottom130.setText("");
                bottom120.setText("");
                bottom140.setText("");

                bottom01.setText("");
                bottom11.setText("");
                bottom21.setText("");
                bottom31.setText("");
                bottom51.setText(ResManager.getText("OptionsScreen.totalValRate"));
                if (totalrate == 0 && dataAccess.getTotalInfo().getTtlVol_C() == 0
                        && dataAccess.getTotalInfo().getTtlVol_P() == 0) {
                    bottom71.setText("");
                } else {
                    bottom71.setText(Formatter.getFixedLenStr(totalrate + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - totalrate) + "", "0", 2));
                }
                bottom111.setText("");
                bottom121.setText("");
                bottom131.setText("");
                bottom141.setText("");
            } else if (dataAccess.getMode() == dataAccess.PRVVOLMODE) {
                bottom00.setText(dataAccess.getCall_TotalPreVol().toString());
                bottom10.setText(dataAccess.getCall_TotalVol().toString());
                bottom20.setText(dataAccess.getCall_TotalValChg().toString() + "    ");
                bottom30.setText(ResManager.getText("OptionsScreen.monthTotal"));
                bottom50.setText(ResManager.getText("OptionsScreen.monthValRate"));
                if (rate == 0 && dataAccess.getPut_TotalVol() == 0 && dataAccess.getPut_TotalVol() == 0) {
                    bottom70.setText("");
                } else {
                    bottom70.setText(Formatter.getFixedLenStr(rate + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - rate) + "", "0", 2));
                }
                bottom110.setText("");
                bottom120.setText(dataAccess.getPut_TotalVol().toString());
                bottom130.setText(dataAccess.getPut_TotalValChg().toString());
                bottom140.setText(dataAccess.getPut_TotalPreVol().toString());
                bottom110.setText(ResManager.getText("OptionsScreen.monthTotal"));

                bottom01.setText(dataAccess.getTotalInfo().getTtlPrvVol_C().toString());
                bottom11.setText(dataAccess.getTotalInfo().getTtlVol_C().toString());
                bottom21.setText((dataAccess.getTotalInfo().getTtlVol_C() - dataAccess.getTotalInfo().getTtlPrvVol_C())
                        + "    ");
                bottom31.setText(ResManager.getText("OptionsScreen.total"));
                bottom51.setText(ResManager.getText("OptionsScreen.totalValRate"));
                if (totalrate == 0 && dataAccess.getTotalInfo().getTtlVol_C() == 0
                        && dataAccess.getTotalInfo().getTtlVol_P() == 0) {
                    bottom71.setText("");
                } else {
                    bottom71.setText(Formatter.getFixedLenStr(totalrate + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - totalrate) + "", "0", 2));
                }
                bottom111.setText(ResManager.getText("OptionsScreen.total"));
                bottom121.setText(dataAccess.getTotalInfo().getTtlVol_P().toString());
                bottom131
                        .setText((dataAccess.getTotalInfo().getTtlVol_P() - dataAccess.getTotalInfo().getTtlPrvVol_P())
                                + "");
                bottom141.setText(dataAccess.getTotalInfo().getTtlPrvVol_P().toString());
            } else if (dataAccess.getMode() == dataAccess.GOIMODE) {
                int rateGOI = (int) Math
                        .round((dataAccess.getCall_TotalGOI() * 1.0 / (dataAccess.getCall_TotalGOI() + dataAccess
                                .getPut_TotalGOI())) * 100);
                int totalrateGOI = (int) Math.round((dataAccess.getTotalInfo().getTtlGOI_C() * 1.0 / (dataAccess
                        .getTotalInfo().getTtlGOI_C() + dataAccess.getTotalInfo().getTtlGOI_P())) * 100);
                bottom00.setText(dataAccess.getCall_TotalPreGOI().toString());
                bottom10.setText(dataAccess.getCall_TotalGOI().toString());
                bottom20.setText(dataAccess.getCall_TotalGoiChg().toString() + "    ");
                bottom30.setText(ResManager.getText("OptionsScreen.monthTotal"));
                bottom50.setText(ResManager.getText("OptionsScreen.monthGOIRate"));
                if (rateGOI == 0 && dataAccess.getCall_TotalGOI() == 0 && dataAccess.getPut_TotalGOI() == 0) {
                    bottom70.setText("");
                } else {
                    bottom70.setText(Formatter.getFixedLenStr(rateGOI + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - rateGOI) + "", "0", 2));
                }
                bottom110.setText(ResManager.getText("OptionsScreen.monthTotal"));
                bottom120.setText(dataAccess.getPut_TotalGOI().toString());
                bottom130.setText(dataAccess.getPut_TotalGoiChg().toString());
                bottom140.setText(dataAccess.getPut_TotalPreGOI().toString());

                bottom01.setText((dataAccess.getTotalInfo().getTtlGOI_C() - dataAccess.getTotalInfo().getTtlChgGOI_C())
                        + "");
                bottom11.setText(dataAccess.getTotalInfo().getTtlGOI_C().toString());
                bottom21.setText(dataAccess.getTotalInfo().getTtlChgGOI_C().toString() + "    ");
                bottom31.setText(ResManager.getText("OptionsScreen.total"));
                bottom51.setText(ResManager.getText("OptionsScreen.totalGOIRate"));
                if (totalrateGOI == 0 && dataAccess.getTotalInfo().getTtlGOI_C() == 0
                        && dataAccess.getTotalInfo().getTtlGOI_P() == 0) {
                    bottom71.setText("");
                } else {
                    bottom71.setText(Formatter.getFixedLenStr(totalrateGOI + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - totalrateGOI) + "", "0", 2));
                }
                bottom111.setText(ResManager.getText("OptionsScreen.total"));
                bottom121.setText(dataAccess.getTotalInfo().getTtlGOI_P().toString());
                bottom131.setText(dataAccess.getTotalInfo().getTtlChgGOI_P().toString());
                bottom141
                        .setText((dataAccess.getTotalInfo().getTtlGOI_P() - dataAccess.getTotalInfo().getTtlChgGOI_P())
                                + "");
            } else if (dataAccess.getMode() == dataAccess.NOIMODE) {
                int rateNOI = (int) Math
                        .round((dataAccess.getCall_TotalNOI() * 1.0 / (dataAccess.getCall_TotalNOI() + dataAccess
                                .getPut_TotalNOI())) * 100);
                int totalrateNOI = (int) Math.round((dataAccess.getTotalInfo().getTtlNOI_C() * 1.0 / (dataAccess
                        .getTotalInfo().getTtlNOI_C() + dataAccess.getTotalInfo().getTtlNOI_P())) * 100);
                bottom00.setText(dataAccess.getCall_TotalPreNOI().toString());
                bottom10.setText(dataAccess.getCall_TotalNOI().toString());
                bottom20.setText(dataAccess.getCall_TotalNoiChg().toString() + "    ");
                bottom30.setText(ResManager.getText("OptionsScreen.monthTotal"));
                bottom50.setText(ResManager.getText("OptionsScreen.monthNOIRate"));
                if (rate == 0 && dataAccess.getCall_TotalNOI() == 0 && dataAccess.getPut_TotalNOI() == 0) {
                    bottom70.setText("");
                } else {
                    bottom70.setText(Formatter.getFixedLenStr(rateNOI + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - rateNOI) + "", "0", 2));
                }
                bottom110.setText(ResManager.getText("OptionsScreen.monthTotal"));
                bottom120.setText(dataAccess.getPut_TotalNOI().toString());
                bottom130.setText(dataAccess.getPut_TotalNoiChg().toString());
                bottom140.setText(dataAccess.getPut_TotalPreNOI().toString());

                bottom01.setText((dataAccess.getTotalInfo().getTtlNOI_C() - dataAccess.getTotalInfo().getTtlChgNOI_C())
                        + "");
                bottom11.setText(dataAccess.getTotalInfo().getTtlNOI_C().toString());
                bottom21.setText(dataAccess.getTotalInfo().getTtlChgNOI_C().toString() + "    ");
                bottom31.setText(ResManager.getText("OptionsScreen.total"));
                bottom51.setText(ResManager.getText("OptionsScreen.totalNOIRate"));
                if (totalrateNOI == 0 && dataAccess.getTotalInfo().getTtlNOI_C() == 0
                        && dataAccess.getTotalInfo().getTtlNOI_P() == 0) {
                    bottom71.setText("");
                } else {
                    bottom71.setText(Formatter.getFixedLenStr(totalrateNOI + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - totalrateNOI) + "", "0", 2));
                }
                bottom111.setText(ResManager.getText("OptionsScreen.total"));
                bottom121.setText(dataAccess.getTotalInfo().getTtlNOI_P() + "");
                bottom131.setText(dataAccess.getTotalInfo().getTtlChgNOI_P() + "");
                bottom141
                        .setText((dataAccess.getTotalInfo().getTtlNOI_P() - dataAccess.getTotalInfo().getTtlChgNOI_P())
                                + "");
            } else if (dataAccess.getMode() == dataAccess.ANALYSIS1MODE) {
                bottom00.setText("");
                bottom10.setText("");
                bottom20.setText("");
                bottom30.setText("");
                bottom50.setText(ResManager.getText("OptionsScreen.monthValRate"));
                if (rate == 0 && dataAccess.getPut_TotalVol() == 0 && dataAccess.getPut_TotalVol() == 0) {
                    bottom70.setText("");
                } else {
                    bottom70.setText(Formatter.getFixedLenStr(rate + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - rate) + "", "0", 2));
                }
                bottom110.setText("");
                bottom120.setText("");
                bottom130.setText("");
                bottom140.setText("");

                bottom01.setText("");
                bottom11.setText("");
                bottom21.setText("");
                bottom31.setText("");
                bottom51.setText(ResManager.getText("OptionsScreen.totalValRate"));
                if (totalrate == 0 && dataAccess.getTotalInfo().getTtlVol_C() == 0
                        && dataAccess.getTotalInfo().getTtlVol_P() == 0) {
                    bottom71.setText("");
                } else {
                    bottom71.setText(Formatter.getFixedLenStr(totalrate + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - totalrate) + "", "0", 2));
                }
                bottom111.setText("");
                bottom121.setText("");
                bottom131.setText("");
                bottom141.setText("");
            }
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    model.fireTableDataChanged();
                    // modelEx.fireTableRowsUpdated(-1, -1);
                    modelEx.fireTableDataChanged();
                }
            });
            fireScrollBarToRightLocation(10);
        }

    }

    private void fireScrollBarToRightLocation(final int showRow) {

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                if (result) {
                    table.changeSelection(0, 0, false, false);
                    
                    String underlyingCode = dataAccess.getUnderlyingCode();
                    if(underlyingCode != null) {
                    	if (dataAccess.getNominalListIndex() > 10 && table.getRowCount() > 10) {
                    		table.changeSelection(dataAccess.getNominalListIndex() + showRow, 0, false, false);                       
                    	}
                    } else {
                    	//table scroll to middle.
                    	changeToVerticalCenter();                  	
                    }
                    if (dataAccess.getNominalListIndex() != -1) {
                        result = false;
                    }
                }
            }
        });
    }

    public void clearData() {
        result = true;
    }

    private void updateForMiq(DataStruct obj) {
        if (obj instanceof QuoteQueue) {
            QuoteQueue queue = (QuoteQueue) obj;
            dataAccess.updateData(queue);
            int rate = (int) Math
                    .round((dataAccess.getCall_TotalVol() * 1.0 / (dataAccess.getCall_TotalVol() + dataAccess
                            .getPut_TotalVol())) * 100);
            int totalrate = (int) Math.round((dataAccess.getTotalInfo().getTtlVol_C() * 1.0 / (dataAccess
                    .getTotalInfo().getTtlVol_C() + dataAccess.getTotalInfo().getTtlVol_P())) * 100);
            if (dataAccess.getMode() == dataAccess.STANDARDMODE) {
                bottom00.setText(dataAccess.getCall_TotalVol().toString());
                bottom10.setText("");
                bottom20.setText("");
                bottom30.setText(ResManager.getText("OptionsScreen.monthTotal"));
                bottom50.setText(ResManager.getText("OptionsScreen.monthValRate"));
                if (rate == 0 && dataAccess.getPut_TotalVol() == 0 && dataAccess.getPut_TotalVol() == 0) {
                    bottom70.setText("");
                } else {
                    bottom70.setText(Formatter.getFixedLenStr(rate + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - rate) + "", "0", 2));
                }
                bottom110.setText(ResManager.getText("OptionsScreen.monthTotal"));
                bottom120.setText("");
                bottom130.setText("");
                bottom140.setText(dataAccess.getPut_TotalVol().toString());
                bottom01.setText(dataAccess.getTotalInfo().getTtlVol_C().toString());
                bottom11.setText("");
                bottom21.setText("");
                bottom31.setText(ResManager.getText("OptionsScreen.total"));
                bottom51.setText(ResManager.getText("OptionsScreen.totalValRate"));
                if (totalrate == 0 && dataAccess.getTotalInfo().getTtlVol_C() == 0
                        && dataAccess.getTotalInfo().getTtlVol_P() == 0) {
                    bottom71.setText("");
                } else {
                    bottom71.setText(Formatter.getFixedLenStr(totalrate + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - totalrate) + "", "0", 2));
                }
                bottom111.setText(ResManager.getText("OptionsScreen.total"));
                bottom121.setText("");
                bottom131.setText("");
                bottom141.setText(dataAccess.getTotalInfo().getTtlVol_P().toString());
            } else if (dataAccess.getMode() == dataAccess.OPENHIGHLOWMODE
                    || dataAccess.getMode() == dataAccess.PRVCLSMODE) {
                bottom00.setText("");
                bottom10.setText("");
                bottom20.setText("");
                bottom30.setText("");
                bottom50.setText(ResManager.getText("OptionsScreen.monthValRate"));
                if (rate == 0 && dataAccess.getPut_TotalVol() == 0 && dataAccess.getPut_TotalVol() == 0) {
                    bottom70.setText("");
                } else {
                    bottom70.setText(Formatter.getFixedLenStr(rate + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - rate) + "", "0", 2));
                }
                bottom110.setText("");
                bottom130.setText("");
                bottom120.setText("");
                bottom140.setText("");

                bottom01.setText("");
                bottom11.setText("");
                bottom21.setText("");
                bottom31.setText("");
                bottom51.setText(ResManager.getText("OptionsScreen.totalValRate"));
                if (totalrate == 0 && dataAccess.getTotalInfo().getTtlVol_C() == 0
                        && dataAccess.getTotalInfo().getTtlVol_P() == 0) {
                    bottom71.setText("");
                } else {
                    bottom71.setText(Formatter.getFixedLenStr(totalrate + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - totalrate) + "", "0", 2));
                }
                bottom111.setText("");
                bottom121.setText("");
                bottom131.setText("");
                bottom141.setText("");
            } else if (dataAccess.getMode() == dataAccess.PRVVOLMODE) {
                bottom00.setText(dataAccess.getCall_TotalPreVol().toString());
                bottom10.setText(dataAccess.getCall_TotalVol().toString());
                bottom20.setText(dataAccess.getCall_TotalValChg().toString() + "    ");
                bottom30.setText(ResManager.getText("OptionsScreen.monthTotal"));
                bottom50.setText(ResManager.getText("OptionsScreen.monthValRate"));
                if (rate == 0 && dataAccess.getPut_TotalVol() == 0 && dataAccess.getPut_TotalVol() == 0) {
                    bottom70.setText("");
                } else {
                    bottom70.setText(Formatter.getFixedLenStr(rate + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - rate) + "", "0", 2));
                }
                bottom110.setText("");
                bottom120.setText(dataAccess.getPut_TotalVol().toString());
                bottom130.setText(dataAccess.getPut_TotalValChg().toString());
                bottom140.setText(dataAccess.getPut_TotalPreVol().toString());
                bottom110.setText(ResManager.getText("OptionsScreen.monthTotal"));

                bottom01.setText(dataAccess.getTotalInfo().getTtlPrvVol_C().toString());
                bottom11.setText(dataAccess.getTotalInfo().getTtlVol_C().toString());
                bottom21.setText((dataAccess.getTotalInfo().getTtlVol_C() - dataAccess.getTotalInfo().getTtlPrvVol_C())
                        + "    ");
                bottom31.setText(ResManager.getText("OptionsScreen.total"));
                bottom51.setText(ResManager.getText("OptionsScreen.totalValRate"));
                if (totalrate == 0 && dataAccess.getTotalInfo().getTtlVol_C() == 0
                        && dataAccess.getTotalInfo().getTtlVol_P() == 0) {
                    bottom71.setText("");
                } else {
                    bottom71.setText(Formatter.getFixedLenStr(totalrate + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - totalrate) + "", "0", 2));
                }
                bottom111.setText(ResManager.getText("OptionsScreen.total"));
                bottom121.setText(dataAccess.getTotalInfo().getTtlVol_P().toString());
                bottom131
                        .setText((dataAccess.getTotalInfo().getTtlVol_P() - dataAccess.getTotalInfo().getTtlPrvVol_P())
                                + "");
                bottom141.setText(dataAccess.getTotalInfo().getTtlPrvVol_P().toString());
            } else if (dataAccess.getMode() == dataAccess.GOIMODE) {
                int rateGOI = (int) Math
                        .round((dataAccess.getCall_TotalGOI() * 1.0 / (dataAccess.getCall_TotalGOI() + dataAccess
                                .getPut_TotalGOI())) * 100);
                int totalrateGOI = (int) Math.round((dataAccess.getTotalInfo().getTtlGOI_C() * 1.0 / (dataAccess
                        .getTotalInfo().getTtlGOI_C() + dataAccess.getTotalInfo().getTtlGOI_P())) * 100);
                bottom00.setText(dataAccess.getCall_TotalPreGOI().toString());
                bottom10.setText(dataAccess.getCall_TotalGOI().toString());
                bottom20.setText(dataAccess.getCall_TotalGoiChg().toString() + "    ");
                bottom30.setText(ResManager.getText("OptionsScreen.monthTotal"));
                bottom50.setText(ResManager.getText("OptionsScreen.monthGOIRate"));
                if (rateGOI == 0 && dataAccess.getCall_TotalGOI() == 0 && dataAccess.getPut_TotalGOI() == 0) {
                    bottom70.setText("");
                } else {
                    bottom70.setText(Formatter.getFixedLenStr(rateGOI + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - rateGOI) + "", "0", 2));
                }
                bottom110.setText(ResManager.getText("OptionsScreen.monthTotal"));
                bottom120.setText(dataAccess.getPut_TotalGOI().toString());
                bottom130.setText(dataAccess.getPut_TotalGoiChg().toString());
                bottom140.setText(dataAccess.getPut_TotalPreGOI().toString());

                bottom01.setText((dataAccess.getTotalInfo().getTtlGOI_C() - dataAccess.getTotalInfo().getTtlChgGOI_C())
                        + "");
                bottom11.setText(dataAccess.getTotalInfo().getTtlGOI_C().toString());
                bottom21.setText(dataAccess.getTotalInfo().getTtlChgGOI_C().toString() + "    ");
                bottom31.setText(ResManager.getText("OptionsScreen.total"));
                bottom51.setText(ResManager.getText("OptionsScreen.totalGOIRate"));
                if (totalrateGOI == 0 && dataAccess.getTotalInfo().getTtlGOI_C() == 0
                        && dataAccess.getTotalInfo().getTtlGOI_P() == 0) {
                    bottom71.setText("");
                } else {
                    bottom71.setText(Formatter.getFixedLenStr(totalrateGOI + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - totalrateGOI) + "", "0", 2));
                }
                bottom111.setText(ResManager.getText("OptionsScreen.total"));
                bottom121.setText(dataAccess.getTotalInfo().getTtlGOI_P().toString());
                bottom131.setText(dataAccess.getTotalInfo().getTtlChgGOI_P().toString());
                bottom141
                        .setText((dataAccess.getTotalInfo().getTtlGOI_P() - dataAccess.getTotalInfo().getTtlChgGOI_P())
                                + "");
            } else if (dataAccess.getMode() == dataAccess.NOIMODE) {
                int rateNOI = (int) Math
                        .round((dataAccess.getCall_TotalNOI() * 1.0 / (dataAccess.getCall_TotalNOI() + dataAccess
                                .getPut_TotalNOI())) * 100);
                int totalrateNOI = (int) Math.round((dataAccess.getTotalInfo().getTtlNOI_C() * 1.0 / (dataAccess
                        .getTotalInfo().getTtlNOI_C() + dataAccess.getTotalInfo().getTtlNOI_P())) * 100);
                bottom00.setText(dataAccess.getCall_TotalPreNOI().toString());
                bottom10.setText(dataAccess.getCall_TotalNOI().toString());
                bottom20.setText(dataAccess.getCall_TotalNoiChg().toString() + "    ");
                bottom30.setText(ResManager.getText("OptionsScreen.monthTotal"));
                bottom50.setText(ResManager.getText("OptionsScreen.monthNOIRate"));
                if (rate == 0 && dataAccess.getCall_TotalNOI() == 0 && dataAccess.getPut_TotalNOI() == 0) {
                    bottom70.setText("");
                } else {
                    bottom70.setText(Formatter.getFixedLenStr(rateNOI + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - rateNOI) + "", "0", 2));
                }
                bottom110.setText(ResManager.getText("OptionsScreen.monthTotal"));
                bottom120.setText(dataAccess.getPut_TotalNOI().toString());
                bottom130.setText(dataAccess.getPut_TotalNoiChg().toString());
                bottom140.setText(dataAccess.getPut_TotalPreNOI().toString());

                bottom01.setText((dataAccess.getTotalInfo().getTtlNOI_C() - dataAccess.getTotalInfo().getTtlChgNOI_C())
                        + "");
                bottom11.setText(dataAccess.getTotalInfo().getTtlNOI_C().toString());
                bottom21.setText(dataAccess.getTotalInfo().getTtlChgNOI_C().toString() + "    ");
                bottom31.setText(ResManager.getText("OptionsScreen.total"));
                bottom51.setText(ResManager.getText("OptionsScreen.totalNOIRate"));
                if (totalrateNOI == 0 && dataAccess.getTotalInfo().getTtlNOI_C() == 0
                        && dataAccess.getTotalInfo().getTtlNOI_P() == 0) {
                    bottom71.setText("");
                } else {
                    bottom71.setText(Formatter.getFixedLenStr(totalrateNOI + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - totalrateNOI) + "", "0", 2));
                }
                bottom111.setText(ResManager.getText("OptionsScreen.total"));
                bottom121.setText(dataAccess.getTotalInfo().getTtlNOI_P() + "");
                bottom131.setText(dataAccess.getTotalInfo().getTtlChgNOI_P() + "");
                bottom141
                        .setText((dataAccess.getTotalInfo().getTtlNOI_P() - dataAccess.getTotalInfo().getTtlChgNOI_P())
                                + "");
            } else if (dataAccess.getMode() == dataAccess.ANALYSIS1MODE) {
                bottom00.setText("");
                bottom10.setText("");
                bottom20.setText("");
                bottom30.setText("");
                bottom50.setText(ResManager.getText("OptionsScreen.monthValRate"));
                if (rate == 0 && dataAccess.getPut_TotalVol() == 0 && dataAccess.getPut_TotalVol() == 0) {
                    bottom70.setText("");
                } else {
                    bottom70.setText(Formatter.getFixedLenStr(rate + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - rate) + "", "0", 2));
                }
                bottom110.setText("");
                bottom120.setText("");
                bottom130.setText("");
                bottom140.setText("");

                bottom01.setText("");
                bottom11.setText("");
                bottom21.setText("");
                bottom31.setText("");
                bottom51.setText(ResManager.getText("OptionsScreen.totalValRate"));
                if (totalrate == 0 && dataAccess.getTotalInfo().getTtlVol_C() == 0
                        && dataAccess.getTotalInfo().getTtlVol_P() == 0) {
                    bottom71.setText("");
                } else {
                    bottom71.setText(Formatter.getFixedLenStr(totalrate + "", "0", 2) + ":"
                            + Formatter.getFixedLenStr((100 - totalrate) + "", "0", 2));
                }
                bottom111.setText("");
                bottom121.setText("");
                bottom131.setText("");
                bottom141.setText("");
            }
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    setFont();
                    model.fireTableDataChanged();
                    // modelEx.fireTableRowsUpdated(-1, -1);
                    modelEx.fireTableDataChanged();
                }
            });
            fireScrollBarToRightLocation(5);
        }
    }

    @Override
    public void setFont() {
        Font titleFont = ResManager.getFont("FuturesScreen.titleBarBig");
        if (screen.isBelongToFIQ()) {
            rendererEx.setFont();
            renderer.setFont();
        } else {
            titleFont = new Font(titleFont.getName(), titleFont.getStyle(), 10);
            rendererEx.setFontForMiq();
            renderer.setFontForMiq();
        }
        callTextLabel.setBaseFont(titleFont);
        putTextLabel.setBaseFont(titleFont);

        Font titlesFont = ResManager.getFont("FuturesScreen.titleBar");
        if (!screen.isBelongToFIQ()) {
            titlesFont = ResManager.getFont("MedOptionsScreen.BottomValueLabelFont");
        }
        // Font numberFont = ResManager.getFont("FuturesScreen.titleNumber");
        bottom00.setBaseFont(titlesFont);
        bottom10.setBaseFont(titlesFont);
        bottom20.setBaseFont(titlesFont);
        bottom30.setBaseFont(titlesFont);
        bottom50.setBaseFont(titlesFont);
        bottom70.setBaseFont(titlesFont);
        bottom110.setBaseFont(titlesFont);
        bottom120.setBaseFont(titlesFont);
        bottom130.setBaseFont(titlesFont);
        bottom140.setBaseFont(titlesFont);

        bottom01.setBaseFont(titlesFont);
        bottom11.setBaseFont(titlesFont);
        bottom21.setBaseFont(titlesFont);
        bottom31.setBaseFont(titlesFont);
        bottom51.setBaseFont(titlesFont);
        bottom71.setBaseFont(titlesFont);
        bottom111.setBaseFont(titlesFont);
        bottom121.setBaseFont(titlesFont);
        bottom131.setBaseFont(titlesFont);
        bottom141.setBaseFont(titlesFont);

        if (!screen.isBelongToFIQ() && dataAccess != null) {
            titlesFont = ResManager.getFont("MedOptionsScreen.BottomTipLabelFont");
            bottom50.setFont(titlesFont);
            if (dataAccess.getMode() == dataAccess.STANDARDMODE) {
                bottom30.setBaseFont(titlesFont);
                bottom50.setBaseFont(titlesFont);
                bottom110.setBaseFont(titlesFont);
                bottom31.setBaseFont(titlesFont);
                bottom51.setBaseFont(titlesFont);
                bottom111.setBaseFont(titlesFont);
            } else if (dataAccess.getMode() == dataAccess.OPENHIGHLOWMODE
                    || dataAccess.getMode() == dataAccess.PRVCLSMODE) {
                bottom50.setBaseFont(titlesFont);
                bottom51.setBaseFont(titlesFont);
            } else if (dataAccess.getMode() == dataAccess.PRVVOLMODE) {
                bottom30.setBaseFont(titlesFont);
                bottom50.setBaseFont(titlesFont);
                bottom110.setBaseFont(titlesFont);
                bottom31.setBaseFont(titlesFont);
                bottom51.setBaseFont(titlesFont);
                bottom111.setBaseFont(titlesFont);
            } else if (dataAccess.getMode() == dataAccess.GOIMODE) {
                bottom30.setBaseFont(titlesFont);
                bottom50.setBaseFont(titlesFont);
                bottom110.setBaseFont(titlesFont);
                bottom31.setBaseFont(titlesFont);
                bottom51.setBaseFont(titlesFont);
                bottom111.setBaseFont(titlesFont);
            } else if (dataAccess.getMode() == dataAccess.NOIMODE) {
                bottom30.setBaseFont(titlesFont);
                bottom50.setBaseFont(titlesFont);
                bottom110.setBaseFont(titlesFont);
                bottom31.setBaseFont(titlesFont);
                bottom51.setBaseFont(titlesFont);
                bottom111.setBaseFont(titlesFont);
            } else if (dataAccess.getMode() == dataAccess.ANALYSIS1MODE) {
                bottom50.setBaseFont(titlesFont);
                bottom51.setBaseFont(titlesFont);
            }
        }
    }

    @Override
    public void setColor() {
        Color purpleColor = ResManager.getColor("OptionsScreen.Header_BG");
        Color foreColor = ResManager.getColor("OptionsScreen.TextColor");
        Color bgColor = ResManager.getColor("FuturesScreen.Title_Text");
        callTextLabel.setForeground(foreColor);
        putTextLabel.setForeground(foreColor);
        centerBlankLabel.setForeground(foreColor);
        label.setBackground(purpleColor);
        bottomPanel.setForeground(foreColor);
        bottomPanel.setBackground(purpleColor);
        this.setBackground(purpleColor);

        bottom00.setForeground(foreColor);
        bottom10.setForeground(foreColor);
        bottom20.setForeground(foreColor);
        bottom30.setForeground(foreColor);
        bottom50.setForeground(foreColor);
        bottom70.setForeground(foreColor);
        bottom110.setForeground(foreColor);
        bottom120.setForeground(foreColor);
        bottom130.setForeground(foreColor);
        bottom140.setForeground(foreColor);

        bottom01.setForeground(foreColor);
        bottom11.setForeground(foreColor);
        bottom21.setForeground(foreColor);
        bottom31.setForeground(foreColor);
        bottom51.setForeground(foreColor);
        bottom71.setForeground(foreColor);
        bottom111.setForeground(foreColor);
        bottom121.setForeground(foreColor);
        bottom131.setForeground(foreColor);
        bottom141.setForeground(foreColor);
        scrollPane.getViewport().setBackground(bgColor);
        renderer.setColor();
        rendererEx.setColor();
    }

    @Override
    public void setText() {
        callTextLabel.setText(ResManager.getText("OptionsScreen.callText"));
        putTextLabel.setText(ResManager.getText("OptionsScreen.putText"));
        model.setText();
        model.fireTableRowsUpdated(-1, -1);
        modelEx.setText();
        modelEx.fireTableRowsUpdated(-1, -1);
        setTableColumnWidth();
        renderer.setText();
        rendererEx.setText();
    }

    public Screen getScreen() {
        return screen;
    }

    public void setScreen(Screen screen) {
        this.screen = screen;
    }

    public static void main(String[] args) {
        OptionsTablePanel panel = new OptionsTablePanel(null);
        panel.setDataAccess(new OptionsDataAccess());
        Util.testPanel(panel, 890, 555);

    }

    public IQScrollPane getScrollPane() {
        return scrollPane;
    }

    boolean belongToFIQ = true;

    public boolean isBelongToFIQ() {
        return belongToFIQ;
    }

    public void setBelongToFIQ(boolean belongToFIQ) {
        this.belongToFIQ = belongToFIQ;
    }

    public void reLayoutForMIQ() {
        TableLayout layout = (TableLayout) this.getLayout();
        final double BH = 290d;
        layout.setRow(0, 17 / BH);
        layout.setRow(1, TableLayout.FILL);
        layout.setRow(2, 32 / BH);

        final double bh = 34;
        final double bw = 580 - 15d;
        // double[][] bottomsize = {
        // { 45 / bw, 45 / bw, 50 / bw, 50 / bw, 0 / bw, 130 / bw, 0 / bw, 0 / bw, 40 / bw, TableLayout.FILL,
        // 50 / bw, 0 / bw, 50 / bw, 40 / bw, 50 / bw, 15 }, { 17 / bh, 17 / bh } };
        double width = 890d;
        double[][] bottomsize = {
                // { 54 / width, 68 / width, TableLayout.FILL, 50 / width, 54 / width, 54 / width, 58 / width, 64 /
                // width,
                // 58 / width, 54 / width, 54 / width, 58 / width, 68 / width, 58 / width, 64 / width, 17 },
                { 58 / width, 64 / width, TableLayout.FILL, 50 / width, 54 / width, 54 / width, 58 / width, 89 / width,
                        58 / width, 29 / width, 54 / width, 58 / width, 68 / width, 58 / width, 64 / width, 17 },
                { 17 / bh, 17 / bh } };
        bottomPanel.setLayout(new TableLayout(bottomsize));
        bottomPanel.add(bottom00, "0,0");// *
        bottomPanel.add(bottom10, "1,0");
        bottomPanel.add(bottom20, "2,0");// *
        bottomPanel.add(bottom30, "3,0,4,0");
        bottomPanel.add(bottom50, "5,0,7,0");// *
        bottomPanel.add(bottom70, "8,0");// *
        bottomPanel.add(bottom110, "10,0,11,0");
        bottomPanel.add(bottom120, "12,0");// *
        bottomPanel.add(bottom130, "13,0");
        bottomPanel.add(bottom140, "14,0");// *

        bottomPanel.add(bottom01, "0,1");
        bottomPanel.add(bottom11, "1,1");
        bottomPanel.add(bottom21, "2,1");
        bottomPanel.add(bottom31, "3,1,4,1");

        bottomPanel.add(bottom51, "5,1,7,1");
        bottomPanel.add(bottom71, "8,1");
        bottomPanel.add(bottom111, "10,1,11,1");
        bottomPanel.add(bottom121, "12,1");
        bottomPanel.add(bottom131, "13,1");
        bottomPanel.add(bottom141, "14,1");

        table.setBaseRowHeight(15);
        table.setRowHeight(15);
        table.setColumnSelectionAllowed(true);
        table.getTableHeader().setResizingAllowed(true);
        table.setShowGrid(true);
        // table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        // scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
    }
}
