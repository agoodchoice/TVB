package com.etnet.ui.componets;

public class ResizeTable extends IQTable {
    int[] baseColWidth;
    boolean needAutoResize = false;

    public ResizeTable() {

    }

    public boolean getNeedAotuResize() {
        return needAutoResize;
    }

    public void setNeedAutoResize(boolean needAutoResize) {
        this.needAutoResize = needAutoResize;
    }

    public void setBaseColWidth(int[] colWidth) {
        baseColWidth = colWidth;
    }

    public int[] getBaseColWidth() {
        return baseColWidth;
    }

}
