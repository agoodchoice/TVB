package com.etnet.ui.chart.commchart.panel.composite.action;

import java.awt.Color;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

import org.jfree.chart.annotations.AbstractXYAnnotation;
import org.jfree.chart.annotations.BaseXYAnnotation;
import org.jfree.chart.annotations.XYTextAnnotation;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.entity.ChartEntity;
import org.jfree.chart.entity.XYAnnotationEntity;
import org.jfree.chart.plot.XYPlot;
import org.jfree.ui.RectangleEdge;

import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.ArrowLineAnnotation;
import com.etnet.ui.chart.ETLineAnnotation;
import com.etnet.ui.chart.EllipseAnnotation;
import com.etnet.ui.chart.LevelLineAnnotation;
import com.etnet.ui.chart.ParallelLineAnnotation;
import com.etnet.ui.chart.commchart.bean.ChartDataUtil;
import com.etnet.ui.chart.commchart.panel.ITransMsgToOuterScreen;
import com.etnet.ui.chart.commchart.panel.composite.CombinedChartDataPanel;
import com.etnet.ui.chart.commchart.panel.composite.CombinedToolMenuPanel;
import com.etnet.ui.chart.drawtools.FloatLevelLineEditor;
import com.etnet.ui.chart.drawtools.StyleBean;
import com.etnet.ui.chart.tvchart.TVBaseHeaderPanel;

public class ChartMouseMotionListener extends MouseAction implements MouseMotionListener {

    public static final int parallel2DGap = 8;
    private LevelLineAnnotation annotation = null;
    ITransMsgToOuterScreen outerScreen = null;
    public ChartMouseMotionListener(CombinedChartDataPanel chartDataPanel, ITransMsgToOuterScreen outerScreen, boolean isTV_Mode3) {
        super(chartDataPanel, isTV_Mode3);
        this.outerScreen = outerScreen;
    }
	
    public ChartMouseMotionListener(CombinedChartDataPanel chartDataPanel) {
        this(chartDataPanel, null, false);
    }
	
    public void mouseDragged(MouseEvent e) {
    	boolean isInLegendArea = false;
    	if(outerScreen != null ) {
    		isInLegendArea = outerScreen.isInLegendArea(e.getPoint());
    		if(isInLegendArea) {
    			this.chartPanel.setCurrOperationAnnotation(null);
    	        this.chartPanel.repaint();
    			return;
    		}
    	}
    	
    	super.initData();
        processDraggedEvent(e);
        switch (currentOperation) {
        case CombinedToolMenuPanel.EDITOR_POINT:
            handleEditorPointDragged(e);
            break;
        case CombinedToolMenuPanel.EDITOR_DRAW_LINE:
        case CombinedToolMenuPanel.EDITOR_ELLIPSE:
        case CombinedToolMenuPanel.EDITOR_PARALLE_LINE:
        case CombinedToolMenuPanel.EDITOR_HORIZONTAL_LINE:
        case CombinedToolMenuPanel.EDITOR_TEXT:
        case CombinedToolMenuPanel.EDITOR_TREND_LINE:
            handleEditorMouseDragged(e);
            break;
        case CombinedToolMenuPanel.DRAGGED_ZOOM_IN_SELECTED: {
            int x1 = pressPoint.x;
            int x2 = e.getPoint().x;
            x2 = (int) Math.min(x2, mainPlotArea.getMaxX());
            if (x2 <= x1) {
                return;
            }
            if (!mainPlotArea.contains(pressPoint)) {
                return;
            }
            Rectangle2D zoomArea = new Rectangle2D.Double(x1, mainPlotArea.getMinY(), x2 - x1, mainPlotArea.getHeight());
            this.chartPanel.setZoomArea(zoomArea);
            this.chartPanel.repaint();
            clearDirtyDraw();
            break;
        }
        }
    }

