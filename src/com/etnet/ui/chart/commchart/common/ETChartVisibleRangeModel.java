package com.etnet.ui.chart.commchart.common;

import javax.swing.BoundedRangeModel;
import javax.swing.DefaultBoundedRangeModel;

public class ETChartVisibleRangeModel {

    DefaultBoundedRangeModel boundedRangeModel;

    private int minimumVisibleCount = 10;
    private int preferedVisibleCount = 140;
    private int endDummyItemCount = 3;

    private boolean rangeOperated = false;
    private boolean isSetByProgram = false;

    public ETChartVisibleRangeModel(int minimumVisibleCount, int preferedVisibleCount, int endDummyCount) {
        this.minimumVisibleCount = minimumVisibleCount;
        this.preferedVisibleCount = preferedVisibleCount;
        this.endDummyItemCount = endDummyCount;
        boundedRangeModel = new DefaultBoundedRangeModel(0, 10, 0, 10);
    }

    public void setRealTotal(int realTotal) {
        if (realTotal <= 0) {
            this.setRangePropertiesInternal(0, 10, 10);
            return;
        }
        int newTotal = realTotal;
        if (rangeOperated) {
            newTotal = newTotal + this.endDummyItemCount;
            int visibleEndToTotalEndCount = getTotalEnd() - getVisibleEnd();
            if (visibleEndToTotalEndCount < this.endDummyItemCount) {
                this.setRangePropertiesInternal(getVisibleStart() + (newTotal - getTotalCount()), getVisibleCount(),
                                                newTotal);
            } else {
                this.setRangePropertiesInternal(getVisibleStart(), getVisibleCount(), newTotal);
            }
        } else {
            if (newTotal < this.minimumVisibleCount) {
                newTotal = this.minimumVisibleCount;
                this.setRangePropertiesInternal(0, newTotal, newTotal);
            } else if (newTotal + this.endDummyItemCount <= this.preferedVisibleCount) {
                newTotal = newTotal + this.endDummyItemCount;
                this.setRangePropertiesInternal(0, newTotal, newTotal);
            } else {
                newTotal = newTotal + this.endDummyItemCount;
                this.setRangePropertiesInternal(newTotal - this.preferedVisibleCount, this.preferedVisibleCount,
                                                newTotal);
            }
        }
    }

    public void moveVisibleRange(int start, int end) {
        rangeOperated = true;
        this.setRangePropertiesInternal(start, end - start + 1, getTotalCount());
    }

    public void moveVisibleRange(int step) {
        rangeOperated = true;
        this.setRangePropertiesInternal(getVisibleStart() + step, getVisibleCount(), getTotalCount());
    }

    public void zoomVisibleRange(double ratio) {
        rangeOperated = true;
        int newVisibelCount = (int) Math.round(getVisibleCount() * ratio);
        if (newVisibelCount < this.minimumVisibleCount) {
            newVisibelCount = this.minimumVisibleCount;
        }
        this.setRangePropertiesInternal(getVisibleEnd() - newVisibelCount + 1, newVisibelCount, getTotalCount());
    }

    public void setVisibleLengthToPref() {
        rangeOperated = true;
        this.setRangePropertiesInternal(getVisibleEnd() - this.preferedVisibleCount + 1, this.preferedVisibleCount,
                                        getTotalCount());
    }

    public void clearProperties() {
        rangeOperated = false;
        this.setRealTotal(0);
    }

    /**
     * @param visibleStart
     * @param visibleCount
     * @param totalCount
     *            : must contain the end dummy count
     */
    private void setRangePropertiesInternal(int visibleStart, int visibleCount, int totalCount) {
        if (totalCount < minimumVisibleCount) {
            totalCount = minimumVisibleCount;
        }
        if (visibleCount > totalCount) {
            visibleCount = totalCount;
        }
        if (visibleCount < minimumVisibleCount) {
            visibleCount = minimumVisibleCount;
        }
        if (visibleStart < 0) {
            visibleStart = 0;
        } else {
            if (visibleStart + visibleCount > totalCount) {
                visibleStart = totalCount - visibleCount;
            }
        }
        isSetByProgram = true;
        // force the scroll bar to refresh.
        boolean Adjusting = this.boundedRangeModel.getValueIsAdjusting();
        // this.boundedRangeModel.setRangeProperties(visibleStart, visibleCount, 0, totalCount, this.boundedRangeModel.getValueIsAdjusting());
        this.boundedRangeModel.setRangeProperties(visibleStart, visibleCount, 0, totalCount, !Adjusting);
        this.boundedRangeModel.setValueIsAdjusting(Adjusting);

        
        isSetByProgram = false;
    }

    public int getVisibleStart() {
        return this.boundedRangeModel.getValue();
    }

    public int getVisibleCount() {
        return this.boundedRangeModel.getExtent();
    }

    public int getVisibleEnd() {
        return getVisibleStart() + getVisibleCount() - 1;
    }

    public int getTotalEnd() {
        return getTotalCount() - 1;
    }

    public int getTotalCount() {
        return this.boundedRangeModel.getMaximum();
    }

    public int getMinimumVisibleCount() {
        return this.minimumVisibleCount;
    }

    public int getPreferedVisibleCount() {
        return preferedVisibleCount;
    }

    public void setPreferedVisibleCount(int preferedVisibleCount) {
        this.preferedVisibleCount = preferedVisibleCount;
    }

    public int getEndDummyItemCount() {
        return endDummyItemCount;
    }

    public void setEndDummyItemCount(int endDummyItemCount) {
        this.endDummyItemCount = endDummyItemCount;
    }

    public BoundedRangeModel getScrollBarModel() {
        return this.boundedRangeModel;
    }

    public void scrolledScrollBar() {
        this.rangeOperated = true;
    }

    public boolean rangeOperate() {
        return rangeOperated;
    }

    public boolean isSetByProgram() {
        return isSetByProgram;
    }
}
