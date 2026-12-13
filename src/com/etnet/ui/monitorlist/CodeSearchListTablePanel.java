package com.etnet.ui.monitorlist;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.InputMap;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.LineBorder;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.IndexBaseInfo;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.staticdata.StockInfo;
import com.etnet.ui.ResManager;
import com.etnet.ui.ashare.companyInfo.ShHkCompanyInfoScreen;
import com.etnet.ui.ashare.sector.screen.ShHkSectorScreen;
import com.etnet.ui.ashare.singlequote.screen.ShHkQuoteScreen;
import com.etnet.ui.ashare.translog.screen.ShHkTranslogScreen;
import com.etnet.ui.broker.BrokerTransAnalysisScreen;
import com.etnet.ui.chart.IQChartScreen;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.chartquote.ChartQuoteScreen;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.compinfo.CompinfoScreen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.ImagePanel;
import com.etnet.ui.futures.futurespricedepth.FuturesPriceDepthScreen;
import com.etnet.ui.futures.futuresquotation.FuturesQuotationScreen;
import com.etnet.ui.futures.futuresquotation.bean.SingleFutureListInfo;
import com.etnet.ui.futures.futuresquotation.bean.SingleFutureListInfoComparator;
import com.etnet.ui.futures.multQuoteFutures.MultiFutureScreen;
import com.etnet.ui.futures.options.OptionsScreen;
import com.etnet.ui.futures.options.bean.SingleOptionListInfo;
import com.etnet.ui.futures.options.bean.SingleOptionListInfoComparator;
import com.etnet.ui.limitalarm.LimitAlarmComboBoxDecorate;
import com.etnet.ui.miq.dualquote.DQHorizontalQuoteScreen;
import com.etnet.ui.miq.medmultiquote.MedQuarterQuoteScreen;
import com.etnet.ui.miq.medportfolio.defaultscreen.MiqPortfolioScreen;
import com.etnet.ui.miq.medportfolio.dualquote.MiqPortfolioScreen4DQ;
import com.etnet.ui.miq.medsinglequote.MedSingleQuoteScreen;
import com.etnet.ui.miq.transummary.MiqTranSummaryScreen;
import com.etnet.ui.monitorlist.bean.CodeSearchDataAccess;
import com.etnet.ui.monitorlist.bean.WarrantListInfo;
import com.etnet.ui.monitorlist.multi.MonitorListMultiScreen;
import com.etnet.ui.mutiquote.quote.HorizontalQuoteScreen;
import com.etnet.ui.mutiquote.quote.QuarterQuoteScreen;
import com.etnet.ui.mutiquote.quote.VerticalQuoteScreen;
import com.etnet.ui.mutiquote.temp.ChartScreen;
import com.etnet.ui.portfolio.defaultscreen.PortfolioScreen;
import com.etnet.ui.portfolio.multiQuotePortfolio.MultiPortfolioScreen;
import com.etnet.ui.sector.SectorScreen;
import com.etnet.ui.singlequote.SingleQuoteScreen;
import com.etnet.ui.singlequote.bean.SecurityInfo;
import com.etnet.ui.singlequote.bean.SecurityInfoComparator;
import com.etnet.ui.translog.TranslogScreen;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.PinYinSearchHelper.PinYinSearchScreen;

public class CodeSearchListTablePanel extends TabPanel {
    Screen screen;
    CodeSearchJPanel parent;
    // private boolean forFIQ = true;
    int screenType = 0;
    protected boolean isASHarePanel = false;
    private Map<String, StockInfo> HKSecMap = null;
    private Map<String, StockInfo> aShareSecMap = null;
    protected Map<String, StockInfo> allSecMap = null;

    public CodeSearchListTablePanel(Screen screen, CodeSearchJPanel parent) {
        this.screen = screen;
        this.parent = parent;
        createGUI();
        dataInit();
        setText();
        setFont();
        setColor();
    }

    public CodeSearchListTablePanel(int screenType, Screen screen, CodeSearchJPanel parent) {
        this.screenType = screenType;
        this.screen = screen;
        this.parent = parent;
        createGUI();
        dataInit();
        setText();
        setFont();
        setColor();
    }

    public IQTable codeSearchTable = new IQTable(3, 10);
    IQScrollPane scrollPane = new IQScrollPane();

    CodeSearchListTableModel model = new CodeSearchListTableModel();
    public CodeSearchListTableCellRender renderer;
    // CodeSearchListTableHeaderRender headerRenderer = new CodeSearchListTableHeaderRender();
    // SecurityDataAccess dataAccess = new SecurityDataAccess();
    CodeSearchDataAccess codeSearchDataAccess = new CodeSearchDataAccess();
    SecurityInfoComparator comparator = new SecurityInfoComparator(0, true);

    public IQLabel more = new IQLabel(ResManager.getText("CodeSearch.More"));

    // IQLabel ascLabel;
    // IQLabel descLabel;
    // Icon ascIcon = ResManager.getIcon(StaticConst.ICON_CODESEARCH_ASC);
    // Icon descIcon = ResManager.getIcon(StaticConst.ICON_CODESEARCH_DESC);

    private ImagePanel ascBtn = new ImagePanel(ResManager.getIcon(StaticConst.ICON_CODESEARCH_ASC));
    private ImagePanel descBtn = new ImagePanel(ResManager.getIcon(StaticConst.ICON_CODESEARCH_DESC));

    int totalPage = 0;
    int currPage = 0;
    public int highlightRow = 0;

    private static final int UP = 0;
    private static final int DOWN = 1;
    private static final int STOCKTYPE = 0;
    private static final int FUTURETYPE = 1;
    private static final int WARRANTTYPE = 2;
    private static final int OPTIONTYPE = 3;
    private static final int CHARTTYPE = 4;
    private int listType = 0; // 0 is stock, 1 is future, 2 is warrant, 3 is opiton
    List<Object> storageList = new ArrayList<Object>();
    List<SingleFutureListInfo> futureList;
    List<WarrantListInfo> warrantList;
    List<SingleOptionListInfo> optionList;
    List<IndexFutStruct> chartList;

    public Vector srhRstInfoVec;

    protected SecurityInfoComparator comparatorByEnName = new SecurityInfoComparator(6, true);
    protected SecurityInfoComparator comparatorByScOrTcName = new SecurityInfoComparator(5, true);
    private CodeSearchFilterAndHighLight filterAndHighLight;
//    public static JLabel totalPageLabel;
//    public static JLabel curentPageLabel;
//    public static JLabel pageLabel;
//    public  static JLabel symbolLabel;
    
    private IQLabel totalPageLabel;
    private IQLabel curentPageLabel;
    private IQLabel symbolLabel;
    private IQLabel pageLabel;

    double IQScreenRatio = IQController.monitorRatio;
    double chartLayoutRatio= com.etnet.ui.chart.TableLayout.ratio;

    public void createGUI() {

        renderer = new CodeSearchListTableCellRender(screenType, screen);
        filterAndHighLight = new CodeSearchFilterAndHighLight();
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

        // double[][] size = { { 10, 15, 15, TableLayout.FILL , 60 }, { TableLayout.FILL , 20 } };
        if (this.screen instanceof IQChartScreen) {
            double[][] size = { { 3, 0.15, 3, 0.15, com.etnet.ui.chart.TableLayout.FILL, 5 }, { com.etnet.ui.chart.TableLayout.FILL, 1, 0.08, 1 } };
            this.setLayout(new com.etnet.ui.chart.TableLayout(size));
            
        } else if (this.screen instanceof LimitAlarmComboBoxDecorate) {
            double[][] size = { { 3, 0.15, 3, 0.15, UnResizableTableLayout.FILL, 5 }, { UnResizableTableLayout.FILL, 1, 0.08, 1 } };
            this.setLayout(new UnResizableTableLayout(size));
        
        } else if (this.screen instanceof ShHkSectorScreen || this.screen instanceof SectorScreen) {
            double[][] size = { { 3, 0.15, 3, 0.15, UnResizableTableLayout.FILL, 5 },
                    { UnResizableTableLayout.FILL, 1, 0.08, 1 } };
            this.setLayout(new UnResizableTableLayout(size));
//            this.setLayout(new TableLayout(size));
            codeSearchTable.setRowHeight(20);
        } else if (this.screen instanceof PinYinSearchScreen) {
            double[][] size = { { 3, 0.15, 3, 0.15, UnResizableTableLayout.FILL, 5 },
                    { UnResizableTableLayout.FILL, 1, 0.08, 1 } };
            this.setLayout(new UnResizableTableLayout(size));
            
        } else {
            double[][] size = { { 3, 0.15, 3, 0.15, TableLayout.FILL, 5 }, { TableLayout.FILL, 1, 0.08, 1 } };
            this.setLayout(new TableLayout(size));
        }

        this.removeAll();
        
        this.add(scrollPane, "0,0,5,0");
        // this.add(ascLabel, "1,1");
        // this.add(descLabel, "3,1");
        
//        if (this.screen instanceof ShHkSectorScreen || this.screen instanceof SectorScreen||this.screen instanceof LimitAlarmComboBoxDecorate||this.screen instanceof PinYinSearchScreen){
       
//          curentPageLabel = new JLabel("1");
//          totalPageLabel = new JLabel("1");
//          pageLabel = new JLabel();
//          symbolLabel = new JLabel();
//            curentPageLabel = new IQLabel("1");
//            totalPageLabel = new IQLabel("1");
//            pageLabel = new IQLabel();
//            symbolLabel = new IQLabel(); 
            
//        }else{
        	curentPageLabel = new IQLabel("1");
        	totalPageLabel = new IQLabel("1");
        	pageLabel = new IQLabel();
        	symbolLabel = new IQLabel(); 	
//        }
        
//        curentPageLabel = new JLabel("1");
//        totalPageLabel = new JLabel("1");
//        pageLabel = new JLabel();
//        symbolLabel = new JLabel();
        
        pageLabel.setHorizontalAlignment(JLabel.RIGHT);
        symbolLabel.setHorizontalAlignment(JLabel.CENTER);
        curentPageLabel.setHorizontalAlignment(JLabel.RIGHT);
        JPanel showPagePanel = new JPanel();
        showPagePanel.setOpaque(false);
        //showPagePanel.setBorder(new LineBorder(Color.RED, 1));

        if (this.screen instanceof LimitAlarmComboBoxDecorate || this.screen instanceof ShHkSectorScreen || this.screen instanceof SectorScreen||this.screen instanceof PinYinSearchScreen) {
            double[][] size1 = { { UnResizableTableLayout.FILL, 38*IQScreenRatio, 25*IQScreenRatio, 18*IQScreenRatio, 40*IQScreenRatio }, { TableLayout.FILL } };
            showPagePanel.setLayout(new UnResizableTableLayout(size1));
        } else if (this.screen instanceof IQChartScreen) {
//            double[][] size1 = { { com.etnet.ui.chart.TableLayout.FILL, 38*IQScreenRatio*chartLayoutRatio, 25*IQScreenRatio*chartLayoutRatio,
//                                   18*IQScreenRatio*chartLayoutRatio, 40*IQScreenRatio*chartLayoutRatio }, { TableLayout.FILL } };
            double width4Auto = 130 + 38+25+18+40;
            double[][] size1 = { { com.etnet.ui.chart.TableLayout.FILL, 38/width4Auto, 25/width4Auto, 18/width4Auto, 40/width4Auto }, { com.etnet.ui.chart.TableLayout.FILL } };
            showPagePanel.setLayout(new com.etnet.ui.chart.TableLayout(size1));
        } else {
            double width4Auto = 130 + 38+25+18+40;
            double[][] size1 = { { TableLayout.FILL, 60/width4Auto, 25/width4Auto, 18/width4Auto, 40/width4Auto }, { TableLayout.FILL } };
            showPagePanel.setLayout(new TableLayout(size1));
        }
  
        showPagePanel.add(pageLabel, "1,0");
        showPagePanel.add(curentPageLabel, "2,0");
        showPagePanel.add(symbolLabel, "3, 0");
        showPagePanel.add(totalPageLabel, "4,0");
        this.add(ascBtn, "1,2");
        this.add(descBtn, "3,2");
        this.add(showPagePanel, "4,2");
        scrollPane.getViewport().add(codeSearchTable);
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, new JLabel());
        // scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);