    private void drawLevelLineView(MouseEvent e) {
    	if(!FloatLevelLineEditor.getTvbInstance().isHide()) {
    		return;
    	}
    	
        Object[] plotAndAreaUnderMouse = getPlotAndAreaUnderPoint(e.getPoint());
        if (plotAndAreaUnderMouse == null || plotAndAreaUnderMouse[0] == this.combinedPlot) {
            return;
        }
        this.chartPanel.setPlotAndAreaUnderMouse(plotAndAreaUnderMouse);
        XYPlot curEditPlot = (XYPlot) plotAndAreaUnderMouse[0];
        ValueAxis rangeAxis = curEditPlot.getRangeAxis();
        RectangleEdge rangeAxisEdge = curEditPlot.getRangeAxisEdge();
        Rectangle2D dataArea = (Rectangle2D) plotAndAreaUnderMouse[1];
        double[] adsorbPoint = getKlineAdsorbPoint4Config(e.getPoint(), curEditPlot, dataArea, domainAxis,
                                                          domainAxisEdge);
        double y;
        if (adsorbPoint[0] == e.getPoint().getX() && adsorbPoint[1] == e.getPoint().getY()) {
            y = rangeAxis.java2DToValue(adsorbPoint[1], dataArea, rangeAxisEdge);
            if (y > 1000 && (rangeAxis.getUpperBound() - rangeAxis.getLowerBound() > 100)) {
                // y = Long.parseLong(intFormat.format(y));
                y = Long.parseLong(intFormat.format(y / 10)) * 10;
            }
        } else {
            y = rangeAxis.java2DToValue(adsorbPoint[1], dataArea, rangeAxisEdge);
        }
        
        
        

    	
    	Color colorLevel = this.model.getColorLevel();
    	Color colorText = this.model.getColorTextItem();
    	// Stroke stroke = dashStroke;
    	if(this.isTV_Mode3) {
    		colorText = colorLevel;
    	}
    	
    	// getDrawCfg

    	StyleBean style = StyleBean.getDrawCfg(LevelLineAnnotation.getClassID(), ResManager.DARK_COLOR_STYLE);
    	if(style != null) {
    		if(style.paint != null) {
    			colorLevel = (Color)style.paint;
    		}
    		
    		if(style.bgOrFill != null) {
    			colorText = (Color)style.bgOrFill;
    		}
    		
//    		if(style.stroke != null) {
//    			stroke = style.stroke;
//    		}
    		
    	}
    	
    	
    	
        if (annotation == null) {
        
        	 
        	 annotation= (LevelLineAnnotation)chartPanel.getCurrOperationAnnotation();
        	 if(annotation == null) {
        		 String code = this.chartDataPanel.getCode();
        		 int dp = TVBaseHeaderPanel.getDecimal(code);
        		 annotation = new LevelLineAnnotation(0, y, dashStroke, this.model.getColorLevel(), model.getColorTextItem(), dp, this.isTV_Mode3);
        	 }
        } else {
        
            annotation.setY1(y);
            
   		 	String code = this.chartDataPanel.getCode();
   		 	int dp = TVBaseHeaderPanel.getDecimal(code);
   		 	annotation.setDp(dp);
   		 	
            if(!this.isTV_Mode3) {
            	annotation.setPaint(this.model.getColorLevel());
            	annotation.setTextPaint(this.model.getColorTextItem());
            } else {
            	annotation.setPaint(colorLevel);
            	annotation.setTextPaint(colorText);

            }
        }
        
        // StyleBean.saveSteyle(annotation.getStyle());
        
        chartPanel.setLevelLineView(annotation);
    }

