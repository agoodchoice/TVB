package com.etnet.ui.chart.tvchart;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;
import java.awt.geom.Rectangle2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import javax.swing.JFrame;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.ChartRenderingInfo;
import org.jfree.chart.event.OverlayChangeListener;
import org.jfree.chart.panel.Overlay;
import org.jfree.chart.plot.PlotRenderingInfo;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQController;
import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.commandcontroller.CommandController;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.ChartColorConfig;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.chart.LevelLineAnnotation;
import com.etnet.ui.chart.PopupTiSelectionPane;
import com.etnet.ui.chart.TiParameterPanel;
import com.etnet.ui.chart.commchart.factory.ETChartFactory;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.chart.commchart.panel.ITransMsgToOuterScreen;
import com.etnet.ui.chart.commchart.panel.composite.CombinedChartHeaderPanel;
import com.etnet.ui.chart.commchart.panel.composite.CombinedChartPanel;
import com.etnet.ui.chart.commchart.panel.composite.CombinedToolMenuPanel;
import com.etnet.ui.chart.commchart.panel.composite.ToolOpInfo;
import com.etnet.ui.chart.commchart.panel.composite.action.MouseAction;
import com.etnet.ui.chart.commchart.panel.composite.components.ETChartPanel;
import com.etnet.ui.chart.commchart.panel.composite.iface.IChartToolBarOpAction;
import com.etnet.ui.chart.drawtools.StyleBean;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.chart.resource.Resource;
import com.etnet.ui.chart.resource.SystemProperty;
import com.etnet.ui.chart.tvchart.TVDualChartPanel.DualChartPanel;
import com.etnet.ui.chart.util.JFChartInfoHelper;
import com.etnet.ui.chart.resource.DataModel.ETChartPanelConfig;
import com.etnet.ui.comm.AbstractUpdateScreen;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.cookie.CookieManager;
import com.etnet.ui.layout.TableLayout;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;
import com.etnet.ui.util.PinYinSearchHelper;

public class TVSingleChartPanel extends IQPanel implements ITransMsgToOuterScreen, ITVHeader, ITVBSave {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    protected TVShortcutToolPanel shortcutToolPanel;
    protected String curCode;
    protected CombinedChartPanel chartPanel;
    
    protected TVBaseHeaderPanel chartHeadPanel;
    protected AbstractUpdateScreen updateScreen;
    protected double headerHeight;
    protected double bootomHeight;
    protected String chartTimeType = IChart.TIME_TYPE_DAILY;
    protected String chartShape = IChart.SHAPE_TYPE_CANDLESTICK;
    protected long chartUniqueID;
    protected String compareCode;
    protected Map<String, Object> needSaveParameterMap;
    protected String defualtCode = "1";
    protected TVDualChartPanel dualChartPanel;
    protected int dualChartleftOrRight;
    protected CombinedChartHeaderPanel chartHeaderPanel;
    protected double toolMenuHeigh;
    protected double oHLCHeight;
    protected TVInputTextPanel inputTextPanel;
    protected ETChartPanelConfig tiConfig;
    public static final String chartIDKey = "chartID";
    public static final String defaultCodeKey = "defaultCode";
    public static final String compareCodeKey = "compareCode";
    public static final String dualChartLeftcompareCodeKey = "leftcompareCode";
    public static final String dualChartRightcompareCodeKey = "rightcompareCode";
    protected String toolBarOpPath;
    protected String dataModelPath;
    final protected String MTI_LegendPositionPath;
    protected PinYinSearchHelper pinYinSearchHelper;
    protected boolean isShowLegend = true;
    protected ChartPanel etChartPanel = null;
    protected double autoResizeRatio = IQController.monitorRatio;
    protected int axisOffset = Parameters.axisOffset;
    
    private LegendText legendTextArray[] = { new LegendText(0, 0, "Sma1", 0.0d, 0), new LegendText(0, 0, "Sma2",  0.0d, 1),
    		new LegendText(0, 0, "Sma3", 0.0d, 2), new LegendText(0, 0, "Sma4",  0.0d, 3),new LegendText(0, 0, "Sma5",  0.0d,4),
    		
			new LegendText(0, 0, "BB", 0.0d, 5),  new LegendText(0, 0, "PB", 0.0d, 6),
			new LegendText(0, 0, "SAR", 0.0d, 7),  new LegendText(0, 0, "ENV", 0.0d, 8)
			};
    

    
    protected Overlay_TV3 Overlay_TV3 = new Overlay_TV3();

    public boolean isInLegendArea(Point p) {
    	for(int i = 0; i < legendTextArray.length; i++) {
    		LegendText temp = legendTextArray[i];
    		if(temp != null) {
    			boolean insdie = temp.isInLegendInsdie(p);
    			if(insdie) {
    				return insdie;
    			}
    		}
    	}    	
    	
    	return false;
    }
	
    public void updateRangeAxisAccrodingLevelLine() {
    	chartPanel.updateRangeAxisAccrodingLevelLine();
    }

    public Double getSmaPrice(String tiName) {
    	return chartPanel.getSmaPrice(tiName);
    }
    
    public void setChartTimeType(String chartTimeType) {
    	this.chartTimeType = chartTimeType;
    }
    public void setLegendsPosition(LegendText legendTextArray[]) {
    	
    	for(int i = 0; i < legendTextArray.length; i++) {
    		LegendText temp = legendTextArray[i];
    		if(legendTextArray[i] != null && this.legendTextArray[i] != null) {
    			// System.err.println("--" +i + "," + legendTextArray[i]);
    			int x = legendTextArray[i].getX();
    			int y = legendTextArray[i].getY();
    			boolean isautoLocation = legendTextArray[i].isAutoLocation();
    			this.legendTextArray[i].setXY(x, y, isautoLocation);
    		}
    	}
    }
    
    public void resetLegendsPosition() {
    	for(int i = 0; i < legendTextArray.length; i++) {
    		LegendText temp = legendTextArray[i];
    		if(legendTextArray[i] != null && this.legendTextArray[i] != null) {
    			this.legendTextArray[i].setAutoLocation(true);
    		}
    	}
    }
    
    // private boolean isShow_TI_name_mainChart = true;
//    public static final int TV1 = 0;
//    public static final int TV3 = 1;

    // current language of IQ
   // private static int TV_TYPE = TV1;
    public void setTV_showStyle(boolean isShow_TI_name_mainChart) {
    	// this.isShow_TI_name_mainChart = isShow_TI_name_mainChart;
    	this.isShowLegend = isShow_TI_name_mainChart;
    }

