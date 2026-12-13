package com.etnet.newsscreen.mutinews;

import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.newsscreen.NewsScreen;
import com.etnet.storage.iqstorage.IQStorageController;
import com.etnet.storage.iqstorage.NewsStorage;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.newsstruct.CodeStruct;
import com.etnet.storage.struct.newsstruct.NewsFilterInfo;
import com.etnet.storage.struct.newsstruct.NewsInfo;
import com.etnet.storage.struct.newsstruct.NewsInfoList;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.MutiQuoteScreen;
import com.etnet.ui.mutiquote.quote.PluginQuoteScreen;
import com.etnet.ui.mutiquote.temp.NewsScreenBuilder;

/**
 * @classname : MutiNewsScreen.java
 * @author : chris
 * @version :
 * @data : 2010-12-20
 */
public abstract class MutiNewsScreen extends PluginQuoteScreen {
    int state = 1;
    String currCode = null;
    int viewType;
    int position;
    String posViewTarget;
    int comboboxIndex = 1;
    protected MutiHeadPanel headPanel;
    private boolean isLockBtnAction;

    protected List<NewsInfo> listForScreen = new Vector<NewsInfo>();
    MutiTableModel tableModel;

    int fontIndex = 2;
    public final static int MAX_INDEX = 4;

    public MutiNewsScreen(IQViewPortControlBar controlBar, int position, int viewType) {
        initTableModel();
        this.position = position;
        this.viewType = viewType;
        constructTarget();
        this.controlBar = controlBar;
    }

    protected abstract void initTableModel();

    abstract void createGUI();

    protected void constructTarget() {
        posViewTarget = String.valueOf(position) + String.valueOf(viewType);
    }

    public String getPosViewTarget() {
        return String.valueOf(position) + String.valueOf(viewType);
    }

    public int getState() {
        return this.state;
    }

    public int getViewType() {
        return this.viewType;
    }

    @Override
    public void active(String code) {
        String indexString = NewsScreenBuilder.mutiNewsMap.get(posViewTarget);
        // System.out.println("In MutiNewsScreen, active(), it's indexString="+indexString);
        if (indexString != null && !indexString.equals("")) {
            comboboxIndex = Integer.parseInt(indexString);
        }
        // else {
        // comboboxIndex = 1; //add by stephen
        // }
        changeState(comboboxIndex);
    }

    @Override
    public void clearData() {

    }

    @Override
    public void inactive() {
        NewsFilterInfo newFilterInfo = new NewsFilterInfo();
        if (this.getUnderlyingCode(currCode) != null) {
            // newFilterInfo.setKeyword(this.getUnderlyingCode(currCode));
            newFilterInfo.setTarget(ResManager.getText("NewsScreen.Target_Topic", convertToNewsLangInt(ResManager
                    .getLanguage())));

            if (StaticDataController.isAShareCode(currCode) && ResManager.getLanguage() != ResManager.ENG) {
                newFilterInfo.setKeyword(NewsStorage.ASHARE_NEWS);
                commandController.removeNewsData(newFilterInfo, this);
            } else {
                CodeStruct codes = constructRelatedCode(currCode, this.getUnderlyingCode(currCode));
                newFilterInfo.setCodeStruct(codes);
                commandController.removeNewsData(newFilterInfo, this);
            }
        } else if (oldKey != null) {
            commandController.removeNewsData(oldKey, this);
        }
        oldKey = null;
        currCode = null;
    }

    @Override
    public void update(DataStruct dataStruct) {
        if (dataStruct == null)
            return;
        NewsInfoList list = (NewsInfoList) dataStruct;
        List<NewsInfo> infoList = list.getList();
        updateList(infoList);
    }

