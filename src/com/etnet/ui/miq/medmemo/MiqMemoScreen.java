package com.etnet.ui.miq.medmemo;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.ComboBoxModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.Border;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.network.Sender;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.fieldstruct.MemoStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.ImagePanel;
import com.etnet.ui.memo.MemoTableModel;
import com.etnet.ui.memo.bean.DataAccess;
import com.etnet.ui.memo.bean.InfoComparator;
import com.etnet.ui.translog.Util;

public class MiqMemoScreen extends Screen {
    public static final int EXPIRING_WAR_TAG = 0;
    public static final int NEW_LISTING_WAR_TAG = 1;
    public static final int CALLING_CBBC_TAG = 2;
    public static final int CALLED_CBBC_TAG = 3;
    public static final int EXPIRING_CBBC_TAG = 4;
    public static final int NEW_LISTING_CBBC_TAG = 5;
    private int currTag = CALLING_CBBC_TAG;

    private static final int SHORT_INTERVAL = 15 * 1000;
    private static final int LONG_INTERVAL = 15 * 1000;

    private JPanel headerPanel;
    // private IQTrapezoidTagPanel tagPanel;
    private IQComboBox titleComboBox;
    private TitleModel titleModel;
    private IQLabel dateLabel;
    private IQComboBox dateListBox;
    private ComboBoxModel[] dateComboBoxModels;
    private ComboBoxModel comboBoxModel = null;

    private ImageIcon monitor_enIc = ResManager.getIcon(StaticConst.ICON_LINK_MED_MONITOR_EN);
    private ImageIcon monitor_tcIc = ResManager.getIcon(StaticConst.ICON_LINK_MED_MONITOR_TC);
    private ImageIcon monitor_scIc = ResManager.getIcon(StaticConst.ICON_LINK_MED_MONITOR_SC);
    private ImageIcon turnover_enIc = ResManager.getIcon(StaticConst.ICON_LINK_MED_TURNOVER_EN);
    private ImageIcon turnover_chIc = ResManager.getIcon(StaticConst.ICON_LINK_MED_TURNOVER_CH);
    // private ImagePanel monitorBtn = new ImagePanel(ResManager.getIcon(StaticConst.ICON_LINK_MED_MONITOR));
    // private ImagePanel turnoverBtn = new ImagePanel(ResManager.getIcon(StaticConst.ICON_LINK_MED_TURNOVER));
    private ImagePanel monitorBtn = new ImagePanel();
    private ImagePanel turnoverBtn = new ImagePanel();

    private IQScrollPane scrollPane;
    private IQLabel cornerLabel;
    private IQTable dataTable;

    private DataAccess callingCBBCDataAccess;
    private DataAccess calledCBBCDataAccess;
    private DataAccess expiringCBBCDataAccess;
    private DataAccess newCBBCDataAccess;
    private DataAccess expiringWarDataAccess;
    private DataAccess newWarDataAccess;

    private MemoTableModel callingCBBCTableModel = new MemoTableModel(MiqMemoScreen.CALLING_CBBC_TAG);
    private MemoTableModel calledCBBCTableModel = new MemoTableModel(MiqMemoScreen.CALLED_CBBC_TAG);
    private MemoTableModel expiringCBBCTableModel = new MemoTableModel(MiqMemoScreen.EXPIRING_CBBC_TAG);
    private MemoTableModel newCBBCTableModel = new MemoTableModel(MiqMemoScreen.NEW_LISTING_CBBC_TAG);
    private MemoTableModel expiringWarTableModel = new MemoTableModel(MiqMemoScreen.EXPIRING_WAR_TAG);
    private MemoTableModel newWarTableModel = new MemoTableModel(MiqMemoScreen.NEW_LISTING_WAR_TAG);

    private MedMemoTableCellRender callingCBBCTableCellRender = new MedMemoTableCellRender(
            MiqMemoScreen.CALLING_CBBC_TAG);
    private MedMemoTableCellRender calledCBBCTableCellRender = new MedMemoTableCellRender(MiqMemoScreen.CALLED_CBBC_TAG);
    private MedMemoTableCellRender expiringCBBCTableCellRender = new MedMemoTableCellRender(
            MiqMemoScreen.EXPIRING_CBBC_TAG);
    private MedMemoTableCellRender newCBBCTableCellRender = new MedMemoTableCellRender(
            MiqMemoScreen.NEW_LISTING_CBBC_TAG);
    private MedMemoTableCellRender expiringWarTableCellRender = new MedMemoTableCellRender(
            MiqMemoScreen.EXPIRING_WAR_TAG);
    private MedMemoTableCellRender newWarTableCellRender = new MedMemoTableCellRender(MiqMemoScreen.NEW_LISTING_WAR_TAG);

    private List<String> callingCBBCFieldID = new ArrayList<String>();
    private List<String> calledCBBCFieldID = new ArrayList<String>();
    private List<String> expiringWarFieldID = new ArrayList<String>();
    private List<String> newListingWarFieldID = new ArrayList<String>();
    private List<String> expiringCBBCFieldID = new ArrayList<String>();
    private List<String> newListingCBBCFieldID = new ArrayList<String>();

    private List<String> underlyingfieldIDList = new ArrayList<String>();
    private List<String> fieldIdList = callingCBBCFieldID;
    private DataAccess dataAccess;
    private AbstractTableModel model = null;
    private MedMemoTableCellRender renderer = null;

