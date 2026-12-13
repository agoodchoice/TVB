package com.etnet.ui.chart;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.ImageIcon;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.event.ChartProgressEvent;
import org.jfree.chart.event.ChartProgressListener;
import org.jfree.chart.plot.ETCombinedDomainXYPlot;
import org.jfree.chart.plot.PlotRenderingInfo;
import org.jfree.chart.plot.XYPlot;

import com.etnet.ui.chart.util.JFChartInfoHelper;

/**
 * Now not consider dragged out the chartpanel and relayout when add or remove plot
 * 
 * @author Shine
 */
public class ChartLayoutAdjustManager extends MouseAdapter implements MouseMotionListener {

    private Cursor dragCursor;

    private ChartLayoutAdjustManager() {
        processListener = new ChartProgressListener() {

            public void chartProgress(ChartProgressEvent event) {
                updateUsefulInfo();
            }

        };
        ImageIcon icon = getImageIcon("resource/images/chart/chart_LayoutAdjustMouse.png");
        dragCursor = Toolkit.getDefaultToolkit().createCustomCursor(
                                                                    icon.getImage(),
                                                                    new Point(icon.getIconWidth() / 2, icon
                                                                            .getIconHeight() / 2), "ChartLayoutDrag");
    }

    static Map<String, ImageIcon> iconMap = new HashMap<String, ImageIcon>();

    public static ImageIcon getImageIcon(String iconPath) {
        ImageIcon result = iconMap.get(iconPath);
        if (result == null) {
            result = new ImageIcon(ChartLayoutAdjustManager.class.getClassLoader().getResource(iconPath));
            iconMap.put(iconPath, result);
        }
        return result;
    }

    private static ChartLayoutAdjustManager instance = new ChartLayoutAdjustManager();

    public static void registerChartPanel(ChartPanel pane) {
        pane.addMouseListener(instance);
        pane.addMouseMotionListener(instance);
    }

    private Dimension lastSize;

    private void beginAdjustChartPane(ChartPanel adjustChartPane) {
        if (this.adjustChartPane != adjustChartPane
                || (adjustChartPane != null && !adjustChartPane.getSize().equals(lastSize))) {
            endAdjustChartPane();
            lastSize = null;
            this.adjustChartPane = adjustChartPane;
            if (this.adjustChartPane != null) {
                lastSize = adjustChartPane.getSize();
                updateUsefulInfo();
                adjustChartPane.getChart().addProgressListener(processListener);
            }
        }
    }

    private void endAdjustChartPane() {
        if (duringAdjustChartPane()) {
            adjustChartPane.getChart().removeProgressListener(processListener);
            adjustChartPane = null;
            preMouseInFirstGap = false;
            needEndAdjustWhenRelease = false;
        }
    }

    private void beginDragSession(Point p) {
        if (duringAdjustChartPane()) {
            recordInfoBeforeDrag(p);
            dragging = true;
            needEndAdjustWhenRelease = false;
        }
    }

    private void dragging(Point p) {
        refresh4Dragging(p);
    }

    private void endDragSession(Point p) {
        if (dragging) {
            apply4Dragged(p);
            cleanRecordInfoBeforeDrag(p);
            dragging = false;
        }
    }

    private void recordInfoBeforeDrag(Point p) {
        this.yBeforeDrag = p.y;
        this.origFirstPlotHight = getFirstPlotHeight(adjustChartPane);
    }

    private void cleanRecordInfoBeforeDrag(Point p) {
        this.yBeforeDrag = -1;
    }

    private void refresh4Dragging(Point p) {
        apply4Dragged(p);
    }

    private int minPlotWeight = 30;

    private void apply4Dragged(Point nowPosition) {
        if (Math.abs(nowPosition.getY() - this.yBeforeDrag) < 1) {
            return;
        }
        if (adjustChartPane.getChart().getPlot() instanceof ETCombinedDomainXYPlot) {
            ETCombinedDomainXYPlot combinedPlot = (ETCombinedDomainXYPlot) adjustChartPane.getChart().getPlot();
            minPlotWeight = combinedPlot.getMinPlotHeight();
            List<?> subPlots = combinedPlot.getSubplots();
            if (subPlots.size() <= 1) {
                return;
            }
            if (usefulHeight < minPlotWeight * subPlots.size()) {
                return;
            }

            int maxFirstHeight = Math.max(minPlotWeight, (int) (usefulHeight - minPlotWeight * (subPlots.size() - 1)));
            int maxOtherHeight = Math
                    .max(minPlotWeight, (int) ((usefulHeight - minPlotWeight) / (subPlots.size() - 1)));
            double newFirstHeight = origFirstPlotHight + (nowPosition.y - yBeforeDrag);
            if (newFirstHeight < minPlotWeight) {
                newFirstHeight = minPlotWeight;
            }
            if (newFirstHeight > maxFirstHeight) {
                newFirstHeight = maxFirstHeight;
            }
            int otherHeight = (int) ((usefulHeight - newFirstHeight) / (subPlots.size() - 1));
            if (otherHeight > maxOtherHeight) {
                otherHeight = maxOtherHeight;
            }
            if (otherHeight < 30) {
                otherHeight = 30;
            }
            newFirstHeight = usefulHeight - otherHeight * (subPlots.size() - 1);
            if (newFirstHeight < minPlotWeight) {
                newFirstHeight = minPlotWeight;
            }
            if ((((XYPlot) subPlots.get(1)).getWeight() != otherHeight)
                    || (newFirstHeight != ((XYPlot) subPlots.get(0)).getWeight())) {
                ((XYPlot) subPlots.get(0)).setWeight((int) newFirstHeight);
                for (int i = 1; i < subPlots.size(); i++) {
                    ((XYPlot) subPlots.get(i)).setWeight((int) otherHeight);
                }
            }
            ETCombinedDomainXYPlot combinePlot = (ETCombinedDomainXYPlot) adjustChartPane.getChart().getPlot();
            combinePlot.setDrag(true);
        }
    }

