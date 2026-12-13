package com.etnet.ui.chart.commchart.panel.composite.action;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Point;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Iterator;

import javax.swing.SwingUtilities;

import org.jfree.chart.annotations.AbstractXYAnnotation;
import org.jfree.chart.annotations.BaseXYAnnotation;
import org.jfree.chart.annotations.XYTextAnnotation;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.entity.ChartEntity;
import org.jfree.chart.entity.XYAnnotationEntity;
import org.jfree.chart.plot.ETCombinedDomainXYPlot;
import org.jfree.chart.plot.ETXYPlot;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.plot.component.ButtonEntity;
import org.jfree.chart.plot.component.ChartButton;
import org.jfree.ui.RectangleEdge;
import org.jfree.ui.TextAnchor;
import org.jfree.util.ObjectUtilities;

import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.ArrowLineAnnotation;
import com.etnet.ui.chart.ETLineAnnotation;
import com.etnet.ui.chart.EllipseAnnotation;
import com.etnet.ui.chart.LevelLineAnnotation;
import com.etnet.ui.chart.MultShape;
import com.etnet.ui.chart.ParallelLineAnnotation;
import com.etnet.ui.chart.commchart.bean.ChartDataUtil;
import com.etnet.ui.chart.commchart.panel.ITransMsgToOuterScreen;
import com.etnet.ui.chart.commchart.panel.composite.CombinedChartDataPanel;
import com.etnet.ui.chart.commchart.panel.composite.CombinedToolMenuPanel;
import com.etnet.ui.chart.commchart.panel.composite.bean.EditorToolInfo;
import com.etnet.ui.chart.commchart.panel.composite.components.ETChartPanel;
import com.etnet.ui.chart.drawtools.FloatEllipseAnnotationEditor;
import com.etnet.ui.chart.drawtools.FloatLevelLineEditor;
import com.etnet.ui.chart.drawtools.FloatTextEditor;
import com.etnet.ui.chart.drawtools.StyleBean;
import com.etnet.ui.chart.drawtools.TextStyleEditor;
import com.etnet.ui.chart.tvchart.TVBaseHeaderPanel;

public class ChartMouseListener extends MouseAction implements MouseListener {

    private XYPlot curEditPlot;
    private Rectangle2D drawArea;
    private BaseXYAnnotation pointAnnotation;
    private static final int MIN_VISIBLE_UNIT_COUNT = 10;
    
    BaseXYAnnotation anno = null;
    ITransMsgToOuterScreen outerScreen = null;
    //ETChartPanel chartPanel = null; //the parent class has this various

    public ChartMouseListener(CombinedChartDataPanel chartDataPanel, ITransMsgToOuterScreen outerScreen, boolean isTV_Mode3) {
        super(chartDataPanel, isTV_Mode3);
        this.outerScreen = outerScreen;
    }

    public ChartMouseListener(CombinedChartDataPanel chartDataPanel, ITransMsgToOuterScreen outerScreen) {
    	this(chartDataPanel, outerScreen, false);
    }

    
    public void mousePressed(MouseEvent e) {
        super.initData();
        pressPoint = e.getPoint();
        processPressedEvent(e);

    }

    public void tryEdit_Annonation_RightClick(MouseEvent e) {
    	BaseXYAnnotation anno_found = findAnno_RightClick(e);
    	
    	if(anno_found != null ) {
	    	if(anno_found instanceof LevelLineAnnotation) {
	    		tryEdit_LevelLine(e, (LevelLineAnnotation)anno_found);
	    	} else if(anno_found instanceof XYTextAnnotation) {
	    		tryEdit_TextAnnonation(e, (XYTextAnnotation)anno_found);
	    	} else if(anno_found instanceof EllipseAnnotation) {
	    		tryEdit_EllipseAnnotation(e, (EllipseAnnotation)anno_found);
	    	}  
	    	
    	}
    }
    
    public void tryEdit_LevelLine(MouseEvent e) {
    	tryEdit_LevelLine(e,null);
    }

    // Added by Rocky to edit Ellipse
    public void tryEdit_EllipseAnnotation(MouseEvent e, EllipseAnnotation anno_temp) {
    	if(!isTV_Mode3){
    		return;
    	} 
    	
    	if(anno_temp == null) {
    		BaseXYAnnotation anno_found = findAnno_RightClick(e);
    		if(anno_found instanceof EllipseAnnotation) {
    			anno_temp = (EllipseAnnotation) anno_found;
    		}
    	}
    	
    	 this.anno = anno_temp;
    	 if(anno_temp != null) {
			 Object[] plotAndAreaUnderMouse = getPlotAndAreaUnderPoint(e.getPoint());
		     if (plotAndAreaUnderMouse == null || plotAndAreaUnderMouse[0] == this.combinedPlot) {
			        return;
			 }
			 this.chartPanel.setPlotAndAreaUnderMouse(plotAndAreaUnderMouse);
			 this.curEditPlot = (XYPlot) plotAndAreaUnderMouse[0];
			 ValueAxis domainAxis = this.curEditPlot.getDomainAxis();
			 RectangleEdge domainAxisEdge = this.curEditPlot.getDomainAxisEdge();
			 ValueAxis rangeAxis = this.curEditPlot.getRangeAxis();
			 RectangleEdge rangeAxisEdge = this.curEditPlot.getRangeAxisEdge();
			 drawArea = (Rectangle2D) plotAndAreaUnderMouse[1];
			 Point2D point2D1 = chartPanel.translateScreenToJava2D(new Point((int) e.getX(), (int) e.getY()));
			 double point1XValue = domainAxis.java2DToValue(point2D1.getX(), drawArea, domainAxisEdge);
			 double point1YValue = rangeAxis.java2DToValue(point2D1.getY(), drawArea, rangeAxisEdge);
			 double point2XValue = point1XValue;
			 double point2YValue = point1YValue;
			
			 ChartEntity entity = getChartEntityUnderPoint(e.getPoint());
			 final XYPlot subplot = (XYPlot) plotAndAreaUnderMouse[0];

			 

			 
			 showEditor4EllipseAnnotation(subplot, plotAndAreaUnderMouse[1], e, anno_temp);
			 

			 
			 // outerScreen.clearPointButton();
    		 
    	 }
    }    
    