    private void handleEditorPointDragged(MouseEvent e) {
        if (this.chartPanel.getCurrOperationAnnotation() == null || pressPoint == null || pressStartPoint == null
                || pressEndPoint == null) {
            return;
        }
        Object[] plotAndAreaUnderMouse = this.chartPanel.getPlotAndAreaUnderMouse();
        XYPlot curEditPlot = (XYPlot) plotAndAreaUnderMouse[0];
        Rectangle2D drawArea = (Rectangle2D) plotAndAreaUnderMouse[1];
        ValueAxis domainAxis = curEditPlot.getDomainAxis();
        RectangleEdge domainAxisEdge = curEditPlot.getDomainAxisEdge();
        ValueAxis rangeAxis = curEditPlot.getRangeAxis();
        RectangleEdge rangeAxisEdge = curEditPlot.getRangeAxisEdge();
        BaseXYAnnotation pointAnnotation = this.chartPanel.getCurrOperationAnnotation();
        Point point2D2 = new Point((int) (e.getX() - MouseAction.pressPoint.getX()),
                (int) (e.getY() - MouseAction.pressPoint.getY()));

        double x1 = MouseAction.pressStartPoint.x + point2D2.getX();
        double y1 = MouseAction.pressStartPoint.y + point2D2.getY();
        double x2 = MouseAction.pressEndPoint.x + point2D2.getX();
        double y2 = MouseAction.pressEndPoint.y + point2D2.getY();
        double point1XValue = domainAxis.java2DToValue(x1, drawArea, domainAxisEdge);
        double point1YValue = rangeAxis.java2DToValue(y1, drawArea, rangeAxisEdge);  //this one.
        
        double point2XValue = domainAxis.java2DToValue(x2, drawArea, domainAxisEdge);
        double point2YValue = rangeAxis.java2DToValue(y2, drawArea, rangeAxisEdge);

        if (pointAnnotation instanceof ETLineAnnotation || pointAnnotation instanceof ArrowLineAnnotation
        		|| pointAnnotation instanceof EllipseAnnotation) {
            if (!this.chartPanel.isMoveStartPoint() && !this.chartPanel.isMoveEndPoint()) {
                pointAnnotation.setX1(point1XValue);
                pointAnnotation.setY1(point1YValue);
                pointAnnotation.setX2(point2XValue);
                pointAnnotation.setY2(point2YValue);
            } else if (this.chartPanel.isMoveStartPoint()) {
                pointAnnotation.setX1(point1XValue);
                pointAnnotation.setY1(point1YValue);
            } else if (this.chartPanel.isMoveEndPoint()) {
                pointAnnotation.setX2(point2XValue);
                pointAnnotation.setY2(point2YValue);
            }
        } else if (pointAnnotation instanceof LevelLineAnnotation) {
            LevelLineAnnotation annotation = (LevelLineAnnotation) pointAnnotation;
            
            if (point1YValue > 1000 && (rangeAxis.getUpperBound() - rangeAxis.getLowerBound() > 100 )) {
                 point1YValue = Long.parseLong(intFormat.format(point1YValue));
                 point1YValue = Long.parseLong(intFormat.format(point1YValue / 10)) * 10;
            }
            
            // annotation.setY1(point1YValue);///  this line.
            
//            if(Math.abs(point2D2.x) > Math.abs(point2D2.y)) {
//            	this.chartPanel.setMoveStartPoint(true);
//            } else {
//            	this.chartPanel.setMoveStartPoint(false);
//            }
            
            if (this.chartPanel.isMoveStartPoint()) {
                double j2DX1 = (double ) drawArea.getMinX();
                double j2DX2 = (double ) drawArea.getMaxX();
                if (j2DX1 == j2DX2) {
                    return;
                }
                double leftsideOffset_original = annotation.getLeftsideOffset();
                // yes. we should use this below  value. not above value
                leftsideOffset_original = this.chartPanel.getLeftsideOffset();
                
                double x_old =  j2DX1 + (j2DX2 - j2DX1) * leftsideOffset_original;
                double x_new =  x_old + point2D2.getX();
                
                double leftsideOffset_new = (x_new - j2DX1) / (j2DX2 - j2DX1);
                if(leftsideOffset_new < 0) {
                	leftsideOffset_new = 0;
                }
                
                if(leftsideOffset_new > 1.0) {
                	leftsideOffset_new = 1.0;
                }
                // we need to set below value, because we need to draw it realtime. 
                
                if(isTV_Mode3) {
                	annotation.setLeftsideOffset(leftsideOffset_new);
                }
            } else {
//                double Y1 = (double ) drawArea.getMinY();
//                double Y2 = (double ) drawArea.getMaxY();
                
                
				if(isTV_Mode3) {
					double range = (rangeAxis.getUpperBound() - rangeAxis.getLowerBound() )* 0.03;
	                if(point1YValue > rangeAxis.getLowerBound() + range && point1YValue < rangeAxis.getUpperBound() - range) {
	                	annotation.setY1(point1YValue);
	                }
				} else {
				    annotation.setY1(point1YValue);
				}
            }
        } else if (pointAnnotation instanceof ParallelLineAnnotation) {
            ParallelLineAnnotation annotation = (ParallelLineAnnotation) pointAnnotation;
            if (this.chartPanel.isMoveStartPoint()) {
                annotation.setX1(point1XValue);
                annotation.setY1(point1YValue);
            } else if (this.chartPanel.isMoveEndPoint()) {
                annotation.setX2(point2XValue);
                annotation.setY2(point2YValue);
            } else {
                if (this.chartPanel.isMoveParallelSecond()) {
                    double offsetX = (pressOffsetPoint.x + point2D2.getX());
                    double offsetY = (pressOffsetPoint.y + point2D2.getY());
                    annotation.setXOffset(offsetX);
                    annotation.setYOffset(offsetY);
                } else {
                    double offsetX = (pressOffsetPoint.x - point2D2.getX());
                    double offsetY = (pressOffsetPoint.y - point2D2.getY());
                    annotation.setX1(point1XValue);
                    annotation.setY1(point1YValue);
                    annotation.setX2(point2XValue);
                    annotation.setY2(point2YValue);
                    annotation.setXOffset(offsetX);
                    annotation.setYOffset(offsetY);
                }
            }
        } else if (pointAnnotation instanceof XYTextAnnotation) {
        	XYTextAnnotation anno = (XYTextAnnotation) pointAnnotation;
			if(isTV_Mode3) {
				Rectangle rect = anno.getRectangle();
				if(rect != null) {
						double y1_Limit = rangeAxis.java2DToValue(y1 + rect.height, drawArea, rangeAxisEdge);  //this one.
						double x1_Limit = domainAxis.java2DToValue(x1 + rect.width, drawArea, domainAxisEdge);
						if(y1_Limit > rangeAxis.getLowerBound() && point1YValue < rangeAxis.getUpperBound() ) {
							if(x1_Limit < domainAxis.getUpperBound() && point1XValue > domainAxis.getLowerBound()) {
								anno.setY1(point1YValue);
								anno.setX1(point1XValue);
							}
						}
				}
			} else {
        		pointAnnotation.setX1(point1XValue);
        		pointAnnotation.setY1(point1YValue);
			}
        }
        this.chartPanel.repaint();
    }

