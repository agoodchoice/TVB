package com.etnet.ui.miq.news;

import com.etnet.storage.struct.newsstruct.NewsInfo;

/**
 * @classname : QuarterTableModel.java
 * @author : chris
 * @version :
 * @data : 2010-12-17
 */
class MiqQuarterTableModel extends MiqMutiTableModel {

    public MiqQuarterTableModel(MiqMutiNewsScreen parent) {
        super(parent);
        this.parent = parent;
    }

    @Override
    public int getColumnCount() {
        // TODO Auto-generated method stub
        return 4;
    }

    @Override
    public Object getValueAt(int row, int column) {
        if (infoList == null || row < 0 || row >= infoList.size()) {
            return "";
        }
        if (infoList.get(row) instanceof NewsInfo) {
            return formatNewsDataAtColumn((NewsInfo) infoList.get(row), row, column);
        } else {
            return "";
        }
    }

    private Object formatNewsDataAtColumn(NewsInfo news, int row, int columnIndex) {

        Object result = null;
        String hhmm = "";
        boolean contentReady = news.getIsContentReady();
        switch (columnIndex) {

        case 1:
            hhmm = news.getNewsDateTime();
            result = contentReady + "---" + getddmmyy(hhmm);
            break;

        case 2:
            String time = news.getNewsDateTime();
            if (time != null && time.trim() != "")
                hhmm = gethhmm(time);
            result = contentReady + "---" + hhmm;
            break;
        case 3:
            result = contentReady + "---" + news.getNewsHeadLine();
            break;

        default:
            result = null;
            break;
        }

        return result;
    }

}