    // Added by Rocky to edit Level Line
    public void tryEdit_LevelLine(MouseEvent e, LevelLineAnnotation anno_temp) {
    	if(!isTV_Mode3){
    		return;
    	} 
    	
    	if(anno_temp == null) {
    		BaseXYAnnotation anno_found = findAnno_RightClick(e);
    		if(anno_found instanceof LevelLineAnnotation) {
    			anno_temp = (LevelLineAnnotation) anno_found;
    		}
    	}
    	
    	 this.anno = anno_temp;
    	 if(anno_temp != null) {
			 Object[] plotAndAreaUnderMouse = getPlotAndAreaUnderPoint(e.getPoint());
		     if (plotAndAreaUnderMouse == null || plotAndAreaUnderMouse[0] == this.combinedPlot) {
			        return;
			 }
			 this.chartPanel.setPlotAndAreaUnderMouse(plotAndAreaUnderMouse);
			 this.curEditPlot = (XYPlot) plotAndAreaUnderMouse[0];
			 ValueAxis domainAxis = this.curEditPlot.getDomainAxis();
			 RectangleEdge domainAxisEdge = this.curEditPlot.getDomainAxisEdge();
			 ValueAxis rangeAxis = this.curEditPlot.getRangeAxis();
			 RectangleEdge rangeAxisEdge = this.curEditPlot.getRangeAxisEdge();
			 drawArea = (Rectangle2D) plotAndAreaUnderMouse[1];
			 Point2D point2D1 = chartPanel.translateScreenToJava2D(new Point((int) e.getX(), (int) e.getY()));
			 double point1XValue = domainAxis.java2DToValue(point2D1.getX(), drawArea, domainAxisEdge);
			 double point1YValue = rangeAxis.java2DToValue(point2D1.getY(), drawArea, rangeAxisEdge);
			 double point2XValue = point1XValue;
			 double point2YValue = point1YValue;
			
			 ChartEntity entity = getChartEntityUnderPoint(e.getPoint());
			 final XYPlot subplot = (XYPlot) plotAndAreaUnderMouse[0];
			 // buildTVBTextAnnotation(subplot, plotAndAreaUnderMouse[1], e);
			 //buildTVBLevelLineAnnotation(subplot, plotAndAreaUnderMouse[1], e); //Rocky
			 anno_temp.setHightStroke(null);
			 

			 
			 showEditor4LevelLineAnnotation(subplot, plotAndAreaUnderMouse[1], e, anno_temp);
			 anno_temp.setHightStroke(null);
			 // outerScreen.clearPointButton();
    		 
    	 }
    }
    
    public void tryEdit_TextAnnonation(MouseEvent e, XYTextAnnotation anno_temp) {
    	if(!isTV_Mode3){
    		return;
    	}
    	
    	this.anno = anno_temp;
    	
		 Object[] plotAndAreaUnderMouse = getPlotAndAreaUnderPoint(e.getPoint());
	     if (plotAndAreaUnderMouse == null || plotAndAreaUnderMouse[0] == this.combinedPlot) {
		        return;
		 }
		 this.chartPanel.setPlotAndAreaUnderMouse(plotAndAreaUnderMouse);
		 this.curEditPlot = (XYPlot) plotAndAreaUnderMouse[0];
		 ValueAxis domainAxis = this.curEditPlot.getDomainAxis();
		 RectangleEdge domainAxisEdge = this.curEditPlot.getDomainAxisEdge();
		 ValueAxis rangeAxis = this.curEditPlot.getRangeAxis();
		 RectangleEdge rangeAxisEdge = this.curEditPlot.getRangeAxisEdge();
		 drawArea = (Rectangle2D) plotAndAreaUnderMouse[1];
		 Point2D point2D1 = chartPanel.translateScreenToJava2D(new Point((int) e.getX(), (int) e.getY()));
		 double point1XValue = domainAxis.java2DToValue(point2D1.getX(), drawArea, domainAxisEdge);
		 double point1YValue = rangeAxis.java2DToValue(point2D1.getY(), drawArea, rangeAxisEdge);
		 double point2XValue = point1XValue;
		 double point2YValue = point1YValue;
		
		 ChartEntity entity = getChartEntityUnderPoint(e.getPoint());
		 final XYPlot subplot = (XYPlot) plotAndAreaUnderMouse[0];
		 // buildTVBTextAnnotation(subplot, plotAndAreaUnderMouse[1], e);
		 //buildTVBLevelLineAnnotation(subplot, plotAndAreaUnderMouse[1], e); //Rocky
		 
		 // Another editBox to show.  
		 // TextStyleEditor
		 // showEditor4LevelLineAnnotation(subplot, plotAndAreaUnderMouse[1], e, anno_temp);
		 
		 // buildTVBTextAnnotation(final XYPlot subplot, final Object plotAndAreaUnderMouse, final MouseEvent event, final XYTextAnnotation annotation)
		 
		 buildTVBTextAnnotation(subplot, plotAndAreaUnderMouse[1], e, anno_temp);
		 // outerScreen.clearPointButton();
		 
    }
    
    private BaseXYAnnotation findAnno_RightClick(MouseEvent e) {
    	BaseXYAnnotation retVal = null;
        
        ChartEntity chartEntity = getChartEntityUnderPoint(e.getPoint());
        if (!(chartEntity instanceof XYAnnotationEntity)) {
            this.chartPanel.clearAnnotationParameter();
            return null;
        }
        Object[] plotAndAreaUnderMouse = getPlotAndAreaUnderPoint(e.getPoint());
        if (plotAndAreaUnderMouse == null || plotAndAreaUnderMouse[0] == this.combinedPlot) {
            return null;
        }
        XYPlot curEditPlot = (XYPlot) plotAndAreaUnderMouse[0];
        XYAnnotationEntity annotationEntity = (XYAnnotationEntity) chartEntity;
        BaseXYAnnotation annotation = ChartDataUtil.findAnnotationByEntity(curEditPlot, annotationEntity);

        if (annotation != null) {
           // curEditPlot.removeAnnotation(annotation);
        	

        	
	       // if(annotation instanceof LevelLineAnnotation) {
	       if(annotation instanceof BaseXYAnnotation) { 	
	        	retVal = (BaseXYAnnotation) annotation;
	        }
	       
	       //buildTVBTextAnnotation
        }
        
    	return retVal;
    }
    
    private void processPressedEvent(MouseEvent e) {
    	boolean isInLegendArea = false;
    	if(outerScreen != null ) {
    		isInLegendArea = outerScreen.isInLegendArea(e.getPoint());
    		if(isInLegendArea) {
    			this.chartPanel.setCurrOperationAnnotation(null);
    	        this.chartPanel.repaint();
    			return;
    		}
    	}

    	
        Rectangle2D screenDataArea = this.chartPanel.getScreenDataArea(e.getX(), e.getY());
        if (screenDataArea == null || !screenDataArea.contains(e.getPoint())) {
            return;
        }
        
        // only for TVB user 
        if(isTV_Mode3) 
        {
        	// add Right-click handler.
	        if(SwingUtilities.isRightMouseButton(e) ) {
	        	if( currentOperation == CombinedToolMenuPanel.EDITOR_POINT ) {
	        		tryEdit_Annonation_RightClick(e);
	        	}
	        	return;
	        }
        }
        
        switch (currentOperation) {
        case CombinedToolMenuPanel.HAND:
            chartPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            break;
        case CombinedToolMenuPanel.RECORD_SELECTOR:
            pressPoint = e.getPoint();
            handleRecordSelector(e);
            break;
        case CombinedToolMenuPanel.VALUE_CURSOR:
            pressPoint = e.getPoint();
            handleValueCursor(e);
            break;
        case CombinedToolMenuPanel.EDITOR_POINT:
            handleEditorPointPress(e);
            break;
        case CombinedToolMenuPanel.EDITOR_DRAW_LINE:
        case CombinedToolMenuPanel.EDITOR_ELLIPSE:
        case CombinedToolMenuPanel.EDITOR_PARALLE_LINE:
        case CombinedToolMenuPanel.EDITOR_HORIZONTAL_LINE:
        case CombinedToolMenuPanel.EDITOR_TREND_LINE:
            this.chartPanel.setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        case CombinedToolMenuPanel.EDITOR_TEXT:
            handleEditorMousePress(e);
            break;
        }
    }