    // Added Approximation by Rocky
    private void handleEditorMouseDragged(MouseEvent e) {
        if (this.chartPanel.getCurrOperationAnnotation() == null) {
            return;
        }
        Object[] plotAndAreaUnderMouse = this.chartPanel.getPlotAndAreaUnderMouse();
        XYPlot curEditPlot = (XYPlot) plotAndAreaUnderMouse[0];
        Rectangle2D drawArea = (Rectangle2D) plotAndAreaUnderMouse[1];
        AbstractXYAnnotation annotation = this.chartPanel.getCurrOperationAnnotation();
        ValueAxis domainAxis = curEditPlot.getDomainAxis();
        RectangleEdge domainAxisEdge = curEditPlot.getDomainAxisEdge();
        ValueAxis rangeAxis = curEditPlot.getRangeAxis();
        RectangleEdge rangeAxisEdge = curEditPlot.getRangeAxisEdge();

        // default mouse event point without Approximation
        double mouseX = e.getX();
        double mouseY = e.getY();

        // enhancement mouse event point with Approximation
        double[] adsorbPoint = getKlineAdsorbPoint4Config(e.getPoint(), curEditPlot, drawArea, domainAxis,
                                                          domainAxisEdge);
        mouseX = (int) adsorbPoint[0];
        mouseY = (int) adsorbPoint[1];

        // Point2D point2D2 = chartPanel.translateScreenToJava2D(new Point((int) e.getX(), (int) e.getY()));
        Point2D point2D2 = chartPanel.translateScreenToJava2D(new Point((int) mouseX, (int) mouseY));
        double point2XValue = domainAxis.java2DToValue(point2D2.getX(), drawArea, domainAxisEdge);
        double point2YValue = rangeAxis.java2DToValue(point2D2.getY(), drawArea, rangeAxisEdge);
        if (annotation instanceof ETLineAnnotation) {
            ((ETLineAnnotation) annotation).setX2(point2XValue);
            ((ETLineAnnotation) annotation).setY2(point2YValue);
        } else if (annotation instanceof EllipseAnnotation) {
            ((EllipseAnnotation) annotation).setX2(point2XValue);
            ((EllipseAnnotation) annotation).setY2(point2YValue);
       
            
        }  else if (annotation instanceof ArrowLineAnnotation) {
            ((ArrowLineAnnotation) annotation).setX2(point2XValue);
            ((ArrowLineAnnotation) annotation).setY2(point2YValue);
   
        } else if (annotation instanceof LevelLineAnnotation) {
            ((LevelLineAnnotation) annotation).setX2(point2XValue);
            ((LevelLineAnnotation) annotation).setY2(point2YValue);
        } else if (annotation instanceof ParallelLineAnnotation) {
            ((ParallelLineAnnotation) annotation).setX2(point2XValue);
            ((ParallelLineAnnotation) annotation).setY2(point2YValue);
            double x = (float) domainAxis.valueToJava2D(((ParallelLineAnnotation) annotation).getX1(), drawArea,
                                                        domainAxisEdge);
            double y = (float) rangeAxis.valueToJava2D(((ParallelLineAnnotation) annotation).getY1(), drawArea,
                                                       rangeAxisEdge);
            double[] pleOffset = ChartDataUtil.calDefaultParallelOffset(x, y, (float) e.getX(), (float) e.getY(),
                                                                        parallel2DGap);
            ((ParallelLineAnnotation) annotation).setXOffset(pleOffset[0]);
            ((ParallelLineAnnotation) annotation).setYOffset(pleOffset[1]);
        } else if (annotation instanceof EllipseAnnotation) {
            ((EllipseAnnotation) annotation).setX2(point2XValue);
            ((EllipseAnnotation) annotation).setY2(point2YValue);
        }
        
        
        
        
        this.chartPanel.repaint();
    }

