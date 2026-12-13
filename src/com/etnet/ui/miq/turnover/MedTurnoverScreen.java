/**
 *
 */
package com.etnet.ui.miq.turnover;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.SortStruct;
import com.etnet.storage.struct.fieldstruct.TurnoverCBBCStruct;
import com.etnet.storage.struct.fieldstruct.TurnoverWarrStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.ImagePanel;
import com.etnet.ui.componets.WarCBBCTurnoverBar;
import com.etnet.ui.translog.Util;
import com.etnet.ui.turnover.TurnoverTableRenderer;
import com.etnet.ui.turnover.bean.DataAccess;
import com.etnet.ui.turnover.bean.StockInfoComparator;

/**
 * @author IQ team
 */
public class MedTurnoverScreen extends Screen {
    private JPanel headerPanel;
    private JPanel summaryInfoPanel;
    private JPanel tablePanel;

    private IQLabel titleName;
    // private IQButton warMonitBtn;
    // private IQButton cbbcMemoBtn;
    private ImageIcon monitor_enIc = ResManager.getIcon(StaticConst.ICON_LINK_MED_MONITOR_EN);
    private ImageIcon monitor_tcIc = ResManager.getIcon(StaticConst.ICON_LINK_MED_MONITOR_TC);
    private ImageIcon monitor_scIc = ResManager.getIcon(StaticConst.ICON_LINK_MED_MONITOR_SC);
    private ImageIcon memo_enIc = ResManager.getIcon(StaticConst.ICON_LINK_MED_MEMO_EN);
    private ImageIcon memo_chIc = ResManager.getIcon(StaticConst.ICON_LINK_MED_MEMO_CH);

    private ImagePanel monitorBtn = new ImagePanel();
    private ImagePanel memoBtn = new ImagePanel();

    private IQLabel transName;
    private IQLabel allWarName;
    private IQLabel callName;
    private IQLabel putName;
    private IQLabel callPutRatioName;
    private IQLabel allCBBCName;
    private IQLabel bullName;
    private IQLabel bearName;
    private IQLabel bullBearRatioName;

    private IQLabel allWarValue;
    private IQLabel callValue;
    private IQLabel putValue;
    private WarCBBCTurnoverBar callPutRatioBar;
    private IQLabel allCBBCValue;
    private IQLabel bullValue;
    private IQLabel bearValue;
    private WarCBBCTurnoverBar bullBearRatioBar;

    private IQLabel warTitle;
    private IQLabel cbbcTitle;
    private IQTable warTable;
    private IQTable cbbcTable;
    private MedTurnoverTableModel warTableModel;
    private MedTurnoverTableModel cbbcTableModel;
    private TurnoverTableRenderer warTableRenderer;
    private TurnoverTableRenderer cbbcTableRenderer;

    /* sort command parameter */
    private static final String REQ_ID = "6";
    private static final String CODE = "1";
    private static final String ORDER = "D";
    private static final int START = 0;
    private static final int RECORD_NUM = 10;
    private int warSeqNo = -1;
    private int cbbcSeqNo = -1;
    private String warSortFieldID = null;
    private String cbbcSortFieldID = null;

    /* quote command parameter */
    private static final String SUMMARY_CODE = "HSIS.AOI";
    public static final String HSI_CODE = "HSIS.HSI";
    public static final String CEI_CODE = "HSIS.CEI";
    private final List<String> summaryFieldID = new ArrayList<String>();
    private List<String> warFieldID = new ArrayList<String>();
    private List<String> cbbcFieldID = new ArrayList<String>();
    private final List<String> staticCodeList = new ArrayList<String>();

    private DataAccess warDataAccess = new DataAccess();
    private DataAccess cbbcDataAccess = new DataAccess();

    private Long mainTurnover;
    private Long warTurnover;
    private Long cbbcTurnover;

    protected boolean isInit = false;

    public boolean isInit() {
        return isInit;
    }

    public void setInit(boolean isInit) {
        this.isInit = isInit;
    }

    public void init() {
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.configFieldID();
        this.configStaticCodeList();
        this.isInit = true;
    }