    public TVSingleChartPanel(Screen screen, String defualtCode, String chartTimeType, String chartShape, long chartID) {
    	this.isTV_Mode3 = screen.isTV3_Mode();
        this.chartUniqueID = chartID;
        toolBarOpPath = TVDynamicTabController.TVB_SAVE_BASE_PATH + "ToolBarOp/ToolBar_" + chartID + ".setting";
        dataModelPath = TVDynamicTabController.TVB_SAVE_BASE_PATH + "DataModel/DataModel_" + chartID + ".setting";
        
        MTI_LegendPositionPath = TVDynamicTabController.TVB_SAVE_BASE_PATH + "DataModel/MTI_LegendPostion_" + chartID + ".setting";
        this.screen = screen;  //this is a reall TVchartScren.
        this.defualtCode = defualtCode;
        this.chartTimeType = (chartTimeType == null || chartTimeType.equals("")) ? this.chartTimeType : chartTimeType;
        this.chartShape = (chartShape == null || chartShape.equals("")) ? this.chartShape : chartShape;
        if(this.isTV_Mode3) {
        	initChartPanel_TV3();	
        } else {
        	initChartPanel();
        }
        
        initHeaderAndBootomHeight();
        initHeaderUpdateScreen();
        initHeaderAndBootomPanel();
        createGUI();
        this.pinYinSearchHelper = initPinYinSearch(this.inputTextPanel);
        this.setText();
        this.setFont();
        this.setColor();
        //Added by Rocky, in order to create invoking relationship. 
        chartHeaderPanel.getCompositeToolMenuPanel().setTVShortcutToolPanel(shortcutToolPanel);
        
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
            	loadMTI_LegendPostion();
            }
        });
    }

    
    public TVInputTextPanel getInputTextPanel() {
		return inputTextPanel;
	}

    protected PinYinSearchHelper initPinYinSearch(final TVInputTextPanel inputTextPanel) {
    	TVComBoBox invoker = inputTextPanel.getComBox();
        int width = 500;
        int height = 250;
        PinYinSearchHelper pinYinSearchHelper = PinYinSearchHelper.newInstance().initChartPinYinSearch(screen, invoker,
                                                                                                       (int)(width*autoResizeRatio), (int)(height*autoResizeRatio), this.screen.isTV3_Mode());
        pinYinSearchHelper.addPinYinSearchListener(new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                Object newObj = evt.getNewValue();
                if (newObj instanceof String) {
                	// inputTextPanel.getTextField().getText();
                    inputTextPanel.changeTextFieldCode(newObj.toString());
                } else if (newObj instanceof IndexFutStruct) {
                    String newcode = IndexFutureUtil.getIndexFutRealCode((IndexFutStruct) newObj);
                    inputTextPanel.changeSelectedCode(newcode, (IndexFutStruct) newObj);
                }
            }
        });
        return pinYinSearchHelper;
    }

    public static void zoomRangAix(final CombinedChartPanel chartPanel, final int zoomStyle) {
    	chartPanel.zoomRangAix(zoomStyle);
    }
    
    public void zoomRangAix( final int zoomStyle) {
    	if(chartPanel != null) {
    		chartPanel.zoomRangAix(zoomStyle);
    	}
    }
    
    public synchronized void plus_key() {	
    	// chartPanel.plus_key();
    	int zoomStyle = 0;
    	zoomStyle = StaticConst.RANGE_AXIS_TOP_ZOOM_IN
    					|StaticConst.RANGE_AXIS_BOTTOM_ZOOM_IN;
    	zoomRangAix(zoomStyle);
    }
    
    public synchronized void minus_key() {	
    	// chartPanel.plus_key();
    	int zoomStyle = 0;
    	zoomStyle = StaticConst.RANGE_AXIS_TOP_ZOOM_OUT
    					|StaticConst.RANGE_AXIS_BOTTOM_ZOOM_OUT;
    	zoomRangAix(zoomStyle);
    }
    
    public static void addKeyListener4Inputbox(final IQTextField textField, final CombinedChartPanel chartPanel) {
        textField.addKeyListener(new java.awt.event.KeyAdapter() {
        	boolean isLeft_CONTROL = true;
        	public void try_zoom_y_Axis(final CombinedChartPanel chartPanel, KeyEvent e) {
                int onmask = KeyEvent.CTRL_DOWN_MASK |  KeyEvent.CTRL_DOWN_MASK;
                int offmask = KeyEvent.VK_ENTER;
            	boolean isCTRL_DOWN_MASK = ((e.getModifiersEx() & (onmask | offmask)) == onmask);
            	
            	int zoomStyle = 0;
	            if(isCTRL_DOWN_MASK) {
	            	
	                if ( e.getKeyCode() == KeyEvent.VK_UP) {
           				zoomStyle = StaticConst.RANGE_AXIS_TOP_ZOOM_OUT;
	                } else if ( e.getKeyCode() == KeyEvent.VK_DOWN) {
        				zoomStyle = StaticConst.RANGE_AXIS_TOP_ZOOM_IN;
	                } else if ( e.getKeyCode() == KeyEvent.VK_LEFT) {
        				zoomStyle = StaticConst.RANGE_AXIS_BOTTOM_ZOOM_OUT;
	                } else if ( e.getKeyCode() == KeyEvent.VK_RIGHT) {
        				zoomStyle = StaticConst.RANGE_AXIS_BOTTOM_ZOOM_IN;
	                }
	                
	                
	            }
	            if(zoomStyle >0) {
	            	zoomRangAix(chartPanel, zoomStyle);
	            }
        	}
        	
        	public void keyPressed(KeyEvent e) {
        		int location = e.getKeyLocation();
        		if ( e.getKeyCode() == KeyEvent.VK_CONTROL) {
        			if (location == KeyEvent.KEY_LOCATION_LEFT) {
        				isLeft_CONTROL = true;
        	        } else if (location == KeyEvent.KEY_LOCATION_RIGHT) {
        	        	isLeft_CONTROL = false;
        	        } 
        		}
        		
        		
        	}
        	
            public void keyReleased(KeyEvent e) {
            	try_zoom_y_Axis(chartPanel, e);
            	
                switch (e.getKeyCode()) {
                case KeyEvent.VK_ENTER:
                	String lastQueryStr = textField.getText().trim();

                	String secretKey= "^^^x";
                	if(lastQueryStr!= null && lastQueryStr.startsWith(secretKey)){
                		String scaleSting = lastQueryStr.replace(secretKey, "");
                		if(scaleSting.length() < 4){
                			int scale = Integer.parseInt(scaleSting);
                			//suppose it is TV2

                			CookieManager.cookie4EtnetImageSacleFactor = CookieManager.cookie4EtnetImageSacleFactor % 1000 +  scale * 1000;

                			if(chartPanel != null){
                				chartPanel.setBackgroundLogoImage();
                			}
                		}
                	}
                	// textField.setText("");
                	break;
                }
            }
        });
    }


    boolean isFocusGained = false;
    public boolean isFocusGained() {
    	return isFocusGained;
    }
    
    public void setFocus() {

    	if(!this.isFocusGained) {

    		final IQTextField textField = inputTextPanel.getComBox().getTextField();
    		textField.requestFocusInWindow();
    	}
    }
    
    protected void initHeaderAndBootomPanel_More() {
        final IQTextField textField = inputTextPanel.getComBox().getTextField();

		TVSingleChartPanel.addKeyListener4Inputbox(textField, chartPanel);
        
    	textField.addFocusListener(new FocusListener(){

			public void focusGained(FocusEvent e) {
				// TODO Auto-generated method stub
				isFocusGained = true;
			}

			public void focusLost(FocusEvent e) {
				// TODO Auto-generated method stub
				isFocusGained = false;
			}
    		
    	});
    	

        
    }
    
    protected void initHeaderAndBootomPanel() {
        // chartHeadPanel = new TVSingleChartHeaderPanel_TV3(this);
        chartHeadPanel = new TVSingleChartHeaderPanel(this, this.screen.isTV3_Mode());
        //chartHeadPanel.setVisible(false);
        inputTextPanel = new TVInputTextPanel(chartHeadPanel, Util.getChartFutureAndIndexFullNameList(), false, this.isTV_Mode3);
        //TVBInputTextPanel
        chartPanel.getChartHeaderPanel().getCompositeToolMenuPanel().layoutInputComboBox(inputTextPanel);
        shortcutToolPanel = new TVShortcutToolPanel(chartPanel, IChart.CHART_SHOW_SINGLE, chartUniqueID, screen);
       
        initHeaderAndBootomPanel_More();
    }
    
    public void backFocusToInputComboBox() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                inputTextPanel.setFocus();
            }
        });
    }

    // this can be override by the class son, to adjust header and bottom height
    protected void initHeaderAndBootomHeight() {
        headerHeight = 0.14;
        bootomHeight = 0.09;
        toolMenuHeigh = 0.05;
        oHLCHeight = 0.04;
    }

    private void createGUI() {
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL },
                { headerHeight, oHLCHeight, TableLayout.FILL, bootomHeight, toolMenuHeigh } }));

        this.add(chartHeadPanel, "0,0");
        this.add(chartPanel.getOpenHighLowClosePanel(), "0,1");
        this.add(chartPanel, "0,2");
        this.add(shortcutToolPanel, "0,3");
        this.add(chartHeaderPanel.getCompositeToolMenuPanel(), "0,4");  // --> problem.
        
        
    }

    public CombinedChartHeaderPanel getChartHeaderPanel() {
        return chartHeaderPanel;
    }

    public void noCanChangeCodeModel(boolean b) {
        chartHeadPanel.noCanChangeCodeModel(b);
    }

    //QuoteStruct quoteStruct
    public void synQuoteDatawithChart(QuoteStruct quoteStruct) {
    	chartHeadPanel.update(quoteStruct);
    }

    private void initChartPanel() {
        chartPanel = ETChartFactory.createCompositeChart(this.chartTimeType, this.chartShape, this, this.screen.isTV3_Mode());
        chartPanel.setAxisOffset(this.axisOffset);
        chartPanel.addOverlay(new Overlay() {
            private LegendText legendText;
            private Rectangle2D currArea;

            public void addChangeListener(OverlayChangeListener listener) {
            }

            public void paintOverlay(Graphics2D g2, ChartPanel chartPanel) {
            
                DataModel dataModel = TVSingleChartPanel.this.chartPanel.getDataModel();
                updateAxisOffsetStatus();
                if (isShowLegend && TVSingleChartPanel.this.chartPanel.isContainMATi()
                        && TVSingleChartPanel.this.chartPanel.isHaveChartData()) {
                    if (etChartPanel == null) {
                        etChartPanel = chartPanel;
                        etChartPanel.addMouseMotionListener(new MouseMotionListener() {

                            public void mouseDragged(MouseEvent e) {
                                if (legendText != null
                                        && legendText.isCanDragged()
                                        && TVSingleChartPanel.this.chartPanel.getMouseOperationType() == CombinedToolMenuPanel.EDITOR_POINT) {
                                    int x = e.getPoint().x - legendText.getOffsetX();
                                    int y = e.getPoint().y - legendText.getOffsetY();
                                    legendText.setXY(x, y, false);
                                    
                                    etChartPanel.repaint();
                                }
                            }

                            public void mouseMoved(MouseEvent e) {
                                if (legendText != null) {
                                    if (TVSingleChartPanel.this.chartPanel.getMouseOperationType() == CombinedToolMenuPanel.EDITOR_POINT) {
                                        legendText.isInLegendArea(e.getPoint());
                                    }
                                    legendText.isInDeleteArea(e.getPoint());
                                    etChartPanel.repaint();
                                }
                            }
                        });

                        etChartPanel.addMouseListener(new MouseAdapter() {
                            @Override
                            public void mouseClicked(MouseEvent e) {
                                if (legendText.isInDeleteArea(e.getPoint())) {
                                    // isShowLegend = false;
                                    changeLegendShow();
                                    etChartPanel.repaint();
                                }
                            }
                        });
                    }
                    PlotRenderingInfo plotRenderingInfo = chartPanel.getChartRenderingInfo().getPlotInfo();

                    double ratio = TVSingleChartPanel.this.chartPanel.getRatio();
                    
                    Rectangle2D area = plotRenderingInfo.getSubplotInfo(0).getDataArea();
                    Rectangle2D area_orgi = area;
                    
                    if(TVSingleChartPanel.this.isTV_Mode3) {
                    	// chartPanel.getp
                    	double  realWidth = area.getWidth() + axisOffset * ratio;
                    	area_orgi =  new Rectangle2D.Double(area.getX(), area.getY(),
                    											realWidth , area.getHeight());
                    	
                    	// System.err.println("--axisOffset=" + axisOffset +", ratio=" + ratio
                    	//								+ ", realWidth=" + realWidth);
                    	
                    }
					
                    boolean legendText_new  = false;
                    if (legendText == null) {
                        int ajust = 200;
                        if (area.getWidth() < 1000) {
                            ajust = 105;
                        }
                        
                        int x = (int) (area.getX() + area.getWidth() - ajust );
                        int y = (int) area.getY() + 10;
                        
                        legendText = new LegendText(x, y, "temp", 0.0d, 100);
                        legendText_new = true;
                    }
                    
                    if (this.currArea == null || this.currArea.getWidth() != area.getWidth()
                            || this.currArea.getHeight() != area.getHeight()) {
                        if (this.currArea != null) {
                            double xratio = area.getWidth() / this.currArea.getWidth();
                            double yratio = area.getHeight() / this.currArea.getHeight();
                            int x = (int) (legendText.getX() * xratio);
                            int y = (int) (legendText.getY() * yratio);
                            legendText.setXY(x, y);
                        }
                        this.currArea = area;
                    }
                    
                    Font oldFont = ResManager.getFont("TVChart.MALegendFont");
					if(!TVSingleChartPanel.this.screen.isTV3_Mode()){
						if (dualChartPanel != null) {
                        	oldFont = new Font(oldFont.getName(), oldFont.getStyle(), oldFont.getSize() - 2);
                   		 }
					} else {
	                    if (dualChartPanel != null) {
	                    	//Size = 14
	                        oldFont = new Font(oldFont.getName(), oldFont.getStyle(), oldFont.getSize() -1);
	                    }else {
	                    	// size =18
	                    	oldFont = new Font(oldFont.getName(), oldFont.getStyle(), oldFont.getSize() +3); 
	                    }
                    }
					
                    legendText.setTextFont(new Font(oldFont.getName(), oldFont.getStyle(),
                            (int) (oldFont.getSize() * ratio)));
                    
                    legendText.setBackground(dataModel.getCurrentColorConfig().getLegendBgColor());
                    // legendText.setBackground(Color.red);
                    
                    String[] text = new String[5];
                    String sufixName = ResManager.getText("TVChart.MaLegendLineSufixName");
                    if (dataModel.isSma5()) {
                        text[0] = dataModel.getSmaMA5() + sufixName;
                    }
                    if (dataModel.isSma4()) {
                        text[1] = dataModel.getSmaMA4() + sufixName;
                    }
                    if (dataModel.isSma3()) {
                        text[2] = dataModel.getSmaMA3() + sufixName;
                    }
                    if (dataModel.isSma2()) {
                        text[3] = dataModel.getSmaMA2() + sufixName;
                    }
                    if (dataModel.isSma1()) {
                        text[4] = dataModel.getSmaMA1() + sufixName;
                    }
                    legendText.setText(text);
                    ChartColorConfig config = dataModel.getCurrentColorConfig();
                    legendText.setTextFgColor(new Paint[] { config.getTiSMA5Color(), config.getTiSMA4Color(),
                            config.getTiSMA3Color(), config.getTiSMA2Color(), config.getTiSMA1Color() });
                    
                    g2.setFont(legendText.getTextFont());
                    int max_length = legendText.getMaxWidth(g2);
                    
                    
                    double left_x = area_orgi.getX() + area_orgi.getWidth();
                    
                    if(legendText_new) {
                    	legendText.setXY((int)left_x -2, legendText.getY(), false);
                    }
                    
                    // System.err.println("--max_length=" + max_length+  ", left_x=" +left_x +", x=" +  legendText.getX());
                    
                    legendText.draw(g2, area_orgi);
                }
            }

            public void removeChangeListener(OverlayChangeListener listener) {
            }

        });
        loadToolBarOpFile(chartPanel);
        loadDataModelFile(chartPanel);
        chartHeaderPanel = chartPanel.getChartHeaderPanel();
        saveFileListner();
        chartPanel.setTVB(true);
    }
    
    private void initChartPanel_TV3() {
        chartPanel = ETChartFactory.createCompositeChart(this.chartTimeType, this.chartShape, this, this.screen.isTV3_Mode());
        chartPanel.setAxisOffset(this.axisOffset);
        chartPanel.addOverlay(Overlay_TV3);
        loadToolBarOpFile(chartPanel);
        loadDataModelFile(chartPanel);
        chartHeaderPanel = chartPanel.getChartHeaderPanel();
        saveFileListner();
        chartPanel.setTVB(true);
    }

    private void loadDataModelFile(CombinedChartPanel chartPanel2) {
        DataModel dataModel = loadConfig(this.isTV_Mode3);
        
        try {
            List<Object> objList = TVFileUtil.getObjectsFromFile(this.dataModelPath);
            if (objList.size() > 0 && objList.get(0) instanceof String) {
                String dataModelStr = (String) objList.get(0);
                dataModel = Resource.parseStringToChartDataModel(dataModelStr, dataModel);
            }
            
        } catch (IOException e) {
            // the first user,  config color for it
            if (((TVChartScreen) this.screen).isDefaultStart()) {
                if (TVDynamicTabController.initTVChartID[0] == this.chartUniqueID) {
                    dataModel.setChartColorTheme(DataModel.COLOR_THEME_DARK);
                } else if (TVDynamicTabController.initTVChartID[1] == this.chartUniqueID) {
                    dataModel.setChartColorTheme(DataModel.COLOR_THEME_LIGHT);
                } else if (TVDynamicTabController.initTVChartID[2] == this.chartUniqueID
                        || TVDynamicTabController.initTVChartID[3] == this.chartUniqueID) {
                    dataModel.setChartColorTheme(DataModel.COLOR_THEME_DARK);
                }
            }  
        }
        
        if(this.isTV_Mode3) {
        	dataModel.setChartColorTheme(DataModel.COLOR_THEME_DARK);
        }
        
        chartPanel.initByDataModel(dataModel);
        
        if(this.isTV_Mode3) {
	        if(dataModel.getChartColorTheme() == dataModel.COLOR_THEME_DARK ) {
		    	
		    	// System.err.println("--colorLevel=" + colorLevel);
		    	// System.err.println("--colorText=" + colorText);
		    	
		       	//getDrawCfg
		    	StyleBean style_level = StyleBean.getDrawCfg(LevelLineAnnotation.getClassID(), ResManager.DARK_COLOR_STYLE);
		    	if(style_level != null && style_level.paint !=  null) {

		    		dataModel.setColorLevel((Color) style_level.paint );
		    	}
		    	
		    	//StyleBean.saveSteyle(style_level);
	        }
        }
    }

    private void saveFileListner() {
        chartHeaderPanel.getCompositeToolMenuPanel().addOpActionListener(new IChartToolBarOpAction() {

            public void changeChartGridLine(String chartGridLines, boolean b) {
                chartPanel.getToolOpInfo().setGridType(chartGridLines);
                chartPanel.getToolOpInfo().setSelectedGrid(b);
                saveToolBarOp2File();
            }

            private void saveToolBarOp2File() {
                TVFileUtil.saveObjectToFile(chartPanel.getToolOpInfo().toMap(), toolBarOpPath, false);
            }

            public void changeChartShapeType(String shapeType) {
                chartPanel.getToolOpInfo().setChartShape(shapeType);
                saveToolBarOp2File();
            }

            public void changeChartTimeType(String timetype, String chartTimeTitle) {
                chartPanel.getToolOpInfo().setTimeType(timetype);
                zoomRangAix(chartPanel, StaticConst.RANGE_AXIS_ZOOM_RECOVER);
                saveToolBarOp2File();
            }

            public void changeMouseOperationType(int type) {
            }

            public void zoomChart(double zoomRange) {
            }
        });
        
        chartPanel.addPropertyChangeListener("SaveFile", new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                String chartDataModelStr = Resource.parseChartDataModelToString(chartPanel.getDataModel());
                TVFileUtil.saveObjectToFile(chartDataModelStr, dataModelPath, false);
            }
        });
    }

    private void loadToolBarOpFile(CombinedChartPanel chartPanel) {
        try {
            List<Object> objList = TVFileUtil.getObjectsFromFile(toolBarOpPath);
            if (objList.size() > 0 && objList.get(0) instanceof Map) {
                chartPanel.setToolOpInfo(ToolOpInfo.mapToToolOpInfo((Map<String, String>) objList.get(0)));
            }
        } catch (IOException e) {
            chartPanel.setToolOpInfo(new ToolOpInfo());
        }
    }

    public void setTVBDualChartPanel(TVDualChartPanel dualChartPanel, int dualChartleftOrRight) {
        this.dualChartleftOrRight = dualChartleftOrRight;
        this.dualChartPanel = dualChartPanel;
    }

    private void initHeaderUpdateScreen() {
        updateScreen = new AbstractUpdateScreen() {
            private static final long serialVersionUID = 1L;

            public void update(DataStruct dataStruct) {
                TVSingleChartPanel.this.update(dataStruct);
            }

            public void clearData() {
                super.codeToFieldPanelMap.clear();
            }
        };
        updateScreen.setCommandController(CommandController.getInstance());
    }

    @Override
    public void active() {
    	super.active();
    	
        if (this.curCode == null) {
            this.curCode = this.defualtCode == null ? "" : this.defualtCode;
        }
        curCode = Util.formatAShareCode(curCode);
        
        if(curCode != null &&  curCode.startsWith("SH.") && !AccessRightController.getInstance().isHaveSHShareAccessRight()) {
        	curCode = "";
        	this.curCode = "";
        	this.clearData();
        	return;
        } else if(curCode != null &&  curCode.startsWith("SZ.") && !AccessRightController.getInstance().isHaveSZShareAccessRight()) {
        	curCode = "";
        	this.curCode = "";
        	this.clearData();
        	return;
        }
        
        if (Util.validateCode(curCode)) {
            curCode = Util.codeTrim(curCode);
        }

		// Init the shortcut Panle before active.  
        // shortcutToolPanel.initStatusByDataModel(this.chartPanel.getDataModel());
        shortcutToolPanel.initLargFrontStatusByDataModel(this.chartPanel.getDataModel());
        chartPanel.active(curCode);
        if (IndexFutureUtil.containDisplayCodeOrRealCode(curCode)) {
            String displayCode = IndexFutureUtil.realCode2DisplayCode(curCode);
            displayCode = displayCode == null ? curCode : displayCode;
            chartHeadPanel.requestTableData(this.curCode, IndexFutureUtil.displayCode2IndexFutStruct(displayCode)
                    .getType());
        } else {
            chartHeadPanel.requestTableData(this.curCode, 0);
        }
        
        // only for single chart change tab name
        if (dualChartPanel == null && this.isUseCodeAsTabName() && this.screen instanceof TVChartScreen
                && this.curCode != null && !this.curCode.equals("")) {
            ((TVChartScreen) this.screen).changeTabText(formatTabName(this.curCode));
        }

        shortcutToolPanel.initStatusByDataModel(this.chartPanel.getDataModel());        
        this.putCode2SessionMap(curCode);
        chartPanel.rollBackAnnotation();
        
        // this.setActive(true);
        
        if(DataLoadScreen.isFOREX(this.curCode)) {
        	this.chartPanel.active();
        	chartHeadPanel.setlayoutForHighLow(false);
        }
        
        // add more config there.
        this.updateRangeAxisAccrodingLevelLine();
        
    }

    private DataModel loadConfig() {
    	return loadConfig(false);
    }
    
    private DataModel loadConfig(boolean isTV_Mode3) {
        DataModel defaultModel = SystemProperty.getDefaultModel(isTV_Mode3);
        ETChartPanelConfig  chartPanelConfig = defaultModel.getChartPanelConfig1();

        if (chartPanelConfig.getAddTI1() != 0) {
        	String ti = PopupTiSelectionPane.secondTiStringMap.get(chartPanelConfig.getAddTI1());

        	if(isTV_Mode3) {
        		defaultModel.setGaddTI1_1(0);
        		chartPanelConfig.setAddTI1(0);
        	}
        	
        }
        
        
        DataModel result = Resource.getTVConfig(defaultModel);
        if(isTV_Mode3) {
        	DataModel model = result;
	        if(model.getChartColorTheme() == model.COLOR_THEME_DARK ) {
		    	Color colorLevel = model.getColorLevel();
		    	Color colorText =  model.getColorTextItem();
		    	
		    	
		       	//getDrawCfg
		    	StyleBean style_level = StyleBean.getDrawCfg(LevelLineAnnotation.getClassID(), ResManager.DARK_COLOR_STYLE);
		    	if(style_level != null) {
//		    		style_level.paint = colorLevel;
//		    		style_level.bgOrFill= colorLevel;
		    		if(style_level.paint != null ) {
		    			model.setColorLevel((Color)style_level.paint);
		    		}
		    	}
		    	
		    	//StyleBean.saveSteyle(style_level);
	        }
        }
  //      ETChartPanelConfig  chartPanelConfig_TV = result.getChartPanelConfig1();
        
    //    System.err.println("---pt2...chartPanelConfig.getAddTI1()=" + chartPanelConfig_TV.getAddTI1());
        
      //  if(isTV_Mode3) {
        //	if (chartPanelConfig_TV.getAddTI1() != 0) {
        		//result.setGaddTI1_1(0);
        //	}
       // }
        
//        if (chartPanelConfig_TV.getAddTI1() != 0) {
//            //this.secondTiIDList.add(chartPanelConfig.getAddTI1());
//        	String ti = PopupTiSelectionPane.secondTiStringMap.get(chartPanelConfig_TV.getAddTI1());
//        	System.err.println("--ti=" + ti);
//        	if(isTV_Mode3) {
//        		chartPanelConfig_TV.setAddTI1(0);
//        		result.getChartPanelConfig1().setAddTI1(0);
//        	}
//        	
//        }
        
        return result;
    }

    public String getCurCode() {
        return curCode;
    }

    public void changeSecCode(String newCode, boolean isManualInputCode) {
        if ((newCode == null) || (newCode.trim().equals(""))) {

            return;
        }
        /* remove request */
        this.compareCode = null;
        removeLocalFileCompareCode();
        updateScreen.doRequest(false);
        updateScreen.clearData();
        chartPanel.clearData();
        shortcutToolPanel.clearData();
        this.chartPanel.clearCurrentCode();
        newCode = Util.formatAShareCode(newCode);
        if (Util.validateCode(newCode)) {
            newCode = Util.codeTrim(newCode);
        }
        
        boolean isChangeHighLow = true; 
        if(this.curCode != null) {
        	isChangeHighLow = (DataLoadScreen.isFOREX(this.curCode) !=  DataLoadScreen.isFOREX(newCode));
        }

        
        this.curCode = newCode;
        /* add request */
        updateScreen.doRequest(true);
        chartPanel.changeSecCode(newCode);
        putCode2SessionMap(newCode);

        if (dualChartPanel != null && isManualInputCode) {
            dualChartPanel.changeSecCode(this.curCode, this.chartUniqueID);
            if (this.screen instanceof TVChartScreen) {
                ((TVChartScreen) this.screen).saveAllTabSnapshotToFile();
            }
            if(isChangeHighLow) {
            	boolean isShowHighLow = !DataLoadScreen.isFOREX(this.curCode);
            	chartHeadPanel.setlayoutForHighLow(isShowHighLow);
            }
            return;
        }
        if (!isManualInputCode) {
            chartHeadPanel.requestTableData(Util.getDisCode(this.curCode), 0);
        }
        // this method only for single chart to change tab name, not for dual chart. 
        // dual tab name be handle by itself in the class of TVDualChartPanel
        if (isUseCodeAsTabName() && this.screen instanceof TVChartScreen && this.curCode != null
                && !this.curCode.equals("") && dualChartPanel == null) {
            ((TVChartScreen) this.screen).changeTabText(formatTabName(this.curCode));
        }
        if (this.screen instanceof TVChartScreen) {
            ((TVChartScreen) this.screen).saveAllTabSnapshotToFile();
            chartHeadPanel.setText();
        }
        // only for dual chart, fix auto change a share , it can't input prev code.
        inputTextPanel.setSecCode(curCode);
        // zoomRangAix(chartPanel, StaticConst.RANGE_AXIS_ZOOM_RECOVER);
        resetAxis();
        // this.Overlay_TV3.init();
        //chartHeadPanel.changeLayoutForHighLow();
        
        if(isChangeHighLow) {
        	boolean isShowHighLow = !DataLoadScreen.isFOREX(this.curCode);
        	chartHeadPanel.setlayoutForHighLow(isShowHighLow);
        }
    }
    
    public void resetAxis() {
    	zoomRangAix(chartPanel, StaticConst.RANGE_AXIS_ZOOM_RECOVER);
    }
	
    private String formatTabName(String newCode) {
        if (IndexFutureUtil.containDisplayCodeOrRealCode(newCode)) {
            return IndexFutureUtil.realCode2DisplayCode(newCode);
        }
        return Util.formatCode(newCode);
    }

    private void removeLocalFileCompareCode() {
        if (this.dualChartleftOrRight == TVDualChartPanel.leftFlag) {
            needSaveParameterMap.remove(dualChartLeftcompareCodeKey);
        } else if (this.dualChartleftOrRight == TVDualChartPanel.rightFlag) {
            needSaveParameterMap.remove(dualChartRightcompareCodeKey);
        } else {
            needSaveParameterMap.remove(compareCodeKey);
        }
    }

    private void putCode2SessionMap(String newCode) {
        if (newCode == null || newCode.equals("")) {
            return;
        }
        if (IndexFutureUtil.containDisplayCodeOrRealCode(newCode)) {
            newCode = IndexFutureUtil.realCode2DisplayCode(newCode);
        }
        if (this.dualChartleftOrRight == TVDualChartPanel.leftFlag) {
            this.needSaveParameterMap.put(TVDualChartPanel.leftDefaultCodeKey, newCode);
        } else if (this.dualChartleftOrRight == TVDualChartPanel.rightFlag) {
            this.needSaveParameterMap.put(TVDualChartPanel.rightDefaultCodeKey, newCode);
        } else {
            this.needSaveParameterMap.put(defaultCodeKey, newCode);
        }
    }

    private void saveCompareCodeToFile(String compareCode) {
        if (this.dualChartleftOrRight == TVDualChartPanel.leftFlag) {
            needSaveParameterMap.put(dualChartLeftcompareCodeKey, compareCode);
        } else if (this.dualChartleftOrRight == TVDualChartPanel.rightFlag) {
            needSaveParameterMap.put(dualChartRightcompareCodeKey, compareCode);
        } else {
            needSaveParameterMap.put(compareCodeKey, compareCode);
        }
        if (this.screen instanceof TVChartScreen) {
            ((TVChartScreen) this.screen).saveAllTabSnapshotToFile();
        }
    }

    public boolean isUseCodeAsTabName() {
        if (this.needSaveParameterMap != null) {
            Object obj = this.needSaveParameterMap.get(TVDynamicTabController.userCodeAsTabName);
            if (obj != null && obj instanceof Boolean) {
                return (Boolean) obj;
            }
        }
        return false;
    }