    private void deletSelectedAnnotation(MouseEvent e) {
        ChartEntity chartEntity = getChartEntityUnderPoint(e.getPoint());
        if (!(chartEntity instanceof XYAnnotationEntity)) {
            this.chartPanel.clearAnnotationParameter();
            return;
        }
        Object[] plotAndAreaUnderMouse = getPlotAndAreaUnderPoint(e.getPoint());
        if (plotAndAreaUnderMouse == null || plotAndAreaUnderMouse[0] == this.combinedPlot) {
            return;
        }
        XYPlot curEditPlot = (XYPlot) plotAndAreaUnderMouse[0];
        XYAnnotationEntity annotationEntity = (XYAnnotationEntity) chartEntity;
        BaseXYAnnotation annotation = ChartDataUtil.findAnnotationByEntity(curEditPlot, annotationEntity);
        if (annotation != null) {
            curEditPlot.removeAnnotation(annotation);
            if(annotation instanceof LevelLineAnnotation) {
            	updateRangeAxisAccrodingLevelLine(this.combinedPlot);
            }
            
        }
    }

    private void handleEditorPointPress(MouseEvent e) {
        ChartEntity chartEntity = getChartEntityUnderPoint(e.getPoint());
        
        ChartEntity chartEntity_text = getChartEntityUnderPoint(e.getPoint(), XYTextAnnotation.getClassID());
        // System.err.println("Sep 01.. chartEntity_text=" + chartEntity_text);
        if(chartEntity_text != null) {
        	// System.err.println("Sep 02.. chartEntity_text=" + chartEntity_text);
        	chartEntity = chartEntity_text;
        }

        if (!(chartEntity instanceof XYAnnotationEntity)) {
            this.chartPanel.clearAnnotationParameter();
            return;
        }
        Object[] plotAndAreaUnderMouse = getPlotAndAreaUnderPoint(e.getPoint());
        if (plotAndAreaUnderMouse == null || plotAndAreaUnderMouse[0] == this.combinedPlot) {
            return;
        }
        this.chartPanel.setPlotAndAreaUnderMouse(plotAndAreaUnderMouse);
        curEditPlot = (XYPlot) plotAndAreaUnderMouse[0];
        XYAnnotationEntity annotationEntity = (XYAnnotationEntity) chartEntity;
        pointAnnotation = ChartDataUtil.findAnnotationByEntity(curEditPlot, annotationEntity);
        
        this.chartPanel.setCurrOperationAnnotation(pointAnnotation);
        
        ValueAxis domainAxis = this.curEditPlot.getDomainAxis();
        RectangleEdge domainAxisEdge = this.curEditPlot.getDomainAxisEdge();
        ValueAxis rangeAxis = this.curEditPlot.getRangeAxis();
        RectangleEdge rangeAxisEdge = this.curEditPlot.getRangeAxisEdge();
        drawArea = (Rectangle2D) plotAndAreaUnderMouse[1];
        boolean moveStartPoint = false;
        boolean moveEndPoint = false;
        double x1 = domainAxis.valueToJava2D(pointAnnotation.getX1(), drawArea, domainAxisEdge);
        double y1 = rangeAxis.valueToJava2D(pointAnnotation.getY1(), drawArea, rangeAxisEdge);
        double x2 = domainAxis.valueToJava2D(pointAnnotation.getX2(), drawArea, domainAxisEdge);
        double y2 = rangeAxis.valueToJava2D(pointAnnotation.getY2(), drawArea, rangeAxisEdge);
        pressStartPoint = new Point((int) Math.round(x1), (int) Math.round(y1));
        pressEndPoint = new Point((int) Math.round(x2), (int) Math.round(y2));
        if (pointAnnotation instanceof ParallelLineAnnotation) {
            ParallelLineAnnotation annotation = (ParallelLineAnnotation) pointAnnotation;
            double x3 = x1 + annotation.getXOffset();
            double y3 = y1 + annotation.getYOffset();
            double x4 = x2 + annotation.getXOffset();
            double y4 = y2 + annotation.getYOffset();
            boolean moveParallelSecond = false;
            pressOffsetPoint = new Point((int) annotation.getXOffset(), (int) annotation.getYOffset());
            if (ETChartPanel.getCtrPoint((int) Math.round(x3), (int) Math.round(y3)).contains(e.getPoint())) {
                moveStartPoint = true;
            } else if (ETChartPanel.getCtrPoint((int) Math.round(x4), (int) Math.round(y4)).contains(e.getPoint())) {
                moveEndPoint = true;
            } else if (!annotation.isPointInFirstParalle(e.getPoint())) {
                moveParallelSecond = true;
            }
            this.chartPanel.setMoveParallelSecond(moveParallelSecond);
        	 
        }
        if (ETChartPanel.getCtrPoint((int) Math.round(x1), (int) Math.round(y1)).contains(e.getPoint())) {
            moveStartPoint = true;
        } else if (ETChartPanel.getCtrPoint((int) Math.round(x2), (int) Math.round(y2)).contains(e.getPoint())) {
            moveEndPoint = true;
        }
		
        boolean isLevelLineAnnotation = false; 
        if(isTV_Mode3) {
	        if (pointAnnotation instanceof LevelLineAnnotation) {
	        	moveStartPoint = true;
	        	isLevelLineAnnotation = true;
	        	Shape shape = annotationEntity.getArea();
	        	if(shape instanceof MultShape) {
	        		MultShape multShape = (MultShape) shape;
	        		
	      
	        		
	        		if(multShape.currentIndex == 1 || multShape.currentIndex == 0) {
	        			moveStartPoint = false;
	        		}
	        	}
	            LevelLineAnnotation annotation = (LevelLineAnnotation) pointAnnotation;
	            double leftsideOffset  = annotation.getLeftsideOffset();
	            // annotation.setHightStroke(null);
	            // this.chartPanel.setle .setMoveEndPoint(moveEndPoint);
	            this.chartPanel.setLeftsideOffset(leftsideOffset);
	        } 
        }
        this.chartPanel.setMoveStartPoint(moveStartPoint);
        this.chartPanel.setMoveEndPoint(moveEndPoint);
        
        // we just need to edit it. do not need to remove it. I guess. 
        if(!isLevelLineAnnotation) {
     
        	
        	this.curEditPlot.removeAnnotation(pointAnnotation);
        	
        	//getCurrOperationAnnotation
        }
        
        this.chartDataPanel.repaintChart();
    }

