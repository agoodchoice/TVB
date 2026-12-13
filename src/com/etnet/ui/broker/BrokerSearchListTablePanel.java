package com.etnet.ui.broker;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Vector;

import javax.swing.InputMap;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.BrokerSrchStruct;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.bean.BrokerSearchDataAccess;
import com.etnet.ui.broker.brokerlist.bean.BrokerInfo;
import com.etnet.ui.broker.brokerlist.bean.BrokerInfoComparator;
import com.etnet.ui.broker.brokermonitor.BrokerMonitorScreen;
import com.etnet.ui.chart.IQChartScreen;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.ImagePanel;
import com.etnet.ui.componets.ScalePanel;
import com.etnet.ui.translog.Util;

public class BrokerSearchListTablePanel extends ScalePanel {
    Screen screen;
    BrokerSearchJPanel parent;
    // private boolean forFIQ = true;
    int screenType = 0;
    private String notInputSynbolString;
    private String allSymbolString;
    double autoResizeRatio1= com.etnet.ui.chart.TableLayout.ratio;

    public BrokerSearchListTablePanel(Screen screen, BrokerSearchJPanel parent) {
        this.screen = screen;
        this.parent = parent;
        notInputSynbolString = getNotInputSynbolString();
        allSymbolString = getAllSymbolString();
        createGUI();
        dataInit();
        setText();
        setFont();
    }

    public BrokerSearchListTablePanel(int screenType, Screen screen, BrokerSearchJPanel parent) {
        notInputSynbolString = getNotInputSynbolString();
        allSymbolString = getAllSymbolString();
        this.screenType = screenType;
        this.screen = screen;
        this.parent = parent;
        createGUI();
        dataInit();
        setText();
        setFont();
    }

    public IQTable brokerSearchTable = new IQTable(3, 10);
    IQScrollPane scrollPane = new IQScrollPane();

    public IQScrollPane getScrollPane() {
        return scrollPane;
    }

    BrokerSearchListTableModel model = new BrokerSearchListTableModel();
    public BrokerSearchListTableCellRender renderer;
    // BrokerSearchListTableHeaderRender headerRenderer = new
    // BrokerSearchListTableHeaderRender();
    BrokerSearchDataAccess brokerSearchDataAccess = new BrokerSearchDataAccess();
    BrokerInfoComparator comparator = new BrokerInfoComparator(0, true);

    public IQLabel more = new IQLabel(ResManager.getText("CodeSearch.More"));

    // IQLabel ascLabel;
    // IQLabel descLabel;
    // Icon ascIcon = ResManager.getIcon(StaticConst.ICON_CODESEARCH_ASC);
    // Icon descIcon = ResManager.getIcon(StaticConst.ICON_CODESEARCH_DESC);

    private final ImagePanel ascBtn = new ImagePanel(ResManager.getIcon(StaticConst.ICON_CODESEARCH_ASC));
    private final ImagePanel descBtn = new ImagePanel(ResManager.getIcon(StaticConst.ICON_CODESEARCH_DESC));

    int totalPage = 0;
    int currPage = 0;
    public int highlightRow = 0;

    private static final int UP = 0;
    private static final int DOWN = 1;
    private static final int ROWS = 10;
    private final int maxChiWordLen = 0;
    private final int maxEngWordLen = 0;

    List<BrokerSrchStruct> storageList = new ArrayList<BrokerSrchStruct>();
    List<BrokerSrchStruct> brokerList;

    public Vector srhRstInfoVec;
    private JLabel curentPageLabel;
    private JLabel totalPageLabel;
    private JLabel pageLabel;
    private JLabel symbolLabel;
    double autoResizeRatio = IQController.monitorRatio;

    public void createGUI() {
        renderer = new BrokerSearchListTableCellRender(screenType);
        int baseWidth = 53;
        int baseHeight = 18;
        ascBtn.setBaseSize(baseWidth, baseHeight);
        descBtn.setBaseSize(baseWidth, baseHeight);

        // ascLabel = new IQLabel(ascIcon);
        // descLabel = new IQLabel(descIcon);
        // ascLabel.setName("ASC");
        // descLabel.setName("DESC");
        ascBtn.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                setCurrPage(DOWN);
                highlightRow = renderer.getHighlightRow(UP);
            }
        });
        descBtn.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                setCurrPage(UP);
                highlightRow = renderer.getHighlightRow(UP);
            }
        });

        // double[][] size = { { 10, 15, 15, TableLayout.FILL , 60 }, {
        // TableLayout.FILL , 20 } };
        double[][] size = { { 3, 0.15, 3, 0.15, TableLayout.FILL, 5 }, { TableLayout.FILL, 1, 0.08, 1 } };
        this.setLayout(new TableLayout(size));
        this.add(scrollPane, "0,0,5,0");
        // this.add(ascLabel, "1,1");
        // this.add(descLabel, "3,1");
        if(this.screen instanceof IQChartScreen){
        	  curentPageLabel = new JLabel("1");
              totalPageLabel = new JLabel("1");
              pageLabel = new JLabel();
              symbolLabel = new JLabel();
        }else{       	
        	curentPageLabel = new IQLabel("1");
        	totalPageLabel = new IQLabel("1");
        	pageLabel = new IQLabel();
        	symbolLabel = new IQLabel();
        }
        pageLabel.setHorizontalAlignment(JLabel.RIGHT);
        symbolLabel.setHorizontalAlignment(JLabel.CENTER);
        curentPageLabel.setHorizontalAlignment(JLabel.RIGHT);
        JPanel showPagePanel = new JPanel();
        showPagePanel.setOpaque(false);