    private void updateUsefulInfo() {
        adjustBarRect = getFirstPlotGapRect(adjustChartPane);
        usefulHeight = getUsefulHeight(adjustChartPane);
    }

    private boolean duringAdjustChartPane() {
        return adjustChartPane != null;
    }

    private ChartPanel adjustChartPane;
    private boolean dragging = false;
    /** used for check whether mouse over the adjust bar */
    private Rectangle2D adjustBarRect;
    private ChartProgressListener processListener;
    private int yBeforeDrag;
    /** used for cal dragging new height */
    private double origFirstPlotHight;
    /** used for cal other plot height */
    private double usefulHeight;

    private boolean needEndAdjustWhenRelease = false;

    public void mouseEntered(MouseEvent e) {
        if (!dragging) {
            beginAdjustChartPane((ChartPanel) e.getSource());
        } else {
            needEndAdjustWhenRelease = false;
        }
    }

    public void mouseExited(MouseEvent e) {
        if (!dragging) {
            endAdjustChartPane();
        } else {
            needEndAdjustWhenRelease = true;
        }
    }

    private boolean preMouseInFirstGap = false;

    public void mouseMoved(MouseEvent e) {
        beginAdjustChartPane((ChartPanel) e.getSource());
        if (duringAdjustChartPane()) {
            if (adjustBarRect != null && adjustBarRect.contains(e.getPoint())) {
                adjustChartPane.setCursor(dragCursor);
            } else if (adjustChartPane.getCursor() == dragCursor) {
                adjustChartPane.setCursor(Cursor.getDefaultCursor());
            }
            if (inFirstGap(e.getPoint()) && !preMouseInFirstGap) {
                preMouseInFirstGap = true;
            } else if (!inFirstGap(e.getPoint()) && preMouseInFirstGap) {
                preMouseInFirstGap = false;
            }
        }
    }

    public void mousePressed(MouseEvent e) {
        beginAdjustChartPane((ChartPanel) e.getSource());
        if (inFirstGap(e.getPoint())) {
            beginDragSession(e.getPoint());
        }
    }

    public void mouseDragged(MouseEvent e) {
        if (dragging) {
            dragging(e.getPoint());
        }
    }

    public void mouseReleased(MouseEvent e) {
        if (dragging) {
            endDragSession(e.getPoint());
            if (needEndAdjustWhenRelease) {
                endAdjustChartPane();
            }
        }
    }

    public boolean inFirstGap(Point2D point) {
        return adjustBarRect != null && adjustBarRect.contains(point);
    }

    public static Rectangle2D getFirstPlotGapRect(ChartPanel chartPane) {
        PlotRenderingInfo firstPlotRenderingInfo = JFChartInfoHelper.instance.getSubPlotInfo(chartPane
                .getChartRenderingInfo(), 0);
        PlotRenderingInfo secondPlotRenderingInfo = JFChartInfoHelper.instance.getSubPlotInfo(chartPane
                .getChartRenderingInfo(), 1);
        if (firstPlotRenderingInfo != null && secondPlotRenderingInfo != null) {
            Rectangle2D firstPlotRect = firstPlotRenderingInfo.getDataArea();
            Rectangle2D secondPlotRect = secondPlotRenderingInfo.getDataArea();

            ETCombinedDomainXYPlot combinePlot = (ETCombinedDomainXYPlot) chartPane.getChart().getPlot();
            float offset = 0;
            if (combinePlot.getSubplots().size() > 1) {
                offset = (float) ((XYPlot) combinePlot.getSubplots().get(1)).getInsets().getTop();
            }

            return new Rectangle2D.Float(0, (float) firstPlotRect.getMaxY(), (float) chartPane.getWidth(),
                    (float) (secondPlotRect.getY() - firstPlotRect.getMaxY() - offset));
        }
        return null;
    }

    public static double getUsefulHeight(ChartPanel chartPane) {
        double allPlotHeight = 0;
        PlotRenderingInfo topPlotRenderingInfo = chartPane.getChartRenderingInfo().getPlotInfo();
        List<?> subPlots = new ArrayList<Object>(0);
        if (chartPane.getChart().getPlot() instanceof ETCombinedDomainXYPlot) {
            subPlots = ((ETCombinedDomainXYPlot) chartPane.getChart().getPlot()).getSubplots();
        }
        for (int i = 0; i < topPlotRenderingInfo.getSubplotCount(); i++) {
            if (topPlotRenderingInfo.getSubplotInfo(i).getPlotArea() != null) {
                Rectangle2D plotArea = topPlotRenderingInfo.getSubplotInfo(i).getPlotArea();
                if (i < subPlots.size()) {
                    plotArea = JFChartInfoHelper.instance.getAreaMergeInserts(plotArea, ((XYPlot) subPlots.get(i))
                            .getInsets());
                }
                allPlotHeight += plotArea.getHeight();
            }
        }
        return allPlotHeight;
    }

    public static double getFirstPlotHeight(ChartPanel chartPane) {
        ETCombinedDomainXYPlot combinePlot = (ETCombinedDomainXYPlot) chartPane.getChart().getPlot();
        PlotRenderingInfo topPlotRenderingInfo = chartPane.getChartRenderingInfo().getPlotInfo();
        Rectangle2D plotArea = topPlotRenderingInfo.getSubplotInfo(0).getPlotArea();
        plotArea = JFChartInfoHelper.instance.getAreaMergeInserts(plotArea, ((XYPlot) combinePlot.getSubplots().get(0))
                .getInsets());
        return plotArea.getHeight();
    }
}