    private void handleEditorMousePress(MouseEvent e) {
        Object[] plotAndAreaUnderMouse = getPlotAndAreaUnderPoint(e.getPoint());
        if (plotAndAreaUnderMouse == null || plotAndAreaUnderMouse[0] == this.combinedPlot) {
            return;
        }
        this.chartPanel.setPlotAndAreaUnderMouse(plotAndAreaUnderMouse);
        this.curEditPlot = (XYPlot) plotAndAreaUnderMouse[0];
        ValueAxis domainAxis = this.curEditPlot.getDomainAxis();
        RectangleEdge domainAxisEdge = this.curEditPlot.getDomainAxisEdge();
        ValueAxis rangeAxis = this.curEditPlot.getRangeAxis();
        RectangleEdge rangeAxisEdge = this.curEditPlot.getRangeAxisEdge();
        drawArea = (Rectangle2D) plotAndAreaUnderMouse[1];
        Point2D point2D1 = chartPanel.translateScreenToJava2D(new Point((int) e.getX(), (int) e.getY()));
        double point1XValue = domainAxis.java2DToValue(point2D1.getX(), drawArea, domainAxisEdge);
        double point1YValue = rangeAxis.java2DToValue(point2D1.getY(), drawArea, rangeAxisEdge);
        double point2XValue = point1XValue;
        double point2YValue = point1YValue;
        BaseXYAnnotation annotation = null;

        ChartEntity entity = getChartEntityUnderPoint(e.getPoint());
        final XYPlot subplot = (XYPlot) plotAndAreaUnderMouse[0];

        if (this.currentOperation == CombinedToolMenuPanel.EDITOR_DRAW_LINE) {
            annotation = new ETLineAnnotation(point1XValue, point1YValue, point2XValue, point2YValue, annotationStroke,
                    model.getColorLineChart(), model.isLineTrend());
            annotation.setURL(this.curEditPlot + " XYLine: (" + point1XValue + ", " + point1YValue + "," + point2XValue
                    + "," + point2YValue + ")");
            this.curEditPlot.addAnnotation(annotation);
          //  outerScreen.clearPointButton();
        } else if (this.currentOperation == CombinedToolMenuPanel.EDITOR_TREND_LINE) {
            annotation = new ArrowLineAnnotation(point1XValue, point1YValue, point2XValue, point2YValue,
                    annotationStroke, model.getColorArrow());
            annotation.setURL(this.curEditPlot + " ArrowLine: (" + point1XValue + ", " + point1YValue + ","
                    + point2XValue + "," + point2YValue + ")");
            this.curEditPlot.addAnnotation(annotation);
        }  else if (this.currentOperation == CombinedToolMenuPanel.EDITOR_ELLIPSE) { // draw  cicle
        	
            annotation = new EllipseAnnotation(point1XValue, point1YValue, point2XValue, point2YValue);
            
            annotation.setURL(this.curEditPlot + " ELLIPSE: (" + point1XValue + ", " + point1YValue + ","
                    + point2XValue + "," + point2YValue + ")");
            
            annotation.setToolTipText(EllipseAnnotation.getClassID());
            
        	StyleBean style = StyleBean.getDrawCfg(EllipseAnnotation.getClassID(), ResManager.DARK_COLOR_STYLE);
        	
        	EllipseAnnotation anno = (EllipseAnnotation)annotation;
        	if(style != null) {
        		if(style.paint != null) {

        			anno.setPaint(style.paint);
        		}
        		
        		if(style.bgOrFill != null) {
        			anno.setBgPaint(style.bgOrFill);
        		} else if(style.paint != null) {
        			anno.setBgPaint(style.bgOrFill);
        		}
        		
        		if(style.stroke != null) {
        			anno.setStroke(style.stroke);
        		}
        		
        	}
        	
            this.curEditPlot.addAnnotation(annotation);
        } else if (this.currentOperation == CombinedToolMenuPanel.EDITOR_HORIZONTAL_LINE) {
            double[] adsorbPoint = getKlineAdsorbPoint4Config(e.getPoint(), curEditPlot, drawArea, domainAxis,
                                                              domainAxisEdge);
            double yValue;
            if (adsorbPoint[0] == e.getPoint().getX() && adsorbPoint[1] == e.getPoint().getY()) {
                yValue = rangeAxis.java2DToValue(adsorbPoint[1], drawArea, rangeAxisEdge);
                //if (yValue > 1000 && (rangeAxis.getUpperBound() - rangeAxis.getLowerBound() > 100) ) {
                 if (point1YValue > 1000 && (rangeAxis.getUpperBound() - rangeAxis.getLowerBound() > 100 )) {                	
                    yValue = Long.parseLong(intFormat.format(yValue));
                     yValue = Long.parseLong(intFormat.format(yValue / 10)) * 10;
                }
            } else {
                yValue = rangeAxis.java2DToValue(adsorbPoint[1], drawArea, rangeAxisEdge);
            }
            
        	Color colorLevel = this.model.getColorLevel();
        	Color colorText = this.model.getColorTextItem();
        	Stroke stroke = dashStroke;
        	if(this.isTV_Mode3) {
        		colorText = colorLevel;
        	}
        	
        	//getDrawCfg
        	StyleBean style = StyleBean.getDrawCfg(LevelLineAnnotation.getClassID(), ResManager.DARK_COLOR_STYLE);
        	if(style != null) {
        		if(style.paint != null) {
        			colorLevel = (Color)style.paint;
        		}
        		
        		if(style.bgOrFill != null) {
        			colorText = (Color)style.bgOrFill;
        		}
        		
        		if(style.stroke != null) {
        			stroke = style.stroke;
        		}
        		
        	}
        	
	   		 String code = this.chartDataPanel.getCode();

	   		int dp = TVBaseHeaderPanel.getDecimal(code);
            annotation = new LevelLineAnnotation(0, yValue, stroke, colorLevel, colorText, dp, this.isTV_Mode3);
            annotation.setURL(this.curEditPlot + " Level Line: (" + point1XValue + ", " + point1YValue + ","
                    + point2XValue + "," + point2YValue + ")");
            this.curEditPlot.addAnnotation(annotation);
            tryEdit_LevelLine(e, (LevelLineAnnotation)annotation);
            
            
        } else if (this.currentOperation == CombinedToolMenuPanel.EDITOR_PARALLE_LINE) {
            Point2D point2D3 = chartPanel.translateScreenToJava2D(new Point(e.getX(), e.getY()));
            double point3XValue = domainAxis.java2DToValue(point2D3.getX(), drawArea, domainAxisEdge);
            double point3YValue = rangeAxis.java2DToValue(point2D3.getY(), drawArea, rangeAxisEdge);
            annotation = new ParallelLineAnnotation(point1XValue, point1YValue, point2XValue, point2YValue,
                    point3XValue - point1XValue, point3YValue - point1YValue, annotationStroke, model
                            .getColorParallel(), model.isParallelSegment(), true);
            annotation.setURL(this.curEditPlot + " Parallel Line: (" + point1XValue + ", " + point1YValue + ","
                    + point2XValue + "," + point2YValue + ", " + (point3XValue - point1XValue) + ", "
                    + (point3YValue - point1YValue) + ")");
            this.curEditPlot.addAnnotation(annotation);
        } else if (this.currentOperation == CombinedToolMenuPanel.EDITOR_TEXT) {
            buildTVBTextAnnotation(subplot, plotAndAreaUnderMouse[1], e);
        } else if (this.currentOperation == CombinedToolMenuPanel.EDITOR_REMOVE_LINE) {
            if (entity instanceof XYAnnotationEntity) {
                AbstractXYAnnotation removeAnno = findAnnotationByEntity(subplot, (XYAnnotationEntity) entity);
                if (removeAnno != null) {
                    subplot.removeAnnotation(removeAnno);
					if(isTV_Mode3) {
	                    if(removeAnno instanceof LevelLineAnnotation) {
	                    	ETCombinedDomainXYPlot plot = chartDataPanel.getCombinedPlot();
	                    	updateRangeAxisAccrodingLevelLine(plot);
	                    }
					}
                }
            }
            return;
        }
        this.chartPanel.setCurrOperationAnnotation(annotation);
        this.chartPanel.repaint();
    }

