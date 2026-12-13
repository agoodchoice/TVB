package com.etnet.ui.sector;

import static com.etnet.client.StaticConst.SCREENOPTION_NEWS_ETNETNEWS;
import static com.etnet.client.StaticConst.SCREENPARAM_OPTION;
import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.event.AdjustmentEvent;
import java.awt.event.AdjustmentListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.BoundedRangeModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.network.Sender;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.storage.struct.SortStruct;
import com.etnet.storage.struct.sortedstruct.SortFieldInfo;
import com.etnet.storage.struct.sortedstruct.SortOrder;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.sector.screen.ShHkSectorScreen;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.HandCursorMouseListener;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQLabel;

import com.etnet.ui.componets.IQLegend;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.sector.bean.QuotaPercentInfo;
import com.etnet.ui.sector.bean.StockDataAccess;
import com.etnet.ui.sector.bean.StockInfo;
import com.etnet.ui.sector.bean.StockInfoComparator;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.Formatter;
import com.etnet.ui.util.SectorUtil;

public class SHHKConnectOverviewPanel extends InnerPanel {

    Vector<String> fieldIds = new Vector<String>();
    Vector<String> sortFieldIds = new Vector<String>();
    public IQScrollPane scrollPane = new IQScrollPane();
    IQTable sortTable = new IQTable();
    StockDataAccess dataAccess = new StockDataAccess();
    SortTableModel model;
    SortTableRenderer renderer;
    SortHeaderTableRenderer headRenderer;
    IQComboBox industryCombobox;

    JPanel topPanel = new JPanel();
    
    public IQLabel sh_hkNLabel;
    public IQLabel sz_hkNLabel;
    
    public IQLabel sh_hkSLabel;  //HK
    
    IQLabel splitLabel;
    
    IQLabel splitLabel2;
    
    public IQLabel currSelectedLb;
    Color highLightFgColor = null;
    Color linkFgColor = null;
    boolean isNeedSort = true;
    Set<Integer> rowSet = new TreeSet<Integer>();

    JPanel linkPanel = new JPanel();

    public static String SH_HK_CONNECT_OVERVIEW = "SH_HK_Connect";
    public static String HK_SH_CONNECT_OVERVIEW = "HK_SH_Connect";
    //public static String HK_SZ_CONNECT_OVERVIEW = "HK_SZ_Connect";
    List<String> industryCodeList;
    List<String> codeList = new ArrayList<String>();
    List<String> industryNameList = new ArrayList<String>();

    DefaultComboBoxModel industryComboBoxModel;
    private JScrollBar bar = null;

    private final String allIndustryAShareReqId = "6";
    private String allIndustryAShareReqCode = "9";
    private String szIndustryShareReqCode = "11";
    
    private final String dividIndustyryAShareReqId = "15";
    private final String dividIndSzShareReqId = "17";

    private final String allIndustryReqId = "6";
    private String allIndustryReqCode = "1";
    private final String dividIndustyryReqId = "2";

    private String reqId = allIndustryAShareReqId;
    private String code = allIndustryAShareReqCode;
    private int seqNo = -1;

    private String shhkViewType = SH_HK_CONNECT_OVERVIEW;

    private List<String> filters = new ArrayList<String>();

//shHkQuota panel.
    private JPanel shHkQuotaPanel = new JPanel();
    private JLabel leftQuotaLbl;
    private JLabel rightQuotaLbl;
    private JLabel profInvestorInfor;
    
    private String leftDailyQuotaValue = "--    ";
    private String rightDailyQuotaValue = "--    ";
    private String leftRemainQuotaValue = "--    ";
    private String rightRemainQuotaValue = "--    ";

    private QuotaPercentBar leftBar = new QuotaPercentBar(false);
    private QuotaPercentBar rightBar = new QuotaPercentBar(false);

    private UnResizableTableLayout topPaneLayout = null;
    private UnResizableTableLayout quotaPaneLayout = null;
    private UnResizableTableLayout linkPanelLayout = null;
    private double width_linkPanel = 296;
//    private IQLegend shhkTypeCLegend;
//    private IQLegend shhkTypeELegend;
    private IQLabel shhkTypeCLegend;
    private IQLabel shhkTypeELegend;
    private IQLabel splitLbl1;
    private IQLabel shhkTypeCElbl;
    private JPanel legendPnl;
    private double width_legend = 210d;
    
    // SH-HK connection
    public static final String SHDailyQuotaLimitCode = "GLOBAL.SDL";
    public static final String SHDailyQuotaBalanceCode = "HSIS.SDQ";

    // HK-SH
    public static final String HK_SH_DailyQuotaLimitCode = "GLOBAL.HDL";
    public static final String HK_SH_DailyQuotaBalanceCode = "GLOBAL.HDQ";
    
    // HK-SZ
    public static final String HK_SZ_DailyQuotaLimitCode = "GLOBAL.KDL";
    public static final String HK_SZ_DailyQuotaBalanceCode = "GLOBAL.KDQ";

    // SZ-HK connection
    public static final String SZDailyQuotaLimitCode = "GLOBAL.ZDL";
    public static final String SZDailyQuotaBalanceCode = "HSIS.ZDQ";
    
    private List<String> quotaCodes = new ArrayList<String>();
    private List<String> quotaFieldIds = new ArrayList<String>();
    private QuotaPercentInfo quotaPercentDaily4Right = new QuotaPercentInfo();
    private QuotaPercentInfo quotaPercentDaily4Left = new QuotaPercentInfo();
    private ImageIcon infoIcon = ResManager.getIcon(StaticConst.ICON_INFO);
    private IQLabel dailyInfoLabel = new IQLabel();
    double  autoResizeRatio =IQController.monitorRatio;
    
    public SHHKConnectOverviewPanel(Screen screen) {
        this.screen = screen;
        if (screen instanceof SectorScreen) {
            shhkViewType = HK_SH_CONNECT_OVERVIEW;
            reqId = allIndustryReqId;
            code = allIndustryReqCode;
            width_legend = 213d;
        } else {
            shhkViewType = SH_HK_CONNECT_OVERVIEW;
            reqId = allIndustryAShareReqId;
            code = allIndustryAShareReqCode;
        }
        
        fieldIds.add(ResManager.getFieldID("code"));
        fieldIds.add(ResManager.getFieldID("nameEng"));
        fieldIds.add(ResManager.getFieldID("nameSChi"));
        fieldIds.add(ResManager.getFieldID("nameTChi"));
        fieldIds.add(ResManager.getFieldID("nominal"));
        fieldIds.add(ResManager.getFieldID("change"));
        fieldIds.add(ResManager.getFieldID("perChange"));
        fieldIds.add(ResManager.getFieldID("buySellTurnoverRatioBar"));
        fieldIds.add(ResManager.getFieldID("stockConnect"));
        fieldIds.add(ResManager.getFieldID("turnover"));
        fieldIds.add(ResManager.getFieldID("high"));
        fieldIds.add(ResManager.getFieldID("low"));
        fieldIds.add(ResManager.getFieldID("PERatio"));
        fieldIds.add(ResManager.getFieldID("52WkHigh"));
        fieldIds.add(ResManager.getFieldID("52WkLow"));
        
        if (screen instanceof ShHkSectorScreen) {
            fieldIds.add(ResManager.getFieldID("prefixGBName"));
            fieldIds.add(ResManager.getFieldID("S_SZ_ProfInvestor"));
        } else {
        	fieldIds.add(ResManager.getFieldID("S_HK_SZ_StockConnect")); 
        }
        
        quotaFieldIds.add(StaticConst.FIELDID_TURNOVER);
        quotaCodes.add(SHDailyQuotaBalanceCode);
        quotaCodes.add(SHDailyQuotaLimitCode);
        
        
        quotaCodes.add(HK_SH_DailyQuotaBalanceCode);
        quotaCodes.add(HK_SH_DailyQuotaLimitCode);
        quotaCodes.add(HK_SZ_DailyQuotaBalanceCode);
        quotaCodes.add(HK_SZ_DailyQuotaLimitCode);

        quotaCodes.add(SZDailyQuotaBalanceCode);
        quotaCodes.add(SZDailyQuotaLimitCode);

        // 319 is the SH stock connect type.only C,E or Empty,It needs C or E types
        // 437 for SZ connect
        filters.add("319=E|319=C|437=E|437=C");
        createGUI();
    }