//        double[][] size1 = { { TableLayout.FILL, 38*autoResizeRatio, 25*autoResizeRatio, 18*autoResizeRatio, 40*autoResizeRatio }, { TableLayout.FILL } };
        double width4Auto = 1 + 38+25+18+40;
        double[][] size1 = { { TableLayout.FILL, 38/width4Auto, 25/width4Auto, 18/width4Auto, 40/width4Auto }, { TableLayout.FILL } };
        showPagePanel.setLayout(new TableLayout(size1));
        showPagePanel.add(pageLabel, "1,0");
        showPagePanel.add(curentPageLabel, "2,0");
        showPagePanel.add(symbolLabel, "3, 0");
        showPagePanel.add(totalPageLabel, "4,0");
        this.add(ascBtn, "1,2");
        this.add(descBtn, "3,2");
        this.add(showPagePanel, "4,2");
        scrollPane.getViewport().add(brokerSearchTable);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, new JLabel());
        // scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);

        brokerSearchTable.setModel(model);
        brokerSearchTable.setRowSelectionAllowed(true);
        brokerSearchTable.setColumnSelectionAllowed(false);

        // brokerSearchTable.setBaseRowHeight(25);
        int rowHeight = 20;

        brokerSearchTable.setBaseRowHeight(rowHeight);
        brokerSearchTable.setDefaultRenderer(Object.class, renderer);

        // brokerSearchTable.setRowSelectionAllowed(false);
        brokerSearchTable.setShowGrid(false);
        brokerSearchTable.setIntercellSpacing(new Dimension(0, 0));

        brokerSearchTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                // System.out.println("mouseClicked in BrokerSearchListTablePanel!");
                // setTableInfocus(true);
                // ((BrokerTransAnalysisScreen)
                // screen).getTopPanel().setBrokerSearchVisible(true);
                if (e.getClickCount() == 2) {
                    JTable sortTable = (JTable) e.getSource();
                    int row = sortTable.getSelectedRow();
                    Point p = new Point(e.getX(), e.getY());
                    int columnIndex = sortTable.columnAtPoint(p);
                    if (columnIndex == 0 || columnIndex == 1 || columnIndex == 2 || row >= 0) {
                        BrokerSrchStruct brokerInfo = null;

                        brokerInfo = (BrokerSrchStruct) brokerSearchDataAccess.getData(row);

                        String brokerName = "";
                        String brokerCode = "";
                        if (brokerInfo != null) {
                            brokerName = brokerInfo.getBrokerName();
                            brokerCode = brokerInfo.getBrokerCode();
                        }

                        if (brokerName.equals("")) {
                            if (brokerInfo != null) {
                                brokerName = brokerInfo.getBrokerEngName();
                            }
                        }
                        // System.out.println("Selected Broker's Name in mouseclick="
                        // + brokerName);

                        if (!brokerName.equals("")) {
                            if (screen instanceof BrokerTransAnalysisScreen) {
                                ((BrokerTransAnalysisScreen) screen).getTopPanel().setBrokerSearchVisible(false);
                                // ((BrokerTransAnalysisScreen)
                                // screen).getTopPanel().getBrokerComboBox().requestFocus();
                                // ((BrokerTransAnalysisScreen)
                                // screen).getTopPanel().getBrokerTextField().requestFocus();
                                ((BrokerTransAnalysisScreen) screen).getTopPanel().getBrokerTextField()
                                        .setText(brokerName);
                                ((BrokerTransAnalysisScreen) screen).getTopPanel().setBrokerCodeStr(brokerCode);
                                // ((BrokerTransAnalysisScreen)
                                // screen).getTopPanel().getBrokerTextField().selectAll();
                                ((BrokerTransAnalysisScreen) screen).getTopPanel().setUserAction(true);
                                ((BrokerTransAnalysisScreen) screen).getTopPanel().setBrokerSearchDone(true);

                                ((BrokerTransAnalysisScreen) screen).changePanel(BrokerTransAnalysisScreen.ANABYBROKER);
                                // ((BrokerTransAnalysisScreen)
                                // screen).getTopPanel().getBrokerTraceTextLabel().setText(ResManager.getText("BrokerTransScreen.BrokerFirmAna"));
                                // ((BrokerTransAnalysisScreen)
                                // screen).getTopPanel().getIndustryHyperLinkLabel().setText(ResManager.getText("BrokerTransScreen.BrokerIndustryFlow"));
                                // ((BrokerTransAnalysisScreen)
                                // screen).getTopPanel().getButtonToIndustry().setVisible(true);
                                ((BrokerTransAnalysisScreen) screen).getTopPanel().getBrokerComboBox().repaint();
                                ((BrokerTransAnalysisScreen) screen).getTopPanel().setBrokerSearchVisible(false);
                            }
                            if (screen instanceof BrokerMonitorScreen) {
                                // System.out.println("after mouseClicked in BrokerSearchListTablePanel!");
                                // ((BrokerMonitorScreen)
                                // screen).getTopPanel().setBrokerSearchVisible(false);
                                ((BrokerMonitorScreen) screen).getTopPanel().getBrokerTextField().setText(brokerName);
                                ((BrokerMonitorScreen) screen).getTopPanel().setBrokerCode(brokerCode);
                                ((BrokerMonitorScreen) screen).getTopPanel().getBrokerTextField().setText(brokerName);
                                ((BrokerMonitorScreen) screen).getTopPanel().setUserAction(true);
                                ((BrokerMonitorScreen) screen).getTopPanel().setBrokerSearchDone(true);
                                ((BrokerMonitorScreen) screen).getBrokerMonitorDataPanel().changeBrokerFirm(brokerCode);
                                ((BrokerMonitorScreen) screen).getTopPanel().getBrokerComboBox().repaint();
                                ((BrokerMonitorScreen) screen).getTopPanel().setBrokerSearchVisible(false);
                            }
                        }
                    }
                    // if (screen != null)
                    // screen.requestFocus();
                    screen.setFocus();
                }
            }
        });

        InputMap inputMap = brokerSearchTable.getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "null");

        brokerSearchTable.addKeyListener(new java.awt.event.KeyAdapter() {
            JTable sortTable;

            public void keyPressed(KeyEvent e) {
                // System.err.println("keyPressed in BrokerSearchTable, keycode="
                // + e.getKeyCode());
                // System.err.println("KeyEvent.VK_DOWN keycode=" +
                // KeyEvent.VK_DOWN);
                // System.err.println("KeyEvent.ENTER keycode=" +
                // KeyEvent.VK_ENTER);
                switch (e.getKeyCode()) {
                case KeyEvent.VK_UP:
                    // System.err.println("key VK_UP Pressed in BrokerSearchTable");
                    sortTable = (JTable) e.getSource();
                    highlightRow = renderer.getHighlightRow(UP);
                    if (sortTable.getSelectedRow() == 0) {
                        if (currPage == 0) {
                            if (screen instanceof BrokerTransAnalysisScreen) {
                                ((BrokerTransAnalysisScreen) screen).getTopPanel().getBrokerTextField().setText("");
                                ((BrokerTransAnalysisScreen) screen).getTopPanel().getBrokerTextField().requestFocus();
                            }
                            if (screen instanceof BrokerMonitorScreen) {
                                ((BrokerMonitorScreen) screen).getTopPanel().getBrokerTextField().setText("");
                                ((BrokerMonitorScreen) screen).getTopPanel().getBrokerTextField().requestFocus();
                            }
                        }
                        // screen.getCdSrchJPanel().setVisible(false);
                        setCurrPage(DOWN);
                        highlightRow = 1; // highlighRow = 1 is first row
                        // selected
                    }
                    break;
                case KeyEvent.VK_DOWN:
                    // System.err.println("key VK_DOWN Pressed in BrokerSearchTable");
                    highlightRow = renderer.getHighlightRow(DOWN);
                    if (highlightRow > ROWS) {
                        setCurrPage(UP);
                        highlightRow = renderer.getHighlightRow(UP);
                    }
                    break;
                }
            }

            public void keyReleased(KeyEvent e) {
                // System.err.println("keyReleased in BrokerSearchTable");
                switch (e.getKeyCode()) {
                case KeyEvent.VK_ENTER:
                    // System.err.println("KeyEvent.VK_ENTER in BrokerSearchTable");
                    sortTable = (JTable) e.getSource();
                    // int row = sortTable.getSelectedRow();
                    // row = row == 0 ? 1: row -1; // getselected row count
                    // error for over 0
                    // getselected row count error for over 0, 0 is first focus
                    // and select first row

                    int row = highlightRow == 0 ? 1 : highlightRow - 1;
                    row = row >= 9 ? 9 : row;

                    // System.out.println("row# in brokerSearchTable="+row);

                    BrokerSrchStruct brokerInfo = null;

                    if (brokerSearchDataAccess.getData(row) instanceof BrokerSrchStruct) {
                        brokerInfo = (BrokerSrchStruct) brokerSearchDataAccess.getData(row);
                    }

                    if (brokerInfo != null) {

                        if (screen instanceof BrokerTransAnalysisScreen) {
                            // ((BrokerTransAnalysisScreen)
                            // screen).getTopPanel().change(code);
                            String brokerName = brokerInfo.getBrokerName();
                            String brokerCode = brokerInfo.getBrokerCode();

                            if (brokerName.equals("")) {
                                brokerName = brokerInfo.getBrokerEngName();
                            }

                            // System.out.println("Selected Broker's Name in keyRelease from BrokerSearchListTablePanel="+brokerName);

                            // ((BrokerTransAnalysisScreen)
                            // screen).getTopPanel().clearStockCode();
                            ((BrokerTransAnalysisScreen) screen).getTopPanel().setBrokerSearchVisible(false);
                            // ((BrokerTransAnalysisScreen)
                            // screen).getTopPanel().getBrokerTextField().requestFocus();
                            ((BrokerTransAnalysisScreen) screen).getTopPanel().getBrokerTextField().setText(brokerName);
                            ((BrokerTransAnalysisScreen) screen).getTopPanel().setBrokerCodeStr(brokerCode);
                            // ((BrokerTransAnalysisScreen)
                            // screen).getTopPanel().getBrokerTextField().selectAll();
                            ((BrokerTransAnalysisScreen) screen).getTopPanel().setUserAction(true);
                            ((BrokerTransAnalysisScreen) screen).getTopPanel().setBrokerSearchDone(true);

                            ((BrokerTransAnalysisScreen) screen).changePanel(BrokerTransAnalysisScreen.ANABYBROKER);
                            // ((BrokerTransAnalysisScreen)
                            // screen).getTopPanel().getBrokerTraceTextLabel().setText(ResManager.getText("BrokerTransScreen.BrokerFirmAna"));
                            // ((BrokerTransAnalysisScreen)
                            // screen).getTopPanel().getIndustryHyperLinkLabel().setText(ResManager.getText("BrokerTransScreen.BrokerIndustryFlow"));
                            // ((BrokerTransAnalysisScreen)
                            // screen).getTopPanel().getButtonToIndustry().setVisible(true);
                            ((BrokerTransAnalysisScreen) screen).getTopPanel().getBrokerComboBox().repaint();

                        }

                        if (screen instanceof BrokerMonitorScreen) {
                            // ((BrokerTransAnalysisScreen)
                            // screen).getTopPanel().change(code);
                            String brokerName = brokerInfo.getBrokerName();
                            String brokerCode = brokerInfo.getBrokerCode();

                            if (brokerName.equals("")) {
                                brokerName = brokerInfo.getBrokerEngName();
                            }

                            // System.out.println("Selected Broker's Name in keyRelease 2 from BrokerSearchListTablePanel="+brokerName);

                            // ((BrokerTransAnalysisScreen)
                            // screen).getTopPanel().clearStockCode();
                            ((BrokerMonitorScreen) screen).getTopPanel().setBrokerSearchVisible(false);
                            // ((BrokerTransAnalysisScreen)
                            // screen).getTopPanel().getBrokerTextField().requestFocus();
                            ((BrokerMonitorScreen) screen).getTopPanel().getBrokerTextField().setText(brokerName);
                            ((BrokerMonitorScreen) screen).getTopPanel().setBrokerCode(brokerCode);
                            ((BrokerMonitorScreen) screen).getTopPanel().setBrokerName(brokerName);
                            // ((BrokerTransAnalysisScreen)
                            // screen).getTopPanel().getBrokerTextField().selectAll();
                            ((BrokerMonitorScreen) screen).getTopPanel().setUserAction(true);
                            ((BrokerMonitorScreen) screen).getTopPanel().setBrokerSearchDone(true);

                            // ((BrokerMonitorScreen)
                            // screen).changePanel(BrokerTransAnalysisScreen.ANABYBROKER);
                            ((BrokerMonitorScreen) screen).getBrokerMonitorDataPanel().changeBrokerFirm(brokerCode);
                            // ((BrokerMonitorScreen) screen).getTopPanel().getBrokerComboBox().repaint();
                            ((BrokerMonitorScreen) screen).getTopPanel().setBrokerCode(brokerCode);
                            ((BrokerMonitorScreen) screen).getTopPanel().setBrokerName(brokerName);

                        }
                    }
                    screen.setFocus();
                    break;
                case KeyEvent.VK_ESCAPE:
                    // code search panel invisible and reset focus to code box
                    // screen.getCdSrchJPanel().setVisible(false);
                    if (screen instanceof BrokerTransAnalysisScreen) {
                        ((BrokerTransAnalysisScreen) screen).getTopPanel().getBrokerTextField().requestFocus();
                        ((BrokerTransAnalysisScreen) screen).getTopPanel().getBrokerTextField().setText("");
                        // ((BrokerTransAnalysisScreen)
                        // screen).getTopPanel().setBrokerSearchVisible(false);
                    }
                    if (screen instanceof BrokerMonitorScreen) {
                        ((BrokerMonitorScreen) screen).getTopPanel().getBrokerTextField().requestFocus();
                        ((BrokerMonitorScreen) screen).getTopPanel().getBrokerTextField().setText("");
                    }
                    break;
                case KeyEvent.VK_SPACE:
                case KeyEvent.VK_PAGE_DOWN:
                    setCurrPage(UP);
                    highlightRow = 1; // highlighRow = 1 is first row selected
                    break;
                case KeyEvent.VK_PAGE_UP:
                    setCurrPage(DOWN);
                    highlightRow = 1; // highlighRow = 1 is first row selected
                    break;

                }
            }
        });

        brokerSearchTable.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) {
                if (screen instanceof BrokerTransAnalysisScreen) {
                    if (((BrokerTransAnalysisScreen) screen).isActive()) {
                        if (((BrokerTransAnalysisScreen) screen).getTopPanel() != null)
                            ((BrokerTransAnalysisScreen) screen).getTopPanel().setBrokerSearchVisible(true);
                    }
                }

                if (screen instanceof BrokerMonitorScreen) {
                    if (((BrokerMonitorScreen) screen).isActive()) {
                        if (((BrokerMonitorScreen) screen).getTopPanel() != null)
                            ((BrokerMonitorScreen) screen).getTopPanel().setBrokerSearchVisible(true);
                    }
                }
            }

            public void focusLost(FocusEvent e) {
                // System.out.println("focuslost in brokerSearchTable");
                if (screen instanceof BrokerTransAnalysisScreen) {
                    if (((BrokerTransAnalysisScreen) screen).getTopPanel() != null)
                        ((BrokerTransAnalysisScreen) screen).getTopPanel().setBrokerSearchVisible(false);
                }
                if (screen instanceof BrokerMonitorScreen) {
                    if (((BrokerMonitorScreen) screen).getTopPanel() != null)
                        ((BrokerMonitorScreen) screen).getTopPanel().setBrokerSearchVisible(false);
                }
            }
        });

        // renderer.addKeyListener(new java.awt.event.KeyAdapter() {
        // JTable sortTable;
        // public void keyPressed(KeyEvent e) {
        // switch(e.getKeyCode()) {
        // case KeyEvent.VK_ENTER:
        // break;
        // }
        // }
        //
        // });

        setTableColumnWidth();

        brokerSearchTable.setTableHeader(null);
        more.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                IQClient.getInstance().getIqController().userPressedMenuitem(IQClient.SECURITY_LIST_ID);
            }
        });

        comparator.setAsc(true);//

        comparator.setOrder(BrokerInfo.ORDERBY_CODE);

        // JTableHeader th = brokerSearchTable.getTableHeader();
        // th.setResizingAllowed(false);
        // th.setReorderingAllowed(false);
        // th.setDefaultRenderer(headerRenderer);
        // th.addMouseListener(new SortColumnListener(brokerSearchTable));
    }

    private void setTableColumnWidth() {
        // Util.setColumnWidth(brokerSearchTable, new int[] { 70, 120, 230 });
        Util.setColumnWidth(brokerSearchTable, new int[] { 1, 120, 230 });
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                query();
            } else {
                brokerSearchDataAccess.clearData();
            }
        }
    }

    // private void update(List<SecurityInfo> dataList) {
    // if (dataList != null) {
    // List<SecurityInfo> displayList = new ArrayList<SecurityInfo>();
    // int displayFact = (currPage)*ROWS;
    // int count = 0;
    // for (int i=displayFact; i<dataList.size(); i++ ) {
    // if (count == 10) break;
    // displayList.add(dataList.get(i));
    // count++;
    // }
    //
    // // dataAccess.updateData(dataList);
    // dataAccess.setOrder(SecurityInfoComparator.ORDERBY_CODE);
    // dataAccess.updateData(displayList);
    // model.setDataRow(dataAccess.getDataList().size());
    // dataAccess.reOrder();
    // SwingUtilities.invokeLater(new Runnable() {
    // public void run() {
    // model.fireTableDataChanged();
    // model.fireTableRowsUpdated(-1, -1);
    // setTableColumnWidth();
    // }
    // });
    // } else {
    // SwingUtilities.invokeLater(new Runnable() {
    // public void run() {
    // model.fireTableDataChanged();
    // }
    // });
    // }
    // }

    private void update(List<BrokerSrchStruct> dataList) {
        if (dataList != null) {
            List<Object> displayList = new ArrayList<Object>();

            Vector<Object> displayInfoVec = new Vector<Object>();
            int displayFact = (currPage) * ROWS;
            int count = 0;
            for (int i = displayFact; i < dataList.size(); i++) {
                if (count == 10)
                    break;
                displayList.add(dataList.get(i));
                if (srhRstInfoVec != null && srhRstInfoVec.size() != 0) {
                    displayInfoVec.add(srhRstInfoVec.get(i));

                    count++;
                }
            }
            renderer.setDispInfoVec(displayInfoVec);
            brokerSearchDataAccess.updateData(displayList);
            model.setDataRow(displayList.size());

            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    model.fireTableDataChanged();
                    model.fireTableRowsUpdated(-1, -1);
                    setTableColumnWidth();
                }
            });

        } else if (dataList.size() == 0) {
            brokerSearchDataAccess.clearData();
            model.setDataRow(0);
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    model.fireTableDataChanged();
                }
            });
        } else {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    model.fireTableDataChanged();
                }
            });
        }
    }

    public void query() {
        Thread t = new Thread(new Runnable() {
            public void run() {
                // query(screen.getTopPanel().getQueryStr(),
                // screen.getTopPanel().getFilterTypeList(), screen
                // .getTopPanel().getIndustryCode());
            }
        });
        t.start();
    }

    public void query(String filterStr, int region, boolean groupFlag) {
        List<BrokerSrchStruct> dataList = null;
        if (!groupFlag) {
            if (region == 0) {
                dataList = StaticDataController.getUngBrokerList(filterStr);
                // update(dataList, groupFlag);
                // update(dataList);
            } else {
                ;
            }
        } else {
            if (region == 0) {
                dataList = StaticDataController.getGroBrokerList(filterStr);
                // update(dataList, groupFlag);
                // update(dataList);
            } else {
                ;
            }
        }

        srhRstInfoVec = new Vector();
        totalPageLabel.setText("1");
        curentPageLabel.setText("1");
        currPage = 0; // reset currPage of code search dialog

        List<BrokerSrchStruct> sortChiList = new ArrayList<BrokerSrchStruct>();
        // List<Object> sortPYList = new ArrayList<Object>();
        List<BrokerSrchStruct> sortEngList = new ArrayList<BrokerSrchStruct>();
        List<BrokerSrchStruct> sortRemainList = new ArrayList<BrokerSrchStruct>();
        List<BrokerSrchStruct> sortResultList = new ArrayList<BrokerSrchStruct>();
        List<BrokerSrchStruct> sortChRemainList = new ArrayList<BrokerSrchStruct>();
        List<BrokerSrchStruct> sortChSingleList = new ArrayList<BrokerSrchStruct>();
        List<BrokerSrchStruct> sortEnRemainList = new ArrayList<BrokerSrchStruct>();

        com.etnet.ui.broker.bean.BrokerInfoComparator orderByChName = new com.etnet.ui.broker.bean.BrokerInfoComparator(
                4, true);
        com.etnet.ui.broker.bean.BrokerInfoComparator orderByEnName = new com.etnet.ui.broker.bean.BrokerInfoComparator(
                5, true);
        BrokerSrchStruct brokerInfo;
        for (int i = 0; i < dataList.size(); i++) {
            brokerInfo = dataList.get(i);
            String engName = "";
            String tcName = brokerInfo.getTcName();
            String scName = brokerInfo.getScName();
            boolean isStockNamewithSymbol;
            if (isStockNamewithSymbol(filterStr)) {
                engName = brokerInfo.getNoSpecialSymbolBrokerEngName();
                isStockNamewithSymbol = true;
            } else {
                engName = brokerInfo.getNoAllSymbolBrokerEngName();
                isStockNamewithSymbol = false;
            }
            if (tcName != null || scName != null) {
                if (tcName.indexOf(filterStr) == 0 || scName.indexOf(filterStr) == 0) {
                    clearBorkerHighLighPostion(brokerInfo);
                    brokerInfo.setChHighLightBeginPos(0);
                    brokerInfo.setChHighLightEndPos(filterStr.length());
                    setEnBrokerInfoHighLightPostion(brokerInfo, filterStr, true); // Chinese contain symbol , to
                    // highlight symbol
                    sortChiList.add(brokerInfo);
                    continue;
                } else {
                    int indexSC = scName.indexOf(filterStr);
                    int indexTC = tcName.indexOf(filterStr);
                    if (indexSC > 0 || indexTC > 0) {
                        clearBorkerHighLighPostion(brokerInfo);
                        setEnBrokerInfoHighLightPostion(brokerInfo, filterStr, true); // Chinese contain symbol , to
                        // highlight symbol
                        if (indexSC > 0) {
                            brokerInfo.setChHighLightBeginPos(indexSC);
                            brokerInfo.setChHighLightEndPos(indexSC + filterStr.length());
                        } else {
                            brokerInfo.setChHighLightBeginPos(indexTC);
                            brokerInfo.setChHighLightEndPos(indexTC + filterStr.length());
                        }
                        sortChRemainList.add(brokerInfo);
                        continue;
                    }
                }
            }
            if (brokerInfo.getEngName() != null) {
                if (engName.indexOf(filterStr) == 0) {
                    clearBorkerHighLighPostion(brokerInfo);
                    sortEngList.add(brokerInfo);
                    setEnBrokerInfoHighLightPostion(brokerInfo, filterStr, isStockNamewithSymbol);
                    continue;
                } else if (engName.indexOf(filterStr) > 0) {
                    clearBorkerHighLighPostion(brokerInfo);
                    sortEnRemainList.add(brokerInfo);
                    setEnBrokerInfoHighLightPostion(brokerInfo, filterStr, isStockNamewithSymbol);
                    continue;
                }
            }
            if (tcName != null || scName != null) {
                clearBorkerHighLighPostion(brokerInfo);
                sortChSingleList.add(brokerInfo);
                singleChBorkerHighlight(brokerInfo, filterStr);
            }
        }
        Collections.sort(sortChiList, orderByChName);
        Collections.sort(sortChRemainList, orderByChName);
        Collections.sort(sortChSingleList, orderByChName);
        Collections.sort(sortEngList, orderByEnName);
        Collections.sort(sortEnRemainList, orderByEnName);
        sortRemainList.addAll(sortChRemainList);
        sortRemainList.addAll(sortEnRemainList);
        sortRemainList.addAll(sortChSingleList);
        for (int i = 0; i < sortChiList.size(); i++) {
            sortResultList.add(sortChiList.get(i));
            srhRstInfoVec.add(sortChiList.get(i));
        }
        //
        for (int i = 0; i < sortEngList.size(); i++) {
            sortResultList.add(sortEngList.get(i));
            srhRstInfoVec.add(sortEngList.get(i));
        }
        for (int i = 0; i < sortRemainList.size(); i++) {
            sortResultList.add(sortRemainList.get(i));
            srhRstInfoVec.add(sortRemainList.get(i));
        }
        //
        //        
        //        
        // BrokerSrchStruct brokerInfo;
        // for (int i = 0; i < dataList.size(); i++) {
        // sortResultList.add(dataList.get(i));
        // if (dataList.get(i) instanceof BrokerSrchStruct) {
        // brokerInfo = (BrokerSrchStruct) dataList.get(i);
        // srhRstInfoVec.add(brokerInfo);
        // } else {
        // srhRstInfoVec.add(dataList.get(i));
        // }
        // }
        //
        //
        totalPage = sortResultList.size() % 10 == 0 ? (int) (sortResultList.size() / 10)
                : (sortResultList.size() / 10) + 1;
        if (totalPage == 0) {
            totalPageLabel.setText("1");
        } else {
            totalPageLabel.setText(String.valueOf(totalPage));
        }
        storageList = sortResultList;

        update(sortResultList);

        if (srhRstInfoVec.size() != 0) {
            parent.setVisible(true);
        }
    }

    // public void query(String filterStr, List<Integer> filterTypeList, String
    // industryCode) {
    // currPage = 0; // reset currPage of code search dialog
    // maxChiWordLen = 0;
    // maxEngWordLen = 0;
    // renderer.setInitSet(true);
    // List<BrokerSearchInfo> resultList = new ArrayList<BrokerSearchInfo>();
    // List<Object> objectList = new ArrayList<Object>();
    //
    // List<Object> sortChiList = new ArrayList<Object>();
    // // List<Object> sortPYList = new ArrayList<Object>();
    // List<Object> sortEngList = new ArrayList<Object>();
    // List<Object> sortRemainList = new ArrayList<Object>();
    //
    // List<Object> sortObjChiList = new ArrayList<Object>();
    // List<Object> sortObjEngList = new ArrayList<Object>();
    // List<Object> sortObjRemainList = new ArrayList<Object>();
    //
    // List<Object> sortResultList = new ArrayList<Object>();
    //
    // Map<String, StockInfo> allSecMap =
    // StaticDataController.getStockInfoMap();
    // Iterator<String> codes = allSecMap.keySet().iterator();
    //
    // srhRstInfoVec = new Vector();
    //
    // if (listType == CHARTTYPE) {
    // for (int i = 0; i < chartList.size(); i++) {
    // if (fitFilterStr(chartList.get(i), filterStr)) {
    // objectList.add(chartList.get(i));
    // IndexFutStruct flInfo = (IndexFutStruct) chartList.get(i);
    // if (flInfo.gettcName() != null) {
    // if (flInfo.gettcName().indexOf(filterStr) == 0) {
    // sortObjChiList.add(flInfo);
    // continue;
    // }
    // }
    // if (flInfo.getengName() != null) {
    // if (flInfo.getengName().indexOf(filterStr) == 0) {
    // sortObjEngList.add(flInfo);
    // continue;
    // }
    // }
    // sortObjRemainList.add(flInfo);
    // }
    // }
    // }
    // if (listType == STOCKTYPE || listType == WARRANTTYPE || listType ==
    // CHARTTYPE) {
    // while (codes.hasNext()) {
    // String code = codes.next();
    // StockInfo stockInfo = allSecMap.get(code);
    // try {
    // // Discard forex or index, only stock code allow
    // Double.parseDouble(code);
    // } catch (NumberFormatException e) {
    // continue;
    // }
    // // System.out.println("filter---- code: " + code
    // // + ", enName: " + stockInfo.getEnName()
    // // + ", scName: " + stockInfo.getScName()
    // // + ", type: " + stockInfo.getType()
    // // + ", industry: " + stockInfo.getIndustryCode());
    // if (fitFilterStr(code, stockInfo, filterStr) &&
    // fitFilterSecType(stockInfo, filterTypeList)) {
    // if (isNeedFilterIndustry) {
    // if (fitFilterIndustryCode(stockInfo, industryCode)) {
    // resultList.add(getSecurityInfo(code, stockInfo));
    // }
    // } else {
    // resultList.add(getSecurityInfo(code, stockInfo));
    // }
    // }
    // }
    //
    // // Sort resultlist to asc by code
    // Collections.sort(resultList, comparator);
    // }
    //
    // for (int i = 0; i < resultList.size(); i++) {
    // objectList.add(resultList.get(i));
    // SecurityInfo secInfo = (SecurityInfo) resultList.get(i);
    // StockInfo stockInfo = allSecMap.get(secInfo.getCode());
    //
    // if (stockInfo.getPyName() != null) {
    // if (stockInfo.getPyName().indexOf(filterStr) == 0) {
    // sortPYList.add(secInfo);
    // continue;
    // }
    // }
    //
    // if (stockInfo.getTcName() != null || stockInfo.getScName() != null) {
    // if (stockInfo.getScName().indexOf(filterStr) == 0 ||
    // stockInfo.getTcName().indexOf(filterStr) == 0) {
    // sortChiList.add(secInfo);
    // continue;
    // }
    // }
    //
    // if (stockInfo.getEnName() != null) {
    // if (stockInfo.getEnName().indexOf(filterStr) == 0) {
    // sortEngList.add(secInfo);
    // continue;
    // }
    // }
    // sortRemainList.add(secInfo);
    // }
    //
    // for (int i = 0; i < sortObjChiList.size(); i++) {
    // sortResultList.add(sortObjChiList.get(i));
    // srhRstInfoVec.add(sortObjChiList.get(i));
    // }
    //
    // for (int i = 0; i < sortObjEngList.size(); i++) {
    // sortResultList.add(sortObjEngList.get(i));
    // srhRstInfoVec.add(sortObjEngList.get(i));
    // }
    // for (int i = 0; i < sortObjRemainList.size(); i++) {
    // sortResultList.add(sortObjRemainList.get(i));
    // srhRstInfoVec.add(sortObjRemainList.get(i));
    // }
    //
    // for (int i = 0; i < sortPYList.size(); i++) {
    // sortResultList.add(sortPYList.get(i));
    // if (sortPYList.get(i) instanceof SecurityInfo) {
    // SecurityInfo secInfo = (SecurityInfo) sortPYList.get(i);
    // StockInfo stockInfo = allSecMap.get(secInfo.getCode());
    //
    // srhRstInfoVec.add(stockInfo);
    // } else {
    // srhRstInfoVec.add(sortPYList.get(i));
    // }
    // }
    // for (int i = 0; i < sortChiList.size(); i++) {
    // sortResultList.add(sortChiList.get(i));
    // if (sortChiList.get(i) instanceof SecurityInfo) {
    // SecurityInfo secInfo = (SecurityInfo) sortChiList.get(i);
    // StockInfo stockInfo = allSecMap.get(secInfo.getCode());
    // srhRstInfoVec.add(stockInfo);
    // } else {
    // srhRstInfoVec.add(sortChiList.get(i));
    // }
    // }
    //
    // for (int i = 0; i < sortEngList.size(); i++) {
    // sortResultList.add(sortEngList.get(i));
    // if (sortEngList.get(i) instanceof SecurityInfo) {
    // SecurityInfo secInfo = (SecurityInfo) sortEngList.get(i);
    // StockInfo stockInfo = allSecMap.get(secInfo.getCode());
    // srhRstInfoVec.add(stockInfo);
    // } else {
    // srhRstInfoVec.add(sortEngList.get(i));
    // }
    // }
    //
    // for (int i = 0; i < sortRemainList.size(); i++) {
    // sortResultList.add(sortRemainList.get(i));
    // if (sortRemainList.get(i) instanceof SecurityInfo) {
    // SecurityInfo secInfo = (SecurityInfo) sortRemainList.get(i);
    // StockInfo stockInfo = allSecMap.get(secInfo.getCode());
    // srhRstInfoVec.add(stockInfo);
    // } else {
    // srhRstInfoVec.add(sortRemainList.get(i));
    // }
    // }
    // totalPage = sortResultList.size() % 10 == 0 ? (int)
    // (sortResultList.size() / 10)
    // : (int) (sortResultList.size() / 10) + 1;
    // storageList = sortResultList;
    // update(sortResultList);
    // if (srhRstInfoVec.size() != 0) {
    // parent.setVisible(true);
    // }
    //
    // }

    public void dataInit() {
        model.setDataAccess(brokerSearchDataAccess);
        // headerRenderer.setDataAccess(dataAccess);
        renderer.setDataAccess(brokerSearchDataAccess);
    }

    public static void main(String[] args) {
        // Util.testPanel(new BrokerSearchListTablePanel(null, ), 890, 555);
    }

    // class SortColumnListener extends MouseAdapter {
    // protected JTable m_table;
    //
    // public SortColumnListener(JTable table) {
    // m_table = table;
    // }
    //
    // public void mouseClicked(MouseEvent e) {
    // TableColumnModel colModel = m_table.getColumnModel();
    // final int columnModelIndex = colModel.getColumnIndexAtX(e.getX());
    // SwingUtilities.invokeLater(new Runnable() {
    // public void run() {
    // doMouseClick(columnModelIndex);
    // m_table.getTableHeader().repaint();
    // }
    // });
    // }
    // }

    // private void doMouseClick(int columnIndex) {
    // int oldOrder = dataAccess.getOrder();
    // int newOrder = -1;
    // switch (columnIndex) {
    // case 0:
    // newOrder = SecurityInfoComparator.ORDERBY_CODE;
    // break;
    // case 1:
    // newOrder = SecurityInfoComparator.ORDERBY_ENNAME;
    // break;
    // case 2:
    // newOrder = SecurityInfoComparator.ORDERBY_SCNAME;
    // break;
    // case 3:
    // newOrder = SecurityInfoComparator.ORDERBY_INDUSTRY;
    // break;
    // }
    //
    // if (newOrder != -1) {
    // if (newOrder == oldOrder) {
    // dataAccess.setAsc(!dataAccess.isAsc());
    // } else {
    // dataAccess.setOrder(newOrder);
    // dataAccess.setAsc(true);
    // }
    // dataAccess.reOrder();
    // model.fireTableDataChanged();
    //
    // }
    // }

    public IQTable getBrokerSearchTable() {
        return brokerSearchTable;
    }

    public int getRowSelected() {
        return brokerSearchTable.getSelectedRow();
    }

    public boolean getTableInfocus() {
        return renderer.infocus;
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("CodeSearch.ButtonBarBGColor");
        Color tabText = ResManager.getColor("UnselectedTabsText");

        renderer.setColor();
        // headerRenderer.setColor();
        pageLabel.setForeground(ResManager.getColor("CodeSearch.TextColor"));
        curentPageLabel.setForeground(ResManager.getColor("CodeSearch.TextColor"));
        symbolLabel.setForeground(ResManager.getColor("CodeSearch.TextColor"));
        totalPageLabel.setForeground(ResManager.getColor("CodeSearch.TextColor"));

        more.setForeground(ResManager.getColor("CodeSearch.TextColor"));
        this.setBackground(bgColor);
        this.setForeground(tabText);
    }

    public void setFont() {
//    	this.setVisible(false);
//        totalPageLabel.setFont(ResManager.getFont("PinYinSearch.PageNumber",autoResizeRatio));
//        curentPageLabel.setFont(ResManager.getFont("PinYinSearch.PageNumber",autoResizeRatio));
//        pageLabel.setFont(ResManager.getFont("PinYinSearch.PageText",autoResizeRatio));
//        symbolLabel.setFont(ResManager.getFont("PinYinSearch.PageSymbol",autoResizeRatio));
    	if(this.screen instanceof IQChartScreen){
    	   autoResizeRatio1= com.etnet.ui.chart.TableLayout.ratio;
 		   
 		   totalPageLabel.setFont(ResManager.getFont("PinYinSearch.PageNumber",autoResizeRatio1));
 	       curentPageLabel.setFont(ResManager.getFont("PinYinSearch.PageNumber",autoResizeRatio1));
 	       pageLabel.setFont(ResManager.getFont("PinYinSearch.PageText",autoResizeRatio1));
 	       symbolLabel.setFont(ResManager.getFont("PinYinSearch.PageSymbol",autoResizeRatio1));
 	      		
    	}else{
    		totalPageLabel.setFont(ResManager.getFont("PinYinSearch.PageNumber"));
    		curentPageLabel.setFont(ResManager.getFont("PinYinSearch.PageNumber"));
    		pageLabel.setFont(ResManager.getFont("PinYinSearch.PageText"));
    		symbolLabel.setFont(ResManager.getFont("PinYinSearch.PageSymbol"));    
    	}
        renderer.setFont();
    }

    public void setText() {
        pageLabel.setText(ResManager.getText("PinYinSearch.PageText"));
        symbolLabel.setText(ResManager.getText("PinYinSearch.PageSymbol"));
        more.setText(ResManager.getText("CodeSearch.More"));
        model.setText();
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                model.fireTableDataChanged();
            }
        });
    }

    public void setTableInfocus(boolean infocus) {
        try {
            renderer.infocus = infocus;
        } catch (Exception e) {
            System.out.println(" BrokerSearchListTable setTableInfocus exception " + e);
        }
    }

    public void setCurrPage(int UpOrDown) {

        // currPage = UpOrDown == UP? currPage+1 : currPage-1;
        if (UpOrDown == UP) {
            if (currPage < totalPage - 1)
                currPage = currPage + 1;
        } else if (UpOrDown == DOWN) {
            if (currPage > 0)
                currPage = currPage - 1;
        }
        curentPageLabel.setText(String.valueOf(currPage + 1));
        model.setPage(currPage);
        renderer.highlightRow = 1;
        update(storageList);
    }

    public void setHighlightString(String str) {
        try {
            renderer.setHighLightString(str, brokerSearchTable);
        } catch (Exception e) {
            System.out.println(" BrokerSearchListTable setHighlightString exception " + e);
        }
    }

    public void setScreen(Screen screen) {
        this.screen = screen;
    }

    public void setBrokerList(List list) {
        this.brokerList = list;
    }

    public void changeDefaultCode() {
        BrokerSrchStruct brokerInfo = null;

        int row = highlightRow == 0 ? 0 : highlightRow - 1;
        // System.out.println("highlight row# in changeDefaultPanel in BrokerSearchListTablePanel="+row);
        if (brokerSearchDataAccess.getData(row) instanceof BrokerSrchStruct) {
            brokerInfo = (BrokerSrchStruct) brokerSearchDataAccess.getData(row);
        }

        if (brokerSearchDataAccess.getDataList().size() == 0)
            return;

        if (brokerInfo != null && screen instanceof BrokerTransAnalysisScreen) {
            String brokerName = brokerInfo.getBrokerName();
            String brokerCode = brokerInfo.getBrokerCode();

            if (brokerName.equals("")) {
                brokerName = brokerInfo.getBrokerEngName();
            }

            // System.out.println("Selected Broker's Name in changeDefaultPanel from BrokerSearchListTablePanel="+brokerName);

            // ((BrokerTransAnalysisScreen)
            // screen).getTopPanel().clearStockCode();
            ((BrokerTransAnalysisScreen) screen).getTopPanel().setBrokerSearchVisible(false);
            // ((BrokerTransAnalysisScreen)
            // screen).getTopPanel().getBrokerTextField().requestFocus();
            ((BrokerTransAnalysisScreen) screen).getTopPanel().getBrokerTextField().setText(brokerName);
            ((BrokerTransAnalysisScreen) screen).getTopPanel().setBrokerCodeStr(brokerCode);
            // ((BrokerTransAnalysisScreen)
            // screen).getTopPanel().getBrokerTextField().selectAll();
            ((BrokerTransAnalysisScreen) screen).getTopPanel().setUserAction(true);
            ((BrokerTransAnalysisScreen) screen).getTopPanel().setBrokerSearchDone(true);

            ((BrokerTransAnalysisScreen) screen).changePanel(BrokerTransAnalysisScreen.ANABYBROKER);
            ((BrokerTransAnalysisScreen) screen).getTopPanel().getBrokerComboBox().repaint();
        }

        if (brokerInfo != null && screen instanceof BrokerMonitorScreen) {
            String brokerName = brokerInfo.getBrokerName();
            String brokerCode = brokerInfo.getBrokerCode();

            if (brokerName.equals("")) {
                brokerName = brokerInfo.getBrokerEngName();
            }

            // System.out.println("Selected Broker's Name2 in changeDefaultPanel from BrokerSearchListTablePanel="+brokerName);

            // ((BrokerTransAnalysisScreen)
            // screen).getTopPanel().clearStockCode();
            ((BrokerMonitorScreen) screen).getTopPanel().setBrokerSearchVisible(false);
            // ((BrokerTransAnalysisScreen)
            // screen).getTopPanel().getBrokerTextField().requestFocus();
            ((BrokerMonitorScreen) screen).getTopPanel().getBrokerTextField().setText(brokerName);
            ((BrokerMonitorScreen) screen).getTopPanel().setBrokerCode(brokerCode);
            ((BrokerMonitorScreen) screen).getTopPanel().setBrokerName(brokerName);
            // ((BrokerTransAnalysisScreen)
            // screen).getTopPanel().getBrokerTextField().selectAll();
            ((BrokerMonitorScreen) screen).getTopPanel().setUserAction(true);
            ((BrokerMonitorScreen) screen).getTopPanel().setBrokerSearchDone(true);

            // ((BrokerMonitorScreen)
            // screen).changePanel(BrokerTransAnalysisScreen.ANABYBROKER);
            ((BrokerMonitorScreen) screen).getBrokerMonitorDataPanel().changeBrokerFirm(brokerCode);
            ((BrokerMonitorScreen) screen).getTopPanel().getBrokerComboBox().repaint();
        }
    }

    public void setPageDown() {
        setCurrPage(UP);
        highlightRow = renderer.getHighlightRow(UP);
    }

    public void setPageUp() {
        setCurrPage(DOWN);
        highlightRow = renderer.getHighlightRow(UP);
    }

    // public void setItemDown() {
    // //setCurrPage(UP);
    // //highlightRow = renderer.getHighlightRow(UP);
    // System.err.println("setItemDown() in BrokerSearchTable");
    // highlightRow = renderer.getHighlightRow(DOWN);
    // highlightRow++;
    // renderer.setHighlightRow(highlightRow);
    // if (highlightRow > ROWS) {
    // setCurrPage(UP);
    // highlightRow = renderer.getHighlightRow(UP);
    // }
    // }

    public static boolean isStockNamewithSymbol(String filterStr) {
        String[] symbol = ResManager.getIgnorKeys(new Integer(1012));
        boolean inputSymbolFlag = false;
        for (int i = 0; i < symbol.length; i++) {
            if (filterStr.contains(symbol[i])) {
                inputSymbolFlag = true;
                break;
            }
        }
        return inputSymbolFlag;
    }

    public void setEnBrokerInfoHighLightPostion(BrokerSrchStruct brokerInfo, String highlightString,
            boolean isStockNamewithSymbol) {
        int startPos = 0;
        int endPos = 0;
        String text = "";
        String textWithoutSpace = "";
        String symbolString = "";
        if (isStockNamewithSymbol) {
            text = brokerInfo.getEngName();
            textWithoutSpace = brokerInfo.getNoSpecialSymbolBrokerEngName();
            symbolString = notInputSynbolString;
        } else {
            text = brokerInfo.getEngName();
            textWithoutSpace = brokerInfo.getNoAllSymbolBrokerEngName();
            symbolString = allSymbolString;
        }

        if (textWithoutSpace.indexOf(highlightString) != -1) {
            char[] textArray = text.toCharArray();
            char[] filterStringArray = highlightString.toCharArray();
            int i = 0;

            for (startPos = 0; startPos < text.length(); startPos++) {
                if (textArray[startPos] == filterStringArray[i]) {
                    endPos = startPos;
                    endPos++;
                    i++;
                    while ((i < filterStringArray.length)
                            && endPos < textArray.length
                            && ((textArray[endPos] == filterStringArray[i]) || (symbolString.contains(String
                                    .valueOf(textArray[endPos]))))) {
                        if (symbolString.contains(String.valueOf(textArray[endPos]))) {
                            endPos++;
                        } else if (textArray[endPos] == filterStringArray[i]) {
                            endPos++;
                            i++;
                        }
                        if (i >= filterStringArray.length) {
                            break;
                        }
                    }
                    if (i >= filterStringArray.length) {
                        break;
                    } else {
                        i = 0;
                    }
                } else {
                    i = 0;
                }

            }
            brokerInfo.setEnHighLightBeginPos(startPos);
            brokerInfo.setEnHighLightEndPos(endPos);
        }
    }

    public String getNotInputSynbolString() {
        String[] symbol = ResManager.getIgnorKeys(new Integer(1010));
        String str = "";
        for (int i = 0; i < symbol.length; i++) {
            str = str + symbol[i];
        }
        return str;
    }

    private String getAllSymbolString() {
        String[] symbol = ResManager.getIgnorKeys(new Integer(1012));
        String str = "";
        for (int i = 0; i < symbol.length; i++) {
            str = str + symbol[i];
        }
        return str;
    }

    public void clearBorkerHighLighPostion(BrokerSrchStruct brokerInfo) {
        brokerInfo.setChHighLightBeginPos(-1);
        brokerInfo.setChHighLightEndPos(-1);
        brokerInfo.setEnHighLightBeginPos(-1);
        brokerInfo.setEnHighLightEndPos(-1);
        brokerInfo.setSingleChPos(null);
    }

    public void singleChBorkerHighlight(BrokerSrchStruct brokerInfo, String highlightString) {
        char[] stringArray = highlightString.toCharArray();
        int idxTC[] = new int[stringArray.length];
        int idxSC[] = new int[stringArray.length];
        boolean[] isFilterTC = new boolean[stringArray.length];
        boolean[] isFilterSC = new boolean[stringArray.length];
        boolean advMatchTC = false;
        boolean advMatchSC = false;
        String textTC = null;
        String textSC = null;
        String subStrTC = null;
        String subStrSC = null;

        textTC = (String) brokerInfo.getTcName();
        textSC = (String) brokerInfo.getScName();

        for (int i = 0; i < stringArray.length; i++) {
            if (i == 0) {
                if (textTC != null && textTC.indexOf(stringArray[i]) != -1) {
                    isFilterTC[i] = true;
                    idxTC[i] = textTC.indexOf(stringArray[i]);
                } else {
                    isFilterTC[i] = false;
                    idxTC[i] = -1;
                }
                if (textSC != null && textSC.indexOf(stringArray[i]) != -1) {
                    isFilterSC[i] = true;
                    idxSC[i] = textSC.indexOf(stringArray[i]);
                } else {
                    isFilterSC[i] = false;
                    idxSC[i] = -1;
                }
                if (textTC != null)
                    subStrTC = textTC.substring(textTC.indexOf(stringArray[i]) + 1);
                if (textSC != null)
                    subStrSC = textSC.substring(textSC.indexOf(stringArray[i]) + 1);
            } else {
                if (subStrTC != null && subStrTC.indexOf(stringArray[i]) != -1) {
                    isFilterTC[i] = true;
                    idxTC[i] = subStrTC.indexOf(stringArray[i]) + 1 + idxTC[i - 1];
                } else {
                    isFilterTC[i] = false;
                    idxTC[i] = -1;
                }
                if (subStrSC != null && subStrSC.indexOf(stringArray[i]) != -1) {
                    isFilterSC[i] = true;
                    idxSC[i] = subStrSC.indexOf(stringArray[i]) + 1 + idxSC[i - 1];
                } else {
                    isFilterSC[i] = false;
                    idxSC[i] = -1;
                }
                if (subStrTC != null)
                    subStrTC = subStrTC.substring(subStrTC.indexOf(stringArray[i]) + 1);
                if (subStrSC != null)
                    subStrSC = subStrSC.substring(subStrSC.indexOf(stringArray[i]) + 1);
            }
        }
        for (int y = 0; y < isFilterTC.length; y++) {
            advMatchTC = isFilterTC[y];
            if (!advMatchTC)
                break;
        }
        for (int y = 0; y < isFilterSC.length; y++) {
            advMatchSC = isFilterSC[y];
            if (!advMatchSC)
                break;
        }

        if (advMatchTC) {
            brokerInfo.setSingleChPos(idxTC);
        }
        if (advMatchSC) {
            brokerInfo.setSingleChPos(idxSC);
        }
    }
}