    private void buildTVBLevelLineAnnotation(final XYPlot subplot, final Object plotAndAreaUnderMouse, final MouseEvent event) {
    	FloatLevelLineEditor.getTvbInstance().saveLastTextIfNotEmpty();
        
        Rectangle2D dataArea = (Rectangle2D) plotAndAreaUnderMouse;
        ValueAxis domainAxis = subplot.getDomainAxis();
        RectangleEdge domainAxisEdge = subplot.getDomainAxisEdge();
        ValueAxis rangeAxis = subplot.getRangeAxis();
        RectangleEdge rangeAxisEdge = subplot.getRangeAxisEdge();
        Point2D point2D = chartPanel.translateScreenToJava2D(new Point(event.getX(), event.getY()));
        final double curX = domainAxis.java2DToValue(point2D.getX(), dataArea, domainAxisEdge);
        final double curY = rangeAxis.java2DToValue(point2D.getY(), dataArea, rangeAxisEdge);
        PropertyChangeListener textEditListener = new PropertyChangeListener() {

            public void propertyChange(PropertyChangeEvent evt) {
                if ("HIDE".equals(evt.getOldValue())) {
                    return;
                } else if ("Refresh".equals(evt.getOldValue())) {
                	;// evt.getPropertyName()
                    return;
                }
                
                FloatLevelLineEditor editor = FloatLevelLineEditor.getTvbInstance();
                String text = editor.getText();
                
                if (text != null && text.trim().length() > 0) {
                    Color c = editor.getTextForeground();
                    Color bg = editor.getTextBackground();
                    Font font = editor.getTextFont();
                    XYTextAnnotation annotation = new XYTextAnnotation(text, curX, curY);
                    annotation.setFont(font);
                    annotation.setTextAnchor(TextAnchor.TOP_LEFT);
                    annotation.setPaint(c);
                    annotation.setBackgroundPaint(bg);
                    annotation.setURL(subplot + " XYText: (" + curX + ", " + curY + ") :" + text);
                    annotation.setToolTipText(XYTextAnnotation.getClassID());
                    subplot.addAnnotation(annotation);
                    chartDataPanel.repaintChart();
                    chartPanel.repaint();
                    editor.hideEditor();
                }
            }
        };
        
        FloatLevelLineEditor.getTvbInstance().setRange(dataArea);
        EditorToolInfo editorInfo = chartDataPanel.getEdtiorToolInfo();
//        if(this.isTV_Mode3) {
//        	editorInfo.setFgColor(new Color(255,247,52));
//        }
    	StyleBean style = StyleBean.getDrawCfg(LevelLineAnnotation.getClassID(), ResManager.DARK_COLOR_STYLE);
    	if(style != null) {
    		Color colorLevel = (Color)style.paint;
    		// Color colorText = (Color)style.bgOrFill;
    		BasicStroke stroke  = style.stroke;
            editorInfo.setStoke(stroke);
            editorInfo.setFgColor(colorLevel);
    	}

        
        
        FloatLevelLineEditor.getTvbInstance().showEditorByConfig(this.chartPanel, event.getX(), event.getY(),
                                                            textEditListener, editorInfo);
        
        // ETChartPanel chartPanel = null;
        

    }
    
    public void updateRangeAxisAccrodingLevelLine(final ETCombinedDomainXYPlot subplot) {
    	ValueAxis rangeAxis = subplot.getRangeAxis();
    	if(rangeAxis instanceof NumberAxis) { // ETNumberAxis
    		NumberAxis axis = (NumberAxis) rangeAxis;
    		axis.configure();
    	}
    	
    	if(subplot instanceof ETCombinedDomainXYPlot) {
    		ETCombinedDomainXYPlot plot = (ETCombinedDomainXYPlot)subplot;
    		plot.setFixedRangeVlue();
    	}
    	// ETCombinedDomainXYPlot
    }
	
    private void saveStyle() {
    	if(ChartMouseListener.this.anno instanceof EllipseAnnotation) {
    		EllipseAnnotation anno = ((EllipseAnnotation)ChartMouseListener.this.anno);
    		if(isTV_Mode3) {
    			StyleBean style = anno.getStyle();
    			StyleBean.saveStyle(style);
    		}
    	}
    }
    