    private Map<Integer, Integer> callingCBBCSortMap = new HashMap<Integer, Integer>();
    private Map<Integer, Integer> calledCBBCSortMap = new HashMap<Integer, Integer>();
    private Map<Integer, Integer> expiringCBBCSortMap = new HashMap<Integer, Integer>();
    private Map<Integer, Integer> newCBBCSortMap = new HashMap<Integer, Integer>();
    private Map<Integer, Integer> expiringWarSortMap = new HashMap<Integer, Integer>();
    private Map<Integer, Integer> newWarSortMap = new HashMap<Integer, Integer>();

    private boolean hasGotTradingDays = false;
    private String selectedDate = null;
    private String type = Sender.FIELD_HIGH_CBBC;

    public MiqMemoScreen(Integer ID) {
        super(ID);
        this.creatGUI();
        this.setColor();
        this.setFont();
        this.setText();
        titleComboBox.setSelectedIndex(CALLING_CBBC_TAG);
        this.configFieldID();
        this.configSortColumn();
    }

    private void configSortColumn() {
        callingCBBCSortMap.clear();
        calledCBBCSortMap.clear();
        expiringCBBCSortMap.clear();
        newCBBCSortMap.clear();
        expiringWarSortMap.clear();
        newWarSortMap.clear();

        callingCBBCSortMap.put(0, InfoComparator.ORDER_BY_CODE);
        callingCBBCSortMap.put(1, InfoComparator.ORDER_BY_NAME);
        callingCBBCSortMap.put(2, InfoComparator.ORDER_BY_TYPE);
        callingCBBCSortMap.put(3, InfoComparator.ORDER_BY_UNDERLYING_NAME);
        callingCBBCSortMap.put(4, InfoComparator.ORDER_BY_EXERCISE_PRICE);
        callingCBBCSortMap.put(5, InfoComparator.ORDER_BY_CALL_PRICE);
        callingCBBCSortMap.put(6, InfoComparator.ORDER_BY_CHG_TO_CALL_PRICE);
        callingCBBCSortMap.put(7, InfoComparator.ORDER_BY_PER_CHG_TO_CALL_PRICE);

        calledCBBCSortMap.put(0, InfoComparator.ORDER_BY_CODE);
        calledCBBCSortMap.put(1, InfoComparator.ORDER_BY_NAME);
        calledCBBCSortMap.put(2, InfoComparator.ORDER_BY_TYPE);
        calledCBBCSortMap.put(3, InfoComparator.ORDER_BY_EXERCISE_PRICE);
        calledCBBCSortMap.put(4, InfoComparator.ORDER_BY_CALL_PRICE);

        expiringCBBCSortMap.put(0, InfoComparator.ORDER_BY_CODE);
        expiringCBBCSortMap.put(1, InfoComparator.ORDER_BY_NAME);
        expiringCBBCSortMap.put(2, InfoComparator.ORDER_BY_TYPE);
        expiringCBBCSortMap.put(3, InfoComparator.ORDER_BY_LAST_TRAN_DAY);
        expiringCBBCSortMap.put(4, InfoComparator.ORDER_BY_EXERCISE_PRICE);
        expiringCBBCSortMap.put(5, InfoComparator.ORDER_BY_CALL_PRICE);
        expiringCBBCSortMap.put(6, InfoComparator.ORDER_BY_G_RATIO);

        newCBBCSortMap.put(0, InfoComparator.ORDER_BY_CODE);
        newCBBCSortMap.put(1, InfoComparator.ORDER_BY_NAME);
        newCBBCSortMap.put(2, InfoComparator.ORDER_BY_TYPE);
        newCBBCSortMap.put(3, InfoComparator.ORDERY_BY_ISSUE_QTY);
        newCBBCSortMap.put(4, InfoComparator.ORDER_BY_ISSUE_PRICE);
        newCBBCSortMap.put(5, InfoComparator.ORDER_BY_EXERCISE_PRICE);
        newCBBCSortMap.put(6, InfoComparator.ORDER_BY_E_RATIO);

        expiringWarSortMap.put(0, InfoComparator.ORDER_BY_CODE);
        expiringWarSortMap.put(1, InfoComparator.ORDER_BY_NAME);
        expiringWarSortMap.put(2, InfoComparator.ORDER_BY_TYPE);
        expiringWarSortMap.put(3, InfoComparator.ORDER_BY_LAST_TRAN_DAY);
        expiringWarSortMap.put(4, InfoComparator.ORDER_BY_EXERCISE_PRICE);
        expiringWarSortMap.put(5, InfoComparator.ORDER_BY_PER_IV);
        expiringWarSortMap.put(6, InfoComparator.ORDER_BY_PER_MONEYNESS);

        newWarSortMap.put(0, InfoComparator.ORDER_BY_CODE);
        newWarSortMap.put(1, InfoComparator.ORDER_BY_NAME);
        newWarSortMap.put(2, InfoComparator.ORDER_BY_TYPE);
        newWarSortMap.put(3, InfoComparator.ORDERY_BY_ISSUE_QTY);
        newWarSortMap.put(4, InfoComparator.ORDER_BY_EXERCISE_PRICE);
        newWarSortMap.put(5, InfoComparator.ORDER_BY_E_RATIO);
    }