    public void createGUI() {
        industryCombobox = new IQComboBox();

        sh_hkNLabel = new IQLabel();
        sh_hkSLabel = new IQLabel();
        splitLabel = new IQLabel();
        sz_hkNLabel = new IQLabel();
        splitLabel2 = new IQLabel();

        shhkTypeCLegend = new IQLabel();
        shhkTypeELegend = new IQLabel();
        shhkTypeCLegend.setHorizontalAlignment(SwingConstants.LEFT);
       
        
        shhkTypeCElbl = new IQLabel();
        splitLbl1 = new IQLabel();
        splitLbl1.setHorizontalAlignment(SwingConstants.CENTER);
        legendPnl = new JPanel();

        double[][] legendPnlSize = {
                { 15 *autoResizeRatio, 10 *autoResizeRatio, 15 *autoResizeRatio, 4*autoResizeRatio, UnResizableTableLayout.FILL },
                { UnResizableTableLayout.FILL,7 *autoResizeRatio} };
//        double[][] legendPnlSize = {
//                { 11 / width_legend, 10 / width_legend, 11 / width_legend, 4, UnResizableTableLayout.FILL },
//                { UnResizableTableLayout.FILL } };
        legendPnl.setLayout(new UnResizableTableLayout(legendPnlSize));
        legendPnl.add(shhkTypeCLegend, "0,0");
        
        legendPnl.add(splitLbl1, "1,0,1,1");
        
      
        legendPnl.add(shhkTypeELegend, "2,0");
        
        legendPnl.add(shhkTypeCElbl, "4,0,4,1");
        linkPanel.setOpaque(false);
        topPanel = new JPanel();
        
        if (screen instanceof SectorScreen) {
            currSelectedLb = sh_hkSLabel;
            codeList.addAll(StaticDataController.getSHShare_ConState_HList());
        } else {
            currSelectedLb = sh_hkNLabel;
            quotaPercentDaily4Left.setTotal(null);
        	quotaPercentDaily4Left.setBalance(null);
            codeList.addAll(StaticDataController.getSHShare_ConState_AList());
        }
        
        industryAndCodeInit();

        double width = 780d;
        double height = 33d;
        double[][] topLayoutSize = {
                { 5 *autoResizeRatio, 260 *autoResizeRatio, 15*autoResizeRatio, 230 *autoResizeRatio,UnResizableTableLayout.FILL,300*autoResizeRatio },
                { 5 *autoResizeRatio, UnResizableTableLayout.FILL, 5 *autoResizeRatio } };
//        double[][] topLayoutSize = {
//                { 5 / width, 260 / width, 15 / width, width_legend / width, UnResizableTableLayout.FILL },
//                { 5 / height, UnResizableTableLayout.FILL, 5 / height } };
        topPaneLayout = new UnResizableTableLayout(topLayoutSize);
        topPanel.setLayout(topPaneLayout);
        topPanel.add(industryCombobox, "1,1");
        topPanel.add(legendPnl, "3,1");
        
        if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
            double[] colSize = {UnResizableTableLayout.FILL, 48 *autoResizeRatio, 8*autoResizeRatio, 48 *autoResizeRatio, 8*autoResizeRatio,
                    48 *autoResizeRatio, 8*autoResizeRatio };
//            double[] colSize = { UnResizableTableLayout.FILL, 48 / width_linkPanel, 8, 48 / width_linkPanel, 8,
//                    48 / width_linkPanel, 5 };
            linkPanelLayout = new UnResizableTableLayout(new double[][] { colSize, { UnResizableTableLayout.FILL } });
            linkPanel.setLayout(linkPanelLayout);
            layoutLinkPanel();
            topPanel.add(linkPanel, "5,1");
        }