    private void showEditor4EllipseAnnotation(final XYPlot subplot, final Object plotAndAreaUnderMouse, final MouseEvent event,
    		final EllipseAnnotation anno) {
    	
    	FloatEllipseAnnotationEditor.getTvbInstance().saveLastTextIfNotEmpty();
        
        Rectangle2D dataArea = (Rectangle2D) plotAndAreaUnderMouse;
        ValueAxis domainAxis = subplot.getDomainAxis();
        RectangleEdge domainAxisEdge = subplot.getDomainAxisEdge();
        ValueAxis rangeAxis = subplot.getRangeAxis();
        RectangleEdge rangeAxisEdge = subplot.getRangeAxisEdge();
        Point2D point2D = chartPanel.translateScreenToJava2D(new Point(event.getX(), event.getY()));
        final double curX = domainAxis.java2DToValue(point2D.getX(), dataArea, domainAxisEdge);
        final double curY = rangeAxis.java2DToValue(point2D.getY(), dataArea, rangeAxisEdge);
        
        PropertyChangeListener textEditListener = new PropertyChangeListener() {

            public void propertyChange(PropertyChangeEvent evt) {
            	
                if ("HIDE".equals(evt.getOldValue())) {
                    return;
                } else if ("Refresh".equals(evt.getOldValue())) {
                    return;
                }
                
  
                
                if(evt.getOldValue().equals(TextStyleEditor.KEY_Background)) {
                	Color clr = (Color) evt.getNewValue();
                	if(ChartMouseListener.this.anno instanceof EllipseAnnotation) {
                		EllipseAnnotation anno = ((EllipseAnnotation)ChartMouseListener.this.anno);
                		if(clr != null) {
                			// clr = new Color(clr.getRed(), clr.getGreen(), clr.getBlue(), 128);//128
                			// this(x1, y1, x2, y2, new BasicStroke(1.0f), new Color(254, 66, 66), new Color(254, 66, 66, 128));
                		}
                		anno.setBgPaint(clr);
                		
                	}
                	
                    chartDataPanel.repaintChart();
                    chartPanel.repaint();
                    saveStyle();
                	return;
                } else if(evt.getOldValue().equals(TextStyleEditor.KEY_Foreground)) {
                	Color clr = (Color) evt.getNewValue();
                	if(ChartMouseListener.this.anno instanceof EllipseAnnotation) {
                		EllipseAnnotation anno = ((EllipseAnnotation)ChartMouseListener.this.anno);
                		
                		anno.setPaint(clr);
                		
                	}
                	
                    chartDataPanel.repaintChart();
                    chartPanel.repaint();
                    saveStyle();
                    
                	return;
                } else if(evt.getOldValue().equals(TextStyleEditor.KEY_Value)) {
                	return;
                } else if(evt.getOldValue().equals(TextStyleEditor.KEY_LineStyle)) {
                	
                	BasicStroke stroke = (BasicStroke) evt.getNewValue();
                	ChartMouseListener.this.anno.setStroke(stroke);
                    chartDataPanel.repaintChart();
                    chartPanel.repaint();
                    saveStyle();
                	return;
                }
                
                FloatLevelLineEditor editor = FloatLevelLineEditor.getTvbInstance();
                String text = editor.getText();
                
                if (text != null && text.trim().length() > 0) {
                    Color c = editor.getTextForeground();
                    Color bg = editor.getTextBackground();
                    Font font = editor.getTextFont();
                    XYTextAnnotation annotation = new XYTextAnnotation(text, curX, curY);
                    annotation.setFont(font);
                    annotation.setTextAnchor(TextAnchor.TOP_LEFT);
                    annotation.setPaint(c);
                    annotation.setBackgroundPaint(bg);
                    annotation.setURL(subplot + " XYText: (" + curX + ", " + curY + ") :" + text);
                    subplot.addAnnotation(annotation);
                    chartDataPanel.repaintChart();
                    chartPanel.repaint();
                    editor.hideEditor();
                }
            }
        };
        
        FloatEllipseAnnotationEditor.getTvbInstance().setRange(dataArea);

        EditorToolInfo editorInfo = new EditorToolInfo();
        editorInfo.setValue(anno.getY1());
        editorInfo.setStoke(anno.getStroke());
        editorInfo.setFgColor((Color)anno.getPaint());
        editorInfo.setBgColor((Color)anno.getBgPaint());

        FloatEllipseAnnotationEditor.getTvbInstance().showEditorByConfig(this.chartPanel, event.getX(), event.getY(),
                                                            textEditListener, editorInfo);        
        

    }
    
    private void showEditor4LevelLineAnnotation(final XYPlot subplot, final Object plotAndAreaUnderMouse, final MouseEvent event,
    		final LevelLineAnnotation anno) {
    	FloatLevelLineEditor.getTvbInstance().saveLastTextIfNotEmpty();
        
        Rectangle2D dataArea = (Rectangle2D) plotAndAreaUnderMouse;
        ValueAxis domainAxis = subplot.getDomainAxis();
        RectangleEdge domainAxisEdge = subplot.getDomainAxisEdge();
        ValueAxis rangeAxis = subplot.getRangeAxis();
        RectangleEdge rangeAxisEdge = subplot.getRangeAxisEdge();
        Point2D point2D = chartPanel.translateScreenToJava2D(new Point(event.getX(), event.getY()));
        final double curX = domainAxis.java2DToValue(point2D.getX(), dataArea, domainAxisEdge);
        final double curY = rangeAxis.java2DToValue(point2D.getY(), dataArea, rangeAxisEdge);
        
        PropertyChangeListener textEditListener = new PropertyChangeListener() {

            public void propertyChange(PropertyChangeEvent evt) {
            	
                if ("HIDE".equals(evt.getOldValue())) {
                    return;
                } else if ("Refresh".equals(evt.getOldValue())) {
                    return;
                }
                
                if(evt.getOldValue().equals(TextStyleEditor.KEY_Foreground)) {
                	Color clr = (Color) evt.getNewValue();
                	if(ChartMouseListener.this.anno instanceof LevelLineAnnotation) {
                		LevelLineAnnotation level = ((LevelLineAnnotation)ChartMouseListener.this.anno);
                		level.setPaint(clr);
                		if(isTV_Mode3) {
                			level.setTextPaint(clr);
                			StyleBean style = level.getStyle();
                			StyleBean.saveStyle(level.getStyle());
                		}
                		
                	}
                	
                    chartDataPanel.repaintChart();
                    chartPanel.repaint();
                	return;
                } else if(evt.getOldValue().equals(TextStyleEditor.KEY_Value)) {
                	
                	Double value = (Double) evt.getNewValue();
                	ChartMouseListener.this.anno.setY1(value.doubleValue());
                	ChartMouseListener.this.anno.setY2(value.doubleValue());
					if(isTV_Mode3) {
                		ETCombinedDomainXYPlot plot = chartDataPanel.getCombinedPlot();
                		updateRangeAxisAccrodingLevelLine(plot);
					}
                	
                    chartDataPanel.repaintChart();
                    chartPanel.repaint();

                	return;
                } else if(evt.getOldValue().equals(TextStyleEditor.KEY_LineStyle)) {
                	
                	BasicStroke stroke = (BasicStroke) evt.getNewValue();
                	ChartMouseListener.this.anno.setStroke(stroke);
                    chartDataPanel.repaintChart();
                    chartPanel.repaint();
                	if(ChartMouseListener.this.anno instanceof LevelLineAnnotation) {
                		LevelLineAnnotation level = ((LevelLineAnnotation)ChartMouseListener.this.anno);
                		if(isTV_Mode3) {
                			StyleBean style = level.getStyle();
                			StyleBean.saveStyle(level.getStyle());
                		}
                	}
                	return;
                }
                
                FloatLevelLineEditor editor = FloatLevelLineEditor.getTvbInstance();
                String text = editor.getText();
                
                if (text != null && text.trim().length() > 0) {
                    Color c = editor.getTextForeground();
                    Color bg = editor.getTextBackground();
                    Font font = editor.getTextFont();
                    XYTextAnnotation annotation = new XYTextAnnotation(text, curX, curY);
                    annotation.setFont(font);
                    annotation.setTextAnchor(TextAnchor.TOP_LEFT);
                    annotation.setPaint(c);
                    annotation.setBackgroundPaint(bg);
                    annotation.setURL(subplot + " XYText: (" + curX + ", " + curY + ") :" + text);
                    subplot.addAnnotation(annotation);
                    chartDataPanel.repaintChart();
                    chartPanel.repaint();
                    editor.hideEditor();
                }
            }
        };
        
        FloatLevelLineEditor.getTvbInstance().setRange(dataArea);
        //EditorToolInfo editorInfo = chartDataPanel.getEdtiorToolInfo();
        EditorToolInfo editorInfo = new EditorToolInfo();
        editorInfo.setValue(anno.getY1());
        editorInfo.setStoke(anno.getStroke());
        editorInfo.setFgColor((Color)anno.getPaint());
        editorInfo.setDp(anno.getDp());
        
        FloatLevelLineEditor.getTvbInstance().showEditorByConfig(this.chartPanel, event.getX(), event.getY(),
                                                            textEditListener, editorInfo);
        
        // ETChartPanel chartPanel = null;
        

    }
    