    public void mouseMoved(MouseEvent e) {
    	boolean isInLegendArea = false;
    	
    	if(outerScreen != null ) {
    		isInLegendArea = outerScreen.isInLegendArea(e.getPoint());
    	}
    	
    	if(isInLegendArea) {
			super.initData();
			this.chartPanel.clearAnnotationParameter();    		
    	} else {
	        super.initData();
	        processMoveEvent(e);
    	}
    }

    private void processMoveEvent(MouseEvent e) {
        switch (currentOperation) {
        case CombinedToolMenuPanel.HAND:
            break;
        case CombinedToolMenuPanel.RECORD_SELECTOR:
            break;
        case CombinedToolMenuPanel.VALUE_CURSOR:
            // handleValueCursorMove(e);
            handleValueCursor(e);
            break;
        case CombinedToolMenuPanel.EDITOR_POINT:
        case CombinedToolMenuPanel.EDITOR_REMOVE_LINE:
            handleEditorMouseMove(e);
            break;
        case CombinedToolMenuPanel.EDITOR_HORIZONTAL_LINE:
            this.drawLevelLineView(e);
            break;
        }

    }

    private void handleEditorMouseMove(MouseEvent e) {
        ChartEntity chartEntity = getChartEntityUnderPoint(e.getPoint());
        
        ChartEntity chartEntity_text = getChartEntityUnderPoint(e.getPoint(), XYTextAnnotation.getClassID());

        if(chartEntity_text != null) {
        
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
        XYPlot subplot = (XYPlot) plotAndAreaUnderMouse[0];
        XYAnnotationEntity annotationEntity = (XYAnnotationEntity) chartEntity;
        BaseXYAnnotation pointAnnotation = ChartDataUtil.findAnnotationByEntity(subplot, annotationEntity);
        this.chartPanel.setCurrOperationAnnotation(pointAnnotation);
        if(pointAnnotation instanceof LevelLineAnnotation) {
        	LevelLineAnnotation level = (LevelLineAnnotation)pointAnnotation;
        	level.setHightStroke(dashStroke);
        }
        this.chartPanel.setHighlight(true);
        this.chartPanel.repaint();
    }

    private void handleValueCursorMove(MouseEvent e) {
        Rectangle2D chartPlotArea = chartPanel.getChartRenderingInfo().getPlotInfo().getDataArea();
        if (!chartPlotArea.contains(e.getPoint())) {
            return;
        }
        int dummyY = (int) (mainPlotArea.getMinY() + mainPlotArea.getHeight() / 2);
        // get domain value
        Point2D point2D = chartPanel.translateScreenToJava2D(new Point(e.getX(), dummyY));
        double curX = domainAxis.java2DToValue(point2D.getX(), mainPlotArea, domainAxisEdge);
        long l = (long) curX;
        // find record
        int i = closeTimeIndexInDataset(l);
        chartDataPanel.refreshChartInfo(i);
        clearDirtyDraw();
    }

    private void processDraggedEvent(MouseEvent e) {
        switch (currentOperation) {
        case CombinedToolMenuPanel.HAND:
            handleHandDrag(e);
            break;
        case CombinedToolMenuPanel.RECORD_SELECTOR:
            handleRecordSelector(e);
            break;
        }
    }

    private void handleHandDrag(MouseEvent e) {
        if (pressPoint == null) {
            pressPoint = e.getPoint();
            return;
        }
        Point2D oldPoint2D = chartPanel.translateScreenToJava2D(pressPoint);
        double oldDomainAxisValue = domainAxis.java2DToValue(oldPoint2D.getX(), mainPlotArea, domainAxisEdge);
        Point2D nowPoint2D = chartPanel.translateScreenToJava2D(e.getPoint());
        double nowDomainAxisValue = domainAxis.java2DToValue(nowPoint2D.getX(), mainPlotArea, domainAxisEdge);
        int dragStartIndex = closeTimeIndexInDataset((long) oldDomainAxisValue);
        int dragEndIndex = closeTimeIndexInDataset((long) nowDomainAxisValue);
        chartDataPanel.getVisibleRangeModel().moveVisibleRange(dragStartIndex - dragEndIndex);
        pressPoint = e.getPoint();
    }
}
