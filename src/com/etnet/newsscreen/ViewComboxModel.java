package com.etnet.newsscreen;

import java.util.Vector;

import javax.swing.DefaultComboBoxModel;

import com.etnet.client.StaticConst;
import com.etnet.storage.struct.newsstruct.NewsFilterInfo;
import com.etnet.ui.ResManager;
import com.etnet.ui.cookie.CookieManager;

/**
 * @classname : IndustryComboModel.java
 * @author : chris
 * @version :
 * @data : 2010-6-13
 */
public class ViewComboxModel extends DefaultComboBoxModel {
    Vector<NewsFilterInfo> m_vFilterInfo = new Vector<NewsFilterInfo>();;
    int lang;
    public static NewsFilterInfo INFOALL = new NewsFilterInfo();

    ViewComboxModel() {// fireContentsChanged();
    }

    public void setFilters(Vector<NewsFilterInfo> vFilterInfo, int lang) {
        // if (m_vFilterInfo != null && m_vFilterInfo.size() == vFilterInfo.size()) {
        // return;
        // }
        String cookie = getCookieString(vFilterInfo);
        CookieManager.setValue(StaticConst.COOKIE_NEWS_VIEW, cookie);
        m_vFilterInfo.removeAllElements();
        this.lang = lang;
        // INFOALL.setKeyword(NewsStorage.ALL);
        INFOALL.setKeyword(ResManager.getText("NewsScreen.All"));
        String type = NewsScreen.state_S;
        INFOALL.setType(type);
        m_vFilterInfo.add(INFOALL);
        NewsFilterInfo infoSpe = new NewsFilterInfo();
        infoSpe.setKeyword("---------------------");
        m_vFilterInfo.add(infoSpe);
        m_vFilterInfo.addAll(vFilterInfo);
        removeAllElements();
        for (int i = m_vFilterInfo.size() - 1; i >= 0; i--) {
            NewsFilterInfo filterInfo = (NewsFilterInfo) m_vFilterInfo.get(i);
            addElement(filterInfo);
        }
        // super.fireContentsChanged(this, 0, super.getSize() - 1);
    }

    private String getCookieString(Vector<NewsFilterInfo> vFilterInfo) {
        StringBuilder sb = new StringBuilder();
        if (vFilterInfo != null && vFilterInfo.size() != 0) {
            for (int i = 0; i < vFilterInfo.size(); i++) {
                String string = vFilterInfo.get(i).toCookieString();
                sb.append(string);
                sb.append("$");
            }
            sb.deleteCharAt(sb.length() - 1);
        }
        return sb.toString();
    }

    public void fireContentsChanged() {
        super.fireContentsChanged(this, 0, super.getSize() - 1);
    }

    public void setSelectedIndex(int index) {
        if (index == -1) {
            setSelectedItem(null);
        } else {
            setSelectedItem(getElementAt(index));
        }
    }

    public Object getElementAt(int index) {
        NewsFilterInfo filterInfo = (NewsFilterInfo) m_vFilterInfo.get(index);
        return filterInfo;
    }

    public void setLang(int lang) {
        this.lang = lang;
        INFOALL.setKeyword(ResManager.getText("NewsScreen.All"));
        this.fireContentsChanged();
    }

}
