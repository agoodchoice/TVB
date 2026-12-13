package com.etnet.newsscreen.mutinews;

import javax.swing.Icon;

import com.etnet.client.StaticConst;
import com.etnet.storage.struct.newsstruct.NewsInfo;
import com.etnet.ui.ResManager;

/**
 * @classname : HoriTableModel.java
 * @author : chris
 * @version :
 * @data : 2010-12-20
 */
public class HoriTableModel extends MutiTableModel {

    Icon mynewsOnIc = ResManager.getIcon(StaticConst.ICON_FOLDER_ON);
    Icon mynewsOffIc = ResManager.getIcon(StaticConst.ICON_FOLDER_OFF);

    public HoriTableModel(MutiNewsScreen parent) {
        super(parent);
        this.parent = parent;
    }

    @Override
    public int getColumnCount() {
        // TODO Auto-generated method stub
        //return 5;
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
        case 0:
            break;
//        case 1:
//            // boolean isMyNews = news.isMyNews();
//            // if (isMyNews) {
//            // result = mynewsOnIc;
//            // } else {
//            // result = mynewsOffIc;
//            // }
//            break;
//
//        case 2:
//            hhmm = news.getNewsDateTime();
//            result = contentReady + "---" + getddmmyy(hhmm);
//            break;
//
//        case 3:
//            String time = news.getNewsDateTime();
//            if (time != null && time.trim() != "")
//                hhmm = gethhmm(time);
//            result = contentReady + "---" + hhmm;
//            break;
//        case 4:
//            result = contentReady + "---" + news.getNewsHeadLine();
//            break;
        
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