    // compatiable for old code.
    private void buildTVBTextAnnotation(final XYPlot subplot, final Object plotAndAreaUnderMouse, final MouseEvent event) {
    	final XYTextAnnotation annotation = null;
    	
    	buildTVBTextAnnotation(subplot, plotAndAreaUnderMouse, event, annotation);
    }
    
    private void buildTVBTextAnnotation(final XYPlot subplot, final Object plotAndAreaUnderMouse, final MouseEvent event, final XYTextAnnotation annotation) {
        FloatTextEditor.getTvbInstance().saveLastTextIfNotEmpty();
        Rectangle2D dataArea = (Rectangle2D) plotAndAreaUnderMouse;
        ValueAxis domainAxis = subplot.getDomainAxis();
        RectangleEdge domainAxisEdge = subplot.getDomainAxisEdge();
        ValueAxis rangeAxis = subplot.getRangeAxis();
        RectangleEdge rangeAxisEdge = subplot.getRangeAxisEdge();
        Point2D point2D = chartPanel.translateScreenToJava2D(new Point(event.getX(), event.getY()));
        final double curX = domainAxis.java2DToValue(point2D.getX(), dataArea, domainAxisEdge);
        final double curY = rangeAxis.java2DToValue(point2D.getY(), dataArea, rangeAxisEdge);
        final String text_original = (annotation == null? "" : annotation.getText()); 

        PropertyChangeListener textEditListener = new PropertyChangeListener() {

            public void propertyChange(PropertyChangeEvent evt) {
                if ("HIDE".equals(evt.getOldValue())) {
                	if(annotation != null && text_original != null && text_original.length() > 0) {
                		// annotation.setText(text_original);
                		annotation.setEditing(false);
                        chartDataPanel.repaintChart();
                        chartPanel.repaint();
                	}
                    return;
                }
                FloatTextEditor editor = FloatTextEditor.getTvbInstance();
                String text = editor.getText();
                if (text != null && text.trim().length() > 0) {
                    Color c = editor.getTextForeground();
                    if(c== null ) {
                    	c= Color.GREEN;
                    }
                    Color bg = editor.getTextBackground();
                    Font font = editor.getTextFont();
                    if(annotation == null) {
                    	XYTextAnnotation annotation_new = new XYTextAnnotation(text, curX, curY);
                        annotation_new.setFont(font);
                        annotation_new.setTextAnchor(TextAnchor.TOP_LEFT);
                        annotation_new.setPaint(c);
                        annotation_new.setBackgroundPaint(bg);
                        annotation_new.setURL(subplot + " XYText: (" + curX + ", " + curY + ") :" + text);
                        annotation_new.setToolTipText(XYTextAnnotation.getClassID());
                        subplot.addAnnotation(annotation_new);
                    } else {
                    //	XYTextAnnotation annotation_new = new XYTextAnnotation(text, curX, curY);
                    	annotation.setText(text);
                    	annotation.setEditing(false);
                    	annotation.setFont(font);
                    	annotation.setTextAnchor(TextAnchor.TOP_LEFT);
                    	annotation.setPaint(c);
                    	annotation.setBackgroundPaint(bg);
                    	annotation.setURL(subplot + " XYText: (" + curX + ", " + curY + ") :" + text);
                        //subplot.addAnnotation(annotation_new);
                    }
                    chartDataPanel.repaintChart();
                    chartPanel.repaint();
                    editor.hideEditorOnly();
                }
            }
        };
        
        
        FloatTextEditor.getTvbInstance().setRange(dataArea);
        EditorToolInfo editorInfo = chartDataPanel.getEdtiorToolInfo();
        editorInfo.setAnno(annotation); // restore the anno properties to config.  
        int x = event.getX();
        int y = event.getY();
        if(annotation != null) {
        	editorInfo.setShowText(annotation.getText());
        	x = (int)annotation.getX1();
        	y = (int)annotation.getY1();
            double curX_temp = domainAxis.valueToJava2D(annotation.getX1(), dataArea, domainAxisEdge);
            double curY_temp = rangeAxis.valueToJava2D(annotation.getY1(), dataArea, rangeAxisEdge);
            Point p = chartPanel.translateJava2DToScreen(new Point2D.Double(curX_temp, curY_temp));
            x = p.x;
            y = p.y;
        }
       
        if(annotation != null) {
        	//annotation.setText("");
        	annotation.setEditing(true);
            chartDataPanel.repaintChart();
            chartPanel.repaint();
        }
        
        FloatTextEditor.getTvbInstance().showEditorByConfig(this.chartPanel, x, y,
                                                            textEditListener, editorInfo);
        
    }

    
    private static AbstractXYAnnotation findAnnotationByEntity(XYPlot plot, XYAnnotationEntity entity) {
        AbstractXYAnnotation annotation = null;
        Iterator annotations = plot.getAnnotations().iterator();
        while (annotations.hasNext()) {
            annotation = (AbstractXYAnnotation) annotations.next();
            if (ObjectUtilities.equal(entity.getToolTipText(), annotation.getToolTipText())
                    && ObjectUtilities.equal(entity.getURLText(), annotation.getURL())) {
                return annotation;
            }
        }
        return null;
    }

