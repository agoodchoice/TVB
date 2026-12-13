package com.etnet.ui.chart.util;

import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

import org.jfree.chart.axis.ValueAxis;
import org.jfree.data.Range;
import org.jfree.data.xy.OHLCDataset;
import org.jfree.ui.RectangleEdge;

/**
 * @author Shine
 */
public class OHLCLockDataFinder {

    private static OHLCLockDataFinder instance = new OHLCLockDataFinder();

    public static OHLCLockDataFinder getInstance() {
        return instance;
    }

    protected OHLCLockDataFinder() {
    }

    /**
     * return the nearest data 2D point for p
     */
    public double[] find(Point2D chartP, Rectangle2D area, OHLCDataset dataset, ValueAxis dAxis, RectangleEdge dEdge,
            ValueAxis rAxis, RectangleEdge rEdge, boolean isO, boolean isH, boolean isL, boolean isC) {
        if (!isC && !isO && !isH && !isL) {
            return new double[] { chartP.getX(), chartP.getY() };
        }
        Range dRange = dAxis.getRange();
        final int minDistance = 10;
        double minDistanceSquareO = minDistance * minDistance;
        double[] resultO = { chartP.getX(), chartP.getY() };
        double minDistanceSquareH = minDistance * minDistance;
        double[] resultH = { chartP.getX(), chartP.getY() };
        double minDistanceSquareL = minDistance * minDistance;
        double[] resultL = { chartP.getX(), chartP.getY() };
        double minDistanceSquareC = minDistance * minDistance;
        double[] resultC = { chartP.getX(), chartP.getY() };
        boolean fC, fO, fH, fL;
        fC = fO = fH = fL = false;
        double transX, transY;
        for (int i = 0; i < dataset.getSeriesCount(); i++) {
            for (int j = 0; j < dataset.getItemCount(i); j++) {
                if (!dRange.contains(dataset.getXValue(i, j))) {
                    continue;
                }
                transX = dAxis.valueToJava2D(dataset.getXValue(i, j), area, dEdge);
                if (Math.abs(chartP.getX() - transX) > minDistance) {
                    continue;
                }
                if (isC) {
                    transY = rAxis.valueToJava2D(dataset.getCloseValue(i, j), area, rEdge);
                    double distanceSquare = (transX - chartP.getX()) * (transX - chartP.getX())
                            + (transY - chartP.getY()) * (transY - chartP.getY());
                    if (distanceSquare <= minDistanceSquareC) {
                        fC = true;
                        minDistanceSquareC = distanceSquare;
                        resultC[0] = transX;
                        resultC[1] = transY;
                    }
                }
                if (isO) {
                    transY = rAxis.valueToJava2D(dataset.getOpenValue(i, j), area, rEdge);
                    double distanceSquare = (transX - chartP.getX()) * (transX - chartP.getX())
                            + (transY - chartP.getY()) * (transY - chartP.getY());
                    if (distanceSquare <= minDistanceSquareO) {
                        fO = true;
                        minDistanceSquareO = distanceSquare;
                        resultO[0] = transX;
                        resultO[1] = transY;
                    }
                }
                if (isH) {
                    transY = rAxis.valueToJava2D(dataset.getHighValue(i, j), area, rEdge);
                    double distanceSquare = (transX - chartP.getX()) * (transX - chartP.getX())
                            + (transY - chartP.getY()) * (transY - chartP.getY());
                    if (distanceSquare <= minDistanceSquareH) {
                        fH = true;
                        minDistanceSquareH = distanceSquare;
                        resultH[0] = transX;
                        resultH[1] = transY;
                    }
                }
                if (isL) {
                    transY = rAxis.valueToJava2D(dataset.getLowValue(i, j), area, rEdge);
                    double distanceSquare = (transX - chartP.getX()) * (transX - chartP.getX())
                            + (transY - chartP.getY()) * (transY - chartP.getY());
                    if (distanceSquare <= minDistanceSquareL) {
                        fL = true;
                        minDistanceSquareL = distanceSquare;
                        resultL[0] = transX;
                        resultL[1] = transY;
                    }
                }
            }
        }
        if (fC) {
            return resultC;
        }
        if (fO) {
            return resultO;
        }
        if (fH) {
            return resultH;
        }
        if (fL) {
            return resultL;
        }
        return resultC;
    }
}
