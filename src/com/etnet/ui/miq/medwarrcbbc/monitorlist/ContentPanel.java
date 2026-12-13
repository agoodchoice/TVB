package com.etnet.ui.miq.medwarrcbbc.monitorlist;

import info.clearthought.layout.TableLayout;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import com.etnet.client.IQClient;
import com.etnet.network.Sender;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.SortStruct;
import com.etnet.storage.struct.sortedstruct.SortFieldInfo;
import com.etnet.storage.struct.sortedstruct.SortOrder;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQComboBox;

/**
 * @author IQ team
 */
public class ContentPanel extends IQPanel {
    private MedMonitorListScreen screen;
    private HeaderPanel headerPanel;
    private UnderlyingInfoPanel underlyingInfoPanel;
    private FilterPanel filterPanel;
    private TablePanel tablePanel;

    private boolean isWarrant = true;
    private boolean isStarMode = false;
    private boolean isActive = false;

    /* sort command parameter */
    private static final String WAR_REQ_ID = "4";
    private static final String CBBC_REQ_ID = "5";
    private final String reqID;
    private int seqNo = -1;
    private String code = "HSIS.HSI";
    private SortOrder sortOrder = new SortOrder();
    private SortOrder filteredSortOrder = new SortOrder();
    private List<String> filterStrList = new ArrayList<String>();
    private int start = 0;
    private int recordNum = 50;

    /* quote command parameter */
    private String underlyingCode = null;
    private Vector<String> underlyingFieldIds = null;

    private IQComboBox comboBox;
    private JPanel sortFieldPanel;

    public IQComboBox getIQComboBox() {
        if (comboBox == null) {
            comboBox = this.headerPanel.getIQComboBox();
        }
        return comboBox;
    }

    public JPanel getSortFieldPanel() {
        if (sortFieldPanel == null) {
            sortFieldPanel = this.headerPanel.getSortFieldPanel();
        }
        return sortFieldPanel;
    }

    public JPanel getMainContentPanel() {
        return this;
    }

    public ContentPanel(Screen screen, boolean isWarrant) {
        this.screen = (MedMonitorListScreen) screen;
        this.isWarrant = isWarrant;
        if (isWarrant) {
            reqID = ContentPanel.WAR_REQ_ID;
        } else {
            reqID = ContentPanel.CBBC_REQ_ID;
        }

        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();

        underlyingInfoPanel.setUnderlyingCode(underlyingCode);
    }