    public void mouseReleased(MouseEvent e) {
        if (this.currentOperation == CombinedToolMenuPanel.DRAGGED_ZOOM_IN_SELECTED) {
            draggedZoomIn(e);
        }
        
        if(this.currentOperation == CombinedToolMenuPanel.EDITOR_POINT) {
        	disableHighLight(e);
        }

		if(isTV_Mode3) {
	        if(this.currentOperation == CombinedToolMenuPanel.EDITOR_REMOVE_LINE
	        		||this.currentOperation == CombinedToolMenuPanel.EDITOR_CLEAR_ALL) {
	        	ETCombinedDomainXYPlot plot = chartDataPanel.getCombinedPlot();
	        	updateRangeAxisAccrodingLevelLine(plot);
	        }        		
		}
        
        clearData();
    }


    public void disableHighLight(MouseEvent e) {
    	
        ChartEntity chartEntity = getChartEntityUnderPoint(e.getPoint());
        if (!(chartEntity instanceof XYAnnotationEntity)) {
            this.chartPanel.clearAnnotationParameter();
            return;
        }
        
        Object[] plotAndAreaUnderMouse = getPlotAndAreaUnderPoint(e.getPoint());
        if (plotAndAreaUnderMouse == null || plotAndAreaUnderMouse[0] == this.combinedPlot) {
            return;
        }
        
        this.chartPanel.setPlotAndAreaUnderMouse(plotAndAreaUnderMouse);
        XYPlot plot = (XYPlot) plotAndAreaUnderMouse[0];
        
        Iterator annotations = plot.getAnnotations().iterator();
        while (annotations.hasNext()) {
        	BaseXYAnnotation annotation = (BaseXYAnnotation) annotations.next();
        	
            if(annotation instanceof LevelLineAnnotation) {
            	LevelLineAnnotation level = (LevelLineAnnotation)annotation;
            	level.setHightStroke(null);
            }
        }
    }
    
    private void clearData() {
        pressPoint = null;
        pressStartPoint = null;
        pressEndPoint = null;
        pressOffsetPoint = null;
        this.chartDataPanel.repaintChart();
        if (this.currentOperation == CombinedToolMenuPanel.EDITOR_POINT && pointAnnotation != null) {
        	if(!(pointAnnotation instanceof LevelLineAnnotation) || !isTV_Mode3) {
        		this.curEditPlot.addAnnotation(pointAnnotation);
        	}
            this.pointAnnotation = null;
        }
    	if (this.currentOperation != CombinedToolMenuPanel.EDITOR_REMOVE_LINE
    			&& this.currentOperation != CombinedToolMenuPanel.VALUE_CURSOR 
    			&& this.currentOperation != CombinedToolMenuPanel.RECORD_SELECTOR
    			&& this.currentOperation != CombinedToolMenuPanel.HAND
    			&& this.currentOperation != CombinedToolMenuPanel.NONE
    			&& this.currentOperation != CombinedToolMenuPanel.DRAGGED_ZOOM_IN_SELECTED
    			&& this.currentOperation != CombinedToolMenuPanel.EDITOR_POINT) {
    		 outerScreen.clearPointButton();   // cancle the continue draw...
    	}
        
        if (chartPanel != null) {
            this.chartPanel.clearAnnotationParameter();
            chartPanel.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
        }
    }

    private void draggedZoomIn(MouseEvent e) {
        if (this.dataset == null) {
            return;
        }
        Object[] mainPlotAndArea = getMainPlotAndArea();
        Rectangle2D mainDataArea = (Rectangle2D) mainPlotAndArea[1];
        int prevDx = pressPoint.x;
        if (!mainDataArea.contains(pressPoint)) {
            clearDirtyDraw();
            return;
        }
        int curDx = e.getPoint().x;
        curDx = (int) Math.min(curDx, mainDataArea.getMaxX());
        if (curDx <= prevDx) {
            clearDirtyDraw();
            return;
        }
        ValueAxis domainAxis = this.combinedPlot.getDomainAxis();
        RectangleEdge domainAxisEdge = this.combinedPlot.getMainPlot().getDomainAxisEdge();
        Point2D point2D = chartPanel.translateScreenToJava2D(new Point(prevDx, e.getY()));
        double preX = domainAxis.java2DToValue(point2D.getX(), mainDataArea, domainAxisEdge);
        point2D = chartPanel.translateScreenToJava2D(new Point(curDx, e.getY()));
        double curX = domainAxis.java2DToValue(point2D.getX(), mainDataArea, domainAxisEdge);
        int preIndex = closeTimeIndexInDataset((long) preX);
        int curIndex = closeTimeIndexInDataset((long) curX);
        if (curIndex - preIndex <= MIN_VISIBLE_UNIT_COUNT) {
            clearDirtyDraw();
            return;
        }
        this.chartDataPanel.moveVisibleRange(preIndex + 1, curIndex);
    }

    public void mouseClicked(final MouseEvent e) {
        if (CombinedToolMenuPanel.EDITOR_REMOVE_LINE == this.currentOperation) {
            deletSelectedAnnotation(e);
        } else if (CombinedToolMenuPanel.DRAGGED_ZOOM_IN_SELECTED == this.currentOperation && e.getClickCount() == 2) {
            this.chartDataPanel.setVisibleLengthToPref();
        }
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                ChartEntity entity = getChartEntityUnderPoint(e.getPoint());
                if (entity instanceof ButtonEntity) {
                    ButtonEntity buttonEntity = (ButtonEntity) entity;
                    Object parent = buttonEntity.getButton().getParent();
                    if (parent instanceof XYPlot) {
                        processPlotButtonClicked(buttonEntity.getButton());
                    }
                }
            }
        });
    }

    private void processPlotButtonClicked(ChartButton button) {
        Object parent = button.getParent();
        if (!(parent instanceof XYPlot)) {
            return;
        }
        XYPlot subplot = (XYPlot) parent;
        int i = this.combinedPlot.getSubplots().indexOf(subplot);
        if (i < 0) {
            return;
        }
        if (ETXYPlot.EDIT_PLOT_ACTION.equals(button.getAction())) {
            return;
        }
        if (ETXYPlot.UP_PLOT_ACTION.equals(button.getAction())) {
            this.combinedPlot.moveUpPlot(subplot);
            this.chartDataPanel.moveUpPlot(i);
        }

        if (ETXYPlot.DOWN_PLOT_ACTION.equals(button.getAction())) {
            this.combinedPlot.moveDownPlot(subplot);
            this.chartDataPanel.moveDownPlot(i);
        }

        if (ETXYPlot.CLOSE_PLOT_ACTION.equals(button.getAction())) {
            this.combinedPlot.remove(subplot);
            this.chartDataPanel.removePlot(i);
        }
        this.chartDataPanel.repaintChart();
    }

    public void mouseEntered(MouseEvent e) {

    }

    public void mouseExited(MouseEvent e) {
        super.initData();
        switch (currentOperation) {
        case CombinedToolMenuPanel.EDITOR_HORIZONTAL_LINE:
            this.chartPanel.setLevelLineView(null);
            break;
        }
    }

}
