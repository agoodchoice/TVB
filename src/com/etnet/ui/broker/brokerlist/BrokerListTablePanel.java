package com.etnet.ui.broker.brokerlist;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.BrokerSrchStruct;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.brokerlist.bean.BrokerDataAccess;
import com.etnet.ui.broker.brokerlist.bean.BrokerInfo;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.translog.Util;

public class BrokerListTablePanel extends JPanel {
    BrokerListScreen screen;

    public BrokerListTablePanel(BrokerListScreen screen) {
        this.screen = screen;
        createGUI();
        dataInit();
    }

    IQTable brokerTable = new IQTable(3, 30);
    IQScrollPane scrollPane = new IQScrollPane();

    BrokerListTableModel model = new BrokerListTableModel();
    BrokerListTableCellRender renderer = new BrokerListTableCellRender();
    BrokerListTableHeaderRender headerRenderer = new BrokerListTableHeaderRender();
    BrokerDataAccess dataAccess = new BrokerDataAccess();
    IQLabel label = new IQLabel();
    TopPanel topPanel;

    // Edited By kenneth For BrokerList hightlight v6.9
    public void resetHighlight() {
        dataAccess.resetHighlight();
        model.fireTableDataChanged();
    }

    public void keyCodeUp(boolean upOrDown) {
        int noOfRow = getHeight() / brokerTable.getRowHeight() - 1;
        JScrollBar jSB = scrollPane.getVerticalScrollBar();
        int startRow = jSB.getValue() / brokerTable.getRowHeight();
        int endRow = startRow + noOfRow;
        int selectedRow = dataAccess.getHighlightRow();
        if (upOrDown) {
            dataAccess.codeUP();
            if ((selectedRow > endRow) || (selectedRow <= startRow)) {
                scrollPane.getVerticalScrollBar().setValue(dataAccess.getHighlightRow() * brokerTable.getRowHeight());
            }
        } else {
            dataAccess.codeDown();
            if ((selectedRow >= endRow) || (selectedRow < startRow)) {
                scrollPane.getVerticalScrollBar().setValue(
                                                           (dataAccess.getHighlightRow() - (noOfRow))
                                                                   * brokerTable.getRowHeight());
            }
        }
        repaint();
        revalidate();
    }

    // End Edited