    public void updateList(List<NewsInfo> updateList) {
        for (int i = 0; i < updateList.size(); i++) {
            NewsInfo update = updateList.get(i);

            if (update.getNewsState() == NewsStorage.NEWS_STATE_ADD) {
                int index = findInsertedNewsTableRowIndex(update);
                int indexExist = findNewsTableRowIndex(update);
                if (indexExist == -1) {
                    listForScreen.add(index, update);
                    tableModel.fireTableRowsInserted(index, index);
                    // setSelectedHeadline(m_currentNewsInfo);
                }
                // if (listForScreen.size() == 1) {
                // setSelectedNews(null);
                // }
            } else if (update.getNewsState() == NewsStorage.NEWS_STATE_UPDATE) {
                if (updateList.size() == 1) {

                    int index = findNewsTableRowIndex(update);
                    if (index >= 0) {
                        listForScreen.get(index).clone(update);
                        tableModel.fireTableRowsUpdated(index, index);
                        // setSelectedHeadline(m_currentNewsInfo);
                    } else {
                        int index1 = findInsertedNewsTableRowIndex(update);
                        int indexExist = findNewsTableRowIndex(update);
                        if (indexExist == -1) {
                            listForScreen.add(index1, update);
                            tableModel.fireTableRowsInserted(index1, index1);
                            // setSelectedHeadline(m_currentNewsInfo);
                        }
                        // if (listForScreen.size() == 1) {
                        // setSelectedNews(null);
                        // }
                    }
                } else {
                    int index = findInsertedNewsTableRowIndex(update);
                    int indexExist = findNewsTableRowIndex(update);
                    if (indexExist == -1) {
                        listForScreen.add(index, update);
                        tableModel.fireTableRowsInserted(index, index);
                        // setSelectedHeadline(m_currentNewsInfo);
                    }
                    // if (listForScreen.size() == 1) {
                    // setSelectedNews(null);
                    // }
                }
            } else if (update.getNewsState() == NewsStorage.NEWS_STATE_REMOVE) {
                int index = findNewsTableRowIndex(update);
                if (index >= 0) {
                    listForScreen.remove(index);
                    tableModel.fireTableRowsDeleted(index, index);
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

    public int findNewsTableRowIndex(String newsID) {
        return findNewsTableRowIndex(listForScreen, newsID);
    }

    public static int findNewsTableRowIndex(List<NewsInfo> list, String newsID) {
        if (list == null)
            return 0;
        int len = list.size();
        NewsInfo cur = null;

        for (int i = 0; i < len; i++) {
            cur = (NewsInfo) list.get(i);
            if (cur.getNewsID().equals(newsID)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public IQTextField getSecCodeInputTextField() {
        return null;
    }

    @Override
    public void destroy() {
        // TODO Auto-generated method stub

    }

    public void changeState(int state) {
        this.state = state;
        switch (state) {
        case NewsScreenBuilder.RELATED_NEWS:
            // controlBar.setLock(true);
            controlBar.setLockIconOnly(true);
            changeSecCode(MutiQuoteScreen.getMainControlSecCode());
            break;
        case NewsScreenBuilder.CHI_NEWS:
            // controlBar.setLock(false);
            controlBar.setLockIconOnly(false);
            changeSecCode(null);
            break;
        case NewsScreenBuilder.ENG_NEWS:
            // controlBar.setLock(false);
            controlBar.setLockIconOnly(false);
            changeSecCode(null);
            break;
        default:
            break;
        }
        NewsScreenBuilder.updateMutiFutMap(posViewTarget, String.valueOf(state));
        headPanel.setComboboxSelected(state);
        isLockBtnAction = false;
        // System.out.println("posViewTarget : " + posViewTarget + ", state : " + state);
    }

    protected abstract void clearNewsData();

    @Override
    public void setLocked(boolean isLocked) {
        super.setLocked(isLocked);
        isLockBtnAction = true;
        if (isLocked) {
            state = NewsScreenBuilder.RELATED_NEWS;
            headPanel.setComboboxSelected(state);
            if (state == NewsScreenBuilder.RELATED_NEWS)
                this.changeSecCode(MutiQuoteScreen.getMainControlSecCode());
        } else { // add by stephen
            // if (isLockBtnAction) {
            switch (ResManager.getLanguage()) {
            case ResManager.ENG:
                state = NewsScreenBuilder.ENG_NEWS;
                break;
            case ResManager.SC:
            case ResManager.TC:
                state = NewsScreenBuilder.CHI_NEWS;
                break;
            default:
                break;
            }
            // }
            headPanel.setComboboxSelected(state);
            this.changeSecCode(null);
        }
    }

    protected abstract void setTableSelected();

    private NewsFilterInfo oldKey = null;

    public void changeSecCode(String newCode) {
        clearNewsData();
        NewsFilterInfo newFilterInfo = new NewsFilterInfo();
        // if (this.getUnderlyingCode(currCode) != null) {
        // // newFilterInfo.setKeyword(this.getUnderlyingCode(currCode));
        // newFilterInfo.setTarget(ResManager.getText("NewsScreen.Target_Topic", convertToNewsLangInt(ResManager
        // .getLanguage())));
        // CodeStruct codes = constructRelatedCode(currCode, this.getUnderlyingCode(currCode));
        // newFilterInfo.setCodeStruct(codes);
        // commandController.removeNewsData(newFilterInfo, this);
        // } else
        if (oldKey != null)
            // {
            commandController.removeNewsData(oldKey, this);
        // }

        currCode = newCode;
        switch (state) {
        case NewsScreenBuilder.RELATED_NEWS:
            newFilterInfo.setTarget(ResManager.getText("NewsScreen.Target_Topic", convertToNewsLangInt(ResManager
                    .getLanguage())));

            if (StaticDataController.isAShareCode(newCode) && ResManager.getLanguage() != ResManager.ENG) {
                newFilterInfo.setKeyword(NewsStorage.ASHARE_NEWS);
                commandController.addNewsData(newFilterInfo, this);
            } else {
                CodeStruct codes = constructRelatedCode(newCode, this.getUnderlyingCode(newCode));
                newFilterInfo.setCodeStruct(codes);
                commandController.addRelatedCode(newFilterInfo, convertToNewsLang(ResManager.getLanguage()), this);
            }
            break;
        case NewsScreenBuilder.CHI_NEWS:
            newFilterInfo.setKeyword(NewsStorage.ETNET_NEWS);
            newFilterInfo.setTarget(NewsStorage.TARGET_TYPE);
            commandController.addNewsData(newFilterInfo, this);
            break;
        case NewsScreenBuilder.ENG_NEWS:
            newFilterInfo.setKeyword(NewsStorage.EN_ETNET_NEWS);
            newFilterInfo.setTarget(NewsStorage.TARGET_TYPE);
            commandController.addNewsData(newFilterInfo, this);
            break;
        }
        oldKey = newFilterInfo;
        if (listForScreen != null && listForScreen.size() != 0) {
            setTableSelected();
            tableModel.userChangedHeadlineSelection(0, 0, false);
        }
    }

    protected CodeStruct constructRelatedCode(String code, String underlying) {
        CodeStruct codeStruct = new CodeStruct();
        codeStruct.setCode(code);
        if (code.equals(underlying)) {
        } else {
            codeStruct.setUnderlying(underlying);
        }
        return codeStruct;
    }

    protected String convertToNewsLang(int lang) {
        if ((lang == ResManager.TC) || (lang == ResManager.SC)) {
            return NewsStorage.LANG_CH;
        } else if (lang == ResManager.ENG) {
            return NewsStorage.LANG_EN;
        } else {
            return NewsStorage.LANG_CH;
        }
    }

    protected String getUnderlyingCode(String secCode) {
        String code = null;
        if (secCode == null) {
            return null;
        }
        int secType = StaticDataController.getSecType(secCode);
        if (secType == DataLoadScreen.SEC_TYPE_STOCK) {
            code = secCode;
        } else if ((secType == DataLoadScreen.SEC_TYPE_WARR) || (secType == DataLoadScreen.SEC_TYPE_CBBC)) {
            code = StaticDataController.getUnderlyingCode(secCode);
        }
        return code;
    }

    protected int convertToNewsLangInt(int lang) {
        int newsLang;
        switch (lang) {
        case ResManager.TC:
        case ResManager.SC:
            newsLang = ResManager.TC;
            break;
        default:
            newsLang = lang;
            break;
        }
        return newsLang;
    }

    public MutiTableModel getModel() {
        return this.tableModel;
    }

    public abstract void headLineClicked(int column, NewsInfo info, boolean isDouble);

    public void addMyNews(String newsID) {
        List<String> list = new ArrayList<String>();
        list.add(newsID);
        IQStorageController iqStorageController = IQStorageController.getInstance();
        iqStorageController.changeMyNewsState(list, true);
        if (commandController.addMyNews(newsID)) {

            NewsScreen.myNewsListSize++;
        }
    }

    public void removeMyNews(String newsID) {
        List<String> list = new ArrayList<String>();
        list.add(newsID);
        IQStorageController iqStorageController = IQStorageController.getInstance();
        iqStorageController.changeMyNewsState(list, false);

        if (commandController.removeMyNews(newsID)) {
            NewsScreen.myNewsListSize--;

        }
    }

    public int getComboboxIndex() {
        return comboboxIndex;
    }

    public MutiHeadPanel getHeadPanel() {
        return headPanel;
    }

    public abstract void setZoomFont();

    public void setFocus() {
        super.setFocus();
        headPanel.comboBox.requestFocusInWindow();
    }

    @Override
    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_ADD:
            scrollHlPanel(1);
            break;
        case ScreenAction.KEY_SUBTRANT:
            scrollHlPanel(-1);
            break;
        default:
            break;
        }
    }

    abstract void scrollHlPanel(int position);

    public boolean isLockerAction() {
        return isLockBtnAction;
    }

    public void setLockerAction(boolean isLockBtnAction) {
        this.isLockBtnAction = isLockBtnAction;
    }

}