    private void createGUI() {
        underlyingInfoPanel = new UnderlyingInfoPanel(this);
        filterPanel = new FilterPanel(this);

        tablePanel = new TablePanel(screen, isWarrant);
        tablePanel.setWarPanel(this);

        headerPanel = new HeaderPanel(this);
        headerPanel.setDataAccess(tablePanel.getDataAccess());
        headerPanel.setTablePanel(tablePanel);
        headerPanel.setScreen(screen);
        underlyingInfoPanel.setHeaderPanel(headerPanel);

        tablePanel.setFieldIdList(headerPanel.getFieldIdList());
        tablePanel.setFilterPanel(filterPanel);
        tablePanel.setHeaderPanel(headerPanel);

        underlyingFieldIds = underlyingInfoPanel.getFieldIdsVector();

        final double BH = 590 - 35;
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL },
                { TableLayout.FILL, 45D / BH, 90D / BH, 370D / BH } }));
        this.add(underlyingInfoPanel, "0, 0");
        this.add(filterPanel, "0, 1");
        this.add(tablePanel, "0, 2, 0, 3");
    }

    public void changeLayout(boolean isSimpleFilter) {
        this.remove(filterPanel);
        this.remove(tablePanel);

        if (isSimpleFilter) /* simple filter */
        {
            this.add(filterPanel, "0, 1");
            this.add(tablePanel, "0, 2, 0, 3");
        } else
        /* advanced filter */
        {
            this.add(filterPanel, "0, 1, 0, 2");
            this.add(tablePanel, "0, 3");
        }
        this.revalidate();
        this.repaint();
    }

    public void setColor() {
        headerPanel.setColor();
        underlyingInfoPanel.setColor();
        filterPanel.setColor();
        tablePanel.setColor();
    }

    public void setFont() {
        headerPanel.setFont();
        underlyingInfoPanel.setFont();
        filterPanel.setFont();
        tablePanel.setFont();
    }

    public void setText() {
        headerPanel.setText(); // TODO
        underlyingInfoPanel.setText();
        filterPanel.setText();
        tablePanel.setText();
    }

    @Override
    public void clearData() {
    }

    public void setDisplayAll() {
        filterPanel.setDisplayAll();
    }

    @Override
    public void active() {
        if (!this.isActive) {
            this.setActive(true);

            if (isStarMode) {
                tablePanel.setStarMode(isStarMode);

            } else {
                if ((underlyingCode == null) || (underlyingCode.trim().equalsIgnoreCase(""))) {
                    underlyingCode = "HSIS.HSI";
                    underlyingInfoPanel.setUnderlyingCode(underlyingCode);
                }
                screen.getCommandController().subscribeCode(underlyingCode, underlyingFieldIds, screen);

                this.seqNo = -1;
                this.setCodeListTimerStatus(true);
                filterPanel.restoreSession();
                setFoncus();
                // if (!isWarrant())
                // {
                // // called CBBC code list
                // String today = Util.getToday();
                // SimpleDateFormat srcDateFormat = new SimpleDateFormat("yyyyMMdd");
                // SimpleDateFormat desDateFormat = new SimpleDateFormat("yyyy-MM-dd");
                // try
                // {
                // today = desDateFormat.format(srcDateFormat.parse(today));
                // }
                // catch (ParseException e)
                // {
                // e.printStackTrace();
                // }
                // if (today != null)
                // {
                // screen.getCommandController().subscribeMemo(today, Sender.FIELD_CALLED_CBBC, screen);
                // }
                // }

            }
        }
    }

    private void setFoncus() {
        headerPanel.getTextField().requestFocusInWindow();
        boolean isFocus = headerPanel.getInputComboBox().requestFocusInWindow();
        if (!isFocus || !headerPanel.getInputComboBox().isFocusable()) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    headerPanel.getInputComboBox().requestFocus();
                }
            });
        }
    }

    @Override
    public void inactive() {
        if (this.isActive) {
            filterPanel.storeSession();
            this.setActive(false);
            tablePanel.clearCodeList();
            this.setCodeListTimerStatus(false);
            underlyingInfoPanel.clearData();
            headerPanel.clearData();

            if (!isStarMode) {
                if ((underlyingCode != null) && (!underlyingCode.trim().equalsIgnoreCase(""))) {
                    screen.getCommandController().unSubscribeCode(underlyingCode, underlyingFieldIds, screen);
                }

                if (seqNo != -1) {
                    screen.getCommandController().unSubscribeCodeSorting(reqID, seqNo,
                                                                         sortOrder.getOrder(0).getFieldID(), screen);
                    seqNo = -1;
                    tablePanel.clearCodeList();
                }
            }
        }
    }

    /**
     * when system reconnect to Steam Server, we need to send the Only HTTP request to HTTP Server. SS request has been
     * done in Data process layer.
     */
    public void reconnect() {

        // System.err.println("in MonitorListScreen.reconnect, seqNo=" + seqNo);
        // seqNo = -1;
        // seqNo = screen.getCommandController().subscribeCodeSorting(reqID, seqNo, Sender.COMMAND_ADD_SNAPSHOT, code,
        // getFilterSortOrder(), filterStrList, start,
        // recordNum, screen);
    }

    ActionListener codeListAction = new ActionListener() {
        public void actionPerformed(ActionEvent e) {
        	timerCount ++;
        	
        	// IQClient.print("-timerCount=" + timerCount);
        	
        	if(timerCount % 60 == 0) {
        		sendCodeListRequest();
        		IQClient.print("--sendCodeListRequest() is called...." +"\t timerCount=" + timerCount);
        	}
        	
        	tablePanel.frefreshTable();
        }
    };

    // Timer codeListTimer = new Timer(60 * 1000, codeListAction);
    Timer codeListTimer = new Timer(1 * 1000, codeListAction);
    long timerCount = 0;
    
    public void setCodeListTimerStatus(boolean start) {
        boolean hasStart = codeListTimer.isRunning();

        if (start) {
            sendCodeListRequest();
            if (!hasStart) {
                codeListTimer.restart();
            }
        } else if ((!start) && (hasStart)) {
            codeListTimer.stop();
        }
    }

    public void sendCodeListRequest() {
        // comment on 2010-12-16
        // seqNo = screen.getCommandController().subscribeCodeSorting(reqID, seqNo, Sender.COMMAND_ADD_SNAPSHOT, code,
        // sortOrder, filterStrList, start, recordNum, screen);
        seqNo = screen.getCommandController().subscribeCodeSorting(reqID, seqNo, Sender.COMMAND_ADD_SNAPSHOT, code,
                                                                   getFilterSortOrder(), filterStrList, start,
                                                                   recordNum, screen);
    }

    private SortOrder getFilterSortOrder() {
        filteredSortOrder.clear();
        if ((sortOrder != null) && (sortOrder.size() > 0)) {
            SortFieldInfo sfi = null;
            for (int i = 0; i < sortOrder.size(); i++) {
                sfi = sortOrder.get(i);
                if ((sfi != null) && (!filteredSortOrder.getAllSortFieldIds().contains(sfi.getFieldID()))) {
                    filteredSortOrder.addOrder(sfi);
                }
            }
        }
        
        System.err.println("filteredSortOrder=" + filteredSortOrder);
        
        return filteredSortOrder;
    }

    public void sendScrollRequest() {
        if (seqNo != -1) {
            filterStrList = filterPanel.getFilterList();
            // comment on 2010-12-16
            // seqNo = screen.getCommandController().subscribeCodeSorting(reqID, seqNo, Sender.COMMAND_ADD_SNAPSHOT,
            // code, sortOrder, filterStrList, start, recordNum, screen);
            this.sendCodeListRequest();
        }
    }

    public void sendSortRequest() {
        filterStrList = filterPanel.getFilterList();
        if (seqNo != -1) {
            screen.getCommandController().unSubscribeCodeSorting(reqID, seqNo, sortOrder.getOrder(0).getFieldID(),
                                                                 screen);
            tablePanel.clearCodeList();

            seqNo = -1;
        }

        start = 0;
        tablePanel.getDataAccess().setStartIndex(start);
        tablePanel.repaint();
        this.setCodeListTimerStatus(true);
    }

    public void changeUnderlyingCode(String code) {
        if ((code != null) && (!code.trim().equals(""))) {
            if ((underlyingCode != null) && (!underlyingCode.trim().equals(""))) {
                screen.getCommandController().unSubscribeCode(underlyingCode, underlyingFieldIds, screen);
            }

            underlyingInfoPanel.clearData();
            headerPanel.clearData();
            this.underlyingCode = code;
            underlyingInfoPanel.setUnderlyingCode(code);
            screen.getCommandController().subscribeCode(underlyingCode, underlyingFieldIds, screen);
        }
    }

    public FilterPanel getFilterPanel() {
        return filterPanel;
    }

    public boolean isWarrant() {
        return isWarrant;
    }

    public void update(DataStruct dataStruct) {
        if (dataStruct != null) {
            if (dataStruct instanceof SortStruct) {
                // System.out.println("update ---> SortStruct" + System.currentTimeMillis());
                final SortStruct struct = (SortStruct) dataStruct;
                int dataSeqNo = struct.getSeqNo();

                if (dataSeqNo != this.seqNo) {

                    return;
                }

                final List<String> codeList = struct.getList();

                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        tablePanel.update(struct);
                    }
                });
            } else if (dataStruct instanceof QuoteQueue) {
                // System.out.println("update ***> QuoteQueue");
                final QuoteQueue queue = (QuoteQueue) dataStruct;
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        underlyingInfoPanel.update(queue);
                        tablePanel.update(queue);
                    }
                });
            }
        }
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public SortOrder getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(SortOrder sortOrder) {
        this.sortOrder = sortOrder;
    }

    public boolean isStarMode() {
        return isStarMode;
    }

    public void setStarMode(boolean isStarMode) {
        this.isStarMode = isStarMode;
        tablePanel.setStarMode(isStarMode);
    }

    public String getUnderlyingCode() {
        return underlyingCode;
    }

    public void setUnderlyingCode(String underlyingCode) {
        this.underlyingCode = underlyingCode;
        underlyingInfoPanel.setUnderlyingCode(underlyingCode);
    }

    public int getStart() {
        return start;
    }

    public void setStart(int start) {
        this.start = start;
    }

    public int getRecordNum() {
        return recordNum;
    }

    public void setRecordNum(int recordNum) {
        this.recordNum = recordNum;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }

    public TablePanel getTablePanel() {
        return tablePanel;
    }

    public HeaderPanel getHeaderPanel() {
        return headerPanel;
    }

    public Screen getScreen() {
        return this.screen;
    }
}