    public MedTurnoverScreen(Integer ID) {
        super(ID);
        this.init();
    }

    private void createGUI() {
        headerPanel = this.createHeaderPanel();
        summaryInfoPanel = this.createSummaryInfoPanel();
        tablePanel = this.createTablePanel();

        final double BH = 310d;
        double[][] layoutSize = { { TableLayout.FILL }, { 20 / BH, 30 / BH, TableLayout.FILL } };
        this.setLayout(new TableLayout(layoutSize));

        this.add(headerPanel, "0, 0");
        this.add(summaryInfoPanel, "0, 1");
        this.add(tablePanel, "0, 2");
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel();

        // warMonitBtn = new IQButton("Mon");
        // warMonitBtn.setMargin(new Insets(1, 1, 1, 1));
        // warMonitBtn.setBaseFont(new Font("Arial", Font.PLAIN, 10));
        monitorBtn.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                IQController.getInstance().userPressedMenuitem(
                                                               IQClient.MED_WARRANT_MONITOR_LIST,
                                                               IQController
                                                                       .putOption(IQClient.MED_WARRANT_MONITOR_LIST,
                                                                                  null));
            }

            public void mouseEntered(MouseEvent e) {
                Object obj = e.getSource();
                ImagePanel btn = null;
                if (obj instanceof ImagePanel) {
                    btn = (ImagePanel) obj;
                    btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                }
            }

        });
        memoBtn.addMouseListener(new MouseAdapter() {

            public void mousePressed(MouseEvent e) {
                IQController.getInstance().userPressedMenuitem(
                                                               IQClient.MED_WARRANT_MEMO_ID,
                                                               IQController.putOption(IQClient.MED_WARRANT_MEMO_ID,
                                                                                      null));
            }

            public void mouseEntered(MouseEvent e) {
                Object obj = e.getSource();
                ImagePanel btn = null;
                if (obj instanceof ImagePanel) {
                    btn = (ImagePanel) obj;
                    btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                }
            }

        });
        int baseWidth = 55;
        int baseHeight = 18;

        monitorBtn.setBaseSize(baseWidth, baseHeight);
        memoBtn.setBaseSize(baseWidth, baseHeight);

        titleName = new IQLabel();
        panel.setLayout(new TableLayout(new double[][] { { 5, TableLayout.FILL, 55 / 570d, 2, 55 / 570d, 3 },
                { 1, TableLayout.FILL, 1 } }));
        panel.add(titleName, "1, 1");
        panel.add(monitorBtn, "2, 1");
        panel.add(memoBtn, "4, 1");
        // panel.setBorder(Util.createTitleBarBorder());
        return panel;
    }

    private JPanel createSummaryInfoPanel() {
        transName = new IQLabel();
        allWarName = new IQLabel();
        callName = new IQLabel();
        putName = new IQLabel();
        callPutRatioName = new IQLabel();
        allCBBCName = new IQLabel();
        bullName = new IQLabel();
        bearName = new IQLabel();
        bullBearRatioName = new IQLabel();

        allWarValue = new IQLabel();
        callValue = new IQLabel();
        putValue = new IQLabel();
        callPutRatioBar = new WarCBBCTurnoverBar();
        allCBBCValue = new IQLabel();
        bearValue = new IQLabel();
        bullValue = new IQLabel();
        bullBearRatioBar = new WarCBBCTurnoverBar();

        callPutRatioBar.setBarHeightRatio(0.8);
        bullBearRatioBar.setBarHeightRatio(0.8);

        allWarValue.setHorizontalAlignment(SwingConstants.RIGHT);
        callValue.setHorizontalAlignment(SwingConstants.RIGHT);
        putValue.setHorizontalAlignment(SwingConstants.RIGHT);
        allCBBCValue.setHorizontalAlignment(SwingConstants.RIGHT);
        bearValue.setHorizontalAlignment(SwingConstants.RIGHT);
        bullValue.setHorizontalAlignment(SwingConstants.RIGHT);

        final double BW = 570d;
        double[][] layoutSize = {
                { 5, 55 / BW, 116 / BW, 94 / BW, 10 / BW,/**/30 / BW, 50 / BW, 10 / BW,/**/30 / BW, 65 / BW, 10 / BW,/**/
                50 / BW, TableLayout.FILL, 5 }, { 1, TableLayout.FILL, 1, TableLayout.FILL, 1 } };
        JPanel panel = new JPanel();
        panel.setLayout(new TableLayout(layoutSize));

        // allWarName.setOpaque(true);
        // callName.setOpaque(true);
        // allWarName.setOpaque(true);
        // putName.setOpaque(true);
        // callPutRatioName.setOpaque(true);
        // allWarValue.setOpaque(true);
        // callValue.setOpaque(true);
        // putValue.setOpaque(true);
        //
        // allWarName.setBackground(Color.BLUE);
        // callName.setBackground(Color.GREEN);
        // allWarName.setBackground(Color.BLUE);
        // putName.setBackground(Color.GREEN);
        // callPutRatioName.setBackground(Color.BLUE);
        // allWarValue.setBackground(Color.RED);
        // callValue.setBackground(Color.RED);
        // putValue.setBackground(Color.RED);

        panel.add(transName, "1, 1");

        panel.add(allWarName, "2, 1");
        panel.add(allWarValue, "3, 1");
        panel.add(callName, "5, 1");
        panel.add(callValue, "6, 1");
        panel.add(putName, "8, 1");
        panel.add(putValue, "9, 1");
        panel.add(callPutRatioName, "11, 1");
        panel.add(callPutRatioBar, "12, 1");

        panel.add(allCBBCName, "2, 3");
        panel.add(allCBBCValue, "3, 3");
        panel.add(bullName, "5, 3");
        panel.add(bullValue, "6, 3");
        panel.add(bearName, "8, 3");
        panel.add(bearValue, "9, 3");
        panel.add(bullBearRatioName, "11, 3");
        panel.add(bullBearRatioBar, "12, 3");

        return panel;
    }

    private JPanel createTablePanel() {
        warTitle = new IQLabel();
        cbbcTitle = new IQLabel();
        warTitle.setOpaque(true);
        cbbcTitle.setOpaque(true);
        warTitle.setHorizontalAlignment(SwingConstants.CENTER);
        cbbcTitle.setHorizontalAlignment(SwingConstants.CENTER);

        warDataAccess.setOrder(StockInfoComparator.ORDERBY_WAR_ALL_TURNOVER);
        warDataAccess.setAsc(false);
        cbbcDataAccess.setOrder(StockInfoComparator.ORDERBY_CBBC_ALL_TURNOVER);
        cbbcDataAccess.setAsc(false);

        warTableModel = new MedTurnoverTableModel(true);
        warTableModel.setDataAccess(warDataAccess);
        warTableRenderer = new TurnoverTableRenderer();
        warTable = new IQTable();
        warTable.setModel(warTableModel);
        warTable.setDefaultRenderer(Object.class, warTableRenderer);
        warTable.setRowHeight(15);
        warTable.setRowSelectionAllowed(false);
        warTable.setShowGrid(false);
        warTable.setIntercellSpacing(new Dimension(0, 0));
        JTableHeader th = warTable.getTableHeader();
        th.setDefaultRenderer(warTableRenderer);
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);

        cbbcTableModel = new MedTurnoverTableModel(false);
        cbbcTableModel.setDataAccess(cbbcDataAccess);
        cbbcTableRenderer = new TurnoverTableRenderer();
        cbbcTable = new IQTable();
        cbbcTable.setModel(cbbcTableModel);
        cbbcTable.setDefaultRenderer(Object.class, cbbcTableRenderer);
        cbbcTable.setRowHeight(15);
        cbbcTable.setRowSelectionAllowed(false);
        cbbcTable.setShowGrid(false);
        cbbcTable.setIntercellSpacing(new Dimension(0, 0));
        th = cbbcTable.getTableHeader();
        th.setDefaultRenderer(cbbcTableRenderer);
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);

        this.setColumnWidth();

        IQScrollPane warScrollPanel = new IQScrollPane(warTable);
        warScrollPanel.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        warScrollPanel.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        warScrollPanel.setBorder(BorderFactory.createEmptyBorder());
        warScrollPanel.getViewport().setBorder(null);

        IQScrollPane cbbcScrollPanel = new IQScrollPane(cbbcTable);
        cbbcScrollPanel.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        cbbcScrollPanel.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        cbbcScrollPanel.setBorder(BorderFactory.createEmptyBorder());
        cbbcScrollPanel.getViewport().setBorder(null);

        JPanel panel = new JPanel();
        double[][] layoutSize = { { TableLayout.FILL, 1, TableLayout.FILL }, { 20d / 260d, TableLayout.FILL } };
        panel.setLayout(new TableLayout(layoutSize));
        panel.add(warTitle, "0, 0");
        panel.add(cbbcTitle, "2, 0");
        panel.add(warScrollPanel, "0, 1");
        panel.add(cbbcScrollPanel, "2, 1");
        return panel;
    }

    private void setColumnWidth() {
        this.setTableColumnMinMaxWidth();
        Util.setColumnWidth(warTable, new int[] { 5, 50, 127, 84, 84, 90, 5 });
        Util.setColumnWidth(cbbcTable, new int[] { 5, 50, 127, 84, 84, 90, 5 });
    }

    private void setTableColumnMinMaxWidth() {
        TableColumnModel colModel = warTable.getColumnModel();
        colModel.getColumn(0).setMinWidth(5);
        colModel.getColumn(0).setMaxWidth(10);
        colModel.getColumn(6).setMinWidth(10);
        colModel.getColumn(6).setMaxWidth(10);
        colModel = cbbcTable.getColumnModel();
        colModel.getColumn(0).setMinWidth(10);
        colModel.getColumn(0).setMaxWidth(10);
        colModel.getColumn(6).setMinWidth(5);
        colModel.getColumn(6).setMaxWidth(10);
    }

    private void configFieldID() {
        summaryFieldID.add(ResManager.getFieldID("UnderlyingWARTurnover"));
        summaryFieldID.add(ResManager.getFieldID("UnderlyingCBBCTurnover"));
        summaryFieldID.add(ResManager.getFieldID("turnover"));

        /* sort field id */
        warSortFieldID = ResManager.getFieldID("UnderlyingWARTurnover");
        cbbcSortFieldID = ResManager.getFieldID("UnderlyingCBBCTurnover");

        /* Warrant */
        warFieldID.add(ResManager.getFieldID("code"));
        warFieldID.add(ResManager.getFieldID("nameEng"));
        warFieldID.add(ResManager.getFieldID("nameSChi"));
        warFieldID.add(ResManager.getFieldID("nameTChi"));
        warFieldID.add(ResManager.getFieldID("UnderlyingWARTurnover"));

        /* CBBC */
        cbbcFieldID.add(ResManager.getFieldID("code"));
        cbbcFieldID.add(ResManager.getFieldID("nameEng"));
        cbbcFieldID.add(ResManager.getFieldID("nameSChi"));
        cbbcFieldID.add(ResManager.getFieldID("nameTChi"));
        cbbcFieldID.add(ResManager.getFieldID("UnderlyingCBBCTurnover"));
    }

    private void configStaticCodeList() {
        staticCodeList.add(MedTurnoverScreen.HSI_CODE);
        staticCodeList.add(MedTurnoverScreen.CEI_CODE);
    }

    @Override
    // public void active(String code)
    public synchronized void active(String code) {
        if (!isActive()) {
            if (!isInit) {
                this.init();
            }
            warSeqNo = commandController.subscribeCodeSorting(MedTurnoverScreen.REQ_ID, -1, MedTurnoverScreen.CODE,
                                                              warSortFieldID, MedTurnoverScreen.ORDER, START,
                                                              RECORD_NUM, this);
            cbbcSeqNo = commandController.subscribeCodeSorting(MedTurnoverScreen.REQ_ID, -1, MedTurnoverScreen.CODE,
                                                               cbbcSortFieldID, MedTurnoverScreen.ORDER, START,
                                                               RECORD_NUM, this);
            commandController.subscribeCode(MedTurnoverScreen.SUMMARY_CODE, summaryFieldID, this);
            this.setActive(true);
        }
    }

    @Override
    public void inactive() {
        if (isActive()) {
            commandController.unSubscribeCodeSorting(MedTurnoverScreen.REQ_ID, warSeqNo, warSortFieldID, this);
            commandController.unSubscribeCodeSorting(MedTurnoverScreen.REQ_ID, cbbcSeqNo, cbbcSortFieldID, this);
            commandController.unSubscribeCode(MedTurnoverScreen.SUMMARY_CODE, summaryFieldID, this);
            warSeqNo = -1;
            cbbcSeqNo = -1;
            List<String>[] codeList = warDataAccess.changeCodeList(new ArrayList<String>());
            if (codeList != null && codeList[0].size() > 0) {
                this.getCommandController().unSubscribeCode(codeList[0], warFieldID, this);
            }

            codeList = cbbcDataAccess.changeCodeList(new ArrayList<String>());
            if (codeList != null && codeList[0].size() > 0) {
                this.getCommandController().unSubscribeCode(codeList[0], cbbcFieldID, this);
            }

            this.clearData();
            this.setActive(false);
        }
    }

    @Override
    public void clearData() {
        allWarValue.setText("");
        callValue.setText("");
        putValue.setText("");
        callPutRatioBar.clearData();

        allCBBCValue.setText("");
        bearValue.setText("");
        bullValue.setText("");
        bullBearRatioBar.clearData();
    }

    @Override
    // public void update(DataStruct dataStruct)
    public synchronized void update(DataStruct dataStruct) {
        if (dataStruct != null) {
            if (dataStruct instanceof SortStruct) {
                updateSort(dataStruct);
            } else if (dataStruct instanceof QuoteQueue) {
                updateQuote(dataStruct);
            }
        }
    }

    private void updateQuote(DataStruct dataStruct) {
        QuoteQueue queue = (QuoteQueue) dataStruct;
        warDataAccess.updateData(queue);
        cbbcDataAccess.updateData(queue);
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                warTableModel.fireTableDataChanged();
                cbbcTableModel.fireTableDataChanged();
            }
        });
        updateSummaryInfoPanel(queue);
    }

    private void updateSort(DataStruct dataStruct) {
        SortStruct struct = (SortStruct) dataStruct;
        int seqNo = struct.getSeqNo();
        List<String> codeList = struct.getList();
        codeList.addAll(0, staticCodeList);

        if (codeList != null) {
            // System.out.println("warSeqNo = " + warSeqNo + ", cbbcSeqNo = " + cbbcSeqNo + ", seqNo = " + seqNo
            // + ", codeList = " + codeList);
            if (seqNo == warSeqNo) {
                // System.out.println("[war] codeList = " + codeList);
                List<String>[] codeArray = warDataAccess.changeCodeList(codeList);
                if (codeArray != null) {
                    List<String> removeList = codeArray[0];
                    List<String> addList = codeArray[1];

                    commandController.unSubscribeCode(removeList, warFieldID, this);
                    commandController.subscribeCode(addList, warFieldID, this);
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            warTableModel.fireTableDataChanged();
                        }
                    });
                }
            } else if (seqNo == cbbcSeqNo) {
                // System.out.println("[cbbc] codeList = " + codeList);
                List<String>[] codeArray = cbbcDataAccess.changeCodeList(codeList);
                if (codeArray != null) {
                    List<String> removeList = codeArray[0];
                    List<String> addList = codeArray[1];

                    commandController.unSubscribeCode(removeList, cbbcFieldID, this);
                    commandController.subscribeCode(addList, cbbcFieldID, this);
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            cbbcTableModel.fireTableDataChanged();
                        }
                    });
                }
            } else {
                // System.out.println("ignore date: seqNo = " + seqNo + ", codeList = " + codeList);
            }
        }
    }

    private void updateSummaryInfoPanel(QuoteQueue queue) {
        if (queue != null) {
            QuoteStruct struct = null;
            String code = null;
            for (int i = 0; i < queue.size(); i++) {
                struct = queue.getStruct(i);

                if (struct != null) {
                    Map<String, Object> map = struct.getFieldValueMap();
                    code = struct.getCode();
                    if (code.equalsIgnoreCase(MedTurnoverScreen.SUMMARY_CODE)) {
                        Object obj = map.get(ResManager.getFieldID("turnover"));
                        final TurnoverWarrStruct warStruct = (TurnoverWarrStruct) map.get(ResManager
                                .getFieldID("UnderlyingWARTurnover"));
                        final TurnoverCBBCStruct cbbcStruct = (TurnoverCBBCStruct) map.get(ResManager
                                .getFieldID("UnderlyingCBBCTurnover"));

                        // System.out.println("warStruct = " + warStruct);
                        // System.out.println("cbbcStruct = " + cbbcStruct);

                        if ((obj != null) && (obj instanceof Long)) {
                            mainTurnover = (Long) obj;
                            if (mainTurnover != 0L) {
                                SwingUtilities.invokeLater(new Runnable() {
                                    public void run() {
                                        if (warTurnover != null) {
                                            allWarValue.setText(Util.bigNumVolumeFormat(warTurnover) + " / "
                                                    + Util.percentFormat((warTurnover / (double) mainTurnover), 3));
                                        }
                                        if (cbbcTurnover != null) {
                                            allCBBCValue.setText(Util.bigNumVolumeFormat(cbbcTurnover) + " / "
                                                    + Util.percentFormat((cbbcTurnover / (double) mainTurnover), 3));
                                        }
                                    }
                                });
                            }
                        }

                        if (warStruct != null) {
                            SwingUtilities.invokeLater(new Runnable() {
                                public void run() {
                                    warTurnover = warStruct.getAllTurnover();
                                    if ((warTurnover != null) && (mainTurnover != null) && (mainTurnover != 0L)) {
                                        allWarValue.setText(Util.bigNumVolumeFormat(warTurnover) + " / "
                                                + Util.percentFormat((warTurnover / (double) mainTurnover), 3));
                                    }
                                    callValue.setText(Util.bigNumVolumeFormat(warStruct.getCallTurnover()));
                                    putValue.setText(Util.bigNumVolumeFormat(warStruct.getPutTurnover()));
                                    callPutRatioBar.refresh(null, warStruct);
                                }
                            });
                        }

                        if (cbbcStruct != null) {
                            SwingUtilities.invokeLater(new Runnable() {
                                public void run() {
                                    cbbcTurnover = cbbcStruct.getAllTurnover();
                                    if ((cbbcTurnover != null) && (mainTurnover != null) && (mainTurnover != 0L)) {
                                        allCBBCValue.setText(Util.bigNumVolumeFormat(cbbcTurnover) + " / "
                                                + Util.percentFormat((cbbcTurnover / (double) mainTurnover), 3));
                                    }
                                    bullValue.setText(Util.bigNumVolumeFormat(cbbcStruct.getBullTurnover()));
                                    bearValue.setText(Util.bigNumVolumeFormat(cbbcStruct.getBearTurnover()));
                                    bullBearRatioBar.refresh(null, cbbcStruct);
                                }
                            });
                        }
                    }
                }
            }
        }
    }

    @Override
    public void setFocus() {
        headerPanel.setFocusable(true);
        headerPanel.requestFocusInWindow();
    }

    public String getScreenType() {
        screenType = StaticConst.SCREEN_TYPE_TOP10;
        return screenType;
    }

    @Override
    public void setColor() {
        headerPanel.setBackground(ResManager.getColor("TurnoverScreen.TitleBarBGColor"));
        titleName.setForeground(ResManager.getColor("TurnoverScreen.TitleTextColor"));

        Color textColor = ResManager.getColor("TurnoverScreen.TextColor");
        Color summaryBGColor = ResManager.getColor("TurnoverScreen.SummaryBG");
        Color callTurnoverBGColor = ResManager.getColor("TurnoverScreen.CallTurnoverBG");
        Color putTurnoverBGColor = ResManager.getColor("TurnoverScreen.PutTurnoverBG");
        Color bullTurnoverBGColor = ResManager.getColor("TurnoverScreen.BullTurnoverBG");
        Color bearTurnoverBGColor = ResManager.getColor("TurnoverScreen.BearTurnoverBG");
        Color ratioBarTextColor = ResManager.getColor("TurnoverScreen.RatioBarTextColor");

        Color warBGColor = ResManager.getColor("TurnoverScreen.WarrantsBG");
        Color cbbcBGColor = ResManager.getColor("TurnoverScreen.CBBCBG");
        Color gridLineColor = ResManager.getColor("TurnoverScreen.GridLineColor");

        summaryInfoPanel.setBackground(summaryBGColor);
        transName.setForeground(textColor);
        allWarName.setForeground(textColor);
        callName.setForeground(textColor);
        putName.setForeground(textColor);
        callPutRatioName.setForeground(textColor);
        allCBBCName.setForeground(textColor);
        bullName.setForeground(textColor);
        bearName.setForeground(textColor);
        bullBearRatioName.setForeground(textColor);
        allWarValue.setForeground(textColor);
        callValue.setForeground(textColor);
        putValue.setForeground(textColor);
        allCBBCValue.setForeground(textColor);
        bullValue.setForeground(textColor);
        bearValue.setForeground(textColor);
        callPutRatioBar.setColors(callTurnoverBGColor, putTurnoverBGColor, ratioBarTextColor);
        callPutRatioBar.setBackground(summaryBGColor);
        bullBearRatioBar.setColors(bullTurnoverBGColor, bearTurnoverBGColor, ratioBarTextColor);
        bullBearRatioBar.setBackground(summaryBGColor);

        tablePanel.setBackground(gridLineColor);
        warTitle.setForeground(textColor);
        warTitle.setBackground(warBGColor);
        cbbcTitle.setForeground(textColor);
        cbbcTitle.setBackground(cbbcBGColor);
        cbbcTableRenderer.setColor();
        warTableRenderer.setColor();
    }

    @Override
    public void setFont() {
        Font warCBBCTurnoverTitleFont = ResManager.getFont("TitleBarBigFont");
        Font warCBBCTurnoverSummaryNameFont = ResManager.getFont("WarCBBCTurnoverSummaryNameFont");
        Font warCBBCTurnoverSummaryValueFont = ResManager.getFont("WarCBBCTurnoverSummaryValueFont");
        Font warCBBCTurnoverBarFont = ResManager.getFont("WarCBBCTurnoverBarFont");
        Font top10WarCBBCTitleFont = ResManager.getFont("Top10WarCBBCTitleFont");
        Font tableNameFont = ResManager.getFont("TableNameFont");
        Font tableContentNameFont = ResManager.getFont("TableContentNameFont");
        Font tableValueFont = ResManager.getFont("TableContentValueFont");

        warCBBCTurnoverTitleFont = new Font(warCBBCTurnoverTitleFont.getName(), warCBBCTurnoverTitleFont.getStyle(), 11);
        warCBBCTurnoverSummaryNameFont = new Font(warCBBCTurnoverSummaryNameFont.getName(),
                warCBBCTurnoverSummaryNameFont.getStyle(), 11);
        warCBBCTurnoverSummaryValueFont = new Font(warCBBCTurnoverSummaryValueFont.getName(),
                warCBBCTurnoverSummaryValueFont.getStyle(), 11);
        warCBBCTurnoverBarFont = new Font(warCBBCTurnoverBarFont.getName(), warCBBCTurnoverBarFont.getStyle(), 11);
        top10WarCBBCTitleFont = new Font(top10WarCBBCTitleFont.getName(), top10WarCBBCTitleFont.getStyle(), 11);
        tableNameFont = new Font(tableNameFont.getName(), tableNameFont.getStyle(), 11);
        tableContentNameFont = new Font(tableContentNameFont.getName(), tableContentNameFont.getStyle(), 11);
        tableValueFont = new Font(tableValueFont.getName(), tableValueFont.getStyle(), 11);

        titleName.setBaseFont(warCBBCTurnoverTitleFont);
        transName.setBaseFont(warCBBCTurnoverSummaryNameFont);
        allWarName.setBaseFont(warCBBCTurnoverSummaryNameFont);
        callName.setBaseFont(warCBBCTurnoverSummaryNameFont);
        putName.setBaseFont(warCBBCTurnoverSummaryNameFont);
        callPutRatioName.setBaseFont(warCBBCTurnoverSummaryNameFont);
        allCBBCName.setBaseFont(warCBBCTurnoverSummaryNameFont);
        bullName.setBaseFont(warCBBCTurnoverSummaryNameFont);
        bearName.setBaseFont(warCBBCTurnoverSummaryNameFont);
        bullBearRatioName.setBaseFont(warCBBCTurnoverSummaryNameFont);

        allWarValue.setBaseFont(warCBBCTurnoverSummaryValueFont);
        callValue.setBaseFont(warCBBCTurnoverSummaryValueFont);
        putValue.setBaseFont(warCBBCTurnoverSummaryValueFont);
        allCBBCValue.setBaseFont(warCBBCTurnoverSummaryValueFont);
        bearValue.setBaseFont(warCBBCTurnoverSummaryValueFont);
        bullValue.setBaseFont(warCBBCTurnoverSummaryValueFont);
        callPutRatioBar.setBaseFont(warCBBCTurnoverBarFont);
        bullBearRatioBar.setBaseFont(warCBBCTurnoverBarFont);

        warTitle.setBaseFont(top10WarCBBCTitleFont);
        cbbcTitle.setBaseFont(top10WarCBBCTitleFont);
        warTableRenderer.setFonts(tableNameFont, tableContentNameFont, tableValueFont);
        cbbcTableRenderer.setFonts(tableNameFont, tableContentNameFont, tableValueFont);

    }

    @Override
    public void setText() {
        titleName.setText(ResManager.getText("TurnoverScreen.titleName"));
        // cbbcMemoBtn.setText("price");
        // warMonitBtn.setText("CBBC");
        warTitle.setText(ResManager.getText("TurnoverScreen.warTitle"));
        cbbcTitle.setText(ResManager.getText("TurnoverScreen.cbbcTitle"));
        transName.setText(ResManager.getText("TurnoverScreen.transName"));
        allWarName.setText(ResManager.getText("TurnoverScreen.allWarName"));
        callName.setText(ResManager.getText("TurnoverScreen.callName"));
        putName.setText(ResManager.getText("TurnoverScreen.putName"));
        callPutRatioName.setText(ResManager.getText("TurnoverScreen.callPutRatioName"));
        allCBBCName.setText(ResManager.getText("TurnoverScreen.allCBBCName"));
        bullName.setText(ResManager.getText("TurnoverScreen.bullName"));
        bearName.setText(ResManager.getText("TurnoverScreen.bearName"));
        bullBearRatioName.setText(ResManager.getText("TurnoverScreen.bullBearRatioName"));

        warTableModel.setText();
        cbbcTableModel.setText();
        // monitorBtn.setToolTipText(ResManager.getText("SingleQuoteScreen.ToolTip_WarMonitoringList"));
        // memoBtn.setToolTipText(ResManager.getText("SingleQuoteScreen.ToolTip_CBBCMonitoringList"));
        setIcon();
        this.setColumnWidth();
    }

    private void setIcon() {
        switch (ResManager.getLanguage()) {
        case ResManager.TC:
            monitorBtn.setIcon(monitor_tcIc);
            memoBtn.setIcon(memo_chIc);
            // memoBtn.setBaseSize(57, 18);
            break;
        case ResManager.SC:
            monitorBtn.setIcon(monitor_scIc);
            memoBtn.setIcon(memo_chIc);
            // memoBtn.setBaseSize(57, 18);
            break;
        case ResManager.ENG:
            monitorBtn.setIcon(monitor_enIc);
            memoBtn.setIcon(memo_enIc);
            // memoBtn.setBaseSize(34, 18);
            break;
        default:
            break;
        }
    }

    @Override
    public boolean isBelongToFIQ() {
        return false;
    }
}