    public void createGUI() {
        double[][] size = { { TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(scrollPane, "0,0");

        scrollPane.getViewport().add(brokerTable);
        label.setOpaque(true);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, label);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        brokerTable.setModel(model);
        brokerTable.setRowHeight(25);
        // brokerTable.setBaseRowHeight(19);
        brokerTable.setDefaultRenderer(Object.class, renderer);
        // brokerTable.setRowSelectionAllowed(false);
        brokerTable.setShowGrid(false);
        brokerTable.setIntercellSpacing(new Dimension(0, 0));

        // Kenneth Edited For IQ v6.9
        brokerTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = brokerTable.rowAtPoint(new Point(e.getX(), e.getY()));
                    BrokerInfo info = dataAccess.getData(row);
                    if (info != null) {
                        Map map = IQController.getInstance().getParamMap(IQClient.BROKER_MONITORING_ID);
                        if (topPanel.getGroupFlag()) {
                            map.put(StaticConst.SCREENPARAM_BROKEFIRMRCODE, info.getCode());
                        } else {
                            map.put(StaticConst.SCREENPARAM_BROKERCODE, info.getCode());
                        }
                        IQController.getInstance().userPressedMenuitem(IQClient.BROKER_MONITORING_ID, map);
                    }
                } else {
                    dataAccess.doMouseClick(brokerTable.rowAtPoint(new Point(e.getX(), e.getY())));
                    repaint();
                    revalidate();
                }
            }
        });
        // End Edited
        setTableColumnWidth();

        JTableHeader th = brokerTable.getTableHeader();
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(headerRenderer);
        th.addMouseListener(new SortColumnListener(brokerTable));

        // Added By Kenneth, For Broker List Highlight, v6.9
        brokerTable.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                case KeyEvent.VK_UP:
                    keyCodeUp(true);
                    break;
                case KeyEvent.VK_LEFT:
                    keyCodeUp(true);
                    break;
                case KeyEvent.VK_DOWN:
                    keyCodeUp(false);
                    break;
                case KeyEvent.VK_RIGHT:
                    keyCodeUp(false);
                    break;
                case KeyEvent.VK_ENTER:
                    linkToBrokerMonitoring();
                    break;
                default:
                    break;
                }
            }
        });
        // End Added
    }

    private void setTableColumnWidth() {
        // Util.setColumnWidth(brokerTable, new int[] { 94, 284, 279, 213 });
        Util.setColumnWidth(brokerTable, new int[] { 90, 390, 390 });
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
                setTableColumnWidth();
                setScrollBarToTop();
            } else {
                screen.getTopPanel().clearQuery();
                dataAccess.clearData();
            }
        }
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
    }

    public void update(List<BrokerSrchStruct> dataList, boolean groupFlag) {
        if (dataList != null) {
            dataAccess.updateData(dataList);
            model.setDataRow(dataAccess.getDataList().size());
            if (dataAccess.isGroupFlag() != groupFlag) {
                dataAccess.setGroupFlag(groupFlag);
                if (dataAccess.getOrder() == BrokerInfo.ORDERBY_CODE) {
                    if (ResManager.getLanguage() == 0) {
                        dataAccess.setOrder(BrokerInfo.ORDERBY_ENGNAME);
                    } else {
                        dataAccess.setOrder(BrokerInfo.ORDERBY_CHINAME);
                    }
                } else if (dataAccess.getOrder() != BrokerInfo.ORDERBY_CODE && !groupFlag) {
                    dataAccess.setOrder(BrokerInfo.ORDERBY_CODE);
                }
                dataAccess.reOrder();
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        model.fireTableDataChanged();
                        model.fireTableRowsUpdated(-1, -1);
                        setTableColumnWidth();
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
    }

    public void query() {
        Thread t = new Thread(new Runnable() {
            public void run() {
                query(screen.getTopPanel().getQueryStr(), screen.getTopPanel().getRegion(), screen.getTopPanel()
                        .getGroupFlag());
            }
        });
        t.start();
    }

    public void query(String queryStr, int region, boolean groupFlag) {
        if (!groupFlag) {
            if (region == 0) {
                List<BrokerSrchStruct> dataList = StaticDataController.getUngBrokerList(queryStr);
                update(dataList, groupFlag);
            } else {
                ;
            }
        } else {
            if (region == 0) {
                List<BrokerSrchStruct> dataList = StaticDataController.getGroBrokerList(queryStr);
                update(dataList, groupFlag);
            } else {
                ;
            }
        }
        // Edited by Kenneth, For Broker List highlight,V6.9
        this.resetHighlight();
        // End Edited
    }

    public void dataInit() {
        model.setDataAccess(dataAccess);
        model.setLanguage(ResManager.getLanguage());
        headerRenderer.setDataAccess(dataAccess);
        renderer.setDataAccess(dataAccess);
        // Thread t = new Thread(new Runnable() {
        // public void run() {
        // query();
        // }
        // });
        // t.start();
    }

    public static void main(String[] args) {
        Util.testPanel(new BrokerListTablePanel(null), 890, 555);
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
            if (screen.getTopPanel().getGroupFlag())
                return;
            newOrder = BrokerInfo.ORDERBY_CODE;
            break;
        case 1:
            newOrder = BrokerInfo.ORDERBY_ENGNAME;
            break;
        case 2:
            newOrder = BrokerInfo.ORDERBY_CHINAME;
            break;
        case 3:
            newOrder = BrokerInfo.ORDERBY_REGION;
            break;
        case 4:
            newOrder = BrokerInfo.ORDERBY_SCNAME;
            break;
        }

        if (newOrder != -1) {
            if (newOrder == oldOrder) {
                dataAccess.setAsc(!dataAccess.isAsc());
            } else {
                dataAccess.setOrder(newOrder);
                dataAccess.setAsc(true);
            }
            dataAccess.reOrder();
            model.fireTableDataChanged();
        }
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("Title_Bar_BG");
        // Color whiteColor = ResManager.getColor("Title_Text");
        // Color buttonColor = ResManager.getColor("ButtonColor");
        // Color blackColor = ResManager.getColor("Text");
        // Color greyColor = new Color(204, 204, 204);

        this.setBackground(bgColor);

        headerRenderer.setColor();
        renderer.setColor();

        /*
         * brokerNameComboBox.setBackground(bgColor); indexIndustryComboBox.setBackground(bgColor);
         * secNameCodeButton.setBackground(buttonColor); brokerNameComboBox.setForeground(whiteColor);
         * indexIndustryComboBox.setForeground(whiteColor);
         */

    }

    public void setFont() {
        renderer.setFont();
        model.setLanguage(ResManager.getLanguage());
        headerRenderer.setFont();
        /*
         * brokerCodeTextField.setFont(wordFont); brokerNameComboBox.setFont(comboBoxFont);
         * indexIndustryComboBox.setFont(comboBoxFont); secNameCodeButton.setFont(smallWordFont);
         */
    }

    public void setText() {
        // changeOrderStr = ResManager.getText("BrokerMonitorScreen.all");
        // userOrderStr = ResManager.getText("BrokerMonitorScreen.bid");
        // changeOrderLabel.setText(changeOrderStr);
        // delLabel.setText(ResManager.getText("BrokerMonitorScreen.ask"));
        /*
         * buttonTextSecName = ResManager.getText("BrokerMonitorScreen.secname"); buttonTextSecCode =
         * ResManager.getText("BrokerMonitorScreen.seccode"); titleAllIndexIndustry =
         * ResManager.getText("BrokerMonitorScreen.indexindustry"); titleHSI =
         * ResManager.getText("BrokerMonitorScreen.hsi"); titleCEI = ResManager.getText("BrokerMonitorScreen.cei");
         * titleCCI = ResManager.getText("BrokerMonitorScreen.cci");
         */
        model.setText();
        // this.setTableColumnWidth();
    }

    public void setFocus() {
        brokerTable.requestFocusInWindow();
    }

    public void linkToBrokerMonitoring() {
        int row = brokerTable.getSelectedRow();
        BrokerInfo info = dataAccess.getData(row);
        if (info != null) {
            Map map = IQController.getInstance().getParamMap(IQClient.BROKER_MONITORING_ID);
            if (topPanel.getGroupFlag()) {
                map.put(StaticConst.SCREENPARAM_BROKEFIRMRCODE, info.getCode());
            } else {
                map.put(StaticConst.SCREENPARAM_BROKERCODE, info.getCode());
            }
            IQController.getInstance().userPressedMenuitem(IQClient.BROKER_MONITORING_ID, map);
        }
    }

    public void setTopPanel(TopPanel topPanel) {
        this.topPanel = topPanel;
    }

    public void setScrollBarToTop() {
        scrollPane.getVerticalScrollBar().setValue(0);
    }
}