        industryCombobox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.DESELECTED) {
                    SHHKConnectOverviewPanel.this.setActive(false);
                } else if (e.getStateChange() == ItemEvent.SELECTED) {
                    int idx = industryCombobox.getSelectedIndex();
                    if (idx == 0) {
                        if (shhkViewType.equals(SH_HK_CONNECT_OVERVIEW)) {
                            reqId = allIndustryAShareReqId;
                            if (currSelectedLb == sz_hkNLabel) {
                                code = szIndustryShareReqCode;
                            } else {
                                code = allIndustryAShareReqCode;
                            }
                        } else {
                            reqId = allIndustryReqId;
                            code = allIndustryReqCode;
                        }
                    } else {
                        if (shhkViewType.equals(SH_HK_CONNECT_OVERVIEW)) {
                            if (currSelectedLb == sz_hkNLabel) {
                                reqId = dividIndSzShareReqId;
                            } else {
                                reqId = dividIndustyryAShareReqId;
                            }
                        } else {
                            reqId = dividIndustyryReqId;
                        }
                        code = industryCodeList.get(idx - 1);
                    }
                    bar.setValue(0);
                    SHHKConnectOverviewPanel.this.setActive(true);
                }
            }
        });

        dailyInfoLabel.addMouseListener(new HandCursorMouseListener());
        
        HandCursorMouseListener listener = new HandCursorMouseListener() {
            public void mouseEntered(MouseEvent e) {
                if (e.getSource() != currSelectedLb) {
                    super.mouseEntered(e);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                IQLabel lb = (IQLabel) e.getSource();
                lb.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
            }

            public void mouseClicked(MouseEvent e) {
                IQLabel lb = (IQLabel) e.getSource();

                if (!AccessRightController.getInstance().isHaveSHShareAccessRight() && lb == sh_hkNLabel) {
                    return;
                }
                if (!AccessRightController.getInstance().isHaveSZShareAccessRight() && lb == sz_hkNLabel) {
                    return;
                }

                if (currSelectedLb == lb) {
                    return;
                }

                if (screen instanceof ShHkSectorScreen) {
                	 if(lb == sh_hkNLabel || lb == sz_hkNLabel){                 	
	                	quotaPercentDaily4Left.setTotal(null);
	                	quotaPercentDaily4Left.setBalance(null);
                	 }
                	
                    labelChangeListener(lb);
                } else if (screen instanceof SectorScreen) {
                    sectorChangeView(lb);
                    currSelectedLb = sh_hkSLabel;
                }
            }
        };

        sh_hkNLabel.addMouseListener(listener);
        sh_hkSLabel.addMouseListener(listener);
        sz_hkNLabel.addMouseListener(listener);

        model = new SortTableModel(shhkViewType);
        renderer = new SortTableRenderer(shhkViewType);
        headRenderer = new SortHeaderTableRenderer(shhkViewType);

        leftQuotaLbl = new JLabel();
        rightQuotaLbl = new JLabel();
        profInvestorInfor = new JLabel();
        profInvestorInfor.setHorizontalAlignment(SwingConstants.RIGHT);
        
        dailyInfoLabel.setToolTipText("");

        splitLbl1.setText("/");

        leftBar.setBarHeightRatio(0.55);
        rightBar.setBarHeightRatio(0.55);
        
        shHkQuotaPanel.setLayout(quotaPaneLayout);
        this.layoutQuotaPanel();
        double[][] size = { { UnResizableTableLayout.FILL }, { 33*autoResizeRatio, 30*autoResizeRatio, UnResizableTableLayout.FILL } };
//        double[][] size = { { UnResizableTableLayout.FILL }, { 33, 30, UnResizableTableLayout.FILL } };
        this.setLayout(new UnResizableTableLayout(size));
        this.add(topPanel, "0,0");
        this.add(shHkQuotaPanel, "0,1");
        this.add(scrollPane, "0,2");
        renderer.setDataAccess(dataAccess);
        model.setDataAccess(dataAccess);
        headRenderer.setDataAccess(dataAccess);
        dataAccess.setOrder(StockInfoComparator.ORDERBY_CODE);
        dataAccess.setAsc(true);

        scrollPane.getViewport().add(sortTable);
        sortTable.setModel(model);
        sortTable.setRowHeight((int)(22*autoResizeRatio));
        sortTable.setDefaultRenderer(Object.class, renderer);
        sortTable.setRowSelectionAllowed(false);
        sortTable.setShowGrid(false);
        sortTable.setIntercellSpacing(new Dimension(0, 0));

        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, new JLabel());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        sortTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        JTableHeader th = sortTable.getTableHeader();
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(headRenderer);
        th.addMouseListener(new SortColumnListener(sortTable));

        sortTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                Point p = new Point(e.getX(), e.getY());
                int columnIndex = sortTable.columnAtPoint(p);
                int row = sortTable.getSelectedRow();
                StockInfo info = dataAccess.getData(row);
                if (info != null) {
                    if (columnIndex == 11) {
                        TableColumn column = sortTable.getColumn(sortTable.getColumnName(columnIndex));
                        int selectedColumnWidth = column.getWidth();
                        TableColumnModel colModel = sortTable.getColumnModel();
                        int countWidth = 0;
                        for (int i = 0; i < colModel.getColumnCount(); i++) {
                            int columnWidth = colModel.getColumn(i).getWidth();
                            if (i < columnIndex)
                                countWidth += columnWidth;
                        }
                        double ratio = (p.getX() - countWidth) / selectedColumnWidth;
                        int imageIndex = renderer.getClickedImage(ratio);
                        if (imageIndex != -1) {
                            if (imageIndex == 0) {
                                Map map = IQController.putCode(IQClient.NEWS_ID, info.getCode());
                                map.put(SCREENPARAM_OPTION, SCREENOPTION_NEWS_ETNETNEWS);
                                IQController.getInstance().userPressedMenuitem(IQClient.NEWS_ID, map);
                            } else if (imageIndex == 1) {
                                IQController.getInstance().userPressedMenuitem(
                                                                               IQClient.CHART_ID,
                                                                               IQController.putCode(IQClient.CHART_ID,
                                                                                                    info.getCode()));
                            } else if (imageIndex == 2) {
                                int funcId;
                                String code = info.getCode();
                                if (shhkViewType.equals(SH_HK_CONNECT_OVERVIEW)) {
                                    funcId = IQClient.SH_ASHARES_COMP_INFO_ID;
                                    code = Util.getDisCode(code);
                                } else {
                                    funcId = IQClient.COMPANY_INFO_ID;
                                }
                                IQController.getInstance().userPressedMenuitem(funcId,
                                                                               IQController.putCode(funcId, code));
                            }
                            return;
                        }
                    }

                    if (e.getClickCount() == 2) {
                        int col = sortTable.getSelectedColumn();
                        if (col == 0 || col == 1) {
                            IQController iqcController = IQController.getInstance();
                            int iqMode = iqcController.getIQMode();
                            int funcId;

                            if (iqMode == IQClient.FIQ_MODE) {
                                if (shhkViewType.equals(SH_HK_CONNECT_OVERVIEW)) {
                                    funcId = IQClient.SH_ASHARES_QUOTE_ID;
                                } else {
                                    funcId = IQClient.SINGLE_QUOTE_ID;
                                }
                            } else {
                                funcId = IQClient.MED_SINGLE_QUOTE_ID;
                            }
                            IQClient.getInstance().getIqController().userPressedMenuitem(
                                                                                         funcId,
                                                                                         IQController
                                                                                                 .putCode(funcId, info
                                                                                                         .getCode()));
                            return;
                        }
                    }
                    String code = info.getCode();
                    if (code.equals(dataAccess.getHighlightCode())) {
                        dataAccess.setHighlightCode(null);
                    } else
                        dataAccess.setHighlightCode(code);
                    model.fireTableDataChanged();
                }
            }
        });
        bar = scrollPane.getVerticalScrollBar();
        bar.addAdjustmentListener(new AdjustmentListener() {
            public void adjustmentValueChanged(AdjustmentEvent e) {
                int startIndex = Math.round((float) model.getRowCount() * e.getValue() / bar.getMaximum());
                BoundedRangeModel barModel = bar.getModel();
                int endIndex = Math.round((float) model.getRowCount() * (e.getValue() + barModel.getExtent())
                        / bar.getMaximum()) - 1;
                rollbar(startIndex, endIndex);
            }
        });
        setTableColumnWidth();

        if (!AccessRightController.getInstance().isHaveSHShareAccessRight()) {
            sh_hkNLabel.setEnabled(false);
        }
        if (!AccessRightController.getInstance().isHaveSZShareAccessRight()) {
            sz_hkNLabel.setEnabled(false);
        }
        
        
    }

    private void labelChangeListener(IQLabel lb) {
        if (lb != sh_hkSLabel) {
            currSelectedLb = lb;
            
            quotaPercentDaily4Left.setTotal(null);
        	quotaPercentDaily4Left.setBalance(null);
        	
            reqId = allIndustryAShareReqId;
            industryAndCodeInit();
            switchLabelIndex(false);
            
            // 
            
            int idx = industryCombobox.getSelectedIndex();
            
            if (currSelectedLb == sz_hkNLabel) {
                if (idx != 0) {
                    reqId = dividIndSzShareReqId;
                    code = industryCodeList.get(idx - 1);
                } else {
                    code = szIndustryShareReqCode;
                }
                
                shhkTypeCElbl.setText(ResManager.getText("ShHkSectorScreen.StockType_SZShare_Comment"));
                
                SectorUtil.getInstance().setTableColumnLength(0, sortTable);

                ((ShHkSectorScreen) screen).getPanelMapType().put(SHHKConnectOverviewPanel.this, 1);
            } else {
            	
                if (idx != 0) {
                    reqId = dividIndustyryAShareReqId;
                    code = industryCodeList.get(idx - 1);
                } else {
                    code = allIndustryAShareReqCode;
                }
                shhkTypeCElbl.setText(ResManager.getText("ShHkSectorScreen.StockType_AShare_Comment"));
                SectorUtil.getInstance().setTableColumnLength((int)(118*autoResizeRatio), sortTable);
                ((ShHkSectorScreen) screen).getPanelMapType().put(SHHKConnectOverviewPanel.this, 0);
            }
            switchLabelIndex(true);
        } else {
            specialChangeView();
        }
        setLabelColor();
        setLabelFont();
        layoutQuotaPanel();
    }

    public void changeTypeShOrSz() {
        if (screen instanceof ShHkSectorScreen) {
            // judge right
            if (currSelectedLb == sh_hkNLabel) {
                if (AccessRightController.getInstance().isHaveSZShareAccessRight()) {
                    currSelectedLb = sz_hkNLabel;
                    labelChangeListener(currSelectedLb);

                    SectorUtil.getInstance().setTableColumnLength(0, sortTable);
                } else {
                    specialChangeView();
                }
            } else if (currSelectedLb == sz_hkNLabel) {
                specialChangeView();
            }
        } else if (screen instanceof SectorScreen) {
            // judge right
            if (!AccessRightController.getInstance().isHaveSHShareAccessRight()
                    && !AccessRightController.getInstance().isHaveSZShareAccessRight()) {
                return;
            } else if (AccessRightController.getInstance().isHaveSHShareAccessRight()) {
                sectorChangeView(sh_hkNLabel);
            } else if (AccessRightController.getInstance().isHaveSZShareAccessRight()) {
                sectorChangeView(sz_hkNLabel);
            }
            currSelectedLb = sh_hkSLabel;
        }
        
        this.layoutQuotaPanel();
    }

    private void setLabelColor() {
        Color textColor = ResManager.getColor("TextColor");
        sh_hkNLabel.setForeground(linkFgColor);
        sh_hkSLabel.setForeground(linkFgColor);
        sz_hkNLabel.setForeground(linkFgColor);
        splitLabel.setForeground(textColor);
        splitLabel2.setForeground(textColor);
        currSelectedLb.setForeground(highLightFgColor);
    }

    private void setLabelFont() {
        Font titleFont = ResManager.getFont("ShHkSectorScreen.SH_HK_OverviewFont",autoResizeRatio);
        sh_hkNLabel.setFont(titleFont);
        sh_hkSLabel.setFont(titleFont);
        sz_hkNLabel.setFont(titleFont);
        splitLabel.setFont(titleFont);
        splitLabel2.setFont(titleFont);
        Font selectedFont = ResManager.getFont("ShHkSectorScreen.SH_HK_OverviewSelectedTypeFont",autoResizeRatio);
        currSelectedLb.setFont(selectedFont);
    }

    private synchronized void rollbar(final int startIndex, final int endIndex) {
        if (endIndex > (dataAccess.getStartIndex() + cacheRecordNumber - 1) || startIndex < dataAccess.getStartIndex()) {
            if (seqNo != -1 && dataAccess.getDataList().size() != 0) {
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        int newstartIndex = startIndex - 20;
                        if (newstartIndex < 0)
                            newstartIndex = 0;
                        cacheRecordNumber = endIndex - startIndex + 40;
                        subscribleSortQuote(dataAccess.getOrder(), seqNo, newstartIndex);
                        dataAccess.setStartIndex(newstartIndex);
                    }
                });
            }
        }
    }

    private void layoutQuotaPanel() {
        shHkQuotaPanel.removeAll();
        
        final double barWidth = 88;
        
        double[][] quotepnlSize = {
                { 5*autoResizeRatio, UnResizableTableLayout.PREFERRED, 5*autoResizeRatio, barWidth*autoResizeRatio, 5*autoResizeRatio, UnResizableTableLayout.FILL, 
                  5*autoResizeRatio, UnResizableTableLayout.PREFERRED, 5*autoResizeRatio, barWidth*autoResizeRatio, 5*autoResizeRatio },
                { 2*autoResizeRatio, UnResizableTableLayout.FILL, 2*autoResizeRatio } };
//        double[][] quotepnlSize = {
//                { 5, UnResizableTableLayout.PREFERRED, 5, barWidth, 5, UnResizableTableLayout.FILL, 
//                  5, UnResizableTableLayout.PREFERRED, 5, barWidth, 5 },
//                { 2, UnResizableTableLayout.FILL, 2 } };
        
        shHkQuotaPanel.setLayout(new UnResizableTableLayout(quotepnlSize));
        
        shHkQuotaPanel.removeAll();

        shHkQuotaPanel.add(leftQuotaLbl, "1,1");
        
        shHkQuotaPanel.add(leftBar, "3,1");
        

        
        if (shhkViewType.equals(SH_HK_CONNECT_OVERVIEW)) {
        	if (currSelectedLb == sz_hkNLabel) { //This is for SZ case
                shHkQuotaPanel.add(profInvestorInfor, "7,1,9,1");
        	}else if (currSelectedLb == sh_hkNLabel) {
        		// nothing to do at present.
        	}
        	
        }else{//for HK case.
            shHkQuotaPanel.add(rightQuotaLbl, "7,1");
            shHkQuotaPanel.add(rightBar, "9,1");
        }
        // shHkQuotaPanel.invalidate();
        shHkQuotaPanel.repaint(); //We need to add this line to repaint, otherwise, the component may not update
    }

    private void layoutLinkPanel() {
        linkPanel.removeAll();
        
        linkPanel.add(sh_hkNLabel, "1,0");
        linkPanel.add(splitLabel, "2,0");
        linkPanel.add(sz_hkNLabel, "3,0");
        
        linkPanel.add(splitLabel2, "4,0");
        linkPanel.add(sh_hkSLabel, "5,0");
    }

    public void industryAndCodeInit() {
        if (currSelectedLb == sh_hkNLabel) {
            industryCodeList = StaticDataController.getSHShareIndustryCodes();
        } else if (currSelectedLb == sz_hkNLabel) {
            industryCodeList = StaticDataController.getSZShareIndustryCodes();
        } else {
            industryCodeList = Util.getIndustryCodeList();
        }
        
        Collections.sort(industryCodeList);
        this.setTextForIndustryBox();
    }

    private void setTextForIndustryBox() {
        if (industryCodeList != null) {
            int oldSelectedIdx = industryCombobox.getSelectedIndex();
            if (oldSelectedIdx < 0) {
                oldSelectedIdx = 0;
            }

            industryNameList.clear();
            for (int i = 0; i < industryCodeList.size(); i++) {
                if (currSelectedLb == sh_hkNLabel) {
                    String indName = StaticDataController.getAShareIndustryName(industryCodeList.get(i), ResManager
                            .getLanguage());
                    industryNameList.add(indName);
                } else if (currSelectedLb == sz_hkNLabel) {
                    String indName = StaticDataController.getAShareIndustryName(industryCodeList.get(i), ResManager
                            .getLanguage());
                    industryNameList.add(indName);
                } else {
                    industryNameList.add(Util.getIndustryName(industryCodeList.get(i)));
                }
            }
            Vector<String> pageIndustryNameList = new Vector<String>();
            pageIndustryNameList.add(ResManager.getText("SectorScreen.AllIndustries"));
            pageIndustryNameList.addAll(industryNameList);
            industryComboBoxModel = new DefaultComboBoxModel(pageIndustryNameList);
            industryCombobox.setModel(industryComboBoxModel);
            industryCombobox.setSelectedIndex(oldSelectedIdx);
        }
    }

    private void setTableColumnWidth() {
        if (shhkViewType.equals(SH_HK_CONNECT_OVERVIEW)) {
            if (currSelectedLb == sz_hkNLabel) {
                Util.setColumnWidthbyRatio(sortTable, new int[] { 70, 115, 75, 65, 75, 0, 75, 70, 75, 75, 75, 64 },autoResizeRatio);
//                Util.setColumnWidth(sortTable, new int[] { 70, 115, 75, 65, 75, 0, 75, 70, 75, 75, 75, 64 });
                SectorUtil.getInstance().setTableColumnLength(0, sortTable);
            } else {
                Util.setColumnWidthbyRatio(sortTable, new int[] { 70, 115, 75, 65, 75, 118, 75, 70, 75, 75, 75, 64 },autoResizeRatio);
//                Util.setColumnWidth(sortTable, new int[] { 70, 115, 75, 65, 75, 118, 75, 70, 75, 75, 75, 64 });
            }
        } else {
            Util.setColumnWidthbyRatio(sortTable, new int[] { 70, 135, 75, 65, 75, 118, 75, 90, 75, 75, 75, 64 },autoResizeRatio);
//            Util.setColumnWidth(sortTable, new int[] { 70, 135, 75, 65, 75, 118, 75, 90, 75, 75, 75, 64 });
        }
    }

    int cacheRecordNumber = 50;

    public int getCacheRecordNumber() {
        return cacheRecordNumber;
    }

    public void setCacheRecordNumber(int cacheRecordNumber) {
        this.cacheRecordNumber = cacheRecordNumber;
    }

    public void setFocus() {
        industryCombobox.requestFocus();
    }

    // To improve the performance, try to update rows in the table as less as possible.
    public synchronized void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        if (obj instanceof SortStruct) {
            final SortStruct struct = (SortStruct) obj;
            List<String> codeList = struct.getList();
            int seqIndata = struct.getSeqNo();
            final int dataRow = struct.getListSize();
            if (seqIndata != this.seqNo) {
                return;
            }

            if (codeList != null) {
                List<String>[] codeArray = dataAccess.changeCodeList(codeList);
                if (codeArray != null) {
                    List<String> removeList = codeArray[0];
                    List<String> addList = codeArray[1];
                    if (removeList != null && removeList.size() > 0) {
                        screen.getCommandController().unSubscribeCode(removeList, fieldIds, screen);

                    }
                    if (addList != null && addList.size() > 0) {
                        screen.getCommandController().subscribeCode(addList, fieldIds, screen);
                    }
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            synchronized (dataAccess) {
                                model.setDataRow(dataRow);
                                model.fireTableDataChanged();
                                if (currSelectedLb == sz_hkNLabel) {
                                    SectorUtil.getInstance().setTableColumnLength(0, sortTable);
                                } else {
                                    SectorUtil.getInstance().setTableColumnLength((int)(118*autoResizeRatio), sortTable);
                                }
                            }
                        }
                    });
                }
            }
        } else if (obj instanceof QuoteQueue) {
            QuoteQueue queue = (QuoteQueue) obj;
            final boolean isSnapshot = queue.isSnapShot();

            if (queue.size() < 1) {
                return;
            }
            for (int i = 0; i < queue.size(); i++) {
                QuoteStruct struct = queue.getStruct(i);
                Long val = null;
                if (struct != null && struct.getFieldValueMap().get(StaticConst.FIELDID_TURNOVER) != null) {
                    val = (Long) struct.getFieldValueMap().get(StaticConst.FIELDID_TURNOVER);

                    
                    if (shhkViewType.equals(SH_HK_CONNECT_OVERVIEW)) {
                        
                    	if (currSelectedLb == sz_hkNLabel) {
                            // SZ
                        	if (struct.getCode().equals(SZDailyQuotaLimitCode)) {
                                quotaPercentDaily4Left.setTotal(val);
                                leftBar.setPercentBarValue(quotaPercentDaily4Left.getPrecent());

                            } else if (struct.getCode().equals(SZDailyQuotaBalanceCode)) {
                                quotaPercentDaily4Left.setBalance(val);
                                leftBar.setPercentBarValue(quotaPercentDaily4Left.getPrecent());
                            }
                        	
                        } else {
                            // SH
                        	if (struct.getCode().equals(SHDailyQuotaLimitCode)) {
                                dailyInfoLabel.setIcon(infoIcon);

                                quotaPercentDaily4Left.setTotal(val);
                                leftBar.setPercentBarValue(quotaPercentDaily4Left.getPrecent());
                            } else if (struct.getCode().equals(SHDailyQuotaBalanceCode)) {
                                quotaPercentDaily4Left.setBalance(val);
                                leftBar.setPercentBarValue(quotaPercentDaily4Left.getPrecent());
                            }
                        }
                    } else {
                    	
                    	if (struct.getCode().equals(HK_SH_DailyQuotaLimitCode)) {

                            dailyInfoLabel.setIcon(infoIcon);

                            quotaPercentDaily4Left.setTotal(val);
                            leftBar.setPercentBarValue(quotaPercentDaily4Left.getPrecent());
                        } else if (struct.getCode().equals(HK_SH_DailyQuotaBalanceCode)) {
                            quotaPercentDaily4Left.setBalance(val);
                            leftBar.setPercentBarValue(quotaPercentDaily4Left.getPrecent());
                            
                    		
                        }

                    	if (struct.getCode().equals(HK_SZ_DailyQuotaLimitCode)) {
                            quotaPercentDaily4Right.setTotal(val);
                            rightBar.setPercentBarValue(quotaPercentDaily4Right.getPrecent());
                        } else if (struct.getCode().equals(HK_SZ_DailyQuotaBalanceCode)) {
                            quotaPercentDaily4Right.setBalance(val);
                            rightBar.setPercentBarValue(quotaPercentDaily4Right.getPrecent());
                        }

                    }
                    updateBound(shhkViewType);
                }
            }

            synchronized (dataAccess) {
                isNeedSort = dataAccess.updateData(queue, rowSet);

                if (rowSet.size() < 1) {
                    return;
                }
            }
            
            updaterowsInTable(isSnapshot);
        }
    }

    public void updateBound(String shhkViewType) {
    	
        String[] leftTotalValue = Formatter.formatLongWithUnit4CutZero(ResManager.getLanguage(), quotaPercentDaily4Left
                .getTotal());
        String[] leftBlanceValue = Formatter.formatLongWithUnit(ResManager.getLanguage(), quotaPercentDaily4Left
                .getBalance());

        String[] rightTotalValue = Formatter.formatLongWithUnit4CutZero(ResManager.getLanguage(), quotaPercentDaily4Right.getTotal());
        String[] rightBalanceValue = Formatter.formatLongWithUnit(ResManager.getLanguage(), quotaPercentDaily4Right.getBalance());

        if(ResManager.getLanguage() == ResManager.ENG){
        	leftTotalValue = Formatter.formatLongWithUnit(ResManager.getLanguage(), quotaPercentDaily4Left.getTotal());

        	rightTotalValue = Formatter.formatLongWithUnit(ResManager.getLanguage(), quotaPercentDaily4Right.getTotal());
        }
        
        if (shhkViewType.equals(SH_HK_CONNECT_OVERVIEW)) {
        	
        	this.leftDailyQuotaValue = leftTotalValue[0] + leftTotalValue[1];
        	this.leftRemainQuotaValue = leftBlanceValue[0] + leftBlanceValue[1];
        	
        	if(this.leftDailyQuotaValue == null || this.leftDailyQuotaValue.length() == 0){
        		this.leftDailyQuotaValue = " -- ";
        	}
        	
        	if(this.leftRemainQuotaValue == null || this.leftRemainQuotaValue.length() == 0){
        		this.leftRemainQuotaValue = " -- ";
        	}
        	
            if (currSelectedLb == sz_hkNLabel) {
            	String quoteMark = ResManager.getText("ShHkSectorScreen.SzHkDailyQuota")
                        .replace("@remainAmount@", this.leftRemainQuotaValue)
                        .replace("@dailyAmount@", this.leftDailyQuotaValue);

                 this.leftQuotaLbl.setText(quoteMark);
                 
            } else {
         		  
            	
            	String quoteMark = ResManager.getText("ShHkSectorScreen.ShHkDailyQuota")
                        .replace("@remainAmount@", this.leftRemainQuotaValue)
                        .replace("@dailyAmount@", this.leftDailyQuotaValue);

                 this.leftQuotaLbl.setText(quoteMark);
            }
            
        } else {
        	this.leftDailyQuotaValue = leftTotalValue[0] + leftTotalValue[1];
        	this.leftRemainQuotaValue = leftBlanceValue[0] + leftBlanceValue[1];

           	if(this.leftDailyQuotaValue == null || this.leftDailyQuotaValue.length() == 0){
        		this.leftDailyQuotaValue = " -- ";
        	}
        	
        	if(this.leftRemainQuotaValue == null || this.leftRemainQuotaValue.length() == 0){
        		this.leftRemainQuotaValue = " -- ";
        	}
 
        	String quoteMark_sh = ResManager.getText("ShHkSectorScreen.HkShDailyQuota")
                    .replace("@remainAmount@", this.leftRemainQuotaValue)
                    .replace("@dailyAmount@", this.leftDailyQuotaValue);
        	 
             this.leftQuotaLbl.setText(quoteMark_sh);

         	this.rightDailyQuotaValue = rightTotalValue[0] + rightTotalValue[1];
         	this.rightRemainQuotaValue = rightBalanceValue[0] + rightBalanceValue[1];
         	 
           	if(this.rightDailyQuotaValue == null || this.rightDailyQuotaValue.length() == 0){
        		this.rightDailyQuotaValue = " -- ";
        	}
        	
        	if(this.rightRemainQuotaValue == null || this.rightRemainQuotaValue.length() == 0){
        		this.rightRemainQuotaValue = " -- ";
        	}

         	String quoteMark_sz = ResManager.getText("ShHkSectorScreen.HkSzDailyQuota")
                    .replace("@remainAmount@", this.rightRemainQuotaValue)
                    .replace("@dailyAmount@", this.rightDailyQuotaValue);

             this.rightQuotaLbl.setText(quoteMark_sz);
             
             rightQuotaLbl.setHorizontalAlignment(SwingConstants.LEFT);
        }

    }

    public void updaterowsInTable(final boolean isSnapshot) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                synchronized (dataAccess) {
                    if (isNeedSort && dataAccess.generalSort.isChangedIndex) {
                        int firstRow = dataAccess.getStartIndex() + dataAccess.generalSort.minChangedIndex;
                        int lastRow = dataAccess.getStartIndex() + dataAccess.generalSort.maxChangedIndex;
                        model.fireTableRowsInserted(firstRow, lastRow);
                    } else {
                        Iterator it = rowSet.iterator();
                        for (; it.hasNext();) {
                            Integer rowInArray = (Integer) it.next();
                            if (rowInArray != null) {
                                int rowInTable = rowInArray.intValue() + dataAccess.getStartIndex();
                                model.fireTableRowsUpdated(rowInTable, rowInTable);
                            }
                        }
                    }
                    if (isSnapshot) {
                        model.fireTableDataChanged();
                    }
                    rowSet.clear();
                }
            }
        });
    }

    public void clearData() {

        dailyInfoLabel.setToolTipText("");

        dailyInfoLabel.setIcon(null);

        this.leftDailyQuotaValue = "--    ";
        this.rightDailyQuotaValue = "--    ";
        this.leftRemainQuotaValue = "--    ";
        this.rightRemainQuotaValue = "--    ";
        
        rightBar.clearData();
        leftBar.clearData();

        dataAccess.clearData();
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                if (industryCodeList == null) {
                    industryAndCodeInit();
                }
            }
            switchLabelIndex(isActive);
        }
    }

    private void switchLabelIndex(boolean isActive) {
        if (isActive) {
            subScribleQuota();
            subscribleSortQuote(dataAccess.getOrder(), -1, 0);
        } else {
            dataAccess.setHighlightCode(null);
            unSubscribleRequestedCodeQuote();
            cacheRecordNumber = 50;
            // step2: to unsubscribe the Sort request
            unSubscribleSortQuote(dataAccess.getOrder());
            bar.setValue(0);
            this.clearData();
            model.fireTableDataChanged();
            unSubScribleQuota();
        }
    }

    public void subScribleQuota() {
        screen.getCommandController().subscribeCode(quotaCodes, quotaFieldIds, screen, Sender.COMMAND_ADD_BOTH);
    }

    public void unSubScribleQuota() {
        screen.getCommandController().unSubscribeCode(quotaCodes, quotaFieldIds, screen);
    }

    private void subscribleSortQuote(int order, int seqNoTemp, int startIdx) {
        SortOrder sortOrder = new SortOrder();
        if (order == StockInfoComparator.ORDERBY_NAME && shhkViewType.equals(SH_HK_CONNECT_OVERVIEW)) {
            sortOrder.addOrder(new SortFieldInfo(ResManager.getFieldID("prefixGBName"), getAscStr()));
        }

        sortOrder.addOrder(new SortFieldInfo(sortFieldIds.get(order), getAscStr()));

        if (order == StockInfoComparator.ORDERBY_STOCKCONNECTTYPE && shhkViewType.equals(SH_HK_CONNECT_OVERVIEW)) {
        	sortOrder.addOrder(new SortFieldInfo(ResManager.getFieldID("S_SZ_ProfInvestor"), getAscStr()));
        }

        if (order == StockInfoComparator.ORDERBY_STOCKCONNECTTYPE && shhkViewType.equals(HK_SH_CONNECT_OVERVIEW)){
        	sortOrder.addOrder(new SortFieldInfo(ResManager.getFieldID("S_HK_SZ_StockConnect"), getAscStr()));
        }
        
        seqNo = screen.getCommandController().subscribeCodeSorting(reqId, seqNoTemp, code, sortOrder, filters,
                                                                   startIdx, cacheRecordNumber, screen);
    }

    private void unSubscribleSortQuote(int order) {
        if (seqNo != -1) {
            String fieldId = sortFieldIds.get(order);
            if (order == StockInfoComparator.ORDERBY_NAME && shhkViewType.equals(SH_HK_CONNECT_OVERVIEW)) {
                fieldId = ResManager.getFieldID("prefixGBName");
            }
            screen.getCommandController().unSubscribeCodeSorting(reqId, seqNo, fieldId, screen);
            seqNo = -1;
        }
    }

    private void unSubscribleRequestedCodeQuote() {
        List<String>[] codeList = dataAccess.changeCodeList(new ArrayList());
        if (codeList != null && codeList[0].size() > 0) {
            screen.getCommandController().unSubscribeCode(codeList[0], fieldIds, screen);
        }
    }

    private String getAscStr() {
        if (dataAccess.isAsc())
            return "A";
        else
            return "D";
    }

    public void setAllStockNo(int allStockNo) {
        model.setDataRow(allStockNo);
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
                }
            });
            m_table.getTableHeader().repaint();
        }
    }

    public void setOrder(int order) {
        dataAccess.setOrder(order);
    }

    public void setAsc(boolean isAsc) {
        dataAccess.setAsc(isAsc);
    }

    private synchronized void doMouseClick(int columnIndex) {
        int oldOrder = dataAccess.getOrder();
        int newOrder = -1;
        boolean newAsc = false;
        switch (columnIndex) {
        case 0:
            newAsc = true;
            newOrder = StockInfoComparator.ORDERBY_CODE;
            break;
        case 1:
            newAsc = true;
            newOrder = StockInfoComparator.ORDERBY_NAME;
            break;
        case 2:
            newOrder = StockInfoComparator.ORDERBY_NOMINAL;
            break;
        case 3:
            newOrder = StockInfoComparator.ORDERBY_STOCKCHANGE;
            break;
        case 4:
            newOrder = StockInfoComparator.ORDERBY_STOCKCHANGEPERCENT;
            break;
        case 5:
            return;
        case 6:
            newOrder = StockInfoComparator.ORDERBY_TURNOVER;
            break;
        case 7:
            newOrder = StockInfoComparator.ORDERBY_STOCKCONNECTTYPE;
            break;
        case 8:
            newOrder = StockInfoComparator.ORDERBY_HIGHNOMINAL;
            break;
        case 9:
            newAsc = true;
            newOrder = StockInfoComparator.ORDERBY_LOWNOMINAL;
            break;
        case 10:
            newOrder = StockInfoComparator.ORDERBY_PERATIO;
            break;
        case 11:
            break;
        }
        if (newOrder != -1) {
            if (newOrder == oldOrder) {
                dataAccess.setAsc(!dataAccess.isAsc());
            } else {
                dataAccess.setOrder(newOrder);
                dataAccess.setAsc(newAsc);
            }
            if (seqNo != -1) {
                unSubscribleSortQuote(oldOrder);
                unSubscribleRequestedCodeQuote();
            }

            subscribleSortQuote(dataAccess.getOrder(), -1, 0);
            dataAccess.setStartIndex(0);
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    bar.setValue(0);
                    model.fireTableRowsUpdated(-1, -1);
                    setTableColumnWidth();
                    if (currSelectedLb == sz_hkNLabel) {
                        SectorUtil.getInstance().setTableColumnLength(0, sortTable);
                    } else {
                        SectorUtil.getInstance().setTableColumnLength((int)(118*autoResizeRatio), sortTable);
                    }
                }
            });
        }
    }

    public void setColor() {
        renderer.setColor();
        headRenderer.setColor();
        scrollPane.getViewport().setBackground(ResManager.getColor("BackgroundColour"));
        if (dataAccess.getDataList().size() > 0)
            model.fireTableDataChanged();
        sortTable.getTableHeader().setBackground(ResManager.getColor("BackgroundColour"));

        linkFgColor = ResManager.getColor("LinkWithoutSearchColor");
        Color textColor = ResManager.getColor("TextColor");
        sh_hkNLabel.setForeground(linkFgColor);
        sh_hkSLabel.setForeground(linkFgColor);
        sz_hkNLabel.setForeground(linkFgColor);
        splitLabel.setForeground(textColor);
        splitLabel2.setForeground(textColor);
        topPanel.setBackground(ResManager.getColor("topFiftyHeadBGColor"));
        legendPnl.setBackground(ResManager.getColor("topFiftyHeadBGColor"));
        highLightFgColor = ResManager.getColor("TextColor");
        currSelectedLb.setForeground(highLightFgColor);

        Color connectStkTypeCFgColor = ResManager.getColor("ShHkSectorScreen.connectTypeCFgColor");
        Color connectStkTypeEFgColor = ResManager.getColor("ShHkSectorScreen.connectTypeEFgColor");
        shhkTypeCLegend.setForeground(Color.RED);
        shhkTypeELegend.setForeground(Color.black);
     
        
        shhkTypeCElbl.setForeground(textColor);
        splitLbl1.setForeground(textColor);

        Color barBalanceColor = ResManager.getColor("SectorScreen.QuotaPercentBarBalanceColor");
        Color barBlurColor = ResManager.getColor("SectorScreen.QuotaPercentBarBlurColor");
        Color barTextColor = ResManager.getColor("SectorScreen.QuotaPercentBarTextColor");

        rightBar.setColors(barBalanceColor, barBlurColor, barTextColor);
        leftBar.setColors(barBalanceColor, barBlurColor, barTextColor);
        infoIcon = ResManager.getIcon(StaticConst.ICON_INFO);

        shHkQuotaPanel.setBackground(ResManager.getColor("Top5IndustryBg"));
        leftQuotaLbl.setForeground(textColor);
        profInvestorInfor.setForeground(textColor);

        rightQuotaLbl.setForeground(textColor);

    }

    public void setFont() {
        renderer.setFont();
        headRenderer.setFont();
        Font titleFont = ResManager.getFont("ShHkSectorScreen.SH_HK_OverviewFont",autoResizeRatio);
        sh_hkNLabel.setFont(titleFont);
        sh_hkSLabel.setFont(titleFont);
        sz_hkNLabel.setFont(titleFont);
        splitLabel.setFont(titleFont);
        splitLabel2.setFont(titleFont);
        Font selectedFont = ResManager.getFont("ShHkSectorScreen.SH_HK_OverviewSelectedTypeFont",autoResizeRatio);
        currSelectedLb.setFont(selectedFont);
        Font comboBoxFont = ResManager.getFont("SectorScreen.comboBoxFont",autoResizeRatio);
        industryCombobox.setFont(comboBoxFont);
        Font legendFont = ResManager.getFont("ShHkSectorScreen.LegendStockType",autoResizeRatio);
        shhkTypeCElbl.setFont(legendFont);
        splitLbl1.setFont(legendFont);
        
        Font boxSyboleFont = ResManager.getFont("SectorScreen.boxSybole", autoResizeRatio*1.2);
        shhkTypeCLegend.setFont(boxSyboleFont);
        shhkTypeELegend.setFont(boxSyboleFont);
        

        leftQuotaLbl.setFont(ResManager.getFont("ShHkSectorScreen.Quota",autoResizeRatio));
        profInvestorInfor.setFont(ResManager.getFont("ShHkSectorScreen.QuotaInfor",autoResizeRatio));

        
        rightQuotaLbl.setFont(ResManager.getFont("ShHkSectorScreen.Quota",autoResizeRatio));
        leftBar.setBaseFont(ResManager.getFont("BidAskForceBarFont",autoResizeRatio));
        rightBar.setBaseFont(ResManager.getFont("BidAskForceBarFont",autoResizeRatio));
    }

    public void setText() {
    	layoutLinkPanel();
        model.setText();
        renderer.setText();
        setTableColumnWidth();
       
        if (shhkViewType.equals(SH_HK_CONNECT_OVERVIEW)) {
            if (currSelectedLb == sz_hkNLabel) {
                shhkTypeCElbl.setText(ResManager.getText("ShHkSectorScreen.StockType_SZShare_Comment"));
                shhkTypeCLegend.setText(ResManager.getText("SectorScreen.boxSybole"));
                shhkTypeELegend.setText(ResManager.getText("SectorScreen.boxSybole"));
            } else {
                shhkTypeCElbl.setText(ResManager.getText("ShHkSectorScreen.StockType_AShare_Comment"));
                shhkTypeCLegend.setText(ResManager.getText("SectorScreen.boxSybole"));
                shhkTypeELegend.setText(ResManager.getText("SectorScreen.boxSybole"));
            }

            leftQuotaLbl.setText(ResManager.getText("ShHkSectorScreen.ShAggregateQuotaBalance"));
            profInvestorInfor.setText(ResManager.getText("SingleQuoteScreen.ToolTip_LimitedProfessional"));
        } else {
            shhkTypeCElbl.setText(ResManager.getText("ShHkSectorScreen.StockType_HKStock_Comment"));
            shhkTypeCLegend.setText(ResManager.getText("SectorScreen.boxSybole"));
            shhkTypeELegend.setText(ResManager.getText("SectorScreen.boxSybole"));
            leftQuotaLbl.setText(ResManager.getText("SectorScreen.HKAggregateQuotaBalance"));
            rightQuotaLbl.setText(ResManager.getText("SectorScreen.HKDailyQuotaBalance"));
        }
        
        sortFieldIds.clear();
        sortFieldIds.add(ResManager.getFieldID("code"));
        sortFieldIds.add(ResManager.getFieldID("nominal"));
        sortFieldIds.add(ResManager.getFieldID("change"));
        sortFieldIds.add(ResManager.getFieldID("perChange"));
        sortFieldIds.add(ResManager.getFieldID("turnover"));
        sortFieldIds.add(ResManager.getFieldID("high"));
        sortFieldIds.add(ResManager.getFieldID("low"));
        sortFieldIds.add(ResManager.getFieldID("marketCap"));
        sortFieldIds.add(ResManager.getFieldID("PERatio"));
        if (ResManager.getLanguage() == ResManager.ENG) {
            sortFieldIds.add(StaticConst.FIELDID_NAMEENG);
        } else if (ResManager.getLanguage() == ResManager.SC) {
            sortFieldIds.add(StaticConst.FIELDID_NAMESCHI);
        } else if (ResManager.getLanguage() == ResManager.TC) {
            sortFieldIds.add(StaticConst.FIELDID_NAMETCHI);
        }
        
        sortFieldIds.add(ResManager.getFieldID("stockConnect"));

        sh_hkNLabel.setText(ResManager.getText("ShHkSectorScreen.AShareType_SHStock"));
        sh_hkSLabel.setText(ResManager.getText("ShHkSectorScreen.AShareType_HKStock"));
        sz_hkNLabel.setText(ResManager.getText("ShHkSectorScreen.AShareType_SZStock"));
        sh_hkNLabel.setHorizontalAlignment(SwingConstants.CENTER);
        sz_hkNLabel.setHorizontalAlignment(SwingConstants.CENTER);
        sh_hkSLabel.setHorizontalAlignment(SwingConstants.CENTER);
        splitLabel.setText(ResManager.getText("SectorScreen.split"));
        splitLabel.setHorizontalAlignment(SwingConstants.CENTER);
        splitLabel2.setText(ResManager.getText("SectorScreen.split"));
        splitLabel2.setHorizontalAlignment(SwingConstants.CENTER);
        
        updateBound(shhkViewType);
        setTextForIndustryBox();
        layoutQuotaPanel();
        
        if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
            if (ResManager.getLanguage() == ResManager.ENG) {
                linkPanelLayout.setColumn(1, 70 / width_linkPanel);
                linkPanelLayout.setColumn(3, 70 / width_linkPanel);
                linkPanelLayout.setColumn(5, 93 / width_linkPanel);
            } else {
                linkPanelLayout.setColumn(1, 53 / width_linkPanel);
                linkPanelLayout.setColumn(3, 53 / width_linkPanel);
                linkPanelLayout.setColumn(5, 53 / width_linkPanel);
            }
            
            layoutLinkPanel();
        }
    }

    public void specialChangeView() {
        IQController.getInstance().userPressedMenuitem(
                                                       IQClient.SECTOR_ID,
                                                       IQController.putOption(IQClient.SECTOR_ID,
                                                                              StaticConst.SCREENOPTION_SECTOR_HKSH));
    }

    public void sectorChangeView(IQLabel lb) {
        Integer funcId = null;
        Object target = null;
        funcId = IQClient.SH_ASHARES_SECTORE_ID;
        if (lb == sh_hkNLabel) {
            funcId = IQClient.SH_ASHARES_SECTORE_ID;
            target = StaticConst.SCREENOPTION_SH_SHARE_SECTOR_SHHK;
        } else if (lb == sz_hkNLabel) {
            funcId = IQClient.SH_ASHARES_SECTORE_ID;
            target = StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_SZHK;
        }
        IQController.getInstance().userPressedMenuitem(funcId, IQController.putOption(funcId, target));
    }

    public void setHighlightCode(String highlightCode) {
        if ((dataAccess != null)) {
            dataAccess.setHighlightCode(highlightCode);
        }
    }

    public StockDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(StockDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public SortTableModel getModel() {
        return model;
    }

    public void setModel(SortTableModel model) {
        this.model = model;
    }

    public void changeSelectLabel(int labelIndex) {
        if (labelIndex == 1) {
            if (currSelectedLb != sz_hkNLabel) {
                currSelectedLb = sz_hkNLabel;
                quotaPercentDaily4Left.setTotal(null);
            	quotaPercentDaily4Left.setBalance(null);
            	
                setLabelFont();
                setLabelColor();

                industryAndCodeInit();
                int idx = industryCombobox.getSelectedIndex();
                if (idx != 0) {
                    reqId = dividIndSzShareReqId;
                    code = industryCodeList.get(idx - 1);
                } else {
                    reqId = allIndustryAShareReqId;
                    code = szIndustryShareReqCode;
                }
                shhkTypeCElbl.setText(ResManager.getText("ShHkSectorScreen.StockType_SZShare_Comment"));
                shhkTypeCLegend.setText(ResManager.getText("SectorScreen.boxSybole"));
                shhkTypeELegend.setText(ResManager.getText("SectorScreen.boxSybole"));
            }
        } else {
            if (currSelectedLb != sh_hkNLabel) {
                currSelectedLb = sh_hkNLabel;
                quotaPercentDaily4Left.setTotal(null);
            	quotaPercentDaily4Left.setBalance(null);
                setLabelFont();
                setLabelColor();

                industryAndCodeInit();
                int idx = industryCombobox.getSelectedIndex();
                if (idx != 0) {
                    reqId = dividIndustyryAShareReqId;
                    code = industryCodeList.get(idx - 1);
                } else {
                    reqId = allIndustryAShareReqId;
                    code = allIndustryAShareReqCode;
                }
                shhkTypeCElbl.setText(ResManager.getText("ShHkSectorScreen.StockType_AShare_Comment"));
                shhkTypeCLegend.setText(ResManager.getText("SectorScreen.boxSybole"));
                shhkTypeELegend.setText(ResManager.getText("SectorScreen.boxSybole"));
            }
        }
        this.layoutQuotaPanel();
    }
}