//    private void saveToolBarOp2File() {
//        TVFileUtil.saveObjectToFile(chartPanel.getToolOpInfo().toMap(), toolBarOpPath, false);
//    }
//
//    public void changeChartShapeType(String shapeType) {
//        chartPanel.getToolOpInfo().setChartShape(shapeType);
//        saveToolBarOp2File();
//    }

    
    protected void saveMTI_LegendPostion() {
    	// chartPanel.getToolOpInfo().toMap(), toolBarOpPath, false
    	TVFileUtil.saveObjectToFile(this.legendTextArray, this.MTI_LegendPositionPath, false);
    }
    
    protected void loadMTI_LegendPostion() {
        try {
        	
            List<Object> objList = TVFileUtil.getObjectsFromFile(this.MTI_LegendPositionPath);
            if (objList.size() > 0 && objList.get(0) != null ) {
            	Object tempObj =  objList.get(0);
            	if(tempObj.getClass().isArray()) {
            		LegendText[] tempArray = (LegendText[]) tempObj; 
            		this.setLegendsPosition(tempArray);
            	}
//                String dataModelStr = (String) objList.get(0);
//                dataModel = Resource.parseStringToChartDataModel(dataModelStr, dataModel);
            }
            
        } catch (IOException e) {
            // the first user,  config color for it
            if (((TVChartScreen) this.screen).isDefaultStart()) {
                if (TVDynamicTabController.initTVChartID[0] == this.chartUniqueID) {
                    
                } else if (TVDynamicTabController.initTVChartID[1] == this.chartUniqueID) {
                    
                } else if (TVDynamicTabController.initTVChartID[2] == this.chartUniqueID
                        || TVDynamicTabController.initTVChartID[3] == this.chartUniqueID) {
                    
                }
            }  
        }
        
        if(this.isTV_Mode3) {
        	
        }
        

    }
    
    public void inactive() {
    	saveMTI_LegendPostion();
        chartPanel.sessionAnnotation();
        this.chartHeadPanel.inactive();
        chartPanel.chartInactive();
        updateScreen.doRequest(false);
        this.clearData();
        // this.setActive(false);
        tiConfig = null;
    }

    public void setActive(boolean isActive) {
    	super.setActive(isActive);
    	chartPanel.setActive(isActive);
    }
    
    public ETChartPanelConfig getCurrentChartPanelCfg() {// need handle , this.model.getChartPanelConfig1()
        if (tiConfig == null) {
            tiConfig = new ETChartPanelConfig();
        }
        return tiConfig;
    }

    public void clearData() {
        inputTextPanel.clearData();
        pinYinSearchHelper.setCodeSearchVisible(false);
        chartHeadPanel.clearData();
        chartPanel.clearData();
        shortcutToolPanel.clearData();
    }

    public void clearPointButton() {
		if(this.screen.isTV3_Mode()) {
    		chartPanel.getChartHeaderPanel().clearPointButton();
		}
    	
    }

    public void setEditorButtonDisable(boolean b) {

    }

    public void update_inSwingThread(DataStruct dataStruct) {
        if (dataStruct instanceof QuoteQueue) {
            QuoteQueue value = (QuoteQueue) dataStruct;
            QuoteStruct quoteStruct = value.getStruct(0);
            chartHeadPanel.update(quoteStruct);
        }
    }

    
    public void update(final DataStruct dataStruct) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
            	update_inSwingThread(dataStruct);
            }
        });
    }

    public void setColor() {
        chartHeadPanel.setColor();
        chartPanel.setColor();
        shortcutToolPanel.setColor();
        if (pinYinSearchHelper != null) {
            pinYinSearchHelper.setColor();
        }
        Color textColor = ResManager.getColor("TVB_TextBlackColor");
        inputTextPanel.setTextFgColor(textColor);
    }

    
    public void setFont() {
        chartPanel.setFont();
        chartHeadPanel.setFont();
        shortcutToolPanel.setFont();
        if (pinYinSearchHelper != null) {
            pinYinSearchHelper.setFont();
        }
        Font numFont = ResManager.getFont("TVBInputTextFont");
        inputTextPanel.setBaseFont(numFont);
    }

    public void setText() {
        chartHeadPanel.setText();
        shortcutToolPanel.setText();
        chartPanel.setText();
        this.inputTextPanel.refreshComboBoxData(Util.getChartFutureAndIndexFullNameList(), pinYinSearchHelper);
        if (pinYinSearchHelper != null) {
            pinYinSearchHelper.setText();
        }
    }

    public void destory() {
        this.chartPanel.destory();
        chartHeadPanel.destory();
        if (pinYinSearchHelper != null) {
            pinYinSearchHelper.destory();
        }
        this.deleteConfigFile();
        this.removeAll();
        this.screen = null;
        dualChartPanel = null;
    }

    private void deleteConfigFile() {
        TVFileUtil.deletFile(this.toolBarOpPath);
        TVFileUtil.deletFile(this.dataModelPath);
    }

    public void changeCode(String newCode, int type, int getmonth) {
        this.changeSecCode(newCode, true);
        
    }

    public void changeStockInfoPanelState(String selectedStr) {
    }

    public JFrame getFrame() {
        if (this.screen instanceof TVChartScreen) {
            TVChartScreen chartScreen = (TVChartScreen) this.screen;
            return chartScreen.getFrame();
        }
        return null;
    }

    public Screen getScreen() {
        return this.updateScreen;
    }

    public void setNeedSaveParameterMap(Map<String, Object> map) {
        this.needSaveParameterMap = map;
        if (this.dualChartleftOrRight == TVDualChartPanel.leftFlag) {
            this.compareCode = (String) map.get(dualChartLeftcompareCodeKey);
        } else if (this.dualChartleftOrRight == TVDualChartPanel.rightFlag) {
            this.compareCode = (String) map.get(dualChartRightcompareCodeKey);
        } else {
            this.compareCode = (String) map.get(compareCodeKey);
        }
        this.needSaveParameterMap.put(chartIDKey, this.chartUniqueID);
        this.needSaveParameterMap.put(defaultCodeKey, this.defualtCode);
    }

    public void setLeftMargin(int margin) {
        this.chartPanel.setLeftMargin(margin);
    }

    public void setHeaderShowHighLow() {
    	if(!DataLoadScreen.isFOREX(this.curCode)) {
    		chartHeadPanel.changeLayoutForHighLow();
    	}
    }

    public boolean isShowLegend() {
        return isShowLegend && this.chartPanel.isContainMainTi();
    }

    private void updateAxisOffsetStatus() {
    	chartPanel.setAxisOffsetStatus(isShowLegend());
    }
    
    public synchronized void refreshAnimotion() {	
    	chartPanel.refreshAnimotion();
    }

    
    
    public boolean isContain_TI(Integer TI){
    	return this.chartPanel.isContain_TI(TI);
    }
    
    public void changeLegendShow() {
    	if (this.chartPanel.isContainMainTi()) {
            this.isShowLegend = !this.isShowLegend;
            
            chartPanel.synTV_showStyle(this.isShowLegend);
//            if (etChartPanel != null) {
//                etChartPanel.repaint();
//            }
        }
        this.updateAxisOffsetStatus();
    }
    
    public void resetConfig() {
    	this.resetLegendsPosition();
    }
    
    // only consider TV3. 
    private class Overlay_TV3 implements Overlay{
        
        private Color[] LegendColor = new Color[legendTextArray.length];
        private LegendText currentLegend = null; 
        private Rectangle2D currArea;
        private Point p1 = null; // previous point.
        
        public void handleMouseDrag(MouseEvent e) {
    		ChartRenderingInfo renderInfo = etChartPanel.getChartRenderingInfo();
    		PlotRenderingInfo  plotInfo = JFChartInfoHelper.instance.getSubPlotInfo(renderInfo, 0);
            Rectangle2D area = plotInfo.getDataArea();
        	Point p2 = e.getPoint();
        	
        	if(this.p1 == null || p2 == null) {
        		return;
        	}
        	
            if (Math.abs(p2.getY() - p1.y) < 5) {
                return;
            }
        	
            if (!area.contains(p1) && p1.getX() >= area.getMaxX()
            		&& !area.contains(p2) && p2.getX() >= area.getMaxX()) {
            	int zoomStyle = 0;
            	
                if (p1.getY() < p2.getY() /* drag down, zoom out */) {
                	zoomStyle |= StaticConst.RANGE_AXIS_BOTTOM_ZOOM_OUT;
                	zoomStyle |= StaticConst.RANGE_AXIS_TOP_ZOOM_OUT;
                } else /* zoom in */ {
                	zoomStyle |= StaticConst.RANGE_AXIS_BOTTOM_ZOOM_IN;
                	zoomStyle |= StaticConst.RANGE_AXIS_TOP_ZOOM_IN;
                }
                 
                if(zoomStyle >0) {
	            	zoomRangAix(chartPanel, zoomStyle);
	            }
                
               this.p1 = p2; 
            }else {
               this.p1 = null;
            }
        }

        
        public void setMouseCursor(MouseEvent e) {
        	
            final Cursor Default = Cursor.getDefaultCursor();
            final Cursor Move = Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR);
            final Cursor ResizeV = Cursor.getPredefinedCursor(Cursor.S_RESIZE_CURSOR);

    		ChartRenderingInfo renderInfo = etChartPanel.getChartRenderingInfo();
    		PlotRenderingInfo  plotInfo = JFChartInfoHelper.instance.getSubPlotInfo(renderInfo, 0);
            Rectangle2D area = plotInfo.getDataArea();

         		 
             boolean onlyY = !area.contains(e.getPoint()) && e.getX() >= area.getMaxX();
             

             Point p1 = e.getPoint();
             //TVSingleChartPanel.this.chartPanel.getAxis   chartPanel.getAxisOffset();
             
             int offset = chartPanel.getAxisOffset() + 3;
             
             // chartPanel
             if (!area.contains(p1) && p1.getX() >= area.getMaxX() + offset) {
                 if (etChartPanel.getCursor() != Move) {
                	// etChartPanel.setCursor(TVSingleChartPanel.Move);
                	 etChartPanel.setCursor(ResizeV);
                 }
                this.p1 = p1; 
             } else {
                 if (etChartPanel.getCursor() != Default) {
                	 etChartPanel.setCursor(Default);
                 }
                 this.p1 = null;
             }
        }
        
        public void init() {
        	for( LegendText temp : legendTextArray) {
        		if(temp != null ) {
        			temp.setAutoLocation(true);
        			temp.setPrice(0.00d);
        		}
        	}
        }
        
        public void addChangeListener(OverlayChangeListener listener) {
        }

        private void addMouseMotionListener(ChartPanel chartPanel) {
            if (etChartPanel == null) {
                etChartPanel = chartPanel;
                etChartPanel.addMouseMotionListener(new MouseMotionListener() {

                    public void mouseDragged(MouseEvent e) {
                    	
                        if (currentLegend != null && currentLegend.isCanDragged()
                                && TVSingleChartPanel.this.chartPanel.getMouseOperationType() == CombinedToolMenuPanel.EDITOR_POINT) {
                        	
                        	    PlotRenderingInfo plotRenderingInfo = etChartPanel.getChartRenderingInfo().getPlotInfo();
                        		Rectangle2D area = plotRenderingInfo.getSubplotInfo(0).getDataArea();
                        	
								int x = e.getPoint().x - currentLegend.getOffsetX();
                                int y = e.getPoint().y - currentLegend.getOffsetY();
                                
                                currentLegend.setXY(x, y, false, area);
                                
                                etChartPanel.repaint();

                        }
                        
                        handleMouseDrag(e);
                    }

                    public void mouseMoved(MouseEvent e) {

                    	setMouseCursor(e);
						if(currentLegend != null) {
							currentLegend.isInLegendArea(new Point(0,0));
							currentLegend = null;
						}
						
                    	for( LegendText temp : legendTextArray) {

                    		if(temp != null && temp.isVisible()) {

                    			if (TVSingleChartPanel.this.chartPanel.getMouseOperationType() == CombinedToolMenuPanel.EDITOR_POINT) {
                                	boolean isInLegendArea  = temp.isInLegendArea(e.getPoint());
                                	
	                    			if(isInLegendArea){
	                    				currentLegend = temp;
	
	                    				break;
	                    			}
                    			}
                    		}
							
                    	}
						etChartPanel.repaint();
                    }
                });

                
                
                etChartPanel.addMouseListener(new MouseAdapter() {

                	
                	@Override
                    public void mousePressed(MouseEvent e) {
						if(currentLegend != null) {
							currentLegend.isInLegendArea(new Point(0,0));
							currentLegend = null;
						}
						
                    	for( LegendText temp : legendTextArray) {
                    		if(temp != null && temp.isVisible()) {
                    			if (TVSingleChartPanel.this.chartPanel.getMouseOperationType() == CombinedToolMenuPanel.EDITOR_POINT) {                    			
	                    			if(temp.isInLegendArea(e.getPoint())){
	                    				currentLegend = temp;
	
	                    				break;
	                    			}
                    			}
                    		}
                    	}
                    }
                	
                	@Override
                    public void mouseReleased(MouseEvent e) {
						if(currentLegend != null) {
							currentLegend.isInLegendArea(new Point(0,0));
							currentLegend = null;
						}
                    }

                	public void mouseEntered(MouseEvent e) {

                    }
                	@Override
                    public void mouseExited(MouseEvent e) {
                       	for( LegendText temp : legendTextArray) {
                    		if(temp != null ) {
                    			//if (TVSingleChartPanel.this.chartPanel.getMouseOperationType() == CombinedToolMenuPanel.EDITOR_POINT)
                    			{                    			
	                    			if(temp.isInLegendArea(new Point(0,0))){
	                    				currentLegend = temp;
	                    				break;
	                    			}
                    			}
                    		}
                    	}
                    	
                       	etChartPanel.repaint();
                		currentLegend = null;
                    }

                    
                    @Override
                    public void mouseClicked(MouseEvent e) {
                    	// step 1: locate to the current legend.
                    	currentLegend = null;
                    	
                    	for( LegendText temp : legendTextArray) {
                    		if(temp != null && temp.isVisible()) {
                    			if (TVSingleChartPanel.this.chartPanel.getMouseOperationType() == CombinedToolMenuPanel.EDITOR_POINT) {                    			
	                    			if(temp.isInLegendArea(e.getPoint())){
	                    				currentLegend = temp;
	                    				break;
	                    			}
                    			}
                    		}
                    	}
                    	
                        if (currentLegend != null && currentLegend.isInDeleteArea(e.getPoint())) {
                            // isShowLegend = false;
                            changeLegendShow();
                            currentLegend = null;
                            // etChartPanel.repaint();
                        }
                        
                        handleMouseClick(e);
                    }
                });
            }
        }
        
        private void handleMouseClick(MouseEvent e) {
    		ChartRenderingInfo renderInfo = etChartPanel.getChartRenderingInfo();
    		PlotRenderingInfo  plotInfo = JFChartInfoHelper.instance.getSubPlotInfo(renderInfo, 0);
            Rectangle2D area = plotInfo.getDataArea();
        	Point p2 = e.getPoint();
        	boolean aaa = area.contains(p2);
        	boolean bbb = (p2.getX() >= area.getMaxX());        	
        	
        	if(e.getClickCount()==2){
	            if (p2.getX() >= area.getMaxX()) {
	            	int zoomStyle = 0;
	            	zoomStyle = StaticConst.RANGE_AXIS_ZOOM_RECOVER;
	                if(zoomStyle >=0) {
	                	zoomRangAix(chartPanel, zoomStyle);
	                }
	            }
        	}
        }
        
        private String getSma_name(String chartTimeType) {
            String sufixName = ResManager.getText("TVChart.MaLegendLineSufixName_Min");
            
            if(chartTimeType == IChart.TIME_TYPE_DAILY) {
            	sufixName = ResManager.getText("TVChart.MaLegendLineSufixName_Day");
            } else if(chartTimeType == IChart.TIME_TYPE_WEEKLY) {
            	sufixName = ResManager.getText("TVChart.MaLegendLineSufixName_Week");
            } else if(chartTimeType == IChart.TIME_TYPE_MONTHLY) {
            	sufixName = ResManager.getText("TVChart.MaLegendLineSufixName_Month");
            } 
            
            return sufixName;
        }

        private void sortLegend_Price() {

        	// get the price of sam.
        	for( LegendText temp : legendTextArray) {
        		if(temp != null && temp.isVisible()) {
                	Double price  = getSmaPrice(temp.tiName);
					temp.setPrice(price);
        		}
        	}
			
        	Arrays.sort(legendTextArray);
           
            return ;
        }
        
        public void paintOverlay(Graphics2D g2, ChartPanel chartPanel) {
            DataModel dataModel = TVSingleChartPanel.this.chartPanel.getDataModel();
            ChartColorConfig config = dataModel.getCurrentColorConfig();
            // updateAxisOffsetStatus();
            addMouseMotionListener(chartPanel); 
            if (isShowLegend && TVSingleChartPanel.this.chartPanel.isContainMainTi()
                    && TVSingleChartPanel.this.chartPanel.isHaveChartData()) {
            	
            	sortLegend_Price();
            	
            	// addMouseMotionListener(chartPanel); 		// we should not add this in this part.
            	
                PlotRenderingInfo plotRenderingInfo = chartPanel.getChartRenderingInfo().getPlotInfo();

                double ratio = TVSingleChartPanel.this.chartPanel.getRatio();
                
                Rectangle2D area = plotRenderingInfo.getSubplotInfo(0).getDataArea();
                Rectangle2D area_orgi = area;
                

                // Step 01: color
                if (legendTextArray != null) {
        			Color LegendColor[] = new Color[] {  config.getTiSMA1Color(), config.getTiSMA2Color(),config.getTiSMA3Color(),
        					 config.getTiSMA4Color(),config.getTiSMA5Color(), config.getTiBBUpperColor() ,config.getTiSARSarColor(),
        					 config.getTiENVUpperColor() ,config.getTiBBUpperColor() , config.getTiVOLVolColor()
                            };
        			

        			

                	for( int i = 0; i < legendTextArray.length; i++) {
                		LegendText temp = legendTextArray[i];
                		
                		if(temp != null) {
                			temp.setTextFgColor(LegendColor[temp.index]);
                		}
                	}
                	
                	
                }
                
                // Step 02: Position
                if (this.currArea == null || this.currArea.getWidth() != area.getWidth()
                        || this.currArea.getHeight() != area.getHeight()) {
                    if (this.currArea != null) {
                        double xratio = area.getWidth() / this.currArea.getWidth();
                        double yratio = area.getHeight() / this.currArea.getHeight();
                    	for( LegendText temp : legendTextArray) {
                    		if(temp != null && temp.getX() != 0 && temp.getY() != 0) {
                                int x = (int) (temp.getX() * xratio);
                                int y = (int) (temp.getY() * yratio);
                                temp.setXY(x, y);
                                     
                    		}
                    	}
                    }
                    this.currArea = area;
                }
                
                // Step 03: Font                
                Font oldFont = ResManager.getFont("TVChart.MALegendFont");
                
                if (dualChartPanel != null) {
                	//Size = 14
                    oldFont = new Font(oldFont.getName(), oldFont.getStyle(), oldFont.getSize() -1);
                } else {
                	// size =18
                	oldFont = new Font(oldFont.getName(), oldFont.getStyle(), oldFont.getSize() +3); 
                }
				
            	for( LegendText temp : legendTextArray) {
            		if(temp != null ) {
            			temp.setTextFont(new Font(oldFont.getName(), oldFont.getStyle(),
                                (int) (oldFont.getSize() * ratio)));
                        
            			temp.setBackground(dataModel.getCurrentColorConfig().getLegendBgColor());                       			
            		}
            	}
            	
            	// Text 
                String[] text = new String[legendTextArray.length];
                
                String sufixName = getSma_name(chartTimeType);
                
                if(TVSingleChartPanel.this.chartPanel.isContainMATi()){
                    if (dataModel.isSma1()) {
                        text[0] = dataModel.getSmaMA1() + sufixName;
                         
                    }
                    if (dataModel.isSma2()) {
                        text[1] = dataModel.getSmaMA2() + sufixName;
                        // legendTextArray[1].setTextFgColor(config.getTiSMA2Color());
                    }
                    if (dataModel.isSma3()) {
                        text[2] = "  " + dataModel.getSmaMA3() + sufixName;
                        // legendTextArray[2].setTextFgColor(config.getTiSMA3Color());
                    }
                    if (dataModel.isSma4()) {
                        text[3] = "  " + dataModel.getSmaMA4() + sufixName;
                        // legendTextArray[3].setTextFgColor(config.getTiSMA4Color());
                    }
                    
                    if (dataModel.isSma5()) {
                        text[4] = "  " + dataModel.getSmaMA5() + sufixName;
                        // legendTextArray[4].setTextFgColor(config.getTiSMA5Color());
                    }
                }
                
                if(isContain_TI(TiParameterPanel.MainTI_BB)) {
                	text[5] = ETChartPanel.getSubTiName("BB", ResManager.getLanguage());
                	// legendTextArray[5].setTextFgColor(config.getTiBBUpperColor());
                }

                if(isContain_TI(TiParameterPanel.MainTI_SAR)) {
                	text[6] = ETChartPanel.getSubTiName("SAR", ResManager.getLanguage());
                	// legendTextArray[6].setTextFgColor(config.getTiSARSarColor());
                }

	            if(isContain_TI(TiParameterPanel.MainTI_ENV)) {
	            	text[7] = ETChartPanel.getSubTiName("ENV", ResManager.getLanguage());
	            	// legendTextArray[7].setTextFgColor(config.getTiENVUpperColor());
	            }
	            if(isContain_TI(TiParameterPanel.MainTI_VOL)) {
	            	text[8] = ETChartPanel.getSubTiName("VOL", ResManager.getLanguage());
	            	// legendTextArray[8].setTextFgColor(config.getTiVOLVolColor());
	            }
                
                
                //Step 05: total height  
                int height_total = 0;
            	for( int i = 0; i < legendTextArray.length; i++) {
            		LegendText temp = legendTextArray[i];
            		int index = temp.index;
            		
            		if (text[index] != null ) {
            			temp.setText(text[index]);
                        g2.setFont(temp.getTextFont());
                        if(temp.isAutoLocation()) {
                        	height_total += g2.getFontMetrics().getHeight() + temp.getRowGap();
                        }
            		}
            	}
            	
            	int height_cumulated = 0;
            	
            	int MaxWidth_Legend = 0;
            	for( int i = 0; i < legendTextArray.length; i++) {
            		LegendText temp = legendTextArray[i];
            		int index = temp.index;
            		temp.setText(text[index]);
            		
            		if (text[index] != null ) {
            			temp.setDrawDelete(false);
            			
            			g2.setFont(temp.getTextFont());
						if(temp.isAutoLocation()) {
                            int x = (int) (area.getX() + area.getWidth());
                            int y = (int) area.getY() + 5;
                            
                            if(y + height_cumulated +  g2.getFontMetrics().getHeight() < area.getHeight()) {
	                            
	                        	temp.setXY(x, y+ height_cumulated);
	                        	height_cumulated += g2.getFontMetrics().getHeight();
	                        	int width = temp.getMaxWidth(g2);
	                        	if(width > MaxWidth_Legend) {
	                        		MaxWidth_Legend = width;
	                        	}
	                        	 
                            } else {
                            	double realWidth = area.getWidth() - MaxWidth_Legend - temp.getRowGap();
                            	area_orgi =  new Rectangle2D.Double(area.getX(), area.getY(),
										realWidth , area.getHeight());
                            	MaxWidth_Legend = 0;
                            	height_cumulated =0;
                            	
	                            temp.setXY(x, y + height_cumulated);
	                        	
	                        	height_cumulated += g2.getFontMetrics().getHeight();
	                        	
	                        	int width = temp.getMaxWidth(g2);
	                        	if(width > MaxWidth_Legend) {
	                        		MaxWidth_Legend = width;
	                        	}
                            	
                            }
						}

                        if(temp.getX() > 0 && temp.getY() > 0) {
                        	temp.draw(g2, area_orgi);
                        }
            		}
            	}
            	
            	
                
            }
        }

        public void removeChangeListener(OverlayChangeListener listener) {
        }
    }
}