        codeSearchTable.setModel(model);
        codeSearchTable.setRowSelectionAllowed(true);
        codeSearchTable.setColumnSelectionAllowed(false);
        // codeSearchTable.setFocusable(false);
        // codeSearchTable.setBaseRowHeight(25);
        int rowHeight = 0;
        switch (screenType) {
        case CodeSearchJPanel.SCREEN_TYPE_MED_HORI:
        case CodeSearchJPanel.SCREEN_TYPE_MED_QUARTER:
            rowHeight = (int)(13*IQScreenRatio);
            break;
        case CodeSearchJPanel.SCREEN_TYPE_FULL:
        case CodeSearchJPanel.SCREEN_TYPE_MED_NORMAL:
            rowHeight = 20;
            break;
        default:
            rowHeight = 20;
        }
        codeSearchTable.setBaseRowHeight(rowHeight);
        codeSearchTable.setDefaultRenderer(Object.class, renderer);
        
        //ashare pinyin row height less bug fix by stephen
        if (this.screen instanceof LimitAlarmComboBoxDecorate) {
            codeSearchTable.setBaseRowHeight((int)(rowHeight*IQController.monitorRatio));
            codeSearchTable.setRowHeight((int)(rowHeight*IQController.monitorRatio));
        }
        if (this.screen instanceof ShHkSectorScreen || this.screen instanceof SectorScreen) {
            codeSearchTable.setBaseRowHeight((int)(rowHeight*IQController.monitorRatio));
            codeSearchTable.setRowHeight((int)(rowHeight*IQController.monitorRatio));
        }
        if (this.screen instanceof PinYinSearchScreen) {
            codeSearchTable.setBaseRowHeight((int)(rowHeight*IQController.monitorRatio));
            codeSearchTable.setRowHeight((int)(rowHeight*IQController.monitorRatio));
        }

        // codeSearchTable.setRowSelectionAllowed(false);
        codeSearchTable.setShowGrid(false);
        codeSearchTable.setIntercellSpacing(new Dimension(0, 0));

        codeSearchTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    JTable sortTable = (JTable) e.getSource();
                    int row = sortTable.getSelectedRow();
                    Point p = new Point(e.getX(), e.getY());
                    int columnIndex = sortTable.columnAtPoint(p);
                    if (columnIndex == 0 || columnIndex == 1 || columnIndex == 2 || row >= 0) {
                        changeSearchCode(row);
                    }
                }
            }
        });

        InputMap inputMap = codeSearchTable.getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "null");
        codeSearchTable.addKeyListener(new java.awt.event.KeyAdapter() {
            JTable sortTable;

            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                case KeyEvent.VK_UP:
                    sortTable = (JTable) e.getSource();
                    highlightRow = renderer.getHighlightRow(UP);
                    if (sortTable.getSelectedRow() == 0) {
                        if (currPage == 0) {
                            requestJTextFieldFocus(screen.getTextField());
                            parent.setVisible(true);
                            if (screen instanceof FuturesQuotationScreen) {
                                ((FuturesQuotationScreen) screen).getTopPanel().setSelectedItem();
                            } else if (screen instanceof OptionsScreen) {
                                ((OptionsScreen) screen).getTopPanel().setSelectedItem();
                            } else if (screen instanceof MultiFutureScreen) {
                                ((MultiFutureScreen) screen).getFuturePanel().getTopPanel().setSelectedItem();
                            } else if (screen instanceof FuturesPriceDepthScreen) { 
                                ((FuturesPriceDepthScreen) screen).getTopPanel().setSelectedItem();
                                // } else {
                                // screen.getTextField().setText("");
                            }
                        }

                        setCurrPage(DOWN);
                        highlightRow = 1; // highlighRow = 1 is first row selected
                    }
                    break;
                case KeyEvent.VK_DOWN:
                    highlightRow = renderer.getHighlightRow(DOWN);

                    if (highlightRow > pageSize) {
                        setCurrPage(UP);
                        highlightRow = renderer.getHighlightRow(UP);
                    }
                    //
                    break;
                // default:
                // requestJTextFieldFocus(screen.getTextField());
                }
            }

            public void keyReleased(KeyEvent e) {
                switch (e.getKeyCode()) {
                case KeyEvent.VK_ENTER:
                    sortTable = (JTable) e.getSource();
                    int row = sortTable.getSelectedRow();
                    changeSearchCode(row);
                    break;
                case KeyEvent.VK_ESCAPE:
                    // code search panel invisible and reset focus to code box
                    // screen.getCdSrchJPanel().setVisible(false);
                    if (screen instanceof MonitorListScreen) {
                        ((MonitorListScreen) screen).getCurrPanel().getHeaderPanel().getTextField().setText("");

                        requestJTextFieldFocus(((MonitorListScreen) screen).getCurrPanel().getHeaderPanel()
                                .getTextField());
                    } else if (screen instanceof QuarterQuoteScreen) {
                        ((QuarterQuoteScreen) screen).getQuarterQuoteHeaderPanel().getTextField().setText("");

                        requestJTextFieldFocus(((QuarterQuoteScreen) screen).getQuarterQuoteHeaderPanel()
                                .getTextField());
                    } else if (screen instanceof SingleQuoteScreen) {
                        ((SingleQuoteScreen) screen).getHeaderPanel().getTextField().setText("");

                        requestJTextFieldFocus(((SingleQuoteScreen) screen).getHeaderPanel().getTextField());
                    } else if (screen instanceof ShHkQuoteScreen) {
                        ((ShHkQuoteScreen) screen).getHeaderPanel().getTextField().setText("");

                        requestJTextFieldFocus(((ShHkQuoteScreen) screen).getHeaderPanel().getTextField());
                    } else if (screen instanceof PortfolioScreen) {

                        requestJTextFieldFocus(((PortfolioScreen) screen).getPortfolioPanel().getTopPanel()
                                .getStockField());
                        ((PortfolioScreen) screen).getPortfolioPanel().getTopPanel().getStockField().setText("");
                    } else if (screen instanceof IQChartScreen) {
                        ((IQChartScreen) screen).getCurrStockInfoPanel().getTextField().setText("");
                        requestJTextFieldFocus(((IQChartScreen) screen).getCurrStockInfoPanel().getTextField());
                    } else if (screen instanceof TranslogScreen) {
                        ((TranslogScreen) screen).getHeaderPanel().getTextField().setText("");
                        requestJTextFieldFocus(((TranslogScreen) screen).getHeaderPanel().getTextField());
                    } else if (screen instanceof HorizontalQuoteScreen) {
                        ((HorizontalQuoteScreen) screen).getHorizontalQuoteHeaderPanel().getTextField().setText("");

                        requestJTextFieldFocus(((HorizontalQuoteScreen) screen).getHorizontalQuoteHeaderPanel()
                                .getTextField());
                    } else if (screen instanceof VerticalQuoteScreen) {
                        ((VerticalQuoteScreen) screen).getQuarterQuoteHeaderPanel().getTextField().setText("");

                        requestJTextFieldFocus(((VerticalQuoteScreen) screen).getQuarterQuoteHeaderPanel()
                                .getTextField());
                    } else if (screen instanceof BrokerTransAnalysisScreen) {
                        ((BrokerTransAnalysisScreen) screen).getTopPanel().getSecuritiesTextField().setText("");

                        requestJTextFieldFocus(((BrokerTransAnalysisScreen) screen).getTopPanel()
                                .getSecuritiesTextField());
                    } else if (screen instanceof MultiPortfolioScreen) {
                        ((MultiPortfolioScreen) screen).getPortfolioPanel().getTopPanel().getStockField().setText("");

                        requestJTextFieldFocus(((MultiPortfolioScreen) screen).getPortfolioPanel().getTopPanel()
                                .getStockField());
                    } else if (screen instanceof ChartScreen) {
                        ((ChartScreen) screen).getTextField().setText("");

                        requestJTextFieldFocus(((ChartScreen) screen).getChartQuoteHeaderPanel().getTextField());
                    } else if (screen instanceof SectorScreen) {
                        ((SectorScreen) screen).getIndustryConstituentsPanel().getStockCodeTextField().setText("");

                        requestJTextFieldFocus(((SectorScreen) screen).getIndustryConstituentsPanel()
                                .getStockCodeTextField());
                    } else if (screen instanceof MonitorListMultiScreen) {
                        ((MonitorListMultiScreen) screen).getContentPanel().getTitlePanel().getTextField().setText("");
                        requestJTextFieldFocus(((MonitorListMultiScreen) screen).getContentPanel().getTitlePanel()
                                .getTextField());
                    } else if (screen instanceof FuturesQuotationScreen) {

                        requestJTextFieldFocus(((FuturesQuotationScreen) screen).getTopPanel().getTextField());
                        ((FuturesQuotationScreen) screen).getTopPanel().setSelectedItem();
                    } else if (screen instanceof OptionsScreen) {
                        requestJTextFieldFocus(((OptionsScreen) screen).getTopPanel().getTextField());
                        ((OptionsScreen) screen).getTopPanel().setSelectedItem();
                    } else if (screen instanceof ChartQuoteScreen) {
                        requestJTextFieldFocus(((ChartQuoteScreen) screen).getHeaderPanel().getTextField());
                        ((ChartQuoteScreen) screen).getHeaderPanel().getTextField().setText("");

                    } else if (screen instanceof MultiFutureScreen) {
                        requestJTextFieldFocus(((MultiFutureScreen) screen).getFuturePanel().getTopPanel()
                                .getTextField());
                        ((MultiFutureScreen) screen).getFuturePanel().getTopPanel().setSelectedItem();
                    } else if (screen instanceof FuturesPriceDepthScreen) {
                        requestJTextFieldFocus(((FuturesPriceDepthScreen) screen).getTopPanel().getTextField());
                        ((FuturesPriceDepthScreen) screen).getTopPanel().setSelectedItem();
                    } else if (screen instanceof MedSingleQuoteScreen) {
                        requestJTextFieldFocus(((MedSingleQuoteScreen) screen).getTopPanel().getTextField());
                        ((MedSingleQuoteScreen) screen).getTopPanel().getTextField().setText("");
                    } else if (screen instanceof MedQuarterQuoteScreen) {
                        ((MedQuarterQuoteScreen) screen).getTopPanel().getTextField().setText("");
                        requestJTextFieldFocus(((MedQuarterQuoteScreen) screen).getTopPanel().getTextField());
                    } else if (screen instanceof MiqTranSummaryScreen) {
                        ((MiqTranSummaryScreen) screen).getTopPanel().getTextField().setText("");
                        requestJTextFieldFocus(((MiqTranSummaryScreen) screen).getTopPanel().getTextField());
                    } else if (screen instanceof DQHorizontalQuoteScreen) {
                        ((DQHorizontalQuoteScreen) screen).getTopPanel().getTextField().setText("");
                        requestJTextFieldFocus(((DQHorizontalQuoteScreen) screen).getTopPanel().getTextField());
                    } else if (screen instanceof MiqPortfolioScreen) {
                        ((MiqPortfolioScreen) screen).getTopPanel().getStockField().setText("");

                        requestJTextFieldFocus(((MiqPortfolioScreen) screen).getTopPanel().getStockField());
                    } else if (screen instanceof MiqPortfolioScreen4DQ) {
                        ((MiqPortfolioScreen4DQ) screen).getTopPanel().getStockField().setText("");
                        requestJTextFieldFocus(((MiqPortfolioScreen4DQ) screen).getTopPanel().getStockField());
                    } else if (screen instanceof LimitAlarmComboBoxDecorate) {
                        ((LimitAlarmComboBoxDecorate) screen).getTextField().setText("");
                        requestJTextFieldFocus(((LimitAlarmComboBoxDecorate) screen).getTextField());
                    } else {
                        if (screen.getTextField() != null) {
                            screen.getTextField().setText("");
                            screen.getTextField().requestFocusInWindow();
                        }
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

        setTableColumnWidth();

        codeSearchTable.setTableHeader(null);
        more.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                IQClient.getInstance().getIqController().userPressedMenuitem(IQClient.SECURITY_LIST_ID);
            }
        });

        comparator.setAsc(true);
        comparator.setOrder(SecurityInfoComparator.ORDERBY_CODE);
        
      // add by Season 
        showPagePanel.addComponentListener (new ComponentAdapter (){
        	@Override
        	public final void componentResized (final ComponentEvent e){
    
        			setFont();	
        	}
  	    });

    }

    private void setTableColumnWidth() {
        switch (screenType) {
        case CodeSearchJPanel.SCREEN_TYPE_FULL:
            //Util.setColumnWidth(codeSearchTable, new int[] { 70, 120, 230 });
            Util.setColumnWidth(codeSearchTable, new int[] { 70, 130, 270 });
            break;
        case CodeSearchJPanel.SCREEN_TYPE_MED_NORMAL:
            Util.setColumnWidth(codeSearchTable, new int[] { 70, 140, 230 });
            break;
        case CodeSearchJPanel.SCREEN_TYPE_MED_HORI:
            Util.setColumnWidth(codeSearchTable, new int[] { 70, 120, 230 });
            break;
        case CodeSearchJPanel.SCREEN_TYPE_MED_QUARTER:
            Util.setColumnWidth(codeSearchTable, new int[] { 50, 90, 110 });
            break;
        default:
            //Util.setColumnWidth(codeSearchTable, new int[] { 70, 160, 230 });
            Util.setColumnWidth(codeSearchTable, new int[] { 70, 170, 250 });
            break;
        }
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    @Override
    public void active() {
        isASHarePanel = false;
        requestJTextFieldFocus(screen.getTextField());
        renderer.setASharePanel(isASHarePanel);
        setHighlightString(parent.getTempFilterStr());
        query(parent.getTempFilterStr(), null, "");
    }

    @Override
    public void inactive() {
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                query();
            } else {
                codeSearchDataAccess.clearData();
            }
        }
    }

    private void update(List<Object> dataList) {
        if (dataList != null) {
            List<Object> displayList = new ArrayList<Object>();

            Vector<Object> displayInfoVec = new Vector<Object>();
            int displayFact = (currPage) * pageSize;
            int count = 0;
            for (int i = displayFact; i < dataList.size(); i++) {
                if (count == pageSize)
                    break;
                displayList.add(dataList.get(i));
                if (srhRstInfoVec.size() != 0) {
                    displayInfoVec.add(srhRstInfoVec.get(i));

                    count++;
                }
            }
            renderer.setASharePanel(isASHarePanel);
            renderer.setDispInfoVec(displayInfoVec);
            codeSearchDataAccess.updateData(displayList);
            model.setDataRow(displayList.size());

            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    model.fireTableDataChanged();
                    model.fireTableRowsUpdated(-1, -1);
                    setTableColumnWidth();
                }
            });

        } else if (dataList.size() == 0) {
            codeSearchDataAccess.clearData();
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
                // query(screen.getTopPanel().getQueryStr(), screen.getTopPanel().getFilterTypeList(), screen
                // .getTopPanel().getIndustryCode());
            }
        });
        t.start();
    }

    private ArrayList<SecurityInfo> initChList_inputCh;
    private ArrayList<SecurityInfo> middleChList_inputCh;
    private ArrayList<SecurityInfo> separateChList_inputCh;
    private ArrayList<SecurityInfo> initChList_inputEn;
    private ArrayList<SecurityInfo> middleChList_inputEn;
    private ArrayList<SecurityInfo> initEnList_inputEn;
    private ArrayList<SecurityInfo> middleEnList_inputEn;
    private int pageSize = 10;

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
        model.setPageSize(pageSize);
    }

    public void query(String filterStr, List<Integer> filterTypeList, String industryCode) {
        if (isASHarePanel) {
            allSecMap = aShareSecMap;
            comparatorByEnName = new SecurityInfoComparator(6, true, false);
            comparatorByScOrTcName = new SecurityInfoComparator(5, true, false);
        } else {
            allSecMap = HKSecMap;
            comparatorByEnName = new SecurityInfoComparator(6, true, true);
            comparatorByScOrTcName = new SecurityInfoComparator(5, true, true);
        }

        filterStr = filterStr.trim();
        totalPageLabel.setText("1");
        curentPageLabel.setText("1");
        currPage = 0; // reset currPage of code search dialog
        renderer.setInitSet(true);

        List<Object> sortResultList = new ArrayList<Object>();

        boolean isNeedFilterIndustry = filterTypeList == null ? false : filterTypeList
                .contains(DataLoadScreen.SEC_TYPE_STOCK);

        // Map<String, StockInfo> allSecMap = StaticDataController.getStockInfoMap();
        Iterator<String> codes = allSecMap.keySet().iterator();

        srhRstInfoVec = new Vector();
        List<Object> objFirstList = new ArrayList<Object>();
        List<Object> objFirstList_init = new ArrayList<Object>();
        List<Object> objFirstList_middle = new ArrayList<Object>();

        List<Object> objInitChiList_inputCh = new ArrayList<Object>();
        List<Object> objMiddleChiList_inputCh = new ArrayList<Object>();
        List<Object> objInitEnList_inputEn = new ArrayList<Object>();
        List<Object> objMiddleEnList_inputEn = new ArrayList<Object>();

        List<Object> objList_afterFilter = new ArrayList<Object>();
        if (listType == FUTURETYPE) {
            List<SingleFutureListInfo> tempInitEnList_inputEn = new ArrayList<SingleFutureListInfo>();
            List<SingleFutureListInfo> tempMiddleEnList_inputEn = new ArrayList<SingleFutureListInfo>();
            // SingleFutureListInfoComparator fComparator4 = new SingleFutureListInfoComparator(4, true);
            // Collections.sort(futureList, fComparator4);
            for (int i = 0; i < futureList.size(); i++) {
                if (filterAndHighLight.fitFilterStr(futureList.get(i), filterStr)) {
                    SingleFutureListInfo flInfo = (SingleFutureListInfo) futureList.get(i);
                    String TcName = "";
                    String ScName = "";
                    String enName = "";
                    if (CodeSearchFilterAndHighLight.isStockNamewithSymbol(filterStr)) {
                        TcName = flInfo.getNoSpecialSymbolChiName();
                        ScName = flInfo.getNoSepecialSymbolChiScName();
                        enName = flInfo.getNoSpecialSymbolEngName().toUpperCase();
                    } else {
                        TcName = flInfo.getNoAllSymbolChiName();
                        ScName = flInfo.getNoAllSymbolChiScName();
                        enName = flInfo.getNoAllSymbolEngName().toUpperCase();
                    }

                    if ((TcName.indexOf(filterStr) != -1) || (ScName.indexOf(filterStr) != -1)) {
                        if (TcName.indexOf(filterStr) == 0 || ScName.indexOf(filterStr) == 0) {
                            if (!com.etnet.ui.formatter.Util.isNumeric(flInfo.getStockCode())) {
                                objFirstList_init.add(flInfo);
                            } else {
                                objInitChiList_inputCh.add(flInfo);
                            }
                        } else {
                            if (!com.etnet.ui.formatter.Util.isNumeric(flInfo.getStockCode())) {
                                objFirstList_middle.add(flInfo);
                            } else {
                                objMiddleChiList_inputCh.add(flInfo);
                            }
                        }
                    } else if ((enName != null) && (enName.indexOf(filterStr) == 0)
                            && (enName.indexOf(filterStr) != -1)) {
                        if (!com.etnet.ui.formatter.Util.isNumeric(flInfo.getStockCode())) {
                            objFirstList_init.add(flInfo);
                        } else {
                            tempInitEnList_inputEn.add(flInfo);
                        }
                    } else if (enName != null) {
                        if (!com.etnet.ui.formatter.Util.isNumeric(flInfo.getStockCode())) {
                            objFirstList_middle.add(flInfo);
                        } else {
                            tempMiddleEnList_inputEn.add(flInfo);
                        }
                    }
                }
            }
            if (objMiddleChiList_inputCh.size() == 0 && objInitChiList_inputCh.size() == 0) {
                SingleFutureListInfoComparator fComparator1 = new SingleFutureListInfoComparator(1, true);
                Collections.sort(tempInitEnList_inputEn, fComparator1);
                Collections.sort(tempMiddleEnList_inputEn, fComparator1);
                objInitEnList_inputEn.addAll(tempInitEnList_inputEn);
                objMiddleEnList_inputEn.addAll(tempMiddleEnList_inputEn);
            }
        } else if (listType == WARRANTTYPE) {
            for (int i = 0; i < warrantList.size(); i++) {
                if (filterAndHighLight.fitFilterStr(warrantList.get(i), filterStr)) {
                    WarrantListInfo wlInfo = (WarrantListInfo) warrantList.get(i);
                    String TcName = "";
                    String ScName = "";
                    String enName = "";
                    if (CodeSearchFilterAndHighLight.isStockNamewithSymbol(filterStr)) {
                        TcName = wlInfo.getNoSpecialSymbolChiName();
                        ScName = wlInfo.getNoSepecialSymbolChiScName();
                        enName = wlInfo.getNoSpecialSymbolEngName().toUpperCase();
                    } else {
                        TcName = wlInfo.getNoAllSymbolChiName();
                        ScName = wlInfo.getNoAllSymbolChiSCName();
                        enName = wlInfo.getNoAllSymbolEngName().toUpperCase();
                    }
                    if ((wlInfo.getSecChiName() != null && TcName.indexOf(filterStr) == 0)
                            || (wlInfo.getSecChiSCName() != null && ScName.indexOf(filterStr) == 0)) {
                        objFirstList_init.add(wlInfo);
                    } else if (wlInfo.getSecEngName() != null && enName.indexOf(filterStr) == 0) {
                        objFirstList_init.add(wlInfo);
                    } else if (wlInfo.getSecChiName() != null && wlInfo.getSecEngName() != null) {
                        objFirstList_middle.add(wlInfo);
                    }
                }
            }
        } else if (listType == OPTIONTYPE) {
            List<SingleOptionListInfo> tempInitEnList_inputEn = new ArrayList<SingleOptionListInfo>();
            List<SingleOptionListInfo> tempMiddleEnList_inputEn = new ArrayList<SingleOptionListInfo>();
            for (int i = 0; i < optionList.size(); i++) {
                if (filterAndHighLight.fitFilterStr(optionList.get(i), filterStr)) {
                    SingleOptionListInfo olInfo = (SingleOptionListInfo) optionList.get(i);
                    String TcName = "";
                    String ScName = "";
                    String enName = "";
                    if (CodeSearchFilterAndHighLight.isStockNamewithSymbol(filterStr)) {
                        TcName = olInfo.getNoSpecialSymbolChiName();
                        ;
                        ScName = olInfo.getNoSepecialSymbolChiScName();
                        enName = olInfo.getNoSpecialSymbolEngName();
                    } else {
                        TcName = olInfo.getNoAllSymbolChiName();
                        ScName = olInfo.getNoAllSymbolChiScName();
                        enName = olInfo.getNoAllSymbolEngName().toUpperCase();
                    }
                    if ((TcName.indexOf(filterStr) != -1) || (ScName.indexOf(filterStr) != -1)) {
                        if (TcName.indexOf(filterStr) == 0 || ScName.indexOf(filterStr) == 0) {
                            objInitChiList_inputCh.add(olInfo);
                        } else {
                            objMiddleChiList_inputCh.add(olInfo);
                        }
                    } else if ((enName != null) && (enName.indexOf(filterStr) == 0)
                            && (enName.indexOf(filterStr) != -1)) {
                        if (olInfo.getSecEngName().contains("Index")) {
                            objFirstList_init.add(olInfo);
                        } else {
                            tempInitEnList_inputEn.add(olInfo);
                        }
                    } else if (enName != null) {
                        if (olInfo.getSecEngName().contains("Index")) {
                            objFirstList_middle.add(olInfo);
                        } else {
                            tempMiddleEnList_inputEn.add(olInfo);
                        }

                    }
                }
            }

            if (objMiddleChiList_inputCh.size() == 0 && objInitChiList_inputCh.size() == 0) {
                SingleOptionListInfoComparator OComparator1 = new SingleOptionListInfoComparator(1, true);// By EnName
                // NoSpace
                Collections.sort(tempInitEnList_inputEn, OComparator1);
                Collections.sort(tempMiddleEnList_inputEn, OComparator1);
                objInitEnList_inputEn.addAll(tempInitEnList_inputEn);
                objMiddleEnList_inputEn.addAll(tempMiddleEnList_inputEn);
            }
        } else if (listType == CHARTTYPE) {
            for (int i = 0; i < chartList.size(); i++) {
                if (filterAndHighLight.fitFilterStr(chartList.get(i), filterStr)) {
                    IndexFutStruct flInfo = (IndexFutStruct) chartList.get(i);
                    String TcName = "";
                    String ScName = "";
                    String enName = "";
                    if (CodeSearchFilterAndHighLight.isStockNamewithSymbol(filterStr)) {
                        TcName = flInfo.getNoSepecialSymbolTcName();
                        ScName = flInfo.getNoSpecialSymbolChiName();
                        enName = flInfo.getNoSpecialSymbolEngName();
                    } else {
                        TcName = flInfo.getNoAllTcSymbolName();
                        ScName = flInfo.getNoAllChiSymbolName();
                        enName = flInfo.getNoAllSymbolEngName().toUpperCase();
                    }
                    if ((flInfo.gettcName() != null && TcName.indexOf(filterStr) == 0)
                            || (flInfo.getchiName() != null && ScName.indexOf(filterStr) == 0)) {
                        objFirstList_init.add(flInfo);
                    } else if (flInfo.getengName() != null && enName.indexOf(filterStr) == 0) {
                        objFirstList_init.add(flInfo);
                    } else if (flInfo.gettcName() != null && flInfo.getengName() != null) {
                        objFirstList_middle.add(flInfo);
                    }
                }
            }
        }
        objFirstList.addAll(objFirstList_init);
        objFirstList.addAll(objFirstList_middle);

        objList_afterFilter.addAll(objFirstList);
        objList_afterFilter.addAll(objInitChiList_inputCh);
        objList_afterFilter.addAll(objInitEnList_inputEn);
        objList_afterFilter.addAll(objMiddleChiList_inputCh);
        objList_afterFilter.addAll(objMiddleEnList_inputEn);

        List<SecurityInfo> stockList_afterFilter = new ArrayList<SecurityInfo>();
        if (listType == STOCKTYPE || listType == WARRANTTYPE || listType == CHARTTYPE) {
            initChList_inputCh = new ArrayList<SecurityInfo>();
            middleChList_inputCh = new ArrayList<SecurityInfo>();
            separateChList_inputCh = new ArrayList<SecurityInfo>();
            initChList_inputEn = new ArrayList<SecurityInfo>();
            middleChList_inputEn = new ArrayList<SecurityInfo>();
            initEnList_inputEn = new ArrayList<SecurityInfo>();
            middleEnList_inputEn = new ArrayList<SecurityInfo>();

            while (codes.hasNext()) {
                String code = codes.next();
                StockInfo stockInfo = allSecMap.get(code);
                if (!isASHarePanel) {
                    try {
                        Double.parseDouble(code);
                    } catch (NumberFormatException e) {
                        continue;
                    }
                }
                if (filterAndHighLight.stockFitFilterStr(code, stockInfo, filterStr)
                        && fitFilterSecType(stockInfo, filterTypeList)) {
                    clearStockHighLighPostion(stockInfo);
                    if (isNeedFilterIndustry) {
                        if (fitFilterIndustryCode(stockInfo, industryCode)) {
                            stockClassifyByInitAndMiddlePostion(code, stockInfo, filterStr);
                        }
                    } else {
                        stockClassifyByInitAndMiddlePostion(code, stockInfo, filterStr);
                    }
                }
            }
            if (initChList_inputCh.size() > 0 || middleChList_inputCh.size() > 0 || separateChList_inputCh.size() > 0) {
                Collections.sort(initChList_inputCh, comparatorByScOrTcName);
                stockList_afterFilter.addAll(initChList_inputCh);
                Collections.sort(middleChList_inputCh, comparatorByScOrTcName);
                stockList_afterFilter.addAll(middleChList_inputCh);
                Collections.sort(separateChList_inputCh, comparatorByScOrTcName);
                stockList_afterFilter.addAll(separateChList_inputCh);
            } else {
                if ((ResManager.getLanguage() == ResManager.ENG)
                        || (ResManager.getLanguage() == ResManager.TC && !isASHarePanel)) {
                    Collections.sort(initEnList_inputEn, comparatorByEnName);
                    stockList_afterFilter.addAll(initEnList_inputEn);

                    Collections.sort(initChList_inputEn, comparatorByScOrTcName);
                    stockList_afterFilter.addAll(initChList_inputEn);

                    Collections.sort(middleEnList_inputEn, comparatorByEnName);
                    stockList_afterFilter.addAll(middleEnList_inputEn);

                    Collections.sort(middleChList_inputEn, comparatorByScOrTcName);
                    stockList_afterFilter.addAll(middleChList_inputEn);
                } else if (ResManager.getLanguage() == ResManager.SC
                        || (ResManager.getLanguage() == ResManager.TC && isASHarePanel)) {
                    Collections.sort(initChList_inputEn, comparatorByScOrTcName);
                    stockList_afterFilter.addAll(initChList_inputEn);

                    Collections.sort(initEnList_inputEn, comparatorByEnName);
                    stockList_afterFilter.addAll(initEnList_inputEn);

                    Collections.sort(middleChList_inputEn, comparatorByScOrTcName);
                    stockList_afterFilter.addAll(middleChList_inputEn);

                    Collections.sort(middleEnList_inputEn, comparatorByEnName);
                    stockList_afterFilter.addAll(middleEnList_inputEn);

                }
            }
        }

        totalPage = (objList_afterFilter.size() + stockList_afterFilter.size()) % pageSize == 0 ? (int) ((objList_afterFilter
                .size() + stockList_afterFilter.size()) / pageSize)
                : (int) ((objList_afterFilter.size() + stockList_afterFilter.size()) / pageSize) + 1;
        if (totalPage == 0) {
            totalPageLabel.setText("1");
        } else {
            totalPageLabel.setText(String.valueOf(totalPage));
        }
        if (listType == STOCKTYPE || listType == FUTURETYPE || listType == WARRANTTYPE || listType == OPTIONTYPE
                || listType == CHARTTYPE) {
            List<Object> resultList2 = new ArrayList<Object>();
            resultList2.addAll(objList_afterFilter);
            resultList2.addAll(stockList_afterFilter);
            storageList = resultList2;
            sortResultList = resultList2;
            srhRstInfoVec.clear();
            srhRstInfoVec.addAll(resultList2);
        } else {
            storageList = sortResultList;
        }
        update(sortResultList);
        if (srhRstInfoVec.size() != 0) {
            parent.setVisible(true);
        }
    }

    private boolean fitFilterSecType(StockInfo stockInfo, List<Integer> filterTypeList) {
        if (filterTypeList == null) {
            return true;
        }
        if (filterTypeList.size() == 0) {
            return false;
        }
        return filterTypeList.contains(stockInfo.getType());
    }

    private boolean fitFilterIndustryCode(StockInfo stockInfo, String filterIndustryCode) {
        if (!isStockType(stockInfo.getType())) {
            return true;
        }
        if (filterIndustryCode == null || filterIndustryCode.equals("")) {
            return true;
        }
        return filterIndustryCode.equals(stockInfo.getIndustryCode());
    }

    public void dataInit() {
        // HKSecMap = StaticDataController.getStockInfoMap();
        HKSecMap = StaticDataController.getStockInfoMap_PY_Search();
        // STOCK_INFO_MAP_HK_PY_Search
        aShareSecMap = StaticDataController.getAShareStockInfoMap();
        //allSecMap = StaticDataController.getStockInfoMap();
        allSecMap = HKSecMap;
        model.setDataAccess(codeSearchDataAccess);
        // headerRenderer.setDataAccess(dataAccess);
        renderer.setDataAccess(codeSearchDataAccess);
    }

    private SecurityInfo getSecurityInfo(String code, StockInfo stockInfo) {
        SecurityInfo result = new SecurityInfo();
        result.setCode(code);
        result.setIndustryCode(stockInfo.getIndustryCode());
        return result;
    }

    public SecurityInfo getSecurityInfo() {
        SecurityInfo secInfo = null;
        if (parent == null || !parent.isVisible()) {
            return null;
        }
        int row = highlightRow == 0 ? 0 : highlightRow - 1;
        if (codeSearchDataAccess.getData(row) instanceof SecurityInfo) {
            secInfo = (SecurityInfo) codeSearchDataAccess.getData(row);
        }
        return secInfo;
    }

    private boolean isStockType(int type) {
        return false;
        // return screen.getTopPanel().isStockType(type);
    }

    public static void main(String[] args) {
        // Util.testPanel(new CodeSearchListTablePanel(null, ), 890, 555);
    }

    public IQTable getCodeSearchTable() {
        return codeSearchTable;
    }

    public int getRowSelected() {
        return codeSearchTable.getSelectedRow();
    }

    public boolean getTableInfocus() {
        return renderer.infocus;
    }

    public void setColor() {
    	
        Color bgColor = null;
        Color tabText = null;
        Color BackgroundColor = null;
        Color codeSearchTextColor = null;
        Color textColor;
        if (screen instanceof CompinfoScreen) {
            bgColor = ResManager.getColor("CodeSearch.ButtonBarBGColor", ResManager.STANDARD_COLOR_STYLE);
            tabText = ResManager.getColor("UnselectedTabsText", ResManager.STANDARD_COLOR_STYLE);
            BackgroundColor = ResManager.getColor("BackgroundColour", ResManager.STANDARD_COLOR_STYLE);
            codeSearchTextColor = ResManager.getColor("codeSearch.TextColor", ResManager.STANDARD_COLOR_STYLE);
            textColor = ResManager.getColor("SecurityListTextColor", ResManager.STANDARD_COLOR_STYLE);
        } else {
            bgColor = ResManager.getColor("CodeSearch.ButtonBarBGColor");
            tabText = ResManager.getColor("UnselectedTabsText");
            BackgroundColor = ResManager.getColor("BackgroundColour");
            codeSearchTextColor = ResManager.getColor("codeSearch.TextColor");
            textColor = ResManager.getColor("SecurityListTextColor");
        }

        
        
        pageLabel.setForeground(textColor);
        curentPageLabel.setForeground(textColor);
        symbolLabel.setForeground(textColor);
        totalPageLabel.setForeground(textColor);
        renderer.setColor();
        scrollPane.getViewport().setBackground(BackgroundColor);
        scrollPane.setBorder(BorderFactory.createLineBorder(BackgroundColor));
        // headerRenderer.setColor();
        more.setForeground(codeSearchTextColor);
        this.setBackground(bgColor);
        this.setForeground(tabText);
        
        
    }
    //double ratio =1.0;
    public void setFont() {
    	//this.setVisible(false);
    	
    	// System.err.println("This=" + this);
    	   
    	   if (this.screen instanceof ShHkSectorScreen || this.screen instanceof SectorScreen||this.screen instanceof LimitAlarmComboBoxDecorate||this.screen instanceof PinYinSearchScreen){
    		   totalPageLabel.setFont(ResManager.getFont("PinYinSearch.PageNumber",IQScreenRatio));
    	       curentPageLabel.setFont(ResManager.getFont("PinYinSearch.PageNumber",IQScreenRatio));
    	       pageLabel.setFont(ResManager.getFont("PinYinSearch.PageText",IQScreenRatio));
    	       symbolLabel.setFont(ResManager.getFont("PinYinSearch.PageSymbol",IQScreenRatio));

      
    	   }else{
    		   totalPageLabel.setFont(ResManager.getFont("PinYinSearch.PageNumber"));
    		   curentPageLabel.setFont(ResManager.getFont("PinYinSearch.PageNumber"));
    		   pageLabel.setFont(ResManager.getFont("PinYinSearch.PageText"));
    		   symbolLabel.setFont(ResManager.getFont("PinYinSearch.PageSymbol"));    		   
    	   }

//        totalPageLabel1.setFont(ResManager.getFont("PinYinSearch.PageNumber",autoResizeRatio));
//        curentPageLabel1.setFont(ResManager.getFont("PinYinSearch.PageNumber",autoResizeRatio));
//        pageLabel1.setFont(ResManager.getFont("PinYinSearch.PageText",autoResizeRatio));
//        symbolLabel1.setFont(ResManager.getFont("PinYinSearch.PageSymbol",autoResizeRatio));
        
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
            System.out.println(" CodeSearchListTable setTableInfocus exception " + e);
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
            renderer.setHighLightString(str, codeSearchTable);
        } catch (Exception e) {
            System.out.println(" CodeSearchListTable setHighlightString exception " + e);
        }
    }

    public void setScreen(Screen screen) {
        this.screen = screen;
    }

    public void setFutureList(List list) {
        this.futureList = list;
    }

    public void setWarrantList(List list) {
        this.warrantList = list;
    }

    public void setOptionList(List list) {
        this.optionList = list;
    }

    public void setChartList(List list) {
        this.chartList = list;
    }

    public void setListType(int type) {
        this.listType = type;
    }

    public void changeDefaultCode() {
        if (parent == null || !parent.isVisible()) {
            return;
        }
        SecurityInfo secInfo = null;
        SingleFutureListInfo futureInfo = null;
        WarrantListInfo warrantInfo = null;
        SingleOptionListInfo optionInfo = null;
        IndexFutStruct chartInfo = null;

        int row = highlightRow == 0 ? 0 : highlightRow - 1;
        if (codeSearchDataAccess.getData(row) instanceof SecurityInfo) {
            secInfo = (SecurityInfo) codeSearchDataAccess.getData(row);
        } else if (codeSearchDataAccess.getData(row) instanceof IndexBaseInfo) {
        } else if (codeSearchDataAccess.getData(row) instanceof SingleFutureListInfo) {
            futureInfo = (SingleFutureListInfo) codeSearchDataAccess.getData(row);
        } else if (codeSearchDataAccess.getData(row) instanceof WarrantListInfo) {
            warrantInfo = (WarrantListInfo) codeSearchDataAccess.getData(row);
        } else if (codeSearchDataAccess.getData(row) instanceof SingleOptionListInfo) {
            optionInfo = (SingleOptionListInfo) codeSearchDataAccess.getData(row);
        } else if (codeSearchDataAccess.getData(row) instanceof IndexFutStruct) {
            chartInfo = (IndexFutStruct) codeSearchDataAccess.getData(row);
        }

        if (codeSearchDataAccess.getDataList().size() == 0)
            return;

        if (screen instanceof MonitorListScreen) {
            String code = "";
            if (secInfo != null) {
                code = secInfo.getCode();
            } else if (warrantInfo != null) {
                code = warrantInfo.getCode();
            }
            ((MonitorListScreen) screen).getCurrPanel().getHeaderPanel().changeSecCode(code);
            ((MonitorListScreen) screen).getCurrPanel().getHeaderPanel().setCodeSearchVisible(false);
            ((MonitorListScreen) screen).getCurrPanel().getHeaderPanel().getTextField().setText("");
            ((MonitorListScreen) screen).getCurrPanel().getHeaderPanel().getTextField().requestFocus();
        } else if (screen instanceof QuarterQuoteScreen) {
            if (secInfo != null)
                ((QuarterQuoteScreen) screen).changeSecCode(secInfo.getCode());
            ((QuarterQuoteScreen) screen).getQuarterQuoteHeaderPanel().getTextField().setText("");
            ((QuarterQuoteScreen) screen).getQuarterQuoteHeaderPanel().setCodeSearchVisible(false);
            ((QuarterQuoteScreen) screen).getQuarterQuoteHeaderPanel().getTextField().requestFocus();
        } else if (screen instanceof SingleQuoteScreen) {
            if (secInfo != null) {
                if (StaticDataController.isAShareCode(secInfo.getCode())) {
                    IQClient.getInstance().getIqController()
                            .userPressedMenuitem(IQClient.SH_ASHARES_QUOTE_ID,
                                                 IQController.putCode(IQClient.SINGLE_QUOTE_ID, secInfo.getCode()));
                } else {
                    IQClient.getInstance().getIqController()
                            .userPressedMenuitem(IQClient.SINGLE_QUOTE_ID,
                                                 IQController.putCode(IQClient.SINGLE_QUOTE_ID, secInfo.getCode()));
                }

            }
            ((SingleQuoteScreen) screen).getHeaderPanel().getTextField().setText("");
        } else if (screen instanceof ShHkQuoteScreen) {
            if (secInfo != null) {
                if (StaticDataController.isAShareCode(secInfo.getCode())) {
                    IQClient.getInstance().getIqController()
                            .userPressedMenuitem(IQClient.SH_ASHARES_QUOTE_ID,
                                                 IQController.putCode(IQClient.SINGLE_QUOTE_ID, secInfo.getCode()));
                } else {
                    IQClient.getInstance().getIqController()
                            .userPressedMenuitem(IQClient.SINGLE_QUOTE_ID,
                                                 IQController.putCode(IQClient.SINGLE_QUOTE_ID, secInfo.getCode()));
                }
            }
            ((ShHkQuoteScreen) screen).getHeaderPanel().getTextField().setText("");
        } else if (screen instanceof PortfolioScreen) {
            // if (secInfo != null) {
            // IQClient.getInstance().getIqController()
            // .userPressedMenuitem(IQClient.SINGLE_QUOTE_ID,
            // IQController.putCode(IQClient.SINGLE_QUOTE_ID, secInfo.getCode()));
            // }
            if (secInfo != null)
                ((PortfolioScreen) screen).getPortfolioPanel().getTopPanel().addStock(secInfo.getCode());
            ((PortfolioScreen) screen).getPortfolioPanel().getTopPanel().getStockField().setText("");
            ((PortfolioScreen) screen).getPortfolioPanel().getTopPanel().setCodeSearchVisible(false);
            ((PortfolioScreen) screen).getPortfolioPanel().getTopPanel().getStockField().requestFocus();

        } else if (screen instanceof IQChartScreen) {
            String code = "";
            if (secInfo != null) {
                code = secInfo.getCode();
            } else if (chartInfo != null) {
                code = chartInfo.getHSCode();
            }
            if (secInfo != null)
                ((IQChartScreen) screen).getCurrStockInfoPanel().changeSecCode(Util.getDisCode(code));
            else if (chartInfo != null)
                ((IQChartScreen) screen).getCurrStockInfoPanel().changeSelectedSecCode(chartInfo);
            ((IQChartScreen) screen).getCurrStockInfoPanel().getTextField().setText("");
            ((IQChartScreen) screen).getCurrStockInfoPanel().setCodeSearchVisible(false);
            ((IQChartScreen) screen).getCurrStockInfoPanel().getTextField().requestFocus();
        } else if (screen instanceof TranslogScreen) {
            if (secInfo != null)
                ((TranslogScreen) screen).changeCode(secInfo.getCode());
            ((TranslogScreen) screen).getHeaderPanel().getTextField().setText("");
            ((TranslogScreen) screen).getHeaderPanel().setCodeSearchVisible(false);
            ((TranslogScreen) screen).getHeaderPanel().getTextField().requestFocus();
        } else if (screen instanceof ShHkTranslogScreen) {
            if (secInfo != null)
                ((ShHkTranslogScreen) screen).changeCode(secInfo.getCode());
            ((ShHkTranslogScreen) screen).getHeaderPanel().getTextField().setText("");
            ((ShHkTranslogScreen) screen).getHeaderPanel().setCodeSearchVisible(false);
            ((ShHkTranslogScreen) screen).getHeaderPanel().getTextField().requestFocus();
        } else if (screen instanceof HorizontalQuoteScreen) {
            if (secInfo != null)
                ((HorizontalQuoteScreen) screen).changeSecCode(secInfo.getCode());
            ((HorizontalQuoteScreen) screen).getHorizontalQuoteHeaderPanel().getTextField().setText("");
            ((HorizontalQuoteScreen) screen).getHorizontalQuoteHeaderPanel().setCodeSearchVisible(false);
            ((HorizontalQuoteScreen) screen).getHorizontalQuoteHeaderPanel().getTextField().requestFocus();
        } else if (screen instanceof VerticalQuoteScreen) {
            if (secInfo != null)
                ((VerticalQuoteScreen) screen).changeSecCode(secInfo.getCode());
            ((VerticalQuoteScreen) screen).getQuarterQuoteHeaderPanel().getTextField().setText("");
            ((VerticalQuoteScreen) screen).getQuarterQuoteHeaderPanel().setCodeSearchVisible(false);
            ((VerticalQuoteScreen) screen).getQuarterQuoteHeaderPanel().getTextField().requestFocus();
        } else if (screen instanceof BrokerTransAnalysisScreen) {
            if (secInfo != null)
                ((BrokerTransAnalysisScreen) screen).getTopPanel().changeSecCode(secInfo.getCode());
            ((BrokerTransAnalysisScreen) screen).getTopPanel().getSecuritiesTextField().setText("");
            ((BrokerTransAnalysisScreen) screen).getTopPanel().setCodeSearchVisible(false);
            ((BrokerTransAnalysisScreen) screen).getTopPanel().getSecuritiesTextField().requestFocus();
        } else if (screen instanceof MultiPortfolioScreen) {
            if (secInfo != null)
                ((MultiPortfolioScreen) screen).getPortfolioPanel().getTopPanel().addStock(secInfo.getCode());
            ((MultiPortfolioScreen) screen).getPortfolioPanel().getTopPanel().getStockField().setText("");
            ((MultiPortfolioScreen) screen).getPortfolioPanel().getTopPanel().setCodeSearchVisible(false);
            ((MultiPortfolioScreen) screen).getPortfolioPanel().getTopPanel().getStockField().requestFocus();
        } else if (screen instanceof ChartScreen) {
            if (secInfo != null)
                ((ChartScreen) screen).changeSecCode(secInfo.getCode());
            ((ChartScreen) screen).getTextField().setText("");
            ((ChartScreen) screen).getChartQuoteHeaderPanel().setCodeSearchVisible(false);
            ((ChartScreen) screen).getTextField().requestFocus();
        } else if (screen instanceof SectorScreen) {
            if (secInfo != null)
                ((SectorScreen) screen).getIndustryConstituentsPanel().changeStockCode(secInfo.getCode());
            ((SectorScreen) screen).getIndustryConstituentsPanel().getStockCodeTextField().setText("");
            ((SectorScreen) screen).getIndustryConstituentsPanel().setCodeSearchVisible(false);
            ((SectorScreen) screen).getIndustryConstituentsPanel().getStockCodeTextField().requestFocus();
            // } else if (screen instanceof CompinfoScreen) {
            // if (secInfo != null)
            // ((CompinfoScreen) screen).changeSecurityCode4CodeSearchPanel(secInfo.getCode());
            // ((CompinfoScreen) screen).getTextField().setText("");
            // ((CompinfoScreen) screen).setCodeSearchVisible(false);
            // ((CompinfoScreen) screen).getTextField().requestFocus();
        } else if (screen instanceof ShHkSectorScreen) {
            if (secInfo != null)
                ((ShHkSectorScreen) screen).getIndustryConstituentsPanel().changeStockCode(secInfo.getCode());
            ((ShHkSectorScreen) screen).getIndustryConstituentsPanel().getStockCodeTextField().setText("");
            ((ShHkSectorScreen) screen).getIndustryConstituentsPanel().setCodeSearchVisible(false);
            ((ShHkSectorScreen) screen).getIndustryConstituentsPanel().getStockCodeTextField().requestFocus();
        } else if (screen instanceof MonitorListMultiScreen) {
            String code = "";
            String underlycode = "";
            if (secInfo != null) {
                code = secInfo.getCode();
            } else if (warrantInfo != null) {
                code = warrantInfo.getCode();
            }

            underlycode = ((MonitorListMultiScreen) screen).getContentPanel().getTitlePanel().getUnderlyingCode(code);
            if (underlycode != null)
                ((MonitorListMultiScreen) screen).changeSecCode(underlycode);
            else
                ((MonitorListMultiScreen) screen).changeSecCode(code);
            // ((MonitorListMultiScreen)screen).getContentPanel().getTitlePanel().changeSecCode(code);
            // ((MonitorListMultiScreen)screen).getContentPanel().getTitlePanel().getTextField().setText("");
            // ((MonitorListMultiScreen)screen).getContentPanel().getTitlePanel().setCodeSearchVisible(false);
            // ((MonitorListMultiScreen)screen).getContentPanel().getTitlePanel().getTextField().requestFocus();
        } else if (screen instanceof FuturesQuotationScreen) {
            if (futureInfo != null)
                ((FuturesQuotationScreen) screen).getTopPanel().setCode(futureInfo.getCode());
            ((FuturesQuotationScreen) screen).changeCode();
            // ((FuturesQuotationScreen)screen).getTopPanel().getTextField().setText("");
            ((FuturesQuotationScreen) screen).getTopPanel().setCodeSearchVisible(false);
            // ((FuturesQuotationScreen)screen).getTopPanel().setSelectedItem();
            ((FuturesQuotationScreen) screen).getTopPanel().getTextField().requestFocus();
        } else if (screen instanceof OptionsScreen) {
            if (optionInfo != null)
                ((OptionsScreen) screen).getTopPanel().setCode(optionInfo.getCode());
            ((OptionsScreen) screen).changeOptionCode();
            // ((OptionsScreen)screen).getTopPanel().getTextField().setText("");
            ((OptionsScreen) screen).getTopPanel().setCodeSearchVisible(false);
            ((OptionsScreen) screen).getTopPanel().getTextField().requestFocus();
        } else if (screen instanceof ChartQuoteScreen) {
            if (secInfo != null)
                ((ChartQuoteScreen) screen).changeSecCode(secInfo.getCode());
            ((ChartQuoteScreen) screen).getHeaderPanel().getTextField().setText("");
            ((ChartQuoteScreen) screen).getHeaderPanel().setCodeSearchVisible(false);
            ((ChartQuoteScreen) screen).getHeaderPanel().getTextField().requestFocus();
        } else if (screen instanceof MultiFutureScreen) {
            if (futureInfo != null)
                ((MultiFutureScreen) screen).getFuturePanel().getTopPanel().setCode(futureInfo.getCode());
            ((MultiFutureScreen) screen).getFuturePanel().changeCode();
            ((MultiFutureScreen) screen).getFuturePanel().getTopPanel().setCodeSearchVisible(false);
            ((MultiFutureScreen) screen).getFuturePanel().getTopPanel().getTextField().requestFocus();
        } else if (screen instanceof FuturesPriceDepthScreen) {
            if (futureInfo != null)
                ((FuturesPriceDepthScreen) screen).getTopPanel().setCode(futureInfo.getCode());
            ((FuturesPriceDepthScreen) screen).changeFutureCode();
            ((FuturesPriceDepthScreen) screen).getTopPanel().setCodeSearchVisible(false);
            ((FuturesPriceDepthScreen) screen).getTopPanel().getTextField().requestFocus();
        } else if (screen instanceof MedSingleQuoteScreen) {
            if (secInfo != null)
                ((MedSingleQuoteScreen) screen).changeSecCode(secInfo.getCode());
            ((MedSingleQuoteScreen) screen).getTopPanel().getTextField().setText("");
            ((MedSingleQuoteScreen) screen).getTopPanel().setCodeSearchVisible(false);
            ((MedSingleQuoteScreen) screen).getTopPanel().getTextField().requestFocus();
        } else if (screen instanceof MedQuarterQuoteScreen) {
            if (secInfo != null)
                ((MedQuarterQuoteScreen) screen).changeSecCode(secInfo.getCode());
            ((MedQuarterQuoteScreen) screen).getTopPanel().getTextField().setText("");
            ((MedQuarterQuoteScreen) screen).getTopPanel().setCodeSearchVisible(false);
            ((MedQuarterQuoteScreen) screen).getTopPanel().getTextField().requestFocus();
        } else if (screen instanceof MiqTranSummaryScreen) {
            if (secInfo != null)
                ((MiqTranSummaryScreen) screen).changeSecCode(secInfo.getCode());
            ((MiqTranSummaryScreen) screen).getTopPanel().getTextField().setText("");
            ((MiqTranSummaryScreen) screen).getTopPanel().setCodeSearchVisible(false);
            ((MiqTranSummaryScreen) screen).getTopPanel().getTextField().requestFocus();
        } else if (screen instanceof DQHorizontalQuoteScreen) {
            if (secInfo != null)
                ((DQHorizontalQuoteScreen) screen).changeSecCode(secInfo.getCode());
            ((DQHorizontalQuoteScreen) screen).getTopPanel().getTextField().setText("");
            ((DQHorizontalQuoteScreen) screen).getTopPanel().setCodeSearchVisible(false);
            ((DQHorizontalQuoteScreen) screen).getTopPanel().getTextField().requestFocus();
        } else if (screen instanceof MiqPortfolioScreen) {
            if (secInfo != null)
                ((MiqPortfolioScreen) screen).changeSecCode(secInfo.getCode());
            ((MiqPortfolioScreen) screen).getTopPanel().getStockField().setText("");
            ((MiqPortfolioScreen) screen).getTopPanel().setCodeSearchVisible(false);
            ((MiqPortfolioScreen) screen).getTopPanel().getStockField().requestFocus();
        } else if (screen instanceof MiqPortfolioScreen4DQ) {
            if (secInfo != null)
                ((MiqPortfolioScreen4DQ) screen).changeSecCode(secInfo.getCode());
            ((MiqPortfolioScreen4DQ) screen).getTopPanel().getStockField().setText("");
            ((MiqPortfolioScreen4DQ) screen).getTopPanel().setCodeSearchVisible(false);
            ((MiqPortfolioScreen4DQ) screen).getTopPanel().getStockField().requestFocus();
        } else if (screen instanceof CompinfoScreen) {
            if (secInfo != null)
                ((CompinfoScreen) screen).changeSecurityCode4CodeSearchPanel(secInfo.getCode());
            ((CompinfoScreen) screen).getTextField().setText("");
            ((CompinfoScreen) screen).setCodeSearchVisible(false);
            ((CompinfoScreen) screen).getTextField().requestFocus();
        } else if (screen instanceof ShHkCompanyInfoScreen) {
            if (secInfo != null)
                ((ShHkCompanyInfoScreen) screen).changeSecurityCode4CodeSearchPanel(secInfo.getCode());
            ((ShHkCompanyInfoScreen) screen).getTextField().setText("");
            ((ShHkCompanyInfoScreen) screen).setCodeSearchVisible(false);
            ((ShHkCompanyInfoScreen) screen).getTextField().requestFocus();
        } else if (screen instanceof LimitAlarmComboBoxDecorate) {
            String code = "";
            if (secInfo != null) {
                code = secInfo.getCode();
            } else if (chartInfo != null) {
                code = chartInfo.getHSCode();
            }
            if (secInfo != null)
                ((LimitAlarmComboBoxDecorate) screen).changeSecCode(Util.getDisCode(code));
            else if (chartInfo != null)
                ((LimitAlarmComboBoxDecorate) screen).changeSelectedSecCode(chartInfo);
            ((LimitAlarmComboBoxDecorate) screen).setCodeSearchVisible(false);
            ((LimitAlarmComboBoxDecorate) screen).getTextField().requestFocus();
        } else if (screen instanceof PinYinSearchScreen) {
            String code = "";
            if (secInfo != null) {
                code = secInfo.getCode();
            } else if (chartInfo != null) {
                code = chartInfo.getHSCode();
            }
            if (secInfo != null)
                screen.changeSecCode(Util.getDisCode(code));
            else if (chartInfo != null)
                ((PinYinSearchScreen) screen).changeSelectedSecCode(chartInfo);
            ((PinYinSearchScreen) screen).setCodeSearchVisible(false);
            if (screen.getTextField() != null) {
                screen.getTextField().requestFocus();
            }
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

    public void stockClassifyByInitAndMiddlePostion(String code, StockInfo stockInfo, String filterStr) {
        String scName = "";
        String tcName = "";
        String enName = "";
        String pyName = "";
        if (stockInfo.getScName() != null) {
            scName = stockInfo.getScName();
        }
        if (stockInfo.getTcName() != null) {
            tcName = stockInfo.getTcName();
        }

        boolean isStockNamewithSymbol;
        if (CodeSearchFilterAndHighLight.isStockNamewithSymbol(filterStr)) {
            isStockNamewithSymbol = true;
            if (stockInfo.getEnName() != null) {
                enName = stockInfo.getNoSpecialSymbolEnName();
            }
            if (stockInfo.getPyName() != null) {
                pyName = stockInfo.getPyName();
            }
        } else {
            isStockNamewithSymbol = false;
            if (stockInfo.getEnName() != null) {
                enName = stockInfo.getNoSymbolEnName();
            }

            if (stockInfo.getPyName() != null) {
                pyName = stockInfo.getPyName();
            }
        }

        filterAndHighLight.setStockInfoHighLightPostion(stockInfo, filterStr, isStockNamewithSymbol);
        if ((ResManager.getLanguage() == ResManager.ENG) || (ResManager.getLanguage() == ResManager.TC)) {
            if ((enName != null) && (enName.indexOf(filterStr) == 0)) {
                initEnList_inputEn.add(getSecurityInfo(code, stockInfo));
            } else if ((pyName != null) && (pyName.indexOf(filterStr) == 0)) {
                initChList_inputEn.add(getSecurityInfo(code, stockInfo));
            } else if ((enName != null) && (enName.indexOf(filterStr) != 0) && (enName.indexOf(filterStr) != -1)) {
                middleEnList_inputEn.add(getSecurityInfo(code, stockInfo));
            } else if ((pyName != null) && (pyName.indexOf(filterStr) != 0) && (pyName.indexOf(filterStr) != -1)) {
                middleChList_inputEn.add(getSecurityInfo(code, stockInfo));

            } else if (scName.indexOf(filterStr) == 0 || tcName.indexOf(filterStr) == 0) {
                initChList_inputCh.add(getSecurityInfo(code, stockInfo));
            } else if (scName.indexOf(filterStr) > 0 || tcName.indexOf(filterStr) > 0) {
                middleChList_inputCh.add(getSecurityInfo(code, stockInfo));
            } else {
                separateChList_inputCh.add(getSecurityInfo(code, stockInfo));
                filterAndHighLight.advStockHighlight(stockInfo, filterStr);
            }
        } else if (ResManager.getLanguage() == ResManager.SC) {
            if ((pyName != null) && (pyName.indexOf(filterStr) == 0)) {
                initChList_inputEn.add(getSecurityInfo(code, stockInfo));
            } else if ((enName != null) && (enName.indexOf(filterStr) == 0)) {
                initEnList_inputEn.add(getSecurityInfo(code, stockInfo));
            } else if ((pyName != null) && (pyName.indexOf(filterStr) != 0) && (pyName.indexOf(filterStr) != -1)) {
                middleChList_inputEn.add(getSecurityInfo(code, stockInfo));
            } else if ((enName != null) && (enName.indexOf(filterStr) != 0) && (enName.indexOf(filterStr) != -1)) {
                middleEnList_inputEn.add(getSecurityInfo(code, stockInfo));

            } else if (scName.indexOf(filterStr) == 0 || tcName.indexOf(filterStr) == 0) {
                initChList_inputCh.add(getSecurityInfo(code, stockInfo));
            } else if (scName.indexOf(filterStr) > 0 || tcName.indexOf(filterStr) > 0) {
                middleChList_inputCh.add(getSecurityInfo(code, stockInfo));
            } else {
                separateChList_inputCh.add(getSecurityInfo(code, stockInfo));
                filterAndHighLight.advStockHighlight(stockInfo, filterStr);
            }
        }
    }

    public void clearStockHighLighPostion(StockInfo info) {
        info.setChHighLightBeginPostion(-1);
        info.setChHighLightEndPostion(-1);
        info.setChSigleHighLightPostion(null);
        info.setEnHighLightBeginPostion(-1);
        info.setEnHighLightEndPostion(-1);
    }

    public void requestJTextFieldFocus(JTextField textField) {
        boolean isSuccessfulRequestFocus = textField.requestFocusInWindow();
        if (!isSuccessfulRequestFocus || !textField.isFocusable()) {
            textField.requestFocus();
        }
    }

    public boolean isASHarePanel() {
        return isASHarePanel;
    }

    public void setASHarePanel(boolean isASHarePanel) {
        this.isASHarePanel = isASHarePanel;
    }

    public void destory() {
        renderer.setScreen(null);
        this.screen = null;
        this.parent = null;
    }

    public void setParent(Object object) {
        this.parent = null;
    }

    private void changeSearchCode(int row) {
        SecurityInfo secInfo = null;
        IndexBaseInfo indexInfo = null;
        SingleFutureListInfo futureInfo = null;
        WarrantListInfo warrantInfo = null;
        SingleOptionListInfo optionInfo = null;
        IndexFutStruct chartInfo = null;
        String code = null;

        if (codeSearchDataAccess.getData(row) instanceof SecurityInfo) {
            secInfo = (SecurityInfo) codeSearchDataAccess.getData(row);
            code = Util.getDisCode(secInfo.getCode());
        } else if (codeSearchDataAccess.getData(row) instanceof IndexBaseInfo) {
            indexInfo = (IndexBaseInfo) codeSearchDataAccess.getData(row);
            code = indexInfo.getCode();
        } else if (codeSearchDataAccess.getData(row) instanceof SingleFutureListInfo) {
            futureInfo = (SingleFutureListInfo) codeSearchDataAccess.getData(row);
            code = futureInfo.getCode();
        } else if (codeSearchDataAccess.getData(row) instanceof WarrantListInfo) {
            warrantInfo = (WarrantListInfo) codeSearchDataAccess.getData(row);
            code = warrantInfo.getCode();
        } else if (codeSearchDataAccess.getData(row) instanceof SingleOptionListInfo) {
            optionInfo = (SingleOptionListInfo) codeSearchDataAccess.getData(row);
            code = optionInfo.getCode();
        } else if (codeSearchDataAccess.getData(row) instanceof IndexFutStruct) {
            chartInfo = (IndexFutStruct) codeSearchDataAccess.getData(row);
            code = chartInfo.getHSCode();
        }

        if (screen instanceof SingleQuoteScreen) {
            if (secInfo != null) {
                if (StaticDataController.isAShareCode(code)) {
                    IQClient.getInstance().getIqController()
                            .userPressedMenuitem(IQClient.SH_ASHARES_QUOTE_ID,
                                                 IQController.putCode(IQClient.SH_ASHARES_QUOTE_ID, code));
                } else {
                    IQClient.getInstance().getIqController()
                            .userPressedMenuitem(IQClient.SINGLE_QUOTE_ID,
                                                 IQController.putCode(IQClient.SINGLE_QUOTE_ID, code));
                }
            }
            screen.getTextField().setText("");
        } else if (screen instanceof ShHkQuoteScreen) {
            if (secInfo != null) {
                if (StaticDataController.isAShareCode(code)) {
                    IQClient.getInstance().getIqController()
                            .userPressedMenuitem(IQClient.SH_ASHARES_QUOTE_ID,
                                                 IQController.putCode(IQClient.SH_ASHARES_QUOTE_ID, code));
                } else {
                    IQClient.getInstance().getIqController()
                            .userPressedMenuitem(IQClient.SINGLE_QUOTE_ID,
                                                 IQController.putCode(IQClient.SINGLE_QUOTE_ID, code));
                }
            }
            screen.getTextField().setText("");
        } else if (screen instanceof MonitorListScreen) {
            ((MonitorListScreen) screen).getCurrPanel().getHeaderPanel().changeSecCode(code);
            screen.getTextField().setText("");
        } else if (screen instanceof PortfolioScreen) {
            if (secInfo != null)
                ((PortfolioScreen) screen).getPortfolioPanel().getTopPanel().addStock(code);
            screen.getTextField().setText("");
        } else if (screen instanceof QuarterQuoteScreen) {
            if (secInfo != null)
                ((QuarterQuoteScreen) screen).changeSecCode(code);
            screen.getTextField().setText("");
        } else if (screen instanceof IQChartScreen) {
            if (secInfo != null)
                ((IQChartScreen) screen).getCurrStockInfoPanel().changeSecCode(code);
            else if (chartInfo != null)
                ((IQChartScreen) screen).getCurrStockInfoPanel().changeSelectedSecCode(chartInfo);
            screen.getTextField().setText("");
        } else if (screen instanceof TranslogScreen) {
            if (secInfo != null)
                ((TranslogScreen) screen).changeCode(code);
            screen.getTextField().setText("");
        } else if (screen instanceof ShHkTranslogScreen) {
            if (secInfo != null)
                ((ShHkTranslogScreen) screen).changeCode(code);
            screen.getTextField().setText("");
        } else if (screen instanceof HorizontalQuoteScreen) {
            if (secInfo != null)
                ((HorizontalQuoteScreen) screen).changeSecCode(code);
            screen.getTextField().setText("");
        } else if (screen instanceof VerticalQuoteScreen) {
            if (secInfo != null)
                ((VerticalQuoteScreen) screen).changeSecCode(code);
            screen.getTextField().setText("");
        } else if (screen instanceof BrokerTransAnalysisScreen) {
            if (secInfo != null)
                ((BrokerTransAnalysisScreen) screen).getTopPanel().changeSecCode(code);
            screen.getTextField().setText("");
        } else if (screen instanceof MultiPortfolioScreen) {
            if (secInfo != null)
                ((MultiPortfolioScreen) screen).getPortfolioPanel().getTopPanel().addStock(code);
            screen.getTextField().setText("");
        } else if (screen instanceof ChartScreen) {
            if (secInfo != null)
                ((ChartScreen) screen).changeSecCode(code);
            screen.getTextField().setText("");
        } else if (screen instanceof SectorScreen) {
            if (secInfo != null)
                ((SectorScreen) screen).getIndustryConstituentsPanel().changeStockCode(code);
            screen.getTextField().setText("");
        } else if (screen instanceof ShHkSectorScreen) {
            if (secInfo != null)
                ((ShHkSectorScreen) screen).getIndustryConstituentsPanel().changeStockByAShareCode(code);
            screen.getTextField().setText("");
        } else if (screen instanceof MonitorListMultiScreen) {
            ((MonitorListMultiScreen) screen).getContentPanel().getTitlePanel().changeSecCode(code);
            screen.getTextField().setText("");
        } else if (screen instanceof FuturesQuotationScreen) {
            if (futureInfo != null)
                ((FuturesQuotationScreen) screen).getTopPanel().setCode(code);
            ((FuturesQuotationScreen) screen).changeCode();
        } else if (screen instanceof OptionsScreen) {
            if (optionInfo != null)
                ((OptionsScreen) screen).getTopPanel().setCode(code);
            ((OptionsScreen) screen).changeOptionCode();
        } else if (screen instanceof ChartQuoteScreen) {
            if (secInfo != null)
                ((ChartQuoteScreen) screen).changeSecCode(code);
            screen.getTextField().setText("");
        } else if (screen instanceof MultiFutureScreen) {
            if (futureInfo != null)
                ((MultiFutureScreen) screen).getFuturePanel().getTopPanel().setCode(code);
            ((MultiFutureScreen) screen).getFuturePanel().changeCode();
        } else if (screen instanceof FuturesPriceDepthScreen) {
            if (futureInfo != null)
                ((FuturesPriceDepthScreen) screen).getTopPanel().setCode(code);
            ((FuturesPriceDepthScreen) screen).changeFutureCode();
        } else if (screen instanceof MedSingleQuoteScreen) {
            if (secInfo != null)
                ((MedSingleQuoteScreen) screen).changeSecCode(code);
            screen.getTextField().setText("");
        } else if (screen instanceof MedQuarterQuoteScreen) {
            if (secInfo != null)
                ((MedQuarterQuoteScreen) screen).changeSecCode(code);
            screen.getTextField().setText("");
        } else if (screen instanceof MiqTranSummaryScreen) {
            if (secInfo != null)
                ((MiqTranSummaryScreen) screen).changeSecCode(code);
            screen.getTextField().setText("");
        } else if (screen instanceof DQHorizontalQuoteScreen) {
            if (secInfo != null)
                ((DQHorizontalQuoteScreen) screen).changeSecCode(code);
            screen.getTextField().setText("");
        } else if (screen instanceof MiqPortfolioScreen) {
            if (secInfo != null)
                ((MiqPortfolioScreen) screen).changeSecCode(code);
            screen.getTextField().setText("");
        } else if (screen instanceof MiqPortfolioScreen4DQ) {
            if (secInfo != null)
                ((MiqPortfolioScreen4DQ) screen).changeSecCode(code);
            screen.getTextField().setText("");
        } else if (screen instanceof CompinfoScreen) {
            if (secInfo != null)
                ((CompinfoScreen) screen).changeSecurityCode4CodeSearchPanel(code);
            screen.getTextField().setText("");
        } else if (screen instanceof ShHkCompanyInfoScreen) {
            if (secInfo != null)
                ((ShHkCompanyInfoScreen) screen).changeSecurityCode4CodeSearchPanel(code);
            screen.getTextField().setText("");
        } else if (screen instanceof LimitAlarmComboBoxDecorate) {
            if (secInfo != null)
                ((LimitAlarmComboBoxDecorate) screen).changeSecCode(code);
            else if (chartInfo != null)
                ((LimitAlarmComboBoxDecorate) screen).changeSelectedSecCode(chartInfo);
        } else if (screen instanceof PinYinSearchScreen) {
            if (secInfo != null)
                ((PinYinSearchScreen) screen).changeSecCode(code);
            else if (chartInfo != null)
                ((PinYinSearchScreen) screen).changeSelectedSecCode(chartInfo);
            screen.getTextField().setText("");
        }
        requestJTextFieldFocus(screen.getTextField());
        parent.setVisible(false);
    }
}
