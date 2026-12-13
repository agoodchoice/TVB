package com.etnet.newsscreen.mutinews;

import com.etnet.storage.struct.newsstruct.NewsInfo;

/**
 * @classname : QuarterTableModel.java
 * @author : chris
 * @version :
 * @data : 2010-12-17
 */
class QuarterTableModel extends MutiTableModel {

    public QuarterTableModel(MutiNewsScreen parent) {
        super(parent);
    }

    public Object getValueAt(int row, int column) {
        if (infoList == null || row < 0 || row >= infoList.size()) {
            return "";
        }
        if (infoList.get(row) instanceof NewsInfo) {
            return formatNewsDataAtColumn((NewsInfo) infoList.get(row));
        } else {
            return "";
        }
    }

    public String formatNewsDataAtColumn(NewsInfo newsInfo) {
        String value = "";
        String headline = newsInfo.getNewsHeadLine();
        String time = newsInfo.getNewsDateTime();
        String ddmm = getddmm(time);
        String hhmm = gethhmm(time);
        value = headline + "   " + ddmm + " " + hhmm;
        if (newsInfo.getIsContentReady()) {
            value = "-" + value;
        }
        return value;
    }

    public int getColumnCount() {

        return 1;
    }

}