    public void creatGUI() {
        headerPanel = new JPanel();
        Border border_01 = BorderFactory.createMatteBorder(0, 0, 1, 0, Color.WHITE);
        Border border_02 = BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(163, 163, 163));
        Border border_03 = BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(213, 211, 215));
        Border compoundBorder = BorderFactory.createCompoundBorder(border_02, border_01);
        // headerPanel.setBorder(BorderFactory.createCompoundBorder(border_03, compoundBorder));

        titleComboBox = new IQComboBox();
        titleModel = new TitleModel();
        titleComboBox.setModel(titleModel);
        titleComboBox.addItemListener(new ItemListener() {

            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() != ItemEvent.DESELECTED)
                    changeTag(titleComboBox.getSelectedIndex());
            }

        });

        dateLabel = new IQLabel();
        dateLabel.setHorizontalAlignment(SwingConstants.CENTER);
        dateListBox = new IQComboBox();
        dateListBox.addItemListener(new ComboBoxListener());

        // tagPanel = new IQTrapezoidTagPanel() {
        // public void createGUI() {
        // this.setTagHeight(20); // 33
        // this.setForespace(1);
        // this.setTagStart(1);
        //
        // ArrayList<String> titleList = new ArrayList<String>();
        // this.setTitles(titleList);
        // this.addMouseListener(new MouseAdapter() {
        // public void mousePressed(MouseEvent e) {
        // int changed = actionMouse(e);
        // if (changed == IQTrapezoidTagPanel.TAG_CHANGED) {
        // changeTag(tagPanel.getSelectedIndex());
        // }
        // }
        // });
        // }
        // };
        //
        // tagPanel.setSelectedIndex(CALLING_CBBC_TAG);
        // tagPanel.setRoundRectStyle(true);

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
        turnoverBtn.addMouseListener(new MouseAdapter() {

            public void mousePressed(MouseEvent e) {
                IQController.getInstance().userPressedMenuitem(IQClient.MED_WAR_CBBC_ID,
                                                               IQController.putOption(IQClient.MED_WAR_CBBC_ID, null));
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
        turnoverBtn.setBaseSize(baseWidth, baseHeight);
        // double width = 600d;
        double width = 570d;
        double height = 310d;
        final double BH = 20D;
        double[][] size = { { TableLayout.FILL }, { BH / height, TableLayout.FILL } };
        double[][] topPanelSize = {
                { 3 / width, 130 / width, 60 / width, 90 / width, TableLayout.FILL, 55 / width, 2, 55 / width, 3 },
                { 1, TableLayout.FILL, 1 } };

        headerPanel.setLayout(new TableLayout(topPanelSize));
        // headerPanel.add(tagPanel, "1, 1, 1, 2");
        headerPanel.add(titleComboBox, "1, 1, 1, 2");
        headerPanel.add(dateLabel, "2, 1");
        headerPanel.add(dateListBox, "3, 1");
        headerPanel.add(monitorBtn, "5, 1");
        headerPanel.add(turnoverBtn, "7, 1");

        callingCBBCDataAccess = new DataAccess();
        callingCBBCDataAccess.setCallingCBBC(true);
        callingCBBCDataAccess.setOrder(InfoComparator.ORDER_BY_UNDERLYING_NAME);
        calledCBBCDataAccess = new DataAccess();
        expiringCBBCDataAccess = new DataAccess();
        newCBBCDataAccess = new DataAccess();
        expiringWarDataAccess = new DataAccess();
        newWarDataAccess = new DataAccess();

        callingCBBCTableCellRender.setDataAccess(callingCBBCDataAccess);
        callingCBBCTableCellRender.setSortColumn(3);
        calledCBBCTableCellRender.setDataAccess(calledCBBCDataAccess);
        expiringCBBCTableCellRender.setDataAccess(expiringCBBCDataAccess);
        newCBBCTableCellRender.setDataAccess(newCBBCDataAccess);
        expiringWarTableCellRender.setDataAccess(expiringWarDataAccess);
        newWarTableCellRender.setDataAccess(newWarDataAccess);

        callingCBBCTableModel.setDataAccess(callingCBBCDataAccess);
        calledCBBCTableModel.setDataAccess(calledCBBCDataAccess);
        expiringCBBCTableModel.setDataAccess(expiringCBBCDataAccess);
        newCBBCTableModel.setDataAccess(newCBBCDataAccess);
        expiringWarTableModel.setDataAccess(expiringWarDataAccess);
        newWarTableModel.setDataAccess(newWarDataAccess);

        dataAccess = callingCBBCDataAccess;
        model = callingCBBCTableModel;
        renderer = callingCBBCTableCellRender;

        dataTable = new IQTable();
        dataTable.setRowHeight(15);
        dataTable.setModel(model);
        dataTable.setDefaultRenderer(Object.class, renderer);
        dataTable.setRowSelectionAllowed(false);
        dataTable.setShowGrid(false);
        dataTable.setIntercellSpacing(new Dimension(0, 0));
        this.setColumnWidth();

        JTableHeader th = dataTable.getTableHeader();
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(renderer);
        th.addMouseListener(new SortColumnListener(dataTable));

        cornerLabel = new IQLabel();
        cornerLabel.setOpaque(true);
        scrollPane = new IQScrollPane();
        scrollPane.getViewport().add(dataTable, null);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, cornerLabel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        dataTable.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int column = dataTable.columnAtPoint(e.getPoint());
                if (column == 0) {
                    dataTable.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                } else {
                    dataTable.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
                }
            }

        });
        dataTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = dataTable.rowAtPoint(e.getPoint());
                int col = dataTable.columnAtPoint(e.getPoint());
                Object obj = dataTable.getModel().getValueAt(row, 0);
                if (obj != null) {
                    String code = obj.toString();
                    if (e.getClickCount() >= 2) {
                        IQController.getInstance().userPressedMenuitem(
                                                                       IQClient.MED_SINGLE_QUOTE_ID,
                                                                       IQController
                                                                               .putCode(IQClient.MED_SINGLE_QUOTE_ID,
                                                                                        code));
                    }
                }
            }
        });
        this.setLayout(new TableLayout(size));
        this.add(headerPanel, "0,0");
        this.add(scrollPane, "0,1");
    }

    private void configFieldID() {
        callingCBBCFieldID.clear();
        newListingWarFieldID.clear();
        expiringWarFieldID.clear();
        newListingCBBCFieldID.clear();
        expiringCBBCFieldID.clear();
        calledCBBCFieldID.clear();

        callingCBBCFieldID.add(ResManager.getFieldID("code"));
        callingCBBCFieldID.add(ResManager.getFieldID("nameTChi"));
        callingCBBCFieldID.add(ResManager.getFieldID("nameSChi"));
        callingCBBCFieldID.add(ResManager.getFieldID("nameEng"));
        callingCBBCFieldID.add(ResManager.getFieldID("secType"));
        callingCBBCFieldID.add(ResManager.getFieldID("exercsePrice"));
        callingCBBCFieldID.add(ResManager.getFieldID("callPrice"));
        callingCBBCFieldID.add(ResManager.getFieldID("ChgToCallPrice"));
        callingCBBCFieldID.add(ResManager.getFieldID("PerChgToCallPrice"));

        /* underlying */
        underlyingfieldIDList.clear();
        underlyingfieldIDList.add(ResManager.getFieldID("nameTChi"));
        underlyingfieldIDList.add(ResManager.getFieldID("nameSChi"));
        underlyingfieldIDList.add(ResManager.getFieldID("nameEng"));

        calledCBBCFieldID.add(ResManager.getFieldID("code"));
        calledCBBCFieldID.add(ResManager.getFieldID("nameTChi"));
        calledCBBCFieldID.add(ResManager.getFieldID("nameSChi"));
        calledCBBCFieldID.add(ResManager.getFieldID("nameEng"));
        calledCBBCFieldID.add(ResManager.getFieldID("secType"));
        calledCBBCFieldID.add(ResManager.getFieldID("exercsePrice"));
        calledCBBCFieldID.add(ResManager.getFieldID("callPrice"));

        expiringCBBCFieldID.add(ResManager.getFieldID("code"));
        expiringCBBCFieldID.add(ResManager.getFieldID("nameTChi"));
        expiringCBBCFieldID.add(ResManager.getFieldID("nameSChi"));
        expiringCBBCFieldID.add(ResManager.getFieldID("nameEng"));
        expiringCBBCFieldID.add(ResManager.getFieldID("secType"));
        expiringCBBCFieldID.add(ResManager.getFieldID("lastTradingDate"));
        expiringCBBCFieldID.add(ResManager.getFieldID("exercsePrice"));
        expiringCBBCFieldID.add(ResManager.getFieldID("callPrice"));
        expiringCBBCFieldID.add(ResManager.getFieldID("gearingRatio"));

        newListingCBBCFieldID.add(ResManager.getFieldID("code"));
        newListingCBBCFieldID.add(ResManager.getFieldID("nameTChi"));
        newListingCBBCFieldID.add(ResManager.getFieldID("nameSChi"));
        newListingCBBCFieldID.add(ResManager.getFieldID("nameEng"));
        newListingCBBCFieldID.add(ResManager.getFieldID("secType"));
        newListingCBBCFieldID.add(ResManager.getFieldID("unitsIssued"));
        newListingCBBCFieldID.add(ResManager.getFieldID("IssuePrice"));
        newListingCBBCFieldID.add(ResManager.getFieldID("exercsePrice"));
        newListingCBBCFieldID.add(ResManager.getFieldID("entitlementRatio"));

        expiringWarFieldID.add(ResManager.getFieldID("code"));
        expiringWarFieldID.add(ResManager.getFieldID("nameTChi"));
        expiringWarFieldID.add(ResManager.getFieldID("nameSChi"));
        expiringWarFieldID.add(ResManager.getFieldID("nameEng"));
        expiringWarFieldID.add(ResManager.getFieldID("secType"));
        expiringWarFieldID.add(ResManager.getFieldID("lastTradingDate"));
        expiringWarFieldID.add(ResManager.getFieldID("exercsePrice"));
        expiringWarFieldID.add(ResManager.getFieldID("perIV"));
        expiringWarFieldID.add(ResManager.getFieldID("PerMoneyness"));

        newListingWarFieldID.add(ResManager.getFieldID("code"));
        newListingWarFieldID.add(ResManager.getFieldID("nameTChi"));
        newListingWarFieldID.add(ResManager.getFieldID("nameSChi"));
        newListingWarFieldID.add(ResManager.getFieldID("nameEng"));
        newListingWarFieldID.add(ResManager.getFieldID("secType"));
        newListingWarFieldID.add(ResManager.getFieldID("unitsIssued"));
        newListingWarFieldID.add(ResManager.getFieldID("exercsePrice"));
        newListingWarFieldID.add(ResManager.getFieldID("entitlementRatio"));
    }

    private void changeTag(int index) {
        // currTag = index;
        if (commandController == null || model == null) {
            return;
        }
        String oldType = type;

        comboBoxModel = null;
        model = null;
        renderer = null;
        DataAccess newDataAccess = null;
        List<String> newFieldIdList = null;
        switch (index) {
        case CALLING_CBBC_TAG: {
            comboBoxModel = dateComboBoxModels[CALLING_CBBC_TAG];
            model = callingCBBCTableModel;
            renderer = callingCBBCTableCellRender;
            newDataAccess = callingCBBCDataAccess;
            newFieldIdList = callingCBBCFieldID;
            type = Sender.FIELD_HIGH_CBBC;
            break;
        }
        case CALLED_CBBC_TAG: {
            comboBoxModel = dateComboBoxModels[CALLED_CBBC_TAG];
            model = calledCBBCTableModel;
            renderer = calledCBBCTableCellRender;
            newDataAccess = calledCBBCDataAccess;
            newFieldIdList = calledCBBCFieldID;
            type = Sender.FIELD_CALLED_CBBC;
            break;
        }
        case EXPIRING_CBBC_TAG: {
            comboBoxModel = dateComboBoxModels[EXPIRING_CBBC_TAG];
            model = expiringCBBCTableModel;
            renderer = expiringCBBCTableCellRender;
            newDataAccess = expiringCBBCDataAccess;
            newFieldIdList = expiringCBBCFieldID;
            type = Sender.FIELD_EXPIR_CBBC;
            break;
        }
        case NEW_LISTING_CBBC_TAG: {
            comboBoxModel = dateComboBoxModels[NEW_LISTING_CBBC_TAG];
            model = newCBBCTableModel;
            renderer = newCBBCTableCellRender;
            newDataAccess = newCBBCDataAccess;
            newFieldIdList = newListingCBBCFieldID;
            type = Sender.FIELD_NEW_CBBC;
            break;
        }
        case EXPIRING_WAR_TAG: {
            comboBoxModel = dateComboBoxModels[EXPIRING_WAR_TAG];
            model = expiringWarTableModel;
            renderer = expiringWarTableCellRender;
            newDataAccess = expiringWarDataAccess;
            newFieldIdList = expiringWarFieldID;
            type = Sender.FIELD_EXPIR_WARR;
            break;
        }
        case NEW_LISTING_WAR_TAG: {
            comboBoxModel = dateComboBoxModels[NEW_LISTING_WAR_TAG];
            model = newWarTableModel;
            renderer = newWarTableCellRender;
            newDataAccess = newWarDataAccess;
            newFieldIdList = newListingWarFieldID;
            type = Sender.FIELD_NEW_WARR;
            break;
        }
        default: {
            System.err.println("err tag !");
        }
        }

        commandController.unsubscribeMemo(selectedDate, oldType, MiqMemoScreen.this);
        this.changCodeList(new ArrayList<String>());
        model.fireTableStructureChanged();
        currTag = index;

        dateListBox.setModel(comboBoxModel);
        dataTable.setModel(model);
        dataTable.setDefaultRenderer(Object.class, renderer);
        dataTable.getTableHeader().setDefaultRenderer(renderer);
        model.fireTableStructureChanged();
        this.setColumnWidth();

        selectedDate = (String) dateListBox.getSelectedItem();
        fieldIdList = newFieldIdList;
        dataAccess = newDataAccess;
        this.setCodeListTimerStatus(true);
    }

    private class ComboBoxListener implements ItemListener {
        public void itemStateChanged(ItemEvent e) {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                String date = (String) ((IQComboBox) e.getSource()).getSelectedItem();
                commandController.unsubscribeMemo(selectedDate, type, MiqMemoScreen.this);
                selectedDate = date;
                changCodeList(new ArrayList<String>());
                setCodeListTimerStatus(true);
            }
        }
    }

    class SortColumnListener extends MouseAdapter {
        protected JTable table;

        public SortColumnListener(JTable table) {
            this.table = table;
        }

        public void mouseClicked(MouseEvent e) {
            TableColumnModel columnModel = table.getColumnModel();
            final int columnIndex = columnModel.getColumnIndexAtX(e.getX());

            doMouseClick(columnIndex);
            table.getTableHeader().repaint();
        }
    }

    class TitleModel extends DefaultComboBoxModel {

        public TitleModel() {
            changeLang();
        }

        public void changeLang() {
            // List<String> titleList = tagPanel.getTitles();
            // titleList.clear();
            removeAllElements();
            addElement(ResManager.getText("MemoScreen.ExpiringWarTitle"));
            addElement(ResManager.getText("MemoScreen.NewWarTitle"));
            addElement(ResManager.getText("MemoScreen.CallingCBBCTitle"));
            addElement(ResManager.getText("MemoScreen.CalledCBBCTitle"));
            addElement(ResManager.getText("MemoScreen.ExpiringCBBCTitle"));
            addElement(ResManager.getText("MemoScreen.NewCBBCTitle"));
        }
    }

    private void doMouseClick(int columnIndex) {
        int oldOrder = dataAccess.getOrder();
        int newOrder = -1;

        switch (currTag) {
        case MiqMemoScreen.CALLING_CBBC_TAG:
            newOrder = callingCBBCSortMap.get(columnIndex);
            break;
        case MiqMemoScreen.CALLED_CBBC_TAG:
            newOrder = calledCBBCSortMap.get(columnIndex);
            break;
        case MiqMemoScreen.EXPIRING_CBBC_TAG:
            newOrder = expiringCBBCSortMap.get(columnIndex);
            break;
        case MiqMemoScreen.NEW_LISTING_CBBC_TAG:
            newOrder = newCBBCSortMap.get(columnIndex);
            break;
        case MiqMemoScreen.EXPIRING_WAR_TAG:
            newOrder = expiringWarSortMap.get(columnIndex);
            break;
        case MiqMemoScreen.NEW_LISTING_WAR_TAG:
            newOrder = newWarSortMap.get(columnIndex);
            break;
        }

        if (newOrder != -1) {
            if (newOrder == oldOrder) {
                dataAccess.setAsc(!dataAccess.isAsc());
            } else {
                renderer.setSortColumn(columnIndex);
                dataAccess.setOrder(newOrder);
                dataAccess.setAsc(true);
            }
            dataAccess.reOrder();
        }

        model.fireTableRowsUpdated(-1, -1);
        setColumnWidth();
        model.fireTableDataChanged();

    }

    ActionListener codeListAction = new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            getCodeList();
        }
    };

    Timer codeListTimer = new Timer(5 * 1000, codeListAction);

    public void setCodeListTimerStatus(boolean start) {
        getCodeList();
    }

    public void getCodeList() {
        this.getCommandController().subscribeMemo(selectedDate, type, MiqMemoScreen.this);
    }

    private int getDelayTime(int type) {
        int time = MiqMemoScreen.LONG_INTERVAL;
        switch (type) {
        case MiqMemoScreen.CALLING_CBBC_TAG:
            time = MiqMemoScreen.SHORT_INTERVAL;
            break;
        case MiqMemoScreen.CALLED_CBBC_TAG:
            time = MiqMemoScreen.SHORT_INTERVAL;
            break;
        case MiqMemoScreen.EXPIRING_CBBC_TAG:
            break;
        case MiqMemoScreen.NEW_LISTING_CBBC_TAG:
            break;
        case MiqMemoScreen.EXPIRING_WAR_TAG:
            break;
        case MiqMemoScreen.NEW_LISTING_WAR_TAG:
            break;
        }
        return time;
    }

    public void active(String code) {
        if (!isActive()) {
            if (!hasGotTradingDays) {
                getTradingDays();
            }
            // this.getCommandController().subscribeMemo(selectedDate, type, MemoScreen.this);
            this.setCodeListTimerStatus(true);
            this.setActive(true);
            this.setFocus();
        }
    }

    private void getTradingDays() {
        if (dateComboBoxModels == null) {
            Vector<String> tranDayVector = StaticDataController.getTradingDay();
            // System.out.println("tranDayVector = " + tranDayVector);

            SimpleDateFormat srcDateFormat = new SimpleDateFormat("yyyyMMdd");
            SimpleDateFormat desDateFormat = new SimpleDateFormat("yyyy-MM-dd");
            Vector<String> tempVector = null;
            tempVector = new Vector<String>();
            for (String dayStr : tranDayVector) {
                try {
                    dayStr = desDateFormat.format(srcDateFormat.parse(dayStr));
                    tempVector.add(dayStr);
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }

            // String today = desDateFormat.format(new Date());
            String today = null;
            try {
                today = desDateFormat.format(srcDateFormat.parse(Util.getToday()));
            } catch (ParseException e) {
                e.printStackTrace();
            }
            int pos = tempVector.indexOf(today);

            if (pos == -1) {
                pos = 5;
            }

            int max = 5;
            int[] fromIndex = new int[6];
            fromIndex[0] = pos;
            fromIndex[1] = pos;
            fromIndex[2] = pos;
            fromIndex[3] = pos - max + 1;
            fromIndex[4] = pos;
            fromIndex[5] = pos;

            dateComboBoxModels = new ComboBoxModel[6];
            for (int i = 0; i < dateComboBoxModels.length; i++) {
                if (i == 2) {
                    dateComboBoxModels[i] = new DefaultComboBoxModel(new String[] { today });
                } else if ((i == 1) || (i == 5)) {
                    Object[] objArray = tempVector.subList(fromIndex[i], fromIndex[i] + (max - 2)).toArray();
                    dateComboBoxModels[i] = new DefaultComboBoxModel(objArray);
                } else {
                    Object[] objArray = tempVector.subList(fromIndex[i], fromIndex[i] + max).toArray();
                    dateComboBoxModels[i] = new DefaultComboBoxModel(objArray);
                }
                dateComboBoxModels[i].setSelectedItem(today);
            }

            dateListBox.setModel(dateComboBoxModels[2]);
            selectedDate = (String) dateComboBoxModels[2].getSelectedItem();
        }
    }

    private List<String> getUnderlyingCodeList(List<String> codeList) {
        List<String> underlyingCodeList = new ArrayList<String>();
        if (codeList != null) {
            String underlyingCode = null;
            Set<String> set = new HashSet<String>();
            for (String secCode : codeList) {
                underlyingCode = Util.getUnderlyingCode(secCode);
                if ((underlyingCode != null) && (!underlyingCode.trim().equalsIgnoreCase(""))) {
                    set.add(underlyingCode);
                }
            }

            if (set != null) {
                underlyingCodeList.addAll(set);
            }
        }
        return underlyingCodeList;
    }

    public void clearData() {
    }

    public void inactive() {
        if (isActive()) {
            // this.setCodeListTimerStatus(false);
            commandController.unsubscribeMemo(selectedDate, type, this);
            this.changCodeList(new ArrayList<String>());
            this.setActive(false);
        }
    }

    public void update(DataStruct obj) {
        final DataStruct dataStruct = obj;
        if ((dataStruct != null) && (dataStruct instanceof QuoteQueue)) {
            // System.out.println("update QuoteQueue");
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    QuoteQueue queue = (QuoteQueue) dataStruct;
                    updateCodeList(queue);
                    dataAccess.updateData(queue);
                    model.fireTableDataChanged();
                }
            });
        }
    }

    public void updateCodeList(QuoteQueue queue) {
        if (queue != null) {
            for (int i = 0; i < queue.size(); i++) {
                QuoteStruct struct = queue.getStruct(i);
                if (struct != null) {
                    Map<String, Object> map = struct.getFieldValueMap();
                    Object obj = map.get(type);
                    if (obj != null) {
                        String[] codeList = ((MemoStruct) obj).getMemo();
                        // System.out.println("---> updateCodeList codeList = " +
                        // TempUtil.getPrintedArrayString(codeList));

                        if ((codeList != null) && (codeList.length > 0)) {
                            if (type == Sender.FIELD_HIGH_CBBC) {
                                Set<String> oldCallingCBBCList = dataAccess.getDataListMap().keySet();
                                List<String> newCallingCBBCList = new ArrayList<String>();
                                newCallingCBBCList.addAll(oldCallingCBBCList);

                                for (String code : codeList) {
                                    if (code.endsWith("A")) {
                                        newCallingCBBCList.add(code.substring(0, 5));
                                    } else if (code.endsWith("D")) {
                                        newCallingCBBCList.remove(code.substring(0, 5));
                                    }
                                }

                                // System.out.println("---> updateCodeList  size = " + newCallingCBBCList.size() +
                                // ", newCallingCBBCList = " + newCallingCBBCList);
                                changCodeList(newCallingCBBCList);
                            } else if (type == Sender.FIELD_CALLED_CBBC) {
                                Set<String> oldCalledCBBCList = dataAccess.getDataListMap().keySet();
                                List<String> newCalledCBBCList = new ArrayList<String>();

                                newCalledCBBCList.addAll(oldCalledCBBCList);
                                newCalledCBBCList.addAll(Arrays.asList(codeList));

                                // System.out.println("---> updateCodeList  size = " + newCalledCBBCList.size() +
                                // ", newCalledCBBCList = " + newCalledCBBCList);
                                changCodeList(newCalledCBBCList);
                            } else {
                                changCodeList(Arrays.asList(codeList));
                            }
                        }
                    }
                }
            }
        }
    }

    private void changCodeList(List<String> codeList) {
        List<String>[] codeArray = dataAccess.changeCodeList(codeList);
        if (codeArray != null) {
            List<String> removeList = codeArray[0];
            List<String> addList = codeArray[1];

            if (currTag == MiqMemoScreen.CALLING_CBBC_TAG) {
                /* add or remove underly */
                if ((removeList != null) && (removeList.size() > 0)) {
                    commandController.unSubscribeCode(getUnderlyingCodeList(removeList), underlyingfieldIDList, this);
                }
                if ((addList != null) && (addList.size() > 0)) {
                    commandController.subscribeCode(getUnderlyingCodeList(addList), underlyingfieldIDList, this);
                }
            }

            /* add or remove warrant, cbbc */
            if ((removeList != null) && (removeList.size() > 0)) {
                commandController.unSubscribeCode(removeList, fieldIdList, this);
            }
            if ((addList != null) && (addList.size() > 0)) {
                commandController.subscribeCode(addList, fieldIdList, this);
            }
            model.fireTableDataChanged();

            // SwingUtilities.invokeLater(new Runnable()
            // {
            // public void run()
            // {
            // model.fireTableDataChanged();
            // }
            // });
        }
    }

    private void setColumnWidth() {
        switch (currTag) {
        case MiqMemoScreen.CALLING_CBBC_TAG:
            // Util.setColumnWidth(dataTable, new int[] { 72, 140, 100, 180, 100, 100, 100, 100 });
            Util.setColumnWidth(dataTable, new int[] { 72, 160 + 10, 80, 180 - 10 - 20, 100 + 20, 100, 100 - 10,
                    100 + 10 });
            break;
        case MiqMemoScreen.CALLED_CBBC_TAG:
            Util.setColumnWidth(dataTable, new int[] { 72, 212, 122, 242, 241 });
            break;
        case MiqMemoScreen.EXPIRING_CBBC_TAG:
            Util.setColumnWidth(dataTable, new int[] { 72, 190, 73, 137, 144, 137, 136 });
            break;
        case MiqMemoScreen.NEW_LISTING_CBBC_TAG:
            Util.setColumnWidth(dataTable, new int[] { 72, 176, 63, 148, 132, 153, 152, 146 });
            break;
        case MiqMemoScreen.EXPIRING_WAR_TAG:
            Util.setColumnWidth(dataTable, new int[] { 72, 176, 66, 144, 147, 151, 133 });
            break;
        case MiqMemoScreen.NEW_LISTING_WAR_TAG:
            Util.setColumnWidth(dataTable, new int[] { 72, 195, 73, 177, 184, 171 });
            break;
        }
    }

    @Override
    public void keyPressed(int key) {
        switch (key) {
        // case ScreenAction.KEY_DIVIDE: {
        // int index = (currTag + 1) % 6;
        // tagPanel.setSelectedIndex(index);
        // this.changeTag(index);
        // break;
        // }
        case ScreenAction.KEY_ADD: {
            scrollPane.scroll(SwingConstants.VERTICAL, 1);
            break;
        }
        case ScreenAction.KEY_SUBTRANT: {
            scrollPane.scroll(SwingConstants.VERTICAL, -1);
            break;
        }
        default:
            break;
        }
    }

    @Override
    public void setFocus() {
        dateListBox.requestFocusInWindow();
    }

    public String getScreenType() {
        screenType = StaticConst.SCREEN_TYPE_MEMO;
        return screenType;
    }

    @Override
    public void setColor() {
        headerPanel.setBackground(ResManager.getColor("MemoScreen.TitleBarBGColor"));
        // tagPanel.setBackground(ResManager.getColor("MemoScreen.TitleBarBGColor"));
        // tagPanel.setUnSelectedTabBgColor(ResManager.getColor("MemoScreen.UnselectedTabsBGColor"));
        // tagPanel.setUnSelectedTagTitleColor(ResManager.getColor("MemoScreen.UnelectedTabFgColor"));
        // tagPanel.setSelectedTabBgColor(ResManager.getColor("MemoScreen.SelectedTabsBGColor"));
        // tagPanel.setSelectedTagTitleColor(ResManager.getColor("MemoScreen.SelectedTabFgColor"));

        dateLabel.setForeground(ResManager.getColor("MemoScreen.DateTitleFgColor"));
        // dateListBox.setForeground(ResManager.getColor("MemoScreen.DateListFgColor"));
        // dateListBox.setBackground(ResManager.getColor("MemoScreen.DateListBgColor"));

        cornerLabel.setBackground(ResManager.getColor("MemoScreen.ColumeTitleBgColor"));
        scrollPane.getViewport().setBackground(ResManager.getColor("MemoScreen.RowBGColor_1"));

        callingCBBCTableCellRender.setColor();
        calledCBBCTableCellRender.setColor();
        expiringWarTableCellRender.setColor();
        newWarTableCellRender.setColor();
        expiringCBBCTableCellRender.setColor();
        newCBBCTableCellRender.setColor();
    }

    @Override
    public void setFont() {
        Font tabTitleFont = ResManager.getFont("MiqMemoScreen.TabTitleFont");
        Font dateValueFont = ResManager.getFont("MiqMemoScreen.DateValueFont");
        Font tableNameFont = ResManager.getFont("MiqMemoScreen.TableNameFont");
        Font tableValueFont = ResManager.getFont("MiqMemoScreen.TableValueFont");

        // tagPanel.setTitleFont(tabTitleFont); // TODO revise method name ?
        dateLabel.setBaseFont(tableNameFont);
        dateListBox.setBaseFont(dateValueFont);
        titleComboBox.setBaseFont(tableNameFont);
        callingCBBCTableCellRender.setFonts(tableNameFont, tableValueFont);
        calledCBBCTableCellRender.setFonts(tableNameFont, tableValueFont);
        expiringWarTableCellRender.setFonts(tableNameFont, tableValueFont);
        newWarTableCellRender.setFonts(tableNameFont, tableValueFont);
        expiringCBBCTableCellRender.setFonts(tableNameFont, tableValueFont);
        newCBBCTableCellRender.setFonts(tableNameFont, tableValueFont);
    }

    @Override
    public void setText() {
        // List<String> titleList = tagPanel.getTitles();
        // titleList.clear();
        // titleList.add(ResManager.getText("MedMemoScreen.ExpiringWarTitle"));
        // titleList.add(ResManager.getText("MemoScreen.NewWarTitle"));
        // titleList.add(ResManager.getText("MemoScreen.CallingCBBCTitle"));
        // titleList.add(ResManager.getText("MemoScreen.CalledCBBCTitle"));
        // titleList.add(ResManager.getText("MedMemoScreen.ExpiringCBBCTitle"));
        // titleList.add(ResManager.getText("MemoScreen.NewCBBCTitle"));
        titleModel.changeLang();
        dateLabel.setText(ResManager.getText("MemoScreen.Date"));

        callingCBBCTableModel.setText();
        calledCBBCTableModel.setText();
        expiringCBBCTableModel.setText();
        newCBBCTableModel.setText();
        expiringWarTableModel.setText();
        newWarTableModel.setText();

        // monitorBtn.setToolTipText(ResManager.getText("SingleQuoteScreen.ToolTip_WarMonitoringList"));
        // turnoverBtn.setToolTipText(ResManager.getText("SingleQuoteScreen.ToolTip_CBBCMonitoringList"));
        setIcon();

        this.setColumnWidth();
    }

    private void setIcon() {
        switch (ResManager.getLanguage()) {
        case ResManager.TC:
            monitorBtn.setIcon(monitor_tcIc);
            turnoverBtn.setIcon(turnover_chIc);
            break;
        case ResManager.SC:
            monitorBtn.setIcon(monitor_scIc);
            turnoverBtn.setIcon(turnover_chIc);
            break;
        case ResManager.ENG:
            monitorBtn.setIcon(monitor_enIc);
            turnoverBtn.setIcon(turnover_enIc);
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
