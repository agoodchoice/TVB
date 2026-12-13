package com.etnet.newsscreen;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

import com.etnet.storage.iqstorage.NewsStorage;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.newsstruct.NewsInfo;
import com.etnet.storage.struct.newsstruct.NewsInfoList;
import com.etnet.ui.comm.Screen;

/**
 * @classname : EventScreen.java
 * @author : chris
 * @version :
 * @data : 2010-7-14
 */
public class EventScreen extends Screen {
    NewsScreen parent;
    CenterNewsPane eventPane;
    HLTableModel eventModel;
    /** For the headline info for the table */
    List<NewsInfo> listForScreen = new ArrayList<NewsInfo>();

    public EventScreen(NewsScreen parent) {
        this.parent = parent;
        init();
    }

    public void init() {
        initUI();
    }

    public void initUI() {
        eventPane = new CenterNewsPane(parent);
        this.setLayout(new BorderLayout());
        this.add(eventPane, BorderLayout.CENTER);
    }

    public void active(String code) {

    }

    public void inactive() {

    }

    public void setColor() {

    }

    public void setFont() {

    }

    public void setText() {

    }

    public void update(DataStruct dataStruct) {
        if (dataStruct == null)
            return;
        NewsInfoList list = (NewsInfoList) dataStruct;
        List<NewsInfo> infoList = list.getList();
        updateList(infoList);
    }

    public void updateList(List<NewsInfo> updateList) {
        int com = 0;
        for (int i = 0; i < updateList.size(); i++) {
            NewsInfo update = updateList.get(i);

            if (update.getNewsState() == NewsStorage.NEWS_STATE_ADD) {
                int index = findInsertedNewsTableRowIndex(update);
                int indexExist = findNewsTableRowIndex(update);
                if (indexExist == -1) {
                    listForScreen.add(index, update);
                    eventModel.fireTableRowsInserted(index, index);
                    // setSelectedHeadline(m_currentNewsInfo);
                }
            } else if (update.getNewsState() == NewsStorage.NEWS_STATE_UPDATE) {
                int index = findNewsTableRowIndex(update);
                if (index >= 0) {
                    com++;
                    listForScreen.get(index).clone(update);
                    eventModel.fireTableRowsUpdated(index, index);
                    // setSelectedHeadline(m_currentNewsInfo);
                }
            } else if (update.getNewsState() == NewsStorage.NEWS_STATE_REMOVE) {
                int index = findNewsTableRowIndex(update);
                if (index >= 0) {
                    listForScreen.remove(index);
                    eventModel.fireTableRowsDeleted(index, index);
                    // setSelectedHeadline(m_currentNewsInfo);
                }
            }

        }
        // tableModel.fireTableDataChanged();
    }

    private int findInsertedNewsTableRowIndex(NewsInfo info) {
        return findInsertedNewsTableRowIndex(listForScreen, info);
    }

    public static int findInsertedNewsTableRowIndex(List<NewsInfo> list, NewsInfo info) {
        int len = list.size();
        NewsInfo cur = null;

        for (int i = 0; i < len; i++) {
            cur = (NewsInfo) list.get(i);
            if (info.getNewsTimeL() == cur.getNewsTimeL() && info.getId() > cur.getId()
                    || info.getNewsTimeL() > cur.getNewsTimeL()) {
                return i;
            }
        }
        return len;
    }

    public int findNewsTableRowIndex(NewsInfo info) {
        return findNewsTableRowIndex(listForScreen, info);
    }

    public static int findNewsTableRowIndex(List list, NewsInfo info) {
        if (list == null)
            return 0;
        int len = list.size();
        NewsInfo cur = null;

        for (int i = 0; i < len; i++) {
            cur = (NewsInfo) list.get(i);
            if (cur.getNewsID().equals(info.getNewsID())) {
                return i;
            }
        }
        return -1;
    }

    public void setTableModel(HLTableModel eventModel, int state) {
        this.eventModel = eventModel;
        eventPane.setTableModel(eventModel, state);
        eventModel.setList(listForScreen);
    }

}
